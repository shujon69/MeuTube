plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val youtubeApiKey = providers.gradleProperty("YOUTUBE_API_KEY").orElse("").get()

android {
    namespace = "com.example.mytube"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.mytube"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "2.0"
        buildConfigField("String", "YOUTUBE_API_KEY", "\"$youtubeApiKey\"")
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
