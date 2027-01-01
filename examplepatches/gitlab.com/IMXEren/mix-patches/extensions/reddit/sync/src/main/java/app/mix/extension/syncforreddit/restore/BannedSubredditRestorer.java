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
import app.mix.extension.syncforreddit.shared.RedditListings;
import app.mix.extension.syncforreddit.media.preview.PostPreviews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Collections;
import java.util.Locale;

import app.mix.extension.reddit.ArchiveRecords;
import app.mix.extension.reddit.ArcticShiftApi;
import app.mix.extension.reddit.Diagnostics;
import okhttp3.Request;

final class BannedSubredditRestorer {
    private static final String LOG_TAG = "MixBannedFeed";
    private static final String SUBREDDIT = "banned-subreddit";
    private static final String CURSOR = "banned-subreddit-cursor";

    private BannedSubredditRestorer() {
    }

    static String about(String subreddit, String userAgent) throws Exception {
        JSONObject info = lookup(subreddit, userAgent);
        if (info == null) return null;
        return new JSONObject().put("kind", "t5").put("data", normalizeAbout(info)).toString();
    }

    /** Sync uses a strict boolean getter and passes the archived key color to Color.parseColor. */
    private static JSONObject normalizeAbout(JSONObject archived) throws Exception {
        JSONObject info = new JSONObject(archived.toString());
        Object adult = info.opt("over18");
        if (adult instanceof Number) {
            info.put("over18", ((Number) adult).intValue() != 0);
        } else if (!(adult instanceof Boolean) && !"true".equalsIgnoreCase(String.valueOf(adult))
                && !"false".equalsIgnoreCase(String.valueOf(adult))) {
            info.remove("over18");
        }
        String color = info.optString("key_color");
        if (!color.isEmpty()) {
            try {
                android.graphics.Color.parseColor(color);
            } catch (IllegalArgumentException invalidColor) {
                info.remove("key_color");
            }
        }
        return info;
    }

    static String rules(String subreddit, String userAgent) throws Exception {
        if (lookup(subreddit, userAgent) == null) return null;
        return new JSONObject().put("rules", new JSONArray())
                .put("site_rules", new JSONArray())
                .put("site_rules_flow", new JSONArray()).toString();
    }

    static String posts(Request request, String subreddit, String userAgent) {
        String feed = "r:" + subreddit.toLowerCase(Locale.ROOT);
        if (!UndeleteSettings.allows("🚫", feed)) {
            Diagnostics.trace(LOG_TAG, "banned feed filter disabled");
            return null;
        }
        long started = Diagnostics.tracing() ? SystemClock.elapsedRealtime() : 0;
        try {
            String after = request.url().queryParameter("after");
            Long before = null;
            if (after != null) {
                JSONObject cursor = ArchiveRecords.get(CURSOR, Collections.singleton(feed + ':' + after))
                        .get(feed + ':' + after);
                if (cursor != null) before = cursor.optLong("before");
                if (before == null && after.startsWith("t3_")) {
                    JSONArray ids = ArcticShiftApi.postsByIds(
                            Collections.singleton(after.substring(3)), "id,created_utc", userAgent);
                    JSONObject last = ids == null ? null : ids.optJSONObject(0);
                    if (last != null) before = last.optLong("created_utc") - 1;
                }
                if (before == null) return null;
            }
            int limit = 25;
            try {
                String configured = request.url().queryParameter("limit");
                if (configured != null) limit = Math.min(100, Math.max(1, Integer.parseInt(configured)));
            } catch (NumberFormatException ignored) {
            }
            // The first nonempty archive page already proves there are posts to recover.
            long page = Diagnostics.tracing() ? SystemClock.elapsedRealtime() : 0;
            JSONArray archived = ArcticShiftApi.subredditPosts(subreddit, before, limit, userAgent, true);
            Diagnostics.traceElapsed(LOG_TAG, "banned feed page", page);
            if (archived == null || after == null && archived.length() == 0) return null;
            JSONArray children = new JSONArray();
            String lastId = null;
            long oldest = 0;
            for (int i = 0; i < archived.length(); i++) {
                JSONObject post = archived.optJSONObject(i);
                if (post == null) continue;
                String id = post.optString("id");
                if (id.isEmpty()) continue;
                JSONObject data = new JSONObject(post.toString());
                data.put("name", "t3_" + id);
                data.put("saved", false);
                data.put("likes", JSONObject.NULL);
                if (!data.has("is_self")) data.put("is_self", false);
                if (!data.has("over_18")) data.put("over_18", false);
                PostPreviews.ensure(data);
                lastId = id;
                oldest = data.optLong("created_utc");
                if (!UndeleteSettings.allows(RemovalIndicator.reason(data, true), feed)) continue;
                children.put(new JSONObject().put("kind", "t3").put("data", data));
                RemovalIndicator.remember(id, "🚫");
            }
            String next = archived.length() == limit && lastId != null ? "t3_" + lastId : null;
            if (next != null) {
                ArchiveRecords.put(CURSOR, Collections.singletonMap(feed + ':' + next,
                        new JSONObject().put("before", oldest - 1)));
            }
            if (started != 0) Diagnostics.trace(LOG_TAG, "banned feed continuation=" + (after != null)
                    + " fetched=" + archived.length() + " shown=" + children.length() + " more=" + (next != null));
            return RedditListings.listing(children, next).toString();
        } catch (Exception error) {
            Log.w("MixSync", "Subreddit archive listing failed: " + error.getClass().getSimpleName());
            return null;
        } finally {
            Diagnostics.traceElapsed(LOG_TAG, "banned feed total", started);
        }
    }

    private static JSONObject lookup(String name, String userAgent) {
        String key = name.toLowerCase(Locale.ROOT);
        long started = Diagnostics.tracing() ? SystemClock.elapsedRealtime() : 0;
        try {
            JSONObject cached = ArchiveRecords.get(SUBREDDIT, Collections.singleton(key)).get(key);
            if (cached != null) return cached;
            JSONArray sample = ArcticShiftApi.subredditPosts(name, null, 1, userAgent, false);
            JSONObject post = sample == null ? null : sample.optJSONObject(0);
            if (post == null) return null;
            String id = post.optString("subreddit_id");
            if (id.isEmpty()) return null;
            JSONArray info = ArcticShiftApi.subredditById(id, userAgent);
            JSONObject subreddit = info == null ? null : info.optJSONObject(0);
            if (subreddit == null) return null;
            ArchiveRecords.put(SUBREDDIT, Collections.singletonMap(key, subreddit));
            return subreddit;
        } catch (Exception error) {
            Log.w("MixSync", "Subreddit archive lookup failed: " + error.getClass().getSimpleName());
            return null;
        } finally {
            Diagnostics.traceElapsed(LOG_TAG, "banned feed metadata", started);
        }
    }
}
