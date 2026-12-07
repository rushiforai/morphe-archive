// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/AppChatLockPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for AppChatLockPatch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AppChatLockPatchTest {
    @Test
    fun `patch metadata, defaults, options, and dependencies are configured properly`() {
        assertEquals("App & chat biometric lock", appChatLockPatch.name)
        assertTrue(appChatLockPatch.default)
        assertEquals("com.locket.Locket", appChatLockPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in appChatLockPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in appChatLockPatch.dependencies)
        assertEquals("both", appChatLockPatch.options["defaultScope"]?.default)
        assertEquals(60, appChatLockPatch.options["defaultTimeoutSec"]?.default)
    }

    @Test
    fun `AppChatLock relocates HomeTabs focus and active chat route guards on real bundle`() {
        val bundlePath = System.getenv("LOCKET_BUNDLE_PATH")?.let(::File)?.takeIf(File::isFile) ?: return
        val rawBundle = bundlePath.readBytes()

        val result = HermesPatcher.patch(
            rawBundle,
            listOf(
                HermesMutation.CommandChannel,
                HermesMutation.AppChatLock,
            ),
        )
        assertValidSha1Footer(result.bytes)
        assertEquals(4, result.appliedSites.size, "Expected 2 CommandChannel + 2 AppChatLock Hermes sites.")
    }
}
