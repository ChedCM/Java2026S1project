package org.chedcm.taskreminder;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ForbesCsvReader {
    private static final List<String> HEADERS = List.of(
            "Rank", "Name", "Networth", "Age", "Country", "Source", "Industry"
    );

    private final Path path;

    public ForbesCsvReader(Path path) {
        this.path = path;
    }

    public List<Billionaire> read() throws IOException {
        var format = CSVFormat.RFC4180.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setTrim(true)
                .get();
        var billionaires = new ArrayList<Billionaire>();

        try (var input = Files.newBufferedReader(path, StandardCharsets.UTF_8);
             var records = format.parse(input)) {
            if (!records.getHeaderNames().equals(HEADERS)) {
                throw new IOException("Unexpected columns in " + path);
            }

            for (var record : records) {
                billionaires.add(toBillionaire(record));
            }
        } catch (UncheckedIOException failure) {
            throw failure.getCause();
        }
        return billionaires;
    }

    public void print() throws IOException {
        Files.copy(path, System.out);
    }

    private Billionaire toBillionaire(CSVRecord record) throws IOException {
        if (!record.isConsistent()) {
            throw new IOException("Wrong column count in CSV record " + record.getRecordNumber());
        }

        try {
            return new Billionaire(
                    Integer.parseInt(record.get("Rank")),
                    record.get("Name"),
                    new BigDecimal(record.get("Networth")),
                    Integer.parseInt(record.get("Age")),
                    record.get("Country"),
                    record.get("Source"),
                    record.get("Industry")
            );
        } catch (NumberFormatException failure) {
            throw new IOException("Invalid number in CSV record " + record.getRecordNumber(), failure);
        }
    }
}
