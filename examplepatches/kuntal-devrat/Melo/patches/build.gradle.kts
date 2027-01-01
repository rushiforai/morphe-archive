plugins {
    id("ru.vyarus.animalsniffer")
}

group = "app.melo"

// Gradle orders smali's commit hashes as versions, so older transitive revisions can win.
val smaliRevision = libs.versions.smali.get()
configurations.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "com.github.MorpheApp.smali") useVersion(smaliRevision)
    }
}

patches {
    about {
        name = "Meloneko"
        description = "Instagram-only Morphe patches combining Piko, HushGram, and community PRs cleanly"
        source = "https://github.com/kuntal-devrat/Melo"
        author = "kuntal-devrat"
        contact = "https://github.com/kuntal-devrat/Melo/issues"
        website = "https://github.com/kuntal-devrat/Melo"
        license = "GNU General Public License v3.0"
    }
}

dependencies {
    add("signature", "com.toasttab.android:gummy-bears-api-29:0.15.0@signature")

    compileOnly("com.github.REAndroid:ARSCLib:a28c6fb2a7")

    // Used by JsonGenerator.
    implementation(libs.gson)

    implementation(libs.morphe.patches.library)

    // Settings helpers, addResourcesPatch, and ExtensionDescriptorLinter.
    implementation(libs.piko.patches.library)

    testImplementation(kotlin("test"))
}

tasks {
    processResources {
        from(rootProject.file("NOTICE"))
        from(rootProject.file("extensions/instagram/src/main/java/app/morphe/extension/instagram/theme/mcu/LICENSE")) {
            into("licenses/material-color-utilities")
        }
    }

    matching { it.name == "check" || it.name == "buildAndroid" || it.name == "jar" }.configureEach {
        dependsOn("animalsnifferMain")
    }

    register<JavaExec>("checkStringResources") {
        description = "Checks resource strings for invalid formatting"

        dependsOn(compileKotlin)

        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.morphe.util.resource.CheckStringKt")
    }

    register<JavaExec>("checkExtensionDescriptors") {
        description = "Checks patch-side extension descriptors against the built extension dex files"
        group = "verification"

        dependsOn(classes)

        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.crimera.tools.lint.ExtensionDescriptorLinterKt")
        args(
            "--extensions=${layout.buildDirectory.dir("resources/main/extensions").get().asFile.absolutePath}",
            "--sources=${projectDir.resolve("src/main/kotlin").absolutePath}",
        )
        if (providers.gradleProperty("extensionDescriptorReportOnly").isPresent) {
            args("--report-only")
        }
    }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.morphe.util.PatchListGeneratorKt")
    }
}
