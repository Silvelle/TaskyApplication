plugins {
    alias(libs.plugins.tasky.kotlin.jvm.library)
}

dependencies {
    implementation(project(":server:auth"))
}
