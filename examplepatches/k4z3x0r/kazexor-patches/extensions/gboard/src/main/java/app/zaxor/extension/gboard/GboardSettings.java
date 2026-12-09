// extensions/gboard/src/main/java/app/zaxor/extension/gboard/GboardSettings.java
// Java / Android API 26+ / Thread-safe Gboard X0R settings, numeric tuning, Quick Profiles + atomic Undo & JSON backup

package app.zaxor.extension.gboard;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@SuppressWarnings("unused")
public final class GboardSettings {

    public static final String PREFS_NAME = "zaxor_gboard_patches";
    public static final String KEY_LANGUAGE = "gboard_language";
    public static final String KEY_MASTER_PAUSE = "gboard_master_pause";
    public static final String KEY_TOOLBAR_COUNT = "gboard_toolbar_item_count";
    public static final String KEY_BOTTOM_PADDING = "gboard_bottom_padding_px";
    public static final String KEY_HIDE_IME_NAV_BAR = "gboard_hide_ime_nav_bar";
    public static final String KEY_CLIPBOARD_RETENTION_HOURS = "gboard_clipboard_retention_hours";
    public static final String KEY_CLIPBOARD_UNPINNED_LIMIT = "gboard_clipboard_unpinned_limit";
    public static final String KEY_CLIPBOARD_GRID_COLUMNS = "gboard_clipboard_grid_columns";
    public static final String KEY_CLIPBOARD_CHAR_LIMIT_K = "gboard_clipboard_char_limit_k";
    public static final String KEY_HIDE_INCOGNITO_ICON = "gboard_hide_incognito_icon";
    public static final String KEY_DIMMER_LEVEL = "gboard_dimmer_level";
    public static final String KEY_DIMMER_WARM = "gboard_dimmer_warm";
    public static final String KEY_PILL_X = "gboard_pill_x";
    public static final String KEY_PILL_Y = "gboard_pill_y";

    private static final String KEY_UNDO_SNAPSHOT = "gboard_profile_undo_snapshot";
    private static final int MAX_JSON_CHARS = 64 * 1024;
    private static final int MAX_JSON_FEATURES = 128;

    private static final Set<String> APPLIED_FEATURES = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, String> PATCH_DEFAULTS = new ConcurrentHashMap<>();

    private static volatile SharedPreferences prefs;

    private GboardSettings() {
    }

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            APPLIED_FEATURES.add(featureId);
        }
    }

    public static void applyPatchDefault(String keyEqValue) {
        if (keyEqValue == null) return;
        int eq = keyEqValue.indexOf('=');
        if (eq <= 0) return;
        String k = keyEqValue.substring(0, eq).trim();
        String v = keyEqValue.substring(eq + 1).trim();
        if (!k.isEmpty()) {
            PATCH_DEFAULTS.put(k, v);
        }
    }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        Context target = app != null ? app : context;
        if (prefs == null) {
            synchronized (GboardSettings.class) {
                if (prefs == null) {
                    prefs = target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                }
            }
        }
    }

    static void initForTests(SharedPreferences testPrefs) {
        prefs = testPrefs;
    }

    static void clearForTests() {
        APPLIED_FEATURES.clear();
        PATCH_DEFAULTS.clear();
        prefs = null;
    }

    public static SharedPreferences getPrefs() {
        return prefs;
    }

    public static boolean isApplied(String featureId) {
        return featureId != null && APPLIED_FEATURES.contains(featureId);
    }

    public static boolean isApplied(GboardPatchFeature feature) {
        return feature != null && APPLIED_FEATURES.contains(feature.featureId);
    }

    public static int getAppliedCount() {
        return APPLIED_FEATURES.size();
    }

    public static Set<String> getAppliedFeatureIds() {
        return Collections.unmodifiableSet(new HashSet<>(APPLIED_FEATURES));
    }

    public static boolean isMasterPaused() {
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_MASTER_PAUSE, false);
    }

    public static void setMasterPaused(boolean paused) {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putBoolean(KEY_MASTER_PAUSE, paused).commit();
        }
    }

    public static String getLanguage() {
        SharedPreferences p = prefs;
        String def = PATCH_DEFAULTS.getOrDefault(KEY_LANGUAGE, "auto");
        if (p == null) return def;
        return p.getString(KEY_LANGUAGE, def);
    }

    public static void setLanguage(String lang) {
        String clean = app.zaxor.aurora.AuroraI18n.normalizeMode(lang);
        app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(clean);
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putString(KEY_LANGUAGE, clean).commit();
        }
    }

    public static boolean isFeatureToggledOn(GboardPatchFeature feature) {
        if (feature == null) return false;
        SharedPreferences p = prefs;
        if (p == null) return feature.defaultEnabled;
        if (p.contains(feature.prefKey)) {
            return p.getBoolean(feature.prefKey, feature.defaultEnabled);
        }
        return feature.defaultEnabled;
    }

    public static boolean isFeatureActive(GboardPatchFeature feature) {
        if (feature == null || !isApplied(feature)) return false;
        if (isMasterPaused() || GboardLogger.isSafeModeActive()) {
            return false;
        }
        return isFeatureToggledOn(feature);
    }

    public static void setFeatureEnabled(GboardPatchFeature feature, boolean enabled) {
        if (feature == null) return;
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putBoolean(feature.prefKey, enabled).commit();
        }
    }

    public static int getActiveFeatureCount() {
        int count = 0;
        boolean pausedOrSafe = isMasterPaused() || GboardLogger.isSafeModeActive();
        for (GboardPatchFeature f : GboardPatchFeature.values()) {
            if (!isApplied(f)) continue;
            if (f.isBuildTimeOnly()) {
                count++;
            } else if (!pausedOrSafe && isFeatureToggledOn(f)) {
                count++;
            }
        }
        return count;
    }

    // ---- Numeric Tuning Knobs (with strict clamping) ----

    public static int getToolbarItemCount() {
        int def = parseIntDefault(KEY_TOOLBAR_COUNT, 6);
        SharedPreferences p = prefs;
        int val = p != null ? p.getInt(KEY_TOOLBAR_COUNT, def) : def;
        return clamp(val, 4, 10);
    }

    public static void setToolbarItemCount(int count) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_TOOLBAR_COUNT, clamp(count, 4, 10)).commit();
    }

    public static int getBottomPaddingPx() {
        int def = parseIntDefault(KEY_BOTTOM_PADDING, 0);
        SharedPreferences p = prefs;
        int val = p != null ? p.getInt(KEY_BOTTOM_PADDING, def) : def;
        return clamp(val, 0, 80);
    }

    public static void setBottomPaddingPx(int px) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_BOTTOM_PADDING, clamp(px, 0, 80)).commit();
    }

    public static boolean isHideImeNavBar() {
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_HIDE_IME_NAV_BAR, false);
    }

    public static void setHideImeNavBar(boolean hide) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_HIDE_IME_NAV_BAR, hide).commit();
    }

    public static int getClipboardRetentionHours() {
        int def = parseIntDefault(KEY_CLIPBOARD_RETENTION_HOURS, 24);
        SharedPreferences p = prefs;
        int val = p != null ? p.getInt(KEY_CLIPBOARD_RETENTION_HOURS, def) : def;
        return clamp(val, 1, 168);
    }

    public static void setClipboardRetentionHours(int hours) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_CLIPBOARD_RETENTION_HOURS, clamp(hours, 1, 168)).commit();
    }

    public static int getClipboardUnpinnedLimit() {
        int def = parseIntDefault(KEY_CLIPBOARD_UNPINNED_LIMIT, 50);
        SharedPreferences p = prefs;
        int val = p != null ? p.getInt(KEY_CLIPBOARD_UNPINNED_LIMIT, def) : def;
        return clamp(val, 10, 200);
    }

    public static void setClipboardUnpinnedLimit(int limit) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_CLIPBOARD_UNPINNED_LIMIT, clamp(limit, 10, 200)).commit();
    }

    public static int getClipboardGridColumns() {
        int def = parseIntDefault(KEY_CLIPBOARD_GRID_COLUMNS, 2);
        SharedPreferences p = prefs;
        int val = p != null ? p.getInt(KEY_CLIPBOARD_GRID_COLUMNS, def) : def;
        return clamp(val, 1, 3);
    }

    public static void setClipboardGridColumns(int cols) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_CLIPBOARD_GRID_COLUMNS, clamp(cols, 1, 3)).commit();
    }

    public static int getClipboardCharLimitK() {
        int def = parseIntDefault(KEY_CLIPBOARD_CHAR_LIMIT_K, 20);
        SharedPreferences p = prefs;
        int val = p != null ? p.getInt(KEY_CLIPBOARD_CHAR_LIMIT_K, def) : def;
        return clamp(val, 5, 100);
    }

    public static void setClipboardCharLimitK(int limitK) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_CLIPBOARD_CHAR_LIMIT_K, clamp(limitK, 5, 100)).commit();
    }

    public static boolean isHideIncognitoIcon() {
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_HIDE_INCOGNITO_ICON, false);
    }

    public static void setHideIncognitoIcon(boolean hide) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_HIDE_INCOGNITO_ICON, hide).commit();
    }

    public static int getDimmerLevel() {
        SharedPreferences p = prefs;
        int val = p != null ? p.getInt(KEY_DIMMER_LEVEL, 0) : 0;
        return clamp(val, 0, 65);
    }

    public static void setDimmerLevel(int level) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_DIMMER_LEVEL, clamp(level, 0, 65)).apply();
    }

    public static boolean isDimmerWarm() {
        SharedPreferences p = prefs;
        return p == null || p.getBoolean(KEY_DIMMER_WARM, true);
    }

    public static void setDimmerWarm(boolean warm) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_DIMMER_WARM, warm).commit();
    }

    public static float getPillX(float def) {
        SharedPreferences p = prefs;
        return p != null ? p.getFloat(KEY_PILL_X, def) : def;
    }

    public static float getPillY(float def) {
        SharedPreferences p = prefs;
        return p != null ? p.getFloat(KEY_PILL_Y, def) : def;
    }

    public static void savePillPosition(float x, float y) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putFloat(KEY_PILL_X, x).putFloat(KEY_PILL_Y, y).apply();
    }

    // ---- Quick Profiles + Atomic Undo ----

    public static boolean hasProfileUndoSnapshot() {
        SharedPreferences p = prefs;
        return p != null && !p.getString(KEY_UNDO_SNAPSHOT, "").isEmpty();
    }

    public static boolean applyQuickProfile(String profileId) {
        SharedPreferences p = prefs;
        if (p == null || profileId == null) return false;
        String snapshot = exportJson();
        SharedPreferences.Editor ed = p.edit();
        ed.putString(KEY_UNDO_SNAPSHOT, snapshot);
        if ("power_typist".equals(profileId)) {
            ed.putBoolean(GboardPatchFeature.GRAMMAR_CHECKER.prefKey, true);
            ed.putBoolean(GboardPatchFeature.CURSOR_TRACKPAD.prefKey, true);
            ed.putBoolean(GboardPatchFeature.CLOSE_PROACTIVE_SUGGESTIONS.prefKey, true);
            ed.putBoolean(GboardPatchFeature.REMOVE_TRANSLATE_LIMIT.prefKey, true);
            ed.putBoolean(GboardPatchFeature.ACCESS_POINTS_REDESIGN.prefKey, true);
            ed.putBoolean(GboardPatchFeature.CUSTOM_TOOLBAR_ITEM_COUNT.prefKey, true);
            ed.putInt(KEY_TOOLBAR_COUNT, 7);
            ed.putBoolean(GboardPatchFeature.CLIPBOARD_EXTENDED_RETENTION.prefKey, true);
            ed.putInt(KEY_CLIPBOARD_RETENTION_HOURS, 72);
            ed.putBoolean(GboardPatchFeature.CLIPBOARD_RAISE_LIMIT.prefKey, true);
            ed.putInt(KEY_CLIPBOARD_UNPINNED_LIMIT, 100);
            ed.putBoolean(GboardPatchFeature.MODERN_KEYPRESS_HAPTICS.prefKey, true);
        } else if ("stealth_privacy".equals(profileId)) {
            ed.putBoolean(GboardPatchFeature.FORCE_INCOGNITO.prefKey, true);
            ed.putBoolean(GboardPatchFeature.BLOCK_TELEMETRY.prefKey, true);
            ed.putBoolean(GboardPatchFeature.DISABLE_PHENOTYPE_SYNC.prefKey, true);
            ed.putBoolean(GboardPatchFeature.VOICE_TYPING_INCOGNITO.prefKey, true);
            ed.putBoolean(GboardPatchFeature.CLIPBOARD_QUICK_PASTE_INCOGNITO.prefKey, true);
            ed.putBoolean(GboardPatchFeature.QUICK_SUPER_INSERT.prefKey, false);
        } else if ("night_amoled".equals(profileId)) {
            ed.putBoolean(GboardPatchFeature.AMOLED_BLACK_THEME.prefKey, true);
            ed.putBoolean(GboardPatchFeature.ZERO_BOTTOM_INSET.prefKey, true);
            ed.putInt(KEY_BOTTOM_PADDING, 0);
            ed.putBoolean(GboardPatchFeature.SCREEN_COMFORT_DIMMER.prefKey, true);
            ed.putInt(KEY_DIMMER_LEVEL, 26);
            ed.putBoolean(KEY_DIMMER_WARM, true);
            ed.putBoolean(GboardPatchFeature.HIGH_REFRESH_RATE.prefKey, true);
        } else {
            return false;
        }
        return ed.commit();
    }

    public static boolean undoLastQuickProfile() {
        SharedPreferences p = prefs;
        if (p == null) return false;
        String snapshot = p.getString(KEY_UNDO_SNAPSHOT, "");
        if (snapshot == null || snapshot.isEmpty()) return false;
        boolean ok = importJson(snapshot);
        if (ok) {
            p.edit().remove(KEY_UNDO_SNAPSHOT).commit();
        }
        return ok;
    }

    // ---- Strict Positive Allowlist JSON Export / Import ----

    public static String exportJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-gboard-settings-v1");
            root.put("version", BuildConfig.BUNDLE_VERSION);
            root.put(KEY_LANGUAGE, getLanguage());
            root.put(KEY_TOOLBAR_COUNT, getToolbarItemCount());
            root.put(KEY_BOTTOM_PADDING, getBottomPaddingPx());
            root.put(KEY_HIDE_IME_NAV_BAR, isHideImeNavBar());
            root.put(KEY_CLIPBOARD_RETENTION_HOURS, getClipboardRetentionHours());
            root.put(KEY_CLIPBOARD_UNPINNED_LIMIT, getClipboardUnpinnedLimit());
            root.put(KEY_CLIPBOARD_GRID_COLUMNS, getClipboardGridColumns());
            root.put(KEY_CLIPBOARD_CHAR_LIMIT_K, getClipboardCharLimitK());
            root.put(KEY_HIDE_INCOGNITO_ICON, isHideIncognitoIcon());
            root.put(KEY_DIMMER_LEVEL, getDimmerLevel());
            root.put(KEY_DIMMER_WARM, isDimmerWarm());

            JSONObject features = new JSONObject();
            for (GboardPatchFeature f : GboardPatchFeature.values()) {
                if (f.isBuildTimeOnly()) continue;
                features.put(f.prefKey, isFeatureToggledOn(f));
            }
            root.put("features", features);
            return root.toString(2);
        } catch (Throwable e) {
            GboardLogger.warn("exportJson failed", e);
            return "{}";
        }
    }

    public static boolean importJson(String jsonText) {
        if (jsonText == null || jsonText.length() > MAX_JSON_CHARS || jsonText.trim().isEmpty()) return false;
        SharedPreferences p = prefs;
        try {
            JSONObject root = new JSONObject(jsonText);
            if (!"zaxor-gboard-settings-v1".equals(root.optString("schema"))) return false;
            if (root.has("features") && !(root.opt("features") instanceof JSONObject)) return false;

            Map<String, Boolean> validated = new HashMap<>();
            Set<String> allowedKeys = new HashSet<>();
            for (GboardPatchFeature f : GboardPatchFeature.values()) {
                if (!f.isBuildTimeOnly()) allowedKeys.add(f.prefKey);
            }
            JSONObject features = root.optJSONObject("features");
            if (features != null) {
                if (features.length() > MAX_JSON_FEATURES) return false;
                Iterator<String> keys = features.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    if (!allowedKeys.contains(k)) continue;
                    Object raw = features.opt(k);
                    if (raw instanceof Boolean) validated.put(k, (Boolean) raw);
                }
            }

            if (p != null) {
                SharedPreferences.Editor ed = p.edit();
                String lang = root.optString(KEY_LANGUAGE, "").trim().toLowerCase(Locale.ROOT);
                if (!lang.isEmpty()) {
                    String norm = app.zaxor.aurora.AuroraI18n.normalizeMode(lang);
                    ed.putString(KEY_LANGUAGE, norm);
                    app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(norm);
                }
                if (root.opt(KEY_TOOLBAR_COUNT) instanceof Integer) {
                    ed.putInt(KEY_TOOLBAR_COUNT, clamp((Integer) root.opt(KEY_TOOLBAR_COUNT), 4, 10));
                }
                if (root.opt(KEY_BOTTOM_PADDING) instanceof Integer) {
                    ed.putInt(KEY_BOTTOM_PADDING, clamp((Integer) root.opt(KEY_BOTTOM_PADDING), 0, 80));
                }
                if (root.opt(KEY_HIDE_IME_NAV_BAR) instanceof Boolean) {
                    ed.putBoolean(KEY_HIDE_IME_NAV_BAR, (Boolean) root.opt(KEY_HIDE_IME_NAV_BAR));
                }
                if (root.opt(KEY_CLIPBOARD_RETENTION_HOURS) instanceof Integer) {
                    ed.putInt(KEY_CLIPBOARD_RETENTION_HOURS, clamp((Integer) root.opt(KEY_CLIPBOARD_RETENTION_HOURS), 1, 168));
                }
                if (root.opt(KEY_CLIPBOARD_UNPINNED_LIMIT) instanceof Integer) {
                    ed.putInt(KEY_CLIPBOARD_UNPINNED_LIMIT, clamp((Integer) root.opt(KEY_CLIPBOARD_UNPINNED_LIMIT), 10, 200));
                }
                if (root.opt(KEY_CLIPBOARD_GRID_COLUMNS) instanceof Integer) {
                    ed.putInt(KEY_CLIPBOARD_GRID_COLUMNS, clamp((Integer) root.opt(KEY_CLIPBOARD_GRID_COLUMNS), 1, 3));
                }
                if (root.opt(KEY_CLIPBOARD_CHAR_LIMIT_K) instanceof Integer) {
                    ed.putInt(KEY_CLIPBOARD_CHAR_LIMIT_K, clamp((Integer) root.opt(KEY_CLIPBOARD_CHAR_LIMIT_K), 5, 100));
                }
                if (root.opt(KEY_HIDE_INCOGNITO_ICON) instanceof Boolean) {
                    ed.putBoolean(KEY_HIDE_INCOGNITO_ICON, (Boolean) root.opt(KEY_HIDE_INCOGNITO_ICON));
                }
                if (root.opt(KEY_DIMMER_LEVEL) instanceof Integer) {
                    ed.putInt(KEY_DIMMER_LEVEL, clamp((Integer) root.opt(KEY_DIMMER_LEVEL), 0, 65));
                }
                if (root.opt(KEY_DIMMER_WARM) instanceof Boolean) {
                    ed.putBoolean(KEY_DIMMER_WARM, (Boolean) root.opt(KEY_DIMMER_WARM));
                }
                for (Map.Entry<String, Boolean> entry : validated.entrySet()) {
                    ed.putBoolean(entry.getKey(), entry.getValue());
                }
                ed.commit();
            }
            return true;
        } catch (Throwable e) {
            GboardLogger.warn("importJson rejected invalid payload", e);
            return false;
        }
    }

    public static void resetDefaults() {
        SharedPreferences p = prefs;
        if (p == null) return;
        SharedPreferences.Editor ed = p.edit();
        ed.putBoolean(KEY_MASTER_PAUSE, false);
        ed.putInt(KEY_TOOLBAR_COUNT, 6);
        ed.putInt(KEY_BOTTOM_PADDING, 0);
        ed.putBoolean(KEY_HIDE_IME_NAV_BAR, false);
        ed.putInt(KEY_CLIPBOARD_RETENTION_HOURS, 24);
        ed.putInt(KEY_CLIPBOARD_UNPINNED_LIMIT, 50);
        ed.putInt(KEY_CLIPBOARD_GRID_COLUMNS, 2);
        ed.putInt(KEY_CLIPBOARD_CHAR_LIMIT_K, 20);
        ed.putBoolean(KEY_HIDE_INCOGNITO_ICON, false);
        ed.putInt(KEY_DIMMER_LEVEL, 0);
        ed.putBoolean(KEY_DIMMER_WARM, true);
        ed.remove(KEY_UNDO_SNAPSHOT);
        for (GboardPatchFeature f : GboardPatchFeature.values()) {
            if (!f.isBuildTimeOnly()) {
                ed.putBoolean(f.prefKey, f.defaultEnabled);
            }
        }
        ed.commit();
    }

    private static int parseIntDefault(String key, int fallback) {
        String raw = PATCH_DEFAULTS.get(key);
        if (raw != null) {
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException ignored) {
            }
        }
        return fallback;
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
