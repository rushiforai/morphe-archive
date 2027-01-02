package org.classicbudget.patch;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteDatabaseLockedException;
import android.os.SystemClock;
import java.io.*;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * The budget file read beside the app's own connection. The original keeps SQLite's rollback journal, so a sync
 * that writes holds the file alone: everyone else gets SQLiteDatabaseLockedException after 2.5 seconds, at the first
 * query. After an import that lasted for the whole recalculation and closed the reports with an error.
 */
final class BudgetFile {
    /** For background threads: longer than any sync of a large budget holds the file. */
    static final long PATIENCE = TimeUnit.SECONDS.toMillis(90);
    /** For the sync's own thread and the drawing thread: only what SQLite itself waits. */
    static final long AT_ONCE = 0;

    interface Read<T> { T from(SQLiteDatabase db) throws Exception; }

    private BudgetFile() { }

    /** For a catch that takes any problem as "no": a file held by a sync is no answer, the whole read starts again. */
    static void unlessBusy(Exception problem) {
        if (problem instanceof SQLiteDatabaseLockedException) throw (SQLiteDatabaseLockedException) problem;
    }

    /**
     * The app's own connection, when the calling thread is inside a transaction there: a budget being loaded again reads
     * this phone's registration in the middle of one, and any other connection would wait for this very thread.
     */
    private static SQLiteDatabase ownTransaction(File file) {
        try {
            Class<?> app = Class.forName("com.youneedabudget.ynab.core.app.d");
            java.lang.reflect.Field open = app.getDeclaredField("h");
            open.setAccessible(true);
            Object running = app.getMethod("j").invoke(null);
            Map<?, ?> budgets = running == null ? null : (Map<?, ?>) open.get(running);
            if (budgets == null) return null;
            synchronized (budgets) {
                for (Object budget : budgets.values()) {
                    if (!file.getName().equals(BudgetStore.no(budget, "j"))) continue;
                    SQLiteDatabase db = (SQLiteDatabase) BudgetStore.no(budget, "h");
                    if (db != null && db.isOpen() && db.inTransaction()) return db;
                }
            }
        } catch (Exception | LinkageError unknown) {
            android.util.Log.w("ClassicBudgetPlus", "BudgetFile.ownTransaction " + unknown.getClass().getSimpleName());
        }
        return null;
    }

    /** The calling thread is in the middle of changing this budget: what it reads there may still be undone. */
    static boolean changing(File file) { return ownTransaction(file) != null; }

    /** Runs a read, and runs it again from the start when a sync took the file before or during it. */
    static <T> T read(File file, long patience, Read<T> work) throws Exception {
        SQLiteDatabase own = ownTransaction(file);
        if (own != null) return work.from(own);
        long end = SystemClock.elapsedRealtime() + patience;
        while (true) {
            try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getPath(), null, SQLiteDatabase.OPEN_READONLY)) {
                return work.from(db);
            } catch (SQLiteDatabaseLockedException busy) {
                if (SystemClock.elapsedRealtime() >= end) throw busy;
            }
            SystemClock.sleep(100);
        }
    }

    /** Budgets have a few megabytes. A larger file is copied piece by piece, so that it does not have to fit in memory. */
    private static final int AT_ONE_GO = 24 << 20;

    /**
     * A consistent copy for a screen that goes on reading while syncs write. SQLite's read lock keeps every writer out, and
     * the original closes with an error when its own write waits longer than 2.5 seconds. So the file is only read under the
     * lock; the copy is written afterwards, which can take long on a busy phone.
     */
    static void copy(File source, File target, long patience) throws Exception {
        byte[] whole = read(source, patience, db -> {
            db.execSQL("SAVEPOINT copying");
            try {
                try (Cursor first = db.rawQuery("SELECT COUNT(*) FROM sqlite_master", null)) { first.moveToFirst(); }   // takes the read lock
                if (source.length() <= AT_ONE_GO) {
                    byte[] all = new byte[(int) source.length()];
                    try (DataInputStream in = new DataInputStream(new FileInputStream(source))) { in.readFully(all); }
                    return all;
                }
                try (InputStream in = new FileInputStream(source); OutputStream out = new FileOutputStream(target)) {
                    byte[] part = new byte[1 << 16];
                    for (int n; (n = in.read(part)) > 0;) out.write(part, 0, n);
                }
            } finally { db.execSQL("RELEASE copying"); }
            return null;
        });
        if (whole != null) try (OutputStream out = new FileOutputStream(target)) { out.write(whole); }
    }

    /**
     * Returns when the budget can be read: by a connection of its own and, for a screen that also writes, by the app's own,
     * which a sync keeps busy for a whole import. Any other problem ends the waiting at once; the screen then says it.
     */
    static void awaitFree(android.content.Context context, File file, boolean withApp) {
        try {
            read(file, PATIENCE, db -> {
                try (Cursor first = db.rawQuery("SELECT COUNT(*) FROM sqlite_master", null)) { first.moveToFirst(); }
                return null;
            });
            if (withApp) BudgetStore.open(context).value("curLocaleLang");
        } catch (Exception told) { android.util.Log.w("ClassicBudgetPlus", "BudgetFile.awaitFree", told); }
    }

    /** SQLite's own counter of saved changes (bytes 24-27 of the file), readable at any time; -1 when there is no file. */
    static int changes(File file) {
        try (RandomAccessFile in = new RandomAccessFile(file, "r")) {
            in.seek(24);
            return in.readInt();
        } catch (IOException missing) { return -1; }
    }
}
