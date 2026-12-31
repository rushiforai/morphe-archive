// patches/src/test/kotlin/app/zaxor/patches/gmail/GmailExtensionSyncTest.kt
// Verifies 1:1 parity between Gmail Kotlin patches and Gmail Java extension catalog + strict zero-Play-Protect-bypass policy.

package app.zaxor.patches.gmail

import app.zaxor.patches.gmail.shared.GmailFeatureId
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GmailExtensionSyncTest {

    private fun locateRepoRoot(): File {
        var dir: File? = File(System.getProperty("user.dir")).absoluteFile
        while (dir != null) {
            if (File(dir, "settings.gradle.kts").isFile && File(dir, "extensions/gmail").isDirectory) {
                return dir
            }
            dir = dir.parentFile
        }
        error("Could not locate repository root from ${System.getProperty("user.dir")}")
    }

    @Test
    fun `GmailFeatureId matches GmailPatchFeature enum 1-to-1`() {
        val root = locateRepoRoot()
        val javaEnum = File(root, "extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailPatchFeature.java").readText()
        val javaIds = Regex("""\n\s+[A-Z0-9_]+\(\s*\n\s*"([a-z0-9_]+)",""").findAll(javaEnum).map { it.groupValues[1] }.toSet()
        val ktIds = GmailFeatureId.entries.map { it.id }.toSet()
        assertEquals(javaIds, ktIds, "GmailFeatureId and GmailPatchFeature IDs diverged")
        assertTrue(ktIds.size >= 20, "Expected >= 20 Gmail features, found ${ktIds.size}")
    }

    @Test
    fun `Gmail patches strictly exclude Play Protect certification bypass`() {
        val root = locateRepoRoot()
        val gmailPatchDir = File(root, "patches/src/main/kotlin/app/zaxor/patches/gmail")
        val ktFiles = gmailPatchDir.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
        assertTrue(ktFiles.size >= 7, "Expected >= 7 Gmail Kotlin source files")
        for (file in ktFiles) {
            val text = file.readText()
            assertFalse(
                text.contains("PlayProtectScreen", ignoreCase = true) ||
                    text.contains("gmailPlayProtectScreenCorePatch", ignoreCase = true) ||
                    text.contains("SkipPlayProtect", ignoreCase = true),
                "Forbidden Play Protect bypass symbol found in ${file.name}",
            )
        }
    }

    @Test
    fun `GmailSettingsDialog wires Aurora v7 Control Hub`() {
        val root = locateRepoRoot()
        val dlg = File(root, "extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailSettingsDialog.java").readText()
        assertTrue(dlg.contains("AuroraControlHub.show("), "Missing AuroraControlHub.show")
        assertTrue(dlg.contains("extends AuroraControlHub.Host"), "Missing AuroraControlHub.Host")
        assertTrue(dlg.contains("AuroraCrashFlightRecorder.registerIsolator("), "Missing AuroraCrashFlightRecorder.registerIsolator")
    }
}
