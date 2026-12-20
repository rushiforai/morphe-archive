package app.variablenine.archive.net;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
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
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import app.variablenine.archive.core.FeaturesTesting;
import app.variablenine.archive.core.NoticeTesting;
import app.variablenine.archive.core.OwnTesting;
import app.variablenine.archive.core.SortMenuTesting;
import app.variablenine.archive.core.Switches.Switch;
import app.variablenine.archive.core.SwitchesTesting;
import app.variablenine.archive.core.ViewerTesting;
import app.variablenine.archive.shift.ShiftTesting;
import okhttp3.Response;

/**
 * The list of a community sorted by time, the whole way: the app's request goes in at
 * the top of a real OkHttp client, a stand-in for Reddit answers at the bottom, a
 * stand-in for the archive answers over a real socket.
 */
public class CommunityTest {

    private static final String NAME = "test";

    private FakeArchive archive;
    private MiniApp app;

    @Before
    public void setUp() throws Exception {
        archive = new FakeArchive();
        ShiftTesting.pointAt(archive.base());
        Profile.reset();
        Hydration.reset();
        SortMenuTesting.restore();
        app = new MiniApp();
    }

    @After
    public void tearDown() {
        SwitchesTesting.restore();
        ShiftTesting.restore();
        OwnTesting.restore();
        ViewerTesting.restore();
        NoticeTesting.restore();
        FeaturesTesting.restore();
        SortMenuTesting.restore();
        archive.close();
    }

    /** Posts p0 (newest) to p(n-1), one an hour. */
    private static long timeOf(int i) {
        return 1_800_000_000L - 3_600L * i;
    }

    /** A post that Reddit lists. The archive has it as well, as it has nearly everything. */
    private void listed(int i) throws Exception {
        app.reddit.posts.add(new FakeReddit.Post("p" + i, timeOf(i), "live " + i));
        archived(i);
    }

    private JSONObject archived(int i) throws Exception {
        return archive.post("p" + i, timeOf(i), "Author_" + i, "archived " + i);
    }

    /** A post that only the archive has, and what Reddit says about it when asked for it by its id. */
    private JSONObject gone(int i, String state) throws Exception {
        app.reddit.byId.put("t3_p" + i, FakeReddit.post("t3_p" + i, state));
        return archived(i);
    }

    private static List<String> ids(List<MiniApp.Row> rows) {
        List<String> out = new ArrayList<>();
        for (MiniApp.Row row : rows) out.add(row.id);
        return out;
    }

    private static MiniApp.Row row(List<MiniApp.Row> rows, String id) {
        for (MiniApp.Row row : rows) if (row.id.equals(id)) return row;
        throw new AssertionError("no row " + id + " in " + rows);
    }

    private String firstPage() throws Exception {
        try (Response response = app.client.newCall(app.request("SubredditFeedSdui",
                app.communityVariables(NAME, null))).execute()) {
            return response.body().string();
        }
    }

    private static void eventually(String what, Callable<Boolean> done) throws Exception {
        long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (!done.call()) {
            if (System.nanoTime() - until > 0) throw new AssertionError("never happened: " + what);
            Thread.sleep(10);
        }
    }

    @Test
    public void whatIsGoneStandsWhereItStoodAmongThePostsRedditLists() throws Exception {
        listed(0);
        gone(1, "moderator");
        listed(2);
        gone(3, "deleted");
        listed(4);
        NoticeTesting.listen();
        List<MiniApp.Row> rows = app.scrollCommunity(NAME);
        assertEquals(Arrays.asList("p0", "p1", "p2", "p3", "p4"), ids(rows));
        assertEquals(Collections.emptyList(), NoticeTesting.said());

        MiniApp.Row removed = row(rows, "p1");
        assertEquals("[Removed by moderators] archived 1", removed.title);
        JSONObject metadata = removed.cell("MetadataCell");
        assertEquals("[\"REMOVED\"]", metadata.getJSONArray("statusIndicators").toString());
        // In the list of a community the line of a row names who posted it. The app takes
        // the row for a person's where that line and the author's name are the same.
        assertEquals("u/Author_1", metadata.getString("authorName"));
        assertEquals("u/Author_1", metadata.getString("detailsString"));
        assertEquals(timeOf(1), removed.created);

        MiniApp.Row deleted = row(rows, "p3");
        assertEquals("[Deleted by author] archived 3", deleted.title);
        assertEquals("[]", deleted.cell("MetadataCell").getJSONArray("statusIndicators").toString());

        // One question to the archive, for the posts of the community.
        assertEquals(1, archive.asked.size());
        assertEquals("/api/posts/search", archive.asked.get(0).encodedPath());
        assertEquals(NAME, archive.asked.get(0).queryParameter("subreddit"));
        assertNull(archive.asked.get(0).queryParameter("author"));
        // Reddit's own rows are the ones it sent.
        assertEquals("live 0", row(rows, "p0").title);
        // What the app is told about how many rows Reddit sent stays.
        assertTrue(app.answers.get(0), app.answers.get(0).contains("\"dist\":3"));
        MiniApp.sample("community-new.json", app.answers.get(0));
    }

    @Test
    public void aPostThatRedditStillHasIsNotAdded() throws Exception {
        listed(0);
        // Up, and not on the list: its author is blocked, say, or the list is a moment old.
        gone(1, "up");
        gone(2, "moderator");
        listed(3);
        NoticeTesting.listen();
        assertEquals(Arrays.asList("p0", "p2", "p3"), ids(app.scrollCommunity(NAME)));
        assertEquals(Collections.emptyList(), NoticeTesting.said());
    }

    @Test
    public void withoutRedditsWordAboutAPostItIsNotAdded() throws Exception {
        listed(0);
        gone(1, "moderator");
        listed(2);
        app.reddit.lookups = "down";
        NoticeTesting.listen();
        assertEquals(Arrays.asList("p0", "p2"), ids(app.scrollCommunity(NAME)));
        assertEquals(Arrays.asList("The archived posts are left out: Reddit did not answer."), NoticeTesting.said());
    }

    @Test
    public void aPostRedditReturnsNothingForIsGone() throws Exception {
        listed(0);
        // The archive has it, and Reddit has no word for it at all.
        archived(1);
        listed(2);
        List<MiniApp.Row> rows = app.scrollCommunity(NAME);
        assertEquals(Arrays.asList("p0", "p1", "p2"), ids(rows));
        assertEquals("[Removed or deleted] archived 1", row(rows, "p1").title);
    }

    @Test
    public void aListInAnotherOrderIsLeftAlone() throws Exception {
        listed(0);
        gone(1, "moderator");
        listed(2);
        for (String sort : new String[]{"HOT", "TOP", "BEST", "RISING", "CONTROVERSIAL"}) {
            app.sort = sort;
            assertEquals(sort, Arrays.asList("p0", "p2"), ids(app.scrollCommunity(NAME)));
        }
        assertEquals(0, archive.asked.size());
    }

    @Test
    public void aListNarrowedDownIsLeftAlone() throws Exception {
        listed(0);
        gone(1, "moderator");
        listed(2);
        JSONObject variables = app.communityVariables(NAME, null);
        // One of a community's channels.
        variables.getJSONObject("feedContextInput").put("feedFilters",
                new JSONObject().put("subredditFilterList", new JSONArray().put("channel-1")));
        try (Response response = app.client.newCall(app.request("SubredditFeedSdui", variables)).execute()) {
            assertFalse(response.body().string().contains("t3_p1"));
        }
        assertEquals(0, archive.asked.size());
        // Filters that filter nothing are none.
        variables.getJSONObject("feedContextInput").put("feedFilters",
                new JSONObject().put("flairAllowList", new JSONArray()).put("sentimentType", JSONObject.NULL));
        try (Response response = app.client.newCall(app.request("SubredditFeedSdui", variables)).execute()) {
            assertTrue(response.body().string().contains("t3_p1"));
        }
    }

    @Test
    public void withoutThePatchNothingIsAsked() throws Exception {
        listed(0);
        gone(1, "moderator");
        listed(2);
        FeaturesTesting.applied(true, true, false);
        String reddits = "{ \"data\" : {\"subredditV3\":{\"elements\":{\"dist\":2,";
        assertTrue(firstPage().startsWith(reddits));
        assertEquals(0, archive.asked.size());
    }

    @Test
    public void aNameThatIsNoCommunitysIsLeftAlone() throws Exception {
        listed(0);
        for (String name : new String[]{"u_someone", "a", "with-dash", "with space", ""}) {
            try (Response response = app.client.newCall(app.request("SubredditFeedSdui",
                    app.communityVariables(name, null))).execute()) {
                assertTrue(name, response.body().string().contains("t3_p0"));
            }
        }
        assertEquals(0, archive.asked.size());
    }

    @Test
    public void aCommunityThatIsNotThereStaysThatWay() throws Exception {
        gone(1, "moderator");
        app.reddit.shape = "null";
        assertEquals("{\"data\":{\"subredditV3\":null}}", firstPage());
    }

    @Test
    public void whatTheArchiveHasOfOtherCommunitiesIsNotAdded() throws Exception {
        listed(0);
        gone(1, "moderator").put("subreddit", "elsewhere");
        listed(2);
        // An archive that answers with more than it was asked for.
        archive.anyAuthor = true;
        assertEquals(Arrays.asList("p0", "p2"), ids(app.scrollCommunity(NAME)));
    }

    @Test
    public void theListGoesOnPageAfterPageWithoutShowingAPostTwice() throws Exception {
        app.reddit.pageSize = 3;
        List<String> expected = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            if (i % 3 == 1) gone(i, "moderator");
            else listed(i);
            expected.add("p" + i);
        }
        assertEquals(expected, ids(app.scrollCommunity(NAME)));
        // Reddit was asked for each of its pages with its own cursors.
        List<String> afters = new ArrayList<>();
        for (JSONObject body : app.reddit.requests("SubredditFeedSdui")) {
            afters.add(body.getJSONObject("variables").optString("after", "-"));
        }
        for (String after : afters) assertTrue(after, after.equals("-") || after.matches("r\\d+"));
    }

    @Test
    public void whoIsShownNoMatureContentGetsNoneAdded() throws Exception {
        listed(0);
        gone(1, "moderator").put("over_18", true);
        gone(2, "moderator");
        // Removed, and in a community that is for adults.
        app.reddit.byId.put("t3_p3", FakeReddit.post("t3_p3", "moderator").replace("\"isNsfw\":false}", "\"isNsfw\":true}"));
        archived(3);
        listed(4);
        app.settings.over18 = false;
        assertEquals(Arrays.asList("p0", "p2", "p4"), ids(app.scrollCommunity(NAME)));
        app.settings.over18 = true;
        Profile.reset();
        assertEquals(Arrays.asList("p0", "p1", "p2", "p3", "p4"), ids(app.scrollCommunity(NAME)));
    }

    @Test
    public void aPostRedditKeepsFromThePersonIsNotAdded() throws Exception {
        listed(0);
        gone(1, "unavailable");
        listed(2);
        NoticeTesting.listen();
        assertEquals(Arrays.asList("p0", "p2"), ids(app.scrollCommunity(NAME)));
        assertEquals(Arrays.asList("Reddit keeps some archived posts from your account."), NoticeTesting.said());
    }

    @Test
    public void anArchiveThatTakesItsTimeDoesNotHoldTheListUpForLong() throws Exception {
        listed(0);
        gone(1, "moderator");
        listed(2);
        Profile.communityNs = TimeUnit.MILLISECONDS.toNanos(200);
        // A profile would wait far longer than this test may take.
        Profile.archiveNs = TimeUnit.SECONDS.toNanos(60);
        Profile.aloneNs = TimeUnit.SECONDS.toNanos(60);
        archive.hold();
        NoticeTesting.listen();
        String first = firstPage();
        assertFalse(first.contains("t3_p1"));
        assertTrue(first.contains("t3_p0") && first.contains("t3_p2"));
        assertEquals(Arrays.asList("Arctic Shift has not answered yet. A message follows."), NoticeTesting.said());
        archive.release();
        eventually("the answer is announced", () -> NoticeTesting.said().size() == 2);
        assertEquals("Arctic Shift answered. Refresh r/" + NAME + ".", NoticeTesting.said().get(1));
        // Pulled down: the answer is there, and the archive is not asked a second time.
        assertEquals(Arrays.asList("p0", "p1", "p2"), ids(app.scrollCommunity(NAME)));
        assertEquals(1, archive.asked.size());
    }

    @Test
    public void aRowThatWasAddedIsOneTheAppFindsWhenItAsksForIt() throws Exception {
        listed(0);
        gone(1, "moderator");
        gone(2, "deleted");
        listed(3);
        List<MiniApp.Row> rows = app.scrollCommunity(NAME);
        assertEquals(Arrays.asList("p0", "p1", "p2", "p3"), ids(rows));
        // The app asks about every post of a page, and throws the answer away if it has a gap.
        assertEquals(0, app.thrownAway);
        assertTrue(app.known.contains("p1"));
        // A removed post is still a post to Reddit: its menu and its share button work.
        assertFalse(row(rows, "p1").cell("MetadataCell").getBoolean("isOverflowButtonHidden"));
        // A deleted one is not.
        assertTrue(row(rows, "p2").cell("MetadataCell").getBoolean("isOverflowButtonHidden"));
    }

    // The entry "Removed" of the sort menu: the same list with nothing of Reddit's own in it.

    private static final String GONE_ONLY = "Only removed posts of r/" + NAME + ".";

    @Test
    public void theEntryRemovedShowsNothingButWhatIsGone() throws Exception {
        listed(0);
        gone(1, "moderator");
        listed(2);
        gone(3, "deleted");
        listed(4);
        SortMenuTesting.chooseRemoved();
        NoticeTesting.listen();
        List<MiniApp.Row> rows = app.scrollCommunity(NAME);
        assertEquals(Arrays.asList("p1", "p3"), ids(rows));
        assertEquals("[Removed by moderators] archived 1", row(rows, "p1").title);
        assertEquals("[Deleted by author] archived 3", row(rows, "p3").title);
        // The app's sort bar goes on saying New, so the list says what it is.
        assertEquals(Arrays.asList(GONE_ONLY), NoticeTesting.said());
        // Reddit was asked for the list as the app asked for it, once: that is what says
        // that there is such a community and that this person may read it.
        List<JSONObject> asked = app.reddit.requests("SubredditFeedSdui");
        assertEquals(1, asked.size());
        assertEquals("NEW", asked.get(0).getJSONObject("variables").getString("sort"));
        MiniApp.sample("community-removed.json", app.answers.get(0));

        // Pulled down, it is the same list. Another choice in the menu ends it.
        assertEquals(Arrays.asList("p1", "p3"), ids(app.scrollCommunity(NAME)));
        SortMenuTesting.choose("new");
        assertEquals(Arrays.asList("p0", "p1", "p2", "p3", "p4"), ids(app.scrollCommunity(NAME)));
        assertEquals(Arrays.asList("p0", "p1", "p2", "p3", "p4"), ids(app.scrollCommunity(NAME)));
    }

    @Test
    public void removedGoesOnPastTheEndOfRedditsList() throws Exception {
        // Reddit's list is three pages long. What is gone is found all the way down.
        app.reddit.pageSize = 3;
        List<String> expected = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            if (i % 4 == 1) {
                gone(i, "moderator");
                expected.add("p" + i);
            } else {
                listed(i);
            }
        }
        SortMenuTesting.chooseRemoved();
        assertEquals(expected, ids(app.scrollCommunity(NAME)));
        // Reddit's list was asked for once, at the top, and never for a second page.
        assertEquals(1, app.reddit.requests("SubredditFeedSdui").size());
    }

    @Test
    public void removedInAnotherOrderIsThatOrder() throws Exception {
        listed(0);
        gone(1, "moderator");
        listed(2);
        // Chosen, and the list that is loaded next is sorted another way: it is Reddit's.
        SortMenuTesting.chooseRemoved();
        app.sort = "HOT";
        assertEquals(Arrays.asList("p0", "p2"), ids(app.scrollCommunity(NAME)));
        assertEquals(0, archive.asked.size());
        app.sort = "NEW";
        assertEquals(Arrays.asList("p0", "p1", "p2"), ids(app.scrollCommunity(NAME)));
    }

    @Test
    public void removedOfACommunityThatIsNotThereShowsNothing() throws Exception {
        gone(1, "moderator");
        app.reddit.shape = "null";
        SortMenuTesting.chooseRemoved();
        String answer = firstPage();
        assertEquals(new JSONObject("{\"data\":{\"subredditV3\":null}}").toString(), new JSONObject(answer).toString());
    }

    @Test
    public void removedWithNothingGoneIsAnEmptyListThatSaysSo() throws Exception {
        listed(0);
        listed(1);
        // Reddit still has it and does not list it. That is not what was asked for.
        gone(2, "up");
        SortMenuTesting.chooseRemoved();
        NoticeTesting.listen();
        assertEquals(Collections.emptyList(), ids(app.scrollCommunity(NAME)));
        assertEquals(Arrays.asList("No removed posts found for r/" + NAME + "."), NoticeTesting.said());
    }

    @Test
    public void removedWithoutTheArchiveIsRedditsList() throws Exception {
        listed(0);
        gone(1, "moderator");
        listed(2);
        archive.mode = "down";
        SortMenuTesting.chooseRemoved();
        NoticeTesting.listen();
        // Whatever fails, the app gets Reddit's own answer, and a word about why.
        assertEquals(Arrays.asList("p0", "p2"), ids(app.scrollCommunity(NAME)));
        assertEquals(1, NoticeTesting.said().size());
        assertFalse(NoticeTesting.said().get(0), NoticeTesting.said().get(0).equals(GONE_ONLY));
    }

    @Test
    public void removedWithoutRedditsWordShowsNothingOfTheArchives() throws Exception {
        listed(0);
        gone(1, "moderator");
        listed(2);
        app.reddit.lookups = "down";
        SortMenuTesting.chooseRemoved();
        NoticeTesting.listen();
        assertEquals(Arrays.asList("p0", "p2"), ids(app.scrollCommunity(NAME)));
        assertEquals(Arrays.asList("The archived posts are left out: Reddit did not answer."), NoticeTesting.said());
    }

    @Test
    public void removedKeepsToTheRuleAboutMatureContent() throws Exception {
        listed(0);
        gone(1, "moderator").put("over_18", true);
        gone(2, "moderator");
        app.settings.over18 = false;
        SortMenuTesting.chooseRemoved();
        assertEquals(Arrays.asList("p2"), ids(app.scrollCommunity(NAME)));
    }

    @Test
    public void removedWaitsForTheArchiveLongerThanAListOfRedditsOwn() throws Exception {
        listed(0);
        gone(1, "moderator");
        // Without the archive there is nothing to show, so there is nothing to hold up.
        Profile.communityNs = TimeUnit.MILLISECONDS.toNanos(1);
        archive.delayMs = 300;
        SortMenuTesting.chooseRemoved();
        assertEquals(Arrays.asList("p1"), ids(app.scrollCommunity(NAME)));
    }

    @Test
    public void switchedOffTheListByNewIsRedditsOwnAndNobodyIsAsked() throws Exception {
        SwitchesTesting.off(Switch.COMMUNITY_NEW);
        listed(0);
        gone(1, "moderator");
        listed(2);
        assertEquals(Arrays.asList("p0", "p2"), ids(app.scrollCommunity(NAME)));
        assertTrue(archive.asked.isEmpty());

        // The entry "Removed" is a switch of its own, and its list is still there.
        SortMenuTesting.chooseRemoved();
        assertEquals(Arrays.asList("p1"), ids(app.scrollCommunity(NAME)));
    }

    @Test
    public void withItsEntrySwitchedOffAListThatShowedOnlyWhatIsGoneIsOneByNewAgain() throws Exception {
        listed(0);
        gone(1, "moderator");
        SortMenuTesting.chooseRemoved();
        assertEquals(Arrays.asList("p1"), ids(app.scrollCommunity(NAME)));
        SwitchesTesting.off(Switch.COMMUNITY_REMOVED);
        assertEquals(Arrays.asList("p0", "p1"), ids(app.scrollCommunity(NAME)));
    }

    @Test
    public void withTheSignsSwitchedOffARowFromTheArchiveHasNoneNextToItsTime() throws Exception {
        listed(0);
        gone(1, "moderator");
        assertFalse(row(app.scrollCommunity(NAME), "p1").cell("MetadataCell").isNull("mediaDomain"));

        SwitchesTesting.off(Switch.ROW_SIGNS);
        Profile.reset();
        JSONObject metadata = row(app.scrollCommunity(NAME), "p1").cell("MetadataCell");
        assertTrue(metadata.isNull("mediaDomain"));
        assertTrue(metadata.isNull("mediaPath"));
        // What became of it is still said in its title.
        assertEquals("[Removed by moderators] archived 1", row(app.scrollCommunity(NAME), "p1").title);
    }
}
