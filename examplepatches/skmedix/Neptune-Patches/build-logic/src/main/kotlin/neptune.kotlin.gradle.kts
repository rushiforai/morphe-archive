import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Kotlin for code that runs on Android (the patches run on the phone inside Morphe Manager, the extensions inside
// Discord). The Kotlin stdlib comes from Morphe's jar at compile time and from the host at run time
// (kotlin.stdlib.default.dependency=false), and lambdas are classes, not invokedynamic.
plugins {
    kotlin("jvm")
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
        // kotlinc's default, which names META-INF/main.kotlin_module and internal members' JVM names.
        moduleName = "main"
        freeCompilerArgs.add("-Xlambdas=class")
    }
}
