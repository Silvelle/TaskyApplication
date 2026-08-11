package com.example.app

import com.example.app.rest.module
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.server.testing.testApplication
import org.junit.Assert.assertEquals
import org.junit.Test

class ApplicationTest {
    @Test
    fun healthApplication() = testApplication {
        application {
            module()
        }

        assertEquals("OK", client.get("/health").bodyAsText())
    }
}