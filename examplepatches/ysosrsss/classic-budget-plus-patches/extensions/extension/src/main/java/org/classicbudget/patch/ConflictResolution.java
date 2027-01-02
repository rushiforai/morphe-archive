package org.classicbudget.patch;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import app.classicbudget.extension.SyncGate;
import java.io.File;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

/** Atomic resolution of supported differences in a plain transaction. */
final class ConflictResolution {
    static final String SCHEMA = "CREATE TABLE IF NOT EXISTS cbConflictChoice("
        + "record TEXT PRIMARY KEY, version TEXT NOT NULL)";
    static final Set<String> WIRE_FIELDS = new HashSet<>(Arrays.asList(
        "accepted", "accountId", "amount", "categoryId", "checkNumber", "cleared", "date",
        "dateEnteredFromSchedule", "entityId", "entityType", "entityVersion", "flag", "isResolvedConflict",
        "isTombstone", "madeWithKnowledge", "memo", "parentTransactionId", "payeeId", "subTransactions",
        "targetAccountId", "transferTransactionId"));
    private static final Set<String> UPDATED_COLUMNS = new HashSet<>(Arrays.asList(
        "amount", "categoryId", "madeWithKnowledge", "memo", "synced", "version"));
    private static final String CATEGORY_GUID = "[0-9a-fA-F]{8}(?:-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}";

    private ConflictResolution() { }

    static boolean enabled(String folder) {
        // Qualified 8.12 on isolated copies, the real budget's copy, a phone and YNAB 4 Windows (c37-c40b);
        // the user lifted the TEST-only limit 14.12. Every write still re-validates inside the native transaction.
        return folder != null;
    }

    static int unresolved(Context context, String id, JSONObject records) throws Exception {
        return unresolved(context, id, records, BudgetFile.AT_ONCE);
    }

    static int unresolved(Context context, String id, JSONObject records, long patience) throws Exception {
        if (records.length() == 0) return 0;
        return BudgetFile.read(context.getDatabasePath(id), patience, db -> {
            int unresolved = 0;
            for (Iterator<String> keys = records.keys(); keys.hasNext();) {
                String key = keys.next();
                if (!settled(db, key, records.getJSONObject(key))) unresolved++;
            }
            return unresolved;
        });
    }

    /** Nothing is left to decide: chosen in Plus, settled by a later change, or the same scheduled entry twice. */
    static boolean settled(SQLiteDatabase db, String key, JSONObject record) {
        return resolvedVersion(db, key) != null || settledLater(db, record) || changedSince(db, record) || sameScheduledEntry(db, record);
    }

    /**
     * A saved conflict that a later sync settled without Plus: the row has moved on from the saved
     * local version and now carries the incoming version itself, or the row was deleted afterwards
     * (by the incoming deletion, the ghost sweep, Windows or a later deletion on any device). Example: 1.0.6-dev.1 kept a "ghost" (P-63 against deletion P-481); the dev.2 sweep
     * or a later Windows deletion (H-552) deleted the row, but the record stayed and kept the yellow
     * warning on. Such a record is kept as evidence but is no longer shown or counted.
     */
    static boolean settledLater(SQLiteDatabase db, JSONObject record) {
        try {
            JSONObject payload = new JSONObject(record.getString("payload"));
            JSONObject incoming = payload.getJSONObject("incoming");
            String guid = incoming.getString("entityId");
            String saved = payload.getJSONObject("local").getJSONObject("row").getString("version");
            try (Cursor c = db.rawQuery("SELECT version, deleted FROM txnTable WHERE guid=?", new String[]{guid})) {
                if (!c.moveToFirst()) return false;
                String current = c.getString(0);
                if (current == null || current.equals(saved)) return false;
                if (current.equals(incoming.optString("entityVersion"))) return true;
                // Deleted after the conflict, here or on any device: there is nothing left to choose between.
                return c.getInt(1) != 0;
            }
        } catch (Exception unreadable) {
            BudgetFile.unlessBusy(unreadable);
            // An unreadable record stays visible: the review screen reports it.
            return false;
        }
    }

    /** A transaction GUID that YNAB 4 makes from a schedule: "<schedule GUID>_<yyyy-MM-dd>_<n>". */
    static final String SCHEDULED_GUID = ".+_[0-9]{4}-[0-9]{2}-[0-9]{2}_[0-9]+";

    /**
     * Two devices entered the same due schedule before seeing each other's change (14.12: this phone P-876 at
     * 06:57, the other phone J-1438 at 09:54 with knowledge only up to P-873). YNAB 4 builds the transaction GUID
     * from the schedule and the date, so both made the same transaction and the versions clash although every
     * field is equal. Only that case counts: a scheduled GUID, the same schedule date and identical fields, still
     * uncleared, unapproved, without a flag, split or transfer. Any other difference keeps the conflict visible.
     */
    static boolean sameScheduledEntry(SQLiteDatabase db, JSONObject record) {
        try {
            JSONObject payload = new JSONObject(record.getString("payload"));
            JSONObject family = payload.getJSONObject("local");
            JSONObject local = family.getJSONObject("row");
            JSONObject incoming = payload.getJSONObject("incoming");
            String guid = local.getString("guid");
            if (!guid.matches(SCHEDULED_GUID)) return false;
            if (!"transaction".equals(incoming.optString("entityType")) || !guid.equals(incoming.optString("entityId"))) return false;
            if (incoming.optBoolean("isTombstone") || local.optInt("deleted") != 0) return false;
            if (incoming.isNull("dateEnteredFromSchedule")) return false;
            if (!sameText(local, "dateEnteredFromSchedule", incoming, "dateEnteredFromSchedule")) return false;
            if (!sameText(local, "date", incoming, "date")) return false;
            if (!sameText(local, "memo", incoming, "memo")) return false;
            if (!sameText(local, "checkNo", incoming, "checkNumber")) return false;
            long incomingAmount = new BigDecimal(incoming.getString("amount")).movePointRight(2).longValueExact();
            if (local.getLong("amount") != incomingAmount) return false;
            // As entered from a schedule: nothing cleared, approved or flagged on either side yet.
            if (local.optInt("cleared") != 0 || !"Uncleared".equals(incoming.optString("cleared"))) return false;
            if (local.optInt("accepted") != 0 || incoming.optBoolean("accepted")) return false;
            if (local.optInt("flag", 0) != 0 || !incoming.isNull("flag")) return false;
            if (!local.isNull("parentId") || !family.isNull("parent")) return false;
            JSONArray parts = family.optJSONArray("subTransactions");
            if (parts != null && parts.length() > 0) return false;
            JSONArray incomingParts = incoming.optJSONArray("subTransactions");
            if (incomingParts != null && incomingParts.length() > 0) return false;
            if (!local.isNull("transferGuid") || !local.isNull("targAccountId")) return false;
            if (!incoming.isNull("targetAccountId") || !incoming.isNull("transferTransactionId")) return false;
            verifyReference(db, "accountTable", local, incoming, "accountId", "accountId");
            verifyReference(db, "payeeTable", local, incoming, "payeeId", "payeeId");
            return sameCategory(db, categoryId(local), incoming.isNull("categoryId") ? null : incoming.getString("categoryId"));
        } catch (Exception different) {
            BudgetFile.unlessBusy(different);
            // An unreadable record or any reference that does not match keeps the conflict for review.
            return false;
        }
    }

    /**
     * A saved conflict whose transaction was edited again afterwards, here or on another device, to a
     * version that is neither side of the conflict. The newer edit already decided what the transaction
     * holds, so the record no longer raises the warning; the review screen still lists it, under
     * "Changed since", for comparison only.
     */
    static boolean changedSince(SQLiteDatabase db, JSONObject record) {
        try {
            JSONObject payload = new JSONObject(record.getString("payload"));
            JSONObject incoming = payload.getJSONObject("incoming");
            String guid = incoming.getString("entityId");
            String saved = payload.getJSONObject("local").getJSONObject("row").getString("version");
            try (Cursor c = db.rawQuery("SELECT version, deleted FROM txnTable WHERE guid=?", new String[]{guid})) {
                if (!c.moveToFirst()) return false;
                String current = c.getString(0);
                return current != null && !current.equals(saved) && c.getInt(1) == 0
                    && !current.equals(incoming.optString("entityVersion"));
            }
        } catch (Exception unreadable) {
            BudgetFile.unlessBusy(unreadable);
            return false;
        }
    }

    static String resolvedVersion(SQLiteDatabase db, String key) {
        try (Cursor c = db.rawQuery("SELECT 1 FROM sqlite_master WHERE type='table' AND name='cbConflictChoice'", null)) {
            if (!c.moveToFirst()) return null;
        }
        try (Cursor c = db.rawQuery("SELECT version FROM cbConflictChoice WHERE record=?", new String[]{key})) {
            return c.moveToFirst() ? c.getString(0) : null;
        }
    }

    /** A fresh eligibility check is always repeated inside the native write transaction. */
    static Options options(SQLiteDatabase db, String key, JSONObject payload) {
        try {
            return validate(db, key, payload);
        } catch (Exception unsupported) {
            BudgetFile.unlessBusy(unsupported);
            return null;
        }
    }

    static void require(boolean allowed) throws Exception {
        if (!allowed) throw new Exception("CONFLICT_REQUIRES_REVIEW");
    }

    static JSONObject transaction(SQLiteDatabase db, String guid) throws Exception {
        try (Cursor c = db.query("txnTable", null, "guid=?", new String[]{guid}, null, null, null)) {
            require(c.moveToFirst());
            JSONObject row = ConflictStore.row(c);
            require(!c.moveToNext());
            return row;
        }
    }

    static void verifyReference(SQLiteDatabase db, String table, JSONObject local, JSONObject incoming,
                                String localField, String wireField) throws Exception {
        if (local.isNull(localField)) {
            require(incoming.isNull(wireField));
            return;
        }
        try (Cursor c = db.query(table, new String[]{"guid"}, "_id=? AND deleted=0",
            new String[]{local.getString(localField)}, null, null, null)) {
            require(c.moveToFirst() && c.getString(0).equals(incoming.optString(wireField)) && !c.moveToNext());
        }
    }

    private static Options validate(SQLiteDatabase db, String key, JSONObject payload) throws Exception {
        require(resolvedVersion(db, key) == null);
        JSONObject family = payload.getJSONObject("local");
        JSONObject previous = family.getJSONObject("row");
        JSONObject incoming = payload.getJSONObject("incoming");
        String guid = previous.getString("guid");
        JSONObject current = transaction(db, guid);
        for (Iterator<String> fields = previous.keys(); fields.hasNext();) {
            String field = fields.next();
            if (!"synced".equals(field)) require(sameValue(previous.opt(field), current.opt(field)));
        }
        require("transaction".equals(incoming.optString("entityType")) && guid.equals(incoming.optString("entityId")));
        require(current.optInt("synced") == 1 && current.optInt("deleted") == 0 && !incoming.optBoolean("isTombstone"));
        require(current.optInt("resolvedConflict") == 0 && !incoming.optBoolean("isResolvedConflict"));
        require(current.isNull("parentId") && family.isNull("parent") && family.getJSONArray("subTransactions").length() == 0);
        require(incoming.isNull("parentTransactionId") && (incoming.isNull("subTransactions")
            || (incoming.optJSONArray("subTransactions") != null && incoming.getJSONArray("subTransactions").length() == 0)));
        try (Cursor c = db.rawQuery("SELECT 1 FROM txnTable WHERE parentId=? LIMIT 1", new String[]{current.getString("_id")})) {
            require(!c.moveToFirst());
        }
        require(current.isNull("transferGuid") && current.isNull("targAccountId")
            && incoming.isNull("targetAccountId") && incoming.isNull("transferTransactionId"));
        require(current.optInt("cleared") == 0 && "Uncleared".equals(incoming.optString("cleared")));
        require(current.optInt("accepted") == 0 && !incoming.optBoolean("accepted"));
        long localAmount = current.getLong("amount");
        long incomingAmount = new BigDecimal(incoming.getString("amount")).movePointRight(2).longValueExact();
        // The native importer stores an absent wire flag as integer zero in SQLite.
        require(current.optInt("flag", -1) == 0 && incoming.isNull("flag"));
        require(sameText(current, "date", incoming, "date")
            && sameText(current, "checkNo", incoming, "checkNumber")
            && sameText(current, "dateEnteredFromSchedule", incoming, "dateEnteredFromSchedule"));
        verifyReference(db, "accountTable", current, incoming, "accountId", "accountId");
        verifyReference(db, "payeeTable", current, incoming, "payeeId", "payeeId");
        Long localCategory = categoryId(current);
        String incomingCategory = incoming.isNull("categoryId") ? null : incoming.getString("categoryId");
        Category leftCategory = null;
        Category rightCategory = null;
        if (!sameCategory(db, localCategory, incomingCategory)) {
            require(localCategory != null && incomingCategory != null && incomingCategory.matches(CATEGORY_GUID));
            leftCategory = category(db, "c._id", Long.toString(localCategory));
            rightCategory = category(db, "c.guid", incomingCategory);
            require(leftCategory.id != rightCategory.id);
        }
        for (Iterator<String> fields = incoming.keys(); fields.hasNext();) {
            String field = fields.next();
            require(WIRE_FIELDS.contains(field) || incoming.isNull(field));
        }
        boolean noteDiffers = !sameText(current, "memo", incoming, "memo");
        require(noteDiffers || localAmount != incomingAmount || rightCategory != null);
        verifiesKnown(db, current.getString("version"));
        verifiesKnown(db, incoming.getString("entityVersion"));
        return new Options(current, localAmount, incomingAmount, leftCategory, rightCategory, noteDiffers);
    }

    private static Long categoryId(JSONObject row) throws Exception {
        return row.isNull("categoryId") ? null : row.getLong("categoryId");
    }

    private static boolean sameCategory(SQLiteDatabase db, Long local, String incoming) throws Exception {
        if (local == null) return incoming == null;
        try (Cursor c = db.query("categoryTable", new String[]{"guid"}, "_id=? AND deleted=0",
            new String[]{Long.toString(local)}, null, null, null)) {
            require(c.moveToFirst());
            return c.getString(0).equals(incoming);
        }
    }

    private static Category category(SQLiteDatabase db, String column, String value) throws Exception {
        // The native table uses named synthetic GUIDs for special income and split categories.
        // A changed category in this workflow must be a regular, existing budget category.
        try (Cursor c = db.rawQuery("SELECT c._id,c.guid,c.name,m.name FROM categoryTable c "
            + "JOIN masterCategoryTable m ON m._id=c.masterCategoryId WHERE " + column
            + "=? AND c.deleted=0 AND m.deleted=0", new String[]{value})) {
            require(c.moveToFirst() && c.getLong(0) > 0 && c.getString(1).matches(CATEGORY_GUID));
            Category result = new Category(c.getLong(0), ReportTable.localized(c.getString(3)) + " / " + ReportTable.localized(c.getString(2)));
            require(!c.moveToNext());
            return result;
        }
    }

    static boolean sameText(JSONObject first, String key, JSONObject second, String otherKey) {
        String a = first.isNull(key) ? "" : first.optString(key);
        String b = second.isNull(otherKey) ? "" : second.optString(otherKey);
        return a.equals(b);
    }

    static boolean sameValue(Object first, Object second) {
        // A stored JSON integer can be decoded as Integer while the cursor reads Long.
        if (first instanceof Number && second instanceof Number)
            return new BigDecimal(first.toString()).compareTo(new BigDecimal(second.toString())) == 0;
        return Objects.equals(first, second);
    }

    static void verifies(Map<String, Integer> learned, String version) throws Exception {
        require(version.matches(WritePolicy.SHORT_ID + "-[0-9]+"));
        int separator = version.indexOf('-');
        Integer known = learned.get(version.substring(0, separator));
        require(known != null && known >= Integer.parseInt(version.substring(separator + 1)));
    }

    static void verifiesKnown(SQLiteDatabase db, String version) throws Exception {
        require(version.matches(WritePolicy.SHORT_ID + "-[0-9]+"));
        int separator = version.indexOf('-');
        String device = version.substring(0, separator);
        int target = Integer.parseInt(version.substring(separator + 1));
        try (Cursor c = db.rawQuery("SELECT version FROM versionVector WHERE name=?", new String[]{device})) {
            if (c.moveToFirst() && c.getInt(0) >= target) return;
        }
        // The native local counter can be newer than the imported version vector for this device.
        try (Cursor c = db.rawQuery("SELECT value FROM counters WHERE name='version' AND EXISTS "
            + "(SELECT 1 FROM keyValue WHERE name='deviceId' AND value=?)", new String[]{device})) {
            require(c.moveToFirst() && c.getInt(0) >= target);
        }
    }

    static boolean resolve(Context context, String id, String key, String expected, String memo,
                           boolean useIncomingAmount, boolean useIncomingCategory) throws Exception {
        require(id.equals(SyncHealth.selected(context)) && memo != null && memo.length() <= 4000);
        JSONObject record = ConflictStore.active(context, id).getJSONObject(key);
        require(record.getString("sha256").equals(expected));
        JSONObject payload = new JSONObject(record.getString("payload"));
        return write(context, id, (db, adapter, knowledge) ->
            apply(db, adapter, knowledge, key, payload, memo, useIncomingAmount, useIncomingCategory));
    }

    interface Update {
        void run(SQLiteDatabase db, Object adapter, Object knowledge) throws Exception;
    }

    static boolean write(Context context, String id, Update operation) throws Exception {
        require(id.equals(SyncHealth.selected(context)));
        BudgetStore store = BudgetStore.open(context);
        require(enabled(store.budgetFolder) && id.equals(new File(store.db.getPath()).getName()));
        final Exception[] problem = new Exception[1];
        Runnable update = () -> {
            try {
                operation.run(store.db, store.adapter, BudgetStore.no(store.budget, "e"));
            } catch (Exception failure) {
                problem[0] = failure;
                throw new IllegalStateException(failure);
            }
        };
        Map<Long, String> before = SyncGate.rows(store.db);
        try {
            BudgetStore.call(store.adapter, "a", new Class<?>[]{Runnable.class}, update);
        } catch (Exception failure) {
            throw problem[0] == null ? failure : problem[0];
        }
        // The SQLite transaction has committed. A failure of what follows (balances, notification, network) cannot undo the choice.
        // The original keeps the balances of the categories in their table: up to 1.0.8-dev.6 they stayed as before the choice.
        try {
            SyncGate.recompute(store.adapter, SyncGate.changed(before, SyncGate.rows(store.db)));
        } catch (Exception failure) {
            DavProvider.diagnostic(failure);
            try { BudgetStore.no(store.adapter, "d"); } catch (Exception ignored) { }
        }
        SyncHealth.prefs(context).edit().putLong(id + ":conflictChanged", System.currentTimeMillis()).apply();
        return store.syncNow();
    }

    private static void apply(SQLiteDatabase db, Object adapter, Object knowledge, String key, JSONObject payload,
                              String memo, boolean useIncomingAmount, boolean useIncomingCategory) throws Exception {
        Options options = validate(db, key, payload);
        require(!useIncomingAmount || options.amountDiffers());
        require(!useIncomingCategory || options.categoryDiffers());
        JSONObject current = options.current;
        long amount = useIncomingAmount ? options.incomingAmount : options.localAmount;
        Long category = useIncomingCategory ? Long.valueOf(options.incomingCategory.id) : categoryId(current);
        String learned = LocalEditKnowledge.capture(db);
        Map<String, Integer> knowledgeBefore = WritePolicy.knowledge(learned);
        verifies(knowledgeBefore, current.getString("version"));
        verifies(knowledgeBefore, payload.getJSONObject("incoming").getString("entityVersion"));
        String version = (String) BudgetStore.no(knowledge, "f");
        Object builder = Class.forName(BudgetStore.C + "c.al").getConstructor().newInstance();
        Class<?> adapterType = Class.forName(BudgetStore.C + "c.f");
        if (useIncomingAmount) BudgetStore.call(builder, "d", new Class<?>[]{long.class}, amount);
        if (useIncomingCategory) BudgetStore.call(builder, "b", new Class<?>[]{adapterType, long.class}, adapter, category);
        BudgetStore.call(builder, "d", new Class<?>[]{String.class}, memo);
        BudgetStore.call(builder, "f", new Class<?>[]{String.class}, version);
        BudgetStore.call(builder, "g", new Class<?>[]{String.class}, learned);
        BudgetStore.call(builder, "d", new Class<?>[]{boolean.class}, false);
        BudgetStore.call(builder, "a", new Class<?>[]{adapterType, long.class}, adapter, current.getLong("_id"));
        JSONObject saved = transaction(db, current.getString("guid"));
        require(version.equals(saved.optString("version")) && saved.getInt("synced") == 0
            && learned.equals(saved.optString("madeWithKnowledge")) && amount == saved.getLong("amount")
            && Objects.equals(category, categoryId(saved))
            && sameText(saved, "memo", new JSONObject().put("memo", memo), "memo"));
        for (Iterator<String> fields = current.keys(); fields.hasNext();) {
            String field = fields.next();
            if (!UPDATED_COLUMNS.contains(field)) require(sameValue(current.opt(field), saved.opt(field)));
        }
        db.execSQL(SCHEMA);
        db.execSQL("INSERT INTO cbConflictChoice(record, version) VALUES(?, ?)", new Object[]{key, version});
    }

    static final class Options {
        final JSONObject current;
        final long localAmount, incomingAmount;
        final Category localCategory, incomingCategory;
        final boolean noteDiffers;

        Options(JSONObject current, long localAmount, long incomingAmount, Category localCategory,
                Category incomingCategory, boolean noteDiffers) {
            this.current = current;
            this.localAmount = localAmount;
            this.incomingAmount = incomingAmount;
            this.localCategory = localCategory;
            this.incomingCategory = incomingCategory;
            this.noteDiffers = noteDiffers;
        }

        boolean amountDiffers() { return localAmount != incomingAmount; }
        boolean categoryDiffers() { return incomingCategory != null; }
    }

    static final class Category {
        final long id;
        final String name;

        Category(long id, String name) {
            this.id = id;
            this.name = name;
        }
    }
}
