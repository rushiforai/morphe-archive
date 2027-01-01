package app.voidhack.extension.applemusic.smartplaylist;

import app.voidhack.extension.applemusic.shared.MusicReflection;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistLibrary.Track;

import static app.voidhack.extension.applemusic.shared.MusicReflection.call;

final class SmartPlaylistQueue {
    final List<Object> songs = new ArrayList<>();
    final int start;

    // Null means no search. An empty search result must never fall back to the whole mix.
    SmartPlaylistQueue(List<Track> tracks, List<String> search, String selected) {
        Iterable<Track> order = tracks;
        if (search != null) {
            Map<String, Track> available = new HashMap<>();
            for (Track track : tracks) available.put(track.key, track);
            List<Track> matches = new ArrayList<>();
            for (String key : search) {
                Track track = available.remove(key);
                if (track != null) matches.add(track);
            }
            order = matches;
        }
        int index = selected == null ? 0 : -1;
        for (Track track : order) {
            if (!track.playable) continue;
            if (track.key.equals(selected)) index = songs.size();
            songs.add(track.song);
        }
        start = songs.isEmpty() ? -1 : index;
    }

    static Object prepare(List<Object> songs, int start, boolean shuffle) {
        try {
            Object builder = MusicReflection.create(
                    "com.apple.android.music.playback.queue.LibraryItemListPlaybackQueueItemProvider$Builder");
            return build(builder, songs, start, shuffle);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            return null;
        }
    }

    static void release(Object provider) {
        if (provider == null) return;
        try {
            call(provider, "release", false);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
    }

    // The source interface is obfuscated differently in each release. Apple's builder
    // consumes it synchronously and copies PlaybackItems into its own library queue.
    static Object build(Object builder, List<Object> songs, int start, boolean shuffle)
            throws ReflectiveOperationException {
        if (songs.isEmpty() || start < 0 || start >= songs.size()) throw new IllegalArgumentException();
        for (Method method : builder.getClass().getMethods()) {
            if (!method.getName().equals("dataSource") || method.getParameterCount() != 2) continue;
            Class<?> type = method.getParameterTypes()[0];
            Object source = Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                    (proxy, operation, args) -> {
                        switch (operation.getName()) {
                            case "getItemCount": return songs.size();
                            case "getItemAtIndex": return songs.get((Integer) args[0]);
                            case "isGroupedCollectionItemDataSource": return false;
                            case "equals": return proxy == args[0];
                            case "hashCode": return System.identityHashCode(proxy);
                            case "toString": return "Local smart playlist";
                            default: throw new UnsupportedOperationException(operation.getName());
                        }
                    });
            method.invoke(builder, source, null);
            call(builder, "globalShuffleMode", shuffle ? 1 : 0);
            call(builder, "shuffleMode", shuffle ? 1 : 0);
            call(builder, "startItemIndex", shuffle ? -1 : start);
            Object provider = call(builder, "build");
            if ((Integer) call(provider, "getItemCount") != songs.size()) {
                call(provider, "release", false);
                throw new IllegalStateException("Incomplete library queue");
            }
            return provider;
        }
        throw new NoSuchMethodException("Library playlist dataSource");
    }
}
