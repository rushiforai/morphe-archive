package org.classicbudget.patch;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Local account aliases for one sender and budget, linked to stable YNAB account GUIDs. */
final class NotificationRules {
    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
    private NotificationRules() { }

    static boolean validMask(String mask) {
        return mask != null && !mask.isEmpty() && !mask.equals("?") && mask.equals(AlertProfile.maskedAccount(mask));
    }

    private static String accountPrefix(BankImportStore store, String source) throws Exception {
        return "notification_account:" + source + ":" + EnableBankingCore.sha256Hex(store.key) + ":";
    }

    static BankImportStore.Account account(BankImportStore store, MerchantNames.Seen entry) throws Exception {
        if (entry.source.isEmpty() || (!entry.accountMask.isEmpty() && !validMask(entry.accountMask))) return null;
        String suffix = entry.accountMask.isEmpty() ? "@" : entry.accountMask;
        String guid = MerchantStore.prefs(store.context).getString(accountPrefix(store,entry.source) + suffix,"");
        return guid.isEmpty() ? null : store.account(guid);
    }

    static void editReceipt(Activity activity, MerchantNames.Seen entry) {
        try {
            edit(activity, BankImportStore.open(activity), entry.accountMask, entry, null);
        } catch (Exception failure) {
            message(activity, failure.getMessage());
        }
    }

    private static void edit(Activity activity, BankImportStore store, String mask,
                             MerchantNames.Seen entry, Runnable reopen) {
        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(20 * activity.getResources().getDisplayMetrics().density);
        form.setPadding(pad, pad / 2, pad, pad / 2);
        List<String> guids = new ArrayList<>();
        Spinner target = new Spinner(activity);
        boolean hasMask = !entry.source.isEmpty() && validMask(mask);
        if (hasMask) {
            label(form, tr("Account ", "Rachunek ") + mask + tr(" → YNAB account", " → konto YNAB"));
            String current;
            try {
                current = MerchantStore.prefs(activity).getString(accountPrefix(store,entry.source) + mask, "");
            } catch (Exception failure) {
                message(activity, failure.getMessage());
                return;
            }
            List<String> names = new ArrayList<>();
            names.add(tr("Choose each time", "Wybieraj ręcznie"));
            guids.add("");
            for (BankImportStore.Account account : store.accounts()) {
                if (account.guid == null || account.guid.isEmpty()) continue;
                names.add(account.name);
                guids.add(account.guid);
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, names);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            target.setAdapter(adapter);
            target.setSelection(Math.max(0, guids.indexOf(current)));
            target.setContentDescription("notification-rule-account");
            form.addView(target);
        } else {
            label(form, tr("You will choose the account in the transaction form.", "Konto wybierzesz w formularzu transakcji."));
        }

        Button payee = new Button(activity);
        if (entry != null) {
            label(form, tr("Name in the notification: ", "Nazwa z powiadomienia: ") + entry.name);
            PayeeRules.Rule current = PayeeRules.find(entry.name, RuleDialog.load(activity));
            payee.setText(current == null ? tr("Choose a YNAB payee…", "Wybierz płatnika YNAB…") : current.payee);
            payee.setAllCaps(false);
            payee.setContentDescription("notification-rule-payee");
            payee.setOnClickListener(v -> RuleDialog.pickPayee(activity, name -> {
                payee.setTag(name);
                payee.setText(name);
            }));
            form.addView(payee);
        }
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(form);
        String openLabel = entry != null && entry.inflow ? tr("Save and open the inflow", "Zapisz i otwórz wpływ") : tr("Save and open the expense", "Zapisz i otwórz wydatek");
        new AlertDialog.Builder(activity).setTitle(entry == null ? tr("Account from the notification", "Konto z powiadomienia") : tr("Account and payee", "Konto i płatnik"))
            .setView(scroll).setNegativeButton(tr("Cancel", "Anuluj"), null)
            .setPositiveButton(entry == null ? tr("Save", "Zapisz") : openLabel, (dialog, button) -> {
                try {
                    String guid = hasMask ? guids.get(target.getSelectedItemPosition()) : "";
                    save(activity, store, mask, guid, entry, (String) payee.getTag());
                    if (entry != null) NotificationEntry.show(activity, entry);
                    else if (reopen != null) reopen.run();
                } catch (Exception failure) {
                    message(activity, failure.getMessage());
                }
            }).show();
    }

    private static void save(Activity activity, BankImportStore original, String mask, String guid,
                             MerchantNames.Seen entry, String payee) throws Exception {
        BankImportStore store = BankImportStore.open(activity);
        if (original.budget != store.budget || !original.key.equals(store.key)) {
            throw new EnableBankingCore.BankException(tr("Open the assignments again in the current budget.", "Otwórz ponownie przypisania w bieżącym budżecie."));
        }
        if (!guid.isEmpty() && store.account(guid) == null) {
            throw new EnableBankingCore.BankException(tr("The chosen account is no longer available. Choose another one.", "Wybrane konto jest już niedostępne. Wybierz inne konto."));
        }
        if (entry != null && payee != null) {
            String problem = RuleDialog.problem(entry.name, entry.name, payee);
            if (problem != null) throw new EnableBankingCore.BankException(problem);
        }
        if (!entry.source.isEmpty() && validMask(mask)) {
            String key = accountPrefix(store,entry.source) + mask;
            SharedPreferences.Editor change = MerchantStore.prefs(activity).edit();
            if (guid.isEmpty()) change.remove(key);
            else change.putString(key, guid);
            if (!change.commit()) throw new EnableBankingCore.BankException(tr("Could not save the account assignment.", "Nie udało się zapisać przypisania konta."));
        }
        if (entry != null && payee != null && !RuleDialog.save(activity,
            PayeeRules.put(RuleDialog.load(activity), entry.name, payee))) {
            throw new EnableBankingCore.BankException(tr("Could not save the payee rule.", "Nie udało się zapisać reguły płatnika."));
        }
    }

    private static void label(LinearLayout form, String text) {
        TextView view = new TextView(form.getContext());
        view.setText(text);
        int space = Math.round(8 * view.getResources().getDisplayMetrics().density);
        view.setPadding(0, space, 0, space);
        form.addView(view);
    }

    private static void message(Activity activity, String detail) {
        new AlertDialog.Builder(activity).setMessage(detail == null ? tr("Could not open the assignments.", "Nie udało się otworzyć przypisań.") : detail)
            .setPositiveButton("OK", null).show();
    }
}
