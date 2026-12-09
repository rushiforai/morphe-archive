group = "app.nicoidextra"
patches {
    about {
        name = "nicoid Re Extra Patches"
        description = "Optional playback display enhancements for nicoid"
        source = "https://github.com/rikunode/nicoid-re-extra-patches"
        author = "rikunode"
        contact = "https://github.com/rikunode"
        website = "https://github.com/rikunode/nicoid-re-extra-patches"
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
        dependsOn("buildAndroid")
        systemProperty("patchesVersion", project.version.toString())
        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
    }
    publish { dependsOn("generatePatchesList") }
}