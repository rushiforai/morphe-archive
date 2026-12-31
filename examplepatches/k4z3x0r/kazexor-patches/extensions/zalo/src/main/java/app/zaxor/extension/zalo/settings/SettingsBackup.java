/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import app.zaxor.extension.zalo.extras.ZaxorExtras;

import android.app.Activity;
import android.app.Fragment;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.shared.SimpleJson;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Exports and restores Zaxor Settings as a validated, versioned JSON file.
 * Private, per-account, and device-specific keys are strictly excluded from export and import.
 */
public final class SettingsBackup extends Fragment {
    private static final String TAG = "SettingsBackup";
    private static final String FOLDER = "Zaxor";
    private static final int PICK_BACKUP = 1088;

    public static final String FORMAT = "zaxor-settings";
    public static final int SCHEMA_VERSION = 1;
    public static final int MAX_JSON_BYTES = 256 * 1024;

    private static final String ARG_DARK_MODE = "dark_mode";
    private static final String ARG_VIETNAMESE = "vietnamese";

    private boolean darkMode;
    private boolean vietnamese;
    private Runnable onRestored;

    public static final class SavedBackup {
        public final String displayPath;
        public final Uri uri;
        public final int exportedCount;

        public SavedBackup(String displayPath, Uri uri, int exportedCount) {
            this.displayPath = displayPath;
            this.uri = uri;
            this.exportedCount = exportedCount;
        }
    }

    public interface ExportCallback {
        void done(SavedBackup saved);
    }

    public static final class ParseResult {
        public final Map<String, Object> entries;
        public final int skippedCount;
        public final String error;

        public ParseResult(Map<String, Object> entries, int skippedCount, String error) {
            this.entries = entries;
            this.skippedCount = skippedCount;
            this.error = error;
        }

        public boolean isOk() {
            return error == null;
        }
    }

    /**
     * Explicit allowlist mapping every portable user-configurable {@link ZaxorPrefs} key to its
     * expected serialized type tag ({@code "b"}, {@code "i"}, or {@code "s"}). Per-account, local
     * vault, device-local file/URI, and unknown keys are rejected by default.
     */
    private static final Map<String, String> PORTABLE_PREF_TYPES = buildPortablePrefTypes();

    private static Map<String, String> buildPortablePrefTypes() {
        Map<String, String> map = new HashMap<>();
        String[] boolKeys = {
            ZaxorPrefs.AUTO_REPLY_LINK_QUIET,
            ZaxorPrefs.CALL_AUTO_RECORD_WHITELIST_ONLY,
            ZaxorPrefs.HIDE_NATIVE_INBOX_TABS,
            ZaxorPrefs.VOICE_DSP_ENABLED,
            ZaxorPrefs.UNFRIEND_ALERT,
            ZaxorPrefs.FRIEND_REQUEST_ALERT,
            ZaxorPrefs.HIDE_ONLINE_DOTS,
            ZaxorPrefs.COLLAPSE_CHAT_HEADER,
            ZaxorPrefs.COLLAPSE_CHAT_HEADER_SECONDS,
            ZaxorPrefs.OSM_LOCATION_PICKER,
            ZaxorPrefs.HIDE_TYPING,
            ZaxorPrefs.HIDE_VOICE_RECORDING,
            ZaxorPrefs.HIDE_READ_RECEIPTS,
            ZaxorPrefs.SHOW_MARK_AS_READ_BUTTON,
            ZaxorPrefs.HIDE_DELIVERY_RECEIPTS,
            ZaxorPrefs.RICH_TEXT,
            ZaxorPrefs.RICH_TEXT_TOOLBAR_OPEN,
            ZaxorPrefs.HIDE_MEDIA_BOX,
            ZaxorPrefs.PIN_STRANGER_BOX,
            ZaxorPrefs.HIDE_BUSINESS_BOX,
            ZaxorPrefs.HIDE_OA_MESSAGES,
            ZaxorPrefs.MUTE_OA_MESSAGES,
            ZaxorPrefs.MUTE_ALL_IN_MUTED_GROUPS,
            ZaxorPrefs.HIDE_MESSAGE_ADS,
            ZaxorPrefs.HIDE_FEED_ADS,
            ZaxorPrefs.HIDE_ZALO_VIDEO_ADS,
            ZaxorPrefs.HIDE_ONLINE_STATUS,
            ZaxorPrefs.HIDE_CONTACTS,
            ZaxorPrefs.HIDE_DISCOVERY,
            ZaxorPrefs.HIDE_TIMELINE,
            ZaxorPrefs.LIQUID_GLASS_NAV,
            ZaxorPrefs.LIQUID_GLASS_DROP,
            ZaxorPrefs.LIQUID_GLASS_DRAG,
            ZaxorPrefs.LIQUID_GLASS_PRESS,
            ZaxorPrefs.LIQUID_GLASS_HIDE_TAB_LABELS,
            ZaxorPrefs.CALL_RECORDING,
            ZaxorPrefs.CALL_RECORDING_AUTO,
            ZaxorPrefs.CALL_RECORDING_AUTO_VOICE,
            ZaxorPrefs.CALL_RECORDING_AUTO_VIDEO,
            ZaxorPrefs.CALL_RECORDING_AUTO_GROUP,
            ZaxorPrefs.CALL_RECORDING_VIDEO,
            ZaxorPrefs.CALL_RECORDING_AUTO_SEND,
            ZaxorPrefs.CALL_RECORDING_DELETE_AFTER_SEND,
            ZaxorPrefs.CALL_RECORDING_PROGRESS,
            ZaxorPrefs.CALL_RECORDING_POST_TOAST,
            ZaxorPrefs.ACCENT_ENABLED,
            ZaxorPrefs.ACCENT_HEADER_END_CUSTOM,
            ZaxorPrefs.TRUE_BLACK_CALL_SCREEN,
            ZaxorPrefs.BUG_LOG_DETAILED,
            ZaxorPrefs.BUG_LOG_OFF,
            ZaxorPrefs.UPDATE_NOTIFY,
            ZaxorPrefs.UPDATE_PREVIEW,
            ZaxorPrefs.UPDATE_PREVIEW_USER_SET,
            ZaxorPrefs.HIDE_STORY_VIEWS,
            ZaxorPrefs.FORCE_HIGH_VIDEO_QUALITY,
            ZaxorPrefs.HIDE_CALL_ENDED_TOAST,
            ZaxorPrefs.FILTER_PROMO_NOTIFICATIONS,
            ZaxorPrefs.STRANGER_NOTIFICATIONS,
            ZaxorPrefs.HIDE_ZSTYLE_BUSINESS,
            ZaxorPrefs.AVATAR_COMET_ENABLED,
            ZaxorPrefs.AVATAR_COMET_CHAT,
            ZaxorPrefs.AVATAR_COMET_LIST,
            ZaxorPrefs.SEARCH_RECENT_CONTACTS_GRID,
            ZaxorPrefs.READ_ONLY_CHATS,
            ZaxorPrefs.INBOX_FILTER_CHIPS,
            ZaxorPrefs.INBOX_FILTER_SHOW_COUNTS,
            ZaxorPrefs.INBOX_FILTER_GLASS,
            ZaxorPrefs.INBOX_FILTER_SWIPE_TABS,
            ZaxorPrefs.CHAT_TAGS_ENABLED,
            ZaxorPrefs.CHAT_TAGS_SHOW_ROW_BADGE,
            ZaxorPrefs.HIDE_ME_QR_WALLET,
            ZaxorPrefs.HIDE_ME_ZCLOUD,
            ZaxorPrefs.HIDE_ME_BUSINESS_TOOLS,
            ZaxorPrefs.HIDE_ZALO_UPDATE_PROMPTS,
            ZaxorPrefs.CONFIRM_BEFORE_CALL,
            ZaxorPrefs.CLEAN_TRACKING_URLS,
            ZaxorPrefs.NOTIFICATION_HISTORY,
            ZaxorPrefs.MESSAGE_SHIELD,
            ZaxorPrefs.MESSAGE_SHIELD_INBOX,
            ZaxorPrefs.MESSAGE_SHIELD_CHAT,
            ZaxorPrefs.MESSAGE_SHIELD_FAB,
            ZaxorPrefs.MESSAGE_SHIELD_CHAT_HEADER,
            ZaxorPrefs.EXACT_TIMESTAMPS,
            ZaxorPrefs.KEEP_SCREEN_ON_IN_CHAT,
            ZaxorPrefs.CONFIRM_STICKER_SEND,
            ZaxorPrefs.HIDE_FRIEND_SUGGESTIONS,
            ZaxorPrefs.HIDE_STICKER_SUGGESTIONS,
            ZaxorPrefs.HIDE_FEED_VIDEO_SECTION,
            ZaxorPrefs.SEND_ORIGINAL_PHOTOS,
            ZaxorPrefs.AUTO_HIDE_KEYBOARD,
            ZaxorPrefs.HIDE_IN_RECENTS,
            ZaxorPrefs.PARTIAL_TEXT_COPY,
            ZaxorPrefs.DISABLE_VIDEO_AUTOPLAY,
            ZaxorPrefs.DISABLE_AUTOPLAY_STICKERS,
            ZaxorPrefs.HIDE_STORIES,
            ZaxorPrefs.HIDE_BIRTHDAY_HUB,
            ZaxorPrefs.HIDE_CHAT_TOOLTIPS,
            ZaxorPrefs.BLOCK_RATING_PROMPTS,
            ZaxorPrefs.CLEAN_GLOBAL_SEARCH,
            ZaxorPrefs.HIDE_ZCLOUD_PROMPTS,
            ZaxorPrefs.DISABLE_CHAT_EFFECTS,
            ZaxorPrefs.HIDE_TIMELINE_ZVIDEO_TAB,
            ZaxorPrefs.HIDE_CHAT_LIST_CALL_BUTTON,
            ZaxorPrefs.EXPAND_MULTI_SELECT_LIMIT,
            ZaxorPrefs.BOOST_CALL_VOLUME,
            ZaxorPrefs.CHAT_TEXT_COLOR_ENABLED,
            ZaxorPrefs.HIGH_QUALITY_VOICE,
            ZaxorPrefs.DISABLE_BUILT_IN_DOH,
            ZaxorPrefs.UNLOCK_CHAT_LABELS,
            ZaxorPrefs.ENABLE_GROUP_NICKNAMES,
            ZaxorPrefs.RESTORE_PROFILE_MUSIC,
            ZaxorPrefs.BLOCK_BACKGROUND_TRACKERS,
            ZaxorPrefs.DISABLE_AUTO_SHARE_PROFILE,
            ZaxorPrefs.DISABLE_TIMELINE_PRECACHE_RELOAD,
            ZaxorPrefs.ENHANCE_VIDEO_CALLS,
            ZaxorPrefs.UNLOCK_MY_CLOUD_PINNING,
            ZaxorPrefs.ENABLE_E2EE_EVERYWHERE,
            ZaxorPrefs.SHARE_HIDDEN_STICKER_PACKS,
            ZaxorPrefs.BLOCK_ZALO_TRACKING_ENDPOINTS,
            ZaxorPrefs.HOLD_STORIES_AT_END,
            ZaxorPrefs.HIDE_DISCOVERY_RED_DOTS,
            ZaxorPrefs.QUICK_RENAME_IN_CHAT_HEADER,
            ZaxorPrefs.HIDE_TOP_BAR_QR,
            ZaxorPrefs.HIDE_TOP_BAR_PLUS,
            ZaxorPrefs.ASK_LINK_HANDLER,
            ZaxorPrefs.RESTORE_GROUP_TAB,
            ZaxorPrefs.CLEAN_CHAT_HIDE_TIME,
            ZaxorPrefs.CLEAN_CHAT_HIDE_DRAFT,
            ZaxorPrefs.CLEAN_CHAT_STRIP_EMOJIS,
            ZaxorPrefs.CLEAN_CHAT_READONLY_NO_UNREAD,
            ZaxorPrefs.INSTANT_DELETE_FOR_ME,
            ZaxorPrefs.THANOS_DELETE_EFFECT,
            ZaxorPrefs.CHAT_SCREEN_GLASS,
            ZaxorPrefs.LIQUID_GLASS_DOCK_STRETCH,
            ZaxorPrefs.CHAT_BUBBLE_GLASS,
            ZaxorPrefs.LIQUID_GLASS_STATUS_BAR,
            ZaxorPrefs.VIETNAMESE_LUNAR_CALENDAR,
            ZaxorPrefs.LIQUID_GLASS_SOFT_BLUR,
            ZaxorPrefs.LIQUID_GLASS_UNREAD_GLOW,
            ZaxorPrefs.HIDE_REACTION_BAR,
            ZaxorPrefs.CUSTOM_EMOJI_REACTION,
            ZaxorPrefs.RESTORE_GOOGLE_DRIVE_BACKUP,
            ZaxorPrefs.FAST_NOTIFICATIONS_ENABLED,
            ZaxorPrefs.FAST_NOTIFICATIONS_KEEP_ALIVE,
            ZaxorPrefs.STRIP_PHOTO_EXIF,
            ZaxorPrefs.EXIF_KEEP_CAPTURE_TIME,
            ZaxorPrefs.INLINE_TRANSLATOR,
            ZaxorPrefs.MESSAGE_BOOKMARKS,
            ZaxorPrefs.CONTACT_NOTES,
            ZaxorPrefs.SAVE_STICKER_GIF,
            ZaxorPrefs.AUTO_REPLY_GROUPS,
            ZaxorPrefs.OFFLINE_CHAT_EXPORTER,
            ZaxorPrefs.MESSAGE_SHIELD_AUTO_RESUME,
            ZaxorPrefs.SEND_GUARD_MEDIA_VOICE,
            ZaxorPrefs.LOCAL_MESSAGE_REMINDERS,
            ZaxorPrefs.MEDIA_INFO_ENABLED,
            ZaxorPrefs.MEDIA_INFO_VIEWER_BADGE,
            ZaxorPrefs.CHAT_FOCUS_READER,
            ZaxorPrefs.CHAT_FOCUS_HIDE_HEADER,
            ZaxorPrefs.CHAT_QUICK_JUMP,
            ZaxorPrefs.WALL_COMMENT_GOOGLE_PHOTOS,
            ZaxorPrefs.WAVE_V_CONFIRM_UNFRIEND_LEAVE,
            ZaxorPrefs.WAVE_V_VOICE_SPEED_MEMORY,
            ZaxorPrefs.WAVE_V_AUTO_SAVE_DRAFTS,
            ZaxorPrefs.WAVE_V_CLEAN_TEXT_COPY,
            ZaxorPrefs.WAVE_V_QUICK_JUMP_PINNED,
            ZaxorPrefs.WAVE_V_COMPACT_STICKER_BAR,
            ZaxorPrefs.WAVE_V_CALL_NETWORK_HUD,
            ZaxorPrefs.WAVE_V_CACHE_BREAKDOWN,
            ZaxorPrefs.WAVE_V_HIGH_CONTRAST_TIMESTAMPS,
            ZaxorPrefs.WAVE_V_MINICHAT_BOUNDS_GUARD,
            ZaxorPrefs.USE_LEGACY_MINI_CHAT,
            ZaxorPrefs.AUTO_EXPAND_INCOMING_BUBBLES,
            ZaxorPrefs.PHOTOS_ZERO_MB_AUTO_SYNC,
            ZaxorPrefs.PHOTOS_ZERO_MB_INCLUDE_VIDEOS,
            ZaxorPrefs.PHISHING_LINK_GUARD,
            ZaxorPrefs.PHISHING_UNSHORTEN_PREVIEW,
            ZaxorPrefs.CHAT_ENTITY_EXTRACTOR,
            ZaxorPrefs.IMAGE_OCR_ENABLED,
            ZaxorPrefs.IMAGE_OCR_VIEWER_BUTTON,
            ZaxorPrefs.LIVE_BLACK,
            ZaxorPrefs.OLED_DIMMER_ENABLED,
            ZaxorPrefs.OLED_DIMMER_AUTO_NIGHT,
            ZaxorPrefs.RECALLED_MESSAGE_VAULT,
            ZaxorPrefs.RECALLED_MESSAGE_BADGE,
            ZaxorPrefs.RECALLED_MESSAGE_VAULT_LOG,
            ZaxorPrefs.INLINE_CHAT_CALC,
            ZaxorPrefs.LIQUID_GLASS_FULL_BLEED,
            ZaxorPrefs.GOOGLE_MAPS_VIA_MICROG,
            ZaxorPrefs.VIDEO_BEAUTY_ENABLED,
            ZaxorPrefs.VIDEO_BEAUTY_UPGRADE_NATIVE,
            ZaxorPrefs.VIDEO_BEAUTY_MIRROR_OUTGOING,
            ZaxorPrefs.CHAT_PEEK_PREVIEW,
            ZaxorPrefs.PROTECTED_CHAT_FREEDOM,
            ZaxorPrefs.OA_ALLOWLIST_MODE,
            ZaxorPrefs.OA_ALLOWLIST_VN_BANKS,
            ZaxorPrefs.RECALLED_KEEP_OWN,
            ZaxorPrefs.SHOW_QUICK_SEEN_TOGGLE,
            ZaxorPrefs.SHARE_SHEET_PINNED_ENABLED,
            ZaxorPrefs.SHARE_SHEET_PIN_MY_CLOUD,
            ZaxorPrefs.VOICE_TRANSCRIPT_ENABLED,
            ZaxorPrefs.UNLOCK_NATIVE_EXPAND_REACTION,
            ZaxorPrefs.LIQUID_GLASS_HEADER_AVATAR,
            ZaxorPrefs.DOCK_X0R_SHORTCUT,
            ZaxorPrefs.DUAL_PANE_FOLDABLE,
            ZaxorPrefs.COMPACT_INBOX_LAYOUT,
            ZaxorPrefs.HIDE_QUICK_MEDIA_BUTTONS,
            ZaxorPrefs.GUARD_NOTIF_SOUND_RESET,
            ZaxorPrefs.CALL_RECORDING_REMOTE_ONLY,
            ZaxorPrefs.VIDEO_SKIP_REENCODE,
            ZaxorPrefs.VIDEO_LIMIT_METERED,
            ZaxorPrefs.VIDEO_LIMIT_HOT,
            ZaxorPrefs.RECALLED_MEDIA_ARCHIVE,
            ZaxorPrefs.CALL_SHIELD_ENABLED,
            ZaxorPrefs.CALL_SHIELD_QUIET_ONLY,
            ZaxorPrefs.CALL_SHIELD_SHARE_QUIET_VIPS,
            ZaxorPrefs.HIDDEN_VOICE_FIRST,
            ZaxorPrefs.HIDDEN_SHORTCUTS,
            ZaxorPrefs.SEARCH_GIF_IN_PANEL,
            ZaxorPrefs.HIDDEN_VOICE_MEDIA,
            ZaxorPrefs.HIDDEN_PROFILE_TOOLS,
            ZaxorPrefs.HIDDEN_BUILD_INFO,
            ZaxorPrefs.HIDDEN_CHAT_UX,
            ZaxorPrefs.HIDDEN_MEDIA_READER,
            ZaxorPrefs.HIDDEN_NETWORK_CAMERA,
            ZaxorPrefs.HIDDEN_SOCIAL_BEAUTY,
            ZaxorPrefs.HIDDEN_TOOLS_CLEANUP,
            ZaxorPrefs.HIDDEN_SPEECH_TRANSLATE_CALL,
            ZaxorPrefs.HIDDEN_NEXTGEN_CODECS,
            ZaxorPrefs.SLASH_SNIPPETS_ENABLED,
            ZaxorPrefs.CUSTOM_LOCATION_PICKER,
            ZaxorPrefs.CUSTOM_SYSTEM_MESSAGE_PILL,
            ZaxorPrefs.GROUP_NOTIFS_BY_CONVERSATION,
            ZaxorPrefs.INBOX_TYPING_INDICATOR,
            ZaxorPrefs.CALL_AUDIO_ROUTE_GUARD,
            ZaxorPrefs.SMARTWATCH_CALL_NOTICE,
            ZaxorPrefs.WRONG_GROUP_GUARD_ENABLED,
            ZaxorPrefs.VN_SCAM_SHIELD_ENABLED,
            ZaxorPrefs.ANTI_EDIT_HISTORY_ENABLED,
            ZaxorPrefs.OFF_DUTY_WORK_STEALTH,
            ZaxorPrefs.VOICE_SKIP_SILENCE_ENABLED,
            ZaxorPrefs.AUTO_KEEP_VIP_MEDIA_ENABLED,
            ZaxorPrefs.STREAMER_REDACT_MODE,
            ZaxorPrefs.STREAMER_AUTO_ON_RECORD,
            ZaxorPrefs.FLIP_TO_LOCK_PANIC,
            ZaxorPrefs.SENIOR_SAFE_MODE_ACTIVE,
            ZaxorPrefs.CHAT_FILE_KEEPER_ENABLED,
            ZaxorPrefs.CHAT_FILE_KEEPER_DOCS_ONLY,
            ZaxorPrefs.DELETE_ALL_CHAT_MEDIA,
            ZaxorPrefs.HIDE_LAST_MSG_PREVIEW,
            ZaxorPrefs.SHAKE_TO_BLUR_PANIC,
            ZaxorPrefs.PER_CHAT_BIOMETRIC_LOCK,
            ZaxorPrefs.ANTI_SCAM_APK_GUARD,
            ZaxorPrefs.SENIOR_SAFE_MODE,
            ZaxorPrefs.SCHEDULED_SEND_QUEUE,
            ZaxorPrefs.SMART_TEMPLATE_VARS,
            ZaxorPrefs.SMART_OCR_ENTITIES,
            ZaxorPrefs.CONTACT_MILESTONES,
            ZaxorPrefs.WATERMARK_PRESETS,
            ZaxorPrefs.DOC_BW_SCAN_FILTER,
            ZaxorPrefs.AUTO_EARPIECE_VOICE,
            ZaxorPrefs.VOICE_TO_TRANSLATE,
            ZaxorPrefs.CHAT_MEDIA_ZIP_ARCHIVE,
            ZaxorPrefs.SMART_GROUP_DIGEST,
            ZaxorPrefs.CELLULAR_ULTRA_SAVER,
            ZaxorPrefs.IN_CALL_QUICK_MEMO,
            ZaxorPrefs.READING_POSITION_PIN,
            ZaxorPrefs.AUTO_HIDE_STALE_OTP_OA
        };
        for (String key : boolKeys) map.put(key, "b");

        String[] intKeys = {
            ZaxorPrefs.MESSAGE_INPUT_LINES,
            ZaxorPrefs.LIQUID_GLASS_BLUR_DP,
            ZaxorPrefs.LIQUID_GLASS_REFRACT_DP,
            ZaxorPrefs.LIQUID_GLASS_TINT_LIGHT,
            ZaxorPrefs.LIQUID_GLASS_TINT_DARK,
            ZaxorPrefs.LIQUID_GLASS_DISPERSION,
            ZaxorPrefs.CALL_RECORDING_VIDEO_QUALITY,
            ZaxorPrefs.CALL_RECORDING_AAC_KBPS,
            ZaxorPrefs.CALL_RECORDING_OPUS_KBPS,
            ZaxorPrefs.ACCENT_COLOR,
            ZaxorPrefs.ACCENT_HEADER_END,
            ZaxorPrefs.BACKUP_INTERVAL_HOURS,
            ZaxorPrefs.VIDEO_LIMIT_MBPS,
            ZaxorPrefs.TEXT_BUBBLE_WIDTH,
            ZaxorPrefs.TEXT_BUBBLE_SPACING,
            ZaxorPrefs.AVATAR_COMET_COLOR,
            ZaxorPrefs.NOTIFICATION_COOLDOWN_SEC,
            ZaxorPrefs.CHAT_TEXT_COLOR_OUT,
            ZaxorPrefs.CHAT_TEXT_COLOR_IN,
            ZaxorPrefs.CHAT_TEXT_COLOR_LINK,
            ZaxorPrefs.CHAT_BUBBLE_COLOR_OUT,
            ZaxorPrefs.CHAT_BUBBLE_COLOR_IN,
            ZaxorPrefs.APP_FONT_SCALE_PERCENT,
            ZaxorPrefs.HIGH_REFRESH_RATE_MODE,
            ZaxorPrefs.NOTIFICATION_PRIVACY_MODE,
            ZaxorPrefs.CHAT_WALLPAPER_MODE,
            ZaxorPrefs.CHAT_WALLPAPER_COLOR,
            ZaxorPrefs.CHAT_WALLPAPER_DIM,
            ZaxorPrefs.CALL_RECORDING_RETENTION_DAYS,
            ZaxorPrefs.CUSTOM_TTL_SECONDS,
            ZaxorPrefs.VOICE_PLAYBACK_SPEED_PCT,
            ZaxorPrefs.AUTO_REPLY_COOLDOWN_MIN,
            ZaxorPrefs.MESSAGE_SHIELD_BLUR_DP,
            ZaxorPrefs.OLED_DIMMER_INTENSITY,
            ZaxorPrefs.OLED_DIMMER_WARMTH,
            ZaxorPrefs.VIDEO_BEAUTY_PRESET,
            ZaxorPrefs.VIDEO_BEAUTY_SMOOTH,
            ZaxorPrefs.VIDEO_BEAUTY_BRIGHT,
            ZaxorPrefs.VIDEO_BEAUTY_ROSY,
            ZaxorPrefs.VIDEO_BEAUTY_WARMTH,
            ZaxorPrefs.VIDEO_BEAUTY_CLARITY,
            ZaxorPrefs.AUTO_CACHE_JANITOR_DAYS,
            ZaxorPrefs.CALL_RECORDING_PLAYBACK_SPEED_PCT,
            ZaxorPrefs.CALL_SHIELD_MODE,
            ZaxorPrefs.CALL_SHIELD_SCOPE,
            ZaxorPrefs.CALL_SHIELD_START_HOUR,
            ZaxorPrefs.CALL_SHIELD_END_HOUR,
            ZaxorPrefs.CALL_HAPTIC_PACER_MIN,
            ZaxorPrefs.CALL_SLEEP_AUTO_HANGUP_MIN,
            ZaxorPrefs.CAMERA_CAPTURE_QUALITY_MODE,
            ZaxorPrefs.CHAT_FILE_KEEPER_MAX_MB,
            ZaxorPrefs.UI_DESIGN_STYLE
        };
        for (String key : intKeys) map.put(key, "i");

        String[] stringKeys = {
            ZaxorPrefs.NAV_TAB_ORDER,
            ZaxorPrefs.NAV_START_TAB,
            ZaxorPrefs.CALL_RECORDING_VIDEO_CODEC,
            ZaxorPrefs.CALL_RECORDING_AUDIO_CODEC,
            ZaxorPrefs.SETTINGS_LABEL,
            ZaxorPrefs.DEFAULT_INBOX_FILTER,
            ZaxorPrefs.INBOX_FILTER_VISIBLE_MODES,
            ZaxorPrefs.COMPOSER_ICONS_ORDER,
            ZaxorPrefs.COMPOSER_ICONS_HIDDEN,
            ZaxorPrefs.CHAT_TAGS_DEFINITIONS_JSON,
            ZaxorPrefs.DEFAULT_PHOTO_QUALITY,
            ZaxorPrefs.INLINE_TRANSLATOR_LANG,
            ZaxorPrefs.AUTO_REPLY_MESSAGE,
            ZaxorPrefs.LANGUAGE_OVERRIDE,
            ZaxorPrefs.OA_ALLOWLIST_KEYWORDS,
            ZaxorPrefs.REMINDER_CUSTOM_TEMPLATES_JSON,
            ZaxorPrefs.SLASH_SNIPPETS_JSON,
            ZaxorPrefs.OFF_DUTY_WORK_KEYWORDS,
            ZaxorPrefs.STORAGE_RADAR_WHITELIST_CSV,
            ZaxorPrefs.AUTO_KEEP_VIP_CHATS_CSV
        };
        for (String key : stringKeys) map.put(key, "s");

        return Collections.unmodifiableMap(map);
    }

    /** Returns true when a preference key is in the explicit portable user-configuration allowlist. */
    public static boolean isBackupableKey(String key) {
        return key != null && PORTABLE_PREF_TYPES.containsKey(key);
    }

    /** Pure JSON serializer for unit tests and on-device export. */
    public static String exportToJson(Map<String, ?> allPrefs, String appVersion) {
        Map<String, Object> root = new LinkedHashMap<>();
        Map<String, Object> prefsObj = new LinkedHashMap<>();
        root.put("format", FORMAT);
        root.put("schemaVersion", SCHEMA_VERSION);
        root.put("exportedAt", System.currentTimeMillis());
        root.put("appVersion", appVersion == null ? "" : appVersion);
        if (allPrefs != null) {
            for (Map.Entry<String, ?> entry : allPrefs.entrySet()) {
                String key = entry.getKey();
                Object val = entry.getValue();
                if (!isBackupableKey(key) || val == null) continue;
                Map<String, Object> wrapped = new LinkedHashMap<>();
                if (val instanceof Boolean) {
                    wrapped.put("t", "b");
                    wrapped.put("v", val);
                } else if (val instanceof Integer) {
                    wrapped.put("t", "i");
                    wrapped.put("v", val);
                } else if (val instanceof Long) {
                    wrapped.put("t", "l");
                    wrapped.put("v", val);
                } else if (val instanceof Float) {
                    wrapped.put("t", "f");
                    wrapped.put("v", ((Float) val).doubleValue());
                } else if (val instanceof String) {
                    wrapped.put("t", "s");
                    wrapped.put("v", val);
                } else if (val instanceof Set) {
                    List<Object> arr = new ArrayList<>();
                    for (Object elem : (Set<?>) val) {
                        if (elem instanceof String) arr.add(elem);
                    }
                    wrapped.put("t", "ss");
                    wrapped.put("v", arr);
                } else {
                    continue;
                }
                prefsObj.put(key, wrapped);
            }
        }
        root.put("prefs", prefsObj);
        return SimpleJson.stringify(root, true);
    }

    /** Pure JSON parser & strict validator/clamper for unit tests and on-device import. */
    @SuppressWarnings("unchecked")
    public static ParseResult parseBackupJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new ParseResult(new LinkedHashMap<>(), 0, "empty");
        }
        if (json.length() > MAX_JSON_BYTES) {
            return new ParseResult(new LinkedHashMap<>(), 0, "too_large");
        }
        try {
            Map<String, Object> root = SimpleJson.parseObject(json);
            if (!FORMAT.equals(root.get("format"))) {
                return new ParseResult(new LinkedHashMap<>(), 0, "invalid_format");
            }
            Object ver = root.get("schemaVersion");
            if (!(ver instanceof Number) || ((Number) ver).intValue() != SCHEMA_VERSION) {
                return new ParseResult(new LinkedHashMap<>(), 0, "unsupported_version");
            }
            Object rawPrefs = root.get("prefs");
            if (!(rawPrefs instanceof Map)) {
                return new ParseResult(new LinkedHashMap<>(), 0, "missing_prefs");
            }
            Map<String, Object> prefsObj = (Map<String, Object>) rawPrefs;
            Map<String, Object> result = new LinkedHashMap<>();
            int skipped = 0;
            for (Map.Entry<String, Object> entry : prefsObj.entrySet()) {
                String key = entry.getKey();
                if (!isBackupableKey(key) || !(entry.getValue() instanceof Map)) {
                    skipped++;
                    continue;
                }
                Map<String, Object> wrapped = (Map<String, Object>) entry.getValue();
                Object typeObj = wrapped.get("t");
                Object raw = wrapped.get("v");
                if (!(typeObj instanceof String) || raw == null) {
                    skipped++;
                    continue;
                }
                Object parsed = validateValue(key, (String) typeObj, raw);
                if (parsed == null) {
                    skipped++;
                } else {
                    result.put(key, parsed);
                }
            }
            return new ParseResult(result, skipped, null);
        } catch (SimpleJson.ParseException failure) {
            return new ParseResult(new LinkedHashMap<>(), 0, "malformed_json");
        }
    }

    private static Object validateValue(String key, String type, Object raw) {
        String expectedType = PORTABLE_PREF_TYPES.get(key);
        if (expectedType == null || !expectedType.equals(type)) return null;
        switch (type) {
            case "b":
                return raw instanceof Boolean ? raw : null;
            case "i":
                if (!(raw instanceof Number)) return null;
                long longVal = ((Number) raw).longValue();
                if (longVal < Integer.MIN_VALUE || longVal > Integer.MAX_VALUE) return null;
                return clampIntKey(key, (int) longVal);
            case "l":
                if (!(raw instanceof Number)) return null;
                return ((Number) raw).longValue();
            case "f":
                if (!(raw instanceof Number)) return null;
                float f = ((Number) raw).floatValue();
                return Float.isNaN(f) || Float.isInfinite(f) ? null : f;
            case "s":
                if (!(raw instanceof String)) return null;
                String s = (String) raw;
                if (ZaxorPrefs.DEFAULT_INBOX_FILTER.equals(key)) {
                    String upper = s.trim().toUpperCase(Locale.ROOT);
                    if ("PRIORITY".equals(upper) || "OTHER".equals(upper)
                            || "UNREAD".equals(upper) || "DIRECT".equals(upper) || "GROUPS".equals(upper)
                            || "STRANGERS".equals(upper) || "OA".equals(upper)) {
                        return upper;
                    }
                    return "ALL";
                }
                if (ZaxorPrefs.INBOX_FILTER_VISIBLE_MODES.equals(key)) {
                    return app.zaxor.extension.zalo.messages.InboxFilter.sanitizeVisibleModes(s);
                }
                if (ZaxorPrefs.DEFAULT_PHOTO_QUALITY.equals(key)) {
                    String lower = s.trim().toLowerCase(Locale.ROOT);
                    if ("original".equals(lower) || "hd".equals(lower) || "default".equals(lower)) {
                        return lower;
                    }
                    return "original";
                }
                if (ZaxorPrefs.INLINE_TRANSLATOR_LANG.equals(key)) {
                    return app.zaxor.extension.zalo.chat.MessageTranslator.normalizeLang(s);
                }
                if (ZaxorPrefs.LANGUAGE_OVERRIDE.equals(key)) {
                    return ZaxorPrefs.normalizeLanguageOverride(s);
                }
                if (ZaxorPrefs.CHAT_TAGS_DEFINITIONS_JSON.equals(key)) {
                    return app.zaxor.extension.zalo.messages.ChatTags.sanitizeDefinitionsJson(s);
                }
                String safeStr = stripUnsafeChars(s);
                return safeStr.length() <= 512 ? safeStr : safeStr.substring(0, 512);
            case "ss":
                if (!(raw instanceof List)) return null;
                List<?> arr = (List<?>) raw;
                if (arr.size() > 256) return null;
                Set<String> set = new HashSet<>();
                for (Object elem : arr) {
                    if (elem instanceof String) set.add((String) elem);
                }
                return set;
            default:
                return null;
        }
    }

    private static String stripUnsafeChars(String raw) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); ) {
            int cp = raw.codePointAt(i);
            i += Character.charCount(cp);
            if ((Character.isISOControl(cp) && cp != '\n')
                    || cp == 0x061C || cp == 0x200E || cp == 0x200F
                    || (cp >= 0x202A && cp <= 0x202E)
                    || (cp >= 0x2066 && cp <= 0x2069)) {
                continue;
            }
            sb.appendCodePoint(cp);
        }
        return sb.toString();
    }

    private static int clampIntKey(String key, int value) {
        if (ZaxorPrefs.MESSAGE_INPUT_LINES.equals(key)) {
            return Math.max(0, Math.min(25, value));
        }
        if (ZaxorPrefs.BACKUP_INTERVAL_HOURS.equals(key)) {
            return (value == 1 || value == 3 || value == 6 || value == 12) ? value : 0;
        }
        if (ZaxorPrefs.CALL_RECORDING_VIDEO_QUALITY.equals(key)) {
            return Math.max(0, Math.min(app.zaxor.extension.zalo.call.RecordingCodecs.MAX_VIDEO_LEVEL, value));
        }
        if (ZaxorPrefs.CALL_RECORDING_AAC_KBPS.equals(key)) {
            return Math.max(32, Math.min(320, value));
        }
        if (ZaxorPrefs.CALL_RECORDING_OPUS_KBPS.equals(key)) {
            return Math.max(16, Math.min(256, value));
        }
        if (ZaxorPrefs.ACCENT_COLOR.equals(key) || ZaxorPrefs.ACCENT_HEADER_END.equals(key)) {
            return value == 0 ? 0 : (value | 0xFF000000);
        }
        if (ZaxorPrefs.LIQUID_GLASS_BLUR_DP.equals(key)) {
            return Math.max(0, Math.min(8, value));
        }
        if (ZaxorPrefs.LIQUID_GLASS_REFRACT_DP.equals(key)) {
            return Math.max(0, Math.min(24, value));
        }
        if (ZaxorPrefs.LIQUID_GLASS_TINT_LIGHT.equals(key) || ZaxorPrefs.LIQUID_GLASS_TINT_DARK.equals(key)) {
            return Math.max(0, Math.min(80, value));
        }
        if (ZaxorPrefs.LIQUID_GLASS_DISPERSION.equals(key)) {
            return Math.max(0, Math.min(100, value));
        }
        if (ZaxorPrefs.VIDEO_LIMIT_MBPS.equals(key)) return ZaxorExtras.normalizeVideoLimit(value);
        if (ZaxorPrefs.TEXT_BUBBLE_WIDTH.equals(key)) return TextBubbleLayout.normalize(value, true);
        if (ZaxorPrefs.TEXT_BUBBLE_SPACING.equals(key)) return TextBubbleLayout.normalize(value, false);
        if (ZaxorPrefs.AVATAR_COMET_COLOR.equals(key)) {
            return Math.max(0, Math.min(6, value));
        }
        if (ZaxorPrefs.NOTIFICATION_COOLDOWN_SEC.equals(key)) {
            return (value == 5 || value == 15 || value == 30 || value == 60) ? value : 0;
        }
        if (ZaxorPrefs.APP_FONT_SCALE_PERCENT.equals(key)) {
            return (value == 89 || value == 100 || value == 110 || value == 121
                || value == 133 || value == 146 || value == 160) ? value : 0;
        }
        if (ZaxorPrefs.CHAT_TEXT_COLOR_OUT.equals(key)
                || ZaxorPrefs.CHAT_TEXT_COLOR_IN.equals(key)
                || ZaxorPrefs.CHAT_TEXT_COLOR_LINK.equals(key)
                || ZaxorPrefs.CHAT_BUBBLE_COLOR_OUT.equals(key)
                || ZaxorPrefs.CHAT_BUBBLE_COLOR_IN.equals(key)
                || ZaxorPrefs.CHAT_WALLPAPER_COLOR.equals(key)) {
            return value == 0 ? 0 : (value | 0xFF000000);
        }
        if (ZaxorPrefs.HIGH_REFRESH_RATE_MODE.equals(key)) {
            return (value == 1 || value == 60 || value == 90) ? value : 0;
        }
        if (ZaxorPrefs.NOTIFICATION_PRIVACY_MODE.equals(key)) {
            return (value == 1 || value == 2) ? value : 0;
        }
        if (ZaxorPrefs.CHAT_WALLPAPER_MODE.equals(key)) {
            // Mode 3 (gallery photo) depends on a device-local file and is not portable across backups.
            return (value == 1 || value == 2) ? value : 0;
        }
        if (ZaxorPrefs.CHAT_WALLPAPER_DIM.equals(key)) {
            return (value == 25 || value == 45 || value == 65) ? value : 0;
        }
        if (ZaxorPrefs.CALL_RECORDING_RETENTION_DAYS.equals(key)) {
            return (value == 30 || value == 60 || value == 90) ? value : 0;
        }
        if (ZaxorPrefs.CUSTOM_TTL_SECONDS.equals(key)) {
            return Math.max(0, Math.min(2_592_000, value));
        }
        if (ZaxorPrefs.VOICE_PLAYBACK_SPEED_PCT.equals(key)) {
            return (value == 75 || value == 100 || value == 125 || value == 150 || value == 175 || value == 200) ? value : 100;
        }
        if (ZaxorPrefs.AUTO_REPLY_COOLDOWN_MIN.equals(key)) {
            return Math.max(1, Math.min(180, value));
        }
        if (ZaxorPrefs.MESSAGE_SHIELD_BLUR_DP.equals(key)) {
            return (value == 8 || value == 14 || value == 22) ? value : 14;
        }
        if (ZaxorPrefs.OLED_DIMMER_INTENSITY.equals(key)) {
            return Math.max(0, Math.min(75, value));
        }
        if (ZaxorPrefs.OLED_DIMMER_WARMTH.equals(key)) {
            return Math.max(0, Math.min(60, value));
        }
        if (ZaxorPrefs.VIDEO_BEAUTY_PRESET.equals(key)) {
            return Math.max(-1, Math.min(6, value));
        }
        if (ZaxorPrefs.VIDEO_BEAUTY_SMOOTH.equals(key)
                || ZaxorPrefs.VIDEO_BEAUTY_BRIGHT.equals(key)
                || ZaxorPrefs.VIDEO_BEAUTY_ROSY.equals(key)
                || ZaxorPrefs.VIDEO_BEAUTY_WARMTH.equals(key)
                || ZaxorPrefs.VIDEO_BEAUTY_CLARITY.equals(key)) {
            return Math.max(0, Math.min(100, value));
        }
        if (ZaxorPrefs.AUTO_CACHE_JANITOR_DAYS.equals(key)) {
            return (value == 30 || value == 60 || value == 90) ? value : 0;
        }
        if (ZaxorPrefs.CALL_RECORDING_PLAYBACK_SPEED_PCT.equals(key)) {
            return (value == 75 || value == 100 || value == 125 || value == 150 || value == 175 || value == 200) ? value : 100;
        }
        if (ZaxorPrefs.CALL_SHIELD_SCOPE.equals(key) && value == 2) return 2;
        if (ZaxorPrefs.CALL_SHIELD_MODE.equals(key) || ZaxorPrefs.CALL_SHIELD_SCOPE.equals(key)) {
            return Math.max(0, Math.min(1, value));
        }
        if (ZaxorPrefs.CALL_SHIELD_START_HOUR.equals(key) || ZaxorPrefs.CALL_SHIELD_END_HOUR.equals(key)) {
            return Math.max(0, Math.min(23, value));
        }
        return value;
    }

    @SuppressWarnings("unchecked")
    public static int applyParsed(SharedPreferences prefs, ParseResult result) {
        if (prefs == null || result == null || !result.isOk() || result.entries.isEmpty()) return 0;
        SharedPreferences.Editor editor = prefs.edit();
        int applied = stageParsed(editor, result);
        editor.apply();
        app.zaxor.extension.zalo.extras.ZaloRemoteConfig.invalidateCache();
        return applied;
    }

    static int stageParsed(SharedPreferences.Editor editor, ParseResult result) {
        int applied = 0;
        for (Map.Entry<String, Object> entry : result.entries.entrySet()) {
            String key = entry.getKey();
            Object val = entry.getValue();
            if (val instanceof Boolean) {
                editor.putBoolean(key, (Boolean) val);
                applied++;
            } else if (val instanceof Integer) {
                editor.putInt(key, (Integer) val);
                applied++;
            } else if (val instanceof Long) {
                editor.putLong(key, (Long) val);
                applied++;
            } else if (val instanceof Float) {
                editor.putFloat(key, (Float) val);
                applied++;
            } else if (val instanceof String) {
                editor.putString(key, (String) val);
                applied++;
            } else if (val instanceof Set) {
                editor.putStringSet(key, new HashSet<>((Set<String>) val));
                applied++;
            }
        }
        // Reconcile legacy backup files that have send_original_photos without default_photo_quality.
        if (result.entries.containsKey(ZaxorPrefs.SEND_ORIGINAL_PHOTOS)
                && !result.entries.containsKey(ZaxorPrefs.DEFAULT_PHOTO_QUALITY)) {
            boolean orig = Boolean.TRUE.equals(result.entries.get(ZaxorPrefs.SEND_ORIGINAL_PHOTOS));
            editor.putString(ZaxorPrefs.DEFAULT_PHOTO_QUALITY, orig ? "original" : "default");
        }
        return applied;
    }

    /** Exports Zaxor settings to {@code Download/Zaxor/zaxor-settings-<time>.json}. */
    public static void exportToDownloads(Context context, ExportCallback callback) {
        Handler main = new Handler(Looper.getMainLooper());
        Thread worker = new Thread(() -> {
            SavedBackup saved = null;
            try {
                Map<String, ?> all = ZaxorPrefs.of(context).getAll();
                int count = 0;
                for (Map.Entry<String, ?> entry : all.entrySet()) {
                    Object val = entry.getValue();
                    if (isBackupableKey(entry.getKey()) && (val instanceof Boolean || val instanceof Integer
                            || val instanceof Long || val instanceof Float || val instanceof String
                            || val instanceof Set)) {
                        count++;
                    }
                }
                String json = exportToJson(all, ZaxorBuildInfo.version());
                String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
                String fileName = "zaxor-settings-" + stamp + ".json";
                saved = writeDownloadFile(context, fileName, json.getBytes(StandardCharsets.UTF_8), count);
                ZaxorLog.i(Patch.CORE, TAG, "exported " + count + " prefs to " + saved.displayPath);
            } catch (IOException | RuntimeException failure) {
                ZaxorLog.e(Patch.CORE, TAG, "settings export failed", failure);
            }
            SavedBackup out = saved;
            main.post(() -> {
                if (callback != null) callback.done(out);
            });
        }, "ZaxorSettingsExport");
        worker.setDaemon(true);
        worker.start();
    }

    public static void shareBackup(Context context, boolean vietnamese, Uri uri) {
        if (context == null || uri == null) return;
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("application/json");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.putExtra(Intent.EXTRA_SUBJECT,
                vietnamese ? "Sao lưu cấu hình Zaxor" : "Zaxor settings backup");
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            Intent chooser = Intent.createChooser(send,
                vietnamese ? "Chia sẻ tệp cấu hình Zaxor" : "Share Zaxor settings backup");
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(chooser);
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, TAG, "share backup chooser failed", failure);
        }
    }

    private static SavedBackup writeDownloadFile(Context context, String name, byte[] bytes, int count) throws IOException {
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver resolver = context.getContentResolver();
            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, name);
            values.put(MediaStore.Downloads.MIME_TYPE, "application/json");
            values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + FOLDER);
            values.put(MediaStore.Downloads.IS_PENDING, 1);
            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) throw new IOException("MediaStore insert failed");
            try (OutputStream out = resolver.openOutputStream(uri)) {
                if (out == null) throw new IOException("no output stream");
                out.write(bytes);
                out.flush();
            } catch (IOException | RuntimeException failure) {
                resolver.delete(uri, null, null);
                throw failure;
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.Downloads.IS_PENDING, 0);
            resolver.update(uri, done, null, null);
            return new SavedBackup("Download/" + FOLDER + "/" + name, uri, count);
        }
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), FOLDER);
        if (!dir.exists() && !dir.mkdirs()) throw new IOException("Cannot create Downloads/Zaxor");
        File file = new File(dir, name);
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(bytes);
            out.flush();
        }
        return new SavedBackup(file.getAbsolutePath(), null, count);
    }

    /** Launches SAF document picker to import a previously exported Zaxor JSON backup. */
    public static boolean pickAndRestore(Context context, boolean darkMode, boolean vietnamese, Runnable onRestored) {
        Context base = context;
        while (base instanceof ContextWrapper && !(base instanceof Activity)) {
            base = ((ContextWrapper) base).getBaseContext();
        }
        if (!(base instanceof Activity)) return false;
        Activity activity = (Activity) base;
        if (activity.isFinishing() || activity.isDestroyed()) return false;
        SettingsBackup fragment = new SettingsBackup();
        Bundle args = new Bundle();
        args.putBoolean(ARG_DARK_MODE, darkMode);
        args.putBoolean(ARG_VIETNAMESE, vietnamese);
        fragment.setArguments(args);
        fragment.darkMode = darkMode;
        fragment.vietnamese = vietnamese;
        fragment.onRestored = onRestored;
        activity.getFragmentManager().beginTransaction().add(fragment, TAG).commitAllowingStateLoss();
        return true;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle args = getArguments();
        if (args != null) {
            darkMode = args.getBoolean(ARG_DARK_MODE, darkMode);
            vietnamese = args.getBoolean(ARG_VIETNAMESE, vietnamese);
        }
        if (savedInstanceState != null) return;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[] { "application/json", "text/plain" });
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            startActivityForResult(intent, PICK_BACKUP);
        } catch (ActivityNotFoundException failure) {
            ZaxorLog.w(Patch.CORE, TAG, "no document picker for backup restore", failure);
            Toast.makeText(getActivity(),
                vietnamese ? "Không thể mở trình chọn tệp." : "Cannot open file picker.",
                Toast.LENGTH_SHORT).show();
            detachSelf();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_BACKUP) return;
        Activity activity = getActivity();
        if (activity != null && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            handleSelectedUri(activity, data.getData());
        }
        detachSelf();
    }

    private void handleSelectedUri(Activity activity, Uri uri) {
        final Context appCtx = activity.getApplicationContext();
        final boolean dark = darkMode;
        final boolean vi = vietnamese;
        final Runnable callback = onRestored;
        Handler main = new Handler(Looper.getMainLooper());
        Thread worker = new Thread(() -> {
            try (InputStream in = appCtx.getContentResolver().openInputStream(uri)) {
                if (in == null) throw new IOException("empty stream");
                ByteArrayOutputStream buf = new ByteArrayOutputStream();
                byte[] chunk = new byte[4096];
                int total = 0;
                int n;
                while ((n = in.read(chunk)) >= 0) {
                    total += n;
                    if (total > MAX_JSON_BYTES) {
                        main.post(() -> Toast.makeText(appCtx,
                            vi ? "Tệp quá lớn (tối đa 256 KB)." : "File too large (max 256 KB).",
                            Toast.LENGTH_LONG).show());
                        return;
                    }
                    buf.write(chunk, 0, n);
                }
                String json = new String(buf.toByteArray(), StandardCharsets.UTF_8);
                ParseResult parsed = parseBackupJson(json);
                main.post(() -> {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    if (!parsed.isOk() || parsed.entries.isEmpty()) {
                        Toast.makeText(activity,
                            vi ? "Tệp sao lưu không hợp lệ hoặc trống." : "Invalid or empty Zaxor backup file.",
                            Toast.LENGTH_LONG).show();
                        return;
                    }
                    int count = parsed.entries.size();
                    ZaloUi.confirm(activity, dark,
                        vi ? "Khôi phục cấu hình Zaxor?" : "Restore Zaxor settings?",
                        vi
                            ? "Tìm thấy " + count + " thiết lập hợp lệ. Khôi phục ngay bây giờ?"
                            : "Found " + count + " valid settings. Restore them now?",
                        vi ? "Hủy" : "Cancel",
                        vi ? "Khôi phục" : "Restore",
                        null,
                        () -> {
                            int applied = applyParsed(ZaxorPrefs.of(activity), parsed);
                            ZaxorLog.i(Patch.CORE, TAG, "restored " + applied + " prefs (skipped=" + parsed.skippedCount + ")");
                            Toast.makeText(activity,
                                vi ? "Đã khôi phục " + applied + " thiết lập Zaxor!" : "Restored " + applied + " Zaxor settings!",
                                Toast.LENGTH_SHORT).show();
                            app.zaxor.extension.zalo.ui.MessageShield.refreshAll();
                            app.zaxor.extension.zalo.ui.RecentsPrivacy.refreshAll();
                            app.zaxor.extension.zalo.ui.HighRefreshRate.refreshAll();
                            app.zaxor.extension.zalo.ui.OledNightDimmer.refreshAll();
                            app.zaxor.extension.zalo.ui.DualPaneFoldableLayout.refreshAll();
                            app.zaxor.extension.zalo.ui.ChatFocusReader.refreshAll();
                            app.zaxor.extension.zalo.appearance.ChatWallpaper.refreshAll();
                            app.zaxor.extension.zalo.messages.ChatTags.invalidateCache();
                            app.zaxor.extension.zalo.navigation.LiquidGlassNav.applyConfig(activity);
                            app.zaxor.extension.zalo.messages.InboxFilter.resetSessionDefault();
                            app.zaxor.extension.zalo.chat.StickerSendGuard.reset();
                            app.zaxor.extension.zalo.messages.NotificationCooldown.reset();
                            app.zaxor.extension.zalo.messages.FastNotifications.invalidateCache();
                            app.zaxor.extension.zalo.messages.FastNotifications.syncKeepAliveService(
                                activity,
                                app.zaxor.extension.zalo.messages.FastNotifications.isKeepAliveEnabled(activity));
                            app.zaxor.extension.zalo.messages.SmartAutoReply.resetState();
                            if (callback != null) callback.run();
                            RestartPrompt.ask(activity, dark, null);
                        });
                });
            } catch (IOException | RuntimeException failure) {
                ZaxorLog.e(Patch.CORE, TAG, "backup restore failed", failure);
                main.post(() -> Toast.makeText(appCtx,
                    vi ? "Không thể đọc tệp sao lưu." : "Unable to read backup file.",
                    Toast.LENGTH_LONG).show());
            }
        }, "ZaxorSettingsImport");
        worker.setDaemon(true);
        worker.start();
    }

    private void detachSelf() {
        try {
            if (getFragmentManager() != null) {
                getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
            }
        } catch (RuntimeException ignored) { }
    }
}
