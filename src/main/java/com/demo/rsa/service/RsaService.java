package com.demo.rsa.service;

import com.demo.rsa.dto.KeyGenerationResponse;
import com.demo.rsa.exception.RsaException;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
public class RsaService {

    private static final String RSA_ALGORITHM = "RSA";
    private static final String SIGNATURE_ALGORITHM = "SHA256withRSA";

    public KeyGenerationResponse generatePublicKey(int keySize) {
        try {
            KeyPairGenerator keyGenerator = KeyPairGenerator.getInstance(RSA_ALGORITHM);
            keyGenerator.initialize(keySize);
            KeyPair keyPair = keyGenerator.generateKeyPair();
            
            PublicKey publicKey = keyPair.getPublic();
            String encodedKey = Base64.getEncoder().encodeToString(publicKey.getEncoded());
            
            return KeyGenerationResponse.builder()
                .key(encodedKey)
                .keyType("PUBLIC")
                .algorithm(RSA_ALGORITHM)
                .keySize(keySize)
                .format("X.509")
                .build();
        } catch (Exception e) {
            throw new RsaException("Failed to generate public key: " + e.getMessage());
        }
    }

    public KeyGenerationResponse generatePrivateKey(int keySize) {
        try {
            KeyPairGenerator keyGenerator = KeyPairGenerator.getInstance(RSA_ALGORITHM);
            keyGenerator.initialize(keySize);
            KeyPair keyPair = keyGenerator.generateKeyPair();
            
            PrivateKey privateKey = keyPair.getPrivate();
            String encodedKey = Base64.getEncoder().encodeToString(privateKey.getEncoded());
            
            return KeyGenerationResponse.builder()
                .key(encodedKey)
                .keyType("PRIVATE")
                .algorithm(RSA_ALGORITHM)
                .keySize(keySize)
                .format("PKCS#8")
                .build();
        } catch (Exception e) {
            throw new RsaException("Failed to generate private key: " + e.getMessage());
        }
    }

    public Map<String, KeyGenerationResponse> generateKeyPair(int keySize) {
        try {
            KeyPairGenerator keyGenerator = KeyPairGenerator.getInstance(RSA_ALGORITHM);
            keyGenerator.initialize(keySize);
            KeyPair keyPair = keyGenerator.generateKeyPair();
            
            PublicKey publicKey = keyPair.getPublic();
            PrivateKey privateKey = keyPair.getPrivate();
            
            KeyGenerationResponse publicKeyResponse = KeyGenerationResponse.builder()
                .key(Base64.getEncoder().encodeToString(publicKey.getEncoded()))
                .keyType("PUBLIC")
                .algorithm(RSA_ALGORITHM)
                .keySize(keySize)
                .format("X.509")
                .build();
                
            KeyGenerationResponse privateKeyResponse = KeyGenerationResponse.builder()
                .key(Base64.getEncoder().encodeToString(privateKey.getEncoded()))
                .keyType("PRIVATE")
                .algorithm(RSA_ALGORITHM)
                .keySize(keySize)
                .format("PKCS#8")
                .build();
            
            Map<String, KeyGenerationResponse> result = new HashMap<>();
            result.put("publicKey", publicKeyResponse);
            result.put("privateKey", privateKeyResponse);
            
            return result;
        } catch (Exception e) {
            throw new RsaException("Failed to generate key pair: " + e.getMessage());
        }
    }

    public Map<String, Object> verifyKey(String keyString) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            byte[] keyBytes = Base64.getDecoder().decode(keyString);
            
            // Try to parse as public key
            try {
                KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);
                X509EncodedKeySpec publicKeySpec = new X509EncodedKeySpec(keyBytes);
                PublicKey publicKey = keyFactory.generatePublic(publicKeySpec);
                
                result.put("isValid", true);
                result.put("keyType", "PUBLIC");
                result.put("algorithm", publicKey.getAlgorithm());
                result.put("format", publicKey.getFormat());
                return result;
            } catch (Exception ignored) {}
            
            // Try to parse as private key
            try {
                KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);
                PKCS8EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(keyBytes);
                PrivateKey privateKey = keyFactory.generatePrivate(privateKeySpec);
                
                result.put("isValid", true);
                result.put("keyType", "PRIVATE");
                result.put("algorithm", privateKey.getAlgorithm());
                result.put("format", privateKey.getFormat());
                return result;
            } catch (Exception ignored) {}
            
            result.put("isValid", false);
            result.put("error", "Invalid RSA key format");
            return result;
            
        } catch (Exception e) {
            result.put("isValid", false);
            result.put("error", "Failed to decode key: " + e.getMessage());
            return result;
        }
    }

    public String encrypt(String data, String publicKeyString) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(publicKeyString);
            KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
            PublicKey publicKey = keyFactory.generatePublic(keySpec);
            
            Cipher cipher = Cipher.getInstance(RSA_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
            
            byte[] encryptedData = cipher.doFinal(data.getBytes());
            return Base64.getEncoder().encodeToString(encryptedData);
        } catch (Exception e) {
            throw new RsaException("Failed to encrypt data: " + e.getMessage());
        }
    }

    public String decrypt(String encryptedData, String privateKeyString) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(privateKeyString);
            KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
            PrivateKey privateKey = keyFactory.generatePrivate(keySpec);
            
            Cipher cipher = Cipher.getInstance(RSA_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, privateKey);
            
            byte[] decryptedData = cipher.doFinal(Base64.getDecoder().decode(encryptedData));
            return new String(decryptedData);
        } catch (Exception e) {
            throw new RsaException("Failed to decrypt data: " + e.getMessage());
        }
    }

    public String sign(String data, String privateKeyString) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(privateKeyString);
            KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
            PrivateKey privateKey = keyFactory.generatePrivate(keySpec);
            
            Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
            signature.initSign(privateKey);
            signature.update(data.getBytes());
            
            byte[] signatureBytes = signature.sign();
            return Base64.getEncoder().encodeToString(signatureBytes);
        } catch (Exception e) {
            throw new RsaException("Failed to sign data: " + e.getMessage());
        }
    }

    public boolean verifySignature(String data, String signatureString, String publicKeyString) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(publicKeyString);
            KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
            PublicKey publicKey = keyFactory.generatePublic(keySpec);
            
            Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
            signature.initVerify(publicKey);
            signature.update(data.getBytes());
            
            byte[] signatureBytes = Base64.getDecoder().decode(signatureString);
            return signature.verify(signatureBytes);
        } catch (Exception e) {
            throw new RsaException("Failed to verify signature: " + e.getMessage());
        }
    }

    public String exportKey(String keyString, String format) {
        try {
            if ("PEM".equalsIgnoreCase(format)) {
                return convertToPEM(keyString);
            } else if ("DER".equalsIgnoreCase(format)) {
                return keyString; // Already in DER format (Base64 encoded)
            } else {
                throw new RsaException("Unsupported format: " + format);
            }
        } catch (Exception e) {
            throw new RsaException("Failed to export key: " + e.getMessage());
        }
    }

    private String convertToPEM(String keyString) {
        // Simple PEM conversion - in production, you'd want more sophisticated detection
        StringBuilder pem = new StringBuilder();
        
        // Try to determine if it's a public or private key by attempting to parse
        Map<String, Object> keyInfo = verifyKey(keyString);
        String keyType = (String) keyInfo.get("keyType");
        
        if ("PUBLIC".equals(keyType)) {
            pem.append("-----BEGIN PUBLIC KEY-----\n");
        } else if ("PRIVATE".equals(keyType)) {
            pem.append("-----BEGIN PRIVATE KEY-----\n");
        } else {
            pem.append("-----BEGIN RSA KEY-----\n");
        }
        
        // Add line breaks every 64 characters
        for (int i = 0; i < keyString.length(); i += 64) {
            pem.append(keyString, i, Math.min(keyString.length(), i + 64));
            pem.append("\n");
        }
        
        if ("PUBLIC".equals(keyType)) {
            pem.append("-----END PUBLIC KEY-----");
        } else if ("PRIVATE".equals(keyType)) {
            pem.append("-----END PRIVATE KEY-----");
        } else {
            pem.append("-----END RSA KEY-----");
        }
        
        return pem.toString();
    }
}