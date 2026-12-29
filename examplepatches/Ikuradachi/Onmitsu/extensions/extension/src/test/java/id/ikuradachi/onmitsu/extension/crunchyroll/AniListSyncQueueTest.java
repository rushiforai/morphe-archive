package id.ikuradachi.onmitsu.extension.crunchyroll;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class AniListSyncQueueTest {
    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private AniListStore newStore(File file, AtomicLong clock) {
        return new AniListStore(() -> file, Runnable::run, clock::get, (msg, err) -> {});
    }

    @Test
    public void failingSeasonDoesNotBlockOtherSeasons() throws Exception {
        File file = new File(tmp.getRoot(), "state.properties");
        long now = 10_000L;
        AtomicLong clock = new AtomicLong(now);
        AniListStore store = newStore(file, clock);
        store.connect("tok", "alice");

        Map<String, String> pending = new LinkedHashMap<>();
        pending.put(AniListStore.PENDING + "badEp", "");
        for (int i = 1; i <= 3; i++) {
            pending.put(AniListStore.PENDING + "a" + i, "");
            pending.put(AniListStore.PENDING + "b" + i, "");
        }
        store.record(pending);

        Map<Integer, Integer> synced = new HashMap<>();
        AniListSyncQueue queue = new AniListSyncQueue(
                store,
                (mediaId, number) -> {
                    synced.put(mediaId, number);
                    return new AniListClient.SyncResult("Show " + mediaId, number);
                },
                () -> {
                    throw new AssertionError("unexpected disconnect");
                },
                res -> {},
                clock::get,
                (msg, err) -> {});

        Map<String, String> matches = new HashMap<>();
        for (int i = 1; i <= 3; i++) {
            matches.put("a" + i, "100:" + i + ":sA");
            matches.put("b" + i, "200:" + i + ":sB");
        }

        queue.syncPending(id -> {
            if ("badEp".equals(id)) throw new IOException("no episodes in season bad");
            return matches.get(id);
        });

        assertEquals(Integer.valueOf(3), synced.get(100));
        assertEquals(Integer.valueOf(3), synced.get(200));
        for (int i = 1; i <= 3; i++) {
            assertNull(store.get(AniListStore.PENDING + "a" + i));
            assertNull(store.get(AniListStore.PENDING + "b" + i));
            assertEquals("sA", store.get(AniListStore.DONE + "a" + i));
            assertEquals("sB", store.get(AniListStore.DONE + "b" + i));
        }
        assertNotNull(store.get(AniListStore.PENDING + "badEp"));
        assertEquals(now + AniListSyncQueue.MIN_RETRY_MS, queue.retryAtForEpisode("badEp"));
        assertEquals(AniListSyncQueue.MIN_RETRY_MS * 2, queue.retryDelayForEpisode("badEp"));

        // Simulate app restart from persisted store and ensure a new healthy episode still syncs.
        AniListStore restartedStore = newStore(file, clock);
        assertNotNull(restartedStore.get(AniListStore.PENDING + "badEp"));
        restartedStore.record(java.util.Collections.singletonMap(AniListStore.PENDING + "a4", ""));
        clock.set(now + AniListSyncQueue.MIN_RETRY_MS);
        synced.clear();
        AniListSyncQueue restartedQueue = new AniListSyncQueue(
                restartedStore,
                (mediaId, number) -> {
                    synced.put(mediaId, number);
                    return new AniListClient.SyncResult("Show " + mediaId, number);
                },
                () -> {
                    throw new AssertionError("unexpected disconnect");
                },
                res -> {},
                clock::get,
                (msg, err) -> {});

        restartedQueue.syncPending(id -> {
            if ("badEp".equals(id)) throw new IOException("no episodes in season bad");
            return "a4".equals(id) ? "100:4:sA" : null;
        });

        assertEquals(Integer.valueOf(4), synced.get(100));
        assertEquals("sA", restartedStore.get(AniListStore.DONE + "a4"));
        assertNotNull(restartedStore.get(AniListStore.PENDING + "badEp"));
    }

    @Test
    public void rateLimitStopsImmediatelyWithoutSyncingRemaining() throws Exception {
        File file = new File(tmp.getRoot(), "state.properties");
        long now = 20_000L;
        AtomicLong clock = new AtomicLong(now);
        AniListStore store = newStore(file, clock);
        store.connect("tok", "alice");

        Map<String, String> pending = new LinkedHashMap<>();
        pending.put(AniListStore.PENDING + "ep1", "");
        pending.put(AniListStore.PENDING + "ep2", "");
        store.record(pending);

        AtomicInteger syncCalls = new AtomicInteger();
        AniListSyncQueue queue = new AniListSyncQueue(
                store,
                (mediaId, number) -> {
                    syncCalls.incrementAndGet();
                    return new AniListClient.SyncResult("Show " + mediaId, number);
                },
                () -> {
                    throw new AssertionError("unexpected disconnect");
                },
                res -> {},
                clock::get,
                (msg, err) -> {});

        queue.syncPending(id -> {
            throw new AniListClient.RateLimitException(45_000L);
        });

        assertEquals(0, syncCalls.get());
        assertEquals(now + 45_000L, queue.rateLimitUntil());
        assertEquals(0L, queue.retryAtForEpisode("ep1"));
        assertEquals(0L, queue.retryAtForEpisode("ep2"));
        assertNotNull(store.get(AniListStore.PENDING + "ep1"));
        assertNotNull(store.get(AniListStore.PENDING + "ep2"));
    }

    @Test
    public void failingSyncMediaDoesNotBlockOtherMediaGroups() throws Exception {
        File file = new File(tmp.getRoot(), "state.properties");
        long now = 30_000L;
        AtomicLong clock = new AtomicLong(now);
        AniListStore store = newStore(file, clock);
        store.connect("tok", "alice");

        Map<String, String> pending = new LinkedHashMap<>();
        pending.put(AniListStore.PENDING + "ep1", "");
        pending.put(AniListStore.PENDING + "ep2", "");
        store.record(pending);

        AtomicBoolean secondSynced = new AtomicBoolean();
        AniListSyncQueue queue = new AniListSyncQueue(
                store,
                (mediaId, number) -> {
                    if (mediaId == 100) throw new IOException("temporary 500");
                    secondSynced.set(true);
                    return new AniListClient.SyncResult("Show " + mediaId, number);
                },
                () -> {
                    throw new AssertionError("unexpected disconnect");
                },
                res -> {},
                clock::get,
                (msg, err) -> {});

        queue.syncPending(id -> "ep1".equals(id) ? "100:1:s1" : "200:2:s2");

        assertTrue(secondSynced.get());
        assertNotNull(store.get(AniListStore.PENDING + "ep1"));
        assertNull(store.get(AniListStore.PENDING + "ep2"));
        assertEquals("s2", store.get(AniListStore.DONE + "ep2"));
        assertEquals(now + AniListSyncQueue.MIN_RETRY_MS, queue.retryAtForMedia(100));
        assertEquals(AniListSyncQueue.MIN_RETRY_MS * 2, queue.retryDelayForMedia(100));
        assertEquals(0L, queue.retryAtForMedia(200));
    }

    @Test
    public void clearingFailingEpisodeResetsBackoff() throws Exception {
        File file = new File(tmp.getRoot(), "state.properties");
        long now = 40_000L;
        AtomicLong clock = new AtomicLong(now);
        AniListStore store = newStore(file, clock);
        store.connect("tok", "alice");
        store.record(java.util.Collections.singletonMap(AniListStore.PENDING + "badEp", ""));

        AniListSyncQueue queue = new AniListSyncQueue(
                store,
                (mediaId, number) -> new AniListClient.SyncResult("Show " + mediaId, number),
                () -> {
                    throw new AssertionError("unexpected disconnect");
                },
                res -> {},
                clock::get,
                (msg, err) -> {});

        queue.syncPending(id -> {
            throw new IOException("no episodes in season bad");
        });
        assertEquals(AniListSyncQueue.MIN_RETRY_MS * 2, queue.retryDelayForEpisode("badEp"));
        assertEquals(now + AniListSyncQueue.MIN_RETRY_MS, queue.retryAtForEpisode("badEp"));

        clock.set(now + AniListSyncQueue.MIN_RETRY_MS);
        queue.syncPending(id -> null);

        assertNull(store.get(AniListStore.PENDING + "badEp"));
        assertTrue(store.isUnmatched("badEp"));
        assertEquals(0L, queue.retryAtForEpisode("badEp"));
        assertEquals(AniListSyncQueue.MIN_RETRY_MS, queue.retryDelayForEpisode("badEp"));
    }

    @Test
    public void longBackoffOnFailingEpisodeDoesNotDelayHealthyEpisode() throws Exception {
        File file = new File(tmp.getRoot(), "state.properties");
        long now = 50_000L;
        AtomicLong clock = new AtomicLong(now);
        AniListStore store = newStore(file, clock);
        store.connect("tok", "alice");
        store.record(java.util.Collections.singletonMap(AniListStore.PENDING + "badEp", ""));

        AtomicInteger badLookups = new AtomicInteger();
        AtomicInteger goodSynced = new AtomicInteger();
        AniListSyncQueue queue = new AniListSyncQueue(
                store,
                (mediaId, number) -> {
                    goodSynced.incrementAndGet();
                    return new AniListClient.SyncResult("Show " + mediaId, number);
                },
                () -> {
                    throw new AssertionError("unexpected disconnect");
                },
                res -> {},
                clock::get,
                (msg, err) -> {});

        for (int i = 0; i < 7; i++) {
            long before = clock.get();
            queue.syncPending(id -> {
                if ("badEp".equals(id)) {
                    badLookups.incrementAndGet();
                    throw new IOException("no episodes in season bad");
                }
                return "200:1:goodS";
            });
            if (i < 6) {
                clock.set(queue.retryAtForEpisode("badEp"));
            } else {
                assertEquals(AniListSyncQueue.MAX_RETRY_MS, queue.retryAtForEpisode("badEp") - before);
            }
        }

        int badLookupsBefore = badLookups.get();
        store.record(java.util.Collections.singletonMap(AniListStore.PENDING + "goodEp", ""));
        clock.addAndGet(10_000L);
        queue.syncPending(id -> {
            if ("badEp".equals(id)) {
                badLookups.incrementAndGet();
                throw new IOException("no episodes in season bad");
            }
            return "200:1:goodS";
        });

        assertEquals(1, goodSynced.get());
        assertNull(store.get(AniListStore.PENDING + "goodEp"));
        assertEquals("goodS", store.get(AniListStore.DONE + "goodEp"));
        assertEquals(badLookupsBefore, badLookups.get());

        queue.clearItemBackoffs();
        assertEquals(0L, queue.retryAtForEpisode("badEp"));
        queue.syncPending(id -> {
            if ("badEp".equals(id)) {
                badLookups.incrementAndGet();
                throw new IOException("no episodes in season bad");
            }
            return null;
        });
        assertEquals(badLookupsBefore + 1, badLookups.get());
    }
}
