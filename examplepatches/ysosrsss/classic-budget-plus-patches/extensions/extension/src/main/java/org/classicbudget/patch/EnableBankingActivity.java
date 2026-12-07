package org.classicbudget.patch;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Connects bank accounts and reviews imported transactions in the open budget. */
public final class EnableBankingActivity extends Activity {
    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
    /** Decimal separator of the Plus language: "36,99" in Polish, "36.99" in English. */
    private static char sep() { return PlusLang.polish() ? ',' : '.'; }
    /** Balance labels come from EnableBankingCore in Polish and stay so for comparisons; shown translated. */
    private static String balanceLabel(String label) {
        switch (label) {
            case "dostępne": return tr("available", label);
            case "zaksięgowane": return tr("booked", label);
            case "oczekiwane": return tr("expected", label);
            case "na początek dnia": return tr("opening", label);
            default: return label;
        }
    }
    private static final int PAGE = 30;
    private LinearLayout layout;
    private LinearLayout page;
    private final List<BankRow> rows = new ArrayList<>();
    private String previewTitle = "";
    private int offset;
    private int generation;
    /** When the shown download was made, and whether its window started at a clean checkpoint. */
    private long fetchedAt;
    private boolean fetchedFromCheckpoint;
    private boolean busy;
    private boolean settingsExpanded;
    private final List<Line> review = new ArrayList<>();
    /** Per mapped YNAB account of the current review: bank balance and manual entries the bank has not confirmed. */
    private final List<AccountCheck> checks = new ArrayList<>();
    /** Manual entries linked (and so confirmed) by a save in this review; the loaded register is not re-read. */
    private final java.util.Set<Long> confirmedIds = new java.util.HashSet<>();
    /** Unconfirmed entries put aside until the next download ("Zostaw na później"); nothing is stored. */
    private final java.util.Set<Long> laterIds = new java.util.HashSet<>();
    private String reviewBudget = "";
    private boolean reviewVisible;
    private ScrollView reviewScroll;
    private final java.util.Set<Line> filterPage = new java.util.HashSet<>();
    private ReviewFilter reviewFilter = ReviewFilter.ALL;

    private String reviewQuery = "";
    private String searchText = "";
    private long reviewAccount;

    private enum ReviewFilter {
        TODO(tr("To do", "Do zrobienia"), ""),
        LINKED(tr("Matched", "Połączone"), tr("Already in YNAB. Saving marks them cleared without changing payee or category.", "Mają już wpis w YNAB. Zapis oznaczy je jako rozliczone, bez zmiany płatnika i kategorii.")),
        ALL(tr("All", "Wszystkie"), ""),
        UNCATEGORIZED(tr("No category", "Bez kategorii"), tr("New entries that can get a category before saving.", "Nowe wpisy, którym można przypisać kategorię przed zapisem.")),
        ATTENTION(tr("To decide", "Do decyzji"), tr("A scheduled transaction, the other side of a saved transfer, a released hold or a similar entry (typo, other account). Open the item and choose.", "Zlecenie, druga strona zapisanego transferu, zwolniona blokada albo podobny wpis (literówka, inne konto). Otwórz pozycję i wybierz.")),
        READY(tr("Ready to save", "Gotowe do zapisu"), ""),
        SELECTED(tr("Selected", "Zaznaczone"), tr("Transactions selected for saving.", "Operacje wybrane do zatwierdzenia.")),
        DEFERRED(tr("Deferred", "Odłożone"), tr("Downloaded transactions you can bring back to the review.", "Pobrane operacje, które możesz przywrócić do przeglądu.")),
        SAVED(tr("Already imported", "Już zaimportowane"), tr("This bank transaction is already in the import history.", "Bankowa operacja została już rozpoznana w historii importu."));

        final String label, explanation;

        ReviewFilter(String label, String explanation) {
            this.label = label;
            this.explanation = explanation;
        }

        boolean includes(Line line) {
            BankImportCore.Action action = line.decision.action;
            if (this == DEFERRED) return line.deferred;
            if (line.deferred) return false;
            if (this == SELECTED) return line.selected && line.canSelect();
            if (this == ALL) return true;
            if (this == SAVED) return action == BankImportCore.Action.ALREADY;
            if (action == BankImportCore.Action.ALREADY || action == BankImportCore.Action.UNSUPPORTED) return false;
            if (this == TODO) return action != BankImportCore.Action.STALE && line.matchId == 0 && line.schedule == null
                && !line.needsChoice();
            if (this == LINKED) return action != BankImportCore.Action.STALE && (line.matchId > 0 || line.schedule != null)
                && !line.needsChoice();
            if (this == ATTENTION) return line.needsChoice() || action == BankImportCore.Action.STALE;
            if (this == UNCATEGORIZED) return line.needsCategoryForNew();
            return line.canSelect() && action != BankImportCore.Action.STALE;
        }
    }

    @Override
    public void onCreate(Bundle state) {
        AddonTheme.apply(this);
        super.onCreate(state);
        settingsExpanded = !EnableBankingStore.prefs(this).getString("pending_bank", "").isEmpty();
        render();
        handleReturn(getIntent());
        fetchFromDrawer(getIntent());
    }

    /** Intent extra of the drawer entry "Z banku": show the review at once (joining a running download). */
    static final String EXTRA_FETCH = "cb_bank_fetch";

    private void fetchFromDrawer(Intent intent) {
        if (intent == null || !intent.getBooleanExtra(EXTRA_FETCH, false)) return;
        intent.removeExtra(EXTRA_FETCH);
        fetchForImport(false, false, false);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleReturn(intent);
        fetchFromDrawer(intent);
    }

    /** Automatic return from the bank through the relay page (cbplus-enablebanking://callback?state=…&code=…). */
    private void handleReturn(Intent intent) {
        Uri data = intent == null ? null : intent.getData();
        if (data == null || !EnableBankingCore.APP_SCHEME.equals(data.getScheme())) return;
        // Consume it: a recreated activity must not replay the same one-time address.
        intent.setData(null);
        String bank = EnableBankingStore.prefs(this).getString("pending_bank", "");
        if (bank.isEmpty()) {
            new AlertDialog.Builder(this).setTitle("Enable Banking")
                .setMessage(tr("No consent was started on this phone. Choose the bank again with “Add bank”.", "Brak rozpoczętej zgody na tym telefonie. Wybierz bank ponownie przez „Dodaj bank”."))
                .setPositiveButton(tr("Close", "Zamknij"), null).show();
            return;
        }
        finishConsent(bank, data.toString());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Returning from the bank in the browser: show the paste field at once.
        render();
    }

    private void render() {
        int previousY = reviewVisible && reviewScroll != null ? reviewScroll.getScrollY() : 0;
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroll = new ScrollView(this);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(12), dp(16), dp(16));
        scroll.addView(page);
        layout.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(layout);
        reviewVisible = false;
        setTitle("Enable Banking");
        BankImportStore store = null;
        try {
            store = BankImportStore.open(this);
        } catch (Exception unavailable) {
            // Connection setup and bank-only preview are available without an open budget.
        }
        if (store != null && !review.isEmpty() && reviewBudget.equals(store.key)) {
            reviewVisible = true;
            reviewScroll = scroll;
            renderReview(store);
            if (previousY > 0) scroll.post(() -> scroll.scrollTo(0, previousY));
            return;
        }

        if (busy) note(tr("Connecting to Enable Banking…", "Trwa połączenie z Enable Banking…"));
        Map<String, Object> connections = EnableBankingStore.connections(this);
        renderImport(store, connections);
        renderPreview();

        String settings = connections.isEmpty() ? tr("Set up the connection", "Skonfiguruj połączenie") : tr("Connections and settings", "Połączenia i ustawienia");
        button(settingsExpanded ? tr("Collapse settings", "Zwiń ustawienia") : settings, () -> {
            settingsExpanded = !settingsExpanded;
            render();
        });
        if (settingsExpanded) renderSettings(store, connections);
    }

    private void renderSettings(BankImportStore store, Map<String, Object> connections) {
        note(tr("Downloading reads transactions from the bank. The key stays in the Android keystore on this phone.", "Pobieranie odczytuje operacje z banku. Klucz pozostaje w sejfie Androida na tym telefonie."));
        button(tr("Notification profiles…", "Profile powiadomień…"), () -> startActivity(new Intent(this, AlertProfilesActivity.class)));
        if (store != null && !connections.isEmpty()) renderImportOptions(store);
        renderGuide(connections);
        heading(tr("1. This phone's key", "1. Klucz tego telefonu"));
        if (!EnableBankingStore.hasKey()) {
            button(tr("Create key", "Utwórz klucz"), () -> work(tr("Creating the key (up to a minute)…", "Tworzenie klucza (do minuty)…"), () -> {
                EnableBankingStore.generateKey();
                return tr("Key created. Copy the certificate to the Enable Banking control panel.", "Klucz utworzony. Skopiuj certyfikat do panelu Enable Banking.");
            }));
        } else {
            button(tr("Copy public certificate", "Kopiuj certyfikat publiczny"), () -> {
                try {
                    copy(tr("Certificate", "Certyfikat"), EnableBankingStore.certificatePem());
                    toast(tr("Certificate copied. Paste it in the control panel: Generate outside the browser and import public certificate.", "Skopiowano certyfikat. Wklej go w panelu: Generate outside the browser and import public certificate."));
                } catch (Exception e) {
                    error(e);
                }
            });
            button(tr("Show certificate", "Pokaż certyfikat"), () -> {
                try {
                    TextView text = new TextView(this);
                    text.setText(EnableBankingStore.certificatePem());
                    text.setTextIsSelectable(true);
                    text.setTextSize(11);
                    text.setTypeface(android.graphics.Typeface.MONOSPACE);
                    int inner = (int) (12 * getResources().getDisplayMetrics().density);
                    text.setPadding(inner, inner, inner, inner);
                    ScrollView box = new ScrollView(this);
                    box.addView(text);
                    new AlertDialog.Builder(this).setTitle(tr("Public certificate", "Certyfikat publiczny")).setView(box)
                        .setPositiveButton(tr("Close", "Zamknij"), null).show();
                } catch (Exception e) {
                    error(e);
                }
            });
            button(tr("Delete key", "Usuń klucz"), () -> confirm(tr("Delete the key?", "Usunąć klucz?"), tr("The registered application will stop working on this phone.", "Zarejestrowana aplikacja przestanie działać na tym telefonie."), () -> {
                try {
                    EnableBankingStore.deleteKey();
                } catch (Exception e) {
                    error(e);
                }
                render();
            }));
        }

        heading(tr("2. Application in the control panel", "2. Aplikacja w panelu"));
        note(tr("enablebanking.com control panel → API applications → Production, import the certificate, Redirect URL: ", "Panel enablebanking.com → API applications → Production, import certyfikatu, Redirect URL: ")
            + EnableBankingCore.REDIRECT_PAGE + tr(". Then Activate by linking accounts.", ". Potem Activate by linking accounts."));
        final int mode = EnableBankingStore.prefs(this).getInt("redirect_mode", 0);
        final String[] modes = {tr(" (automatic return)", " (automatyczny powrót)"), tr(" (pasting the address)", " (wklejanie adresu)"), tr(" (pasting, Sandbox only)", " (wklejanie, tylko Sandbox)")};
        button(tr("Return address: ", "Adres powrotu: ") + EnableBankingStore.redirect(this) + modes[mode >= 0 && mode < 3 ? mode : 0] + tr(" · change", " · zmień"), () -> {
            EnableBankingStore.prefs(this).edit().putInt("redirect_mode", (mode + 1) % 3).commit();
            render();
        });
        final EditText appId = field(tr("Application ID (UUID)", "Identyfikator aplikacji (UUID)"), EnableBankingStore.appId(this));
        button(tr("Save and check", "Zapisz i sprawdź"), () -> {
            final String value = appId.getText().toString().trim();
            try {
                EnableBankingStore.prefs(this).edit().putString("app_id", EnableBankingCore.uuid(value)).commit();
            } catch (Exception e) {
                error(e);
                return;
            }
            work(tr("Checking…", "Sprawdzanie…"), () -> tr("The API answers. Environment: ", "API odpowiada. Środowisko: ") + EnableBankingStore.client(this).environment());
        });

        heading(tr("3. Banks", "3. Banki"));
        final String pendingBank = EnableBankingStore.prefs(this).getString("pending_bank", "");
        if (!pendingBank.isEmpty()) {
            note(tr("Consent in progress: ", "Zgoda w toku: ") + pendingBank + tr(". After you sign in at the bank, the phone returns here. If it does not, ", ". Po zalogowaniu w banku telefon wróci tu sam. Jeśli nie wróci, ")
                + tr("copy the whole address from the browser bar and paste it below.", "skopiuj cały adres z paska przeglądarki i wklej poniżej."));
            final String consentUrl = EnableBankingStore.prefs(this).getString("pending_url", "");
            if (!consentUrl.isEmpty()) {
                note(tr("Consent link (can be opened on another device, valid for 30 minutes):\n", "Link zgody (można otworzyć na innym urządzeniu, ważny 30 minut):\n") + consentUrl);
                button(tr("Open the consent link again", "Otwórz link zgody ponownie"), () -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(consentUrl))));
            }
            final EditText back = field(tr("Browser address after consent", "Adres z paska przeglądarki po zgodzie"), "");
            button(tr("Paste from clipboard", "Wklej ze schowka"), () -> {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard.hasPrimaryClip() && clipboard.getPrimaryClip().getItemCount() > 0) {
                    CharSequence text = clipboard.getPrimaryClip().getItemAt(0).coerceToText(this);
                    back.setText(text == null ? "" : text.toString().trim());
                }
            });
            button(tr("Finish consent", "Zakończ zgodę"), () -> finishConsent(pendingBank, back.getText().toString()));
            button(tr("Cancel consent", "Anuluj zgodę"), () -> {
                clearPending();
                render();
            });
        }
        button(tr("Add bank", "Dodaj bank"), this::chooseBank);
        if (connections.isEmpty()) note(tr("No banks connected.", "Brak połączonych banków."));
        for (final Map.Entry<String, Object> connection : connections.entrySet()) {
            final List<Map<String, Object>> accounts = EnableBankingStore.accounts(connection.getValue());
            String country = EnableBankingStore.prefs(this).getString("country|" + connection.getKey(), "");
            button(connection.getKey() + (country.isEmpty() ? "" : " (" + country + ")") + tr(" · accounts: ", " · rachunki: ") + accounts.size()
                + tr(" · valid until ", " · ważna do ") + validUntil(connection.getValue()), () -> chooseAccount(connection.getKey(), accounts));
            if (accounts.isEmpty()) note(noAccountsHint());
        }
        if (!connections.isEmpty()) {
            button(tr("Save downloaded transactions to a file…", "Zapisz pobrane operacje do pliku…"), this::chooseExportFile);
            note(tr("A JSON file with the last 30 days of all connected accounts, as the bank sent them, ", "Plik JSON z ostatnich 30 dni wszystkich połączonych rachunków, w postaci podanej przez bank, ")
                + tr("to work out a bank profile. It contains no key and no consent. The budget does not change.", "do ustalenia profilu banku. Nie zawiera klucza ani zgody. Budżet pozostaje bez zmian."));
        }
    }

    // ---------------------------------------------------------------- setup guide

    static final String CONTROL_PANEL = "https://enablebanking.com/cp/applications";
    static final String LINKED_ACCOUNTS_DOCS = "https://enablebanking.com/docs/api/linked-accounts/";
    private boolean guideExpanded;

    /**
     * The one-time setup in order, with what this phone can tell about each step (✓ done, ○ to do, · checked only in
     * the control panel). Open until the first bank is connected, then folded behind one button. The sections below
     * stay the place where each step is done.
     */
    private void renderGuide(Map<String, Object> connections) {
        boolean open = connections.isEmpty() || guideExpanded;
        if (!connections.isEmpty()) {
            button(guideExpanded ? tr("Hide the setup guide", "Ukryj instrukcję konfiguracji") : tr("Setup guide, step by step", "Instrukcja konfiguracji krok po kroku"), () -> {
                guideExpanded = !guideExpanded;
                render();
            });
        }
        if (!open) return;
        heading(tr("Setup guide", "Instrukcja konfiguracji"));
        note(tr("Enable Banking lets you read your own EU bank accounts for personal use. You register your own application once; "
            + "nobody else gets access, and the budget changes only after you review and save. About 15 minutes.",
            "Enable Banking pozwala odczytywać własne rachunki w bankach UE do użytku osobistego. Raz rejestrujesz własną aplikację; "
            + "nikt inny nie dostaje dostępu, a budżet zmienia się dopiero po przeglądzie i zapisie. Około 15 minut."));
        boolean key = EnableBankingStore.hasKey();
        boolean id = !EnableBankingStore.appId(this).isEmpty();
        boolean bank = !connections.isEmpty();
        step(key || id || bank, tr("Create a free account at enablebanking.com and sign in to the control panel.",
            "Załóż bezpłatne konto na enablebanking.com i zaloguj się do panelu."));
        button(tr("Open the Enable Banking control panel", "Otwórz panel Enable Banking"), () -> open(CONTROL_PANEL));
        step(key, tr("Section 1 below: Create key, then Copy public certificate. The private key never leaves this phone.",
            "Sekcja 1 niżej: Utwórz klucz, potem Kopiuj certyfikat publiczny. Klucz prywatny nie opuszcza telefonu."));
        step(id, tr("In the panel: API applications → add an application, environment Production, “Generate outside the browser and import public certificate”, "
            + "paste the certificate and set the Redirect URL to the return address:",
            "W panelu: API applications → dodaj aplikację, środowisko Production, „Generate outside the browser and import public certificate”, "
            + "wklej certyfikat i jako Redirect URL wpisz adres powrotu:"));
        note(EnableBankingStore.redirect(this));
        button(tr("Copy the return address", "Kopiuj adres powrotu"), () -> {
            copy(tr("Return address", "Adres powrotu"), EnableBankingStore.redirect(this));
            toast(tr("Return address copied. Paste it as the Redirect URL.", "Skopiowano adres powrotu. Wklej go jako Redirect URL."));
        });
        stepUnknown(tr("Still in the panel: Activate by linking accounts. Choose your bank and country and allow your own accounts (repeat for each bank).",
            "Nadal w panelu: Activate by linking accounts. Wybierz bank i kraj i zezwól na dostęp do własnych rachunków (dla każdego banku osobno)."));
        button(tr("How linking accounts works (Enable Banking)", "Jak działa powiązanie rachunków (Enable Banking)"), () -> open(LINKED_ACCOUNTS_DOCS));
        step(id, tr("Section 2 below: paste the application ID (UUID) from the panel and tap Save and check.",
            "Sekcja 2 niżej: wklej identyfikator aplikacji (UUID) z panelu i wybierz Zapisz i sprawdź."));
        step(bank, tr("Section 3 below: Add bank, the same country and bank, and give consent for the same accounts. Then tap the bank and assign each account to a YNAB account.",
            "Sekcja 3 niżej: Dodaj bank, ten sam kraj i bank, i udziel zgody na te same rachunki. Potem dotknij banku i przypisz każdy rachunek do konta YNAB."));
    }

    private void step(boolean done, String text) {
        note((done ? "✓ " : "○ ") + text);
    }

    private void stepUnknown(String text) {
        note("· " + text);
    }

    private void open(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (RuntimeException none) {
            copy("URL", url);
            toast(tr("No browser found. The address was copied: ", "Brak przeglądarki. Skopiowano adres: ") + url);
        }
    }

    // ---------------------------------------------------------------- raw export

    private static final int REQUEST_EXPORT = 41;

    private void chooseExportFile() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        String stamp = new SimpleDateFormat("yyyyMMdd-HHmm", Locale.ROOT).format(new Date());
        intent.putExtra(Intent.EXTRA_TITLE, "enable-banking-" + stamp + ".json");
        startActivityForResult(intent, REQUEST_EXPORT);
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != REQUEST_EXPORT || result != RESULT_OK || data == null || data.getData() == null) return;
        final Uri target = data.getData();
        work(tr("Downloading to a file…", "Pobieranie do pliku…"), () -> exportRaw(target));
    }

    /** Writes the bank's own transaction objects, untouched, so a bank profile can be derived from real fields. */
    private String exportRaw(Uri target) throws Exception {
        EnableBankingClient client = EnableBankingStore.client(this);
        String from = BankImportStore.today(30);
        String to = BankImportStore.today(0);
        List<Object> banks = new ArrayList<>();
        int total = 0;
        int accountCount = 0;
        for (Map.Entry<String, Object> connection : EnableBankingStore.connections(this).entrySet()) {
            List<Object> exportedAccounts = new ArrayList<>();
            for (Map<String, Object> account : EnableBankingStore.accounts(connection.getValue())) {
                Object uid = account.get("uid");
                if (!(uid instanceof String)) continue;
                // The uid belongs to this consent session only; the rest describes the account.
                Map<String, Object> described = new java.util.LinkedHashMap<>(account);
                described.remove("uid");
                List<Map<String, Object>> transactions = client.transactions((String) uid, from, to);
                Map<String, Object> entry = new java.util.LinkedHashMap<>();
                entry.put("account", described);
                entry.put("transactions", transactions);
                try {
                    entry.put("balances", client.balances((String) uid));
                } catch (Exception unavailable) {
                    entry.put("balances_error", "unavailable");
                }
                exportedAccounts.add(entry);
                total += transactions.size();
                accountCount++;
            }
            Map<String, Object> bank = new java.util.LinkedHashMap<>();
            bank.put("bank", connection.getKey());
            bank.put("accounts", exportedAccounts);
            banks.add(bank);
        }
        Map<String, Object> root = new java.util.LinkedHashMap<>();
        root.put("format", "classic-budget-enable-banking-raw");
        root.put("version", 1L);
        root.put("from", from);
        root.put("to", to);
        root.put("banks", banks);
        byte[] bytes = EnableBankingCore.Json.write(root).getBytes(java.nio.charset.StandardCharsets.UTF_8);
        try (java.io.OutputStream out = getContentResolver().openOutputStream(target, "wt")) {
            if (out == null) throw new EnableBankingCore.BankException(tr("Cannot open the chosen file.", "Nie można otworzyć wskazanego pliku."));
            out.write(bytes);
        }
        return tr("Saved ", "Zapisano ") + total + tr(" transactions from ", " operacji z ") + accountCount + tr(" accounts (", " rachunków (") + from + " – " + to + ").";
    }

    private void renderPreview() {
        if (!rows.isEmpty() || !previewTitle.isEmpty()) {
            heading(tr("Preview: ", "Podgląd: ") + previewTitle);
            int pending = 0;
            for (BankRow row : rows) if (row.pending) pending++;
            note(tr("Booked transactions: ", "Operacje zaksięgowane: ") + rows.size() + (pending == 0 ? "" : tr(" · pending: ", " · oczekujące: ") + pending)
                + tr("\nNot saved in the budget.", "\nNie zapisano w budżecie."));
            int end = Math.min(offset + PAGE, rows.size());
            for (int i = offset; i < end; i++) {
                final BankRow row = rows.get(i);
                String who = row.payee.isEmpty() ? row.memo : row.payee;
                button(row.date + " · " + row.amount.replace('.', sep()) + " " + row.currency + "\n" + who, () -> new AlertDialog.Builder(this)
                    .setTitle(row.payee.isEmpty() ? tr("(the bank gave no counterparty)", "(bank nie podał kontrahenta)") : row.payee)
                    .setMessage(tr("Booking date: ", "Data księgowania: ") + row.date + tr("\nValue date: ", "\nData waluty: ") + row.valueDate + tr("\nAmount: ", "\nKwota: ") + row.amount.replace('.', sep())
                        + " " + row.currency + tr("\nDescription: ", "\nOpis: ") + row.memo + tr("\n\nNot saved in the budget.", "\n\nNie zapisano w budżecie."))
                    .setPositiveButton(tr("Close", "Zamknij"), null).show());
            }
            if (offset > 0) button(tr("Previous", "Poprzednie"), () -> {
                offset = Math.max(0, offset - PAGE);
                render();
            });
            if (end < rows.size()) button(tr("Next", "Następne"), () -> {
                offset = end;
                render();
            });
            button(tr("Clear preview", "Wyczyść podgląd"), () -> {
                generation++;
                rows.clear();
                previewTitle = "";
                offset = 0;
                render();
            });
        }
    }

    // ---------------------------------------------------------------- consent

    private void chooseBank() {
        EditText country = new EditText(this);
        country.setSingleLine(true);
        country.setText(EnableBankingStore.prefs(this).getString("bank_country", Locale.getDefault().getCountry()));
        new AlertDialog.Builder(this).setTitle(tr("Bank country (ISO code)", "Kraj banku (kod ISO)")).setView(country)
            .setPositiveButton(tr("Next", "Dalej"), (dialog, button) -> {
                String code = country.getText().toString().trim().toUpperCase(Locale.ROOT);
                if (!java.util.Arrays.asList(Locale.getISOCountries()).contains(code)) { note(tr("Choose a valid bank country.", "Wybierz prawidłowy kraj banku.")); return; }
                EnableBankingStore.prefs(this).edit().putString("bank_country",code).apply();
                chooseBank(code);
            }).setNegativeButton(tr("Cancel", "Anuluj"),null).show();
    }

    private void chooseBank(String country) {
        work(null, () -> {
            final List<Object> banks = EnableBankingStore.client(this).banks(country);
            final List<String> names = new ArrayList<>();
            for (Object bank : banks) {
                if (bank instanceof Map && ((Map<?, ?>) bank).get("name") instanceof String) names.add((String) ((Map<?, ?>) bank).get("name"));
            }
            runOnUiThread(() -> new AlertDialog.Builder(this).setTitle(tr("Choose a bank · ", "Wybierz bank · ") + country)
                .setItems(names.toArray(new String[0]), (dialog, which) -> startConsent(names.get(which),country))
                .setNegativeButton(tr("Cancel", "Anuluj"), null).show());
            return null;
        });
    }

    private void startConsent(final String bank, final String country) {
        work(tr("Preparing consent…", "Przygotowanie zgody…"), () -> {
            byte[] random = new byte[32];
            new SecureRandom().nextBytes(random);
            String state = EnableBankingCore.base64Url(random);
            String url = EnableBankingStore.client(this).startAuth(bank, country, state, 90, EnableBankingStore.redirect(this));
            EnableBankingStore.prefs(this).edit().putString("pending_bank", bank).putString("pending_state", state)
                .putString("pending_country", country)
                .putString("pending_url", url)
                .putLong("pending_started", System.currentTimeMillis() / 1000).commit();
            runOnUiThread(() -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))));
            return null;
        });
    }

    private void finishConsent(final String bank, final String address) {
        final String state = EnableBankingStore.prefs(this).getString("pending_state", "");
        final long started = EnableBankingStore.prefs(this).getLong("pending_started", 0);
        final String code;
        try {
            code = EnableBankingCore.validateCallback(address, state, started, System.currentTimeMillis() / 1000);
        } catch (Exception e) {
            error(e);
            return;
        }
        // One attempt per started consent: a wrong or replayed address cannot be retried against it.
        final String country = EnableBankingStore.prefs(this).getString("pending_country", "");
        clearPending();
        work(tr("Saving consent…", "Zapisywanie zgody…"), () -> {
            Map<String, Object> session = EnableBankingStore.client(this).createSession(code);
            EnableBankingStore.saveConnection(this, bank, session);
            if (!country.isEmpty()) EnableBankingStore.prefs(this).edit().putString("country|" + bank, country).commit();
            int count = EnableBankingStore.accounts(session).size();
            return tr("Connected ", "Połączono ") + bank + (country.isEmpty() ? "" : " (" + country + ")") + tr(". Accounts: ", ". Rachunki: ") + count
                + tr(". Consent valid until ", ". Zgoda ważna do ") + validUntil(session) + "." + (count == 0 ? "\n\n" + noAccountsHint() : "");
        });
    }

    /** Enable Banking in restricted mode silently drops accounts that are not linked to this very application. */
    private String noAccountsHint() {
        String id = EnableBankingStore.prefs(this).getString("app_id", "");
        String tail = id.length() >= 4 ? id.substring(id.length() - 4) : "";
        return tr("The bank returned no accounts. In restricted mode Enable Banking shows only accounts linked in the control panel ", "Bank nie zwrócił rachunków. W trybie ograniczonym Enable Banking pokazuje tylko rachunki powiązane w panelu ")
            + tr("with the same application", "z tą samą aplikacją") + (tail.isEmpty() ? "" : tr(" (its ID ends with ", " (identyfikator kończy się na ") + tail + ")")
            + tr(" and for the same bank country. A phone and a computer may use different applications. ", " i dla tego samego kraju banku. Telefon i komputer mogą używać różnych aplikacji. ")
            + tr("Link the accounts in the enablebanking.com control panel, then disconnect this bank and connect it again.", "Powiąż rachunki w panelu enablebanking.com, potem odłącz ten bank i połącz go ponownie.");
    }

    private void clearPending() {
        EnableBankingStore.prefs(this).edit().remove("pending_bank").remove("pending_state").remove("pending_started")
            .remove("pending_country")
            .remove("pending_url").commit();
    }

    // ---------------------------------------------------------------- accounts and preview

    private void chooseAccount(final String bank, final List<Map<String, Object>> accounts) {
        List<String> labels = new ArrayList<>();
        for (Map<String, Object> account : accounts) labels.add(tr("Preview: ", "Podgląd: ") + label(account));
        for (Map<String, Object> account : accounts) labels.add(tr("Assign to a budget account: ", "Przypisz do konta w budżecie: ") + label(account));
        labels.add(tr("Disconnect this bank", "Odłącz ten bank"));
        new AlertDialog.Builder(this).setTitle(bank)
            .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                if (which >= accounts.size() && which < 2 * accounts.size()) {
                    assign(bank, accounts.get(which - accounts.size()));
                } else if (which == 2 * accounts.size()) {
                    confirm(tr("Disconnect ", "Odłączyć ") + bank + "?", tr("Removes the saved consent from this phone.", "Usuwa zapisaną zgodę z tego telefonu."), () -> {
                        EnableBankingStore.removeConnection(this, bank);
                        render();
                    });
                } else {
                    preview(bank, accounts.get(which));
                }
            }).setNegativeButton(tr("Cancel", "Anuluj"), null).show();
    }

    private void preview(final String bank, final Map<String, Object> account) {
        final int selected = ++generation;
        final String title = bank + " · " + label(account) + tr(" · last 30 days", " · ostatnie 30 dni");
        work(tr("Downloading transactions…", "Pobieranie operacji…"), () -> {
            Object uid = account.get("uid");
            Object hash = account.get("identification_hash");
            if (!(uid instanceof String) || !(hash instanceof String)) {
                throw new EnableBankingCore.BankException(tr("The account has no stable identification.", "Brak stabilnej identyfikacji rachunku."));
            }
            SimpleDateFormat day = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
            long now = System.currentTimeMillis();
            List<Map<String, Object>> raw = EnableBankingStore.client(this)
                .transactions((String) uid, day.format(new Date(now - 30L * 86400000L)), day.format(new Date(now)));
            final List<BankRow> parsed = new ArrayList<>();
            for (Map<String, Object> tx : raw) parsed.add(EnableBankingCore.normalize(tx, (String) hash));
            BankProfiles.load(this).apply(bank, parsed);
            runOnUiThread(() -> {
                if (selected != generation) return;
                rows.clear();
                rows.addAll(parsed);
                previewTitle = title;
                offset = 0;
                render();
            });
            return null;
        });
    }

    @SuppressWarnings("unchecked")
    private static String label(Map<String, Object> account) {
        String currency = account.get("currency") instanceof String ? (String) account.get("currency") : "?";
        String name = account.get("name") instanceof String ? (String) account.get("name")
            : account.get("product") instanceof String ? (String) account.get("product") : tr("account", "rachunek");
        String tail = "";
        Object id = account.get("account_id");
        if (id instanceof Map && ((Map<String, Object>) id).get("iban") instanceof String) {
            String iban = (String) ((Map<String, Object>) id).get("iban");
            if (iban.length() > 4) tail = " …" + iban.substring(iban.length() - 4);
        }
        return currency + " · " + name + tail;
    }

    @SuppressWarnings("unchecked")
    private static String validUntil(Object session) {
        if (session instanceof Map && ((Map<String, Object>) session).get("access") instanceof Map) {
            Object value = ((Map<String, Object>) ((Map<String, Object>) session).get("access")).get("valid_until");
            if (value instanceof String && ((String) value).length() >= 10) return ((String) value).substring(0, 10);
        }
        return "?";
    }

    // ---------------------------------------------------------------- import to the budget (stage 2)

    /** One reviewed bank line. */
    static final class Line {
        BankImportCore.Decision decision;
        String bank, accountLabel, budgetAccount, lastKey;
        long accountId, categoryId, matchId;
        boolean onBudget;
        /** The payee came from a remembered bank notification (MerchantNames), not from the bank API. */
        boolean payeeFromNotification;
        /** Name from the bank or the notification before a payee rule renamed it; "" when there is none. */
        String source = "";
        /** The payee was set by a rule from PayeeRules (local "bank name → my payee"). */
        boolean payeeFromRule;
        /** != null: enter this scheduled occurrence and link it (instead of a new line). */
        BankImportCore.Scheduled schedule;
        String payee = "";
        boolean selected;
        boolean confirmedNew;
        BankImportStore.Account transferAccount;
        /** != null: entry fixId had this amount (a typo); while it stays linked, saving corrects it to the bank's. */
        Long fixFrom;
        long fixId;

        Long fix() {
            return fixFrom != null && matchId > 0 && matchId == fixId ? fixFrom : null;
        }

        boolean deferred;
        /** Entries that may be this purchase typed with a typo (same account) or into another account. */
        List<BankImportCore.Existing> mistakes = new ArrayList<>();
        /** != null: save here with this entry's payee and category, then remove it from its (wrong) account. */
        BankImportCore.Existing moveFrom;
        /** "To inny wydatek": only for this review, like "Zostaw na później". */
        boolean mistakesDismissed;

        boolean asksAboutMistake() {
            return matchId == 0 && schedule == null && transferAccount == null && !confirmedNew && moveFrom == null
                && !mistakesDismissed && !mistakes.isEmpty();
        }

        /** Still named only by its type: no bank name, no alert name, no rule and no name typed by the user. */
        boolean anonymous() {
            return decision.row.genericPayee && !payeeFromNotification && !payeeFromRule && matchId == 0 && schedule == null
                && payee.equals(source);
        }

        boolean canDefer() {
            BankImportCore.Action action = decision.action;
            return action != BankImportCore.Action.ALREADY && action != BankImportCore.Action.UNSUPPORTED
                && action != BankImportCore.Action.STALE && decision.marker != null && !decision.marker.isEmpty();
        }

        String deferMarker() {
            // A pending hold can be put aside independently of the booked operation that replaces it.
            return BankImportCore.writtenMarker(decision.row, decision.marker);
        }

        void restoreDeferred(java.util.Set<String> deferredMarkers) {
            deferred = canDefer() && deferredMarkers.contains(deferMarker());
        }

        boolean categoryRequired() {
            return transferAccount == null ? onBudget : onBudget != transferAccount.onBudget;
        }

        boolean needsChoice() {
            return asksAboutMistake() || matchId == 0 && schedule == null && !confirmedNew
                && (decision.action == BankImportCore.Action.AMBIGUOUS || scheduleCompetes());
        }

        /** A shop purchase (BLIK, card) is not a standing order: only a schedule with the very same amount asks for a choice.
         * Other nearby schedules stay available under "Uzupełnij…" without holding the line back. */
        boolean scheduleCompetes() {
            for (BankImportCore.Scheduled s : decision.schedules) {
                if (s.amount == decision.amount || !decision.row.purchase) return true;
            }
            return false;
        }

        boolean missingDetails() {
            return matchId == 0 && schedule == null
                && decision.action != BankImportCore.Action.STALE
                && ((transferAccount == null && payee.trim().isEmpty()) || (categoryRequired() && categoryId <= 0));
        }

        boolean needsAttention() {
            return !deferred && decision.action != BankImportCore.Action.UNSUPPORTED && (decision.action == BankImportCore.Action.STALE
                || needsChoice() || missingDetails());
        }

        boolean needsCategoryForNew() {
            return !deferred && onBudget && categoryId <= 0 && transferAccount == null && matchId == 0 && schedule == null
                && decision.action != BankImportCore.Action.UNSUPPORTED && decision.action != BankImportCore.Action.STALE
                && decision.action != BankImportCore.Action.ALREADY && !needsChoice();
        }

        /** A new entry whose category the user can set straight in the list. */
        boolean categorizable() {
            BankImportCore.Action a = decision.action;
            return !deferred && onBudget && matchId == 0 && schedule == null && transferAccount == null
                && a != BankImportCore.Action.ALREADY && a != BankImportCore.Action.UNSUPPORTED && a != BankImportCore.Action.STALE
                && !needsChoice();
        }

        /** Can be ticked: ready to save, or only waiting for a category that a bulk choice can give it. */
        boolean canMark() {
            return canSelect() || (categorizable() && categoryId <= 0 && !payee.trim().isEmpty());
        }

        boolean canSelect() {
            return !deferred && decision.action != BankImportCore.Action.ALREADY && decision.action != BankImportCore.Action.UNSUPPORTED
                && !needsChoice() && !missingDetails();
        }

        /** Saved without asking only when nothing needs a person: see "Zapisuj bez pytania". */
        boolean automatic(BankImportStore store) {
            BankImportCore.Action a = decision.action;
            if (deferred || !selected || needsChoice() || payeeFromNotification || fix() != null) return false;
            if (a == BankImportCore.Action.UPDATE) return true;
            if (a == BankImportCore.Action.SCHEDULE) return schedule != null && schedule.simple() && schedule.amount == decision.amount;
            if (a == BankImportCore.Action.MATCH) return !decision.candidates.isEmpty() && !BankImportCore.delicate(decision.candidates.get(0));
            return a == BankImportCore.Action.NEW && schedule == null && decision.schedules.isEmpty()
                && (categoryId > 0 || !store.onBudget(accountId)) && !payee.isEmpty();
        }
    }

    /** One mapped YNAB account in the review: what the bank says its balance is, and what it has not confirmed. */
    static final class AccountCheck {
        long accountId;
        /** YNAB account guid and the bank accounts (identification hashes) feeding it. */
        String guid = "";
        List<String> hashes = new ArrayList<>();
        /** The account's newest YNAB balance adjustment, or null. */
        BankImportCore.Existing lastAdjustment;
        String budgetAccount, from, until, currency;
        int scale;
        List<EnableBankingCore.Balance> bank = new ArrayList<>();
        String bankProblem = "";
        List<BankImportCore.Existing> existing = new ArrayList<>();
    }

    private static String money(long units, int scale) {
        // Polish notation, like the review list: -36,99.
        return java.math.BigDecimal.valueOf(units, scale).toPlainString().replace('.', sep());
    }

    private static String scheduleLabel(BankImportCore.Scheduled s, int scale) {
        String kind = s.transfer ? tr(" · transfer", " · przelew") : s.split ? tr(" · split", " · podział") : "";
        return s.date + " · " + money(s.amount,scale) + " · " + (s.payee == null ? "" : s.payee) + kind;
    }

    static String mapKey(String budgetKey, Map<String, Object> account) {
        return "map|" + budgetKey + "|" + account.get("identification_hash");
    }

    private void renderImport(BankImportStore store, Map<String, Object> connections) {
        if (store == null) {
            note(tr("Open a budget in YNAB Plus to assign accounts and download transactions.", "Otwórz budżet w YNAB Plus, aby przypisać rachunki i pobrać operacje."));
            return;
        }
        heading(store.budgetName());
        if (!store.writable()) note(tr("Saving to this budget is off in the import settings.", "Zapis do tego budżetu jest wyłączony w ustawieniach importu."));
        if (connections.isEmpty()) {
            note(tr("Connect a bank to download transactions for review.", "Połącz bank, aby pobierać operacje do przeglądu."));
            return;
        }

        List<String> mapped = new ArrayList<>();
        List<Map.Entry<String, Map<String, Object>>> unmapped = new ArrayList<>();
        for (Map.Entry<String, Object> connection : connections.entrySet()) {
            for (Map<String, Object> account : EnableBankingStore.accounts(connection.getValue())) {
                String guid = EnableBankingStore.prefs(this).getString(mapKey(store.key, account), "");
                BankImportStore.Account target = guid.isEmpty() ? null : store.account(guid);
                if (target == null) {
                    unmapped.add(new java.util.AbstractMap.SimpleImmutableEntry<>(connection.getKey(), account));
                } else {
                    mapped.add(connection.getKey() + " · " + label(account) + " → " + target.name);
                }
            }
        }
        if (!mapped.isEmpty()) {
            boolean auto = store.writable() && EnableBankingStore.prefs(this).getBoolean("auto_save", false);
            button(tr("Download for review", "Pobierz do przeglądu"), () -> fetchForImport(false, true, false));
            if (auto) button(tr("Download and save automatically", "Pobierz z automatycznym zapisem"), () -> fetchForImport(true, true, false));
            for (String account : mapped) note(account);
        }
        for (Map.Entry<String, Map<String, Object>> entry : unmapped) {
            button(tr("Assign account ", "Przypisz rachunek ") + entry.getKey() + " · " + label(entry.getValue()),
                () -> assign(entry.getKey(), entry.getValue()));
        }
    }

    private void renderImportOptions(BankImportStore store) {
        heading(tr("Import to “", "Import do „") + store.budgetName() + "”");
        final CheckBox real = new CheckBox(this);
        real.setText(tr("Save to the real budget (not only TEST/COPY)", "Zapisuj do prawdziwego budżetu (nie tylko TEST/COPY)"));
        real.setChecked(EnableBankingStore.prefs(this).getBoolean("real_budget", false));
        real.setOnCheckedChangeListener((b, on) -> {
            EnableBankingStore.prefs(this).edit().putBoolean("real_budget", on).commit();
            render();
        });
        page.addView(real);
        final CheckBox auto = new CheckBox(this);
        auto.setText(tr("Save without asking: new ones with a category, unambiguous matches with your entries, booked pending ones ", "Zapisuj bez pytania: nowe z kategorią, jednoznaczne połączenia z Twoimi wpisami, zaksięgowane oczekujące ")
            + tr("and simple scheduled transactions with the same amount and payee. Anything that needs a choice stays in the review.", "i proste zlecenia ze zgodną kwotą i płatnikiem. Przypadki wymagające wyboru pozostają do przeglądu."));
        auto.setChecked(EnableBankingStore.prefs(this).getBoolean("auto_save", false));
        auto.setOnCheckedChangeListener((b, on) -> EnableBankingStore.prefs(this).edit().putBoolean("auto_save", on).commit());
        page.addView(auto);
        final CheckBox pendingBox = new CheckBox(this);
        pendingBox.setText(tr("Enter pending transactions (before booking, as uncleared). Off: they wait at the bank, ", "Wpisuj operacje oczekujące (przed zaksięgowaniem, jako nierozliczone). Wyłączone: czekają w banku, ")
            + tr("and the entry is made only from the booked one.", "a wpis powstaje dopiero z zaksięgowanej."));
        pendingBox.setChecked(EnableBankingStore.prefs(this).getBoolean("import_pending", true));
        pendingBox.setOnCheckedChangeListener((b, on) -> EnableBankingStore.prefs(this).edit().putBoolean("import_pending", on).commit());
        page.addView(pendingBox);
        button(tr("Background download: ", "Pobieranie w tle: ") + BankSync.intervalLabel(this) + "…", () -> {
            List<String> labels = new ArrayList<>(java.util.Arrays.asList(BankSync.intervalLabels()));
            choose(tr("Background download", "Pobieranie w tle"), labels, i -> {
                EnableBankingStore.prefs(this).edit().putInt("sync_interval", BankSync.INTERVALS[i]).commit();
                render();
            });
        });
        note(tr("When the app opens and the chosen time has passed. It only downloads for review: the budget changes only after “Save”.", "Przy otwarciu aplikacji, gdy minął wybrany czas. Pobiera tylko do przeglądu: budżet zmienia się dopiero po „Zapisz”."));
        List<String> limited = BankSync.limitedBanks(this);
        if (!limited.isEmpty()) {
            note(tr("Limited the number of downloads: ", "Ograniczył liczbę pobrań: ") + android.text.TextUtils.join(", ", limited) + tr(". In the background at most every 6 hours.", ". W tle najwyżej co 6 godzin."));
            button(tr("Remove the limit", "Zdejmij ograniczenie"), () -> {
                SharedPreferences.Editor edit = EnableBankingStore.prefs(this).edit();
                for (String bank : limited) edit.remove("sync_limited|" + bank);
                edit.commit();
                render();
            });
        }
        final List<PayeeRules.Rule> rules = RuleDialog.load(this);
        if (!rules.isEmpty()) button(tr("Payee rules (", "Reguły płatników (") + rules.size() + ")…", () -> RuleDialog.manage(this, this::render));
    }

    private void assign(final String bank, final Map<String, Object> account) {
        final BankImportStore store;
        try {
            store = BankImportStore.open(this);
        } catch (Exception e) {
            error(e);
            return;
        }
        final List<BankImportStore.Account> accounts = store.accounts();
        List<String> names = new ArrayList<>();
        for (BankImportStore.Account a : accounts) names.add(a.name + (a.onBudget ? "" : tr(" (off budget)", " (poza budżetem)")));
        names.add(tr("Remove the assignment", "Usuń przypisanie"));
        final String key = mapKey(store.key, account);
        new AlertDialog.Builder(this).setTitle(bank + " · " + label(account) + tr(" → account in “", " → konto w „") + store.budgetName() + "”")
            .setItems(names.toArray(new String[0]), (d, which) -> {
                if (which == accounts.size()) EnableBankingStore.prefs(this).edit().remove(key).commit();
                else EnableBankingStore.prefs(this).edit().putString(key, accounts.get(which).guid).commit();
                render();
            }).setNegativeButton(tr("Cancel", "Anuluj"), null).show();
    }

    private static String derivedPayee(BankRow row) {
        if (row.payee != null && !row.payee.trim().isEmpty()) return row.payee.trim();
        // No counterparty: save under the type name from the bank profile (e.g. "BLIK"), never under a raw code.
        if (row.typeLabel != null && !row.typeLabel.isEmpty()) return row.typeLabel;
        String memo = row.memo == null ? "" : row.memo;
        String last = memo.contains(" | ") ? memo.substring(memo.lastIndexOf(" | ") + 3) : memo;
        return last.length() > 40 ? last.substring(0, 40) : last;
    }

    /** Review lines and balance checks planned from one download. */
    static final class Planned {
        final List<Line> lines = new ArrayList<>();
        final List<AccountCheck> checks = new ArrayList<>();
        boolean checkpoint;
    }

    /** Plans a download against the register: no network here, so it runs for the screen and for the drawer. */
    static Planned plan(Context context, BankImportStore store, BankSync.Snapshot snapshot) throws Exception {
        Planned planned = new Planned();
        String budgetCurrency = store.currency();
        int scale = store.scale();
        BankAlertMatch hints = BankAlertMatch.load(store);
        BankProfiles profiles = BankProfiles.load(context);
        List<PayeeRules.Rule> rules = RuleDialog.load(context);
        java.util.Set<String> targets = new java.util.HashSet<>();
        java.util.Set<String> sharedTargets = new java.util.HashSet<>();
        for (BankSync.Raw raw : snapshot.raws) if (!targets.add(raw.guid)) sharedTargets.add(raw.guid);
        for (BankSync.Raw raw : snapshot.raws) {
            BankImportStore.Account target = store.account(raw.guid);
            if (target == null) continue;
            planned.checkpoint |= raw.checkpoint;
            String lastKey = "last|" + store.key + "|" + raw.hash;
            java.util.Set<String> deferred = EnableBankingStore.deferred(context, lastKey);
            List<BankRow> rows = new ArrayList<>();
            for (Map<String, Object> tx : raw.transactions) rows.add(EnableBankingCore.normalize(tx, raw.hash));
            java.util.Collections.sort(rows, (x, y) -> x.date.compareTo(y.date));
            // Type, description payee and purchase flags first: alert matching and planning read them.
            profiles.apply(raw.bank, rows);
            hints.prepare(raw.bank, rows);
            List<BankImportCore.Existing> existing = store.existing(target.id, shift(raw.from, -BankImportCore.REGISTER_DAYS - 2),
                shift(raw.to, BankImportCore.REGISTER_DAYS + 2));
            List<BankImportCore.Scheduled> schedules = store.scheduled(target.id);
            List<BankImportCore.Decision> decisions = BankImportCore.plan(rows, existing,
                sharedTargets.contains(raw.guid) ? null : raw.from, schedules, budgetCurrency, scale);
            if (!EnableBankingStore.prefs(context).getBoolean("import_pending", true)) {
                // As Actual's "import pending" off: a pending line waits for the booked one instead of a new entry.
                for (BankImportCore.Decision d : decisions) {
                    if (d.row.pending && d.action == BankImportCore.Action.NEW) {
                        d.action = BankImportCore.Action.UNSUPPORTED;
                        d.reason = tr("pending — entered once booked (setting)", "oczekująca — wpisze się po zaksięgowaniu (ustawienie)");
                    }
                }
            }
            AccountCheck check = null;
            for (AccountCheck c : planned.checks) if (c.accountId == target.id) check = c;
            if (check == null) {
                check = new AccountCheck();
                check.accountId = target.id;
                check.guid = raw.guid;
                check.budgetAccount = target.name;
                check.from = raw.from;
                check.until = BankImportStore.today(BankImportCore.BOOKING_DAYS);
                check.currency = budgetCurrency;
                check.scale = scale;
                check.existing = existing;
                check.lastAdjustment = store.latestAdjustment(target.id);
                if (!raw.balanceError.isEmpty()) {
                    check.bankProblem = tr("could not get the balance from the bank (", "nie udało się pobrać salda z banku (") + raw.balanceError + ")";
                } else {
                    check.bank = EnableBankingCore.balances(raw.balances, budgetCurrency);
                    if (check.bank.isEmpty()) check.bankProblem = tr("the bank gave no balance in the budget currency", "bank nie podał salda w walucie budżetu");
                }
                planned.checks.add(check);
            } else {
                // Several bank accounts feed one YNAB account: a single bank balance cannot be compared.
                check.bank.clear();
                check.bankProblem = tr("several bank accounts save to this account", "kilka rachunków banku zapisuje do tego konta");
                if (raw.from.compareTo(check.from) > 0) check.from = raw.from;
            }
            check.hashes.add(raw.hash);
            hints.include(raw.bank, raw.guid, raw.from, decisions);
            for (BankImportCore.Decision d : decisions) {
                Line line = new Line();
                line.decision = d;
                line.bank = raw.bank;
                line.accountLabel = label(raw.account);
                line.budgetAccount = target.name;
                line.accountId = target.id;
                line.onBudget = target.onBudget;
                line.lastKey = lastKey;
                line.restoreDeferred(deferred);
                if (d.action == BankImportCore.Action.MATCH || d.action == BankImportCore.Action.UPDATE
                    || d.action == BankImportCore.Action.STALE || d.action == BankImportCore.Action.ALREADY) line.matchId = d.candidates.get(0).id;
                if (d.action == BankImportCore.Action.SCHEDULE) line.schedule = d.schedules.get(0);
                planned.lines.add(line);
            }
        }
        nameLines(planned.lines, hints.resolve(), rules, store);
        findMistakes(planned, store);
        return planned;
    }

    /** New bank lines: a similar amount typed in the same account, or the purchase typed into another account. */
    private static void findMistakes(Planned planned, BankImportStore store) {
        java.util.Set<Long> taken = linkedIds(planned.lines, new java.util.HashSet<>());
        Map<Long, List<BankImportCore.Existing>> others = new java.util.HashMap<>();
        for (Line line : planned.lines) {
            BankImportCore.Decision d = line.decision;
            if (d.action != BankImportCore.Action.NEW || line.matchId > 0 || line.schedule != null || d.row.pending || d.amount == 0) continue;
            AccountCheck check = null;
            for (AccountCheck c : planned.checks) if (c.accountId == line.accountId) check = c;
            if (check != null) line.mistakes.addAll(BankImportCore.mistakes(d, line.payee, check.existing, taken, false, 2));
            if (!others.containsKey(line.accountId) && check != null) {
                others.put(line.accountId, store.otherAccounts(line.accountId, shift(check.from, -BankImportCore.REGISTER_DAYS),
                    BankImportStore.today(0)));
            }
            List<BankImportCore.Existing> pool = others.get(line.accountId);
            if (pool != null) line.mistakes.addAll(BankImportCore.mistakes(d, line.payee, pool, taken, true, 3));
        }
    }

    /** Lines that still wait for the user: anything but already imported, skipped or deferred. */
    private static boolean open(Line line) {
        BankImportCore.Action a = line.decision.action;
        return a != BankImportCore.Action.ALREADY && a != BankImportCore.Action.UNSUPPORTED;
    }

    /** Entries that review lines link to or offer for a choice, plus {@code extra} (saved during this review). */
    static java.util.Set<Long> linkedIds(List<Line> lines, java.util.Set<Long> extra) {
        java.util.Set<Long> linked = new java.util.HashSet<>(extra);
        for (Line line : lines) {
            // A deferred bank line will not be saved now: the entry it points to is still unconfirmed.
            if (line.deferred) continue;
            if (line.matchId > 0) linked.add(line.matchId);
            if (line.moveFrom != null) linked.add(line.moveFrom.id);
            if (line.needsChoice()) for (BankImportCore.Existing e : line.decision.candidates) linked.add(e.id);
        }
        return linked;
    }

    /** Background download finished: plan it and update the drawer entry and the checkpoints. */
    static void summarizeSnapshot(Context context, BankSync.Snapshot snapshot) throws Exception {
        BankImportStore store = BankImportStore.open(context);
        if (!store.key.equals(snapshot.budgetKey)) return;
        Planned planned = plan(context, store, snapshot);
        summarize(context, store, planned.lines, planned.checks, new java.util.HashSet<>());
    }

    /**
     * The drawer's "Z banku" text, the balance-difference flag per YNAB account and the clean checkpoint: set when
     * the balance equals the bank's, no bank line waits (deferred ones included) and nothing is unconfirmed.
     */
    static void summarize(Context context, BankImportStore store, List<Line> lines, List<AccountCheck> checks,
                          java.util.Set<Long> saved) {
        SharedPreferences.Editor edit = EnableBankingStore.prefs(context).edit();
        java.util.Set<Long> linked = linkedIds(lines, saved);
        int todo = 0;
        for (Line line : lines) if (open(line) && !line.deferred) todo++;
        int unconfirmed = 0;
        boolean mismatch = false;
        for (AccountCheck check : checks) {
            List<BankImportCore.Existing> missing = BankImportCore.unconfirmed(check.existing, linked, check.from, check.until);
            unconfirmed += missing.size();
            BalanceCheck balance;
            try {
                balance = compare(check, store.balance(check.accountId));
            } catch (RuntimeException closed) {
                balance = null;
            }
            boolean differs = balance != null && balance.diff != 0;
            mismatch |= differs;
            edit.putBoolean(BankSync.mismatchKey(store.key, check.guid), differs);
            boolean waiting = false;
            for (Line line : lines) if (line.accountId == check.accountId && open(line)) waiting = true;
            if (balance != null && !differs && !waiting && missing.isEmpty()) {
                for (String hash : check.hashes) edit.putString(BankSync.cleanKey(store.key, hash), BankImportStore.today(0));
            }
        }
        StringBuilder text = new StringBuilder(tr("From the bank", "Z banku"));
        if (todo > 0) text.append(" · ").append(todo).append(tr(" to do", " do zrobienia"));
        if (unconfirmed > 0) text.append(" · ").append(unconfirmed).append(tr(" only in YNAB", " tylko w YNAB"));
        if (mismatch) text.append(tr(" · ⚠ balance", " · ⚠ saldo"));
        if (todo == 0 && unconfirmed == 0 && !mismatch && !checks.isEmpty()) text.append(" · ✓");
        edit.putString("drawer_summary", text.toString()).apply();
    }

    /** YNAB against the bank for one account; null without a comparable bank balance. */
    static final class BalanceCheck {
        String label;
        long diff, holds, waitingAmount;
        int pending;
        /** Recent YNAB entries the bank has not booked yet (typed in or from a notification): likely in the holds. */
        int waiting;
        /** The bank wrote more decimals than the budget keeps. */
        boolean precision;
    }

    static BalanceCheck compare(AccountCheck check, long ynab) {
        if (check.bank.isEmpty()) return null;
        EnableBankingCore.Balance available = null;
        EnableBankingCore.Balance booked = null;
        for (EnableBankingCore.Balance b : check.bank) {
            if (b.label.equals("dostępne") && available == null) available = b;
            if (b.label.equals("zaksięgowane") && booked == null) booked = b;
        }
        // Compare with the booked balance when the bank gives it: holds are not in it, and some banks
        // (PKO) never return pending lines, so the available balance can't match YNAB until they are booked.
        EnableBankingCore.Balance base = booked != null ? booked : check.bank.get(0);
        BalanceCheck out = new BalanceCheck();
        out.label = base.label;
        try {
            long bank = new java.math.BigDecimal(base.amount).movePointRight(check.scale).longValueExact();
            long compared = ynab;
            if (base == booked) {
                // Pending lines already imported (e.g. Revolut) are in YNAB but not yet in the booked balance.
                for (BankImportCore.Existing e : check.existing) {
                    if (e.deleted || BankImportCore.pendingMarkers(e.memo).isEmpty()) continue;
                    compared -= e.amount;
                    out.pending++;
                }
                // Entered in YNAB in the last days and not booked yet (PKO gives no pending lines): a hold at most.
                String recent = BankImportStore.today(BankImportCore.BOOKING_DAYS);
                long waitingAmount = 0;
                int waiting = 0;
                for (BankImportCore.Existing e : check.existing) {
                    if (e.deleted || e.adjustment || e.cleared != 0 || !BankImportCore.markers(e.memo).isEmpty()
                        || e.date.compareTo(recent) < 0) continue;
                    waitingAmount += e.amount;
                    waiting++;
                }
                // Only what the bank's holds can cover: once the purchase is booked the hold is gone, and a typo or a
                // duplicate left in YNAB shows as a difference at once.
                long holds = available == null ? Long.MAX_VALUE
                    : bank - new java.math.BigDecimal(available.amount).movePointRight(check.scale).longValueExact();
                if (waiting > 0 && -waitingAmount <= Math.max(0, holds) && waitingAmount <= 0) {
                    compared -= waitingAmount;
                    out.waitingAmount = waitingAmount;
                    out.waiting = waiting;
                }
            }
            out.diff = compared - bank;
            if (base == booked && available != null) {
                out.holds = bank - new java.math.BigDecimal(available.amount).movePointRight(check.scale).longValueExact();
            }
        } catch (ArithmeticException tooPrecise) {
            out.precision = true;
            return null;
        }
        return out;
    }

    private void fetchForImport(boolean autoSave) {
        fetchForImport(autoSave, true, false);
    }

    /** force: ask the bank even when the last download is younger than 15 minutes; wide: ignore the checkpoint. */
    private void fetchForImport(boolean autoSave, boolean force, boolean wide) {
        final int selectedGeneration = ++generation;
        work(tr("Downloading from the bank…", "Pobieranie z banku…"), () -> {
            BankImportStore store = BankImportStore.open(this);
            BankSync.Snapshot snapshot = BankSync.obtain(this, force, wide);
            Planned planned = plan(this, store, snapshot);
            List<Line> lines = planned.lines;
            final String budgetKey = store.key;
            String message = lines.isEmpty() && planned.checks.isEmpty() ? tr("No assigned accounts to download.", "Brak przypisanych rachunków do pobrania.") : null;
            java.util.Set<Long> savedIds = new java.util.HashSet<>();
            if (autoSave && EnableBankingStore.prefs(this).getBoolean("auto_save", false) && store.writable()) {
                List<Line> automatic = new ArrayList<>();
                for (Line l : lines) if (l.automatic(store)) automatic.add(l);
                if (!automatic.isEmpty()) {
                    BankImportStore.Result saved = store.save(writes(automatic));
                    message = describe(saved, tr("Saved without asking", "Zapisano bez pytania"));
                    java.util.Iterator<Line> it = automatic.iterator();
                    while (it.hasNext()) if (!saved.saved.contains(it.next().decision)) it.remove();
                    lines.removeAll(automatic);
                    remember(lines, automatic);
                    for (Line l : automatic) if (l.matchId > 0) savedIds.add(l.matchId);
                }
            }
            summarize(this, store, lines, planned.checks, savedIds);
            for (Line l : lines) l.selected = false;
            final List<Line> remaining = lines;
            final long time = snapshot.time;
            final boolean checkpoint = planned.checkpoint;
            runOnUiThread(() -> {
                if (selectedGeneration != generation) return;
                review.clear();
                review.addAll(remaining);
                checks.clear();
                checks.addAll(planned.checks);
                confirmedIds.clear();
                confirmedIds.addAll(savedIds);
                laterIds.clear();
                reviewBudget = budgetKey;
                fetchedAt = time;
                fetchedFromCheckpoint = checkpoint;
                resetReviewControls();
                render();
            });
            return message;
        });
    }

    /** After a save or a correction here: the drawer counter and the checkpoint follow the current review. */
    private void refreshSummary(BankImportStore store) {
        summarize(this, store, review, checks, confirmedIds);
    }

    /** Payee, rule, suggested category and initial choice for freshly planned lines (also driven by the device probe). */
    static void nameLines(List<Line> lines, Map<BankRow,String> named, List<PayeeRules.Rule> rules, BankImportStore store) {
        for (Line line : lines) {
            BankImportCore.Decision d = line.decision;
            String bankPayee = derivedPayee(d.row);
            String fromNotification = named.get(d.row);
            line.payeeFromNotification = fromNotification != null;
            line.payee = line.payeeFromNotification ? fromNotification : bankPayee;
            line.source = line.payee;
            // A rule may be written for the notification's shop name or for the bank's own text.
            // A line without any name only carries its type ("BLIK"): an old rule for that word must not rename every payment.
            boolean anonymous = d.row.genericPayee && !line.payeeFromNotification;
            PayeeRules.Rule rule = anonymous ? null : PayeeRules.find(line.source, rules);
            if (rule == null && line.payeeFromNotification) rule = PayeeRules.find(bankPayee, rules);
            if (rule != null) {
                line.payee = rule.payee;
                line.payeeFromRule = true;
            }
            // History of the word "BLIK" says nothing about this shop: an unnamed line waits for the user's category.
            if (d.action == BankImportCore.Action.NEW && line.onBudget && (!anonymous || line.payeeFromRule)) {
                line.categoryId = store.suggestCategory(line.payee, d.amount > 0);
            }
            // A hold that disappeared or a new payment near a schedule needs an explicit choice.
            line.selected = d.action == BankImportCore.Action.MATCH || d.action == BankImportCore.Action.UPDATE
                || d.action == BankImportCore.Action.SCHEDULE
                || (d.action == BankImportCore.Action.NEW && d.schedules.isEmpty() && (line.categoryId > 0 || !line.onBudget));
        }
    }

    static String shift(String date, int days) {
        java.util.Calendar c = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"), Locale.ROOT);
        c.clear();
        c.set(Integer.parseInt(date.substring(0, 4)), Integer.parseInt(date.substring(5, 7)) - 1, Integer.parseInt(date.substring(8, 10)));
        c.add(java.util.Calendar.DAY_OF_YEAR, days);
        return String.format(Locale.ROOT, "%04d-%02d-%02d", c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH) + 1,
            c.get(java.util.Calendar.DAY_OF_MONTH));
    }

    private boolean matchesScope(Line line) {
        if (reviewAccount != 0 && line.accountId != reviewAccount) return false;
        if (reviewQuery.isEmpty()) return true;
        BankRow row = line.decision.row;
        BankImportCore.Existing entry = line.decision.existing(line.matchId);
        String searchable = searchKey(line.payee + " " + row.payee + " " + row.memo + " " + row.date
            + " " + row.amount + " " + row.amount.replace('.', sep()) + " " + row.currency + " " + line.budgetAccount
            + (entry == null ? "" : " " + entry.payee + " " + entry.date)
            + (line.transferAccount == null ? "" : " " + line.transferAccount.name)
            + (line.schedule == null ? "" : " " + line.schedule.payee));
        for (String token : reviewQuery.split(" +")) if (!searchable.contains(token)) return false;
        return true;
    }

    private static String searchKey(String text) {
        return java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFD)
            .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).replace('ł', 'l').replace(',', '.').trim();
    }

    private boolean visible(Line line) {
        if (line.deferred || reviewFilter == ReviewFilter.DEFERRED || reviewFilter == ReviewFilter.SELECTED) {
            return matchesScope(line) && reviewFilter.includes(line);
        }
        return matchesScope(line) && (reviewFilter.includes(line) || filterPage.contains(line));
    }

    private void resetReviewControls() {
        reviewQuery = "";
        searchText = "";
        reviewAccount = 0;
        resetFilter(ReviewFilter.TODO);
    }

    private void resetFilter(ReviewFilter filter) {
        reviewFilter = filter;
        reviewScroll = null;
        filterPage.clear();
        if (filter != ReviewFilter.ALL && filter != ReviewFilter.DEFERRED && filter != ReviewFilter.SELECTED
            && filter != ReviewFilter.LINKED) {
            for (Line line : review) if (filter.includes(line) && matchesScope(line)) filterPage.add(line);
        }
    }

    private void chooseReviewFilter() {
        ReviewFilter[] filters = ReviewFilter.values();
        List<String> options = new ArrayList<>();
        for (ReviewFilter filter : filters) {
            int count = 0;
            for (Line line : review) if (matchesScope(line) && filter.includes(line)) count++;
            options.add(filter.label + " (" + count + ")");
        }
        choose(tr("Transaction filter", "Filtr operacji"), options, i -> {
            resetFilter(filters[i]);
            render();
        });
    }

    private void editReviewSearch() {
        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setHint(tr("Name, amount, date or account", "Nazwa, kwota, data lub konto"));
        search.setText(searchText);
        search.selectAll();
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(tr("Search the download", "Szukaj w pobraniu"))
            .setView(search).setPositiveButton(tr("Search", "Szukaj"), (d, i) -> setReviewSearch(search.getText().toString()))
            .setNeutralButton(tr("Clear", "Wyczyść"), (d, i) -> setReviewSearch(""))
            .setNegativeButton(tr("Cancel", "Anuluj"), null).create();
        dialog.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        search.requestFocus();
        dialog.show();
    }

    private void setReviewSearch(String text) {
        searchText = text.trim();
        reviewQuery = searchKey(searchText);
        resetFilter(reviewFilter);
        render();
    }

    private Button actionButton(LinearLayout parent, String label, Runnable action) {
        Button button = new Button(this);
        button.setAllCaps(false);
        button.setText(label);
        button.setEnabled(!busy);
        button.setOnClickListener(v -> action.run());
        parent.addView(button, new LinearLayout.LayoutParams(0, -2, 1));
        return button;
    }

    private void renderReview(final BankImportStore store) {
        setTitle(tr("Bank transactions", "Operacje z banku"));
        Map<Long,String> accounts = new java.util.LinkedHashMap<>();
        for (Line line : review) accounts.put(line.accountId, line.budgetAccount);
        LinearLayout chips = new LinearLayout(this);
        chips.setPadding(dp(8), dp(4), dp(8), 0);
        for (final ReviewFilter chipFilter : new ReviewFilter[]{ReviewFilter.TODO, ReviewFilter.LINKED, ReviewFilter.ATTENTION}) {
            int count = 0;
            for (Line line : review) if (matchesScope(line) && chipFilter.includes(line)) count++;
            Button chip = actionButton(chips, chipFilter.label + " " + count, () -> {
                resetFilter(chipFilter);
                render();
            });
            chip.setTextSize(13);
            chip.setContentDescription(tr("Filter · ", "Filtr · ") + chipFilter.label + " · " + count);
            // The active filter stays fully opaque; the other two are dimmed.
            if (chipFilter != reviewFilter) chip.setAlpha(0.6f);
        }
        Button find = smallButton(chips, searchText.isEmpty() ? "\uD83D\uDD0D" : "\uD83D\uDD0D·", this::editReviewSearch);
        find.setContentDescription(searchText.isEmpty() ? tr("Search", "Szukaj") : tr("Search · ", "Szukaj · ") + searchText);
        Button more = smallButton(chips, "⋯", () -> moreReviewActions(accounts));
        more.setContentDescription(tr("More filters and options", "Więcej filtrów i opcji"));
        layout.addView(chips, 0);

        List<Line> marked = new ArrayList<>();
        for (Line line : review) if (line.selected && line.canMark()) marked.add(line);
        if (!marked.isEmpty()) layout.addView(selectionBar(store, marked), 1);

        int shownCount = 0;
        for (Line line : review) if (visible(line)) shownCount++;
        boolean chipFilter = reviewFilter == ReviewFilter.TODO || reviewFilter == ReviewFilter.LINKED || reviewFilter == ReviewFilter.ATTENTION;
        note(store.budgetName() + " · " + shownCount + tr(" of ", " z ") + review.size() + tr(" transactions", " operacji")
            + (chipFilter ? "" : tr(" · filter: ", " · filtr: ") + reviewFilter.label)
            + (searchText.isEmpty() ? "" : tr(" · searching: ", " · szukasz: ") + searchText)
            + (reviewAccount == 0 ? "" : tr(" · account: ", " · konto: ") + accounts.getOrDefault(reviewAccount, "YNAB"))
            + (reviewFilter.explanation.isEmpty() ? "" : "\n" + reviewFilter.explanation));
        if (!chipFilter || !searchText.isEmpty() || reviewAccount != 0) button(tr("Show everything to do", "Pokaż wszystko do zrobienia"), () -> {
            reviewQuery = "";
            searchText = "";
            reviewAccount = 0;
            resetFilter(ReviewFilter.TODO);
            render();
        });

        renderAccountChecks(store);

        List<Line> displayed = new ArrayList<>();
        for (Line line : review) if (visible(line)) displayed.add(line);
        java.util.Collections.sort(displayed, (a, b) -> b.decision.row.date.compareTo(a.decision.row.date));

        if (!store.writable()) note(tr("Saving to this budget is off in the import settings.", "Zapis do tego budżetu jest wyłączony w ustawieniach importu."));
        if (busy) note(tr("Saving in the budget…", "Zapisywanie w budżecie…"));

        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setPadding(dp(16), dp(4), dp(16), dp(8));
        TextView hiddenSelected = new TextView(this);
        footer.addView(hiddenSelected);
        hiddenSelected.setOnClickListener(v -> {
            if (busy) return;
            reviewQuery = "";
            searchText = "";
            reviewAccount = 0;
            resetFilter(ReviewFilter.SELECTED);
            render();
        });
        LinearLayout actions = new LinearLayout(this);
        footer.addView(actions);
        Button back = new Button(this);
        back.setAllCaps(false);
        back.setText(tr("Back", "Wróć"));
        back.setEnabled(!busy);
        back.setOnClickListener(v -> closeReview());
        actions.addView(back);
        Button save = new Button(this);
        save.setAllCaps(false);
        save.setOnClickListener(v -> previewSave(store));
        actions.addView(save, new LinearLayout.LayoutParams(0, -2, 1));
        layout.addView(footer);
        updateReviewFooter(store, save, hiddenSelected);

        for (Line line : displayed) renderReviewLine(line, store, save, hiddenSelected);
        if (displayed.isEmpty()) note(tr("No results for this filter.", "Brak wyników dla tego filtra."));
        if (reviewFilter == ReviewFilter.TODO) {
            int linked = 0;
            for (Line line : review) if (matchesScope(line) && ReviewFilter.LINKED.includes(line)) linked++;
            if (linked > 0) {
                note("✓ " + linked + tr(" transactions already have an entry in YNAB. “Save all ready” marks them cleared.", " operacji ma już wpis w YNAB. „Zapisz wszystkie gotowe” oznaczy je jako rozliczone."));
                button(tr("Show matched (", "Pokaż połączone (") + linked + ")", () -> {
                    resetFilter(ReviewFilter.LINKED);
                    render();
                });
            }
        }
    }

    private Button smallButton(LinearLayout parent, String label, Runnable action) {
        Button button = new Button(this, null, android.R.attr.borderlessButtonStyle);
        button.setAllCaps(false);
        button.setText(label);
        button.setTextSize(18);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setEnabled(!busy);
        button.setOnClickListener(v -> action.run());
        parent.addView(button, new LinearLayout.LayoutParams(dp(44), -2));
        return button;
    }

    /** Less frequent filters, the account choice and "select visible" stay one tap away instead of on screen. */
    private void moreReviewActions(Map<Long,String> accounts) {
        List<String> options = new ArrayList<>();
        List<Runnable> actions = new ArrayList<>();
        for (final ReviewFilter filter : new ReviewFilter[]{ReviewFilter.ALL, ReviewFilter.UNCATEGORIZED, ReviewFilter.READY,
            ReviewFilter.SELECTED, ReviewFilter.DEFERRED, ReviewFilter.SAVED}) {
            int count = 0;
            for (Line line : review) if (matchesScope(line) && filter.includes(line)) count++;
            options.add(filter.label + " (" + count + ")");
            actions.add(() -> {
                resetFilter(filter);
                render();
            });
        }
        options.add(tr("Select all visible", "Zaznacz wszystkie widoczne"));
        actions.add(() -> {
            for (Line line : review) if (visible(line) && line.canMark() && line.decision.action != BankImportCore.Action.STALE) line.selected = true;
            render();
        });
        if (accounts.size() > 1) {
            final List<Long> ids = new ArrayList<>(accounts.keySet());
            final List<String> names = new ArrayList<>(accounts.values());
            ids.add(0, 0L);
            names.add(0, tr("All accounts", "Wszystkie konta"));
            options.add(tr("YNAB account: ", "Konto YNAB: ") + (reviewAccount == 0 ? tr("all", "wszystkie") : accounts.getOrDefault(reviewAccount, "YNAB")) + "…");
            actions.add(() -> choose(tr("YNAB account", "Konto YNAB"), names, i -> {
                reviewAccount = ids.get(i);
                resetFilter(reviewFilter);
                render();
            }));
        }
        options.add(tr("Download now", "Pobierz teraz"));
        actions.add(() -> fetchForImport(false, true, false));
        options.add(tr("Download the last 90 days…", "Pobierz 90 dni wstecz…"));
        actions.add(() -> confirm(tr("Download the last 90 days", "Pobierz 90 dni wstecz"), tr("Skips the checkpoint and downloads the last ", "Pomija punkt kontrolny i pobiera z banku ostatnie ") + (BankSync.SYNC_DAYS_BACK + 1)
            + tr(" days from the bank. Older gaps go to the review, and “In YNAB but not at the bank” covers the whole period. ", " dni. Starsze braki trafią do przeglądu, a lista „W YNAB, ale nie w banku” obejmie cały ten okres. ")
            + tr("The budget changes only after “Save”.", "Budżet zmienia się dopiero po „Zapisz”."), () -> fetchForImport(false, true, true)));
        choose(tr("More", "Więcej"), options, i -> actions.get(i).run());
    }

    /** Shown only while something is ticked, so the list starts right below the filters. */
    private LinearLayout selectionBar(final BankImportStore store, final List<Line> marked) {
        LinearLayout bar = new LinearLayout(this);
        bar.setPadding(dp(8), 0, dp(8), 0);
        bar.setGravity(android.view.Gravity.CENTER_VERTICAL);
        TextView count = new TextView(this);
        int missing = 0;
        for (Line line : marked) if (!line.canSelect()) missing++;
        count.setText(tr("Selected: ", "Zaznaczone: ") + marked.size() + (missing == 0 ? "" : " (" + missing + tr(" without a category)", " bez kategorii)")));
        count.setTypeface(null, android.graphics.Typeface.BOLD);
        count.setPadding(dp(8), 0, dp(4), 0);
        bar.addView(count, new LinearLayout.LayoutParams(0, -2, 1));
        final List<Line> categorizable = new ArrayList<>();
        final List<Line> deferrable = new ArrayList<>();
        for (Line line : marked) {
            if (line.categorizable()) categorizable.add(line);
            if (line.canDefer()) deferrable.add(line);
        }
        if (!categorizable.isEmpty()) smallText(bar, tr("Category", "Kategoria"), () -> pickCategory(store,
            tr("Category for selected (", "Kategoria dla zaznaczonych (") + categorizable.size() + ")", category -> {
                for (Line line : categorizable) line.categoryId = category;
                render();
                toast(tr("Category assigned to ", "Przypisano kategorię ") + categorizable.size() + tr(" transactions. Nothing is saved yet.", " operacjom. Nic jeszcze nie zapisano."));
            }));
        if (!deferrable.isEmpty()) smallText(bar, tr("Defer", "Odłóż"), () -> deferAll(deferrable));
        smallText(bar, "✕", () -> {
            for (Line line : review) line.selected = false;
            render();
        }).setContentDescription(tr("Deselect all", "Odznacz wszystkie"));
        return bar;
    }

    private Button smallText(LinearLayout parent, String label, Runnable action) {
        Button button = new Button(this, null, android.R.attr.borderlessButtonStyle);
        button.setAllCaps(false);
        button.setText(label);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setEnabled(!busy);
        button.setOnClickListener(v -> action.run());
        parent.addView(button);
        return button;
    }

    private void deferAll(List<Line> lines) {
        int done = 0;
        for (Line line : lines) {
            if (busy || !line.canDefer()) continue;
            if (!EnableBankingStore.setDeferred(this, line.lastKey, line.deferMarker(), true)) continue;
            line.deferred = true;
            line.selected = false;
            filterPage.remove(line);
            done++;
        }
        render();
        toast(done == lines.size() ? tr("Deferred ", "Odłożono ") + done + tr(". You will find them in ⋯ → Deferred.", ". Znajdziesz je w ⋯ → Odłożone.")
            : tr("Deferred ", "Odłożono ") + done + tr(" of ", " z ") + lines.size() + tr(". Try again for the rest.", ". Spróbuj ponownie dla pozostałych."));
    }

    /** Suggested category from this payee's history first, then all categories. */
    private void pickLineCategory(final Line line, final BankImportStore store) {
        final List<BankImportStore.Category> all = store.categories();
        final List<Long> ids = new ArrayList<>();
        final List<String> names = new ArrayList<>();
        long suggested = line.anonymous() ? 0 : store.suggestCategory(line.payee, line.decision.amount > 0);
        if (suggested > 0) {
            ids.add(suggested);
            names.add("★ " + store.categoryName(suggested) + tr(" (as before for this payee)", " (jak poprzednio dla tego płatnika)"));
        }
        for (BankImportStore.Category k : all) {
            ids.add(k.id);
            names.add(k.group + ": " + k.name);
        }
        new AlertDialog.Builder(this).setTitle(reviewName(line) + " · " + line.decision.row.amount.replace('.', sep()) + " " + line.decision.row.currency)
            .setItems(names.toArray(new String[0]), (dialog, which) -> {
                line.categoryId = ids.get(which);
                render();
            }).setNegativeButton(tr("Cancel", "Anuluj"), null).show();
    }

    private void renderReviewLine(Line line, BankImportStore store, Button save, TextView hiddenSelected) {
        LinearLayout item = new LinearLayout(this);
        item.setGravity(android.view.Gravity.CENTER_VERTICAL);
        // The same card as in "To review" (notifications), so both inboxes read the same way.
        item.setBackground(AddonTheme.cardSurface(this));
        item.setPadding(0, dp(6), dp(4), dp(6));
        if (line.canMark()) {
            CheckBox check = new CheckBox(this);
            check.setContentDescription(tr("Select transaction · ", "Zaznacz operację · ") + reviewName(line));
            check.setChecked(line.selected);
            check.setEnabled(!busy && store.writable());
            check.setOnCheckedChangeListener((b, on) -> {
                line.selected = on;
                // The selection bar and the footer depend on the ticked set; render keeps the scroll position.
                render();
            });
            item.addView(check, new LinearLayout.LayoutParams(dp(42), dp(48)));
        } else {
            item.addView(new View(this), new LinearLayout.LayoutParams(dp(42), dp(1)));
        }
        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setMinimumHeight(dp(56));
        details.setPadding(0, dp(4), 0, dp(4));
        android.util.TypedValue selectable = new android.util.TypedValue();
        if (getTheme().resolveAttribute(android.R.attr.selectableItemBackground, selectable, true)) {
            details.setBackgroundResource(selectable.resourceId);
        }
        details.setEnabled(!busy);
        details.setOnClickListener(v -> showReviewDetails(line, store));
        LinearLayout primary = new LinearLayout(this);
        primary.setGravity(android.view.Gravity.CENTER_VERTICAL);
        TextView name = new TextView(this);
        name.setText(reviewName(line));
        name.setTextSize(15);
        name.setTypeface(null, android.graphics.Typeface.BOLD);
        name.setTextColor(AddonTheme.titleColor(this));
        name.setMaxLines(2);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        primary.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
        BankRow row = line.decision.row;
        TextView amount = new TextView(this);
        amount.setText(row.amount.replace('.', sep()) + (row.currency.isEmpty() ? "" : " " + row.currency));
        amount.setTypeface(null, android.graphics.Typeface.BOLD);
        amount.setTextColor(AddonTheme.titleColor(this));
        amount.setPadding(dp(6), 0, dp(8), 0);
        primary.addView(amount);
        details.addView(primary);
        String name0 = reviewName(line);
        String type = row.typeLabel == null || row.typeLabel.isEmpty() || name0.startsWith(row.typeLabel) ? "" : " · " + row.typeLabel;
        String origin = line.payeeFromNotification ? tr(" · from a notification", " · z alertu") : line.payeeFromRule ? tr(" · rule", " · reguła")
            : row.payeeFromDescription && line.payee.equals(line.source) ? tr(" · from the bank description", " · z opisu banku") : "";
        addReviewCaption(details, row.date + type + origin + " · " + line.budgetAccount);
        boolean chip = line.categorizable() && store.writable();
        if (!chip) addReviewCaption(details, shortReviewStatus(line));
        if (chip && line.decision.row.genericPayee && !line.payeeFromNotification && !line.payeeFromRule) {
            // BLIK and phone payments come without a shop name: pick the payee here; its usual category follows.
            Button payee = new Button(this, null, android.R.attr.borderlessButtonStyle);
            payee.setAllCaps(false);
            payee.setText(line.anonymous() ? tr("+ payee", "+ płatnik") : tr("Payee: ", "Płatnik: ") + line.payee + " ▾");
            payee.setContentDescription(tr("Payee · ", "Płatnik · ") + name0);
            payee.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
            payee.setMinHeight(dp(36));
            payee.setMinimumHeight(dp(36));
            payee.setPadding(0, 0, dp(8), 0);
            payee.setTextColor(AddonTheme.actionColor(this));
            payee.setEnabled(!busy);
            payee.setOnClickListener(v -> RuleDialog.pickPayee(this, picked -> {
                String chosen = picked == null ? "" : picked.trim();
                if (chosen.isEmpty()) return;
                line.payee = chosen;
                if (line.onBudget) {
                    long suggested = store.suggestCategory(chosen, line.decision.amount > 0);
                    if (suggested > 0) line.categoryId = suggested;
                }
                line.selected = line.canSelect();
                render();
            }));
            details.addView(payee, new LinearLayout.LayoutParams(-2, -2));
        }
        if (chip) {
            Button category = new Button(this, null, android.R.attr.borderlessButtonStyle);
            category.setAllCaps(false);
            category.setText(line.categoryId > 0 ? store.categoryName(line.categoryId) + " ▾" : tr("+ category", "+ kategoria"));
            category.setContentDescription(tr("Category · ", "Kategoria · ") + name0);
            category.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
            category.setMinHeight(dp(36));
            category.setMinimumHeight(dp(36));
            category.setPadding(0, 0, dp(8), 0);
            category.setTextColor(AddonTheme.actionColor(this));
            category.setEnabled(!busy);
            category.setOnClickListener(v -> pickLineCategory(line, store));
            details.addView(category, new LinearLayout.LayoutParams(-2, -2));
        }
        item.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
        Button open = new Button(this, null, android.R.attr.borderlessButtonStyle);
        open.setText("›");
        open.setTextSize(22);
        open.setContentDescription(tr("Details · ", "Szczegóły · ") + reviewName(line));
        open.setMinWidth(0);
        open.setMinimumWidth(0);
        open.setPadding(0, 0, 0, 0);
        open.setEnabled(!busy);
        open.setOnClickListener(v -> showReviewDetails(line, store));
        item.addView(open, new LinearLayout.LayoutParams(dp(44), dp(48)));
        LinearLayout.LayoutParams cardSize = new LinearLayout.LayoutParams(-1, -2);
        cardSize.bottomMargin = dp(8);
        page.addView(item, cardSize);
    }

    private void addReviewCaption(LinearLayout detail, String content) {
        TextView caption = new TextView(this);
        caption.setText(content);
        caption.setTextSize(13);
        caption.setMaxLines(1);
        caption.setEllipsize(android.text.TextUtils.TruncateAt.END);
        detail.addView(caption);
    }

    private static String reviewName(Line line) {
        BankImportCore.Existing e = line.decision.existing(line.matchId);
        if (e != null && e.payee != null && !e.payee.trim().isEmpty()) return e.payee;
        if (line.schedule != null && line.schedule.payee != null && !line.schedule.payee.trim().isEmpty()) return line.schedule.payee;
        if (line.anonymous()) return unnamed(line.decision.row);
        if (!line.payee.isEmpty()) return line.payee;
        return tr("The bank gave no payee", "Bank nie podał płatnika");
    }

    /** "BLIK, nieznany sklep" instead of a bank code that looks like a payee. */
    private static String unnamed(BankRow row) {
        String type = row.typeLabel == null || row.typeLabel.isEmpty() ? tr("Transaction", "Operacja") : row.typeLabel;
        return type + (row.purchase ? tr(", unknown shop", ", nieznany sklep") : tr(", no name", ", bez nazwy"));
    }

    private static String shortReviewStatus(Line line) {
        BankImportCore.Action a = line.decision.action;
        if (line.deferred) return tr("Deferred", "Odłożona");
        if (a == BankImportCore.Action.ALREADY) return tr("Already imported", "Już zaimportowano");
        if (a == BankImportCore.Action.UNSUPPORTED) return tr("Skipped · ", "Pominięta · ") + line.decision.reason;
        if (a == BankImportCore.Action.STALE) return tr("Check the released hold", "Sprawdź zwolnioną blokadę");
        if (line.decision.updatesHold(line.matchId)) return tr("Will settle the hold", "Rozliczy blokadę");
        if (line.schedule != null) return tr("Will enter the scheduled transaction", "Wprowadzi zlecenie");
        if (line.matchId > 0) {
            // Show what it links to: the bank's legal name and the user's short payee often differ.
            BankImportCore.Existing entry = line.decision.existing(line.matchId);
            if (entry == null) return tr("Will match a YNAB entry", "Połączy się z wpisem YNAB");
            String payee = entry.payee == null || entry.payee.trim().isEmpty() ? tr("entry without a payee", "wpis bez płatnika") : entry.payee.trim();
            return tr("In YNAB: ", "W YNAB: ") + payee + " · " + entry.date.substring(8, 10) + "." + entry.date.substring(5, 7)
                + (line.fix() == null ? "" : tr(" · amount fixed from ", " · popr. kwoty z ") + money(line.fix(), line.decision.scale).replace('.', sep()));
        }
        if (line.moveFrom != null) return tr("Will move the entry from “", "Przeniesie wpis z „") + line.moveFrom.accountName + "”";
        if (line.asksAboutMistake()) {
            BankImportCore.Existing e = line.mistakes.get(0);
            return tr("Similar entry", "Podobny wpis") + (e.accountId > 0 ? tr(" in “", " w „") + e.accountName + "”" : "") + ": "
                + money(e.amount, line.decision.scale).replace('.', sep()) + " · " + e.date.substring(8, 10) + "." + e.date.substring(5, 7);
        }
        if (line.needsChoice()) return !line.decision.candidates.isEmpty() ? tr("Check the similar entry", "Sprawdź podobny wpis") : tr("Check the scheduled transaction", "Sprawdź zlecenie");
        if (line.missingDetails()) return (line.transferAccount == null ? tr("No entry · ", "Bez wpisu · ") : tr("Transfer · ", "Transfer · "))
            + (line.transferAccount == null && line.payee.isEmpty() ? tr("choose a payee", "wybierz płatnika") : tr("choose a category", "wybierz kategorię"));
        return line.transferAccount == null ? tr("Will add a new entry", "Doda nowy wpis") : tr("Will create a transfer", "Utworzy transfer");
    }

    private void showReviewDetails(Line line, BankImportStore store) {
        BankImportCore.Action action = line.decision.action;
        BankRow row = line.decision.row;
        String memo = row.memo == null ? "" : row.memo.trim();
        String bankDescription = (row.payee == null || row.payee.trim().isEmpty() ? tr("The bank gave no payee", "Bank nie podał płatnika") : row.payee)
            + (memo.isEmpty() ? "" : "\n" + memo);
        String origin = "";
        if (line.payeeFromNotification) origin += tr("\nName from a notification · ", "\nNazwa z powiadomienia · ") + line.source;
        if (line.payeeFromRule) origin += tr("\nPayee from a rule · ", "\nPłatnik po regule · ") + line.payee;
        String layout = tr("From the bank\n", "Z banku\n") + row.date + " · " + row.amount.replace('.', sep()) + " " + row.currency + "\n" + bankDescription + origin
            + tr("\n\nIn YNAB\n", "\n\nW YNAB\n") + line.budgetAccount + "\n" + (line.deferred ? tr("The transaction is deferred.", "Operacja jest odłożona.") : plannedRegisterChange(line, store));
        AlertDialog.Builder dialog = new AlertDialog.Builder(this).setTitle(reviewName(line)).setNegativeButton(tr("Close", "Zamknij"), null);
        Button defer = null;
        if (line.canDefer()) {
            LinearLayout content = new LinearLayout(this);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(dp(20), dp(12), dp(20), dp(8));
            TextView detail = new TextView(this);
            detail.setText(layout);
            detail.setTextSize(15);
            detail.setTextIsSelectable(true);
            content.addView(detail);
            defer = new Button(this, null, android.R.attr.borderlessButtonStyle);
            defer.setAllCaps(false);
            defer.setText(line.deferred ? tr("Back to the review", "Przywróć do przeglądu") : tr("Defer the transaction", "Odłóż operację"));
            content.addView(defer);
            ScrollView scroll = new ScrollView(this);
            scroll.addView(content);
            dialog.setView(scroll);
        } else {
            dialog.setMessage(layout);
        }
        if (line.canSelect() && store.writable()) dialog.setPositiveButton(
            action == BankImportCore.Action.STALE ? tr("Delete the entry", "Usuń wpis") : tr("Save only this one", "Zapisz tylko tę"), (d, i) -> saveReview(java.util.Collections.singletonList(line)));
        if (!line.deferred && action != BankImportCore.Action.ALREADY && action != BankImportCore.Action.UNSUPPORTED
            && action != BankImportCore.Action.UPDATE && action != BankImportCore.Action.STALE) {
            dialog.setNeutralButton(line.canSelect() ? tr("Change the choice…", "Zmień wybór…") : tr("Complete…", "Uzupełnij…"), (d, i) -> editLine(line, store));
        }
        AlertDialog shown = dialog.show();
        if (defer != null) defer.setOnClickListener(v -> {
            if (setLineDeferred(line, !line.deferred)) shown.dismiss();
        });
    }

    private boolean setLineDeferred(Line line, boolean defer) {
        if (!line.canDefer() || busy) return false;
        if (!EnableBankingStore.setDeferred(this, line.lastKey, line.deferMarker(), defer)) {
            toast(tr("Could not save the decision. Try again.", "Nie udało się zapisać decyzji. Spróbuj ponownie."));
            return false;
        }
        line.deferred = defer;
        line.selected = false;
        filterPage.remove(line);
        render();
        toast(defer ? tr("The transaction is in the Deferred filter.", "Operacja znajduje się w filtrze Odłożone.") : tr("The transaction is back in the review.", "Przywrócono operację do przeglądu."));
        return true;
    }

    private String plannedRegisterChange(Line line, BankImportStore store) {
        BankImportCore.Existing entry = line.decision.existing(line.matchId);
        if (entry == null) return changeLabel(line, store);
        String reason = "";
        if (line.decision.action == BankImportCore.Action.MATCH && !line.decision.candidates.isEmpty()
            && line.decision.candidates.get(0).id == entry.id) {
            int days = BankImportCore.dayDistance(entry.date, line.decision.row.date);
            reason = tr("\n\nWhy it matches: the same account and amount. ", "\n\nPowód dopasowania: to samo konto i kwota. ")
                + (days == 0 ? tr("The same date.", "Ta sama data.") : tr("Date difference: ", "Różnica dat: ") + days + tr(" days.", " dni."))
                + (line.decision.candidates.size() > 1 ? tr(" Other entries with this amount are further away in time or match another transaction.", " Inne wpisy z tą kwotą są dalej w czasie albo pasują do innej operacji.") : "");
        }
        return (entry.payee == null ? tr("Register entry", "Wpis w rejestrze") : entry.payee) + " · " + entry.date + " · "
            + money(entry.amount, line.decision.scale) + " " + line.decision.row.currency
            + (entry.categoryId > 0 ? tr("\nCategory · ", "\nKategoria · ") + store.categoryName(entry.categoryId) : "")
            + (entry.cleared == 2 ? tr("\nReconciled", "\nUzgodniony") : entry.cleared == 1 ? tr("\nCleared", "\nRozliczony") : tr("\nUncleared", "\nNierozliczony")) + "\n\n"
            + changeLabel(line, store) + reason;
    }

    private String changeLabel(Line l, BankImportStore store) {
        BankImportCore.Action a = l.decision.action;
        if (l.transferAccount != null) {
            String direction = l.decision.amount < 0 ? l.budgetAccount + " → " + l.transferAccount.name
                : l.transferAccount.name + " → " + l.budgetAccount;
            return tr("Will create two linked entries · ", "Utworzy dwa powiązane wpisy · ") + direction + (l.categoryRequired()
                ? " · " + (l.categoryId > 0 ? store.categoryName(l.categoryId) : tr("choose a category", "wybierz kategorię")) : "");
        }
        String status;
        if (a == BankImportCore.Action.ALREADY) {
            BankImportCore.Existing saved = l.decision.existing(l.matchId);
            status = saved != null && saved.deleted ? tr("The imported entry was deleted from the register.", "Wpis po imporcie usunięto z rejestru.") : tr("This transaction was imported before.", "Ta operacja została wcześniej zaimportowana.");
        }
        else if (a == BankImportCore.Action.UNSUPPORTED) status = tr("skipped: ", "pominięta: ") + l.decision.reason;
        else if (l.decision.updatesHold(l.matchId)) status = tr("Will settle the hold · set the amount ", "Rozliczy blokadę · ustawi kwotę ") + l.decision.row.amount.replace('.', sep()) + " " + l.decision.row.currency + tr(" and the date ", " i datę ") + l.decision.row.date;
        else if (a == BankImportCore.Action.STALE) status = tr("gone from the bank (hold released?) — select to DELETE the entry", "zniknęła z banku (blokada zwolniona?) — zaznacz, aby USUNĄĆ wpis");
        else if (l.schedule != null) status = tr("Will enter the occurrence of ", "Wprowadzi termin z ") + l.schedule.date
            + (l.schedule.transfer ? tr(" · creates both transfer entries", " · utworzy oba wpisy transferu") : tr(" · creates the entry", " · utworzy wpis"))
            + ("Once".equals(l.schedule.frequency) ? tr(" · ends the one-time schedule", " · zakończy jednorazowe zlecenie") : tr(" · moves the schedule to the next date", " · przesunie zlecenie na kolejny termin"))
            + (l.schedule.amount == l.decision.amount ? "" : tr(" · bank amount instead of ", " · kwota z banku zamiast ") + money(l.schedule.amount,l.decision.scale))
            + (l.decision.row.pending ? tr(" (pending)", " (oczekująca)") : "");
        else if (l.moveFrom != null) status = tr("Will add an entry here with the payee and category from “", "Doda wpis tutaj z płatnikiem i kategorią z „") + l.moveFrom.accountName + tr("” and delete that entry (", "” i usunie tamten wpis (")
            + money(l.moveFrom.amount, l.decision.scale) + " · " + l.moveFrom.date + ").";
        else if (l.matchId > 0) {
            BankImportCore.Existing e = l.decision.existing(l.matchId);
            status = l.fix() != null
                ? tr("Will match this entry and change its amount from ", "Połączy operację z tym wpisem i poprawi kwotę z ") + money(l.fix(), l.decision.scale) + tr(" to ", " na ")
                    + money(l.decision.amount, l.decision.scale) + tr(". Payee, category and the number of entries stay.", ". Zachowa płatnika, kategorię i liczbę wpisów.")
                : tr("Will match this entry. Amount, payee, category and the number of entries stay.", "Połączy operację z tym wpisem. Zachowa kwotę, płatnika, kategorię i liczbę wpisów.");
            BankImportCore.Existing adjustment = null;
            for (AccountCheck c : checks) if (c.accountId == l.accountId) adjustment = c.lastAdjustment;
            if (l.fix() != null && e != null && adjustment != null && e.date.compareTo(adjustment.date) <= 0) {
                status += tr("\n⚠ The entry is older than the balance adjustment of ", "\n⚠ Wpis jest sprzed wyrównania salda z ") + dayMonth(adjustment.date) + " (" + money(adjustment.amount, l.decision.scale)
                    + tr("). If the adjustment already covered this typo, the balance will change by the difference after saving.", "). Jeśli wyrównanie objęło już tę literówkę, po zapisie saldo zmieni się o różnicę.");
            }
            if (!l.decision.row.pending) {
                if (e != null) status += tr("\nKeeps the date ", "\nZachowa datę ") + e.date + ".";
                if (e != null && e.cleared == 0) status += tr("\nMarks the entry cleared.", "\nOznaczy wpis jako rozliczony.");
            }
        }
        else if (l.needsChoice()) status = (l.decision.reason.isEmpty() ? tr("Choose a match", "Wybierz dopasowanie") : l.decision.reason)
            + (l.decision.schedules.isEmpty() ? "" : tr(" · available schedules: ", " · dostępne zlecenia: ") + l.decision.schedules.size());
        else if (l.missingDetails()) {
            if (l.payee.trim().isEmpty()) status = tr("Choose a payee or a transfer", "Wybierz płatnika lub transfer");
            else status = tr("Choose a category or a transfer", "Wybierz kategorię lub transfer");
        }
        else status = (l.decision.row.pending ? tr("pending · new, uncleared · ", "oczekująca · nowa, nieuzgodniona · ") : tr("Will add a cleared entry · ", "Doda wpis rozliczony · "))
            + (l.categoryId > 0 ? store.categoryName(l.categoryId) : (l.onBudget ? tr("No category", "Brak kategorii") : tr("off budget", "poza budżetem")))
            + (l.payee.trim().isEmpty() ? tr(" · No payee", " · Brak płatnika") : "");
        return status;
    }

    private void updateReviewFooter(BankImportStore store, Button save, TextView hiddenSelected) {
        int selected = 0;
        int hidden = 0;
        for (Line line : review) {
            // Ticked lines still waiting for a category are counted in the label but cannot be saved yet.
            if (!line.selected || !line.canSelect()) continue;
            selected++;
            if (!visible(line)) hidden++;
        }
        int ready = savable(false).size();
        int marked = 0;
        for (Line line : review) if (line.selected && line.canMark()) marked++;
        save.setText(marked == 0 ? tr("Save all ready (", "Zapisz wszystkie gotowe (") + ready + ")"
            : tr("Save selected (", "Zapisz zaznaczone (") + (marked == selected ? "" + selected : selected + tr(" of ", " z ") + marked) + ")");
        save.setEnabled(!busy && (marked == 0 ? ready > 0 : selected > 0) && store.writable());
        hiddenSelected.setText(hidden + tr(" of the selected outside the filter · Show selected", " z zaznaczonych poza filtrem · Pokaż zaznaczone"));
        hiddenSelected.setVisibility(hidden == 0 ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onBackPressed() {
        if (reviewVisible) {
            closeReview();
        } else if (!busy && settingsExpanded) {
            settingsExpanded = false;
            render();
        } else if (!busy) {
            super.onBackPressed();
        }
    }

    private void closeReview() {
        if (busy) return;
        for (Line line : review) {
            if (line.canSelect() || line.needsAttention()) {
                confirm(tr("Close the review?", "Zamknąć przegląd?"), tr("You will see the unsaved transactions again at the next download.", "Przy następnym pobraniu ponownie zobaczysz niezapisane operacje."), this::clearReview);
                return;
            }
        }
        clearReview();
    }

    private void clearReview() {
        review.clear();
        resetReviewControls();
        render();
    }

    private static String reviewLabel(Line line) {
        BankRow row = line.decision.row;
        String header = row.date + " · " + row.amount.replace('.', sep()) + " " + row.currency + " · " + line.budgetAccount;
        String bank = derivedPayee(row);
        BankImportCore.Existing entry = line.decision.existing(line.matchId);
        if (entry != null) {
            return header + tr("\nYNAB: ", "\nYNAB: ") + (entry.payee == null ? "" : entry.payee) + " · " + entry.date
                + (bank.isEmpty() ? "" : tr("\nBank: ", "\nBank: ") + bank);
        }
        if (line.schedule != null) {
            return header + tr("\nYNAB schedule: ", "\nZlecenie YNAB: ") + scheduleLabel(line.schedule,line.decision.scale) + (bank.isEmpty() ? "" : tr("\nBank: ", "\nBank: ") + bank);
        }
        String source = line.payeeFromRule ? tr(" (rule: ", " (reguła: ") + line.source + ")" : line.payeeFromNotification ? tr(" (from a notification)", " (z powiadomienia)") : "";
        return header + "\n" + line.payee + source + (bank.isEmpty() || bank.equals(line.payee) ? "" : tr("\nBank: ", "\nBank: ") + bank);
    }

    /** A new rule renames the other lines in this review that still carry their original bank name. */
    private void applyRuleToReview(PayeeRules.Rule rule, BankImportStore store) {
        List<PayeeRules.Rule> one = java.util.Collections.singletonList(rule);
        for (Line other : review) {
            if (!other.payee.equals(other.source) || PayeeRules.find(other.source, one) == null) continue;
            other.payee = rule.payee;
            other.payeeFromRule = true;
            boolean plainNew = other.decision.action == BankImportCore.Action.NEW && other.matchId == 0 && other.schedule == null;
            if (plainNew && other.categoryId <= 0 && store.onBudget(other.accountId)) {
                other.categoryId = store.suggestCategory(other.payee, other.decision.amount > 0);

            }
        }
    }

    private interface CategoryChoice {
        void accept(long id);
    }

    private void pickCategory(BankImportStore store, CategoryChoice chosen) {
        pickCategory(store, tr("Category", "Kategoria"), chosen);
    }

    private void pickCategory(BankImportStore store, String title, CategoryChoice chosen) {
        final List<BankImportStore.Category> all = store.categories();
        final List<BankImportStore.Category> shown = new ArrayList<>(all);
        final List<String> names = new ArrayList<>();
        for (BankImportStore.Category k : all) names.add(k.group + ": " + k.name);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        final EditText filter = new EditText(this);
        filter.setHint(tr("Search categories", "Szukaj kategorii"));
        filter.setSingleLine(true);
        box.addView(filter);
        final android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(this,
            android.R.layout.simple_list_item_1, new ArrayList<>(names));
        android.widget.ListView list = new android.widget.ListView(this);
        list.setAdapter(adapter);
        box.addView(list, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
            (int) (360 * getResources().getDisplayMetrics().density)));
        final AlertDialog dialog = new AlertDialog.Builder(this).setTitle(title).setView(box).setNegativeButton(tr("Cancel", "Anuluj"), null).create();
        filter.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            public void afterTextChanged(android.text.Editable s) {
                // Group or category name, without Polish letters and case: "jedz" finds "Jedzenie".
                String needle = PayeeRules.normalize(s.toString());
                shown.clear();
                adapter.clear();
                for (int i = 0; i < all.size(); i++) {
                    if (PayeeRules.normalize(names.get(i)).contains(needle)) {
                        shown.add(all.get(i));
                        adapter.add(names.get(i));
                    }
                }
                adapter.notifyDataSetChanged();
            }
        });
        list.setOnItemClickListener((parent, view, position, id) -> {
            dialog.dismiss();
            chosen.accept(shown.get(position).id);
        });
        dialog.show();
    }

    private void editLine(final Line l, final BankImportStore store) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, 0);
        TextView info = new TextView(this);
        info.setText(tr("Bank: ", "Bank: ") + l.decision.row.date + " · " + l.decision.row.amount.replace('.', sep()) + " " + l.decision.row.currency
            + "\n" + (l.decision.row.payee == null || l.decision.row.payee.isEmpty() ? tr("(the bank gave no counterparty)", "(bank nie podał kontrahenta)") : l.decision.row.payee)
            + "\n" + l.decision.row.memo
            + tr("\n\nNotification · ", "\n\nPowiadomienie · ") + (l.payeeFromNotification ? l.source : tr("no unambiguous match", "brak jednoznacznego dopasowania"))
            + tr("\nEnable Banking account · ", "\nKonto Enable Banking · ") + l.accountLabel + " → " + l.budgetAccount
            + tr("\nYNAB payee · ", "\nPłatnik YNAB · ") + l.payee);
        info.setTextIsSelectable(true);
        box.addView(info);
        final EditText payee = new EditText(this);
        payee.setHint(tr("Payee", "Płatnik"));
        payee.setText(l.payee);
        payee.setSingleLine(true);
        box.addView(payee);
        Button pick = new Button(this);
        pick.setAllCaps(false);
        pick.setText(tr("Choose from the budget's payees…", "Wybierz z płatników w budżecie…"));
        pick.setOnClickListener(v -> RuleDialog.pickPayee(this, payee::setText));
        box.addView(pick);
        // "Remember": only a real shop name can become a rule; generic payment descriptions cannot.
        final CheckBox remember = new CheckBox(this);
        final EditText pattern = new EditText(this);
        boolean namable = PayeeRules.valid(l.source, "x") && (l.payeeFromNotification || !l.decision.row.genericPayee);
        if (namable) {
            remember.setText(tr("Remember: a bank name containing the text below → the payee above (also in later imports)", "Zapamiętaj: nazwa z banku zawierająca tekst poniżej → płatnik wyżej (także przy kolejnych importach)"));
            box.addView(remember);
            pattern.setText(l.source);
            pattern.setSingleLine(true);
            pattern.setHint(tr("Text from the bank name", "Tekst z nazwy z banku"));
            box.addView(pattern);
        }
        final AlertDialog[] dialog = new AlertDialog[1];
        Button transfer = new Button(this);
        transfer.setAllCaps(false);
        transfer.setText(l.transferAccount == null ? tr("Transfer between accounts…", "Transfer między kontami…") : tr("Transfer account: ", "Konto transferu: ") + l.transferAccount.name);
        transfer.setOnClickListener(v -> {
            dialog[0].dismiss();
            chooseTransfer(l, store);
        });
        box.addView(transfer);
        if (l.transferAccount != null) {
            Button ordinary = new Button(this);
            ordinary.setText(tr("Back to a regular entry", "Wróć do zwykłego wpisu"));
            ordinary.setAllCaps(false);
            ordinary.setOnClickListener(v -> {
                l.transferAccount = null;
                l.categoryId = 0;
                l.selected = false;
                dialog[0].dismiss();
                render();
            });
            box.addView(ordinary);
        }
        Button category = new Button(this);
        category.setAllCaps(false);
        category.setText(tr("Category: ", "Kategoria: ") + (l.categoryId > 0 ? store.categoryName(l.categoryId) : tr("choose…", "wybierz…")));
        category.setOnClickListener(v -> pickCategory(store, id -> {
            l.categoryId = id;
            l.payee = payee.getText().toString().trim();
            if (!l.canSelect()) l.selected = false;
            if (dialog[0] != null) dialog[0].dismiss();
            render();
        }));
        if (l.categoryRequired() && l.matchId == 0 && l.schedule == null) box.addView(category);
        for (final BankImportCore.Existing e : l.decision.candidates) {
            Button match = new Button(this);
            match.setAllCaps(false);
            match.setText(tr("Match the entry: ", "Połącz z wpisem: ") + e.date + " · " + money(e.amount, l.decision.scale)
                + " · " + (e.payee == null ? "" : e.payee) + (e.memo == null || e.memo.isEmpty() ? "" : " · " + e.memo));
            match.setOnClickListener(v -> {
                l.transferAccount = null;
                l.matchId = e.id;
                l.schedule = null;
                if (!l.canSelect()) l.selected = false;
                if (dialog[0] != null) dialog[0].dismiss();
                render();
            });
            box.addView(match);
        }
        for (final BankImportCore.Scheduled s : l.decision.schedules) {
            Button enter = new Button(this);
            enter.setAllCaps(false);
            boolean sameAmount = s.amount == l.decision.amount;
            enter.setText(tr("Enter the schedule and match: ", "Wprowadź zlecenie i połącz: ") + scheduleLabel(s,l.decision.scale) + (sameAmount ? "" : tr(" (saves the bank amount)", " (zapisze kwotę z banku)")));
            // A transfer or split with a different amount cannot take the bank amount safely.
            enter.setEnabled(sameAmount || s.simple());
            enter.setOnClickListener(v -> {
                l.transferAccount = null;
                l.schedule = s;
                l.matchId = 0;
                if (!l.canSelect()) l.selected = false;
                if (dialog[0] != null) dialog[0].dismiss();
                render();
            });
            box.addView(enter);
        }
        for (final BankImportCore.Existing e : l.mistakes) {
            Button mistake = new Button(this);
            mistake.setAllCaps(false);
            String what = e.date + " · " + money(e.amount, l.decision.scale) + " · " + (e.payee == null ? "" : e.payee);
            if (e.accountId > 0) {
                mistake.setText(tr("Move from “", "Przenieś z „") + e.accountName + "”: " + what + (e.amount == l.decision.amount ? "" : tr(" (bank amount)", " (kwota z banku)")));
                mistake.setOnClickListener(v -> {
                    l.moveFrom = e;
                    l.matchId = 0;
                    l.schedule = null;
                    l.transferAccount = null;
                    if (e.payee != null && !e.payee.trim().isEmpty()) l.payee = e.payee.trim();
                    if (e.categoryId > 0) l.categoryId = e.categoryId;
                    l.selected = l.canSelect();
                    if (dialog[0] != null) dialog[0].dismiss();
                    render();
                });
            } else {
                mistake.setText(tr("Match and fix the amount: ", "Połącz i popraw kwotę: ") + what);
                mistake.setOnClickListener(v -> {
                    if (l.decision.existing(e.id) == null) l.decision.candidates.add(e);
                    l.matchId = e.id;
                    l.fixFrom = e.amount;
                    l.fixId = e.id;
                    l.schedule = null;
                    l.transferAccount = null;
                    l.moveFrom = null;
                    l.selected = l.canSelect();
                    if (dialog[0] != null) dialog[0].dismiss();
                    render();
                });
            }
            box.addView(mistake);
        }
        if (l.asksAboutMistake()) {
            Button other = new Button(this);
            other.setAllCaps(false);
            other.setText(tr("A different expense (add as new)", "To inny wydatek (dodaj jako nową)"));
            other.setOnClickListener(v -> {
                l.mistakesDismissed = true;
                if (!l.canSelect()) l.selected = false;
                if (dialog[0] != null) dialog[0].dismiss();
                render();
            });
            box.addView(other);
        }
        if (l.moveFrom != null) {
            Button keep = new Button(this);
            keep.setAllCaps(false);
            keep.setText(tr("Do not move from “", "Nie przenoś z „") + l.moveFrom.accountName + "”");
            keep.setOnClickListener(v -> {
                l.moveFrom = null;
                if (!l.canSelect()) l.selected = false;
                if (dialog[0] != null) dialog[0].dismiss();
                render();
            });
            box.addView(keep);
        }
        if (!l.decision.candidates.isEmpty() || !l.decision.schedules.isEmpty()) {
            Button asNew = new Button(this);
            asNew.setAllCaps(false);
            asNew.setText(tr("Add as a new transaction", "Dodaj jako nową operację"));
            asNew.setOnClickListener(v -> {
                l.transferAccount = null;
                l.matchId = 0;
                l.schedule = null;
                l.confirmedNew = true;
                l.payee = payee.getText().toString().trim();
                if (l.categoryId <= 0) l.categoryId = store.suggestCategory(l.payee, l.decision.amount > 0);
                if (!l.canSelect()) l.selected = false;
                if (dialog[0] != null) dialog[0].dismiss();
                render();
            });
            box.addView(asNew);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(box);
        dialog[0] = new AlertDialog.Builder(this).setTitle(tr("Bank transaction", "Operacja z banku")).setView(scroll)
            .setPositiveButton("OK", (d, w) -> {
                String typed = payee.getText().toString().trim();
                if (!typed.equals(l.payee)) {
                    l.payee = typed;
                    l.payeeFromNotification = false;
                    l.payeeFromRule = false;
                    if (l.matchId == 0 && l.schedule == null && l.categoryId <= 0) l.categoryId = store.suggestCategory(typed, l.decision.amount > 0);
                }
                if (remember.isChecked()) {
                    String text = pattern.getText().toString().trim();
                    PayeeRules.Rule rule = new PayeeRules.Rule(text, typed);
                    String problem = RuleDialog.problem(l.source, text, typed);
                    if (problem != null) {
                        toast(problem);
                    } else {
                        RuleDialog.save(this, PayeeRules.put(RuleDialog.load(this), text, typed));
                        applyRuleToReview(rule, store);
                        toast(tr("Remembered: ", "Zapamiętano: ") + text + " → " + typed);
                    }
                }
                if (!l.canSelect()) l.selected = false;
                render();
            }).setNegativeButton(tr("Cancel", "Anuluj"), null).show();
    }

    private void chooseTransfer(Line line, BankImportStore store) {
        List<BankImportCore.Scheduled> schedules = store.transferSchedules(line.accountId, line.decision.amount);
        List<BankImportCore.Existing> existing = store.transfers(line.accountId, line.decision.amount, line.decision.row.date);
        List<BankImportStore.Account> accounts = new ArrayList<>();
        for (BankImportStore.Account account : store.accounts()) if (account.id != line.accountId) accounts.add(account);
        List<String> groups = new ArrayList<>();
        List<Runnable> actions = new ArrayList<>();
        if (!schedules.isEmpty()) {
            groups.add(tr("Enter from the schedule (", "Wprowadź z harmonogramu (") + schedules.size() + ")");
            actions.add(() -> {
                List<String> names = new ArrayList<>();
                for (BankImportCore.Scheduled item : schedules) names.add(scheduleLabel(item, line.decision.scale));
                choose(tr("Schedule · date and account", "Zlecenie · termin i konto"), names, i -> {
                    line.schedule = schedules.get(i);
                    line.matchId = 0;
                    line.transferAccount = null;
                    render();
                });
            });
        }
        if (!existing.isEmpty()) {
            groups.add(tr("Match a register entry (", "Połącz z wpisem w rejestrze (") + existing.size() + ")");
            actions.add(() -> {
                List<String> names = new ArrayList<>();
                for (BankImportCore.Existing entry : existing) {
                    names.add(entry.date + " · " + entry.payee + " · " + money(entry.amount, line.decision.scale));
                }
                choose(tr("Existing transfer · nearest dates first", "Istniejący transfer · najbliższe daty najpierw"), names, i -> {
                    BankImportCore.Existing entry = existing.get(i);
                    if (line.decision.existing(entry.id) == null) line.decision.candidates.add(entry);
                    line.schedule = null;
                    line.matchId = entry.id;
                    line.transferAccount = null;
                    render();
                });
            });
        }
        if (!accounts.isEmpty()) {
            groups.add(tr("Create a new transfer…", "Utwórz nowy transfer…"));
            actions.add(() -> {
                List<String> names = new ArrayList<>();
                for (BankImportStore.Account account : accounts) {
                    names.add(line.decision.amount < 0 ? line.budgetAccount + " → " + account.name : account.name + " → " + line.budgetAccount);
                }
                choose(tr("New transfer · from and to", "Nowy transfer · skąd i dokąd"), names, i -> {
                    line.schedule = null;
                    line.matchId = 0;
                    line.confirmedNew = true;
                    line.categoryId = 0;
                    line.transferAccount = accounts.get(i);
                    if (!line.canSelect()) line.selected = false;
                    render();
                });
            });
        }
        if (groups.isEmpty()) toast(tr("No accounts, schedules or entries for this transfer.", "Brak kont, zleceń lub wpisów dla tego transferu."));
        else choose(tr("Transfer · ", "Transfer · ") + line.decision.row.amount.replace('.', sep()) + " " + line.decision.row.currency, groups, i -> actions.get(i).run());
    }

    private interface ItemChoice { void select(int index); }

    private void choose(String title, List<String> names, ItemChoice action) {
        new AlertDialog.Builder(this).setTitle(title).setItems(names.toArray(new String[0]), (d,i) -> action.select(i))
            .setNegativeButton(tr("Cancel", "Anuluj"), null).show();
    }

    /** Ticked lines; with nothing ticked, every line that needs no decision (a removal of a hold always needs a tick). */
    private List<Line> savable(boolean ticked) {
        List<Line> out = new ArrayList<>();
        for (Line line : review) {
            if (!line.canSelect()) continue;
            if (ticked ? line.selected : line.decision.action != BankImportCore.Action.STALE) out.add(line);
        }
        return out;
    }

    private void previewSave(BankImportStore store) {
        // Any tick switches to "save ticked": an unfinished tick must never fall back to saving everything.
        boolean marked = false;
        for (Line line : review) if (line.selected && line.canMark()) marked = true;
        final List<Line> chosen = new ArrayList<>();
        StringBuilder preview = new StringBuilder();
        for (Line line : savable(marked)) {
            chosen.add(line);
            if (preview.length() > 0) preview.append("\n\n");
            preview.append(reviewLabel(line)).append("\n").append(changeLabel(line, store));
        }
        if (chosen.isEmpty()) return;
        new AlertDialog.Builder(this).setTitle(tr("What changes in the budget “", "Co zmieni się w budżecie „") + store.budgetName() + "”")
            .setMessage(preview.toString()).setNegativeButton(tr("Back", "Wróć"), null)
            .setPositiveButton(tr("Save (", "Zapisz (") + chosen.size() + ")", (dialog, button) -> saveReview(chosen)).show();
    }

    private void saveReview(List<Line> chosen) {
        work(tr("Saving in the budget…", "Zapisywanie w budżecie…"), () -> {
            BankImportStore store = BankImportStore.open(this);
            if (!store.key.equals(reviewBudget)) throw new EnableBankingCore.BankException(tr("Another budget is open than in the review. Download again.", "Otwarty jest inny budżet niż w przeglądzie. Pobierz ponownie."));
            BankImportStore.Result result = store.save(writes(chosen));
            List<Line> committed = new ArrayList<>();
            for (Line line : chosen) if (result.saved.contains(line.decision)) committed.add(line);
            remember(review, committed);
            for (Line line : committed) if (line.matchId > 0) confirmedIds.add(line.matchId);
            List<Line> left = new ArrayList<>(review);
            left.removeAll(committed);
            summarize(this, store, left, checks, confirmedIds);
            runOnUiThread(() -> {
                review.removeAll(committed);
                filterPage.removeAll(committed);
                refreshCompetingRows(store, committed);
                render();
            });
            return describe(result, tr("Saved in the budget “", "Zapisano w budżecie „") + store.budgetName() + "”");
        });
    }

    /** A later single save must see the peer created by the native transfer saver. */
    private void refreshCompetingRows(BankImportStore store, List<Line> saved) {
        for (Line other : review) {
            if (other.decision.action == BankImportCore.Action.ALREADY || other.decision.action == BankImportCore.Action.UNSUPPORTED
                || other.decision.action == BankImportCore.Action.STALE) continue;
            for (Line done : saved) {
                long peer = done.transferAccount != null ? done.transferAccount.id
                    : done.schedule != null && done.schedule.transfer ? (done.schedule.reverse ? done.schedule.sourceAccountId : done.schedule.targetAccountId) : 0;
                if (peer == 0 || peer != other.accountId
                    || other.decision.amount != -done.decision.amount
                    || BankImportCore.dayDistance(done.decision.row.date, other.decision.row.date) > BankImportCore.MATCH_DAYS) continue;
                other.selected = false;
                other.matchId = 0;
                other.schedule = null;
                other.transferAccount = null;
                other.confirmedNew = false;
                other.decision.action = BankImportCore.Action.AMBIGUOUS;
                other.decision.reason = tr("Check the other side of the transfer just saved", "Sprawdź drugą stronę właśnie zapisanego transferu");
                for (BankImportCore.Existing entry : store.transfers(other.accountId, other.decision.amount, other.decision.row.date)) {
                    if (other.decision.existing(entry.id) == null) other.decision.candidates.add(entry);
                }
            }
        }
    }

    private static List<BankImportStore.Write> writes(List<Line> lines) {
        List<BankImportStore.Write> writes = new ArrayList<>();
        for (Line l : lines) {
            BankImportStore.Write w = new BankImportStore.Write();
            w.decision = l.decision;
            w.accountId = l.accountId;
            w.matchId = l.matchId;
            w.fixFrom = l.fix();
            w.transferAccount = l.transferAccount;
            w.schedule = l.schedule;
            w.payee = l.payee;
            w.categoryId = l.categoryId;
            w.moveFrom = l.matchId == 0 && l.schedule == null && l.transferAccount == null ? l.moveFrom : null;
            writes.add(w);
        }
        return writes;
    }

    /** Partial saves must not advance the next fetch window beyond an older unresolved row. */
    private void remember(List<Line> reviewed, List<Line> saved) {
        Map<String,String> dates = new java.util.HashMap<>();
        java.util.Set<Line> committed = new java.util.HashSet<>(saved);
        for (Line line : saved) {
            if (line.decision.action == BankImportCore.Action.STALE) continue;
            String previous = dates.get(line.lastKey);
            if (previous == null || line.decision.row.date.compareTo(previous) > 0) dates.put(line.lastKey, line.decision.row.date);
        }
        for (Line line : reviewed) {
            String latest = dates.get(line.lastKey);
            if (latest == null || committed.contains(line) || line.decision.action == BankImportCore.Action.ALREADY
                || line.decision.action == BankImportCore.Action.STALE || line.decision.action == BankImportCore.Action.UNSUPPORTED) continue;
            if (line.decision.row.date.compareTo(latest) < 0) dates.put(line.lastKey, line.decision.row.date);
        }
        android.content.SharedPreferences.Editor edit = EnableBankingStore.prefs(this).edit();
        for (Map.Entry<String,String> entry : dates.entrySet()) edit.putString(entry.getKey(),entry.getValue());
        edit.apply();
    }

    private static String describe(BankImportStore.Result result, String title) {
        String done = title + tr(": new ", ": nowe ") + result.created + tr(", matched with your entries ", ", połączone z Twoimi wpisami ") + result.matched
            + (result.entered == 0 ? "" : tr(", scheduled transactions entered ", ", wprowadzone zlecenia stałe ") + result.entered)
            + (result.updated == 0 ? "" : tr(", booked pending ", ", zaksięgowane oczekujące ") + result.updated)
            + (result.removed == 0 ? "" : tr(", released holds deleted ", ", usunięte zwolnione blokady ") + result.removed) + ".";
        if (!result.failed.isEmpty()) {
            StringBuilder lines = new StringBuilder();
            for (String f : result.failed) lines.append(NL + "• ").append(f);
            done += NL + NL + tr("Not saved (", "Nie zapisano (") + result.failed.size() + "):" + lines
                + NL + tr("The rest were saved; download again to retry.", "Pozostałe zostały zapisane; pobierz ponownie, aby spróbować jeszcze raz.");
        }
        return done;
    }

    private static final String NL = "\n";

    // ---------------------------------------------------------------- helpers

    private interface Work {
        String run() throws Exception;
    }

    private void work(final String label, final Work work) {
        if (busy) return;
        busy = true;
        if (label != null) toast(label);
        render();
        new Thread(() -> {
            String message = null;
            Exception failure = null;
            try {
                message = work.run();
            } catch (Exception e) {
                failure = e;
            }
            final String done = message;
            final Exception failed = failure;
            runOnUiThread(() -> {
                busy = false;
                if (isFinishing() || isDestroyed()) return;
                render();
                if (failed != null) error(failed);
                else if (done != null) new AlertDialog.Builder(this).setMessage(done).setPositiveButton("OK", null).show();
            });
        }).start();
    }

    private void error(Exception e) {
        // Only our own diagnostics are shown; anything else gets a generic message without bank data.
        String message = e instanceof EnableBankingCore.BankException ? e.getMessage() : tr("The operation failed (", "Operacja nie powiodła się (") + e.getClass().getSimpleName() + ").";
        new AlertDialog.Builder(this).setTitle("Enable Banking").setMessage(message).setPositiveButton(tr("Close", "Zamknij"), null).show();
    }

    private void confirm(String title, String message, Runnable action) {
        new AlertDialog.Builder(this).setTitle(title).setMessage(message)
            .setPositiveButton(tr("Yes", "Tak"), (d, w) -> action.run()).setNegativeButton(tr("No", "Nie"), null).show();
    }

    private void copy(String label, String text) {
        ((ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(label, text));
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void heading(String text) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextSize(19);
        label.setPadding(0, dp(10), 0, dp(3));
        page.addView(label);
    }

    // ---------------------------------------------------------------- balance and unconfirmed manual entries

    private static String plMoney(long units, int scale) {
        return money(units, scale).replace('.', sep());
    }

    private static String dayMonth(String date) {
        return date.substring(8, 10) + "." + date.substring(5, 7);
    }

    /** Hidden by the dev.13-check build for good; now dropped (Actual keeps such entries uncleared and shows them). */
    private static String formerIgnoredKey(String budgetKey) {
        return "unconfirmed-ignored|" + budgetKey;
    }

    /** Entries that review lines link to or offer for a choice, plus the ones saved during this review. */
    private java.util.Set<Long> linkedIds() {
        return linkedIds(review, confirmedIds);
    }

    private List<BankImportCore.Existing> unconfirmed(AccountCheck check, BankImportStore store) {
        for (String id : new ArrayList<>(EnableBankingStore.deferred(this, formerIgnoredKey(store.key)))) {
            EnableBankingStore.setDeferred(this, formerIgnoredKey(store.key), id, false);
        }
        List<BankImportCore.Existing> out = new ArrayList<>();
        for (BankImportCore.Existing e : BankImportCore.unconfirmed(check.existing, linkedIds(), check.from, check.until)) {
            if (!laterIds.contains(e.id)) out.add(e);
        }
        return out;
    }

    /** Above the list: bank balance against YNAB, and a way into the entries the bank has not confirmed. */
    private void renderAccountChecks(BankImportStore store) {
        if (fetchedAt > 0) {
            note(tr("Downloaded ", "Pobrano ") + new SimpleDateFormat("dd.MM HH:mm", Locale.ROOT).format(new Date(fetchedAt))
                + (fetchedFromCheckpoint ? tr(" · since the last matching check (⋯ → Download the last 90 days)", " · od ostatniego zgodnego sprawdzenia (⋯ → Pobierz 90 dni wstecz)") : ""));
        }
        for (final AccountCheck check : checks) {
            if (reviewAccount != 0 && check.accountId != reviewAccount) continue;
            long ynab;
            try {
                ynab = store.balance(check.accountId);
            } catch (RuntimeException closed) {
                continue;
            }
            StringBuilder text = new StringBuilder(check.budgetAccount).append(tr(" · YNAB ", " · YNAB ")).append(plMoney(ynab, check.scale));
            if (check.bank.isEmpty()) {
                text.append(tr("\nBank balance: ", "\nSaldo z banku: ")).append(check.bankProblem.isEmpty() ? tr("none", "brak") : check.bankProblem);
            }
            for (EnableBankingCore.Balance b : check.bank) {
                text.append(tr("\nBank ", "\nBank ")).append(balanceLabel(b.label)).append(" ").append(b.amount.replace('.', sep()))
                    .append(b.date.length() >= 10 ? " (" + dayMonth(b.date) + ")" : "");
            }
            final BalanceCheck balance = compare(check, ynab);
            if (balance != null) {
                text.append(balance.diff == 0 ? tr("\n✓ Balance matches the bank (", "\n✓ Saldo zgodne z bankiem (") + balanceLabel(balance.label) + ")"
                    : tr("\n⚠ Difference YNAB − bank (", "\n⚠ Różnica YNAB − bank (") + balanceLabel(balance.label) + "): " + (balance.diff > 0 ? "+" : "") + plMoney(balance.diff, check.scale));
                if (balance.pending > 0) text.append(tr(" · without ", " · bez ")).append(balance.pending).append(tr(" pending ones already entered in YNAB", " oczekujących już wpisanych w YNAB"));
                if (balance.waiting > 0) {
                    text.append(tr(" · without ", " · bez ")).append(balance.waiting).append(balance.waiting == 1 ? tr(" entry", " wpisu") : tr(" entries", " wpisów"))
                        .append(tr(" from recent days waiting to be booked (", " z ostatnich dni czekających na zaksięgowanie (")).append(plMoney(balance.waitingAmount, check.scale)).append(")");
                }
                if (balance.holds > 0) {
                    text.append(tr(" · holds at the bank ", " · blokady w banku ")).append(plMoney(balance.holds, check.scale)).append(tr(", they appear once booked", " zł, pojawią się po zaksięgowaniu"));
                }
            } else if (!check.bank.isEmpty()) {
                text.append(tr("\nThe bank balance has a different precision than the budget.", "\nSaldo banku ma inną precyzję niż budżet."));
            }
            note(text.toString());
            final List<BankImportCore.Existing> open = unconfirmed(check, store);
            if (!open.isEmpty()) {
                button(tr("⚠ In YNAB but not at the bank: ", "⚠ W YNAB, ale nie w banku: ") + open.size() + " · " + check.budgetAccount, () -> showUnconfirmed(check, store));
            }
            boolean waiting = false;
            for (Line line : review) if (line.accountId == check.accountId && open(line) && !line.deferred) waiting = true;
            // Only once nothing else explains the difference: a typo that can still be fixed must not be swept away.
            if (balance != null && balance.diff != 0 && open.isEmpty() && !waiting && balance.waiting == 0) {
                button(tr("Adjust to the bank (", "Wyrównaj do banku (") + (balance.diff > 0 ? "−" : "+") + plMoney(Math.abs(balance.diff), check.scale) + ")",
                    () -> confirmAdjust(check, balance, store));
            }
        }
    }

    private void confirmAdjust(AccountCheck check, BalanceCheck balance, BankImportStore store) {
        final long amount = -balance.diff;
        final String memo = tr("adjustment to the bank balance (", "wyrównanie do salda banku (") + balanceLabel(balance.label) + tr(") of ", ") z ")
            + new SimpleDateFormat("dd.MM.yyyy", Locale.ROOT).format(new Date());
        confirm(tr("Adjust to the bank", "Wyrównaj do banku"), "Doda do „" + check.budgetAccount + tr("” a cleared “Manual Balance Adjustment” entry of ", "” rozliczony wpis „Manual Balance Adjustment” na ")
            + (amount > 0 ? "+" : "") + plMoney(amount, check.scale) + tr(" dated today", " z dzisiejszą datą")
            + (store.onBudget(check.accountId) ? tr(", in this month's income category (like reconciling in YNAB)", ", w kategorii przychodu bieżącego miesiąca (jak uzgadnianie w YNAB)") : "")
            + tr(".\n\nUse it when the difference can no longer be found entry by entry, for example an error older than 90 days. ", ".\n\nUżywaj, gdy różnicy nie da się już znaleźć wpis po wpisie, np. błąd starszy niż 90 dni. ")
            + tr("Do not change old adjustments.", "Starych wyrównań nie zmieniaj."), () -> work(tr("Saving in the budget…", "Zapisywanie w budżecie…"), () -> {
                BankImportStore current = BankImportStore.open(this);
                if (!current.key.equals(reviewBudget)) throw new EnableBankingCore.BankException(tr("Another budget is open than in the review. Download again.", "Otwarty jest inny budżet niż w przeglądzie. Pobierz ponownie."));
                current.adjustToBank(check.accountId, amount, memo);
                refreshSummary(current);
                return tr("Adjustment added ", "Dodano wyrównanie ") + (amount > 0 ? "+" : "") + plMoney(amount, check.scale) + tr(" in “", " w „") + check.budgetAccount + "”.";
            }));
    }

    private void showUnconfirmed(AccountCheck check, BankImportStore store) {
        final List<BankImportCore.Existing> open = unconfirmed(check, store);
        if (open.isEmpty()) {
            render();
            return;
        }
        String[] items = new String[open.size()];
        for (int i = 0; i < open.size(); i++) {
            BankImportCore.Existing e = open.get(i);
            items[i] = dayMonth(e.date) + " · " + (e.payee == null || e.payee.isEmpty() ? tr("no payee", "bez płatnika") : e.payee)
                + " · " + plMoney(e.amount, check.scale);
            BankImportCore.Existing duplicate = BankImportCore.possibleDuplicate(e, check.existing);
            if (duplicate != null) {
                items[i] += tr("\n   possible duplicate: ", "\n   możliwy duplikat: ") + dayMonth(duplicate.date) + " · " + plMoney(duplicate.amount, check.scale) + tr(" from the bank", " z banku");
            }
        }
        new AlertDialog.Builder(this).setTitle(tr("In YNAB but not at the bank · ", "W YNAB, ale nie w banku · ") + check.budgetAccount)
            .setItems(items, (d, i) -> showUnconfirmedEntry(check, open.get(i), store))
            .setNegativeButton(tr("Close", "Zamknij"), null).show();
    }

    /** Bank lines still to be entered, in the same YNAB account, with the names the review shows for them. */
    private void freeLines(AccountCheck check, List<Line> lines, List<BankImportCore.Decision> decisions, List<String> names) {
        for (Line line : review) {
            BankImportCore.Action a = line.decision.action;
            if (line.accountId != check.accountId || line.matchId > 0 || line.schedule != null || line.transferAccount != null
                || (a != BankImportCore.Action.NEW && a != BankImportCore.Action.AMBIGUOUS)) continue;
            lines.add(line);
            decisions.add(line.decision);
            names.add(line.payee);
        }
    }

    private void showUnconfirmedEntry(AccountCheck check, BankImportCore.Existing entry, BankImportStore store) {
        List<Line> lines = new ArrayList<>();
        List<BankImportCore.Decision> decisions = new ArrayList<>();
        List<String> names = new ArrayList<>();
        freeLines(check, lines, decisions, names);
        List<BankImportCore.Decision> offered = BankImportCore.suggestions(entry, decisions, names, 5);
        final List<Line> choices = new ArrayList<>();
        for (BankImportCore.Decision d : offered) choices.add(lines.get(decisions.indexOf(d)));
        String who = entry.payee == null || entry.payee.isEmpty() ? tr("no payee", "bez płatnika") : entry.payee;
        StringBuilder message = new StringBuilder(tr("In YNAB: ", "W YNAB: ") + who + " · " + plMoney(entry.amount, check.scale) + " · " + entry.date
            + tr("\n\nThe bank has no such transaction in the downloaded period (from ", "\n\nBank nie ma tej operacji w pobranym okresie (od ") + check.from + tr("). Usually it is a typo in the amount, a wrong date ", "). Najczęściej to literówka w kwocie, zła data ")
            + tr("or account, a duplicate or a purchase that did not go through.", "lub konto, duplikat albo zakup, który nie doszedł do skutku."));
        BankImportCore.Existing duplicate = BankImportCore.possibleDuplicate(entry, check.existing);
        if (duplicate != null) {
            message.append(tr("\n\nPossible duplicate of an entry the bank already confirmed: ", "\n\nMożliwy duplikat wpisu już potwierdzonego przez bank: "))
                .append(duplicate.payee == null ? "" : duplicate.payee).append(" · ").append(plMoney(duplicate.amount, check.scale))
                .append(" · ").append(duplicate.date).append(tr(". If it is the same purchase, delete this entry in YNAB.", ". Jeśli to ten sam zakup, usuń ten wpis w YNAB."));
        }
        if (check.lastAdjustment != null && entry.date.compareTo(check.lastAdjustment.date) <= 0) {
            message.append(tr("\n\nThe entry is older than the balance adjustment of ", "\n\nWpis jest sprzed wyrównania salda z ")).append(dayMonth(check.lastAdjustment.date)).append(" (")
                .append(plMoney(check.lastAdjustment.amount, check.scale)).append(tr("). The adjustment may already cover this error: after deleting ", "). Wyrównanie mogło już objąć ten błąd: po usunięciu ")
                + tr("or fixing it, the balance changes by this difference. Then use “Adjust to the bank”; do not change the old adjustment.", "lub poprawie saldo zmieni się o tę różnicę. Wtedy użyj „Wyrównaj do banku”; starego wyrównania nie zmieniaj."));
        }
        boolean correctable = BankImportCore.correctable(entry);
        if (!choices.isEmpty()) {
            message.append(tr("\n\nNew bank transactions from these days (nearest first). Choose one to match", "\n\nNowe operacje z banku z tych dni (najbliższe pierwsze). Wybierz, aby połączyć"))
                .append(correctable ? tr(" and take the bank amount:", " i przyjąć kwotę z banku:") : tr(" (only with the same amount: this is a transfer or a split):", " (tylko z tą samą kwotą: to transfer lub podział):"));
        } else if (duplicate == null) {
            message.append(tr("\n\nNo new bank transaction from these days matches.", "\n\nŻadna nowa operacja z banku z tych dni nie pasuje."));
        }
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(8), dp(16), 0);
        TextView info = new TextView(this);
        info.setText(message);
        info.setTextIsSelectable(true);
        box.addView(info);
        final AlertDialog[] dialog = new AlertDialog[1];
        for (final Line line : choices) {
            long diff = line.decision.amount - entry.amount;
            boolean allowed = diff == 0 || correctable;
            Button pick = new Button(this);
            pick.setAllCaps(false);
            pick.setText(dayMonth(line.decision.row.date) + " · " + reviewName(line) + " · " + plMoney(line.decision.amount, check.scale)
                + (diff == 0 ? "" : tr(" (difference ", " (różnica ") + (diff > 0 ? "+" : "") + plMoney(diff, check.scale) + ")"));
            pick.setEnabled(allowed && !busy);
            pick.setOnClickListener(v -> {
                dialog[0].dismiss();
                confirmUnconfirmedLink(check, entry, line);
            });
            box.addView(pick);
        }
        TextView actions = new TextView(this);
        actions.setText(correctable ? tr("\nOr fix the entry itself:", "\nAlbo popraw sam wpis:") : tr("\nThis is a transfer or a split: delete or fix it in YNAB.", "\nTo transfer lub podział: usuń lub popraw go w YNAB."));
        box.addView(actions);
        if (correctable) {
            Button remove = new Button(this);
            remove.setAllCaps(false);
            remove.setText(tr("Delete the entry from YNAB", "Usuń wpis z YNAB"));
            remove.setEnabled(!busy);
            remove.setOnClickListener(v -> {
                dialog[0].dismiss();
                confirmRemoveUnconfirmed(check, entry, store);
            });
            box.addView(remove);
            Button amount = new Button(this);
            amount.setAllCaps(false);
            amount.setText(duplicate == null ? tr("Fix the amount…", "Popraw kwotę…") : tr("Fix the amount… (for example when it is not a duplicate)", "Popraw kwotę… (np. gdy to nie duplikat)"));
            amount.setEnabled(!busy);
            amount.setOnClickListener(v -> {
                dialog[0].dismiss();
                askUnconfirmedAmount(check, entry, store);
            });
            box.addView(amount);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(box);
        dialog[0] = new AlertDialog.Builder(this).setTitle("Niepotwierdzone przez bank").setView(scroll)
            .setNegativeButton(tr("Back", "Wróć"), (d, w) -> showUnconfirmed(check, store))
            .setNeutralButton(tr("Leave for later", "Zostaw na później"), (d, w) -> {
                // As in Actual: the entry stays uncleared in YNAB and comes back with the next download from the bank.
                laterIds.add(entry.id);
                render();
            }).show();
    }

    private void confirmRemoveUnconfirmed(AccountCheck check, BankImportCore.Existing entry, BankImportStore store) {
        String who = entry.payee == null || entry.payee.isEmpty() ? tr("no payee", "bez płatnika") : entry.payee;
        new AlertDialog.Builder(this).setTitle(tr("Delete the entry from YNAB?", "Usunąć wpis z YNAB?"))
            .setMessage(who + " · " + plMoney(entry.amount, check.scale) + " · " + entry.date + tr("\n\nThe entry disappears from the budget “", "\n\nWpis zniknie z budżetu „")
                + store.budgetName() + tr("” on all devices after sync.", "” na wszystkich urządzeniach po synchronizacji."))
            .setNegativeButton(tr("Cancel", "Anuluj"), (d, w) -> showUnconfirmedEntry(check, entry, store))
            .setPositiveButton(tr("Delete", "Usuń"), (d, w) -> fixUnconfirmed(check, entry, null)).show();
    }

    private void askUnconfirmedAmount(AccountCheck check, BankImportCore.Existing entry, BankImportStore store) {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setText(plMoney(Math.abs(entry.amount), check.scale));
        input.setSelectAllOnFocus(true);
        LinearLayout box = new LinearLayout(this);
        box.setPadding(dp(16), dp(8), dp(16), 0);
        box.addView(input, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(this).setTitle((entry.amount < 0 ? tr("Expense", "Wydatek") : tr("Inflow", "Wpływ")) + " · " + entry.date)
            .setMessage(tr("New amount without a sign. Date, payee and category stay.", "Nowa kwota bez znaku. Data, płatnik i kategoria zostaną.")).setView(box)
            .setNegativeButton(tr("Cancel", "Anuluj"), (d, w) -> showUnconfirmedEntry(check, entry, store))
            .setPositiveButton(tr("Save", "Zapisz"), (d, w) -> {
                long units;
                try {
                    units = new java.math.BigDecimal(input.getText().toString().trim().replace(" ", "").replace(',', '.'))
                        .abs().movePointRight(check.scale).longValueExact();
                } catch (RuntimeException bad) {
                    toast(tr("Invalid amount.", "Nieprawidłowa kwota."));
                    return;
                }
                if (units == 0 || units == Math.abs(entry.amount)) return;
                fixUnconfirmed(check, entry, entry.amount < 0 ? -units : units);
            }).show();
    }

    /** Deletes (amount null) or re-amounts an unconfirmed entry in the budget at once, then refreshes the checks. */
    private void fixUnconfirmed(AccountCheck check, BankImportCore.Existing entry, Long amount) {
        work(tr("Saving in the budget…", "Zapisywanie w budżecie…"), () -> {
            BankImportStore store = BankImportStore.open(this);
            if (!store.key.equals(reviewBudget)) throw new EnableBankingCore.BankException(tr("Another budget is open than in the review. Download again.", "Otwarty jest inny budżet niż w przeglądzie. Pobierz ponownie."));
            store.fixUnconfirmed(check.accountId, entry.id, entry.amount, amount);
            if (amount == null) entry.deleted = true;
            else entry.amount = amount;
            refreshSummary(store);
            String before = plMoney(entry.amount, check.scale);
            return amount == null ? tr("Deleted the entry ", "Usunięto wpis ") + entry.date + " · " + before + "."
                : tr("Changed the amount of the entry ", "Zmieniono kwotę wpisu ") + entry.date + ": " + before + " → " + plMoney(amount, check.scale) + ".";
        });
    }

    private void confirmUnconfirmedLink(AccountCheck check, BankImportCore.Existing entry, Line line) {
        long diff = line.decision.amount - entry.amount;
        String text = tr("Match the bank transaction ", "Połączyć operację z banku ") + line.decision.row.date + " · " + plMoney(line.decision.amount, check.scale)
            + tr(" with the YNAB entry ", " z wpisem YNAB ") + (entry.payee == null ? "" : entry.payee) + " · " + entry.date + "?"
            + (diff == 0 ? "" : tr("\n\nThe amount in YNAB changes from ", "\n\nKwota w YNAB zmieni się z ") + plMoney(entry.amount, check.scale) + tr(" to ", " na ")
                + plMoney(line.decision.amount, check.scale) + ".")
            + tr("\nThe entry's date, payee and category stay. The change reaches the budget only after “Save”.", "\nData, płatnik i kategoria wpisu zostaną. Zmiana trafi do budżetu dopiero po „Zapisz”.");
        new AlertDialog.Builder(this).setTitle(tr("Match a YNAB entry", "Połącz z wpisem YNAB")).setMessage(text).setNegativeButton(tr("Cancel", "Anuluj"), null)
            .setPositiveButton(tr("Match", "Połącz"), (d, w) -> {
                if (line.decision.existing(entry.id) == null) line.decision.candidates.add(entry);
                line.matchId = entry.id;
                line.fixFrom = diff == 0 ? null : entry.amount;
                line.fixId = entry.id;
                line.schedule = null;
                line.transferAccount = null;
                line.confirmedNew = false;
                line.selected = line.canSelect();
                render();
            }).show();
    }

    private void note(String text) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextSize(15);
        label.setTextIsSelectable(true);
        label.setPadding(0, dp(4), 0, dp(4));
        page.addView(label);
    }

    private EditText field(String hint, String value) {
        EditText edit = new EditText(this);
        edit.setHint(hint);
        edit.setText(value);
        edit.setSingleLine(true);
        edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | InputType.TYPE_TEXT_VARIATION_URI);
        page.addView(edit);
        return edit;
    }

    private void button(String text, Runnable action) {
        Button button = new Button(this);
        button.setText(text);
        button.setEnabled(!busy);
        button.setAllCaps(false);
        button.setOnClickListener(view -> action.run());
        page.addView(button);
    }
}
