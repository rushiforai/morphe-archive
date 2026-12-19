package app.tweakbox.extension.reddit;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** A single writer, per-account no-backup storage. The switches affect only local copies. */
final class PersonalLists {
    static final String SAVED = "saved_index", HISTORY = "history_index", ADULT = "history_adult";
    static final String ARCHIVED = "index_archived", AUTO_SAVE = "save_archived";
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static volatile String account;
    private static final Map<String, ListRecord> posts = new LinkedHashMap<>();
    private static final Map<String, Long> opened = new LinkedHashMap<>();
    private static SQLiteDatabase database;
    private static long lastStamp;
    private static volatile long historyRevision;

    static long historyRevision() { return historyRevision; }

    static synchronized void historyCleared(String owner) {
        if (owner == null) return;
        if (owner.equals(account)) {
            historyRevision++;
            posts.clear();
            opened.clear();
        }
        execute(() -> db().delete("entries", "owner=? AND list=?", new String[]{owner, HISTORY}));
    }

    static void unsaved(String owner, String id) {
        execute(() -> db().delete("entries", "owner=? AND list=? AND id=?", new String[]{owner, SAVED, id}));
    }

    private PersonalLists() {}

    static synchronized void bind(Object id, boolean privateMode) {
        String next = privateMode || id == null ? null : ArchiveStore.digest(id.toString());
        if (java.util.Objects.equals(next, account)) return;
        posts.clear();
        opened.clear();
        historyRevision++;
        account = next;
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
                + " PRIMARY KEY(owner,list,id))");
        db.execSQL("CREATE INDEX IF NOT EXISTS newest ON entries(owner,list,stamp DESC)");
        return database = db;
    }

    static synchronized void archivedOpen(String owner, ListRecord row, long revision) {
        if (revision == historyRevision && PersonalListOptions.enabled(owner, HISTORY))
            store(owner, HISTORY, java.util.Collections.singletonList(row), false);
    }

    static synchronized void detail(String owner, String id, ListRecord info, long revision) {
        if (revision != historyRevision || owner == null || !owner.equals(account) || !PersonalListOptions.enabled(owner, HISTORY) || id == null) return;
        if (info != null) {
            if (info.adult && (!PersonalListOptions.enabled(owner, ADULT) || !NsfwPolicy.allowed())) return;
            posts.put(id, info);
        } else opened.put(id, System.currentTimeMillis());
        if (posts.size() > 100) posts.remove(posts.keySet().iterator().next());
        if (opened.size() > 50) opened.remove(opened.keySet().iterator().next());
        if (!posts.containsKey(id) || !opened.containsKey(id)) return;
        if (System.currentTimeMillis() - opened.remove(id) > 60000) return;
        store(owner, HISTORY, java.util.Collections.singletonList(posts.get(id)), false);
    }

    static void store(String owner, String list, List<ListRecord> rows, boolean older) {
        if (owner == null || rows.isEmpty()) return;
        execute(() -> {
            if (!owner.equals(account) || !PersonalListOptions.enabled(owner, list)) return;
            SQLiteDatabase db = db();
            db.beginTransaction();
            try {
                long stamp = Math.max(System.currentTimeMillis() * 1000, lastStamp + rows.size());
                lastStamp = stamp;
                if (older) try (Cursor c = db.rawQuery("SELECT MIN(stamp) FROM entries WHERE owner=? AND list=? AND kind"
                        + ("COMMENT".equals(rows.get(0).type) ? "=" : "<>") + "'COMMENT'", new String[]{owner, list})) {
                    if (c.moveToFirst() && !c.isNull(0)) stamp = c.getLong(0) - 1;
                }
                boolean allowAdult = !HISTORY.equals(list) || PersonalListOptions.enabled(owner, ADULT) && NsfwPolicy.allowed();
                for (ListRecord row : rows) {
                    if (row.adult && !allowAdult) continue;
                    db.execSQL("INSERT OR " + (older ? "IGNORE" : "REPLACE") + " INTO entries VALUES(?,?,?,?,?,?,?,?,?,?,?,?)",
                            new Object[]{owner,list,row.id,row.post,row.title,row.author,row.community,row.type,
                                    row.preview,row.created,row.adult ? 1 : 0,stamp--});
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
        boolean adult = ADULT.equals(key);
        String list = adult ? HISTORY : key;
        if (HISTORY.equals(list)) { historyRevision++; posts.clear(); opened.clear(); }
        execute(() -> db().delete("entries", "owner=? AND list=?" + (adult ? " AND adult=1" : ""),
                new String[]{owner, list}));
    }

    static void scan(String owner, String list, java.util.function.Consumer<ListRecord> visitor) {
        if (owner == null || !owner.equals(account) || !PersonalListOptions.enabled(owner, list)) return;
        boolean adult = HISTORY.equals(list) ? PersonalListOptions.enabled(owner, ADULT) && NsfwPolicy.allowed() : !NsfwPolicy.hidden();
        try (Cursor c = db().rawQuery("SELECT id,post,title,author,sub,kind,preview,created,adult FROM entries"
                + " WHERE owner=? AND list=?" + (adult ? "" : " AND adult=0") + " ORDER BY stamp DESC",
                new String[]{owner,list})) {
            while (c.moveToNext()) visitor.accept(new ListRecord(c.getString(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getString(4), c.getString(5), c.getString(6), c.getLong(7), c.getInt(8) != 0));
        }
    }
}
