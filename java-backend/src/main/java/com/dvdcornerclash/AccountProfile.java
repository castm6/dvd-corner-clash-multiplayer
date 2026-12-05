package com.dvdcornerclash;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Java domain model for an optional DVD Corner Clash player account.
 * Passwords are never retained as readable text; only a salted PBKDF2 hash is stored.
 */
public final class AccountProfile {
    private static final int SALT_BYTES = 16;
    private static final int HASH_BYTES = 32;
    private static final int ITERATIONS = 120_000;

    private final String id;
    private final String username;
    private final String displayName;
    private final String salt;
    private final String passwordHash;

    private AccountProfile(String id, String username, String displayName, String salt, String passwordHash) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.salt = salt;
        this.passwordHash = passwordHash;
    }

    public static AccountProfile register(String username, String displayName, char[] password) {
        String normalizedUsername = normalizeUsername(username);
        if (normalizedUsername == null) throw new IllegalArgumentException("Username must be 3-16 letters, numbers, dashes, or underscores.");
        if (password == null || password.length < 8 || password.length > 128) throw new IllegalArgumentException("Password must be 8-128 characters.");
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        String encodedSalt = Base64.getEncoder().encodeToString(salt);
        return new AccountProfile(UUID.randomUUID().toString(), normalizedUsername, sanitizeDisplayName(displayName), encodedSalt,
                hash(password, salt));
    }

    public boolean verifies(char[] password) {
        if (password == null) return false;
        byte[] candidate = Base64.getDecoder().decode(hash(password, Base64.getDecoder().decode(salt)));
        byte[] stored = Base64.getDecoder().decode(passwordHash);
        return MessageDigest.isEqual(stored, candidate);
    }

    public String id() { return id; }
    public String username() { return username; }
    public String displayName() { return displayName; }

    private static String normalizeUsername(String value) {
        String username = value == null ? "" : value.trim().toLowerCase();
        return username.matches("[a-z0-9_-]{3,16}") ? username : null;
    }

    private static String sanitizeDisplayName(String value) {
        String name = value == null ? "" : value.trim().replaceAll("[^a-zA-Z0-9 _-]", "");
        return (name.isEmpty() ? "Player" : name).substring(0, Math.min(16, name.length()));
    }

    private static String hash(char[] password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, HASH_BYTES * 8);
            byte[] value = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            spec.clearPassword();
            return Base64.getEncoder().encodeToString(value);
        } catch (Exception exception) {
            throw new IllegalStateException("Password hashing is unavailable.", exception);
        }
    }
}
