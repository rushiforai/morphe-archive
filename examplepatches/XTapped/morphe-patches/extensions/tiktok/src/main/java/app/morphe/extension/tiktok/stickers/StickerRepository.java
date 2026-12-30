package app.morphe.extension.tiktok.stickers;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.SystemClock;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Enumerates the current account's saved stickers. Online enumeration uses TikTok's own
 * authenticated StickerApiV2 favorites endpoint, fully paginated and request-correlated. An
 * offline fallback is allowed only from the last complete account-scoped snapshot and only when
 * every snapshot identity is present and exportable in the local sticker database.
 */
final class StickerRepository {
    private static final String TAG = "MorpheStickers";
    private static final String API_HOLDER = "X.0Fyp";
    private static final String API_CLASS = "com.ss.android.ugc.aweme.stickerstore.api.StickerApiV2";
    private static final String DB_NAME = "db_im_sticker";
    private static final long MAX_DB_BYTES = 128L * 1024 * 1024;

    private StickerRepository() {}

    interface Progress {
        void report(String message) throws StickerCancelledException;
    }

    static final class Favorite {
        final String id;
        final int stickerType;
        final long favTime;
        final List<String> urls;
        final String title;
        final String emoji;

        Favorite(String id, int stickerType, long favTime, List<String> urls, String title, String emoji) {
            this.id = id;
            this.stickerType = stickerType;
            this.favTime = favTime;
            this.urls = urls;
            this.title = title;
            this.emoji = emoji;
        }

        String identity() {
            return id + "\u0000" + stickerType;
        }
    }

    static final class LoadResult {
        final List<Favorite> favorites;
        final boolean offline;

        LoadResult(List<Favorite> favorites, boolean offline) {
            this.favorites = favorites;
            this.offline = offline;
        }
    }

    static LoadResult load(Context context, StickerCancellation cancellation, Progress progress) throws Exception {
        String uid = StickerAccount.requireUid();
        cancellation.throwIfCancelled();
        List<Favorite> online;
        try {
            online = enumerateOnline(uid, cancellation, progress);
        } catch (StickerCancelledException cancelled) {
            throw cancelled;
        } catch (StickerFatalException fatal) {
            throw fatal;
        } catch (Throwable onlineFailure) {
            return loadOffline(context, uid, cancellation, onlineFailure);
        }
        cancellation.throwIfCancelled();
        String after = StickerAccount.currentUid();
        if (after == null) throw new StickerFatalException("Log in to TikTok to transfer stickers.");
        if (!after.equals(uid)) throw new StickerFatalException("TikTok account changed. Try again.");

        List<Favorite> sorted = sortAndDedupe(online);
        try {
            StickerStore.Index index = StickerStore.loadOrCreateIndex(context);
            String scope = StickerContract.accountScope(index.salt, uid);
            List<StickerStore.SnapshotItem> items = new ArrayList<>(sorted.size());
            for (Favorite favorite : sorted) {
                items.add(new StickerStore.SnapshotItem(favorite.id, favorite.stickerType, favorite.favTime));
            }
            StickerStore.Snapshot snapshot = new StickerStore.Snapshot(
                    scope, System.currentTimeMillis(),
                    StickerStore.snapshotContentVersion(items), items);
            StickerStore.writeSnapshot(context, snapshot);
        } catch (IOException error) {
            throw new StickerException("Could not save sticker progress.", error);
        }
        return new LoadResult(sorted, false);
    }

    // ---- online API enumeration ----

    private static List<Favorite> enumerateOnline(String uid, StickerCancellation cancellation,
                                                  Progress progress) throws Exception {
        Object api = ReflectUtil.callStatic(API_HOLDER, "LIZJ", new Class<?>[0]);
        if (api == null) throw new StickerException("Could not check saved stickers online.");
        Method read = findFavoritesRead(api.getClass());
        if (read == null) {
            try {
                Class<?> apiType = Class.forName(API_CLASS);
                read = findFavoritesRead(apiType);
            } catch (Throwable ignored) {
                // Handled by the check below.
            }
        }
        if (read == null) throw new StickerException("Could not check saved stickers online.");
        read.setAccessible(true);
        Class<?> continuationType = read.getParameterTypes()[4];

        long cursor = 0L;
        Set<Long> cursors = new HashSet<>();
        cursors.add(0L);
        Set<String> seen = new HashSet<>();
        List<Favorite> all = new ArrayList<>();
        boolean complete = false;
        for (int page = 0; page < StickerContract.MAX_PAGES; page++) {
            cancellation.throwIfCancelled();
            if (!uid.equals(StickerAccount.currentUid())) {
                throw new StickerFatalException("TikTok account changed. Try again.");
            }
            if (progress != null) progress.report("Checking saved stickers\u2026");
            Object raw = invokeSuspend(api, read, cursor, StickerContract.PAGE_SIZE,
                    true, "morphe_stickers", continuationType, cancellation);
            Object response = unwrapResponse(raw);
            requireSuccessfulStatus(response);
            Object stickersObj = ReflectUtil.readField(response, "stickers");
            if (!(stickersObj instanceof List)) {
                throw new StickerException("Saved stickers response was incomplete.");
            }
            Object hasMoreObj = ReflectUtil.readField(response, "hasMore");
            if (!(hasMoreObj instanceof Boolean)) {
                throw new StickerException("Saved stickers response was incomplete.");
            }
            boolean hasMore = (Boolean) hasMoreObj;
            Object cursorObj = ReflectUtil.readField(response, "cursor");
            Long nextCursor = cursorObj instanceof Number ? ((Number) cursorObj).longValue() : null;

            List<?> pageItems = (List<?>) stickersObj;
            int newCount = 0;
            for (Object item : pageItems) {
                cancellation.throwIfCancelled();
                Favorite favorite = favoriteFromModel(item);
                if (seen.add(favorite.identity())) {
                    all.add(favorite);
                    newCount++;
                }
            }
            if (all.size() > StickerContract.MAX_FAVORITES) {
                throw new StickerException("Too many saved stickers.");
            }
            if (!hasMore) {
                complete = true;
                break;
            }
            if (nextCursor == null || !cursors.add(nextCursor)) {
                throw new StickerException("Saved stickers response was incomplete.");
            }
            if (pageItems.isEmpty() || newCount == 0) {
                throw new StickerException("Saved stickers response was incomplete.");
            }
            cursor = nextCursor;
        }
        if (!complete) throw new StickerException("Could not finish checking saved stickers.");
        return all;
    }

    private static Method findFavoritesRead(Class<?> apiType) {
        for (Method method : apiType.getMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length == 5
                    && parameters[0] == long.class && parameters[1] == long.class
                    && parameters[2] == boolean.class && parameters[3] == String.class
                    && method.getReturnType() == Object.class) {
                return method;
            }
        }
        return null;
    }

    private static Object invokeSuspend(Object api, Method method, long cursor, long count,
                                        boolean inHouseTenor, String source, Class<?> continuationType,
                                        StickerCancellation cancellation) throws Exception {
        final Class<?> contextType = findContextType(continuationType);
        final Object context = createEmptyContext(contextType, continuationType.getClassLoader());
        final CountDownLatch resumed = new CountDownLatch(1);
        final AtomicReference<Object> result = new AtomicReference<>();
        Object continuation = Proxy.newProxyInstance(
                continuationType.getClassLoader(),
                new Class<?>[]{continuationType},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        if (method.getDeclaringClass() == Object.class) {
                            return objectMethod(proxy, method, args);
                        }
                        if ("getContext".equals(method.getName())
                                && (args == null || args.length == 0)) {
                            return context;
                        }
                        if ("resumeWith".equals(method.getName()) && args != null && args.length == 1) {
                            result.set(args[0]);
                            resumed.countDown();
                            return null;
                        }
                        return null;
                    }
                });
        Object direct;
        try {
            direct = method.invoke(api, cursor, count, inHouseTenor, source, continuation);
        } catch (InvocationTargetException error) {
            Throwable cause = error.getCause() == null ? error : error.getCause();
            if (cause instanceof StickerException) throw (StickerException) cause;
            throw new StickerException("Could not load saved stickers online.", cause);
        } catch (Throwable error) {
            throw new StickerException("Could not load saved stickers online.", error);
        }
        if (direct instanceof Enum) {
            long deadline = SystemClock.elapsedRealtime() + StickerContract.PAGE_TIMEOUT_MS;
            while (true) {
                cancellation.throwIfCancelled();
                long remaining = deadline - SystemClock.elapsedRealtime();
                if (remaining <= 0) throw new StickerException("Timed out loading saved stickers.");
                try {
                    if (resumed.await(Math.min(100L, remaining), TimeUnit.MILLISECONDS)) break;
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new StickerCancelledException();
                }
            }
            Object value = result.get();
            if (value == null) throw new StickerException("Saved stickers response was incomplete.");
            return value;
        }
        return direct;
    }

    private static Class<?> findContextType(Class<?> continuationType) {
        for (Method method : continuationType.getMethods()) {
            if (method.getParameterTypes().length == 0 && method.getReturnType().isInterface()) {
                return method.getReturnType();
            }
        }
        return null;
    }

    private static Object createEmptyContext(final Class<?> contextType, ClassLoader loader) {
        if (contextType == null) return null;
        return Proxy.newProxyInstance(loader, new Class<?>[]{contextType}, new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                if (method.getDeclaringClass() == Object.class) return objectMethod(proxy, method, args);
                int count = args == null ? 0 : args.length;
                if (count == 2) return args[0];
                if (count == 1 && method.getReturnType() == contextType) {
                    return method.getParameterTypes()[0] == contextType ? args[0] : proxy;
                }
                return null;
            }
        });
    }

    private static Object objectMethod(Object proxy, Method method, Object[] args) {
        switch (method.getName()) {
            case "equals":
                return args != null && args.length == 1 && proxy == args[0];
            case "hashCode":
                return System.identityHashCode(proxy);
            case "toString":
                return "MorpheStickerContinuation";
            default:
                return null;
        }
    }

    private static Object unwrapResponse(Object raw) throws StickerException {
        Object value = raw;
        for (int depth = 0; depth < 5 && value != null; depth++) {
            if (value instanceof Throwable) {
                throw new StickerException("Could not load saved stickers online.", (Throwable) value);
            }
            Object boxed = ReflectUtil.throwableFromBox(value);
            if (boxed instanceof Throwable) {
                if (boxed == value && ReflectUtil.hasField(value, "stickers")) return value;
                throw new StickerException("Could not load saved stickers online.", (Throwable) boxed);
            }
            if (ReflectUtil.hasField(value, "stickers")) return value;
            Object next = ReflectUtil.singleFieldValue(value);
            if (next == null || next == value) break;
            value = next;
        }
        throw new StickerException("Saved stickers response was incomplete.");
    }

    private static void requireSuccessfulStatus(Object response) throws StickerException {
        Object status = ReflectUtil.readField(response, "status_code");
        if (!(status instanceof Number) || ((Number) status).intValue() != 0) {
            throw new StickerException("Could not load saved stickers online.");
        }
    }

    private static Favorite favoriteFromModel(Object item) throws StickerException {
        if (item == null) throw new StickerException("A saved sticker couldn't be read.");
        Object base = ReflectUtil.readField(item, "stickerBase");
        if (base == null) throw new StickerException("A saved sticker couldn't be read.");

        String id = null;
        Object idValue = ReflectUtil.readField(base, "id");
        if (idValue instanceof Number && ((Number) idValue).longValue() != 0L) {
            id = Long.toString(((Number) idValue).longValue());
        }
        if (id == null) {
            Object third = ReflectUtil.readField(base, "thirdPartyStickerId");
            if (third != null) {
                String text = third.toString().trim();
                if (!text.isEmpty()) id = text;
            }
        }
        if (id == null || id.isEmpty()) throw new StickerException("A saved sticker couldn't be read.");

        Object typeValue = ReflectUtil.readField(base, "stickerType");
        if (!(typeValue instanceof Number)) throw new StickerException("A saved sticker couldn't be read.");
        int stickerType = ((Number) typeValue).intValue();

        Object favValue = ReflectUtil.readField(item, "favoriteTime");
        long favTime = favValue instanceof Number ? ((Number) favValue).longValue() : 0L;

        Object variantValue = ReflectUtil.readField(item, "stickerVariant");
        Integer variant = variantValue instanceof Number ? ((Number) variantValue).intValue() : null;
        Object variantItems = ReflectUtil.readField(item, "stickerVariantItems");
        List<String> urls = resolveOnlineUrls(base, variant, variantItems);

        String title = cleanAccessibility(ReflectUtil.readField(base, "title"));
        return new Favorite(id, stickerType, favTime, urls, title, StickerContract.DEFAULT_EMOJI);
    }

    private static List<String> resolveOnlineUrls(Object base, Integer variant, Object variantItems) throws StickerException {
        if (variant != null) {
            if (!(variantItems instanceof List)) {
                throw new StickerException("The selected version of a saved sticker isn't available.");
            }
            Object match = null;
            for (Object candidate : (List<?>) variantItems) {
                Object value = ReflectUtil.readField(candidate, "stickerVariant");
                if (value instanceof Number && ((Number) value).intValue() == variant.intValue()) {
                    match = candidate;
                    break;
                }
            }
            if (match == null) {
                throw new StickerException("The selected version of a saved sticker isn't available.");
            }
            Object image = ReflectUtil.readField(match, "image");
            List<String> urls = urlList(ReflectUtil.readField(image, "urlList"));
            if (urls.isEmpty()) {
                throw new StickerException("The selected version of a saved sticker isn't available.");
            }
            return urls;
        }
        Object image = ReflectUtil.readField(base, "image");
        List<String> urls = urlList(ReflectUtil.readField(image, "urlList"));
        if (!urls.isEmpty()) return urls;
        Object thumbnail = ReflectUtil.readField(base, "thumbnail");
        urls = urlList(ReflectUtil.readField(thumbnail, "urlList"));
        if (!urls.isEmpty()) return urls;
        throw new StickerException("A saved sticker has no available image.");
    }

    private static List<String> urlList(Object value) {
        List<String> out = new ArrayList<>();
        if (!(value instanceof List)) return out;
        for (Object item : (List<?>) value) {
            if (item == null) continue;
            String url = item.toString().trim();
            if (isHttpUrl(url)) out.add(url);
        }
        return out;
    }

    private static boolean isHttpUrl(String url) {
        return url != null && (url.startsWith("https://") || url.startsWith("http://"))
                && url.length() > 8 && !url.contains(" ");
    }

    private static String cleanAccessibility(Object value) {
        if (value == null) return "";
        String text = value.toString().replaceAll("[\\p{Cntrl}\\s]+", " ").trim();
        if (text.length() > 250) text = text.substring(0, 250).trim();
        return text;
    }

    // ---- offline snapshot + local DB ----

    private static LoadResult loadOffline(Context context, String uid, StickerCancellation cancellation,
                                          Throwable onlineFailure) throws Exception {
        cancellation.throwIfCancelled();
        StickerStore.Index index = StickerStore.readIndexLenient(context);
        if (index == null || index.salt == null || index.salt.isEmpty()) {
            throw new StickerException("Could not load saved stickers. Connect to the internet and try again.", onlineFailure);
        }
        String scope = StickerContract.accountScope(index.salt, uid);
        StickerStore.Snapshot snapshot = StickerStore.readSnapshot(context, scope);
        if (snapshot == null) {
            throw new StickerException("Could not load saved stickers. Connect to the internet and try again.", onlineFailure);
        }
        if (snapshot.items.isEmpty()) {
            return new LoadResult(new ArrayList<Favorite>(), true);
        }
        Map<String, DbRow> rows;
        try {
            rows = readLocalFavorites(context, uid, cancellation);
        } catch (StickerCancelledException cancelled) {
            throw cancelled;
        } catch (Throwable error) {
            Log.w(TAG, "Offline sticker database unavailable: " + error.getClass().getSimpleName());
            throw new StickerException("Your saved stickers aren't all available offline. Connect to the internet and try again.", onlineFailure);
        }
        List<Favorite> favorites = new ArrayList<>(snapshot.items.size());
        for (StickerStore.SnapshotItem snapshotItem : snapshot.items) {
            cancellation.throwIfCancelled();
            DbRow row = rows.get(snapshotItem.identity());
            if (row == null) {
                throw new StickerException("Your saved stickers aren't all available offline. Connect to the internet and try again.", onlineFailure);
            }
            try {
                favorites.add(row.toFavorite());
            } catch (StickerException fidelity) {
                throw new StickerException("Your saved stickers aren't all available offline. Connect to the internet and try again.", fidelity);
            }
        }
        return new LoadResult(favorites, true);
    }

    private static final class DbRow {
        final String id;
        final int stickerType;
        final long favTime;
        final String lowUrl;
        final String midUrl;
        final String highUrl;
        final String ext;

        DbRow(String id, int stickerType, long favTime, String lowUrl, String midUrl,
              String highUrl, String ext) {
            this.id = id;
            this.stickerType = stickerType;
            this.favTime = favTime;
            this.lowUrl = lowUrl;
            this.midUrl = midUrl;
            this.highUrl = highUrl;
            this.ext = ext;
        }

        String identity() {
            return id + "\u0000" + stickerType;
        }

        Favorite toFavorite() throws StickerException {
            List<String> urls = resolveDbUrls();
            return new Favorite(id, stickerType, favTime, urls, "", StickerContract.DEFAULT_EMOJI);
        }

        private List<String> resolveDbUrls() throws StickerException {
            JSONObject extJson = null;
            if (ext != null && !ext.trim().isEmpty()) {
                try {
                    extJson = new JSONObject(ext);
                } catch (JSONException ignored) {
                    // Unparseable metadata may not hide a selected variant.
                    if (ext.contains("\"sticker_variant\"") || ext.contains("\"stickerVariant\"")) {
                        throw new StickerException("The selected version of a saved sticker isn't available.");
                    }
                }
            }
            if (extJson != null) {
                String variantText = extJson.optString("sticker_variant", "").trim();
                if (!variantText.isEmpty()) {
                    int selected;
                    try {
                        selected = Integer.parseInt(variantText);
                    } catch (NumberFormatException error) {
                        throw new StickerException("The selected version of a saved sticker isn't available.");
                    }
                    JSONArray variants = null;
                    Object itemsValue = extJson.opt("sticker_variant_items");
                    try {
                        if (itemsValue instanceof String) {
                            variants = new JSONArray((String) itemsValue);
                        } else if (itemsValue instanceof JSONArray) {
                            variants = (JSONArray) itemsValue;
                        }
                    } catch (JSONException ignored) {
                        variants = null;
                    }
                    if (variants == null) {
                        throw new StickerException("The selected version of a saved sticker isn't available.");
                    }
                    JSONObject match = null;
                    for (int i = 0; i < variants.length(); i++) {
                        JSONObject item = variants.optJSONObject(i);
                        if (item == null) continue;
                        int value = item.optInt("sticker_variant", Integer.MIN_VALUE);
                        if (value == Integer.MIN_VALUE) {
                            String text = item.optString("stickerVariant", "").trim();
                            try {
                                value = Integer.parseInt(text);
                            } catch (NumberFormatException ignored) {
                                continue;
                            }
                        }
                        if (value == selected) {
                            match = item;
                            break;
                        }
                    }
                    if (match == null) {
                        throw new StickerException("The selected version of a saved sticker isn't available.");
                    }
                    JSONObject image = match.optJSONObject("image");
                    List<String> urls = jsonImageUrls(image);
                    if (urls.isEmpty()) {
                        throw new StickerException("The selected version of a saved sticker isn't available.");
                    }
                    return urls;
                }
            }
            List<String> valid = validHttpUrls(midUrl);
            if (!valid.isEmpty()) return valid;
            valid = validHttpUrls(lowUrl);
            if (!valid.isEmpty()) return valid;
            // Current builds always leave high_resolution_url null, but legacy rows may populate it.
            valid = validHttpUrls(highUrl);
            if (!valid.isEmpty()) return valid;
            throw new StickerException("A saved sticker has no available image.");
        }

        private static List<String> validHttpUrls(String csv) {
            List<String> out = new ArrayList<>();
            for (String url : StickerUtil.splitUrls(csv)) {
                if (isHttpUrl(url)) out.add(url);
            }
            return out;
        }

        private static List<String> jsonImageUrls(JSONObject image) {
            List<String> urls = new ArrayList<>();
            if (image == null) return urls;
            JSONArray array = image.optJSONArray("url_list");
            if (array == null) array = image.optJSONArray("urlList");
            if (array == null) return urls;
            for (int i = 0; i < array.length(); i++) {
                Object value = array.opt(i);
                if (value == null) continue;
                String url = value.toString().trim();
                if (isHttpUrl(url)) urls.add(url);
            }
            return urls;
        }
    }

    private static Map<String, DbRow> readLocalFavorites(Context context, String uid,
                                                         StickerCancellation cancellation) throws Exception {
        File source = context.getDatabasePath(DB_NAME);
        if (source == null || !source.isFile()) throw new IOException("sticker database missing");
        File dir = new File(context.getCacheDir(), "morphe_sticker_db_" + StickerUtil.randomHex(6));
        if (!dir.mkdirs()) throw new IOException("cannot create temporary db directory");
        File copy = new File(dir, DB_NAME);
        SQLiteDatabase database = null;
        Cursor cursor = null;
        try {
            copyFile(source, copy, cancellation);
            copyIfPresent(new File(source.getAbsolutePath() + "-wal"), new File(copy.getAbsolutePath() + "-wal"), cancellation);
            copyIfPresent(new File(source.getAbsolutePath() + "-shm"), new File(copy.getAbsolutePath() + "-shm"), cancellation);
            database = SQLiteDatabase.openDatabase(copy.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
            cursor = database.rawQuery(
                    "SELECT id, sticker_type, fav_time, low_resolution_url, mid_resolution_url, "
                            + "high_resolution_url, ext FROM favourite_sticker WHERE uid = ?",
                    new String[]{uid});
            Map<String, DbRow> rows = new HashMap<>();
            while (cursor.moveToNext()) {
                cancellation.throwIfCancelled();
                String id = cursor.getString(0);
                if (id == null || id.isEmpty()) continue;
                int type = cursor.getInt(1);
                long favTime = cursor.getLong(2);
                DbRow row = new DbRow(id, type, favTime, cursor.getString(3),
                        cursor.getString(4), cursor.getString(5), cursor.getString(6));
                rows.put(row.identity(), row);
            }
            return rows;
        } finally {
            if (cursor != null) {
                try {
                    cursor.close();
                } catch (Throwable ignored) {
                    // Closing best effort.
                }
            }
            if (database != null) {
                try {
                    database.close();
                } catch (Throwable ignored) {
                    // Closing best effort.
                }
            }
            StickerUtil.deleteRecursively(dir);
        }
    }

    private static void copyIfPresent(File source, File target, StickerCancellation cancellation) throws Exception {
        if (source.isFile()) copyFile(source, target, cancellation);
    }

    private static void copyFile(File source, File target, StickerCancellation cancellation) throws Exception {
        long total = 0;
        byte[] buffer = new byte[32 * 1024];
        try (FileInputStream in = new FileInputStream(source);
             FileOutputStream out = new FileOutputStream(target)) {
            int read;
            while ((read = in.read(buffer)) > 0) {
                cancellation.throwIfCancelled();
                total += read;
                if (total > MAX_DB_BYTES) throw new IOException("sticker database too large");
                out.write(buffer, 0, read);
            }
            out.getFD().sync();
        }
    }

    private static List<Favorite> sortAndDedupe(List<Favorite> favorites) {
        LinkedHashMap<String, Favorite> unique = new LinkedHashMap<>();
        for (Favorite favorite : favorites) {
            if (favorite == null) continue;
            if (!unique.containsKey(favorite.identity())) unique.put(favorite.identity(), favorite);
        }
        List<Favorite> sorted = new ArrayList<>(unique.values());
        Collections.sort(sorted, new Comparator<Favorite>() {
            @Override
            public int compare(Favorite a, Favorite b) {
                int cmp = Long.compare(b.favTime, a.favTime);
                if (cmp != 0) return cmp;
                cmp = a.id.compareTo(b.id);
                if (cmp != 0) return cmp;
                return Integer.compare(a.stickerType, b.stickerType);
            }
        });
        return sorted;
    }
}
