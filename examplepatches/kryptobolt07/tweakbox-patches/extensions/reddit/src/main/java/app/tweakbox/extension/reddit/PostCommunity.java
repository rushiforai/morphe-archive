package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * The community of a post whose signed-in reply is only {@code null}. Reddit answers this way inside a withheld
 * community and gives the reason on the community, so the reason is asked there before a public reply is used.
 */
final class PostCommunity {
    static final String OPERATION = "GetUnavailableSubredditReason";

    final String id;
    final String name;

    private PostCommunity(String id, String name) {
        this.id = id;
        this.name = name;
    }

    /** The requested post in a public reply, or null when that view does not have it either. */
    static JSONObject post(String json, String postId) {
        try {
            JSONObject root = new JSONObject(json);
            JSONArray errors = root.optJSONArray("errors");
            if (errors != null && errors.length() > 0) return null;
            JSONObject data = root.getJSONObject("data");
            JSONArray listed = data.optJSONArray("postsInfoByIds");
            JSONObject post = listed == null ? data.optJSONObject("postInfoById")
                    : listed.length() == 1 ? listed.optJSONObject(0) : null;
            return post == null || "UnavailablePost".equals(post.optString("__typename"))
                    || !SignedOutScope.normalize(postId).equals(SignedOutScope.normalize(post.optString("id")))
                    ? null : post;
        } catch (JSONException invalid) {
            return null;
        }
    }

    /** Null when this operation does not ask for the community's name. Another reply then decides. */
    static PostCommunity of(JSONObject post) {
        JSONObject subreddit = post.optJSONObject("subreddit");
        if (subreddit == null) return null;
        String id = subreddit.optString("id"), name = subreddit.optString("name");
        return id.startsWith("t5_") && name.matches("[A-Za-z0-9_]{2,21}") ? new PostCommunity(id, name) : null;
    }

    /** True only for the reasons a withheld post may be replaced for, given for this same community. */
    boolean eligible(String json) {
        JSONObject header = CommunityRoute.header(json);
        return CommunityRoute.eligible(header) && id.equals(header.optString("id"));
    }

    /** Reddit's own persisted lookup, as its Post Detail sends it after such a reply. */
    String request(String queryId) throws JSONException {
        return new JSONObject()
                .put("operationName", OPERATION)
                .put("variables", new JSONObject().put("subredditName", name).put("includeUnavailableMessage", false))
                .put("extensions", new JSONObject().put("persistedQuery",
                        new JSONObject().put("version", 1).put("sha256Hash", queryId)))
                .toString();
    }
}
