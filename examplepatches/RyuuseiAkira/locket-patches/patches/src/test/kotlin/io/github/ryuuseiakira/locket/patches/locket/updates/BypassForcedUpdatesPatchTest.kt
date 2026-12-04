// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/updates/BypassForcedUpdatesPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for BypassForcedUpdatesPatch

package io.github.ryuuseiakira.locket.patches.locket.updates

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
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
        assertTrue(spoofSignaturePatch in bypassForcedUpdatesPatch.dependencies)
    }
}
