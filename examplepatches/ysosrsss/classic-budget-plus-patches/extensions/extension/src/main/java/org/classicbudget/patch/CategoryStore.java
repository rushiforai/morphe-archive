package org.classicbudget.patch;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Category management from the phone, written the way YNAB 4 desktop writes it.
 *
 * Each change replaces a whole category or group item, as desktop does: the new version comes from
 * the original knowledge counter, the local tables change in the same database transaction, and an
 * outbox row (cbCategoryOutbox) hands the item to the original diff exporter (see BudgetExport).
 * Desktop overwrites a category's note with whatever an incoming item carries and the original
 * importer drops notes, so the note of the replaced version must be known (BudgetNotes index);
 * otherwise the change is refused. A row changed meanwhile by an import refuses the change too.
 *
 * Hiding follows desktop: the category moves to MasterCategory/__Hidden__ and is renamed to
 * "group ` name ` groupGuid"; showing it again moves it back to the end of that group.
 * Deleting is left to desktop: it has to reassign the transactions of the category.
 */
public final class CategoryStore {
    static final String HIDDEN = "MasterCategory/__Hidden__";
    static final String SEPARATOR = " ` ";
    static final String OUTBOX = "CREATE TABLE IF NOT EXISTS cbCategoryOutbox(guid TEXT NOT NULL, version TEXT NOT NULL,"
        + " kind TEXT NOT NULL, name TEXT NOT NULL, masterGuid TEXT, sortable INTEGER NOT NULL, note TEXT, expanded INTEGER,"
        + " synced INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(guid, version))";

    public static final class Item {
        public long id;
        public String guid, version, name, groupGuid, groupName;
        public long sortable;
        public boolean group;
    }

    final BudgetStore store;
    final SQLiteDatabase db;

    public CategoryStore(BudgetStore store) {
        this.store = store;
        this.db = store.db;
        db.execSQL(OUTBOX);
    }

    static String tr(String en, String pl) { return PlusLang.tr(en, pl); }

    // ---- reading ---------------------------------------------------------------------------------

    public Item category(String guid) {
        String sql = "SELECT c._id, c.guid, c.version, c.name, m.guid, m.name, c.sequence FROM categoryTable c"
            + " JOIN masterCategoryTable m ON m._id = c.masterCategoryId WHERE c.guid = ? AND c.deleted = 0";
        try (Cursor c = db.rawQuery(sql, new String[]{guid})) {
            if (!c.moveToFirst()) return null;
            Item i = new Item();
            i.id = c.getLong(0); i.guid = c.getString(1); i.version = c.getString(2); i.name = c.getString(3);
            i.groupGuid = c.getString(4); i.groupName = c.getString(5); i.sortable = c.isNull(6) ? 0 : c.getLong(6);
            return i;
        }
    }

    public Item group(String guid) {
        try (Cursor c = db.rawQuery("SELECT _id, guid, version, name, sequence FROM masterCategoryTable WHERE guid = ? AND deleted = 0",
            new String[]{guid})) {
            if (!c.moveToFirst()) return null;
            Item i = new Item();
            i.group = true;
            i.id = c.getLong(0); i.guid = c.getString(1); i.version = c.getString(2); i.name = c.getString(3);
            i.sortable = c.isNull(4) ? 0 : c.getLong(4);
            return i;
        }
    }

    /** Normal groups (not Hidden, Income or internal ones), in desktop order. */
    public List<Item> groups() {
        List<Item> out = new ArrayList<Item>();
        try (Cursor c = db.rawQuery("SELECT guid FROM masterCategoryTable WHERE deleted = 0 ORDER BY sequence", null)) {
            while (c.moveToNext()) if (editableGroup(c.getString(0))) out.add(group(c.getString(0)));
        }
        return out;
    }

    /** Hidden categories, each with the group it came from (parsed from desktop's hidden name). */
    public List<Item> hidden() {
        List<Item> out = new ArrayList<Item>();
        String sql = "SELECT c.guid FROM categoryTable c JOIN masterCategoryTable m ON m._id = c.masterCategoryId"
            + " WHERE c.deleted = 0 AND m.guid = ? ORDER BY c.sequence";
        try (Cursor c = db.rawQuery(sql, new String[]{HIDDEN})) {
            while (c.moveToNext()) out.add(category(c.getString(0)));
        }
        return out;
    }

    /** Desktop's hidden name "group ` name ` groupGuid": {group, name, groupGuid}, or null. */
    static String[] hiddenParts(String name) {
        if (name == null) return null;
        String[] p = name.split(" ` ", -1);
        return p.length == 3 && !p[1].isEmpty() && !p[2].isEmpty() ? p : null;
    }

    /** The visible name of a hidden category. */
    public static String shownName(Item item) {
        String[] p = HIDDEN.equals(item.groupGuid) ? hiddenParts(item.name) : null;
        return p == null ? item.name : p[1];
    }

    static boolean editableGroup(String guid) {
        // Special groups have fixed ids (MasterCategory/__Hidden__, ...); Income keeps its own categories.
        return guid != null && !guid.startsWith("MasterCategory/");
    }

    // ---- changes ---------------------------------------------------------------------------------

    static String clean(String name) throws Exception {
        String n = name == null ? "" : name.trim().replaceAll("\\s+", " ");
        if (n.isEmpty()) throw new Exception(tr("Enter a name.", "Podaj nazwę."));
        if (n.contains("`")) throw new Exception(tr("A name cannot contain the ` character (desktop uses it for hidden categories).",
            "Nazwa nie może zawierać znaku ` (komputer używa go dla ukrytych kategorii)."));
        if (n.length() > 100) throw new Exception(tr("The name is too long.", "Nazwa jest za długa."));
        return n;
    }

    void uniqueInGroup(long groupId, String name, String exceptGuid) throws Exception {
        try (Cursor c = db.rawQuery("SELECT guid, name FROM categoryTable WHERE masterCategoryId = ? AND deleted = 0",
            new String[]{Long.toString(groupId)})) {
            while (c.moveToNext())
                if (!c.getString(0).equals(exceptGuid) && c.getString(1) != null && c.getString(1).equalsIgnoreCase(name))
                    throw new Exception(tr("This group already has a category with that name.", "Ta grupa ma już kategorię o tej nazwie."));
        }
    }

    /**
     * Desktop sortableIndex after the last one: halfway to the top of the int range. Every item put at the end (also a
     * hidden or shown again category) halves what is left, so there is room for about 30. Then the nearest free number
     * before the last ones is taken: the item is not quite last until the list is reordered on the desktop, but nothing
     * is refused. {@code taken} is sorted.
     */
    static long after(List<Long> taken) throws Exception {
        if (taken.isEmpty()) return 0;
        long above = Integer.MAX_VALUE;
        for (int i = taken.size() - 1; i >= 0; i--) {
            long below = taken.get(i);
            if (above - below > 1) return below + (above - below) / 2;
            above = below;
        }
        if (above > 0) return above / 2;
        throw new Exception(tr("No room in this list; reorder it on the desktop first.",
            "Brak miejsca na tej liście; najpierw zmień kolejność na komputerze."));
    }

    List<Long> sortables(String table, String where, String... args) {
        List<Long> out = new java.util.ArrayList<>();
        try (Cursor c = db.rawQuery("SELECT sequence FROM " + table + " WHERE deleted = 0 AND sequence IS NOT NULL AND " + where + " ORDER BY sequence", args)) {
            while (c.moveToNext()) out.add(c.getLong(0));
        }
        return out;
    }

    long groupId(String guid) throws Exception {
        try (Cursor c = db.rawQuery("SELECT _id FROM masterCategoryTable WHERE guid = ? AND deleted = 0", new String[]{guid})) {
            if (c.moveToFirst()) return c.getLong(0);
        }
        throw new Exception(tr("That group is not in the budget any more.", "Tej grupy nie ma już w budżecie."));
    }

    /** Note of the version being replaced: our own outbox first, then the budget-file index. */
    BudgetNotes.Note note(Item item) {
        try (Cursor c = db.rawQuery("SELECT note FROM cbCategoryOutbox WHERE guid = ? AND version = ?", new String[]{item.guid, item.version})) {
            if (c.moveToFirst()) {
                BudgetNotes.Note n = new BudgetNotes.Note();
                n.known = true;
                n.text = c.isNull(0) ? null : c.getString(0);
                return n;
            }
        }
        return BudgetNotes.lookup(store.context, item.guid, item.version);
    }

    /** Why the item cannot be changed now, or null. */
    public String blocked(Item item) {
        if (item == null) return tr("It is not in the budget any more.", "Nie ma jej już w budżecie.");
        if (item.version == null) return null;
        if (!note(item).known)
            return tr("The desktop note of this " + (item.group ? "group" : "category") + " is unknown, so the desktop could lose it. Refresh the budget notes (ⓘ at the bottom of Budgeting) once.",
                "Nie znam notatki " + (item.group ? "tej grupy" : "tej kategorii") + " z komputera, więc komputer mógłby ją skasować. Odśwież notatki budżetu (ⓘ na dole Budżetowania).");
        return null;
    }

    public String note(String guid, boolean group) {
        Item item = group ? group(guid) : category(guid);
        if (item == null || item.version == null) return null;
        BudgetNotes.Note n = note(item);
        return n.known ? n.text : null;
    }

    public void renameCategory(String guid, String name) throws Exception {
        Item item = category(guid);
        String n = clean(name);
        if (item != null && HIDDEN.equals(item.groupGuid)) throw new Exception(tr("Show the category first.", "Najpierw przywróć kategorię."));
        if (item != null) uniqueInGroup(groupId(item.groupGuid), n, guid);
        write(item, n, item == null ? null : item.groupGuid, item == null ? 0 : item.sortable, false, null);
    }

    public void noteCategory(String guid, String text) throws Exception {
        Item item = category(guid);
        write(item, item == null ? null : item.name, item == null ? null : item.groupGuid, item == null ? 0 : item.sortable,
            true, text == null || text.trim().isEmpty() ? null : text);
    }

    public void hide(String guid) throws Exception {
        Item item = category(guid);
        if (item == null) throw new Exception(blocked(null));
        if (!editableGroup(item.groupGuid)) throw new Exception(tr("This category cannot be hidden.", "Tej kategorii nie można ukryć."));
        long hiddenId = groupId(HIDDEN);
        long sortable = after(sortables("categoryTable", "masterCategoryId = ?", Long.toString(hiddenId)));
        write(item, item.groupName + SEPARATOR + item.name + SEPARATOR + item.groupGuid, HIDDEN, sortable, false, null);
    }

    public void unhide(String guid) throws Exception {
        Item item = category(guid);
        if (item == null) throw new Exception(blocked(null));
        String[] p = hiddenParts(item.name);
        if (!HIDDEN.equals(item.groupGuid) || p == null) throw new Exception(tr("This category is not hidden.", "Ta kategoria nie jest ukryta."));
        if (group(p[2]) == null || !editableGroup(p[2]))
            throw new Exception(tr("Its group \"" + p[0] + "\" is not in the budget any more; show it on the desktop.",
                "Jej grupy „" + p[0] + "” nie ma już w budżecie; przywróć ją na komputerze."));
        long id = groupId(p[2]);
        uniqueInGroup(id, p[1], guid);
        long sortable = after(sortables("categoryTable", "masterCategoryId = ?", Long.toString(id)));
        write(item, p[1], p[2], sortable, false, null);
    }

    public String addCategory(String groupGuid, String name) throws Exception {
        String n = clean(name);
        if (!editableGroup(groupGuid)) throw new Exception(tr("Categories can be added only to your own groups.", "Kategorie można dodać tylko do własnych grup."));
        long id = groupId(groupGuid);
        uniqueInGroup(id, n, null);
        Item item = new Item();
        item.guid = UUID.randomUUID().toString().toUpperCase(Locale.ROOT);
        write(item, n, groupGuid, after(sortables("categoryTable", "masterCategoryId = ?", Long.toString(id))), true, null);
        return item.guid;
    }

    public void renameGroup(String guid, String name) throws Exception {
        Item item = group(guid);
        String n = clean(name);
        if (item != null && !editableGroup(guid)) throw new Exception(tr("This group cannot be renamed.", "Nie można zmienić nazwy tej grupy."));
        write(item, n, null, item == null ? 0 : item.sortable, false, null);
    }

    public void noteGroup(String guid, String text) throws Exception {
        Item item = group(guid);
        if (item != null && !editableGroup(guid)) throw new Exception(tr("This group cannot be changed.", "Tej grupy nie można zmienić."));
        write(item, item == null ? null : item.name, null, item == null ? 0 : item.sortable, true,
            text == null || text.trim().isEmpty() ? null : text);
    }

    public String addGroup(String name) throws Exception {
        String n = clean(name);
        try (Cursor c = db.rawQuery("SELECT 1 FROM masterCategoryTable WHERE deleted = 0 AND name = ? COLLATE NOCASE", new String[]{n})) {
            if (c.moveToFirst()) throw new Exception(tr("A group with that name already exists.", "Grupa o tej nazwie już istnieje."));
        }
        Item item = new Item();
        item.group = true;
        item.guid = UUID.randomUUID().toString().toUpperCase(Locale.ROOT);
        write(item, n, null, after(sortables("masterCategoryTable", "guid NOT LIKE 'MasterCategory/%' AND sequence < ?",
            Integer.toString(Integer.MAX_VALUE))), true, null);
        return item.guid;
    }

    /**
     * One item, as desktop would write it. item.version == null means a new item; editNote replaces the
     * note with note, otherwise the known note of the replaced version is kept.
     */
    void write(final Item item, final String name, final String masterGuid, final long sortable, final boolean editNote,
               final String note) throws Exception {
        if (item == null) throw new Exception(blocked(null));
        String why = blocked(item);
        if (why != null) throw new Exception(why);
        final Exception[] error = new Exception[1];
        Runnable operation = new Runnable() { public void run() { try {
            // The row may have been replaced by an import since the screen was drawn.
            String table = item.group ? "masterCategoryTable" : "categoryTable";
            String current = null; boolean exists = false;
            try (Cursor c = db.rawQuery("SELECT version FROM " + table + " WHERE guid = ? AND deleted = 0", new String[]{item.guid})) {
                if (c.moveToFirst()) { exists = true; current = c.getString(0); }
            }
            if (item.version == null ? exists : !item.version.equals(current))
                throw new Exception(tr("The budget changed meanwhile (sync). Try again.", "Budżet zmienił się w międzyczasie (synchronizacja). Spróbuj ponownie."));
            String keptNote = editNote ? note : item.version == null ? null : note(item).text;
            Object knowledge = BudgetStore.no(store.budget, "e");
            String version = (String) BudgetStore.no(knowledge, "f"); // original counter, inside this transaction
            ContentValues v = new ContentValues();
            v.put("guid", item.guid); v.put("version", version); v.put("name", name); v.put("sequence", sortable);
            v.put("deleted", 0); v.put("resolvedConflict", 0); v.putNull("madeWithKnowledge");
            if (!item.group) v.put("masterCategoryId", groupId(masterGuid));
            if (item.version == null) {
                if (!item.group) v.put("currentBal", 0);
                db.insertOrThrow(table, null, v);
            } else db.update(table, v, "guid = ?", new String[]{item.guid});
            ContentValues o = new ContentValues();
            o.put("guid", item.guid); o.put("version", version); o.put("kind", item.group ? "masterCategory" : "category");
            o.put("name", name); o.put("sortable", sortable);
            if (masterGuid == null) o.putNull("masterGuid"); else o.put("masterGuid", masterGuid);
            if (keptNote == null) o.putNull("note"); else o.put("note", keptNote);
            if (item.group) o.put("expanded", item.version == null || BudgetNotes.expanded(store.context, item.guid, item.version) ? 1 : 0);
            o.put("synced", 0);
            db.insertOrThrow("cbCategoryOutbox", null, o);
            BudgetNotes.record(store.context, item.guid, version, keptNote);
        } catch (Exception problem) { error[0] = problem; throw new RuntimeException(problem); } } };
        try { BudgetStore.call(store.adapter, "a", new Class<?>[]{Runnable.class}, operation); }
        catch (Exception failed) { throw error[0] != null ? error[0] : failed; }
        // Names, notes, groups and hiding leave every balance as it was.
        store.syncing = store.afterCommit(java.util.Collections.<Long>emptyList());
    }
}
