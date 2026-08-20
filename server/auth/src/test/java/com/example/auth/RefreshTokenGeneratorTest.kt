package com.example.auth

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Base64

class RefreshTokenGeneratorTest {
    private val generator = RefreshTokenGenerator()

    @Test
    fun `generated value contains 256 random bits`() {
        val token = generator.generate()

        assertEquals(
            32,
            Base64.getUrlDecoder().decode(token.value).size,
        )
        assertTrue(token.value.matches(Regex("[A-Za-z0-9_-]+")))
    }

    @Test
    fun `two generated tokens differ`() {
        val first = generator.generate()
        val second = generator.generate()

        assertFalse(first.value == second.value)
        assertFalse(first.hash.contentEquals(second.hash))
    }

    @Test
    fun `stored hash is SHA-256 of presented token`() {
        val value = "presented-refresh-token"
        val expected = MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(StandardCharsets.US_ASCII))

        assertArrayEquals(expected, generator.hash(value))
    }
}
