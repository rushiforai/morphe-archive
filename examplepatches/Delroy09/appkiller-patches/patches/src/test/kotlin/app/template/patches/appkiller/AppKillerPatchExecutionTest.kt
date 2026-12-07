package app.template.patches.appkiller

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.util.zip.ZipFile

class AppKillerPatchExecutionTest {
    @Test
    fun `both patches execute against App Killer base APK`(@TempDir temporaryDirectory: Path) {
        val bundle = findBundle()
        assumeTrue(bundle != null, "App_Killer_v1.0.63_bundle.apks is not available.")

        val baseApk = temporaryDirectory.resolve("base.apk")
        ZipFile(requireNotNull(bundle)).use { archive ->
            val baseEntry = requireNotNull(archive.getEntry("base.apk")) {
                "The App Killer bundle does not contain base.apk."
            }
            archive.getInputStream(baseEntry).use { input ->
                Files.copy(input, baseApk)
            }
        }

        val patches = setOf(removeAdsPatch, darkModePatch)
        val outputApk = temporaryDirectory.resolve("app-killer-patched.apk").toFile()
        Patcher(
            PatcherConfig(
                apkFile = baseApk.toFile(),
                temporaryFilesPath = temporaryDirectory.resolve("patcher").toFile(),
            ),
        ).use { patcher ->
            patcher += patches
            val results = runBlocking { patcher.invoke().toList() }

            assertEquals(patches.map { it.name }.toSet(), results.map { it.patch.name }.toSet())
            results.forEach { result ->
                assertNull(result.exception, "Patch ${result.patch.name} failed.")
            }

            patcher.get()
            patcher.writeApk(outputApk)
        }

        assertTrue(outputApk.isFile && outputApk.length() > 0, "Patcher did not write the output APK.")
    }

    private fun findBundle(): File? {
        var directory: Path? = Path.of("").toAbsolutePath()
        while (directory != null) {
            val candidate = directory.resolve("App_Killer_v1.0.63_bundle.apks").toFile()
            if (candidate.isFile) return candidate
            directory = directory.parent
        }
        return null
    }
}
