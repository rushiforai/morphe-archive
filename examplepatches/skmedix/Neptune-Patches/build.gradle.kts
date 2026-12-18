import groovy.json.JsonSlurper
import java.io.OutputStream
import java.nio.file.Files

plugins { base }

tasks.register("generatePatchesList") { dependsOn(":patches:patchesList") }

val morpheCli = configurations.create("morpheCli") { isTransitive = false }
dependencies { morpheCli(libs.morphe.cli) }

/** Copies a stream to two places, so the patch log shows in the console and stays in a file. */
class Tee(private val a: OutputStream, private val b: OutputStream) : OutputStream() {
    override fun write(byte: Int) { a.write(byte); b.write(byte) }
    override fun write(bytes: ByteArray, off: Int, len: Int) { a.write(bytes, off, len); b.write(bytes, off, len) }
    override fun flush() { a.flush(); b.flush() }
    override fun close() { flush(); b.close() }
}

/** The APKM to patch: -Papk=<path>, or the newest Discord build in apks/. */
val apkm = providers.gradleProperty("apk").map { file(it) }.orElse(provider {
    fileTree("apks") { include("*.apkm") }.files
        .maxByOrNull { Regex("-(\\d{6,})_").find(it.name)?.groupValues?.get(1)?.toLong() ?: 0L }
        ?: throw GradleException("No .apkm in apks/; pass -Papk=<path>")
})
val mpp = layout.projectDirectory.file(providers.gradleProperty("releaseAsset").map { "patches/build/libs/$it" })
val patchedDir = layout.projectDirectory.dir("work/patched").asFile

val patchApk = tasks.register<JavaExec>("patchApk") {
    description = "Patch Discord with every patch in the built .mpp through the pinned Morphe CLI, into work/patched/. " +
        "-Papk=<path> picks the APKM (default: newest in apks/), -Punsigned skips signing, -Pheap=<size> (default 3g)."
    group = "verification"
    dependsOn(":patches:mpp", ":patches:patchesList")
    classpath = morpheCli
    mainClass = "app.morphe.MorpheLauncherKt"
    maxHeapSize = providers.gradleProperty("heap").getOrElse("3g")
    val unsigned = providers.gradleProperty("unsigned").isPresent
    val listed = layout.projectDirectory.file("patches-list.json")
    val out = patchedDir
    val log = out.resolve("patch.log")
    // Morphe merges a split APKM into a tmp_* folder next to its input, so it gets a link inside work/patched/.
    val input = out.resolve("input.apkm")
    args(buildList {
        addAll(listOf("patch", "-p", mpp.get().asFile.path, "-e", "Custom branding", "-t", out.resolve("tmp").path,
            "-o", out.resolve("patched.apk").path))
        if (unsigned) add("--unsigned")
        add(input.path)
    })
    isIgnoreExitValue = true
    doFirst {
        out.deleteRecursively(); out.mkdirs()
        val source = apkm.get().toPath()
        try { Files.createLink(input.toPath(), source) } catch (_: Exception) { Files.createSymbolicLink(input.toPath(), source.toAbsolutePath()) }
        logger.lifecycle("Patching ${source.fileName}")
        standardOutput = Tee(System.out, log.outputStream())
        errorOutput = standardOutput
    }
    doLast {
        standardOutput.close()
        out.listFiles()!!.filter { it.name == "tmp" || it.name.startsWith("tmp_") || it.name.endsWith("-merged.apk") || it == input }
            .forEach { it.deleteRecursively() }
        val text = log.readText()
        val status = executionResult.get().exitValue
        if (status != 0) throw GradleException("Morphe exited with $status; see ${log}")
        if (Regex("SEVERE|failed").containsMatchIn(text)) throw GradleException("A patch failed; see ${log}")
        // Morphe logs "Applied: <name>" per patch: one skipped by a compatibility filter fails here instead of
        // passing with its hooks missing.
        @Suppress("UNCHECKED_CAST")
        val names = ((JsonSlurper().parse(listed.asFile) as Map<String, Any>)["patches"] as List<Map<String, Any>>)
            .map { it["name"] as String }.toSet()
        val applied = Regex("Applied: (.+?)\\s*$", RegexOption.MULTILINE).findAll(text).map { it.groupValues[1] }.toSet()
        if (names != applied)
            throw GradleException("Not applied: ${(names - applied).sorted()}; applied but not listed: ${(applied - names).sorted()}")
        logger.lifecycle("All ${names.size} patches applied: ${out.resolve("patched.apk")}")
    }
}
