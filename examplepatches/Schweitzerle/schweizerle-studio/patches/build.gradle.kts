group = "app.schweizerle"

patches {
    val repository = "https://github.com/" +
        (providers.environmentVariable("GITHUB_REPOSITORY").orNull ?: "Schweitzerle/schweizerle-studio")
    about {
        name = "Schweizerle Patches"
        description = "Studio für Beeper 4.64.0 mit Profilfarben, animierten Materialien und anpassbaren Menüs"
        source = repository
        author = "Schweizerle"
        contact = "$repository/issues"
        website = repository
        license = "GPLv3"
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
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
        args("build/libs/patches-${project.version}.mpp")
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
