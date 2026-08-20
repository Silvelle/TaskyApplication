plugins {
    alias(libs.plugins.tasky.kotlin.jvm.library)
    alias(libs.plugins.jetbrains.kotlin.serialization)
}

dependencies {
    api(libs.kotlinx.serialization.core)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.serialization.json)
}
