group = "app.lowmist.patches"

patches {
    about {
        name = "Low Mist Patches"
        description = "Custom patches for multiple Android applications."
        source = "https://github.com/Shahriar-0/low-mist-morphe"
        author = "Shahriar-0"
        contact = "na"
        website = "https://github.com/Shahriar-0/low-mist-morphe"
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

val patchValidationClasspath = configurations.create("patchValidationClasspath")
dependencies {
    compileOnly("org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:1.10.2")
    patchValidationClasspath("app.morphe:morphe-patcher:1.15.1")
}

// Supply -PmonetApk=/absolute/path/to/Telegram-X.apk.
tasks.register<JavaExec>("validateMonet") {
    dependsOn(tasks.jar)
    classpath = sourceSets["main"].runtimeClasspath + patchValidationClasspath
    mainClass.set("util.ValidateMonetPatchKt")
    doFirst {
        args(tasks.jar.get().archiveFile.get().asFile.absolutePath, providers.gradleProperty("monetApk").get())
    }
}
