/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Parses Reddit's {@code /comments/{id}.json} response into a flat, depth-annotated comment list. */
public final class RAllComments {
    private RAllComments() {}

    public static final class CommentItem {
        public String id = "";         // fullname, e.g. t1_abc
        public String author = "";
        public String bodyHtml = "";
        public String body = "";
        public int score;
        public int likes;              // 1 up, -1 down, 0 none
        public int depth;
        public long createdUtc;
        public boolean submitter;
        public boolean stickied;
        public boolean scoreHidden;
        public boolean archived;
        public boolean collapsed;      // UI state: children hidden
        public boolean isMore;         // "load more" placeholder
        public int moreCount;
        public String parentPermalink = "";
        /** Images / GIFs embedded in the comment (media_metadata and media links in the text). */
        public List<RAllMediaLinks.Media> media = new ArrayList<>();
    }

    public static final class Result {
        public JSONObject post;
        public final List<CommentItem> comments = new ArrayList<>();
    }

    public static Result parse(String json, String postPermalink) throws Exception {
        JSONArray root = new JSONArray(json);
        Result r = new Result();
        JSONObject postListing = root.optJSONObject(0);
        JSONArray postChildren = postListing == null ? null
            : postListing.optJSONObject("data") == null ? null
            : postListing.optJSONObject("data").optJSONArray("children");
        if (postChildren != null && postChildren.length() > 0) {
            JSONObject c = postChildren.optJSONObject(0);
            r.post = c == null ? null : c.optJSONObject("data");
        }
        JSONObject commentListing = root.optJSONObject(1);
        JSONObject data = commentListing == null ? null : commentListing.optJSONObject("data");
        JSONArray children = data == null ? null : data.optJSONArray("children");
        if (children != null) flatten(children, 0, r.comments, postPermalink);
        return r;
    }

    private static void flatten(JSONArray children, int depth, List<CommentItem> out, String permalink) {
        for (int i = 0; i < children.length(); i++) {
            JSONObject child = children.optJSONObject(i);
            if (child == null) continue;
            String kind = child.optString("kind", "");
            JSONObject d = child.optJSONObject("data");
            if (d == null) continue;
            if ("more".equals(kind)) {
                CommentItem more = new CommentItem();
                more.isMore = true;
                more.depth = depth;
                more.moreCount = d.optInt("count", 0);
                more.id = d.optString("name", "");
                more.parentPermalink = permalink;
                if (more.moreCount > 0 || d.optJSONArray("children") != null) out.add(more);
                continue;
            }
            if (!"t1".equals(kind)) continue;
            out.add(fromData(d, depth, permalink));
            Object replies = d.opt("replies");
            if (replies instanceof JSONObject) {
                JSONObject rd = ((JSONObject) replies).optJSONObject("data");
                JSONArray rc = rd == null ? null : rd.optJSONArray("children");
                if (rc != null) flatten(rc, depth + 1, out, permalink);
            }
        }
    }

    static CommentItem fromData(JSONObject d, int depth, String permalink) {
        CommentItem c = new CommentItem();
        c.id = d.optString("name", "");
        c.author = d.optString("author", "[deleted]");
        c.body = d.optString("body", "");
        c.bodyHtml = d.optString("body_html", "");
        c.score = d.optInt("score", 0);
        c.likes = d.isNull("likes") ? 0 : (d.optBoolean("likes") ? 1 : -1);
        c.depth = depth;
        c.createdUtc = (long) d.optDouble("created_utc", 0);
        c.submitter = d.optBoolean("is_submitter", false);
        c.stickied = d.optBoolean("stickied", false);
        c.scoreHidden = d.optBoolean("score_hidden", false);
        c.archived = d.optBoolean("archived", false);
        c.parentPermalink = d.optString("permalink", permalink);
        c.media = inlineMedia(d.optJSONObject("media_metadata"), c.body, c.bodyHtml);
        return c;
    }

    /** {@link #inlineMedia(JSONObject, String, String)} without the rendered HTML. */
    public static List<RAllMediaLinks.Media> inlineMedia(JSONObject meta, String text) {
        return inlineMedia(meta, text, null);
    }

    /**
     * Embedded media for a comment or text post: media_metadata entries (uploads, GIFs, giphy) in the order
     * they appear in the text, then any other recognised media links in the text and in the rendered HTML.
     * Reddit writes embeds as "![gif](giphy|id)" in the text, so the HTML (whose links point at the real media)
     * and the metadata id are fallbacks for when the metadata has no usable URL.
     */
    public static List<RAllMediaLinks.Media> inlineMedia(JSONObject meta, String text, String html) {
        List<RAllMediaLinks.Media> out = new ArrayList<>();
        String body = text == null ? "" : text;
        if (meta != null) {
            List<String> ids = new ArrayList<>();
            java.util.Iterator<String> keys = meta.keys();
            while (keys.hasNext()) ids.add(keys.next());
            final String b = body;
            ids.sort((x, y) -> Integer.compare(position(b, x), position(b, y)));
            for (String id : ids) {
                RAllMediaLinks.Media media = fromMetadata(id, meta.optJSONObject(id));
                if (media != null && !RAllMediaLinks.containsKey(out, media.key)) out.add(media);
            }
        }
        for (RAllMediaLinks.Media m : RAllMediaLinks.fromText(body)) {
            if (!RAllMediaLinks.containsKey(out, m.key)) out.add(m);
        }
        if (html != null && !html.isEmpty()) {
            for (RAllMediaLinks.Media m : RAllMediaLinks.fromText(html.replace("&amp;", "&"))) {
                if (!RAllMediaLinks.containsKey(out, m.key)) out.add(m);
            }
        }
        return out;
    }

    /** One media_metadata entry, or null when it is not ready or has nothing to show. */
    static RAllMediaLinks.Media fromMetadata(String id, JSONObject m) {
        if (id == null || m == null) return null;
        String status = m.optString("status", "valid");
        if ("failed".equals(status) || "unprocessed".equals(status)) return null;
        JSONObject src = m.optJSONObject("s");
        String gif = src == null ? null : clean(src.optString("gif", ""));
        String mp4 = src == null ? null : clean(src.optString("mp4", ""));
        String still = src == null ? null : clean(src.optString("u", ""));
        boolean animated = "AnimatedImage".equals(m.optString("e")) || gif != null || mp4 != null
            || "image/gif".equals(m.optString("m"));

        // Giphy: always use the direct media URLs; "s.gif" can be a giphy.com page link, or missing.
        String[] giphyParts = id.startsWith("giphy|") ? id.split("\\|") : null;
        String giphyId = giphyParts != null && giphyParts.length > 1 ? giphyParts[1] : null;
        RAllMediaLinks.Media link = null;
        if (giphyId != null) link = RAllMediaLinks.fromLink("https://giphy.com/gifs/" + giphyId);
        else if (gif != null && RAllMediaLinks.keyOf(gif).startsWith("giphy:")) link = RAllMediaLinks.fromLink(gif);

        RAllMediaLinks.Media media = new RAllMediaLinks.Media();
        media.key = RAllMediaLinks.keyOfMetadataId(id);
        media.source = link != null ? RAllMediaLinks.SOURCE_OTHER : RAllMediaLinks.SOURCE_REDDIT;
        if (src != null) {
            media.width = src.optInt("x", 0);
            media.height = src.optInt("y", 0);
        }
        if (link != null) {
            media.animated = true;
            media.url = link.url;
            media.mp4 = link.mp4;
            media.poster = still;
        } else if (animated) {
            media.animated = true;
            media.url = gif != null ? gif : uploadUrl(id, m, "gif");
            media.mp4 = mp4;
            media.poster = still;
        } else {
            media.url = still != null ? still : uploadUrl(id, m, null);
        }
        return media.url == null && media.mp4 == null ? null : media;
    }

    /** i.redd.it URL of an uploaded image from its id and mime type ("image/png" -> id.png). */
    private static String uploadUrl(String id, JSONObject m, String fallbackExt) {
        if (id.contains("|")) return null;
        String mime = m.optString("m", "");
        String ext = mime.startsWith("image/") ? mime.substring(6) : fallbackExt;
        if (ext == null || !ext.matches("jpe?g|png|webp|gif")) return null;
        return "https://i.redd.it/" + id + "." + ext;
    }

    private static int position(String body, String id) {
        String needle = id.startsWith("giphy|") ? id.split("\\|")[1] : id;
        int i = body.indexOf(needle);
        return i < 0 ? Integer.MAX_VALUE : i;
    }

    private static String clean(String url) {
        if (url == null || url.isEmpty()) return null;
        return url.replace("&amp;", "&");
    }

    /**
     * Parses the /api/comment (api_type=json) response into the new comment, or throws with Reddit's
     * error message (e.g. rate limit) so it can be shown to the user.
     */
    public static CommentItem parsePosted(String json, int depth) throws Exception {
        JSONObject root = new JSONObject(json).optJSONObject("json");
        if (root == null) throw new IllegalStateException("Unexpected response from Reddit");
        JSONArray errors = root.optJSONArray("errors");
        if (errors != null && errors.length() > 0) {
            JSONArray first = errors.optJSONArray(0);
            String msg = first == null ? errors.toString() : first.optString(1, first.optString(0, "Error"));
            throw new IllegalStateException(msg);
        }
        JSONObject data = root.optJSONObject("data");
        JSONArray things = data == null ? null : data.optJSONArray("things");
        JSONObject thing = things == null ? null : things.optJSONObject(0);
        JSONObject d = thing == null ? null : thing.optJSONObject("data");
        if (d == null) throw new IllegalStateException("Reddit didn't return the new comment");
        CommentItem c = fromData(d, depth, "");
        c.likes = 1;
        return c;
    }

    /**
     * Index of the next (or previous) top-level comment relative to {@code from}, or -1 when there is none.
     * {@code from} is the comment currently at the top of the screen (-1 while the post header is showing).
     */
    public static int nextTopLevelIndex(int[] depths, int from, boolean forward) {
        if (depths == null) return -1;
        if (forward) {
            for (int i = Math.max(from + 1, 0); i < depths.length; i++) if (depths[i] == 0) return i;
        } else {
            for (int i = Math.min(from - 1, depths.length - 1); i >= 0; i--) if (depths[i] == 0) return i;
        }
        return -1;
    }

    /** Indices of comments hidden because an ancestor is collapsed. */
    public static boolean isHidden(List<CommentItem> list, int index) {
        CommentItem c = list.get(index);
        int depth = c.depth;
        for (int i = index - 1; i >= 0 && depth > 0; i--) {
            CommentItem p = list.get(i);
            if (p.depth < depth) {
                if (p.collapsed) return true;
                depth = p.depth;
            }
        }
        return false;
    }
}
