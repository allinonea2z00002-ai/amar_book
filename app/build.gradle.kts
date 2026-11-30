plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.amarboi.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.amarboi.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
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
        compose = true
    }

    sourceSets {
        getByName("main") {
            java.srcDirs("src/main/kotlin")
        }
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.7.1"
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.5")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.5")
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    debugImplementation("androidx.compose.ui:ui-tooling")
}

// Fonts live at the repo root (binary files cannot be pushed via the API,
// so they were uploaded there on GitHub web). Copy them into res/font
// before resources are merged, so R.font.hind_siliguri_* resolves.
tasks.named("preBuild") {
    doLast {
        val fontDir = file("src/main/res/font")
        fontDir.mkdirs()
        listOf("regular", "medium", "semibold", "bold").forEach { weight ->
            val src = rootProject.file("hind_siliguri_$weight.ttf")
            if (src.exists()) {
                src.copyTo(java.io.File(fontDir, "hind_siliguri_$weight.ttf"), overwrite = true)
            }
        }
    }
}
