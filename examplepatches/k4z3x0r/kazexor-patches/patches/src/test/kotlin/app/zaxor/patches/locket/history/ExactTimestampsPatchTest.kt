// patches/src/test/kotlin/app/zaxor/patches/locket/history/ExactTimestampsPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for ExactTimestampsPatch

package app.zaxor.patches.locket.history

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExactTimestampsPatchTest {
    @Test
    fun `patch metadata, defaults, options, and dependencies are configured properly`() {
        assertEquals("Exact timestamps", exactTimestampsPatch.name)
        assertTrue(exactTimestampsPatch.default)
        assertEquals("com.locket.Locket", exactTimestampsPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in exactTimestampsPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in exactTimestampsPatch.dependencies)
        assertEquals(false, exactTimestampsPatch.options["use24Hour"]?.default)
        assertEquals(false, exactTimestampsPatch.options["alwaysShowInChat"]?.default)
    }
}
