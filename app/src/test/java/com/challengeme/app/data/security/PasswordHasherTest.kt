package com.challengeme.app.data.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    private val hasher = PasswordHasher()

    @Test
    fun hash_isDeterministicForSameSalt() {
        val salt = hasher.generateSalt()
        val first = hasher.hash("Secret123", salt)
        val second = hasher.hash("Secret123", salt)
        assertTrue(first == second)
    }

    @Test
    fun differentSalts_produceDifferentHashes() {
        val first = hasher.hash("Secret123", hasher.generateSalt())
        val second = hasher.hash("Secret123", hasher.generateSalt())
        assertNotEquals(first, second)
    }

    @Test
    fun verify_acceptsCorrectPassword() {
        val salt = hasher.generateSalt()
        val hash = hasher.hash("Secret123", salt)
        assertTrue(hasher.verify("Secret123", salt, hash))
    }

    @Test
    fun verify_rejectsWrongPassword() {
        val salt = hasher.generateSalt()
        val hash = hasher.hash("Secret123", salt)
        assertFalse(hasher.verify("WrongPass1", salt, hash))
    }
}
