package org.classicbudget.patch;

import android.Manifest;
import android.app.Activity;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.*;
import java.io.File;
import java.util.*;

/** "Plus settings" ("Ustawienia Plus"): local settings of the optional modules. Today: account suggestions. */
public class PlusSettingsActivity extends PlusScreen {
    private static final int LOCATION_PERMISSION = 102;
    private static final String USE_GPS = "useGps";
    private CheckBox gpsPayees;
    /** Language of our screens: English unless Polish is chosen in Plus settings (PlusLang). */
    static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
    SharedPreferences prefs;

    protected boolean rulesOnly() { return false; }

    protected void onCreate(Bundle state) {
        super.onCreate(state);
        PlusUi.bar(this);
        String title = tr("Plus settings", "Ustawienia Plus");
        int version = getResources().getIdentifier("cb_plus_bundle_version", "string", getPackageName());
        setTitle(version == 0 ? title : title + " · " + getString(version));
        // §160: opened by a registration stopped at A–Z; only the choice dialog, no budget page (none is open yet).
        if ("new".equals(getIntent().getStringExtra("takeover"))) {
            setContentView(new LinearLayout(this));
            DeviceTakeover.chooseForNewDevice(this);
            return;
        }
        // Opened when a letter recovery was refused: only the explanation dialog.
        if ("refused".equals(getIntent().getStringExtra("takeover"))) {
            setContentView(new LinearLayout(this));
            DeviceTakeover.explainRefusal(this);
            return;
        }
        if ("registrationNotice".equals(getIntent().getStringExtra("takeover"))) {
            setContentView(new LinearLayout(this));
            DeviceTakeover.explainRegistrationNotice(this);
            return;
        }
        prefs = getSharedPreferences(AccountSuggest.PREFS, 0);
        LinearLayout empty = new LinearLayout(this);
        int edge = PlusUi.dp(this, 16);
        empty.setPadding(edge, 0, edge, 0);
        setContentView(empty);
        whenBudgetFree(empty, false, this::build);
    }

    private void build() {
        Bundle draft = getIntent().getBundleExtra(TransactionPayeeRule.DRAFT);
        if (rulesOnly() && draft != null) {
            if (TransactionPayeeRule.openBudget(this).equals(getIntent().getStringExtra(TransactionPayeeRule.BUDGET))) {
                int existing = exactRule(draft.getString("text"));
                editRule(existing, draft);
            } else finish();
            return;
        }
        final LinearLayout page = new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (12 * getResources().getDisplayMetrics().density); page.setPadding(pad, pad, pad, pad);
        if (rulesOnly() || "rules".equals(getIntent().getStringExtra("section"))) {
            setTitle(tr("Payee rules", "Reguły płatników"));
            rulePage(page);
            ScrollView rulesScroll = new ScrollView(this);
            rulesScroll.addView(page);
            setContentView(rulesScroll);
            return;
        }
        note(page, tr("Changes are saved at once; there is nothing to confirm. \"Restore defaults\" is at the bottom.", "Zmiany zapisują się od razu, nie trzeba niczego zatwierdzać. „Przywróć domyślne” jest na dole."));
        LinearLayout layout;
        layout = group(page, tr("Budget and bank", "Budżet i bank"), true);
        if (SyncStatusActivity.available(this)) {
            shortcut(layout,tr("Sync status","Stan synchronizacji"),"plus-sync-status","org.classicbudget.patch.SyncStatusActivity");
        } else {
            shortcut(layout,tr("Sync conflicts","Konflikty synchronizacji"),"plus-conflicts","org.classicbudget.patch.ConflictReviewActivity");
        }
        android.content.Intent sw = new android.content.Intent().setClassName(getPackageName(), "org.classicbudget.patch.SyncSwitchActivity");
        if (BackendSelector.hasActivity(this, SyncSwitchActivity.class)) {
            boolean alternate = BackendSelector.alternateBackends(this);
            String backend = BackendSelector.chosen();
            String registers = tr("Connecting another budget registers this phone in it.",
                "Połączenie innego budżetu rejestruje w nim ten telefon.");
            if (!PlusEdition.TEST_ONLY && (backend == null || BackendSelector.DROPBOX.equals(backend))) {
                link(layout, tr("Dropbox folder", "Folder Dropbox"), alternate ? null : registers, "plus-dropbox-folder",
                    () -> startActivity(SyncSwitchActivity.dropboxFolderIntent(this)));
            }
            if (alternate) link(layout, tr("Change sync method", "Zmień synchronizację"), registers, "plus-switch-sync", () -> startActivity(sw));
        }
        if (BackendSelector.hasActivity(this,EnableBankingActivity.class)) {
            shortcut(layout,tr("Bank transactions","Operacje z banku"),"plus-enable-banking",EnableBankingActivity.class.getName());
            shortcut(layout,tr("To review","Do przejrzenia"),"plus-notification-inbox",NotificationReviewActivity.class.getName());
        }
        if (BackendSelector.hasActivity(this, AlertProfilesActivity.class))
            shortcut(layout,tr("Notification profiles","Profile powiadomień"),"plus-alert-profiles",AlertProfilesActivity.class.getName());
        layout = group(page, tr("Entering transactions", "Wpisywanie transakcji"), true);
        // Payee rules left the overflow menu in 076 (destinations moved to the drawer); this is their entry now.
        link(layout, tr("Payee rules", "Reguły płatników"), null, "settings-payee-rules",
            () -> startActivity(new android.content.Intent(this, PayeeRulesActivity.class)));
        // Notifications and Enable Banking add their own rules (bank names, transfers, bank accounts): one place for them.
        if (BackendSelector.hasActivity(this, AlertProfilesActivity.class)) link(layout, tr("Payees and accounts", "Płatnicy i konta"),
            tr("Bank names, transfer rules and bank accounts (notifications, Enable Banking)", "Nazwy z banku, reguły transferów i rachunki banku (powiadomienia, Enable Banking)"),
            "settings-payees-accounts", () -> startActivity(new android.content.Intent(this, AlertProfilesActivity.class).putExtra(AlertProfilesActivity.EXTRA_MAPPINGS, true)));
        String places = tr("Payee places (GPS)…", "Miejsca płatników (GPS)…");
        shortcut(layout, tr("Payee places (GPS)", "Miejsca płatników (GPS)"), places, "org.classicbudget.patch.PayeePlacesActivity");
        layout=section(page,"suggestions",tr("Account suggestions","Podpowiadanie kont"),tr("Default account and payee suggestions","Konto domyślne i podpowiedzi płatników"));
        note(layout, tr("These settings apply to this phone only. They do not change the budget or other devices.", "Ustawienia dotyczą tylko tego telefonu. Nie zmieniają budżetu ani innych urządzeń."));
        SharedPreferences display = getSharedPreferences(Display.PREFS, 0);
        CheckBox ruleStatus = new CheckBox(this);
        ruleStatus.setText(tr("Show when a payee rule fills a field", "Pokazuj, gdy reguła płatnika uzupełni pole"));
        PlusUi.id(ruleStatus, "suggestion-source-icons");
        ruleStatus.setChecked(display.getBoolean(SuggestionSource.SHOW_RULE_STATUS, true));
        ruleStatus.setOnCheckedChangeListener((button, on) -> display.edit().putBoolean(SuggestionSource.SHOW_RULE_STATUS, on).apply());
        layout.addView(ruleStatus);
        addGpsPayeeSetting(layout);
        modes(layout, "payee_mode", tr("Account after choosing a payee", "Konto po wybraniu płatnika"), new String[]{
            tr("Original: last account used with this payee, by anyone", "Oryginalnie: ostatnie konto z tym płatnikiem, ktokolwiek je wpisał"),
            tr("Prefer my entries: last account I used with this payee, otherwise the last account used with it by anyone (scheduled transactions are not my entries)", "Preferuj moje wpisy: ostatnie konto, którego ja użyłem z tym płatnikiem, a gdy go brak, ostatnie konto z tym płatnikiem (zlecenia stałe nie są moimi wpisami)"),
            tr("My entries and my accounts only: as above, and accounts outside “My accounts” are never suggested", "Moje wpisy i tylko moje konta: jak wyżej, a konta spoza listy „Moje konta” nigdy nie są podpowiadane")});
        modes(layout, "default_mode", tr("Default account of a new transaction", "Konto domyślne nowej transakcji"), new String[]{
            tr("Original: account of the last transaction in the budget", "Oryginalnie: konto ostatniej transakcji w budżecie"),
            tr("Last account I used (scheduled transactions are skipped)", "Ostatnie konto, którego ja użyłem (bez zleceń stałych)"),
            tr("My last account, skipping accounts outside “My accounts”", "Ostatnie moje konto, z pominięciem kont spoza listy „Moje konta”")});
        layout=section(page,"accounts",tr("My accounts","Moje konta"),tr("Accounts this phone may suggest","Konta podpowiadane na tym telefonie"));
        note(layout, tr("Untick accounts this phone should not suggest (e.g. your partner's). You can still pick them by hand.", "Odznacz konta, których ten telefon ma nie podpowiadać (np. konta partnera). Nadal można je wybrać ręcznie."));
        accounts(layout);
        group(page, tr("Look and alerts", "Wygląd i alerty"), false);
        layout = section(page, "reports", tr("Reports", "Raporty"), tr("Optional reports in the report tabs", "Dodatkowe raporty na pasku"));
        reportVisibility(layout, "upcoming", tr("Upcoming", "Nadchodzące"));
        reportVisibility(layout, "person", tr("Devices", "Urządzenia"));
        reportVisibility(layout, "analysis", tr("Budget analysis", "Analiza budżetu"));
        reportVisibility(layout, "comparison", tr("Comparison", "Porównanie"));
        note(layout, tr("Ticked reports have a tab next to Categories, Payees and the others. Devices shows who edited a transaction last, not who spent the money.",
            "Zaznaczone raporty mają zakładkę obok Kategorii, Płatników i pozostałych. Urządzenia pokazują, kto ostatnio edytował transakcję, a nie kto wydał pieniądze."));
        layout=section(page,"display",tr("Display","Wygląd"),tr("Theme, animations and balance messages","Motyw, animacje i komunikaty salda"));
        choice(layout, Display.DARK, tr("Dark theme", "Ciemny motyw"), Display.dark(this), new String[][]{
            {Display.SYSTEM, tr("Follow the phone", "Jak w telefonie")}, {Display.ON, tr("Always dark", "Zawsze ciemny")}, {Display.OFF, tr("Off (light)", "Wyłączony (jasny)")}});
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            choice(layout, PlusTheme.DARK_STYLE, tr("Dark theme style", "Styl ciemnego motywu"), PlusTheme.darkStyle(this),
                new String[][]{{PlusTheme.GRAY, tr("Gray", "Szary")}, {PlusTheme.BLACK, tr("Black (OLED)", "Czarny (OLED)")}});
        }
        note(layout, tr("Uses Android's built-in dark rendering (Android 10+, like Darq). \"Always dark\" and \"Off\" need Android 12+.", "Wbudowane ciemne renderowanie Androida (Android 10+, jak Darq). „Zawsze ciemny” i „Wyłączony” wymagają Androida 12+."));
        choice(layout, Display.MOTION, tr("Screen transitions", "Przejścia ekranów"), Display.animations(this) ? Display.ON : Display.OFF, new String[][]{
            {Display.OFF, tr("Off (no jump)", "Wyłączone (bez skoku)")}, {Display.ON, tr("Original animations", "Oryginalne animacje")}});
        choice(layout, Display.BALANCE_TOAST, tr("Category balance after saving", "Saldo kategorii po zapisie"), Display.balanceToast(this), new String[][]{
            {Display.ABOVE, tr("Above the Add button (button stays usable)", "Nad przyciskiem dodawania (przycisk działa)")},
            {Display.ORIGINAL, tr("Original (replaces the button for ~3 s)", "Oryginalnie (zastępuje przycisk na ~3 s)")}, {Display.OFF, tr("Off", "Wyłączone")}});
        choice(layout, PlusMenu.BUTTON, tr("Plus button on the budget screen", "Przycisk Plus na ekranie budżetu"),
            PlusMenu.buttonOn(this) ? PlusMenu.ON : PlusMenu.OFF, new String[][]{
            {PlusMenu.ON, tr("On: button bottom right, hides while scrolling", "Włączony: przycisk w prawym dolnym rogu, chowa się przy przewijaniu")},
            {PlusMenu.OFF, tr("Off: Budgeting, Reports, Scheduled transactions, Payee rules and Search transactions in the ⋮ menu", "Wyłączony: Budżetowanie, Raporty, Zlecenia stałe, Reguły płatników i Szukaj transakcji w menu ⋮")}});
        choice(layout,"entry_layout",tr("Transaction form","Formularz transakcji"),getSharedPreferences(Display.PREFS,0).getString("entry_layout","original"),new String[][]{{"original",tr("Original","Oryginalny")},{"compact",tr("Compact amount · show payee, category and account","Kompaktowa kwota · pokaż płatnika, kategorię i konto")}});
        note(layout,tr("Compact layout uses the original keypad and save action. Small windows keep the original layout.","Układ kompaktowy zachowuje oryginalną klawiaturę i zapis. W małych oknach pozostaje oryginalny układ."));
        layout=section(page,"alerts",tr("Alerts","Alerty"),tr("Budget opening alerts","Alerty przy otwarciu budżetu"));
        final SharedPreferences rp = getSharedPreferences("cb-plus-reports", 0);
        CheckBox alerts = new CheckBox(this); alerts.setText(tr("Show overspent categories when the budget opens (once a day)", "Pokazuj przekroczone kategorie przy otwarciu budżetu (raz dziennie)"));
        PlusUi.id(alerts, "alerts-toggle"); alerts.setChecked(Alerts.enabled(this));
        alerts.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { public void onCheckedChanged(CompoundButton b, boolean on) { rp.edit().putString("alerts", on ? "on" : "off").apply(); } });
        layout.addView(alerts);
        layout = section(page,"language","Language / Język",tr("Language of Plus screens","Język ekranów Plus"));
        RadioGroup lang = new RadioGroup(this);
        String[][] langs = {{PlusLang.SYSTEM, tr("Automatic (phone or budget)", "Automatycznie (telefon lub budżet)")},
            {PlusLang.EN, "English"}, {PlusLang.PL, "Polski"}};
        for (final String[] l : langs) {
            RadioButton b = new RadioButton(this); b.setId(View.generateViewId()); b.setMinHeight((int) (44 * getResources().getDisplayMetrics().density)); b.setText(l[1]); PlusUi.id(b, "lang-" + l[0]);
            lang.addView(b); if (l[0].equals(PlusLang.choice())) b.setChecked(true);
            b.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                public void onCheckedChanged(CompoundButton v, boolean on) { if (on && !l[0].equals(PlusLang.choice())) { PlusLang.set(PlusSettingsActivity.this, l[0]); recreate(); } }
            });
        }
        layout.addView(lang);
        note(layout, tr("Applies to the screens added by Plus (sync choice, Plus settings, Reports). The original app, including its first screen and Settings, stays in English.", "Dotyczy ekranów dodanych przez Plus (wybór synchronizacji, Ustawienia Plus, Raporty). Oryginalna aplikacja, łącznie z pierwszym ekranem i Ustawieniami, zostaje po angielsku."));
        layout = group(page, tr("Phone and data", "Telefon i dane"), true);
        shortcut(layout, tr("Diagnostics", "Diagnostyka"), "plus-diagnostics", "org.classicbudget.patch.DiagnosticsActivity");
        layout=section(page,"devices",tr("Devices","Urządzenia"),tr("Names, my devices and account counts","Nazwy, moje urządzenia i liczniki kont"));
        devices(layout);
        layout = section(page, "backup", tr("Settings backup", "Kopia ustawień"), tr("Export or import a file", "Eksport lub import pliku"));
        note(layout, tr("The file contains Plus preferences, including payee rules, category goals, saved filters and local device names. Sync credentials, registrations and budget data stay on this phone.",
            "Plik zawiera ustawienia Plus, w tym reguły płatników, cele kategorii, zapisane filtry i lokalne nazwy urządzeń. Dane logowania, rejestracje i dane budżetu pozostają na telefonie."));
        backupButton(layout, "plus-export-settings", tr("Export settings…", "Eksportuj ustawienia…"), PlusSettingsBackup.EXPORT);
        backupButton(layout, "plus-import-settings", tr("Import settings…", "Importuj ustawienia…"), PlusSettingsBackup.IMPORT);
        layout=section(page,"reset",tr("Restore defaults","Przywróć domyślne"),tr("Reset local Plus preferences","Przywrócenie lokalnych ustawień Plus"));
        note(layout, tr("Language, display, alerts, account suggestions, my accounts and my devices go back to the original behavior. Payee rules are kept.", "Język, wygląd, alerty, podpowiadanie kont, moje konta i moje urządzenia wracają do zachowania oryginału. Reguły płatników zostają."));
        link(layout, tr("Restore defaults…", "Przywróć domyślne…"), null, "plus-reset", this::confirmReset);
        // Keep the screen at the top: otherwise the text field takes focus and scrolls to the bottom.
        page.setFocusableInTouchMode(true); page.setDescendantFocusability(android.view.ViewGroup.FOCUS_BEFORE_DESCENDANTS); page.requestFocus();
        final ScrollView scroll = new ScrollView(this); scroll.addView(page); setContentView(scroll);
    }

    private void backupButton(LinearLayout layout, String description, String label, int request) {
        link(layout, label, null, description, () -> PlusSettingsBackup.pick(this, request));
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null && data.getData() != null
            && (requestCode == PlusSettingsBackup.EXPORT || requestCode == PlusSettingsBackup.IMPORT)) {
            PlusSettingsBackup.fileSelected(this, requestCode, data.getData());
        }
    }

    private void addGpsPayeeSetting(LinearLayout layout) {
        gpsPayees = new CheckBox(this);
        gpsPayees.setText(tr("Nearby payees (GPS)", "Płatnicy w pobliżu (GPS)"));
        PlusUi.id(gpsPayees, "gps-payees");
        gpsPayees.setOnClickListener(view -> {
            boolean enabled = gpsPayees.isChecked();
            if (!enabled || gpsPermission()) {
                gpsPreferences().edit().putBoolean(USE_GPS, enabled).apply();
            } else {
                gpsPayees.setChecked(false);
                if (Build.VERSION.SDK_INT >= 23) {
                    requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION}, LOCATION_PERMISSION);
                }
            }
        });
        layout.addView(gpsPayees);
        refreshGpsPayees();
    }

    private SharedPreferences gpsPreferences() {
        return PreferenceManager.getDefaultSharedPreferences(this);
    }

    private boolean gpsPermission() {
        return checkCallingOrSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
            == android.content.pm.PackageManager.PERMISSION_GRANTED;
    }

    private void refreshGpsPayees() {
        if (gpsPayees != null) gpsPayees.setChecked(gpsPermission() && gpsPreferences().getBoolean(USE_GPS, false));
    }

    @Override protected void onResume() {
        super.onResume();
        refreshGpsPayees();
    }

    @Override public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(code, permissions, results);
        if (code != LOCATION_PERMISSION) return;
        if (gpsPermission()) {
            gpsPreferences().edit().putBoolean(USE_GPS, true).apply();
        } else {
            Toast.makeText(this, tr("Allow precise location in Android settings to see nearby payees.",
                "Zezwól na dokładną lokalizację w ustawieniach Androida, aby zobaczyć płatników w pobliżu."), Toast.LENGTH_LONG).show();
        }
        refreshGpsPayees();
    }

    void reportVisibility(LinearLayout layout, String kind, String label) {
        SharedPreferences reports = getSharedPreferences("cb-plus-reports", 0);
        CheckBox box = new CheckBox(this);
        box.setText(label);
        box.setMinHeight((int) (48 * getResources().getDisplayMetrics().density));
        PlusUi.id(box, "report-visible:" + kind);
        box.setChecked(reports.getBoolean("visible." + kind, false));
        box.setOnCheckedChangeListener((button, checked) -> reports.edit().putBoolean("visible." + kind, checked).apply());
        layout.addView(box);
    }

    void rulePage(LinearLayout layout) {
        note(layout, tr("When you choose a matching payee, the editor sets this account and/or category (first matching rule wins). Local to this phone.",
            "Po wybraniu pasującego płatnika edytor ustawia konto i/lub kategorię (wygrywa pierwsza pasująca reguła). Tylko na tym telefonie."));
        rulesBox = new LinearLayout(this);
        rulesBox.setOrientation(LinearLayout.VERTICAL);
        layout.addView(rulesBox);
        showRules();
        Button add = PlusUi.style(new Button(this), true);
        add.setText(tr("Add rule", "Dodaj regułę"));
        PlusUi.id(add, "rule-add");
        add.setOnClickListener(view -> addRule());
        layout.addView(add);
    }

    /** Radio list for one Display setting; the screen is recreated so the change is visible at once. */
    void choice(LinearLayout layout, final String key, String title, String current, String[][] options) {
        TextView t = new TextView(this); t.setText(title); t.setTextSize(16); t.setPadding(0, 16, 0, 0); layout.addView(t);
        RadioGroup group = new RadioGroup(this);
        for (final String[] o : options) {
            RadioButton b = new RadioButton(this); b.setId(View.generateViewId()); b.setMinHeight((int) (44 * getResources().getDisplayMetrics().density)); b.setText(o[1]); PlusUi.airy(b); PlusUi.id(b, key + "-" + o[0]);
            group.addView(b); if (o[0].equals(current)) b.setChecked(true);
            final String was = current;
            b.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                public void onCheckedChanged(CompoundButton v, boolean on) { if (on && !o[0].equals(was)) { Display.set(PlusSettingsActivity.this, key, o[0]); recreate(); } }
            });
        }
        layout.addView(group);
    }

    void header(LinearLayout layout, String text) { TextView t = new TextView(this); t.setText(text); t.setTextSize(19); t.setPadding(0, 28, 0, 6); layout.addView(t); }
    /** A named group of settings; with links, an open card for the ways to other screens. */
    LinearLayout group(LinearLayout page, String title, boolean links) {
        page.addView(PlusUi.groupLabel(this, title));
        if (!links) return null;
        LinearLayout card = PlusUi.card(this);
        card.setPadding(PlusUi.dp(this, 14), 0, PlusUi.dp(this, 14), 0);
        card.setClipToPadding(false);
        page.addView(card, PlusUi.cardParams(this));
        return card;
    }
    /** What is set in a closed section now, so that one sees it without opening; "" where there is nothing to say. */
    private String state(String key) {
        SharedPreferences ui = getSharedPreferences(Display.PREFS, 0);
        if ("language".equals(key)) return PlusLang.EN.equals(PlusLang.choice()) ? "English" : PlusLang.PL.equals(PlusLang.choice()) ? "Polski"
            : tr("Automatic", "Automatycznie") + (PlusLang.polish() ? " · Polski" : " · English");
        if ("alerts".equals(key)) return Alerts.enabled(this) ? tr("Overspent categories, once a day", "Przekroczone kategorie, raz dziennie") : tr("Off", "Wyłączone");
        if ("display".equals(key)) {
            String dark = Display.dark(this);
            String theme = Display.OFF.equals(dark) ? tr("Light theme", "Motyw jasny") : Display.ON.equals(dark) ? tr("Dark theme", "Motyw ciemny") : tr("Theme as in the phone", "Motyw jak w telefonie");
            if (!Display.OFF.equals(dark)) theme += PlusTheme.BLACK.equals(PlusTheme.darkStyle(this)) ? tr(" · black", " · czarny") : tr(" · gray", " · szary");
            return theme + ("compact".equals(ui.getString("entry_layout", "original")) ? tr(" · compact form", " · formularz kompaktowy") : "");
        }
        if ("reports".equals(key)) {
            SharedPreferences reports = getSharedPreferences("cb-plus-reports", 0);
            String[] kinds = {"upcoming", "person", "analysis", "comparison"};
            String[] names = {tr("Upcoming", "Nadchodzące"), tr("Devices", "Urządzenia"), tr("Budget analysis", "Analiza budżetu"), tr("Comparison", "Porównanie")};
            StringBuilder shown = new StringBuilder();
            for (int i = 0; i < kinds.length; i++) if (reports.getBoolean("visible." + kinds[i], false)) shown.append(shown.length() == 0 ? "" : ", ").append(names[i]);
            return shown.length() == 0 ? tr("No additional reports", "Bez dodatkowych raportów") : tr("Additional: ", "Dodatkowe: ") + shown;
        }
        if ("suggestions".equals(key)) {
            String mode = AccountSuggest.mode("payee_mode");
            return AccountSuggest.MY_ACCOUNTS.equals(mode) ? tr("My entries, my accounts only", "Moje wpisy, tylko moje konta")
                : AccountSuggest.MINE.equals(mode) ? tr("My entries first", "Najpierw moje wpisy") : tr("As in the original", "Jak w oryginale");
        }
        if ("accounts".equals(key)) {
            int skipped = prefs.getStringSet("excluded", Collections.<String>emptySet()).size();
            return skipped == 0 ? tr("All accounts are suggested", "Podpowiadane są wszystkie konta") : tr("Not suggested: ", "Bez podpowiadania: ") + skipped;
        }
        return "";
    }

    LinearLayout section(LinearLayout page,final String key,final String title,final String summary) {
        final SharedPreferences ui=getSharedPreferences("cb-plus-ui",0);
        final boolean requested = key.equals(getIntent().getStringExtra("section"));
        final String preference = "section_collapsed_" + key;
        final boolean[] collapsed = {!requested && ui.getBoolean(preference, true)};
        // A card per section: title and summary with ▸/▾ on the right, the settings inside the same card.
        final LinearLayout card = PlusUi.card(this);
        final LinearLayout heading = new LinearLayout(this);
        heading.setGravity(android.view.Gravity.CENTER_VERTICAL);
        heading.setPadding(PlusUi.dp(this, 14), PlusUi.dp(this, 12), PlusUi.dp(this, 12), PlusUi.dp(this, 12));
        PlusUi.id(heading, "settings-section:"+key);
        heading.setClickable(true);
        LinearLayout texts = new LinearLayout(this); texts.setOrientation(LinearLayout.VERTICAL);
        TextView name = new TextView(this); name.setText(title); name.setTextSize(16); name.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        name.setTextColor(AddonTheme.titleColor(this)); texts.addView(name);
        TextView sub = new TextView(this); sub.setText(summary); sub.setTextSize(12.5f); sub.setTextColor(PlusUi.secondary(this)); texts.addView(sub);
        heading.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
        final TextView arrow = new TextView(this); arrow.setTextSize(20); arrow.setTextColor(PlusUi.secondary(this)); heading.addView(arrow);
        android.util.TypedValue selectable = new android.util.TypedValue();
        if (getTheme().resolveAttribute(android.R.attr.selectableItemBackground, selectable, true)) heading.setBackgroundResource(selectable.resourceId);
        final View rule = new View(this); rule.setBackgroundColor(AddonTheme.dark(this) ? 0xFF2E3336 : 0xFFECEFF1);
        final LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(PlusUi.dp(this, 14), PlusUi.dp(this, 4), PlusUi.dp(this, 14), PlusUi.dp(this, 10));
        // The rows of link() reach the edges of the card; without this their "›" is cut.
        body.setClipToPadding(false);
        final Runnable refresh=new Runnable(){public void run(){
            boolean closed=collapsed[0];
            arrow.setText(closed ? "▸" : "▾");
            PlusUi.silent(arrow);
            PlusUi.opened(heading, !closed);
            String now = closed ? state(key) : "";
            sub.setText(now.isEmpty() ? summary : now);
            body.setVisibility(closed?View.GONE:View.VISIBLE);
            rule.setVisibility(closed?View.GONE:View.VISIBLE);
        }};
        heading.setOnClickListener(v -> {
            collapsed[0] = !collapsed[0];
            ui.edit().putBoolean(preference, collapsed[0]).apply();
            refresh.run();
            PlusUi.reveal(heading, body);
        });
        card.addView(heading, new LinearLayout.LayoutParams(-1, -2));
        card.addView(rule, new LinearLayout.LayoutParams(-1, 1));
        card.addView(body);
        page.addView(card, PlusUi.cardParams(this));
        refresh.run();
        if (requested) body.post(() -> {
            if (page.getParent() instanceof ScrollView) ((ScrollView) page.getParent()).smoothScrollTo(0, Math.max(0, card.getTop()));
        });
        return body;
    }
    /** A full-width "title / subtitle ›" row inside a section card (instead of a grey button). */
    View link(LinearLayout section, String title, String subtitle, String desc, Runnable action) {
        int before = section.getChildCount();
        View row = PlusUi.row(section, title, subtitle, null, 0, desc, action);
        int edge = -PlusUi.dp(this, 14);
        for (int i = before; i < section.getChildCount(); i++) {
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) section.getChildAt(i).getLayoutParams();
            params.setMarginStart(edge);
            params.setMarginEnd(edge);
            section.getChildAt(i).setLayoutParams(params);
        }
        return row;
    }
    void shortcut(LinearLayout section,String title,String desc,final String className) {
        shortcut(section, title, null, desc, className);
    }
    void shortcut(LinearLayout section,String title,String subtitle,String desc,final String className) {
        final android.content.Intent intent=new android.content.Intent().setClassName(getPackageName(),className);
        try{getPackageManager().getActivityInfo(intent.getComponent(),0);}catch(android.content.pm.PackageManager.NameNotFoundException absent){return;}
        link(section, title, subtitle, desc, () -> startActivity(intent));
    }

    void note(LinearLayout layout, String text) { TextView t = new TextView(this); t.setText(text); t.setTextSize(13); t.setTextColor(PlusUi.secondary(this)); t.setPadding(0, PlusUi.dp(this, 4), 0, PlusUi.dp(this, 4)); layout.addView(t); }

    void modes(LinearLayout layout, final String key, String title, String[] labels) {
        TextView t = new TextView(this); t.setText(title); t.setTextSize(16); t.setPadding(0, 16, 0, 0); layout.addView(t);
        final String[] values = {AccountSuggest.ORIGINAL, AccountSuggest.MINE, AccountSuggest.MY_ACCOUNTS};
        String current = AccountSuggest.mode(key);
        RadioGroup group = new RadioGroup(this);
        for (int i = 0; i < values.length; i++) {
            final String value = values[i];
            RadioButton b = new RadioButton(this); b.setId(View.generateViewId()); b.setMinHeight((int) (44 * getResources().getDisplayMetrics().density)); b.setText(labels[i]); PlusUi.airy(b); PlusUi.id(b, key + "-" + value);
            group.addView(b); if (value.equals(current)) b.setChecked(true);
            b.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                public void onCheckedChanged(CompoundButton v, boolean on) { if (on) prefs.edit().putString(key, value).apply(); }
            });
        }
        layout.addView(group);
    }

    /** Accounts of the local budgets on this phone (read only). */
    LinearLayout rulesBox;

    /** Database of the budget the original app has open ("lastBudget"); newest file only as fallback. */
    File currentDatabase() {
        String open = getSharedPreferences(getPackageName() + "_preferences", 0).getString("lastBudget", null);
        if (open != null && open.contains("#") && Arrays.asList(databaseList()).contains(open)) return getDatabasePath(open);
        File best = null;
        for (String name : databaseList()) {
            if (!name.contains("#") || name.endsWith("-journal") || name.endsWith("-wal") || name.endsWith("-shm")) continue;
            File f = getDatabasePath(name);
            if (best == null || f.lastModified() > best.lastModified()) best = f;
        }
        return best;
    }

    /** Pairs (guid, label) of open accounts or categories in the current local budget. */
    List<String[]> options(String sql) {
        List<String[]> out = new ArrayList<String[]>();
        File best = currentDatabase();
        if (best == null) return out;
        try {
            SQLiteDatabase db = SQLiteDatabase.openDatabase(best.getPath(), null, SQLiteDatabase.OPEN_READONLY);
            try { Cursor c = db.rawQuery(sql, null); try { while (c.moveToNext()) out.add(new String[]{c.getString(0), c.getString(1)}); } finally { c.close(); } }
            finally { db.close(); }
        } catch (RuntimeException ignored) { }
        return out;
    }
    static final String ACCOUNTS_SQL = "SELECT guid, name FROM accountTable WHERE deleted = 0 AND hidden = 0 ORDER BY name";
    // Visible categories only (hidden ones live under the "__Hidden__" master category, as the original editor filters them),
    // plus the two income categories, which have no master category.
    static final String CATEGORIES_SQL = "SELECT guid, label FROM ("
        + " SELECT c.guid, m.name || ': ' || c.name AS label, 0 AS g, m.sequence AS s1, c.sequence AS s2 FROM categoryTable c JOIN masterCategoryTable m ON m._id = c.masterCategoryId"
        + "  WHERE c.deleted = 0 AND m.deleted = 0 AND m.name != '__Hidden__' AND (m.guid IS NULL OR m.guid != 'MasterCategory/__Hidden__')"
        + " UNION ALL SELECT c.guid, c.guid, 1, 0, c._id FROM categoryTable c WHERE c.deleted = 0 AND c.masterCategoryId IS NULL AND c.guid IN ('Category/__ImmediateIncome__', 'Category/__DeferredIncome__')"
        + ") ORDER BY g, s1, s2";

    /** Readable names for the income categories (their stored name is internal). */
    List<String[]> categories() {
        List<String[]> out = options(CATEGORIES_SQL);
        for (String[] o : out) {
            if ("Category/__ImmediateIncome__".equals(o[1])) o[1] = tr("Income for this month", "Dochód na ten miesiąc");
            else if ("Category/__DeferredIncome__".equals(o[1])) o[1] = tr("Income for next month", "Dochód na następny miesiąc");
        }
        return out;
    }

    String labelOf(List<String[]> list, String guid) { for (String[] o : list) if (o[0].equals(guid)) return o[1]; return "?"; }

    /** The last removed rule and its place, until the screen is left: "Removed · Undo" instead of a question. */
    private org.json.JSONObject removedRule;
    private int removedAt;

    void showRules() {
        rulesBox.removeAllViews();
        final org.json.JSONArray rules = AccountSuggest.rules();
        List<String[]> accs = options(ACCOUNTS_SQL), cats = categories();
        // Cards and rows like Payees and accounts (12.12: a plain list whose ✕ removed a rule at once, without undo).
        LinearLayout card = PlusUi.card(this);
        if (removedRule != null) {
            final org.json.JSONObject back = removedRule;
            final int at = removedAt;
            PlusUi.row(card, tr("Removed “", "Usunięto „") + back.optString("text") + "”", tr("Tap to undo", "Dotknij, aby cofnąć"),
                tr("Undo", "Cofnij"), PlusUi.PILL_OK, "rule-undo", () -> {
                    org.json.JSONArray current = AccountSuggest.rules(), next = new org.json.JSONArray();
                    for (int k = 0; k <= current.length(); k++) {
                        if (k == Math.min(at, current.length())) next.put(back);
                        if (k < current.length()) next.put(current.opt(k));
                    }
                    prefs.edit().putString("rules", next.toString()).apply();
                    removedRule = null;
                    showRules();
                });
        }
        for (int i = 0; i < rules.length(); i++) {
            final int index = i; org.json.JSONObject r = rules.optJSONObject(i); if (r == null) continue;
            String what = tr("Payee ", "Płatnik ") + ("contains".equals(r.optString("match")) ? tr("contains ", "zawiera ") : tr("is ", "to ")) + tr("“", "„") + r.optString("text") + "”";
            List<String> to = new ArrayList<String>();
            if (r.optString("category").length() > 0) to.add(labelOf(cats, r.optString("category")));
            if (r.optString("account").length() > 0) to.add(labelOf(accs, r.optString("account")));
            LinearLayout row = PlusUi.row(card, what, "→ " + android.text.TextUtils.join(" · ", to), null, 0, "rule-" + i, () -> editRule(index));
            PlusUi.id(row, "rule-" + i);
        }
        if (rules.length() == 0 && removedRule == null) PlusUi.row(card, tr("No rules yet.", "Brak reguł."), null, null, 0, null, null);
        rulesBox.addView(card, PlusUi.cardParams(this));
    }

    void addRule() { editRule(-1); }

    static int position(List<String[]> list, String guid) { for (int i = 0; i < list.size(); i++) if (list.get(i)[0].equals(guid)) return i + 1; return 0; }

    /** Dialog for a new rule (index -1) or for editing rule `index` in place. */
    void editRule(final int index) { editRule(index, null); }

    private static int exactRule(String name) {
        org.json.JSONArray rules = AccountSuggest.rules();
        for (int i = 0; i < rules.length(); i++) {
            org.json.JSONObject rule = rules.optJSONObject(i);
            if (rule != null && "is".equals(rule.optString("match")) && rule.optString("text").equalsIgnoreCase(name)) return i;
        }
        return -1;
    }

    private void editRule(final int index, Bundle draft) {
        final List<String[]> accs = options(ACCOUNTS_SQL), cats = categories();
        final org.json.JSONObject old = index < 0 ? null : AccountSuggest.rules().optJSONObject(index);
        if (old != null) {   // a target that is now hidden or deleted stays selectable, so editing never drops it silently
            String a = old.optString("account"), c = old.optString("category");
            if (a.length() > 0 && position(accs, a) == 0) accs.add(new String[]{a, tr("(hidden or deleted account)", "(ukryte lub usunięte konto)")});
            if (c.length() > 0 && position(cats, c) == 0) cats.add(new String[]{c, tr("(hidden or deleted category)", "(ukryta lub usunięta kategoria)")});
        }
        // Material dialog and controls (14.12): the title, the line under it and the radio buttons were still Holo.
        PlusTheme.Alert builder = new PlusTheme.Alert(this);
        final android.content.Context ui = builder.getContext();
        LinearLayout f = new LinearLayout(ui); f.setOrientation(LinearLayout.VERTICAL); int pad = (int) (16 * getResources().getDisplayMetrics().density); f.setPadding(pad, 0, pad, 0);
        final EditText text = new EditText(ui); text.setSingleLine(true); text.setHint(tr("Payee or part of it", "Płatnik lub fragment")); PlusUi.id(text, "rule-text"); f.addView(text);
        final RadioGroup match = new RadioGroup(ui); match.setOrientation(LinearLayout.HORIZONTAL);
        RadioButton is = new RadioButton(ui); is.setId(View.generateViewId()); is.setText(tr("is", "to")); PlusUi.id(is, "rule-is"); match.addView(is);
        RadioButton contains = new RadioButton(ui); contains.setId(View.generateViewId()); contains.setText(tr("contains", "zawiera")); PlusUi.id(contains, "rule-contains"); match.addView(contains);
        if (old != null && "is".equals(old.optString("match"))) is.setChecked(true); else contains.setChecked(true);
        f.addView(match);
        final Choice acc = choice(f, tr("Account", "Konto"), accs, "rule-account");
        final Choice cat = choice(f, tr("Category", "Kategoria"), cats, "rule-category");
        if (old != null) {
            text.setText(old.optString("text")); text.setSelection(text.getText().length());
            acc.setSelection(position(accs, old.optString("account"))); cat.setSelection(position(cats, old.optString("category")));
        }
        if (draft != null) {
            text.setText(draft.getString("text"));
            text.setEnabled(false);
            match.setVisibility(View.GONE);
            is.setChecked(true);
            acc.setSelection(position(accs, draft.getString("account")));
            cat.setSelection(position(cats, draft.getString("category")));
        }
        final RadioButton isButton = is;
        String title = old == null ? tr("New payee rule", "Nowa reguła płatnika") : tr("Edit payee rule", "Edytuj regułę płatnika");
        String confirm = draft != null && old != null ? tr("Replace rule", "Zastąp regułę") : "OK";
        builder.setTitle(title).setView(f).setPositiveButton(confirm, null).setNegativeButton(tr("Cancel", "Anuluj"), null);
        if (old != null && draft == null) builder.setNeutralButton(tr("Remove", "Usuń"), (d, w) -> {
            org.json.JSONArray rules = AccountSuggest.rules(), next = new org.json.JSONArray();
            for (int k = 0; k < rules.length(); k++) if (k != index) next.put(rules.opt(k));
            prefs.edit().putString("rules", next.toString()).apply();
            removedRule = old;
            removedAt = index;
            if (rulesBox != null) showRules();
        });
        android.app.AlertDialog dialog = builder.create();
        if (draft != null) dialog.setOnDismissListener(d -> finish());
        dialog.setOnShowListener(d -> dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
                String s = text.getText().toString().trim(); int a = acc.position, c = cat.position;
                if (s.length() == 0 || (a == 0 && c == 0)) { Toast.makeText(PlusSettingsActivity.this, tr("Enter a payee and choose an account or a category.", "Wpisz płatnika i wybierz konto lub kategorię."), Toast.LENGTH_LONG).show(); return; }
                try {
                    org.json.JSONObject r = new org.json.JSONObject().put("match", isButton.isChecked() ? "is" : "contains").put("text", s)
                        .put("account", a == 0 ? "" : accs.get(a - 1)[0]).put("category", c == 0 ? "" : cats.get(c - 1)[0]);
                    org.json.JSONArray rules = AccountSuggest.rules();
                    if (index < 0 && rules.length() >= 200) {
                        Toast.makeText(this, tr("The payee rule limit is 200.", "Limit reguł płatników to 200."), Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (draft != null) {
                        // The explicit rule for this exact payee takes precedence over broader rules.
                        org.json.JSONArray next = new org.json.JSONArray().put(r);
                        for (int i = 0; i < rules.length(); i++) {
                            if (i != index) next.put(rules.opt(i));
                        }
                        rules = next;
                    } else if (index >= 0 && index < rules.length()) rules.put(index, r);
                    else rules.put(r);
                    prefs.edit().putString("rules", rules.toString()).apply();
                } catch (org.json.JSONException ignored) { return; }
                if (rulesBox != null) showRules();
                dialog.dismiss();
            }));
        dialog.show();
    }

    /** A picked option of the rule dialog: 0 = "(no change)", otherwise items index + 1 (as the spinner had). */
    static final class Choice {
        int position;
        TextView value;
        List<String> labels;

        void setSelection(int index) {
            position = index < 0 || index >= labels.size() ? 0 : index;
            value.setText(labels.get(position));
        }
    }

    /**
     * A label and a tappable value row in the Plus look, opening a searchable list (as the category list of the bank
     * review). Before 1.0.7-dev.7 these were plain Android spinners, the last old-style control of the rule dialog.
     */
    Choice choice(LinearLayout f, String title, List<String[]> items, String desc) {
        final android.content.Context ui = f.getContext();
        final Choice choice = new Choice();
        choice.labels = new ArrayList<String>();
        choice.labels.add(tr("(no change)", "(bez zmian)"));
        for (String[] o : items) choice.labels.add(o[1]);
        TextView label = new TextView(ui);
        label.setText(title);
        label.setTextSize(12);
        label.setTextColor(PlusUi.secondary(this));
        label.setPadding(0, PlusUi.dp(this, 12), 0, PlusUi.dp(this, 4));
        f.addView(label);
        LinearLayout row = new LinearLayout(ui);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setBackground(AddonTheme.cardSurface(ui));
        row.setPadding(PlusUi.dp(this, 12), PlusUi.dp(this, 10), PlusUi.dp(this, 12), PlusUi.dp(this, 10));
        PlusUi.id(row, desc);
        row.setClickable(true);
        choice.value = new TextView(ui);
        choice.value.setTextSize(15);
        choice.value.setTextColor(AddonTheme.titleColor(ui));
        row.addView(choice.value, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        TextView more = new TextView(ui);
        more.setText("›");
        PlusUi.silent(more);
        more.setTextSize(18);
        more.setTextColor(PlusUi.secondary(this));
        row.addView(more);
        f.addView(row);
        choice.setSelection(0);
        row.setOnClickListener(v -> pickChoice(title, choice));
        return choice;
    }

    private void pickChoice(String title, final Choice choice) {
        final List<Integer> shown = new ArrayList<Integer>();
        for (int i = 0; i < choice.labels.size(); i++) shown.add(i);
        PlusTheme.Alert builder = new PlusTheme.Alert(this);
        final android.content.Context ui = builder.getContext();
        LinearLayout box = new LinearLayout(ui);
        box.setOrientation(LinearLayout.VERTICAL);
        final EditText filter = new EditText(ui);
        filter.setHint(tr("Search", "Szukaj"));
        filter.setSingleLine(true);
        PlusUi.id(filter, "rule-search");
        box.addView(filter);
        final ArrayAdapter<String> adapter = new ArrayAdapter<String>(ui, android.R.layout.simple_list_item_1, new ArrayList<String>(choice.labels));
        android.widget.ListView list = new android.widget.ListView(ui);
        list.setAdapter(adapter);
        box.addView(list, PlusUi.shrinking(PlusUi.dp(this, 360)));
        final android.app.AlertDialog dialog = builder.setTitle(title).setView(box)
            .setNegativeButton(tr("Cancel", "Anuluj"), null).create();
        filter.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            public void afterTextChanged(android.text.Editable s) {
                // Without Polish letters and case: "jedz" finds "Jedzenie".
                String needle = PayeeRules.normalize(s.toString());
                shown.clear();
                adapter.clear();
                for (int i = 0; i < choice.labels.size(); i++) {
                    if (i == 0 || PayeeRules.normalize(choice.labels.get(i)).contains(needle)) {
                        shown.add(i);
                        adapter.add(choice.labels.get(i));
                    }
                }
                adapter.notifyDataSetChanged();
            }
        });
        list.setOnItemClickListener((parent, view, position, id) -> {
            dialog.dismiss();
            choice.setSelection(shown.get(position));
        });
        dialog.show();
    }

    void confirmReset() {
        new PlusTheme.Alert(this).setTitle(tr("Restore defaults?", "Przywrócić domyślne?"))
            .setMessage(tr("Payee rules are kept.", "Reguły płatników zostają."))
            .setPositiveButton(tr("Restore", "Przywróć"), new android.content.DialogInterface.OnClickListener() {
                public void onClick(android.content.DialogInterface d, int w) {
                    getSharedPreferences(Display.PREFS, 0).edit().clear().commit();   // language + display
                    getSharedPreferences(ReportData.PREFS, 0).edit().remove("alerts").remove("visible.upcoming").remove("visible.person").remove("visible.analysis").remove("visible.comparison").commit();
                    String rules = prefs.getString("rules", null);
                    SharedPreferences.Editor e = prefs.edit().clear(); if (rules != null) e.putString("rules", rules); e.commit();
                    Display.applyNightMode(PlusSettingsActivity.this);
                    recreate();
                }
            })
            .setNegativeButton(tr("Cancel", "Anuluj"), null).show();
    }

    /**
     * §157: how many device letters the budget uses. YNAB 4 for Windows sees only A–Z and the original
     * gives every new device the letter after the highest one, so the count of free letters matters.
     */
    void letters(LinearLayout layout, java.util.TreeSet<String> used) {
        int taken = used.size();
        String next = DeviceLetters.nextNew(used);
        // Plus fills gaps too (099), so every unused letter of A–Z is a place for a new device.
        int left = 26 - taken;
        String text = tr("Device letters: ", "Litery urządzeń: ") + tr(taken + " of 26 used", "zajęte " + taken + " z 26")
            + (next == null ? "" : tr(", next: ", ", następna: ") + next) + ". "
            + tr("YNAB 4 for Windows sees only letters A–Z.", "YNAB 4 na Windows widzi tylko litery A–Z.");
        TextView summary = new TextView(this);
        summary.setText(text);
        PlusUi.id(summary, "devices-letters:" + taken + ":" + left);
        summary.setPadding(0, 8, 0, 8);
        if (left <= 3) summary.setTextColor(0xffb3261e);
        layout.addView(summary);
        long stopped = getSharedPreferences(DeviceLetters.PREFS, 0).getLong(DeviceLetters.EXHAUSTED_AT, 0);
        if (stopped > 0) {
            TextView warning = new TextView(this);
            warning.setText(tr("A registration was stopped on ", "Rejestrację zatrzymano ")
                + PlusUi.time(stopped)
                + tr(": all 26 letters were used. A 27th device would sync changes the Windows app never sees.",
                     ": wszystkie 26 liter były zajęte. 27. urządzenie wysyłałoby zmiany, których YNAB na Windows nigdy nie zobaczy."));
            warning.setTextColor(0xffb3261e);
            PlusUi.id(warning, "devices-letters-exhausted");
            layout.addView(warning);
        }
    }

    /**
     * §158: devices the Windows app cannot see (ids longer than one letter, e.g. AA added by the original
     * YNAB, which has no Plus guard). Taken from the device metadata the original sync already read.
     */
    void invisibleDevices(LinearLayout layout, String budget) {
        for (Map.Entry<String, ?> entry : getSharedPreferences("cb-device-catalog", 0).getAll().entrySet()) {
            String key = entry.getKey();
            if (!key.startsWith(budget + "|")) continue;
            String id = key.substring(budget.length() + 1);
            if (id.length() <= 1) continue;
            org.json.JSONObject metadata = DeviceCatalog.get(this, budget, id);
            TextView warning = new TextView(this);
            warning.setText(tr("Device ", "Urządzenie ") + id + " (" + metadata.optString("friendlyName", "?") + ", "
                + metadata.optString("deviceType", "?") + tr(") is not visible to YNAB 4 for Windows: its changes never reach the computer. "
                    + "It was probably added by the original YNAB app, which does not keep to the 26 letters as Plus does.",
                ") nie jest widoczne dla YNAB 4 na Windows: jego zmiany nigdy nie trafią na komputer. "
                    + "Prawdopodobnie dodał je oryginalny YNAB, który nie pilnuje 26 liter tak jak Plus."));
            warning.setTextColor(0xffb3261e);
            PlusUi.id(warning, "devices-invisible:" + id);
            warning.setPadding(0, 8, 0, 8);
            layout.addView(warning);
        }
    }

    /**
     * Devices without recent visible transactions, oldest first. The takeover checks the live
     * registration timestamp and version history separately during sync.
     */
    void unusedDevices(LinearLayout layout, SQLiteDatabase db, String budget, java.util.TreeSet<String> used, String self) {
        java.util.Calendar limit = java.util.Calendar.getInstance();
        limit.add(java.util.Calendar.DAY_OF_YEAR, -60);
        String before = new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(limit.getTime());
        Map<String, String> last = new HashMap<String, String>();
        try (Cursor c = db.rawQuery("SELECT substr(version, 1, instr(version, '-') - 1), MAX(date) FROM txnTable"
            + " WHERE deleted = 0 AND instr(version, '-') > 1 GROUP BY 1", null)) {
            while (c.moveToNext()) last.put(c.getString(0), c.getString(1));
        }
        List<String[]> rows = new ArrayList<String[]>();
        for (String id : used) {
            if (id.equals(self)) continue;
            String date = last.get(id);
            if (date != null && date.compareTo(before) >= 0) continue;
            rows.add(new String[]{date == null ? "" : date, id});
        }
        if (rows.isEmpty()) return;
        Collections.sort(rows, (a, b) -> a[0].compareTo(b[0]));
        StringBuilder text = new StringBuilder(tr("Not used for 60+ days (could free a place later):",
            "Nieużywane od ponad 60 dni (w przyszłości można zwolnić ich miejsce):"));
        StringBuilder ids = new StringBuilder();
        for (String[] row : rows) {
            org.json.JSONObject metadata = DeviceCatalog.get(this, budget, row[1]);
            String name = metadata.optString("friendlyName", "");
            text.append("\n  ").append(row[1]).append(name.isEmpty() ? "" : " · " + name).append(" · ")
                .append(row[0].isEmpty() ? tr("no own changes left", "brak własnych zmian") : tr("last ", "ostatnio ") + row[0].substring(0, Math.min(10, row[0].length())));
            ids.append(row[1]);
        }
        TextView view = new TextView(this);
        view.setText(text.toString());
        PlusUi.id(view, "devices-unused:" + ids);
        view.setPadding(0, 8, 0, 8);
        layout.addView(view);
        if (self != null && DeviceTakeover.available(budget)) {
            Set<String> candidates = new LinkedHashSet<>();
            for (String[] row : rows) candidates.add(row[1]);
            Button takeOver = PlusUi.style(new Button(this), false);
            takeOver.setAllCaps(false);
            takeOver.setText(tr("Take over a device's place…", "Przejmij miejsce urządzenia…"));
            PlusUi.id(takeOver, "device-takeover");
            takeOver.setOnClickListener(v -> DeviceTakeover.choose(this, budget, self, candidates));
            layout.addView(takeOver);
        }
    }

    /** A sync holds the budget file for a moment: said as such, not as "no budget on this phone". */
    private void busy(LinearLayout layout, String id) {
        note(layout, tr("A sync is writing to the budget right now, so the list could not be read.",
            "Synchronizacja właśnie zapisuje budżet, dlatego listy nie udało się odczytać."));
        Button again = PlusUi.style(new Button(this), false);
        again.setAllCaps(false);
        again.setText(tr("Try again", "Spróbuj ponownie"));
        PlusUi.id(again, id);
        again.setOnClickListener(v -> recreate());
        layout.addView(again);
    }

    /**
     * Devices that changed transactions in this budget (letter = YNAB4 short device ID), with a hint
     * to recognise them. Ticked ones count as "mine" besides this phone. Stored as "extra_devices".
     */
    void devices(LinearLayout layout) {
        final Set<String> chosen = new TreeSet<String>();
        for (String d : prefs.getString("extra_devices", "").toUpperCase(Locale.ROOT).split("[,; ]+")) if (d.matches("[A-Z]{1,3}")) chosen.add(d);
        String self = null; final Map<String, String> found = new TreeMap<String, String>();
        final Map<String,String> kinds=new HashMap<String,String>(), labels=new HashMap<String,String>();
        // Devices of the open budget only: the same phone has another letter in every budget.
        File openBudget = currentDatabase();
        List<String> budgets = openBudget == null ? Collections.<String>emptyList() : Collections.singletonList(openBudget.getName());
        for (String name : budgets) {
            try {
                SQLiteDatabase db = SQLiteDatabase.openDatabase(getDatabasePath(name).getPath(), null, SQLiteDatabase.OPEN_READONLY);
                try {
                    String budget="";
                    try(Cursor path=db.rawQuery("SELECT value FROM keyValue WHERE name='budgetFolder'",null)){if(path.moveToFirst())budget=path.getString(0);}
                    Cursor c = db.rawQuery("SELECT value FROM keyValue WHERE name = 'deviceId'", null);
                    try { if (c.moveToFirst()) self = c.getString(0); } finally { c.close(); }
                    // This phone's own letter is registered before it appears in the knowledge table.
                    // Letters from the knowledge table and from the registration files the original read:
                    // a device that registered but never synced has no knowledge entry (099 test).
                    java.util.TreeSet<String> used = DeviceLetters.used(db);
                    used.addAll(DeviceLetters.registered(this, budget));
                    if (self != null && self.matches("[A-Z]")) used.add(self);
                    letters(layout, used);
                    invisibleDevices(layout, budget);
                    unusedDevices(layout, db, budget, used, self);
                    try (Cursor data = db.rawQuery("SELECT value FROM keyValue WHERE name='dataFolder'", null)) {
                        if (data.moveToFirst()) {
                            String history = DeviceTakeover.history(this, new File(budget, data.getString(0)).getPath());
                            if (!history.isEmpty()) {
                                header(layout, tr("Device takeover history", "Historia przejmowania urządzeń"));
                                note(layout, history);
                            }
                        }
                    }
                    c = db.rawQuery("SELECT substr(version, 1, instr(version, '-') - 1) AS d, COUNT(*), MAX(date) FROM txnTable WHERE deleted = 0 AND parentId IS NULL AND instr(version, '-') > 1 GROUP BY d ORDER BY d", null);
                    try {
                        while (c.moveToNext()) {
                            String d = c.getString(0); if (d == null || !d.matches("[A-Z]{1,3}")) continue;
                            String hint = PlusLang.count(c.getInt(1), "transaction", "transactions", "transakcja", "transakcje", "transakcji") + tr(", last ", ", ostatnia ") + PlusUi.day(c.getString(2));
                            Cursor p = db.rawQuery("SELECT p.name FROM txnTable t JOIN payeeTable p ON p._id = t.payeeId WHERE t.deleted = 0 AND substr(t.version, 1, instr(t.version, '-') - 1) = ? AND p.name NOT LIKE '%:%' GROUP BY p.name ORDER BY COUNT(*) DESC LIMIT 3", new String[]{d});
                            try { StringBuilder s = new StringBuilder(); while (p.moveToNext()) s.append(s.length() == 0 ? "" : ", ").append(p.getString(0)); if (s.length() > 0) hint += tr(" — e.g. ", " — np. ") + s; } finally { p.close(); }
                            Cursor accountCounts = db.rawQuery("SELECT a.name,COUNT(*) FROM txnTable t JOIN accountTable a ON a._id=t.accountId WHERE t.deleted=0 AND t.parentId IS NULL AND substr(t.version,1,instr(t.version,'-')-1)=? GROUP BY a._id,a.name ORDER BY COUNT(*) DESC,a.name COLLATE NOCASE",new String[]{d});
                            try {
                                StringBuilder usage = new StringBuilder();
                                while(accountCounts.moveToNext()) usage.append("\n  ").append(accountCounts.getString(0)).append(" · ").append(accountCounts.getInt(1));
                                if(usage.length()>0) hint += "\n" + tr("Accounts (transactions):", "Konta (liczba transakcji):") + usage;
                            } finally { accountCounts.close(); }
                            found.put(d, hint);
                            org.json.JSONObject metadata=DeviceCatalog.get(this,budget,d);
                            kinds.put(d,DeviceCatalog.kind(metadata.optString("deviceType")));
                            labels.put(d,metadata.optString("friendlyName"));
                        }
                    } finally { c.close(); }
                } finally { db.close(); }
            } catch (android.database.sqlite.SQLiteDatabaseLockedException held) {
                busy(layout, "devices-retry");
                return;
            } catch (RuntimeException ignored) { }
        }
        note(layout, tr("Tick your other devices; the accounts below help to recognize them. This phone", "Zaznacz swoje pozostałe urządzenia; poznasz je po kontach poniżej. Ten telefon")
            + (self == null ? "" : " (" + self + ")") + tr(" always counts as yours.", " zawsze liczy się jako Twój."));
        note(layout,tr("The choice works only on this phone: in suggestions and report filters. The numbers show how many transactions a device changed last.",
            "Wybór działa tylko na tym telefonie: w podpowiedziach i filtrach raportów. Liczby mówią, ile transakcji dane urządzenie zmieniło jako ostatnie."));
        if(self!=null && found.containsKey(self)) {
            header(layout,DeviceCatalog.label("android"));
            TextView current = new TextView(this); current.setText(tr("This phone", "Ten telefon")+" ("+self+")\n"+found.get(self));
            deviceName(layout,self);
            PlusUi.id(current, "device-self-usage"); current.setPadding(0,12,0,20); layout.addView(current);
        }
        for (String d : chosen) if (!found.containsKey(d) && !d.equals(self)) found.put(d, tr("no transactions in this budget", "brak transakcji w tym budżecie"));
        int shown = 0;
        for(String kind:new String[]{"desktop","android","ios","unknown"}) {
        boolean heading=false;
        for (final Map.Entry<String, String> e : found.entrySet()) {
            if (e.getKey().equals(self)) continue;
            if(!kind.equals(kinds.containsKey(e.getKey())?kinds.get(e.getKey()):"unknown"))continue;
            if(!heading){header(layout,DeviceCatalog.label(kind));heading=true;}
            LinearLayout deviceCard = new LinearLayout(this); deviceCard.setOrientation(LinearLayout.VERTICAL); deviceCard.setPadding(0,8,0,16);
            CheckBox box = new CheckBox(this); box.setMinHeight((int) (48 * getResources().getDisplayMetrics().density)); box.setText(tr("Device ","Urządzenie ")+e.getKey()); PlusUi.id(box, "device-" + e.getKey());
            box.setChecked(chosen.contains(e.getKey())); shown++;
            box.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                public void onCheckedChanged(CompoundButton v, boolean mine) {
                    if (mine) chosen.add(e.getKey()); else chosen.remove(e.getKey());
                    StringBuilder s = new StringBuilder(); for (String d : chosen) s.append(s.length() == 0 ? "" : ",").append(d);
                    prefs.edit().putString("extra_devices", s.toString()).apply();
                }
            });
            deviceCard.addView(box);
            deviceName(deviceCard,e.getKey());
            String label=labels.get(e.getKey());if(label!=null&&!label.isEmpty())note(deviceCard,label);
            TextView details=new TextView(this); details.setText(e.getValue());details.setTextSize(14);PlusUi.id(details, "device-usage:"+e.getKey());deviceCard.addView(details);
            layout.addView(deviceCard);
        }
        }
        if (shown == 0) note(layout, self == null ? tr("No budget on this phone yet.", "Brak budżetu na tym telefonie.") : tr("No other devices have entered transactions yet.", "Żadne inne urządzenie nie wpisało jeszcze transakcji."));
    }

    void deviceName(LinearLayout layout,final String device){
        final Button name=PlusUi.style(new Button(this), false);name.setAllCaps(false);final String label=DeviceNames.all(this).get(device);
        name.setText((label==null?tr("Name device","Nazwij urządzenie"):label)+" ("+device+")");PlusUi.id(name, "device-name:"+device);layout.addView(name);
        name.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
            final EditText input=new EditText(PlusSettingsActivity.this);input.setSingleLine(true);input.setHint(tr("Device name","Nazwa urządzenia"));input.setText(DeviceNames.all(PlusSettingsActivity.this).get(device));PlusUi.id(input, "device-name-input");
            PlusUi.typing(new PlusTheme.Alert(PlusSettingsActivity.this).setTitle(tr("Device ","Urządzenie ")+device)
                .setPositiveButton(tr("Save","Zapisz"),new android.content.DialogInterface.OnClickListener(){public void onClick(android.content.DialogInterface d,int which){DeviceNames.set(PlusSettingsActivity.this,device,input.getText().toString());String label=DeviceNames.all(PlusSettingsActivity.this).get(device);name.setText((label==null?tr("Name device","Nazwij urządzenie"):label)+" ("+device+")");}})
                .setNegativeButton(tr("Cancel","Anuluj"),null), input);
        }});
    }

    void accounts(LinearLayout layout) {
        final Set<String> excluded = new TreeSet<String>(prefs.getStringSet("excluded", Collections.<String>emptySet()));
        int shown = 0;
        for (String name : databaseList()) {
            // "#temp" is the copy that a budget being loaded fills; its accounts are the budget's own.
            if (!name.contains("#") || name.endsWith("#temp") || name.endsWith("-journal") || name.endsWith("-wal") || name.endsWith("-shm")) continue;
            File file = getDatabasePath(name);
            try {
                SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getPath(), null, SQLiteDatabase.OPEN_READONLY);
                try {
                    Cursor c = db.rawQuery("SELECT guid, name FROM accountTable WHERE deleted = 0 AND hidden = 0 ORDER BY name", null);
                    try {
                        while (c.moveToNext()) {
                            final String guid = c.getString(0);
                            CheckBox box = new CheckBox(this); box.setMinHeight((int) (48 * getResources().getDisplayMetrics().density)); box.setText(c.getString(1)); PlusUi.id(box, "account-" + c.getString(1));
                            box.setChecked(!excluded.contains(guid)); shown++;
                            box.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                                public void onCheckedChanged(CompoundButton v, boolean mine) {
                                    if (mine) excluded.remove(guid); else excluded.add(guid);
                                    prefs.edit().putStringSet("excluded", new TreeSet<String>(excluded)).apply();
                                }
                            });
                            layout.addView(box);
                        }
                    } finally { c.close(); }
                } finally { db.close(); }
            } catch (android.database.sqlite.SQLiteDatabaseLockedException held) {
                busy(layout, "accounts-retry");
                return;
            } catch (RuntimeException error) { note(layout, tr("Could not read the budget accounts.", "Nie udało się odczytać kont budżetu.")); }
        }
        if (shown == 0) note(layout, tr("No budget on this phone yet.", "Brak budżetu na tym telefonie."));
    }
}
