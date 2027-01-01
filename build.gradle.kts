import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.kotlin.compose.compiler)
}

kotlin {
    android {
        namespace = "com.alfaazplus.peacedesign"

        compileSdk {
            version = release(37) {
                minorApiLevel = 2
            }
        }

        minSdk = 24

        androidResources {
            enable = true
        }

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    if (System.getProperty("os.name").startsWith("Mac")) {
        iosArm64()
        iosSimulatorArm64()
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.compose.multiplatform.runtime)
            api(libs.compose.multiplatform.foundation)
            api(libs.compose.multiplatform.material3)
            api(libs.compose.multiplatform.ui)
            api(libs.compose.components.resources)
            implementation(libs.navigationevent.compose)
        }

        androidMain.dependencies {
            implementation(libs.androidx.activityCompose)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.alfaazplus.peacedesign.resources"
}
