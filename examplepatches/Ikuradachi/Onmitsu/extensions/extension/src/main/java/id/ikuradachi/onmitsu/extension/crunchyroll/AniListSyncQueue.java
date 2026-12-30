package id.ikuradachi.onmitsu.extension.crunchyroll;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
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
    static final long MARK_TTL_MS = TimeUnit.DAYS.toMillis(1);

    interface MatchLookup {
        String findMatch(String id) throws Exception;
    }

    interface MarkExpander {
        void expand(String contentIds) throws Exception;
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

    void clearMarkBackoff(String contentIds) {
        backoffs.remove("k:" + contentIds);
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

    static long earliest(long current, long candidate) {
        return candidate <= 0 ? current : (current <= 0 ? candidate : Math.min(current, candidate));
    }

    private long recordBackoff(String key, long now) {
        Backoff updated = backoffs.compute(key, (k, prev) -> {
            long delay = prev == null ? MIN_RETRY_MS : prev.nextDelay;
            return new Backoff(now + delay, Math.min(delay * 2, MAX_RETRY_MS));
        });
        return updated.retryAt;
    }

    /** When this was marked; a time that cannot be read counts as expired. */
    private long markedAt(String mark) {
        try {
            return Long.parseLong(store.get(AniListStore.MARK + mark));
        } catch (NumberFormatException e) {
            return -MARK_TTL_MS;
        }
    }

    /** Turns saved marks into pending episodes. Returns the earliest epoch millis to retry, or 0. */
    long expandMarks(MarkExpander expander) {
        long nextRetryAt = 0;
        for (String mark : store.marks()) {
            String key = "k:" + mark;
            Backoff backoff = backoffs.get(key);
            if (backoff != null && clock.getAsLong() < backoff.retryAt) {
                nextRetryAt = earliest(nextRetryAt, backoff.retryAt);
                continue;
            }
            try {
                expander.expand(mark);
            } catch (Exception e) {
                warn.accept("could not load marked " + mark, e);
                if (clock.getAsLong() - markedAt(mark) < MARK_TTL_MS) {
                    nextRetryAt = earliest(nextRetryAt, recordBackoff(key, clock.getAsLong()));
                    continue;
                }
            }
            backoffs.remove(key);
            store.remove(AniListStore.MARK + mark);
        }
        return nextRetryAt;
    }

    /** Returns the earliest epoch millis to retry, or 0 when nothing is waiting. */
    long syncPending(MatchLookup lookup) {
        Collection<String> pending = store.pending();
        if (pending.isEmpty()) return 0;
        long now = clock.getAsLong();
        if (now < rateLimitUntil) return rateLimitUntil;
        long nextRetryAt = 0;
        List<String> failed = new ArrayList<>();
        Map<Integer, PendingGroup> groups = new LinkedHashMap<>();
        for (String id : pending) {
            String epKey = "e:" + id;
            Backoff epBackoff = backoffs.get(epKey);
            if (epBackoff != null && now < epBackoff.retryAt) {
                nextRetryAt = earliest(nextRetryAt, epBackoff.retryAt);
                continue;
            }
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
                return 0;
            } catch (AniListClient.PermanentSyncException e) {
                backoffs.remove(epKey);
                warn.accept("dropping unrecoverable sync for " + id, e);
                store.remove(AniListStore.PENDING + id);
                store.markUnmatched(id);
            } catch (AniListClient.RateLimitException e) {
                warn.accept("match failed for " + id + ", will retry", e);
                rateLimitUntil = clock.getAsLong() + e.waitMs;
                return rateLimitUntil;
            } catch (Exception e) {
                warn.accept("match failed for " + id + ", will retry", e);
                failed.add(epKey);
            }
        }

        // One time for all, so episodes that fail together are retried together.
        long failedAt = clock.getAsLong();
        for (String epKey : failed) nextRetryAt = earliest(nextRetryAt, recordBackoff(epKey, failedAt));

        for (Map.Entry<Integer, PendingGroup> item : groups.entrySet()) {
            int mediaId = item.getKey();
            String mediaKey = "m:" + mediaId;
            Backoff mediaBackoff = backoffs.get(mediaKey);
            if (mediaBackoff != null && clock.getAsLong() < mediaBackoff.retryAt) {
                nextRetryAt = earliest(nextRetryAt, mediaBackoff.retryAt);
                continue;
            }
            PendingGroup group = item.getValue();
            try {
                AniListClient.SyncResult synced = mediaSync.syncMedia(mediaId, group.maxNumber);
                backoffs.remove(mediaKey);
                onSynced.accept(synced);
                store.finishSynced(group.done);
            } catch (AniListClient.DisconnectedException e) {
                onDisconnect.run();
                return 0;
            } catch (AniListClient.PermanentSyncException e) {
                backoffs.remove(mediaKey);
                warn.accept("dropping unrecoverable sync for media " + mediaId, e);
                store.dropPending(group.done.keySet());
                store.markUnmatchedAll(group.done.keySet());
            } catch (AniListClient.RateLimitException e) {
                warn.accept("sync failed for media " + mediaId + ", will retry", e);
                rateLimitUntil = clock.getAsLong() + e.waitMs;
                return rateLimitUntil;
            } catch (Exception e) {
                warn.accept("sync failed for media " + mediaId + ", will retry", e);
                nextRetryAt = earliest(nextRetryAt, recordBackoff(mediaKey, clock.getAsLong()));
            }
        }
        return nextRetryAt;
    }
}
