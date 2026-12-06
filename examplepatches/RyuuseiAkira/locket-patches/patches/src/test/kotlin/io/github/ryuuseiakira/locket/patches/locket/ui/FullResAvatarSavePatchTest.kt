// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/FullResAvatarSavePatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Full-res avatar viewer & save patch metadata & real-bundle HBC verification

package io.github.ryuuseiakira.locket.patches.locket.ui

import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FullResAvatarSavePatchTest {

    @Test
    fun `patch declares metadata and defaults enabled`() {
        assertEquals("Full-res avatar viewer & save", fullResAvatarSavePatch.name)
        assertEquals(Constants.CATEGORY_FEED_PRIVACY, fullResAvatarSavePatch.category)
        assertTrue(fullResAvatarSavePatch.default)
    }

    @Test
    fun `FullResAvatarSave wraps AvatarV2InnerCircle profile_picture_url branch and composes with GoldRing`() {
        val bundle = HbcTestFixtures.readRealBundleIfAvailable() ?: return
        val result = HermesPatcher.patch(
            bundle,
            listOf(
                HermesMutation.ForceGoldAvatarRing(),
                HermesMutation.FullResAvatarSave,
            ),
        )
        val sites = result.appliedSites.filter { it.label == "FullResAvatarSave" }
        assertEquals(1, sites.size, "Expected 1 AvatarV2InnerCircle site.")
    }
}
