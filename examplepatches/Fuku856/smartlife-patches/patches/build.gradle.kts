group = "app.smartlife"

patches {
    about {
        name = "SmartLife Patches"
        description = "Patches for the SmartLife (com.tuya.smartlife) app — remove intrusive AI entry points, ads and telemetry. For use with Morphe."
        // Author, license and repository are set in the root build.gradle.kts.
        source = "git@github.com:${rootProject.extra["patchesRepository"]}.git"
        author = rootProject.extra["patchesAuthor"] as String
        contact = "na"
        website = "na"
        license = rootProject.extra["patchesLicense"] as String
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    implementation(libs.morphe.patches.library)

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

    // The Morphe plugin turns on withJavadocJar()/withSourcesJar(), which leaves
    // patches-*-javadoc.mpp and patches-*-sources.mpp in build/libs. Nothing uses them:
    // the plugin creates no Maven publication and releases ship only patches-*.mpp.
    named("javadoc") { enabled = false }
    named("javadocJar") { enabled = false }
    named("sourcesJar") { enabled = false }
}
