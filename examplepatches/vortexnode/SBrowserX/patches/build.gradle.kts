group = "dev.vortexnode.sbrowserx"

patches {
    about {
        name = "SBrowserX"
        description = "Morphe patches for Samsung Internet Browser: extensions, privacy, UI and UX improvements."
        source = "https://github.com/vortexnode/SBrowserX"
        author = "vortexnode"
        contact = "https://github.com/vortexnode/SBrowserX/issues"
        website = "https://github.com/vortexnode/SBrowserX"
        license = "GPLv3"
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
    }
}

dependencies {
    implementation(libs.gson)
}

val generatedMetaDir = layout.buildDirectory.dir("generated/sbrowserxMeta")

val generateSBrowserXBuildMeta = tasks.register("generateSBrowserXBuildMeta") {
    val ver = project.version.toString()
    val outDir = generatedMetaDir
    inputs.property("version", ver)
    outputs.dir(outDir)
    doLast {
        val dir = outDir.get().asFile
        dir.mkdirs()
        dir.resolve("sbrowserx_build_meta.properties").writeText("version=$ver\n", Charsets.UTF_8)
    }
}

sourceSets.named("main") {
    resources.srcDir(generateSBrowserXBuildMeta)
}
