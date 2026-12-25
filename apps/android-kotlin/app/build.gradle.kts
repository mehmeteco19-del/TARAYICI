plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.kopru.browser"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.kopru.browser"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

// Ortak shared/scripts ve shared/schema klasorlerini tek kaynaktan assets'e kopyalar.
val syncSharedAssets by tasks.registering(Copy::class) {
    from("${rootDir}/../../shared/scripts") { into("shared/scripts") }
    from("${rootDir}/../../shared/schema/default-settings.json") { into("shared/schema") }
    into("${projectDir}/src/main/assets")
}

tasks.named("preBuild") {
    dependsOn(syncSharedAssets)
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
    // Firebase ve WebRTC bagimliliklari faz 3'te guncel BoM ile eklenecek.
}
