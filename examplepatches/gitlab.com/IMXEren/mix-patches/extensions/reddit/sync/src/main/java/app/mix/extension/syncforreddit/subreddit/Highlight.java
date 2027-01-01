/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.subreddit;

import android.content.ContentValues;
import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import app.morphe.extension.shared.Utils;

/** A highlighted post, as its card shows it. */
final class Highlight {
    private static final int PICTURE_WIDTH = 216;

    final String id;
    final String title;
    final int score;
    final int comments;
    final long createdAt;
    /** Null for a post without a picture, or one whose picture is hidden as NSFW or a spoiler. */
    final String thumbnail;
    private final JSONObject post;
    /** Whether one of the filters set in Sync hides the post. */
    volatile boolean filtered;

    Highlight(JSONObject post) {
        this.post = post;
        id = post.optString("id");
        title = post.optString("title").replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&");
        score = post.optInt("score");
        comments = post.optInt("num_comments");
        createdAt = post.optLong("created_utc") * 1000;
        thumbnail = post.optBoolean("over_18") || post.optBoolean("spoiler") ? null : picture(post);
        checkFilters();
    }

    /** Runs the post through Sync's own reader, which leaves out what the filters hide. */
    void checkFilters() {
        ArrayList<ContentValues> kept = new ArrayList<>();
        try {
            read(Utils.getContext(), post, kept, post.optString("subreddit"));
            filtered = kept.isEmpty();
        } catch (JSONException | RuntimeException error) {
            Log.w("MixSync", "Highlight not checked: " + error.getClass().getSimpleName());
        }
    }

    /** Replaced by the patch: adds the post to the list unless a filter hides it. */
    private static void read(Context context, JSONObject post, ArrayList<ContentValues> kept, String subreddit)
            throws JSONException {
        throw new IllegalStateException();
    }

    private static String picture(JSONObject post) {
        JSONObject preview = post.optJSONObject("preview");
        JSONArray images = preview == null ? null : preview.optJSONArray("images");
        JSONArray sizes = images == null || images.length() == 0 ? null
                : images.optJSONObject(0).optJSONArray("resolutions");
        String url = post.optString("thumbnail");
        // Each size is larger than the one before.
        for (int i = 0; sizes != null && i < sizes.length(); i++) {
            url = sizes.optJSONObject(i).optString("url");
            if (sizes.optJSONObject(i).optInt("width") >= PICTURE_WIDTH) break;
        }
        return url.startsWith("https://") ? url.replace("&amp;", "&") : null;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Highlight)) return false;
        Highlight highlight = (Highlight) other;
        return id.equals(highlight.id) && title.equals(highlight.title) && score == highlight.score
                && comments == highlight.comments;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
