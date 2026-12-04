// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/ads/RemoveAdsPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for RemoveAdsPatch

package io.github.ryuuseiakira.locket.patches.locket.ads

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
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
        assertTrue(spoofSignaturePatch in removeAdsPatch.dependencies)
    }
}
