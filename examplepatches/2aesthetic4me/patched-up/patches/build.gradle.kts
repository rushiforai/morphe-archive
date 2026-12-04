group = "app.docbt.patched_up"

patches {
    about {
        name = "Patched-Up (Filter)"
        description = "Fork of docbt/patched-up adding the Kleinanzeigen \"Filter Notifications\" patch."
        source = "https://github.com/2aesthetic4me/patched-up"
        author = "docbt, 2aesthetic4me"
        contact = "https://github.com/2aesthetic4me/patched-up/issues"
        website = "https://github.com/2aesthetic4me/patched-up"
        license = "GPLv3"
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
    }
}

dependencies {
    // Used by JsonGenerator.
    implementation(libs.gson)

    testImplementation(kotlin("test"))
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.morphe.util.PatchListGeneratorKt")
    }
    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs = listOf("-Xcontext-receivers")
    }
}
