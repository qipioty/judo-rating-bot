package com.github.qipioty.judobot.ijf;

public class IjfApiException extends RuntimeException {

    public IjfApiException(String message) {
        super(message);
    }

    public IjfApiException(String message, Throwable cause) {
        super(message, cause);
    }
}