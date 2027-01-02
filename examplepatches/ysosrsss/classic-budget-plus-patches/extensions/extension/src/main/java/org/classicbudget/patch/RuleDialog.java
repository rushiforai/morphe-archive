package org.classicbudget.patch;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Shared UI for the local "shop/bank name → my payee" rules (PayeeRules), used by the import and the notification screen. */
final class RuleDialog {
    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
    private RuleDialog() {
    }

    interface Picked {
        void name(String payee);
    }

    static List<PayeeRules.Rule> load(Context context) {
        return PayeeRules.decode(EnableBankingStore.prefs(context).getString("payee_rules", ""));
    }

    static boolean save(Context context, List<PayeeRules.Rule> rules) {
        return EnableBankingStore.prefs(context).edit().putString("payee_rules", PayeeRules.encode(rules)).commit();
    }

    /** Payees of the open budget with a filter; picking an existing name avoids creating a misspelt new payee. */
    static void pickPayee(final Activity activity, final Picked done) {
        pickPayee(activity, done, false);
    }

    /** [transfers]: "Transfer to an account…" comes first and answers with "Transfer : <account>". */
    static void pickPayee(final Activity activity, final Picked done, boolean transfers) {
        final List<String> all;
        try {
            all = BankImportStore.open(activity).payees();
        } catch (Exception closed) {
            Toast.makeText(activity, tr("Open the budget (budget screen) to choose a payee from the list. You can also type a name.", "Otwórz budżet (ekran budżetu), aby wybrać płatnika z listy. Możesz też wpisać nazwę."), Toast.LENGTH_LONG).show();
            return;
        }
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        final EditText filter = new EditText(activity);
        filter.setHint(tr("Search payees", "Szukaj płatnika"));
        filter.setSingleLine(true);
        LinearLayout.LayoutParams around = new LinearLayout.LayoutParams(-1, -2);
        around.leftMargin = PlusUi.dp(activity, 12);
        around.rightMargin = PlusUi.dp(activity, 12);
        box.addView(filter, around);
        final List<String> shown = new ArrayList<>(all);
        final ArrayAdapter<String> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_list_item_1, shown);
        ListView list = new ListView(activity);
        final AlertDialog[] self = new AlertDialog[1];
        if (transfers) {
            TextView transfer = new TextView(activity);
            transfer.setText(tr("Transfer to an account…", "Transfer na konto…"));
            transfer.setTextSize(16);
            transfer.setTextColor(AddonTheme.actionColor(activity));
            transfer.setPadding(PlusUi.dp(activity, 16), PlusUi.dp(activity, 14), PlusUi.dp(activity, 16), PlusUi.dp(activity, 14));
            transfer.setOnClickListener(v -> {
                self[0].dismiss();
                pickAccount(activity, name -> done.name(PayeeRules.TRANSFER + name));
            });
            box.addView(transfer);
        }
        list.setAdapter(adapter);
        box.addView(list, PlusUi.shrinking(PlusUi.dp(activity, 360)));
        final AlertDialog dialog = new PlusTheme.Plain(activity).setTitle(tr("Payee in the budget", "Płatnik w budżecie")).setView(box)
            .setNegativeButton(tr("Cancel", "Anuluj"), null).create();
        self[0] = dialog;
        filter.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            public void afterTextChanged(Editable s) {
                String needle = PayeeRules.normalize(s.toString());
                shown.clear();
                for (String name : all) if (PayeeRules.normalize(name).contains(needle)) shown.add(name);
                adapter.notifyDataSetChanged();
            }
        });
        list.setOnItemClickListener((parent, view, position, id) -> {
            done.name(shown.get(position));
            dialog.dismiss();
        });
        dialog.show();
    }

    /** Create or change the rule for one shop/bank name; after() runs when a rule was saved. */
    static void edit(final Activity activity, final String source, String payee, final Runnable after) {
        dialog(activity, source, source, payee, tr("Bank name → payee", "Nazwa z banku → płatnik"), after, null);
    }

    /**
     * Right after a notification rule is learned: which budget payee this name should become. The pattern is
     * suggested without company form, address and store numbers. "Skip" and Back continue with next as well.
     */
    static void offer(final Activity activity, final String source, final Runnable next) {
        dialog(activity, source, PayeeRules.suggest(source), "", tr("Payee in YNAB for this name?", "Płatnik w YNAB dla tej nazwy?"), next, next);
    }

    /**
     * After an entry was saved in the form with another payee than Plus filled in: use it for this name from now on?
     * The payee was just chosen there, so only the text to look for can be changed here; [saved] gets that text.
     */
    static void rememberChosen(final Activity activity, final String source, String suggested, String payee, Picked saved) {
        LinearLayout body = PlusUi.dialogBody(activity);
        TextView change = new TextView(activity);
        change.setText(source + "\n→ " + payee);
        change.setTextSize(15);
        change.setTextColor(AddonTheme.titleColor(activity));
        body.addView(change);
        final EditText pattern = PlusUi.textField(body, tr("when the bank name contains", "gdy nazwa z banku zawiera"), suggested);
        LinearLayout buttons = new LinearLayout(activity);
        body.addView(buttons);
        final AlertDialog[] self = new AlertDialog[1];
        LinearLayout.LayoutParams left = new LinearLayout.LayoutParams(0, PlusUi.dp(activity, 48), 1);
        left.topMargin = PlusUi.dp(activity, 16);
        left.rightMargin = PlusUi.dp(activity, 8);
        buttons.addView(PlusUi.button(activity, tr("Not now", "Nie teraz"), false, () -> self[0].dismiss()), left);
        LinearLayout.LayoutParams right = new LinearLayout.LayoutParams(0, PlusUi.dp(activity, 48), 1);
        right.topMargin = PlusUi.dp(activity, 16);
        buttons.addView(PlusUi.button(activity, tr("Always", "Zawsze"), true, () -> {
            String text = pattern.getText().toString().trim();
            String problem = problem(source, text, payee);
            if (problem == null && !save(activity, PayeeRules.put(load(activity), text, payee))) {
                problem = tr("Could not save the rule.", "Nie udało się zapisać reguły.");
            }
            if (problem != null) {
                Toast.makeText(activity, problem, Toast.LENGTH_LONG).show();
                return;
            }
            self[0].dismiss();
            Toast.makeText(activity, tr("Saved: ", "Zapamiętano: ") + text + " → " + payee, Toast.LENGTH_SHORT).show();
            saved.name(text);
        }), right);
        self[0] = PlusUi.dialog(activity, tr("Always replace this name?", "Zawsze zamieniać tę nazwę?"), null, body);
    }

    private static void dialog(final Activity activity, final String source, String suggested, String payee, String title,
                               final Runnable after, final Runnable skip) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, 0);
        TextView info = new TextView(activity);
        info.setText(tr("Name from the bank or notification:\n", "Nazwa z banku lub powiadomienia:\n") + source + tr("\n\nRemember for every name containing (you can shorten it, e.g. drop the store number):", "\n\nZapamiętaj dla każdej nazwy zawierającej (możesz skrócić, np. bez numeru sklepu):"));
        box.addView(info);
        final EditText pattern = new EditText(activity);
        pattern.setText(suggested);
        pattern.setSingleLine(true);
        box.addView(pattern);
        final EditText target = new EditText(activity);
        target.setHint(tr("YNAB payee", "Płatnik YNAB"));
        target.setText(payee == null ? "" : payee);
        target.setSingleLine(true);
        box.addView(target);
        Button pick = PlusUi.style(new Button(activity), false);
        pick.setAllCaps(false);
        pick.setText(tr("Choose from the budget payees…", "Wybierz z płatników w budżecie…"));
        pick.setOnClickListener(v -> pickPayee(activity, target::setText));
        box.addView(pick);
        Button transfer = PlusUi.style(new Button(activity), false);
        transfer.setAllCaps(false);
        transfer.setText(tr("Transfer to an account…", "Transfer na konto…"));
        transfer.setOnClickListener(v -> pickAccount(activity, name -> target.setText(PayeeRules.TRANSFER + name)));
        box.addView(transfer);
        final TextView next = chain(activity, box);
        chain(activity, next, target.getText().toString());
        target.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            public void afterTextChanged(Editable s) {
                chain(activity, next, s.toString());
            }
        });
        ScrollView scroll = new ScrollView(activity); // the keyboard leaves little room for all of it
        scroll.addView(box);
        AlertDialog.Builder builder = new PlusTheme.Plain(activity).setTitle(title).setView(scroll)
            .setPositiveButton(tr("Save", "Zapisz"), null);
        if (skip == null) builder.setNegativeButton(tr("Cancel", "Anuluj"), null);
        else builder.setNegativeButton(tr("Skip", "Pomiń"), (d, w) -> skip.run()).setOnCancelListener(d -> skip.run());
        final AlertDialog dialog = builder.show();
        // Closes only after saving: a text that is too short can be corrected without typing everything again.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String text = pattern.getText().toString().trim();
            String name = target.getText().toString().trim();
            String problem = problem(source, text, name);
            if (problem == null) problem = transferProblem(activity, name);
            if (problem == null && !save(activity, PayeeRules.put(load(activity), text, name))) problem = tr("Could not save the rule.", "Nie udało się zapisać reguły.");
            if (problem != null) {
                Toast.makeText(activity, problem, Toast.LENGTH_LONG).show();
                return;
            }
            Toast.makeText(activity, tr("Saved: ", "Zapamiętano: ") + text + " → " + name, Toast.LENGTH_SHORT).show();
            dialog.dismiss();
            if (after != null) after.run();
        });
    }

    /**
     * The line under a bank-name rule that shows the next step: the payee's own rule (category, account) from the
     * transaction form, so the two kinds of rules are seen working together. Hidden while no payee is chosen.
     */
    static TextView chain(Activity activity, LinearLayout box) {
        TextView view = new TextView(activity);
        PlusUi.id(view, "rule-chain");
        int space = (int) (6 * activity.getResources().getDisplayMetrics().density);
        view.setPadding(0, space, 0, space);
        view.setVisibility(android.view.View.GONE);
        box.addView(view);
        return view;
    }

    static void chain(Activity activity, TextView view, String payee) {
        String text = chainText(activity, payee);
        view.setText(text == null ? "" : text);
        view.setVisibility(text == null ? android.view.View.GONE : android.view.View.VISIBLE);
    }

    private static String chainText(Activity activity, String payee) {
        if (payee == null || payee.trim().isEmpty()) return null;
        String account = PayeeRules.transferAccount(payee);
        if (account != null) return tr("Saved as a transfer to “", "Zapis jako transfer na konto „") + account + "”.";
        String[] rule;
        try {
            rule = BankImportStore.open(activity).payeeRule(payee.trim());
        } catch (Exception closed) {
            return null;
        }
        if (rule == null) return tr("“", "„") + payee.trim() + tr("” has no payee rule: the category comes from the last transaction with this payee.",
            "” nie ma reguły płatnika: kategoria z ostatniej transakcji z tym płatnikiem.");
        StringBuilder out = new StringBuilder(tr("Then the payee rule fills in: ", "Dalej reguła płatnika wpisze: "));
        if (rule[0] != null) out.append(tr("category ", "kategoria ")).append(rule[0]);
        if (rule[1] != null) out.append(rule[0] != null ? " · " : "").append(tr("account ", "konto ")).append(rule[1]);
        return out.toString();
    }

    /** Accounts of the open budget: a rule "Transfer : <account>" turns the entry into a transfer to it. */
    static void pickAccount(final Activity activity, final Picked done) {
        final List<String> names = new ArrayList<>();
        try {
            for (BankImportStore.Account a : BankImportStore.open(activity).accounts()) names.add(a.name);
        } catch (Exception closed) {
            Toast.makeText(activity, tr("Open the budget (budget screen) to choose an account.", "Otwórz budżet (ekran budżetu), aby wybrać konto."), Toast.LENGTH_LONG).show();
            return;
        }
        new PlusTheme.Plain(activity).setTitle(tr("Transfer to the account", "Transfer na konto"))
            .setItems(names.toArray(new String[0]), (d, which) -> done.name(names.get(which)))
            .setNegativeButton(tr("Cancel", "Anuluj"), null).show();
    }

    /** A transfer rule must name an account of the budget; a typo would otherwise create a payee called "Transfer : …". */
    static String transferProblem(Activity activity, String payee) {
        String account = PayeeRules.transferAccount(payee);
        if (account == null) return null;
        try {
            if (BankImportStore.open(activity).accountNamed(account) != null) return null;
        } catch (Exception closed) {
            return tr("Open the budget (budget screen) to save a transfer rule.", "Otwórz budżet (ekran budżetu), aby zapisać regułę transferu.");
        }
        return tr("Rule not saved: there is no account “", "Reguła niezapisana: nie ma konta „") + account + tr("” in the budget.", "” w budżecie.");
    }

    /** Null when the rule may be saved; otherwise the reason shown to the person. */
    static String problem(String source, String pattern, String payee) {
        if (!PayeeRules.valid(pattern, payee)) {
            return tr("Rule not saved: the text needs at least ", "Reguła niezapisana: tekst musi mieć co najmniej ") + PayeeRules.MIN_PATTERN + tr(" characters and the payee cannot be empty.", " znaki, płatnik nie może być pusty.");
        }
        if (PayeeRules.find(source, Collections.singletonList(new PayeeRules.Rule(pattern, payee))) == null) {
            return tr("Rule not saved: “", "Reguła niezapisana: „") + pattern + tr("” is not in the name “", "” nie występuje w nazwie „") + source + tr("”.", "”.");
        }
        return null;
    }

    /** Another payee for one rule. */
    static void changePayee(final Activity activity, final PayeeRules.Rule r, final Runnable after) {
        pickPayee(activity, name -> {
            if (name == null || name.trim().isEmpty() || name.equals(r.payee)) return;
            if (!save(activity, PayeeRules.put(load(activity), r.pattern, name))) {
                Toast.makeText(activity, tr("Could not save the rule.", "Nie udało się zapisać reguły."), Toast.LENGTH_LONG).show();
                return;
            }
            Toast.makeText(activity, tr("Saved: ", "Zapamiętano: ") + r.pattern + " → " + name, Toast.LENGTH_SHORT).show();
            if (after != null) after.run();
        });
    }

    /** All rules of this phone; touching one offers to change its payee or delete it. */
    static void manage(final Activity activity, final Runnable after) {
        final List<PayeeRules.Rule> rules = load(activity);
        if (rules.isEmpty()) {
            Toast.makeText(activity, tr("No rules.", "Brak reguł."), Toast.LENGTH_SHORT).show();
            return;
        }
        String[] items = new String[rules.size()];
        for (int i = 0; i < rules.size(); i++) items[i] = AlertMappings.describe(rules.get(i));
        new PlusTheme.Plain(activity).setTitle(tr("Bank names (tap to change or remove)", "Nazwy z banku (dotknij, aby zmienić lub usunąć)"))
            .setItems(items, (d, which) -> actions(activity, rules.get(which), after))
            .setNegativeButton(tr("Close", "Zamknij"), null).show();
    }

    /** One rule: change its payee or remove it. */
    static void actions(final Activity activity, final PayeeRules.Rule r, final Runnable after) {
        String message = tr("Remove the rule “", "Usunąć regułę „") + r.pattern + " → " + r.payee
            + tr("”? Saved transactions will not change.", "”? Zapisane transakcje się nie zmienią.");
        new PlusTheme.Plain(activity).setMessage(message)
            .setPositiveButton(tr("Remove", "Usuń"), (x, y) -> {
                save(activity, PayeeRules.remove(load(activity), r.pattern));
                if (after != null) after.run();
            }).setNeutralButton(tr("Change payee…", "Zmień płatnika…"), (x, y) -> changePayee(activity, r, after))
            .setNegativeButton(tr("Cancel", "Anuluj"), null).show();
    }
}
