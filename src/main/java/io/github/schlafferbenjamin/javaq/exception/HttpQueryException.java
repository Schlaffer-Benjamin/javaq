package io.github.schlafferbenjamin.javaq.exception;

public class HttpQueryException extends RuntimeException{
    public HttpQueryException(String message) {
        super(message);
    }

    public HttpQueryException(String message, Throwable cause) {
        super(message, cause);
    }
}
