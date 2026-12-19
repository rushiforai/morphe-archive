package app.tweakbox.extension.reddit;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import okhttp3.Response;

/** Observe only Reddit's signed-in replies. Never issue another request or store a request/header. */
final class PersonalListCapture {
    private PersonalListCapture() {}

    static boolean enabled(String op) {
        if ("SavedPostsFeedSdui".equals(op) || "SavedComments".equals(op)
                || "UpdatePostSaveState".equals(op) || "UpdateCommentSaveState".equals(op)) return PersonalListOptions.enabled(PersonalLists.SAVED);
        if ("PostsByIds".equals(op)) return PersonalListOptions.enabled(PersonalLists.HISTORY);
        return ("AdaptivePDP".equals(op) || "AdaptivePDPFull".equals(op)
                || "AdaptivePDPTruncated".equals(op)) && (PersonalListOptions.enabled(PersonalLists.HISTORY)
                || PersonalListOptions.enabled(PersonalLists.ARCHIVED) && PersonalListOptions.enabled(PersonalLists.AUTO_SAVE)
                && PersonalListOptions.enabled(PersonalLists.SAVED));
    }

    static String unsavedId(String op, JSONObject vars, JSONObject data) {
        boolean comment = "UpdateCommentSaveState".equals(op);
        if (!comment && !"UpdatePostSaveState".equals(op)) return null;
        JSONObject input = vars.optJSONObject("input");
        JSONObject result = data.optJSONObject(comment ? "updateCommentSaveState" : "updatePostSaveState");
        if (input == null || !"NONE".equals(input.optString("saveState")) || result == null
                || !result.optBoolean("ok") || !result.isNull("errors")
                && (result.optJSONArray("errors") == null || result.optJSONArray("errors").length() > 0)) return null;
        String id = input.optString(comment ? "commentId" : "postId");
        return id.matches(comment ? "t1_[a-z0-9]{1,13}" : "t3_[a-z0-9]{1,13}") ? id : null;
    }

    static void observe(String owner, String op, JSONObject vars, Response response, long revision) {
        if (owner == null || vars == null || !owner.equals(PersonalLists.owner())) return;
        try {
            JSONObject reply = RecoveryInterceptor.readJson(response);
            JSONObject data = reply == null ? null : reply.optJSONObject("data");
            if (data == null || !reply.isNull("errors")
                    && (reply.optJSONArray("errors") == null || reply.optJSONArray("errors").length() != 0)) return;
            if (op.startsWith("Update")) {
                String id = unsavedId(op, vars, data);
                if (id != null) PersonalLists.unsaved(owner, id);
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
                JSONObject post = data.optJSONObject("postInfoById");
                String id = vars.optString("postId", "");
                if (post != null && id.equals(post.optString("id")) && vars.isNull("after")
                        && !post.isNull("title") && id.matches("t3_[a-z0-9]{1,13}")) {
                    if (post.optBoolean("tweakboxArchive")) {
                        if (!PersonalListOptions.enabled(PersonalLists.ARCHIVED)) return;
                        JSONObject raw = Archive.session().cachedPost(id);
                        if (raw == null || !ThreadRecovery.allowed(raw) || !NsfwPolicy.visible(raw)) return;
                        ListRecord row = ListRecord.archived(raw);
                        if (row == null || !id.equals(row.id) || row.adult && !NsfwPolicy.allowed()) return;
                        PersonalLists.archivedOpen(owner, row, revision);
                        if (PersonalListOptions.enabled(PersonalLists.AUTO_SAVE) && PersonalListOptions.enabled(PersonalLists.SAVED))
                            PersonalLists.store(owner, PersonalLists.SAVED, java.util.Collections.singletonList(row), false);
                    } else PersonalLists.detail(owner, id, null, revision);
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
                PersonalLists.store(owner, PersonalLists.SAVED, rows, !vars.optString("after", "").isEmpty());
            }
        } catch (java.io.IOException | RuntimeException failure) {
            Log.w("Tweakbox", "List projection unavailable");
        }
    }
}
