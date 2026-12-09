// patches/src/test/kotlin/app/zaxor/patches/subwaysurfers/SubwaySurfersExtensionSyncTest.kt
package app.zaxor.patches.subwaysurfers

import app.zaxor.patches.subwaysurfers.shared.SubwaySurfersFeatureId
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SubwaySurfersExtensionSyncTest {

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
        val coreFile = File(root, "extensions/subwaysurfers/src/main/java/app/zaxor/extension/subwaysurfers/SubwaySurfersCore.java")
        assertTrue(coreFile.isFile)
        val src = coreFile.readText()
        val idRegex = Regex("""[A-Z0-9_]+\("([a-z0-9_]+)",\s*"ss_[a-z0-9_]+",""")
        val javaIds = idRegex.findAll(src).map { it.groupValues[1] }.toSet()
        assertEquals(SubwaySurfersFeatureId.ALL_IDS, javaIds, "Kotlin SubwaySurfersFeatureId and Java SubwaySurfersCore.Feature must match 1-to-1")
    }

    @Test
    fun zeroHardcodedR8AndZeroRootPolicy() {
        val root = locateRepoRoot()
        val files = listOf(
            File(root, "patches/src/main/kotlin/app/zaxor/patches/subwaysurfers/SubwaySurfersPatches.kt"),
            File(root, "extensions/subwaysurfers/src/main/java/app/zaxor/extension/subwaysurfers/SubwaySurfersCore.java"),
        )
        for (f in files) {
            val txt = f.readText()
            assertFalse(txt.contains("HiddenApiBypass"), "${f.name} must not use HiddenApiBypass")
            assertFalse(txt.contains("Runtime.getRuntime().exec"), "${f.name} must not call Runtime.exec")
            assertFalse(txt.contains("SYSTEM_ALERT_WINDOW"), "${f.name} must not request SYSTEM_ALERT_WINDOW")
        }
    }
}
