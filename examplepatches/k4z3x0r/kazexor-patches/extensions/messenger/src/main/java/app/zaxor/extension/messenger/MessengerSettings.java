/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import app.zaxor.aurora.AuroraFlagLabStore;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lock-free cached settings store for Messenger X0R.
 *
 * <p>All hot-path feature queries read from in-memory volatile/ConcurrentHashMap caches rather than
 * hitting SharedPreferences on render or IPC threads, eliminating the CPU spin bug seen in legacy
 * Messenger patch suites.
 */
public final class MessengerSettings {
    private static final String PREFS_NAME = "zaxor_messenger_patches";
    private static final int BACKUP_SCHEMA_VERSION = 1;
    private static final int MAX_BACKUP_JSON_CHARS = 65_536;

    public static final String KEY_PAUSED = "msg_master_paused";
    public static final String KEY_LANGUAGE = "msg_language";
    public static final String KEY_QUICK_PILL = "msg_show_quick_pill";
    public static final String KEY_HIDE_IN_APP_SETTINGS = "msg_hide_in_app_settings";
    public static final String KEY_NOTE_LIMIT = "msg_note_char_limit";
    public static final String KEY_QUICKSNAP_AUTOSAVE = "msg_quicksnap_autosave";
    public static final String KEY_BUBBLES_MODE = "msg_bubbles_mode";
    public static final String KEY_REFRESH_RATE_HZ = "msg_refresh_rate_hz";
    public static final String KEY_STORY_RING_PCT = "msg_story_ring_pct";
    public static final String KEY_HOME_HEADER_TEXT = "msg_home_header_text";
    public static final String KEY_HOME_HEADER_CENTER = "msg_home_header_center";
    public static final String KEY_HIDDEN_WORDS = "msg_hidden_words";
    public static final String KEY_AUTO_REPLY_KEYWORDS = "msg_auto_reply_keywords";
    public static final String KEY_AUTO_REPLY_TEXT = "msg_auto_reply_text";
    public static final String KEY_AUTO_REPLY_COOLDOWN_SEC = "msg_auto_reply_cooldown_sec";
    public static final String KEY_QUIET_MODE_UNTIL = "msg_quiet_mode_until";
    public static final String KEY_QUIET_MODE_DAILY = "msg_quiet_mode_daily";
    public static final String KEY_QUIET_MODE_FROM_MIN = "msg_quiet_mode_from_min";
    public static final String KEY_QUIET_MODE_TO_MIN = "msg_quiet_mode_to_min";
    public static final String KEY_MATERIAL_YOU_BLACK = "msg_material_you_black";
    public static final String KEY_MATERIAL_YOU_STYLE = "msg_material_you_style";
    public static final String KEY_TAB_BAR_OPACITY_PCT = "msg_tab_bar_opacity_pct";
    public static final String KEY_STORY_ROW_SCALE_PCT = "msg_story_row_scale_pct";
    public static final String KEY_AVATAR_ROUNDED = "msg_avatar_rounded";
    public static final String KEY_INVISIBLE_ALPHA_PCT = "msg_invisible_alpha_pct";
    public static final String KEY_CALL_REC_STEREO = "msg_call_rec_stereo";
    public static final String KEY_CALL_REC_VIDEO = "msg_call_rec_video";
    public static final String KEY_HIDDEN_CHAT_KEYS = "msg_hidden_chat_keys";
    public static final String KEY_LOCAL_PIN_KEYS = "msg_local_pin_keys";
    public static final String KEY_LOCAL_READ_MAP = "msg_local_read_map";
    public static final String KEY_LOCAL_READ_HELD = "msg_local_read_held";
    public static final String KEY_SPECIAL_CONTACT_IDS = "msg_special_contact_ids";
    public static final String KEY_CHAT_MENU_HIDDEN = "msg_chat_menu_hidden";
    public static final String KEY_PROFILE_MENU_HIDDEN = "msg_profile_menu_hidden";
    public static final String KEY_MSG_ACTIONS_HIDDEN = "msg_actions_hidden";
    public static final String KEY_SCHEDULED_MSGS_JSON = "msg_scheduled_msgs_json";
    public static final String KEY_UI_LIGHT_THEME = "msg_ui_light_theme";
    public static final String KEY_UI_FOLLOW_PHONE_THEME = "msg_ui_follow_phone_theme";
    public static final String KEY_FOCUS_LIMIT_MIN = "msg_focus_limit_min";
    public static final String KEY_VOICE_SPEED_X100 = "msg_voice_speed_x100";
    public static final String KEY_LIQUID_GLASS_STYLE = "msg_liquid_glass_style";
    public static final String KEY_LIQUID_GLASS_SEARCH_BAR = "msg_liquid_glass_search_bar";
    public static final String KEY_LIQUID_GLASS_DOCK_STRETCH = "msg_liquid_glass_dock_stretch";
    public static final String KEY_RECALLED_BADGE = "msg_recalled_badge";
    public static final String KEY_RECALLED_VAULT_LOG = "msg_recalled_vault_log";
    public static final String KEY_RECALLED_MEDIA_ARCHIVE = "msg_recalled_media_archive";
    public static final String KEY_RECALLED_KEEP_OWN = "msg_recalled_keep_own";
    public static final String KEY_RECALLED_INBOX_SNIPPET = "msg_recalled_inbox_snippet";
    public static final String KEY_RECALLED_EDIT_HISTORY = "msg_recalled_edit_history";
    public static final String KEY_RECALLED_INSTANT_ALERT = "msg_recalled_instant_alert";
    public static final String KEY_RECALLED_VAULT_LOCK = "msg_recalled_vault_lock";
    public static final String KEY_RECALLED_BADGE_HEX = "msg_recalled_badge_hex";
    public static final String KEY_RECALLED_BODY_HEX = "msg_recalled_body_hex";
    public static final String KEY_RECALLED_TEXT_EFFECT = "msg_recalled_text_effect";
    public static final String KEY_RECALLED_CUSTOM_LABEL = "msg_recalled_custom_label";
    public static final String KEY_RECALLED_FONT_STYLE = "msg_recalled_font_style";
    public static final String KEY_RECALLED_BADGE_SCALE = "msg_recalled_badge_scale";
    public static final String KEY_RECALLED_STRIKE_BODY = "msg_recalled_strike_body";
    public static final String KEY_RECALLED_UNDERLINE_BADGE = "msg_recalled_underline_badge";
    public static final String KEY_TRANSLATE_TARGET_LANG = "msg_translate_target_lang";
    public static final String KEY_TRANSLATE_PIN_BADGE = "msg_translate_pin_badge";
    public static final String KEY_TIMESTAMP_TIMEZONE_ID = "msg_timestamp_timezone_id";
    public static final String KEY_THREAD_TIMEZONES_JSON = "msg_thread_timezones_json";
    public static final String KEY_LOCKED_THREADS_JSON = "msg_locked_threads_json";
    public static final String KEY_SCHEDULED_QUEUE_JSON = "msg_scheduled_queue_json";
    public static final String KEY_E2EE_PINS_JSON = "msg_e2ee_pins_json";
    public static final String KEY_KEYWORD_SHIELD_CSV = "msg_keyword_shield_csv";
    public static final String KEY_VIP_RADAR_JSON = "msg_vip_radar_json";
    public static final String KEY_CUSTOM_SOUND_URI = "msg_custom_sound_uri";
    public static final String KEY_HIDDEN_MSG_ACTIONS_CSV = "msg_hidden_msg_actions_csv";
    private static final String KEY_PROFILE_PRE_SNAPSHOT = "msg_profile_pre_snapshot";

    private static final Set<String> APPLIED_FEATURES = ConcurrentHashMap.newKeySet();
    private static final ConcurrentHashMap<String, String> PATCH_DEFAULTS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Object> CACHE = new ConcurrentHashMap<>();

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;
    private static volatile boolean cacheHydrated;
    private static volatile boolean cachedPaused;

    private MessengerSettings() {}

    public static synchronized void init(Context context) {
        if (context != null) {
            Context app = context.getApplicationContext();
            appContext = app != null ? app : context;
            AuroraFlagLabStore.registerContext(appContext);
        }
        if (appContext == null) {
            appContext = tryActivityThreadApplication();
        }
        if (appContext != null && prefs == null) {
            try {
                prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                reloadCacheFromPrefs();
            } catch (Throwable t) {
                MessengerLogger.w("SharedPreferences init deferred: " + t.getMessage());
            }
        }
    }

    public static Context getAppContext() {
        if (appContext == null) {
            appContext = tryActivityThreadApplication();
        }
        return appContext;
    }

    @SuppressLint("PrivateApi")
    private static Context tryActivityThreadApplication() {
        Class<?> at = app.zaxor.aurora.AuroraReflectCache.findClass("android.app.ActivityThread");
        if (at == null) return null;
        Object currentApp = app.zaxor.aurora.AuroraReflectCache.invokeStatic(at, "currentApplication", new Class<?>[0]);
        return currentApp instanceof Context ? (Context) currentApp : null;
    }

    private static void reloadCacheFromPrefs() {
        SharedPreferences sp = prefs;
        if (sp == null) return;
        Map<String, ?> all = sp.getAll();
        CACHE.clear();
        if (all != null) {
            for (Map.Entry<String, ?> e : all.entrySet()) {
                if (e.getKey() != null && e.getValue() != null) {
                    String name = e.getKey();
                    Object raw = e.getValue();
                    if (raw instanceof String && MessengerPrivateValues.protects(name)) {
                        try {
                            String value = MessengerPrivateValues.decode(name, (String) raw);
                            CACHE.put(name, value);
                            if (!value.isEmpty() && !((String) raw).startsWith(MessengerPrivateValues.PREFIX)) {
                                sp.edit().putString(name, MessengerPrivateValues.encode(name, value)).apply();
                            }
                        } catch (java.security.GeneralSecurityException | RuntimeException unavailable) {
                            MessengerLogger.w("Private setting unavailable; original retained");
                        }
                    } else {
                        CACHE.put(name, raw);
                    }
                }
            }
        }
        cacheHydrated = true;
        cachedPaused = getBooleanRaw(KEY_PAUSED, false);
    }

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            APPLIED_FEATURES.add(featureId);
        }
    }

    public static boolean isApplied(MessengerPatchFeature feature) {
        return feature != null && APPLIED_FEATURES.contains(feature.id);
    }

    public static boolean isApplied(String featureId) {
        return featureId != null && APPLIED_FEATURES.contains(featureId);
    }

    public static int getAppliedCount() {
        return APPLIED_FEATURES.size();
    }

    public static Set<String> getAppliedFeatureIds() {
        return Collections.unmodifiableSet(APPLIED_FEATURES);
    }

    public static void applyPatchDefault(String keyValue) {
        if (keyValue == null) return;
        int eq = keyValue.indexOf('=');
        if (eq <= 0) return;
        String key = keyValue.substring(0, eq).trim();
        String val = keyValue.substring(eq + 1).trim();
        if (!key.isEmpty()) {
            PATCH_DEFAULTS.put(key, val);
        }
    }

    public static boolean isPaused() {
        return cachedPaused || MessengerLogger.isSafeMode();
    }

    public static boolean isMasterPausedFlag() {
        return cachedPaused;
    }

    public static void setPaused(boolean paused) {
        cachedPaused = paused;
        putBoolean(KEY_PAUSED, paused);
        notifyLocalReadSettingsChanged();
        MessengerLogger.i("Master Pause -> " + paused);
    }

    public static String getLanguage() {
        return getString(KEY_LANGUAGE, patchDefaultString(KEY_LANGUAGE, "auto"));
    }

    public static void setLanguage(String lang) {
        String clean = app.zaxor.aurora.AuroraI18n.normalizeMode(lang);
        app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(clean);
        putString(KEY_LANGUAGE, clean);
    }

    public static boolean isQuickPillEnabled() {
        return getBooleanRaw(KEY_QUICK_PILL, patchDefaultBoolean(KEY_QUICK_PILL, false));
    }

    public static void setQuickPillEnabled(boolean enabled) {
        putBoolean(KEY_QUICK_PILL, enabled);
    }

    public static boolean isHideInAppSettingsEntry() {
        return getBooleanRaw(KEY_HIDE_IN_APP_SETTINGS, false);
    }

    public static void setHideInAppSettingsEntry(boolean hidden) {
        putBoolean(KEY_HIDE_IN_APP_SETTINGS, hidden);
    }

    public static boolean isUiLightTheme() {
        return getBooleanRaw(KEY_UI_LIGHT_THEME, false);
    }

    public static void setUiLightTheme(boolean light) {
        putBoolean(KEY_UI_LIGHT_THEME, light);
    }

    public static boolean isUiFollowPhoneTheme() {
        return getBooleanRaw(KEY_UI_FOLLOW_PHONE_THEME, false);
    }

    public static void setUiFollowPhoneTheme(boolean follow) {
        putBoolean(KEY_UI_FOLLOW_PHONE_THEME, follow);
    }

    public static boolean resolveUiLight(Context ctx) {
        if (!isUiFollowPhoneTheme()) {
            return isUiLightTheme();
        }
        try {
            android.content.res.Resources res = ctx != null
                    ? ctx.getResources()
                    : android.content.res.Resources.getSystem();
            if (res == null) return false;
            int uiMode = res.getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            return uiMode != android.content.res.Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean commitForRestart() {
        try {
            SharedPreferences sp = ensurePrefs();
            return sp == null || sp.edit().putLong("msg_last_restart_ns", System.nanoTime()).commit();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static int getNoteCharLimit() {
        int val = getInt(KEY_NOTE_LIMIT, patchDefaultInt(KEY_NOTE_LIMIT, 250));
        if (val < 60) return 60;
        if (val > 500) return 500;
        return val;
    }

    public static void setNoteCharLimit(int limit) {
        int clamped = Math.max(60, Math.min(500, limit));
        putInt(KEY_NOTE_LIMIT, clamped);
    }

    public static boolean isQuicksnapAutoSaveEnabled() {
        return getBooleanRaw(KEY_QUICKSNAP_AUTOSAVE, patchDefaultBoolean(KEY_QUICKSNAP_AUTOSAVE, false));
    }

    public static void setQuicksnapAutoSaveEnabled(boolean enabled) {
        putBoolean(KEY_QUICKSNAP_AUTOSAVE, enabled);
    }

    /** "chat_heads" (default when enabled), "bubbles" (Android 11+ native), or "stock". */
    public static String getBubblesMode() {
        String raw = getString(KEY_BUBBLES_MODE, patchDefaultString(KEY_BUBBLES_MODE, "chat_heads"));
        if ("bubbles".equals(raw) || "stock".equals(raw) || "chat_heads".equals(raw)) return raw;
        return "chat_heads";
    }

    public static void setBubblesMode(String mode) {
        String clean = ("bubbles".equals(mode) || "stock".equals(mode)) ? mode : "chat_heads";
        putString(KEY_BUBBLES_MODE, clean);
    }

    /** 0 = system default, -1 = max supported Hz, or 60 / 90 / 120. */
    public static int getRefreshRateHz() {
        int hz = getInt(KEY_REFRESH_RATE_HZ, patchDefaultInt(KEY_REFRESH_RATE_HZ, -1));
        if (hz == -1 || hz == 0 || hz == 60 || hz == 90 || hz == 120 || hz == 144) return hz;
        return -1;
    }

    public static void setRefreshRateHz(int hz) {
        int clean = (hz == -1 || hz == 0 || hz == 60 || hz == 90 || hz == 120 || hz == 144) ? hz : -1;
        putInt(KEY_REFRESH_RATE_HZ, clean);
    }

    /** Story ring stroke percentage: 40..100 (default 55). */
    public static int getStoryRingPct() {
        int pct = getInt(KEY_STORY_RING_PCT, patchDefaultInt(KEY_STORY_RING_PCT, 55));
        return Math.max(30, Math.min(100, pct));
    }

    public static void setStoryRingPct(int pct) {
        putInt(KEY_STORY_RING_PCT, Math.max(30, Math.min(100, pct)));
    }

    public static String getHomeHeaderText() {
        return getString(KEY_HOME_HEADER_TEXT, "");
    }

    public static void setHomeHeaderText(String text) {
        String clean = text == null ? "" : text.trim();
        if (clean.length() > 40) clean = clean.substring(0, 40);
        putString(KEY_HOME_HEADER_TEXT, clean);
    }

    public static boolean isHomeHeaderCentered() {
        return getBooleanRaw(KEY_HOME_HEADER_CENTER, false);
    }

    public static void setHomeHeaderCentered(boolean centered) {
        putBoolean(KEY_HOME_HEADER_CENTER, centered);
    }

    public static String getHiddenWordsCsv() {
        return getString(KEY_HIDDEN_WORDS, "");
    }

    public static void setHiddenWordsCsv(String csv) {
        String clean = csv == null ? "" : csv.trim();
        if (clean.length() > 1000) clean = clean.substring(0, 1000);
        putString(KEY_HIDDEN_WORDS, clean);
    }

    public static String getAutoReplyKeywordsCsv() {
        return getString(KEY_AUTO_REPLY_KEYWORDS, "");
    }

    public static void setAutoReplyKeywordsCsv(String csv) {
        String clean = csv == null ? "" : csv.trim();
        if (clean.length() > 500) clean = clean.substring(0, 500);
        putString(KEY_AUTO_REPLY_KEYWORDS, clean);
    }

    public static String getAutoReplyText() {
        return getString(KEY_AUTO_REPLY_TEXT, "");
    }

    public static void setAutoReplyText(String text) {
        String clean = text == null ? "" : text.trim();
        if (clean.length() > 500) clean = clean.substring(0, 500);
        putString(KEY_AUTO_REPLY_TEXT, clean);
    }

    public static int getAutoReplyCooldownSec() {
        int sec = getInt(KEY_AUTO_REPLY_COOLDOWN_SEC, 300);
        return Math.max(5, Math.min(86400, sec));
    }

    public static void setAutoReplyCooldownSec(int sec) {
        putInt(KEY_AUTO_REPLY_COOLDOWN_SEC, Math.max(5, Math.min(86400, sec)));
    }

    public static long getQuietModeUntilMs() { return getLong(KEY_QUIET_MODE_UNTIL, 0L); }
    public static void setQuietModeUntilMs(long ms) { putLong(KEY_QUIET_MODE_UNTIL, Math.max(0L, ms)); }
    public static boolean isQuietModeDaily() { return getBooleanRaw(KEY_QUIET_MODE_DAILY, false); }
    public static void setQuietModeDaily(boolean v) { putBoolean(KEY_QUIET_MODE_DAILY, v); }
    public static int getQuietModeFromMin() { return Math.max(0, Math.min(1439, getInt(KEY_QUIET_MODE_FROM_MIN, 23 * 60))); }
    public static void setQuietModeFromMin(int m) { putInt(KEY_QUIET_MODE_FROM_MIN, Math.max(0, Math.min(1439, m))); }
    public static int getQuietModeToMin() { return Math.max(0, Math.min(1439, getInt(KEY_QUIET_MODE_TO_MIN, 7 * 60))); }
    public static void setQuietModeToMin(int m) { putInt(KEY_QUIET_MODE_TO_MIN, Math.max(0, Math.min(1439, m))); }

    public static boolean isMaterialYouPureBlack() { return getBooleanRaw(KEY_MATERIAL_YOU_BLACK, false); }
    public static void setMaterialYouPureBlack(boolean v) { putBoolean(KEY_MATERIAL_YOU_BLACK, v); }
    public static String getMaterialYouStyle() {
        String s = getString(KEY_MATERIAL_YOU_STYLE, "tonal");
        return ("vibrant".equals(s) || "expressive".equals(s) || "neutral".equals(s) || "tonal".equals(s)) ? s : "tonal";
    }
    public static void setMaterialYouStyle(String s) {
        String clean = ("vibrant".equals(s) || "expressive".equals(s) || "neutral".equals(s)) ? s : "tonal";
        putString(KEY_MATERIAL_YOU_STYLE, clean);
    }

    /** Floating see-through tab bar opacity percentage: 30 (clear) .. 85 (frosted), default 70. */
    public static int getTabBarOpacityPct() {
        return Math.max(20, Math.min(100, getInt(KEY_TAB_BAR_OPACITY_PCT, 70)));
    }
    public static void setTabBarOpacityPct(int pct) {
        putInt(KEY_TAB_BAR_OPACITY_PCT, Math.max(20, Math.min(100, pct)));
    }

    /** iOS 27.3 RC Liquid Glass preset ID: ios27_rc (default), clear, balanced, frosted, or soft_blur. */
    public static String getLiquidGlassStyle() {
        return app.zaxor.extension.messenger.liquidglass.MessengerGlassStyle.normalizeStyle(
                getString(KEY_LIQUID_GLASS_STYLE,
                        patchDefaultString(KEY_LIQUID_GLASS_STYLE,
                                app.zaxor.extension.messenger.liquidglass.MessengerGlassStyle.STYLE_IOS27_RC)));
    }

    public static void setLiquidGlassStyle(String styleId) {
        String clean = app.zaxor.extension.messenger.liquidglass.MessengerGlassStyle.normalizeStyle(styleId);
        putString(KEY_LIQUID_GLASS_STYLE, clean);
        try { MessengerGlassTabBar.refreshAll(); } catch (Throwable ignored) { }
    }

    public static boolean isGlassSearchBarEnabled() {
        return getBooleanRaw(KEY_LIQUID_GLASS_SEARCH_BAR, patchDefaultBoolean(KEY_LIQUID_GLASS_SEARCH_BAR, true));
    }

    public static void setGlassSearchBarEnabled(boolean enabled) {
        putBoolean(KEY_LIQUID_GLASS_SEARCH_BAR, enabled);
        try { MessengerGlassTabBar.refreshAll(); } catch (Throwable ignored) { }
    }

    public static boolean isGlassDockStretchEnabled() {
        return getBooleanRaw(KEY_LIQUID_GLASS_DOCK_STRETCH, patchDefaultBoolean(KEY_LIQUID_GLASS_DOCK_STRETCH, true));
    }

    public static void setGlassDockStretchEnabled(boolean enabled) {
        putBoolean(KEY_LIQUID_GLASS_DOCK_STRETCH, enabled);
    }

    /** Stories row scale percentage: 75..100, default 85. */
    public static int getStoryRowScalePct() {
        return Math.max(70, Math.min(100, getInt(KEY_STORY_ROW_SCALE_PCT, 85)));
    }
    public static void setStoryRowScalePct(int pct) {
        putInt(KEY_STORY_ROW_SCALE_PCT, Math.max(70, Math.min(100, pct)));
    }

    public static boolean isAvatarRoundedSquare() { return getBooleanRaw(KEY_AVATAR_ROUNDED, true); }
    public static void setAvatarRoundedSquare(boolean v) { putBoolean(KEY_AVATAR_ROUNDED, v); }

    public static int getInvisibleButtonsAlphaPct() {
        return Math.max(0, Math.min(100, getInt(KEY_INVISIBLE_ALPHA_PCT, 0)));
    }
    public static void setInvisibleButtonsAlphaPct(int pct) {
        putInt(KEY_INVISIBLE_ALPHA_PCT, Math.max(0, Math.min(100, pct)));
    }

    public static boolean isCallRecordingStereo() { return getBooleanRaw(KEY_CALL_REC_STEREO, true); }
    public static void setCallRecordingStereo(boolean v) { putBoolean(KEY_CALL_REC_STEREO, v); }
    public static boolean isCallRecordingVideo() { return getBooleanRaw(KEY_CALL_REC_VIDEO, true); }
    public static void setCallRecordingVideo(boolean v) { putBoolean(KEY_CALL_REC_VIDEO, v); }

    public static int getActiveFeatureCount() {
        int count = 0;
        for (MessengerPatchFeature f : MessengerPatchFeature.values()) {
            if (isActive(f)) count++;
        }
        return count;
    }

    public static boolean hasProfileUndoSnapshot() {
        String snap = getString(KEY_PROFILE_PRE_SNAPSHOT, "");
        return snap != null && !snap.isEmpty();
    }

    public static boolean undoQuickPreset() {
        String snap = getString(KEY_PROFILE_PRE_SNAPSHOT, "");
        if (snap == null || snap.isEmpty()) return false;
        int restored = importJson(snap);
        putString(KEY_PROFILE_PRE_SNAPSHOT, "");
        return restored >= 0;
    }

    public static void applyQuickPreset(String preset) {
        if (!hasProfileUndoSnapshot()) {
            putString(KEY_PROFILE_PRE_SNAPSHOT, exportJson());
        }
        if ("ghost".equals(preset)) {
            setPaused(false);
            MessengerPatchFeature[] on = {
                    MessengerPatchFeature.HIDE_READ_RECEIPTS,
                    MessengerPatchFeature.HIDE_TYPING_INDICATOR,
                    MessengerPatchFeature.APPEAR_OFFLINE,
                    MessengerPatchFeature.ANONYMOUS_STORIES,
                    MessengerPatchFeature.LOCAL_READ_STATE,
                    MessengerPatchFeature.MARK_CHATS_READ_LOCALLY,
                    MessengerPatchFeature.MARK_READ_BUTTON,
                    MessengerPatchFeature.PRE_SEND_EXIF_SCRUBBER
            };
            for (MessengerPatchFeature f : on) {
                if (isApplied(f)) setFeatureEnabled(f, true);
            }
        } else if ("smooth".equals(preset)) {
            setPaused(false);
            setRefreshRateHz(120);
            MessengerPatchFeature[] on = {
                    MessengerPatchFeature.SCREEN_REFRESH_RATE,
                    MessengerPatchFeature.SLIDE_CHAT_TRANSITIONS,
                    MessengerPatchFeature.BLUR_BEHIND_MENUS,
                    MessengerPatchFeature.LIQUID_GLASS_TAB_BAR,
                    MessengerPatchFeature.TRANSLUCENT_CHAT_BARS,
                    MessengerPatchFeature.AMOLED_DARK_THEME,
                    MessengerPatchFeature.FLOATING_TAB_BAR,
                    MessengerPatchFeature.SEE_THROUGH_TAB_BAR,
                    MessengerPatchFeature.SWIPE_BETWEEN_TABS
            };
            for (MessengerPatchFeature f : on) {
                if (isApplied(f)) setFeatureEnabled(f, true);
            }
        } else if ("clean".equals(preset)) {
            setPaused(false);
            MessengerPatchFeature[] on = {
                    MessengerPatchFeature.HIDE_INBOX_ADS,
                    MessengerPatchFeature.REMOVE_META_AI,
                    MessengerPatchFeature.HIDE_AI_SUMMARIES,
                    MessengerPatchFeature.HIDE_AI_STICKERS,
                    MessengerPatchFeature.HIDE_INBOX_PROMOTIONS,
                    MessengerPatchFeature.HIDE_CHAT_PROMOTIONS,
                    MessengerPatchFeature.HIDE_GROWTH_PROMPTS,
                    MessengerPatchFeature.HIDE_PYMK,
                    MessengerPatchFeature.HIDE_FRIEND_REQUESTS,
                    MessengerPatchFeature.HIDE_FACEBOOK_BUTTONS,
                    MessengerPatchFeature.HIDE_SEARCH_SUGGESTED,
                    MessengerPatchFeature.HIDE_SEARCH_STRANGERS,
                    MessengerPatchFeature.BLOCK_ANALYTICS,
                    MessengerPatchFeature.STOP_MQTT_TELEMETRY,
                    MessengerPatchFeature.STOP_PHONEID_SYNC
            };
            for (MessengerPatchFeature f : on) {
                if (isApplied(f)) setFeatureEnabled(f, true);
            }
        }
    }

    /**
     * Hot-path feature check: O(1) lock-free lookup respecting Master Pause, CrashGuard safe mode,
     * applied patch set, and mutual-exclusion conflict guards.
     */
    public static boolean isActive(MessengerPatchFeature feature) {
        if (feature == null) return false;
        if (isPaused()) return false;
        if (!APPLIED_FEATURES.contains(feature.id)) return false;
        if (!feature.isToggleable()) return true;
        return getFeatureEnabled(feature);
    }

    public static boolean isActiveById(String featureId) {
        MessengerPatchFeature feature = MessengerPatchFeature.byId(featureId);
        return isActive(feature);
    }

    public static boolean getFeatureEnabled(MessengerPatchFeature feature) {
        if (feature == null) return false;
        if (!feature.isToggleable()) return true;
        boolean def = patchDefaultBoolean(feature.prefKey, feature.defaultEnabled);
        return getBooleanRaw(feature.prefKey, def);
    }

    public static void setFeatureEnabled(MessengerPatchFeature feature, boolean enabled) {
        if (feature == null || !feature.isToggleable()) return;
        putBoolean(feature.prefKey, enabled);
        if (feature == MessengerPatchFeature.LOCAL_READ_STATE
                || feature == MessengerPatchFeature.MARK_CHATS_READ_LOCALLY
                || feature == MessengerPatchFeature.MARK_READ_BUTTON
                || feature == MessengerPatchFeature.HIDE_READ_RECEIPTS) {
            notifyLocalReadSettingsChanged();
        }
        if (feature == MessengerPatchFeature.LIQUID_GLASS_TAB_BAR
                || feature == MessengerPatchFeature.TRANSLUCENT_CHAT_BARS) {
            try { MessengerGlassTabBar.refreshAll(); } catch (Throwable ignored) { }
        }
    }

    public static boolean getBooleanRaw(String key, boolean defaultValue) {
        Object cached = CACHE.get(key);
        if (cached instanceof Boolean) {
            return (Boolean) cached;
        }
        if (cacheHydrated) {
            return defaultValue;
        }
        SharedPreferences sp = ensurePrefs();
        if (sp != null) {
            if (cacheHydrated) {
                Object retry = CACHE.get(key);
                return retry instanceof Boolean ? (Boolean) retry : defaultValue;
            }
            if (sp.contains(key)) {
                try {
                    boolean v = sp.getBoolean(key, defaultValue);
                    CACHE.put(key, v);
                    return v;
                } catch (ClassCastException ignored) {}
            }
        }
        return defaultValue;
    }

    public static void putBoolean(String key, boolean value) {
        SharedPreferences sp = ensurePrefs();
        CACHE.put(key, value);
        if (KEY_PAUSED.equals(key)) cachedPaused = value;
        if (sp != null) {
            sp.edit().putBoolean(key, value).apply();
        }
    }

    public static int getInt(String key, int defaultValue) {
        Object cached = CACHE.get(key);
        if (cached instanceof Number) {
            return ((Number) cached).intValue();
        }
        if (cacheHydrated) {
            return defaultValue;
        }
        SharedPreferences sp = ensurePrefs();
        if (sp != null) {
            if (cacheHydrated) {
                Object retry = CACHE.get(key);
                return retry instanceof Number ? ((Number) retry).intValue() : defaultValue;
            }
            if (sp.contains(key)) {
                try {
                    int v = sp.getInt(key, defaultValue);
                    CACHE.put(key, v);
                    return v;
                } catch (ClassCastException ignored) {}
            }
        }
        return defaultValue;
    }

    public static int getFocusLimitMin() {
        int v = getInt(KEY_FOCUS_LIMIT_MIN, patchDefaultInt(KEY_FOCUS_LIMIT_MIN, 25));
        return Math.max(5, Math.min(180, v));
    }

    public static void setFocusLimitMin(int minutes) {
        putInt(KEY_FOCUS_LIMIT_MIN, Math.max(5, Math.min(180, minutes)));
    }

    public static void putInt(String key, int value) {
        SharedPreferences sp = ensurePrefs();
        CACHE.put(key, value);
        if (sp != null) {
            sp.edit().putInt(key, value).apply();
        }
    }

    public static long getLong(String key, long defaultValue) {
        Object cached = CACHE.get(key);
        if (cached instanceof Number) {
            return ((Number) cached).longValue();
        }
        if (cacheHydrated) {
            return defaultValue;
        }
        SharedPreferences sp = ensurePrefs();
        if (sp != null) {
            if (cacheHydrated) {
                Object retry = CACHE.get(key);
                return retry instanceof Number ? ((Number) retry).longValue() : defaultValue;
            }
            if (sp.contains(key)) {
                try {
                    long v = sp.getLong(key, defaultValue);
                    CACHE.put(key, v);
                    return v;
                } catch (ClassCastException ignored) {}
            }
        }
        return defaultValue;
    }

    public static void putLong(String key, long value) {
        SharedPreferences sp = ensurePrefs();
        CACHE.put(key, value);
        if (sp != null) {
            sp.edit().putLong(key, value).apply();
        }
    }

    public static String getString(String key, String defaultValue) {
        Object cached = CACHE.get(key);
        if (cached instanceof String) {
            return (String) cached;
        }
        if (cacheHydrated) {
            return defaultValue;
        }
        SharedPreferences sp = ensurePrefs();
        if (sp != null) {
            if (cacheHydrated) {
                Object retry = CACHE.get(key);
                return retry instanceof String ? (String) retry : defaultValue;
            }
            if (sp.contains(key)) {
                try {
                    String v = MessengerPrivateValues.decode(key, sp.getString(key, defaultValue));
                    if (v != null) {
                        CACHE.put(key, v);
                        return v;
                    }
                } catch (java.security.GeneralSecurityException | RuntimeException ignored) {}
            }
        }
        return defaultValue;
    }

    public static void putString(String key, String value) {
        if (!storeString(key, value, false)) MessengerLogger.w("Private setting was not saved");
    }

    public static boolean putStringCommit(String key, String value) {
        return storeString(key, value, true);
    }

    private static boolean storeString(String key, String value, boolean synchronous) {
        SharedPreferences sp = ensurePrefs();
        if (sp != null) {
            try {
                String stored = MessengerPrivateValues.encode(key, value);
                SharedPreferences.Editor editor = sp.edit().putString(key, stored);
                if (synchronous) {
                    if (!editor.commit()) return false;
                } else editor.apply();
            } catch (java.security.GeneralSecurityException | RuntimeException unavailable) {
                return false;
            }
        }
        if (value == null) CACHE.remove(key);
        else CACHE.put(key, value);
        return true;
    }

    private static SharedPreferences ensurePrefs() {
        if (prefs == null) {
            init(null);
        }
        return prefs;
    }

    private static boolean patchDefaultBoolean(String key, boolean fallback) {
        String raw = PATCH_DEFAULTS.get(key);
        if ("true".equalsIgnoreCase(raw)) return true;
        if ("false".equalsIgnoreCase(raw)) return false;
        return fallback;
    }

    private static int patchDefaultInt(String key, int fallback) {
        String raw = PATCH_DEFAULTS.get(key);
        if (raw == null) return fallback;
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static String patchDefaultString(String key, String fallback) {
        String raw = PATCH_DEFAULTS.get(key);
        return (raw == null || raw.isEmpty()) ? fallback : raw;
    }

    private static boolean isAllowedBackupKey(String key) {
        if (key == null || !key.startsWith("msg_")) return false;
        if (KEY_PAUSED.equals(key)
                || KEY_HIDDEN_CHAT_KEYS.equals(key)
                || KEY_LOCAL_PIN_KEYS.equals(key)
                || KEY_LOCAL_READ_MAP.equals(key)
                || KEY_LOCAL_READ_HELD.equals(key)
                || KEY_SPECIAL_CONTACT_IDS.equals(key)
                || KEY_RECALLED_VAULT_LOCK.equals(key)
                || MessengerPatchFeature.MESSENGER_APP_LOCK.prefKey.equals(key)
                || MessengerPatchFeature.X0R_PER_CHAT_LOCK.prefKey.equals(key)
                || MessengerPatchFeature.X0R_DECOY_PIN_PANIC_MODE.prefKey.equals(key)) {
            return false;
        }
        if (KEY_LANGUAGE.equals(key)
                || KEY_QUICK_PILL.equals(key) || KEY_HIDE_IN_APP_SETTINGS.equals(key) || KEY_NOTE_LIMIT.equals(key)
                || KEY_QUICKSNAP_AUTOSAVE.equals(key)
                || KEY_BUBBLES_MODE.equals(key) || KEY_REFRESH_RATE_HZ.equals(key)
                || KEY_STORY_RING_PCT.equals(key) || KEY_HOME_HEADER_TEXT.equals(key)
                || KEY_HOME_HEADER_CENTER.equals(key) || KEY_HIDDEN_WORDS.equals(key)
                || KEY_AUTO_REPLY_KEYWORDS.equals(key) || KEY_AUTO_REPLY_TEXT.equals(key)
                || KEY_AUTO_REPLY_COOLDOWN_SEC.equals(key)
                || KEY_QUIET_MODE_DAILY.equals(key) || KEY_QUIET_MODE_FROM_MIN.equals(key)
                || KEY_QUIET_MODE_TO_MIN.equals(key) || KEY_MATERIAL_YOU_BLACK.equals(key)
                || KEY_MATERIAL_YOU_STYLE.equals(key) || KEY_TAB_BAR_OPACITY_PCT.equals(key)
                || KEY_STORY_ROW_SCALE_PCT.equals(key) || KEY_AVATAR_ROUNDED.equals(key)
                || KEY_INVISIBLE_ALPHA_PCT.equals(key)
                || KEY_CALL_REC_STEREO.equals(key)
                || KEY_CALL_REC_VIDEO.equals(key)
                || KEY_CHAT_MENU_HIDDEN.equals(key) || KEY_PROFILE_MENU_HIDDEN.equals(key)
                || KEY_MSG_ACTIONS_HIDDEN.equals(key)
                || KEY_UI_LIGHT_THEME.equals(key) || KEY_UI_FOLLOW_PHONE_THEME.equals(key)
                || KEY_FOCUS_LIMIT_MIN.equals(key) || KEY_VOICE_SPEED_X100.equals(key)
                || KEY_LIQUID_GLASS_STYLE.equals(key) || KEY_LIQUID_GLASS_SEARCH_BAR.equals(key)
                || KEY_LIQUID_GLASS_DOCK_STRETCH.equals(key)
                || KEY_RECALLED_BADGE.equals(key) || KEY_RECALLED_VAULT_LOG.equals(key)
                || KEY_RECALLED_MEDIA_ARCHIVE.equals(key) || KEY_RECALLED_KEEP_OWN.equals(key)
                || KEY_RECALLED_INBOX_SNIPPET.equals(key)
                || KEY_RECALLED_EDIT_HISTORY.equals(key) || KEY_RECALLED_INSTANT_ALERT.equals(key)
                || KEY_RECALLED_BADGE_HEX.equals(key) || KEY_RECALLED_BODY_HEX.equals(key)
                || KEY_RECALLED_TEXT_EFFECT.equals(key) || KEY_RECALLED_CUSTOM_LABEL.equals(key)
                || KEY_RECALLED_FONT_STYLE.equals(key) || KEY_RECALLED_BADGE_SCALE.equals(key)
                || KEY_RECALLED_STRIKE_BODY.equals(key) || KEY_RECALLED_UNDERLINE_BADGE.equals(key)
                || KEY_TRANSLATE_TARGET_LANG.equals(key) || KEY_TRANSLATE_PIN_BADGE.equals(key)
                || KEY_TIMESTAMP_TIMEZONE_ID.equals(key)
                || "msg_x0r_hide_incoming_typing".equals(key)
                || "msg_x0r_custom_picker_pkg".equals(key)) {
            return true;
        }
        for (MessengerPatchFeature f : MessengerPatchFeature.values()) {
            if (key.equals(f.prefKey)) return true;
        }
        return false;
    }

    /**
     * Exports strictly allowlisted non-sensitive settings to a portable JSON v1 snapshot.
     */
    public static String exportJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-messenger-settings");
            root.put("version", BACKUP_SCHEMA_VERSION);
            JSONObject settings = new JSONObject();
            settings.put(KEY_LANGUAGE, getLanguage());
            settings.put(KEY_QUICK_PILL, isQuickPillEnabled());
            settings.put(KEY_HIDE_IN_APP_SETTINGS, isHideInAppSettingsEntry());
            settings.put(KEY_NOTE_LIMIT, getNoteCharLimit());
            settings.put(KEY_QUICKSNAP_AUTOSAVE, isQuicksnapAutoSaveEnabled());
            settings.put(KEY_BUBBLES_MODE, getBubblesMode());
            settings.put(KEY_REFRESH_RATE_HZ, getRefreshRateHz());
            settings.put(KEY_STORY_RING_PCT, getStoryRingPct());
            settings.put(KEY_HOME_HEADER_TEXT, getHomeHeaderText());
            settings.put(KEY_HOME_HEADER_CENTER, isHomeHeaderCentered());
            settings.put(KEY_HIDDEN_WORDS, getHiddenWordsCsv());
            settings.put(KEY_AUTO_REPLY_KEYWORDS, getAutoReplyKeywordsCsv());
            settings.put(KEY_AUTO_REPLY_TEXT, getAutoReplyText());
            settings.put(KEY_AUTO_REPLY_COOLDOWN_SEC, getAutoReplyCooldownSec());
            settings.put(KEY_QUIET_MODE_DAILY, isQuietModeDaily());
            settings.put(KEY_QUIET_MODE_FROM_MIN, getQuietModeFromMin());
            settings.put(KEY_QUIET_MODE_TO_MIN, getQuietModeToMin());
            settings.put(KEY_MATERIAL_YOU_BLACK, isMaterialYouPureBlack());
            settings.put(KEY_MATERIAL_YOU_STYLE, getMaterialYouStyle());
            settings.put(KEY_TAB_BAR_OPACITY_PCT, getTabBarOpacityPct());
            settings.put(KEY_STORY_ROW_SCALE_PCT, getStoryRowScalePct());
            settings.put(KEY_AVATAR_ROUNDED, isAvatarRoundedSquare());
            settings.put(KEY_INVISIBLE_ALPHA_PCT, getInvisibleButtonsAlphaPct());
            settings.put(KEY_CALL_REC_STEREO, isCallRecordingStereo());
            settings.put(KEY_CALL_REC_VIDEO, isCallRecordingVideo());
            settings.put(KEY_CHAT_MENU_HIDDEN, getString(KEY_CHAT_MENU_HIDDEN, ""));
            settings.put(KEY_PROFILE_MENU_HIDDEN, getString(KEY_PROFILE_MENU_HIDDEN, ""));
            settings.put(KEY_MSG_ACTIONS_HIDDEN, getString(KEY_MSG_ACTIONS_HIDDEN, ""));
            settings.put(KEY_UI_LIGHT_THEME, isUiLightTheme());
            settings.put(KEY_UI_FOLLOW_PHONE_THEME, isUiFollowPhoneTheme());
            settings.put(KEY_FOCUS_LIMIT_MIN, getFocusLimitMin());
            settings.put(KEY_VOICE_SPEED_X100, getVoiceSpeedX100());
            settings.put(KEY_LIQUID_GLASS_STYLE, getLiquidGlassStyle());
            settings.put(KEY_LIQUID_GLASS_SEARCH_BAR, isGlassSearchBarEnabled());
            settings.put(KEY_LIQUID_GLASS_DOCK_STRETCH, isGlassDockStretchEnabled());
            settings.put(KEY_RECALLED_BADGE, isRecalledBadgeEnabled());
            settings.put(KEY_RECALLED_VAULT_LOG, isRecalledVaultLogEnabled());
            settings.put(KEY_RECALLED_MEDIA_ARCHIVE, isRecalledMediaArchiveEnabled());
            settings.put(KEY_RECALLED_KEEP_OWN, isRecalledKeepOwnEnabled());
            settings.put(KEY_RECALLED_INBOX_SNIPPET, isRecalledInboxSnippetEnabled());
            settings.put(KEY_RECALLED_EDIT_HISTORY, isRecalledEditHistoryEnabled());
            settings.put(KEY_RECALLED_INSTANT_ALERT, isRecalledInstantAlertEnabled());
            settings.put(KEY_RECALLED_BADGE_HEX, getRecalledBadgeHex());
            settings.put(KEY_RECALLED_BODY_HEX, getRecalledBodyHex());
            settings.put(KEY_RECALLED_TEXT_EFFECT, getRecalledTextEffect());
            settings.put(KEY_RECALLED_CUSTOM_LABEL, getRecalledCustomLabel());
            settings.put(KEY_RECALLED_FONT_STYLE, getRecalledFontStyle());
            settings.put(KEY_RECALLED_BADGE_SCALE, getRecalledBadgeScalePercent());
            settings.put(KEY_RECALLED_STRIKE_BODY, isRecalledStrikeBodyEnabled());
            settings.put(KEY_RECALLED_UNDERLINE_BADGE, isRecalledUnderlineBadgeEnabled());
            settings.put(KEY_TRANSLATE_TARGET_LANG, getTranslateTargetLang());
            settings.put(KEY_TRANSLATE_PIN_BADGE, isTranslatePinBadgeEnabled());
            settings.put("msg_x0r_hide_incoming_typing", isHideIncomingTypingEnabled() ? 1 : 0);
            settings.put("msg_x0r_custom_picker_pkg", getWave14CustomPickerPkg());
            settings.put(KEY_TIMESTAMP_TIMEZONE_ID, getTimestampDefaultTimezone());
            for (MessengerPatchFeature f : MessengerPatchFeature.values()) {
                if (f.isToggleable() && isAllowedBackupKey(f.prefKey)) {
                    settings.put(f.prefKey, getFeatureEnabled(f));
                }
            }
            root.put("settings", settings);
            return root.toString(2);
        } catch (Throwable t) {
            MessengerLogger.e("exportJson failed", t);
            return "{}";
        }
    }

    /**
     * Imports allowlisted settings from JSON; rejects malformed schemas safely.
     *
     * @return number of settings applied, or -1 if invalid JSON/schema.
     */
    public static int importJson(String json) {
        if (json == null || json.length() > MAX_BACKUP_JSON_CHARS || json.trim().isEmpty()) return -1;
        try {
            JSONObject root = new JSONObject(json);
            if (!"zaxor-messenger-settings".equals(root.optString("schema"))) {
                return -1;
            }
            int version = root.optInt("version", -1);
            if (version != BACKUP_SCHEMA_VERSION) {
                return -1;
            }
            JSONObject settings = root.optJSONObject("settings");
            if (settings == null) return -1;

            int applied = 0;
            Map<String, Object> staged = new HashMap<>();
            Iterator<String> keys = settings.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if (!isAllowedBackupKey(k)) continue;
                Object v = settings.opt(k);
                if (KEY_LANGUAGE.equals(k) || KEY_BUBBLES_MODE.equals(k)
                        || KEY_HOME_HEADER_TEXT.equals(k) || KEY_HIDDEN_WORDS.equals(k)
                        || KEY_AUTO_REPLY_KEYWORDS.equals(k) || KEY_AUTO_REPLY_TEXT.equals(k)
                        || KEY_MATERIAL_YOU_STYLE.equals(k)
                        || KEY_LIQUID_GLASS_STYLE.equals(k)
                        || KEY_CHAT_MENU_HIDDEN.equals(k) || KEY_PROFILE_MENU_HIDDEN.equals(k)
                        || KEY_MSG_ACTIONS_HIDDEN.equals(k) || KEY_TRANSLATE_TARGET_LANG.equals(k)
                        || KEY_TIMESTAMP_TIMEZONE_ID.equals(k)) {
                    if (v instanceof String && ((String) v).length() <= 16_384) {
                        staged.put(k, v);
                        applied++;
                    }
                } else if (KEY_NOTE_LIMIT.equals(k) || KEY_REFRESH_RATE_HZ.equals(k)
                        || KEY_STORY_RING_PCT.equals(k) || KEY_AUTO_REPLY_COOLDOWN_SEC.equals(k)
                        || KEY_QUIET_MODE_FROM_MIN.equals(k) || KEY_QUIET_MODE_TO_MIN.equals(k)
                        || KEY_TAB_BAR_OPACITY_PCT.equals(k) || KEY_STORY_ROW_SCALE_PCT.equals(k)
                        || KEY_INVISIBLE_ALPHA_PCT.equals(k) || KEY_FOCUS_LIMIT_MIN.equals(k)
                        || KEY_VOICE_SPEED_X100.equals(k)) {
                    if (v instanceof Number) {
                        staged.put(k, ((Number) v).intValue());
                        applied++;
                    }
                } else if (v instanceof Boolean) {
                    staged.put(k, v);
                    applied++;
                }
            }

            for (Map.Entry<String, Object> e : staged.entrySet()) {
                String k = e.getKey();
                Object v = e.getValue();
                if (KEY_LANGUAGE.equals(k)) {
                    setLanguage((String) v);
                } else if (KEY_BUBBLES_MODE.equals(k)) {
                    setBubblesMode((String) v);
                } else if (KEY_HOME_HEADER_TEXT.equals(k)) {
                    setHomeHeaderText((String) v);
                } else if (KEY_HIDDEN_WORDS.equals(k)) {
                    setHiddenWordsCsv((String) v);
                } else if (KEY_AUTO_REPLY_KEYWORDS.equals(k)) {
                    setAutoReplyKeywordsCsv((String) v);
                } else if (KEY_AUTO_REPLY_TEXT.equals(k)) {
                    setAutoReplyText((String) v);
                } else if (KEY_MATERIAL_YOU_STYLE.equals(k)) {
                    setMaterialYouStyle((String) v);
                } else if (KEY_LIQUID_GLASS_STYLE.equals(k)) {
                    setLiquidGlassStyle((String) v);
                } else if (KEY_NOTE_LIMIT.equals(k)) {
                    setNoteCharLimit((Integer) v);
                } else if (KEY_REFRESH_RATE_HZ.equals(k)) {
                    setRefreshRateHz((Integer) v);
                } else if (KEY_STORY_RING_PCT.equals(k)) {
                    setStoryRingPct((Integer) v);
                } else if (KEY_AUTO_REPLY_COOLDOWN_SEC.equals(k)) {
                    setAutoReplyCooldownSec((Integer) v);
                } else if (KEY_QUIET_MODE_FROM_MIN.equals(k)) {
                    setQuietModeFromMin((Integer) v);
                } else if (KEY_QUIET_MODE_TO_MIN.equals(k)) {
                    setQuietModeToMin((Integer) v);
                } else if (KEY_TAB_BAR_OPACITY_PCT.equals(k)) {
                    setTabBarOpacityPct((Integer) v);
                } else if (KEY_STORY_ROW_SCALE_PCT.equals(k)) {
                    setStoryRowScalePct((Integer) v);
                } else if (KEY_INVISIBLE_ALPHA_PCT.equals(k)) {
                    setInvisibleButtonsAlphaPct((Integer) v);
                } else if (KEY_FOCUS_LIMIT_MIN.equals(k)) {
                    setFocusLimitMin((Integer) v);
                } else if (KEY_VOICE_SPEED_X100.equals(k)) {
                    setVoiceSpeedX100((Integer) v);
                } else if (KEY_TRANSLATE_TARGET_LANG.equals(k)) {
                    setTranslateTargetLang((String) v);
                } else if (KEY_TIMESTAMP_TIMEZONE_ID.equals(k)) {
                    setTimestampDefaultTimezone((String) v);
                } else if (KEY_CHAT_MENU_HIDDEN.equals(k) || KEY_PROFILE_MENU_HIDDEN.equals(k)
                        || KEY_MSG_ACTIONS_HIDDEN.equals(k)) {
                    putString(k, (String) v);
                } else if (v instanceof Boolean) {
                    putBoolean(k, (Boolean) v);
                }
            }
            resetHelperCaches();
            MessengerLogger.i("Imported " + applied + " Messenger X0R settings from JSON.");
            return applied;
        } catch (Throwable t) {
            MessengerLogger.w("importJson rejected invalid payload: " + t.getMessage());
            return -1;
        }
    }

    public static void resetAllToDefaults() {
        SharedPreferences sp = ensurePrefs();
        String lockKey = MessengerPatchFeature.MESSENGER_APP_LOCK.prefKey;
        boolean hadLock = CACHE.containsKey(lockKey) || (sp != null && sp.contains(lockKey));
        boolean keepLock = getFeatureEnabled(MessengerPatchFeature.MESSENGER_APP_LOCK);
        boolean hadVaultLock = CACHE.containsKey(KEY_RECALLED_VAULT_LOCK)
                || (sp != null && sp.contains(KEY_RECALLED_VAULT_LOCK));
        boolean keepVaultLock = isRecalledVaultLockEnabled();
        CACHE.clear();
        if (hadLock) {
            CACHE.put(lockKey, keepLock);
        }
        if (hadVaultLock) {
            CACHE.put(KEY_RECALLED_VAULT_LOCK, keepVaultLock);
        }
        cachedPaused = false;
        if (sp != null) {
            SharedPreferences.Editor ed = sp.edit().clear();
            if (hadLock) {
                ed.putBoolean(lockKey, keepLock);
            }
            if (hadVaultLock) {
                ed.putBoolean(KEY_RECALLED_VAULT_LOCK, keepVaultLock);
            }
            ed.commit();
        }
        resetHelperCaches();
        MessengerLogger.i("Reset all Messenger X0R settings to defaults (App Lock & Vault Lock preserved).");
    }

    private static void resetHelperCaches() {
        try { MessengerPrivacySafetyHelpers.resetLocalReadCaches(); } catch (Throwable ignored) {}
        try { MessengerPrivacyAndContactsHelpers.resetCaches(); } catch (Throwable ignored) {}
        try { MessengerInboxAndChatHelpers.resetCaches(); } catch (Throwable ignored) {}
        try { MessengerMediaAndMenusHelpers.resetCaches(); } catch (Throwable ignored) {}
        try { MessengerAppearanceWave3Helpers.resetCaches(); } catch (Throwable ignored) {}
        try { MessengerWaveVHelpers.resetCaches(); } catch (Throwable ignored) {}
        try { MessengerTimestampHelper.resetCaches(); } catch (Throwable ignored) {}
        try { MessengerWave7Helpers.resetCaches(); } catch (Throwable ignored) {}
        try { MessengerWave8Helpers.resetCaches(); } catch (Throwable ignored) {}
        try { MessengerWave9Helpers.resetCaches(); } catch (Throwable ignored) {}
    }

    public static int getVoiceSpeedX100() {
        int val = getInt(KEY_VOICE_SPEED_X100, 100);
        return Math.max(50, Math.min(250, val));
    }

    public static void setVoiceSpeedX100(int speedX100) {
        putInt(KEY_VOICE_SPEED_X100, Math.max(50, Math.min(250, speedX100)));
    }

    public static boolean isRecalledBadgeEnabled() {
        return getBooleanRaw(KEY_RECALLED_BADGE, true);
    }

    public static void setRecalledBadgeEnabled(boolean enabled) {
        putBoolean(KEY_RECALLED_BADGE, enabled);
    }

    public static boolean isRecalledVaultLogEnabled() {
        return getBooleanRaw(KEY_RECALLED_VAULT_LOG, true);
    }

    public static void setRecalledVaultLogEnabled(boolean enabled) {
        putBoolean(KEY_RECALLED_VAULT_LOG, enabled);
    }

    public static boolean isRecalledMediaArchiveEnabled() {
        return getBooleanRaw(KEY_RECALLED_MEDIA_ARCHIVE, true);
    }

    public static void setRecalledMediaArchiveEnabled(boolean enabled) {
        putBoolean(KEY_RECALLED_MEDIA_ARCHIVE, enabled);
    }

    public static boolean isRecalledKeepOwnEnabled() {
        return getBooleanRaw(KEY_RECALLED_KEEP_OWN, true);
    }

    public static void setRecalledKeepOwnEnabled(boolean enabled) {
        putBoolean(KEY_RECALLED_KEEP_OWN, enabled);
    }

    public static boolean isRecalledInboxSnippetEnabled() {
        return getBooleanRaw(KEY_RECALLED_INBOX_SNIPPET, true);
    }

    public static void setRecalledInboxSnippetEnabled(boolean enabled) {
        putBoolean(KEY_RECALLED_INBOX_SNIPPET, enabled);
    }

    public static boolean isRecalledEditHistoryEnabled() {
        return getBooleanRaw(KEY_RECALLED_EDIT_HISTORY, true);
    }

    public static void setRecalledEditHistoryEnabled(boolean enabled) {
        putBoolean(KEY_RECALLED_EDIT_HISTORY, enabled);
    }

    public static boolean isRecalledInstantAlertEnabled() {
        return getBooleanRaw(KEY_RECALLED_INSTANT_ALERT, true);
    }

    public static void setRecalledInstantAlertEnabled(boolean enabled) {
        putBoolean(KEY_RECALLED_INSTANT_ALERT, enabled);
    }

    public static boolean isRecalledVaultLockEnabled() {
        return getBooleanRaw(KEY_RECALLED_VAULT_LOCK, false);
    }

    public static void setRecalledVaultLockEnabled(boolean enabled) {
        putBoolean(KEY_RECALLED_VAULT_LOCK, enabled);
    }

    public static String getTranslateTargetLang() {
        String raw = getString(KEY_TRANSLATE_TARGET_LANG, "vi");
        return normalizeTranslateLang(raw);
    }

    public static void setTranslateTargetLang(String lang) {
        putString(KEY_TRANSLATE_TARGET_LANG, normalizeTranslateLang(lang));
    }

    public static String normalizeTranslateLang(String raw) {
        if (raw == null) return "vi";
        String s = raw.trim();
        if ("en".equalsIgnoreCase(s)) return "en";
        if ("ja".equalsIgnoreCase(s)) return "ja";
        if ("ko".equalsIgnoreCase(s)) return "ko";
        if ("zh".equalsIgnoreCase(s) || "zh-cn".equalsIgnoreCase(s)) return "zh-CN";
        if ("fr".equalsIgnoreCase(s)) return "fr";
        if ("es".equalsIgnoreCase(s)) return "es";
        if ("de".equalsIgnoreCase(s)) return "de";
        if ("th".equalsIgnoreCase(s)) return "th";
        if ("id".equalsIgnoreCase(s)) return "id";
        return "vi";
    }

    public static boolean isTranslatePinBadgeEnabled() {
        return getBooleanRaw(KEY_TRANSLATE_PIN_BADGE, true);
    }

    public static void setTranslatePinBadgeEnabled(boolean enabled) {
        putBoolean(KEY_TRANSLATE_PIN_BADGE, enabled);
    }

    public static String getTimestampDefaultTimezone() {
        return getString(KEY_TIMESTAMP_TIMEZONE_ID, MessengerTimestampHelper.TZ_DEVICE);
    }

    public static void setTimestampDefaultTimezone(String tzId) {
        String clean = (tzId == null || tzId.trim().isEmpty()) ? MessengerTimestampHelper.TZ_DEVICE : tzId.trim();
        putString(KEY_TIMESTAMP_TIMEZONE_ID, clean);
    }

    public static String getThreadTimezonesJson() {
        return getString(KEY_THREAD_TIMEZONES_JSON, "");
    }

    public static void setThreadTimezonesJson(String json) {
        putString(KEY_THREAD_TIMEZONES_JSON, json != null ? json : "");
    }

    public static String getLockedThreadsJson() {
        return getString(KEY_LOCKED_THREADS_JSON, "");
    }

    public static void setLockedThreadsJson(String json) {
        putString(KEY_LOCKED_THREADS_JSON, json != null ? json : "");
        MessengerWave7Helpers.resetCaches();
    }

    public static String getScheduledQueueJson() {
        return getString(KEY_SCHEDULED_QUEUE_JSON, "");
    }

    public static void setScheduledQueueJson(String json) {
        putString(KEY_SCHEDULED_QUEUE_JSON, json != null ? json : "");
    }

    public static String getE2eePinsJson() {
        return getString(KEY_E2EE_PINS_JSON, "");
    }

    public static void setE2eePinsJson(String json) {
        putString(KEY_E2EE_PINS_JSON, json != null ? json : "");
        MessengerWave8Helpers.resetCaches();
    }

    public static String getKeywordShieldCsv() {
        return getString(KEY_KEYWORD_SHIELD_CSV, "");
    }

    public static void setKeywordShieldCsv(String csv) {
        putString(KEY_KEYWORD_SHIELD_CSV, csv != null ? csv.trim() : "");
    }

    public static String getVipRadarJson() {
        return getString(KEY_VIP_RADAR_JSON, "");
    }

    public static void setVipRadarJson(String json) {
        putString(KEY_VIP_RADAR_JSON, json != null ? json : "");
        MessengerWave9Helpers.resetCaches();
    }

    public static String getCustomSoundUri() {
        return getString(KEY_CUSTOM_SOUND_URI, "");
    }

    public static void setCustomSoundUri(String uri) {
        putString(KEY_CUSTOM_SOUND_URI, uri != null ? uri.trim() : "");
    }

    public static String getHiddenMsgActionsCsv() {
        return getString(KEY_HIDDEN_MSG_ACTIONS_CSV, "");
    }

    public static void setHiddenMsgActionsCsv(String csv) {
        putString(KEY_HIDDEN_MSG_ACTIONS_CSV, csv != null ? csv.trim() : "");
    }

    // ── Wave D (Wave 10) Settings ───────────────────────────────────────────

    public static String getWave10MacrosJson() {
        return getString("msg_x0r_macros_json", "");
    }

    public static void setWave10MacrosJson(String json) {
        putString("msg_x0r_macros_json", json != null ? json : "");
    }

    public static String getWave10WallpapersJson() {
        return getString("msg_x0r_wallpapers_json", "");
    }

    public static void setWave10WallpapersJson(String json) {
        putString("msg_x0r_wallpapers_json", json != null ? json : "");
    }

    public static float getWave10VoiceSpeed() {
        int x100 = getInt("msg_x0r_voice_speed_x100", 100);
        return x100 / 100f;
    }

    public static void setWave10VoiceSpeed(float speed) {
        putInt("msg_x0r_voice_speed_x100", Math.round(speed * 100f));
    }

    public static String getWave10DoubleTapMode() {
        return getString("msg_x0r_double_tap_mode", "stock");
    }

    public static void setWave10DoubleTapMode(String mode) {
        putString("msg_x0r_double_tap_mode", mode != null ? mode : "stock");
    }

    // ── Wave E (Wave 11) Settings ───────────────────────────────────────────

    public static String getWave11ContactNotesJson() {
        return getString("msg_x0r_contact_notes_json", "");
    }

    public static void setWave11ContactNotesJson(String json) {
        putString("msg_x0r_contact_notes_json", json != null ? json : "");
    }

    public static int getWave11FontScalePct() {
        return getInt("msg_x0r_font_scale_pct", 100);
    }

    public static void setWave11FontScalePct(int pct) {
        putInt("msg_x0r_font_scale_pct", pct);
    }

    // ── Wave F (Wave 12) Settings ───────────────────────────────────────────

    public static String getWave12WatermarkText() {
        return getString("msg_x0r_watermark_text", MessengerWave12Helpers.DEFAULT_WATERMARK_TEXT);
    }

    public static void setWave12WatermarkText(String text) {
        putString("msg_x0r_watermark_text", text != null ? text : MessengerWave12Helpers.DEFAULT_WATERMARK_TEXT);
    }

    public static boolean isWave12WatermarkTimestamp() {
        return getInt("msg_x0r_watermark_ts", 1) != 0;
    }

    public static void setWave12WatermarkTimestamp(boolean enabled) {
        putInt("msg_x0r_watermark_ts", enabled ? 1 : 0);
    }

    // ── Wave G & H (Wave 13) Settings ───────────────────────────────────────

    public static String getWave13AccentHex() {
        return getString("msg_x0r_accent_hex", MessengerWave13Helpers.DEFAULT_ACCENT_HEX);
    }

    public static void setWave13AccentHex(String hex) {
        putString("msg_x0r_accent_hex", hex != null ? hex.trim() : MessengerWave13Helpers.DEFAULT_ACCENT_HEX);
    }

    public static int getWave13VaultRetentionDays() {
        return getInt("msg_x0r_vault_retention_days", 0);
    }

    // ── Wave I / J / K (Wave 14) Settings ───────────────────────────────────

    public static String getWave14CustomPickerPkg() {
        return getString("msg_x0r_custom_picker_pkg", "");
    }

    public static void setWave14CustomPickerPkg(String pkg) {
        putString("msg_x0r_custom_picker_pkg", pkg != null ? pkg.trim() : "");
    }

    public static boolean isHideIncomingTypingEnabled() {
        return getInt("msg_x0r_hide_incoming_typing", 0) != 0;
    }

    public static void setHideIncomingTypingEnabled(boolean enabled) {
        putInt("msg_x0r_hide_incoming_typing", enabled ? 1 : 0);
    }

    public static void setWave13VaultRetentionDays(int days) {
        putInt("msg_x0r_vault_retention_days", days);
    }

    public static String getMetaOneSelectedIconId() {
        return getString("msg_x0r_meta_one_icon_id", "default");
    }

    public static void setMetaOneSelectedIconId(String iconId) {
        putString("msg_x0r_meta_one_icon_id", iconId != null && !iconId.trim().isEmpty() ? iconId.trim() : "default");
    }

    public static boolean isQuicksnapAutoSaveGallery() {
        return getBooleanRaw("msg_x0r_quicksnap_auto_gallery", true);
    }

    public static void setQuicksnapAutoSaveGallery(boolean enabled) {
        putBoolean("msg_x0r_quicksnap_auto_gallery", enabled);
    }

    public static String getRecalledBadgeHex() {
        return getString(KEY_RECALLED_BADGE_HEX, "#E11D48");
    }

    public static void setRecalledBadgeHex(String hex) {
        putString(KEY_RECALLED_BADGE_HEX, hex != null && !hex.trim().isEmpty() ? hex.trim() : "#E11D48");
    }

    public static String getRecalledBodyHex() {
        return getString(KEY_RECALLED_BODY_HEX, "");
    }

    public static void setRecalledBodyHex(String hex) {
        putString(KEY_RECALLED_BODY_HEX, hex != null ? hex.trim() : "");
    }

    public static String getRecalledTextEffect() {
        return getString(KEY_RECALLED_TEXT_EFFECT, "none");
    }

    public static void setRecalledTextEffect(String effect) {
        putString(KEY_RECALLED_TEXT_EFFECT, effect != null && !effect.trim().isEmpty() ? effect.trim() : "none");
    }

    public static String getRecalledCustomLabel() {
        return getString(KEY_RECALLED_CUSTOM_LABEL, "");
    }

    public static void setRecalledCustomLabel(String label) {
        putString(KEY_RECALLED_CUSTOM_LABEL, label != null ? label.trim() : "");
    }

    public static String getRecalledFontStyle() {
        return getString(KEY_RECALLED_FONT_STYLE, "bold");
    }

    public static void setRecalledFontStyle(String style) {
        putString(KEY_RECALLED_FONT_STYLE, style != null && !style.trim().isEmpty() ? style.trim() : "bold");
    }

    public static int getRecalledBadgeScalePercent() {
        int val = getInt(KEY_RECALLED_BADGE_SCALE, 82);
        return Math.max(65, Math.min(125, val));
    }

    public static void setRecalledBadgeScalePercent(int percent) {
        putInt(KEY_RECALLED_BADGE_SCALE, Math.max(65, Math.min(125, percent)));
    }

    public static boolean isRecalledStrikeBodyEnabled() {
        return getBooleanRaw(KEY_RECALLED_STRIKE_BODY, false);
    }

    public static void setRecalledStrikeBodyEnabled(boolean enabled) {
        putBoolean(KEY_RECALLED_STRIKE_BODY, enabled);
    }

    public static boolean isRecalledUnderlineBadgeEnabled() {
        return getBooleanRaw(KEY_RECALLED_UNDERLINE_BADGE, false);
    }

    public static void setRecalledUnderlineBadgeEnabled(boolean enabled) {
        putBoolean(KEY_RECALLED_UNDERLINE_BADGE, enabled);
    }

    private static void notifyLocalReadSettingsChanged() {
        try { MessengerPrivacySafetyHelpers.onLocalReadSettingsChanged(); } catch (Throwable ignored) {}
    }

    static void clearTestState() {
        APPLIED_FEATURES.clear();
        PATCH_DEFAULTS.clear();
        CACHE.clear();
        cachedPaused = false;
        prefs = null;
        appContext = null;
        cacheHydrated = false;
        MessengerLogger.resetForTest();
    }
}
