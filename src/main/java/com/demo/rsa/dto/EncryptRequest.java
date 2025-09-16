package com.demo.rsa.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EncryptRequest {
    @NotBlank(message = "Data to encrypt cannot be blank")
    private String data;
    
    @NotBlank(message = "Public key cannot be blank")
    private String publicKey;
}