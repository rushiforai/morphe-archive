group = "io.github.timtkdb"

patches {
    about {
        name = "ArchiveTune microG Patches"
        description = "Sign in to ArchiveTune with microG, re-login automatically, and use brand accounts."
        source = "git@github.com:timtkdb/archivetune-microg-patches.git"
        author = "timtkdb"
        contact = "https://github.com/timtkdb/archivetune-microg-patches/issues"
        website = "https://github.com/timtkdb/archivetune-microg-patches"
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

// Diagnostic patches (patches/diagnostics) are only for dev pre-releases. Stable releases are built from main, so
// they are left out there. STABLE_BUILD=true does the same for a local or test build.
val stableBuild = System.getenv("GITHUB_REF_NAME") == "main" || System.getenv("STABLE_BUILD") == "true"
if (stableBuild) {
    tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
        exclude("app/archivetune/patches/diagnostics/**")
    }
}
