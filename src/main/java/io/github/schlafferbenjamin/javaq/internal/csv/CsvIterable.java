package io.github.schlafferbenjamin.javaq.internal.csv;

import io.github.schlafferbenjamin.javaq.csv.CsvRow;
import io.github.schlafferbenjamin.javaq.exception.CsvParseException;
import io.github.schlafferbenjamin.javaq.internal.Jq.AbstractIterator;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class CsvIterable implements Iterable<CsvRow> {
    private final Supplier<Reader> readerSupplier;
    private final char delimiter;
    private final boolean hasHeader;
    private final boolean skipEmptyLines;

    public CsvIterable(Supplier<Reader> readerSupplier, char delimiter, boolean hasHeader, boolean skipEmptyLines) {
        this.readerSupplier = readerSupplier;
        this.delimiter = delimiter;
        this.hasHeader = hasHeader;
        this.skipEmptyLines = skipEmptyLines;
    }

    @Override
    public Iterator<CsvRow> iterator() {
        BufferedReader reader = new BufferedReader(readerSupplier.get());
        Map<String, Integer> headerIndex = Collections.emptyMap();

        try {
            if (hasHeader) {
                List<String> headers = readNextNonEmpty(reader);
                if (headers != null) {
                    Map<String, Integer> map = new LinkedHashMap<>();
                    for (int i = 0; i < headers.size(); i++) {
                        map.put(headers.get(i).trim(), i);
                    }
                    headerIndex = Collections.unmodifiableMap(map);
                }
            }
        } catch (IOException e) {
            closeQuietly(reader);
            throw new UncheckedIOException(e);
        }

        final Map<String, Integer> finalHeaders = headerIndex;

        return new AbstractIterator<>() {
            @Override
            protected CsvRow computeNext() {
                try {
                    List<String> fields = readNextNonEmpty(reader);
                    if (fields == null) {
                        closeQuietly(reader);
                        return endOfData();
                    }
                    return new CsvRow(fields, finalHeaders);
                } catch (IOException e) {
                    closeQuietly(reader);
                    throw new CsvParseException("Failed reading CSV record", e);
                }
            }
        };
    }

    private List<String> readNextNonEmpty(BufferedReader reader) throws IOException {
        while (true) {
            List<String> record = CsvParser.readNextRecord(reader, delimiter);
            if (record == null) {
                return null;
            }
            if (skipEmptyLines && record.size() == 1 && record.get(0).isBlank()) {
                continue;
            }
            return record;
        }
    }

    private static void closeQuietly(Reader reader) {
        try {
            reader.close();
        } catch (IOException ignored) {}
    }
}