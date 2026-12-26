// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import app.edbfi.behaviour.net.http.Http;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.AfterClass;
import org.junit.Test;

public class MoreCommentsTest {
    private static final String LINK = "t3_post";
    private static final ExecutorService POOL = Executors.newFixedThreadPool(4);
    private static final long TIMEOUT = 10_000;
    private static final int ACCOUNT = 1;

    @AfterClass
    public static void stopPool() {
        POOL.shutdownNow();
    }

    /** Comment pages from a fixed tree: what Reddit would answer for each comment. */
    private static final class Pages implements MoreComments.Source {
        final Map<String, JSONObject> comments = new HashMap<>();
        final Set<String> failing = new HashSet<>();
        final List<String> requested = Collections.synchronizedList(new ArrayList<>());
        volatile int budget = MoreComments.BATCH;
        // The budget Reddit reports once the first page is back, or -1 to keep it.
        volatile int budgetAfterFirst = -1;
        // The budget Reddit reports once a parent's page is back, or -1 to keep it.
        volatile int budgetAfterParent = -1;
        volatile boolean canceled;
        // The comment whose page hangs, with the app giving up meanwhile, or null.
        String hanging;
        // How long every page takes, and a parent's page.
        volatile long delayMs;
        volatile long parentDelayMs;

        Pages with(JSONObject... things) throws JSONException {
            for (JSONObject thing : things) {
                comments.put(thing.getJSONObject("data").getString("id"), thing);
                JSONObject replies = thing.getJSONObject("data").optJSONObject("replies");
                if (replies == null) continue;
                JSONArray children = replies.getJSONObject("data").getJSONArray("children");
                for (int i = 0; i < children.length(); i++) {
                    if ("t1".equals(children.getJSONObject(i).getString("kind"))) with(children.getJSONObject(i));
                }
            }
            return this;
        }

        @Override
        public JSONObject comment(String id, boolean parent) throws Exception {
            requested.add(id + (parent ? " (parent)" : ""));
            if (budgetAfterFirst >= 0) budget = budgetAfterFirst;
            if (parent && budgetAfterParent >= 0) budget = budgetAfterParent;
            if (id.equals(hanging)) {
                canceled = true;
                Thread.sleep(TIMEOUT);
            }
            if (delayMs > 0) Thread.sleep(delayMs);
            if (parent && parentDelayMs > 0) Thread.sleep(parentDelayMs);
            if (failing.contains(id)) throw new IOException("Reddit returned 500");
            JSONObject comment = comments.get(id);
            // Fresh JSON for every page, as from the network.
            return comment == null ? null : new JSONObject(comment.toString());
        }

        @Override
        public int budget() {
            return budget;
        }

        @Override
        public boolean canceled() {
            return canceled;
        }
    }

    private static JSONObject comment(String id, String parent, JSONObject... replies) throws JSONException {
        JSONObject data = new JSONObject().put("id", id).put("name", "t1_" + id).put("parent_id", parent)
                .put("link_id", LINK).put("body", "comment " + id);
        if (replies.length == 0) {
            data.put("replies", "");
        } else {
            JSONArray children = new JSONArray();
            for (JSONObject reply : replies) children.put(reply);
            data.put("replies", new JSONObject().put("kind", "Listing")
                    .put("data", new JSONObject().put("children", children)));
        }
        return new JSONObject().put("kind", "t1").put("data", data);
    }

    /** Reddit's "continue this thread" node, which has no children and the ID {@code _}. */
    private static JSONObject continueThread(String parent) throws JSONException {
        return new JSONObject().put("kind", "more").put("data", new JSONObject().put("id", "_")
                .put("parent_id", parent).put("count", 0).put("children", new JSONArray()));
    }

    /** One line per thing, checking on the way that no comment still nests its replies. */
    private static List<String> rows(JSONArray things) throws JSONException {
        List<String> rows = new ArrayList<>();
        for (int i = 0; i < things.length(); i++) {
            JSONObject thing = things.getJSONObject(i);
            JSONObject data = thing.getJSONObject("data");
            if ("more".equals(thing.getString("kind"))) {
                rows.add("more " + data.getJSONArray("children").join(",").replace("\"", "") + " under "
                        + data.getString("parent_id"));
            } else {
                assertEquals("", data.get("replies"));
                rows.add(data.getString("id") + " under " + data.getString("parent_id"));
            }
        }
        return rows;
    }

    private static JSONArray things(List<String> ids, Pages pages, ExecutorService pool, long timeoutMs) throws Exception {
        return MoreComments.things(LINK, ids, pages, null, pool, timeoutMs);
    }

    private static List<String> ids(int count) {
        List<String> ids = new ArrayList<>();
        for (int i = 0; i < count; i++) ids.add("c" + i);
        return ids;
    }

    @Test
    public void repliesToACommentComeFromTheParentsPageFlattenedInOrder() throws Exception {
        JSONObject more = new JSONObject().put("kind", "more").put("data", new JSONObject().put("id", "x")
                .put("parent_id", "t1_b").put("children", new JSONArray().put("x")));
        Pages pages = new Pages().with(comment("p", LINK,
                comment("shown", "t1_p"),
                comment("a", "t1_p", comment("a1", "t1_a", comment("a2", "t1_a1"))),
                comment("b", "t1_p", comment("y", "t1_b"), more)));

        JSONArray things = things(Arrays.asList("a", "b", "y"), pages, POOL, TIMEOUT);

        assertEquals(Arrays.asList("a under t1_p", "a1 under t1_a", "a2 under t1_a1", "b under t1_p",
                "y under t1_b", "more x under t1_b"), rows(things));
        assertEquals(Arrays.asList("a", "p (parent)"), pages.requested);
    }

    @Test
    public void topLevelCommentsAreFetchedOneByOneAndTheRestBecomeAMoreRow() throws Exception {
        Pages pages = new Pages();
        for (String id : ids(25)) pages.with(comment(id, LINK, comment(id + "r", "t1_" + id)));

        List<String> rows = rows(things(ids(25), pages, POOL, TIMEOUT));

        assertEquals(MoreComments.BATCH, pages.requested.size());
        assertEquals(2 * MoreComments.BATCH + 1, rows.size());
        assertEquals(Arrays.asList("c0 under t3_post", "c0r under t1_c0", "c1 under t3_post"), rows.subList(0, 3));
        assertEquals("c19r under t1_c19", rows.get(2 * MoreComments.BATCH - 1));
        assertEquals("more c20,c21,c22,c23,c24 under t3_post", rows.get(2 * MoreComments.BATCH));
    }

    @Test
    public void goneCommentsAreLeftOutAndFailedOnesComeBackAsMore() throws Exception {
        JSONObject nested = MoreComments.more(Arrays.asList("c0", "z"), "t1_c1");
        Pages pages = new Pages().with(comment("c1", LINK, nested), comment("c3", LINK));
        pages.failing.add("c2");

        List<String> rows = rows(things(ids(4), pages, POOL, TIMEOUT));

        assertEquals(Arrays.asList("c1 under t3_post", "more z under t1_c1", "c3 under t3_post", "more c2 under t3_post"), rows);
        assertEquals(1, Collections.frequency(pages.requested, "c2"));
    }

    @Test
    public void aCommentMissingFromTheAppsPageIsNotOfferedAgain() throws Exception {
        Pages pages = new Pages().with(comment("c1", LINK));

        JSONArray things = MoreComments.things(LINK, ids(2), pages, page(comment("other", LINK)), POOL, TIMEOUT);

        assertEquals(Arrays.asList("c1 under t3_post"), rows(things));
        assertEquals(Arrays.asList("c1"), pages.requested);
    }

    @Test
    public void repliesMissingFromTheParentsPageAreFetchedOneByOne() throws Exception {
        Pages pages = new Pages().with(comment("p", LINK, comment("a", "t1_p")), comment("b", "t1_p"));

        List<String> rows = rows(things(Arrays.asList("a", "b"), pages, POOL, TIMEOUT));

        assertEquals(Arrays.asList("a under t1_p", "b under t1_p"), rows);
        assertEquals(Arrays.asList("a", "p (parent)", "b"), pages.requested);
    }

    @Test
    public void aLowRateLimitBudgetLoadsFewerComments() throws Exception {
        Pages pages = new Pages();
        for (String id : ids(5)) pages.with(comment(id, LINK));
        pages.budget = 2;

        List<String> rows = rows(things(ids(5), pages, POOL, TIMEOUT));

        assertEquals(Arrays.asList("c0 under t3_post", "c1 under t3_post", "more c2,c3,c4 under t3_post"), rows);
    }

    @Test
    public void theBudgetIsReadAgainAfterTheFirstPage() throws Exception {
        Pages pages = new Pages();
        for (String id : ids(5)) pages.with(comment(id, LINK));
        pages.budgetAfterFirst = 1;

        List<String> rows = rows(things(ids(5), pages, POOL, TIMEOUT));

        assertEquals(Arrays.asList("c0 under t3_post", "c1 under t3_post", "more c2,c3,c4 under t3_post"), rows);
    }

    @Test
    public void onlyTheAppsOwnReplyIsUsedOnceTheBudgetIsUsedUp() throws Exception {
        Pages pages = new Pages();
        for (String id : ids(3)) pages.with(comment(id, LINK));
        pages.budget = 0;

        List<String> rows = rows(MoreComments.things(LINK, ids(3), pages, page(comment("c0", LINK)), POOL, TIMEOUT));

        assertTrue(pages.requested.isEmpty());
        assertEquals(Arrays.asList("c0 under t3_post", "more c1,c2 under t3_post"), rows);
    }

    @Test
    public void nothingIsSentOnceTheBudgetIsUsedUp() throws Exception {
        Pages pages = new Pages().with(comment("c0", LINK));
        pages.budget = 0;
        try {
            things(ids(1), pages, POOL, TIMEOUT);
            fail();
        } catch (IOException expected) {
            assertTrue(pages.requested.isEmpty());
        }
    }

    @Test
    public void nothingIsSentForACanceledRequest() throws Exception {
        Pages pages = new Pages().with(comment("c0", LINK));
        pages.canceled = true;
        try {
            things(ids(1), pages, POOL, TIMEOUT);
            fail();
        } catch (CancellationException expected) {
            assertTrue(pages.requested.isEmpty());
        }
    }

    @Test
    public void aPageWaitingForAThreadIsNotSentOnceCanceled() throws Exception {
        // The first comment's page, then its parent's.
        for (int canceledPage = 1; canceledPage <= 2; canceledPage++) {
            final int last = canceledPage;
            final Pages pages = new Pages().with(comment("p", LINK, comment("a", "t1_p"), comment("b", "t1_p")));
            // Nothing is left to send after the parent's page, so no later check stops the answer.
            pages.budget = 2;
            ExecutorService pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<>()) {
                private int started;

                @Override
                protected void beforeExecute(Thread thread, Runnable task) {
                    if (++started == last) pages.canceled = true;
                }
            };
            try {
                things(Arrays.asList("a", "b"), pages, pool, TIMEOUT);
                fail();
            } catch (CancellationException expected) {
                assertEquals(last == 1 ? Collections.emptyList() : Arrays.asList("a"), pages.requested);
            } finally {
                pool.shutdownNow();
            }
        }
    }

    @Test
    public void aCancelEndsTheWaitAndFreesThePool() throws Exception {
        // The first comment's page, then one of the others'.
        for (String hanging : ids(2)) {
            Pages pages = new Pages();
            for (String id : ids(4)) pages.with(comment(id, LINK));
            pages.hanging = hanging;
            ExecutorService pool = Executors.newFixedThreadPool(1);
            long start = System.nanoTime();
            try {
                things(ids(4), pages, pool, TIMEOUT);
                fail();
            } catch (CancellationException expected) {
                // Runs only once the hanging page is interrupted and the queued ones are passed over.
                pool.submit(() -> {}).get(TIMEOUT / 2, TimeUnit.MILLISECONDS);
                assertTrue(System.nanoTime() - start < TimeUnit.MILLISECONDS.toNanos(TIMEOUT / 2));
                assertEquals(hanging.equals("c0") ? Arrays.asList("c0") : Arrays.asList("c0", "c1"), pages.requested);
            } finally {
                pool.shutdownNow();
            }
        }
    }

    @Test
    public void theParentsPageIsSkippedWhenEveryCommentIsFound() throws Exception {
        Pages pages = new Pages().with(comment("p", LINK, comment("a", "t1_p")));

        assertEquals(Arrays.asList("a under t1_p"), rows(things(Arrays.asList("a"), pages, POOL, TIMEOUT)));
        assertEquals(Arrays.asList("a"), pages.requested);
    }

    @Test
    public void whenTheParentsPageFailsRepliesAreFetchedOneByOne() throws Exception {
        Pages pages = new Pages().with(comment("p", LINK, comment("a", "t1_p"), comment("b", "t1_p")));
        pages.failing.add("p");

        List<String> rows = rows(things(Arrays.asList("a", "b"), pages, POOL, TIMEOUT));

        assertEquals(Arrays.asList("a under t1_p", "b under t1_p"), rows);
        assertEquals(Arrays.asList("a", "p (parent)", "b"), pages.requested);
    }

    @Test
    public void afterAGoneFirstCommentAFewAtOnceTellTheParent() throws Exception {
        Pages pages = new Pages().with(comment("p", LINK, comment("a", "t1_p"), comment("b", "t1_p"), comment("c", "t1_p")));
        List<String> ids = Arrays.asList("gone", "a", "gone1", "gone2", "b", "c");
        // Enough for these and the parent's page, but not for four at once.
        pages.budget = 5;

        List<String> rows = rows(things(ids, pages, POOL, TIMEOUT));

        assertEquals(Arrays.asList("a under t1_p", "b under t1_p", "c under t1_p"), rows);
        assertEquals("gone", pages.requested.get(0));
        assertEquals(new HashSet<>(Arrays.asList("a", "gone1", "gone2")), new HashSet<>(pages.requested.subList(1, 4)));
        assertEquals(Arrays.asList("p (parent)"), pages.requested.subList(4, pages.requested.size()));
    }

    @Test
    public void aReplyAlreadyOnTheFirstPageNeedsNeitherItsOwnPageNorItsParents() throws Exception {
        Pages pages = new Pages().with(comment("x", "t1_p", comment("y", "t1_x")));

        List<String> rows = rows(things(Arrays.asList("x", "y"), pages, POOL, TIMEOUT));

        assertEquals(Arrays.asList("x under t1_p", "y under t1_x"), rows);
        assertEquals(Arrays.asList("x"), pages.requested);
    }

    @Test
    public void everyContinueThreadRowIsKept() throws Exception {
        Pages pages = new Pages().with(comment("x", LINK, comment("x1", "t1_x", continueThread("t1_x1")),
                comment("x2", "t1_x", continueThread("t1_x2"))));

        assertEquals(Arrays.asList("x under t3_post", "x1 under t1_x", "more  under t1_x1", "x2 under t1_x",
                "more  under t1_x2"), rows(things(Arrays.asList("x"), pages, POOL, TIMEOUT)));
    }

    @Test
    public void goneCommentsDoNotGetPastTheBudget() throws Exception {
        Pages pages = new Pages();
        pages.budgetAfterFirst = 0;

        List<String> rows = rows(things(ids(5), pages, POOL, TIMEOUT));

        assertEquals(Arrays.asList("c0"), pages.requested);
        assertEquals(Arrays.asList("more c1,c2,c3,c4 under t3_post"), rows);
    }

    @Test
    public void aReplyAlreadyOnTheFirstPageLeavesRoomForAnotherComment() throws Exception {
        Pages pages = new Pages().with(comment("x", LINK, comment("y", "t1_x")), comment("z", LINK));
        pages.budget = 2;

        assertEquals(Arrays.asList("x under t3_post", "y under t1_x", "z under t3_post"),
                rows(things(Arrays.asList("x", "y", "z"), pages, POOL, TIMEOUT)));
        assertEquals(Arrays.asList("x", "z"), pages.requested);
    }

    @Test
    public void aCommentAlreadyInASubtreeIsNotLeftForLater() throws Exception {
        Pages pages = new Pages().with(comment("x", LINK, comment("y", "t1_x")));
        pages.budget = 1;

        assertEquals(Arrays.asList("x under t3_post", "y under t1_x"),
                rows(things(Arrays.asList("x", "y"), pages, POOL, TIMEOUT)));
    }

    @Test
    public void theBudgetIsReadAgainAfterTheParentsPage() throws Exception {
        Pages pages = new Pages().with(comment("p", LINK, comment("a", "t1_p")), comment("b", "t1_p"),
                comment("c", "t1_p"));
        pages.budgetAfterParent = 0;

        List<String> rows = rows(things(Arrays.asList("a", "b", "c"), pages, POOL, TIMEOUT));

        assertEquals(Arrays.asList("a", "p (parent)"), pages.requested);
        assertEquals(Arrays.asList("a under t1_p", "more b,c under t1_p"), rows);
    }

    @Test
    public void pagesNotBackByTheDeadlineAreLeftForLater() throws Exception {
        Pages pages = new Pages();
        for (String id : ids(3)) pages.with(comment(id, LINK));
        pages.delayMs = 300;

        List<String> rows = rows(things(ids(3), pages, POOL, 450));

        assertEquals(Arrays.asList("c0 under t3_post", "more c1,c2 under t3_post"), rows);
    }

    @Test(expected = TimeoutException.class)
    public void theCallerWaitsNoLongerThanTheDeadline() throws Exception {
        Pages pages = new Pages().with(comment("c0", LINK));
        pages.delayMs = 2_000;
        long start = System.currentTimeMillis();
        try {
            things(ids(1), pages, POOL, 200);
        } finally {
            assertTrue(System.currentTimeMillis() - start < 1_000);
        }
    }

    @Test
    public void anInterruptWhileWaitingForTheParentsPageStopsTheAnswer() throws Exception {
        final Pages pages = new Pages().with(comment("p", LINK, comment("a", "t1_p")), comment("b", "t1_p"));
        final AtomicReference<Throwable> thrown = new AtomicReference<>();
        Thread caller = new Thread(() -> {
            try {
                things(Arrays.asList("a", "b"), pages, POOL, TIMEOUT);
            } catch (Throwable error) {
                thrown.set(error);
            }
        });
        pages.parentDelayMs = 2_000;
        caller.start();
        long until = System.currentTimeMillis() + 5_000;
        while (!pages.requested.contains("p (parent)") && System.currentTimeMillis() < until) Thread.sleep(10);
        assertTrue(pages.requested.contains("p (parent)"));
        caller.interrupt();
        caller.join(1_000);

        assertTrue(thrown.get() instanceof InterruptedException);
        assertEquals(Arrays.asList("a", "p (parent)"), pages.requested);
    }

    @Test
    public void aReplyListedBeforeItsParentIsAddedOnce() throws Exception {
        Pages pages = new Pages().with(comment("a", LINK), comment("x", LINK, comment("y", "t1_x")));
        pages.failing.add("y");

        assertEquals(Arrays.asList("a under t3_post", "x under t3_post", "y under t1_x"),
                rows(things(Arrays.asList("a", "y", "x"), pages, POOL, TIMEOUT)));
    }

    @Test
    public void aCommentIsOfferedOnce() throws Exception {
        for (int budget = 1; budget <= 3; budget++) {
            JSONObject nested = MoreComments.more(Arrays.asList("y", "z"), "t1_x");
            // Reddit counts the replies below the comments too.
            nested.getJSONObject("data").put("count", 5);
            Pages pages = new Pages().with(comment("x", LINK, nested), comment("y", "t1_x"), comment("z", "t1_x"));
            pages.budget = budget;

            // Not left for later when a nested row loads it, nor in that row once it is loaded itself.
            List<List<String>> expected = Arrays.asList(
                    Arrays.asList("x under t3_post", "more y,z under t1_x"),
                    Arrays.asList("x under t3_post", "more z under t1_x", "y under t1_x"),
                    Arrays.asList("x under t3_post", "y under t1_x", "z under t1_x"));
            JSONArray things = things(Arrays.asList("x", "y", "z"), pages, POOL, TIMEOUT);
            assertEquals(expected.get(budget - 1), rows(things));
            if (budget != 2) continue;
            // The apps know the row by its first comment's ID, which can't be y's any more.
            JSONObject row = things.getJSONObject(1).getJSONObject("data");
            assertEquals("z t1_z 4", row.getString("id") + " " + row.getString("name") + " " + row.getInt("count"));
        }
    }

    @Test
    public void rowsThatOverlapOfferACommentOnce() throws Exception {
        Pages pages = new Pages().with(comment("x", LINK, MoreComments.more(Arrays.asList("y", "z"), "t1_x")),
                comment("y", "t1_x", MoreComments.more(Arrays.asList("z"), "t1_y")));
        pages.budget = 2;

        assertEquals(Arrays.asList("x under t3_post", "y under t1_x", "more z under t1_y"),
                rows(things(Arrays.asList("x", "y"), pages, POOL, TIMEOUT)));
    }

    @Test
    public void onlyCommentsAndMoreBecomeRows() throws Exception {
        JSONObject other = new JSONObject().put("kind", "t3").put("data", new JSONObject().put("id", "z"));
        Pages pages = new Pages().with(comment("x", LINK, comment("y", "t1_x"), other));

        assertEquals(Arrays.asList("x under t3_post", "y under t1_x"),
                rows(things(Arrays.asList("x"), pages, POOL, TIMEOUT)));
    }

    @Test
    public void allCommentsGoneGivesNoThings() throws Exception {
        assertEquals(0, things(ids(3), new Pages(), POOL, TIMEOUT).length());
    }

    @Test(expected = IOException.class)
    public void theFirstFailureFailsTheAnswer() throws Exception {
        Pages pages = new Pages().with(comment("c1", LINK));
        pages.failing.add("c0");
        things(ids(2), pages, POOL, TIMEOUT);
    }

    @Test
    public void thePageIsAboutTheCommentOnlyIfItComesFirst() throws Exception {
        JSONObject wanted = comment("abc", LINK);
        JSONArray page = new JSONArray().put(new JSONObject()).put(new JSONObject().put("data",
                new JSONObject().put("children", new JSONArray().put(wanted))));
        assertSame(wanted, MoreComments.focus(page, "abc"));
        // For a comment it no longer has, Reddit sends the post's top comments instead.
        assertNull(MoreComments.focus(page, "zzz"));
    }

    @Test
    public void readsRedditsRateLimitHeaders() {
        MoreComments.RateLimit reading = MoreComments.rateLimit("299.0", "120", 1_000);
        assertEquals(299, reading.remaining);
        assertEquals(121_000, reading.windowEnd);
        assertNull(MoreComments.rateLimit(null, "120", 1_000));
        assertNull(MoreComments.rateLimit("299", null, 1_000));
        assertNull(MoreComments.rateLimit("many", "120", 1_000));
    }

    @Test
    public void theBudgetKeepsTheReserveUntilTheWindowEnds() {
        MoreComments.RateLimit reading = MoreComments.rateLimit("25", "60", 0);
        assertEquals(MoreComments.BATCH, MoreComments.budget(null, 0));
        assertEquals(5, MoreComments.budget(reading, 59_999));
        assertEquals(-5, MoreComments.budget(MoreComments.rateLimit("15", "60", 0), 1_000));
        assertEquals(MoreComments.BATCH, MoreComments.budget(reading, 60_000));
    }

    @Test
    public void theLowestReadingOfAWindowCounts() {
        MoreComments.RateLimit low = MoreComments.rateLimit("25", "60", 0);
        // An answer that arrives late, and one whose seconds were rounded the other way.
        MoreComments.RateLimit late = MoreComments.current(low, MoreComments.rateLimit("27", "60", 900));
        assertEquals(25, late.remaining);
        assertEquals(60_900, late.windowEnd);
        MoreComments.RateLimit lower = MoreComments.current(low, MoreComments.rateLimit("24", "58", 1_000));
        assertEquals(24, lower.remaining);
        assertEquals(60_000, lower.windowEnd);
        MoreComments.RateLimit next = MoreComments.rateLimit("990", "600", 60_000);
        assertSame(next, MoreComments.current(low, next));
    }

    @Test
    public void answersInTheEndpointsShape() throws Exception {
        JSONArray things = new JSONArray().put(comment("a", LINK));
        JSONObject body = new JSONObject(MoreComments.envelope(things).toString());
        assertEquals("a", body.getJSONObject("json").getJSONObject("data").getJSONArray("things")
                .getJSONObject(0).getJSONObject("data").getString("id"));
        assertEquals(0, body.getJSONObject("json").getJSONArray("errors").length());
    }

    /** rif's form, as its request engine builds it. */
    private static Map<String, String> appForm(String children) {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("link_id", "t3_1xsg0uh");
        form.put("id", "t1_19sfzx2qaf8ww");
        form.put("api_type", "json");
        form.put("r", "AskReddit");
        form.put("children", children);
        form.put("sort", "confidence");
        return form;
    }

    private static JSONArray page(JSONObject... comments) throws JSONException {
        JSONArray children = new JSONArray();
        for (JSONObject comment : comments) children.put(comment);
        return new JSONArray().put(new JSONObject().put("kind", "Listing"))
                .put(new JSONObject().put("kind", "Listing").put("data", new JSONObject().put("children", children)));
    }

    @Test
    public void readsTheAppsForm() throws Exception {
        MoreComments.Wanted wanted = MoreComments.wanted(appForm("19sfzx2qaf8ww,19sgymk4pl9ls"));
        assertEquals("t3_1xsg0uh", wanted.link);
        assertEquals("1xsg0uh", wanted.post);
        assertEquals(Arrays.asList("19sfzx2qaf8ww", "19sgymk4pl9ls"), wanted.ids);
        assertEquals("confidence", wanted.sort);
        assertEquals(Arrays.asList("abc", "def", "ghi"), MoreComments.ids("abc,,def,abc,../x,DEF,Ghi"));
        assertNull(MoreComments.sort("suggested"));
        assertNull(MoreComments.sort("top&limit=1"));
        Map<String, String> padded = appForm("abc");
        padded.put("link_id", " T3_ABC ");
        assertEquals("t3_abc", MoreComments.wanted(padded).link);
    }

    @Test
    public void refusesAFormWithoutAPostOrComments() {
        for (Map<String, String> form : Arrays.asList(null, appForm(""), appForm("../x"))) {
            try {
                MoreComments.wanted(form);
                fail(String.valueOf(form));
            } catch (IllegalArgumentException expected) {
                // The app's own request goes out instead.
            }
        }
        Map<String, String> other = appForm("abc");
        other.put("link_id", "t3_x/../y");
        try {
            MoreComments.wanted(other);
            fail();
        } catch (IllegalArgumentException expected) {
            // A post ID that isn't base-36 never reaches a URL.
        }
    }

    @Test
    public void asksForPagesOnTheOriginWithTheAppsFlags() {
        assertEquals("https://oauth.reddit.com/comments/post/_/abc.json?limit=50",
                MoreComments.pageUrl("https://oauth.reddit.com", null, "post", "abc", false, null));
        assertEquals("https://oauth.reddit.com/comments/post/_/p.json?limit=500&sort=top",
                MoreComments.pageUrl("https://oauth.reddit.com", null, "post", "p", true, "top"));
        String flags = "always_show_media=1&profile_img=true";
        assertEquals("https://oauth.reddit.com/comments/post/_/abc.json?always_show_media=1&profile_img=true&limit=50",
                MoreComments.pageUrl("https://oauth.reddit.com", flags, "post", "abc", false, null));
        assertEquals("https://oauth.reddit.com/comments/post/_/p.json?always_show_media=1&profile_img=true&limit=500"
                + "&sort=top", MoreComments.pageUrl("https://oauth.reddit.com", flags, "post", "p", true, "top"));
    }

    /** Reddit's 200 with this much of its rate limit left. */
    private static Http.Reply reply(String remaining, String reset, byte[] body) {
        Map<String, String> headers = new HashMap<>();
        headers.put("x-ratelimit-remaining", remaining);
        headers.put("x-ratelimit-reset", reset);
        return new Http.Reply(200, body, headers);
    }

    /** A transport that answers from {@link Pages} and records each URL. */
    private static MoreComments.Transport transport(final Pages pages, final List<String> urls) {
        return url -> {
            urls.add(url);
            String id = url.replaceAll(".*/_/([a-z0-9]+)\\.json.*", "$1");
            try {
                JSONObject comment = pages.comment(id, url.contains("limit=500"));
                return reply("100", "60",
                        page(comment == null ? new JSONObject[0] : new JSONObject[] {comment}).toString()
                                .getBytes(StandardCharsets.UTF_8));
            } catch (Exception error) {
                throw new IOException(error);
            }
        };
    }

    @Test
    public void queuedPagesAreNotSentOnceTheReserveIsReached() throws Exception {
        List<String> urls = Collections.synchronizedList(new ArrayList<>());
        // The page in hand tells nothing of the rate limit; the first request finds only the reserve left.
        MoreComments.Transport reserveLeft = url -> {
            urls.add(url);
            try {
                String id = url.replaceAll(".*/_/([a-z0-9]+)\\.json.*", "$1");
                return reply("20", "60", page(comment(id, LINK)).toString().getBytes(StandardCharsets.UTF_8));
            } catch (JSONException error) {
                throw new IOException(error);
            }
        };
        ExecutorService oneThread = Executors.newSingleThreadExecutor();
        try {
            JSONObject answer = MoreComments.answer(MoreComments.wanted(appForm("a,b,c,d")), "https://oauth.reddit.com",
                    null, page(comment("a", LINK)), reserveLeft, 4711, () -> 0, () -> false, oneThread, TIMEOUT);
            assertEquals(Arrays.asList("a under t3_post", "b under t3_post", "more c,d under t3_post"),
                    rows(answer.getJSONObject("json").getJSONObject("data").getJSONArray("things")));
            assertEquals(1, urls.size());
        } finally {
            oneThread.shutdownNow();
        }
    }

    @Test
    public void answersOneCommentFromThePageInHandAlone() throws Exception {
        Pages pages = new Pages();
        List<String> urls = Collections.synchronizedList(new ArrayList<>());
        // A pool that accepts no work: the app already fetched every page needed.
        ExecutorService unavailable = Executors.newSingleThreadExecutor();
        unavailable.shutdown();
        JSONObject answer = MoreComments.answer(MoreComments.wanted(appForm("a")), "https://oauth.reddit.com", null,
                page(comment("a", "t1_p", comment("a1", "t1_a"))), transport(pages, urls), ACCOUNT, () -> 0,
                () -> false, unavailable, TIMEOUT);

        assertEquals(Arrays.asList("a under t1_p", "a1 under t1_a"),
                rows(answer.getJSONObject("json").getJSONObject("data").getJSONArray("things")));
        assertTrue(urls.isEmpty());
    }

    @Test
    public void fetchesTheOtherPagesThroughTheTransport() throws Exception {
        Pages pages = new Pages().with(comment("p", LINK, comment("a", "t1_p"), comment("b", "t1_p")));
        List<String> urls = Collections.synchronizedList(new ArrayList<>());
        Map<String, String> form = appForm("a,b");
        form.put("sort", "top");
        JSONObject answer = MoreComments.answer(MoreComments.wanted(form), "https://oauth.reddit.com",
                "always_show_media=1&profile_img=true", null, transport(pages, urls), ACCOUNT, () -> 0,
                () -> false, POOL, TIMEOUT);

        assertEquals(Arrays.asList("a under t1_p", "b under t1_p"),
                rows(answer.getJSONObject("json").getJSONObject("data").getJSONArray("things")));
        String flags = "?always_show_media=1&profile_img=true";
        assertEquals(Arrays.asList("https://oauth.reddit.com/comments/1xsg0uh/_/a.json" + flags + "&limit=50&sort=top",
                "https://oauth.reddit.com/comments/1xsg0uh/_/p.json" + flags + "&limit=500&sort=top"), urls);
    }

    @Test
    public void anAccountsUsedUpRateLimitStopsOnlyThatAccount() throws Exception {
        List<String> urls = new ArrayList<>();
        byte[] body = page(comment("a", LINK)).toString().getBytes(StandardCharsets.UTF_8);
        String[] limit = {"0", "600"};
        MoreComments.Transport usedUp = url -> {
            urls.add(url);
            return reply(limit[0], limit[1], body);
        };
        long[] now = {0};
        int low = ACCOUNT + 1;
        int other = ACCOUNT + 2;
        for (int account : new int[] {low, low, other, low}) {
            try {
                MoreComments.answer(MoreComments.wanted(appForm("a")), "https://oauth.reddit.com", null, null, usedUp,
                        account, () -> now[0], () -> false, POOL, TIMEOUT);
            } catch (IOException refused) {
                assertEquals(low, account);
            }
        }
        // The low account's later answers sent nothing, also once another account had a reading.
        assertEquals(2, urls.size());
        // Once its window ended, the old reading doesn't count, not even for a new one that ends soon after it.
        now[0] = 600_000;
        limit[0] = "25";
        limit[1] = "10";
        for (int i = 0; i < 2; i++) {
            MoreComments.answer(MoreComments.wanted(appForm("a")), "https://oauth.reddit.com", null, null, usedUp, low,
                    () -> now[0], () -> false, POOL, TIMEOUT);
        }
        assertEquals(4, urls.size());
    }

    @Test(expected = IOException.class)
    public void aPageThatIsNotOkFailsTheAnswer() throws Exception {
        MoreComments.Transport refused =
                url -> new Http.Reply(403, "<html>".getBytes(StandardCharsets.UTF_8), Collections.emptyMap());
        MoreComments.answer(MoreComments.wanted(appForm("a")), "https://oauth.reddit.com", null, null, refused,
                ACCOUNT, () -> 0, () -> false, POOL, TIMEOUT);
    }
}
