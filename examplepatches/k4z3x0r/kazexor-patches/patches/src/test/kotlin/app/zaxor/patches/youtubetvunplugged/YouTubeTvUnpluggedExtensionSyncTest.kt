// patches/src/test/kotlin/app/zaxor/patches/youtubetvunplugged/YouTubeTvUnpluggedExtensionSyncTest.kt
package app.zaxor.patches.youtubetvunplugged

import app.zaxor.patches.youtubetvunplugged.shared.YouTubeTvUnpluggedFeatureId
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class YouTubeTvUnpluggedExtensionSyncTest {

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
        val coreFile = File(root, "extensions/youtubetvunplugged/src/main/java/app/zaxor/extension/youtubetvunplugged/YouTubeTvUnpluggedCore.java")
        assertTrue(coreFile.isFile)
        val src = coreFile.readText()
        val idRegex = Regex("""[A-Z0-9_]+\("([a-z0-9_]+)",\s*"ytvu_[a-z0-9_]+",""")
        val javaIds = idRegex.findAll(src).map { it.groupValues[1] }.toSet()
        assertEquals(13, javaIds.size, "Expected 13 features in YouTubeTvUnpluggedCore.Feature")
        assertEquals(YouTubeTvUnpluggedFeatureId.ALL_IDS, javaIds, "Kotlin YouTubeTvUnpluggedFeatureId and Java YouTubeTvUnpluggedCore.Feature must match 1-to-1")

        val allPatches = listOf(
            youtubeTvUnpluggedSettingsMenuPatch,
            youtubeTvUnpluggedSkipAdsPatch,
            youtubeTvUnpluggedBlockAnalyticsPatch,
            youtubeTvUnpluggedFixVolumeKeysPatch,
            youtubeTvUnpluggedDisableStartOnBootPatch,
            youtubeTvUnpluggedGmsCoreSupportPatch,
            youtubeTvUnpluggedCustomAppNamePatch,
            youtubeTvUnpluggedChangePackageNamePatch,
            youtubeTvUnpluggedOledBurnInChannelBugDimPatch,
            youtubeTvUnpluggedDpadChannelSurfDebouncePatch,
            youtubeTvUnpluggedNightModeVolumeLevelerPatch,
            youtubeTvUnpluggedHighContrastEpgTextPatch,
            youtubeTvUnpluggedSleepTimerAtvShutdownPatch,
            youtubeTvUnpluggedLowRamAtvCacheTrimPatch,
        )
        assertEquals(14, allPatches.size)
        assertEquals(14, allPatches.mapNotNull { it.name }.toSet().size)
    }

    @Test
    fun zeroRootAndHiddenApiPolicy() {
        val root = locateRepoRoot()
        val files = listOf(
            File(root, "patches/src/main/kotlin/app/zaxor/patches/youtubetvunplugged/YouTubeTvUnpluggedPatches.kt"),
            File(root, "patches/src/main/kotlin/app/zaxor/patches/youtubetvunplugged/YouTubeTvUnpluggedWaveVPatches.kt"),
            File(root, "extensions/youtubetvunplugged/src/main/java/app/zaxor/extension/youtubetvunplugged/YouTubeTvUnpluggedCore.java"),
            File(root, "extensions/youtubetvunplugged/src/main/java/app/zaxor/extension/youtubetvunplugged/YouTubeTvUnpluggedWaveVHelpers.java"),
        )
        for (f in files) {
            val txt = f.readText()
            assertFalse(txt.contains("HiddenApiBypass"))
            assertFalse(txt.contains("Runtime.getRuntime().exec"))
            assertFalse(txt.contains("SYSTEM_ALERT_WINDOW"))
        }
    }
}
