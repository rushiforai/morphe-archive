package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Compact projection of a native listing. Never retain response bodies, signed media URLs or tracking data. */
final class ListRecord {
    final String id, post, title, author, community, type, preview;
    final long created;
    final boolean adult;
    private final JSONObject meta;

    ListRecord(String id, String post, String title, String author, String community, String type,
               String preview, long created, boolean adult) {
        this(id, post, title, author, community, type, preview, created, adult, new JSONObject());
    }

    ListRecord(String id, String post, String title, String author, String community, String type,
               String preview, long created, boolean adult, JSONObject meta) {
        this.id = id;
        this.post = post;
        this.title = clip(title, 512);
        this.author = clip(author, 64);
        this.community = clip(community, 64);
        this.type = type;
        this.preview = clip(preview, 2048);
        this.created = created;
        this.adult = adult;
        this.meta = meta == null ? new JSONObject() : meta;
    }

    private static String clip(String value, int length) {
        String text = value == null ? "" : value;
        return text.length() <= length ? text : text.substring(0, length);
    }

    ListRecord withMetadata(JSONObject data) {
        return new ListRecord(id, post, title, author, community, type, preview, created, adult, data);
    }

    JSONObject meta() {
        return meta;
    }

    static ListRecord saved(JSONObject node, boolean comment) {
        if (node == null) return null;
        try {
            String id = node.optString(comment ? "id" : "groupId", "");
            if (!id.matches(comment ? "t1_[a-z0-9]{1,13}" : "t3_[a-z0-9]{1,13}")) return null;
            JSONObject meta = SavedProjection.metaSaved(node, comment);
            long created = meta.optLong("created_utc", ActivityRows.edgeTime(node, comment));
            if (created <= 0) created = ActivityRows.edgeTime(node, comment);
            boolean adult = meta.optBoolean("over_18");
            if (comment) {
                JSONObject parent = node.optJSONObject("postInfo"), content = node.optJSONObject("content");
                if (parent == null || content == null || !parent.optString("id").matches("t3_[a-z0-9]{1,13}")) return null;
                return new ListRecord(id, parent.optString("id"), meta.optString("title", ""),
                        meta.optString("author", ""), meta.optString("subreddit", ActivityMatching.community(node)),
                        "COMMENT", content.optString("preview", ""), created, adult, meta);
            }
            String title = meta.optString("title", "");
            if (title.isEmpty()) return null;
            String community = meta.optString("subreddit", "");
            if (community.isEmpty()) community = ActivityMatching.community(node);
            return new ListRecord(id, id, title, meta.optString("author", ""), community,
                    PersonalModel.kind(meta), meta.optString("selftext", ""), created, adult, meta);
        } catch (JSONException | RuntimeException error) {
            return null;
        }
    }

    static ListRecord archived(JSONObject row) {
        String bare = Archive.bare(row.optString("id", null), "t3_");
        if (bare == null || !ThreadRecovery.allowed(row) || row.isNull("title")) return null;
        try {
            JSONObject meta = PersonalModel.metaArchived(row);
            String title = meta.optString("title", row.optString("title"));
            String author = meta.optString("author", row.optString("author", ""));
            String community = meta.optString("subreddit", row.optString("subreddit", ""));
            long created = meta.optLong("created_utc", row.optLong("created_utc"));
            boolean adult = meta.optBoolean("over_18", row.optBoolean("over_18"));
            return new ListRecord("t3_" + bare, "t3_" + bare, title, author, community,
                    PersonalModel.kind(meta), meta.optString("selftext", row.optString("selftext", "")),
                    created, adult, meta);
        } catch (JSONException | RuntimeException error) {
            return null;
        }
    }

    static ListRecord history(JSONObject node) {
        if (node == null || !(node.opt("isNsfw") instanceof Boolean) || !ThreadRecovery.allowed(node)) return null;
        String id = node.optString("id", "");
        String title = node.optString("postTitle", node.optString("title", ""));
        if (!id.matches("t3_[a-z0-9]{1,13}") || title.isEmpty()) return null;
        try {
            JSONObject meta = HistoryProjection.metaHistory(node);
            String author = meta.optString("author", "");
            String community = meta.optString("subreddit", ActivityMatching.community(node));
            long created = meta.optLong("created_utc", ActivityRows.edgeTime(node, false));
            boolean adult = meta.optBoolean("over_18", node.optBoolean("isNsfw"));
            return new ListRecord(id, id, title, author, community, PersonalModel.kind(meta),
                    meta.optString("selftext", ""), created, adult, meta);
        } catch (JSONException | RuntimeException error) {
            return null;
        }
    }

    boolean matches(String[] words, String sub, String kind, DateSheet.Choice date) {
        if (sub != null && !sub.equalsIgnoreCase(community) || kind != null && !kind.equals(type)
                || !FeedCalendar.matches(date, created)) return false;
        return words.length == 0 || SettingsFinder.matches(words, SettingsFinder.normalize(title + " " + preview
                + " " + author + " " + community + " " + type));
    }

    String route() {
        return "https://www.reddit.com/comments/" + post.substring(3) + "/"
                + (id.startsWith("t1_") ? "_/" + id.substring(3) + "/" : "");
    }
}
