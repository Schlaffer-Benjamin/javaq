package io.github.schlafferbenjamin.javaq.csv;

import io.github.schlafferbenjamin.javaq.exception.CsvParseException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class CsvRow {
    private final List<String> values;
    private final Map<String, Integer> headerIndex;

    public CsvRow(List<String> values, Map<String, Integer> headerIndex) {
        this.values = List.copyOf(values);
        this.headerIndex = headerIndex == null ? Collections.emptyMap() : headerIndex;
    }

    public String get(int index) {
        return index >= 0 && index < values.size() ? values.get(index) : null;
    }

    public String get(String column) {
        Integer idx = headerIndex.get(column);
        if (idx == null) throw new CsvParseException("Unknown column: '" + column + "'");
        return get(idx);
    }

    public int getInt(String column) {
        return Integer.parseInt(get(column).trim());
    }

    public long getLong(String column) {
        return Long.parseLong(get(column).trim());
    }

    public double getDouble(String column) {
        return Double.parseDouble(get(column).trim());
    }

    public boolean getBoolean(String column) {
        return Boolean.parseBoolean(get(column).trim());
    }

    public List<String> values() {
        return values;
    }

    public Map<String, Integer> headers() {
        return headerIndex;
    }
}
