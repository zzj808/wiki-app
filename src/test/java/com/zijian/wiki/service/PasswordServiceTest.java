/*
 * Name: Zijian Zheng
 * Student ID: 1580881
 * BIT235 Assessment 2 Part B
 */
package com.zijian.wiki.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit test for the password hashing logic.
 * This is the most important logic in the system because the login depends on it,
 * so it is tested without starting Spring.
 */
class PasswordServiceTest {

    private final PasswordService passwordService = new PasswordService();

    @Test
    @DisplayName("A hashed password is not the plain text password")
    void hashDoesNotStorePlainText() {
        String hash = passwordService.hash("secret123");

        assertNotEquals("secret123", hash);
        assertTrue(hash.contains(":"), "hash should be iterations:salt:hash");
    }

    @Test
    @DisplayName("The correct password matches its hash")
    void correctPasswordMatches() {
        String hash = passwordService.hash("secret123");

        assertTrue(passwordService.matches("secret123", hash));
    }

    @Test
    @DisplayName("A wrong password does not match the hash")
    void wrongPasswordDoesNotMatch() {
        String hash = passwordService.hash("secret123");

        assertFalse(passwordService.matches("secret124", hash));
        assertFalse(passwordService.matches("", hash));
        assertFalse(passwordService.matches(null, hash));
    }

    @Test
    @DisplayName("Two hashes of the same password are different because of the salt")
    void saltMakesHashesUnique() {
        String first = passwordService.hash("samePassword");
        String second = passwordService.hash("samePassword");

        assertNotEquals(first, second);
        assertTrue(passwordService.matches("samePassword", first));
        assertTrue(passwordService.matches("samePassword", second));
    }

    @Test
    @DisplayName("A malformed stored hash is rejected instead of throwing")
    void malformedHashIsRejected() {
        assertFalse(passwordService.matches("secret123", "not-a-real-hash"));
        assertFalse(passwordService.matches("secret123", null));
    }
}
