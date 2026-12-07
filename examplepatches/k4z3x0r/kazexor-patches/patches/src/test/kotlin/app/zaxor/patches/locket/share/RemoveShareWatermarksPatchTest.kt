// patches/src/test/kotlin/app/zaxor/patches/locket/share/RemoveShareWatermarksPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for RemoveShareWatermarksPatch

package app.zaxor.patches.locket.share

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RemoveShareWatermarksPatchTest {
    @Test
    fun `patch metadata and default enabled state are configured properly`() {
        assertEquals("Remove share watermarks", removeShareWatermarksPatch.name)
        assertTrue(removeShareWatermarksPatch.default)
        assertEquals(1, removeShareWatermarksPatch.compatibility?.size)
        assertEquals("com.locket.Locket", removeShareWatermarksPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in removeShareWatermarksPatch.dependencies)
    }
}
