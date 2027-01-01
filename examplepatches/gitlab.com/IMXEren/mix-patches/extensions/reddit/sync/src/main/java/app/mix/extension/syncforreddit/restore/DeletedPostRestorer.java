/*
 * Copyright 2026 IMXEren, wchill.
 * https://gitlab.com/IMXEren/mix-patches
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.restore;

import android.os.SystemClock;
import android.util.Log;

import app.mix.extension.syncforreddit.media.preview.PostPreviews;
import app.mix.extension.syncforreddit.media.providers.ImgurMedia;
import app.mix.extension.syncforreddit.shared.RedditListings;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.mix.extension.reddit.ArcticShiftApi;
import app.mix.extension.reddit.Diagnostics;

import okhttp3.Request;

final class DeletedPostRestorer {
    private static final String FEED_LOG_TAG = "MixFeedRestore";
    private static final String LOG_TAG = "MixThreadRestore";
    private static final int MAX_ENTRIES = 1000;
    private static final int COMMENT_BATCH_SIZE = 100;
    private static final String[] COMMENT_FIELDS = {"body", "author", "author_fullname", "author_flair_text"};

    private static final long MISS_TTL_MS = 300_000L;
    private static final Map<String, CacheEntry> cache = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        public boolean removeEldestEntry(Map.Entry<String, CacheEntry> eldest) {
            return size() > MAX_ENTRIES;
        }
    };

    private DeletedPostRestorer() {
    }

    static String restore(String body, String userAgent, Request request) {
        // Errors and redirected listings aren't threads and pass through.
        if (!isArray(body)) return body;
        try {
            long step = Diagnostics.tracing() ? SystemClock.elapsedRealtime() : 0;
            JSONArray response = new JSONArray(body);
            JSONObject post = child(response.optJSONObject(0));
            step = Diagnostics.traceElapsed(LOG_TAG, "thread parse", step);
            boolean changed = restorePost(post, userAgent);
            if (changed) Log.i(LOG_TAG, "Restored direct post");
            step = Diagnostics.traceElapsed(LOG_TAG, "thread post", step);
            JSONObject commentsListing = response.optJSONObject(1);
            JSONObject data = commentsListing == null ? null : commentsListing.optJSONObject("data");
            if (data != null) {
                JSONArray children = data.optJSONArray("children");
                JSONArray pending = LazyThreadRestore.eligible(request) ? prepareLazyComments(children) : null;
                if (pending != null) {
                    commentsListing.put(LazyThreadRestore.IDS, pending);
                    commentsListing.put(LazyThreadRestore.AGENT, userAgent == null ? "" : userAgent);
                    changed = true;
                } else {
                    changed |= restoreComments(children, userAgent);
                }
            }
            step = Diagnostics.traceElapsed(LOG_TAG, "thread comments", step);
            if (!changed) return body;
            RestoredAvatars.fill(request, things(response.optJSONObject(0)),
                    data == null ? null : data.optJSONArray("children"));
            step = Diagnostics.traceElapsed(LOG_TAG, "thread avatars", step);
            String restored = response.toString();
            Diagnostics.traceElapsed(LOG_TAG, "thread serialize", step);
            return restored;
        } catch (Exception error) {
            Log.w("MixSync", "Direct post restore failed", error);
            return body;
        }
    }

    private static boolean isArray(String json) {
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (!Character.isWhitespace(c) && c != '\uFEFF') return c == '[';
        }
        return false;
    }

    /** Restores the removed comments a load-more-comments response returns as a flat list. */
    static String restoreMoreChildren(String body, String userAgent, Request request) {
        try {
            long step = Diagnostics.tracing() ? SystemClock.elapsedRealtime() : 0;
            JSONObject response = new JSONObject(body);
            JSONObject json = response.optJSONObject("json");
            JSONObject data = json == null ? null : json.optJSONObject("data");
            JSONArray things = data == null ? null : data.optJSONArray("things");
            step = Diagnostics.traceElapsed(LOG_TAG, "more parse", step);
            JSONArray pending = LazyThreadRestore.eligible(request) ? prepareLazyComments(things) : null;
            if (pending != null) {
                data.put(LazyThreadRestore.IDS, pending);
                data.put(LazyThreadRestore.AGENT, userAgent == null ? "" : userAgent);
                return response.toString();
            }
            boolean changed = restoreComments(things, userAgent);
            step = Diagnostics.traceElapsed(LOG_TAG, "more comments", step);
            if (!changed) return body;
            RestoredAvatars.fill(request, things);
            step = Diagnostics.traceElapsed(LOG_TAG, "more avatars", step);
            String restored = response.toString();
            Diagnostics.traceElapsed(LOG_TAG, "more serialize", step);
            return restored;
        } catch (Exception error) {
            Log.w("MixSync", "More comments restore failed", error);
            return body;
        }
    }

    /** Restores the removed posts of a listing page that the feed's filter shows, in one archive request. */
    /** A null feed restores only the names of deleted accounts, for listings without a removal filter. */
    static String restoreListing(String body, String feed, String userAgent) {
        return restoreListing(body, feed, userAgent, false);
    }

    static String restoreListing(String body, String feed, String userAgent, boolean defer) {
        try {
            JSONObject listing = new JSONObject(body);
            if (!"Listing".equals(listing.optString("kind"))) return body;
            JSONObject data = listing.optJSONObject("data");
            JSONArray children = data == null ? null : data.optJSONArray("children");
            if (children == null) return body;
            List<JSONObject> removed = new ArrayList<>();
            List<JSONObject> authorless = new ArrayList<>();
            List<String> missing = new ArrayList<>();
            for (int i = 0; i < children.length(); i++) {
                JSONObject item = children.optJSONObject(i);
                JSONObject post = item == null || !"t3".equals(item.optString("kind"))
                        ? null : item.optJSONObject("data");
                String reason = post == null ? null : RemovalIndicator.reason(post, true);
                String id = post == null ? "" : post.optString("id");
                if (id.isEmpty()) continue;
                if (reason == null || feed == null || !UndeleteSettings.undeleteEnabled()) {
                    if (!deletedAuthor(post) || reason != null) continue;
                    authorless.add(post);
                } else {
                    RemovalIndicator.remember(id, reason);
                    if (!UndeleteSettings.allows(reason, feed)) continue;
                    removed.add(post);
                }
                if (!isCached("t3_" + id)) missing.add(id);
            }
            if (removed.isEmpty() && authorless.isEmpty()) return body;
            if (defer && !missing.isEmpty()) {
                listing.put(LazyFeedRestore.FEED, feed);
                listing.put(LazyFeedRestore.AGENT, userAgent);
                listing.put(LazyFeedRestore.IDS, new JSONArray(missing));
            } else if (!missing.isEmpty()) {
                long started = Diagnostics.tracing() ? SystemClock.elapsedRealtime() : 0;
                try {
                    storeAll("t3_", missing, ArcticShiftApi.postsByIds(missing, null, userAgent));
                } finally {
                    Diagnostics.traceElapsed(FEED_LOG_TAG, "feed restore posts", started);
                }
            }
            boolean changed = false;
            Set<String> lossy = new HashSet<>();
            for (JSONObject post : removed) {
                JSONObject archived = lookup("t3_" + post.optString("id"));
                // Archived already removed, a restore would only show an empty stub, so it is left out.
                if (RemovalIndicator.lossy(archived)) lossy.add(post.optString("id"));
                else if (archived != null) changed |= fill(post, archived, userAgent);
            }
            if (!lossy.isEmpty()) {
                JSONArray kept = new JSONArray();
                for (int i = 0; i < children.length(); i++) {
                    JSONObject item = children.optJSONObject(i);
                    JSONObject post = item == null ? null : item.optJSONObject("data");
                    if (post == null || !lossy.contains(post.optString("id"))) kept.put(item);
                }
                // Sync reports a page with no posts at all as an error, so a page of nothing else keeps them.
                if (kept.length() > 0) {
                    data.put("children", kept);
                    changed = true;
                }
            }
            for (JSONObject post : authorless) {
                JSONObject archived = lookup("t3_" + post.optString("id"));
                if (archived != null) changed |= fillAuthor(post, archived);
            }
            return changed || listing.has(LazyFeedRestore.FEED) ? listing.toString() : body;
        } catch (Exception error) {
            Log.w("MixSync", "Listing restore failed", error);
            return body;
        }
    }

    static String restoreMissing(String id, String userAgent, Request request) {
        try {
            long step = Diagnostics.tracing() ? SystemClock.elapsedRealtime() : 0;
            JSONObject post = postById(id, userAgent);
            step = Diagnostics.traceElapsed(LOG_TAG, "recover post", step);
            if (post == null) return null;
            post = new JSONObject(post.toString());
            // A notice is not a title: left out, the app keeps the one the post is already shown with.
            if (isRemoved(post.optString("title"))) post.remove("title");
            clearLinkPostNotice(post);
            PostPreviews.ensure(post);
            ArchiveMedia.stripKnown(post);
            ArchiveMedia.schedule(post, userAgent);
            post.put("name", "t3_" + id);
            post.put("archived", true);
            post.put("stickied", false);
            post.put("saved", false);
            post.put("clicked", false);
            post.put("likes", JSONObject.NULL);
            if (!post.has("is_self")) post.put("is_self", false);
            if (!post.has("over_18")) post.put("over_18", false);
            if (!post.has("hidden")) post.put("hidden", false);
            if (!post.has("locked")) post.put("locked", true);
            if (!post.has("num_comments")) post.put("num_comments", 0);
            if (!post.has("permalink")) {
                post.put("permalink", "/r/" + post.optString("subreddit")
                        + "/comments/" + id + "/");
            }
            RemovalIndicator.remember(id, RemovalIndicator.reason(post, true));

            step = Diagnostics.traceElapsed(LOG_TAG, "recover normalize", step);
            boolean defer = LazyThreadRestore.eligible(request) && post.optInt("num_comments") > 0;
            JSONArray comments = defer ? null : archivedTree(id, userAgent);
            step = Diagnostics.traceElapsed(LOG_TAG, "recover comments", step);
            if (comments == null) comments = new JSONArray();
            JSONArray posts = new JSONArray().put(new JSONObject().put("kind", "t3").put("data", post));
            RestoredAvatars.fill(request, posts, comments);
            step = Diagnostics.traceElapsed(LOG_TAG, "recover avatars", step);
            JSONArray response = new JSONArray();
            response.put(RedditListings.listing(posts, null));
            JSONObject commentListing = RedditListings.listing(comments, null);
            if (defer) commentListing.put(LazyThreadRestore.MISSING, userAgent == null ? "" : userAgent);
            response.put(commentListing);
            String restored = response.toString();
            Diagnostics.traceElapsed(LOG_TAG, "recover serialize", step);
            return restored;
        } catch (Exception error) {
            Log.w("MixSync", "Missing post recovery failed for " + id, error);
            return null;
        }
    }

    static JSONArray archivedTree(String id, String agent) throws Exception {
        JSONArray archivedComments = ArcticShiftApi.commentTree(id, agent);
        if (archivedComments == null) return null;
        JSONArray comments = new JSONArray();
        for (int i = 0; i < archivedComments.length(); i++) {
            JSONObject archived = archivedComments.optJSONObject(i);
            JSONObject data = archived == null ? null : archived.optJSONObject("data");
            if (data == null) continue;
            normalizeReplies(data);
            comments.put(new JSONObject().put("kind", "t1").put("data", data));
        }
        return comments;
    }

    private static JSONArray things(JSONObject listing) {
        JSONObject data = listing == null ? null : listing.optJSONObject("data");
        return data == null ? null : data.optJSONArray("children");
    }

    private static JSONObject child(JSONObject listing) {
        if (listing == null) return null;
        JSONObject data = listing.optJSONObject("data");
        JSONArray children = data == null ? null : data.optJSONArray("children");
        JSONObject child = children == null ? null : children.optJSONObject(0);
        return child == null ? null : child.optJSONObject("data");
    }

    private static boolean restorePost(JSONObject post, String userAgent) throws Exception {
        if (post == null) return false;
        String reason = RemovalIndicator.reason(post, true);
        String id = post.optString("id");
        if (reason == null) {
            boolean changed = false;
            if (post.optBoolean("archived") && UndeleteSettings.undeleteEnabled()) {
                changed = PostPreviews.ensure(post);
                changed |= ArchiveMedia.stripKnown(post);
                ArchiveMedia.schedule(post, userAgent);
            }
            if (id.isEmpty() || !deletedAuthor(post)) return changed;
            JSONObject archived = postById(id, userAgent);
            return archived != null && fillAuthor(post, archived) || changed;
        }
        if (id.isEmpty() || !UndeleteSettings.undeleteEnabled()) return false;
        RemovalIndicator.remember(id, reason);
        JSONObject archived = postById(id, userAgent);
        return archived != null && fill(post, archived, userAgent);
    }

    /** Fills the post's removed fields from its archived copy. */
    private static boolean fill(JSONObject post, JSONObject archived, String userAgent) throws Exception {
        boolean changed = restoreLink(post, archived);
        for (String field : new String[]{"selftext", "title", "author", "url", "thumbnail"}) {
            String original = post.optString(field);
            String replacement = archived.optString(field);
            if ((original.isEmpty() || isRemoved(original) || "default".equals(original)
                    || "self".equals(original)) && !replacement.isEmpty()
                    && !isRemoved(replacement)) {
                post.put(field, replacement);
                changed = true;
                if ("selftext".equals(field)) post.remove("selftext_html");
            }
        }
        changed |= clearLinkPostNotice(post);
        for (String field : new String[]{"preview", "gallery_data", "media_metadata",
                "media", "secure_media", "post_hint", "is_gallery"}) {
            if ((post.isNull(field) || !post.has(field)) && archived.has(field)
                    && !archived.isNull(field)) {
                post.put(field, archived.get(field));
                changed = true;
            }
        }
        // After the archived preview is copied in, as it may show Imgur's removal notice too.
        changed |= ImgurMedia.restoreRemovedVideoPreview(post, PostPreviews.link(post));
        changed |= PostPreviews.ensure(post);
        changed |= ArchiveMedia.stripKnown(post);
        ArchiveMedia.schedule(post, userAgent);
        return changed;
    }

    /** Restores only the name of an author who deleted their account, as the content was never removed. */
    private static boolean fillAuthor(JSONObject item, JSONObject archived) throws Exception {
        String author = archived.optString("author");
        if (author.isEmpty() || isRemoved(author)) return false;
        item.put("author", author);
        RemovalIndicator.markAuthorRestored(item.optString("id"));
        String fullname = archived.optString("author_fullname");
        if (!fullname.isEmpty() && item.optString("author_fullname").isEmpty()) {
            item.put("author_fullname", fullname);
        }
        return true;
    }

    /** Content intact but the account deleted, filled in only when Restore deleted usernames is on. */
    private static boolean deletedAuthor(JSONObject item) {
        return UndeleteSettings.restoreDeletedAuthors() && "[deleted]".equalsIgnoreCase(item.optString("author"));
    }

    /**
     * Reddit serves a removed link post as a text post holding only the notice, while the archived copy
     * still has the link it was.
     */
    private static boolean restoreLink(JSONObject post, JSONObject archived) throws Exception {
        String url = archived.optString("url");
        if (!post.optBoolean("is_self") || !archived.has("is_self") || archived.optBoolean("is_self")
                || url.isEmpty() || isRemoved(url)) return false;
        post.put("is_self", false);
        post.put("url", url);
        for (String field : new String[]{"domain", "post_hint", "url_overridden_by_dest"}) {
            if (archived.has(field) && !archived.isNull(field)) post.put(field, archived.get(field));
        }
        return true;
    }

    /** A link post had no body, so the notice is all its deletion left there. */
    private static boolean clearLinkPostNotice(JSONObject post) throws Exception {
        if (post.optBoolean("is_self") || !isRemoved(post.optString("selftext"))) return false;
        post.put("selftext", "");
        post.remove("selftext_html");
        return true;
    }

    private static JSONArray prepareLazyComments(JSONArray children) throws Exception {
        if (children == null) return null;
        List<JSONObject> removed = new ArrayList<>();
        List<JSONObject> kept = new ArrayList<>();
        collectRemovedComments(children, removed, kept, parents(children));
        if (removed.isEmpty()) return null;
        for (JSONObject comment : kept) {
            if ("DELETED".equals(comment.optString("collapsed_reason_code"))) comment.put("collapsed", false);
        }
        JSONArray ids = new JSONArray();
        for (JSONObject comment : removed) ids.put(comment.optString("id"));
        return ids;
    }

    static boolean restoreComments(JSONArray children, String userAgent) throws Exception {
        if (children == null) return false;
        List<JSONObject> removed = new ArrayList<>();
        List<JSONObject> kept = new ArrayList<>();
        collectRemovedComments(children, removed, kept, parents(children));
        boolean changed = false;
        // Shown as Reddit has it, so its replies keep their place. Collapsed, it would hide them.
        for (JSONObject comment : kept) {
            if ("DELETED".equals(comment.optString("collapsed_reason_code")) && comment.optBoolean("collapsed")) {
                comment.put("collapsed", false);
                changed = true;
            }
        }
        if (removed.isEmpty()) return changed;
        Map<String, JSONObject> archivedComments = archivedComments(removed, userAgent);
        for (JSONObject comment : removed) {
            JSONObject archived = archivedComments.get(comment.optString("id"));
            if (archived == null) continue;
            for (String field : COMMENT_FIELDS) {
                String original = comment.optString(field);
                String replacement = archived.optString(field);
                if ((original.isEmpty() || isRemoved(original)) && !replacement.isEmpty()
                        && !isRemoved(replacement)) {
                    comment.put(field, replacement);
                    changed = true;
                    if ("body".equals(field)) comment.remove("body_html");
                    if ("author".equals(field)) RemovalIndicator.markAuthorRestored(comment.optString("id"));
                }
            }
            if ("DELETED".equals(comment.optString("collapsed_reason_code"))) {
                comment.put("collapsed", false);
                changed = true;
            }
        }
        return changed;
    }

    private static Map<String, JSONObject> archivedComments(List<JSONObject> removed, String userAgent)
            throws Exception {
        Map<String, JSONObject> found = new HashMap<>();
        Set<String> missing = new LinkedHashSet<>();
        synchronized (cache) {
            for (JSONObject comment : removed) {
                String id = comment.optString("id");
                String key = "t1_" + id;
                if (isCached(key)) found.put(id, lookup(key));
                else missing.add(id);
            }
        }
        boolean tracing = Diagnostics.tracing();
        if (tracing) Diagnostics.trace(LOG_TAG, "archive comments candidates=" + removed.size()
                + " cached=" + found.size() + " missing=" + missing.size()
                + " namesOnly=" + !UndeleteSettings.undeleteEnabled());
        List<String> ids = new ArrayList<>(missing);
        for (int start = 0; start < ids.size(); start += COMMENT_BATCH_SIZE) {
            List<String> batch = ids.subList(start, Math.min(start + COMMENT_BATCH_SIZE, ids.size()));
            long started = tracing ? SystemClock.elapsedRealtime() : 0;
            JSONArray archived = null;
            try {
                archived = ArcticShiftApi.commentsByIds(batch, userAgent);
                found.putAll(storeAll("t1_", batch, archived));
            } finally {
                if (tracing) Diagnostics.trace(LOG_TAG, "archive comments requested=" + batch.size()
                        + " returned=" + (archived == null ? -1 : archived.length())
                        + " ms=" + (SystemClock.elapsedRealtime() - started));
            }
        }
        return found;
    }

    /**
     * Sorts a thread's removed comments into those to restore and those its comment filters leave
     * as Reddit has them. The latter are only shown when they have replies.
     */
    private static void collectRemovedComments(JSONArray children, List<JSONObject> removed,
                                               List<JSONObject> kept, Set<String> flatParents) {
        for (int i = 0; i < children.length(); i++) {
            JSONObject item = children.optJSONObject(i);
            if (item == null || !"t1".equals(item.optString("kind"))) continue;
            JSONObject data = item.optJSONObject("data");
            if (data == null) continue;
            String id = data.optString("id");
            JSONObject replies = data.optJSONObject("replies");
            JSONObject listing = replies == null ? null : replies.optJSONObject("data");
            JSONArray repliesChildren = listing == null ? null : listing.optJSONArray("children");
            String reason = RemovalIndicator.reason(data, false);
            if (reason != null && !id.isEmpty() && UndeleteSettings.undeleteEnabled()) {
                RemovalIndicator.remember(id, reason);
                boolean answered = repliesChildren != null && repliesChildren.length() > 0
                        || flatParents.contains("t1_" + id);
                if (answered) RemovalIndicator.markAnswered(id);
                // Comments the thread's filters hide are not fetched.
                if (UndeleteSettings.allowsComment(reason, data.optString("link_id"))) removed.add(data);
                else if (answered) kept.add(data);
            } else if (reason == null && deletedAuthor(data) && !id.isEmpty()) {
                // Only the author's name is missing. Restoring fills placeholders, so the text stays.
                removed.add(data);
            }
            if (repliesChildren != null) collectRemovedComments(repliesChildren, removed, kept, flatParents);
        }
    }

    /** Parents named by a flat list of comments, as load-more returns them. */
    private static Set<String> parents(JSONArray things) {
        Set<String> parents = new HashSet<>();
        for (int i = 0; i < things.length(); i++) {
            JSONObject item = things.optJSONObject(i);
            JSONObject data = item == null ? null : item.optJSONObject("data");
            String parent = data == null ? "" : data.optString("parent_id");
            if (parent.startsWith("t1_")) parents.add(parent);
        }
        return parents;
    }

    private static void normalizeReplies(JSONObject comment) throws Exception {
        if (!comment.has("replies") || comment.isNull("replies")) {
            comment.put("replies", "");
        } else {
            JSONObject replies = comment.optJSONObject("replies");
            JSONObject data = replies == null ? null : replies.optJSONObject("data");
            JSONArray children = data == null ? null : data.optJSONArray("children");
            if (children != null) {
                for (int i = 0; i < children.length(); i++) {
                    JSONObject child = children.optJSONObject(i);
                    if (child != null && child.optJSONObject("data") != null) {
                        normalizeReplies(child.getJSONObject("data"));
                    }
                }
            }
        }
        if (!comment.has("saved")) comment.put("saved", false);
        if (!comment.has("locked")) comment.put("locked", true);
        if (!comment.has("controversiality")) comment.put("controversiality", 0);
        if (!comment.has("score_hidden")) comment.put("score_hidden", false);
        if (!comment.has("likes")) comment.put("likes", JSONObject.NULL);
        RemovalIndicator.remember(comment.optString("id"), RemovalIndicator.reason(comment, false));
    }

    private static JSONObject postById(String id, String userAgent) throws Exception {
        if (isCached("t3_" + id)) return lookup("t3_" + id);
        JSONArray posts = ArcticShiftApi.postsByIds(Collections.singleton(id), null, userAgent);
        if (posts == null) return null;
        JSONObject post = null;
        for (int i = 0; i < posts.length(); i++) {
            JSONObject candidate = posts.optJSONObject(i);
            if (candidate != null && id.equals(candidate.optString("id"))) {
                post = candidate;
                break;
            }
        }
        if (posts.length() == 0 || post != null) store("t3_" + id, post);
        return post;
    }

    private static boolean isCached(String key) {
        synchronized (cache) {
            CacheEntry entry = cache.get(key);
            if (entry == null) return false;
            if (entry.data != null || SystemClock.elapsedRealtime() < entry.expiresAt) return true;
            cache.remove(key);
            return false;
        }
    }

    private static JSONObject lookup(String key) {
        synchronized (cache) {
            CacheEntry entry = cache.get(key);
            return entry == null ? null : entry.data;
        }
    }

    /** Caches the archive's answer for each requested id, remembering the ones it lacks too. */
    private static Map<String, JSONObject> storeAll(String prefix, List<String> ids, JSONArray archived) {
        if (archived == null) return Collections.emptyMap();
        Map<String, JSONObject> found = new HashMap<>();
        for (int i = 0; i < archived.length(); i++) {
            JSONObject candidate = archived.optJSONObject(i);
            if (candidate != null) found.put(candidate.optString("id"), candidate);
        }
        for (String id : ids) store(prefix + id, found.get(id));
        return found;
    }

    private static void store(String key, JSONObject data) {
        synchronized (cache) {
            cache.put(key, new CacheEntry(data, SystemClock.elapsedRealtime() + MISS_TTL_MS));
        }
    }

    /**
     * Whether the text is where the content was, rather than the content: the bracketed notices Reddit,
     * and the archives that copy Reddit, leave behind.
     */
    private static boolean isRemoved(String text) {
        String lower = text.toLowerCase(java.util.Locale.ROOT);
        if ("[deleted]".equals(lower) || "[removed]".equals(lower)) return true;
        if (!lower.startsWith("[") || !lower.endsWith("]")) return false;
        String notice = lower.substring(1, lower.length() - 1).trim();
        return notice.startsWith("removed by ") || notice.startsWith("deleted by ");
    }

    private static final class CacheEntry {
        final JSONObject data;
        final long expiresAt;

        CacheEntry(JSONObject data, long expiresAt) {
            this.data = data;
            this.expiresAt = expiresAt;
        }
    }
}
