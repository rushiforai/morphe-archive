// patches/src/test/kotlin/app/zaxor/patches/youtubeunplugged/YouTubeUnpluggedExtensionSyncTest.kt
package app.zaxor.patches.youtubeunplugged

import app.zaxor.patches.youtubeunplugged.shared.YouTubeUnpluggedFeatureId
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class YouTubeUnpluggedExtensionSyncTest {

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
        val coreFile = File(root, "extensions/youtubeunplugged/src/main/java/app/zaxor/extension/youtubeunplugged/YouTubeUnpluggedCore.java")
        assertTrue(coreFile.isFile)
        val src = coreFile.readText()
        val idRegex = Regex("""[A-Z0-9_]+\("([a-z0-9_]+)",\s*"ytu_[a-z0-9_]+",""")
        val javaIds = idRegex.findAll(src).map { it.groupValues[1] }.toSet()
        assertEquals(21, javaIds.size, "Expected 21 features in YouTubeUnpluggedCore.Feature")
        assertEquals(YouTubeUnpluggedFeatureId.ALL_IDS, javaIds, "Kotlin YouTubeUnpluggedFeatureId and Java YouTubeUnpluggedCore.Feature must match 1-to-1")

        val allPatches = listOf(
            youtubeUnpluggedSettingsMenuPatch,
            youtubeUnpluggedSkipAdsPatch,
            youtubeUnpluggedMaskLiveAdsPatch,
            youtubeUnpluggedBlockTelemetryPatch,
            youtubeUnpluggedFixPipPatch,
            youtubeUnpluggedHideRatingPromptPatch,
            youtubeUnpluggedHidePromptsAndPromosPatch,
            youtubeUnpluggedHideMembershipUpsellPatch,
            youtubeUnpluggedDisableLivePreviewsPatch,
            youtubeUnpluggedChangeSkipIntervalPatch,
            youtubeUnpluggedSetPlaybackSpeedPatch,
            youtubeUnpluggedPressHoldSpeedPatch,
            youtubeUnpluggedStartHighQualityPatch,
            youtubeUnpluggedGestureSlidersPatch,
            youtubeUnpluggedGmsCoreSupportPatch,
            youtubeUnpluggedChangeAppNamePatch,
            youtubeUnpluggedMeteredCellularBitrateGuardPatch,
            youtubeUnpluggedHighContrastLiveCaptionsPatch,
            youtubeUnpluggedSleepTimerLiveTvPatch,
            youtubeUnpluggedVolumeKeyFineStepPatch,
            youtubeUnpluggedThermalStreamGovernorPatch,
            youtubeUnpluggedLocalChannelFavoritesNotesPatch,
        )
        assertEquals(22, allPatches.size)
        assertEquals(22, allPatches.mapNotNull { it.name }.toSet().size)
    }

    @Test
    fun zeroRootAndHiddenApiPolicy() {
        val root = locateRepoRoot()
        val files = listOf(
            File(root, "patches/src/main/kotlin/app/zaxor/patches/youtubeunplugged/YouTubeUnpluggedPatches.kt"),
            File(root, "patches/src/main/kotlin/app/zaxor/patches/youtubeunplugged/YouTubeUnpluggedWaveVPatches.kt"),
            File(root, "extensions/youtubeunplugged/src/main/java/app/zaxor/extension/youtubeunplugged/YouTubeUnpluggedCore.java"),
            File(root, "extensions/youtubeunplugged/src/main/java/app/zaxor/extension/youtubeunplugged/YouTubeUnpluggedWaveVHelpers.java"),
        )
        for (f in files) {
            val txt = f.readText()
            assertFalse(txt.contains("HiddenApiBypass"))
            assertFalse(txt.contains("Runtime.getRuntime().exec"))
            assertFalse(txt.contains("SYSTEM_ALERT_WINDOW"))
        }
    }
}
