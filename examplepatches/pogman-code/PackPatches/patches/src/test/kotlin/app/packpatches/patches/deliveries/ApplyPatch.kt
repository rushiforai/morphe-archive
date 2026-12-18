package app.packpatches.patches.deliveries

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.Patch
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assumptions.assumeTrue
import java.io.File
import java.nio.file.Files
import kotlin.test.assertNull

/**
 * Applies [patch] to the original APK given by DELIVERIES_APK (see README), then runs [check]
 * while the patched classes are still available. Skips the test when DELIVERIES_APK is not set.
 */
fun applyPatch(patch: Patch, check: () -> Unit) {
    // The app is copyrighted, so its APK is not in the repository.
    val apk = System.getenv("DELIVERIES_APK")?.let(::File)
    assumeTrue(apk?.isFile == true, "DELIVERIES_APK is not set")

    val temporaryFiles = Files.createTempDirectory("patcher").toFile()
    try {
        Patcher(PatcherConfig(apkFile = apk!!, temporaryFilesPath = temporaryFiles)).use { patcher ->
            patcher += setOf(patch)
            val result = runBlocking { patcher().toList() }.single { it.patch == patch }
            assertNull(result.exception, "Patch failed: ${result.exception}")
            check()
        }
    } finally {
        temporaryFiles.deleteRecursively()
    }
}
