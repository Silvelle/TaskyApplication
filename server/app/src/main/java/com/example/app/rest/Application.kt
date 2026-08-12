package com.example.app.rest

import io.ktor.server.application.Application
import io.ktor.server.routing.routing


fun Application.module() {
    configureSettings()
    configureSerialization()
    configureMonitoring()
    configureStatusPages()

    routing {
        healthRoutes()
    }
}