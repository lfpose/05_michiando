plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// CI passes the GitHub run number so every release installs over the previous one.
val buildNumber = (System.getenv("VERSION_CODE") ?: "1").toInt()

android {
    namespace = "cl.pose.michiando"
    compileSdk = 35

    defaultConfig {
        applicationId = "cl.pose.michiando"
        minSdk = 26
        targetSdk = 35
        versionCode = buildNumber
        versionName = "0.1.$buildNumber"
        // Built for a Pixel 7 Pro: 64-bit ARM only keeps the APK small
        ndk { abiFilters += listOf("arm64-v8a") }
    }

    // Hobby signing key, committed on purpose: every CI build is signed the same way,
    // so new releases update in place and the cat collection survives upgrades.
    signingConfigs {
        create("hobby") {
            storeFile = rootProject.file("keystore/michiando.jks")
            storePassword = "michiando"
            keyAlias = "michiando"
            keyPassword = "michiando"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("hobby")
        }
        debug {
            signingConfig = signingConfigs.getByName("hobby")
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
    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.animation:animation")

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.exifinterface:exifinterface:1.3.7")

    val camerax = "1.4.1"
    implementation("androidx.camera:camera-core:$camerax")
    implementation("androidx.camera:camera-camera2:$camerax")
    implementation("androidx.camera:camera-lifecycle:$camerax")
    implementation("androidx.camera:camera-view:$camerax")

    // On-device cat detection for the viewfinder (bundled model, works offline)
    implementation("com.google.mlkit:image-labeling:17.0.9")

    implementation("com.google.android.gms:play-services-location:21.3.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")

    implementation("org.osmdroid:osmdroid-android:6.1.20")
    // 3d garden. 1.75.x is the newest Filament that builds with compileSdk 35 (1.76+ needs 37).
    // The AARs are pure Java; keep their kotlin-stdlib out so it can't outrun our Kotlin compiler.
    val filament = "1.75.1"
    implementation("com.google.android.filament:filament-android:$filament") { exclude(group = "org.jetbrains.kotlin") }
    implementation("com.google.android.filament:gltfio-android:$filament") { exclude(group = "org.jetbrains.kotlin") }
}
