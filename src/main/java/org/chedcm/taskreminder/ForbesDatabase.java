package org.chedcm.taskreminder;

import org.sqlite.SQLiteConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ForbesDatabase {
    private final Path path;

    public ForbesDatabase(Path path) {
        this.path = path.toAbsolutePath().normalize();
    }

    public Connection open() throws IOException, SQLException {
        Files.createDirectories(path.getParent());

        var config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        return DriverManager.getConnection("jdbc:sqlite:" + path, config.toProperties());
    }

    void createTables(Connection connection) throws SQLException {
        try (var statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS countries (
                        id INTEGER PRIMARY KEY,
                        name TEXT NOT NULL UNIQUE
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS industries (
                        id INTEGER PRIMARY KEY,
                        name TEXT NOT NULL UNIQUE
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS billionaires (
                        id INTEGER PRIMARY KEY,
                        rank INTEGER NOT NULL,
                        name TEXT NOT NULL,
                        capital_hundredths INTEGER NOT NULL,
                        age INTEGER NOT NULL,
                        source TEXT NOT NULL,
                        country_id INTEGER NOT NULL REFERENCES countries(id),
                        industry_id INTEGER NOT NULL REFERENCES industries(id)
                    )
                    """);
        }
    }
}
