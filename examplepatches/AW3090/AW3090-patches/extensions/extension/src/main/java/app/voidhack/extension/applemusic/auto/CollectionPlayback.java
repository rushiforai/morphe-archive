package app.voidhack.extension.applemusic.auto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Carries a tapped track through the same native query coroutine used for browsing its parent. */
public final class CollectionPlayback extends ArrayList<Object> {
    public interface Tracks {
        Serializable voidhackQueueForTrack(long trackId, String featureName);
        void release();
    }

    private final long trackId;
    private final String featureName;

    private CollectionPlayback(List<?> parent, long trackId, String featureName) {
        super(parent);
        this.trackId = trackId;
        this.featureName = featureName;
    }

    public static CollectionPlayback selection(List<?> path, String featureName) {
        if (path == null || path.size() < 4) return null;
        int last = path.size() - 1;
        if (!(path.get(last) instanceof String leaf)) return null;
        List<?> parent = path.subList(0, last);
        if (!LibraryLists.isAllSongs(parent)
                && !(LibraryBrowse.enabled() && LibraryBrowse.collectionType(parent) != 0)) return null;
        int dash = leaf.indexOf('-');
        if (dash < 1) return null;
        try {
            // The library's playback-item content types include classical movements and uploaded tracks.
            return switch (Integer.parseInt(leaf.substring(0, dash))) {
                case 1, 2, 14, 27, 30, 36, 42 ->
                        new CollectionPlayback(parent, Long.parseLong(leaf.substring(dash + 1)), featureName);
                default -> null;
            };
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    // Apple persists the Auto parent path as the queue provider's playback feature name.
    public static boolean isCollectionFeature(String name) {
        if (name == null || !name.startsWith("library / ")) return false;
        int last = name.lastIndexOf(" / ");
        return LibraryBrowse.typeOf(name.substring(last + 3)) != 0;
    }

    public Serializable queue(Tracks tracks) {
        try {
            return tracks.voidhackQueueForTrack(trackId, featureName);
        } finally {
            tracks.release();
        }
    }
}
