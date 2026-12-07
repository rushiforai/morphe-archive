// patches/src/test/kotlin/app/zaxor/patches/locket/history/FixHistoryReactionsPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for FixHistoryReactionsPatch

package app.zaxor.patches.locket.history

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FixHistoryReactionsPatchTest {
    @Test
    fun `patch metadata, compatibility, category, and dependencies are configured properly`() {
        assertEquals("Fix reactions in History", fixHistoryReactionsPatch.name)
        assertTrue(fixHistoryReactionsPatch.default)
        assertEquals(Constants.CATEGORY_FEED_PRIVACY, fixHistoryReactionsPatch.category)
        assertEquals(1, fixHistoryReactionsPatch.compatibility?.size)
        assertEquals("com.locket.Locket", fixHistoryReactionsPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in fixHistoryReactionsPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in fixHistoryReactionsPatch.dependencies)
    }
}
