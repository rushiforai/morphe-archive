package app.voidhack.extension.applemusic.lyrics;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Native library rows and playback hooks expose two related sets of public getters.
final class PlaybackTrackReader {
    private static final Map<Class<?>, PlaybackTrackReader> readers = new ConcurrentHashMap<>();
    private final Map<String, Method> getters = new HashMap<>();

    private PlaybackTrackReader(Class<?> type) {
        for (Method m : type.getMethods()) {
            if (m.getParameterTypes().length == 0) getters.put(m.getName(), m);
        }
    }

    static LrclibModels.TrackQuery read(Object item) {
        return item == null ? null : readers.computeIfAbsent(item.getClass(), PlaybackTrackReader::new).query(item, false);
    }

    static LrclibModels.TrackQuery readLibrarySong(Object item) {
        return item == null ? null : readers.computeIfAbsent(item.getClass(), PlaybackTrackReader::new).query(item, true);
    }

    private Object value(Object item, String key) {
        Method getter = getters.get(key);
        if (getter != null) {
            try {
                return getter.invoke(item);
            } catch (ReflectiveOperationException ignored) {
                // Some getters require metadata that an offline item does not carry.
            }
        }
        return null;
    }

    private String string(Object item, String... names) {
        for (String name : names) {
            Object value = value(item, name);
            if (value == null) continue;
            String text = value.toString().trim();
            if (!text.isEmpty()) return text;
        }
        return "";
    }

    private long number(Object item, String name) {
        Object v = value(item, name);
        return v instanceof Number ? ((Number) v).longValue() : 0L;
    }

    private LrclibModels.TrackQuery query(Object item, boolean excludeMusicVideos) {
        long contentType = number(item, "getContentType");
        if ((excludeMusicVideos && contentType == 2) || contentType == 9 || contentType == 27 || contentType == 30
                || Boolean.TRUE.equals(value(item, "isLiveRadio"))) return null;
        if (!getters.containsKey("getContentType")) {
            long mediaType = number(item, "getType");
            if (mediaType == 3 || mediaType == 4) return null;
        }
        String id = string(item, "getId", "getPlaybackStoreId");
        if ("0".equals(id)) id = "";
        String subscription = string(item, "getSubscriptionStoreId");
        long persistent = number(item, "getPersistentId");
        String title = string(item, "getNowPlayingTitle", "getTitle", "getName");
        String artist = string(item, "getArtistName", "getNowPlayingSubtitle");
        String album = string(item, "getCollectionName", "getAlbumTitle");
        if (title.isEmpty() && id.isEmpty() && persistent == 0) return null;
        String trackKey = id;
        if (trackKey.isEmpty()) {
            trackKey = persistent == 0 ? LrclibMatcher.normalize(title) + "|" + LrclibMatcher.normalize(artist)
                    : "pid:" + persistent;
        }
        long adamId = 0L;
        if (!id.isEmpty()) {
            try { adamId = Long.parseLong(id); } catch (NumberFormatException ignored) {}
        }
        long duration = number(item, "getPlaybackDuration");
        if (duration > 36000) duration /= 1000;
        if (duration == 0) duration = number(item, "getDuration") / 1000;
        return new LrclibModels.TrackQuery(trackKey, adamId, number(item, "getQueueId"), title, artist, album,
                (int) Math.max(0, duration), Boolean.TRUE.equals(value(item, "hasLyrics")),
                Boolean.TRUE.equals(value(item, "hasCustomLyrics")), Boolean.TRUE.equals(value(item, "hasTimeSyncedLyrics")),
                LrclibMatcher.assignmentKey(subscription, trackKey), persistent);
    }
}
