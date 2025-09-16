package com.demo.rsa.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifySignatureRequest {
    @NotBlank(message = "Data cannot be blank")
    private String data;
    
    @NotBlank(message = "Signature cannot be blank")
    private String signature;
    
    @NotBlank(message = "Public key cannot be blank")
    private String publicKey;
}