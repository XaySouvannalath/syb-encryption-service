package com.demo.rsa.exception;

public class RsaException extends RuntimeException {
    public RsaException(String message) {
        super(message);
    }
    
    public RsaException(String message, Throwable cause) {
        super(message, cause);
    }
}