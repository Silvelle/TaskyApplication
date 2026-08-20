package com.example.app.rest

import io.ktor.server.application.Application
import io.ktor.server.routing.routing

fun Application.module() {
    configureSettings()
    installHttp()
}

internal fun Application.installHttp() {
    configureSerialization()
    configureMonitoring()
    configureStatusPages()

    routing {
        healthRoutes()
    }
}
