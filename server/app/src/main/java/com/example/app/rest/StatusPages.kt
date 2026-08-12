package com.example.app.rest


import com.example.api.ErrorResponseDto
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.callid.callId
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.plugins.statuspages.exception
import io.ktor.server.response.respond


fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<BadRequestException> { call, _ ->
            call.respondError(
                status = HttpStatusCode.BadRequest,
                code = "invalid_request",
                message = "The request is invalid",
            )
        }

        exception<Throwable> { call, cause ->
            call.application.log.error(
                "Unhandled request failure: requestId={}, exceptionType={}",
                call.callId,
                cause::class.qualifiedName
            )

            call.respondError(
                status = HttpStatusCode.InternalServerError,
                code = "internal_error",
                message = "An unexpected error occured"
            )
        }

        status(HttpStatusCode.NotFound) {
            call, status -> call.respondError(
                status = status,
                code = "not_found",
                message = "The requested resource was not found"
            )
        }
    }
}

private suspend fun ApplicationCall.respondError(
    status: HttpStatusCode,
    code: String,
    message: String
) {
    respond(
        status = status,
        message = ErrorResponseDto(
            code = code,
            message = message,
            requestId = callId ?: "unavailable"
        ),
    )
}
