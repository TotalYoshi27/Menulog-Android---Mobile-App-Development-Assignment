package com.example.assignment1;

import android.util.Base64;

import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/*
    This file is responsible for hashing passwords with a random salt (PBKDF2-HMAC-SHA256) and for
    checking a typed password against a stored salt and hash. It is shared by registration, login
    and the seeded accounts, so passwords are never stored as plain text.
 */
public final class PasswordHasher {

    // Hashing settings: algorithm, number of repeats, hash length (bits) and salt length (bytes):
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 120000;
    private static final int HASH_LENGTH_BITS = 256;
    private static final int SALT_BYTES = 16;

    private PasswordHasher() {
    }

    // Create a new random salt, as Base64 text.
    public static String newSalt() {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        return Base64.encodeToString(salt, Base64.NO_WRAP);
    }

    // Hash a password with the given Base64 salt and return the hash as Base64 text.
    public static String hash(String password, String saltBase64) throws Exception {
        byte[] salt = Base64.decode(saltBase64, Base64.DEFAULT);
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, HASH_LENGTH_BITS);
        try {
            byte[] hash = SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
            return Base64.encodeToString(hash, Base64.NO_WRAP);
        } finally {
            spec.clearPassword(); // wipe the password from memory
        }
    }

    // Check a typed password against a stored salt and hash
    public static boolean matches(String password, String saltBase64, String expectedHashBase64)
            throws Exception {
        byte[] expected = Base64.decode(expectedHashBase64, Base64.DEFAULT);
        byte[] actual = Base64.decode(hash(password, saltBase64), Base64.DEFAULT);
        return MessageDigest.isEqual(expected, actual);
    }
}