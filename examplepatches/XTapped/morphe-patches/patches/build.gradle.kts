group = "com.github.xtapped.patches"

patches {
    about {
        name = "XTapped Patches"
        description = "Patches maintained by XTapped"
        source = "https://github.com/XTapped/morphe-patches"
        author = "XTapped"
        contact = "https://github.com/XTapped"
        website = "https://github.com/XTapped/morphe-patches"
        license = "GPLv3"
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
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

    publish {
        dependsOn("generatePatchesList")
    }
}
