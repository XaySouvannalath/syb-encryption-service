package com.demo.crypto.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SessionKeyRequest {
    @NotBlank(message = "Encrypted key cannot be blank")
    private String encryptedKey;
}