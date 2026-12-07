// patches/src/test/kotlin/app/zaxor/patches/locket/updates/BypassForcedUpdatesPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for BypassForcedUpdatesPatch

package app.zaxor.patches.locket.updates

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BypassForcedUpdatesPatchTest {
    @Test
    fun `patch metadata, compatibility, and spoof dependency are configured properly`() {
        assertEquals("Bypass forced updates", bypassForcedUpdatesPatch.name)
        assertTrue(bypassForcedUpdatesPatch.default)
        assertEquals(1, bypassForcedUpdatesPatch.compatibility?.size)
        assertEquals("com.locket.Locket", bypassForcedUpdatesPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in bypassForcedUpdatesPatch.dependencies)
    }
}
