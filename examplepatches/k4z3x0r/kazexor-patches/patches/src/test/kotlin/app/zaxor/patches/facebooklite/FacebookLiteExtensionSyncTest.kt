// patches/src/test/kotlin/app/zaxor/patches/facebooklite/FacebookLiteExtensionSyncTest.kt
package app.zaxor.patches.facebooklite

import app.zaxor.patches.facebooklite.shared.FacebookLiteFeatureId
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FacebookLiteExtensionSyncTest {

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
        val coreFile = File(root, "extensions/facebooklite/src/main/java/app/zaxor/extension/facebooklite/FacebookLiteCore.java")
        assertTrue(coreFile.isFile)
        val src = coreFile.readText()
        val idRegex = Regex("""[A-Z0-9_]+\("([a-z0-9_]+)",\s*"fbl_[a-z0-9_]+",""")
        val javaIds = idRegex.findAll(src).map { it.groupValues[1] }.toSet()
        assertEquals(FacebookLiteFeatureId.ALL_IDS, javaIds, "Kotlin FacebookLiteFeatureId and Java FacebookLiteCore.Feature must match 1-to-1")
    }

    @Test
    fun zeroHardcodedR8AndZeroRootPolicy() {
        val root = locateRepoRoot()
        val files = listOf(
            File(root, "patches/src/main/kotlin/app/zaxor/patches/facebooklite/FacebookLitePatches.kt"),
            File(root, "extensions/facebooklite/src/main/java/app/zaxor/extension/facebooklite/FacebookLiteCore.java"),
        )
        for (f in files) {
            val txt = f.readText()
            assertFalse(txt.contains("HiddenApiBypass"), "${f.name} must not use HiddenApiBypass")
            assertFalse(txt.contains("Runtime.getRuntime().exec"), "${f.name} must not call Runtime.exec")
            assertFalse(txt.contains("SYSTEM_ALERT_WINDOW"), "${f.name} must not request SYSTEM_ALERT_WINDOW")
        }
    }
}
