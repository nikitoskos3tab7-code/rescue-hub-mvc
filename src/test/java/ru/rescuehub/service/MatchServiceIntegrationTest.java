package ru.rescuehub.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.rescuehub.model.*;
import ru.rescuehub.repository.*;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class MatchServiceIntegrationTest {
    @TempDir Path temp;
    private String previousDb;private ReportRepository reports;private MatchRepository matches;private MatchService service;private ReportService reportService;
    @BeforeEach void setup()throws Exception{
        previousDb=System.getProperty("rescuehub.db");System.setProperty("rescuehub.db",temp.resolve("integration.sqlite").toString());
        try(Connection c=SQLiteConnection.open()){DatabaseBootstrap.initialize(c,false);}
        reports=new ReportRepository();matches=new MatchRepository();service=new MatchService(reports,matches);reportService=new ReportService(reports,service);
    }
    @AfterEach void cleanup(){if(previousDb==null)System.clearProperty("rescuehub.db");else System.setProperty("rescuehub.db",previousDb);}
    private ReportInput input(ReportKind kind,String color,String size,String district,int daysAgo){return new ReportInput(null,kind,AnimalSpecies.CAT,AnimalSize.valueOf(size),AnimalColor.valueOf(color),District.valueOf(district),LocalDate.now().minusDays(daysAgo),"Описание учебного животного","Учебный контакт: тест");}
    @Test void repeatedSearchDoesNotDuplicateAndConfirmedPairResolvesBothAndRejectsCompetitors()throws Exception{
        Report lost=reportService.create(input(ReportKind.LOST,"GRAY","MEDIUM","CENTER",4));
        Report foundA=reportService.create(input(ReportKind.FOUND,"GRAY","MEDIUM","CENTER",3));
        Report foundB=reportService.create(input(ReportKind.FOUND,"GRAY","SMALL","CENTER",2));
        Report foundC=reportService.create(input(ReportKind.FOUND,"GRAY","MEDIUM","NORTH",1));
        assertEquals(3,service.findMatchesForReport(lost.id()).size());assertEquals(3,service.findMatchesForReport(lost.id()).size());
        MatchView best=service.pending().get(0);service.confirm(best.match().id());
        assertEquals(ReportStatus.RESOLVED,reports.findById(lost.id()).status());assertEquals(ReportStatus.RESOLVED,reports.findById(best.found().id()).status());
        var history=service.history();assertEquals(3,history.size());assertEquals(2,history.stream().filter(v->v.match().status()==MatchStatus.REJECTED).count());
        for(Report alternative:java.util.List.of(foundA,foundB,foundC))if(alternative.id()!=best.found().id())assertEquals(ReportStatus.OPEN,reports.findById(alternative.id()).status());
    }
    @Test void failureBeforeCommitRollsBackEveryStateChange()throws Exception{
        Report lost=reportService.create(input(ReportKind.LOST,"GRAY","MEDIUM","CENTER",2));Report found=reportService.create(input(ReportKind.FOUND,"GRAY","MEDIUM","CENTER",1));
        MatchView candidate=service.findMatchesForReport(lost.id()).get(0);
        assertThrows(IllegalStateException.class,()->service.confirm(candidate.match().id(),()->{throw new IllegalStateException("forced rollback test");}));
        assertEquals(ReportStatus.OPEN,reports.findById(lost.id()).status());assertEquals(ReportStatus.OPEN,reports.findById(found.id()).status());
        assertEquals(MatchStatus.PENDING,service.pending().get(0).match().status());
    }
    @Test void rejectedPairDoesNotReturnToPendingAfterAnotherSearch()throws Exception{
        Report lost=reportService.create(input(ReportKind.LOST,"GRAY","MEDIUM","CENTER",2));reportService.create(input(ReportKind.FOUND,"GRAY","MEDIUM","CENTER",1));
        MatchView candidate=service.findMatchesForReport(lost.id()).get(0);service.reject(candidate.match().id());service.refreshAllPending();
        assertTrue(service.pending().isEmpty());assertEquals(MatchStatus.REJECTED,service.history().get(0).match().status());assertEquals(ReportStatus.OPEN,reports.findById(lost.id()).status());
    }
    @Test void secondConfirmationIsRejected()throws Exception{
        Report lost=reportService.create(input(ReportKind.LOST,"GRAY","MEDIUM","CENTER",2));reportService.create(input(ReportKind.FOUND,"GRAY","MEDIUM","CENTER",1));
        MatchView candidate=service.findMatchesForReport(lost.id()).get(0);service.confirm(candidate.match().id());assertThrows(IllegalStateException.class,()->service.confirm(candidate.match().id()));
    }
    @Test void fiftyPointCandidateIsIncludedAndTwentyPointPairIsExcluded()throws Exception{
        Report lost=reportService.create(input(ReportKind.LOST,"GRAY","MEDIUM","CENTER",4));
        reportService.create(input(ReportKind.FOUND,"GRAY","SMALL","NORTH",1));
        reportService.create(input(ReportKind.FOUND,"WHITE","SMALL","NORTH",1));
        var candidates=service.findMatchesForReport(lost.id());assertEquals(1,candidates.size());assertEquals(50,candidates.get(0).match().score());
    }
    @Test void foreignKeysAreEnabledForEveryConnection()throws Exception{try(Connection c=SQLiteConnection.open();var s=c.createStatement();var rs=s.executeQuery("PRAGMA foreign_keys")){assertTrue(rs.next());assertEquals(1,rs.getInt(1));}}
}
