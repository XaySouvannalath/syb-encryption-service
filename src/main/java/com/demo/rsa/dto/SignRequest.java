package com.demo.rsa.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SignRequest {
    @NotBlank(message = "Data to sign cannot be blank")
    private String data;
    
    @NotBlank(message = "Private key cannot be blank")
    private String privateKey;
}