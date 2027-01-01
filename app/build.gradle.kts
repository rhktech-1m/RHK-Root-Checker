plugins {
    id("com.android.application")
}

android {
    namespace = "com.rootckr"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.rootckr.rhktech"
        minSdk = 28
        targetSdk = 35
        versionCode = 2
        versionName = "1.2.1"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
}
