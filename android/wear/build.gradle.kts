val fitClockReleaseStoreFile = providers.environmentVariable("FITCLOCK_RELEASE_STORE_FILE").orNull
val fitClockReleaseStorePassword = providers.environmentVariable("FITCLOCK_RELEASE_STORE_PASSWORD").orNull
val fitClockReleaseKeyAlias = providers.environmentVariable("FITCLOCK_RELEASE_KEY_ALIAS").orNull
val fitClockReleaseKeyPassword = providers.environmentVariable("FITCLOCK_RELEASE_KEY_PASSWORD").orNull
val fitClockReleaseSigningAvailable = listOf(
    fitClockReleaseStoreFile,
    fitClockReleaseStorePassword,
    fitClockReleaseKeyAlias,
    fitClockReleaseKeyPassword
).all { !it.isNullOrBlank() }

plugins {
    id("com.android.application")
}

android {
    namespace = "com.avinash.chronos.wear"

    signingConfigs {
        create("fitClockRelease") {
            if (fitClockReleaseSigningAvailable) {
                storeFile = file(fitClockReleaseStoreFile!!)
                storePassword = fitClockReleaseStorePassword!!
                keyAlias = fitClockReleaseKeyAlias!!
                keyPassword = fitClockReleaseKeyPassword!!
            }
        }
    }
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        // The Wearable Data Layer requires the same package name and signing identity on both devices.
        applicationId = "com.avinash.chronos"
        minSdk = 30
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        debug { applicationIdSuffix = ".debug" }
        release {
            isMinifyEnabled = false
            if (fitClockReleaseSigningAvailable) {
                signingConfig = signingConfigs.getByName("fitClockRelease")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.18.0")
    implementation("com.google.android.gms:play-services-wearable:20.0.1")
    testImplementation("junit:junit:4.13.2")
}
