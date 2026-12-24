plugins { id("com.android.application") }

android {
    namespace = "ge.taxinav.app"
    compileSdk { version = release(36) { minorApiLevel = 1 } }
    defaultConfig {
        applicationId = "ge.taxinav.app"
        minSdk = 29
        targetSdk = 36
        versionCode = 2
        versionName = "0.2"
    }
}

dependencies { testImplementation("junit:junit:4.13.2") }
