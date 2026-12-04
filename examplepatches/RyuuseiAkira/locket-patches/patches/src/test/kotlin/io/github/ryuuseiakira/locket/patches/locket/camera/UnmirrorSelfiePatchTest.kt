// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/UnmirrorSelfiePatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for UnmirrorSelfiePatch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UnmirrorSelfiePatchTest {
    @Test
    fun `patch metadata, default enabled state, and dependencies are configured properly`() {
        assertEquals("Unmirror front camera", unmirrorSelfiePatch.name)
        assertTrue(unmirrorSelfiePatch.default)
        assertEquals("com.locket.Locket", unmirrorSelfiePatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in unmirrorSelfiePatch.dependencies)
        assertTrue(locketSettingsMenuPatch in unmirrorSelfiePatch.dependencies)
        assertTrue(unmirrorSelfiePatch.description?.contains("defaults OFF") == true)
    }
}
