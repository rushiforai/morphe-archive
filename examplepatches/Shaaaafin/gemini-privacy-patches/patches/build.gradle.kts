group = "app.gwp"

val releaseRepository = providers.gradleProperty("gwp.repository")
    .orElse(providers.environmentVariable("GITHUB_REPOSITORY")).orNull

patches {
    about {
        name = "Gemini Privacy & Work Profile Patches"
        description = "Privacy controls and work-profile support for Gemini using microG"
        author = releaseRepository?.substringBefore('/') ?: "Gemini Privacy Patches contributors"
        if (releaseRepository != null) {
            source = "https://github.com/$releaseRepository.git"
            website = "https://github.com/$releaseRepository"
        }
        contact = "na"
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
        args(project.version.toString())
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
