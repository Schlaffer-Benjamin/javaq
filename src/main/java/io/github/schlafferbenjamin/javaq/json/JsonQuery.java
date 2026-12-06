package io.github.schlafferbenjamin.javaq.json;

import io.github.schlafferbenjamin.javaq.jq.Query;
import java.util.Map;

/**
 * Fluent wrapper around a {@link JsonNode} providing dot-path navigation
 * and direct conversion into {@link Query} pipelines.
 */
public final class JsonQuery {
    private final JsonNode current;

    /**
     * Creates a new {@code JsonQuery} positioned at the given node.
     *
     * @param root the starting {@link JsonNode}
     */
    public JsonQuery(JsonNode root) {
        this.current = root;
    }

    /**
     * Navigates down nested JSON objects using a dot-separated path
     * (for example, {@code "data.users"}).
     *
     * @param dotPath dot-separated property names
     * @return a new {@code JsonQuery} pointing to the target node
     */
    public JsonQuery path(String dotPath) {
        if (dotPath == null || dotPath.isBlank()) {
            return this;
        }
        JsonNode node = current;
        for (String segment : dotPath.split("\\.")) {
            if (node.isNull()) {
                return new JsonQuery(JsonNode.NULL);
            }
            node = node.get(segment);
        }
        return new JsonQuery(node);
    }

    /**
     * Returns the underlying {@link JsonNode} at the current path.
     *
     * @return the current {@link JsonNode}
     */
    public JsonNode node() {
        return current;
    }

    /**
     * Begins a {@link Query} over the elements of the current JSON array node.
     *
     * @return a {@code Query<JsonNode>} over the array elements
     */
    public Query<JsonNode> items() {
        return current.items();
    }

    /**
     * Begins a {@link Query} over the key-value entries of the current JSON object node.
     *
     * @return a query over the object fields
     */
    public Query<Map.Entry<String, JsonNode>> entries() {
        return current.entries();
    }

    public String asString() { return current.asString(); }
    public int asInt() { return current.asInt(); }
    public long asLong() { return current.asLong(); }
    public double asDouble() { return current.asDouble(); }
    public boolean asBoolean() { return current.asBoolean(); }

    @Override
    public String toString() {
        return current.toString();
    }
}