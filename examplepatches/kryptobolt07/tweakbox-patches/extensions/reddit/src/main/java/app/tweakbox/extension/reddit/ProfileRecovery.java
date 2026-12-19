package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.Instant;

/**
 * Fills a profile's Comments tab from the archive when Reddit returns it empty, as it does for a profile that hides its
 * comments (ADR 0019). Reddit draws the archived comments with its own comment cards. Later pages use a cursor of ours:
 * the next page is filled locally without resending the first page to Reddit.
 */
final class ProfileRecovery {
    static final String COMMENTS = "SubmittedComments";
    /** Prefix of our own paging cursor. Reddit never sees it. */
    static final String CURSOR = "tbx-archive:";

    private ProfileRecovery() {}

    /** The username the request asks for, or null. */
    static String username(JSONObject variables) {
        if (variables == null) return null;
        for (String key : new String[]{"username", "userName", "name"}) {
            String value = variables.optString(key, "");
            if (variables.isNull(key)) continue;
            if (value.startsWith("u/")) value = value.substring(2);
            if (value.matches("[A-Za-z0-9_-]{2,30}")) return value;
        }
        return null;
    }

    static JSONObject node(JSONObject record, String marker) throws JSONException {
        String id = Archive.bare(record.optString("id", null), "t1_");
        String post = Archive.bare(record.optString("link_id", null), "t3_");
        long created = record.optLong("created_utc", 0);
        String body = record.optString("body", "").trim();
        String community = record.optString("subreddit", "");
        if (!ThreadRecovery.allowed(record) || record.isNull("body") || record.isNull("subreddit")
                || !ThreadRecovery.usable(body)) return null;
        if (id == null || post == null || created <= 0 || body.isEmpty() || community.isEmpty()) return null;
        String plain = ArchiveModel.previewText(record);
        if (plain == null) return null;
        String preview = marker == null || marker.isEmpty() ? plain : marker + " · " + plain;
        JSONObject content = ArchiveModel.content(body, true, record.optJSONObject("media_metadata")).put("preview", preview);
        JSONObject subreddit = new JSONObject().put("prefixedName", ArchiveModel.prefixed(community));
        JSONObject postInfo = new JSONObject()
                .put("__typename", "SubredditPost")
                .put("id", "t3_" + post)
                .put("title", record.has("link_title") ? record.optString("link_title") : JSONObject.NULL)
                .put("subreddit", subreddit);
        if (community.regionMatches(true, 0, "u_", 0, 2)) {
            postInfo.put("__typename", "ProfilePost").remove("subreddit");
        }
        return new JSONObject().put("commentStats", JSONObject.NULL)
                .put("__typename", "Comment")
                .put("id", "t1_" + id)
                .put("createdAt", Instant.ofEpochSecond(created).toString())
                .put("score", record.optInt("score", 1))
                .put("content", content)
                .put("isArchived", true).put("isLocked", true).put("voteState", "NONE")
                .put("postInfo", postInfo);
    }
}
