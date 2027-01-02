package app.classicbudget.extension;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import org.classicbudget.patch.BackendSelector;

/** Gates for original behaviour that is only verified with Dropbox. */
public final class SyncGate {
    private SyncGate() {}

    /**
     * Scheduled transactions are entered on the phone only with Dropbox (original behaviour).
     * With Koofr / WebDAV / folder the desktop enters them, as in the tested MULTI build.
     */
    public static boolean scheduledAllowed() {
        try {
            String kind = BackendSelector.chosen();
            return kind == null || BackendSelector.DROPBOX.equals(kind);
        } catch (Throwable t) {
            return true;
        }
    }

    /**
     * Plus end dates of scheduled transactions (ScheduleEnd), applied right before the original
     * scheduler posts due occurrences on the phone: the last occurrence becomes Once and an ended
     * schedule is removed, so the scheduler never posts past the end. Failures are only logged;
     * the original scheduler then runs exactly as before.
     */
    public static void beforeScheduled(android.content.Context context, Object budget) {
        WAITING.remove();
        try {
            if (!scheduledAllowed() || context == null || budget == null) return;
            java.util.List<String> changes = org.classicbudget.patch.ScheduledStore.beforeScheduler(context, budget);
            if (!changes.isEmpty()) android.util.Log.i("ClassicBudgetPlus", "Schedule end dates: " + changes.size());
        } catch (Throwable t) {
            android.util.Log.w("ClassicBudgetPlus", "SyncGate.beforeScheduled", t);
        }
        try {
            if (!scheduledAllowed() || budget == null) return;
            Set<Long> waiting = org.classicbudget.patch.ScheduledStore.refused(database(budgetOf(budget)));
            if (!waiting.isEmpty()) android.util.Log.i("ClassicBudgetPlus", "Schedules that wait (no category): " + waiting.size());
            WAITING.set(waiting);
        } catch (Throwable t) {
            android.util.Log.w("ClassicBudgetPlus", "SyncGate.refused", t);
        }
    }

    /**
     * Marks what the exporter has just published, in the exporter's own transaction. The original marked by guid alone:
     * an entry changed or deleted while its upload was running (seconds, longer on a weak network) was marked as sent
     * although only its older version had gone out, and no device ever got the newer one (proven on 1.0.8-dev.6). Now
     * a row is marked only when it still has the version that was sent; a newer one goes out with the next sync.
     * A failure is passed on: the transaction is undone, as in the original, and the same change set is sent again.
     */
    public static void markSent(Object budget, Object[] items) throws Exception {
        if (items == null || items.length == 0) return;
        SQLiteDatabase db = database(budget);
        java.lang.reflect.Field map = Class.forName("com.youneedabudget.ynab.core.backend.h").getDeclaredField("a");
        map.setAccessible(true);
        Map<?, ?> tables = (Map<?, ?>) map.get(null);
        java.lang.reflect.Method name = Class.forName("com.youneedabudget.ynab.core.c.k").getMethod("a");
        for (Object item : items) {
            String table = (String) name.invoke(tables.get(field(item, "entityType")));
            markSent(db, table, item);
            // The parts of a split are rows of the same table and have versions of their own.
            Object[] parts = (Object[]) field(item, "subTransactions");
            if (parts != null) for (Object part : parts) markSent(db, table, part);
        }
    }

    private static void markSent(SQLiteDatabase db, String table, Object item) throws Exception {
        Object guid = field(item, "entityId"), version = field(item, "entityVersion");
        if (version == null) db.execSQL("UPDATE " + table + " SET synced = 1 WHERE guid = ?", new Object[]{guid});
        else db.execSQL("UPDATE " + table + " SET synced = 1 WHERE guid = ? AND version = ?", new Object[]{guid, version});
    }

    private static Object field(Object item, String name) throws Exception {
        java.lang.reflect.Field field = item.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(item);
    }

    /**
     * Called right before the original recalculates category balances. For every category it reads the whole table of
     * entries, for every budgeted month of the category once more: over a minute on a budget of 10 000 entries, with the
     * budget held all that time. These indexes give the same rows about ten times faster. Plain columns only, so any
     * version of SQLite can read the file. Without them the recalculation is slow, never wrong.
     */
    public static void categoryIndexes(Object budget) {
        try {
            SQLiteDatabase db = database(budget);
            db.execSQL("CREATE INDEX IF NOT EXISTS cbTxnCategory ON txnTable(categoryId, date)");
            db.execSQL("CREATE INDEX IF NOT EXISTS cbMonthlyCategory ON monthlyBudgetTable(categoryId, date)");
        } catch (Throwable t) {
            android.util.Log.w("ClassicBudgetPlus", "SyncGate.categoryIndexes", t);
        }
    }

    /** Schedules that the original saver would refuse, for the run of the scheduler that follows on the same thread. */
    private static final ThreadLocal<Set<Long>> WAITING = new ThreadLocal<Set<Long>>();

    /** Test every occurrence, including dates caught up within one call of the native scheduler. */
    public static boolean scheduledDateAllowed(boolean due, a.a.a occurrence, Cursor schedule) {
        if (!due) return false;
        Set<Long> waiting = WAITING.get();
        if (waiting != null && waiting.contains(schedule.getLong(0))) return false;
        String end = org.classicbudget.patch.ScheduleEnd.parse(schedule.getString(5));
        return end == null || occurrence.a(new a.a.a(end));
    }

    /*
     * Balances after imports (13.11, real-budget copy on a folder backend): after transactions from
     * the desktop were imported, categoryTable.currentBal (shown by the original category lists)
     * stayed as before, e.g. -1.23 instead of -8.13; account balances only caught up at the next
     * budget open. The original full recalculation fixes it but took 73 s on 10 000 transactions
     * while holding a database transaction, so only the categories touched by the import are
     * recalculated, with the original per-category routine (DbTableCategory.a(budget, ids)).
     *
     * DiffImporter.a(context, localBudget, provider) is wrapped: beforeDiffImport at its start
     * records version and category of every transaction and monthly budget row, afterDiffImport
     * at its end compares. SyncService runs imports on one thread, so one snapshot is enough.
     */
    private static Map<Long, String> snapshot;

    private static final String ROWS =
            "SELECT 't'||_id, version, categoryId, deleted FROM txnTable "
            + "UNION ALL SELECT 'm'||_id, version, categoryId, 0 FROM monthlyBudgetTable";

    public static void beforeDiffImport(Object localBudget) {
        snapshot = null;
        try {
            if (scheduledAllowed() || localBudget == null) return;
            snapshot = rows(database(budgetOf(localBudget)));
        } catch (Throwable t) {
            android.util.Log.w("ClassicBudgetPlus", "SyncGate.beforeDiffImport", t);
        }
    }

    /** With Dropbox nothing changes; otherwise recalculates what files from other devices changed. */
    public static void afterDiffImport(Object localBudget, Object result) {
        Map<Long, String> before = snapshot;
        snapshot = null;
        try {
            if (scheduledAllowed() || localBudget == null || result == null) return;
            int imported = result.getClass().getField("a").getInt(result);
            if (imported <= 0) return;
            mergeSchedules(localBudget);
            Object budget = budgetOf(localBudget);
            if (before == null) {
                android.util.Log.w("ClassicBudgetPlus", "SyncGate: no snapshot, full recalculation");
                recomputeAll(budget);
                return;
            }
            recompute(budget, changed(before, rows(database(budget))));
        } catch (Throwable t) {
            android.util.Log.w("ClassicBudgetPlus", "SyncGate.afterDiffImport", t);
        }
    }

    /** The categories whose balances may differ between two calls of rows(). */
    public static Set<Long> changed(Map<Long, String> before, Map<Long, String> after) {
        Set<Long> categories = new LinkedHashSet<Long>();
        collectChanged(before, after, categories);
        collectChanged(after, before, categories);
        return categories;
    }

    /** Categories of rows that are new, gone or have another version/category/deleted flag in "other". */
    static void collectChanged(Map<Long, String> rows, Map<Long, String> other, Set<Long> categories) {
        for (Map.Entry<Long, String> row : rows.entrySet()) {
            if (row.getValue().equals(other.get(row.getKey()))) continue;
            String category = row.getValue().split("\\|", -1)[1];
            if (!category.isEmpty()) categories.add(Long.valueOf(category));
        }
    }

    /** key: row id, doubled, +1 for monthly budget rows; value: "version|categoryId|deleted". */
    public static Map<Long, String> rows(SQLiteDatabase db) {
        Map<Long, String> rows = new HashMap<Long, String>();
        Cursor c = db.rawQuery(ROWS, null);
        try {
            while (c.moveToNext()) {
                String key = c.getString(0);
                long id = Long.parseLong(key.substring(1)) * 2 + (key.charAt(0) == 't' ? 0 : 1);
                String category = c.isNull(2) ? "" : Long.toString(c.getLong(2));
                rows.put(id, c.getString(1) + "|" + category + "|" + c.getInt(3));
            }
        } finally {
            c.close();
        }
        return rows;
    }

    /** The phone's scheduler does not run with these backends, so this follows the import directly. */
    private static void mergeSchedules(Object localBudget) {
        try {
            Object context = Class.forName("com.youneedabudget.ynab.core.app.d").getMethod("i").invoke(null);
            org.classicbudget.patch.ScheduledStore.mergeConflicts((android.content.Context) context, localBudget);
        } catch (Throwable t) {
            android.util.Log.w("ClassicBudgetPlus", "SyncGate.mergeSchedules", t);
        }
    }

    static Object budgetOf(Object localBudget) throws Exception {
        return localBudget.getClass().getMethod("i").invoke(localBudget);
    }

    static SQLiteDatabase database(Object budget) throws Exception {
        return (SQLiteDatabase) budget.getClass().getMethod("c").invoke(budget);
    }

    /** Original routines: DbTableAccount.c(db) for accounts, DbTableCategory.a(budget, ids) for categories. */
    public static void recompute(Object budget, Set<Long> categories) throws Exception {
        long started = System.currentTimeMillis();
        SQLiteDatabase db = database(budget);
        Object accounts = Class.forName("com.youneedabudget.ynab.core.c.l").getMethod("d").invoke(null);
        db.beginTransaction();
        try {
            accounts.getClass().getMethod("c", SQLiteDatabase.class).invoke(accounts, db);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        long accountsDone = System.currentTimeMillis();
        if (!categories.isEmpty()) {
            Class<?> budgetClass = Class.forName("com.youneedabudget.ynab.core.c.f");
            Object table = Class.forName("com.youneedabudget.ynab.core.c.m").getMethod("d").invoke(null);
            // The original routine opens its own transaction.
            table.getClass().getMethod("a", budgetClass, Iterable.class).invoke(table, budget, categories);
        }
        budget.getClass().getMethod("d").invoke(budget);
        android.util.Log.i("ClassicBudgetPlus", "SyncGate recompute done categories=" + categories.size()
                + " accountsMs=" + (accountsDone - started) + " ms=" + (System.currentTimeMillis() - started));
    }

    /** Fallback only: the original full recalculation used by the full import (slow on big budgets). */
    static void recomputeAll(Object budget) throws Exception {
        long started = System.currentTimeMillis();
        SQLiteDatabase db = database(budget);
        Class<?> budgetClass = Class.forName("com.youneedabudget.ynab.core.c.f");
        Object accounts = Class.forName("com.youneedabudget.ynab.core.c.l").getMethod("d").invoke(null);
        Object categories = Class.forName("com.youneedabudget.ynab.core.c.m").getMethod("d").invoke(null);
        db.beginTransaction();
        try {
            accounts.getClass().getMethod("c", SQLiteDatabase.class).invoke(accounts, db);
            categories.getClass().getMethod("b", budgetClass).invoke(categories, budget);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        budget.getClass().getMethod("d").invoke(budget);
        android.util.Log.i("ClassicBudgetPlus", "SyncGate recompute done full ms=" + (System.currentTimeMillis() - started));
    }
}
