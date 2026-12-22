package app.tweakbox.extension.reddit;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.function.Function;

/**
 * Narrows Reddit's own replies for the profile Saved, Hidden, Upvoted and Downvoted tabs to their Feed options
 * filters. Reddit's feed, paging and cards stay native; filtered pages are topped up from later pages.
 */
public final class ListFilters {
    private static final int PAGE_BUDGET = 6;
    private static final int WANTED_ROWS = 10;
    static final String SAVED_POSTS = "SavedPostsFeedSdui", SAVED_COMMENTS = "SavedComments";

    private ListFilters() {}

    /** The list a pinned sort stands for, or null for any other sort. */
    static String listForSort(String sortName) {
        if ("HIDDEN".equals(sortName)) return PersonalLists.HIDDEN;
        if ("UPVOTED".equals(sortName)) return PersonalLists.UPVOTED;
        if ("DOWNVOTED".equals(sortName)) return PersonalLists.DOWNVOTED;
        return null;
    }

    static String listFor(String op) {
        if (SAVED_POSTS.equals(op) || SAVED_COMMENTS.equals(op)) return PersonalLists.SAVED;
        return PersonalListPages.listForOperation(op);
    }

    /** True when a reply to {@code op} should pass through {@link #narrow}, so its names reach the pickers. */
    static boolean wants(String op) {
        return listFor(op) != null && FilterPills.enabled() && PersonalLists.owner() != null;
    }

    /** Pure: the edges that match, and always an edge that cannot be read. Every row is shown to the pickers. */
    static JSONArray keep(JSONArray edges, ActivityFilters.State state, boolean comments,
                          Function<JSONObject, ListRecord> reader) {
        JSONArray kept = new JSONArray();
        for (int i = 0; edges != null && i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            ListRecord row = edge == null ? null : reader.apply(edge.optJSONObject("node"));
            if (row == null || ActivityMatching.matchesList(state, row, comments)) kept.put(edge);
        }
        return kept;
    }

    static JSONObject connection(JSONObject data, String op, String list) {
        if (data == null) return null;
        if (SAVED_POSTS.equals(op)) {
            JSONObject parent = data.optJSONObject("savedV3");
            return parent == null ? null : parent.optJSONObject("elements");
        }
        if (SAVED_COMMENTS.equals(op)) {
            JSONObject parent = data.optJSONObject("identity");
            return parent == null ? null : parent.optJSONObject("savedComments");
        }
        return PersonalListPages.connectionOf(data, list);
    }

    /** Called from the interceptor for a list reply. Returns the narrowed reply body, or null to leave it alone. */
    static String narrow(Interceptor.Chain chain, Request request, String owner, String op, JSONObject vars,
                         Response response) {
        String list = listFor(op);
        if (list == null || !FilterPills.enabled() || owner == null || vars == null) return null;
        boolean comments = SAVED_COMMENTS.equals(op);
        ActivityFilters.State state = ActivityFilters.tabState(FilterPills.key(owner, list));
        try {
            JSONObject reply = RecoveryInterceptor.readJson(response);
            JSONObject connection = connection(reply == null ? null : reply.optJSONObject("data"), op, list);
            JSONArray edges = connection == null ? null : connection.optJSONArray("edges");
            if (edges == null) return null;
            Function<JSONObject, ListRecord> reader = PersonalLists.SAVED.equals(list)
                    ? node -> ListRecord.saved(node, comments) : ListRecord::history;
            JSONArray kept = keep(edges, state, comments, reader);
            if (!state.filtersItems()) return null;
            JSONObject page = connection;
            String id = queryId(op, list);
            for (int pages = 0; kept.length() < WANTED_ROWS && pages < PAGE_BUDGET && id != null; pages++) {
                String next = SavedPages.cursor(page, vars.optString("after", ""));
                if (next == null) break;
                JSONObject more = new JSONObject(vars.toString()).put("after", next);
                JSONObject moreConnection;
                try {
                    moreConnection = connection(SavedPages.query(chain, request, op, id, more), op, list);
                } catch (java.io.IOException unread) {
                    // Keep what matched so far. Reddit asks for this page itself next.
                    break;
                }
                JSONArray moreEdges = moreConnection == null ? null : moreConnection.optJSONArray("edges");
                if (moreEdges == null) break;
                JSONArray moreKept = keep(moreEdges, state, comments, reader);
                for (int i = 0; i < moreKept.length(); i++) kept.put(moreKept.get(i));
                page = moreConnection;
                vars = more;
            }
            connection.put("edges", kept);
            if (page != connection && page.optJSONObject("pageInfo") != null) {
                connection.put("pageInfo", page.getJSONObject("pageInfo"));
            }
            return reply.toString();
        } catch (java.io.IOException | JSONException | RuntimeException failed) {
            android.util.Log.w("TweakboxRecover", "List filter unavailable", failed);
            return null;
        }
    }

    private static String queryId(String op, String list) {
        try {
            String id = SAVED_POSTS.equals(op) ? ProfileSearch.savedPostsQuery()
                    : SAVED_COMMENTS.equals(op) ? ProfileSearch.savedCommentsQuery() : PersonalListPages.queryId(list);
            return id == null || id.isEmpty() ? null : id;
        } catch (RuntimeException unavailable) {
            return null;
        }
    }
}
