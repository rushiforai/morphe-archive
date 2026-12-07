// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/AntiUnsendPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Anti-unsend patch metadata & real-bundle HBC verification

package io.github.ryuuseiakira.locket.patches.locket.privacy

import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AntiUnsendPatchTest {

    @Test
    fun `patch declares metadata and chat plus deleted Locket plus persistence options`() {
        assertEquals("Anti-unsend & keep deleted Lockets", antiUnsendPatch.name)
        assertEquals(Constants.CATEGORY_FEED_PRIVACY, antiUnsendPatch.category)
        assertTrue(antiUnsendPatch.default)
        assertEquals(true, antiUnsendPatch.options["keepUnsentMessages"]?.default)
        assertEquals(true, antiUnsendPatch.options["keepDeletedLockets"]?.default)
        assertEquals(true, antiUnsendPatch.options["showDeletedLocketBadge"]?.default)
        assertTrue("dmPersistenceMode" in antiUnsendPatch.options)
        assertTrue("autoDeleteHours" in antiUnsendPatch.options)
        assertTrue("showUnsentBadge" in antiUnsendPatch.options)
        assertEquals(6, antiUnsendPatch.options.size)
    }

    @Test
    fun `AntiUnsend rewrites all 7 DM vault and Group SQLite sites and composes with ExactTimestamps in both orders`() {
        val bundle = HbcTestFixtures.readRealBundleIfAvailable() ?: return
        val expectedSuffixes = setOf(
            "authSync",
            "dmClosure#0",
            "dmClosure#1",
            "dmModifyConversations",
            "dmReducerVault",
            "groupPageMessages",
            "groupRowMapper",
        )

        val exactThenAnti = HermesPatcher.patch(
            bundle,
            listOf(
                HermesMutation.ExactTimestamps(),
                HermesMutation.AntiUnsend(showBadge = true, defaultModeCode = 2, defaultRetentionHours = 168),
            ),
        )
        val antiSitesA = exactThenAnti.appliedSites.filter { it.label.startsWith("AntiUnsend") }
        assertEquals(7, antiSitesA.size)
        assertEquals(expectedSuffixes, antiSitesA.map { it.label.substringAfterLast(':') }.toSet())

        val antiThenExact = HermesPatcher.patch(
            bundle,
            listOf(
                HermesMutation.AntiUnsend(showBadge = true, defaultModeCode = 2, defaultRetentionHours = 168),
                HermesMutation.ExactTimestamps(),
            ),
        )
        val antiSitesB = antiThenExact.appliedSites.filter { it.label.startsWith("AntiUnsend") }
        assertEquals(7, antiSitesB.size)
        assertEquals(expectedSuffixes, antiSitesB.map { it.label.substringAfterLast(':') }.toSet())
    }
}
