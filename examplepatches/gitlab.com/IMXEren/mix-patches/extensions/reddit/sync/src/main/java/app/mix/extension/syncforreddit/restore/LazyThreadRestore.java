/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.restore;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.ViewGroup;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.mix.extension.reddit.Diagnostics;
import com.android.volley.NetworkResponse;

import okhttp3.Request;

/** Updates native comment content without rewriting the reply list. */
public final class LazyThreadRestore {
    static final String AGENT = "mix_lazy_comment_agent";
    static final String IDS = "mix_lazy_comment_ids";
    static final String MISSING = "mix_lazy_missing_thread";
    private static final String LOG_TAG = "MixThreadRestore";
    private static final String[] CONTENT = {
            "author", "body_raw", "body_processed", "post_author_fullname", "post_author_profile_pic",
    };
    private static final ExecutorService worker = Executors.newFixedThreadPool(2);
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Map<String, Integer> pendingIds = new HashMap<>();
    private static volatile Session active;
    private static WeakReference<ViewGroup> visibleList = new WeakReference<>(null);
    private static String visibleThread = "";
    private static long refreshPending;

    private LazyThreadRestore() {}


    static boolean eligible(Request request) {
        List<String> path = request.url().pathSegments();
        return "POST".equals(request.method()) || path.size() >= 2 && "comments".equals(path.get(path.size() - 2));
    }

    public static void afterInsert(Context context, Uri listingUri, Object request, NetworkResponse response, boolean more) {
        try {
            String body = new String(response.data, StandardCharsets.UTF_8);
            JSONObject comments;
            if (more) {
                JSONObject envelope = new JSONObject(body).optJSONObject("json");
                comments = envelope == null ? null : envelope.optJSONObject("data");
            } else {
                JSONArray listing = new JSONArray(body);
                JSONObject postListing = listing.optJSONObject(0);
                JSONObject data = postListing == null ? null : postListing.optJSONObject("data");
                JSONArray children = data == null ? null : data.optJSONArray("children");
                JSONObject item = children == null ? null : children.optJSONObject(0);
                JSONObject post = item == null ? null : item.optJSONObject("data");
                if (post == null) return;
                active = new Session(post.optString("id"));
                comments = listing.optJSONObject(1);
                if (comments != null && comments.has(MISSING)) {
                    Session session = active;
                    session.waitingForTree = true;
                    worker.execute(() -> recoverTree(listing, comments, request, session));
                    return;
                }
            }
            JSONArray ids = comments == null ? null : comments.optJSONArray(IDS);
            if (ids == null) return;
            JSONObject data = more ? comments : comments.optJSONObject("data");
            JSONArray things = data == null ? null : data.optJSONArray(more ? "things" : "children");
            Session session = active;
            if (session == null || !session.current() || !session.thread.equals(threadOf(things))) return;
            pending(ids, 1);
            worker.execute(() -> {
                try {
                    restore(context, listingUri, things, comments.optString(AGENT), session);
                } finally {
                    pending(ids, -1);
                }
            });
        } catch (Exception error) {
            Diagnostics.trace(LOG_TAG, "lazy thread enqueue failed=" + error.getClass().getSimpleName());
        }
    }

    private static void recoverTree(JSONArray listing, JSONObject comments, Object request, Session session) {
        try {
            if (!session.current()) return;
            JSONArray tree = DeletedPostRestorer.archivedTree(session.thread, comments.optString(MISSING));
            if (tree == null || tree.length() == 0 || !session.current()) return;
            comments.remove(MISSING);
            comments.getJSONObject("data").put("children", tree);
            // This is the first reply list for a recovered thread. Reuse the original native request's list key.
            replay(request, new NetworkResponse(listing.toString().getBytes(StandardCharsets.UTF_8)));
            Diagnostics.trace(LOG_TAG, "lazy thread recovered replies=" + tree.length());
        } catch (Exception error) {
            Diagnostics.trace(LOG_TAG, "lazy thread tree failed=" + error.getClass().getSimpleName());
        } finally {
            session.waitingForTree = false;
        }
    }

    static boolean isRestoringPost(String id) {
        Session session = active;
        return session != null && session.waitingForTree && session.thread.equals(id) && session.current();
    }

    static synchronized boolean isRestoring(String id) {
        return pendingIds.containsKey(id);
    }

    private static synchronized void pending(JSONArray ids, int delta) {
        for (int i = 0; i < ids.length(); i++) {
            String id = ids.optString(i);
            Integer old = pendingIds.get(id);
            int count = (old == null ? 0 : old) + delta;
            if (count > 0) pendingIds.put(id, count);
            else pendingIds.remove(id);
        }
    }

    private static String threadOf(JSONArray things) {
        if (things == null) return "";
        for (int i = 0; i < things.length(); i++) {
            JSONObject item = things.optJSONObject(i);
            JSONObject data = item == null ? null : item.optJSONObject("data");
            String link = data == null ? "" : data.optString("link_id");
            if (link.startsWith("t3_")) return link.substring(3);
        }
        return "";
    }

    private static String nativeListing(JSONArray things) throws Exception {
        JSONObject comments = new JSONObject().put("kind", "Listing")
                .put("data", new JSONObject().put("children", things));
        JSONObject empty = new JSONObject().put("kind", "Listing")
                .put("data", new JSONObject().put("children", new JSONArray()));
        return new JSONArray().put(empty).put(comments).toString();
    }

    private static void restore(Context context, Uri listingUri, JSONArray things, String agent, Session session) {
        try {
            if (!session.current()) return;
            String beforeBody = nativeListing(things);
            if (!DeletedPostRestorer.restoreComments(things, agent)) return;
            if (!session.current()) {
                Diagnostics.trace(LOG_TAG, "lazy thread stale=true");
                return;
            }
            Map<String, ContentValues> before = new HashMap<>();
            for (ContentValues values : parseNative(context, beforeBody)) {
                before.put(values.getAsString("_id"), values);
            }
            ContentResolver resolver = context.getContentResolver();
            int changed = 0;
            for (ContentValues values : parseNative(context, nativeListing(things))) {
                if (!session.current()) break;
                String id = values.getAsString("_id");
                ContentValues original = before.get(id);
                if (original == null || id == null || !id.matches("(?:t1_)?[a-z0-9]+")) continue;
                ContentValues update = new ContentValues(CONTENT.length);
                for (String column : CONTENT) {
                    String oldValue = original.getAsString(column);
                    String newValue = values.getAsString(column);
                    if (newValue != null && !Objects.equals(oldValue, newValue)) update.put(column, newValue);
                }
                if (update.size() == 0) continue;
                changed += resolver.update(contentUri(), update, id,
                        new String[]{original.getAsString("author"), original.getAsString("body_raw")});
            }
            Diagnostics.trace(LOG_TAG, "lazy thread changed=" + changed);
            if (changed > 0) main.post(() -> refreshWhenIdle(session, () -> resolver.notifyChange(listingUri, null)));
        } catch (Exception error) {
            Diagnostics.trace(LOG_TAG, "lazy thread failed=" + error.getClass().getSimpleName());
        }
    }

    public static boolean isGuardedUpdate(Uri uri, String[] args) {
        return args != null && args.length == 2 && contentUri().equals(uri);
    }

    /** Compare the original body and author atomically so a newer edit wins. */
    public static int guardedUpdate(SQLiteOpenHelper helper, ContentValues values, String id, String[] args) {
        ArrayList<String> params = new ArrayList<>(3);
        params.add(id);
        String where = "_id=?" + expected("author", args[0], params) + expected("body_raw", args[1], params);
        return helper.getWritableDatabase().update("tbl_posts", values, where, params.toArray(new String[0]));
    }

    private static String expected(String column, String value, ArrayList<String> params) {
        if (value == null) return " AND " + column + " IS NULL";
        params.add(value);
        return " AND " + column + "=?";
    }

    private static void refreshWhenIdle(Session session, Runnable notify) {
        if (!session.current()) return;
        session.refresh = notify;
        tryRefresh(session, visibleList.get());
    }

    private static void tryRefresh(Session session, ViewGroup view) {
        if (session == null || session.refresh == null || !session.current() || view == null
                || view != visibleList.get() || !view.isShown() || !session.thread.equals(visibleThread)
                || LazyFeedRestore.scrollState(view) != 0) return;
        Runnable notify = session.refresh;
        session.refresh = null;
        refreshPending = SystemClock.elapsedRealtime();
        notify.run();
    }

    static void scrollIdle(ViewGroup view, int state) {
        if (state == 0) tryRefresh(active, view);
    }

    public static void beforeCursor(ViewGroup view, Cursor cursor) {
        if (view == null || cursor == null) return;
        String thread = cursorThread(cursor);
        if (thread.isEmpty()) return;
        if (view != visibleList.get() || !thread.equals(visibleThread)) {
            visibleList = new WeakReference<>(view);
            visibleThread = thread;
            refreshPending = 0;
        }
        long since = refreshPending;
        refreshPending = 0;
        if (since != 0 && SystemClock.elapsedRealtime() - since < 3000) {
            LazyFeedRestore.preserveAnchor(view, LOG_TAG, "lazy thread");
        }
        Session session = active;
        if (session != null && session.refresh != null) view.post(() -> tryRefresh(session, view));
    }

    private static String cursorThread(Cursor cursor) {
        int old = cursor.getPosition();
        int link = cursor.getColumnIndex("link_id");
        int idColumn = cursor.getColumnIndex("_id");
        Session session = active;
        if (link < 0 || session == null) return "";
        try {
            for (int i = 0; i < Math.min(12, cursor.getCount()); i++) {
                if (!cursor.moveToPosition(i)) break;
                if (sameId(session.thread, cursor.getString(link)) ||
                        idColumn >= 0 && sameId(session.thread, cursor.getString(idColumn))) return session.thread;
            }
            return "";
        } finally {
            cursor.moveToPosition(old);
        }
    }

    private static boolean sameId(String thread, String id) {
        return thread.equals(id) || id != null && id.startsWith("t3_") && thread.equals(id.substring(3));
    }

    private static final class Session {
        final String thread;
        final String account = LazyFeedRestore.account();
        volatile boolean waitingForTree;
        Runnable refresh;

        Session(String thread) {
            this.thread = thread;
        }

        boolean current() {
            return this == active && account.equals(LazyFeedRestore.account());
        }
    }

    private static void replay(Object request, NetworkResponse data) {
        throw new UnsupportedOperationException();
    }

    private static List<ContentValues> parseNative(Context context, String body) {
        throw new UnsupportedOperationException();
    }

    private static Uri contentUri() {
        throw new UnsupportedOperationException();
    }
}
