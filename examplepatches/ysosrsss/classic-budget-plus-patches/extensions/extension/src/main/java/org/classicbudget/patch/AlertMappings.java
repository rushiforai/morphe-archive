package org.classicbudget.patch;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.widget.EditText;
import android.widget.LinearLayout;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import org.json.JSONArray;
import org.json.JSONObject;
import static org.classicbudget.patch.PlusLang.tr;

/** Shows the same GUID mappings and longest-substring payee rules that the bank importer uses. */
final class AlertMappings {
    private final AlertProfilesActivity a;
    private final SharedPreferences bank, notifications;
    private final String budget;
    private final List<String> guids = new ArrayList<>(), names = new ArrayList<>();
    private final List<String> payees = new ArrayList<>();
    private AlertMappings(AlertProfilesActivity activity) {
        a = activity;
        bank = a.getSharedPreferences("cb-enable-banking",0);
        notifications = a.getSharedPreferences("cb-merchant-names",0);
        String selected = a.getSharedPreferences(a.getPackageName() + "_preferences",0).getString("lastBudget","");
        budget = selected.contains("#") && Arrays.asList(a.databaseList()).contains(selected) ? selected : "";
        if (budget.isEmpty()) return;
        File file = a.getDatabasePath(budget);
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getPath(),null,SQLiteDatabase.OPEN_READONLY);
             Cursor accounts = db.rawQuery("SELECT guid,name FROM accountTable WHERE deleted=0 AND hidden=0 ORDER BY sequence,name",null);
             Cursor people = db.rawQuery("SELECT DISTINCT name FROM payeeTable WHERE deleted=0 AND COALESCE(active,1)!=0"
                 + " AND name IS NOT NULL AND name!='' AND name NOT LIKE 'Transfer : %' ORDER BY name COLLATE NOCASE",null)) {
            while (accounts.moveToNext()) {
                guids.add(accounts.getString(0));
                names.add(accounts.getString(1));
            }
            while (people.moveToNext()) payees.add(people.getString(0));
        }
    }

    static void show(AlertProfilesActivity a) {
        try {
            AlertMappings m = new AlertMappings(a);
            m.render();
        } catch (Exception e) { a.problem(e); }
    }

    private void render() throws Exception {
        // One place for every rule about payees and accounts (12.12: five windows and two menu paths before).
        // Order: what works without a bank first, then what the notifications and Enable Banking add.
        a.page(tr("Payees and accounts","Płatnicy i konta"));
        payeeRules();
        a.list.addView(PlusUi.groupLabel(a, tr("Bank names → YNAB payee or transfer","Nazwy z banku → płatnik YNAB lub transfer")));
        LinearLayout card = PlusUi.card(a);
        undoRow(card);
        JSONArray list = new JSONArray(bank.getString("payee_rules","[]"));
        for (int i = 0; i < list.length(); i++) {
            JSONObject rule = list.getJSONObject(i);
            String src = rule.getString("pattern"), dest = rule.getString("payee"), only = rule.optString("account","");
            boolean transfer = PayeeRules.transferAccount(dest) != null;
            int scope = guids.indexOf(only);
            String where = only.isEmpty() ? "" : tr(" · only from ", " · tylko z ") + (scope < 0 ? "?" : names.get(scope));
            PlusUi.row(card, src, "→ " + (transfer ? PayeeRules.transferAccount(dest) : dest) + where,
                transfer ? tr("Transfer","Transfer") : null, PlusUi.PILL_OK, "mapping-rule " + src, () -> edit(src,dest,only,true));
        }
        PlusUi.row(card, tr("Add a bank name…","Dodaj nazwę z banku…"), null, null, 0, "mapping-add-rule", () -> edit("","","",false));
        for (String pkg : a.packages()) {
            AlertProfileListener.Sample s = AlertProfileListener.sample(pkg);
            if (s != null && s.hit != null) PlusUi.row(card, s.hit.payee, tr("Last notification · ","Ostatnie powiadomienie · ") + profileName(pkg),
                null, 0, "mapping-from-sample " + pkg, () -> edit(s.hit.payee,"","",false));
        }
        a.list.addView(card, PlusUi.cardParams(a));
        a.list.addView(PlusUi.small(a, tr("The longest matching name fragment wins. Two different names can point to the same payee. "
            + "“Transfer to an account…” turns a notification into a transfer (e.g. a top-up of another account).",
            "Wygrywa najdłuższy pasujący fragment nazwy. Dwie różne nazwy mogą wskazywać tego samego płatnika. "
            + "„Transfer na konto…” zamienia powiadomienie w transfer (np. doładowanie innego konta).")));
        transferRules();
        bankAccounts();
    }

    /** The form's own rules (payee → category and account): independent of banks, managed in their own screen. */
    private void payeeRules() {
        a.list.addView(PlusUi.groupLabel(a, tr("Payee rules","Reguły płatników")));
        LinearLayout card = PlusUi.card(a);
        PlusUi.row(card, tr("Payee rules","Reguły płatników"),
            tr("Payee → category and account in the transaction form. Works without a bank.","Płatnik → kategoria i konto w formularzu transakcji. Działa bez banku."),
            null, 0, "mapping-payee-rules", () -> a.startActivity(new android.content.Intent(a, PayeeRulesActivity.class)));
        a.list.addView(card, PlusUi.cardParams(a));
    }

    /** "Always a transfer" rules from Enable Banking: shown here too, tap one to remove it. */
    private void transferRules() {
        final List<TransferRules.Rule> rules = TransferRules.load(a);
        if (rules.isEmpty()) return;
        a.list.addView(PlusUi.groupLabel(a, tr("Transfer rules","Reguły transferów")));
        LinearLayout card = PlusUi.card(a);
        for (final TransferRules.Rule r : rules) {
            int own = guids.indexOf(r.account), peer = guids.indexOf(r.peer);
            String ownName = own < 0 ? "?" : names.get(own), peerName = peer < 0 ? "?" : names.get(peer);
            final String direction = r.sign > 0 ? peerName + " → " + ownName : ownName + " → " + peerName;
            PlusUi.row(card, tr("“", "„") + r.pattern + "”", tr("Transfer ","Transfer ") + direction, null, 0, "mapping-transfer-rule " + r.pattern, () ->
                new PlusTheme.Plain(a).setMessage(tr("Remove the rule “","Usunąć regułę „") + r.pattern + "” · " + direction + "?")
                    .setNegativeButton(tr("Cancel","Anuluj"),null)
                    .setPositiveButton(tr("Remove","Usuń"),(d,w) -> {
                        TransferRules.save(a, TransferRules.remove(rules, r));
                        show(a);
                    }).show());
        }
        a.list.addView(card, PlusUi.cardParams(a));
        a.list.addView(PlusUi.small(a, tr("On the account where you made this rule, a bank line that contains this text becomes a transfer between these two accounts (Enable Banking).",
            "Na koncie, na którym powstała ta reguła, linia z banku zawierająca ten tekst staje się transferem między tymi kontami (Enable Banking).")));
    }

    private String profileName(String pkg) {
        try { return a.profile(pkg).name; } catch (Exception e) { return pkg; }
    }

    static String describe(PayeeRules.Rule r) {
        return tr("Name contains “", "Nazwa zawiera „") + r.pattern + "” → " + r.payee;
    }

    private static String hash(String text) throws Exception {
        StringBuilder out = new StringBuilder();
        for (byte b : MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8))) out.append(String.format(Locale.ROOT,"%02x",b & 255));
        return out.toString();
    }

    static String preview(AlertProfilesActivity activity, String pkg, AlertProfile.Hit hit) {
        try {
            AlertMappings m = new AlertMappings(activity);
            String account = "";
            if (!m.budget.isEmpty() && !"?".equals(hit.account)) {
                String key = "notification_account:" + pkg + ":" + hash(m.budget) + ":" + (hit.account.isEmpty() ? "@" : hit.account);
                int idx = m.guids.indexOf(m.notifications.getString(key,""));
                if (idx >= 0) account = m.names.get(idx);
            }
            // Same matching as Add expense.
            PayeeRules.Rule rule = PayeeRules.find(hit.payee, RuleDialog.load(activity));
            String payee = rule == null ? hit.payee : rule.payee;
            return "\n\nYNAB · " + payee + "\n" + tr("Account","Konto") + " · "
                + (account.isEmpty() ? tr("Choose each time","Wybieraj ręcznie") : account);
        } catch (Exception unavailable) {
            return "\n" + tr("Budget mappings unavailable","Przypisania budżetu niedostępne");
        }
    }

    /** One place where a bank account number leads: a notification mask or an Enable Banking account. */
    private static final class Slot {
        final SharedPreferences prefs;
        final String key;
        final boolean notification;
        Slot(SharedPreferences prefs, String key, boolean notification) {
            this.prefs = prefs;
            this.key = key;
            this.notification = notification;
        }
    }

    /** One bank: its account numbers (merged when notification and Enable Banking point to the same account). */
    private static final class Bank {
        final String title;
        final java.util.LinkedHashMap<String, List<Slot>> numbers = new java.util.LinkedHashMap<>();
        final List<String> packages = new ArrayList<>();
        Bank(String title) { this.title = title; }
    }

    /** "64..2506", "****2506" and an IBAN all end in the same four digits: the number people recognise. */
    static String tail(String number) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{4})\\s*$").matcher(number == null ? "" : number);
        return m.find() ? "…" + m.group(1) : number;
    }

    /**
     * One card per bank (12.12: the same account appeared in two sections and twice per bank): each row is a bank
     * account number → YNAB account, for notifications and Enable Banking together, then "Add account number…".
     */
    private void bankAccounts() throws Exception {
        if (budget.isEmpty()) {
            a.list.addView(PlusUi.groupLabel(a, tr("Bank accounts → YNAB account","Rachunki banku → konto YNAB")));
            LinearLayout card = PlusUi.card(a);
            PlusUi.row(card, tr("Open a budget to assign accounts.","Otwórz budżet, aby przypisać konta."), null, null, 0, null, null);
            a.list.addView(card, PlusUi.cardParams(a));
            return;
        }
        java.util.LinkedHashMap<String, Bank> banks = new java.util.LinkedHashMap<>();
        for (String pkg : a.packages()) {
            String name = profileName(pkg), title = name.contains(" · ") ? name.substring(0, name.indexOf(" · ")).trim() : name;
            Bank bank = banks.get(normalized(title));
            if (bank == null) banks.put(normalized(title), bank = new Bank(title));
            bank.packages.add(pkg);
            String prefix = "notification_account:" + pkg + ":" + hash(budget) + ":";
            TreeSet<String> masks = new TreeSet<>();
            for (String key : notifications.getAll().keySet()) if (key.startsWith(prefix) && !key.equals(prefix + "@")) masks.add(key.substring(prefix.length()));
            AlertProfileListener.Sample sample = AlertProfileListener.sample(pkg);
            if (sample != null && sample.hit != null && NotificationRules.validMask(sample.hit.account)) masks.add(sample.hit.account);
            for (String mask : masks) add(bank, tail(mask), new Slot(notifications, prefix + mask, true));
            add(bank, tr("No number in the notification","Bez numeru w powiadomieniu"), new Slot(notifications, prefix + "@", true));
        }
        JSONObject connections = new JSONObject(bank.getString("connections","{}"));
        for (Iterator<String> it = connections.keys(); it.hasNext();) {
            String name = it.next();
            JSONArray accounts = connections.getJSONObject(name).optJSONArray("accounts");
            if (accounts == null) continue;
            Bank target = null;
            for (Bank b : banks.values()) {
                String x = normalized(b.title), y = normalized(name);
                if (x.startsWith(y) || y.startsWith(x)) target = b;
            }
            if (target == null) banks.put(normalized(name), target = new Bank(name));
            for (int i = 0; i < accounts.length(); i++) {
                JSONObject acc = accounts.getJSONObject(i);
                String id = acc.optString("identification_hash","");
                if (id.isEmpty()) continue;
                JSONObject ident = acc.optJSONObject("account_id");
                String iban = ident == null ? "" : ident.optString("iban","");
                String number = iban.length() > 4 ? tail(iban) : acc.optString("name",acc.optString("product",""));
                add(target, number, new Slot(bank, "map|" + budget + "|" + id, false));
            }
        }
        if (banks.isEmpty()) {
            a.list.addView(PlusUi.groupLabel(a, tr("Bank accounts → YNAB account","Rachunki banku → konto YNAB")));
            LinearLayout card = PlusUi.card(a);
            PlusUi.row(card, tr("No notification profile is on yet.","Żaden profil powiadomień nie jest jeszcze włączony."),
                tr("Accounts appear here once a bank's profile is on.","Rachunki pojawią się tu po włączeniu profilu banku."), null, 0, null, null);
            a.list.addView(card, PlusUi.cardParams(a));
            return;
        }
        for (Bank b : banks.values()) {
            a.list.addView(PlusUi.groupLabel(a, tr("Bank accounts · ","Rachunki banku · ") + b.title));
            LinearLayout card = PlusUi.card(a);
            for (java.util.Map.Entry<String, List<Slot>> number : b.numbers.entrySet()) accountRow(card, b.title, number.getKey(), number.getValue());
            for (String pkg : b.packages) {
                String prefix = "notification_account:" + pkg + ":" + hash(budget) + ":";
                PlusUi.row(card, tr("Add account number…","Dodaj numer rachunku…"),
                    b.packages.size() > 1 ? profileName(pkg) : tr("For notifications that show it","Dla powiadomień, które go pokazują"),
                    null, 0, "mapping-add-mask " + pkg, () -> {
                    EditText mask = new EditText(a);
                    mask.setHint("00..1234");
                    AlertDialog ask = PlusUi.typing(new PlusTheme.Plain(a).setTitle(tr("Account number as in the notification","Numer rachunku jak w powiadomieniu"))
                        .setPositiveButton("OK",null).setNegativeButton(tr("Cancel", "Anuluj"),null), mask);
                    ask.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                        String value = AlertProfile.maskedAccount(mask.getText().toString().trim());
                        if (!NotificationRules.validMask(value)) {
                            mask.setError(tr("Use 00..1234 or ****1234","Wpisz numer w formie 00..1234 lub ****1234"));
                            return;
                        }
                        ask.dismiss();
                        choose(java.util.Collections.singletonList(new Slot(notifications,prefix + value,true)),tail(value));
                    });
                });
            }
            a.list.addView(card, PlusUi.cardParams(a));
        }
    }

    /** Same number from notifications and Enable Banking: one row while both lead to the same account. */
    private void add(Bank bank, String number, Slot slot) {
        String key = number, guid = slot.prefs.getString(slot.key,"");
        for (int n = 2; bank.numbers.containsKey(key); n++) {
            List<Slot> there = bank.numbers.get(key);
            boolean same = there.get(0).prefs.getString(there.get(0).key,"").equals(guid);
            boolean duplicate = false;
            for (Slot s : there) duplicate |= s.notification == slot.notification;
            if (same && !duplicate) { there.add(slot); return; }
            key = number + " (" + n + ")";
        }
        List<Slot> list = new ArrayList<>();
        list.add(slot);
        bank.numbers.put(key, list);
    }

    private void accountRow(LinearLayout card, String bankTitle, String number, List<Slot> slots) {
        int n = guids.indexOf(slots.get(0).prefs.getString(slots.get(0).key,""));
        boolean note = false, eb = false;
        for (Slot s : slots) { note |= s.notification; eb |= !s.notification; }
        String from = note && eb ? tr("Notifications and Enable Banking","Powiadomienia i Enable Banking")
            : note ? tr("Notifications","Powiadomienia") : "Enable Banking";
        String label = bankTitle + " · " + number;
        PlusUi.row(card, number + " → " + (n < 0 ? tr("choose each time","wybieraj ręcznie") : names.get(n)), from,
            n < 0 ? tr("Not set","Brak") : null, PlusUi.PILL_OFF, "mapping-account " + label, () -> choose(slots,label));
    }

    private void choose(List<Slot> slots, String label) {
        List<String> options = new ArrayList<>(names);
        options.add(tr("Remove assignment","Usuń przypisanie"));
        new PlusTheme.Plain(a).setTitle(label).setItems(options.toArray(new String[0]),(d,n) -> {
            for (Slot s : slots) {
                SharedPreferences.Editor change = s.prefs.edit();
                if (n == names.size()) change.remove(s.key);
                else change.putString(s.key,guids.get(n));
                change.apply();
            }
            show(a);
        }).show();
    }

    private static String normalized(String text) {
        return Normalizer.normalize(text.toLowerCase(Locale.ROOT).replace('ł','l'),Normalizer.Form.NFD)
            .replaceAll("\\p{M}+","").replaceAll("\\s+"," ").trim();
    }

    /** The last removed bank name, until the page is left: "Removed · Undo" instead of an "Are you sure?" question. */
    private static JSONObject removed;

    private void undoRow(LinearLayout card) {
        if (removed == null) return;
        final JSONObject rule = removed;
        PlusUi.row(card, tr("Removed “","Usunięto „") + rule.optString("pattern") + "”", tr("Tap to undo","Dotknij, aby cofnąć"),
            tr("Undo","Cofnij"), PlusUi.PILL_OK, "mapping-undo", () -> {
                removed = null;
                save("", rule.optString("pattern"), rule.optString("payee"), rule.optString("account",""));
            });
    }

    static void forgetUndo() {
        removed = null;
    }

    private void edit(String source, String target, String account, boolean existing) {
        LinearLayout form = a.column();
        EditText src = a.field(form,tr("Name contains (at least 3 characters)","Nazwa zawiera (co najmniej 3 znaki)"),source);
        EditText dest = a.field(form,tr("YNAB payee","Płatnik YNAB"),target);
        android.widget.AutoCompleteTextView suggested = (android.widget.AutoCompleteTextView) dest;
        suggested.setAdapter(new android.widget.ArrayAdapter<String>(a,android.R.layout.simple_dropdown_item_1line,payees));
        // Budget payees appear from the first letter; the hint says so (with the default 2 letters the list went unnoticed).
        suggested.setThreshold(1);
        suggested.setHint(tr("Start typing a payee","Zacznij pisać nazwę"));
        android.widget.Button pick = PlusUi.style(new android.widget.Button(a), false);
        pick.setAllCaps(false);
        pick.setText(tr("Choose from the budget payees…","Wybierz z płatników w budżecie…"));
        pick.setOnClickListener(v -> RuleDialog.pickPayee(a, dest::setText));
        form.addView(pick);
        android.widget.Button transfer = PlusUi.style(new android.widget.Button(a), false);
        transfer.setAllCaps(false);
        transfer.setText(tr("Transfer to an account…","Transfer na konto…"));
        transfer.setOnClickListener(v -> RuleDialog.pickAccount(a,name -> dest.setText(PayeeRules.TRANSFER + name)));
        form.addView(transfer);
        final android.widget.TextView next = RuleDialog.chain(a, form);
        RuleDialog.chain(a, next, target);
        // Every account by default; one account only when the same name means something else elsewhere
        // ("Revolut" from PKO is a top-up, the Revolut plan fee paid from Revolut is a payee).
        final String[] scope = {account == null ? "" : account};
        final android.widget.Button only = PlusUi.style(new android.widget.Button(a), false);
        only.setAllCaps(false);
        PlusUi.id(only, "mapping-rule-scope");
        Runnable label = () -> {
            int n = guids.indexOf(scope[0]);
            only.setText(tr("Applies to: ","Dotyczy: ") + (scope[0].isEmpty() ? tr("payments from every account","płatności z każdego konta")
                : tr("only payments from ","tylko płatności z ") + (n < 0 ? "?" : names.get(n))) + " ›");
        };
        label.run();
        only.setOnClickListener(v -> {
            List<String> options = new ArrayList<>();
            options.add(tr("Every account","Każde konto"));
            for (String n : names) options.add(tr("Only ","Tylko ") + n);
            new PlusTheme.Plain(a).setTitle(tr("Payments from which account?","Płatności z którego konta?"))
                .setItems(options.toArray(new String[0]),(d,n) -> { scope[0] = n == 0 ? "" : guids.get(n - 1); label.run(); }).show();
        });
        form.addView(only);
        dest.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence t, int x, int y, int z) { }
            public void onTextChanged(CharSequence t, int x, int y, int z) { }
            public void afterTextChanged(android.text.Editable t) { RuleDialog.chain(a, next, t.toString()); }
        });
        AlertDialog.Builder box = new PlusTheme.Plain(a).setTitle(tr("Bank name → payee","Nazwa z banku → płatnik")).setView(form)
            .setNegativeButton(tr("Cancel", "Anuluj"),null).setPositiveButton("OK",null);
        if (existing) box.setNeutralButton(tr("Remove","Usuń"),(d,n) -> {
            try {
                removed = new JSONObject().put("pattern",source).put("payee",target).put("account",account == null ? "" : account);
            } catch (Exception ignored) {
                removed = null;
            }
            save(source,"","","");
        });
        AlertDialog dialog = box.create();
        dialog.show();
        dialog.getButton(-1).setOnClickListener(v -> {
            String pattern = src.getText().toString().trim(), payee = dest.getText().toString().trim();
            if (normalized(pattern).length() < 3 || payee.isEmpty() || payee.length() > 240) { src.setError(tr("Check both fields","Sprawdź oba pola")); return; }
            String transferProblem = RuleDialog.transferProblem(a,payee);
            if (transferProblem != null) { dest.setError(transferProblem); return; }
            if (save(existing ? source : "",pattern,payee,scope[0])) dialog.dismiss();
        });
    }

    private boolean save(String old, String pattern, String payee, String account) {
        try {
            JSONArray rules = new JSONArray(bank.getString("payee_rules","[]")), next = new JSONArray();
            if (!pattern.isEmpty()) {
                JSONObject rule = new JSONObject().put("pattern",pattern).put("payee",payee);
                if (account != null && !account.isEmpty()) rule.put("account",account);
                next.put(rule);
            }
            for (int i = 0; i < rules.length(); i++) {
                JSONObject r = rules.getJSONObject(i);
                String key = normalized(r.getString("pattern"));
                if (!key.equals(normalized(old)) && !key.equals(normalized(pattern))) next.put(r);
            }
            // The same limit as everywhere else, and only for one rule more: removing or changing one is always possible.
            if (next.length() > PayeeRules.MAX && next.length() > rules.length()) {
                a.info(tr("Maximum " + PayeeRules.MAX + " rules","Limit " + PayeeRules.MAX + " reguł"));
                return false;
            }
            bank.edit().putString("payee_rules",next.toString()).apply();
            show(a);
            return true;
        } catch (Exception e) { a.problem(e); return false; }
    }
}
