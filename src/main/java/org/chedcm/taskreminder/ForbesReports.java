package org.chedcm.taskreminder;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ForbesReports {
    private static final String BILLIONAIRE_DETAILS = """
            SELECT billionaires.rank,
                   billionaires.name,
                   billionaires.capital_hundredths,
                   billionaires.age,
                   countries.name AS country,
                   billionaires.source,
                   industries.name AS industry
            FROM billionaires
            JOIN countries ON billionaires.country_id = countries.id
            JOIN industries ON billionaires.industry_id = industries.id
            """;

    private final Connection connection;

    public ForbesReports(Connection connection) {
        this.connection = connection;
    }

    public List<CountryTotal> capitalByCountry() throws SQLException {
        var query = """
                SELECT countries.name AS country,
                       SUM(billionaires.capital_hundredths) AS total_capital_hundredths
                FROM billionaires
                JOIN countries ON billionaires.country_id = countries.id
                GROUP BY countries.id, countries.name
                ORDER BY total_capital_hundredths DESC, countries.name
                """;

        var totals = new ArrayList<CountryTotal>();
        try (var statement = connection.createStatement();
             var rows = statement.executeQuery(query)) {
            while (rows.next()) {
                totals.add(new CountryTotal(
                        rows.getString("country"),
                        BigDecimal.valueOf(rows.getLong("total_capital_hundredths"), 2)
                ));
            }
        }
        return totals;
    }

    public Optional<Billionaire> youngestInFranceOverTenBillion() throws SQLException {
        return findFirstBillionaire(BILLIONAIRE_DETAILS + """
                WHERE countries.name = 'France'
                  AND billionaires.capital_hundredths > 10 * 100
                ORDER BY billionaires.age, billionaires.capital_hundredths DESC, billionaires.id
                LIMIT 1
                """);
    }

    public Optional<Billionaire> richestInUnitedStatesEnergy() throws SQLException {
        return findFirstBillionaire(BILLIONAIRE_DETAILS + """
                WHERE countries.name = 'United States'
                  AND industries.name = 'Energy'
                ORDER BY billionaires.capital_hundredths DESC, billionaires.id
                LIMIT 1
                """);
    }

    private Optional<Billionaire> findFirstBillionaire(String query) throws SQLException {
        try (var statement = connection.createStatement();
             var rows = statement.executeQuery(query)) {
            if (!rows.next()) {
                return Optional.empty();
            }
            return Optional.of(new Billionaire(
                    rows.getInt("rank"),
                    rows.getString("name"),
                    BigDecimal.valueOf(rows.getLong("capital_hundredths"), 2),
                    rows.getInt("age"),
                    rows.getString("country"),
                    rows.getString("source"),
                    rows.getString("industry")
            ));
        }
    }
}
