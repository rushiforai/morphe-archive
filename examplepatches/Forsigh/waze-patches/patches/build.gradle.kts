group = "io.github.forsigh.waze"

patches {
    about {
        name = "Forsigh Waze Patches"
        description = "Morphe patches for Waze."
        source = "https://github.com/Forsigh/waze-patches.git"
        author = "Forsigh"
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

// One number, two places: gradle.properties is what the release is cut from, Version.kt is what the
// patched app shows. Drift between them is a lie in a settings screen, so the build refuses it.
tasks.register("verifyVersion") {
    group = "verification"
    doLast {
        val declared = project.version.toString()
        val source = project.file("src/main/kotlin/io/github/forsigh/waze/Version.kt").readText()
        val carried = Regex("""VALUE\s*=\s*"([^"]+)"""").find(source)?.groupValues?.get(1)
        if (carried != declared) {
            throw GradleException("Version.kt carries $carried but gradle.properties says $declared")
        }
        println("version: $declared (carried into the app)")
    }
}
