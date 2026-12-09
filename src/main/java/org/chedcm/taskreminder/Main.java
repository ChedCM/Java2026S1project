package org.chedcm.taskreminder;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws IOException, SQLException {
        var database = new ForbesDatabase(Path.of("build", "forbes.db"));
        try (var connection = database.open()) {
            System.err.println("SQLite: " + connection.getMetaData().getURL());
        }

        var reader = new ForbesCsvReader(Path.of("..", "task", "Forbes.csv"));
        reader.print();
    }
}
