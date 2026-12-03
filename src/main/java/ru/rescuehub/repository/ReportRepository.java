package ru.rescuehub.repository;

import ru.rescuehub.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReportRepository {
    private static final String COLUMNS = "id,kind,species,size,color,district,event_date,description,contact,status,created_at";

    public List<Report> findAll(ReportFilter filter) throws SQLException {
        try (Connection c = SQLiteConnection.open()) { return findAll(c, filter); }
    }
    public List<Report> findAll(Connection c, ReportFilter filter) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT " + COLUMNS + " FROM reports WHERE kind=?");
        List<Object> values = new ArrayList<>(); values.add(filter.kind().name());
        if (filter.status() != null) { sql.append(" AND status=?"); values.add(filter.status().name()); }
        if (filter.district() != null) { sql.append(" AND district=?"); values.add(filter.district().name()); }
        if (filter.species() != null) { sql.append(" AND species=?"); values.add(filter.species().name()); }
        if (filter.query() != null && !filter.query().isBlank()) { sql.append(" AND description LIKE ? COLLATE NOCASE"); values.add("%" + filter.query().trim() + "%"); }
        sql.append(" ORDER BY event_date ").append(filter.newestFirst() ? "DESC" : "ASC").append(", id ASC");
        try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
            bind(ps, values); try (ResultSet rs = ps.executeQuery()) { List<Report> result = new ArrayList<>(); while (rs.next()) result.add(map(rs)); return result; }
        }
    }
    public List<Report> findAll(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + COLUMNS + " FROM reports ORDER BY id"); ResultSet rs = ps.executeQuery()) {
            List<Report> result = new ArrayList<>(); while (rs.next()) result.add(map(rs)); return result;
        }
    }
    public Report findById(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + COLUMNS + " FROM reports WHERE id=?")) {
            ps.setLong(1,id); try (ResultSet rs=ps.executeQuery()) { return rs.next()?map(rs):null; }
        }
    }
    public Report findById(long id) throws SQLException { try (Connection c=SQLiteConnection.open()) { return findById(c,id); } }
    public Report insert(Connection c, ReportInput input) throws SQLException {
        String sql="INSERT INTO reports(kind,species,size,color,district,event_date,description,contact,status) VALUES(?,?,?,?,?,?,?,?,'OPEN')";
        try (PreparedStatement ps=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1,input.kind().name()); ps.setString(2,input.species().name()); ps.setString(3,input.size().name());
            ps.setString(4,input.color().name()); ps.setString(5,input.district().name()); ps.setString(6,input.eventDate().toString());
            ps.setString(7,input.description().trim()); ps.setString(8,input.contact().trim()); ps.executeUpdate();
            try (ResultSet keys=ps.getGeneratedKeys()) { if(keys.next()) return findById(c,keys.getLong(1)); }
        }
        throw new SQLException("SQLite не вернула id нового объявления");
    }
    public void updateEditable(Connection c, ReportInput input) throws SQLException {
        String sql="UPDATE reports SET kind=?,species=?,size=?,color=?,district=?,event_date=?,description=?,contact=? WHERE id=? AND status='OPEN'";
        try (PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setString(1,input.kind().name()); ps.setString(2,input.species().name()); ps.setString(3,input.size().name());
            ps.setString(4,input.color().name()); ps.setString(5,input.district().name()); ps.setString(6,input.eventDate().toString());
            ps.setString(7,input.description().trim()); ps.setString(8,input.contact().trim()); ps.setLong(9,input.id());
            if(ps.executeUpdate()!=1) throw new SQLException("Объявление уже изменено или недоступно для редактирования");
        }
    }
    public void markResolved(Connection c,long id) throws SQLException {
        try(PreparedStatement ps=c.prepareStatement("UPDATE reports SET status='RESOLVED' WHERE id=? AND status='OPEN'")) { ps.setLong(1,id); if(ps.executeUpdate()!=1) throw new SQLException("Объявление уже не активно"); }
    }
    public void archive(Connection c,long id) throws SQLException {
        try(PreparedStatement ps=c.prepareStatement("UPDATE reports SET status='ARCHIVED' WHERE id=? AND status='OPEN'")) { ps.setLong(1,id); if(ps.executeUpdate()!=1) throw new SQLException("Архивировать можно только активное объявление"); }
    }
    public DashboardStats stats() throws SQLException {
        String sql="SELECT SUM(CASE WHEN kind='LOST' AND status='OPEN' THEN 1 ELSE 0 END),SUM(CASE WHEN kind='FOUND' AND status='OPEN' THEN 1 ELSE 0 END) FROM reports";
        try(Connection c=SQLiteConnection.open(); Statement s=c.createStatement(); ResultSet rs=s.executeQuery(sql)) {
            long lost=rs.getLong(1), found=rs.getLong(2); long pending=scalar(c,"SELECT COUNT(*) FROM matches WHERE status='PENDING'");
            long resolved=scalar(c,"SELECT COUNT(*) FROM matches WHERE status='CONFIRMED'"); return new DashboardStats(lost,found,pending,resolved);
        }
    }
    private long scalar(Connection c,String sql) throws SQLException { try(Statement s=c.createStatement();ResultSet rs=s.executeQuery(sql)){return rs.next()?rs.getLong(1):0;} }
    private void bind(PreparedStatement ps,List<Object> values) throws SQLException { for(int i=0;i<values.size();i++) ps.setObject(i+1,values.get(i)); }
    private Report map(ResultSet rs) throws SQLException {
        String created=rs.getString("created_at"); if(created!=null&&created.length()==19) created=created.replace(' ','T');
        return new Report(rs.getLong("id"),ReportKind.valueOf(rs.getString("kind")),AnimalSpecies.valueOf(rs.getString("species")),
                AnimalSize.valueOf(rs.getString("size")),AnimalColor.valueOf(rs.getString("color")),District.valueOf(rs.getString("district")),
                LocalDate.parse(rs.getString("event_date")),rs.getString("description"),rs.getString("contact"),ReportStatus.valueOf(rs.getString("status")),
                created==null?null:LocalDateTime.parse(created));
    }
}
