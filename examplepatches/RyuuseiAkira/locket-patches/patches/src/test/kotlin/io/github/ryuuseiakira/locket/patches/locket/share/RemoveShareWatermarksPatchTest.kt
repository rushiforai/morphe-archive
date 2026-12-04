// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/share/RemoveShareWatermarksPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for RemoveShareWatermarksPatch

package io.github.ryuuseiakira.locket.patches.locket.share

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RemoveShareWatermarksPatchTest {
    @Test
    fun `patch metadata and opt-in default are configured properly`() {
        assertEquals("Remove share watermarks", removeShareWatermarksPatch.name)
        assertFalse(removeShareWatermarksPatch.default)
        assertEquals(1, removeShareWatermarksPatch.compatibility?.size)
        assertEquals("com.locket.Locket", removeShareWatermarksPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in removeShareWatermarksPatch.dependencies)
    }
}
