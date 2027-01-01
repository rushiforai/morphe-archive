package app.voidhack.extension.applemusic.quality;

import android.content.SharedPreferences;
import android.util.LruCache;

import java.util.Objects;

/** Track selection also runs for upcoming queue items. Only present evidence for the playing item. */
public final class SpatialRenditions {
    private static final LruCache<String, Boolean> candidates = new LruCache<>(32);
    private static final LruCache<Long, Boolean> playingMix = new LruCache<>(32);
    private static final LruCache<String, Boolean> manifests = new LruCache<>(32);
    private static long currentId = -1;
    private static boolean hasSeenCurrentItem;
    private static String storeId;
    private static int traits;
    private static SharedPreferences options;

    private SpatialRenditions() {}

    static synchronized void initialize(SharedPreferences preferences) {
        options = preferences;
    }

    public static synchronized void onCurrentItem(long id, int capabilities, String catalogId) {
        if (id == currentId && capabilities == traits && Objects.equals(catalogId, storeId)) return;
        boolean queueChanged = currentId != id;
        if (queueChanged) AudioQualityController.onQueueChanged(id);
        currentId = id;
        if (id != -1) hasSeenCurrentItem = true;
        traits = capabilities;
        storeId = catalogId;
        refreshCurrentEntry();
        AudioQualityMonitor.onCurrentQueueItemChanged(id, capabilities);
    }

    public static synchronized void onCandidates(String key, int group, boolean requested) {
        if (key == null || key.isEmpty()) return;
        Boolean previous = candidates.get(key);
        boolean available = group >= 0;
        if (!available && (!requested || previous != null)) return;
        if (Boolean.valueOf(available).equals(previous)) return;
        candidates.put(key, available);
        if (key.equals(storeId)) refreshCurrentEntry();
    }

    public static synchronized void onManifestWithBinaural(long catalogId) {
        String key = Long.toString(catalogId);
        if (manifests.put(key, true) == null && key.equals(storeId)) {
            refreshCurrentEntry();
        }
    }

    public static synchronized void onPlayingGroup(Object id, String group) {
        if (id instanceof Long key) {
            boolean binaural = group != null && group.contains("binaural");
            boolean wasPlayingBinaural = playingBinaural();
            playingMix.put(key, binaural);
            if (key == currentId && binaural != wasPlayingBinaural) {
                refreshCurrentEntry();
            }
        }
    }

    static synchronized boolean playingBinaural() {
        Boolean live = playingMix.get(currentId);
        return live != null ? live : AudioQualityController.restoredBinaural(currentId);
    }

    static synchronized Boolean binauralAvailable() {
        Boolean observed = observedAvailability();
        if (observed != null) return observed;
        return hasSavedOption() ? Boolean.TRUE : null;
    }

    private static Boolean observedAvailability() {
        if (playingBinaural()) return true;
        if (storeId == null) return null;
        Boolean observed = candidates.get(storeId);
        return observed != null ? observed : manifests.get(storeId);
    }

    private static boolean hasSavedOption() {
        return options != null && currentId != -1 && storeId != null && !storeId.isEmpty()
                && currentId == options.getLong("binaural_queue", -1)
                && storeId.equals(options.getString("binaural_store", null));
    }

    // Some tracks advertise the mix only in the manifest. Keep the switch for the restored item.
    private static void refreshCurrentEntry() {
        Boolean available = observedAvailability();
        if (options != null && currentId != -1 && storeId != null && !storeId.isEmpty()
                && available != null && available != hasSavedOption()) {
            options.edit().putLong("binaural_queue", available ? currentId : -1)
                    .putString("binaural_store", available ? storeId : null).apply();
        }
        AudioQualityController.requestQualityEntryRefresh();
    }

    static synchronized long currentQueueId() {
        return currentId;
    }

    static synchronized int resolveCapabilities(long openingId, int initialCapabilities) {
        if (currentId != -1 && currentId != openingId) {
            return traits;
        }
        return traits | initialCapabilities;
    }

    static synchronized boolean trackHasAtmos(long openingId, boolean initial) {
        return (traits & AudioQualityModels.CAP_DOLBY_ATMOS) != 0 || (initial && currentId == openingId);
    }

    static synchronized boolean playingBinauralForBadge(long boundQueueId) {
        return currentId == -1 && !hasSeenCurrentItem
                ? AudioQualityController.restoredBinaural(boundQueueId) : playingBinaural();
    }

    static synchronized boolean matchesBadgeQueue(long boundQueueId) {
        if (currentId != -1) return boundQueueId == currentId;
        return !hasSeenCurrentItem && boundQueueId != -1 && boundQueueId != 0;
    }
}
