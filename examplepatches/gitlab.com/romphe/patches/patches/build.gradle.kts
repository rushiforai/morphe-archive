group = "dev.romphe"

patches {
    extensionsProjectPath = ":extensions:extension"
    about {
        name = "Romphe Patches"
        description = "Local premium and no-ads patches for Android apps"
        source = "https://gitlab.com/romphe/patches"
        author = "romphe"
        contact = "na"
        website = "na"
        license = "GPL-3.0"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the .mpp.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
}

tasks {
    val patchesFile = jar.flatMap { it.archiveFile }

    register<JavaExec>("generatePatchesList") {
        description = "Generate patches-list.json from the built patch bundle."

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
        argumentProviders.add(CommandLineArgumentProvider {
            listOf(patchesFile.get().asFile.absolutePath)
        })
    }
}
