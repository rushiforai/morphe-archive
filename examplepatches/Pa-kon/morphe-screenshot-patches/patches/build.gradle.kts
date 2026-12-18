group = "app.patches.screenshot"

patches {
    about {
        name = "Pakon Patches"
        description = "Personal Morphe patches: remove screenshot restrictions from any app; Instagram shared posts in chats (swipe between, remember position)."
        source = "https://github.com/Pa-kon/morphe-screenshot-patches"
        author = "Pa-kon"
        contact = ""
        website = ""
        license = "GPLv3"
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
    }
}

val patchListGeneratorClasspath: Configuration by configurations.creating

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

    publish {
        dependsOn("generatePatchesList")
    }
}
