package app.zaxor.extension.zalo.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;

public class SettingsBackupTest {
    @Test public void bubbleMeasurementsAreIndependentAndRestoreOnlyAllowedPercentages() {
        Map<String, Object> values = new LinkedHashMap<>();
        for (int[] pair : new int[][]{{65, 200}, {95, 50}, {0, 0}, {200, 65}, {-1, Integer.MAX_VALUE}}) {
            values.put(ZaxorPrefs.TEXT_BUBBLE_WIDTH, pair[0]);
            values.put(ZaxorPrefs.TEXT_BUBBLE_SPACING, pair[1]);
            SettingsBackup.ParseResult restored = SettingsBackup.parseBackupJson(SettingsBackup.exportToJson(values, "2.5.0"));
            assertTrue(restored.isOk());
            assertEquals(pair[0] == 65 || pair[0] == 95 ? pair[0] : 0, restored.entries.get(ZaxorPrefs.TEXT_BUBBLE_WIDTH));
            assertEquals(pair[1] == 200 || pair[1] == 50 ? pair[1] : 0, restored.entries.get(ZaxorPrefs.TEXT_BUBBLE_SPACING));
        }
    }

    @Test public void bubbleMeasurementsRespectNativeBoundsAndRoundOnce() {
        assertEquals(160, TextBubbleLayout.scale(200, 65, 160, true));
        assertEquals(100, TextBubbleLayout.scale(100, 65, 160, true));
        assertEquals(195, TextBubbleLayout.scale(300, 65, 160, true));
        assertEquals(2, TextBubbleLayout.scale(3, 50, 1, false));
        assertEquals(0, TextBubbleLayout.scale(0, 200, 1, false));
        assertEquals(-1, TextBubbleLayout.scale(-1, 200, 1, false));
        assertEquals(Integer.MAX_VALUE, TextBubbleLayout.scale(Integer.MAX_VALUE, 200, 1, false));
    }

    @Test public void videoRateUsesMbpsAndRejectsUnlistedValues() {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put(ZaxorPrefs.VIDEO_LIMIT_METERED, true);
        values.put(ZaxorPrefs.VIDEO_LIMIT_HOT, false);
        for (int rate : new int[]{0, 1, 6, 25, -1, 5, 26, Integer.MAX_VALUE}) {
            values.put(ZaxorPrefs.VIDEO_LIMIT_MBPS, rate);
            SettingsBackup.ParseResult restored = SettingsBackup.parseBackupJson(SettingsBackup.exportToJson(values, "2.5.0"));
            assertTrue(restored.isOk());
            assertEquals(true, restored.entries.get(ZaxorPrefs.VIDEO_LIMIT_METERED));
            assertEquals(false, restored.entries.get(ZaxorPrefs.VIDEO_LIMIT_HOT));
            assertEquals(rate == 1 || rate == 6 || rate == 25 ? rate : 0, restored.entries.get(ZaxorPrefs.VIDEO_LIMIT_MBPS));
        }
    }

    @Test
    public void roundTripAllowlistedTypesAndFiltersPrivateOrDeviceLocalKeys() {
        Map<String, Object> input = new LinkedHashMap<>();
        input.put(ZaxorPrefs.HIDE_READ_RECEIPTS, Boolean.FALSE);
        input.put(ZaxorPrefs.HIDE_VOICE_RECORDING, Boolean.TRUE);
        input.put(ZaxorPrefs.HIDE_FRIEND_SUGGESTIONS, Boolean.TRUE);
        input.put(ZaxorPrefs.SEND_ORIGINAL_PHOTOS, Boolean.FALSE);
        input.put(ZaxorPrefs.AUTO_HIDE_KEYBOARD, Boolean.TRUE);
        input.put(ZaxorPrefs.HIDE_IN_RECENTS, Boolean.TRUE);
        input.put(ZaxorPrefs.PARTIAL_TEXT_COPY, Boolean.TRUE);
        input.put(ZaxorPrefs.DISABLE_VIDEO_AUTOPLAY, Boolean.TRUE);
        input.put(ZaxorPrefs.DISABLE_AUTOPLAY_STICKERS, Boolean.TRUE);
        input.put(ZaxorPrefs.HIDE_STORIES, Boolean.TRUE);
        input.put(ZaxorPrefs.HIDE_BIRTHDAY_HUB, Boolean.TRUE);
        input.put(ZaxorPrefs.HIDE_CHAT_TOOLTIPS, Boolean.TRUE);
        input.put(ZaxorPrefs.BLOCK_RATING_PROMPTS, Boolean.TRUE);
        input.put(ZaxorPrefs.CLEAN_GLOBAL_SEARCH, Boolean.TRUE);
        input.put(ZaxorPrefs.HIDE_ZCLOUD_PROMPTS, Boolean.TRUE);
        input.put(ZaxorPrefs.DISABLE_CHAT_EFFECTS, Boolean.TRUE);
        input.put(ZaxorPrefs.HIDE_TIMELINE_ZVIDEO_TAB, Boolean.TRUE);
        input.put(ZaxorPrefs.HIDE_CHAT_LIST_CALL_BUTTON, Boolean.TRUE);
        input.put(ZaxorPrefs.EXPAND_MULTI_SELECT_LIMIT, Boolean.TRUE);
        input.put(ZaxorPrefs.BOOST_CALL_VOLUME, Boolean.TRUE);
        input.put(ZaxorPrefs.CHAT_TEXT_COLOR_ENABLED, Boolean.TRUE);
        input.put(ZaxorPrefs.CHAT_TEXT_COLOR_OUT, 0xFF00B0FF);
        input.put(ZaxorPrefs.CHAT_TEXT_COLOR_IN, 0xFFFFD600);
        input.put(ZaxorPrefs.CHAT_TEXT_COLOR_LINK, 0xFF00C853);
        input.put(ZaxorPrefs.CHAT_BUBBLE_COLOR_OUT, 0xFF1A3A5C);
        input.put(ZaxorPrefs.CHAT_BUBBLE_COLOR_IN, 0xFF22262C);
        input.put(ZaxorPrefs.HIGH_QUALITY_VOICE, Boolean.TRUE);
        input.put(ZaxorPrefs.DISABLE_BUILT_IN_DOH, Boolean.TRUE);
        input.put(ZaxorPrefs.UNLOCK_CHAT_LABELS, Boolean.TRUE);
        input.put(ZaxorPrefs.ENABLE_GROUP_NICKNAMES, Boolean.TRUE);
        input.put(ZaxorPrefs.RESTORE_PROFILE_MUSIC, Boolean.TRUE);
        input.put(ZaxorPrefs.APP_FONT_SCALE_PERCENT, 121);
        input.put(ZaxorPrefs.BLOCK_BACKGROUND_TRACKERS, Boolean.TRUE);
        input.put(ZaxorPrefs.DISABLE_AUTO_SHARE_PROFILE, Boolean.TRUE);
        input.put(ZaxorPrefs.DISABLE_TIMELINE_PRECACHE_RELOAD, Boolean.TRUE);
        input.put(ZaxorPrefs.ENHANCE_VIDEO_CALLS, Boolean.TRUE);
        input.put(ZaxorPrefs.UNLOCK_MY_CLOUD_PINNING, Boolean.TRUE);
        input.put(ZaxorPrefs.ENABLE_E2EE_EVERYWHERE, Boolean.TRUE);
        input.put(ZaxorPrefs.SHARE_HIDDEN_STICKER_PACKS, Boolean.TRUE);
        input.put(ZaxorPrefs.HIGH_REFRESH_RATE_MODE, 1);
        input.put(ZaxorPrefs.NOTIFICATION_PRIVACY_MODE, 2);
        input.put(ZaxorPrefs.CHAT_WALLPAPER_MODE, 2);
        input.put(ZaxorPrefs.CHAT_WALLPAPER_COLOR, 0xFF0E1621);
        input.put(ZaxorPrefs.CHAT_WALLPAPER_DIM, 25);
        input.put(ZaxorPrefs.BLOCK_ZALO_TRACKING_ENDPOINTS, Boolean.TRUE);
        input.put(ZaxorPrefs.HOLD_STORIES_AT_END, Boolean.TRUE);
        input.put(ZaxorPrefs.HIDE_DISCOVERY_RED_DOTS, Boolean.TRUE);
        input.put(ZaxorPrefs.QUICK_RENAME_IN_CHAT_HEADER, Boolean.TRUE);
        input.put(ZaxorPrefs.HIDE_TOP_BAR_QR, Boolean.TRUE);
        input.put(ZaxorPrefs.HIDE_TOP_BAR_PLUS, Boolean.TRUE);
        input.put(ZaxorPrefs.ASK_LINK_HANDLER, Boolean.TRUE);
        input.put(ZaxorPrefs.DEFAULT_INBOX_FILTER, "UNREAD");
        input.put(ZaxorPrefs.RESTORE_GROUP_TAB, Boolean.TRUE);
        input.put(ZaxorPrefs.CALL_RECORDING_RETENTION_DAYS, 30);
        input.put(ZaxorPrefs.CLEAN_CHAT_HIDE_TIME, Boolean.TRUE);
        input.put(ZaxorPrefs.CLEAN_CHAT_HIDE_DRAFT, Boolean.TRUE);
        input.put(ZaxorPrefs.CLEAN_CHAT_STRIP_EMOJIS, Boolean.TRUE);
        input.put(ZaxorPrefs.CLEAN_CHAT_READONLY_NO_UNREAD, Boolean.TRUE);
        input.put(ZaxorPrefs.INSTANT_DELETE_FOR_ME, Boolean.TRUE);
        input.put(ZaxorPrefs.THANOS_DELETE_EFFECT, Boolean.TRUE);
        input.put(ZaxorPrefs.CHAT_SCREEN_GLASS, Boolean.TRUE);
        input.put(ZaxorPrefs.LIQUID_GLASS_SOFT_BLUR, Boolean.TRUE);
        input.put(ZaxorPrefs.LIQUID_GLASS_UNREAD_GLOW, Boolean.TRUE);
        input.put(ZaxorPrefs.HIDE_REACTION_BAR, Boolean.FALSE);
        input.put(ZaxorPrefs.CUSTOM_EMOJI_REACTION, Boolean.TRUE);
        input.put(ZaxorPrefs.RESTORE_GOOGLE_DRIVE_BACKUP, Boolean.TRUE);
        input.put(ZaxorPrefs.CUSTOM_TTL_SECONDS, 300);
        input.put(ZaxorPrefs.NOTIFICATION_COOLDOWN_SEC, 15);
        input.put(ZaxorPrefs.MESSAGE_INPUT_LINES, 8);
        input.put(ZaxorPrefs.BACKUP_INTERVAL_HOURS, 6);
        input.put(ZaxorPrefs.NAV_TAB_ORDER, "MESSAGE,ME,TIMELINE");
        input.put(ZaxorPrefs.NAV_START_TAB, "ME");
        input.put(ZaxorPrefs.SETTINGS_LABEL, "C\u00e0i \u0111\u1eb7t \"Zaxor\"\nVi\u1ec7t");
        input.put(ZaxorPrefs.PHISHING_LINK_GUARD, Boolean.TRUE);
        input.put(ZaxorPrefs.PHISHING_UNSHORTEN_PREVIEW, Boolean.FALSE);
        input.put(ZaxorPrefs.CHAT_ENTITY_EXTRACTOR, Boolean.TRUE);
        input.put(ZaxorPrefs.IMAGE_OCR_ENABLED, Boolean.TRUE);
        input.put(ZaxorPrefs.IMAGE_OCR_VIEWER_BUTTON, Boolean.FALSE);
        input.put(ZaxorPrefs.OLED_DIMMER_ENABLED, Boolean.TRUE);
        input.put(ZaxorPrefs.OLED_DIMMER_INTENSITY, 50);
        input.put(ZaxorPrefs.OLED_DIMMER_WARMTH, 30);
        input.put(ZaxorPrefs.OLED_DIMMER_AUTO_NIGHT, Boolean.TRUE);

        // Private / transient / device-local / unknown keys MUST be excluded by the allowlist.
        input.put("recalled_ids_abc123", new HashSet<>(Arrays.asList("secret")));
        input.put("notif_history_meta", "private");
        input.put("oa_flag_f2_migrated:460900200", Boolean.TRUE);
        input.put(ZaxorPrefs.OA_MUTED_UIDS + "123", new HashSet<>(Arrays.asList("oa1")));
        input.put(ZaxorPrefs.READ_ONLY_CHAT_IDS + "123", new HashSet<>(Arrays.asList("c1")));
        input.put(ZaxorPrefs.MUTE_ALL_GROUP_OVERRIDE + "123:group_9", "block");
        input.put(ZaxorPrefs.FEEDBACK_ANON_ID, "salt123");
        input.put(ZaxorPrefs.BUG_LOG_EXIT_SEEN, 999L);
        input.put(ZaxorPrefs.UPDATE_LAST_CHECK, 888L);
        input.put("custom_font", "font.ttf");
        input.put("custom_notification_sound", "zaxor-sound-1.audio");
        input.put("custom_ringtone", "zaxor-sound-2.audio");
        input.put(ZaxorPrefs.CALL_RECORDING_FOLDER, "content://tree/1");
        input.put(ZaxorPrefs.APP_ICON, "glitch");
        input.put(ZaxorPrefs.GHOST_MODE_ACTIVE, Boolean.TRUE);
        input.put(ZaxorPrefs.GHOST_MODE_SNAPSHOT, "0,0,0,0,1,0");
        input.put(ZaxorPrefs.RESTORE_DEV_TOOLS_MENU, Boolean.TRUE);
        input.put(ZaxorPrefs.BIOMETRIC_LOCK_ENABLED, Boolean.TRUE);
        input.put(ZaxorPrefs.BIOMETRIC_LOCK_SCOPE, "chat");
        input.put(ZaxorPrefs.BIOMETRIC_LOCK_TIMEOUT_SEC, 300);
        input.put(ZaxorPrefs.BIOMETRIC_LOCK_CHAT_IDS + "123", new HashSet<>(Arrays.asList("c9")));
        input.put(ZaxorPrefs.NOTIFICATION_RULES_ENABLED, Boolean.TRUE);
        input.put(ZaxorPrefs.NOTIFICATION_RULES_JSON, "{\"bk\":[\"spam\"]}");
        input.put(ZaxorPrefs.CLEAN_CHAT_HIDDEN_PREVIEW_IDS + "123", new HashSet<>(Arrays.asList("c9")));
        input.put(ZaxorPrefs.CALL_RECORDING_RETENTION_LAST_SWEEP, 123456L);
        input.put(ZaxorPrefs.CUSTOM_EMOJI_RECENTS, "🔥,💀");
        input.put("zvault_key", "sensitive");
        input.put("unknown_arbitrary_key", "injected");

        String json = SettingsBackup.exportToJson(input, "2.5.0");
        assertFalse(json.contains("recalled_ids_abc123"));
        assertFalse(json.contains("notif_history_meta"));
        assertFalse(json.contains("oa_flag_f2_migrated"));
        assertFalse(json.contains("460900200"));
        assertFalse(json.contains("mute_all_override"));
        assertFalse(json.contains("feedback_anon_id"));
        assertFalse(json.contains("zvault_key"));
        assertFalse(json.contains("custom_font"));
        assertFalse(json.contains("custom_notification_sound"));
        assertFalse(json.contains("custom_ringtone"));
        assertFalse(json.contains("app_icon"));
        assertFalse(json.contains("ghost_mode_active"));
        assertFalse(json.contains("ghost_mode_prev_snapshot"));
        assertFalse(json.contains("restore_dev_tools_menu"));
        assertFalse(json.contains("biometric_lock_enabled"));
        assertFalse(json.contains("biometric_lock_scope"));
        assertFalse(json.contains("biometric_lock_timeout_sec"));
        assertFalse(json.contains("biometric_lock_chat_ids"));
        assertFalse(json.contains("notification_rules_enabled"));
        assertFalse(json.contains("notification_rules_json"));
        assertFalse(json.contains("clean_chat_hidden_preview"));
        assertFalse(json.contains("call_recording_retention_last_sweep"));
        assertFalse(json.contains("custom_emoji_recents"));
        assertFalse(json.contains("unknown_arbitrary_key"));

        SettingsBackup.ParseResult parsed = SettingsBackup.parseBackupJson(json);
        assertTrue(parsed.isOk());
        assertEquals(0, parsed.skippedCount);
        assertEquals(82, parsed.entries.size());
        assertEquals(Boolean.FALSE, parsed.entries.get(ZaxorPrefs.HIDE_READ_RECEIPTS));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.HIDE_VOICE_RECORDING));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.HIDE_FRIEND_SUGGESTIONS));
        assertEquals(Boolean.FALSE, parsed.entries.get(ZaxorPrefs.SEND_ORIGINAL_PHOTOS));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.AUTO_HIDE_KEYBOARD));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.HIDE_IN_RECENTS));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.PARTIAL_TEXT_COPY));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.DISABLE_VIDEO_AUTOPLAY));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.DISABLE_AUTOPLAY_STICKERS));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.HIDE_STORIES));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.HIDE_BIRTHDAY_HUB));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.HIDE_CHAT_TOOLTIPS));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.BLOCK_RATING_PROMPTS));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.CLEAN_GLOBAL_SEARCH));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.HIDE_ZCLOUD_PROMPTS));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.DISABLE_CHAT_EFFECTS));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.HIDE_TIMELINE_ZVIDEO_TAB));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.HIDE_CHAT_LIST_CALL_BUTTON));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.EXPAND_MULTI_SELECT_LIMIT));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.BOOST_CALL_VOLUME));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.CHAT_TEXT_COLOR_ENABLED));
        assertEquals(0xFF00B0FF, parsed.entries.get(ZaxorPrefs.CHAT_TEXT_COLOR_OUT));
        assertEquals(0xFFFFD600, parsed.entries.get(ZaxorPrefs.CHAT_TEXT_COLOR_IN));
        assertEquals(0xFF00C853, parsed.entries.get(ZaxorPrefs.CHAT_TEXT_COLOR_LINK));
        assertEquals(0xFF1A3A5C, parsed.entries.get(ZaxorPrefs.CHAT_BUBBLE_COLOR_OUT));
        assertEquals(0xFF22262C, parsed.entries.get(ZaxorPrefs.CHAT_BUBBLE_COLOR_IN));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.HIGH_QUALITY_VOICE));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.DISABLE_BUILT_IN_DOH));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.UNLOCK_CHAT_LABELS));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.ENABLE_GROUP_NICKNAMES));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.RESTORE_PROFILE_MUSIC));
        assertEquals(121, parsed.entries.get(ZaxorPrefs.APP_FONT_SCALE_PERCENT));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.BLOCK_BACKGROUND_TRACKERS));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.DISABLE_AUTO_SHARE_PROFILE));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.DISABLE_TIMELINE_PRECACHE_RELOAD));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.ENHANCE_VIDEO_CALLS));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.UNLOCK_MY_CLOUD_PINNING));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.ENABLE_E2EE_EVERYWHERE));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.SHARE_HIDDEN_STICKER_PACKS));
        assertEquals(1, parsed.entries.get(ZaxorPrefs.HIGH_REFRESH_RATE_MODE));
        assertEquals(2, parsed.entries.get(ZaxorPrefs.NOTIFICATION_PRIVACY_MODE));
        assertEquals(2, parsed.entries.get(ZaxorPrefs.CHAT_WALLPAPER_MODE));
        assertEquals(0xFF0E1621, parsed.entries.get(ZaxorPrefs.CHAT_WALLPAPER_COLOR));
        assertEquals(25, parsed.entries.get(ZaxorPrefs.CHAT_WALLPAPER_DIM));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.BLOCK_ZALO_TRACKING_ENDPOINTS));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.HOLD_STORIES_AT_END));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.HIDE_DISCOVERY_RED_DOTS));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.QUICK_RENAME_IN_CHAT_HEADER));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.HIDE_TOP_BAR_QR));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.HIDE_TOP_BAR_PLUS));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.ASK_LINK_HANDLER));
        assertEquals("UNREAD", parsed.entries.get(ZaxorPrefs.DEFAULT_INBOX_FILTER));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.RESTORE_GROUP_TAB));
        assertEquals(30, parsed.entries.get(ZaxorPrefs.CALL_RECORDING_RETENTION_DAYS));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.CLEAN_CHAT_HIDE_TIME));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.CLEAN_CHAT_HIDE_DRAFT));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.CLEAN_CHAT_STRIP_EMOJIS));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.CLEAN_CHAT_READONLY_NO_UNREAD));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.INSTANT_DELETE_FOR_ME));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.THANOS_DELETE_EFFECT));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.CHAT_SCREEN_GLASS));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.LIQUID_GLASS_SOFT_BLUR));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.LIQUID_GLASS_UNREAD_GLOW));
        assertEquals(Boolean.FALSE, parsed.entries.get(ZaxorPrefs.HIDE_REACTION_BAR));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.CUSTOM_EMOJI_REACTION));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.RESTORE_GOOGLE_DRIVE_BACKUP));
        assertEquals(300, parsed.entries.get(ZaxorPrefs.CUSTOM_TTL_SECONDS));
        assertEquals(15, parsed.entries.get(ZaxorPrefs.NOTIFICATION_COOLDOWN_SEC));
        assertEquals(8, parsed.entries.get(ZaxorPrefs.MESSAGE_INPUT_LINES));
        assertEquals(6, parsed.entries.get(ZaxorPrefs.BACKUP_INTERVAL_HOURS));
        assertEquals("MESSAGE,ME,TIMELINE", parsed.entries.get(ZaxorPrefs.NAV_TAB_ORDER));
        assertEquals("ME", parsed.entries.get(ZaxorPrefs.NAV_START_TAB));
        assertEquals("C\u00e0i \u0111\u1eb7t \"Zaxor\"\nVi\u1ec7t", parsed.entries.get(ZaxorPrefs.SETTINGS_LABEL));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.PHISHING_LINK_GUARD));
        assertEquals(Boolean.FALSE, parsed.entries.get(ZaxorPrefs.PHISHING_UNSHORTEN_PREVIEW));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.CHAT_ENTITY_EXTRACTOR));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.IMAGE_OCR_ENABLED));
        assertEquals(Boolean.FALSE, parsed.entries.get(ZaxorPrefs.IMAGE_OCR_VIEWER_BUTTON));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.OLED_DIMMER_ENABLED));
        assertEquals(50, parsed.entries.get(ZaxorPrefs.OLED_DIMMER_INTENSITY));
        assertEquals(30, parsed.entries.get(ZaxorPrefs.OLED_DIMMER_WARMTH));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.OLED_DIMMER_AUTO_NIGHT));
    }

    @Test
    public void clampsOutOfRangeNumericPrefsAndRejectsMismatchedTypesOrUnknownKeys() {
        String crafted = "{"
            + "\"format\":\"zaxor-settings\","
            + "\"schemaVersion\":1,"
            + "\"prefs\":{"
            + "  \"message_input_lines\":{\"t\":\"i\",\"v\":999},"
            + "  \"backup_interval_hours\":{\"t\":\"i\",\"v\":7},"
            + "  \"liquid_glass_blur_dp\":{\"t\":\"i\",\"v\":-5},"
            + "  \"call_recording_video_quality\":{\"t\":\"i\",\"v\":9},"
            + "  \"avatar_comet_color\":{\"t\":\"i\",\"v\":50},"
            + "  \"notif_cooldown_sec\":{\"t\":\"i\",\"v\":45},"
            + "  \"app_font_scale_percent\":{\"t\":\"i\",\"v\":999},"
            + "  \"chat_text_color_out\":{\"t\":\"i\",\"v\":16711680},"
            + "  \"chat_bubble_color_out\":{\"t\":\"i\",\"v\":16711680},"
            + "  \"chat_bubble_color_in\":{\"t\":\"i\",\"v\":65280},"
            + "  \"high_refresh_rate_mode\":{\"t\":\"i\",\"v\":144},"
            + "  \"notification_privacy_mode\":{\"t\":\"i\",\"v\":9},"
            + "  \"chat_wallpaper_mode\":{\"t\":\"i\",\"v\":99},"
            + "  \"chat_wallpaper_color\":{\"t\":\"i\",\"v\":923169},"
            + "  \"chat_wallpaper_dim\":{\"t\":\"i\",\"v\":33},"
            + "  \"default_inbox_filter\":{\"t\":\"s\",\"v\":\"invalid_tab\"},"
            + "  \"call_recording_retention_days\":{\"t\":\"i\",\"v\":45},"
            + "  \"call_recording_aac_kbps\":{\"t\":\"i\",\"v\":999},"
            + "  \"call_recording_opus_kbps\":{\"t\":\"i\",\"v\":4},"
            + "  \"accent_color\":{\"t\":\"i\",\"v\":1122867},"
            + "  \"accent_header_end\":{\"t\":\"i\",\"v\":0},"
            + "  \"settings_label\":{\"t\":\"s\",\"v\":\"Hi\\u202E!\\u0007\"},"
            + "  \"custom_ttl_seconds\":{\"t\":\"i\",\"v\":9999999},"
            + "  \"oled_dimmer_intensity\":{\"t\":\"i\",\"v\":99},"
            + "  \"oled_dimmer_warmth\":{\"t\":\"i\",\"v\":95},"
            + "  \"liquid_glass_refract_dp\":{\"t\":\"i\",\"v\":3000000000},"
            + "  \"biometric_lock_enabled\":{\"t\":\"b\",\"v\":false},"
            + "  \"biometric_lock_scope\":{\"t\":\"s\",\"v\":\"chat\"},"
            + "  \"biometric_lock_timeout_sec\":{\"t\":\"i\",\"v\":99999},"
            + "  \"notification_rules_enabled\":{\"t\":\"b\",\"v\":false},"
            + "  \"recalled_ids_injected\":{\"t\":\"s\",\"v\":\"nope\"},"
            + "  \"oa_flag_f2_migrated:999\":{\"t\":\"b\",\"v\":true},"
            + "  \"hide_text_typing\":{\"t\":\"s\",\"v\":\"true\"},"
            + "  \"custom_notification_sound\":{\"t\":\"s\",\"v\":\"leak.audio\"},"
            + "  \"unknown_injected\":{\"t\":\"b\",\"v\":true}"
            + "}"
            + "}";
        SettingsBackup.ParseResult parsed = SettingsBackup.parseBackupJson(crafted);
        assertTrue(parsed.isOk());
        assertEquals(10, parsed.skippedCount);
        assertEquals(25, parsed.entries.get(ZaxorPrefs.MESSAGE_INPUT_LINES));
        assertEquals(0, parsed.entries.get(ZaxorPrefs.BACKUP_INTERVAL_HOURS));
        assertEquals(0, parsed.entries.get(ZaxorPrefs.LIQUID_GLASS_BLUR_DP));
        assertEquals(7, parsed.entries.get(ZaxorPrefs.CALL_RECORDING_VIDEO_QUALITY));
        assertEquals(6, parsed.entries.get(ZaxorPrefs.AVATAR_COMET_COLOR));
        assertEquals(0, parsed.entries.get(ZaxorPrefs.NOTIFICATION_COOLDOWN_SEC));
        assertEquals(0, parsed.entries.get(ZaxorPrefs.APP_FONT_SCALE_PERCENT));
        assertEquals(0xFFFF0000, parsed.entries.get(ZaxorPrefs.CHAT_TEXT_COLOR_OUT));
        assertEquals(0xFFFF0000, parsed.entries.get(ZaxorPrefs.CHAT_BUBBLE_COLOR_OUT));
        assertEquals(0xFF00FF00, parsed.entries.get(ZaxorPrefs.CHAT_BUBBLE_COLOR_IN));
        assertEquals(0, parsed.entries.get(ZaxorPrefs.HIGH_REFRESH_RATE_MODE));
        assertEquals(0, parsed.entries.get(ZaxorPrefs.NOTIFICATION_PRIVACY_MODE));
        assertEquals(0, parsed.entries.get(ZaxorPrefs.CHAT_WALLPAPER_MODE));
        assertEquals(0xFF0E1621, parsed.entries.get(ZaxorPrefs.CHAT_WALLPAPER_COLOR));
        assertEquals(0, parsed.entries.get(ZaxorPrefs.CHAT_WALLPAPER_DIM));
        assertEquals("ALL", parsed.entries.get(ZaxorPrefs.DEFAULT_INBOX_FILTER));
        assertEquals(0, parsed.entries.get(ZaxorPrefs.CALL_RECORDING_RETENTION_DAYS));
        assertEquals(320, parsed.entries.get(ZaxorPrefs.CALL_RECORDING_AAC_KBPS));
        assertEquals(16, parsed.entries.get(ZaxorPrefs.CALL_RECORDING_OPUS_KBPS));
        assertEquals(0xFF112233, parsed.entries.get(ZaxorPrefs.ACCENT_COLOR));
        assertEquals(0, parsed.entries.get(ZaxorPrefs.ACCENT_HEADER_END));
        assertEquals("Hi!", parsed.entries.get(ZaxorPrefs.SETTINGS_LABEL));
        assertEquals(2_592_000, parsed.entries.get(ZaxorPrefs.CUSTOM_TTL_SECONDS));
        assertEquals(75, parsed.entries.get(ZaxorPrefs.OLED_DIMMER_INTENSITY));
        assertEquals(60, parsed.entries.get(ZaxorPrefs.OLED_DIMMER_WARMTH));
        assertFalse(parsed.entries.containsKey(ZaxorPrefs.LIQUID_GLASS_REFRACT_DP));
        assertFalse(parsed.entries.containsKey(ZaxorPrefs.BIOMETRIC_LOCK_ENABLED));
        assertFalse(parsed.entries.containsKey(ZaxorPrefs.BIOMETRIC_LOCK_SCOPE));
        assertFalse(parsed.entries.containsKey(ZaxorPrefs.BIOMETRIC_LOCK_TIMEOUT_SEC));
        assertFalse(parsed.entries.containsKey(ZaxorPrefs.NOTIFICATION_RULES_ENABLED));
        assertFalse(parsed.entries.containsKey("recalled_ids_injected"));
        assertFalse(parsed.entries.containsKey(ZaxorPrefs.HIDE_TYPING));
        assertFalse(parsed.entries.containsKey("custom_notification_sound"));
        assertFalse(parsed.entries.containsKey("unknown_injected"));
    }

    @Test
    public void rejectsMalformedWrongFormatAndWrongVersion() {
        assertFalse(SettingsBackup.parseBackupJson("").isOk());
        assertFalse(SettingsBackup.parseBackupJson("{bad json").isOk());
        assertFalse(SettingsBackup.parseBackupJson("{\"format\":\"other\",\"schemaVersion\":1,\"prefs\":{}}").isOk());
        assertFalse(SettingsBackup.parseBackupJson("{\"format\":\"zaxor-settings\",\"schemaVersion\":99,\"prefs\":{}}").isOk());
        assertFalse(SettingsBackup.parseBackupJson("{\"format\":\"zaxor-settings\",\"schemaVersion\":1}").isOk());
    }
}
