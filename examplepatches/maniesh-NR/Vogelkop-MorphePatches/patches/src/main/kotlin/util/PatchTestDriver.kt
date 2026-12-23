/*
 * Local verification driver: applies the built patch bundle to an APK and
 * reports per-patch results plus the process peak RSS. Not part of the bundle.
 *
 * Run via the "patchTestApk" Gradle task:
 *   ./gradlew patchTestApk -PtestApk=/path/base.apk -PtestOut=/path/out.apk \
 *     -PtestPackage=com.opera.browser '-PtestPatchNames=Remove ad & tracking permissions'
 */
package util

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.loadPatchesFromJar
import java.io.File
import java.nio.file.Files
import java.util.logging.Logger
import kotlin.concurrent.thread
import kotlinx.coroutines.runBlocking

fun main() {
    val logger = Logger.getLogger("PatchTestDriver")
    val apk = File(System.getProperty("testApk") ?: error("-DtestApk=<file> required"))
    val bundle = File(System.getProperty("testBundle") ?: error("-DtestBundle=<file> required"))
    val out = File(System.getProperty("testOut") ?: "build/patched-test.apk")
    // Explicit package and patch names keep one-patch bisects reproducible.
    val testPackage = System.getProperty("testPackage")?.takeIf { it.isNotBlank() }
        ?: error("-DtestPackage=<package> required")
    val names = System.getProperty("testPatchNames")?.split("|")?.map(String::trim)
        ?: error("-DtestPatchNames=<patch name>|<patch name> required")
    require(names.isNotEmpty() && names.none { it.isBlank() } && names.distinct().size == names.size) {
        "Supply unique non-empty patch names separated by |"
    }
    require(apk.isFile && bundle.isFile) { "Input APK and bundle must exist" }
    require(apk.canonicalFile != out.canonicalFile && bundle.canonicalFile != out.canonicalFile) {
        "Output must not overwrite an input"
    }
    require(!out.exists()) { "Output already exists: $out" }
    val outputParent = out.absoluteFile.parentFile
    require(outputParent.isDirectory || outputParent.mkdirs()) { "Cannot create output directory" }

    var peakRssKb = 0L
    val sampler = thread(isDaemon = true, name = "rss-sampler") {
        while (!Thread.currentThread().isInterrupted) {
            runCatching {
                val rss = File("/proc/self/status").readLines()
                    .firstOrNull { it.startsWith("VmRSS") }
                    ?.split(Regex("\\s+"))?.getOrNull(1)?.toLong() ?: 0L
                if (rss > peakRssKb) peakRssKb = rss
            }
            try {
                Thread.sleep(25)
            } catch (_: InterruptedException) {
                break
            }
        }
    }

    val allPatches = loadPatchesFromJar(setOf(bundle))
    val compatible = allPatches.filter { patch ->
        patch.compatibility?.any { it.packageName == testPackage } == true
    }
    val patches = names.map { name ->
        compatible.singleOrNull { it.name == name }
            ?: error("No unique compatible patch named '$name' for '$testPackage'")
    }
    logger.info("Loaded ${allPatches.size} patches, running ${patches.size} for $testPackage: $names")

    val started = System.currentTimeMillis()
    val failed = mutableListOf<String>()
    val succeededNames = mutableSetOf<String>()

    val workspace = Files.createTempDirectory("opera-patch-test-").toFile()
    // Stage the output beside its destination; publish only after every patch
    // succeeds, so a failed test never leaves an apparently usable APK.
    val stage = Files.createTempDirectory(outputParent.toPath(), ".opera-patch-test-").toFile()
    try {
        val stagedApk = File(stage, "patched.apk")
        Patcher(
            PatcherConfig(
                apkFile = apk,
                temporaryFilesPath = File(workspace, "tmp").apply { mkdirs() },
                fileWorkspacePath = File(workspace, "workspace").apply { mkdirs() },
            ),
        ).use { patcher ->
            patcher += patches.toSet()
            runBlocking {
                patcher { patch -> logger.info(">>> executing: ${patch.name}") }
                    .collect { result ->
                        val patch = result.patch
                        val exception = result.exception
                        if (exception != null) {
                            failed += patch.name.orEmpty()
                            logger.severe("${patch.name} FAILED: ${exception.stackTraceToString()}")
                        } else {
                            succeededNames += patch.name.orEmpty()
                            logger.info("${patch.name} succeeded")
                        }
                    }
            }
            check(failed.isEmpty()) { "Failed patches: $failed; no APK written" }
            check(succeededNames.containsAll(names)) {
                "Missing success results for ${names.filterNot(succeededNames::contains)}; no APK written"
            }
            patcher.writeApk(stagedApk)
        }
        check(stagedApk.isFile && stagedApk.length() > 0) { "No patched APK produced" }
        // No REPLACE_EXISTING: concurrent runs cannot overwrite an output.
        Files.move(stagedApk.toPath(), out.toPath())
        logger.info("Patched APK: $out (${out.length()} bytes)")
        logger.info("All selected patches succeeded (apply only; not runtime verification).")
    } finally {
        sampler.interrupt()
        sampler.join()
        val elapsed = System.currentTimeMillis() - started
        logger.info("Elapsed: ${elapsed} ms   Peak RSS: ${peakRssKb / 1024} MB")
        stage.deleteRecursively()
        workspace.deleteRecursively()
    }
}
