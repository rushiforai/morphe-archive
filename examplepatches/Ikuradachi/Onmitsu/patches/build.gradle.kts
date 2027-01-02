group = "io.github.ikuradachi.onmitsu"

patches {
    about {
        name = "Onmitsu"
        description = "Patches for the Crunchyroll Android app, for use with Morphe."
        source = "https://github.com/Ikuradachi/Onmitsu.git"
        author = "Ikuradachi"
        contact = "https://github.com/Ikuradachi/Onmitsu/issues"
        website = "https://github.com/Ikuradachi/Onmitsu"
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
    // Extension unit tests gate buildAndroid (CI and local builds) and check,
    // which generatePatchesList runs before semantic-release pushes the tag.
    listOf("buildAndroid", "check").forEach {
        named(it) { dependsOn(":extensions:extension:test") }
    }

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
