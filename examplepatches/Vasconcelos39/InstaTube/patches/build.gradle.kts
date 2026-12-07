group = "app.instatube"

patches {
    about {
        name = "InstaTube Patches"
        description = "Troca o Shorts do YouTube pelo Instagram Reels (e Inscrições por Conversas) com 3 toques na aba Shorts. Para uso com o Morphe."
        source = "https://github.com/Vasconcelos39/InstaTube"
        author = "Pedro"
        contact = "na"
        website = "https://github.com/Vasconcelos39/InstaTube"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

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

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
