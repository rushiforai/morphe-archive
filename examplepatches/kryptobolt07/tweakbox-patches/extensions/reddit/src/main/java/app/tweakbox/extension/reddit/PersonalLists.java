package app.tweakbox.extension.reddit;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import org.json.JSONObject;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** A single writer, per-account no-backup storage. The switches affect only local copies. */
final class PersonalLists {
    static final String SAVED = "saved_index", HISTORY = "history_index", ADULT = "history_adult";
    static final String HIDDEN = "hidden_index", UPVOTED = "upvoted_index", DOWNVOTED = "downvoted_index";
    static final String ARCHIVED = "index_archived", AUTO_SAVE = "save_archived";

    static boolean isFeedList(String key) {
        return HIDDEN.equals(key) || UPVOTED.equals(key) || DOWNVOTED.equals(key);
    }
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static volatile String account;
    private static final Map<String, ListRecord> posts = new LinkedHashMap<>();
    private static final Map<String, Long> opened = new LinkedHashMap<>();
    private static final java.util.Set<String> recent = new java.util.LinkedHashSet<>();
    private static SQLiteDatabase database;
    private static long lastStamp;
    private static volatile long historyRevision;

    private static void resetHistory() {
        historyRevision++;
        PersonalCards.reset();
        recent.clear();
        posts.clear();
        opened.clear();
    }

    static long historyRevision() { return historyRevision; }

    static synchronized void historyCleared(String owner) {
        if (owner == null) return;
        if (owner.equals(account)) {
            resetHistory();
        }
        execute(() -> db().delete("entries", "owner=? AND list=?", new String[]{owner, HISTORY}));
    }

    static void unsaved(String owner, String id) {
        removeFrom(owner, SAVED, id);
    }

    static void removeFrom(String owner, String list, String id) {
        PersonalCards.reset();
        execute(() -> db().delete("entries", "owner=? AND list=? AND id=?", new String[]{owner, list, id}));
    }

    static void voteChanged(String owner, String id, String voteState) {
        if (owner == null || id == null || voteState == null || !owner.equals(account)) return;
        if ("NONE".equals(voteState)) {
            removeFrom(owner, UPVOTED, id);
            removeFrom(owner, DOWNVOTED, id);
            return;
        }
        boolean up = "UP".equals(voteState);
        if (!up && !"DOWN".equals(voteState)) return;
        String add = up ? UPVOTED : DOWNVOTED;
        String remove = up ? DOWNVOTED : UPVOTED;
        JSONObject cached = PersonalListOptions.enabled(owner, add) ? PersonalCards.cached(owner, id) : null;
        removeFrom(owner, remove, id);
        storeCachedOrReset(owner, add, cached);
    }

    static void hideChanged(String owner, String id, String hideState) {
        if (owner == null || id == null || hideState == null || !owner.equals(account)) return;
        if ("NONE".equals(hideState)) {
            removeFrom(owner, HIDDEN, id);
        } else if ("HIDDEN".equals(hideState)) {
            JSONObject cached = PersonalListOptions.enabled(owner, HIDDEN) ? PersonalCards.cached(owner, id) : null;
            storeCachedOrReset(owner, HIDDEN, cached);
        }
    }

    private static void storeCachedOrReset(String owner, String list, JSONObject cached) {
        if (!PersonalListOptions.enabled(owner, list)) return;
        ListRecord row = cached == null ? null : ListRecord.history(cached);
        if (row != null) store(owner, list, java.util.Collections.singletonList(row), false);
        else PersonalListPages.reset(list);
    }

    private PersonalLists() {}

    static synchronized void bind(Object id, boolean privateMode) {
        String next = privateMode || id == null ? null : ArchiveStore.digest(id.toString());
        if (java.util.Objects.equals(next, account)) return;
        resetHistory();
        account = next;
        PersonalSearch.reset();
        SavedPages.reset();
        PersonalListPages.reset();
    }

    static String owner() { return account; }

    static void execute(Runnable work) {
        IO.execute(() -> {
            try { work.run(); }
            catch (RuntimeException error) { Log.w("Tweakbox", "Local list operation failed"); }
        });
    }

    private static SQLiteDatabase db() {
        if (database != null) return database;
        File file = new File(AppContext.get().getNoBackupFilesDir(), "tweakbox_lists.db");
        SQLiteDatabase db = SQLiteDatabase.openOrCreateDatabase(file, null);
        db.execSQL("CREATE TABLE IF NOT EXISTS entries (owner TEXT, list TEXT, id TEXT, post TEXT, title TEXT,"
                + " author TEXT, sub TEXT, kind TEXT, preview TEXT, created INTEGER, adult INTEGER, stamp INTEGER,"
                + " meta TEXT, PRIMARY KEY(owner,list,id))");
        try (Cursor schema = db.rawQuery("SELECT * FROM entries LIMIT 0", null)) {
            if (schema.getColumnIndex("meta") < 0) db.execSQL("ALTER TABLE entries ADD COLUMN meta TEXT");
        }
        db.execSQL("CREATE INDEX IF NOT EXISTS newest ON entries(owner,list,stamp DESC)");
        return database = db;
    }

    static synchronized void archivedOpen(String owner, ListRecord row, long revision) {
        if (revision == historyRevision && PersonalListOptions.enabled(owner, HISTORY))
            store(owner, HISTORY, java.util.Collections.singletonList(row), false);
    }

    static synchronized void recent(String owner, java.util.Collection<?> ids) {
        if (!owner.equals(account) || !PersonalListOptions.enabled(owner, HISTORY)) return;
        recent.clear();
        List<ListRecord> known = new java.util.ArrayList<>();
        for (Object value : ids) {
            String id = recentId(String.valueOf(value));
            if (id == null) continue;
            ListRecord post = posts.get(id);
            if (post == null) recent.add(id);
            else known.add(post);
        }
        java.util.Collections.reverse(known);
        store(owner, HISTORY, known, true);
    }

    static synchronized java.util.Set<String> pending(String owner) {
        if (!owner.equals(account) || !PersonalListOptions.enabled(owner, HISTORY))
            return java.util.Collections.emptySet();
        java.util.List<String> newest = new java.util.ArrayList<>(recent);
        java.util.Collections.reverse(newest);
        java.util.Set<String> pending = new java.util.LinkedHashSet<>(newest);
        pending.addAll(opened.keySet());
        return pending;
    }

    static String recentId(String value) {
        if (value == null) return null;
        if (value.startsWith("PostId(value=") && value.endsWith(")")) value = value.substring(13, value.length() - 1);
        return value.matches("t3_[a-z0-9]{1,13}") ? value : null;
    }

    /** Normalizes a post identifier ({@code t3_<id>}, bare {@code <id>}, or {@code PostId(value=...)}) to {@code t3_<id>}. */
    static String normalizePostId(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        if (trimmed.startsWith("PostId(value=") && trimmed.endsWith(")")) {
            trimmed = trimmed.substring(13, trimmed.length() - 1).trim();
        }
        if (trimmed.matches("t3_[a-z0-9]{1,13}")) return trimmed;
        if (trimmed.matches("[a-z0-9]{1,13}")) return "t3_" + trimmed;
        return null;
    }

    /**
     * Records a confirmed user open of a post (including cache hits). Moves an existing permitted row to the front
     * immediately, writes fresh metadata if already cached in this session, or queues a lookup for the next History open.
     */
    static synchronized void visited(String owner, String rawId) {
        String id = normalizePostId(rawId);
        if (owner == null || id == null || !owner.equals(account) || !PersonalListOptions.enabled(owner, HISTORY)) return;
        long revision = historyRevision;
        ListRecord info = posts.get(id);
        if (info == null) {
            JSONObject cached = PersonalCards.cached(owner, id);
            if (cached != null) info = ListRecord.history(cached);
        }
        if (info != null) {
            if (info.adult && (!PersonalListOptions.enabled(owner, ADULT) || !NsfwPolicy.allowed())) {
                opened.remove(id);
                recent.remove(id);
                return;
            }
            posts.put(id, info);
            if (posts.size() > 100) posts.remove(posts.keySet().iterator().next());
            opened.remove(id);
            recent.remove(id);
            store(owner, HISTORY, java.util.Collections.singletonList(info), false);
            return;
        }
        opened.remove(id);
        opened.put(id, System.currentTimeMillis());
        if (opened.size() > 50) opened.remove(opened.keySet().iterator().next());
        recent.remove(id);
        bump(owner, id, revision);
    }

    private static void bump(String owner, String id, long revision) {
        execute(() -> {
            if (revision != historyRevision || !owner.equals(account)
                    || !PersonalListOptions.enabled(owner, HISTORY)) return;
            boolean allowAdult = PersonalListOptions.enabled(owner, ADULT) && NsfwPolicy.allowed();
            SQLiteDatabase db = db();
            long stamp = nextStamp(1);
            android.content.ContentValues cv = new android.content.ContentValues(1);
            cv.put("stamp", stamp);
            int updated = db.update("entries", cv,
                    "owner=? AND list=? AND id=?" + (allowAdult ? "" : " AND adult=0"),
                    new String[]{owner, HISTORY, id});
            if (updated > 0) {
                synchronized (PersonalLists.class) {
                    if (revision == historyRevision) opened.remove(id);
                }
            }
        });
    }

    static synchronized void detail(String owner, String id, ListRecord info, long revision) {
        if (revision != historyRevision || owner == null || !owner.equals(account) || !PersonalListOptions.enabled(owner, HISTORY) || id == null) return;
        if (info != null) {
            if (info.adult && (!PersonalListOptions.enabled(owner, ADULT) || !NsfwPolicy.allowed())) {
                opened.remove(id);
                recent.remove(id);
                return;
            }
            posts.put(id, info);
            if (posts.size() > 100) posts.remove(posts.keySet().iterator().next());
            if (opened.remove(id) != null) {
                recent.remove(id);
                store(owner, HISTORY, java.util.Collections.singletonList(info), false);
                return;
            }
            if (recent.remove(id)) {
                store(owner, HISTORY, java.util.Collections.singletonList(info), true);
            }
            return;
        }
        opened.remove(id);
        opened.put(id, System.currentTimeMillis());
        if (opened.size() > 50) opened.remove(opened.keySet().iterator().next());
        if (!posts.containsKey(id)) return;
        opened.remove(id);
        recent.remove(id);
        store(owner, HISTORY, java.util.Collections.singletonList(posts.get(id)), false);
    }

    private static long nextStamp(int count) {
        long stamp = Math.max(System.currentTimeMillis() * 1000, lastStamp + count);
        lastStamp = stamp;
        return stamp;
    }

    static void store(String owner, String list, List<ListRecord> rows, boolean older) {
        if (owner == null || rows.isEmpty()) return;
        execute(() -> {
            if (!owner.equals(account) || !PersonalListOptions.enabled(owner, list)) return;
            SQLiteDatabase db = db();
            db.beginTransaction();
            try {
                long stamp = nextStamp(rows.size());
                if (older) try (Cursor c = db.rawQuery("SELECT MIN(stamp) FROM entries WHERE owner=? AND list=?", new String[]{owner, list})) {
                    if (c.moveToFirst() && !c.isNull(0)) stamp = c.getLong(0) - 1;
                }
                boolean allowAdult = HISTORY.equals(list)
                        ? PersonalListOptions.enabled(owner, ADULT) && NsfwPolicy.allowed()
                        : !NsfwPolicy.hidden();
                for (ListRecord row : rows) {
                    if (row.adult && !allowAdult) continue;
                    db.execSQL("INSERT OR " + (older ? "IGNORE" : "REPLACE") + " INTO entries VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)",
                            new Object[]{owner,list,row.id,row.post,row.title,row.author,row.community,row.type,
                                    row.preview,row.created,row.adult ? 1 : 0,stamp--,
                                    row.meta().length() == 0 ? null : row.meta().toString()});
                }
                trim(owner, list);
                db.setTransactionSuccessful();
            } finally { db.endTransaction(); }
        });
    }

    static void trim(String owner, String list) {
        int max = PersonalListOptions.limit(owner, list);
        if (max == 0 || owner == null) return;
        db().execSQL("DELETE FROM entries WHERE rowid IN (SELECT rowid FROM entries WHERE owner=? AND list=?"
                + " ORDER BY stamp DESC LIMIT -1 OFFSET ?)", new Object[]{owner,list,max});
    }

    static synchronized void clear(String owner, String key) {
        if (SAVED.equals(key)) { SavedPages.reset(); PersonalCards.reset(); }
        if (isFeedList(key)) { PersonalListPages.reset(key); PersonalCards.reset(); }
        boolean adult = ADULT.equals(key);
        String list = adult ? HISTORY : key;
        if (HISTORY.equals(list)) resetHistory();
        execute(() -> db().delete("entries", "owner=? AND list=?" + (adult ? " AND adult=1" : ""),
                new String[]{owner, list}));
    }

    static <T> T read(java.util.concurrent.Callable<T> query) throws Exception {
        return IO.submit(query).get(5, java.util.concurrent.TimeUnit.SECONDS);
    }

    static List<ListRecord> matches(String owner, String list, String[] words, int offset, int limit) {
        List<ListRecord> hits = new java.util.ArrayList<>();
        if (owner == null || !owner.equals(account) || !PersonalListOptions.enabled(owner, list)) return hits;
        boolean adult = HISTORY.equals(list) ? PersonalListOptions.enabled(owner, ADULT) && NsfwPolicy.allowed() : !NsfwPolicy.hidden();
        try (Cursor c = db().rawQuery("SELECT id,post,title,author,sub,kind,preview,created,adult,meta FROM entries"
                + " WHERE owner=? AND list=?" + (adult ? "" : " AND adult=0") + " ORDER BY stamp DESC, id",
                new String[]{owner,list})) {
            while (c.moveToNext()) {
                ListRecord row = new ListRecord(c.getString(0), c.getString(1), c.getString(2),
                        c.getString(3), c.getString(4), c.getString(5), c.getString(6), c.getLong(7),
                        c.getInt(8) != 0);
                if (!row.matches(words, null, null, null)) continue;
                if (offset > 0) {
                    offset--;
                    continue;
                }
                if (!c.isNull(9)) {
                    try { row = row.withMetadata(new org.json.JSONObject(c.getString(9))); }
                    catch (org.json.JSONException invalid) { Log.w("Tweakbox", "Unreadable list metadata"); }
                }
                hits.add(row);
                if (hits.size() == limit) break;
            }
        }
        return hits;
    }
}
