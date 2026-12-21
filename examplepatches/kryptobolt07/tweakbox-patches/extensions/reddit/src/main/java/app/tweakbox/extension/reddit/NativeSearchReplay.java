package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Replays profile-scoped DynamicSearch requests as unscoped exact-author DynamicSearch queries so Reddit itself
 * handles full-text search, media filtering (pane=media), sorting, time ranges and cursor pagination for live
 * hidden or curated profiles, while preserving the scoped profile UI wrapper. Reddit's own profile-scoped comment
 * search answers empty for every profile, so the Comments pane is replayed for any live profile.
 */
final class NativeSearchReplay {
    static final String CURSOR_PREFIX = "tbx_ds:";
    private static final int MAX_SHELLS = 8;

    private static final Map<String, JSONObject> SHELLS = new LinkedHashMap<String, JSONObject>() {
        @Override protected boolean removeEldestEntry(Map.Entry<String, JSONObject> eldest) {
            return size() > MAX_SHELLS;
        }
    };
    private static Archive shellOwner;

    static synchronized void clear() {
        SHELLS.clear();
        shellOwner = null;
    }

    static final class RequestSpec {
        final String author, pane, rawQuery, after, queryId;
        final boolean hasOtherScope;
        final JSONObject payload;

        RequestSpec(String author, String pane, String rawQuery, String after, String queryId,
                    boolean hasOtherScope, JSONObject payload) {
            this.author = author;
            this.pane = pane;
            this.rawQuery = rawQuery;
            this.after = after;
            this.queryId = queryId;
            this.hasOtherScope = hasOtherScope;
            this.payload = payload;
        }

        boolean comments() { return "comments".equalsIgnoreCase(pane); }
        boolean media() { return "media".equalsIgnoreCase(pane); }
        boolean supportedPane() {
            return "posts".equalsIgnoreCase(pane) || "media".equalsIgnoreCase(pane) || "comments".equalsIgnoreCase(pane);
        }
        boolean unknownPane() {
            return pane == null || pane.isEmpty() || "unknown".equalsIgnoreCase(pane);
        }
        RequestSpec withPane(String resolved) {
            return new RequestSpec(author, resolved, rawQuery, after, queryId, hasOtherScope, payload);
        }
        RequestSpec withAfter(String cursor) {
            return new RequestSpec(author, pane, rawQuery, cursor, queryId, hasOtherScope, payload);
        }
        boolean isReplayCursor() { return after != null && after.startsWith(CURSOR_PREFIX); }
        String cursorPane() {
            if (!isReplayCursor()) return "";
            String rest = after.substring(CURSOR_PREFIX.length());
            int sep = rest.indexOf(':');
            if (sep <= 0) return "";
            String p = rest.substring(0, sep);
            return ("posts".equals(p) || "media".equals(p) || "comments".equals(p)) ? p : "";
        }
        String realAfter() {
            if (!isReplayCursor()) return after;
            String rest = after.substring(CURSOR_PREFIX.length());
            String p = cursorPane();
            return p.isEmpty() ? rest : rest.substring(p.length() + 1);
        }

        boolean querySupported() {
            String trimmed = rawQuery == null ? "" : rawQuery.trim();
            return trimmed.length() <= 200 && !trimmed.contains(":") && !trimmed.contains("\"");
        }

        String shellKey() {
            String qid = queryId == null ? "" : queryId;
            return author.toLowerCase(Locale.ROOT) + "/" + pane.toLowerCase(Locale.ROOT) + "/" + qid;
        }
    }

    /**
     * Hidden, curated or viewer-blocked profiles replay every supported pane. Any other live profile replays only
     * Comments, where Reddit's scoped search returns nothing.
     */
    static boolean shouldReplay(RequestSpec resolved, boolean hiddenProfile) {
        return resolved != null && (hiddenProfile || resolved.comments());
    }

    static RequestSpec parseRequest(JSONObject payload) {
        if (payload == null) return null;
        JSONObject vars = payload.optJSONObject("variables");
        if (vars == null) return null;
        JSONArray filters = vars.optJSONArray("filters");
        JSONArray options = vars.optJSONArray("options");
        if (filters == null || options == null) return null;
        String author = null;
        boolean otherScope = false;
        for (int i = 0; i < filters.length(); i++) {
            JSONObject f = filters.optJSONObject(i);
            if (f == null) continue;
            String key = f.optString("key", "");
            String value = filterValue(f);
            if ("author_names".equalsIgnoreCase(key) && !value.isEmpty()) {
                author = normalizeAuthor(value);
            } else if (("subreddit_names".equalsIgnoreCase(key) || "multireddit_label".equalsIgnoreCase(key))
                    && !value.isEmpty()) {
                otherScope = true;
            }
        }
        if (author == null || !author.matches("[a-zA-Z0-9_-]{2,30}")) return null;
        String pane = "";
        String after = null;
        for (int i = 0; i < options.length(); i++) {
            JSONObject opt = options.optJSONObject(i);
            if (opt == null) continue;
            String key = opt.optString("key", "");
            String value = opt.isNull("value") ? null : opt.optString("value", null);
            if ("pane".equalsIgnoreCase(key) && value != null) pane = value.trim();
            else if ("after".equalsIgnoreCase(key) && value != null && !value.isEmpty()) after = value;
        }
        String rawQuery = vars.isNull("query") ? "" : vars.optString("query", "");
        String queryId = vars.isNull("queryId") ? "" : vars.optString("queryId", "");
        return new RequestSpec(author, pane, rawQuery, after, queryId, otherScope, payload);
    }

    private static String filterValue(JSONObject filter) {
        if (filter == null || filter.isNull("value")) return "";
        Object val = filter.opt("value");
        if (val instanceof JSONArray) {
            JSONArray arr = (JSONArray) val;
            return arr.length() == 1 ? arr.optString(0, "").trim() : "";
        }
        return String.valueOf(val).trim();
    }

    static String normalizeAuthor(String raw) {
        if (raw == null) return "";
        String value = raw.trim();
        if (value.startsWith("u_") || value.startsWith("U_")) return value.substring(2);
        if (value.startsWith("u/") || value.startsWith("U/")) return value.substring(2);
        if (value.startsWith("/u/") || value.startsWith("/U/")) return value.substring(3);
        if (value.regionMatches(true, 0, "/user/", 0, 6)) return value.substring(6).replaceAll("/+$", "");
        if (value.regionMatches(true, 0, "user/", 0, 5)) return value.substring(5).replaceAll("/+$", "");
        return value;
    }

    /** Builds a cloned DynamicSearch payload with author_names removed and author:"<name>" prepended to query. */
    static JSONObject buildUnscopedPayload(RequestSpec spec, String realAfter) throws JSONException {
        JSONObject copy = new JSONObject(spec.payload.toString());
        JSONObject vars = copy.getJSONObject("variables");
        vars.put("query", unscopedQuery(spec.author, spec.rawQuery));
        JSONArray oldFilters = vars.getJSONArray("filters");
        JSONArray newFilters = new JSONArray();
        for (int i = 0; i < oldFilters.length(); i++) {
            JSONObject f = oldFilters.optJSONObject(i);
            if (f == null) continue;
            if ("author_names".equalsIgnoreCase(f.optString("key", ""))) continue;
            newFilters.put(f);
        }
        vars.put("filters", newFilters);
        JSONArray oldOptions = vars.getJSONArray("options");
        JSONArray newOptions = new JSONArray();
        boolean replacedAfter = false;
        boolean replacedPane = false;
        for (int i = 0; i < oldOptions.length(); i++) {
            JSONObject opt = oldOptions.optJSONObject(i);
            if (opt == null) continue;
            String key = opt.optString("key", "");
            if ("after".equalsIgnoreCase(key)) {
                replacedAfter = true;
                if (realAfter != null && !realAfter.isEmpty()) {
                    newOptions.put(new JSONObject().put("key", key).put("value", realAfter));
                }
                continue;
            }
            if ("pane".equalsIgnoreCase(key) && spec.supportedPane()) {
                replacedPane = true;
                newOptions.put(new JSONObject().put("key", key).put("value", spec.pane.toLowerCase(Locale.ROOT)));
                continue;
            }
            newOptions.put(opt);
        }
        if (!replacedPane && spec.supportedPane()) {
            newOptions.put(new JSONObject().put("key", "pane").put("value", spec.pane.toLowerCase(Locale.ROOT)));
        }
        if (!replacedAfter && realAfter != null && !realAfter.isEmpty()) {
            newOptions.put(new JSONObject().put("key", "after").put("value", realAfter));
        }
        vars.put("options", newOptions);
        return copy;
    }

    static String unscopedQuery(String author, String rawQuery) {
        String trimmed = rawQuery == null ? "" : rawQuery.trim();
        String prefix = "author:\"" + author + "\"";
        if (trimmed.isEmpty()) return prefix;
        if (trimmed.contains(" OR ")) return prefix + " (" + trimmed + ")";
        return prefix + " " + trimmed;
    }

    static synchronized void saveShell(Archive owner, RequestSpec spec, JSONObject scopedReply) {
        if (shellOwner != owner) {
            SHELLS.clear();
            shellOwner = owner;
        }
        try {
            JSONObject layout = componentsOf(scopedReply);
            if (layout == null) return;
            JSONObject shell = new JSONObject();
            if (layout.has("appliedState")) shell.put("appliedState", new JSONObject(layout.getJSONObject("appliedState").toString()));
            if (layout.has("top") && !layout.isNull("top")) shell.put("top", new JSONObject(layout.getJSONObject("top").toString()));
            if (layout.has("telemetry")) shell.put("telemetry", new JSONObject(layout.getJSONObject("telemetry").toString()));
            SHELLS.put(spec.shellKey(), shell);
        } catch (JSONException ignored) {
            // Best-effort shell cache for page 2+.
        }
    }

    static synchronized JSONObject loadShell(Archive owner, RequestSpec spec) {
        if (shellOwner != owner) {
            SHELLS.clear();
            shellOwner = owner;
            return null;
        }
        JSONObject stored = SHELLS.get(spec.shellKey());
        if (stored == null) return null;
        try {
            return new JSONObject(stored.toString());
        } catch (JSONException ignored) {
            return null;
        }
    }

    /**
     * Splices filtered unscoped DynamicSearch results into the original Page-1 scoped reply, keeping the
     * scoped appliedState, top bar, telemetry, SearchScopeSwitcher and SearchSpellCorrectionApplied intact.
     * Returns true if the unscoped reply was valid and applied (even when it held 0 matching items, unless
     * {@code requireMatches}: then an empty replay leaves the scoped reply and its native empty state untouched).
     */
    static boolean spliceIntoScoped(JSONObject scopedReply, JSONObject unscopedReply, RequestSpec spec,
                                    Set<String> seenOut, Set<String> hiddenOut) throws JSONException {
        return spliceIntoScoped(scopedReply, unscopedReply, spec, seenOut, hiddenOut, false);
    }

    static boolean spliceIntoScoped(JSONObject scopedReply, JSONObject unscopedReply, RequestSpec spec,
                                    Set<String> seenOut, Set<String> hiddenOut, boolean requireMatches)
            throws JSONException {
        JSONObject scopedLayout = componentsOf(scopedReply);
        JSONObject unscopedLayout = componentsOf(unscopedReply);
        if (scopedLayout == null || unscopedLayout == null) return false;
        JSONObject scopedMain = scopedLayout.optJSONObject("main");
        JSONObject unscopedMain = unscopedLayout.optJSONObject("main");
        if (scopedMain == null || unscopedMain == null) return false;

        boolean comments = spec.comments();
        boolean media = spec.media();
        JSONObject scopedPageInfo = scopedMain.optJSONObject("pageInfo");
        boolean scopedHasMore = scopedPageInfo != null && scopedPageInfo.optBoolean("hasNextPage", false);
        Set<String> scopedIds = collectIds(scopedMain.optJSONArray("edges"), comments);

        JSONArray filteredEdges = filterResultEdges(unscopedMain.optJSONArray("edges"), spec.author, comments, media,
                seenOut, scopedHasMore ? null : scopedIds, hiddenOut);
        if (filteredEdges.length() == 0 && (requireMatches || !scopedIds.isEmpty())) return false;
        JSONArray preserved = new JSONArray();
        JSONArray scopedEdges = scopedMain.optJSONArray("edges");
        boolean keptEmpty = false;
        if (scopedEdges != null) {
            for (int i = 0; i < scopedEdges.length(); i++) {
                JSONObject edge = scopedEdges.optJSONObject(i);
                JSONObject node = edge == null ? null : edge.optJSONObject("node");
                String type = node == null ? "" : node.optString("__typename", "");
                if ("SearchScopeSwitcher".equals(type) || "SearchSpellCorrectionApplied".equals(type)) {
                    preserved.put(edge);
                } else if (filteredEdges.length() == 0 && !keptEmpty && "SearchErrorMessage".equals(type)) {
                    preserved.put(edge);
                    keptEmpty = true;
                }
            }
        }
        for (int i = 0; i < filteredEdges.length(); i++) preserved.put(filteredEdges.get(i));
        if (filteredEdges.length() == 0 && !keptEmpty && scopedLayout.has("telemetry")) {
            preserved.put(SearchRows.empty(scopedLayout.getJSONObject("telemetry")));
        }
        scopedMain.put("edges", preserved);
        applyPageInfo(scopedMain, unscopedMain.optJSONObject("pageInfo"), false, filteredEdges.length() > 0, spec.pane);
        return true;
    }

    /**
     * Ensures a terminal first page with zero result rows shows Reddit's native empty state exactly once
     * (even when {@code SearchScopeSwitcher} is present), and never leaves an empty state beside real hits
     * or on continuation pages.
     */
    static boolean ensureEmptyState(JSONObject reply) throws JSONException {
        return ensureEmptyState(reply, true);
    }

    static boolean ensureEmptyState(JSONObject reply, boolean first) throws JSONException {
        JSONObject layout = componentsOf(reply);
        JSONObject main = layout == null ? null : layout.optJSONObject("main");
        JSONArray edges = main == null ? null : main.optJSONArray("edges");
        if (edges == null) return false;
        JSONObject pageInfo = main.optJSONObject("pageInfo");
        boolean paged = !first || pageInfo != null && (pageInfo.optBoolean("hasNextPage", false)
                || pageInfo.optBoolean("hasPreviousPage", false));
        boolean hasResults = false;
        int emptyCount = 0;
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            JSONObject node = edge == null ? null : edge.optJSONObject("node");
            if (node == null) continue;
            String type = node.optString("__typename", "");
            if ("SearchListComponent".equals(type) || "SearchGridComponent".equals(type)) {
                JSONArray children = node.optJSONArray("children");
                if (children != null && children.length() > 0) hasResults = true;
            } else if ("SearchErrorMessage".equals(type)) {
                emptyCount++;
            }
        }
        if (hasResults || paged) {
            if (emptyCount == 0) return false;
            JSONArray cleaned = new JSONArray();
            for (int i = 0; i < edges.length(); i++) {
                JSONObject edge = edges.optJSONObject(i);
                JSONObject node = edge == null ? null : edge.optJSONObject("node");
                if (node != null && "SearchErrorMessage".equals(node.optString("__typename", ""))) continue;
                cleaned.put(edge);
            }
            main.put("edges", cleaned);
            return true;
        }
        if (emptyCount == 1) return false;
        if (emptyCount > 1) {
            JSONArray deduped = new JSONArray();
            boolean kept = false;
            for (int i = 0; i < edges.length(); i++) {
                JSONObject edge = edges.optJSONObject(i);
                JSONObject node = edge == null ? null : edge.optJSONObject("node");
                if (node != null && "SearchErrorMessage".equals(node.optString("__typename", ""))) {
                    if (kept) continue;
                    kept = true;
                }
                deduped.put(edge);
            }
            main.put("edges", deduped);
            return true;
        }
        JSONObject telemetry = layout.optJSONObject("telemetry");
        if (telemetry == null || telemetry.optJSONObject("trackingContext") == null) return false;
        edges.put(SearchRows.empty(telemetry));
        return true;
    }

    /**
     * Rewrites a Page-2+ unscoped DynamicSearch reply in place so it preserves the scoped profile shell,
     * filters children to the exact author, and prefixes any next cursor with {@link #CURSOR_PREFIX}.
     */
    static boolean rewriteContinuation(JSONObject unscopedReply, JSONObject shell, RequestSpec spec,
                                       Set<String> seenOut) throws JSONException {
        JSONObject layout = componentsOf(unscopedReply);
        if (layout == null) return false;
        JSONObject main = layout.optJSONObject("main");
        if (main == null) return false;

        if (shell != null) {
            if (shell.has("appliedState")) layout.put("appliedState", shell.getJSONObject("appliedState"));
            if (shell.has("top")) layout.put("top", shell.getJSONObject("top"));
            if (shell.has("telemetry")) layout.put("telemetry", shell.getJSONObject("telemetry"));
        } else {
            restoreScopeMetadata(layout, spec);
        }

        JSONArray filteredEdges = filterResultEdges(main.optJSONArray("edges"), spec.author, spec.comments(),
                spec.media(), seenOut, null, null);
        main.put("edges", filteredEdges);
        applyPageInfo(main, main.optJSONObject("pageInfo"), true, filteredEdges.length() > 0, spec.pane);
        return true;
    }

    /** Returns a safe empty terminal reply when a tbx_ds: continuation arrives after recovery was disabled. */
    static JSONObject emptyTerminal(JSONObject shell, RequestSpec spec) throws JSONException {
        JSONObject layout = new JSONObject().put("__typename", "SearchResultsMainLayout");
        if (shell != null) {
            if (shell.has("appliedState")) layout.put("appliedState", shell.getJSONObject("appliedState"));
            if (shell.has("top")) layout.put("top", shell.getJSONObject("top"));
            if (shell.has("telemetry")) layout.put("telemetry", shell.getJSONObject("telemetry"));
        } else {
            JSONObject scope = new JSONObject().put("__typename", "SearchScope").put("path", "/user/" + spec.author);
            layout.put("appliedState", new JSONObject().put("__typename", "SearchAppliedState")
                    .put("pane", spec.pane).put("query", spec.rawQuery == null ? "" : spec.rawQuery));
            layout.put("telemetry", new JSONObject().put("trackingContext", new JSONObject()
                    .put("search", new JSONObject().put("scope", scope).put("queryID", spec.queryId))));
        }
        JSONObject main = new JSONObject()
                .put("edges", new JSONArray())
                .put("pageInfo", new JSONObject()
                        .put("hasNextPage", false)
                        .put("hasPreviousPage", true)
                        .put("endCursor", JSONObject.NULL));
        layout.put("main", main);
        return new JSONObject().put("data", new JSONObject()
                .put("search", new JSONObject()
                        .put("dynamic", new JSONObject().put("components", layout))));
    }

    /** The raw Reddit cursor of an unscoped reply, before any rewrite, or null when it is the last page. */
    static String sourceNextCursor(JSONObject reply) {
        JSONObject layout = componentsOf(reply);
        JSONObject main = layout == null ? null : layout.optJSONObject("main");
        JSONObject pageInfo = main == null ? null : main.optJSONObject("pageInfo");
        if (pageInfo == null || !pageInfo.optBoolean("hasNextPage", false) || pageInfo.isNull("endCursor")) return null;
        String cursor = pageInfo.optString("endCursor", "");
        return cursor.isEmpty() || cursor.startsWith(CURSOR_PREFIX) ? null : cursor;
    }

    static boolean hasNextPage(JSONObject reply) {
        JSONObject layout = componentsOf(reply);
        JSONObject main = layout == null ? null : layout.optJSONObject("main");
        JSONObject pageInfo = main == null ? null : main.optJSONObject("pageInfo");
        return pageInfo != null && pageInfo.optBoolean("hasNextPage", false);
    }

    static JSONObject componentsOf(JSONObject reply) {
        if (reply == null || reply.has("errors")) return null;
        JSONObject data = reply.optJSONObject("data");
        JSONObject search = data == null ? null : data.optJSONObject("search");
        JSONObject dynamic = search == null ? null : search.optJSONObject("dynamic");
        JSONObject layout = dynamic == null ? null : dynamic.optJSONObject("components");
        if (layout == null || !"SearchResultsMainLayout".equals(layout.optString("__typename", ""))) return null;
        return layout;
    }

    private static void restoreScopeMetadata(JSONObject layout, RequestSpec spec) throws JSONException {
        JSONObject state = layout.optJSONObject("appliedState");
        if (state != null) state.put("query", spec.rawQuery == null ? "" : spec.rawQuery);
        JSONObject telemetry = layout.optJSONObject("telemetry");
        JSONObject tracking = telemetry == null ? null : telemetry.optJSONObject("trackingContext");
        JSONObject search = tracking == null ? null : tracking.optJSONObject("search");
        if (search != null) {
            JSONObject scope = search.optJSONObject("scope");
            if (scope == null) {
                scope = new JSONObject().put("__typename", "SearchScope");
                search.put("scope", scope);
            }
            scope.put("path", "/user/" + spec.author);
        }
    }

    private static void applyPageInfo(JSONObject targetMain, JSONObject sourcePageInfo, boolean hasPrevious,
                                      boolean hasItems, String pane) throws JSONException {
        JSONObject pageInfo = targetMain.optJSONObject("pageInfo");
        if (pageInfo == null) {
            pageInfo = new JSONObject();
            targetMain.put("pageInfo", pageInfo);
        }
        boolean next = hasItems && sourcePageInfo != null && sourcePageInfo.optBoolean("hasNextPage", false);
        String endCursor = sourcePageInfo == null || sourcePageInfo.isNull("endCursor")
                ? "" : sourcePageInfo.optString("endCursor", "");
        if (next && !endCursor.isEmpty()) {
            String prefix = CURSOR_PREFIX + (pane == null ? "" : pane.toLowerCase(Locale.ROOT) + ":");
            String prefixed = endCursor.startsWith(CURSOR_PREFIX) ? endCursor : prefix + endCursor;
            pageInfo.put("hasNextPage", true).put("hasPreviousPage", hasPrevious).put("endCursor", prefixed);
        } else {
            pageInfo.put("hasNextPage", false).put("hasPreviousPage", hasPrevious).put("endCursor", JSONObject.NULL);
        }
    }

    private static Set<String> collectIds(JSONArray edges, boolean comments) {
        Set<String> ids = new java.util.HashSet<>();
        if (edges == null) return ids;
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            JSONObject node = edge == null ? null : edge.optJSONObject("node");
            JSONArray children = node == null ? null : node.optJSONArray("children");
            if (children == null) continue;
            for (int j = 0; j < children.length(); j++) {
                JSONObject child = children.optJSONObject(j);
                JSONObject entity = child == null ? null : child.optJSONObject(comments ? "comment" : "post");
                String id = entity == null ? "" : entity.optString("id", "");
                if (!id.isEmpty()) ids.add(id);
            }
        }
        return ids;
    }

    private static JSONArray filterResultEdges(JSONArray edges, String author, boolean comments, boolean media,
                                               Set<String> seenOut, Set<String> scopedVisible,
                                               Set<String> hiddenOut) throws JSONException {
        JSONArray kept = new JSONArray();
        if (edges == null) return kept;
        String containerType = media ? "SearchGridComponent" : "SearchListComponent";
        String expectedChild = comments ? "SearchComment" : media ? "SearchMediaPost" : "SearchPost";
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            JSONObject node = edge == null ? null : edge.optJSONObject("node");
            if (node == null || !containerType.equals(node.optString("__typename", ""))) continue;
            if (!media) {
                JSONObject pres = node.optJSONObject("presentation");
                String presType = pres == null ? "" : pres.optString("__typename", "");
                if (!presType.isEmpty() && !"SearchListComponentDefaultPresentation".equals(presType)) continue;
            }
            JSONArray children = node.optJSONArray("children");
            if (children == null || children.length() == 0) continue;
            JSONArray matching = new JSONArray();
            for (int j = 0; j < children.length(); j++) {
                JSONObject child = children.optJSONObject(j);
                if (child == null || !expectedChild.equals(child.optString("__typename", ""))) continue;
                JSONObject entity = child.optJSONObject(comments ? "comment" : "post");
                if (entity == null || !matchesAuthor(entity, author)) continue;
                String id = entity.optString("id", "");
                if (id.isEmpty()) continue;
                if (seenOut != null && !seenOut.add(id)) continue;
                if (hiddenOut != null && scopedVisible != null && !scopedVisible.contains(id)) hiddenOut.add(id);
                matching.put(child);
            }
            if (matching.length() == 0) continue;
            JSONObject clonedEdge = new JSONObject(edge.toString());
            clonedEdge.getJSONObject("node").put("children", matching);
            kept.put(clonedEdge);
        }
        return kept;
    }

    private static boolean matchesAuthor(JSONObject entity, String expectedAuthor) {
        JSONObject authorInfo = entity.optJSONObject("authorInfo");
        if (authorInfo == null) return false;
        String name = authorInfo.optString("name", "");
        return !name.isEmpty() && expectedAuthor.equalsIgnoreCase(name);
    }
}
