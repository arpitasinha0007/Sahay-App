plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)


}

android {
    namespace = "com.example.myapp"
    compileSdk =36
    androidResources {
        // Old way (Deprecated): noCompress("tflite")
        // New way (Correct):
        noCompress += "tflite"
    }
    defaultConfig {

        applicationId = "com.example.myapp"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {

        debug{
            isMinifyEnabled=false
            isDebuggable=true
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }


    buildFeatures {
        compose = true
    }
}

configurations.all {
    resolutionStrategy {

    }
}

dependencies {



// Ktor
//
//    implementation("io.ktor:ktor-client-android:2.3.7")
//
//    implementation("io.ktor:ktor-client-content-negotiation:2.3.7")
//
//    implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.7")




// =========================

// Jetpack Compose

// =========================

    implementation(platform("androidx.compose:compose-bom:2024.10.00"))

    implementation("androidx.compose.ui:ui")

    implementation("androidx.compose.material3:material3")

    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation(libs.androidx.camera.camera2.pipe)
    implementation(libs.androidx.compose.remote.creation.compose)
    implementation(libs.androidx.room.external.antlr)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
//    implementation(libs.play.services.tflite.java)
//    implementation(libs.litert)

    debugImplementation("androidx.compose.ui:ui-tooling")



// Navigation (Compose)

    implementation("androidx.navigation:navigation-compose:2.8.4")



// =========================

// DataStore (for login/profile persistence)

// =========================

//    implementation("androidx.datastore:datastore-preferences:1.1.1")



// =========================

// Ktor Client (HTTP calls)

// =========================

    implementation("io.ktor:ktor-client-core:2.3.8")

    implementation("io.ktor:ktor-client-cio:2.3.8")

    implementation("io.ktor:ktor-client-content-negotiation:2.3.8")

    implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.8")



// =========================

// Kotlinx Serialization

// =========================

    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")



// =========================

// Coroutines

// =========================

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")



// =========================

// Lifecycle (collectAsState)

// =========================

    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")

    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")

    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")

    implementation("com.squareup.retrofit2:retrofit:2.11.0")

    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    implementation("androidx.datastore:datastore-preferences:1.1.1")

    implementation(libs.androidx.compose.material.icons.core)

    implementation(libs.androidx.material.icons.extended)

    implementation(libs.androidx.compose.material.icons.extended)

    implementation(libs.androidx.core.ktx)

    implementation(libs.androidx.lifecycle.runtime.ktx)

    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))

    implementation(libs.androidx.compose.ui)

    implementation(libs.androidx.compose.ui.graphics)

    implementation(libs.androidx.compose.ui.tooling.preview)

    implementation(libs.androidx.compose.material3)

    implementation(libs.androidx.compose.material3.adaptive.navigation.suite)

    implementation(libs.androidx.navigation.compose)

    implementation(libs.androidx.compose.runtime)

    implementation(libs.androidx.compose.animation.core)

    implementation(libs.androidx.compose.foundation)

    implementation(libs.androidx.camera.core)

    implementation(libs.play.services.mlkit.face.detection)

    implementation(libs.androidx.ui)

    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.junit)

    androidTestImplementation(libs.androidx.espresso.core)

    androidTestImplementation(platform(libs.androidx.compose.bom))

    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    debugImplementation(libs.androidx.compose.ui.tooling)

    debugImplementation(libs.androidx.compose.ui.test.manifest)
        // Must be 1.8.0 or higher
        implementation("androidx.activity:activity-compose:1.9.3")

    // CameraX
    implementation("androidx.camera:camera-camera2:1.3.1")
    implementation("androidx.camera:camera-lifecycle:1.3.1")
    implementation("androidx.camera:camera-view:1.3.1")



//    // MediaPipe
//    implementation("com.google.mediapipe:facemesh:0.10.9")
//    implementation("com.google.mediapipe:solution-core:0.10.9")

    // TensorFlow Lite (ONLY this)dependencies {
    //    // This single dependency replaces the conflicting ones




// --- LITE RT (The Modern Replacement for TFLite) ---
    // Use these for: import com.google.ai.edge.litert.Interpreter
    implementation("org.tensorflow:tensorflow-lite:2.16.1")     // <--- Exists
    implementation("org.tensorflow:tensorflow-lite-select-tf-ops:2.16.1")

    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // --- MEDIAPIPE & ML KIT ---
    implementation("com.google.mediapipe:tasks-vision:0.10.14")
    implementation("com.google.android.gms:play-services-mlkit-face-detection:17.1.0")



//    // Compose
//    implementation(platform("androidx.compose:compose-bom:2024.02.00"))
//    implementation("androidx.compose.material3:material3")
//


//    implementation ("org.tensorflow:tensorflow-lite:2.13.0") {
//        exclude(group= "org.tensorflow", module= "tensorflow-lite-api")
//    }
//    implementation ("org.tensorflow:tensorflow-lite-support:0.4.4") {
//        exclude(group="org.tensorflow", module= "tensorflow-lite-support-api")
//    }
//
//    // Include the API libraries explicitly if needed by other parts of your code
//    implementation ("org.tensorflow:tensorflow-lite-api:2.13.0")
//    implementation ("org.tensorflow:tensorflow-lite-support-api:0.4.2")


// Hilt
    implementation("com.google.dagger:hilt-android:2.48")
// Source - https://stackoverflow.com/a/77426762
// Posted by Alan Escamilla
// Retrieved 2026-02-14, License - CC BY-SA 4.0
    implementation("androidx.hilt:hilt-navigation-compose:1.1.0")
}
