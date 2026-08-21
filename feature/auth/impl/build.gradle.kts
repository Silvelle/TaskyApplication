plugins {
    alias(libs.plugins.tasky.android.library)
    alias(libs.plugins.tasky.android.compose)
}

android {
    namespace = "com.example.impl"
}

dependencies {
    implementation(project(":designsystem"))
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
