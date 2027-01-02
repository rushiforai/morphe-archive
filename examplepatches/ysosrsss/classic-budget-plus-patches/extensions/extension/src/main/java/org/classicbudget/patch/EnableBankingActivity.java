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
import org.classicbudget.patch.BankBalance.AccountCheck;
import org.classicbudget.patch.BankBalance.BalanceCheck;

/** Connects bank accounts and reviews imported transactions in the open budget. */
public final class EnableBankingActivity extends PlusScreen {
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
    /** What the running work() is doing, shown instead of the buttons. */
    private String busyLabel;
    private static String FETCH_LABEL;
    /** When the shown download was made, and whether its window started at a clean checkpoint. */
    private long fetchedAt;
    private boolean fetchedFromCheckpoint;
    /** Banks the shown download could not read, with the reason. */
    private Map<String, String> fetchFailed = new java.util.LinkedHashMap<>();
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
        ATTENTION(tr("To decide", "Do decyzji"), tr("A scheduled transaction, the other side of a saved transfer, a released hold, an entry deleted in YNAB or a similar entry (typo, other account). Open the item and choose.", "Zlecenie, druga strona zapisanego transferu, zwolniona blokada, wpis usunięty w YNAB albo podobny wpis (literówka, inne konto). Otwórz pozycję i wybierz.")),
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
        PlusUi.bar(this);
        settingsExpanded = !EnableBankingStore.prefs(this).getString("pending_bank", "").isEmpty();
        render();
        handleReturn(getIntent());
        fetchFromDrawer(getIntent());
        opened = true;
    }

    /** Drawn by onCreate a moment ago: onResume, which follows at once, does not draw the same again. */
    private boolean opened;

    /** Intent extra of the drawer entry "Z banku": show the review at once (joining a running download). */
    static final String EXTRA_FETCH = "cb_bank_fetch";

    private void fetchFromDrawer(Intent intent) {
        if (intent == null || !intent.getBooleanExtra(EXTRA_FETCH, false)) return;
        intent.removeExtra(EXTRA_FETCH);
        // The last download opens at once (it may be hours old: "Refresh from the bank" asks again).
        if (BankSync.hasSaved(this)) showSaved();
        else fetchForImport(false, false, false);
    }

    /** The newest download on the phone, planned against the budget as it is now; no question to the bank. */
    private void showSaved() {
        load(tr("Opening the last download…", "Otwieram ostatnie pobranie…"), false, () -> {
            BankSync.Snapshot saved = BankSync.saved(this);
            return saved != null ? saved : BankSync.obtain(this, false, false);
        });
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
            new PlusTheme.Plain(this).setTitle("Enable Banking")
                .setMessage(tr("No consent was started on this phone. Choose the bank again with “Add bank”.", "Brak rozpoczętej zgody na tym telefonie. Wybierz bank ponownie przez „Dodaj bank”."))
                .setPositiveButton(tr("Close", "Zamknij"), null).show();
            return;
        }
        finishConsent(bank, data.toString());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Returning from the bank in the browser: show the paste field at once. The first time onCreate has just drawn it all.
        if (!opened) render();
        opened = false;
    }

    /** Where the list was before a redraw. A field: a second redraw may come while the first still waits for the budget. */
    private int previousY;

    private void render() {
        if (reviewVisible && reviewScroll != null) previousY = reviewScroll.getScrollY();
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
        whenBudgetFree(page, true, () -> draw(scroll));
    }

    private void draw(ScrollView scroll) {
        int back = previousY;
        previousY = 0;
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
            if (back > 0) scroll.post(() -> scroll.scrollTo(0, back));
            return;
        }

        if (busy) {
            // Nothing to tap while the bank answers: the list opens by itself.
            heading(busyLabel == null ? tr("Please wait…", "Chwilę…") : busyLabel);
            if (busyLabel != null && busyLabel.equals(FETCH_LABEL)) note(tr("The list will open by itself, usually within a few seconds to a minute.", "Lista otworzy się sama, zwykle po kilku–kilkudziesięciu sekundach."));
            page.addView(new android.widget.ProgressBar(this));
            return;
        }
        Map<String, Object> connections = EnableBankingStore.connections(this);
        renderConsents();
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
        button(tr("Notification profiles", "Profile powiadomień"), () -> startActivity(new Intent(this, AlertProfilesActivity.class)));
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
                    new PlusTheme.Plain(this).setTitle(tr("Public certificate", "Certyfikat publiczny")).setView(box)
                        .setPositiveButton(tr("Close", "Zamknij"), null).show();
                } catch (Exception e) {
                    error(e);
                }
            });
            button(tr("Delete key", "Usuń klucz"), () -> confirm(tr("Delete the key?", "Usunąć klucz?"), tr("The registered application will stop working on this phone.", "Zarejestrowana aplikacja przestanie działać na tym telefonie."), () -> {
                try {
                    EnableBankingStore.deleteKey();
                    BankSync.forget(this);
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
        if (request == REQUEST_NEW_ENTRY) {
            finishForm();
            return;
        }
        if (request == REQUEST_FORM) {
            finishEntry();
            return;
        }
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
        return tr("Saved ", "Zapisano ") + PlusLang.count(total, "transaction", "transactions", "operację", "operacje", "operacji") + tr(" from ", " z ") + PlusLang.count(accountCount, "account", "accounts", "rachunku", "rachunków", "rachunków") + " (" + from + " – " + to + ").";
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
                button(PlusUi.day(row.date) + " · " + bankAmount(row) + "\n" + who, () -> new PlusTheme.Plain(this)
                    .setTitle(row.payee.isEmpty() ? tr("(the bank gave no counterparty)", "(bank nie podał kontrahenta)") : row.payee)
                    .setMessage((row.writeDate().equals(row.date) ? "" : tr("Purchase date: ", "Data zakupu: ") + PlusUi.day(row.writeDate()) + "\n")
                        + tr("Booking date: ", "Data księgowania: ") + PlusUi.day(row.date) + tr("\nValue date: ", "\nData waluty: ") + PlusUi.day(row.valueDate) + tr("\nAmount: ", "\nKwota: ") + row.amount.replace('.', sep())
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
        AlertDialog dialog = new PlusTheme.Plain(this).setTitle(tr("Bank country (ISO code)", "Kraj banku (kod ISO)")).setView(country)
            .setPositiveButton(tr("Next", "Dalej"), null).setNegativeButton(tr("Cancel", "Anuluj"),null).show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String code = country.getText().toString().trim().toUpperCase(Locale.ROOT);
            if (!java.util.Arrays.asList(Locale.getISOCountries()).contains(code)) {
                country.setError(tr("Two letters, e.g. PL or DE", "Dwie litery, np. PL albo DE"));
                return;
            }
            EnableBankingStore.prefs(this).edit().putString("bank_country",code).apply();
            dialog.dismiss();
            chooseBank(code);
        });
    }

    private void chooseBank(String country) {
        work(null, () -> {
            final List<Object> banks = EnableBankingStore.client(this).banks(country);
            final List<String> names = new ArrayList<>();
            for (Object bank : banks) {
                if (bank instanceof Map && ((Map<?, ?>) bank).get("name") instanceof String) names.add((String) ((Map<?, ?>) bank).get("name"));
            }
            java.util.Collections.sort(names, java.text.Collator.getInstance(PlusLang.textLocale()));
            runOnUiThread(() -> pickBank(names, country));
            return null;
        });
    }

    /** A country can have hundreds of banks (cooperative ones in Poland): type a part of the name. */
    private void pickBank(List<String> names, String country) {
        if (isFinishing() || isDestroyed()) return;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), 0, dp(16), 0);
        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setHint(tr("Search", "Szukaj"));
        PlusUi.id(search, "bank-search");
        box.addView(search);
        List<String> shown = new ArrayList<>(names);
        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(this, android.R.layout.simple_list_item_1, shown);
        android.widget.ListView list = new android.widget.ListView(this);
        list.setAdapter(adapter);
        box.addView(list, PlusUi.shrinking(dp(360)));
        AlertDialog dialog = new PlusTheme.Plain(this).setTitle(tr("Choose a bank · ", "Wybierz bank · ") + country).setView(box)
            .setNegativeButton(tr("Cancel", "Anuluj"), null).create();
        search.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) {
                shown.clear();
                for (String name : names) if (SearchText.matches(name, text.toString())) shown.add(name);
                adapter.notifyDataSetChanged();
            }
            @Override public void afterTextChanged(android.text.Editable text) { }
        });
        list.setOnItemClickListener((parent, view, position, id) -> {
            dialog.dismiss();
            startConsent(shown.get(position), country);
        });
        dialog.show();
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
            EnableBankingStore.prefs(this).edit().remove(PsuHeaders.requiredKey(bank)).remove(PsuHeaders.offKey(bank)).commit();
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
        labels.add(tr("Renew the consent", "Odnów zgodę"));
        labels.add(tr("Disconnect this bank", "Odłącz ten bank"));
        new PlusTheme.Plain(this).setTitle(bank)
            .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                if (which >= accounts.size() && which < 2 * accounts.size()) {
                    assign(bank, accounts.get(which - accounts.size()));
                } else if (which == 2 * accounts.size()) {
                    renewConsent(bank);
                } else if (which == 2 * accounts.size() + 1) {
                    confirm(tr("Disconnect ", "Odłączyć ") + bank + "?", tr("Removes the saved consent from this phone.", "Usuwa zapisaną zgodę z tego telefonu."), () -> {
                        EnableBankingStore.removeConnection(this, bank);
                        BankSync.forget(this);
                        render();
                    });
                } else {
                    preview(bank, accounts.get(which));
                }
            }).setNegativeButton(tr("Cancel", "Anuluj"), null).show();
    }

    private void preview(final String bank, final Map<String, Object> account) {
        if (busy) return;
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

    private static String validUntil(Object session) {
        String end = BankSync.consentEnd(session);
        return end.isEmpty() ? "?" : PlusUi.day(end);
    }

    /** A consent that ends within a week, or has ended: said before the bank starts refusing, with the way to renew it. */
    private void renderConsents() {
        for (final Map.Entry<String, Object> connection : EnableBankingStore.connections(this).entrySet()) {
            BankFetch.Consent state = BankSync.consent(connection.getValue());
            if (state == BankFetch.Consent.VALID) continue;
            TextView text = new TextView(this);
            text.setText((state == BankFetch.Consent.ENDED ? tr("⚠ The consent has ended: ", "⚠ Zgoda wygasła: ") : tr("The consent ends soon: ", "Zgoda niedługo wygaśnie: "))
                + connection.getKey() + " · " + validUntil(connection.getValue()));
            text.setTextSize(14);
            text.setTextColor(PlusUi.warning(this));
            text.setPadding(0, dp(4), 0, dp(4));
            PlusUi.id(text, "bank-consent-ends");
            page.addView(text);
            button(tr("Renew the consent: ", "Odnów zgodę: ") + connection.getKey(), () -> renewConsent(connection.getKey()));
        }
    }

    /** The same bank and country again: the accounts keep their assignment (identification_hash does not change). */
    private void renewConsent(String bank) {
        String country = EnableBankingStore.prefs(this).getString("country|" + bank, "");
        if (country.isEmpty()) chooseBank();
        else startConsent(bank, country);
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
        /** transferAccount was set by an "always a transfer" rule. */
        boolean transferFromRule;
        /** A notification payee rule "Transfer : <account>" named this line: transferLines makes it that transfer. */
        String ruleTransfer;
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

        /** != null: the bank line was imported before and that entry was deleted in YNAB; ask instead of hiding it,
         * since a deletion can be a mistake. "Keep deleted" is remembered, so a removed duplicate does not come back. */
        BankImportCore.Existing deletedEntry;
        /** Deleted in YNAB and "Keep deleted" chosen earlier: shown under "Already imported", can be added again. */
        BankImportCore.Existing keptDeletedEntry;
        boolean restoreDeleted;

        boolean asksAboutDeleted() {
            return deletedEntry != null && !restoreDeleted;
        }

        /** The bank account (identification hash) this line came from. */
        String feed = "";
        /** A move between two bank accounts of the same YNAB account: its other side; neither is entered. */
        Line internalPeer;
        /** Lines that together are one YNAB entry (groupEntry) typed as their sum; the same list in every member. */
        List<Line> group;
        BankImportCore.Existing groupEntry;
        /** "Match together" chosen: every member links to groupEntry, saved in one write. */
        boolean groupAccepted;
        /** "Separate transactions" chosen for this review. */
        boolean groupDismissed;

        boolean asksAboutGroup() {
            return groupEntry != null && !groupAccepted && !groupDismissed && matchId == 0 && schedule == null
                && transferAccount == null && moveFrom == null && !confirmedNew;
        }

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
            return asksAboutDeleted() || asksAboutGroup() || asksAboutMistake() || matchId == 0 && schedule == null && !confirmedNew
                && (decision.action == BankImportCore.Action.AMBIGUOUS || scheduleCompetes());
        }

        /** A nearby schedule holds the line back only when the line can be its payment; the others stay available
         * under "Zapisz jako". */
        boolean scheduleCompetes() {
            for (BankImportCore.Scheduled s : decision.schedules) if (BankImportCore.mayBeSchedule(decision, s, payee)) return true;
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
            if (deferred || !selected || needsChoice() || payeeFromNotification || fix() != null || groupEntry != null) return false;
            if (a == BankImportCore.Action.UPDATE) return BankImportCore.settlesQuietly(decision);
            if (a == BankImportCore.Action.SCHEDULE) return schedule != null && schedule.simple() && schedule.amount == decision.amount;
            if (a == BankImportCore.Action.MATCH) return !decision.candidates.isEmpty() && !BankImportCore.delicate(decision.candidates.get(0));
            return a == BankImportCore.Action.NEW && schedule == null && decision.schedules.isEmpty()
                && (categoryId > 0 || !store.onBudget(accountId)) && !payee.isEmpty();
        }
    }

    private static String money(long units, int scale) {
        // Polish notation, like the review list: -36,99.
        return java.math.BigDecimal.valueOf(units, scale).toPlainString().replace('.', sep());
    }

    /** The amount of a bank transaction as it came, with its sign and currency. */
    private static String bankAmount(BankRow row) {
        return PlusUi.money(row.amount, !row.amount.startsWith("-"), row.currency).trim();
    }

    /** An amount of a YNAB entry or schedule next to this bank line, in the currency of the line: "−$9.99", "−9,99 zł". */
    private static String money(long units, Line line) {
        return PlusUi.money(java.math.BigDecimal.valueOf(units, line.decision.scale).toPlainString(), units > 0, line.decision.row.currency).trim();
    }

    private static String scheduleLabel(BankImportCore.Scheduled s, Line line) {
        String kind = s.transfer ? tr(" · transfer", " · transfer") : s.split ? tr(" · split", " · podział") : "";
        return PlusUi.day(s.date) + " · " + money(s.amount, line) + " · " + (s.payee == null ? "" : s.payee) + kind;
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
                    String start = BankSync.start(this, store.key, target.guid);
                    mapped.add(connection.getKey() + " · " + label(account) + " → " + target.name
                        + (start.isEmpty() ? "" : tr(" · from ", " · od ") + PlusUi.day(start)));
                }
            }
        }
        if (!mapped.isEmpty()) {
            boolean auto = store.writable() && EnableBankingStore.prefs(this).getBoolean("auto_save", false);
            button(tr("Download for review", "Pobierz do przeglądu"), () -> fetchForImport(false, true, false));
            // The list downloaded last (perhaps not finished) opens without asking the bank again.
            if (BankSync.hasSaved(this) && BankSync.lastTime(this) > 0) button(tr("Show the last download · ", "Pokaż ostatnie pobranie · ") + PlusUi.time(BankSync.lastTime(this)), this::showSaved);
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
        pendingBox.setText(tr("Enter pending transactions (before booking, as uncleared). Off: an entry is made ", "Wpisuj operacje oczekujące (przed zaksięgowaniem, jako nierozliczone). Wyłączone: wpis powstaje ")
            + tr("only after the bank books the transaction.", "dopiero po zaksięgowaniu operacji przez bank."));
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
            note(tr("Banks that limit downloads: ", "Banki, które ograniczyły liczbę pobrań: ") + android.text.TextUtils.join(", ", limited) + tr(". In the background at most every 6 hours.", ". W tle najwyżej co 6 godzin."));
            button(tr("Remove the limit", "Zdejmij ograniczenie"), () -> {
                SharedPreferences.Editor edit = EnableBankingStore.prefs(this).edit();
                for (String bank : limited) edit.remove("sync_limited|" + bank);
                edit.commit();
                render();
            });
        }
        final List<PayeeRules.Rule> rules = RuleDialog.load(this);
        // Bank names, transfer rules and the account links live together in "Payees and accounts" (one place for all).
        final List<TransferRules.Rule> transfers = TransferRules.load(this);
        button(tr("Payees and accounts (", "Płatnicy i konta (") + PlusLang.count(rules.size(), "name", "names", "nazwa", "nazwy", "nazw") + ", " + PlusLang.count(transfers.size(), "transfer rule", "transfer rules", "reguła transferu", "reguły transferów", "reguł transferów") + ")…",
            () -> startActivity(new Intent(this, AlertProfilesActivity.class).putExtra(AlertProfilesActivity.EXTRA_MAPPINGS, true)));
    }

    /** The "always a transfer" rules: tap one to remove it. */
    private void manageTransferRules() {
        final List<TransferRules.Rule> rules = TransferRules.load(this);
        if (rules.isEmpty()) {
            render();
            return;
        }
        Map<String, String> names = new java.util.HashMap<>();
        try {
            for (BankImportStore.Account a : BankImportStore.open(this).accounts()) names.put(a.guid, a.name);
        } catch (Exception unavailable) {
            // the rules are still listed, with "?" for the accounts
        }
        List<String> items = new ArrayList<>();
        for (TransferRules.Rule r : rules) {
            String own = names.containsKey(r.account) ? names.get(r.account) : "?";
            String peer = names.containsKey(r.peer) ? names.get(r.peer) : "?";
            items.add(tr("“", "„") + r.pattern + "” · " + (r.sign > 0 ? peer + " → " + own : own + " → " + peer));
        }
        new PlusTheme.Plain(this).setTitle(tr("Transfer rules · tap to remove", "Reguły transferów · dotknij, aby usunąć"))
            .setItems(items.toArray(new String[0]), (d, i) -> new PlusTheme.Plain(this)
                .setMessage(tr("Remove the rule ", "Usunąć regułę ") + items.get(i) + "?")
                .setNegativeButton(tr("Cancel", "Anuluj"), null)
                .setPositiveButton(tr("Remove", "Usuń"), (d2, w) -> {
                    TransferRules.save(this, TransferRules.remove(rules, rules.get(i)));
                    manageTransferRules();
                }).show())
            .setNegativeButton(tr("Close", "Zamknij"), (d, w) -> render()).show();
    }

    /**
     * "Compare from" for one YNAB account: today (the account was kept by hand until now), a chosen date, or the whole
     * 90 days. Bank lines and unconfirmed entries before it stay out; the balance is still compared in full.
     */
    private void chooseStart(final String guid, final String accountName, final boolean reload) {
        final String key;
        try {
            key = BankImportStore.open(this).key;
        } catch (Exception e) {
            error(e);
            return;
        }
        List<String> options = new ArrayList<>();
        options.add(tr("From today: earlier transactions are already in YNAB", "Od dziś: wcześniejsze operacje są już w YNAB"));
        options.add(tr("From a date…", "Od wybranej daty…"));
        options.add(tr("The last 90 days: review everything", "Ostatnie 90 dni: przejrzyj wszystko"));
        ItemChoice apply = i -> {
            if (i == 1) {
                PlusUi.pickDate(this, "", null, date -> {
                    BankSync.setStart(this, key, guid, date.compareTo(BankImportStore.today(0)) > 0 ? BankImportStore.today(0) : date);
                    startChanged(reload);
                });
                return;
            }
            BankSync.setStart(this, key, guid, i == 0 ? BankImportStore.today(0) : "");
            startChanged(reload);
        };
        new PlusTheme.Plain(this).setTitle(tr("Compare “", "Porównuj „") + accountName + tr("” with the bank from", "” z bankiem od"))
            .setItems(options.toArray(new String[0]), (d, i) -> apply.select(i))
            .setNegativeButton(tr("Later", "Później"), null).show();
    }

    private void startChanged(boolean reload) {
        toast(tr("Saved. The balance is still compared in full; an old difference can be evened out with “Adjust to the bank”.",
            "Zapisano. Saldo jest nadal porównywane w całości; starą różnicę wyrównasz przyciskiem „Wyrównaj do banku”."));
        // The last download planned again with the new date: no question to the bank.
        if (reload) showSaved();
        else render();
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
        new PlusTheme.Plain(this).setTitle(bank + " · " + label(account) + tr(" → account in “", " → konto w „") + store.budgetName() + "”")
            .setItems(names.toArray(new String[0]), (d, which) -> {
                if (which == accounts.size()) {
                    EnableBankingStore.prefs(this).edit().remove(key).commit();
                    render();
                    return;
                }
                BankImportStore.Account chosen = accounts.get(which);
                EnableBankingStore.prefs(this).edit().putString(key, chosen.guid).commit();
                render();
                // A new link: ask once from when to compare, so an account kept by hand does not get 90 days to click.
                if (!EnableBankingStore.prefs(this).contains(BankSync.startKey(store.key, chosen.guid))) chooseStart(chosen.guid, chosen.name, false);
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
            java.util.Set<String> keptDeleted = EnableBankingStore.deferred(context, keptDeletedKey(lastKey));
            List<BankRow> rows = new ArrayList<>();
            // "Compare from" (BankSync.start): a bank may return older lines than asked; they stay out of the review.
            String start = BankSync.start(context, store.key, raw.guid);
            for (Map<String, Object> tx : raw.transactions) {
                BankRow row = EnableBankingCore.normalize(tx, raw.hash);
                if (!start.isEmpty() && row.date.compareTo(start) < 0) continue;
                rows.add(row);
            }
            java.util.Collections.sort(rows, (x, y) -> x.date.compareTo(y.date));
            // Type, description payee and purchase flags first: alert matching and planning read them.
            profiles.apply(raw.bank, rows);
            hints.prepare(raw.bank, rows);
            List<BankImportCore.Existing> existing = store.existing(target.id, BankImportStore.shift(raw.from, -BankImportCore.REGISTER_DAYS - 2),
                BankImportStore.shift(raw.to, BankImportCore.REGISTER_DAYS + 2));
            List<BankImportCore.Scheduled> schedules = store.scheduled(target.id);
            List<BankImportCore.Decision> decisions = BankImportCore.plan(rows, existing,
                sharedTargets.contains(raw.guid) ? null : raw.from, BankImportStore.localDay(snapshot.time), schedules, budgetCurrency, scale);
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
                // Unconfirmed entries are looked for from "Compare from" on, also in a download made before it was set.
                check.from = start.compareTo(raw.from) > 0 ? start : raw.from;
                check.asOf(BankImportStore.localDay(snapshot.time));
                check.currency = budgetCurrency;
                check.scale = scale;
                check.existing = existing;
                check.lastAdjustment = store.latestAdjustment(target.id);
                check.feeds = 1;
                if (!raw.balanceError.isEmpty()) {
                    check.bankProblem = tr("could not get the balance from the bank (", "nie udało się pobrać salda z banku (") + raw.balanceError + ")";
                } else {
                    check.bank = EnableBankingCore.balances(raw.balances, budgetCurrency);
                    if (check.bank.isEmpty()) check.bankProblem = tr("the bank gave no balance in the budget currency", "bank nie podał salda w walucie budżetu");
                }
                planned.checks.add(check);
            } else {
                // Several bank accounts feed one YNAB account (e.g. a main account and a card account): the YNAB
                // balance is compared with their sum, kind by kind.
                check.feeds++;
                if (!check.bankProblem.isEmpty()) {
                    // The first account already had no usable balance: the sum stays unknown.
                } else if (!raw.balanceError.isEmpty()) {
                    check.bank.clear();
                    check.bankProblem = tr("could not get the balance of one of the bank accounts (", "nie udało się pobrać salda jednego z rachunków (") + raw.balanceError + ")";
                } else {
                    check.bank = EnableBankingCore.sumBalances(check.bank, EnableBankingCore.balances(raw.balances, budgetCurrency));
                    if (check.bank.isEmpty()) check.bankProblem = tr("the bank accounts give different kinds of balance, they cannot be added up",
                        "rachunki podają różne rodzaje salda, nie da się ich zsumować");
                }
                if (raw.from.compareTo(check.from) > 0) check.from = raw.from;
                if (start.compareTo(check.from) > 0) check.from = start;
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
                line.feed = raw.hash;
                line.restoreDeferred(deferred);
                BankImportCore.Existing gone = d.action == BankImportCore.Action.ALREADY && !d.candidates.isEmpty() ? d.candidates.get(0) : null;
                if (gone != null && gone.deleted && !keptDeleted.contains(d.marker)) {
                    line.deletedEntry = gone;
                    d.action = BankImportCore.Action.NEW;
                    d.candidates.clear();
                } else if (gone != null && gone.deleted) {
                    line.keptDeletedEntry = gone;
                }
                if (d.action == BankImportCore.Action.MATCH || d.action == BankImportCore.Action.UPDATE
                    || d.action == BankImportCore.Action.STALE || d.action == BankImportCore.Action.ALREADY) line.matchId = d.candidates.get(0).id;
                if (d.action == BankImportCore.Action.SCHEDULE) line.schedule = d.schedules.get(0);
                planned.lines.add(line);
            }
        }
        internalTransfers(planned.lines, store);
        nameLines(planned.lines, hints.resolve(), rules, store);
        transferLines(planned.lines, TransferRules.load(context), store);
        findMistakes(planned, store);
        findGroups(planned);
        return planned;
    }

    static String keptDeletedKey(String lastKey) {
        return "deleted-kept|" + lastKey;
    }

    /**
     * Two bank accounts of one YNAB account: +X on one and −X on the other within INTERNAL_DAYS is a move between
     * them. Both sides are skipped (nothing changes in YNAB); the nearest dates pair first, each line once.
     */
    static void internalTransfers(List<Line> lines, BankImportStore store) {
        List<Line[]> pairs = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            Line a = lines.get(i);
            if (!internalCandidate(a)) continue;
            for (int j = i + 1; j < lines.size(); j++) {
                Line b = lines.get(j);
                if (!internalCandidate(b) || b.accountId != a.accountId || b.feed.equals(a.feed)
                    || b.decision.amount != -a.decision.amount
                    || BankImportCore.dayDistance(a.decision.row.date, b.decision.row.date) > BankImportCore.INTERNAL_DAYS) continue;
                pairs.add(new Line[] {a, b});
            }
        }
        java.util.Collections.sort(pairs, (x, y) -> Integer.compare(
            BankImportCore.dayDistance(x[0].decision.row.date, x[1].decision.row.date),
            BankImportCore.dayDistance(y[0].decision.row.date, y[1].decision.row.date)));
        for (Line[] pair : pairs) {
            if (pair[0].internalPeer != null || pair[1].internalPeer != null) continue;
            pair[0].internalPeer = pair[1];
            pair[1].internalPeer = pair[0];
            for (Line side : pair) {
                Line other = side == pair[0] ? pair[1] : pair[0];
                side.decision.action = BankImportCore.Action.UNSUPPORTED;
                side.decision.candidates.clear();
                side.decision.schedules.clear();
                side.decision.reason = tr("a move between your bank accounts (", "przeniesienie między Twoimi rachunkami (") + side.accountLabel
                    + (side.decision.amount < 0 ? " → " : " ← ") + other.accountLabel
                    + tr("), both in “", "), oba w „") + side.budgetAccount + tr("”: nothing to enter", "”: nic do wpisania");
                side.selected = false;
            }
        }
    }

    private static boolean internalCandidate(Line line) {
        BankImportCore.Action a = line.decision.action;
        return line.internalPeer == null && line.decision.amount != 0 && !line.feed.isEmpty()
            && (a == BankImportCore.Action.NEW || a == BankImportCore.Action.AMBIGUOUS && line.decision.candidates.isEmpty());
    }

    /**
     * Unconfirmed YNAB entries typed as the sum of several bank lines (BankImportCore.sumGroup): the lines ask
     * "one entry in YNAB?" under To decide. Plain one-account entries only; each line in at most one group.
     */
    private static void findGroups(Planned planned) {
        java.util.Set<Long> linked = linkedIds(planned.lines, new java.util.HashSet<>());
        java.util.Set<Line> used = new java.util.HashSet<>();
        for (AccountCheck check : planned.checks) {
            for (BankImportCore.Existing entry : BankImportCore.unconfirmed(check.existing, linked, check.from, check.until)) {
                if (entry.transfer || entry.split) continue;
                List<Line> free = new ArrayList<>();
                List<BankImportCore.Decision> decisions = new ArrayList<>();
                for (Line line : planned.lines) {
                    if (line.accountId != check.accountId || used.contains(line) || line.deferred || line.matchId > 0
                        || line.schedule != null || line.transferAccount != null || line.decision.action != BankImportCore.Action.NEW) continue;
                    free.add(line);
                    decisions.add(line.decision);
                }
                List<BankImportCore.Decision> set = BankImportCore.sumGroup(entry, decisions);
                if (set == null) continue;
                List<Line> group = new ArrayList<>();
                for (BankImportCore.Decision d : set) group.add(free.get(decisions.indexOf(d)));
                for (Line member : group) {
                    member.group = group;
                    member.groupEntry = entry;
                    member.selected = false;
                    used.add(member);
                }
            }
        }
    }

    /** "Match together": every member of the group links to its entry. */
    private static void acceptGroup(Line line) {
        for (Line member : line.group) {
            member.groupAccepted = true;
            member.groupDismissed = false;
            member.matchId = line.groupEntry.id;
            if (member.decision.existing(line.groupEntry.id) == null) member.decision.candidates.add(line.groupEntry);
            member.selected = member.canSelect();
        }
    }

    /** "Separate transactions": back to separate lines, and the entry back on "In YNAB but not at the bank". */
    private static void dismissGroup(Line line) {
        for (Line member : line.group) {
            if (member.groupAccepted) {
                member.matchId = 0;
                member.decision.candidates.remove(line.groupEntry);
            }
            member.groupAccepted = false;
            member.groupDismissed = true;
            member.selected = false;
        }
    }

    /** The lines to save with their whole groups: a group is one write and is never saved in part. */
    static List<Line> withGroups(List<Line> lines) {
        java.util.LinkedHashSet<Line> out = new java.util.LinkedHashSet<>();
        for (Line line : lines) {
            if (line.groupAccepted && line.group != null) out.addAll(line.group);
            else out.add(line);
        }
        return new ArrayList<>(out);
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
                others.put(line.accountId, store.otherAccounts(line.accountId, BankImportStore.shift(check.from, -BankImportCore.REGISTER_DAYS),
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
            if (line.asksAboutGroup()) linked.add(line.groupEntry.id);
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
                balance = BankBalance.compare(check, store.balance(check.accountId));
            } catch (RuntimeException closed) {
                balance = null;
            }
            boolean differs = balance != null && balance.diff != 0;
            mismatch |= differs;
            edit.putBoolean(BankSync.mismatchKey(store.key, check.guid), differs);
            boolean waiting = false;
            for (Line line : lines) if (line.accountId == check.accountId && open(line)) waiting = true;
            if (balance != null && !differs && !waiting && missing.isEmpty()) {
                for (String hash : check.hashes) edit.putString(BankSync.cleanKey(store.key, hash), check.downloadDay);
            }
        }
        StringBuilder text = new StringBuilder(tr("From bank", "Z banku"));
        if (todo > 0) text.append(" · ").append(todo).append(tr(" to do", " do zrobienia"));
        if (unconfirmed > 0) text.append(" · ").append(unconfirmed).append(tr(" only in YNAB", " tylko w YNAB"));
        if (mismatch) text.append(tr(" · ⚠ balance", " · ⚠ saldo"));
        String failed = EnableBankingStore.prefs(context).getString(BankSync.FAILED, "");
        if (!failed.isEmpty()) text.append(tr(" · ⚠ not downloaded: ", " · ⚠ nie pobrano: ")).append(failed);
        else if (todo == 0 && unconfirmed == 0 && !mismatch && !checks.isEmpty()) text.append(" · ✓");
        edit.putString("drawer_summary", text.toString()).putInt("drawer_todo", todo).apply();
        AppShortcuts.refresh(context);
    }

    private void fetchForImport(boolean autoSave) {
        fetchForImport(autoSave, true, false);
    }

    /** force: ask the bank even when the last download is younger than 15 minutes; wide: ignore the checkpoint. */
    private void fetchForImport(boolean autoSave, boolean force, boolean wide) {
        FETCH_LABEL = tr("Downloading from the bank…", "Pobieranie z banku…");
        load(FETCH_LABEL, autoSave, () -> BankSync.obtain(this, force, wide));
    }

    private void load(String label, boolean autoSave, java.util.concurrent.Callable<BankSync.Snapshot> source) {
        // A second entry during a download used to bump the generation and so throw away the running download's
        // list (the drawer showed "1 to do", the screen only the button). The running download already brings it.
        if (busy) return;
        final int selectedGeneration = ++generation;
        work(label, () -> {
            BankImportStore store = BankImportStore.open(this);
            BankSync.Snapshot snapshot = source.call();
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
                    NotificationEntry.closeImported(this, store);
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
                fetchFailed = snapshot.failed;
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
        Map<Long, String> guids = new java.util.HashMap<>();
        try {
            for (BankImportStore.Account a : store.accounts()) guids.put(a.id, a.guid);
        } catch (Exception unavailable) {
            // Without the account list only the rules for every account apply.
        }
        for (Line line : lines) {
            String own = guids.get(line.accountId);
            BankImportCore.Decision d = line.decision;
            String bankPayee = derivedPayee(d.row);
            String fromNotification = named.get(d.row);
            line.payeeFromNotification = fromNotification != null;
            line.payee = line.payeeFromNotification ? fromNotification : bankPayee;
            line.source = line.payee;
            // A rule may be written for the notification's shop name or for the bank's own text.
            // A line without any name only carries its type ("BLIK"): an old rule for that word must not rename every payment.
            boolean anonymous = d.row.genericPayee && !line.payeeFromNotification;
            PayeeRules.Rule rule = anonymous ? null : PayeeRules.find(line.source, rules, own);
            if (rule == null && line.payeeFromNotification) rule = PayeeRules.find(bankPayee, rules, own);
            // "Transfer : Revolut" (from the notification's own rule or from a rule for this name): not a payee name
            // but a transfer, made in transferLines like an "Always a transfer" rule (the user's Revolut top-up
            // came as payee "Transfer : <account>" waiting for a category, so it could not be saved).
            String transfer = PayeeRules.transferAccount(line.payee);
            if (transfer == null && rule != null) transfer = PayeeRules.transferAccount(rule.payee);
            if (transfer != null) {
                line.ruleTransfer = transfer;
                rule = null;
                if (PayeeRules.transferAccount(line.payee) != null) {
                    line.payee = bankPayee;
                    line.source = bankPayee;
                }
            }
            if (rule != null) {
                line.payee = rule.payee;
                line.payeeFromRule = true;
            }
            // Payee and source stay equal unless a rule renamed the line (applyRuleToReview compares them).
            boolean unchanged = line.payee.equals(line.source);
            line.payee = store.knownPayee(line.payee);
            if (unchanged) line.source = line.payee;
            // History of the word "BLIK" says nothing about this shop: an unnamed line waits for the user's category.
            if (d.action == BankImportCore.Action.NEW && line.onBudget && (!anonymous || line.payeeFromRule)) {
                line.categoryId = store.suggestCategory(line.payee, d.amount, d.row.date);
            }
            // A hold that disappeared or a new payment near a schedule needs an explicit choice.
            line.selected = d.action == BankImportCore.Action.MATCH || d.action == BankImportCore.Action.UPDATE
                || d.action == BankImportCore.Action.SCHEDULE
                || (d.action == BankImportCore.Action.NEW && d.schedules.isEmpty() && (line.categoryId > 0 || !line.onBudget));
        }
    }

    /** "Always a transfer" rules: a new line whose bank text holds the pattern becomes a new transfer to the rule's account. */
    static void transferLines(List<Line> lines, List<TransferRules.Rule> rules, BankImportStore store) {
        boolean named = false;
        for (Line line : lines) named |= line.ruleTransfer != null;
        if (rules.isEmpty() && !named) return;
        Map<Long, BankImportStore.Account> byId = new java.util.HashMap<>();
        Map<String, BankImportStore.Account> byGuid = new java.util.HashMap<>();
        for (BankImportStore.Account a : store.accounts()) {
            byId.put(a.id, a);
            byGuid.put(a.guid, a);
        }
        for (Line line : lines) {
            BankImportCore.Decision d = line.decision;
            if (d.action != BankImportCore.Action.NEW || line.matchId != 0 || line.schedule != null || line.transferAccount != null) continue;
            BankImportStore.Account own = byId.get(line.accountId);
            if (own == null) continue;
            TransferRules.Rule rule = TransferRules.find(rules, own.guid, d.amount, transferText(line));
            BankImportStore.Account peer = rule == null ? null : byGuid.get(rule.peer);
            if (peer == null && line.ruleTransfer != null) {
                for (BankImportStore.Account a : byId.values()) if (a.name != null && a.name.trim().equalsIgnoreCase(line.ruleTransfer.trim())) peer = a;
            }
            if (peer == null || peer.id == own.id) continue;
            line.transferAccount = peer;
            line.transferFromRule = true;
            line.confirmedNew = true;
            line.categoryId = 0;
            line.selected = line.canSelect();
            // The other account's bank line of the same transfer is the entry this saves there: it must not be
            // saved as a second entry. After the save it is matched to that entry like any transfer side.
            for (Line other : lines) {
                if (other == line || other.accountId != peer.id || other.decision.action != BankImportCore.Action.NEW
                    || other.decision.amount != -d.amount || other.transferAccount != null
                    || BankImportCore.dayDistance(d.row.date, other.decision.row.date) > BankImportCore.MATCH_DAYS) continue;
                other.selected = false;
                other.decision.action = BankImportCore.Action.AMBIGUOUS;
                other.decision.reason = PlusLang.tr("The other side of the transfer with ", "Druga strona transferu z kontem ") + own.name
                    + PlusLang.tr(": save that one first", ": najpierw zapisz tamten");
                break;
            }
        }
    }

    /** The bank's own text of a line for transfer rules: its payee and description. */
    static String transferText(Line line) {
        BankRow row = line.decision.row;
        return line.source + " " + (row.payee == null ? "" : row.payee) + " " + (row.memo == null ? "" : row.memo);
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
        AlertDialog dialog = new PlusTheme.Plain(this).setTitle(tr("Search the download", "Szukaj w pobraniu"))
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

    private void renderReview(final BankImportStore store) {
        setTitle(tr("Bank transactions", "Operacje z banku"));
        Map<Long,String> accounts = new java.util.LinkedHashMap<>();
        for (Line line : review) accounts.put(line.accountId, line.budgetAccount);
        LinearLayout chips = new LinearLayout(this);
        chips.setGravity(android.view.Gravity.CENTER_VERTICAL);
        chips.setPadding(dp(12), dp(8), dp(4), dp(4));
        // One segmented bar instead of three grey buttons: equal widths and heights, the active filter filled.
        LinearLayout tabs = new LinearLayout(this);
        tabs.setBackground(AddonTheme.cardSurface(this));
        tabs.setPadding(dp(3), dp(3), dp(3), dp(3));
        for (final ReviewFilter chipFilter : new ReviewFilter[]{ReviewFilter.TODO, ReviewFilter.LINKED, ReviewFilter.ATTENTION}) {
            int count = 0;
            for (Line line : review) if (matchesScope(line) && chipFilter.includes(line)) count++;
            boolean active = chipFilter == reviewFilter;
            TextView tab = new TextView(this);
            android.text.SpannableStringBuilder tabText = new android.text.SpannableStringBuilder(String.valueOf(count));
            tabText.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD), 0, tabText.length(), 0);
            tabText.setSpan(new android.text.style.RelativeSizeSpan(1.3f), 0, tabText.length(), 0);
            tabText.append("\n").append(chipFilter.label);
            tab.setText(tabText);
            tab.setTextSize(12);
            tab.setGravity(android.view.Gravity.CENTER);
            tab.setMaxLines(2);
            tab.setPadding(dp(2), dp(5), dp(2), dp(5));
            tab.setTextColor(active ? AddonTheme.actionColor(this) : secondaryColor());
            if (active) {
                android.graphics.drawable.GradientDrawable fill = new android.graphics.drawable.GradientDrawable();
                fill.setCornerRadius(dp(10));
                fill.setColor((AddonTheme.actionColor(this) & 0x00FFFFFF) | 0x24000000);
                tab.setBackground(fill);
            }
            tab.setContentDescription(tr("Filter · ", "Filtr · ") + chipFilter.label + " · " + count);
            tab.setClickable(true);
            tab.setEnabled(!busy);
            tab.setOnClickListener(v -> {
                resetFilter(chipFilter);
                render();
            });
            tabs.addView(tab, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        }
        chips.addView(tabs, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        android.widget.ImageButton find = new android.widget.ImageButton(this, null, android.R.attr.borderlessButtonStyle);
        find.setPadding(0, 0, 0, 0);
        // The borderless style does not say so, and the default would stretch the drawing over the whole button.
        find.setScaleType(android.widget.ImageView.ScaleType.CENTER);
        find.setEnabled(!busy);
        find.setOnClickListener(v -> editReviewSearch());
        LinearLayout.LayoutParams findPlace = new LinearLayout.LayoutParams(dp(44), dp(48));
        findPlace.gravity = android.view.Gravity.CENTER_VERTICAL;
        chips.addView(find, findPlace);
        find.setContentDescription(searchText.isEmpty() ? tr("Search", "Szukaj") : tr("Search · ", "Szukaj · ") + searchText);
        Button more = smallButton(chips, "⋯", () -> moreReviewActions(accounts));
        find.setImageDrawable(PlusUi.searchIcon(this, more.getCurrentTextColor(), !searchText.isEmpty()));
        more.setContentDescription(tr("More filters and options", "Więcej filtrów i opcji"));
        layout.addView(chips, 0);

        List<Line> marked = new ArrayList<>();
        for (Line line : review) if (line.selected && line.canMark()) marked.add(line);
        if (!marked.isEmpty()) layout.addView(selectionBar(store, marked), 1);

        int shownCount = 0;
        for (Line line : review) if (visible(line)) shownCount++;
        boolean chipFilter = reviewFilter == ReviewFilter.TODO || reviewFilter == ReviewFilter.LINKED || reviewFilter == ReviewFilter.ATTENTION;
        small(store.budgetName() + " · " + shownCount + tr(" of ", " z ") + review.size() + tr(" transactions", " operacji")
            + (chipFilter ? "" : tr(" · filter: ", " · filtr: ") + reviewFilter.label)
            + (searchText.isEmpty() ? "" : tr(" · searching: ", " · szukasz: ") + searchText)
            + (reviewAccount == 0 ? "" : tr(" · account: ", " · konto: ") + accountName(accounts, reviewAccount))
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
        actions.setPadding(0, 0, 0, dp(4));
        Button back = PlusUi.button(this, tr("Back", "Wróć"), false, this::closeReview);
        back.setEnabled(!busy);
        back.setPadding(dp(18), 0, dp(18), 0);
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(-2, dp(48));
        backParams.rightMargin = dp(8);
        actions.addView(back, backParams);
        Button save = PlusUi.button(this, "", true, () -> previewSave(store));
        save.setMinHeight(dp(48));
        save.setPadding(dp(8), dp(6), dp(8), dp(6));
        actions.setGravity(android.view.Gravity.CENTER_VERTICAL);
        actions.addView(save, new LinearLayout.LayoutParams(0, -2, 1));
        layout.addView(footer);
        updateReviewFooter(store, save, hiddenSelected);

        page.addView(new View(this), new LinearLayout.LayoutParams(1, dp(8)));
        for (Line line : displayed) renderReviewLine(line, store, save, hiddenSelected);
        if (displayed.isEmpty()) note(tr("No results for this filter.", "Brak wyników dla tego filtra."));
        if (reviewFilter == ReviewFilter.TODO) {
            int linked = 0;
            for (Line line : review) if (matchesScope(line) && ReviewFilter.LINKED.includes(line)) linked++;
            if (linked > 0) {
                LinearLayout card = PlusUi.card(this);
                PlusUi.row(card, tr("✓ Already in YNAB: ", "✓ Mają już wpis w YNAB: ") + linked, null, tr("Show", "Pokaż"), PlusUi.PILL_OK, null, () -> {
                    resetFilter(ReviewFilter.LINKED);
                    render();
                });
                page.addView(card, PlusUi.cardParams(this));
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
        // Otherwise the button next to the time of the download does it.
        if (fetchedAt <= 0) {
            options.add(tr("Refresh from the bank", "Odśwież z banku"));
            actions.add(() -> fetchForImport(false, true, false));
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
            options.add(tr("YNAB account: ", "Konto YNAB: ") + (reviewAccount == 0 ? tr("all", "wszystkie") : accountName(accounts, reviewAccount)) + "…");
            actions.add(() -> choose(tr("YNAB account", "Konto YNAB"), names, i -> {
                reviewAccount = ids.get(i);
                resetFilter(reviewFilter);
                render();
            }));
        }
        for (final AccountCheck check : checks) {
            String start;
            try {
                start = BankSync.start(this, BankImportStore.open(this).key, check.guid);
            } catch (Exception closed) {
                continue;
            }
            options.add(tr("Compare from: ", "Porównuj od: ") + (start.isEmpty() ? tr("90 days ago", "90 dni wstecz") : PlusUi.day(start)) + " · " + check.budgetAccount + "…");
            actions.add(() -> chooseStart(check.guid, check.budgetAccount, true));
        }
        options.add(tr("Download the last 90 days…", "Pobierz 90 dni wstecz…"));
        actions.add(() -> confirm(tr("Download the last 90 days", "Pobierz 90 dni wstecz"), tr("Downloads the last ", "Pobiera z banku ostatnie ") + (BankSync.SYNC_DAYS_BACK + 1)
            + tr(" days from the bank (not before “Compare from”), not only the days since the last check that matched. Older gaps go to the review, and “In YNAB but not at the bank” covers the whole period. ", " dni (nie wcześniej niż „Porównuj od”), a nie tylko dni od ostatniego zgodnego sprawdzenia. Starsze braki trafią do przeglądu, a lista „W YNAB, ale nie w banku” obejmie cały ten okres. ")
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
                toast(tr("Category assigned to ", "Przypisano kategorię ") + PlusLang.count(categorizable.size(), "transaction", "transactions", "operacji", "operacjom", "operacjom") + tr(". Nothing is saved yet.", ". Nic jeszcze nie zapisano."));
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

    /** Suggested category from this payee's history first, then all categories; the search field filters both. */
    private void pickLineCategory(final Line line, final BankImportStore store) {
        long suggested = line.anonymous() ? 0 : store.likelyCategory(line.payee, line.decision.amount, line.decision.row.date);
        String title = reviewName(line) + " · " + bankAmount(line.decision.row);
        pickCategory(store, title, suggested, category -> {
            line.categoryId = category;
            render();
        });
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
        amount.setText(bankAmount(line.decision.row));
        amount.setTypeface(null, android.graphics.Typeface.BOLD);
        amount.setTextColor(AddonTheme.titleColor(this));
        amount.setPadding(dp(6), 0, dp(8), 0);
        primary.addView(amount);
        details.addView(primary);
        String name0 = reviewName(line);
        String type = row.typeLabel == null || row.typeLabel.isEmpty() || name0.startsWith(row.typeLabel) ? "" : " · " + row.typeLabel;
        String origin = line.payeeFromNotification ? tr(" · from a notification", " · z powiadomienia") : line.payeeFromRule ? tr(" · rule", " · reguła")
            : row.payeeFromDescription && line.payee.equals(line.source) ? tr(" · from the bank description", " · z opisu banku") : "";
        addReviewCaption(details, PlusUi.day(row.date) + type + origin + " · " + line.budgetAccount);
        boolean chip = line.categorizable() && store.writable();
        if (!chip) addReviewCaption(details, shortReviewStatus(line));
        // "+ payee" and "+ category" side by side on one line instead of two tall rows.
        LinearLayout chipRow = new LinearLayout(this);
        chipRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
        if (chip && line.decision.row.genericPayee && !line.payeeFromNotification && !line.payeeFromRule) {
            // BLIK and phone payments come without a shop name: pick the payee here; its usual category follows.
            Button payee = new Button(this, null, android.R.attr.borderlessButtonStyle);
            payee.setAllCaps(false);
            payee.setText(line.anonymous() ? tr("+ payee", "+ płatnik") : tr("Payee: ", "Płatnik: ") + line.payee + " ▾");
            payee.setContentDescription(tr("Payee · ", "Płatnik · ") + name0);
            payee.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
            payee.setMinHeight(dp(36));
            payee.setMinimumHeight(dp(36));
            payee.setSingleLine(true);
            payee.setEllipsize(android.text.TextUtils.TruncateAt.END);
            payee.setMaxWidth(dp(160));
            payee.setPadding(0, 0, dp(18), 0);
            payee.setTextColor(AddonTheme.actionColor(this));
            payee.setEnabled(!busy);
            payee.setOnClickListener(v -> RuleDialog.pickPayee(this, picked -> {
                String chosen = picked == null ? "" : picked.trim();
                if (chosen.isEmpty()) return;
                line.payee = chosen;
                if (line.onBudget) {
                    long suggested = store.suggestCategory(chosen, line.decision.amount, line.decision.row.date);
                    if (suggested > 0 || takenForIncome(line, store)) line.categoryId = suggested;
                }
                line.selected = line.canSelect();
                render();
            }));
            chipRow.addView(payee, new LinearLayout.LayoutParams(-2, dp(40)));
        }
        if (chip) {
            Button category = new Button(this, null, android.R.attr.borderlessButtonStyle);
            category.setAllCaps(false);
            category.setText(line.categoryId > 0 ? store.categoryName(line.categoryId) + " ▾" : tr("+ category", "+ kategoria"));
            category.setContentDescription(tr("Category · ", "Kategoria · ") + name0);
            category.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
            category.setMinHeight(dp(36));
            category.setMinimumHeight(dp(36));
            category.setSingleLine(true);
            category.setEllipsize(android.text.TextUtils.TruncateAt.END);
            category.setMaxWidth(dp(chipRow.getChildCount() == 0 ? 260 : 160));
            category.setPadding(0, 0, dp(8), 0);
            category.setTextColor(AddonTheme.actionColor(this));
            category.setEnabled(!busy);
            category.setOnClickListener(v -> pickLineCategory(line, store));
            chipRow.addView(category, new LinearLayout.LayoutParams(-2, dp(40)));
        }
        if (chipRow.getChildCount() > 0) details.addView(chipRow);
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
        if (a == BankImportCore.Action.ALREADY && line.keptDeletedEntry != null) return tr("Kept deleted · tap to add again", "Zostawiony jako usunięty · dotknij, aby dodać ponownie");
        if (a == BankImportCore.Action.ALREADY) return tr("Already imported", "Już zaimportowano");
        if (a == BankImportCore.Action.UNSUPPORTED) return tr("Skipped · ", "Pominięta · ") + line.decision.reason;
        if (a == BankImportCore.Action.STALE) return tr("Check the released hold", "Sprawdź zwolnioną blokadę");
        if (line.decision.updatesHold(line.matchId)) return tr("Will settle the hold", "Rozliczy blokadę");
        if (line.schedule != null) return tr("Will enter the scheduled transaction", "Wprowadzi zlecenie");
        if (line.groupAccepted) {
            BankImportCore.Existing entry = line.groupEntry;
            return tr("In YNAB together with ", "W YNAB razem z ") + (line.group.size() - 1) + tr(" more: ", " inn.: ")
                + (entry.payee == null ? "" : entry.payee.trim()) + " " + money(entry.amount, line);
        }
        if (line.matchId > 0) {
            // Show what it links to: the bank's legal name and the user's short payee often differ.
            BankImportCore.Existing entry = line.decision.existing(line.matchId);
            if (entry == null) return tr("Will match a YNAB entry", "Połączy się z wpisem YNAB");
            String payee = entry.payee == null || entry.payee.trim().isEmpty() ? tr("entry without a payee", "wpis bez płatnika") : entry.payee.trim();
            return tr("In YNAB: ", "W YNAB: ") + payee + " · " + dayMonth(entry.date)
                + (line.fix() == null ? "" : tr(" · amount fixed from ", " · popr. kwoty z ") + money(line.fix(), line));
        }
        if (line.moveFrom != null) return tr("Will move the entry from “", "Przeniesie wpis z „") + line.moveFrom.accountName + "”";
        if (line.asksAboutDeleted()) {
            return tr("Imported earlier, then deleted in YNAB: ", "Usunięty w YNAB, był z importu ") + dayMonth(line.deletedEntry.date) + tr(" · add again?", " · dodać ponownie?");
        }
        if (line.asksAboutGroup()) {
            BankImportCore.Existing e = line.groupEntry;
            return tr("One entry for ", "Jeden wpis na ") + line.group.size() + tr(" transactions? ", " operacje? ")
                + money(e.amount, line) + " · " + dayMonth(e.date);
        }
        if (line.asksAboutMistake()) {
            BankImportCore.Existing e = line.mistakes.get(0);
            return tr("Similar entry", "Podobny wpis") + (e.accountId > 0 ? tr(" in “", " w „") + e.accountName + "”" : "") + ": "
                + money(e.amount, line) + " · " + dayMonth(e.date);
        }
        if (line.needsChoice()) return !line.decision.candidates.isEmpty() ? tr("Check the similar entry", "Sprawdź podobny wpis") : tr("Check the scheduled transaction", "Sprawdź zlecenie");
        if (line.missingDetails()) return (line.transferAccount == null ? tr("No entry · ", "Bez wpisu · ") : tr("Transfer · ", "Transfer · "))
            + (line.transferAccount == null && line.payee.isEmpty() ? tr("choose a payee", "wybierz płatnika") : tr("choose a category", "wybierz kategorię"));
        return line.transferAccount == null ? tr("Will add a new entry", "Doda nowy wpis") : tr("Will create a transfer", "Utworzy transfer");
    }

    /**
     * One bank transaction: what it is, what will be saved ("Save as") and one main button. Opening the form or the
     * matched entry saves nothing by itself.
     */
    private void showReviewDetails(Line line, BankImportStore store) {
        BankImportCore.Action action = line.decision.action;
        BankRow row = line.decision.row;
        BankImportCore.Existing entry = line.decision.existing(line.matchId);
        boolean settled = action == BankImportCore.Action.ALREADY || action == BankImportCore.Action.UNSUPPORTED;
        boolean choosable = !line.deferred && !settled && action != BankImportCore.Action.UPDATE && action != BankImportCore.Action.STALE
            && !line.asksAboutDeleted();
        boolean fresh = choosable && entry == null && line.schedule == null && line.moveFrom == null;
        // "Save as" already says it all for a booked new entry and for an ordinary match.
        boolean plain = choosable && !line.needsChoice() && !row.pending && line.transferAccount == null && line.schedule == null
            && line.moveFrom == null && !line.groupAccepted && line.fix() == null && !line.decision.updatesHold(line.matchId);
        final AlertDialog[] self = new AlertDialog[1];
        LinearLayout body = PlusUi.dialogBody(this);
        if (fresh) newEntry(body, line, store);
        else body.addView(comparison(line, store, !plain));
        if (!plain) body.addView(box(line.deferred ? tr("The transaction is deferred.", "Operacja jest odłożona.") : whatHappens(line, store)));
        if (choosable) PlusUi.choiceField(body, tr("Save as", "Zapisz jako"), savedAs(line), () -> {
            self[0].dismiss();
            chooseSavedAs(line, store);
        });

        final Learn learn = line.deferred || !line.canSelect() ? null : learnable(line, RuleDialog.load(this));
        final CheckBox remember = learn == null ? null : learnBox(learn);
        if (remember != null) {
            LinearLayout.LayoutParams space = new LinearLayout.LayoutParams(-1, -2);
            space.topMargin = dp(8);
            body.addView(remember, space);
        }

        List<Button> buttons = new ArrayList<>();
        if (store.writable()) {
            if (line.deferred) {
                // Only the way back below.
            } else if (line.keptDeletedEntry != null && action == BankImportCore.Action.ALREADY) {
                // "Keep deleted" was final before: the user regretted it and had no way back (2026-12-11).
                buttons.add(windowButton(self, tr("Add again", "Dodaj ponownie"), "", true, () -> undoKeepDeleted(line)));
            } else if (line.asksAboutDeleted()) {
                buttons.add(windowButton(self, tr("Add again", "Dodaj ponownie"), "", true, () -> addDeletedAgain(line)));
                buttons.add(windowButton(self, tr("Keep deleted", "Zostaw usunięty"), "", false, () -> keepDeleted(line)));
            } else if (choosable && line.needsChoice()) {
                buttons.add(windowButton(self, tr("Choose how to save it…", "Wybierz, jak zapisać…"), "", true, () -> chooseSavedAs(line, store)));
            } else if (line.canSelect()) {
                buttons.add(windowButton(self, action == BankImportCore.Action.STALE ? tr("Delete the entry", "Usuń wpis") : tr("Save", "Zapisz"), "", true, () -> {
                    if (remember != null && remember.isChecked()) rememberAll(java.util.Collections.singletonList(learn), store);
                    saveReview(java.util.Collections.singletonList(line));
                }));
            }
            // Without a payee or category there is nothing to save yet: the form is then the main way.
            if (canOpenForm(line, store)) {
                buttons.add(windowButton(self, tr("Open in the form…", "Otwórz w formularzu…"), line.transferAccount != null
                    ? tr("category, memo, date", "kategoria, notatka, data") : tr("payee, category, memo, split", "płatnik, kategoria, notatka, podział"),
                    buttons.isEmpty(), () -> openForm(line, store)));
            } else if (entry != null && line.canSelect() && action != BankImportCore.Action.STALE && !line.groupAccepted) {
                buttons.add(windowButton(self, tr("Open the entry…", "Otwórz wpis…"), tr("memo, category, split", "notatka, kategoria, podział"),
                    false, () -> openEntry(line)));
            }
        }
        for (int i = 0; i < buttons.size(); i++) {
            LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(-1, -2);
            size.topMargin = dp(i == 0 ? 16 : 8);
            body.addView(buttons.get(i), size);
        }
        if (line.canDefer()) {
            Button defer = PlusUi.textAction(this, line.deferred ? tr("Back to the review", "Przywróć do przeglądu") : tr("Defer the transaction", "Odłóż operację"), () -> {
                if (setLineDeferred(line, !line.deferred)) self[0].dismiss();
            });
            body.addView(defer, new LinearLayout.LayoutParams(-1, -2));
        }
        self[0] = PlusUi.dialog(this, reviewName(line), (fresh ? entryDay(row) + " · " : "") + line.budgetAccount, body);
    }

    /** The day the entry gets: the purchase day when the bank gave one, with the booking day next to it. */
    private static String entryDay(BankRow row) {
        String written = PlusUi.day(row.writeDate());
        return row.writeDate().equals(row.date) ? written : written + tr(" (booked ", " (zaksięgowano ") + dayMonth(row.date) + ")";
    }

    /** A button of the window above: it closes the window, then does its work. */
    private Button windowButton(AlertDialog[] window, String label, String hint, boolean main, Runnable action) {
        Button button = PlusUi.button(this, "", main, () -> {
            window[0].dismiss();
            action.run();
        });
        button.setText(PlusUi.twoLines(label, hint));
        button.setMinHeight(dp(48));
        button.setPadding(dp(8), dp(6), dp(8), dp(6));
        return button;
    }

    /** Amount, payee and category of an entry YNAB does not have yet, with the bank's own texts under them. */
    private void newEntry(LinearLayout body, Line line, BankImportStore store) {
        BankRow row = line.decision.row;
        TextView amount = new TextView(this);
        amount.setText(PlusUi.money(row.amount, line.decision.amount > 0, row.currency));
        amount.setTextSize(26);
        amount.setTextColor(AddonTheme.titleColor(this));
        amount.setPadding(0, 0, 0, dp(6));
        body.addView(amount);
        String bankName = row.payee == null ? "" : row.payee.trim();
        String payee = line.transferAccount != null ? "Transfer: " + line.transferAccount.name
            : line.anonymous() || line.payee.trim().isEmpty() ? "" : line.payee.trim();
        String from = bankName.isEmpty() ? (row.typeLabel == null ? "" : row.typeLabel) : bankName;
        String source = line.payeeFromNotification ? tr("from the notification: ", "z powiadomienia: ") + line.source
            : from.isEmpty() || PayeeRules.normalize(from).equals(PayeeRules.normalize(payee)) ? "" : tr("from the bank: ", "z banku: ") + from;
        body.addView(infoRow(tr("Payee", "Płatnik"), twoLines(payee.isEmpty() ? tr("choose in the form", "wybierz w formularzu") : payee, source, payee.isEmpty())));
        if (line.categoryRequired()) {
            boolean missing = line.categoryId <= 0;
            body.addView(infoRow(tr("Category", "Kategoria"), twoLines(missing ? tr("choose in the form", "wybierz w formularzu") : store.categoryName(line.categoryId), "", missing)));
        }
        String memo = row.memo == null || row.payeeFromDescription ? "" : row.memo.trim();
        if (!memo.isEmpty()) body.addView(infoRow(tr("Memo", "Notatka"), memo.length() > 120 ? memo.substring(0, 120) + "…" : memo));
    }

    /** What the save makes of the transaction, for the "Save as" field. */
    private static String savedAs(Line line) {
        if (line.asksAboutGroup() || line.groupAccepted) return line.groupAccepted
            ? tr("One entry for ", "Jeden wpis na ") + line.group.size() + tr(" transactions", " operacje") : tr("Choose…", "Wybierz…");
        if (line.needsChoice()) return tr("Choose…", "Wybierz…");
        if (line.transferAccount != null) return tr("Transfer between accounts", "Transfer między kontami");
        if (line.schedule != null) return tr("Payment from a schedule", "Płatność ze zlecenia stałego");
        if (line.moveFrom != null) return tr("Entry moved from “", "Wpis przeniesiony z „") + line.moveFrom.accountName + "”";
        BankImportCore.Existing entry = line.decision.existing(line.matchId);
        if (entry == null) return line.decision.amount > 0 ? tr("New inflow", "Nowy wpływ") : tr("New expense", "Nowy wydatek");
        if (line.fix() != null) return tr("Entry already in YNAB, amount corrected", "Wpis, który już jest w YNAB, z poprawioną kwotą");
        return entry.cleared == 0 && !line.decision.row.pending ? tr("Clearing the entry already in YNAB", "Rozliczenie wpisu, który już jest w YNAB")
            : tr("Link to the entry already in YNAB", "Połączenie z wpisem, który już jest w YNAB");
    }

    /**
     * "Save as": a new entry, a transfer, a due schedule or an entry YNAB already has. Schedules and entries are listed
     * only when some fit this transaction. Afterwards the window opens again with the result.
     */
    private void chooseSavedAs(Line line, BankImportStore store) {
        if (line.group != null && (line.asksAboutGroup() || line.groupAccepted)) {
            editGroup(line, store);
            return;
        }
        List<CharSequence> names = new ArrayList<>();
        List<Runnable> actions = new ArrayList<>();
        int chosen = line.needsChoice() ? -1 : 0;
        Runnable reopen = () -> {
            if (!line.canSelect()) line.selected = false;
            render();
            showReviewDetails(line, store);
        };
        names.add(line.decision.amount > 0 ? tr("New inflow", "Nowy wpływ") : tr("New expense", "Nowy wydatek"));
        actions.add(() -> {
            // A category belongs to an ordinary entry; the one of a transfer to an off-budget account does not carry over.
            if (line.transferAccount != null) line.categoryId = 0;
            point(line, 0, null, null, null);
            line.confirmedNew = true;
            line.mistakesDismissed = true;
            if (line.categoryId <= 0 && line.onBudget) line.categoryId = store.suggestCategory(line.payee, line.decision.amount, line.decision.row.date);
            reopen.run();
        });
        // A schedule or an existing transfer found under "Transfer between accounts…" is not on this list itself.
        if (chosen == 0 && (line.transferAccount != null || line.schedule != null && !line.decision.schedules.contains(line.schedule))) chosen = names.size();
        names.add(twoLines(tr("Transfer between accounts…", "Transfer między kontami…"), line.transferAccount == null ? "" : line.transferAccount.name, false));
        actions.add(() -> chooseTransfer(line, store, reopen));
        for (final BankImportCore.Scheduled s : line.decision.schedules) {
            if (chosen == 0 && line.schedule == s) chosen = names.size();
            boolean same = s.amount == line.decision.amount;
            names.add(twoLines(tr("Payment from a schedule", "Płatność ze zlecenia stałego"),
                scheduleLabel(s, line) + (same ? "" : tr(" · saves the bank amount", " · zapisze kwotę z banku")), false));
            actions.add(() -> {
                if (!same && !s.simple()) {
                    toast(tr("A scheduled transfer or split cannot take another amount from the bank.", "Zaplanowany transfer lub podział nie może przyjąć innej kwoty z banku."));
                    chooseSavedAs(line, store);
                    return;
                }
                point(line, 0, s, null, null);
                reopen.run();
            });
        }
        for (final BankImportCore.Existing e : line.decision.candidates) {
            if (chosen == 0 && line.matchId == e.id) chosen = names.size();
            String memo = userMemo(e.memo, line.decision.row);
            names.add(twoLines(tr("Entry already in YNAB", "Wpis, który już jest w YNAB"), entryLabel(e, line) + (memo.isEmpty() ? "" : " · " + memo), false));
            actions.add(() -> {
                point(line, e.id, null, null, null);
                reopen.run();
            });
        }
        for (final BankImportCore.Existing e : line.mistakes) {
            if (line.decision.existing(e.id) != null) continue;
            if (chosen == 0 && line.moveFrom == e) chosen = names.size();
            if (e.accountId > 0) {
                names.add(twoLines(tr("Entry on the account “", "Wpis na koncie „") + e.accountName + tr("”: move it here", "”: przenieś tutaj"),
                    entryLabel(e, line) + (e.amount == line.decision.amount ? "" : tr(" · saves the bank amount", " · zapisze kwotę z banku")), false));
                actions.add(() -> {
                    point(line, 0, null, null, e);
                    if (e.payee != null && !e.payee.trim().isEmpty()) line.payee = e.payee.trim();
                    if (e.categoryId > 0) line.categoryId = e.categoryId;
                    line.selected = line.canSelect();
                    reopen.run();
                });
            } else {
                names.add(twoLines(tr("Entry already in YNAB, correct its amount", "Wpis, który już jest w YNAB, popraw kwotę"), entryLabel(e, line), false));
                actions.add(() -> {
                    line.decision.candidates.add(e);
                    point(line, e.id, null, null, null);
                    line.fixFrom = e.amount;
                    line.fixId = e.id;
                    line.selected = line.canSelect();
                    reopen.run();
                });
            }
        }
        PlusUi.airy(new PlusTheme.Plain(this).setTitle(tr("Save as", "Zapisz jako"))
            .setSingleChoiceItems(names.toArray(new CharSequence[0]), chosen, (d, which) -> {
                d.dismiss();
                actions.get(which).run();
            }).setNegativeButton(tr("Cancel", "Anuluj"), (d, w) -> showReviewDetails(line, store))
            .setOnCancelListener(d -> showReviewDetails(line, store)).show());
    }

    /** Exactly one of these says what the line becomes; all empty = a new entry. */
    private static void point(Line line, long matchId, BankImportCore.Scheduled schedule, BankImportStore.Account transfer, BankImportCore.Existing moveFrom) {
        line.matchId = matchId;
        line.schedule = schedule;
        line.transferAccount = transfer;
        line.moveFrom = moveFrom;
    }

    private static String entryLabel(BankImportCore.Existing e, Line line) {
        String payee = e.payee == null || e.payee.trim().isEmpty() ? tr("no payee", "bez płatnika") : e.payee.trim();
        return payee + " · " + PlusUi.day(e.date) + " · " + money(e.amount, line);
    }

    /** Date, amount, name, category and status: the bank's column next to the YNAB column; differences highlighted. */
    private LinearLayout comparison(Line line, BankImportStore store, boolean withStatus) {
        BankRow row = line.decision.row;
        int scale = line.decision.scale;
        BankImportCore.Existing e = line.decision.existing(line.matchId);
        String bankName = row.payee == null ? "" : row.payee.trim();
        // A name read from the description would only repeat it below.
        String memo = row.memo == null || row.payeeFromDescription ? "" : row.memo.trim();
        if (memo.length() > 60) memo = memo.substring(0, 60) + "…";
        CharSequence bankCell = bankName.isEmpty()
            ? twoLines(tr("no name", "brak nazwy"), (row.typeLabel == null || row.typeLabel.isEmpty() ? "" : row.typeLabel) + (memo.isEmpty() ? "" : "\n" + memo), true)
            : twoLines(bankName, memo, false);
        String origin = line.payeeFromNotification ? tr("notification: ", "z powiad.: ") + line.source
            : line.payeeFromRule ? tr("rule: ", "reguła: ") + line.source : "";
        String yDate, yAmount, yName, yCategory, yStatus;
        String yMemo = "";
        long yUnits;
        boolean clears = false;
        boolean deletedShown = e == null && line.asksAboutDeleted();
        if (deletedShown) e = line.deletedEntry;
        if (e != null) {
            yDate = e.date;
            yUnits = e.amount;
            yName = e.payee == null || e.payee.trim().isEmpty() ? tr("no payee", "bez płatnika") : e.payee.trim();
            yCategory = e.split ? tr("Split", "Podział") : e.categoryId > 0 ? store.categoryName(e.categoryId) : "—";
            yStatus = deletedShown ? tr("deleted", "usunięty") : e.cleared == 2 ? tr("reconciled", "uzgodniony") : e.cleared == 1 ? tr("cleared", "rozliczony") : tr("uncleared", "nierozliczony");
            clears = deletedShown || e.cleared == 0 && !row.pending;
            origin = "";
            yMemo = userMemo(e.memo, row);
        } else if (line.schedule != null) {
            yDate = line.schedule.date;
            yUnits = line.schedule.amount;
            yName = line.schedule.payee == null ? "—" : line.schedule.payee;
            yCategory = "—";
            yStatus = tr("schedule", "zlecenie");
            yMemo = userMemo(line.schedule.memo, row);
        } else {
            yDate = row.writeDate();
            yUnits = line.decision.amount;
            yName = line.transferAccount != null ? tr("Transfer: ", "Transfer: ") + line.transferAccount.name
                : line.payee.trim().isEmpty() ? tr("no payee", "bez płatnika") : line.payee;
            yCategory = line.categoryId > 0 ? store.categoryName(line.categoryId) : line.onBudget ? tr("no category", "brak kategorii") : tr("off budget", "poza budżetem");
            yStatus = tr("new entry", "nowy wpis");
        }
        String currency = row.currency;
        yAmount = PlusUi.money(java.math.BigDecimal.valueOf(yUnits, scale).toPlainString(), yUnits > 0, currency);
        // Rows of fixed proportions (label, then bank and YNAB at half each): in a TableLayout a long unbreakable bank
        // code ("MOBILE-PAYMENT-POS-NO-CARD-TX-CODE") took the whole width and squeezed the YNAB column to nothing.
        LinearLayout table = new LinearLayout(this);
        table.setOrientation(LinearLayout.VERTICAL);
        table.setPadding(0, dp(8), 0, dp(4));
        table.addView(tableRow("", tr("Bank", "Bank"), tr("YNAB", "YNAB"), false, true));
        table.addView(tableRow(tr("Date", "Data"), PlusUi.day(row.date), PlusUi.day(yDate), !yDate.equals(row.date), false));
        table.addView(tableRow(tr("Amount", "Kwota"), PlusUi.money(row.amount, line.decision.amount > 0, currency), yAmount, yUnits != line.decision.amount, false));
        boolean sameName = PayeeRules.normalize(bankName).equals(PayeeRules.normalize(yName));
        table.addView(tableRow(tr("Name", "Nazwa"), bankCell, twoLines(yName, origin, false), !bankName.isEmpty() && !sameName, false));
        table.addView(tableRow(tr("Category", "Kategoria"), "—", yCategory, false, false));
        // The user's own note on the YNAB entry (asked 14.12): it tells which purchase this was. Markers and the bank's
        // own text are left out, and the row is not shown when nothing is left.
        if (!yMemo.isEmpty()) table.addView(tableRow(tr("Memo", "Notatka"), "—", yMemo, false, false));
        String bankStatus = row.pending ? tr("pending", "oczekująca") : row.reverted ? tr("cancelled", "anulowana") : tr("booked", "zaksięgowana");
        if (withStatus) table.addView(tableRow(tr("Status", "Status"), bankStatus, yStatus, clears, false));
        return table;
    }

    /**
     * The part of a YNAB memo the user typed: without the bank, notification and schedule-end markers, and empty when
     * what is left is only the bank's own text for this transaction (saved there by an earlier import).
     */
    static String userMemo(String memo, BankRow row) {
        String m = BankImportCore.withoutMarkers(ScheduleEnd.strip(memo == null ? "" : memo));
        m = m.replaceAll("\\[(?:alert|iko):[^\\]]*\\]", "").replaceAll("\\s+", " ").trim();
        String bank = row == null || row.memo == null ? "" : row.memo.replaceAll("\\s+", " ").trim();
        if (!bank.isEmpty() && (m.equals(bank) || m.startsWith(bank.length() > 20 ? bank.substring(0, 20) : bank) && m.endsWith("…"))) return "";
        return m.length() > 120 ? m.substring(0, 120) + "…" : m;
    }

    private LinearLayout tableRow(String label, CharSequence bank, CharSequence ynab, boolean differs, boolean header) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setPadding(0, dp(5), 0, dp(5));
        TextView k = new TextView(this);
        k.setText(label);
        k.setTextSize(12);
        k.setTextColor(secondaryColor());
        k.setPadding(0, 0, dp(6), 0);
        r.addView(k, new LinearLayout.LayoutParams(dp(64), LinearLayout.LayoutParams.WRAP_CONTENT));
        for (CharSequence value : new CharSequence[]{bank, ynab}) {
            TextView v = new TextView(this);
            v.setText(value);
            v.setTextSize(header ? 12 : 14);
            if (header) v.setTextColor(secondaryColor());
            v.setPadding(dp(3), 0, dp(3), 0);
            if (differs) v.setBackgroundColor(0x40FFB300);
            v.setTextIsSelectable(!header);
            r.addView(v, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        }
        return r;
    }

    /** First line normal, the rest smaller and grey (or everything grey when the main text is only a placeholder). */
    private CharSequence twoLines(String main, String sub, boolean mainGrey) {
        android.text.SpannableStringBuilder out = new android.text.SpannableStringBuilder(main);
        if (mainGrey) out.setSpan(new android.text.style.ForegroundColorSpan(secondaryColor()), 0, out.length(), 0);
        if (sub != null && !sub.trim().isEmpty()) {
            int start = out.length();
            out.append("\n").append(sub.trim());
            out.setSpan(new android.text.style.ForegroundColorSpan(secondaryColor()), start, out.length(), 0);
            out.setSpan(new android.text.style.RelativeSizeSpan(0.85f), start, out.length(), 0);
        }
        return out;
    }

    private int secondaryColor() {
        android.content.res.TypedArray a = obtainStyledAttributes(new int[]{android.R.attr.textColorSecondary});
        int color = a.getColor(0, 0xFF9A9A9A);
        a.recycle();
        return color;
    }

    private TextView badge(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(13);
        t.setTextColor(PlusUi.good(this));
        t.setPadding(0, dp(6), 0, 0);
        return t;
    }

    private TextView box(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(14);
        t.setPadding(dp(10), dp(8), dp(10), dp(8));
        t.setBackgroundColor(0x206FC3B8);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        t.setLayoutParams(lp);
        return t;
    }

    /** What saving does, in one or two sentences (the long variants stay for rarer cases). */
    private String whatHappens(Line line, BankImportStore store) {
        BankImportCore.Existing e = line.decision.existing(line.matchId);
        if (e == null || line.fix() != null || line.schedule != null || line.moveFrom != null || line.transferAccount != null
            || line.decision.updatesHold(line.matchId) || line.decision.action == BankImportCore.Action.ALREADY
            || line.decision.action == BankImportCore.Action.STALE) return changeLabel(line, store);
        boolean clears = e.cleared == 0 && !line.decision.row.pending;
        return (clears ? tr("Saving marks the entry cleared. ", "Zapis oznaczy wpis jako rozliczony. ") : tr("Saving links the entry. ", "Zapis połączy operację z wpisem. "))
            + tr("Amount, payee, category and date stay.", "Kwota, płatnik, kategoria i data zostają.");
    }

    /** A bank name worth remembering for the YNAB payee of the matched entry. */
    static final class Learn {
        final String bank, pattern, payee;

        Learn(String bank, String pattern, String payee) {
            this.bank = bank;
            this.pattern = pattern;
            this.payee = payee;
        }
    }

    /**
     * After a match the bank's own name can be remembered for the payee the person gave the entry (from a notification
     * or by hand), so a later payment without a notification gets the same payee. Not offered for a name the bank did
     * not give (type label, BLIK reference numbers), for transfers, for a name that is already the payee, or when a rule
     * already covers the name.
     */
    static Learn learnable(Line line, List<PayeeRules.Rule> rules) {
        BankImportCore.Existing e = line.decision.existing(line.matchId);
        if (e == null || e.transfer || e.payee == null || e.payee.trim().isEmpty() || e.payee.trim().startsWith("Transfer :")) return null;
        BankRow row = line.decision.row;
        // Only the counterparty's own name: without it the bank text is a type code ("TRANSPORT-TICKET-PAYMENT",
        // "BLIK-CONTACTLESS-PAYMENT") or a reference number, the same for every shop.
        if (row.genericPayee || row.payee == null) return null;
        String bank = row.payee.trim();
        if (bank.isEmpty() || bank.equals(row.typeLabel) || !bank.matches("(?s).*\\p{L}.*\\p{L}.*\\p{L}.*")) return null;
        if (PayeeRules.normalize(bank).equals(PayeeRules.normalize(e.payee))) return null;
        if (PayeeRules.find(bank, rules) != null) return null;
        String pattern = PayeeRules.suggest(bank);
        if (RuleDialog.problem(bank, pattern, e.payee.trim()) != null) return null;
        return new Learn(bank, pattern, e.payee.trim());
    }

    private CheckBox learnBox(Learn learn) {
        CheckBox box = new CheckBox(this);
        box.setChecked(true);
        box.setText(tr("Always replace “", "Zawsze zamieniaj „") + learn.pattern + tr("” with ", "” na ") + learn.payee);
        return box;
    }

    private void rememberAll(List<Learn> chosen, BankImportStore store) {
        if (chosen.isEmpty()) return;
        List<PayeeRules.Rule> local = RuleDialog.load(this);
        for (Learn l : chosen) local = PayeeRules.put(local, l.pattern, l.payee);
        if (!RuleDialog.save(this, local)) {
            toast(tr("Could not save the rule.", "Nie udało się zapisać reguły."));
            return;
        }
        for (Learn l : chosen) applyRuleToReview(new PayeeRules.Rule(l.pattern, l.payee), store);
        toast(tr("Remembered: ", "Zapamiętano: ") + chosen.size());
    }

    /** One short line per transaction in the save preview. */
    private String shortChange(Line l, BankImportStore store) {
        BankImportCore.Action a = l.decision.action;
        String warn = changeLabel(l, store).contains("⚠") ? " ⚠" : "";
        if (l.transferAccount != null) return tr("transfer ", "transfer ") + (l.decision.amount < 0 ? "→ " : "← ") + l.transferAccount.name + warn;
        if (a == BankImportCore.Action.STALE) return tr("DELETES the entry", "USUNIE wpis");
        if (l.decision.updatesHold(l.matchId)) return tr("settles the hold", "rozliczy blokadę");
        if (l.schedule != null) return tr("enters the schedule", "wprowadzi zlecenie");
        if (l.moveFrom != null) return tr("moves from “", "przeniesie z „") + l.moveFrom.accountName + "”";
        if (l.groupAccepted) return tr("one entry for ", "jeden wpis na ") + l.group.size() + tr(" transactions", " operacje");
        if (l.matchId > 0) {
            BankImportCore.Existing e = l.decision.existing(l.matchId);
            if (l.fix() != null) return tr("fixes the amount from ", "poprawi kwotę z ") + money(l.fix(), l) + warn;
            return e != null && e.cleared == 0 && !l.decision.row.pending ? tr("marks cleared", "oznaczy jako rozliczony") : tr("links to the entry", "połączy z wpisem");
        }
        return (l.decision.row.pending ? tr("new, pending", "nowy, oczekujący") : tr("new entry", "nowy wpis")) + " · "
            + (l.categoryId > 0 ? store.categoryName(l.categoryId) : l.onBudget ? tr("no category", "brak kategorii") : tr("off budget", "poza budżetem"));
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
        else if (l.decision.updatesHold(l.matchId)) {
            BankImportCore.Existing held = l.decision.existing(l.matchId);
            status = tr("Will settle the hold · set the amount ", "Rozliczy blokadę · ustawi kwotę ") + bankAmount(l.decision.row) + tr(" (the date stays)", " (data bez zmian)")
                + (held != null && held.cleared == 2 && held.amount != l.decision.amount ? tr(" · this entry is already reconciled", " · ten wpis jest już uzgodniony") : "");
        }
        else if (a == BankImportCore.Action.STALE) status = tr("gone from the bank (hold released?) — select to DELETE the entry", "zniknęła z banku (blokada zwolniona?) — zaznacz, aby USUNĄĆ wpis");
        else if (l.schedule != null) status = tr("Will enter the occurrence of ", "Wprowadzi termin z ") + PlusUi.day(l.schedule.date)
            + (l.schedule.transfer ? tr(" · creates both transfer entries", " · utworzy oba wpisy transferu") : tr(" · creates the entry", " · utworzy wpis"))
            + ("Once".equals(l.schedule.frequency) ? tr(" · ends the one-time schedule", " · zakończy jednorazowe zlecenie") : tr(" · moves the schedule to the next date", " · przesunie zlecenie na kolejny termin"))
            + (l.schedule.amount == l.decision.amount ? "" : tr(" · bank amount instead of ", " · kwota z banku zamiast ") + money(l.schedule.amount, l))
            + (l.decision.row.pending ? tr(" (pending)", " (oczekująca)") : "");
        else if (l.moveFrom != null) status = tr("Will add an entry here with the payee and category from “", "Doda wpis tutaj z płatnikiem i kategorią z „") + l.moveFrom.accountName + tr("” and delete that entry (", "” i usunie tamten wpis (")
            + money(l.moveFrom.amount, l) + " · " + PlusUi.day(l.moveFrom.date) + ").";
        else if (l.groupAccepted) {
            BankImportCore.Existing e = l.groupEntry;
            status = tr("Together with ", "Razem z ") + PlusLang.count(l.group.size() - 1, "other transaction", "other transactions", "inną operacją", "innymi operacjami", "innymi operacjami") + tr(" this is the YNAB entry ", " to wpis YNAB ")
                + PlusUi.day(e.date) + " · " + money(e.amount, l) + (e.payee == null ? "" : " · " + e.payee)
                + tr(". Saved together: the entry keeps its amount, payee, category and date and is marked cleared.",
                ". Zapis razem: wpis zachowa kwotę, płatnika, kategorię i datę, zostanie oznaczony jako rozliczony.");
        }
        else if (l.asksAboutGroup()) {
            BankImportCore.Existing e = l.groupEntry;
            StringBuilder parts = new StringBuilder();
            for (Line m : l.group) parts.append(parts.length() == 0 ? "" : " + ").append(money(m.decision.amount, l));
            status = tr("In YNAB there is one entry ", "W YNAB jest jeden wpis ") + PlusUi.day(e.date) + " · " + money(e.amount, l)
                + (e.payee == null ? "" : " · " + e.payee) + tr(", and the bank has ", ", a bank ma ") + l.group.size()
                + tr(" transactions: ", " operacje: ") + parts + tr(". Choose how to save them.", ". Wybierz, jak je zapisać.");
        }
        else if (l.matchId > 0) {
            BankImportCore.Existing e = l.decision.existing(l.matchId);
            status = l.fix() != null
                ? tr("Will match this entry and change its amount from ", "Połączy operację z tym wpisem i poprawi kwotę z ") + money(l.fix(), l) + tr(" to ", " na ")
                    + money(l.decision.amount, l) + tr(". Payee, category and the number of entries stay.", ". Zachowa płatnika, kategorię i liczbę wpisów.")
                : tr("Will match this entry. Amount, payee, category and the number of entries stay.", "Połączy operację z tym wpisem. Zachowa kwotę, płatnika, kategorię i liczbę wpisów.");
            BankImportCore.Existing adjustment = null;
            for (AccountCheck c : checks) if (c.accountId == l.accountId) adjustment = c.lastAdjustment;
            if (l.fix() != null && e != null && adjustment != null && e.date.compareTo(adjustment.date) <= 0) {
                status += tr("\n⚠ The entry is older than the balance adjustment of ", "\n⚠ Wpis jest sprzed wyrównania salda z ") + dayMonth(adjustment.date) + " (" + money(adjustment.amount, l)
                    + tr("). If the adjustment already covered this typo, the balance will change by the difference after saving.", "). Jeśli wyrównanie objęło już tę literówkę, po zapisie saldo zmieni się o różnicę.");
            }
            if (!l.decision.row.pending) {
                if (e != null) status += tr("\nKeeps the date ", "\nZachowa datę ") + PlusUi.day(e.date) + ".";
                if (e != null && e.cleared == 0) status += tr("\nMarks the entry cleared.", "\nOznaczy wpis jako rozliczony.");
            }
        }
        else if (l.asksAboutDeleted()) status = tr("This bank transaction was imported before and its entry was deleted in YNAB. If it was a mistake, add it again; if it was a duplicate, keep it deleted.",
            "Ta operacja była już zaimportowana, a jej wpis usunięto w YNAB. Jeśli to pomyłka, dodaj ją ponownie; jeśli to był duplikat, zostaw usunięty.");
        else if (l.needsChoice()) status = (l.decision.reason.isEmpty() ? tr("Choose a match", "Wybierz dopasowanie") : l.decision.reason)
            + (l.decision.schedules.isEmpty() ? "" : tr(" · available schedules: ", " · dostępne zlecenia: ") + l.decision.schedules.size());
        else if (l.missingDetails()) {
            if (l.payee.trim().isEmpty()) status = tr("Choose a payee or a transfer", "Wybierz płatnika lub transfer");
            else status = tr("Choose a category or a transfer", "Wybierz kategorię lub transfer");
        }
        else status = (l.decision.row.pending ? tr("pending · new, uncleared · ", "oczekująca · nowa, nierozliczona · ") : tr("Will add a cleared entry · ", "Doda wpis rozliczony · "))
            + (l.categoryId > 0 ? store.categoryName(l.categoryId) : (l.onBudget ? tr("No category", "Brak kategorii") : tr("off budget", "poza budżetem")))
            + (l.payee.trim().isEmpty() ? tr(" · No payee", " · Brak płatnika") : "");
        return status;
    }

    /** "new: 1 · to clear: 1": what the save button covers, also the lines another tab shows. */
    private static String saveSummary(List<Line> lines) {
        int added = 0, transfers = 0, schedules = 0, moved = 0, matched = 0, removed = 0;
        for (Line line : lines) {
            if (line.decision.action == BankImportCore.Action.STALE) removed++;
            else if (line.transferAccount != null) transfers++;
            else if (line.schedule != null) schedules++;
            else if (line.matchId > 0 || line.groupAccepted) matched++;
            else if (line.moveFrom != null) moved++;
            else added++;
        }
        StringBuilder out = new StringBuilder();
        String[] names = {tr("new: ", "nowe: "), tr("transfers: ", "transfery: "), tr("schedules: ", "zlecenia: "), tr("moved: ", "przeniesione: "),
            tr("to clear: ", "do rozliczenia: "), tr("to delete: ", "do usunięcia: ")};
        int[] counts = {added, transfers, schedules, moved, matched, removed};
        for (int i = 0; i < counts.length; i++) {
            if (counts[i] > 0) out.append(out.length() == 0 ? "" : " · ").append(names[i]).append(counts[i]);
        }
        return out.toString();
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
        save.setText(PlusUi.twoLines(marked == 0 ? tr("Save all ready (", "Zapisz wszystkie gotowe\u00a0(") + ready + ")"
            : tr("Save selected (", "Zapisz zaznaczone (") + (marked == selected ? "" + selected : selected + tr(" of ", " z ") + marked) + ")",
            saveSummary(savable(marked > 0))));
        save.setEnabled(!busy && (marked == 0 ? ready > 0 : selected > 0) && store.writable());
        save.setAlpha(save.isEnabled() ? 1f : 0.45f);
        hiddenSelected.setText(hidden + tr(" of the selected outside the filter · Show selected", " z zaznaczonych poza filtrem · Pokaż zaznaczone"));
        hiddenSelected.setVisibility(hidden == 0 ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onBackPressed() {
        // A review that waits for a sync to be drawn is still a review: its choices are not lost without a question.
        if (reviewVisible || waitsForBudget() && !review.isEmpty()) {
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
        String header = PlusUi.day(row.date) + " · " + bankAmount(line.decision.row) + " · " + line.budgetAccount;
        String bank = derivedPayee(row);
        BankImportCore.Existing entry = line.decision.existing(line.matchId);
        if (entry != null) {
            return header + tr("\nYNAB: ", "\nYNAB: ") + (entry.payee == null ? "" : entry.payee) + " · " + PlusUi.day(entry.date)
                + (bank.isEmpty() ? "" : tr("\nBank: ", "\nBank: ") + bank);
        }
        if (line.schedule != null) {
            return header + tr("\nYNAB schedule: ", "\nZlecenie YNAB: ") + scheduleLabel(line.schedule, line) + (bank.isEmpty() ? "" : tr("\nBank: ", "\nBank: ") + bank);
        }
        String source = line.payeeFromRule ? tr(" (rule: ", " (reguła: ") + line.source + ")" : line.payeeFromNotification ? tr(" (from a notification)", " (z powiadomienia)") : "";
        return header + "\n" + line.payee + source + (bank.isEmpty() || bank.equals(line.payee) ? "" : tr("\nBank: ", "\nBank: ") + bank);
    }

    /** Money from a name the budget did not know counts as income; with the payee known now it may be a refund. */
    private static boolean takenForIncome(Line line, BankImportStore store) {
        return line.decision.amount > 0 && line.categoryId > 0 && line.categoryId == store.incomeCategory();
    }

    /** A new rule renames the other lines in this review that still carry their original bank name. */
    private void applyRuleToReview(PayeeRules.Rule rule, BankImportStore store) {
        List<PayeeRules.Rule> one = java.util.Collections.singletonList(rule);
        for (Line other : review) {
            if (!other.payee.equals(other.source) || PayeeRules.find(other.source, one) == null) continue;
            other.payee = rule.payee;
            other.payeeFromRule = true;
            boolean plainNew = other.decision.action == BankImportCore.Action.NEW && other.matchId == 0 && other.schedule == null;
            if (plainNew && (other.categoryId <= 0 || takenForIncome(other, store)) && store.onBudget(other.accountId)) {
                other.categoryId = store.suggestCategory(other.payee, other.decision.amount, other.decision.row.date);
                if (!other.canSelect()) other.selected = false;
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
        pickCategory(store, title, 0, chosen);
    }

    /** All categories with a search field; {@code suggested} > 0 is offered first with a star (as before for this payee). */
    private void pickCategory(BankImportStore store, String title, long suggested, CategoryChoice chosen) {
        final List<BankImportStore.Category> all = new ArrayList<>();
        final List<String> names = new ArrayList<>();
        if (suggested > 0) {
            BankImportStore.Category star = new BankImportStore.Category();
            star.id = suggested;
            all.add(star);
            names.add("★ " + store.categoryName(suggested) + tr(" (as before for this payee)", " (jak poprzednio dla tego płatnika)"));
        }
        for (BankImportStore.Category k : store.categories()) {
            all.add(k);
            names.add(k.group + ": " + k.name);
        }
        final List<BankImportStore.Category> shown = new ArrayList<>(all);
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
        box.addView(list, PlusUi.shrinking(dp(360)));
        final AlertDialog dialog = new PlusTheme.Plain(this).setTitle(title).setView(box).setNegativeButton(tr("Cancel", "Anuluj"), null).create();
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

    /** "Add it again": a new entry with the deleted one's payee and category, saved like any other new line. */
    private void addDeletedAgain(Line l) {
        BankImportCore.Existing gone = l.deletedEntry;
        l.restoreDeleted = true;
        // The deleted entry was a transfer ("Transfer : <account>"): add the transfer again, not a payee of
        // that name waiting for a category (the user's Revolut top-up could not be saved, 2026-12-11).
        String transferTo = PayeeRules.transferAccount(gone.payee);
        BankImportStore.Account peer = null;
        if (transferTo != null) {
            try {
                peer = BankImportStore.open(this).accountNamed(transferTo);
            } catch (Exception closed) {
                peer = null;
            }
        }
        if (peer != null && peer.id != l.accountId) {
            l.transferAccount = peer;
            l.confirmedNew = true;
            l.categoryId = 0;
        } else {
            if (gone.payee != null && !gone.payee.trim().isEmpty() && transferTo == null) l.payee = gone.payee.trim();
            if (gone.categoryId > 0 && l.categoryId <= 0) l.categoryId = gone.categoryId;
        }
        l.selected = l.canSelect();
        render();
    }

    /** Undo "Keep deleted": the line becomes the "add again" question's yes. */
    private void undoKeepDeleted(Line l) {
        BankImportCore.Existing gone = l.keptDeletedEntry;
        EnableBankingStore.setDeferred(this, keptDeletedKey(l.lastKey), l.decision.marker, false);
        l.keptDeletedEntry = null;
        l.deletedEntry = gone;
        l.decision.action = BankImportCore.Action.NEW;
        l.decision.candidates.clear();
        l.matchId = 0;
        addDeletedAgain(l);
    }

    /** "Keep it deleted": remembered per bank account, so the same bank line does not ask again. */
    private void keepDeleted(Line l) {
        BankImportCore.Existing gone = l.deletedEntry;
        EnableBankingStore.setDeferred(this, keptDeletedKey(l.lastKey), l.decision.marker, true);
        l.decision.action = BankImportCore.Action.ALREADY;
        l.decision.candidates.add(gone);
        l.matchId = gone.id;
        l.keptDeletedEntry = gone;
        l.deletedEntry = null;
        l.selected = false;
        render();
    }

    /** "Label   value" line of the complete-the-transaction window. */
    private LinearLayout infoRow(String label, CharSequence value) {
        LinearLayout r = new LinearLayout(this);
        r.setPadding(0, dp(4), 0, dp(4));
        TextView k = new TextView(this);
        k.setText(label);
        k.setTextSize(13);
        k.setTextColor(secondaryColor());
        r.addView(k, new LinearLayout.LayoutParams(dp(84), LinearLayout.LayoutParams.WRAP_CONTENT));
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(14);
        v.setTextIsSelectable(true);
        r.addView(v, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        return r;
    }

    /** One YNAB entry typed as the sum of several bank lines: match them together, or keep them separate. */
    private void editGroup(final Line l, final BankImportStore store) {
        BankImportCore.Existing e = l.groupEntry;
        StringBuilder text = new StringBuilder(tr("In YNAB: ", "W YNAB: ")).append(PlusUi.day(e.date)).append(" · ").append(money(e.amount, l))
            .append(e.payee == null || e.payee.isEmpty() ? "" : " · " + e.payee).append(tr("\n\nAt the bank:", "\n\nW banku:"));
        long sum = 0;
        for (Line m : l.group) {
            sum += m.decision.amount;
            BankRow r = m.decision.row;
            text.append("\n• ").append(PlusUi.day(r.date)).append(" · ").append(money(m.decision.amount, l))
                .append(r.payee == null || r.payee.isEmpty() ? "" : " · " + r.payee.trim());
        }
        text.append(tr("\n= ", "\n= ")).append(money(sum, l));
        AlertDialog.Builder dialog = new PlusTheme.Plain(this).setTitle(tr("One entry for ", "Jeden wpis na ") + l.group.size() + tr(" transactions?", " operacje?"))
            .setMessage(text.toString()).setNegativeButton(tr("Cancel", "Anuluj"), null);
        if (l.groupAccepted) {
            dialog.setPositiveButton(tr("Separate transactions", "Osobne operacje"), (d, w) -> {
                dismissGroup(l);
                render();
            });
        } else {
            dialog.setPositiveButton(tr("Match together", "Połącz razem"), (d, w) -> {
                acceptGroup(l);
                render();
            });
            dialog.setNeutralButton(tr("Separate transactions", "Osobne operacje"), (d, w) -> {
                dismissGroup(l);
                render();
            });
        }
        dialog.show();
    }

    private void chooseTransfer(Line line, BankImportStore store, Runnable done) {
        List<BankImportCore.Scheduled> schedules = store.transferSchedules(line.accountId, line.decision.amount);
        List<BankImportCore.Existing> existing = store.transfers(line.accountId, line.decision.amount, line.decision.row.date);
        List<BankImportStore.Account> accounts = new ArrayList<>();
        for (BankImportStore.Account account : store.accounts()) if (account.id != line.accountId) accounts.add(account);
        List<String> groups = new ArrayList<>();
        List<Runnable> actions = new ArrayList<>();
        if (!schedules.isEmpty()) {
            groups.add(tr("Enter scheduled ones (", "Wprowadź ze zleceń stałych (") + schedules.size() + ")");
            actions.add(() -> {
                List<String> names = new ArrayList<>();
                for (BankImportCore.Scheduled item : schedules) names.add(scheduleLabel(item, line));
                choose(tr("Schedule · date and account", "Zlecenie · termin i konto"), names, i -> {
                    line.schedule = schedules.get(i);
                    line.matchId = 0;
                    line.transferAccount = null;
                    line.moveFrom = null;
                    done.run();
                });
            });
        }
        if (!existing.isEmpty()) {
            groups.add(tr("Match a register entry (", "Połącz z wpisem w rejestrze (") + existing.size() + ")");
            actions.add(() -> {
                List<String> names = new ArrayList<>();
                for (BankImportCore.Existing entry : existing) {
                    names.add(PlusUi.day(entry.date) + " · " + entry.payee + " · " + money(entry.amount, line));
                }
                choose(tr("Existing transfer · nearest dates first", "Istniejący transfer · najbliższe daty najpierw"), names, i -> {
                    BankImportCore.Existing entry = existing.get(i);
                    if (line.decision.existing(entry.id) == null) line.decision.candidates.add(entry);
                    line.schedule = null;
                    line.matchId = entry.id;
                    line.transferAccount = null;
                    line.moveFrom = null;
                    done.run();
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
                    line.transferFromRule = false;
                    line.moveFrom = null;
                    if (!offerTransferRule(line, store, done)) done.run();
                });
            });
        }
        if (groups.isEmpty()) toast(tr("No accounts, schedules or entries for this transfer.", "Brak kont, zleceń lub wpisów dla tego transferu."));
        // Only a new transfer is possible: straight to the accounts.
        else if (groups.size() == 1) actions.get(0).run();
        else choose(tr("Transfer · ", "Transfer · ") + bankAmount(line.decision.row), groups, i -> actions.get(i).run());
    }

    /** After a new transfer chosen by hand: "always a transfer for this text on this account?" False = nothing to ask. */
    private boolean offerTransferRule(Line line, BankImportStore store, Runnable done) {
        BankImportStore.Account own = null;
        for (BankImportStore.Account a : store.accounts()) if (a.id == line.accountId) own = a;
        BankRow row = line.decision.row;
        String suggested = TransferRules.suggest(row.payee, row.memo);
        if (own == null || line.transferAccount == null || suggested.isEmpty()) return false;
        // A payee rule "Transfer : <account>" already makes this line a transfer next time: no second rule.
        if (line.ruleTransfer != null && line.ruleTransfer.trim().equalsIgnoreCase(line.transferAccount.name.trim())) return false;
        List<TransferRules.Rule> rules = TransferRules.load(this);
        TransferRules.Rule existing = TransferRules.find(rules, own.guid, line.decision.amount, transferText(line));
        if (existing != null && existing.peer.equals(line.transferAccount.guid)) return false;
        final BankImportStore.Account account = own;
        final BankImportStore.Account peer = line.transferAccount;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        box.setPadding(pad, dp(8), pad, 0);
        TextView about = new TextView(this);
        String direction = line.decision.amount > 0 ? peer.name + " → " + own.name : own.name + " → " + peer.name;
        about.setText(tr("Next time a bank line on ", "Następnym razem linia z banku na koncie ") + own.name
            + tr(" containing this text becomes the transfer ", " zawierająca ten tekst będzie od razu transferem ") + direction + ".");
        box.addView(about);
        EditText pattern = new EditText(this);
        pattern.setSingleLine(true);
        pattern.setText(suggested);
        pattern.setHint(tr("Text from the bank line", "Tekst z linii z banku"));
        box.addView(pattern);
        AlertDialog window = new PlusTheme.Plain(this).setTitle(tr("Always a transfer?", "Zawsze transfer?")).setView(box)
            .setNegativeButton(tr("Only this time", "Tylko tym razem"), null)
            .setPositiveButton(tr("Always", "Zawsze"), null).setOnDismissListener(d -> done.run()).show();
        window.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String text = pattern.getText().toString().trim();
            if (!TransferRules.valid(text) || !PayeeRules.normalize(transferText(line)).contains(PayeeRules.normalize(text))) {
                pattern.setError(tr("The text must be part of this bank line (at least 3 characters).", "Tekst musi być częścią tej linii z banku (co najmniej 3 znaki)."));
                return;
            }
            List<TransferRules.Rule> updated = TransferRules.put(TransferRules.load(this),
                new TransferRules.Rule(account.guid, text, peer.guid, line.decision.amount > 0 ? 1 : -1));
            if (!TransferRules.save(this, updated)) {
                toast(tr("Could not save the rule.", "Nie udało się zapisać reguły."));
                return;
            }
            line.transferFromRule = true;
            for (Line other : review) {
                if (other != line && other.accountId == line.accountId && other.transferAccount == null) {
                    // Keep the tick as it was: a tick set here would switch "Save all ready" to "Save selected (1)"
                    // and leave out the lines the user has just completed by hand.
                    boolean ticked = other.selected;
                    List<Line> one = new ArrayList<>();
                    one.add(other);
                    transferLines(one, updated, store);
                    other.selected = ticked && other.canSelect();
                }
            }
            window.dismiss();
        });
        return true;
    }

    private interface ItemChoice { void select(int index); }

    private void choose(String title, List<String> names, ItemChoice action) {
        PlusUi.airy(new PlusTheme.Plain(this).setTitle(title).setItems(names.toArray(new String[0]), (d,i) -> action.select(i))
            .setNegativeButton(tr("Cancel", "Anuluj"), null).show());
    }

    /** Ticked lines; with nothing ticked, every line that needs no decision (a removal of a hold always needs a tick). */
    private List<Line> savable(boolean ticked) {
        List<Line> out = new ArrayList<>();
        for (Line line : review) {
            if (!line.canSelect()) continue;
            if (ticked ? line.selected : line.decision.action != BankImportCore.Action.STALE) out.add(line);
        }
        return withGroups(out);
    }

    private void previewSave(BankImportStore store) {
        // Any tick switches to "save ticked": an unfinished tick must never fall back to saving everything.
        boolean marked = false;
        for (Line line : review) if (line.selected && line.canMark()) marked = true;
        final List<Line> chosen = new ArrayList<>(savable(marked));
        if (chosen.isEmpty()) return;
        // A short list (name, amount, date, what happens) instead of a paragraph per transaction; details stay on the cards.
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(8), dp(20), dp(8));
        java.util.Set<String> kinds = new java.util.LinkedHashSet<>();
        java.util.Set<String> accounts = new java.util.LinkedHashSet<>();
        for (Line line : chosen) {
            kinds.add(shortChange(line, store));
            accounts.add(line.budgetAccount);
        }
        if (kinds.size() == 1) content.addView(badge("✓ " + chosen.size() + " × " + kinds.iterator().next()));
        if (accounts.size() == 1) {
            TextView account = new TextView(this);
            account.setText(accounts.iterator().next());
            account.setTextColor(secondaryColor());
            content.addView(account);
        }
        TableLayout table = new TableLayout(this);
        table.setColumnStretchable(0, true);
        table.setColumnShrinkable(0, true);
        table.setPadding(0, dp(6), 0, dp(6));
        List<PayeeRules.Rule> rules = RuleDialog.load(this);
        final List<Learn> learn = new ArrayList<>();
        java.util.Set<String> learnKeys = new java.util.HashSet<>();
        for (Line line : chosen) {
            String name = reviewName(line);
            // The other party's own name only: a type code ("CARD-PAYMENT") or a reference number says nothing here.
            BankRow bankRow = line.decision.row;
            String bank = bankRow.genericPayee || bankRow.payee == null || bankRow.payee.trim().equals(bankRow.typeLabel) ? "" : bankRow.payee.trim();
            String sub = (kinds.size() == 1 ? "" : shortChange(line, store))
                + (bank.isEmpty() || PayeeRules.normalize(bank).equals(PayeeRules.normalize(name)) ? "" : (kinds.size() == 1 ? "" : "\n") + tr("bank: ", "bank: ") + bank)
                + (accounts.size() == 1 ? "" : "\n" + line.budgetAccount);
            TableRow r = new TableRow(this);
            r.setPadding(0, dp(5), 0, dp(5));
            TextView n = new TextView(this);
            n.setText(twoLines(name, sub, false));
            n.setTextSize(14);
            r.addView(n);
            TextView amount = new TextView(this);
            amount.setText(bankAmount(line.decision.row));
            amount.setTextSize(14);
            amount.setGravity(android.view.Gravity.END);
            amount.setPadding(dp(8), 0, 0, 0);
            r.addView(amount);
            TextView date = new TextView(this);
            date.setText(dayMonth(line.decision.row.date));
            date.setTextSize(12);
            date.setTextColor(secondaryColor());
            date.setGravity(android.view.Gravity.END);
            date.setPadding(dp(8), 0, 0, 0);
            r.addView(date);
            table.addView(r);
            Learn candidate = learnable(line, rules);
            if (candidate != null && learnKeys.add(PayeeRules.normalize(candidate.pattern))) learn.add(candidate);
        }
        content.addView(table);
        if (kinds.size() == 1 && kinds.iterator().next().equals(tr("marks cleared", "oznaczy jako rozliczony"))) {
            content.addView(box(tr("Amount, payee, category and date stay.", "Kwota, płatnik, kategoria i data zostają.")));
        }
        final List<CheckBox> boxes = new ArrayList<>();
        if (!learn.isEmpty()) {
            TextView ask = new TextView(this);
            ask.setText(learn.size() == 1 ? tr("Remember the bank name?", "Zapamiętać nazwę z banku?")
                : tr("Remember ", "Zapamiętać ") + PlusLang.count(learn.size(), "bank name", "bank names", "nazwę", "nazwy", "nazw") + tr("?", " z banku?"));
            ask.setTextSize(15);
            ask.setPadding(0, dp(12), 0, 0);
            content.addView(ask);
            for (Learn l : learn) {
                CheckBox box = learnBox(l);
                boxes.add(box);
                content.addView(box);
            }
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        new PlusTheme.Plain(this).setTitle(tr("Save ", "Zapisać ") + chosen.size() + tr(" in “", " w „") + store.budgetName() + "”?")
            .setView(scroll).setNegativeButton(tr("Back", "Wróć"), null)
            .setPositiveButton(tr("Save (", "Zapisz (") + chosen.size() + ")", (dialog, button) -> {
                List<Learn> keep = new ArrayList<>();
                for (int i = 0; i < boxes.size(); i++) if (boxes.get(i).isChecked()) keep.add(learn.get(i));
                rememberAll(keep, store);
                saveReview(chosen);
            }).show();
    }

    /** A new entry or a new transfer, also one still without a payee or category: the form asks for them. */
    private boolean canOpenForm(Line line, BankImportStore store) {
        BankImportCore.Action action = line.decision.action;
        return store.writable() && !line.deferred && !line.needsChoice() && line.matchId == 0 && line.schedule == null && line.moveFrom == null
            && !line.groupAccepted && line.decision.marker != null && !line.decision.marker.isEmpty()
            && action != BankImportCore.Action.STALE && action != BankImportCore.Action.UPDATE
            && action != BankImportCore.Action.ALREADY && action != BankImportCore.Action.UNSUPPORTED;
    }

    private void saveReview(List<Line> picked) {
        // A group (one YNAB entry for several bank lines) is saved whole, also from "Save only this one".
        final List<Line> chosen = withGroups(picked);
        work(tr("Saving in the budget…", "Zapisywanie w budżecie…"), () -> {
            BankImportStore store = BankImportStore.open(this);
            if (!store.key.equals(reviewBudget)) throw new EnableBankingCore.BankException(tr("Another budget is open than in the review. Download again.", "Otwarty jest inny budżet niż w przeglądzie. Pobierz ponownie."));
            BankImportStore.Result result = store.save(writes(chosen));
            List<Line> committed = new ArrayList<>();
            for (Line line : chosen) if (result.saved.contains(line.decision)) committed.add(line);
            settle(store, committed);
            return describe(result, tr("Saved in the budget “", "Zapisano w budżecie „") + store.budgetName() + "”");
        });
    }

    /** After lines were written, here or by the form: they leave the review; the counters and the next download follow. */
    private void settle(BankImportStore store, List<Line> committed) {
        NotificationEntry.closeImported(this, store);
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
    }

    static final int REQUEST_FORM = 722, REQUEST_NEW_ENTRY = 723;
    /** The line whose form or entry is open. */
    private Line inForm;

    private boolean budgetReady() {
        if (isFinishing() || isDestroyed() || busy) return false;
        if (ReportsActivity.originalBudgetOpen()) return true;
        toast(tr("Open the budget in the app first, then open the transaction again.", "Najpierw otwórz budżet w aplikacji, potem otwórz operację ponownie."));
        return false;
    }

    /** The original form with this transaction filled in and not saved yet. */
    private void openForm(Line line, BankImportStore store) {
        if (!budgetReady()) return;
        BankFormEntry.Draft draft = new BankFormEntry.Draft();
        draft.budget = store.key;
        draft.row = line.decision.row;
        draft.booked = line.decision.marker;
        draft.accountId = line.accountId;
        draft.accountName = line.budgetAccount;
        draft.amount = line.decision.amount;
        draft.payee = filledPayee(line);
        draft.categoryId = line.categoryRequired() ? line.categoryId : 0;
        inForm = line;
        BankFormEntry.open(this, draft, REQUEST_NEW_ENTRY);
    }

    private static String filledPayee(Line line) {
        if (line.transferAccount != null) return PayeeRules.TRANSFER + line.transferAccount.name;
        return line.anonymous() ? "" : BankImportCore.safePayee(line.payee);
    }

    /** Back from the form of a new entry: a saved one leaves the review; another payee may be worth remembering. */
    private void finishForm() {
        BankFormEntry.Draft draft = BankFormEntry.take();
        Line line = inForm;
        inForm = null;
        if (draft == null || draft.savedId == 0 || line == null || !review.contains(line)) return;
        String filled = filledPayee(line);
        work(null, () -> {
            BankImportStore store = BankImportStore.open(this);
            if (!store.key.equals(reviewBudget)) throw new EnableBankingCore.BankException(tr("Another budget is open than in the review. Download again.", "Otwarty jest inny budżet niż w przeglądzie. Pobierz ponownie."));
            // A transfer made in the form: the other account's line must meet its entry.
            String peer = PayeeRules.transferAccount(draft.savedPayee);
            line.transferAccount = peer == null ? null : store.accountNamed(peer);
            settle(store, java.util.Collections.singletonList(line));
            // Without this the last line would close the review with no word about the save.
            runOnUiThread(() -> toast(tr("Saved in the budget.", "Zapisano w budżecie.")));
            if (peer == null && !draft.savedPayee.isEmpty() && !draft.savedPayee.equalsIgnoreCase(filled.trim()) && namable(line)) {
                PayeeRules.Rule rule = PayeeRules.find(line.source, RuleDialog.load(this));
                String pattern = rule == null ? PayeeRules.suggest(line.source) : rule.pattern;
                runOnUiThread(() -> RuleDialog.rememberChosen(this, line.source, pattern, draft.savedPayee, text -> {
                    applyRuleToReview(new PayeeRules.Rule(text, draft.savedPayee), store);
                    render();
                }));
            }
            return null;
        });
    }

    /** Only a real shop name can become a rule; a payment type or a reference number is the same for every shop. */
    private static boolean namable(Line line) {
        return PayeeRules.valid(line.source, "x") && (line.payeeFromNotification || !line.decision.row.genericPayee);
    }

    /** The original editor of the matched entry, opened as its register does (TRANSACTION_ID, as in Reports). */
    private void openEntry(Line line) {
        if (!budgetReady()) return;
        Intent intent = new Intent().setClassName(getPackageName(), "com.youneedabudget.ynab.app.edit.TxnEntryActivity");
        intent.putExtra("com.youneedabudget.ynab.intent.extra.TRANSACTION_ID", line.matchId);
        inForm = line;
        startActivityForResult(intent, REQUEST_FORM);
    }

    /** Back from the matched entry: the window opens again with the entry as it is now, so "Save" can clear it. */
    private void finishEntry() {
        Line line = inForm;
        inForm = null;
        if (line == null || !review.contains(line)) return;
        BankImportStore store;
        try {
            store = BankImportStore.open(this);
            if (!store.key.equals(reviewBudget)) return;
            refreshEntry(line, store.current(line.accountId, line.matchId));
        } catch (Exception closed) {
            error(closed);
            return;
        }
        render();
        showReviewDetails(line, store);
    }

    /** [now]: the matched entry after the form; one that is gone or no longer has the bank's amount asks what to do. */
    static void refreshEntry(Line line, BankImportCore.Existing now) {
        BankImportCore.Existing before = line.decision.existing(line.matchId);
        if (before == null) return;
        boolean fits = now != null && (now.amount == before.amount || now.amount == line.decision.amount);
        if (!fits) {
            line.decision.candidates.remove(before);
            line.mistakes.remove(before);
            line.matchId = 0;
            line.selected = false;
            line.decision.action = BankImportCore.Action.AMBIGUOUS;
            line.decision.reason = now == null ? tr("The entry is no longer on this account", "Wpisu nie ma już na tym koncie")
                : tr("The entry now has another amount than the bank", "Wpis ma teraz inną kwotę niż bank");
            return;
        }
        if (now.amount == line.decision.amount) line.fixFrom = null;
        before.date = now.date;
        before.amount = now.amount;
        before.categoryId = now.categoryId;
        before.memo = now.memo;
        before.cleared = now.cleared;
        before.payee = now.payee;
        before.transfer = now.transfer;
        before.split = now.split;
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
        java.util.Set<Line> written = new java.util.HashSet<>();
        for (Line l : lines) {
            if (written.contains(l)) continue;
            BankImportStore.Write w = new BankImportStore.Write();
            if (l.groupAccepted && l.group != null) {
                // One write for the whole group: every bank marker into the one entry, its amount unchanged.
                for (Line m : l.group) {
                    written.add(m);
                    if (m != l) w.together.add(m.decision);
                }
            }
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
        busyLabel = label;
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
                else if (done != null) new PlusTheme.Plain(this).setMessage(done).setPositiveButton("OK", null).show();
            });
        }).start();
    }

    private void error(Exception e) {
        // Only our own diagnostics are shown; anything else gets a generic message without bank data.
        String message = BankSync.reason(e);
        new PlusTheme.Plain(this).setTitle("Enable Banking").setMessage(message).setPositiveButton(tr("Close", "Zamknij"), null).show();
    }

    private void confirm(String title, String message, Runnable action) {
        new PlusTheme.Plain(this).setTitle(title).setMessage(message)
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

    /** An amount of the checked account with the currency of the budget. */
    private static String money(AccountCheck check, long units) {
        return (PlusUi.grouped(money(units, check.scale)) + " " + PlusUi.unit(check.currency)).trim();
    }

    private static String dayMonth(String date) {
        return PlusUi.shortDay(date);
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

    private static final String BALANCE_OPEN = "bank_balance_open";

    /** Above the list: bank balance against YNAB, and a way into the entries the bank has not confirmed. */
    private void renderAccountChecks(BankImportStore store) {
        renderConsents();
        if (fetchedAt > 0) {
            TextView when = new TextView(this);
            when.setText(tr("Downloaded ", "Pobrano ") + PlusUi.time(fetchedAt)
                + (fetchedFromCheckpoint ? tr(" · since the last matching check (⋯ → Download the last 90 days)", " · od ostatniego zgodnego sprawdzenia (⋯ → Pobierz 90 dni wstecz)") : ""));
            when.setTextSize(12);
            when.setTextColor(secondaryColor());
            // One line: how fresh the list is and the way to refresh it.
            LinearLayout fresh = new LinearLayout(this);
            fresh.setGravity(android.view.Gravity.CENTER_VERTICAL);
            fresh.addView(when, new LinearLayout.LayoutParams(0, -2, 1f));
            Button again = PlusUi.button(this, tr("Refresh from the bank", "Odśwież z banku"), false, () -> fetchForImport(false, true, false));
            again.setTextSize(14);
            again.setEnabled(!busy);
            if (busy) again.setAlpha(0.45f);
            again.setPadding(dp(14), 0, dp(14), 0);
            LinearLayout.LayoutParams beside = new LinearLayout.LayoutParams(-2, dp(48));
            beside.leftMargin = dp(8);
            fresh.addView(again, beside);
            page.addView(fresh);
            for (Map.Entry<String, String> failure : fetchFailed.entrySet()) {
                TextView missing = new TextView(this);
                missing.setText(tr("⚠ Not downloaded: ", "⚠ Nie pobrano: ") + failure.getKey() + "\n" + failure.getValue());
                missing.setTextSize(14);
                missing.setTextColor(PlusUi.warning(this));
                missing.setPadding(0, dp(4), 0, dp(4));
                PlusUi.id(missing, "bank-not-downloaded");
                page.addView(missing);
            }
            // A background download finished after this list: offer it without asking the bank again.
            long newest = BankSync.lastTime(this);
            if (newest > fetchedAt + 1000) {
                button(tr("Show newer data (", "Pokaż nowsze dane (") + new SimpleDateFormat("HH:mm", Locale.ROOT).format(new Date(newest)) + ")", this::showSaved);
            }
        }
        for (final AccountCheck check : checks) {
            if (reviewAccount != 0 && check.accountId != reviewAccount) continue;
            long ynab;
            try {
                ynab = store.balance(check.accountId);
            } catch (RuntimeException closed) {
                continue;
            }
            final BalanceCheck balance = BankBalance.compare(check, ynab);
            // One card per account: name and verdict on top, the amounts as a two-column table, explanations small below.
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(AddonTheme.cardSurface(this));
            card.setPadding(dp(14), dp(10), dp(14), dp(10));
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            cardParams.setMargins(0, dp(8), 0, 0);
            // The verdict is what one looks for; the amounts and explanations open with a tap, so the operations start higher.
            final SharedPreferences ui = getSharedPreferences("cb-plus-ui", 0);
            final boolean openCard = ui.getBoolean(BALANCE_OPEN, false);
            LinearLayout top = new LinearLayout(this);
            top.setGravity(android.view.Gravity.CENTER_VERTICAL);
            LinearLayout head = new LinearLayout(this);
            head.setOrientation(LinearLayout.VERTICAL);
            top.addView(head, new LinearLayout.LayoutParams(0, -2, 1f));
            TextView arrow = new TextView(this);
            arrow.setTextSize(20); arrow.setText(openCard ? "▾" : "▸");
            arrow.setTextColor(secondaryColor());
            arrow.setPadding(dp(10), dp(10), dp(4), dp(10));
            PlusUi.silent(arrow);
            top.addView(arrow);
            PlusUi.id(top, "bank-balance:" + check.budgetAccount);
            PlusUi.opened(top, openCard);
            top.setOnClickListener(v -> {
                ui.edit().putBoolean(BALANCE_OPEN, !openCard).apply();
                render();
            });
            card.addView(top);
            TextView name = new TextView(this);
            name.setText(check.budgetAccount);
            name.setTextSize(16);
            name.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            name.setTextColor(AddonTheme.titleColor(this));
            head.addView(name);
            TextView verdict = new TextView(this);
            verdict.setTextSize(14);
            verdict.setPadding(0, dp(2), 0, dp(openCard ? 6 : 0));
            if (balance != null && balance.diff == 0) {
                verdict.setText(tr("✓ Matches the bank", "✓ Zgodne z bankiem"));
                verdict.setTextColor(PlusUi.good(this));
            } else if (balance != null) {
                verdict.setText(tr("⚠ Difference YNAB − bank: ", "⚠ Różnica YNAB − bank: ") + (balance.diff > 0 ? "+" : "") + money(check, balance.diff));
                verdict.setTextColor(PlusUi.warning(this));
            } else {
                verdict.setText(check.bank.isEmpty() ? tr("Bank balance: ", "Saldo z banku: ") + (check.bankProblem.isEmpty() ? tr("none", "brak") : check.bankProblem)
                    : tr("The bank balance has a different precision than the budget.", "Saldo banku ma inną precyzję niż budżet."));
                verdict.setTextColor(secondaryColor());
            }
            head.addView(verdict);
            boolean adjusted = balance != null && balance.ynab != ynab;
            LinearLayout details = new LinearLayout(this);
            details.setOrientation(LinearLayout.VERTICAL);
            details.setVisibility(openCard ? View.VISIBLE : View.GONE);
            details.addView(amountRow(tr("YNAB", "YNAB"), money(check, ynab), balance != null && !adjusted));
            if (adjusted) details.addView(amountRow(tr("YNAB without the entries still waiting", "YNAB bez czekających"), money(check, balance.ynab), true));
            for (EnableBankingCore.Balance b : check.bank) {
                boolean compared = balance != null && b.label.equals(balance.label);
                details.addView(amountRow(tr("Bank · ", "Bank · ") + balanceLabel(b.label) + (b.date.length() >= 10 ? " (" + dayMonth(b.date) + ")" : "")
                    + (check.feeds > 1 ? tr(" · sum of ", " · suma ") + check.feeds + tr(" accounts", " rachunków") : ""),
                    (PlusUi.grouped(b.amount.replace('.', sep())) + " " + PlusUi.unit(check.currency)).trim(), compared));
            }
            String start = BankSync.start(this, store.key, check.guid);
            if (!start.isEmpty()) {
                TextView since = new TextView(this);
                since.setText(tr("Compared from ", "Porównanie od ") + PlusUi.day(start)
                    + tr(" · older bank transactions and entries are not shown (⋯ → Compare from…)", " · starsze operacje i wpisy nie są pokazywane (⋯ → Porównuj od…)"));
                since.setTextSize(12);
                since.setTextColor(secondaryColor());
                details.addView(since);
            }
            if (balance != null) {
                StringBuilder why = new StringBuilder(tr("Compared with ", "Porównano z: ")).append(balanceLabel(balance.label));
                if (check.feeds > 1) why.append(tr(" (sum of ", " (suma ")).append(check.feeds).append(tr(" bank accounts; moves between them are skipped)", " rachunków; przeniesienia między nimi są pomijane)"));
                if (balance.pending > 0) why.append(tr("\n• without ", "\n• bez ")).append(balance.pending).append(tr(" pending ones already entered in YNAB", " oczekujących już wpisanych w YNAB"));
                if (balance.waiting > 0) {
                    why.append(tr("\n• without ", "\n• bez ")).append(balance.waiting).append(balance.waiting == 1 ? tr(" entry", " wpisu") : tr(" entries", " wpisów"))
                        .append(tr(" from recent days waiting to be booked (", " z ostatnich dni czekających na zaksięgowanie (")).append(money(check, balance.waitingAmount)).append(")");
                }
                if (balance.later > 0 && balance.scheduledCount == 0) {
                    why.append(tr("\n• without ", "\n• bez ")).append(balance.later).append(balance.later == 1 ? tr(" entry", " wpisu") : tr(" entries", " wpisów"))
                        .append(tr(" dated after the bank balance of ", " z datą po saldzie banku z ")).append(dayMonth(balance.balanceDate))
                        .append(" (").append(money(check, balance.laterAmount)).append(")");
                } else if (balance.later > 0) {
                    // Named, so a mistake in YNAB can still be told from a schedule the bank simply hasn't shown yet.
                    boolean several = balance.scheduledPayees.size() > 1;
                    why.append(several ? tr("\n• without the scheduled ", "\n• bez zleceń stałych ") : tr("\n• without the scheduled ", "\n• bez zlecenia stałego "));
                    for (int i = 0; i < balance.scheduledPayees.size(); i++) {
                        String payee = balance.scheduledPayees.get(i);
                        why.append(i == 0 ? "" : ", ").append(payee.isEmpty() ? "" : payee + " ").append(tr("of ", "z ")).append(dayMonth(balance.scheduledDays.get(i)));
                    }
                    why.append(several ? tr(", not shown by the bank yet (", ", których bank jeszcze nie pokazał (") : tr(", not shown by the bank yet (", ", którego bank jeszcze nie pokazał (")).append(money(check, balance.laterAmount)).append(")");
                    if (balance.later > balance.scheduledCount) why.append(tr(", together with later-dated entries", ", razem z wpisami z późniejszą datą"));
                }
                if (balance.holds > 0 && balance.label.equals("dostępne")) {
                    why.append(tr("\n• holds at the bank ", "\n• blokady w banku ")).append(money(check, balance.holds)).append(balance.diff == 0 ? tr(" are already entered in YNAB", " są już wpisane w YNAB")
                        : tr(": YNAB has most of them already", ": większość z nich jest już w YNAB"));
                    if (balance.diff > 0) why.append(tr("\n• YNAB has more money: an expense is missing (perhaps a notification that wasn't caught)",
                        "\n• w YNAB jest więcej pieniędzy: brakuje wydatku (może niezłapane powiadomienie)"));
                    if (!BankBalance.adjustable(balance)) why.append(tr("; it comes from the bank once booked", "; przyjdzie z banku po zaksięgowaniu"));
                } else if (balance.holds > 0) {
                    long absent = BankBalance.holdsNotEntered(balance);
                    why.append(tr("\n• holds at the bank ", "\n• blokady w banku ")).append(money(check, balance.holds));
                    if (absent == balance.holds) {
                        why.append(tr(", not entered in YNAB yet", ", jeszcze nie wpisane w YNAB"));
                    } else if (absent > 0) {
                        why.append(tr(", of which ", ", z tego ")).append(money(check, absent)).append(tr(" not entered in YNAB yet", " jeszcze nie wpisane w YNAB"));
                    }
                    why.append(tr(", they appear once booked", ", pojawią się po zaksięgowaniu"));
                }
                TextView small = new TextView(this);
                small.setText(why.toString());
                small.setTextSize(12);
                small.setTextColor(secondaryColor());
                small.setTextIsSelectable(true);
                small.setPadding(0, dp(6), 0, 0);
                details.addView(small);
            }
            card.addView(details);
            page.addView(card, cardParams);
            final List<BankImportCore.Existing> open = unconfirmed(check, store);
            if (!open.isEmpty()) {
                button(tr("⚠ In YNAB but not at the bank: ", "⚠ W YNAB, ale nie w banku: ") + open.size() + " · " + check.budgetAccount, () -> showUnconfirmed(check, store));
            }
            boolean waiting = false;
            for (Line line : review) if (line.accountId == check.accountId && open(line) && !line.deferred) waiting = true;
            // Only once nothing else explains the difference: a typo that can still be fixed must not be swept away.
            if (balance != null && BankBalance.adjustable(balance) && open.isEmpty() && !waiting && balance.waiting == 0) {
                if (!check.downloadDay.equals(BankImportStore.today(0))) {
                    // The bank's balance has moved on since; an adjustment to the old one would only add a mistake.
                    TextView old = new TextView(this);
                    old.setText(tr("This bank data is from ", "Te dane z banku są z ") + PlusUi.day(check.downloadDay)
                        + tr(". Refresh from the bank to adjust the balance.", ". Odśwież z banku, aby wyrównać saldo."));
                    old.setTextSize(13);
                    old.setTextColor(secondaryColor());
                    PlusUi.id(old, "bank-adjust-old-download");
                    page.addView(old);
                } else button(tr("Adjust to the bank (", "Wyrównaj do banku (") + (balance.diff > 0 ? "−" : "+") + money(check, Math.abs(balance.diff)) + ")",
                    () -> confirmAdjust(check, balance, store));
            }
        }
    }

    /** "Label ........ amount" inside the account card; the amounts compared with each other in bold. */
    private LinearLayout amountRow(String label, String amount, boolean bold) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setPadding(0, dp(3), 0, dp(3));
        TextView k = new TextView(this);
        k.setText(label);
        k.setTextSize(13);
        k.setTextColor(secondaryColor());
        r.addView(k, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView v = new TextView(this);
        v.setText(amount);
        v.setTextSize(15);
        v.setGravity(android.view.Gravity.END);
        v.setTextIsSelectable(true);
        if (bold) v.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        r.addView(v, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return r;
    }

    private void confirmAdjust(AccountCheck check, BalanceCheck balance, BankImportStore store) {
        final long amount = -balance.diff, expected = store.balance(check.accountId);
        BalanceCheck now = BankBalance.compare(check, expected);
        if (now == null || now.diff != balance.diff) {
            // Changed while the card was on the screen.
            render();
            toast(BankImportStore.changedSinceReview().getMessage());
            return;
        }
        final String memo = tr("adjustment to the bank balance (", "wyrównanie do salda banku (") + balanceLabel(balance.label) + tr(") of ", ") z ")
            + PlusUi.day(new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date()));
        confirm(tr("Adjust to the bank", "Wyrównaj do banku"), tr("Adds to “", "Doda do „") + check.budgetAccount + tr("” a cleared “Manual Balance Adjustment” entry of ", "” rozliczony wpis „Manual Balance Adjustment” na ")
            + (amount > 0 ? "+" : "") + money(check, amount) + tr(" dated today", " z dzisiejszą datą")
            + (store.onBudget(check.accountId) ? tr(", in the category “Income for this month” (like reconciling in YNAB)", ", w kategorii „Dochód na ten miesiąc” (jak uzgadnianie w YNAB)") : "")
            + tr(".\n\nUse it when the difference can no longer be found entry by entry, for example an error older than 90 days. ", ".\n\nUżywaj, gdy różnicy nie da się już znaleźć wpis po wpisie, np. błąd starszy niż 90 dni. ")
            + tr("Do not change old adjustments.", "Starych wyrównań nie zmieniaj."), () -> work(tr("Saving in the budget…", "Zapisywanie w budżecie…"), () -> {
                BankImportStore current = BankImportStore.open(this);
                if (!current.key.equals(reviewBudget)) throw new EnableBankingCore.BankException(tr("Another budget is open than in the review. Download again.", "Otwarty jest inny budżet niż w przeglądzie. Pobierz ponownie."));
                current.adjustToBank(check.accountId, expected, amount, memo);
                refreshSummary(current);
                return tr("Adjustment added ", "Dodano wyrównanie ") + (amount > 0 ? "+" : "") + money(check, amount) + tr(" in “", " w „") + check.budgetAccount + "”.";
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
                + " · " + money(check, e.amount);
            BankImportCore.Existing duplicate = BankImportCore.possibleDuplicate(e, check.existing);
            if (duplicate != null) {
                items[i] += tr("\n   possible duplicate: ", "\n   możliwy duplikat: ") + dayMonth(duplicate.date) + " · " + money(check, duplicate.amount) + tr(" from the bank", " z banku");
            }
        }
        new PlusTheme.Plain(this).setTitle(tr("In YNAB but not at the bank · ", "W YNAB, ale nie w banku · ") + check.budgetAccount)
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
        StringBuilder message = new StringBuilder(tr("In YNAB: ", "W YNAB: ") + who + " · " + money(check, entry.amount) + " · " + PlusUi.day(entry.date)
            + tr("\n\nThe bank has no such transaction in the downloaded period (from ", "\n\nBank nie ma tej operacji w pobranym okresie (od ") + PlusUi.day(check.from) + tr("). Usually it is a typo in the amount, a wrong date ", "). Najczęściej to literówka w kwocie, zła data ")
            + tr("or account, a duplicate or a purchase that did not go through.", "lub konto, duplikat albo zakup, który nie doszedł do skutku."));
        BankImportCore.Existing duplicate = BankImportCore.possibleDuplicate(entry, check.existing);
        if (duplicate != null) {
            message.append(tr("\n\nPossible duplicate of an entry the bank already confirmed: ", "\n\nMożliwy duplikat wpisu już potwierdzonego przez bank: "))
                .append(duplicate.payee == null ? "" : duplicate.payee).append(" · ").append(money(check, duplicate.amount))
                .append(" · ").append(PlusUi.day(duplicate.date)).append(tr(". If it is the same purchase, delete this entry in YNAB.", ". Jeśli to ten sam zakup, usuń ten wpis w YNAB."));
        }
        if (check.lastAdjustment != null && entry.date.compareTo(check.lastAdjustment.date) <= 0) {
            message.append(tr("\n\nThe entry is older than the balance adjustment of ", "\n\nWpis jest sprzed wyrównania salda z ")).append(dayMonth(check.lastAdjustment.date)).append(" (")
                .append(money(check, check.lastAdjustment.amount)).append(tr("). The adjustment may already cover this error: after deleting ", "). Wyrównanie mogło już objąć ten błąd: po usunięciu ")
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
            Button pick = PlusUi.style(new Button(this), false);
            pick.setAllCaps(false);
            pick.setText(dayMonth(line.decision.row.date) + " · " + reviewName(line) + " · " + money(check, line.decision.amount)
                + (diff == 0 ? "" : tr(" (difference ", " (różnica ") + (diff > 0 ? "+" : "") + money(check, diff) + ")"));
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
            Button remove = PlusUi.style(new Button(this), false);
            remove.setAllCaps(false);
            remove.setText(tr("Delete the entry from YNAB", "Usuń wpis z YNAB"));
            remove.setEnabled(!busy);
            remove.setOnClickListener(v -> {
                dialog[0].dismiss();
                confirmRemoveUnconfirmed(check, entry, store);
            });
            box.addView(remove);
            Button amount = PlusUi.style(new Button(this), false);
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
        dialog[0] = new PlusTheme.Plain(this).setTitle(tr("Not confirmed by the bank", "Niepotwierdzone przez bank")).setView(scroll)
            .setNegativeButton(tr("Back", "Wróć"), (d, w) -> showUnconfirmed(check, store))
            .setNeutralButton(tr("Leave for later", "Zostaw na później"), (d, w) -> {
                // As in Actual: the entry stays uncleared in YNAB and comes back with the next download from the bank.
                laterIds.add(entry.id);
                render();
            }).show();
    }

    private void confirmRemoveUnconfirmed(AccountCheck check, BankImportCore.Existing entry, BankImportStore store) {
        String who = entry.payee == null || entry.payee.isEmpty() ? tr("no payee", "bez płatnika") : entry.payee;
        new PlusTheme.Plain(this).setTitle(tr("Delete the entry from YNAB?", "Usunąć wpis z YNAB?"))
            .setMessage(who + " · " + money(check, entry.amount) + " · " + PlusUi.day(entry.date) + tr("\n\nThe entry disappears from the budget “", "\n\nWpis zniknie z budżetu „")
                + store.budgetName() + tr("” on all devices after sync.", "” na wszystkich urządzeniach po synchronizacji."))
            .setNegativeButton(tr("Cancel", "Anuluj"), (d, w) -> showUnconfirmedEntry(check, entry, store))
            .setPositiveButton(tr("Delete", "Usuń"), (d, w) -> fixUnconfirmed(check, entry, null)).show();
    }

    private void askUnconfirmedAmount(AccountCheck check, BankImportCore.Existing entry, BankImportStore store) {
        final EditText input = new EditText(this);
        PlusUi.amount(input);
        input.setText(plMoney(Math.abs(entry.amount), check.scale));
        input.setSelectAllOnFocus(true);
        LinearLayout box = new LinearLayout(this);
        box.setPadding(dp(16), dp(8), dp(16), 0);
        box.addView(input, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        final AlertDialog dialog = new PlusTheme.Plain(this).setTitle((entry.amount < 0 ? tr("Expense", "Wydatek") : tr("Inflow", "Wpływ")) + " · " + PlusUi.day(entry.date))
            .setMessage(tr("New amount without a sign. Date, payee and category stay.", "Nowa kwota bez znaku. Data, płatnik i kategoria zostaną.")).setView(box)
            .setNegativeButton(tr("Cancel", "Anuluj"), (d, w) -> showUnconfirmedEntry(check, entry, store))
            .setPositiveButton(tr("Save", "Zapisz"), null).create();
        PlusUi.typing(dialog, input).show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            long units;
            try {
                units = TypedAmount.parse(input.getText().toString(), PlusLang.textLocale()).abs().movePointRight(check.scale).longValueExact();
                if (units == 0) throw new ArithmeticException();
            } catch (RuntimeException bad) {
                input.setError(tr("Enter a positive amount", "Podaj dodatnią kwotę")); // the window stays, to correct it
                return;
            }
            dialog.dismiss();
            if (units != Math.abs(entry.amount)) fixUnconfirmed(check, entry, entry.amount < 0 ? -units : units);
        });
    }

    /** Deletes (amount null) or re-amounts an unconfirmed entry in the budget at once, then refreshes the checks. */
    private void fixUnconfirmed(AccountCheck check, BankImportCore.Existing entry, Long amount) {
        work(tr("Saving in the budget…", "Zapisywanie w budżecie…"), () -> {
            BankImportStore store = BankImportStore.open(this);
            if (!store.key.equals(reviewBudget)) throw new EnableBankingCore.BankException(tr("Another budget is open than in the review. Download again.", "Otwarty jest inny budżet niż w przeglądzie. Pobierz ponownie."));
            store.fixUnconfirmed(check.accountId, entry.id, entry.amount, amount);
            String before = money(check, entry.amount);
            if (amount == null) entry.deleted = true;
            else entry.amount = amount;
            refreshSummary(store);
            return amount == null ? tr("Deleted the entry ", "Usunięto wpis ") + PlusUi.day(entry.date) + " · " + before + "."
                : tr("Changed the amount of the entry ", "Zmieniono kwotę wpisu ") + PlusUi.day(entry.date) + ": " + before + " → " + money(check, amount) + ".";
        });
    }

    private void confirmUnconfirmedLink(AccountCheck check, BankImportCore.Existing entry, Line line) {
        long diff = line.decision.amount - entry.amount;
        String text = tr("Match the bank transaction ", "Połączyć operację z banku ") + PlusUi.day(line.decision.row.date) + " · " + money(check, line.decision.amount)
            + tr(" with the YNAB entry ", " z wpisem YNAB ") + (entry.payee == null ? "" : entry.payee) + " · " + PlusUi.day(entry.date) + "?"
            + (diff == 0 ? "" : tr("\n\nThe amount in YNAB changes from ", "\n\nKwota w YNAB zmieni się z ") + money(check, entry.amount) + tr(" to ", " na ")
                + money(check, line.decision.amount) + ".")
            + tr("\nThe entry's date, payee and category stay. The change reaches the budget only after “Save”.", "\nData, płatnik i kategoria wpisu zostaną. Zmiana trafi do budżetu dopiero po „Zapisz”.");
        new PlusTheme.Plain(this).setTitle(tr("Match a YNAB entry", "Połącz z wpisem YNAB")).setMessage(text).setNegativeButton(tr("Cancel", "Anuluj"), null)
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

    /** Secondary information: smaller and grey, so the entries and the verdicts stand out. */
    private void small(String text) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextSize(13);
        label.setTextColor(secondaryColor());
        label.setTextIsSelectable(true);
        label.setPadding(0, dp(4), 0, dp(4));
        page.addView(label);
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
        boolean main = text.equals(tr("Download for review", "Pobierz do przeglądu"))
                || text.equals(tr("Save and check", "Zapisz i sprawdź"))
                || text.equals(tr("Finish consent", "Zakończ zgodę"));
        Button button = PlusUi.button(this, text, main, action);
        button.setEnabled(!busy);
        if (busy) button.setAlpha(0.45f);
        button.setMinHeight(dp(48));
        button.setPadding(dp(14), dp(10), dp(14), dp(10));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(8);
        page.addView(button, params);
    }

    // Map.getOrDefault needs API 24; Plus supports Android 6 (API 23) through this helper.
    private static String accountName(Map<Long, String> accounts, long id) {
        String name = accounts.get(id);
        return name == null ? "YNAB" : name;
    }

}
