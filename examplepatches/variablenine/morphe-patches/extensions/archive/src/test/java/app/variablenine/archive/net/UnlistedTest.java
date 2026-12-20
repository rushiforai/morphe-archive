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

import app.variablenine.archive.core.FeaturesTesting;
import app.variablenine.archive.core.NoticeTesting;
import app.variablenine.archive.core.OwnTesting;
import app.variablenine.archive.core.Switches.Switch;
import app.variablenine.archive.core.SwitchesTesting;
import app.variablenine.archive.core.ViewerTesting;
import app.variablenine.archive.gql.ThreadSample;
import app.variablenine.archive.shift.ShiftTesting;
import okhttp3.Response;

/**
 * Comments that Reddit no longer lists under a post: looked for behind the app's back
 * while it has Reddit's answer already, and put in the next time it loads the comments.
 */
public class UnlistedTest {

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
        app.reddit.cannedFor = "PostComments";
        NoticeTesting.listen();
        // A post with a comment and an answer to it, and nothing that can be seen to be missing.
        sample = new ThreadSample();
        sample.comment(0, null, "c0", "Someone", "hello");
        sample.trees.getJSONObject(0).put("childCount", 1);
        sample.comment(1, "t1_c0", "c1", "Other", "hello yourself");
        has("c0", 0, "t3_post1", "hello");
        has("c1", 60, "t1_c0", "hello yourself");
        // Removed by a moderator, and nobody had answered it.
        has("lost1", 120, "t3_post1", "what the moderators removed");
        app.reddit.byId.put("t1_lost1", FakeReddit.comment("t1_lost1", "moderator"));
        // Gone, with an answer that is gone as well. Reddit returns a shell for the one and nothing for the other.
        has("lost2", 180, "t1_c0", "gone, and so is what answered it");
        app.reddit.byId.put("t1_lost2", FakeReddit.comment("t1_lost2", "shell"));
        has("lost3", 240, "t1_lost2", "the answer to it");
        // The archive has it and Reddit shows it to whoever asks: a comment like any other.
        has("live9", 300, "t3_post1", "still there");
        app.reddit.byId.put("t1_live9", FakeReddit.comment("t1_live9", "up"));
    }

    @After
    public void tearDown() throws Exception {
        settle();
        SwitchesTesting.restore();
        PostPage.reset();
        ShiftTesting.restore();
        OwnTesting.restore();
        ViewerTesting.restore();
        NoticeTesting.restore();
        FeaturesTesting.restore();
        archive.close();
    }

    private void has(String id, long after, String parent, String body) throws Exception {
        archive.comment(id, THEN + after, "Alice", body).put("link_id", "t3_post1").put("parent_id", parent);
    }

    /** Waits until nothing is being looked for any more. */
    private static void settle() throws Exception {
        for (int i = 0; i < 1_000 && Unlisted.busy(); i++) Thread.sleep(10);
        assertFalse(Unlisted.busy());
    }

    /** What the app receives when it asks for comments and Reddit answers this. */
    private String load(String reddit, String after) throws Exception {
        app.reddit.canned = reddit;
        JSONObject variables = new JSONObject().put("id", "t3_post1").put("sortType", "CONFIDENCE");
        if (after != null) variables.put("after", after);
        try (Response response = app.client.newCall(app.request("PostComments", variables)).execute()) {
            assertEquals(200, response.code());
            assertEquals("kept", response.header("x-reddit-something"));
            return response.body().string();
        }
    }

    private static List<String> shape(String answer) throws Exception {
        List<String> shape = new ArrayList<>();
        JSONArray trees = ThreadSample.treesOf(answer);
        for (int i = 0; i < trees.length(); i++) {
            JSONObject entry = trees.getJSONObject(i);
            JSONObject node = entry.optJSONObject("node");
            shape.add(entry.getInt("depth") + ":" + (node == null ? "more" : node.getString("id").substring(3)));
        }
        return shape;
    }

    private static String textOf(String answer, String id) throws Exception {
        JSONObject node = ThreadSample.nodeOf(answer, id);
        return node == null ? null : node.getJSONObject("content").getString("markdown");
    }

    @Test
    public void whatRedditListsNoMoreIsFoundBehindTheAppsBackAndPutInTheNextTime() throws Exception {
        String reddit = sample.text();
        // The app gets Reddit's answer as it is, and does not wait for anybody.
        archive.hold();
        assertEquals(reddit, load(reddit, null));
        assertTrue(NoticeTesting.said().isEmpty());
        archive.release();
        settle();

        // The archive was asked one thing: which comments it has of the post.
        assertEquals(1, archive.asked.size());
        assertEquals("/api/comments/search", archive.asked.get(0).encodedPath());
        assertEquals("post1", archive.asked.get(0).queryParameter("link_id"));
        assertNull(archive.asked.get(0).queryParameter("author"));
        assertNull(archive.headers.get(0).get("Authorization"));
        // Reddit was asked once about the ones it does not list, the way the app asks.
        List<JSONObject> questions = app.reddit.requests("LiveCommentsByIds");
        assertEquals(1, questions.size());
        assertEquals("[\"t1_lost1\",\"t1_lost2\",\"t1_lost3\",\"t1_live9\"]",
                questions.get(0).getJSONObject("variables").getJSONArray("ids").toString());
        assertEquals(Collections.singletonList(Messages.unlisted(3)), NoticeTesting.said());

        String out = load(reddit, null);
        MiniApp.sample("thread-unlisted.json", out);
        assertEquals(Arrays.asList("0:c0", "1:c1", "1:lost2", "2:lost3", "0:lost1"), shape(out));
        assertEquals("[Removed by moderators] what the moderators removed",
                ThreadSample.nodeOf(out, "lost1").getJSONObject("content").getString("preview"));
        assertTrue(textOf(out, "lost3").endsWith("the answer to it"));
        assertEquals("Alice", ThreadSample.nodeOf(out, "lost2").getJSONObject("authorInfo").getString("name"));
        // What Reddit lists itself stays exactly as it was.
        assertEquals(ThreadSample.treesOf(reddit).getJSONObject(0).toString(),
                ThreadSample.treesOf(out).getJSONObject(0).toString());
        settle();
        // Nobody is asked again about what is known, and nothing is said twice.
        assertEquals(1, archive.asked.size());
        assertEquals(1, app.reddit.asked("LiveCommentsByIds"));
        assertEquals(1, NoticeTesting.said().size());
    }

    @Test
    public void commentsThatFollowOthersGetWhatAnsweredThemAndNotWhatAnsweredThePost() throws Exception {
        has("lost4", 400, "t1_d0", "answered further down");
        load(sample.text(), null);
        settle();
        // The next part of the post's comments, with the comment whose answer is gone.
        ThreadSample next = new ThreadSample();
        next.comment(0, null, "d0", "Someone", "further down");
        String later = next.nextText();
        assertEquals(later, load(later, "cursor-1"));
        settle();
        // Asked about the one that came into view, and about no comment a second time.
        List<JSONObject> questions = app.reddit.requests("LiveCommentsByIds");
        assertEquals(2, questions.size());
        assertEquals("[\"t1_lost4\"]", questions.get(1).getJSONObject("variables").getJSONArray("ids").toString());
        assertEquals(Arrays.asList(Messages.unlisted(3), Messages.unlisted(1)), NoticeTesting.said());
        // The archive had said what it has of the post.
        assertEquals(1, archive.asked.size());

        assertEquals(Arrays.asList("0:d0", "1:lost4"), shape(load(later, "cursor-1")));
    }

    @Test
    public void whereRedditDoesNotAnswerTheQuestionNothingIsPutInAndNothingIsSaid() throws Exception {
        app.reddit.lookups = "down";
        String reddit = sample.text();
        assertEquals(reddit, load(reddit, null));
        settle();
        assertEquals(reddit, load(reddit, null));
        settle();
        assertTrue(NoticeTesting.said().isEmpty());
    }

    @Test
    public void anAnswerThatMayBeCutShortSaysNothingAboutWhatIsNotInIt() throws Exception {
        // Reddit puts something in its answer that cannot be put next to any of the comments.
        app.reddit.byId.put("t1_lost1", "{\"__typename\":\"SomethingNew\"}");
        String reddit = sample.text();
        load(reddit, null);
        settle();
        // The shell says of one that it is gone. Of the one Reddit left out nothing is known now.
        assertEquals(Collections.singletonList(Messages.unlisted(1)), NoticeTesting.said());
        assertEquals(Arrays.asList("0:c0", "1:c1", "1:lost2"), shape(load(reddit, null)));
    }

    @Test
    public void anArchiveThatFailsIsNotWaitedForAndNothingIsSaid() throws Exception {
        archive.mode = "down";
        String reddit = sample.text();
        assertEquals(reddit, load(reddit, null));
        settle();
        assertEquals(0, app.reddit.asked("LiveCommentsByIds"));
        assertTrue(NoticeTesting.said().isEmpty());
    }

    @Test
    public void switchedOffNobodyIsAskedAboutAPostThatHasNothingMissing() throws Exception {
        SwitchesTesting.off(Switch.UNLISTED);
        String reddit = sample.text();
        assertEquals(reddit, load(reddit, null));
        assertFalse(Unlisted.busy());
        assertTrue(archive.asked.isEmpty());
        assertEquals(0, app.reddit.asked("LiveCommentsByIds"));
    }

    @Test
    public void whoeverIsShownNoMatureContentHasNothingLookedForUnderAPostThatMayBeMature() throws Exception {
        ViewerTesting.mature(false);
        sample.mature = Boolean.TRUE;
        String marked = sample.text();
        assertEquals(marked, load(marked, null));
        assertFalse(Unlisted.busy());
        assertTrue(archive.asked.isEmpty());
        assertEquals(0, app.reddit.asked("LiveCommentsByIds"));

        // Reddit says the post is not marked.
        sample.mature = Boolean.FALSE;
        load(sample.text(), null);
        settle();
        assertEquals(1, archive.asked.size());
    }

    @Test
    public void commentsThatAreGoneInPlaceAndOnesThatAreListedNoMoreComeBackTogether() throws Exception {
        sample.gap(0, null, "MODERATOR");
        sample.comment(1, "t1_gone1", "c2", "Someone", "what did it say?");
        has("gone1", 30, "t3_post1", "the text that was removed");
        has("c2", 90, "t1_gone1", "what did it say?");
        String reddit = sample.text();
        String out = load(reddit, null);
        assertEquals("the text that was removed", textOf(out, "gone1"));
        settle();
        out = load(reddit, null);
        assertEquals("the text that was removed", textOf(out, "gone1"));
        assertEquals(Arrays.asList("0:c0", "1:c1", "1:lost2", "2:lost3", "0:gone1", "1:c2", "0:lost1"), shape(out));
    }
}
