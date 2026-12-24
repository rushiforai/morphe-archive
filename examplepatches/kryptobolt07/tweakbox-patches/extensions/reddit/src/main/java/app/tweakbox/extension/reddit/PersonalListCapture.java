package app.tweakbox.extension.reddit;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import okhttp3.Response;

/** Observe only Reddit's signed-in replies. Never issue another request or store a request/header. */
final class PersonalListCapture {
    static boolean isPrefetch(JSONObject vars) {
        return vars != null && "PREFETCH".equalsIgnoreCase(vars.optString("pdpUseCase", ""));
    }

    static boolean enabled(String op) {
        if ("SavedPostsFeedSdui".equals(op) || "SavedComments".equals(op)
                || "UpdatePostSaveState".equals(op) || "UpdateCommentSaveState".equals(op)) {
            return PersonalListOptions.active(PersonalLists.SAVED);
        }
        String feedList = PersonalListPages.listForOperation(op);
        if (feedList != null) return PersonalListOptions.active(feedList);
        if ("UpdatePostVoteState".equals(op)) {
            return PersonalListOptions.active(PersonalLists.UPVOTED)
                    || PersonalListOptions.active(PersonalLists.DOWNVOTED);
        }
        if ("UpdatePostHideState".equals(op)) return PersonalListOptions.active(PersonalLists.HIDDEN);
        if ("PostsByIds".equals(op)) return PersonalListOptions.active(PersonalLists.HISTORY);
        return ("AdaptivePDP".equals(op) || "AdaptivePDPFull".equals(op)
                || "AdaptivePDPTruncated".equals(op)) && (PersonalListOptions.indexed(PersonalLists.HISTORY)
                || PersonalListOptions.enabled(PersonalLists.ARCHIVED) && PersonalListOptions.enabled(PersonalLists.AUTO_SAVE)
                && PersonalListOptions.indexed(PersonalLists.SAVED));
    }

    private static boolean noErrors(JSONObject result) {
        return result.isNull("errors")
                || result.optJSONArray("errors") != null && result.optJSONArray("errors").length() == 0;
    }

    static String unsavedId(String op, JSONObject vars, JSONObject data) { return saveChange(op, vars, data, "NONE"); }

    /** The post or comment whose save state Reddit confirmed as {@code state} (SAVED or NONE), or null. */
    static String saveChange(String op, JSONObject vars, JSONObject data, String state) {
        boolean comment = "UpdateCommentSaveState".equals(op);
        if (!comment && !"UpdatePostSaveState".equals(op)) return null;
        JSONObject input = vars.optJSONObject("input");
        JSONObject result = data.optJSONObject(comment ? "updateCommentSaveState" : "updatePostSaveState");
        if (input == null || !state.equals(input.optString("saveState")) || result == null
                || !result.optBoolean("ok") || !noErrors(result)) return null;
        String id = input.optString(comment ? "commentId" : "postId");
        return id.matches(comment ? "t1_[a-z0-9]{1,13}" : "t3_[a-z0-9]{1,13}") ? id : null;
    }

    static String[] confirmedVote(String op, JSONObject vars, JSONObject data) {
        if (!"UpdatePostVoteState".equals(op) || vars == null || data == null) return null;
        JSONObject input = vars.optJSONObject("input");
        JSONObject result = data.optJSONObject("updatePostVoteState");
        if (input == null || result == null || !result.optBoolean("ok") || !noErrors(result)) return null;
        String postId = input.optString("postId");
        String voteState = input.optString("voteState");
        if (!postId.matches("t3_[a-z0-9]{1,13}")) return null;
        if (!"UP".equals(voteState) && !"DOWN".equals(voteState) && !"NONE".equals(voteState)) return null;
        return new String[]{postId, voteState};
    }

    static String[] confirmedHide(String op, JSONObject vars, JSONObject data) {
        if (!"UpdatePostHideState".equals(op) || vars == null || data == null) return null;
        JSONObject input = vars.optJSONObject("input");
        JSONObject result = data.optJSONObject("updatePostHideState");
        if (input == null || result == null || !result.optBoolean("ok") || !noErrors(result)) return null;
        String postId = input.optString("postId");
        String hideState = input.optString("hideState");
        if (!postId.matches("t3_[a-z0-9]{1,13}")) return null;
        if (!"HIDDEN".equals(hideState) && !"NONE".equals(hideState)) return null;
        return new String[]{postId, hideState};
    }

    static void observe(String owner, String op, JSONObject vars, Response response, long revision) {
        if (owner == null || vars == null || !owner.equals(PersonalLists.owner())) return;
        try {
            JSONObject reply = RecoveryInterceptor.readJson(response);
            JSONObject data = reply == null ? null : reply.optJSONObject("data");
            if (data == null || !reply.isNull("errors")
                    && (reply.optJSONArray("errors") == null || reply.optJSONArray("errors").length() != 0)) return;
            if (op.startsWith("Update")) {
                if ("UpdatePostVoteState".equals(op)) {
                    String[] vote = confirmedVote(op, vars, data);
                    if (vote != null) PersonalLists.voteChanged(owner, vote[0], vote[1]);
                } else if ("UpdatePostHideState".equals(op)) {
                    String[] hide = confirmedHide(op, vars, data);
                    if (hide != null) PersonalLists.hideChanged(owner, hide[0], hide[1]);
                } else {
                    String id = unsavedId(op, vars, data);
                    if (id != null) PersonalLists.unsaved(owner, id);
                    // The pages already read end before the new item, so the next search starts from the top.
                    else if (saveChange(op, vars, data, "SAVED") != null) SavedPages.reset();
                }
                return;
            }
            String feedList = PersonalListPages.listForOperation(op);
            if (feedList != null) {
                JSONObject connection = PersonalListPages.connectionOf(data, feedList);
                List<ListRecord> rows = PersonalListPages.parseEdges(connection);
                String after = vars.isNull("after") ? "" : vars.optString("after", "");
                if (PersonalListOptions.indexed(owner, feedList)) {
                    PersonalLists.store(owner, feedList, rows, !after.isEmpty());
                } else if (PersonalListOptions.active(owner, feedList)) {
                    PersonalSessionStore.store(owner, feedList, rows, !after.isEmpty());
                }
                if (connection != null && connection.optJSONArray("edges") != null) {
                    PersonalListPages.current(feedList).observe(owner, after, connection, rows.size());
                }
                return;
            }
            if ("PostsByIds".equals(op)) {
                if (revision != PersonalLists.historyRevision()) return;
                JSONArray posts = data.optJSONArray("postsInfoByIds");
                for (int i = 0; posts != null && i < posts.length(); i++) {
                    JSONObject node = posts.optJSONObject(i);
                    if (node == null || node.optBoolean("tweakboxArchive")) continue;
                    ListRecord row = ListRecord.history(node);
                    if (row != null) PersonalLists.detail(owner, row.id, row, revision);
                }
            } else if (op.startsWith("AdaptivePDP")) {
                if (isPrefetch(vars)) return;
                JSONObject post = data.optJSONObject("postInfoById");
                String id = vars.optString("postId", "");
                if (post != null && id.equals(post.optString("id")) && vars.isNull("after")
                        && (!post.isNull("title") || !post.isNull("postTitle")) && id.matches("t3_[a-z0-9]{1,13}")) {
                    if (post.optBoolean("tweakboxArchive")) {
                        if (!PersonalListOptions.enabled(PersonalLists.ARCHIVED)) return;
                        JSONObject raw = Archive.session().cachedPost(id);
                        if (raw == null || !ThreadRecovery.allowed(raw) || !NsfwPolicy.visible(raw)) return;
                        ListRecord row = ListRecord.archived(raw);
                        if (row == null || !id.equals(row.id) || row.adult && !NsfwPolicy.allowed()) return;
                        if (PersonalListOptions.indexed(owner, PersonalLists.HISTORY)) {
                            PersonalLists.archivedOpen(owner, row, revision);
                        }
                        if (PersonalListOptions.enabled(PersonalLists.AUTO_SAVE)
                                && PersonalListOptions.indexed(owner, PersonalLists.SAVED)) {
                            PersonalLists.store(owner, PersonalLists.SAVED, java.util.Collections.singletonList(row), false);
                        }
                    } else if (PersonalListOptions.indexed(owner, PersonalLists.HISTORY)) {
                        ListRecord detail = ListRecord.history(post);
                        if (detail != null) PersonalLists.detail(owner, id, detail, revision);
                        PersonalLists.detail(owner, id, null, revision);
                    }
                }
            } else {
                boolean comments = "SavedComments".equals(op);
                JSONObject parent = data.optJSONObject(comments ? "identity" : "savedV3");
                JSONObject connection = parent == null ? null : parent.optJSONObject(comments ? "savedComments" : "elements");
                JSONArray edges = connection == null ? null : connection.optJSONArray("edges");
                List<ListRecord> rows = new ArrayList<>();
                for (int i = 0; edges != null && i < edges.length(); i++) {
                    JSONObject edge = edges.optJSONObject(i);
                    ListRecord row = edge == null ? null : ListRecord.saved(edge.optJSONObject("node"), comments);
                    if (row != null) rows.add(row);
                }
                String after = vars.isNull("after") ? "" : vars.optString("after", "");
                if (PersonalListOptions.indexed(owner, PersonalLists.SAVED)) {
                    PersonalLists.store(owner, PersonalLists.SAVED, rows, !after.isEmpty());
                } else if (PersonalListOptions.active(owner, PersonalLists.SAVED)) {
                    PersonalSessionStore.store(owner, PersonalLists.SAVED, rows, !after.isEmpty());
                }
                if (edges != null) {
                    SavedPages.current().observe(owner, comments, after, connection, rows.size());
                }
            }
        } catch (java.io.IOException | RuntimeException failure) {
            Log.w("Tweakbox", "List projection unavailable");
        }
    }
}
