import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
kotlin { compilerOptions { jvmTarget = JvmTarget.JVM_17 } }

application {
    mainClass = "tw.pamogug.engine.CliKt"
    applicationDefaultJvmArgs = listOf("-Xmx4g")
}

dependencies {
    api(project(":core"))
    implementation(libs.morphe.patcher)
    implementation(libs.arsclib)
    implementation(libs.bouncycastle)
    implementation(libs.coroutines.core)
    testImplementation(libs.kotlin.test.junit)
}
