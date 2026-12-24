group = "io.github.asphali0n.hogwarts.patches"

patches {
    about {
        name = "Asphali0n's Hogwarts Mystery Patches"
        description = "Experimental quality-of-life patches for Harry Potter: Hogwarts Mystery, for use with Morphe. Based on Dudek's Morphe Patches."
        source = "https://github.com/Asphali0n/hogwarts-mystery-morphe-patches"
        author = "Asphali0n"
        contact = "https://github.com/Asphali0n"
        website = "https://morphe.software/add-source?github=Asphali0n/hogwarts-mystery-morphe-patches"
        license = "GPLv3"
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
    }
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
        description = "Generate patch metadata from the compiled bundle"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("app.morphe.util.PatchListGeneratorKt")
        args(layout.buildDirectory.file("libs/${project.name}-${project.version}.mpp").get().asFile.absolutePath)
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
