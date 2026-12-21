package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class NativeSearchReplayTest {

    private static JSONObject requestPayload(String author, String query, String pane, String after) throws Exception {
        JSONArray filters = new JSONArray()
                .put(new JSONObject().put("key", "author_names").put("value", author))
                .put(new JSONObject().put("key", "sort").put("value", "top"))
                .put(new JSONObject().put("key", "t").put("value", "all"));
        JSONArray options = new JSONArray()
                .put(new JSONObject().put("key", "pane").put("value", pane))
                .put(new JSONObject().put("key", "pref_allow_nsfw").put("value", "true"));
        if (after != null) options.put(new JSONObject().put("key", "after").put("value", after));
        return new JSONObject()
                .put("operationName", "DynamicSearch")
                .put("variables", new JSONObject()
                        .put("query", query)
                        .put("queryId", "q-123")
                        .put("filters", filters)
                        .put("options", options))
                .put("extensions", new JSONObject()
                        .put("persistedQuery", new JSONObject().put("version", 1).put("sha256Hash", "abc")));
    }

    private static JSONObject layoutReply(String scopePath, String pane, String query, JSONArray edges,
                                          boolean hasNext, boolean hasPrev, String endCursor) throws Exception {
        JSONObject searchCtx = new JSONObject()
                .put("queryID", "q-123")
                .put("scope", scopePath == null ? JSONObject.NULL
                        : new JSONObject().put("__typename", "SearchScope").put("path", scopePath));
        JSONObject layout = new JSONObject()
                .put("__typename", "SearchResultsMainLayout")
                .put("appliedState", new JSONObject()
                        .put("__typename", "SearchAppliedState")
                        .put("pane", pane)
                        .put("query", query))
                .put("top", new JSONObject().put("title", "scoped-top"))
                .put("telemetry", new JSONObject()
                        .put("trackingContext", new JSONObject().put("search", searchCtx)))
                .put("main", new JSONObject()
                        .put("edges", edges)
                        .put("pageInfo", new JSONObject()
                                .put("hasNextPage", hasNext)
                                .put("hasPreviousPage", hasPrev)
                                .put("endCursor", endCursor == null ? JSONObject.NULL : endCursor)));
        return new JSONObject().put("data", new JSONObject()
                .put("search", new JSONObject()
                        .put("dynamic", new JSONObject().put("components", layout))));
    }

    private static JSONObject mediaPostChild(String id, String author) throws Exception {
        return new JSONObject()
                .put("__typename", "SearchMediaPost")
                .put("id", "media:" + id)
                .put("post", new JSONObject()
                        .put("id", id)
                        .put("authorInfo", new JSONObject().put("__typename", "Redditor").put("name", author)));
    }

    private static JSONObject postChild(String id, String author) throws Exception {
        return new JSONObject()
                .put("__typename", "SearchPost")
                .put("id", "post:" + id)
                .put("post", new JSONObject()
                        .put("id", id)
                        .put("authorInfo", new JSONObject().put("__typename", "Redditor").put("name", author)));
    }

    @Test
    public void parsesProfileRequestAndBuildsUnscopedPayload() throws Exception {
        JSONObject payload = requestPayload("chuggingdeemer", "motobook", "media", null);
        NativeSearchReplay.RequestSpec spec = NativeSearchReplay.parseRequest(payload);
        assertNotNull(spec);
        assertEquals("chuggingdeemer", spec.author);
        assertEquals("media", spec.pane);
        assertTrue(spec.media());
        assertFalse(spec.isReplayCursor());

        JSONObject unscoped = NativeSearchReplay.buildUnscopedPayload(spec, null);
        JSONObject vars = unscoped.getJSONObject("variables");
        assertEquals("author:\"chuggingdeemer\" motobook", vars.getString("query"));
        JSONArray filters = vars.getJSONArray("filters");
        assertEquals(2, filters.length());
        for (int i = 0; i < filters.length(); i++) {
            assertFalse("author_names".equalsIgnoreCase(filters.getJSONObject(i).getString("key")));
        }

        // Strips Reddit's u_ / u/ userSubreddit prefix from author_names filter.
        NativeSearchReplay.RequestSpec prefixed = NativeSearchReplay.parseRequest(
                requestPayload("u_chuggingdeemer", "motobook", "media", null));
        assertNotNull(prefixed);
        assertEquals("chuggingdeemer", prefixed.author);
        assertEquals("author:\"chuggingdeemer\" motobook",
                NativeSearchReplay.buildUnscopedPayload(prefixed, null).getJSONObject("variables").getString("query"));

        // Resolves initial pane="unknown" to the response's pane and writes it into unscoped options.
        NativeSearchReplay.RequestSpec unknown = NativeSearchReplay.parseRequest(
                requestPayload("u_chuggingdeemer", "", "unknown", null));
        assertNotNull(unknown);
        assertTrue(unknown.unknownPane());
        NativeSearchReplay.RequestSpec resolved = unknown.withPane("posts");
        assertTrue(resolved.supportedPane());
        JSONArray resolvedOpts = NativeSearchReplay.buildUnscopedPayload(resolved, null)
                .getJSONObject("variables").getJSONArray("options");
        String resolvedPane = null;
        for (int i = 0; i < resolvedOpts.length(); i++) {
            if ("pane".equals(resolvedOpts.getJSONObject(i).getString("key"))) {
                resolvedPane = resolvedOpts.getJSONObject(i).getString("value");
            }
        }
        assertEquals("posts", resolvedPane);

        // Queryless request rewrites to exact author operator and decodes pane-prefixed cursor.
        NativeSearchReplay.RequestSpec queryless = NativeSearchReplay.parseRequest(
                requestPayload("montumentalll", "", "unknown", "tbx_ds:posts:cursor_1"));
        assertNotNull(queryless);
        assertTrue(queryless.isReplayCursor());
        assertEquals("posts", queryless.cursorPane());
        assertEquals("cursor_1", queryless.realAfter());
        JSONObject page2 = NativeSearchReplay.buildUnscopedPayload(queryless.withPane("posts"), queryless.realAfter());
        assertEquals("author:\"montumentalll\"", page2.getJSONObject("variables").getString("query"));
        JSONArray opts = page2.getJSONObject("variables").getJSONArray("options");
        String afterVal = null;
        for (int i = 0; i < opts.length(); i++) {
            if ("after".equals(opts.getJSONObject(i).getString("key"))) afterVal = opts.getJSONObject(i).getString("value");
        }
        assertEquals("cursor_1", afterVal);
    }

    @Test
    public void ignoresGlobalOrSubredditScopedRequests() throws Exception {
        JSONObject global = requestPayload("chuggingdeemer", "test", "posts", null);
        global.getJSONObject("variables").put("filters", new JSONArray());
        assertNull(NativeSearchReplay.parseRequest(global));

        JSONObject both = requestPayload("chuggingdeemer", "test", "posts", null);
        both.getJSONObject("variables").getJSONArray("filters")
                .put(new JSONObject().put("key", "subreddit_names").put("value", "Android"));
        NativeSearchReplay.RequestSpec spec = NativeSearchReplay.parseRequest(both);
        assertNotNull(spec);
        assertTrue(spec.hasOtherScope);
    }

    private static JSONObject commentChild(String id, String author) throws Exception {
        return new JSONObject()
                .put("__typename", "SearchComment")
                .put("id", "comment:" + id)
                .put("comment", new JSONObject()
                        .put("id", id)
                        .put("authorInfo", new JSONObject().put("__typename", "Redditor").put("name", author)));
    }

    private static JSONObject listEdge(JSONArray children) throws Exception {
        return new JSONObject().put("node", new JSONObject()
                .put("__typename", "SearchListComponent")
                .put("presentation", new JSONObject().put("__typename", "SearchListComponentDefaultPresentation"))
                .put("children", children));
    }

    @Test
    public void readsRawSourceCursorOnlyWhileRedditHasMore() throws Exception {
        assertEquals("raw_2", NativeSearchReplay.sourceNextCursor(
                layoutReply(null, "comments", "q", new JSONArray(), true, true, "raw_2")));
        assertNull(NativeSearchReplay.sourceNextCursor(
                layoutReply(null, "comments", "q", new JSONArray(), false, true, "raw_2")));
        assertNull(NativeSearchReplay.sourceNextCursor(
                layoutReply(null, "comments", "q", new JSONArray(), true, true, null)));
        assertNull(NativeSearchReplay.sourceNextCursor(
                layoutReply(null, "comments", "q", new JSONArray(), true, true, "tbx_ds:comments:x")));
    }

    @Test
    public void replaysCommentsForAnyLiveProfileButOtherPanesOnlyWhenHidden() throws Exception {
        NativeSearchReplay.RequestSpec comments = NativeSearchReplay.parseRequest(
                requestPayload("maxwellhill", "bitcoin", "comments", null));
        NativeSearchReplay.RequestSpec posts = NativeSearchReplay.parseRequest(
                requestPayload("maxwellhill", "bitcoin", "posts", null));
        assertTrue(NativeSearchReplay.shouldReplay(comments, false));
        assertFalse(NativeSearchReplay.shouldReplay(posts, false));
        assertTrue(NativeSearchReplay.shouldReplay(posts, true));
        assertFalse(NativeSearchReplay.shouldReplay(null, true));
    }

    @Test
    public void splicesCommentsForVisibleProfileAndKeepsNativeEmptyStateWhenReplayFindsNothing() throws Exception {
        NativeSearchReplay.RequestSpec spec = NativeSearchReplay.parseRequest(
                requestPayload("maxwellhill", "bitcoin", "comments", null));
        JSONObject emptyState = new JSONObject().put("node", new JSONObject().put("__typename", "SearchErrorMessage"));
        JSONObject scoped = layoutReply("/user/maxwellhill", "comments", "bitcoin",
                new JSONArray().put(emptyState), false, false, null);
        String before = scoped.toString();

        JSONObject foreignOnly = layoutReply(null, "comments", "author:\"maxwellhill\" bitcoin",
                new JSONArray().put(listEdge(new JSONArray().put(commentChild("t1_other", "someone_else")))),
                true, false, "c1");
        assertFalse(NativeSearchReplay.spliceIntoScoped(scoped, foreignOnly, spec, new HashSet<>(), null, true));
        assertEquals(before, scoped.toString());

        JSONObject unscoped = layoutReply(null, "comments", "author:\"maxwellhill\" bitcoin",
                new JSONArray().put(listEdge(new JSONArray()
                        .put(commentChild("t1_a", "MaxwellHill"))
                        .put(commentChild("t1_other", "someone_else")))),
                true, false, "c1");
        Set<String> seen = new HashSet<>();
        assertTrue(NativeSearchReplay.spliceIntoScoped(scoped, unscoped, spec, seen, null, true));
        JSONObject main = NativeSearchReplay.componentsOf(scoped).getJSONObject("main");
        JSONArray edges = main.getJSONArray("edges");
        assertEquals(1, edges.length());
        JSONArray kept = edges.getJSONObject(0).getJSONObject("node").getJSONArray("children");
        assertEquals(1, kept.length());
        assertEquals("t1_a", kept.getJSONObject(0).getJSONObject("comment").getString("id"));
        assertEquals("tbx_ds:comments:c1", main.getJSONObject("pageInfo").getString("endCursor"));
        assertEquals(1, seen.size());
    }

    @Test
    public void splicesUnscopedMediaIntoScopedShellAndFiltersForeignOrAdItems() throws Exception {
        NativeSearchReplay.RequestSpec spec = NativeSearchReplay.parseRequest(
                requestPayload("chuggingdeemer", "", "media", null));
        JSONArray scopedEdges = new JSONArray()
                .put(new JSONObject().put("node", new JSONObject().put("__typename", "SearchScopeSwitcher")))
                .put(new JSONObject().put("node", new JSONObject()
                        .put("__typename", "SearchGridComponent")
                        .put("children", new JSONArray().put(mediaPostChild("t3_visible", "chuggingdeemer")))));
        JSONObject scoped = layoutReply("/user/chuggingdeemer", "media", "", scopedEdges, false, false, null);

        JSONArray unscopedChildren = new JSONArray()
                .put(mediaPostChild("t3_visible", "chuggingdeemer"))
                .put(mediaPostChild("t3_hidden", "ChuggingDeemer"))
                .put(mediaPostChild("t3_other", "someone_else"))
                .put(new JSONObject().put("__typename", "SearchAdPost").put("id", "ad_1"));
        JSONArray unscopedEdges = new JSONArray()
                .put(new JSONObject().put("node", new JSONObject().put("__typename", "SearchAnswersPreview")))
                .put(new JSONObject().put("node", new JSONObject()
                        .put("__typename", "SearchGridComponent")
                        .put("children", unscopedChildren)));
        JSONObject unscoped = layoutReply(null, "media", "author:\"chuggingdeemer\"", unscopedEdges, true, false, "next_page_1");

        Set<String> seen = new HashSet<>();
        Set<String> hidden = new HashSet<>();
        assertTrue(NativeSearchReplay.spliceIntoScoped(scoped, unscoped, spec, seen, hidden));

        JSONObject layout = NativeSearchReplay.componentsOf(scoped);
        assertEquals("", layout.getJSONObject("appliedState").getString("query"));
        assertEquals("/user/chuggingdeemer",
                layout.getJSONObject("telemetry").getJSONObject("trackingContext")
                        .getJSONObject("search").getJSONObject("scope").getString("path"));
        JSONArray mergedEdges = layout.getJSONObject("main").getJSONArray("edges");
        assertEquals(2, mergedEdges.length());
        assertEquals("SearchScopeSwitcher", mergedEdges.getJSONObject(0).getJSONObject("node").getString("__typename"));
        JSONArray kept = mergedEdges.getJSONObject(1).getJSONObject("node").getJSONArray("children");
        assertEquals(2, kept.length());
        assertEquals("t3_visible", kept.getJSONObject(0).getJSONObject("post").getString("id"));
        assertEquals("t3_hidden", kept.getJSONObject(1).getJSONObject("post").getString("id"));
        assertEquals(2, seen.size());
        assertTrue(hidden.contains("t3_hidden"));
        assertFalse(hidden.contains("t3_visible"));

        JSONObject pageInfo = layout.getJSONObject("main").getJSONObject("pageInfo");
        assertTrue(pageInfo.getBoolean("hasNextPage"));
        assertEquals("tbx_ds:media:next_page_1", pageInfo.getString("endCursor"));
    }

    @Test
    public void rewritesContinuationWithCachedShellAndEndsPaginationCleanly() throws Exception {
        Archive session = Archive.session();
        NativeSearchReplay.RequestSpec page1Spec = NativeSearchReplay.parseRequest(
                requestPayload("montumentalll", "", "posts", null));
        JSONObject page1Scoped = layoutReply("/user/montumentalll", "posts", "", new JSONArray(), false, false, null);
        NativeSearchReplay.saveShell(session, page1Spec, page1Scoped);

        NativeSearchReplay.RequestSpec page2Spec = NativeSearchReplay.parseRequest(
                requestPayload("montumentalll", "", "posts", "tbx_ds:cursor_1"));
        JSONObject shell = NativeSearchReplay.loadShell(session, page2Spec);
        assertNotNull(shell);

        JSONArray page2Edges = new JSONArray().put(new JSONObject().put("node", new JSONObject()
                .put("__typename", "SearchListComponent")
                .put("presentation", new JSONObject().put("__typename", "SearchListComponentDefaultPresentation"))
                .put("children", new JSONArray()
                        .put(postChild("t3_p2", "montumentalll"))
                        .put(postChild("t3_wrong", "other_user")))));
        JSONObject page2Reply = layoutReply(null, "posts", "author:\"montumentalll\"", page2Edges, false, true, null);

        Set<String> seen = new HashSet<>();
        assertTrue(NativeSearchReplay.rewriteContinuation(page2Reply, shell, page2Spec, seen));
        JSONObject layout = NativeSearchReplay.componentsOf(page2Reply);
        assertEquals("", layout.getJSONObject("appliedState").getString("query"));
        assertEquals("/user/montumentalll",
                layout.getJSONObject("telemetry").getJSONObject("trackingContext")
                        .getJSONObject("search").getJSONObject("scope").getString("path"));
        assertEquals(1, seen.size());
        assertTrue(seen.contains("t3_p2"));
        assertFalse(NativeSearchReplay.hasNextPage(page2Reply));

        // Terminal empty reply when disabled mid-scroll never leaks tbx_ds: and ends pagination.
        JSONObject terminal = NativeSearchReplay.emptyTerminal(shell, page2Spec);
        JSONObject terminalLayout = NativeSearchReplay.componentsOf(terminal);
        assertNotNull(terminalLayout);
        assertEquals(0, terminalLayout.getJSONObject("main").getJSONArray("edges").length());
        assertFalse(NativeSearchReplay.hasNextPage(terminal));
    }

    @Test
    public void hiddenProfileZeroMatchesKeepsScopeSwitcherAndShowsEmptyStateOnce() throws Exception {
        NativeSearchReplay.RequestSpec spec = NativeSearchReplay.parseRequest(
                requestPayload("chuggingdeemer", "kind", "posts", null));
        JSONObject switcher = new JSONObject().put("node", new JSONObject().put("__typename", "SearchScopeSwitcher"));
        JSONObject scopedWithSwitcherOnly = layoutReply("/user/chuggingdeemer", "posts", "kind",
                new JSONArray().put(switcher), false, false, null);
        JSONObject emptyUnscoped = layoutReply(null, "posts", "author:\"chuggingdeemer\" kind",
                new JSONArray(), false, false, null);

        assertTrue(NativeSearchReplay.spliceIntoScoped(
                scopedWithSwitcherOnly, emptyUnscoped, spec, new HashSet<>(), new HashSet<>(), false));
        JSONArray edges = NativeSearchReplay.componentsOf(scopedWithSwitcherOnly)
                .getJSONObject("main").getJSONArray("edges");
        assertEquals(2, edges.length());
        assertEquals("SearchScopeSwitcher", edges.getJSONObject(0).getJSONObject("node").getString("__typename"));
        assertEquals("SearchErrorMessage", edges.getJSONObject(1).getJSONObject("node").getString("__typename"));
        assertFalse(NativeSearchReplay.ensureEmptyState(scopedWithSwitcherOnly));

        JSONObject nativeEmpty = new JSONObject().put("node", new JSONObject()
                .put("__typename", "SearchErrorMessage").put("id", "native_empty"));
        JSONObject scopedWithNativeEmpty = layoutReply("/user/chuggingdeemer", "posts", "kind",
                new JSONArray().put(switcher).put(nativeEmpty), false, false, null);
        assertTrue(NativeSearchReplay.spliceIntoScoped(
                scopedWithNativeEmpty, emptyUnscoped, spec, new HashSet<>(), new HashSet<>(), false));
        JSONArray preserved = NativeSearchReplay.componentsOf(scopedWithNativeEmpty)
                .getJSONObject("main").getJSONArray("edges");
        assertEquals(2, preserved.length());
        assertEquals("native_empty", preserved.getJSONObject(1).getJSONObject("node").getString("id"));
    }

    @Test
    public void ensureEmptyStateHandlesScopeSwitcherOnlyDuplicatesHitsAndContinuationPages() throws Exception {
        JSONObject switcher = new JSONObject().put("node", new JSONObject().put("__typename", "SearchScopeSwitcher"));
        JSONObject empty = new JSONObject().put("node", new JSONObject().put("__typename", "SearchErrorMessage"));

        // Scope switcher without empty message gets native empty state exactly once.
        JSONObject blank = layoutReply("/user/sam", "posts", "kind", new JSONArray().put(switcher), false, false, null);
        assertTrue(NativeSearchReplay.ensureEmptyState(blank));
        JSONArray blankEdges = NativeSearchReplay.componentsOf(blank).getJSONObject("main").getJSONArray("edges");
        assertEquals(2, blankEdges.length());
        assertEquals("SearchErrorMessage", blankEdges.getJSONObject(1).getJSONObject("node").getString("__typename"));
        assertFalse(NativeSearchReplay.ensureEmptyState(blank));

        // Duplicate empty states collapse to one.
        JSONObject dup = layoutReply("/user/sam", "posts", "kind",
                new JSONArray().put(switcher).put(empty).put(empty), false, false, null);
        assertTrue(NativeSearchReplay.ensureEmptyState(dup));
        assertEquals(2, NativeSearchReplay.componentsOf(dup).getJSONObject("main").getJSONArray("edges").length());

        // Real hits strip any stray empty state.
        JSONObject hits = layoutReply("/user/sam", "posts", "kind",
                new JSONArray().put(switcher).put(listEdge(new JSONArray().put(postChild("t3_1", "sam")))).put(empty),
                false, false, null);
        assertTrue(NativeSearchReplay.ensureEmptyState(hits));
        JSONArray hitEdges = NativeSearchReplay.componentsOf(hits).getJSONObject("main").getJSONArray("edges");
        assertEquals(2, hitEdges.length());
        assertEquals("SearchListComponent", hitEdges.getJSONObject(1).getJSONObject("node").getString("__typename"));

        // Continuation pages and non-terminal pages never show an empty state.
        JSONObject page2 = layoutReply("/user/sam", "posts", "kind", new JSONArray(), false, true, null);
        assertFalse(NativeSearchReplay.ensureEmptyState(page2));
        assertEquals(0, NativeSearchReplay.componentsOf(page2).getJSONObject("main").getJSONArray("edges").length());

        JSONObject grid = new JSONObject().put("node", new JSONObject().put("__typename", "SearchGridComponent")
                .put("children", new JSONArray().put(new JSONObject().put("__typename", "SearchMediaPost"))));
        JSONObject media = layoutReply("/r/test", "media", "", new JSONArray().put(grid).put(empty), true, false, "c2");
        assertTrue(NativeSearchReplay.ensureEmptyState(media));
        assertEquals(1, NativeSearchReplay.componentsOf(media).getJSONObject("main").getJSONArray("edges").length());
        JSONObject tail = layoutReply("/r/test", "media", "", new JSONArray().put(empty), false, false, null);
        assertTrue(NativeSearchReplay.ensureEmptyState(tail, false));
        assertEquals(0, NativeSearchReplay.componentsOf(tail).getJSONObject("main").getJSONArray("edges").length());

        JSONObject paging = layoutReply("/user/sam", "posts", "kind", new JSONArray().put(switcher), true, false, "c1");
        assertFalse(NativeSearchReplay.ensureEmptyState(paging));
        assertEquals(1, NativeSearchReplay.componentsOf(paging).getJSONObject("main").getJSONArray("edges").length());
    }
}
