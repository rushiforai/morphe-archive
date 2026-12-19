package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Resolve only explicit reposts. A plain permalink to a Reddit thread can itself be an ordinary link. */
final class Crossposts {
    private static final Pattern LINK = Pattern.compile(
            "(?i)^https?://(?:[a-z0-9-]+\\.)?reddit\\.com/(?:r/[^/]+/)?comments/([a-z0-9]{1,13})(?:/.*)?$");

    private Crossposts() {}

    static String reference(JSONObject row) {
        String raw = Archive.bare(row.optString("crosspost_parent", null), "t3_");
        if (raw != null) return "t3_" + raw;
        JSONObject post = row.optJSONObject("public_post");
        if (post == null) return null;
        JSONObject root = post.optJSONObject("crosspostRoot");
        if (root == null && !"CROSSPOST".equals(post.optString("type"))) return null;
        JSONObject info = root == null ? null : root.optJSONObject("postInfo");
        if (info != null && ArchiveModel.fullname(info) != null) return ArchiveModel.fullname(info);
        Matcher link = LINK.matcher(row.optString("url"));
        return link.matches() ? "t3_" + link.group(1) : null;
    }

    static JSONObject parent(JSONObject row) {
        JSONArray list = row.optJSONArray("crosspost_parent_list");
        JSONObject parent = list == null ? null : list.optJSONObject(0);
        if (parent == null || !ThreadRecovery.allowed(parent) || parent.optBoolean("quarantine")
                || parent.optBoolean("over_18") || parent.optBoolean("spoiler")
                || !ThreadRecovery.usable(parent.optString("title", null))) return null;
        String id = ArchiveModel.fullname(parent);
        String ref = reference(row);
        return id != null && !id.equals(ArchiveModel.fullname(row)) && (ref == null || ref.equals(id))
                && ActivityRows.eligible(parent, parent.optString("subreddit", ""), true, null) ? parent : null;
    }

    /** The archive stores a repost's parent as null or as an empty list once the original was gone. */
    private static boolean unresolved(JSONObject row) {
        JSONArray list = row.optJSONArray("crosspost_parent_list");
        return list == null || list.length() == 0;
    }

    static List<JSONObject> hydrate(List<JSONObject> rows, Archive archive) throws JSONException {
        if (!archive.active()) return rows;
        Set<String> ids = new LinkedHashSet<>();
        for (JSONObject row : rows) {
            String ref = reference(row);
            if (ref != null && unresolved(row)) ids.add(ref);
        }
        if (ids.isEmpty()) return rows;
        Map<String, JSONObject> parents = archive.byIds(Archive.Kind.POST, ids);
        List<JSONObject> enriched = new ArrayList<>(rows.size());
        for (JSONObject row : rows) {
            String ref = reference(row);
            JSONObject parent = ref == null ? null : parents.get(ref);
            enriched.add(parent == null || !unresolved(row) ? row
                    : new JSONObject(row.toString()).put("crosspost_parent_list", new JSONArray().put(parent)));
        }
        return enriched;
    }
}
