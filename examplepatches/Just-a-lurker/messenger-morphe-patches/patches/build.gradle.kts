group = "app.msgpatches"

patches {
    about {
        name = "Messenger Morphe Patches"
        description = "Ad-removal, QuickSnap removal, and coexist patches for Messenger"
        source = "https://github.com/Just-a-lurker/messenger-morphe-patches.git"
        author = "Messenger Morphe Patches contributors"
        contact = "https://github.com/Just-a-lurker/messenger-morphe-patches/issues"
        website = "https://github.com/Just-a-lurker/messenger-morphe-patches"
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
