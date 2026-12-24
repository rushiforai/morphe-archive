package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Communities of listed comments whose post Reddit no longer describes. A comment on a deleted post, or on a post in a
 * profile, comes without its community, so a community filter could not judge it.
 */
final class CommentCommunities {
    private static final int MAX = 500;
    private static final Map<String, String> KNOWN = new LinkedHashMap<String, String>(64, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String> eldest) { return size() > MAX; }
    };

    private CommentCommunities() {}

    /** The community found for a comment, without r/, or an empty string. */
    static String of(String commentId) {
        synchronized (KNOWN) {
            String name = KNOWN.get(commentId);
            return name == null ? "" : name;
        }
    }

    static void remember(String commentId, String community) {
        if (commentId == null || !commentId.startsWith("t1_") || community == null || community.isEmpty()) return;
        synchronized (KNOWN) { KNOWN.put(commentId, community); }
    }

    static void clear() {
        synchronized (KNOWN) { KNOWN.clear(); }
    }

    /** Comments in these edges whose community neither the reply nor an earlier lookup names. */
    static List<String> missing(JSONArray edges) {
        List<String> ids = new ArrayList<>();
        for (int i = 0; edges != null && i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            JSONObject node = edge == null ? null : edge.optJSONObject("node");
            String id = node == null ? "" : node.optString("id");
            if (id.matches("t1_[a-z0-9]{1,13}") && ActivityMatching.community(node).isEmpty()) ids.add(id);
        }
        return ids;
    }

    /** Looks the missing ones up in one Reddit read, for a filter on communities. Bounded; a failure leaves them out. */
    static void resolve(JSONArray edges, ActivityFilters.State filter) {
        if (filter == null || filter.more.communities.isEmpty()) return;
        List<String> ids = missing(edges);
        ArchiveModel.Icons lookups = ids.isEmpty() ? null : AuthorIcons.current();
        if (!(lookups instanceof AuthorIcons)) return;
        learn(CommentEnrichment.comments((AuthorIcons) lookups, ids));
    }

    static void learn(JSONObject data) {
        JSONArray comments = data == null ? null : data.optJSONArray("commentsByIds");
        for (int i = 0; comments != null && i < comments.length(); i++) {
            JSONObject comment = comments.optJSONObject(i);
            if (comment == null || comment.isNull("permalink")) continue;
            remember(comment.optString("id"), fromPermalink(comment.optString("permalink")));
        }
    }

    /** The community in a comment's link. A post in a profile belongs to that account's u_ community. */
    static String fromPermalink(String permalink) {
        String community = CommentProjection.subredditFromPermalink(permalink);
        if (community != null) return community;
        java.util.regex.Matcher profile = java.util.regex.Pattern.compile("/(?:u|user)/([A-Za-z0-9_-]{2,30})/")
                .matcher(permalink == null ? "" : permalink);
        return profile.find() ? "u_" + profile.group(1) : "";
    }
}
