// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/misc/StreakNudgeSilencerPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for StreakNudgeSilencerPatch

package io.github.ryuuseiakira.locket.patches.locket.misc

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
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
        assertTrue(spoofSignaturePatch in streakNudgeSilencerPatch.dependencies)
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
