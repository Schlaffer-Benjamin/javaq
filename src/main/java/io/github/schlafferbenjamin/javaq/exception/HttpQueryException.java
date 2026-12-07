package io.github.schlafferbenjamin.javaq.exception;

public class HttpQueryException extends RuntimeException{
    private final int statusCode; 

    public HttpQueryException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public HttpQueryException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = -1;
    }

    public int statusCode(){ return statusCode; };
}
