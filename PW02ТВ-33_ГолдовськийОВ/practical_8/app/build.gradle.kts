// Build-файл модуля застосунку
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose) // компілятор Jetpack Compose
    alias(libs.plugins.roborazzi)      // знімки екранів у JVM-тестах
    alias(libs.plugins.ksp)            // обробник анотацій Room
}

android {
    namespace = "ua.kpi.hydro_practical_8"
    compileSdk = 36

    defaultConfig {
        applicationId = "ua.kpi.hydro_practical_8"
        minSdk = 24        // мінімальна версія Android 7.0
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true // вмикаємо Jetpack Compose
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true // ресурси потрібні Robolectric
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom)) // BOM узгоджує версії Compose
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.lifecycle.viewmodel.compose) // viewModel() у Compose
    implementation(libs.androidx.lifecycle.runtime.compose)   // collectAsStateWithLifecycle()
    implementation(libs.androidx.lifecycle.livedata.ktx)      // LiveData
    implementation(libs.androidx.runtime.livedata)            // observeAsState() для LiveData
    implementation(libs.androidx.room.runtime) // Room: локальна база даних SQLite
    implementation(libs.androidx.room.ktx)     // Room: корутини та Flow
    ksp(libs.androidx.room.compiler)           // генерація коду DAO та бази

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.ui.test.junit4)

    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
