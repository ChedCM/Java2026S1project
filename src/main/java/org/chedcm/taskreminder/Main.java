package org.chedcm.taskreminder;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws IOException, SQLException {
        var reader = new ForbesCsvReader(Path.of("..", "task", "Forbes.csv"));
        var database = new ForbesDatabase(Path.of("build", "forbes.db"));

        var importer = new BillionaireImporter(database);
        importer.replaceAll(reader.read());

        var console = new ConsoleReport(new PrintWriter(System.out, true, StandardCharsets.UTF_8));
        try (var connection = database.open()) {
            var reports = new ForbesReports(connection);
            console.printCapitalByCountry(reports.capitalByCountry());
            console.printYoungestInFrance(reports.youngestInFranceOverTenBillion());
            console.printRichestInUnitedStatesEnergy(reports.richestInUnitedStatesEnergy());
        }
    }
}
