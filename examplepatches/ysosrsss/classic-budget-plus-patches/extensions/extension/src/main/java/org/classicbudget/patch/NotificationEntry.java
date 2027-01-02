package org.classicbudget.patch;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.widget.Toast;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Bridges a profiled notification to the original Android transaction editor. */
public final class NotificationEntry {
    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
    private static final String EDITOR = "com.youneedabudget.ynab.app.edit.TxnEntryActivity";
    private static final String RECEIPT = "org.classicbudget.patch.RECEIPT_ID";
    private static final String BUDGET = "org.classicbudget.patch.RECEIPT_BUDGET";
    private static final int SUGGEST_DIRECTION_FROM_CATEGORY = 0x400;
    /** Native "payee not chosen yet" bit: while set, a nearby payee place replaces the payee and the save stores the
     *  phone's location as the payee's place (TxnEntryActivity.f, a(Location)). */
    private static final int SUGGEST_PAYEE_FROM_PLACE = 0x200;
    private static final Set<String> saving = new HashSet<>();

    private NotificationEntry() { }

    static void show(Activity activity, MerchantNames.Seen entry) {
        try {
            BankImportStore store = BankImportStore.open(activity);
            store.units(entry.amount,entry.currency);
            // Linked with "That's it" or closed by a bank import: never a new expense from here (before 18.12 a tap
            // in History opened the editor, as the linked entry is left out of the lookup below).
            String linked = MerchantStore.claimOf(activity, entry.id);
            if (linked != null) {
                showLinked(activity, store, entry, linked);
                return;
            }
            if (alreadySaved(store, entry.id)) {
                MerchantStore.markReviewed(activity, entry.id);
                message(activity, tr("This transaction is already in this budget.", "Ta operacja została już dodana do tego budżetu."));
                return;
            }
            InBudget found = inBudget(store, entry, MerchantStore.claimed(activity, MerchantStore.list(activity)),
                MerchantStore.refusedOf(activity, entry.id));
            if (found != null) {
                offerFound(activity, store, entry, found);
                return;
            }
            continueEntry(activity, store, entry, false);
        } catch (Exception failure) {
            message(activity, error(failure));
        }
    }

    /** "Add anyway" on a card that shows a similar entry: the question {@link #show} would ask is already answered. */
    static void showAnyway(Activity activity, MerchantNames.Seen entry) {
        try {
            BankImportStore store = BankImportStore.open(activity);
            store.units(entry.amount, entry.currency);
            if (MerchantStore.claimOf(activity, entry.id) != null || alreadySaved(store, entry.id)) show(activity, entry);
            else continueEntry(activity, store, entry, true);
        } catch (Exception failure) {
            message(activity, error(failure));
        }
    }

    private static void continueEntry(Activity activity, BankImportStore store, MerchantNames.Seen entry, boolean confirmed) {
        Due due = schedule(store, entry);
        if (due != null) {
            offerSchedule(activity, store, entry, due);
            return;
        }
        openEditor(activity, store, entry, confirmed);
    }

    private static void openEditor(Activity activity, BankImportStore store, MerchantNames.Seen entry) {
        openEditor(activity, store, entry, false);
    }

    /** [confirmed]: the person already chose to add it next to a similar entry, so the save does not ask again. */
    private static void openEditor(Activity activity, BankImportStore store, MerchantNames.Seen entry, boolean confirmed) {
        Intent editor = new Intent().setClassName(activity.getPackageName(), EDITOR)
            .putExtra(RECEIPT, entry.id).putExtra(BUDGET, store.key);
        if (confirmed) editor.putExtra(CONFIRMED, true);
        activity.startActivity(editor);
    }

    /** A budget entry the notification may already be: entered by hand or imported from the bank. */
    static final class InBudget {
        String guid, date, payee;
        boolean fromBank;
        /** A scheduled entry or a transfer dated more than a day before the notification: only offered, never linked by itself. */
        boolean early;

        String describe() {
            String name = payee == null || payee.isEmpty() ? tr("(no payee)", "(bez płatnika)") : payee;
            return name + " · " + PlusUi.day(date) + (fromBank ? tr(" · from the bank", " · z banku") : "");
        }
    }

    /**
     * Pairs open notifications with budget entries, one entry per notification, oldest notification first. One imported
     * from the bank (Enable Banking) closes the notification by itself, so the "To review" count drops right after an
     * import; one entered by hand is returned, keyed by notification id, to be offered on its card.
     */
    static synchronized java.util.Map<String, InBudget> match(android.content.Context context, BankImportStore store) {
        java.util.Map<String, InBudget> manual = new java.util.HashMap<>();
        List<MerchantNames.Seen> entries = MerchantStore.list(context);
        Set<String> taken = MerchantStore.claimed(context, entries);
        for (MerchantNames.Seen entry : entries) {
            if (entry.reviewed) continue;
            InBudget found = inBudget(store, entry, taken, MerchantStore.refusedOf(context, entry.id));
            if (found == null) continue;
            taken.add(found.guid);
            if (found.fromBank && !found.early) MerchantStore.claim(context, entry.id, found.guid);
            else manual.put(entry.id, found);
        }
        return manual;
    }

    /** After a bank import, or when the drawer shows the count: closes notifications the import already covers. */
    static void closeImported(android.content.Context context, BankImportStore store) {
        try {
            if (MerchantStore.unread(context) > 0) match(context, store);
        } catch (Exception failure) {
            // Matching is a convenience: "To review" repeats it when opened.
            BankImportStore.skipped("match with the bank", failure);
        }
    }

    static void closeImported(android.content.Context context) {
        try {
            if (MerchantStore.unread(context) == 0) return;
            closeImported(context, BankImportStore.open(context));
        } catch (Exception noBudget) {
            // No unambiguous open budget: nothing to match against yet.
        }
    }

    /**
     * The scheduler enters a payment on its date, but the bank takes it on the next working day (due 24 December, taken
     * on the 28th). A transfer entered from the other bank has that bank's date (a card top-up on the 22nd), while this one
     * books it and notifies days later (the 24th); it counts only until this side is confirmed (uncleared). Shorter than
     * a week, so a weekly payment never points at the previous one.
     */
    private static final int EARLY_DAYS = 5;

    /**
     * The entry on the notification's mapped account with the same amount, dated from a day before to three days after
     * it (one entered by the scheduler or an uncleared transfer: from EARLY_DAYS before), that no other notification is linked to (a
     * memo marker or a claim in [taken]). The nearest date wins. Without an account mapping nothing is looked up: the
     * same amount on any account says too little.
     * [refused]: the entry the person unlinked from this notification, never offered for it again.
     */
    static InBudget inBudget(BankImportStore store, MerchantNames.Seen entry, Set<String> taken, String refused) {
        try {
            if (entry.date == null || !entry.date.matches("\\d{4}-\\d{2}-\\d{2}")) return null;
            BankImportStore.Account account = NotificationRules.account(store, entry);
            if (account == null) return null;
            long units = store.units(entry.amount, entry.currency);
            String sql = "SELECT t.guid, substr(t.date,1,10), p.name, instr(COALESCE(t.memo,''),'[bank:')>0,"
                + " substr(t.date,1,10)<date(?,'-1 day')"
                + " FROM txnTable t LEFT JOIN payeeTable p ON p._id=t.payeeId"
                + " WHERE t.accountId=? AND t.amount=? AND t.deleted=0 AND t.parentId IS NULL"
                + " AND substr(t.date,1,10)<=date(?,'+3 days')"
                + " AND (substr(t.date,1,10)>=date(?,'-1 day')"
                + " OR (t.dateEnteredFromSchedule IS NOT NULL OR t.cleared=0 AND (t.targAccountId>0 OR COALESCE(t.transferGuid,'')!=''))"
                + " AND substr(t.date,1,10)>=date(?,'-" + EARLY_DAYS + " days'))"
                + " AND instr(COALESCE(t.memo,''),'[alert:')=0 AND instr(COALESCE(t.memo,''),'[iko:')=0"
                + " ORDER BY abs(julianday(substr(t.date,1,10))-julianday(?)), t._id";
            String[] params = {entry.date, Long.toString(account.id), Long.toString(entry.inflow ? units : -units),
                entry.date, entry.date, entry.date, entry.date};
            try (Cursor rows = store.db.rawQuery(sql, params)) {
                while (rows.moveToNext()) {
                    String guid = rows.getString(0);
                    if (guid == null || taken.contains(guid) || guid.equals(refused)) continue;
                    InBudget found = new InBudget();
                    found.guid = guid;
                    found.date = rows.getString(1);
                    found.payee = rows.getString(2);
                    found.fromBank = rows.getInt(3) != 0;
                    found.early = rows.getInt(4) != 0;
                    return found;
                }
            }
        } catch (Exception unreadable) {
            // Only a hint: without it the notification is offered as before.
        }
        return null;
    }

    private static void offerFound(Activity activity, BankImportStore store, MerchantNames.Seen entry, InBudget found) {
        new PlusTheme.Plain(activity)
            .setTitle(entry.inflow ? tr("This inflow may already be in the budget", "Ten wpływ może już być w budżecie")
                : tr("This expense may already be in the budget", "Ten wydatek może już być w budżecie"))
            .setMessage(tr("Same account and amount: ", "To samo konto i kwota: ") + found.describe())
            .setPositiveButton(tr("That's it", "To ten wpis"), (d, w) -> link(activity, entry, found))
            .setNeutralButton(tr("Add anyway", "Dodaj mimo to"), (d, w) -> continueEntry(activity, store, entry, true))
            .setNegativeButton(tr("Cancel", "Anuluj"), null)
            .show();
    }

    /**
     * "That's it": the notification marker goes into the entry's memo (seen by the other phone and on Windows), then the
     * card closes. Without the marker the link would stay on this phone only (dev.7 to dev.12).
     */
    static void link(Activity activity, MerchantNames.Seen entry, InBudget found) {
        try {
            BankImportStore store = BankImportStore.open(activity);
            if (!store.alertMarker(found.guid, marker(entry.id), true)) {
                throw new EnableBankingCore.BankException(tr("That entry is no longer in the open budget.", "Tego wpisu nie ma już w otwartym budżecie."));
            }
            MerchantStore.claim(activity, entry.id, found.guid);
        } catch (Exception failure) {
            android.util.Log.w("ClassicBudgetPlus", "link a notification", failure);
            message(activity, error(failure));
        }
    }

    /**
     * "Unlink": the card is open again and the entry is not offered for it any more; a marker "That's it" put in the
     * memo is taken out. An entry deleted meanwhile only loses the link.
     */
    static void unlink(Activity activity, MerchantNames.Seen entry) {
        String guid = MerchantStore.claimOf(activity, entry.id);
        if (guid == null) return;
        try {
            BankImportStore.open(activity).alertMarker(guid, marker(entry.id), false);
            MerchantStore.unclaim(activity, entry.id, guid);
        } catch (Exception failure) {
            android.util.Log.w("ClassicBudgetPlus", "unlink a notification", failure);
            message(activity, error(failure));
        }
    }

    private static void showLinked(Activity activity, BankImportStore store, MerchantNames.Seen entry, String guid) {
        String text;
        try (Cursor c = store.db.rawQuery("SELECT substr(t.date,1,10), p.name, t.deleted FROM txnTable t"
            + " LEFT JOIN payeeTable p ON p._id=t.payeeId WHERE t.guid=?", new String[] {guid})) {
            if (!c.moveToFirst()) text = tr("The linked entry is not in this budget.", "Powiązanego wpisu nie ma w tym budżecie.");
            else if (c.getInt(2) != 0) text = tr("The linked entry was deleted in YNAB.", "Powiązany wpis usunięto w YNAB.");
            else {
                InBudget found = new InBudget();
                found.date = c.getString(0);
                found.payee = c.getString(1);
                text = tr("Linked to: ", "Powiązana z: ") + found.describe();
            }
        }
        new PlusTheme.Plain(activity)
            .setTitle(tr("This transaction is already in the budget", "Ta operacja jest już w budżecie"))
            .setMessage(text)
            .setPositiveButton("OK", null)
            .setNeutralButton(tr("Unlink", "Odłącz"), (d, w) -> unlink(activity, entry))
            .show();
    }

    /** Notifications with an entry in the budget saved from them (memo marker), by notification id; deleted ones not. */
    static Set<String> saved(BankImportStore store) {
        Set<String> ids = new HashSet<>();
        java.util.regex.Pattern marker = java.util.regex.Pattern.compile("\\[(?:alert|iko):([0-9a-f]{16})\\]");
        try (Cursor rows = store.db.rawQuery("SELECT memo FROM txnTable WHERE deleted=0"
            + " AND (instr(memo,'[alert:')>0 OR instr(memo,'[iko:')>0)", null)) {
            while (rows.moveToNext()) {
                java.util.regex.Matcher found = marker.matcher(rows.getString(0));
                while (found.find()) ids.add(found.group(1));
            }
        }
        return ids;
    }

    /**
     * A notification about a payment the budget already has as a scheduled transaction (rent, a subscription, a
     * loan) would become a second entry next to the one the scheduler adds on its date. Only one candidate on the
     * mapped account is offered; with none or several the editor opens as before.
     */
    private static final class Due {
        final BankImportCore.Scheduled schedule;
        final long accountId;
        Due(BankImportCore.Scheduled schedule, long accountId) { this.schedule = schedule; this.accountId = accountId; }
    }

    private static Due schedule(BankImportStore store, MerchantNames.Seen entry) {
        try {
            BankImportStore.Account account = NotificationRules.account(store, entry);
            if (account == null) return null;
            long units = store.units(entry.amount, entry.currency);
            List<BankImportCore.Scheduled> found = BankImportCore.alertSchedules(store.scheduled(account.id),
                entry.inflow ? units : -units, entry.date);
            if (found.size() != 1) return null;
            return new Due(found.get(0), account.id);
        } catch (Exception unreadable) {
            // The schedule is only a hint: without it the notification opens in the editor as before.
            return null;
        }
    }

    private static void offerSchedule(Activity activity, BankImportStore store, MerchantNames.Seen entry, Due due) {
        BankImportCore.Scheduled s = due.schedule;
        String name = s.payee == null || s.payee.isEmpty() ? tr("(no payee)", "(bez płatnika)") : s.payee;
        String text = tr("The budget has a scheduled transaction with this amount: ", "W budżecie jest zaplanowana transakcja na tę kwotę: ")
            + name + " · " + NotificationReviewActivity.amount(entry) + " · " + PlusUi.day(s.date) + "\n\n"
            + tr("Enter it now with the date of the notification. The scheduler will not add it again; the next one stays scheduled.",
                "Wprowadź ją teraz z datą powiadomienia. Harmonogram nie doda jej drugi raz; kolejna zostaje zaplanowana.");
        new PlusTheme.Plain(activity)
            .setTitle(tr("Scheduled transaction", "Transakcja zaplanowana"))
            .setMessage(text)
            .setPositiveButton(tr("Enter scheduled", "Wprowadź zaplanowaną"), (d, w) -> {
                try {
                    // The budget may have changed while the question was open: write only to the same one.
                    BankImportStore now = BankImportStore.open(activity);
                    if (!now.key.equals(store.key)) throw new EnableBankingCore.BankException(tr("Another budget is open now. Open the transaction again.", "Otwarty jest już inny budżet. Otwórz transakcję ponownie."));
                    if (alreadySaved(now, entry.id)) throw new EnableBankingCore.BankException(tr("This transaction is already in this budget.", "Ta operacja została już dodana do tego budżetu."));
                    now.enterScheduledFromAlert(s, due.accountId, entry.date, marker(entry.id));
                    MerchantStore.markReviewed(activity, entry.id);
                    Toast.makeText(activity, tr("Scheduled transaction entered.", "Wprowadzono zlecenie stałe."), Toast.LENGTH_LONG).show();
                } catch (Exception failure) {
                    android.util.Log.w("ClassicBudgetPlus", "enter scheduled from a notification", failure);
                    message(activity, error(failure));
                }
            })
            .setNeutralButton(tr("Add as new", "Dodaj jako nową"), (d, w) -> openEditor(activity, store, entry))
            .setNegativeButton(tr("Cancel", "Anuluj"), null)
            .show();
    }

    /** What the form gets from a notification. The "To review" card shows the same plan before the form opens. */
    static final class Plan {
        /** The mapped account; null when it is chosen in the form. */
        BankImportStore.Account account;
        /** The other side when a rule turns the entry into a transfer. */
        BankImportStore.Account peer;
        String payee;
        /** The payee comes from a rule, not from the notification. */
        boolean fromRule;
        /** 0 when nothing is suggested. */
        long category;
    }

    static Plan plan(BankImportStore store, MerchantNames.Seen entry, List<PayeeRules.Rule> rules) throws Exception {
        return plan(store, entry, rules, true);
    }

    /** {@code category}: false for a card that only shows the payee; the category costs the most to find. */
    static Plan plan(BankImportStore store, MerchantNames.Seen entry, List<PayeeRules.Rule> rules, boolean category) throws Exception {
        long units = store.units(entry.amount, entry.currency);
        Plan plan = new Plan();
        BankImportStore.Account account = NotificationRules.account(store, entry);
        PayeeRules.Rule rule = PayeeRules.find(entry.name, rules, account == null ? null : account.guid);
        // "Transfer : Revolut": the native editor makes a transfer of a payee named after an account. Only for an
        // existing account other than the paying one; any other "Transfer : …" text stays a plain payee name.
        BankImportStore.Account peer = rule == null || PayeeRules.transferAccount(rule.payee) == null ? null
            : store.accountNamed(PayeeRules.transferAccount(rule.payee));
        boolean transfer = peer != null && (account == null || account.id != peer.id);
        // A transfer rule that does not apply here (the paying account itself, e.g. the Revolut fee paid from Revolut)
        // keeps the name from the notification; before 12.12 the payee became the text "Transfer : Revolut".
        boolean transferRule = rule != null && PayeeRules.transferAccount(rule.payee) != null;
        plan.account = account;
        plan.peer = transfer ? peer : null;
        plan.fromRule = transfer || rule != null && !transferRule;
        plan.payee = transfer ? PayeeRules.TRANSFER + peer.name
            : store.knownPayee(BankImportCore.safePayee(rule == null || transferRule ? entry.name : rule.payee));
        plan.category = transfer || !category ? 0 : store.notificationCategory(plan.payee, account, entry.inflow, units, entry.date);
        return plan;
    }

    /** Called after the original editor binds the budget and before it creates the entry view. */
    public static boolean prefill(Object budgetCallback, boolean originalShowAmount) {
        Activity activity = null;
        try {
            activity = (Activity) field(budgetCallback, "a");
            if (BankFormEntry.opened(activity)) {
                BankFormEntry.prefill(activity);
                return false;
            }
            String id = activity.getIntent().getStringExtra(RECEIPT);
            if (id == null) return originalShowAmount;
            BankImportStore store = selectedBudget(activity);
            if (alreadySaved(store, id)) {
                MerchantStore.markReviewed(activity, id);
                Toast.makeText(activity, tr("This transaction is already in the budget.", "Ta operacja jest już w budżecie."), Toast.LENGTH_SHORT).show();
                activity.finish();
                return false;
            }
            MerchantNames.Seen entry = receipt(activity, id);
            long units = store.units(entry.amount,entry.currency);
            Object state = field(activity, "m");
            BankImportStore.call(state, "e", new Class<?>[] {long.class}, entry.inflow ? units : -units);
            if (entry.inflow) {
                // This is the bit the native editor clears after a person chooses a direction.
                // Keep the deposit positive even when it is assigned to an ordinary category.
                Field suggestible = activity.getClass().getDeclaredField("x");
                suggestible.setAccessible(true);
                suggestible.setInt(activity, suggestible.getInt(activity) & ~SUGGEST_DIRECTION_FROM_CATEGORY);
            }
            BankImportStore.date(state, entry.date);
            Plan plan = plan(store, entry, RuleDialog.load(activity));
            BankImportStore.call(state, "b", new Class<?>[] {String.class}, plan.payee);
            // The notification names the payee, as if the person had chosen it: a payee place near the phone must not
            // replace it (check28: a shop saved here earlier took over a notification from another shop).
            Field payeeSuggestible = activity.getClass().getDeclaredField("x");
            payeeSuggestible.setAccessible(true);
            payeeSuggestible.setInt(activity, payeeSuggestible.getInt(activity) & ~SUGGEST_PAYEE_FROM_PLACE);
            // Without the bit the editor keeps no location either, so the save does not store where the phone is now
            // as the shop's place (the notification may be an online payment reviewed at home).
            Field location = activity.getClass().getDeclaredField("r");
            location.setAccessible(true);
            location.set(activity, null);
            BankImportStore.call(state, "a", new Class<?>[] {int.class}, 0);
            // The native setter keeps the explicitly mapped account or leaves the field for manual selection.
            Method chooseAccount = activity.getClass().getDeclaredMethod("a", long.class);
            chooseAccount.setAccessible(true);
            chooseAccount.invoke(activity, plan.account == null ? -1L : plan.account.id);
            if (plan.category > 0) BankImportStore.call(state, "c", new Class<?>[] {long.class}, plan.category);
            return false; // The amount is ready. Tapping the amount still opens the native keypad.
        } catch (Exception failure) {
            if (activity != null && activity.getIntent().hasExtra(RECEIPT)) {
                Toast.makeText(activity, error(failure), Toast.LENGTH_LONG).show();
                activity.finish();
                return false;
            }
            return originalShowAmount;
        }
    }

    /** Called after native validation. Read-only budgets still use the original editor's response. */
    public static boolean beforeSave(Activity activity) {
        if (BankFormEntry.opened(activity)) return BankFormEntry.beforeSave(activity);
        String id = activity.getIntent().getStringExtra(RECEIPT);
        if (id == null) return true;
        try {
            Object nativeBudget = field(activity, "q");
            if (!Boolean.TRUE.equals(BankImportStore.no(nativeBudget, "m"))) return true;
            BankImportStore store = selectedBudget(activity);
            if (alreadySaved(store, id)) {
                MerchantStore.markReviewed(activity, id);
                message(activity, tr("This transaction is already in this budget.", "Ta operacja została już dodana do tego budżetu."));
                return false;
            }
            if (saving.contains(saveKey(activity, id))) return false;
            MerchantNames.Seen entry = receipt(activity, id);
            store.units(entry.amount, entry.currency);
            Object state = field(activity, "m");
            long accountId = (Long) BankImportStore.no(state, "u");
            long amount = (Long) BankImportStore.no(state, "y");
            String payee = (String) BankImportStore.no(state, "m");
            boolean inflow = amount > 0; // as in the form: the person may have corrected the direction
            if (accountId <= 0 || amount == 0 || payee == null || payee.trim().isEmpty()) {
                message(activity, tr("Check the account, the payee and the amount.", "Sprawdź konto, płatnika i kwotę."));
                return false;
            }
            if (store.onBudget(accountId) && (Long) BankImportStore.no(state, "v") <= 0
                && !payee.startsWith("Transfer : ")) {
                message(activity, inflow ? tr("Choose a category for the inflow.", "Wybierz kategorię wpływu.") : tr("Choose a category for the expense.", "Wybierz kategorię wydatku."));
                return false;
            }
            boolean confirmed = takeConfirmation(activity);
            boolean similar = !confirmed && similarTransaction(store, accountId, amount, date(state), payee);
            if (!confirmed && inflow != entry.inflow) {
                // A profile can read the direction wrongly; a minus typed or left out by mistake must not pass in silence.
                String question = inflow ? tr("The notification was read as an expense, and the form has an inflow.", "Powiadomienie odczytano jako wydatek, a w formularzu jest wpływ.")
                    : tr("The notification was read as an inflow, and the form has an expense.", "Powiadomienie odczytano jako wpływ, a w formularzu jest wydatek.");
                if (similar) question += "\n\n" + tr("A similar transaction is already in the budget. Check whether it is a separate one.", "Podobna operacja jest już w budżecie. Sprawdź, czy to osobna.");
                new PlusTheme.Plain(activity).setTitle(inflow ? tr("Save as an inflow?", "Zapisać jako wpływ?") : tr("Save as an expense?", "Zapisać jako wydatek?"))
                    .setMessage(question)
                    .setNegativeButton(tr("Cancel", "Anuluj"), null)
                    .setPositiveButton(tr("Save", "Zapisz"), (dialog, button) -> confirmSave(activity)).show();
                return false;
            }
            if (similar) {
                new PlusTheme.Plain(activity).setTitle(inflow ? tr("A similar inflow is already in the budget", "Podobny wpływ jest już w budżecie")
                    : tr("A similar expense is already in the budget", "Podobny wydatek jest już w budżecie"))
                    .setMessage(tr("Check whether it is a separate transaction on this account.", "Sprawdź, czy to osobna operacja na tym koncie."))
                    .setNegativeButton(tr("Cancel", "Anuluj"), null)
                    .setPositiveButton(tr("Add anyway", "Dodaj mimo to"), (dialog, button) -> confirmSave(activity)).show();
                return false;
            }
            String memo = (String) BankImportStore.no(state, "A");
            String marker = marker(id);
            if (memo == null || memo.isEmpty()) memo = marker;
            else if (!memo.contains(marker)) memo += " " + marker;
            BankImportStore.call(state, "d", new Class<?>[] {String.class}, memo);
            BankImportStore.call(state, "a", new Class<?>[] {boolean.class}, true);
            saving.add(saveKey(activity, id));
            return true;
        } catch (Exception failure) {
            message(activity, error(failure));
            return false;
        }
    }

    /** A save result alone can also represent a rejection. Check the real ledger before reviewing. */
    public static void afterSave(Activity activity) {
        if (BankFormEntry.opened(activity)) {
            BankFormEntry.afterSave(activity);
            return;
        }
        String id = activity.getIntent().getStringExtra(RECEIPT);
        if (id == null) return;
        saving.remove(saveKey(activity, id));
        try {
            BankImportStore store = selectedBudget(activity);
            if (alreadySaved(store, id)) {
                MerchantStore.markReviewed(activity, id);
                noteChangedPayee(activity, store, id);
            }
        } catch (Exception failure) {
            // Opening the same notification again checks the persistent marker before it offers a draft.
            BankImportStore.skipped("after save", failure);
        }
    }

    /** Bank name and the payee the person chose instead, asked about once "To review" is back in front. */
    static String[] changedPayee;

    /**
     * The person replaced the payee Plus filled in (the bank's name or its rule) with another one in the form: offer
     * to remember it, as the bank import does. Transfers and an unchanged payee ask nothing.
     */
    private static void noteChangedPayee(Activity activity, BankImportStore store, String id) throws Exception {
        MerchantNames.Seen entry = receipt(activity, id);
        if (entry == null || entry.name == null || entry.name.trim().isEmpty()) return;
        String saved = null;
        try (Cursor rows = store.db.rawQuery("SELECT p.name FROM txnTable t LEFT JOIN payeeTable p ON p._id=t.payeeId"
            + " WHERE instr(t.memo, ?) > 0 AND t.deleted=0 LIMIT 1", new String[] {marker(id)})) {
            if (rows.moveToFirst()) saved = rows.getString(0);
        }
        if (saved == null || saved.trim().isEmpty() || saved.startsWith("Transfer")) return;
        // The same plan that filled the form: a transfer rule that did not apply there keeps the bank's name.
        List<PayeeRules.Rule> rules = RuleDialog.load(activity);
        Plan plan = plan(store, entry, rules);
        if (saved.trim().equalsIgnoreCase(plan.payee == null ? "" : plan.payee.trim())) return;
        PayeeRules.Rule rule = !plan.fromRule ? null
            : PayeeRules.find(entry.name, rules, plan.account == null ? null : plan.account.guid);
        changedPayee = new String[] {entry.name, rule == null ? PayeeRules.suggest(entry.name) : rule.pattern, saved.trim()};
    }

    private static final String CONFIRMED = "org.classicbudget.patch.RECEIPT_CONFIRMED";

    private static void confirmSave(Activity activity) {
        activity.getIntent().putExtra(CONFIRMED, true);
        try {
            BankImportStore.no(activity, "b_");
        } catch (Exception failure) {
            message(activity, error(failure));
        } finally {
            activity.getIntent().removeExtra(CONFIRMED);
        }
    }

    private static boolean takeConfirmation(Activity activity) {
        Intent intent = activity.getIntent();
        boolean confirmed = intent.getBooleanExtra(CONFIRMED, false);
        intent.removeExtra(CONFIRMED);
        return confirmed;
    }

    private static BankImportStore selectedBudget(Activity activity) throws Exception {
        BankImportStore store = BankImportStore.open(activity);
        if (!store.key.equals(activity.getIntent().getStringExtra(BUDGET)) || store.budget != field(activity, "q")) {
            throw new EnableBankingCore.BankException(tr("Another budget is open now. Open the transaction again.", "Otwarty jest już inny budżet. Otwórz transakcję ponownie."));
        }
        return store;
    }

    private static MerchantNames.Seen receipt(Activity activity, String id) throws EnableBankingCore.BankException {
        for (MerchantNames.Seen entry : MerchantStore.list(activity)) {
            if (entry.id.equals(id)) return entry;
        }
        throw new EnableBankingCore.BankException(tr("This notification is no longer in “To review”.", "Nie ma już tego powiadomienia na liście „Do przejrzenia”."));
    }

    private static boolean alreadySaved(BankImportStore store, String id) {
        // Tombstones with a memo also count, so explicitly deleted expenses are not restored by mistake.
        try (Cursor rows = store.db.rawQuery("SELECT 1 FROM txnTable WHERE instr(memo, ?) > 0 OR instr(memo, ?) > 0 LIMIT 1", new String[] {marker(id), "[iko:" + id + "]"})) {
            return rows.moveToFirst();
        }
    }

    private static boolean similarTransaction(BankImportStore store, long account, long amount, String date, String payee) {
        String sql = "SELECT 1 FROM txnTable t LEFT JOIN payeeTable p ON p._id=t.payeeId"
            + " WHERE t.accountId=? AND t.amount=? AND t.deleted=0 AND t.parentId IS NULL AND (substr(t.date,1,10)=?"
            + " OR (p.name=? COLLATE NOCASE AND substr(t.date,1,10) BETWEEN date(?, '-1 day') AND date(?, '+3 days'))) LIMIT 1";
        String[] params = {Long.toString(account), Long.toString(amount), date, payee, date, date};
        try (Cursor rows = store.db.rawQuery(sql, params)) {
            return rows.moveToFirst();
        }
    }

    private static String date(Object state) throws Exception {
        return String.format(Locale.ROOT, "%04d-%02d-%02d", BankImportStore.no(state, "r"),
            BankImportStore.no(state, "l"), BankImportStore.no(state, "h"));
    }

    private static String saveKey(Activity activity, String id) {
        return activity.getIntent().getStringExtra(BUDGET) + "|" + id;
    }

    private static String marker(String id) {
        if (id == null || !id.matches("[0-9a-f]{16}")) throw new IllegalArgumentException("Invalid notification id");
        return "[alert:" + id + "]";
    }

    private static Object field(Object value, String name) throws ReflectiveOperationException {
        Field field = value.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(value);
    }

    private static void message(Activity activity, String explanation) {
        new PlusTheme.Plain(activity).setMessage(explanation).setPositiveButton("OK", null).show();
    }

    private static String error(Exception failure) {
        if (failure instanceof EnableBankingCore.BankException) return failure.getMessage();
        String refused = BankImportStore.refusal(failure);
        if (refused != null && !refused.equals(failure.getMessage())) return refused;   // the other texts of the original are English only
        return tr("Could not open or save the transaction. Check that the budget is open.", "Nie udało się otworzyć lub zapisać transakcji. Sprawdź, czy budżet jest otwarty.");
    }
}
