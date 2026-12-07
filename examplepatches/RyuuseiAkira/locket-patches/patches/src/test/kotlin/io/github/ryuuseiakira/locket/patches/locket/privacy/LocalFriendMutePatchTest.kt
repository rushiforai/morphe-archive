// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/LocalFriendMutePatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for LocalFriendMutePatch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LocalFriendMutePatchTest {

    @Test
    fun `patch metadata, category, dependencies, and defaults are configured properly`() {
        assertEquals("Local friend feed mute", localFriendMutePatch.name)
        assertEquals(Constants.CATEGORY_FEED_PRIVACY, localFriendMutePatch.category)
        assertTrue(localFriendMutePatch.default)
        assertEquals("com.locket.Locket", localFriendMutePatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in localFriendMutePatch.dependencies)
        assertTrue(locketSettingsMenuPatch in localFriendMutePatch.dependencies)
        assertTrue(localFriendMutePatch.options.isEmpty())
    }

    @Test
    fun `Kotlin shared IDs stay in parity with Java LocketPatchFeature registry`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")
        val featureJava = File(extRoot, "LocketPatchFeature.java").readText()

        assertEquals("local_friend_mute", PatchFeatureId.LOCAL_FRIEND_MUTE)
        assertTrue(featureJava.contains("LOCAL_FRIEND_MUTE("))
        assertTrue(featureJava.contains("\"local_friend_mute\""))
        assertTrue(featureJava.contains("\"lp_local_friend_mute\""))
        assertTrue(featureJava.contains("\"toggleFriendHidden\""))
        assertTrue(featureJava.contains("\"Local friend feed mute\""))
    }

    @Test
    fun `LocalFriendMute relocates History and CatchUp visibility filters cleanly on real bundle`() {
        val bundlePath = System.getenv("LOCKET_BUNDLE_PATH")?.let(::File)?.takeIf(File::isFile) ?: return
        val rawBundle = bundlePath.readBytes()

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

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).canonicalFile
        repeat(4) {
            if (dir != null) {
                if (File(dir, "extensions/extension/src/main/java").isDirectory) {
                    return dir
                }
                val nested = File(dir, "locket-patches")
                if (File(nested, "extensions/extension/src/main/java").isDirectory) {
                    return nested
                }
            }
            dir = dir?.parentFile
        }
        return null
    }
}
