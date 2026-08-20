package com.example.app.rest

import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import kotlinx.serialization.Serializable

@Serializable
internal data class HealthResponse(
    val status: String,
)

fun Route.healthRoutes() {
    get("/health") {
        call.respond(
            status = HttpStatusCode.OK,
            message = HealthResponse(status = "ok"),
        )
    }
}
