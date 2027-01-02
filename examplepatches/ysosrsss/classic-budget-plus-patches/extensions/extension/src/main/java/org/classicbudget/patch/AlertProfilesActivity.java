package org.classicbudget.patch;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import static org.classicbudget.patch.PlusLang.tr;

public final class AlertProfilesActivity extends PlusScreen {
    private static final int OPEN = 31, CREATE = 32;
    private static final String[] LABEL_EN = {"Exact notification title","Android text field","Direction","Currency","Amount template","Amount sign","Payee template","Remove from start of payee","Masked account template","Reference template","Date template","Skip if any phrase occurs (use |)","Additional currency symbol (optional)","Fraction digits","Decimal separator"};
    private static final String[] LABEL_PL = {"Dokładny tytuł powiadomienia","Pole tekstowe Androida","Kierunek","Waluta","Wzór kwoty","Znak kwoty","Wzór płatnika","Usuń z początku nazwy płatnika","Wzór maski konta","Wzór tytułu operacji","Wzór daty","Pomiń, jeśli występuje fraza (oddziel |)","Dodatkowy symbol waluty (opcjonalnie)","Miejsca dziesiętne","Separator dziesiętny"};
    private SharedPreferences store;
    LinearLayout list;
    private String selected = "", pendingExport;
    private boolean mapping, direct;

    @Override public void onCreate(Bundle state) {
        // The same light/dark Material theme as "To review" and Enable Banking: before it, this screen and its
        // dialogs ("Rule saved", "Profile catalog") used the app's old Holo look.
        AddonTheme.apply(this);
        super.onCreate(state);
        PlusUi.bar(this);
        store = AlertProfileListener.prefs(this);
        if (state != null) {
            selected = state.getString("selected","");
            pendingExport = state.getString("export");
            mapping = state.getBoolean("mapping");
            direct = state.getBoolean("direct");
        } else if (getIntent().getBooleanExtra(EXTRA_MAPPINGS,false)) {
            // "Payees and accounts" opened from the settings or Enable Banking: Back returns there.
            mapping = true;
            direct = true;
        } else if (getIntent().getStringExtra("profile") != null) {
            // Opened from "Do przejrzenia" after a wrong first reading: show that profile's rules.
            selected = getIntent().getStringExtra("profile");
        }
        refresh();
        // "Create a rule" on a notification that no rule read: start the wizard at the marking step with its text.
        UnknownAlerts.Entry unknown = state == null ? UnknownAlerts.find(this,String.valueOf(getIntent().getStringExtra(EXTRA_UNKNOWN))) : null;
        if (unknown != null) {
            String label = unknown.source;
            try { label = profile(unknown.source).name; } catch (JSONException | RuntimeException none) {
                try { label = getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(unknown.source,0)).toString(); }
                catch (Exception gone) { }
            }
            learnMark(unknown.source,label,unknown.title,unknown.body,unknown.kind);
        }
    }
    static final String EXTRA_UNKNOWN = "unknown";
    static final String EXTRA_MAPPINGS = "mappings";
    @Override protected void onResume() {
        super.onResume();
        if (selected.isEmpty() && !mapping) home();
    }
    @Override public void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("selected",selected);
        state.putString("export",pendingExport);
        state.putBoolean("mapping",mapping);
        state.putBoolean("direct",direct);
    }
    @Override protected void onDestroy() {
        // The wait for an example notification belongs to this window: its dialog is gone with it.
        waiting.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
    @Override public void onBackPressed() {
        if (mapping) AlertMappings.forgetUndo();
        if (mapping && direct) finish();
        else if (mapping || !selected.isEmpty()) home();
        else super.onBackPressed();
    }
    private void refresh() {
        if (mapping) AlertMappings.show(this);
        else if (!selected.isEmpty() && store.contains("profile/" + selected)) details(selected);
        else home();
    }
    void home() {
        selected = "";
        mapping = false;
        page(tr("Notification profiles","Profile powiadomień"));
        // Installed profiles first with their state, then adding a profile, then the settings (was: 7 grey buttons).
        if (!packages().isEmpty()) {
            list.addView(PlusUi.groupLabel(this, tr("Your profiles","Twoje profile")));
            LinearLayout mine = PlusUi.card(this);
            for (String pkg : packages()) {
                try {
                    AlertProfile profile = profile(pkg);
                    boolean on = enabled(pkg);
                    String status = statusText(profile).replaceFirst("^Status: ", "");
                    PlusUi.row(mine, profile.name, PlusLang.count(profile.rules.length(), "rule", "rules", "reguła", "reguły", "reguł") + " · " + status,
                        on ? tr("On","Włączony") : tr("Off","Wyłączony"), on ? PlusUi.PILL_OK : PlusUi.PILL_OFF,
                        profile.name + " · " + (on ? tr("On","Włączony") : tr("Off","Wyłączony")), () -> details(pkg));
                } catch (JSONException e) { problem(e); }
            }
            list.addView(mine, PlusUi.cardParams(this));
        }
        list.addView(PlusUi.groupLabel(this, tr("Add a profile","Dodaj profil")));
        LinearLayout add = PlusUi.card(this);
        PlusUi.row(add, tr("Browse the profile catalog","Przeglądaj katalog profili"), tr("Ready profiles of banks","Gotowe profile banków"), null, 0, null, this::catalog);
        PlusUi.row(add, tr("Learn from a notification…","Naucz z powiadomienia…"), tr("From an example notification","Na podstawie przykładu"), null, 0, null, () -> learnApp(null));
        PlusUi.row(add, tr("Import profile from file","Importuj profil z pliku"), null, null, 0, null, () -> file(OPEN));
        PlusUi.row(add, tr("Paste a shared profile","Wklej udostępniony profil"), null, null, 0, null, this::paste);
        PlusUi.row(add, tr("Create a profile","Utwórz profil"), null, null, 0, null, this::newProfile);
        list.addView(add, PlusUi.cardParams(this));
        if (packages().isEmpty()) list.addView(PlusUi.small(this, tr("Import a bank profile or create one from a notification example.",
            "Importuj profil banku albo utwórz własny na podstawie przykładu powiadomienia.")));
        list.addView(PlusUi.groupLabel(this, tr("Settings","Ustawienia")));
        LinearLayout settings = PlusUi.card(this);
        PlusUi.row(settings, tr("Payees and accounts","Płatnicy i konta"), tr("Payee rules, bank names, transfers, bank accounts","Reguły płatników, nazwy z banku, transfery, rachunki"), null, 0, null,
            () -> { mapping = true; AlertMappings.show(this); });
        list.addView(settings, PlusUi.cardParams(this));
        androidAccess();
    }

    /**
     * What Android lets Plus do, each with its state and both ways (on and undo): through Shizuku in one tap, or the
     * Android screen / the adb command without it.
     */
    private void androidAccess() {
        list.addView(PlusUi.groupLabel(this, tr("Android","Android")));
        LinearLayout card = PlusUi.card(this);
        boolean access = ShizukuGrant.accessGranted(this);
        boolean connected = AlertProfileListener.connected;
        PlusUi.row(card, tr("Android notification access","Dostęp do powiadomień w Androidzie"),
            !access ? tr("Plus does not receive notifications","Plus nie dostaje powiadomień")
                : connected ? tr("Listener connected","Odbiornik połączony") : tr("Listener not connected","Odbiornik niepołączony"),
            access ? tr("On","Włączony") : tr("Off","Wyłączony"), access && connected ? PlusUi.PILL_OK : PlusUi.PILL_WARN, "android-access-notifications", () -> {
                List<String> labels = new ArrayList<>();
                List<Runnable> actions = new ArrayList<>();
                if (!access) { labels.add(tr("Turn on via Shizuku","Włącz przez Shizuku")); actions.add(() -> ShizukuGrant.start(this, ShizukuGrant.allowAccess(this), this::home)); }
                labels.add(tr("Android settings (turn on or off)","Ustawienia Androida (włącz lub wyłącz)"));
                actions.add(() -> { try { startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)); } catch (RuntimeException e) { problem(e); } });
                choose(tr("Notification access","Dostęp do powiadomień"), tr("On Android 13+ an app from outside the store may be blocked here (restricted settings); Shizuku turns it on anyway.",
                    "Na Androidzie 13+ aplikacja spoza sklepu bywa tu zablokowana („ustawienia z ograniczeniami”); Shizuku włączy dostęp mimo to."), labels, actions);
            });
        Boolean hidden = NotificationFields.sensitiveAllowed(this);
        if (android.os.Build.VERSION.SDK_INT >= 35 && hidden != null) {
            boolean allowed = hidden;
            PlusUi.row(card, tr("Notifications Android hides","Powiadomienia ukrywane przez Androida"),
                allowed ? tr("Plus reads notifications that look like codes","Plus czyta powiadomienia podobne do kodów")
                    : tr("Android hides code-like notifications from Plus","Android ukrywa przed Plusem powiadomienia podobne do kodów"),
                allowed ? tr("Visible","Widoczne") : tr("Hidden","Ukryte"), allowed ? PlusUi.PILL_OK : PlusUi.PILL_WARN, "android-access-hidden", () -> {
                    ShizukuGrant.Action action = allowed ? ShizukuGrant.revokeHidden(this) : ShizukuGrant.allowHidden(this);
                    List<String> labels = new ArrayList<>();
                    List<Runnable> actions = new ArrayList<>();
                    labels.add(allowed ? tr("Undo via Shizuku","Cofnij przez Shizuku") : tr("Allow via Shizuku","Zezwól przez Shizuku"));
                    actions.add(() -> ShizukuGrant.start(this, action, this::home));
                    labels.add(tr("Copy the command (computer or Termux)","Kopiuj polecenie (komputer lub Termux)"));
                    actions.add(() -> copyCommand(action.fallback));
                    choose(tr("Notifications Android hides","Powiadomienia ukrywane przez Androida"),
                        tr("Android 15+ hides from apps like Plus notifications it takes for one-time codes; a bank payment with a shop number can look like one.",
                            "Android 15+ ukrywa przed aplikacjami takimi jak Plus powiadomienia, które bierze za kody jednorazowe; płatność z numerem sklepu potrafi tak wyglądać."),
                        labels, actions);
                });
        }
        list.addView(card, PlusUi.cardParams(this));
    }

    private void choose(String title, String message, List<String> labels, List<Runnable> actions) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.addView(PlusUi.small(this, message));
        LinearLayout rows = PlusUi.card(this);
        LinearLayout.LayoutParams inset = new LinearLayout.LayoutParams(-1, -2);
        inset.leftMargin = inset.rightMargin = PlusUi.dp(this, 16);
        box.addView(rows, inset);
        android.app.AlertDialog dialog = new PlusTheme.Plain(this).setTitle(title).setView(box)
            .setNegativeButton(tr("Cancel","Anuluj"), null).create();
        for (int i = 0; i < labels.size(); i++) {
            Runnable action = actions.get(i);
            PlusUi.row(rows, labels.get(i), null, null, 0, null, () -> { dialog.dismiss(); action.run(); });
        }
        dialog.show();
    }

    private void copyCommand(String command) {
        android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (clipboard != null) clipboard.setPrimaryClip(android.content.ClipData.newPlainText("adb", command));
        android.widget.Toast.makeText(this, tr("Command copied.","Skopiowano polecenie."), android.widget.Toast.LENGTH_SHORT).show();
    }

    /** Pref key: an imported profile whose first reading the user has not confirmed yet (see NotificationReviewActivity). */
    static final String CONFIRM = "confirm/";

    /** Where a profile comes from: checked on a phone by the project, written from a description, or own. */
    private String statusText(AlertProfile p) {
        JSONObject about = p.data.optJSONObject("about");
        String status = about == null ? "" : about.optString("status");
        String app = about == null ? "" : about.optString("app");
        String text;
        if ("checked".equals(status)) text = tr("Status: checked on a phone","Status: sprawdzony na telefonie");
        else if ("described".equals(status)) text = tr("Status: written from a description, not checked","Status: z opisu, niesprawdzony");
        else text = tr("Status: own or unknown","Status: własny lub nieznany");
        if (!app.isEmpty()) text += " · " + tr("bank app ","aplikacja banku ") + app;
        return text;
    }

    TreeSet<String> packages() {
        TreeSet<String> result = new TreeSet<>();
        for (String key : store.getAll().keySet()) if (key.startsWith("profile/")) result.add(key.substring(8));
        return result;
    }
    private boolean enabled(String pkg) { return store.getBoolean("on/" + pkg,false); }
    AlertProfile profile(String pkg) throws JSONException { return new AlertProfile(store.getString("profile/" + pkg,"")); }

    private void details(String pkg) {
        try {
            AlertProfile p = profile(pkg);
            selected = pkg;
            mapping = false;
            page(p.name);
            // Cards like the profile list: about and switches, bank and tests, rules, then the profile itself.
            LinearLayout about = PlusUi.card(this);
            about.addView(PlusUi.heading(this, p.name, pkg));
            about.addView(PlusUi.small(this, statusText(p).replaceFirst("^Status: ", "")));
            if (store.getBoolean(CONFIRM + pkg,false)) about.addView(PlusUi.small(this, tr("Waiting for confirmation: the first recognized transaction in “To review” asks whether the amount and payee are right.",
                "Czeka na potwierdzenie: pierwsza rozpoznana operacja w „Do przejrzenia” zapyta, czy kwota i płatnik się zgadzają.")));
            CheckBox on = new CheckBox(this);
            on.setText(tr("Read new notifications from this app","Odczytuj nowe powiadomienia tej aplikacji"));
            on.setChecked(enabled(pkg));
            on.setOnCheckedChangeListener((b,v) -> {
                SharedPreferences.Editor change = store.edit().putBoolean("on/" + pkg,v);
                // The first reading is confirmed in the drawer, so it has to be kept there.
                if (v && store.getBoolean(CONFIRM + pkg,false)) change.putBoolean("inbox/" + pkg,true);
                change.apply();
                AlertProfileListener.clear(pkg);
                details(pkg);
            });
            CheckBox remember = new CheckBox(this);
            remember.setText(tr("Keep recognized transactions in “To review” for 45 days","Zachowuj rozpoznane operacje na liście „Do przejrzenia” przez 45 dni"));
            remember.setChecked(store.getBoolean("inbox/" + pkg,false));
            remember.setOnCheckedChangeListener((b,v) -> store.edit().putBoolean("inbox/" + pkg,v).apply());
            for (CheckBox box : new CheckBox[]{on, remember}) {
                PlusUi.line(about);
                box.setPadding(box.getPaddingLeft(), PlusUi.dp(this, 8), PlusUi.dp(this, 8), PlusUi.dp(this, 8));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
                params.setMarginStart(PlusUi.dp(this, 8));
                about.addView(box, params);
            }
            list.addView(about, PlusUi.cardParams(this));
            LinearLayout bank = PlusUi.card(this);
            PlusUi.row(bank, tr("Bank matching rules","Reguły dopasowania banku"), tr("Enable Banking: types, purchases, shop names","Enable Banking: typy, zakupy, nazwy sklepów"), null, 0, null, () -> editBank(p));
            PlusUi.row(bank, tr("Try a sample","Wypróbuj na przykładzie"), null, null, 0, null, () -> test(p));
            PlusUi.row(bank, tr("Inspect received fields","Podejrzyj odebrane pola"), null, null, 0, null, () -> inspect(p));
            list.addView(bank, PlusUi.cardParams(this));
            list.addView(PlusUi.groupLabel(this, tr("Rules","Reguły") + " · " + p.rules.length()));
            LinearLayout rules = PlusUi.card(this);
            for (int i = 0; i < p.rules.length(); i++) {
                final int idx = i;
                JSONObject r = p.rules.getJSONObject(i);
                PlusUi.row(rules, r.getString("title"), r.getString("currency"), null, 0, r.getString("title") + " · " + r.getString("currency"), () -> editRule(p,idx));
            }
            PlusUi.row(rules, tr("Add a rule from an example…","Dodaj regułę z przykładu…"), null, null, 0, null, () -> learnApp(pkg));
            PlusUi.row(rules, tr("Add a rule","Dodaj regułę"), null, null, 0, null, () -> editRule(p,-1));
            list.addView(rules, PlusUi.cardParams(this));
            list.addView(PlusUi.groupLabel(this, tr("Profile","Profil")));
            LinearLayout own = PlusUi.card(this);
            PlusUi.row(own, tr("Rename profile","Zmień nazwę profilu"), null, null, 0, null, () -> rename(p));
            PlusUi.row(own, tr("Share or save the profile…","Udostępnij lub zapisz profil…"), null, null, 0, null, () -> share(p));
            PlusUi.row(own, tr("Remove profile","Usuń profil"), null, null, 0, null, () -> confirm(tr("Remove profile?","Usunąć profil?"),p.name,() -> {
                store.edit().remove("profile/" + pkg).remove("on/" + pkg).remove("inbox/" + pkg).remove(CONFIRM + pkg).apply();
                AlertProfileListener.clear(pkg);
                home();
            }));
            list.addView(own, PlusUi.cardParams(this));
            Button back = PlusUi.button(this, tr("Back to profiles","Wróć do profili"), false, this::home);
            list.addView(back, PlusUi.buttonParams(this));
        } catch (JSONException e) { problem(e); }
    }

    private void editBank(AlertProfile p) {
        LinearLayout form = column();
        JSONObject bank = p.data.optJSONObject("bankMatch");
        String[] labels = {tr("Bank name in Enable Banking","Nazwa banku w Enable Banking"),
            tr("Purchase codes (separate with |)","Kody zakupów (oddziel |)"),
            tr("Generic payee names (separate with |)","Ogólne nazwy płatników (oddziel |)"),
            tr("Exclude these transfer codes (separate with |)","Wyklucz te kody przelewów (oddziel |)"),
            tr("Operation type names: CODE=Name, separate with |","Nazwy typów operacji: KOD=Nazwa, oddziel |"),
            tr("Types with the shop name in the description (separate with |)","Typy z nazwą sklepu w opisie (oddziel |)"),
            tr("Remove from that name (regular expression)","Usuń z tej nazwy (wyrażenie regularne)")};
        EditText[] fields = new EditText[labels.length];
        for (int i = 0; i < fields.length; i++) fields[i] = field(form,labels[i],bank == null ? "" : bank.optString(AlertProfile.BANK_FIELDS[i]));
        editor(tr("Bank matching rules","Reguły dopasowania banku"),form,() -> {
            JSONObject copy = new JSONObject(p.data.toString());
            JSONObject updated = new JSONObject();
            for (int i = 0; i < fields.length; i++) {
                String value = fields[i].getText().toString().trim();
                if (!value.isEmpty()) updated.put(AlertProfile.BANK_FIELDS[i],value);
            }
            if (updated.length() == 0) copy.remove("bankMatch");
            else copy.put("bankMatch",updated);
            save(copy,false);
        });
    }

    private void rename(AlertProfile p) {
        EditText name = new EditText(this);
        name.setText(p.name);
        editor(tr("Profile name","Nazwa profilu"),name,() -> save(p.data.put("name",name.getText().toString().trim()),false));
    }

    private void file(int request) {
        Intent intent = new Intent(request == OPEN ? Intent.ACTION_OPEN_DOCUMENT : Intent.ACTION_CREATE_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE).setType(request == OPEN ? "*/*" : "application/json");
        if (request == CREATE) intent.putExtra(Intent.EXTRA_TITLE,selected + ".json");
        try { startActivityForResult(intent,request); } catch (RuntimeException e) { problem(e); }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request,result,data);
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        try {
            if (request == CREATE && pendingExport != null) {
                try (OutputStream out = getContentResolver().openOutputStream(data.getData(),"wt")) {
                    if (out == null) throw new java.io.IOException();
                    out.write(new AlertProfile(pendingExport).data.toString(2).getBytes(StandardCharsets.UTF_8));
                }
                pendingExport = null;
                info(tr("Profile exported","Wyeksportowano profil"));
            } else if (request == OPEN) {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                try (InputStream in = getContentResolver().openInputStream(data.getData())) {
                    if (in == null) throw new java.io.IOException();
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = in.read(buf)) != -1) {
                        if (bytes.size() + n > AlertProfile.LIMIT) throw new java.io.IOException("64 KiB");
                        bytes.write(buf,0,n);
                    }
                }
                importText(new String(bytes.toByteArray(),StandardCharsets.UTF_8));
            }
        } catch (Exception e) { problem(e); }
    }

    /** A profile sent through a messenger arrives as text: everything between the outer braces is the profile. */
    private void paste() {
        android.content.ClipboardManager clip = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        CharSequence text = clip != null && clip.hasPrimaryClip() && clip.getPrimaryClip().getItemCount() > 0
            ? clip.getPrimaryClip().getItemAt(0).coerceToText(this) : null;
        String s = text == null ? "" : text.toString();
        int from = s.indexOf('{'), to = s.lastIndexOf('}');
        if (from < 0 || to < from) { info(tr("Copy the shared profile text first.","Najpierw skopiuj tekst udostępnionego profilu.")); return; }
        try { importText(s.substring(from, to + 1)); } catch (Exception e) { problem(e); }
    }

    private void importText(String text) throws JSONException {
        AlertProfile p;
        try { p = new AlertProfile(text); }
        catch (JSONException wrong) { throw new JSONException(tr("This is not a valid notification profile: ", "To nie jest poprawny profil powiadomień: ") + wrong.getMessage()); }
        confirm(store.contains("profile/" + p.source) ? tr("Replace this profile?","Zastąpić ten profil?") : tr("Import profile?","Zaimportować profil?"),
            p.name + "\n" + p.source + "\n" + tr("Rules","Reguły") + " · " + p.rules.length()
            + "\n" + statusText(p) + lost(p) + "\n\n"
            + (enabled(p.source) && store.getBoolean("inbox/" + p.source,false)
                ? tr("The profile stays on. The first recognized transaction will ask you to confirm it.",
                    "Profil pozostanie włączony. Przy pierwszej rozpoznanej operacji zapytamy, czy odczyt się zgadza.")
                : tr("Enable the profile after checking its rules. The first recognized transaction will ask you to confirm it.",
                    "Po sprawdzeniu reguł włącz profil. Przy pierwszej rozpoznanej operacji zapytamy, czy odczyt się zgadza.")),() -> {
                try { save(p.data,true); } catch (Exception e) { problem(e); }
            });
    }

    /** An import replaces the whole profile: says when rules of the present one, usually learnt on this phone, are not in the new one. */
    private String lost(AlertProfile p) {
        int own = 0;
        try {
            java.util.Set<String> coming = new java.util.HashSet<>();
            for (int i = 0; i < p.rules.length(); i++) coming.add(reads(p.rules.getJSONObject(i)));
            AlertProfile now = new AlertProfile(store.getString("profile/" + p.source,""));
            for (int i = 0; i < now.rules.length(); i++) if (!coming.contains(reads(now.rules.getJSONObject(i)))) own++;
        } catch (JSONException | RuntimeException none) { return ""; }
        return own == 0 ? "" : "\n\n" + tr("⚠ The import removes rules that the new profile does not have (for example learned from a notification): ",
            "⚠ Import usunie reguły, których nowy profil nie ma (np. nauczone z powiadomienia): ") + own
            + tr(". If you need them, first save the present profile to a file (“Share or save the profile…”).",
                ". Jeśli są potrzebne, najpierw zapisz obecny profil do pliku („Udostępnij lub zapisz profil…”).");
    }

    /** What a rule reads, without the example it was made from. */
    private static String reads(JSONObject rule) {
        StringBuilder out = new StringBuilder();
        for (String field : AlertProfile.FIELDS) out.append(rule.optString(field)).append('\n');
        return out.toString();
    }

    /**
     * Shows the exact text that leaves the phone: templates and masked examples only (amounts, shops, accounts and
     * other text of the notifications were replaced when the rule was learned), plus the versions of both apps.
     */
    private void share(AlertProfile p) {
        try {
            JSONObject copy = new JSONObject(p.data.toString());
            JSONObject about = copy.optJSONObject("about");
            if (about == null) about = new JSONObject();
            // The bank app's version: banks change their texts in updates.
            about.put("app", versionOf(p.source));
            // The patch version is the string resource the resource patch adds at build time (as in Plus settings).
            int patch = getResources().getIdentifier("cb_plus_bundle_version", "string", getPackageName());
            if (patch == 0) about.remove("patch");
            else about.put("patch", getString(patch));
            if (!about.has("status")) about.put("status", "described");
            copy.put("about", about);
            String text = new AlertProfile(copy.toString()).data.toString(2);
            TextView view = new TextView(this);
            view.setText(text);
            view.setTextIsSelectable(true);
            view.setTypeface(android.graphics.Typeface.MONOSPACE);
            view.setTextSize(12);
            int pad = (int) (16 * getResources().getDisplayMetrics().density);
            view.setPadding(pad, pad / 2, pad, pad / 2);
            ScrollView scroll = dialogScroll();
            scroll.addView(view);
            new PlusTheme.Plain(this)
                .setTitle(tr("This is what you will share","Tak wygląda to, co udostępnisz"))
                .setMessage(tr("Examples keep only the layout: amounts, shops, accounts and other text are replaced. "
                    + "Someone with the same app can paste or import it; you can also send it to the project catalog (by e-mail or a form).",
                    "Przykłady zachowują tylko układ: kwoty, sklepy, konta i inny tekst są podmienione. "
                    + "Osoba z tą samą aplikacją może go wkleić lub zaimportować; możesz go też wysłać do katalogu projektu (e-mailem albo formularzem)."))
                .setView(scroll)
                .setPositiveButton(tr("Send or share…","Wyślij lub udostępnij…"),(d,w) -> send(p, text))
                .setNeutralButton(tr("Save to file","Zapisz do pliku"),(d,w) -> {
                    pendingExport = text;
                    file(CREATE);
                })
                .setNegativeButton(tr("Cancel","Anuluj"),null)
                .show();
        } catch (Exception e) { problem(e); }
    }

    /**
     * "Browse the profile catalog…": downloads the public index only on this tap (GitHub sees the request, nothing
     * else is sent), lists profiles of installed apps first, and imports the chosen one through the same confirmation
     * as a file, so it starts switched off and waits for the first reading to be confirmed.
     */
    private void catalog() {
        String base = ProfileCatalog.base(store.getString(ProfileCatalog.TEST_BASE,null));
        ProgressDialog wait = PlusTheme.progress(this,tr("Reading the catalog…","Pobieranie katalogu…"));
        java.util.Set<String> installed = new java.util.HashSet<>();
        for (android.content.pm.ApplicationInfo app : getPackageManager().getInstalledApplications(0)) installed.add(app.packageName);
        new Thread(() -> {
            List<ProfileCatalog.Entry> list = null;
            Exception error = null;
            try { list = ProfileCatalog.parse(ProfileCatalog.index(base),installed); }
            catch (Exception e) { error = e; }
            final List<ProfileCatalog.Entry> found = list;
            final Exception failed = error;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                wait.dismiss();
                if (failed != null) catalogProblem(failed);
                else showCatalog(base,found);
            });
        },"cb-profile-catalog").start();
    }

    private void catalogProblem(Exception e) {
        message(tr("The catalog could not be read","Nie udało się pobrać katalogu"),
            tr("Check the internet connection and try again. You can also download a profile file from the catalog page and import it.",
                "Sprawdź połączenie z internetem i spróbuj ponownie. Możesz też pobrać plik profilu ze strony katalogu i go zaimportować.")
            // No connection is said above in plain words; "Unable to resolve host" adds nothing to it.
            + (e instanceof java.net.UnknownHostException || e instanceof java.net.SocketException || e instanceof java.net.SocketTimeoutException ? ""
                : "\n\n" + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage())));
    }

    private void showCatalog(String base, List<ProfileCatalog.Entry> list) {
        if (list.isEmpty()) {
            message(tr("Profile catalog","Katalog profili"),tr("The catalog is empty.","Katalog jest pusty."));
            return;
        }
        String[] items = new String[list.size()];
        for (int i = 0; i < items.length; i++) {
            ProfileCatalog.Entry e = list.get(i);
            String status = "checked".equals(e.status) ? tr("checked","sprawdzony") : tr("from description","z opisu");
            String own = store.contains("profile/" + e.source) ? " · " + tr("you have a profile for this app","masz profil tej aplikacji") : "";
            items[i] = (e.installed ? "✓ " : "") + e.name + "\n" + e.country.toUpperCase(java.util.Locale.ROOT) + " · " + status
                + (e.installed ? " · " + tr("app installed","aplikacja zainstalowana") : "") + own;
        }
        new PlusTheme.Plain(this)
            .setTitle(tr("Profile catalog","Katalog profili"))
            .setItems(items,(d,which) -> catalogImport(base,list.get(which)))
            .setNegativeButton(tr("Cancel","Anuluj"),null)
            .show();
    }

    private void catalogImport(String base, ProfileCatalog.Entry entry) {
        ProgressDialog wait = PlusTheme.progress(this,tr("Reading the catalog…","Pobieranie katalogu…"));
        new Thread(() -> {
            String text = null;
            Exception error = null;
            try {
                text = ProfileCatalog.profile(base,entry);
                ProfileCatalog.check(entry,text);
            } catch (Exception e) { error = e; }
            final String got = text;
            final Exception failed = error;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                wait.dismiss();
                if (failed != null) { catalogProblem(failed); return; }
                try { importText(got); } catch (Exception e) { problem(e); }
            });
        },"cb-profile-catalog").start();
    }

    static final String CATALOG_MAIL = "classicbudgetplus+wzory@gmail.com";
    static final String CATALOG_FORM = "https://github.com/ysosrsss/classic-budget-patterns/issues/new?template=notification-profile.yml";

    // Three ways out: e-mail to the catalog (no account needed), the GitHub form (text copied first), or any app.
    private void send(AlertProfile p, String text) {
        String subject = tr("Notification profile: ","Profil powiadomień: ") + p.name;
        String[] items = {
            tr("E-mail to the catalog (" + CATALOG_MAIL + ")", "E-mail do katalogu (" + CATALOG_MAIL + ")"),
            tr("GitHub form (the text is copied, paste it there)", "Formularz na GitHubie (tekst skopiowany, wklej go tam)"),
            tr("Share with someone…", "Udostępnij komuś…") };
        new PlusTheme.Plain(this)
            .setTitle(tr("Send the profile","Wyślij profil"))
            .setItems(items, (d, which) -> {
                try {
                    if (which == 0) {
                        Intent mail = new Intent(Intent.ACTION_SENDTO, android.net.Uri.parse("mailto:"))
                            .putExtra(Intent.EXTRA_EMAIL, new String[] { CATALOG_MAIL })
                            .putExtra(Intent.EXTRA_SUBJECT, subject)
                            .putExtra(Intent.EXTRA_TEXT, text);
                        startActivity(mail);
                    } else if (which == 1) {
                        android.content.ClipboardManager clip = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                        clip.setPrimaryClip(android.content.ClipData.newPlainText(subject, text));
                        Toast.makeText(this, tr("Profile copied. Paste it in the form.","Profil skopiowany. Wklej go w formularzu."), Toast.LENGTH_LONG).show();
                        startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(CATALOG_FORM)));
                    } else {
                        Intent share = new Intent(Intent.ACTION_SEND).setType("text/plain")
                            .putExtra(Intent.EXTRA_SUBJECT, subject)
                            .putExtra(Intent.EXTRA_TEXT, text);
                        startActivity(Intent.createChooser(share, tr("Share the profile","Udostępnij profil")));
                    }
                } catch (RuntimeException e) {
                    Toast.makeText(this, tr("No app can handle this. Send it to ","Brak aplikacji do tego. Wyślij na ") + CATALOG_MAIL, Toast.LENGTH_LONG).show();
                }
            })
            .setNegativeButton(tr("Cancel","Anuluj"), null)
            .show();
    }

    private String versionOf(String pkg) {
        try {
            String v = getPackageManager().getPackageInfo(pkg, 0).versionName;
            if (v == null) return "";
            v = v.replaceAll("\\p{Cntrl}", "");
            return v.length() > 80 ? v.substring(0, 80) : v;
        } catch (Exception e) { return ""; }
    }

    private void save(JSONObject data, boolean imported) throws JSONException {
        AlertProfile p = new AlertProfile(data.toString());
        SharedPreferences.Editor change = store.edit().putString("profile/" + p.source,p.data.toString());
        // Someone else's profile (catalog, file, pasted) starts off and waits for the user to confirm its first reading.
        // A newer version of a profile that is already on stays on (it is an update, not a new bank); only its first
        // reading is confirmed again. Turning it off silently made the bank's notifications vanish without a word.
        boolean wasOn = enabled(p.source) && store.getBoolean("inbox/" + p.source,false);
        if (imported && !wasOn) change.putBoolean("on/" + p.source,false).putBoolean("inbox/" + p.source,false).putBoolean(CONFIRM + p.source,true);
        else if (imported) change.putBoolean(CONFIRM + p.source,true);
        change.apply();
        if (imported) Toast.makeText(this, wasOn
            ? tr("Profile updated. It stays on.","Profil zaktualizowany. Pozostaje włączony.")
            : tr("Profile added. It is off: check it and turn it on.","Profil dodany. Jest wyłączony: sprawdź go i włącz."), Toast.LENGTH_LONG).show();
        AlertProfileListener.clear(p.source);
        details(p.source);
    }

    // ---------------------------------------------------------------- "Naucz z powiadomienia"

    private final android.os.Handler waiting = new android.os.Handler(android.os.Looper.getMainLooper());

    /** Step 1: the app (fixed for an existing profile). */
    private void learnApp(String known) {
        if (known != null) {
            learnSource(known,known);
            return;
        }
        List<ResolveInfo> apps = getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0);
        java.util.Collections.sort(apps, new ResolveInfo.DisplayNameComparator(getPackageManager())); // API 23: no List.sort
        final List<String> packages = new ArrayList<>();
        final List<String> names = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        // First the apps with a notification in the status bar now: the bank's alert is usually still there.
        for (String pkg : AlertProfileListener.notifying()) {
            String name = pkg;
            try { name = getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg,0)).toString(); }
            catch (Exception unknown) { /* keep the package name */ }
            packages.add(pkg);
            names.add(name);
            labels.add("🔔 " + name + "\n" + pkg);
        }
        for (ResolveInfo app : apps) {
            String pkg = app.activityInfo.packageName;
            if (packages.contains(pkg)) continue;
            packages.add(pkg);
            names.add(app.loadLabel(getPackageManager()).toString());
            labels.add(names.get(names.size() - 1) + "\n" + pkg);
        }
        // The legend sits above the list (it was cut off in the title) with a search field: the list holds every app.
        LinearLayout box = column();
        TextView legend = new TextView(this);
        legend.setText(tr("🔔 = has a notification now","🔔 = ma teraz powiadomienie"));
        box.addView(legend);
        EditText filter = new EditText(this);
        filter.setHint(tr("Search apps","Szukaj aplikacji"));
        filter.setSingleLine(true);
        PlusUi.id(filter, "learn-app-search");
        box.addView(filter);
        final List<Integer> shown = new ArrayList<>();
        for (int i = 0; i < labels.size(); i++) shown.add(i);
        final List<String> visible = new ArrayList<>(labels);
        final android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(this,android.R.layout.simple_list_item_1,visible);
        android.widget.ListView list = new android.widget.ListView(this);
        list.setAdapter(adapter);
        box.addView(list, PlusUi.shrinking(PlusUi.dp(this, 360)));
        final AlertDialog dialog = new PlusTheme.Plain(this).setTitle(tr("Which app sends the notifications?",
                "Która aplikacja wysyła powiadomienia?")).setView(box)
            .setNegativeButton(tr("Cancel", "Anuluj"),null).create();
        filter.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(android.text.Editable s) {
                String needle = PayeeRules.normalize(s.toString());
                shown.clear();
                visible.clear();
                for (int i = 0; i < labels.size(); i++) {
                    if (!PayeeRules.normalize(labels.get(i)).contains(needle)) continue;
                    shown.add(i);
                    visible.add(labels.get(i));
                }
                adapter.notifyDataSetChanged();
            }
        });
        list.setOnItemClickListener((parent, view, position, id) -> {
            int n = shown.get(position);
            dialog.dismiss();
            learnSource(packages.get(n),names.get(n));
        });
        dialog.show();
    }

    /** Step 2: the example: the next notification of the app (read by the receiver, kept in memory only) or pasted text. */
    private void learnSource(String pkg, String label) {
        List<String> options = new ArrayList<>();
        List<Runnable> run = new ArrayList<>();
        // Notifications kept on the phone (7 days): also one whose other lines a rule already reads.
        List<UnknownAlerts.Entry> kept = UnknownAlerts.recent(this,pkg);
        if (!kept.isEmpty()) {
            options.add(tr("Choose a recent notification","Wybierz z ostatnich powiadomień") + " (" + kept.size() + ")");
            run.add(() -> learnRecent(pkg,label,kept));
        }
        AlertProfileListener.Sample recent = AlertProfileListener.sample(pkg);
        if (recent != null && recent.titles != null) {
            options.add(tr("Use the notification received a moment ago","Użyj powiadomienia sprzed chwili"));
            run.add(() -> learnFromSample(pkg,label,recent));
        }
        if (AlertProfileListener.connected) {
            options.add(tr("Wait for the next notification of this app","Poczekaj na następne powiadomienie tej aplikacji"));
            run.add(() -> learnWait(pkg,label));
        }
        options.add(tr("Paste the notification text","Wklej tekst powiadomienia"));
        run.add(() -> learnPaste(pkg,label));
        String note = AlertProfileListener.connected ? "" : "\n\n" + tr("Notification access is off: only pasting works. Turn it on in “Android notification access”.",
            "Dostęp do powiadomień jest wyłączony: działa tylko wklejenie. Włącz go w „Dostęp do powiadomień w Androidzie”.");
        new PlusTheme.Plain(this).setTitle(label + note)
            .setItems(options.toArray(new String[0]),(d,n) -> run.get(n).run()).setNegativeButton(tr("Cancel", "Anuluj"),null).show();
    }

    private void learnRecent(String pkg, String label, List<UnknownAlerts.Entry> kept) {
        String[] items = new String[kept.size()];
        for (int i = 0; i < kept.size(); i++) {
            UnknownAlerts.Entry e = kept.get(i);
            String first = e.body.split("\n",2)[0];
            if (first.length() > 60) first = first.substring(0,60) + "…";
            items[i] = PlusUi.time(e.at) + " · " + e.title + "\n" + first;
        }
        new PlusTheme.Plain(this).setTitle(label)
            .setItems(items,(d,n) -> learnMark(pkg,label,kept.get(n).title,kept.get(n).body,kept.get(n).kind))
            .setNegativeButton(tr("Cancel","Anuluj"),null).show();
    }

    private void learnWait(String pkg, String label) {
        final long since = android.os.SystemClock.elapsedRealtime();
        AlertProfileListener.clear(pkg);
        AlertProfileListener.request(pkg);
        final AlertDialog box = new PlusTheme.Plain(this).setTitle(label)
            .setMessage(tr("Waiting up to 5 minutes for one notification from this app. Make a payment or a transfer now. "
                + "The text stays only in memory.","Czekam do 5 minut na jedno powiadomienie z tej aplikacji. Zrób teraz płatność lub przelew. "
                + "Tekst zostaje tylko w pamięci."))
            .setNegativeButton(tr("Cancel", "Anuluj"),(d,n) -> waiting.removeCallbacksAndMessages(null)).setCancelable(false).show();
        waiting.post(new Runnable() {
            @Override public void run() {
                AlertProfileListener.Sample s = AlertProfileListener.sample(pkg);
                if (s != null && s.titles != null && s.at >= since) {
                    box.dismiss();
                    learnFromSample(pkg,label,s);
                } else if (android.os.SystemClock.elapsedRealtime() - since > 300000) {
                    box.dismiss();
                    info(tr("No notification arrived. Try pasting its text.","Nie przyszło powiadomienie. Spróbuj wkleić jego tekst."));
                } else waiting.postDelayed(this,1000);
            }
        });
    }

    private void learnFromSample(String pkg, String label, AlertProfileListener.Sample s) {
        // The fullest text variant: the expanded text, else the short text, else the lines.
        int[] order = {1,0,2,3};
        for (int k : order) {
            if (s.bodies[k] != null && !s.bodies[k].trim().isEmpty()) {
                String title = AlertProfile.clean(s.titles[0].isEmpty() ? s.titles[1] : s.titles[0]);
                learnMark(pkg,label,title,AlertProfile.clean(s.bodies[k]),AlertProfile.BODIES[k + 1]);
                return;
            }
        }
        info(tr("The notification has no text.","Powiadomienie nie ma treści."));
    }

    private void learnPaste(String pkg, String label) {
        LinearLayout form = column();
        EditText title = field(form,tr("Notification title (first, bold line)","Tytuł powiadomienia (pierwszy, pogrubiony wiersz)"),"");
        EditText body = field(form,tr("Notification text","Treść powiadomienia"),"");
        body.setSingleLine(false);
        body.setMinLines(4);
        editor(label,form,() -> {
            if (body.getText().toString().trim().isEmpty()) throw new JSONException(tr("Paste the text.","Wklej treść."));
            learnMark(pkg,label,AlertProfile.clean(title.getText().toString()),AlertProfile.clean(body.getText().toString()),"any");
        });
    }

    /**
     * Step 3: amount, payee and (optionally) account in the text; step 4: check and save. What AlertLearn.guess is sure of
     * is already marked, so for a usual layout OK is enough. The whole window should fit without scrolling.
     */
    private void learnMark(String pkg, String label, String title, String body, String kind) {
        final AlertLearn.Guess guess = AlertLearn.guess(title,body,kind);
        final AlertLearn.Pick[] picks = {guess.amount,guess.payee,guess.account};
        final Object[] marks = new Object[3];
        final boolean[] payeeFromTitle = {false};
        final String[] names = {tr("Amount","Kwota"),tr("Payee","Płatnik"),tr("Account","Konto")};
        LinearLayout form = column();
        TextView head = new TextView(this);
        head.setText((title.isEmpty() ? "" : tr("Title: ","Tytuł: ") + title + "\n") + (guess.amount == null
            ? tr("Select a part of the text with your finger, then press what it is.","Zaznacz palcem fragment treści, potem naciśnij, czym jest.")
            : tr("Check the colours. To change one, select a part of the text with your finger, then press what it is.",
                "Sprawdź kolory. Aby coś zmienić, zaznacz palcem fragment treści, potem naciśnij, czym jest.")));
        form.addView(head);
        EditText text = new EditText(this);
        text.setText(body);
        text.setTextSize(15);
        text.setKeyListener(null);
        text.setTextIsSelectable(true);
        PlusUi.id(text,"learn-text");
        // Blank lines stay in the text (the marks are offsets into it) but take little room.
        for (int i = 1; i < body.length(); i++) if (body.charAt(i) == '\n' && body.charAt(i - 1) == '\n') {
            text.getText().setSpan(new android.text.style.RelativeSizeSpan(0.3f),i,i + 1,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        form.addView(text);
        TextView state = new TextView(this);
        PlusUi.id(state,"learn-state");
        form.addView(state);
        Runnable show = () -> {
            android.text.SpannableStringBuilder lines = new android.text.SpannableStringBuilder();
            for (int i = 0; i < 3; i++) {
                if (i > 0) lines.append("\n");
                int from = lines.length();
                lines.append(names[i]);
                if (picks[i] != null) lines.setSpan(new android.text.style.BackgroundColorSpan(MARK_COLORS[i]),from,lines.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                if (i == 2) lines.append(tr(" (optional)"," (opcjonalnie)"));
                lines.append(": ").append(i == 1 && payeeFromTitle[0] ? tr("notification title","tytuł powiadomienia") : part(body,picks[i]));
            }
            state.setText(lines);
            android.text.Editable shown = text.getText();
            for (int i = 0; i < 3; i++) {
                if (marks[i] != null) shown.removeSpan(marks[i]);
                marks[i] = null;
                if (picks[i] == null) continue;
                marks[i] = new android.text.style.BackgroundColorSpan(MARK_COLORS[i]);
                shown.setSpan(marks[i],picks[i].start,picks[i].end,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        };
        show.run();
        CheckBox sameTitle = new CheckBox(this);
        RadioGroup direction = new RadioGroup(this);
        RadioButton out = new RadioButton(this), in = new RadioButton(this);
        TextView ask = new TextView(this);
        ask.setText(tr("The selected text is:","Zaznaczony fragment to:"));
        ask.setPadding(0,PlusUi.dp(this,8),0,0);
        form.addView(ask);
        LinearLayout row = new LinearLayout(this);
        String[] ids = {"learn-amount","learn-payee","learn-account"};
        for (int i = 0; i < 3; i++) {
            final int which = i;
            Button b = PlusUi.style(new Button(this), false);
            b.setText(names[i]);
            b.setPadding(PlusUi.dp(this,4),PlusUi.dp(this,8),PlusUi.dp(this,4),PlusUi.dp(this,8));
            PlusUi.id(b,ids[i]);
            b.setOnClickListener(v -> {
                int a = text.getSelectionStart(), z = text.getSelectionEnd();
                if (a < 0 || a == z) { info(tr("Select a part of the text first.","Najpierw zaznacz fragment treści.")); return; }
                picks[which] = new AlertLearn.Pick(a,z);
                if (which == 1) payeeFromTitle[0] = false;
                if (which == 0) {
                    // "+10,00" is money in and "-10,00" money out, also when only the number was selected.
                    int first = picks[0].start;
                    String sign = body.substring(Math.max(0,first - 1),first + 1);
                    if (sign.contains("+")) direction.check(in.getId());
                    else if (sign.contains("-") || sign.contains("−")) direction.check(out.getId());
                }
                // Drop the selection, so the next long press selects a new word.
                android.text.Selection.setSelection(text.getText(),z);
                show.run();
            });
            LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(0,-2,1f);
            if (i > 0) place.setMarginStart(PlusUi.dp(this,6));
            row.addView(b,place);
        }
        form.addView(row);
        direction.setOrientation(LinearLayout.HORIZONTAL);
        out.setText(tr("Expense","Wydatek"));
        out.setId(android.view.View.generateViewId());
        in.setText(tr("Income","Wpływ"));
        in.setId(android.view.View.generateViewId());
        direction.addView(out,new RadioGroup.LayoutParams(0,-2,1f));
        direction.addView(in,new RadioGroup.LayoutParams(0,-2,1f));
        direction.check(guess.income ? in.getId() : out.getId());
        form.addView(direction);
        sameTitle.setText(tr("The title is always the same","Tytuł jest zawsze taki sam"));
        sameTitle.setChecked(!title.isEmpty());
        form.addView(sameTitle);
        if (!title.isEmpty()) {
            Button byTitle = PlusUi.style(new Button(this), false);
            byTitle.setText(tr("Payee = notification title","Płatnik = tytuł powiadomienia"));
            byTitle.setOnClickListener(v -> {
                payeeFromTitle[0] = true;
                picks[1] = null;
                sameTitle.setChecked(false);
                show.run();
            });
            form.addView(byTitle);
        }
        ScrollView scroll = dialogScroll(0.68f);
        scroll.addView(form);
        editor(tr("Learn from a notification","Naucz z powiadomienia"),scroll,() -> {
            if (picks[1] == null && !payeeFromTitle[0]) throw new JSONException(tr("Mark the payee or choose the title.","Zaznacz płatnika albo wybierz tytuł."));
            AlertLearn.Learned learned = AlertLearn.learn(title,!sameTitle.isChecked(),body,kind,picks[0],picks[1],picks[2],
                direction.getCheckedRadioButtonId() == in.getId());
            AlertProfile.Hit h = learned.hit;
            new PlusTheme.Plain(this).setTitle(tr("The rule reads","Reguła odczytuje"))
                .setMessage(("in".equals(h.direction) ? "+" : "−") + h.amount + " " + h.currency + "\n" + h.payee
                    + (h.account.isEmpty() ? "" : "\n" + tr("Account","Konto") + " · " + h.account)
                    + "\n\n" + tr("Save it? Later notifications of the same layout will be recognized.",
                    "Zapisać? Kolejne powiadomienia o tym samym układzie będą rozpoznawane."))
                .setNegativeButton(tr("Edit","Popraw"),null)
                .setPositiveButton(tr("Save rule","Zapisz regułę"),(d,n) -> {
                    try { learnSave(pkg,label,learned.rule,payeeFromTitle[0] ? "" : h.payee); } catch (Exception e) { problem(e); }
                }).show();
        });
    }

    /** Amount green, payee blue, account grey: readable on both themes behind dark text. */
    private static final int[] MARK_COLORS = {0x6643A047, 0x661E88E5, 0x66909090};

    private static String part(String body, AlertLearn.Pick p) {
        return p == null ? "—" : tr("“","„") + body.substring(p.start,p.end).trim() + "”";
    }

    private void learnSave(String pkg, String label, JSONObject rule, String payee) throws JSONException {
        if (store.contains("profile/" + pkg)) {
            JSONObject copy = new JSONObject(profile(pkg).data.toString());
            JSONArray rules = copy.getJSONArray("rules");
            if (rules.length() >= 32) throw new JSONException(tr("A profile has at most 32 rules.","Profil ma najwyżej 32 reguły."));
            rules.put(rule);
            save(copy,false);
        } else {
            // Checked on its own example: the new profile starts switched on and keeps its operations in the drawer.
            JSONObject created = new JSONObject().put("version",1).put("name",label).put("package",pkg).put("rules",new JSONArray().put(rule));
            new AlertProfile(created.toString());
            store.edit().putString("profile/" + pkg,created.toString()).putBoolean("on/" + pkg,true).putBoolean("inbox/" + pkg,true).remove(CONFIRM + pkg).apply();
            AlertProfileListener.clear(pkg);
            details(pkg);
        }
        int handled = UnknownAlerts.prune(this,profile(pkg));
        String moved = handled == 0 ? "" : tr("Recognized notifications moved to the expenses in “To review”: ","Rozpoznane powiadomienia przeniesiono do wydatków w „Do przejrzenia”: ") + handled;
        // The name read from the example usually is not the budget payee ("MOBILE-TRAFFIC-DATA SP. Z O. O." → ZTM):
        // ask now, while it is on screen, unless a payee rule already covers it.
        if (payee != null && !payee.trim().isEmpty() && PayeeRules.find(payee, RuleDialog.load(this)) == null) {
            RuleDialog.offer(this, payee.trim(), () -> offerShare(pkg,moved));
            return;
        }
        offerShare(pkg,moved);
    }

    /** Pref key: the user does not want to be asked about the catalog after learning a rule. */
    static final String ASK_SHARE_OFF = "ask-share-off";

    /**
     * After a rule learned from a real notification: the most useful moment to send the layout to the catalog,
     * because nobody else has this bank's example yet. Nothing leaves the phone here; "Show and send…" opens the
     * same preview of the masked text as "Share or save the profile…".
     */
    private void offerShare(String pkg, String moved) {
        if (store.getBoolean(ASK_SHARE_OFF,false)) {
            info(tr("Rule saved.","Reguła zapisana.") + (moved.isEmpty() ? "" : " " + moved));
            return;
        }
        String text = (moved.isEmpty() ? "" : moved + "\n\n")
            + tr("Other people with this bank app could use the same layout. Send the profile to the project catalog? "
                + "First you will see the exact text: amounts, shops and accounts are masked.",
                "Inne osoby z tą aplikacją banku mogą skorzystać z tego układu. Wysłać profil do katalogu projektu? "
                + "Najpierw zobaczysz dokładny tekst: kwoty, sklepy i konta są zamaskowane.");
        new PlusTheme.Plain(this)
            .setTitle(tr("Rule saved","Reguła zapisana"))
            .setMessage(text)
            .setPositiveButton(tr("Show and send…","Pokaż i wyślij…"),(d,w) -> {
                try { share(profile(pkg)); } catch (JSONException e) { problem(e); }
            })
            .setNeutralButton(tr("Don't ask again","Nie pytaj więcej"),(d,w) -> store.edit().putBoolean(ASK_SHARE_OFF,true).apply())
            .setNegativeButton(tr("Not now","Nie teraz"),null)
            .show();
    }

    private static JSONObject example() throws JSONException {
        return new JSONObject().put("title","Payment").put("body","any").put("direction","out").put("currency","PLN")
            .put("amount","Amount: {value}").put("payee","Merchant: {value}").put("sign","unsigned");
    }

    private void newProfile() {
        LinearLayout form = column();
        EditText name = field(form,tr("Profile name","Nazwa profilu"),"");
        EditText pkg = field(form,tr("Android package","Pakiet Androida"),"");
        Button pick = PlusUi.style(new Button(this), false);
        pick.setAllCaps(false);
        pick.setText(tr("Choose installed application","Wybierz zainstalowaną aplikację"));
        form.addView(pick);
        pick.setOnClickListener(v -> {
            List<ResolveInfo> apps = getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0);
            java.util.Collections.sort(apps, new ResolveInfo.DisplayNameComparator(getPackageManager())); // API 23: no List.sort
            List<String> labels = new ArrayList<>();
            for (ResolveInfo app : apps) labels.add(app.loadLabel(getPackageManager()) + "\n" + app.activityInfo.packageName);
            new PlusTheme.Plain(this).setItems(labels.toArray(new String[0]),(d,n) -> {
                pkg.setText(apps.get(n).activityInfo.packageName);
                if (name.length() == 0) name.setText(apps.get(n).loadLabel(getPackageManager()));
            }).show();
        });
        editor(tr("New profile","Nowy profil"),form,() -> {
            String id = pkg.getText().toString().trim();
            if (store.contains("profile/" + id)) throw new JSONException(tr("Package already has a profile","Pakiet ma już profil"));
            save(new JSONObject().put("version",1).put("name",name.getText().toString().trim()).put("package",id)
                .put("rules",new JSONArray().put(example())),true);
        });
    }

    private android.widget.Spinner choices(LinearLayout form, String label, String[] values, String[] labels, String current) {
        label(form,label);
        Spinner spinner = new Spinner(this);
        spinner.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,labels));
        spinner.setSelection(Math.max(0,Arrays.asList(values).indexOf(current)));
        form.addView(spinner);
        return spinner;
    }

    private void editRule(AlertProfile p, int index) {
        try {
            JSONObject rule = index < 0 ? example() : p.rules.getJSONObject(index);
            LinearLayout form = column();
            label(form,tr("Replace the variable part of a line with {value}. Leave optional fields empty.",
                "Zastąp zmienną część wiersza przez {value}. Pola opcjonalne możesz zostawić puste."));
            android.view.View[] inputs = new android.view.View[AlertProfile.FIELDS.length];
            String[][] options = new String[inputs.length][];
            for (int i = 0; i < inputs.length; i++) {
                String k = AlertProfile.FIELDS[i], value = rule.optString(k), title = tr(LABEL_EN[i],LABEL_PL[i]);
                String[] labels = null;
                if ("currency".equals(k)) {
                    AutoCompleteTextView input = (AutoCompleteTextView)field(form,title,value);
                    input.setThreshold(1);
                    input.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_dropdown_item_1line,AlertMoney.codes()));
                    Button browse = PlusUi.style(new Button(this), false);
                    browse.setAllCaps(false);
                    browse.setText(tr("Choose currency…","Wybierz walutę…"));
                    form.addView(browse);
                    browse.setOnClickListener(v -> {
                        String[] codes = AlertMoney.codes().toArray(new String[0]);
                        new PlusTheme.Plain(this).setTitle(title).setItems(codes,(d,n) -> input.setText(codes[n])).show();
                    });
                    inputs[i] = input;
                    continue;
                } else if ("digits".equals(k)) {
                    options[i] = new String[]{"auto","0","1","2","3","4"};
                    labels = new String[]{tr("Automatic","Automatycznie"),"0","1","2","3","4"};
                } else if ("decimal".equals(k)) {
                    options[i] = new String[]{"auto",".",","};
                    labels = new String[]{tr("Automatic","Automatycznie"),".",","};
                } else if ("body".equals(k)) {
                    options[i] = AlertProfile.BODIES;
                    labels = new String[]{tr("All text variants","Wszystkie warianty"),tr("Short text","Krótki tekst"),tr("Expanded text","Rozwinięty tekst"),tr("Text lines","Wiersze tekstu"),tr("Subtext","Podtekst")};
                } else if ("direction".equals(k)) {
                    options[i] = new String[]{"out","in"};
                    labels = new String[]{tr("Expense","Wydatek"),tr("Income","Wpływ")};
                } else if ("sign".equals(k)) {
                    options[i] = new String[]{"unsigned","positive","negative","any"};
                    labels = new String[]{tr("Without sign","Bez znaku"),"+","−",tr("Any","Dowolny")};
                }
                inputs[i] = labels == null ? field(form,title,value) : choices(form,title,options[i],labels,value);
            }
            if (index >= 0 && p.rules.length() > 1) {
                Button remove = PlusUi.style(new Button(this), false);
                remove.setAllCaps(false);
                remove.setText(tr("Remove this rule","Usuń tę regułę"));
                form.addView(remove);
                remove.setOnClickListener(v -> confirm(tr("Remove this rule?","Usunąć tę regułę?"),rule.optString("title"),() -> {
                    try { JSONObject copy = new JSONObject(p.data.toString()); copy.getJSONArray("rules").remove(index); save(copy,false);
                        if (form.getTag() instanceof AlertDialog) ((AlertDialog)form.getTag()).dismiss();
                    } catch (Exception e) { problem(e); }
                }));
            }
            ScrollView scroll = dialogScroll();
            scroll.addView(form);
            form.setTag(editor(tr("Recognition rule","Reguła rozpoznawania"),scroll,() -> {
                // Start from the stored rule so keys the form does not show (the masked "example") survive an edit.
                JSONObject updated = new JSONObject(rule.toString());
                for (int i = 0; i < inputs.length; i++) {
                    String value = options[i] == null ? ((EditText)inputs[i]).getText().toString().trim()
                        : options[i][((Spinner)inputs[i]).getSelectedItemPosition()];
                    updated.remove(AlertProfile.FIELDS[i]);
                    if (!value.isEmpty()) updated.put(AlertProfile.FIELDS[i],value);
                }
                JSONObject copy = new JSONObject(p.data.toString());
                copy.getJSONArray("rules").put(index < 0 ? p.rules.length() : index,updated);
                save(copy,false);
            }));
        } catch (Exception e) { problem(e); }
    }

    private void test(AlertProfile p) {
        LinearLayout form = column();
        EditText title = field(form,tr("Android title","Tytuł z Androida"),p.rules.optJSONObject(0).optString("title"));
        EditText body = field(form,tr("Sample transaction text","Przykładowa treść operacji"),"");
        body.setSingleLine(false);
        body.setMinLines(3);
        Spinner kind = choices(form,tr("Paste into field","Wklej jako pole"),AlertProfile.BODIES,
            new String[]{tr("Try all","Wypróbuj wszystkie"),"text","bigText","textLines","subText"},"any");
        editor(tr("Try without saving","Próba bez zapisu"),form,() -> {
            String[] bodies = {"","","",""};
            int selected = kind.getSelectedItemPosition();
            if (selected == 0) Arrays.fill(bodies,body.getText().toString());
            else bodies[selected - 1] = body.getText().toString();
            message(tr("Result","Wynik"),results(p.readAll(new String[]{title.getText().toString()},bodies)));
        });
    }

    /** One block per payment: a notification with interest and capital shows both. */
    private String results(List<AlertProfile.Hit> hits) {
        if (hits.isEmpty()) return result(null);
        StringBuilder out = new StringBuilder();
        for (AlertProfile.Hit h : hits) {
            if (out.length() > 0) out.append("\n\n");
            out.append(result(h));
        }
        return out.toString();
    }

    private String result(AlertProfile.Hit h) {
        if (h == null) return tr("No unambiguous match. Check the title, currency, templates and sign.","Brak jednoznacznego wyniku. Sprawdź tytuł, walutę, wzory i znak.");
        return ("in".equals(h.direction) ? "+":"−") + h.amount + " " + h.currency + "\n" + h.payee
            + (h.account.isEmpty() ? "" : "\n" + tr("Account","Konto") + " · " + h.account)
            + (h.memo.isEmpty() ? "" : "\n" + h.memo) + (h.date.isEmpty() ? "" : "\n" + PlusUi.day(h.date))
            + AlertMappings.preview(this,selected,h);
    }

    private void inspect(AlertProfile p) {
        AlertProfileListener.Sample s = AlertProfileListener.sample(p.source);
        StringBuilder text = new StringBuilder();
        if (s != null) {
            if (s.titles != null) {
                String[] fields = {"title","title.big","text","bigText","textLines","subText"};
                String[] values = {s.titles[0],s.titles[1],s.bodies[0],s.bodies[1],s.bodies[2],s.bodies[3]};
                for (int i = 0; i < fields.length; i++) if (!values[i].isEmpty()) text.append(fields[i]).append("\n").append(values[i]).append("\n\n");
            }
            text.append(results(s.hits));
        } else text.append(tr("No recent sample.","Brak ostatniej próbki."));
        text.append("\n\n").append(tr("Capture the next notification from this app to see its Android fields for five minutes.",
            "Przechwyć kolejne powiadomienie tej aplikacji, aby przez pięć minut zobaczyć jego pola Androida."));
        AlertDialog.Builder box = new PlusTheme.Plain(this).setTitle(tr("Received fields","Odebrane pola")).setMessage(text)
            .setNegativeButton(tr("Cancel", "Anuluj"),null);
        if (enabled(p.source) && AlertProfileListener.connected) box.setPositiveButton(tr("Capture next","Przechwyć kolejne"),(d,n) -> {
            AlertProfileListener.request(p.source);
            info(tr("Waiting for one notification","Oczekiwanie na jedno powiadomienie"));
        });
        box.show();
    }

    /**
     * A scrolling dialog body at most [part] (55%) of the screen high. On the Material theme a long custom view (the shared
     * profile's JSON) otherwise grows past the screen and pushes the dialog's buttons out of reach.
     */
    ScrollView dialogScroll() { return dialogScroll(0.55f); }

    ScrollView dialogScroll(float part) {
        final int max = (int) (getResources().getDisplayMetrics().heightPixels * part);
        return new ScrollView(this) {
            @Override protected void onMeasure(int widthSpec, int heightSpec) {
                int mode = MeasureSpec.getMode(heightSpec);
                int size = MeasureSpec.getSize(heightSpec);
                int limit = mode == MeasureSpec.UNSPECIFIED ? max : Math.min(size, max);
                super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(limit, MeasureSpec.AT_MOST));
            }
        };
    }

    void page(String title) {
        setTitle(title);
        ScrollView scroll = new ScrollView(this);
        list = column();
        scroll.addView(list);
        setContentView(scroll);
    }
    LinearLayout column() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        int px = Math.round(14 * getResources().getDisplayMetrics().density);
        col.setPadding(px,px,px,px);
        return col;
    }
    void heading(String text) { TextView v = label(list,text); v.setTextSize(20); }
    void note(String text) { label(list,text); }
    private TextView label(LinearLayout parent, String text) {
        TextView v = new TextView(this);
        v.setText(text);
        parent.addView(v);
        return v;
    }
    EditText field(LinearLayout parent, String hint, String value) {
        label(parent,hint);
        AutoCompleteTextView input = new AutoCompleteTextView(this);
        input.setSingleLine(true);
        input.setText(value);
        parent.addView(input);
        return input;
    }
    void action(String text, Runnable run) {
        Button b = PlusUi.style(new Button(this), false);
        b.setAllCaps(false);
        b.setText(text);
        b.setOnClickListener(v -> run.run());
        list.addView(b);
    }
    interface Change { void run() throws Exception; }
    private AlertDialog editor(String title, android.view.View form, Change change) {
        // A long form (seven fields of the bank rules) must not push OK off the screen or under the keyboard.
        if (!(form instanceof ScrollView)) {
            ScrollView scroll = dialogScroll();
            scroll.addView(form);
            form = scroll;
        }
        AlertDialog box = new PlusTheme.Plain(this).setTitle(title).setView(form)
            .setNegativeButton(tr("Cancel", "Anuluj"),null).setPositiveButton("OK",null).create();
        box.show();
        box.getButton(-1).setOnClickListener(v -> {
            try { change.run(); box.dismiss(); } catch (Exception e) { problem(e); }
        });
        return box;
    }
    private void confirm(String title, String detail, Runnable run) {
        new PlusTheme.Plain(this).setTitle(title).setMessage(detail).setPositiveButton("OK",(d,i) -> run.run())
            .setNegativeButton(tr("Cancel", "Anuluj"),null).show();
    }
    private void message(String title, String text) { new PlusTheme.Plain(this).setTitle(title).setMessage(text).setPositiveButton("OK",null).show(); }
    void problem(Exception error) { message(tr("Check settings or file","Sprawdź ustawienia lub plik"),error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage()); }
    void info(String text) { Toast.makeText(this,text,Toast.LENGTH_LONG).show(); }
}
