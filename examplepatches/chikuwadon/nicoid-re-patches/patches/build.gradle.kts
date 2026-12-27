import java.util.zip.ZipFile
import java.io.File
import javax.inject.Inject
import org.gradle.api.file.FileSystemOperations
import org.gradle.process.ExecOperations

group = "app.nicoid"

repositories {
    mavenCentral()
    maven { url = uri("https://jitpack.io") }
    google()
    maven {
        name = "GitHubPackages"
        url = uri("https://maven.pkg.github.com/MorpheApp/registry")
        credentials {
            username = providers.gradleProperty("gpr.user").orNull ?: System.getenv("GITHUB_ACTOR")
            password = providers.gradleProperty("gpr.key").orNull ?: System.getenv("GITHUB_TOKEN")
        }
    }
}

patches {
    // TODO: Update this section with your project details.
    about {
        name = "nicoid Re Patches"
        description = "nicoid Re 6.49 modernization patches"
        source = "https://github.com/chikuwadon/nicoid-re-patches"
        author = "chikuwadon"
        contact = "na"
        website = "na"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")
val nicoidD8 = configurations.create("nicoidD8")
val nicoidSmali = configurations.create("nicoidSmali")
val nicoidBaksmali = configurations.create("nicoidBaksmali")
val nicoidTestJson = configurations.create("nicoidTestJson")

dependencies {
    add(nicoidTestJson.name, "org.json:json:20261213")
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
    add(nicoidD8.name, "com.android.tools:r8:9.6.3")
    add(nicoidSmali.name, "com.android.tools.smali:smali:3.0.10")
    add(nicoidBaksmali.name, "com.android.tools.smali:smali-baksmali:3.0.10")

    // Scope compatible upgrades to the explicitly owned host tools and compile-only
    // Gson API annotations. Do not alter Morphe Patcher's supplied runtime graph.
    constraints {
        add(nicoidSmali.name, "org.antlr:ST4:4.3.4")
        add(nicoidBaksmali.name, "org.antlr:ST4:4.3.4")
        add(nicoidSmali.name, "com.google.errorprone:error_prone_annotations:2.54.0")
        add(nicoidBaksmali.name, "com.google.errorprone:error_prone_annotations:2.54.0")
        add("compileOnly", "com.google.errorprone:error_prone_annotations:2.54.0")
        add(patchListGeneratorClasspath.name, "com.google.errorprone:error_prone_annotations:2.54.0")
    }
}

val androidJar = providers.provider {
    val sdk = System.getenv("ANDROID_HOME") ?: System.getenv("ANDROID_SDK_ROOT")
        ?: error("Android SDK was not found")
    val platforms = file("$sdk/platforms").listFiles { f -> f.isDirectory && f.name.startsWith("android-") }
        ?.sortedByDescending { it.name.removePrefix("android-").toIntOrNull() ?: 0 }.orEmpty()
    platforms.firstOrNull()?.resolve("android.jar")?.takeIf { it.isFile }
        ?: error("Android SDK platform android.jar was not found")
}
val useCumulativePayload = true
run {
    tasks.named<JavaCompile>("compileJava") {
        options.release.set(11)
    }
    val auditWorkspace = rootProject.file(providers.gradleProperty("nicoidAuditWorkspace").orElse("build/nicoid-v230-inputs").get())
    val auditSources = rootProject.file(providers.gradleProperty("nicoidAuditSources").orElse("porting/revisions/v2.3.0-release").get())
    val cumulativeResources = layout.buildDirectory.dir("nicoid/cumulative-resources")
    val prepareCumulativeSmali = tasks.register<Exec>("prepareCumulativeSmali") {
        inputs.file(auditSources.resolve("tools/ci-inputs.json"))
        inputs.file(auditSources.resolve("tools/prepare_ci.py"))
        outputs.dir(auditWorkspace.resolve("smali"))
        commandLine("python3", auditSources.resolve("tools/prepare_ci.py"), auditWorkspace, "--smali-only")
    }
    val stageCumulativePayload = tasks.register<Exec>("stageCumulativePayload") {
        dependsOn(prepareCumulativeSmali)
        inputs.property("patchVersion", project.version.toString())
        val script = auditSources.resolve("gradle/stage.sh")
        inputs.files(script, auditSources.resolve("tools/stage.py"), auditSources.resolve("tools/repair_cast_entrypoints.py"),
            auditSources.resolve("tools/ambient_pacing232.py"),
            auditSources.resolve("tools/cast_optimize232.py"),
            auditSources.resolve("cumulative-smali.zip"), auditSources.resolve("resource-input.zip"))
        inputs.dir(auditWorkspace.resolve("smali")); inputs.dir(auditSources.resolve("cast-payload")); inputs.dir(auditSources.resolve("cast-notices"))
        if (project.version.toString() in setOf("2.3.2", "2.4.0")) {
            // Prepared MPP is a verified input, not the output of this resource-stage task.
            inputs.file(layout.buildDirectory.file("libs/patches-${project.version}.mpp"))
            outputs.upToDateWhen { false }
        }
        if (project.version.toString() in setOf("2.3.3-dev.11", "2.3.3-dev.12", "2.3.3-dev.13", "2.3.3-dev.14", "2.3.3-dev.15", "2.3.3-dev.16", "2.3.3-dev.17", "2.3.3-dev.18", "2.3.3-dev.19", "2.3.3-dev.20", "2.3.3-dev.21", "2.3.3-dev.22", "2.3.3-dev.23", "2.3.3-dev.24", "2.3.3-dev.25", "2.3.3-dev.26", "2.3.3-dev.27", "2.3.3-dev.28", "2.3.3-dev.29", "2.3.3-dev.30", "2.3.3-dev.31", "2.3.3-dev.32", "2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) {
            inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.1"))
            inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.2"))
            inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.3"))
            inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.4"))
            inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.5"))
            inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.6"))
            inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.7"))
            inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.8"))
            inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.9"))
            inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.10"))
            inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.11"))
            if (project.version.toString() in setOf("2.3.3-dev.15", "2.3.3-dev.16", "2.3.3-dev.17", "2.3.3-dev.18", "2.3.3-dev.19", "2.3.3-dev.20", "2.3.3-dev.21", "2.3.3-dev.22", "2.3.3-dev.23", "2.3.3-dev.24", "2.3.3-dev.25", "2.3.3-dev.26", "2.3.3-dev.27", "2.3.3-dev.28", "2.3.3-dev.29", "2.3.3-dev.30", "2.3.3-dev.31", "2.3.3-dev.32", "2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.15"))
            if (project.version.toString() in setOf("2.3.3-dev.16", "2.3.3-dev.17", "2.3.3-dev.18", "2.3.3-dev.19", "2.3.3-dev.20", "2.3.3-dev.21", "2.3.3-dev.22", "2.3.3-dev.23", "2.3.3-dev.24", "2.3.3-dev.25", "2.3.3-dev.26", "2.3.3-dev.27", "2.3.3-dev.28", "2.3.3-dev.29", "2.3.3-dev.30", "2.3.3-dev.31", "2.3.3-dev.32", "2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.16"))
            if (project.version.toString() in setOf("2.3.3-dev.17", "2.3.3-dev.18", "2.3.3-dev.19", "2.3.3-dev.20", "2.3.3-dev.21", "2.3.3-dev.22", "2.3.3-dev.23", "2.3.3-dev.24", "2.3.3-dev.25", "2.3.3-dev.26", "2.3.3-dev.27", "2.3.3-dev.28", "2.3.3-dev.29", "2.3.3-dev.30", "2.3.3-dev.31", "2.3.3-dev.32", "2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.17"))
            if (project.version.toString() in setOf("2.3.3-dev.18", "2.3.3-dev.19", "2.3.3-dev.20", "2.3.3-dev.21", "2.3.3-dev.22", "2.3.3-dev.23", "2.3.3-dev.24", "2.3.3-dev.25", "2.3.3-dev.26", "2.3.3-dev.27", "2.3.3-dev.28", "2.3.3-dev.29", "2.3.3-dev.30", "2.3.3-dev.31", "2.3.3-dev.32", "2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.18"))
            if (project.version.toString() in setOf("2.3.3-dev.19", "2.3.3-dev.20", "2.3.3-dev.21", "2.3.3-dev.22", "2.3.3-dev.23", "2.3.3-dev.24", "2.3.3-dev.25", "2.3.3-dev.26", "2.3.3-dev.27", "2.3.3-dev.28", "2.3.3-dev.29", "2.3.3-dev.30", "2.3.3-dev.31", "2.3.3-dev.32", "2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.19"))
            if (project.version.toString() in setOf("2.3.3-dev.20", "2.3.3-dev.21", "2.3.3-dev.22", "2.3.3-dev.23", "2.3.3-dev.24", "2.3.3-dev.25", "2.3.3-dev.26", "2.3.3-dev.27", "2.3.3-dev.28", "2.3.3-dev.29", "2.3.3-dev.30", "2.3.3-dev.31", "2.3.3-dev.32", "2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.20"))
            if (project.version.toString() in setOf("2.3.3-dev.21", "2.3.3-dev.22", "2.3.3-dev.23", "2.3.3-dev.24", "2.3.3-dev.25", "2.3.3-dev.26", "2.3.3-dev.27", "2.3.3-dev.28", "2.3.3-dev.29", "2.3.3-dev.30", "2.3.3-dev.31", "2.3.3-dev.32", "2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.21"))
            if (project.version.toString() in setOf("2.3.3-dev.22", "2.3.3-dev.23", "2.3.3-dev.24", "2.3.3-dev.25", "2.3.3-dev.26", "2.3.3-dev.27", "2.3.3-dev.28", "2.3.3-dev.29", "2.3.3-dev.30", "2.3.3-dev.31", "2.3.3-dev.32", "2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.22"))
            if (project.version.toString() in setOf("2.3.3-dev.23", "2.3.3-dev.24", "2.3.3-dev.25", "2.3.3-dev.26", "2.3.3-dev.27", "2.3.3-dev.28", "2.3.3-dev.29", "2.3.3-dev.30", "2.3.3-dev.31", "2.3.3-dev.32", "2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.23"))
            if (project.version.toString() in setOf("2.3.3-dev.24", "2.3.3-dev.25", "2.3.3-dev.26", "2.3.3-dev.27", "2.3.3-dev.28", "2.3.3-dev.29", "2.3.3-dev.30", "2.3.3-dev.31", "2.3.3-dev.32", "2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.24"))
            if (project.version.toString() in setOf("2.3.3-dev.25", "2.3.3-dev.26", "2.3.3-dev.27", "2.3.3-dev.28", "2.3.3-dev.29", "2.3.3-dev.30", "2.3.3-dev.31", "2.3.3-dev.32", "2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.25"))
            if (project.version.toString() in setOf("2.3.3-dev.26", "2.3.3-dev.27", "2.3.3-dev.28", "2.3.3-dev.29", "2.3.3-dev.30", "2.3.3-dev.31", "2.3.3-dev.32", "2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) {
                inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.26"))
                inputs.file(rootProject.file(".github/scripts/audit_predictive_back.py"))
                if (project.version.toString() in setOf("2.3.3-dev.27", "2.3.3-dev.28", "2.3.3-dev.29", "2.3.3-dev.30", "2.3.3-dev.31", "2.3.3-dev.32", "2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.27"))
                if (project.version.toString() in setOf("2.3.3-dev.28", "2.3.3-dev.29", "2.3.3-dev.30", "2.3.3-dev.31", "2.3.3-dev.32", "2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.28"))
                if (project.version.toString() in setOf("2.3.3-dev.29", "2.3.3-dev.30", "2.3.3-dev.31", "2.3.3-dev.32", "2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.29"))
                if (project.version.toString() in setOf("2.3.3-dev.30", "2.3.3-dev.31", "2.3.3-dev.32", "2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.30"))
                if (project.version.toString() in setOf("2.3.3-dev.31", "2.3.3-dev.32", "2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.31"))
                if (project.version.toString() in setOf("2.3.3-dev.32", "2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.32"))
                if (project.version.toString() in setOf("2.3.3-dev.33", "2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.33"))
                if (project.version.toString() in setOf("2.3.3-dev.34", "2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.34"))
                if (project.version.toString() in setOf("2.3.3-dev.35", "2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.35"))
                if (project.version.toString() in setOf("2.3.3-dev.36", "2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.36"))
                if (project.version.toString() in setOf("2.3.3-dev.37", "2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.37"))
                if (project.version.toString() in setOf("2.3.3-dev.38", "2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.38"))
                if (project.version.toString() in setOf("2.3.3-dev.39", "2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.39"))
                if (project.version.toString() in setOf("2.3.3-dev.40", "2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.40"))
                if (project.version.toString() in setOf("2.3.3-dev.41", "2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.41"))
                if (project.version.toString() in setOf("2.3.3-dev.42", "2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.42"))
                if (project.version.toString() in setOf("2.3.3-dev.43", "2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.43"))
                if (project.version.toString() in setOf("2.3.3-dev.44", "2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.44"))
                if (project.version.toString() in setOf("2.3.3-dev.45", "2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.45"))
                if (project.version.toString() in setOf("2.3.3-dev.46", "2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.46"))
                if (project.version.toString() in setOf("2.3.3-dev.47", "2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.47"))
                if (project.version.toString() in setOf("2.3.3-dev.48", "2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.48"))
                if (project.version.toString() in setOf("2.3.3-dev.49", "2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.49"))
                if (project.version.toString() in setOf("2.3.3-dev.50", "2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.50"))
                if (project.version.toString() in setOf("2.3.3-dev.51", "2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.51"))
                if (project.version.toString() in setOf("2.3.3-dev.52", "2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.52"))
                if (project.version.toString() in setOf("2.3.3-dev.53", "2.4.0-rc.1")) inputs.dir(rootProject.file("porting/revisions/v2.3.3-dev.53"))
                if (project.version.toString() == "2.4.0-rc.1") inputs.dir(rootProject.file("porting/revisions/v2.4.0-rc.1"))
            }
            outputs.upToDateWhen { false }
        }
        outputs.dir(cumulativeResources)
        commandLine("bash", script, auditSources, cumulativeResources.get().asFile, auditWorkspace, project.version.toString())
    }
    sourceSets["main"].resources.setSrcDirs(listOf(cumulativeResources))
    tasks.matching { it.name == "sourcesJar" }.configureEach { dependsOn(stageCumulativePayload) }
    tasks.named<org.gradle.language.jvm.tasks.ProcessResources>("processResources") {
        dependsOn(stageCumulativePayload)
        exclude("extension.mpe", "extensions/extension.mpe")
    }
    afterEvaluate {
        tasks.named<Jar>("jar") {
            manifest.attributes("Patcher-Version" to "2.5.0")
        }
    }
}

val verifyHelperOwnership = tasks.register<Exec>("verifyHelperOwnership") {
    dependsOn("generateNicoidVersion")
    inputs.dir(rootProject.file("extensions/extension/src/main/java/e/e/a"))
    inputs.dir(rootProject.file("porting/helpers-smali/e/e/a"))
    inputs.file(rootProject.file("porting/helper-ownership.json"))
    inputs.file(rootProject.file("porting/helpers-1.10.0.zip"))
    inputs.file(rootProject.file("porting/tests/VerifyCanonicalHelpers.py"))
    workingDir(rootProject.projectDir)
    commandLine("python3", rootProject.file("porting/tests/VerifyCanonicalHelpers.py").absolutePath)
}
val modernShortsSource = rootProject.file("extensions/extension/src/main/java/e/e/a/ModernShorts.java")
val generateNicoidVersion = tasks.register("generateNicoidVersion") {
    onlyIf { !useCumulativePayload }
    val patchVersion = providers.gradleProperty("version").orElse(project.version.toString())
    inputs.property("patchVersion", patchVersion)
    outputs.file(modernShortsSource)
    doLast {
        val version = patchVersion.get()
        val source = modernShortsSource.readText(Charsets.UTF_8)
        val marker = Regex("    private static final String PATCH_VERSION = \"[^\"]*\";")
        check(marker.containsMatchIn(source)) { "Patch version marker is missing from ModernShorts.java" }
        modernShortsSource.writeText(marker.replace(source, "    private static final String PATCH_VERSION = \"v$version @chikuwadon\";"), Charsets.UTF_8)
    }
}
val compileNicoidHelpers = tasks.register<JavaCompile>("compileNicoidHelpers") {
    dependsOn(generateNicoidVersion, verifyHelperOwnership)
    source(fileTree(rootProject.file("extensions/extension/src/main/java")) { include("**/*.java") })
    classpath = files(androidJar)
    destinationDirectory.set(layout.buildDirectory.dir("nicoid/helper-classes"))
    options.encoding = "UTF-8"
    options.release.set(8)
}
val nicoidHelpersJar = tasks.register<Jar>("nicoidHelpersJar") {
    dependsOn(compileNicoidHelpers)
    archiveFileName.set("nicoid-helpers.jar")
    destinationDirectory.set(layout.buildDirectory.dir("nicoid"))
    from(compileNicoidHelpers.flatMap { it.destinationDirectory })
}
val nicoidHelpersDex = tasks.register<JavaExec>("nicoidHelpersDex") {
    dependsOn(nicoidHelpersJar)
    classpath = nicoidD8
    mainClass.set("com.android.tools.r8.D8")
    val output = layout.buildDirectory.dir("nicoid/helper-dex")
    doFirst {
        output.get().asFile.deleteRecursively()
        check(output.get().asFile.mkdirs()) { "Could not create D8 output directory" }
    }
    args("--min-api", "21", "--lib", androidJar.get().absolutePath,
        "--lib", System.getProperty("java.home"), "--output", output.get().asFile.absolutePath,
        nicoidHelpersJar.get().archiveFile.get().asFile.absolutePath)
}
val prepareNicoidSmali = tasks.register("prepareNicoidSmali") {
    val staged = layout.buildDirectory.dir("nicoid/override-smali")
    val snapshot = rootProject.file("porting/helpers-1.10.0.zip")
    val ownershipFile = rootProject.file("porting/helper-ownership.json")
    val patchVersion = providers.gradleProperty("version").orElse(project.version.toString())
    inputs.file(snapshot)
    inputs.file(ownershipFile)
    inputs.property("patchVersion", patchVersion)
    outputs.dir(staged)
    doLast {
        val version = patchVersion.get()
        staged.get().asFile.deleteRecursively()
        // Canonical implementation recovered from the validated development bundle.
        val ownership = groovy.json.JsonSlurper().parse(ownershipFile) as Map<*, *>
        val javaFamilies = ownership.filterValues { (it as Map<*, *>)["owner"] == "java" }.keys.map { it.toString() }.toSet()
        ZipFile(snapshot).use { archive ->
            archive.entries().asSequence().filter {
                !it.isDirectory && it.name.endsWith(".smali") && it.name.substringAfterLast('/').substringBefore('$').removeSuffix(".smali") !in javaFamilies
            }.forEach { entry ->
                val target = staged.get().asFile.resolve(entry.name)
                check(target.canonicalPath.startsWith(staged.get().asFile.canonicalPath + File.separator))
                target.parentFile.mkdirs()
                target.writeText(archive.getInputStream(entry).bufferedReader(Charsets.UTF_8).use { it.readText() }
                    .replace("@NICOID_PATCH_VERSION@", version), Charsets.UTF_8)
            }
        }
    }
}
val assembleNicoidSmali = tasks.register<JavaExec>("assembleNicoidSmali") {
    dependsOn(prepareNicoidSmali)
    classpath = nicoidSmali
    mainClass.set("com.android.tools.smali.smali.Main")
    val output = layout.buildDirectory.file("nicoid/overrides.dex")
    inputs.dir(layout.buildDirectory.dir("nicoid/override-smali"))
    outputs.file(output)
    doFirst { output.get().asFile.parentFile.mkdirs() }
    args("assemble", "--api", "35", "--output", output.get().asFile.absolutePath,
        layout.buildDirectory.dir("nicoid/override-smali").get().asFile.absolutePath)
}

val compileNicoidDexMerger = tasks.register<JavaCompile>("compileNicoidDexMerger") {
    source(file("src/buildHelpers/java/NicoidDexMerger.java"))
    classpath = sourceSets["main"].compileClasspath
    destinationDirectory.set(layout.buildDirectory.dir("nicoid/dex-merger-classes"))
    options.encoding = "UTF-8"
    options.release.set(8)
}
val mergeNicoidHelpersDex = tasks.register<JavaExec>("mergeNicoidHelpersDex") {
    dependsOn(nicoidHelpersDex, compileNicoidDexMerger, assembleNicoidSmali)
    classpath = files(compileNicoidDexMerger.flatMap { it.destinationDirectory }) + sourceSets["main"].compileClasspath
    mainClass.set("app.nicoid.patches.NicoidDexMerger")
    val generated = layout.buildDirectory.file("nicoid/helper-dex/classes.dex")
    val original = rootProject.file("patches/src/main/resources/nicoid/helpers.mpe")
    val compatibility = rootProject.file("porting/compat/validated.zip")
    inputs.file(compatibility)
    val output = layout.buildDirectory.file("nicoid/merged-helper-dex/classes.dex")
    doFirst {
        output.get().asFile.parentFile.mkdirs()
        output.get().asFile.delete()
    }
    args(generated.get().asFile.absolutePath, original.absolutePath,
        layout.buildDirectory.file("nicoid/overrides.dex").get().asFile.absolutePath,
        compatibility.absolutePath, output.get().asFile.absolutePath)
}
val compileDialogVerification = tasks.register<JavaCompile>("compileDialogVerification") {
    source(rootProject.file("porting/tests/VerifyDialogArguments.java"), rootProject.file("porting/tests/VerifyListClickRouting.java"), rootProject.file("porting/tests/VerifyPopupCallbacks.java"))
    classpath = sourceSets["main"].compileClasspath
    destinationDirectory.set(layout.buildDirectory.dir("nicoid/dialog-verification-classes"))
    options.release.set(8)
}
val verifyDialogArguments = tasks.register<JavaExec>("verifyDialogArguments") {
    dependsOn(mergeNicoidHelpersDex, compileDialogVerification)
    classpath = files(compileDialogVerification.flatMap { it.destinationDirectory }) + sourceSets["main"].compileClasspath
    mainClass.set("VerifyDialogArguments")
    args(layout.buildDirectory.file("nicoid/merged-helper-dex/classes.dex").get().asFile.absolutePath,
        androidJar.get().absolutePath)
}
val verifyListClickRouting = tasks.register<JavaExec>("verifyListClickRouting") {
    dependsOn(mergeNicoidHelpersDex, compileDialogVerification)
    classpath = files(compileDialogVerification.flatMap { it.destinationDirectory }) + sourceSets["main"].compileClasspath
    mainClass.set("VerifyListClickRouting")
    args(layout.buildDirectory.file("nicoid/merged-helper-dex/classes.dex").get().asFile.absolutePath)
}
val verifyPopupCallbacks = tasks.register<JavaExec>("verifyPopupCallbacks") {
    dependsOn(mergeNicoidHelpersDex, compileDialogVerification)
    classpath = files(compileDialogVerification.flatMap { it.destinationDirectory }) + sourceSets["main"].compileClasspath
    mainClass.set("VerifyPopupCallbacks")
    args(layout.buildDirectory.file("nicoid/merged-helper-dex/classes.dex").get().asFile.absolutePath)
}
val compileMaintenanceVerification = tasks.register<JavaCompile>("compileMaintenanceVerification") {
    source(rootProject.file("porting/tests/VerifyInvocationContracts.java"), rootProject.file("porting/tests/VerifyMaintenancePayload.java"), rootProject.file("porting/tests/VerifyIssueSettingsPayload.java"))
    classpath = sourceSets["main"].compileClasspath
    destinationDirectory.set(layout.buildDirectory.dir("nicoid/maintenance-verification-classes"))
    options.release.set(8)
}
val verifyMaintenancePayload = tasks.register<JavaExec>("verifyMaintenancePayload") {
    dependsOn(mergeNicoidHelpersDex, compileMaintenanceVerification)
    classpath = files(compileMaintenanceVerification.flatMap { it.destinationDirectory }) + sourceSets["main"].compileClasspath
    mainClass.set("VerifyMaintenancePayload")
    args(layout.buildDirectory.file("nicoid/merged-helper-dex/classes.dex").get().asFile.absolutePath)
}
val verifyExplicitQueues = tasks.register<JavaExec>("verifyExplicitQueues") {
    dependsOn(compileMaintenanceVerification)
    classpath = files(compileMaintenanceVerification.flatMap { it.destinationDirectory }) + sourceSets["main"].compileClasspath
    mainClass.set("VerifyIssueSettingsPayload")
    args(rootProject.file("patches/src/main/resources/nicoid/method-delta.dex").absolutePath)
}
val verifyInvocationContracts = tasks.register<JavaExec>("verifyInvocationContracts") {
    dependsOn(mergeNicoidHelpersDex, compileMaintenanceVerification)
    classpath = files(compileMaintenanceVerification.flatMap { it.destinationDirectory }) + sourceSets["main"].compileClasspath
    mainClass.set("VerifyInvocationContracts")
    args(layout.buildDirectory.file("nicoid/merged-helper-dex/classes.dex").get().asFile.absolutePath,
        rootProject.file("patches/src/main/resources/nicoid/method-delta.dex").absolutePath)
}
val compileSettingsIntegrityTests = tasks.register<JavaCompile>("compileSettingsIntegrityTests") {
    dependsOn(compileNicoidHelpers)
    source(fileTree(rootProject.file("porting/tests/settings-integrity-fixtures")) { include("**/*.java") }, rootProject.file("porting/tests/HistorySortRulesTest.java"))
    classpath = files(compileNicoidHelpers.flatMap { it.destinationDirectory }, androidJar) + nicoidTestJson
    destinationDirectory.set(layout.buildDirectory.dir("nicoid/settings-integrity-tests"))
    options.encoding = "UTF-8"
    options.release.set(8)
}
val verifySettingsIntegrity = tasks.register<JavaExec>("verifySettingsIntegrity") {
    dependsOn(compileSettingsIntegrityTests)
    classpath = files(compileSettingsIntegrityTests.flatMap { it.destinationDirectory }, compileNicoidHelpers.flatMap { it.destinationDirectory }, androidJar)
    mainClass.set("e.e.a.SettingsIntegrityTest")
}
val verifySeriesQueue = tasks.register<JavaExec>("verifySeriesQueue") {
    dependsOn(compileSettingsIntegrityTests)
    classpath = files(compileSettingsIntegrityTests.flatMap { it.destinationDirectory }, compileNicoidHelpers.flatMap { it.destinationDirectory }, androidJar)
    mainClass.set("e.e.a.SeriesQueueTest")
}
val compileCacheModeTests = tasks.register<JavaCompile>("compileCacheModeTests") {
    dependsOn(compileNicoidHelpers)
    source(fileTree(rootProject.file("porting/tests/cache-mode-fixtures")) { include("**/*.java") })
    classpath = files(compileNicoidHelpers.flatMap { it.destinationDirectory }, androidJar)
    destinationDirectory.set(layout.buildDirectory.dir("nicoid/cache-mode-tests"))
    options.encoding = "UTF-8"
    options.release.set(8)
}
abstract class CacheModeExec : JavaExec() {
    @get:Inject
    abstract val fileSystem: FileSystemOperations
}

val verifyCacheMode = tasks.register<CacheModeExec>("verifyCacheMode") {
    dependsOn(compileCacheModeTests)
    classpath = files(compileCacheModeTests.flatMap { it.destinationDirectory }, compileNicoidHelpers.flatMap { it.destinationDirectory }) + nicoidTestJson + files(androidJar)
    mainClass.set("e.e.a.CacheModeTest")
    val directory = layout.buildDirectory.dir("nicoid/cache-mode-test-files")
    val files = fileSystem
    doFirst {
        files.delete { delete(directory) }
        directory.get().asFile.mkdirs()
    }
    args(directory.get().asFile.absolutePath)
}
val verifyPlaybackMenu = tasks.register<JavaExec>("verifyPlaybackMenu") {
    dependsOn(compileSettingsIntegrityTests)
    classpath = files(compileSettingsIntegrityTests.flatMap { it.destinationDirectory }, compileNicoidHelpers.flatMap { it.destinationDirectory }) + nicoidTestJson + files(androidJar)
    mainClass.set("e.e.a.MenuPlacementTest")
}
val verifyHistorySortOptions = tasks.register<JavaExec>("verifyHistorySortOptions") {
    dependsOn(compileSettingsIntegrityTests)
    classpath = files(compileSettingsIntegrityTests.flatMap { it.destinationDirectory }, compileNicoidHelpers.flatMap { it.destinationDirectory }) + nicoidTestJson + files(androidJar)
    mainClass.set("e.e.a.HistorySortOptionsTest")
}
val verifyOtherSettingsOrder = tasks.register<JavaExec>("verifyOtherSettingsOrder") {
    dependsOn(compileSettingsIntegrityTests)
    classpath = files(compileSettingsIntegrityTests.flatMap { it.destinationDirectory }, compileNicoidHelpers.flatMap { it.destinationDirectory }, androidJar)
    mainClass.set("e.e.a.OtherSettingsOrderTest")
}
val verifyCrashDiagnostics = tasks.register<JavaExec>("verifyCrashDiagnostics") {
    dependsOn(compileSettingsIntegrityTests)
    classpath = files(compileSettingsIntegrityTests.flatMap { it.destinationDirectory }, compileNicoidHelpers.flatMap { it.destinationDirectory }, androidJar)
    mainClass.set("e.e.a.CrashDiagnosticsTest")
}
val verifyHistoryMetadata = tasks.register<JavaExec>("verifyHistoryMetadata") {
    dependsOn(compileSettingsIntegrityTests)
    classpath = files(compileSettingsIntegrityTests.flatMap { it.destinationDirectory }, compileNicoidHelpers.flatMap { it.destinationDirectory }) + nicoidTestJson + files(androidJar)
    mainClass.set("e.e.a.HistoryMetadataTest")
}
val verifyHistorySort = tasks.register<JavaExec>("verifyHistorySort") {
    dependsOn(compileSettingsIntegrityTests)
    classpath = files(compileSettingsIntegrityTests.flatMap { it.destinationDirectory }, compileNicoidHelpers.flatMap { it.destinationDirectory })
    mainClass.set("e.e.a.HistorySortRulesTest")
}
// v1.10.2 canonical release payload overlay: compile the source helper from
// editable Java, disassemble it to smali and assemble it with a COPY of the
// recovered v1.10.1 payload. No published source files are modified.
val dev111Sources = rootProject.file("porting/revisions/v1.11.1/java")
val compileDev111 = tasks.register<JavaCompile>("compileDev111") {
    source(fileTree(dev111Sources) { include("**/*.java") })
    classpath = files(androidJar)
    destinationDirectory.set(layout.buildDirectory.dir("nicoid/dev111/classes"))
    options.encoding = "UTF-8"
    options.release.set(8)
}
val dev111Jar = tasks.register<Jar>("dev111Jar") {
    dependsOn(compileDev111)
    archiveFileName.set("nicoid-dev111.jar")
    destinationDirectory.set(layout.buildDirectory.dir("nicoid/dev111"))
    from(compileDev111.flatMap { it.destinationDirectory })
}
val dev111Dex = tasks.register<JavaExec>("dev111Dex") {
    dependsOn(dev111Jar)
    classpath = nicoidD8
    mainClass.set("com.android.tools.r8.D8")
    val output = layout.buildDirectory.dir("nicoid/dev111/dex")
    doFirst {
        output.get().asFile.deleteRecursively()
        check(output.get().asFile.mkdirs()) { "Cannot create development dex directory" }
    }
    args("--min-api", "21", "--lib", androidJar.get().absolutePath,
        "--lib", System.getProperty("java.home"), "--output", output.get().asFile.absolutePath,
        dev111Jar.get().archiveFile.get().asFile.absolutePath)
}
val dev111Smali = tasks.register<JavaExec>("dev111Smali") {
    dependsOn(dev111Dex)
    classpath = nicoidBaksmali
    mainClass.set("com.android.tools.smali.baksmali.Main")
    val output = layout.buildDirectory.dir("nicoid/dev111/smali")
    doFirst {
        output.get().asFile.deleteRecursively()
        check(output.get().asFile.mkdirs()) { "Cannot create development smali directory" }
    }
    args("disassemble", layout.buildDirectory.file("nicoid/dev111/dex/classes.dex").get().asFile.absolutePath,
        "--output", output.get().asFile.absolutePath)
}
val prepareNicoidHelpers = tasks.register<Exec>("prepareNicoidHelpers") {
    // Keep the verified v2.0.0 live payload once it is committed by the release workflow.
    // Never replace it with the earlier 1.11.1-only overlay on subsequent Gradle builds.
    onlyIf { !useCumulativePayload && project.version.toString() !in setOf("2.0.0", "2.0.1", "2.0.2", "2.0.3", "2.0.4-dev.1", "2.0.4", "2.0.5-dev.1", "2.0.5-dev.2", "2.0.5-dev.3", "2.0.5-dev.4", "2.0.5-dev.5", "2.0.5-dev.6", "2.0.5-dev.7", "2.0.5-dev.8", "2.0.5-dev.9", "2.0.5-dev.10", "2.0.5-dev.11", "2.0.5-dev.12", "2.0.5-dev.13", "2.0.5-dev.14", "2.0.5-dev.15", "2.0.5-dev.16", "2.0.5-dev.17", "2.0.5") && !Regex("2\\.0\\.6(?:-dev\\.[1-9][0-9]*)?").matches(project.version.toString()) && !Regex("2\\.1\\.0(?:-dev\\.[1-9][0-9]*)?").matches(project.version.toString()) && !project.version.toString().startsWith("2.1.1-dev.") && project.version.toString() != "2.1.1" && !project.version.toString().startsWith("2.1.2-dev.") && project.version.toString() != "2.1.2" && !project.version.toString().startsWith("2.1.3-dev.") && project.version.toString() != "2.1.3" && project.version.toString() != "2.1.4" && !project.version.toString().startsWith("2.1.5-dev.") && project.version.toString() != "2.1.5" && project.version.toString() != "2.1.6-dev.1" && project.version.toString() != "2.1.6-dev.2" && project.version.toString() != "2.1.6-dev.3" && project.version.toString() != "2.1.6-dev.4" && project.version.toString() != "2.1.6-dev.5" && project.version.toString() != "2.1.6" && project.version.toString() != "2.1.7-dev.1" && project.version.toString() != "2.1.7-dev.2" && project.version.toString() != "2.1.7" && project.version.toString() != "2.1.8-dev.1" && project.version.toString() != "2.1.8-dev.2" && project.version.toString() != "2.1.8" && project.version.toString() != "2.1.9-dev.7" && project.version.toString() != "2.1.9" }
    if (!useCumulativePayload) dependsOn(dev111Smali)
    val revision = rootProject.file("porting/revisions/v1.11.1")
    val payloads = rootProject.file("patches/src/main/resources/nicoid")
    val devSources = layout.buildDirectory.dir("nicoid/dev111/smali")
    inputs.dir(revision)
    inputs.dir(rootProject.file("porting/revisions/v1.10.1"))
    inputs.dir(devSources)
    outputs.files(payloads.resolve("helpers.mpe"), payloads.resolve("method-delta.dex"))
    commandLine("bash", revision.resolve("build-payloads.sh"), payloads, devSources.get().asFile, "", project.version.toString())
}

// The Morphe buildAndroid task uses the standard jar archive configuration.
// Do not move that task: it also moves the Android MPP's output location.
// Build a separate JVM-only archive for patch-list metadata instead.
val jvmPatchJar = tasks.register<Jar>("jvmPatchJar") {
    dependsOn("classes")
    archiveBaseName.set("patches-metadata")
    archiveVersion.set(project.version.toString())
    archiveExtension.set("jar")
    destinationDirectory.set(layout.buildDirectory.dir("jvm-libs"))
    from(sourceSets["main"].output)
    manifest {
        from(tasks.named<Jar>("jar").get().manifest)
        attributes["Version"] = project.version.toString()
    }
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        // Generate metadata from the JVM patch archive, but keep that archive
        // isolated from build/libs where buildAndroid writes its Android MPP.
        dependsOn(jvmPatchJar)
        dependsOn(prepareNicoidHelpers)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
        doFirst {
            args(jvmPatchJar.get().archiveFile.get().asFile.absolutePath)
        }
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}

abstract class PrivateCandidateExec {
    @get:Inject abstract val execOps: ExecOperations
}

tasks.named("buildAndroid") { dependsOn(prepareNicoidHelpers) }
val privateCandidateVersion = project.version.toString()
if (Regex("2\\.6\\.4-dev\\.(?:[3-9]|[1-9][0-9]+)").matches(privateCandidateVersion)) {
    // The plugin first compiles the normal host JAR/D8. Its legacy cumulative
    // resources are not the Android runtime candidate. Use one canonical builder
    // in both the CLI and CI, and never allow a mutable external tool/cache to
    // stand in for validation. Keep all other versions and their task graph intact.
    val runner = objects.newInstance<PrivateCandidateExec>().execOps
    val finalizeScript = rootProject.file(".github/scripts/finalize-private-mpp.py")
    val output = tasks.named<Jar>("jar").flatMap { it.archiveFile }
    val cache = rootProject.layout.buildDirectory.dir("private-candidate-inputs")
    tasks.named("buildAndroid") {
        outputs.upToDateWhen { false }
        outputs.doNotCacheIf("Private cumulative candidate must be checked on each build") { true }
        doLast {
            runner.exec {
                commandLine("python3", finalizeScript, output.get().asFile, cache.get().asFile, privateCandidateVersion)
            }
        }
    }
}
tasks.named("build") { dependsOn(prepareNicoidHelpers) }
tasks.named("processResources") { dependsOn(prepareNicoidHelpers) }
// Gradle 9.8+ validates generated-resource ownership for the source archive.
// The release task generates this archive; depend on its payload producer explicitly.
tasks.matching { it.name == "sourcesJar" }.configureEach { dependsOn(prepareNicoidHelpers) }

val patchesProject = project
gradle.projectsEvaluated {
    val versionTask = patchesProject.tasks.named("generateNicoidVersion")
    patchesProject.rootProject.findProject(":extensions:extension")?.tasks?.matching { it.name.contains("JavaWithJavac") }
        ?.configureEach { dependsOn(versionTask) }
}
apply(from = rootProject.file("porting/revisions/v2.2.0-recovery/recovery-ci.gradle.kts"))
