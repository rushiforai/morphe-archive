package app.template.extension.learnwords;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Learned words: kept in memory for instant lookups while typing, written behind to a private
 * SQLite file on a background thread. Everything stays on the phone.
 */
final class WordStore {
    /** A word is suggested only after it has been typed this many times. */
    static final int MIN_COUNT = 2;
    /** After a single letter only words typed at least this often are suggested (real habits). */
    static final int STRONG_COUNT = 6;
    private static final int MAX_WORDS = 20000;
    private static final String DB_NAME = "learned_words.db";

    private final Object lock = new Object();
    private final WordIndex index = new WordIndex(MAX_WORDS);
    private ExecutorService io;
    private SQLiteDatabase db;
    private boolean opening;
    private volatile boolean ready;

    /** Loads the saved words in the background. Safe to call often; retries after a failure. */
    void open(final Context context) {
        synchronized (lock) {
            if (ready || opening) {
                return;
            }
            opening = true;
            if (io == null) {
                io = Executors.newSingleThreadExecutor(r -> {
                    Thread thread = new Thread(r, "learnwords-io");
                    thread.setDaemon(true);
                    return thread;
                });
            }
        }
        io.execute(() -> {
            try {
                SQLiteDatabase opened = new Helper(context).getWritableDatabase();
                List<WordIndex.Entry> rows = readAll(opened);
                synchronized (lock) {
                    db = opened;
                    for (WordIndex.Entry row : rows) {
                        index.load(row);
                    }
                    ready = true;
                }
            } catch (Throwable ignored) {
                // Storage not available (for example before first unlock): try again next time.
            } finally {
                synchronized (lock) {
                    opening = false;
                }
            }
        });
    }

    void learn(String word, long now) {
        if (!ready) {
            return;
        }
        final WordIndex.Entry snapshot;
        final List<String> evicted = new ArrayList<>();
        synchronized (lock) {
            snapshot = index.learn(word, now, evicted).copy();
        }
        io.execute(() -> {
            try {
                SQLiteDatabase target;
                synchronized (lock) {
                    target = db;
                }
                if (target == null) {
                    return;
                }
                target.insertWithOnConflict("words", null, values(snapshot),
                        SQLiteDatabase.CONFLICT_REPLACE);
                for (String key : evicted) {
                    target.delete("words", "k = ?", new String[] {key});
                }
            } catch (Throwable ignored) {
                // A failed write only loses one count.
            }
        });
    }

    private static ContentValues values(WordIndex.Entry row) {
        ContentValues values = new ContentValues();
        values.put("k", row.key);
        values.put("disp", row.display);
        values.put("cnt", row.count);
        values.put("ts", row.last);
        values.put("first_ts", row.first);
        return values;
    }

    /** Waits (on a background thread only) until the saved words are loaded. */
    boolean awaitReady(long timeoutMs) {
        long end = System.currentTimeMillis() + timeoutMs;
        while (!ready && System.currentTimeMillis() < end) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        return ready;
    }

    int size() {
        synchronized (lock) {
            return index.size();
        }
    }

    /** Copies of every learned word, most used first. */
    List<WordIndex.Entry> snapshot() {
        synchronized (lock) {
            return index.snapshot();
        }
    }

    /**
     * Merges imported words into memory and the database. Returns how many words were added or
     * changed, or -1 when the store is not ready. Blocks until written: call off the main thread.
     */
    int merge(List<WordIndex.Entry> incoming) {
        if (!ready) {
            return -1;
        }
        final List<WordIndex.Entry> changed = new ArrayList<>();
        final List<String> evicted = new ArrayList<>();
        final SQLiteDatabase target;
        synchronized (lock) {
            for (WordIndex.Entry entry : incoming) {
                WordIndex.Entry copy = index.merge(entry.key, entry.display, entry.count,
                        entry.last, entry.first, evicted);
                if (copy != null) {
                    changed.add(copy);
                }
            }
            target = db;
        }
        if (target == null || changed.isEmpty()) {
            return changed.size();
        }
        Future<?> write = io.submit(() -> {
            target.beginTransaction();
            try {
                for (WordIndex.Entry row : changed) {
                    target.insertWithOnConflict("words", null, values(row),
                            SQLiteDatabase.CONFLICT_REPLACE);
                }
                for (String key : evicted) {
                    target.delete("words", "k = ?", new String[] {key});
                }
                target.setTransactionSuccessful();
            } finally {
                target.endTransaction();
            }
        });
        try {
            write.get();
        } catch (Throwable ignored) {
            // The words are already in memory; a failed write only loses them after a restart.
        }
        return changed.size();
    }

    /** Display forms of the best matches for what is typed so far. */
    List<String> suggest(String typedPrefix, int limit) {
        List<String> out = new ArrayList<>();
        if (!ready) {
            return out;
        }
        String prefixKey = WordText.key(typedPrefix);
        int minCount = WordText.letterCount(typedPrefix) >= 2 ? MIN_COUNT : STRONG_COUNT;
        synchronized (lock) {
            for (WordIndex.Entry entry
                    : index.suggest(prefixKey, limit, minCount, System.currentTimeMillis())) {
                out.add(entry.display);
            }
        }
        return out;
    }

    private static List<WordIndex.Entry> readAll(SQLiteDatabase database) {
        List<WordIndex.Entry> rows = new ArrayList<>();
        Cursor cursor = database.rawQuery("SELECT k, disp, cnt, ts, first_ts FROM words", null);
        try {
            while (cursor.moveToNext()) {
                long last = cursor.getLong(3);
                long first = cursor.getLong(4);
                rows.add(new WordIndex.Entry(cursor.getString(0), cursor.getString(1),
                        cursor.getInt(2), last, first > 0 ? first : last));
            }
        } finally {
            cursor.close();
        }
        return rows;
    }

    private static final class Helper extends SQLiteOpenHelper {
        Helper(Context context) {
            super(context, DB_NAME, null, 2);
        }

        @Override
        public void onCreate(SQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS words ("
                    + "k TEXT PRIMARY KEY, disp TEXT NOT NULL, cnt INTEGER NOT NULL, "
                    + "ts INTEGER NOT NULL, first_ts INTEGER NOT NULL DEFAULT 0)");
        }

        @Override
        public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
            if (oldVersion < 2) {
                // Words learned before this version have no first-added time: the time they were
                // last typed is the closest thing known.
                database.execSQL("ALTER TABLE words ADD COLUMN first_ts INTEGER NOT NULL DEFAULT 0");
                database.execSQL("UPDATE words SET first_ts = ts");
            }
        }
    }
}
