group = "app.markgyoni"

patches {
    about {
        name = "markgyoni Beeper Patches"
        description = "Patches for the Beeper Android app"
        source = "git@github.com:markgyoni/beeper-patches.git"
        author = "markgyoni"
        contact = "https://github.com/markgyoni/beeper-patches/issues"
        website = "https://github.com/markgyoni/beeper-patches"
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
