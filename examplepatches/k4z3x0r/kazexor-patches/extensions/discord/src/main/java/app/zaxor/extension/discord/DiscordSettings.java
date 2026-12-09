// extensions/discord/src/main/java/app/zaxor/extension/discord/DiscordSettings.java
// Java / Android API 26+ / Thread-safe Discord X0R settings, 0-register metadata anchor, positive JSON backup & JS bridge

package app.zaxor.extension.discord;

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
public final class DiscordSettings {

    public static final String PREFS_NAME = "zaxor_discord_x0r_prefs";
    public static final String KEY_LANGUAGE = "discord_language";
    public static final String KEY_MASTER_PAUSE = "discord_master_pause";
    public static final String KEY_DIMMER_INTENSITY_PCT = "discord_dimmer_intensity_pct";
    public static final String KEY_DIMMER_WARM = "discord_dimmer_warm";
    public static final String KEY_DIMMER_AUTO_NIGHT = "discord_dimmer_auto_night";
    public static final String KEY_ANIM_SPEED_PCT = "discord_anim_speed_pct";
    public static final String KEY_PILL_X = "discord_pill_x";
    public static final String KEY_PILL_Y = "discord_pill_y";
    public static final String KEY_LOCK_TIMEOUT_SEC = "discord_lock_timeout_sec";
    public static final String KEY_RECENTS_WITH_LOCK = "discord_recents_with_lock";
    public static final String KEY_PIN_HASH = "discord_pin_hash";
    public static final String KEY_PIN_FAIL_COUNT = "discord_pin_fail_count";
    public static final String KEY_PIN_LOCKOUT_UNTIL = "discord_pin_lockout_until";
    public static final String KEY_PIN_LOCKOUT_BOOT = "discord_pin_lockout_boot";
    public static final String KEY_PIN_LOCKOUT_WALL_MS = "discord_pin_lockout_wall_ms";
    public static final String KEY_PIN_LOCKOUT_DUR_MS = "discord_pin_lockout_dur_ms";
    public static final String KEY_KEYWORD_FILTERS = "discord_keyword_filters";
    public static final String KEY_WORD_MUTE_MODE = "discord_word_mute_mode";
    public static final String KEY_WORD_MUTE_MAX_CHARS = "discord_word_mute_max_chars";
    public static final String KEY_WORD_MUTE_MAX_LINES = "discord_word_mute_max_lines";

    private static final Set<String> NON_EXPORTABLE_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            KEY_MASTER_PAUSE,
            KEY_LOCK_TIMEOUT_SEC,
            KEY_RECENTS_WITH_LOCK,
            KEY_PIN_HASH,
            KEY_PIN_FAIL_COUNT,
            KEY_PIN_LOCKOUT_UNTIL,
            KEY_PIN_LOCKOUT_BOOT,
            KEY_PIN_LOCKOUT_WALL_MS,
            KEY_PIN_LOCKOUT_DUR_MS,
            "feat_" + DiscordPatchFeature.BIOMETRIC_APP_LOCK.id,
            "feat_" + DiscordPatchFeature.PRIVACY_RECENTS_SHIELD.id
    )));

    private static final Set<String> EXPORTABLE_BOOL_KEYS;
    private static final Set<String> EXPORTABLE_INT_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            KEY_DIMMER_INTENSITY_PCT,
            KEY_ANIM_SPEED_PCT,
            KEY_PILL_X,
            KEY_PILL_Y,
            KEY_WORD_MUTE_MAX_CHARS,
            KEY_WORD_MUTE_MAX_LINES
    )));
    private static final Set<String> EXPORTABLE_STRING_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            KEY_LANGUAGE,
            KEY_KEYWORD_FILTERS,
            KEY_WORD_MUTE_MODE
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
        for (DiscordPatchFeature f : DiscordPatchFeature.values()) {
            String k = "feat_" + f.id;
            if (!NON_EXPORTABLE_KEYS.contains(k)) bools.add(k);
        }
        EXPORTABLE_BOOL_KEYS = Collections.unmodifiableSet(bools);
        registerBuildMetadata();
    }

    private DiscordSettings() {
    }

    /**
     * Patch-time anchor populated by DiscordHookEngine so target MainApplication.onCreate()
     * needs zero local registers.
     */
    public static void registerBuildMetadata() {
        String k = buildMetadataAnchorKey;
        String v = buildMetadataAnchorValue;
        if (k != null && v != null) {
            setBuildDefault(k, v);
        }
    }

    private static volatile Context appContext;

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        if (prefs != null) return;
        try {
            prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
        }
    }

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            APPLIED_FEATURES.add(featureId);
        }
    }

    public static void setBuildDefault(String key, String value) {
        if (key != null && value != null) {
            BUILD_DEFAULTS.put(key, value);
        }
    }

    public static boolean isApplied(DiscordPatchFeature feature) {
        return feature != null && APPLIED_FEATURES.contains(feature.id);
    }

    public static int getAppliedCount() {
        return APPLIED_FEATURES.size();
    }

    public static int getEnabledAppliedCount() {
        int count = 0;
        for (DiscordPatchFeature f : DiscordPatchFeature.values()) {
            if (isApplied(f) && isFeatureToggledOn(f)) count++;
        }
        return count;
    }

    public static boolean isFeatureToggledOn(DiscordPatchFeature feature) {
        if (feature == null) return false;
        SharedPreferences sp = prefs;
        String key = "feat_" + feature.id;
        if (sp != null && sp.contains(key)) {
            return sp.getBoolean(key, feature.defaultEnabled);
        }
        String bd = BUILD_DEFAULTS.get(key);
        if (bd != null) return "true".equalsIgnoreCase(bd);
        return feature.defaultEnabled;
    }

    public static void setFeatureToggledOn(DiscordPatchFeature feature, boolean enabled) {
        if (feature == null) return;
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean("feat_" + feature.id, enabled).apply();
        }
    }

    public static boolean isFeatureActive(DiscordPatchFeature feature) {
        if (feature == null || !isApplied(feature)) return false;
        boolean securityExempt = feature == DiscordPatchFeature.BIOMETRIC_APP_LOCK
                || feature == DiscordPatchFeature.PRIVACY_RECENTS_SHIELD;
        if (!securityExempt && (isMasterPaused() || DiscordLogger.isSafeModeActive())) {
            return false;
        }
        return isFeatureToggledOn(feature);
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
        if (sp != null && sp.contains(KEY_LANGUAGE)) {
            return sp.getString(KEY_LANGUAGE, "auto");
        }
        String bd = BUILD_DEFAULTS.get(KEY_LANGUAGE);
        return bd != null ? bd : "auto";
    }

    public static void setLanguage(String lang) {
        if (lang == null || lang.trim().isEmpty()) return;
        String trimmed = lang.trim();
        String safe = "auto".equalsIgnoreCase(trimmed)
                ? app.zaxor.aurora.AuroraI18n.LANG_AUTO
                : app.zaxor.aurora.AuroraGlobalStrings.canonicalize(trimmed);
        if (safe == null) return;
        app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(safe);
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putString(KEY_LANGUAGE, safe).apply();
    }

    public static int getDimmerIntensityPct() {
        SharedPreferences sp = prefs;
        return clamp(sp != null ? sp.getInt(KEY_DIMMER_INTENSITY_PCT, 26) : 26, 0, 65);
    }

    public static void setDimmerIntensityPct(int pct) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putInt(KEY_DIMMER_INTENSITY_PCT, clamp(pct, 0, 65)).apply();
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

    public static int getAnimSpeedPct() {
        SharedPreferences sp = prefs;
        return clamp(sp != null ? sp.getInt(KEY_ANIM_SPEED_PCT, 50) : 50, 10, 150);
    }

    public static void setAnimSpeedPct(int pct) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putInt(KEY_ANIM_SPEED_PCT, clamp(pct, 10, 150)).apply();
    }

    public static int getPillX(int fallback) {
        SharedPreferences sp = prefs;
        return sp != null ? sp.getInt(KEY_PILL_X, fallback) : fallback;
    }

    public static int getPillY(int fallback) {
        SharedPreferences sp = prefs;
        return sp != null ? sp.getInt(KEY_PILL_Y, fallback) : fallback;
    }

    public static void setPillPosition(int x, int y) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putInt(KEY_PILL_X, clamp(x, 0, 10000)).putInt(KEY_PILL_Y, clamp(y, 0, 10000)).apply();
    }

    public static int getLockTimeoutSeconds() {
        SharedPreferences sp = prefs;
        return sp != null ? sp.getInt(KEY_LOCK_TIMEOUT_SEC, 0) : 0;
    }

    public static void setLockTimeoutSeconds(int sec) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putInt(KEY_LOCK_TIMEOUT_SEC, clamp(sec, 0, 3600)).apply();
    }

    public static boolean isRecentsShieldWithLockEnabled() {
        SharedPreferences sp = prefs;
        return sp == null || sp.getBoolean(KEY_RECENTS_WITH_LOCK, true);
    }

    public static void setRecentsShieldWithLockEnabled(boolean enabled) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putBoolean(KEY_RECENTS_WITH_LOCK, enabled).apply();
    }

    public static String getKeywordFilters() {
        SharedPreferences sp = prefs;
        return sp != null ? sp.getString(KEY_KEYWORD_FILTERS, "") : "";
    }

    public static void setKeywordFilters(String csv) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putString(KEY_KEYWORD_FILTERS, csv != null ? csv.trim() : "").apply();
    }

    public static String getWordMuteMode() {
        SharedPreferences sp = prefs;
        String raw = sp != null ? sp.getString(KEY_WORD_MUTE_MODE, "collapse") : "collapse";
        return "hide".equalsIgnoreCase(raw) ? "hide" : "collapse";
    }

    public static void setWordMuteMode(String mode) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putString(KEY_WORD_MUTE_MODE, "hide".equalsIgnoreCase(mode) ? "hide" : "collapse").apply();
    }

    public static int getWordMuteMaxChars() {
        SharedPreferences sp = prefs;
        return sp != null ? clamp(sp.getInt(KEY_WORD_MUTE_MAX_CHARS, 1800), 0, 8000) : 1800;
    }

    public static void setWordMuteMaxChars(int maxChars) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putInt(KEY_WORD_MUTE_MAX_CHARS, clamp(maxChars, 0, 8000)).apply();
    }

    public static int getWordMuteMaxLines() {
        SharedPreferences sp = prefs;
        return sp != null ? clamp(sp.getInt(KEY_WORD_MUTE_MAX_LINES, 25), 0, 200) : 25;
    }

    public static void setWordMuteMaxLines(int maxLines) {
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putInt(KEY_WORD_MUTE_MAX_LINES, clamp(maxLines, 0, 200)).apply();
    }

    public static SharedPreferences rawPrefs() {
        return prefs;
    }

    /** Live JSON snapshot consumed by the Hermes HBC98 JS runtime via FileModule bridge. */
    public static String buildJsConfigJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("version", BuildConfig.BUNDLE_VERSION);
            root.put("paused", isMasterPaused() || DiscordLogger.isSafeModeActive());
            root.put("keywords", getKeywordFilters());
            root.put("wordMuteRules", getKeywordFilters());
            root.put("wordMuteMode", getWordMuteMode());
            root.put("wordMuteMaxChars", getWordMuteMaxChars());
            root.put("wordMuteMaxLines", getWordMuteMaxLines());
            root.put("animSpeedPct", getAnimSpeedPct());
            root.put("metered", DiscordNativeWaveO.isNetworkMetered(null));
            root.put("batteryPct", DiscordNativeWaveO.getBatteryPercent(null));
            root.put("thermalStatus", DiscordNativeWaveO.getThermalStatus(null));
            root.put("powerSave", DiscordNativeWaveO.isPowerSaveMode(null));
            root.put("btAudio", DiscordNativeWaveO.describeActiveAudioOutput(null));
            root.put("voiceMutedByKey", DiscordNativeWaveO.isVoiceMutedByKey());
            JSONObject feats = new JSONObject();
            for (DiscordPatchFeature f : DiscordPatchFeature.values()) {
                if (f == DiscordPatchFeature.BIOMETRIC_APP_LOCK || f == DiscordPatchFeature.PRIVACY_RECENTS_SHIELD) {
                    continue;
                }
                feats.put(f.id, isFeatureActive(f));
            }
            root.put("features", feats);
            return root.toString();
        } catch (Throwable e) {
            return "{\"paused\":false,\"features\":{}}";
        }
    }

    // ---- Quick Profiles + Undo (never touches security/AppLock keys) ----

    public static void applyQuickProfile(String profileId) {
        SharedPreferences sp = prefs;
        if (sp == null) return;
        Map<String, Object> snap = new HashMap<>();
        for (DiscordPatchFeature f : DiscordPatchFeature.values()) {
            if (NON_EXPORTABLE_KEYS.contains("feat_" + f.id)) continue;
            snap.put(f.id, isFeatureToggledOn(f));
        }
        lastProfileUndoSnapshot = snap;

        SharedPreferences.Editor ed = sp.edit();
        for (DiscordPatchFeature f : DiscordPatchFeature.values()) {
            String k = "feat_" + f.id;
            if (NON_EXPORTABLE_KEYS.contains(k)) continue;
            boolean on;
            if ("privacy_max".equals(profileId)) {
                on = f.section == DiscordPatchFeature.Section.PRIVACY
                        || f == DiscordPatchFeature.HIDE_NITRO_UPSELLS
                        || f == DiscordPatchFeature.HIDE_GIFT_BUTTON
                        || f == DiscordPatchFeature.HIDE_QUEST_BANNER
                        || f == DiscordPatchFeature.HIDE_BLOCKED_MESSAGES
                        || f == DiscordPatchFeature.SEND_SAFETY_GUARD
                        || f == DiscordPatchFeature.PIN_BUILTIN_BUNDLE
                        || f == DiscordPatchFeature.CRASH_GUARD_CLEANER;
            } else if ("clean_amoled".equals(profileId)) {
                on = f.section == DiscordPatchFeature.Section.CLEAN_UI
                        || f == DiscordPatchFeature.AMOLED_DARK_THEME
                        || f == DiscordPatchFeature.HIGH_REFRESH_RATE
                        || f == DiscordPatchFeature.PAUSE_GIF_PICKER
                        || f == DiscordPatchFeature.FULL_RES_IMAGES
                        || f == DiscordPatchFeature.ANIMATION_SPEED_BOOST
                        || f == DiscordPatchFeature.PIN_BUILTIN_BUNDLE;
            } else if ("power_chat".equals(profileId)) {
                on = f.section == DiscordPatchFeature.Section.CHAT
                        || f.section == DiscordPatchFeature.Section.VOICE_MEDIA
                        || f == DiscordPatchFeature.CLEAN_TRACKING_LINKS
                        || f == DiscordPatchFeature.REVEAL_MASKED_LINKS
                        || f == DiscordPatchFeature.HIDE_NITRO_UPSELLS
                        || f == DiscordPatchFeature.PIN_BUILTIN_BUNDLE;
            } else {
                on = f.defaultEnabled;
            }
            ed.putBoolean(k, on);
        }
        ed.apply();
    }

    public static boolean canUndoQuickProfile() {
        return lastProfileUndoSnapshot != null && !lastProfileUndoSnapshot.isEmpty();
    }

    public static boolean undoQuickProfile() {
        SharedPreferences sp = prefs;
        Map<String, Object> snap = lastProfileUndoSnapshot;
        if (sp == null || snap == null || snap.isEmpty()) return false;
        SharedPreferences.Editor ed = sp.edit();
        for (Map.Entry<String, Object> e : snap.entrySet()) {
            String k = "feat_" + e.getKey();
            if (!NON_EXPORTABLE_KEYS.contains(k) && e.getValue() instanceof Boolean) {
                ed.putBoolean(k, (Boolean) e.getValue());
            }
        }
        ed.apply();
        lastProfileUndoSnapshot = null;
        return true;
    }

    public static void resetNonSecurityDefaults() {
        SharedPreferences sp = prefs;
        if (sp == null) return;
        SharedPreferences.Editor ed = sp.edit();
        for (DiscordPatchFeature f : DiscordPatchFeature.values()) {
            String k = "feat_" + f.id;
            if (!NON_EXPORTABLE_KEYS.contains(k)) ed.remove(k);
        }
        ed.remove(KEY_DIMMER_INTENSITY_PCT)
                .remove(KEY_DIMMER_WARM)
                .remove(KEY_DIMMER_AUTO_NIGHT)
                .remove(KEY_ANIM_SPEED_PCT)
                .remove(KEY_KEYWORD_FILTERS)
                .apply();
        lastProfileUndoSnapshot = null;
    }

    // ---- Strict Positive Typed JSON Backup Allowlist ----

    public static String exportJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "kazexor-discord-x0r-v1");
            root.put("bundle_version", BuildConfig.BUNDLE_VERSION);
            JSONObject bools = new JSONObject();
            bools.put(KEY_DIMMER_WARM, isDimmerWarm());
            bools.put(KEY_DIMMER_AUTO_NIGHT, isDimmerAutoNight());
            for (DiscordPatchFeature f : DiscordPatchFeature.values()) {
                String k = "feat_" + f.id;
                if (EXPORTABLE_BOOL_KEYS.contains(k) && !NON_EXPORTABLE_KEYS.contains(k)) {
                    bools.put(k, isFeatureToggledOn(f));
                }
            }
            JSONObject ints = new JSONObject();
            ints.put(KEY_DIMMER_INTENSITY_PCT, getDimmerIntensityPct());
            ints.put(KEY_ANIM_SPEED_PCT, getAnimSpeedPct());
            JSONObject strings = new JSONObject();
            strings.put(KEY_LANGUAGE, getLanguage());
            strings.put(KEY_KEYWORD_FILTERS, getKeywordFilters());

            root.put("booleans", bools);
            root.put("integers", ints);
            root.put("strings", strings);
            return root.toString(2);
        } catch (Throwable e) {
            DiscordLogger.error("JSON export failed", e);
            return "{}";
        }
    }

    public static boolean importJson(String json) {
        SharedPreferences sp = prefs;
        if (sp == null || json == null || json.length() > 65536) return false;
        try {
            JSONObject root = new JSONObject(json);
            if (!"kazexor-discord-x0r-v1".equals(root.optString("schema", ""))) return false;
            SharedPreferences.Editor ed = sp.edit();
            JSONObject bools = root.optJSONObject("booleans");
            if (bools != null) {
                Iterator<String> it = bools.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    if (EXPORTABLE_BOOL_KEYS.contains(k) && !NON_EXPORTABLE_KEYS.contains(k)) {
                        Object v = bools.opt(k);
                        if (v instanceof Boolean) ed.putBoolean(k, (Boolean) v);
                    }
                }
            }
            JSONObject ints = root.optJSONObject("integers");
            if (ints != null) {
                Iterator<String> it = ints.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    if (EXPORTABLE_INT_KEYS.contains(k) && !NON_EXPORTABLE_KEYS.contains(k)) {
                        Object v = ints.opt(k);
                        if (v instanceof Integer || v instanceof Long) {
                            int n = (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, ((Number) v).longValue()));
                            if (KEY_DIMMER_INTENSITY_PCT.equals(k)) n = clamp(n, 0, 65);
                            else if (KEY_ANIM_SPEED_PCT.equals(k)) n = clamp(n, 10, 150);
                            else if (KEY_PILL_X.equals(k) || KEY_PILL_Y.equals(k)) n = clamp(n, 0, 10000);
                            ed.putInt(k, n);
                        }
                    }
                }
            }
            JSONObject strings = root.optJSONObject("strings");
            if (strings != null) {
                Iterator<String> it = strings.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    if (EXPORTABLE_STRING_KEYS.contains(k) && !NON_EXPORTABLE_KEYS.contains(k)) {
                        Object v = strings.opt(k);
                        if (v instanceof String) {
                            String sv = (String) v;
                            if (KEY_LANGUAGE.equals(k)) {
                                if (app.zaxor.aurora.AuroraI18n.isSupportedMode(sv)) {
                                    String nl = app.zaxor.aurora.AuroraI18n.normalizeMode(sv);
                                    ed.putString(k, nl);
                                    app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(nl);
                                    if (appContext != null) {
                                        app.zaxor.aurora.AuroraConfig.setLanguageMode(appContext, nl);
                                    }
                                }
                            } else if (KEY_KEYWORD_FILTERS.equals(k) && sv.length() <= 1024) {
                                ed.putString(k, sv.trim());
                            }
                        }
                    }
                }
            }
            ed.apply();
            return true;
        } catch (Throwable e) {
            DiscordLogger.error("JSON import failed", e);
            return false;
        }
    }

    public static void resetForTesting(SharedPreferences mockPrefs) {
        prefs = mockPrefs;
        APPLIED_FEATURES.clear();
        BUILD_DEFAULTS.clear();
        lastProfileUndoSnapshot = null;
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
