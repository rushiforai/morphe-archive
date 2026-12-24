package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Pure JVM tests for Detailed comment layout markdown parsing, merge logic, voting math, and off-state guards. */
public final class DetailedCommentsTest {
    @Before
    public void setUp() {
        DetailedComments.clear();
    }

    @Test
    public void markdownParsesInlineAndBlockFormattingWithoutTruncation() {
        String raw = "# Heading\n"
                + "Hello **bold** and *italic* and ***both*** and ~~old~~ with `code`.\n"
                + "> Quote with [link](https://example.com/a?x=1&amp;y=2)\n"
                + "```\nline1\nline2\n```\n"
                + "Entities: &lt;tag&gt; &quot;hi&quot; &#39;ok&#39; &amp; "
                + repeat("longword ", 80);
        CommentMarkdown.Parsed parsed = CommentMarkdown.parse(raw);

        assertTrue(parsed.text.contains("Heading"));
        assertTrue(parsed.text.contains("bold"));
        assertTrue(parsed.text.contains("italic"));
        assertTrue(parsed.text.contains("both"));
        assertTrue(parsed.text.contains("old"));
        assertTrue(parsed.text.contains("code"));
        assertTrue(parsed.text.contains("Quote with link\nline1\nline2"));
        assertTrue(parsed.text.contains("<tag> \"hi\" 'ok' &"));
        // Must never truncate long multiline comment bodies.
        assertTrue(parsed.text.length() > 700);
        assertTrue(parsed.text.trim().endsWith("longword"));

        assertTrue(hasKind(parsed.spans, CommentMarkdown.Kind.HEADING));
        assertTrue(hasKind(parsed.spans, CommentMarkdown.Kind.BOLD));
        assertTrue(hasKind(parsed.spans, CommentMarkdown.Kind.ITALIC));
        assertTrue(hasKind(parsed.spans, CommentMarkdown.Kind.BOLD_ITALIC));
        assertTrue(hasKind(parsed.spans, CommentMarkdown.Kind.STRIKE));
        assertTrue(hasKind(parsed.spans, CommentMarkdown.Kind.CODE));
        assertTrue(hasKind(parsed.spans, CommentMarkdown.Kind.QUOTE));
        assertTrue(hasKind(parsed.spans, CommentMarkdown.Kind.CODE_BLOCK));

        CommentMarkdown.Span link = findKind(parsed.spans, CommentMarkdown.Kind.LINK);
        assertNotNull(link);
        assertEquals("https://example.com/a?x=1&y=2", link.url);
        assertEquals("link", parsed.text.substring(link.start, link.end));
    }

    @Test
    public void markdownHandlesEmptyAndNullSafely() {
        assertEquals("", CommentMarkdown.parse(null).text);
        assertTrue(CommentMarkdown.parse(null).spans.isEmpty());
        assertEquals("", CommentMarkdown.parse("").text);
        assertTrue(CommentMarkdown.parse("").spans.isEmpty());
    }

    @Test
    public void replyLineFormatsPeerDeletedOpAndUnknownParent() {
        String pattern = "%1$s replied to %2$s";
        assertEquals("alice replied to bob · 2h",
                CommentMarkdown.replyLine("alice", "bob", "2h", pattern));
        assertEquals("alice replied to [deleted] · 2h",
                CommentMarkdown.replyLine("u/alice", "[deleted]", "2h", pattern));
        assertEquals("alice replied to [deleted] · 5m",
                CommentMarkdown.replyLine("alice", "[removed]", "5m", pattern));
        // Unknown parent must never fabricate a parent target.
        assertEquals("alice · 2h",
                CommentMarkdown.replyLine("alice", null, "2h", pattern));
        assertEquals("alice · 2h",
                CommentMarkdown.replyLine("alice", "", "2h", pattern));
        // Missing author falls back gracefully to timestamp only.
        assertEquals("2h",
                CommentMarkdown.replyLine(null, "bob", "2h", pattern));

        CommentMarkdown.ReplyParts opReply = CommentMarkdown.replyParts(
                "u/krypto", true, "u/tenacious", "1d", pattern, "OP");
        assertEquals("krypto OP replied to tenacious · 1d", opReply.text);
        assertEquals("krypto", opReply.text.substring(opReply.authorStart, opReply.authorEnd));
        assertEquals("OP", opReply.text.substring(opReply.opStart, opReply.opEnd));
        assertEquals("tenacious", opReply.text.substring(opReply.parentStart, opReply.parentEnd));
        assertFalse(opReply.parentDeleted);

        CommentMarkdown.ReplyParts delReply = CommentMarkdown.replyParts(
                "alice", false, "[deleted]", "3h", pattern, "OP");
        assertEquals(-1, delReply.opStart);
        assertTrue(delReply.parentDeleted);

        CommentMarkdown.ReplyParts topLevel = CommentMarkdown.replyParts(
                "alice", false, null, true, "1mo", pattern, "commented", "OP");
        assertEquals("alice commented · 1mo", topLevel.text);
        assertEquals("alice", topLevel.text.substring(topLevel.authorStart, topLevel.authorEnd));
        assertEquals(-1, topLevel.parentStart);
    }

    @Test
    public void formatScoreFormatsNegativeZeroHundredsAndThousands() {
        assertEquals("-12", CommentMarkdown.formatScore(-12));
        assertEquals("0", CommentMarkdown.formatScore(0));
        assertEquals("42", CommentMarkdown.formatScore(42));
        assertEquals("999", CommentMarkdown.formatScore(999));
        assertEquals("1k", CommentMarkdown.formatScore(1000));
        assertEquals("1.2k", CommentMarkdown.formatScore(1234));
        assertEquals("15.4k", CommentMarkdown.formatScore(15420));
        assertEquals("-1.5k", CommentMarkdown.formatScore(-1500));
        assertEquals("1.2m", CommentMarkdown.formatScore(1_200_000));
    }

    @Test
    public void mergeCombinesSubmittedLivePostsSearchAndDeletedParent() throws Exception {
        JSONObject submitted = new JSONObject()
                .put("redditorInfoByName", new JSONObject()
                        .put("comments", new JSONObject()
                                .put("edges", new JSONArray()
                                        .put(submittedEdge("t1_peer", "t3_post1", "AskReddit", 10, "NONE", "short1"))
                                        .put(submittedEdge("t1_del", "t3_post1", "AskReddit", 5, "UP", "short2"))
                                        .put(submittedEdge("t1_op", "t3_post1", "AskReddit", 2, "NONE", "short3"))
                                        .put(submittedEdge("t1_noparent", "t3_post2", "Android", 1, "NONE", "short4")))));

        JSONObject live = new JSONObject()
                .put("commentsByIds", new JSONArray()
                        .put(liveComment("t1_peer", "alice", "Full **peer** body", "/r/AskReddit/comments/post1/_/peer/", 12, "NONE", false))
                        .put(liveComment("t1_del", "alice", "Reply to deleted", "/r/AskReddit/comments/post1/_/del/", 7, "UP", true))
                        .put(liveComment("t1_op", "alice", "Reply to OP", "/r/AskReddit/comments/post1/_/op/", 3, "DOWN", false)));

        JSONObject posts = new JSONObject()
                .put("postsInfoByIds", new JSONArray()
                        .put(new JSONObject()
                                .put("id", "t3_post1")
                                .put("authorInfo", new JSONObject().put("name", "opUser"))
                                .put("subreddit", new JSONObject()
                                        .put("name", "AskReddit")
                                        .put("prefixedName", "r/AskReddit")
                                        .put("styles", new JSONObject().put("icon", "https://styles.redditmedia.com/icon.png"))))
                        .put(new JSONObject()
                                .put("id", "t3_post2")
                                .put("authorInfo", new JSONObject().put("name", "otherOp"))
                                .put("subreddit", new JSONObject()
                                        .put("name", "Android")
                                        .put("prefixedName", "r/Android"))));

        JSONObject search = new JSONObject()
                .put("search", new JSONObject()
                        .put("general", new JSONObject()
                                .put("comments", new JSONObject()
                                        .put("edges", new JSONArray()
                                                .put(searchEdge("t1_peer", "t1_p1"))
                                                .put(searchEdge("t1_del", "t1_p2"))
                                                .put(new JSONObject().put("node", new JSONObject()
                                                        .put("id", "t1_top")
                                                        .put("parent", JSONObject.NULL)))))));

        JSONObject submittedWithTop = new JSONObject(submitted.toString());
        submittedWithTop.getJSONObject("redditorInfoByName").getJSONObject("comments").getJSONArray("edges")
                .put(submittedEdge("t1_top", "t3_post1", "AskReddit", 9, "NONE", "top level"));

        JSONObject liveWithOp = new JSONObject(live.toString());
        liveWithOp.getJSONArray("commentsByIds").getJSONObject(0).put("isOP", true);

        JSONObject parents = new JSONObject()
                .put("commentsByIds", new JSONArray()
                        .put(new JSONObject()
                                .put("id", "t1_p1")
                                .put("authorInfo", new JSONObject().put("__typename", "Redditor").put("name", "bob")))
                        .put(new JSONObject()
                                .put("id", "t1_p2")
                                .put("isRemoved", true)
                                .put("authorInfo", new JSONObject().put("__typename", "DeletedRedditor"))));

        Map<String, String> knownParents = new HashMap<>();
        knownParents.put("t1_op", "t3_post1");

        Map<String, DetailedComments.Entry> merged = CommentProjection.merge(
                submittedWithTop, "fallbackUser", liveWithOp, posts, search, parents, knownParents);

        assertEquals(5, merged.size());

        DetailedComments.Entry peer = merged.get("t1_peer");
        assertEquals("alice", peer.author);
        assertTrue(peer.isOP);
        assertEquals("bob", peer.parentAuthor);
        assertEquals("AskReddit", peer.subreddit);
        assertEquals("https://styles.redditmedia.com/icon.png", peer.subredditIcon);
        assertEquals("Full **peer** body", peer.bodyMarkdown);
        assertEquals("/r/AskReddit/comments/post1/_/peer/", peer.permalink);
        assertEquals(12, peer.score);
        assertEquals("NONE", peer.voteState);
        assertFalse(peer.archived);

        DetailedComments.Entry del = merged.get("t1_del");
        assertEquals("[deleted]", del.parentAuthor);
        assertFalse(del.isOP);
        assertTrue(del.archived);
        assertEquals("UP", del.voteState);

        DetailedComments.Entry op = merged.get("t1_op");
        assertEquals("t3_post1", op.parentId);
        assertNull(op.parentAuthor);
        assertEquals("DOWN", op.voteState);

        // Top-level comment found in SearchComments with null parent records t3_ parentId ("commented · time").
        DetailedComments.Entry top = merged.get("t1_top");
        assertEquals("t3_post1", top.parentId);
        assertNull(top.parentAuthor);
        assertFalse(top.isOP);

        DetailedComments.Entry noParent = merged.get("t1_noparent");
        assertNull(noParent.parentAuthor);
        assertEquals("fallbackUser", noParent.author);
        assertEquals("Android", noParent.subreddit);
        assertEquals("short4", noParent.bodyMarkdown);
    }

    @Test
    public void voteToggleMathAndGuardsWork() {
        assertEquals("UP", CommentMarkdown.nextVoteState("NONE", "UP"));
        assertEquals(1, CommentMarkdown.voteDelta("NONE", "UP"));

        assertEquals("NONE", CommentMarkdown.nextVoteState("UP", "UP"));
        assertEquals(-1, CommentMarkdown.voteDelta("UP", "NONE"));

        assertEquals("DOWN", CommentMarkdown.nextVoteState("UP", "DOWN"));
        assertEquals(-2, CommentMarkdown.voteDelta("UP", "DOWN"));

        assertEquals("UP", CommentMarkdown.nextVoteState("DOWN", "UP"));
        assertEquals(2, CommentMarkdown.voteDelta("DOWN", "UP"));

        DetailedComments.Entry active = new DetailedComments.Entry(
                "t1_1", "t3_1", "alice", null, null, "AskReddit", null,
                "body", null, null, 10, true, "NONE", false, false, false);
        DetailedComments.Entry up = DetailedComments.resolveVoteState(active, "UP", true);
        assertNotNull(up);
        assertEquals("UP", up.voteState);
        assertEquals(11, up.score);

        DetailedComments.Entry flipped = DetailedComments.resolveVoteState(up, "DOWN", true);
        assertNotNull(flipped);
        assertEquals("DOWN", flipped.voteState);
        assertEquals(9, flipped.score);

        // Signed-out guard blocks voting.
        assertFalse(DetailedComments.canVote(active, false));
        assertNull(DetailedComments.resolveVoteState(active, "UP", false));

        // Archived guard blocks voting.
        DetailedComments.Entry archived = new DetailedComments.Entry(
                "t1_2", "t3_1", "alice", null, null, "AskReddit", null,
                "body", null, null, 10, true, "NONE", true, false, false);
        assertFalse(DetailedComments.canVote(archived, true));
        assertNull(DetailedComments.resolveVoteState(archived, "UP", true));
    }

    @Test
    public void permalinkFallbackBuildsCanonicalRedditUrl() {
        assertEquals("https://www.reddit.com/r/AskReddit/comments/abc/_/def/",
                CommentMarkdown.permalinkUrl("/r/AskReddit/comments/abc/_/def/", "t3_abc", "t1_def"));
        assertEquals("https://www.reddit.com/comments/abc/_/def/",
                CommentMarkdown.permalinkUrl(null, "t3_abc", "t1_def"));
        assertEquals("AskReddit", CommentProjection.subredditFromPermalink("/r/AskReddit/comments/abc/_/def/"));
        assertEquals("Android", CommentProjection.subredditFromPermalink("https://www.reddit.com/r/Android/comments/1/"));
        assertNull(CommentProjection.subredditFromPermalink("/comments/abc/_/def/"));
    }

    @Test
    public void markdownStripsStandaloneMediaTokensOnlyWhenMediaPreviewIsPresent() {
        String raw = "Check this out\n\n![gif](giphy|abc123)\n![img](xyz789)";
        CommentMarkdown.Parsed withPreview = CommentMarkdown.parse(raw, true);
        assertEquals("Check this out", withPreview.text);

        CommentMarkdown.Parsed pureGif = CommentMarkdown.parse("![gif](giphy|abc123)", true);
        assertEquals("", pureGif.text);

        CommentMarkdown.Parsed withoutPreview = CommentMarkdown.parse(raw, false);
        assertTrue(withoutPreview.text.contains("![gif](giphy|abc123)"));
    }

    @Test
    public void mergeExtractsImageGifVideoAndMultiMediaComments() throws Exception {
        JSONObject submitted = new JSONObject()
                .put("redditorInfoByName", new JSONObject()
                        .put("comments", new JSONObject()
                                .put("edges", new JSONArray()
                                        .put(submittedEdge("t1_img", "t3_p", "Pics", 4, "NONE", ""))
                                        .put(submittedEdge("t1_gif", "t3_p", "Memes", 8, "NONE", ""))
                                        .put(submittedEdge("t1_vid", "t3_p", "Videos", 12, "NONE", "")))));

        JSONObject live = new JSONObject()
                .put("commentsByIds", new JSONArray()
                        .put(new JSONObject()
                                .put("id", "t1_img")
                                .put("score", 4)
                                .put("content", new JSONObject()
                                        .put("markdown", "![img](id1)\n![img](id2)")
                                        .put("richtextMedia", new JSONArray()
                                                .put(new JSONObject()
                                                        .put("__typename", "ImageAsset")
                                                        .put("url", "https://i.redd.it/full.jpg")
                                                        .put("xlarge", new JSONObject()
                                                                .put("url", "https://preview.redd.it/xl.jpg")
                                                                .put("dimensions", new JSONObject().put("width", 640).put("height", 800))))
                                                .put(new JSONObject()
                                                        .put("__typename", "ImageAsset")
                                                        .put("url", "https://i.redd.it/second.jpg")))))
                        .put(new JSONObject()
                                .put("id", "t1_gif")
                                .put("score", 8)
                                .put("content", new JSONObject()
                                        .put("markdown", "![gif](giphy|123)")
                                        .put("richtextMedia", new JSONArray()
                                                .put(new JSONObject()
                                                        .put("__typename", "AnimatedImageAsset")
                                                        .put("url", "https://i.redd.it/anim.gif")
                                                        .put("width", 480)
                                                        .put("height", 270)))))
                        .put(new JSONObject()
                                .put("id", "t1_vid")
                                .put("score", 12)
                                .put("content", new JSONObject()
                                        .put("markdown", "![video](vid1)")
                                        .put("richtextMedia", new JSONArray()
                                                .put(new JSONObject()
                                                        .put("__typename", "VideoAsset")
                                                        .put("still", new JSONObject()
                                                                .put("content", new JSONObject()
                                                                        .put("url", "https://preview.redd.it/still.jpg")
                                                                        .put("dimensions", new JSONObject().put("width", 1280).put("height", 720)))))))));

        Map<String, DetailedComments.Entry> merged = CommentProjection.merge(
                submitted, "alice", live, null, null, null, Collections.emptyMap());

        DetailedComments.Entry img = merged.get("t1_img");
        assertEquals("https://preview.redd.it/xl.jpg", img.mediaUrl);
        assertEquals(DetailedComments.MediaKind.IMAGE, img.mediaKind);
        assertEquals(640, img.mediaWidth);
        assertEquals(800, img.mediaHeight);
        assertEquals(2, img.mediaCount);
        assertEquals("+1", CommentProjection.mediaBadgeLabel(img.mediaKind, img.mediaCount));
        assertTrue(CommentProjection.shouldFitCenter(img.mediaWidth, img.mediaHeight));

        DetailedComments.Entry gif = merged.get("t1_gif");
        assertEquals("https://i.redd.it/anim.gif", gif.mediaUrl);
        assertEquals(DetailedComments.MediaKind.GIF, gif.mediaKind);
        assertEquals("GIF", CommentProjection.mediaBadgeLabel(gif.mediaKind, gif.mediaCount));
        assertFalse(CommentProjection.shouldFitCenter(gif.mediaWidth, gif.mediaHeight));

        DetailedComments.Entry vid = merged.get("t1_vid");
        assertEquals("https://preview.redd.it/still.jpg", vid.mediaUrl);
        assertEquals(DetailedComments.MediaKind.VIDEO, vid.mediaKind);
        assertEquals("VIDEO", CommentProjection.mediaBadgeLabel(vid.mediaKind, vid.mediaCount));
        assertEquals(1280, vid.mediaWidth);
        assertEquals(720, vid.mediaHeight);
        assertNull(CommentProjection.mediaBadgeLabel(DetailedComments.MediaKind.IMAGE, 1));

        // Aspect ratio height clamping
        assertEquals(260, CommentProjection.computeMediaHeight(400, 1000, 400, 120, 260, 180));
        assertEquals(120, CommentProjection.computeMediaHeight(1000, 100, 400, 120, 260, 180));
        assertEquals(180, CommentProjection.computeMediaHeight(0, 0, 400, 120, 260, 180));
    }

    @Test
    public void savedCommentsGetCardsWithTheirOwnAuthors() throws Exception {
        JSONObject saved = new JSONObject().put("identity", new JSONObject().put("savedComments", new JSONObject()
                .put("edges", new JSONArray()
                        .put(submittedEdge("t1_one", "t3_a", "AskReddit", 10, "NONE", "short1"))
                        .put(submittedEdge("t1_two", "t3_b", "news", 5, "UP", "short2")))));
        List<String> comments = new java.util.ArrayList<>();
        java.util.Set<String> posts = new java.util.LinkedHashSet<>();
        CommentProjection.collectIds(saved, comments, posts);
        assertEquals(java.util.Arrays.asList("t1_one", "t1_two"), comments);
        assertEquals(2, posts.size());

        JSONObject live = new JSONObject().put("commentsByIds", new JSONArray()
                .put(new JSONObject().put("id", "t1_one").put("isSaved", true).put("score", 12)
                        .put("authorInfo", new JSONObject().put("__typename", "Redditor").put("name", "bob"))
                        .put("content", new JSONObject().put("markdown", "the whole text"))));
        Map<String, DetailedComments.Entry> merged = CommentProjection.merge(saved, null, live, null, null, null,
                Collections.emptyMap());
        assertEquals("bob", merged.get("t1_one").author);
        assertEquals("the whole text", merged.get("t1_one").bodyMarkdown);
        assertNull(merged.get("t1_one").parentId);
        // Not read live: the row still says it is saved, and names nobody it does not know.
        assertTrue(merged.get("t1_two").saved);
        assertNull(merged.get("t1_two").author);
        assertEquals("short2", merged.get("t1_two").bodyMarkdown);
    }

    @Test
    public void offByDefaultSkipsEnrichment() {
        assertFalse(ExtraFeatures.startsOn(ExtraFeatures.DETAILED_COMMENTS));
        assertFalse(DetailedComments.enabled());

        DetailedComments.enrich(null, null, null, new JSONObject());
        assertNull(DetailedComments.cached("t1_any"));
        assertTrue(CommentProjection.merge(null, "alice", null, null, null, null,
                Collections.emptyMap()).isEmpty());
    }

    private static JSONObject submittedEdge(String id, String postId, String sub, int score,
                                            String voteState, String preview) throws Exception {
        return new JSONObject().put("node", new JSONObject()
                .put("id", id)
                .put("score", score)
                .put("voteState", voteState)
                .put("content", new JSONObject().put("preview", preview))
                .put("postInfo", new JSONObject()
                        .put("id", postId)
                        .put("title", "Post Title")
                        .put("subreddit", new JSONObject().put("prefixedName", "r/" + sub))));
    }

    private static JSONObject liveComment(String id, String author, String markdown, String permalink,
                                          int score, String voteState, boolean archived) throws Exception {
        return new JSONObject()
                .put("id", id)
                .put("authorInfo", new JSONObject().put("__typename", "Redditor").put("name", author))
                .put("content", new JSONObject().put("markdown", markdown))
                .put("permalink", permalink)
                .put("score", score)
                .put("voteState", voteState)
                .put("isArchived", archived);
    }

    private static JSONObject searchEdge(String id, String parentId) throws Exception {
        return new JSONObject().put("node", new JSONObject()
                .put("id", id)
                .put("parent", new JSONObject().put("id", parentId)));
    }

    private static boolean hasKind(List<CommentMarkdown.Span> spans, CommentMarkdown.Kind kind) {
        return findKind(spans, kind) != null;
    }

    private static CommentMarkdown.Span findKind(List<CommentMarkdown.Span> spans, CommentMarkdown.Kind kind) {
        for (CommentMarkdown.Span s : spans) {
            if (s.kind == kind) return s;
        }
        return null;
    }

    private static String repeat(String value, int count) {
        StringBuilder sb = new StringBuilder(value.length() * count);
        for (int i = 0; i < count; i++) sb.append(value);
        return sb.toString();
    }

    @Test public void spoilersAreCoveredAndLooseStarsStay() {
        CommentMarkdown.Parsed whole = CommentMarkdown.parse(">!the end!<", false);
        assertEquals("the end", whole.text);
        assertEquals(1, whole.spans.size());
        assertEquals(CommentMarkdown.Kind.SPOILER, whole.spans.get(0).kind);
        CommentMarkdown.Parsed inside = CommentMarkdown.parse("He &gt;!dies!&lt; there", false);
        assertEquals("He dies there", inside.text);
        assertEquals(CommentMarkdown.Kind.SPOILER, inside.spans.get(0).kind);
        assertEquals(CommentMarkdown.Kind.QUOTE, CommentMarkdown.parse("> said", false).spans.get(0).kind);
        assertEquals("2 * 3 * 4", CommentMarkdown.parse("2 * 3 * 4", false).text);
        assertEquals("so nice", CommentMarkdown.parse("so *nice*", false).text);
    }
}
