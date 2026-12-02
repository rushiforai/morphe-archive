group = "io.github.usfhunter"

patches {
    about {
        name = "SABP Eppy Feng"
        description = "Morphe patches that give Smart AudioBook Player a modern Material You look and new features. Fork of epabafree's SABP Eppy Patches with skipped-passage marking and whole-book transcription."
        source = "git@github.com:USFHunTer/sabp-eppy-feng.git"
        author = "USFHunTer (fork of epabafree)"
        contact = "na"
        website = "https://github.com/USFHunTer/sabp-eppy-feng"
        license = "GPLv3"
    }
}

// eppy's version for Settings and Diagnostics, from gradle.properties: a hand-kept constant stayed at 0.18.1.
val eppyVersionSource by tasks.registering {
    val out = layout.buildDirectory.dir("generated/eppyVersion")
    val v = project.version.toString()
    inputs.property("version", v)
    outputs.dir(out)
    doLast {
        val f = out.get().file("sabp/morphe/patches/smartaudiobook/ui/EppyVersion.kt").asFile
        f.parentFile.mkdirs()
        f.writeText("package sabp.morphe.patches.smartaudiobook.ui\n\nconst val EPPY_VERSION = \"$v\"\n")
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
    }
    sourceSets.named("main") { kotlin.srcDir(eppyVersionSource) }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath: Configuration by configurations.creating

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
    }
}
