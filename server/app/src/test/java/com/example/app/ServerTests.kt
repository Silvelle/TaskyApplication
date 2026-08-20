package com.example.app

import com.example.app.rest.installHttp
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ServerTests {
    @Test
    fun `health endpoint responds without production infrastructure`() = testApplication {
        application {
            installHttp()
        }

        val response = client.get("/health")

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("""{"status":"ok"}""", response.bodyAsText())
        assertNotNull(response.headers[HttpHeaders.XRequestId])
    }
}
