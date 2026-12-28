package app.spotifybyd.extension.widget;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * The song's lyrics: on YouTube Music, from Morphe's "Third-party lyrics" patch (its LyricsManager, with the user's
 * lyrics offset applied); on Spotify, from the media session's extras populated by {@code SpotifyLyrics}.
 */
final class Lyrics {
    private static final String MORPHE = "app.morphe.extension.music.";
    private static final String KEY_STATE = "app.mapsvoice.nowplaying.LYRICS_STATE";
    private static final String KEY_LINES = "app.mapsvoice.nowplaying.LYRICS_LINES";
    private static final String KEY_TIMES = "app.mapsvoice.nowplaying.LYRICS_TIMES";
    private static final String KEY_LYRICS_ID = "app.mapsvoice.nowplaying.LYRICS_ID";
    private static final long NEVER = -1;

    private final Runnable found;
    private boolean asked;
    private volatile boolean looked;
    private Object manager, setting;
    private Method has, timed, position, get;
    private Field current, state;
    private Object last;
    private String lastId;
    private String[] lines;
    private long[] times;

    /** [found] is called when Morphe's lyrics were looked for, which takes a moment. */
    Lyrics(Runnable found) {
        this.found = found;
    }

    /** Fills in the lyrics. Returns in how many ms the next line starts (-1: unknown). */
    long read(Now now, Bundle extras, boolean spotify) {
        now.lines = null;
        now.line = -1;
        now.timed = false;
        now.lyricsNote = null;
        if (spotify) return readFromExtras(now, extras);
        try {
            if (!looked) {
                // On the main thread: Morphe's lyrics are made on first use, and are made for that thread.
                if (!asked) new Handler(Looper.getMainLooper()).post(() -> {
                    look();
                    looked = true;
                    found.run();
                });
                asked = true;
                now.lyricsNote = "Lyrics show here while a song plays";
                return NEVER;
            }
            if (manager == null) {
                now.lyricsNote = "Lyrics need Morphe\u2019s Third-party lyrics patch";
                return NEVER;
            }
            if (setting != null && Boolean.FALSE.equals(get.invoke(setting))) {
                now.lyricsNote = "Lyrics are turned off in YouTube Music\u2019s Morphe settings";
                return NEVER;
            }
            if (now.title == null) {
                now.lyricsNote = "Lyrics show here while a song plays";
                return NEVER;
            }
            if (!Boolean.TRUE.equals(has.invoke(manager))) {
                last = null;
                String s = String.valueOf(state == null ? null : state.get(manager));
                now.lyricsNote = "LOADING".equals(s) ? "Looking for the lyrics\u2026" : "IDLE".equals(s) ? "Lyrics show here while a song plays" : "No lyrics for this song";
                return NEVER;
            }
            copy();
            if (lines == null) {
                now.lyricsNote = "No lyrics for this song";
                return NEVER;
            }
            now.lines = lines;
            now.timed = Boolean.TRUE.equals(timed.invoke(manager)) && times[times.length - 1] >= 0;
            if (!now.timed) {
                // No times: the part of the text that matches how far the song is.
                if (now.duration > 0) now.line = (int) Math.min(lines.length - 1, lines.length * now.position / now.duration);
                return NEVER;
            }
            long at = position == null ? now.position : (Long) position.invoke(manager);
            for (int i = 0; i < times.length; i++) {
                if (times[i] < 0) continue;
                if (times[i] > at) return times[i] - at;
                now.line = i;
            }
        } catch (Throwable t) {
            Log.w(MusicWidgets.TAG, "Could not read the lyrics", t);
            if (now.lines == null) now.lyricsNote = "No lyrics for this song";
        }
        return NEVER;
    }

    /** Spotify's lyrics from its media session's extras (populated by SpotifyLyrics). */
    private long readFromExtras(Now now, Bundle extras) {
        if (now.title == null) {
            now.lyricsNote = "Lyrics show here while a song plays";
            return NEVER;
        }
        String s = extras == null ? null : extras.getString(KEY_STATE);
        if (s == null || "loading".equals(s)) {
            now.lyricsNote = "loading".equals(s) ? "Looking for the lyrics\u2026" : "Lyrics show here while a song plays";
            return NEVER;
        }
        String[] text = extras.getStringArray(KEY_LINES);
        if ("none".equals(s) || text == null || text.length == 0) {
            lastId = null;
            now.lyricsNote = "No lyrics for this song";
            return NEVER;
        }
        String id = extras.getString(KEY_LYRICS_ID);
        if (id == null || !id.equals(lastId)) {
            lastId = id;
            lines = text;
            times = extras.getLongArray(KEY_TIMES);
        }
        now.lines = lines;
        now.timed = "synced".equals(s) && times != null && times.length == lines.length;
        if (!now.timed) {
            if (now.duration > 0) now.line = (int) Math.min(lines.length - 1, lines.length * now.position / now.duration);
            return NEVER;
        }
        for (int i = 0; i < times.length; i++) {
            if (times[i] < 0) continue;
            if (times[i] > now.position) return times[i] - now.position;
            now.line = i;
        }
        return NEVER;
    }

    private void copy() throws Exception {
        Object lyrics = current.get(manager);
        if (lyrics == last) return;
        last = lyrics;
        lines = null;
        if (lyrics == null) return;
        List<?> list = (List<?>) lyrics.getClass().getMethod("lines").invoke(lyrics);
        if (list == null || list.isEmpty()) return;
        String[] text = new String[list.size()];
        long[] start = new long[text.length];
        for (int i = 0; i < text.length; i++) {
            Object line = list.get(i), words = line.getClass().getMethod("text").invoke(line), ms = line.getClass().getMethod("startTimeMs").invoke(line);
            text[i] = words == null ? "" : words.toString().trim();
            start[i] = ms instanceof Long ? (Long) ms : -1;
        }
        times = start;
        lines = text;
    }

    private void look() {
        ClassLoader loader = Lyrics.class.getClassLoader();
        try {
            Class<?> c = Class.forName(MORPHE + "patches.lyrics.LyricsManager", true, loader);
            Object m = c.getMethod("getInstance").invoke(null);
            has = c.getMethod("hasLyrics");
            timed = c.getMethod("areLyricsSynced");
            current = c.getDeclaredField("currentLyrics");
            current.setAccessible(true);
            try {
                position = c.getMethod("getPositionMs");
                state = c.getDeclaredField("state");
                state.setAccessible(true);
            } catch (Throwable ignored) {
            }
            try {
                setting = Class.forName(MORPHE + "settings.Settings", true, loader).getField("LYRICS_ENABLED").get(null);
                get = setting.getClass().getMethod("get");
            } catch (Throwable ignored) {
                setting = null;
            }
            manager = m;
        } catch (Throwable t) {
            Log.i(MusicWidgets.TAG, "No lyrics on the widgets: Morphe's Third-party lyrics isn't in this YouTube Music (" + t + ")");
        }
    }
}
