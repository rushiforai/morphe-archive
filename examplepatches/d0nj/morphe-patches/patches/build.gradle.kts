group = "app.d0nj.patches"

patches {
    about {
        name = "d0nj Patches"
        description = "Patches for apps I use"
        source = "https://github.com/d0nj/morphe-patches"
        author = "d0nj"
        contact = "https://github.com/d0nj/morphe-patches"
        website = "https://github.com/d0nj/morphe-patches"
        license = "GPLv3"
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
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

        dependsOn(build, "buildAndroid")

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("app.d0nj.patches.util.PatchListGeneratorKt")
        args(project.version.toString())
    }

    publish {
        dependsOn("generatePatchesList")
    }
}
