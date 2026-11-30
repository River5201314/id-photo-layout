import java.io.FileInputStream
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// 签名信息从本地 local.properties 读取（该文件不入库）。
// 自备 keystore 时在 local.properties 填写以下键：
//   store.file=keystore/xxx.keystore
//   store.password=******
//   key.alias=xxxx
//   key.password=******
// 未配置时 release 包不挂载签名配置（可自行用 debug 签名调试）。
val signProps = Properties().apply {
    val localProps = rootProject.file("local.properties")
    if (localProps.exists()) runCatching { FileInputStream(localProps).use { load(it) } }
}
val hasSigning = !signProps.getProperty("store.file").isNullOrBlank()

android {
    namespace = "com.osmanjan.idphoto"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.osmanjan.idphoto"
        minSdk = 33
        targetSdk = 35
        versionCode = 55
        versionName = "1.10.45"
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
        if (hasSigning) create("release") {
            storeFile = rootProject.file(signProps.getProperty("store.file"))
            storePassword = signProps.getProperty("store.password")
            keyAlias = signProps.getProperty("key.alias")
            keyPassword = signProps.getProperty("key.password")
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasSigning) signingConfig = signingConfigs["release"]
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
