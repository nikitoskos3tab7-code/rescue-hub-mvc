package ru.rescuehub.service;

import ru.rescuehub.model.*;
import ru.rescuehub.repository.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ReportService {
    private final ReportRepository reports;
    private final MatchService matches;
    public ReportService(ReportRepository reports, MatchService matches) { this.reports=reports; this.matches=matches; }

    public Report create(ReportInput input) throws SQLException {
        validate(input);
        try(Connection c=SQLiteConnection.open()){return reports.insert(c,input);}
    }
    public Report update(ReportInput input) throws SQLException {
        validate(input); if(input.id()==null) throw new IllegalArgumentException("Не указан номер объявления");
        try(Connection c=SQLiteConnection.open()) {
            c.setAutoCommit(false);
            try {
                Report old=reports.findById(c,input.id());
                if(old==null||old.status()!=ReportStatus.OPEN) throw new IllegalStateException("Редактировать можно только активное объявление");
                reports.updateEditable(c,input);
                matches.refreshPending(c);
                c.commit();
                return reports.findById(c,input.id());
            } catch(Exception e) { c.rollback(); throw sqlOrRuntime(e); }
        }
    }
    public void archive(long id) throws SQLException {
        try(Connection c=SQLiteConnection.open()) {
            c.setAutoCommit(false);
            try { reports.archive(c,id); matches.rejectPendingForReport(c,id); c.commit(); }
            catch(Exception e) { c.rollback(); throw sqlOrRuntime(e); }
        }
    }
    public List<Report> list(ReportFilter filter) throws SQLException { return reports.findAll(filter); }
    public Report get(long id) throws SQLException { return reports.findById(id); }
    public DashboardStats stats() throws SQLException { return reports.stats(); }

    public static void validate(ReportInput input) {
        if(input==null) throw new IllegalArgumentException("Заполните поля объявления");
        if(input.kind()==null||input.species()==null||input.size()==null||input.color()==null||input.district()==null)
            throw new IllegalArgumentException("Выберите тип, вид, размер, окрас и район");
        if(input.eventDate()==null) throw new IllegalArgumentException("Укажите дату происшествия");
        if(input.eventDate().isAfter(LocalDate.now())) throw new IllegalArgumentException("Дата не может быть в будущем");
        String description=input.description()==null?"":input.description().trim();
        if(description.length()<10||description.length()>500) throw new IllegalArgumentException("Описание должно содержать от 10 до 500 символов");
        String contact=input.contact()==null?"":input.contact().trim();
        if(contact.length()<3||contact.length()>80) throw new IllegalArgumentException("Учебный контакт должен содержать от 3 до 80 символов");
    }
    private RuntimeException sqlOrRuntime(Exception e) throws SQLException { if(e instanceof SQLException sql) throw sql; if(e instanceof RuntimeException runtime) return runtime; return new IllegalStateException(e); }
}
