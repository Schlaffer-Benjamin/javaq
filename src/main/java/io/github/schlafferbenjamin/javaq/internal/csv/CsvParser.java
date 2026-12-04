package io.github.schlafferbenjamin.javaq.internal.csv;

import io.github.schlafferbenjamin.javaq.exception.CsvParseException;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;


public final class CsvParser {
    private CsvParser(){};

    public static List<String> readNextRecord(Reader reader, char delimiter) throws IOException {
        int ch = reader.read();
        if (ch == -1) return null;

        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        while (ch != -1) {
            char c = (char) ch;

            if (inQuotes) {
                if (c == '"'){
                    int next = reader.read();
                    if (next == '"') current.append('"'); 
                    else {
                        inQuotes = false;
                        ch = next;
                        continue;
                    }
                } else {
                    current.append(c);
                }
            } else {
                if (c == '"') inQuotes = true;
                else if (c == delimiter) {
                    fields.add(current.toString());
                    current.setLength(0);
                }
                else if (c == '\r'){
                    int next = reader.read();
                    if (next != '\n' && next != -1){}
                    fields.add(current.toString());
                    return fields;
                }
                else if (c == '\n'){
                    fields.add(current.toString());
                    return fields;
                }
                else current.append(c);
            }
            ch = reader.read();
        }
        if (inQuotes) {
            throw new CsvParseException("Unclosed quote at the end of the CSV import");
        }
        fields.add(current.toString());
        return fields;
    }
}
