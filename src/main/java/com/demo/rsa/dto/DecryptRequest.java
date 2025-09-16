package com.demo.rsa.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DecryptRequest {
    @NotBlank(message = "Encrypted data cannot be blank")
    private String encryptedData;
    
    @NotBlank(message = "Private key cannot be blank")
    private String privateKey;
}