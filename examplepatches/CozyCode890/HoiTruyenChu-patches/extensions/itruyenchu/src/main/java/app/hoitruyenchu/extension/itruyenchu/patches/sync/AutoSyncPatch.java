package app.hoitruyenchu.extension.itruyenchu.patches.sync;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;

import com.facebook.react.bridge.ReadableArray;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import app.hoitruyenchu.extension.itruyenchu.patches.shared.AppInfo;
import app.hoitruyenchu.extension.itruyenchu.patches.shared.ContentQuota;
import app.hoitruyenchu.extension.itruyenchu.patches.shared.Gzip;
import app.hoitruyenchu.extension.itruyenchu.patches.shared.HtcSettings;
import app.hoitruyenchu.extension.itruyenchu.patches.titles.ChapterTitlesPatch;
import okhttp3.OkHttpClient;

/**
 * Automatic sync of the reading history ("Lịch sử đọc") with the iTruyenChu account.
 * <p>
 * How the stock app and the server work (from the Hermes bundle of app 2.1.0 and the website code):
 * <ul>
 *   <li>The reading history is a zustand store persisted in AsyncStorage under the key {@code read}:
 *       {@code {"state":{"recentReads":[{slug,title,categories,currentChapter,totalChapter,chapterTitle}]},"version":0}}.
 *       The reader only updates this local store.</li>
 *   <li>The login is persisted under {@code auth-storage}: {@code {"state":{"user":{..},"accessToken":".."}}}.</li>
 *   <li>The server records the progress itself whenever a chapter is downloaded with the token
 *       ({@code GET /chapters/{slug}/content/{n}}). The app (and the website) only do that for chapter 51
 *       and later; chapters 1-50 come from a public URL ({@code STATIC_URL/free/{slug}/chuong-{n}.txt}),
 *       so they are not recorded. Each of those calls uses one of the account's daily chapter reads
 *       (see {@link ContentQuota}), so this class never downloads a chapter just to record it.</li>
 *   <li>{@code POST /users/sync-books-new} returns the recorded progress as {@code {slug: chapter}};
 *       the app only calls it from the sync button. ({@code POST /users/sync-books}, used by the
 *       history screen button, now fails with HTTP 500 and is not used by the website.)</li>
 * </ul>
 * This class:
 * <ul>
 *   <li>Counts the chapter reads used by the app ({@link ContentQuotaInterceptor}).</li>
 *   <li>On app start pulls the recorded progress and merges it into the stored history before the
 *       app loads it, so history read on other devices shows up without pressing anything.</li>
 *   <li>Entries that only have a slug and a chapter get their title, categories and number of
 *       chapters from the public book info file.</li>
 * </ul>
 * All public static methods are called from patched smali.
 */
@SuppressWarnings("unused")
public final class AutoSyncPatch {
    private static final String TAG = "HTC-Sync";

    // API host: AppInfo.apiUrl() (3.0.0 moved it from api.tienphu.top to api.hoitruyenchu.org).
    /** Returns the progress recorded by the server as {slug: chapter}. */
    static final String PULL_PATH = "/users/sync-books-new";

    private static final int BOOK_INFO_TIMEOUT_MS = 2_000;
    /** How long filling book titles may take at app start (the app waits for it) ... */
    private static final long BOOK_INFO_BUDGET_MS = 2_500;
    /** ... and after a sync button press (the button shows it is working). */
    private static final long BUTTON_BOOK_INFO_BUDGET_MS = 7_000;

    private static final String KEY_READ = "read";
    private static final String KEY_AUTH = "auth-storage";
    /** Books deleted from the history on this device, {slug: chapter when deleted} (written by SyncScript). */
    private static final String KEY_DELETED = "htc_sync_deleted";

    /** Same limit as the app (addRecentRead keeps 20 entries). */
    private static final int MAX_ITEMS = 20;
    /** How long loading the history may wait for the startup sync. */
    private static final long STARTUP_WAIT_MS = 4_500;
    private static final int STARTUP_TIMEOUT_MS = 3_000;
    private static final int TIMEOUT_MS = 15_000;
    /** How long the sync button may wait for the books recorded on the server. */
    private static final long PUSH_BUDGET_MS = 8_000;

    private static final Object lock = new Object();
    /** The startup sync was started (once per process). */
    private static boolean started;
    private static Handler worker;

    /** Login token persisted by the app. */
    private static volatile String token;

    private static final CountDownLatch startupDone = new CountDownLatch(1);
    /** New value for {@code read} computed by the startup sync, written before the app loads it. */
    private static volatile String startupMerged;
    private static boolean historyLoadSeen;

    private AutoSyncPatch() {
    }

    // ---------------------------------------------------------------------------------------------
    // Hooks called from com.reactnativecommunity.asyncstorage.AsyncStorageModule

    /** End of the AsyncStorageModule constructor. */
    public static void onStorageCreated(Context context) {
        synchronized (lock) {
            if (started || context == null) return;
            started = true;
            workerLocked().post(AutoSyncPatch::startupSync);
        }
    }

    /**
     * Start of AsyncStorageModule.multiGet(keys). The first time the app loads its reading history,
     * a task is queued on the module's serial executor in front of the read: it waits for the startup
     * sync and stores the merged history, so the app reads the merged value.
     */
    public static void beforeStorageGet(ReadableArray keys, Executor executor) {
        try {
            if (executor == null || !containsKey(keys, KEY_READ)) return;
            synchronized (lock) {
                if (historyLoadSeen) return;
                historyLoadSeen = true;
            }
            executor.execute(() -> {
                try {
                    if (!startupDone.await(STARTUP_WAIT_MS, TimeUnit.MILLISECONDS)) {
                        Log.w(TAG, "startup sync too slow, loading the local history");
                    }
                    String merged;
                    synchronized (lock) {
                        merged = startupMerged;
                        startupMerged = null;
                    }
                    if (merged != null && HtcSettings.writeStorage(KEY_READ, merged)) {
                        Log.i(TAG, "merged server history into the local history");
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "applying startup sync failed", t);
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "beforeStorageGet failed", t);
        }
    }

    /** Start of AsyncStorageModule.multiSet([[key, value], ...]): keeps track of the login. */
    public static void onStorageSet(ReadableArray pairs) {
        try {
            if (pairs == null) return;
            for (int i = 0; i < pairs.size(); i++) {
                ReadableArray pair = pairs.getArray(i);
                if (pair == null || pair.size() < 2 || pair.isNull(0)) continue;
                if (KEY_AUTH.equals(pair.getString(0))) {
                    token = tokenFrom(pair.isNull(1) ? null : pair.getString(1));
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "onStorageSet failed", t);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Hook called from com.facebook.react.modules.network.OkHttpClientProvider.createClientBuilder()

    public static void onCreateClientBuilder(OkHttpClient.Builder builder) {
        try {
            if (builder != null) {
                builder.addInterceptor(new SyncButtonInterceptor());
                builder.addInterceptor(new ContentQuotaInterceptor());
            }
        } catch (Throwable t) {
            Log.e(TAG, "could not add interceptor", t);
        }
    }

    /**
     * The "Đồng bộ" button (POST /users/sync-books, now HTTP 500), answered from sync-books-new:
     * books this device has read further than the server knows are recorded on the server, then the
     * two histories are merged.
     *
     * @param local       the history posted by the button
     * @param pulled      answer of POST /users/sync-books-new
     * @param newestFirst order of the answer: app 3.0.0's button stores the list as it is (newest
     *                    first, like the history); 2.1.0's button (and SyncScript) clears the history and
     *                    adds the entries one by one, each in front, so they need it oldest first.
     * @return {"recentReads": [...], "message": ".."} for the button.
     */
    static String onSyncButton(JSONArray local, String pulled, String authorization, boolean newestFirst)
            throws Exception {
        if (token == null && authorization != null && authorization.startsWith("Bearer ")) {
            token = authorization.substring("Bearer ".length()).trim();
        }
        JSONObject response = pulled == null || pulled.trim().isEmpty() ? new JSONObject() : new JSONObject(pulled);
        JSONArray remote = itemsFrom(response.opt("recentReads"));
        if (remote == null) remote = new JSONArray();
        remote = withoutDeleted(remote);

        int pushed = pushNewer(local, remote);
        JSONArray merged = merge(new JSONArray(local.toString()), remote);
        fillBookInfo(merged, BUTTON_BOOK_INFO_BUDGET_MS, true);

        JSONArray ordered = merged;
        if (!newestFirst) {
            ordered = new JSONArray();
            for (int i = merged.length() - 1; i >= 0; i--) ordered.put(merged.get(i));
        }
        int added = merged.length() - local.length();
        String message = "Đồng bộ truyện thành công";
        if (added > 0) message += " (+" + added + " truyện)";
        Log.i(TAG, "sync button: local=" + local.length() + " server=" + remote.length()
                + " pushed=" + pushed + " merged=" + merged.length());
        return new JSONObject().put("recentReads", ordered).put("message", message).toString();
    }

    /** Records on the server the books read further on this device. @return number recorded. */
    private static int pushNewer(JSONArray local, JSONArray remote) {
        java.util.Map<String, Double> server = new java.util.HashMap<>();
        for (int i = 0; i < remote.length(); i++) {
            JSONObject item = remote.optJSONObject(i);
            if (item != null) server.put(item.optString("slug"), chapterOf(item));
        }
        List<Callable<Boolean>> tasks = new ArrayList<>();
        for (int i = 0; i < local.length(); i++) {
            JSONObject item = local.optJSONObject(i);
            if (item == null) continue;
            final String slug = item.optString("slug", "");
            final double chapter = chapterOf(item);
            Double known = server.get(slug);
            if (slug.isEmpty() || chapter < 1 || chapter != Math.rint(chapter)) continue;
            if (known != null && known >= chapter) continue;
            tasks.add(() -> recordChapter(slug, (int) chapter));
        }
        if (tasks.isEmpty() || token == null) return 0;
        if (ContentQuota.isRefused()) {
            Log.i(TAG, "sync button: no chapter reads left today, " + tasks.size() + " books not recorded");
            return 0;
        }
        ExecutorService pool = Executors.newFixedThreadPool(Math.min(4, tasks.size()));
        int count = 0;
        try {
            for (Future<Boolean> result : pool.invokeAll(tasks, PUSH_BUDGET_MS, TimeUnit.MILLISECONDS)) {
                try {
                    if (Boolean.TRUE.equals(result.get())) count++;
                } catch (Throwable ignored) {
                }
            }
        } catch (InterruptedException ignored) {
        } finally {
            pool.shutdownNow();
        }
        return count;
    }

    // ---------------------------------------------------------------------------------------------
    // Sync

    private static Handler workerLocked() {
        if (worker == null) {
            HandlerThread thread = new HandlerThread("HTC-Sync");
            thread.start();
            worker = new Handler(thread.getLooper());
        }
        return worker;
    }

    /**
     * Downloads the chapter with the token, the way the app does for chapter 51+, so the server records it.
     * Uses one of the account's daily chapter reads; nothing is sent once the server refused them today.
     */
    private static boolean recordChapter(String slug, int chapter) {
        String currentToken = token;
        if (currentToken == null || ContentQuota.isRefused()) return false;
        String path = "/chapters/" + Uri.encode(slug) + "/content/" + chapter;
        ByteArrayOutputStream response = new ByteArrayOutputStream();
        int code = apiRequest("GET", path, null, currentToken, TIMEOUT_MS, response);
        String body = new String(response.toByteArray(), StandardCharsets.UTF_8);
        boolean ok = code >= 200 && code < 300;
        if (code != -1) ContentQuota.onResponse(code, ok ? body : null);
        if (ok && !ContentQuota.isRefusal(code, body)) {
            Log.i(TAG, "recorded chapter " + chapter + " of " + slug);
            return true;
        }
        Log.w(TAG, "recording chapter " + chapter + " of " + slug + " -> "
                + (ok ? "refused: " + ContentQuota.refusalMessage() : "HTTP " + code));
        return false;
    }

    /** Runs on the worker thread, before the app loads its history. */
    private static void startupSync() {
        try {
            token = tokenFrom(HtcSettings.readStorage(KEY_AUTH));
            if (!HtcSettings.on(HtcSettings.SYNC_ENABLED, HtcSettings.SYNC_ON_START)) {
                Log.i(TAG, "sync at app start turned off in the settings");
                return;
            }
            String stored = HtcSettings.readStorage(KEY_READ);
            JSONArray local = recentReadsFrom(stored);
            JSONArray remote = null;
            if (token == null) {
                Log.i(TAG, "not logged in, nothing to pull");
            } else {
                JSONObject response = post(PULL_PATH, null, STARTUP_TIMEOUT_MS);
                if (response != null) remote = itemsFrom(response.opt("recentReads"));
                if (remote != null) remote = withoutDeleted(remote);
            }
            int remoteCount = remote == null ? 0 : remote.length();
            // merge() and fillBookInfo() work on the local entry objects: compare with a snapshot.
            String before = local.toString();
            JSONArray merged = merge(new JSONArray(before), remote == null ? new JSONArray() : remote);
            int filled = fillBookInfo(merged, BOOK_INFO_BUDGET_MS, false);
            if (merged.toString().equals(before)) {
                Log.i(TAG, "startup sync: local=" + local.length() + " server=" + remoteCount + ", nothing new");
                return;
            }
            synchronized (lock) {
                startupMerged = withRecentReads(stored, merged);
            }
            Log.i(TAG, "startup sync: local=" + local.length() + " server=" + remoteCount
                    + " merged=" + merged.length() + " filled=" + filled);
        } catch (Throwable t) {
            Log.w(TAG, "startup sync failed", t);
        } finally {
            startupDone.countDown();
        }
    }

    /**
     * The server keeps the progress of every book ever read and has no way to delete it: a book deleted
     * from the history on this device came back with every sync. Server entries of a deleted book are
     * dropped, unless the server knows a later chapter than the one at deletion (read further on
     * another device since). Reading the book again on this device ends the deletion (SyncScript).
     */
    static JSONArray withoutDeleted(JSONArray remote) {
        JSONObject deleted = null;
        try {
            String value = HtcSettings.readStorage(KEY_DELETED);
            if (value != null && !value.trim().isEmpty()) deleted = new JSONObject(value);
        } catch (Throwable t) {
            Log.w(TAG, "could not read the deleted books", t);
        }
        if (deleted == null || deleted.length() == 0) return remote;
        JSONArray kept = new JSONArray();
        int dropped = 0;
        for (int i = 0; i < remote.length(); i++) {
            JSONObject item = remote.optJSONObject(i);
            String slug = item == null ? null : item.optString("slug", null);
            if (slug != null && deleted.has(slug) && chapterOf(item) <= deleted.optDouble(slug, Double.MAX_VALUE)) {
                dropped++;
                continue;
            }
            kept.put(item);
        }
        if (dropped > 0) Log.i(TAG, dropped + " book(s) deleted on this device not pulled back from the server");
        return kept;
    }

    /**
     * Union by slug. The entry with the higher chapter wins (keeping the local title etc. if the
     * server entry has none). Order: by timestamp if the server provides one, otherwise local
     * entries first (most recent on this device), then entries only known to the server.
     */
    static JSONArray merge(JSONArray local, JSONArray remote) throws Exception {
        LinkedHashMap<String, JSONObject> bySlug = new LinkedHashMap<>();
        for (int i = 0; i < local.length(); i++) {
            JSONObject item = local.optJSONObject(i);
            String slug = item == null ? null : item.optString("slug", null);
            if (slug != null && !bySlug.containsKey(slug)) bySlug.put(slug, item);
        }
        for (int i = 0; i < remote.length(); i++) {
            JSONObject item = remote.optJSONObject(i);
            String slug = item == null ? null : item.optString("slug", null);
            if (slug == null) continue;
            JSONObject mine = bySlug.get(slug);
            if (mine == null) {
                bySlug.put(slug, item);
            } else if (chapterOf(item) > chapterOf(mine)) {
                JSONObject combined = new JSONObject(item.toString());
                for (String field : new String[]{"title", "categories", "totalChapter"}) {
                    if (isEmpty(combined.opt(field)) && !isEmpty(mine.opt(field))) {
                        combined.put(field, mine.get(field));
                    }
                }
                bySlug.put(slug, combined);
            }
        }
        List<JSONObject> items = new ArrayList<>(bySlug.values());
        final String stamp = timestampField(items);
        if (stamp != null) {
            items.sort((a, b) -> Long.compare(timeOf(b.opt(stamp)), timeOf(a.opt(stamp))));
        }
        JSONArray result = new JSONArray();
        for (int i = 0; i < items.size() && i < MAX_ITEMS; i++) result.put(items.get(i));
        return result;
    }

    /**
     * Entries pulled from the server only have a slug and a chapter (sync-books-new returns
     * {slug: chapter}), so the history shows "100 %" and no chapter title. Fill them from the public
     * files the app itself uses, like the reader does when a chapter is opened:
     * <ul>
     *   <li>title, categories, totalChapter (= released chapters) from {@code STATIC_URL/books/{slug}.json}
     *       (getBookBySlug), when the title is missing or totalChapter is not above the current chapter;</li>
     *   <li>chapterTitle from the chapter list {@code STATIC_URL/chapters/{slug}.json.gz}
     *       ({@code {"92": {"title": ..}}}, fetchChapters), when it is missing; the real title
     *       (ChapterTitlesPatch) when the list only says "Chương 92".</li>
     * </ul>
     * Also repairs the entries the account tab's button (before 2.2.5) left without titles.
     *
     * @param budgetMs how long the lookups may take; what was found by then is kept.
     * @param download whether a real chapter title may be downloaded (else only cached titles).
     * @return number of entries changed.
     */
    static int fillBookInfo(JSONArray items, long budgetMs, boolean download) {
        List<JSONObject> missing = new ArrayList<>();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null || item.optString("slug", "").isEmpty()) continue;
            if (needsBookInfo(item) || isEmpty(item.opt("chapterTitle"))) missing.add(item);
        }
        if (missing.isEmpty()) return 0;
        try {
            return fillBookInfo(missing, budgetMs, download);
        } finally {
            // The history screen divides by totalChapter: never leave it empty.
            for (JSONObject item : missing) {
                try {
                    if (isEmpty(item.opt("totalChapter"))) item.put("totalChapter", item.opt("currentChapter"));
                } catch (Throwable ignored) {
                }
            }
        }
    }

    /** Title missing, or totalChapter missing / not above the current chapter (shows 100 %). */
    private static boolean needsBookInfo(JSONObject item) {
        return isEmpty(item.opt("title")) || isEmpty(item.opt("totalChapter"))
                || number(item.opt("totalChapter")) <= chapterOf(item);
    }

    private static int fillBookInfo(List<JSONObject> missing, long budgetMs, boolean download) {
        ExecutorService pool = Executors.newFixedThreadPool(Math.min(6, missing.size()));
        try {
            List<Callable<Boolean>> tasks = new ArrayList<>();
            List<Map<String, Object>> found = new ArrayList<>();
            for (JSONObject item : missing) {
                // Tasks only read copies and write to their own map, so an abandoned (timed out) task
                // never touches the list; what it found before the time ran out is still used.
                final JSONObject copy = new JSONObject(item.toString());
                final Map<String, Object> updates = new ConcurrentHashMap<>();
                found.add(updates);
                tasks.add(() -> lookUp(copy, updates, download));
            }
            List<Future<Boolean>> results = pool.invokeAll(tasks, budgetMs, TimeUnit.MILLISECONDS);
            int filled = 0;
            for (int i = 0; i < missing.size(); i++) {
                if (results.get(i).isCancelled()) {
                    Log.w(TAG, "book info " + missing.get(i).optString("slug") + " timed out");
                }
                // Copy: a timed out task may still be writing.
                Map<String, Object> updates = new HashMap<>(found.get(i));
                if (updates.isEmpty()) continue;
                JSONObject item = missing.get(i);
                for (Map.Entry<String, Object> field : updates.entrySet()) item.put(field.getKey(), field.getValue());
                filled++;
            }
            return filled;
        } catch (Throwable t) {
            Log.w(TAG, "filling book info failed: " + t);
            return 0;
        } finally {
            pool.shutdownNow();
        }
    }

    /** Fetches what one entry lacks into updates (the fields to change). */
    private static boolean lookUp(JSONObject item, Map<String, Object> updates, boolean download) throws Exception {
        String slug = item.optString("slug");
        if (needsBookInfo(item)) {
            JSONObject book = getPublicJson("/books/" + Uri.encode(slug) + ".json", "book info " + slug);
            if (book != null && !isEmpty(book.opt("title"))) {
                if (isEmpty(item.opt("title"))) updates.put("title", book.getString("title"));
                JSONArray categories = book.optJSONArray("categories");
                if (categories != null && isEmpty(item.opt("categories"))) updates.put("categories", categories);
                // Same mapping as the reader: totalChapter = book.currentChapter (released chapters).
                if (chapterOf(book) >= chapterOf(item)) updates.put("totalChapter", book.get("currentChapter"));
            }
        }
        if (isEmpty(item.opt("chapterTitle"))) {
            JSONObject chapters = getPublicJson("/chapters/" + Uri.encode(slug) + ".json.gz", "chapter list " + slug);
            JSONObject chapter = chapters == null ? null : chapters.optJSONObject(chapterKey(item));
            String title = chapter == null ? "" : chapter.optString("title", "");
            if (!title.isEmpty()) updates.put("chapterTitle", title);
            String real = ChapterTitlesPatch.historyTitle(slug, chapterKey(item), title, download);
            if (real != null && !real.isEmpty()) updates.put("chapterTitle", real);
        }
        return true;
    }

    /** "92" for currentChapter 92 (or 92.0 / "92"). */
    private static String chapterKey(JSONObject item) {
        double chapter = chapterOf(item);
        return chapter == Math.rint(chapter) ? String.valueOf((long) chapter) : String.valueOf(chapter);
    }

    /** 92 for 92, 92.0 or "92"; 0 if missing or not a number. */
    private static double number(Object value) {
        if (value instanceof Number) return ((Number) value).doubleValue();
        try {
            return value == null ? 0 : Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // JSON helpers

    private static String tokenFrom(String authValue) {
        try {
            if (authValue == null) return null;
            JSONObject state = new JSONObject(authValue).optJSONObject("state");
            if (state == null || state.isNull("accessToken")) return null;
            String value = state.optString("accessToken", "");
            return value.isEmpty() ? null : value;
        } catch (Throwable t) {
            return null;
        }
    }

    private static JSONArray recentReadsFrom(String readValue) {
        try {
            if (readValue == null) return new JSONArray();
            JSONObject state = new JSONObject(readValue).optJSONObject("state");
            JSONArray items = state == null ? null : state.optJSONArray("recentReads");
            return items != null ? items : new JSONArray();
        } catch (Throwable t) {
            return new JSONArray();
        }
    }

    private static String withRecentReads(String readValue, JSONArray items) throws Exception {
        JSONObject root;
        try {
            root = readValue != null ? new JSONObject(readValue) : new JSONObject();
        } catch (Throwable t) {
            root = new JSONObject();
        }
        JSONObject state = root.optJSONObject("state");
        if (state == null) {
            state = new JSONObject();
            root.put("state", state);
        }
        state.put("recentReads", items);
        if (!root.has("version")) root.put("version", 0);
        return root.toString();
    }

    /**
     * The server answers either a list of history entries (sync-books) or an object
     * {slug: chapter} (sync-books-new). The latter is converted like the profile screen does.
     */
    private static JSONArray itemsFrom(Object value) throws Exception {
        if (value instanceof JSONArray) return (JSONArray) value;
        if (!(value instanceof JSONObject)) return null;
        JSONObject map = (JSONObject) value;
        // The map is oldest first: the app's own handler (F29056) adds the entries one by one with
        // addRecentRead, which puts each on top, so the last key ends up as the most recent book.
        List<String> slugs = new ArrayList<>();
        Iterator<String> keys = map.keys();
        while (keys.hasNext()) slugs.add(0, keys.next());
        JSONArray items = new JSONArray();
        for (String slug : slugs) {
            Object chapter = map.get(slug);
            items.put(new JSONObject()
                    .put("slug", slug)
                    .put("title", "")
                    .put("categories", new JSONArray())
                    .put("currentChapter", chapter)
                    .put("chapterTitle", ""));
        }
        return items;
    }

    private static double chapterOf(JSONObject item) {
        return number(item.opt("currentChapter"));
    }

    private static boolean isEmpty(Object value) {
        if (value == null || value == JSONObject.NULL) return true;
        if (value instanceof String) return ((String) value).isEmpty();
        if (value instanceof JSONArray) return ((JSONArray) value).length() == 0;
        return false;
    }

    private static String timestampField(List<JSONObject> items) {
        for (String field : new String[]{"updatedAt", "lastReadAt", "readAt", "lastRead", "timestamp"}) {
            boolean all = !items.isEmpty();
            for (JSONObject item : items) {
                if (timeOf(item.opt(field)) <= 0) {
                    all = false;
                    break;
                }
            }
            if (all) return field;
        }
        return null;
    }

    private static long timeOf(Object value) {
        if (value instanceof Number) return ((Number) value).longValue();
        if (value instanceof String) {
            String text = (String) value;
            try {
                return Long.parseLong(text);
            } catch (NumberFormatException ignored) {
            }
            try {
                return java.time.Instant.parse(text).toEpochMilli();
            } catch (Throwable ignored) {
            }
        }
        return 0;
    }

    private static boolean containsKey(ReadableArray keys, String key) {
        if (keys == null) return false;
        for (int i = 0; i < keys.size(); i++) {
            if (!keys.isNull(i) && key.equals(keys.getString(i))) return true;
        }
        return false;
    }

    // ---------------------------------------------------------------------------------------------
    // Network

    /** Authenticated POST to the API. @return the JSON response, or null if the request failed. */
    private static JSONObject post(String path, JSONObject body, int timeoutMs) {
        String currentToken = token;
        if (currentToken == null) return null;
        ByteArrayOutputStream response = new ByteArrayOutputStream();
        int code = apiRequest("POST", path, body == null ? "" : body.toString(), currentToken, timeoutMs, response);
        if (code < 200 || code >= 300) {
            Log.w(TAG, "POST " + path + " -> HTTP " + code);
            return null;
        }
        try {
            String text = new String(response.toByteArray(), StandardCharsets.UTF_8);
            return text.isEmpty() ? new JSONObject() : new JSONObject(text);
        } catch (Throwable t) {
            Log.w(TAG, "POST " + path + ": unexpected answer");
            return null;
        }
    }

    /** {@link #request} on the app's API host; the other known host is tried when it cannot be reached. */
    private static int apiRequest(String method, String path, String body, String token, int timeoutMs,
                                  ByteArrayOutputStream response) {
        int code = request(method, AppInfo.apiUrl() + path, body, token, timeoutMs, response);
        if (code != -1) return code;
        if (response != null) response.reset();
        return request(method, AppInfo.otherApiUrl() + path, body, token, timeoutMs, response);
    }

    /**
     * @param body     request body (sent as JSON), or null for none.
     * @param token    login token, or null for a public request.
     * @param response receives the response body when not null.
     * @return the HTTP status, or -1 if the request failed.
     */
    private static int request(String method, String url, String body, String token, int timeoutMs,
                               ByteArrayOutputStream response) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestMethod(method);
            connection.setConnectTimeout(timeoutMs);
            connection.setReadTimeout(timeoutMs);
            connection.setRequestProperty("Accept", "application/json");
            if (token != null) connection.setRequestProperty("Authorization", "Bearer " + token);
            if (body != null) {
                byte[] payload = body.getBytes(StandardCharsets.UTF_8);
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setDoOutput(true);
                connection.setFixedLengthStreamingMode(payload.length);
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(payload);
                }
            }
            int code = connection.getResponseCode();
            if (code >= 200 && code < 300) {
                try (InputStream input = connection.getInputStream()) {
                    byte[] buffer = new byte[8192];
                    int n;
                    while ((n = input.read(buffer)) > 0) {
                        if (response != null) response.write(buffer, 0, n);
                    }
                }
            }
            return code;
        } catch (Throwable t) {
            Log.w(TAG, method + " " + Uri.parse(url).getPath() + " failed: " + t);
            return -1;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    /** GET of a public JSON file (optionally gzipped). @return the JSON, or null. */
    private static JSONObject getPublicJson(String path, String what) {
        for (String host : AppInfo.STATIC_URLS) {
            ByteArrayOutputStream response = new ByteArrayOutputStream();
            int code = request("GET", host + path, null, null, BOOK_INFO_TIMEOUT_MS, response);
            if (code < 200 || code >= 300) {
                Log.w(TAG, what + " -> HTTP " + code);
                continue;
            }
            try {
                byte[] bytes = response.toByteArray();
                if (Gzip.isGzip(bytes)) bytes = Gzip.gunzip(bytes, false);
                return new JSONObject(new String(bytes, StandardCharsets.UTF_8));
            } catch (Throwable t) {
                Log.w(TAG, what + ": unexpected answer");
            }
        }
        return null;
    }

}
