package ru.rescuehub.repository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class SQLiteConnection {
    private SQLiteConnection() { }

    public static Connection open() throws SQLException {
        String configured = System.getProperty("rescuehub.db");
        Path file = configured == null || configured.isBlank()
                ? Path.of(System.getProperty("user.home"), ".rescue-hub", "rescue-hub.sqlite")
                : Path.of(configured);
        try { Files.createDirectories(file.toAbsolutePath().getParent()); }
        catch (Exception e) { throw new SQLException("Не удалось создать папку локальной базы", e); }
        return open("jdbc:sqlite:" + file.toAbsolutePath());
    }

    public static Connection open(String jdbcUrl) throws SQLException {
        Connection connection = DriverManager.getConnection(jdbcUrl);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("PRAGMA busy_timeout = 5000");
        }
        return connection;
    }
}
