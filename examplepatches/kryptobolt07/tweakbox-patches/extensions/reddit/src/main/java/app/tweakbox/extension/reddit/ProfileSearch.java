package app.tweakbox.extension.reddit;

import android.content.Context;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** The app's persisted SearchPosts and SearchComments operations, scoped to one exact author. */
final class ProfileSearch {
    private static final int MAX_BYTES = 4 * 1024 * 1024;
    private static final long MIN_SPACING_MS = 250L;
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private static final Object RATE_LOCK = new Object();
    private static long coolUntil;
    private static long nextRequestAt;
    private static final class Client {
        static final OkHttpClient HTTP = SignedOutToken.plainClient(6);
    }

    final List<JSONObject> records = new ArrayList<>();
    String next;

    static String personalPostsQuery() { throw new IllegalStateException(); }
    static String personalCommentsQuery() { throw new IllegalStateException(); }
    static String savedPostsQuery() { throw new IllegalStateException(); }
    static String savedCommentsQuery() { throw new IllegalStateException(); }
    static String upvotedPostsQuery() { return null; }
    static String downvotedPostsQuery() { return null; }
    static String hiddenPostsQuery() { return null; }

    private static String postQuery() { throw new IllegalStateException(); }
    private static String commentQuery() { throw new IllegalStateException(); }

    static boolean coolingDown() {
        synchronized (RATE_LOCK) { return System.currentTimeMillis() < coolUntil; }
    }

    static ProfileSearch read(String name, boolean comments, String after) {
        final Context context = SignedOutSession.appContext();
        if (context == null) return null;
        long waitMs;
        synchronized (RATE_LOCK) {
            long now = System.currentTimeMillis();
            if (now < coolUntil) return null;
            waitMs = nextRequestAt - now;
            nextRequestAt = Math.max(now, nextRequestAt) + MIN_SPACING_MS;
        }
        if (waitMs > 0) {
            try { Thread.sleep(Math.min(waitMs, 1000L)); } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        try {
            final String token = SignedOutToken.get(context, false);
            if (token == null || !ExtraFeatures.read(ExtraFeatures.RECOVER_PROFILES)) return null;
            final String operation = comments ? "SearchComments" : "SearchPosts";
            final String id = comments ? commentQuery() : postQuery();
            JSONObject variables = new JSONObject().put("query", "author:\"" + name + "\"").put("productSurface", "android")
                    .put("pageSize", 25).put("sort", "NEW").put("afterCursor", after);
            JSONObject persisted = new JSONObject().put("version", 1).put("sha256Hash", id);
            JSONObject body = new JSONObject().put("operationName", operation).put("variables", variables)
                    .put("extensions", new JSONObject().put("persistedQuery", persisted));
            Request request = new Request.Builder().url("https://gql-fed.reddit.com/")
                    .header("X-Apollo-Operation-Name", operation).header("X-Apollo-Operation-Id", id)
                    .header("Authorization", "Bearer " + token).header("User-Agent", SignedOutToken.buildUserAgent(context))
                    .post(RequestBody.create(body.toString(), JSON)).build();
            try (Response response = Client.HTTP.newCall(request).execute()) {
                if (response.code() == 429) {
                    long backoff = parseRetryAfterMs(response.header("Retry-After"));
                    synchronized (RATE_LOCK) { coolUntil = Math.max(coolUntil, System.currentTimeMillis() + backoff); }
                    return null;
                }
                if (!response.isSuccessful() || response.body() == null) return null;
                String text = TweakboxNetwork.readBoundedUtf8(response.body(), MAX_BYTES);
                if (text == null) return null;
                return decode(new JSONObject(text), name, comments);
            }
        } catch (Exception unavailable) {
            android.util.Log.w("TweakboxRecover", "Public activity search unavailable");
            return null;
        }
    }

    private static long parseRetryAfterMs(String header) {
        if (header != null) {
            try {
                long secs = (long) Math.ceil(Double.parseDouble(header.trim()));
                if (secs > 0) return Math.min(secs * 1000L, 60_000L);
            } catch (NumberFormatException ignored) {
                // Fall back to default cooldown.
            }
        }
        return 5_000L;
    }

    static ProfileSearch decode(JSONObject reply, String name, boolean comments) throws Exception {
        if (reply.has("errors")) return null;
        JSONObject page = reply.getJSONObject("data").getJSONObject("search").getJSONObject("general")
                .getJSONObject(comments ? "comments" : "posts");
        ProfileSearch result = new ProfileSearch();
        JSONArray edges = page.getJSONArray("edges");
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            JSONObject item = edge == null ? null : edge.optJSONObject("node");
            if (item == null || !ThreadRecovery.allowed(item)) continue;
            JSONObject author = item.optJSONObject("authorInfo");
            JSONObject post = comments ? item.optJSONObject("postInfo") : item;
            if (author == null || !name.equalsIgnoreCase(author.optString("name")) || post == null
                    || !"SubredditPost".equals(post.optString("__typename"))
                    || !ThreadRecovery.allowed(post)) continue;
            JSONObject sub = post.optJSONObject("subreddit");
            if (sub == null || sub.optBoolean("isQuarantined") || !"Subreddit".equals(sub.optString("__typename"))) continue;
            JSONObject content = item.optJSONObject("content");
            String community = sub.optString("name", sub.optString("prefixedName", "").replaceFirst("^r/", ""));
            long created = ThreadRecovery.epochSeconds(item.optString("createdAt"));
            if (created <= 0) continue;
            JSONObject row = new JSONObject().put("author", name).put("author_fullname", author.opt("id"))
                    .put("id", item.opt("id")).put("created_utc", created).put("subreddit", community)
                    .put("score", item.opt("score")).put("link_id", post.opt("id"))
                    .put("subreddit_id", sub.opt("id")).put("over_18", post.optBoolean("isNsfw"))
                    .put("spoiler", post.optBoolean("isSpoiler"))
                    .put(comments ? "link_title" : "title", post.opt(comments ? "title" : "postTitle"));
            if (content != null) {
                row.put(comments ? "body" : "selftext",
                        content.isNull("markdown") ? content.opt("preview") : content.opt("markdown"));
                if (!comments && !content.isNull("preview")) row.put("preview_text", content.optString("preview", ""));
            }
            if (!comments) {
                copyRichPostFields(row, post, sub);
                row.put("public_post", post);
            }
            else row.put("post_info", post).put("public_comment", item);
            result.records.add(row);
        }
        JSONObject info = page.optJSONObject("pageInfo");
        if (info != null && info.optBoolean("hasNextPage")) result.next = info.optString("endCursor", null);
        return result;
    }

    private static void copyRichPostFields(JSONObject row, JSONObject post, JSONObject sub) throws Exception {
        row.put("num_comments", post.optInt("commentCount", 0));
        row.put("over_18", post.optBoolean("isNsfw"));
        row.put("spoiler", post.optBoolean("isSpoiler"));
        row.put("is_self", post.optBoolean("isSelfPost"));
        if ("IMAGE".equals(post.optString("type"))) row.put("post_hint", "image");
        if ("VIDEO".equals(post.optString("type"))) row.put("is_video", true);
        if (!post.isNull("url")) row.put("url", post.optString("url", ""));
        if (!post.isNull("domain")) row.put("domain", post.optString("domain", ""));
        JSONObject styles = sub.optJSONObject("styles");
        if (styles != null) {
            String icon = styles.isNull("icon") ? "" : styles.optString("icon", "");
            if (icon.isEmpty()) {
                JSONObject legacy = styles.optJSONObject("legacyIcon");
                if (legacy != null && !legacy.isNull("url")) icon = legacy.optString("url", "");
            }
            if (!icon.isEmpty()) row.put("subreddit_icon", icon);
            if (!styles.isNull("primaryColor")) row.put("subreddit_color", styles.optString("primaryColor", ""));
        }
        JSONObject flair = post.optJSONObject("flair");
        if (flair != null && !flair.isNull("text")) {
            String text = flair.optString("text", "").trim();
            if (!text.isEmpty()) {
                row.put("flair_text", text);
                if (!flair.isNull("textColor")) row.put("flair_color", flair.optString("textColor", ""));
                JSONObject tmpl = flair.optJSONObject("template");
                if (tmpl != null && !tmpl.isNull("backgroundColor")) {
                    row.put("flair_bg", tmpl.optString("backgroundColor", ""));
                }
            }
        }
        JSONObject media = post.optJSONObject("media");
        JSONObject still = media == null ? null : media.optJSONObject("still");
        if (still != null) {
            JSONObject best = pickMediaSource(still, "xlarge", "large", "source", "medium", "small");
            if (best != null) {
                row.put("preview_url", best.optString("url", ""));
                JSONObject dim = best.optJSONObject("dimensions");
                if (dim != null) {
                    row.put("preview_w", dim.optInt("width", 800));
                    row.put("preview_h", dim.optInt("height", 600));
                }
            }
        }
        JSONObject gallery = post.optJSONObject("gallery");
        JSONArray gItems = gallery == null ? null : gallery.optJSONArray("items");
        if (gItems != null && gItems.length() > 0) {
            JSONArray pages = new JSONArray();
            for (int i = 0; i < gItems.length() && pages.length() < 10; i++) {
                JSONObject gItem = gItems.optJSONObject(i);
                JSONObject gMedia = gItem == null ? null : gItem.optJSONObject("media");
                if (gMedia == null) continue;
                JSONObject best = pickMediaSource(gMedia, "xlarge", "large", "medium", "small");
                String url = best != null ? best.optString("url", "") : gMedia.optString("url", "");
                if (url.isEmpty()) continue;
                JSONObject dim = best != null ? best.optJSONObject("dimensions") : null;
                int w = dim != null ? dim.optInt("width", 800) : gMedia.optInt("width", 800);
                int h = dim != null ? dim.optInt("height", 600) : gMedia.optInt("height", 600);
                pages.put(new JSONObject().put("url", url).put("w", w).put("h", h));
            }
            if (pages.length() > 0) row.put("gallery", pages);
        }
        JSONObject thumb = post.optJSONObject("thumbnail");
        if (thumb != null && !thumb.isNull("url")) {
            row.put("thumbnail", thumb.optString("url", ""));
            JSONObject dim = thumb.optJSONObject("dimensions");
            if (dim != null) {
                row.put("thumbnail_width", dim.optInt("width", 140));
                row.put("thumbnail_height", dim.optInt("height", 140));
            }
        }
    }

    private static JSONObject pickMediaSource(JSONObject container, String... keys) {
        for (String key : keys) {
            JSONObject candidate = container.optJSONObject(key);
            if (candidate != null && !candidate.isNull("url") && !candidate.optString("url", "").isEmpty()) {
                return candidate;
            }
        }
        return null;
    }
}
