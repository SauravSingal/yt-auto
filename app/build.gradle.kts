plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "dev.begati.youtubeauto"
    compileSdk = 35
    defaultConfig {
        applicationId = "dev.begati.youtubeauto"
        minSdk = 29
        targetSdk = 35
        versionCode = 16
        versionName = "1.10"
    }
    buildTypes {
        release {
            // ponytail: signed with the debug key so it installs over the debug build (same signature, keeps
            // login and settings); a dedicated keystore is needed before publishing anywhere.
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        // NewPipeExtractor uses java.nio and java.time APIs that only exist from API 33/26 (minSdk is 29).
        isCoreLibraryDesugaringEnabled = true
    }
    kotlinOptions { jvmTarget = "17" }
    // Lists the values-* languages for Android 13+'s per-app language setting (Settings > Apps > YT Auto > Language);
    // the default language is in res/resources.properties.
    androidResources { generateLocaleConfig = true }
}

// APK named yt-auto-<version>-<buildType>.apk
base.archivesName = "yt-auto-" + android.defaultConfig.versionName

// One line per passed test: the spec checks are proven by these lines.
tasks.withType<Test>().configureEach {
    testLogging { events("passed", "failed", "skipped") }
}

dependencies {
    implementation("androidx.car.app:app:1.4.0")
    // Document-start script (ad data stripped before the page reads it).
    implementation("androidx.webkit:webkit:1.12.1")
    // Finds the video and audio links of a download (GPL-3.0, so the app is GPL-3.0 too).
    implementation("com.github.teamnewpipe:NewPipeExtractor:v0.26.5")
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs_nio:2.1.5")
    testImplementation("junit:junit:4.13.2")
    // android.jar's org.json is a throwing stub on the JVM; the real one runs the feed parser in tests.
    testImplementation("org.json:json:20240303")
}
