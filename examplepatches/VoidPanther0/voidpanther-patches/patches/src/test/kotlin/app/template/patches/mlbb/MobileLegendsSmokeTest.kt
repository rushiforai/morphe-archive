package app.template.patches.mlbb

import app.template.patches.mlbb.analytics.disableFirebaseAnalyticsCollectionPatch
import app.template.patches.mlbb.analytics.disableFirebaseAnalyticsLoggingPatch
import app.template.patches.mlbb.display.unlockHighestRefreshRatePatch
import app.template.patches.mlbb.settings.mlbbPatchSettingsPatch
import app.template.patches.mlbb.update.disableInAppUpdatePromptPatch
import app.template.patches.shared.Constants
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MobileLegendsSmokeTest {
    @Test
    fun `mobile legends compatibility metadata is exact and experimental`(@TempDir tempDir: Path) {
        val target = Constants.COMPATIBILITY_MOBILE_LEGENDS.targets.single()
        assertEquals("Mobile Legends: Bang Bang", Constants.COMPATIBILITY_MOBILE_LEGENDS.name)
        assertEquals("com.mobile.legends", Constants.COMPATIBILITY_MOBILE_LEGENDS.packageName)
        assertEquals("2.2.38.12583", target.version)
        assertEquals(21, target.minSdk)
        assertTrue(target.isExperimental)
        assertTrue(tempDir.toFile().exists())
    }

    @Test
    fun `mobile legends patch objects load`(@TempDir tempDir: Path) {
        val patches = listOf(
            mlbbPatchSettingsPatch,
            unlockHighestRefreshRatePatch,
            disableFirebaseAnalyticsLoggingPatch,
            disableFirebaseAnalyticsCollectionPatch,
            disableInAppUpdatePromptPatch,
        )

        assertEquals(5, patches.size)
        assertTrue(patches.all { it.name?.isNotBlank() == true })
        assertTrue(patches.all { it.description?.trimEnd()?.endsWith(".") == true })
        assertEquals(true, patches.first().default)
        assertTrue(patches.all { it == patches.first() || it.default == false })
        assertTrue(tempDir.resolve("ok").toString().isNotEmpty())
    }

    @Test
    fun `mobile legends patch package has 50 plus patches`(@TempDir tempDir: Path) {
        val patchDir = java.io.File("src/main/kotlin/app/template/patches/mlbb")
        val files = patchDir.walkTopDown().filter { it.isFile && it.name.endsWith("Patch.kt") }.toList()
        assertTrue(files.size >= 50, "Expected >= 50 MLBB patch files, got ${'$'}{files.size}")
        assertTrue(tempDir.toString().isNotEmpty())
    }
}
