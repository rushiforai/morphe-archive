package app.voidhack.extension.applemusic.discord;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.TimeUnit;

import static app.voidhack.extension.applemusic.discord.DiscordArtworkTest.*;
import static org.junit.Assert.*;

public class DiscordArtworkCacheTest {
    private final Queue<Runnable> io = new ArrayDeque<>();
    private final Queue<Runnable> worker = new ArrayDeque<>();
    private final List<String> calls = new ArrayList<>();
    private long now = 1000000000L;
    private int refreshes;
    private boolean offline;
    private String disk = "[]";
    private final DiscordArtworkCache.Storage storage = new DiscordArtworkCache.Storage() {
        @Override public String read() { return disk; }
        @Override public void write(String data) { disk = data; }
    };
    private DiscordArtworkCache cache = create();

    private DiscordArtworkCache create() {
        return new DiscordArtworkCache(io::add, worker::add, storage, (country, id) -> {
            calls.add(country + id);
            if (offline) throw new IOException("Offline");
            return response(track(Long.parseLong(id)));
        }, () -> now, () -> refreshes++);
    }

    private void complete() {
        io.remove().run();
        worker.remove().run();
    }

    @Test public void coalescesMissesAndRestoresPositiveHitsOfflineUntilExpiry() {
        assertNull(cache.select("jp", "42", true));
        assertNull(cache.select("jp", "42", true));
        assertTrue(calls.isEmpty());
        assertEquals(1, io.size());
        complete();
        assertEquals(1, refreshes);
        assertEquals(IMAGE, cache.select("jp", "42", true).url);
        assertTrue(io.isEmpty());
        offline = true;
        cache = create();
        now += TimeUnit.DAYS.toMillis(7) - 1;
        assertNull(cache.select("jp", "42", true));
        complete();
        assertEquals(IMAGE, cache.select("jp", "42", true).url);
        assertEquals(List.of("jp42"), calls);
        now++;
        assertNull(cache.select("jp", "42", true));
        complete();
        assertNull(cache.select("jp", "42", true));
        assertEquals(List.of("jp42", "jp42"), calls);
        assertEquals(2, refreshes);
    }

    @Test public void preloadedDiskHitIsImmediateEvenIfPausedAndOffline() {
        cache.select("us", "42", true);
        complete();
        offline = true;
        cache = create();
        cache.preload();
        io.remove().run();
        assertEquals(IMAGE, cache.select("us", "42", false).url);
        assertEquals(IMAGE, cache.select("us", "42", true).url);
        assertTrue(io.isEmpty());
        assertEquals(List.of("us42"), calls);
    }

    @Test public void negativeEntriesAreShortLivedAndSeparatedByCountry() {
        offline = true;
        assertNull(cache.select("jp", "42", true));
        complete();
        assertEquals(0, refreshes);
        offline = false;
        now += TimeUnit.MINUTES.toMillis(10) - 1;
        cache = create();
        assertNull(cache.select("jp", "42", true));
        complete();
        assertNull(cache.select("jp", "42", true));
        assertTrue(io.isEmpty());
        assertEquals(List.of("jp42"), calls);
        assertNull(cache.select("us", "42", true));
        complete();
        assertEquals(IMAGE, cache.select("us", "42", true).url);
        assertNull(cache.select("jp", "42", true));
        assertTrue(io.isEmpty());
        now++;
        assertNull(cache.select("jp", "42", true));
        complete();
        assertEquals("42", cache.select("jp", "42", true).storeId);
        assertEquals(List.of("jp42", "us42", "jp42"), calls);
    }

    @Test public void switchedTrackCannotReceivePriorResultEvenWhenCallbackAlreadyQueued() {
        assertNull(cache.select("us", "1", true));
        io.remove().run();
        assertNull(cache.select("us", "2", true));
        worker.remove().run();
        assertEquals(0, refreshes);
        assertNull(cache.select("us", "2", true));
        complete();
        assertEquals(1, refreshes);
        assertEquals("2", cache.select("us", "2", true).storeId);
        assertEquals(List.of("us1", "us2"), calls);
    }

    @Test public void noLookupForInvalidOrSupersededSelectionAndNoRefreshAfterStopOrPause() {
        assertNull(cache.select(null, null, false));
        assertNull(cache.select("us", "001", true));
        assertNull(cache.select("us", "1", false));
        assertTrue(io.isEmpty());
        cache.select("us", "1", true);
        cache.select("us", "2", true);
        io.remove().run();
        assertTrue(calls.isEmpty());
        io.remove().run();
        cache.select(null, null, false);
        worker.remove().run();
        assertEquals(0, refreshes);
        cache.select("us", "3", true);
        io.remove().run();
        cache.select("us", "3", false);
        worker.remove().run();
        assertEquals(0, refreshes);
        assertEquals(List.of("us2", "us3"), calls);
    }

    @Test public void invalidDiskUrlsAndFutureEntriesNeverReachActivity() throws Exception {
        disk = new JSONArray()
                .put(new JSONObject().put("key", "us:1").put("time", now).put("url", "content://provider/library/4/1"))
                .put(new JSONObject().put("key", "us:2").put("time", now + 100).put("url", IMAGE)).toString();
        offline = true;
        for (String id : List.of("1", "2")) {
            assertNull(cache.select("us", id, true));
            complete();
            assertNull(cache.select("us", id, true));
        }
        assertEquals(List.of("us1", "us2"), calls);
        assertEquals(0, refreshes);
    }

    @Test public void boundsDiskAndEvictsLeastRecentlyUsedTrack() throws Exception {
        JSONArray data = new JSONArray();
        for (int i = 1; i <= 256; i++) {
            data.put(new JSONObject().put("key", "us:" + i).put("time", now).put("url", IMAGE));
        }
        disk = data.toString();
        cache.select("us", "1", true);
        complete();
        assertEquals("1", cache.select("us", "1", true).storeId);
        cache.select("us", "257", true);
        complete();
        assertEquals(256, new JSONArray(disk).length());
        assertEquals("1", cache.select("us", "1", true).storeId);
        assertNull(cache.select("us", "2", true));
        assertEquals(List.of("us257"), calls);
    }
}
