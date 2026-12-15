// Auto-increment the patch version (1.0.1 -> 1.0.2) every time the Android bundle is built
// locally. Skipped on CI: there semantic-release owns the version number.
if (System.getenv("CI") == null && gradle.startParameter.taskNames.any { it.endsWith("buildAndroid") }) {
    val propsFile = rootProject.file("gradle.properties")
    val lines = propsFile.readLines()
    val current = lines.firstOrNull { it.trim().startsWith("version") }
        ?.substringAfter("=")?.trim() ?: "1.0.0"
    val parts = current.split(".").toMutableList()
    parts[parts.lastIndex] = ((parts.last().toIntOrNull() ?: 0) + 1).toString()
    val next = parts.joinToString(".")
    propsFile.writeText(lines.joinToString("\n") {
        if (it.trim().startsWith("version")) "version = $next" else it
    } + "\n")
    project.version = next
    rootProject.version = next
    println("Way2News patches: version $current -> $next")
}
group = "app.pardhu23"

patches {
    // TODO: Update this section with your project details.
    about {
        name = "Way2News Patches"
        description = "Patches for Way2News: ad blocking and analytics removal"
        source = "https://github.com/pardhu23/morphe-patches"
        author = "pardhu23"
        contact = "na"
        website = "https://github.com/pardhu23/morphe-patches"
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
