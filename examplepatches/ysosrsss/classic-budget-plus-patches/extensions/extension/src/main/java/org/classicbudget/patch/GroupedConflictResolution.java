package org.classicbudget.patch;

import static org.classicbudget.patch.ConflictResolution.require;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * A complete version of a transfer, split, deletion or plain-edit conflict is selected and published atomically.
 * VERSION covers an ordinary transaction (no transfer, no split, not deleted) whose two versions may also differ in
 * date, account, payee, cleared state, flag, check number or approval: the other device's version is written with the
 * original transaction builder, and every value is read back and compared before the write is kept.
 */
final class GroupedConflictResolution {
    enum Kind { TRANSFER, SPLIT, DELETION, VERSION, TRANSFER_END }
    private static final Set<String> MUTABLE = new HashSet<>(Arrays.asList(
        "amount", "categoryId", "deleted", "madeWithKnowledge", "memo", "synced", "version"));
    /** VERSION may also change these root columns. */
    private static final Set<String> ROOT = new HashSet<>(Arrays.asList(
        "accepted", "accountId", "checkNo", "cleared", "date", "flag", "payeeId"));
    private static final String DATE = "\\d{4}-\\d{2}-\\d{2}";
    /** Flag colours as YNAB 4 writes them. */
    static final String[] FLAGS = {"Red", "Orange", "Yellow", "Green", "Blue", "Purple"};

    private GroupedConflictResolution() { }

    static Plan options(SQLiteDatabase db, JSONObject records, String key) {
        try {
            return validate(db, records, key);
        } catch (Exception unsupported) {
            BudgetFile.unlessBusy(unsupported);
            return null;
        }
    }

    private static Plan validate(SQLiteDatabase db, JSONObject records, String key) throws Exception {
        Entry entry = entry(db, records, key, false);
        JSONObject row = entry.root.current;
        JSONObject wire = entry.root.incoming;
        JSONArray children = entry.family.getJSONArray("subTransactions");
        require(row.isNull("parentId") && entry.family.isNull("parent") && wire.isNull("parentTransactionId"));
        if (!row.isNull("transferGuid")) {
            require(children.length() == 0 && childCount(db, row) == 0 && emptyChildren(wire));
            require(!entry.root.deleted(false));
            String otherGuid = row.getString("transferGuid");
            Entry other = partner(db, records, entry, otherGuid);
            JSONObject opposite = other.root.current;
            JSONObject otherWire = other.root.incoming;
            require(!other.root.deleted(false) && opposite.isNull("parentId")
                && otherWire.isNull("parentTransactionId") && emptyChildren(otherWire)
                && childCount(db, opposite) == 0);
            require(row.getString("guid").equals(opposite.getString("transferGuid"))
                && row.getLong("accountId") == opposite.getLong("targAccountId")
                && opposite.getLong("accountId") == row.getLong("targAccountId")
                && row.getLong("accountId") != opposite.getLong("accountId"));
            require(oppositeAmounts(entry.root, other.root, false));
            if (wire.isNull("transferTransactionId") || other.root.deleted(true)) {
                // The other device made this an ordinary transaction and deleted the other leg, as YNAB 4 does.
                if (entry.root.deleted(true) || !wire.isNull("transferTransactionId")) {
                    Entry swap = entry;
                    entry = other;
                    other = swap;
                }
                require(!entry.root.deleted(true) && other.root.deleted(true)
                    && entry.root.incoming.isNull("transferTransactionId")
                    && entry.root.incoming.isNull("targetAccountId"));
                validateVersion(db, entry.root, true);
                entry.root.endsTransfer = true;
                other.root.localPayeeName = name(db, "payeeTable",
                    other.root.current.isNull("payeeId") ? null : other.root.current.getLong("payeeId"));
                Plan plan = new Plan(Kind.TRANSFER_END, entry, other);
                plan.whole = true;
                return plan;
            }
            require(!entry.root.deleted(true) && !other.root.deleted(true));
            require(otherGuid.equals(wire.getString("transferTransactionId"))
                && row.getString("guid").equals(otherWire.getString("transferTransactionId")));
            require(oppositeAmounts(entry.root, other.root, true));
            Plan plan = entry.key.compareTo(other.key) < 0 ? new Plan(Kind.TRANSFER, entry, other)
                : new Plan(Kind.TRANSFER, other, entry);
            if (sameRoot(db, entry.root) && sameRoot(db, other.root)) {
                ConflictResolution.verifyReference(db, "accountTable", row, wire, "targAccountId", "targetAccountId");
                ConflictResolution.verifyReference(db, "accountTable", opposite, otherWire, "targAccountId", "targetAccountId");
                return plan;
            }
            // Dates, cleared state, flags or the accounts differ: both legs are taken whole from one version.
            validateTransferLeg(db, entry.root, other.root);
            validateTransferLeg(db, other.root, entry.root);
            require(!entry.root.incomingAccount.equals(other.root.incomingAccount)
                && entry.root.incomingTarget.equals(other.root.incomingAccount)
                && other.root.incomingTarget.equals(entry.root.incomingAccount)
                && entry.root.incoming.getString("date").equals(other.root.incoming.getString("date")));
            plan.whole = true;
            return plan;
        }
        require(row.isNull("targAccountId") && wire.isNull("targetAccountId") && wire.isNull("transferTransactionId"));
        require(childCount(db, row) == children.length());
        if (children.length() > 0) {
            verifyRootFields(db, entry.root);
            validateSplit(db, entry, children);
            return new Plan(Kind.SPLIT, entry);
        }
        require(emptyChildren(wire)
            && !"Category/__Split__".equals(categoryGuid(db, entry.root.category(false)))
            && !"Category/__Split__".equals(categoryGuid(db, entry.root.category(true))));
        if (entry.root.deleted(false) != entry.root.deleted(true)) {
            verifyRootFields(db, entry.root);
            return new Plan(Kind.DELETION, entry);
        }
        require(!entry.root.deleted(false));
        validateVersion(db, entry.root);
        Plan plan = new Plan(Kind.VERSION, entry);
        plan.whole = true;
        return plan;
    }

    private static Entry entry(SQLiteDatabase db, JSONObject records, String key) throws Exception {
        return entry(db, records, key, true);
    }

    private static Entry entry(SQLiteDatabase db, JSONObject records, String key, boolean strict) throws Exception {
        require(ConflictResolution.resolvedVersion(db, key) == null);
        JSONObject record = records.getJSONObject(key);
        JSONObject payload = new JSONObject(record.getString("payload"));
        JSONObject family = payload.getJSONObject("local");
        Row root = row(db, family.getJSONObject("row"), payload.getJSONObject("incoming"));
        if (strict) verifyRootFields(db, root);
        return new Entry(key, record.getString("sha256"), family, root);
    }

    private static Entry partner(SQLiteDatabase db, JSONObject records, Entry entry, String guid) throws Exception {
        Entry match = null;
        for (Iterator<String> keys = records.keys(); keys.hasNext();) {
            String key = keys.next();
            JSONObject incoming = new JSONObject(records.getJSONObject(key).getString("payload")).getJSONObject("incoming");
            if (!guid.equals(incoming.optString("entityId"))) continue;
            if (!ConflictResolution.sameText(entry.root.incoming, "madeWithKnowledge", incoming, "madeWithKnowledge")) continue;
            require(match == null);
            match = entry(db, records, key, false);
        }
        require(match != null && ConflictResolution.sameText(entry.root.current, "madeWithKnowledge",
            match.root.current, "madeWithKnowledge"));
        return match;
    }

    private static void validateSplit(SQLiteDatabase db, Entry entry, JSONArray children) throws Exception {
        JSONObject root = entry.root.current;
        JSONObject wire = entry.root.incoming;
        require(!entry.root.deleted(false) && !entry.root.deleted(true)
            && "Category/__Split__".equals(categoryGuid(db, entry.root.category(false)))
            && "Category/__Split__".equals(categoryGuid(db, entry.root.category(true))));
        JSONArray incoming = wire.getJSONArray("subTransactions");
        Map<String, JSONObject> parts = new HashMap<>();
        for (int i = 0; i < incoming.length(); i++) {
            JSONObject part = incoming.getJSONObject(i);
            require(parts.put(part.getString("entityId"), part) == null);
        }
        BigDecimal localTotal = BigDecimal.ZERO;
        BigDecimal remoteTotal = BigDecimal.ZERO;
        for (int i = 0; i < children.length(); i++) {
            JSONObject previous = children.getJSONObject(i);
            JSONObject part = parts.remove(previous.getString("guid"));
            // A part the other version does not have: that version removed it. The original rebuilds all parts of a
            // parent from the file it imports, so the chosen version's parts are final on every device.
            if (part == null) part = removedPart(previous, wire);
            Row child = row(db, previous, part);
            require(!child.deleted(false)
                && child.current.getLong("parentId") == root.getLong("_id")
                && child.current.getLong("accountId") == root.getLong("accountId")
                && child.current.isNull("transferGuid") && child.current.isNull("targAccountId")
                && part.isNull("transferTransactionId") && part.isNull("targetAccountId") && emptyChildren(part)
                && root.getString("guid").equals(part.getString("parentTransactionId"))
                && root.getString("version").equals(child.current.getString("version"))
                && wire.getString("entityVersion").equals(part.getString("entityVersion")));
            require(part.isNull("accountId") && part.isNull("payeeId") && part.isNull("date")
                && part.isNull("cleared") && part.isNull("checkNumber") && part.isNull("flag")
                && part.isNull("accepted") && part.isNull("dateEnteredFromSchedule"));
            entry.rows.add(child);
            localTotal = localTotal.add(BigDecimal.valueOf(child.amount(false)));
            if (!child.deleted(true)) remoteTotal = remoteTotal.add(BigDecimal.valueOf(child.amount(true)));
        }
        // Parts only the other version has: added there. Removed ones (tombstones) need nothing here.
        for (JSONObject part : parts.values()) {
            if (part.optBoolean("isTombstone")) continue;
            require(absent(db, part.getString("entityId"))
                && part.isNull("transferTransactionId") && part.isNull("targetAccountId") && emptyChildren(part)
                && root.getString("guid").equals(part.getString("parentTransactionId"))
                && wire.getString("entityVersion").equals(part.getString("entityVersion"))
                && part.isNull("accountId") && part.isNull("payeeId") && part.isNull("date")
                && part.isNull("cleared") && part.isNull("checkNumber") && part.isNull("flag")
                && part.isNull("accepted") && part.isNull("dateEnteredFromSchedule"));
            for (Iterator<String> fields = part.keys(); fields.hasNext();) {
                String field = fields.next();
                require(ConflictResolution.WIRE_FIELDS.contains(field) || part.isNull(field));
            }
            Long category = incomingCategory(db, part);
            require(!"Category/__Split__".equals(categoryGuid(db, category)));
            long amount = new BigDecimal(part.getString("amount")).movePointRight(2).longValueExact();
            Row added = new Row(new JSONObject().put("guid", part.getString("entityId")), part, null, category, amount,
                "", name(db, "categoryTable", category), entry.root.accountName);
            added.added = true;
            entry.rows.add(added);
            remoteTotal = remoteTotal.add(BigDecimal.valueOf(amount));
        }
        require(localTotal.compareTo(BigDecimal.valueOf(entry.root.amount(false))) == 0
            && remoteTotal.compareTo(BigDecimal.valueOf(entry.root.amount(true))) == 0);
    }

    /** The wire form of "this part is gone in that version", in the shape the original exports a removed part. */
    private static JSONObject removedPart(JSONObject previous, JSONObject wire) throws Exception {
        return new JSONObject().put("entityId", previous.getString("guid")).put("entityType", "transaction")
            .put("entityVersion", wire.getString("entityVersion")).put("isTombstone", true)
            .put("parentTransactionId", wire.getString("entityId"))
            .put("madeWithKnowledge", wire.opt("madeWithKnowledge"));
    }

    private static boolean absent(SQLiteDatabase db, String guid) throws Exception {
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM txnTable WHERE guid=?", new String[]{guid})) {
            require(c.moveToFirst());
            return c.getInt(0) == 0;
        }
    }

    private static boolean oppositeAmounts(Row first, Row second, boolean remote) {
        long amount = second.amount(remote);
        return amount != Long.MIN_VALUE && first.amount(remote) == -amount;
    }

    private static Row row(SQLiteDatabase db, JSONObject snapshot, JSONObject incoming) throws Exception {
        JSONObject current = ConflictResolution.transaction(db, snapshot.getString("guid"));
        require(current.getInt("synced") == 1 && current.optInt("resolvedConflict") == 0
            && !incoming.optBoolean("isResolvedConflict") && current.getString("guid").equals(incoming.getString("entityId"))
            && "transaction".equals(incoming.getString("entityType")));
        sameExcept(snapshot, current, java.util.Collections.singleton("synced"));
        for (Iterator<String> fields = incoming.keys(); fields.hasNext();) {
            String field = fields.next();
            require(ConflictResolution.WIRE_FIELDS.contains(field) || incoming.isNull(field));
        }
        ConflictResolution.verifiesKnown(db, current.getString("version"));
        ConflictResolution.verifiesKnown(db, incoming.getString("entityVersion"));
        Long category = current.isNull("categoryId") ? null : current.getLong("categoryId");
        boolean deleted = incoming.optBoolean("isTombstone");
        Long target = deleted ? category : incomingCategory(db, incoming);
        return new Row(current, incoming, category, target,
            deleted ? current.getLong("amount") : new BigDecimal(incoming.getString("amount")).movePointRight(2).longValueExact(),
            name(db, "categoryTable", category), name(db, "categoryTable", target),
            name(db, "accountTable", current.getLong("accountId")));
    }

    /**
     * Both versions of an ordinary transaction must stay ordinary and point at live rows: the incoming account and
     * payee exist and are not deleted, the payee is not a transfer payee, both accounts are on (or both off) the
     * budget, and a scheduled entry stays the same scheduled entry. Nothing is guessed: an unknown value refuses.
     */
    private static void validateVersion(SQLiteDatabase db, Row row) throws Exception {
        validateVersion(db, row, false);
    }

    /** {@code fromTransfer}: the local row is a transfer leg the other version turned into an ordinary entry. */
    private static void validateVersion(SQLiteDatabase db, Row row, boolean fromTransfer) throws Exception {
        JSONObject current = row.current;
        JSONObject wire = row.incoming;
        require(current.optLong("accountId") > 0
            && (fromTransfer || current.isNull("targAccountId") && current.isNull("transferGuid")));
        ConflictResolution.verifiesKnown(db, current.getString("version"));
        require(ConflictResolution.sameText(current, "dateEnteredFromSchedule", wire, "dateEnteredFromSchedule"));
        require(wire.optString("date").matches(DATE) && current.optString("date").matches(DATE));
        String cleared = wire.optString("cleared");
        require(clearedValue(cleared) != null);
        require(wire.isNull("flag") || flagValue(wire.getString("flag")) != null);
        require(wire.isNull("accepted") || wire.get("accepted") instanceof Boolean);
        row.incomingAccount = liveId(db, "accountTable", wire.optString("accountId"));
        require(row.incomingAccount != null);
        require(onBudget(db, current.getLong("accountId")) == onBudget(db, row.incomingAccount));
        if (wire.isNull("payeeId")) {
            row.incomingPayee = null;
        } else {
            String payee = wire.getString("payeeId");
            require(!payee.startsWith("Payee/Transfer"));
            row.incomingPayee = liveId(db, "payeeTable", payee);
            require(row.incomingPayee != null);
        }
        if (!current.isNull("payeeId") && !fromTransfer) {
            String localPayee = guid(db, "payeeTable", current.getLong("payeeId"));
            require(localPayee != null && !localPayee.startsWith("Payee/Transfer"));
        }
        row.localPayeeName = name(db, "payeeTable", current.isNull("payeeId") ? null : current.getLong("payeeId"));
        row.incomingPayeeName = name(db, "payeeTable", row.incomingPayee);
        row.incomingAccountName = name(db, "accountTable", row.incomingAccount);
    }

    /** True when the root columns agree (the plain transfer choice); false or a refusal otherwise. */
    private static boolean sameRoot(SQLiteDatabase db, Row row) {
        try {
            verifyRootFields(db, row);
            ConflictResolution.verifyReference(db, "accountTable", row.current, row.incoming, "targAccountId", "targetAccountId");
            return true;
        } catch (Exception differs) {
            BudgetFile.unlessBusy(differs);
            return false;
        }
    }

    /**
     * One leg of a transfer taken whole: live accounts on the same side of the budget as before, the payee is the
     * transfer payee of its target account (as YNAB 4 names it) and the leg still points at its partner.
     */
    private static void validateTransferLeg(SQLiteDatabase db, Row row, Row partner) throws Exception {
        JSONObject current = row.current;
        JSONObject wire = row.incoming;
        require(ConflictResolution.sameText(current, "dateEnteredFromSchedule", wire, "dateEnteredFromSchedule"));
        require(wire.optString("date").matches(DATE) && clearedValue(wire.optString("cleared")) != null);
        require(wire.isNull("flag") || flagValue(wire.getString("flag")) != null);
        require(wire.isNull("accepted") || wire.get("accepted") instanceof Boolean);
        require(partner.current.getString("guid").equals(wire.getString("transferTransactionId")));
        row.incomingAccount = liveId(db, "accountTable", wire.optString("accountId"));
        row.incomingTarget = liveId(db, "accountTable", wire.optString("targetAccountId"));
        require(row.incomingAccount != null && row.incomingTarget != null);
        require(onBudget(db, current.getLong("accountId")) == onBudget(db, row.incomingAccount)
            && onBudget(db, current.getLong("targAccountId")) == onBudget(db, row.incomingTarget));
        String payee = wire.optString("payeeId");
        require(payee.equals("Payee/Transfer:" + wire.getString("targetAccountId")));
        row.incomingPayee = liveId(db, "payeeTable", payee);
        require(row.incomingPayee != null);
        row.localPayeeName = name(db, "payeeTable", current.isNull("payeeId") ? null : current.getLong("payeeId"));
        row.incomingPayeeName = name(db, "payeeTable", row.incomingPayee);
        row.incomingAccountName = name(db, "accountTable", row.incomingAccount);
    }

    private static Long liveId(SQLiteDatabase db, String table, String guid) {
        if (guid == null || guid.isEmpty()) return null;
        try (Cursor c = db.query(table, new String[]{"_id"}, "guid=? AND deleted=0", new String[]{guid}, null, null, null)) {
            if (!c.moveToFirst()) return null;
            long id = c.getLong(0);
            return c.moveToNext() ? null : id;
        }
    }

    private static String guid(SQLiteDatabase db, String table, long id) {
        try (Cursor c = db.query(table, new String[]{"guid"}, "_id=? AND deleted=0", new String[]{Long.toString(id)}, null, null, null)) {
            return c.moveToFirst() ? c.getString(0) : null;
        }
    }

    private static boolean onBudget(SQLiteDatabase db, long account) throws Exception {
        try (Cursor c = db.query("accountTable", new String[]{"onBudget"}, "_id=? AND deleted=0",
            new String[]{Long.toString(account)}, null, null, null)) {
            require(c.moveToFirst());
            return c.getInt(0) != 0;
        }
    }

    /** The original's own wire-name maps (cleared: Uncleared/Cleared/Reconciled; flag: colour names). */
    static Integer clearedValue(String wire) { return originalMap("g", wire); }
    static Integer flagValue(String wire) { return originalMap("h", wire); }

    private static Integer originalMap(String owner, String wire) {
        try {
            Object map = Class.forName(BudgetStore.C + "c." + owner).getField("a").get(null);
            Object value = ((Map<?, ?>) map).get(wire);
            return value instanceof Integer ? (Integer) value : null;
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            return null;
        }
    }

    private static void verifyRootFields(SQLiteDatabase db, Row row) throws Exception {
        JSONObject current = row.current;
        JSONObject incoming = row.incoming;
        require(current.optLong("accountId") > 0);
        if (row.deleted(true)) return;
        ConflictResolution.verifyReference(db, "accountTable", current, incoming, "accountId", "accountId");
        ConflictResolution.verifyReference(db, "payeeTable", current, incoming, "payeeId", "payeeId");
        require(ConflictResolution.sameText(current, "date", incoming, "date")
            && ConflictResolution.sameText(current, "checkNo", incoming, "checkNumber")
            && ConflictResolution.sameText(current, "dateEnteredFromSchedule", incoming, "dateEnteredFromSchedule")
            && current.optInt("flag", -1) == 0 && incoming.isNull("flag")
            && current.optInt("cleared") == 0 && "Uncleared".equals(incoming.optString("cleared"))
            && current.optInt("accepted") == (incoming.optBoolean("accepted") ? 1 : 0));
    }

    private static boolean emptyChildren(JSONObject wire) {
        return wire.isNull("subTransactions") || (wire.optJSONArray("subTransactions") != null
            && wire.optJSONArray("subTransactions").length() == 0);
    }

    private static int childCount(SQLiteDatabase db, JSONObject row) throws Exception {
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM txnTable WHERE parentId=?", new String[]{row.getString("_id")})) {
            require(c.moveToFirst());
            return c.getInt(0);
        }
    }

    private static Long incomingCategory(SQLiteDatabase db, JSONObject wire) throws Exception {
        if (wire.isNull("categoryId")) return null;
        try (Cursor c = db.query("categoryTable", new String[]{"_id"}, "guid=? AND deleted=0",
            new String[]{wire.getString("categoryId")}, null, null, null)) {
            require(c.moveToFirst());
            long id = c.getLong(0);
            require(!c.moveToNext());
            return id;
        }
    }

    private static String categoryGuid(SQLiteDatabase db, Long id) throws Exception {
        if (id == null) return null;
        try (Cursor c = db.query("categoryTable", new String[]{"guid"}, "_id=? AND deleted=0",
            new String[]{id.toString()}, null, null, null)) {
            require(c.moveToFirst());
            return c.getString(0);
        }
    }

    private static String name(SQLiteDatabase db, String table, Long id) {
        return id == null ? "" : ConflictStore.name(db, table, "_id", id.toString());
    }

    private static void sameExcept(JSONObject before, JSONObject after, Set<String> exceptions) throws Exception {
        for (Iterator<String> fields = before.keys(); fields.hasNext();) {
            String field = fields.next();
            if (!exceptions.contains(field)) require(ConflictResolution.sameValue(before.opt(field), after.opt(field)));
        }
    }

    static boolean resolve(Context context, String id, String key, String revision, boolean remote) throws Exception {
        JSONObject records = ConflictStore.active(context, id);
        return ConflictResolution.write(context, id, (db, adapter, knowledge) -> {
            Plan plan = validate(db, records, key);
            require(plan.revision().equals(revision));
            String learned = LocalEditKnowledge.capture(db);
            Map<String, Integer> known = WritePolicy.knowledge(learned);
            for (Entry entry : plan.entries) {
                for (Row row : entry.rows) {
                    if (!row.added) ConflictResolution.verifies(known, row.current.getString("version"));
                    ConflictResolution.verifies(known, row.incoming.getString("entityVersion"));
                }
            }
            db.execSQL(ConflictResolution.SCHEMA);
            for (Entry entry : plan.entries) {
                // The original serializes split parts inside their parent version. Transfer legs are separate items.
                String version = (String) BudgetStore.no(knowledge, "f");
                for (Row row : entry.rows) write(db, adapter, row, remote, version, learned, plan.whole && row.incomingAccount != null, entry.root);
                db.execSQL("INSERT INTO cbConflictChoice(record, version) VALUES(?, ?)", new Object[]{entry.key, version});
            }
        });
    }

    private static void write(SQLiteDatabase db, Object adapter, Row row, boolean remote, String version,
                              String learned, boolean wholeRow, Row parent) throws Exception {
        Class<?> adapterType = Class.forName(BudgetStore.C + "c.f");
        if (row.added) {
            if (remote) insertPart(db, adapter, adapterType, row, parent, version, learned);
            return;
        }
        Object builder = Class.forName(BudgetStore.C + "c.al").getConstructor().newInstance();
        Class<?>[] bool = {boolean.class};
        Class<?>[] text = {String.class};
        Long category = row.category(remote);
        if (row.amount(remote) != row.amount(false))
            BudgetStore.call(builder, "d", new Class<?>[]{long.class}, row.amount(remote));
        if (!Objects.equals(category, row.category(false)))
            BudgetStore.call(builder, "b", new Class<?>[]{adapterType, String.class}, adapter, categoryGuid(db, category));
        if (!Objects.equals(row.memo(remote), row.memo(false))) BudgetStore.call(builder, "d", text, row.memo(remote));
        if (row.deleted(remote) != row.deleted(false)) BudgetStore.call(builder, "c", bool, row.deleted(remote));
        boolean root = wholeRow && remote;
        JSONObject wire = row.incoming;
        if (root) {
            BudgetStore.call(builder, "a", new Class<?>[]{long.class}, row.incomingAccount.longValue());
            if (row.incomingPayee != null) BudgetStore.call(builder, "c", new Class<?>[]{long.class}, row.incomingPayee.longValue());
            else BudgetStore.call(builder, "g", new Class<?>[]{adapterType, String.class}, adapter, "");
            BudgetStore.call(builder, "c", text, wire.getString("date"));
            BudgetStore.call(builder, "k", text, wire.getString("cleared"));
            if (wire.isNull("flag")) BudgetStore.call(builder, "b", new Class<?>[]{int.class}, 0);
            else BudgetStore.call(builder, "i", text, wire.getString("flag"));
            BudgetStore.call(builder, "j", text, wire.isNull("checkNumber") ? null : wire.getString("checkNumber"));
            BudgetStore.call(builder, "b", new Class<?>[]{Boolean.class}, wire.optBoolean("accepted"));
            if (row.incomingTarget != null) {
                BudgetStore.call(builder, "c", new Class<?>[]{adapterType, long.class}, adapter, row.incomingTarget.longValue());
            } else if (row.endsTransfer) {
                // Empty values are how the original's own setters store "no transfer".
                BudgetStore.call(builder, "b", text, "");
                BudgetStore.call(builder, "c", new Class<?>[]{adapterType, String.class}, adapter, "");
            }
        }
        BudgetStore.call(builder, "f", text, version);
        BudgetStore.call(builder, "g", text, learned);
        BudgetStore.call(builder, "d", bool, false);
        BudgetStore.call(builder, "a", new Class<?>[]{adapterType, long.class}, adapter, row.current.getLong("_id"));
        JSONObject saved = ConflictResolution.transaction(db, row.current.getString("guid"));
        Long savedCategory = saved.isNull("categoryId") ? null : saved.getLong("categoryId");
        require(version.equals(saved.optString("version")) && learned.equals(saved.optString("madeWithKnowledge"))
            && saved.getInt("synced") == 0 && saved.getLong("amount") == row.amount(remote)
            && saved.getInt("deleted") == (row.deleted(remote) ? 1 : 0) && Objects.equals(category, savedCategory)
            && Objects.equals(row.memo(remote), saved.isNull("memo") ? null : saved.getString("memo")));
        if (root) {
            Integer flag = wire.isNull("flag") ? Integer.valueOf(0) : flagValue(wire.getString("flag"));
            require(saved.getLong("accountId") == row.incomingAccount
                && Objects.equals(row.incomingPayee, saved.isNull("payeeId") ? null : saved.getLong("payeeId"))
                && wire.getString("date").equals(saved.optString("date"))
                && Objects.equals(clearedValue(wire.getString("cleared")), saved.getInt("cleared"))
                && Objects.equals(flag, saved.getInt("flag"))
                && Objects.equals(wire.isNull("checkNumber") ? null : wire.getString("checkNumber"),
                    saved.isNull("checkNo") ? null : saved.getString("checkNo"))
                && saved.getInt("accepted") == (wire.optBoolean("accepted") ? 1 : 0));
            if (row.incomingTarget != null) {
                require(saved.getLong("targAccountId") == row.incomingTarget
                    && row.current.getString("transferGuid").equals(saved.optString("transferGuid")));
            } else if (row.endsTransfer) {
                require(saved.isNull("transferGuid") && saved.isNull("targAccountId"));
            }
            Set<String> changed = new HashSet<>(MUTABLE);
            changed.addAll(ROOT);
            if (row.incomingTarget != null || row.endsTransfer) {
                changed.add("targAccountId");
                changed.add("transferGuid");
            }
            sameExcept(row.current, saved, changed);
        } else {
            sameExcept(row.current, saved, MUTABLE);
        }
    }

    /**
     * A part added on the other device, inserted the way the original imports one: the transaction table's own
     * helper creates the row by GUID, then the builder copies the parent's account, payee, date and cleared state.
     */
    private static void insertPart(SQLiteDatabase db, Object adapter, Class<?> adapterType, Row row, Row parent,
                                   String version, String learned) throws Exception {
        JSONObject root = ConflictResolution.transaction(db, parent.current.getString("guid"));
        String guid = row.incoming.getString("entityId");
        require(absent(db, guid));
        Object table = Class.forName(BudgetStore.C + "c.w").getMethod("d").invoke(null);
        long id = (Long) BudgetStore.call(table, "a", new Class<?>[]{adapterType, String.class}, adapter, guid);
        require(id > 0);
        Object builder = Class.forName(BudgetStore.C + "c.al").getConstructor().newInstance();
        Class<?>[] text = {String.class};
        Class<?>[] number = {long.class};
        BudgetStore.call(builder, "b", number, root.getLong("_id"));
        BudgetStore.call(builder, "a", number, root.getLong("accountId"));
        if (!root.isNull("payeeId")) BudgetStore.call(builder, "c", number, root.getLong("payeeId"));
        BudgetStore.call(builder, "c", text, root.getString("date"));
        BudgetStore.call(builder, "c", new Class<?>[]{int.class}, root.getInt("cleared"));
        BudgetStore.call(builder, "d", number, row.incomingAmount);
        BudgetStore.call(builder, "b", new Class<?>[]{adapterType, String.class}, adapter, categoryGuid(db, row.incomingCategory));
        if (!row.incoming.isNull("memo")) BudgetStore.call(builder, "d", text, row.incoming.getString("memo"));
        BudgetStore.call(builder, "f", text, version);
        BudgetStore.call(builder, "g", text, learned);
        BudgetStore.call(builder, "d", new Class<?>[]{boolean.class}, false);
        BudgetStore.call(builder, "a", new Class<?>[]{adapterType, long.class}, adapter, id);
        JSONObject saved = ConflictResolution.transaction(db, guid);
        require(saved.getLong("_id") == id && saved.getInt("deleted") == 0 && saved.getLong("parentId") == root.getLong("_id")
            && saved.getLong("accountId") == root.getLong("accountId")
            && ConflictResolution.sameValue(root.opt("payeeId"), saved.opt("payeeId"))
            && root.getString("date").equals(saved.optString("date")) && saved.getInt("cleared") == root.getInt("cleared")
            && saved.getLong("amount") == row.incomingAmount && saved.isNull("transferGuid") && saved.isNull("targAccountId")
            && Objects.equals(row.incomingCategory, saved.isNull("categoryId") ? null : saved.getLong("categoryId"))
            && Objects.equals(row.incoming.isNull("memo") ? null : row.incoming.getString("memo"),
                saved.isNull("memo") ? null : saved.getString("memo"))
            && version.equals(saved.optString("version")) && learned.equals(saved.optString("madeWithKnowledge"))
            && saved.getInt("synced") == 0);
    }

    static final class Plan {
        final Kind kind;
        final List<Entry> entries;
        /** Root columns (date, account, payee, cleared, flag, check, approval) come from the chosen version. */
        boolean whole;

        Plan(Kind kind, Entry... entries) {
            this.kind = kind;
            this.entries = Arrays.asList(entries);
        }

        String key() { return entries.get(0).key; }

        String revision() {
            StringBuilder value = new StringBuilder();
            for (Entry entry : entries) value.append(entry.key).append(entry.hash);
            return value.toString();
        }
    }

    static final class Entry {
        final String key, hash;
        final JSONObject family;
        final Row root;
        final List<Row> rows = new ArrayList<>();

        Entry(String key, String hash, JSONObject family, Row root) {
            this.key = key;
            this.hash = hash;
            this.family = family;
            this.root = root;
            rows.add(root);
        }
    }

    static final class Row {
        final JSONObject current, incoming;
        final Long localCategory, incomingCategory;
        final long incomingAmount;
        final String localCategoryName, incomingCategoryName, accountName;

        Row(JSONObject current, JSONObject incoming, Long localCategory, Long incomingCategory, long incomingAmount,
            String localCategoryName, String incomingCategoryName, String accountName) {
            this.current = current;
            this.incoming = incoming;
            this.localCategory = localCategory;
            this.incomingCategory = incomingCategory;
            this.incomingAmount = incomingAmount;
            this.localCategoryName = localCategoryName;
            this.incomingCategoryName = incomingCategoryName;
            this.accountName = accountName;
        }

        /** A split part only the other version has (SPLIT only): there is no local row yet. */
        boolean added;
        /** Transfer legs taken whole: the incoming target account; and a leg the other version made ordinary. */
        Long incomingTarget;
        boolean endsTransfer;
        /** Set by validateVersion (VERSION only). */
        Long incomingAccount, incomingPayee;
        String localPayeeName = "", incomingPayeeName = "", incomingAccountName = "";

        Long category(boolean remote) { return remote ? incomingCategory : localCategory; }
        String accountName(boolean remote) { return remote && incomingAccount != null ? incomingAccountName : accountName; }
        String payeeName(boolean remote) { return remote ? incomingPayeeName : localPayeeName; }
        String date(boolean remote) { return remote ? incoming.optString("date") : current.optString("date"); }
        /** Wire name of the cleared state on either side. */
        String cleared(boolean remote) {
            if (remote) return incoming.optString("cleared");
            int value = current.optInt("cleared");
            for (String name : new String[]{"Uncleared", "Cleared", "Reconciled"})
                if (Objects.equals(clearedValue(name), value)) return name;
            return "";
        }
        /** Wire name of the flag colour on either side, or null when there is none. */
        String flag(boolean remote) {
            if (remote) return incoming.isNull("flag") ? null : incoming.optString("flag");
            int value = current.optInt("flag");
            if (value == 0) return null;
            for (String name : FLAGS) if (Objects.equals(flagValue(name), value)) return name;
            return null;
        }
        String checkNo(boolean remote) {
            JSONObject row = remote ? incoming : current;
            String key = remote ? "checkNumber" : "checkNo";
            return row.isNull(key) ? "" : row.optString(key);
        }
        boolean accepted(boolean remote) {
            return remote ? incoming.optBoolean("accepted") : current.optInt("accepted") != 0;
        }
        long amount(boolean remote) { return remote ? incomingAmount : current.optLong("amount"); }
        boolean deleted(boolean remote) { return remote ? incoming.optBoolean("isTombstone") : current.optInt("deleted") != 0; }
        String memo(boolean remote) {
            JSONObject row = remote && !deleted(true) ? incoming : current;
            return row.isNull("memo") ? null : row.optString("memo");
        }
    }
}
