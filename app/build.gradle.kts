// SPDX-License-Identifier: GPL-3.0-or-later
import java.util.Properties
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// One source of truth for the version, read by this build, the release workflow and F-Droid.
val versionProps = Properties().apply { rootProject.file("version.properties").inputStream().use { load(it) } }
val appVersionName: String = requireNotNull(versionProps.getProperty("versionName")) { "version.properties: versionName missing" }
val appVersionCode: Int = requireNotNull(versionProps.getProperty("versionCode")) { "version.properties: versionCode missing" }.toInt()
run {
    val m = requireNotNull(Regex("""(\d+)\.(\d+)\.(\d+)""").matchEntire(appVersionName)) {
        "version.properties: versionName '$appVersionName' must look like 1.2.3"
    }
    val (major, minor, patch) = m.destructured.toList().map { it.toInt() }
    require(minor <= 99 && patch <= 99) { "version.properties: minor and patch must be 0-99" }
    val expected = major * 10000 + minor * 100 + patch
    require(appVersionCode == expected) { "version.properties: versionCode must be $expected for $appVersionName, not $appVersionCode" }
}

android {
    namespace = "org.mathmeup.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "org.mathmeup.app"
        minSdk = 26
        targetSdk = 36
        versionCode = appVersionCode
        versionName = appVersionName
    }

    // Release signing comes from environment variables set by the release workflow; the key is never in the repo.
    val keystore = System.getenv("MATHMEUP_KEYSTORE_FILE")
    signingConfigs {
        if (keystore != null) {
            create("release") {
                storeFile = file(keystore)
                storePassword = System.getenv("MATHMEUP_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("MATHMEUP_KEY_ALIAS")
                keyPassword = System.getenv("MATHMEUP_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            if (keystore != null) signingConfig = signingConfigs.getByName("release")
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
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            isReturnDefaultValues = true // android.util.Log in plain JVM tests
            all {
                // Screenshot tests write PNGs to app/build/outputs/roborazzi for review.
                it.systemProperty("roborazzi.test.record", "true")
            }
        }
    }
    dependenciesInfo {
        // The dependency report is encrypted for Google; F-Droid rejects APKs that carry it.
        // The app bundle keeps it for Google Play.
        includeInApk = false
        includeInBundle = true
    }
    lint {
        warningsAsErrors = false
        abortOnError = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.datastore.preferences)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
