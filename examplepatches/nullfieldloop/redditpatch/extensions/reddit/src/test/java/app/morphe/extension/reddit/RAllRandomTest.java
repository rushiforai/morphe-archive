/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class RAllRandomTest {
    /** Answers requests from a queue and records them. */
    private static final class FakeTransport implements RAllRandom.Transport {
        final Deque<Object> replies = new ArrayDeque<>();
        final List<String> urls = new ArrayList<>();
        final List<String> bearers = new ArrayList<>();

        FakeTransport reply(Object body) {
            replies.add(body);
            return this;
        }

        @Override
        public String get(String url, String bearer, String userAgent, int timeoutMs) throws IOException {
            urls.add(url);
            bearers.add(bearer);
            Object next = replies.poll();
            if (next == null) throw new IOException("no reply queued");
            if (next instanceof IOException) throw (IOException) next;
            return (String) next;
        }
    }

    private static final class FakeClock implements RAllRandom.Clock {
        long now;

        @Override
        public long nanoTime() {
            return now;
        }
    }

    private static String rand(String name) {
        return "{\"url\":\"/r/" + name + "/\"}";
    }

    private static String about(String name, boolean nsfw, String type, int subscribers) {
        return "{\"kind\":\"t5\",\"data\":" + sub(name, nsfw, type, subscribers) + "}";
    }

    private static String sub(String name, boolean nsfw, String type, int subscribers) {
        return "{\"display_name\":\"" + name + "\",\"over18\":" + nsfw + ",\"subreddit_type\":\"" + type
            + "\",\"subscribers\":" + subscribers + "}";
    }

    private static String search(String... subs) {
        StringBuilder sb = new StringBuilder("{\"kind\":\"Listing\",\"data\":{\"children\":[");
        for (int i = 0; i < subs.length; i++) {
            if (i > 0) sb.append(',');
            sb.append("{\"kind\":\"t5\",\"data\":").append(subs[i]).append('}');
        }
        return sb.append("]}}").toString();
    }

    private static RAllRandom.Resolver resolver(FakeClock clock) {
        return new RAllRandom.Resolver(new Random(7), clock);
    }

    @Test
    public void redditRandPickIsCheckedAgainstAbout() throws Exception {
        FakeTransport t = new FakeTransport().reply(rand("woodworking")).reply(about("woodworking", false, "public", 9));
        String name = resolver(new FakeClock()).pick(false, true, "tok", "ua", null, t);
        assertEquals("woodworking", name);
        assertEquals(RAllRandom.REDDIT_RAND_API + "0", t.urls.get(0));
        assertNull("RedditRand gets no Reddit token", t.bearers.get(0));
        assertEquals(RAllRandom.OAUTH + "/r/woodworking/about?raw_json=1", t.urls.get(1));
        assertEquals("tok", t.bearers.get(1));
    }

    @Test
    public void nsfwAsksForNsfwAndRejectsSafeAbout() throws Exception {
        FakeTransport t = new FakeTransport()
            .reply(rand("safe_one")).reply(about("safe_one", false, "public", 10))
            .reply(rand("adult_one")).reply(about("adult_one", true, "public", 10));
        assertEquals("adult_one", resolver(new FakeClock()).pick(true, true, "tok", "ua", null, t));
        assertEquals(RAllRandom.REDDIT_RAND_API + "1", t.urls.get(0));
    }

    @Test
    public void skipsPrivateRenamedAndFilteredSubreddits() throws Exception {
        FakeTransport t = new FakeTransport()
            .reply(rand("hidden")).reply(about("hidden", false, "private", 10))
            .reply(rand("asked")).reply(about("other", false, "public", 10))
            .reply(rand("filtered"))
            .reply(rand("good_one")).reply(about("good_one", false, "public", 10));
        String name = resolver(new FakeClock()).pick(false, true, "tok", "ua",
            n -> n.equalsIgnoreCase("FILTERED"), t);
        assertEquals("good_one", name);
        assertTrue("a filtered pick is not looked up", t.urls.stream().noneMatch(u -> u.contains("/r/filtered/about")));
    }

    @Test
    public void searchKeepsMidSizedPublicSubredditsAndPrefersSmallOnes() throws Exception {
        FakeTransport t = new FakeTransport().reply(search(
            sub("tiny", false, "public", 10),
            sub("huge", false, "public", 5_000_000),
            sub("closed", false, "restricted", 500),
            sub("adult", true, "public", 500),
            sub("medium", false, "public", 80_000),
            sub("small", false, "public", 2_000)));
        String name = resolver(new FakeClock()).pick(false, false, "tok", "ua", null, t);
        assertEquals("small", name);
        String url = t.urls.get(0);
        assertTrue(url, url.startsWith(RAllRandom.OAUTH + "/subreddits/search?"));
        assertTrue(url, url.contains("include_over_18=false"));
        String seed = url.substring(url.indexOf("&q=") + 3);
        assertTrue(seed, RAllRandom.SEEDS.contains(seed));
    }

    @Test
    public void avoidsRecentPicksUntilNothingElseIsLeft() throws Exception {
        RAllRandom.Resolver r = resolver(new FakeClock());
        FakeTransport first = new FakeTransport().reply(rand("again")).reply(about("again", false, "public", 5));
        assertEquals("again", r.pick(false, true, "tok", "ua", null, first));
        // The same name comes back on every try: after all attempts it is allowed as a repeat.
        FakeTransport second = new FakeTransport();
        for (int i = 0; i < RAllRandom.ATTEMPTS; i++) {
            second.reply(rand("again")).reply(about("again", false, "public", 5));
        }
        assertEquals("again", r.pick(false, true, "tok", "ua", null, second));
        assertEquals(RAllRandom.ATTEMPTS * 2, second.urls.size());
        // A fresh name wins over the repeat.
        FakeTransport third = new FakeTransport()
            .reply(rand("again")).reply(about("again", false, "public", 5))
            .reply(rand("fresh")).reply(about("fresh", false, "public", 5));
        assertEquals("fresh", r.pick(false, true, "tok", "ua", null, third));
    }

    @Test
    public void stopsOnRateLimit() {
        FakeTransport t = new FakeTransport().reply(new RAllRandom.HttpFailure(429)).reply(rand("never"));
        try {
            resolver(new FakeClock()).pick(false, true, "tok", "ua", null, t);
            fail("expected a failure");
        } catch (IOException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("429"));
        }
        assertEquals(1, t.urls.size());
    }

    @Test
    public void retriesOtherFailures() throws Exception {
        FakeTransport t = new FakeTransport()
            .reply(new RAllRandom.HttpFailure(500))
            .reply("not json")
            .reply(rand("works")).reply(about("works", false, "public", 5));
        assertEquals("works", resolver(new FakeClock()).pick(false, true, "tok", "ua", null, t));
    }

    @Test
    public void givesUpAtTheDeadline() {
        FakeClock clock = new FakeClock();
        RAllRandom.Transport slow = (url, bearer, ua, timeout) -> {
            assertTrue(timeout <= RAllRandom.REQUEST_TIMEOUT_MS);
            clock.now += TimeUnit.MILLISECONDS.toNanos(3000);
            throw new IOException("timed out");
        };
        try {
            new RAllRandom.Resolver(new Random(1), clock).pick(false, true, "tok", "ua", null, slow);
            fail("expected a failure");
        } catch (IOException e) {
            assertTrue(e.getMessage(), e.getMessage().startsWith("Couldn't find a random subreddit"));
        }
        assertTrue(clock.now <= TimeUnit.MILLISECONDS.toNanos(RAllRandom.TIMEOUT_MS + 3000));
    }

    @Test
    public void candidateNeedsAPublicValidName() throws Exception {
        assertNotNull(RAllRandom.candidate(new JSONObject(sub("ok_name", false, "public", 1)), false, false));
        assertNull(RAllRandom.candidate(new JSONObject(sub("random", false, "public", 100)), false, false));
        assertNull(RAllRandom.candidate(new JSONObject("{\"display_name\":\"x_y\",\"subreddit_type\":\"public\"}"),
            false, false));
        assertNull(RAllRandom.candidate(null, false, false));
        assertNotEquals(RAllRandom.SOURCE_REDDIT_RAND, RAllRandom.SOURCE_REDDIT_SEARCH);
    }
}
