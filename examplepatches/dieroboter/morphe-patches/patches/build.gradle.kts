group = "app.dieroboter"

patches {
    about {
        name = "dieroboter Patches"
        description = "Patches for WiFi FTP Server, GIF Maker, Geometry Dash Meltdown, Geometry Dash SubZero, Geometry Dash World, Flappy Bird, Solitaire, File Manager and MediaInfo"
        source = "git@github.com:dieroboter/morphe-patches.git"
        author = "dieroboter"
        contact = "na"
        website = "na"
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
