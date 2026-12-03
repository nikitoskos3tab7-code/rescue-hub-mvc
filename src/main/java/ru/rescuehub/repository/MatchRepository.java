package ru.rescuehub.repository;

import ru.rescuehub.model.Match;
import ru.rescuehub.model.MatchStatus;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MatchRepository {
    public void upsertPending(Connection c,long lostId,long foundId,int score) throws SQLException {
        String sql="INSERT INTO matches(lost_id,found_id,score,status) VALUES(?,?,?,'PENDING') ON CONFLICT(lost_id,found_id) DO UPDATE SET score=excluded.score WHERE matches.status='PENDING'";
        try(PreparedStatement ps=c.prepareStatement(sql)){ps.setLong(1,lostId);ps.setLong(2,foundId);ps.setInt(3,score);ps.executeUpdate();}
    }
    public List<Match> findPending(Connection c) throws SQLException { return findByStatus(c,MatchStatus.PENDING); }
    public List<Match> findHistory() throws SQLException { try(Connection c=SQLiteConnection.open()){return findHistory(c);} }
    public List<Match> findHistory(Connection c) throws SQLException {
        try(PreparedStatement ps=c.prepareStatement("SELECT * FROM matches WHERE status IN ('CONFIRMED','REJECTED') ORDER BY COALESCE(decided_at,created_at) DESC,id DESC");ResultSet rs=ps.executeQuery()){return collect(rs);}
    }
    public Match findById(Connection c,long id) throws SQLException {
        try(PreparedStatement ps=c.prepareStatement("SELECT * FROM matches WHERE id=?")){ps.setLong(1,id);try(ResultSet rs=ps.executeQuery()){return rs.next()?map(rs):null;}}
    }
    public void deletePending(Connection c,long id) throws SQLException { try(PreparedStatement ps=c.prepareStatement("DELETE FROM matches WHERE id=? AND status='PENDING'")){ps.setLong(1,id);ps.executeUpdate();} }
    public void reject(Connection c,long id) throws SQLException {
        try(PreparedStatement ps=c.prepareStatement("UPDATE matches SET status='REJECTED',decided_at=CURRENT_TIMESTAMP WHERE id=? AND status='PENDING'")){ps.setLong(1,id);if(ps.executeUpdate()!=1)throw new SQLException("Решение по этой паре уже принято");}
    }
    public void confirm(Connection c,long id) throws SQLException {
        try(PreparedStatement ps=c.prepareStatement("UPDATE matches SET status='CONFIRMED',decided_at=CURRENT_TIMESTAMP WHERE id=? AND status='PENDING'")){ps.setLong(1,id);if(ps.executeUpdate()!=1)throw new SQLException("Решение по этой паре уже принято");}
    }
    public void rejectPendingInvolving(Connection c,long reportId,Long exceptMatchId) throws SQLException {
        String sql="UPDATE matches SET status='REJECTED',decided_at=CURRENT_TIMESTAMP WHERE status='PENDING' AND (lost_id=? OR found_id=?)"+(exceptMatchId==null?"":" AND id<>?");
        try(PreparedStatement ps=c.prepareStatement(sql)){ps.setLong(1,reportId);ps.setLong(2,reportId);if(exceptMatchId!=null)ps.setLong(3,exceptMatchId);ps.executeUpdate();}
    }
    private List<Match> findByStatus(Connection c,MatchStatus status) throws SQLException {try(PreparedStatement ps=c.prepareStatement("SELECT * FROM matches WHERE status=? ORDER BY score DESC,found_id ASC,id ASC")){ps.setString(1,status.name());try(ResultSet rs=ps.executeQuery()){return collect(rs);}}}
    private List<Match> collect(ResultSet rs) throws SQLException {List<Match> out=new ArrayList<>();while(rs.next())out.add(map(rs));return out;}
    private Match map(ResultSet rs) throws SQLException {
        String created=rs.getString("created_at"),decided=rs.getString("decided_at");
        if(created!=null&&created.length()==19)created=created.replace(' ','T'); if(decided!=null&&decided.length()==19)decided=decided.replace(' ','T');
        return new Match(rs.getLong("id"),rs.getLong("lost_id"),rs.getLong("found_id"),rs.getInt("score"),MatchStatus.valueOf(rs.getString("status")),
                created==null?null:LocalDateTime.parse(created),decided==null?null:LocalDateTime.parse(decided));
    }
}
