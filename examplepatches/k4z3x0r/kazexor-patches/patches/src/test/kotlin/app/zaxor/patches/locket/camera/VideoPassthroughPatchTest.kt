// patches/src/test/kotlin/app/zaxor/patches/locket/camera/VideoPassthroughPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for VideoPassthroughPatch

package app.zaxor.patches.locket.camera

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class VideoPassthroughPatchTest {
    @Test
    fun `patch metadata, default enabled state, and dependencies are configured properly`() {
        assertEquals("Lossless square video passthrough", videoPassthroughPatch.name)
        assertTrue(videoPassthroughPatch.default)
        assertEquals("com.locket.Locket", videoPassthroughPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in videoPassthroughPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in videoPassthroughPatch.dependencies)
    }
}
