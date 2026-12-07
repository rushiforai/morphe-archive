// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/history/UnlockCatchUpPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for UnlockCatchUpPatch

package io.github.ryuuseiakira.locket.patches.locket.history

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UnlockCatchUpPatchTest {
    @Test
    fun `patch metadata, defaults, options, and dependencies are configured properly`() {
        assertEquals("Unlock Catch Up deck", unlockCatchUpPatch.name)
        assertTrue(unlockCatchUpPatch.default)
        assertEquals("com.locket.Locket", unlockCatchUpPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in unlockCatchUpPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in unlockCatchUpPatch.dependencies)
        assertEquals(false, unlockCatchUpPatch.options["alwaysOpenFromWidget"]?.default)
        assertTrue(unlockCatchUpPatch.description?.contains("default OFF") == true)
    }
}
