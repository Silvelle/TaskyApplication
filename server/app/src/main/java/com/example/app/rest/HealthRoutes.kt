package com.example.app.rest

import android.app.Application
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import kotlinx.serialization.Serializable
import io.ktor.server.routing.get
@Serializable
internal data class HealthRespone(
    val status: String
)

fun Route.healthRoutes() {
    get("/health") {
      call.respond(
          status = HttpStatusCode.OK,
          message = HealthRespone(status = "ok")
      )
    }
}