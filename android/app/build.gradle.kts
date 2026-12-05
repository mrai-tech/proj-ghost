plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "app.mrai.ghost"
    compileSdk = 35

    defaultConfig {
        applicationId = "app.mrai.ghost"
        minSdk = 24
        targetSdk = 35
        versionCode = 3
        versionName = "1.0.2"
    }

    // v1.0.0 shipped with v1 signing OFF (AGP default for the debug key),
    // and Mrai's A06 rejected it as "package appears to be invalid".
    // v1.0.1 does NOT sign in Gradle: AGP 8.5.2's SigningConfig has
    // isV1/isV2 toggles but no v3 toggle, so the workflow signs the APK
    // explicitly with apksigner (v1 + v2 + v3 all on) after zipalign.
    // See .github/workflows/build-apk.yml, step "Sign APK (v1+v2+v3)".
    buildTypes {
        debug {
            signingConfig = null
            isZipAlignEnabled = true
        }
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
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
}
