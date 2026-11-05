package com.studentperformance.util;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Utility class for exporting tabular data into CSV format.
 * Layer: Util
 */
public class CsvExporter {

    private CsvExporter() {
        // Prevent instantiation
    }

    /**
     * Exports rows of string arrays to a CSV file.
     *
     * @param data list of rows where each row is an array of cell values
     * @param filePath destination file path
     * @throws IOException if writing fails
     */
    public static void exportToCsv(List<String[]> data, String filePath) throws IOException {
        if (data == null || data.isEmpty()) {
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, StandardCharsets.UTF_8))) {
            for (String[] row : data) {
                StringBuilder line = new StringBuilder();
                for (int i = 0; i < row.length; i++) {
                    String value = (row[i] != null) ? row[i] : "";
                    if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
                        value = "\"" + value.replace("\"", "\"\"") + "\"";
                    }
                    line.append(value);
                    if (i < row.length - 1) {
                        line.append(",");
                    }
                }
                writer.write(line.toString());
                writer.newLine();
            }
        }
    }
}
