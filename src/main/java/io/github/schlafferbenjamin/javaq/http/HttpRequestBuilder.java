package io.github.schlafferbenjamin.javaq.http;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

public final class HttpRequestBuilder {
    private static final HttpClient SHARED_CLIENT = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final String method;
    private final String baseUrl;
    private final Map<String, String> headers = new LinkedHashMap<>();
    private final Map<String, String> queryParams = new LinkedHashMap<>();
    private String body;
    private Duration timeout = Duration.ofSeconds(30);

    /**
     * Creates a new request builder for the given HTTP method call
     * @param method the HTTP method (e.g.: {@code "GET"}, {@code "POST"})
     * @param url the target endpoint url
     */
    public HttpRequestBuilder(String method, String url) {
        this.method = method;
        this.baseUrl = url;
    }


    /**
     * Adds an HTTP header to the request.
     * @param name  the header name
     * @param value the header value
     * @return this builder
     */
    public HttpRequestBuilder header(String name, String value) {
        headers.put(name, value);
        return this;
    }
}
