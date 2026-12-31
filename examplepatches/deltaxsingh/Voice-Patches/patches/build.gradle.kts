group = "app.flip"

patches {
    about {
        name = "Google Voice Patches"
        description = "Google Voice as the default phone app with 911 override, Morphe MicroG 8 support, native call reliability, and call recording"
        source = "https://github.com/deltaxsingh/Voice-Patches"
        author = "deltaxsingh (based on abegumbo-ui)"
        contact = "na"
        website = "https://github.com/deltaxsingh/Voice-Patches"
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

