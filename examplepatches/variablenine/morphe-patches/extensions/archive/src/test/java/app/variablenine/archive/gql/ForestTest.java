package app.variablenine.archive.gql;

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
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import app.variablenine.archive.core.Switches.Switch;
import app.variablenine.archive.core.SwitchesTesting;
import app.variablenine.archive.core.Times;
import app.variablenine.archive.shift.ShiftTesting;
import app.variablenine.archive.shift.Thing;

/** The comments under a post, and what the archive adds to them. */
public class ForestTest {

    private static final long THEN = 1_800_000_000L;

    private ThreadSample sample;
    private final Map<String, Thing> archive = new HashMap<>();

    @Before
    public void setUp() {
        ShiftTesting.setTheTime();
        sample = new ThreadSample();
        archive.clear();
    }

    @After
    public void tearDown() {
        SwitchesTesting.restore();
        ShiftTesting.restore();
    }

    /** A comment as the archive hands it out when it is asked by id. */
    private static JSONObject record(String id, String author, String body) throws Exception {
        return new JSONObject().put("id", id).put("created_utc", THEN).put("author", author)
                .put("author_fullname", "t2_" + author.toLowerCase()).put("body", body).put("link_id", "t3_post1")
                .put("parent_id", "t3_post1").put("retrieved_on", THEN + 12).put("score", 12);
    }

    private void has(JSONObject record) {
        Thing thing = Thing.comment(record);
        assertNotNull(thing);
        archive.put(thing.id, thing);
    }

    private Forest.Written written() throws Exception {
        return Forest.read(sample.text()).write(archive);
    }

    private static List<String> list(Set<String> set) {
        return new ArrayList<>(set);
    }

    /** The paragraphs of a comment's text as the app draws it, each as its plain words. */
    private static List<String> drawn(JSONObject node) throws Exception {
        JSONArray blocks = new JSONObject(node.getJSONObject("content").getString("richtext")).getJSONArray("document");
        List<String> out = new ArrayList<>();
        for (int i = 0; i < blocks.length(); i++) {
            JSONObject block = blocks.getJSONObject(i);
            if (!block.has("c")) {
                out.add("<" + block.getString("e") + ">");
                continue;
            }
            StringBuilder words = new StringBuilder();
            JSONArray pieces = block.getJSONArray("c");
            for (int j = 0; j < pieces.length(); j++) words.append(pieces.getJSONObject(j).optString("t"));
            out.add(words.toString());
        }
        return out;
    }

    private static boolean italic(JSONObject node, int paragraph) throws Exception {
        JSONObject piece = new JSONObject(node.getJSONObject("content").getString("richtext"))
                .getJSONArray("document").getJSONObject(paragraph).getJSONArray("c").getJSONObject(0);
        JSONArray formats = piece.optJSONArray("f");
        return formats != null && formats.getJSONArray(0).getInt(0) == 2
                && formats.getJSONArray(0).getInt(2) == piece.getString("t").length();
    }

    // ---- gaps --------------------------------------------------------------------------------------

    @Test
    public void aGapIsFilledWithTheCommentTheArchiveHas() throws Exception {
        sample.comment(0, null, "c0", "Someone", "hello");
        JSONObject gap = sample.gap(1, "t1_c0", "MODERATOR");
        sample.comment(2, "t1_gone1", "c2", "Someone", "what did it say?");
        has(record("gone1", "Alice", "This is **the** text.\n\nAnd more &amp; more.")
                .put("author_flair_text", "regular").put("distinguished", "moderator"));

        Forest forest = Forest.read(sample.text());
        assertEquals(Collections.singletonList("gone1"), list(forest.wanted()));
        assertEquals(1, forest.gaps());
        assertEquals("post1", forest.post);
        assertEquals(Boolean.FALSE, forest.mature);

        Forest.Written out = forest.write(archive);
        assertEquals(1, out.restored);
        assertEquals(0, out.named);
        assertEquals(0, out.earlier);
        JSONArray trees = ThreadSample.treesOf(out.text);
        assertEquals(3, trees.length());
        // Where it is in the list stays as Reddit said.
        assertEquals(1, trees.getJSONObject(1).getInt("depth"));
        assertEquals("t1_c0", trees.getJSONObject(1).getString("parentId"));

        JSONObject node = trees.getJSONObject(1).getJSONObject("node");
        assertEquals("Comment", node.getString("__typename"));
        assertEquals("t1_gone1", node.getString("id"));
        // Reddit's own word for when it was made.
        assertEquals(gap.getString("createdAt"), node.getString("createdAt"));
        // Not marked as removed: the app draws no text of a comment that is.
        assertFalse(node.getBoolean("isRemoved"));
        assertFalse(node.getBoolean("isAdminTakedown"));
        assertTrue(node.isNull("removedByCategory"));
        assertFalse(node.getBoolean("isInitiallyCollapsed"));
        // Nobody can vote on it or answer it.
        assertTrue(node.getBoolean("isArchived"));
        assertEquals("NONE", node.getString("voteState"));
        assertEquals(12, node.getInt("score"));
        assertEquals("MODERATOR", node.getString("distinguishedAs"));
        assertEquals("/r/test/comments/post1/a_post/gone1/", node.getString("permalink"));

        JSONObject content = node.getJSONObject("content");
        assertEquals("This is **the** text.\n\nAnd more & more.", content.getString("markdown"));
        assertEquals("[Removed by moderators] This is the text. And more & more.", content.getString("preview"));
        assertEquals("RTJSON", content.getString("typeHint"));
        assertEquals(Arrays.asList("[Removed by moderators]", "This is the text.", "And more & more."), drawn(node));
        assertTrue(italic(node, 0));

        JSONObject author = node.getJSONObject("authorInfo");
        assertEquals("Redditor", author.getString("__typename"));
        assertEquals("Alice", author.getString("name"));
        assertEquals("t2_alice", author.getString("id"));
        assertEquals("regular", node.getJSONObject("authorFlair").getString("text"));
    }

    @Test
    public void theWordsInFrontSayWhatRedditSaysBecameOfTheComment() throws Exception {
        String[][] cases = {
                {"DELETED", "[Deleted by author]"},
                {"MODERATOR", "[Removed by moderators]"},
                {"REDDIT", "[Removed by Reddit]"},
                {"SOMETHING_NEW", "[Removed]"},
                {null, "[Removed or deleted]"},
        };
        for (String[] one : cases) {
            sample = new ThreadSample();
            sample.gap(0, null, one[0]);
            sample.comment(1, "t1_gone1", "c1", "Someone", "an answer");
            has(record("gone1", "Alice", "the text"));
            JSONObject node = ThreadSample.nodeOf(written().text, "gone1");
            assertEquals(one[0], one[1], drawn(node).get(0));
            assertEquals(one[0], one[1] + " the text", node.getJSONObject("content").getString("preview"));
        }
    }

    @Test
    public void aGapIsNamedByTheLineForMoreAnswersToo() throws Exception {
        sample.gap(0, null, "DELETED");
        sample.more(1, "t1_gone2", 3);
        has(record("gone2", "Bob", "kept"));

        Forest.Written out = written();
        assertEquals(1, out.restored);
        JSONArray trees = ThreadSample.treesOf(out.text);
        assertEquals("t1_gone2", trees.getJSONObject(0).getJSONObject("node").getString("id"));
        // The line for more answers is Reddit's, as it was.
        assertEquals(3, trees.getJSONObject(1).getJSONObject("more").getInt("count"));
        // No comment of this post was seen with its address, so it gets one Reddit takes for any.
        assertEquals("/comments/post1/_/gone2/", trees.getJSONObject(0).getJSONObject("node").getString("permalink"));
    }

    @Test
    public void aGapInsideAGapIsNamedLikeAnyOther() throws Exception {
        sample.gap(0, null, "MODERATOR");
        sample.gap(1, "t1_outer", "DELETED");
        sample.comment(2, "t1_inner", "c2", "Someone", "still here");
        has(record("outer", "Alice", "first"));
        has(record("inner", "Bob", "second"));

        Forest forest = Forest.read(sample.text());
        assertEquals(Arrays.asList("outer", "inner"), list(forest.wanted()));
        Forest.Written out = forest.write(archive);
        assertEquals(2, out.restored);
        assertEquals("first", ThreadSample.nodeOf(out.text, "outer").getJSONObject("content").getString("markdown"));
        assertEquals("second", ThreadSample.nodeOf(out.text, "inner").getJSONObject("content").getString("markdown"));
    }

    @Test
    public void aGapThatNothingNamesStaysAGap() throws Exception {
        // Nothing answers it in this part of the list.
        sample.gap(0, null, "MODERATOR");
        // The next entry is no answer to it.
        sample.gap(0, null, "MODERATOR");
        sample.comment(0, null, "c1", "Someone", "beside it");
        // What answers it does not say what it answers.
        sample.gap(0, null, "MODERATOR");
        sample.comment(1, null, "c2", "Someone", "an answer");
        // What answers it names the post.
        sample.gap(0, null, "MODERATOR");
        sample.comment(1, "t3_post1", "c3", "Someone", "an answer");
        // What answers it names something that is no id.
        sample.gap(0, null, "MODERATOR");
        sample.comment(1, "t1_no such id", "c4", "Someone", "an answer");
        has(record("c1", "Alice", "not this one"));

        Forest forest = Forest.read(sample.text());
        assertTrue(forest.wanted().isEmpty());
        assertEquals(0, forest.gaps());
        assertNull(forest.write(archive).text);
    }

    @Test
    public void aGapDoesNotTakeTheNameOfACommentThatIsThere() throws Exception {
        sample.comment(0, null, "c0", "Someone", "here");
        sample.gap(0, null, "MODERATOR");
        // It says it answers a comment that is shown, with its text, further up.
        sample.comment(1, "t1_c0", "c1", "Someone", "an answer");
        // Two gaps that would be the same comment: the second is not.
        sample.gap(0, null, "MODERATOR");
        sample.comment(1, "t1_twice", "c2", "Someone", "an answer");
        sample.gap(0, null, "MODERATOR");
        sample.comment(1, "t1_twice", "c3", "Someone", "an answer");
        has(record("c0", "Alice", "another text"));
        has(record("twice", "Bob", "once"));

        Forest forest = Forest.read(sample.text());
        assertEquals(Collections.singletonList("twice"), list(forest.wanted()));
        Forest.Written out = forest.write(archive);
        assertEquals(1, out.restored);
        JSONArray trees = ThreadSample.treesOf(out.text);
        assertEquals("DeletedComment", trees.getJSONObject(1).getJSONObject("node").getString("__typename"));
        assertEquals("t1_twice", trees.getJSONObject(3).getJSONObject("node").getString("id"));
        assertEquals("DeletedComment", trees.getJSONObject(5).getJSONObject("node").getString("__typename"));
    }

    @Test
    public void whatTheArchiveDoesNotHaveStaysAGap() throws Exception {
        sample.gap(0, null, "MODERATOR");
        sample.comment(1, "t1_gone1", "c1", "Someone", "an answer");
        sample.gap(0, null, "MODERATOR");
        sample.comment(1, "t1_gone2", "c2", "Someone", "an answer");
        sample.gap(0, null, "MODERATOR");
        sample.comment(1, "t1_gone3", "c3", "Someone", "an answer");
        // The archive saw it when it was gone already.
        has(record("gone2", "[deleted]", "[removed]"));
        has(record("gone3", "[deleted]", "[deleted]"));

        Forest forest = Forest.read(sample.text());
        assertEquals(3, forest.gaps());
        Forest.Written out = forest.write(archive);
        assertEquals(0, out.restored);
        assertNull(out.text);
    }

    @Test
    public void anAuthorTheArchiveDidNotSeeIsNotMadeUp() throws Exception {
        sample.gap(0, null, "MODERATOR");
        sample.comment(1, "t1_gone1", "c1", "Someone", "an answer");
        sample.gap(0, null, "MODERATOR");
        sample.comment(1, "t1_gone2", "c2", "Someone", "an answer");
        // The account was gone when the archive looked. The text was not.
        JSONObject nameless = record("gone1", "[deleted]", "the text was still there");
        nameless.remove("author_fullname");
        has(nameless);
        // A name, and no id to it.
        JSONObject idless = record("gone2", "Bob", "text");
        idless.remove("author_fullname");
        has(idless);

        Forest.Written out = written();
        assertEquals(2, out.restored);
        JSONObject first = ThreadSample.nodeOf(out.text, "gone1");
        assertTrue(first.isNull("authorInfo"));
        assertEquals("the text was still there", first.getJSONObject("content").getString("markdown"));
        // The app insists on an id, and takes an empty one.
        JSONObject second = ThreadSample.nodeOf(out.text, "gone2").getJSONObject("authorInfo");
        assertEquals("Bob", second.getString("name"));
        assertEquals("", second.get("id"));
    }

    @Test
    public void aCommentTheArchiveDatesIsDatedByRedditAllTheSame() throws Exception {
        JSONObject gap = sample.gap(0, null, "MODERATOR");
        sample.comment(1, "t1_gone1", "c1", "Someone", "an answer");
        has(record("gone1", "Alice", "text").put("created_utc", THEN - 5_000));
        assertEquals(gap.getString("createdAt"), ThreadSample.nodeOf(written().text, "gone1").getString("createdAt"));

        // Where Reddit names no time, the archive's is written, in the form the app reads.
        gap.put("createdAt", JSONObject.NULL);
        assertEquals(Times.format(THEN - 5_000), ThreadSample.nodeOf(written().text, "gone1").getString("createdAt"));
    }

    // ---- comments Reddit shows without their text ---------------------------------------------------

    @Test
    public void aCommentThatIsShownWithoutItsTextGetsItBack() throws Exception {
        JSONObject removed = sample.comment(0, null, "c1", "Someone", "[removed]");
        removed.put("isRemoved", true).put("removedByCategory", "REDDIT").put("isInitiallyCollapsed", true)
                .put("initiallyCollapsedReason", "REMOVED");
        has(record("c1", "Someone", "taken down"));

        Forest forest = Forest.read(sample.text());
        assertEquals(Collections.singletonList("c1"), list(forest.wanted()));
        assertEquals(1, forest.gaps());
        Forest.Written out = forest.write(archive);
        assertEquals(1, out.restored);
        JSONObject node = ThreadSample.nodeOf(out.text, "c1");
        assertEquals("taken down", node.getJSONObject("content").getString("markdown"));
        assertEquals(Arrays.asList("[Removed by Reddit]", "taken down"), drawn(node));
        assertFalse(node.getBoolean("isRemoved"));
        assertTrue(node.isNull("removedByCategory"));
        assertFalse(node.getBoolean("isInitiallyCollapsed"));
        assertTrue(node.isNull("initiallyCollapsedReason"));
        assertTrue(node.getBoolean("isArchived"));
        // The rest is Reddit's.
        assertEquals("Someone", node.getJSONObject("authorInfo").getString("name"));
        assertEquals(7, node.getInt("score"));
        assertEquals("UP", node.getString("voteState"));
        assertTrue(node.getBoolean("isSaved"));
        assertEquals(removed.getString("createdAt"), node.getString("createdAt"));
    }

    @Test
    public void theWordsForACommentWithoutItsTextComeFromItsMarks() throws Exception {
        Object[][] cases = {
                // category, removed, taken down, text left, words
                {"DELETED", false, false, "[deleted]", "[Deleted by author]"},
                {"MODERATOR", true, false, "[removed]", "[Removed by moderators]"},
                {null, true, true, "[ Removed by Reddit ]", "[Removed by Reddit]"},
                {null, true, false, "[removed]", "[Removed by moderators or a filter]"},
                {null, false, false, "[deleted]", "[Deleted by author]"},
                {null, false, false, "[removed]", "[Removed by moderators or a filter]"},
        };
        for (Object[] one : cases) {
            sample = new ThreadSample();
            JSONObject node = sample.comment(0, null, "c1", "Someone", (String) one[3]);
            node.put("removedByCategory", one[0] == null ? JSONObject.NULL : one[0]);
            node.put("isRemoved", one[1]).put("isAdminTakedown", one[2]);
            has(record("c1", "Someone", "the text"));
            assertEquals(Arrays.toString(one), Arrays.asList(one[4], "the text"),
                    drawn(ThreadSample.nodeOf(written().text, "c1")));
        }
    }

    @Test
    public void aRemovedCommentThatRedditShowsWithItsTextIsLeftAsItIs() throws Exception {
        // What its author and the moderators get: the marks, and the text.
        sample.comment(0, null, "c1", "Someone", "my own removed comment").put("isRemoved", true)
                .put("removedByCategory", "MODERATOR");
        has(record("c1", "Someone", "what the archive has"));

        Forest forest = Forest.read(sample.text());
        assertTrue(forest.wanted().isEmpty());
        assertNull(forest.write(archive).text);
    }

    @Test
    public void aCommentWhoseTextTheAppDidNotAskForIsLeftAsItIs() throws Exception {
        sample.comment(0, null, "c1", "Someone", "x").put("isRemoved", true).remove("content");
        has(record("c1", "Someone", "what the archive has"));
        assertTrue(Forest.read(sample.text()).wanted().isEmpty());
    }

    @Test
    public void anAuthorWhoIsGoneIsNamedWithTheTextThatComesBack() throws Exception {
        sample.comment(0, null, "c1", "Someone", "[removed]").put("isRemoved", true)
                .put("authorInfo", ThreadSample.deleted());
        has(record("c1", "Alice", "the text"));
        JSONObject node = ThreadSample.nodeOf(written().text, "c1");
        assertEquals("Alice", node.getJSONObject("authorInfo").getString("name"));
        assertEquals("Redditor", node.getJSONObject("authorInfo").getString("__typename"));
    }

    // ---- names --------------------------------------------------------------------------------------

    @Test
    public void aCommentByADeletedAccountGetsTheNameTheArchiveSaw() throws Exception {
        sample.comment(0, null, "c1", "x", "still here").put("authorInfo", ThreadSample.deleted());
        sample.comment(0, null, "c2", "x", "here too").put("authorInfo", ThreadSample.deleted())
                .put("authorFlair", ThreadSample.flair("Old hand", false));
        sample.comment(0, null, "c3", "x", "and here").put("authorInfo", ThreadSample.deleted())
                .put("authorFlair", ThreadSample.flair("Old hand", true));
        sample.comment(0, null, "c4", "x", "nobody").put("authorInfo", JSONObject.NULL);
        has(record("c1", "Dave", "still here"));
        has(record("c2", "Erin", "here too"));
        has(record("c3", "Fay", "and here"));
        has(record("c4", "Gus", "nobody"));

        Forest forest = Forest.read(sample.text());
        // An author Reddit says nothing about is not asked about.
        assertEquals(Arrays.asList("c1", "c2", "c3"), list(forest.wanted()));
        // Nothing of it is missing where everyone can see it.
        assertEquals(0, forest.gaps());
        Forest.Written out = forest.write(archive);
        assertEquals(3, out.named);
        assertEquals(0, out.restored);

        JSONObject first = ThreadSample.nodeOf(out.text, "c1");
        assertEquals("Dave", first.getJSONObject("authorInfo").getString("name"));
        assertEquals("t2_dave", first.getJSONObject("authorInfo").getString("id"));
        assertEquals("Redditor", first.getJSONObject("authorInfo").getString("__typename"));
        assertEquals(Forest.DELETED_ACCOUNT, first.getJSONObject("authorFlair").getString("text"));
        assertTrue(first.getJSONObject("authorFlair").isNull("richtext"));
        // The text is Reddit's, and so is everything about what can be done with the comment.
        assertEquals("still here", first.getJSONObject("content").getString("markdown"));
        assertFalse(first.getBoolean("isArchived"));

        JSONObject second = ThreadSample.nodeOf(out.text, "c2").getJSONObject("authorFlair");
        assertEquals(Forest.DELETED_ACCOUNT + " · Old hand", second.getString("text"));
        assertTrue(second.isNull("richtext"));
        assertEquals("LIGHT", second.getString("textColor"));

        JSONObject third = ThreadSample.nodeOf(out.text, "c3").getJSONObject("authorFlair");
        assertEquals(Forest.DELETED_ACCOUNT + " · Old hand", third.getString("text"));
        JSONArray pieces = new JSONArray(third.getString("richtext"));
        assertEquals(2, pieces.length());
        assertEquals("text", pieces.getJSONObject(0).getString("e"));
        assertEquals(Forest.DELETED_ACCOUNT + " · ", pieces.getJSONObject(0).getString("t"));
        assertEquals("Old hand", pieces.getJSONObject(1).getString("t"));

        assertTrue(ThreadSample.nodeOf(out.text, "c4").isNull("authorInfo"));
    }

    @Test
    public void aNameTheArchiveDoesNotHaveIsNotGiven() throws Exception {
        JSONObject node = sample.comment(0, null, "c1", "x", "still here").put("authorInfo", ThreadSample.deleted());
        has(record("c1", "[deleted]", "still here"));
        Forest.Written out = written();
        assertEquals(0, out.named);
        assertNull(out.text);
        assertEquals("[deleted]", node.getJSONObject("authorInfo").getString("name"));
    }

    @Test
    public void aCommentByASuspendedAccountIsMarkedAndNobodyIsAsked() throws Exception {
        sample.comment(0, null, "c1", "x", "still here").put("authorInfo", ThreadSample.suspended("Banned_One"));
        sample.comment(0, null, "c2", "x", "here too").put("authorInfo", ThreadSample.suspended("Banned_Two"))
                .put("authorFlair", ThreadSample.flair("Old hand", true));

        Forest forest = Forest.read(sample.text());
        assertTrue(forest.wanted().isEmpty());
        assertTrue(forest.marks());
        Forest.Written out = forest.write(Collections.<String, Thing>emptyMap());
        assertNotNull(out.text);
        assertEquals(0, out.named);
        JSONObject first = ThreadSample.nodeOf(out.text, "c1");
        // Reddit names a suspended account itself.
        assertEquals("UnavailableRedditor", first.getJSONObject("authorInfo").getString("__typename"));
        assertEquals("Banned_One", first.getJSONObject("authorInfo").getString("name"));
        assertEquals(Forest.SUSPENDED_ACCOUNT, first.getJSONObject("authorFlair").getString("text"));
        assertEquals(Forest.SUSPENDED_ACCOUNT + " · Old hand",
                ThreadSample.nodeOf(out.text, "c2").getJSONObject("authorFlair").getString("text"));

        sample = new ThreadSample();
        sample.comment(0, null, "c1", "Someone", "nothing special");
        assertFalse(Forest.read(sample.text()).marks());
    }

    // ---- earlier texts ------------------------------------------------------------------------------

    private JSONObject edited(String id, String text, long changedAt) throws Exception {
        return sample.comment(0, null, id, "Someone", text).put("editedAt", Times.format(changedAt));
    }

    @Test
    public void anEditedCommentShowsTheTextTheArchiveSawBeforeTheEdit() throws Exception {
        edited("c1", "I never said that.", THEN + 600);
        has(record("c1", "Someone", "I said exactly that.\n\nAnd more."));

        Forest forest = Forest.read(sample.text());
        assertEquals(Collections.singletonList("c1"), list(forest.wanted()));
        assertEquals(0, forest.gaps());
        Forest.Written out = forest.write(archive);
        assertEquals(1, out.earlier);
        JSONObject node = ThreadSample.nodeOf(out.text, "c1");
        assertEquals(Arrays.asList("I never said that.", "<hr>",
                "Earlier text, from the archive, which first saw this comment 12 seconds after it was posted:",
                "I said exactly that.", "And more."), drawn(node));
        assertTrue(italic(node, 2));
        // The text of today is the comment's text, wherever it is used as plain text.
        assertEquals("I never said that.", node.getJSONObject("content").getString("markdown"));
        assertEquals("I never said that.", node.getJSONObject("content").getString("preview"));
        assertFalse(node.getBoolean("isArchived"));
    }

    @Test
    public void noEarlierTextWhereTheArchiveCannotHaveOne() throws Exception {
        // The archive looked after the last change: its text is the one of today.
        edited("c1", "written  down\none way", THEN + 5);
        has(record("c1", "Someone", "written down another way"));
        // The same words, stored the way the archive stores them.
        edited("c2", "a < b & \"c\"\n\nnext", THEN + 600);
        has(record("c2", "Someone", "a &lt; b &amp;amp; \"c\"\n\n\nnext  "));
        // Nobody knows when the archive looked.
        edited("c3", "new", THEN + 600);
        has(record("c3", "Someone", "old").put("retrieved_on", 0));
        // The archive saw the comment when it was gone already.
        edited("c4", "new", THEN + 600);
        has(record("c4", "Someone", "[removed]"));
        // A time of change that cannot be read.
        edited("c5", "new", THEN + 600).put("editedAt", "soon");
        has(record("c5", "Someone", "old"));
        // Never edited at all.
        sample.comment(0, null, "c6", "Someone", "new");
        has(record("c6", "Someone", "old"));

        Forest forest = Forest.read(sample.text());
        assertEquals(Arrays.asList("c1", "c2", "c3", "c4", "c5"), list(forest.wanted()));
        Forest.Written out = forest.write(archive);
        assertEquals(0, out.earlier);
        assertNull(out.text);
    }

    @Test
    public void theLineAboveAnEarlierTextSaysWhenTheArchiveFirstLooked() throws Exception {
        String[][] cases = {
                {"0", "a second"}, {"1", "a second"}, {"2", "2 seconds"}, {"89", "89 seconds"},
                {"90", "2 minutes"}, {"3600", "60 minutes"}, {"5399", "90 minutes"}, {"5400", "2 hours"},
                {"129599", "36 hours"}, {"129600", "2 days"}, {"864000", "10 days"},
        };
        for (String[] one : cases) {
            Thing thing = Thing.comment(record("c1", "Someone", "x").put("retrieved_on", THEN + Long.parseLong(one[0])));
            assertEquals("Earlier text, from the archive, which first saw this comment " + one[1]
                    + " after it was posted:", Forest.seen(thing));
        }
        // A record that claims to have been looked at before it was made.
        assertEquals("Earlier text, from the archive:",
                Forest.seen(Thing.comment(record("c1", "Someone", "x").put("retrieved_on", THEN - 5))));
    }

    @Test
    public void twoTextsAreTheSameWordsHoweverTheyAreStored() {
        assertTrue(Forest.same("a b", "a b"));
        assertTrue(Forest.same("a  b\n\nc ", " a b c"));
        assertTrue(Forest.same("1 < 2 & 3", "1 &lt; 2 &amp; 3"));
        assertTrue(Forest.same("1 < 2 & 3", "1 &amp;lt; 2 &amp;amp; 3"));
        assertTrue(Forest.same("a b​c", "a b c"));
        assertFalse(Forest.same("a b", "ab"));
        assertFalse(Forest.same("a b", "a B"));
        assertFalse(Forest.same("", "a"));
    }

    // ---- what is asked ------------------------------------------------------------------------------

    @Test
    public void theArchiveIsAskedAboutWhatIsMissingFirst() throws Exception {
        edited("e1", "changed", THEN + 600);
        sample.comment(0, null, "n1", "x", "by nobody").put("authorInfo", ThreadSample.deleted());
        sample.gap(0, null, "MODERATOR");
        sample.comment(1, "t1_g1", "a1", "Someone", "an answer");
        sample.comment(0, null, "t1", "Someone", "[removed]").put("isRemoved", true);
        // Both: by nobody, and changed. Asked about once.
        edited("b1", "changed", THEN + 600).put("authorInfo", ThreadSample.deleted());
        sample.comment(0, null, "s1", "x", "suspended").put("authorInfo", ThreadSample.suspended("Banned_One"));

        Forest forest = Forest.read(sample.text());
        assertEquals(Arrays.asList("g1", "t1", "n1", "b1", "e1"), list(forest.wanted()));
        assertEquals(2, forest.gaps());
    }

    // ---- the rest of the answer ---------------------------------------------------------------------

    @Test
    public void everythingElseStaysAsRedditSentItCharacterForCharacter() throws Exception {
        sample.comment(0, null, "c0", "Someone", "café \"quoted\" \\ / 😀 <b>");
        JSONObject gap = sample.gap(1, "t1_c0", "MODERATOR");
        sample.comment(2, "t1_gone1", "c2", "Someone", "what did it say?");
        has(record("gone1", "Alice", "the text"));

        // Written the way a server may write it: spaces and line ends between everything.
        String whole = spaced(sample.text());
        String shell = spaced(gap.toString());
        int at = whole.indexOf(shell);
        assertTrue(at > 0);
        assertEquals(at, whole.lastIndexOf(shell));

        Forest.Written out = Forest.read(whole).write(archive);
        assertEquals(1, out.restored);
        assertTrue(out.text.startsWith(whole.substring(0, at)));
        assertTrue(out.text.endsWith(whole.substring(at + shell.length())));
        String put = out.text.substring(at, out.text.length() - (whole.length() - at - shell.length()));
        assertEquals("t1_gone1", new JSONObject(put).getString("id"));
    }

    private static String spaced(String json) {
        StringBuilder out = new StringBuilder();
        boolean inText = false;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (inText) {
                out.append(c);
                if (c == '\\') out.append(json.charAt(++i));
                else if (c == '"') inText = false;
                continue;
            }
            if (c == '"') inText = true;
            if (c == ':' || c == ',') out.append(' ').append(c).append("\n\t ");
            else out.append(c);
        }
        return out.toString();
    }

    @Test
    public void anAnswerWithNothingToAddIsNotRewritten() throws Exception {
        sample.comment(0, null, "c0", "Someone", "hello");
        sample.comment(1, "t1_c0", "c1", "Other", "hello yourself");
        sample.more(0, null, 12);
        has(record("c0", "Someone", "hello"));
        Forest forest = Forest.read(sample.text());
        assertTrue(forest.wanted().isEmpty());
        assertFalse(forest.marks());
        assertNull(forest.write(archive).text);
    }

    @Test
    public void theAnswerAboutOneCommentIsReadTheSameWay() throws Exception {
        sample.mature = Boolean.TRUE;
        sample.gap(0, "t1_top", "DELETED");
        sample.comment(1, "t1_gone1", "c1", "Someone", "an answer");
        has(record("gone1", "Alice", "the text"));

        Forest forest = Forest.read(sample.textOfComment());
        assertEquals("post1", forest.post);
        assertEquals(Boolean.TRUE, forest.mature);
        Forest.Written out = forest.write(archive);
        assertEquals(1, out.restored);
        assertEquals(Arrays.asList("[Deleted by author]", "the text"), drawn(ThreadSample.nodeOf(out.text, "gone1")));
    }

    @Test
    public void whatTheAnswerDoesNotSayAboutThePostIsNotGuessed() throws Exception {
        sample.comment(0, null, "c0", "Someone", "hello");
        Forest later = Forest.read(sample.nextText());
        assertNull(later.post);
        assertNull(later.mature);

        sample.mature = null;
        Forest unmarked = Forest.read(sample.text());
        assertEquals("post1", unmarked.post);
        assertNull(unmarked.mature);
    }

    @Test
    public void anAnswerThatIsNoListOfCommentsIsNotRead() throws Exception {
        assertNull(Forest.read("{\"errors\":[{\"message\":\"no\"}],\"data\":null}"));
        assertNull(Forest.read("{\"data\":{}}"));
        assertNull(Forest.read("{\"data\":{\"postInfoById\":null}}"));
        assertNull(Forest.read("{\"data\":{\"postInfoById\":{\"__typename\":\"SubredditPost\",\"commentForest\":null}}}"));
        assertNull(Forest.read("{\"data\":{\"postInfoById\":{\"commentForest\":{\"trees\":null}}}}"));
        assertNull(Forest.read("{\"data\":{\"commentById\":{\"children\":7}}}"));
        assertNull(Forest.read("{\"data\":[1,2]}"));
        // Entries that are not what they should be are passed over.
        Forest odd = Forest.read("{\"data\":{\"postInfoById\":{\"id\":7,\"isNsfw\":\"yes\",\"commentForest\":{\"trees\":"
                + "[null,7,{\"depth\":\"deep\",\"node\":null},{\"node\":{\"__typename\":\"Comment\",\"id\":\"t1_\"}},"
                + "{\"node\":{\"__typename\":\"Comment\",\"id\":\"t1_c1\",\"content\":null}},"
                + "{\"node\":{\"__typename\":\"Something\"}}]}}}}");
        assertNotNull(odd);
        assertNull(odd.post);
        assertNull(odd.mature);
        assertTrue(odd.wanted().isEmpty());
        assertNull(odd.write(archive).text);
    }

    @Test(expected = RuntimeException.class)
    public void aTextThatIsNotJsonIsRefused() {
        Forest.read("<html>Too many requests</html>");
    }

    // ---- what the patch promises the app -------------------------------------------------------------

    /** Holds the list in {@link Written} against what is written into the comments of a post. */
    @Test
    public void everyKindIsWrittenWithExactlyTheFieldsItIsListedWith() throws Exception {
        Map<String, Set<String>> listed = new HashMap<>();
        for (String line : Written.KINDS) {
            String[] parts = line.split(" \\| ", -1);
            if (parts[0].equals(Written.THREAD)) listed.put(parts[1], new TreeSet<>(Arrays.asList(parts[3].split(" "))));
        }
        // The text of a post is another class's to write: see PostTextTest.
        listed.remove("PostContent");
        assertEquals(new TreeSet<>(Arrays.asList("Comment", "Content", "Redditor", "AuthorFlair")), listed.keySet());

        sample.gap(0, null, "MODERATOR");
        sample.comment(1, "t1_gone1", "c1", "x", "an answer").put("authorInfo", ThreadSample.suspended("Banned_One"));
        has(record("gone1", "Alice", "the text").put("author_flair_text", "regular"));
        String out = written().text;

        JSONObject ours = ThreadSample.nodeOf(out, "gone1");
        assertEquals(listed.get("Comment"), names(ours));
        assertEquals(listed.get("Content"), names(ours.getJSONObject("content")));
        assertEquals(listed.get("Redditor"), names(ours.getJSONObject("authorInfo")));
        assertEquals(listed.get("AuthorFlair"), names(ours.getJSONObject("authorFlair")));
        // The words next to a name that had none are written the same way.
        assertEquals(listed.get("AuthorFlair"), names(ThreadSample.nodeOf(out, "c1").getJSONObject("authorFlair")));
    }

    private static Set<String> names(JSONObject object) {
        Set<String> names = new TreeSet<>();
        for (Iterator<String> keys = object.keys(); keys.hasNext(); ) names.add(keys.next());
        return names;
    }

    @Test
    public void whatIsSwitchedOffAboutCommentsIsNotLookedFor() throws Exception {
        sample.gap(0, null, "MODERATOR");
        sample.comment(1, "t1_gone1", "c1", "x", "still here").put("authorInfo", ThreadSample.deleted());
        sample.comment(0, null, "c2", "Someone", "changed").put("editedAt", Times.format(THEN + 600));
        sample.comment(0, null, "c3", "x", "words").put("authorInfo", ThreadSample.suspended("Bob"));
        assertEquals(Arrays.asList("gone1", "c1", "c2"), list(Forest.read(sample.text()).wanted()));
        assertTrue(Forest.read(sample.text()).marks());

        SwitchesTesting.off(Switch.COMMENTS);
        Forest forest = Forest.read(sample.text());
        assertEquals(Arrays.asList("c1", "c2"), list(forest.wanted()));
        assertEquals(0, forest.gaps());
        // Even handed the comment, nothing is put where Reddit shows a gap.
        has(record("gone1", "Alice", "the text"));
        Forest.Written out = forest.write(archive);
        assertEquals(0, out.restored);
        assertEquals("DeletedComment", ThreadSample.treesOf(out.text).getJSONObject(0).getJSONObject("node")
                .getString("__typename"));

        SwitchesTesting.off(Switch.EDITS);
        assertEquals(Collections.singletonList("c1"), list(Forest.read(sample.text()).wanted()));
        SwitchesTesting.off(Switch.NAMES);
        forest = Forest.read(sample.text());
        assertTrue(forest.wanted().isEmpty());
        assertFalse(forest.marks());
        assertNull(forest.write(archive).text);
    }

    // ---- comments Reddit no longer lists at all ----------------------------------------------------

    /** A comment the archive has, made so many seconds after the others. */
    private static Thing lost(String id, String parent, long after, String body) throws Exception {
        Thing thing = Thing.comment(record(id, "Alice", body).put("parent_id", parent)
                .put("created_utc", THEN + after));
        assertNotNull(thing);
        return thing;
    }

    private static List<String> ids(List<Thing> things) {
        List<String> ids = new ArrayList<>();
        for (Thing thing : things) ids.add(thing.id);
        return ids;
    }

    private static Set<String> set(String... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    /** Each entry of an answer: how deep it is, and which comment it is, or "more" for such a line. */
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

    @Test
    public void everythingIsListedUnderACommentWithoutALineForMoreAndWithoutMoreAnswersThanAreHere()
            throws Exception {
        sample.comment(0, null, "c0", "x", "one");
        sample.trees.getJSONObject(0).put("childCount", 1);
        sample.comment(1, "t1_c0", "c1", "x", "an answer");
        // Reddit counts two answers and lists none of them.
        sample.comment(0, null, "c2", "x", "two");
        sample.trees.getJSONObject(2).put("childCount", 2);
        sample.comment(0, null, "c3", "x", "three");
        sample.more(1, "t1_c3", 4);
        Forest forest = Forest.read(sample.text());
        assertEquals(set("c0", "c1", "c2", "c3"), forest.listed());
        assertEquals(set("", "c0", "c1"), forest.complete(true));
        // Of comments that follow others, or surround one, nothing says they are all of the post's.
        assertEquals(set("c0", "c1"), forest.complete(false));
        assertEquals(set("c0", "c1"), Forest.read(sample.textOfComment()).complete(true));

        // More of the post's comments follow: said by a line, or by the word for it.
        assertEquals(set("c0", "c1"),
                Forest.read(sample.text().replace("\"hasNextPage\":false", "\"hasNextPage\":true")).complete(true));
        sample.more(0, null, 9);
        assertEquals(set("c0", "c1"), Forest.read(sample.text()).complete(true));
    }

    @Test
    public void redditIsAskedFirstAboutWhatWouldBeListedAndThenAboutWhatMayNotBeLoaded() throws Exception {
        List<Thing> has = new ArrayList<>();
        has.add(lost("e", "t1_elsewhere", 5, "answers a comment that is not here"));
        has.add(lost("a", "t3_post1", 10, "answered the post"));
        has.add(lost("b", "t1_c2", 20, "answered a comment with more answers than are here"));
        has.add(lost("c", "t1_c0", 30, "answered a comment that has all its answers here"));
        has.add(lost("d", "t1_c", 40, "answered that one"));
        has.add(lost("c1", "t1_c0", 50, "is listed"));
        has.add(lost("f", "t3_post1", 60, "[removed]"));
        Set<String> listed = set("", "c0", "c1", "c2");
        Set<String> complete = set("", "c0", "c1");
        Set<String> none = Collections.emptySet();

        assertEquals(Arrays.asList("a", "c", "d", "b"), ids(Forest.missing(has, listed, complete, none, 10)));
        assertEquals(Arrays.asList("a", "c"), ids(Forest.missing(has, listed, complete, none, 2)));
        assertEquals(Arrays.asList("c", "d", "b"), ids(Forest.missing(has, listed, complete, set("a"), 10)));
        // Without the start of the post's comments nothing that answered the post is asked about.
        assertEquals(Arrays.asList("c", "d", "b"),
                ids(Forest.missing(has, set("c0", "c1", "c2"), set("c0", "c1"), none, 10)));
    }

    @Test
    public void whatRedditListsNoMoreIsPutBehindWhatItListsUnderTheSameComment() throws Exception {
        sample.comment(0, null, "c0", "x", "one");
        sample.comment(1, "t1_c0", "c1", "x", "an answer");
        sample.comment(0, null, "c2", "x", "two");
        List<Forest.Leaf> leaves = new ArrayList<>();
        leaves.add(Forest.Leaf.of(lost("a", "t3_post1", 10, "answered the post"), null));
        leaves.add(Forest.Leaf.of(lost("c", "t1_c1", 30, "answered the answer"), null));
        leaves.add(Forest.Leaf.of(lost("d", "t1_c", 40, "answered what is gone itself"), null));
        leaves.add(Forest.Leaf.of(lost("x", "t1_c2", 50, "answered the last comment"),
                new JSONObject().put("__typename", "Comment").put("id", "t1_x").put("removedByCategory", "MODERATOR")));
        leaves.add(Forest.Leaf.of(lost("y", "t3_post1", 60, "answered the post as well"), null));
        leaves.add(Forest.Leaf.of(lost("z", "t1_elsewhere", 70, "answered a comment that is not here"), null));
        leaves.add(Forest.Leaf.of(lost("c1", "t1_c0", 80, "is listed"), null));

        Forest.Written out = Forest.read(sample.text()).write(archive, leaves, true);
        assertEquals(5, out.added);
        assertEquals(Arrays.asList("0:c0", "1:c1", "2:c", "3:d", "0:c2", "1:x", "0:a", "0:y"), shape(out.text));
        JSONArray trees = ThreadSample.treesOf(out.text);
        assertEquals("t1_c1", trees.getJSONObject(2).getString("parentId"));
        assertEquals("t1_c", trees.getJSONObject(3).getString("parentId"));
        assertTrue(trees.getJSONObject(6).isNull("parentId"));
        JSONObject x = ThreadSample.nodeOf(out.text, "x");
        assertEquals("Comment", x.getString("__typename"));
        assertEquals("Alice", x.getJSONObject("authorInfo").getString("name"));
        assertEquals("[Removed by moderators] answered the last comment", x.getJSONObject("content").getString("preview"));
        assertEquals("[Removed or deleted] answered the post",
                ThreadSample.nodeOf(out.text, "a").getJSONObject("content").getString("preview"));
        // Written with the fields the app reads off any comment of Reddit's.
        assertEquals(names(ThreadSample.nodeOf(Forest.read(gapText()).write(gapArchive()).text, "gone1")), names(x));

        // Among comments that follow others, only what answers one of them is put in.
        out = Forest.read(sample.text()).write(archive, leaves, false);
        assertEquals(3, out.added);
        assertEquals(Arrays.asList("0:c0", "1:c1", "2:c", "3:d", "0:c2", "1:x"), shape(out.text));
        // And with nothing to put in, the answer is Reddit's own.
        assertNull(Forest.read(sample.text()).write(archive, Collections.<Forest.Leaf>emptyList(), true).text);
    }

    private static String gapText() throws Exception {
        ThreadSample gap = new ThreadSample();
        gap.gap(0, null, "MODERATOR");
        gap.comment(1, "t1_gone1", "c9", "x", "an answer");
        return gap.text();
    }

    private static Map<String, Thing> gapArchive() throws Exception {
        Map<String, Thing> has = new HashMap<>();
        has.put("gone1", Thing.comment(record("gone1", "Alice", "the text")));
        return has;
    }

    @Test
    public void whereALineStandsForMoreAnswersWhatIsPutInGoesInFrontOfIt() throws Exception {
        sample.comment(0, null, "c0", "x", "one");
        sample.comment(1, "t1_c0", "c1", "x", "an answer");
        sample.more(1, "t1_c0", 2);
        sample.comment(0, null, "c2", "x", "two");
        sample.more(0, null, 7);
        List<Forest.Leaf> leaves = new ArrayList<>();
        leaves.add(Forest.Leaf.of(lost("a", "t3_post1", 10, "answered the post"), null));
        leaves.add(Forest.Leaf.of(lost("c", "t1_c0", 30, "answered the first comment"), null));
        Forest.Written out = Forest.read(sample.text()).write(archive, leaves, true);
        assertEquals(Arrays.asList("0:c0", "1:c1", "1:c", "1:more", "0:c2", "0:a", "0:more"), shape(out.text));
    }

    @Test
    public void aPostWithoutAnyCommentListedGetsTheOnesThatAreGone() throws Exception {
        List<Forest.Leaf> leaves = new ArrayList<>();
        leaves.add(Forest.Leaf.of(lost("a", "t3_post1", 10, "answered the post"), null));
        leaves.add(Forest.Leaf.of(lost("b", "t1_a", 20, "answered that"), null));
        Forest forest = Forest.read(sample.text());
        assertEquals(set(""), forest.complete(true));
        assertEquals(Arrays.asList("0:a", "1:b"), shape(forest.write(archive, leaves, true).text));
    }

    @Test
    public void aCommentRedditShowsToWhoeverAsksIsNotOneThatIsGone() throws Exception {
        Thing thing = lost("a", "t3_post1", 10, "words");
        JSONObject up = new JSONObject().put("__typename", "Comment").put("id", "t1_a")
                .put("content", ThreadSample.content("words of today"));
        assertNull(Forest.Leaf.of(thing, up));
        // Nor is one of a kind that is not known here.
        assertNull(Forest.Leaf.of(thing, new JSONObject().put("__typename", "SomethingNew").put("id", "t1_a")));
        assertNotNull(Forest.Leaf.of(thing, new JSONObject().put("__typename", "DeletedComment").put("id", "t1_a")));
        assertNotNull(Forest.Leaf.of(thing, null));
    }
}
