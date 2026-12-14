/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Collections;
import java.util.Map;

public class LocketNative223RegressionTest {

    @Test
    public void videoRecordingConfigUsesNestedSchemaAndClampsToNative223ParserBounds() {
        LocketPatchesSettings.markApplied(LocketPatchFeature.HIGH_QUALITY_MEDIA.id);
        LocketPatchesSettings.applyPatchDefault(LocketPatchOption.HQ_MAX_RECORDING_SEC.id + "=8");

        String eightSec = LocketNative223ConfigBridge.resolveOverride("android_camera_video_recording", null);
        assertEquals("{\"default\":{\"maximum_duration\":8000},\"gold\":{\"maximum_duration\":8000}}", eightSec);

        // Values > 10s must clamp to 10000ms so Locket 2.2.3's strict (500..10000) validator accepts them instead of reverting to 2500ms.
        LocketPatchesSettings.applyPatchDefault(LocketPatchOption.HQ_MAX_RECORDING_SEC.id + "=25");
        String clampedFallback = LocketNative223ConfigBridge.resolveOverride("android_camera_video_recording", null);
        assertEquals("{\"default\":{\"maximum_duration\":10000},\"gold\":{\"maximum_duration\":10000}}", clampedFallback);

        String stockNested = "{\"default\":{\"maximum_duration\":2500},\"gold\":{\"maximum_duration\":10000}}";
        String patched = LocketNative223ConfigBridge.resolveOverride("android_camera_video_recording", stockNested);
        assertTrue(patched.contains("\"default\":{\"maximum_duration\":10000}"));
        assertTrue(patched.contains("\"gold\":{\"maximum_duration\":10000}"));
    }

    @Test
    public void goldFeatureGatesAndOverrideMatchNative223Schema() {
        // When UNLOCK_LOCKET_GOLD is OFF (default), stock values must pass through untouched
        LocketNative223ConfigBridge.FeatureGate goldOff = f -> false;
        assertEquals("true", LocketNative223ConfigBridge.resolveOverrideWithGate("android_feature_gates_override", "true", goldOff));
        assertEquals("{}", LocketNative223ConfigBridge.resolveOverrideWithGate("feature_gates", "{}", goldOff));

        // When UNLOCK_LOCKET_GOLD is ON, android_feature_gates_override=false and feature_gates enables all 11 features
        LocketNative223ConfigBridge.FeatureGate goldOn = f -> f == LocketPatchFeature.UNLOCK_LOCKET_GOLD;
        assertEquals("false", LocketNative223ConfigBridge.resolveOverrideWithGate("android_feature_gates_override", "true", goldOn));
        assertEquals("true", LocketNative223ConfigBridge.resolveOverrideWithGate("android_gold_subscription_override", "false", goldOn));

        String gates = LocketNative223ConfigBridge.resolveOverrideWithGate("feature_gates", "{}", goldOn);
        assertTrue(gates.contains("\"video\":\"enabled\""));
        assertTrue(gates.contains("\"longer_video\":\"enabled\""));
        assertTrue(gates.contains("\"custom_widget_frames\":\"enabled\""));
        assertTrue(gates.contains("\"app_icon_picker\":\"enabled\""));
        assertTrue(gates.contains("\"camera_theme\":\"enabled\""));

        // Issue #83: React Native 1.247.3 RNFB RemoteConfigStore must inherit Gold feature gates cleanly.
        assertEquals("android_gold_subscription_override", LocketPatchFeature.UNLOCK_LOCKET_GOLD.runtimeConfigKey);
        assertTrue(LocketRemoteConfigStore.resolveEffectiveOverrides(Collections.emptyMap(), false, false).isEmpty());
        Map<String, String> rnGoldOnly = LocketRemoteConfigStore.resolveEffectiveOverrides(Collections.emptyMap(), false, true);
        assertEquals("true", rnGoldOnly.get("android_gold_subscription_override"));
        assertEquals("false", rnGoldOnly.get("android_feature_gates_override"));
        assertTrue(rnGoldOnly.get("feature_gates").contains("\"video\":\"enabled\""));
        assertTrue(rnGoldOnly.get("feature_gates").contains("\"custom_widget_frames\":\"enabled\""));
        assertTrue(rnGoldOnly.get("feature_gates").contains("\"app_icon_picker\":\"enabled\""));
        // Explicit manual override in Remote Config Explorer takes precedence over Gold defaults.
        Map<String, String> manualWins = LocketRemoteConfigStore.resolveEffectiveOverrides(
                Collections.singletonMap("gold_badge_enabled", "false"), true, true);
        assertEquals("false", manualWins.get("gold_badge_enabled"));
        assertEquals("true", manualWins.get("android_gold_subscription_override"));
    }

    @Test
    public void cleanWidgetBridgeAndWidgetImageFallbackAreNullSafe() {
        LocketCleanWidget.applyLeafRemoteViews(null);
        LocketCleanWidget.updateAppWidget(null, 1, null);
        assertEquals(0, LocketVipWidgetEngine.resolveWidgetImageId(null, "com.locket.Locket"));
        assertEquals(0, LocketVipWidgetEngine.resolveWidgetImageId(null, ""));
    }

    @Test
    public void recordingDurationOptionAlignsWithNative223ClampAndHostActivityFallback() {
        String prevHost = LocketLifecycle.getHostMainActivityClassName();
        try {
            LocketNative223ConfigBridge.resetObservedCallsForTest();
            LocketLifecycle.setHostMainActivityClassNameForTest("com.locket.Locket.MainActivity");
            assertEquals("com.locket.Locket.MainActivity", LocketLifecycle.getHostMainActivityClassName());
            assertEquals(60, LocketPatchOption.HQ_MAX_RECORDING_SEC.effectiveMaxValue(false));
            assertEquals(10, LocketPatchOption.HQ_MAX_RECORDING_SEC.effectiveMaxValue(true));
            LocketPatchOption.Preset[] nativePresets = LocketPatchOption.HQ_MAX_RECORDING_SEC.effectivePresets(true);
            for (LocketPatchOption.Preset preset : nativePresets) {
                assertTrue(Integer.parseInt(preset.value) <= 10);
            }

            LocketLifecycle.setHostMainActivityClassNameForTest("com.locket.app.MainActivity");
            assertEquals("com.locket.app.MainActivity", LocketLifecycle.getHostMainActivityClassName());
            LocketPatchesSettings.applyPatchDefault(LocketPatchOption.HQ_MAX_RECORDING_SEC.id + "=15");
            String formatted = LocketPatchesSettings.formatOptionValue(LocketPatchOption.HQ_MAX_RECORDING_SEC);
            assertTrue("Expected capped 10s display on Native 2.2.3+, got: " + formatted, formatted.startsWith("10 "));
            // Effective cap comparison: 10s stored on Native 2.2.3+ equals effective default cap (10s) and is not modified.
            assertEquals(10, Math.min(15, LocketPatchOption.HQ_MAX_RECORDING_SEC.effectiveMaxValue(true)));
            assertEquals(10, Math.min(10, LocketPatchOption.HQ_MAX_RECORDING_SEC.effectiveMaxValue(true)));
        } finally {
            LocketLifecycle.setHostMainActivityClassNameForTest(prevHost);
            LocketNative223ConfigBridge.resetObservedCallsForTest();
        }
    }

    @Test
    public void goldBadgeTogglePersistsLocallyWhenGoldActiveAndPassesThroughWhenOff() {
        LocketNative223ConfigBridge.FeatureGate goldOff = f -> false;
        LocketNative223ConfigBridge.FeatureGate goldOn = f -> f == LocketPatchFeature.UNLOCK_LOCKET_GOLD;
        LocketNative223ConfigBridge.resetLocalGoldBadgeForTest();
        try {
            // When UNLOCK_LOCKET_GOLD is OFF, toggle returns null (stock network path) and profile keeps stock value.
            assertNull(LocketNative223ConfigBridge.interceptGoldBadgeToggleWithGate(true, goldOff));
            assertFalse(LocketNative223ConfigBridge.resolveLocalGoldBadgeEnabledWithGate(false, goldOff));
            assertTrue(LocketNative223ConfigBridge.resolveLocalGoldBadgeEnabledWithGate(true, goldOff));

            // Before any local toggle, untouched stock value is preserved.
            assertFalse(LocketNative223ConfigBridge.resolveLocalGoldBadgeEnabledWithGate(false, goldOn));

            // Turning Gold Badge ON persists locally and returns Boolean.TRUE so switch never snaps back OFF (#116).
            assertEquals(Boolean.TRUE, LocketNative223ConfigBridge.interceptGoldBadgeToggleWithGate(true, goldOn));
            assertTrue(LocketNative223ConfigBridge.resolveLocalGoldBadgeEnabledWithGate(false, goldOn));

            // Disabling UNLOCK_LOCKET_GOLD falls back cleanly to stock value.
            assertFalse(LocketNative223ConfigBridge.resolveLocalGoldBadgeEnabledWithGate(false, goldOff));

            // Turning Gold Badge OFF explicitly persists false even if stock were true.
            assertEquals(Boolean.TRUE, LocketNative223ConfigBridge.interceptGoldBadgeToggleWithGate(false, goldOn));
            assertFalse(LocketNative223ConfigBridge.resolveLocalGoldBadgeEnabledWithGate(true, goldOn));
        } finally {
            LocketNative223ConfigBridge.resetLocalGoldBadgeForTest();
        }
    }

    @Test
    public void cameraV2ConfigUpgradesResolutionQualityBitrateAndSilentShutter() {
        String stock = "{\"photo\":{\"resolution\":\"VGA_4_3\",\"quality_prioritization\":\"SPEED\"},"
                + "\"video\":{\"resolution\":\"VGA_16_9\",\"bitrate_kbps\":1500,\"output_size\":480},"
                + "\"shutter_sound\":\"ON\","
                + "\"overrides\":[{\"label\":\"low_end\",\"config\":{\"photo\":{\"resolution\":\"VGA_16_9\"},\"shutter_sound\":\"REGIONAL\"}}]}";
        String patched = LocketNative223ConfigBridge.resolveOverrideWithGate(
                "android_v2_camera_config",
                stock,
                feature -> feature == LocketPatchFeature.HIGH_QUALITY_MEDIA || feature == LocketPatchFeature.FORCE_SILENT_SHUTTER
        );
        assertTrue(patched.contains("\"FHD_16_9\""));
        assertTrue(patched.contains("\"QUALITY\""));
        assertTrue(patched.contains("\"HD_16_9\""));
        assertTrue(patched.contains("6000"));
        assertTrue(patched.contains("1080"));
        assertTrue(patched.contains("\"OFF\""));
        assertTrue(!patched.contains("\"VGA_4_3\""));
        assertTrue(!patched.contains("\"REGIONAL\""));
    }

    @Test
    public void overlayItemsBridgeUnlocksFullCaptionCatalogOnNative223() {
        String stock = "[{\"section\":\"General\",\"items\":[{\"overlay_id\":\"caption:standard\"}]}]";
        String unchanged = LocketNative223ConfigBridge.resolveOverrideWithGate("overlay_items", stock, f -> false);
        assertEquals(stock, unchanged);

        String unlocked = LocketNative223ConfigBridge.resolveOverrideWithGate(
                "overlay_items",
                stock,
                f -> f == LocketPatchFeature.UNLOCK_OVERLAYS || f == LocketPatchFeature.VIETNAMESE_CAPTION_PRESETS
        );
        assertTrue(unlocked.contains("\"caption:music\""));
        assertTrue(unlocked.contains("\"caption:weather\""));
        assertTrue(unlocked.contains("\"caption:location\""));
        assertTrue(unlocked.contains("\"caption:review\""));
        assertTrue(unlocked.contains("\"caption:poll\""));
        assertTrue(unlocked.contains("\"caption:streak\""));
    }
}
