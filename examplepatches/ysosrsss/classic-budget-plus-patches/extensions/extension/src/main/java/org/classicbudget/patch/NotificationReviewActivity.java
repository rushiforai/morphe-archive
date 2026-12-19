package org.classicbudget.patch;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.NotificationManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.math.BigDecimal;
import java.text.DateFormat;
import java.util.Date;
import java.util.List;

/** Inbox for notification hints. Marking one seen leaves it available to bank matching. */
public final class NotificationReviewActivity extends Activity {
    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
    private final Handler handler = new Handler();
    private LinearLayout page;
    private LinearLayout rows;
    private TextView status;
    private Button viewMode;
    private boolean showReviewed;
    private final SharedPreferences.OnSharedPreferenceChangeListener listener = (prefs, key) -> {
        if (key == null || "seen".equals(key) || UnknownAlerts.KEY.equals(key)) renderRows();
        updateStatus();
    };
    private final Runnable pulse = new Runnable() {
        @Override public void run() {
            updateStatus();
            handler.postDelayed(this, 2000);
        }
    };

    @Override protected void onCreate(Bundle state) {
        AddonTheme.apply(this);
        super.onCreate(state);
        PlusUi.bar(this);
        setTitle(tr("To review", "Do przejrzenia"));
        ScrollView scroll = new ScrollView(this);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        page.setPadding(pad, pad, pad, pad);
        scroll.addView(page);
        setContentView(scroll);
        LinearLayout navigation = new LinearLayout(this);
        navigation.setGravity(Gravity.END);
        page.addView(navigation);
        viewMode = textButton(navigation, tr("History", "Historia"), "notification-inbox-history", v -> {
            showReviewed = !showReviewed;
            renderRows();
        });
        LinearLayout tools = new LinearLayout(this);
        tools.setOrientation(LinearLayout.VERTICAL);
        tools.setVisibility(View.GONE);
        textButton(navigation, tr("Tools", "Narzędzia"), "notification-inbox-tools", v -> {
            boolean open = tools.getVisibility() == View.VISIBLE;
            tools.setVisibility(open ? View.GONE : View.VISIBLE);
            v.setSelected(!open);
        });
        page.addView(tools);
        hiddenBanner = new LinearLayout(this);
        hiddenBanner.setOrientation(LinearLayout.VERTICAL);
        hiddenBanner.setContentDescription("notification-inbox-hidden");
        page.addView(hiddenBanner);
        status = text(tools, "");
        status.setContentDescription("notification-inbox-status");
        // Same rows as the Plus menus and settings.
        // Shown only while Android hides code-like notifications from Plus: on top, not at the end of a long dialog.
        shizukuMenu = PlusUi.card(this);
        tools.addView(shizukuMenu, PlusUi.cardParams(this));
        LinearLayout menu = PlusUi.card(this);
        tools.addView(menu, PlusUi.cardParams(this));
        PlusUi.row(menu, tr("Bank import · Enable Banking (EU)", "Import z banku · Enable Banking"), null, null, 0, "notification-inbox-import",
            () -> startActivity(new Intent(this, EnableBankingActivity.class)));
        PlusUi.row(menu, tr("Check recent notifications", "Sprawdź ostatnie powiadomienia"), null, null, 0, "notification-inbox-rescan", () -> rescan(menu));
        PlusUi.row(menu, tr("Always ignored titles", "Zawsze ignorowane tytuły"), null, null, 0, "notification-inbox-muted", this::showMuted);
        PlusUi.row(menu, tr("Notification diagnostics", "Diagnostyka odbioru"), null, null, 0, "notification-inbox-diagnostics", this::showDiagnostics);
        PlusUi.row(menu, tr("Notification fields", "Pola powiadomień"), null, null, 0, "notification-inbox-fields", () -> showFields(menu));
        PlusUi.row(menu, tr("Notification settings", "Ustawienia powiadomień"), null, null, 0, "notification-inbox-settings",
            () -> startActivity(new Intent(this, AlertProfilesActivity.class)));
        rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        page.addView(rows);
    }

    @Override protected void onResume() {
        super.onResume();
        MerchantStore.prefs(this).registerOnSharedPreferenceChangeListener(listener);
        refreshHiddenBanner();
        // A profile imported or edited since (catalog update) may read the cards in "Not recognized" now.
        int recognized = UnknownAlerts.reread(this);
        if (recognized > 0) Toast.makeText(this, tr("Recognized again with the current profile: ", "Rozpoznane ponownie według obecnego profilu: ") + recognized, Toast.LENGTH_LONG).show();
        renderRows();
        handler.post(pulse);
        String[] changed = NotificationEntry.changedPayee;
        NotificationEntry.changedPayee = null;
        if (changed != null) RuleDialog.rememberChosen(this, changed[0], changed[1], changed[2]);
    }

    @Override protected void onPause() {
        handler.removeCallbacks(pulse);
        MerchantStore.prefs(this).unregisterOnSharedPreferenceChangeListener(listener);
        super.onPause();
    }

    private boolean rendering;
    /** Budget entries the open notifications may already be, by notification id; refreshed with every render. */
    private final java.util.Map<String, NotificationEntry.InBudget> inBudget = new java.util.HashMap<>();
    /** Notifications saved into the budget (memo marker), by id: History says "In YNAB" for them, not "Reviewed". */
    private final java.util.Set<String> saved = new java.util.HashSet<>();

    private void renderRows() {
        if (rows == null || rendering) return;
        rendering = true;
        try {
            matchBudget();
            renderRowsNow();
        } finally {
            rendering = false;
        }
    }

    /**
     * Pairs open notifications with budget entries, one entry per notification, oldest notification first. One imported
     * from the bank (Enable Banking) closes the notification by itself; one entered by hand is only shown on the card.
     */
    private void matchBudget() {
        inBudget.clear();
        saved.clear();
        BankImportStore store;
        try {
            store = BankImportStore.open(this);
        } catch (Exception closed) {
            return; // No open budget: the cards stay as they were.
        }
        inBudget.putAll(NotificationEntry.match(this, store));
        try {
            saved.addAll(NotificationEntry.saved(store));
        } catch (RuntimeException unreadable) {
            // Only the label: such a card says "Reviewed" as before.
        }
    }

    private void renderRowsNow() {
        rows.removeAllViews();
        List<MerchantNames.Seen> entries = MerchantStore.list(this);
        payeeRules = RuleDialog.load(this);
        try {
            rulesStore = BankImportStore.open(this);
        } catch (Exception closed) {
            rulesStore = null; // No open budget: only rules for every account.
        }
        viewMode.setText(showReviewed ? tr("To review", "Do przejrzenia") : tr("History", "Historia"));
        if (!showReviewed) {
            List<UnknownAlerts.Entry> unknown = UnknownAlerts.list(this);
            for (int index = unknown.size() - 1; index >= 0; index--) addUnknownCard(unknown.get(index));
        }
        for (int index = entries.size() - 1; index >= 0; index--) {
            MerchantNames.Seen entry = entries.get(index);
            if (entry.reviewed && !showReviewed) continue;
            addCard(entry);
        }
        if (rows.getChildCount() == 0) text(rows, tr("Nothing to review.", "Brak operacji do przejrzenia."));
    }

    /** Name → YNAB payee assignments, read once per render; the card shows the payee Add expense will use. */
    private List<PayeeRules.Rule> payeeRules = java.util.Collections.emptyList();
    private BankImportStore rulesStore;

    /** The rule Add expense will use: limited to the paying account, and never a transfer to that account itself. */
    private PayeeRules.Rule ruleFor(MerchantNames.Seen entry) {
        BankImportStore.Account account = null;
        try {
            if (rulesStore != null) account = NotificationRules.account(rulesStore, entry);
        } catch (Exception unavailable) {
            account = null;
        }
        PayeeRules.Rule rule = PayeeRules.find(entry.name, payeeRules, account == null ? null : account.guid);
        String peer = rule == null ? null : PayeeRules.transferAccount(rule.payee);
        if (peer != null && account != null && account.name != null && account.name.trim().equalsIgnoreCase(peer)) return null;
        return rule;
    }

    private void addCard(MerchantNames.Seen entry) {
        boolean dark = AddonTheme.dark(this);
        LinearLayout card = card();

        String kind = entry.inflow ? tr("Inflow", "Wpływ") : entry.transferTitleHash.isEmpty() ? tr("Payment", "Płatność") : tr("Transfer", "Przelew");
        String detail = entry.date + " · " + kind + (entry.source.isEmpty() ? "" : " · " + appName(entry.source));
        if (NotificationRules.validMask(entry.accountMask)) detail += " · " + entry.accountMask;
        LinearLayout transaction = new LinearLayout(this);
        transaction.setOrientation(LinearLayout.VERTICAL);
        transaction.setPadding(dp(16), dp(12), dp(16), dp(4));
        TypedValue touch = new TypedValue();
        if (getTheme().resolveAttribute(android.R.attr.selectableItemBackground, touch, true)) {
            transaction.setBackgroundResource(touch.resourceId);
        }
        transaction.setContentDescription("notification-inbox-add");
        transaction.setFocusable(true);
        transaction.setOnClickListener(v -> NotificationEntry.show(this, entry));
        card.addView(transaction);
        PayeeRules.Rule rule = ruleFor(entry);
        TextView title = text(transaction, (rule == null ? entry.name : rule.payee) + "  ·  " + amount(entry));
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(dark ? 0xFFF1F3F4 : 0xFF22282C);
        if (rule != null) {
            TextView source = text(transaction, tr("From the notification: ", "Z powiadomienia: ") + entry.name);
            source.setTextSize(13);
            source.setMaxLines(2);
            source.setEllipsize(android.text.TextUtils.TruncateAt.END);
        }
        text(transaction, detail).setTextSize(13);
        boolean linked = MerchantStore.claimOf(this, entry.id) != null;
        // Already in the budget: no "Add expense" (a tap only says where it is, NotificationEntry.show).
        boolean inYnab = entry.reviewed && (linked || saved.contains(entry.id));
        if (!inYnab) {
            TextView action = text(transaction, entry.inflow ? tr("Add inflow", "Dodaj wpływ") : tr("Add expense", "Dodaj wydatek"));
            action.setTextSize(14);
            action.setTypeface(null, Typeface.BOLD);
            action.setTextColor(dark ? 0xFFA8E2DF : 0xFF075C56);
        }
        NotificationEntry.InBudget found = inBudget.get(entry.id);
        if (found != null && !entry.reviewed) {
            TextView hint = text(transaction, tr("Already in YNAB? ", "Już w YNAB? ") + found.describe());
            hint.setTextSize(13);
            hint.setTextColor(dark ? 0xFFFFD27A : 0xFF8A5A00);
        }
        if (entry.reviewed) {
            text(transaction, inYnab ? tr("In YNAB", "W YNAB") : tr("Reviewed", "Przejrzano")).setTextSize(13);
            if (linked) {
                // A wrong "That's it" or a wrong automatic match can be undone; the card comes back to review.
                LinearLayout actions = new LinearLayout(this);
                card.addView(actions);
                textButton(actions, tr("Unlink", "Odłącz"), "notification-inbox-unlink", v -> NotificationEntry.unlink(this, entry))
                    .setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
            }
        } else if (!entry.source.isEmpty() && AlertProfileListener.prefs(this).getBoolean(AlertProfilesActivity.CONFIRM + entry.source, false)) {
            confirmFirst(card, entry);
        } else {
            LinearLayout actions = new LinearLayout(this);
            card.addView(actions);
            textButton(actions, tr("Account and payee…", "Konto i płatnik…"), "notification-inbox-rules", v -> NotificationRules.editReceipt(this, entry))
                .setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
            if (found != null) textButton(actions, tr("That's it", "To ten wpis"), "notification-inbox-in-budget", v -> NotificationEntry.link(this, entry, found))
                .setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
            else textButton(actions, tr("Mark as reviewed", "Oznacz jako przejrzane"), "notification-inbox-mark", v -> MerchantStore.markReviewed(this, entry.id))
                .setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
        }
    }

    /** A notification of a profiled app that no rule read: learn a rule from it or dismiss it (an advert, a notice). */
    private void addUnknownCard(UnknownAlerts.Entry entry) {
        LinearLayout card = card();
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(12), dp(16), dp(4));
        card.addView(content);
        boolean dark = AddonTheme.dark(this);
        TextView title = text(content, tr("Not recognized", "Nierozpoznane") + "  ·  " + appName(entry.source));
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(dark ? 0xFFF1F3F4 : 0xFF22282C);
        TextView body = text(content, (entry.title.isEmpty() ? "" : entry.title + "\n") + entry.body);
        body.setTextSize(13);
        body.setMaxLines(6);
        body.setEllipsize(android.text.TextUtils.TruncateAt.END);
        text(content, DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(new Date(entry.at))).setTextSize(13);
        LinearLayout actions = new LinearLayout(this);
        card.addView(actions);
        textButton(actions, tr("Create a rule", "Utwórz regułę"), "notification-inbox-learn", v ->
            startActivity(new Intent(this, AlertProfilesActivity.class).putExtra(AlertProfilesActivity.EXTRA_UNKNOWN, entry.id)))
            .setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
        textButton(actions, tr("Ignore", "Ignoruj"), "notification-inbox-ignore", v -> {
            if (entry.title.isEmpty()) {
                UnknownAlerts.remove(this, entry.id);
                return;
            }
            String[] choices = {tr("Ignore this one", "Ignoruj to jedno"),
                tr("Always ignore “", "Zawsze ignoruj „") + entry.title + "”"};
            new AlertDialog.Builder(this).setItems(choices, (d, n) -> {
                if (n == 0) UnknownAlerts.remove(this, entry.id);
                else UnknownAlerts.mute(this, entry);
            }).setNegativeButton(tr("Cancel", "Anuluj"), null).show();
        })
            .setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
    }

    /** "Always ignore" undone: tap a title to receive its notifications in "To review" again. */
    private void showMuted() {
        List<UnknownAlerts.Muted> muted = UnknownAlerts.muted(this);
        if (muted.isEmpty()) {
            new AlertDialog.Builder(this).setTitle(tr("Always ignored titles", "Zawsze ignorowane tytuły"))
                .setMessage(tr("Nothing is ignored.", "Nic nie jest ignorowane.")).setPositiveButton("OK", null).show();
            return;
        }
        String[] labels = new String[muted.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = muted.get(i).title + " · " + appName(muted.get(i).source);
        new AlertDialog.Builder(this).setTitle(tr("Tap to stop ignoring", "Dotknij, aby przestać ignorować"))
            .setItems(labels, (d, n) -> {
                UnknownAlerts.unmute(this, muted.get(n));
                Toast.makeText(this, tr("New notifications with this title will show again.", "Nowe powiadomienia z tym tytułem znów się pojawią."), Toast.LENGTH_LONG).show();
            })
            .setNegativeButton(tr("Close", "Zamknij"), null).show();
    }

    private LinearLayout card() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AddonTheme.cardSurface(this));
        LinearLayout.LayoutParams cardSize = new LinearLayout.LayoutParams(-1, -2);
        cardSize.bottomMargin = dp(12);
        rows.addView(card, cardSize);
        return card;
    }

    /**
     * First reading of an imported profile (catalog, file or pasted): the rules were written on another phone or from a
     * description, so the user confirms amount and payee once before the entry is treated like any other.
     */
    private void confirmFirst(LinearLayout card, MerchantNames.Seen entry) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), 0, dp(16), 0);
        card.addView(box);
        text(box, tr("First transaction from an imported profile. Do the amount, payee and account match the notification?", "Pierwsza operacja z zaimportowanego profilu. Czy kwota, płatnik i konto zgadzają się z powiadomieniem?"))
            .setTextSize(13);
        LinearLayout actions = new LinearLayout(this);
        card.addView(actions);
        textButton(actions, tr("Looks right", "Zgadza się"), "notification-inbox-confirm", v -> {
            AlertProfileListener.prefs(this).edit().remove(AlertProfilesActivity.CONFIRM + entry.source).apply();
            renderRows();
        }).setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
        textButton(actions, tr("Doesn't match", "Nie zgadza się"), "notification-inbox-wrong", v -> {
            // Stop reading with the wrong rules; the entry leaves the list and the profile opens for a fix
            // ("Dodaj regułę z przykładu…" learns from the next notification).
            AlertProfileListener.prefs(this).edit().putBoolean("on/" + entry.source, false).apply();
            MerchantStore.markReviewed(this, entry.id);
            startActivity(new Intent(this, AlertProfilesActivity.class).putExtra("profile", entry.source));
        }).setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
    }

    static String amount(MerchantNames.Seen entry) {
        String sign = entry.inflow ? "+" : "";
        if (PlusLang.polish()) return sign + entry.amount.replace('.', ',') + " " + entry.currency;
        // English: "$63.25", "€5.00"; currencies without a one-character symbol keep the code ("63.25 PLN").
        String symbol = "";
        try { symbol = java.util.Currency.getInstance(entry.currency).getSymbol(java.util.Locale.US); }
        catch (RuntimeException unknown) { }
        return symbol.length() == 1 ? sign + symbol + entry.amount : sign + entry.amount + " " + entry.currency;
    }

    /** The app's name ("Demo Bank") instead of its package, when Android still knows the app. */
    private String appName(String pkg) {
        try {
            android.content.pm.PackageManager pm = getPackageManager();
            return pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
        } catch (Exception gone) {
            return pkg;
        }
    }

    private void rescan(View button) {
        button.setEnabled(false);
        new Thread(() -> {
            String result = AlertProfileListener.rescan();
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                button.setEnabled(true);
                new AlertDialog.Builder(this).setMessage(result).setPositiveButton("OK", null).show();
            });
        }, "Notification review").start();
    }

    /** Every field of the bank notifications in the status bar: to see where an app put a text Plus does not read. */
    private void showFields(View button) {
        button.setEnabled(false);
        new Thread(() -> {
            String result = AlertProfileListener.fields();
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                button.setEnabled(true);
                TextView body = new TextView(this);
                body.setText(result);
                body.setTextIsSelectable(true);
                body.setTextSize(12);
                int pad = Math.round(16 * getResources().getDisplayMetrics().density);
                body.setPadding(pad, pad, pad, pad);
                android.widget.ScrollView scroll = new android.widget.ScrollView(this);
                scroll.addView(body);
                new AlertDialog.Builder(this).setTitle(tr("Notification fields", "Pola powiadomień")).setView(scroll)
                    .setNeutralButton(tr("Copy (digits hidden)", "Kopiuj (bez cyfr)"), (d, w) -> {
                        android.content.ClipboardManager clip = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                        if (clip != null) clip.setPrimaryClip(android.content.ClipData.newPlainText("notification fields", NotificationFields.masked(result)));
                        android.widget.Toast.makeText(this, tr("Copied. Every digit is now 0.", "Skopiowano. Każda cyfra to teraz 0."), android.widget.Toast.LENGTH_LONG).show();
                    })
                    .setPositiveButton("OK", null).show();
            });
        }, "Notification fields").start();
    }

    private LinearLayout hiddenBanner;

    /** Android hid a payment notification from Plus: say so above the list, with the one-tap fix. */
    private LinearLayout shizukuMenu;

    void refreshHiddenBanner() {
        if (shizukuMenu != null) {
            shizukuMenu.removeAllViews();
            boolean hides = Boolean.FALSE.equals(NotificationFields.sensitiveAllowed(this));
            shizukuMenu.setVisibility(hides ? View.VISIBLE : View.GONE);
            if (hides) PlusUi.row(shizukuMenu, tr("Allow via Shizuku", "Zezwól przez Shizuku"),
                tr("Android hides notifications that look like codes from Plus", "Android ukrywa przed Plusem powiadomienia podobne do kodów"),
                tr("Hidden", "Ukryte"), PlusUi.PILL_WARN, "notification-inbox-shizuku", () -> ShizukuGrant.start(this));
        }
        if (hiddenBanner == null) return;
        hiddenBanner.removeAllViews();
        String app = ShizukuGrant.hiddenPending(this);
        hiddenBanner.setVisibility(app == null ? View.GONE : View.VISIBLE);
        if (app == null) return;
        LinearLayout card = PlusUi.card(this);
        hiddenBanner.addView(card, PlusUi.cardParams(this));
        LinearLayout head = PlusUi.heading(this, tr("Android hid a payment from " + app, "Android ukrył płatność z " + app),
            tr("Android took the notification for a one-time code and hid its content from Plus, so the payment was not read. "
                + "Add it by hand, and let Plus read such notifications: once, with Shizuku or a command.",
                "Android wziął powiadomienie za kod jednorazowy i ukrył jego treść przed Plusem, więc płatność nie została odczytana. "
                + "Dopisz ją ręcznie i pozwól Plusowi czytać takie powiadomienia: raz, przez Shizuku albo polecenie."));
        card.addView(head);
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.VERTICAL);
        actions.setPadding(dp(14), 0, dp(14), dp(14));
        card.addView(actions);
        android.widget.Button allow = PlusUi.button(this, tr("Allow via Shizuku", "Zezwól przez Shizuku"), true, () -> ShizukuGrant.start(this));
        allow.setContentDescription("notification-inbox-hidden-shizuku");
        actions.addView(allow, PlusUi.buttonParams(this));
        android.widget.Button copy = PlusUi.button(this, tr("Copy the command (computer or Termux)", "Kopiuj polecenie (komputer lub Termux)"), false, () -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (clipboard != null) clipboard.setPrimaryClip(ClipData.newPlainText("adb", NotificationFields.allowCommand(this)));
            Toast.makeText(this, tr("Command copied.", "Skopiowano polecenie."), Toast.LENGTH_SHORT).show();
        });
        copy.setContentDescription("notification-inbox-hidden-command");
        actions.addView(copy, PlusUi.buttonParams(this));
    }

    private void updateStatus() {
        if (status == null) return;
        String current = status(this);
        if (!current.contentEquals(status.getText())) status.setText(current);
    }

    private void showDiagnostics() {
        SharedPreferences store = MerchantStore.prefs(this);
        // The checklist first (what to tap), the raw counters below for a bug report.
        String report = ReceiptCheck.report(this, accessGranted(this), AlertProfileListener.connected)
            + tr("\n\nDetails\n", "\n\nSzczegóły\n")
            + "Classic Budget Plus · Android " + android.os.Build.VERSION.RELEASE
            + "\n" + status(this)
            + tr("\nTo review · ", "\nDo przejrzenia · ") + MerchantStore.unread(this)
            + tr("\nReceived automatically since switched on", "\nAutomatyczny odbiór od włączenia")
            + tr("\nNew ", "\nNowe ") + store.getInt("profile_received_NEW", 0) + tr(" · known ", " · znane ") + store.getInt("profile_received_KNOWN", 0)
            + tr(" · skipped ", " · pominięte ") + store.getInt("profile_received_SKIPPED", 0) + tr(" · errors ", " · błędy ") + store.getInt("profile_received_FAILED", 0)
            + tr("\nMatched rule number · ", "\nNumer dopasowanej reguły · ") + store.getString("last_fields", tr("none", "brak"))
            + tr("\nManual check · ", "\nRęczne sprawdzenie · ") + diagnosticRescan(store)
            + recentSkips();
        AlertDialog.Builder dialog = new AlertDialog.Builder(this).setTitle(tr("Notification status", "Stan odbioru")).setMessage(report)
            .setNegativeButton(tr("Cancel", "Anuluj"), null)
            .setPositiveButton(tr("Copy status", "Kopiuj stan odbioru"), (shown, button) -> copyStatus(report));
        dialog.show();
    }

    /** Payment-like notifications that no rule read, newest first: why a payment did not arrive. */
    private String recentSkips() {
        List<String[]> skips = MerchantStore.skips(this);
        if (skips.isEmpty()) return "";
        StringBuilder out = new StringBuilder(tr("\n\nRecently skipped", "\n\nOstatnio pominięte"));
        for (String[] skip : skips) {
            long time;
            try {
                time = Long.parseLong(skip[0]);
            } catch (NumberFormatException malformed) {
                continue;
            }
            out.append("\n").append(formatTime(time)).append(" · ").append(ReceiptCheck.shown(skip[1]));
        }
        return out.toString();
    }

    private static String diagnosticRescan(SharedPreferences store) {
        long date = store.getLong("last_rescan", 0);
        return date == 0 ? tr("not checked yet", "jeszcze nie sprawdzano")
            : formatTime(date) + "\n" + store.getString("last_rescan_result", "");
    }

    private void copyStatus(String report) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (clipboard == null) return;
        clipboard.setPrimaryClip(ClipData.newPlainText("status", report));
        Toast.makeText(this, tr("Status copied.", "Skopiowano stan odbioru."), Toast.LENGTH_SHORT).show();
    }

    static String status(Activity activity) {
        String connection = AlertProfileListener.connected ? tr("The listener is connected.", "Odbiornik jest połączony.")
            : accessGranted(activity) ? tr("Android granted access. The listener is waiting to connect.", "Android przyznał dostęp. Odbiornik czeka na połączenie.")
            : tr("Android has not granted notification access.", "Android nie przyznał dostępu do powiadomień.");
        if (Boolean.FALSE.equals(NotificationFields.sensitiveAllowed(activity))) connection += tr(
            "\nAndroid hides notifications it takes for one-time codes (sometimes bank payments too). To let Plus read them, tap Tools → Allow via Shizuku or run once: "
                + NotificationFields.allowCommand(activity),
            "\nAndroid ukrywa powiadomienia, które bierze za kody jednorazowe (czasem też płatności z banku). Żeby Plus je czytał, stuknij Narzędzia → Zezwól przez Shizuku albo wpisz raz: "
                + NotificationFields.allowCommand(activity));
        SharedPreferences prefs = MerchantStore.prefs(activity);
        long received = prefs.getLong("last_received", 0);
        if (received == 0) return connection + tr("\nNo result for the last notification yet.", "\nBrak wyniku ostatniego powiadomienia.");
        return connection + tr("\nLast received · ", "\nOstatni automatyczny odbiór · ") + formatTime(received)
            + "\n" + ReceiptCheck.shown(prefs.getString("last_result", ""));
    }

    private static String formatTime(long millis) {
        return DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(new Date(millis));
    }

    private static boolean accessGranted(Activity activity) {
        ComponentName component = new ComponentName(activity, AlertProfileListener.class);
        if (android.os.Build.VERSION.SDK_INT >= 27) {
            NotificationManager manager = (NotificationManager) activity.getSystemService(NOTIFICATION_SERVICE);
            return manager != null && manager.isNotificationListenerAccessGranted(component);
        }
        String enabled = Settings.Secure.getString(activity.getContentResolver(), "enabled_notification_listeners");
        if (enabled == null) return false;
        for (String item : enabled.split(":")) if (component.equals(ComponentName.unflattenFromString(item))) return true;
        return false;
    }

    private TextView text(LinearLayout parent, String content) {
        TextView view = new TextView(this);
        view.setText(content);
        view.setTextSize(16);
        int vertical = dp(8);
        view.setPadding(0, vertical, 0, vertical);
        parent.addView(view);
        return view;
    }

    private Button button(LinearLayout parent, String label, String id, View.OnClickListener action) {
        return addButton(parent, new Button(this), label, id, action);
    }

    private Button textButton(LinearLayout parent, String label, String id, View.OnClickListener action) {
        Button button = new Button(this, null, android.R.attr.borderlessButtonStyle);
        button.setAllCaps(false);
        return addButton(parent, button, label, id, action);
    }

    private static Button addButton(LinearLayout parent, Button button, String label, String id, View.OnClickListener action) {
        button.setText(label);
        button.setContentDescription(id);
        button.setOnClickListener(action);
        parent.addView(button);
        return button;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
