// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/misc/RemoteConfigExplorerPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for RemoteConfigExplorerPatch

package io.github.ryuuseiakira.locket.patches.locket.misc

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RemoteConfigExplorerPatchTest {
    @Test
    fun `patch metadata, defaults, and dependencies are configured properly`() {
        assertEquals("Remote Config explorer", remoteConfigExplorerPatch.name)
        assertTrue(remoteConfigExplorerPatch.default)
        assertEquals("com.locket.Locket", remoteConfigExplorerPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in remoteConfigExplorerPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in remoteConfigExplorerPatch.dependencies)
    }
}
