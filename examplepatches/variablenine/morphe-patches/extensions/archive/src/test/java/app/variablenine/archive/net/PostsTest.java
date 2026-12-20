package app.variablenine.archive.net;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import app.variablenine.archive.core.NoticeTesting;
import app.variablenine.archive.core.OwnTesting;
import app.variablenine.archive.core.ViewerTesting;
import app.variablenine.archive.shift.ShiftTesting;
import okhttp3.Headers;
import okhttp3.Response;

/**
 * The Posts tab, the whole way: the app's request goes in at the top of a real OkHttp
 * client, a stand-in for Reddit answers at the bottom, a stand-in for the archive
 * answers over a real socket.
 */
public class PostsTest {

    private static final String USER = "Some_User-1";

    private FakeArchive archive;
    private MiniApp app;

    @Before
    public void setUp() throws Exception {
        archive = new FakeArchive();
        ShiftTesting.pointAt(archive.base());
        Profile.reset();
        Hydration.reset();
        app = new MiniApp();
    }

    @After
    public void tearDown() {
        ShiftTesting.restore();
        OwnTesting.restore();
        ViewerTesting.restore();
        NoticeTesting.restore();
        archive.close();
    }

    /** Everything anew, in the middle of a test. */
    private void startOver() throws Exception {
        tearDown();
        setUp();
    }

    /** Posts p0 (newest) to p(n-1), one an hour. */
    private static long timeOf(int i) {
        return 1_800_000_000L - 3_600L * i;
    }

    private FakeReddit.Post listed(int i) {
        FakeReddit.Post post = new FakeReddit.Post("p" + i, timeOf(i), "live " + i);
        app.reddit.posts.add(post);
        return post;
    }

    private JSONObject archived(int i) throws Exception {
        return archive.post("p" + i, timeOf(i), USER, "archived " + i);
    }

    /** What Reddit says about a post when it is asked for it by its id. */
    private void now(int i, String state) {
        app.reddit.byId.put("t3_p" + i, FakeReddit.post("t3_p" + i, state));
    }

    private static List<String> ids(List<MiniApp.Row> rows) {
        List<String> out = new ArrayList<>();
        for (MiniApp.Row row : rows) out.add(row.id);
        return out;
    }

    private static List<String> range(int from, int to) {
        List<String> out = new ArrayList<>();
        for (int i = from; i < to; i++) out.add("p" + i);
        return out;
    }

    /** The questions about posts by id that were made here, and not by the app. */
    private List<JSONObject> lookups() throws Exception {
        List<JSONObject> out = new ArrayList<>();
        for (JSONObject body : app.reddit.requests("PostsByIds")) {
            String id = body.getJSONObject("extensions").getJSONObject("persistedQuery").getString("sha256Hash");
            if (id.equals(FakeReddit.POSTS_BY_IDS)) out.add(body);
        }
        return out;
    }

    /** The first page of the list as it reaches the app, without anything the app asks once it has it. */
    private String firstPage() throws Exception {
        try (Response response = app.client.newCall(app.request("SubmittedPostsFeedSdui",
                app.postsVariables(USER, null))).execute()) {
            return response.body().string();
        }
    }

    private static MiniApp.Row row(List<MiniApp.Row> rows, String id) {
        for (MiniApp.Row row : rows) if (row.id.equals(id)) return row;
        throw new AssertionError("no row " + id + " in " + rows);
    }

    private static List<String> kinds(MiniApp.Row row) throws Exception {
        List<String> out = new ArrayList<>();
        JSONArray cells = row.node.getJSONArray("cells");
        for (int i = 0; i < cells.length(); i++) out.add(cells.getJSONObject(i).getString("__typename"));
        return out;
    }

    /** Waits for something that another thread is about to do. */
    private static void eventually(String what, Callable<Boolean> done) throws Exception {
        long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (!done.call()) {
            if (System.nanoTime() - until > 0) throw new AssertionError("never happened: " + what);
            Thread.sleep(10);
        }
    }

    @Test
    public void aQuestionTheArchiveIsTooBusyForIsAskedAgain() throws Exception {
        app.reddit.shape = "banner";
        for (int i = 0; i < 8; i++) {
            archived(i);
            now(i, "up");
        }
        // What the real archive did to about every second question on 2026-12-12.
        archive.first.addAll(Arrays.asList("timeout", "timeout"));
        NoticeTesting.listen();
        assertEquals(range(0, 8), ids(app.scrollPosts(USER)));
        assertEquals(Collections.emptyList(), NoticeTesting.said());
        // The same question three times: two misses and the answer.
        assertEquals(3, archive.asked.size());
        assertEquals("/api/posts/search", archive.asked.get(0).encodedPath());
        for (int i = 1; i < 3; i++) assertEquals(archive.asked.get(0), archive.asked.get(i));
    }

    @Test
    public void anAnswerThatComesTooLateIsKeptForTheNextLook() throws Exception {
        app.reddit.shape = "banner";
        for (int i = 0; i < 8; i++) {
            archived(i);
            now(i, "up");
        }
        Profile.aloneNs = TimeUnit.MILLISECONDS.toNanos(200);
        archive.hold();
        NoticeTesting.listen();
        // The page could not wait any longer: it is Reddit's own, which shows nothing.
        String first = firstPage();
        assertTrue(first.contains("ProfilesNoContentBannerUnit"));
        assertEquals(Arrays.asList("Arctic Shift has not answered yet. A message follows."),
                NoticeTesting.said());
        archive.release();
        eventually("the answer is announced", () -> NoticeTesting.said().size() == 2);
        assertEquals("Arctic Shift answered. Refresh u/" + USER + ".", NoticeTesting.said().get(1));
        // Pulled down: the answer is there, and the archive is not asked a second time.
        assertEquals(range(0, 8), ids(app.scrollPosts(USER)));
        assertEquals(1, archive.asked.size());
        assertEquals(2, NoticeTesting.said().size());
    }

    @Test
    public void aPageWithOnlyTheLineOfAHiddenProfileWaitsAsLongAsOneWithNothingOnIt() throws Exception {
        // Reddit's page holds an entry, the line that says the person hides their posts,
        // and nothing to look at. The archive takes longer than a page with rows of
        // Reddit's waits, and far less than one waits that has none.
        app.reddit.shape = "banner";
        for (int i = 0; i < 8; i++) {
            archived(i);
            now(i, "up");
        }
        archive.delayMs = 600;
        Profile.archiveNs = TimeUnit.MILLISECONDS.toNanos(150);
        Profile.aloneNs = TimeUnit.MILLISECONDS.toNanos(10_000);
        NoticeTesting.listen();
        assertEquals(range(0, 8), ids(app.scrollPosts(USER)));
        assertEquals(Collections.emptyList(), NoticeTesting.said());
        assertEquals(1, archive.asked.size());
    }

    @Test
    public void aProfileThatHidesNothingLooksAsBefore() throws Exception {
        for (int i = 0; i < 60; i++) {
            listed(i);
            archived(i);
        }
        List<MiniApp.Row> rows = app.scrollPosts(USER);
        assertEquals(range(0, 60), ids(rows));
        for (MiniApp.Row row : rows) assertTrue(row.title, row.title.startsWith("live "));
        // Reddit's rows arrive character for character, and so does the rest of its answer.
        String all = String.join("\n", app.answers);
        for (FakeReddit.Post post : app.reddit.posts) assertTrue(all.contains(FakeReddit.edge(post)));
        assertTrue(app.answers.get(0).startsWith("{ \"data\" : {\"profileFeed\""));
        assertTrue(app.answers.get(0).contains("\"futureField\":1.50e2,"));
        // Three pages of Reddit's, one question to the archive for each, and nothing to ask Reddit about.
        assertEquals(3, app.reddit.asked("SubmittedPostsFeedSdui"));
        assertEquals(3, archive.asked.size());
        assertEquals("/api/posts/search", archive.asked.get(0).encodedPath());
        assertEquals(0, lookups().size());
        assertEquals(60, app.known.size());
        assertEquals(0, app.thrownAway);
    }

    @Test
    public void aHiddenProfileIsFilledFromTheArchive() throws Exception {
        app.reddit.shape = "banner";
        for (int i = 0; i < 130; i++) {
            archived(i);
            now(i, "up");
        }
        List<MiniApp.Row> rows = app.scrollPosts(USER);
        // The posts, and no longer the line that says there are none to see.
        assertEquals(range(0, 130), ids(rows));
        assertFalse(app.answers.get(0).contains("ProfilesNoContentBannerUnit"));
        for (int i = 0; i < 130; i++) {
            assertEquals("[Not shown on profile] archived " + i, rows.get(i).title);
            assertEquals(timeOf(i), rows.get(i).created);
            assertEquals("text of p" + i, rows.get(i).preview);
        }
        // Reddit's list is asked for once: it has no next page. The rest is the archive's.
        assertEquals(1, app.reddit.asked("SubmittedPostsFeedSdui"));
        assertEquals(2, archive.asked.size());
        // The app learned about every one of them, so their menus and buttons work.
        assertEquals(130, app.known.size());
        assertEquals(0, app.thrownAway);
    }

    @Test
    public void aHiddenProfileWithoutAFeedIsFilledToo() throws Exception {
        app.reddit.shape = "null";
        for (int i = 0; i < 7; i++) archived(i);
        assertEquals(range(0, 7), ids(app.scrollPosts(USER)));
        assertTrue(app.answers.get(0).startsWith("{\"data\":{\"profileFeed\":{\"__typename\":\"SDProfileFeed\",\"elements\":{"));
    }

    @Test
    public void whereNeitherHasAnythingRedditsAnswerStaysAsItIs() throws Exception {
        app.reddit.shape = "null";
        assertTrue(app.scrollPosts(USER).isEmpty());
        assertEquals("{\"data\":{\"profileFeed\":null}}", app.answers.get(0));

        startOver();
        app.reddit.shape = "banner";
        List<MiniApp.Row> rows = app.scrollPosts(USER);
        assertEquals(Arrays.asList("profile_no_content_banner"), ids(rows));
        assertTrue(app.answers.get(0).contains(FakeReddit.banner("POST_VISITOR_FILTERED")));
    }

    @Test
    public void whatAPersonKeepsOffTheirProfileIsPutBackInPlace() throws Exception {
        java.util.Random random = new java.util.Random(11);
        List<String> expected = new ArrayList<>();
        Set<String> hidden = new HashSet<>();
        for (int i = 0; i < 300; i++) {
            boolean off = random.nextInt(3) == 0;
            boolean tooNewForTheArchive = i < 3;
            if (off) {
                hidden.add("p" + i);
                now(i, "up");
            } else {
                listed(i);
            }
            if (!tooNewForTheArchive || off) archived(i);
            expected.add("p" + i);
        }
        List<MiniApp.Row> rows = app.scrollPosts(USER);
        assertEquals(expected, ids(rows));
        for (MiniApp.Row row : rows) {
            int i = Integer.parseInt(row.id.substring(1));
            assertEquals(timeOf(i), row.created);
            assertEquals(hidden.contains(row.id) ? "[Not shown on profile] archived " + i : "live " + i, row.title);
        }
        assertEquals(300, app.known.size());
        assertEquals(0, app.thrownAway);
        // Reddit never sees a cursor it did not make.
        for (String cursor : app.reddit.cursorsAsked()) {
            assertTrue(String.valueOf(cursor), cursor == null || cursor.matches("r\\d+"));
        }
    }

    @Test
    public void whatRedditSaysTodayDecidesTheWords() throws Exception {
        app.reddit.shape = "banner";
        for (int i = 0; i < 9; i++) archived(i);
        now(0, "up");
        now(1, "moderator");
        now(2, "deleted");
        now(3, "filters");
        now(4, "automod");
        now(5, "takedown");
        // p6: Reddit returns nothing for it.
        now(7, "author");
        now(8, "odd");
        List<MiniApp.Row> rows = app.scrollPosts(USER);
        String[] words = {"Not shown on profile", "Removed by moderators", "Deleted by author",
                "Removed by Reddit's filters", "Filtered by AutoModerator", "Removed by Reddit",
                "Removed or deleted", "Deleted by author", "Removed"};
        boolean[] removed = {false, true, false, true, true, true, false, false, true};
        // One sign for each, in the line where the app draws its own: see-no-evil, a shield, a bin, a broom,
        // a robot, a no-entry sign, a question mark, a bin, a cross.
        String[] marks = {"\uD83D\uDE48", "\uD83D\uDEE1\uFE0F", "\uD83D\uDDD1\uFE0F", "\uD83E\uDDF9", "\uD83E\uDD16",
                "\u26D4", "\u2754", "\uD83D\uDDD1\uFE0F", "\u274C"};
        // Whether Reddit returned the post itself. Only then can the app's menu and share button do anything.
        boolean[] there = {true, true, false, true, true, true, false, true, true};
        assertEquals(range(0, 9), ids(rows));
        for (int i = 0; i < 9; i++) {
            MiniApp.Row row = rows.get(i);
            assertEquals("[" + words[i] + "] archived " + i, row.title);
            JSONObject metadata = row.cell("MetadataCell");
            assertEquals(removed[i] ? "[\"REMOVED\"]" : "[]", metadata.getJSONArray("statusIndicators").toString());
            assertEquals("p" + i, !there[i], metadata.getBoolean("isOverflowButtonHidden"));
            assertEquals("p" + i, marks[i], metadata.getString("mediaDomain"));
            // A tap on it leads to the post itself, on Reddit.
            assertEquals("https://www.reddit.com/r/test/comments/p" + i + "/words/", metadata.getString("mediaPath"));
            JSONObject action = row.cell("ActionCell");
            assertEquals("p" + i, !there[i], action.getBoolean("isShareButtonHidden"));
            // Counts and the person's own vote are Reddit's of today where Reddit returned the post.
            assertEquals(there[i] ? 41 : 3, action.getInt("score"));
            assertEquals(there[i] ? 9 : 2, action.getInt("commentCount"));
            assertEquals(there[i] ? "DOWN" : "NONE", action.getString("voteState"));
        }
    }

    @Test
    public void postsThatRedditKeepsFromThisPersonAreNotShown() throws Exception {
        listed(0);
        listed(3);
        for (int i = 0; i < 6; i++) archived(i);
        now(1, "unavailable");
        now(2, "up");
        now(4, "unavailable");
        now(5, "up");
        List<MiniApp.Row> rows = app.scrollPosts(USER);
        assertEquals(Arrays.asList("p0", "p2", "p3", "p5"), ids(rows));
        assertEquals(new HashSet<>(Arrays.asList("p0", "p2", "p3", "p5")), app.known);
        assertEquals(0, app.thrownAway);
    }

    @Test
    public void whenRedditKeepsEverythingBackTheListEndsWithoutAnyOfIt() throws Exception {
        app.reddit.shape = "banner";
        for (int i = 0; i < 600; i++) {
            archived(i);
            now(i, "unavailable");
        }
        List<MiniApp.Row> rows = app.scrollPosts(USER);
        // Reddit's line about hidden posts stays, since there is nothing to show in its place.
        assertEquals(Arrays.asList("profile_no_content_banner"), ids(rows));
        assertEquals(2, app.answers.size());
        assertTrue(app.answers.get(0).contains(FakeReddit.banner("POST_VISITOR_FILTERED")));
        // The second page is the end of the list. No page is empty and claims to have a next one.
        assertEquals(0, FakeReddit.edgesOf(app.answers.get(1)).length());
        assertTrue(app.answers.get(1).contains("\"hasNextPage\":false"));
        // The archive is asked once for the first page and four times for the second. Then it is
        // left alone, with a hundred posts not looked at: going on could mean going on for thousands.
        assertEquals(5, archive.asked.size());
        assertEquals(0, app.known.size());
    }

    @Test
    public void whenRedditKeepsEverythingBackAndHasNoLineOfItsOwnItsAnswerStaysAsItIs() throws Exception {
        for (int i = 0; i < 450; i++) {
            archived(i);
            now(i, "unavailable");
        }
        assertTrue(app.scrollPosts(USER).isEmpty());
        // An empty list, which the app shows as "nothing here", exactly as Reddit wrote it.
        assertEquals(1, app.answers.size());
        assertEquals("{ \"data\" : {\"profileFeed\":{\"__typename\":\"SDProfileFeed\",\"elements\":{"
                + "\"pageInfo\":{\"__typename\":\"PageInfo\",\"hasNextPage\":false,\"endCursor\":null},"
                + "\"futureField\":1.50e2,\"edges\":[]}}} }", app.answers.get(0));
        assertEquals(4, archive.asked.size());
    }

    @Test
    public void aListThatEndsWithPostsKeptBackEndsCleanly() throws Exception {
        app.reddit.shape = "banner";
        for (int i = 0; i < 130; i++) {
            archived(i);
            now(i, i < 99 ? "up" : "unavailable");
        }
        List<MiniApp.Row> rows = app.scrollPosts(USER);
        assertEquals(range(0, 99), ids(rows));
        assertEquals(2, app.answers.size());
        assertEquals(0, FakeReddit.edgesOf(app.answers.get(1)).length());
    }

    @Test
    public void aGapInRedditsAnswerDoesNotCostTheOtherPostsTheirMenu() throws Exception {
        // Reddit writes an empty place for a post it does not return.
        app.reddit.lookups = "nulls";
        List<String> evens = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            if (i % 2 == 0) {
                listed(i);
                evens.add("p" + i);
            }
            archived(i);
        }
        List<MiniApp.Row> rows = app.scrollPosts(USER);
        assertEquals(range(0, 20), ids(rows));
        assertEquals("[Removed or deleted] archived 1", row(rows, "p1").title);
        // The app asked about all twenty at once. Without the gaps taken out of the
        // answer it would have thrown the answer away, the ten good posts included.
        assertEquals(new HashSet<>(evens), app.known);
        assertEquals(0, app.thrownAway);

        // A question about one post alone is the page of that post: left as it is.
        app.learn(Arrays.asList("t3_p1"));
        assertEquals(1, app.thrownAway);
        // And so is a question about posts none of which were put into a list here.
        app.learn(Arrays.asList("t3_zz1", "t3_zz2"));
        assertEquals(2, app.thrownAway);
    }

    @Test
    public void aPostThatIsKeptBackAfterAllDoesNotCostTheOthersTheirMenuEither() throws Exception {
        // Reddit cannot be asked beforehand, so the row is shown. Then the app asks.
        app.reddit.lookups = "errors";
        listed(0);
        listed(2);
        for (int i = 0; i < 3; i++) archived(i);
        // The page is put together while the questions by id fail. The app's own question is answered.
        app.reddit.byId.put("t3_p1", FakeReddit.post("t3_p1", "unavailable"));
        try (Response response = app.client.newCall(app.request("SubmittedPostsFeedSdui",
                app.postsVariables(USER, null))).execute()) {
            assertTrue(response.body().string().contains("[From the archive] archived 1"));
        }
        app.reddit.lookups = "ok";
        app.learn(Arrays.asList("t3_p0", "t3_p1", "t3_p2"));
        assertEquals(new HashSet<>(Arrays.asList("p0", "p2")), app.known);
        assertEquals(0, app.thrownAway);
    }

    @Test
    public void otherOrdersAndNarrowedListsAreLeftAlone() throws Exception {
        for (int i = 0; i < 5; i++) archived(i);
        listed(1);
        listed(3);
        for (String sort : new String[]{"HOT", "TOP", "CONTROVERSIAL"}) {
            app.sort = sort;
            assertEquals(sort, Arrays.asList("p1", "p3"), ids(app.scrollPosts(USER)));
        }
        app.sort = "NEW";
        app.flairs.put("flair-template-id");
        assertEquals(Arrays.asList("p1", "p3"), ids(app.scrollPosts(USER)));
        assertEquals(0, archive.asked.size());
        assertEquals(0, lookups().size());
    }

    @Test
    public void pinnedPostsStayOnTopAndAreNotShownTwice() throws Exception {
        for (boolean marked : new boolean[]{true, false}) {
            startOver();
            app.reddit.pageSize = 3;
            // An old post pinned to the top, then the newest ones. Every second one is kept off the profile.
            FakeReddit.Post pinned = new FakeReddit.Post("p50", timeOf(50), "live 50");
            pinned.pinned = marked;
            app.reddit.posts.add(pinned);
            for (int i = 0; i < 60; i += 2) {
                if (i != 50) listed(i);
            }
            for (int i = 0; i < 60; i++) archived(i);
            List<String> expected = range(0, 60);
            expected.remove("p50");
            expected.add(0, "p50");
            assertEquals("marked " + marked, expected, ids(app.scrollPosts(USER)));
        }
    }

    @Test
    public void rowsThatComeAsOneObjectAreReadToo() throws Exception {
        for (int i = 0; i < 40; i++) {
            if (i % 4 != 1) listed(i).preview = true;
            archived(i);
        }
        assertEquals(range(0, 40), ids(app.scrollPosts(USER)));
    }

    @Test
    public void entriesThatAreNotPostsStayWhereRedditPutThem() throws Exception {
        app.reddit.extraEdges.add("{\"__typename\":\"FeedElementEdge\",\"node\":{\"__typename\":\"SomethingNew\","
                + "\"id\":\"new-thing\",\"more\":[1,2,{\"x\":null}]}}");
        listed(1);
        for (int i = 0; i < 3; i++) archived(i);
        List<MiniApp.Row> rows = app.scrollPosts(USER);
        assertEquals(Arrays.asList("new-thing", "p0", "p1", "p2"), ids(rows));
        assertTrue(app.answers.get(0).contains(app.reddit.extraEdges.get(0)));
    }

    @Test
    public void aListWhoseRowsDoNotSayWhenTheyWereMadeIsLeftAlone() throws Exception {
        // A row of a kind that carries no time where it is looked for. Nothing can be put between such rows.
        for (int i = 0; i < 30; i += 2) {
            app.reddit.extraEdges.add("{\"__typename\":\"FeedElementEdge\",\"node\":{\"__typename\":\"CellGroup\","
                    + "\"id\":\"t3_q" + i + "\",\"groupId\":\"t3_q" + i + "\",\"cells\":[{\"__typename\":\"TitleCell\","
                    + "\"id\":\"t\",\"title\":\"no time\",\"isVisited\":false}]}}");
        }
        for (int i = 0; i < 30; i++) archived(i);
        try (Response response = app.client.newCall(app.request("SubmittedPostsFeedSdui",
                app.postsVariables(USER, null))).execute()) {
            String text = response.body().string();
            assertEquals(15, FakeReddit.edgesOf(text).length());
            assertFalse(text.contains("archived"));
        }
    }

    @Test
    public void aRowFromTheArchiveIsBuiltTheWayTheAppWants() throws Exception {
        archived(0).put("is_self", false).put("selftext", "").put("url", "https://example.com/a?b=1&amp;c=2")
                .put("domain", "example.com").put("score", 12.0).put("num_comments", "7")
                .put("thumbnail", "https://b.thumbs.redditmedia.com/abc.jpg").put("thumbnail_width", 140)
                .put("thumbnail_height", 78);
        now(0, "up");
        MiniApp.Row row = app.scrollPosts(USER).get(0);
        JSONObject node = row.node;
        assertEquals("CellGroup", node.getString("__typename"));
        assertEquals("t3_p0", node.getString("id"));
        assertEquals("t3_p0", node.getString("groupId"));
        assertTrue(node.isNull("adPayload") && node.isNull("payload") && node.isNull("groupRecommendationContext"));
        assertEquals(Arrays.asList("MetadataCell", "TitleCell", "LinkCell", "ActionCell"), kinds(row));
        // The second list of the cells that the app asks for holds their kinds, in the same order.
        JSONArray second = node.getJSONArray("crosspostCells");
        assertEquals(4, second.length());
        for (int i = 0; i < 4; i++) {
            assertEquals(kinds(row).get(i), second.getJSONObject(i).getString("__typename"));
            assertEquals(1, second.getJSONObject(i).length());
        }
        // Every cell has an id, and no two the same.
        Set<String> cellIds = new HashSet<>();
        JSONArray cells = node.getJSONArray("cells");
        for (int i = 0; i < cells.length(); i++) assertTrue(cellIds.add(cells.getJSONObject(i).getString("id")));

        JSONObject metadata = row.cell("MetadataCell");
        // The one spelling of a time that the app's parser was seen to accept without fail.
        assertTrue(metadata.getString("createdAt").matches("\\d{4}-\\d\\d-\\d\\dT\\d\\d:\\d\\d:\\d\\d\\.000000\\+0000"));
        assertEquals("u/" + USER, metadata.getString("authorName"));
        assertEquals("r/test", metadata.getString("detailsString"));
        assertEquals("", metadata.getString("iconPath"));
        assertEquals("ROUND", metadata.getString("iconShape"));
        assertEquals("NativeCellColor", metadata.getJSONObject("color").getString("__typename"));
        for (String flag : new String[]{"isJoinButtonShown", "isOverflowButtonHidden", "isRecommended",
                "isBrandAffiliate"}) {
            assertFalse(flag, metadata.getBoolean(flag));
        }
        assertFalse(row.cell("TitleCell").getBoolean("isVisited"));

        JSONObject link = row.cell("LinkCell");
        assertEquals("https://example.com/a?b=1&c=2", link.getString("path"));
        assertEquals("example.com", link.getString("domain"));
        JSONObject media = link.getJSONObject("media");
        assertEquals("https://b.thumbs.redditmedia.com/abc.jpg", media.getString("path"));
        assertFalse(media.getBoolean("isObfuscated"));
        assertEquals(140, media.getJSONObject("size").getInt("width"));
        assertEquals(78, media.getJSONObject("size").getInt("height"));

        JSONObject action = row.cell("ActionCell");
        for (String flag : new String[]{"isScoreHidden", "isModeratable", "isCrosspostable", "isTranslatable",
                "isTranslated", "isShareButtonHidden"}) {
            assertFalse(flag, action.getBoolean(flag));
        }
    }

    @Test
    public void aPostThatIsUpReadsAsItReadsToday() throws Exception {
        app.reddit.shape = "banner";
        for (int i = 0; i < 3; i++) archived(i);
        now(0, "edited");
        now(1, "up");
        now(2, "moderator");
        List<MiniApp.Row> rows = app.scrollPosts(USER);
        assertEquals("[Not shown on profile] As Reddit has it", rows.get(0).title);
        assertEquals("as it reads today", rows.get(0).preview);
        // Where Reddit sends no title and no text, the archive's stay.
        assertEquals("[Not shown on profile] archived 1", rows.get(1).title);
        assertEquals("text of p1", rows.get(1).preview);
        // What was removed is shown as the archive has it, whatever Reddit says in its place today.
        assertEquals("[Removed by moderators] archived 2", rows.get(2).title);
        assertEquals("text of p2", rows.get(2).preview);
    }

    @Test
    public void aMarkThatWasSetAfterTheArchiveLookedCountsToo() throws Exception {
        JSONObject images = new JSONObject().put("images", new JSONArray().put(new JSONObject()
                .put("source", new JSONObject().put("url", "https://preview.redd.it/pic.jpg?width=640&amp;s=abc")
                        .put("width", 640).put("height", 320))));
        // The archive saw none of these marked. 0, 1: text. 2: one picture. 3: a link with a small picture.
        archived(0);
        archived(1);
        archived(2).put("is_self", false).put("selftext", "").put("url", "https://i.redd.it/pic.jpg")
                .put("post_hint", "image").put("preview", images);
        archived(3).put("is_self", false).put("selftext", "").put("url", "https://example.com/page")
                .put("thumbnail", "https://b.thumbs.redditmedia.com/abc.jpg").put("thumbnail_width", 140)
                .put("thumbnail_height", 78);
        // 4: marked when the archive saw it, and not on Reddit today.
        archived(4).put("over_18", true);
        now(0, "mature");
        now(1, "spoiler");
        now(2, "mature");
        now(3, "spoiler");
        now(4, "up");
        List<MiniApp.Row> rows = app.scrollPosts(USER);
        assertEquals(range(0, 5), ids(rows));
        assertEquals("[\"NSFW\"]", rows.get(0).cell("IndicatorsCell").getJSONArray("indicators").toString());
        assertNull(rows.get(0).cell("PreviewTextCell"));
        assertEquals("[\"SPOILER\"]", rows.get(1).cell("IndicatorsCell").getJSONArray("indicators").toString());
        assertNull(rows.get(1).cell("PreviewTextCell"));
        assertEquals(Arrays.asList("MetadataCell", "TitleCell", "IndicatorsCell", "LinkCell", "ActionCell"),
                kinds(rows.get(2)));
        assertTrue(rows.get(2).cell("LinkCell").isNull("media"));
        assertEquals("[\"SPOILER\"]", rows.get(3).cell("IndicatorsCell").getJSONArray("indicators").toString());
        assertTrue(rows.get(3).cell("LinkCell").isNull("media"));
        // Either mark is enough. Which of the two is right cannot be told from here.
        assertEquals("[\"NSFW\"]", rows.get(4).cell("IndicatorsCell").getJSONArray("indicators").toString());
        assertNull(rows.get(4).cell("PreviewTextCell"));
    }

    @Test
    public void matureArchivedPostsAreOnlyAddedWhereTheAppShowsMatureContent() throws Exception {
        listed(0);
        // 1: marked when the archive saw it. 2: marked on Reddit today. 3: marked as a spoiler only.
        // 4: plain. 5: marked when the archive saw it, and Reddit no longer returns it.
        for (int i = 0; i < 6; i++) archived(i);
        archive.posts.get(1).put("over_18", true);
        archive.posts.get(5).put("over_18", true);
        now(1, "up");
        now(2, "mature");
        now(3, "spoiler");
        now(4, "up");

        app.settings.over18 = false;
        List<MiniApp.Row> rows = app.scrollPosts(USER);
        assertEquals(Arrays.asList("p0", "p3", "p4"), ids(rows));
        // The app is told about no post that is not in the list.
        assertEquals(new HashSet<>(Arrays.asList("p0", "p3", "p4")), app.known);
        assertEquals(0, app.thrownAway);

        startOver();
        listed(0);
        for (int i = 0; i < 6; i++) archived(i);
        archive.posts.get(1).put("over_18", true);
        archive.posts.get(5).put("over_18", true);
        now(1, "up");
        now(2, "mature");
        now(3, "spoiler");
        now(4, "up");
        rows = app.scrollPosts(USER);
        assertEquals(range(0, 6), ids(rows));
        assertEquals("[\"NSFW\"]", rows.get(1).cell("IndicatorsCell").getJSONArray("indicators").toString());
        assertEquals("[\"NSFW\"]", rows.get(2).cell("IndicatorsCell").getJSONArray("indicators").toString());
        assertEquals("[\"NSFW\"]", rows.get(5).cell("IndicatorsCell").getJSONArray("indicators").toString());
    }

    @Test
    public void whereMatureContentIsOffNoPostIsAddedThatRedditDidNotAnswerAbout() throws Exception {
        for (String mode : new String[]{"errors", "down", "no-list", "late"}) {
            startOver();
            NoticeTesting.listen();
            app.settings.over18 = false;
            if (mode.equals("late")) {
                Profile.detailsNs = TimeUnit.MILLISECONDS.toNanos(300);
                app.reddit.lookupDelayMs = 20_000;
            } else {
                app.reddit.lookups = mode;
            }
            for (int i = 0; i < 30; i += 2) listed(i);
            // The archive saw none of these marked as mature. Only Reddit knows whether one is today.
            for (int i = 0; i < 250; i++) archived(i);
            String text = firstPage();
            // Reddit's own answer, as Reddit wrote it, and none of the archive's rows in it.
            assertEquals(mode, 15, FakeReddit.edgesOf(text).length());
            for (FakeReddit.Post post : app.reddit.posts) assertTrue(mode, text.contains(FakeReddit.edge(post)));
            assertTrue(mode, text.startsWith("{ \"data\" : {\"profileFeed\""));
            assertTrue(mode, text.contains("\"hasNextPage\":false,\"endCursor\":null"));
            assertFalse(mode, text.contains("archived "));
            assertEquals(mode, Arrays.asList("The archived posts are left out: Reddit did not answer."),
                    NoticeTesting.said());
            // The archive was asked once. Its rows cannot be shown now, so it is not asked for more of them.
            assertEquals(mode, 1, archive.asked.size());
        }
    }

    @Test
    public void whereMatureContentIsShownPostsThatAreOrMayBeMatureWaitForRedditsAnswer() throws Exception {
        NoticeTesting.listen();
        app.reddit.lookups = "errors";
        // 0: not marked when the archive saw it. 1: marked. 2: the archive's record does not say.
        archived(0);
        archived(1).put("over_18", true);
        archived(2).remove("over_18");
        String text = firstPage();
        // Whether Reddit keeps a mature post from this person, only Reddit can say.
        assertTrue(text.contains("[From the archive] archived 0"));
        assertFalse(text.contains("archived 1"));
        assertFalse(text.contains("archived 2"));
        assertEquals(1, FakeReddit.edgesOf(text).length());
        assertEquals(Arrays.asList("Some archived posts are left out: Reddit did not answer."), NoticeTesting.said());

        // With Reddit's answer all three are shown, whatever the answer is.
        startOver();
        NoticeTesting.listen();
        archived(0);
        archived(1).put("over_18", true);
        archived(2).remove("over_18");
        now(0, "up");
        now(1, "deleted");
        // p2: Reddit returns nothing for it.
        assertEquals(range(0, 3), ids(app.scrollPosts(USER)));
        assertEquals(Collections.emptyList(), NoticeTesting.said());
    }

    @Test
    public void whereMatureContentIsOffAnAnswerThatLooksCutShortCoversOnlyWhatIsInIt() throws Exception {
        NoticeTesting.listen();
        app.reddit.shape = "banner";
        app.reddit.lookups = "first10";
        app.settings.over18 = false;
        for (int i = 0; i < 30; i++) {
            archived(i);
            now(i, "up");
        }
        assertEquals(range(0, 10), ids(app.scrollPosts(USER)));
        assertEquals(Arrays.asList("Some archived posts are left out: Reddit did not answer."), NoticeTesting.said());
    }

    @Test
    public void everyKindOfAnswerAboutAPostIsWeighed() throws Exception {
        for (boolean shown : new boolean[]{false, true}) {
            startOver();
            app.reddit.shape = "banner";
            app.settings.over18 = shown;
            for (int i = 0; i < 13; i++) archived(i);
            // 0: Reddit returns the post. 1: the shell of a deleted post. 2: nothing at all.
            now(0, "up");
            now(1, "deleted");
            // 3: something no version of the app knows, which may be a new way of saying no.
            now(3, "stranger");
            // 4: kept from this person. 5: marked as mature today.
            now(4, "unavailable");
            now(5, "mature");
            // 6, 7: the archive's record does not say how the post was marked. Reddit returns 6, not marked.
            archive.posts.get(6).remove("over_18");
            archive.posts.get(7).remove("over_18");
            now(6, "up");
            // 8: not marked itself, in a community for adults. 9: the shell of a deleted post in such a community.
            now(8, "adult-community");
            now(9, "deleted-adult");
            // 10: on somebody's profile, not marked itself, and the profile is one for adults.
            now(10, "adult-profile");
            // 11: Reddit returns it and says nothing about its mark. The archive's word, that it
            // was not marked, may be the older one: nobody who can know has said no.
            now(11, "markless");
            // 12: the shell of a post that was deleted from somebody's profile. It does not
            // say which post it is about, and the post counts as one that nothing came back for.
            now(12, "deleted-profile");
            // Off: what is not mature for all anybody said, and Reddit was heard about.
            // On: all but what Reddit keeps back. 3 is there on the archive's word that it is not mature.
            List<MiniApp.Row> rows = app.scrollPosts(USER);
            assertEquals(shown
                    ? Arrays.asList("p0", "p1", "p2", "p3", "p5", "p6", "p7", "p8", "p9", "p10", "p11", "p12")
                    : Arrays.asList("p0", "p1", "p2", "p6", "p12"), ids(rows));
            assertEquals(row(rows, "p2").title.replace("archived 2", "archived 12"), row(rows, "p12").title);
            assertEquals("[Removed or deleted] archived 12", row(rows, "p12").title);
            // What is not mature, on the word of somebody who can know, is shown with its text.
            for (String id : shown ? new String[]{"p0", "p1", "p2", "p3", "p6", "p12"}
                    : new String[]{"p0", "p1", "p2", "p6", "p12"}) {
                assertNull(id, row(rows, id).cell("IndicatorsCell"));
                assertEquals(id, "text of " + id, row(rows, id).cell("PreviewTextCell").getString("text"));
            }
            if (!shown) continue;
            // What is mature is shown as mature: the title and the mark, and no text.
            for (String id : new String[]{"p5", "p8", "p9", "p10"}) {
                assertEquals(id, "[\"NSFW\"]",
                        row(rows, id).cell("IndicatorsCell").getJSONArray("indicators").toString());
                assertNull(id, row(rows, id).cell("PreviewTextCell"));
            }
            // What may be mature, since nobody said that it is not, is shown the same way
            // without the mark: nobody said that it is, either.
            for (String id : new String[]{"p7", "p11"}) {
                assertNull(id, row(rows, id).cell("IndicatorsCell"));
                assertNull(id, row(rows, id).cell("PreviewTextCell"));
                assertEquals(id, Arrays.asList("MetadataCell", "TitleCell", "ActionCell"), kinds(row(rows, id)));
            }
        }
    }

    @Test
    public void anAnswerOfAKindThatIsNotKnownAndNamesNoPostLeavesThePostsItDoesNotNameOpen() throws Exception {
        for (boolean shown : new boolean[]{false, true}) {
            startOver();
            NoticeTesting.listen();
            app.reddit.shape = "banner";
            app.settings.over18 = shown;
            for (int i = 0; i < 5; i++) archived(i);
            // 0: Reddit returns the post. 1: the shell of a deleted post, with the post's id.
            now(0, "up");
            now(1, "deleted");
            // 2: something no version of the app knows, of a sort that the question gets
            // nothing but the name of. It may be a new way of saying no, and about any of
            // the posts that are not named in the answer: 2, 3 or 4.
            now(2, "nameless");
            // 3: nothing at all. 4: nothing either, and the archive's record does not say how it was marked.
            archive.posts.get(4).remove("over_18");
            List<MiniApp.Row> rows = app.scrollPosts(USER);
            // Off: only what Reddit was heard about. On: also what is not mature on the archive's word.
            assertEquals(shown ? range(0, 4) : range(0, 2), ids(rows));
            assertEquals(Arrays.asList("Some archived posts are left out: Reddit did not answer."),
                    NoticeTesting.said());
            if (!shown) continue;
            // And what is said of the ones that are shown on the archive's word is the archive's word.
            assertEquals("[Deleted by author] archived 1", row(rows, "p1").title);
            assertEquals("[From the archive] archived 2", row(rows, "p2").title);
            assertEquals("[From the archive] archived 3", row(rows, "p3").title);
        }
    }

    @Test
    public void anAnswerAboutAPostThatWasNotAskedAboutLeavesThePostsItDoesNotNameOpen() throws Exception {
        for (boolean shown : new boolean[]{false, true}) {
            startOver();
            NoticeTesting.listen();
            app.reddit.shape = "banner";
            app.settings.over18 = shown;
            for (int i = 0; i < 5; i++) archived(i);
            now(0, "up");
            now(1, "deleted");
            // Where its word about post 2 would be, Reddit returns a post that nobody asked
            // about. That may be what it has to say about 2, 3 or 4 under another name.
            app.reddit.byId.put("t3_p2", FakeReddit.post("t3_elsewhere", "up"));
            // 3: nothing at all. 4: nothing either, and the archive's record does not say how it was marked.
            archive.posts.get(4).remove("over_18");
            List<MiniApp.Row> rows = app.scrollPosts(USER);
            // Off: only what Reddit was heard about. On: also what is not mature on the archive's word.
            assertEquals(shown ? range(0, 4) : range(0, 2), ids(rows));
            assertEquals(Arrays.asList("Some archived posts are left out: Reddit did not answer."),
                    NoticeTesting.said());
            if (!shown) continue;
            // What was said about the other post is not taken for a word about one of these.
            assertEquals("[From the archive] archived 2", row(rows, "p2").title);
            assertEquals("[From the archive] archived 3", row(rows, "p3").title);
        }
    }

    @Test
    public void anAnswerThatSaysTheSameAboutAPostTwiceLeavesThePostsItDoesNotNameOpen() throws Exception {
        for (boolean shown : new boolean[]{false, true}) {
            startOver();
            NoticeTesting.listen();
            app.reddit.shape = "banner";
            app.settings.over18 = shown;
            for (int i = 0; i < 5; i++) archived(i);
            now(0, "up");
            now(1, "deleted");
            // Where its word about post 2 would be, Reddit says once more what it said about
            // post 1. One of the two may stand for 2, 3 or 4.
            app.reddit.byId.put("t3_p2", FakeReddit.post("t3_p1", "deleted"));
            archive.posts.get(4).remove("over_18");
            List<MiniApp.Row> rows = app.scrollPosts(USER);
            // What was said twice, and the same both times, is taken.
            assertEquals(shown ? range(0, 4) : range(0, 2), ids(rows));
            assertEquals("[Deleted by author] archived 1", row(rows, "p1").title);
            assertEquals(Arrays.asList("Some archived posts are left out: Reddit did not answer."),
                    NoticeTesting.said());
            if (!shown) continue;
            assertEquals("[From the archive] archived 2", row(rows, "p2").title);
            assertEquals("[From the archive] archived 3", row(rows, "p3").title);
        }
    }

    @Test
    public void whereRedditSaysTwoDifferentThingsAboutAPostNothingIsKnownAboutIt() throws Exception {
        // What Reddit says second about post 1, where its word about post 2 would be.
        for (String second : new String[]{"mature", "unavailable", "deleted"}) {
            for (boolean shown : new boolean[]{false, true}) {
                startOver();
                NoticeTesting.listen();
                app.reddit.shape = "banner";
                app.settings.over18 = shown;
                for (int i = 0; i < 4; i++) archived(i);
                now(0, "up");
                now(1, "up");
                app.reddit.byId.put("t3_p2", FakeReddit.post("t3_p1", second));
                archive.posts.get(3).remove("over_18");
                List<MiniApp.Row> rows = app.scrollPosts(USER);
                String where = second + (shown ? ", shown" : ", not shown");
                // Post 1 is as good as not answered about, and so are the posts that are not named.
                assertEquals(where, shown ? range(0, 3) : range(0, 1), ids(rows));
                assertEquals(where, Arrays.asList("Some archived posts are left out: Reddit did not answer."),
                        NoticeTesting.said());
                if (shown) assertEquals(where, "[From the archive] archived 1", row(rows, "p1").title);
            }
        }
    }

    @Test
    public void theShellOfAPostDeletedFromAProfileLeavesNothingOpen() throws Exception {
        NoticeTesting.listen();
        app.reddit.shape = "banner";
        app.settings.over18 = false;
        for (int i = 0; i < 4; i++) archived(i);
        now(0, "up");
        // Two posts that were deleted from somebody's profile, and one that nothing comes back for.
        now(1, "deleted-profile");
        now(2, "deleted-profile");
        List<MiniApp.Row> rows = app.scrollPosts(USER);
        assertEquals(range(0, 4), ids(rows));
        for (int i = 1; i < 4; i++) assertEquals("[Removed or deleted] archived " + i, rows.get(i).title);
        assertEquals(Collections.emptyList(), NoticeTesting.said());
    }

    @Test
    public void anAnswerWithAPlaceForEveryPostIsNotTakenForOneThatWasCutShort() throws Exception {
        for (String gone : new String[]{"deleted-profile", "nulls"}) {
            startOver();
            NoticeTesting.listen();
            app.reddit.shape = "banner";
            app.settings.over18 = false;
            // Reddit returns the first posts and none of the later ones, which is also what
            // an answer looks like that was cut short. This one is all there: in the place
            // of each of the later posts is a shell that names no post, or nothing.
            for (int i = 0; i < 30; i++) {
                archived(i);
                if (i < 12) now(i, "up");
                else if (!gone.equals("nulls")) now(i, gone);
            }
            if (gone.equals("nulls")) app.reddit.lookups = "nulls";
            List<MiniApp.Row> rows = app.scrollPosts(USER);
            assertEquals(gone, range(0, 30), ids(rows));
            assertEquals(gone, "[Removed or deleted] archived 29", rows.get(29).title);
            assertEquals(gone, Collections.emptyList(), NoticeTesting.said());
        }
    }

    @Test
    public void whatIsKnownToBeMatureIsLeftOutForWhatItIsWhereMatureContentIsOff() throws Exception {
        for (boolean shown : new boolean[]{false, true}) {
            startOver();
            NoticeTesting.listen();
            app.settings.over18 = shown;
            app.reddit.lookups = "errors";
            List<String> evens = new ArrayList<>();
            for (int i = 0; i < 30; i += 2) {
                listed(i);
                evens.add("p" + i);
            }
            // The archive saw every one of these marked as mature.
            for (int i = 0; i < 250; i++) archived(i).put("over_18", true);
            assertEquals(evens, ids(app.scrollPosts(USER)));
            if (shown) {
                // Where mature content is shown, it is the answer that is missing: Reddit might
                // keep these from this person. That is said, and the archive is not asked on.
                assertEquals(Arrays.asList("The archived posts are left out: Reddit did not answer."),
                        NoticeTesting.said());
                assertEquals(1, archive.asked.size());
            } else {
                // Where it is off, no answer could have put them on the list. Nothing is said,
                // and the archive is asked on, as for any run of posts that are left out
                // for what they are: there may be something else further down.
                assertEquals(Collections.emptyList(), NoticeTesting.said());
                assertEquals(3, archive.asked.size());
            }
        }
    }

    @Test
    public void whenTheAnswerIsMissingOnlyFurtherDownTheArchiveTheListEndsThereAndThatIsSaid() throws Exception {
        NoticeTesting.listen();
        app.settings.over18 = false;
        // 150 posts that the archive saw marked as mature, then 20 that it did not, and
        // about those Reddit says nothing that is understood.
        for (int i = 0; i < 170; i++) {
            JSONObject post = archived(i);
            if (i < 150) post.put("over_18", true);
            else now(i, "stranger");
        }
        assertTrue(app.scrollPosts(USER).isEmpty());
        // The archive's first answer holds nothing that any answer of Reddit's could put on
        // the list, so the archive is asked on. Its second holds posts that only want
        // Reddit's answer. There it stops, and says what is missing and what can be done.
        assertEquals(Arrays.asList("The archived posts are left out: Reddit did not answer."), NoticeTesting.said());
        assertEquals(2, archive.asked.size());
        assertEquals(0, app.known.size());
    }

    @Test
    public void whereSomeAreKeptBackAndThereIsNoAnswerAboutTheRestItIsTheMissingAnswerThatIsSaid() throws Exception {
        for (boolean shown : new boolean[]{false, true}) {
            startOver();
            NoticeTesting.listen();
            app.reddit.shape = "banner";
            app.settings.over18 = shown;
            for (int i = 0; i < 6; i++) {
                // The archive's records do not say how these were marked.
                archived(i).remove("over_18");
                now(i, i % 2 == 0 ? "unavailable" : "stranger");
            }
            assertEquals(Arrays.asList("profile_no_content_banner"), ids(app.scrollPosts(USER)));
            // One line, and the one that says what can be done about it: trying again may help.
            assertEquals(Arrays.asList("The archived posts are left out: Reddit did not answer."),
                    NoticeTesting.said());
            assertEquals(0, app.known.size());
        }
    }

    @Test
    public void whereTheAppCannotBeAskedMaturePostsAreLeftOut() throws Exception {
        for (int i = 0; i < 3; i++) archived(i);
        archive.posts.get(1).put("over_18", true);
        // An app that never said where it keeps its settings.
        ViewerTesting.restore();
        assertEquals(Arrays.asList("p0", "p2"), ids(app.scrollPosts(USER)));
    }

    @Test
    public void aSettingsKeeperThatFailsCountsAsMatureContentOff() throws Exception {
        for (int i = 0; i < 3; i++) archived(i);
        archive.posts.get(1).put("over_18", true);
        ViewerTesting.restore();
        // The name the patch found is not a method of the object that reports.
        app.viewer("no_such_method");
        assertEquals(Arrays.asList("p0", "p2"), ids(app.scrollPosts(USER)));
    }

    @Test
    public void aProfileOfNothingButMaturePostsStaysAsRedditHasIt() throws Exception {
        for (int i = 0; i < 450; i++) archived(i).put("over_18", true);
        app.settings.over18 = false;
        assertTrue(app.scrollPosts(USER).isEmpty());
        // Reddit's own answer, exactly as Reddit wrote it, and nothing in its place.
        assertEquals(1, app.answers.size());
        assertEquals("{ \"data\" : {\"profileFeed\":{\"__typename\":\"SDProfileFeed\",\"elements\":{"
                + "\"pageInfo\":{\"__typename\":\"PageInfo\",\"hasNextPage\":false,\"endCursor\":null},"
                + "\"futureField\":1.50e2,\"edges\":[]}}} }", app.answers.get(0));
        // Asked once and three times more, then left alone, as for posts that Reddit keeps back.
        assertEquals(4, archive.asked.size());
        assertEquals(0, app.known.size());
    }

    @Test
    public void underRedditsLineAboutHiddenPostsMatureOnesAreNotPutEither() throws Exception {
        app.reddit.shape = "banner";
        for (int i = 0; i < 30; i++) archived(i).put("over_18", true);
        app.settings.over18 = false;
        // Reddit's line stays, since there is nothing to show in its place.
        assertEquals(Arrays.asList("profile_no_content_banner"), ids(app.scrollPosts(USER)));
        assertTrue(app.answers.get(0).contains(FakeReddit.banner("POST_VISITOR_FILTERED")));
        assertEquals(0, app.known.size());
    }

    @Test
    public void belowALongRunOfMaturePostsTheOthersAreStillFound() throws Exception {
        // 150 mature posts, then 20 that are not: more than one answer of the archive deep.
        for (int i = 0; i < 170; i++) {
            JSONObject post = archived(i);
            if (i < 150) post.put("over_18", true);
        }
        app.settings.over18 = false;
        assertEquals(range(150, 170), ids(app.scrollPosts(USER)));
    }

    @Test
    public void theSiteNextToALinkIsThePlaceTheLinkLeadsTo() throws Exception {
        archived(0).put("is_self", false).put("selftext", "").put("url", "https://www.evil.example/login?next=1")
                .put("domain", "trusted.example");
        archived(1).put("is_self", false).put("selftext", "").put("url", "https://trusted.example@evil.example/")
                .put("domain", "trusted.example");
        List<MiniApp.Row> rows = app.scrollPosts(USER);
        for (int i = 0; i < 2; i++) assertEquals("evil.example", rows.get(i).cell("LinkCell").getString("domain"));
        // And the community a post is filed under is one line of plain text, whatever is stored.
        archived(2).put("subreddit_name_prefixed", "r/te\nst&amp;");
        assertEquals("r/te st&", row(app.scrollPosts(USER), "p2").cell("MetadataCell").getString("detailsString"));
    }

    @Test
    public void whatKindOfPostDecidesWhatIsUnderTheTitle() throws Exception {
        String preview = "https://preview.redd.it/pic.jpg?width=%d&amp;format=pjpg&amp;auto=webp&amp;s=abc";
        JSONArray sizes = new JSONArray();
        for (int width : new int[]{108, 640, 1080}) {
            sizes.put(new JSONObject().put("url", String.format(preview, width)).put("width", width)
                    .put("height", width / 2));
        }
        JSONObject images = new JSONObject().put("images", new JSONArray().put(new JSONObject()
                .put("source", new JSONObject().put("url", String.format(preview, 4000)).put("width", 4000)
                        .put("height", 2000))
                .put("resolutions", sizes)));
        // 0: one picture.
        archived(0).put("is_self", false).put("selftext", "").put("url", "https://i.redd.it/pic.jpg")
                .put("domain", "i.redd.it").put("post_hint", "image").put("preview", images);
        // 1: the same, marked as mature. 2: the same, marked as a spoiler.
        archived(1).put("is_self", false).put("selftext", "").put("url", "https://i.redd.it/pic.jpg")
                .put("domain", "i.redd.it").put("post_hint", "image").put("preview", images).put("over_18", true);
        archived(2).put("is_self", false).put("selftext", "").put("url", "https://i.redd.it/pic.jpg")
                .put("domain", "i.redd.it").put("post_hint", "image").put("preview", images).put("spoiler", true);
        // 3: text, marked as mature. 4: text, marked as a spoiler.
        archived(3).put("over_18", true);
        archived(4).put("spoiler", true).put("over_18", true);
        // 5: a link whose pictures are on someone else's server.
        archived(5).put("is_self", false).put("selftext", "").put("url", "http://example.com/page")
                .put("domain", JSONObject.NULL).put("thumbnail", "https://example.com/t.jpg")
                .put("thumbnail_width", 140).put("thumbnail_height", 78)
                .put("preview", new JSONObject().put("images", new JSONArray().put(new JSONObject()
                        .put("source", new JSONObject().put("url", "https://evil.example/x.jpg?redd.it")
                                .put("width", 600).put("height", 300)))));
        // 6: a post that passes on another post. 7: a video. 8: not a web address at all.
        archived(6).put("is_self", false).put("selftext", "").put("url", "/r/other/comments/abc1/a_title/")
                .put("domain", "self.other");
        archived(7).put("is_self", false).put("selftext", "").put("url", "https://v.redd.it/xyz").put("is_video", true)
                .put("domain", "v.redd.it").put("post_hint", "hosted:video").put("preview", images);
        archived(8).put("is_self", false).put("selftext", "").put("url", "javascript:alert(1)");
        // 9: text that Reddit had replaced before the archive saw it. 10: text with markup. 11: no text.
        archived(9).put("selftext", "[removed]");
        archived(10).put("selftext", "**Bold** and a [link](https://example.com) &amp; more\n\n> quoted");
        archived(11).put("selftext", "");

        List<MiniApp.Row> rows = app.scrollPosts(USER);
        assertEquals(range(0, 12), ids(rows));

        assertEquals(Arrays.asList("MetadataCell", "TitleCell", "ImageCell", "ActionCell"), kinds(rows.get(0)));
        JSONObject media = rows.get(0).cell("ImageCell").getJSONObject("media");
        // The widest ready-made size that a phone can use, with the address as a browser would write it.
        assertEquals("https://preview.redd.it/pic.jpg?width=1080&format=pjpg&auto=webp&s=abc", media.getString("path"));
        assertEquals(1080, media.getJSONObject("size").getInt("width"));
        assertEquals(540, media.getJSONObject("size").getInt("height"));
        assertEquals("CellMediaSource", media.getString("__typename"));

        // Marked posts: the mark, the title, and where it leads. No picture, no text.
        for (int i = 1; i <= 2; i++) {
            assertEquals(Arrays.asList("MetadataCell", "TitleCell", "IndicatorsCell", "LinkCell", "ActionCell"),
                    kinds(rows.get(i)));
            assertTrue(rows.get(i).cell("LinkCell").isNull("media"));
        }
        assertEquals("[\"NSFW\"]", rows.get(1).cell("IndicatorsCell").getJSONArray("indicators").toString());
        assertEquals("[\"SPOILER\"]", rows.get(2).cell("IndicatorsCell").getJSONArray("indicators").toString());
        assertFalse(rows.get(1).cell("IndicatorsCell").getBoolean("isShowDevPlatformPrivacyLink"));
        assertEquals(Arrays.asList("MetadataCell", "TitleCell", "IndicatorsCell", "ActionCell"), kinds(rows.get(3)));
        assertEquals("[\"NSFW\",\"SPOILER\"]", rows.get(4).cell("IndicatorsCell").getJSONArray("indicators").toString());
        assertNull(rows.get(4).cell("PreviewTextCell"));

        JSONObject foreign = rows.get(5).cell("LinkCell");
        assertTrue(foreign.isNull("media"));
        assertEquals("http://example.com/page", foreign.getString("path"));
        assertEquals("example.com", foreign.getString("domain"));

        assertEquals("https://www.reddit.com/r/other/comments/abc1/a_title/",
                rows.get(6).cell("LinkCell").getString("path"));
        JSONObject video = rows.get(7).cell("LinkCell");
        assertEquals("https://v.redd.it/xyz", video.getString("path"));
        assertNotNull(video.getJSONObject("media"));
        assertEquals(Arrays.asList("MetadataCell", "TitleCell", "ActionCell"), kinds(rows.get(8)));
        assertEquals(Arrays.asList("MetadataCell", "TitleCell", "ActionCell"), kinds(rows.get(9)));
        assertEquals("Bold and a link & more quoted", rows.get(10).preview);
        assertFalse(rows.get(10).cell("PreviewTextCell").getBoolean("isRead"));
        assertEquals(Arrays.asList("MetadataCell", "TitleCell", "ActionCell"), kinds(rows.get(11)));

        // No address anywhere in the page that is not Reddit's own or the link of the post itself.
        String page = app.answers.get(0);
        assertFalse(page.contains("evil.example"));
        assertFalse(page.contains("https://example.com/t.jpg"));
        assertFalse(page.contains("javascript:"));
    }

    @Test
    public void countsThatTheAppCannotReadAreCut() throws Exception {
        archived(0).put("score", 3_000_000_000L).put("num_comments", 5_000_000_000L);
        archived(1).put("score", -3_000_000_000L).put("num_comments", -4);
        archived(2).put("score", "many").put("num_comments", JSONObject.NULL);
        List<MiniApp.Row> rows = app.scrollPosts(USER);
        assertEquals(Integer.MAX_VALUE, rows.get(0).cell("ActionCell").getLong("score"));
        assertEquals(Integer.MAX_VALUE, rows.get(0).cell("ActionCell").getLong("commentCount"));
        assertEquals(Integer.MIN_VALUE, rows.get(1).cell("ActionCell").getLong("score"));
        assertEquals(0, rows.get(1).cell("ActionCell").getLong("commentCount"));
        assertEquals(0, rows.get(2).cell("ActionCell").getLong("score"));
        assertEquals(0, rows.get(2).cell("ActionCell").getLong("commentCount"));
    }

    @Test
    public void theAppSaysWhenAProfileIsThePersonsOwn() throws Exception {
        // Signed in under a name that is not among the accounts Android has.
        OwnTesting.signedIn();
        app.viewer = USER;
        for (int i = 0; i < 3; i++) listed(i);
        for (int i = 0; i < 5; i++) archived(i);
        assertEquals(range(0, 3), ids(app.scrollPosts(USER)));
        assertEquals(0, archive.asked.size());
        assertEquals(0, lookups().size());
        // The request for the comments of a profile does not say whose it is. What the
        // request for the posts said is remembered.
        archive.comment("c1", timeOf(1), USER, "a comment");
        assertEquals(0, app.scroll(USER).size());
        assertEquals(0, archive.asked.size());
        // Somebody else's profile is looked up as ever.
        archive.post("q1", timeOf(1), "Somebody_Else", "a post");
        assertNotNull(row(app.scrollPosts("Somebody_Else"), "q1"));
        assertEquals(1, archive.asked.size());
    }

    @Test
    public void redditIsAskedAboutThePostsTheWayTheAppAsks() throws Exception {
        app.reddit.shape = "banner";
        for (int i = 0; i < 80; i++) {
            archived(i);
            now(i, "up");
        }
        assertEquals(80, app.scrollPosts(USER).size());
        List<JSONObject> lookups = lookups();
        // Thirty-five at a time, which is how many the app itself asks about at once.
        // The questions of a page go out together, so they arrive in any order.
        assertEquals(3, lookups.size());
        List<Integer> sizes = new ArrayList<>();
        Set<String> asked = new HashSet<>();
        for (JSONObject lookup : lookups) {
            JSONObject variables = lookup.getJSONObject("variables");
            JSONArray ids = variables.getJSONArray("ids");
            sizes.add(ids.length());
            for (int i = 0; i < ids.length(); i++) assertTrue(asked.add(ids.getString(i)));
            assertTrue(variables.getBoolean("includeDeletedPosts"));
            assertTrue(variables.getBoolean("includeUnavailablePostReason"));
            // The community: whether it is one for adults.
            assertTrue(variables.getBoolean("includeSubredditInPosts"));
            assertEquals(1, lookup.getJSONObject("extensions").getJSONObject("persistedQuery").getInt("version"));
        }
        Collections.sort(sizes);
        assertEquals(Arrays.asList(10, 35, 35), sizes);
        // Every post is asked about, once.
        for (int i = 0; i < 80; i++) assertTrue(asked.contains("t3_p" + i));
        // Sent the way the app sends everything: signed in by the app's own code, named in the headers.
        int seen = 0;
        for (int i = 0; i < app.reddit.bodies.size(); i++) {
            Headers headers = app.reddit.headers.get(i);
            assertEquals("Bearer app-token", headers.get("Authorization"));
            if (!FakeReddit.POSTS_BY_IDS.equals(headers.get("X-APOLLO-OPERATION-ID"))) continue;
            seen++;
            assertEquals("PostsByIds", headers.get("X-APOLLO-OPERATION-NAME"));
            assertEquals("{\"name\":\"PostsByIds\"}", headers.get("__REQUEST_TAG_OperationNameRequestTag"));
            assertEquals("PostsByIds", headers.get("__REQUEST_TAG_TimingMetricsOperationName"));
        }
        assertEquals(3, seen);
        // The archive is told the name, and nothing about who asks.
        for (Headers headers : archive.headers) {
            assertNull(headers.get("Authorization"));
            assertNull(headers.get("Cookie"));
        }
    }

    @Test
    public void questionsThatRedditTurnsDownCostOnlyTheWordsAndStopSoon() throws Exception {
        for (String mode : new String[]{"errors", "down", "no-list"}) {
            startOver();
            app.reddit.shape = "banner";
            app.reddit.lookups = mode;
            for (int i = 0; i < 450; i++) archived(i);
            List<MiniApp.Row> rows = app.scrollPosts(USER);
            assertEquals(mode, range(0, 450), ids(rows));
            for (MiniApp.Row row : rows) assertTrue(row.title, row.title.startsWith("[From the archive] archived "));
            // Five pages. After three refusals in a row Reddit is not asked again for a while.
            assertEquals(mode, 5, archive.asked.size());
            assertEquals(mode, 3, lookups().size());
        }
    }

    @Test
    public void anAnswerThatLooksCutShortSaysNothingAboutTheRest() throws Exception {
        app.reddit.shape = "banner";
        app.reddit.lookups = "first10";
        for (int i = 0; i < 30; i++) {
            archived(i);
            now(i, "up");
        }
        List<MiniApp.Row> rows = app.scrollPosts(USER);
        for (int i = 0; i < 30; i++) {
            assertEquals((i < 10 ? "[Not shown on profile]" : "[From the archive]") + " archived " + i,
                    rows.get(i).title);
        }
    }

    @Test
    public void textFromTheArchiveCannotBreakTheAnswer() throws Exception {
        String nasty = "quote \" backslash \\ newline \n tab \t emoji 😀 lone \uD83D end </script> \u0000\u0007 x\u007f  ";
        archived(0).put("title", nasty).put("selftext", nasty).put("subreddit_name_prefixed", "r/te\"st")
                .put("author", USER).put("domain", nasty);
        archived(1).put("title", JSONObject.NULL);
        archived(2).put("title", "  ");
        List<MiniApp.Row> rows = app.scrollPosts(USER);
        new JSONObject(app.answers.get(0));
        assertEquals(3, rows.size());
        assertTrue(rows.get(0).title, rows.get(0).title.contains("] quote \" backslash \\ newline tab emoji 😀"));
        assertTrue(rows.get(0).title, rows.get(0).title.endsWith(" end </script> x"));
        assertTrue(rows.get(1).title.endsWith("] (no title)"));
        assertTrue(rows.get(2).title.endsWith("] (no title)"));
    }

    @Test
    public void whatTheAppCouldNotShowIsKeptOut() throws Exception {
        archived(0);
        archive.posts.add(new JSONObject().put("author", USER).put("created_utc", timeOf(1)).put("title", "no id"));
        archive.posts.add(new JSONObject().put("author", USER).put("id", "../../x").put("created_utc", timeOf(2))
                .put("title", "bad id"));
        archive.posts.add(new JSONObject().put("author", USER).put("id", "p3").put("title", "no time"));
        archive.posts.add(new JSONObject().put("author", USER).put("id", "P4").put("created_utc", timeOf(4))
                .put("title", "an id the app would refuse"));
        archive.posts.add(new JSONObject().put("author", USER).put("id", "t3_\"},{\"x\":\"").put("created_utc", timeOf(5))
                .put("title", "an id that tries to be more"));
        // What somebody else wrote does not belong on this profile, whatever the archive says.
        archive.anyAuthor = true;
        archived(6).put("author", "Somebody_Else");
        archived(7).put("author", "[deleted]");
        archived(8).put("author", USER.toUpperCase(java.util.Locale.ROOT));
        List<MiniApp.Row> rows = app.scrollPosts(USER);
        assertEquals(Arrays.asList("p0", "p8"), ids(rows));
    }

    @Test
    public void redditsErrorsArePassedOn() throws Exception {
        archived(0);
        app.reddit.status = 500;
        app.reddit.canned = "upstream error";
        try (Response response = app.client.newCall(app.request("SubmittedPostsFeedSdui",
                app.postsVariables(USER, null))).execute()) {
            assertEquals(500, response.code());
            assertEquals("upstream error", response.body().string());
        }
        app.reddit.status = 200;
        for (String answer : new String[]{
                "{\"errors\":[{\"message\":\"nope\"}],\"data\":null}",
                "{\"data\":{\"profileFeed\":null},\"errors\":[{\"message\":\"partly\"}]}",
                "{\"data\":{\"profileFeed\":{\"__typename\":\"SomethingElse\",\"elements\":null}}}",
                "{\"data\":{\"profileFeed\":{\"__typename\":\"SDProfileFeed\"}}}",
                "{\"data\":{\"profileFeed\":{\"__typename\":\"SDProfileFeed\",\"elements\":7}}}",
                "<html>not json at all"}) {
            app.reddit.canned = answer;
            try (Response response = app.client.newCall(app.request("SubmittedPostsFeedSdui",
                    app.postsVariables(USER, null))).execute()) {
                assertEquals(answer, response.body().string());
            }
        }
        // A feed without a list is an empty list, and takes the archive's rows.
        app.reddit.canned = "{\"data\":{\"profileFeed\":{\"__typename\":\"SDProfileFeed\",\"elements\":null}}}";
        try (Response response = app.client.newCall(app.request("SubmittedPostsFeedSdui",
                app.postsVariables(USER, null))).execute()) {
            assertEquals(1, FakeReddit.edgesOf(response.body().string()).length());
        }
    }

    /**
     * Writes answers of every kind the patch produces for the Posts tab to
     * build/archive-samples, so that they can be given to the Reddit app's own parser
     * (see docs/MAINTENANCE.md). Here it is only made sure that they are JSON.
     */
    @Test
    public void samplesForTheRealParser() throws Exception {
        // Reddit's rows and the archive's on one page, with more to come.
        for (int i = 0; i < 130; i++) {
            if (i % 3 != 0) listed(i);
            archived(i);
        }
        now(0, "up");
        now(3, "moderator");
        now(6, "deleted");
        archive.posts.get(9).put("is_self", false).put("selftext", "").put("url", "https://example.com/a?b=1&amp;c=2")
                .put("domain", "example.com").put("thumbnail", "https://b.thumbs.redditmedia.com/abc.jpg")
                .put("thumbnail_width", 140).put("thumbnail_height", 78).put("over_18", true).put("spoiler", true);
        archive.posts.get(12).put("is_self", false).put("selftext", "").put("url", "https://i.redd.it/pic.jpg")
                .put("domain", "i.redd.it").put("post_hint", "image").put("score", -12.0)
                .put("preview", new JSONObject().put("images", new JSONArray().put(new JSONObject()
                        .put("source", new JSONObject().put("url", "https://preview.redd.it/pic.jpg?width=640&amp;s=1")
                                .put("width", 640).put("height", 480)))));
        archive.posts.get(15).put("title", "quote \" backslash \\ newline \n emoji \uD83D\uDE00 &amp; &lt;b&gt;")
                .put("subreddit", "u_" + USER).put("subreddit_name_prefixed", "u/" + USER)
                .put("score", 3_000_000_000L);
        archive.posts.get(18).put("is_self", false).put("selftext", "").put("url", "https://example.org/no-picture")
                .put("domain", "example.org");
        app.scrollPosts(USER);
        MiniApp.sample("posts-mixed-first-page.json", app.answers.get(0));
        MiniApp.sample("posts-mixed-last-page.json", app.answers.get(app.answers.size() - 1));

        // The line about hidden posts in Reddit's answer, and pages that Reddit is not asked for.
        startOver();
        app.reddit.shape = "banner";
        for (int i = 0; i < 230; i++) archived(i);
        app.scrollPosts(USER);
        MiniApp.sample("posts-hidden-first-page.json", app.answers.get(0));
        MiniApp.sample("posts-hidden-archive-only-page.json", app.answers.get(1));
        MiniApp.sample("posts-hidden-last-page.json", app.answers.get(2));

        // No feed at all in Reddit's answer.
        startOver();
        app.reddit.shape = "null";
        for (int i = 0; i < 3; i++) archived(i);
        app.scrollPosts(USER);
        MiniApp.sample("posts-no-feed.json", app.answers.get(0));

        // The end of a list after a cursor that cannot be read.
        app.postsPage(USER, "pa1:???", new ArrayList<MiniApp.Row>(), new HashSet<String>());
        MiniApp.sample("posts-end.json", app.answers.get(app.answers.size() - 1));
    }
}
