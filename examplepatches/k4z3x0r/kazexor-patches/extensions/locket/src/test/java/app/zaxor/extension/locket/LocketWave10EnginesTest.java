// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketWave10EnginesTest.java
// Java / JUnit 4 (JVM) / Pure-JVM unit tests for all Wave 10 engines, caption filters & bilingual i18n

package app.zaxor.extension.locket;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class LocketWave10EnginesTest {

    @Test
    public void cameraHardwareProParsesStopsFormatsTelemetryAndClampsZoom() {
        assertArrayEquals(
                new double[]{0.5d, 1.0d, 2.0d, 3.0d, 5.0d, 8.0d},
                LocketCameraHardwarePro.parseQuickZoomStops("0.5x, 1, 2×, 2, 3, 5, 8, 10"),
                0.001d
        );
        assertArrayEquals(
                new double[]{0.5d, 1.0d, 2.0d, 3.0d, 5.0d},
                LocketCameraHardwarePro.parseQuickZoomStops("invalid"),
                0.001d
        );
        assertEquals(0.5d, LocketCameraHardwarePro.clampZoom(0.1d, 0.5d, 10.0d), 0.001d);
        assertEquals(10.0d, LocketCameraHardwarePro.clampZoom(99.0d, 0.5d, 10.0d), 0.001d);
        assertEquals(1.0d, LocketCameraHardwarePro.clampZoom(Double.NaN, 0.5d, 10.0d), 0.001d);

        assertEquals("0.5×", LocketCameraHardwarePro.formatZoomFactor(0.5d));
        assertEquals("1×", LocketCameraHardwarePro.formatZoomFactor(1.0d));
        assertEquals("2.5×", LocketCameraHardwarePro.formatZoomFactor(2.5d));

        assertEquals("1/125s", LocketCameraHardwarePro.formatShutterSpeed(0.008d));
        assertEquals("1.0s", LocketCameraHardwarePro.formatShutterSpeed(1.0d));
        assertEquals("--", LocketCameraHardwarePro.formatShutterSpeed(0d));

        LocketCameraHardwarePro.SensorTelemetry t = new LocketCameraHardwarePro.SensorTelemetry(
                400d, 1.0d / 120.0d, 1.7d, 24d, 2.0d, true, true, true, true, true, true
        );
        String strip = LocketCameraHardwarePro.formatTelemetryStrip(t);
        assertTrue(strip.contains("ISO 400"));
        assertTrue(strip.contains("1/120s"));
        assertTrue(strip.contains("f/1.7"));
        assertTrue(strip.contains("24mm"));
        assertTrue(strip.contains("NIGHT"));
        assertTrue(strip.contains("AE/AF"));

        // Issue #32 regression: Night Low-Light Boost defaults to OFF (opt-in) and startup skips
        // Camera2 controller.configure(...) whenever no hardware optical override is active.
        assertEquals("false", LocketPatchOption.OPTICAL_LOW_LIGHT_BOOST.defaultValue);
        assertFalse(LocketCameraHardwarePro.shouldApplyStartupOpticalConfig(true, false, false, false));
        assertFalse(LocketCameraHardwarePro.shouldApplyStartupOpticalConfig(false, true, true, true));
        assertTrue(LocketCameraHardwarePro.shouldApplyStartupOpticalConfig(true, true, false, false));

        // Issue #32 regression: clampNativeZoomRequest / clampZoomWhenRangeValid must NOT pin zoom
        // to 1.0 when CameraX ZoomState is uninitialized (1.0, 1.0), and must float-clamp valid ranges.
        assertEquals(3.0d, LocketCameraHardwarePro.clampZoomWhenRangeValid(3.0d, 1.0d, 1.0d), 0.0001d);
        assertEquals(0.6d, LocketCameraHardwarePro.clampZoomWhenRangeValid(0.6d, 1.0d, 1.0d), 0.0001d);
        assertEquals(0.6d, LocketCameraHardwarePro.clampZoomWhenRangeValid(0.5d, 0.6d, 15.9d), 0.0001d);
        assertEquals(15.9d, LocketCameraHardwarePro.clampZoomWhenRangeValid(25.0d, 0.6d, 15.9d), 0.0001d);
        assertEquals(3.0d, LocketCameraHardwarePro.clampZoomWhenRangeValid(3.0d, 0.6d, 15.9d), 0.0001d);
        assertEquals(1.0d, LocketCameraHardwarePro.clampZoomWhenRangeValid(Double.NaN, 0.6d, 15.9d), 0.0001d);
        assertEquals(1.0d, LocketCameraHardwarePro.clampZoomWhenRangeValid(-2.0d, 0.6d, 15.9d), 0.0001d);
        Object fakeUninitializedController = new Object() {
            @SuppressWarnings("unused")
            public double getMinZoom() { return 1.0d; }
            @SuppressWarnings("unused")
            public double getMaxZoom() { return 1.0d; }
        };
        assertEquals(3.0d, LocketCameraHardwarePro.clampNativeZoomRequest(fakeUninitializedController, 3.0d), 0.0001d);
        Object fakeMultiLensController = new Object() {
            @SuppressWarnings("unused")
            public double getMinZoom() { return 0.6d; }
            @SuppressWarnings("unused")
            public double getMaxZoom() { return 10.0d; }
        };
        assertEquals(0.6d, LocketCameraHardwarePro.clampNativeZoomRequest(fakeMultiLensController, 0.5d), 0.0001d);
        assertEquals(10.0d, LocketCameraHardwarePro.clampNativeZoomRequest(fakeMultiLensController, 15.9d), 0.0001d);
        assertEquals(2.5d, LocketCameraHardwarePro.clampNativeZoomRequest(fakeMultiLensController, 2.5d), 0.0001d);
    }

    @Test
    public void horizonSensorComputesRollAndLevelLockAccurately() {
        // Perfectly vertical upright portrait: ax=0, ay=9.81, az=0 -> 0 deg (level locked)
        float upright = LocketHorizonSensor.computeRollDegrees(0f, 9.81f, 0f);
        assertEquals(0f, upright, 0.05f);
        assertTrue(LocketHorizonSensor.isLevelLocked(upright));

        // Tilted 10 degrees
        float rad = (float) Math.toRadians(10.0);
        float tilted = LocketHorizonSensor.computeRollDegrees(
                (float) (9.81 * Math.sin(rad)), (float) (9.81 * Math.cos(rad)), 0f);
        assertEquals(10.0f, tilted, 0.1f);
        assertFalse(LocketHorizonSensor.isLevelLocked(tilted));

        // Flat table-top face up -> computeRollDegrees returns NaN, flat-lay bullseye locks cleanly
        float flat = LocketHorizonSensor.computeRollDegrees(0.1f, 0.1f, 9.8f);
        assertTrue(Float.isNaN(flat));
        assertFalse(LocketHorizonSensor.isLevelLocked(flat));
        assertTrue(LocketHorizonSensor.isFlatLayLevelLocked(0.01f, -0.01f));
        assertFalse(LocketHorizonSensor.isFlatLayLevelLocked(0.25f, 0.0f));
    }

    @Test
    public void dualCamEngineComputesSafePipRectsForAllCorners() {
        assertEquals(LocketDualCamEngine.CORNER_TOP_LEFT, LocketDualCamEngine.normalizeCorner("bogus"));
        assertEquals(LocketDualCamEngine.BORDER_GOLD_GLOW, LocketDualCamEngine.normalizeBorderStyle("bogus"));

        float[] tl = LocketDualCamEngine.computePipRect(1080, 1080, LocketDualCamEngine.CORNER_TOP_LEFT, 30);
        float[] br = LocketDualCamEngine.computePipRect(1080, 1080, LocketDualCamEngine.CORNER_BOTTOM_RIGHT, 30);
        assertEquals(4, tl.length);
        assertTrue("Top-left PiP must be in left half", tl[2] < 540f);
        assertTrue("Bottom-right PiP must be in right half", br[0] > 540f);
        assertTrue("Bottom-right PiP must stay above bottom caption safe area", br[3] <= 1080f - 140f);

        // Scale clamp 22..40%
        float[] tiny = LocketDualCamEngine.computePipRect(1000, 1000, LocketDualCamEngine.CORNER_TOP_RIGHT, 5);
        assertEquals(220f, tiny[2] - tiny[0], 0.5f);
        float[] huge = LocketDualCamEngine.computePipRect(1000, 1000, LocketDualCamEngine.CORNER_TOP_RIGHT, 90);
        assertEquals(400f, huge[2] - huge[0], 0.5f);
    }

    @Test
    public void storyCardRendererThemesAndLayoutMath() {
        assertEquals(5, LocketStoryCardRenderer.ALL_THEMES.length);
        assertEquals(LocketStoryCardRenderer.THEME_FROSTED_GLASS, LocketStoryCardRenderer.normalizeTheme("unknown"));
        assertEquals("AMOLED Đêm", LocketStoryCardRenderer.themeDisplayName(LocketStoryCardRenderer.THEME_AMOLED_MIDNIGHT, true));
        assertEquals("Leica Editorial", LocketStoryCardRenderer.themeDisplayName(LocketStoryCardRenderer.THEME_LEICA_EDITORIAL, false));

        float[] card = LocketStoryCardRenderer.computeCardRect(1080, 1920);
        assertEquals(4, card.length);
        float side = card[2] - card[0];
        assertEquals(side, card[3] - card[1], 0.5f);
        assertTrue(card[0] > 0f && card[2] < 1080f);
        assertTrue(card[1] > 300f && card[3] < 1600f);
    }

    @Test
    public void captionTemplatesStoreSanitizesDedupesAndCurates() {
        assertEquals(20, LocketCaptionTemplatesStore.getCuratedTemplates(true).size());
        assertEquals(15, LocketCaptionTemplatesStore.getCuratedTemplates(false).size());

        String cleaned = LocketCaptionTemplatesStore.sanitizeTemplate("  Hello\u001EWorld\nLine2  ");
        assertEquals("Hello World Line2", cleaned);

        String encoded = LocketCaptionTemplatesStore.serializeCustomTemplates(
                Arrays.asList("First ✨", "Second 🔥", "First ✨", "   ")
        );
        List<String> decoded = LocketCaptionTemplatesStore.parseCustomTemplates(encoded);
        assertEquals(Arrays.asList("First ✨", "Second 🔥"), decoded);
    }

    @Test
    public void captionPresetsUnlocksPollStreakStarSignAndAppliesGranularFilters() {
        String unlocked = LocketCaptionPresets.buildOverlayItemsJson(
                true, true, "", true,
                true, true, true,
                true, true, true, true, true, true
        );
        assertTrue("Poll caption must be injected", unlocked.contains("\"type\":\"poll\""));
        assertTrue("Streak caption must be injected", unlocked.contains("\"type\":\"streak\""));
        assertTrue("Star Sign caption must be injected", unlocked.contains("\"type\":\"star_sign\""));
        assertTrue("Music caption included", unlocked.contains("\"type\":\"music\""));
        assertTrue("Decorative Party Time included", unlocked.contains("caption:party_time"));

        String filtered = LocketCaptionPresets.buildOverlayItemsJson(
                false, false, "", false,
                false, false, false,
                false, true, true, false, false, false
        );
        assertFalse("Poll hidden when disabled", filtered.contains("\"type\":\"poll\""));
        assertFalse("Music filtered out", filtered.contains("\"type\":\"music\""));
        assertFalse("Review filtered out", filtered.contains("\"type\":\"review\""));
        assertFalse("Time filtered out", filtered.contains("\"type\":\"time\""));
        assertFalse("Decorative filtered out", filtered.contains("caption:party_time"));
        assertTrue("Weather preserved", filtered.contains("\"type\":\"weather\""));
        assertTrue("Location preserved", filtered.contains("\"type\":\"location\""));
    }

    @Test
    public void gridDrawableZoomBarAndEightIconCompactDrawerFitInsideViewfinder() {
        float[] bar = LocketGridDrawable.computeZoomBarRect(1080f, 1080f, 3.0f, 5);
        assertEquals(4, bar.length);
        assertTrue("Zoom bar within horizontal bounds", bar[0] >= 0f && bar[2] <= 1080f);
        assertTrue("Zoom bar within vertical bounds", bar[1] >= 0f && bar[3] <= 1080f);

        float[] capsule8 = LocketGridDrawable.computeDrawerCapsuleRect(1080f, 1080f, 3.0f, 8, 1f);
        assertEquals(4, capsule8.length);
        assertTrue("8-icon compact drawer fits cleanly inside viewfinder top", capsule8[1] >= 0f);
        assertTrue("8-icon compact drawer fits cleanly inside viewfinder bottom", capsule8[3] <= 1080f);
    }

    @Test
    public void wave10FeaturesAndOptionsHaveFullVietnameseTranslations() {
        LocketPatchFeature[] wave10Features = {
                LocketPatchFeature.INTERACTIVE_ZOOM_PICKER,
                LocketPatchFeature.NIGHT_BOOST_OPTICAL_PRO,
                LocketPatchFeature.VIRTUAL_HORIZON_HUD,
                LocketPatchFeature.POLL_STREAK_ZODIAC_CAPTIONS,
                LocketPatchFeature.DUAL_CAMERA_PIP,
                LocketPatchFeature.STORY_CARD_STUDIO,
                LocketPatchFeature.QUICK_TILE_SHORTCUTS,
                LocketPatchFeature.CAPTION_TEMPLATES_STUDIO,
                LocketPatchFeature.UNLOCK_GROUPS_ROLLCALL,
                LocketPatchFeature.GRANULAR_CAPTION_FILTERS,
        };
        LocketPatchOption[] wave10Options = {
                LocketPatchOption.ZOOM_PICKER_STOPS,
                LocketPatchOption.ZOOM_PICKER_SMOOTH_ANIM,
                LocketPatchOption.ZOOM_PICKER_QUICK_TOGGLE,
                LocketPatchOption.OPTICAL_LOW_LIGHT_BOOST,
                LocketPatchOption.OPTICAL_SMOOTH_AUTOFOCUS,
                LocketPatchOption.OPTICAL_DISTORTION_CORRECTION,
                LocketPatchOption.OPTICAL_TORCH_STRENGTH_PCT,
                LocketPatchOption.HORIZON_LEVEL_VISIBLE,
                LocketPatchOption.HORIZON_LEVEL_HAPTIC,
                LocketPatchOption.SENSOR_TELEMETRY_HUD,
                LocketPatchOption.CAMERA_DEBUG_OVERLAY_HUD,
                LocketPatchOption.CAPTION_INCLUDE_POLL,
                LocketPatchOption.CAPTION_INCLUDE_STREAK,
                LocketPatchOption.CAPTION_INCLUDE_STAR_SIGN,
                LocketPatchOption.DUAL_CAM_CORNER,
                LocketPatchOption.DUAL_CAM_BORDER_STYLE,
                LocketPatchOption.DUAL_CAM_PIP_SCALE_PCT,
                LocketPatchOption.DUAL_CAM_SWAP_MAIN_PIP,
                LocketPatchOption.STORY_CARD_THEME,
                LocketPatchOption.GROUPS_USER_LIMIT_CAP,
                LocketPatchOption.CAPTION_SHOW_MUSIC,
                LocketPatchOption.CAPTION_SHOW_WEATHER,
                LocketPatchOption.CAPTION_SHOW_LOCATION,
                LocketPatchOption.CAPTION_SHOW_REVIEW,
                LocketPatchOption.CAPTION_SHOW_TIME,
                LocketPatchOption.CAPTION_SHOW_DECORATIVE,
        };

        Locale prev = Locale.getDefault();
        try {
            Locale.setDefault(new Locale("vi", "VN"));
            for (LocketPatchFeature f : wave10Features) {
                String viTitle = LocketI18n.featureTitle(f);
                String viSub = LocketI18n.featureSubtitle(f);
                assertNotNull(viTitle);
                assertNotNull(viSub);
                assertFalse("Missing VI feature title for " + f, viTitle.equals(f.title));
                assertFalse("Missing VI feature subtitle for " + f, viSub.equals(f.subtitle));
            }
            for (LocketPatchOption o : wave10Options) {
                String viTitle = LocketI18n.optionTitle(o);
                String viSub = LocketI18n.optionSubtitle(o);
                assertNotNull(viTitle);
                assertNotNull(viSub);
                assertFalse("Missing VI option title for " + o, viTitle.equals(o.title));
                assertFalse("Missing VI option subtitle for " + o, viSub.equals(o.subtitle));
            }
        } finally {
            Locale.setDefault(prev);
        }
    }
}
