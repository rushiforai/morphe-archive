package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import static app.tweakbox.extension.reddit.PersonalMedia.*;

/**
 * Compact, unsigned projections of saved/history posts and the reverse projection into the public Reddit JSON
 * shape {@link ArchiveModel} reads. Only the small set of fields needed to draw a native card is kept.
 */
final class PersonalModel {
    private PersonalModel() {}

    // ---- Archived public records ------------------------------------------------------------------------------------

    static JSONObject metaArchived(JSONObject raw) throws JSONException {
        JSONObject meta = new JSONObject();
        if (raw == null) return meta;
        meta.put("tbx_archived", true);
        copy(raw, meta, "id", "title", "author", "author_fullname", "subreddit", "subreddit_id",
                "subreddit_type", "created_utc", "score", "num_comments", "over_18", "spoiler", "is_self",
                "domain", "url", "permalink", "preview", "secure_media", "media", "media_metadata",
                "gallery_data", "thumbnail", "thumbnail_width", "thumbnail_height", "post_hint", "is_gallery",
                "is_video", "upvote_ratio", "subreddit_subscribers", "link_flair_text",
                "link_flair_background_color", "link_flair_text_color", "link_flair_type",
                "link_flair_template_id", "author_flair_text", "author_flair_background_color",
                "author_flair_text_color", "author_flair_type", "author_flair_template_id", "stickied");
        if (raw.has("selftext")) {
            String body = raw.optString("selftext", "");
            if (!body.isEmpty()) meta.put("selftext", body);
        }
        String icon = mediaUrl(raw.optString("community_icon", ""));
        if (icon == null) icon = mediaUrl(raw.optString("icon_img", ""));
        if (icon != null) meta.put("tbx_icon", icon);
        String color = cleanColor(raw.optString("community_icon_color", raw.optString("primary_color", "")));
        if (color != null) meta.put("tbx_color", color);
        if (raw.has("crosspost_parent_list")) {
            JSONObject parent = raw.optJSONObject("crosspost_parent_list");
            if (parent == null) {
                JSONArray list = raw.optJSONArray("crosspost_parent_list");
                parent = list == null ? null : list.optJSONObject(0);
            }
            if (parent != null) {
                JSONObject inner = new JSONObject();
                copy(parent, inner, "id", "title", "author", "author_fullname", "subreddit", "subreddit_id",
                        "created_utc", "score", "num_comments", "over_18", "spoiler", "is_self", "domain",
                        "url", "permalink", "preview", "secure_media", "media", "media_metadata", "gallery_data",
                        "thumbnail", "thumbnail_width", "thumbnail_height", "post_hint");
                if (parent.has("selftext")) inner.put("selftext", parent.optString("selftext", ""));
                meta.put("crosspost_parent_list", new JSONArray().put(inner));
            }
        }
        return meta;
    }

    // ---- Projection -------------------------------------------------------------------------------------------------

    static ArchiveModel.Icons icons(final JSONObject meta) {
        final String avatar = meta == null ? "" : meta.optString("tbx_avatar", "");
        final String author = meta == null ? "" : meta.optString("author", "");
        final ArchiveModel.Icons fallback = AuthorIcons.current();
        return name -> {
            if (!avatar.isEmpty() && name != null && name.equalsIgnoreCase(author)) return avatar;
            return fallback.of(name);
        };
    }

    static JSONObject raw(ListRecord row) throws JSONException {
        JSONObject meta = row.meta();
        JSONObject raw = meta.length() == 0 ? new JSONObject() : new JSONObject(meta.toString());
        String bare = row.id.startsWith("t3_") ? row.id.substring(3) : row.post.startsWith("t3_") ? row.post.substring(3) : row.post;
        if (!raw.has("id")) raw.put("id", bare);
        if (!raw.has("title")) raw.put("title", row.title);
        if (!raw.has("author")) raw.put("author", row.author);
        if (!raw.has("subreddit")) raw.put("subreddit", row.community);
        if (!raw.has("created_utc") || raw.optLong("created_utc") <= 0) raw.put("created_utc", Math.max(1, row.created));
        if (!raw.has("over_18")) raw.put("over_18", row.adult);
        if (!raw.has("is_self")) raw.put("is_self", !row.id.startsWith("t1_") && row.preview != null && !row.preview.isEmpty()
                && !"IMAGE".equals(row.type) && !"VIDEO".equals(row.type) && !"GALLERY".equals(row.type) && !"LINK".equals(row.type));
        if (!raw.has("selftext") && raw.optBoolean("is_self", false)) raw.put("selftext", row.preview);
        if (!raw.has("url")) {
            if (raw.optBoolean("is_self", false)) raw.put("url", "https://www.reddit.com/r/" + row.community + "/comments/" + bare + "/");
            else if (raw.has("preview")) raw.put("url", row.preview);
        }
        return raw;
    }

    static JSONObject post(ListRecord row) throws JSONException {
        JSONObject raw = raw(row);
        JSONObject meta = row.meta();
        String subId = raw.optString("subreddit_id", "");
        if (!subId.startsWith("t5_")) subId = null;
        String icon = meta.optString("tbx_icon", "");
        String color = meta.optString("tbx_color", null);
        ArchiveModel.Where where = new ArchiveModel.Where(subId, row.community, icon.isEmpty() ? null : icon,
                color == null || color.isEmpty() ? null : color, row.adult);
        JSONObject post = ArchiveModel.post(raw, where, icons(meta));
        if (post != null && raw.has("link_flair_text")) {
            post.put("flair", ArchiveModel.flair(raw, "link_flair", false));
        }
        return post;
    }

    static String kind(JSONObject meta) {
        try {
            return ArchiveMedia.kind(meta).name();
        } catch (RuntimeException error) {
            return "TEXT";
        }
    }
}
