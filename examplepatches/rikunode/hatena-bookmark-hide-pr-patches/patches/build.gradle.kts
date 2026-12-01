group = "dev.rikunode.hatenabookmark"
patches {
    about {
        name = "Hoshiori"
        description = "Patches for Hatena Bookmark: hide PR entries and ranking announcements, block ads in the in-app browser, preserve logins, in-app settings, PR tab, and hide X app prompts."
        source = "https://github.com/rikunode/hoshiori"
        author = "rikunode"
        contact = "https://github.com/rikunode"
        website = "https://github.com/rikunode/hoshiori"
        license = "GPLv3"
    }
}
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")
dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
}
tasks {
    register<JavaExec>("generatePatchesList") {
        // This task produces a metadata index AND the distributable Android .mpp.
        // Plain 'build' only emits JVM .class entries. Morphe Manager requires
        // classes.dex and rejects that JVM-only bundle as corrupted.
        dependsOn("buildAndroid")
        systemProperty("patchesVersion", project.version.toString())
        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
    }
    publish { dependsOn("generatePatchesList") }
}
