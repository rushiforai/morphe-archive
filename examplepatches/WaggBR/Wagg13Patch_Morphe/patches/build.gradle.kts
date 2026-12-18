group = "app.wagg13"

// No hardcoded version here: project.version comes from the `version` property in
// gradle.properties, which gradle-semantic-release-plugin sets to the next release
// version before building — so the .mpp filename matches the release tag and the
// download_url written to patches-bundle.json.

patches {
    about {
        name = "Wagg13Patch_Morphe"
        description = "Extra patches for the apps I use, built for Morphe."
        source = "https://github.com/WaggBR/Wagg13Patch_Morphe"
        author = "Wagg13"
        contact = "https://github.com/WaggBR/Wagg13Patch_Morphe/issues"
        website = "https://github.com/WaggBR"
        license = "GPLv3"
    }
}

val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    // ARSCLib for resource handling; the patches library provides helpers/addResources.
    compileOnly("com.github.REAndroid:ARSCLib:a28c6fb2a7")
    implementation(libs.morphe.patches.library)
    patchListGeneratorClasspath(libs.gson)
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"
        // The generator reads patches/build/libs/*.mpp, so the bundle has to be built first.
        dependsOn("buildAndroid")
        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("app.morphe.patches.util.PatchListGeneratorKt")
    }

    publish {
        dependsOn("generatePatchesList")
    }
}