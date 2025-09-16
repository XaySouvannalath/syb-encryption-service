package com.demo.crypto.controller;

import com.demo.crypto.dto.*;
import com.demo.crypto.service.RsaService;
import com.demo.crypto.service.Sm4Service;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/")
@Tag(name = "Hybrid Crypto Operations", description = "RSA+SM4 hybrid encryption system")
public class CryptoController {

    @Autowired
    private RsaService rsaService;

    @Autowired
    private Sm4Service sm4Service;

    @GetMapping("/publicKey")
    @Operation(summary = "Get Public Key", description = "Returns the server's RSA public key in PEM format")
    public ResponseEntity<PublicKeyResponse> getPublicKey() {
        return ResponseEntity.ok(new PublicKeyResponse(rsaService.getPublicKeyPem()));
    }

    @PostMapping("/sessionKey")
    @Operation(summary = "Set Session Key", description = "Receives RSA-encrypted SM4 session key from client")
    public ResponseEntity<CryptoResponse> setSessionKey(@Valid @RequestBody SessionKeyRequest request) {
        String decryptedKey = rsaService.decryptSessionKey(request.getEncryptedKey());
        sm4Service.setSessionKey(decryptedKey);
        return ResponseEntity.ok(CryptoResponse.success("SM4 session key received securely"));
    }

    @PostMapping("/encrypt")
    @Operation(summary = "Encrypt Message", description = "Encrypts message using SM4 session key")
    public ResponseEntity<CryptoResponse> encrypt(@Valid @RequestBody EncryptRequest request) {
        String encrypted = sm4Service.encrypt(request.getMessage());
        return ResponseEntity.ok(CryptoResponse.encrypted(encrypted));
    }

    @PostMapping("/decrypt")
    @Operation(summary = "Decrypt Message", description = "Decrypts message using SM4 session key")
    public ResponseEntity<CryptoResponse> decrypt(@Valid @RequestBody DecryptRequest request) {
        String decrypted = sm4Service.decrypt(request.getEncrypted());
        return ResponseEntity.ok(CryptoResponse.decrypted(decrypted));
    }

    @GetMapping("/status")
    @Operation(summary = "Check Status", description = "Returns current system status")
    public ResponseEntity<CryptoResponse> getStatus() {
        String status = sm4Service.hasSessionKey() ? 
            "Ready - Session key established" : 
            "Waiting for session key";
        return ResponseEntity.ok(CryptoResponse.success(status));
    }
}