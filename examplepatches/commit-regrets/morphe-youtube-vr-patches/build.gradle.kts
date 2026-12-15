// Formatting and static analysis for both source trees. Spotless is ratcheted to origin/main so
// adopting it never mass-reformats the tree: only files a branch actually touches are enforced.
// detekt runs with defaults plus a baseline of pre-existing findings, so new code is checked and
// old code is not churned. Both fail buildAndroid, the task the CI gate runs.
plugins {
    id("com.diffplug.spotless") version "8.12.0"
}

repositories {
    mavenCentral()
}

// detekt 1.23.8 is the latest stable release, but its Gradle plugin still calls the deprecated
// ReportingExtension.file and Configuration.setVisible APIs. Run the stable CLI directly so the
// build stays free of Gradle deprecation warnings without moving to an alpha plugin.
val detektCli = configurations.create("detekt")
dependencies {
    detektCli("io.gitlab.arturbosch.detekt:detekt-cli:1.23.8")
}

spotless {
    ratchetFrom("origin/main")
    kotlin {
        target("patches/src/main/kotlin/**/*.kt", "patches/src/test/kotlin/**/*.kt")
        ktlint()
    }
    java {
        target(fileTree("extensions/src") { include("**/*.java") })
        // AOSP style is the 4-space variant, the style the extension already uses.
        googleJavaFormat("2.0.0").aosp()
    }
    format("misc") {
        target(".editorconfig")
        trimTrailingWhitespace()
        endWithNewline()
    }
}

project(":patches") {
    tasks.named("buildAndroid") {
        dependsOn(rootProject.tasks.named("spotlessCheck"), rootProject.tasks.named("detekt"))
        // The CI gate and the local loop both run buildAndroid, so the JUnit suite rides on it
        // rather than needing its own invocation to be remembered.
        dependsOn(":patches:test")
    }
}

val detektInput = layout.projectDirectory.dir("patches/src/main/kotlin")
val detektBaselineFile = layout.projectDirectory.file("config/detekt/baseline.xml")

tasks.register<JavaExec>("detekt") {
    group = "verification"
    description = "Runs detekt over the patch sources with the committed baseline."
    classpath = detektCli
    mainClass.set("io.gitlab.arturbosch.detekt.cli.Main")
    args(
        "--input",
        detektInput.asFile.absolutePath,
        "--baseline",
        detektBaselineFile.asFile.absolutePath,
        "--build-upon-default-config",
    )
}

tasks.register<JavaExec>("detektBaseline") {
    group = "verification"
    description = "Regenerates the detekt baseline from the patch sources."
    classpath = detektCli
    mainClass.set("io.gitlab.arturbosch.detekt.cli.Main")
    args(
        "--input",
        detektInput.asFile.absolutePath,
        "--baseline",
        detektBaselineFile.asFile.absolutePath,
        "--build-upon-default-config",
        "--create-baseline",
    )
}
