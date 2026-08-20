package com.example.tasky.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project

class KotlinJvmApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("tasky.kotlin.jvm.library")
            pluginManager.apply("application")
        }
    }
}
