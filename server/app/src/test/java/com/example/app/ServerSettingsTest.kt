package com.example.app

import com.example.app.rest.ServerSettings
import io.ktor.server.config.ApplicationConfig
import org.junit.Assert.assertEquals
import org.junit.Test

class ServerSettingsTest {
    @Test
    fun `test configuration supplies auth settings`() {
        val settings = ServerSettings.load(
            ApplicationConfig("application-test.conf"),
        )

        assertEquals("tasky-test-server", settings.auth.jwtIssuer)
    }
}
