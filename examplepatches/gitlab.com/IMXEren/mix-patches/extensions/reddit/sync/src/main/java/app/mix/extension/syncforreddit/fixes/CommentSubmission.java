/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.fixes;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.android.volley.NetworkResponse;

import app.mix.extension.reddit.Diagnostics;

@SuppressWarnings("unused")
public final class CommentSubmission {
    public static final String POSTED_HEADER = "X-Mix-Comment-Posted";
    public static final String VIDEO_UNCONFIRMED = "Couldn't confirm video comment submission";
    private static final String LOG_TAG = "MixCommentSubmission";

    private CommentSubmission() {
    }

    public static boolean hasNoErrors(String body) {
        try {
            JSONObject payload = new JSONObject(body).optJSONObject("json");
            JSONArray errors = payload == null ? null : payload.optJSONArray("errors");
            return errors != null && errors.length() == 0;
        } catch (JSONException ignored) {
            return false;
        }
    }

    public static boolean posted(NetworkResponse response) {
        return response.headers != null && "true".equals(response.headers.get(POSTED_HEADER));
    }

    public static boolean unconfirmed(int type, String message) {
        // The same request class also sends private messages and edits comments.
        if (type != 0 && type != 1) return false;
        String reason;
        switch (message) {
            case "No error returned": reason = "unknown_response"; break;
            case VIDEO_UNCONFIRMED: reason = "video_unconfirmed"; break;
            case "Error parsing comment": reason = "unreadable_comment"; break;
            case "Could not connect to Reddit": reason = "network_error"; break;
            default: return false;
        }
        if (Diagnostics.tracing()) Diagnostics.trace(LOG_TAG, "unconfirmed reason=" + reason);
        return true;
    }
}
