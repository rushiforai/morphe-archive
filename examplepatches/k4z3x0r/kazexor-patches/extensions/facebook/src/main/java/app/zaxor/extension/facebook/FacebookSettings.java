// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookSettings.java
// Java / Android API 26+ / Thread-safe Facebook X0R settings, 0-register metadata anchor, positive JSON backup

package app.zaxor.extension.facebook;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@SuppressWarnings("unused")
public final class FacebookSettings {

    public static final String PREFS_NAME = "zaxor_facebook_x0r_prefs";
    public static final String KEY_LANGUAGE = "facebook_language";
    public static final String KEY_MASTER_PAUSE = "facebook_master_pause";
    public static final String KEY_DIMMER_INTENSITY_PCT = "facebook_dimmer_intensity_pct";
    public static final String KEY_DIMMER_WARM = "facebook_dimmer_warm";
    public static final String KEY_DIMMER_AUTO_NIGHT = "facebook_dimmer_auto_night";
    public static final String KEY_PILL_X = "facebook_pill_x";
    public static final String KEY_PILL_Y = "facebook_pill_y";
    public static final String KEY_LOCK_TIMEOUT_SEC = "facebook_lock_timeout_sec";
    public static final String KEY_RECENTS_SHIELD = "facebook_recents_shield";
    public static final String KEY_PIN_HASH = "facebook_pin_hash";
    public static final String KEY_PIN_FAIL_COUNT = "facebook_pin_fail_count";
    public static final String KEY_PIN_LOCKOUT_UNTIL = "facebook_pin_lockout_until";
    public static final String KEY_PIN_LOCKOUT_BOOT = "facebook_pin_lockout_boot";
    public static final String KEY_PIN_LOCKOUT_BOOT_COUNT = "facebook_pin_lockout_boot_count";
    public static final String KEY_PIN_LOCKOUT_WALL_MS = "facebook_pin_lockout_wall_ms";
    public static final String KEY_PIN_LOCKOUT_DUR_MS = "facebook_pin_lockout_dur_ms";
    public static final String KEY_MUTED_KEYWORDS = "facebook_muted_keywords";
    public static final String KEY_ALLOW_KEYWORDS = "facebook_allow_keywords";
    public static final String KEY_BLOCKED_SOURCES = "facebook_blocked_sources";
    public static final String KEY_BOOKMARK_VAULT_JSON = "facebook_bookmark_vault_json";
    public static final String KEY_CACHE_BUDGET_MB = "facebook_cache_budget_mb";
    public static final String KEY_CHAT_BG_HEX = "facebook_chat_bg_hex";
    public static final String KEY_CHAT_BG_HEX_END = "facebook_chat_bg_hex_end";
    public static final String KEY_CHOSEN_START_TAB = "facebook_chosen_start_tab";
    public static final String KEY_CUSTOM_ACCENT_HEX = "facebook_custom_accent_hex";
    public static final String KEY_DEFAULT_COMMENT_ORDER = "facebook_default_comment_order";
    public static final String KEY_DEFAULT_VIDEO_QUALITY = "facebook_default_video_quality";
    public static final String KEY_DOOMSCROLL_MAX_MIN = "facebook_doomscroll_max_min";
    public static final String KEY_DOOMSCROLL_MAX_REELS = "facebook_doomscroll_max_reels";
    public static final String KEY_FEED_LENS = "facebook_feed_lens";
    public static final String KEY_FOLD_TEXT_LINES = "facebook_fold_text_lines";
    public static final String KEY_FRIENDS_DIFF_JSON = "facebook_friends_diff_json";
    public static final String KEY_FRIENDS_SNAPSHOT_JSON = "facebook_friends_snapshot_json";
    public static final String KEY_HIDDEN_TABS = "facebook_hidden_tabs";
    public static final String KEY_HOME_HEADER_TEXT = "facebook_home_header_text";
    public static final String KEY_LAUNCHER_ICON_ALIAS = "facebook_launcher_icon_alias";
    public static final String KEY_QUIET_END_HOUR = "facebook_quiet_end_hour";
    public static final String KEY_QUIET_START_HOUR = "facebook_quiet_start_hour";
    public static final String KEY_REEL_HOLD_SPEED_PCT = "facebook_reel_hold_speed_pct";
    public static final String KEY_REEL_LAST_SPEED_PCT = "facebook_reel_last_speed_pct";
    public static final String KEY_SLEEP_TIMER_MIN = "facebook_sleep_timer_min";
    public static final String KEY_SPOILER_RULES = "facebook_spoiler_rules";
    public static final String KEY_TAB_BAR_POSITION = "facebook_tab_bar_position";
    public static final String KEY_VIP_AUTHORS = "facebook_vip_authors";
    public static final String KEY_MEDIA_CDN_QUALITY = "facebook_media_cdn_quality";
    public static final String KEY_STORY_HOLD_DELAY_MS = "facebook_story_hold_delay_ms";
    public static final String KEY_STORY_TAP_MARGIN_PCT = "facebook_story_tap_margin_pct";
    public static final String KEY_FEED_BOOKMARK_STORY_ID = "facebook_feed_bookmark_story_id";
    public static final String KEY_FEED_BOOKMARK_EXCERPT = "facebook_feed_bookmark_excerpt";
    public static final String KEY_FEED_BOOKMARK_TS_MS = "facebook_feed_bookmark_ts_ms";
    public static final String BUILD_KEY_CLONE_PACKAGE = "clone_package";

    private static final int MAX_BACKUP_JSON_CHARS = 131_072;
    private static final int MAX_BACKUP_KEYS = 512;

    private static final Set<String> NON_EXPORTABLE_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            KEY_MASTER_PAUSE,
            KEY_LOCK_TIMEOUT_SEC,
            KEY_RECENTS_SHIELD,
            KEY_PIN_HASH,
            KEY_PIN_FAIL_COUNT,
            KEY_PIN_LOCKOUT_UNTIL,
            KEY_PIN_LOCKOUT_BOOT,
            KEY_PIN_LOCKOUT_BOOT_COUNT,
            KEY_PIN_LOCKOUT_WALL_MS,
            KEY_PIN_LOCKOUT_DUR_MS,
            KEY_FRIENDS_SNAPSHOT_JSON,
            KEY_FRIENDS_DIFF_JSON,
            KEY_FEED_BOOKMARK_STORY_ID,
            KEY_FEED_BOOKMARK_EXCERPT,
            KEY_FEED_BOOKMARK_TS_MS,
            "feat_" + FacebookPatchFeature.BIOMETRIC_APP_LOCK.id
    )));

    private static final Set<String> EXPORTABLE_BOOL_KEYS;
    private static final Set<String> EXPORTABLE_INT_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            KEY_DIMMER_INTENSITY_PCT,
            KEY_PILL_X,
            KEY_PILL_Y,
            KEY_REEL_HOLD_SPEED_PCT,
            KEY_REEL_LAST_SPEED_PCT,
            KEY_FOLD_TEXT_LINES,
            KEY_DOOMSCROLL_MAX_MIN,
            KEY_DOOMSCROLL_MAX_REELS,
            KEY_CACHE_BUDGET_MB,
            KEY_QUIET_START_HOUR,
            KEY_QUIET_END_HOUR,
            KEY_SLEEP_TIMER_MIN,
            KEY_STORY_HOLD_DELAY_MS,
            KEY_STORY_TAP_MARGIN_PCT
    )));
    private static final Set<String> EXPORTABLE_STRING_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            KEY_LANGUAGE,
            KEY_MUTED_KEYWORDS,
            KEY_DEFAULT_VIDEO_QUALITY,
            KEY_DEFAULT_COMMENT_ORDER,
            KEY_CHOSEN_START_TAB,
            KEY_HIDDEN_TABS,
            KEY_CUSTOM_ACCENT_HEX,
            KEY_HOME_HEADER_TEXT,
            KEY_CHAT_BG_HEX,
            KEY_CHAT_BG_HEX_END,
            KEY_FEED_LENS,
            KEY_VIP_AUTHORS,
            KEY_BLOCKED_SOURCES,
            KEY_ALLOW_KEYWORDS,
            KEY_SPOILER_RULES,
            KEY_LAUNCHER_ICON_ALIAS,
            KEY_TAB_BAR_POSITION,
            KEY_MEDIA_CDN_QUALITY
    )));

    private static final Set<String> APPLIED_FEATURES = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, String> BUILD_DEFAULTS = new ConcurrentHashMap<>();
    private static volatile String buildMetadataAnchorKey;
    private static volatile String buildMetadataAnchorValue;
    private static volatile SharedPreferences prefs;
    private static volatile Map<String, Object> lastProfileUndoSnapshot;

    static {
        Set<String> bools = new HashSet<>();
        bools.add(KEY_DIMMER_WARM);
        bools.add(KEY_DIMMER_AUTO_NIGHT);
        for (FacebookPatchFeature f : FacebookPatchFeature.values()) {
            String k = "feat_" + f.id;
            if (!NON_EXPORTABLE_KEYS.contains(k)) bools.add(k);
        }
        EXPORTABLE_BOOL_KEYS = Collections.unmodifiableSet(bools);
        registerBuildMetadata();
    }

    private FacebookSettings() {}

    public static void registerBuildMetadata() {
        String k = buildMetadataAnchorKey;
        String v = buildMetadataAnchorValue;
        if (k != null && v != null) setBuildDefault(k, v);
    }

    private static volatile Context appContext;

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        if (prefs != null) return;
        try {
            prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {}
    }

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) APPLIED_FEATURES.add(featureId);
    }

    public static void setBuildDefault(String key, String value) {
        if (key != null && value != null) BUILD_DEFAULTS.put(key, value);
    }

    public static boolean isApplied(FacebookPatchFeature feature) {
        return feature != null && APPLIED_FEATURES.contains(feature.id);
    }

    public static int getAppliedCount() {
        return APPLIED_FEATURES.size();
    }

    public static int getEnabledAppliedCount() {
        int count = 0;
        for (FacebookPatchFeature f : FacebookPatchFeature.values()) {
            if (isFeatureActive(f)) count++;
        }
        return count;
    }

    public static String getBuildDefault(String key) {
        return key == null ? null : BUILD_DEFAULTS.get(key);
    }

    private static volatile String cachedKeywordsRaw = null;
    private static volatile String[] cachedKeywordsParsed = new String[0];

    public static String[] getParsedMutedKeywords() {
        String raw = getMutedKeywords();
        if (raw.equals(cachedKeywordsRaw)) return cachedKeywordsParsed;
        if (raw.isEmpty()) {
            cachedKeywordsRaw = "";
            cachedKeywordsParsed = new String[0];
            return cachedKeywordsParsed;
        }
        String[] parts = raw.split(",");
        java.util.List<String> out = new java.util.ArrayList<>(parts.length);
        for (String p : parts) {
            String trimmed = p.trim().toLowerCase(java.util.Locale.ROOT);
            if (trimmed.length() >= 2) out.add(trimmed);
        }
        String[] arr = out.toArray(new String[0]);
        cachedKeywordsRaw = raw;
        cachedKeywordsParsed = arr;
        return arr;
    }

    public static boolean isFeatureToggledOn(FacebookPatchFeature feature) {
        if (feature == null) return false;
        if (feature.buildTimeOnly) return true;
        SharedPreferences sp = prefs;
        String key = "feat_" + feature.id;
        if (sp != null && sp.contains(key)) return sp.getBoolean(key, feature.defaultEnabled);
        String bd = BUILD_DEFAULTS.get(key);
        if (bd != null) return "true".equalsIgnoreCase(bd);
        return feature.defaultEnabled;
    }

    public static void setFeatureToggledOn(FacebookPatchFeature feature, boolean enabled) {
        if (feature == null || feature.buildTimeOnly) return;
        SharedPreferences sp = prefs;
        String key = "feat_" + feature.id;
        if (sp != null) {
            sp.edit().putBoolean(key, enabled).apply();
        } else {
            BUILD_DEFAULTS.put(key, enabled ? "true" : "false");
        }
    }

    public static boolean isFeatureActive(FacebookPatchFeature feature) {
        if (feature == null || !isApplied(feature)) return false;
        if (feature.buildTimeOnly) return true;
        boolean securityExempt = feature == FacebookPatchFeature.BIOMETRIC_APP_LOCK;
        if (!securityExempt && (isMasterPaused() || FacebookLogger.isSafeModeActive())) return false;
        if (isFeatureToggledOn(feature)) return true;
        if (feature != FacebookPatchFeature.FB_QUIET_HOURS_SCHEDULER
                && isApplied(FacebookPatchFeature.FB_QUIET_HOURS_SCHEDULER)
                && isFeatureToggledOn(FacebookPatchFeature.FB_QUIET_HOURS_SCHEDULER)) {
            return FacebookWaveOInnovationsHooks.isElevatedByQuietHours(feature);
        }
        return false;
    }

    public static boolean isMasterPaused() {
        SharedPreferences sp = prefs;
        return sp != null && sp.getBoolean(KEY_MASTER_PAUSE, false);
    }

    public static void setMasterPaused(boolean paused) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putBoolean(KEY_MASTER_PAUSE, paused).apply();
    }

    public static String getLanguage() {
        SharedPreferences sp = prefs;
        if (sp != null && sp.contains(KEY_LANGUAGE)) return sp.getString(KEY_LANGUAGE, "auto");
        String bd = BUILD_DEFAULTS.get(KEY_LANGUAGE);
        return bd != null ? bd : "auto";
    }

    public static void setLanguage(String lang) {
        if (lang == null) return;
        String safe = app.zaxor.aurora.AuroraI18n.normalizeMode(lang);
        app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(safe);
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putString(KEY_LANGUAGE, safe).apply();
    }

    public static int getDimmerIntensityPct() {
        SharedPreferences sp = prefs;
        return sp == null ? 0 : Math.max(0, Math.min(75, sp.getInt(KEY_DIMMER_INTENSITY_PCT, 0)));
    }

    public static void setDimmerIntensityPct(int pct) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putInt(KEY_DIMMER_INTENSITY_PCT, Math.max(0, Math.min(75, pct))).apply();
    }

    public static boolean isDimmerWarm() {
        SharedPreferences sp = prefs;
        return sp == null || sp.getBoolean(KEY_DIMMER_WARM, true);
    }

    public static void setDimmerWarm(boolean warm) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putBoolean(KEY_DIMMER_WARM, warm).apply();
    }

    public static boolean isDimmerAutoNight() {
        SharedPreferences sp = prefs;
        return sp != null && sp.getBoolean(KEY_DIMMER_AUTO_NIGHT, false);
    }

    public static void setDimmerAutoNight(boolean auto) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putBoolean(KEY_DIMMER_AUTO_NIGHT, auto).apply();
    }

    public static int getPillX(int fallback) {
        SharedPreferences sp = prefs;
        return sp == null ? fallback : sp.getInt(KEY_PILL_X, fallback);
    }

    public static int getPillY(int fallback) {
        SharedPreferences sp = prefs;
        return sp == null ? fallback : sp.getInt(KEY_PILL_Y, fallback);
    }

    public static void setPillPosition(int x, int y) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putInt(KEY_PILL_X, x).putInt(KEY_PILL_Y, y).apply();
    }

    public static int getLockTimeoutSec() {
        SharedPreferences sp = prefs;
        return sp == null ? 30 : Math.max(0, Math.min(3600, sp.getInt(KEY_LOCK_TIMEOUT_SEC, 30)));
    }

    public static void setLockTimeoutSec(int sec) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putInt(KEY_LOCK_TIMEOUT_SEC, Math.max(0, Math.min(3600, sec))).apply();
    }

    public static boolean isRecentsShieldEnabled() {
        SharedPreferences sp = prefs;
        return sp == null || sp.getBoolean(KEY_RECENTS_SHIELD, true);
    }

    public static void setRecentsShieldEnabled(boolean enabled) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putBoolean(KEY_RECENTS_SHIELD, enabled).apply();
    }

    public static String getMutedKeywords() {
        SharedPreferences sp = prefs;
        if (sp == null) return "";
        String v = sp.getString(KEY_MUTED_KEYWORDS, "");
        return v == null ? "" : v;
    }

    public static void setMutedKeywords(String csv) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            String clean = csv == null ? "" : csv.trim();
            if (clean.length() > 512) clean = clean.substring(0, 512);
            sp.edit().putString(KEY_MUTED_KEYWORDS, clean).apply();
        }
    }

    public static SharedPreferences getPrefsForSecurity() {
        return prefs;
    }

    // ---- Quick Profiles + Undo ----

    private static void saveUndoSnapshot() {
        SharedPreferences sp = prefs;
        if (sp == null) return;
        Map<String, Object> snap = new HashMap<>();
        for (FacebookPatchFeature f : FacebookPatchFeature.values()) {
            if (f == FacebookPatchFeature.BIOMETRIC_APP_LOCK || f.buildTimeOnly) continue;
            snap.put("feat_" + f.id, isFeatureToggledOn(f));
        }
        snap.put(KEY_DIMMER_INTENSITY_PCT, getDimmerIntensityPct());
        lastProfileUndoSnapshot = snap;
    }

    public static boolean hasProfileUndo() {
        return lastProfileUndoSnapshot != null;
    }

    public static void applyQuickProfile(String profileId) {
        SharedPreferences sp = prefs;
        if (sp == null || profileId == null) return;
        saveUndoSnapshot();
        SharedPreferences.Editor ed = sp.edit();
        if ("clean_feed".equals(profileId)) {
            for (FacebookPatchFeature f : FacebookPatchFeature.values()) {
                if (f == FacebookPatchFeature.BIOMETRIC_APP_LOCK || f.buildTimeOnly) continue;
                boolean on = f.section == FacebookPatchFeature.Section.ADS
                        || f == FacebookPatchFeature.HIDE_SUGGESTED_POSTS
                        || f == FacebookPatchFeature.HIDE_FEED_REELS
                        || f == FacebookPatchFeature.HIDE_META_AI
                        || f == FacebookPatchFeature.BLOCK_RETURN_REFRESH
                        || f == FacebookPatchFeature.DISABLE_HDR_BRIGHTNESS
                        || f == FacebookPatchFeature.OLED_DIMMER_120HZ
                        || f == FacebookPatchFeature.FLOATING_PILL_BACK_GUARD;
                ed.putBoolean("feat_" + f.id, on);
            }
        } else if ("ghost_privacy".equals(profileId)) {
            for (FacebookPatchFeature f : FacebookPatchFeature.values()) {
                if (f == FacebookPatchFeature.BIOMETRIC_APP_LOCK || f.buildTimeOnly) continue;
                boolean on = f.section == FacebookPatchFeature.Section.ADS
                        || (f.section == FacebookPatchFeature.Section.PRIVACY && f != FacebookPatchFeature.ALLOW_SCREENSHOTS)
                        || f == FacebookPatchFeature.FLOATING_PILL_BACK_GUARD;
                ed.putBoolean("feat_" + f.id, on);
            }
        } else if ("recommended".equals(profileId)) {
            for (FacebookPatchFeature f : FacebookPatchFeature.values()) {
                if (f == FacebookPatchFeature.BIOMETRIC_APP_LOCK || f.buildTimeOnly) continue;
                ed.putBoolean("feat_" + f.id, f.defaultEnabled);
            }
            ed.putInt(KEY_DIMMER_INTENSITY_PCT, 0);
        }
        ed.apply();
    }

    public static boolean undoLastQuickProfile() {
        SharedPreferences sp = prefs;
        Map<String, Object> snap = lastProfileUndoSnapshot;
        if (sp == null || snap == null) return false;
        SharedPreferences.Editor ed = sp.edit();
        for (Map.Entry<String, Object> e : snap.entrySet()) {
            if (e.getValue() instanceof Boolean) ed.putBoolean(e.getKey(), (Boolean) e.getValue());
            else if (e.getValue() instanceof Integer) ed.putInt(e.getKey(), (Integer) e.getValue());
        }
        ed.apply();
        lastProfileUndoSnapshot = null;
        return true;
    }

    // ---- Positive Allowlisted JSON Backup & Restore ----

    public static String exportSettingsToJson() {
        JSONObject root = new JSONObject();
        try {
            root.put("schema", "zaxor_facebook_x0r_v1");
            JSONObject entries = new JSONObject();
            SharedPreferences sp = prefs;
            if (sp != null) {
                Map<String, ?> all = sp.getAll();
                for (Map.Entry<String, ?> e : all.entrySet()) {
                    String k = e.getKey();
                    Object v = e.getValue();
                    if (k == null || v == null || NON_EXPORTABLE_KEYS.contains(k)) continue;
                    if (EXPORTABLE_BOOL_KEYS.contains(k) && v instanceof Boolean) entries.put(k, v);
                    else if (EXPORTABLE_INT_KEYS.contains(k) && v instanceof Integer) entries.put(k, v);
                    else if (EXPORTABLE_STRING_KEYS.contains(k) && v instanceof String) entries.put(k, v);
                }
            }
            root.put("entries", entries);
        } catch (Throwable ignored) {}
        return root.toString();
    }

    public static int importSettingsFromJson(String json) {
        if (json == null || json.trim().isEmpty() || json.length() > MAX_BACKUP_JSON_CHARS) return -1;
        SharedPreferences sp = prefs;
        if (sp == null) return -1;
        try {
            JSONObject root = new JSONObject(json);
            if (!"zaxor_facebook_x0r_v1".equals(root.optString("schema"))) return -1;
            JSONObject entries = root.optJSONObject("entries");
            if (entries == null || entries.length() > MAX_BACKUP_KEYS) return -1;
            SharedPreferences.Editor ed = sp.edit();
            int imported = 0;
            Iterator<String> it = entries.keys();
            while (it.hasNext()) {
                String k = it.next();
                if (NON_EXPORTABLE_KEYS.contains(k)) continue;
                Object v = entries.opt(k);
                if (EXPORTABLE_BOOL_KEYS.contains(k) && v instanceof Boolean) {
                    ed.putBoolean(k, (Boolean) v);
                    imported++;
                } else if (EXPORTABLE_INT_KEYS.contains(k) && (v instanceof Integer || v instanceof Long)) {
                    int iv = ((Number) v).intValue();
                    if (KEY_DIMMER_INTENSITY_PCT.equals(k)) iv = Math.max(0, Math.min(75, iv));
                    ed.putInt(k, iv);
                    imported++;
                } else if (EXPORTABLE_STRING_KEYS.contains(k) && v instanceof String) {
                    String sv = (String) v;
                    if (KEY_LANGUAGE.equals(k)) {
                        if (!app.zaxor.aurora.AuroraI18n.isSupportedMode(sv)) continue;
                        String nl = app.zaxor.aurora.AuroraI18n.normalizeMode(sv);
                        sv = nl;
                        app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(nl);
                        if (appContext != null) {
                            app.zaxor.aurora.AuroraConfig.setLanguageMode(appContext, nl);
                        }
                    }
                    if (KEY_MUTED_KEYWORDS.equals(k) && sv.length() > 512) sv = sv.substring(0, 512);
                    ed.putString(k, sv);
                    imported++;
                }
            }
            ed.apply();
            return imported;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    public static void resetForTests() {
        APPLIED_FEATURES.clear();
        BUILD_DEFAULTS.clear();
        prefs = null;
        lastProfileUndoSnapshot = null;
    }

    public static String getStringSetting(String key, String fallback) {
        if (key == null) return fallback;
        SharedPreferences sp = prefs;
        if (sp == null) {
            String bd = BUILD_DEFAULTS.get(key);
            return bd != null ? bd : fallback;
        }
        String val = sp.getString(key, fallback);
        return val != null ? val : fallback;
    }

    public static void setStringSetting(String key, String value, int maxLen) {
        if (key == null) return;
        SharedPreferences sp = prefs;
        if (sp == null) {
            if (value == null) {
                BUILD_DEFAULTS.remove(key);
            } else {
                String clean = maxLen > 0 && value.length() > maxLen ? value.substring(0, maxLen) : value;
                BUILD_DEFAULTS.put(key, clean);
            }
            return;
        }
        if (value == null) {
            sp.edit().remove(key).apply();
            return;
        }
        String clean = maxLen > 0 && value.length() > maxLen ? value.substring(0, maxLen) : value;
        sp.edit().putString(key, clean).apply();
    }

    public static int getIntSetting(String key, int fallback, int min, int max) {
        if (key == null) return fallback;
        SharedPreferences sp = prefs;
        int raw = fallback;
        if (sp != null) {
            raw = sp.getInt(key, fallback);
        } else {
            String bd = BUILD_DEFAULTS.get(key);
            if (bd != null) {
                try {
                    raw = Integer.parseInt(bd.trim());
                } catch (Throwable ignored) {
                    raw = fallback;
                }
            }
        }
        return Math.max(min, Math.min(max, raw));
    }

    public static void setIntSetting(String key, int value, int min, int max) {
        if (key == null) return;
        int clamped = Math.max(min, Math.min(max, value));
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putInt(key, clamped).apply();
        } else {
            BUILD_DEFAULTS.put(key, String.valueOf(clamped));
        }
    }
}
