package app.mapsvoice.extension.livecard.nowplaying.youtubemusic;

import android.media.session.MediaSession;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Objects;

/**
 * YouTube Music's side of the Live card ("Live card: Now playing support").
 * <ul>
 * <li>Lets Google Maps connect to YouTube Music's player. YouTube Music only lets apps on its allowlist connect;
 * Google's own Maps is on it, but it is checked by Google's signature, which a patched Maps no longer has.</li>
 * <li>Lyrics: once Maps has connected, the song's lyrics (every line, with its time) and the line being sung are
 * copied from Morphe's "Third-party lyrics" patch (its LyricsManager, with the user's lyrics offset applied) into the
 * extras of YouTube Music's media session, where Maps reads them. Without that patch, Maps is told so.</li>
 * </ul>
 * Morphe's classes are reached by name, so this works (without lyrics) when that patch isn't in the app.
 */
@SuppressWarnings("unused")
public final class YouTubeMusicSupport {
    private static final String TAG = "MapsNowPlaying";
    private static final String MAPS = "com.google.android.apps.maps";

    /** Session extras read by Maps (Player). */
    public static final String KEY_STATE = "app.mapsvoice.nowplaying.LYRICS_STATE";
    public static final String KEY_LINE = "app.mapsvoice.nowplaying.LYRICS_LINE";
    public static final String KEY_TITLE = "app.mapsvoice.nowplaying.TITLE";
    public static final String KEY_ARTIST = "app.mapsvoice.nowplaying.ARTIST";
    /** Every line of the lyrics (String[]), their start times (long[], -1 = not timed), which ones are one lyrics. */
    public static final String KEY_LINES = "app.mapsvoice.nowplaying.LYRICS_LINES";
    public static final String KEY_TIMES = "app.mapsvoice.nowplaying.LYRICS_TIMES";
    public static final String KEY_LYRICS_ID = "app.mapsvoice.nowplaying.LYRICS_ID";
    /** The line being sung (int, -1 = none yet). */
    public static final String KEY_INDEX = "app.mapsvoice.nowplaying.LYRICS_INDEX";
    /** KEY_STATE values. */
    public static final String MISSING = "missing", OFF = "off", LOADING = "loading", NONE = "none",
            UNSYNCED = "unsynced", SYNCED = "synced";

    private static final String MORPHE_LYRICS = "app.morphe.extension.music.patches.lyrics.";
    private static final String MORPHE_SETTINGS = "app.morphe.extension.music.settings.Settings";
    private static final long MIN_MS = 50, SLOW_MS = 1000;

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static volatile boolean running;
    private static boolean reflected;
    private static Object manager;
    private static Method hasLyrics, synced, currentLine, rawTitle, rawArtist, mediaSession, isPlaying, position;
    private static Field stateField, lyricsField;
    private static Object enabledSetting;
    private static Method settingGet;
    private static String lastState, lastLine;
    private static Object lastLyrics;
    private static String[] lines;
    private static long[] times;
    private static int lyricsCount, lastIndex = -1;
    /** Morphe's lyrics position at the last look (-1 = unknown). */
    private static long positionMs = -1;

    private YouTubeMusicSupport() {
    }

    /**
     * Injection point: the start of YouTube Music's player allowlist check. True = let this app connect.
     * [caller] is YouTube Music's own "calling app" object; its toString() is the package name.
     */
    public static boolean allowCaller(Object caller) {
        try {
            if (caller == null) return false;
            String name = caller.toString();
            // Patched Maps Automotive is renamed to app.morphe.android.apps.maps.automotive.
            boolean maps = MAPS.equals(name) || name.endsWith(".android.apps.maps")
                    || name.endsWith(".android.apps.maps.automotive");
            if (maps && !running) {
                running = true;
                main.post(YouTubeMusicSupport::tick);
            }
            return maps;
        } catch (Throwable t) {
            return false;
        }
    }

    // Lyrics into the session's extras.

    private static void tick() {
        long next = SLOW_MS;
        try {
            next = publish();
        } catch (Throwable t) {
            Log.w(TAG, "lyrics for Maps failed", t);
        }
        main.postDelayed(YouTubeMusicSupport::tick, next);
    }

    /** Puts the lyrics state and line in the session's extras if they changed; returns when to look again. */
    private static long publish() throws Exception {
        reflect();
        MediaSession session = mediaSession == null ? null : (MediaSession) mediaSession.invoke(null);
        if (session == null) return SLOW_MS;   // no song yet (or no Morphe lyrics patch: Maps sees no state)

        String state, line = null, title = null, artist = null;
        boolean playing = false;
        int index = -1;
        positionMs = -1;
        if (manager == null) {
            state = MISSING;
        } else if (enabledSetting != null && Boolean.FALSE.equals(settingGet.invoke(enabledSetting))) {
            state = OFF;
        } else {
            title = (String) rawTitle.invoke(manager);
            artist = (String) rawArtist.invoke(manager);
            playing = isPlaying != null && Boolean.TRUE.equals(isPlaying.invoke(manager));
            if (Boolean.TRUE.equals(hasLyrics.invoke(manager))) {
                if (Boolean.TRUE.equals(synced.invoke(manager))) {
                    state = SYNCED;
                    line = (String) currentLine.invoke(manager);
                    if (line == null) line = "";
                } else {
                    state = UNSYNCED;
                }
                readLyrics();
                if (SYNCED.equals(state)) index = indexAt();
            } else {
                clearLyrics();
                Object s = stateField == null ? null : stateField.get(manager);
                String name = s == null ? "" : s.toString();
                state = "LOADING".equals(name) || "IDLE".equals(name) ? LOADING : NONE;
            }
        }

        Bundle current = session.getController().getExtras();
        boolean ours = current != null && current.containsKey(KEY_STATE);
        if (!SYNCED.equals(state) && !UNSYNCED.equals(state)) clearLyrics();
        if (ours && state.equals(lastState) && Objects.equals(line, lastLine) && index == lastIndex
                && Objects.equals(current.getString(KEY_LYRICS_ID), lyricsId())) {
            return playing && SYNCED.equals(state) ? whenNext(index, positionMs) : SLOW_MS;
        }
        Bundle extras = current == null ? new Bundle() : new Bundle(current);
        extras.putString(KEY_STATE, state);
        extras.putString(KEY_LINE, line);
        extras.putString(KEY_TITLE, title);
        extras.putString(KEY_ARTIST, artist);
        extras.putStringArray(KEY_LINES, lines);
        extras.putLongArray(KEY_TIMES, times);
        extras.putString(KEY_LYRICS_ID, lyricsId());
        extras.putInt(KEY_INDEX, index);
        session.setExtras(extras);
        lastState = state;
        lastLine = line;
        lastIndex = index;
        return playing && SYNCED.equals(state) ? whenNext(index, positionMs) : SLOW_MS;
    }

    /**
     * When to look again while timed lyrics play: just as the next line starts, so it changes on time, and at most a
     * second away (a jump in the song is noticed within a second). Was five times a second.
     */
    private static long whenNext(int index, long pos) {
        if (times == null || pos < 0) return SLOW_MS;
        for (int i = index + 1; i < times.length; i++) {
            if (times[i] < 0 || times[i] <= pos) continue;
            return Math.max(MIN_MS, Math.min(SLOW_MS, times[i] - pos + 15));
        }
        return SLOW_MS;
    }


    /** Copies the lines of Morphe's current lyrics, when they are new. */
    private static void readLyrics() throws Exception {
        Object lyrics = lyricsField == null ? null : lyricsField.get(manager);
        if (lyrics == lastLyrics) return;
        lastLyrics = lyrics;
        lines = null;
        times = null;
        if (lyrics == null) return;
        java.util.List<?> list = (java.util.List<?>) lyrics.getClass().getMethod("lines").invoke(lyrics);
        if (list == null || list.isEmpty()) return;
        String[] text = new String[list.size()];
        long[] start = new long[list.size()];
        for (int i = 0; i < text.length; i++) {
            Object l = list.get(i);
            Object t = l.getClass().getMethod("text").invoke(l);
            text[i] = t == null ? "" : t.toString().trim();
            Object ms = l.getClass().getMethod("startTimeMs").invoke(l);
            start[i] = ms instanceof Long && (Long) ms >= 0 ? (Long) ms : -1;
        }
        lines = text;
        times = start;
        lyricsCount++;
    }

    private static void clearLyrics() {
        lastLyrics = null;
        lines = null;
        times = null;
    }

    private static String lyricsId() {
        return lines == null ? null : String.valueOf(lyricsCount);
    }

    /** The last line that has started at Morphe's lyrics position. */
    private static int indexAt() throws Exception {
        if (times == null || position == null) return -1;
        long pos = (Long) position.invoke(manager);
        positionMs = pos;
        int found = -1;
        for (int i = 0; i < times.length; i++) {
            if (times[i] < 0) continue;
            if (times[i] <= pos) found = i;
            else break;
        }
        return found;
    }

    /** Finds Morphe's lyrics classes once. */
    private static void reflect() {
        if (reflected) return;
        reflected = true;
        ClassLoader loader = YouTubeMusicSupport.class.getClassLoader();
        try {
            Class<?> session = Class.forName(MORPHE_LYRICS + "session.LockScreenLyrics", true, loader);
            mediaSession = session.getMethod("mediaSession");
            Class<?> m = Class.forName(MORPHE_LYRICS + "LyricsManager", true, loader);
            manager = m.getMethod("getInstance").invoke(null);
            hasLyrics = m.getMethod("hasLyrics");
            synced = m.getMethod("areLyricsSynced");
            currentLine = m.getMethod("getCurrentLineText");
            rawTitle = m.getMethod("getCurrentRawTitle");
            rawArtist = m.getMethod("getCurrentRawArtist");
            try {
                isPlaying = m.getMethod("isPlaying");
            } catch (Throwable ignored) {
            }
            try {
                position = m.getMethod("getPositionMs");
            } catch (Throwable ignored) {
            }
            try {
                lyricsField = m.getDeclaredField("currentLyrics");
                lyricsField.setAccessible(true);
            } catch (Throwable ignored) {
            }
            try {
                stateField = m.getDeclaredField("state");
                stateField.setAccessible(true);
            } catch (Throwable ignored) {
            }
            try {
                Class<?> settings = Class.forName(MORPHE_SETTINGS, true, loader);
                enabledSetting = settings.getField("LYRICS_ENABLED").get(null);
                settingGet = enabledSetting.getClass().getMethod("get");
            } catch (Throwable ignored) {
                enabledSetting = null;
            }
            Log.i(TAG, "lyrics for Maps from Morphe's Third-party lyrics");
        } catch (Throwable t) {
            Log.i(TAG, "Morphe's Third-party lyrics isn't in this YouTube Music: no lyrics for Maps");
            manager = null;
        }
    }
}
