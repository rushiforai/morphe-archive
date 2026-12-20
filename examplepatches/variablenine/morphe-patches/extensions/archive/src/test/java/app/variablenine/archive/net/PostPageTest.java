package app.variablenine.archive.net;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;

import app.variablenine.archive.core.FeaturesTesting;
import app.variablenine.archive.core.NoticeTesting;
import app.variablenine.archive.core.OwnTesting;
import app.variablenine.archive.core.Switches.Switch;
import app.variablenine.archive.core.SwitchesTesting;
import app.variablenine.archive.core.ViewerTesting;
import app.variablenine.archive.gql.PostTextTest;
import app.variablenine.archive.gql.ThreadSample;
import app.variablenine.archive.shift.ArcticShift;
import app.variablenine.archive.shift.ShiftTesting;
import okhttp3.Response;

/** The comments of a post on their way from Reddit to the app, with the archive asked in between. */
public class PostPageTest {

    private static final long THEN = 1_800_000_000L;

    private FakeArchive archive;
    private MiniApp app;
    private ThreadSample sample;

    @Before
    public void setUp() throws Exception {
        archive = new FakeArchive();
        ShiftTesting.pointAt(archive.base());
        Profile.reset();
        PostPage.reset();
        app = new MiniApp();
        NoticeTesting.listen();
        // What Reddit lists no more is looked for behind the app's back, with questions of
        // its own. That has its own tests, in UnlistedTest.
        SwitchesTesting.off(Switch.UNLISTED);
        // A post with one comment that is gone and one that answers it.
        sample = new ThreadSample();
        sample.comment(0, null, "c0", "Someone", "hello");
        sample.gap(1, "t1_c0", "MODERATOR");
        sample.comment(2, "t1_gone1", "c2", "Someone", "what did it say?");
        archive.comment("gone1", THEN, "Alice", "the text that was removed").put("link_id", "t3_post1");
    }

    @After
    public void tearDown() {
        SwitchesTesting.restore();
        PostPage.reset();
        ShiftTesting.restore();
        OwnTesting.restore();
        ViewerTesting.restore();
        NoticeTesting.restore();
        FeaturesTesting.restore();
        archive.close();
    }

    /** What the app receives when it asks for comments and Reddit answers this. */
    private String load(String operation, String reddit) throws Exception {
        app.reddit.canned = reddit;
        JSONObject variables = new JSONObject().put("id", "t3_post1").put("sortType", "CONFIDENCE");
        try (Response response = app.client.newCall(app.request(operation, variables)).execute()) {
            assertEquals(200, response.code());
            // What the app's own code reads off an answer stays on it.
            assertEquals("kept", response.header("x-reddit-something"));
            return response.body().string();
        }
    }

    private static String textOf(String answer, String id) throws Exception {
        JSONObject node = ThreadSample.nodeOf(answer, id);
        return node == null ? null : node.getJSONObject("content").getString("markdown");
    }

    @Test
    public void aCommentThatIsGoneComesBackWithTheArchivesText() throws Exception {
        String out = load("PostComments", sample.text());
        assertEquals("the text that was removed", textOf(out, "gone1"));
        assertEquals("hello", textOf(out, "c0"));
        // One question, about that comment and no other, and nothing in it about who asks.
        assertEquals(1, archive.asked.size());
        assertEquals("/api/comments/ids", archive.asked.get(0).encodedPath());
        assertEquals("gone1", archive.asked.get(0).queryParameter("ids"));
        assertNull(archive.headers.get(0).get("Authorization"));
        assertTrue(NoticeTesting.said().isEmpty());
        // Reddit was asked what the app asked, once.
        assertEquals(1, app.reddit.asked("PostComments"));
    }

    @Test
    public void theAnswerAboutOneCommentIsFilledTheSameWay() throws Exception {
        String out = load("GetCommentByIdWithChildren", sample.textOfComment());
        assertEquals("the text that was removed", textOf(out, "gone1"));
    }

    @Test
    public void commentsWithNothingMissingAreHandedOnAsTheyAreAndNobodyIsAsked() throws Exception {
        sample = new ThreadSample();
        sample.comment(0, null, "c0", "Someone", "hello");
        String reddit = sample.text();
        assertEquals(reddit, load("PostComments", reddit));
        assertTrue(archive.asked.isEmpty());
    }

    @Test
    public void withoutThePatchForItNothingIsDone() throws Exception {
        FeaturesTesting.applied(true, false);
        String reddit = sample.text();
        assertEquals(reddit, load("PostComments", reddit));
        assertTrue(archive.asked.isEmpty());
    }

    @Test
    public void anArchiveThatTakesTooLongDoesNotHoldTheCommentsAndItsAnswerIsKept() throws Exception {
        PostPage.waitNs = 150_000_000L;
        archive.hold();
        String reddit = sample.text();
        assertEquals(reddit, load("PostComments", reddit));
        assertEquals(Collections.singletonList(Messages.COMMENTS_LATE), NoticeTesting.said());

        // The question was not given up. Once it is answered, the next look has the text,
        // and the archive is not asked again.
        archive.release();
        String out = null;
        for (int i = 0; i < 200 && (out == null || textOf(out, "gone1") == null); i++) {
            Thread.sleep(25);
            out = load("PostComments", reddit);
        }
        assertNotNull(out);
        assertEquals("the text that was removed", textOf(out, "gone1"));
        assertEquals(1, archive.asked.size());
    }

    @Test
    public void anArchiveThatFailsLeavesRedditsAnswerAndSaysSo() throws Exception {
        archive.mode = "down";
        String reddit = sample.text();
        assertEquals(reddit, load("PostComments", reddit));
        assertEquals(Collections.singletonList(Messages.noComments(ArcticShift.Trouble.DOWN)), NoticeTesting.said());
    }

    @Test
    public void whatRedditSendsThatIsNoListOfCommentsIsHandedOn() throws Exception {
        for (String reddit : new String[]{"<html>Too many requests</html>", "",
                "{\"errors\":[{\"message\":\"no\"}],\"data\":null}", "{\"data\":{\"postInfoById\":null}}"}) {
            assertEquals(reddit, load("PostComments", reddit));
        }
        assertTrue(archive.asked.isEmpty());
        assertTrue(NoticeTesting.said().isEmpty());
    }

    @Test
    public void whoeverIsShownNoMatureContentGetsNothingUnderAPostThatMayBeMature() throws Exception {
        ViewerTesting.mature(false);
        // Reddit marks the post.
        sample.mature = Boolean.TRUE;
        String marked = sample.text();
        assertEquals(marked, load("PostComments", marked));
        // Reddit does not say, and has not said before.
        PostPage.reset();
        String later = sample.nextText();
        assertEquals(later, load("PostComments", later));
        assertTrue(archive.asked.isEmpty());

        // Reddit says the post is not marked: then, and for the comments loaded after them.
        sample.mature = Boolean.FALSE;
        assertEquals("the text that was removed", textOf(load("PostComments", sample.text()), "gone1"));
        assertEquals("the text that was removed", textOf(load("PostComments", later), "gone1"));
    }

    @Test
    public void whoeverIsShownMatureContentGetsTheTextUnderAnyPost() throws Exception {
        ViewerTesting.mature(true);
        sample.mature = Boolean.TRUE;
        assertEquals("the text that was removed", textOf(load("PostComments", sample.text()), "gone1"));
    }

    // ---- the post itself -------------------------------------------------------------------------

    /** What the app receives when it asks about posts by their ids and Reddit answers this. */
    private String loadPost(String reddit, String... ids) throws Exception {
        app.reddit.canned = reddit;
        JSONArray list = new JSONArray();
        for (String id : ids) list.put(id);
        JSONObject variables = new JSONObject().put("ids", list).put("includeDeletedPosts", false);
        try (Response response = app.client.newCall(app.request("PostsByIds", variables)).execute()) {
            assertEquals(200, response.code());
            assertEquals("kept", response.header("x-reddit-something"));
            return response.body().string();
        }
    }

    private static String removedPost() throws Exception {
        return PostTextTest.answer(PostTextTest.post("MODERATOR", PostTextTest.emptied("[removed]")));
    }

    private static String bodyOf(String answer) throws Exception {
        return new JSONObject(answer).getJSONObject("data").getJSONArray("postsInfoByIds").getJSONObject(0)
                .getJSONObject("content").getString("markdown");
    }

    @Test
    public void aPostWhoseTextIsGoneGetsTheArchivesText() throws Exception {
        archive.post("post1", THEN, "Alice", "A title").put("selftext", "what the post said");
        String out = loadPost(removedPost(), "t3_post1");
        assertEquals("what the post said", bodyOf(out));
        MiniApp.sample("thread-post-text.json", out);
        // One question, about that post and no other, and nothing in it about who asks.
        assertEquals(1, archive.asked.size());
        assertEquals("/api/posts/ids", archive.asked.get(0).encodedPath());
        assertEquals("post1", archive.asked.get(0).queryParameter("ids"));
        assertNull(archive.headers.get(0).get("Authorization"));
        assertTrue(NoticeTesting.said().isEmpty());
        assertEquals(1, app.reddit.asked("PostsByIds"));

        // Opened again, the archive is not asked again.
        assertEquals("what the post said", bodyOf(loadPost(removedPost(), "t3_post1")));
        assertEquals(1, archive.asked.size());
    }

    @Test
    public void aPostThatHasItsTextOrIsAskedAboutWithOthersIsHandedOnAsItIs() throws Exception {
        archive.post("post1", THEN, "Alice", "A title");
        String whole = PostTextTest.answer(PostTextTest.post(null, PostTextTest.emptied("still here")));
        assertEquals(whole, loadPost(whole, "t3_post1"));
        // The lists of the app ask about many posts at once. Those answers are not read.
        String removed = removedPost();
        assertEquals(removed, loadPost(removed, "t3_post1", "t3_post2"));
        // An archive that has no text for the post changes nothing either, and that is not worth a word.
        assertTrue(archive.asked.isEmpty());
        archive.posts.clear();
        assertEquals(removed, loadPost(removed, "t3_post1"));
        assertEquals(1, archive.asked.size());
        assertTrue(NoticeTesting.said().isEmpty());
    }

    @Test
    public void withoutThePatchForItAPostIsNotTouched() throws Exception {
        FeaturesTesting.applied(true, false);
        archive.post("post1", THEN, "Alice", "A title");
        String removed = removedPost();
        assertEquals(removed, loadPost(removed, "t3_post1"));
        assertTrue(archive.asked.isEmpty());
    }

    @Test
    public void anArchiveThatFailsOrTakesTooLongLeavesThePostAndSaysSo() throws Exception {
        archive.post("post1", THEN, "Alice", "A title").put("selftext", "what the post said");
        String removed = removedPost();
        archive.mode = "down";
        assertEquals(removed, loadPost(removed, "t3_post1"));
        assertEquals(Collections.singletonList(Messages.noPost(ArcticShift.Trouble.DOWN)), NoticeTesting.said());
    }

    @Test
    public void aSlowArchiveDoesNotHoldThePostAndItsAnswerIsKept() throws Exception {
        archive.post("post1", THEN, "Alice", "A title").put("selftext", "what the post said");
        PostPage.waitNs = 150_000_000L;
        archive.hold();
        String removed = removedPost();
        assertEquals(removed, loadPost(removed, "t3_post1"));
        assertEquals(Collections.singletonList(Messages.POST_LATE), NoticeTesting.said());
        archive.release();
        String out = removed;
        for (int i = 0; i < 200 && out.equals(removed); i++) {
            Thread.sleep(25);
            out = loadPost(removed, "t3_post1");
        }
        assertEquals("what the post said", bodyOf(out));
        assertEquals(1, archive.asked.size());
    }

    @Test
    public void whoeverIsShownNoMatureContentGetsNoTextOfAPostThatMayBeMature() throws Exception {
        ViewerTesting.mature(false);
        archive.post("post1", THEN, "Alice", "A title").put("selftext", "what the post said");
        // Reddit marks the post, or does not say.
        String marked = PostTextTest.answer(PostTextTest.post("MODERATOR", PostTextTest.emptied("[removed]")).put("isNsfw", true));
        assertEquals(marked, loadPost(marked, "t3_post1"));
        JSONObject silent = PostTextTest.post("MODERATOR", PostTextTest.emptied("[removed]"));
        silent.remove("isNsfw");
        assertEquals(PostTextTest.answer(silent), loadPost(PostTextTest.answer(silent), "t3_post1"));
        assertTrue(archive.asked.isEmpty());
        // Reddit says it is not marked, but the archive saw it marked.
        archive.posts.get(0).put("over_18", true);
        assertEquals(removedPost(), loadPost(removedPost(), "t3_post1"));
        // Neither marks it. What the archive said before is forgotten for this.
        ShiftTesting.pointAt(archive.base());
        archive.posts.get(0).put("over_18", false);
        assertEquals("what the post said", bodyOf(loadPost(removedPost(), "t3_post1")));
        // Somebody who is shown mature content gets it whatever the marks say.
        ViewerTesting.mature(true);
        assertEquals("what the post said", bodyOf(loadPost(marked, "t3_post1")));
    }

    // Where the archive has nothing of what is gone.

    /** Comments of which the one that is gone is not in the archive. */
    private static String gapTheArchiveLacks() throws Exception {
        ThreadSample other = new ThreadSample();
        other.comment(0, null, "c0", "Someone", "hello");
        other.gap(1, "t1_c0", "MODERATOR");
        other.comment(2, "t1_gone9", "c2", "Someone", "what did it say?");
        return other.text();
    }

    private static void eventuallySaid(int messages) throws Exception {
        long until = System.nanoTime() + 10_000_000_000L;
        while (NoticeTesting.said().size() < messages) {
            if (System.nanoTime() - until > 0) throw new AssertionError("said: " + NoticeTesting.said());
            Thread.sleep(10);
        }
    }

    @Test
    public void whereTheArchiveHasNoneOfTheCommentsThatAreGoneItSaysSo() throws Exception {
        String reddit = gapTheArchiveLacks();
        String out = load("PostComments", reddit);
        // Nothing to put in: Reddit's answer, and a word about why there is still a gap.
        assertEquals(new JSONObject(reddit).toString(), new JSONObject(out).toString());
        eventuallySaid(1);
        assertEquals(Collections.singletonList("Arctic Shift has none of the removed comments here."),
                NoticeTesting.said());
    }

    @Test
    public void anArchiveThatHasFallenBehindIsSaidToBe() throws Exception {
        // The archive stopped taking in what is new a day and nine hours ago.
        ShiftTesting.setTheTime();
        archive.newest = ShiftTesting.NOW - 33 * 3600;
        load("PostComments", gapTheArchiveLacks());
        eventuallySaid(1);
        assertEquals(Collections.singletonList("Arctic Shift has none of these. It is 33 hours behind."),
                NoticeTesting.said());
        // How far behind it is is asked once in a while, not for every page.
        load("PostComments", gapTheArchiveLacks());
        Thread.sleep(200);
        int howFar = 0;
        for (okhttp3.HttpUrl asked : archive.asked) {
            if (asked.encodedPath().equals("/api/comments/search")) howFar++;
        }
        assertEquals(1, howFar);
    }

    @Test
    public void aPostTheArchiveHasNoTextOfIsSaidToBeMissing() throws Exception {
        // The archive does not know the post at all.
        String out = loadPost(removedPost(), "t3_post1");
        assertEquals("[removed]", bodyOf(out));
        eventuallySaid(1);
        assertEquals(Collections.singletonList("Arctic Shift has no text for this post."), NoticeTesting.said());
    }

    @Test
    public void anEditedPostGetsTheArchivesEarlierTextBelowItsOwn() throws Exception {
        archive.post("post1", THEN, "Alice", "A title").put("selftext", "what the post said at first");
        String reddit = PostTextTest.answer(PostTextTest.editedPost("what the post says now"));
        String out = loadPost(reddit, "t3_post1");
        MiniApp.sample("thread-post-edited.json", out);
        assertEquals("what the post says now", bodyOf(out));
        String drawn = new JSONObject(out).getJSONObject("data").getJSONArray("postsInfoByIds").getJSONObject(0)
                .getJSONObject("content").getString("richtext");
        assertTrue(drawn, drawn.contains("what the post says now"));
        assertTrue(drawn, drawn.contains("which first saw this post 5 seconds after it was posted:"));
        assertTrue(drawn, drawn.contains("what the post said at first"));
        assertEquals(1, archive.asked.size());
        assertEquals("post1", archive.asked.get(0).queryParameter("ids"));
        assertTrue(NoticeTesting.said().isEmpty());
    }

    @Test
    public void nothingIsSaidAboutAnEditedPostTheArchiveHasNothingFor() throws Exception {
        String reddit = PostTextTest.answer(PostTextTest.editedPost("what the post says now"));
        // The archive does not know the post.
        assertEquals(reddit, loadPost(reddit, "t3_post1"));
        // It knows it, and looked after the change.
        archive.post("post2", THEN, "Alice", "A title").put("retrieved_on", THEN + 7200);
        String other = PostTextTest.answer(PostTextTest.editedPost("what the post says now").put("id", "t3_post2"));
        assertEquals(other, loadPost(other, "t3_post2"));
        // It gives no answer.
        archive.mode = "down";
        String third = PostTextTest.answer(PostTextTest.editedPost("what the post says now").put("id", "t3_post3"));
        assertEquals(third, loadPost(third, "t3_post3"));
        // Or none in time.
        archive.mode = "ok";
        PostPage.waitNs = 150_000_000L;
        archive.hold();
        String fourth = PostTextTest.answer(PostTextTest.editedPost("what the post says now").put("id", "t3_post4"));
        assertEquals(fourth, loadPost(fourth, "t3_post4"));
        archive.release();
        Thread.sleep(200);
        assertTrue(NoticeTesting.said().toString(), NoticeTesting.said().isEmpty());
    }

    @Test
    public void aPostByADeletedAccountGetsItsAuthorsNameFromTheArchive() throws Exception {
        archive.post("post1", THEN, "Alice", "A title");
        String reddit = PostTextTest.answer(PostTextTest.postBy("DeletedRedditor", "[deleted]",
                PostTextTest.emptied("words that are still there")));
        String out = loadPost(reddit, "t3_post1");
        MiniApp.sample("thread-post-nameless.json", out);
        JSONObject post = new JSONObject(out).getJSONObject("data").getJSONArray("postsInfoByIds").getJSONObject(0);
        assertEquals("Alice", post.getJSONObject("authorInfo").getString("name"));
        assertEquals("Redditor", post.getJSONObject("authorInfo").getString("__typename"));
        assertEquals(1, archive.asked.size());
        assertTrue(NoticeTesting.said().isEmpty());

        // An archive that does not know the post leaves it as it is, without a word.
        String other = PostTextTest.answer(PostTextTest.postBy("DeletedRedditor", "[deleted]",
                PostTextTest.emptied("words")).put("id", "t3_post2"));
        assertEquals(other, loadPost(other, "t3_post2"));
        Thread.sleep(200);
        assertTrue(NoticeTesting.said().toString(), NoticeTesting.said().isEmpty());
    }

    @Test
    public void aPostByASuspendedAccountIsMarkedAndTheArchiveIsNotAsked() throws Exception {
        String reddit = PostTextTest.answer(PostTextTest.postBy("UnavailableRedditor", "Bob", PostTextTest.emptied("words")));
        String out = loadPost(reddit, "t3_post1");
        MiniApp.sample("thread-post-suspended.json", out);
        JSONObject post = new JSONObject(out).getJSONObject("data").getJSONArray("postsInfoByIds").getJSONObject(0);
        assertEquals("\uD83D\uDEAB suspended account", post.getJSONObject("authorFlair").getString("text"));
        assertEquals("Bob", post.getJSONObject("authorInfo").getString("name"));
        assertTrue(archive.asked.isEmpty());
    }

    @Test
    public void whatIsSwitchedOffUnderAPostIsLeftAsRedditShowsItAndNotAskedAbout() throws Exception {
        SwitchesTesting.off(Switch.COMMENTS);
        String reddit = sample.text();
        assertEquals(reddit, load("PostComments", reddit));
        assertTrue(archive.asked.isEmpty());

        SwitchesTesting.restore();
        SwitchesTesting.off(Switch.POST_TEXT, Switch.UNLISTED);
        archive.post("post1", THEN, "Alice", "A title").put("selftext", "what the post said");
        String post = removedPost();
        assertEquals(post, loadPost(post, "t3_post1"));
        assertTrue(archive.asked.isEmpty());
        assertTrue(NoticeTesting.said().isEmpty());
        // The comments under it are a switch of their own.
        assertEquals("the text that was removed", textOf(load("PostComments", reddit), "gone1"));
    }

    @Test
    public void withEverythingAboutAPostsPageSwitchedOffItsAnswersAreNotEvenRead() throws Exception {
        SwitchesTesting.off(Switch.COMMENTS, Switch.UNLISTED, Switch.POST_TEXT, Switch.EDITS, Switch.NAMES);
        // Not one that could be understood: handed on as it came.
        assertEquals("{\"data\":", load("PostComments", "{\"data\":"));
        assertEquals("{\"data\":", loadPost("{\"data\":", "t3_post1"));
        assertTrue(archive.asked.isEmpty());
    }
}
