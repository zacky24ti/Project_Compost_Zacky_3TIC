plugins {
    alias(libs.plugins.android.application)
    // Tambahkan ke blok plugins yang sudah ada.
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.example.zacky_3tic"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.zacky_3tic"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures{
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation("androidx.gridlayout:gridlayout:1.0.0")     // Tahap 4: GridLayout
    implementation("androidx.viewpager2:viewpager2:1.1.0")     // Tahap 5: ViewPager2
    implementation("com.tbuonomo:dotsindicator:5.1.0")          // Tahap 6: DotsIndicator
    implementation("androidx.recyclerview:recyclerview:1.3.2") // Tahap 7: RecyclerView

    // Room Database (via KSP)
    val roomVersion = "2.8.5"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")

    // Retrofit & Gson Converter
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
}
