plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.jaydevtrivedi.navigation3example"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.jaydevtrivedi.navigation3example"
        minSdk = 34
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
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

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)

    // Material 3 Expressive (1.5.0+): provides `ShortNavigationBar` & `WideNavigationRail`
    // Ref: https://developer.android.com/develop/ui/compose/layouts/adaptive/build-adaptive-navigation
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.adaptive.navigation.suite)

    // Material 3 Adaptive + Navigation 3 Scene bridge (`ListDetailSceneStrategy`, `SupportingPaneSceneStrategy`)
    // Ref: https://developer.android.com/guide/navigation/navigation-3/recipes/material-listdetail
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.compose.material3.adaptive.layout)
    implementation(libs.androidx.compose.material3.adaptive.navigation)
    implementation(libs.androidx.compose.material3.adaptive.navigation3)

    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    // Provides `dropUnlessResumed` to prevent duplicate navigation pushes on rapid clicks
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Jetpack Navigation 3 core runtime (`NavKey`, `rememberNavBackStack`), UI (`NavDisplay`,
    // `DialogSceneStrategy`), and per-NavEntry `ViewModelStoreOwner` scoping decorator
    // Ref: https://developer.android.com/guide/navigation/navigation-3
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)

    // Jetpack WindowManager (`FoldingFeature` postures & `WindowSizeClass` V2 5-tier breakpoints)
    // Ref: https://developer.android.com/develop/ui/compose/layouts/adaptive/use-window-size-classes
    implementation(libs.androidx.window)
    implementation(libs.androidx.window.core)

    // Required by Navigation 3's `rememberNavBackStack` & `NavKeySerializer` for process-death state survival
    // Ref: https://developer.android.com/guide/navigation/navigation-3/save-state
    implementation(libs.kotlinx.serialization.core)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}