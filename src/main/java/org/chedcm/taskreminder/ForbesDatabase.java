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
}
