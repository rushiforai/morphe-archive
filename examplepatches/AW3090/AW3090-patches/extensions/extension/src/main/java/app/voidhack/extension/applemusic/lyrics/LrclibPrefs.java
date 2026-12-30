package app.voidhack.extension.applemusic.lyrics;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

final class LrclibPrefs {
    private static final String TAG = "AppleMusicLrclib";
    private static final String PREFS_NAME = "voidhack_lrclib_lyrics";

    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_LRCLIB_ENABLED = "lrclib_enabled";
    private static final String KEY_LOCAL_ENABLED = "local_lrc_enabled";
    private static final String KEY_FALLBACK_MODE = "fallback_mode";
    private static final String KEY_WORD_SYNC = "word_sync";
    private static final String KEY_ROMANIZATION = "romanization";
    private static final String KEY_ALLOW_PLAIN = "allow_plain";
    private static final String KEY_SEARCH_FALLBACK = "search_fallback";
    private static final String KEY_DEFAULT_OFFSET_MS = "default_offset_ms";
    private static final String KEY_SHOW_BUTTON_BADGE = "show_button_badge";
    private static final String KEY_SHOW_LYRICS_PILL = "show_lyrics_pill";
    private static final String KEY_PREDETERMINED_ONLY = "predetermined_tracks_only";
    private static final String KEY_RECENT_TRACKS = "recent_tracks_json";
    private static final int MAX_RECENT_TRACKS = 40;
    private static String lastRecordedRecentTrackKey;
    private static final String KEY_OVERRIDES = "overrides_json";
    private static final String KEY_LOCAL_FOLDER_URI = "local_lrc_folder_uri";
    private static final String KEY_LOCAL_FOLDER_LABEL = "local_lrc_folder_label";
    private static final String KEY_LOCAL_FOLDER_COUNT = "local_lrc_folder_count";
    private static final String KEY_LOCAL_PRIORITY = "local_lrc_priority";

    private static final long CACHE_HIT_TTL_MS = 7L * 24L * 60L * 60L * 1000L;
    private static final long CACHE_MISS_TTL_MS = 6L * 60L * 60L * 1000L;
    private static final long ID_CACHE_TTL_MS = 30L * 24L * 60L * 60L * 1000L;
    static final int MIN_OFFSET_MS = -10000;
    static final int MAX_OFFSET_MS = 10000;

    static final class CacheLookup {
        final boolean found;
        final boolean hit;
        final LrclibModels.LyricsRecord record;

        CacheLookup(boolean found, boolean hit, LrclibModels.LyricsRecord record) {
            this.found = found;
            this.hit = hit;
            this.record = record;
        }

        static CacheLookup absent() {
            return new CacheLookup(false, false, null);
        }
    }

    private LrclibPrefs() {}

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    static boolean isPredeterminedTracksOnly(Context ctx) {
        return prefs(ctx).getBoolean(KEY_PREDETERMINED_ONLY, false);
    }

    static void setPredeterminedTracksOnly(Context ctx, boolean enabled) {
        synchronized (LrclibPrefs.class) {
            prefs(ctx).edit().putBoolean(KEY_PREDETERMINED_ONLY, enabled).apply();
        }
        LrclibController.onProviderSettingChanged(ctx);
    }

    static String metadataTrackKey(String title, String artist) {
        return LrclibMatcher.metadataTrackKey(title, artist);
    }

    static LrclibModels.TrackOverride findOverride(Context ctx, LrclibModels.TrackQuery query) {
        return LrclibMatcher.findOverride(loadAllOverrides(ctx), query);
    }

    static ExternalLyricsPolicy.Scope playbackScope(Context ctx, boolean localEnabled, boolean lrclibEnabled,
            boolean folderConfigured, LrclibModels.TrackOverride ov) {
        if (!isPredeterminedTracksOnly(ctx)) return ExternalLyricsPolicy.Scope.ALL_TRACKS;
        return isPredeterminedTrackEligible(ctx, localEnabled, lrclibEnabled, folderConfigured, ov)
                ? ExternalLyricsPolicy.Scope.PREDETERMINED : ExternalLyricsPolicy.Scope.NATIVE_ONLY;
    }

    static boolean isPredeterminedTrackEligible(Context ctx, boolean localEnabled, boolean lrclibEnabled,
            boolean folderConfigured, LrclibModels.TrackOverride ov) {
        return ov != null && ExternalLyricsPolicy.isPredeterminedTrackEligible(
                localEnabled, lrclibEnabled, folderConfigured, ov.mode, ov.lrclibId,
                localEnabled && ov.mode == LrclibModels.OverrideMode.FORCE_LOCAL_LRC
                        && LocalLrcStore.hasTrackLrc(ctx, ov.trackKey));
    }

    private static JSONArray recentTracks(Context ctx) {
        try {
            return new JSONArray(prefs(ctx).getString(KEY_RECENT_TRACKS, "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    static synchronized void recordRecentTrack(Context ctx, LrclibModels.TrackQuery query) {
        if (query == null || query.title.isEmpty() || query.trackKey.isEmpty()
                || query.trackKey.equals(lastRecordedRecentTrackKey)) return;
        JSONArray history = recentTracks(ctx);
        JSONArray updated = new JSONArray();
        try {
            updated.put(new JSONObject().put("trackKey", query.trackKey).put("assignmentKey", query.assignmentKey)
                    .put("adamId", query.adamId)
                    .put("title", query.title).put("artist", query.artist).put("album", query.album)
                    .put("durationSec", query.durationSec).put("seenAt", System.currentTimeMillis()));
        } catch (JSONException e) {
            return;
        }
        for (int i = 0; i < history.length() && updated.length() < MAX_RECENT_TRACKS; i++) {
            JSONObject item = history.optJSONObject(i);
            if (item != null && !query.trackKey.equals(item.optString("trackKey"))) updated.put(item);
        }
        prefs(ctx).edit().putString(KEY_RECENT_TRACKS, updated.toString()).apply();
        lastRecordedRecentTrackKey = query.trackKey;
    }

    static List<LrclibModels.TrackQuery> listRecentTracks(Context ctx) {
        JSONArray history = recentTracks(ctx);
        List<LrclibModels.TrackQuery> tracks = new ArrayList<>();
        for (int i = 0; i < history.length(); i++) {
            JSONObject item = history.optJSONObject(i);
            if (item != null && !item.optString("trackKey").isEmpty()) {
                tracks.add(new LrclibModels.TrackQuery(item.optString("trackKey"), item.optLong("adamId"),
                        0L, item.optString("title"), item.optString("artist"), item.optString("album"),
                        item.optInt("durationSec"), false, false, false,
                        item.optString("assignmentKey", item.optString("trackKey"))));
            }
        }
        return tracks;
    }

    static boolean isLrclibEnabled(Context context) {
        if (!LyricsFeatures.lrclib() || context == null) return false;
        SharedPreferences sp = prefs(context);
        if (sp.contains(KEY_LRCLIB_ENABLED)) {
            return sp.getBoolean(KEY_LRCLIB_ENABLED, true);
        }
        return sp.getBoolean(KEY_ENABLED, true);
    }

    static synchronized void setLrclibEnabled(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_LRCLIB_ENABLED, value).apply();
    }

    static boolean isLocalLrcEnabled(Context context) {
        if (!LyricsFeatures.localLyrics() || context == null) return false;
        SharedPreferences sp = prefs(context);
        if (sp.contains(KEY_LOCAL_ENABLED)) {
            return sp.getBoolean(KEY_LOCAL_ENABLED, true);
        }
        return sp.getBoolean(KEY_ENABLED, true);
    }

    static synchronized void setLocalLrcEnabled(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_LOCAL_ENABLED, value).apply();
    }

    static boolean isAnyExternalEnabled(Context context) {
        return isLrclibEnabled(context) || isLocalLrcEnabled(context);
    }

    static LrclibModels.FallbackMode getFallbackMode(Context context) {
        return LrclibModels.FallbackMode.fromName(
                prefs(context).getString(KEY_FALLBACK_MODE, LrclibModels.FallbackMode.MISSING_AND_UNSYNCED.name()));
    }

    static void setFallbackMode(Context context, LrclibModels.FallbackMode mode) {
        prefs(context).edit().putString(KEY_FALLBACK_MODE, mode.name()).apply();
    }

    static boolean isWordSyncEnabled(Context context) {
        return prefs(context).getBoolean(KEY_WORD_SYNC, true);
    }

    static void setWordSyncEnabled(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_WORD_SYNC, value).apply();
    }

    static boolean isRomanizationEnabled(Context context) {
        return LyricsFeatures.pronunciation() && prefs(context).getBoolean(KEY_ROMANIZATION, true);
    }

    static void setRomanizationEnabled(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_ROMANIZATION, value).apply();
    }

    static boolean isAllowPlainEnabled(Context context) {
        return prefs(context).getBoolean(KEY_ALLOW_PLAIN, true);
    }

    static void setAllowPlainEnabled(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_ALLOW_PLAIN, value).apply();
    }

    static boolean isSearchFallbackEnabled(Context context) {
        return prefs(context).getBoolean(KEY_SEARCH_FALLBACK, true);
    }

    static void setSearchFallbackEnabled(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_SEARCH_FALLBACK, value).apply();
    }

    static int getDefaultOffsetMs(Context context) {
        return clampOffset(prefs(context).getInt(KEY_DEFAULT_OFFSET_MS, 0));
    }

    static void setDefaultOffsetMs(Context context, int offsetMs) {
        prefs(context).edit().putInt(KEY_DEFAULT_OFFSET_MS, clampOffset(offsetMs)).apply();
    }

    static boolean isShowButtonBadge(Context context) {
        return prefs(context).getBoolean(KEY_SHOW_BUTTON_BADGE, true);
    }

    static void setShowButtonBadge(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_SHOW_BUTTON_BADGE, value).apply();
    }

    static boolean isShowLyricsPill(Context context) {
        return prefs(context).getBoolean(KEY_SHOW_LYRICS_PILL, true);
    }

    static void setShowLyricsPill(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_SHOW_LYRICS_PILL, value).apply();
    }

    static String getLocalFolderUri(Context context) {
        String val = prefs(context).getString(KEY_LOCAL_FOLDER_URI, "");
        return val == null ? "" : val.trim();
    }

    static boolean hasLocalFolder(Context context) {
        return context != null && !getLocalFolderUri(context).isEmpty();
    }

    static void setLocalFolder(Context context, String uri, String label) {
        String prev = getLocalFolderUri(context);
        if (!prev.isEmpty() && !prev.equals(uri)) {
            releaseTreePermissionQuietly(context, prev);
        }
        prefs(context).edit()
                .putString(KEY_LOCAL_FOLDER_URI, uri == null ? "" : uri.trim())
                .putString(KEY_LOCAL_FOLDER_LABEL, label == null ? "" : label.trim())
                .putInt(KEY_LOCAL_FOLDER_COUNT, 0)
                .apply();
    }

    static void clearLocalFolder(Context context) {
        String prev = getLocalFolderUri(context);
        if (!prev.isEmpty()) {
            releaseTreePermissionQuietly(context, prev);
        }
        prefs(context).edit()
                .remove(KEY_LOCAL_FOLDER_URI)
                .remove(KEY_LOCAL_FOLDER_LABEL)
                .remove(KEY_LOCAL_FOLDER_COUNT)
                .apply();
    }

    static String getLocalFolderLabel(Context context) {
        String label = prefs(context).getString(KEY_LOCAL_FOLDER_LABEL, "");
        return label == null ? "" : label.trim();
    }

    static int getLocalFolderCount(Context context) {
        return Math.max(0, prefs(context).getInt(KEY_LOCAL_FOLDER_COUNT, 0));
    }

    static void setLocalFolderCount(Context context, int count) {
        prefs(context).edit().putInt(KEY_LOCAL_FOLDER_COUNT, Math.max(0, count)).apply();
    }

    static LrclibModels.LocalLrcPriority getLocalLrcPriority(Context context) {
        return LrclibModels.LocalLrcPriority.fromName(
                prefs(context).getString(KEY_LOCAL_PRIORITY, LrclibModels.LocalLrcPriority.PREFER_LOCAL.name()));
    }

    static void setLocalLrcPriority(Context context, LrclibModels.LocalLrcPriority priority) {
        prefs(context).edit().putString(KEY_LOCAL_PRIORITY,
                (priority == null ? LrclibModels.LocalLrcPriority.PREFER_LOCAL : priority).name()).apply();
    }

    private static void releaseTreePermissionQuietly(Context context, String uriStr) {
        try {
            context.getApplicationContext().getContentResolver()
                    .releasePersistableUriPermission(Uri.parse(uriStr), Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (RuntimeException ignored) {
        }
    }

    static int clampOffset(int value) {
        return Math.max(MIN_OFFSET_MS, Math.min(MAX_OFFSET_MS, value));
    }

    static synchronized Map<String, LrclibModels.TrackOverride> loadAllOverrides(Context context) {
        Map<String, LrclibModels.TrackOverride> result = new HashMap<>();
        String raw = prefs(context).getString(KEY_OVERRIDES, null);
        if (raw == null || raw.isEmpty()) return result;
        try {
            JSONObject root = new JSONObject(raw);
            Iterator<String> it = root.keys();
            while (it.hasNext()) {
                String key = it.next();
                JSONObject item = root.optJSONObject(key);
                LrclibModels.TrackOverride ov = LrclibModels.TrackOverride.fromJson(key, item);
                if (ov != null && !ov.isEmpty()) {
                    result.put(key, ov);
                }
            }
        } catch (JSONException e) {
            PatchLog.w(TAG, "Failed to parse overrides JSON", e);
        }
        return result;
    }

    static synchronized List<LrclibModels.TrackOverride> listVisibleOverridesNewestFirst(Context context) {
        boolean hasLocal = LyricsFeatures.localLyrics();
        boolean hasLrclib = LyricsFeatures.lrclib();
        List<LrclibModels.TrackOverride> list = new ArrayList<>();
        for (LrclibModels.TrackOverride ov : loadAllOverrides(context).values()) {
            if (ExternalLyricsPolicy.isOverrideVisibleForInstalledPatches(ov, hasLocal, hasLrclib)) {
                list.add(ov);
            }
        }
        Collections.sort(list, new Comparator<LrclibModels.TrackOverride>() {
            @Override
            public int compare(LrclibModels.TrackOverride a, LrclibModels.TrackOverride b) {
                return Long.compare(b.updatedAt, a.updatedAt);
            }
        });
        return list;
    }

    static boolean isPredeterminedOverride(LrclibModels.TrackOverride ov) {
        if (ov == null) return false;
        switch (ov.mode) {
            case FORCE_LOCAL_LRC: return LyricsFeatures.localLyrics();
            case FORCE_LRCLIB_AUTO:
            case FORCE_LRCLIB_ID: return LyricsFeatures.lrclib();
            case FORCE_EXTERNAL_AUTO: return LyricsFeatures.externalLyrics();
            default: return false;
        }
    }

    static List<LrclibModels.TrackOverride> listPredeterminedTracks(Context ctx) {
        List<LrclibModels.TrackOverride> tracks = new ArrayList<>(loadAllOverrides(ctx).values());
        tracks.removeIf(ov -> !isPredeterminedOverride(ov));
        tracks.sort((a, b) -> Long.compare(b.updatedAt, a.updatedAt));
        return tracks;
    }

    static synchronized void removePredeterminedTracks(Context ctx, String trackKey) {
        Map<String, LrclibModels.TrackOverride> all = loadAllOverrides(ctx);
        all.values().removeIf(ov -> isPredeterminedOverride(ov)
                && (trackKey == null || trackKey.equals(ov.trackKey)));
        persistOverrides(ctx, all);
    }

    static synchronized int countVisibleOverrides(Context context) {
        boolean hasLocal = LyricsFeatures.localLyrics();
        boolean hasLrclib = LyricsFeatures.lrclib();
        int count = 0;
        for (LrclibModels.TrackOverride ov : loadAllOverrides(context).values()) {
            if (ExternalLyricsPolicy.isOverrideVisibleForInstalledPatches(ov, hasLocal, hasLrclib)) {
                count++;
            }
        }
        return count;
    }

    static synchronized LrclibModels.TrackOverride getOverride(Context context, String trackKey) {
        if (trackKey == null || trackKey.isEmpty()) return null;
        return loadAllOverrides(context).get(trackKey);
    }

    static synchronized void saveOverride(Context context, LrclibModels.TrackOverride override) {
        if (override == null || override.trackKey.isEmpty()) return;
        Map<String, LrclibModels.TrackOverride> all = loadAllOverrides(context);
        if (override.isEmpty()) {
            all.remove(override.trackKey);
        } else {
            all.put(override.trackKey, override);
        }
        persistOverrides(context, all);
    }

    static synchronized Set<String> saveAutomaticTracks(Context context, List<LrclibModels.TrackQuery> tracks,
            LrclibModels.OverrideMode mode) {
        Map<String, LrclibModels.TrackOverride> all = loadAllOverrides(context);
        Set<String> changed = TrackPickerModel.assign(all, tracks, mode, System.currentTimeMillis());
        if (!changed.isEmpty()) persistOverrides(context, all);
        return changed;
    }

    static synchronized void removeVisibleOverride(Context context, String trackKey) {
        if (trackKey == null || trackKey.isEmpty()) return;
        Map<String, LrclibModels.TrackOverride> all = loadAllOverrides(context);
        LrclibModels.TrackOverride existing = all.get(trackKey);
        if (existing == null) return;
        boolean hasLocal = LyricsFeatures.localLyrics();
        boolean hasLrclib = LyricsFeatures.lrclib();
        LrclibModels.OverrideMode eff = ExternalLyricsPolicy.effectiveOverrideMode(
                existing.mode, existing.lrclibId, hasLocal, hasLrclib);
        if (existing.mode != LrclibModels.OverrideMode.AUTO && eff == LrclibModels.OverrideMode.AUTO) {
            // Mode belongs to an uninstalled provider; only clear the shared timing offset.
            LrclibModels.TrackOverride kept = new LrclibModels.TrackOverride(
                    existing.trackKey, existing.trackTitle, existing.artistName,
                    existing.mode, existing.lrclibId, 0, existing.updatedAt,
                    existing.localFileName, existing.localForceUnsynced);
            all.put(trackKey, kept);
        } else {
            all.remove(trackKey);
        }
        persistOverrides(context, all);
    }

    static synchronized void clearVisibleOverrides(Context context) {
        boolean hasLocal = LyricsFeatures.localLyrics();
        boolean hasLrclib = LyricsFeatures.lrclib();
        if (hasLocal && hasLrclib) {
            prefs(context).edit().remove(KEY_OVERRIDES).apply();
            pruneUnusedPinnedFiles(context);
            return;
        }
        Map<String, LrclibModels.TrackOverride> all = loadAllOverrides(context);
        Map<String, LrclibModels.TrackOverride> remaining = new HashMap<>();
        for (Map.Entry<String, LrclibModels.TrackOverride> e : all.entrySet()) {
            LrclibModels.TrackOverride ov = e.getValue();
            LrclibModels.OverrideMode eff = ExternalLyricsPolicy.effectiveOverrideMode(
                    ov.mode, ov.lrclibId, hasLocal, hasLrclib);
            if (ov.mode != LrclibModels.OverrideMode.AUTO && eff == LrclibModels.OverrideMode.AUTO) {
                remaining.put(e.getKey(), new LrclibModels.TrackOverride(
                        ov.trackKey, ov.trackTitle, ov.artistName,
                        ov.mode, ov.lrclibId, 0, ov.updatedAt,
                        ov.localFileName, ov.localForceUnsynced));
            }
        }
        if (remaining.isEmpty()) {
            prefs(context).edit().remove(KEY_OVERRIDES).apply();
            pruneUnusedPinnedFiles(context);
        } else {
            persistOverrides(context, remaining);
        }
    }

    private static void persistOverrides(Context context, Map<String, LrclibModels.TrackOverride> all) {
        JSONObject root = new JSONObject();
        for (Map.Entry<String, LrclibModels.TrackOverride> e : all.entrySet()) {
            try {
                root.put(e.getKey(), e.getValue().toJson());
            } catch (JSONException ignored) {
            }
        }
        prefs(context).edit().putString(KEY_OVERRIDES, root.toString()).apply();
        pruneUnusedPinnedFiles(context);
    }

    static File cacheDir(Context context) {
        File dir = new File(context.getApplicationContext().getCacheDir(), "voidhack_lrclib_cache");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    static File localLrcCacheDir(Context context) {
        File dir = new File(context.getApplicationContext().getCacheDir(), "voidhack_local_lrc_cache");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    static File pinnedDir(Context context) {
        File dir = new File(context.getApplicationContext().getFilesDir(), "voidhack_lrclib_pinned");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    static CacheLookup readTrackCache(Context context, String cacheKey) {
        if (cacheKey == null || cacheKey.isEmpty()) return CacheLookup.absent();
        File file = new File(cacheDir(context), "track_" + sha256Hex(cacheKey) + ".json");
        if (!file.isFile()) return CacheLookup.absent();
        try {
            JSONObject obj = new JSONObject(readFileUtf8(file));
            long fetchedAt = obj.optLong("fetchedAt", 0L);
            boolean hit = obj.optBoolean("hit", false);
            long ttl = hit ? CACHE_HIT_TTL_MS : CACHE_MISS_TTL_MS;
            if (System.currentTimeMillis() - fetchedAt > ttl) {
                return CacheLookup.absent();
            }
            if (!hit) {
                return new CacheLookup(true, false, null);
            }
            LrclibModels.LyricsRecord rec = LrclibModels.LyricsRecord.fromJson(obj.optJSONObject("record"));
            if (rec == null) return CacheLookup.absent();
            return new CacheLookup(true, true, rec);
        } catch (IOException | JSONException e) {
            return CacheLookup.absent();
        }
    }

    static synchronized void writeTrackCache(Context context, String cacheKey, LrclibModels.LyricsRecord record,
            LrclibApiClient.RequestGate gate) {
        if (!gate.isAllowed()) return;
        if (cacheKey == null || cacheKey.isEmpty()) return;
        File file = new File(cacheDir(context), "track_" + sha256Hex(cacheKey) + ".json");
        try {
            JSONObject obj = new JSONObject();
            obj.put("fetchedAt", System.currentTimeMillis());
            obj.put("hit", record != null);
            if (record != null) {
                obj.put("record", record.toJson());
                writeRecordByIdCache(context, record, false);
            }
            writeFileUtf8(file, obj.toString());
        } catch (IOException | JSONException e) {
            PatchLog.w(TAG, "Failed writing LRCLIB track cache", e);
        }
    }

    static void deleteTrackCache(Context context, String cacheKey) {
        if (cacheKey == null || cacheKey.isEmpty()) return;
        File file = new File(cacheDir(context), "track_" + sha256Hex(cacheKey) + ".json");
        if (file.exists()) file.delete();
    }

    static LrclibModels.LyricsRecord readRecordById(Context context, long lrclibId) {
        if (lrclibId <= 0L) return null;
        File pinned = new File(pinnedDir(context), "id_" + lrclibId + ".json");
        if (pinned.isFile()) {
            try {
                JSONObject obj = new JSONObject(readFileUtf8(pinned));
                LrclibModels.LyricsRecord rec = LrclibModels.LyricsRecord.fromJson(obj.optJSONObject("record"));
                if (rec != null) return rec;
            } catch (IOException | JSONException ignored) {
            }
        }
        File cached = new File(cacheDir(context), "id_" + lrclibId + ".json");
        if (cached.isFile()) {
            try {
                JSONObject obj = new JSONObject(readFileUtf8(cached));
                long fetchedAt = obj.optLong("fetchedAt", 0L);
                if (System.currentTimeMillis() - fetchedAt <= ID_CACHE_TTL_MS) {
                    return LrclibModels.LyricsRecord.fromJson(obj.optJSONObject("record"));
                }
            } catch (IOException | JSONException ignored) {
            }
        }
        return null;
    }

    // Override removal and pruning hold this same lock.
    static synchronized void writePinnedCache(Context ctx, LrclibModels.LyricsRecord record,
            LrclibApiClient.RequestGate gate) {
        if (gate.isAllowed()) writeRecordByIdCache(ctx, record, true);
    }

    static synchronized void savePinnedOverride(
            Context context, LrclibModels.LyricsRecord record, LrclibModels.TrackOverride override) {
        writeRecordByIdCache(context, record, true);
        saveOverride(context, override);
    }

    static synchronized void writeRecordByIdCache(Context context, LrclibModels.LyricsRecord record, boolean pinOffline) {
        if (record == null || record.id <= 0L) return;
        try {
            JSONObject obj = new JSONObject();
            obj.put("fetchedAt", System.currentTimeMillis());
            obj.put("record", record.toJson());
            String json = obj.toString();
            File cached = new File(cacheDir(context), "id_" + record.id + ".json");
            writeFileUtf8(cached, json);
            if (pinOffline) {
                File pinned = new File(pinnedDir(context), "id_" + record.id + ".json");
                writeFileUtf8(pinned, json);
            }
        } catch (IOException | JSONException e) {
            PatchLog.w(TAG, "Failed writing LRCLIB record cache", e);
        }
    }

    static boolean hasOfflineLyricsForTrack(Context context, LrclibModels.TrackQuery query, String autoCacheKey) {
        if (context == null || query == null) return false;
        String trackKey = query.trackKey;
        boolean localEnabled = isLocalLrcEnabled(context);
        boolean lrclibEnabled = isLrclibEnabled(context);
        if (!localEnabled && !lrclibEnabled) return false;

        LrclibModels.TrackOverride ov = findOverride(context, query);
        ExternalLyricsPolicy.Scope scope = playbackScope(context, localEnabled, lrclibEnabled, hasLocalFolder(context), ov);
        if (scope == ExternalLyricsPolicy.Scope.NATIVE_ONLY) return false;
        LrclibModels.OverrideMode eff = ExternalLyricsPolicy.effectiveOverrideMode(
                ov != null ? ov.mode : LrclibModels.OverrideMode.AUTO,
                ov != null ? ov.lrclibId : -1L,
                localEnabled,
                lrclibEnabled);

        if (eff == LrclibModels.OverrideMode.FORCE_OFFICIAL) {
            return false;
        }
        if (eff == LrclibModels.OverrideMode.FORCE_LOCAL_LRC) {
            return scope == ExternalLyricsPolicy.Scope.PREDETERMINED || LocalLrcStore.hasTrackLrc(context, ov.trackKey);
        }
        if (eff == LrclibModels.OverrideMode.FORCE_LRCLIB_ID) {
            return ov != null && readRecordById(context, ov.lrclibId) != null;
        }
        if (eff == LrclibModels.OverrideMode.FORCE_LRCLIB_AUTO) {
            if (autoCacheKey != null && !autoCacheKey.isEmpty()) {
                CacheLookup lookup = readTrackCache(context, autoCacheKey);
                return lookup.found && lookup.hit && lookup.record != null;
            }
            return false;
        }

        // AUTO mode:
        if (localEnabled) {
            if (LocalLrcFolder.hasCachedMatch(trackKey)) {
                return true;
            }
            // Allow cold-start offline open to scan a configured on-device local folder
            // before Apple Music falls back to its "offline" error screen.
            if (hasLocalFolder(context) && !LocalLrcFolder.isKnownMiss(trackKey)) {
                return true;
            }
        }
        if (lrclibEnabled && autoCacheKey != null && !autoCacheKey.isEmpty()) {
            CacheLookup lookup = readTrackCache(context, autoCacheKey);
            if (lookup.found && lookup.hit && lookup.record != null) return true;
        }
        return false;
    }

    private static boolean isLrclibCacheFile(File file) {
        if (file == null || !file.isFile()) return false;
        String name = file.getName();
        return name.endsWith(".json") && (name.startsWith("track_") || name.startsWith("id_"));
    }

    static int getCacheFileCount(Context context) {
        File dir = cacheDir(context);
        File[] files = dir.listFiles();
        if (files == null) return 0;
        int count = 0;
        for (File f : files) {
            if (isLrclibCacheFile(f)) count++;
        }
        return count;
    }

    static void clearCache(Context context) {
        File dir = cacheDir(context);
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (isLrclibCacheFile(f)) {
                    f.delete();
                }
            }
        }
    }

    private static void pruneUnusedPinnedFiles(Context context) {
        boolean hasLocal = LyricsFeatures.localLyrics();
        boolean hasLrclib = LyricsFeatures.lrclib();
        if (!hasLocal && !hasLrclib) return;

        Map<String, LrclibModels.TrackOverride> all = loadAllOverrides(context);
        if (hasLocal) {
            Set<String> activeLocalKeys = new HashSet<>();
            for (LrclibModels.TrackOverride ov : all.values()) {
                if (ov.mode == LrclibModels.OverrideMode.FORCE_LOCAL_LRC) {
                    activeLocalKeys.add(ov.trackKey);
                }
            }
            LocalLrcStore.pruneUnused(context, activeLocalKeys);
        }
        if (hasLrclib) {
            Set<Long> usedIds = new HashSet<>();
            for (LrclibModels.TrackOverride ov : all.values()) {
                if (ov.mode == LrclibModels.OverrideMode.FORCE_LRCLIB_ID && ov.lrclibId > 0L) {
                    usedIds.add(ov.lrclibId);
                }
            }
            File[] files = pinnedDir(context).listFiles();
            if (files == null) return;
            for (File f : files) {
                String name = f.getName();
                if (name.startsWith("id_") && name.endsWith(".json")) {
                    try {
                        long id = Long.parseLong(name.substring(3, name.length() - 5));
                        if (!usedIds.contains(id)) {
                            f.delete();
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
    }

    private static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format(Locale.ROOT, "%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return Integer.toHexString(input.hashCode());
        }
    }

    private static String readFileUtf8(File file) throws IOException {
        try (FileInputStream in = new FileInputStream(file)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static void writeFileUtf8(File file, String content) throws IOException {
        File parent = file.getParentFile();
        File tmp = File.createTempFile(file.getName() + ".", ".tmp", parent);
        try {
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(content.getBytes(StandardCharsets.UTF_8));
            }
            if (!tmp.renameTo(file)) {
                try (FileOutputStream out = new FileOutputStream(file)) {
                    out.write(content.getBytes(StandardCharsets.UTF_8));
                }
                tmp.delete();
            }
        } catch (IOException | RuntimeException e) {
            tmp.delete();
            throw e;
        }
    }
}
