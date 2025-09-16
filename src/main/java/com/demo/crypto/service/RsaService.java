package com.demo.crypto.service;

import com.demo.crypto.exception.CryptoException;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Service
public class RsaService {

    private static final String RSA_ALGORITHM = "RSA";
    private static final int KEY_SIZE = 2048;
    
    private final KeyPair keyPair;
    private final String publicKeyPem;
    private final String privateKeyPem;

    public RsaService() {
        try {
            // Generate RSA key pair on startup
            KeyPairGenerator keyGenerator = KeyPairGenerator.getInstance(RSA_ALGORITHM);
            keyGenerator.initialize(KEY_SIZE);
            this.keyPair = keyGenerator.generateKeyPair();
            
            // Convert to PEM format
            this.publicKeyPem = convertToPem(keyPair.getPublic().getEncoded(), "PUBLIC KEY");
            this.privateKeyPem = convertToPem(keyPair.getPrivate().getEncoded(), "PRIVATE KEY");
            
        } catch (Exception e) {
            throw new CryptoException("Failed to initialize RSA keys: " + e.getMessage());
        }
    }

    public String getPublicKeyPem() {
        return publicKeyPem;
    }

    public String decryptSessionKey(String encryptedKey) {
        try {
            byte[] encryptedBytes = Base64.getDecoder().decode(encryptedKey);
            
            Cipher cipher = Cipher.getInstance(RSA_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, keyPair.getPrivate());
            
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            
            // Convert to hex string (like Node.js toString("hex"))
            return bytesToHex(decryptedBytes);
            
        } catch (Exception e) {
            throw new CryptoException("Failed to decrypt session key: " + e.getMessage());
        }
    }

    public String encryptWithPublicKey(String data) {
        try {
            Cipher cipher = Cipher.getInstance(RSA_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, keyPair.getPublic());
            
            byte[] encryptedBytes = cipher.doFinal(data.getBytes());
            return Base64.getEncoder().encodeToString(encryptedBytes);
            
        } catch (Exception e) {
            throw new CryptoException("Failed to encrypt with public key: " + e.getMessage());
        }
    }

    private String convertToPem(byte[] keyBytes, String keyType) {
        String base64 = Base64.getEncoder().encodeToString(keyBytes);
        StringBuilder pem = new StringBuilder();
        
        pem.append("-----BEGIN ").append(keyType).append("-----\n");
        
        // Add line breaks every 64 characters
        for (int i = 0; i < base64.length(); i += 64) {
            pem.append(base64, i, Math.min(base64.length(), i + 64));
            pem.append("\n");
        }
        
        pem.append("-----END ").append(keyType).append("-----");
        
        return pem.toString();
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }
}