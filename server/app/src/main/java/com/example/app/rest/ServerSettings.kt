package com.example.app.rest

import io.ktor.server.config.ApplicationConfig
import io.ktor.server.config.ApplicationConfigurationException
import io.ktor.util.AttributeKey
import io.ktor.server.application.Application

class ServerSettings(
    val auth: AuthSettings,
) {
    companion object {
        fun load(config: ApplicationConfig): ServerSettings {
            val authConfig = config.config("tasky.auth")

            val jwtSecret = authConfig.requiredString("jwtSecret")

            if (jwtSecret.length < 32) {
                throw ApplicationConfigurationException(
                    "tasky.auth.jwtSecret must contain at least 32 characters",
                )
            }

            return ServerSettings(
                auth = AuthSettings(
                    googleClientId = authConfig.requiredString("googleClientId"),
                    jwtIssuer = authConfig.requiredString("jwtIssuer"),
                    jwtAudience = authConfig.requiredString("jwtAudience"),
                    jwtSecret = jwtSecret,
                    accessTokenTtlSeconds =
                        authConfig.requiredPositiveLong("accessTokenTtlSeconds"),
                ),
            )
        }
    }
}

data class AuthSettings(
    val googleClientId: String,
    val jwtIssuer: String,
    val jwtAudience: String,
    val jwtSecret: String,
    val accessTokenTtlSeconds: Long,
)

private fun ApplicationConfig.requiredString(path: String): String =
    propertyOrNull(path)
        ?.getString()
        ?.trim()
        ?.takeIf(String::isNotEmpty)
        ?: throw ApplicationConfigurationException(
            "Missing required configuration: $path",
        )

private fun ApplicationConfig.requiredPositiveLong(path: String): Long {
    val rawValue = requiredString(path)
    val value = rawValue.toLongOrNull()
    if (value == null || value <= 0) {
        throw ApplicationConfigurationException(
            "Configuration $path must be a positive integer",
        )
    }
    return value
}

val ServerSettingsKey = AttributeKey<ServerSettings>("ServerSettings")
fun Application.configureSettings() {
    attributes.put(
        ServerSettingsKey,
        ServerSettings.load(environment.config),
    )
}
