plugins {
    `kotlin-dsl`
}

group = "app.crack"

dependencies {
    // Compresses the extensions' native libraries. The patches file packs the same library to unpack them.
    implementation(palaceLibs.xz)
    // Writes the tar archive of the plugins' bytecode.
    implementation(palaceLibs.commons.compress)
}

// The plugin adds XZ for Java to the patches project it is applied to, at the version it compresses with.
val generateLibraryVersions = tasks.register("generateLibraryVersions") {
    val xz = palaceLibs.xz.get().toString()
    val output = layout.buildDirectory.dir("generated/library-versions")
    inputs.property("xz", xz)
    outputs.dir(output)
    doLast {
        output.get().file("app/crack/gradle/LibraryVersions.kt").asFile.apply {
            parentFile.mkdirs()
            writeText("package app.crack.gradle\n\ninternal const val XZ_MODULE = \"$xz\"\n")
        }
    }
}
kotlin.sourceSets.main {
    kotlin.srcDir(generateLibraryVersions)
}

gradlePlugin {
    plugins {
        register("palacePlugins") {
            id = "app.crack.palace-plugins"
            implementationClass = "app.crack.gradle.PalacePluginsPlugin"
        }
    }
}
