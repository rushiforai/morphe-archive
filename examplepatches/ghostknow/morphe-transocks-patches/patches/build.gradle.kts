group = "app.ghostknow"

patches {
    about {
        name = "ghostknow Patches"
        description = "Patches for 穿梭, LIHKG, and myTV SUPER for use with Morphe"
        source = "git@github.com:ghostknow/morphe-patches.git"
        author = "ghostknow"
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
    // Only used by the util/RummikubE2ETest development helper (Flow collection).
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
    }

    // Development helper: apply the Rummikub patches to a local .apks.
    register<JavaExec>("testPatchRummikub") {
        description = "Apply the Rummikub patches to a local Rummikub .apks and verify the patched libil2cpp.so"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("util.RummikubE2ETestKt")
    }

    // Development helper: apply the Ultrasurf VPN patch to a local .apks.
    register<JavaExec>("testPatchUltrasurf") {
        description = "Apply the Ultrasurf VPN patches to a local Ultrasurf .apks and verify the premium flag reads are gone"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("util.UltrasurfE2ETestKt")
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}