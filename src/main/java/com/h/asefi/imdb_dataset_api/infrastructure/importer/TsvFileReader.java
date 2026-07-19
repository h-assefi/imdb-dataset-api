package com.h.asefi.imdb_dataset_api.infrastructure.importer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.zip.GZIPInputStream;

public final class TsvFileReader {

    private TsvFileReader() {
    }

    public static long streamBatches(Path file, int batchSize, Consumer<java.util.List<String[]>> batchHandler)
            throws IOException {
        if (!Files.exists(file)) {
            return 0L;
        }
        long count = 0;
        try (InputStream raw = Files.newInputStream(file);
             InputStream in = file.toString().endsWith(".gz") ? new GZIPInputStream(raw, 1 << 16) : raw;
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8), 1 << 16)) {

            String header = reader.readLine(); // discard header line
            if (header == null) {
                return 0L;
            }

            java.util.List<String[]> batch = new java.util.ArrayList<>(batchSize);
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty()) continue;
                batch.add(line.split("\t", -1));
                count++;
                if (batch.size() >= batchSize) {
                    batchHandler.accept(batch);
                    batch = new java.util.ArrayList<>(batchSize);
                }
            }
            if (!batch.isEmpty()) {
                batchHandler.accept(batch);
            }
        }
        return count;
    }

    public static boolean isNull(String value) {
        return value == null || value.isEmpty() || "\\N".equals(value);
    }

    public static Integer parseIntOrNull(String value) {
        if (isNull(value)) return null;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Double parseDoubleOrNull(String value) {
        if (isNull(value)) return null;
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
