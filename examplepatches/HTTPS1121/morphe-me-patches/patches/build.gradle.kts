group = "app.me"

patches {
    about {
        name = "Me Patches"
        description = "Patches for the Me caller-ID app: remove ads and nags, and unlock the unknown-number call-summary and close-after-answering toggles without Pro"
        source = "https://github.com/HTTPS1121/morphe-me-patches"
        author = "HTTPS1121"
        contact = "https://github.com/HTTPS1121/morphe-me-patches/issues"
        website = "https://github.com/HTTPS1121/morphe-me-patches"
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
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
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