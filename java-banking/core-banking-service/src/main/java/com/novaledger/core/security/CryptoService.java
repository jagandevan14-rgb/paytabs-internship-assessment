package com.novaledger.core.security;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

@Service
public class CryptoService {

    private final byte[] secret;

    public CryptoService(
            @Value("${BANK_CARD_SECRET}") String secret) {
        if (secret.length() < 32) {
            throw new IllegalArgumentException(
                "Card secret must contain at least 32 characters");
        }
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
    }

    public String hashPin(String pin) {
        try {
            MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

            return HexFormat.of().formatHex(
                digest.digest(pin.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("PIN hashing failed", e);
        }
    }

    public boolean verifyPin(String pin, String storedHash) {
        return MessageDigest.isEqual(
            hashPin(pin).getBytes(StandardCharsets.UTF_8),
            storedHash.getBytes(StandardCharsets.UTF_8));
    }

    public String cardToken(String cardNumber) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");

            mac.init(new SecretKeySpec(secret, "HmacSHA256"));

            return HexFormat.of().formatHex(
                mac.doFinal(
                    cardNumber.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Card tokenization failed", e);
        }
    }
}
