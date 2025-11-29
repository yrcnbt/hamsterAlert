package com.example.hamsteralert.util;

import com.example.hamsteralert.model.Futoi;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.id.IdentifierGenerator;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Component
public class HashIdGenerator {

    public String generate(Futoi futoi) {
        // Вычисляем хеш-сумму на основе полей объекта
        String hash = calculateHash(futoi);
        return hash;
    }

    private String calculateHash(Object object) {
        if (object instanceof Futoi entity) {
            String data = entity.getTradedate().toString() + entity.getTradetime() + entity.getClgroup() + entity.getTicker(); // Комбинируем поля
            return getSha256Hash(data);
        }
        throw new IllegalArgumentException("Unsupported entity type");
    }

    private String getSha256Hash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }
}