group = "app.trackerneutralizer"

patches {
    about {
        name = "tracker-neutralizer"
        description = "Removes tracker components from Android apps and reports the trackers they contain"
        source = "git@github.com:miercolesv/tracker-neutralizer.git"
        author = "miercolesv"
        contact = "na"
        website = "na"
        license = "GPLv3"
    }
}

// patches-list.json for releases (README patch list): run by semantic-release before publish.
val patchListGeneratorClasspath: Configuration by configurations.creating

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Writes patches-list.json"
        dependsOn(build)
        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
        argumentProviders.add(CommandLineArgumentProvider { listOf(jar.get().archiveFile.get().asFile.absolutePath) })
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
