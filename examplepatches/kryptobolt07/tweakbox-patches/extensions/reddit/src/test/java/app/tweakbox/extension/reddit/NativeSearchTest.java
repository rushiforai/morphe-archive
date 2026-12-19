package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class NativeSearchTest {
    private static JSONObject layout(String path, String pane) throws Exception {
        JSONObject state = new JSONObject().put("pane", pane).put("query", "update");
        JSONObject search = new JSONObject().put("scope", new JSONObject().put("path", path));
        JSONObject telemetry = new JSONObject().put("trackingContext", new JSONObject().put("search", search));
        JSONObject node = new JSONObject().put("__typename", "SearchErrorMessage");
        JSONObject main = new JSONObject().put("edges", new JSONArray().put(new JSONObject().put("node", node)))
                .put("pageInfo", new JSONObject().put("hasNextPage", false).put("hasPreviousPage", false));
        return new JSONObject().put("__typename", "SearchResultsMainLayout").put("appliedState", state)
                .put("telemetry", telemetry).put("main", main);
    }

    private static NativeSearch parse(JSONObject layout) throws Exception {
        return NativeSearch.parse(new JSONObject().put("data", new JSONObject().put("search", new JSONObject()
                .put("dynamic", new JSONObject().put("components", layout)))));
    }

    private static SearchStreams.Stream stream(JSONObject layout, boolean nsfw) throws Exception {
        return new SearchStreams.Stream(parse(layout), new JSONObject(), layout.getJSONObject("telemetry"), false, nsfw);
    }

    private static JSONObject row(String id) throws Exception {
        return new JSONObject().put("id", id).put("author", "Example").put("author_fullname", "t2_a")
                .put("subreddit", "news").put("subreddit_id", "t5_b").put("title", "An update")
                .put("created_utc", 1000).put("num_comments", 15).put("is_self", true);
    }

    private static List<String> ids(List<SearchMerge.Row> rows) {
        List<String> out = new ArrayList<>();
        for (SearchMerge.Row row : rows) out.add(row.id);
        return out;
    }

    @Test public void leavesGlobalUnsupportedPanesAndOperatorsAlone() throws Exception {
        assertNull(parse(layout("/", "posts")));
        assertNull(parse(layout("/u/example/", "people")));
        assertNull(parse(layout("/u/example/", "communities")));
        assertNull(parse(layout("/u/example/posts", "posts")));
        assertNotNull(parse(layout("/user/example", "posts")));
        JSONObject layout = layout("/user/example", "posts");
        layout.getJSONObject("appliedState").put("query", "flair:test");
        assertNull(parse(layout));
    }

    @Test public void archiveMatchesNeedTheScopeTheTermAndTheNsfwSetting() throws Exception {
        List<JSONObject> rows = Arrays.asList(row("one"), row("two").put("author", "wrong"),
                row("three").put("over_18", true), row("four").put("title", "Unrelated"),
                row("five").put("spoiler", true), row("six").put("title", "[deleted]"));
        JSONObject layout = layout("/user/example/", "posts");
        assertEquals(Arrays.asList("t3_one"),
                ids(SearchStreams.candidates(rows, stream(layout, false), ActivityIndex.Source.ARCHIVE)));
        assertEquals(Arrays.asList("t3_one", "t3_three"),
                ids(SearchStreams.candidates(rows, stream(layout, true), ActivityIndex.Source.ARCHIVE)));
    }

    @Test public void everyWordOfTheTermMustMatch() throws Exception {
        List<JSONObject> rows = Arrays.asList(row("m1").put("title", "President Coronavirus Guidelines"),
                row("m2").put("title", "President only"));
        JSONObject layout = layout("/user/example/", "posts");
        layout.getJSONObject("appliedState").put("query", "president guidelines");
        assertEquals(Arrays.asList("t3_m1"),
                ids(SearchStreams.candidates(rows, stream(layout, false), ActivityIndex.Source.ARCHIVE)));
    }

    @Test public void timeRangeAppliesToArchiveRows() throws Exception {
        long now = System.currentTimeMillis() / 1000L;
        List<JSONObject> rows = Arrays.asList(row("recent").put("created_utc", now - 600),
                row("older").put("created_utc", now - 10 * 86400L));
        JSONObject layout = layout("/u/example/", "posts");
        layout.getJSONObject("appliedState").put("query", JSONObject.NULL);
        layout.getJSONObject("telemetry").getJSONObject("trackingContext").getJSONObject("search")
                .put("sort", "new").put("range", "day");
        assertEquals(Arrays.asList("t3_recent"),
                ids(SearchStreams.candidates(rows, stream(layout, false), ActivityIndex.Source.ARCHIVE)));
    }

    @Test public void commentMatchesKeepTheirPost() throws Exception {
        JSONObject comment = row("c").put("link_id", "t3_q").put("body", "An update on this");
        JSONObject layout = layout("/r/news", "comments");
        List<SearchMerge.Row> rows = SearchStreams.candidates(Arrays.asList(comment), stream(layout, false),
                ActivityIndex.Source.ARCHIVE);
        assertEquals(Arrays.asList("t1_c"), ids(rows));
        assertEquals("q", ((SearchStreams.Candidate) rows.get(0).value).item.post);
    }

    @Test public void redditsResultsAreReadAndOtherEdgesKeepTheirPlace() throws Exception {
        JSONObject layout = layout("/user/example/", "posts");
        JSONArray edges = new JSONArray()
                .put(new JSONObject().put("node", new JSONObject().put("__typename", "SearchScopeSwitcher")))
                .put(new JSONObject().put("node", new JSONObject().put("__typename", "SearchListComponent")
                        .put("children", new JSONArray()
                                .put(new JSONObject().put("__typename", "SearchPost").put("post", new JSONObject()
                                        .put("id", "t3_live").put("createdAt", "2020-07-16T13:18:39.000000+0000")
                                        .put("score", 42).put("commentCount", 3))))))
                .put(new JSONObject().put("node", new JSONObject().put("__typename", "SearchSpellCorrectionApplied")));
        JSONArray kept = new JSONArray();
        List<SearchMerge.Row> rows = SearchStreams.liveRows(edges, stream(layout, false), kept);
        assertEquals(1, rows.size());
        assertTrue(rows.get(0).live);
        assertEquals(1594905519L, rows.get(0).time);
        assertEquals(42L, rows.get(0).score);
        assertEquals(3, kept.length());
        assertEquals("SearchScopeSwitcher", kept.getJSONObject(0).getJSONObject("node").getString("__typename"));
        assertFalse(kept.getJSONObject(1).has("node"));
        assertEquals("SearchSpellCorrectionApplied",
                kept.getJSONObject(2).getJSONObject("node").getString("__typename"));
    }

    @Test public void sortChoosesTheMergeOrder() throws Exception {
        JSONObject layout = layout("/user/example/", "comments");
        layout.getJSONObject("telemetry").getJSONObject("trackingContext").getJSONObject("search").put("sort", "top");
        assertEquals(SearchMerge.Order.TOP, stream(layout, false).merge.order);
    }

    @Test public void metadataMustMatchBothNameAndId() throws Exception {
        JSONObject exact = new JSONObject().put("display_name", "News").put("id", "b");
        JSONArray records = new JSONArray().put(exact);
        assertSame(exact, Archive.matchingCommunity(records, "news", "b"));
        assertNull(Archive.matchingCommunity(records, "other", "b"));
        assertNull(Archive.matchingCommunity(records, "news", "c"));
    }
}
