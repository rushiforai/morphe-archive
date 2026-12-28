package app.tubestream.extension.stremio;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Zero-dependency on-device library, addon collections & Continue Watching store using Android built-in org.json.
 */
public final class LibraryStore {
    private static final String PREF_NAME = "tubestream_library_v2";
    private static final String KEY_SAVED = "saved_items_json";
    private static final String KEY_WATCHED = "watched_episodes";
    private static final String KEY_PROGRESS = "continue_watching_json";
    private static final String KEY_IMPORTED_COLLECTIONS = "imported_addon_collections_json";
    private static final String KEY_DOWNLOADS = "downloads_json";

    public static final class SavedItem {
        public String id;
        public String type;
        public String name;
        public String poster;
        public String year;
        public String rating;
        public long savedAt;
    }

    public static final class CatalogSourceRef {
        public String addonId;
        public String addonUrl;
        public String catalogId;
        public String type;
        public String label;
        /** Catalog filter such as a streaming service or genre; empty for none. */
        public String genre;
    }

    public static final class AddonCollectionFolder {
        public String id;
        public String title;
        public boolean hideTitle;
        public String tileShape; // "LANDSCAPE", "POSTER", "SQUARE"
        public String coverImageUrl;
        public String coverEmoji;
        public String focusGifUrl; // Nuvio's animated cover
        public boolean focusGifEnabled = true;
        public String heroBackdropUrl;
        public String addonManifestUrl;
        public String description;
        public List<CatalogSourceRef> sources = new ArrayList<>();
    }

    public static final class AddonCollectionGroup {
        public String id;
        public String title;
        public String source; // "imported" | "addon"
        public String addonManifestUrl;
        public boolean pinToTop;
        public String viewMode; // "TABBED_GRID" | "ROWS" | "FOLLOW_LAYOUT"
        public boolean showAllTab = true;
        public List<AddonCollectionFolder> folders = new ArrayList<>();
    }

    public static final class ProgressItem {
        public String metaId;
        public String videoId;
        public String type;
        public String name;
        public String poster;
        public String episodeLabel;
        public long positionMs;
        public long durationMs;
        public long updatedAt;
    }

    public static final class DownloadRecord {
        public long downloadId;
        public String fileName;
        public String title;
        public String quality;
        public String addonName;
        public String url;
        public boolean usedAppFolder;
        public long startedAtMs;
    }

    private final SharedPreferences prefs;
    private Map<String, SavedItem> cachedSaved;
    private Map<String, ProgressItem> cachedProgress;
    private List<AddonCollectionGroup> cachedImportedCollections;
    private Set<String> cachedWatched;
    private List<String> cachedRecentSearches;
    private Set<String> cachedHiddenCatalogs;
    private List<DownloadRecord> cachedDownloads;

    private static LibraryStore instance;

    /** One shared copy, so the player and the main screen never hold different cached data. */
    public static synchronized LibraryStore getInstance(Context context) {
        if (instance == null) instance = new LibraryStore(context.getApplicationContext());
        return instance;
    }

    private LibraryStore(Context context) {
        this.prefs = context.getApplicationContext()
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().remove("collections_json").apply(); // dropped "My Collections" feature
    }

    private static String savedKey(String metaId, String type) {
        String safeType = type == null || type.trim().isEmpty() ? "movie" : type.trim();
        return safeType + ":" + (metaId != null ? metaId : "");
    }

    public synchronized boolean isSaved(String metaId, String type) {
        return getSavedMap().containsKey(savedKey(metaId, type));
    }

    public synchronized void toggleSaved(SavedItem item) {
        if (item == null || item.id == null) return;
        Map<String, SavedItem> map = getSavedMap();
        String key = savedKey(item.id, item.type);
        if (map.containsKey(key)) map.remove(key);
        else {
            item.savedAt = System.currentTimeMillis();
            map.put(key, item);
        }
        saveSavedMap(map);
    }

    public synchronized List<SavedItem> getSavedItems() {
        List<SavedItem> list = new ArrayList<>(getSavedMap().values());
        list.sort(Comparator.comparingLong((SavedItem s) -> s.savedAt).reversed());
        return list;
    }

    public synchronized int getSavedCount() {
        return getSavedMap().size();
    }

    private Set<String> getWatchedSetInternal() {
        if (cachedWatched == null) {
            cachedWatched = new HashSet<>(prefs.getStringSet(KEY_WATCHED, new HashSet<>()));
        }
        return cachedWatched;
    }

    public synchronized boolean isWatched(String videoId) {
        return videoId != null && getWatchedSetInternal().contains(videoId);
    }

    public synchronized int getWatchedCount() {
        return getWatchedSetInternal().size();
    }

    public synchronized void setWatched(String videoId, boolean watched) {
        if (videoId == null) return;
        Set<String> set = new HashSet<>(getWatchedSetInternal());
        if (watched) set.add(videoId);
        else set.remove(videoId);
        cachedWatched = set;
        prefs.edit().putStringSet(KEY_WATCHED, set).apply();
    }

    public synchronized void setManyWatched(List<String> videoIds, boolean watched) {
        if (videoIds == null || videoIds.isEmpty()) return;
        Set<String> set = new HashSet<>(getWatchedSetInternal());
        for (String id : videoIds) {
            if (id == null || id.isEmpty()) continue;
            if (watched) set.add(id);
            else set.remove(id);
        }
        cachedWatched = set;
        prefs.edit().putStringSet(KEY_WATCHED, set).apply();
    }

    public synchronized void removeProgress(String videoId) {
        if (videoId == null) return;
        Map<String, ProgressItem> map = getProgressMap();
        if (map.remove(videoId) != null) saveProgressMap(map);
    }

    public synchronized void saveProgress(ProgressItem item) {
        if (item == null || item.videoId == null) return;
        Map<String, ProgressItem> map = getProgressMap();
        if (item.positionMs <= 3000L) {
            ProgressItem old = map.get(item.videoId);
            // Opening a "Next up" episode briefly must not drop it from Continue Watching
            if (old != null && old.positionMs == 0L) return;
            map.remove(item.videoId);
        } else {
            item.updatedAt = System.currentTimeMillis();
            map.put(item.videoId, item);
        }
        saveProgressMap(map);
    }

    /** Queues the episode after a finished one, at position zero. */
    public synchronized void saveNextUp(ProgressItem item) {
        if (item == null || item.videoId == null) return;
        Map<String, ProgressItem> map = getProgressMap();
        ProgressItem old = map.get(item.videoId);
        if (old != null && old.positionMs > 0L) item = old;
        item.updatedAt = System.currentTimeMillis();
        map.put(item.videoId, item);
        saveProgressMap(map);
    }

    public synchronized long getProgressUpdatedAt(String videoId) {
        ProgressItem item = getProgressMap().get(videoId);
        return item != null ? item.updatedAt : 0L;
    }

    public synchronized void removeProgressOfTitle(String metaId) {
        if (metaId == null) return;
        Map<String, ProgressItem> map = getProgressMap();
        if (map.values().removeIf(p -> metaId.equals(p.metaId))) saveProgressMap(map);
    }

    public synchronized long getPositionMs(String videoId) {
        ProgressItem item = getProgressMap().get(videoId);
        return item != null ? item.positionMs : 0L;
    }

    /** Newest first, one entry per movie or series. */
    public synchronized List<ProgressItem> getContinueWatching() {
        List<ProgressItem> all = new ArrayList<>(getProgressMap().values());
        all.sort(Comparator.comparingLong((ProgressItem p) -> p.updatedAt).reversed());
        List<ProgressItem> out = new ArrayList<>();
        Set<String> titles = new HashSet<>();
        for (ProgressItem p : all) {
            if (p.positionMs == 0L && isWatched(p.videoId)) continue;
            if (titles.add(p.metaId)) out.add(p);
            if (out.size() == 20) break;
        }
        return out;
    }

    private Map<String, SavedItem> getSavedMap() {
        if (cachedSaved != null) return cachedSaved;
        Map<String, SavedItem> out = new HashMap<>();
        try {
            JSONObject root = new JSONObject(prefs.getString(KEY_SAVED, "{}"));
            Iterator<String> keys = root.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                JSONObject o = root.optJSONObject(k);
                if (o == null) continue;
                SavedItem s = new SavedItem();
                s.id = o.optString("id", k);
                s.type = o.optString("type", "movie");
                s.name = o.optString("name", "");
                s.poster = o.optString("poster", "");
                s.year = o.optString("year", "");
                s.rating = o.optString("rating", "");
                s.savedAt = o.optLong("savedAt", 0L);
                out.put(savedKey(s.id, s.type), s);
            }
        } catch (Throwable ignored) {}
        cachedSaved = out;
        return out;
    }

    private void saveSavedMap(Map<String, SavedItem> map) {
        cachedSaved = map;
        try {
            JSONObject root = new JSONObject();
            for (Map.Entry<String, SavedItem> e : map.entrySet()) {
                SavedItem s = e.getValue();
                JSONObject o = new JSONObject();
                o.put("id", s.id);
                o.put("type", s.type);
                o.put("name", s.name);
                o.put("poster", s.poster);
                o.put("year", s.year);
                o.put("rating", s.rating);
                o.put("savedAt", s.savedAt);
                root.put(e.getKey(), o);
            }
            prefs.edit().putString(KEY_SAVED, root.toString()).apply();
        } catch (Throwable ignored) {}
    }

    private Map<String, ProgressItem> getProgressMap() {
        if (cachedProgress != null) return cachedProgress;
        Map<String, ProgressItem> out = new HashMap<>();
        try {
            JSONObject root = new JSONObject(prefs.getString(KEY_PROGRESS, "{}"));
            Iterator<String> keys = root.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                JSONObject o = root.optJSONObject(k);
                if (o == null) continue;
                ProgressItem p = new ProgressItem();
                p.metaId = o.optString("metaId", k);
                p.videoId = o.optString("videoId", k);
                p.type = o.optString("type", "movie");
                p.name = o.optString("name", "");
                p.poster = o.optString("poster", "");
                p.episodeLabel = o.optString("episodeLabel", "");
                p.positionMs = o.optLong("positionMs", 0L);
                p.durationMs = o.optLong("durationMs", 0L);
                p.updatedAt = o.optLong("updatedAt", 0L);
                out.put(k, p);
            }
        } catch (Throwable ignored) {}
        cachedProgress = out;
        return out;
    }

    private void saveProgressMap(Map<String, ProgressItem> map) {
        cachedProgress = map;
        try {
            JSONObject root = new JSONObject();
            for (Map.Entry<String, ProgressItem> e : map.entrySet()) {
                ProgressItem p = e.getValue();
                JSONObject o = new JSONObject();
                o.put("metaId", p.metaId);
                o.put("videoId", p.videoId);
                o.put("type", p.type);
                o.put("name", p.name);
                o.put("poster", p.poster);
                o.put("episodeLabel", p.episodeLabel);
                o.put("positionMs", p.positionMs);
                o.put("durationMs", p.durationMs);
                o.put("updatedAt", p.updatedAt);
                root.put(e.getKey(), o);
            }
            prefs.edit().putString(KEY_PROGRESS, root.toString()).apply();
        } catch (Throwable ignored) {}
    }

    public synchronized void clearContinueWatching() {
        cachedProgress = new HashMap<>();
        prefs.edit().remove(KEY_PROGRESS).apply();
    }

    public synchronized void clearWatched() {
        cachedWatched = new HashSet<>();
        prefs.edit().remove(KEY_WATCHED).apply();
    }

    public synchronized List<String> getRecentSearches() {
        if (cachedRecentSearches != null) return cachedRecentSearches;
        List<String> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs.getString("recent_searches_json", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                String q = arr.optString(i, "").trim();
                if (!q.isEmpty()) out.add(q);
            }
        } catch (Throwable ignored) {}
        cachedRecentSearches = out;
        return out;
    }

    public synchronized void addRecentSearch(String query) {
        if (query == null) return;
        String q = query.trim();
        if (q.isEmpty()) return;
        List<String> list = new ArrayList<>(getRecentSearches());
        list.removeIf(item -> item.equalsIgnoreCase(q));
        list.add(0, q);
        if (list.size() > 8) list = new ArrayList<>(list.subList(0, 8));
        cachedRecentSearches = list;
        JSONArray arr = new JSONArray();
        for (String item : list) arr.put(item);
        prefs.edit().putString("recent_searches_json", arr.toString()).apply();
    }

    public synchronized void clearRecentSearches() {
        cachedRecentSearches = new ArrayList<>();
        prefs.edit().remove("recent_searches_json").apply();
    }

    // ---- On-device downloads tracking ----
    public synchronized List<DownloadRecord> getDownloads() {
        if (cachedDownloads != null) return new ArrayList<>(cachedDownloads);
        List<DownloadRecord> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY_DOWNLOADS, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                long id = o.optLong("downloadId", -1L);
                if (id < 0L) continue;
                DownloadRecord r = new DownloadRecord();
                r.downloadId = id;
                r.fileName = o.optString("fileName", "video.mp4");
                r.title = o.optString("title", r.fileName);
                r.quality = o.optString("quality", "");
                r.addonName = o.optString("addonName", "");
                r.url = o.optString("url", "");
                r.usedAppFolder = o.optBoolean("usedAppFolder", false);
                r.startedAtMs = o.optLong("startedAtMs", 0L);
                out.add(r);
            }
        } catch (Throwable ignored) {}
        out.sort(Comparator.comparingLong((DownloadRecord r) -> r.startedAtMs).reversed());
        cachedDownloads = out;
        return new ArrayList<>(out);
    }

    public synchronized void addDownload(DownloadRecord record) {
        if (record == null || record.downloadId < 0L) return;
        List<DownloadRecord> list = new ArrayList<>(getDownloads());
        list.removeIf(d -> d.downloadId == record.downloadId);
        list.add(0, record);
        if (list.size() > 30) list = new ArrayList<>(list.subList(0, 30));
        saveDownloads(list);
    }

    public synchronized void removeDownload(long downloadId) {
        List<DownloadRecord> list = new ArrayList<>(getDownloads());
        if (list.removeIf(d -> d.downloadId == downloadId)) {
            saveDownloads(list);
        }
    }

    private void saveDownloads(List<DownloadRecord> list) {
        cachedDownloads = list;
        try {
            JSONArray arr = new JSONArray();
            for (DownloadRecord r : list) {
                JSONObject o = new JSONObject();
                o.put("downloadId", r.downloadId);
                o.put("fileName", r.fileName != null ? r.fileName : "video.mp4");
                o.put("title", r.title != null ? r.title : "");
                o.put("quality", r.quality != null ? r.quality : "");
                o.put("addonName", r.addonName != null ? r.addonName : "");
                o.put("url", r.url != null ? r.url : "");
                o.put("usedAppFolder", r.usedAppFolder);
                o.put("startedAtMs", r.startedAtMs);
                arr.put(o);
            }
            prefs.edit().putString(KEY_DOWNLOADS, arr.toString()).apply();
        } catch (Throwable ignored) {}
    }

    // ---- Layout & playback preferences (synced with web preview Settings) ----
    public synchronized int getShelfRows() { return Math.max(1, Math.min(4, prefs.getInt("pref_shelf_rows", 1))); }
    public synchronized void setShelfRows(int n) { prefs.edit().putInt("pref_shelf_rows", Math.max(1, Math.min(4, n))).apply(); }
    public synchronized boolean getAutoRotateHero() { return prefs.getBoolean("pref_hero_rotate", true); }
    public synchronized void setAutoRotateHero(boolean v) { prefs.edit().putBoolean("pref_hero_rotate", v).apply(); }
    public synchronized boolean getHideWatched() { return prefs.getBoolean("pref_hide_watched", false); }
    public synchronized void setHideWatched(boolean v) { prefs.edit().putBoolean("pref_hide_watched", v).apply(); }
    /** How collection folders open: "auto" (follow the collection), "tabs" or "rows". */
    public synchronized String getFolderView() { return prefs.getString("pref_folder_view", "auto"); }
    public synchronized void setFolderView(String v) { prefs.edit().putString("pref_folder_view", v != null ? v : "auto").apply(); }
    public synchronized boolean getCompactPosters() { return prefs.getBoolean("pref_compact_posters", false); }
    public synchronized void setCompactPosters(boolean v) { prefs.edit().putBoolean("pref_compact_posters", v).apply(); }
    public synchronized boolean getShowPosterTitles() { return prefs.getBoolean("pref_show_poster_titles", true); }
    public synchronized void setShowPosterTitles(boolean v) { prefs.edit().putBoolean("pref_show_poster_titles", v).apply(); }
    public synchronized boolean getShowPosterYear() { return prefs.getBoolean("pref_show_poster_year", true); }
    public synchronized void setShowPosterYear(boolean v) { prefs.edit().putBoolean("pref_show_poster_year", v).apply(); }
    public synchronized String getStreamSort() { return prefs.getString("pref_stream_sort", "quality"); }
    public synchronized void setStreamSort(String v) { prefs.edit().putString("pref_stream_sort", v != null ? v : "quality").apply(); }
    public synchronized String getLibrarySort() { return prefs.getString("pref_library_sort", "recent"); }
    public synchronized void setLibrarySort(String v) { prefs.edit().putString("pref_library_sort", v != null ? v : "recent").apply(); }
    public synchronized int getDoubleTapSeekSec() {
        int val = prefs.getInt("pref_double_tap_seek", 10);
        return (val == 5 || val == 10 || val == 15 || val == 30) ? val : 10;
    }
    public synchronized void setDoubleTapSeekSec(int sec) {
        int safe = (sec == 5 || sec == 10 || sec == 15 || sec == 30) ? sec : 10;
        prefs.edit().putInt("pref_double_tap_seek", safe).apply();
    }
    public synchronized boolean getAutoplayNext() { return prefs.getBoolean("pref_autoplay_next", true); }
    public synchronized void setAutoplayNext(boolean v) { prefs.edit().putBoolean("pref_autoplay_next", v).apply(); }
    public synchronized boolean getRememberProgress() { return prefs.getBoolean("pref_remember_progress", true); }
    public synchronized void setRememberProgress(boolean v) { prefs.edit().putBoolean("pref_remember_progress", v).apply(); }
    public synchronized boolean getAutoExternalOnError() { return prefs.getBoolean("pref_auto_external_error", false); }
    public synchronized void setAutoExternalOnError(boolean v) { prefs.edit().putBoolean("pref_auto_external_error", v).apply(); }
    public synchronized boolean getWifiOnlyDownloads() { return prefs.getBoolean("pref_wifi_only_downloads", true); }
    public synchronized void setWifiOnlyDownloads(boolean v) { prefs.edit().putBoolean("pref_wifi_only_downloads", v).apply(); }
    public synchronized String getThemeMode() { return prefs.getString("pref_theme_mode", "auto"); }
    public synchronized void setThemeMode(String v) { prefs.edit().putString("pref_theme_mode", v != null ? v : "auto").apply(); }

    public synchronized int getSubSizeIdx() { return Math.max(0, Math.min(3, prefs.getInt("pref_sub_size", 1))); }
    public synchronized void setSubSizeIdx(int i) { prefs.edit().putInt("pref_sub_size", i).apply(); }
    public synchronized boolean getSubBackground() { return prefs.getBoolean("pref_sub_bg", true); }
    public synchronized void setSubBackground(boolean v) { prefs.edit().putBoolean("pref_sub_bg", v).apply(); }
    /** "" = stream default, "off" = hidden, otherwise a language code. */
    public synchronized String getSubLang() { return prefs.getString("pref_sub_lang", ""); }
    public synchronized void setSubLang(String v) { prefs.edit().putString("pref_sub_lang", v != null ? v : "").apply(); }
    public synchronized String getAudioLang() { return prefs.getString("pref_audio_lang", ""); }
    public synchronized void setAudioLang(String v) { prefs.edit().putString("pref_audio_lang", v != null ? v : "").apply(); }
    public synchronized int getAspectMode() { return Math.max(0, Math.min(2, prefs.getInt("pref_aspect", 0))); }
    public synchronized void setAspectMode(int m) { prefs.edit().putInt("pref_aspect", m).apply(); }

    public synchronized int getSubColorIdx() { return Math.max(0, Math.min(2, prefs.getInt("pref_sub_color", 0))); }
    public synchronized void setSubColorIdx(int i) { prefs.edit().putInt("pref_sub_color", i).apply(); }
    public synchronized boolean getSubBold() { return prefs.getBoolean("pref_sub_bold", false); }
    public synchronized void setSubBold(boolean v) { prefs.edit().putBoolean("pref_sub_bold", v).apply(); }
    /** 0 = less data, 1 = balanced, 2 = fewer pauses. */
    public synchronized int getBufferMode() { return Math.max(0, Math.min(2, prefs.getInt("pref_buffer", 1))); }
    public synchronized void setBufferMode(int m) { prefs.edit().putInt("pref_buffer", m).apply(); }

    // ---- Instant Play (skip details page & auto-play first matching stream) ----
    public synchronized boolean getInstantPlayEnabled() { return prefs.getBoolean("pref_instant_play", false); }
    public synchronized void setInstantPlayEnabled(boolean v) { prefs.edit().putBoolean("pref_instant_play", v).apply(); }
    /** "continue" = Continue Watching only, "movies" = Movies + CW, "all" = Everything. */
    public synchronized String getInstantPlayScope() {
        String s = prefs.getString("pref_instant_play_scope", "continue");
        return ("movies".equals(s) || "all".equals(s)) ? s : "continue";
    }
    public synchronized void setInstantPlayScope(String v) {
        String safe = ("movies".equals(v) || "all".equals(v)) ? v : "continue";
        prefs.edit().putString("pref_instant_play_scope", safe).apply();
    }
    /** Canonical quality keys for Applicable qualities multi-select. */
    private static final String[] VALID_QUALITY_KEYS = {"4k", "1080p", "720p", "480p", "auto", "unknown"};

    private static String normalizeQualityKey(String raw) {
        if (raw == null) return "";
        String q = raw.trim().toLowerCase(java.util.Locale.US);
        if ("4k".equals(q) || "2160p".equals(q) || "uhd".equals(q)) return "4k";
        if ("1080p".equals(q) || "fhd".equals(q)) return "1080p";
        if ("720p".equals(q) || "hd".equals(q)) return "720p";
        if ("480p".equals(q) || "sd".equals(q)) return "480p";
        if ("auto".equals(q) || "adaptive".equals(q)) return "auto";
        if ("unknown".equals(q)) return "unknown";
        return "";
    }

    /** "any" | "720p" | "1080p" | "4k" (legacy helper kept for compatibility). */
    public synchronized String getInstantPlayMinQuality() {
        String q = prefs.getString("pref_instant_play_min_quality", "any");
        return ("720p".equals(q) || "1080p".equals(q) || "4k".equals(q)) ? q : "any";
    }
    public synchronized void setInstantPlayMinQuality(String v) {
        String safe = ("720p".equals(v) || "1080p".equals(v) || "4k".equals(v)) ? v : "any";
        prefs.edit().putString("pref_instant_play_min_quality", safe).apply();
    }

    /** Multi-select applicable qualities. Empty list = allow any quality. */
    public synchronized List<String> getInstantPlayQualities() {
        List<String> out = new ArrayList<>();
        if (prefs.contains("pref_instant_play_qualities")) {
            try {
                JSONArray arr = new JSONArray(prefs.getString("pref_instant_play_qualities", "[]"));
                for (int i = 0; i < arr.length(); i++) {
                    String norm = normalizeQualityKey(arr.optString(i, ""));
                    if (!norm.isEmpty() && !out.contains(norm)) out.add(norm);
                }
            } catch (Throwable ignored) {}
            return out;
        }
        // Migrate legacy minimum-quality setting seamlessly
        String legacy = getInstantPlayMinQuality();
        if ("4k".equals(legacy)) {
            out.add("4k");
        } else if ("1080p".equals(legacy)) {
            out.add("4k");
            out.add("1080p");
        } else if ("720p".equals(legacy)) {
            out.add("4k");
            out.add("1080p");
            out.add("720p");
        }
        return out;
    }

    public synchronized void setInstantPlayQualities(List<String> qualities) {
        List<String> cleaned = new ArrayList<>();
        if (qualities != null) {
            for (String raw : qualities) {
                String norm = normalizeQualityKey(raw);
                if (!norm.isEmpty() && !cleaned.contains(norm)) {
                    cleaned.add(norm);
                }
            }
        }
        prefs.edit().putString("pref_instant_play_qualities", new JSONArray(cleaned).toString()).apply();
    }

    private static double sanitizeMaxSizeGb(double gb) {
        if (Double.isNaN(gb) || Double.isInfinite(gb) || gb <= 0.0) return 0.0;
        double clamped = Math.min(200.0, gb);
        return Math.round(clamped * 100.0) / 100.0;
    }

    /** 0 = no limit, otherwise max file size in GB (supports decimals like 1.5 GB). */
    public synchronized double getInstantPlayMaxSizeGbDouble() {
        if (prefs.contains("pref_instant_play_max_size_gb_d")) {
            try {
                return sanitizeMaxSizeGb(Double.parseDouble(prefs.getString("pref_instant_play_max_size_gb_d", "0")));
            } catch (Throwable ignored) {
                return 0.0;
            }
        }
        int legacy = prefs.getInt("pref_instant_play_max_size_gb", 0);
        return legacy > 0 ? sanitizeMaxSizeGb(legacy) : 0.0;
    }

    public synchronized void setInstantPlayMaxSizeGbDouble(double gb) {
        double safe = sanitizeMaxSizeGb(gb);
        prefs.edit()
            .putString("pref_instant_play_max_size_gb_d", String.valueOf(safe))
            .putInt("pref_instant_play_max_size_gb", (int) Math.round(safe))
            .apply();
    }

    /** 0 = no limit, otherwise rounded integer max file size in GB (legacy wrapper). */
    public synchronized int getInstantPlayMaxSizeGb() {
        return (int) Math.round(getInstantPlayMaxSizeGbDouble());
    }
    public synchronized void setInstantPlayMaxSizeGb(int gb) {
        setInstantPlayMaxSizeGbDouble(gb > 0 ? gb : 0.0);
    }

    /** Ordered list of preferred addon names (case-insensitively deduplicated). Empty = any addon. */
    public synchronized List<String> getInstantPlayAddons() {
        List<String> out = new ArrayList<>();
        Set<String> seenLower = new HashSet<>();
        if (prefs.contains("pref_instant_play_addons")) {
            try {
                JSONArray arr = new JSONArray(prefs.getString("pref_instant_play_addons", "[]"));
                for (int i = 0; i < arr.length(); i++) {
                    String name = arr.optString(i, "").trim();
                    String lower = name.toLowerCase(java.util.Locale.US);
                    if (!name.isEmpty() && seenLower.add(lower)) out.add(name);
                }
            } catch (Throwable ignored) {}
            return out;
        }
        String legacy = prefs.getString("pref_instant_play_addon", "").trim();
        if (!legacy.isEmpty()) out.add(legacy);
        return out;
    }

    public synchronized void setInstantPlayAddons(List<String> addonNames) {
        List<String> cleaned = new ArrayList<>();
        Set<String> seenLower = new HashSet<>();
        if (addonNames != null) {
            for (String raw : addonNames) {
                if (raw == null) continue;
                String name = raw.trim();
                String lower = name.toLowerCase(java.util.Locale.US);
                if (!name.isEmpty() && seenLower.add(lower)) cleaned.add(name);
            }
        }
        String first = cleaned.isEmpty() ? "" : cleaned.get(0);
        prefs.edit()
            .putString("pref_instant_play_addons", new JSONArray(cleaned).toString())
            .putString("pref_instant_play_addon", first)
            .apply();
    }

    /** "" = any enabled addon, otherwise first preferred addon name (legacy wrapper). */
    public synchronized String getInstantPlayAddon() {
        List<String> list = getInstantPlayAddons();
        return list.isEmpty() ? "" : list.get(0);
    }
    public synchronized void setInstantPlayAddon(String v) {
        List<String> list = new ArrayList<>();
        if (v != null && !v.trim().isEmpty()) list.add(v.trim());
        setInstantPlayAddons(list);
    }
    public synchronized boolean getInstantPlayWifiOnly() { return prefs.getBoolean("pref_instant_play_wifi_only", false); }
    public synchronized void setInstantPlayWifiOnly(boolean v) { prefs.edit().putBoolean("pref_instant_play_wifi_only", v).apply(); }

    /** Ordered list of preferred stream language codes (e.g. "en", "hi", "bn", "multi"). Empty = any language. */
    public synchronized List<String> getInstantPlayLanguages() {
        List<String> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs.getString("pref_instant_play_languages", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                String code = arr.optString(i, "").trim().toLowerCase(java.util.Locale.US);
                if (!code.isEmpty() && !out.contains(code)) out.add(code);
            }
        } catch (Throwable ignored) {}
        return out;
    }

    public synchronized void setInstantPlayLanguages(List<String> languages) {
        List<String> cleaned = new ArrayList<>();
        if (languages != null) {
            for (String raw : languages) {
                if (raw == null) continue;
                String code = raw.trim().toLowerCase(java.util.Locale.US);
                if (!code.isEmpty() && !cleaned.contains(code)) cleaned.add(code);
            }
        }
        prefs.edit().putString("pref_instant_play_languages", new JSONArray(cleaned).toString()).apply();
    }

    /** When true and preferred languages are set, skip streams that don't match any preferred language. */
    // Seconds Instant Play searches before giving up, and waits for the preferred addon
    public synchronized int getInstantPlayTimeoutSec() {
        return Math.max(10, Math.min(90, prefs.getInt("pref_instant_play_timeout_s", 50)));
    }
    public synchronized void setInstantPlayTimeoutSec(int seconds) {
        prefs.edit().putInt("pref_instant_play_timeout_s", seconds).apply();
    }
    public synchronized int getInstantPlayPreferredWaitSec() {
        return Math.max(2, Math.min(30, prefs.getInt("pref_instant_play_preferred_wait_s", 12)));
    }
    public synchronized void setInstantPlayPreferredWaitSec(int seconds) {
        prefs.edit().putInt("pref_instant_play_preferred_wait_s", seconds).apply();
    }

    public synchronized boolean getInstantPlayRequireLang() {
        return prefs.getBoolean("pref_instant_play_require_lang", false);
    }
    public synchronized void setInstantPlayRequireLang(boolean v) {
        prefs.edit().putBoolean("pref_instant_play_require_lang", v).apply();
    }
    private Set<String> getHiddenCatalogsInternal() {
        if (cachedHiddenCatalogs == null) {
            cachedHiddenCatalogs = new HashSet<>(prefs.getStringSet("pref_hidden_catalogs", new HashSet<>()));
        }
        return cachedHiddenCatalogs;
    }

    public synchronized boolean isCatalogHidden(String key) {
        return getHiddenCatalogsInternal().contains(key);
    }

    public synchronized void setCatalogHidden(String key, boolean hidden) {
        Set<String> set = new HashSet<>(getHiddenCatalogsInternal());
        if (hidden) set.add(key);
        else set.remove(key);
        cachedHiddenCatalogs = set;
        prefs.edit().putStringSet("pref_hidden_catalogs", set).apply();
    }

    public synchronized void setManyCatalogsHidden(List<String> keys, boolean hidden) {
        if (keys == null || keys.isEmpty()) return;
        Set<String> set = new HashSet<>(getHiddenCatalogsInternal());
        for (String key : keys) {
            if (hidden) set.add(key);
            else set.remove(key);
        }
        cachedHiddenCatalogs = set;
        prefs.edit().putStringSet("pref_hidden_catalogs", set).apply();
    }

    // ---- Rows on Home: order and deleted rows ----

    public synchronized List<String> getHomeOrder() {
        List<String> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs.getString("pref_home_order", "[]"));
            for (int i = 0; i < arr.length(); i++) out.add(arr.optString(i, ""));
        } catch (Throwable ignored) {}
        return out;
    }

    public synchronized void setHomeOrder(List<String> keys) {
        prefs.edit().putString("pref_home_order", new JSONArray(keys).toString()).apply();
    }

    /** Rows deleted from an addon are tagged with it, so re-adding the addon restores them. */
    public synchronized boolean isRowRemoved(String addonTag, String rowKey) {
        return prefs.getStringSet("pref_removed_rows", new HashSet<>()).contains(addonTag + "|" + rowKey);
    }

    public synchronized void removeRow(String addonTag, String rowKey) {
        Set<String> set = new HashSet<>(prefs.getStringSet("pref_removed_rows", new HashSet<>()));
        set.add(addonTag + "|" + rowKey);
        prefs.edit().putStringSet("pref_removed_rows", set).apply();
    }

    public synchronized void restoreRowsOfAddon(String addonTag) {
        Set<String> set = new HashSet<>(prefs.getStringSet("pref_removed_rows", new HashSet<>()));
        if (set.removeIf(e -> e.startsWith(addonTag + "|"))) {
            prefs.edit().putStringSet("pref_removed_rows", set).apply();
        }
    }

    public synchronized int getRemovedRowsCount() {
        return prefs.getStringSet("pref_removed_rows", new HashSet<>()).size();
    }

    public synchronized void restoreAllRemovedRows() {
        prefs.edit().remove("pref_removed_rows").apply();
    }

    public synchronized boolean getSkipIntro() { return prefs.getBoolean("pref_skip_intro", true); }
    public synchronized void setSkipIntro(boolean v) { prefs.edit().putBoolean("pref_skip_intro", v).apply(); }

    public synchronized boolean isImportHintOff() { return prefs.getBoolean("pref_import_hint_off", false); }
    public synchronized void turnImportHintOff() { prefs.edit().putBoolean("pref_import_hint_off", true).apply(); }

    public synchronized void resetSettings() {
        cachedHiddenCatalogs = new HashSet<>();
        prefs.edit()
            .remove("pref_theme_mode").remove("pref_folder_view")
            .remove("pref_shelf_rows").remove("pref_auto_rotate_hero").remove("pref_hero_rotate")
            .remove("pref_hide_watched").remove("pref_compact_posters")
            .remove("pref_show_poster_titles").remove("pref_show_poster_year")
            .remove("pref_stream_sort").remove("pref_library_sort")
            .remove("pref_double_tap_seek").remove("pref_autoplay_next")
            .remove("pref_remember_progress").remove("pref_auto_external_error")
            .remove("pref_wifi_only_downloads")
            .remove("pref_sub_size").remove("pref_sub_bg").remove("pref_sub_lang")
            .remove("pref_audio_lang").remove("pref_aspect")
            .remove("pref_sub_color").remove("pref_sub_bold").remove("pref_buffer")
            .remove("pref_instant_play").remove("pref_instant_play_scope")
            .remove("pref_instant_play_min_quality").remove("pref_instant_play_qualities")
            .remove("pref_instant_play_max_size_gb").remove("pref_instant_play_max_size_gb_d")
            .remove("pref_instant_play_addon").remove("pref_instant_play_addons")
            .remove("pref_instant_play_wifi_only")
            .remove("pref_instant_play_languages").remove("pref_instant_play_require_lang")
            .remove("pref_hidden_catalogs").remove("pref_home_order")
            .remove("pref_removed_rows").remove("pref_skip_intro")
            .apply();
    }

    public synchronized String exportBackupJson(List<String> addonManifestUrls) {
        return exportBackupJson(addonManifestUrls, null);
    }

    public synchronized String exportBackupJson(List<String> addonManifestUrls, Set<String> disabledAddonUrls) {
        try {
            JSONObject root = new JSONObject();
            root.put("version", 3);
            root.put("exportedAt", System.currentTimeMillis());
            JSONArray addonsArr = new JSONArray();
            if (addonManifestUrls != null) {
                for (String u : addonManifestUrls) {
                    if (u != null && (u.startsWith("https://") || u.startsWith("http://"))) addonsArr.put(u);
                }
            }
            root.put("addons", addonsArr);
            JSONArray disabledArr = new JSONArray();
            if (disabledAddonUrls != null) {
                for (String u : disabledAddonUrls) {
                    if (u != null && (u.startsWith("https://") || u.startsWith("http://"))) disabledArr.put(u);
                }
            }
            root.put("disabledAddons", disabledArr);
            root.put("saved", new JSONObject(prefs.getString(KEY_SAVED, "{}")));
            root.put("progress", new JSONObject(prefs.getString(KEY_PROGRESS, "{}")));
            root.put("importedCollections", new JSONArray(prefs.getString(KEY_IMPORTED_COLLECTIONS, "[]")));
            JSONArray watchedArr = new JSONArray();
            for (String w : prefs.getStringSet(KEY_WATCHED, new HashSet<>())) watchedArr.put(w);
            root.put("watched", watchedArr);

            JSONObject settings = new JSONObject();
            settings.put("themeMode", getThemeMode());
            settings.put("folderView", getFolderView());
            settings.put("shelfRows", getShelfRows());
            settings.put("autoRotateHero", getAutoRotateHero());
            settings.put("hideWatched", getHideWatched());
            settings.put("compactPosters", getCompactPosters());
            settings.put("showPosterTitles", getShowPosterTitles());
            settings.put("showPosterYear", getShowPosterYear());
            settings.put("streamSort", getStreamSort());
            settings.put("librarySort", getLibrarySort());
            settings.put("doubleTapSeekSec", getDoubleTapSeekSec());
            settings.put("autoplayNext", getAutoplayNext());
            settings.put("rememberProgress", getRememberProgress());
            settings.put("autoExternalOnError", getAutoExternalOnError());
            settings.put("wifiOnlyDownloads", getWifiOnlyDownloads());
            settings.put("subSize", getSubSizeIdx());
            settings.put("subColor", getSubColorIdx());
            settings.put("subBold", getSubBold());
            settings.put("subBackground", getSubBackground());
            settings.put("subLang", getSubLang());
            settings.put("audioLang", getAudioLang());
            settings.put("aspect", getAspectMode());
            settings.put("buffer", getBufferMode());
            settings.put("instantPlayEnabled", getInstantPlayEnabled());
            settings.put("instantPlayScope", getInstantPlayScope());
            settings.put("instantPlayMinQuality", getInstantPlayMinQuality());
            settings.put("instantPlayQualities", new JSONArray(getInstantPlayQualities()));
            settings.put("instantPlayMaxSizeGb", getInstantPlayMaxSizeGbDouble());
            settings.put("instantPlayAddon", getInstantPlayAddon());
            settings.put("instantPlayAddons", new JSONArray(getInstantPlayAddons()));
            settings.put("instantPlayWifiOnly", getInstantPlayWifiOnly());
            settings.put("instantPlayLanguages", new JSONArray(getInstantPlayLanguages()));
            settings.put("instantPlayRequireLang", getInstantPlayRequireLang());
            settings.put("instantPlayTimeoutSec", getInstantPlayTimeoutSec());
            settings.put("instantPlayPreferredWaitSec", getInstantPlayPreferredWaitSec());
            settings.put("hiddenCatalogs",
                new JSONArray(getHiddenCatalogsInternal()));
            settings.put("skipIntro", getSkipIntro());
            settings.put("homeOrder", new JSONArray(getHomeOrder()));
            settings.put("removedRows",
                new JSONArray(prefs.getStringSet("pref_removed_rows", new HashSet<>())));
            root.put("settings", settings);
            return root.toString(2);
        } catch (Throwable t) {
            return "{}";
        }
    }

    public synchronized boolean importBackupJson(String rawJson, AddonStore addonStore) {
        if (rawJson == null || rawJson.length() > 4 * 1024 * 1024) return false;
        try {
            JSONObject root = new JSONObject(rawJson);
            SharedPreferences.Editor ed = prefs.edit();
            if (root.has("saved")) {
                ed.putString(KEY_SAVED, root.getJSONObject("saved").toString());
            } else if (root.has("library")) {
                // Web preview backup format: library is an array of LibraryEntry
                JSONArray libArr = root.getJSONArray("library");
                JSONObject savedObj = new JSONObject();
                for (int i = 0; i < libArr.length(); i++) {
                    JSONObject item = libArr.optJSONObject(i);
                    if (item == null) continue;
                    String id = item.optString("id", "").trim();
                    if (id.isEmpty()) continue;
                    String type = item.optString("type", "movie").trim();
                    if (type.isEmpty()) type = "movie";
                    JSONObject s = new JSONObject();
                    s.put("id", id);
                    s.put("type", type);
                    s.put("name", item.optString("name", ""));
                    s.put("poster", item.optString("poster", ""));
                    s.put("year", item.optString("year", ""));
                    s.put("rating", item.optString("imdbRating", item.optString("rating", "")));
                    s.put("savedAt", item.optLong("savedAt", System.currentTimeMillis()));
                    savedObj.put(savedKey(id, type), s);
                }
                ed.putString(KEY_SAVED, savedObj.toString());
            }
            if (root.has("progress")) {
                ed.putString(KEY_PROGRESS, root.getJSONObject("progress").toString());
            } else if (root.has("progressList")) {
                // Web preview backup format: progressList stores seconds
                JSONArray pArr = root.getJSONArray("progressList");
                JSONObject pObj = new JSONObject();
                for (int i = 0; i < pArr.length(); i++) {
                    JSONObject item = pArr.optJSONObject(i);
                    if (item == null) continue;
                    String vId = item.optString("videoId", item.optString("metaId", "")).trim();
                    if (vId.isEmpty()) continue;
                    JSONObject p = new JSONObject();
                    p.put("metaId", item.optString("metaId", vId));
                    p.put("videoId", vId);
                    p.put("type", item.optString("type", "movie"));
                    p.put("name", item.optString("name", ""));
                    p.put("poster", item.optString("poster", ""));
                    p.put("episodeLabel", item.optString("episodeLabel", ""));
                    p.put("positionMs", Math.round(item.optDouble("positionSec", 0.0) * 1000.0));
                    p.put("durationMs", Math.round(item.optDouble("durationSec", 0.0) * 1000.0));
                    p.put("updatedAt", item.optLong("updatedAt", System.currentTimeMillis()));
                    pObj.put(vId, p);
                }
                ed.putString(KEY_PROGRESS, pObj.toString());
            }
            if (root.has("watched")) {
                JSONArray wArr = root.getJSONArray("watched");
                Set<String> wSet = new HashSet<>();
                for (int i = 0; i < wArr.length(); i++) {
                    String id = wArr.optString(i, "");
                    if (!id.isEmpty()) wSet.add(id);
                }
                ed.putStringSet(KEY_WATCHED, wSet);
            } else if (root.has("watchedIds")) {
                // Web preview backup format: watchedIds is a map of videoId -> boolean
                JSONObject wMap = root.getJSONObject("watchedIds");
                Set<String> wSet = new HashSet<>();
                Iterator<String> keys = wMap.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    if (k != null && !k.isEmpty() && wMap.optBoolean(k, false)) wSet.add(k);
                }
                ed.putStringSet(KEY_WATCHED, wSet);
            }
            if (root.has("importedCollections")) {
                JSONArray icArr = root.getJSONArray("importedCollections");
                ed.putString(KEY_IMPORTED_COLLECTIONS, icArr.toString());
                cachedImportedCollections = null;
            }
            ed.apply();
            cachedSaved = null;
            cachedProgress = null;
            cachedWatched = null;

            JSONObject settings = root.optJSONObject("settings");
            if (settings == null) settings = root.optJSONObject("layoutPrefs");
            if (settings != null) {
                setThemeMode(settings.optString("themeMode", "auto"));
                setFolderView(settings.optString("folderView", "auto"));
                setShelfRows(settings.optInt("shelfRows", 1));
                setAutoRotateHero(settings.optBoolean("autoRotateHero", true));
                setHideWatched(settings.optBoolean("hideWatched", false));
                if (settings.has("compactPosters")) {
                    setCompactPosters(settings.optBoolean("compactPosters", false));
                } else if (settings.has("posterSize")) {
                    setCompactPosters("compact".equalsIgnoreCase(settings.optString("posterSize", "normal")));
                } else {
                    setCompactPosters(false);
                }
                setShowPosterTitles(settings.optBoolean("showPosterTitles", true));
                setShowPosterYear(settings.optBoolean("showPosterYear", true));
                setStreamSort(settings.optString("streamSort", "quality"));
                setLibrarySort(settings.optString("librarySort", "recent"));
                setDoubleTapSeekSec(settings.optInt("doubleTapSeekSec", 10));
                setAutoplayNext(settings.optBoolean("autoplayNext", true));
                setRememberProgress(settings.optBoolean("rememberProgress", true));
                setAutoExternalOnError(settings.optBoolean("autoExternalOnError", false));
                setWifiOnlyDownloads(settings.optBoolean("wifiOnlyDownloads", true));
                setSubSizeIdx(settings.has("subSize") ? settings.optInt("subSize", 1) : settings.optInt("subSizeIdx", 1));
                setSubColorIdx(settings.has("subColor") ? settings.optInt("subColor", 0) : settings.optInt("subColorIdx", 0));
                setSubBold(settings.optBoolean("subBold", false));
                setSubBackground(settings.optBoolean("subBackground", true));
                setSubLang(settings.optString("subLang", ""));
                setAudioLang(settings.optString("audioLang", ""));
                setAspectMode(settings.has("aspect") ? settings.optInt("aspect", 0) : settings.optInt("aspectMode", 0));
                setBufferMode(settings.has("buffer") ? settings.optInt("buffer", 1) : settings.optInt("bufferMode", 1));
                setInstantPlayEnabled(settings.optBoolean("instantPlayEnabled", false));
                setInstantPlayScope(settings.optString("instantPlayScope", "continue"));
                setInstantPlayMinQuality(settings.optString("instantPlayMinQuality", "any"));
                JSONArray ipQualities = settings.optJSONArray("instantPlayQualities");
                if (ipQualities != null) {
                    List<String> qList = new ArrayList<>();
                    for (int i = 0; i < ipQualities.length(); i++) {
                        String qItem = ipQualities.optString(i, "");
                        if (!qItem.isEmpty()) qList.add(qItem);
                    }
                    setInstantPlayQualities(qList);
                } else {
                    prefs.edit().remove("pref_instant_play_qualities").apply();
                }
                setInstantPlayMaxSizeGbDouble(settings.optDouble("instantPlayMaxSizeGb", 0.0));
                JSONArray ipAddons = settings.optJSONArray("instantPlayAddons");
                if (ipAddons != null) {
                    List<String> aList = new ArrayList<>();
                    for (int i = 0; i < ipAddons.length(); i++) {
                        String aItem = ipAddons.optString(i, "");
                        if (!aItem.isEmpty()) aList.add(aItem);
                    }
                    setInstantPlayAddons(aList);
                } else {
                    setInstantPlayAddon(settings.optString("instantPlayAddon", ""));
                }
                setInstantPlayWifiOnly(settings.optBoolean("instantPlayWifiOnly", false));
                JSONArray ipLangs = settings.optJSONArray("instantPlayLanguages");
                if (ipLangs != null) {
                    List<String> lList = new ArrayList<>();
                    for (int i = 0; i < ipLangs.length(); i++) {
                        String lItem = ipLangs.optString(i, "");
                        if (!lItem.isEmpty()) lList.add(lItem);
                    }
                    setInstantPlayLanguages(lList);
                } else {
                    prefs.edit().remove("pref_instant_play_languages").apply();
                }
                setInstantPlayRequireLang(settings.optBoolean("instantPlayRequireLang", false));
                setInstantPlayTimeoutSec(settings.optInt("instantPlayTimeoutSec", 50));
                setInstantPlayPreferredWaitSec(settings.optInt("instantPlayPreferredWaitSec", 12));
                setSkipIntro(settings.optBoolean("skipIntro", true));
                JSONArray order = settings.optJSONArray("homeOrder");
                if (order != null) prefs.edit().putString("pref_home_order", order.toString()).apply();
                JSONArray removed = settings.optJSONArray("removedRows");
                if (removed != null) {
                    Set<String> rows = new HashSet<>();
                    for (int i = 0; i < removed.length(); i++) rows.add(removed.optString(i, ""));
                    prefs.edit().putStringSet("pref_removed_rows", rows).apply();
                }
                JSONArray hidden = settings.optJSONArray("hiddenCatalogs");
                if (hidden != null) {
                    Set<String> keys = new HashSet<>();
                    for (int i = 0; i < hidden.length(); i++) keys.add(hidden.optString(i, ""));
                    cachedHiddenCatalogs = keys;
                    prefs.edit().putStringSet("pref_hidden_catalogs", keys).apply();
                }
            }

            if (addonStore != null && root.has("addons")) {
                JSONArray arr = root.getJSONArray("addons");
                Set<String> webDisabled = new HashSet<>();
                for (int i = 0; i < arr.length(); i++) {
                    Object entry = arr.opt(i);
                    String url = "";
                    boolean enabled = true;
                    if (entry instanceof String) {
                        url = ((String) entry).trim();
                    } else if (entry instanceof JSONObject) {
                        JSONObject ao = (JSONObject) entry;
                        url = ao.optString("manifestUrl", "").trim();
                        enabled = ao.optBoolean("enabled", true);
                    }
                    if (url.startsWith("https://") || url.startsWith("http://") || url.startsWith("stremio://")) {
                        addonStore.addManifestUrl(url);
                        if (!enabled) webDisabled.add(url);
                    }
                }
                JSONArray disabledArr = root.optJSONArray("disabledAddons");
                if (disabledArr != null) {
                    for (int i = 0; i < disabledArr.length(); i++) {
                        String u = disabledArr.optString(i, "").trim();
                        if (!u.isEmpty()) addonStore.setEnabled(u, false);
                    }
                }
                for (String u : webDisabled) {
                    addonStore.setEnabled(u, false);
                }
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    // ==================== TUBESTREAM / ADDON COLLECTIONS ====================
    public synchronized List<AddonCollectionGroup> getImportedCollectionGroups() {
        if (cachedImportedCollections != null) return cachedImportedCollections;
        List<AddonCollectionGroup> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY_IMPORTED_COLLECTIONS, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject go = arr.optJSONObject(i);
                if (go == null) continue;
                AddonCollectionGroup g = new AddonCollectionGroup();
                g.id = go.optString("id", "grp_" + i);
                g.title = go.optString("title", "Collections");
                g.source = go.optString("source", "imported");
                g.addonManifestUrl = go.optString("addonManifestUrl", "");
                g.pinToTop = go.optBoolean("pinToTop", false);
                g.viewMode = go.optString("viewMode", "");
                g.showAllTab = go.optBoolean("showAllTab", true);
                JSONArray fa = go.optJSONArray("folders");
                if (fa != null) {
                    for (int j = 0; j < fa.length(); j++) {
                        AddonCollectionFolder f = parseCollectionFolder(fa.optJSONObject(j), g.addonManifestUrl);
                        if (f != null) g.folders.add(f);
                    }
                }
                if (!g.folders.isEmpty()) out.add(g);
            }
        } catch (Throwable ignored) {}
        cachedImportedCollections = out;
        return out;
    }

    public synchronized void addImportedCollectionGroups(List<AddonCollectionGroup> groups) {
        if (groups == null || groups.isEmpty()) return;
        List<AddonCollectionGroup> existing = new ArrayList<>(getImportedCollectionGroups());
        for (AddonCollectionGroup g : groups) {
            if (g == null || g.folders.isEmpty()) continue;
            existing.removeIf(e -> e.id != null && e.id.equals(g.id));
            existing.add(g);
        }
        saveImportedCollectionGroups(existing);
    }

    public synchronized void removeImportedCollectionGroup(String groupId) {
        if (groupId == null) return;
        List<AddonCollectionGroup> existing = new ArrayList<>(getImportedCollectionGroups());
        existing.removeIf(e -> groupId.equals(e.id));
        saveImportedCollectionGroups(existing);
    }

    private void saveImportedCollectionGroups(List<AddonCollectionGroup> list) {
        cachedImportedCollections = list;
        try {
            JSONArray arr = new JSONArray();
            for (AddonCollectionGroup g : list) {
                JSONObject go = new JSONObject();
                go.put("id", g.id);
                go.put("title", g.title);
                go.put("source", g.source != null ? g.source : "imported");
                go.put("addonManifestUrl", g.addonManifestUrl != null ? g.addonManifestUrl : "");
                go.put("pinToTop", g.pinToTop);
                go.put("viewMode", g.viewMode != null ? g.viewMode : "");
                go.put("showAllTab", g.showAllTab);
                JSONArray fa = new JSONArray();
                for (AddonCollectionFolder f : g.folders) {
                    JSONObject fo = new JSONObject();
                    fo.put("id", f.id);
                    fo.put("title", f.title);
                    fo.put("hideTitle", f.hideTitle);
                    fo.put("tileShape", f.tileShape != null ? f.tileShape : "LANDSCAPE");
                    fo.put("coverImageUrl", f.coverImageUrl != null ? f.coverImageUrl : "");
                    fo.put("coverEmoji", f.coverEmoji != null ? f.coverEmoji : "");
                    fo.put("focusGifUrl", f.focusGifUrl != null ? f.focusGifUrl : "");
                    fo.put("focusGifEnabled", f.focusGifEnabled);
                    fo.put("heroBackdropUrl", f.heroBackdropUrl != null ? f.heroBackdropUrl : "");
                    fo.put("addonManifestUrl", f.addonManifestUrl != null ? f.addonManifestUrl : "");
                    fo.put("description", f.description != null ? f.description : "");
                    JSONArray sa = new JSONArray();
                    for (CatalogSourceRef s : f.sources) {
                        JSONObject so = new JSONObject();
                        so.put("addonId", s.addonId != null ? s.addonId : "");
                        so.put("addonUrl", s.addonUrl != null ? s.addonUrl : "");
                        so.put("catalogId", s.catalogId != null ? s.catalogId : "");
                        so.put("type", s.type != null ? s.type : "movie");
                        so.put("label", s.label != null ? s.label : "");
                        so.put("genre", s.genre != null ? s.genre : "");
                        sa.put(so);
                    }
                    fo.put("catalogSources", sa);
                    fa.put(fo);
                }
                go.put("folders", fa);
                arr.put(go);
            }
            prefs.edit().putString(KEY_IMPORTED_COLLECTIONS, arr.toString()).apply();
        } catch (Throwable ignored) {}
    }

    /**
     * Parses Nuvio / Xperience collection JSON in all common layouts:
     *   1) Top-level array of groups (with "folders") or flat folder objects
     *   2) Object with "collections" / "nuvioCollections" / "homeCollections" / "collectionGroups"
     *   3) Object with "folders"
     *   4) Object with "behaviorHints" / "data" / "payload" / "result" (object OR array) wrappers
     */
    public static List<AddonCollectionGroup> parseNuvioCollectionsJson(
        String rawJson, String fallbackTitle, String fallbackAddonUrl, String sourceTag
    ) {
        List<AddonCollectionGroup> groups = new ArrayList<>();
        if (rawJson == null || rawJson.trim().isEmpty()) return groups;
        String trimmed = rawJson.trim();
        try {
            if (trimmed.startsWith("[")) {
                parseArrayAsGroupsOrFolders(new JSONArray(trimmed), fallbackTitle, fallbackAddonUrl, sourceTag, groups);
                return groups;
            }
            JSONObject obj = new JSONObject(trimmed);
            parseCollectionsFromObject(obj, fallbackTitle, fallbackAddonUrl, sourceTag, groups);
            if (groups.isEmpty()) {
                String[] wrapperKeys = {"behaviorHints", "data", "payload", "result"};
                for (String wk : wrapperKeys) {
                    JSONObject wObj = obj.optJSONObject(wk);
                    if (wObj != null) {
                        parseCollectionsFromObject(wObj, fallbackTitle, fallbackAddonUrl, sourceTag, groups);
                        if (!groups.isEmpty()) break;
                    }
                    JSONArray wArr = obj.optJSONArray(wk);
                    if (wArr != null && wArr.length() > 0) {
                        parseArrayAsGroupsOrFolders(wArr, fallbackTitle, fallbackAddonUrl, sourceTag, groups);
                        if (!groups.isEmpty()) break;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return groups;
    }

    private static void parseArrayAsGroupsOrFolders(
        JSONArray arr, String fallbackTitle, String fallbackAddonUrl, String sourceTag,
        List<AddonCollectionGroup> out
    ) {
        boolean hasNestedFolders = false;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject item = arr.optJSONObject(i);
            if (item != null && item.optJSONArray("folders") != null) {
                hasNestedFolders = true;
                break;
            }
        }
        if (hasNestedFolders) {
            parseCollectionGroupsArray(arr, fallbackTitle, fallbackAddonUrl, sourceTag, out);
        } else {
            AddonCollectionGroup g = parseGroupOrFoldersArray(arr, fallbackTitle, fallbackAddonUrl, sourceTag);
            if (g != null && !g.folders.isEmpty()) out.add(g);
        }
    }

    private static void parseCollectionsFromObject(
        JSONObject obj, String fallbackTitle, String fallbackAddonUrl, String sourceTag,
        List<AddonCollectionGroup> out
    ) {
        if (obj == null) return;
        String[] groupKeys = {
            "collections", "nuvioCollections", "homeCollections", "collectionGroups",
            "categories", "rows", "metas"
        };
        for (String key : groupKeys) {
            JSONArray cols = obj.optJSONArray(key);
            if (cols != null && cols.length() > 0) {
                parseArrayAsGroupsOrFolders(cols, fallbackTitle, fallbackAddonUrl, sourceTag, out);
                if (!out.isEmpty()) return;
            }
            // Handle single wrapped object e.g. { "collections": { "title": "Streaming", "folders": [...] } }
            JSONObject singleCol = obj.optJSONObject(key);
            if (singleCol != null) {
                parseCollectionsFromObject(singleCol, fallbackTitle, fallbackAddonUrl, sourceTag, out);
                if (!out.isEmpty()) return;
            }
        }
        JSONArray folders = obj.optJSONArray("folders");
        if (folders != null && folders.length() > 0) {
            String gTitle = obj.optString("title", obj.optString("name", fallbackTitle));
            AddonCollectionGroup g = parseGroupOrFoldersArray(folders, gTitle, fallbackAddonUrl, sourceTag);
            g.pinToTop = obj.optBoolean("pinToTop", obj.optBoolean("pin_to_top", false));
            g.viewMode = firstNonEmpty(obj, "viewMode", "view_mode");
            g.showAllTab = obj.optBoolean("showAllTab", true);
            String gId = obj.optString("id", "").trim();
            if (!gId.isEmpty()) g.id = gId;
            if (!g.folders.isEmpty()) out.add(g);
        }
    }

    private static void parseCollectionGroupsArray(
        JSONArray cols, String fallbackTitle, String fallbackAddonUrl, String sourceTag,
        List<AddonCollectionGroup> out
    ) {
        for (int i = 0; i < cols.length(); i++) {
            JSONObject go = cols.optJSONObject(i);
            if (go == null) continue;
            JSONArray fa = go.optJSONArray("folders");
            if (fa == null || fa.length() == 0) continue;
            String gTitle = go.optString("title", go.optString("name", fallbackTitle));
            AddonCollectionGroup g = new AddonCollectionGroup();
            String gId = go.optString("id", "").trim();
            String safeAddon = fallbackAddonUrl != null ? fallbackAddonUrl : "";
            g.id = !gId.isEmpty() ? gId : "col_" + safeIdHash(gTitle + "|" + safeAddon + "|" + i);
            g.title = gTitle;
            g.source = sourceTag;
            g.addonManifestUrl = safeAddon;
            g.pinToTop = go.optBoolean("pinToTop", go.optBoolean("pin_to_top", false));
            g.viewMode = firstNonEmpty(go, "viewMode", "view_mode");
            g.showAllTab = go.optBoolean("showAllTab", true);
            for (int j = 0; j < fa.length(); j++) {
                AddonCollectionFolder f = parseCollectionFolder(fa.optJSONObject(j), g.addonManifestUrl);
                if (f != null) g.folders.add(f);
            }
            if (!g.folders.isEmpty()) out.add(g);
        }
    }

    private static int safeIdHash(String value) {
        return (value != null ? value.hashCode() : 0) & 0x7fffffff;
    }

    private static String resolveRelativeUrl(String baseManifestUrl, String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty() || !rawUrl.startsWith("/") || baseManifestUrl == null || baseManifestUrl.isEmpty()) {
            return rawUrl != null ? rawUrl : "";
        }
        try {
            java.net.URL base = new java.net.URL(baseManifestUrl);
            return new java.net.URL(base, rawUrl).toString();
        } catch (Throwable ignored) {
            return rawUrl;
        }
    }

    private static AddonCollectionGroup parseGroupOrFoldersArray(
        JSONArray arr, String title, String fallbackAddonUrl, String sourceTag
    ) {
        AddonCollectionGroup g = new AddonCollectionGroup();
        String safeTitle = (title != null && !title.trim().isEmpty()) ? title.trim() : "Collections";
        g.title = safeTitle;
        g.id = sourceTag + "_" + safeIdHash(safeTitle + "|" + (fallbackAddonUrl != null ? fallbackAddonUrl : ""));
        g.source = sourceTag;
        g.addonManifestUrl = fallbackAddonUrl != null ? fallbackAddonUrl : "";
        for (int i = 0; i < arr.length(); i++) {
            AddonCollectionFolder f = parseCollectionFolder(arr.optJSONObject(i), g.addonManifestUrl);
            if (f != null) g.folders.add(f);
        }
        return g;
    }

    public static AddonCollectionFolder parseCollectionFolder(JSONObject fo, String fallbackAddonUrl) {
        if (fo == null) return null;
        JSONObject bh = fo.optJSONObject("behaviorHints");
        String title = firstNonEmpty(fo, "title", "name");
        String id = firstNonEmpty(fo, "id");
        if (title.isEmpty() && id.isEmpty()) return null;

        AddonCollectionFolder f = new AddonCollectionFolder();
        f.id = !id.isEmpty() ? id : "fld_" + safeIdHash(title);
        f.title = !title.isEmpty() ? title : id;
        f.hideTitle = fo.optBoolean("hideTitle",
            fo.optBoolean("hide_title", bh != null && bh.optBoolean("hideTitle", false)));
        String shape = firstNonEmpty(fo, "tileShape", "tile_shape", "posterShape", "poster_shape");
        if (shape.isEmpty() && bh != null) {
            shape = firstNonEmpty(bh, "tileShape", "tile_shape", "posterShape", "poster_shape");
        }
        f.tileShape = (shape.isEmpty() ? "LANDSCAPE" : shape).toUpperCase(java.util.Locale.US);
        if ("WIDE".equals(f.tileShape)) f.tileShape = "LANDSCAPE"; // Nuvio's name for it
        f.coverImageUrl = firstNonEmpty(fo,
            "coverImageUrl", "cover_image_url", "coverImage", "cover_image",
            "coverUrl", "cover_url", "cover",
            "poster", "background", "imageUrl", "image_url", "image",
            "thumbnail", "banner", "artworkUrl", "logoUrl", "logo_url", "logo"
        );
        if (f.coverImageUrl.isEmpty() && bh != null) {
            f.coverImageUrl = firstNonEmpty(bh,
                "coverImageUrl", "cover_image_url", "coverImage", "coverUrl", "poster", "image", "logo"
            );
        }
        f.coverEmoji = firstNonEmpty(fo, "coverEmoji", "cover_emoji", "emoji");
        f.focusGifUrl = firstNonEmpty(fo, "focusGifUrl", "focus_gif_url");
        f.focusGifEnabled = fo.optBoolean("focusGifEnabled", true);
        f.heroBackdropUrl = firstNonEmpty(fo, "heroBackdropUrl", "hero_backdrop_url");
        f.description = firstNonEmpty(fo, "description");
        f.addonManifestUrl = firstNonEmpty(fo, "addonManifestUrl", "addon_manifest_url", "manifestUrl", "manifest_url");
        if (f.addonManifestUrl.isEmpty()) {
            f.addonManifestUrl = fallbackAddonUrl != null ? fallbackAddonUrl : "";
        }

        // Resolve relative cover/gif/backdrop URLs against addon origin when possible
        f.coverImageUrl = resolveRelativeUrl(f.addonManifestUrl, f.coverImageUrl);
        f.focusGifUrl = resolveRelativeUrl(f.addonManifestUrl, f.focusGifUrl);
        f.heroBackdropUrl = resolveRelativeUrl(f.addonManifestUrl, f.heroBackdropUrl);

        JSONArray srcArr = firstArray(fo,
            "catalogSources", "catalog_sources", "sources", "catalogs", "lists", "items", "refs"
        );
        if (srcArr == null && bh != null) {
            srcArr = firstArray(bh,
                "catalogSources", "catalog_sources", "sources", "catalogs", "lists", "refs"
            );
        }
        if (srcArr != null) {
            for (int i = 0; i < srcArr.length(); i++) {
                JSONObject itemObj = srcArr.optJSONObject(i);
                CatalogSourceRef ref;
                if (itemObj != null) {
                    ref = parseCatalogSourceRef(itemObj);
                } else {
                    ref = parseCatalogSourceString(srcArr.optString(i, ""));
                }
                if (ref != null) f.sources.add(ref);
            }
        } else {
            JSONObject singleSrc = fo.optJSONObject("catalogSource");
            if (singleSrc == null) singleSrc = fo.optJSONObject("catalog_source");
            if (singleSrc == null && bh != null) singleSrc = bh.optJSONObject("catalogSource");
            if (singleSrc != null) {
                CatalogSourceRef ref = parseCatalogSourceRef(singleSrc);
                if (ref != null) f.sources.add(ref);
            } else if (!firstNonEmpty(fo, "catalogId", "catalog_id").isEmpty()) {
                CatalogSourceRef ref = parseCatalogSourceRef(fo);
                if (ref != null) f.sources.add(ref);
            }
        }
        if (f.sources.isEmpty()) return null;
        return f;
    }

    private static CatalogSourceRef parseCatalogSourceRef(JSONObject so) {
        if (so == null) return null;
        String catId = firstNonEmpty(so, "catalogId", "catalog_id", "catalog", "listId", "id");
        if (catId.isEmpty()) return null;
        CatalogSourceRef ref = new CatalogSourceRef();
        ref.addonId = firstNonEmpty(so, "addonId", "addon_id");
        ref.addonUrl = firstNonEmpty(so, "addonUrl", "addon_url", "manifestUrl", "manifest_url", "url");
        ref.catalogId = catId;
        ref.type = firstNonEmpty(so, "type", "mediaType", "media_type");
        ref.label = firstNonEmpty(so, "label", "name", "title");
        if (ref.type.isEmpty()) ref.type = "all";
        String genre = firstNonEmpty(so, "genre");
        ref.genre = "none".equalsIgnoreCase(genre) ? "" : genre;
        return ref;
    }

    private static CatalogSourceRef parseCatalogSourceString(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.isEmpty()) return null;
        CatalogSourceRef ref = new CatalogSourceRef();
        String[] parts = s.split(":");
        if (parts.length >= 3) {
            ref.addonId = parts[0].trim();
            ref.type = parts[1].trim();
            ref.catalogId = parts[2].trim();
        } else if (parts.length == 2) {
            ref.type = parts[0].trim();
            ref.catalogId = parts[1].trim();
        } else {
            ref.type = "all";
            ref.catalogId = s;
        }
        if (ref.catalogId.isEmpty()) return null;
        if (ref.type.isEmpty()) ref.type = "all";
        ref.label = "";
        ref.addonUrl = "";
        if (ref.addonId == null) ref.addonId = "";
        return ref;
    }

    private static JSONArray firstArray(JSONObject obj, String... keys) {
        for (String k : keys) {
            JSONArray a = obj.optJSONArray(k);
            if (a != null && a.length() > 0) return a;
        }
        return null;
    }

    private static String firstNonEmpty(JSONObject obj, String... keys) {
        for (String k : keys) {
            if (!obj.has(k) || obj.isNull(k)) continue;
            String v = obj.optString(k, "").trim();
            if (!v.isEmpty()) return v;
        }
        return "";
    }
}
