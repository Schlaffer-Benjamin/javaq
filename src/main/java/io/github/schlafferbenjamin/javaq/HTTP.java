package io.github.schlafferbenjamin.javaq;

import io.github.schlafferbenjamin.javaq.http.HttpRequestBuilder;

public final class HTTP {
    private HTTP() {}


    public static HttpRequestBuilder get(String url) {
        return new HttpRequestBuilder("GET", url);
    }

    public static HttpRequestBuilder post(String url) {
        return new HttpRequestBuilder("POST", url);
    }

    public static HttpRequestBuilder delete(String url) {
        return new HttpRequestBuilder("DELETE", url);
    }
}
