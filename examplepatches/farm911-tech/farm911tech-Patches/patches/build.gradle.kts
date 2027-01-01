group = "app.farm911tech"

patches {
    about {
        name = "farm911tech's Patches"
        description = "Patches for apps I like"
        source = "git@github.com:farm911-tech/farm911tech-Patches.git"
        author = "farm911-tech"
        contact = "https://github.com/farm911-tech/farm911tech-Patches/issues"
        website = "https://github.com/farm911-tech/farm911tech-Patches"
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
