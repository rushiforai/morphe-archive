// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditSettings.java
// Java / Android API 26+ / Thread-safe preferences, AutoMod mode, Keyword Filters, Quick Profiles + Undo & Backup

package app.zaxor.extension.reddit;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class RedditSettings {

    public static final String PREFS_NAME = "zaxor_reddit_patches";
    public static final String KEY_LANGUAGE = "reddit_language";
    public static final String KEY_MASTER_PAUSE = "reddit_master_pause";
    public static final String KEY_AUTOMOD_MODE = "reddit_automod_mode"; // "collapse" | "hide" | "off"
    public static final String KEY_BLOCKED_KEYWORDS = "reddit_blocked_keywords";
    public static final String KEY_BLOCKED_SUBREDDITS = "reddit_blocked_subreddits";
    public static final String KEY_BLOCKED_AUTHORS = "reddit_blocked_authors";
    public static final String KEY_DIMMER_LEVEL = "reddit_dimmer_level";
    public static final String KEY_DIMMER_WARM = "reddit_dimmer_warm";
    public static final String KEY_KEEP_AWAKE = "reddit_keep_awake";
    public static final String KEY_MAX_REFRESH = "reddit_max_refresh";
    public static final String KEY_PILL_X = "reddit_pill_x";
    public static final String KEY_PILL_Y = "reddit_pill_y";

    private static final String KEY_UNDO_SNAPSHOT = "reddit_profile_undo_snapshot";
    private static final int MAX_JSON_CHARS = 64 * 1024;
    private static final int MAX_JSON_FEATURES = 128;

    private static final Set<String> APPLIED_FEATURES = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, String> PATCH_DEFAULTS = new ConcurrentHashMap<>();
    private static volatile SharedPreferences prefs;

    private RedditSettings() {
    }

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) APPLIED_FEATURES.add(featureId);
    }

    public static void applyPatchDefault(String keyEqValue) {
        if (keyEqValue == null) return;
        int eq = keyEqValue.indexOf('=');
        if (eq <= 0) return;
        String k = keyEqValue.substring(0, eq).trim();
        String v = keyEqValue.substring(eq + 1).trim();
        if (!k.isEmpty()) PATCH_DEFAULTS.put(k, v);
    }

    public static void init(Context context) {
        if (context == null) return;
        try {
            if (android.os.Build.VERSION.SDK_INT >= 28 && android.os.Process.isIsolated()) return;
        } catch (Throwable ignored) {
            return;
        }
        Context app = context.getApplicationContext();
        Context target = app != null ? app : context;
        if (prefs == null) {
            synchronized (RedditSettings.class) {
                if (prefs == null) {
                    try {
                        prefs = target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                    } catch (Throwable ignored) {
                    }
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

    public static boolean isApplied(RedditPatchFeature f) {
        return f != null && APPLIED_FEATURES.contains(f.featureId);
    }

    public static int getAppliedCount() {
        return APPLIED_FEATURES.size();
    }

    public static boolean isMasterPaused() {
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_MASTER_PAUSE, false);
    }

    public static void setMasterPaused(boolean paused) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_MASTER_PAUSE, paused).commit();
    }

    public static String getLanguage() {
        SharedPreferences p = prefs;
        String def = PATCH_DEFAULTS.getOrDefault(KEY_LANGUAGE, "auto");
        return p == null ? def : p.getString(KEY_LANGUAGE, def);
    }

    public static void setLanguage(String lang) {
        String clean = AuroraI18n.normalizeMode(lang);
        AuroraI18n.syncActiveLanguageMode(clean);
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_LANGUAGE, clean).commit();
    }

    public static String getAutoModMode() {
        SharedPreferences p = prefs;
        String v = p == null ? "collapse" : p.getString(KEY_AUTOMOD_MODE, "collapse");
        if ("hide".equals(v) || "off".equals(v) || "collapse".equals(v)) return v;
        return "collapse";
    }

    public static void setAutoModMode(String mode) {
        String clean = ("hide".equals(mode) || "off".equals(mode)) ? mode : "collapse";
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_AUTOMOD_MODE, clean).commit();
    }

    public static String getBlockedKeywordsCsv() {
        SharedPreferences p = prefs;
        return p == null ? "" : p.getString(KEY_BLOCKED_KEYWORDS, "");
    }

    public static void setBlockedKeywordsCsv(String csv) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_BLOCKED_KEYWORDS, sanitizeCsv(csv)).commit();
    }

    public static String getBlockedSubredditsCsv() {
        SharedPreferences p = prefs;
        return p == null ? "" : p.getString(KEY_BLOCKED_SUBREDDITS, "");
    }

    public static void setBlockedSubredditsCsv(String csv) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_BLOCKED_SUBREDDITS, sanitizeCsv(csv)).commit();
    }

    public static String getBlockedAuthorsCsv() {
        SharedPreferences p = prefs;
        return p == null ? "" : p.getString(KEY_BLOCKED_AUTHORS, "");
    }

    public static void setBlockedAuthorsCsv(String csv) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_BLOCKED_AUTHORS, sanitizeCsv(csv)).commit();
    }

    private static String sanitizeCsv(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim();
        return trimmed.length() > 4096 ? trimmed.substring(0, 4096) : trimmed;
    }

    public static List<String> parseTokens(String csv) {
        if (csv == null || csv.trim().isEmpty()) return Collections.emptyList();
        String[] parts = csv.split("[,;\\n]");
        List<String> out = new ArrayList<>();
        for (String part : parts) {
            String t = part.trim().toLowerCase(Locale.ROOT);
            if (t.startsWith("r/") || t.startsWith("u/")) t = t.substring(2).trim();
            if (!t.isEmpty() && out.size() < 200) out.add(t);
        }
        return out;
    }

    public static boolean isFeatureToggledOn(RedditPatchFeature f) {
        if (f == null) return false;
        SharedPreferences p = prefs;
        if (p == null) return f.defaultEnabled;
        return p.contains(f.prefKey) ? p.getBoolean(f.prefKey, f.defaultEnabled) : f.defaultEnabled;
    }

    public static boolean isFeatureActive(RedditPatchFeature f) {
        if (f == null || !isApplied(f)) return false;
        if (RedditLogger.isSafeModeActive() || isMasterPaused()) return false;
        return isFeatureToggledOn(f);
    }

    public static void setFeatureEnabled(RedditPatchFeature f, boolean enabled) {
        if (f == null) return;
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(f.prefKey, enabled).commit();
    }

    public static int getActiveFeatureCount() {
        int c = 0;
        for (RedditPatchFeature f : RedditPatchFeature.values()) {
            if (isFeatureActive(f)) c++;
        }
        return c;
    }

    public static int getDimmerLevel() {
        SharedPreferences p = prefs;
        int raw = p == null ? 0 : p.getInt(KEY_DIMMER_LEVEL, 0);
        return Math.max(0, Math.min(65, raw));
    }

    public static void setDimmerLevel(int level) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_DIMMER_LEVEL, Math.max(0, Math.min(65, level))).commit();
    }

    public static boolean isDimmerWarm() {
        SharedPreferences p = prefs;
        return p == null || p.getBoolean(KEY_DIMMER_WARM, true);
    }

    public static void setDimmerWarm(boolean warm) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_DIMMER_WARM, warm).commit();
    }

    public static boolean isKeepAwakeEnabled() {
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_KEEP_AWAKE, false);
    }

    public static void setKeepAwakeEnabled(boolean keep) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_KEEP_AWAKE, keep).commit();
    }

    public static boolean isMaxRefreshEnabled() {
        SharedPreferences p = prefs;
        return p == null || p.getBoolean(KEY_MAX_REFRESH, true);
    }

    public static void setMaxRefreshEnabled(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_MAX_REFRESH, enabled).commit();
    }

    public static float getPillX() {
        SharedPreferences p = prefs;
        return p == null ? -1f : p.getFloat(KEY_PILL_X, -1f);
    }

    public static float getPillY() {
        SharedPreferences p = prefs;
        return p == null ? -1f : p.getFloat(KEY_PILL_Y, -1f);
    }

    public static void setPillPosition(float x, float y) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putFloat(KEY_PILL_X, x).putFloat(KEY_PILL_Y, y).commit();
    }

    public enum QuickProfile {
        RECOMMENDED("Balanced", "Cân bằng"),
        FOCUS("Clean Reader", "Đọc sạch"),
        STEALTH("Max Privacy", "Riêng tư tối đa"),
        STOCK("Stock Safe", "Nguyên bản");

        public final String en;
        public final String vi;

        QuickProfile(String en, String vi) {
            this.en = en;
            this.vi = vi;
        }
    }

    public static void applyProfile(QuickProfile profile) {
        SharedPreferences p = prefs;
        if (p == null || profile == null) return;
        String prev = exportJson();
        SharedPreferences.Editor ed = p.edit();
        ed.putString(KEY_UNDO_SNAPSHOT, prev);
        ed.putBoolean(KEY_MASTER_PAUSE, false);
        for (RedditPatchFeature f : RedditPatchFeature.values()) {
            boolean on;
            switch (profile) {
                case RECOMMENDED:
                    on = f.defaultEnabled;
                    break;
                case FOCUS:
                    on = f.defaultEnabled
                            || f == RedditPatchFeature.HIDE_AWARDS
                            || f == RedditPatchFeature.HIDE_SHARE_COUNT
                            || f == RedditPatchFeature.HIDE_COMMUNITY_BADGES
                            || f == RedditPatchFeature.HIDE_COMMUNITY_HIGHLIGHTS
                            || f == RedditPatchFeature.DISABLE_BOTTOM_NAV_AUTOHIDE;
                    break;
                case STEALTH:
                    on = f != RedditPatchFeature.BLOCK_NSFW_CONTENT
                            && f != RedditPatchFeature.HIDE_SCORES
                            && f != RedditPatchFeature.CLONE_PACKAGE_BRANDING;
                    break;
                case STOCK:
                default:
                    on = (f == RedditPatchFeature.FLOATING_PILL_AND_DIAG);
                    break;
            }
            ed.putBoolean(f.prefKey, on);
        }
        ed.commit();
    }

    public static boolean canUndoProfile() {
        SharedPreferences p = prefs;
        return p != null && !p.getString(KEY_UNDO_SNAPSHOT, "").isEmpty();
    }

    public static boolean undoLastProfile() {
        SharedPreferences p = prefs;
        if (p == null) return false;
        String snap = p.getString(KEY_UNDO_SNAPSHOT, "");
        if (snap.isEmpty()) return false;
        boolean ok = importJson(snap);
        if (ok) p.edit().putString(KEY_UNDO_SNAPSHOT, "").commit();
        return ok;
    }

    public static String exportJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-reddit-v1");
            root.put("language", getLanguage());
            root.put("masterPause", isMasterPaused());
            root.put("autoModMode", getAutoModMode());
            root.put("blockedKeywords", getBlockedKeywordsCsv());
            root.put("blockedSubreddits", getBlockedSubredditsCsv());
            root.put("blockedAuthors", getBlockedAuthorsCsv());
            root.put("dimmerLevel", getDimmerLevel());
            root.put("dimmerWarm", isDimmerWarm());
            root.put("keepAwake", isKeepAwakeEnabled());
            root.put("maxRefresh", isMaxRefreshEnabled());
            JSONObject feats = new JSONObject();
            for (RedditPatchFeature f : RedditPatchFeature.values()) {
                feats.put(f.featureId, isFeatureToggledOn(f));
            }
            root.put("features", feats);
            return root.toString(2);
        } catch (Throwable e) {
            return "{}";
        }
    }

    public static boolean importJson(String raw) {
        SharedPreferences p = prefs;
        if (p == null || raw == null || raw.isEmpty() || raw.length() > MAX_JSON_CHARS) return false;
        try {
            JSONObject root = new JSONObject(raw);
            if (!"zaxor-reddit-v1".equals(root.optString("schema", ""))) return false;

            Set<String> allowedIds = new HashSet<>();
            Map<String, RedditPatchFeature> byId = new HashMap<>();
            for (RedditPatchFeature f : RedditPatchFeature.values()) {
                allowedIds.add(f.featureId);
                byId.put(f.featureId, f);
            }

            SharedPreferences.Editor ed = p.edit();
            if (root.has("language")) ed.putString(KEY_LANGUAGE, AuroraI18n.normalizeMode(root.optString("language", "auto")));
            if (root.has("masterPause")) ed.putBoolean(KEY_MASTER_PAUSE, root.optBoolean("masterPause", false));
            if (root.has("autoModMode")) {
                String am = root.optString("autoModMode", "collapse");
                ed.putString(KEY_AUTOMOD_MODE, ("hide".equals(am) || "off".equals(am)) ? am : "collapse");
            }
            if (root.has("blockedKeywords")) ed.putString(KEY_BLOCKED_KEYWORDS, sanitizeCsv(root.optString("blockedKeywords", "")));
            if (root.has("blockedSubreddits")) ed.putString(KEY_BLOCKED_SUBREDDITS, sanitizeCsv(root.optString("blockedSubreddits", "")));
            if (root.has("blockedAuthors")) ed.putString(KEY_BLOCKED_AUTHORS, sanitizeCsv(root.optString("blockedAuthors", "")));
            if (root.has("dimmerLevel")) ed.putInt(KEY_DIMMER_LEVEL, Math.max(0, Math.min(65, root.optInt("dimmerLevel", 0))));
            if (root.has("dimmerWarm")) ed.putBoolean(KEY_DIMMER_WARM, root.optBoolean("dimmerWarm", true));
            if (root.has("keepAwake")) ed.putBoolean(KEY_KEEP_AWAKE, root.optBoolean("keepAwake", false));
            if (root.has("maxRefresh")) ed.putBoolean(KEY_MAX_REFRESH, root.optBoolean("maxRefresh", true));

            JSONObject feats = root.optJSONObject("features");
            if (feats != null) {
                int count = 0;
                Iterator<String> it = feats.keys();
                while (it.hasNext() && count < MAX_JSON_FEATURES) {
                    String id = it.next();
                    if (!allowedIds.contains(id)) continue;
                    RedditPatchFeature f = byId.get(id);
                    if (f != null) {
                        ed.putBoolean(f.prefKey, feats.optBoolean(id, f.defaultEnabled));
                        count++;
                    }
                }
            }
            return ed.commit();
        } catch (Throwable ignored) {
            return false;
        }
    }
}
