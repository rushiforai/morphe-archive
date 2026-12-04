// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/shared/ExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Cross-check contract tests between Kotlin patches and Java LocketPatchFeature registry

package io.github.ryuuseiakira.locket.patches.shared

import io.github.ryuuseiakira.locket.patches.locket.ads.removeAdsPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.defaultBackCameraPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.fasterCameraShutterPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.highQualityMediaPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.unlimitedCaptionsPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.unlockOverlaysPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.unmirrorSelfiePatch
import io.github.ryuuseiakira.locket.patches.locket.camera.videoUploadPatch
import io.github.ryuuseiakira.locket.patches.locket.gold.locketGoldRingPatch
import io.github.ryuuseiakira.locket.patches.locket.gold.unlockGoldPatch
import io.github.ryuuseiakira.locket.patches.locket.history.fixHistoryReactionsPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.chatGhostModePatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.disableTrackingPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.ghostModePatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.screenshotPrivacyPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.unsendDeletePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.locket.share.removeShareWatermarksPatch
import io.github.ryuuseiakira.locket.patches.locket.share.saveMomentsPatch
import io.github.ryuuseiakira.locket.patches.locket.ui.backgroundBlurPatch
import io.github.ryuuseiakira.locket.patches.locket.ui.disableHapticsPatch
import io.github.ryuuseiakira.locket.patches.locket.ui.hideUpgradePromptsPatch
import io.github.ryuuseiakira.locket.patches.locket.updates.bypassForcedUpdatesPatch
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ExtensionSyncTest {

    private val allPatches = listOf(
        locketSettingsMenuPatch,
        unlockGoldPatch,
        locketGoldRingPatch,
        backgroundBlurPatch,
        disableHapticsPatch,
        fasterCameraShutterPatch,
        removeShareWatermarksPatch,
        videoUploadPatch,
        defaultBackCameraPatch,
        highQualityMediaPatch,
        unlockOverlaysPatch,
        saveMomentsPatch,
        unlimitedCaptionsPatch,
        unmirrorSelfiePatch,
        ghostModePatch,
        chatGhostModePatch,
        unsendDeletePatch,
        screenshotPrivacyPatch,
        removeAdsPatch,
        hideUpgradePromptsPatch,
        bypassForcedUpdatesPatch,
        disableTrackingPatch,
        fixHistoryReactionsPatch,
    )

    @Test
    fun `every patch declares a non-blank category, enabled default, and Locket compatibility`() {
        val allowedCategories = setOf(
            Constants.CATEGORY_SETTINGS,
            Constants.CATEGORY_GOLD_APPEARANCE,
            Constants.CATEGORY_CAMERA_MEDIA,
            Constants.CATEGORY_FEED_PRIVACY,
        )
        assertEquals(23, allPatches.size)
        for (patch in allPatches) {
            assertFalse(patch.name.isNullOrBlank(), "Patch name must not be blank.")
            assertFalse(patch.description.isNullOrBlank(), "Patch ${patch.name} missing description.")
            assertTrue(patch.default, "Patch ${patch.name} must be enabled by default.")
            assertTrue(
                patch.category in allowedCategories,
                "Patch ${patch.name} has unexpected category: ${patch.category}",
            )
            assertEquals(
                "com.locket.Locket",
                patch.compatibility?.singleOrNull()?.packageName,
                "Patch ${patch.name} compatibility mismatch.",
            )
        }
    }

    @Test
    fun `patch feature IDs, runtime config keys, and DEX hooks stay 1-to-1 with LocketPatchFeature`() {
        val repoRoot = locateRepoRoot() ?: return
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket")
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")

        val featureJava = File(extRoot, "LocketPatchFeature.java").readText()
        val settingsJava = File(extRoot, "LocketPatchesSettings.java").readText()
        val runtimeJava = File(extRoot, "LocketPatchesRuntime.java").readText()

        val patchSources = patchesRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .map { it.name to it.readText() }
            .toList()
        assertEquals(23, patchSources.size, "Expected 23 Kotlin patch files.")

        // 1. Parse all enum feature IDs and runtimeConfigKeys from LocketPatchFeature.java.
        val enumEntryRegex = Regex(
            """[A-Z0-9_]+\(\s*"([^"]+)",\s*"([^"]+)",\s*(?:"([^"]+)"|null),\s*(?:"([^"]+)"|null),\s*(true|false)""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val javaFeatureEntries = enumEntryRegex.findAll(featureJava).toList()
        val javaFeatureIds = javaFeatureEntries.map { it.groupValues[1] }.toSet()
        val javaConfigKeys = javaFeatureEntries.mapNotNull { it.groupValues[4].takeIf(String::isNotEmpty) }.toSet()
        assertEquals(23, javaFeatureIds.size, "Expected 23 feature entries in LocketPatchFeature.java.")

        // 2. Every PatchFeatureId.* constant matches a LocketPatchFeature.id 1-to-1.
        val kotlinFeatureIds = setOf(
            PatchFeatureId.UNLOCK_GOLD,
            PatchFeatureId.GOLD_RING,
            PatchFeatureId.GOLD_BADGE,
            PatchFeatureId.BACKGROUND_BLUR,
            PatchFeatureId.DISABLE_HAPTICS,
            PatchFeatureId.FAST_CAMERA,
            PatchFeatureId.REMOVE_WATERMARKS,
            PatchFeatureId.VIDEO_UPLOAD,
            PatchFeatureId.DEFAULT_BACK_CAMERA,
            PatchFeatureId.HIGH_QUALITY_MEDIA,
            PatchFeatureId.UNLOCK_OVERLAYS,
            PatchFeatureId.SAVE_MOMENTS,
            PatchFeatureId.UNLIMITED_CAPTIONS,
            PatchFeatureId.UNMIRROR_SELFIE,
            PatchFeatureId.GHOST_MODE,
            PatchFeatureId.CHAT_GHOST_MODE,
            PatchFeatureId.UNSEND_DELETE,
            PatchFeatureId.SCREENSHOT_PRIVACY,
            PatchFeatureId.REMOVE_ADS,
            PatchFeatureId.HIDE_UPSELLS,
            PatchFeatureId.BYPASS_UPDATES,
            PatchFeatureId.DISABLE_TRACKING,
            PatchFeatureId.FIX_HISTORY_REACTIONS,
        )
        assertEquals(javaFeatureIds, kotlinFeatureIds, "Kotlin PatchFeatureId must match Java LocketPatchFeature 1-to-1.")

        // 3. Every feature ID is marked applied in some Kotlin patch.
        val markedConsts = Regex("""markFeatureAppliedInMainApplication\(PatchFeatureId\.([A-Z0-9_]+)\)""")
            .findAll(patchSources.joinToString("\n") { it.second })
            .map { it.groupValues[1] }
            .toSet()
        assertEquals(23, markedConsts.size, "All 23 PatchFeatureId constants must be marked applied by patches.")

        // 4. Every configKey used in runtime-guarded Hermes mutations is declared in LocketPatchFeature.
        val guardKeyRegex = Regex(
            """(?:GuardWithRNFBConfig|GuardIntWithRNFBConfig|GuardDoubleWithRNFBConfig|UpgradeCameraQualityAndVideoConfig|UnlockAllCaptionOverlays|UnlockMomentSavingAndSharing|GuardChatReadReceipts|UnlockUnsendAndDelete|UnlockUnlimitedCaptions|UnmirrorFrontCameraSelfie|ForceGoldAvatarRing|ForceSelfGoldBadge)\([^)]*configKey\s*=\s*"([^"]+)"""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val usedConfigKeys = patchSources.flatMap { (_, text) ->
            guardKeyRegex.findAll(text).map { it.groupValues[1] }
        }.toSet()
        assertEquals(javaConfigKeys, usedConfigKeys, "Hermes runtime config keys must match LocketPatchFeature.java 1-to-1.")

        // 5. Verify unified DEX bridge methods exist on LocketPatchesSettings and LocketPatchesRuntime.
        assertTrue(settingsJava.contains("public static void markApplied(String featureId)"))
        assertTrue(settingsJava.contains("public static boolean isActive(String featureId)"))
        assertTrue(runtimeJava.contains("public static void addConfigConstants(Map values)"))

        // 6. Verify default-OFF / default-ON settings contract across opt-in and always-on features.
        val defaultsById = javaFeatureEntries.associate { it.groupValues[1] to (it.groupValues[5] == "true") }
        assertEquals(false, defaultsById["gold_badge"], "Gold heart badge must default OFF in Settings.")
        assertEquals(false, defaultsById["ghost_mode"], "Ghost mode must default OFF in Settings.")
        assertEquals(false, defaultsById["disable_haptics"], "Disable haptic feedback must default OFF in Settings.")
        assertEquals(false, defaultsById["chat_ghost_mode"], "Chat ghost mode must default OFF in Settings.")
        assertEquals(false, defaultsById["unmirror_selfie"], "Unmirror front camera must default OFF in Settings.")
        assertEquals(true, defaultsById["gold_ring"], "Gold avatar ring must default ON in Settings.")
        assertEquals(true, defaultsById["unlock_gold"], "Unlock Gold must default ON in Settings.")
        assertEquals(true, defaultsById["high_quality_media"], "High-quality media must default ON in Settings.")
        assertEquals(true, defaultsById["unlock_overlays"], "Unlock overlays must default ON in Settings.")
        assertEquals(true, defaultsById["save_moments"], "Save & share any moment must default ON in Settings.")
        assertEquals(true, defaultsById["unlimited_captions"], "Unlimited captions must default ON in Settings.")
        assertEquals(true, defaultsById["unsend_delete"], "Unsend & delete must default ON in Settings.")
        assertEquals(true, defaultsById["screenshot_privacy"], "Screenshot privacy must default ON in Settings.")
    }

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).canonicalFile
        repeat(4) {
            if (dir != null && File(dir, "extensions/extension/src/main/java").isDirectory) {
                return dir
            }
            dir = dir?.parentFile
        }
        return null
    }
}
