group = "app.morphe.patches"

patches {
    about {
        name = "REP-Julian Patches"
        description = "Morphe patches for Last Extract, Punch Hero, XP Hero, and Undead Slayer."
        source = "https://github.com/REP-Julian/Morphe-Patches"
        author = "REP-Julian"
        contact = "https://github.com/REP-Julian"
        website = "https://github.com/REP-Julian/Morphe-Patches"
        license = "GPLv3"
    }
}

val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
}

tasks {
    val patchesFile = jar.flatMap { it.archiveFile }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
        argumentProviders.add(CommandLineArgumentProvider {
            listOf(patchesFile.get().asFile.absolutePath)
        })
    }
}
