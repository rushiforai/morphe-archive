package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;

/** Compact projection of a native listing. Never retain response bodies, signed media URLs or tracking data. */
final class ListRecord {
    final String id, post, title, author, community, type, preview;
    final long created;
    final boolean adult;

    ListRecord(String id, String post, String title, String author, String community, String type,
               String preview, long created, boolean adult) {
        this.id = id;
        this.post = post;
        this.title = clip(title, 512);
        this.author = clip(author, 64);
        this.community = clip(community, 64);
        this.type = type;
        this.preview = clip(preview, 2048);
        this.created = created;
        this.adult = adult;
    }

    private static String clip(String value, int length) {
        return value.length() <= length ? value : value.substring(0, length);
    }

    static ListRecord saved(JSONObject node, boolean comment) {
        if (node == null) return null;
        String id = node.optString(comment ? "id" : "groupId", "");
        if (!id.matches(comment ? "t1_[a-z0-9]{1,13}" : "t3_[a-z0-9]{1,13}")) return null;
        String community = ActivityFilters.community(node);
        long created = ActivityRows.edgeTime(node, comment);
        if (comment) {
            JSONObject parent = node.optJSONObject("postInfo"), content = node.optJSONObject("content");
            if (parent == null || content == null || !parent.optString("id").matches("t3_[a-z0-9]{1,13}")) return null;
            return new ListRecord(id, parent.optString("id"), parent.optString("title", ""), "", community,
                    "COMMENT", content.optString("preview", ""), created, false);
        }
        JSONArray cells = node.optJSONArray("cells");
        String title = "", author = "", body = "";
        boolean adult = false;
        for (int i = 0; cells != null && i < cells.length(); i++) {
            JSONObject cell = cells.optJSONObject(i);
            if (cell == null) continue;
            String kind = cell.optString("__typename");
            if ("TitleCell".equals(kind)) title = cell.optString("title", "");
            if ("MetadataCell".equals(kind)) author = cell.optString("authorName", "");
            if ("TextCell".equals(kind) || "PreviewTextCell".equals(kind)) body = cell.optString("text", cell.optString("preview", ""));
            if ("IndicatorsCell".equals(kind)) adult = cell.optString("indicators").contains("NSFW");
        }
        if (title.isEmpty()) return null;
        return new ListRecord(id, id, title, author, community, ActivityFilters.classifyNode(node).name(),
                body, created, adult);
    }

    static ListRecord archived(JSONObject row) {
        String bare = Archive.bare(row.optString("id", null), "t3_");
        if (bare == null || !ThreadRecovery.allowed(row) || row.isNull("title")) return null;
        return new ListRecord("t3_" + bare, "t3_" + bare, row.optString("title"), row.optString("author", ""),
                row.optString("subreddit", ""), ActivityFilters.classifyRecord(row).name(),
                row.optString("selftext", ""), row.optLong("created_utc"), row.optBoolean("over_18"));
    }

    static ListRecord history(JSONObject node) {
        if (node == null || !(node.opt("isNsfw") instanceof Boolean) || !ThreadRecovery.allowed(node)) return null;
        String id = node.optString("id", "");
        String title = node.optString("postTitle", node.optString("title", ""));
        if (!id.matches("t3_[a-z0-9]{1,13}") || title.isEmpty()) return null;
        JSONObject author = node.optJSONObject("authorInfo"), body = node.optJSONObject("content");
        String type = !node.isNull("crosspostRoot") ? "CROSSPOST" : node.optBoolean("isSelfPost") ? "TEXT"
                : !node.isNull("gallery") ? "GALLERY" : node.optBoolean("isVideo") ? "VIDEO"
                : node.optString("url").contains("i.redd.it/") ? "IMAGE" : "LINK";
        return new ListRecord(id, id, title, author == null ? "" : author.optString("name", ""),
                ActivityFilters.community(node), type, body == null ? "" : body.optString("markdown", ""),
                ActivityRows.edgeTime(node, false), node.optBoolean("isNsfw"));
    }

    boolean matches(String[] words, String sub, String kind, DateSheet.Choice date) {
        if (sub != null && !sub.equalsIgnoreCase(community) || kind != null && !kind.equals(type)
                || !FeedCalendar.matches(date, created)) return false;
        return words.length == 0 || SettingsCategories.matches(words, title + " " + preview + " " + author
                + " " + community + " " + type);
    }

    String route() {
        return "https://www.reddit.com/comments/" + post.substring(3) + "/"
                + (id.startsWith("t1_") ? "_/" + id.substring(3) + "/" : "");
    }
}
