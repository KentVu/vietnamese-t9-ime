import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    jvm()
    /*js(IR) {
        browser()
    }*/

    sourceSets {
        named("commonMain") {
            dependencies {
                api(compose.runtime)
                api(compose.foundation)
                api(compose.material3)
                api(project(":common"))
                implementation(project(":lib:logging"))
                // Needed only for preview.
                //implementation(compose.preview)
            }
        }
        named("commonTest") {
            dependencies {
                //implementation(libs.kotlin.test.junit)
                implementation(kotlin("test")) // This brings all the platform dependencies automatically
                implementation(libs.kotlinx.coroutines.test)
                @OptIn(org.jetbrains.compose.ExperimentalComposeLibrary::class)
                implementation(compose.uiTest)
                //implementation(libs.mockative)
            }
        }
        named("jvmTest") {
            dependencies {
                implementation(project(":common"))
                implementation(compose.desktop.currentOs)
            }
        }
        named("androidMain") {
            dependencies {
                api(libs.androidx.activity.activityCompose)
                api(libs.androidx.core.ktx)
                implementation(libs.androidx.compose.ui.tooling.preview)
            }
        }
        val jvmMain by getting {
            dependencies {
                implementation(libs.kotlinx.datetime)
            }
        }
        val androidInstrumentedTest by getting {
            kotlin.srcDir("src/commonTest/kotlin")
            dependencies {
                implementation(libs.kotlin.test.junit)
                implementation(libs.kotlinx.coroutines.test)
                @OptIn(org.jetbrains.compose.ExperimentalComposeLibrary::class)
                implementation(compose.uiTest)
                implementation(libs.androidx.compose.ui.uiTestJunit4)
            }
        }
        //named("desktopMain") {
        //    dependencies {
        //        implementation(compose.preview)
        //    }
        //}
    }
}

android {
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    namespace = "com.github.kentvu.t9vietnamese.ui"

    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.ui.test.android)
    debugImplementation(libs.androidx.compose.ui.uiTestManifest)
    //debugImplementation(libs.androidx.compose.ui.tooling)
    //https://stackoverflow.com/a/68224436/1562087
    //debugImplementation(compose.uiTooling)
}
