package app.ayham.extension.music.features;

import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Morphe's lyrics, read by reflection: the synced lines the canvas uses, and the lyrics clock during
 * an automix mix. Morphe draws the lyric line itself (its live strip, Morphe 2.5.0); its clock reads
 * YT's player, which is held or runs ahead while our decks play, so during a mix the clock is ours.
 */
public final class LyricTiming {
    private static final String TAG = "AyhamScreen";
    private static final String MANAGER = "app.morphe.extension.music.patches.lyrics.LyricsManager";

    private static boolean ready;
    private static Method getInstance, lines, lineStart, lineText, synced, isEmpty;
    private static Field current, lyricsVideo;

    private LyricTiming() {
    }

    /** "Morphe's are for another song" said once per pair of songs. */
    private static final Once otherSongSaid = new Once();

    /** A line said once for each key in a row: true the first time a key comes, false while it repeats. */
    static final class Once {
        private String last;

        boolean first(String key) {
            if (key.equals(last)) return false;
            last = key;
            return true;
        }
    }

    private static void init() throws Exception {
        if (ready) return;
        Class<?> m = Class.forName(MANAGER);
        getInstance = m.getMethod("getInstance");
        current = m.getDeclaredField("currentLyrics");
        current.setAccessible(true);
        try {
            lyricsVideo = m.getDeclaredField("lyricsVideoId");
            lyricsVideo.setAccessible(true);
        } catch (Throwable t) {
            lyricsVideo = null; // another Morphe version: the lyrics are taken as the playing song's
        }
        Class<?> lyrics = Class.forName("app.morphe.extension.music.patches.lyrics.model.Lyrics");
        Class<?> line = Class.forName("app.morphe.extension.music.patches.lyrics.model.LyricsLine");
        lines = lyrics.getMethod("lines");
        synced = lyrics.getMethod("synced");
        isEmpty = lyrics.getMethod("isEmpty");
        lineStart = line.getMethod("startTimeMs");
        lineText = line.getMethod("text");
        ready = true;
    }

    /**
     * The time-synced lines Morphe already has for this video ({starts, texts}), or null: none yet,
     * plain lyrics, or another song's (the canvas never fetches lyrics itself, canvas.md §6 rule 11).
     */
    static Object[] syncedFor(String videoId) {
        try {
            init();
            Object m = getInstance.invoke(null);
            Object lyr = current.get(m);
            if (lyr == null || (Boolean) isEmpty.invoke(lyr) || !(Boolean) synced.invoke(lyr)) return null;
            Object lv = lyricsVideo == null ? null : lyricsVideo.get(m);
            if (!isFor(videoId, lv == null ? "" : String.valueOf(lv), app.ayham.extension.music.automix.Automix.currentId())) {
                // once per pair: asked every second for a whole song, it was logged every second
                if (otherSongSaid.first(videoId + ">" + lv)) Log.i(TAG, "synced lines for " + videoId + ": Morphe's are for " + lv);
                return null;
            }
            List<?> ls = (List<?>) lines.invoke(lyr);
            long[] st = new long[ls.size()];
            String[] tx = new String[ls.size()];
            for (int i = 0; i < ls.size(); i++) {
                st[i] = (Long) lineStart.invoke(ls.get(i));
                tx[i] = String.valueOf(lineText.invoke(ls.get(i)));
            }
            return new Object[]{st, tx};
        } catch (Throwable t) {
            Log.i(TAG, "synced lines for " + videoId + ": unreadable: " + t);
            return null;
        }
    }

    /**
     * Whether Morphe's lyrics are [videoId]'s. Morphe's id can be empty: they are the playing song's then,
     * never those of a song ahead in the queue or one being downloaded (until 2026-12-22 they were taken for it).
     */
    static boolean isFor(String videoId, String lyricsId, String playing) {
        if (videoId == null) return true;
        return videoId.equals(lyricsId.isEmpty() ? playing : lyricsId);
    }

    // ---- the lyrics clock during a mix ----

    private static Method own;
    /** Set while Morphe's own clock is read from here (the hook then leaves it alone). */
    private static boolean readingOwn;
    /** Morphe's clock where a loop mix began holding the lines, and the lyrics it was for; -1 = none. */
    private static long heldPos = -1;
    private static String heldFor;

    /**
     * Injection point: start of Morphe's LyricsManager.computeExpectedPositionMs() (the player time its
     * lyrics run on, before its offsets). -1 leaves Morphe's own; anything else is used instead:
     * - a loop mix holding the lines: the time where the hold began, as YT's player runs on while
     *   the loop repeats, so Morphe's line would be ahead of what is heard;
     * - between YT moving on and the hand-over: the incoming song's time on our deck, when Morphe's
     *   lyrics are that song's (YT's player is held silent there).
     */
    public static long deckPositionMs(Object manager) {
        if (readingOwn) return -1;
        try {
            init();
            String lyricsId = lyricsVideo == null ? null : String.valueOf(lyricsVideo.get(manager));
            if (app.ayham.extension.music.automix.Automix.holdLyrics()) {
                if (heldPos < 0 || !java.util.Objects.equals(heldFor, lyricsId)) {
                    heldPos = ownPosition(manager);
                    heldFor = lyricsId;
                }
                return heldPos;
            }
            heldPos = -1;
            return deckFor(lyricsId, app.ayham.extension.music.automix.Automix.incomingId(),
                    app.ayham.extension.music.automix.Automix.incomingHeardMs());
        } catch (Throwable t) {
            return -1;
        }
    }

    private static long ownPosition(Object manager) throws Exception {
        if (own == null) {
            own = manager.getClass().getDeclaredMethod("computeExpectedPositionMs");
            own.setAccessible(true);
        }
        readingOwn = true;
        try {
            return (Long) own.invoke(manager);
        } finally {
            readingOwn = false;
        }
    }

    /**
     * The deck's position [ms] counts only when Morphe's lyrics belong to the incoming song. Morphe's
     * id can be empty (unknown): then they are taken as the deck's own song's, as YT has moved on to it.
     */
    static long deckFor(String lyricsVideoId, String incomingId, long ms) {
        if (ms < 0 || incomingId == null) return -1;
        boolean unknown = lyricsVideoId == null || lyricsVideoId.isEmpty() || "null".equals(lyricsVideoId);
        return unknown || incomingId.equals(lyricsVideoId) ? ms : -1;
    }
}
