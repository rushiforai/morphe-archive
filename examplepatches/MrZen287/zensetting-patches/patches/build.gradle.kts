group = "app.nezumi.patches"

patches {
    about {
        name = "Zensetting Patches"
        description = "Zalo patches for Morphe, based on Nezumi Patches"
        source = "https://github.com/MrZen287/zensetting-patches"
        author = "MrZen287 and Nezumi contributors"
        contact = "https://github.com/MrZen287/zensetting-patches/issues"
        website = "https://github.com/MrZen287/zensetting-patches"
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
        args("build/libs/patches-${project.version}.mpp")
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
