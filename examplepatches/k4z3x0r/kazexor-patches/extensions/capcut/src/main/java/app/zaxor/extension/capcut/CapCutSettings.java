// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutSettings.java
// Java / Android API 26+ / Thread-safe persistent settings, Quick Profiles, and JSON backup for CapCut X0R

package app.zaxor.extension.capcut;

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

import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class CapCutSettings {
    public static final String PREFS_NAME = "zaxor_capcut_x0r_prefs";
    public static final int MAX_BACKUP_CHARS = 65_536;

    public static final String KEY_LANGUAGE = "capcut_language";
    public static final String KEY_MASTER_PAUSED = "capcut_master_paused";
    public static final String KEY_DIMMER_LEVEL = "capcut_dimmer_level";
    public static final String KEY_DIMMER_WARM = "capcut_dimmer_warm";
    public static final String KEY_ORIENTATION_MODE = "capcut_orientation_mode"; // 0=Auto, 1=Portrait, 2=Landscape, 3=SensorLandscape
    public static final String KEY_BRIGHTNESS_PCT = "capcut_brightness_pct"; // 50..100
    public static final String KEY_GRID_STYLE = "capcut_grid_style"; // 0=RuleOfThirds, 1=GoldenRatio, 2=Social916
    public static final String KEY_STORAGE_MIN_MB = "capcut_storage_min_mb"; // default 1536 MB
    public static final String KEY_SESSION_REMINDER_MIN = "capcut_session_reminder_min"; // 45/60/90
    public static final String KEY_EAR_SAFE_PCT = "capcut_ear_safe_pct"; // 50..90, default 75
    public static final String KEY_LOUDNESS_MB = "capcut_loudness_mb"; // 0..900
    public static final String KEY_REAL_VERSION_CODE = "capcut_real_version_code";
    public static final String KEY_PILL_X = "capcut_pill_x";
    public static final String KEY_PILL_Y = "capcut_pill_y";
    public static final String KEY_MATTE_STYLE = "capcut_matte_style"; // 0=2.39:1, 1=1.85:1, 2=4:5, 3=1:1
    public static final String KEY_BATTERY_MIN_PCT = "capcut_battery_min_pct"; // 5..40, default 15
    public static final String KEY_AUTO_TRIM_MB = "capcut_auto_trim_mb"; // 128..4096, default 512
    public static final String KEY_PINNED_DRAFTS = "capcut_pinned_drafts"; // newline-delimited draft names
    public static final String KEY_EXPORT_HISTORY = "capcut_export_history_v1";
    public static final String KEY_LAST_SNAPSHOT_MS = "capcut_last_snapshot_ms";
    public static final String KEY_FONT_SCALE_PCT = "capcut_font_scale_pct";
    public static final String KEY_SCRUB_MULTIPLIER_PCT = "capcut_scrub_mult_pct"; // 25..75, default 50
    public static final String KEY_COMPACT_DENSITY_PCT = "capcut_compact_density_pct"; // 40..85, default 60
    public static final String KEY_PREVIEW_SPEED_IDX = "capcut_preview_speed_idx"; // 0..5, default 2 (1.0x)
    public static final String KEY_AB_IN_MS = "capcut_ab_in_ms";
    public static final String KEY_AB_OUT_MS = "capcut_ab_out_ms";
    public static final String KEY_THUMB_BUDGET_MB = "capcut_thumb_budget_mb"; // 64..512, default 128
    public static final String KEY_PROJECT_TAGS_JSON = "capcut_project_tags_v1";

    private static final String PREFIX_FEAT = "feat_";
    private static final String PREFIX_UNDO = "undo_";

    private static final Set<String> APPLIED_FEATURES = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, String> PATCH_DEFAULTS = new ConcurrentHashMap<>();
    private static final Map<String, Object> MEM = new ConcurrentHashMap<>();
    private static volatile SharedPreferences sharedPrefs;
    private static volatile Context appContext;

    private CapCutSettings() { }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        if (sharedPrefs == null) {
            try {
                sharedPrefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                Map<String, ?> all = sharedPrefs.getAll();
                if (all != null) {
                    for (Map.Entry<String, ?> e : all.entrySet()) {
                        if (e.getKey() != null && e.getValue() != null) {
                            MEM.put(e.getKey(), e.getValue());
                        }
                    }
                }
            } catch (Throwable ignored) { }
        }
        for (Map.Entry<String, String> def : PATCH_DEFAULTS.entrySet()) {
            if (!MEM.containsKey(def.getKey())) {
                putString(def.getKey(), def.getValue());
            }
        }
        AuroraI18n.syncActiveLanguageMode(getLanguage());
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.trim().isEmpty()) {
            APPLIED_FEATURES.add(featureId.trim());
        }
    }

    public static void applyPatchDefault(String keyValuePair) {
        if (keyValuePair == null) return;
        int eq = keyValuePair.indexOf('=');
        if (eq <= 0) return;
        String k = keyValuePair.substring(0, eq).trim();
        String v = keyValuePair.substring(eq + 1).trim();
        if (k.isEmpty()) return;
        PATCH_DEFAULTS.put(k, v);
        if (!MEM.containsKey(k)) {
            putString(k, v);
        }
    }

    public static boolean isApplied(String featureId) {
        return featureId != null && APPLIED_FEATURES.contains(featureId);
    }

    public static boolean isApplied(CapCutPatchFeature f) {
        return f != null && isApplied(f.id);
    }

    public static int getAppliedCount() {
        return APPLIED_FEATURES.size();
    }

    public static Set<String> getAppliedFeatureIds() {
        return Collections.unmodifiableSet(new HashSet<>(APPLIED_FEATURES));
    }

    public static boolean isFeatureToggledOn(CapCutPatchFeature f) {
        if (f == null) return false;
        Object raw = MEM.get(PREFIX_FEAT + f.id);
        if (raw instanceof Boolean) return (Boolean) raw;
        return f.defaultEnabled;
    }

    public static void setFeatureToggled(CapCutPatchFeature f, boolean enabled) {
        if (f == null) return;
        putBoolean(PREFIX_FEAT + f.id, enabled);
    }

    /** True when feature is patched, enabled, and neither Master Pause nor Safe Mode / Aurora Safe Recovery blocks it. */
    public static boolean isFeatureActive(CapCutPatchFeature f) {
        if (f == null) return false;
        if (!isApplied(f.id)) return false;
        if (!isFeatureToggledOn(f)) return false;
        boolean securityCritical = f == CapCutPatchFeature.BIOMETRIC_APP_LOCK
                || f == CapCutPatchFeature.PRIVACY_RECENTS_SHIELD
                || f == CapCutPatchFeature.CRASH_HANDLER_LOGS
                || f == CapCutPatchFeature.SCOPE_CLONE_DEEPLINKS;
        if (!securityCritical) {
            if (isMasterPaused()) return false;
            if (CapCutLogger.isSafeModeActive()) return false;
            if (AuroraConfig.isSafeRecoveryMode(appContext)) return false;
        }
        return true;
    }

    public static int getActiveFeatureCount() {
        int count = 0;
        for (CapCutPatchFeature f : CapCutPatchFeature.values()) {
            if (isFeatureActive(f)) count++;
        }
        return count;
    }

    public static String buildNonSensitiveFlagsSummary() {
        StringBuilder sb = new StringBuilder();
        for (CapCutPatchFeature f : CapCutPatchFeature.values()) {
            if (isFeatureActive(f)) {
                if (sb.length() > 0) sb.append(',');
                sb.append(f.id);
            }
        }
        return sb.toString();
    }

    public static boolean isMasterPaused() {
        return getBoolean(KEY_MASTER_PAUSED, false);
    }

    public static void setMasterPaused(boolean paused) {
        putBoolean(KEY_MASTER_PAUSED, paused);
    }

    public static String getLanguage() {
        return AuroraI18n.normalizeMode(getString(KEY_LANGUAGE, AuroraI18n.LANG_AUTO));
    }

    public static void setLanguage(String lang) {
        String norm = AuroraI18n.normalizeMode(lang);
        putString(KEY_LANGUAGE, norm);
        AuroraI18n.syncActiveLanguageMode(norm);
        if (appContext != null) {
            AuroraConfig.setLanguageMode(appContext, norm);
        }
    }

    public static int getDimmerLevel() {
        return clamp(getInt(KEY_DIMMER_LEVEL, 0), 0, 65);
    }

    public static void setDimmerLevel(int pct) {
        putInt(KEY_DIMMER_LEVEL, clamp(pct, 0, 65));
    }

    public static boolean isDimmerWarm() {
        return getBoolean(KEY_DIMMER_WARM, false);
    }

    public static void setDimmerWarm(boolean warm) {
        putBoolean(KEY_DIMMER_WARM, warm);
    }

    public static int getOrientationMode() {
        return clamp(getInt(KEY_ORIENTATION_MODE, 0), 0, 3);
    }

    public static void setOrientationMode(int mode) {
        putInt(KEY_ORIENTATION_MODE, clamp(mode, 0, 3));
    }

    public static int getBrightnessPct() {
        return clamp(getInt(KEY_BRIGHTNESS_PCT, 85), 50, 100);
    }

    public static void setBrightnessPct(int pct) {
        putInt(KEY_BRIGHTNESS_PCT, clamp(pct, 50, 100));
    }

    public static int getGridStyle() {
        return clamp(getInt(KEY_GRID_STYLE, 0), 0, 2);
    }

    public static void setGridStyle(int style) {
        putInt(KEY_GRID_STYLE, clamp(style, 0, 2));
    }

    public static int getStorageMinMb() {
        return clamp(getInt(KEY_STORAGE_MIN_MB, 1536), 256, 8192);
    }

    public static void setStorageMinMb(int mb) {
        putInt(KEY_STORAGE_MIN_MB, clamp(mb, 256, 8192));
    }

    public static int getSessionReminderMinutes() {
        return clamp(getInt(KEY_SESSION_REMINDER_MIN, 60), 15, 180);
    }

    public static void setSessionReminderMinutes(int mins) {
        putInt(KEY_SESSION_REMINDER_MIN, clamp(mins, 15, 180));
    }

    public static int getEarSafePct() {
        return clamp(getInt(KEY_EAR_SAFE_PCT, 75), 40, 95);
    }

    public static void setEarSafePct(int pct) {
        putInt(KEY_EAR_SAFE_PCT, clamp(pct, 40, 95));
    }

    public static int getLoudnessMb() {
        return clamp(getInt(KEY_LOUDNESS_MB, 300), 0, 900);
    }

    public static void setLoudnessMb(int mb) {
        putInt(KEY_LOUDNESS_MB, clamp(mb, 0, 900));
    }

    public static int getMatteStyle() {
        return clamp(getInt(KEY_MATTE_STYLE, 0), 0, 3);
    }

    public static void setMatteStyle(int style) {
        putInt(KEY_MATTE_STYLE, clamp(style, 0, 3));
    }

    public static int getBatteryMinPct() {
        return clamp(getInt(KEY_BATTERY_MIN_PCT, 15), 5, 40);
    }

    public static void setBatteryMinPct(int pct) {
        putInt(KEY_BATTERY_MIN_PCT, clamp(pct, 5, 40));
    }

    public static int getAutoTrimThresholdMb() {
        return clamp(getInt(KEY_AUTO_TRIM_MB, 512), 128, 4096);
    }

    public static void setAutoTrimThresholdMb(int mb) {
        putInt(KEY_AUTO_TRIM_MB, clamp(mb, 128, 4096));
    }

    public static Set<String> getPinnedDrafts() {
        String raw = getString(KEY_PINNED_DRAFTS, "");
        if (raw.isEmpty()) return Collections.emptySet();
        Set<String> out = new HashSet<>();
        for (String line : raw.split("\n")) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) out.add(trimmed);
        }
        return Collections.unmodifiableSet(out);
    }

    public static boolean togglePinnedDraft(String draftName) {
        if (draftName == null) return false;
        String clean = draftName.trim().replace('\n', ' ');
        if (clean.isEmpty()) return false;
        Set<String> set = new HashSet<>(getPinnedDrafts());
        boolean pinned;
        if (set.contains(clean)) {
            set.remove(clean);
            pinned = false;
        } else {
            if (set.size() >= 64) return false;
            set.add(clean);
            pinned = true;
        }
        StringBuilder sb = new StringBuilder();
        for (String s : set) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(s);
        }
        putString(KEY_PINNED_DRAFTS, sb.toString());
        CapCutLogger.recordHit(CapCutPatchFeature.PINNED_PROJECTS_LEDGER.id);
        return pinned;
    }

    public static int getFontScalePct() {
        return clamp(getInt(KEY_FONT_SCALE_PCT, 100), 85, 125);
    }

    public static void setFontScalePct(int pct) {
        putInt(KEY_FONT_SCALE_PCT, clamp(pct, 85, 125));
    }

    public static int getScrubMultiplierPct() {
        return clamp(getInt(KEY_SCRUB_MULTIPLIER_PCT, 50), 25, 75);
    }

    public static void setScrubMultiplierPct(int pct) {
        putInt(KEY_SCRUB_MULTIPLIER_PCT, clamp(pct, 25, 75));
    }

    public static int getCompactDensityPct() {
        return clamp(getInt(KEY_COMPACT_DENSITY_PCT, 60), 40, 85);
    }

    public static void setCompactDensityPct(int pct) {
        putInt(KEY_COMPACT_DENSITY_PCT, clamp(pct, 40, 85));
    }

    public static int getPreviewSpeedIndex() {
        return clamp(getInt(KEY_PREVIEW_SPEED_IDX, 2), 0, 5);
    }

    public static void setPreviewSpeedIndex(int idx) {
        putInt(KEY_PREVIEW_SPEED_IDX, clamp(idx, 0, 5));
    }

    public static int getThumbBudgetMb() {
        return clamp(getInt(KEY_THUMB_BUDGET_MB, 128), 64, 512);
    }

    public static void setThumbBudgetMb(int mb) {
        putInt(KEY_THUMB_BUDGET_MB, clamp(mb, 64, 512));
    }

    public static int getRealVersionCode() {
        String raw = getString(KEY_REAL_VERSION_CODE, "0");
        try {
            return Integer.parseInt(raw.trim());
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public static float getPillX(float fallback) {
        Object v = MEM.get(KEY_PILL_X);
        return v instanceof Number ? ((Number) v).floatValue() : fallback;
    }

    public static float getPillY(float fallback) {
        Object v = MEM.get(KEY_PILL_Y);
        return v instanceof Number ? ((Number) v).floatValue() : fallback;
    }

    public static void savePillPos(float x, float y) {
        MEM.put(KEY_PILL_X, x);
        MEM.put(KEY_PILL_Y, y);
        if (sharedPrefs != null) {
            sharedPrefs.edit().putFloat(KEY_PILL_X, x).putFloat(KEY_PILL_Y, y).apply();
        }
    }

    public static void recordExportHistory(long durationSec, boolean thermalWarm) {
        if (!isFeatureActive(CapCutPatchFeature.EXPORT_HISTORY_LOG)) return;
        String entry = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new java.util.Date())
                + " • " + Math.max(1L, durationSec) + "s" + (thermalWarm ? " [warm]" : "");
        String cur = getString(KEY_EXPORT_HISTORY, "");
        String[] lines = cur.isEmpty() ? new String[0] : cur.split("\n");
        StringBuilder sb = new StringBuilder(entry);
        int limit = Math.min(lines.length, 19);
        for (int i = 0; i < limit; i++) {
            if (!lines[i].trim().isEmpty()) {
                sb.append('\n').append(lines[i].trim());
            }
        }
        putString(KEY_EXPORT_HISTORY, sb.toString());
        CapCutLogger.recordHit("export_history_log");
    }

    public static String getExportHistorySummary() {
        return getString(KEY_EXPORT_HISTORY, "");
    }

    // --- Quick Profiles with Undo ---

    public static void saveUndoSnapshot() {
        for (CapCutPatchFeature f : CapCutPatchFeature.values()) {
            putBoolean(PREFIX_UNDO + f.id, isFeatureToggledOn(f));
        }
    }

    public static boolean restoreUndoSnapshot() {
        boolean found = false;
        for (CapCutPatchFeature f : CapCutPatchFeature.values()) {
            Object v = MEM.get(PREFIX_UNDO + f.id);
            if (v instanceof Boolean) {
                setFeatureToggled(f, (Boolean) v);
                found = true;
            }
        }
        return found;
    }

    private static boolean isProtectedFromProfileOrBackup(CapCutPatchFeature f) {
        return f == CapCutPatchFeature.BIOMETRIC_APP_LOCK
                || f == CapCutPatchFeature.PRIVACY_RECENTS_SHIELD
                || f == CapCutPatchFeature.SCOPE_CLONE_DEEPLINKS;
    }

    private static String sanitizePinnedDraftsRaw(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "";
        java.util.LinkedHashSet<String> cleanSet = new java.util.LinkedHashSet<>();
        for (String line : raw.split("\\r?\\n")) {
            String t = line.replaceAll("[\\p{Cntrl}]", "").trim();
            if (t.isEmpty()) continue;
            if (t.length() > 128) t = t.substring(0, 128);
            cleanSet.add(t);
            if (cleanSet.size() >= 64) break;
        }
        StringBuilder sb = new StringBuilder();
        for (String s : cleanSet) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(s);
        }
        return sb.toString();
    }

    public static void applyProfile(String profileId) {
        saveUndoSnapshot();
        if ("creator_pro".equals(profileId)) {
            for (CapCutPatchFeature f : CapCutPatchFeature.values()) {
                if (!f.buildTimeOnly && !isProtectedFromProfileOrBackup(f)) {
                    setFeatureToggled(f, f.section == CapCutPatchFeature.Section.EDITOR
                            || f.section == CapCutPatchFeature.Section.DRAFTS
                            || f.section == CapCutPatchFeature.Section.AUDIO
                            || f == CapCutPatchFeature.BLOCK_TELEMETRY_TRACKERS
                            || f == CapCutPatchFeature.ALLOW_FUNCTIONAL_HOSTS
                            || f == CapCutPatchFeature.SANITIZE_SHARED_LINKS
                            || f == CapCutPatchFeature.CRASH_HANDLER_LOGS
                            || f == CapCutPatchFeature.DRAFT_CRASH_RECOVERY_NOTICE
                            || f == CapCutPatchFeature.FLOATING_SETTINGS_PILL);
                }
            }
        } else if ("privacy_shield".equals(profileId)) {
            for (CapCutPatchFeature f : CapCutPatchFeature.values()) {
                if (!f.buildTimeOnly && !isProtectedFromProfileOrBackup(f)) {
                    setFeatureToggled(f, f.section == CapCutPatchFeature.Section.PRIVACY
                            || f == CapCutPatchFeature.NOMEDIA_CACHE_GUARD
                            || f == CapCutPatchFeature.CRASH_HANDLER_LOGS
                            || f == CapCutPatchFeature.FLOATING_SETTINGS_PILL);
                }
            }
        } else if ("battery_saver".equals(profileId)) {
            for (CapCutPatchFeature f : CapCutPatchFeature.values()) {
                if (!f.buildTimeOnly && !isProtectedFromProfileOrBackup(f)) {
                    setFeatureToggled(f, f == CapCutPatchFeature.AMOLED_EDITOR_CANVAS
                            || f == CapCutPatchFeature.DISABLE_HAPTICS
                            || f == CapCutPatchFeature.BACKGROUND_PREVIEW_AUTOPAUSE
                            || f == CapCutPatchFeature.EXPORT_THERMAL_MONITOR
                            || f == CapCutPatchFeature.BLOCK_TELEMETRY_TRACKERS
                            || f == CapCutPatchFeature.ALLOW_FUNCTIONAL_HOSTS
                            || f == CapCutPatchFeature.CRASH_HANDLER_LOGS
                            || f == CapCutPatchFeature.FLOATING_SETTINGS_PILL);
                }
            }
        } else {
            for (CapCutPatchFeature f : CapCutPatchFeature.values()) {
                if (!isProtectedFromProfileOrBackup(f)) {
                    setFeatureToggled(f, f.defaultEnabled);
                }
            }
        }
    }

    // --- Portable JSON Backup & Restore ---

    public static String exportBackupJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("format", "zaxor-capcut-x0r");
            root.put("schema", 1);
            root.put(KEY_LANGUAGE, getLanguage());
            root.put(KEY_DIMMER_LEVEL, getDimmerLevel());
            root.put(KEY_DIMMER_WARM, isDimmerWarm());
            root.put(KEY_ORIENTATION_MODE, getOrientationMode());
            root.put(KEY_BRIGHTNESS_PCT, getBrightnessPct());
            root.put(KEY_GRID_STYLE, getGridStyle());
            root.put(KEY_STORAGE_MIN_MB, getStorageMinMb());
            root.put(KEY_SESSION_REMINDER_MIN, getSessionReminderMinutes());
            root.put(KEY_EAR_SAFE_PCT, getEarSafePct());
            root.put(KEY_LOUDNESS_MB, getLoudnessMb());
            root.put(KEY_MATTE_STYLE, getMatteStyle());
            root.put(KEY_BATTERY_MIN_PCT, getBatteryMinPct());
            root.put(KEY_AUTO_TRIM_MB, getAutoTrimThresholdMb());
            root.put(KEY_PINNED_DRAFTS, getString(KEY_PINNED_DRAFTS, ""));
            root.put(KEY_SCRUB_MULTIPLIER_PCT, getScrubMultiplierPct());
            root.put(KEY_COMPACT_DENSITY_PCT, getCompactDensityPct());
            root.put(KEY_THUMB_BUDGET_MB, getThumbBudgetMb());
            JSONObject feats = new JSONObject();
            for (CapCutPatchFeature f : CapCutPatchFeature.values()) {
                if (isProtectedFromProfileOrBackup(f)) {
                    continue;
                }
                feats.put(f.id, isFeatureToggledOn(f));
            }
            root.put("features", feats);
            return root.toString(2);
        } catch (Throwable ignored) {
            return "{}";
        }
    }

    public static int importBackupJson(String raw) {
        if (raw == null || raw.trim().isEmpty() || raw.length() > MAX_BACKUP_CHARS) return -1;
        try {
            JSONObject root = new JSONObject(raw.trim());
            if (!"zaxor-capcut-x0r".equals(root.optString("format", ""))) return -1;
            if (root.optInt("schema", -1) != 1) return -1;
            int updated = 0;
            Object langObj = root.opt(KEY_LANGUAGE);
            if (langObj instanceof String && AuroraI18n.isSupportedMode((String) langObj)) {
                setLanguage((String) langObj);
                updated++;
            }
            if (root.has(KEY_DIMMER_LEVEL)) { setDimmerLevel(root.optInt(KEY_DIMMER_LEVEL, 0)); updated++; }
            if (root.has(KEY_DIMMER_WARM)) { setDimmerWarm(root.optBoolean(KEY_DIMMER_WARM, false)); updated++; }
            if (root.has(KEY_ORIENTATION_MODE)) { setOrientationMode(root.optInt(KEY_ORIENTATION_MODE, 0)); updated++; }
            if (root.has(KEY_BRIGHTNESS_PCT)) { setBrightnessPct(root.optInt(KEY_BRIGHTNESS_PCT, 85)); updated++; }
            if (root.has(KEY_GRID_STYLE)) { setGridStyle(root.optInt(KEY_GRID_STYLE, 0)); updated++; }
            if (root.has(KEY_STORAGE_MIN_MB)) { setStorageMinMb(root.optInt(KEY_STORAGE_MIN_MB, 1536)); updated++; }
            if (root.has(KEY_SESSION_REMINDER_MIN)) { setSessionReminderMinutes(root.optInt(KEY_SESSION_REMINDER_MIN, 60)); updated++; }
            if (root.has(KEY_EAR_SAFE_PCT)) { setEarSafePct(root.optInt(KEY_EAR_SAFE_PCT, 75)); updated++; }
            if (root.has(KEY_LOUDNESS_MB)) { setLoudnessMb(root.optInt(KEY_LOUDNESS_MB, 300)); updated++; }
            if (root.has(KEY_MATTE_STYLE)) { setMatteStyle(root.optInt(KEY_MATTE_STYLE, 0)); updated++; }
            if (root.has(KEY_BATTERY_MIN_PCT)) { setBatteryMinPct(root.optInt(KEY_BATTERY_MIN_PCT, 15)); updated++; }
            if (root.has(KEY_AUTO_TRIM_MB)) { setAutoTrimThresholdMb(root.optInt(KEY_AUTO_TRIM_MB, 512)); updated++; }
            if (root.has(KEY_PINNED_DRAFTS)) { putString(KEY_PINNED_DRAFTS, sanitizePinnedDraftsRaw(root.optString(KEY_PINNED_DRAFTS, ""))); updated++; }
            if (root.has(KEY_SCRUB_MULTIPLIER_PCT)) { setScrubMultiplierPct(root.optInt(KEY_SCRUB_MULTIPLIER_PCT, 50)); updated++; }
            if (root.has(KEY_COMPACT_DENSITY_PCT)) { setCompactDensityPct(root.optInt(KEY_COMPACT_DENSITY_PCT, 60)); updated++; }
            if (root.has(KEY_THUMB_BUDGET_MB)) { setThumbBudgetMb(root.optInt(KEY_THUMB_BUDGET_MB, 128)); updated++; }
            JSONObject feats = root.optJSONObject("features");
            if (feats != null) {
                Iterator<String> it = feats.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    CapCutPatchFeature f = CapCutPatchFeature.byId(k);
                    Object val = feats.opt(k);
                    if (f != null && !isProtectedFromProfileOrBackup(f) && val instanceof Boolean) {
                        setFeatureToggled(f, (Boolean) val);
                        updated++;
                    }
                }
            }
            return updated;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    public static void clearForTests() {
        APPLIED_FEATURES.clear();
        PATCH_DEFAULTS.clear();
        MEM.clear();
        sharedPrefs = null;
        appContext = null;
    }

    // --- Primitive Persistence Helpers ---

    public static boolean getBoolean(String key, boolean def) {
        Object v = MEM.get(key);
        return v instanceof Boolean ? (Boolean) v : def;
    }

    public static void putBoolean(String key, boolean val) {
        MEM.put(key, val);
        if (sharedPrefs != null) sharedPrefs.edit().putBoolean(key, val).apply();
    }

    public static int getInt(String key, int def) {
        Object v = MEM.get(key);
        return v instanceof Number ? ((Number) v).intValue() : def;
    }

    public static void putInt(String key, int val) {
        MEM.put(key, val);
        if (sharedPrefs != null) sharedPrefs.edit().putInt(key, val).apply();
    }

    public static long getLong(String key, long def) {
        Object v = MEM.get(key);
        return v instanceof Number ? ((Number) v).longValue() : def;
    }

    public static void putLong(String key, long val) {
        MEM.put(key, val);
        if (sharedPrefs != null) sharedPrefs.edit().putLong(key, val).apply();
    }

    public static String getString(String key, String def) {
        Object v = MEM.get(key);
        return v instanceof String ? (String) v : def;
    }

    public static void putString(String key, String val) {
        String safe = val == null ? "" : val;
        MEM.put(key, safe);
        if (sharedPrefs != null) sharedPrefs.edit().putString(key, safe).apply();
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
