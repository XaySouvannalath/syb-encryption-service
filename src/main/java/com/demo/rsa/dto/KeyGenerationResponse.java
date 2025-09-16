package com.demo.rsa.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class KeyGenerationResponse {
    private String key;
    private String keyType;
    private String algorithm;
    private int keySize;
    private String format;
    private long timestamp;
    
    public static class KeyGenerationResponseBuilder {
        public KeyGenerationResponseBuilder timestamp(long timestamp) {
            this.timestamp = timestamp;
            return this;
        }
        
        public KeyGenerationResponse build() {
            if (this.timestamp == 0) {
                this.timestamp = System.currentTimeMillis();
            }
            return new KeyGenerationResponse(key, keyType, algorithm, keySize, format, timestamp);
        }
    }
}