package com.demo.rsa.controller;

import com.demo.rsa.dto.*;
import com.demo.rsa.service.RsaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/rsa")
@Tag(name = "RSA Operations", description = "RSA encryption, decryption, and key management operations")
public class RsaController {

    @Autowired
    private RsaService rsaService;

    @GetMapping("/generatePublicKey")
    @Operation(summary = "Generate RSA Public Key", description = "Generates a new RSA public key")
    public ResponseEntity<KeyGenerationResponse> generatePublicKey(
            @RequestParam(defaultValue = "2048") int keySize) {
        return ResponseEntity.ok(rsaService.generatePublicKey(keySize));
    }

    @GetMapping("/generatePrivateKey")
    @Operation(summary = "Generate RSA Private Key", description = "Generates a new RSA private key")
    public ResponseEntity<KeyGenerationResponse> generatePrivateKey(
            @RequestParam(defaultValue = "2048") int keySize) {
        return ResponseEntity.ok(rsaService.generatePrivateKey(keySize));
    }

    @GetMapping("/generateKeyPair")
    @Operation(summary = "Generate RSA Key Pair", description = "Generates both public and private RSA keys")
    public ResponseEntity<Map<String, KeyGenerationResponse>> generateKeyPair(
            @RequestParam(defaultValue = "2048") int keySize) {
        return ResponseEntity.ok(rsaService.generateKeyPair(keySize));
    }

    @PostMapping("/verifyKey")
    @Operation(summary = "Verify RSA Key", description = "Verifies if the provided RSA key is valid")
    public ResponseEntity<Map<String, Object>> verifyKey(@RequestBody Map<String, String> request) {
        String key = request.get("key");
        return ResponseEntity.ok(rsaService.verifyKey(key));
    }

    @PostMapping("/encrypt")
    @Operation(summary = "Encrypt Data", description = "Encrypts data using RSA public key")
    public ResponseEntity<Map<String, String>> encrypt(@Valid @RequestBody EncryptRequest request) {
        String encrypted = rsaService.encrypt(request.getData(), request.getPublicKey());
        return ResponseEntity.ok(Map.of("encryptedData", encrypted));
    }

    @PostMapping("/decrypt")
    @Operation(summary = "Decrypt Data", description = "Decrypts data using RSA private key")
    public ResponseEntity<Map<String, String>> decrypt(@Valid @RequestBody DecryptRequest request) {
        String decrypted = rsaService.decrypt(request.getEncryptedData(), request.getPrivateKey());
        return ResponseEntity.ok(Map.of("decryptedData", decrypted));
    }

    @PostMapping("/sign")
    @Operation(summary = "Sign Data", description = "Creates digital signature using RSA private key")
    public ResponseEntity<Map<String, String>> sign(@Valid @RequestBody SignRequest request) {
        String signature = rsaService.sign(request.getData(), request.getPrivateKey());
        return ResponseEntity.ok(Map.of("signature", signature));
    }

    @PostMapping("/verifySignature")
    @Operation(summary = "Verify Signature", description = "Verifies digital signature using RSA public key")
    public ResponseEntity<Map<String, Boolean>> verifySignature(@Valid @RequestBody VerifySignatureRequest request) {
        boolean isValid = rsaService.verifySignature(
            request.getData(), 
            request.getSignature(), 
            request.getPublicKey()
        );
        return ResponseEntity.ok(Map.of("isValid", isValid));
    }

    @PostMapping("/exportKey")
    @Operation(summary = "Export Key", description = "Exports RSA key in specified format")
    public ResponseEntity<Map<String, String>> exportKey(@RequestBody Map<String, String> request) {
        String key = request.get("key");
        String format = request.getOrDefault("format", "PEM");
        String exported = rsaService.exportKey(key, format);
        return ResponseEntity.ok(Map.of("exportedKey", exported, "format", format));
    }
}