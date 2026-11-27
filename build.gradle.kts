plugins {
    plugins {
    id("com.android.application") version "8.7.3"
    id("org.jetbrains.kotlin.android") version "2.0.21"
}

android {
    namespace = "com.riwaq.social"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.riwaq.social"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }
}
