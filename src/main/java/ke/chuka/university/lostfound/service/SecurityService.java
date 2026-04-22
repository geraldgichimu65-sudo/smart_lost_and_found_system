package ke.chuka.university.lostfound.service;

import org.apache.commons.codec.binary.Hex;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Handles password hashing and verification using SHA-256 with salt.
 */
public class SecurityService {
    private static final Logger logger = LoggerFactory.getLogger(SecurityService.class);
    private static final String HASH_ALGORITHM = "SHA-256";
    private static final int SALT_LENGTH = 32;

    private final SecureRandom secureRandom;

    public SecurityService() {
        this.secureRandom = new SecureRandom();
    }

    /**
     * Generates a cryptographically secure random salt.
     */
    public String generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        secureRandom.nextBytes(salt);
        return Hex.encodeHexString(salt);
    }

    /**
     * Hashes a password with the provided salt using SHA-256.
     * 
     * @param password Plain text password
     * @param salt Salt value
     * @return Hexadecimal hash string
     */
    public String hashPassword(String password, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
            String saltedPassword = password + salt;
            byte[] hashBytes = digest.digest(saltedPassword.getBytes());
            return Hex.encodeHexString(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            logger.error("Hash algorithm not available", e);
            throw new RuntimeException("Password hashing failed", e);
        }
    }

    /**
     * Verifies a password against a stored hash and salt.
     * 
     * @param password Plain text password to verify
     * @param storedHash Stored password hash
     * @param salt Salt used for the stored hash
     * @return true if password matches, false otherwise
     */
    public boolean verifyPassword(String password, String storedHash, String salt) {
        String computedHash = hashPassword(password, salt);
        return computedHash.equals(storedHash);
    }

    /**
     * Generates a secure random filename for image storage.
     */
    public String generateSecureFileName(String originalExtension) {
        byte[] randomBytes = new byte[16];
        secureRandom.nextBytes(randomBytes);
        String randomName = Hex.encodeHexString(randomBytes);
        return randomName + (originalExtension.startsWith(".") ? originalExtension : "." + originalExtension);
    }
}
