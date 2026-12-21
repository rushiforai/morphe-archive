package app.tweakbox.extension.reddit;

import okhttp3.Interceptor;
import okhttp3.Request;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Live Search fragments for private lists. Signed URLs never enter the on-disk index. */
final class PersonalCards {
    private static final int MAX = 100;
    private static final long TTL = 180000L;
    private static volatile PersonalCards active = new PersonalCards();
    private final Map<String, JSONObject> values = new LinkedHashMap<>();
    private long expires;

    static void reset() { active = new PersonalCards(); }

    /** Cached live post fragment from this session (e.g., recently rendered Saved results), or null. */
    static JSONObject cached(String owner, String id) {
        if (owner == null || id == null || !owner.equals(PersonalLists.owner())) return null;
        return active.peek(id);
    }

    private JSONObject peek(String id) {
        // A screen attach runs on the UI thread. Never wait for an in-flight GraphQL batch.
        synchronized (values) {
            return peekLocked(id);
        }
    }

    private JSONObject peekLocked(String id) {
        if (this != active || values.isEmpty()) return null;
        if (expires <= android.os.SystemClock.elapsedRealtime()) { values.clear(); return null; }
        return values.get(id);
    }

    static Map<String, JSONObject> load(Interceptor.Chain chain, Request request, String owner,
                                        List<ListRecord> rows, int limit) throws JSONException {
        Set<String> posts = new LinkedHashSet<>(), comments = new LinkedHashSet<>();
        for (int i = 0; i < Math.min(rows.size(), limit); i++) {
            ListRecord row = rows.get(i);
            if (row.meta().optBoolean("tbx_archived")) continue;
            posts.add(row.post);
            if (!row.id.equals(row.post)) comments.add(row.id);
        }
        PersonalCards cache = active;
        Map<String, JSONObject> result = cache.fetch(chain, request, owner, posts, false);
        result.putAll(cache.fetch(chain, request, owner, comments, true));
        return result;
    }

    static void recent(Interceptor.Chain chain, Request request, String owner) throws JSONException {
        long revision = PersonalLists.historyRevision();
        Set<String> pending = PersonalLists.pending(owner);
        Map<String, JSONObject> details = active.fetch(chain, request, owner, pending, false);
        for (String id : pending) {
            ListRecord record = ListRecord.history(details.get(id));
            if (record != null) PersonalLists.detail(owner, id, record, revision);
        }
    }

    private synchronized Map<String, JSONObject> fetch(Interceptor.Chain chain, Request request, String owner,
                                                       Set<String> ids, boolean comments) throws JSONException {
        Map<String, JSONObject> result = new LinkedHashMap<>();
        if (ids.isEmpty() || this != active || !owner.equals(PersonalLists.owner())) return result;
        JSONArray missing = new JSONArray();
        synchronized (values) {
            long now = android.os.SystemClock.elapsedRealtime();
            if (expires <= now) { values.clear(); expires = now + TTL; }
            for (String id : ids) {
                JSONObject value = values.get(id);
                if (value != null) result.put(id, value);
                else missing.put(id);
            }
        }
        if (missing.length() == 0) return result;
        JSONObject vars = new JSONObject().put("ids", missing);
        if (comments) vars.put("includePremiumAvatarTreatment", false).put("commentAnnotationTypes", new JSONArray());
        try {
            JSONObject data = SavedPages.query(chain, request, comments ? "LiveCommentsByIds" : "PostsByIds",
                    comments ? ProfileSearch.personalCommentsQuery() : ProfileSearch.personalPostsQuery(), vars);
            if (data == null || this != active || !owner.equals(PersonalLists.owner())) return result;
            JSONArray nodes = data.optJSONArray(comments ? "commentsByIds" : "postsInfoByIds");
            index(nodes, ids, result);
            synchronized (values) {
                values.putAll(result);
                while (values.size() > MAX) values.remove(values.keySet().iterator().next());
            }
        } catch (IOException offline) {
            // Local rows remain useful offline. Do not cache failed requests.
        }
        return result;
    }

    static void index(JSONArray nodes, Set<String> ids, Map<String, JSONObject> result) {
        for (int i = 0; nodes != null && i < nodes.length(); i++) {
            JSONObject node = nodes.optJSONObject(i);
            if (node == null) continue;
            String id = node.optString("id", "");
            if (ids.contains(id)) result.put(id, node);
        }
    }

    static JSONObject child(ListRecord row, JSONObject telemetry, boolean saved, Map<String, JSONObject> fragments,
                            boolean adult) throws JSONException {
        JSONObject post = fragments.get(row.post);
        JSONObject comment = row.id.equals(row.post) ? null : fragments.get(row.id);
        if (post != null && (!ThreadRecovery.allowed(post) || post.optBoolean("isNsfw") && !adult
                || post.optBoolean("isRemoved") || post.optJSONObject("subreddit") == null)) return null;
        if (comment != null && (!ThreadRecovery.allowed(comment) || comment.optBoolean("isRemoved"))) return null;
        if (post == null || post.isNull("postTitle") || post.optJSONObject("subreddit").isNull("id"))
            return PersonalSearch.child(row, telemetry, saved);
        JSONObject record = new JSONObject().put("public_post", post);
        if (!row.post.equals(row.id)) {
            JSONObject parent = new JSONObject(post.toString()).put("title", post.getString("postTitle"));
            JSONObject value;
            if (comment != null && !comment.isNull("content")) {
                value = new JSONObject(comment.toString());
                JSONObject user = value.optJSONObject("authorInfo");
                if (user == null) user = new JSONObject();
                JSONObject icon = user.optJSONObject("iconSmall");
                String avatar = icon == null ? null : icon.optString("url", null);
                JSONObject author = new JSONObject().put("author", user.optString("name", row.author))
                        .put("author_fullname", user.optString("id", ""));
                value.put("authorInfo", SearchRows.searchPerson(author, name -> avatar));
            } else {
                JSONObject fallback = PersonalSearch.child(row, telemetry, saved);
                if (fallback == null) return null;
                value = fallback.getJSONObject("comment");
            }
            value.put("postInfo", parent).put("parent", new JSONObject().put("id", row.post)).put("isSaved", saved);
            record.put("post_info", parent).put("public_comment", value);
        }
        ActivityIndex.Item item = new ActivityIndex.Item(row.id, row.post.substring(3), row.title, row.community,
                row.created, ActivityIndex.Source.NATIVE, false);
        return SearchRows.child(item, record, null, telemetry, true);
    }
}
