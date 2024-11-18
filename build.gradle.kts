// Top-level build file where you can add configuration options common to all sub-projects/modules.

buildscript {
    repositories {
        google() // Required for Android Gradle Plugin
        mavenCentral() // Required for Kotlin Gradle Plugin
    }
    dependencies {
        classpath("com.android.tools.build:gradle:8.0.0") // Android Gradle Plugin
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:1.8.22") // Kotlin Gradle Plugin
    }
}

allprojects {
    // No need for repositories here if you're using settings.gradle.kts for central repository management
}