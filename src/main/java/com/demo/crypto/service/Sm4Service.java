package com.demo.crypto.service;

import com.demo.crypto.exception.CryptoException;
import org.bouncycastle.crypto.engines.SM4Engine;
import org.bouncycastle.crypto.modes.CBCBlockCipher;
import org.bouncycastle.crypto.paddings.PaddedBufferedBlockCipher;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.crypto.params.ParametersWithIV;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;

@Service
public class Sm4Service {

    private static final int KEY_SIZE = 16; // SM4 uses 128-bit keys
    private static final int IV_SIZE = 16;  // SM4 uses 128-bit IV

    private String sessionKey;

    public void setSessionKey(String sessionKey) {
        this.sessionKey = sessionKey;
    }

    public boolean hasSessionKey() {
        return sessionKey != null && !sessionKey.isEmpty();
    }

    public String encrypt(String plaintext) {
        if (!hasSessionKey()) {
            throw new CryptoException("No session key available");
        }

        try {
            byte[] key = hexToBytes(sessionKey);
            if (key.length != KEY_SIZE) {
                throw new CryptoException("Invalid session key length");
            }

            // Generate random IV
            byte[] iv = new byte[IV_SIZE];
            new SecureRandom().nextBytes(iv);

            // Setup SM4 cipher
            SM4Engine engine = new SM4Engine();
            CBCBlockCipher blockCipher = new CBCBlockCipher(engine);
            PaddedBufferedBlockCipher cipher = new PaddedBufferedBlockCipher(blockCipher);

            KeyParameter keyParam = new KeyParameter(key);
            ParametersWithIV params = new ParametersWithIV(keyParam, iv);

            cipher.init(true, params);

            byte[] input = plaintext.getBytes("UTF-8");
            byte[] output = new byte[cipher.getOutputSize(input.length)];

            int len = cipher.processBytes(input, 0, input.length, output, 0);
            len += cipher.doFinal(output, len);

            // Combine IV and encrypted data
            byte[] result = new byte[IV_SIZE + len];
            System.arraycopy(iv, 0, result, 0, IV_SIZE);
            System.arraycopy(output, 0, result, IV_SIZE, len);

            return Base64.getEncoder().encodeToString(result);

        } catch (Exception e) {
            throw new CryptoException("Failed to encrypt with SM4: " + e.getMessage());
        }
    }

    public String decrypt(String ciphertext) {
        if (!hasSessionKey()) {
            throw new CryptoException("No session key available");
        }

        try {
            byte[] key = hexToBytes(sessionKey);
            if (key.length != KEY_SIZE) {
                throw new CryptoException("Invalid session key length");
            }

            byte[] encryptedData = Base64.getDecoder().decode(ciphertext);

            if (encryptedData.length < IV_SIZE) {
                throw new CryptoException("Invalid encrypted data length");
            }

            // Extract IV and encrypted data
            byte[] iv = new byte[IV_SIZE];
            byte[] encrypted = new byte[encryptedData.length - IV_SIZE];
            System.arraycopy(encryptedData, 0, iv, 0, IV_SIZE);
            System.arraycopy(encryptedData, IV_SIZE, encrypted, 0, encrypted.length);

            // Setup SM4 cipher
            SM4Engine engine = new SM4Engine();
            CBCBlockCipher blockCipher = new CBCBlockCipher(engine);
            PaddedBufferedBlockCipher cipher = new PaddedBufferedBlockCipher(blockCipher);

            KeyParameter keyParam = new KeyParameter(key);
            ParametersWithIV params = new ParametersWithIV(keyParam, iv);

            cipher.init(false, params);

            byte[] output = new byte[cipher.getOutputSize(encrypted.length)];

            int len = cipher.processBytes(encrypted, 0, encrypted.length, output, 0);
            len += cipher.doFinal(output, len);

            // Remove padding and convert to string
            byte[] result = new byte[len];
            System.arraycopy(output, 0, result, 0, len);

            return new String(result, "UTF-8");

        } catch (Exception e) {
            throw new CryptoException("Failed to decrypt with SM4: " + e.getMessage());
        }
    }

    private byte[] hexToBytes(String hex) {
        int length = hex.length();
        byte[] bytes = new byte[length / 2];
        for (int i = 0; i < length; i += 2) {
            bytes[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                                 + Character.digit(hex.charAt(i + 1), 16));
        }
        return bytes;
    }
}