// patches/src/test/kotlin/app/zaxor/patches/locket/misc/StreakNudgeSilencerPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for StreakNudgeSilencerPatch

package app.zaxor.patches.locket.misc

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.HbcTestFixtures.assertValidSha1Footer
import app.zaxor.patches.locket.shared.hermes.HbcDocument
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.hermes.HermesPatcher
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StreakNudgeSilencerPatchTest {
    @Test
    fun `patch metadata, defaults, options, and dependencies are configured properly`() {
        assertEquals("Streak & nudge silencer", streakNudgeSilencerPatch.name)
        assertTrue(streakNudgeSilencerPatch.default)
        assertEquals("com.locket.Locket", streakNudgeSilencerPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in streakNudgeSilencerPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in streakNudgeSilencerPatch.dependencies)
        assertEquals(true, streakNudgeSilencerPatch.options["silenceDailyReminders"]?.default)
        assertEquals(true, streakNudgeSilencerPatch.options["silenceRollcallPrompts"]?.default)
        assertEquals(false, streakNudgeSilencerPatch.options["hideStreakCountersUi"]?.default)
    }

    @Test
    fun `StreakNudgeSilencer relocates NotificationPreferencesSheet gate and getStreakConfig on real bundle`() {
        val bundlePath = System.getenv("LOCKET_BUNDLE_PATH")?.let(::File)?.takeIf(File::isFile) ?: return
        val rawBundle = bundlePath.readBytes()

        val result = HermesPatcher.patch(
            rawBundle,
            HermesMutation.StreakNudgeSilencer(
                configKey = "streak_count",
                hideStreakCountersDefault = true,
                hideStreakCountersValueKey = "enableStreakRecord",
            ),
        )
        assertValidSha1Footer(result.bytes)
        assertEquals(2, result.appliedSites.size, "Expected 2 Hermes sites (getAvailableNotificationSettings + getStreakConfig).")

        val patchedDoc = HbcDocument.parse(result.bytes)
        val streakMeta = patchedDoc.readFunctionMeta(result.appliedSites[1].functionIndex)
        val streakCode = patchedDoc.copySlice(streakMeta.codeOffset, streakMeta.codeSize)
        assertTrue(streakCode.contains(HbcOpcodes.OP_LOAD_CONST_INT), "Expected LoadConstInt 999999 threshold in getStreakConfig.")
    }
}
