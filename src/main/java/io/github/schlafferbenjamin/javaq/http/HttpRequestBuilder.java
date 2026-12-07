package io.github.schlafferbenjamin.javaq.http;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import io.github.schlafferbenjamin.javaq.exception.HttpQueryException;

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


    /**
     * Sets the {@code Authorization: Bearer <token>} header.
     *
     * @param token the bearer token
     * @return this builder
     */
    public HttpRequestBuilder bearerAuth(String token) {
        return header("Authorization", "Bearer " + token);
    }

    /**
     * Appends a URL-encoded query parameter to the request URI.
     *
     * @param key   the query parameter name
     * @param value the query parameter value
     * @return this builder
     */
    public HttpRequestBuilder queryParam(String key, String value) {
        queryParams.put(key, value);
        return this;
    }

    /**
     * Sets the request body payload (for {@code POST}, {@code PUT}, or {@code PATCH}).
     *
     * @param body the raw request body string
     * @return this builder
     */
    public HttpRequestBuilder body(String body) {
        this.body = body;
        return this;
    }

    /**
     * Sets the per-request timeout duration.
     *
     * @param timeout the maximum time to wait for a response
     * @return this builder
     */
    public HttpRequestBuilder timeout(Duration timeout) {
        this.timeout = timeout;
        return this;
    }


    /**
     * Executes the HTTP request and returns the raw response body as a {@link String}.
     * Throws {@link HttpQueryException} if the response status is outside {@code 200..299}.
     *
     * @return the response body string
     * @throws HttpQueryException if the request fails or returns an error status
     */
    public String fetch() {
        HttpResponse<String> response = sendRaw();
        int status = response.statusCode();
        if (status < 200 || status >= 300) {
            throw new HttpQueryException(status, "HTTP " + status + " from " + baseUrl + ": " + response.body());
        }
        return response.body();
    }

    /**
     * Executes the HTTP request and returns the full {@link HttpResponse} without
     * throwing on non-2xx status codes.
     *
     * @return the raw {@link HttpResponse}
     * @throws HttpQueryException if a transport error or interruption occurs
     */
    public HttpResponse<String> sendRaw() {
        try {
            HttpRequest.Builder req = HttpRequest.newBuilder()
                    .uri(buildUri())
                    .timeout(timeout);

            headers.forEach(req::header);

            HttpRequest.BodyPublisher publisher = (body == null)
                    ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8);

            req.method(method, publisher);
            return SHARED_CLIENT.send(req.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new HttpQueryException("HTTP request failed for " + baseUrl, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new HttpQueryException("HTTP request interrupted for " + baseUrl, e);
        }
    }

    private URI buildUri() {
        if (queryParams.isEmpty()) {
            return URI.create(baseUrl);
        }
        String encoded = queryParams.entrySet().stream()
                .map(e -> encode(e.getKey()) + "=" + encode(e.getValue()))
                .collect(Collectors.joining("&"));
        String separator = baseUrl.contains("?") ? "&" : "?";
        return URI.create(baseUrl + separator + encoded);
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
