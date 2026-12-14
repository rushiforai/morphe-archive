package app.archivetune.microg.extension;

import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Support for the "Always show playlist shuffle" patch.
 *
 * ArchiveTune shows a playlist page's Shuffle button only if it found a shuffle option in the page YouTube sent,
 * and it only looks at the first entry of the playlist's menu. For some playlists, such as YouTube's own Recap
 * playlists, that check fails even though YouTube offers "Shuffle play", so the button is missing.
 *
 * ArchiveTune's Shuffle button does not actually need YouTube's option: it loads the playlist by its ID and
 * shuffles it on the device. So when a playlist page comes back without one, this fills in a standard YouTube
 * Music shuffle option for the same playlist. Playlists that already have one, and mixes (IDs starting with
 * "RD", which ArchiveTune plays in order on purpose), are left unchanged.
 */
public final class PlaylistShuffle {
    /** The "params" YouTube Music uses for playing a playlist shuffled. */
    private static final String SHUFFLE_PARAMS = "wAEB8gECKAE%3D";

    private static volatile Constructor<?> cachedConstructor;

    private PlaylistShuffle() {
    }

    /**
     * Injected right after YouTube.playlist() creates the page's PlaylistItem. Changes nothing unless the item
     * has no shuffle option. Must never throw.
     */
    public static void addMissingShuffle(Object playlistItem) {
        try {
            if (playlistItem == null) return;
            Class<?> itemClass = playlistItem.getClass();

            Field shuffleField = itemClass.getDeclaredField("shuffleEndpoint");
            shuffleField.setAccessible(true);
            if (shuffleField.get(playlistItem) != null) return;

            Field idField = itemClass.getDeclaredField("id");
            idField.setAccessible(true);
            Object id = idField.get(playlistItem);
            String playlistId = shufflePlaylistIdFor(id instanceof String ? (String) id : null);
            if (playlistId == null) return;

            Constructor<?> constructor = endpointConstructor(shuffleField.getType());
            if (constructor == null) return;

            // WatchEndpoint(videoId, playlistId, playlistSetVideoId, params, index, watchEndpointMusicSupportedConfigs)
            Object endpoint = constructor.newInstance(null, playlistId, null, SHUFFLE_PARAMS, null, null);
            shuffleField.set(playlistItem, endpoint);
        } catch (Throwable t) {
            Log.w(MicroGAuth.TAG, "could not add the playlist shuffle option", t);
        }
    }

    /**
     * The playlist ID to shuffle, or null if this playlist should not get a shuffle option: no ID, or a mix
     * ("RD..."). Browse IDs ("VL" + playlist ID) are turned into the playlist ID.
     */
    static String shufflePlaylistIdFor(String id) {
        if (id == null) return null;
        String value = id.trim();
        if (value.startsWith("VL")) value = value.substring(2);
        if (value.isEmpty() || value.startsWith("RD")) return null;
        return value;
    }

    /**
     * WatchEndpoint's public constructor that takes every field: four Strings, an Integer and the music config.
     * Found by its parameter types so a renamed config class does not matter.
     */
    static Constructor<?> endpointConstructor(Class<?> endpointClass) {
        Constructor<?> cached = cachedConstructor;
        if (cached != null && cached.getDeclaringClass() == endpointClass) return cached;

        for (Constructor<?> candidate : endpointClass.getDeclaredConstructors()) {
            if (!Modifier.isPublic(candidate.getModifiers()) || candidate.isSynthetic()) continue;
            Class<?>[] types = candidate.getParameterTypes();
            if (types.length == 6
                    && types[0] == String.class
                    && types[1] == String.class
                    && types[2] == String.class
                    && types[3] == String.class
                    && types[4] == Integer.class
                    && !types[5].isPrimitive()) {
                candidate.setAccessible(true);
                cachedConstructor = candidate;
                return candidate;
            }
        }
        Log.w(MicroGAuth.TAG, "WatchEndpoint constructor not found; playlist shuffle option not added");
        return null;
    }
}
