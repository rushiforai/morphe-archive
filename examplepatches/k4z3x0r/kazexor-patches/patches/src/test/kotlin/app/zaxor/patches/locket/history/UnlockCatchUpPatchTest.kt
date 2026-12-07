// patches/src/test/kotlin/app/zaxor/patches/locket/history/UnlockCatchUpPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for UnlockCatchUpPatch

package app.zaxor.patches.locket.history

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UnlockCatchUpPatchTest {
    @Test
    fun `patch metadata, defaults, options, and dependencies are configured properly`() {
        assertEquals("Unlock Catch Up deck", unlockCatchUpPatch.name)
        assertTrue(unlockCatchUpPatch.default)
        assertEquals("com.locket.Locket", unlockCatchUpPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in unlockCatchUpPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in unlockCatchUpPatch.dependencies)
        assertEquals(false, unlockCatchUpPatch.options["alwaysOpenFromWidget"]?.default)
    }
}
