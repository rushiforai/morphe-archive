/*
 * Copyright 2026 wchill.
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.morphe.extension.syncforreddit.http.undelete;

import androidx.annotation.Nullable;

import android.net.Uri;
import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.http.ArchiveRequests;

/**
 * Reads archived Reddit content from Project Arctic Shift.
 *
 * <p>Ported from Patcheddit's Boost implementation, reworked to use org.json rather than
 * Jackson, since Sync already depends on org.json and reads raw markdown rather than the
 * rendered {@code _html} fields Boost had to produce.
 */
public class ArcticShift {
    private static final String BASE_URL = "https://arctic-shift.photon-reddit.com/api/";

    private ArcticShift() {}

    /**
     * How long to wait before asking again after the archive says it is busy, once per retry.
     *
     * <p><b>A busy archive answers 422, and it clears in a moment.</b> Paging back through a
     * profile served from the archive measured nine such refusals in twelve pages, every one of
     * them answered on the next ask a second or two later. Giving up on the first meant the
     * profile simply ended wherever the archive happened to be busy.
     */
    private static final long[] PAUSES_WHEN_BUSY_MS = {1_000, 2_500};

    private static JSONObject get(String url) throws IOException, JSONException {
        Logger.printDebug(() -> "Arctic Shift: " + url);

        for (int retried = 0; ; retried++) {
            ArchiveRequests.Said said = ArchiveRequests.getEvenIfRefused(url, "application/json");
            if (said.answered()) {
                if (said.body == null || said.body.isEmpty()) {
                    return null;
                }
                return new JSONObject(said.body);
            }
            if (!isBusy(said.code) || retried >= PAUSES_WHEN_BUSY_MS.length) {
                throw new IOException("The archive answered " + said.code);
            }
            long pause = PAUSES_WHEN_BUSY_MS[retried];
            Logger.printInfo(() -> "The archive is busy (" + said.code + "); asking again in "
                    + pause + "ms");
            try {
                Thread.sleep(pause);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new IOException("Interrupted waiting to ask the archive again", ex);
            }
        }
    }

    /** What the archive answers under load, as against a request it will never answer. */
    private static boolean isBusy(int code) {
        return code == 422 || code == 429 || code >= 500;
    }

    /**
     * @return The archived submission, or null if Arctic Shift has nothing for it.
     */
    @Nullable
    public static JSONObject getSubmission(String submissionId) throws IOException, JSONException {
        JSONObject response = get(BASE_URL + "posts/ids?ids=" + submissionId);
        if (response == null) {
            return null;
        }
        JSONArray data = response.optJSONArray("data");
        if (data == null || data.length() == 0) {
            return null;
        }
        return data.optJSONObject(0);
    }

    /** How many ids one request may carry. The archive answered 500 as quickly as 100. */
    private static final int IDS_PER_REQUEST = 500;

    /** How many comments are remembered, found or not, across every thread. */
    private static final int COMMENTS_REMEMBERED = 5_000;

    /** What is remembered for a comment the archive was asked about and does not have. */
    private static final JSONObject NOT_ARCHIVED = new JSONObject();

    /**
     * Each comment the archive has been asked about, so a thread opened twice, refreshed, or
     * reached through a "view more" asks for nothing it has already been told.
     */
    private static final Map<String, JSONObject> commentCache =
            Collections.synchronizedMap(new LinkedHashMap<String, JSONObject>(
                    256, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, JSONObject> eldest) {
                    return size() > COMMENTS_REMEMBERED;
                }
            });

    /**
     * What has already been learnt about these comments, without asking anything.
     *
     * @return Comment id to archived comment, holding only those the archive has, or null where
     *         any of them has not been asked about yet.
     */
    @Nullable
    public static Map<String, JSONObject> rememberedComments(Collection<String> ids) {
        Map<String, JSONObject> byId = new HashMap<>();
        for (String id : ids) {
            JSONObject known = commentCache.get(id);
            if (known == null) {
                return null;
            }
            if (known != NOT_ARCHIVED) {
                byId.put(id, known);
            }
        }
        return byId;
    }

    /**
     * The archived copies of exactly these comments.
     *
     * <p><b>Asked for by id, never as the thread's whole tree.</b> The tree of a large old thread
     * is the archive's copy of every comment on it: measured at 10.5 MB for a post of 6,617
     * comments, seven seconds to download on a desktop and far longer on a phone, all of it held
     * in front of the comments because the read timeout only bounds a silence. Only the comments
     * that came back taken down are wanted, and they are asked for in batches.
     *
     * @return Comment id to archived comment, holding only those the archive has.
     */
    public static Map<String, JSONObject> getComments(Collection<String> ids)
            throws IOException, JSONException {
        Map<String, JSONObject> byId = new HashMap<>();
        java.util.List<String> unknown = new java.util.ArrayList<>();
        for (String id : ids) {
            JSONObject known = commentCache.get(id);
            if (known == null) {
                unknown.add(id);
            } else if (known != NOT_ARCHIVED) {
                byId.put(id, known);
            }
        }

        for (int from = 0; from < unknown.size(); from += IDS_PER_REQUEST) {
            java.util.List<String> batch =
                    unknown.subList(from, Math.min(unknown.size(), from + IDS_PER_REQUEST));
            JSONObject response = get(BASE_URL + "comments/ids?ids=" + TextUtils.join(",", batch));
            if (response == null) {
                // Not an answer about these comments, so nothing is remembered about them and
                // the next look at the thread asks again.
                continue;
            }
            JSONArray data = response.optJSONArray("data");
            java.util.Set<String> answered = new java.util.HashSet<>();
            if (data != null) {
                for (int i = 0; i < data.length(); i++) {
                    JSONObject comment = data.optJSONObject(i);
                    String id = comment == null ? null : comment.optString("id", null);
                    if (id != null) {
                        byId.put(id, comment);
                        commentCache.put(id, comment);
                        answered.add(id);
                    }
                }
            }
            for (String id : batch) {
                if (!answered.contains(id)) {
                    commentCache.put(id, NOT_ARCHIVED);
                }
            }
        }
        return byId;
    }

    /**
     * When something was written, for an entry named in a page cursor that is no longer held in
     * memory, such as after the app has been restarted mid scroll.
     *
     * @return The moment it was written, or zero if the archive does not have it.
     */
    public static long writtenAt(String kind, String id) throws IOException, JSONException {
        JSONObject response = get(BASE_URL + kind + "/ids?ids=" + id);
        if (response == null) {
            return 0;
        }
        JSONArray data = response.optJSONArray("data");
        if (data == null || data.length() == 0) {
            return 0;
        }
        JSONObject entry = data.optJSONObject(0);
        return entry == null ? 0 : entry.optLong("created_utc", 0);
    }

    /**
     * Several submissions at once, for filling in what a comment says about the post it is on.
     *
     * @param ids Submission ids without their type prefix.
     * @return Id to archived submission, holding only those the archive has.
     */
    public static Map<String, JSONObject> getSubmissions(Collection<String> ids)
            throws IOException, JSONException {
        Map<String, JSONObject> byId = new HashMap<>();
        if (ids.isEmpty()) {
            return byId;
        }

        JSONObject response = get(BASE_URL + "posts/ids?ids=" + TextUtils.join(",", ids));
        if (response == null) {
            return byId;
        }

        JSONArray data = response.optJSONArray("data");
        if (data == null) {
            return byId;
        }
        for (int i = 0; i < data.length(); i++) {
            JSONObject post = data.optJSONObject(i);
            if (post == null) continue;
            String id = post.optString("id", null);
            if (id != null) {
                byId.put(id, post);
            }
        }
        return byId;
    }

    /**
     * What an author wrote, newest first, for a profile Reddit will not list.
     *
     * @param kind   Either posts or comments, which the archive keeps apart.
     * @param limit  How many to ask for.
     * @param before Only what was written before this moment, or zero to start from the newest.
     * @return The archived entries, empty when the archive has nothing for them.
     */
    public static JSONArray searchByAuthor(String kind, String author, int limit, long before)
            throws IOException, JSONException {
        // Newest first, and "before" is older than that moment, which is how the archive pages:
        // the time the last entry served was written carries on from where it left off.
        String olderThan = before > 0 ? "&before=" + before : "";
        JSONObject response = get(BASE_URL + kind + "/search?author=" + Uri.encode(author)
                + "&limit=" + limit + "&sort=desc" + olderThan);
        if (response == null) {
            return new JSONArray();
        }
        JSONArray data = response.optJSONArray("data");
        return data == null ? new JSONArray() : data;
    }
}
