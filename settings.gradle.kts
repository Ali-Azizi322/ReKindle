pluginManagement {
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
    plugins {
        id("com.android.application") version "8.0.0" apply false // Add the Android application plugin
        id("org.jetbrains.kotlin.android") version "1.8.22" apply false // Add the Kotlin Android plugin
        id("org.jetbrains.kotlin.kapt") version "1.8.22" // Add the kapt plugin
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "ReKindle"
include(":app", ":ReKindle")  // Add ':ReKindle' if it's a separate module
