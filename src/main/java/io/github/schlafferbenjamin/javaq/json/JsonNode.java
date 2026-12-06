package io.github.schlafferbenjamin.javaq.json;

import io.github.schlafferbenjamin.javaq.JQ;
import io.github.schlafferbenjamin.javaq.exception.JsonParseException;
import io.github.schlafferbenjamin.javaq.jq.Query;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Represents an immutable node in a parsed JSON document tree.
 * Provides typed value extractors, nested field lookups, and direct
 * bridging into {@link Query} for arrays and objects.
 */
public final class JsonNode {

    /**
     * Enumerates the six standard JSON value types.
     */
    public enum Type {
        /** A JSON object ({@code {...}}). */
        OBJECT,
        /** A JSON array ({@code [...]}). */
        ARRAY,
        /** A JSON string value. */
        STRING,
        /** A JSON numeric value. */
        NUMBER,
        /** A JSON boolean value ({@code true} or {@code false}). */
        BOOLEAN,
        /** A JSON {@code null} value. */
        NULL
    }

    /** Shared singleton representing a JSON {@code null} or missing node. */
    public static final JsonNode NULL = new JsonNode(Type.NULL, null);

    private final Type type;
    private final Object value;

    private JsonNode(Type type, Object value) {
        this.type = type;
        this.value = value;
    }

    /**
     * Creates a JSON object node backed by an unmodifiable view of the given map.
     *
     * @param map the key-value entries of the JSON object
     * @return a new {@link Type#OBJECT} {@code JsonNode}
     */
    public static JsonNode ofObject(Map<String, JsonNode> map) {
        return new JsonNode(Type.OBJECT, Collections.unmodifiableMap(map));
    }

    /**
     * Creates a JSON array node backed by an unmodifiable copy of the given list.
     *
     * @param list the elements of the JSON array
     * @return a new {@link Type#ARRAY} {@code JsonNode}
     */
    public static JsonNode ofArray(List<JsonNode> list) {
        return new JsonNode(Type.ARRAY, List.copyOf(list));
    }

    /**
     * Creates a JSON string node.
     *
     * @param val the string value
     * @return a new {@link Type#STRING} {@code JsonNode}
     */
    public static JsonNode ofString(String val) {
        return new JsonNode(Type.STRING, val);
    }

    /**
     * Creates a JSON number node.
     *
     * @param val the numeric value
     * @return a new {@link Type#NUMBER} {@code JsonNode}
     */
    public static JsonNode ofNumber(Number val) {
        return new JsonNode(Type.NUMBER, val);
    }

    /**
     * Creates a JSON boolean node.
     *
     * @param val the boolean value
     * @return a new {@link Type#BOOLEAN} {@code JsonNode}
     */
    public static JsonNode ofBoolean(boolean val) {
        return new JsonNode(Type.BOOLEAN, val);
    }

    /**
     * Returns the {@link Type} of this JSON node.
     *
     * @return the node type
     */
    public Type type() {
        return type;
    }

    /**
     * Checks whether this node represents {@code null} or a missing field.
     *
     * @return {@code true} if this node is {@link Type#NULL}
     */
    public boolean isNull() {
        return type == Type.NULL;
    }

    /**
     * Checks whether this node is a JSON object.
     *
     * @return {@code true} if this node is {@link Type#OBJECT}
     */
    public boolean isObject() {
        return type == Type.OBJECT;
    }

    /**
     * Checks whether this node is a JSON array.
     *
     * @return {@code true} if this node is {@link Type#ARRAY}
     */
    public boolean isArray() {
        return type == Type.ARRAY;
    }

    /**
     * Retrieves a child node from this JSON object by key.
     * Returns {@link #NULL} if the key is not present.
     *
     * @param key the property name to look up
     * @return the child {@code JsonNode}, or {@link #NULL} if absent
     * @throws JsonParseException if this node is not a JSON object
     */
    @SuppressWarnings("unchecked")
    public JsonNode get(String key) {
        if (type != Type.OBJECT) {
            throw new JsonParseException("Expected JSON object to access key '" + key + "', but found " + type);
        }
        return ((Map<String, JsonNode>) value).getOrDefault(key, NULL);
    }

    /**
     * Retrieves an element from this JSON array by zero-based index.
     * Returns {@link #NULL} if the index is out of bounds.
     *
     * @param index the zero-based element position
     * @return the element {@code JsonNode}, or {@link #NULL} if out of range
     * @throws JsonParseException if this node is not a JSON array
     */
    @SuppressWarnings("unchecked")
    public JsonNode get(int index) {
        if (type != Type.ARRAY) {
            throw new JsonParseException("Expected JSON array to access index " + index + ", but found " + type);
        }
        List<JsonNode> list = (List<JsonNode>) value;
        return (index >= 0 && index < list.size()) ? list.get(index) : NULL;
    }

    /**
     * Converts this node to a {@link String}, or returns {@code null} if this node is {@link #NULL}.
     *
     * @return the string representation of this node, or {@code null}
     */
    public String asString() {
        if (type == Type.NULL) return null;
        if (type == Type.STRING) return (String) value;
        return String.valueOf(value);
    }

    /**
     * Converts this node to an {@code int}.
     *
     * @return the integer value
     * @throws JsonParseException if this node cannot be converted to an {@code int}
     */
    public int asInt() {
        if (type == Type.NUMBER) return ((Number) value).intValue();
        if (type == Type.STRING) return Integer.parseInt(((String) value).trim());
        throw new JsonParseException("Cannot convert " + type + " to int");
    }

    /**
     * Converts this node to a {@code long}.
     *
     * @return the long value
     * @throws JsonParseException if this node cannot be converted to a {@code long}
     */
    public long asLong() {
        if (type == Type.NUMBER) return ((Number) value).longValue();
        if (type == Type.STRING) return Long.parseLong(((String) value).trim());
        throw new JsonParseException("Cannot convert " + type + " to long");
    }

    /**
     * Converts this node to a {@code double}.
     *
     * @return the double value
     * @throws JsonParseException if this node cannot be converted to a {@code double}
     */
    public double asDouble() {
        if (type == Type.NUMBER) return ((Number) value).doubleValue();
        if (type == Type.STRING) return Double.parseDouble(((String) value).trim());
        throw new JsonParseException("Cannot convert " + type + " to double");
    }

    /**
     * Converts this node to a {@code boolean}.
     *
     * @return the boolean value
     * @throws JsonParseException if this node cannot be converted to a {@code boolean}
     */
    public boolean asBoolean() {
        if (type == Type.BOOLEAN) return (Boolean) value;
        if (type == Type.STRING) return Boolean.parseBoolean(((String) value).trim());
        throw new JsonParseException("Cannot convert " + type + " to boolean");
    }

    /**
     * Retrieves a child property from this JSON object as a {@link String}.
     *
     * @param key the property name
     * @return the string value, or {@code null} if the property is {@code null} or absent
     */
    public String getString(String key) {
        return get(key).asString();
    }

    /**
     * Retrieves a child property from this JSON object as an {@code int}.
     *
     * @param key the property name
     * @return the integer value
     */
    public int getInt(String key) {
        return get(key).asInt();
    }

    /**
     * Retrieves a child property from this JSON object as a {@code long}.
     *
     * @param key the property name
     * @return the long value
     */
    public long getLong(String key) {
        return get(key).asLong();
    }

    /**
     * Retrieves a child property from this JSON object as a {@code double}.
     *
     * @param key the property name
     * @return the double value
     */
    public double getDouble(String key) {
        return get(key).asDouble();
    }

    /**
     * Retrieves a child property from this JSON object as a {@code boolean}.
     *
     * @param key the property name
     * @return the boolean value
     */
    public boolean getBoolean(String key) {
        return get(key).asBoolean();
    }

    /**
     * Wraps the elements of this JSON array into a fluent {@link Query}.
     *
     * @return a {@code Query<JsonNode>} over the array's elements
     * @throws JsonParseException if this node is not a JSON array
     */
    @SuppressWarnings("unchecked")
    public Query<JsonNode> items() {
        if (type != Type.ARRAY) {
            throw new JsonParseException("Expected JSON array for .items(), but found " + type);
        }
        return JQ.from((List<JsonNode>) value);
    }

    /**
     * Wraps the key-value entries of this JSON object into a fluent {@link Query}.
     *
     * @return a {@code Query<Map.Entry<String, JsonNode>>} over the object's fields
     * @throws JsonParseException if this node is not a JSON object
     */
    @SuppressWarnings("unchecked")
    public Query<Map.Entry<String, JsonNode>> entries() {
        if (type != Type.OBJECT) {
            throw new JsonParseException("Expected JSON object for .entries(), but found " + type);
        }
        return JQ.from(((Map<String, JsonNode>) value).entrySet());
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}