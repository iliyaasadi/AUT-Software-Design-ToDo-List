package ir.aut.todo.infrastructure;

import ir.aut.todo.domain.model.PasswordHash;
import ir.aut.todo.service.PasswordHasher;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/** PBKDF2-HMAC-SHA256 with a random 16 byte salt. Stored as "iterations:salt:hash" (Base64). */
public class Pbkdf2PasswordHasher implements PasswordHasher {
    private static final int ITERATIONS = 65_536;
    private static final int KEY_BITS = 256;

    private final SecureRandom random = new SecureRandom();

    @Override
    public PasswordHash hash(String plainPassword) {
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        byte[] digest = derive(plainPassword, salt, ITERATIONS);
        Base64.Encoder encoder = Base64.getEncoder();
        return new PasswordHash(ITERATIONS + ":" + encoder.encodeToString(salt) + ":" + encoder.encodeToString(digest));
    }

    @Override
    public boolean matches(String plainPassword, PasswordHash hash) {
        String[] parts = hash.value().split(":");
        int iterations = Integer.parseInt(parts[0]);
        byte[] salt = Base64.getDecoder().decode(parts[1]);
        byte[] expected = Base64.getDecoder().decode(parts[2]);
        return MessageDigest.isEqual(expected, derive(plainPassword, salt, iterations));
    }

    private static byte[] derive(String password, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is not available", e);
        }
    }
}
