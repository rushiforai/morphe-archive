package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class SearchStreamsTest {
    @Test public void resumeRequiresSameScopeQueryAndPane() throws Exception {
        JSONObject variables = new JSONObject().put("query", "cats").put("queryId", "1")
                .put("filters", new JSONArray().put("abc")).put("options", new JSONArray().put("media"));
        JSONObject payload = new JSONObject().put("variables", variables);
        String key = SearchStreams.retryKey(payload);
        assertNotNull(key);
        variables.put("queryId", "2");
        assertEquals(key, SearchStreams.retryKey(payload));
        variables.put("query", "dogs");
        assertNotEquals(key, SearchStreams.retryKey(payload));
        variables.put("query", "cats").put("options", new JSONArray().put("posts"));
        assertNotEquals(key, SearchStreams.retryKey(payload));
        variables.put("options", new JSONArray().put("media")).put("filters", new JSONArray().put("xyz"));
        assertNotEquals(key, SearchStreams.retryKey(payload));
        variables.remove("filters");
        assertNull(SearchStreams.retryKey(payload));
    }

    @Test public void scanLimitUsesNativeActionDistinctFromEmpty() throws Exception {
        JSONObject telemetry = new JSONObject().put("trackingContext", new JSONObject());
        JSONObject node = SearchRows.loadMore(telemetry).getJSONObject("node");
        assertEquals("SearchRetrySearchBehavior", node.getJSONObject("behaviors").getJSONObject("cta").getString("__typename"));
        assertNotEquals(SearchRows.empty(telemetry).getJSONObject("node").getJSONObject("presentation").getString("message"),
                node.getJSONObject("presentation").getString("message"));
    }

    private static JSONObject reply(JSONObject layout) throws Exception {
        return new JSONObject().put("data", new JSONObject().put("search", new JSONObject()
                .put("dynamic", new JSONObject().put("components", layout))));
    }

    @Test public void limitedFirstPageResumesWithoutRepeatingReadsAndEndsOnce() throws Exception {
        Archive owner = Archive.session();
        owner.activity.index("sample");
        JSONObject vars = new JSONObject().put("query", "update").put("queryId", "1")
                .put("filters", new JSONArray().put("sample")).put("options", new JSONArray().put("posts"));
        JSONObject payload = new JSONObject().put("variables", vars);
        for (boolean hit : new boolean[]{true, false}) {
            JSONObject layout = NativeSearchTest.layout("/user/sample", "posts");
            JSONObject main = layout.getJSONObject("main");
            main.getJSONObject("pageInfo").put("hasNextPage", true).put("endCursor", "1");
            JSONObject first = reply(layout);
            java.util.List<String> calls = new java.util.ArrayList<>();
            SearchStreams.Live live = after -> {
                calls.add(after);
                try {
                    JSONObject next = NativeSearchTest.layout("/user/sample", "posts");
                    JSONObject page = next.getJSONObject("main");
                    if (!"3".equals(after)) {
                        page.getJSONObject("pageInfo").put("hasNextPage", true)
                                .put("endCursor", String.valueOf(Integer.parseInt(after) + 1));
                    } else if (hit) {
                        JSONObject row = new JSONObject().put("__typename", "SearchPost").put("id", "example")
                                .put("post", new JSONObject().put("id", "t3_hit"));
                        page.getJSONArray("edges").put(new JSONObject().put("node", new JSONObject()
                                .put("__typename", "SearchListComponent").put("children", new JSONArray().put(row))));
                    }
                    return reply(next);
                } catch (Exception invalid) { throw new java.io.IOException(invalid); }
            };
            assertTrue(SearchStreams.first(first, NativeSearch.parse(first), owner, live, true, true, false, payload));
            assertEquals(java.util.Arrays.asList("1", "2"), calls);
            assertEquals("archive_continue", main.getJSONArray("edges").getJSONObject(0).getJSONObject("node").getString("id"));
            vars.put("queryId", "retry");
            String key = SearchStreams.pending(payload, owner, true, false);
            assertNotNull(key);
            assertNull(SearchStreams.pending(payload, owner, false, true));
            JSONObject result = SearchStreams.next(key, owner, live);
            assertEquals(java.util.Arrays.asList("1", "2", "3"), calls);
            assertNull(SearchStreams.pending(payload, owner, true, false));
            JSONArray edges = NativeSearchReplay.componentsOf(result).getJSONObject("main").getJSONArray("edges");
            assertEquals(1, edges.length());
            assertEquals(hit ? "SearchListComponent" : "SearchErrorMessage",
                    edges.getJSONObject(0).getJSONObject("node").getString("__typename"));
        }
    }
}
