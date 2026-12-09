// patches/src/test/kotlin/app/zaxor/patches/youtubetv/YouTubeTvExtensionSyncTest.kt
package app.zaxor.patches.youtubetv

import app.zaxor.patches.youtubetv.shared.YouTubeTvFeatureId
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class YouTubeTvExtensionSyncTest {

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
        val coreFile = File(root, "extensions/youtubetv/src/main/java/app/zaxor/extension/youtubetv/YouTubeTvCore.java")
        assertTrue(coreFile.isFile)
        val src = coreFile.readText()
        val idRegex = Regex("""[A-Z0-9_]+\("([a-z0-9_]+)",\s*"yttv_[a-z0-9_]+",""")
        val javaIds = idRegex.findAll(src).map { it.groupValues[1] }.toSet()
        assertEquals(17, javaIds.size, "Expected 17 features in YouTubeTvCore.Feature")
        assertEquals(YouTubeTvFeatureId.ALL_IDS, javaIds, "Kotlin YouTubeTvFeatureId and Java YouTubeTvCore.Feature must match 1-to-1")

        val allPatches = listOf(
            youtubeTvSettingsMenuPatch,
            youtubeTvAdBlockPatch,
            youtubeTvSponsorBlockPatch,
            youtubeTvHideShortsPatch,
            youtubeTvBackgroundPlayPatch,
            youtubeTvPipPatch,
            youtubeTvFixVolumeKeysPatch,
            youtubeTvDisableStartOnBootPatch,
            youtubeTvDiagnosticsPatch,
            youtubeTvGmsCoreSupportPatch,
            youtubeTvCustomAppNamePatch,
            youtubeTvChangePackageNamePatch,
            youtubeTvOledBurnInPixelShiftPatch,
            youtubeTvNightAudioDynamicCompressPatch,
            youtubeTvDpadFastSeekMultiplierPatch,
            youtubeTvHighContrastCaptionsPatch,
            youtubeTvSleepTimerFadeoutPatch,
            youtubeTvStartupMemoryTrimGuardPatch,
        )
        assertEquals(18, allPatches.size)
        assertEquals(18, allPatches.mapNotNull { it.name }.toSet().size)
    }

    @Test
    fun zeroRootAndHiddenApiPolicy() {
        val root = locateRepoRoot()
        val files = listOf(
            File(root, "patches/src/main/kotlin/app/zaxor/patches/youtubetv/YouTubeTvPatches.kt"),
            File(root, "patches/src/main/kotlin/app/zaxor/patches/youtubetv/YouTubeTvWaveVPatches.kt"),
            File(root, "extensions/youtubetv/src/main/java/app/zaxor/extension/youtubetv/YouTubeTvCore.java"),
            File(root, "extensions/youtubetv/src/main/java/app/zaxor/extension/youtubetv/YouTubeTvWaveVHelpers.java"),
        )
        for (f in files) {
            val txt = f.readText()
            assertFalse(txt.contains("HiddenApiBypass"))
            assertFalse(txt.contains("Runtime.getRuntime().exec"))
            assertFalse(txt.contains("SYSTEM_ALERT_WINDOW"))
        }
    }
}
