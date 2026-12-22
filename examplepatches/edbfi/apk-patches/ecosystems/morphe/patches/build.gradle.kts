// SPDX-License-Identifier: AGPL-3.0-or-later
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.ktlint)
}

group = "app.edbfi"

patches {
    about {
        name = "edbfi patches"
        description = "Patches by edbfi for use with Morphe"
        source = "https://github.com/edbfi/apk-patches"
        author = "edbfi"
        contact = "https://github.com/edbfi/apk-patches/issues"
        website = "https://github.com/edbfi/apk-patches"
        license = "AGPL-3.0-or-later"
    }
}

// --release 17 holds Java sources to Java 17's language and library, which is what Morphe Manager runs patches on.
// Kotlin targets the same, as the Kotlin plugin requires; the Morphe plugin's default for both is 11.
tasks.withType<JavaCompile>().configureEach {
    options.release = 17
}

kotlin {
    compilerOptions { jvmTarget = JvmTarget.JVM_17 }
}

ktlint {
    version = libs.versions.ktlint
}

// Patch-time Java from behaviour/patch/, which Reseam's patch modules compile too, with its JUnit 4 tests.
for (leaf in listOf("reddit/oauth", "imgur/options")) {
    val behaviour = rootDir.resolve("../../behaviour/patch/$leaf")
    sourceSets {
        main { java.srcDir(behaviour.resolve("src/main/java")) }
        test { java.srcDir(behaviour.resolve("src/test/java")) }
    }
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation(libs.junit)
    // CatalogExportTest needs reflection for the Kotlin type names of patch options.
    testRuntimeOnly(kotlin("reflect"))
    testRuntimeOnly(libs.junit.vintage)
}

tasks.test {
    useJUnitPlatform()
    // Load the bundle the way Morphe Manager and the CLI do: from the built file.
    val bundle = tasks.jar.flatMap { it.archiveFile }
    inputs.file(bundle)
    jvmArgumentProviders.add(CommandLineArgumentProvider { listOf("-Dpatches.bundle=${bundle.get().asFile}") })
    // CatalogExportTest writes the bundle's patches for catalogParity. A declared output, so a cached test run
    // restores it too.
    val export = layout.buildDirectory.file("catalog/morphe.json")
    outputs.file(export)
    jvmArgumentProviders.add(CommandLineArgumentProvider { listOf("-Dcatalog.export=${export.get().asFile}") })
}

// Checks the bundle against catalog/ and the README's Morphe column, with the script the Reseam check uses. Part of
// check, so CI and the release run it.
val catalogParity by tasks.registering(Exec::class) {
    val repository = rootProject.layout.projectDirectory.dir("../..")
    val export = layout.buildDirectory.file("catalog/morphe.json")
    dependsOn(tasks.test)
    workingDir(repository)
    // A task without outputs runs on every check. -B keeps bytecode out of scripts/catalog/.
    commandLine("python3", "-B", "scripts/catalog/parity.py", "morphe", export.get().asFile.absolutePath)
}

tasks.check {
    dependsOn(catalogParity)
}
