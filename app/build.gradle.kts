
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.gms.google.services) // or id("com.google.gms.google-services")
}

android {
    namespace = "com.example.fastfood"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.fastfood"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    lint {
        disable.add("NullSafeMutableLiveData")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.3" // Match with Compose BOM or your Compose version
    }
}

dependencies {
    // Core Android & Kotlin
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    // Jetpack Compose BOM (manages versions)
    implementation(platform("androidx.compose:compose-bom:2024.01.00"))

    // Compose UI dependencies (no explicit versions needed due to BOM)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.foundation:foundation")

    // Material Icons Extended (for icons like Visibility, etc)
    implementation("androidx.compose.material:material-icons-extended")

    // Room (with version managed by libs)
    implementation(libs.androidx.room.ktx)

    // Constraint Layout & Compose ConstraintLayout
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.constraintlayout:constraintlayout-compose:1.1.1")

    // Navigation Compose
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // Splash Screen
    implementation("androidx.core:core-splashscreen:1.0.0")

    // Accompanist Pager
    implementation("com.google.accompanist:accompanist-pager:0.22.0-rc")

    // Coil Image Loading
    implementation("io.coil-kt:coil-compose:2.2.2")

    // Firebase BoM
    implementation(platform("com.google.firebase:firebase-bom:33.14.0"))

    // Firebase Services
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-database-ktx")
    implementation("com.google.firebase:firebase-storage-ktx")

    // Google Sign-In + Credential Manager
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)
    implementation(libs.foundation.android)
    implementation(libs.androidx.navigation.testing.android)
    implementation(libs.play.services.location)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.01.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")

    // Debug tools
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    // DataStore Preferences
    implementation("androidx.datastore:datastore-preferences:1.0.0")

    //external for uploading img and getting url
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    implementation("com.google.accompanist:accompanist-permissions:0.28.0")

    implementation("com.google.android.gms:play-services-location:21.0.1")

    //For mini cart
    implementation("androidx.compose.animation:animation")


}
