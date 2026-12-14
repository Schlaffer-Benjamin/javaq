package io.github.schlafferbenjamin.javaq.csv;

import io.github.schlafferbenjamin.javaq.JQ;
import io.github.schlafferbenjamin.javaq.internal.csv.CsvIterable;
import io.github.schlafferbenjamin.javaq.jq.Query;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.function.Supplier;


public final class CsvQuery implements Iterable<CsvRow> {
    private final Supplier<Reader> readerSupplier;
    private char delimiter = ',';
    private boolean hasHeader = true;
    private boolean skipEmptyLines = true;

    private CsvQuery(Supplier<Reader> readerSupplier) {
        this.readerSupplier = readerSupplier;
    }


    public static CsvQuery fromPath(Path path) {
        return fromPath(path, StandardCharsets.UTF_8);
    }

    public static CsvQuery fromPath(Path path, Charset charset) {
        return new CsvQuery(() -> {
            try {
                return Files.newBufferedReader(path, charset);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    public static CsvQuery fromReader(Supplier<Reader> readerSupplier) {
        return new CsvQuery(readerSupplier);
    }

    public CsvQuery delimiter(char delimiter) {
        this.delimiter = delimiter;
        return this;
    }

    public CsvQuery withHeader(boolean hasHeader) {
        this.hasHeader = hasHeader;
        return this;
    }

    public CsvQuery noHeader() {
        this.hasHeader = false;
        return this;
    }

    public CsvQuery skipEmptyLines(boolean skip) {
        this.skipEmptyLines = skip;
        return this;
    }

    public Query<CsvRow> rows() {
        return JQ.from(this);
    }

    /**
     * Maps every CSV row to the requested target type.
     *
     * @param <T> the target type
     * @param type the target class
     * @return a lazy query of mapped objects
     */
    public <T> Query<T> as(Class<T> type) {
        if (type == null) {
            throw new NullPointerException("Target type cannot be null");
        }
        return rows().select(row -> row.as(type));
    }

    @Override
    public Iterator<CsvRow> iterator() {
        return new CsvIterable(readerSupplier, delimiter, hasHeader, skipEmptyLines).iterator();
    }
}