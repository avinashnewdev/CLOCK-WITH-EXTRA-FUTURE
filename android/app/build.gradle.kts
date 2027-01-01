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
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

android {
    namespace = "com.avinash.chronos"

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
        applicationId = "com.avinash.chronos"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            if (fitClockReleaseSigningAvailable) {
                signingConfig = signingConfigs.getByName("fitClockRelease")
            }
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        debug { applicationIdSuffix = ".debug" }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.12.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.18.0")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.activity:activity-ktx:1.13.0")
    implementation("androidx.fragment:fragment:1.9.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
    implementation("androidx.navigation:navigation-compose:2.10.2")
    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    implementation("androidx.datastore:datastore-preferences:1.3.0")
    implementation("androidx.glance:glance-appwidget:1.2.0")
    implementation("com.google.dagger:hilt-android:2.61")
    ksp("androidx.room:room-compiler:2.8.5")
    ksp("com.google.dagger:hilt-compiler:2.61")
    // Dagger 2.61's bundled metadata reader tops out at 2.4.0; align the KSP
    // processor classpath with the Kotlin 2.5.0 compiler metadata version.
    ksp("org.jetbrains.kotlin:kotlin-metadata-jvm:2.5.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("androidx.work:work-runtime-ktx:2.12.0")
    implementation("androidx.health.connect:connect-client:1.1.0")
    implementation("com.google.android.gms:play-services-wearable:20.0.1")
    implementation("com.google.android.gms:play-services-location:21.4.0")
    implementation("org.maplibre.compose:maplibre-compose-android:0.22.0")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.room:room-testing:2.8.5")
    androidTestImplementation("androidx.navigation:navigation-testing:2.10.2")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
