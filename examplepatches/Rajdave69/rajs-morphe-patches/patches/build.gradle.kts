group = "com.community.canon"

patches {
    // TODO: Update this section with your project details.
    about {
        name = "Raj's Patches"
        description = "Patches for Canon Connect and Track it"
        source = "git@github.com:RajDave69/rajs-morphe-patches.git"
        author = "Raj Dave"
        contact = "na"
        website = "rajtech.me"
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
