// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/UnsendDeletePatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for UnsendDeletePatch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UnsendDeletePatchTest {
    @Test
    fun `patch metadata, defaults, dependencies, and options are configured properly`() {
        assertEquals("Unsend & delete", unsendDeletePatch.name)
        assertTrue(unsendDeletePatch.default)
        assertEquals("com.locket.Locket", unsendDeletePatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in unsendDeletePatch.dependencies)
        assertTrue(locketSettingsMenuPatch in unsendDeletePatch.dependencies)
        assertEquals(setOf("skipConfirmation"), unsendDeletePatch.options.keys)
        assertEquals(false, unsendDeletePatch.options["skipConfirmation"]?.default)
    }
}
