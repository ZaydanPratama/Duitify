
package com.example.duitify.data.security

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {

    private const val ALGORITHM = "PBKDF2WithHmacSHA1"
    private const val ITERATIONS = 310_000
    private const val KEY_LENGTH = 256
    private const val SALT_LENGTH = 16

    data class HashedPassword(
        val hash: String,
        val salt: String
    )

    fun hash(password: String): HashedPassword {
        val salt = ByteArray(SALT_LENGTH)
        SecureRandom().nextBytes(salt)

        val hashBytes = deriveKey(password, salt)

        return HashedPassword(
            hash = Base64.encodeToString(
                hashBytes,
                Base64.NO_WRAP
            ),
            salt = Base64.encodeToString(
                salt,
                Base64.NO_WRAP
            )
        )
    }

    fun verify(
        password: String,
        expectedHash: String,
        saltString: String
    ): Boolean {
        return try {
            val salt = Base64.decode(
                saltString,
                Base64.NO_WRAP
            )

            val expectedBytes = Base64.decode(
                expectedHash,
                Base64.NO_WRAP
            )

            val actualBytes = deriveKey(password, salt)

            MessageDigest.isEqual(
                expectedBytes,
                actualBytes
            )
        } catch (_: Exception) {
            false
        }
    }

    private fun deriveKey(
        password: String,
        salt: ByteArray
    ): ByteArray {
        val spec = PBEKeySpec(
            password.toCharArray(),
            salt,
            ITERATIONS,
            KEY_LENGTH
        )

        return try {
            SecretKeyFactory
                .getInstance(ALGORITHM)
                .generateSecret(spec)
                .encoded
        } finally {
            spec.clearPassword()
        }
    }
}
