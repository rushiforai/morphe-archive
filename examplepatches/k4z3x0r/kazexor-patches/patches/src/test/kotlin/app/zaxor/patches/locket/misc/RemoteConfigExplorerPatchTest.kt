// patches/src/test/kotlin/app/zaxor/patches/locket/misc/RemoteConfigExplorerPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for RemoteConfigExplorerPatch

package app.zaxor.patches.locket.misc

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RemoteConfigExplorerPatchTest {
    @Test
    fun `patch metadata, defaults, and dependencies are configured properly`() {
        assertEquals("Remote Config explorer", remoteConfigExplorerPatch.name)
        assertTrue(remoteConfigExplorerPatch.default)
        assertEquals("com.locket.Locket", remoteConfigExplorerPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in remoteConfigExplorerPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in remoteConfigExplorerPatch.dependencies)
    }
}
