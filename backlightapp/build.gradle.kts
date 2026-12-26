import java.util.Properties

// Xadarr Backlight: the WLED strip behind the TV follows the screen. Its own small app (no
// Compose, no Xadarr code) so it installs only on the TV box in front of the strip and a change
// builds in about a minute.
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.xadarr.backlight"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.xadarr.backlight"
        minSdk = 24
        targetSdk = 35
        versionCode = 11
        versionName = "1.10"
    }

    signingConfigs {
        create("release") {
            val keystorePropertiesFile = rootProject.file("keystore.properties")
            if (keystorePropertiesFile.exists()) {
                val keystoreProperties = Properties()
                keystoreProperties.load(keystorePropertiesFile.inputStream())
                storeFile = rootProject.file("app/" + keystoreProperties["storeFile"] as String).takeIf { it.exists() }
                    ?: rootProject.file(keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
            }
        }
    }

    buildTypes {
        val releaseSigning = signingConfigs.getByName("release").takeIf { it.storeFile?.exists() == true }
        getByName("debug") {
            if (releaseSigning != null) signingConfig = releaseSigning
        }
        getByName("release") {
            isMinifyEnabled = false
            signingConfig = releaseSigning ?: signingConfigs.getByName("debug")
        }
    }

    sourceSets["main"].java.srcDirs("src/main/kotlin")

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
