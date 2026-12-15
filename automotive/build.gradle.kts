import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val localReleaseSigningProperties = Properties().apply {
    rootProject.file(".private/release-signing.properties")
        .takeIf { it.isFile }
        ?.inputStream()
        ?.use { load(it) }
}
val releaseKeystorePath = providers.environmentVariable("ANDROID_KEYSTORE_PATH").orNull
    ?: rootProject.file(".private/release-signing.jks")
        .takeIf { it.isFile }
        ?.absolutePath
    ?: "missing-release-keystore.jks"

fun releaseSigningValue(environmentName: String, propertyName: String): String =
    providers.environmentVariable(environmentName).orNull
        ?: localReleaseSigningProperties.getProperty(propertyName, "")

android {
    namespace = "com.shilapi.xcertplay"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.shihab.diplay.automotive"
        minSdk = 28
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0-beta"

    }

    signingConfigs {
        create("release") {
            storeFile = file(releaseKeystorePath)
            storePassword = releaseSigningValue("ANDROID_KEYSTORE_PASSWORD", "ANDROID_KEYSTORE_PASSWORD")
            keyAlias = releaseSigningValue("ANDROID_KEY_ALIAS", "ANDROID_KEY_ALIAS")
            keyPassword = releaseSigningValue("ANDROID_KEY_PASSWORD", "ANDROID_KEY_PASSWORD")
        }
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(project(":common"))
    implementation(project(":shared"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.app.automotive)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
