group = "app.potify.patches"

patches {
    about {
        name = "Potify Morphe Patches"
        description = "Morphe patches for Potify: Spotify branding (app name and icons)."
        source = "https://github.com/amorish/Potify"
        author = "drizzt09"
        contact = "https://github.com/drizzt09/potify-morphe-patches/issues"
        website = "https://github.com/drizzt09/potify-morphe-patches"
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
}
