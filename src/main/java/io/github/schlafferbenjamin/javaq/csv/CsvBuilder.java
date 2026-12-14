package io.github.schlafferbenjamin.javaq.csv;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.RecordComponent;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public final class CsvBuilder {
    private final Path targetPath;
    private final boolean appendMode;
    private char delimiter = ',';
    private Charset charset = StandardCharsets.UTF_8;
    private List<String> headers;

    public CsvBuilder(String filePath) {
        this(Path.of(filePath), false);
    }

    private CsvBuilder(Path targetPath, boolean appendMode) {
        this.targetPath = targetPath;
        this.appendMode = appendMode;
    }

    public static CsvBuilder append(String filePath) {
        return new CsvBuilder(Path.of(filePath), true);
    }

    public CsvBuilder delimiter(char delimiter) {
        this.delimiter = delimiter;
        return this;
    }
    
    public CsvBuilder charset(Charset charset) {
        this.charset = charset;
        return this;
    }

    public CsvBuilder headers(String... headers) {
        this.headers = List.of(headers);
        return this;
    }


    /**
     * Writes raw string rows to the CSV file.
     *
     * @param rows the rows of string values to write
     * @return the {@link Path} of the file that was written
     */
    public Path writeRows(List<List<String>> rows) {
        Path output = appendMode ? targetPath : resolveAvailablePath(targetPath);
        try {
            if (output.getParent() != null) {
                Files.createDirectories(output.getParent());
            }
            boolean writeHeader = headers != null && (!appendMode || !Files.exists(output) || Files.size(output) == 0);

            try (BufferedWriter writer = Files.newBufferedWriter(
                    output,
                    charset,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND)) {

                if (writeHeader) {
                    writer.write(formatRow(headers));
                    writer.newLine();
                }
                for (List<String> row : rows) {
                    writer.write(formatRow(row));
                    writer.newLine();
                }
            }
            return output;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to write CSV to " + output, e);
        }
    }

    
    /**
     * Exports a list of Java {@code record} instances to CSV, automatically inferring
     * column headers from the record component names unless custom headers were set.
     * Supports public, package-private, and method-local records.
     *
     * @param <T>     the record type
     * @param records the records to export
     * @return the {@link Path} of the file that was written
     */
    public <T extends Record> Path writeRecords(List<T> records) {
        if (records.isEmpty()) {
            return writeRows(List.of());
        }
        Class<?> recordClass = records.get(0).getClass();
        RecordComponent[] components = recordClass.getRecordComponents();
        if (this.headers == null) {
            this.headers = Arrays.stream(components)
                    .map(RecordComponent::getName)
                    .toList();
        }
        List<List<String>> rows = new ArrayList<>(records.size());
        for (T rec : records) {
            List<String> row = new ArrayList<>(components.length);
            for (RecordComponent comp : components) {
                try {
                    var accessor = comp.getAccessor();
                    accessor.setAccessible(true);
                    Object val = accessor.invoke(rec);
                    row.add(val == null ? "" : String.valueOf(val));
                } catch (ReflectiveOperationException e) {
                    throw new RuntimeException("Failed to read record component: " + comp.getName(), e);
                }
            }
            rows.add(row);
        }
        return writeRows(rows);
    }  
    
    /**
     * Exports a list of maps to CSV, inferring headers from the first map's keys
     * if {@link #headers(String...)} was not explicitly called.
     *
     * @param rows the list of key-value row maps
     * @return the {@link Path} of the file that was written
     */
    public Path writeMaps(List<Map<String, ?>> rows) {
        if (rows.isEmpty()) {
            return writeRows(List.of());
        }
        if (this.headers == null) {
            this.headers = new ArrayList<>(rows.get(0).keySet());
        }
        List<List<String>> formatted = new ArrayList<>(rows.size());
        for (Map<String, ?> map : rows) {
            List<String> row = new ArrayList<>(headers.size());
            for (String col : headers) {
                Object val = map.get(col);
                row.add(val == null ? "" : String.valueOf(val));
            }
            formatted.add(row);
        }
        return writeRows(formatted);
    }

    private static Path resolveAvailablePath(Path original) {
        if (!Files.exists(original)) {
            return original;
        }
        String fileName = original.getFileName().toString();
        int dotIndex = fileName.lastIndexOf('.');
        String baseName = (dotIndex > 0) ? fileName.substring(0, dotIndex) : fileName;
        String extension = (dotIndex > 0) ? fileName.substring(dotIndex) : "";

        Path parent = original.getParent();
        int gen = 2;
        while (true) {
            String candidateName = baseName + "[gen" + gen + "]" + extension;
            Path candidate = (parent != null) ? parent.resolve(candidateName) : Path.of(candidateName);
            if (!Files.exists(candidate)) {
                return candidate;
            }
            gen++;
        }
    }

    private String formatRow(List<String> fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.size(); i++) {
            if (i > 0) {
                sb.append(delimiter);
            }
            sb.append(escapeField(fields.get(i)));
        }
        return sb.toString();
    }

    private String escapeField(String field) {
        if (field == null) {
            return "";
        }
        boolean needsQuotes = field.indexOf(delimiter) >= 0
                || field.indexOf('"') >= 0
                || field.indexOf('\n') >= 0
                || field.indexOf('\r') >= 0;

        if (!needsQuotes) {
            return field;
        }
        return "\"" + field.replace("\"", "\"\"") + "\"";
    }
}
