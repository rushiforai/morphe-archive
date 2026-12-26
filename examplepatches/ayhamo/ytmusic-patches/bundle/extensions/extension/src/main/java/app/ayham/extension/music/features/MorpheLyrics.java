package app.ayham.extension.music.features;

import android.util.Log;

import java.io.File;
import java.lang.reflect.Method;

/**
 * Morphe's lyrics of downloaded songs (2.7.0: DownloadLyricsSync and its DownloadedLyricsStore, one
 * file a song, never trimmed). Morphe saves, shows, translates and deletes them; ours is only the
 * popup's say in it ({@link DownloadChoice#lyricsFor}), the switch turned on when the popup asks for
 * lyrics, and the songs' files for the export and for deletes Morphe does not see. By reflection:
 * without Morphe's lyrics patch every call here does nothing.
 */
public final class MorpheLyrics {
    private static final String TAG = "AyhamDownloads";
    private static final String LYRICS = "app.morphe.extension.music.patches.lyrics.";

    private MorpheLyrics() {
    }

    /** Turns Morphe's "save the lyrics of downloads" on; off, it neither saves nor shows them. */
    static void turnOn() {
        try {
            Object s = Class.forName("app.morphe.extension.music.settings.Settings").getField("LYRICS_AUTO_FETCH_DOWNLOADS").get(null);
            if (Boolean.TRUE.equals(s.getClass().getMethod("get").invoke(s))) return;
            Features.saveSetting(s, Boolean.TRUE);
            Log.i(TAG, "Morphe's lyrics of downloads switched on");
        } catch (Throwable t) {
            Log.w(TAG, "Morphe's lyrics of downloads could not be switched on: " + t);
        }
    }

    /** Where Morphe keeps the song's downloaded lyrics (there or not), or null when that can't be told. */
    static File file(String videoId) {
        try {
            Method m = Class.forName(LYRICS + "storage.DownloadedLyricsStore").getDeclaredMethod("lyricsFile", String.class);
            m.setAccessible(true);
            return (File) m.invoke(null, videoId);
        } catch (Throwable t) {
            Log.w(TAG, "Morphe's lyrics store is not reachable: " + t);
            return null;
        }
    }

    /**
     * The song's lyrics as Morphe writes them to an exported file (2.8.0: without its section labels,
     * and none from a source whose terms forbid it). Its kept file for lyrics without times, with its
     * switch off, and from a Morphe without that. Null: none.
     */
    static byte[] exported(String videoId) throws Exception {
        try {
            Object tags = Class.forName("app.morphe.extension.shared.patches.ExportLyricsTags").getMethod("forVideo", String.class).invoke(null, videoId);
            String lrc = tags == null ? null : (String) tags.getClass().getMethod("lrc").invoke(tags);
            if (lrc != null && !lrc.isEmpty()) return lrc.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            if (tags == null && savesDownloads()) return null;
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            // Morphe before 2.8.0
        }
        File f = file(videoId);
        return f == null || f.length() == 0 ? null : java.nio.file.Files.readAllBytes(f.toPath());
    }

    /** Morphe's "save the lyrics of downloads". */
    private static boolean savesDownloads() throws Exception {
        Object s = Class.forName("app.morphe.extension.music.settings.Settings").getField("LYRICS_AUTO_FETCH_DOWNLOADS").get(null);
        return Boolean.TRUE.equals(s.getClass().getMethod("get").invoke(s));
    }

    private static final ThreadLocal<Boolean> deleting = new ThreadLocal<>();

    /**
     * Injection point: start of Morphe's DownloadLyricsSync.onVideoRemoved, which YT's removal of one
     * song calls. False: not yet, our check of YT's database decides (the song may still be in a
     * downloaded playlist) and then deletes them.
     */
    public static boolean removes(String videoId) {
        if (Boolean.TRUE.equals(deleting.get()) || videoId == null || Features.appContext == null) return true;
        OfflineIndex.removed(videoId);
        return false;
    }

    /** The song left YT's downloads. */
    static void delete(String videoId) {
        DownloadChoice.forget(videoId);
        deleting.set(true);
        try {
            // first the sync: a save still under way is called off
            Class.forName(LYRICS + "DownloadLyricsSync").getMethod("onVideoRemoved", String.class).invoke(null, videoId);
            Class.forName(LYRICS + "storage.DownloadedLyricsStore").getMethod("delete", String.class).invoke(null, videoId);
        } catch (Throwable t) {
            Log.w(TAG, "Morphe's lyrics of " + videoId + " not deleted: " + t);
        } finally {
            deleting.remove();
        }
    }
}
