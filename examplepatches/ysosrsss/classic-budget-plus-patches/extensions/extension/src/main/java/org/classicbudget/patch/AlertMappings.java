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
        a.page(tr("Accounts and payees","Konta i płatnicy"));
        a.action(tr("Back to profiles","Wróć do profili"),a::home);
        a.heading(tr("Notification account → YNAB","Rachunek z powiadomienia → konto YNAB"));
        if (budget.isEmpty()) a.note(tr("Open a budget to assign accounts.","Otwórz budżet, aby przypisać konta."));
        else {
            for (String pkg : a.packages()) {
                String prefix = "notification_account:" + pkg + ":" + hash(budget) + ":";
                TreeSet<String> masks = new TreeSet<>();
                for (String key : notifications.getAll().keySet()) if (key.startsWith(prefix) && !key.equals(prefix + "@")) masks.add(key.substring(prefix.length()));
                AlertProfileListener.Sample sample = AlertProfileListener.sample(pkg);
                if (sample != null && sample.hit != null && NotificationRules.validMask(sample.hit.account)) masks.add(sample.hit.account);
                for (String mask : masks) accountRow(notifications,prefix + mask,pkg + " · " + mask);
                accountRow(notifications,prefix + "@",pkg + " · " + tr("When the alert has no mask","Gdy w alercie brakuje maski"));
                a.action(pkg + " · " + tr("Add account mask","Dodaj maskę rachunku"),() -> {
                    EditText mask = new EditText(a);
                    mask.setHint("00..1234");
                    new AlertDialog.Builder(a).setTitle(tr("Account mask","Maska rachunku")).setView(mask)
                        .setPositiveButton("OK",(d,i) -> {
                            String value = AlertProfile.maskedAccount(mask.getText().toString().trim());
                            if (NotificationRules.validMask(value)) choose(notifications,prefix + value,value);
                            else a.info(tr("Use 00..1234 or ****1234","Wpisz maskę w formie 00..1234 lub ****1234"));
                        }).setNegativeButton(tr("Cancel", "Anuluj"),null).show();
                });
            }
        }
        a.heading("Enable Banking → YNAB");
        JSONObject connections = new JSONObject(bank.getString("connections","{}"));
        boolean any = false;
        for (Iterator<String> it = connections.keys(); it.hasNext();) {
            String name = it.next();
            JSONArray accounts = connections.getJSONObject(name).optJSONArray("accounts");
            if (accounts == null) continue;
            for (int i = 0; i < accounts.length(); i++) {
                JSONObject acc = accounts.getJSONObject(i);
                String id = acc.optString("identification_hash","");
                if (id.isEmpty() || budget.isEmpty()) continue;
                JSONObject ident = acc.optJSONObject("account_id");
                String iban = ident == null ? "" : ident.optString("iban","");
                String tail = iban.length() > 4 ? " …" + iban.substring(iban.length()-4) : "";
                accountRow(bank,"map|" + budget + "|" + id,name + " · " + acc.optString("name",acc.optString("product","")) + tail);
                any = true;
            }
        }
        if (!any) a.note(tr("No connected accounts for this view.","Brak połączonych rachunków do wyświetlenia."));
        a.heading(tr("Notification or bank name → YNAB payee","Nazwa z powiadomienia lub banku → płatnik YNAB"));
        a.note(tr("The longest matching name fragment wins. Two different names can point to the same payee.",
            "Wygrywa najdłuższy pasujący fragment nazwy. Dwie różne nazwy mogą wskazywać tego samego płatnika."));
        JSONArray list = new JSONArray(bank.getString("payee_rules","[]"));
        for (int i = 0; i < list.length(); i++) {
            JSONObject rule = list.getJSONObject(i);
            String src = rule.getString("pattern"), dest = rule.getString("payee");
            a.action(src + " → " + dest,() -> edit(src,dest,true));
        }
        a.action(tr("Add a payee name","Dodaj nazwę płatnika"),() -> edit("","",false));
        for (String pkg : a.packages()) {
            AlertProfileListener.Sample s = AlertProfileListener.sample(pkg);
            if (s != null && s.hit != null) a.action(pkg + " · " + s.hit.payee,() -> edit(s.hit.payee,"",false));
        }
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
            JSONArray rules = new JSONArray(m.bank.getString("payee_rules","[]"));
            int best = 0;
            String payee = hit.payee, source = normalized(hit.payee);
            for (int i = 0; i < rules.length(); i++) {
                JSONObject r = rules.getJSONObject(i);
                String key = normalized(r.getString("pattern"));
                if (key.length() >= 3 && key.length() > best && source.contains(key)) {
                    best = key.length();
                    payee = r.getString("payee");
                }
            }
            return "\n\nYNAB · " + payee + "\n" + tr("Account","Konto") + " · "
                + (account.isEmpty() ? tr("Choose manually","Wybieraj ręcznie") : account);
        } catch (Exception unavailable) {
            return "\n" + tr("Budget mappings unavailable","Przypisania budżetu niedostępne");
        }
    }

    private void accountRow(SharedPreferences prefs, String key, String title) {
        int n = guids.indexOf(prefs.getString(key,""));
        a.action(title + " → " + (n < 0 ? tr("Choose manually","Wybieraj ręcznie") : names.get(n)),() -> choose(prefs,key,title));
    }

    private void choose(SharedPreferences prefs, String key, String label) {
        List<String> options = new ArrayList<>(names);
        options.add(tr("Remove assignment","Usuń przypisanie"));
        new AlertDialog.Builder(a).setTitle(label).setItems(options.toArray(new String[0]),(d,n) -> {
            SharedPreferences.Editor change = prefs.edit();
            if (n == names.size()) change.remove(key);
            else change.putString(key,guids.get(n));
            change.apply();
            show(a);
        }).show();
    }

    private static String normalized(String text) {
        return Normalizer.normalize(text.toLowerCase(Locale.ROOT).replace('ł','l'),Normalizer.Form.NFD)
            .replaceAll("\\p{M}+","").replaceAll("\\s+"," ").trim();
    }

    private void edit(String source, String target, boolean existing) {
        LinearLayout form = a.column();
        EditText src = a.field(form,tr("Name fragment, at least 3 characters","Fragment nazwy, co najmniej 3 znaki"),source);
        EditText dest = a.field(form,tr("Payee in YNAB","Płatnik w YNAB"),target);
        android.widget.AutoCompleteTextView suggested = (android.widget.AutoCompleteTextView) dest;
        suggested.setAdapter(new android.widget.ArrayAdapter<String>(a,android.R.layout.simple_dropdown_item_1line,payees));
        // Budget payees appear from the first letter; the hint says so (with the default 2 letters the list went unnoticed).
        suggested.setThreshold(1);
        suggested.setHint(tr("Start typing: payees from the budget","Zacznij pisać: płatnicy z budżetu"));
        AlertDialog.Builder box = new AlertDialog.Builder(a).setTitle(tr("Payee rule","Reguła płatnika")).setView(form)
            .setNegativeButton(tr("Cancel", "Anuluj"),null).setPositiveButton("OK",null);
        if (existing) box.setNeutralButton(tr("Remove","Usuń"),(d,n) -> save(source,"",""));
        AlertDialog dialog = box.create();
        dialog.show();
        dialog.getButton(-1).setOnClickListener(v -> {
            String pattern = src.getText().toString().trim(), payee = dest.getText().toString().trim();
            if (normalized(pattern).length() < 3 || payee.isEmpty() || payee.length() > 240) { src.setError(tr("Check both fields","Sprawdź oba pola")); return; }
            if (save(existing ? source : "",pattern,payee)) dialog.dismiss();
        });
    }

    private boolean save(String old, String pattern, String payee) {
        try {
            JSONArray rules = new JSONArray(bank.getString("payee_rules","[]")), next = new JSONArray();
            if (!pattern.isEmpty()) next.put(new JSONObject().put("pattern",pattern).put("payee",payee));
            for (int i = 0; i < rules.length(); i++) {
                JSONObject r = rules.getJSONObject(i);
                String key = normalized(r.getString("pattern"));
                if (!key.equals(normalized(old)) && !key.equals(normalized(pattern))) next.put(r);
            }
            if (next.length() > 200) { a.info(tr("Maximum 200 rules","Limit 200 reguł")); return false; }
            bank.edit().putString("payee_rules",next.toString()).apply();
            show(a);
            return true;
        } catch (Exception e) { a.problem(e); return false; }
    }
}
