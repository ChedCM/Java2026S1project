package org.chedcm.taskreminder;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws IOException, SQLException {
        var reader = new ForbesCsvReader(Path.of("..", "task", "Forbes.csv"));
        var billionaires = reader.read();

        var databasePath = Path.of("build", "forbes.db");
        var importer = new BillionaireImporter(new ForbesDatabase(databasePath));
        importer.replaceAll(billionaires);

        System.err.println("SQLite: " + databasePath.toAbsolutePath() + " (" + billionaires.size() + " records)");
        reader.print();
    }
}
