plugins {
    id("ru.vyarus.animalsniffer")
}

group = "crimera"

// Gradle orders smali's commit hashes as versions, so older transitive revisions can win.
val smaliRevision = libs.versions.smali.get()
configurations.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "com.github.MorpheApp.smali") useVersion(smaliRevision)
    }
}

patches {
    about {
        name = "X Enhanced"
        description = "Stock-first Morphe patch bundle for X (Twitter) 12.48–12.51 — 79 modular patches: instant scroll-ahead translation, Post Filter v3, media downloads, Mount/Clone, and in-app updater."
        source = "https://github.com/mjyoke1111/x-enhanced.git"
        author = "mjyoke1111 and Piko contributors"
        contact = "https://github.com/mjyoke1111/x-enhanced/issues"
        website = "https://github.com/mjyoke1111/x-enhanced"
        license = "GNU General Public License v3.0"
    }
}

dependencies {
    // Patch code runs inside Morphe Manager on the devices that can run the supported X builds,
    // whose oldest supported minSdkVersion is 29. The Gummy Bears signature describes that
    // runtime: Android 29 plus D8 backports.
    add("signature", "com.toasttab.android:gummy-bears-api-29:0.15.0@signature")

    compileOnly("com.github.REAndroid:ARSCLib:a28c6fb2a7")

    // Used by JsonGenerator.
    implementation(libs.gson)

    implementation(libs.morphe.patches.library)

    // Typed Dalvik emission (https://github.com/crimera/morphe-bytecode).
    implementation("crimera:morphe-bytecode:0.1.5")

    // Settings DSL and registry injection shared with the other piko patch sets.
    implementation(libs.piko.patches.library)

    testImplementation(kotlin("test"))
}

tasks {
    processResources {
        from(rootProject.file("NOTICE"))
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

    register<JavaExec>("lintNewxResolvers") {
        description = "Checks NewX resolvers for unsafe candidate selection and nullable fallthrough"
        group = "verification"

        dependsOn(classes)

        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.crimera.tools.lint.ResolverLinterKt")
        args(
            providers.gradleProperty("newxResolverSourceRoot").orElse(
                rootProject.projectDir.resolve("patches/src/main/kotlin/app/crimera/patches/newx").absolutePath,
            ).get(),
        )
        if (providers.gradleProperty("newxResolverLintReportOnly").isPresent) {
            args("--report-only")
        }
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
    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
