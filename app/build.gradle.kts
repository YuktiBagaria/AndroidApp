plugins {
    id("com.android.application")
    // This plugin connects to your google-services.json
    id("com.google.gms.google-services")

}

android {
    namespace = "com.example.babyapp"
    compileSdk = 34 // Using 34 as a stable standard

    defaultConfig {
        applicationId = "com.example.babyapp"
        minSdk = 24
        targetSdk = 34 // Match compileSdk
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
        // Sticking to 1.8 is safer for this project
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    buildFeatures {
        // This is not strictly needed for our code, but it's good practice
        viewBinding = false
    }
}
dependencies {
    // Default Android Libraries
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // Firebase (using the Bill of Materials)
    implementation(platform("com.google.firebase:firebase-bom:33.1.1"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-database")

    // RecyclerView
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // CardView and Glide have been REMOVED

    // Default Test Libraries
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}