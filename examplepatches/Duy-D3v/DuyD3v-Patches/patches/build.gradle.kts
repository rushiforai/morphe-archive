group = "duyd3v"

patches {
    about {
        name = "DuyD3v Patches"
        description = "Patches for use with Morphe by Duy-D3v (Key Mapper, Smart Life + Rolling Door Widget)"
        source = "https://github.com/Duy-D3v/DuyD3v-Patches"
        author = "Duy-D3v"
        contact = "na"
        website = "https://github.com/Duy-D3v/DuyD3v-Patches"
        license = "GPLv3"
    }
}

val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
}

tasks {
    // GPLv3 Section 7b requires the NOTICE text to ship with binaries, not only the source.
    named<Jar>("jar") {
        from(rootProject.files("NOTICE", "LICENSE")) {
            into("META-INF")
        }
    }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn("buildAndroid")

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs = listOf("-Xcontext-parameters")
    }
}
