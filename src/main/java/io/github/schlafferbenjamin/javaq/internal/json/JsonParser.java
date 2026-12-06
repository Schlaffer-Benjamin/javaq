package io.github.schlafferbenjamin.javaq.internal.json;

import io.github.schlafferbenjamin.javaq.exception.JsonParseException;
import io.github.schlafferbenjamin.javaq.json.JsonNode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Zero-dependency recursive-descent RFC-8259 JSON parser.
 */
public final class JsonParser {
    private final String src;
    private int pos;

    private JsonParser(String src) {
        this.src = src;
        this.pos = 0;
    }

    /**
     * Parses a raw JSON string into a root {@link JsonNode}.
     *
     * @param json the JSON text to parse
     * @return the parsed root {@link JsonNode}
     * @throws JsonParseException if the JSON syntax is invalid or input is blank
     */
    public static JsonNode parse(String json) {
        if (json == null || json.isBlank()) {
            throw new JsonParseException("JSON input cannot be null or blank");
        }
        JsonParser parser = new JsonParser(json);
        JsonNode root = parser.parseValue();
        parser.skipWhitespace();
        if (parser.pos < parser.src.length()) {
            throw parser.error("Unexpected trailing character '" + parser.src.charAt(parser.pos) + "'");
        }
        return root;
    }

    private JsonNode parseValue() {
        skipWhitespace();
        if (pos >= src.length()) {
            throw error("Unexpected end of JSON input");
        }
        char c = src.charAt(pos);
        return switch (c) {
            case '{' -> parseObject();
            case '[' -> parseArray();
            case '"' -> JsonNode.ofString(parseString());
            case 't' -> parseTrue();
            case 'f' -> parseFalse();
            case 'n' -> parseNull();
            default -> {
                if (c == '-' || (c >= '0' && c <= '9')) {
                    yield parseNumber();
                }
                throw error("Unexpected character '" + c + "'");
            }
        };
    }

    private JsonNode parseObject() {
        expect('{');
        skipWhitespace();
        Map<String, JsonNode> map = new LinkedHashMap<>();
        if (peek('}')) {
            pos++;
            return JsonNode.ofObject(map);
        }
        while (true) {
            skipWhitespace();
            if (!peek('"')) {
                throw error("Expected string key in object");
            }
            String key = parseString();
            skipWhitespace();
            expect(':');
            JsonNode val = parseValue();
            map.put(key, val);
            skipWhitespace();
            if (peek('}')) {
                pos++;
                break;
            }
            expect(',');
        }
        return JsonNode.ofObject(map);
    }

    private JsonNode parseArray() {
        expect('[');
        skipWhitespace();
        List<JsonNode> list = new ArrayList<>();
        if (peek(']')) {
            pos++;
            return JsonNode.ofArray(list);
        }
        while (true) {
            list.add(parseValue());
            skipWhitespace();
            if (peek(']')) {
                pos++;
                break;
            }
            expect(',');
        }
        return JsonNode.ofArray(list);
    }

    private String parseString() {
        expect('"');
        StringBuilder sb = new StringBuilder();
        while (pos < src.length()) {
            char c = src.charAt(pos++);
            if (c == '"') {
                return sb.toString();
            }
            if (c == '\\') {
                if (pos >= src.length()) throw error("Unterminated escape sequence");
                char esc = src.charAt(pos++);
                switch (esc) {
                    case '"', '\\', '/' -> sb.append(esc);
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'u' -> {
                        if (pos + 4 > src.length()) throw error("Invalid unicode escape");
                        String hex = src.substring(pos, pos + 4);
                        try {
                            sb.append((char) Integer.parseInt(hex, 16));
                        } catch (NumberFormatException e) {
                            throw error("Invalid hex in unicode escape: " + hex);
                        }
                        pos += 4;
                    }
                    default -> throw error("Invalid escape character '\\" + esc + "'");
                }
            } else {
                sb.append(c);
            }
        }
        throw error("Unterminated string literal");
    }

    private JsonNode parseNumber() {
        int start = pos;
        if (peek('-')) pos++;
        consumeDigits();
        boolean isFloat = false;
        if (peek('.')) {
            isFloat = true;
            pos++;
            consumeDigits();
        }
        if (peek('e') || peek('E')) {
            isFloat = true;
            pos++;
            if (peek('+') || peek('-')) pos++;
            consumeDigits();
        }
        String raw = src.substring(start, pos);
        try {
            if (isFloat) {
                return JsonNode.ofNumber(Double.parseDouble(raw));
            }
            long l = Long.parseLong(raw);
            if (l >= Integer.MIN_VALUE && l <= Integer.MAX_VALUE) {
                return JsonNode.ofNumber((int) l);
            }
            return JsonNode.ofNumber(l);
        } catch (NumberFormatException e) {
            throw error("Invalid number '" + raw + "'");
        }
    }

    private void consumeDigits() {
        int start = pos;
        while (pos < src.length() && Character.isDigit(src.charAt(pos))) {
            pos++;
        }
        if (pos == start) {
            throw error("Expected digit");
        }
    }

    private JsonNode parseTrue() {
        expectLiteral("true");
        return JsonNode.ofBoolean(true);
    }

    private JsonNode parseFalse() {
        expectLiteral("false");
        return JsonNode.ofBoolean(false);
    }

    private JsonNode parseNull() {
        expectLiteral("null");
        return JsonNode.NULL;
    }

    private void expectLiteral(String literal) {
        if (!src.startsWith(literal, pos)) {
            throw error("Expected '" + literal + "'");
        }
        pos += literal.length();
    }

    private void expect(char expected) {
        if (pos >= src.length() || src.charAt(pos) != expected) {
            throw error("Expected '" + expected + "'");
        }
        pos++;
    }

    private boolean peek(char c) {
        return pos < src.length() && src.charAt(pos) == c;
    }

    private void skipWhitespace() {
        while (pos < src.length()) {
            char c = src.charAt(pos);
            if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                pos++;
            } else {
                break;
            }
        }
    }

    private JsonParseException error(String msg) {
        return new JsonParseException(msg + " at position " + pos);
    }
}