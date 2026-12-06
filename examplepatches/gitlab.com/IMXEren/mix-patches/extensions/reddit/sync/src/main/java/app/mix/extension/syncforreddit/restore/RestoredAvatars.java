/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.restore;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Profile pictures for posts and comments restored from the archive. Reddit only adds a picture
 * (profile_img) to items it still credits to their author, and the archive has none, so the restored
 * authors are looked up together by account id.
 */
final class RestoredAvatars {
    private static final String LOOKUP = "https://oauth.reddit.com/api/user_data_by_account_ids.json?raw_json=1&ids=";
    private static final String PICTURE = "profile_img";
    private static final int IDS_PER_REQUEST = 100;
    private static final int MAX_ACCOUNTS = 2000;
    // Accounts already looked up, with an empty picture when Reddit has none, such as deleted ones.
    private static final Map<String, String> pictures = Collections.synchronizedMap(new LinkedHashMap<>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > MAX_ACCOUNTS;
        }
    });

    private RestoredAvatars() {
    }

    /** Looks up account pictures through Sync's own signed-in request. */
    static final class Lookup {
        private final Interceptor.Chain chain;
        private final Request request;

        Lookup(Interceptor.Chain chain, Request request) {
            this.chain = chain;
            this.request = request;
        }

        private JSONObject users(List<String> ids) throws IOException {
            Request lookup = request.newBuilder().url(LOOKUP + String.join(",", ids)).get()
                    .removeHeader("If-None-Match").removeHeader("If-Modified-Since").build();
            try (Response response = chain.proceed(lookup)) {
                if (!response.isSuccessful() || response.body() == null) {
                    Log.w("MixSync", "Restored author pictures lookup failed: HTTP " + response.code());
                    return null;
                }
                return new JSONObject(response.body().string());
            } catch (org.json.JSONException error) {
                Log.w("MixSync", "Restored author pictures unreadable");
                return null;
            }
        }
    }

    /**
     * Looks up the accounts of [items] not known yet. One at a time, as Sync loads a thread twice at once and
     * the second load then finds the first's answers.
     */
    private static synchronized void lookUp(List<JSONObject> items, Lookup lookup) {
        List<String> unknown = new ArrayList<>();
        for (JSONObject item : items) {
            String id = item.optString("author_fullname");
            if (!pictures.containsKey(id) && !unknown.contains(id)) unknown.add(id);
        }
        try {
            for (int start = 0; start < unknown.size(); start += IDS_PER_REQUEST) {
                List<String> ids = unknown.subList(start, Math.min(start + IDS_PER_REQUEST, unknown.size()));
                JSONObject users = lookup.users(ids);
                if (users == null) return;
                for (String id : ids) {
                    JSONObject user = users.optJSONObject(id);
                    pictures.put(id, user == null ? "" : user.optString(PICTURE));
                }
            }
        } catch (IOException error) {
            Log.w("MixSync", "Restored author pictures unavailable: " + error.getClass().getSimpleName());
        }
    }

    /** Adds pictures to the posts and comments in [things] that have an author id but no picture. */
    static boolean fill(JSONArray things, Lookup lookup) {
        if (things == null || lookup == null) return false;
        List<JSONObject> items = new ArrayList<>();
        collect(things, items);
        if (items.isEmpty()) return false;
        lookUp(items, lookup);
        boolean changed = false;
        for (JSONObject item : items) {
            String picture = pictures.get(item.optString("author_fullname"));
            if (picture == null || picture.isEmpty()) continue;
            try {
                item.put(PICTURE, picture);
                changed = true;
            } catch (org.json.JSONException ignored) {
                // A valid key and string value can't fail.
            }
        }
        return changed;
    }

    /** The posts and comments, replies included, credited to an account but without its picture. */
    private static void collect(JSONArray things, List<JSONObject> items) {
        for (int i = 0; i < things.length(); i++) {
            JSONObject thing = things.optJSONObject(i);
            String kind = thing == null ? "" : thing.optString("kind");
            JSONObject data = "t1".equals(kind) || "t3".equals(kind) ? thing.optJSONObject("data") : null;
            if (data == null) continue;
            if (data.optString("author_fullname").startsWith("t2_") && data.optString(PICTURE).isEmpty()
                    && !"[deleted]".equals(data.optString("author"))) {
                items.add(data);
            }
            JSONObject replies = data.optJSONObject("replies");
            JSONObject listing = replies == null ? null : replies.optJSONObject("data");
            JSONArray children = listing == null ? null : listing.optJSONArray("children");
            if (children != null) collect(children, items);
        }
    }
}
