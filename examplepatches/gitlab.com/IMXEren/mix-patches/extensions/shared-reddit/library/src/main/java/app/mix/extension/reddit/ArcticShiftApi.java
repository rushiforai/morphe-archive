/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.reddit;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import app.mix.extension.shared.requests.Requester;

public final class ArcticShiftApi {
    private static final String LOG_TAG = "MixArchive";
    private static final String HOST = "arctic-shift.photon-reddit.com";
    private static final String BASE_URL = "https://" + HOST + "/api/";
    private static final int HTTP_TIMEOUT = 422;
    private static final int LISTING_RETRIES = 2;
    private static final int SEARCH_RETRIES = 3;
    private static final int FIRST_RETRY_DELAY_MS = 500;
    private static final long TOAST_INTERVAL_MS = TimeUnit.MINUTES.toMillis(10);
    /** Only merges the retries of one user action. */
    private static final long INTERACTIVE_TOAST_INTERVAL_MS = TimeUnit.SECONDS.toMillis(5);
    private static final Map<String, Long> lastToasts = new HashMap<>();
    private static final Map<String, FutureTask<Map<String, JSONObject>>> postFlights = new HashMap<>();

    private ArcticShiftApi() {
    }

    public static void notifyFailure(int status, boolean interactive) {
        if (status == 429) showToast("Arctic Shift rate-limited", interactive);
        else if (status == 403 || status == 422 || status >= 500) notifyUnavailable(interactive);
    }

    public static void notifyUnavailable(boolean interactive) {
        showToast("Arctic Shift unavailable", interactive);
    }

    private static void showToast(String message, boolean interactive) {
        Context context = ArchiveResponseCache.appContext();
        if (context == null || offline(context)) return;
        synchronized (lastToasts) {
            long now = SystemClock.elapsedRealtime();
            Long last = lastToasts.get(message);
            if (last != null && now - last < (interactive ? INTERACTIVE_TOAST_INTERVAL_MS : TOAST_INTERVAL_MS)) return;
            lastToasts.put(message, now);
        }
        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(context,
                message, Toast.LENGTH_SHORT).show());
    }

    /** Without a network every request fails, which says nothing about the archive. */
    private static boolean offline(Context context) {
        ConnectivityManager manager =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        return manager != null && manager.getActiveNetwork() == null;
    }

    public static boolean isArchiveUrl(String url) {
        return url != null && HOST.equalsIgnoreCase(Uri.parse(url).getHost());
    }

    public static String searchUrl(String kind, String author, Long before, int limit) {
        boolean comments = "t1".equals(kind);
        StringBuilder url = new StringBuilder(BASE_URL)
                .append(comments ? "comments/search" : "posts/search")
                .append("?author=").append(Uri.encode(author))
                .append("&limit=").append(limit).append("&sort=desc");
        if (comments) {
            url.append("&md2html=true");
        }
        if (before != null) {
            url.append("&before=").append(Math.max(0L, before - 1L));
        }
        return url.toString();
    }

    public static JSONArray postsByIds(Collection<String> ids, String fields, String userAgent)
            throws Exception {
        return byIds("posts", ids, fields, userAgent);
    }

    public static JSONArray commentsByIds(Collection<String> ids, String userAgent) throws Exception {
        return byIds("comments", ids, null, userAgent);
    }

    private static JSONArray byIds(String kind, Collection<String> ids, String fields, String userAgent)
            throws Exception {
        // Projections can change values, so they cannot populate or reuse the full record.
        String scope = fields == null ? kind : kind + ':' + fields;
        Set<String> unique = new LinkedHashSet<>(ids);
        Map<String, JSONObject> found = new HashMap<>();
        List<String> ordered = new ArrayList<>(unique);
        for (int start = 0; start < ordered.size(); start += 500) {
            List<String> batch = ordered.subList(start, Math.min(start + 500, ordered.size()));
            Map<String, JSONObject> records = fields == null && "posts".equals(kind)
                    ? fullPostBatch(batch, userAgent) : cachedBatch(kind, fields, userAgent, scope, batch);
            if (records == null) return null;
            found.putAll(records);
        }
        JSONArray data = new JSONArray();
        for (String id : unique) {
            JSONObject item = found.get(id);
            if (item != null) data.put(item);
        }
        return data;
    }

    /** Shares full post lookups even when the callers requested different sets of IDs. */
    private static Map<String, JSONObject> fullPostBatch(List<String> batch, String userAgent) throws Exception {
        Map<String, JSONObject> found;
        Map<String, FutureTask<Map<String, JSONObject>>> joined = new HashMap<>();
        List<String> missing = new ArrayList<>();
        FutureTask<Map<String, JSONObject>> own;
        synchronized (postFlights) {
            found = ArchiveRecords.get("posts", batch);
            for (String id : batch) {
                if (found.containsKey(id)) continue;
                FutureTask<Map<String, JSONObject>> task = postFlights.get(id);
                if (task == null) missing.add(id);
                else joined.put(id, task);
            }
            own = missing.isEmpty() ? null
                    : new FutureTask<>(() -> fetchBatch("posts", null, userAgent, "posts", missing));
            if (own != null) for (String id : missing) postFlights.put(id, own);
        }
        traceBatch("posts", found.size(), missing.size());
        if (!joined.isEmpty()) Diagnostics.trace(LOG_TAG, "archive posts joined=" + joined.size());
        // Start new IDs without waiting on someone else's request. A waiter never cancels the owner.
        if (own != null) {
            try {
                own.run();
                Map<String, JSONObject> records = await(own);
                if (records == null) return null;
                for (String id : missing) found.put(id, copyPost(records.get(id)));
            } finally {
                synchronized (postFlights) {
                    for (String id : missing) postFlights.remove(id);
                }
            }
        }
        for (Map.Entry<String, FutureTask<Map<String, JSONObject>>> entry : joined.entrySet()) {
            Map<String, JSONObject> records = await(entry.getValue());
            if (records == null) return null;
            String id = entry.getKey();
            found.put(id, copyPost(records.get(id)));
        }
        return found;
    }

    // Callers may edit the returned JSON. The in-flight result must stay private.
    private static JSONObject copyPost(JSONObject post) throws Exception {
        return post == null ? null : new JSONObject(post.toString());
    }

    private static Map<String, JSONObject> await(FutureTask<Map<String, JSONObject>> task) throws Exception {
        try {
            return task.get();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw interrupted;
        } catch (ExecutionException failed) {
            Throwable cause = failed.getCause();
            if (cause instanceof Exception) throw (Exception) cause;
            if (cause instanceof Error) throw (Error) cause;
            throw failed;
        }
    }

    private static Map<String, JSONObject> cachedBatch(String kind, String fields, String userAgent,
                                                        String scope, List<String> batch) throws Exception {
        Map<String, JSONObject> found = ArchiveRecords.get(scope, batch);
        List<String> missing = new ArrayList<>(batch);
        missing.removeAll(found.keySet());
        traceBatch(kind, found.size(), missing.size());
        if (missing.isEmpty()) return found;
        Map<String, JSONObject> fetched = fetchBatch(kind, fields, userAgent, scope, missing);
        if (fetched == null) return null;
        found.putAll(fetched);
        return found;
    }

    private static Map<String, JSONObject> fetchBatch(String kind, String fields, String userAgent,
                                                       String scope, List<String> missing) throws Exception {
        String url = BASE_URL + kind + "/ids?ids=" + Uri.encode(TextUtils.join(",", missing), ",");
        if (fields != null) url += "&fields=" + Uri.encode(fields, ",");
        JSONArray data = get(url, userAgent);
        if (data == null) return null;
        Map<String, JSONObject> fetched = new HashMap<>();
        for (String id : missing) fetched.put(id, null);
        for (int i = 0; i < data.length(); i++) {
            JSONObject item = data.optJSONObject(i);
            if (item == null) continue;
            String id = item.optString("id");
            if (fetched.containsKey(id)) fetched.put(id, item);
        }
        ArchiveRecords.put(scope, fetched);
        return fetched;
    }

    private static void traceBatch(String kind, int disk, int network) {
        if (Diagnostics.tracing()) Diagnostics.trace(LOG_TAG, "archive " + kind
                + " disk=" + disk + " network=" + network);
    }

    public static JSONArray commentTree(String postId, String userAgent) throws Exception {
        return get(BASE_URL + "comments/tree?link_id=" + Uri.encode(postId)
                + "&limit=25000&md2html=true", userAgent);
    }

    public static JSONArray subredditPosts(String subreddit, Long before, int limit, String userAgent,
                                           boolean retryTimeout) throws Exception {
        String url = BASE_URL + "posts/search?subreddit=" + Uri.encode(subreddit)
                + "&sort=desc&limit=" + limit;
        if (before != null) {
            url += "&before=" + before;
        }
        return get(url, userAgent, retryTimeout ? LISTING_RETRIES : 0, true);
    }

    public static JSONArray subredditById(String id, String userAgent) throws Exception {
        return get(BASE_URL + "subreddits/ids?ids=" + Uri.encode(id), userAgent);
    }

    /** Loads a search, trying again while the archive is briefly overloaded. */
    public static JSONArray search(String url, String userAgent, boolean notify) throws Exception {
        return get(url, userAgent, SEARCH_RETRIES, notify);
    }

    /** Reports a search that was loaded without notifying, once its result is needed. */
    public static void notifySearchFailed() {
        if (ArcticShiftRateLimit.isThrottled()) notifyFailure(429, false);
        else notifyUnavailable(false);
    }

    public static JSONArray get(String url, String userAgent) throws Exception {
        return get(url, userAgent, 0, true);
    }

    private static JSONArray get(String url, String userAgent, int retries, boolean notify) throws Exception {
        try {
            return fetch(url, userAgent, retries, notify);
        } catch (java.io.IOException error) {
            if (notify && !Thread.currentThread().isInterrupted()) notifyUnavailable(false);
            throw error;
        }
    }

    private static JSONArray fetch(String url, String userAgent, int retries, boolean notify) throws Exception {
        byte[] cached = ArchiveResponseCache.RESPONSES.get(url);
        if (cached != null) {
            Log.d("MixSync", "Archive cache hit: " + Uri.parse(url).getPath());
            return new JSONObject(new String(cached, StandardCharsets.UTF_8)).optJSONArray("data");
        }
        URL endpoint = new URL(url);
        for (int attempt = 0; ; attempt++) {
            if (ArcticShiftRateLimit.isThrottled()) {
                if (notify) notifyFailure(429, false);
                return null;
            }
            HttpURLConnection connection = (HttpURLConnection) endpoint.openConnection();
            try {
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10_000);
                connection.setReadTimeout(20_000);
                if (userAgent != null && !userAgent.isEmpty()) {
                    connection.setRequestProperty("User-Agent", userAgent);
                }
                int status = connection.getResponseCode();
                ArcticShiftRateLimit.observe(url, status,
                        connection.getHeaderField("X-RateLimit-Reset"),
                        connection.getHeaderField("X-RateLimit-Reset-At"));
                if (status == 200) {
                    JSONObject json = Requester.parseJSONObjectAndDisconnect(connection);
                    JSONArray data = json.optJSONArray("data");
                    if (data == null && notify) notifyUnavailable(false);
                    if (data != null) ArchiveResponseCache.RESPONSES.put(url,
                            json.toString().getBytes(StandardCharsets.UTF_8));
                    return data;
                }
                Log.w(LOG_TAG, "Arctic Shift HTTP " + status + " at " + endpoint.getPath());
                if (status != HTTP_TIMEOUT || attempt >= retries) {
                    if (notify) notifyFailure(status, false);
                    return null;
                }
            } finally {
                connection.disconnect();
            }
            Diagnostics.trace(LOG_TAG, "archive retry=" + (attempt + 1));
            try {
                Thread.sleep((long) FIRST_RETRY_DELAY_MS << attempt);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw interrupted;
            }
        }
    }
}
