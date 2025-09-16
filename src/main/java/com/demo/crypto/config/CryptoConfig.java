package com.demo.crypto.config;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.Security;

@Configuration
public class CryptoConfig {

    static {
        // Add BouncyCastle provider for SM4 support
        Security.addProvider(new BouncyCastleProvider());
    }

    @Bean
    public String cryptoProviderInfo() {
        return "BouncyCastle provider initialized for SM4 encryption";
    }
}