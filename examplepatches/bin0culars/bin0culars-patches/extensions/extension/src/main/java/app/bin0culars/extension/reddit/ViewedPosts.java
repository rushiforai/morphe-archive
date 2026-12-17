package app.bin0culars.extension.reddit;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteStatement;
import android.os.Handler;
import android.os.Looper;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;
import org.json.JSONObject;

public final class ViewedPosts {

    private static final String PREF_KEY = "hide_viewed_posts";
    private static final String CHOICE_OPENED = "opened";
    private static final String CHOICE_SEEN = "seen";
    private static final String DB_NAME = "bin0culars_viewed_posts.db";
    private static final String TABLE_VIEWED = "viewed";
    private static final int DB_VERSION = 2;
    private static final int MAX_ROWS = 10000;
    private static final int MAX_CACHED_LINKS = 500;
    private static final int CHUNK_SIZE = 500;
    private static final long QUERY_TIMEOUT_SECONDS = 1L;
    private static final String REDDIT_DB_PREFIX = "reddit_db_";
    private static final String REDDIT_DB_INCOGNITO = "reddit_db_incognito";

    public interface LinkInfo {
        String getId();

        String getTitle();

        String getSubredditNamePrefixed();

        boolean getPromoted();
    }

    static final class Post {
        final String id;
        final String title;
        final String community;
        final boolean opened;
        final long time;

        Post(String id, String title, String community, boolean opened, long time) {
            this.id = id;
            this.title = title;
            this.community = community != null ? community : "";
            this.opened = opened;
            this.time = time;
        }
    }

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "bin0culars-viewed-posts");
        thread.setDaemon(true);
        return thread;
    });

    // Marks an ad in LINK_CACHE because Reddit builds an ad Link with promoted=false before copying it with promoted=true.
    private static final String[] PROMOTED = new String[0];

    private static final Map<String, String[]> LINK_CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, String[]>(MAX_CACHED_LINKS + 1, 0.75f, false) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, String[]> eldest) {
                    return size() > MAX_CACHED_LINKS;
                }
            });

    private static SQLiteDatabase database;
    private static boolean pruned;
    // Starts false until the active session is known so incognito activity cannot be recorded first.
    private static volatile boolean recording;

    private ViewedPosts() {
    }

    private static final class DbHelper extends SQLiteOpenHelper {
        DbHelper(Context context) {
            super(context, DB_NAME, null, DB_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS viewed (id TEXT PRIMARY KEY, opened INTEGER NOT NULL, time INTEGER NOT NULL, title TEXT, community TEXT)");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            if (oldVersion < 2) {
                db.execSQL("ALTER TABLE viewed ADD COLUMN title TEXT");
                db.execSQL("ALTER TABLE viewed ADD COLUMN community TEXT");
            }
        }
    }

    private static SQLiteDatabase getDatabase() {
        if (database == null) {
            Context context = ContentTypeFilterPatch.getApplicationContext();
            if (context == null) {
                return null;
            }
            database = new DbHelper(context).getWritableDatabase();
        }
        if (!pruned) {
            pruned = true;
            database.execSQL(
                    "DELETE FROM viewed WHERE id NOT IN (SELECT id FROM viewed ORDER BY time DESC LIMIT " + MAX_ROWS + ")");
        }
        return database;
    }

    static String normaliseId(String id) {
        if (id == null) {
            return null;
        }
        return id.startsWith("t3_") ? id.substring(3) : id;
    }

    public static void onSessionChanged(boolean incognito) {
        recording = !incognito;
    }

    public static void onLinkCreated(Object link) {
        try {
            if (!recording || !(link instanceof LinkInfo) || !isActive()) {
                return;
            }
            LinkInfo info = (LinkInfo) link;
            String norm = normaliseId(info.getId());
            if (norm == null || norm.isEmpty()) {
                return;
            }
            if (info.getPromoted()) {
                LINK_CACHE.put(norm, PROMOTED);
                return;
            }
            String title = trimToNull(info.getTitle());
            if (title == null) {
                return;
            }
            String community = trimToNull(info.getSubredditNamePrefixed());
            synchronized (LINK_CACHE) {
                if (LINK_CACHE.get(norm) != PROMOTED) {
                    LINK_CACHE.put(norm, new String[] { title, community });
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onOpened(String id) {
        try {
            // Suspended coroutine re-entry passes null for the post id.
            if (!recording || id == null || id.isEmpty() || !isActive()) {
                return;
            }
            String norm = normaliseId(id);
            if (norm == null || norm.isEmpty()) {
                return;
            }
            long now = System.currentTimeMillis();
            EXECUTOR.execute(() -> writeOpened(norm, now));
        } catch (Throwable ignored) {
        }
    }

    public static void onSeen(List<?> ids) {
        try {
            // Suspended coroutine re-entry passes null for the id list.
            if (!recording || ids == null || ids.isEmpty() || !CHOICE_SEEN.equals(BinocularsMods.getChoice(PREF_KEY))) {
                return;
            }
            List<String> copy = new ArrayList<>(ids.size());
            for (Object item : ids) {
                if (item instanceof String) {
                    String norm = normaliseId((String) item);
                    if (norm != null && !norm.isEmpty()) {
                        copy.add(norm);
                    }
                }
            }
            if (copy.isEmpty()) {
                return;
            }
            long now = System.currentTimeMillis();
            EXECUTOR.execute(() -> writeSeen(copy, now));
        } catch (Throwable ignored) {
        }
    }

    static Set<String> findViewed(List<String> ids) {
        try {
            if (ids == null || ids.isEmpty()) {
                return Collections.emptySet();
            }
            String choice = BinocularsMods.getChoice(PREF_KEY);
            boolean openedOnly = CHOICE_OPENED.equals(choice);
            if (!openedOnly && !CHOICE_SEEN.equals(choice)) {
                return Collections.emptySet();
            }
            Future<Set<String>> future = EXECUTOR.submit(() -> queryViewed(ids, openedOnly));
            try {
                return future.get(QUERY_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            } catch (TimeoutException e) {
                future.cancel(false);
                return Collections.emptySet();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Collections.emptySet();
        } catch (Throwable ignored) {
            return Collections.emptySet();
        }
    }

    static void remove(String id) {
        try {
            if (id == null || id.isEmpty()) {
                return;
            }
            String norm = normaliseId(id);
            if (norm == null || norm.isEmpty()) {
                return;
            }
            EXECUTOR.execute(() -> {
                try {
                    SQLiteDatabase db = getDatabase();
                    if (db != null) {
                        db.delete(TABLE_VIEWED, "id = ?", new String[] { norm });
                    }
                } catch (Throwable ignored) {
                }
            });
        } catch (Throwable ignored) {
        }
    }

    static void loadPosts(Consumer<List<Post>> callback) {
        if (callback == null) {
            return;
        }
        try {
            EXECUTOR.execute(() -> {
                List<Post> posts = Collections.emptyList();
                try {
                    SQLiteDatabase db = getDatabase();
                    if (db != null) {
                        fillAllMissingTitles(db);
                        posts = readTitledPosts(db);
                    }
                } catch (Throwable ignored) {
                }
                List<Post> result = posts;
                new Handler(Looper.getMainLooper()).post(() -> callback.accept(result));
            });
        } catch (Throwable ignored) {
            new Handler(Looper.getMainLooper()).post(() -> callback.accept(Collections.emptyList()));
        }
    }

    static void clear() {
        LINK_CACHE.clear();
        try {
            EXECUTOR.execute(() -> {
                try {
                    SQLiteDatabase db = getDatabase();
                    if (db != null) {
                        db.delete(TABLE_VIEWED, null, null);
                    }
                } catch (Throwable ignored) {
                }
            });
        } catch (Throwable ignored) {
        }
    }

    static boolean isActive() {
        try {
            String choice = BinocularsMods.getChoice(PREF_KEY);
            return CHOICE_OPENED.equals(choice) || CHOICE_SEEN.equals(choice);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void writeOpened(String id, long time) {
        try {
            SQLiteDatabase db = getDatabase();
            if (db == null) {
                return;
            }
            db.beginTransaction();
            try (SQLiteStatement insertIgnore = db.compileStatement(
                    "INSERT OR IGNORE INTO viewed (id, opened, time) VALUES (?, 1, ?)");
                 SQLiteStatement update = db.compileStatement(
                         "UPDATE viewed SET opened = 1, time = ? WHERE id = ?")) {
                insertIgnore.bindString(1, id);
                insertIgnore.bindLong(2, time);
                insertIgnore.executeInsert();

                update.bindLong(1, time);
                update.bindString(2, id);
                update.executeUpdateDelete();
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
            fillMissingTitles(db, Collections.singletonList(id));
        } catch (Throwable ignored) {
        }
    }

    private static void writeSeen(List<String> ids, long time) {
        try {
            SQLiteDatabase db = getDatabase();
            if (db == null) {
                return;
            }
            db.beginTransaction();
            try (SQLiteStatement insertIgnore = db.compileStatement(
                    "INSERT OR IGNORE INTO viewed (id, opened, time) VALUES (?, 0, ?)");
                 SQLiteStatement updateTime = db.compileStatement(
                         "UPDATE viewed SET time = ? WHERE id = ?")) {
                for (String id : ids) {
                    insertIgnore.bindString(1, id);
                    insertIgnore.bindLong(2, time);
                    insertIgnore.executeInsert();

                    updateTime.bindLong(1, time);
                    updateTime.bindString(2, id);
                    updateTime.executeUpdateDelete();
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
            fillMissingTitles(db, ids);
        } catch (Throwable ignored) {
        }
    }

    private static void fillAllMissingTitles(SQLiteDatabase db) {
        Set<String> missing = new LinkedHashSet<>();
        try (Cursor cursor = db.rawQuery(
                "SELECT id FROM viewed WHERE title IS NULL",
                null)) {
            while (cursor.moveToNext()) {
                String id = cursor.getString(0);
                if (id != null && !id.isEmpty()) {
                    missing.add(id);
                }
            }
        }
        if (!missing.isEmpty()) {
            lookupAndSaveTitles(db, missing);
        }
    }

    private static void fillMissingTitles(SQLiteDatabase db, List<String> candidateIds) {
        if (candidateIds == null || candidateIds.isEmpty()) {
            return;
        }
        List<String> unique = new ArrayList<>(new LinkedHashSet<>(candidateIds));
        Set<String> missing = new LinkedHashSet<>();
        int total = unique.size();
        for (int start = 0; start < total; start += CHUNK_SIZE) {
            List<String> chunk = unique.subList(start, Math.min(start + CHUNK_SIZE, total));
            String sql = "SELECT id FROM viewed WHERE id IN (" + placeholders(chunk.size()) + ") AND title IS NULL";
            String[] args = chunk.toArray(new String[0]);
            try (Cursor cursor = db.rawQuery(sql, args)) {
                while (cursor.moveToNext()) {
                    String id = cursor.getString(0);
                    if (id != null && !id.isEmpty()) {
                        missing.add(id);
                    }
                }
            }
        }
        if (!missing.isEmpty()) {
            lookupAndSaveTitles(db, missing);
        }
    }

    private static void lookupAndSaveTitles(SQLiteDatabase db, Set<String> missing) {
        Map<String, String[]> resolved = snapshotCachedForMissing(missing);
        missing.removeAll(resolved.keySet());

        if (!missing.isEmpty()) {
            Context context = ContentTypeFilterPatch.getApplicationContext();
            String[] dbNames = context != null ? context.databaseList() : null;
            if (dbNames != null) {
                for (String name : dbNames) {
                    if (missing.isEmpty()) {
                        break;
                    }
                    if (!isAccountRedditDb(name)) {
                        continue;
                    }
                    File dbFile = context.getDatabasePath(name);
                    if (!dbFile.exists() || !dbFile.isFile()) {
                        continue;
                    }
                    readTitlesFromRedditDb(dbFile, missing, resolved);
                }
            }
        }

        if (resolved.isEmpty()) {
            return;
        }
        db.beginTransaction();
        try (SQLiteStatement stmt = db.compileStatement(
                "UPDATE viewed SET title = ?, community = ? WHERE id = ?")) {
            for (Map.Entry<String, String[]> entry : resolved.entrySet()) {
                String[] values = entry.getValue();
                stmt.bindString(1, values[0]);
                if (values[1] != null) {
                    stmt.bindString(2, values[1]);
                } else {
                    stmt.bindNull(2);
                }
                stmt.bindString(3, entry.getKey());
                stmt.executeUpdateDelete();
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private static boolean isAccountRedditDb(String name) {
        if (name == null || !name.startsWith(REDDIT_DB_PREFIX)) {
            return false;
        }
        if (REDDIT_DB_INCOGNITO.equals(name)) {
            return false;
        }
        return !name.endsWith("-wal") && !name.endsWith("-shm") && !name.endsWith("-journal");
    }

    private static void readTitlesFromRedditDb(
            File dbFile,
            Set<String> missing,
            Map<String, String[]> resolved) {
        List<String> ids = new ArrayList<>(missing);
        // No-op error handler avoids deleting Reddit's own database if corruption is reported.
        try (SQLiteDatabase redditDb = SQLiteDatabase.openDatabase(
                dbFile.getPath(), null, SQLiteDatabase.OPEN_READONLY, db -> { })) {
            readLinkTitles(redditDb, ids, missing, resolved);
        } catch (Throwable ignored) {
        }
    }

    private static void readLinkTitles(
            SQLiteDatabase redditDb,
            List<String> ids,
            Set<String> missing,
            Map<String, String[]> resolved) {
        int total = ids.size();
        for (int start = 0; start < total; start += CHUNK_SIZE) {
            List<String> chunk = ids.subList(start, Math.min(start + CHUNK_SIZE, total));
            String sql = "SELECT linkId, linkJson FROM link WHERE linkId IN (" + placeholders(chunk.size()) + ")";
            String[] args = chunk.toArray(new String[0]);
            try (Cursor cursor = redditDb.rawQuery(sql, args)) {
                while (cursor.moveToNext()) {
                    String linkId = cursor.getString(0);
                    String jsonStr = cursor.getString(1);
                    if (linkId == null || linkId.isEmpty() || jsonStr == null || jsonStr.isEmpty()) {
                        continue;
                    }
                    try {
                        JSONObject json = new JSONObject(jsonStr);
                        if (json.optBoolean("promoted", false)) {
                            missing.remove(linkId);
                            continue;
                        }
                        String title = optNonEmptyString(json, "title");
                        if (title == null) {
                            continue;
                        }
                        String community = optNonEmptyString(json, "subreddit_name_prefixed");
                        resolved.put(linkId, new String[] { title, community });
                        missing.remove(linkId);
                    } catch (Throwable ignored) {
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static Map<String, String[]> snapshotCachedForMissing(Set<String> missing) {
        Map<String, String[]> cached = new HashMap<>();
        synchronized (LINK_CACHE) {
            Iterator<String> it = missing.iterator();
            while (it.hasNext()) {
                String id = it.next();
                String[] entry = LINK_CACHE.get(id);
                if (entry == PROMOTED) {
                    it.remove();
                } else if (entry != null) {
                    cached.put(id, entry);
                    it.remove();
                }
            }
        }
        return cached;
    }

    private static String optNonEmptyString(JSONObject json, String key) {
        if (json.isNull(key)) {
            return null;
        }
        return trimToNull(json.optString(key, null));
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static List<Post> readTitledPosts(SQLiteDatabase db) {
        List<Post> posts = new ArrayList<>();
        try (Cursor cursor = db.rawQuery(
                "SELECT id, title, community, opened, time FROM viewed WHERE title IS NOT NULL AND title != '' ORDER BY time DESC LIMIT "
                        + MAX_ROWS,
                null)) {
            while (cursor.moveToNext()) {
                String id = cursor.getString(0);
                String title = cursor.getString(1);
                if (id == null || id.isEmpty() || title == null || title.isEmpty()) {
                    continue;
                }
                String community = cursor.isNull(2) ? "" : cursor.getString(2);
                boolean opened = cursor.getInt(3) != 0;
                long time = cursor.getLong(4);
                posts.add(new Post(id, title, community, opened, time));
            }
        }
        return Collections.unmodifiableList(posts);
    }

    private static String placeholders(int count) {
        StringBuilder sb = new StringBuilder(count * 2);
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append('?');
        }
        return sb.toString();
    }

    private static Set<String> queryViewed(List<String> ids, boolean openedOnly) {
        SQLiteDatabase db = getDatabase();
        if (db == null) {
            return Collections.emptySet();
        }
        Set<String> found = new HashSet<>();
        int total = ids.size();
        for (int start = 0; start < total; start += CHUNK_SIZE) {
            int end = Math.min(start + CHUNK_SIZE, total);
            List<String> chunk = ids.subList(start, end);
            StringBuilder sql = new StringBuilder("SELECT id FROM viewed WHERE id IN (")
                    .append(placeholders(chunk.size()))
                    .append(')');
            if (openedOnly) {
                sql.append(" AND opened = 1");
            }
            String[] args = chunk.toArray(new String[0]);
            try (Cursor cursor = db.rawQuery(sql.toString(), args)) {
                while (cursor.moveToNext()) {
                    found.add(cursor.getString(0));
                }
            }
        }
        return found;
    }
}
