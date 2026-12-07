group = "app.morphe.gphotos.mediascanner"

patches {
    about {
        name = "GPhotos-MediaScanner"
        description = "Independent local media discovery, classification, and backup bridge for Google Photos when MediaStore is empty, stale, or broken."
        source = "https://github.com/hmy0901/GPhotos-MediaScanner"
        author = "GPhotos-MediaScanner Maintainers"
        contact = "https://github.com/hmy0901/GPhotos-MediaScanner/issues"
        website = "https://github.com/hmy0901/GPhotos-MediaScanner"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)

    testImplementation(kotlin("test"))
    testImplementation(libs.gson)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
    testImplementation("org.xerial:sqlite-jdbc:3.46.0.0")
    testImplementation(files("../extensions/extension/build/intermediates/javac/release/compileReleaseJavaWithJavac/classes"))
    testCompileOnly(files("${rootProject.projectDir}/tools/android-sdk/platforms/android-36/android.jar"))
    testRuntimeOnly(files("${rootProject.projectDir}/tools/android-sdk/platforms/android-36/android.jar"))
}

tasks.withType<JavaCompile>().configureEach {
    sourceCompatibility = "11"
    targetCompatibility = "11"
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    maxHeapSize = "4096m"
    dependsOn(":extensions:extension:compileReleaseJavaWithJavac", "buildAndroid")
    doFirst {
        val androidJar = files("${rootProject.projectDir}/tools/android-sdk/platforms/android-36/android.jar")
        classpath = classpath.minus(androidJar).plus(androidJar)
    }
    testLogging {
        events("passed", "skipped", "failed", "standardOut", "standardError")
        showStandardStreams = true
    }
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
