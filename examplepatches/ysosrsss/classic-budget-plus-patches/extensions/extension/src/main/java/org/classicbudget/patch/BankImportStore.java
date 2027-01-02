package org.classicbudget.patch;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The open budget, read through the live original adapter, and writes through the original
 * transaction-form save path (core.backend.r), so balances, payees, knowledge and sync behave
 * exactly as for a transaction typed by hand.
 */
final class BankImportStore {
    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
    static final String C = "com.youneedabudget.ynab.core.";
    static final String INCOME_GUID = "Category/__ImmediateIncome__";
    static final String NEXT_INCOME_GUID = "Category/__DeferredIncome__";
    private static final String REVIEW_CATEGORY = "c.deleted=0 AND COALESCE(c.guid,'')!='Category/__Split__'"
        + " AND (c.masterCategoryId IS NULL OR (m.deleted=0 AND m.name!='__Hidden__'"
        + " AND COALESCE(m.guid,'')!='MasterCategory/__Hidden__'))";
    /** core.backend.r action: 0 = DELETE, 1 = SAVE (packed-switch in r.a(); the form saves with 1). */
    static final int SAVE = 1;
    static final int DELETE = 0;
    /** How long after a purchase the same amount coming back is still suggested as its refund. */
    private static final int REFUND_DAYS = 180;

    final Context context;
    final Object budget;   // core.backend.j of the open budget
    final Object adapter;  // core.c.f
    final SQLiteDatabase db;
    final String key;      // database file name: unique per budget on this phone
    final String folder;

    static final class Account {
        long id;
        String guid, name;
        boolean onBudget;
    }

    static final class Category {
        long id;
        String name, group;
    }

    private BankImportStore(Context context, Object budget, String key) throws Exception {
        this.context = context.getApplicationContext();
        this.budget = budget;
        this.key = key;
        adapter = no(budget, "i");
        db = (SQLiteDatabase) no(adapter, "c");
        String f = "";
        try (Cursor c = db.rawQuery("SELECT value FROM keyValue WHERE name='budgetFolder'", null)) {
            if (c.moveToFirst()) f = c.getString(0);
        }
        folder = f == null ? "" : f;
    }

    static Object call(Object target, String name, Class<?>[] types, Object... args) throws Exception {
        try {
            return target.getClass().getMethod(name, types).invoke(target, args);
        } catch (InvocationTargetException wrapped) {
            Throwable cause = wrapped.getCause();
            throw cause instanceof Exception ? (Exception) cause : wrapped;
        }
    }

    static Object no(Object target, String name) throws Exception {
        return call(target, name, new Class<?>[0]);
    }

    static File database(Context context) {
        String open = context.getSharedPreferences(context.getPackageName() + "_preferences", 0).getString("lastBudget", null);
        if (open != null && open.contains("#") && Arrays.asList(context.databaseList()).contains(open)) return context.getDatabasePath(open);
        return null;
    }

    /** The budget the user has open now; refuses when it is not unambiguous. */
    static BankImportStore open(Context context) throws Exception {
        File selected = database(context);
        if (selected == null) throw new EnableBankingCore.BankException(tr("Open the budget in the app first (budget screen), then come back here.", "Najpierw otwórz budżet w aplikacji (ekran budżetu), potem wróć tutaj."));
        Object app = Class.forName(C + "app.d").getMethod("j").invoke(null);
        Field field = Class.forName(C + "app.d").getDeclaredField("h");
        field.setAccessible(true);
        Map<?, ?> map = (Map<?, ?>) field.get(app);
        Object current = null;
        synchronized (map) {
            for (Object b : map.values()) {
                if (selected.getName().equals(no(b, "j"))) {
                    if (current != null) throw new EnableBankingCore.BankException(tr("Two budgets are open. Close and reopen the app.", "Otwarte są dwa budżety. Zamknij i otwórz aplikację."));
                    current = b;
                }
            }
        }
        if (current == null) throw new EnableBankingCore.BankException(tr("Open the budget screen first, then come back here.", "Otwórz najpierw ekran budżetu, potem wróć tutaj."));
        return new BankImportStore(context, current, selected.getName());
    }

    /** Writes go to TEST/COPY budgets unless the owner explicitly allowed the real one. */
    boolean writable() {
        String upper = folder.toUpperCase(Locale.ROOT);
        return upper.contains("TEST") || upper.contains("COPY")
            || EnableBankingStore.prefs(context).getBoolean("real_budget", false);
    }

    String currency() throws Exception {
        java.util.Locale locale = (java.util.Locale)no(budget,"f");
        return java.util.Currency.getInstance(locale).getCurrencyCode();
    }

    int scale() throws Exception {
        return (Integer)no(no(budget,"b"),"a");
    }

    long units(String amount, String code) throws Exception {
        if (!currency().equals(code)) throw new EnableBankingCore.BankException(tr("The transaction and budget currency must be the same.", "Waluta operacji i budżetu musi być taka sama."));
        try {
            return new java.math.BigDecimal(amount).movePointRight(scale()).longValueExact();
        } catch (ArithmeticException incompatible) {
            throw new EnableBankingCore.BankException(tr("The budget cannot store the exact amount of this transaction.", "Budżet nie może zapisać dokładnej kwoty tej operacji."));
        }
    }

    String budgetName() {
        String name = folder.replace('\\', '/');
        int slash = name.lastIndexOf('/');
        String last = slash >= 0 && slash < name.length() - 1 ? name.substring(slash + 1) : (name.isEmpty() ? key : name);
        // Shown to the person: the folder without YNAB 4's "~1234ABCD.ynab4" suffix, as Reports shows it.
        int tilde = last.indexOf('~');
        return tilde > 0 ? last.substring(0, tilde) : last.replace(".ynab4", "");
    }

    /** The visible account with exactly this name (case ignored), or null. */
    Account accountNamed(String name) {
        for (Account a : accounts()) if (a.name != null && a.name.trim().equalsIgnoreCase(name.trim())) return a;
        return null;
    }

    List<Account> accounts() {
        List<Account> out = new ArrayList<>();
        try (Cursor c = db.rawQuery("SELECT _id, guid, name, onBudget FROM accountTable WHERE deleted=0 AND hidden=0 ORDER BY sequence, name", null)) {
            while (c.moveToNext()) {
                Account a = new Account();
                a.id = c.getLong(0);
                a.guid = c.getString(1);
                a.name = c.getString(2);
                a.onBudget = c.getInt(3) != 0;
                out.add(a);
            }
        }
        return out;
    }

    Account account(String guid) {
        for (Account a : accounts()) if (a.guid != null && a.guid.equals(guid)) return a;
        return null;
    }

    /** Active payee names for picking a rule target; transfer payees ("Transfer : …") are not ordinary payees. */
    List<String> payees() {
        List<String> out = new ArrayList<>();
        String sql = "SELECT DISTINCT name FROM payeeTable WHERE deleted = 0 AND COALESCE(active, 1) != 0 AND name IS NOT NULL AND name != ''"
            + " AND name NOT LIKE 'Transfer : %' ORDER BY name COLLATE NOCASE";
        try (Cursor c = db.rawQuery(sql, null)) {
            while (c.moveToNext()) out.add(c.getString(0));
        }
        return out;
    }

    /** The payee's name as this budget already has it (a bank's capitals would make a second payee), else the given name. */
    String knownPayee(String name) {
        return SamePayee.name(db, name);
    }

    List<Category> categories() {
        List<Category> out = new ArrayList<>();
        String sql = "SELECT c._id, c.name, m.name FROM categoryTable c JOIN masterCategoryTable m ON m._id = c.masterCategoryId"
            + " WHERE c.deleted = 0 AND m.deleted = 0 AND m.name NOT LIKE '\\_\\_%' ESCAPE '\\' AND COALESCE(m.guid,'') != 'MasterCategory/__Hidden__'"
            + " ORDER BY m.sequence, c.sequence";
        try (Cursor c = db.rawQuery(sql, null)) {
            while (c.moveToNext()) {
                Category k = new Category();
                k.id = c.getLong(0);
                k.name = c.getString(1);
                k.group = c.getString(2);
                out.add(k);
            }
        }
        int first = 0;
        for (long income : new long[] {incomeCategory(), nextIncomeCategory()}) {
            if (income <= 0) continue;
            Category k = new Category();
            k.id = income;
            k.name = categoryName(income);
            k.group = tr("Income", "Dochód");
            out.add(first++, k);
        }
        return out;
    }

    long incomeCategory() {
        return special(INCOME_GUID);
    }

    /** "Income for next month": suggested only to a payee whose previous inflow was entered so. */
    private long nextIncomeCategory() {
        return special(NEXT_INCOME_GUID);
    }

    private long special(String guid) {
        try (Cursor c = db.rawQuery("SELECT _id FROM categoryTable WHERE guid = ? AND deleted = 0", new String[] {guid})) {
            return c.moveToFirst() ? c.getLong(0) : 0;
        }
    }

    String categoryName(long id) {
        if (id == incomeCategory()) return tr("Income for this month", "Dochód na ten miesiąc");
        if (id == nextIncomeCategory()) return tr("Income for next month", "Dochód na następny miesiąc");
        try (Cursor c = db.rawQuery("SELECT name FROM categoryTable WHERE _id = ?", new String[] {Long.toString(id)})) {
            return c.moveToFirst() ? ReportTable.localized(c.getString(0)) : "?";
        }
    }

    /**
     * What a payee rule ("Remember the rule" in the form) fills in for this payee: {category, account}, each null when
     * the rule does not set it; null when no rule matches. Shown under the bank-name rule so the chain is visible.
     */
    String[] payeeRule(String payee) {
        if (payee == null || payee.trim().isEmpty()) return null;
        String category = null, account = null;
        try (Cursor c = db.rawQuery(categoryQuery(), new String[] {payee})) {
            int rule = c.getColumnIndex("cb_remember");
            if (rule >= 0 && c.moveToFirst() && c.getInt(rule) == 1) category = categoryName(c.getLong(0));
        } catch (RuntimeException ignored) {
            // No rule support in this build: nothing to show.
        }
        try {
            String sql = (String) Class.forName("org.classicbudget.patch.AccountSuggest").getMethod("payeeSql").invoke(null);
            try (Cursor c = db.rawQuery(sql, new String[] {payee})) {
                int rule = c.getColumnIndex("cb_remember");
                if (rule >= 0 && c.moveToFirst() && c.getInt(rule) == 1) {
                    try (Cursor a = db.rawQuery("SELECT name FROM accountTable WHERE _id = ?", new String[] {Long.toString(c.getLong(0))})) {
                        if (a.moveToFirst()) account = a.getString(0);
                    }
                }
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            // Account part is optional.
        }
        return category == null && account == null ? null : new String[] {category, account};
    }

    /**
     * Payee rule first, then the category last used with this payee (the Plus/original suggestion). Money coming in is
     * income only from a payee this budget has never paid: the exact amount spent there lately is a refund and gets the
     * category of that purchase, then counts the previous inflow, and another amount from a shop waits for the person (0).
     * {@code units} is signed.
     */
    long suggestCategory(String payee, long units, String date) {
        boolean inflow = units > 0;
        if (payee == null || payee.isEmpty()) return inflow ? incomeCategory() : 0;
        long[] usual = usualCategory(payee);
        if (usual[1] == 1) return usual[0];
        if (inflow) {
            long purchase = refundedCategory(payee, units, date);
            if (purchase > 0) return purchase;
            long before = previousCategory(payee, true);
            return before > 0 ? before : knownFromSpending(payee) ? 0 : incomeCategory();
        }
        // The last entry may be a salary or a refund booked as income: a purchase takes the last purchase.
        if (usual[0] > 0 && (usual[0] == incomeCategory() || usual[0] == nextIncomeCategory())) return previousCategory(payee, false);
        return usual[0];
    }

    /** The first choice of the category list for this payee, also when suggestCategory leaves the line for the person. */
    long likelyCategory(String payee, long units, String date) {
        long suggested = suggestCategory(payee, units, date);
        return suggested > 0 || payee == null || payee.isEmpty() ? suggested : usualCategory(payee)[0];
    }

    /** {category of the payee's rule or of its last entry (0 = none), 1 when it comes from a rule}. */
    private long[] usualCategory(String payee) {
        try (Cursor c = db.rawQuery(categoryQuery(), new String[] {payee})) {
            if (c.moveToFirst() && !c.isNull(0)) {
                long id = c.getLong(0);
                int rule = c.getColumnIndex("cb_remember");
                try (Cursor k = db.rawQuery("SELECT 1 FROM categoryTable c LEFT JOIN masterCategoryTable m ON m._id=c.masterCategoryId"
                    + " WHERE c._id=? AND " + REVIEW_CATEGORY, new String[] {Long.toString(id)})) {
                    if (k.moveToFirst()) return new long[] {id, rule >= 0 && c.getInt(rule) == 1 ? 1 : 0};
                }
            }
        } catch (RuntimeException malformed) {
            // A malformed rule must not stop the import; the user picks the category.
            skipped("import category", malformed);
        }
        return new long[] {0, 0};
    }

    // CROSS JOIN: SQLite then finds the payee first and looks only at its entries (one card asked for all 10,000 of them).
    private static final String PLAIN = " FROM payeeTable p CROSS JOIN txnTable t ON t.payeeId=p._id"
        + " WHERE p.name=?1 COLLATE NOCASE AND p.deleted=0 AND t.deleted=0 AND t.parentId IS NULL"
        + " AND t.targAccountId IS NULL AND COALESCE(t.transferGuid,'')=''";

    /** Category of the newest plain entry of this payee in the given direction; 0 = none. */
    private long previousCategory(String payee, boolean inflow) {
        String sql = "SELECT c._id" + PLAIN.replace(" WHERE ", " JOIN categoryTable c ON c._id=t.categoryId"
            + " LEFT JOIN masterCategoryTable m ON m._id=c.masterCategoryId WHERE ")
            + " AND t.amount" + (inflow ? ">0" : "<0") + (inflow ? "" : " AND COALESCE(c.guid,'') NOT IN ('" + INCOME_GUID + "','" + NEXT_INCOME_GUID + "')")
            + " AND " + REVIEW_CATEGORY + " ORDER BY t.date DESC,t._id DESC LIMIT 1";
        try (Cursor c = db.rawQuery(sql, new String[] {payee})) {
            return c.moveToFirst() ? c.getLong(0) : 0;
        } catch (RuntimeException unreadable) {
            skipped("previous category", unreadable);
            return 0;
        }
    }

    private boolean knownFromSpending(String payee) {
        try (Cursor c = db.rawQuery("SELECT 1" + PLAIN + " AND t.amount<0 LIMIT 1", new String[] {payee})) {
            return c.moveToFirst();
        }
    }

    private static String categoryQuery() {
        try {
            return (String) Class.forName("org.classicbudget.patch.AccountSuggest").getMethod("categorySql").invoke(null);
        } catch (ReflectiveOperationException | LinkageError absent) {
            return "SELECT t.categoryId FROM txnTable t JOIN payeeTable p ON t.payeeId = p._id WHERE p.name = ?1 AND t.deleted = 0"
                + " AND t.categoryId IS NOT NULL ORDER BY t._id DESC LIMIT 1";
        }
    }

    /**
     * Reuse the owner's rule. An inflow of exactly the amount spent at this payee lately is taken for a refund and gets
     * the category of that purchase. Then the previous choice for the same direction, whatever the account and also when
     * it was never accepted in YNAB for Windows: most entries stay unaccepted, and leaving them out lost a third of the
     * right suggestions (measured on a real budget, 24.12).
     * {@code units} is the amount without a sign.
     */
    long notificationCategory(String payee, Account account, boolean inflow, long units, String date) {
        if (account == null || !account.onBudget || payee.isEmpty()) return 0;
        try (Cursor c = db.rawQuery(categoryQuery(), new String[] {payee})) {
            int rule = c.getColumnIndex("cb_remember");
            if (rule >= 0 && c.moveToFirst() && c.getInt(rule) == 1) {
                long id = c.getLong(0);
                String sql = "SELECT 1 FROM categoryTable c LEFT JOIN masterCategoryTable m ON m._id=c.masterCategoryId"
                    + " WHERE c._id=? AND " + REVIEW_CATEGORY;
                try (Cursor category = db.rawQuery(sql, new String[] {Long.toString(id)})) {
                    if (category.moveToFirst()) return id;
                }
            }
        } catch (RuntimeException malformed) {
            // A malformed payee rule still leaves the ordinary review path available.
            skipped("category rule", malformed);
        }
        if (inflow) {
            long purchase = refundedCategory(payee, units, date);
            if (purchase > 0) return purchase;
        }
        return previousCategory(payee, inflow);
    }

    /** Category of the newest purchase from this payee for the same amount, up to REFUND_DAYS before the refund; 0 = none. */
    private long refundedCategory(String payee, long units, String date) {
        if (units <= 0 || date == null || date.length() < 10) return 0;
        String day = date.substring(0, 10);
        String sql = "SELECT c._id FROM payeeTable p CROSS JOIN txnTable t ON t.payeeId=p._id"
            + " JOIN accountTable a ON a._id=t.accountId"
            + " JOIN categoryTable c ON c._id=t.categoryId LEFT JOIN masterCategoryTable m ON m._id=c.masterCategoryId"
            // Also a purchase not yet accepted in YNAB for Windows: entries saved here stay that way until it is opened.
            + " WHERE p.name=?1 COLLATE NOCASE AND p.deleted=0 AND a.onBudget=1 AND t.deleted=0"
            + " AND t.amount=-CAST(?2 AS INTEGER) AND substr(t.date,1,10) BETWEEN ?3 AND ?4 AND t.parentId IS NULL"
            + " AND t.targAccountId IS NULL AND COALESCE(t.transferGuid,'')='' AND " + REVIEW_CATEGORY
            + " ORDER BY t.date DESC,t._id DESC LIMIT 1";
        try (Cursor c = db.rawQuery(sql, new String[] {payee, Long.toString(units), shift(day, -REFUND_DAYS), day})) {
            return c.moveToFirst() ? c.getLong(0) : 0;
        } catch (RuntimeException unreadable) {
            skipped("refund category", unreadable);
            return 0;
        }
    }

    /** A suggestion left out because of an error. Only the kind of error: its text could hold names or amounts. */
    static void skipped(String what, Throwable failure) {
        android.util.Log.w("ClassicBudgetPlus", "skipped: " + what + " " + failure.getClass().getSimpleName());
    }

    /** Working balance of the account (all live top-level rows), in budget units. */
    long balance(long accountId) {
        try (Cursor c = db.rawQuery("SELECT COALESCE(SUM(amount),0) FROM txnTable WHERE accountId=? AND deleted=0 AND parentId IS NULL",
            new String[] {Long.toString(accountId)})) {
            return c.moveToFirst() ? c.getLong(0) : 0;
        }
    }

    /** Top-level rows of the account near the bank dates, plus every row that carries a bank marker. */
    List<BankImportCore.Existing> existing(long accountId, String from, String to) {
        List<BankImportCore.Existing> out = new ArrayList<>();
        readExisting(out, " AND ((t.date BETWEEN ? AND ?) OR t.memo LIKE '%[bank:%')",
            new String[]{Long.toString(accountId), from, to});
        return out;
    }

    /**
     * Date of the earliest entry since {@code from} that the bank has not confirmed yet (uncleared, no bank marker,
     * not a YNAB balance adjustment), or null. A checkpoint never hides such an entry: the download reaches back to it.
     */
    String earliestUnconfirmed(long accountId, String from) {
        List<BankImportCore.Existing> found = new ArrayList<>();
        readExisting(found, " AND t.deleted=0 AND t.amount!=0 AND substr(t.date,1,10)>=? ORDER BY t.date",
            new String[] {Long.toString(accountId), from});
        for (BankImportCore.Existing e : found) {
            // Also a pending line imported earlier: it must still be seen when it is booked or released.
            if (e.cleared == 0 && !e.adjustment && (BankImportCore.markers(e.memo).isEmpty()
                || !BankImportCore.pendingMarkers(e.memo).isEmpty())) return e.date;
        }
        return null;
    }

    /** The newest YNAB balance adjustment of the account: {date, amount} or null. */
    BankImportCore.Existing latestAdjustment(long accountId) {
        List<BankImportCore.Existing> found = new ArrayList<>();
        readExisting(found, " AND t.deleted=0 AND p.name IN ('Manual Balance Adjustment','Reconciliation Balance Adjustment','Starting Balance')"
            + " ORDER BY t.date DESC LIMIT 1", new String[] {Long.toString(accountId)});
        for (BankImportCore.Existing e : found) if (e.adjustment) return e;
        return null;
    }

    /**
     * "Wyrównaj do banku": one cleared "Manual Balance Adjustment" for the remaining difference, like YNAB's own
     * reconciliation (payee by its fixed name, income of this month on budget accounts), through the original saver.
     * {@code expected}: the account's balance that the difference was counted from. Any other balance now means that an
     * entry arrived since (a sync, a notification), and the adjustment would add a mistake instead of removing one.
     */
    void adjustToBank(long accountId, long expected, long amount, String memo) throws Exception {
        if (!writable()) throw new EnableBankingCore.BankException(tr("Writing is enabled only in TEST/COPY budgets. ", "Zapis jest włączony tylko w budżetach TEST/COPY. ")
            + tr("For a real budget, tick “Save to the real budget”.", "Dla prawdziwego budżetu zaznacz „Zapisuj do prawdziwego budżetu”."));
        if (amount == 0) return;
        if (balance(accountId) != expected) throw changedSinceReview();
        Object state = Class.forName(C + "app.a.b").newInstance();
        call(state, "b", new Class<?>[] {long.class}, accountId);
        call(state, "b", new Class<?>[] {String.class}, "Manual Balance Adjustment");
        if (onBudget(accountId)) {
            long income = incomeCategory();
            if (income <= 0) throw new EnableBankingCore.BankException(tr("The budget has no category “Income for this month”.", "W budżecie nie ma kategorii „Dochód na ten miesiąc”."));
            call(state, "c", new Class<?>[] {long.class}, income);
        }
        call(state, "e", new Class<?>[] {long.class}, amount);
        call(state, "d", new Class<?>[] {String.class}, memo);
        date(state, today(0));
        call(state, "a", new Class<?>[] {int.class}, 1);
        Set<?> touched;
        db.beginTransaction();
        try {
            List<Object> one = new ArrayList<>();
            one.add(state);
            Object saver = Class.forName(C + "backend.r").getConstructor(Context.class, List.class, int.class,
                android.location.Location.class, Class.forName(C + "backend.j")).newInstance(context, one, SAVE, null, budget);
            touched = (Set<?>) no(saver, "a");
            if (touched == null) throw new EnableBankingCore.BankException(tr("The original save returned no result.", "Oryginalny zapis nie zwrócił wyniku."));
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        Object months = Class.forName(C + "c.m").getMethod("d").invoke(null);
        call(months, "a", new Class<?>[] {Class.forName(C + "c.f"), Iterable.class}, adapter, touched);
        no(adapter, "d");
        queueSync();
    }

    static EnableBankingCore.BankException changedSinceReview() {
        return new EnableBankingCore.BankException(tr("The account's balance in YNAB has changed since this comparison. Nothing was saved: refresh from the bank and check again.",
            "Saldo konta w YNAB zmieniło się od tego porównania. Nic nie zapisano: odśwież z banku i sprawdź jeszcze raz."));
    }

    /** Entries of every other visible account in the period (for a purchase typed into the wrong account). */
    List<BankImportCore.Existing> otherAccounts(long exceptId, String from, String to) {
        List<BankImportCore.Existing> out = new ArrayList<>();
        for (Account a : accounts()) {
            if (a.id == exceptId) continue;
            List<BankImportCore.Existing> found = new ArrayList<>();
            readExisting(found, " AND t.deleted=0 AND substr(t.date,1,10) BETWEEN ? AND ?", new String[] {Long.toString(a.id), from, to});
            for (BankImportCore.Existing e : found) {
                e.accountId = a.id;
                e.accountName = a.name;
                out.add(e);
            }
        }
        return out;
    }

    /** Date (YYYY-MM-DD) of the account's oldest entry, or null for an empty account. */
    String oldestEntry(long accountId) {
        try (Cursor c = db.rawQuery("SELECT MIN(substr(date,1,10)) FROM txnTable WHERE accountId=? AND deleted=0 AND parentId IS NULL",
            new String[] {Long.toString(accountId)})) {
            return c.moveToFirst() && !c.isNull(0) ? c.getString(0) : null;
        }
    }

    /** The entry as the register has it now, after it was opened in the form; null when it is gone from the account. */
    BankImportCore.Existing current(long accountId, long id) {
        List<BankImportCore.Existing> found = new ArrayList<>();
        readExisting(found, " AND t.deleted=0 AND t._id=?", new String[] {Long.toString(accountId), Long.toString(id)});
        return found.isEmpty() ? null : found.get(0);
    }

    /** Explicit lookup also includes transfers beyond the automatic booking window. */
    List<BankImportCore.Existing> transfers(long accountId, long units, String date) {
        List<BankImportCore.Existing> out = new ArrayList<>();
        readExisting(out, " AND t.deleted=0 AND t.amount=? AND (t.targAccountId>0 OR COALESCE(t.transferGuid,'')!='')"
            + " ORDER BY ABS(julianday(substr(t.date,1,10))-julianday(?)), t._id DESC",
            new String[]{Long.toString(accountId), Long.toString(units), date});
        return out;
    }

    private void readExisting(List<BankImportCore.Existing> out, String filter, String[] args) {
        String sql = "SELECT t._id, t.date, t.amount, t.memo, t.deleted, t.cleared, p.name,"
            + " (t.targAccountId>0 OR COALESCE(t.transferGuid,'')!=''),"
            + " EXISTS (SELECT 1 FROM txnTable ch WHERE ch.parentId=t._id AND ch.deleted=0), a.name, t.categoryId,"
            + " t.dateEnteredFromSchedule IS NOT NULL"
            + " FROM txnTable t LEFT JOIN payeeTable p ON p._id=t.payeeId"
            + " LEFT JOIN accountTable a ON a._id=t.targAccountId"
            + " WHERE t.accountId=? AND t.parentId IS NULL" + filter;
        try (Cursor c = db.rawQuery(sql, args)) {
            while (c.moveToNext()) {
                BankImportCore.Existing e = new BankImportCore.Existing();
                e.id = c.getLong(0);
                e.date = c.getString(1);
                e.amount = c.getLong(2);
                e.memo = c.getString(3);
                e.deleted = c.getInt(4) != 0;
                e.cleared = c.isNull(5) ? 0 : clearedValue(c.getString(5));
                e.payee = c.getString(6);
                e.transfer = c.getInt(7) != 0;
                if (e.transfer && !c.isNull(9)) e.payee = "Transfer : " + c.getString(9);
                e.split = c.getInt(8) != 0;
                e.categoryId = c.getLong(10);
                e.scheduled = c.getInt(11) != 0;
                e.adjustment = BankImportCore.isAdjustmentPayee(e.payee);
                // The original stores signed amounts; dates are YYYY-MM-DD.
                if (e.date != null && e.date.length() >= 10) {
                    e.date = e.date.substring(0, 10);
                    out.add(e);
                }
            }
        }
    }

    /**
     * Due occurrences of this account's scheduled transactions: the date the original scheduler enters next.
     * Skipped: definitions linked to another entry (transferGuid; read-only in Plus too) and occurrences whose
     * id is already in the register (the original scheduler's own guard, core.backend.q.a(String,a)).
     * Scheduled transfers INTO this account are not offered (they belong to the source account's definition).
     */
    List<BankImportCore.Scheduled> scheduled(long accountId) {
        return readSchedules(accountId, null);
    }

    /** Explicit transfer selection includes the next available occurrence on either side, regardless of date. */
    List<BankImportCore.Scheduled> transferSchedules(long accountId, long units) {
        return readSchedules(accountId, units);
    }

    private List<BankImportCore.Scheduled> readSchedules(long accountId, Long units) {
        List<BankImportCore.Scheduled> out = new ArrayList<>();
        String filter;
        String[] args;
        if (units == null) {
            filter = "s.accountId=?";
            args = new String[]{Long.toString(accountId)};
        } else {
            filter = "s.targAccountId>0 AND ((s.accountId=? AND s.amount=?) OR (s.targAccountId=? AND s.amount=?))";
            args = new String[]{Long.toString(accountId), Long.toString(units), Long.toString(accountId), Long.toString(-units)};
        }
        String sql = "SELECT s._id, s.guid, s.date, s.amount, s.frequency, p.name, s.memo, s.targAccountId,"
            + " (SELECT COUNT(*) FROM scheduledTxnTable ch WHERE ch.parentId = s._id AND ch.deleted = 0)"
            + ", s.accountId, src.name, dst.name FROM scheduledTxnTable s LEFT JOIN payeeTable p ON p._id = s.payeeId"
            + " LEFT JOIN accountTable src ON src._id=s.accountId LEFT JOIN accountTable dst ON dst._id=s.targAccountId"
            + " WHERE s.deleted = 0 AND s.parentId IS NULL AND " + filter + " AND COALESCE(s.transferGuid, '') = ''"
            + " AND NOT EXISTS (SELECT 1 FROM txnTable t WHERE t.guid LIKE s.guid || '_' || substr(s.date, 1, 10) || '%') ORDER BY s.date, s._id";
        try (Cursor c = db.rawQuery(sql, args)) {
            while (c.moveToNext()) {
                BankImportCore.Scheduled s = new BankImportCore.Scheduled();
                s.id = c.getLong(0);
                s.guid = c.getString(1);
                s.date = c.getString(2);
                s.amount = c.getLong(3);
                s.frequency = c.getString(4);
                s.payee = c.getString(5);
                s.memo = c.getString(6);
                s.transfer = !c.isNull(7) && c.getLong(7) > 0;
                s.split = c.getInt(8) > 0;
                s.sourceAccountId = c.getLong(9);
                s.targetAccountId = c.getLong(7);
                s.reverse = s.transfer && s.targetAccountId == accountId;
                if (s.reverse) s.amount = -s.amount;
                if (s.transfer) s.payee = "Transfer : " + c.getString(s.reverse ? 10 : 11);
                if (s.guid == null || s.date == null || s.date.length() < 10) continue;
                s.date = s.date.substring(0, 10);
                out.add(s);
            }
        }
        return out;
    }

    private static int clearedValue(String stored) {
        if (stored == null) return 0;
        if (stored.matches("\\d+")) return Integer.parseInt(stored);
        return "Cleared".equalsIgnoreCase(stored) ? 1 : "Reconciled".equalsIgnoreCase(stored) ? 2 : 0;
    }

    /** One import line chosen in the review. */
    static final class Write {
        BankImportCore.Decision decision;
        long accountId;
        Account transferAccount;
        long matchId;       // > 0: update this manual entry instead of creating one
        /** != null: the manual entry (matchId) had this amount and is corrected to the bank's (a typo). */
        Long fixFrom;
        BankImportCore.Scheduled schedule;  // != null: enter this scheduled occurrence and link it
        String payee;
        long categoryId;
        /** != null: the same purchase typed into another account; removed there once this line is saved here. */
        BankImportCore.Existing moveFrom;
        /**
         * Other bank lines of the same YNAB entry (matchId), typed there as their sum: their markers go into that
         * entry in this one write; its amount must equal the sum of all lines and stays unchanged.
         */
        final List<BankImportCore.Decision> together = new ArrayList<>();

        long total() {
            long sum = decision.amount;
            for (BankImportCore.Decision d : together) sum += d.amount;
            return sum;
        }
    }

    static final class Result {
        int created, matched, updated, removed, entered, moved;
        final Set<BankImportCore.Decision> saved = new java.util.HashSet<>();
        final List<String> failed = new ArrayList<>();
    }

    /**
     * Each line is one original save (core.backend.r commits every transaction separately anyway), so a
     * rejected line never hides what was already written. The original follow-up (budget months, observers,
     * sync) always runs for everything that was saved.
     */
    Result save(List<Write> writes) throws Exception {
        if (!writable()) throw new EnableBankingCore.BankException(tr("Writing is enabled only in TEST/COPY budgets. ", "Zapis jest włączony tylko w budżetach TEST/COPY. ")
            + tr("For a real budget, tick “Save to the real budget”.", "Dla prawdziwego budżetu zaznacz „Zapisuj do prawdziwego budżetu”."));
        Class<?> adapterClass = Class.forName(C + "c.f");
        Set<Long> matches = new java.util.HashSet<>();
        Set<Long> schedules = new java.util.HashSet<>();
        Set<String> markers = new java.util.HashSet<>();
        for (Write w : writes) {
            BankImportCore.Decision decision = w.decision;
            if (decision.action == BankImportCore.Action.UNSUPPORTED || decision.action == BankImportCore.Action.ALREADY
                || (decision.action != BankImportCore.Action.STALE && units(decision.row.amount, decision.row.currency) != decision.amount)) {
                throw new EnableBankingCore.BankException(tr("Refresh the review and check the transaction currency and amount.", "Odśwież przegląd i sprawdź walutę oraz kwotę operacji."));
            }
            boolean repeated = false;
            for (BankImportCore.Decision other : w.together) {
                if (other.action != BankImportCore.Action.NEW || units(other.row.amount, other.row.currency) != other.amount) {
                    throw new EnableBankingCore.BankException(tr("Refresh the review and check the transaction currency and amount.", "Odśwież przegląd i sprawdź walutę oraz kwotę operacji."));
                }
                repeated |= other.marker.isEmpty() || !markers.add(other.marker);
            }
            if (!w.together.isEmpty() && (w.matchId <= 0 || w.schedule != null || w.transferAccount != null || w.fixFrom != null)) {
                throw new EnableBankingCore.BankException(tr("Choose the grouped transactions again.", "Wybierz ponownie operacje połączone razem."));
            }
            if (repeated || (w.matchId > 0 && !matches.add(w.matchId)) || (w.schedule != null && !schedules.add(w.schedule.id))
                || (!w.decision.marker.isEmpty() && !markers.add(w.decision.marker))) {
                throw new EnableBankingCore.BankException(tr("Several selected transactions point to the same entry or schedule. Choose one match.", "Kilka wybranych operacji wskazuje ten sam wpis lub zlecenie. Wybierz jedno połączenie."));
            }
            boolean newLine = w.matchId <= 0 && w.schedule == null && w.decision.action != BankImportCore.Action.UPDATE && w.decision.action != BankImportCore.Action.STALE;
            boolean categoryRequired = onBudget(w.accountId);
            if (w.transferAccount != null) {
                Account target = account(w.transferAccount.guid);
                if (!newLine || target == null || target.id == w.accountId || target.id != w.transferAccount.id
                    || !target.name.equals(w.transferAccount.name) || target.onBudget != w.transferAccount.onBudget) {
                    throw new EnableBankingCore.BankException(tr("The transfer account changed. Choose it again.", "Konto transferu zmieniło się. Wybierz je ponownie."));
                }
                categoryRequired = categoryRequired != target.onBudget;
            }
            long peer = w.transferAccount != null ? w.transferAccount.id
                : w.schedule != null && w.schedule.transfer ? (w.schedule.reverse ? w.schedule.sourceAccountId : w.schedule.targetAccountId) : 0;
            if (peer > 0) for (Write other : writes) {
                if (other.accountId == peer && other.decision.amount == -decision.amount
                    && BankImportCore.dayDistance(other.decision.row.date, decision.row.date) <= BankImportCore.MATCH_DAYS) {
                    throw new EnableBankingCore.BankException(tr("Save the transfer first, then match the download from the other account with its entry.", "Zapisz najpierw sam transfer, a potem połącz pobranie z drugiego konta z jego wpisem."));
                }
            }
            if (newLine && w.categoryId <= 0 && categoryRequired) {
                throw new EnableBankingCore.BankException(tr("Choose a category for: ", "Wybierz kategorię dla: ") + PlusUi.day(w.decision.row.date) + " " + w.decision.row.amount);
            }
        }
        Result result = new Result();
        java.util.Set<Object> categories = new java.util.HashSet<>();
        try {
            for (Write w : writes) {
                String label = PlusUi.day(w.decision.row.date) + " " + w.decision.row.amount + " " + w.payee;
                try {
                    Set<?> touched = saveOne(w);
                    result.saved.add(w.decision);
                    result.saved.addAll(w.together);
                    if (touched != null) categories.addAll(touched);
                    if (w.decision.action == BankImportCore.Action.STALE) result.removed++;
                    else if (w.decision.updatesHold(w.matchId)) result.updated++;
                    else if (w.schedule != null) result.entered++;
                    else if (w.matchId > 0) result.matched++;
                    else result.created++;
                    if (w.moveFrom != null) {
                        try {
                            fixUnconfirmed(w.moveFrom.accountId, w.moveFrom.id, w.moveFrom.amount, null);
                            result.moved++;
                        } catch (Exception kept) {
                            result.failed.add(label + tr(" — saved, but the entry in “", " — zapisano, ale wpis w „") + w.moveFrom.accountName + tr("” remained: ", "” został: ")
                                + String.valueOf(refusal(kept) == null ? kept.getMessage() : refusal(kept)).replaceAll("\\.+$", "") + tr(". Delete it manually.", ". Usuń go ręcznie."));
                        }
                    }
                } catch (Exception rejected) {
                    String why = rejected instanceof EnableBankingCore.BankException ? String.valueOf(rejected.getMessage()) : refusal(rejected);
                    result.failed.add(label + " — " + (why == null ? rejected.getClass().getSimpleName() : why));
                }
            }
        } finally {
            if (result.created + result.matched + result.updated + result.removed + result.entered > 0) {
                // Same follow-up as the original transaction form (core.app.a.e): budget months, then observers.
                Object months = Class.forName(C + "c.m").getMethod("d").invoke(null);
                call(months, "a", new Class<?>[] {adapterClass, Iterable.class}, adapter, categories);
                no(adapter, "d");
                queueSync();
            }
        }
        return result;
    }

    /** Why the original saver (core.backend.r$a) refused an entry; its own texts are fixed and English. Null for any other failure. */
    static String refusal(Throwable rejected) {
        if (!rejected.getClass().getName().startsWith(C)) return null;
        String text = String.valueOf(rejected.getMessage());
        if (text.equals("No category specified"))
            return tr("No category in YNAB. Choose one there first.", "Brak kategorii w YNAB. Najpierw ją tam wybierz.");
        if (text.equals("Amount not fully assigned to categories"))
            return tr("The parts of this split do not add up to the amount. Correct the split in YNAB first.", "Części tego podziału nie dają całej kwoty. Najpierw popraw podział w YNAB.");
        return text;
    }

    /**
     * A manual entry the bank has not confirmed, changed from the "W YNAB, ale nie w banku" list: deleted
     * (newAmount null) or given another amount. Plain uncleared one-account entries only, through the original
     * saver, with the same follow-up as a review save. The entry must still have the amount the user saw.
     */
    void fixUnconfirmed(long accountId, long id, long expected, Long newAmount) throws Exception {
        if (!writable()) throw new EnableBankingCore.BankException(tr("Writing is enabled only in TEST/COPY budgets. ", "Zapis jest włączony tylko w budżetach TEST/COPY. ")
            + tr("For a real budget, tick “Save to the real budget”.", "Dla prawdziwego budżetu zaznacz „Zapisuj do prawdziwego budżetu”."));
        Set<?> touched;
        db.beginTransaction();
        try {
            try (Cursor c = db.rawQuery("SELECT amount, cleared, COALESCE(transferGuid,''), targAccountId,"
                + " EXISTS (SELECT 1 FROM txnTable ch WHERE ch.parentId=t._id AND ch.deleted=0)"
                + " FROM txnTable t WHERE _id=? AND accountId=? AND deleted=0 AND parentId IS NULL",
                new String[] {Long.toString(id), Long.toString(accountId)})) {
                if (!c.moveToFirst() || c.getLong(0) != expected) {
                    throw new EnableBankingCore.BankException(tr("The entry changed since the download. Refresh the review.", "Wpis zmienił się od pobrania. Odśwież przegląd."));
                }
                if ((!c.isNull(1) && clearedValue(c.getString(1)) != 0) || !c.getString(2).isEmpty() || c.getLong(3) > 0 || c.getInt(4) != 0) {
                    throw new EnableBankingCore.BankException(tr("Only a plain, uncleared entry can be changed here. Fix a transfer or split in YNAB.", "Tu zmieniam tylko zwykły, nierozliczony wpis. Transfer lub podział popraw w YNAB."));
                }
            }
            Object state = load(id);
            int mode = SAVE;
            if (newAmount == null) mode = DELETE;
            else call(state, "e", new Class<?>[] {long.class}, newAmount.longValue());
            List<Object> one = new ArrayList<>();
            one.add(state);
            Object saver = Class.forName(C + "backend.r").getConstructor(Context.class, List.class, int.class,
                android.location.Location.class, Class.forName(C + "backend.j")).newInstance(context, one, mode, null, budget);
            touched = (Set<?>) no(saver, "a");
            if (touched == null) throw new EnableBankingCore.BankException(tr("The original save returned no result.", "Oryginalny zapis nie zwrócił wyniku."));
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        // Same follow-up as save(): budget months, observers, sync.
        Object months = Class.forName(C + "c.m").getMethod("d").invoke(null);
        call(months, "a", new Class<?>[] {Class.forName(C + "c.f"), Iterable.class}, adapter, touched);
        no(adapter, "d");
        queueSync();
    }

    private Object load(long id) throws Exception {
        // Instance b(f,J) loads a register transaction (txnTable); the static a(f,J) loads a scheduled one.
        Object state = Class.forName(C + "app.a.b").newInstance();
        call(state, "b", new Class<?>[] {Class.forName(C + "c.f"), long.class}, adapter, id);
        if (((Long) no(state, "w")) != id || ((Long) no(state, "u")) <= 0) {
            throw new EnableBankingCore.BankException(tr("Could not load the entry from the budget.", "Nie udało się wczytać wpisu z budżetu."));
        }
        return state;
    }

    static void date(Object state, String date) throws Exception {
        call(state, "f", new Class<?>[] {int.class}, Integer.parseInt(date.substring(0, 4)));
        call(state, "e", new Class<?>[] {int.class}, Integer.parseInt(date.substring(5, 7)));
        call(state, "b", new Class<?>[] {int.class}, Integer.parseInt(date.substring(8, 10)));
    }

    private Set<?> saveOne(Write w) throws Exception {
        // Serialize the marker/snapshot checks with the native write, also across two review screens.
        db.beginTransaction();
        try {
            Set<?> touched = writeChecked(w);
            db.setTransactionSuccessful();
            return touched;
        } finally {
            db.endTransaction();
        }
    }

    private Set<?> writeChecked(Write w) throws Exception {
        // The review may remain open across several saves. Recheck the bank ID before every creation or link.
        if (w.decision.action != BankImportCore.Action.UPDATE && w.decision.action != BankImportCore.Action.STALE
            && !w.decision.updatesHold(w.matchId)) {
            List<String> written = new ArrayList<>();
            written.add(w.decision.marker);
            for (BankImportCore.Decision other : w.together) written.add(other.marker);
            for (String booked : written) {
                String pending = booked.substring(0, booked.length() - 1) + "~]";
                // A deleted entry is not a duplicate: "Add again" for a transaction deleted in YNAB writes it anew (the
                // review only offers that after the person chose it; until then the plan keeps it out).
                try (Cursor c = db.rawQuery("SELECT 1 FROM txnTable WHERE accountId=? AND deleted=0 AND (instr(memo,?)>0 OR instr(memo,?)>0) LIMIT 1",
                    new String[]{Long.toString(w.accountId), booked, pending})) {
                    if (c.moveToFirst()) throw new EnableBankingCore.BankException(tr("This transaction is already in the register. Refresh the download.", "Ta operacja jest już w rejestrze. Odśwież pobranie."));
                }
            }
        }
        if (w.matchId > 0) {
            BankImportCore.Existing snapshot = w.decision.existing(w.matchId);
            if (snapshot == null) throw new EnableBankingCore.BankException(tr("The entry to match is missing.", "Brak wskazanego wpisu do połączenia."));
            try (Cursor c = db.rawQuery("SELECT amount,memo,cleared FROM txnTable WHERE _id=? AND accountId=? AND deleted=0",
                new String[]{Long.toString(w.matchId), Long.toString(w.accountId)})) {
                boolean found = c.moveToFirst();
                // A transfer's other side may already carry this save's marker: YNAB 4 shares the memo of both sides.
                boolean memoSame = found && (android.text.TextUtils.equals(c.getString(1), snapshot.memo)
                    || snapshot.transfer && BankImportCore.onlyPeerMarkerAdded(snapshot.memo, c.getString(1)));
                if (!found || c.getLong(0) != snapshot.amount || !memoSame
                    || (!c.isNull(2) ? clearedValue(c.getString(2)) : 0) != snapshot.cleared) {
                    throw new EnableBankingCore.BankException(tr("The entry changed since the download. Refresh the review.", "Wpis zmienił się od pobrania. Odśwież przegląd."));
                }
            }
        }
        if (w.schedule != null) return enterScheduled(w);
        BankRow row = w.decision.row;
        BankImportCore.Action action = w.decision.action;
        Object state;
        int mode = SAVE;
        if (action == BankImportCore.Action.STALE) {
            // A released card hold: remove the uncleared line we imported. Only on explicit confirmation.
            state = load(w.decision.candidates.get(0).id);
            if (((Integer) no(state, "d")) != 0) throw new EnableBankingCore.BankException(tr("The entry is already reconciled; not deleting it.", "Wpis jest już uzgodniony; nie usuwam."));
            mode = DELETE;
        } else if (w.decision.updatesHold(w.matchId)) {
            // The pending line is booked now: bank amount, cleared; exactly one current marker. The date stays: it is
            // the purchase day the user wants to see, not the later booking day (decision 14.12).
            state = load(w.matchId > 0 ? w.matchId : w.decision.candidates.get(0).id);
            String currentMemo = (String) no(state, "A");
            BankImportCore.Existing target = w.decision.existing(w.matchId);
            String memo;
            if (target != null && target.transfer) {
                String pending = w.decision.marker.substring(0, w.decision.marker.length() - 1) + "~]";
                memo = currentMemo.replace(pending, w.decision.marker);
            } else {
                String base = BankImportCore.withoutMarkers(currentMemo);
                memo = base.isEmpty() ? w.decision.marker : base + " " + w.decision.marker;
            }
            call(state, "d", new Class<?>[] {String.class}, memo);
            call(state, "e", new Class<?>[] {long.class}, w.decision.amount);
            // As below: reconciled meanwhile (the user counts what the bank only holds) stays reconciled.
            if (((Integer) no(state, "d")) == 0) call(state, "a", new Class<?>[] {int.class}, 1);
        } else if (w.matchId > 0) {
            state = load(w.matchId);
            // A group: the entry holds the sum of all its bank lines.
            long expected = w.fixFrom != null ? w.fixFrom : w.total();
            if (((Long) no(state, "u")) != w.accountId || ((Long) no(state, "y")) != expected) {
                throw new EnableBankingCore.BankException(tr("The selected entry changed amount or account. Download again.", "Wybrany wpis zmienił kwotę lub konto. Pobierz ponownie."));
            }
            // A typo found by the user: the bank's amount wins, the rest of the entry (date, payee, category) stays.
            if (w.fixFrom != null) call(state, "e", new Class<?>[] {long.class}, w.decision.amount);
            String memo = BankImportCore.memo((String) no(state, "A"), row, BankImportCore.writtenMarker(row, w.decision.marker));
            // A group: the other lines' markers follow (they are booked: sumGroup takes no pending lines).
            for (BankImportCore.Decision other : w.together) memo = BankImportCore.memo(memo, other.row, other.marker);
            call(state, "d", new Class<?>[] {String.class}, memo);
            if (!row.pending) {
                // The user's date stays (Actual's default, "update dates" off): with a 7-day window the bank's
                // booking date could move an entry into another month of the budget.
                // The bank confirmed it: cleared. A reconciled entry is never lowered back to cleared.
                if (((Integer) no(state, "d")) == 0) call(state, "a", new Class<?>[] {int.class}, 1);
            }
        } else {
            state = Class.forName(C + "app.a.b").newInstance();
            call(state, "b", new Class<?>[] {long.class}, w.accountId);
            String payee = w.transferAccount == null ? BankImportCore.safePayee(w.payee) : "Transfer : " + w.transferAccount.name;
            call(state, "b", new Class<?>[] {String.class}, payee);
            if (w.transferAccount != null) {
                // Classic resolves the special payee by name. Verify the resolved ID before its native saver runs.
                long target = (Long) call(state, "a", new Class<?>[]{Class.forName(C + "c.f")}, adapter);
                if (target != w.transferAccount.id) throw new EnableBankingCore.BankException(tr("The name does not point to the selected transfer account.", "Nazwa nie wskazuje wybranego konta transferu."));
            }
            if (w.categoryId > 0) call(state, "c", new Class<?>[] {long.class}, w.categoryId);
            call(state, "e", new Class<?>[] {long.class}, w.decision.amount);
            call(state, "d", new Class<?>[] {String.class}, BankImportCore.memo("", row, BankImportCore.writtenMarker(row, w.decision.marker)));
            // "accepted" stays as the phone form leaves it (false): YNAB 4 on Windows then shows it for acceptance.
            date(state, row.writeDate());
            // Pending lines stay uncleared until the bank books them.
            call(state, "a", new Class<?>[] {int.class}, row.pending ? 0 : 1);
        }
        List<Object> one = new ArrayList<>();
        one.add(state);
        Object saver = Class.forName(C + "backend.r").getConstructor(Context.class, List.class, int.class,
            android.location.Location.class, Class.forName(C + "backend.j")).newInstance(context, one, mode, null, budget);
        Set<?> touched = (Set<?>) no(saver, "a");
        if (touched == null) throw new EnableBankingCore.BankException(tr("The original save returned no result.", "Oryginalny zapis nie zwrócił wyniku."));
        return touched;
    }

    /**
     * Enters one scheduled occurrence exactly like the original scheduler (core.backend.q.a(Context)): the
     * transaction state from the definition (static app.a.b.a(f,J)), the occurrence id "<guid>_<date>_0" (and
     * "_T_0" for the transfer side), accepted=false, dateEnteredFromSchedule=today; then, in the same DB
     * transaction, the definition moves to its next date (c.v.a) or, for "Once", is removed (c.z.a). Differences
     * to the scheduler, all from the bank: booking date, cleared, the bank marker in the memo and (plain
     * definitions only) the bank amount.
     */
    private Set<?> enterScheduled(Write w) throws Exception {
        BankRow row = w.decision.row;
        String marker = BankImportCore.writtenMarker(row, w.decision.marker);
        return enterOccurrence(w.schedule, w.accountId, row.writeDate(), w.decision.amount, row.pending || w.schedule.reverse ? 0 : 1,
            memo -> BankImportCore.memo(memo, row, marker), !row.pending);
    }

    /** The memo of an entered occurrence: the definition's memo with the source's marker. */
    interface MemoChange { String apply(String scheduledMemo); }

    /**
     * Enters the occurrence of a schedule that a bank notification reported ("Enter the scheduled one" in To review):
     * the notification's date, the schedule's amount, not cleared (a notification is not a booked operation), and the
     * notification marker in the memo, so the same card is recognized as saved. Only plain and outgoing-side
     * definitions: an incoming scheduled transfer belongs to the other account's definition.
     */
    Set<?> enterScheduledFromAlert(BankImportCore.Scheduled s, long accountId, String date, String marker) throws Exception {
        if (s.reverse) throw new EnableBankingCore.BankException(tr("Enter this transfer from the account it starts in.", "Wprowadź ten transfer z konta, z którego wychodzi."));
        Set<?> touched;
        // One DB transaction, as saveOne: the entry and the moved definition are kept together or not at all,
        // otherwise the scheduler would add the same occurrence a second time.
        db.beginTransaction();
        try {
            try (Cursor c = db.rawQuery("SELECT 1 FROM txnTable WHERE instr(memo, ?) > 0 LIMIT 1", new String[] {marker})) {
                if (c.moveToFirst()) throw new EnableBankingCore.BankException(tr("This transaction is already in this budget.", "Ta operacja została już dodana do tego budżetu."));
            }
            touched = enterOccurrence(s, accountId, date, s.amount, 0,
                memo -> memo == null || memo.trim().isEmpty() ? marker : memo + " " + marker, false);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        // Same follow-up as save(): budget months (category balances), then observers and sync. Without it the
        // category of the entered occurrence kept its old balance until another save recalculated the month.
        Object months = Class.forName(C + "c.m").getMethod("d").invoke(null);
        call(months, "a", new Class<?>[] {Class.forName(C + "c.f"), Iterable.class}, adapter, touched);
        no(adapter, "d");
        queueSync();
        return touched;
    }

    /**
     * "That's it" in To review: puts the notification marker into the memo of the entry the notification turned out to
     * be ([add]), or takes it out again ("Unlink"). Saved through the original saver like any edit, so the other phone and
     * YNAB on Windows see the link too; before 18.12 the link lived only in this phone's preferences, and the same
     * notification opened as a new expense elsewhere. Returns false when the entry is no longer in the budget.
     */
    boolean alertMarker(String guid, String marker, boolean add) throws Exception {
        long id;
        try (Cursor c = db.rawQuery("SELECT _id FROM txnTable WHERE guid=? AND deleted=0", new String[] {guid})) {
            if (!c.moveToFirst()) return false;
            id = c.getLong(0);
        }
        Set<?> touched;
        db.beginTransaction();
        try {
            Object state = load(id);
            String memo = (String) no(state, "A");
            String changed = add ? withMarker(memo, marker) : withoutMarker(memo, marker);
            if (changed.equals(memo == null ? "" : memo)) return true;
            call(state, "d", new Class<?>[] {String.class}, changed);
            List<Object> one = new ArrayList<>();
            one.add(state);
            Object saver = Class.forName(C + "backend.r").getConstructor(Context.class, List.class, int.class,
                android.location.Location.class, Class.forName(C + "backend.j")).newInstance(context, one, SAVE, null, budget);
            touched = (Set<?>) no(saver, "a");
            if (touched == null) throw new EnableBankingCore.BankException(tr("The original save returned no result.", "Oryginalny zapis nie zwrócił wyniku."));
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        // Same follow-up as enterScheduledFromAlert: budget months, observers, sync.
        Object months = Class.forName(C + "c.m").getMethod("d").invoke(null);
        call(months, "a", new Class<?>[] {Class.forName(C + "c.f"), Iterable.class}, adapter, touched);
        no(adapter, "d");
        queueSync();
        return true;
    }

    static String withMarker(String memo, String marker) {
        String base = memo == null ? "" : memo.trim();
        if (base.contains(marker)) return base;
        return base.isEmpty() ? marker : base + " " + marker;
    }

    static String withoutMarker(String memo, String marker) {
        String base = memo == null ? "" : memo;
        int at = base.indexOf(marker);
        if (at < 0) return base;
        String before = base.substring(0, at).trim();
        String after = base.substring(at + marker.length()).trim();
        if (before.isEmpty()) return after;
        if (after.isEmpty()) return before;
        return before + " " + after;
    }

    private Set<?> enterOccurrence(BankImportCore.Scheduled s, long accountId, String entryDate, long amount, int cleared,
                                   MemoChange memoChange, boolean clearPeer) throws Exception {
        String frequency;
        int twiceDay;
        String sql = "SELECT date, frequency, twiceAMonthStartDay, amount, accountId, targAccountId, guid FROM scheduledTxnTable WHERE _id = ? AND deleted = 0 AND parentId IS NULL";
        try (Cursor c = db.rawQuery(sql, new String[] {Long.toString(s.id)})) {
            String date = c.moveToFirst() ? c.getString(0) : null;
            if (date == null || !date.startsWith(s.date) || !s.guid.equals(c.getString(6))
                || c.getLong(3) != (s.reverse ? -s.amount : s.amount) || c.getLong(4) != s.sourceAccountId
                || c.getLong(5) != s.targetAccountId || accountId != (s.reverse ? s.targetAccountId : s.sourceAccountId)) {
                throw new EnableBankingCore.BankException(tr("The schedule changed meanwhile (already entered?). Download again.", "Zlecenie zmieniło się w międzyczasie (już wprowadzone?). Pobierz ponownie."));
            }
            frequency = c.getString(1);
            twiceDay = c.getInt(2);
        }
        try (Cursor c = db.rawQuery("SELECT 1 FROM txnTable WHERE guid LIKE ?", new String[] {s.guid + "_" + s.date + "%"})) {
            if (c.moveToFirst()) throw new EnableBankingCore.BankException(tr("This schedule occurrence is already in the register.", "To wystąpienie zlecenia jest już w rejestrze."));
        }
        if (amount != s.amount && !s.simple()) {
            throw new EnableBankingCore.BankException(tr("The amount differs from the schedule (transfer or split): add it as new or fix the schedule.", "Kwota różni się od zlecenia (transfer lub podział): dodaj jako nową albo popraw zlecenie."));
        }
        Class<?> adapterClass = Class.forName(C + "c.f");
        Class<?> dateClass = Class.forName("a.a.a");
        Object state;
        try {
            state = Class.forName(C + "app.a.b").getMethod("a", adapterClass, long.class).invoke(null, adapter, s.id);
        } catch (InvocationTargetException wrapped) {
            throw wrapped.getCause() instanceof Exception ? (Exception) wrapped.getCause() : wrapped;
        }
        String occurrence = BankImportCore.occurrenceGuid(s);
        date(state, entryDate);
        call(state, "c", new Class<?>[] {String.class}, occurrence);
        call(state, "e", new Class<?>[] {String.class}, occurrence + "_T_0");
        call(state, "a", new Class<?>[] {boolean.class}, false);
        Object today = no(Class.forName(C + "app.d").getMethod("k").invoke(null), "a");
        call(state, "a", new Class<?>[] {dateClass}, today);
        call(state, "d", new Class<?>[] {String.class}, memoChange.apply((String) no(state, "A")));
        if (amount != s.amount) call(state, "e", new Class<?>[] {long.class}, amount);
        call(state, "a", new Class<?>[] {int.class}, cleared);
        List<Object> one = new ArrayList<>();
        one.add(state);
        Object saver = Class.forName(C + "backend.r").getConstructor(Context.class, List.class, int.class,
            android.location.Location.class, Class.forName(C + "backend.j")).newInstance(context, one, SAVE, null, budget);
        Set<?> touched = (Set<?>) no(saver, "a");
        if (touched == null) throw new EnableBankingCore.BankException(tr("The original save returned no result.", "Oryginalny zapis nie zwrócił wyniku."));
        if (s.reverse && clearPeer) {
            // The original scheduler enters the source side first. Clear the side actually reported by the bank.
            long peerId;
            try (Cursor peer = db.rawQuery("SELECT b._id FROM txnTable a JOIN txnTable b ON b.guid=a.transferGuid"
                + " WHERE a.guid=? AND b.accountId=? AND b.amount=? AND b.deleted=0",
                new String[]{occurrence, Long.toString(accountId), Long.toString(amount)})) {
                if (!peer.moveToFirst()) throw new EnableBankingCore.BankException(tr("The other side of the schedule was not found.", "Nie znaleziono drugiej strony zlecenia."));
                peerId = peer.getLong(0);
            }
            Object peer = load(peerId);
            call(peer, "a", new Class<?>[]{int.class}, 1);
            Object savePeer = Class.forName(C + "backend.r").getConstructor(Context.class, List.class, int.class,
                android.location.Location.class, Class.forName(C + "backend.j")).newInstance(context,
                java.util.Collections.singletonList(peer), SAVE, null, budget);
            Set<?> peerTouched = (Set<?>) no(savePeer, "a");
            if (peerTouched == null) throw new EnableBankingCore.BankException(tr("The transfer clearing was not saved.", "Nie zapisano rozliczenia transferu."));
            Set<Object> both = new java.util.HashSet<>(touched);
            both.addAll(peerTouched);
            touched = both;
        }
        Object knowledge = no(budget, "e");
        if ("Once".equals(frequency)) {
            Object table = Class.forName(C + "c.v").getMethod("d").invoke(null);
            Class.forName(C + "c.z").getMethod("a", adapterClass, Class.forName(C + "c.k"), long.class, Class.forName(C + "cloud.q"))
                .invoke(null, adapter, table, s.id, knowledge);
        } else {
            Object at = dateClass.getConstructor(String.class).newInstance(s.date);
            Object next = Class.forName(C + "c.v").getMethod("a", dateClass, String.class, int.class).invoke(null, at, frequency, twiceDay);
            Object builder = Class.forName(C + "c.ai").newInstance();
            call(builder, "c", new Class<?>[] {String.class}, call(next, "a", new Class<?>[] {String.class}, "YYYY-MM-DD"));
            call(builder, "d", new Class<?>[] {boolean.class}, false);
            call(builder, "f", new Class<?>[] {String.class}, no(knowledge, "f"));
            call(builder, "a", new Class<?>[] {adapterClass, long.class}, adapter, s.id);
        }
        return touched;
    }

    boolean onBudget(long accountId) {
        try (Cursor c = db.rawQuery("SELECT onBudget FROM accountTable WHERE _id = ?", new String[] {Long.toString(accountId)})) {
            return !c.moveToFirst() || c.getInt(0) != 0;
        }
    }

    /** This screen is not the original overview: queue the original sync so the import is not left unsent. */
    void queueSync() {
        try {
            Class<?> reason = Class.forName(C + "cloud.o$a");
            Class.forName(C + "cloud.o").getMethod("a", Context.class, Class.forName(C + "cloud.g"), reason)
                .invoke(null, context, budget, reason.getField("a").get(null));
        } catch (Throwable failure) {
            // Saved locally; the original overview sends it when the budget screen is opened.
            skipped("sync request", failure);
        }
    }

    /** The phone's calendar day of a moment, as BankImportStore.today gives it for now. */
    static String localDay(long time) {
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.setTimeInMillis(time);
        return String.format(Locale.ROOT, "%04d-%02d-%02d", c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH) + 1,
            c.get(java.util.Calendar.DAY_OF_MONTH));
    }

    static String shift(String date, int days) {
        java.util.Calendar c = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"), Locale.ROOT);
        c.clear();
        c.set(Integer.parseInt(date.substring(0, 4)), Integer.parseInt(date.substring(5, 7)) - 1, Integer.parseInt(date.substring(8, 10)));
        c.add(java.util.Calendar.DAY_OF_YEAR, days);
        return String.format(Locale.ROOT, "%04d-%02d-%02d", c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH) + 1,
            c.get(java.util.Calendar.DAY_OF_MONTH));
    }

    static String today(int minusDays) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, -minusDays);
        return String.format(Locale.ROOT, "%04d-%02d-%02d", c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }
}
