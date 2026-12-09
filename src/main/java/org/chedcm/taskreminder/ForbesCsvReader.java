package org.chedcm.taskreminder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ForbesCsvReader {
    private final Path path;

    public ForbesCsvReader(Path path) {
        this.path = path;
    }

    public void print() throws IOException {
        Files.copy(path, System.out);
    }
}
