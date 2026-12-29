package id.ikuradachi.onmitsu.extension.crunchyroll;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

/**
 * Pure Java match-and-sync loop with per-item failure isolation and exponential backoff.
 */
final class AniListSyncQueue {
    static final long MIN_RETRY_MS = TimeUnit.MINUTES.toMillis(1);
    static final long MAX_RETRY_MS = TimeUnit.HOURS.toMillis(1);

    interface MatchLookup {
        String findMatch(String id) throws Exception;
    }

    interface MediaSync {
        AniListClient.SyncResult syncMedia(int mediaId, int number) throws Exception;
    }

    private static final class PendingGroup {
        int maxNumber;
        final Map<String, String> done = new LinkedHashMap<>();
    }

    private static final class Backoff {
        final long retryAt;
        final long nextDelay;

        Backoff(long retryAt, long nextDelay) {
            this.retryAt = retryAt;
            this.nextDelay = nextDelay;
        }
    }

    private final AniListStore store;
    private final MediaSync mediaSync;
    private final Runnable onDisconnect;
    private final Consumer<AniListClient.SyncResult> onSynced;
    private final LongSupplier clock;
    private final BiConsumer<String, Throwable> warn;

    private volatile long rateLimitUntil;
    private final ConcurrentHashMap<String, Backoff> backoffs = new ConcurrentHashMap<>();

    AniListSyncQueue(AniListStore store, MediaSync mediaSync, Runnable onDisconnect,
                     Consumer<AniListClient.SyncResult> onSynced, LongSupplier clock,
                     BiConsumer<String, Throwable> warn) {
        this.store = store;
        this.mediaSync = mediaSync;
        this.onDisconnect = onDisconnect;
        this.onSynced = onSynced;
        this.clock = clock;
        this.warn = warn;
    }

    void resetRetry() {
        rateLimitUntil = 0;
        backoffs.clear();
    }

    void clearItemBackoffs() {
        backoffs.clear();
    }

    long rateLimitUntil() {
        return rateLimitUntil;
    }

    long retryAtForEpisode(String id) {
        Backoff backoff = backoffs.get("e:" + id);
        return backoff == null ? 0 : backoff.retryAt;
    }

    long retryDelayForEpisode(String id) {
        Backoff backoff = backoffs.get("e:" + id);
        return backoff == null ? MIN_RETRY_MS : backoff.nextDelay;
    }

    long retryAtForMedia(int mediaId) {
        Backoff backoff = backoffs.get("m:" + mediaId);
        return backoff == null ? 0 : backoff.retryAt;
    }

    long retryDelayForMedia(int mediaId) {
        Backoff backoff = backoffs.get("m:" + mediaId);
        return backoff == null ? MIN_RETRY_MS : backoff.nextDelay;
    }

    private void recordBackoff(String key) {
        long now = clock.getAsLong();
        backoffs.compute(key, (k, prev) -> {
            long delay = prev == null ? MIN_RETRY_MS : prev.nextDelay;
            return new Backoff(now + delay, Math.min(delay * 2, MAX_RETRY_MS));
        });
    }

    void syncPending(MatchLookup lookup) {
        long now = clock.getAsLong();
        if (now < rateLimitUntil) return;
        Map<Integer, PendingGroup> groups = new LinkedHashMap<>();
        for (String id : store.pending()) {
            String epKey = "e:" + id;
            Backoff epBackoff = backoffs.get(epKey);
            if (epBackoff != null && now < epBackoff.retryAt) continue;
            try {
                String match = lookup.findMatch(id);
                backoffs.remove(epKey);
                if (match == null) {
                    store.remove(AniListStore.PENDING + id);
                    store.markUnmatched(id);
                    continue;
                }
                String[] parts = match.split(":");
                int mediaId = Integer.parseInt(parts[0]);
                int number = Integer.parseInt(parts[1]);
                PendingGroup group = groups.computeIfAbsent(mediaId, k -> new PendingGroup());
                group.maxNumber = Math.max(group.maxNumber, number);
                group.done.put(id, parts[2]);
            } catch (AniListClient.DisconnectedException e) {
                onDisconnect.run();
                return;
            } catch (AniListClient.PermanentSyncException e) {
                backoffs.remove(epKey);
                warn.accept("dropping unrecoverable sync for " + id, e);
                store.remove(AniListStore.PENDING + id);
                store.markUnmatched(id);
            } catch (AniListClient.RateLimitException e) {
                warn.accept("match failed for " + id + ", will retry", e);
                rateLimitUntil = clock.getAsLong() + e.waitMs;
                return;
            } catch (Exception e) {
                warn.accept("match failed for " + id + ", will retry", e);
                recordBackoff(epKey);
            }
        }

        for (Map.Entry<Integer, PendingGroup> item : groups.entrySet()) {
            int mediaId = item.getKey();
            String mediaKey = "m:" + mediaId;
            Backoff mediaBackoff = backoffs.get(mediaKey);
            if (mediaBackoff != null && clock.getAsLong() < mediaBackoff.retryAt) continue;
            PendingGroup group = item.getValue();
            try {
                AniListClient.SyncResult synced = mediaSync.syncMedia(mediaId, group.maxNumber);
                backoffs.remove(mediaKey);
                onSynced.accept(synced);
                store.finishSynced(group.done);
            } catch (AniListClient.DisconnectedException e) {
                onDisconnect.run();
                return;
            } catch (AniListClient.PermanentSyncException e) {
                backoffs.remove(mediaKey);
                warn.accept("dropping unrecoverable sync for media " + mediaId, e);
                store.dropPending(group.done.keySet());
                store.markUnmatchedAll(group.done.keySet());
            } catch (AniListClient.RateLimitException e) {
                warn.accept("sync failed for media " + mediaId + ", will retry", e);
                rateLimitUntil = clock.getAsLong() + e.waitMs;
                return;
            } catch (Exception e) {
                warn.accept("sync failed for media " + mediaId + ", will retry", e);
                recordBackoff(mediaKey);
            }
        }
    }
}
