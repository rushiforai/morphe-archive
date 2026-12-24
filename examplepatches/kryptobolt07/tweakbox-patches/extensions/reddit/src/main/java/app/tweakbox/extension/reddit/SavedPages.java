package app.tweakbox.extension.reddit;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Read both of Reddit's private Saved connections with the active app request. Never retain headers. */
final class SavedPages {
    private static volatile SavedPages active = new SavedPages();
    private final String[] next = {"", ""};
    private final int[] count = {0, 0};

    static void reset() { active = new SavedPages(); }
    static SavedPages current() { return active; }

    static String cursor(JSONObject connection, String previous) {
        JSONObject info = connection.optJSONObject("pageInfo");
        if (info == null || !info.optBoolean("hasNextPage", true) || info.isNull("endCursor")) return null;
        String value = info.optString("endCursor");
        return value.isEmpty() || value.equals(previous) ? null : value;
    }

    synchronized boolean fresh() { return "".equals(next[0]) || "".equals(next[1]); }

    synchronized boolean fresh(PersonalFilters.Selection filter) {
        return filter.wants(false) && "".equals(next[0]) || filter.wants(true) && "".equals(next[1]);
    }

    synchronized String nextCursor(boolean comments) {
        return next[comments ? 1 : 0];
    }

    synchronized int observedCount(boolean comments) {
        return count[comments ? 1 : 0];
    }

    synchronized void observe(String owner, boolean comments, String after, JSONObject connection, int rowCount) {
        if (owner == null || connection == null || active != this
                || !owner.equals(PersonalLists.owner())
                || !PersonalListOptions.active(owner, PersonalLists.SAVED)) return;
        applyObservation(comments, after, connection, rowCount);
    }

    synchronized boolean applyObservation(boolean comments, String after, JSONObject connection, int rowCount) {
        if (connection == null) return false;
        int i = comments ? 1 : 0;
        String normalizedAfter = after == null ? "" : after;
        if (next[i] == null || !next[i].equals(normalizedAfter)) return false;
        count[i] += Math.max(0, rowCount);
        next[i] = cursor(connection, next[i]);
        return true;
    }

    static JSONObject query(Interceptor.Chain chain, Request request, String op, String id, JSONObject vars)
            throws java.io.IOException, org.json.JSONException {
        return query((AuthorIcons.Sender) chain::proceed, request, op, id, vars);
    }

    static JSONObject query(AuthorIcons.Sender chain, Request request, String op, String id, JSONObject vars)
            throws java.io.IOException, org.json.JSONException {
        JSONObject hash = new JSONObject().put("version", 1).put("sha256Hash", id);
        JSONObject body = new JSONObject().put("operationName", op).put("variables", vars)
                .put("extensions", new JSONObject().put("persistedQuery", hash));
        Request page = RecoveryInterceptor.jsonRequest(request, body.toString()).newBuilder()
                .header("X-Apollo-Operation-Name", op).header("X-Apollo-Operation-Id", id).build();
        try (Response response = chain.proceed(page)) {
            JSONObject reply = RecoveryInterceptor.readJson(response);
            return reply == null ? null : reply.optJSONObject("data");
        }
    }

    synchronized boolean advance(Interceptor.Chain chain, Request request, String owner, PersonalFilters.Selection filter) throws Exception {
        final boolean indexed = PersonalListOptions.indexed(owner, PersonalLists.SAVED);
        final int limit = indexed ? PersonalListOptions.limit(owner, PersonalLists.SAVED) : 0;
        boolean more = false;
        for (int i = 0; i < 2; i++) {
            if (!filter.wants(i == 1) || next[i] == null || limit > 0 && count[i] >= limit) continue;
            if (active != this || !owner.equals(PersonalLists.owner())
                    || !PersonalListOptions.active(owner, PersonalLists.SAVED)) return false;
            boolean comments = i == 1;
            String op = comments ? "SavedComments" : "SavedPostsFeedSdui";
            String id = comments ? ProfileSearch.savedCommentsQuery() : ProfileSearch.savedPostsQuery();
            JSONObject vars = new JSONObject();
            if (!next[i].isEmpty()) vars.put("after", next[i]);
            JSONObject data = query(chain, request, op, id, vars);
            // Unanswered is not empty: search shows its retry instead of "no results".
            if (data == null) throw new java.io.IOException("Saved page unavailable");
            JSONObject parent = data == null ? null : data.optJSONObject(comments ? "identity" : "savedV3");
            JSONObject connection = parent == null ? null : parent.optJSONObject(comments ? "savedComments" : "elements");
            JSONArray edges = connection == null ? null : connection.optJSONArray("edges");
            if (edges == null) continue;
            List<ListRecord> rows = new ArrayList<>();
            for (int n = 0; n < edges.length(); n++) {
                JSONObject edge = edges.optJSONObject(n);
                ListRecord row = edge == null ? null : ListRecord.saved(edge.optJSONObject("node"), comments);
                if (row != null) rows.add(row);
            }
            if (active != this || !owner.equals(PersonalLists.owner())
                    || !PersonalListOptions.active(owner, PersonalLists.SAVED)) return false;
            if (indexed && PersonalListOptions.indexed(owner, PersonalLists.SAVED)) {
                PersonalLists.store(owner, PersonalLists.SAVED, rows, !next[i].isEmpty());
            } else {
                PersonalSessionStore.store(owner, PersonalLists.SAVED, rows, !next[i].isEmpty());
            }
            count[i] += rows.size();
            next[i] = cursor(connection, next[i]);
            more |= next[i] != null && (limit == 0 || count[i] < limit);
        }
        return more;
    }
}
