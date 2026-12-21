import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// 正式发布签名：本机 tools/keystore.properties（不入库，字段 storeFile / storePassword / keyAlias / keyPassword）。
// 未提供时回退 debug 签名，任何人都能构建出可安装的 release 包；正式发布的 APK 使用项目发布密钥签名。
val releaseKeystore = Properties().apply {
    val f = rootProject.file("tools/keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    namespace = "com.workbuddy.mitvlearn"
    compileSdk = 33

    defaultConfig {
        applicationId = "com.workbuddy.mitvlearn"
        minSdk = 23
        targetSdk = 30
        versionCode = 4
        versionName = "1.3.0"
    }

    signingConfigs {
        if (releaseKeystore.isNotEmpty()) {
            create("release") {
                storeFile = rootProject.file(releaseKeystore.getProperty("storeFile"))
                storePassword = releaseKeystore.getProperty("storePassword")
                keyAlias = releaseKeystore.getProperty("keyAlias")
                keyPassword = releaseKeystore.getProperty("keyPassword")
            }
        }
    }

    lint {
        // 本应用面向 Android 6.0 电视侧载分发（不发布 Google Play），保持 targetSdk 30 以兼容旧电视，
        // 因此关闭“targetSdk 需 ≥31”的 Play 商店专项检查，其余 lint 检查在 release 构建时照常执行。
        disable += "ExpiredTargetSdkVersion"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.9.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("com.google.android.material:material:1.9.0")
}
