package app.czyeru.extension.tiktok.privacy;

import android.content.Context;
import android.util.AtomicFile;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import app.czyeru.extension.tiktok.SignedInUser;
import app.czyeru.extension.tiktok.blockauthor.Reflect;
import app.czyeru.extension.tiktok.privacy.CleanupRunner.End;
import app.czyeru.extension.tiktok.privacy.CleanupRunner.Failure;

/**
 * Reads all favorites, every collection and the videos in each, page by page with pauses, and
 * keeps them on the phone. It only reads, and lives here because the request helpers do.
 */
public final class FavoritesLibrary {
    private static final String COLLECTIONS = "/tiktok/collection/item_archive/list/v1";
    private static final String COLLECTION_VIDEOS = "/tiktok/collection/item_archive/item/list/v1";
    /** What TikTok's own pages ask for. */
    private static final int COUNT = 30;
    private static final long PAUSE_MS = 1_500L;
    private static final int JITTER_MS = 1_500;
    private static final int EMPTY_PAGES = 20;

    /** Hears how far a scan is, on the scan's thread. */
    public interface Progress {
        void read(int videos, int collectionsDone, int collections);
    }

    public static final class Video {
        public String id = "";
        public String creator = "";
        public String description = "";
        public final Set<String> collections = new LinkedHashSet<>();

        public String link() {
            return "https://www.tiktok.com/@" + creator + "/video/" + id;
        }
    }

    public static final class Index {
        public long time;
        /** Collection id to name. */
        public final Map<String, String> collections = new LinkedHashMap<>();
        public final Map<String, Video> videos = new LinkedHashMap<>();
    }

    private final CleanupRunner.LockPacer pacer = new CleanupRunner.LockPacer();
    private final Random random = new Random();
    private volatile boolean stopped;
    private boolean firstRequest = true;
    private String uid;

    /** Ends the scan before its next request. Safe from any thread. */
    public void stop() {
        stopped = true;
        pacer.wake();
    }

    /** A change made in the app, applied to the saved scan. */
    public interface Change {
        void apply(Index index);
    }

    /** The last index read, so a lookup does not parse the file again. Guarded by the class. */
    private static Index cached;
    private static String cachedUid;
    /** Changes made while a scan runs, which may have read past them. Null without a scan. */
    private static List<Change> duringScan;

    private static synchronized Index current(Context context, String uid) {
        if (uid == null) return null;
        if (cached == null || !uid.equals(cachedUid)) {
            cached = read(context, uid);
            cachedUid = uid;
        }
        return cached;
    }

    /** The collections the last scan and later changes put this video in. Not for the main thread. */
    public static synchronized Set<String> collectionsOf(Context context, String video) {
        Index index = current(context, SignedInUser.id());
        Video found = index == null ? null : index.videos.get(video);
        return found == null ? new LinkedHashSet<>() : new LinkedHashSet<>(found.collections);
    }

    /** Does nothing for an account without a scan. Not for the main thread. */
    public static synchronized void change(Context context, String uid, Change change) throws IOException {
        if (duringScan != null) duringScan.add(change);
        Index index = current(context, uid);
        if (index == null) return;
        change.apply(index);
        save(context, uid, index);
    }

    /** Adds the video to a collection, or only to the favorites with a null collection. */
    public static void put(Index index, String video, String collection) {
        Video found = index.videos.get(video);
        if (found == null) {
            // shortcut: creator and description stay empty until the next scan, read them here if the export needs them.
            found = new Video();
            found.id = video;
            index.videos.put(video, found);
        }
        if (collection != null) found.collections.add(collection);
    }

    public static void take(Index index, String video, String collection) {
        Video found = index.videos.get(video);
        if (found != null) found.collections.remove(collection);
    }

    /** Reads everything, then saves it. A scan that stops or fails leaves the last saved one alone. */
    public Index scan(Context context, Progress progress) throws Failure, IOException {
        synchronized (FavoritesLibrary.class) {
            duringScan = new ArrayList<>();
        }
        try {
            return readAll(context, progress);
        } finally {
            synchronized (FavoritesLibrary.class) {
                duringScan = null;
            }
        }
    }

    private Index readAll(Context context, Progress progress) throws Failure, IOException {
        uid = SignedInUser.id();
        if (uid == null) throw new Failure(End.STOPPED, "signed out");
        Object service = AccountCleanupSources.favoritesService();
        if (service == null) throw new Failure(End.UNSUPPORTED, "no Favorites service");

        Index index = new Index();
        walk(service, AccountCleanupSources.FAVORITES_LIST, new HashMap<>(), "maxCursor", items -> {
            int before = index.videos.size();
            addVideos(index, items, null);
            progress.read(index.videos.size(), 0, 0);
            return index.videos.size() > before;
        });

        Map<String, Object> listQuery = new HashMap<>();
        listQuery.put("uid", uid);
        listQuery.put("sec_uid", "");
        walk(service, COLLECTIONS, listQuery, "cursor", items -> {
            int before = index.collections.size();
            for (Object item : items) {
                String id = text(Reflect.readField(item, "id"));
                if (!id.isEmpty()) index.collections.put(id, text(Reflect.readField(item, "name")));
            }
            return index.collections.size() > before;
        });

        int done = 0;
        for (String id : index.collections.keySet()) {
            int finished = done;
            readCollection(service, index, id,
                    () -> progress.read(index.videos.size(), finished, index.collections.size()));
            done++;
        }

        index.time = System.currentTimeMillis();
        synchronized (FavoritesLibrary.class) {
            for (Change change : duringScan) change.apply(index);
            save(context, uid, index);
            cached = null;
        }
        return index;
    }

    /** Reads one collection now. Leaves the saved scan alone. */
    public Index scanCollection(String id, String name) throws Failure {
        uid = SignedInUser.id();
        if (uid == null) throw new Failure(End.STOPPED, "signed out");
        Object service = AccountCleanupSources.favoritesService();
        if (service == null) throw new Failure(End.UNSUPPORTED, "no Favorites service");
        Index index = new Index();
        index.collections.put(id, name);
        readCollection(service, index, id, () -> { });
        index.time = System.currentTimeMillis();
        return index;
    }

    private void readCollection(Object service, Index index, String id, Runnable page) throws Failure {
        Map<String, Object> query = new HashMap<>();
        query.put("item_archive_id", id);
        Set<String> seen = new LinkedHashSet<>();
        walk(service, COLLECTION_VIDEOS, query, "maxCursor", items -> {
            int before = seen.size();
            addVideos(index, items, id);
            for (Object item : items) seen.add(TikTokCalls.idOf(item));
            page.run();
            return seen.size() > before;
        });
    }

    /** Takes a page. Answers whether it brought anything new. */
    private interface PageReader {
        boolean take(List<?> items);
    }

    private void walk(Object service, String path, Map<String, Object> query, String cursorField,
                      PageReader reader) throws Failure {
        long cursor = 0;
        int empty = 0;
        while (true) {
            pause();
            query.put("cursor", cursor);
            query.put("count", COUNT);
            // TikTok sends 1 for the first page and 2 for the rest.
            query.put("pull_type", cursor == 0 ? 1 : 2);
            Object body = TikTokCalls.await(TikTokCalls.call(service, path, null, query));
            TikTokCalls.checkStatus(body);
            boolean brought = reader.take(TikTokCalls.listIn(body, "items"));
            if (!TikTokCalls.flagIn(body, "hasMore")) return;
            long next = TikTokCalls.longIn(body, cursorField, cursor);
            empty = brought ? 0 : empty + 1;
            // More is promised but nothing comes. Ending quietly here would save a partial scan.
            if (next == cursor || empty >= EMPTY_PAGES) {
                throw new Failure(End.REFUSED, "the list stopped moving: " + path);
            }
            cursor = next;
        }
    }

    private void pause() throws Failure {
        if (!firstRequest) {
            try {
                pacer.pause(PAUSE_MS + random.nextInt(JITTER_MS));
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                stopped = true;
            }
        }
        firstRequest = false;
        if (stopped) throw new Failure(End.STOPPED, "stopped");
        if (!uid.equals(SignedInUser.id())) throw new Failure(End.STOPPED, "the account changed");
    }

    private static void addVideos(Index index, List<?> items, String collection) {
        for (Object item : items) {
            String id = TikTokCalls.idOf(item);
            if (id == null) continue;
            Video video = index.videos.get(id);
            if (video == null) {
                video = new Video();
                video.id = id;
                video.creator = text(Reflect.string(Reflect.property(item, "getAuthor", "author"),
                        "getUniqueId", "uniqueId"));
                video.description = text(Reflect.property(item, "getDesc", "desc"));
                index.videos.put(id, video);
            }
            if (collection != null) video.collections.add(collection);
        }
    }

    private static String text(Object value) {
        return value == null ? "" : value.toString();
    }

    private static AtomicFile file(Context context, String uid) {
        return new AtomicFile(new File(context.getFilesDir(),
                "czyeru_favorites_" + uid.replaceAll("[^A-Za-z0-9]", "") + ".json"));
    }

    private static void save(Context context, String uid, Index index) throws IOException {
        byte[] bytes;
        try {
            bytes = toJson(index).toString().getBytes(StandardCharsets.UTF_8);
        } catch (JSONException impossible) {
            throw new IOException(impossible);
        }
        AtomicFile file = file(context, uid);
        FileOutputStream output = file.startWrite();
        try {
            output.write(bytes);
            file.finishWrite(output);
        } catch (IOException failure) {
            file.failWrite(output);
            throw failure;
        }
    }

    /** The last scan of the account signed in now, or null. Reads a file, so not for the main thread. */
    public static Index load(Context context) {
        String uid = SignedInUser.id();
        return uid == null ? null : read(context, uid);
    }

    private static synchronized Index read(Context context, String uid) {
        try {
            return fromJson(new JSONObject(new String(file(context, uid).readFully(), StandardCharsets.UTF_8)));
        } catch (IOException | JSONException none) {
            return null;
        }
    }

    static JSONObject toJson(Index index) throws JSONException {
        JSONArray collections = new JSONArray();
        for (Map.Entry<String, String> entry : index.collections.entrySet()) {
            collections.put(new JSONArray().put(entry.getKey()).put(entry.getValue()));
        }
        JSONArray videos = new JSONArray();
        for (Video video : index.videos.values()) {
            videos.put(new JSONObject().put("id", video.id).put("creator", video.creator)
                    .put("description", video.description)
                    .put("collections", new JSONArray(new ArrayList<>(video.collections))));
        }
        return new JSONObject().put("time", index.time).put("collections", collections).put("videos", videos);
    }

    static Index fromJson(JSONObject json) throws JSONException {
        Index index = new Index();
        index.time = json.getLong("time");
        JSONArray collections = json.getJSONArray("collections");
        for (int at = 0; at < collections.length(); at++) {
            JSONArray entry = collections.getJSONArray(at);
            index.collections.put(entry.getString(0), entry.getString(1));
        }
        JSONArray videos = json.getJSONArray("videos");
        for (int at = 0; at < videos.length(); at++) {
            JSONObject entry = videos.getJSONObject(at);
            Video video = new Video();
            video.id = entry.getString("id");
            video.creator = entry.getString("creator");
            video.description = entry.getString("description");
            JSONArray in = entry.getJSONArray("collections");
            for (int each = 0; each < in.length(); each++) video.collections.add(in.getString(each));
            index.videos.put(video.id, video);
        }
        return index;
    }
}
