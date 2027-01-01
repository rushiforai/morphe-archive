group = "dev.cliplink"

patches {
    about {
        name = "Gboard Clink Patches"
        description = "Morphe patch that links the clipboard of Gboard with a computer."
        source = "https://github.com/om-mapari/Gboard-Clink"
        author = "om-mapari"
        contact = "https://github.com/om-mapari/Gboard-Clink/issues"
        website = "https://github.com/om-mapari/Gboard-Clink"
        license = "GPLv3"
    }
}

val patchListGeneratorClasspath: Configuration = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
    testImplementation("junit:junit:4.13.2")
}

tasks {
    val patchesFile = jar.flatMap { it.archiveFile }
    val patchesListOutput = rootProject.layout.projectDirectory.file("patches-list.json")

    register<JavaExec>("generatePatchesList") {
        description = "Generates patches-list.json from the compiled patch bundle."
        dependsOn("buildAndroid")
        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("dev.cliplink.util.PatchListGeneratorKt")
        argumentProviders.add(CommandLineArgumentProvider {
            listOf(
                patchesFile.get().asFile.absolutePath,
                patchesListOutput.asFile.absolutePath,
            )
        })
    }
}
