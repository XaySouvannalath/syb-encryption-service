package com.demo.crypto.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DecryptRequest {
    @NotBlank(message = "Encrypted data cannot be blank")
    private String encrypted;
}