package util

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkMerger
import app.morphe.patcher.patch.loadPatchesFromJar
import java.io.File
import java.security.MessageDigest
import java.util.Collections
import java.util.zip.ZipFile
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking

/**
 * Development helper: apply the Rummikub patches of this bundle to a local
 * Rummikub .apks and verify the patched native library.
 *
 * Run with:
 *   ./gradlew :patches:testPatchRummikub --args="<input.apks> <output.apk> [tmpdir]"
 *
 * Without arguments it patches the Rummikub 4.14.18 .apks kept next to the
 * repository and checks that the resulting lib/arm64-v8a/libil2cpp.so has
 * the expected SHA-256 (the byte-verified 4.14.18 patch result).
 */
private const val EXPECTED_LIB_SHA256 =
    "39f81c58d1414f03afef9cf9ac49845e35c051a8556bd7909a43d7a39a1738d2"

fun main(args: Array<String>) {
    val defaultDir = File("C:/Users/Boris/Desktop/Project/TmpFolder")
    val input = File(args.getOrNull(0) ?: defaultDir.resolve("Rummikub_4.14.18.apks").path)
    val output = File(args.getOrNull(1) ?: defaultDir.resolve("work/e2e_patched.apk").path)
    val tmp = File(args.getOrNull(2) ?: defaultDir.resolve("work/e2e-tmp").path)
    require(input.exists()) { "input not found: $input" }

    // build/libs may still hold older releases; take the most recently built bundle.
    val bundle = File("build/libs").listFiles { file ->
        !file.name.contains("javadoc") && !file.name.contains("sources") && file.name.endsWith(".mpp")
    }!!.maxByOrNull { it.lastModified() }!!
    println("bundle: ${bundle.name}")

    val patches = loadPatchesFromJar(setOf(bundle))
        .filter { patch -> patch.compatibility?.any { it.packageName == "com.rummikubfree" } == true }
        .sortedBy { it.name }
    println("Rummikub patches loaded: " + patches.map { it.name })
    check(patches.size == 2) { "expected 2 Rummikub patches, got ${patches.size}" }

    // The patcher works on a single APK; merge the splits of a bundle first,
    // like Morphe Desktop does before patching.
    tmp.mkdirs()
    val patchInput = if (isBundle(input)) {
        val merged = File(tmp, "merged.apk")
        println("merging bundle ${input.name} -> ${merged.name}")
        ApkMerger().merge(input, merged)
        merged
    } else {
        input
    }

    Patcher(PatcherConfig(apkFile = patchInput, temporaryFilesPath = tmp)).use { patcher ->
        patcher += patches.toSet()
        val results = runBlocking { patcher.invoke().toList() }
        for (result in results) {
            val outcome = result.exception?.let { "FAILED: ${it.message}" } ?: "ok"
            println("patch \"${result.patch.name}\": $outcome")
        }
        check(results.all { it.exception == null }) { "patching failed" }
        patcher.writeApk(output)
    }
    println("wrote ${output.absolutePath}")

    verifyPatchedLibrary(output)
    println("E2E OK")
}

/** A bundle (e.g. .apks) has no AndroidManifest.xml at the root of its zip. */
private fun isBundle(file: File): Boolean =
    ZipFile(file).use { zip -> zip.getEntry("AndroidManifest.xml") == null }

/** Find lib/arm64-v8a/libil2cpp.so in the output (single apk or bundle) and check its SHA-256. */
private fun verifyPatchedLibrary(output: File) {
    val libPath = "lib/arm64-v8a/libil2cpp.so"
    val bytes = findLibrary(output, libPath) ?: error("no $libPath in $output")
    check(sha256(bytes) == EXPECTED_LIB_SHA256) {
        "unexpected $libPath sha256: ${sha256(bytes)}"
    }
    println("$libPath sha256: ${sha256(bytes)} (expected)")
}

/** Read the library from the output apk, or from a nested apk of a bundle output. */
private fun findLibrary(file: File, libPath: String): ByteArray? {
    ZipFile(file).use { zip ->
        zip.getEntry(libPath)?.let { return zip.getInputStream(it).readBytes() }
        val names = Collections.list(zip.entries()).map { it.name }
        for (name in names.filter { it.endsWith(".apk") }) {
            val nested = File.createTempFile("morphe-e2e-", ".apk")
            nested.deleteOnExit()
            zip.getInputStream(zip.getEntry(name)).use { input ->
                nested.outputStream().use(input::copyTo)
            }
            findLibrary(nested, libPath)?.let { return it }
        }
    }
    return null
}

private fun sha256(bytes: ByteArray): String =
    MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }