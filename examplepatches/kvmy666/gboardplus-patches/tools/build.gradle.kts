plugins {
    kotlin("jvm")
    application
}

repositories {
    mavenLocal()
    mavenCentral()
    google()
    maven {
        url = uri("https://jitpack.io")
        content {
            includeGroup("com.github.MorpheApp.smali")
            includeGroup("com.github.MorpheApp")
        }
    }
}

dependencies {
    implementation("app.morphe:morphe-patcher:2.8.2")
    // Patcher.invoke returns a Flow; the harness collects it with runBlocking.
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
}

application {
    mainClass.set("io.github.kvmy666.gboardplus.tools.P0HarnessKt")
    applicationDefaultJvmArgs = listOf("-Xmx2g")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        // morphe-patcher 2.8.2 is published with newer Kotlin metadata than the root Kotlin plugin.
        freeCompilerArgs.add("-Xskip-metadata-version-check")
    }
}
