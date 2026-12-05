package io.github.schlafferbenjamin.javaq;

import io.github.schlafferbenjamin.javaq.csv.CsvQuery;
import java.io.StringReader;
import java.nio.charset.Charset;
import java.nio.file.Path;

public class CSV {
    private CSV() {}

    public static CsvQuery from(Path path) {
        return CsvQuery.fromPath(path);
    }

    public static CsvQuery from(Path path, Charset charset) {
        return CsvQuery.fromPath(path, charset);
    }

    public static CsvQuery from(String filePath) {
        return CsvQuery.fromPath(Path.of(filePath));
    }

    public static CsvQuery of(String rawCsv) {
        return CsvQuery.fromReader(() -> new StringReader(rawCsv));
    } 
}
