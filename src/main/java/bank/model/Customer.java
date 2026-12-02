package bank.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class Customer {
    private final String customerId;
    private final String passwordHash;

    public Customer(String customerId, String passwordHash) {
        this.customerId = customerId;
        this.passwordHash = passwordHash;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean verifyPassword(String rawPassword) {
        if (rawPassword == null || passwordHash == null) return false;
        return passwordHash.equalsIgnoreCase(hashPassword(rawPassword)) || passwordHash.equals(rawPassword);
    }

    public static String hashPassword(String rawPassword) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
