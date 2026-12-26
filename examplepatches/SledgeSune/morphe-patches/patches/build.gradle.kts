group = "app.sledgesune"

patches {
    about {
        name = "SledgeSune Patches"
        description = "Personal Morphe patches. Made by AI (Claude), personal use only."
        source = "git@github.com:SledgeSune/morphe-patches.git"
        author = "SledgeSune"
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

// Developer tool, never part of the bundle.
val tools = sourceSets.create("tools")

dependencies {
    "toolsImplementation"(libs.morphe.patcher)
    "toolsImplementation"("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
}

tasks.register<JavaExec>("tryPatches") {
    description = "Applies the patches to a real APK (-Papk, -Ppkg) and lists the ones that fail"

    dependsOn("buildAndroid")

    classpath = tools.runtimeClasspath
    mainClass.set("TryPatchesKt")
    maxHeapSize = "6g"
    args(
        providers.gradleProperty("apk").getOrElse(""),
        providers.gradleProperty("pkg").getOrElse(""),
        providers.gradleProperty("out").getOrElse(layout.buildDirectory.dir("try-patches").get().asFile.path),
    )
}
