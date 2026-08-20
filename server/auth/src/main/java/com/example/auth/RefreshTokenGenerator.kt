package com.example.auth

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64


data class GeneratedRefreshToken(
    val value: String,
    val hash: ByteArray,
)

class RefreshTokenGenerator(
    private val secureRandom: SecureRandom = SecureRandom(),
) {
    fun generate(): GeneratedRefreshToken {
        val randomBytes = ByteArray(32)
        secureRandom.nextBytes(randomBytes)

        val value = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(randomBytes)

        return GeneratedRefreshToken(
            value = value,
            hash = hash(value)
        )
    }

    fun hash(value: String): ByteArray =
        MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(StandardCharsets.US_ASCII))
}