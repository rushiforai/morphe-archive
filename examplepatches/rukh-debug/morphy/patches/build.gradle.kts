group = "me.rukh.morphy"

patches {
    about {
        name = "Morphy"
        description = "Personal Morphe patches for Waze (upstream: Forsigh/waze-patches), YouTube Music, and other Android apps."
        source = "https://github.com/rukh-debug/morphy.git"
        author = "rukh-debug (Waze upstream: Forsigh)"
        contact = "na"
        website = "https://github.com/rukh-debug/morphy"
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
