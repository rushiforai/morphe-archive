// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/FriendMutePatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit & real-bundle tests for consolidated FriendMutePatch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.patch.Option
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FriendMutePatchTest {

    @Test
    @Suppress("UNCHECKED_CAST")
    fun `patch metadata, category, dependencies, and options are configured properly`() {
        assertEquals("Friend muting (feed & notifications)", friendMutePatch.name)
        assertEquals(Constants.CATEGORY_FEED_PRIVACY, friendMutePatch.category)
        assertTrue(friendMutePatch.default)
        assertEquals("com.locket.Locket", friendMutePatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in friendMutePatch.dependencies)
        assertTrue(locketSettingsMenuPatch in friendMutePatch.dependencies)

        assertEquals(setOf("allowDirectMessages"), friendMutePatch.options.keys)
        val allowDmsOpt = friendMutePatch.options["allowDirectMessages"] as Option<Boolean>
        assertEquals(false, allowDmsOpt.default)
    }

    @Test
    fun `Kotlin shared IDs stay in parity with Java LocketPatchFeature and LocketPatchOption registry and queue FriendDirectorySync once`() {
        val repoRoot = checkNotNull(HbcTestFixtures.locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")
        val featureJava = File(extRoot, "LocketPatchFeature.java").readText()
        val optionJava = File(extRoot, "LocketPatchOption.java").readText()

        assertEquals("local_friend_mute", PatchFeatureId.LOCAL_FRIEND_MUTE)
        assertEquals("friend_notif_mute", PatchFeatureId.FRIEND_NOTIF_MUTE)
        assertEquals("friend_mute_allow_dms", PatchOptionId.FRIEND_MUTE_ALLOW_DMS)

        assertTrue(featureJava.contains("LOCAL_FRIEND_MUTE("))
        assertTrue(featureJava.contains("\"local_friend_mute\""))
        assertTrue(featureJava.contains("\"lp_local_friend_mute\""))
        assertTrue(featureJava.contains("\"toggleFriendHidden\""))
        assertTrue(featureJava.contains("\"Local friend feed mute\""))

        assertTrue(featureJava.contains("FRIEND_NOTIF_MUTE("))
        assertTrue(featureJava.contains("\"friend_notif_mute\""))
        assertTrue(featureJava.contains("\"lp_friend_notif_mute\""))
        assertTrue(featureJava.contains("\"Per-friend notification mute\""))

        assertTrue(optionJava.contains("FRIEND_MUTE_ALLOW_DMS("))
        assertTrue(optionJava.contains("\"friend_mute_allow_dms\""))
        assertTrue(optionJava.contains("\"lp_opt_friend_mute_allow_dms\""))

        val patchSrc = File(
            repoRoot,
            "patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/FriendMutePatch.kt",
        ).readText().substringAfter("execute {")
        val syncMatches = Regex("""HermesMutation\.FriendDirectorySync\b""").findAll(patchSrc).toList()
        assertEquals(
            1,
            syncMatches.size,
            "FriendMutePatch must queue HermesMutation.FriendDirectorySync exactly once.",
        )
    }

    @Test
    fun `LocalFriendMute, FriendDirectorySync, and CommandChannel relocate cleanly on real bundle`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()

        val result = HermesPatcher.patch(
            rawBundle,
            listOf(
                HermesMutation.CommandChannel,
                HermesMutation.FriendDirectorySync,
                HermesMutation.LocalFriendMute(
                    configKey = "toggleFriendHidden",
                    mutedUidsValueKey = "friendsMinusHidden",
                ),
            ),
        )
        assertValidSha1Footer(result.bytes)
        assertTrue(
            result.appliedSites.size >= 4,
            "Expected CommandChannel + FriendDirectorySync + LocalFriendMute Hermes sites (got ${result.appliedSites.size}).",
        )

        val patchedDoc = HbcDocument.parse(result.bytes)
        for (site in result.appliedSites.distinctBy { it.functionIndex }) {
            val meta = patchedDoc.readFunctionMeta(site.functionIndex)
            val code = patchedDoc.copySlice(meta.codeOffset, meta.codeSize)
            HbcValidator.validateFunction(patchedDoc, code, meta.frameSize, meta.highestReadCacheIndex)
        }
    }

    @Test
    fun `FriendDirectorySync and CommandChannel relocate cleanly solo on real bundle`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()

        val result = HermesPatcher.patch(
            rawBundle,
            listOf(
                HermesMutation.CommandChannel,
                HermesMutation.FriendDirectorySync,
            ),
        )
        assertValidSha1Footer(result.bytes)
        assertTrue(
            result.appliedSites.size >= 3,
            "Expected CommandChannel + FriendDirectorySync Hermes sites (got ${result.appliedSites.size}).",
        )

        val patchedDoc = HbcDocument.parse(result.bytes)
        for (site in result.appliedSites.distinctBy { it.functionIndex }) {
            val meta = patchedDoc.readFunctionMeta(site.functionIndex)
            val code = patchedDoc.copySlice(meta.codeOffset, meta.codeSize)
            HbcValidator.validateFunction(patchedDoc, code, meta.frameSize, meta.highestReadCacheIndex)
        }
    }

}
