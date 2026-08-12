package com.example.app.rest
import io.ktor.http.HttpHeaders
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.callid.CallId
import io.ktor.server.plugins.callid.callIdMdc
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.request.httpMethod
import io.ktor.server.request.path
import org.slf4j.event.Level
import java.util.UUID

fun Application.configureMonitoring() {
    install(CallId) {
        header(HttpHeaders.XRequestId)

        verify { requestId ->
            requestId.length in 1..128 &&
                    requestId.all { character ->
                        character.isLetterOrDigit() ||
                                character == '-' ||
                                character == '_' ||
                                character == '.'
                    }
        }

        generate {
            UUID.randomUUID().toString()
        }
    }

    install(CallLogging) {
        level = Level.INFO
        callIdMdc("requestId")

        filter { call ->
            call.request.path() != "/health"
        }

        format { call ->
            val method = call.request.httpMethod.value
            val path = call.request.path()
            val status = call.response.status()?.value ?: 0

            "$method $path -> $status"
        }
    }
}
