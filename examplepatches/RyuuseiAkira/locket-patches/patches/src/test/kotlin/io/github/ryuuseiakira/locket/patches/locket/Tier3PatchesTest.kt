// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/Tier3PatchesTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for unified No-Crop photos & videos, merged Custom Captions, Tools UI & English-only cleanup

package io.github.ryuuseiakira.locket.patches.locket

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.camera.noCropGalleryFitPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.unlockOverlaysPatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class Tier3PatchesTest {

    @Test
    fun `unified No-Crop photos and videos and Unlock all caption overlays declare expected metadata and dependencies`() {
        val specs = listOf(
            Triple(noCropGalleryFitPatch, "No-Crop photos & videos", Constants.CATEGORY_CAMERA_MEDIA),
            Triple(unlockOverlaysPatch, "Unlock all caption overlays", Constants.CATEGORY_CAPTIONS),
        )
        for ((patch, expectedName, expectedCategory) in specs) {
            assertEquals(expectedName, patch.name)
            assertFalse(patch.description.isNullOrBlank(), "Patch $expectedName missing description.")
            assertTrue(patch.default, "Patch $expectedName must default to enabled at patch time.")
            assertEquals(expectedCategory, patch.category, "Patch $expectedName category mismatch.")

            val compat = patch.compatibility?.singleOrNull()
            assertEquals("com.locket.Locket", compat?.packageName, "Patch $expectedName package mismatch.")
            assertTrue(compat?.targets?.any { it.version == "1.247.3" } == true, "Missing 1.247.3 target on $expectedName.")
            assertTrue(compat?.targets?.any { it.version == "1.247.1" } == true, "Missing 1.247.1 target on $expectedName.")

            assertTrue(spoofSignaturePatch in patch.dependencies, "Patch $expectedName must depend on spoofSignaturePatch.")
            assertTrue(locketSettingsMenuPatch in patch.dependencies, "Patch $expectedName must depend on locketSettingsMenuPatch.")
        }
    }

    @Test
    fun `unified No-Crop photos and videos and Unlock all caption overlays declare exact option keys, defaults, and allowed sets`() {
        // 1. Unified No-Crop photos & videos (3 options: photoNoCrop, frameStyle, videoNoCropFit)
        assertEquals(true, noCropGalleryFitPatch.options["photoNoCrop"]?.default)
        val fitOpt = checkNotNull(noCropGalleryFitPatch.options["frameStyle"])
        assertEquals("blur_fit", fitOpt.default)
        assertEquals(
            setOf("blur_fit", "polaroid_white", "polaroid_black", "polaroid_date", "cinema_matte"),
            fitOpt.values?.values?.toSet(),
        )
        assertEquals(true, noCropGalleryFitPatch.options["videoNoCropFit"]?.default)
        assertEquals(3, noCropGalleryFitPatch.options.size)

        // 2. Unlock all caption overlays (4 options: unlockMusicCaption, keepHolidayCaptions, customCaptionPresets, customPresets)
        assertEquals(true, unlockOverlaysPatch.options["unlockMusicCaption"]?.default)
        assertEquals(true, unlockOverlaysPatch.options["keepHolidayCaptions"]?.default)
        assertEquals(true, unlockOverlaysPatch.options["customCaptionPresets"]?.default)
        assertEquals("", unlockOverlaysPatch.options["customPresets"]?.default)
        assertEquals(4, unlockOverlaysPatch.options.size)
    }

    @Test
    fun `surviving photo and custom caption helpers stay synced while removed features and LocketI18n are purged`() {
        assertEquals("no_crop_gallery_fit", PatchFeatureId.NO_CROP_GALLERY_FIT)
        assertEquals("unlock_overlays", PatchFeatureId.UNLOCK_OVERLAYS)

        assertEquals("no_crop_photo_fit", PatchOptionId.NO_CROP_PHOTO_FIT)
        assertEquals("no_crop_fit_style", PatchOptionId.NO_CROP_FIT_STYLE)
        assertEquals("video_no_crop_fit", PatchOptionId.VIDEO_NO_CROP_FIT)
        assertEquals("custom_caption_presets", PatchOptionId.CUSTOM_CAPTION_PRESETS)

        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")

        val requiredHelpers = listOf(
            "LocketPhotoProcessor.java",
            "LocketCaptionPresets.java",
            "LocketCustomCaptionsDialog.java",
            "LocketBrandIcons.java",
            "LocketResultActivity.java",
        )
        for (name in requiredHelpers) {
            assertTrue(File(extRoot, name).isFile, "Expected $name to exist in Java extension.")
        }

        val removedHelpers = listOf(
            "LocketI18n.java",
            "LocketPhotoboothDialog.java",
            "LocketAppIconManager.java",
            "LocketAppIconDialog.java",
            "LocketStatsDialog.java",
        )
        for (name in removedHelpers) {
            assertFalse(File(extRoot, name).exists(), "$name must be completely deleted.")
        }

        // Verify zero remaining LocketI18n references across the entire Java extension.
        for (javaFile in extRoot.listFiles { f -> f.isFile && f.extension == "java" }.orEmpty()) {
            val text = javaFile.readText()
            assertFalse(text.contains("LocketI18n"), "${javaFile.name} must not reference removed LocketI18n.")
        }

        // Tools section & Custom Captions Studio wiring + pure normalizeForSearch inside LocketPatchesDialog.
        val dialogJava = File(extRoot, "LocketPatchesDialog.java").readText()
        assertFalse(dialogJava.contains("LocketPhotoboothDialog"), "LocketPatchesDialog must not reference LocketPhotoboothDialog.")
        assertTrue(dialogJava.contains("LocketCustomCaptionsDialog.show("), "LocketPatchesDialog must open LocketCustomCaptionsDialog.show.")
        assertTrue(dialogJava.contains("""ui.addSection(content, "TOOLS", toolsCard)"""), "LocketPatchesDialog must expose dedicated TOOLS section.")
        assertTrue(dialogJava.contains("static String normalizeForSearch("), "LocketPatchesDialog must host normalizeForSearch directly.")

        val settingsJava = File(extRoot, "LocketPatchesSettings.java").readText()
        assertTrue(
            settingsJava.contains("public static void setPatchCustomPresets(String"),
            "LocketPatchesSettings must expose setPatchCustomPresets(String).",
        )
        assertTrue(
            settingsJava.contains("public static boolean isVipAutoSaveActive()"),
            "LocketPatchesSettings must expose isVipAutoSaveActive().",
        )

        val runtimeJava = File(extRoot, "LocketPatchesRuntime.java").readText()
        assertFalse(
            runtimeJava.contains("extractLiveOverlayItemsJson"),
            "LocketPatchesRuntime must not retain dead extractLiveOverlayItemsJson (C1 moved live merging to LocketCaptionPresets.applyCustomCaptionsToRNFBValuesMap).",
        )
        val captionPresetsJava = File(extRoot, "LocketCaptionPresets.java").readText()
        assertTrue(
            captionPresetsJava.contains("public static void applyCustomCaptionsToRNFBValuesMap(Map"),
            "LocketCaptionPresets must expose applyCustomCaptionsToRNFBValuesMap(Map) for live UniversalFirebaseConfigModule.getAllValuesForApp merging.",
        )

        val unlockOverlaysPatchSrc = File(
            repoRoot,
            "patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/UnlockOverlaysPatch.kt",
        ).readText()
        assertTrue(
            unlockOverlaysPatchSrc.contains("hookRNFBGetAllValuesForCustomCaptions()"),
            "UnlockOverlaysPatch must wire live RNFB values-map merging via hookRNFBGetAllValuesForCustomCaptions().",
        )
        assertFalse(
            unlockOverlaysPatchSrc.contains("InjectCustomCaptionPresets"),
            "UnlockOverlaysPatch must not reference removed HermesMutation.InjectCustomCaptionPresets.",
        )

        val noCropPatchSrc = File(
            repoRoot,
            "patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/NoCropGalleryFitPatch.kt",
        ).readText()
        assertTrue(
            noCropPatchSrc.contains("ensurePreviewGridDrawableHooked("),
            "NoCropGalleryFitPatch must call ensurePreviewGridDrawableHooked(...) so standalone photo No-Crop never silently skips (H1).",
        )

        val optionPickerJava = File(extRoot, "LocketOptionPickerDialog.java").readText()
        assertTrue(
            optionPickerJava.contains("TYPE_NUMBER_FLAG_SIGNED"),
            "LocketOptionPickerDialog must allow signed integer entry (TYPE_NUMBER_FLAG_SIGNED) for negative minValue options.",
        )

        // Verify LocketPatchFeature has 5 aligned sections & 88 entries and LocketPatchOption has 102 entries.
        val featureJava = File(extRoot, "LocketPatchFeature.java").readText()
        val optionJava = File(extRoot, "LocketPatchOption.java").readText()
        val featureConsts = Regex(
            """([A-Z0-9_]+)\(\s*"[^"]+",\s*"[^"]+",\s*(?:"[^"]+"|null),\s*(?:"[^"]+"|null),\s*(?:true|false)""",
            RegexOption.DOT_MATCHES_ALL,
        ).findAll(featureJava).map { it.groupValues[1] }.toList()
        assertEquals(88, featureConsts.size, "Expected 88 enum constants in LocketPatchFeature.java.")

        val optionConsts = Regex(
            """([A-Z0-9_]+)\(\s*"[^"]+",\s*LocketPatchFeature\.[A-Z0-9_]+,\s*"[^"]+",\s*(?:"[^"]+"|null)""",
            RegexOption.DOT_MATCHES_ALL,
        ).findAll(optionJava).map { it.groupValues[1] }.toList()
        assertEquals(102, optionConsts.size, "Expected 102 enum constants in LocketPatchOption.java.")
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
