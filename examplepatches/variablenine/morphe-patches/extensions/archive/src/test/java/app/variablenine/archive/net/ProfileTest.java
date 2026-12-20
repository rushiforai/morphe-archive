package app.variablenine.archive.net;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import app.variablenine.archive.core.NoticeTesting;
import app.variablenine.archive.core.OwnTesting;
import app.variablenine.archive.core.Switches.Switch;
import app.variablenine.archive.core.SwitchesTesting;
import app.variablenine.archive.core.ViewerTesting;
import app.variablenine.archive.shift.ArcticShift;
import app.variablenine.archive.shift.ShiftTesting;
import okhttp3.Call;
import okhttp3.Headers;
import okhttp3.HttpUrl;
import okhttp3.Request;
import okhttp3.Response;

/**
 * The whole way: the app's request goes in at the top of a real OkHttp client, a stand-in
 * for Reddit answers at the bottom, a stand-in for the archive answers over a real socket.
 */
public class ProfileTest {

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
        SwitchesTesting.restore();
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

    /** Comments c0 (newest) to c(n-1), one a minute. */
    private static long timeOf(int i) {
        return 1_800_000_000L - 60L * i;
    }

    private void listed(int i) {
        app.reddit.comments.add(new FakeReddit.Listed("c" + i, timeOf(i), "live " + i));
    }

    private JSONObject archived(int i) throws Exception {
        return archive.comment("c" + i, timeOf(i), USER, "archived " + i);
    }

    /** A comment as the archive stores them since the middle of 2026: with the title and the mark of its post. */
    private JSONObject archivedInFull(int i) throws Exception {
        return archived(i).put("link_title", "A post").put("over_18", false);
    }

    /** The archive has the post that the comments here are under, and has it as not marked as mature. */
    private void thePostIsInTheArchive() throws Exception {
        archive.posts.add(new JSONObject().put("id", "post1").put("title", "A post").put("over_18", false));
    }

    /** What Reddit says about a post that comments are under, when it is asked for it by its id. */
    private void post(String id, String state) {
        app.reddit.byId.put("t3_" + id, FakeReddit.post("t3_" + id, state));
    }

    /** What the archive was asked, without the address of the stand-in. */
    private List<String> askedOfTheArchive() {
        List<String> out = new ArrayList<>();
        synchronized (archive.asked) {
            for (HttpUrl url : archive.asked) out.add(url.encodedPath() + "?" + url.encodedQuery());
        }
        return out;
    }

    /** The ids Reddit was asked about with an operation, each as often as it was asked about. */
    private List<String> askedOfReddit(String operation) throws Exception {
        List<String> out = new ArrayList<>();
        for (JSONObject body : app.reddit.requests(operation)) {
            JSONArray ids = body.getJSONObject("variables").getJSONArray("ids");
            for (int i = 0; i < ids.length(); i++) out.add(ids.getString(i));
        }
        Collections.sort(out);
        return out;
    }

    private static List<String> ids(List<MiniApp.Row> rows) {
        List<String> out = new ArrayList<>();
        for (MiniApp.Row row : rows) out.add(row.id);
        return out;
    }

    private static List<String> range(int from, int to) {
        List<String> out = new ArrayList<>();
        for (int i = from; i < to; i++) out.add("c" + i);
        return out;
    }

    /** Waits for something that another thread is about to do. */
    private static void eventually(String what, Callable<Boolean> done) throws Exception {
        long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (!done.call()) {
            if (System.nanoTime() - until > 0) fail("never happened: " + what);
            Thread.sleep(10);
        }
    }

    private int searches() {
        int searches = 0;
        synchronized (archive.asked) {
            for (HttpUrl url : archive.asked) {
                if (url.encodedPath().endsWith("/search")) searches++;
            }
        }
        return searches;
    }

    @Test
    public void interceptorIsFirstAndThereOnce() {
        List<okhttp3.Interceptor> interceptors = app.client.interceptors();
        assertTrue(interceptors.get(0) instanceof ArchiveInterceptor);
        int count = 0;
        for (okhttp3.Interceptor interceptor : interceptors) {
            if (interceptor instanceof ArchiveInterceptor) count++;
        }
        assertEquals(1, count);
        assertEquals(3, interceptors.size());
    }

    @Test
    public void aProfileThatHidesNothingLooksAsBefore() throws Exception {
        for (int i = 0; i < 60; i++) {
            listed(i);
            archived(i);
        }
        List<MiniApp.Row> rows = app.scroll(USER);
        assertEquals(range(0, 60), ids(rows));
        for (MiniApp.Row row : rows) assertTrue(row.preview, row.preview.startsWith("live "));
        // Three pages of Reddit's, and one question to the archive for each.
        assertEquals(3, app.reddit.asked("SubmittedComments"));
        assertEquals(3, archive.asked.size());
    }

    @Test
    public void redditsOwnRowsArriveCharacterForCharacter() throws Exception {
        for (int i = 0; i < 5; i++) listed(i);
        archived(2);
        archive.comment("x1", timeOf(2) + 30, USER, "hidden one");
        app.scroll(USER);
        String answer = app.answers.get(0);
        for (FakeReddit.Listed c : app.reddit.comments) {
            assertTrue(answer.contains(FakeReddit.edge(c)));
        }
        assertTrue(answer.startsWith("{ \"data\" : {\"redditorInfoByName\""));
        assertTrue(answer.contains("\"futureField\":1.50e2,"));
        assertTrue(answer.endsWith("} }"));
    }

    @Test
    public void aHiddenProfileIsFilledFromTheArchive() throws Exception {
        for (int i = 0; i < 250; i++) archived(i);
        List<MiniApp.Row> rows = app.scroll(USER);
        assertEquals(range(0, 250), ids(rows));
        for (MiniApp.Row row : rows) {
            assertTrue(row.preview, row.preview.startsWith("["));
            assertTrue(row.preview, row.preview.contains("] archived "));
        }
        // Reddit is asked once. Its list is empty and has no next page, the rest is the archive's:
        // three pages, and once the title of the one post all of these comments are under.
        assertEquals(1, app.reddit.asked("SubmittedComments"));
        assertEquals(4, archive.asked.size());
    }

    @Test
    public void aHiddenProfileWithoutAListIsFilledToo() throws Exception {
        app.reddit.shape = "null";
        for (int i = 0; i < 7; i++) archived(i);
        assertEquals(range(0, 7), ids(app.scroll(USER)));
        assertTrue(app.answers.get(0).contains("\"__typename\":\"Redditor\""));
    }

    @Test
    public void whatAPersonKeepsOffTheirProfileIsPutBackInPlace() throws Exception {
        Random random = new Random(7);
        List<String> expected = new ArrayList<>();
        for (int i = 0; i < 400; i++) {
            boolean hidden = random.nextInt(3) == 0;
            boolean tooNewForTheArchive = i < 4;
            if (!hidden) listed(i);
            if (!tooNewForTheArchive || hidden) archived(i);
            expected.add("c" + i);
        }
        List<MiniApp.Row> rows = app.scroll(USER);
        assertEquals(expected, ids(rows));
        for (MiniApp.Row row : rows) {
            int i = Integer.parseInt(row.id.substring(1));
            assertEquals(timeOf(i), row.created);
        }
    }

    @Test
    public void aLongHiddenStretchBetweenListedCommentsIsShownInFull() throws Exception {
        // Listed: 0..9 and 340..349. Hidden in between: 330 comments, more than three answers of the archive.
        for (int i = 0; i < 350; i++) {
            if (i < 10 || i >= 340) listed(i);
            archived(i);
        }
        assertEquals(range(0, 350), ids(app.scroll(USER)));
    }

    @Test
    public void titlesTheArchiveKeepsApartAreFetchedOnce() throws Exception {
        for (int i = 0; i < 3; i++) archived(i);
        archive.comments.get(1).put("link_title", "Stored &amp; ready");
        archive.posts.add(new JSONObject().put("id", "post1").put("title", "Looked up"));
        List<MiniApp.Row> rows = app.scroll(USER);
        assertEquals("Looked up", rows.get(0).title);
        assertEquals("Stored & ready", rows.get(1).title);
        assertEquals("Looked up", rows.get(2).title);
        assertEquals(2, archive.asked.size());
        assertEquals("/api/posts/ids", archive.asked.get(1).encodedPath());
        assertEquals("post1", archive.asked.get(1).queryParameter("ids"));
    }

    @Test
    public void withoutATitleTheWordsOfTheAddressAreUsed() throws Exception {
        archived(0);
        List<MiniApp.Row> rows = app.scroll(USER);
        assertEquals("A post", rows.get(0).title);
    }

    @Test
    public void commentsUnderMaturePostsAreOnlyAddedWhereTheAppShowsMatureContent() throws Exception {
        listed(0);
        // 1, 2: the comment's own record says. 3, 4, 5: it does not, and the post's record is asked.
        for (int i = 0; i < 6; i++) archived(i);
        archive.comments.get(1).put("over_18", true).put("link_title", "An adult post");
        archive.comments.get(2).put("over_18", false).put("link_title", "A post");
        archive.comments.get(3).put("link_id", "t3_adult");
        archive.comments.get(4).put("link_id", "t3_plain");
        archive.comments.get(5).put("link_id", "t3_nowhere");
        archive.posts.add(new JSONObject().put("id", "adult").put("title", "Adult").put("over_18", true));
        archive.posts.add(new JSONObject().put("id", "plain").put("title", "Plain").put("over_18", false));
        archive.posts.add(new JSONObject().put("id", "post1").put("title", "First").put("over_18", false));

        app.settings.over18 = false;
        List<MiniApp.Row> rows = app.scroll(USER);
        // 5 is under a post the archive does not have: nobody said, and it stays out.
        assertEquals(Arrays.asList("c0", "c2", "c4"), ids(rows));
        assertEquals("Plain", rows.get(2).title);
        HttpUrl lookup = archive.asked.get(1);
        assertEquals("/api/posts/ids", lookup.encodedPath());
        assertEquals("id,title,over_18", lookup.queryParameter("fields"));
        assertEquals(new HashSet<>(Arrays.asList("adult", "plain", "nowhere")),
                new HashSet<>(Arrays.asList(lookup.queryParameter("ids").split(","))));

        startOver();
        listed(0);
        for (int i = 0; i < 6; i++) archived(i);
        archive.comments.get(1).put("over_18", true).put("link_title", "An adult post");
        archive.comments.get(2).put("over_18", false).put("link_title", "A post");
        archive.comments.get(3).put("link_id", "t3_adult");
        archive.comments.get(4).put("link_id", "t3_plain");
        archive.comments.get(5).put("link_id", "t3_nowhere");
        archive.posts.add(new JSONObject().put("id", "adult").put("title", "Adult").put("over_18", true));
        archive.posts.add(new JSONObject().put("id", "plain").put("title", "Plain").put("over_18", false));
        assertEquals(range(0, 6), ids(app.scroll(USER)));
    }

    @Test
    public void whatTheArchiveAndRedditAreAskedDoesNotDependOnWhatTheAppShows() throws Exception {
        List<List<String>> ofTheArchive = new ArrayList<>();
        List<List<String>> aboutPosts = new ArrayList<>();
        List<List<String>> aboutComments = new ArrayList<>();
        for (boolean shown : new boolean[]{true, false}) {
            startOver();
            app.reddit.shape = "null";
            app.settings.over18 = shown;
            // 0: the record has the title and the mark. 1: the title only. 2, 3: neither. 4: marked as mature.
            archivedInFull(0);
            archived(1).put("link_title", "A post").put("link_id", "t3_a");
            archived(2).put("link_id", "t3_b");
            archived(3).put("link_id", "t3_c");
            archivedInFull(4).put("over_18", true);
            archive.posts.add(new JSONObject().put("id", "a").put("title", "A").put("over_18", false));
            archive.posts.add(new JSONObject().put("id", "b").put("title", "B").put("over_18", true));
            assertEquals(shown ? range(0, 5) : range(0, 2), ids(app.scroll(USER)));
            ofTheArchive.add(askedOfTheArchive());
            aboutPosts.add(askedOfReddit("PostsByIds"));
            aboutComments.add(askedOfReddit("LiveCommentsByIds"));
        }
        // The archive is asked for the posts whose title or mark its own records lack, whoever
        // is looking. Otherwise it could tell from the questions what somebody has switched on.
        assertEquals(Arrays.asList("/api/comments/search?author=" + USER + "&sort=desc&limit=100",
                "/api/posts/ids?fields=id,title,over_18&ids=a,b,c"), ofTheArchive.get(0));
        assertEquals(ofTheArchive.get(0), ofTheArchive.get(1));
        // Reddit is asked about every comment and about every post that one of them is under.
        assertEquals(Arrays.asList("t3_a", "t3_b", "t3_c", "t3_post1"), aboutPosts.get(0));
        assertEquals(aboutPosts.get(0), aboutPosts.get(1));
        assertEquals(Arrays.asList("t1_c0", "t1_c1", "t1_c2", "t1_c3", "t1_c4"), aboutComments.get(0));
        assertEquals(aboutComments.get(0), aboutComments.get(1));
    }

    @Test
    public void whenThePostsCannotBeLookedUpCommentsThatSayNothingStayOut() throws Exception {
        listed(0);
        for (int i = 1; i < 4; i++) archived(i);
        archive.comments.get(0).put("over_18", false);
        app.settings.over18 = false;
        // The archive answers the list and then nothing else.
        archive.failAfter = 1;
        assertEquals(Arrays.asList("c0", "c1"), ids(app.scroll(USER)));
    }

    @Test
    public void aMarkThatAPostWasGivenLaterCountsForTheCommentsUnderIt() throws Exception {
        for (boolean shown : new boolean[]{false, true}) {
            startOver();
            app.reddit.shape = "null";
            app.settings.over18 = shown;
            // The archive stored these while the post was not marked. Today it is.
            for (int i = 0; i < 3; i++) archivedInFull(i);
            post("post1", "mature");
            assertEquals(shown ? range(0, 3) : range(0, 0), ids(app.scroll(USER)));
        }
    }

    @Test
    public void oneWordThatAPostIsMatureIsEnoughWhoeverSaysIt() throws Exception {
        for (boolean shown : new boolean[]{false, true}) {
            startOver();
            app.reddit.shape = "null";
            app.settings.over18 = shown;
            // 0: the comment's record says no, the archive's record of the post says yes.
            archived(0).put("over_18", false).put("link_id", "t3_a");
            archive.posts.add(new JSONObject().put("id", "a").put("title", "A").put("over_18", true));
            // 1: the comment's record says yes, Reddit says no today.
            archivedInFull(1).put("over_18", true).put("link_id", "t3_b");
            post("b", "up");
            // 2: the comment's record says nothing, the post's says no, Reddit says yes today.
            archived(2).put("link_id", "t3_c");
            archive.posts.add(new JSONObject().put("id", "c").put("title", "C").put("over_18", false));
            post("c", "mature");
            // 3: nobody says yes.
            archivedInFull(3).put("link_id", "t3_d");
            post("d", "up");
            // 4: nobody says that the post is marked, and Reddit says that its community is one for adults.
            archivedInFull(4).put("link_id", "t3_e");
            post("e", "adult-community");
            // 5: the same of a post that is deleted: Reddit names the community with what is left of it.
            archivedInFull(5).put("link_id", "t3_f");
            post("f", "deleted-adult");
            // 6: the comment's record says yes in words where a yes or no was expected. Reddit says no today.
            archived(6).put("link_title", "A post").put("over_18", "true").put("link_id", "t3_g");
            post("g", "up");
            // 7: the archive's record of the post does.
            archived(7).put("link_id", "t3_h");
            archive.posts.add(new JSONObject().put("id", "h").put("title", "H").put("over_18", "true"));
            post("h", "up");
            // 8: nobody says yes, once more: the ones before it did not end the list.
            archivedInFull(8).put("link_id", "t3_i");
            post("i", "up");
            // 9: the post is on somebody's profile, and Reddit says that the profile is one for adults.
            archivedInFull(9).put("link_id", "t3_j");
            post("j", "adult-profile");
            assertEquals(shown ? range(0, 10) : Arrays.asList("c3", "c8"), ids(app.scroll(USER)));
        }
    }

    @Test
    public void aPostThatRedditReturnsWithoutAWordAboutItsMarkMayBeMatureForAllAnybodySaid() throws Exception {
        for (boolean shown : new boolean[]{false, true}) {
            startOver();
            NoticeTesting.listen();
            app.reddit.shape = "null";
            app.settings.over18 = shown;
            // The archive's records say that the post was not marked. Reddit returns the post
            // today and says nothing about its mark: the archive's word may be the older one.
            for (int i = 0; i < 3; i++) archivedInFull(i);
            post("post1", "markless");
            assertEquals(shown ? range(0, 3) : range(0, 0), ids(app.scroll(USER)));
            // Reddit answered. Nothing is missing that trying again could bring.
            assertEquals(Collections.emptyList(), NoticeTesting.said());
        }
    }

    @Test
    public void commentsUnderAPostThatRedditKeepsFromThisPersonAreNotShown() throws Exception {
        for (boolean shown : new boolean[]{false, true}) {
            startOver();
            NoticeTesting.listen();
            app.settings.over18 = shown;
            listed(0);
            for (int i = 0; i < 5; i++) archivedInFull(i);
            archive.comments.get(2).put("link_id", "t3_kept");
            archive.comments.get(4).put("link_id", "t3_kept");
            post("kept", "unavailable");
            assertEquals(Arrays.asList("c0", "c1", "c3"), ids(app.scroll(USER)));
            // Nothing is said about it: the others are there, and a line would say that there is more.
            assertEquals(Collections.emptyList(), NoticeTesting.said());
        }
    }

    @Test
    public void whenRedditKeepsEveryPostBackItsCommentsAreLeftOutAndThatIsSaid() throws Exception {
        NoticeTesting.listen();
        listed(0);
        for (int i = 0; i < 600; i++) archivedInFull(i);
        post("post1", "unavailable");
        assertEquals(range(0, 1), ids(app.scroll(USER)));
        // Two pages: Reddit's one row, and the end of the list. With each of them it is said why nothing was added.
        assertEquals(2, app.answers.size());
        assertEquals(Arrays.asList("Reddit keeps some archived comments from your account.",
                "Reddit keeps some archived comments from your account."), NoticeTesting.said());
        // The archive is asked once for the first page and four times for the second. Then it is
        // left alone, with a hundred comments not looked at: going on could mean going on for thousands.
        assertEquals(5, searches());
    }

    @Test
    public void whereMatureContentIsOffNothingIsAddedThatRedditDidNotAnswerAbout() throws Exception {
        for (String mode : new String[]{"errors", "down", "no-list", "late"}) {
            startOver();
            NoticeTesting.listen();
            app.settings.over18 = false;
            // Reddit answers about the comments, and not about the posts they are under.
            app.reddit.lookupsOf = "PostsByIds";
            if (mode.equals("late")) {
                Profile.detailsNs = TimeUnit.MILLISECONDS.toNanos(300);
                app.reddit.lookupDelayMs = 20_000;
            } else {
                app.reddit.lookups = mode;
            }
            List<String> evens = new ArrayList<>();
            for (int i = 0; i < 30; i += 2) {
                listed(i);
                evens.add("c" + i);
            }
            // Every record says that its post is not marked as mature. Only Reddit knows whether it is today.
            for (int i = 0; i < 250; i++) archivedInFull(i);
            List<MiniApp.Row> rows = app.scroll(USER);
            assertEquals(mode, evens, ids(rows));
            assertEquals(mode, Arrays.asList("The archived comments are left out: Reddit did not answer."),
                    NoticeTesting.said());
            // The archive was asked once. Its rows cannot be shown now, so it is not asked for more of them.
            assertEquals(mode, 1, archive.asked.size());
            // What the app got is Reddit's own answer, character for character, with Reddit's own cursor.
            assertEquals(mode, 1, app.answers.size());
            app.reddit.lookupDelayMs = 0;
            assertEquals(mode, app.reddit.intercept(new OneRequest(app.request("SubmittedComments",
                    app.commentsVariables(USER, null)))).body().string(), app.answers.get(0));
        }
    }

    @Test
    public void whatIsKnownToBeMatureIsLeftOutForWhatItIsWhereMatureContentIsOff() throws Exception {
        for (boolean shown : new boolean[]{false, true}) {
            startOver();
            NoticeTesting.listen();
            app.settings.over18 = shown;
            // Reddit answers about the comments, and not about the posts they are under.
            app.reddit.lookups = "errors";
            app.reddit.lookupsOf = "PostsByIds";
            List<String> evens = new ArrayList<>();
            for (int i = 0; i < 30; i += 2) {
                listed(i);
                evens.add("c" + i);
            }
            // Every record says that its post is marked as mature.
            for (int i = 0; i < 250; i++) archivedInFull(i).put("over_18", true);
            assertEquals(evens, ids(app.scroll(USER)));
            if (shown) {
                // Where mature content is shown, it is the answer that is missing: Reddit might
                // keep these from this person. That is said, and the archive is not asked on.
                assertEquals(Arrays.asList("The archived comments are left out: Reddit did not answer."),
                        NoticeTesting.said());
                assertEquals(1, searches());
            } else {
                // Where it is off, no answer could have put them on the list. Nothing is said,
                // and the archive is asked on, as for any run of things that are left out
                // for what they are: there may be something else further down.
                assertEquals(Collections.emptyList(), NoticeTesting.said());
                assertEquals(3, searches());
            }
        }
    }

    @Test
    public void belowARunOfMatureCommentsTheOthersAreFoundEvenWhileRedditDoesNotAnswerAboutTheirPosts()
            throws Exception {
        NoticeTesting.listen();
        app.settings.over18 = false;
        app.reddit.shape = "null";
        // 150 comments under a post that is marked as mature, then 20 under one that Reddit returns.
        for (int i = 0; i < 170; i++) {
            if (i < 150) archivedInFull(i).put("over_18", true).put("link_id", "t3_adult");
            else archivedInFull(i).put("link_id", "t3_plain");
        }
        // Reddit never answers about the first post, and it does about the second.
        post("adult", "stranger");
        post("plain", "up");
        assertEquals(range(150, 170), ids(app.scroll(USER)));
        assertEquals(Collections.emptyList(), NoticeTesting.said());
    }

    @Test
    public void whenTheAnswerIsMissingOnlyFurtherDownTheArchiveTheListEndsThereAndThatIsSaid() throws Exception {
        NoticeTesting.listen();
        app.settings.over18 = false;
        app.reddit.shape = "null";
        // 150 comments under a post that is marked as mature, then 20 under one that is not.
        for (int i = 0; i < 170; i++) {
            if (i < 150) archivedInFull(i).put("over_18", true).put("link_id", "t3_adult");
            else archivedInFull(i).put("link_id", "t3_plain");
        }
        // Reddit says nothing that is understood about either post.
        post("adult", "stranger");
        post("plain", "stranger");
        assertTrue(app.scroll(USER).isEmpty());
        // The archive's first answer holds nothing that any answer of Reddit's could put on
        // the list, so the archive is asked on. Its second holds comments that only want
        // Reddit's answer. There it stops, and says what is missing and what can be done.
        assertEquals(Arrays.asList("The archived comments are left out: Reddit did not answer."),
                NoticeTesting.said());
        assertEquals(2, searches());
    }

    @Test
    public void anAnswerOfAKindThatIsNotKnownAndNamesNoPostLeavesThePostsItDoesNotNameOpen() throws Exception {
        for (boolean shown : new boolean[]{false, true}) {
            startOver();
            NoticeTesting.listen();
            app.settings.over18 = shown;
            app.reddit.shape = "null";
            // 0: under a post that Reddit returns. 1: under one that Reddit answers about with
            // something no version of the app knows, of a sort that the question gets nothing
            // but the name of. It may be a new way of saying no, and about any of the
            // posts that the answer does not name.
            archivedInFull(0).put("link_id", "t3_up");
            archivedInFull(1).put("link_id", "t3_new");
            // 2: under a post that nothing comes back for. 3: the same, and neither the
            // record nor the archive says how that post was marked.
            archivedInFull(2).put("link_id", "t3_gone");
            archived(3).put("link_id", "t3_dark");
            post("up", "up");
            post("new", "nameless");
            // Off: only what Reddit was heard about. On: also what is not mature on the archive's word.
            assertEquals(shown ? range(0, 3) : range(0, 1), ids(app.scroll(USER)));
            assertEquals(Arrays.asList("Some archived comments are left out: Reddit did not answer."),
                    NoticeTesting.said());
        }
    }

    @Test
    public void anAnswerAboutAPostThatWasNotAskedAboutLeavesThePostsItDoesNotNameOpen() throws Exception {
        // What Reddit returns where its word about one of the posts would be: a post that
        // nobody asked about, or once more what it said about another of the posts.
        for (String inPlace : new String[]{"elsewhere", "up"}) {
            for (boolean shown : new boolean[]{false, true}) {
                startOver();
                NoticeTesting.listen();
                app.settings.over18 = shown;
                app.reddit.shape = "null";
                archivedInFull(0).put("link_id", "t3_up");
                archivedInFull(1).put("link_id", "t3_moved");
                // 2: under a post that nothing comes back for. 3: the same, and neither the
                // record nor the archive says how that post was marked.
                archivedInFull(2).put("link_id", "t3_gone");
                archived(3).put("link_id", "t3_dark");
                post("up", "up");
                app.reddit.byId.put("t3_moved", FakeReddit.post("t3_" + inPlace, "up"));
                String where = inPlace + (shown ? ", shown" : ", not shown");
                // Off: only what Reddit was heard about. On: also what is not mature on the archive's word.
                assertEquals(where, shown ? range(0, 3) : range(0, 1), ids(app.scroll(USER)));
                assertEquals(where, Arrays.asList("Some archived comments are left out: Reddit did not answer."),
                        NoticeTesting.said());
            }
        }
    }

    @Test
    public void anAnswerAboutACommentThatWasNotAskedAboutLeavesTheCommentsItDoesNotNameOpen() throws Exception {
        app.reddit.shape = "null";
        thePostIsInTheArchive();
        for (int i = 0; i < 4; i++) archivedInFull(i);
        post("post1", "up");
        now(0, "up");
        now(1, "moderator");
        // Where its word about comment 2 would be, Reddit returns a comment that nobody
        // asked about. Whether 2 and 3 are still there is not known then.
        app.reddit.byId.put("t1_c2", FakeReddit.comment("t1_elsewhere", "up"));
        List<MiniApp.Row> rows = app.scroll(USER);
        assertEquals(range(0, 4), ids(rows));
        assertEquals("[Removed by moderators] archived 1", rows.get(1).preview);
        assertEquals("[From the archive] archived 2", rows.get(2).preview);
        assertEquals("[From the archive] archived 3", rows.get(3).preview);

        // Without that comment in the answer they count as gone from Reddit.
        startOver();
        app.reddit.shape = "null";
        thePostIsInTheArchive();
        for (int i = 0; i < 4; i++) archivedInFull(i);
        post("post1", "up");
        now(0, "up");
        now(1, "moderator");
        rows = app.scroll(USER);
        assertEquals("[Removed or deleted] archived 2", rows.get(2).preview);
        assertEquals("[Removed or deleted] archived 3", rows.get(3).preview);
    }

    @Test
    public void theShellOfAPostDeletedFromAProfileLeavesNothingOpen() throws Exception {
        NoticeTesting.listen();
        app.settings.over18 = false;
        app.reddit.shape = "null";
        archivedInFull(0).put("link_id", "t3_up");
        archivedInFull(1).put("link_id", "t3_shell");
        archivedInFull(2).put("link_id", "t3_gone");
        post("up", "up");
        // A post that was deleted from somebody's profile: what comes back does not say which post it is about.
        post("shell", "deleted-profile");
        assertEquals(range(0, 3), ids(app.scroll(USER)));
        assertEquals(Collections.emptyList(), NoticeTesting.said());
    }

    @Test
    public void whereSomeAreKeptBackAndThereIsNoAnswerAboutTheRestItIsTheMissingAnswerThatIsSaid() throws Exception {
        for (boolean shown : new boolean[]{false, true}) {
            startOver();
            NoticeTesting.listen();
            app.settings.over18 = shown;
            listed(0);
            // The records do not say how the posts are marked, and the archive does not have the posts.
            for (int i = 0; i < 7; i++) archived(i).put("link_id", i % 2 == 0 ? "t3_kept" : "t3_odd");
            post("kept", "unavailable");
            post("odd", "stranger");
            assertEquals(range(0, 1), ids(app.scroll(USER)));
            // One line, and the one that says what can be done about it: trying again may help.
            assertEquals(Arrays.asList("The archived comments are left out: Reddit did not answer."),
                    NoticeTesting.said());
        }
    }

    @Test
    public void whereMatureContentIsShownOnlyWhatIsKnownNotToBeMatureIsAddedWithoutRedditsAnswer() throws Exception {
        NoticeTesting.listen();
        app.reddit.shape = "null";
        app.reddit.lookups = "errors";
        app.reddit.lookupsOf = "PostsByIds";
        // 0: the comment's record says that the post is not marked. 1: it says that it is.
        archivedInFull(0);
        archivedInFull(1).put("over_18", true);
        // 2: it says nothing, and the archive has the post as not marked. 3: as marked.
        archived(2).put("link_id", "t3_plain");
        archived(3).put("link_id", "t3_adult");
        // 4: the archive does not have the post. 5: it has it, without a word about the mark.
        archived(4).put("link_id", "t3_nowhere");
        archived(5).put("link_id", "t3_silent");
        archive.posts.add(new JSONObject().put("id", "plain").put("title", "Plain").put("over_18", false));
        archive.posts.add(new JSONObject().put("id", "adult").put("title", "Adult").put("over_18", true));
        archive.posts.add(new JSONObject().put("id", "silent").put("title", "Silent"));
        // Whether Reddit keeps a mature post from this person, only Reddit can say.
        assertEquals(Arrays.asList("c0", "c2"), ids(app.scroll(USER)));
        assertEquals(Arrays.asList("Some archived comments are left out: Reddit did not answer."),
                NoticeTesting.said());

        // With Reddit's answer, all of them are shown.
        startOver();
        NoticeTesting.listen();
        app.reddit.shape = "null";
        archivedInFull(0);
        archivedInFull(1).put("over_18", true);
        archived(2).put("link_id", "t3_plain");
        archived(3).put("link_id", "t3_adult");
        archived(4).put("link_id", "t3_nowhere");
        archived(5).put("link_id", "t3_silent");
        archive.posts.add(new JSONObject().put("id", "plain").put("title", "Plain").put("over_18", false));
        archive.posts.add(new JSONObject().put("id", "adult").put("title", "Adult").put("over_18", true));
        archive.posts.add(new JSONObject().put("id", "silent").put("title", "Silent"));
        assertEquals(range(0, 6), ids(app.scroll(USER)));
        assertEquals(Collections.emptyList(), NoticeTesting.said());
    }

    @Test
    public void anAnswerAboutAPostThatIsNotUnderstoodCountsAsNone() throws Exception {
        for (boolean shown : new boolean[]{false, true}) {
            startOver();
            NoticeTesting.listen();
            app.reddit.shape = "null";
            app.settings.over18 = shown;
            // 0: Reddit returns the post. 1: the shell of a deleted post. 2: nothing at all.
            // 3: something no version of the app knows, which may be a new way of saying no.
            for (int i = 0; i < 4; i++) archivedInFull(i).put("link_id", "t3_q" + i);
            // 4: the same, and here the archive's records do not say how the post is marked.
            archived(4).put("link_id", "t3_q4");
            post("q0", "up");
            post("q1", "deleted");
            post("q3", "stranger");
            post("q4", "stranger");
            assertEquals(shown ? range(0, 4) : range(0, 3), ids(app.scroll(USER)));
            assertEquals(Arrays.asList("Some archived comments are left out: Reddit did not answer."),
                    NoticeTesting.said());
        }
    }

    @Test
    public void whenRedditStopsAnsweringAboutThePostsInTheMiddleOfAHiddenListTheListEndsThere() throws Exception {
        NoticeTesting.listen();
        app.reddit.shape = "null";
        app.settings.over18 = false;
        for (int i = 0; i < 250; i++) archivedInFull(i);
        List<MiniApp.Row> rows = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        String next = app.page(USER, null, rows, seen);
        assertNotNull(next);
        app.reddit.lookups = "errors";
        app.reddit.lookupsOf = "PostsByIds";
        next = app.page(USER, next, rows, seen);
        assertNull(next);
        assertEquals(range(0, 99), ids(rows));
        assertEquals(Arrays.asList("The archived comments are left out: Reddit did not answer."),
                NoticeTesting.said());
        // One question to the archive for each of the two pages, and none after that.
        assertEquals(2, searches());
        // Nothing went to Reddit for the second list page: Reddit's list had ended.
        assertEquals(1, app.reddit.asked("SubmittedComments"));
    }

    @Test
    public void whenRedditStopsAnsweringAboutThePostsForAWhileItsOwnRowsGoOn() throws Exception {
        NoticeTesting.listen();
        app.settings.over18 = false;
        for (int i = 0; i < 100; i++) {
            listed(i);
            archivedInFull(i);
        }
        // Two comments the profile does not list: one in the window of the second page, one in that of the third.
        archive.comment("h1", timeOf(30) + 30, USER, "hidden one").put("link_title", "A post").put("over_18", false);
        archive.comment("h2", timeOf(60) + 30, USER, "hidden two").put("link_title", "A post").put("over_18", false);
        List<MiniApp.Row> rows = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        String next = app.page(USER, null, rows, seen);
        app.reddit.lookups = "down";
        app.reddit.lookupsOf = "PostsByIds";
        next = app.page(USER, next, rows, seen);
        assertNotNull(next);
        assertEquals(range(0, 50), ids(rows));
        assertEquals(Arrays.asList("The archived comments are left out: Reddit did not answer."),
                NoticeTesting.said());
        // Reddit answers again in time for the third page.
        app.reddit.lookups = "ok";
        next = app.page(USER, next, rows, seen);
        next = app.page(USER, next, rows, seen);
        assertNull(next);
        List<String> expected = range(0, 100);
        expected.add(60, "h2");
        assertEquals(expected, ids(rows));
    }

    @Test
    public void redditIsAskedAboutEachPostOnceHoweverManyCommentsAreUnderIt() throws Exception {
        app.reddit.shape = "null";
        // Eighty comments under forty posts.
        for (int i = 0; i < 80; i++) archivedInFull(i).put("link_id", "t3_q" + (i / 2));
        assertEquals(80, app.scroll(USER).size());
        List<JSONObject> lookups = app.reddit.requests("PostsByIds");
        // Thirty-five at a time, as for everything Reddit is asked about by id.
        assertEquals(2, lookups.size());
        List<Integer> sizes = new ArrayList<>();
        Set<String> asked = new HashSet<>();
        for (JSONObject lookup : lookups) {
            JSONArray ids = lookup.getJSONObject("variables").getJSONArray("ids");
            sizes.add(ids.length());
            for (int i = 0; i < ids.length(); i++) assertTrue(asked.add(ids.getString(i)));
        }
        Collections.sort(sizes);
        assertEquals(Arrays.asList(5, 35), sizes);
        for (int i = 0; i < 40; i++) assertTrue(asked.contains("t3_q" + i));
    }

    @Test
    public void theArchiveIsSentTheNameAndNothingThatSaysWhoAsks() throws Exception {
        for (int i = 0; i < 3; i++) archived(i);
        listed(0);
        app.scroll(USER);
        assertFalse(archive.headers.isEmpty());
        // What a plain request of the platform carries, and nothing of the app's.
        Set<String> plain = new HashSet<>(java.util.Arrays.asList("user-agent", "accept", "host", "connection",
                "accept-encoding", "cache-control", "pragma"));
        for (Headers headers : archive.headers) {
            assertNull(headers.get("Authorization"));
            assertNull(headers.get("Cookie"));
            for (String name : headers.names()) {
                assertTrue(name, plain.contains(name.toLowerCase(java.util.Locale.ROOT)));
            }
            // The same on every phone: the platform's own would name the phone's model.
            assertEquals("ProfileArchive/1 (patch for the Reddit Android app)", headers.get("User-Agent"));
            assertEquals("application/json", headers.get("Accept"));
        }
        HttpUrl first = archive.asked.get(0);
        assertEquals("/api/comments/search", first.encodedPath());
        assertEquals(USER, first.queryParameter("author"));
        assertEquals(new HashSet<>(java.util.Arrays.asList("author", "sort", "limit")), first.queryParameterNames());
        // Reddit, on the other hand, is asked as the signed-in person, by the app's own code further down.
        for (Headers headers : app.reddit.headers) assertEquals("Bearer app-token", headers.get("Authorization"));
    }

    @Test
    public void redditNeverSeesACursorItDidNotMake() throws Exception {
        for (int i = 0; i < 120; i++) {
            if (i % 2 == 0) listed(i);
            archived(i);
        }
        assertEquals(range(0, 120), ids(app.scroll(USER)));
        for (String cursor : app.reddit.cursorsAsked()) {
            assertTrue(String.valueOf(cursor), cursor == null || cursor.matches("r\\d+"));
        }
    }

    @Test
    public void aProfileThatIsSwitchedOffIsRedditsOwnAndNobodyIsAsked() throws Exception {
        SwitchesTesting.off(Switch.PROFILE);
        listed(0);
        archived(1);
        listed(2);
        assertEquals(Arrays.asList("c0", "c2"), ids(app.scroll(USER)));
        assertTrue(archive.asked.isEmpty());

        // Switched on again, the next list that is opened is filled.
        SwitchesTesting.restore();
        startOver();
        listed(0);
        archived(1);
        listed(2);
        assertEquals(range(0, 3), ids(app.scroll(USER)));
    }


    @Test
    public void anArchiveThatIsDownLeavesRedditsAnswerUntouched() throws Exception {
        archive.mode = "down";
        for (int i = 0; i < 60; i++) listed(i);
        List<MiniApp.Row> rows = app.scroll(USER);
        assertEquals(range(0, 60), ids(rows));
        // Byte for byte what Reddit sent, with Reddit's own cursors.
        MiniApp plain = new MiniApp();
        plain.reddit.comments.addAll(app.reddit.comments);
        ShiftTesting.pointAt("http://127.0.0.1:1");
        List<String> untouched = new ArrayList<>();
        for (String after : new String[]{null, "r25", "r50"}) {
            okhttp3.Interceptor.Chain none = null;
            untouched.add(plain.reddit.intercept(new OneRequest(plain.request("SubmittedComments",
                    plain.commentsVariables(USER, after)))).body().string());
        }
        assertEquals(untouched, app.answers);
        // Asked three times for the first page: an archive that is broken is not asked on
        // and on. And not at all for the two pages that followed: the list had become
        // Reddit's own, with Reddit's own cursors.
        assertEquals(3, archive.asked.size());
        assertEquals(1, new HashSet<>(askedOfTheArchive()).size());
    }

    @Test
    public void everyKindOfBadAnswerFromTheArchiveIsSurvived() throws Exception {
        for (String mode : new String[]{"down", "timeout", "junk", "busy"}) {
            ShiftTesting.pointAt(archive.base());
            archive.mode = mode;
            archive.resetSeconds = 120;
            MiniApp one = new MiniApp();
            for (int i = 0; i < 30; i++) one.reddit.comments.add(new FakeReddit.Listed("c" + i, timeOf(i), "live " + i));
            assertEquals(mode, range(0, 30), ids(one.scroll(USER)));
        }
    }

    @Test
    public void anArchiveThatStopsAnsweringInTheMiddleEndsTheHiddenListThere() throws Exception {
        for (int i = 0; i < 250; i++) archived(i);
        List<MiniApp.Row> rows = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        String next = app.page(USER, null, rows, seen);
        assertNotNull(next);
        archive.mode = "down";
        next = app.page(USER, next, rows, seen);
        assertNull(next);
        // The hundredth is held back for the next page: others made in the same second may follow it.
        assertEquals(range(0, 99), ids(rows));
        // Nothing went to Reddit for it: Reddit's list had ended.
        assertEquals(1, app.reddit.asked("SubmittedComments"));
    }

    @Test
    public void anArchiveThatStopsAnsweringInTheMiddleLeavesRedditsRows() throws Exception {
        for (int i = 0; i < 100; i++) {
            listed(i);
            archived(i);
        }
        archive.comment("h1", timeOf(60) + 30, USER, "hidden, in the window of the third page");
        List<MiniApp.Row> rows = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        String next = app.page(USER, null, rows, seen);
        archive.mode = "down";
        next = app.page(USER, next, rows, seen);
        assertNotNull(next);
        assertEquals(range(0, 50), ids(rows));
        // The archive is back in time for the third page.
        archive.mode = "ok";
        ShiftTesting.pointAt(archive.base());
        next = app.page(USER, next, rows, seen);
        next = app.page(USER, next, rows, seen);
        assertNull(next);
        List<String> expected = range(0, 100);
        expected.add(60, "h1");
        assertEquals(expected, ids(rows));
    }

    @Test
    public void aShortNotNowInTheMiddleOfAListIsWaitedOut() throws Exception {
        for (int i = 0; i < 150; i++) archived(i);
        List<MiniApp.Row> rows = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        String next = app.page(USER, null, rows, seen);
        archive.busyFirst = 1;
        archive.resetSeconds = 1;
        long started = System.nanoTime();
        next = app.page(USER, next, rows, seen);
        long tookMs = (System.nanoTime() - started) / 1_000_000;
        assertNull(next);
        assertEquals(range(0, 150), ids(rows));
        assertTrue("waited " + tookMs, tookMs >= 1_000 && tookMs < 6_000);
    }

    @Test
    public void redditsErrorsArePassedOn() throws Exception {
        archived(0);
        app.reddit.status = 500;
        app.reddit.canned = "upstream error";
        try (Response response = app.client.newCall(app.request("SubmittedComments",
                app.commentsVariables(USER, null))).execute()) {
            assertEquals(500, response.code());
            assertEquals("upstream error", response.body().string());
        }
        app.reddit.status = 200;
        app.reddit.canned = "{\"errors\":[{\"message\":\"nope\"}],\"data\":null}";
        try (Response response = app.client.newCall(app.request("SubmittedComments",
                app.commentsVariables(USER, null))).execute()) {
            assertEquals(app.reddit.canned, response.body().string());
        }
        app.reddit.canned = "<html>not json at all";
        try (Response response = app.client.newCall(app.request("SubmittedComments",
                app.commentsVariables(USER, null))).execute()) {
            assertEquals(app.reddit.canned, response.body().string());
        }
    }

    @Test
    public void headersOfRedditsAnswerAreKeptExceptTheLength() throws Exception {
        listed(0);
        archive.comment("h1", timeOf(0) + 5, USER, "hidden");
        app.scroll(USER);
        Response response = app.responses.get(0);
        assertEquals("kept", response.header("x-reddit-something"));
        assertEquals("application/json; charset=utf-8", response.header("Content-Type"));
        // The length Reddit named no longer fits.
        assertNull(response.header("Content-Length"));
        assertEquals(200, response.code());
    }

    @Test
    public void otherRequestsAreNotTouched() throws Exception {
        archived(0);
        app.reddit.canned = "{\"data\":{\"something\":1}}";
        try (Response response = app.client.newCall(app.request("UserProfile",
                new JSONObject().put("name", USER))).execute()) {
            assertEquals(app.reddit.canned, response.body().string());
            assertEquals("12345", response.header("Content-Length"));
        }
        // A list sorted by something else than time cannot take the archive's rows.
        app.reddit.canned = null;
        app.sort = "TOP";
        listed(0);
        assertEquals(range(0, 1), ids(app.scroll(USER)));
        assertEquals(0, archive.asked.size());
    }

    @Test
    public void aNameThatCannotBeAUserNameIsNotSentAnywhere() throws Exception {
        app.reddit.canned = "{\"data\":{\"redditorInfoByName\":null}}";
        for (String name : new String[]{"", "a b", "a/b", "a?b=c", "x&limit=1", "üser", "a%20b"}) {
            try (Response response = app.client.newCall(app.request("SubmittedComments",
                    app.commentsVariables(name, null))).execute()) {
                assertEquals(app.reddit.canned, response.body().string());
            }
        }
        assertEquals(0, archive.asked.size());
    }

    @Test
    public void theArchiveIsNotAskedAboutAnAccountThatIsSignedInHere() throws Exception {
        OwnTesting.signedIn("The_Viewer", "Second_Account");
        for (int i = 0; i < 30; i++) listed(i);
        for (int i = 0; i < 40; i++) {
            archive.comment("c" + i, timeOf(i), "The_Viewer", "archived " + i);
            archive.comment("c" + i, timeOf(i), "Second_Account", "archived " + i);
        }
        // Reddit's names do not tell large letters from small ones.
        for (String name : new String[]{"The_Viewer", "the_viewer", "SECOND_ACCOUNT"}) {
            assertEquals(name, range(0, 30), ids(app.scroll(name)));
        }
        assertEquals(0, archive.asked.size());
        assertEquals(0, app.reddit.asked("LiveCommentsByIds"));
        // The requests went to Reddit as the app made them, with Reddit's own cursors.
        assertEquals(Arrays.asList(null, "r25", null, "r25", null, "r25"), app.reddit.cursorsAsked());
        for (int i = 0; i < 6; i += 2) {
            assertEquals(FakeReddit.edgesOf(app.answers.get(i)).toString(),
                    FakeReddit.edgesOf(app.answers.get(0)).toString());
        }
        // Anybody else's profile is looked up as ever.
        for (int i = 0; i < 40; i++) archived(i);
        assertEquals(range(0, 40), ids(app.scroll(USER)));
    }

    @Test
    public void whenTheAccountsCannotBeReadTheAppsOwnWordDecides() throws Exception {
        OwnTesting.unreadable();
        app.reddit.shape = "null";
        for (int i = 0; i < 5; i++) archived(i);
        archive.post("p1", timeOf(1), USER, "a post");
        // Whose profile this is cannot be told, so the archive is not asked.
        assertEquals(0, app.scroll(USER).size());
        assertEquals(0, archive.asked.size());
        // Then the app asks for the posts of that profile, and says that they are somebody else's.
        assertEquals(1, app.scrollPosts(USER).size());
        // From then on the comments are looked up as well.
        assertEquals(range(0, 5), ids(app.scroll(USER)));
    }

    @Test
    public void aCursorOfOursThatCannotBeReadEndsTheList() throws Exception {
        for (int i = 0; i < 5; i++) archived(i);
        List<MiniApp.Row> rows = new ArrayList<>();
        assertNull(app.page(USER, "pa1:!!!not-base64!!!", rows, new HashSet<String>()));
        assertTrue(rows.isEmpty());
        assertEquals(0, app.reddit.asked("SubmittedComments"));
    }

    @Test
    public void leavingTheScreenEndsTheSearchAndTheNextLookStartsAnew() throws Exception {
        for (int i = 0; i < 5; i++) archivedInFull(i);
        // The archive is too busy, and takes its time to say so the second time it is asked.
        archive.mode = "timeout";
        archive.holdAfter(1);
        NoticeTesting.listen();
        final Call call = app.client.newCall(app.request("SubmittedComments", app.commentsVariables(USER, null)));
        Thread leave = new Thread(() -> {
            try {
                eventually("the archive is asked again", () -> searches() == 2);
            } catch (Exception ignored) {
                // Cancel right away then.
            }
            call.cancel();
        });
        leave.start();
        try {
            call.execute().close();
            fail("a call that was given up must not return an answer");
        } catch (IOException expected) {
            // As the app's own code would have it.
        }
        leave.join();
        // Asked twice by then, and not once more: nobody wants the answer. A search that
        // went on would ask again a moment after it is turned away.
        archive.release();
        Thread.sleep(500);
        assertEquals(2, searches());
        assertEquals(Collections.emptyList(), NoticeTesting.said());
        assertTrue(ArcticShift.available());
        // Whoever looks again is not handed the search that was given up.
        archive.mode = "ok";
        List<MiniApp.Row> rows = new ArrayList<>();
        app.page(USER, null, rows, new HashSet<String>());
        assertEquals(range(0, 5), ids(rows));
        assertEquals(3, searches());
    }

    @Test
    public void leavingTheScreenGivesUpTheArchiveToo() throws Exception {
        for (int i = 0; i < 5; i++) archived(i);
        archive.delayMs = 4_000;
        final Call call = app.client.newCall(app.request("SubmittedComments", app.commentsVariables(USER, null)));
        Thread leave = new Thread(() -> {
            try {
                Thread.sleep(400);
            } catch (InterruptedException ignored) {
                // Cancel right away then.
            }
            call.cancel();
        });
        leave.start();
        long started = System.nanoTime();
        try {
            call.execute().close();
            fail("a call that was given up must not return an answer");
        } catch (IOException expected) {
            long tookMs = (System.nanoTime() - started) / 1_000_000;
            assertTrue("took " + tookMs, tookMs < 2_000);
        }
        leave.join();
    }

    @Test
    public void aSlowArchiveIsNotWaitedForForever() throws Exception {
        for (int i = 0; i < 30; i++) listed(i);
        archive.delayMs = 20_000;
        long started = System.nanoTime();
        List<MiniApp.Row> rows = new ArrayList<>();
        app.page(USER, null, rows, new HashSet<String>());
        long tookMs = (System.nanoTime() - started) / 1_000_000;
        assertEquals(range(0, 25), ids(rows));
        assertTrue("took " + tookMs, tookMs < 9_000);
    }

    @Test
    public void whatTheArchiveSaidIsUsedHoweverLongRedditTook() throws Exception {
        for (int i = 0; i < 10; i += 2) listed(i);
        for (int i = 0; i < 10; i++) archived(i);
        // Reddit takes three times as long over the list as a page waits for the archive.
        Profile.archiveNs = TimeUnit.MILLISECONDS.toNanos(300);
        app.reddit.listDelayMs = 900;
        assertEquals(range(0, 10), ids(app.scroll(USER)));
        assertTrue(ArcticShift.available());
    }

    @Test
    public void titlesThatAreThereAreUsedHoweverLongTheQuestionsToRedditTook() throws Exception {
        app.reddit.shape = "null";
        // The records say that the post is not marked as mature, so the comments are shown
        // without Reddit's word about the post. What they lack is its title.
        for (int i = 0; i < 3; i++) archived(i).put("over_18", false);
        archive.posts.add(new JSONObject().put("id", "post1").put("title", "Looked up").put("over_18", false));
        // Long enough for the archive to answer on a machine that is busy with other things.
        Profile.detailsNs = TimeUnit.MILLISECONDS.toNanos(1_000);
        app.reddit.lookupDelayMs = 20_000;
        List<MiniApp.Row> rows = app.scroll(USER);
        assertEquals(range(0, 3), ids(rows));
        for (MiniApp.Row row : rows) assertEquals("Looked up", row.title);
    }

    @Test
    public void anAnswerThatComesTooLateIsKeptForTheNextLook() throws Exception {
        for (int i = 0; i < 30; i++) listed(i);
        for (int i = 0; i < 30; i++) archivedInFull(i);
        archive.comment("h1", timeOf(3) + 30, USER, "hidden").put("link_title", "A post").put("over_18", false);
        Profile.archiveNs = TimeUnit.MILLISECONDS.toNanos(200);
        archive.hold();
        NoticeTesting.listen();
        List<MiniApp.Row> rows = new ArrayList<>();
        app.page(USER, null, rows, new HashSet<String>());
        // The page could not wait: it is Reddit's own, and says that there is more to come.
        assertEquals(range(0, 25), ids(rows));
        assertEquals(Arrays.asList("Arctic Shift has not answered yet. A message follows."),
                NoticeTesting.said());
        // The search went on without the page, and its answer is announced.
        archive.release();
        eventually("the answer is announced", () -> NoticeTesting.said().size() == 2);
        assertEquals("Arctic Shift answered. Refresh u/" + USER + ".", NoticeTesting.said().get(1));
        assertEquals(1, searches());
        // The next look takes that answer, without asking and without waiting.
        long started = System.nanoTime();
        rows.clear();
        app.page(USER, null, rows, new HashSet<String>());
        long tookMs = (System.nanoTime() - started) / 1_000_000;
        List<String> expected = range(0, 25);
        expected.add(3, "h1");
        assertEquals(expected.subList(0, 25), ids(rows).subList(0, 25));
        assertEquals(1, searches());
        assertTrue("took " + tookMs, tookMs < 1_000);
        assertEquals(2, NoticeTesting.said().size());
        // It is taken once. The look after that asks anew, and has the time to wait for the answer.
        Profile.archiveNs = TimeUnit.MILLISECONDS.toNanos(10_000);
        rows.clear();
        app.page(USER, null, rows, new HashSet<String>());
        assertEquals(expected.subList(0, 25), ids(rows).subList(0, 25));
        assertEquals(2, searches());
        // An archive that is slow is not one that failed.
        assertTrue(ArcticShift.available());
    }

    @Test
    public void whoeverLooksAgainWhileTheSearchIsOnItsWayIsShownTheAnswerAndNotToldToRefresh() throws Exception {
        for (int i = 0; i < 30; i++) listed(i);
        for (int i = 0; i < 30; i++) archivedInFull(i);
        archive.comment("h1", timeOf(3) + 30, USER, "hidden").put("link_title", "A post").put("over_18", false);
        Profile.archiveNs = TimeUnit.MILLISECONDS.toNanos(200);
        archive.hold();
        NoticeTesting.listen();
        List<MiniApp.Row> rows = new ArrayList<>();
        app.page(USER, null, rows, new HashSet<String>());
        assertEquals(range(0, 25), ids(rows));
        assertEquals(Arrays.asList("Arctic Shift has not answered yet. A message follows."),
                NoticeTesting.said());
        // Looked at again at once, by somebody with time to wait: the same search, and its answer.
        Profile.archiveNs = TimeUnit.MILLISECONDS.toNanos(10_000);
        Thread answer = new Thread(() -> {
            try {
                // A page asks Reddit when it has asked the archive: by then it waits for that search.
                eventually("the second look is on its way", () -> app.reddit.asked("SubmittedComments") == 2);
            } catch (Exception ignored) {
                // The answer comes all the same.
            }
            archive.release();
        });
        answer.start();
        rows.clear();
        app.page(USER, null, rows, new HashSet<String>());
        answer.join();
        List<String> expected = range(0, 25);
        expected.add(3, "h1");
        assertEquals(expected.subList(0, 25), ids(rows).subList(0, 25));
        assertEquals(1, searches());
        // The list is there. Nobody is told to refresh it.
        Thread.sleep(300);
        assertEquals(1, NoticeTesting.said().size());
        // And the answer went to that page: it is not kept for another.
        rows.clear();
        app.page(USER, null, rows, new HashSet<String>());
        assertEquals(2, searches());
    }

    @Test
    public void aPageThatCouldNotWaitIsToldWhenTheSearchFailsAfterAll() throws Exception {
        for (int i = 0; i < 30; i++) listed(i);
        // The archive is too busy, and takes longer to say so than the page can wait.
        archive.mode = "timeout";
        archive.hold();
        Profile.archiveNs = TimeUnit.MILLISECONDS.toNanos(150);
        NoticeTesting.listen();
        List<MiniApp.Row> rows = new ArrayList<>();
        app.page(USER, null, rows, new HashSet<String>());
        assertEquals(range(0, 25), ids(rows));
        assertEquals(Arrays.asList("Arctic Shift has not answered yet. A message follows."),
                NoticeTesting.said());
        archive.release();
        eventually("the end of the search is announced", () -> NoticeTesting.said().size() == 2);
        assertEquals("Arctic Shift is too busy. Try again in a while.", NoticeTesting.said().get(1));
        // Eight tries, and not one more.
        assertEquals(8, searches());
        Thread.sleep(400);
        assertEquals(8, searches());
        assertEquals(2, NoticeTesting.said().size());
    }

    @Test
    public void aLateAnswerThatHoldsNothingSaysSo() throws Exception {
        // A profile that shows nothing, of somebody the archive has nothing of either.
        Profile.aloneNs = TimeUnit.MILLISECONDS.toNanos(150);
        archive.hold();
        NoticeTesting.listen();
        List<MiniApp.Row> rows = new ArrayList<>();
        assertNull(app.page(USER, null, rows, new HashSet<String>()));
        assertTrue(rows.isEmpty());
        archive.release();
        eventually("the answer is announced", () -> NoticeTesting.said().size() == 2);
        assertEquals(Arrays.asList("Arctic Shift has not answered yet. A message follows.",
                "Arctic Shift has nothing more by u/" + USER + "."), NoticeTesting.said());
    }

    @Test
    public void aPageWithNothingOfRedditsWaitsLongerThanOneWithRows() throws Exception {
        archive.delayMs = 600;
        Profile.archiveNs = TimeUnit.MILLISECONDS.toNanos(150);
        Profile.aloneNs = TimeUnit.MILLISECONDS.toNanos(5_000);
        NoticeTesting.listen();
        // A hidden profile: there is nothing to look at but what the archive has.
        for (int i = 0; i < 10; i++) archivedInFull(i);
        List<MiniApp.Row> rows = new ArrayList<>();
        app.page(USER, null, rows, new HashSet<String>());
        assertEquals(range(0, 10), ids(rows));
        assertEquals(Collections.emptyList(), NoticeTesting.said());
        // A profile with rows of Reddit's is shown without the archive when that takes longer.
        for (int i = 0; i < 10; i++) listed(i);
        archive.delayMs = 0;
        archive.hold();
        rows.clear();
        app.page(USER, null, rows, new HashSet<String>());
        assertEquals(range(0, 10), ids(rows));
        assertEquals(Arrays.asList("Arctic Shift has not answered yet. A message follows."),
                NoticeTesting.said());
    }

    @Test
    public void theWaitForTheArchiveBeginsWhenItIsAskedAndNotWhenRedditHasAnswered() throws Exception {
        for (int i = 0; i < 10; i += 2) listed(i);
        for (int i = 0; i < 10; i++) archivedInFull(i);
        // Reddit takes most of the time a page waits for the archive, and the archive longer
        // than anybody waits. The two are asked at once, so the page has waited long enough
        // 1.6 seconds after that, and not 1.6 seconds after Reddit's 1.2.
        Profile.archiveNs = TimeUnit.MILLISECONDS.toNanos(1_600);
        app.reddit.listDelayMs = 1_200;
        archive.hold();
        NoticeTesting.listen();
        long started = System.nanoTime();
        List<MiniApp.Row> rows = new ArrayList<>();
        app.page(USER, null, rows, new HashSet<String>());
        long tookMs = (System.nanoTime() - started) / 1_000_000;
        assertEquals(Arrays.asList("c0", "c2", "c4", "c6", "c8"), ids(rows));
        assertEquals("Arctic Shift has not answered yet. A message follows.", NoticeTesting.said().get(0));
        assertTrue("took " + tookMs, tookMs < 2_400);
        archive.release();
        eventually("the answer is announced", () -> NoticeTesting.said().size() == 2);
    }

    /** A hidden profile of 150 comments that are left out for what they are, and 20 older ones that are shown. */
    private void aLongRunOfCommentsThatAreLeftOut() throws Exception {
        app.settings.over18 = false;
        app.reddit.shape = "null";
        for (int i = 0; i < 170; i++) {
            if (i < 150) archivedInFull(i).put("over_18", true).put("link_id", "t3_adult");
            else archivedInFull(i).put("link_id", "t3_plain");
        }
        post("adult", "stranger");
        post("plain", "up");
    }

    @Test
    public void lookingFurtherDownTheArchiveWaitsNoLongerThanAPageWithRows() throws Exception {
        aLongRunOfCommentsThatAreLeftOut();
        // The first answer comes at once and holds nothing to show, so the archive is asked
        // for older things, and takes its time over that. However long a page with nothing
        // of Reddit's waits for the first answer: for each further one it waits the shorter time.
        Profile.aloneNs = TimeUnit.MILLISECONDS.toNanos(8_000);
        Profile.archiveNs = TimeUnit.MILLISECONDS.toNanos(300);
        archive.holdAfter(1);
        NoticeTesting.listen();
        long started = System.nanoTime();
        List<MiniApp.Row> rows = new ArrayList<>();
        assertNull(app.page(USER, null, rows, new HashSet<String>()));
        long tookMs = (System.nanoTime() - started) / 1_000_000;
        assertTrue(rows.isEmpty());
        assertTrue("took " + tookMs, tookMs < 4_000);
        assertEquals("Arctic Shift has not answered yet. A message follows.", NoticeTesting.said().get(0));
        // That search goes on, and what it finds is there for the next look.
        archive.release();
        eventually("the answer is announced", () -> NoticeTesting.said().size() == 2);
        assertEquals("Arctic Shift answered. Refresh u/" + USER + ".", NoticeTesting.said().get(1));
        assertEquals(2, searches());
        assertEquals(range(150, 170), ids(app.scroll(USER)));
        // The first question once more, and the kept answer to the second.
        assertEquals(3, searches());
    }

    @Test
    public void leavingTheScreenEndsASearchFurtherDownTheArchiveToo() throws Exception {
        aLongRunOfCommentsThatAreLeftOut();
        // The first answer comes at once. For older things the archive is too busy, and
        // takes its time to say so.
        archive.first.add("ok");
        archive.mode = "timeout";
        archive.holdAfter(1);
        NoticeTesting.listen();
        final Call call = app.client.newCall(app.request("SubmittedComments", app.commentsVariables(USER, null)));
        Thread leave = new Thread(() -> {
            try {
                eventually("the archive is asked for older things", () -> searches() == 2);
            } catch (Exception ignored) {
                // Cancel right away then.
            }
            call.cancel();
        });
        leave.start();
        try {
            call.execute().close();
            fail("a call that was given up must not return an answer");
        } catch (IOException expected) {
            // As the app's own code would have it.
        }
        leave.join();
        // A search that went on would ask again a moment after it is turned away.
        archive.release();
        Thread.sleep(500);
        assertEquals(2, searches());
        assertEquals(Collections.emptyList(), NoticeTesting.said());
        assertTrue(ArcticShift.available());
    }

    @Test
    public void aQuestionTheArchiveIsTooBusyForIsAskedAgain() throws Exception {
        for (int i = 0; i < 30; i++) archivedInFull(i);
        // What the real archive did to about every second question on 2026-12-12.
        archive.first.addAll(Arrays.asList("timeout", "timeout", "timeout"));
        NoticeTesting.listen();
        List<MiniApp.Row> rows = new ArrayList<>();
        app.page(USER, null, rows, new HashSet<String>());
        assertEquals(range(0, 30), ids(rows));
        assertEquals(Collections.emptyList(), NoticeTesting.said());
        // The same question four times: three misses and the answer.
        assertEquals(4, searches());
        assertEquals(1, new HashSet<>(askedOfTheArchive()).size());
        assertTrue(ArcticShift.available());
    }

    @Test
    public void theWordsOfABusyArchiveCountHoweverTheyAreSent() throws Exception {
        for (int i = 0; i < 30; i++) archivedInFull(i);
        archive.first.addAll(Arrays.asList("timeout200", "timeout"));
        List<MiniApp.Row> rows = new ArrayList<>();
        app.page(USER, null, rows, new HashSet<String>());
        assertEquals(range(0, 30), ids(rows));
        assertEquals(3, searches());
    }

    @Test
    public void anArchiveThatStaysTooBusyIsAskedEightTimesAndNoMore() throws Exception {
        for (int i = 0; i < 30; i++) listed(i);
        archive.mode = "timeout";
        NoticeTesting.listen();
        List<MiniApp.Row> rows = new ArrayList<>();
        app.page(USER, null, rows, new HashSet<String>());
        assertEquals(range(0, 25), ids(rows));
        assertEquals(8, searches());
        assertEquals(Arrays.asList("Arctic Shift is too busy. This is Reddit's list only."),
                NoticeTesting.said());
    }

    @Test
    public void aQuestionTheArchiveDoesNotTakeIsNotAskedAgain() throws Exception {
        String[][] cases = {
                {"invalid", "Arctic Shift refused the request. This is Reddit's list only."},
                {"odd422", "Arctic Shift refused the request. This is Reddit's list only."},
                {"junk", "Arctic Shift sent a bad answer. This is Reddit's list only."}};
        for (String[] one : cases) {
            startOver();
            for (int i = 0; i < 30; i++) listed(i);
            archive.mode = one[0];
            NoticeTesting.listen();
            List<MiniApp.Row> rows = new ArrayList<>();
            app.page(USER, null, rows, new HashSet<String>());
            assertEquals(one[0], range(0, 25), ids(rows));
            assertEquals(one[0], 1, searches());
            assertEquals(one[0], Arrays.asList(one[1]), NoticeTesting.said());
        }
    }

    @Test
    public void whyTheArchiveGaveNoAnswerIsSaidInWordsOfItsOwn() throws Exception {
        // Broken on its side: three tries.
        for (int i = 0; i < 30; i++) listed(i);
        archive.mode = "down";
        NoticeTesting.listen();
        app.page(USER, null, new ArrayList<MiniApp.Row>(), new HashSet<String>());
        assertEquals(Arrays.asList("Arctic Shift has a problem. This is Reddit's list only."),
                NoticeTesting.said());
        assertEquals(3, searches());

        // Nobody there.
        startOver();
        for (int i = 0; i < 30; i++) listed(i);
        ShiftTesting.pointAt("http://127.0.0.1:1");
        NoticeTesting.listen();
        app.page(USER, null, new ArrayList<MiniApp.Row>(), new HashSet<String>());
        assertEquals(Arrays.asList("Arctic Shift cannot be reached. This is Reddit's list only."),
                NoticeTesting.said());

        // In the middle of a list that Reddit has more of, and at the end of one it has no more of.
        startOver();
        for (int i = 0; i < 60; i++) {
            listed(i);
            archivedInFull(i);
        }
        List<MiniApp.Row> rows = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        String next = app.page(USER, null, rows, seen);
        archive.mode = "timeout";
        NoticeTesting.listen();
        next = app.page(USER, next, rows, seen);
        assertNotNull(next);
        assertEquals(Arrays.asList("Arctic Shift is too busy. Archived items may be missing."),
                NoticeTesting.said());

        startOver();
        for (int i = 0; i < 150; i++) archivedInFull(i);
        rows.clear();
        seen.clear();
        next = app.page(USER, null, rows, seen);
        archive.mode = "timeout";
        NoticeTesting.listen();
        assertNull(app.page(USER, next, rows, seen));
        assertEquals(Arrays.asList("Arctic Shift is too busy. Pull down to try again."),
                NoticeTesting.said());
    }

    @Test
    public void anArchiveThatKeepsFailingIsLeftAloneForAWhile() throws Exception {
        for (int i = 0; i < 30; i++) listed(i);
        archive.mode = "down";
        for (int time = 0; time < 3; time++) {
            assertTrue(ArcticShift.available());
            app.page(USER, null, new ArrayList<MiniApp.Row>(), new HashSet<String>());
        }
        // Three searches in a row ended without an answer, each after three tries.
        assertEquals(9, searches());
        assertFalse(ArcticShift.available());
        assertTrue(ArcticShift.pauseLeft() > 25_000 && ArcticShift.pauseLeft() <= 30_000);
        // Now it is not asked, and no page waits for it.
        NoticeTesting.listen();
        List<MiniApp.Row> rows = new ArrayList<>();
        long started = System.nanoTime();
        app.page(USER, null, rows, new HashSet<String>());
        assertTrue((System.nanoTime() - started) / 1_000_000 < 2_000);
        assertEquals(range(0, 25), ids(rows));
        assertEquals(9, searches());
        assertEquals(Arrays.asList("Arctic Shift keeps failing. Try again in under a minute."),
                NoticeTesting.said());

        // After that while it is asked again. If it fails again, it is left alone for twice as long.
        ShiftTesting.pauseOver();
        app.page(USER, null, new ArrayList<MiniApp.Row>(), new HashSet<String>());
        assertEquals(12, searches());
        assertTrue(ArcticShift.pauseLeft() > 55_000 && ArcticShift.pauseLeft() <= 60_000);
        ShiftTesting.pauseOver();
        app.page(USER, null, new ArrayList<MiniApp.Row>(), new HashSet<String>());
        assertTrue(ArcticShift.pauseLeft() > 115_000 && ArcticShift.pauseLeft() <= 120_000);
        NoticeTesting.listen();
        app.page(USER, null, new ArrayList<MiniApp.Row>(), new HashSet<String>());
        assertEquals(Arrays.asList("Arctic Shift keeps failing. Try again in about 2 minutes."),
                NoticeTesting.said());
        assertEquals(15, searches());

        // One answer, and what was before is forgotten.
        ShiftTesting.pauseOver();
        archive.mode = "ok";
        app.page(USER, null, new ArrayList<MiniApp.Row>(), new HashSet<String>());
        assertEquals(16, searches());
        archive.mode = "down";
        for (int time = 0; time < 2; time++) {
            app.page(USER, null, new ArrayList<MiniApp.Row>(), new HashSet<String>());
            assertTrue(ArcticShift.available());
        }
        assertEquals(22, searches());
    }

    @Test
    public void anArchiveThatAsksForALongBreakIsGivenIt() throws Exception {
        for (int i = 0; i < 30; i++) listed(i);
        for (int i = 0; i < 30; i++) archivedInFull(i);
        archive.mode = "busy";
        archive.resetSeconds = 100;
        NoticeTesting.listen();
        for (int time = 0; time < 3; time++) {
            List<MiniApp.Row> rows = new ArrayList<>();
            long started = System.nanoTime();
            app.page(USER, null, rows, new HashSet<String>());
            assertTrue((System.nanoTime() - started) / 1_000_000 < 2_000);
            assertEquals(range(0, 25), ids(rows));
        }
        // Asked once. It said when to come back, and until then it is not asked.
        assertEquals(1, searches());
        String said = "Arctic Shift asked for a break. Try again in about 2 minutes.";
        assertEquals(Arrays.asList(said, said, said), NoticeTesting.said());
        // A break it asked for is not a failure of its: afterwards it is asked as ever.
        ShiftTesting.pauseOver();
        archive.mode = "ok";
        List<MiniApp.Row> rows = new ArrayList<>();
        app.page(USER, null, rows, new HashSet<String>());
        assertEquals(2, searches());
        assertTrue(ArcticShift.available());
    }

    @Test
    public void anArchiveThatKeepsAskingForShortBreaksIsNotAskedOnAndOn() throws Exception {
        for (int i = 0; i < 30; i++) listed(i);
        archive.mode = "busy";
        archive.resetSeconds = 1;
        Profile.archiveNs = TimeUnit.MILLISECONDS.toNanos(10_000);
        NoticeTesting.listen();
        List<MiniApp.Row> rows = new ArrayList<>();
        app.page(USER, null, rows, new HashSet<String>());
        assertEquals(range(0, 25), ids(rows));
        // Each break was waited out, and after the third the search was over.
        assertEquals(3, searches());
        assertEquals(Arrays.asList("Arctic Shift asked for a break. Try again in under a minute."),
                NoticeTesting.said());
    }

    @Test
    public void anAnswerThatIsTooLargeIsAskedForInSmallerPieces() throws Exception {
        for (int i = 0; i < 60; i++) archivedInFull(i);
        archive.mode = "huge";
        NoticeTesting.listen();
        assertEquals(range(0, 60), ids(app.scroll(USER)));
        assertEquals(Collections.emptyList(), NoticeTesting.said());
        // Each page: a hundred asked for, which is too much, and then twenty-five.
        List<String> limits = new ArrayList<>();
        synchronized (archive.asked) {
            for (HttpUrl url : archive.asked) limits.add(url.queryParameter("limit"));
        }
        assertEquals(Arrays.asList("100", "25", "100", "25", "100", "25"), limits);
    }

    @Test
    public void twoPagesThatWantTheSameAnswerShareOneSearch() throws Exception {
        for (int i = 0; i < 20; i++) archivedInFull(i);
        archive.hold();
        final List<List<String>> got = Collections.synchronizedList(new ArrayList<List<String>>());
        final MiniApp[] apps = {new MiniApp(), new MiniApp()};
        Thread[] lookers = new Thread[2];
        for (int i = 0; i < lookers.length; i++) {
            final MiniApp one = apps[i];
            lookers[i] = new Thread(() -> {
                try {
                    List<MiniApp.Row> rows = new ArrayList<>();
                    one.page(USER, null, rows, new HashSet<String>());
                    got.add(ids(rows));
                } catch (Exception e) {
                    got.add(Collections.singletonList(String.valueOf(e)));
                }
            });
            lookers[i].start();
        }
        // A page asks Reddit when it has asked the archive: by then both wait for a search.
        eventually("both pages are on their way", () -> apps[0].reddit.asked("SubmittedComments") == 1
                && apps[1].reddit.asked("SubmittedComments") == 1);
        archive.release();
        for (Thread looker : lookers) looker.join();
        assertEquals(Arrays.asList(range(0, 20), range(0, 20)), got);
        assertEquals(1, searches());
    }

    @Test
    public void theQuestionAboutThePostsIsAskedAgainWhenTheArchiveIsTooBusyForIt() throws Exception {
        app.reddit.shape = "null";
        // The records say that the post is not marked as mature. What they lack is its title.
        for (int i = 0; i < 3; i++) archived(i).put("over_18", false);
        archive.posts.add(new JSONObject().put("id", "post1").put("title", "Looked up").put("over_18", false));
        app.reddit.lookupDelayMs = 20_000;
        Profile.detailsNs = TimeUnit.MILLISECONDS.toNanos(1_500);
        // The list is answered at once, the question about the post at the third try.
        archive.first.addAll(Arrays.asList("ok", "timeout", "down"));
        List<MiniApp.Row> rows = new ArrayList<>();
        app.page(USER, null, rows, new HashSet<String>());
        assertEquals(range(0, 3), ids(rows));
        for (MiniApp.Row row : rows) assertEquals("Looked up", row.title);
        List<String> paths = new ArrayList<>();
        synchronized (archive.asked) {
            for (HttpUrl url : archive.asked) paths.add(url.encodedPath());
        }
        assertEquals(Arrays.asList("/api/comments/search", "/api/posts/ids", "/api/posts/ids", "/api/posts/ids"),
                paths);
    }

    @Test
    public void theQuestionAboutThePostsIsGivenUpAfterThreeTriesAndCostsOnlyTheTitles() throws Exception {
        app.reddit.shape = "null";
        for (int i = 0; i < 3; i++) archived(i).put("over_18", false);
        archive.posts.add(new JSONObject().put("id", "post1").put("title", "Looked up").put("over_18", false));
        app.reddit.lookupDelayMs = 20_000;
        Profile.detailsNs = TimeUnit.MILLISECONDS.toNanos(1_500);
        archive.first.addAll(Arrays.asList("ok", "timeout", "timeout", "timeout", "timeout"));
        List<MiniApp.Row> rows = new ArrayList<>();
        app.page(USER, null, rows, new HashSet<String>());
        assertEquals(range(0, 3), ids(rows));
        for (MiniApp.Row row : rows) assertFalse("Looked up".equals(row.title));
        eventually("the third try is made", () -> archive.asked.size() == 4);
        Thread.sleep(300);
        assertEquals(4, archive.asked.size());
        // Three searches like that in a row would not have the archive left alone: the lists were answered.
        assertTrue(ArcticShift.available());
    }

    @Test
    public void anArchiveThatAnswersInTimeIsNotCountedAsSlow() throws Exception {
        for (int i = 0; i < 30; i++) archived(i);
        archive.delayMs = 150;
        Profile.archiveNs = TimeUnit.MILLISECONDS.toNanos(5_000);
        for (int time = 0; time < 4; time++) {
            List<MiniApp.Row> rows = new ArrayList<>();
            app.page(USER, null, rows, new HashSet<String>());
            assertEquals(range(0, 30), ids(rows));
        }
        assertTrue(ArcticShift.available());
    }

    @Test
    public void aQuestionRedditDoesNotAnswerDoesNotHoldThePageUp() throws Exception {
        app.reddit.shape = "null";
        // The records say that the post is not marked as mature: these comments are shown
        // without an answer from anybody, however long anybody takes.
        for (int i = 0; i < 80; i++) archivedInFull(i);
        Profile.detailsNs = TimeUnit.MILLISECONDS.toNanos(300);
        app.reddit.lookupDelayMs = 60_000;
        long started = System.nanoTime();
        List<MiniApp.Row> rows = new ArrayList<>();
        app.page(USER, null, rows, new HashSet<String>());
        long tookMs = (System.nanoTime() - started) / 1_000_000;
        assertEquals(range(0, 80), ids(rows));
        assertTrue("took " + tookMs, tookMs < 10_000);
        for (MiniApp.Row row : rows) assertTrue(row.preview, row.preview.startsWith("[From the archive] archived "));
        // The questions were given up, the way the app gives up a request of its own: the
        // three about the comments, and the one about the post they are under.
        assertEquals(3, app.reddit.asked("LiveCommentsByIds"));
        assertEquals(1, app.reddit.asked("PostsByIds"));
        eventually("the questions are given up", () -> app.reddit.givenUp.get() == 4);

        // Three in a row without an answer: Reddit is not asked that question again for a
        // while. The one about the post failed once, which stops nothing.
        app.reddit.lookupDelayMs = 0;
        Profile.detailsNs = TimeUnit.MILLISECONDS.toNanos(10_000);
        app.page(USER, null, new ArrayList<MiniApp.Row>(), new HashSet<String>());
        assertEquals(3, app.reddit.asked("LiveCommentsByIds"));
        assertEquals(2, app.reddit.asked("PostsByIds"));
        // After that while, one question is tried, and one only.
        Profile.pauseOver();
        rows.clear();
        app.page(USER, null, rows, new HashSet<String>());
        assertEquals(4, app.reddit.asked("LiveCommentsByIds"));
        int answered = 0;
        for (MiniApp.Row row : rows) {
            if (row.preview.startsWith("[Removed or deleted] ")) answered++;
        }
        assertEquals(35, answered);
        // It was answered, so from then on all are asked again.
        app.page(USER, null, new ArrayList<MiniApp.Row>(), new HashSet<String>());
        assertEquals(7, app.reddit.asked("LiveCommentsByIds"));
    }

    @Test
    public void oneSlowQuestionCostsOnlyItsOwnAnswer() throws Exception {
        app.reddit.shape = "null";
        for (int i = 0; i < 80; i++) archivedInFull(i);
        // Long enough for the other answers to come on a machine that is busy with other things.
        Profile.detailsNs = TimeUnit.MILLISECONDS.toNanos(2_000);
        app.reddit.lookupDelayMs = 60_000;
        app.reddit.slowFor = "t1_c0";
        List<MiniApp.Row> rows = new ArrayList<>();
        app.page(USER, null, rows, new HashSet<String>());
        assertEquals(range(0, 80), ids(rows));
        // The answers to the other two were there long before the wait for the first was over.
        for (int i = 0; i < 80; i++) {
            String words = i < 35 ? "[From the archive] archived " : "[Removed or deleted] archived ";
            assertEquals(words + i, rows.get(i).preview);
        }
        eventually("the slow question is given up", () -> app.reddit.givenUp.get() == 1);
        // One failure among answers stops nothing.
        app.reddit.slowFor = null;
        app.reddit.lookupDelayMs = 0;
        app.page(USER, null, new ArrayList<MiniApp.Row>(), new HashSet<String>());
        assertEquals(6, app.reddit.asked("LiveCommentsByIds"));
    }

    @Test
    public void leavingTheScreenGivesUpTheQuestionsToRedditToo() throws Exception {
        app.reddit.shape = "null";
        for (int i = 0; i < 80; i++) archived(i);
        app.reddit.lookupDelayMs = 60_000;
        final Call call = app.client.newCall(app.request("SubmittedComments", app.commentsVariables(USER, null)));
        Thread leave = new Thread(() -> {
            try {
                eventually("the questions are asked", () -> app.reddit.asked("LiveCommentsByIds") == 3
                        && app.reddit.asked("PostsByIds") == 1);
            } catch (Exception ignored) {
                // Cancel right away then.
            }
            call.cancel();
        });
        leave.start();
        long started = System.nanoTime();
        try {
            call.execute().close();
            fail("a call that was given up must not return an answer");
        } catch (IOException expected) {
            long tookMs = (System.nanoTime() - started) / 1_000_000;
            assertTrue("took " + tookMs, tookMs < 2_500);
        }
        leave.join();
        eventually("the questions are given up", () -> app.reddit.givenUp.get() == 4);
        // That was the person's doing, not Reddit's: the next time Reddit is asked again.
        app.reddit.lookupDelayMs = 0;
        List<MiniApp.Row> rows = app.scroll(USER);
        assertEquals(6, app.reddit.asked("LiveCommentsByIds"));
        assertEquals(2, app.reddit.asked("PostsByIds"));
        for (MiniApp.Row row : rows) assertTrue(row.preview, row.preview.startsWith("[Removed or deleted] archived "));
    }

    @Test
    public void thingsThatAreNotCommentsOfThatPersonAreKeptOut() throws Exception {
        archived(0);
        // What a faulty or hostile archive might send: no id, an id that is not one, no time, someone else's.
        archive.comments.add(new JSONObject().put("author", USER).put("created_utc", timeOf(1)).put("body", "no id")
                .put("link_id", "t3_post1"));
        archive.comments.add(new JSONObject().put("author", USER).put("id", "../../x").put("created_utc", timeOf(2))
                .put("body", "bad id").put("link_id", "t3_post1"));
        archive.comments.add(new JSONObject().put("author", USER).put("id", "c3").put("body", "no time")
                .put("link_id", "t3_post1"));
        archive.comments.add(new JSONObject().put("author", USER).put("id", "c4").put("created_utc", timeOf(4))
                .put("body", "no post"));
        archive.comments.add(new JSONObject().put("author", USER).put("id", "c5").put("created_utc", timeOf(5))
                .put("body", "bad post id").put("link_id", "t3_\"},{\"x\":\""));
        archive.anyAuthor = true;
        archived(6).put("author", "Somebody_Else");
        archived(7).put("author", "[deleted]");
        archived(8).put("author", USER.toLowerCase(java.util.Locale.ROOT));
        List<MiniApp.Row> rows = app.scroll(USER);
        assertEquals(Arrays.asList("c0", "c8"), ids(rows));
        new JSONObject(app.answers.get(0));
    }

    /** What Reddit says about a comment when it is asked for it by its id. */
    private void now(int i, String state) {
        app.reddit.byId.put("t1_c" + i, FakeReddit.comment("t1_c" + i, state));
    }

    @Test
    public void whatRedditSaysTodayDecidesTheWords() throws Exception {
        app.reddit.shape = "null";
        for (int i = 0; i < 10; i++) archived(i);
        String[] states = {"up", "deleted", "moderator", "reddit", "takedown", "removed", "odd", "shell", "empty"};
        for (int i = 0; i < states.length; i++) now(i, states[i]);
        // c9: Reddit returns nothing for it.
        List<MiniApp.Row> rows = app.scroll(USER);
        String[] expected = {
                // A comment that is up is shown as it reads today. It may have been edited since the archive saw it.
                "[Not shown on profile] as it reads today",
                "[Deleted by author] archived 1",
                "[Removed by moderators] archived 2",
                "[Removed by Reddit] archived 3",
                "[Removed by Reddit] archived 4",
                // Removed, and Reddit does not say by whom: never put down to a moderator.
                "[Removed by moderators or a filter] archived 5",
                "[Removed] archived 6",
                // What Reddit leaves in place of a comment that is gone is the same for a deleted and a removed one.
                "[Removed or deleted] archived 7",
                "[Removed or deleted] archived 8",
                "[Removed or deleted] archived 9"};
        assertEquals(range(0, 10), ids(rows));
        for (int i = 0; i < 10; i++) assertEquals(expected[i], rows.get(i).preview);

        // Score and the person's own vote are Reddit's of today wherever Reddit still says.
        JSONArray edges = FakeReddit.edgesOf(app.answers.get(0));
        JSONObject up = edges.getJSONObject(0).getJSONObject("node");
        assertEquals(41, up.getInt("score"));
        assertEquals("UP", up.getString("voteState"));
        JSONObject gone = edges.getJSONObject(9).getJSONObject("node");
        assertEquals(3, gone.getInt("score"));
        assertEquals("NONE", gone.getString("voteState"));
        JSONObject shell = edges.getJSONObject(7).getJSONObject("node");
        assertEquals(3, shell.getInt("score"));
    }

    @Test
    public void redditIsAskedAboutTheCommentsTheWayTheAppAsks() throws Exception {
        app.reddit.shape = "null";
        for (int i = 0; i < 80; i++) archived(i);
        // Long enough for the questions to be with Reddit at the same time, also on a machine
        // that is busy with other things.
        app.reddit.lookupDelayMs = 1_000;
        assertEquals(80, app.scroll(USER).size());
        List<JSONObject> lookups = app.reddit.requests("LiveCommentsByIds");
        // Thirty-five at a time, which is how many posts the app itself asks about at once.
        // The questions of a page go out together, so they arrive in any order.
        assertEquals(3, lookups.size());
        List<Integer> sizes = new ArrayList<>();
        Set<String> asked = new HashSet<>();
        for (JSONObject lookup : lookups) {
            JSONArray ids = lookup.getJSONObject("variables").getJSONArray("ids");
            sizes.add(ids.length());
            for (int i = 0; i < ids.length(); i++) assertTrue(asked.add(ids.getString(i)));
            JSONObject query = lookup.getJSONObject("extensions").getJSONObject("persistedQuery");
            assertEquals(FakeReddit.COMMENTS_BY_IDS, query.getString("sha256Hash"));
            assertEquals(1, query.getInt("version"));
        }
        Collections.sort(sizes);
        assertEquals(Arrays.asList(10, 35, 35), sizes);
        // Every comment is asked about, once.
        for (int i = 0; i < 80; i++) assertTrue(asked.contains("t1_c" + i));
        // With them goes one question about the post they are all under, which is the
        // question the app asks about the posts of a list.
        List<JSONObject> posts = app.reddit.requests("PostsByIds");
        assertEquals(1, posts.size());
        JSONObject variables = posts.get(0).getJSONObject("variables");
        assertEquals("[\"t3_post1\"]", variables.getJSONArray("ids").toString());
        assertTrue(variables.getBoolean("includeDeletedPosts"));
        assertTrue(variables.getBoolean("includeUnavailablePostReason"));
        assertEquals(FakeReddit.POSTS_BY_IDS,
                posts.get(0).getJSONObject("extensions").getJSONObject("persistedQuery").getString("sha256Hash"));
        assertEquals(4, app.reddit.mostAtOnce);
        // A question is a call of its own. None of them was taken for a request for the list.
        assertEquals(1, app.reddit.asked("SubmittedComments"));
        assertEquals(1, searches());
        // Sent the way the app sends everything: signed in by the app's own code, named in the headers.
        int seen = 0;
        int seenAboutPosts = 0;
        for (Headers headers : app.reddit.headers) {
            assertEquals("Bearer app-token", headers.get("Authorization"));
            if ("PostsByIds".equals(headers.get("X-APOLLO-OPERATION-NAME"))) {
                seenAboutPosts++;
                assertEquals(FakeReddit.POSTS_BY_IDS, headers.get("X-APOLLO-OPERATION-ID"));
                assertEquals("{\"name\":\"PostsByIds\"}", headers.get("__REQUEST_TAG_OperationNameRequestTag"));
                assertEquals("PostsByIds", headers.get("__REQUEST_TAG_TimingMetricsOperationName"));
            }
            if (!"LiveCommentsByIds".equals(headers.get("X-APOLLO-OPERATION-NAME"))) continue;
            seen++;
            assertEquals(FakeReddit.COMMENTS_BY_IDS, headers.get("X-APOLLO-OPERATION-ID"));
            assertEquals("{\"name\":\"LiveCommentsByIds\"}", headers.get("__REQUEST_TAG_OperationNameRequestTag"));
            assertEquals("LiveCommentsByIds", headers.get("__REQUEST_TAG_TimingMetricsOperationName"));
        }
        assertEquals(3, seen);
        assertEquals(1, seenAboutPosts);
    }

    @Test
    public void whenRedditCannotBeAskedTheArchivesLastWordIsUsed() throws Exception {
        app.reddit.shape = "null";
        app.reddit.lookups = "errors";
        // Without Reddit's word about the post, its comments are shown only if the archive
        // has the post as not marked as mature.
        thePostIsInTheArchive();
        long later = timeOf(0) + 130_000;
        archived(0);
        archived(1).put("_meta", new JSONObject().put("retrieved_2nd_on", later).put("was_deleted_later", true)
                .put("removal_type", "removed"));
        archived(2).put("_meta", new JSONObject().put("retrieved_2nd_on", later).put("was_deleted_later", true)
                .put("removal_type", "deleted"));
        archived(3).put("_meta", new JSONObject().put("retrieved_2nd_on", later).put("was_deleted_later", true)
                .put("removal_type", "removed by reddit"));
        // Gone when the archive first looked, and there again a day later.
        archived(4).put("_meta", new JSONObject().put("retrieved_2nd_on", later).put("was_initially_deleted", true)
                .put("removal_type", "removed"));
        // Seen once, when it was minutes old. Whether it stayed that way is not known.
        archived(5).put("body", "[removed]").remove("_meta");
        archived(6).put("removal_reason", "legal");
        List<MiniApp.Row> rows = app.scroll(USER);
        String[] expected = {
                "[From the archive] archived 0",
                "[Removed by moderators or a filter, per the archive] archived 1",
                "[Deleted by author, per the archive] archived 2",
                "[Removed by Reddit, per the archive] archived 3",
                "[From the archive] archived 4",
                "[Removed by moderators or a filter, per the archive's first look] [removed]",
                "[Removed by Reddit, per the archive] archived 6"};
        for (int i = 0; i < expected.length; i++) assertEquals(expected[i], rows.get(i).preview);
    }

    @Test
    public void questionsThatRedditTurnsDownCostOnlyTheWordsAndStopSoon() throws Exception {
        for (String mode : new String[]{"errors", "down", "no-list"}) {
            startOver();
            app.reddit.shape = "null";
            app.reddit.lookups = mode;
            for (int i = 0; i < 450; i++) archived(i);
            thePostIsInTheArchive();
            List<MiniApp.Row> rows = app.scroll(USER);
            assertEquals(mode, range(0, 450), ids(rows));
            for (MiniApp.Row row : rows) assertTrue(row.preview, row.preview.startsWith("[From the archive] archived "));
            // Five pages. After three refusals in a row Reddit is not asked again for a while:
            // not about comments, which is three questions on the first page, and not about
            // the posts they are under, which is one question on each of the first three.
            assertEquals(mode, 5, searches());
            assertEquals(mode, 3, app.reddit.asked("LiveCommentsByIds"));
            assertEquals(mode, 3, app.reddit.asked("PostsByIds"));
        }
    }

    @Test
    public void questionsAboutPostsAndAboutCommentsAreStoppedApart() throws Exception {
        // Reddit turns down the questions about comments, until they are no longer asked.
        app.reddit.shape = "null";
        app.reddit.lookups = "errors";
        app.reddit.lookupsOf = "LiveCommentsByIds";
        for (int i = 0; i < 450; i++) archived(i);
        List<MiniApp.Row> rows = app.scroll(USER);
        assertEquals(range(0, 450), ids(rows));
        for (MiniApp.Row row : rows) assertTrue(row.preview, row.preview.startsWith("[From the archive] archived "));
        assertEquals(3, app.reddit.asked("LiveCommentsByIds"));
        // Posts are asked about all the same: the one these comments are under, with every
        // one of the five pages, and the posts of the other list.
        assertEquals(5, app.reddit.asked("PostsByIds"));
        archive.post("p1", timeOf(1), USER, "a post");
        app.reddit.byId.put("t3_p1", FakeReddit.post("t3_p1", "up"));
        assertEquals("[Not shown on profile] a post", app.scrollPosts(USER).get(0).title);

        // And the other way round: questions about posts are turned down, until they are no
        // longer asked, and the ones about comments are answered all the while.
        startOver();
        app.reddit.shape = "null";
        app.reddit.lookups = "errors";
        app.reddit.lookupsOf = "PostsByIds";
        for (int i = 0; i < 450; i++) archivedInFull(i);
        rows = app.scroll(USER);
        assertEquals(range(0, 450), ids(rows));
        for (MiniApp.Row row : rows) assertTrue(row.preview, row.preview.startsWith("[Removed or deleted] archived "));
        assertEquals(3, app.reddit.asked("PostsByIds"));
        // Four pages of ninety-nine comments, which is three questions each, and a last one of two.
        assertEquals(14, app.reddit.asked("LiveCommentsByIds"));
    }

    @Test
    public void textFromTheArchiveCannotBreakTheAnswer() throws Exception {
        String nasty = "quote \" backslash \\ newline \n tab \t emoji 😀 lone \uD83D end </script> \u0000  ";
        archive.comment("c0", timeOf(0), USER, nasty).put("link_title", nasty).put("subreddit", "te\"st");
        List<MiniApp.Row> rows = app.scroll(USER);
        assertEquals(1, rows.size());
        JSONArray edges = FakeReddit.edgesOf(app.answers.get(0));
        assertEquals(1, edges.length());
        assertTrue(rows.get(0).preview.contains("quote \" backslash \\ newline tab emoji 😀"));
    }

    /**
     * Writes answers of every kind the patch produces to build/archive-samples, so that
     * they can be given to the Reddit app's own parser (see docs/MAINTENANCE.md). Here it
     * is only made sure that they are JSON.
     */
    @Test
    public void samplesForTheRealParser() throws Exception {
        // Reddit's rows and the archive's on one page, with more to come.
        for (int i = 0; i < 130; i++) {
            if (i % 3 != 0) listed(i);
            archived(i);
        }
        archive.comment("p1", timeOf(1) + 7, USER, "on a profile").put("subreddit", "u_" + USER)
                .put("subreddit_name_prefixed", "u/" + USER).put("permalink", "/user/x/comments/post1/words/p1/");
        archive.comment("n1", timeOf(2) + 7, USER, "quote \" backslash \\ newline \n emoji \uD83D\uDE00 &amp; &lt;b&gt;")
                .put("score", -12.0).put("permalink", JSONObject.NULL);
        app.scroll(USER);
        MiniApp.sample("comments-mixed-first-page.json", app.answers.get(0));
        MiniApp.sample("comments-mixed-last-page.json", app.answers.get(app.answers.size() - 1));

        // No list at all, and pages that Reddit is not asked for.
        startOver();
        app.reddit.shape = "null";
        for (int i = 0; i < 230; i++) archived(i);
        app.scroll(USER);
        MiniApp.sample("comments-hidden-first-page.json", app.answers.get(0));
        MiniApp.sample("comments-hidden-archive-only-page.json", app.answers.get(1));
        MiniApp.sample("comments-hidden-last-page.json", app.answers.get(2));

        // The end of a list after a cursor that cannot be read.
        app.page(USER, "pa1:???", new ArrayList<MiniApp.Row>(), new HashSet<String>());
        MiniApp.sample("comments-end.json", app.answers.get(app.answers.size() - 1));
    }

    /** Just enough of a chain to ask the stand-in for Reddit directly. */
    private static final class OneRequest implements okhttp3.Interceptor.Chain {
        private final Request request;

        OneRequest(Request request) {
            this.request = request;
        }

        @Override
        public Request request() {
            return request;
        }

        @Override
        public Response proceed(Request request) {
            throw new UnsupportedOperationException();
        }

        @Override
        public okhttp3.Connection connection() {
            return null;
        }

        @Override
        public Call call() {
            throw new UnsupportedOperationException();
        }

        @Override
        public int connectTimeoutMillis() {
            return 0;
        }

        @Override
        public okhttp3.Interceptor.Chain withConnectTimeout(int timeout, java.util.concurrent.TimeUnit unit) {
            return this;
        }

        @Override
        public int readTimeoutMillis() {
            return 0;
        }

        @Override
        public okhttp3.Interceptor.Chain withReadTimeout(int timeout, java.util.concurrent.TimeUnit unit) {
            return this;
        }

        @Override
        public int writeTimeoutMillis() {
            return 0;
        }

        @Override
        public okhttp3.Interceptor.Chain withWriteTimeout(int timeout, java.util.concurrent.TimeUnit unit) {
            return this;
        }
    }
}
