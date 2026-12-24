// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.runtime.rifisfun.media;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.rifisfun.media.RedditVideos;
import com.andrewshu.android.reddit.things.objects.ThreadMediaRedditVideo;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.TreeMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.junit.Test;

public final class RedditVideoCacheTest {
    private static final String LINK = "https://v.redd.it/abc123";
    private static final String PLAYLIST =
            "<MPD><Period><AdaptationSet contentType=\"video\"><Representation/></AdaptationSet></Period></MPD>";

    /** The main thread's queue, run by hand. */
    private static final class Main implements RedditVideoCache.MainThread {
        final List<Runnable> posted = new ArrayList<>();
        final List<Runnable> delayed = new ArrayList<>();

        @Override
        public void post(Runnable task) {
            posted.add(task);
        }

        @Override
        public void postDelayed(Runnable task, long delayMs) {
            assertEquals(RedditVideoCache.DEADLINE_MS, delayMs);
            delayed.add(task);
        }

        @Override
        public void cancel(Runnable task) {
            delayed.remove(task);
        }

        void runPosted() {
            List<Runnable> tasks = new ArrayList<>(posted);
            posted.clear();
            for (Runnable task : tasks) task.run();
        }

        void passDeadline() {
            List<Runnable> tasks = new ArrayList<>(delayed);
            delayed.clear();
            for (Runnable task : tasks) task.run();
        }
    }

    /** Reads run by hand; each video is a new object, as LoganSquare makes. */
    private static final class Videos implements RedditVideoCache.Videos {
        final List<String> read = new ArrayList<>();

        @Override
        public String get(String url) {
            read.add(url);
            return PLAYLIST;
        }

        @Override
        public ThreadMediaRedditVideo parse(String metadata) {
            return new ThreadMediaRedditVideo();
        }
    }

    private final Main main = new Main();
    private final Videos videos = new Videos();
    private final List<Runnable> reads = new ArrayList<>();
    private final List<Object> reloaded = new ArrayList<>();
    private final RedditVideoCache.Players players = reloaded::add;

    @Test
    public void aReadInTimeCancelsItsDeadline() {
        RedditVideoCache cache = new RedditVideoCache(reads::add, main, videos);
        ThreadMediaRedditVideo madeUp = cache.lookup(new HashMap<>(), "key", LINK);
        Object player = new Object();
        assertTrue(cache.await(madeUp, player, players));
        assertEquals(1, main.delayed.size());

        reads.remove(0).run();
        main.runPosted();
        assertEquals(List.of(player), reloaded);
        assertTrue("The deadline is cancelled", main.delayed.isEmpty());
        ThreadMediaRedditVideo checked = cache.lookup(new HashMap<>(), "key", LINK);
        assertNotSame(madeUp, checked);
        assertSame(checked, cache.lookup(new HashMap<>(), "key", LINK));
        assertEquals(List.of(RedditVideos.playlist(LINK)), videos.read);
    }

    @Test
    public void aLateReadStillDescribesTheNextOpen() {
        RedditVideoCache cache = new RedditVideoCache(reads::add, main, videos);
        ThreadMediaRedditVideo madeUp = cache.lookup(new HashMap<>(), "key", LINK);
        Object player = new Object();
        assertTrue(cache.await(madeUp, player, players));

        main.passDeadline();
        assertEquals(List.of(player), reloaded);
        // Set up again with the made-up video, which the read still running doesn't hold up.
        ThreadMediaRedditVideo again = cache.lookup(new HashMap<>(), "key", LINK);
        assertFalse(cache.await(again, player, players));

        reads.remove(0).run();
        main.runPosted();
        assertEquals("Called back once", 1, reloaded.size());
        ThreadMediaRedditVideo next = cache.lookup(new HashMap<>(), "key", LINK);
        assertSame(next, cache.lookup(new HashMap<>(), "key", LINK));
        assertFalse("Described: nothing to read", cache.await(next, new Object(), players));
        assertEquals(1, videos.read.size());
    }

    @Test
    public void aRejectedReadPlaysTheVideoAsBeforeAtOnce() {
        boolean[] busy = {true};
        RedditVideoCache cache = new RedditVideoCache(task -> {
            if (busy[0]) throw new RejectedExecutionException("busy");
            reads.add(task);
        }, main, videos);
        ThreadMediaRedditVideo madeUp = cache.lookup(new HashMap<>(), "key", LINK);
        assertFalse(cache.await(madeUp, new Object(), players));
        assertTrue(main.delayed.isEmpty());
        assertTrue(reloaded.isEmpty());

        // Nothing waits on the rejected read: the next open tries again.
        busy[0] = false;
        ThreadMediaRedditVideo retried = cache.lookup(new HashMap<>(), "key", LINK);
        assertTrue(cache.await(retried, new Object(), players));
        assertEquals(1, reads.size());
    }

    @Test
    public void readersAreFewDaemonsWithABoundedQueue() throws InterruptedException {
        ThreadPoolExecutor readers = RedditVideoCache.readers();
        // Parks both readers until the test ends.
        CountDownLatch release = new CountDownLatch(1);
        try {
            assertTrue(readers.allowsCoreThreadTimeOut());
            CountDownLatch started = new CountDownLatch(RedditVideoCache.READERS);
            boolean[] daemon = new boolean[RedditVideoCache.READERS];
            for (int i = 0; i < RedditVideoCache.READERS; i++) {
                int reader = i;
                readers.execute(() -> {
                    daemon[reader] = Thread.currentThread().isDaemon();
                    started.countDown();
                    awaitQuietly(release);
                });
            }
            assertTrue(started.await(5, TimeUnit.SECONDS));
            for (int i = 0; i < RedditVideoCache.QUEUED_READS; i++) readers.execute(() -> {});
            try {
                readers.execute(() -> {});
                fail("Queued a read past the limit");
            } catch (RejectedExecutionException expected) {
                // The video plays as before.
            }
            for (boolean each : daemon) assertTrue(each);
        } finally {
            release.countDown();
            readers.shutdownNow();
        }
    }

    @Test
    public void readsThePlaylistWithItsLimits() throws IOException {
        RedditVideoCache.Fetch network = (method, url, headers, body, followRedirects, timeoutMs, maxBytes,
                okBodyOnly) -> {
            assertEquals("GET", method);
            assertTrue(headers.isEmpty());
            assertNull(body);
            assertTrue(followRedirects);
            assertEquals(4_000, timeoutMs);
            assertEquals(256 * 1024, maxBytes);
            assertTrue("Reads only a 200's body", okBodyOnly);
            boolean missing = url.endsWith("404");
            return new Http.Reply(missing ? 404 : 200, missing ? new byte[0] : PLAYLIST.getBytes("UTF-8"),
                    new TreeMap<>(String.CASE_INSENSITIVE_ORDER));
        };
        assertEquals(PLAYLIST, RedditVideoCache.get(network, "https://v.redd.it/a/DASHPlaylist.mpd"));
        try {
            RedditVideoCache.get(network, "https://v.redd.it/404");
            fail("Read a missing playlist");
        } catch (IOException expected) {
            // The video plays as before.
        }
    }

    private static void awaitQuietly(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}
