import org.jetbrains.kotlin.gradle.dsl.JvmTarget

group = "arpit.morphe"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

patches {
    about {
        name = "MacroFactor Morphe Patches"
        description = "Morphe patches for MacroFactor (com.sbs.diet)"
        source = "https://github.com/Parideboy/macrofactor-patches"
        author = "Parideboy"
        contact = "na"
        website = "na"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)

    // Provided at runtime by morphe-patcher; used for the binary AndroidManifest.xml edit.
    compileOnly(libs.arsc.lib)

    // Common patch utilities (extension hook, installer spoof, signature spoof, ...).
    implementation(libs.morphe.patches.library)
}

tasks {
    val patchesFile = jar.flatMap { it.archiveFile }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
        argumentProviders.add(CommandLineArgumentProvider {
            listOf(patchesFile.get().asFile.absolutePath)
        })
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
