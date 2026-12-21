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
        /** Ids (without the t1_ prefix) of the comments a "more" row stands for; empty for "continue this thread". */
        public List<String> moreChildren = new ArrayList<>();
        /** Fullname of the comment (or post) a "more" row hangs under. */
        public String parentId = "";
        public boolean moreLoading;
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
                more.parentId = d.optString("parent_id", "");
                more.parentPermalink = permalink;
                JSONArray ids = d.optJSONArray("children");
                for (int j = 0; ids != null && j < ids.length(); j++) {
                    String id = ids.optString(j, "");
                    if (!id.isEmpty() && !"_".equals(id)) more.moreChildren.add(id);
                }
                if (more.moreCount > 0 || ids != null) out.add(more);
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
    /** Most comment ids Reddit's morechildren endpoint takes per request. */
    static final int MORE_CHILDREN_BATCH = 100;

    /** Text for a "more" row. */
    public static String moreLabel(CommentItem more) {
        if (isContinueThread(more)) return "Continue this thread";
        int n = more.moreCount > 0 ? more.moreCount : more.moreChildren.size();
        return n == 1 ? "View 1 more reply" : "View " + n + " more replies";
    }

    /** Reddit's "continue this thread": the replies are too deep to list, so they load as their own thread. */
    public static boolean isContinueThread(CommentItem more) {
        return more.moreChildren.isEmpty();
    }

    /** {@code /api/morechildren} for the first batch of a "more" row's comments. */
    public static String moreChildrenUrl(String baseUrl, String postFullname, CommentItem more) {
        StringBuilder ids = new StringBuilder();
        int n = Math.min(more.moreChildren.size(), MORE_CHILDREN_BATCH);
        for (int i = 0; i < n; i++) {
            if (i > 0) ids.append(',');
            ids.append(more.moreChildren.get(i));
        }
        String link = postFullname.startsWith("t3_") ? postFullname : "t3_" + postFullname;
        return baseUrl + "/api/morechildren?api_type=json&raw_json=1&limit_children=false&sort=confidence&link_id="
            + link + "&children=" + ids;
    }

    /** The thread under a "continue this thread" row: the post's comments URL focused on the parent comment. */
    public static String continueThreadUrl(String baseUrl, String postPermalink, CommentItem more) {
        String parent = more.parentId.startsWith("t1_") ? more.parentId.substring(3) : more.parentId;
        String p = postPermalink.endsWith("/") ? postPermalink : postPermalink + "/";
        return RAllFormat.buildCommentsUrl(baseUrl, p + parent, "confidence");
    }

    /**
     * Comments from a morechildren response, in thread order and indented under the "more" row's parent.
     * Ids past the first batch come back as a new "more" row at the end.
     */
    public static List<CommentItem> parseMoreChildren(String json, CommentItem more, String permalink)
        throws Exception {
        JSONObject root = new JSONObject(json);
        JSONObject wrapper = root.optJSONObject("json");
        JSONObject data = (wrapper != null ? wrapper : root).optJSONObject("data");
        JSONArray things = data == null ? null : data.optJSONArray("things");
        if (wrapper != null) {
            JSONArray errors = wrapper.optJSONArray("errors");
            if (errors != null && errors.length() > 0 && things == null) {
                throw new IllegalStateException(errors.toString());
            }
        }
        // Group by parent, keeping Reddit's order, then walk the tree from the "more" row's parent.
        java.util.Map<String, List<JSONObject>> byParent = new java.util.LinkedHashMap<>();
        java.util.Set<String> names = new java.util.HashSet<>();
        List<JSONObject> order = new ArrayList<>();
        for (int i = 0; things != null && i < things.length(); i++) {
            JSONObject thing = things.optJSONObject(i);
            JSONObject d = thing == null ? null : thing.optJSONObject("data");
            if (d == null) continue;
            d.put("__kind", thing.optString("kind", ""));
            String parent = d.optString("parent_id", "");
            byParent.computeIfAbsent(parent, k -> new ArrayList<>()).add(d);
            names.add(d.optString("name", ""));
            order.add(d);
        }
        List<CommentItem> out = new ArrayList<>();
        java.util.Set<JSONObject> done = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        emitChildren(byParent, more.parentId, more.depth, permalink, out, done);
        // Anything whose parent wasn't in the batch or under the row's parent goes at the row's depth.
        for (JSONObject d : order) {
            if (done.contains(d)) continue;
            String parent = d.optString("parent_id", "");
            if (names.contains(parent)) continue; // emitted with its parent or will be below
            emitOne(byParent, d, more.depth, permalink, out, done);
        }
        if (more.moreChildren.size() > MORE_CHILDREN_BATCH) {
            CommentItem rest = new CommentItem();
            rest.isMore = true;
            rest.depth = more.depth;
            rest.id = more.id;
            rest.parentId = more.parentId;
            rest.parentPermalink = more.parentPermalink;
            rest.moreChildren = new ArrayList<>(more.moreChildren.subList(MORE_CHILDREN_BATCH, more.moreChildren.size()));
            rest.moreCount = Math.max(rest.moreChildren.size(), more.moreCount - MORE_CHILDREN_BATCH);
            out.add(rest);
        }
        return out;
    }

    private static void emitChildren(java.util.Map<String, List<JSONObject>> byParent, String parent, int depth,
                                     String permalink, List<CommentItem> out, java.util.Set<JSONObject> done) {
        List<JSONObject> kids = byParent.get(parent);
        if (kids == null) return;
        for (JSONObject d : kids) {
            if (!done.contains(d)) emitOne(byParent, d, depth, permalink, out, done);
        }
    }

    private static void emitOne(java.util.Map<String, List<JSONObject>> byParent, JSONObject d, int depth,
                                String permalink, List<CommentItem> out, java.util.Set<JSONObject> done) {
        done.add(d);
        String kind = d.optString("__kind", "");
        if ("more".equals(kind)) {
            JSONObject wrapped = new JSONObject();
            try {
                wrapped.put("kind", "more");
                wrapped.put("data", d);
            } catch (Exception ignored) {
            }
            JSONArray one = new JSONArray();
            one.put(wrapped);
            flatten(one, depth, out, permalink);
            return;
        }
        if (!"t1".equals(kind)) return;
        out.add(fromData(d, depth, permalink));
        emitChildren(byParent, d.optString("name", ""), depth + 1, permalink, out, done);
    }

    /**
     * The replies under a "continue this thread" row, from the thread loaded at the parent comment: the parent
     * itself is left out (it's already shown) and the rest are indented under the row.
     */
    public static List<CommentItem> continueThread(Result thread, CommentItem more) {
        List<CommentItem> out = new ArrayList<>();
        List<CommentItem> list = thread.comments;
        int start = 0;
        int shift = more.depth;
        if (!list.isEmpty() && list.get(0).id.equals(more.parentId)) {
            start = 1;
            shift = more.depth - 1;
        }
        for (int i = start; i < list.size(); i++) {
            CommentItem c = list.get(i);
            if (start == 1 && c.depth == 0) break; // past the parent's subtree
            c.depth += shift;
            out.add(c);
        }
        return out;
    }

    /**
     * Drops comments already on screen, with their replies (those come in through the shown comment's own
     * "more" row), from a loaded thread.
     */
    public static List<CommentItem> withoutShown(List<CommentItem> loaded, java.util.Set<String> shown) {
        List<CommentItem> out = new ArrayList<>();
        int skipBelow = Integer.MAX_VALUE;
        for (CommentItem c : loaded) {
            if (c.depth > skipBelow) continue;
            skipBelow = Integer.MAX_VALUE;
            if (!c.isMore && shown.contains(c.id)) {
                skipBelow = c.depth;
                continue;
            }
            out.add(c);
        }
        return out;
    }

    /** Where a "more" row's replies live on reddit.com: its parent comment's permalink, or the post. */
    public static String morePermalink(String postPermalink, CommentItem more) {
        String p = postPermalink == null ? "" : postPermalink;
        if (more.parentId == null || !more.parentId.startsWith("t1_")) return p;
        if (!p.endsWith("/")) p += "/";
        return p + more.parentId.substring(3) + "/";
    }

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
