package org.chedcm.taskreminder;

import java.io.IOException;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws IOException {
        var reader = new ForbesCsvReader(Path.of("..", "task", "Forbes.csv"));
        reader.print();
    }
}
