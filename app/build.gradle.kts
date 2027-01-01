import java.util.Base64

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val ksB64: String? = System.getenv("SIGNING_KEYSTORE_B64")?.takeIf { it.isNotBlank() }

if (System.getenv("GITHUB_ACTIONS") == "true" && gradle.startParameter.taskNames.any { it.contains("release", ignoreCase = true) }) {
    require(ksB64 != null) { "Missing release signing key" }
}

android {
    namespace = "tw.local.cutepets"
    compileSdk = 35

    defaultConfig {
        applicationId = "tw.local.cutepets"
        minSdk = 24
        targetSdk = 34
        versionCode = 16
        versionName = "3.9.1"
    }

    signingConfigs {
        if (ksB64 != null) {
            create("release") {
                val f = rootProject.file("release.jks")
                f.writeBytes(Base64.getMimeDecoder().decode(ksB64))
                storeFile = f
                storePassword = System.getenv("SIGNING_STORE_PASSWORD")
                keyAlias = System.getenv("SIGNING_KEY_ALIAS")
                keyPassword = System.getenv("SIGNING_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug { applicationIdSuffix = ".studio" }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = if (ksB64 != null) signingConfigs.getByName("release") else signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    androidResources { noCompress += listOf("webp", "wav") }
}

dependencies {
    val bom = platform("androidx.compose:compose-bom:2024.09.00")
    implementation(bom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.core:core-ktx:1.13.1")
}


