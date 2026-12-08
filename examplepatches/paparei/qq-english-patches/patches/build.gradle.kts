group = "app.lostprc"

patches {
    about {
        name = "QQ English Patches"
        description = "English UI for QQ 9.3.95 and Slim QQ for 9.3.75 and 9.3.95"
        source = "git@github.com:paparei/qq-english-patches.git"
        author = "paparei, LostPRC"
        contact = "na"
        website = "https://github.com/paparei/qq-english-patches"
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
