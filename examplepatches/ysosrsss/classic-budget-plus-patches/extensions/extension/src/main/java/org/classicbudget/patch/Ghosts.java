package org.classicbudget.patch;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * "Ghosts": transactions deleted on one phone that stay on another (check28, 6.12.2026).
 *
 * Plus up to 1.0.4 with the optional Koofr/WebDAV/Syncthing sync patch exported a deletion with the
 * madeWithKnowledge of an older version of the same entity. Such knowledge does not contain the
 * version that the same phone itself wrote earlier (e.g. created P-64, deleted P-481 with knowledge
 * up to P-63). The original importer (core.backend.h$f, line 253) then finds that "neither version
 * dominates" and ignores the deletion, so a receiving phone keeps the transaction. YNAB 4 for
 * Windows deletes it.
 *
 * Rule used here: a device always knows its own earlier versions. A deletion P-481 therefore
 * supersedes a local live row whose version is P-64 (same device, lower counter). A row last
 * changed by another device (e.g. J-900) is never touched: that stays a real conflict.
 *
 * 1. supersedes(): hook before the original "CONFLICT - ignoring" branch; such a deletion is imported
 *    by the original importer, with its own balance updates.
 * 2. note() + sweep(): deletions that were ignored before this version. The budget index (BudgetNotes)
 *    records every transaction deletion it reads (Budget.yfull and .ydiff); after a complete read,
 *    sweep() deletes the local rows the rule covers, without exporting anything (every other device
 *    already has them deleted), and recalculates account and category balances.
 */
public final class Ghosts {
    private Ghosts() {}

    static final String PREFS = "cb_ghosts";
    static final String TABLE = "CREATE TABLE IF NOT EXISTS tombstones(entity TEXT NOT NULL, version TEXT NOT NULL, PRIMARY KEY(entity, version))";
    static final String C = "com.youneedabudget.ynab.core.";

    /** "P-481" -> {"P", "481"}; null when the text is not a version. */
    static String[] split(String version) {
        if (version == null) return null;
        int dash = version.lastIndexOf('-');
        if (dash <= 0 || dash == version.length() - 1) return null;
        try {
            Long.parseLong(version.substring(dash + 1));
        } catch (NumberFormatException notCounter) {
            return null;
        }
        return new String[]{version.substring(0, dash), version.substring(dash + 1)};
    }

    /** True when "incoming" was written by the same device as "local", later. */
    static boolean sameDeviceLater(String local, String incoming) {
        String[] a = split(local);
        String[] b = split(incoming);
        if (a == null || b == null || !a[0].equals(b[0])) return false;
        return Long.parseLong(b[1]) > Long.parseLong(a[1]);
    }

    /** Import hook (h$f.a, before "Neither version dominates"): true = import this deletion. */
    public static boolean supersedes(Object incoming, SQLiteDatabase db, String table) {
        try {
            // h$e (JSON item) keeps its fields package-private: getField() sees only public ones.
            Object tombstone = field(incoming, "isTombstone");
            if (!Boolean.TRUE.equals(tombstone)) return false;
            String entity = (String) field(incoming, "entityId");
            String version = (String) field(incoming, "entityVersion");
            Cursor c = db.rawQuery("SELECT version, deleted FROM " + table + " WHERE guid=?", new String[]{entity});
            try {
                if (!c.moveToFirst()) return false;
                if (version != null && version.equals(c.getString(0))) {
                    // The row already has exactly this version (1.0.6-dev.2 swept it before the phone imported
                    // this file). Importing it again changes nothing; refusing it would stop every later sync.
                    android.util.Log.i("ClassicBudgetPlus", "Ghosts: " + version + " already applied");
                    return true;
                }
                if (c.getInt(1) != 0) return false;
                boolean later = sameDeviceLater(c.getString(0), version);
                if (later) android.util.Log.i("ClassicBudgetPlus", "Ghosts: importing deletion " + version + " over own earlier " + c.getString(0));
                return later;
            } finally {
                c.close();
            }
        } catch (Throwable error) {
            // Never break the original import: keep its decision.
            android.util.Log.w("ClassicBudgetPlus", "Ghosts.supersedes", error);
            return false;
        }
    }

    static final java.util.Map<String, java.lang.reflect.Field> FIELDS = new java.util.concurrent.ConcurrentHashMap<String, java.lang.reflect.Field>();

    static Object field(Object item, String name) throws Exception {
        java.lang.reflect.Field f = FIELDS.get(name);
        if (f == null) {
            f = item.getClass().getDeclaredField(name);
            f.setAccessible(true);
            FIELDS.put(name, f);
        }
        return f.get(item);
    }

    /**
     * Called by BudgetNotes.scan for every item of a file; records transaction deletions, including split
     * lines, which the files keep inside their parent ("subTransactions").
     */
    static void note(SQLiteDatabase notes, JSONObject item) {
        String type = item.optString("entityType");
        if (!"transaction".equals(type) && !"subTransaction".equals(type)) return;
        JSONArray subs = item.optJSONArray("subTransactions");
        if (subs != null) {
            for (int j = 0; j < subs.length(); j++) {
                JSONObject line = subs.optJSONObject(j);
                if (line != null) note(notes, line);
            }
        }
        if (!item.optBoolean("isTombstone", false)) return;
        String entity = item.optString("entityId", null);
        String version = item.optString("entityVersion", null);
        if (entity == null || split(version) == null) return;
        android.content.ContentValues values = new android.content.ContentValues();
        values.put("entity", entity);
        values.put("version", version);
        notes.insertWithOnConflict("tombstones", null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    /** Budget.yfull keeps deletions inside "transactions" (and their "subTransactions"). */
    static void noteFull(SQLiteDatabase notes, JSONArray transactions) throws Exception {
        if (transactions == null) return;
        for (int i = 0; i < transactions.length(); i++) note(notes, transactions.getJSONObject(i));
    }

    /** The newest recorded deletion of an entity written by the same device after "local", or null. */
    static String deletionFor(SQLiteDatabase notes, String guid, String local) {
        String best = null;
        Cursor c = notes.rawQuery("SELECT version FROM tombstones WHERE entity=?", new String[]{guid});
        try {
            while (c.moveToNext()) {
                String v = c.getString(0);
                if (sameDeviceLater(local, v) && (best == null || sameDeviceLater(best, v))) best = v;
            }
        } finally {
            c.close();
        }
        return best;
    }

    static String key(String budgetFolder, String dataFolder) {
        return "swept-2|" + budgetFolder + "|" + dataFolder;
    }

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean swept(Context context, String budgetFolder, String dataFolder) {
        return prefs(context).getBoolean(key(budgetFolder, dataFolder), false);
    }

    /**
     * Once per budget, after the first complete read of its files by this version: starts the
     * budget index in the background (the screen showing it must be in front). Called from the
     * sync notice on the budget home screen.
     */
    public static void maybeStart(Context context) {
        try {
            BudgetStore store = BudgetStore.open(context);
            if (swept(context, store.budgetFolder, store.dataFolder) || BudgetIndexService.running) return;
            android.util.Log.i("ClassicBudgetPlus", "Ghosts: starting the one-time check");
            BudgetIndexService.start(context, store.budgetFolder, store.dataFolder, true);
        } catch (Throwable notReady) {
            // No open budget yet, or the budget patch is not installed: try again next time.
        }
    }

    /** A local live row that a recorded deletion supersedes. */
    static final class Ghost {
        long id;
        String guid, local, deletion;
        Long category;
    }

    /** The open budget's version vector: what this phone has imported (device letter -> counter). */
    static java.util.Map<String, Long> known(SQLiteDatabase budget) {
        java.util.Map<String, Long> known = new java.util.HashMap<String, Long>();
        Cursor c = budget.rawQuery("SELECT name, version FROM versionVector", null);
        try {
            while (c.moveToNext()) known.put(c.getString(0), c.getLong(1));
        } finally {
            c.close();
        }
        return known;
    }

    /** True when this phone has already imported "version" (its file is behind the phone's knowledge). */
    static boolean imported(java.util.Map<String, Long> known, String version) {
        String[] v = split(version);
        Long have = v == null ? null : known.get(v[0]);
        return have != null && Long.parseLong(v[1]) <= have;
    }

    /**
     * Only deletions the phone has already imported, i.e. ones the original importer ignored. A deletion in a
     * file the phone has not reached yet is left to the import hook: sweeping it first would make that file
     * meet a row with its own version, and the conflict capture stops the sync there.
     */
    static List<Ghost> find(SQLiteDatabase notes, SQLiteDatabase budget) {
        List<Ghost> found = new ArrayList<Ghost>();
        java.util.Map<String, Long> known = known(budget);
        Cursor t = notes.rawQuery("SELECT entity, version FROM tombstones", null);
        try {
            while (t.moveToNext()) {
                String guid = t.getString(0);
                String deletion = t.getString(1);
                if (!imported(known, deletion)) continue;
                Cursor c = budget.rawQuery("SELECT _id, version, categoryId FROM txnTable WHERE guid=? AND deleted=0", new String[]{guid});
                try {
                    if (!c.moveToFirst() || !sameDeviceLater(c.getString(1), deletion)) continue;
                    Ghost g = new Ghost();
                    g.id = c.getLong(0);
                    g.guid = guid;
                    g.local = c.getString(1);
                    g.deletion = deletion;
                    g.category = c.isNull(2) ? null : c.getLong(2);
                    found.add(g);
                } finally {
                    c.close();
                }
            }
        } finally {
            t.close();
        }
        return found;
    }

    /**
     * After a complete index read: deletes the ghosts of the open budget. Returns how many rows were
     * deleted, -1 when the budget is not open (try again later; nothing is marked done then).
     */
    public static int sweep(Context context, String budgetFolder, String dataFolder) {
        BudgetStore store;
        try {
            store = BudgetStore.open(context);
        } catch (Throwable notOpen) {
            return -1;
        }
        if (!budgetFolder.equals(store.budgetFolder) || !dataFolder.equals(store.dataFolder)) return -1;
        SQLiteDatabase db = store.db;
        SQLiteDatabase notes = BudgetNotes.db(context);
        List<Ghost> ghosts = find(notes, db);
        Set<Long> categories = new LinkedHashSet<Long>();
        int deleted = 0;
        db.beginTransaction();
        try {
            for (Ghost g : ghosts) {
                // Same row as the original importer leaves after a deletion: deleted, the deletion's
                // version, already synced (it came from another device, nothing to export).
                android.content.ContentValues values = new android.content.ContentValues();
                values.put("deleted", 1);
                values.put("version", g.deletion);
                values.put("synced", 1);
                int n = db.update("txnTable", values, "_id=? AND deleted=0 AND version=?", new String[]{Long.toString(g.id), g.local});
                if (n == 0) continue;
                deleted += n;
                if (g.category != null) categories.add(g.category);
                // A split: its lines carry the categories and go with the parent, as in the original
                // importer and in YNAB 4 for Windows.
                deleted += deleteLines(db, notes, g.id, categories);
                android.util.Log.i("ClassicBudgetPlus", "Ghosts: deleted " + g.guid + " " + g.local + " -> " + g.deletion);
            }
            // Lines left live under a parent that is already deleted (1.0.6-dev.2 deleted only the parent).
            Cursor orphans = db.rawQuery("SELECT DISTINCT p._id FROM txnTable p JOIN txnTable l ON l.parentId = p._id"
                    + " WHERE p.deleted = 1 AND p.synced = 1 AND l.deleted = 0", null);
            try {
                while (orphans.moveToNext()) {
                    int n = deleteLines(db, notes, orphans.getLong(0), categories);
                    deleted += n;
                    android.util.Log.i("ClassicBudgetPlus", "Ghosts: deleted " + n + " lines under deleted parent " + orphans.getLong(0));
                }
            } finally {
                orphans.close();
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        if (deleted > 0) {
            try {
                recompute(store, categories);
            } catch (Throwable error) {
                android.util.Log.w("ClassicBudgetPlus", "Ghosts.recompute", error);
            }
        }
        prefs(context).edit().putBoolean(key(budgetFolder, dataFolder), true).putInt("last-count", deleted).apply();
        android.util.Log.i("ClassicBudgetPlus", "Ghosts.sweep done deleted=" + deleted + " candidates=" + ghosts.size());
        return deleted;
    }

    /** Deletes the live lines of a split parent; each keeps the same-device deletion recorded for it, if any. */
    static int deleteLines(SQLiteDatabase db, SQLiteDatabase notes, long parent, Set<Long> categories) {
        java.util.Map<String, Long> known = known(db);
        int n = 0;
        Cursor lines = db.rawQuery("SELECT _id, guid, version, categoryId FROM txnTable WHERE parentId=? AND deleted=0", new String[]{Long.toString(parent)});
        try {
            while (lines.moveToNext()) {
                android.content.ContentValues values = new android.content.ContentValues();
                values.put("deleted", 1);
                values.put("synced", 1);
                String deletion = lines.isNull(1) ? null : deletionFor(notes, lines.getString(1), lines.getString(2));
                if (deletion != null && !imported(known, deletion)) deletion = null;
                if (deletion != null) values.put("version", deletion);
                n += db.update("txnTable", values, "_id=? AND deleted=0", new String[]{Long.toString(lines.getLong(0))});
                if (!lines.isNull(3)) categories.add(lines.getLong(3));
            }
        } finally {
            lines.close();
        }
        return n;
    }

    /** Same original routines as SyncGate.recompute: accounts, then the touched categories, then notify. */
    static void recompute(BudgetStore store, Set<Long> categories) throws Exception {
        SQLiteDatabase db = store.db;
        Object accounts = Class.forName(C + "c.l").getMethod("d").invoke(null);
        db.beginTransaction();
        try {
            accounts.getClass().getMethod("c", SQLiteDatabase.class).invoke(accounts, db);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        Class<?> budgetClass = Class.forName(C + "c.f");
        if (!categories.isEmpty()) {
            Object table = Class.forName(C + "c.m").getMethod("d").invoke(null);
            // The original routine opens its own transaction.
            table.getClass().getMethod("a", budgetClass, Iterable.class).invoke(table, store.adapter, categories);
        }
        store.adapter.getClass().getMethod("d").invoke(store.adapter);
    }
}
