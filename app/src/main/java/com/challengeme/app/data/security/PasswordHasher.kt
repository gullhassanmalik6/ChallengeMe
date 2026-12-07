package com.challengeme.app.data.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Local-only salted SHA-256 hasher for Phase 2 development auth.
 * Production authentication will use Firebase / backend verification.
 */
@Singleton
class PasswordHasher @Inject constructor() {

    fun generateSalt(): String {
        val bytes = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    fun hash(password: String, saltHex: String): String {
        val digest = MessageDigest.getInstance(ALGORITHM)
        digest.update(saltHex.hexToBytes())
        digest.update(password.toByteArray(Charsets.UTF_8))
        return digest.digest().toHex()
    }

    fun verify(password: String, saltHex: String, expectedHash: String): Boolean {
        val actual = hash(password, saltHex)
        return MessageDigest.isEqual(
            actual.toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8),
        )
    }

    private fun ByteArray.toHex(): String = joinToString(separator = "") { byte ->
        "%02x".format(byte)
    }

    private fun String.hexToBytes(): ByteArray {
        require(length % 2 == 0) { "Hex string must have even length" }
        return chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }

    private companion object {
        const val ALGORITHM = "SHA-256"
        const val SALT_BYTES = 16
    }
}
