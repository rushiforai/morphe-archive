// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/CopyTextPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Long-press copy captions patch metadata & real-bundle HBC verification

package io.github.ryuuseiakira.locket.patches.locket.ui

import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CopyTextPatchTest {

    @Test
    fun `patch declares metadata and defaults enabled`() {
        assertEquals("Long-press copy captions", copyTextPatch.name)
        assertEquals(Constants.CATEGORY_FEED_PRIVACY, copyTextPatch.category)
        assertTrue(copyTextPatch.default)
    }

    @Test
    fun `CopyText rewrites DynamicAnimatedText and getBodyText and composes with UnlimitedCaptions`() {
        val bundle = HbcTestFixtures.readRealBundleIfAvailable() ?: return
        val result = HermesPatcher.patch(
            bundle,
            listOf(
                HermesMutation.UnlockUnlimitedCaptions(),
                HermesMutation.CopyText(),
            ),
        )
        val copySites = result.appliedSites.filter { it.label.startsWith("CopyText") }
        assertEquals(2, copySites.size, "Expected 2 CopyText sites (DynamicAnimatedText + getBodyText).")
        assertTrue(copySites.any { it.label.endsWith(":DynamicAnimatedText") })
        assertTrue(copySites.any { it.label.endsWith(":getBodyText") })
    }
}
