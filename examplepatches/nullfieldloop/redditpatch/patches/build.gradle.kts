group = "app.morphe"

patches {
    about {
        name = "redditpatch"
        description = "Morphe patches making the official Reddit Android app (2026.49.0 to 2026.51.0) look and work like RIF is fun"
        source = "https://github.com/nullfieldloop/redditpatch"
        author = "nullfieldloop"
        contact = "https://github.com/nullfieldloop/redditpatch/issues"
        website = "https://github.com/nullfieldloop/redditpatch"
        license = "GPLv3 (see LICENSE)"
    }
}

dependencies {
    // Required due to smali, or build fails. Can be removed once smali is bumped.
    implementation(libs.guava)

    implementation(libs.morphe.patches.library) {
        // The library still requests the older smali hash, which Gradle sorts above the patcher's.
        exclude(group = "com.github.MorpheApp.smali", module = "smali")
    }

    // Android API stubs defined here.
    compileOnly(project(":patches:stub"))

    testImplementation(kotlin("test-junit"))
}

tasks {
    test {
        useJUnit()
        val apkmPath = providers.environmentVariable("REDDIT_APKM").orNull
        inputs.property("REDDIT_APKM", apkmPath.orEmpty())
        if (apkmPath != null) {
            val file = rootProject.file(apkmPath)
            inputs.file(file).withPropertyName("REDDIT_APKM")
            environment("REDDIT_APKM", file.absolutePath)
        }
    }

    register<JavaExec>("checkStringResources") {
        description = "Checks resource strings for invalid formatting"
        dependsOn(compileKotlin)
        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.morphe.util.resource.CheckStringResourcesKt")
    }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"
        dependsOn(build)
        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.morphe.util.PatchListGeneratorKt")

        // The generator reads the version from whichever .mpp it finds in build/libs, so bundles left over
        // from an earlier version could end up in patches-list.json. Keep only this version's bundles.
        val libsDir = layout.buildDirectory.dir("libs")
        val currentBundles = setOf("", "-sources", "-javadoc").map { "patches-${project.version}$it.mpp" }.toSet()
        doFirst {
            libsDir.get().asFile.listFiles { f -> f.name.endsWith(".mpp") && f.name !in currentBundles }
                ?.forEach { stale ->
                    logger.lifecycle("Removing stale bundle ${stale.name}")
                    stale.delete()
                }
        }
    }
}
