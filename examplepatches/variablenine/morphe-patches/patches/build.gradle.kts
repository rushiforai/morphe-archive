group = "app.variablenine"

patches {
    about {
        name = "variablenine Patches"
        description = "Add-on patches: Claude Duet reminders inside YouTube and Reddit, and Reddit profiles filled from the Arctic Shift archive"
        source = "git@github.com:variablenine/morphe-patches.git"
        author = "variablenine"
        contact = "https://github.com/variablenine/morphe-patches/issues"
        website = "https://github.com/variablenine/morphe-patches"
        license = "GNU General Public License v3.0"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the patch bundle.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)

    testImplementation(kotlin("test"))
    testImplementation(libs.kotlinx.coroutines.core)
    // The library the Profile archive patch hooks. Its tests build a stand-in app that
    // has the same classes and methods, read from this jar.
    testImplementation(libs.okhttp)
}

// The tests build a stand-in app with the same libraries the patcher itself uses to read
// apps. Compiling against the patcher's full runtime classpath keeps those versions in
// step with the patcher instead of naming them a second time here.
sourceSets.test {
    compileClasspath += configurations.testRuntimeClasspath.get()
}

tasks {
    test {
        useJUnitPlatform()
        // The tests patch a small stand-in app with the bundle exactly as it is released:
        // the jar, after buildAndroid has added the Android code to it.
        dependsOn("buildAndroid")
        val bundle = named<Jar>("jar").flatMap { it.archiveFile }
        // Declared as an input, or Gradle would reuse an old test result after the
        // extension changed, because the test classes themselves did not.
        inputs.file(bundle).withPropertyName("bundle")
        doFirst { systemProperty("duet.bundle", bundle.get().asFile.absolutePath) }
        // The Profile archive patch against a real Reddit app, for whoever has the file:
        // -Parchive.redditApk=/path/to/base.apk (see ProfileArchiveRealAppTest). A real app
        // is some hundred times the size of the stand-in, and so is the memory it takes.
        providers.gradleProperty("archive.redditApk").orNull?.let { apk ->
            systemProperty("archive.redditApk", apk)
            inputs.file(apk).withPropertyName("redditApk")
            maxHeapSize = "6g"
        }
        testLogging {
            events("passed", "skipped", "failed")
            showStandardStreams = true
        }
    }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("app.variablenine.util.PatchListGeneratorKt")
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
