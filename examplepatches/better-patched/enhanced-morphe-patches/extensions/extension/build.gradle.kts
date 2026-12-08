plugins {
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.10"
}

android {
    compileSdk = 36

    buildFeatures {
        compose = true
        aidl = true
    }

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        freeCompilerArgs.addAll(
            "-Xno-param-assertions",
            "-Xno-call-assertions",
            "-Xno-receiver-assertions",
        )
    }
}

composeCompiler {
    includeSourceInformation.set(false)
    includeTraceMarkers.set(false)
}

dependencies {
    compileOnly(project(":stub"))

    // Shizuku + Sui & Dhizuku (bundled into extension.mpe)
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
    implementation("io.github.iamr0s:Dhizuku-API:2.8.0")

    // Compose / Material 3 / AndroidX compileOnly against classes already in F-Droid 2.0+ APK
    compileOnly("androidx.activity:activity-compose:1.13.0")
    compileOnly("androidx.appcompat:appcompat:1.7.1")
    compileOnly("androidx.compose.runtime:runtime:1.12.0-beta01")
    compileOnly("androidx.compose.ui:ui:1.12.0-beta01")
    compileOnly("androidx.compose.foundation:foundation:1.12.0-beta01")
    compileOnly("androidx.compose.material3:material3:1.5.0-alpha25")
    compileOnly("androidx.compose.material:material-icons-core:1.7.8")
    compileOnly("androidx.compose.material:material-icons-extended:1.7.8")
    compileOnly("me.zhanghai.compose.preference:preference:2.2.0")
    compileOnly("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
}

configurations.matching { it.name.contains("RuntimeClasspath") }.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib-jdk7")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib-jdk8")
}
