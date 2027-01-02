group = "io.github.kelsios"

patches {
    about {
        name = "Tidal Artist Fix"
        description = "Cleans up TIDAL's mixed-up artist pages."
        source = "https://github.com/Kelsios/tidal-artist-fix.git"
        author = "Kelsios"
        contact = "na"
        website = "https://github.com/Kelsios/tidal-artist-fix"
        license = "GPLv3"
    }
}

dependencies {
    testImplementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.gson)
    testImplementation(libs.okhttp)
}

tasks.register<JavaExec>("generatePatchesList") {
    group = "distribution"
    description = "Generates patches-list.json from the compiled .mpp patch bundle"
    dependsOn("buildAndroid", "testClasses")

    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("io.github.kelsios.util.PatchListGeneratorKt")

    val jarTask = tasks.named<org.gradle.jvm.tasks.Jar>("jar")
    args(
        jarTask.get().archiveFile.get().asFile.absolutePath,
        rootProject.file("patches-list.json").absolutePath,
        project.version.toString(),
    )
}

tasks.register<JavaExec>("verifyArtistFix") {
    group = "verification"
    description = "Unit tests for finding out who is who, for the rewritten pages and for exported choices"
    dependsOn(":extensions:artistfix:compileReleaseJavaWithJavac", "testClasses")

    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("io.github.kelsios.artistfix.VerifyArtistFixKt")

    args(
        rootProject.file("extensions/artistfix/build/intermediates/javac/release/compileReleaseJavaWithJavac/classes").absolutePath,
    )
}
