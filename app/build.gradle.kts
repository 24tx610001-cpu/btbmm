plugins {
    id("com.android.application")

    id("com.google.gms.google-services")
}

android {

    namespace = "com.example.btbmm"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.btbmm"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8 // Change this to 1_8
        targetCompatibility = JavaVersion.VERSION_1_8 // Change this to 1_8
    }

    buildFeatures {
        viewBinding = true // Dùng dấu `=` bạn nhé
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // Thêm các dòng này
    implementation(platform("com.google.firebase:firebase-bom:34.3.0"))
    implementation("com.google.firebase:firebase-analytics")


// Add the dependencies for the Firebase products you want to use
    implementation("com.google.firebase:firebase-auth")
    implementation ("com.google.firebase:firebase-firestore")
    implementation ("com.github.bumptech.glide:glide:4.16.0")
    implementation ("com.google.firebase:firebase-firestore")
    implementation("com.google.android.material:material:1.11.0")
    implementation ("com.google.firebase:firebase-bom:32.8.1")
    implementation ("com.google.firebase:firebase-storage")
    implementation("com.google.android.material:material:1.11.0")

}