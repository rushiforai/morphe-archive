package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Opens posts Reddit no longer serves (banned or private communities, deleted posts) on Reddit's own post page:
 * fills the post lookups, the page header and the comment list that Reddit leaves empty, from the archive
 * (ADR 0019). Live posts pass unchanged.
 */
final class ArchivePages {
    private ArchivePages() {}

    static final String POSTS = "PostsByIds";
    static final String PAGE = "AdaptivePDP", COMMENTS = "PostComments";
    /**
     * Home's post lookups ({@code HomeFeedPostsByIds}) stay Reddit's: Home leaves out posts on purpose (blocked,
     * hidden, muted), and waiting on the archive there made Reddit drop whole chunks of Home.
     */
    static final Set<String> OPERATIONS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            POSTS, PAGE, COMMENTS)));

    static boolean enabled() {
        return ExtraFeatures.archive() && (ExtraFeatures.read(ExtraFeatures.COMMUNITIES)
                || ExtraFeatures.read(ExtraFeatures.RECOVER_THREADS) || ExtraFeatures.read(ExtraFeatures.DISCOVER));
    }

    /** Fills what Reddit left empty in {@code data}. True when anything changed. Blocks: never on the main thread. */
    static boolean apply(Archive archive, String op, JSONObject variables, JSONObject data, AuthorIcons icons)
            throws Exception {
        if (variables == null || data == null || !archive.active()) return false;
        switch (op) {
            case POSTS:
                return posts(archive, variables, data, icons);
            case PAGE:
                return page(archive, variables, data);
            case COMMENTS:
                return comments(archive, variables, data, icons);
            default:
                return false;
        }
    }

    /** The archive's record of a post if it may be shown, else null. */
    private static JSONObject record(Archive archive, String fullname) {
        Map<String, JSONObject> found = archive.byIds(Archive.Kind.POST, Collections.singletonList(fullname));
        JSONObject record = found.get(fullname);
        return record != null && NsfwPolicy.visible(record) && ThreadRecovery.allowed(record) ? record : null;
    }

    static ArchiveModel.Where where(Archive archive, JSONObject record) {
        String subId = record.optString("subreddit_id", "");
        String subName = record.optString("subreddit", "");
        JSONObject meta = AuthorIcons.community(subId);
        if (meta == null) meta = AuthorIcons.community(subName);
        if (meta == null) meta = archive.knownCommunity(subName);
        String icon = null, color = null;
        if (meta != null) {
            icon = ActivityCards.sanitizeRedditUrl(meta.optString("community_icon", ""));
            if (icon.isEmpty()) icon = ActivityCards.sanitizeRedditUrl(meta.optString("icon_img", ""));
            if (icon.isEmpty()) icon = null;
            color = ActivityCards.validHex(meta.optString("primary_color", ""));
            if (color == null) color = ActivityCards.validHex(meta.optString("key_color", ""));
        }
        return ArchiveModel.Where.of(record, icon, color);
    }

    /**
     * True when Reddit has no post at {@code i}: null, or the bare placeholder it returns for a deleted post
     * ({@code DeletedProfilePost}, {@code DeletedSubredditPost}). A recovered card whose post stays a placeholder has
     * nothing in Reddit's link cache, so tapping its header shows "Sorry, please try again later".
     */
    static boolean absent(JSONArray posts, int i) {
        if (posts.isNull(i)) return true;
        JSONObject post = posts.optJSONObject(i);
        String type = post == null ? "" : post.optString("__typename");
        return "DeletedProfilePost".equals(type) || "DeletedSubredditPost".equals(type);
    }

    private static boolean posts(Archive archive, JSONObject variables, JSONObject data, AuthorIcons icons)
            throws Exception {
        JSONArray ids = variables.optJSONArray("ids");
        JSONArray posts = data.optJSONArray("postsInfoByIds");
        if (ids == null || posts == null || ids.length() != posts.length()) return false;
        List<String> missing = new ArrayList<>();
        for (int i = 0; i < ids.length(); i++) {
            String id = ids.optString(i);
            if (absent(posts, i) && id.matches("t3_[a-z0-9]{1,13}")) missing.add(id);
        }
        if (missing.isEmpty()) return false;
        Map<String, JSONObject> found = archive.byIds(Archive.Kind.POST, missing);
        if (found.isEmpty() || !archive.active()) return false;
        Set<String> authors = new LinkedHashSet<>();
        for (JSONObject record : found.values()) authors.add(record.optString("author"));
        icons.prefetch(authors);
        java.util.Map<String, String> communities = new java.util.LinkedHashMap<>();
        for (JSONObject record : found.values()) {
            String subId = record.optString("subreddit_id", "");
            String name = record.optString("subreddit", "");
            if (subId.matches("t5_[a-z0-9]{1,13}") && archive.activity.archivedCommunity(name) == null) {
                communities.put(subId, name);
            }
        }
        icons.prefetchCommunityIds(communities);
        boolean changed = false;
        for (int i = 0; i < ids.length(); i++) {
            if (!absent(posts, i)) continue;
            JSONObject record = found.get(ids.optString(i));
            if (record == null || !NsfwPolicy.visible(record) || !ThreadRecovery.allowed(record)) continue;
            JSONObject post = ArchiveModel.post(record, where(archive, record), icons);
            if (post == null) continue;
            post.put("tweakboxArchive", true);
            posts.put(i, post);
            ActivityBadges.mark(post.getString("id"), ActivityBadges.Kind.ARCHIVE);
            changed = true;
        }
        return changed;
    }

    private static boolean page(Archive archive, JSONObject variables, JSONObject data) throws JSONException {
        String fullname = variables.optString("postId");
        if (!data.isNull("postInfoById") || !fullname.matches("t3_[a-z0-9]{1,13}")) return false;
        JSONObject record = record(archive, fullname);
        JSONObject page = record == null ? null : ArchiveModel.pagePost(record, where(archive, record));
        if (page == null) return false;
        data.put("postInfoById", page.put("tweakboxArchive", true));
        return true;
    }

    private static boolean comments(Archive archive, JSONObject variables, JSONObject data, AuthorIcons icons)
            throws Exception {
        String fullname = variables.optString("id");
        if (!data.isNull("postInfoById") || !fullname.matches("t3_[a-z0-9]{1,13}")
                || !variables.isNull("after") && !variables.optString("after").isEmpty()) return false;
        JSONObject record = record(archive, fullname);
        if (record == null) return false;
        ArchiveModel.Where where = where(archive, record);
        ArchiveComments.Held held = ArchiveComments.begin(fullname, record, where);
        JSONObject forest = held.page(source(archive), 0, ArchiveComments.depth(variables), icons);
        if (!archive.active()) return false;
        if (forest == null) {
            // A temporary comment outage must not invalidate an already recovered detail page.
            int count = Math.max(0, record.optInt("num_comments"));
            JSONArray rows = new JSONArray();
            if (count > 0) rows.put(ArchiveModel.moreTree(count, 0, ArchiveComments.cursor(fullname, 0), null, false));
            forest = ArchiveModel.forestOf(rows, count, count > 0);
        }
        mark(forest);
        data.put("postInfoById", ArchiveModel.commentsPage(record, where, forest));
        return true;
    }

    private static ArchiveComments.Source source(Archive archive) {
        return (post, from) -> archive.threadFrom(post, from, ArchiveComments.CHUNK_PAGES);
    }

    private static void mark(JSONObject forest) throws JSONException {
        JSONArray trees = forest.getJSONArray("trees");
        for (int i = 0; i < trees.length(); i++) {
            JSONObject node = trees.getJSONObject(i).optJSONObject("node");
            if (node != null) ActivityBadges.mark(node.getString("id"), ActivityBadges.Kind.ARCHIVE);
        }
    }

    // ---- Paging answered here --------------------------------------------------------------------------------------

    /** The op that opens "Continue this thread". */
    static final String THREAD = "GetCommentByIdWithChildren";

    /**
     * True when this request is answered here and never reaches Reddit: a comment page behind one of our cursors, or
     * "Continue this thread" for a comment of an archived thread we showed.
     */
    static boolean local(String op, JSONObject variables) {
        if (variables == null) return false;
        if (COMMENTS.equals(op)) return ArchiveComments.isLocal(variables.optString("after", null));
        return THREAD.equals(op) && enabled() && variables.optString("id").startsWith("t1_")
                && ArchiveComments.owner(variables.optString("id")) != null;
    }

    /** The {@code data} for a request {@link #local} accepted. Blocks: never on the main thread. Never null. */
    static JSONObject answer(Archive archive, String op, JSONObject variables, AuthorIcons icons)
            throws JSONException {
        String id = variables.optString("id");
        int depth = ArchiveComments.depth(variables);
        if (THREAD.equals(op)) {
            ArchiveComments.Held held = ArchiveComments.owner(id);
            JSONObject forest = held == null ? null : held.subtree(id, true, depth, icons);
            if (forest == null) {
                return new JSONObject().put("commentById", JSONObject.NULL);
            }
            mark(forest);
            JSONObject info = ArchiveModel.commentsPage(held.post, held.where, forest);
            info.remove("commentForest");
            info.remove("commentCount");
            return new JSONObject().put("commentById", new JSONObject().put("__typename", "Comment").put("id", id)
                    .put("postInfo", info).put("children", forest));
        }
        String after = variables.optString("after");
        JSONObject forest = null;
        ArchiveComments.Held held = null;
        if (enabled() && archive != null && archive.active() && id.matches("t3_[a-z0-9]{1,13}")) {
            held = ArchiveComments.cached(id);
            if (held == null) {
                JSONObject record = record(archive, id);
                if (record != null) held = ArchiveComments.begin(id, record, where(archive, record));
            }
        }
        if (held != null && after.startsWith(ArchiveComments.CURSOR)) {
            int offset = ArchiveComments.cursorOffset(after);
            if (id.equals(ArchiveComments.cursorPost(after)) && offset >= 0) {
                forest = held.page(source(archive), offset, depth, icons);
            }
        } else if (held != null && after.startsWith(ArchiveComments.DEEP)) {
            forest = held.subtree(after.substring(ArchiveComments.DEEP.length()), false, depth, icons);
        }
        if (forest == null && enabled() && archive != null && archive.active()
                && after.startsWith(ArchiveComments.CURSOR) && id.equals(ArchiveComments.cursorPost(after))) {
            forest = ArchiveComments.retry(after);
            if (held == null) {
                return new JSONObject().put("postInfoById", ArchiveModel.commentsPage(
                        new JSONObject().put("id", id.substring(3)), null, forest));
            }
        }
        if (forest == null) {
            JSONObject post = held != null ? held.post : new JSONObject().put("id", id.startsWith("t3_") ? id.substring(3) : "0");
            return new JSONObject().put("postInfoById", ArchiveModel.commentsPage(post, held == null ? null
                    : held.where, ArchiveModel.forestOf(new JSONArray(), 0, false)));
        }
        mark(forest);
        return new JSONObject().put("postInfoById", ArchiveModel.commentsPage(held.post, held.where, forest));
    }
}
