// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/DefaultStartTabPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for DefaultStartTabPatch

package io.github.ryuuseiakira.locket.patches.locket.ui

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DefaultStartTabPatchTest {
    @Test
    fun `patch metadata, defaults, options, and dependencies are configured properly`() {
        assertEquals("Default start tab", defaultStartTabPatch.name)
        assertTrue(defaultStartTabPatch.default)
        assertEquals("com.locket.Locket", defaultStartTabPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in defaultStartTabPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in defaultStartTabPatch.dependencies)
        assertEquals("camera", defaultStartTabPatch.options["defaultTab"]?.default)
    }

    @Test
    fun `DefaultStartTab relocates HomeTabs Navigator props and Home mount useEffect on real bundle`() {
        val bundlePath = System.getenv("LOCKET_BUNDLE_PATH")?.let(::File)?.takeIf(File::isFile) ?: return
        val rawBundle = bundlePath.readBytes()

        val result = HermesPatcher.patch(
            rawBundle,
            HermesMutation.DefaultStartTab(),
        )
        assertValidSha1Footer(result.bytes)
        assertEquals(2, result.appliedSites.size, "Expected 2 DefaultStartTab Hermes sites (HomeTabs + Home mount effect).")
    }
}
