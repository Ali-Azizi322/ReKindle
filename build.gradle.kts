// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    id("com.google.gms.google-services") version "4.4.2" apply false
}

buildscript {
    repositories {
        google() // Required for Android Gradle Plugin
        mavenCentral() // Required for Kotlin Gradle Plugin
    }
    dependencies {
        dependencies {
            classpath("com.android.tools.build:gradle:8.1.1")
        }
// Android Gradle Plugin
        //classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:1.8.22") // Kotlin Gradle Plugin
        classpath("com.google.gms:google-services:4.3.15") // for firebase
    }
}

allprojects {
    // No need for repositories here if you're using settings.gradle.kts for central repository management
}
