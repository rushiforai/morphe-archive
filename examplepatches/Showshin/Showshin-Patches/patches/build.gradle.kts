group = "app.showshin"

patches {
    about {
        name = "Showshin's Patches"
        description = "Best Chess Patch right now — Morphe patches for Chess.com: Unlimited Game Review (Stockfish 19 + Cloud Eval, PC, Lichess, Chessigma), Great/Brilliant marks, Prefer IPv4, all themes, and 10-language UI."
        source = "git@github.com:Showshin/Showshin-Patches.git"
        author = "Showshin"
        contact = "na"
        website = "https://github.com/Showshin/Showshin-Patches"
        license = "GNU General Public License v3.0"
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
    }
    // "Floating glass bottom bar" is not finished yet, so it stays out of the bundle (and out of
    // patches-list.json) until it is: a file in this source set would become a 28th patch.
    sourceSets["main"].kotlin.exclude("**/GlassBottomBarPatch.kt")
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
}

tasks {
    processResources {
        val patchVersion = project.version.toString()
        inputs.property("patchVersion", patchVersion)
        doLast {
            val out = destinationDir.resolve("chesscom/patch-version.txt")
            out.parentFile.mkdirs()
            out.writeText(patchVersion)
        }
    }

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
