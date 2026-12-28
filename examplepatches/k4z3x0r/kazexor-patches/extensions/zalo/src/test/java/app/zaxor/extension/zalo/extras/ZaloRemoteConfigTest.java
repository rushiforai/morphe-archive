/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.extras;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Test;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import app.zaxor.extension.zalo.settings.SettingsBackup;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

public class ZaloRemoteConfigTest {

    @Test
    public void normalizeKeyConvertsDotsWithoutAllocatingOnAtKeys() {
        String alreadyNormalized = "features@e2ee@incognito";
        assertSame(alreadyNormalized, ZaloRemoteConfig.normalizeKey(alreadyNormalized));
        assertEquals("reaction_ui@enable_promotion", ZaloRemoteConfig.normalizeKey("reaction_ui.enable_promotion"));
        assertEquals("platform@qos_log@enable_native_multi_files",
            ZaloRemoteConfig.normalizeKey("platform.qos_log.enable_native_multi_files"));
        assertEquals("", ZaloRemoteConfig.normalizeKey(null));
        assertEquals("", ZaloRemoteConfig.normalizeKey(""));
    }

    @Test
    public void zeroFlagsNeverMutateAnyConfigKey() {
        assertEquals(0, ZaloRemoteConfig.evaluateInt("undo_delete_message@enable", 0, 0));
        assertEquals(5000, ZaloRemoteConfig.evaluateInt("undo_delete_message@timeout", 5000, 0));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("maintab@tracking", 1, 0));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("tab_msg_fixed_banner@notification_restrict@enable_type", 1, 0));
        assertFalse(ZaloRemoteConfig.evaluateBool("platform@camera@enable_camera_x", false, 0));
        assertTrue(ZaloRemoteConfig.evaluateBool("platform@camera@use_legacy_approach", true, 0));
        assertEquals(0L, ZaloRemoteConfig.evaluateLong("friend@relation_cleanup@enable", 0L, 0));
        assertEquals(300_000L, ZaloRemoteConfig.evaluateLong("platform.location.submit_device_tracking_info_interval", 300_000L, 0));
        assertFalse(ZaloRemoteConfig.evaluateLegacyBool("ENABLE_SUPPORT_HEIC_FORMAT", false, 0));
        assertEquals(2, ZaloRemoteConfig.evaluateLegacyInt("CONFIG_AUTO_DOWNLOAD_HD", 2, 0));
    }

    @Test
    public void unrelatedKeysAlwaysPassThroughUntouched() {
        int allFlags = 0xFFF;
        assertEquals(42, ZaloRemoteConfig.evaluateInt("chat@unknown_key_123", 42, allFlags));
        assertTrue(ZaloRemoteConfig.evaluateBool("platform@camera@other_flag", true, allFlags));
        assertEquals(99L, ZaloRemoteConfig.evaluateLong("other@long@key", 99L, allFlags));
        assertFalse(ZaloRemoteConfig.evaluateLegacyBool("UNRELATED_LEGACY_KEY", false, allFlags));
        assertEquals(7, ZaloRemoteConfig.evaluateLegacyInt("UNRELATED_INT_KEY", 7, allFlags));
    }

    @Test
    public void package2SilencesAll23RemainingAdUpsellAndTelemetryFlags() throws Exception {
        int ads = ZaloRemoteConfig.FLAG_ADS_SUPPRESSED;
        assertEquals(0, ZaloRemoteConfig.evaluateInt("zalo_prefix@promote@subscription@rolled_media_view", 1, ads));
        assertEquals(0, ZaloRemoteConfig.evaluateInt("promote@subscription@rolled_media_view", 1, ads));
        assertEquals(0, ZaloRemoteConfig.evaluateInt("reaction_ui.enable_promotion", 1, ads));
        assertEquals(0, ZaloRemoteConfig.evaluateInt("tab_msg_fixed_banner@notification_restrict@enable_type", 3, ads));
        assertEquals(0, ZaloRemoteConfig.evaluateInt("tab_msg_fixed_banner@notification_restrict@enable_type", 3,
            ZaloRemoteConfig.FLAG_TOOLTIPS_SUPPRESSED));

        JSONObject promoStory = new JSONObject("{\"enable\":1,\"enableByStoryItems\":1}");
        JSONObject filteredStory = ZaloRemoteConfig.evaluateJson("social@story@promotion_story", promoStory, ads);
        assertEquals(0, filteredStory.optInt("enable", 0));
        assertEquals(0, filteredStory.optInt("enableByStoryItems", 0));

        JSONObject survey = new JSONObject("{\"enable\":1}");
        JSONObject filteredSurvey = ZaloRemoteConfig.evaluateJson("social@mini_survey_mutual_feed", survey, ads);
        assertEquals(0, filteredSurvey.length());
        assertSame(survey, ZaloRemoteConfig.evaluateJson("social@mini_survey_mutual_feed", survey, 0));

        int zstyle = ZaloRemoteConfig.FLAG_ZSTYLE_SUPPRESSED;
        assertEquals(0, ZaloRemoteConfig.evaluateInt("social@profile@visit_profile_zstyle@enable", 1, zstyle));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("social@profile@visit_profile_zstyle@enable", 1, ads));

        int zcloud = ZaloRemoteConfig.FLAG_ZCLOUD_SUPPRESSED;
        assertEquals(0, ZaloRemoteConfig.evaluateInt("zalo_cloud@z_cloud@ui_indicator@iap@backup_detail", 1, zcloud));
        assertEquals(0, ZaloRemoteConfig.evaluateInt("zalo_cloud@z_cloud@ui_indicator@data_loss_warning@setup_banner", 1, zcloud));
        assertEquals(0, ZaloRemoteConfig.evaluateInt("zalo_cloud@z_cloud@force_cloud_info_on_home", 1, zcloud));

        int trackers = ZaloRemoteConfig.FLAG_TRACKERS_SUPPRESSED;
        String[] trackerIntKeys = {
            "features@parse_message_detail@enable_tracking",
            "features@reaction_config@enable_qos_log",
            "maintab@tracking",
            "platform@remote_config_log@enable",
            "platform@webview@track_feature",
            "platform@webview@cookie@enable_tracing",
            "platform_governance@unified_browser_tracking@enable",
            "social@timeline@enable_performance_tracking",
            "contacttab@submit_log_sync_contact_enable",
            "zalosdk@preload@wakeup@wakeup_on_enter_background",
            "zalosdk@preload@wakeup@wakeup_on_show_activity",
            "zalosdk@preload@wakeup@wakeup_on_startup",
            "platform.qos_log.enable_native_multi_files"
        };
        for (String key : trackerIntKeys) {
            assertEquals("Tracker flag must be zeroed: " + key, 0, ZaloRemoteConfig.evaluateInt(key, 1, trackers));
        }
        assertEquals(
            ZaloRemoteConfig.SAFE_DISABLED_TRACKING_INTERVAL_MS,
            ZaloRemoteConfig.evaluateLong("platform.location.submit_device_tracking_info_interval", 600_000L, trackers)
        );
        // Goldmine 1 additional 5 verified Package 2 flags (total 28)
        assertFalse(ZaloRemoteConfig.evaluateLegacyBool("ENABLE_SUGGEST_PROMOTION", true, ads));
        assertTrue(ZaloRemoteConfig.evaluateLegacyBool("ENABLE_SUGGEST_PROMOTION", true, 0));
        assertFalse(ZaloRemoteConfig.evaluateLegacyBool("ENABLE_SUBMIT_TRACKING_LOG_STICKER_PANEL", true, trackers));
        assertFalse(ZaloRemoteConfig.evaluateLegacyBool("ENABLE_SUBMIT_TRACKING_LOG_SUGGEST_STICKER", true, trackers));
        JSONObject transPromo = new JSONObject("{\"banner\":1}");
        assertEquals(0, ZaloRemoteConfig.evaluateJson("auto_translate@rm_setting@zinstant_data_banner_promote", transPromo, ads).length());
        assertEquals(0, ZaloRemoteConfig.evaluateJson("auto_translate@rm_setting@zinstant_data_msg_promote", transPromo,
            ZaloRemoteConfig.FLAG_TOOLTIPS_SUPPRESSED).length());
        // Null-preservation regression guard (#137, #141): never fabricate a non-null {} when Zalo returned null.
        assertSame(null, ZaloRemoteConfig.evaluateJson("auto_translate@rm_setting@zinstant_data_msg_promote", null, ads));
        assertSame(null, ZaloRemoteConfig.evaluateJson("auto_translate@rm_setting@zinstant_data_banner_promote", null, ads));
        assertSame(null, ZaloRemoteConfig.evaluateJson("social@story@promotion_story", null, ads));
        assertSame(null, ZaloRemoteConfig.evaluateJson("social@mini_survey_mutual_feed", null, ads));
        assertSame(null, ZaloRemoteConfig.filterJson("auto_translate@rm_setting@zinstant_data_msg_promote", null));
    }

    @Test
    public void package1UnlocksAll40VerifiedHiddenFlagsAcross7Toggles() {
        // Toggle 1: Chat UX
        int chatUx = ZaloRemoteConfig.FLAG_HIDDEN_CHAT_UX;
        assertEquals(1, ZaloRemoteConfig.evaluateInt("undo_delete_message@enable", 0, chatUx));
        assertEquals(10_000, ZaloRemoteConfig.evaluateInt("undo_delete_message@timeout", 5_000, chatUx));
        assertEquals(12_000, ZaloRemoteConfig.evaluateInt("undo_delete_message@timeout", 12_000, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("chat@enable_floating_date_view", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("chat@message@preview_inbox@create_realtime@enable", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("reaction_ui@enable_undo_reaction_message_type", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("reaction_ui@show_reaction_on_detail", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("reaction_ui@show_remove_in_detail", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("chat_voice_record@new_ui_v2_3", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@chat_sticker@expand_panel@enable", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@pin_setting@enable_pin_stranger", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@comm4work@chat_label@enable_chat_filter", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@comm4work@chat_label@enable_manage_tag", 0, chatUx));
        assertEquals(0, ZaloRemoteConfig.evaluateInt("features@comm4work@chat_label@tag_show_beta_badge", 1, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateLegacyInt("ENABLE_SEARCH_MENTION_WITHOUT_PREFIX", 0, chatUx));
        assertEquals(200, ZaloRemoteConfig.evaluateInt("features@comm4work@chat_label@max_conversation_ids", 20, chatUx));
        // Wave-2 Chat UX flags
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@chat@keyboard_animation", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@chat_sticker.expand_suggestion_new_ui.enable", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@chat_sticker.sheet_store_enable", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@comm4work@chat_label@force_setting_focus_mode", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@qr@bank_card@can_pin_e2ee", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@qr@bank_card@canForward", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@qr@payment_card@can_pin", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@location.send_poi_enable", 0, chatUx));
        assertEquals(86, ZaloRemoteConfig.evaluateInt("chat@ui_configs@chat_bubble@max_width_percent_large", 72, chatUx));
        assertEquals(32, ZaloRemoteConfig.evaluateInt("chat@message@rtf_configs@rtf_font_size_max", 24, chatUx));
        assertTrue(ZaloRemoteConfig.evaluateLegacyBool("CONFIG_ENABLE_GROUP_NAME_COLOR", false, chatUx));
        assertTrue(ZaloRemoteConfig.evaluateLegacyBool("CONFIG_ENABLE_MINI_PROFILE", false, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateLegacyInt("CONFIG_ENABLE_GROUP_NAME_COLOR", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateLegacyInt("CONFIG_ENABLE_MINI_PROFILE", 0, chatUx));

        // Toggle 2: Media Reader & View Origin
        int media = ZaloRemoteConfig.FLAG_HIDDEN_MEDIA_READER;
        assertEquals(1, ZaloRemoteConfig.evaluateInt("chat_file@audio_file_player", 0, media));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("android@miniapp@pdf_preview@enable", 0, media));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("media_viewer@enable_view_origin", 0, media));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("media_picker@pick_quality@allow_send_original_photo", 0, media));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("media_picker@pick_quality@free_user_can_reupload_original", 0, media));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("media_picker@pick_quality@clear_exif", 0, media));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("share_view@show_caption_toggle", 0, media));
        assertEquals(1, ZaloRemoteConfig.evaluateLegacyInt("CONFIG_AUTO_DOWNLOAD_HD", 2, media));
        assertEquals(1, ZaloRemoteConfig.evaluateLegacyInt("CONFIG_ENABLE_AUTO_OPEN_FILE_AFTER_DOWNLOAD", 0, media));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("mediastore@show_voice", 0, media));
        assertTrue(ZaloRemoteConfig.evaluateLegacyBool("ENABLE_GALLERY_SWIPE_TO_MULTI_SELECT", false, media));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@gallery@enable_google_photo_picker", 0, media));
        assertEquals(50, ZaloRemoteConfig.evaluateInt("file@max_file_count", 9, media));

        // Toggle 3: Network HTTP/3 & CameraX pair
        int netCam = ZaloRemoteConfig.FLAG_HIDDEN_NETWORK_CAMERA;
        assertEquals(1, ZaloRemoteConfig.evaluateInt("network@enable_http3", 0, netCam));
        assertTrue(ZaloRemoteConfig.evaluateBool("platform@camera@enable_camera_x", false, netCam));
        assertFalse(ZaloRemoteConfig.evaluateBool("platform@camera@use_legacy_approach", true, netCam));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("platform@enable_esc_as_back", 0, netCam));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@setting@sync_os_font_size@enable", 0, netCam));
        assertTrue(ZaloRemoteConfig.evaluateLegacyBool("ENABLE_CAMERA_DOCUMENT_SCANNER", false, netCam));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@globalsearch@globalsearch_v3@enable", 0, netCam));
        assertEquals(8, ZaloRemoteConfig.evaluateInt("inapp_browser_config@unified_ui@max_minimized_tasks", 3, netCam));

        // Toggle 4: MediaPipe, Story Beauty & Feed UI
        int social = ZaloRemoteConfig.FLAG_HIDDEN_SOCIAL_BEAUTY;
        assertEquals(1, ZaloRemoteConfig.evaluateInt("mediapipe@faceeffect@enable", 0, social));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("social@story@enable_beauty_mode", 0, social));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("social@feed_multi_photo@enable_layout_multi_photo", 0, social));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("social@emoji_status@enable", 0, social));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("social@feed_reactions@enable_ui_v3", 0, social));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("inapp_browser_config@unified_ui@enable", 0, social));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("new_mini_profile@enable", 0, social));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("friend_new_finding_ui@enable", 0, social));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("story@text_story@enable_thumb_font", 0, social));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("social@post_feed@new_typo", 0, social));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("social@story@enable_camera_gallery_mini", 0, social));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("profile@hide_stranger_info_enable", 0, social));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("feed@feed_snapshot@enable", 0, social));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("feed@enable_cates", 0, social));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("group@enable_group_lobby_bts", 0, social));

        // Toggle 5: Friend Cleanup, E2EE Incognito, Clone Group & Data Export
        int tools = ZaloRemoteConfig.FLAG_HIDDEN_TOOLS_CLEANUP;
        assertEquals(1L, ZaloRemoteConfig.evaluateLong("friend@relation_cleanup@enable", 0L, tools));
        assertEquals(1L, ZaloRemoteConfig.evaluateLong("friend@relation_cleanup@select_all_candidates", 0L, tools));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@e2ee@incognito", 0, tools));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@setting@account@export_data@enable", 0, tools));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("backup_pc2mobile@enable", 0, tools));
        assertTrue(ZaloRemoteConfig.evaluateLegacyBool("CONFIG_ENABLE_CLONE_GROUP", false, tools));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("qr_login_pcweb@ocr@enable", 0, tools));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("sensitive_data_hub@enable", 0, tools));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("zalo_transfer@address_book@enable", 0, tools));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("contacttab@enable_deactivated_friends", 0, tools));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@setting@account@email_setup@enable", 0, tools));
        assertTrue(ZaloRemoteConfig.evaluateLegacyBool("CONFIG_CHAT_RESOURCE_ANALYZER", false, tools));
        assertTrue(ZaloRemoteConfig.evaluateLegacyBool("CONFIG_CHAT_RESOURCE_ANALYZER_12345", false, tools));
        assertEquals(1, ZaloRemoteConfig.evaluateLegacyInt("CONFIG_CHAT_RESOURCE_ANALYZER", 0, tools));

        // Toggle 6: Native TTS/STT, OCR, Translate & CallStyle
        int speech = ZaloRemoteConfig.FLAG_HIDDEN_SPEECH_TRANSLATE_CALL;
        assertEquals(1, ZaloRemoteConfig.evaluateInt("text_to_speech@enable", 0, speech));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("text_to_speech@enable_e2ee", 0, speech));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("voice_to_text@enable", 0, speech));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("voice_to_text@enable_e2ee", 0, speech));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("ai_vision@enable_quick_trigger_ocr", 0, speech));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("ai_vision@enable_features", 0, speech));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@voip@stranger_call_setting_v2", 0, speech));
        for (String suffix : new String[]{"enable", "force_on_transcript", "request_consent",
                "ccss@speaker_review", "beta_label", "ccss@partner_notif"}) {
            String key = "voip@asr@" + suffix;
            assertFalse(ZaloRemoteConfig.isManagedIntKey(key));
            for (int version : new int[]{-1, 0, 1, 2, 7}) {
                assertEquals(version, ZaloRemoteConfig.evaluateInt(key, version, speech));
            }
        }
        assertEquals(1, ZaloRemoteConfig.evaluateInt("voip@setting_call_background@enable", 0, speech));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@voip@enable_item_base_on_system_ringtone_v2", 0, speech));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@voip@android_version_apply_pip", 0, speech));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@voip@feature_ringtone", 0, speech));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("auto_translate@enable", 0, speech));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("chat_translate@enable", 0, speech));
        assertEquals(0, ZaloRemoteConfig.evaluateInt("chat_translate@show_beta", 1, speech));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("voip@enable_notif_call_style", 0, speech));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("voip@fullscreen_notification@enable", 0, speech));
        assertTrue(ZaloRemoteConfig.evaluateLegacyBool("ENABLE_FEED_TRANSLATE", false, speech));

        // Toggle 7: JXL & HEIC
        int codecs = ZaloRemoteConfig.FLAG_HIDDEN_NEXTGEN_CODECS;
        assertEquals(1, ZaloRemoteConfig.evaluateInt("jxl_chat@enable_upload", 0, codecs));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("jxl_chat@upload_e2ee", 0, codecs));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("jxl_social@feed@uploadjxl", 0, codecs));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("jxl_social@story@uploadjxl", 0, codecs));
        assertTrue(ZaloRemoteConfig.evaluateLegacyBool("ENABLE_SUPPORT_HEIC_FORMAT", false, codecs));
    }

    @Test
    public void zalo261202SweepUnlocksAll17VerifiedClientFlags() {
        int chatUx = ZaloRemoteConfig.FLAG_HIDDEN_CHAT_UX;
        assertEquals(1, ZaloRemoteConfig.evaluateInt("chat_animated_content@enable", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("chat_thumb_generate@enable", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("chat@message@wrong_message_timestamp@enable", 0, chatUx));
        assertEquals(1, ZaloRemoteConfig.evaluateLegacyInt("ENABLE_CHAT_BUBBLES_ANDROID_11", 0, chatUx));
        assertTrue(ZaloRemoteConfig.evaluateLegacyBool("ENABLE_COMMENT_PHOTO_STICKER", false, chatUx));
        assertTrue(ZaloRemoteConfig.evaluateLegacyBool("ENABLE_AUTO_PLAY_STICKER_IN_STICKER_POPUP", false, chatUx));

        int netCam = ZaloRemoteConfig.FLAG_HIDDEN_NETWORK_CAMERA;
        assertEquals(1, ZaloRemoteConfig.evaluateInt("cache_manager@enable", 0, netCam));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("platform@webview@preinit@enable", 0, netCam));

        int social = ZaloRemoteConfig.FLAG_HIDDEN_SOCIAL_BEAUTY;
        assertEquals(1, ZaloRemoteConfig.evaluateInt("social@emoji_status@anim_tab_me@enable", 0, social));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("features@profile_music@suggest_music@enable", 0, social));
        assertEquals(1, ZaloRemoteConfig.evaluateInt("friend_profile@enable", 0, social));

        int tools = ZaloRemoteConfig.FLAG_HIDDEN_TOOLS_CLEANUP;
        assertEquals(1, ZaloRemoteConfig.evaluateInt("safety@zinstant@security_hub@enable", 0, tools));
        assertEquals(1L, ZaloRemoteConfig.evaluateLong("friend@relation_cleanup@filter_chat@enable", 0L, tools));
        assertEquals(1L, ZaloRemoteConfig.evaluateLong("friend@relation_cleanup@suggest_from_delete_friend@enable", 0L, tools));
        assertEquals(1, ZaloRemoteConfig.evaluateLegacyInt("ENABLE_BIOMETRIC_SETTING_2FA_LOGIN", 0, tools));
        assertTrue(ZaloRemoteConfig.evaluateLegacyBool("ENABLE_BIG_OLD_FILE_TOOL", false, tools));

        int call = ZaloRemoteConfig.FLAG_HIDDEN_SPEECH_TRANSLATE_CALL;
        assertEquals(1, ZaloRemoteConfig.evaluateLegacyInt("ENABLE_CALL_TEXT_SUPPORT", 0, call));

        int media = ZaloRemoteConfig.FLAG_HIDDEN_MEDIA_READER;
        assertEquals(1, ZaloRemoteConfig.evaluateInt("media_picker@pick_quality@using_remember_quality", 0, media));
        assertEquals(0, ZaloRemoteConfig.evaluateInt("media_picker@pick_quality@show_beta_badge", 1, media));
    }

    @Test
    public void hiddenLabPrefsArePortableInSettingsBackup() {
        String[] keys = {
            ZaxorPrefs.HIDDEN_VOICE_FIRST,
            ZaxorPrefs.HIDDEN_SHORTCUTS,
            ZaxorPrefs.HIDDEN_VOICE_MEDIA,
            ZaxorPrefs.HIDDEN_PROFILE_TOOLS,
            ZaxorPrefs.HIDDEN_BUILD_INFO,
            ZaxorPrefs.HIDDEN_CHAT_UX,
            ZaxorPrefs.HIDDEN_MEDIA_READER,
            ZaxorPrefs.HIDDEN_NETWORK_CAMERA,
            ZaxorPrefs.HIDDEN_SOCIAL_BEAUTY,
            ZaxorPrefs.HIDDEN_TOOLS_CLEANUP,
            ZaxorPrefs.HIDDEN_SPEECH_TRANSLATE_CALL,
            ZaxorPrefs.HIDDEN_NEXTGEN_CODECS
        };
        Map<String, Object> prefs = new LinkedHashMap<>();
        for (String key : keys) {
            assertTrue("Expected portable backup key: " + key, SettingsBackup.isBackupableKey(key));
            prefs.put(key, Boolean.TRUE);
        }
        String json = SettingsBackup.exportToJson(prefs, "1.122.0");
        SettingsBackup.ParseResult parsed = SettingsBackup.parseBackupJson(json);
        assertTrue(parsed.isOk());
        assertEquals(keys.length, parsed.entries.size());
        for (String key : keys) {
            assertEquals(Boolean.TRUE, parsed.entries.get(key));
        }
        assertEquals(Collections.emptyMap(), SettingsBackup.parseBackupJson(
            SettingsBackup.exportToJson(Collections.emptyMap(), "1.122.0")).entries);
    }

    @Test
    public void shortcutGroupsRespectOptInAndLiveReadGate() {
        String mode = "chat_voice_record.default_voice_board_mode";
        assertIntGroup(ZaloRemoteConfig.FLAG_HIDDEN_VOICE_FIRST, mode);
        assertEquals(2, ZaloRemoteConfig.evaluateInt(mode, 2, ZaloRemoteConfig.FLAG_HIDDEN_VOICE_MEDIA));
        assertEquals(1, ZaloRemoteConfig.evaluateInt(mode, 2, ZaloRemoteConfig.FLAG_HIDDEN_VOICE_FIRST));
        assertIntGroup(ZaloRemoteConfig.FLAG_HIDDEN_SHORTCUTS,
            "chat.message.partial_quote.enable", "hidden_chat@suggest_mute");
        assertIntGroup(ZaloRemoteConfig.FLAG_HIDDEN_VOICE_MEDIA,
            "voicebubble.toggle_inear_enable", "mediastore@enableSearchV2");
        assertIntGroup(ZaloRemoteConfig.FLAG_HIDDEN_PROFILE_TOOLS,
            "contacttab@enable_context_menu", "contacttab@show_num_new_fr_req",
            "friend_new_finding_ui@manage_request", "social@emoji_status@enable_reaction",
            "features@globalsearch@integrations@enable_emoji_status", "social@timeline_tab_zvideo@enable_user_setting");
        assertIntGroup(ZaloRemoteConfig.FLAG_HIDDEN_SPEECH_TRANSLATE_CALL,
            "chat_translate.footer_v2", "features@voip@enable_unstable_connecting");
        for (int flag : new int[]{ZaloRemoteConfig.FLAG_HIDDEN_VOICE_MEDIA, ZaloRemoteConfig.FLAG_HIDDEN_CHAT_UX}) {
            assertEquals(1, ZaloRemoteConfig.evaluateInt("chat_voice_record@new_ui_v2_3", 0, flag));
        }
        assertEquals(0, ZaloRemoteConfig.evaluateInt("chat_voice_record@new_ui_v2_3", 0, 0));
    }

    private static void assertIntGroup(int flag, String... keys) {
        for (String key : keys) {
            assertTrue(key, ZaloRemoteConfig.isManagedIntKey(ZaloRemoteConfig.normalizeKey(key)));
            assertEquals(key, 1, ZaloRemoteConfig.evaluateInt(key, 0, flag));
            assertEquals(key, 0, ZaloRemoteConfig.evaluateInt(key, 0, ~flag));
            assertEquals(key, 7, ZaloRemoteConfig.evaluateInt(key, 7, 0));
        }
    }

    @Test
    public void shortcutsOnlyMatchResolvedAccountKeys() {
        int chat = ZaloRemoteConfig.FLAG_HIDDEN_SHORTCUTS;
        int gif = ZaloRemoteConfig.FLAG_SEARCH_GIF_IN_PANEL;
        int profile = ZaloRemoteConfig.FLAG_HIDDEN_PROFILE_TOOLS;
        for (String key : new String[]{"ENABLE_EDIT_AFTER_PIN", "ENABLE_TOOL_STORAGE_RIGHT_MENU_456"}) {
            assertTrue(ZaloRemoteConfig.evaluateLegacyBool(key, false, chat));
            assertFalse(ZaloRemoteConfig.evaluateLegacyBool(key, false, profile));
            assertFalse(ZaloRemoteConfig.evaluateLegacyBool(key, false, 0));
        }
        assertTrue(ZaloRemoteConfig.evaluateLegacyBool("ENABLE_SEARCH_GIF_IN_PANEL_123", false, gif));
        assertFalse(ZaloRemoteConfig.evaluateLegacyBool("ENABLE_SEARCH_GIF_IN_PANEL_123", false, chat));
        assertFalse(ZaloRemoteConfig.evaluateLegacyBool("ENABLE_SEARCH_GIF_IN_PANEL_123", false, 0));
        for (String key : new String[]{"ENABLE_STORY_MUSIC_123", "ENABLE_PRIVACY_QUICK_SETTING_PROFILE_456"}) {
            assertTrue(ZaloRemoteConfig.evaluateLegacyBool(key, false, profile));
            assertFalse(ZaloRemoteConfig.evaluateLegacyBool(key, false, chat));
        }
        for (String suffix : new String[]{"", "-3", "123_extra", "${UserID}", "１２３"}) {
            assertFalse(ZaloRemoteConfig.evaluateLegacyBool("ENABLE_SEARCH_GIF_IN_PANEL_" + suffix, false, gif));
        }
        assertEquals(1, ZaloRemoteConfig.evaluateLegacyInt("KEEP_SUGGEST_STICKER_AFTER_SEND_MSG", 0, chat));
        assertEquals(0, ZaloRemoteConfig.evaluateLegacyInt("KEEP_SUGGEST_STICKER_AFTER_SEND_MSG", 0, profile));
        assertFalse(ZaloRemoteConfig.evaluateLegacyBool("ENABLE_RECORD_VOICE_TO_TEXT_123", false, -1));
        assertFalse(ZaloRemoteConfig.evaluateLegacyBool("CONFIG_DEBUG_ENABLE_DEV_TOOLS", false, -1));
    }

    @Test
    public void oneTapIsLimitedToTheBuildInfoCounter() {
        int flag = ZaloRemoteConfig.FLAG_HIDDEN_BUILD_INFO;
        for (int count = 0; count <= 10; count++) {
            assertEquals(count, ZaloRemoteConfig.evaluateBuildInfoCount(count, 10, 0));
            assertEquals(count, ZaloRemoteConfig.evaluateBuildInfoCount(count, 10, ~flag));
            assertEquals(10, ZaloRemoteConfig.evaluateBuildInfoCount(count, 10, flag));
            assertEquals(count, ZaloRemoteConfig.evaluateBuildInfoCount(count, 11, flag));
        }
    }
}
