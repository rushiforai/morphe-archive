/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketHiddenFlags7Test.java
// Java / JUnit 4 / Unit tests for all 7 remaining Locket 2.2.3 Native Remote Config hidden flags

package app.zaxor.extension.locket;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class LocketHiddenFlags7Test {

    @Test
    public void staticHiddenFlags_applyWhenParentFeaturesAreActive() {
        LocketNative223ConfigBridge.FeatureGate allOn = f -> true;
        LocketNative223ConfigBridge.FeatureGate allOff = f -> false;

        assertEquals("999999", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "android_history_ads_first_slot", "5", allOn));
        assertEquals("999999", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "android_history_ads_interval", "10", allOn));
        assertEquals("0", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "android_history_ads_fetch_distance", "3", allOn));
        assertEquals("null", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "daily_reminder_config", "{\"hour\":18}", allOn));
        assertEquals("", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "signup_survey", "{\"enabled\":true}", allOn));
        assertEquals("true", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "android_home_trip_top_refresh", "false", allOn));
        assertEquals("true", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "android_foreground_service_enabled", "false", allOn));

        // Respects disabled state (Zero Dead Hub Controls)
        assertEquals("5", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "android_history_ads_first_slot", "5", allOff));
        assertEquals("false", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "android_home_trip_top_refresh", "false", allOff));
    }

    @Test
    public void dynamicJsonUpgraders_preserveServerSchemaAndUnlockSafely() {
        LocketNative223ConfigBridge.FeatureGate allOn = f -> true;

        String stockRollcall = "{\"bucket\":\"rc-prod\",\"main\":{\"quality\":0.75,\"max_size\":1080},\"thumbnail\":{\"quality\":0.7}}";
        String upgradedRollcall = LocketNative223ConfigBridge.resolveOverrideWithGate(
                "android_rollcall_rendition_config", stockRollcall, allOn);
        assertTrue(upgradedRollcall.contains("\"bucket\":\"rc-prod\""));
        assertTrue(upgradedRollcall.contains("0.86"));
        assertTrue(upgradedRollcall.contains("1440"));
        assertTrue(upgradedRollcall.contains("0.85"));

        String stockRewind = "{\"id\":\"2026-q4\",\"enabled\":false}";
        String upgradedRewind = LocketNative223ConfigBridge.resolveOverrideWithGate(
                "widget_rewind_event", stockRewind, allOn);
        assertTrue(upgradedRewind.contains("\"enabled\":true"));

        String stockHolidays = "[{\"id\":\"tet\",\"enabled\":false}]";
        String upgradedHolidays = LocketNative223ConfigBridge.resolveOverrideWithGate(
                "journal_holidays", stockHolidays, allOn);
        assertTrue(upgradedHolidays.contains("\"enabled\":true"));
    }

    @Test
    public void native241Flags_applyWhenActiveAndRespectOffState() {
        LocketNative223ConfigBridge.FeatureGate allOn = f -> true;
        LocketNative223ConfigBridge.FeatureGate allOff = f -> false;

        assertEquals("[\"*\"]", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "android_recaptcha_disabled_actions", "[]", allOn));
        assertEquals("true", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "android_upload_failure_notification_enabled", "false", allOn));
        assertEquals("120000", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "websocket_groups_heartbeat_interval", "15000", allOn));
        assertEquals("{\"enabled\":true}", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "birthday_feature_config", "{\"enabled\":false}", allOn));
        assertEquals("true", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "fof_suggestions_enabled", "false", allOn));
        assertEquals("true", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "android_camera_quality_setting_enabled", "false", allOn));
        assertEquals("true", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "android_high_quality_captures", "false", allOn));
        assertEquals("false", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "android_open_to_selfie_camera", "true", allOn));
        assertEquals("false", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "android_send_debug_info", "true", allOn));

        String fof = LocketNative223ConfigBridge.resolveOverrideWithGate(
                "android_fof_config", "{\"enabled\":false,\"max_friends_count\":20}", allOn);
        assertTrue(fof.contains("\"enabled\":true"));
        assertTrue(fof.contains("\"max_friends_count\":999"));

        assertEquals("[]", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "android_recaptcha_disabled_actions", "[]", allOff));
        assertEquals("false", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "android_upload_failure_notification_enabled", "false", allOff));

        // Regression guard: android_overlay_items_enabled MUST be a JSON array containing review, music, weather, location, poll
        String overlays = LocketNative223ConfigBridge.resolveOverrideWithGate(
                "android_overlay_items_enabled", "[\"standard\"]", allOn);
        assertTrue(overlays.startsWith("[") && overlays.endsWith("]"));
        assertTrue(overlays.contains("\"review\""));
        assertTrue(overlays.contains("\"music\""));
        assertTrue(overlays.contains("\"weather\""));
        assertTrue(overlays.contains("\"location\""));
        assertTrue(overlays.contains("\"poll\""));
        assertTrue(overlays.contains("\"color_palette\""));
        assertEquals("true", LocketNative223ConfigBridge.resolveOverrideWithGate(
                "music_caption_enabled", "false", allOn));
    }
}
