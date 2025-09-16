package com.demo.crypto.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CryptoResponse {
    private String status;
    private String message;
    private String encrypted;
    
    public static CryptoResponse success(String message) {
        return new CryptoResponse("success", message, null);
    }
    
    public static CryptoResponse encrypted(String encrypted) {
        return new CryptoResponse("success", null, encrypted);
    }
    
    public static CryptoResponse decrypted(String message) {
        return new CryptoResponse("success", message, null);
    }
}