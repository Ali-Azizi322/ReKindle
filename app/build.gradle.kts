plugins {
    alias(libs.plugins.android.application)

}

android {
    namespace = "com.example.rekindle"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.rekindle"
        minSdk = 21
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        dataBinding = true
        viewBinding = true// This line enables data binding
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation("androidx.navigation:navigation-fragment-ktx:2.3.5") // Navigation component
    implementation("androidx.navigation:navigation-ui-ktx:2.3.5") // Navigation UI component
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
