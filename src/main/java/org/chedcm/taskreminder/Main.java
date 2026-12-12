package org.chedcm.taskreminder;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class Main {
    public static void main(String[] args) throws IOException, SQLException {
        var reader = new ForbesCsvReader(Path.of("..", "task", "Forbes.csv"));
        var database = new ForbesDatabase(Path.of("build", "forbes.db"));

        var importer = new BillionaireImporter(database);
        importer.replaceAll(reader.read());

        var console = new ConsoleReport(new PrintWriter(System.out, true, StandardCharsets.UTF_8));
        List<CountryTotal> countryTotals;
        try (var connection = database.open()) {
            var reports = new ForbesReports(connection);
            countryTotals = reports.capitalByCountry();
            console.printCapitalByCountry(countryTotals);
            console.printYoungestInFrance(reports.youngestInFranceOverTenBillion());
            console.printRichestInUnitedStatesEnergy(reports.richestInUnitedStatesEnergy());
        }

        if (!GraphicsEnvironment.isHeadless()) {
            SwingUtilities.invokeLater(() -> showCapitalChart(countryTotals));
        }
    }

    private static void showCapitalChart(List<CountryTotal> countryTotals) {
        var scrollPane = new JScrollPane(createCapitalChart(countryTotals));
        scrollPane.getVerticalScrollBar().setUnitIncrement(24);

        var window = new JFrame("Суммарный капитал по странам (млрд долл. США)");
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.add(scrollPane);
        window.setSize(760, 600);
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    private static JPanel createCapitalChart(List<CountryTotal> countryTotals) {
        var chart = new JPanel(new GridLayout(0, 1, 0, 4));
        chart.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        double largestCapital = countryTotals.stream()
                .mapToDouble(total -> total.capitalBillions().doubleValue())
                .max()
                .orElse(0);
        var capitalFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("ru-RU"));

        for (var total : countryTotals) {
            var country = new JLabel(total.country());
            country.setPreferredSize(new Dimension(165, 20));

            var bar = new JProgressBar(0, 400);
            double capitalShare = largestCapital > 0 ? total.capitalBillions().doubleValue() / largestCapital : 0;
            bar.setValue((int) Math.ceil(capitalShare * bar.getMaximum()));

            var capital = new JLabel(capitalFormat.format(total.capitalBillions()), JLabel.RIGHT);
            capital.setPreferredSize(new Dimension(90, 20));

            var row = new JPanel(new BorderLayout(8, 0));
            row.add(country, BorderLayout.WEST);
            row.add(bar, BorderLayout.CENTER);
            row.add(capital, BorderLayout.EAST);
            chart.add(row);
        }
        return chart;
    }
}
