package cv.nguoiquanli.nqlpatches.extension.soundcloud.lyrics;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class LyricsCache {

    private static final String DATA_PREFS = "morphe_sc_lyrics_data";
    private static final String SETTINGS_PREFS = "morphe_sc_lyrics_prefs";
    private static final String KEY_LYRICS_PREFIX = "lyr_";
    private static final String KEY_RO_PREFIX = "ro_";
    private static final String KEY_OFFSET_PREFIX = "offset_";
    private static final String KEY_SPEED_SYNC_PREFIX = "spdsync_";
    private static final String KEY_SCROLL_SEEK = "scroll_seek_enabled";

    private static final Map<String, LyricsModels.LyricsData> MEM_CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, LyricsModels.LyricsData>(48, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, LyricsModels.LyricsData> eldest) {
                    return size() > 64;
                }
            });

    private static final Map<String, List<String>> ROMANIZED_MEM = Collections.synchronizedMap(
            new LinkedHashMap<String, List<String>>(32, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, List<String>> eldest) {
                    return size() > 48;
                }
            });

    public static LyricsModels.LyricsData get(Context ctx, String cacheKey) {
        if (cacheKey == null || cacheKey.isEmpty()) return null;
        LyricsModels.LyricsData mem = MEM_CACHE.get(cacheKey);
        if (mem != null) return mem;
        if (ctx == null) return null;

        String raw = dataPrefs(ctx).getString(KEY_LYRICS_PREFIX + sha256(cacheKey), null);
        if (raw == null || raw.isEmpty()) return null;
        try {
            JSONObject obj = new JSONObject(raw);
            if (obj.optBoolean("notFound", false)) {
                LyricsModels.LyricsData nf = LyricsModels.LyricsData.notFoundMarker(
                        obj.optString("title", ""), obj.optString("artist", ""));
                MEM_CACHE.put(cacheKey, nf);
                return nf;
            }
            List<LyricsModels.Line> lines = new ArrayList<>();
            JSONArray arr = obj.optJSONArray("synced");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject item = arr.optJSONObject(i);
                    if (item != null) {
                        lines.add(new LyricsModels.Line(item.optLong("t", 0L), item.optString("s", "")));
                    }
                }
            }
            LyricsModels.LyricsData data = new LyricsModels.LyricsData(
                    lines,
                    obj.optString("plain", ""),
                    obj.optString("title", ""),
                    obj.optString("artist", ""),
                    obj.optString("source", "Cache"),
                    false,
                    obj.optLong("origDur", 0L));
            if (!data.hasContent()) return null;
            MEM_CACHE.put(cacheKey, data);
            return data;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void put(Context ctx, String cacheKey, LyricsModels.LyricsData data) {
        if (cacheKey == null || cacheKey.isEmpty() || data == null) return;
        if (!data.notFound && !data.hasContent()) return;

        MEM_CACHE.put(cacheKey, data);
        if (ctx == null) return;
        try {
            JSONObject obj = new JSONObject();
            obj.put("notFound", data.notFound);
            obj.put("title", data.matchedTitle);
            obj.put("artist", data.matchedArtist);
            obj.put("source", data.sourceLabel);
            obj.put("plain", data.plainLyrics);
            obj.put("origDur", data.originalDurationMs);
            JSONArray arr = new JSONArray();
            for (LyricsModels.Line ln : data.syncedLines) {
                JSONObject item = new JSONObject();
                item.put("t", ln.timeMs);
                item.put("s", ln.text);
                arr.put(item);
            }
            obj.put("synced", arr);

            String hash = sha256(cacheKey);
            SharedPreferences.Editor ed = dataPrefs(ctx).edit().putString(KEY_LYRICS_PREFIX + hash, obj.toString());
            ROMANIZED_MEM.remove(cacheKey);
            ed.remove(KEY_RO_PREFIX + hash);
            ed.apply();
        } catch (Throwable ignored) {
        }
    }

    public static void clearLyricsEntry(Context ctx, String cacheKey) {
        if (cacheKey == null || cacheKey.isEmpty()) return;
        MEM_CACHE.remove(cacheKey);
        ROMANIZED_MEM.remove(cacheKey);
        if (ctx != null) {
            String hash = sha256(cacheKey);
            dataPrefs(ctx).edit()
                    .remove(KEY_LYRICS_PREFIX + hash)
                    .remove(KEY_RO_PREFIX + hash)
                    .apply();
        }
    }

    public static List<String> getRomanized(Context ctx, String cacheKey, int expectedSize) {
        if (cacheKey == null || cacheKey.isEmpty()) return null;
        List<String> mem = ROMANIZED_MEM.get(cacheKey);
        if (mem != null && (expectedSize <= 0 || mem.size() == expectedSize)) return mem;
        if (ctx == null) return null;

        String raw = dataPrefs(ctx).getString(KEY_RO_PREFIX + sha256(cacheKey), null);
        if (raw == null || raw.isEmpty()) return null;
        try {
            JSONArray arr = new JSONArray(raw);
            if (expectedSize > 0 && arr.length() != expectedSize) return null;
            List<String> list = new ArrayList<>(arr.length());
            for (int i = 0; i < arr.length(); i++) {
                list.add(arr.optString(i, ""));
            }
            if (list.isEmpty()) return null;
            ROMANIZED_MEM.put(cacheKey, list);
            return list;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void putRomanized(Context ctx, String cacheKey, List<String> lines) {
        if (cacheKey == null || cacheKey.isEmpty() || lines == null || lines.isEmpty()) return;
        List<String> copy = Collections.unmodifiableList(new ArrayList<>(lines));
        ROMANIZED_MEM.put(cacheKey, copy);
        if (ctx == null) return;
        try {
            JSONArray arr = new JSONArray();
            for (String s : copy) arr.put(s == null ? "" : s);
            dataPrefs(ctx).edit().putString(KEY_RO_PREFIX + sha256(cacheKey), arr.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    public static int getOffsetMs(Context ctx, String cacheKey) {
        if (ctx == null || cacheKey == null || cacheKey.isEmpty()) return 0;
        return settingsPrefs(ctx).getInt(KEY_OFFSET_PREFIX + sha256(cacheKey), 0);
    }

    public static void setOffsetMs(Context ctx, String cacheKey, int offsetMs) {
        if (ctx == null || cacheKey == null || cacheKey.isEmpty()) return;
        int clamped = Math.max(-15000, Math.min(15000, offsetMs));
        settingsPrefs(ctx).edit().putInt(KEY_OFFSET_PREFIX + sha256(cacheKey), clamped).apply();
    }

    /** Returns null for auto-detect by title, Boolean.TRUE/FALSE if overridden by user in editor. */
    public static Boolean getSpeedSyncOverride(Context ctx, String cacheKey) {
        if (ctx == null || cacheKey == null || cacheKey.isEmpty()) return null;
        int val = settingsPrefs(ctx).getInt(KEY_SPEED_SYNC_PREFIX + sha256(cacheKey), -1);
        if (val == 1) return Boolean.TRUE;
        if (val == 0) return Boolean.FALSE;
        return null;
    }

    public static void setSpeedSyncOverride(Context ctx, String cacheKey, boolean enabled) {
        if (ctx == null || cacheKey == null || cacheKey.isEmpty()) return;
        settingsPrefs(ctx).edit().putInt(KEY_SPEED_SYNC_PREFIX + sha256(cacheKey), enabled ? 1 : 0).apply();
    }

    public static boolean isScrollSeekEnabled(Context ctx) {
        return ctx != null && settingsPrefs(ctx).getBoolean(KEY_SCROLL_SEEK, false);
    }

    public static void setScrollSeekEnabled(Context ctx, boolean enabled) {
        if (ctx != null) settingsPrefs(ctx).edit().putBoolean(KEY_SCROLL_SEEK, enabled).apply();
    }

    private static SharedPreferences dataPrefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(DATA_PREFS, Context.MODE_PRIVATE);
    }

    private static SharedPreferences settingsPrefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE);
    }

    private static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16));
                sb.append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (Throwable t) {
            return Integer.toHexString(input.hashCode());
        }
    }

    private LyricsCache() {}
}
