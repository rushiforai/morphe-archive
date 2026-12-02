group = "io.github.kubkain"

patches {
    // This block is what Morphe Manager shows for the source, so keep it readable.
    about {
        name = "Kubkain Patches"
        description = "A small set of RuTube patches for Morphe."
        source = "https://github.com/kubkain/kubkain-patches"
        author = "Val Kubkain"
        contact = "https://github.com/kubkain"
        website = "https://github.com/kubkain/kubkain-patches"
        license = "GPLv3"
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
    }
}

// gson is only needed by the patches-list.json generator below, so keep it off
// the patch runtime classpath (compileOnly) and give the generator its own.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Write patches-list.json from the built bundle."
        dependsOn(build)
        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
    }
}
