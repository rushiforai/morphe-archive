// patches/src/test/kotlin/app/zaxor/patches/locket/camera/UnmirrorSelfiePatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for UnmirrorSelfiePatch

package app.zaxor.patches.locket.camera

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UnmirrorSelfiePatchTest {
    @Test
    fun `patch metadata, default enabled state, and dependencies are configured properly`() {
        assertEquals("Unmirror front camera", unmirrorSelfiePatch.name)
        assertTrue(unmirrorSelfiePatch.default)
        assertEquals("com.locket.Locket", unmirrorSelfiePatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in unmirrorSelfiePatch.dependencies)
        assertTrue(locketSettingsMenuPatch in unmirrorSelfiePatch.dependencies)
        assertTrue(unmirrorSelfiePatch.description?.contains("defaults OFF") == true)
    }
}
