// extensions/spotify/src/main/java/app/zaxor/extension/spotify/playback/SpotifyPlaybackExtras.java
// Java / Android API 26+ / AutoSkipExplicit, AutoSkipVideo, TrashBin, KeepRepeatOne, RandomSong, A-B Loop, Stats, NoisyGuard, MixAudio & Shake
// Portions derived from spicetify/morphe-patches & DesmondNdunda/Nightwave (GPL-3.0).

package app.zaxor.extension.spotify.playback;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.extension.spotify.SpotifyI18n;
import app.zaxor.extension.spotify.SpotifyLogger;
import app.zaxor.extension.spotify.SpotifyRuntime;
import app.zaxor.extension.spotify.SpotifySettings;

@SuppressWarnings("unused")
public final class SpotifyPlaybackExtras {

    private static final String TRASH_PREFS = "zaxor_spotify_trash";
    private static final String STATS_PREFS = "zaxor_spotify_stats";
    private static final String SONGS_KEY = "songs";
    private static final String ARTISTS_KEY = "artists";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final SecureRandom RANDOM = new SecureRandom();

    // Trash Bin state
    private static final Set<String> TRASH_SONGS = ConcurrentHashMap.newKeySet();
    private static final Set<String> TRASH_ARTISTS = ConcurrentHashMap.newKeySet();
    private static volatile boolean trashLoaded;

    // Auto-skip loop guard & per-track deduplication
    private static String lastExplicitUid;
    private static String lastVideoUid;
    private static String lastTrashUid;
    private static int consecutiveTrashSkips;
    private static long lastTrashSkipMs;

    // Keep Repeat One tracking
    private static String lastTrackUriForRepeat;
    private static boolean wasRepeatingOne;

    // A-B Loop state
    private static final Object AB_LOCK = new Object();
    private static volatile long loopStartMs = -1L;
    private static volatile long loopEndMs = -1L;
    private static volatile boolean loopActive;
    private static volatile String loopTrackUri;
    private static volatile Runnable loopPoller;

    // Listening Stats tracking
    private static String activeStatsUid;
    private static long activeStatsStartMs;
    private static String activeStatsTitle;
    private static String activeStatsArtist;

    // Noisy headset guard
    private static volatile boolean noisyRegistered;
    private static final BroadcastReceiver NOISY_RECEIVER = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (!AudioManager.ACTION_AUDIO_BECOMING_NOISY.equals(intent == null ? null : intent.getAction())) return;
            if (!SpotifySettings.isActive("auto_pause_noisy")) return;
            pausePlayback(context);
            SpotifyLogger.info("Auto-paused on ACTION_AUDIO_BECOMING_NOISY");
        }
    };

    // Foreground shake detector
    private static SensorManager sensorManager;
    private static SensorEventListener shakeListener;
    private static long lastShakeMs;

    private SpotifyPlaybackExtras() {
    }

    // ---- Media Control Helpers ----

    public static void pausePlayback(Context context) {
        if (SpotifyPlayerBridge.isConnected()) {
            SpotifyPlayerBridge.call(SpotifyEsperanto.CONTEXT_PLAYER, "Pause", SpotifyEsperanto.pause(), null);
        }
        sendMediaKey(context, KeyEvent.KEYCODE_MEDIA_PAUSE);
    }

    public static void playPausePlayback(Context context) {
        sendMediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
    }

    public static void nextTrack(Context context) {
        if (SpotifyPlayerBridge.isConnected()) {
            SpotifyPlayerBridge.call(SpotifyEsperanto.CONTEXT_PLAYER, "SkipNext", SpotifyEsperanto.skipNext(), null);
        } else {
            sendMediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT);
        }
    }

    public static void previousTrack(Context context) {
        sendMediaKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS);
    }

    public static void sendMediaKey(Context context, int keyCode) {
        Context app = context != null ? context.getApplicationContext() : SpotifySettings.getAppContext();
        if (app == null) return;
        try {
            AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            long now = SystemClock.uptimeMillis();
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0));
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0));
        } catch (Throwable e) {
            SpotifyLogger.warn("Media key dispatch failed (" + keyCode + ")", e);
        }
    }

    // ---- Unified PlayerState Dispatcher ----

    static synchronized void onPlayerState(SpotifyEsperanto.PlayerState state) {
        if (state == null) return;
        Context app = SpotifySettings.getAppContext();

        // 1. Offline Local Listening Stats
        if (SpotifySettings.isActive("local_listening_stats") && app != null) {
            handleListeningStats(app, state);
        }

        // 2. Keep Repeat One across manual track skips
        if (SpotifySettings.isActive("keep_repeat_one")) {
            handleKeepRepeatOne(state);
        } else {
            wasRepeatingOne = state.repeatingTrack;
            lastTrackUriForRepeat = state.trackUri;
        }

        // 3. Auto-Skip Explicit Tracks (never skips ads)
        if (SpotifySettings.isActive("auto_skip_explicit")
                && !state.advertisement
                && state.explicit
                && state.trackUid != null
                && !state.trackUid.equals(lastExplicitUid)) {
            lastExplicitUid = state.trackUid;
            SpotifyPlayerBridge.call(SpotifyEsperanto.CONTEXT_PLAYER, "SkipNext", SpotifyEsperanto.skipNext(),
                    new SpotifyPlayerBridge.Result() {
                        @Override public void done(byte[] body) {
                            SpotifyLogger.info("Auto-skipped explicit track: " + state.trackUri);
                        }
                        @Override public void failed(String reason) {
                            SpotifyLogger.warn("Auto-skip explicit failed: " + reason);
                        }
                    });
            return;
        }

        // 4. Auto-Skip Music Videos (never skips ads)
        if (SpotifySettings.isActive("auto_skip_video")
                && !state.advertisement
                && "video".equalsIgnoreCase(state.mediaType)
                && state.trackUid != null
                && !state.trackUid.equals(lastVideoUid)) {
            lastVideoUid = state.trackUid;
            SpotifyPlayerBridge.call(SpotifyEsperanto.CONTEXT_PLAYER, "SkipNext", SpotifyEsperanto.skipNext(),
                    new SpotifyPlayerBridge.Result() {
                        @Override public void done(byte[] body) {
                            SpotifyLogger.info("Auto-skipped music video: " + state.trackUri);
                        }
                        @Override public void failed(String reason) {
                            SpotifyLogger.warn("Auto-skip video failed: " + reason);
                        }
                    });
            return;
        }

        // 5. Trash Bin (auto-skip trashed songs & artists; never skips ads/episodes)
        if (SpotifySettings.isActive("trash_bin") && shouldTrashSkip(app, state)) {
            if (state.trackUid != null && !state.trackUid.equals(lastTrashUid)) {
                long now = SystemClock.uptimeMillis();
                if (now - lastTrashSkipMs > 15_000L) consecutiveTrashSkips = 0;
                if (consecutiveTrashSkips < 5) {
                    lastTrashUid = state.trackUid;
                    lastTrashSkipMs = now;
                    consecutiveTrashSkips++;
                    SpotifyPlayerBridge.call(SpotifyEsperanto.CONTEXT_PLAYER, "SkipNext", SpotifyEsperanto.skipNext(),
                            new SpotifyPlayerBridge.Result() {
                                @Override public void done(byte[] body) {
                                    SpotifyLogger.info("Trash Bin skipped: " + state.trackUri);
                                }
                                @Override public void failed(String reason) {
                                    SpotifyLogger.warn("Trash Bin skip failed: " + reason);
                                }
                            });
                    return;
                } else {
                    SpotifyLogger.warn("Trash Bin loop guard paused skipping after 5 consecutive skips");
                }
            }
        } else {
            consecutiveTrashSkips = 0;
        }

        // 6. A-B Loop track change guard
        if (loopActive && loopTrackUri != null && state.trackUri != null && !loopTrackUri.equals(state.trackUri)) {
            clearAbLoop();
        }
    }

    private static void handleKeepRepeatOne(SpotifyEsperanto.PlayerState state) {
        if (state.advertisement || state.trackUri == null) return;
        if (lastTrackUriForRepeat != null && !lastTrackUriForRepeat.equals(state.trackUri)) {
            if (wasRepeatingOne && !state.repeatingTrack) {
                SpotifyPlayerBridge.call(SpotifyEsperanto.CONTEXT_PLAYER, "SetRepeatingTrack",
                        SpotifyEsperanto.setRepeatingTrack(true), null);
                SpotifyLogger.info("Keep Repeat One restored on track change");
            }
        }
        lastTrackUriForRepeat = state.trackUri;
        wasRepeatingOne = state.repeatingTrack;
    }

    // ---- Trash Bin Public API (Spicetify Desktop JSON compatible) ----

    public static void ensureTrashLoaded(Context context) {
        if (trashLoaded || context == null) return;
        synchronized (SpotifyPlaybackExtras.class) {
            if (trashLoaded) return;
            try {
                SharedPreferences p = context.getApplicationContext().getSharedPreferences(TRASH_PREFS, Context.MODE_PRIVATE);
                loadSetFromJson(p.getString(SONGS_KEY, "{}"), TRASH_SONGS);
                loadSetFromJson(p.getString(ARTISTS_KEY, "{}"), TRASH_ARTISTS);
            } catch (Throwable ignored) {
            }
            trashLoaded = true;
        }
    }

    public static boolean shouldTrashSkip(Context context, SpotifyEsperanto.PlayerState state) {
        if (state == null || state.advertisement || state.episode) return false;
        ensureTrashLoaded(context);
        if (state.trackUri != null && TRASH_SONGS.contains(state.trackUri)) return true;
        for (String artist : state.artistUris) {
            if (TRASH_ARTISTS.contains(artist)) return true;
        }
        return false;
    }

    public static boolean trashCurrentTrack(Context context) {
        SpotifyEsperanto.PlayerState st = SpotifyPlayerBridge.lastState();
        if (st == null || st.trackUri == null || st.advertisement || st.episode) return false;
        addTrashedSong(context, st.trackUri);
        nextTrack(context);
        return true;
    }

    public static boolean trashCurrentArtist(Context context) {
        SpotifyEsperanto.PlayerState st = SpotifyPlayerBridge.lastState();
        if (st == null || st.artistUris.isEmpty() || st.advertisement || st.episode) return false;
        addTrashedArtist(context, st.artistUris.get(0));
        nextTrack(context);
        return true;
    }

    public static void addTrashedSong(Context context, String uri) {
        if (uri == null || uri.trim().isEmpty()) return;
        ensureTrashLoaded(context);
        TRASH_SONGS.add(uri.trim());
        saveTrash(context);
    }

    public static void addTrashedArtist(Context context, String uri) {
        if (uri == null || uri.trim().isEmpty()) return;
        ensureTrashLoaded(context);
        TRASH_ARTISTS.add(uri.trim());
        saveTrash(context);
    }

    public static void clearTrash(Context context) {
        ensureTrashLoaded(context);
        TRASH_SONGS.clear();
        TRASH_ARTISTS.clear();
        saveTrash(context);
    }

    public static int getTrashedSongCount(Context context) {
        ensureTrashLoaded(context);
        return TRASH_SONGS.size();
    }

    public static int getTrashedArtistCount(Context context) {
        ensureTrashLoaded(context);
        return TRASH_ARTISTS.size();
    }

    public static String exportTrashJson(Context context) {
        ensureTrashLoaded(context);
        try {
            JSONObject root = new JSONObject();
            root.put(SONGS_KEY, setToJsonObject(TRASH_SONGS));
            root.put(ARTISTS_KEY, setToJsonObject(TRASH_ARTISTS));
            return root.toString(2);
        } catch (JSONException e) {
            return "{\"songs\":{},\"artists\":{}}";
        }
    }

    private static final int MAX_TRASH_JSON_CHARS = 512 * 1024;
    private static final int MAX_TRASH_ENTRIES = 5_000;
    private static final int MAX_STATS_TRACKS = 200;
    private static final int PRUNE_STATS_THRESHOLD = 240;

    public static int importTrashJson(Context context, String raw) {
        if (raw == null || raw.length() > MAX_TRASH_JSON_CHARS || raw.trim().isEmpty()) return -1;
        try {
            JSONObject root = new JSONObject(raw);
            if (!root.has(SONGS_KEY) && !root.has(ARTISTS_KEY)) return -1;
            ensureTrashLoaded(context);
            int added = 0;
            if (root.has(SONGS_KEY)) added += mergeJsonObject(root.getJSONObject(SONGS_KEY), TRASH_SONGS);
            if (root.has(ARTISTS_KEY)) added += mergeJsonObject(root.getJSONObject(ARTISTS_KEY), TRASH_ARTISTS);
            saveTrash(context);
            return added;
        } catch (Throwable e) {
            SpotifyLogger.warn("Trash Bin JSON import failed", e);
            return -1;
        }
    }

    private static void saveTrash(Context context) {
        if (context == null) return;
        try {
            SharedPreferences p = context.getApplicationContext().getSharedPreferences(TRASH_PREFS, Context.MODE_PRIVATE);
            p.edit()
                    .putString(SONGS_KEY, setToJsonObject(TRASH_SONGS).toString())
                    .putString(ARTISTS_KEY, setToJsonObject(TRASH_ARTISTS).toString())
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    private static JSONObject setToJsonObject(Set<String> set) throws JSONException {
        JSONObject obj = new JSONObject();
        for (String uri : set) obj.put(uri, true);
        return obj;
    }

    private static void loadSetFromJson(String raw, Set<String> out) {
        try {
            mergeJsonObject(new JSONObject(raw), out);
        } catch (Throwable ignored) {
        }
    }

    private static int mergeJsonObject(JSONObject obj, Set<String> target) {
        int added = 0;
        Iterator<String> keys = obj.keys();
        while (keys.hasNext() && target.size() < MAX_TRASH_ENTRIES) {
            String uri = keys.next();
            if (uri != null && uri.length() <= 256 && obj.optBoolean(uri, false) && target.add(uri)) added++;
        }
        return added;
    }

    // ---- Random Song Picker ----

    public static void playRandomSong(Context context) {
        Context app = context != null ? context.getApplicationContext() : SpotifySettings.getAppContext();
        if (app == null || !SpotifySettings.isActive("random_song_picker")) return;
        if (!SpotifyPlayerBridge.isConnected()) {
            showToast(app, SpotifyI18n.t("Player bridge connecting… try again in a moment",
                    "Đang kết nối trình phát… vui lòng thử lại sau giây lát"));
            return;
        }
        SpotifyPlayerBridge.call(SpotifyEsperanto.YOUR_LIBRARY, "Get",
                SpotifyEsperanto.yourLibraryPlaylists(60), new SpotifyPlayerBridge.Result() {
                    @Override public void done(byte[] body) {
                        try {
                            List<String> playlists = SpotifyEsperanto.parseYourLibraryPlaylistUris(body);
                            playlists.add(SpotifyEsperanto.LIKED_SONGS);
                            String pickedPlaylist = playlists.get(RANDOM.nextInt(playlists.size()));
                            SpotifyPlayerBridge.call(SpotifyEsperanto.PLAYLIST, "Get",
                                    SpotifyEsperanto.playlistGet(pickedPlaylist, 0, 200), new SpotifyPlayerBridge.Result() {
                                        @Override public void done(byte[] pBody) {
                                            try {
                                                SpotifyEsperanto.PlaylistPage page = SpotifyEsperanto.parsePlaylistGet(pBody);
                                                if (page.uris.isEmpty()) {
                                                    showToast(app, SpotifyI18n.t("No songs available in selected playlist",
                                                            "Không có bài hát trong danh sách được chọn"));
                                                    return;
                                                }
                                                String track = page.uris.get(RANDOM.nextInt(page.uris.size()));
                                                SpotifyPlayerBridge.call(SpotifyEsperanto.CONTEXT_PLAYER, "Play",
                                                        SpotifyEsperanto.playContext(pickedPlaylist, track), null);
                                                showToast(app, SpotifyI18n.t("Playing a random song from your Library",
                                                        "Đang phát một bài hát ngẫu nhiên từ Thư viện"));
                                            } catch (Throwable e) {
                                                SpotifyLogger.warn("RandomSong playlist parse failed", e);
                                            }
                                        }
                                        @Override public void failed(String reason) {
                                            showToast(app, "Random song: " + reason);
                                        }
                                    });
                        } catch (Throwable e) {
                            SpotifyLogger.warn("RandomSong library parse failed", e);
                        }
                    }
                    @Override public void failed(String reason) {
                        // Fallback directly to Liked Songs
                        SpotifyPlayerBridge.call(SpotifyEsperanto.PLAYLIST, "Get",
                                SpotifyEsperanto.playlistGet(SpotifyEsperanto.LIKED_SONGS, 0, 200), new SpotifyPlayerBridge.Result() {
                                    @Override public void done(byte[] pBody) {
                                        try {
                                            SpotifyEsperanto.PlaylistPage page = SpotifyEsperanto.parsePlaylistGet(pBody);
                                            if (!page.uris.isEmpty()) {
                                                String track = page.uris.get(RANDOM.nextInt(page.uris.size()));
                                                SpotifyPlayerBridge.call(SpotifyEsperanto.CONTEXT_PLAYER, "Play",
                                                        SpotifyEsperanto.playContext(SpotifyEsperanto.LIKED_SONGS, track), null);
                                            }
                                        } catch (Throwable ignored) {
                                        }
                                    }
                                    @Override public void failed(String r2) {
                                        showToast(app, "Random song: " + r2);
                                    }
                                });
                    }
                });
    }

    // ---- A-B Loop Controller ----

    public static void setLoopPointA(long positionMs) {
        SpotifyEsperanto.PlayerState st = SpotifyPlayerBridge.lastState();
        loopTrackUri = st != null ? st.trackUri : null;
        loopStartMs = Math.max(0L, positionMs);
        if (loopEndMs > 0 && loopEndMs <= loopStartMs) loopEndMs = -1L;
    }

    public static boolean setLoopPointB(long positionMs) {
        if (loopStartMs < 0L || positionMs <= loopStartMs + 500L) return false;
        loopEndMs = positionMs;
        loopActive = true;
        startLoopPoller();
        SpotifyRuntime.updateFloatingPillBadge();
        return true;
    }

    public static void markCurrentAsA() {
        SpotifyEsperanto.PlayerState st = SpotifyPlayerBridge.lastState();
        setLoopPointA(st != null ? st.currentPositionMs() : 0L);
    }

    public static boolean markCurrentAsB() {
        SpotifyEsperanto.PlayerState st = SpotifyPlayerBridge.lastState();
        long pos = st != null ? st.currentPositionMs() : (loopStartMs + 10_000L);
        return setLoopPointB(pos);
    }

    public static void clearAbLoop() {
        synchronized (AB_LOCK) {
            loopActive = false;
            loopStartMs = -1L;
            loopEndMs = -1L;
            loopTrackUri = null;
            Runnable old = loopPoller;
            loopPoller = null;
            if (old != null) {
                MAIN.removeCallbacks(old);
            }
        }
        SpotifyRuntime.updateFloatingPillBadge();
    }

    public static boolean isAbLoopActive() {
        return loopActive && loopStartMs >= 0L && loopEndMs > loopStartMs;
    }

    public static long getLoopStartMs() {
        return loopStartMs;
    }

    public static long getLoopEndMs() {
        return loopEndMs;
    }

    public static boolean shouldLoopSeek(long currentPosMs) {
        return isAbLoopActive() && SpotifySettings.isActive("ab_loop") && currentPosMs >= loopEndMs;
    }

    private static void startLoopPoller() {
        synchronized (AB_LOCK) {
            if (loopPoller != null) MAIN.removeCallbacks(loopPoller);
            Runnable r = new Runnable() {
                @Override public void run() {
                    if (!loopActive || !SpotifySettings.isActive("ab_loop")) {
                        synchronized (AB_LOCK) {
                            if (loopPoller == this) loopPoller = null;
                        }
                        return;
                    }
                    SpotifyEsperanto.PlayerState st = SpotifyPlayerBridge.lastState();
                    if (st != null && !st.paused && shouldLoopSeek(st.currentPositionMs())) {
                        SpotifyPlayerBridge.call(SpotifyEsperanto.CONTEXT_PLAYER, "SeekTo",
                                SpotifyEsperanto.seekTo(loopStartMs), null);
                    }
                    MAIN.postDelayed(this, 450L);
                }
            };
            loopPoller = r;
            MAIN.postDelayed(r, 450L);
        }
    }

    // ---- 100% Offline Local Listening Statistics ----

    private static long monotonicStatsNowMs() {
        try {
            long e = SystemClock.elapsedRealtime();
            if (e > 0L) return e;
        } catch (Throwable ignored) {}
        return System.currentTimeMillis();
    }

    private static void handleListeningStats(Context context, SpotifyEsperanto.PlayerState state) {
        if (state.advertisement) return;
        long now = monotonicStatsNowMs();
        if (activeStatsUid != null && !activeStatsUid.equals(state.trackUid)) {
            long elapsed = Math.min(Math.max(0L, now - activeStatsStartMs), 3_600_000L);
            if (elapsed >= 10_000L) {
                recordLocalPlay(context, activeStatsTitle, activeStatsArtist, elapsed);
            }
            activeStatsUid = null;
        }
        if (state.trackUid != null && !state.paused && !state.trackUid.equals(activeStatsUid)) {
            activeStatsUid = state.trackUid;
            activeStatsStartMs = now;
            activeStatsTitle = state.trackTitle != null ? state.trackTitle : state.trackUri;
            activeStatsArtist = state.artistName != null ? state.artistName : "";
        }
    }

    public static void recordLocalPlay(Context context, String title, String artist, long durationMs) {
        if (context == null || durationMs <= 0L) return;
        try {
            SharedPreferences p = context.getApplicationContext().getSharedPreferences(STATS_PREFS, Context.MODE_PRIVATE);
            int plays = p.getInt("total_plays", 0) + 1;
            long totalMs = p.getLong("total_ms", 0L) + durationMs;
            int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            String hourKey = "hour_" + hour;
            int hourCount = p.getInt(hourKey, 0) + 1;
            SharedPreferences.Editor ed = p.edit()
                    .putInt("total_plays", plays)
                    .putLong("total_ms", totalMs)
                    .putInt(hourKey, hourCount);
            Map<String, ?> all = p.getAll();
            if (artist != null && !artist.trim().isEmpty()) {
                String cleanArtist = artist.trim();
                if (cleanArtist.length() > 100) cleanArtist = cleanArtist.substring(0, 100);
                String aKey = "artist_" + cleanArtist;
                ed.putInt(aKey, p.getInt(aKey, 0) + 1);
                List<Map.Entry<String, Integer>> artistEntries = new ArrayList<>();
                for (Map.Entry<String, ?> e : all.entrySet()) {
                    if (e.getKey().startsWith("artist_") && e.getValue() instanceof Integer) {
                        artistEntries.add(new java.util.AbstractMap.SimpleEntry<>(e.getKey(), (Integer) e.getValue()));
                    }
                }
                if (artistEntries.size() > PRUNE_STATS_THRESHOLD) {
                    Collections.sort(artistEntries, (a, b) -> Integer.compare(a.getValue(), b.getValue()));
                    int dropCount = artistEntries.size() - MAX_STATS_TRACKS;
                    for (int i = 0; i < dropCount; i++) {
                        String dropKey = artistEntries.get(i).getKey();
                        if (!aKey.equals(dropKey)) ed.remove(dropKey);
                    }
                }
            }
            if (title != null && !title.isEmpty()) {
                String label = artist != null && !artist.isEmpty() ? title + " — " + artist : title;
                if (label.length() > 160) label = label.substring(0, 160);
                String tKey = "track_" + label;
                int newCount = p.getInt(tKey, 0) + 1;
                ed.putInt(tKey, newCount);
                // Keep SharedPreferences XML bounded by pruning lowest-count track keys above threshold.
                List<Map.Entry<String, Integer>> trackEntries = new ArrayList<>();
                for (Map.Entry<String, ?> e : all.entrySet()) {
                    if (e.getKey().startsWith("track_") && e.getValue() instanceof Integer) {
                        trackEntries.add(new java.util.AbstractMap.SimpleEntry<>(e.getKey(), (Integer) e.getValue()));
                    }
                }
                if (trackEntries.size() > PRUNE_STATS_THRESHOLD) {
                    Collections.sort(trackEntries, (a, b) -> Integer.compare(a.getValue(), b.getValue()));
                    int removeCount = trackEntries.size() - MAX_STATS_TRACKS;
                    for (int i = 0; i < removeCount; i++) {
                        String dropKey = trackEntries.get(i).getKey();
                        if (!tKey.equals(dropKey)) ed.remove(dropKey);
                    }
                }
            }
            ed.apply();
        } catch (Throwable ignored) {
        }
    }

    public static String buildStatsSummary(Context context) {
        if (context == null) return "";
        try {
            SharedPreferences p = context.getApplicationContext().getSharedPreferences(STATS_PREFS, Context.MODE_PRIVATE);
            int plays = p.getInt("total_plays", 0);
            long mins = p.getLong("total_ms", 0L) / 60_000L;
            int peakHour = 0;
            int peakCount = -1;
            for (int h = 0; h < 24; h++) {
                int c = p.getInt("hour_" + h, 0);
                if (c > peakCount) {
                    peakCount = c;
                    peakHour = h;
                }
            }
            List<Map.Entry<String, Integer>> topTracks = new ArrayList<>();
            List<Map.Entry<String, Integer>> topArtists = new ArrayList<>();
            for (Map.Entry<String, ?> e : p.getAll().entrySet()) {
                if (e.getKey().startsWith("track_") && e.getValue() instanceof Integer) {
                    topTracks.add(new java.util.AbstractMap.SimpleEntry<>(
                            e.getKey().substring("track_".length()), (Integer) e.getValue()));
                } else if (e.getKey().startsWith("artist_") && e.getValue() instanceof Integer) {
                    topArtists.add(new java.util.AbstractMap.SimpleEntry<>(
                            e.getKey().substring("artist_".length()), (Integer) e.getValue()));
                }
            }
            Collections.sort(topTracks, (a, b) -> Integer.compare(b.getValue(), a.getValue()));
            Collections.sort(topArtists, (a, b) -> Integer.compare(b.getValue(), a.getValue()));
            StringBuilder sb = new StringBuilder();
            sb.append(SpotifyI18n.t("Total plays: ", "Tổng lượt nghe: ")).append(plays).append('\n');
            sb.append(SpotifyI18n.t("Listening time: ", "Tổng thời lượng: ")).append(mins)
                    .append(SpotifyI18n.t(" min", " phút")).append('\n');
            if (plays > 0) {
                sb.append(SpotifyI18n.t("Peak hour: ", "Khung giờ nghe đỉnh: "))
                        .append(String.format(Locale.US, "%02d:00–%02d:59", peakHour, peakHour)).append('\n');
            }
            if (!topArtists.isEmpty()) {
                sb.append('\n').append(SpotifyI18n.t("Top played artists:", "Top nghệ sĩ nghe nhiều nhất:")).append('\n');
                int limit = Math.min(10, topArtists.size());
                for (int i = 0; i < limit; i++) {
                    sb.append(i + 1).append(". ").append(topArtists.get(i).getKey())
                            .append(" (").append(topArtists.get(i).getValue()).append("×)\n");
                }
            }
            if (!topTracks.isEmpty()) {
                sb.append('\n').append(SpotifyI18n.t("Top played tracks:", "Top bài nghe nhiều nhất:")).append('\n');
                int limit = Math.min(10, topTracks.size());
                for (int i = 0; i < limit; i++) {
                    sb.append(i + 1).append(". ").append(topTracks.get(i).getKey())
                            .append(" (").append(topTracks.get(i).getValue()).append("×)\n");
                }
            }
            return sb.toString().trim();
        } catch (Throwable e) {
            return "";
        }
    }

    public static void clearStats(Context context) {
        if (context == null) return;
        try {
            context.getApplicationContext().getSharedPreferences(STATS_PREFS, Context.MODE_PRIVATE)
                    .edit().clear().apply();
        } catch (Throwable ignored) {
        }
    }

    // ---- Noisy Headset Guard (API 33+ safe RECEIVER_NOT_EXPORTED) ----

    public static void registerNoisyGuard(Context context) {
        if (context == null || noisyRegistered) return;
        synchronized (SpotifyPlaybackExtras.class) {
            if (noisyRegistered) return;
            try {
                Context app = context.getApplicationContext();
                IntentFilter filter = new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
                if (Build.VERSION.SDK_INT >= 33) {
                    app.registerReceiver(NOISY_RECEIVER, filter, Context.RECEIVER_NOT_EXPORTED);
                } else {
                    app.registerReceiver(NOISY_RECEIVER, filter);
                }
                noisyRegistered = true;
            } catch (Throwable e) {
                SpotifyLogger.warn("NoisyGuard register failed", e);
            }
        }
    }

    // ---- Mix Audio (Play along with other apps while pausing for calls) ----

    /** Hooked before AudioManager.requestAudioFocus / focus-loss handling. */
    public static boolean shouldKeepPlayingOnFocusLoss(int focusChange) {
        if (!SpotifySettings.isActive("play_along_with_other_apps")) return false;
        Context app = SpotifySettings.getAppContext();
        if (app != null) {
            try {
                AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
                if (am != null) {
                    int mode = am.getMode();
                    if (mode == AudioManager.MODE_IN_CALL
                            || mode == AudioManager.MODE_IN_COMMUNICATION
                            || mode == AudioManager.MODE_RINGTONE) {
                        return false; // Always pause cleanly for real phone / VoIP calls
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return focusChange == AudioManager.AUDIOFOCUS_LOSS
                || focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT
                || focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK;
    }

    // ---- Foreground-only Shake Detector ----

    public static void onActivityResumed(Activity activity) {
        if (activity == null || !SpotifySettings.isActive("shake_controls")) {
            onActivityPaused();
            return;
        }
        try {
            Context app = activity.getApplicationContext();
            SensorManager sm = (SensorManager) app.getSystemService(Context.SENSOR_SERVICE);
            if (sm == null) return;
            Sensor accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accel == null) return;
            onActivityPaused();
            sensorManager = sm;
            shakeListener = new SensorEventListener() {
                @Override public void onSensorChanged(SensorEvent event) {
                    if (!SpotifySettings.isActive("shake_controls")) return;
                    float x = event.values[0] / SensorManager.GRAVITY_EARTH;
                    float y = event.values[1] / SensorManager.GRAVITY_EARTH;
                    float z = event.values[2] / SensorManager.GRAVITY_EARTH;
                    double gForce = Math.sqrt(x * x + y * y + z * z);
                    int sens = SpotifySettings.getShakeSensitivity();
                    double threshold = sens == 0 ? 2.85 : (sens == 2 ? 1.95 : 2.35);
                    long now = SystemClock.uptimeMillis();
                    if (gForce >= threshold && now - lastShakeMs > 1200L) {
                        lastShakeMs = now;
                        if ("play_pause".equals(SpotifySettings.getShakeAction())) {
                            playPausePlayback(app);
                        } else {
                            nextTrack(app);
                        }
                    }
                }
                @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
            };
            sm.registerListener(shakeListener, accel, SensorManager.SENSOR_DELAY_UI);
        } catch (Throwable ignored) {
        }
    }

    public static void onActivityPaused() {
        try {
            if (sensorManager != null && shakeListener != null) {
                sensorManager.unregisterListener(shakeListener);
            }
        } catch (Throwable ignored) {
        } finally {
            shakeListener = null;
            sensorManager = null;
        }
    }

    private static void showToast(Context app, String msg) {
        MAIN.post(() -> {
            try {
                Toast.makeText(app, msg, Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {
            }
        });
    }
}
