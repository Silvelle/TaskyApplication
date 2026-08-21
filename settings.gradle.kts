// plugin manager, tells Gradle where to find and download buil plugins
pluginManagement {
    // includes a local project that contains Gradle plugins
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
// dependency managment configures where Gradle finds libraris and endorces dependency consistency
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
    }
}

// modules inclluded in projet
rootProject.name = "TaskyApplication"
include(":app")
include(":core:database")
include(":core:data")
include(":core:model")
include(":core:network")
include(":core:domain")
include(":core:navigation")
include(":designsystem")

include(":feature:note:api")
include(":feature:note:impl")
include(":feature:auth:impl")
include(":feature:feature:api")
include(":app:sync")
include(":shared:api")
include(":feature:auth:api")

include(":server:app")
include(":server:auth")
include(":server:presistence")


// checking a minimum javaversion at build time
check(JavaVersion.current().isCompatibleWith(JavaVersion.VERSION_17)) {
    """
    Now in Android requires JDK 17+ but it is currently using JDK ${JavaVersion.current()}.
    Java Home: [${System.getProperty("java.home")}]
    https://developer.android.com/build/jdks#jdk-config-in-studio
    """.trimIndent()
}
