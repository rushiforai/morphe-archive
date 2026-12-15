import org.gradle.jvm.tasks.Jar

group = "app.yihome"
patches {
    about {
        name = "YI Home Patches"
        description = "Independent Android patches for YI Home: interface cleanup, dark mode, cloning and live-view improvements."
        source = "https://github.com/prat89/Yi-Home-Patches"
        author = "prat89"
        contact = "https://github.com/prat89/Yi-Home-Patches/issues"
        website = "https://github.com/prat89/Yi-Home-Patches"
        license = "GPLv3"
    }
}
val safeBouncyCastleVersion = libs.versions.bouncycastle.get()
configurations.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.bouncycastle") useVersion(safeBouncyCastleVersion)
    }
}
tasks.named<Jar>("jar") {
    archiveBaseName.set("patches")
    isReproducibleFileOrder = true
    manifest.attributes["Timestamp"] = providers.gradleProperty("bundleTimestampMillis").get()
    from(rootProject.file("LICENSE")) { into("META-INF") }
    from(rootProject.file("NOTICE")) { into("META-INF") }
}

/* Catalog generation follows Morphe's patch template. Gson is tooling-only. */
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")
dependencies {
    // Gson's Error Prone annotations are compile-time tooling, not required by the catalog generator.
    compileOnly("com.google.code.gson:gson:2.11.0") {
        isTransitive = false
    }
    patchListGeneratorClasspath("com.google.code.gson:gson:2.11.0") {
        isTransitive = false
    }
}
val patchBundle = tasks.named<Jar>("jar").flatMap { it.archiveFile }
tasks.register<JavaExec>("generatePatchesList") {
    description = "Generate Morphe patch catalog from the built bundle."
    group = "build"
    dependsOn("buildAndroid")
    workingDir(projectDir)
    classpath = project.extensions.getByType<org.gradle.api.tasks.SourceSetContainer>()["main"].runtimeClasspath + patchListGeneratorClasspath
    mainClass.set("util.PatchListGeneratorKt")
    argumentProviders.add(CommandLineArgumentProvider {
        listOf(patchBundle.get().asFile.absolutePath)
    })
}
tasks.named("publish") {
    dependsOn("generatePatchesList")
}
