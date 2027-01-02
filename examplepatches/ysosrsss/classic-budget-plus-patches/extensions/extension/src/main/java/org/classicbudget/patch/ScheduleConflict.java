package org.classicbudget.patch;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Schedules changed on two devices at the same time.
 *
 * The original importer ignores an incoming definition when neither version knows the other. Both phones then keep
 * their own schedule for good: an end date, a new amount or a deletion made on one phone never reached a phone that
 * had meanwhile entered the due payment (reproduced on 1.0.7-dev.10).
 *
 * 1. Triggers keep every version a definition had in this budget (cbScheduleHistory).
 * 2. conflict(): called by the importer in its own transaction; saves the ignored version (cbScheduleConflict).
 * 3. settle(): after the import and before the scheduler, merges with the last version the other device knew and
 *    saves the result as a new version through the original builder. The new version knows both, so it wins everywhere.
 * What cannot be merged stays as the original left it and is shown when the schedule list opens.
 */
public final class ScheduleConflict {
    private ScheduleConflict() { }

    private static final String TAG = "ClassicBudgetPlus";
    private static final String C = "com.youneedabudget.ynab.core.";
    private static final String COLUMNS =
        "guid,version,deleted,date,accountId,payeeId,categoryId,targAccountId,amount,memo,frequency,twiceAMonthStartDay";
    private static final String NEW_ROW =
        "NEW.guid,NEW.version,NEW.deleted,NEW.date,NEW.accountId,NEW.payeeId,NEW.categoryId,NEW.targAccountId,"
        + "NEW.amount,NEW.memo,NEW.frequency,NEW.twiceAMonthStartDay";
    private static final String KEEP = "INSERT INTO cbScheduleHistory(" + COLUMNS + ") VALUES(" + NEW_ROW + "); ";

    /** Creates the tables and triggers once per budget database. No constraints: a trigger must never fail a save. */
    static void ensure(SQLiteDatabase db) {
        String made = "SELECT 1 FROM sqlite_master WHERE type='trigger' AND name='cbScheduleUpdated'";
        try (Cursor c = db.rawQuery(made, null)) {
            if (c.moveToFirst()) return;
        }
        db.beginTransaction();
        try {
            db.execSQL("CREATE TABLE IF NOT EXISTS cbScheduleHistory(_id INTEGER PRIMARY KEY AUTOINCREMENT,guid TEXT,"
                + "version TEXT,deleted INTEGER,date TEXT,accountId INTEGER,payeeId INTEGER,categoryId INTEGER,"
                + "targAccountId INTEGER,amount INTEGER,memo TEXT,frequency TEXT,twiceAMonthStartDay INTEGER)");
            db.execSQL("CREATE INDEX IF NOT EXISTS cbScheduleHistoryGuid ON cbScheduleHistory(guid)");
            db.execSQL("CREATE TABLE IF NOT EXISTS cbScheduleConflict(_id INTEGER PRIMARY KEY AUTOINCREMENT,guid TEXT,"
                + "localVersion TEXT,knowledge TEXT,incoming TEXT)");
            db.execSQL("CREATE TABLE IF NOT EXISTS cbScheduleNotice(_id INTEGER PRIMARY KEY AUTOINCREMENT,guid TEXT,text TEXT)");
            db.execSQL("INSERT INTO cbScheduleHistory(" + COLUMNS + ") SELECT " + COLUMNS
                + " FROM scheduledTxnTable WHERE parentId IS NULL");
            db.execSQL("CREATE TRIGGER IF NOT EXISTS cbScheduleAdded AFTER INSERT ON scheduledTxnTable "
                + "WHEN NEW.parentId IS NULL BEGIN " + KEEP + "END");
            // The importer stores an old "made with" knowledge on a conflicting row. A later local version is made with
            // everything imported since; with the old text left in place, every next change would conflict again.
            db.execSQL("CREATE TRIGGER IF NOT EXISTS cbScheduleUpdated AFTER UPDATE OF guid,version,deleted,date,accountId,"
                + "payeeId,categoryId,targAccountId,amount,memo,frequency,twiceAMonthStartDay ON scheduledTxnTable "
                + "WHEN NEW.parentId IS NULL BEGIN " + KEEP
                + "UPDATE scheduledTxnTable SET madeWithKnowledge=NULL WHERE _id=NEW._id AND NEW.synced=0 "
                + "AND NEW.version IS NOT OLD.version AND NEW.madeWithKnowledge IS OLD.madeWithKnowledge; END");
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /** Importer hook, where it logs "Neither version dominates (CONFLICT) - ignoring". Never breaks the import. */
    public static void conflict(Object gate, Object knowledge, Object incoming, Object table) {
        try {
            if (!"scheduledTxnTable".equals(table.getClass().getMethod("a").invoke(table))) return;
            SQLiteDatabase db = (SQLiteDatabase) BudgetStore.no(field(gate, "b"), "c");
            ensure(db);
            JSONObject json = (JSONObject) ConflictStore.value(incoming, 0);
            // Same choice as the importer: the entity's own knowledge, otherwise the end of the whole file.
            String known = text(json, "madeWithKnowledge");
            if (known == null) known = String.valueOf(field(knowledge, "b"));
            String guid = json.getString("entityId");
            String sql = "SELECT version FROM scheduledTxnTable WHERE guid=?";
            try (Cursor c = db.rawQuery(sql, new String[] {guid})) {
                if (!c.moveToFirst()) return;
                db.execSQL("INSERT INTO cbScheduleConflict(guid,localVersion,knowledge,incoming) VALUES(?,?,?,?)",
                    new Object[] {guid, c.getString(0), known, json.toString()});
            }
            Log.i(TAG, "Schedule conflict kept for merging: " + json.optString("entityVersion"));
        } catch (Throwable error) {
            Log.w(TAG, "ScheduleConflict.conflict", error);
        }
    }

    private static Object field(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    /** Merges what the last import left; returns how many definitions got a new version. */
    static int settle(ScheduledStore store) {
        ensure(store.db);
        Map<String, List<String[]>> waiting = new LinkedHashMap<>();
        String sql = "SELECT guid,localVersion,knowledge,incoming FROM cbScheduleConflict ORDER BY _id";
        try (Cursor c = store.db.rawQuery(sql, null)) {
            while (c.moveToNext()) {
                List<String[]> list = waiting.get(c.getString(0));
                if (list == null) {
                    list = new ArrayList<>();
                    waiting.put(c.getString(0), list);
                }
                list.add(new String[] {c.getString(1), c.getString(2), c.getString(3)});
            }
        }
        int written = 0;
        for (Map.Entry<String, List<String[]>> one : waiting.entrySet()) {
            try {
                if (settle(store, one.getKey(), one.getValue())) written++;
            } catch (Exception problem) {
                // Left in the table: the next sync tries again.
                Log.w(TAG, "ScheduleConflict.settle", problem);
            }
        }
        if (written > 0) {
            try {
                ScheduledStore.no(store.adapter, "d");
                store.requestSync();
            } catch (Exception problem) {
                Log.w(TAG, "ScheduleConflict.notify", problem);
            }
            Log.i(TAG, "Schedule conflicts merged: " + written);
        }
        return written;
    }

    private static boolean settle(ScheduledStore store, String guid, List<String[]> conflicts) throws Exception {
        final boolean[] wrote = new boolean[1];
        final Exception[] error = new Exception[1];
        Runnable operation = () -> {
            try {
                wrote[0] = merge(store, guid, conflicts);
                store.db.execSQL("DELETE FROM cbScheduleConflict WHERE guid=?", new Object[] {guid});
            } catch (Exception problem) {
                error[0] = problem;
                throw new IllegalStateException(problem);
            }
        };
        try {
            ScheduledStore.call(store.adapter, "a", new Class<?>[] {Runnable.class}, operation);
        } catch (Exception failed) {
            throw error[0] != null ? error[0] : failed;
        }
        return wrote[0];
    }

    private static boolean merge(ScheduledStore store, String guid, List<String[]> conflicts) throws Exception {
        SQLiteDatabase db = store.db;
        long id;
        String version;
        boolean whole;
        ScheduleMerge.Def local;
        String sql = "SELECT " + COLUMNS + ",_id,transferGuid FROM scheduledTxnTable WHERE guid=? AND parentId IS NULL";
        try (Cursor c = db.rawQuery(sql, new String[] {guid})) {
            if (!c.moveToFirst()) return false;
            local = row(db, c);
            version = c.getString(1);
            id = c.getLong(12);
            // Splits and linked transfers consist of several rows: left as the original importer left them, and shown.
            whole = (c.isNull(13) || c.getString(13).trim().isEmpty()) && !hasParts(db, id);
        }
        ScheduleMerge.Def merged = local;
        boolean changed = false;
        for (String[] conflict : conflicts) {
            // A later file or a later edit already replaced the version that was in conflict.
            if (!version.equals(conflict[0])) continue;
            JSONObject json = new JSONObject(conflict[2]);
            ScheduleMerge.Def incoming = incoming(json);
            JSONArray lines = json.optJSONArray("subTransactions");
            if (!whole || lines != null && lines.length() > 0 || text(json, "transferTransactionId") != null) {
                boolean otherParts = !parts(db, id).equals(parts(lines));
                if (ScheduleMerge.same(local, incoming) && (local.deleted || !otherParts)) continue;
                Log.i(TAG, "Schedule conflict left to the user: several rows");
                notice(db, guid, local, incoming, otherParts);
                return false;
            }
            if (ScheduleMerge.same(merged, incoming)) continue;
            try {
                merged = ScheduleMerge.merge(base(db, guid, conflict[1]), merged, incoming);
                // Written even when equal to the local content: the other device needs a version that knows its own.
                changed = true;
            } catch (ScheduleMerge.Clash clash) {
                Log.i(TAG, "Schedule conflict left to the user: " + clash.getMessage());
                notice(db, guid, local, incoming, false);
                return false;
            }
        }
        if (changed) write(store, id, local, merged);
        return changed;
    }

    /** The newest version of this definition that the other device knew when it made its own. */
    private static ScheduleMerge.Def base(SQLiteDatabase db, String guid, String knowledge) {
        Map<String, Long> known = new LinkedHashMap<>();
        for (String part : knowledge.split(",")) {
            String[] v = Ghosts.split(part.trim());
            if (v != null) known.put(v[0], Long.parseLong(v[1]));
        }
        String sql = "SELECT " + COLUMNS + " FROM cbScheduleHistory WHERE guid=? ORDER BY _id DESC";
        try (Cursor c = db.rawQuery(sql, new String[] {guid})) {
            while (c.moveToNext()) {
                String[] v = Ghosts.split(c.getString(1));
                if (v == null || !known.containsKey(v[0])) continue;
                if (known.get(v[0]) >= Long.parseLong(v[1])) return row(db, c);
            }
        }
        return null;
    }

    private static ScheduleMerge.Def row(SQLiteDatabase db, Cursor c) {
        ScheduleMerge.Def d = new ScheduleMerge.Def();
        d.deleted = c.getInt(2) != 0;
        d.date = day(c.getString(3));
        d.account = guid(db, "accountTable", c, 4);
        d.payee = guid(db, "payeeTable", c, 5);
        d.category = guid(db, "categoryTable", c, 6);
        d.target = guid(db, "accountTable", c, 7);
        d.amount = c.getLong(8);
        d.memo = c.getString(9);
        d.frequency = c.getString(10);
        d.twiceDay = c.getInt(11);
        return d;
    }

    /** The split of a definition, comparable with the split of an incoming one. */
    private static List<String> parts(SQLiteDatabase db, long id) {
        List<String> out = new ArrayList<>();
        String sql = "SELECT guid,categoryId,targAccountId,amount,memo FROM scheduledTxnTable WHERE parentId=? AND deleted=0";
        try (Cursor c = db.rawQuery(sql, new String[] {Long.toString(id)})) {
            while (c.moveToNext()) {
                out.add(part(c.getString(0), guid(db, "categoryTable", c, 1), guid(db, "accountTable", c, 2), c.getLong(3), c.getString(4)));
            }
        }
        java.util.Collections.sort(out);
        return out;
    }

    private static List<String> parts(JSONArray lines) throws Exception {
        List<String> out = new ArrayList<>();
        for (int i = 0; lines != null && i < lines.length(); i++) {
            JSONObject line = lines.getJSONObject(i);
            if (line.optBoolean("isTombstone")) continue;
            out.add(part(text(line, "entityId"), text(line, "categoryId"), text(line, "targetAccountId"), amount(line), text(line, "memo")));
        }
        java.util.Collections.sort(out);
        return out;
    }

    private static String part(String guid, String category, String target, long amount, String memo) {
        return guid + "|" + category + "|" + target + "|" + amount + "|" + (memo == null ? "" : memo.trim());
    }

    private static long amount(JSONObject json) {
        String amount = text(json, "amount");
        return amount == null ? 0
            : new BigDecimal(amount).movePointRight(2).setScale(0, RoundingMode.HALF_EVEN).longValueExact();
    }

    private static ScheduleMerge.Def incoming(JSONObject json) throws Exception {
        ScheduleMerge.Def d = new ScheduleMerge.Def();
        d.deleted = json.optBoolean("isTombstone");
        d.date = day(text(json, "date"));
        d.account = text(json, "accountId");
        d.payee = text(json, "payeeId");
        d.category = text(json, "categoryId");
        d.target = text(json, "targetAccountId");
        d.amount = amount(json);
        d.memo = text(json, "memo");
        d.frequency = text(json, "frequency");
        d.twiceDay = json.optInt("twiceAMonthStartDay", 0);
        if (!d.deleted && (!ScheduleEnd.valid(d.date) || d.frequency == null)) throw new Exception("Unreadable schedule");
        return d;
    }

    private static String text(JSONObject json, String key) {
        return json.isNull(key) || json.optString(key).trim().isEmpty() ? null : json.optString(key);
    }

    private static String day(String date) {
        return date == null || date.length() < 10 ? date : date.substring(0, 10);
    }

    private static String guid(SQLiteDatabase db, String table, Cursor row, int column) {
        if (row.isNull(column)) return null;
        String sql = "SELECT guid FROM " + table + " WHERE _id=?";
        try (Cursor c = db.rawQuery(sql, new String[] {row.getString(column)})) {
            return c.moveToFirst() ? c.getString(0) : null;
        }
    }

    /** Local id of a live reference; 0 for none. */
    private static long id(SQLiteDatabase db, String table, String guid) throws Exception {
        if (guid == null) return 0;
        String sql = "SELECT _id FROM " + table + " WHERE guid=? AND deleted=0";
        try (Cursor c = db.rawQuery(sql, new String[] {guid})) {
            if (!c.moveToFirst()) throw new Exception("Schedule refers to a missing " + table + " row");
            return c.getLong(0);
        }
    }

    private static boolean hasParts(SQLiteDatabase db, long id) {
        String sql = "SELECT 1 FROM scheduledTxnTable WHERE parentId=? LIMIT 1";
        try (Cursor c = db.rawQuery(sql, new String[] {Long.toString(id)})) {
            return c.moveToFirst();
        }
    }

    /** New version through the original builder, as ScheduledStore.save does. Runs inside the adapter's transaction. */
    private static void write(ScheduledStore store, long id, ScheduleMerge.Def local, ScheduleMerge.Def merged) throws Exception {
        Object builder = Class.forName(C + "c.ai").newInstance();
        Class<?> adapterType = Class.forName(C + "c.f");
        Class<?>[] reference = {adapterType, long.class};
        ScheduledStore.set(builder, "f", String.class, ScheduledStore.no(ScheduledStore.no(store.budget, "e"), "f"));
        ScheduledStore.set(builder, "d", boolean.class, false);
        if (merged.deleted) {
            ScheduledStore.set(builder, "c", boolean.class, true);
        } else {
            if (!Objects.equals(local.account, merged.account)) {
                ScheduledStore.set(builder, "a", long.class, id(store.db, "accountTable", merged.account));
            }
            if (!Objects.equals(local.payee, merged.payee)) {
                ScheduledStore.set(builder, "c", long.class, id(store.db, "payeeTable", merged.payee));
            }
            if (!Objects.equals(local.category, merged.category)) {
                ScheduledStore.call(builder, "b", reference, store.adapter, id(store.db, "categoryTable", merged.category));
            }
            if (!Objects.equals(local.target, merged.target)) {
                ScheduledStore.call(builder, "c", reference, store.adapter, id(store.db, "accountTable", merged.target));
            }
            ScheduledStore.set(builder, "c", String.class, merged.date);
            ScheduledStore.set(builder, "d", long.class, merged.amount);
            ScheduledStore.set(builder, "d", String.class, merged.memo == null ? "" : merged.memo);
            ScheduledStore.set(builder, "a", String.class, merged.frequency);
            ScheduledStore.set(builder, "a", int.class, merged.twiceDay);
        }
        ScheduledStore.call(builder, "a", reference, store.adapter, id);
    }

    private static void notice(SQLiteDatabase db, String guid, ScheduleMerge.Def local, ScheduleMerge.Def incoming, boolean otherParts) {
        ScheduleMerge.Def alive = local.deleted ? incoming : local;
        String name = ScheduleEnd.strip(alive.memo);
        String sql = "SELECT name FROM payeeTable WHERE guid=?";
        try (Cursor c = db.rawQuery(sql, new String[] {String.valueOf(alive.payee)})) {
            if (c.moveToFirst() && c.getString(0) != null) name = c.getString(0);
        }
        String text = name + "\n" + PlusLang.tr("this phone: ", "ten telefon: ") + shown(local)
            + "\n" + PlusLang.tr("the other device: ", "drugie urządzenie: ") + shown(incoming) + hidden(local, incoming, otherParts);
        db.execSQL("DELETE FROM cbScheduleNotice WHERE guid=?", new Object[] {guid});
        db.execSQL("INSERT INTO cbScheduleNotice(guid,text) VALUES(?,?)", new Object[] {guid, text});
    }

    private static String shown(ScheduleMerge.Def d) {
        if (d.deleted) return PlusLang.tr("deleted", "usunięte");
        String end = ScheduleEnd.parse(d.memo);
        String ending = end == null ? "" : " · " + PlusLang.tr("end ", "koniec ") + end;
        return PlusUi.day(d.date) + " · " + ScheduledActivity.shown(d.amount) + ending;
    }

    /** Names the differences that the two lines do not show: without it they could look the same. */
    private static String hidden(ScheduleMerge.Def a, ScheduleMerge.Def b, boolean otherParts) {
        if (a.deleted || b.deleted) return "";
        List<String> names = new ArrayList<>();
        if (!Objects.equals(a.account, b.account)) names.add(PlusLang.tr("account", "konto"));
        if (!Objects.equals(a.payee, b.payee)) names.add(PlusLang.tr("payee", "płatnik"));
        if (!Objects.equals(a.category, b.category)) names.add(PlusLang.tr("category", "kategoria"));
        if (!Objects.equals(a.target, b.target)) names.add(PlusLang.tr("transfer account", "konto transferu"));
        if (!ScheduleMerge.sameRepeat(a, b)) names.add(PlusLang.tr("frequency", "częstotliwość"));
        if (!ScheduleMerge.note(a.memo).equals(ScheduleMerge.note(b.memo))) names.add(PlusLang.tr("memo", "notatka"));
        if (otherParts) names.add(PlusLang.tr("split into categories", "podział na kategorie"));
        return names.isEmpty() ? "" : "\n" + PlusLang.tr("different: ", "różni się: ") + android.text.TextUtils.join(", ", names);
    }

    /** What to do about the notices: Plus cannot edit splits and linked transfers, YNAB on the computer can. */
    static String hint(SQLiteDatabase db) {
        long all = 0, linked = 0;
        String sql = "SELECT COUNT(*),COALESCE(SUM(trim(COALESCE(s.transferGuid,''))<>'' OR EXISTS"
            + "(SELECT 1 FROM scheduledTxnTable part WHERE part.parentId=s._id)),0) FROM cbScheduleNotice n JOIN scheduledTxnTable s ON s.guid=n.guid";
        try (Cursor c = db.rawQuery(sql, null)) {
            if (c.moveToFirst()) {
                all = c.getLong(0);
                linked = c.getLong(1);
            }
        }
        String here = PlusLang.tr("Open the schedule on one phone, check it and save it: that version then goes to all devices.",
            "Otwórz zlecenie na jednym telefonie, sprawdź je i zapisz: ta wersja trafi na wszystkie urządzenia.");
        String computer = PlusLang.tr("Each device keeps its own version. A split or a linked transfer can be corrected in YNAB on the computer: "
            + "that version then goes to all devices.", "Każde urządzenie ma teraz swoją wersję. Podział lub powiązany transfer popraw w YNAB na komputerze: "
            + "ta wersja trafi na wszystkie urządzenia.");
        return linked == 0 ? here : linked == all ? computer : here + "\n\n" + computer;
    }

    /** Schedules changed differently on two devices, for the dialog of the schedule list. */
    static List<String> notices(SQLiteDatabase db) {
        ensure(db);
        List<String> out = new ArrayList<>();
        try (Cursor c = db.rawQuery("SELECT text FROM cbScheduleNotice ORDER BY _id", null)) {
            while (c.moveToNext()) out.add(c.getString(0));
        }
        return out;
    }

    static void noticesRead(SQLiteDatabase db) {
        db.execSQL("DELETE FROM cbScheduleNotice");
    }
}
