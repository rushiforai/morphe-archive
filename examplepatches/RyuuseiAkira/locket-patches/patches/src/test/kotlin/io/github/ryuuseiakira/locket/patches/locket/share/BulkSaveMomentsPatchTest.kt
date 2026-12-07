// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/share/BulkSaveMomentsPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for BulkSaveMomentsPatch

package io.github.ryuuseiakira.locket.patches.locket.share

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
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

class BulkSaveMomentsPatchTest {

    @Test
    fun `patch metadata, category, dependencies, and defaults are configured properly`() {
        assertEquals("Bulk save moments", bulkSaveMomentsPatch.name)
        assertEquals(Constants.CATEGORY_CAMERA_MEDIA, bulkSaveMomentsPatch.category)
        assertTrue(bulkSaveMomentsPatch.default)
        assertEquals("com.locket.Locket", bulkSaveMomentsPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in bulkSaveMomentsPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in bulkSaveMomentsPatch.dependencies)
        assertEquals(setOf("vipAutoSave", "vipSubfolder"), bulkSaveMomentsPatch.options.keys)
        assertEquals(false, bulkSaveMomentsPatch.options["vipAutoSave"]?.default)
        assertEquals(true, bulkSaveMomentsPatch.options["vipSubfolder"]?.default)
    }

    @Test
    fun `Kotlin shared IDs stay in parity with Java LocketPatchFeature registry`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")
        val featureJava = File(extRoot, "LocketPatchFeature.java").readText()
        val optionJava = File(extRoot, "LocketPatchOption.java").readText()

        assertEquals("bulk_save_moments", PatchFeatureId.BULK_SAVE_MOMENTS)
        assertEquals("vip_auto_save_enabled", PatchOptionId.VIP_AUTO_SAVE_ENABLED)
        assertEquals("vip_auto_save_subfolder", PatchOptionId.VIP_AUTO_SAVE_SUBFOLDER)
        assertTrue(featureJava.contains("BULK_SAVE_MOMENTS("))
        assertTrue(featureJava.contains("\"bulk_save_moments\""))
        assertTrue(featureJava.contains("\"lp_bulk_save_moments\""))
        assertTrue(featureJava.contains("\"Bulk save moments\""))
        assertTrue(optionJava.contains("VIP_AUTO_SAVE_ENABLED("))
        assertTrue(optionJava.contains("VIP_AUTO_SAVE_SUBFOLDER("))
    }

    @Test
    fun `BulkSaveMoments relocates HistoryProvider moment snapshot and CommandChannel cleanly on real bundle`() {
        val bundlePath = System.getenv("LOCKET_BUNDLE_PATH")?.let(::File)?.takeIf(File::isFile) ?: return
        val rawBundle = bundlePath.readBytes()

        val result = HermesPatcher.patch(
            rawBundle,
            listOf(
                HermesMutation.CommandChannel,
                HermesMutation.FriendDirectorySync,
                HermesMutation.BulkSaveMoments,
            ),
        )
        assertValidSha1Footer(result.bytes)
        assertTrue(
            result.appliedSites.size >= 4,
            "Expected CommandChannel + FriendDirectorySync + BulkSaveMoments Hermes sites (got ${result.appliedSites.size}).",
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
