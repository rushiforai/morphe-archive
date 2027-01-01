package app.laftel.extension.player;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.WeakHashMap;

import app.laftel.extension.settings.JsonBackup;
import app.laftel.extension.settings.PatchSettings;
import app.laftel.extension.shared.Utils;

/**
 * Playback position bookmarks (Playback bookmarks patch): whole seconds, saved per episode.
 *
 * <p>The episode is the item id of the {@code PlaybackSource} that JS last set on the player
 * ({@link #onSourceSet}). Bookmarks keep the order they were added in, so a long press of the
 * floating button removes the latest; lists show them by time.
 *
 * <p>Stored as one JSON document in its own preferences file; the same document is what the
 * import/export popup shows and saves ({@link #toJson}, {@link #replace}).
 */
@SuppressWarnings("unused")
public final class Bookmarks {

    /** Must match PATCH_NAME in PlaybackBookmarksPatch.kt. */
    public static final String PATCH_NAME = "Playback bookmarks";

    /** The floating button (also switched from the player's top bar). Off until switched on. */
    private static final String PREF_BUTTON = "bookmark.button";
    /** The list below the episode list of the portrait player page. */
    private static final String PREF_PORTRAIT = "bookmark.portrait_list";
    /** The list on the moment editor. */
    private static final String PREF_MOMENT = "bookmark.moment";

    /** Milliseconds without input until the floating button fades; {@link #IDLE_NEVER}: it does not. */
    private static final String PREF_IDLE_DELAY = "bookmark.idle_delay";
    /** How transparent it is then, percent. */
    private static final String PREF_IDLE_TRANSPARENCY = "bookmark.idle_transparency";

    public static final int IDLE_NEVER = 0;
    /** Choices for the settings screen; the first one is the default. */
    public static final int[] IDLE_DELAYS = {5000, 1000, 2000, 3000, 10000, 15000, 30000, 60000, IDLE_NEVER};
    public static final int[] IDLE_TRANSPARENCIES = {80, 30, 40, 50, 60, 70, 90, 100};

    private static final String STORE_NAME = "laftel_patches_bookmarks";
    private static final String STORE_KEY = "data";

    static final String FORMAT = "laftel-patches-bookmarks";
    static final int FORMAT_VERSION = 1;

    private static volatile Boolean available;

    /** Episode id -> entry, in the order episodes were first bookmarked. Guarded by the class. */
    private static Map<String, Entry> episodes;
    /** Bumped on every change; views rebuild when it differs from what they show. */
    private static volatile int version;

    /** Episode of each player view; the player that last got a source. */
    private static final Map<Object, String> playerEpisodes = new WeakHashMap<>();
    private static WeakReference<Object> lastPlayer = new WeakReference<>(null);
    private static String lastEpisode;

    private static final class Entry {
        String title;
        /** Whole seconds, in the order they were added. */
        final List<Integer> seconds = new ArrayList<>();
        long updated;
    }

    private Bookmarks() {
    }

    // ---- settings ----

    /** Whether the Playback bookmarks patch was applied to this app. */
    public static boolean isAvailable() {
        Boolean value = available;
        if (value == null) {
            value = PatchSettings.getAppliedPatchList().contains(PATCH_NAME);
            available = value;
        }
        return value;
    }

    public static boolean isButtonOn() {
        return get(PREF_BUTTON, false);
    }

    public static boolean setButtonOn(boolean on) {
        // Only the floating button changes: the overlay rows are not rebuilt (review #8).
        if (!set(PREF_BUTTON, on, false, false)) return false;
        Utils.runOnMainThread(BookmarkFloat::updateAll);
        return true;
    }

    public static boolean isPortraitListOn() {
        return get(PREF_PORTRAIT, true);
    }

    public static boolean setPortraitListOn(boolean on) {
        return set(PREF_PORTRAIT, on, true, true);
    }

    public static boolean isMomentOn() {
        return get(PREF_MOMENT, true);
    }

    public static boolean setMomentOn(boolean on) {
        return set(PREF_MOMENT, on, true, false);
    }

    public static int getIdleDelay() {
        return get(PREF_IDLE_DELAY, IDLE_DELAYS);
    }

    public static boolean setIdleDelay(int value) {
        return setIdle(PREF_IDLE_DELAY, IDLE_DELAYS, value);
    }

    public static int getIdleTransparency() {
        return get(PREF_IDLE_TRANSPARENCY, IDLE_TRANSPARENCIES);
    }

    public static boolean setIdleTransparency(int value) {
        return setIdle(PREF_IDLE_TRANSPARENCY, IDLE_TRANSPARENCIES, value);
    }

    public static String describeIdleDelay(int value) {
        return value == IDLE_NEVER ? "사용 안 함" : value / 1000 + "초";
    }

    public static String describeIdleTransparency(int value) {
        return value == 100 ? "100% (보이지 않음)" : value + "%";
    }

    /** The saved value if it is one of the choices, else the default (the first). */
    private static int get(String key, int[] choices) {
        SharedPreferences prefs = PatchSettings.prefs();
        int value = prefs == null ? choices[0] : prefs.getInt(key, choices[0]);
        for (int choice : choices) if (choice == value) return value;
        return choices[0];
    }

    private static boolean setIdle(String key, int[] choices, int value) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        int previous = get(key, choices);
        if (!prefs.edit().putInt(key, value).commit()) {
            // commit() changes the in-memory value even when the write fails; keep the old one.
            prefs.edit().putInt(key, previous).apply();
            return false;
        }
        Utils.runOnMainThread(BookmarkFloat::wakeAll);
        return true;
    }

    private static boolean get(String key, boolean defaultValue) {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs == null ? defaultValue : prefs.getBoolean(key, defaultValue);
    }

    private static boolean set(String key, boolean on, boolean defaultValue, boolean rebuildOverlay) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        boolean previous = prefs.getBoolean(key, defaultValue);
        if (!prefs.edit().putBoolean(key, on).commit()) {
            // commit() changes the in-memory value even when the write fails; keep the old one.
            prefs.edit().putBoolean(key, previous).apply();
            return false;
        }
        changed();
        if (rebuildOverlay) PlayerOverlay.refreshAll();
        return true;
    }

    /** What the overlay rows are built from (see PlayerOverlay.Host#layoutKey). */
    static int layoutKey() {
        if (!isAvailable()) return 0;
        return 1 + (isPortraitListOn() ? 2 : 0);
    }

    // ---- injection ----

    /** Whether an item id is an episode's: digits only. */
    static boolean isEpisodeId(String id) {
        if (id.isEmpty() || id.length() > 18) return false;
        for (int i = 0; i < id.length(); i++) {
            char c = id.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    /**
     * Injection point: start of {@code LaftelPlayerView.setSource(PlaybackSource)}.
     *
     * @param player the player view.
     * @param source the new source (implements {@link PlaybackSourceAccess}), or null.
     */
    public static void onSourceSet(Object player, Object source) {
        try {
            String episode = null;
            boolean episodePlayer = true;
            if (source instanceof PlaybackSourceAccess) {
                PlaybackSourceAccess access = (PlaybackSourceAccess) source;
                episode = access.patch_getItemId();
                if (episode != null && episode.isEmpty()) episode = null;
                // Live TV has no seek bar and no episode: its item id is the channel name
                // ("aniplus"), with no content id. Episodes have numeric ids (99565).
                if (episode != null && !isEpisodeId(episode)) {
                    Utils.logDebug("Bookmarks: not an episode, no bookmarks: " + episode
                            + " (content " + access.patch_getContentId() + ")");
                    episode = null;
                }
                // The premiere (같이보기) has numeric ids too ("67"), but the app offers no seeking
                // there. The episode is still kept for the view: episodeOf checks the config on
                // every use, because the order of the config and source props is not known
                // (unverified), so the config may still be the default here.
                episodePlayer = isEpisodePlayer(player);
                String previous;
                synchronized (Bookmarks.class) {
                    previous = playerEpisodes.get(player);
                }
                if (episode != null && !episodePlayer) {
                    Utils.logDebug("Bookmarks: premiere or live player (no OS media controls), no bookmarks: "
                            + episode + " (content " + access.patch_getContentId() + ")");
                } else if (episode != null && !episode.equals(previous)) {
                    Utils.logDebug("Bookmarks: episode " + episode + " (content " + access.patch_getContentId() + ")");
                }
            } else if (source != null) {
                Utils.logException("Bookmarks: unexpected source " + source.getClass().getName(),
                        new IllegalStateException());
            }
            synchronized (Bookmarks.class) {
                if (episode == null) {
                    playerEpisodes.remove(player);
                } else {
                    playerEpisodes.put(player, episode);
                    if (episodePlayer) {
                        lastPlayer = new WeakReference<>(player);
                        lastEpisode = episode;
                    }
                }
            }
            changed();
        } catch (Throwable ex) {
            Utils.logException("Bookmarks: onSourceSet failure", ex);
        }
    }

    /** The episode the player view shows, or null. */
    static synchronized String episodeOf(Object player) {
        if (player == null || !isEpisodePlayer(player)) return null;
        return playerEpisodes.get(player);
    }

    /**
     * Whether the player view plays a VOD episode, streaming or downloaded. JS turns the OS media
     * controls off only for the premiere (같이보기) and live TV players
     * (docs/analysis/findings/2026-12-19-premiere-player.md §4); VOD keeps the default, on.
     */
    private static boolean isEpisodePlayer(Object player) {
        if (!(player instanceof PlayerAccess)) return true;
        try {
            return ((PlayerAccess) player).patch_hasOsMediaControls();
        } catch (Throwable ex) {
            Utils.logException("Bookmarks: player config check failure", ex);
            return true;
        }
    }

    /**
     * The episode of the player that last got a source, while that player view is still alive
     * (the moment editor is opened from the player page, which stays below it). Null otherwise.
     */
    public static synchronized String lastPlayedEpisode() {
        Object player = lastPlayer.get();
        if (player == null || !isEpisodePlayer(player)) return null;
        return playerEpisodes.get(player) != null ? lastEpisode : null;
    }

    // ---- store ----

    public static int version() {
        return version;
    }

    private static void changed() {
        version++;
    }

    private static synchronized Map<String, Entry> store() {
        if (episodes != null) return episodes;
        episodes = new LinkedHashMap<>();
        SharedPreferences prefs = storePrefs();
        String raw = prefs == null ? null : prefs.getString(STORE_KEY, null);
        if (raw != null) {
            try {
                JSONObject root = new JSONObject(raw);
                JSONArray stored = root.optJSONArray("episodes");
                int before = stored == null ? 0 : stored.length();
                read(root, episodes);
                if (episodes.size() < before) {
                    Utils.logInfo("Bookmarks: dropped " + (before - episodes.size()) + " stored entries (not episodes, or empty)");
                    save();
                }
            } catch (Throwable ex) {
                Utils.logException("Bookmarks: stored data unreadable", ex);
            }
        }
        return episodes;
    }

    private static SharedPreferences storePrefs() {
        Context context = Utils.getContext();
        return context == null ? null : context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE);
    }

    private static synchronized boolean save() {
        SharedPreferences prefs = storePrefs();
        if (prefs == null) return false;
        try {
            prefs.edit().putString(STORE_KEY, toJsonObject().toString()).apply();
            return true;
        } catch (Throwable ex) {
            Utils.logException("Bookmarks: save failure", ex);
            return false;
        }
    }

    /** The episode's bookmarks by time. */
    public static synchronized List<Integer> list(String episode) {
        List<Integer> result = new ArrayList<>();
        if (episode == null) return result;
        Entry entry = store().get(episode);
        if (entry != null) result.addAll(entry.seconds);
        Collections.sort(result);
        return result;
    }

    /** Adds a bookmark. Returns false when the episode already has one at that second. */
    static synchronized boolean add(String episode, int second, String title) {
        Map<String, Entry> map = store();
        Entry entry = map.get(episode);
        if (entry == null) {
            entry = new Entry();
            map.put(episode, entry);
        }
        if (title != null && !title.isEmpty()) entry.title = title;
        if (entry.seconds.contains(second)) return false;
        entry.seconds.add(second);
        entry.updated = System.currentTimeMillis();
        save();
        changed();
        return true;
    }

    /** Removes the bookmark added last. Returns its second, or null when there is none. */
    static synchronized Integer removeLast(String episode) {
        Entry entry = store().get(episode);
        if (entry == null || entry.seconds.isEmpty()) return null;
        Integer removed = entry.seconds.remove(entry.seconds.size() - 1);
        afterRemove(episode, entry);
        return removed;
    }

    static synchronized boolean remove(String episode, int second) {
        Entry entry = store().get(episode);
        if (entry == null || !entry.seconds.remove(Integer.valueOf(second))) return false;
        afterRemove(episode, entry);
        return true;
    }

    private static void afterRemove(String episode, Entry entry) {
        if (entry.seconds.isEmpty()) store().remove(episode);
        else entry.updated = System.currentTimeMillis();
        save();
        changed();
    }

    /** Remembers a readable name for the episode, if it has bookmarks (backup files only). */
    static synchronized void setTitle(String episode, String title) {
        if (episode == null || title == null || title.isEmpty()) return;
        Entry entry = store().get(episode);
        if (entry == null || title.equals(entry.title)) return;
        entry.title = title;
        save();
    }

    /** {episodes, bookmarks}. */
    public static synchronized int[] counts() {
        int total = 0;
        for (Entry entry : store().values()) total += entry.seconds.size();
        return new int[]{store().size(), total};
    }

    // ---- JSON ----

    /** The whole store as the backup document. */
    public static synchronized String toJson() {
        try {
            return toJsonObject().toString(2);
        } catch (JSONException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static JSONObject toJsonObject() throws JSONException {
        JSONObject root = new JSONObject();
        root.put("type", FORMAT);
        root.put("version", FORMAT_VERSION);
        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        iso.setTimeZone(TimeZone.getTimeZone("UTC"));
        root.put("savedAt", iso.format(new Date()));
        JSONArray list = new JSONArray();
        for (Map.Entry<String, Entry> item : store().entrySet()) {
            JSONObject episode = new JSONObject();
            episode.put("id", item.getKey());
            if (item.getValue().title != null) episode.put("title", item.getValue().title);
            if (item.getValue().updated > 0) episode.put("updated", item.getValue().updated);
            JSONArray seconds = new JSONArray();
            for (int second : item.getValue().seconds) seconds.put(second);
            episode.put("seconds", seconds);
            list.put(episode);
        }
        root.put("episodes", list);
        return root;
    }

    /** Reads a backup document into map, keeping what is there (union of seconds). Returns bookmarks added. */
    private static int read(JSONObject root, Map<String, Entry> map) throws JSONException {
        if (!FORMAT.equals(root.optString("type"))) throw new JSONException("not a bookmark backup");
        if (root.optInt("version", 0) > FORMAT_VERSION) throw new JSONException("newer backup format");
        JSONArray list = root.getJSONArray("episodes");
        int added = 0;
        for (int i = 0; i < list.length(); i++) {
            JSONObject episode = list.getJSONObject(i);
            String id = episode.getString("id");
            // Only episodes: entries a live channel got before 2026-12-17 ("aniplus") are dropped,
            // as no player can show or remove them any more.
            if (!isEpisodeId(id)) continue;
            JSONArray seconds = episode.getJSONArray("seconds");
            Entry entry = map.get(id);
            boolean created = entry == null;
            if (created) entry = new Entry();
            String title = episode.optString("title", "");
            if (!title.isEmpty() && (entry.title == null || entry.title.isEmpty())) entry.title = title;
            entry.updated = Math.max(entry.updated, episode.optLong("updated", 0));
            for (int j = 0; j < seconds.length(); j++) {
                int second = seconds.getInt(j);
                if (second < 0 || entry.seconds.contains(second)) continue;
                entry.seconds.add(second);
                added++;
            }
            if (created && !entry.seconds.isEmpty()) map.put(id, entry);
        }
        return added;
    }

    /**
     * Replaces all bookmarks with a backup document (the import/export popup's 저장: the text
     * shows every bookmark, so a bookmark removed from it is removed).
     *
     * @return {episodes, bookmarks} after the change.
     * @throws JSONException when the text is not a bookmark backup; nothing changes then.
     */
    public static synchronized int[] replace(String json) throws JSONException {
        if (json == null) throw new JSONException("empty");
        Map<String, Entry> fresh = new LinkedHashMap<>();
        read(new JSONObject(json.trim()), fresh);
        episodes = fresh;
        save();
        changed();
        PlayerOverlay.refreshAll();
        return counts();
    }

    /** Throws when the text is not a bookmark backup; changes nothing. */
    public static synchronized void validate(String json) throws JSONException {
        if (json == null) throw new JSONException("empty");
        read(new JSONObject(json.trim()), new LinkedHashMap<>());
    }

    /** For the import/export popup. */
    public static final JsonBackup.Source BACKUP = new JsonBackup.Source() {
        @Override
        public String label() {
            return "북마크";
        }

        @Override
        public String fileName() {
            return "laftel-bookmarks";
        }

        @Override
        public String toJson() {
            return Bookmarks.toJson();
        }

        @Override
        public void validate(String json) throws JSONException {
            Bookmarks.validate(json);
        }

        @Override
        public String replace(String json) throws JSONException {
            int[] counts = Bookmarks.replace(json);
            Utils.logInfo("Bookmarks: replaced from the popup, " + counts[1] + " bookmarks");
            return counts[1] == 0 ? "북마크를 모두 지웠습니다."
                    : "저장했습니다: 에피소드 " + counts[0] + "개 · 북마크 " + counts[1] + "개";
        }
    };

    // ---- formatting ----

    /** {@code 05:27}, or {@code 1:05:27} with hours. */
    public static String format(int second) {
        int hours = second / 3600;
        return hours > 0
                ? String.format(Locale.US, "%d:%02d:%02d", hours, (second / 60) % 60, second % 60)
                : String.format(Locale.US, "%02d:%02d", second / 60, second % 60);
    }

    /** "01:23 · 04:56 · …" for the episode, or null when it has none. */
    public static String summary(String episode) {
        List<Integer> seconds = list(episode);
        if (seconds.isEmpty()) return null;
        StringBuilder sb = new StringBuilder();
        Iterator<Integer> it = seconds.iterator();
        while (it.hasNext()) {
            sb.append(format(it.next()));
            if (it.hasNext()) sb.append("  ·  ");
        }
        return sb.toString();
    }
}
