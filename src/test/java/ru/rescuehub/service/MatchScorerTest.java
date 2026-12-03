package ru.rescuehub.service;

import org.junit.jupiter.api.Test;
import ru.rescuehub.model.*;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class MatchScorerTest {
    private final LocalDate lostDate=LocalDate.of(2026,11,10);
    private Report report(long id,ReportKind kind,AnimalSpecies species,AnimalSize size,AnimalColor color,District district,LocalDate date,ReportStatus status){return new Report(id,kind,species,size,color,district,date,"Учебное описание животного","Учебный контакт",status,null);}
    private Report lost(){return report(1,ReportKind.LOST,AnimalSpecies.CAT,AnimalSize.MEDIUM,AnimalColor.GRAY,District.CENTER,lostDate,ReportStatus.OPEN);}
    private Report found(AnimalSpecies species,AnimalSize size,AnimalColor color,District district,LocalDate date){return report(2,ReportKind.FOUND,species,size,color,district,date,ReportStatus.OPEN);}
    @Test void identicalTraitsScoreOneHundred(){var s=MatchScorer.score(lost(),found(AnimalSpecies.CAT,AnimalSize.MEDIUM,AnimalColor.GRAY,District.CENTER,lostDate));assertEquals(100,s.orElseThrow().total());}
    @Test void assignmentExampleScoresEightyFive(){var s=MatchScorer.score(lost(),found(AnimalSpecies.CAT,AnimalSize.SMALL,AnimalColor.GRAY,District.CENTER,lostDate.plusDays(3))).orElseThrow();assertEquals(85,s.total());assertEquals(0,s.sizePoints());}
    @Test void differentDistrictExampleScoresFifty(){var s=MatchScorer.score(lost(),found(AnimalSpecies.CAT,AnimalSize.SMALL,AnimalColor.GRAY,District.NORTH,lostDate.plusDays(3))).orElseThrow();assertEquals(50,s.total());}
    @Test void differentDistrictAndColorScoresTwenty(){var s=MatchScorer.score(lost(),found(AnimalSpecies.CAT,AnimalSize.SMALL,AnimalColor.WHITE,District.NORTH,lostDate.plusDays(3))).orElseThrow();assertEquals(20,s.total());}
    @Test void dateWindowIncludesSevenDaysButNotEight(){assertEquals(20,MatchScorer.score(lost(),found(AnimalSpecies.CAT,AnimalSize.SMALL,AnimalColor.WHITE,District.NORTH,lostDate.plusDays(7))).orElseThrow().datePoints());assertEquals(0,MatchScorer.score(lost(),found(AnimalSpecies.CAT,AnimalSize.SMALL,AnimalColor.WHITE,District.NORTH,lostDate.plusDays(8))).orElseThrow().datePoints());}
    @Test void differentSpeciesAreNotEligible(){assertTrue(MatchScorer.score(lost(),found(AnimalSpecies.DOG,AnimalSize.MEDIUM,AnimalColor.GRAY,District.CENTER,lostDate)).isEmpty());}
    @Test void reversedKindsAreNotEligible(){Report wrongKind=report(3,ReportKind.LOST,AnimalSpecies.CAT,AnimalSize.MEDIUM,AnimalColor.GRAY,District.CENTER,lostDate,ReportStatus.OPEN);assertTrue(MatchScorer.score(lost(),wrongKind).isEmpty());}
    @Test void foundDateBeforeLostIsNotEligible(){assertTrue(MatchScorer.score(lost(),found(AnimalSpecies.CAT,AnimalSize.MEDIUM,AnimalColor.GRAY,District.CENTER,lostDate.minusDays(1))).isEmpty());}
    @Test void resolvedReportIsNotEligible(){Report closed=report(1,ReportKind.LOST,AnimalSpecies.CAT,AnimalSize.MEDIUM,AnimalColor.GRAY,District.CENTER,lostDate,ReportStatus.RESOLVED);assertFalse(MatchScorer.eligible(closed,found(AnimalSpecies.CAT,AnimalSize.MEDIUM,AnimalColor.GRAY,District.CENTER,lostDate)));}
}
