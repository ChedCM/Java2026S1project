package org.chedcm.taskreminder;

import java.io.PrintWriter;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ConsoleReport {
    private final PrintWriter output;
    private final NumberFormat capitalFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("ru-RU"));

    public ConsoleReport(PrintWriter output) {
        this.output = output;
    }

    public void printCapitalByCountry(List<CountryTotal> totals) {
        output.println("Суммарный капитал по странам (млрд долл. США)");
        output.printf("%-30s %15s%n", "Страна", "Капитал");
        for (var total : totals) {
            output.printf("%-30s %15s%n", total.country(), capitalFormat.format(total.capitalBillions()));
        }
    }

    public void printYoungestInFrance(Optional<Billionaire> result) {
        output.println();
        output.println("Самый молодой миллиардер Франции с капиталом свыше 10 млрд долл. США");
        if (result.isEmpty()) {
            output.println("Подходящих участников нет.");
            return;
        }

        var billionaire = result.orElseThrow();
        output.println("Имя: " + billionaire.name());
        output.println("Возраст: " + billionaire.age());
        output.println("Капитал: " + capitalFormat.format(billionaire.netWorthBillions()) + " млрд долл. США");
    }

    public void printRichestInUnitedStatesEnergy(Optional<Billionaire> result) {
        output.println();
        output.println("Самый богатый участник из США в отрасли Energy");
        if (result.isEmpty()) {
            output.println("Подходящих участников нет.");
            return;
        }

        var billionaire = result.orElseThrow();
        output.println("Имя: " + billionaire.name());
        output.println("Источник капитала: " + billionaire.source());
        output.println("Капитал: " + capitalFormat.format(billionaire.netWorthBillions()) + " млрд долл. США");
    }
}
