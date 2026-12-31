import java.util.zip.ZipFile

plugins {
    kotlin("jvm")
}

repositories {
    google()
    mavenCentral()
}

val sdkDir = System.getenv("ANDROID_HOME")?.let(::File) ?: throw GradleException("ANDROID_HOME must point at an Android SDK")

val androidJar = listOf("android-37.0", "android-36")
    .map { sdkDir.resolve("platforms/$it/android.jar") }
    .firstOrNull { it.isFile }
    ?: throw GradleException(
        "Android SDK platform jar not found. Looked for android-37.0 and android-36 under " +
            sdkDir.resolve("platforms") + ". Set ANDROID_HOME to an installed Android SDK."
    )

logger.lifecycle("Gboard+ extension: using Android platform jar ${androidJar.absolutePath}")

// R8 lives in build-tools/{ver}/lib/r8.jar on some SDKs and under cmdline-tools/latest on
// others. This SDK ships only d8.jar in build-tools, so cmdline-tools is the real path.
val r8Jar = (
    listOf("37.0.0", "36.1.0").map { sdkDir.resolve("build-tools/$it/lib/r8.jar") } +
        listOf(sdkDir.resolve("cmdline-tools/latest/lib/r8.jar"))
    ).firstOrNull { it.isFile }
    ?: throw GradleException(
        "R8 jar not found. Looked under " + sdkDir.resolve("build-tools/{37.0.0,36.1.0}/lib") +
            " and " + sdkDir.resolve("cmdline-tools/latest/lib") +
            ". Install build-tools or cmdline-tools."
    )

logger.lifecycle("Gboard+ extension: using R8 ${r8Jar.absolutePath}")

// Resolves the two AAR-only test dependencies so their classes.jar can be extracted.
// Robolectric 4.14.1 references these androidx.test classes but they ship as AARs, which a
// plain JVM test classpath cannot consume directly.
val aarClasses by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
    isTransitive = false
}

// Gboard's decoded tree has no kotlin/* classes, so the extension must bundle a minified
// stdlib or every stdlib call fails at runtime. Same version as the build plugin.
val kotlinStdlib by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
    isTransitive = false
}

dependencies {
    compileOnly(files(androidJar))
    // compileOnly is not inherited by the test source set; tests reference android.* too.
    testCompileOnly(files(androidJar))
    // The Robolectric suite parses @Config at runtime, whose defaults reference android.*.
    testRuntimeOnly(files(androidJar))
    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1") {
        exclude(group = "androidx.test", module = "monitor")
        exclude(group = "androidx.test.espresso", module = "espresso-idling-resource")
    }
    aarClasses("androidx.test:monitor:1.7.2@aar")
    aarClasses("androidx.test.espresso:espresso-idling-resource:3.6.1@aar")
    kotlinStdlib("org.jetbrains.kotlin:kotlin-stdlib:2.2.21")
}

val extractAarClasses by tasks.registering {
    group = "build"
    description = "Extracts classes.jar from the AAR test dependencies for the JVM test suite."

    val aars = aarClasses
    val outputDir = layout.buildDirectory.dir("aar-classes")

    inputs.files(aars)
    outputs.dir(outputDir)

    doLast {
        val out = outputDir.get().asFile
        out.deleteRecursively()
        out.mkdirs()
        aars.resolvedConfiguration.resolvedArtifacts.forEach { artifact ->
            val aar = artifact.file
            val target = out.resolve(
                "${artifact.moduleVersion.id.group}-${artifact.name}-${artifact.moduleVersion.id.version}.jar"
            )
            ZipFile(aar).use { zip ->
                val entry = zip.getEntry("classes.jar")
                    ?: throw GradleException("No classes.jar in AAR: $aar")
                zip.getInputStream(entry).use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                }
            }
        }
    }
}

dependencies {
    // A directory on the classpath does not scan contained jars, so add the extracted
    // .jar files themselves.
    testImplementation(fileTree(layout.buildDirectory.dir("aar-classes")) { include("*.jar") })
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        // Keep kotlin.Intrinsics (and its param/call/receiver assertions) out of the dex.
        freeCompilerArgs.addAll(
            "-Xno-param-assertions",
            "-Xno-call-assertions",
            "-Xno-receiver-assertions",
        )
    }
}

tasks.test {
    useJUnitPlatform()
    dependsOn(extractAarClasses)
    filter {
        // The Robolectric store suite runs in its own JUnit4 configuration.
        excludeTestsMatching("*ClipboardDatabaseTest")
        excludeTestsMatching("*RobolectricTest")
    }
}

val robolectricTest by tasks.registering(Test::class) {
    group = "verification"
    description = "Runs the Robolectric-backed ClipboardDatabase suite (JUnit4)."

    useJUnit()
    maxHeapSize = "1536m"

    val testSourceSet = sourceSets["test"]
    testClassesDirs = testSourceSet.output.classesDirs
    classpath = testSourceSet.runtimeClasspath

    filter {
        includeTestsMatching("*ClipboardDatabaseTest")
        includeTestsMatching("*RobolectricTest")
    }

    dependsOn(extractAarClasses)

    // Stay fully offline: use the local android-all jar instead of downloading it.
    systemProperty("robolectric.offline", "true")
    val robolectricDependencyDir = File(
        System.getProperty("user.home"),
        ".m2/repository/org/robolectric/android-all-instrumented/15-robolectric-12650502-i7"
    )
    if (robolectricDependencyDir.isDirectory) {
        systemProperty("robolectric.dependency.dir", robolectricDependencyDir.absolutePath)
    }
}

tasks.named("check") {
    dependsOn(robolectricTest)
}

// ── screenshot harness ──────────────────────────────────────────────────
// The native-graphics screenshot test draws the real `gbp_ic_*.xml` vectors. API 35's
// `Resources.obtainAttributes` only accepts an `XmlBlock.Parser`, which a plain `XmlPullParser`
// over a raw file is not, so the real injected vectors are compiled/linked into a tiny resources
// APK and the test inflates them through `getXml`-equivalent `XmlBlock.Parser`s.
val screenshotIconsApk = layout.buildDirectory.file("screenshot-icons/gbp-icons.apk")
val buildScreenshotIcons by tasks.registering {
    group = "verification"
    description = "Compiles the injected gbp_ic_*.xml vectors into a resources APK for the screenshot test."

    val iconDir = rootProject.file("patches/src/main/resources/gbp_icons")
    val output = screenshotIconsApk.get().asFile
    val workDir = layout.buildDirectory.dir("screenshot-icons").get().asFile
    val linkJar = sdkDir.resolve("platforms/android-35/android.jar").let {
        if (it.isFile) it else androidJar
    }
    val aapt2 = listOf("37.0.0", "36.1.0", "35.0.0")
        .map { sdkDir.resolve("build-tools/$it/aapt2") }
        .firstOrNull { it.isFile }
        ?: throw GradleException("aapt2 not found under ${sdkDir.resolve("build-tools")}")

    inputs.dir(iconDir)
    inputs.file(linkJar)
    outputs.file(output)

    doLast {
        workDir.deleteRecursively()
        val drawable = workDir.resolve("res/drawable")
        drawable.mkdirs()
        val icons = iconDir.listFiles { file ->
            file.isFile && file.name.startsWith("gbp_ic_") && file.name.endsWith(".xml")
        }.orEmpty()
        if (icons.isEmpty()) {
            throw GradleException("no gbp_ic_*.xml vectors under $iconDir")
        }
        icons.forEach { it.copyTo(drawable.resolve(it.name), overwrite = true) }

        val manifest = workDir.resolve("AndroidManifest.xml")
        manifest.writeText(
            "<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\" " +
                "package=\"io.github.kvmy666.gboardplus.screenshot\">" +
                "<application android:hasCode=\"false\" /></manifest>"
        )
        val compiled = workDir.resolve("compiled.zip")
        runAapt2(
            listOf(aapt2.path, "compile", "--dir", workDir.resolve("res").path, "-o", compiled.path),
            workDir,
        )
        runAapt2(
            listOf(
                aapt2.path, "link", "-o", output.path,
                "--manifest", manifest.path,
                "-I", linkJar.path,
                "--min-sdk-version", "35",
                "--auto-add-overlay", compiled.path,
            ),
            workDir,
        )
        if (!output.isFile) throw GradleException("aapt2 did not write $output")
    }
}

tasks.named<Test>("robolectricTest") {
    dependsOn(buildScreenshotIcons)
    systemProperty("gbp.screenshot.icons.apk", screenshotIconsApk.get().asFile.absolutePath)
}

fun runAapt2(command: List<String>, workDir: File) {
    val process = ProcessBuilder(command)
        .directory(workDir)
        .redirectErrorStream(true)
        .start()
    val output = process.inputStream.bufferedReader().use { it.readText() }
    val code = process.waitFor()
    if (code != 0) {
        throw GradleException("aapt2 failed ($code): ${command.joinToString(" ")}\n$output")
    }
}

val d8OutputDir = layout.buildDirectory.dir("dex")
val extensionJar = tasks.named<Jar>("jar").flatMap { it.archiveFile }
val r8Rules = layout.projectDirectory.file("r8-rules.pro")
val javaExecutable = File(System.getProperty("java.home"), "bin/java")

val d8Extension by tasks.registering(Exec::class) {
    group = "build"
    description = "Dexes the extension jar plus a minified Kotlin stdlib with R8."

    dependsOn(tasks.named("jar"))

    val outputDir = d8OutputDir.get().asFile

    inputs.file(extensionJar)
    inputs.files(kotlinStdlib)
    inputs.file(r8Rules)
    inputs.file(androidJar)
    outputs.dir(outputDir)

    // Task name and output path are kept: patches/build.gradle.kts depends on this task and
    // reads build/dex/classes.dex.
    executable = javaExecutable.absolutePath

    doFirst {
        outputDir.deleteRecursively()
        if (!outputDir.mkdirs() && !outputDir.isDirectory) {
            throw GradleException("Could not create R8 output directory: $outputDir")
        }
        val stdlibJar = kotlinStdlib.singleFile.absoluteFile
        val extensionFile = extensionJar.get().asFile.absoluteFile
        args(
            "-cp", r8Jar.absolutePath,
            "com.android.tools.r8.R8",
            "--release",
            "--min-api", "32",
            "--lib", androidJar.absolutePath,
            "--output", outputDir.absolutePath,
            "--pg-conf", r8Rules.asFile.absolutePath,
            extensionFile.absolutePath,
            stdlibJar.absolutePath,
        )
    }

    doLast {
        val dex = outputDir.resolve("classes.dex")
        if (!dex.isFile) {
            throw GradleException(
                "R8 produced no classes.dex at $dex for $extensionJar."
            )
        }
    }
}
