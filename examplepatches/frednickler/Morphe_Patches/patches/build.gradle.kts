group = "com.frednickler"

patches {
    about {
        name = "frednickler Patches"
        description = "Personal Morphe patches for Into the Dead 2, True Surf, and Swellnet."
        source = "https://github.com/frednickler/Morphe_Patches"
        author = "frednickler"
        contact = "https://github.com/frednickler/Morphe_Patches/issues"
        website = "https://github.com/frednickler/Morphe_Patches"
        license = "GPLv3"
    }
}

dependencies {
    // Used by Morphe PatchListGenerator.
    implementation(libs.gson)
    implementation("app.morphe:morphe-patcher:1.5.2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.0")
    implementation(libs.morphe.patches.library)
}

fun registerLocalPatchRunnerTask(taskName: String, appLabel: String, runnerMainClass: String) {
    tasks.register<JavaExec>(taskName) {
        group = "patching"
        description = "Run local Morphe patcher for $appLabel (accepts -Pinput=<path> -PoutputDir=<path>)"
        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set(runnerMainClass)
        workingDir = rootProject.projectDir

        val argsList = mutableListOf<String>()
        providers.gradleProperty("input").orNull?.let { argsList += listOf("--input", it) }
        providers.gradleProperty("outputDir").orNull?.let { argsList += listOf("--output", it) }
        providers.gradleProperty("workDir").orNull?.let { argsList += listOf("--work", it) }
        if (providers.gradleProperty("keepWork").orNull?.equals("true", ignoreCase = true) == true) {
            argsList += "--keep-work"
        }
        if (providers.gradleProperty("splits").orNull?.equals("true", ignoreCase = true) == true) {
            argsList += "--splits"
        }
        args = argsList
    }
}

tasks {
    register<JavaExec>("generatePatchesList") {
        group = "patching"
        description = "Build patches and generate patches-list.json"

        dependsOn("buildAndroid")

        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.morphe.util.PatchListGeneratorKt")
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}

// Per-app local patching tasks (zero hardcoded paths; defaults to apps/<app>/apks/)
registerLocalPatchRunnerTask(
    taskName = "runIntoTheDead2PatchRunner",
    appLabel = "Into the Dead 2",
    runnerMainClass = "app.intothedead2.PatchRunnerKt"
)
registerLocalPatchRunnerTask(
    taskName = "runTrueSurfPatchRunner",
    appLabel = "True Surf",
    runnerMainClass = "app.truesurf.PatchRunnerKt"
)
registerLocalPatchRunnerTask(
    taskName = "runSwellnetPatchRunner",
    appLabel = "Swellnet",
    runnerMainClass = "app.swellnet.PatchRunnerKt"
)
registerLocalPatchRunnerTask(
    taskName = "runSurflinePatchRunner",
    appLabel = "Surfline",
    runnerMainClass = "app.surfline.PatchRunnerKt"
)
registerLocalPatchRunnerTask(
    taskName = "runSurfForecastPatchRunner",
    appLabel = "Surf-Forecast",
    runnerMainClass = "app.surfforecast.PatchRunnerKt"
)
registerLocalPatchRunnerTask(
    taskName = "runStabMagPatchRunner",
    appLabel = "StabMag",
    runnerMainClass = "app.stabmag.PatchRunnerKt"
)
registerLocalPatchRunnerTask(
    taskName = "runAsrPatchRunner",
    appLabel = "ASR Voice Recorder",
    runnerMainClass = "app.asr.PatchRunnerKt"
)

kotlin {
    compilerOptions {
        freeCompilerArgs = listOf("-Xcontext-parameters")
    }
}
