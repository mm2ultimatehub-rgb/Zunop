import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.parcelize)
}

android {
    namespace = "app.zunop.manager.downloaders"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "app.zunop.manager.downloaders"
        minSdk {
            version = release(26)
        }
        targetSdk {
            version = release(36)
        }
        versionName = "0.1.0"
        versionCode = 100
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // CI builds are test artifacts. A public plugin release needs its own stable key.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources {
            excludes += "/META-INF/DEPENDENCIES"
            excludes += "/META-INF/LICENSE*"
            excludes += "/META-INF/NOTICE*"
        }
    }
}

kotlin {
    jvmToolchain(17)
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
        freeCompilerArgs.addAll(
            "-Xexplicit-backing-fields",
            "-Xcontext-parameters",
        )
    }
}

dependencies {
    // Compile against Zunop's host API so package names, WebView activity routing,
    // and the downloader discovery contract match the installed Manager.
    compileOnly(project(":api"))

    implementation(libs.arsclib)
    implementation(libs.ktor.core)
    implementation(libs.ktor.logging)
    implementation(libs.ktor.okhttp)
}
