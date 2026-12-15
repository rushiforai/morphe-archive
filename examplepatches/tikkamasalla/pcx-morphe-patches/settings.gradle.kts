rootProject.name = "pcx-patches"

// The Morphe gradle plugin (app.morphe.patches) lives on GitHub Packages and needs a token with
// read:packages, which this machine does not have. The patches are plain Kotlin classes compiled
// against the patcher classes that ship inside the Morphe CLI jar, then packed as an .mpp (a jar
// with the same MANIFEST keys the plugin writes).
pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

include(":patches")
