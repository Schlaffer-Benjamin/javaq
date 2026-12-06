package io.github.schlafferbenjamin.javaq.json;


import io.github.schlafferbenjamin.javaq.JSON;
import io.github.schlafferbenjamin.javaq.exception.JsonParseException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonQueryTest {

    @Test
    void navigatesNestedPathAndQueriesArrayWithJQ() {
        String payload = """
                {
                  "meta": { "page": 1, "total": 3 },
                  "data": {
                    "users": [
                      { "name": "Alice", "role": "admin", "active": true, "score": 92.5 },
                      { "name": "Bob", "role": "user", "active": true, "score": 78.0 },
                      { "name": "Charlie", "role": "admin", "active": false, "score": 99.0 }
                    ]
                  }
                }
                """;

        List<String> activeAdmins = JSON.of(payload)
                .path("data.users")
                .items()
                .where(u -> u.getBoolean("active"))
                .where(u -> "admin".equals(u.getString("role")))
                .orderBy(u -> u.getString("name"))
                .select(u -> u.getString("name") + ":" + u.getDouble("score"))
                .toList();

        assertEquals(List.of("Alice:92.5"), activeAdmins);
    }

    @Test
    void handlesEscapesUnicodeNumbersAndNulls() {
        String json = """
                {
                  "escaped": "Line1\\nLine2\\t\\"Quoted\\" \\u0041",
                  "negative": -42,
                  "scientific": 1.5e2,
                  "empty": null
                }
                """;

        JsonNode root = JSON.parse(json);
        assertEquals("Line1\nLine2\t\"Quoted\" A", root.getString("escaped"));
        assertEquals(-42, root.getInt("negative"));
        assertEquals(150.0, root.getDouble("scientific"));
        assertTrue(root.get("empty").isNull());
        assertTrue(root.get("missingKey").isNull());
    }

    @Test
    void readsJsonFileFromDisk(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("config.json");
        Files.writeString(file, """
                { "server": { "host": "localhost", "port": 8080 } }
                """);

        int port = JSON.from(file).path("server.port").node().asInt();
        assertEquals(8080, port);
    }

    @Test
    void throwsOnMalformedJsonOrWrongNodeType() {
        assertThrows(JsonParseException.class, () -> JSON.of("{\"unclosed\": 123"));
        assertThrows(JsonParseException.class, () -> JSON.of("[1, 2] trailing"));
        assertThrows(JsonParseException.class, () -> JSON.of("{\"a\": 1}").items());
    }
}