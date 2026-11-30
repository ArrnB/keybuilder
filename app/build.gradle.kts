import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// Release signing for the Play Store. The upload key and its passwords live in
// keystore.properties at the project root, which is never committed (see .gitignore and
// PLAY_STORE.md). Without that file, release builds are simply left unsigned.
val keystoreFile = rootProject.file("keystore.properties")
val keystore = Properties().apply { if (keystoreFile.exists()) keystoreFile.inputStream().use { load(it) } }

android {
    // The Kotlin package stays app.keybuilder; only the id the Play Store knows the app by
    // differs. That id can never change once the app is published.
    namespace = "app.keybuilder"
    compileSdk = 36

    defaultConfig {
        applicationId = "app.keybuilder.keyboard"
        minSdk = 26
        // Play requires API 36 (Android 16) for new apps and updates since 31 August 2026.
        targetSdk = 36
        // Play needs versionCode to go up with every upload.
        versionCode = 11
        versionName = "1.0.0"
    }

    signingConfigs {
        if (keystoreFile.exists()) {
            create("upload") {
                storeFile = rootProject.file(keystore.getProperty("storeFile"))
                storePassword = keystore.getProperty("storePassword")
                keyAlias = keystore.getProperty("keyAlias")
                keyPassword = keystore.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            if (keystoreFile.exists()) signingConfig = signingConfigs.getByName("upload")
            // R8 drops the unused parts of Compose, Material 3 and Coil, and the resources
            // nothing refers to: the release APK goes from about 8 MB to about 2 MB.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.savedstate)
    implementation(libs.kotlinx.serialization.json)
    // FileProvider and the "send a picture from the keyboard" helpers.
    implementation(libs.androidx.core.ktx)
    // Loads pictures and plays GIFs in the panels.
    implementation(libs.coil.compose)
    implementation(libs.coil.gif)

    testImplementation(libs.junit)
}
