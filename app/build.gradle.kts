plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.osmanjan.idphoto"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.osmanjan.idphoto"
        minSdk = 33
        targetSdk = 35
        versionCode = 100
        versionName = "1.0.0"
        ndk {
            abiFilters += listOf("arm64-v8a")
        }
    }
    buildFeatures { compose = true }
    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    signingConfigs {
        create("release") {
            storeFile = rootProject.file("keystore/idphoto.keystore")
            storePassword = "Idphoto@2026"
            keyAlias = "idphoto"
            keyPassword = "Idphoto@2026"
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs["release"]
        }
    }
}

dependencies {
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.ui:ui:1.11.1")
    implementation("androidx.compose.foundation:foundation:1.11.1")
    implementation("androidx.compose.animation:animation:1.11.1")
    implementation("io.github.suqi8.coui.kmp:coui-ui-android:2.0.0")
    implementation("io.github.suqi8.coui.kmp:coui-preference-android:2.0.0")
    implementation("io.github.suqi8.coui.kmp:coui-icons-android:2.0.0")
    implementation("io.github.itoseo:coui:0.0.1-alpha12")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}
