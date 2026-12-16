plugins {
    id("com.android.application")
}

// The emulator reaches the computer at 10.0.2.2. For a phone on a cable:
// adb reverse tcp:3000 tcp:3000 && ./gradlew installDebug -PeventusApiUrl=http://localhost:3000/
val apiUrl = providers.gradleProperty("eventusApiUrl").getOrElse("http://10.0.2.2:3000/")

android {
    namespace = "com.example.eventus"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.eventus"
        minSdk = 24
        targetSdk = 34
        versionCode = 2
        versionName = "2.0.0"

        buildConfigField("String", "API_BASE_URL", "\"$apiUrl\"")
        buildConfigField("String", "DEMO_PASSWORD", "\"\"")
    }

    buildTypes {
        debug {
            // The password of the accounts that the seed script of the API creates.
            buildConfigField("String", "DEMO_PASSWORD", "\"eventus-demo\"")
        }
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.activity:activity:1.8.2")
    implementation("androidx.lifecycle:lifecycle-livedata:2.7.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.7.0")
    implementation("androidx.navigation:navigation-fragment:2.7.7")
    implementation("com.google.android.material:material:1.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("com.github.bumptech.glide:glide:4.16.0")

    testImplementation("junit:junit:4.13.2")
}
