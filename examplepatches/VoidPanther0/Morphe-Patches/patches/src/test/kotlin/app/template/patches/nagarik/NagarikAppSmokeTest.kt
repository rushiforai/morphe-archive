package app.template.patches.nagarik

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.PatcherProgress
import app.morphe.patcher.PatcherTask
import app.morphe.patcher.dex.NoOpDexVerifier
import app.morphe.patcher.patch.loadPatchesFromJar
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class NagarikAppSmokeTest {
    @TempDir
    lateinit var workDir: File

    @Test
    fun `every Nagarik fingerprint resolves once and applies its hook`() {
        val apk = File(repoRoot(), "apks/nagarik/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val patchesFile = File(repoRoot(), "patches/build/libs")
            .listFiles { file -> file.extension == "mpp" }
            ?.maxByOrNull { it.lastModified() }
        assumeTrue(patchesFile != null, "skipping: no built patches file")

        val patchNames = setOf(
            "Bypass safe_device root check",
            "Bypass RootBeer root check",
            "Disable Firebase Analytics event logging",
            "Allow screenshots",
            "Hide developer options and USB debugging status",
            "Ignore mock location flag",
            "Hide root detection details",
            "Disable Firebase Analytics collection metadata",
            "Disable Crashlytics crash reporting",
            "Add InAppWebView FileProvider",
        )
        val selected = loadPatchesFromJar(setOf(patchesFile!!))
            .filter { it.name in patchNames }
            .toSet()
        assertEquals(patchNames, selected.map { it.name }.toSet())

        val config = PatcherConfig(
            apkFile = apk,
            temporaryFilesPath = File(workDir, "temporary"),
            keepArchitectures = emptySet(),
            verifier = NoOpDexVerifier,
            fileWorkspacePath = File(workDir, "workspace"),
            targetPatcherVersion = "2.9.0",
            validate = true,
            progress = object : PatcherProgress {
                override fun onProgress(task: PatcherTask, progress: Long, duration: Long) = Unit
            },
            obbFiles = emptyMap(),
        )

        Patcher(config).use { patcher ->
            patcher += selected
            val results = runBlocking { patcher { }.toList() }

            assertEquals(selected.size, results.size)
            results.forEach { result ->
                assertNull(result.exception, "${result.patch.name} failed: ${result.exception}")
            }
        }
    }

    private fun repoRoot(): File {
        var directory = File("").absoluteFile
        while (directory.parentFile != null && !File(directory, "settings.gradle.kts").exists()) {
            directory = directory.parentFile
        }
        return directory
    }
}
