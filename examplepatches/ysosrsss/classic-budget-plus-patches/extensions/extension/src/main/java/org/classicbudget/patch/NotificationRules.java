package org.classicbudget.patch;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Local account aliases for one sender and budget, linked to stable YNAB account GUIDs. */
final class NotificationRules {
    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
    private NotificationRules() { }

    private interface Attempt { boolean succeeds(); }

    static boolean validMask(String mask) {
        return mask != null && !mask.isEmpty() && !mask.equals("?") && mask.equals(AlertProfile.maskedAccount(mask));
    }

    private static String accountPrefix(BankImportStore store, String source) throws Exception {
        return "notification_account:" + source + ":" + EnableBankingCore.sha256Hex(store.key) + ":";
    }

    /** The notification's account in the keys of the assignments: its ending, "@" without a number, null when it cannot be assigned. */
    private static String ending(MerchantNames.Seen entry) {
        if (entry.source.isEmpty()) return null;
        if (entry.accountMask.isEmpty()) return "@";
        return validMask(entry.accountMask) ? entry.accountMask : null;
    }

    static BankImportStore.Account account(BankImportStore store, MerchantNames.Seen entry) throws Exception {
        String ending = ending(entry);
        if (ending == null) return null;
        String guid = MerchantStore.prefs(store.context).getString(accountPrefix(store, entry.source) + ending, "");
        return guid.isEmpty() ? null : store.account(guid);
    }

    /**
     * "Account and payee…": which YNAB account the notification's bank account is and which payee its name becomes, for
     * this entry and the next ones. [saved] runs when it was only remembered, without opening the form.
     */
    static void editReceipt(Activity activity, MerchantNames.Seen entry, Runnable saved) {
        try {
            edit(activity, BankImportStore.open(activity), entry, saved);
        } catch (Exception failure) {
            message(activity, failure.getMessage());
        }
    }

    private static void edit(Activity activity, BankImportStore store, MerchantNames.Seen entry, Runnable saved) throws Exception {
        String ending = ending(entry);
        PayeeRules.Rule current = PayeeRules.find(entry.name, RuleDialog.load(activity));
        LinearLayout body = PlusUi.dialogBody(activity);

        String[] account = {""};
        if (ending != null) {
            List<String> guids = new ArrayList<>();
            List<String> names = new ArrayList<>();
            guids.add("");
            names.add(tr("Choose each time", "Wybieraj ręcznie"));
            for (BankImportStore.Account a : store.accounts()) {
                if (a.guid == null || a.guid.isEmpty()) continue;
                guids.add(a.guid);
                names.add(a.name);
            }
            int chosen = Math.max(0, guids.indexOf(MerchantStore.prefs(activity).getString(accountPrefix(store, entry.source) + ending, "")));
            account[0] = guids.get(chosen);
            TextView[] shown = new TextView[1];
            String label = entry.accountMask.isEmpty() ? tr("Notifications without an account number are for", "Powiadomienia bez numeru rachunku dotyczą konta")
                : tr("Bank account ", "Rachunek ") + ending + tr(" is the account", " to konto");
            shown[0] = PlusUi.choiceField(body, label, names.get(chosen), () ->
                new PlusTheme.Plain(activity).setTitle(tr("YNAB account", "Konto YNAB"))
                    .setSingleChoiceItems(names.toArray(new String[0]), guids.indexOf(account[0]), (d, which) -> {
                        account[0] = guids.get(which);
                        shown[0].setText(names.get(which));
                        d.dismiss();
                    }).setNegativeButton(tr("Cancel", "Anuluj"), null).show());
        } else {
            TextView later = new TextView(activity);
            later.setText(tr("You will choose the account in the transaction form.", "Konto wybierzesz w formularzu transakcji."));
            later.setTextColor(PlusUi.secondary(activity));
            body.addView(later);
        }

        String[] payee = {null};
        TextView[] shownPayee = new TextView[1];
        // Asked for only once there is a payee to use: the rule matches every name containing this text ("Biedronka"
        // for "Biedronka 11" and "Biedronka 12"), as in the bank import, so one rule covers all shops of a chain.
        LinearLayout containing = new LinearLayout(activity);
        containing.setOrientation(LinearLayout.VERTICAL);
        TextView[] next = new TextView[1];
        shownPayee[0] = PlusUi.choiceField(body, tr("Replace “", "„") + entry.name + tr("” with", "” zamieniaj na"),
            current == null ? tr("Choose a payee…", "Wybierz płatnika…") : current.payee, () -> RuleDialog.pickPayee(activity, name -> {
                payee[0] = name;
                shownPayee[0].setText(name);
                containing.setVisibility(View.VISIBLE);
                RuleDialog.chain(activity, next[0], name);
            }, true));
        body.addView(containing);
        containing.setVisibility(current == null ? View.GONE : View.VISIBLE);
        EditText pattern = PlusUi.textField(containing, tr("and every name containing", "oraz każdą nazwę, która zawiera"),
            current != null ? current.pattern : PayeeRules.suggest(entry.name));
        next[0] = RuleDialog.chain(activity, body);
        RuleDialog.chain(activity, next[0], current == null ? null : current.payee);

        AlertDialog[] self = new AlertDialog[1];
        // False keeps the window open, with the reason shown.
        Attempt remember = () -> {
            try {
                String text = pattern.getText().toString().trim();
                // A changed text alone also saves: same payee, new text (the old, longer text would still win).
                boolean newText = current != null && !PayeeRules.normalize(text).equals(PayeeRules.normalize(current.pattern));
                String chosen = payee[0] == null && newText ? current.payee : payee[0];
                save(activity, store, account[0], entry, chosen, text, newText ? current.pattern : null);
                self[0].dismiss();
                return true;
            } catch (Exception failure) {
                message(activity, failure.getMessage());
                return false;
            }
        };
        LinearLayout.LayoutParams main = PlusUi.buttonParams(activity);
        main.topMargin = PlusUi.dp(activity, 16);
        body.addView(PlusUi.button(activity, entry.inflow ? tr("Remember and add the inflow…", "Zapamiętaj i dodaj wpływ…")
            : tr("Remember and add the expense…", "Zapamiętaj i dodaj wydatek…"), true, () -> {
                if (remember.succeeds()) NotificationEntry.show(activity, entry);
            }), main);
        body.addView(PlusUi.textAction(activity, tr("Only remember", "Tylko zapamiętaj"), () -> {
            if (remember.succeeds()) saved.run();
        }), new LinearLayout.LayoutParams(-1, -2));
        self[0] = PlusUi.dialog(activity, tr("Account and payee", "Konto i płatnik"),
            tr("Also remembered for the next notifications.", "Zapamięta się też dla następnych powiadomień."), body);
    }

    private static void save(Activity activity, BankImportStore original, String guid,
                             MerchantNames.Seen entry, String payee, String pattern, String replaced) throws Exception {
        BankImportStore store = BankImportStore.open(activity);
        if (original.budget != store.budget || !original.key.equals(store.key)) {
            throw new EnableBankingCore.BankException(tr("Open the assignments again in the current budget.", "Otwórz ponownie przypisania w bieżącym budżecie."));
        }
        if (!guid.isEmpty() && store.account(guid) == null) {
            throw new EnableBankingCore.BankException(tr("The chosen account is no longer available. Choose another one.", "Wybrane konto jest już niedostępne. Wybierz inne konto."));
        }
        if (entry != null && payee != null) {
            String problem = RuleDialog.problem(entry.name, pattern, payee);
            if (problem == null) problem = RuleDialog.transferProblem(activity, payee);
            if (problem != null) throw new EnableBankingCore.BankException(problem);
        }
        String ending = ending(entry);
        if (ending != null) {
            String key = accountPrefix(store, entry.source) + ending;
            SharedPreferences.Editor change = MerchantStore.prefs(activity).edit();
            if (guid.isEmpty()) change.remove(key);
            else change.putString(key, guid);
            if (!change.commit()) throw new EnableBankingCore.BankException(tr("Could not save the account assignment.", "Nie udało się zapisać przypisania konta."));
        }
        List<PayeeRules.Rule> rules = RuleDialog.load(activity);
        if (replaced != null) rules = PayeeRules.remove(rules, replaced);
        if (entry != null && payee != null && !RuleDialog.save(activity, PayeeRules.put(rules, pattern, payee))) {
            throw new EnableBankingCore.BankException(tr("Could not save the payee rule.", "Nie udało się zapisać reguły płatnika."));
        }
    }

    private static void message(Activity activity, String detail) {
        new PlusTheme.Plain(activity).setMessage(detail == null ? tr("Could not open the assignments.", "Nie udało się otworzyć przypisań.") : detail)
            .setPositiveButton("OK", null).show();
    }
}
