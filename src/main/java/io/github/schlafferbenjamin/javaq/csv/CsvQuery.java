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
}