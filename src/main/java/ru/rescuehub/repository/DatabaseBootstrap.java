package ru.rescuehub.repository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseBootstrap {
    private DatabaseBootstrap() { }

    public static void initialize() throws SQLException {
        try (Connection connection = SQLiteConnection.open()) { initialize(connection, true); }
    }

    public static void initialize(Connection connection, boolean seedWhenEmpty) throws SQLException {
        runScript(connection, "/db/schema.sql");
        if (seedWhenEmpty) {
            try (Statement s = connection.createStatement(); var rs = s.executeQuery("SELECT COUNT(*) FROM reports")) {
                if (rs.next() && rs.getLong(1) == 0) runScript(connection, "/db/seed.sql");
            }
        }
    }

    private static void runScript(Connection connection, String resource) throws SQLException {
        try (InputStream in = DatabaseBootstrap.class.getResourceAsStream(resource)) {
            if (in == null) throw new SQLException("Не найден ресурс базы: " + resource);
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            try (Statement statement = connection.createStatement()) {
                for (String part : sql.split(";")) if (!part.isBlank()) statement.execute(part.trim());
            }
        } catch (IOException e) { throw new SQLException("Не удалось прочитать SQL-сценарий", e); }
    }
}
