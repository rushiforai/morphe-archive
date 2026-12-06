/*
 * Copyright 2026 IMXEren, wchill.
 * https://gitlab.com/IMXEren/mix-patches
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.restore;

import android.util.Log;
import app.mix.extension.syncforreddit.shared.RedditListings;
import app.mix.extension.syncforreddit.media.preview.PostPreviews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import app.mix.extension.reddit.ArcticShiftApi;
import okhttp3.Request;

final class BannedSubredditRestorer {
    private static final Map<String, JSONObject> subreddits = new LinkedHashMap<>(16, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, JSONObject> eldest) {
            return size() > 10;
        }
    };
    private static final Map<String, Long> pages = new LinkedHashMap<>(16, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Long> eldest) {
            return size() > 1000;
        }
    };

    private BannedSubredditRestorer() {
    }

    static String about(String subreddit, String userAgent) throws Exception {
        JSONObject info = lookup(subreddit, userAgent);
        if (info == null) return null;
        return new JSONObject().put("kind", "t5").put("data", info).toString();
    }

    static String rules(String subreddit, String userAgent) throws Exception {
        if (lookup(subreddit, userAgent) == null) return null;
        return new JSONObject().put("rules", new JSONArray())
                .put("site_rules", new JSONArray())
                .put("site_rules_flow", new JSONArray()).toString();
    }

    static String posts(Request request, String subreddit, String userAgent) {
        if (lookup(subreddit, userAgent) == null) return null;
        if (!UndeleteSettings.allows("🚫", "r:" + subreddit.toLowerCase(java.util.Locale.ROOT))) return null;
        try {
            String after = request.url().queryParameter("after");
            Long before = null;
            if (after != null) {
                synchronized (pages) {
                    before = pages.get(after);
                }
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
            JSONArray archived = ArcticShiftApi.subredditPosts(subreddit, before, limit, userAgent);
            if (archived == null) return null;
            JSONArray children = new JSONArray();
            String feed = "r:" + subreddit.toLowerCase(java.util.Locale.ROOT);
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
                synchronized (pages) {
                    pages.put(next, oldest - 1);
                }
            }
            return RedditListings.listing(children, next).toString();
        } catch (Exception error) {
            Log.w("MixSync", "Subreddit archive listing failed for " + subreddit, error);
            return null;
        }
    }

    private static JSONObject lookup(String name, String userAgent) {
        synchronized (subreddits) {
            JSONObject cached = subreddits.get(name.toLowerCase(java.util.Locale.ROOT));
            if (cached != null) return cached;
        }
        try {
            JSONArray sample = ArcticShiftApi.subredditPosts(name, null, 1, userAgent);
            JSONObject post = sample == null ? null : sample.optJSONObject(0);
            if (post == null) return null;
            String id = post.optString("subreddit_id");
            if (id.isEmpty()) return null;
            JSONArray info = ArcticShiftApi.subredditById(id, userAgent);
            JSONObject subreddit = info == null ? null : info.optJSONObject(0);
            if (subreddit == null) return null;
            synchronized (subreddits) {
                subreddits.put(name.toLowerCase(java.util.Locale.ROOT), subreddit);
            }
            return subreddit;
        } catch (Exception error) {
            Log.w("MixSync", "Subreddit archive lookup failed for " + name, error);
            return null;
        }
    }
}
