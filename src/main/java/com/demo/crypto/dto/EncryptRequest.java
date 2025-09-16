package com.demo.crypto.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EncryptRequest {
    @NotBlank(message = "Message cannot be blank")
    private String message;
}