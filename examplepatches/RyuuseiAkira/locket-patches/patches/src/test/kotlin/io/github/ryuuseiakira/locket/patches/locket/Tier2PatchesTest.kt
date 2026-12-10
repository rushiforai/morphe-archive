// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/Tier2PatchesTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for all 7 surviving Wave C Tier 2 patches & Studio Dialogs

package io.github.ryuuseiakira.locket.patches.locket

import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.camera.cameraCaptureStabilityPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.cameraExposureAndFocusPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.cameraViewfinderDefaultsPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.fixWeatherLocationOverlaysPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.highQualityMediaPatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.locket.ui.amoledBackdropThemePatch
import io.github.ryuuseiakira.locket.patches.locket.ui.hideUiClutterPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class Tier2PatchesTest {

    @Test
    fun `all 7 surviving and consolidated Wave C Tier 2 patches declare expected names, categories, defaults, compatibility, and dependencies`() {
        val specs = listOf(
            Triple(amoledBackdropThemePatch, "AMOLED black & custom backdrop theme", Constants.CATEGORY_APPEARANCE),
            Triple(cameraExposureAndFocusPatch, "Pro exposure (EV) & focus ring", Constants.CATEGORY_CAMERA_MEDIA),
            Triple(fixWeatherLocationOverlaysPatch, "Fix & spoof Weather & Location overlays", Constants.CATEGORY_CAPTIONS),
            Triple(cameraCaptureStabilityPatch, "Camera capture stability & speed", Constants.CATEGORY_CAMERA_MEDIA),
            Triple(highQualityMediaPatch, "High-quality media & JPEG uploads", Constants.CATEGORY_CAMERA_MEDIA),
            Triple(cameraViewfinderDefaultsPatch, "Camera viewfinder & orientation", Constants.CATEGORY_CAMERA_MEDIA),
            Triple(hideUiClutterPatch, "Hide UI clutter & prompts", Constants.CATEGORY_APPEARANCE),
        )
        assertEquals(7, specs.size)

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
    fun `option-bearing Tier 2 patches declare exact keys, defaults, and allowed value sets`() {
        // 1. AMOLED backdrop theme (1 option)
        val themeOpt = checkNotNull(amoledBackdropThemePatch.options["backdropThemePreset"])
        assertEquals("amoled_black", themeOpt.default)
        assertEquals(
            setOf(
                "amoled_black",
                "midnight_navy",
                "obsidian_gray",
                "rose_noir",
                "emerald_night",
                "warm_espresso",
                "royal_indigo",
            ),
            themeOpt.values?.values?.toSet(),
        )
        assertEquals(1, amoledBackdropThemePatch.options.size)

        // 2. Pro exposure (EV) & focus ring (3 core + 4 optical options added in Wave 6; frontCameraFilterPreset removed)
        assertEquals(0, cameraExposureAndFocusPatch.options["defaultExposureEvTenths"]?.default)
        assertEquals(true, cameraExposureAndFocusPatch.options["showExposureButton"]?.default)
        assertEquals(true, cameraExposureAndFocusPatch.options["showFocusRingHud"]?.default)
        assertFalse("frontCameraFilterPreset" in cameraExposureAndFocusPatch.options)
        assertEquals(7, cameraExposureAndFocusPatch.options.size)

        // 3. Consolidated Fix & spoof Weather & Location overlays (5 options)
        assertEquals(true, fixWeatherLocationOverlaysPatch.options["spoofWeatherEnabled"]?.default)
        assertEquals(22, fixWeatherLocationOverlaysPatch.options["spoofWeatherTempC"]?.default)
        val condOpt = checkNotNull(fixWeatherLocationOverlaysPatch.options["spoofWeatherCondition"])
        assertEquals("clear", condOpt.default)
        assertEquals(
            setOf("clear", "partly_cloudy", "cloudy", "rain", "heavy_rain", "thunderstorm", "snow", "fog"),
            condOpt.values?.values?.toSet(),
        )
        assertEquals(true, fixWeatherLocationOverlaysPatch.options["spoofWeatherDaylight"]?.default)
        assertEquals(false, fixWeatherLocationOverlaysPatch.options["spoofLocationEnabled"]?.default)
        assertEquals(5, fixWeatherLocationOverlaysPatch.options.size)

        // 4. Consolidated Camera capture stability & speed (1 option from Faster photo fallback)
        val jpegOpt = checkNotNull(cameraCaptureStabilityPatch.options["defaultCameraJpegQuality"])
        assertEquals(85, jpegOpt.default)
        assertEquals(setOf(75, 85, 92, 100), jpegOpt.values?.values?.toSet())
        assertEquals(1, cameraCaptureStabilityPatch.options.size)

        // 5. Consolidated Hide UI clutter & prompts (3 boolean options)
        assertEquals(true, hideUiClutterPatch.options["hideUpgradePrompts"]?.default)
        assertEquals(true, hideUiClutterPatch.options["hideRollcallBanners"]?.default)
        assertEquals(true, hideUiClutterPatch.options["hideHistoryFriendCard"]?.default)
        assertEquals(3, hideUiClutterPatch.options.size)

        // Option-less consolidated Camera viewfinder & orientation patch
        assertTrue(cameraViewfinderDefaultsPatch.options.isEmpty())
    }

    @Test
    fun `Tier 2 feature IDs, option IDs, and Studio Dialog wirings stay synced with Java extension`() {
        assertEquals("amoled_backdrop_theme", PatchFeatureId.AMOLED_BACKDROP_THEME)
        assertEquals("camera_exposure_focus", PatchFeatureId.CAMERA_EXPOSURE_FOCUS)
        assertEquals("weather_location_spoofer", PatchFeatureId.WEATHER_LOCATION_SPOOFER)
        assertEquals("cap_camera_photo_resolution", PatchFeatureId.CAP_CAMERA_PHOTO_RESOLUTION)
        assertEquals("faster_photo_fallback", PatchFeatureId.FASTER_PHOTO_FALLBACK)
        assertEquals("force_jpeg_uploads", PatchFeatureId.FORCE_JPEG_UPLOADS)
        assertEquals("camera_orientation_rotation", PatchFeatureId.CAMERA_ORIENTATION_ROTATION)
        assertEquals("camera_roll_home_preview", PatchFeatureId.CAMERA_ROLL_HOME_PREVIEW)
        assertEquals("hide_rollcall_banners", PatchFeatureId.HIDE_ROLLCALL_BANNERS)
        assertEquals("hide_history_friend_card", PatchFeatureId.HIDE_HISTORY_FRIEND_CARD)

        assertEquals("backdrop_theme_preset", PatchOptionId.BACKDROP_THEME_PRESET)
        assertEquals("camera_exposure_ev_tenths", PatchOptionId.CAMERA_EXPOSURE_EV_TENTHS)
        assertEquals("exposure_quick_toggle", PatchOptionId.EXPOSURE_QUICK_TOGGLE)
        assertEquals("focus_ring_hud", PatchOptionId.FOCUS_RING_HUD)
        assertEquals("vip_auto_save_enabled", PatchOptionId.VIP_AUTO_SAVE_ENABLED)
        assertEquals("vip_auto_save_subfolder", PatchOptionId.VIP_AUTO_SAVE_SUBFOLDER)
        assertEquals("spoof_weather_enabled", PatchOptionId.SPOOF_WEATHER_ENABLED)
        assertEquals("spoof_weather_temp_c", PatchOptionId.SPOOF_WEATHER_TEMP_C)
        assertEquals("spoof_weather_condition", PatchOptionId.SPOOF_WEATHER_CONDITION)
        assertEquals("spoof_weather_daylight", PatchOptionId.SPOOF_WEATHER_DAYLIGHT)
        assertEquals("spoof_location_enabled", PatchOptionId.SPOOF_LOCATION_ENABLED)
        assertEquals("camera_jpeg_quality_pct", PatchOptionId.CAMERA_JPEG_QUALITY_PCT)

        val repoRoot = checkNotNull(HbcTestFixtures.locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")
        val requiredHelpers = listOf(
            "LocketBackdropTheme.java",
            "LocketCameraProController.java",
            "LocketVipStore.java",
            "LocketVipDialog.java",
            "LocketOverlaySpooferDialog.java",
            "LocketDeletedMomentsStore.java",
        )
        for (name in requiredHelpers) {
            assertTrue(File(extRoot, name).isFile, "Expected $name to exist in Java extension.")
        }
        assertFalse(File(extRoot, "LocketAppIconManager.java").exists(), "LocketAppIconManager.java must be removed.")
        assertFalse(File(extRoot, "LocketAppIconDialog.java").exists(), "LocketAppIconDialog.java must be removed.")
        assertFalse(File(extRoot, "LocketStatsDialog.java").exists(), "LocketStatsDialog.java must be removed.")

        val dialogJava = File(extRoot, "LocketPatchesDialog.java").readText()
        assertFalse(dialogJava.contains("LocketAppIconDialog"), "LocketPatchesDialog must not reference LocketAppIconDialog.")
        assertFalse(dialogJava.contains("LocketStatsDialog"), "LocketPatchesDialog must not reference removed LocketStatsDialog.")
        assertTrue(dialogJava.contains("LocketVipDialog.show("), "LocketPatchesDialog must open LocketVipDialog.show.")
        assertTrue(dialogJava.contains("LocketOverlaySpooferDialog.show("), "LocketPatchesDialog must open LocketOverlaySpooferDialog.show.")

        val settingsJava = File(extRoot, "LocketPatchesSettings.java").readText()
        assertTrue(
            settingsJava.contains("isCameraFallbackJpegQualityOverridden()"),
            "LocketPatchesSettings must expose isCameraFallbackJpegQualityOverridden().",
        )
        assertTrue(
            settingsJava.contains("getCameraFallbackJpegQuality()"),
            "LocketPatchesSettings must expose getCameraFallbackJpegQuality().",
        )
    }

}
