package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.DetailedComments.*;

import android.util.Log;
import okhttp3.Interceptor;
import okhttp3.Request;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/** Fetches missing comment context under one deadline and publishes only to the active session. */
final class CommentEnrichment {
    private static final ExecutorService ENRICH_POOL = DetailedComments.daemonPool("tweakbox-comment-enrich", 3);

    private CommentEnrichment() {}

    static void load(Interceptor.Chain chain, Request request, JSONObject vars, JSONObject data, Archive session) {

        try {
            String authorHint = ProfileRecovery.username(vars);
            List<String> commentIds = new ArrayList<>();
            Set<String> postIds = new LinkedHashSet<>();
            CommentProjection.collectIds(data, commentIds, postIds);
            if (commentIds.isEmpty()) return;

            Map<String, String> knownParents = new HashMap<>();
            Map<String, JSONObject> cachedArchive = session.knownComments(commentIds);
            if (cachedArchive != null) {
                for (Map.Entry<String, JSONObject> item : cachedArchive.entrySet()) {
                    JSONObject row = item.getValue();
                    String parent = row == null ? "" : row.optString("parent_id", "");
                    if (!parent.isEmpty()) knownParents.put(item.getKey(), parent);
                }
            }

            long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(ENRICH_TIMEOUT_MS);
            Future<JSONObject> liveFuture = submit(ENRICH_POOL, () -> fetchLiveComments(chain, request, commentIds));
            Future<JSONObject> postsFuture = postIds.isEmpty() ? null
                    : submit(ENRICH_POOL, () -> fetchPosts(chain, request, postIds));
            boolean needsParentLookup = authorHint != null && knownParents.size() < commentIds.size();
            Future<JSONObject> searchFuture = !needsParentLookup ? null
                    : submit(ENRICH_POOL, () -> fetchSearchComments(chain, request, authorHint));

            JSONObject liveComments = await(liveFuture, deadline);
            JSONObject postsData = await(postsFuture, deadline);
            JSONObject searchData = await(searchFuture, deadline);

            Set<String> parentCommentIds = CommentProjection.collectParentCommentIds(commentIds, searchData, knownParents);
            JSONObject parentComments = null;
            if (!parentCommentIds.isEmpty() && System.nanoTime() < deadline) {
                Future<JSONObject> parentFuture = submit(ENRICH_POOL,
                        () -> fetchLiveComments(chain, request, new ArrayList<>(parentCommentIds)));
                parentComments = await(parentFuture, deadline);
            }

            if (!enabled() || Archive.session() != session) return;
            Map<String, Entry> merged = CommentProjection.merge(data, authorHint, liveComments, postsData,
                    searchData, parentComments, knownParents);
            if (!merged.isEmpty()) {
                Map<String, String> missingSubIds = collectMissingSubredditIds(postsData, searchData, merged);
                if (!missingSubIds.isEmpty() && System.nanoTime() < deadline) {
                    AuthorIcons.forRequest(chain, request).prefetchCommunityIds(missingSubIds);
                }
                Set<String> owners = new LinkedHashSet<>();
                for (Entry entry : merged.values()) {
                    String owner = ArchiveModel.profileOwner(entry.subreddit);
                    if (owner != null) owners.add(owner);
                }
                if (!owners.isEmpty() && System.nanoTime() < deadline) AuthorIcons.forRequest(chain, request).prefetch(owners);
                for (Entry entry : merged.values()) {
                    CommentCommunities.remember(entry.commentId, entry.subreddit);
                    if (entry.subreddit != null && !entry.subreddit.isEmpty()
                            && entry.subredditIcon != null && !entry.subredditIcon.isEmpty()) {
                        AuthorIcons.rememberIcon(entry.subreddit, entry.subredditIcon);
                    }
                }
                putEntries(merged);
            }
        } catch (Exception failure) {
            if (failure instanceof InterruptedException) Thread.currentThread().interrupt();
            Log.w(LOG_TAG, "Comment enrichment skipped (" + failure.getClass().getSimpleName() + ")");
        }
    }

    /** Reddit's own records of these comments, or null when they do not arrive in time. */
    static JSONObject comments(AuthorIcons lookups, List<String> ids) {
        Future<JSONObject> read = submit(ENRICH_POOL, () -> lookups.query("LiveCommentsByIds",
                ProfileSearch.personalCommentsQuery(), liveComments(ids)));
        try {
            return await(read, System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(ENRICH_TIMEOUT_MS));
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    private static JSONObject fetchLiveComments(Interceptor.Chain chain, Request request, List<String> ids)
            throws Exception {
        return SavedPages.query(chain, request, "LiveCommentsByIds", ProfileSearch.personalCommentsQuery(), liveComments(ids));
    }

    private static JSONObject liveComments(List<String> ids) throws org.json.JSONException {
        return new JSONObject()
                .put("ids", new JSONArray(ids))
                .put("includePremiumAvatarTreatment", false)
                .put("commentAnnotationTypes", new JSONArray());
    }

    private static JSONObject fetchPosts(Interceptor.Chain chain, Request request, Set<String> ids)
            throws Exception {
        JSONObject vars = new JSONObject()
                .put("ids", new JSONArray(ids))
                .put("includeSubredditInPosts", true)
                .put("includeDeletedPosts", true);
        return SavedPages.query(chain, request, "PostsByIds", ProfileSearch.personalPostsQuery(), vars);
    }

    private static JSONObject fetchSearchComments(Interceptor.Chain chain, Request request, String author)
            throws Exception {
        String hash = searchCommentsQuery();
        if (hash == null || hash.isEmpty()) return null;
        JSONObject vars = new JSONObject()
                .put("query", "author:\"" + author + "\"")
                .put("productSurface", "android")
                .put("pageSize", 50)
                .put("sort", "NEW")
                .put("afterCursor", JSONObject.NULL);
        return SavedPages.query(chain, request, "SearchComments", hash, vars);
    }

    private static <T> Future<T> submit(ExecutorService pool, java.util.concurrent.Callable<T> work) {
        try {
            return pool.submit(work);
        } catch (java.util.concurrent.RejectedExecutionException busy) {
            return null;
        }
    }

    private static <T> T await(Future<T> future, long deadline) throws InterruptedException {
        if (future == null) return null;
        try {
            return future.get(Math.max(0L, deadline - System.nanoTime()), TimeUnit.NANOSECONDS);
        } catch (java.util.concurrent.TimeoutException | java.util.concurrent.ExecutionException ignored) {
            return null;
        }
    }

    private static Map<String, String> collectMissingSubredditIds(JSONObject postsData, JSONObject searchData,
                                                                Map<String, Entry> merged) {
        Map<String, String> missing = new LinkedHashMap<>();
        Map<String, JSONObject> postsById = CommentProjection.indexById(postsData, "postsInfoByIds");
        Map<String, JSONObject> searchById = CommentProjection.indexSearchComments(searchData);
        for (Entry entry : merged.values()) {
            if (entry.subredditIcon != null && !entry.subredditIcon.isEmpty()) continue;
            if (entry.subreddit != null && !SubredditPicker.iconUrl(entry.subreddit).isEmpty()) continue;
            JSONObject post = postsById.get(entry.postId);
            JSONObject sub = post == null ? null : post.optJSONObject("subreddit");
            if (sub == null) {
                JSONObject search = searchById.get(entry.commentId);
                JSONObject sPost = search == null ? null : search.optJSONObject("postInfo");
                sub = sPost == null ? null : sPost.optJSONObject("subreddit");
            }
            if (sub == null) continue;
            String subId = sub.optString("id", "");
            if (subId.startsWith("t5_")) {
                String name = CommentProjection.firstNonEmpty(entry.subreddit, CommentProjection.nullableString(sub, "name"));
                if (name != null && !name.isEmpty()) missing.put(subId, name);
            }
        }
        return missing;
    }
}
