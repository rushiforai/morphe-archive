plugins {
    kotlin("jvm")
    application
}

kotlin {
    jvmToolchain(21)
    sourceSets.test {
        kotlin.srcDir(project(":patches").file("src/desktopTestSupport/kotlin"))
    }
}

application {
    applicationName = "rea-patch"
    mainClass.set("dev.rea.morphe.patches.desktop.cli.MainKt")
}

dependencies {
    runtimeOnly(project(path = ":patches", configuration = "desktopHostDistribution"))
    runtimeOnly(libs.apksig)
    runtimeOnly(libs.jna)
    runtimeOnly(libs.arsc.lib)
    implementation(kotlin("stdlib"))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.test {
    useJUnitPlatform()
    val installed = tasks.installDist.map { it.destinationDir }
    val fixtures = project(":patches").layout.buildDirectory.dir("desktop-fixtures")
    dependsOn(tasks.installDist, ":patches:generateDesktopSmokeApks", ":patches:desktopTest",
        ":patches:checkDesktopHostBundle")
    inputs.dir(installed)
    inputs.dir(fixtures)
    doFirst {
        systemProperty("smoke.installDir", installed.get().absolutePath)
        systemProperty("smoke.fixtures", fixtures.get().asFile.absolutePath)
    }
}
