group = "app.jc3901"

patches {
    about {
        name = "Expedia Patches"
        description = "Patches for the Expedia Android app"
        source = "git@github.com:JC3901/expedia-patches.git"
        author = "JC3901"
        contact = "https://github.com/JC3901/expedia-patches/issues"
        website = "https://github.com/JC3901/expedia-patches"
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
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
