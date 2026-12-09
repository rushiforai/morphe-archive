// patches/src/test/kotlin/app/zaxor/patches/duolingo/DuolingoExtensionSyncTest.kt
package app.zaxor.patches.duolingo

import app.zaxor.patches.duolingo.shared.DuolingoFeatureId
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DuolingoExtensionSyncTest {

    private fun locateRepoRoot(): File {
        var dir: File? = File(System.getProperty("user.dir")).absoluteFile
        while (dir != null) {
            if (File(dir, "settings.gradle.kts").isFile && File(dir, "extensions").isDirectory) return dir
            dir = dir.parentFile
        }
        error("Could not locate repo root")
    }

    @Test
    fun featureIdsMatchExtensionEnum() {
        val root = locateRepoRoot()
        val coreFile = File(root, "extensions/duolingo/src/main/java/app/zaxor/extension/duolingo/DuolingoCore.java")
        assertTrue(coreFile.isFile)
        val src = coreFile.readText()
        val idRegex = Regex("""[A-Z0-9_]+\("([a-z0-9_]+)",\s*"duo_[a-z0-9_]+",""")
        val javaIds = idRegex.findAll(src).map { it.groupValues[1] }.toSet()
        assertEquals(DuolingoFeatureId.ALL_IDS, javaIds, "Kotlin DuolingoFeatureId and Java DuolingoCore.Feature must match 1-to-1")
    }

    @Test
    fun zeroHardcodedR8AndZeroRootPolicy() {
        val root = locateRepoRoot()
        val files = listOf(
            File(root, "patches/src/main/kotlin/app/zaxor/patches/duolingo/DuolingoPatches.kt"),
            File(root, "extensions/duolingo/src/main/java/app/zaxor/extension/duolingo/DuolingoCore.java"),
        )
        for (f in files) {
            val txt = f.readText()
            assertFalse(txt.contains("HiddenApiBypass"), "${f.name} must not use HiddenApiBypass")
            assertFalse(txt.contains("Runtime.getRuntime().exec"), "${f.name} must not call Runtime.exec")
            assertFalse(txt.contains("SYSTEM_ALERT_WINDOW"), "${f.name} must not request SYSTEM_ALERT_WINDOW")
        }
    }
}
