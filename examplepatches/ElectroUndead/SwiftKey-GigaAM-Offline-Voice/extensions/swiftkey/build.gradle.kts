import java.util.zip.ZipFile

plugins { `java-library`; kotlin("jvm") }
java { sourceCompatibility = JavaVersion.VERSION_11; targetCompatibility = JavaVersion.VERSION_11 }
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11) } }
val kotlinStdlib by configurations.creating
dependencies {
    kotlinStdlib("org.jetbrains.kotlin:kotlin-stdlib:2.4.21")
    compileOnly(files(rootProject.extra["androidJar"]))
    compileOnly(files(rootProject.file("libs/sherpa-onnx-2.0.3-classes.jar")))
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.16.1")
    testCompileOnly(files(rootProject.extra["androidJar"]))
    testRuntimeOnly("org.robolectric:android-all:15-robolectric-12650502")
}
// This is a plain JVM module. AndroidX test dependencies are AARs, whose classes
// need extracting for Robolectric without applying the Android Gradle plugin.
val testAarDir = layout.buildDirectory.dir("test-aar-jars")
val extractTestAars = tasks.register("extractTestAars") {
    inputs.files(configurations.testRuntimeClasspath); outputs.dir(testAarDir)
    doLast {
        val destination = testAarDir.get().asFile.also { it.mkdirs() }
        configurations.testRuntimeClasspath.get().files.filter { it.extension == "aar" }.forEach { aar ->
            ZipFile(aar).use { zip ->
                zip.getEntry("classes.jar")?.let { entry ->
                    zip.getInputStream(entry).use { input ->
                        destination.resolve(aar.nameWithoutExtension + ".jar").outputStream().use { output -> input.copyTo(output) }
                    }
                }
            }
        }
    }
}
tasks.test {
    dependsOn(extractTestAars); maxHeapSize = "1536m"
    classpath += files(testAarDir.map { fileTree(it) { include("*.jar") } })
}
tasks.withType<JavaCompile>().configureEach { options.encoding = "UTF-8" }
val modVersion = project.version.toString()
val versionSources = layout.buildDirectory.dir("generated/mod-version")
val generateModVersion = tasks.register("generateModVersion") {
    inputs.property("modVersion", modVersion)
    outputs.dir(versionSources)
    doLast {
        val source = versionSources.get().file("app/morphe/extension/swiftkey/mods/settings/ModBuildVersion.java").asFile
        source.parentFile.mkdirs()
        source.writeText("""
            package app.morphe.extension.swiftkey.mods.settings;
            final class ModBuildVersion {
                static final String VALUE = "$modVersion";
            }
        """.trimIndent())
    }
}
sourceSets.main { java.srcDir(generateModVersion) }
val dexDir = layout.buildDirectory.dir("dex")
val dex by tasks.registering(JavaExec::class) {
    dependsOn(tasks.jar)
    classpath = files(rootProject.extra["d8Jar"])
    mainClass = "com.android.tools.r8.D8"
    inputs.file(tasks.jar.flatMap { it.archiveFile }); outputs.dir(dexDir)
    doFirst {
        dexDir.get().asFile.mkdirs()
        args = listOf("--release", "--min-api", "26", "--lib", rootProject.extra["androidJar"].toString(),
            "--output", dexDir.get().asFile.path, tasks.jar.get().archiveFile.get().asFile.path, rootProject.file("libs/sherpa-onnx-2.0.3-classes.jar").path) + kotlinStdlib.files.map { it.path }
    }
}
tasks.register<Copy>("bundle") {
    dependsOn(dex); from(dexDir.map { it.file("classes.dex") })
    rename { "swiftkey.mpe" }; into(layout.buildDirectory.dir("bundle"))
}
