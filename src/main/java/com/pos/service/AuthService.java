package com.pos.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * A utility class for handling password security.
 * Provides methods for hashing and checking passwords.
 */
public class AuthService {

    /**
     * Hashes a plain-text password using the SHA-256 algorithm.
     *
     * @param password The plain-text password to hash.
     * @return A Base64-encoded string of the SHA-256 hash.
     * @throws RuntimeException if SHA-256 algorithm is not available.
     */
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            // This should never happen on a standard Java platform
            throw new RuntimeException("Error hashing password: SHA-256 algorithm not found", e);
        }
    }

    /**
     * Checks if a given plain-text password matches a stored SHA-256 hash.
     *
     * @param plainPassword The plain-text password attempt.
     * @param hashedPassword The stored, hashed password from the database.
     * @return true if the passwords match, false otherwise.
     */
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        String hashedAttempt = hashPassword(plainPassword);
        return hashedAttempt.equals(hashedPassword);
    }
}