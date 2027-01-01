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
import android.database.DatabaseUtils;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicLong;

import app.mix.extension.reddit.Diagnostics;
import app.mix.extension.syncforreddit.settings.SyncPreferences;

/** Diagnostics prototype for filling existing subreddit rows after Sync stores the listing. */
public final class LazyFeedRestore {
    static final String FEED = "mix_lazy_feed";
    static final String AGENT = "mix_lazy_user_agent";
    static final String IDS = "mix_lazy_ids";
    private static final String LOG_TAG = "MixFeedRestore";
    private static final Executor worker = Executors.newSingleThreadExecutor();
    private static long generation;
    private static String activeList;
    private static String activeAccount;
    private static final Map<String, Integer> pendingIds = new HashMap<>();
    private static final AtomicLong refreshPending = new AtomicLong();
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static WeakReference<ViewGroup> visibleList = new WeakReference<>(null);
    private static Runnable pendingRefresh;
    private static final Set<String> DISPLAY_FIELDS = new HashSet<>(Arrays.asList(
            "title", "author", "post_author_fullname", "url", "raw_url", "thumbnail", "domain", "domain_raw",
            "selftext_raw", "selftext_processed", "selftext_processed_preview", "sync_type", "preview_url",
            "preview_width", "preview_height", "preview_infographic", "preview_duration", "video_preview",
            "embedded", "embedded_author", "embedded_author_handle"));

    private LazyFeedRestore() {}

    public static void afterInsert(Context context, JSONObject listing, String listKey,
                                   ContentValues[] inserted, boolean replace) {
        String account = account();
        long page = activate(listKey, account, replace);
        String feed = listing.optString(FEED);
        JSONArray ids = listing.optJSONArray(IDS);
        if (feed.isEmpty() || ids == null || !begin(page, ids)) return;
        worker.execute(() -> {
            try {
                resolve(context, listing, listKey, inserted, page, account, feed);
            } finally {
                finish(page, ids);
            }
        });
    }

    private static void resolve(Context context, JSONObject listing, String listKey,
                                ContentValues[] inserted, long page, String account, String feed) {
        if (!current(page, account)) return;
        long start = Diagnostics.tracing() ? SystemClock.elapsedRealtime() : 0;
        String phase = "restore";
        try {
            JSONObject snapshot = new JSONObject(listing.toString());
            snapshot.remove(FEED);
            String agent = snapshot.optString(AGENT, null);
            snapshot.remove(AGENT);
            snapshot.remove(IDS);
            String original = snapshot.toString();
            String restored = DeletedPostRestorer.restoreListing(original, feed, agent);
            if (original.equals(restored) || !current(page, account)) {
                Diagnostics.trace(LOG_TAG, "lazy feed updated=0 unchanged=" + original.equals(restored));
                return;
            }

            phase = "listing";
            JSONArray rows = snapshot.getJSONObject("data").getJSONArray("children");
            JSONArray result = new JSONObject(restored).getJSONObject("data").getJSONArray("children");
            Map<String, ContentValues> originalRows = new HashMap<>();
            for (ContentValues row : inserted) {
                String id = row.getAsString("_id");
                if (id != null) originalRows.put(id, row);
            }
            int updated = 0;
            int changed = 0;
            int parsed = 0;
            int stale = 0;
            ContentResolver resolver = context.getContentResolver();
            Uri listingUri = listingUri();
            for (int i = 0, j = 0; i < rows.length() && j < result.length(); i++) {
                if (!current(page, account)) break;
                JSONObject source = rows.getJSONObject(i).optJSONObject("data");
                JSONObject target = result.getJSONObject(j).optJSONObject("data");
                if (source == null || target == null) continue;
                if (!source.optString("id").equals(target.optString("id"))) continue;
                String kind = rows.getJSONObject(i).optString("kind");
                j++;
                if (!"t3".equals(kind) || source.toString().equals(target.toString())) continue;
                changed++;
                String id = source.optString("id");
                ContentValues before = originalRows.get(id);
                if (before == null || !id.matches("[a-zA-Z0-9]+")) continue;
                phase = "parse-restored";
                ContentValues after = parseRow(context, target, listKey, before.getAsInteger("kind"));
                phase = "compare";
                ContentValues changes = diff(before, after);
                if (changes.size() == 0) continue;
                parsed++;
                if (!matches(resolver, listingUri, listKey, id, before, changes) || !current(page, account)) {
                    stale++;
                    continue;
                }
                phase = "update";
                resolver.update(postUri(), changes, id, null);
                if (matches(resolver, listingUri, listKey, id, after, changes)) updated++;
            }
            if (updated != 0) {
                main.post(() -> refreshWhenIdle(resolver, listingUri, page, account));
            }
            Diagnostics.trace(LOG_TAG, "lazy feed updated=" + updated + " changed=" + changed
                    + " parsed=" + parsed + " stale=" + stale + " filtered=" + (rows.length() - result.length()));
        } catch (Exception error) {
            Diagnostics.trace(LOG_TAG, "lazy feed failed=" + error.getClass().getSimpleName() + " phase=" + phase);
        } finally {
            Diagnostics.traceElapsed(LOG_TAG, "lazy feed total", start);
        }
    }

    private static ContentValues parseRow(Context context, JSONObject post, String listKey, int kind) {
        ArrayList<ContentValues> output = new ArrayList<>();
        parseNative(context, post, output, listKey, kind);
        return output.get(0);
    }

    private static ContentValues diff(ContentValues before, ContentValues after) {
        ContentValues result = new ContentValues(after);
        for (String key : after.keySet()) {
            if (!DISPLAY_FIELDS.contains(key) || java.util.Objects.deepEquals(before.get(key), after.get(key))) {
                result.remove(key);
            }
        }
        return result;
    }

    private static boolean matches(ContentResolver resolver, Uri uri, String listKey, String id,
                                   ContentValues before, ContentValues changes) {
        String[] columns = changes.keySet().toArray(new String[0]);
        // Sync's listing provider does not forward selectionArgs to SQLite.
        String selection = "tbl_posts._id=" + DatabaseUtils.sqlEscapeString(id)
                + " AND lists_id=" + DatabaseUtils.sqlEscapeString(listKey);
        try (Cursor row = resolver.query(uri, columns, selection, null, null)) {
            if (row == null || !row.moveToFirst()) {
                Diagnostics.trace(LOG_TAG, "lazy feed match=no-row");
                return false;
            }
            for (int i = 0; i < columns.length; i++) {
                Object value = before.get(columns[i]);
                if (value instanceof byte[]) {
                    if (!Arrays.equals((byte[]) value, row.getBlob(i))) return false;
                } else if (!java.util.Objects.equals(before.getAsString(columns[i]), row.getString(i))) {
                    Diagnostics.trace(LOG_TAG, "lazy feed match=field field=" + columns[i]);
                    return false;
                }
            }
            return true;
        }
    }

    static String account() {
        return SyncPreferences.global().getString("refresh_token", "");
    }

    private static synchronized long activate(String listKey, String account, boolean replace) {
        // Sync only clears a list for a replacement, not when it appends a page.
        if (replace || !listKey.equals(activeList) || !account.equals(activeAccount)) {
            generation++;
            activeList = listKey;
            activeAccount = account;
            refreshPending.set(0);
            pendingIds.clear();
        }
        return generation;
    }

    private static synchronized boolean begin(long page, JSONArray ids) {
        if (page != generation) return false;
        for (int i = 0; i < ids.length(); i++) {
            String id = ids.optString(i);
            Integer count = pendingIds.get(id);
            pendingIds.put(id, count == null ? 1 : count + 1);
        }
        return true;
    }

    private static synchronized void finish(long page, JSONArray ids) {
        if (page != generation) return;
        for (int i = 0; i < ids.length(); i++) {
            String id = ids.optString(i);
            Integer count = pendingIds.get(id);
            if (count == null || count <= 1) pendingIds.remove(id);
            else pendingIds.put(id, count - 1);
        }
    }

    static synchronized boolean isRestoring(String postId) {
        return pendingIds.containsKey(postId) && activeAccount.equals(account());
    }

    private static synchronized boolean current(long page, String account) {
        return page == generation && account.equals(account());
    }

    private static void refreshWhenIdle(ContentResolver resolver, Uri uri, long page, String account) {
        if (!current(page, account)) return;
        Runnable notify = () -> {
            if (!current(page, account)) return;
            refreshPending.set(SystemClock.elapsedRealtime());
            resolver.notifyChange(uri, null);
            Diagnostics.trace(LOG_TAG, "lazy feed refresh=idle");
        };
        ViewGroup list = visibleList.get();
        if (list == null || !list.isShown()) {
            notify.run();
            return;
        }
        pendingRefresh = notify;
        if (scrollState(list) != 0) Diagnostics.trace(LOG_TAG, "lazy feed refresh=deferred");
        else afterIdleFrame(list);
    }

    public static void scrollIdle(ViewGroup list, int state) {
        LazyThreadRestore.scrollIdle(list, state);
        if (state != 0 || pendingRefresh == null || list != visibleList.get()) return;
        afterIdleFrame(list);
    }

    private static void afterIdleFrame(ViewGroup list) {
        // Input and cursor delivery may arrive a frame after RecyclerView reports idle.
        list.postOnAnimation(() -> list.postOnAnimation(() -> {
            if (pendingRefresh == null || list != visibleList.get() || scrollState(list) != 0) return;
            Runnable refresh = pendingRefresh;
            pendingRefresh = null;
            refresh.run();
        }));
    }

    public static void beforeCursor(ViewGroup list) {
        if (list != null && list != visibleList.get()) {
            visibleList = new WeakReference<>(list);
            pendingRefresh = null;
        }
        long since = refreshPending.get();
        if (since == 0 || SystemClock.elapsedRealtime() - since > 3000 || list == null
                || !list.isShown() || !refreshPending.compareAndSet(since, 0)) return;
        preserveAnchor(list, LOG_TAG, "lazy feed");
    }

    static void preserveAnchor(ViewGroup list, String logTag, String trace) {
        View first = firstVisible(list);
        long firstId = first == null ? -1 : holderId(list, first);
        if (firstId == -1) {
            Diagnostics.trace(logTag, trace + " anchor=unavailable");
            return;
        }
        if (scrollState(list) != 0) {
            Diagnostics.trace(logTag, trace + " anchor=scrolling");
            return;
        }
        int top = decoratedTop(list, first);
        pinAnchor(list, first, top - list.getPaddingTop());
        ViewTreeObserver observer = list.getViewTreeObserver();
        observer.addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            private boolean corrected;

            @Override public boolean onPreDraw() {
                View next = firstVisible(list);
                boolean same = next != null && firstId == holderId(list, next);
                int offset = same ? decoratedTop(list, next) - top : 0;
                if (!corrected && same && offset != 0 && scrollState(list) == 0) {
                    corrected = true;
                    pinAnchor(list, next, top - list.getPaddingTop());
                    return false;
                }
                list.getViewTreeObserver().removeOnPreDrawListener(this);
                Diagnostics.trace(logTag, trace + " anchor=" + (same ? "same" : "changed")
                        + " offset=" + (same ? offset : "n/a"));
                return true;
            }
        });
    }

    private static int decoratedTop(ViewGroup list, View child) {
        Rect bounds = new Rect();
        decoratedBounds(list, child, bounds);
        return bounds.top;
    }

    private static View firstVisible(ViewGroup list) {
        View first = null;
        for (int i = 0; i < list.getChildCount(); i++) {
            View child = list.getChildAt(i);
            if (child.getBottom() <= list.getPaddingTop()) continue;
            if (first == null || child.getTop() < first.getTop()) first = child;
        }
        return first;
    }

    private static void parseNative(Context context, JSONObject post, ArrayList<ContentValues> output,
                                    String listKey, int kind) { throw new UnsupportedOperationException(); }
    private static long holderId(ViewGroup list, View child) { throw new UnsupportedOperationException(); }
    static int scrollState(ViewGroup list) { throw new UnsupportedOperationException(); }
    private static void pinAnchor(ViewGroup list, View anchor, int offset) { throw new UnsupportedOperationException(); }
    private static void decoratedBounds(ViewGroup list, View child, Rect bounds) { throw new UnsupportedOperationException(); }
    private static Uri postUri() { throw new UnsupportedOperationException(); }
    private static Uri listingUri() { throw new UnsupportedOperationException(); }
}
