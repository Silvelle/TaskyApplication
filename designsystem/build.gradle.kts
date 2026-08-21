plugins {
    alias(libs.plugins.tasky.android.library)
    alias(libs.plugins.tasky.android.compose)
}

android {
    namespace = "com.example.designsystem"
}

dependencies {
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.ui)
}
