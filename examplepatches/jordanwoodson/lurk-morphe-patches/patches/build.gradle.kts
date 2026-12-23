group = "io.github.jordanwoodson"

patches {
    about {
        name = "Lurk"
        description = "Privacy patches for Twitch, Kick and Rumble."
        source = "git@github.com:jordanwoodson/lurk-morphe-patches.git"
        author = "jordanwoodson"
        contact = "https://github.com/jordanwoodson/lurk-morphe-patches/issues"
        website = "https://github.com/jordanwoodson/lurk-morphe-patches"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    // Shared Morphe helpers: hermesPatch (Kick is React Native), string/hex replacement, BytecodeUtils.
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
}

// Compile committed sources at build time. No generated HBC is kept in the checkout.
val compiledHermes = layout.buildDirectory.dir("generated/compiledHermes")
val compileHermes = tasks.register("compileHermes") {
    inputs.files(fileTree("src/main/runtime") { include("**/*.js") })
    inputs.file(rootProject.file("bin/lib/compile-hermes.py"))
    inputs.file(rootProject.file("mise.toml"))
    outputs.dir(compiledHermes)
    doLast {
        delete(compiledHermes)
        fileTree("src/main/runtime").matching { include("**/*.js") }.files.sorted().forEach { source ->
            val relative = source.relativeTo(file("src/main/runtime"))
            val family = when (relative.invariantSeparatorsPath.substringBefore('/')) {
                "kick" -> "99"
                "twitch" -> "99"
                else -> error("Unknown Hermes runtime family: $relative")
            }
            val output = compiledHermes.get().file(relative.invariantSeparatorsPath.removeSuffix(".js") + ".hbc").asFile
            providers.exec {
                commandLine("python3", rootProject.file("bin/lib/compile-hermes.py"), family, source, output)
            }.result.get().assertNormalExitValue()
        }
    }
}
// This version's section of the changelog, for "What's new" in Lurk settings (releaseNotes() in shared/settings).
// release.py writes the changelog before it builds; a build between releases has the last release's section.
val whatsNew = tasks.register("whatsNew") {
    val changelog = rootProject.file("CHANGELOG.md")
    val heading = "## [${project.version}]"
    val output = layout.buildDirectory.file("generated/whatsNew/lurk/whats-new.md")
    inputs.file(changelog)
    inputs.property("heading", heading)
    outputs.file(output)
    doLast {
        val section = changelog.readLines().dropWhile { !it.startsWith(heading) }.drop(1).takeWhile { !it.startsWith("## [") }
        output.get().asFile.apply { parentFile.mkdirs() }.writeText(section.joinToString("\n").trim() + "\n")
    }
}
tasks.named<ProcessResources>("processResources") {
    dependsOn(compileHermes, whatsNew)
    from(compiledHermes)
    from(layout.buildDirectory.dir("generated/whatsNew"))
}
