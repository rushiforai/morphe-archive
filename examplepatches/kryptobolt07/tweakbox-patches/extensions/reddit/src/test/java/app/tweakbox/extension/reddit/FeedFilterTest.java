package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class FeedFilterTest {
    @Test public void unknownValuesNeverHideARow() {
        FeedFilter filter = new FeedFilter();
        filter.communities.add("pics");
        filter.authors.add("someone");
        filter.nsfw = FeedFilter.Nsfw.ONLY;
        filter.hideSpoilers = true;
        filter.minScore = 100;
        filter.minComments = 10;
        filter.sites.add("youtube.com");
        assertTrue(filter.matches(new FeedFilter.Row("pics", "", "", null, null, -1, -1), false));
        assertEquals(6, filter.moreCount());
        filter.reset();
        assertTrue(filter.isDefault());
    }

    @Test public void readsGraphQlNodesAndCells() throws Exception {
        JSONObject node = new JSONObject().put("isNsfw", false).put("score", 42)
                .put("authorInfo", new JSONObject().put("name", "Alice"))
                .put("cells", new JSONArray().put(new JSONObject().put("__typename", "ActionCell").put("commentCount", 7))
                        .put(new JSONObject().put("__typename", "LinkCell").put("url", "https://www.example.com/a?b")));
        FeedFilter.Row row = FeedFilter.fromNode(node, "r/Pics");
        assertEquals("Pics", row.community);
        assertEquals("Alice", row.author);
        assertEquals("example.com", row.site);
        assertEquals(42, row.score);
        assertEquals(7, row.comments);
        assertEquals(Boolean.FALSE, row.nsfw);
    }

    @Test public void selfPostsHaveNoSite() throws Exception {
        FeedFilter.Row row = FeedFilter.fromRecord(new JSONObject().put("domain", "self.pics").put("is_self", true));
        assertEquals("", row.site);
        FeedFilter.Row hidden = FeedFilter.fromRecord(new JSONObject().put("score", 1).put("tbx_score_hidden", true));
        assertEquals(-1, hidden.score);
    }

    @Test public void selfDomainWithoutIsSelfIsRejectedBySiteFilter() throws Exception {
        FeedFilter filter = new FeedFilter();
        filter.sites.add("example.com");
        FeedFilter.Row self = FeedFilter.fromRecord(new JSONObject().put("domain", "self.AskReddit"));
        assertTrue(self.self);
        assertEquals("", self.site);
        assertFalse(filter.matches(self, false));
        FeedFilter.Row link = FeedFilter.fromRecord(new JSONObject().put("domain", "example.com"));
        assertFalse(link.self);
        assertTrue(filter.matches(link, false));
        assertEquals(1, filter.moreCount(true));
        assertEquals(0, filter.moreCount(false));
        assertFalse(filter.isDefault(true));
        assertTrue(filter.isDefault(false));
    }

    @Test public void aCommunityFilterShowsOnlyChosenCommunities() {
        FeedFilter filter = new FeedFilter();
        filter.communities.add(NamePart.of("kry"));
        assertTrue(filter.matches(new FeedFilter.Row("r/Kryptos", "", "", null, null, -1, -1), true));
        assertFalse(filter.matches(new FeedFilter.Row("r/Jio", "", "", null, null, -1, -1), true));
        assertFalse(filter.matches(new FeedFilter.Row("", "", "", null, null, -1, -1), true));
    }

    @Test public void aCommentOnADeletedPostIsJudgedByItsLink() throws Exception {
        CommentCommunities.clear();
        JSONObject node = new JSONObject().put("id", "t1_abc")
                .put("postInfo", new JSONObject().put("__typename", "DeletedSubredditPost").put("id", "t3_x"));
        JSONArray edges = new JSONArray().put(new JSONObject().put("node", node));
        assertEquals(java.util.Collections.singletonList("t1_abc"), CommentCommunities.missing(edges));
        CommentCommunities.learn(new JSONObject().put("commentsByIds", new JSONArray().put(JSONObject.NULL)
                .put(new JSONObject().put("id", "t1_abc").put("permalink", "/r/Jio/comments/x/deleted_by_user/abc/"))));
        assertEquals("Jio", ActivityMatching.community(node));
        assertTrue(CommentCommunities.missing(edges).isEmpty());
        assertEquals("u_some-one", CommentCommunities.fromPermalink("/user/some-one/comments/x/title/abc/"));
        assertEquals("", CommentCommunities.fromPermalink(null));
        CommentCommunities.clear();
    }
}
