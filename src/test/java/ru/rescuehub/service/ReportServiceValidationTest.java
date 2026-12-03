package ru.rescuehub.service;

import org.junit.jupiter.api.Test;
import ru.rescuehub.model.*;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class ReportServiceValidationTest {
    private ReportInput valid(){return new ReportInput(null,ReportKind.LOST,AnimalSpecies.CAT,AnimalSize.MEDIUM,AnimalColor.GRAY,District.CENTER,LocalDate.now(),"Серая кошка с белой лапой","Учебный контакт");}
    @Test void rejectsFutureDate(){ReportInput i=valid();assertThrows(IllegalArgumentException.class,()->ReportService.validate(new ReportInput(null,i.kind(),i.species(),i.size(),i.color(),i.district(),LocalDate.now().plusDays(1),i.description(),i.contact())));}
    @Test void rejectsWhitespaceOnlyDescription(){ReportInput i=valid();assertThrows(IllegalArgumentException.class,()->ReportService.validate(new ReportInput(null,i.kind(),i.species(),i.size(),i.color(),i.district(),i.eventDate(),"          ",i.contact())));}
    @Test void trimsAreAcceptedWhenMeaningfulTextMeetsMinimum(){ReportInput i=valid();assertDoesNotThrow(()->ReportService.validate(new ReportInput(null,i.kind(),i.species(),i.size(),i.color(),i.district(),i.eventDate(),"  Достаточно подробное описание  ","  Учебный контакт  ")));}
}
