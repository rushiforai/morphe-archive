package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class ListFiltersTest {
    private static ListRecord row(String id, String community, String type, long created, JSONObject meta) {
        return new ListRecord(id, id, "Title " + id, "someone", community, type, "", created, false, meta);
    }

    private static JSONObject edge(String id) throws Exception {
        return new JSONObject().put("node", new JSONObject().put("id", id));
    }

    private static List<String> ids(JSONArray edges) {
        List<String> out = new ArrayList<>();
        for (int i = 0; i < edges.length(); i++) out.add(edges.optJSONObject(i).optJSONObject("node").optString("id"));
        return out;
    }

    private static JSONArray sample() throws Exception {
        return new JSONArray().put(edge("t3_a")).put(edge("t3_b")).put(edge("t3_c")).put(edge("t3_x"));
    }

    private static final long NOW = java.time.Instant.now().getEpochSecond();

    private static java.util.function.Function<JSONObject, ListRecord> reader() {
        return node -> {
            try {
                switch (node.optString("id")) {
                    case "t3_a": return row("t3_a", "Alpha", "IMAGE", NOW, new JSONObject().put("score", 500)
                            .put("over_18", true).put("domain", "i.redd.it").put("num_comments", 3));
                    case "t3_b": return row("t3_b", "Beta", "TEXT", NOW - 40L * 86_400L, new JSONObject().put("score", 5)
                            .put("spoiler", true).put("is_self", true).put("num_comments", 0));
                    case "t3_c": return row("t3_c", "alpha", "LINK", NOW, new JSONObject().put("score", 50)
                            .put("domain", "www.YouTube.com").put("num_comments", 120));
                    default: return null;
                }
            } catch (org.json.JSONException e) {
                throw new IllegalStateException(e);
            }
        };
    }

    private static ActivityFilters.State state() { return new ActivityFilters.State(); }

    @Test public void severalCommunitiesKeepMatchesAndUnreadableEdges() throws Exception {
        ActivityFilters.State state = state();
        state.more.communities.add("alpha");
        assertEquals(Arrays.asList("t3_a", "t3_c", "t3_x"), ids(ListFilters.keep(sample(), state, false, reader())));
        state.more.communities.add("Beta");
        assertEquals(4, ListFilters.keep(sample(), state, false, reader()).length());
        assertTrue(state.more.seenCommunities.contains("beta"));
        assertTrue(state.more.seenSites.contains("youtube.com"));
    }

    @Test public void typeDateNsfwSpoilerAndScoresNarrow() throws Exception {
        ActivityFilters.State state = state();
        state.postType = ActivityFilters.PostType.LINK;
        assertEquals(Arrays.asList("t3_c", "t3_x"), ids(ListFilters.keep(sample(), state, false, reader())));
        state.postType = ActivityFilters.PostType.ALL;
        state.date = ActivityFilters.DateRange.MONTH;
        assertEquals(Arrays.asList("t3_a", "t3_c", "t3_x"), ids(ListFilters.keep(sample(), state, false, reader())));
        state.date = ActivityFilters.DateRange.ANY;
        state.more.nsfw = FeedFilter.Nsfw.HIDE;
        state.more.hideSpoilers = true;
        assertEquals(Arrays.asList("t3_c", "t3_x"), ids(ListFilters.keep(sample(), state, false, reader())));
        state.more.reset();
        state.more.minScore = 100;
        assertEquals(Arrays.asList("t3_a", "t3_x"), ids(ListFilters.keep(sample(), state, false, reader())));
        state.more.minScore = 0;
        state.more.minComments = 100;
        assertEquals(Arrays.asList("t3_c", "t3_x"), ids(ListFilters.keep(sample(), state, false, reader())));
        state.more.minComments = 0;
        state.more.sites.add("youtube.com");
        assertEquals(Arrays.asList("t3_c", "t3_x"), ids(ListFilters.keep(sample(), state, false, reader())));
    }

    @Test public void commentsIgnorePostOnlyFilters() throws Exception {
        ActivityFilters.State state = state();
        state.postType = ActivityFilters.PostType.IMAGE;
        state.more.minComments = 1_000;
        state.more.sites.add("example.com");
        assertEquals(4, ListFilters.keep(sample(), state, true, reader()).length());
    }

    @Test public void onlyThePinnedListSortsOpenTheSheet() {
        assertEquals(PersonalLists.HIDDEN, ListFilters.listForSort("HIDDEN"));
        assertEquals(PersonalLists.UPVOTED, ListFilters.listForSort("UPVOTED"));
        assertEquals(PersonalLists.DOWNVOTED, ListFilters.listForSort("DOWNVOTED"));
        assertNull(ListFilters.listForSort("RECENT"));
        assertEquals(PersonalLists.SAVED, ListFilters.listFor(ListFilters.SAVED_COMMENTS));
        assertNull(ListFilters.listFor("PostsByIds"));
    }

    @Test public void commentHeaderIdScopesEachProfileIndependently() {
        ActivityFilters.clear();
        String aliceId = FilterPills.commentHeaderId("Alice");
        String bobId = FilterPills.commentHeaderId("Bob");
        assertEquals(FilterPills.COMMENT_HEADER + ":alice", aliceId);
        assertEquals(FilterPills.COMMENT_HEADER + ":bob", bobId);
        assertTrue(FilterPills.isCommentHeader(aliceId));
        assertTrue(FilterPills.isCommentHeader(FilterPills.COMMENT_HEADER));
        assertFalse(FilterPills.isCommentHeader("history_sort_header"));
        ActivityFilters.recordScope("Bob", false);
        assertEquals("u/alice", FilterPills.commentScopeFromElement(aliceId));
        assertEquals("u/bob", FilterPills.commentScopeFromElement(bobId));
        assertEquals("u/bob", FilterPills.commentScopeFromElement(FilterPills.COMMENT_HEADER));
        assertEquals(FilterPills.COMMENT_HEADER, FilterPills.commentHeaderId(""));
        assertEquals(FilterPills.COMMENT_HEADER, FilterPills.commentHeaderId(null));
        ActivityFilters.clear();
    }

    @Test public void adultFlagFallsBackWhenMetaOmitsOver18EvenWithCommunityAndAuthor() throws Exception {
        ActivityFilters.State state = state();
        state.more.nsfw = FeedFilter.Nsfw.HIDE;
        JSONObject meta = new JSONObject().put("subreddit", "Alpha").put("author", "alice");
        ListRecord adult = new ListRecord("t3_n", "t3_n", "Title", "alice", "Alpha", "TEXT", "", NOW, true, meta);
        assertFalse(ActivityMatching.matchesList(state, adult, false));
        ListRecord safe = new ListRecord("t3_s", "t3_s", "Title", "alice", "Alpha", "TEXT", "", NOW, false, meta);
        assertTrue(ActivityMatching.matchesList(state, safe, false));
    }
}
