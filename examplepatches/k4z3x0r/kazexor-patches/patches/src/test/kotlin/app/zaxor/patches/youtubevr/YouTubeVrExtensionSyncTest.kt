// patches/src/test/kotlin/app/zaxor/patches/youtubevr/YouTubeVrExtensionSyncTest.kt
package app.zaxor.patches.youtubevr

import app.zaxor.patches.youtubevr.shared.YouTubeVrFeatureId
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class YouTubeVrExtensionSyncTest {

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
        val coreFile = File(root, "extensions/youtubevr/src/main/java/app/zaxor/extension/youtubevr/YouTubeVrCore.java")
        assertTrue(coreFile.isFile)
        val src = coreFile.readText()
        val idRegex = Regex("""[A-Z0-9_]+\("([a-z0-9_]+)",\s*"ytvr_[a-z0-9_]+",""")
        val javaIds = idRegex.findAll(src).map { it.groupValues[1] }.toSet()
        assertEquals(16, javaIds.size, "Expected 16 features in YouTubeVrCore.Feature")
        assertEquals(YouTubeVrFeatureId.ALL_IDS, javaIds, "Kotlin YouTubeVrFeatureId and Java YouTubeVrCore.Feature must match 1-to-1")

        val allPatches = listOf(
            youtubeVrExtensionPatch,
            youtubeVrHideAdsPatch,
            youtubeVrSponsorBlockPatch,
            youtubeVrDefaultQualityPatch,
            youtubeVrQuicPatch,
            youtubeVrViewerDiscretionPatch,
            youtubeVrSpoofAppVersionPatch,
            youtubeVrSpoofUserAgentPatch,
            youtubeVrPatchSettingsPatch,
            youtubeVrAppNamePatch,
            youtubeVrInstallAsClonePatch,
            youtubeVrComfortVignetteMotionGuardPatch,
            youtubeVrThermalFramePacingGuardPatch,
            youtubeVrHighContrastSubtitlesPatch,
            youtubeVrSpatialAudioVolumeCeilingPatch,
            youtubeVrSessionEyeBreakReminderPatch,
            youtubeVrLocalBookmarkNotesPatch,
        )
        assertEquals(17, allPatches.size)
        assertEquals(17, allPatches.mapNotNull { it.name }.toSet().size)
    }

    @Test
    fun zeroRootAndHiddenApiPolicy() {
        val root = locateRepoRoot()
        val files = listOf(
            File(root, "patches/src/main/kotlin/app/zaxor/patches/youtubevr/YouTubeVrPatches.kt"),
            File(root, "patches/src/main/kotlin/app/zaxor/patches/youtubevr/YouTubeVrWaveVPatches.kt"),
            File(root, "extensions/youtubevr/src/main/java/app/zaxor/extension/youtubevr/YouTubeVrCore.java"),
            File(root, "extensions/youtubevr/src/main/java/app/zaxor/extension/youtubevr/YouTubeVrWaveVHelpers.java"),
        )
        for (f in files) {
            val txt = f.readText()
            assertFalse(txt.contains("HiddenApiBypass"))
            assertFalse(txt.contains("Runtime.getRuntime().exec"))
            assertFalse(txt.contains("SYSTEM_ALERT_WINDOW"))
        }
    }
}
