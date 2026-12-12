group = "app.morphe"

patches {
    about {
        name = "C5 Patches"
        description = "Google Maps (MicroG-RE, 240 dpi, navinfo to C5 App) and Google TTS patches for the C5 head unit, applied with Morphe Desktop. Fork of fangkampanat/gmaps-patches 1.2.2"
        source = "https://github.com/thititongumpun/c5-patches"
        author = "thititongumpun (fork of fangkampanat/gmaps-patches)"
        contact = "https://github.com/thititongumpun/c5-patches/issues"
        website = "https://github.com/thititongumpun/c5-patches"
        license = "GNU General Public License v3.0, with additional GPL section 7 requirements"
    }
}

dependencies {
    // Android API stubs defined here.
    compileOnly(project(":patches:stub"))
}

kotlin {
    compilerOptions {
        freeCompilerArgs = listOf("-Xcontext-parameters")
    }
}

// Separate configuration so Gson is available when generating patches-list.json
// without bundling it into the patch artifact.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Build the patch bundle and generate patches-list.json"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
        args(project.version.toString())
    }
}
