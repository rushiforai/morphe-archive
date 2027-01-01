/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.restore;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import android.util.LruCache;
import android.widget.ImageView;

import app.mix.extension.reddit.Diagnostics;
import app.mix.extension.syncforreddit.media.SnooAvatars;
import app.mix.extension.syncforreddit.media.apng.Avatars;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/** Backfills author pictures missing from archive-restored content without delaying the response. */
public final class RestoredAvatars {
    private static final String LOG_TAG = "MixRestoredAvatars";
    private static final String LOOKUP = "https://oauth.reddit.com/api/user_data_by_account_ids.json?raw_json=1&ids=";
    private static final String MARKER = "mix-avatar:";
    private static final String OLD_MARKER = "https://images.syncforreddit.com/mix-avatar/";
    private static final String PICTURE = "profile_img";
    private static final int IDS_PER_REQUEST = 100;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService LOADER = Executors.newSingleThreadExecutor();
    private static final LruCache<String, String> PICTURES = new LruCache<>(2000);
    private static final Set<String> PENDING = new HashSet<>();
    private static final Map<ImageView, PendingAvatar> BOUND = new WeakHashMap<>();
    private static volatile OkHttpClient client;

    private RestoredAvatars() {
    }

    /** Uses Sync's finished client so separate lookup calls keep its DNS, timeouts and interceptors. */
    public static void setClient(OkHttpClient value) {
        client = value;
    }

    /**
     * Fills cached pictures immediately and marks unresolved ones for the row binder. A batch is
     * shared by overlapping responses so loading the same thread twice does not repeat the lookup.
     */
    static void fill(Request request, JSONArray... listings) throws org.json.JSONException {
        List<JSONObject> items = new ArrayList<>();
        for (JSONArray things : listings) collect(things, items);
        if (items.isEmpty()) return;
        List<String> unknown = new ArrayList<>();
        OkHttpClient caller = request.header("Authorization") == null ? null : client;
        synchronized (PENDING) {
            for (JSONObject item : items) {
                String id = item.optString("author_fullname");
                int fallback = SnooAvatars.index(item.optString("author"));
                String picture = PICTURES.get(id);
                if (picture != null) {
                    item.put(PICTURE, picture.isEmpty() ? SnooAvatars.defaultAt(fallback) : picture);
                } else if (caller == null) {
                    item.put(PICTURE, SnooAvatars.defaultAt(fallback));
                } else {
                    item.put(PICTURE, MARKER + fallback + ':' + id);
                    if (PENDING.add(id)) unknown.add(id);
                }
            }
        }
        for (int start = 0; start < unknown.size(); start += IDS_PER_REQUEST) {
            List<String> ids = unknown.subList(start, Math.min(start + IDS_PER_REQUEST, unknown.size()));
            LOADER.execute(() -> load(caller, request, ids));
        }
    }

    /**
     * Uses the original request's account for an independent call. Caches known absences, including
     * a single-account 404, but leaves other failures retryable.
     */
    private static void load(OkHttpClient caller, Request request, List<String> ids) {
        long started = Diagnostics.tracing() ? SystemClock.elapsedRealtime() : 0;
        Request lookup = request.newBuilder().url(LOOKUP + TextUtils.join(",", ids)).get()
                .removeHeader("If-None-Match").removeHeader("If-Modified-Since").build();
        try (Response response = caller.newCall(lookup).execute()) {
            if (Diagnostics.tracing()) Diagnostics.trace(LOG_TAG,
                    "avatar batch status=" + response.code() + " requested=" + ids.size());
            JSONObject users;
            if (response.code() == 404 && ids.size() == 1) users = new JSONObject();
            else if (response.isSuccessful() && response.body() != null) users = new JSONObject(response.body().string());
            else return;
            int found = 0;
            for (String id : ids) {
                JSONObject user = users.optJSONObject(id);
                String picture = user == null ? "" : user.optString(PICTURE);
                PICTURES.put(id, picture);
                if (!picture.isEmpty()) found++;
            }
            if (Diagnostics.tracing()) Diagnostics.trace(LOG_TAG,
                    "avatar batch pictures=" + found + " absent=" + (ids.size() - found));
        } catch (IOException | org.json.JSONException | RuntimeException error) {
            Log.w("MixSync", "Restored author pictures unavailable: " + error.getClass().getSimpleName());
        } finally {
            synchronized (PENDING) {
                PENDING.removeAll(ids);
            }
            MAIN.post(() -> complete(ids));
            Diagnostics.traceElapsed(LOG_TAG, "avatar lookup", started);
        }
    }

    /** Invalidates a queued update even when Sync's next row has no picture slot. */
    public static void unbind(ImageView view) {
        BOUND.remove(view);
    }

    /**
     * Resolves an internal marker before it reaches an image loader. Clears the recycled picture
     * while a lookup is pending and leaves ordinary picture URLs to Sync.
     */
    public static boolean bind(ImageView view, String value) {
        if (value == null) return false;
        PendingAvatar avatar;
        if (value.startsWith(MARKER) && value.length() > MARKER.length() + 2
                && value.charAt(MARKER.length() + 1) == ':') {
            int fallback = value.charAt(MARKER.length()) - '0';
            if (fallback < 0 || fallback > 7) return false;
            avatar = new PendingAvatar(value.substring(MARKER.length() + 2), SnooAvatars.defaultAt(fallback));
        } else if (value.startsWith(OLD_MARKER)) {
            String id = value.substring(OLD_MARKER.length());
            avatar = new PendingAvatar(id, SnooAvatars.defaultFor(id));
        } else return false;
        synchronized (PENDING) {
            if (PICTURES.get(avatar.id) == null && PENDING.contains(avatar.id)) BOUND.put(view, avatar);
        }
        if (BOUND.containsKey(view)) {
            Avatars.bind(view, null);
            showNative(view, null);
        } else show(view, avatar);
        return true;
    }

    /** Updates only views still bound to this batch. Row reuse invalidates the old binding. */
    private static void complete(List<String> ids) {
        Iterator<Map.Entry<ImageView, PendingAvatar>> rows = BOUND.entrySet().iterator();
        while (rows.hasNext()) {
            Map.Entry<ImageView, PendingAvatar> row = rows.next();
            PendingAvatar avatar = row.getValue();
            if (!ids.contains(avatar.id)) continue;
            synchronized (PENDING) {
                if (PICTURES.get(avatar.id) == null && PENDING.contains(avatar.id)) continue;
            }
            ImageView view = row.getKey();
            rows.remove();
            if (view != null) show(view, avatar);
        }
    }

    /** Uses the same Snoo as a cached miss and gives both image loaders only resolved URLs. */
    private static void show(ImageView view, PendingAvatar avatar) {
        String picture = PICTURES.get(avatar.id);
        if (picture == null || picture.isEmpty()) picture = avatar.fallback;
        if (!Avatars.bind(view, picture)) showNative(view, picture);
    }

    /** Finds eligible authors in nested replies without replacing pictures Reddit already supplied. */
    private static void collect(JSONArray things, List<JSONObject> items) {
        if (things == null) return;
        for (int i = 0; i < things.length(); i++) {
            JSONObject thing = things.optJSONObject(i);
            String kind = thing == null ? "" : thing.optString("kind");
            JSONObject data = "t1".equals(kind) || "t3".equals(kind) ? thing.optJSONObject("data") : null;
            if (data == null) continue;
            if (data.optString("author_fullname").startsWith("t2_") && data.optString(PICTURE).isEmpty()
                    && !"[deleted]".equals(data.optString("author"))) items.add(data);
            JSONObject replies = data.optJSONObject("replies");
            JSONObject listing = replies == null ? null : replies.optJSONObject("data");
            if (listing != null) collect(listing.optJSONArray("children"), items);
        }
    }

    /** Keeps the original fallback choice with the row while the account lookup is in flight. */
    private static final class PendingAvatar {
        final String id;
        final String fallback;

        PendingAvatar(String id, String fallback) {
            this.id = id;
            this.fallback = fallback;
        }
    }

    /** Replaced at patch time to reuse Sync's circle crop. A null URL clears the current load. */
    public static void showNative(ImageView view, String url) {
        throw new UnsupportedOperationException();
    }
}
