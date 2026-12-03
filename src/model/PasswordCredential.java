package model;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Stores a salted password hash instead of the original password. */
final class PasswordCredential {
    private static final int ITERATIONS = 120000;
    private static final int HASH_LENGTH = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final String salt;
    private final String hash;

    private PasswordCredential(String salt, String hash) {
        this.salt = salt;
        this.hash = hash;
    }

    static PasswordCredential create(String password) {
        byte[] saltBytes = new byte[16];
        RANDOM.nextBytes(saltBytes);
        String salt = Base64.getEncoder().encodeToString(saltBytes);
        String hash = Base64.getEncoder().encodeToString(derive(password, saltBytes));
        return new PasswordCredential(salt, hash);
    }

    static PasswordCredential fromStored(String salt, String hash) {
        byte[] saltBytes = Base64.getDecoder().decode(salt);
        byte[] hashBytes = Base64.getDecoder().decode(hash);
        if (saltBytes.length != 16 || hashBytes.length != HASH_LENGTH / 8) {
            throw new IllegalArgumentException("Invalid saved password data.");
        }
        return new PasswordCredential(salt, hash);
    }

    boolean matches(String password) {
        byte[] savedHash = Base64.getDecoder().decode(hash);
        byte[] attemptHash = derive(password, Base64.getDecoder().decode(salt));
        return MessageDigest.isEqual(savedHash, attemptHash);
    }

    String getSalt() {
        return salt;
    }

    String getHash() {
        return hash;
    }

    private static byte[] derive(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, HASH_LENGTH);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("Could not verify password.", e);
        } finally {
            spec.clearPassword();
        }
    }
}
