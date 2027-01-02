/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class LocketNativeConfigTest {
    @Before public void reset() { LocketSettings.resetAllForTests(); }

    @Test public void additionalOptionsRequireLabAndRoundTripIndependently() {
        LocketPatchFeature lab = LocketPatchFeature.FLAG_LAB;
        for (String key : new String[]{"android_privacy_choices_setting_enabled",
                "android_upload_failure_notification_enabled", "android_username_suggestions_enabled",
                "android_username_tip_enabled", "android_history_ads_enabled", "android_subscribe_gold_button_enabled"}) {
            LocketSettings.resetAllForTests();
            LocketSettings.setRemoteFlagOverride(key, "true");
            LocketSettings.setEnabled(lab, true);
            assertNull(LocketHooks.resolveUiFlag(key, null));
            LocketSettings.markApplied(lab.id);
            assertEquals("true", LocketHooks.resolveUiFlag(key, "false"));
            LocketSettings.setRemoteFlagOverride(key, "false");
            String profile = LocketSettings.exportProfileJson();
            LocketSettings.setRemoteFlagOverride(key, null);
            assertNull(LocketHooks.resolveUiFlag(key, null));
            assertTrue(LocketSettings.importProfileJson(profile));
            assertEquals("false", LocketHooks.resolveUiFlag(key, "true"));
            assertEquals(1, LocketSettings.getRemoteFlagOverrides().size());
            LocketSettings.setRemoteFlagOverride(key, "invalid");
            assertNull(LocketHooks.resolveUiFlag(key, null));
            LocketSettings.setRemoteFlagOverride(key, "true");
            LocketSettings.setEnabled(lab, false);
            assertEquals("false", LocketHooks.resolveUiFlag(key, "false"));
        }
    }

    @Test public void numericPresetsAreOptInBoundedAndReversible() {
        String[][] cases = {
                {"local_review_off", "android_store_review_send", "5", "0"},
                {"local_fresh_cache", "android_friends_cache_threshold_ms", "86400000", "3600000"},
                {"local_fresh_cache", "android_profile_cache_max_stale_ms", "604800000", "21600000"},
                {"local_history_size", "android_history_manager_v4_page_size", "24", "36"},
                {"local_history_size", "android_history_manager_max_window_size", "500", "750"},
                {"local_thumbnail_quality", "android_upload_thumbnail_image_quality", "0.83", "0.95"}
        };
        LocketPatchFeature lab = LocketPatchFeature.FLAG_LAB;
        for (String[] row : cases) {
            LocketSettings.resetAllForTests();
            String preset = row[0], key = row[1], stock = row[2], expected = row[3];
            LocketSettings.setRemoteFlagOverride(preset, "true");
            LocketSettings.setEnabled(lab, true);
            assertEquals(stock, LocketHooks.resolveUiFlag(key, stock));
            LocketSettings.markApplied(lab.id);
            assertEquals(expected, LocketHooks.resolveUiFlag(key, stock));
            assertEquals(expected, LocketHooks.resolveUiFlag(key, null));
            assertEquals(stock, LocketHooks.resolveUiFlag(preset, stock));
            assertEquals(stock, LocketHooks.resolveUiFlag(key + "_other", stock));
            String profile = LocketSettings.exportProfileJson();
            LocketSettings.setRemoteFlagOverride(preset, null);
            assertEquals(stock, LocketHooks.resolveUiFlag(key, stock));
            assertTrue(LocketSettings.importProfileJson(profile));
            assertEquals(expected, LocketHooks.resolveUiFlag(key, stock));
            LocketSettings.setMasterPaused(true);
            assertEquals(stock, LocketHooks.resolveUiFlag(key, stock));
            LocketSettings.setMasterPaused(false);
            LocketSettings.setRemoteFlagOverride(preset, "false");
            assertEquals(stock, LocketHooks.resolveUiFlag(key, stock));
            LocketSettings.setRemoteFlagOverride(preset, "true");
            LocketSettings.setEnabled(lab, false);
            assertEquals(stock, LocketHooks.resolveUiFlag(key, stock));
        }
    }

    @Test public void featureSwitchPresetsOnlyChangeTheirOwnKey() throws Exception {
        LocketSettings.markApplied(LocketPatchFeature.FLAG_LAB.id);
        LocketSettings.setEnabled(LocketPatchFeature.FLAG_LAB, true);
        String[][] cases = {
                {"local_groups_heartbeat", "websocket_groups_heartbeat_interval", "300"},
                {"local_qr_scanner", "android_qr_code_config", "{\"profile_enabled\":true,\"scanning_enabled\":true}"}
        };
        for (String[] row : cases) {
            assertNull(LocketHooks.resolveUiFlag(row[1], null));
            LocketSettings.setRemoteFlagOverride(row[0], "true");
            assertEquals(row[2], LocketHooks.resolveUiFlag(row[1], null));
            LocketSettings.setRemoteFlagOverride(row[0], null);
        }
        String share = "android_history_share_config";
        assertEquals("{}", LocketHooks.resolveUiFlag(share, "{}"));
        LocketSettings.setRemoteFlagOverride("local_all_share", "true");
        JSONObject merged = new JSONObject(LocketHooks.resolveUiFlag(share,
                "{\"destinations\":[\"Messages\"],\"link\":\"username\"}"));
        assertEquals("username", merged.getString("link"));
        assertTrue(merged.getJSONArray("destinations").toString().contains("Zalo"));
        assertEquals(10, merged.getJSONArray("destinations").length());
        assertEquals(10, new JSONObject(LocketHooks.resolveUiFlag(share, "broken")).getJSONArray("destinations").length());
    }

    @Test public void numericPresetsPreserveBetterHostValuesAndIgnoreInvalidInput() {
        LocketSettings.markApplied(LocketPatchFeature.FLAG_LAB.id);
        LocketSettings.setEnabled(LocketPatchFeature.FLAG_LAB, true);
        for (String preset : new String[]{"local_thumbnail_quality", "local_history_size", "local_fresh_cache"}) {
            LocketSettings.setRemoteFlagOverride(preset, "true");
        }
        assertEquals("0.99", LocketHooks.resolveUiFlag("android_upload_thumbnail_image_quality", "0.99"));
        assertEquals("60", LocketHooks.resolveUiFlag("android_history_manager_v4_page_size", "60"));
        assertEquals("900", LocketHooks.resolveUiFlag("android_history_manager_max_window_size", "900"));
        assertEquals("0", LocketHooks.resolveUiFlag("android_friends_cache_threshold_ms", "0"));
        assertEquals("60000", LocketHooks.resolveUiFlag("android_profile_cache_max_stale_ms", "60000"));
        for (String value : new String[]{"", "NaN", "Infinity", "bad", "-3", "1.2"}) {
            assertEquals(value, LocketHooks.resolveUiFlag("android_upload_thumbnail_image_quality", value));
        }
        assertEquals("true", LocketHooks.resolveUiFlag("android_upload_use_webp_thumbnail", "true"));
    }

    @Test public void widgetIntervalRespectsBoundsAndPerWidgetTiming() {
        LocketSettings.markApplied(LocketPatchFeature.WIDGET_BATTERY.id);
        LocketSettings.setWidgetIntervalMinutes(1);
        assertEquals(15, LocketSettings.getWidgetIntervalMinutes());
        LocketSettings.setWidgetIntervalMinutes(241);
        assertEquals(240, LocketSettings.getWidgetIntervalMinutes());
        LocketSettings.setWidgetIntervalMinutes(42);
        assertFalse(LocketHooks.throttleWidget(78, true, 0));
        LocketSettings.setEnabled(LocketPatchFeature.WIDGET_BATTERY, true);
        assertFalse(LocketHooks.throttleWidget(78, true, 1));
        assertTrue(LocketHooks.throttleWidget(78, true, 42 * 60000L));
        assertFalse(LocketHooks.throttleWidget(79, true, 42 * 60000L));
        assertFalse(LocketHooks.throttleWidget(78, true, 42 * 60000L + 1));
        assertFalse(LocketHooks.throttleWidget(78, false, 42 * 60000L + 2));
    }

    @Test public void explicitFlagChoiceWinsUntilClearedOrPaused() {
        LocketSettings.markApplied(LocketPatchFeature.FLAG_LAB.id);
        for (LocketPatchFeature feature : new LocketPatchFeature[]{
                LocketPatchFeature.LANDSCAPE_POCKET, LocketPatchFeature.CATCHUP_REWIND}) {
            String key = feature == LocketPatchFeature.LANDSCAPE_POCKET
                    ? "android_orientation_rotation_enabled" : "android_catch_up_enabled";
            LocketSettings.markApplied(feature.id);
            LocketSettings.setEnabled(feature, true);
            LocketSettings.setRemoteFlagOverride(key, "false");
            LocketSettings.setEnabled(LocketPatchFeature.FLAG_LAB, false);
            assertEquals("true", LocketHooks.resolveUiFlag(key, null));
            LocketSettings.setEnabled(LocketPatchFeature.FLAG_LAB, true);
            assertEquals("false", LocketHooks.resolveUiFlag(key, "true"));
            LocketSettings.setMasterPaused(true);
            assertNull(LocketHooks.resolveUiFlag(key, null));
            LocketSettings.setMasterPaused(false);
            LocketSettings.setRemoteFlagOverride(key, null);
            assertEquals("true", LocketHooks.resolveUiFlag(key, null));
        }
    }

    @Test public void nativeOptionsAreIndependentAndReversible() {
        verify(LocketPatchFeature.FAST_SHUTTER, "android_camera_settle_wait", "false");
        verify(LocketPatchFeature.LANDSCAPE_POCKET, "android_orientation_rotation_enabled", "true");
        verify(LocketPatchFeature.ZOOM_BAR, "android_standalone_ultrawide_enabled", "true");
        verify(LocketPatchFeature.CATCHUP_REWIND, "android_catch_up_enabled", "true");
        verify(LocketPatchFeature.CAPTIONS_OVERLAYS, "android_music_caption_send_enabled", "true");
        verify(LocketPatchFeature.CLEAN_SAVE, "android_user_data_export_enabled", "true");
    }

    private void verify(LocketPatchFeature feature, String key, String expected) {
        LocketSettings.setEnabled(feature, true);
        assertNull(LocketHooks.resolveUiFlag(key, null));
        LocketSettings.markApplied(feature.id);
        assertEquals(expected, LocketHooks.resolveUiFlag(key, null));
        assertEquals("old", LocketHooks.resolveUiFlag(key + "_old", "old"));
        LocketSettings.setMasterPaused(true);
        assertEquals("old", LocketHooks.resolveUiFlag(key, "old"));
        LocketSettings.setMasterPaused(false);
        LocketSettings.setEnabled(feature, false);
        assertNull(LocketHooks.resolveUiFlag(key, null));
    }

    @Test public void editOnlyEmojiAndKeepRankingFields() throws Exception {
        String key = "quick_reaction_params";
        String raw = "{'default_reactions':['😄'],'time_weight':42,'suggestions_enabled':true}";
        LocketSettings.markApplied(LocketPatchFeature.QUICK_REACTIONS.id);
        assertEquals(raw, LocketHooks.resolveUiFlag(key, raw));
        LocketSettings.setEnabled(LocketPatchFeature.QUICK_REACTIONS, true);
        LocketSettings.setQuickReactions("🌈, 🥳");
        LocketSettings.setQuickReactions("🌈,🌈");
        assertFalse(LocketSettings.validReactions("not emoji"));
        assertFalse(LocketSettings.validReactions("🌈,"));
        JSONObject config = new JSONObject(LocketHooks.resolveUiFlag(key, raw));
        assertEquals("🥳", config.getJSONArray("default_reactions").getString(1));
        assertEquals(42, config.getInt("time_weight"));
        assertTrue(config.getBoolean("suggestions_enabled"));
        assertNull(LocketHooks.resolveUiFlag(key, null));
        assertEquals("broken", LocketHooks.resolveUiFlag(key, "broken"));
        assertEquals("{}", LocketHooks.resolveUiFlag(key, "{}"));
        LocketSettings.setMasterPaused(true);
        assertEquals(raw, LocketHooks.resolveUiFlag(key, raw));
    }

    @Test public void unsendWindowDensityDraftBirthdayAndVietnameseCaptionsWork() {
        assertEquals(86_400_000L, LocketHooks.resolveUnsendWindowMs(86_400_000L));
        LocketSettings.markApplied(LocketPatchFeature.RECALL_VAULT.id);
        LocketSettings.setEnabled(LocketPatchFeature.RECALL_VAULT, true);
        assertEquals(315_360_000_000L, LocketHooks.resolveUnsendWindowMs(86_400_000L));
        LocketSettings.setEnabled(LocketPatchFeature.RECALL_VAULT, false);

        LocketSettings.setCompactDensityPct(50);
        assertEquals(75, LocketSettings.getCompactDensityPct());
        LocketSettings.setCompactDensityPct(200);
        assertEquals(115, LocketSettings.getCompactDensityPct());

        LocketSettings.setSavedCaptionDraft("  Sài Gòn mưa nhẹ  ");
        assertEquals("Sài Gòn mưa nhẹ", LocketSettings.getSavedCaptionDraft());

        LocketSettings.setBirthdayNotes("Minh - 15/08");
        assertEquals("Minh - 15/08", LocketSettings.getBirthdayNotes());

        LocketSettings.markApplied(LocketPatchFeature.CAPTION_PACKS.id);
        LocketSettings.setEnabled(LocketPatchFeature.CAPTION_PACKS, true);
        String[] viItems = LocketStudioSheets.captionItems(true, "18:00:00");
        assertTrue(viItems.length >= 18);
        assertEquals("Sài Gòn mưa nhẹ", viItems[0]);
        LocketSettings.setSavedCaptionDraft("");
        LocketSettings.setBirthdayNotes("");
        LocketSettings.setCompactDensityPct(100);
    }
}
