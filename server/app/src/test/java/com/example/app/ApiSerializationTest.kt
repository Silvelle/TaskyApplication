package com.example.app

import com.example.api.AuthResponseDto
import com.example.api.ErrorResponseDto
import com.example.api.GoogleLoginRequest
import com.example.api.UserDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test


class ApiSerializationTest {

    private val json = Json {
        encodeDefaults = true
        explicitNulls = false
    }

    @Test
    fun `Google login request keeps its wire format`() {
        val encoded = json.encodeToString(
            GoogleLoginRequest(idToken = "google-id-token"),
        )

        assertEquals(
            """{"idToken":"google-id-token"}""",
            encoded,
        )
    }

    @Test
    fun `auth response keeps its wire format`() {
        val response = AuthResponseDto(
            accessToken = "access-token",
            refreshToken = "refresh-token",
            expiresInSeconds = 900,
            user = UserDto(
                id = "user-1",
                displayName = "Anastasia",
                email = null,
                avatarUrl = null,
            ),
        )

        assertEquals(
            """{"accessToken":"access-token","refreshToken":"refresh-token","tokenType":"Bearer","expiresInSeconds":900,"user":{"id":"user-1","displayName":"Anastasia"}}""",
            json.encodeToString(response),
        )
    }

    @Test
    fun `error response keeps its wire format`() {
        val encoded = json.encodeToString(
            ErrorResponseDto(
                code = "not_found",
                message = "The requested resource was not found.",
                requestId = "request-1",
            ),
        )

        assertEquals(
            """{"code":"not_found","message":"The requested resource was not found.","requestId":"request-1"}""",
            encoded,
        )
    }
}
