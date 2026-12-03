plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "com.kutija.thinkdifferent"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.kutija.thinkdifferent"
        minSdk = 26
        targetSdk = 36
        versionCode = 31
        versionName = "0.12.0"
    }
    // The test channel must retain a single signing identity between CI runners.
    val stableDebugKey = System.getenv("DOORS_DEBUG_KEYSTORE")
    if (!stableDebugKey.isNullOrBlank()) {
        signingConfigs.getByName("debug") {
            storeFile = file(stableDebugKey)
            storePassword = System.getenv("DOORS_DEBUG_KEYSTORE_PASSWORD") ?: "android"
            keyAlias = "androiddebugkey"
            keyPassword = System.getenv("DOORS_DEBUG_KEYSTORE_PASSWORD") ?: "android"
        }
    }
    buildFeatures { compose = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.05.01"))
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    debugImplementation("com.google.android.gms:play-services-ads:25.5.0")
    debugImplementation("com.google.android.ump:user-messaging-platform:4.0.0")
    testImplementation("junit:junit:4.13.2")
}
