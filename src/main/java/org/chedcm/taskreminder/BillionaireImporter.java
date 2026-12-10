package org.chedcm.taskreminder;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class BillionaireImporter {
    private final ForbesDatabase database;

    public BillionaireImporter(ForbesDatabase database) {
        this.database = database;
    }

    public void replaceAll(List<Billionaire> billionaires) throws IOException, SQLException {
        try (var connection = database.open()) {
            connection.setAutoCommit(false);
            try {
                database.createTables(connection);
                clearTables(connection);
                insertAll(connection, billionaires);
                connection.commit();
            } catch (SQLException | RuntimeException failure) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    failure.addSuppressed(rollbackFailure);
                }
                throw failure;
            }
        }
    }

    private void clearTables(Connection connection) throws SQLException {
        try (var statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM billionaires");
            statement.executeUpdate("DELETE FROM countries");
            statement.executeUpdate("DELETE FROM industries");
        }
    }

    private void insertAll(Connection connection, List<Billionaire> billionaires) throws SQLException {
        try (var country = connection.prepareStatement("""
                INSERT INTO countries (name) VALUES (?) ON CONFLICT(name) DO NOTHING
                """); var industry = connection.prepareStatement("""
                INSERT INTO industries (name) VALUES (?) ON CONFLICT(name) DO NOTHING
                """); var person = connection.prepareStatement("""
                INSERT INTO billionaires (
                    rank, name, capital_hundredths, age, source, country_id, industry_id
                )
                VALUES (
                    :rank, :name, :capital_hundredths, :age, :source,
                    (SELECT id FROM countries WHERE name = :country_name),
                    (SELECT id FROM industries WHERE name = :industry_name)
                )
                """)) {
            for (var billionaire : billionaires) {
                country.setString(1, billionaire.country());
                country.addBatch();

                industry.setString(1, billionaire.industry());
                industry.addBatch();

                person.setInt(1, billionaire.rank());
                person.setString(2, billionaire.name());
                person.setLong(3, billionaire.netWorthBillions().movePointRight(2).longValueExact());
                person.setInt(4, billionaire.age());
                person.setString(5, billionaire.source());
                person.setString(6, billionaire.country());
                person.setString(7, billionaire.industry());
                person.addBatch();
            }

            country.executeBatch();
            industry.executeBatch();
            person.executeBatch();
        }
    }
}
