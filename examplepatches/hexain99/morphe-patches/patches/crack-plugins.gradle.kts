// Palace plugins are TypeScript projects in crack/plugins, one directory each. The Gradle plugin
// app.crack.palace-plugins, in palace-gradle-plugin, installs their Node.js packages, builds them into
// resources of the patches file under crack-inject/plugins/, where embedPalacePlugin finds them, and
// adds the native libraries the Inject extension builds and packs. All of it arrives with the Crack
// patches, so patches/build.gradle.kts applies this file only once they are here.
//
// settings.gradle.kts includes palace-gradle-plugin as a build, which is where this classpath comes
// from. A plugins block would need the plugin before the Crack patches bring it.
buildscript {
    // Where the libraries the Gradle plugin depends on come from.
    repositories {
        mavenCentral()
    }
    dependencies {
        classpath("app.crack:palace-gradle-plugin")
    }
}

apply<app.crack.gradle.PalacePluginsPlugin>()

configure<app.crack.gradle.PalacePluginsExtension> {
    source = rootProject.layout.projectDirectory.dir("crack/plugins")
    // The Palace runtime, src/main/palace/NN-*.js, ships as one bytecode file compiled as the plugins
    // are, the resource crack-inject/palace.hbc of the patches file, where embedPalace finds it.
    palace = layout.projectDirectory.dir("src/main/palace")
    // The record of the last-known-good bundle is the resource crack-hot-updates/lkg.json of the
    // patches file, which the Pin last-known-good bundle patch reads when its option is empty.
    lastKnownGood = rootProject.layout.projectDirectory.file("crack/hot-updates/lkg.json")
    // The license the about plugin shows for Palace and the patches.
    license = rootProject.layout.projectDirectory.file("LICENSE")
}

dependencies {
    // The about plugin lists the libraries the Inject extension packs, and the patches file carries
    // its native libraries.
    "palaceExtensions"(project(":extensions:inject"))
}
