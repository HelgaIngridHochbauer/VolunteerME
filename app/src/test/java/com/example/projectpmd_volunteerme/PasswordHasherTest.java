package com.example.projectpmd_volunteerme;

import com.example.projectpmd_volunteerme.util.PasswordHasher;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

/**
 * Unit tests for the password hashing utility
 */
public class PasswordHasherTest {

    @Test
    public void hashIsDeterministic() {
        assertEquals(PasswordHasher.hash("password123"), PasswordHasher.hash("password123"));
    }

    @Test
    public void hashDiffersForDifferentInputs() {
        assertNotEquals(PasswordHasher.hash("password123"), PasswordHasher.hash("password124"));
    }

    @Test
    public void hashDoesNotContainPlaintext() {
        String hash = PasswordHasher.hash("mySecretPassword");
        assertNotEquals("mySecretPassword", hash);
        assertEquals(false, hash.contains("mySecretPassword"));
    }

    @Test
    public void hashMatchesKnownSha256Vector() {
        // SHA-256 of "password" (well-known test vector)
        assertEquals(
                "5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8",
                PasswordHasher.hash("password"));
    }
}
