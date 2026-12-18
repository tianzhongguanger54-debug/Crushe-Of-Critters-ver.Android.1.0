plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.crittersw"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.crittersw"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
    }

    // 配布用の固定署名(これがないと、更新のたびに「上書きインストール」できなくなります)
    signingConfigs {
        create("shared") {
            storeFile = file("../keystore/crittersw.jks")
            storePassword = "crittersw123"
            keyAlias = "crittersw"
            keyPassword = "crittersw123"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("shared")
        }
        debug {
            signingConfig = signingConfigs.getByName("shared")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    implementation("androidx.work:work-runtime-ktx:2.9.1")
}
