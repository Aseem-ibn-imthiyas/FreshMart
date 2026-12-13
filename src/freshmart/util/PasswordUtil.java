
package freshmart.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class PasswordUtil {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";

    private static final int ITERATIONS = 210_000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private PasswordUtil() {
        // Prevent object creation.
    }

    /**
     * Generates a secure salted password hash.
     */
    public static String hashPassword(String password) {

        if (!InputValidator.isValidPassword(password)) {
            throw new IllegalArgumentException(
                    "Password must contain between 8 and 128 characters.");
        }

        byte[] salt = new byte[SALT_LENGTH];
        SECURE_RANDOM.nextBytes(salt);

        byte[] hash = deriveKey(
                password.toCharArray(),
                salt,
                ITERATIONS);

        return "PBKDF2$"
                + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Verifies a password against its stored hash.
     */
    public static boolean verifyPassword(
            String password,
            String storedHash) {

        if (password == null || storedHash == null) {
            return false;
        }

        try {

            String[] parts = storedHash.split("\\$", -1);

            if (parts.length != 4
                    || !parts[0].equals("PBKDF2")) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            // Prevent invalid or excessively expensive stored parameters.
            if (iterations < 100_000 || iterations > 1_000_000) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

            if (salt.length != SALT_LENGTH
                    || expectedHash.length != KEY_LENGTH / 8) {
                return false;
            }

            byte[] actualHash = deriveKey(
                    password.toCharArray(),
                    salt,
                    iterations);

            return MessageDigest.isEqual(
                    expectedHash,
                    actualHash);

        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    /**
     * Derives a cryptographic key using PBKDF2.
     */
    private static byte[] deriveKey(
            char[] password,
            byte[] salt,
            int iterations) {

        PBEKeySpec specification = new PBEKeySpec(
                password,
                salt,
                iterations,
                KEY_LENGTH);

        try {

            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);

            return factory.generateSecret(specification).getEncoded();

        } catch (GeneralSecurityException exception) {

            throw new IllegalStateException(
                    "Unable to generate secure password hash.",
                    exception);

        } finally {
            specification.clearPassword();
            java.util.Arrays.fill(password, '\0');
        }
    }
}
