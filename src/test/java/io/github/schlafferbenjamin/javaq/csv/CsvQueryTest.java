package io.github.schlafferbenjamin.javaq.csv;

import io.github.schlafferbenjamin.javaq.CSV;
import io.github.schlafferbenjamin.javaq.exception.CsvParseException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvQueryTest {

    @Test
    void parsesBasicCsvAndChainsWithJQ() {
        String csv = """
                name,age,city,active
                Alice,25,Budapest,true
                Bob,17,Pecs,false
                Charlie,32,Vienna,true
                Diana,28,Pecs,true
                """;

        List<String> result = CSV.of(csv)
                .rows()
                .where(r -> r.getBoolean("active"))
                .where(r -> r.getInt("age") >= 25)
                .orderBy(r -> r.get("name"))
                .select(r -> r.get("name") + " (" + r.get("city") + ")")
                .toList();

        assertEquals(List.of("Alice (Budapest)", "Charlie (Vienna)", "Diana (Pecs)"), result);
    }

    @Test
    void handlesQuotedCommasEscapedQuotesAndMultilineFields() {
        String csv = """
                id,title,notes
                1,"Smith, John","Says ""Hello, world!\"""
                2,"Line1
                Line2","Simple note"
                """;

        List<CsvRow> rows = CSV.of(csv).rows().toList();

        assertEquals(2, rows.size());
        assertEquals("Smith, John", rows.get(0).get("title"));
        assertEquals("Says \"Hello, world!\"", rows.get(0).get("notes"));
        assertEquals("Line1\nLine2", rows.get(1).get("title"));
    }

    @Test
    void supportsCustomDelimiterAndNoHeader() {
        String tsvOrSemicolon = """
                Laptop;1299.99
                Mouse;24.50
                Keyboard;89.00
                """;

        List<String> expensive = CSV.of(tsvOrSemicolon)
                .delimiter(';')
                .noHeader()
                .rows()
                .where(r -> Double.parseDouble(r.get(1)) > 50.0)
                .select(r -> r.get(0))
                .toList();

        assertEquals(List.of("Laptop", "Keyboard"), expensive);
    }

    @Test
    void readsFromFileOnDisk(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("users.csv");
        Files.writeString(file, """
                username,score
                benjamin,100
                alex,85
                """);

        int topScore = CSV.from(file)
                .rows()
                .orderByDescending(r -> r.getInt("score"))
                .first()
                .getInt("score");

        assertEquals(100, topScore);
    }

    @Test
    void throwsCsvParseExceptionOnUnknownColumnOrUnclosedQuote() {
        CsvRow row = CSV.of("a,b\n1,2").rows().first();
        assertThrows(CsvParseException.class, () -> row.get("missing"));

        assertThrows(CsvParseException.class, () ->
                CSV.of("a,b\n\"unclosed,value").rows().toList()
        );
    }

    record Person(String firstName, int age, boolean active) {}

    public static class Product {
        public String name;
        public double price;
    }

    @Test
    void mapsWholeCsvToRecordsAndPojoClasses() {
        String csv = """
                first_name,age,active
                Alice,25,true
                Bob,17,false
                """;

        List<Person> people = CSV.of(csv).as(Person.class).toList();
        assertEquals(List.of(
                new Person("Alice", 25, true),
                new Person("Bob", 17, false)
        ), people);

        CsvRow row = CSV.of(csv).rows().first();
        assertEquals(new Person("Alice", 25, true), row.as(Person.class));

        Product product = CSV.of("Laptop,1299.99").noHeader()
                .rows().first().as(Product.class);
        assertEquals("Laptop", product.name);
        assertEquals(1299.99, product.price);
    }
}