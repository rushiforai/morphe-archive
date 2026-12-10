// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/share/MomentSaveSharePatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit & real-bundle tests for consolidated MomentSaveSharePatch

package io.github.ryuuseiakira.locket.patches.locket.share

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

class MomentSaveSharePatchTest {

    @Test
    fun `patch metadata, category, dependencies, options, and defaults are configured properly`() {
        assertEquals("Moment saving, sharing & watermarks", momentSaveSharePatch.name)
        assertEquals(Constants.CATEGORY_CAMERA_MEDIA, momentSaveSharePatch.category)
        assertTrue(momentSaveSharePatch.default)
        assertEquals(1, momentSaveSharePatch.compatibility?.size)
        assertEquals("com.locket.Locket", momentSaveSharePatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in momentSaveSharePatch.dependencies)
        assertTrue(locketSettingsMenuPatch in momentSaveSharePatch.dependencies)
        assertTrue(momentSaveSharePatch.description?.contains("Toggle in Settings:") == true)
        assertTrue(momentSaveSharePatch.description?.contains("MP4") == true)
        assertEquals(setOf("vipAutoSave", "vipSubfolder"), momentSaveSharePatch.options.keys)
        assertEquals(false, momentSaveSharePatch.options["vipAutoSave"]?.default)
        assertEquals(true, momentSaveSharePatch.options["vipSubfolder"]?.default)
    }

    @Test
    fun `Kotlin shared IDs stay in parity with Java LocketPatchFeature and LocketPatchOption registry`() {
        val repoRoot = checkNotNull(HbcTestFixtures.locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")
        val featureJava = File(extRoot, "LocketPatchFeature.java").readText()
        val optionJava = File(extRoot, "LocketPatchOption.java").readText()

        assertEquals("save_moments", PatchFeatureId.SAVE_MOMENTS)
        assertEquals("remove_watermarks", PatchFeatureId.REMOVE_WATERMARKS)
        assertEquals("bulk_save_moments", PatchFeatureId.BULK_SAVE_MOMENTS)
        assertEquals("vip_auto_save_enabled", PatchOptionId.VIP_AUTO_SAVE_ENABLED)
        assertEquals("vip_auto_save_subfolder", PatchOptionId.VIP_AUTO_SAVE_SUBFOLDER)

        assertTrue(featureJava.contains("SAVE_MOMENTS("))
        assertTrue(featureJava.contains("\"save_moments\""))
        assertTrue(featureJava.contains("\"lp_save_moments\""))
        assertTrue(featureJava.contains("REMOVE_WATERMARKS("))
        assertTrue(featureJava.contains("\"remove_watermarks\""))
        assertTrue(featureJava.contains("\"lp_remove_watermarks\""))
        assertTrue(featureJava.contains("BULK_SAVE_MOMENTS("))
        assertTrue(featureJava.contains("\"bulk_save_moments\""))
        assertTrue(featureJava.contains("\"lp_bulk_save_moments\""))
        assertTrue(featureJava.contains("\"Bulk save moments\""))
        assertTrue(optionJava.contains("VIP_AUTO_SAVE_ENABLED("))
        assertTrue(optionJava.contains("VIP_AUTO_SAVE_SUBFOLDER("))
    }

    @Test
    fun `UnlockMomentSavingAndSharing, FriendDirectorySync, BulkSaveMoments, and CommandChannel relocate cleanly on real bundle`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()

        val result = HermesPatcher.patch(
            rawBundle,
            listOf(
                HermesMutation.CommandChannel,
                HermesMutation.UnlockMomentSavingAndSharing(
                    configKey = "android_history_share_config",
                ),
                HermesMutation.FriendDirectorySync,
                HermesMutation.BulkSaveMoments,
            ),
        )
        assertValidSha1Footer(result.bytes)
        assertTrue(
            result.appliedSites.size >= 7,
            "Expected CommandChannel + UnlockMomentSavingAndSharing + FriendDirectorySync + BulkSaveMoments sites (got ${result.appliedSites.size}).",
        )

        val patchedDoc = HbcDocument.parse(result.bytes)
        for (site in result.appliedSites.distinctBy { it.functionIndex }) {
            val meta = patchedDoc.readFunctionMeta(site.functionIndex)
            val code = patchedDoc.copySlice(meta.codeOffset, meta.codeSize)
            HbcValidator.validateFunction(patchedDoc, code, meta.frameSize, meta.highestReadCacheIndex)
        }
    }

}
