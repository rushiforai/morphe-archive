// patches/src/test/kotlin/app/zaxor/patches/locket/ads/RemoveAdsPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for RemoveAdsPatch

package app.zaxor.patches.locket.ads

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RemoveAdsPatchTest {
    @Test
    fun `patch metadata, compatibility, and spoof dependency are configured properly`() {
        assertEquals("Remove ads", removeAdsPatch.name)
        assertTrue(removeAdsPatch.default)
        assertEquals(1, removeAdsPatch.compatibility?.size)
        assertEquals("com.locket.Locket", removeAdsPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in removeAdsPatch.dependencies)
    }
}
