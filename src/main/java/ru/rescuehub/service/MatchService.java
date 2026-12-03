package ru.rescuehub.service;

import ru.rescuehub.model.*;
import ru.rescuehub.repository.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

public class MatchService {
    private final ReportRepository reports;
    private final MatchRepository matches;
    public MatchService(ReportRepository reports,MatchRepository matches){this.reports=reports;this.matches=matches;}

    public List<MatchView> findMatchesForReport(long reportId) throws SQLException {
        try(Connection c=SQLiteConnection.open()) {
            c.setAutoCommit(false);
            try { Report report=reports.findById(c,reportId); if(report==null||report.status()!=ReportStatus.OPEN)throw new IllegalStateException("Поиск доступен только для активного объявления"); refreshPending(c); c.commit(); return pendingFor(reportId); }
            catch(Exception e){c.rollback();throw sqlOrRuntime(e);}
        }
    }
    public void refreshAllPending() throws SQLException {
        try(Connection c=SQLiteConnection.open()){c.setAutoCommit(false);try{refreshPending(c);c.commit();}catch(Exception e){c.rollback();throw sqlOrRuntime(e);}}
    }
    /** Пересчитывает только незакрытые кандидаты; отклонённые/подтверждённые пары не открываются повторно. */
    void refreshPending(Connection c) throws SQLException {
        List<Report> all=reports.findAll(c);
        List<Report> lost=all.stream().filter(r->r.kind()==ReportKind.LOST&&r.status()==ReportStatus.OPEN).toList();
        List<Report> found=all.stream().filter(r->r.kind()==ReportKind.FOUND&&r.status()==ReportStatus.OPEN).toList();
        Map<String,Integer> valid=new HashMap<>();
        for(Report l:lost) for(Report f:found) {
            Optional<MatchScore> score=MatchScorer.score(l,f);
            if(score.isPresent()&&score.get().total()>=MatchScorer.THRESHOLD) {
                String key=key(l.id(),f.id()); valid.put(key,score.get().total()); matches.upsertPending(c,l.id(),f.id(),score.get().total());
            }
        }
        for(Match pending:matches.findPending(c)) if(!valid.containsKey(key(pending.lostId(),pending.foundId()))) matches.deletePending(c,pending.id());
    }
    public List<MatchView> pending() throws SQLException { try(Connection c=SQLiteConnection.open()){return views(c,matches.findPending(c));} }
    public List<MatchView> history() throws SQLException { try(Connection c=SQLiteConnection.open()){return views(c,matches.findHistory(c));} }
    public void reject(long matchId) throws SQLException { try(Connection c=SQLiteConnection.open()){matches.reject(c,matchId);} }
    public void confirm(long matchId) throws SQLException { confirm(matchId,()->{}); }
    void confirm(long matchId,Runnable beforeCommit) throws SQLException {
        try(Connection c=SQLiteConnection.open()) {
            c.setAutoCommit(false);
            try {
                Match match=matches.findById(c,matchId);
                if(match==null||match.status()!=MatchStatus.PENDING) throw new IllegalStateException("Решение по этой паре уже принято");
                Report lost=reports.findById(c,match.lostId()),found=reports.findById(c,match.foundId());
                MatchScore score=MatchScorer.score(lost,found).orElseThrow(()->new IllegalStateException("Пара больше не соответствует условиям поиска"));
                if(score.total()<MatchScorer.THRESHOLD) throw new IllegalStateException("Оценка пары ниже порога 50 баллов");
                matches.upsertPending(c,match.lostId(),match.foundId(),score.total());
                matches.confirm(c,matchId);
                reports.markResolved(c,lost.id()); reports.markResolved(c,found.id());
                matches.rejectPendingInvolving(c,lost.id(),matchId);
                matches.rejectPendingInvolving(c,found.id(),matchId);
                beforeCommit.run();
                c.commit();
            } catch(Exception e){c.rollback();throw sqlOrRuntime(e);}
        }
    }
    void rejectPendingForReport(Connection c,long reportId) throws SQLException { matches.rejectPendingInvolving(c,reportId,null); }
    private List<MatchView> pendingFor(long reportId) throws SQLException {
        try(Connection c=SQLiteConnection.open()) { return views(c,matches.findPending(c).stream().filter(m->m.lostId()==reportId||m.foundId()==reportId).toList()); }
    }
    private List<MatchView> views(Connection c,List<Match> list) throws SQLException {
        List<MatchView> result=new ArrayList<>();
        for(Match match:list){Report lost=reports.findById(c,match.lostId()),found=reports.findById(c,match.foundId());if(lost!=null&&found!=null){MatchScore score=MatchScorer.score(lost,found).orElse(new MatchScore(0,0,0,0,match.score()));result.add(new MatchView(match,lost,found,score));}}
        result.sort(Comparator.comparingInt((MatchView v)->v.match().score()).reversed().thenComparingLong(v->v.match().foundId()));return result;
    }
    private String key(long lost,long found){return lost+":"+found;}
    private RuntimeException sqlOrRuntime(Exception e) throws SQLException { if(e instanceof SQLException sql)throw sql;if(e instanceof RuntimeException runtime)return runtime;return new IllegalStateException(e); }
}
