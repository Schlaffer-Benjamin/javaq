package io.github.schlafferbenjamin.javaq;

import io.github.schlafferbenjamin.javaq.internal.json.JsonParser;
import io.github.schlafferbenjamin.javaq.json.JsonNode;
import io.github.schlafferbenjamin.javaq.json.JsonQuery;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Entry point for zero-dependency JSON parsing and fluent querying.
 */
public final class JSON {
    private JSON() {}

    /**
     * Parses a raw JSON string into a {@link JsonQuery}.
     *
     * @param rawJson the JSON string to parse
     * @return a {@link JsonQuery} positioned at the root node
     */
    public static JsonQuery of(String rawJson) {
        return new JsonQuery(JsonParser.parse(rawJson));
    }

    /**
     * Reads and parses a UTF-8 JSON file from the given {@link Path}.
     *
     * @param path the path to the JSON file
     * @return a {@link JsonQuery} positioned at the root node
     */
    public static JsonQuery from(Path path) {
        return from(path, StandardCharsets.UTF_8);
    }

    /**
     * Reads and parses a JSON file from the given {@link Path} using the specified {@link Charset}.
     *
     * @param path    the path to the JSON file
     * @param charset the character encoding of the file
     * @return a {@link JsonQuery} positioned at the root node
     */
    public static JsonQuery from(Path path, Charset charset) {
        try {
            return of(Files.readString(path, charset));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Reads and parses a UTF-8 JSON file from the given file path string.
     *
     * @param filePath the file path string
     * @return a {@link JsonQuery} positioned at the root node
     */
    public static JsonQuery from(String filePath) {
        return from(Path.of(filePath));
    }

    /**
     * Parses a raw JSON string directly into a root {@link JsonNode}.
     *
     * @param rawJson the JSON string to parse
     * @return the parsed root {@link JsonNode}
     */
    public static JsonNode parse(String rawJson) {
        return JsonParser.parse(rawJson);
    }
}