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
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import app.variablenine.archive.core.Switches.Switch;
import app.variablenine.archive.core.SwitchesTesting;
import app.variablenine.archive.shift.ShiftTesting;
import app.variablenine.archive.shift.Thing;

/** The page of a post whose text is gone, and the archive's text put where it was. */
public class PostTextTest {

    private static final long THEN = 1_800_000_000L;

    @Before
    public void setUp() {
        ShiftTesting.setTheTime();
    }

    @After
    public void tearDown() {
        SwitchesTesting.restore();
        ShiftTesting.restore();
    }

    /** What Reddit leaves of a text it no longer shows. */
    public static JSONObject emptied(String left) throws Exception {
        return new JSONObject().put("markdown", left)
                .put("richtext", "{\"document\":[{\"e\":\"par\",\"c\":[{\"e\":\"text\",\"t\":\"" + left + "\"}]}]}")
                .put("html", "<div class=\"md\"><p>" + left + "</p></div>")
                .put("richtextMedia", new JSONArray()).put("preview", left);
    }

    /**
     * A post as Reddit answers about it on its own page: every field the app's reading code
     * insists on, and the ones that matter here.
     */
    public static JSONObject post(String category, Object content) throws Exception {
        JSONObject subreddit = new JSONObject().put("__typename", "Subreddit").put("id", "t5_abc").put("name", "test")
                .put("prefixedName", "r/test").put("isQuarantined", false).put("title", "T").put("type", "PUBLIC")
                .put("subscribersCount", 1.0).put("isNsfw", false).put("isSubscribed", false)
                .put("isThumbnailsEnabled", false).put("isTitleSafe", false).put("isUserBanned", false);
        JSONObject post = new JSONObject().put("__typename", "SubredditPost").put("id", "t3_post1")
                .put("createdAt", "2027-01-15T08:00:00.000000+0000").put("postTitle", "A title")
                .put("permalink", "/r/test/comments/post1/a_title/").put("outboundLink", new JSONObject())
                .put("isNsfw", false).put("isSelfPost", true).put("score", 12).put("commentCount", 3)
                .put("upvoteRatio", 1.0)
                .put("removedByCategory", category == null ? JSONObject.NULL : category)
                .put("content", content == null ? JSONObject.NULL : content)
                .put("authorInfo", new JSONObject().put("__typename", "Redditor").put("id", "t2_a1").put("name", "Alice")
                        .put("isBlocked", false).put("isCakeDayNow", false))
                .put("subreddit", subreddit);
        for (String flag : new String[]{"isAuthorBlocked", "isSpoiler", "isCommercialCommunication", "isLocked", "isSaved",
                "isHidden", "isGildable", "isCrosspostable", "isScoreHidden", "isArchived", "isStickied", "isPollIncluded",
                "isFollowed", "isContestMode", "isCrowdControlFilterEnabled", "isTranslatable", "isTranslated"}) {
            post.put(flag, false);
        }
        return post;
    }

    public static String answer(Object... posts) throws Exception {
        JSONArray list = new JSONArray();
        for (Object post : posts) list.put(post == null ? JSONObject.NULL : post);
        return new JSONObject().put("data", new JSONObject().put("postsInfoByIds", list)).toString();
    }

    /** The archive's record of the post. */
    public static JSONObject record(String selftext) throws Exception {
        return new JSONObject().put("id", "post1").put("created_utc", THEN).put("author", "Alice").put("title", "A title")
                .put("subreddit", "test").put("subreddit_name_prefixed", "r/test").put("is_self", true)
                .put("selftext", selftext == null ? JSONObject.NULL : selftext).put("domain", "self.test")
                .put("url", "https://www.reddit.com/r/test/comments/post1/words/")
                .put("permalink", "/r/test/comments/post1/words/").put("score", 3).put("num_comments", 2)
                .put("over_18", false).put("spoiler", false).put("retrieved_on", THEN + 5);
    }

    private static JSONObject written(String reddit, JSONObject record) throws Exception {
        PostText post = PostText.read(reddit);
        assertNotNull(post);
        String out = post.write(Thing.post(record));
        assertNotNull(out);
        return new JSONObject(out).getJSONObject("data").getJSONArray("postsInfoByIds").getJSONObject(0);
    }

    private static String note(JSONObject content) throws Exception {
        JSONObject first = new JSONObject(content.getString("richtext")).getJSONArray("document").getJSONObject(0);
        return first.getJSONArray("c").getJSONObject(0).getString("t");
    }

    @Test
    public void aRemovedPostGetsTheArchivesTextUnderWhatRedditSaysOfIt() throws Exception {
        JSONObject before = post("MODERATOR", emptied("[removed]"));
        JSONObject after = written(answer(before), record("the body with **bold** &amp; more"));
        JSONObject content = after.getJSONObject("content");
        assertEquals("the body with **bold** & more", content.getString("markdown"));
        assertEquals("[Removed by moderators] Text from the archive.", note(content));
        // The text the app draws holds the words, with the bold read as bold: four letters from the fifteenth on.
        JSONObject drawn = new JSONObject(content.getString("richtext")).getJSONArray("document").getJSONObject(1)
                .getJSONArray("c").getJSONObject(0);
        assertEquals("the body with bold & more", drawn.getString("t"));
        assertEquals("[[1,14,4]]", drawn.getJSONArray("f").toString());
        assertEquals("<div class=\"md\"><p><em>[Removed by moderators] Text from the archive.</em></p>\n"
                + "<p>the body with **bold** &amp; more</p>\n</div>", content.getString("html"));
        assertEquals("[Removed by moderators] the body with bold & more", content.getString("preview"));
        assertEquals(0, content.getJSONArray("richtextMedia").length());

        // Everything else is Reddit's, the word that the post was removed included.
        before.remove("content");
        after.remove("content");
        assertEquals(before.toString(), after.toString());
    }

    @Test
    public void aDeletedPostWhoseAuthorRedditNoLongerNamesSaysWhoPostedIt() throws Exception {
        for (Object author : new Object[]{JSONObject.NULL,
                new JSONObject().put("__typename", "DeletedRedditor").put("id", "t2_a1").put("name", "[deleted]")}) {
            JSONObject content = written(answer(post("DELETED", emptied("[deleted]")).put("authorInfo", author)),
                    record("what was written")).getJSONObject("content");
            assertEquals("[Deleted by author] Text from the archive.", note(content));
            JSONArray blocks = new JSONObject(content.getString("richtext")).getJSONArray("document");
            JSONArray line = blocks.getJSONObject(1).getJSONArray("c");
            assertEquals("Posted by ", line.getJSONObject(0).getString("t"));
            // A name that can be tapped.
            assertEquals("u/", line.getJSONObject(1).getString("e"));
            assertEquals("Alice", line.getJSONObject(1).getString("t"));
            assertTrue(content.getString("html").contains("Text from the archive. Posted by u/Alice.</em>"));
            // The text itself is the archive's and nothing else.
            assertEquals("what was written", content.getString("markdown"));
        }
        // An author the archive does not know either is not made up.
        JSONObject content = written(answer(post("DELETED", emptied("[deleted]")).put("authorInfo", JSONObject.NULL)),
                record("what was written").put("author", "[deleted]")).getJSONObject("content");
        assertFalse(content.getString("richtext").contains("Posted by"));
    }

    @Test
    public void aPostThatWasTakenDownAndHasNoWordAboutItsTextIsFilledToo() throws Exception {
        JSONObject content = written(answer(post("REDDIT", null)), record("first\n\nsecond")).getJSONObject("content");
        assertEquals("first\n\nsecond", content.getString("markdown"));
        assertEquals("[Removed by Reddit] Text from the archive.", note(content));
        assertTrue(content.isNull("richtextMedia"));
        assertTrue(content.getString("html").contains("<p>first</p>\n<p>second</p>"));
        // What is left of the text says what happened where Reddit names nobody.
        assertEquals("[Deleted by author] Text from the archive.",
                note(written(answer(post(null, emptied("[deleted]"))), record("x y")).getJSONObject("content")));
    }

    @Test
    public void aPostThatHasItsTextIsLeftAloneWhateverElseRedditSaysOfIt() throws Exception {
        // A moderator, or the author, still gets the text from Reddit.
        assertNull(PostText.read(answer(post("MODERATOR", emptied("the text is here")))));
        assertNull(PostText.read(answer(post(null, emptied("the text is here")))));
        // A post without a text that nobody took down is a post without a text.
        assertNull(PostText.read(answer(post(null, null))));
        assertNull(PostText.read(answer(post(null, emptied("")))));
    }

    @Test
    public void whatIsNoAnswerAboutOnePostThatIsThereIsNotRead() throws Exception {
        JSONObject gone = post("DELETED", emptied("[deleted]"));
        assertNull(PostText.read(answer()));
        assertNull(PostText.read(answer((Object) null)));
        assertNull(PostText.read(answer(gone, gone)));
        assertNull(PostText.read("{\"data\":null,\"errors\":[{\"message\":\"no\"}]}"));
        assertNull(PostText.read("{\"data\":{\"postsInfoByIds\":null}}"));
        // A note that a post is deleted or kept back, in the post's place.
        for (String type : new String[]{"DeletedSubredditPost", "DeletedProfilePost", "UnavailablePost"}) {
            assertNull(PostText.read(answer(post("DELETED", emptied("[deleted]")).put("__typename", type))));
        }
        // No id, no word about the text, or a text of a kind nobody knows.
        assertNull(PostText.read(answer(post("DELETED", emptied("[deleted]")).put("id", "t1_post1"))));
        JSONObject wordless = post("DELETED", null);
        wordless.remove("content");
        assertNull(PostText.read(answer(wordless)));
        assertNull(PostText.read(answer(post("DELETED", emptied("[deleted]")).put("content", "text"))));
        assertNull(PostText.read(answer(post("DELETED", emptied("[deleted]").put("markdown", 5)))));
    }

    @Test
    public void anArchiveWithoutTheTextChangesNothing() throws Exception {
        PostText post = PostText.read(answer(post("MODERATOR", emptied("[removed]"))));
        assertNotNull(post);
        assertEquals("post1", post.id);
        assertNull(post.write(null));
        // Taken down before the archive looked.
        for (String nothing : new String[]{null, "", "  ", "[removed]", "[deleted]", "[ Removed by Reddit ]"}) {
            assertNull(String.valueOf(nothing), post.write(Thing.post(record(nothing))));
        }
        // Not this post, and not a post.
        assertNull(post.write(Thing.post(record("words").put("id", "other1"))));
        assertNull(post.write(Thing.comment(record("words").put("body", "words").put("link_id", "t3_post1"))));
    }

    @Test
    public void whetherThePostIsMarkedIsReadOffThePostAndItsCommunity() throws Exception {
        JSONObject gone = post("MODERATOR", emptied("[removed]"));
        assertEquals(Boolean.FALSE, PostText.read(answer(gone)).mature);
        assertEquals(Boolean.TRUE, PostText.read(answer(post("MODERATOR", emptied("[removed]")).put("isNsfw", true))).mature);
        gone.getJSONObject("subreddit").put("isNsfw", true);
        assertEquals(Boolean.TRUE, PostText.read(answer(gone)).mature);
        JSONObject silent = post("MODERATOR", emptied("[removed]"));
        silent.remove("isNsfw");
        assertNull(PostText.read(answer(silent)).mature);
    }

    @Test
    public void theTextForHtmlIsThePlainWordsAndNothingThatCouldBeTakenForHtml() {
        assertEquals("<div class=\"md\"><p><em>a &lt;note&gt;</em></p>\n<p>1 &lt; 2 &amp; &quot;x&quot;<br/>\nnext line</p>\n"
                + "<p>&lt;script&gt;</p>\n</div>", PostText.html("a <note>", "1 < 2 & \"x\"\nnext line\n\n \n\n<script>\u0001"));
    }

    @Test
    public void theTextIsWrittenWithExactlyTheFieldsItIsListedWith() throws Exception {
        Set<String> listed = null;
        for (String line : Written.KINDS) {
            String[] parts = line.split(" \\| ", -1);
            if (parts[0].equals(Written.THREAD) && parts[1].equals("PostContent")) {
                listed = new TreeSet<>(Arrays.asList(parts[3].split(" ")));
            }
        }
        assertNotNull(listed);
        JSONObject content = written(answer(post("MODERATOR", emptied("[removed]"))), record("words")).getJSONObject("content");
        Set<String> names = new TreeSet<>();
        for (Iterator<String> keys = content.keys(); keys.hasNext(); ) names.add(keys.next());
        assertEquals(listed, names);
    }

    /** A post with its text, which Reddit says was changed an hour after it was posted. */
    public static JSONObject editedPost(String words) throws Exception {
        return post(null, emptied(words)).put("editedAt", "2027-01-15T09:00:00.000000+0000");
    }

    /** What the app draws of a post's text: the words of every paragraph, a line as {@code <hr>}. */
    private static List<String> drawn(JSONObject post) throws Exception {
        JSONArray blocks = new JSONObject(post.getJSONObject("content").getString("richtext")).getJSONArray("document");
        List<String> out = new ArrayList<>();
        for (int i = 0; i < blocks.length(); i++) {
            JSONObject block = blocks.getJSONObject(i);
            if ("hr".equals(block.getString("e"))) out.add("<hr>");
            else out.add(block.getJSONArray("c").getJSONObject(0).getString("t"));
        }
        return out;
    }

    @Test
    public void anEditedPostShowsTheTextTheArchiveSawBeforeTheEdit() throws Exception {
        JSONObject before = editedPost("the words of today");
        PostText read = PostText.read(answer(before));
        assertNotNull(read);
        assertTrue(read.edited());
        JSONObject after = written(answer(before), record("the words of **then** &amp; more.\n\nAnd a second paragraph."));
        assertEquals(Arrays.asList("the words of today", "<hr>",
                "Earlier text, from the archive, which first saw this post 5 seconds after it was posted:",
                "the words of then & more.", "And a second paragraph."), drawn(after));

        // Reddit's text stays the post's text wherever it is used as plain text, and nothing else changes.
        JSONObject content = after.getJSONObject("content");
        assertEquals("the words of today", content.getString("markdown"));
        assertEquals("the words of today", content.getString("preview"));
        assertEquals(before.getJSONObject("content").getString("html"), content.getString("html"));
        before.remove("content");
        after.remove("content");
        assertEquals(before.toString(), after.toString());

        // A post whose text is gone is not one of these.
        assertFalse(PostText.read(answer(post("MODERATOR", emptied("[removed]")))).edited());
    }

    @Test
    public void anEditedPostStaysAsItIsWithoutAnEarlierText() throws Exception {
        String reddit = answer(editedPost("the words of today"));
        PostText read = PostText.read(reddit);
        // The archive first looked after the change: its text is the one of today, however it is written down.
        assertNull(read.write(Thing.post(record("the words of then").put("retrieved_on", THEN + 3600))));
        assertNull(read.write(Thing.post(record("the words of then").put("retrieved_on", THEN + 7200))));
        // It does not say when it looked.
        assertNull(read.write(Thing.post(record("the words of then").put("retrieved_on", JSONObject.NULL))));
        // The same words.
        assertNull(read.write(Thing.post(record("the  words of\ntoday"))));
        // Nothing where the text was, or nothing at all.
        assertNull(read.write(Thing.post(record("[removed]"))));
        assertNull(read.write(Thing.post(record(""))));
        assertNull(read.write(Thing.post(record(null))));
        assertNull(read.write(null));
        // Another post.
        assertNull(read.write(Thing.post(record("the words of then").put("id", "post2"))));
    }

    @Test
    public void aPostWithItsTextIsNotReadUnlessRedditSaysItWasEditedAndSendsATextToDraw() throws Exception {
        assertNull(PostText.read(answer(post(null, emptied("words")))));
        assertNull(PostText.read(answer(post(null, emptied("words")).put("editedAt", JSONObject.NULL))));
        assertNull(PostText.read(answer(post(null, emptied("words")).put("editedAt", "some time ago"))));
        assertNull(PostText.read(answer(post(null, emptied("words")).put("editedAt", true))));
        JSONObject plain = emptied("words");
        plain.put("richtext", JSONObject.NULL);
        assertNull(PostText.read(answer(post(null, plain).put("editedAt", "2027-01-15T09:00:00.000000+0000"))));
        // A text to draw that is not what the app expects there is left as it is.
        JSONObject odd = emptied("words");
        odd.put("richtext", "not a document");
        PostText read = PostText.read(answer(post(null, odd).put("editedAt", "2027-01-15T09:00:00.000000+0000")));
        assertNotNull(read);
        assertNull(read.write(Thing.post(record("other words"))));
    }

    /** A post as Reddit sends it when the author's account is gone: deleted, or suspended under its name. */
    public static JSONObject postBy(String kind, String name, Object content) throws Exception {
        return post(null, content).put("authorFlair", JSONObject.NULL)
                .put("authorInfo", new JSONObject().put("__typename", kind).put("id", "t2_gone").put("name", name));
    }

    @Test
    public void aPostByADeletedAccountGetsTheNameTheArchiveSawItUnder() throws Exception {
        JSONObject before = postBy("DeletedRedditor", "[deleted]", emptied("words that are still there"));
        PostText read = PostText.read(answer(before));
        assertNotNull(read);
        assertTrue(read.asks());
        assertFalse(read.gone());
        JSONObject after = written(answer(before), record("words that are still there").put("author_fullname", "t2_a1"));
        JSONObject author = after.getJSONObject("authorInfo");
        assertEquals("Redditor", author.getString("__typename"));
        assertEquals("Alice", author.getString("name"));
        assertEquals("t2_a1", author.getString("id"));
        // Next to the name, where a community's words for the author go.
        assertEquals("\uD83D\uDDD1 deleted account", after.getJSONObject("authorFlair").getString("text"));
        // The text is Reddit's, and so is everything else.
        for (String ours : new String[]{"authorInfo", "authorFlair"}) {
            before.remove(ours);
            after.remove(ours);
        }
        assertEquals(before.toString(), after.toString());
    }

    @Test
    public void aNameTheArchiveDoesNotHaveIsNotMadeUp() throws Exception {
        PostText read = PostText.read(answer(postBy("DeletedRedditor", "[deleted]", emptied("words"))));
        assertNull(read.write(Thing.post(record("words").put("author", "[deleted]"))));
        assertNull(read.write(Thing.post(record("words").put("author", JSONObject.NULL))));
        assertNull(read.write(null));
    }

    @Test
    public void whereTheTextIsGoneTheNameGoesInFrontOfTheTextAndNotWhereNamesGo() throws Exception {
        // Reddit shows no author for a post its author deleted. That says nothing about the account.
        JSONObject before = postBy("DeletedRedditor", "[deleted]", emptied("[deleted]")).put("removedByCategory", "DELETED");
        PostText read = PostText.read(answer(before));
        assertTrue(read.gone());
        JSONObject after = new JSONObject(read.write(Thing.post(record("the body")))).getJSONObject("data")
                .getJSONArray("postsInfoByIds").getJSONObject(0);
        assertTrue(read.filled());
        assertEquals(before.getJSONObject("authorInfo").toString(), after.getJSONObject("authorInfo").toString());
        assertTrue(after.isNull("authorFlair"));
        assertTrue(after.getJSONObject("content").getString("richtext").contains("Posted by"));
        // Without a text in the archive nothing is written.
        assertNull(read.write(Thing.post(record(null))));
        assertFalse(read.filled());
    }

    @Test
    public void aPostByASuspendedAccountIsMarkedWithoutAnyoneBeingAsked() throws Exception {
        JSONObject before = postBy("UnavailableRedditor", "Bob", emptied("words"));
        PostText read = PostText.read(answer(before));
        assertNotNull(read);
        assertFalse(read.asks());
        JSONObject after = new JSONObject(read.write(null)).getJSONObject("data").getJSONArray("postsInfoByIds")
                .getJSONObject(0);
        assertEquals("\uD83D\uDEAB suspended account", after.getJSONObject("authorFlair").getString("text"));
        // Reddit's own name for the account stays.
        assertEquals(before.getJSONObject("authorInfo").toString(), after.getJSONObject("authorInfo").toString());
        // A community's own words for the author are kept behind ours.
        JSONObject flaired = postBy("UnavailableRedditor", "Bob", emptied("words")).put("authorFlair",
                new JSONObject().put("text", "Regular").put("richtext", JSONObject.NULL).put("textColor", "DARK")
                        .put("template", JSONObject.NULL));
        JSONObject marked = new JSONObject(PostText.read(answer(flaired)).write(null)).getJSONObject("data")
                .getJSONArray("postsInfoByIds").getJSONObject(0);
        assertEquals("\uD83D\uDEAB suspended account \u00B7 Regular", marked.getJSONObject("authorFlair").getString("text"));
    }

    @Test
    public void aLongTextWithEverythingInItStaysAnAnswerThatCanBeRead() throws Exception {
        StringBuilder body = new StringBuilder();
        for (int i = 0; i < 400; i++) body.append("Line ").append(i).append(" with \"quotes\", a \\ and &lt;tags&gt;\n\n> quoted\n\n");
        JSONObject content = written(answer(post("MODERATOR", emptied("[removed]"))), record(body.toString()))
                .getJSONObject("content");
        assertTrue(new JSONObject(content.getString("richtext")).getJSONArray("document").length() > 400);
        assertTrue(content.getString("markdown").contains("<tags>"));
    }

    @Test
    public void whatIsSwitchedOffAboutAPostIsNotLookedFor() throws Exception {
        String gone = answer(post("MODERATOR", emptied("[removed]")));
        String edited = answer(editedPost("what it says now"));
        String nameless = answer(postBy("DeletedRedditor", "[deleted]", emptied("words")));
        String suspended = answer(postBy("UnavailableRedditor", "Bob", emptied("words")));
        assertTrue(PostText.read(gone).asks());
        assertTrue(PostText.read(edited).asks());
        assertTrue(PostText.read(nameless).asks());
        assertNotNull(PostText.read(suspended).write(null));

        SwitchesTesting.off(Switch.POST_TEXT);
        assertFalse(PostText.read(gone).asks());
        assertTrue(PostText.read(edited).asks());
        SwitchesTesting.off(Switch.EDITS);
        assertFalse(PostText.read(edited).asks());
        assertTrue(PostText.read(nameless).asks());
        SwitchesTesting.off(Switch.NAMES);
        assertFalse(PostText.read(nameless).asks());
        // Nor is anything written for which nobody would have to be asked.
        assertNull(PostText.read(suspended).write(null));
        assertNull(PostText.read(gone).write(Thing.post(record("what the post said"))));
    }
}
