package app.archivetune.microg.extension;

import android.os.SystemClock;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Support for the "Boost perceived shuffle speed" patch.
 *
 * ArchiveTune shuffles a YouTube playlist by loading every page of it first, one after another, and only then
 * starts playing. Its player can already start one song at once and add the rest of the queue behind it (that is
 * how song radio starts), but the playlist shuffle queue never names a first song.
 *
 * This remembers the songs of the last few playlist pages the app loaded, and gives the shuffle queue a random one
 * of them as its first song. The app then loads and shuffles the whole playlist as before and adds it after that
 * song, leaving that song out so it does not play twice.
 *
 * If nothing is remembered for a playlist, or anything goes wrong, shuffle works exactly as it did without this.
 * Only song lists already held by the app are kept, in memory.
 */
public final class ShuffleFastStart {
    /** How many playlists to remember. Each is only a list of songs the app had already loaded. */
    private static final int MAX_PLAYLISTS = 3;

    /** A playlist that loads quicker than this needs no "loaded" message. */
    private static final long SLOW_LOAD_MS = 2_000L;

    /** After this long, a load that finishes belongs to something else. */
    private static final long FORGET_LOAD_MS = 5 * 60_000L;

    /** The app still has to add the songs to the queue after the playlist has loaded. */
    private static final long MESSAGE_DELAY_MS = 1_000L;

    private static final String APP = "moe.rukamori.archivetune.";

    private static final Map<String, List<?>> LOADED = new LinkedHashMap<>();
    private static final Random RANDOM = new Random();

    /** The playlist whose shuffle started early and is still loading, or null. Guarded by LOADED. */
    private static String waitingFor;
    private static long waitingSince;

    private ShuffleFastStart() {
    }

    /**
     * Injected at the start of PlaylistPage's constructor. The app builds one when it opens a playlist (first page)
     * and one when it has loaded all of it, so the second replaces the first. Only the second, or a playlist with a
     * single page, has no continuation left. Must never throw.
     */
    public static void rememberPage(Object playlistItem, List<?> songs, String songsContinuation, String continuation) {
        try {
            if (playlistItem == null || songs == null || songs.isEmpty()) return;
            String id = playlistKey((String) read(playlistItem, "id"));
            if (id == null) return;
            boolean complete = isBlank(songsContinuation) && isBlank(continuation);
            boolean tell = false;
            synchronized (LOADED) {
                if (complete && id.equals(waitingFor)) {
                    long took = SystemClock.elapsedRealtime() - waitingSince;
                    tell = took >= SLOW_LOAD_MS && took < FORGET_LOAD_MS;
                    waitingFor = null;
                }
                LOADED.remove(id); // so that putting it back makes it the newest
                LOADED.put(id, songs);
                while (LOADED.size() > MAX_PLAYLISTS) LOADED.remove(LOADED.keySet().iterator().next());
            }
            if (tell) StatusMessages.show(StatusMessages.PLAYLIST_LOADED, MESSAGE_DELAY_MS);
        } catch (Throwable t) {
            Log.w(MicroGAuth.TAG, "could not remember a playlist page", t);
        }
    }

    /**
     * Injected at the start of YouTubePlaylistShuffleQueue.getPreloadItem(), which then returns its preloadItem
     * field as usual. Fills that field once, so every later call gives the same song. Must never throw.
     */
    public static void chooseFirstSong(Object queue) {
        try {
            Field target = queue.getClass().getDeclaredField("preloadItem");
            target.setAccessible(true);
            if (target.get(queue) != null) return;

            String id = playlistKey((String) read(queue, "playlistId"));
            List<?> loaded;
            synchronized (LOADED) {
                loaded = id == null ? null : LOADED.get(id);
            }
            if (loaded == null) return;

            Object song = pick(new ArrayList<>(loaded), queue.getClass().getClassLoader());
            if (song == null) return;
            target.set(queue, song);
            synchronized (LOADED) {
                waitingFor = id;
                waitingSince = SystemClock.elapsedRealtime();
            }
        } catch (Throwable t) {
            Log.w(MicroGAuth.TAG, "could not choose a first song for shuffle", t);
        }
    }

    /**
     * A random song as the player's MediaMetadata, or null. The app filters the rest of the queue by "Hide explicit"
     * and "Hide video songs", but not a preloaded song, so the same rules are applied here. (It does check blocked
     * artists on a preloaded song itself.)
     */
    private static Object pick(List<?> songs, ClassLoader loader) throws ReflectiveOperationException {
        Map<?, ?> settings = settings(loader);
        boolean hideExplicit = isOn(settings, "hideExplicit");
        boolean hideVideo = isOn(settings, "hideVideo");

        Method convert = null;
        Collections.shuffle(songs, RANDOM);
        for (Object song : songs) {
            if (song == null) continue;
            if (convert == null) {
                convert = Class.forName(APP + "models.MediaMetadataKt", true, loader)
                        .getMethod("toMediaMetadata", song.getClass());
            }
            Object metadata = convert.invoke(null, song);
            if (metadata == null) continue;
            if (hideExplicit && Boolean.TRUE.equals(read(metadata, "explicit"))) continue;
            if (hideVideo && Boolean.TRUE.equals(read(metadata, "isMusicVideo"))) continue;
            return metadata;
        }
        return null;
    }

    /** The app's settings as it holds them in memory (utils/PreferenceStore), or null if they can't be read. */
    private static Map<?, ?> settings(ClassLoader loader) {
        try {
            Field field = Class.forName(APP + "utils.PreferenceStore", true, loader).getDeclaredField("_prefs");
            field.setAccessible(true);
            Object preferences = call(field.get(null), "getValue");
            return preferences == null ? null : (Map<?, ?>) call(preferences, "asMap");
        } catch (Throwable t) {
            Log.w(MicroGAuth.TAG, "could not read settings for shuffle; hiding explicit and video songs", t);
            return null;
        }
    }

    /** Settings that can't be read count as on, so a song the user hides never starts. A missing one is off. */
    static boolean isOn(Map<?, ?> settings, String name) {
        if (settings == null) return true;
        for (Map.Entry<?, ?> entry : settings.entrySet()) {
            // Preferences.Key.toString() is the setting's name.
            if (name.equals(String.valueOf(entry.getKey()))) return Boolean.TRUE.equals(entry.getValue());
        }
        return false;
    }

    /** One form for a playlist ID: browse IDs are "VL" + the ID. */
    static String playlistKey(String id) {
        if (id == null) return null;
        String value = id.trim();
        if (value.startsWith("VL")) value = value.substring(2);
        return value.isEmpty() ? null : value;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static Object read(Object target, String name) throws ReflectiveOperationException {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    private static Object call(Object target, String name) throws ReflectiveOperationException {
        Method method = target.getClass().getMethod(name);
        method.setAccessible(true);
        return method.invoke(target);
    }
}
