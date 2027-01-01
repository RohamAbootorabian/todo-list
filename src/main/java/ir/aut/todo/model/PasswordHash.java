package ir.aut.todo.model;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * The stored, one-way form of a password: a random salt and the PBKDF2 digest.
 *
 * @param value the salt and digest, both in Base64, joined by a colon
 */
public record PasswordHash(String value) {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 120_000;
    private static final int KEY_BITS = 256;
    private static final int SALT_BYTES = 16;
    private static final String SEPARATOR = ":";

    /**
     * Hashes a password with a new random salt.
     *
     * @param password the chosen password
     * @return its stored form
     */
    public static PasswordHash of(Password password) {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        Base64.Encoder encoder = Base64.getEncoder();
        return new PasswordHash(encoder.encodeToString(salt) + SEPARATOR
                + encoder.encodeToString(digest(password.value(), salt)));
    }

    /**
     * Reports whether a typed password is the one that was hashed.
     *
     * @param typed the password as typed at login
     * @return true when it is the same password
     */
    public boolean matches(String typed) {
        String[] parts = value.split(SEPARATOR);
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expected = Base64.getDecoder().decode(parts[1]);
        return MessageDigest.isEqual(expected, digest(typed, salt));
    }

    private static byte[] digest(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_BITS);
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException cause) {
            throw new IllegalStateException(ALGORITHM + " is not available", cause);
        }
    }
}
