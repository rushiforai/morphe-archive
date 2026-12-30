group = "app.southstar21"

patches {
    about {
        name = "southstar21's Patches"
        description = "Morphe patches by southstar21"
        source = "https://github.com/southstar21dev/southstar21-patches"
        author = "southstar21dev"
        contact = "na"
        website = "https://github.com/southstar21dev/southstar21-patches"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK. kotlin-reflect names the option
// types (kotlin.Int and so on); Morphe Patcher stopped shipping it in 2.7.0.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
    patchListGeneratorClasspath(kotlin("reflect"))
}

// The check below lives in its own source set, so it never ends up in the .mpp. It reads the
// extension dex with the patcher's dexlib2.
val referenceCheck: SourceSet = sourceSets.create("referenceCheck") {
    compileClasspath += sourceSets["main"].compileClasspath
    runtimeClasspath += sourceSets["main"].runtimeClasspath
}

tasks {
    // Every class, method and field the patches reference in the extensions must exist with exactly
    // that signature. Otherwise the patch applies fine and the app throws NoSuchMethodError at run time.
    val checkExtensionReferences = register<JavaExec>("checkExtensionReferences") {
        description = "Checks the patches' smali references into the extensions against the extension dex"
        group = "verification"

        // The compiled patches, and the resources with the extensions' .mpe dex files.
        val patches = sourceSets["main"].output
        val classesDirs = patches.classesDirs
        val resourcesDir = patches.resourcesDir
        val sources = file("src/main/kotlin")
        val report = layout.buildDirectory.file("reports/extension-references.txt")
        inputs.files(patches).withPropertyName("patches")
        inputs.dir(sources).withPropertyName("sources")
        outputs.file(report)

        classpath = referenceCheck.runtimeClasspath
        mainClass.set("util.ExtensionReferenceCheckKt")
        argumentProviders.add {
            listOf(report.get().asFile.path, sources.path) +
                classesDirs.files.map { it.path } +
                listOfNotNull(resourcesDir?.path)
        }
    }

    check {
        dependsOn(checkExtensionReferences)
    }

    // buildAndroid comes from the Morphe plugin; local builds run the check too.
    matching { it.name == "buildAndroid" }.configureEach {
        dependsOn(checkExtensionReferences)
    }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        // buildAndroid adds the classes.dex Morphe Manager loads the patches from to the bundle. The
        // bundle this leaves behind is the one a release publishes.
        dependsOn(build, matching { it.name == "buildAndroid" })

        // The bundle this build made, not whichever old one build/libs still holds.
        val bundle = jar.flatMap { it.archiveFile }
        val list = rootProject.layout.projectDirectory.file("patches-list.json")
        // The bundle is repacked on every build, so the task watches what goes into it instead.
        inputs.files(sourceSets["main"].output).withPropertyName("patches")
        inputs.property("version", project.version.toString())
        outputs.file(list)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
        argumentProviders.add { listOf(bundle.get().asFile.path) }
    }
}
