package org.classicbudget.patch;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.widget.Toast;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * A new bank transaction opened in the original form before it is saved ("Open in the form…" in Bank transactions):
 * payee, category, memo and split are the person's, the amount and the account stay the bank's. The bank marker goes
 * into the memo when the form is saved, so opening the form alone changes nothing. The hooks of NotificationEntry in
 * the original form call this class when the form was opened from here.
 */
final class BankFormEntry {
    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
    private static final String EDITOR = "com.youneedabudget.ynab.app.edit.TxnEntryActivity";
    private static final String MARKER = "org.classicbudget.patch.BANK_MARKER";
    /** See NotificationEntry: the native form's "direction follows the category" and "payee from a nearby place" bits. */
    private static final int SUGGEST_DIRECTION_FROM_CATEGORY = 0x400;
    private static final int SUGGEST_PAYEE_FROM_PLACE = 0x200;

    private BankFormEntry() { }

    /** What the form starts with, and after a save what it wrote. Only in memory: a killed app opens the review again. */
    static final class Draft {
        /** Budget the review was made for (BankImportStore.key). */
        String budget;
        BankRow row;
        /** Marker of the booked transaction, from the review's decision. */
        String booked;
        long accountId;
        String accountName;
        long amount;
        String payee = "";
        long categoryId;

        private boolean saving;
        /** Id of the entry the form saved; 0 while there is none. */
        long savedId;
        String savedPayee = "";

        String written() {
            return BankImportCore.writtenMarker(row, booked);
        }
    }

    private static Draft current;

    static void open(Activity activity, Draft draft, int request) {
        current = draft;
        Intent editor = new Intent().setClassName(activity.getPackageName(), EDITOR).putExtra(MARKER, draft.written());
        activity.startActivityForResult(editor, request);
    }

    /** The draft whose form has just closed; it is handed over once. */
    static Draft take() {
        Draft done = current;
        current = null;
        return done;
    }

    static boolean opened(Activity activity) {
        return activity.getIntent().hasExtra(MARKER);
    }

    static void prefill(Activity activity) {
        try {
            Draft draft = draft(activity);
            BankImportStore store = selectedBudget(activity, draft);
            if (alreadySaved(store, draft)) throw new EnableBankingCore.BankException(alreadyThere());
            Object state = field(activity, "m");
            BankImportStore.call(state, "e", new Class<?>[] {long.class}, draft.amount);
            int cleared = SUGGEST_PAYEE_FROM_PLACE | (draft.amount > 0 ? SUGGEST_DIRECTION_FROM_CATEGORY : 0);
            Field suggestible = activity.getClass().getDeclaredField("x");
            suggestible.setAccessible(true);
            suggestible.setInt(activity, suggestible.getInt(activity) & ~cleared);
            Field location = activity.getClass().getDeclaredField("r");
            location.setAccessible(true);
            location.set(activity, null);
            BankImportStore.date(state, draft.row.writeDate());
            if (!draft.payee.isEmpty()) BankImportStore.call(state, "b", new Class<?>[] {String.class}, draft.payee);
            String memo = draft.row.memo == null ? "" : draft.row.memo.trim();
            if (!memo.isEmpty()) BankImportStore.call(state, "d", new Class<?>[] {String.class}, memo);
            // A pending line stays uncleared until the bank books it, as in a save without the form.
            BankImportStore.call(state, "a", new Class<?>[] {int.class}, draft.row.pending ? 0 : 1);
            Method chooseAccount = activity.getClass().getDeclaredMethod("a", long.class);
            chooseAccount.setAccessible(true);
            chooseAccount.invoke(activity, draft.accountId);
            if (draft.categoryId > 0) BankImportStore.call(state, "c", new Class<?>[] {long.class}, draft.categoryId);
        } catch (Exception failure) {
            Toast.makeText(activity, error(failure), Toast.LENGTH_LONG).show();
            activity.finish();
        }
    }

    static boolean beforeSave(Activity activity) {
        try {
            // Read-only budgets still use the original editor's response.
            if (!Boolean.TRUE.equals(BankImportStore.no(field(activity, "q"), "m"))) return true;
            Draft draft = draft(activity);
            BankImportStore store = selectedBudget(activity, draft);
            if (draft.saving) return false;
            if (alreadySaved(store, draft)) throw new EnableBankingCore.BankException(alreadyThere());
            Object state = field(activity, "m");
            if ((Long) BankImportStore.no(state, "u") != draft.accountId) {
                throw new EnableBankingCore.BankException(tr("The bank has this transaction on the account “", "Bank ma tę operację na koncie „")
                    + draft.accountName + tr("”. Choose that account.", "”. Wybierz to konto."));
            }
            if ((Long) BankImportStore.no(state, "y") != draft.amount) {
                throw new EnableBankingCore.BankException(tr("The amount must be the same as at the bank: ", "Kwota musi być taka jak w banku: ")
                    + PlusUi.money(draft.row.amount, draft.amount > 0, draft.row.currency) + ".");
            }
            String payee = (String) BankImportStore.no(state, "m");
            if (payee == null || payee.trim().isEmpty()) throw new EnableBankingCore.BankException(tr("Choose a payee.", "Wybierz płatnika."));
            if (store.onBudget(draft.accountId) && (Long) BankImportStore.no(state, "v") <= 0 && !payee.startsWith(PayeeRules.TRANSFER)) {
                throw new EnableBankingCore.BankException(tr("Choose a category.", "Wybierz kategorię."));
            }
            String memo = (String) BankImportStore.no(state, "A");
            BankImportStore.call(state, "d", new Class<?>[] {String.class}, BankImportStore.withMarker(memo, draft.written()));
            draft.saving = true;
            return true;
        } catch (Exception failure) {
            new PlusTheme.Plain(activity).setMessage(error(failure)).setPositiveButton("OK", null).show();
            return false;
        }
    }

    /** The save callback also reports refusals, so the register decides whether the entry is there. */
    static void afterSave(Activity activity) {
        try {
            Draft draft = draft(activity);
            draft.saving = false;
            BankImportStore store = selectedBudget(activity, draft);
            // Both sides of a transfer share the memo, so the account decides.
            try (Cursor rows = store.db.rawQuery("SELECT t._id, p.name FROM txnTable t LEFT JOIN payeeTable p ON p._id=t.payeeId"
                + " WHERE instr(t.memo, ?) > 0 AND t.deleted=0 AND t.parentId IS NULL AND t.accountId=? ORDER BY t._id DESC LIMIT 1",
                new String[] {draft.written(), Long.toString(draft.accountId)})) {
                if (!rows.moveToFirst()) return;
                draft.savedId = rows.getLong(0);
                draft.savedPayee = rows.isNull(1) ? "" : rows.getString(1).trim();
            }
        } catch (Exception failure) {
            // The marker is in the memo: the next download recognizes the entry even when this review does not.
            BankImportStore.skipped("after a bank form save", failure);
        }
    }

    private static Draft draft(Activity activity) throws EnableBankingCore.BankException {
        Draft draft = current;
        if (draft == null || !draft.written().equals(activity.getIntent().getStringExtra(MARKER))) {
            throw new EnableBankingCore.BankException(tr("Open the transaction again from the bank transactions.", "Otwórz operację ponownie z listy operacji z banku."));
        }
        return draft;
    }

    private static BankImportStore selectedBudget(Activity activity, Draft draft) throws Exception {
        BankImportStore store = BankImportStore.open(activity);
        if (!store.key.equals(draft.budget) || store.budget != field(activity, "q")) {
            throw new EnableBankingCore.BankException(tr("Another budget is open than in the review. Download again.", "Otwarty jest inny budżet niż w przeglądzie. Pobierz ponownie."));
        }
        return store;
    }

    /** As in a save without the form: a deleted entry is not a duplicate, a pending one of the same transaction is. */
    private static boolean alreadySaved(BankImportStore store, Draft draft) {
        String pending = draft.booked.substring(0, draft.booked.length() - 1) + "~]";
        try (Cursor rows = store.db.rawQuery("SELECT 1 FROM txnTable WHERE accountId=? AND deleted=0 AND (instr(memo,?)>0 OR instr(memo,?)>0) LIMIT 1",
            new String[] {Long.toString(draft.accountId), draft.booked, pending})) {
            return rows.moveToFirst();
        }
    }

    private static String alreadyThere() {
        return tr("This transaction is already in the register. Refresh the download.", "Ta operacja jest już w rejestrze. Odśwież pobranie.");
    }

    private static Object field(Object value, String name) throws ReflectiveOperationException {
        Field field = value.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(value);
    }

    private static String error(Exception failure) {
        if (failure instanceof EnableBankingCore.BankException) return failure.getMessage();
        android.util.Log.w("ClassicBudgetPlus", "bank transaction in the form", failure);
        return tr("Could not open or save the transaction. Check that the budget is open.", "Nie udało się otworzyć lub zapisać transakcji. Sprawdź, czy budżet jest otwarty.");
    }
}
