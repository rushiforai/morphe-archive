package app.tweakbox.extension.reddit;

import okhttp3.Interceptor;
import okhttp3.Request;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** On-demand GraphQL paging for Hidden, Upvoted, and Downvoted post lists. Never retain headers. */
final class PersonalListPages {
    private static final Map<String, PersonalListPages> PAGES = new HashMap<>();
    private final String key;
    private String next = "";
    private int count;

    private PersonalListPages(String key) {
        this.key = key;
    }

    static synchronized PersonalListPages current(String key) {
        PersonalListPages existing = PAGES.get(key);
        if (existing != null) return existing;
        PersonalListPages created = new PersonalListPages(key);
        PAGES.put(key, created);
        return created;
    }

    static synchronized void reset() {
        PAGES.clear();
    }

    static synchronized void reset(String key) {
        PAGES.remove(key);
    }

    private static synchronized boolean isCurrent(String key, PersonalListPages instance) {
        return PAGES.get(key) == instance;
    }

    static String listForOperation(String op) {
        if ("HiddenPosts".equals(op)) return PersonalLists.HIDDEN;
        if ("UpvotedPosts".equals(op)) return PersonalLists.UPVOTED;
        if ("DownvotedPosts".equals(op)) return PersonalLists.DOWNVOTED;
        return null;
    }

    static String operationName(String listKey) {
        if (PersonalLists.HIDDEN.equals(listKey)) return "HiddenPosts";
        if (PersonalLists.UPVOTED.equals(listKey)) return "UpvotedPosts";
        if (PersonalLists.DOWNVOTED.equals(listKey)) return "DownvotedPosts";
        return null;
    }

    static String connectionName(String listKey) {
        if (PersonalLists.HIDDEN.equals(listKey)) return "hiddenPosts";
        if (PersonalLists.UPVOTED.equals(listKey)) return "upvotedPosts";
        if (PersonalLists.DOWNVOTED.equals(listKey)) return "downvotedPosts";
        return null;
    }

    static String queryId(String listKey) {
        if (PersonalLists.HIDDEN.equals(listKey)) return ProfileSearch.hiddenPostsQuery();
        if (PersonalLists.UPVOTED.equals(listKey)) return ProfileSearch.upvotedPostsQuery();
        if (PersonalLists.DOWNVOTED.equals(listKey)) return ProfileSearch.downvotedPostsQuery();
        return null;
    }

    static JSONObject connectionOf(JSONObject data, String listKey) {
        String name = connectionName(listKey);
        if (data == null || name == null) return null;
        JSONObject identity = data.optJSONObject("identity");
        return identity == null ? null : identity.optJSONObject(name);
    }

    static List<ListRecord> parseEdges(JSONObject connection) {
        JSONArray edges = connection == null ? null : connection.optJSONArray("edges");
        List<ListRecord> rows = new ArrayList<>();
        for (int i = 0; edges != null && i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            ListRecord row = edge == null ? null : ListRecord.history(edge.optJSONObject("node"));
            if (row != null) rows.add(row);
        }
        return rows;
    }

    synchronized boolean fresh() {
        return "".equals(next);
    }

    synchronized String nextCursor() {
        return next;
    }

    synchronized int observedCount() {
        return count;
    }

    synchronized void observe(String owner, String after, JSONObject connection, int rowCount) {
        if (owner == null || connection == null || !isCurrent(key, this)
                || !owner.equals(PersonalLists.owner())
                || !PersonalListOptions.active(owner, key)) return;
        applyObservation(after, connection, rowCount);
    }

    synchronized boolean applyObservation(String after, JSONObject connection, int rowCount) {
        if (connection == null) return false;
        String normalizedAfter = after == null ? "" : after;
        if (next == null || !next.equals(normalizedAfter)) return false;
        count += Math.max(0, rowCount);
        next = SavedPages.cursor(connection, next);
        return true;
    }

    synchronized boolean advance(Interceptor.Chain chain, Request request, String owner) throws Exception {
        final boolean indexed = PersonalListOptions.indexed(owner, key);
        final int limit = indexed ? PersonalListOptions.limit(owner, key) : 0;
        if (next == null || limit > 0 && count >= limit) return false;
        if (!isCurrent(key, this) || !owner.equals(PersonalLists.owner())
                || !PersonalListOptions.active(owner, key)) return false;
        String op = operationName(key);
        String queryId = queryId(key);
        if (op == null || queryId == null || queryId.isEmpty()) return false;
        JSONObject vars = new JSONObject().put("pageSize", 25);
        if (!next.isEmpty()) vars.put("after", next);
        JSONObject data = SavedPages.query(chain, request, op, queryId, vars);
        // Unanswered is not empty: search shows its retry instead of "no results".
        if (data == null) throw new java.io.IOException("List page unavailable");
        JSONObject connection = connectionOf(data, key);
        if (connection == null || connection.optJSONArray("edges") == null) return false;
        List<ListRecord> rows = parseEdges(connection);
        if (!isCurrent(key, this) || !owner.equals(PersonalLists.owner())
                || !PersonalListOptions.active(owner, key)) return false;
        if (indexed && PersonalListOptions.indexed(owner, key)) {
            PersonalLists.store(owner, key, rows, !next.isEmpty());
        } else {
            PersonalSessionStore.store(owner, key, rows, !next.isEmpty());
        }
        count += rows.size();
        next = SavedPages.cursor(connection, next);
        return next != null && (limit == 0 || count < limit);
    }
}
