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
        versionCode = 8
        versionName = "1.0.7"

        // v1.0.3: Mrai's Malvryx key is the built-in default, injected at
        // build time from the MALVRYX_API_KEY GitHub Actions secret (repo
        // secret, never in the public repo source). No secret set (e.g. a
        // fork build) -> empty string, and the app behaves as before: the
        // user pastes their own key in Settings. The key is in the built
        // APK (unavoidable for an embedded default) — free tier, 50/day
        // shared quota, rotatable from the Malvryx dashboard.
        val malvryxKey = System.getenv("MALVRYX_API_KEY") ?: ""
        buildConfigField("String", "MALVRYX_API_KEY", "\"${malvryxKey.replace("\\", "\\\\").replace("\"", "\\\"")}\"")
        // v1.0.4: same pattern for Baron's key (repo secret BARON_API_KEY).
        // v1.0.6: the secret now holds the EXACT key Mrai pasted in chat
        // (6 Dec 02:06 WAT) — live-tested 200 on GET /api/v2/me (plan
        // unlimited) and on POST /api/v2/check. The earlier screenshot
        // transcription 401d; never transcribe the key from a screenshot.
        val baronKey = System.getenv("BARON_API_KEY") ?: ""
        buildConfigField("String", "BARON_API_KEY", "\"${baronKey.replace("\\", "\\\\").replace("\"", "\\\"")}\"")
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
        buildConfig = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
}
