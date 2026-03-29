package com.distribucion.backend.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class AESEncryptionUtil {

    private static final String ALGORITHM = "AES";
    private final byte[] secretKey;

    public AESEncryptionUtil(@Value("${aes.secret}") String secret) {
        this.secretKey = secret.getBytes(StandardCharsets.UTF_8);
        if (this.secretKey.length != 32) {
            throw new IllegalArgumentException("La clave AES debe tener exactamente 32 bytes para AES-256.");
        }
    }

    public String encrypt(String data) throws Exception {
        SecretKey key = new SecretKeySpec(secretKey, ALGORITHM);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] encryptedBytes = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    public String decrypt(String encryptedData) throws Exception {
        SecretKey key = new SecretKeySpec(secretKey, ALGORITHM);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedData));
        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }
}