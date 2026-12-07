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
}
