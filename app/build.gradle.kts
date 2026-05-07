import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Read local.properties for sensitive values
val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localPropertiesFile.inputStream().use { localProperties.load(it) }
}

val plexApiHost: String = localProperties.getProperty("plex.api.host", "")
val plexApiKey: String = localProperties.getProperty("plex.api.key", "")

android {
    version = "0.0.6"
    namespace = "com.kelley.plexrandomizer"

    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.kelley.plexrandomizer"
        minSdk = 26
        targetSdk = 36
        versionCode = 6
        versionName = "0.0.6"
        val appName = "Plex Randomizer"
        base.archivesName.set("${appName}-${versionName}")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            buildConfigField("String", "PLEX_API_HOST", "\"${plexApiHost}\"")
            buildConfigField("String", "PLEX_API_KEY", "\"${plexApiKey}\"")
        }
        debug {
            buildConfigField("String", "PLEX_API_HOST", "\"${plexApiHost}\"")
            buildConfigField("String", "PLEX_API_KEY", "\"${plexApiKey}\"")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.ui.text.google.fonts)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}