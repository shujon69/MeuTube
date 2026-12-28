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
        val run = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 2
        versionCode = run
        versionName = "2.0.$run"
        buildConfigField("String", "YOUTUBE_API_KEY", "\"$youtubeApiKey\"")
    }

    // GitHub Secrets-e key thakle protiti build oi ek key diye sign hoy
    signingConfigs {
        getByName("debug") {
            val path = System.getenv("KEYSTORE_FILE")
            if (!path.isNullOrEmpty()) {
                storeFile = file(path)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = "meutube"
                keyPassword = System.getenv("KEYSTORE_PASSWORD")
            }
        }
    }

    buildTypes {
        getByName("debug") { isDebuggable = false }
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
