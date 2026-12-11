// patches/src/test/kotlin/app/zaxor/patches/locket/share/SaveMomentsPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for SaveMomentsPatch

package app.zaxor.patches.locket.share

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SaveMomentsPatchTest {
    @Test
    fun `patch metadata, default enabled state, and dependencies are configured properly`() {
        assertEquals(null, saveMomentsPatch.name)
        assertTrue(saveMomentsPatch.default)
        assertEquals("com.locket.Locket", saveMomentsPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in saveMomentsPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in saveMomentsPatch.dependencies)
        assertEquals(null, saveMomentsPatch.description)
    }
}
