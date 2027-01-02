package org.classicbudget.patch;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.HashSet;
import java.util.Set;

/** "Budgeting": the budgeted amounts of a month, their notes and overspending, set on the phone. */
public final class BudgetActivity extends PlusScreen {
    BudgetStore store; String month; LinearLayout root; List<BudgetStore.Row> rows = new ArrayList<BudgetStore.Row>();
    private BudgetGoals goals;
    private BudgetCellActions cellActions;
    BudgetCategoryActions categories;
    Locale amountLocale = Locale.getDefault();
    static final int TEXT = Color.rgb(33, 33, 33), MUTED = Color.rgb(110, 110, 110), SPEND = Color.rgb(196, 64, 48);

    static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
    int px(int dp) { return Math.round(dp * getResources().getDisplayMetrics().density); }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        PlusEdition.mark(this);
        setTitle(tr("Budgeting", "Budżetowanie"));
        Calendar now = Calendar.getInstance();
        month = state != null && state.getString("month") != null ? state.getString("month") : BudgetStore.monthKey(now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1);
        ScrollView scroll = new MonthSwipe(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(px(16), px(8), px(16), px(24));
        scroll.addView(root);
        scroll.setBackgroundColor(Color.WHITE);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        if (SyncStatusActivity.available(this)) page.addView(new SyncNoticeView(this));
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(page);
        whenBudgetFree(root, true, this::open);
    }

    private boolean resumed;

    private void open() {
        try { store = BudgetStore.open(this); } catch (Exception e) { message(e.getMessage()); return; }
        String currencyLanguage = store.value("curLocaleLang");
        String currencyCountry = store.value("curLocaleCountry");
        if (currencyLanguage != null && !currencyLanguage.isEmpty()) {
            amountLocale = new Locale(currencyLanguage, currencyCountry == null ? "" : currencyCountry);
        }
        goals = new BudgetGoals(this);
        cellActions = new BudgetCellActions(this, goals);
        categories = new BudgetCategoryActions(this);
        render();
        if (resumed) follow();   // opened after a sync let the budget go: onResume was here before
    }

    /** Index reading runs in BudgetIndexService; this screen only shows its progress. */
    final android.os.Handler poll = new android.os.Handler();
    ProgressDialog indexDialog;
    TextView indexStatus;
    boolean waitingForManualResult;

    final Runnable watch = new Runnable() {
        public void run() {
            showIndexState();
            showSyncState();
            showNewData();
            // Not more often: constant redraws also keep accessibility tools from ever seeing an idle screen.
            poll.postDelayed(this, 1500);
        }
    };

    @Override protected void onResume() {
        super.onResume();
        resumed = true;
        if (store != null) follow();
    }

    private void follow() {
        // First visit of a budget whose index was never completed: read it in the background.
        if (!BudgetIndexService.running && !BudgetIndexService.complete(this, store.budgetFolder, store.dataFolder))
            BudgetIndexService.start(this, store.budgetFolder, store.dataFolder, true);
        poll.post(watch);
    }

    @Override protected void onPause() {
        super.onPause();
        resumed = false;
        poll.removeCallbacks(watch);
        if (indexDialog != null) {
            indexDialog.dismiss();
            indexDialog = null;
        }
        getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    void showIndexState() {
        boolean running = BudgetIndexService.running;
        String progress = BudgetIndexService.total == 0 ? "" : " " + BudgetIndexService.done + "/" + BudgetIndexService.total;
        if (indexStatus != null) {
            String text;
            if (running) text = tr("Budget notes: reading in the background", "Notatki budżetu: czytam w tle") + progress;
            else if (store != null && !BudgetIndexService.complete(this, store.budgetFolder, store.dataFolder))
                text = tr("Budget notes: not finished", "Notatki budżetu: niedokończone");
            else text = tr("Budget notes: ready", "Notatki budżetu: gotowe");
            if (!text.contentEquals(indexStatus.getText())) indexStatus.setText(text);
        }
        if (running && waitingForManualResult) {
            if (indexDialog == null) {
                indexDialog = new ProgressDialog(this, PlusTheme.alertTheme(this));
                PlusTheme.prepareDialog(indexDialog.getWindow(), this);
                indexDialog.setCancelable(false);
                indexDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                indexDialog.setButton(ProgressDialog.BUTTON_NEGATIVE, tr("Stop", "Przerwij"), (d, w) -> BudgetIndexService.stop(this));
                // Hide: reading goes on in the background (notification and the status line show it).
                indexDialog.setButton(ProgressDialog.BUTTON_POSITIVE, tr("Hide", "Ukryj"), (d, w) -> {
                    waitingForManualResult = false;
                    indexDialog = null;
                    getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                });
                indexDialog.show();
                PlusUi.id(indexDialog.getButton(ProgressDialog.BUTTON_POSITIVE), "budget-index-hide");
                PlusUi.id(indexDialog.getButton(ProgressDialog.BUTTON_NEGATIVE), "budget-index-stop");
                // A long first read: keep the screen on while this dialog is visible.
                getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
            indexDialog.setMessage(BudgetIndexService.stage == 1
                    ? tr("Retrying files that did not load…", "Ponawiam pliki, których nie udało się odczytać…")
                    : tr("Reading budget files… (continues if you leave this screen)", "Czytam pliki budżetu… (działa dalej, gdy wyjdziesz z ekranu)"));
            indexDialog.setMax(Math.max(1, BudgetIndexService.total));
            indexDialog.setProgress(BudgetIndexService.done);
        }
        if (!running && waitingForManualResult && BudgetIndexService.result != null) {
            waitingForManualResult = false;
            if (indexDialog != null) {
                indexDialog.dismiss();
                indexDialog = null;
            }
            getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            render();
            new PlusTheme.Alert(this).setMessage(BudgetIndexService.result).setPositiveButton("OK", null).show();
        }
    }

    /** Time of the last write to the budget database this table has seen. */
    private long seen;

    private long written() {
        String path = store.db.getPath();
        return Math.max(new java.io.File(path).lastModified(), new java.io.File(path + "-wal").lastModified());
    }

    /** Amounts that came with a sync, also while this screen was in the background, without leaving it and coming back. */
    private void showNewData() {
        if (saving > 0 || reading) return;
        long now = written(), quiet = System.currentTimeMillis() - now;
        // A sync writes many times: read once, after it.
        if (now == seen || quiet >= 0 && quiet < 1000) return;
        seen = now;
        reading = true;
        final String at = month;
        WORKER.execute(() -> {
            BudgetStore.Table table = null;
            String text = null;
            try {
                table = store.table(at);
                text = state(table.rows, table.math);
            } catch (RuntimeException closed) {
                // The original adapter may close while the user switches or resets the budget.
            }
            final BudgetStore.Table fresh = table;
            final String shown = text;
            poll.post(() -> {
                reading = false;
                if (fresh != null && saving == 0 && at.equals(month) && !isDestroyed() && !shown.equals(drawn)) draw(fresh);
            });
        });
    }

    // ---- saving: the screen keeps answering while the budget is written --------------------------

    /** Writes of the budget one after another, also when the screen is left or the phone is turned meanwhile. */
    private static final java.util.concurrent.ExecutorService WORKER = java.util.concurrent.Executors.newSingleThreadExecutor();
    private int saving;
    private boolean reading;
    private Runnable afterSaving;
    /** The lines of the table by category GUID. */
    private final java.util.Map<String, LinearLayout> lines = new java.util.HashMap<String, LinearLayout>();

    /** Runs [action] now, or after the save that is still running: a window needs the amounts that save leaves. */
    void settled(Runnable action) {
        if (saving == 0) action.run();
        else afterSaving = action;
    }

    /** The same for a window of one category, with its fresh row. */
    void settled(BudgetStore.Row row, BudgetCellActions.Chosen window) {
        if (saving == 0) { window.accept(row); return; }
        afterSaving = () -> {
            for (BudgetStore.Row now : rows) if (now.categoryGuid.equals(row.categoryGuid)) { window.accept(now); return; }
        };
    }

    /** The new amounts of the changed lines at once; the sums follow when the save is done. */
    private void preview(List<BudgetStore.Change> changes) {
        for (BudgetStore.Change change : changes) {
            LinearLayout line = lines.get(change.row.categoryGuid);
            if (line == null || change.amount == change.row.budgeted) continue;
            long left = change.row.balance - change.row.budgeted + change.amount;
            TextView cell = (TextView) line.getChildAt(1), balance = (TextView) line.getChildAt(3);
            cell.setText(shown(change.amount));
            fitAmount(cell, columns[1]);
            balance.setText(shown(left));
            balance.setTextColor(left < 0 ? SPEND : TEXT);
            fitAmount(balance, columns[3]);
        }
    }

    interface Written { void done(int cells); }

    /** Everything the table shows, to redraw only when it changed. */
    private String drawn;

    private String state(List<BudgetStore.Row> rows, BudgetMath.Result math) {
        StringBuilder all = new StringBuilder();
        all.append(math.previousAvailable).append(' ').append(math.carriedFromPrevious).append(' ').append(math.incomeForMonth()).append(' ')
            .append(math.budgeted).append(' ').append(math.available).append(' ').append(BudgetMath.get(math.balance, BudgetMath.UNCATEGORIZED));
        for (BudgetStore.Row r : rows) all.append('\n').append(r.categoryGuid).append(' ').append(r.version).append(' ').append(r.budgeted).append(' ')
            .append(r.activity).append(' ').append(r.balance).append(' ').append(r.confined).append(' ').append(r.group).append('/').append(r.name);
        return all.toString();
    }

    static final int TRANSACTIONS = 1;

    /** Back from the transactions of a category: one of them may have been edited there. */
    @Override protected void onActivityResult(int request, int result, android.content.Intent data) {
        super.onActivityResult(request, result, data);
        if (request == TRANSACTIONS && store != null) render();
    }

    @Override protected void onSaveInstanceState(Bundle state) { super.onSaveInstanceState(state); state.putString("month", month); }

    void message(String text) {
        root.removeAllViews();
        root.addView(label(text, 15, TEXT, false));
    }

    TextView label(String text, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(text); t.setTextSize(sp); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, px(4), 0, px(4));
        return t;
    }

    Button button(String text, String desc, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(text); PlusUi.id(b, desc); b.setAllCaps(false); b.setOnClickListener(click);
        return b;
    }

    TextView syncStatus;

    void showSyncState() {
        if (store == null || syncStatus == null) return;
        if (SyncStatusActivity.available(this)) {
            syncStatus.setVisibility(View.GONE);
            return;
        }
        int unsent;
        try {
            unsent = store.unsent();
        } catch (IllegalStateException closed) {
            // The original adapter may close while the user switches or resets the budget.
            return;
        }
        String text = unsent == 0 ? tr("✓ All changes sent", "✓ Wszystkie zmiany wysłane")
            : tr("↑ Waiting to be sent: ", "↑ Czeka na wysłanie: ") + unsent;
        // Update only this label when it changes; do not redraw the table or interrupt an open dialog.
        if (!text.contentEquals(syncStatus.getText())) {
            syncStatus.setText(text);
            syncStatus.setTextColor(unsent == 0 ? MUTED : PENDING);
            syncStatus.setBackground(new android.graphics.drawable.InsetDrawable(
                shape(unsent == 0 ? Color.TRANSPARENT : PENDING_BG, 0, 12), 0, px(4), 0, px(4)));
            // After setBackground: an InsetDrawable replaces the view padding with its insets.
            syncStatus.setPadding(px(12), px(8), px(12), px(8));
            PlusUi.id(syncStatus, "budget-unsent:" + unsent);
        }
    }

    /**
     * 092 "Hide amounts": the same local switch as in Reports (cb-plus-reports / hide_amounts), so one
     * tap hides money on both Plus screens. Only the screen changes; the edit dialog of a category still
     * shows real amounts, because there the user types a number on purpose.
     */
    static final String HIDE_PREFS = "cb-plus-reports", HIDE_KEY = "hide_amounts";
    boolean hideAmounts;

    boolean amountsHidden() { return getSharedPreferences(HIDE_PREFS, 0).getBoolean(HIDE_KEY, false); }

    /** Amount as shown on the budget screen: "•••" while hidden. */
    String shown(long cents) { return hideAmounts ? "•••" : cash(cents); }

    String cash(long cents) {
        NumberFormat f = NumberFormat.getNumberInstance(amountLocale);
        f.setMinimumFractionDigits(2); f.setMaximumFractionDigits(2);
        return f.format(BigDecimal.valueOf(cents, 2));
    }

    String monthLabel(String key) {
        Calendar c = Calendar.getInstance();
        c.set(Integer.parseInt(key.substring(0, 4)), Integer.parseInt(key.substring(5, 7)) - 1, 1);
        return new java.text.SimpleDateFormat("LLLL yyyy", PlusLang.textLocale()).format(c.getTime());
    }

    static final int LINE = Color.rgb(224, 228, 231), GROUP_BG = Color.rgb(242, 245, 247), CELL_BG = Color.rgb(238, 243, 246);
    static final int POSITIVE = Color.rgb(46, 125, 50), DANGER_BG = Color.rgb(252, 232, 230);
    /** Waiting to be sent: amber, not red (nothing is wrong yet). */
    static final int PENDING = Color.rgb(150, 82, 0), PENDING_BG = Color.rgb(255, 238, 209);

    /** Rounded outline or fill used by the compact controls and the negative-balance pill. */
    android.graphics.drawable.GradientDrawable shape(int fill, int stroke, int radiusDp) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(px(radiusDp));
        if (stroke != 0) d.setStroke(px(1), stroke);
        return d;
    }

    /** Small outlined action; keeps a 48dp touch height while drawing a smaller pill. */
    TextView chip(String text, String desc, View.OnClickListener click) {
        TextView c = label(text, 13, Color.rgb(20, 66, 79), false);
        PlusUi.id(c, desc);
        c.setOnClickListener(click);
        c.setSingleLine(true);
        c.setGravity(Gravity.CENTER);
        c.setBackground(new android.graphics.drawable.InsetDrawable(shape(Color.WHITE, Color.rgb(160, 176, 184), 16), 0, px(6), 0, px(6)));
        // After setBackground: an InsetDrawable replaces the view padding with its insets.
        c.setPadding(px(14), px(6), px(14), px(6));
        c.setMinHeight(px(48));
        return c;
    }

    /** What a screen reader says for a lone amount in the table; a hidden amount stays hidden. */
    String spoken(String name, String column, long amount) {
        return name + ", " + column + ": " + (hideAmounts ? tr("amount hidden", "kwota ukryta") : cash(amount));
    }

    /** Borderless arrow for month navigation (no grey legacy button). */
    TextView arrow(String text, String desc, View.OnClickListener click) {
        TextView a = label(text, 22, Color.rgb(20, 66, 79), false);
        PlusUi.id(a, desc);
        a.setOnClickListener(click);
        a.setGravity(Gravity.CENTER);
        a.setMinWidth(px(48));
        a.setMinHeight(px(48));
        return a;
    }

    View divider() {
        View d = new View(this);
        d.setBackgroundColor(LINE);
        d.setLayoutParams(new LinearLayout.LayoutParams(-1, Math.max(1, px(1) / 2)));
        return d;
    }

    /** One line of the desktop-style month header: label left, amount right. */
    LinearLayout headerLine(String name, long shown, boolean plus, String desc, long raw, boolean total) {
        LinearLayout l = new LinearLayout(this);
        l.setGravity(Gravity.CENTER_VERTICAL);
        int size = total ? 16 : 13;
        TextView n = label(name, size, total ? TEXT : MUTED, total);
        if (!total) n.setPadding(0, px(1), 0, px(1));
        String value = hideAmounts ? "•••" : (plus && shown > 0 ? "+" : "") + cash(shown);
        int color = total ? (shown < 0 ? SPEND : POSITIVE) : MUTED;
        TextView v = label(value, size, color, total);
        v.setGravity(Gravity.END);
        v.setSingleLine(true);
        if (!total) v.setPadding(0, px(1), 0, px(1));
        // Raw value (as computed, sign included) for tests; the screen shows desktop signs.
        PlusUi.id(v, desc + ":" + raw);
        l.addView(n, new LinearLayout.LayoutParams(0, -2, 1));
        l.addView(v, new LinearLayout.LayoutParams(-2, -2));
        return l;
    }

    String monthShort(String key) {
        Calendar c = Calendar.getInstance();
        c.set(Integer.parseInt(key.substring(0, 4)), Integer.parseInt(key.substring(5, 7)) - 1, 1);
        return new java.text.SimpleDateFormat("LLL", PlusLang.textLocale()).format(c.getTime());
    }

    void render() {
        // The end of the save draws the table, with the month chosen by then.
        if (saving > 0) return;
        whenBudgetFree(root, true, () -> {
            if (saving > 0) return;
            seen = written();
            draw(store.table(month));
        });
        // The table of another month must not take a tap while the new one waits.
        if (waitsForBudget()) for (int i = root.getChildCount() - 1; i > 0; i--) root.removeViewAt(i);
    }

    private void draw(BudgetStore.Table table) {
        hideAmounts = amountsHidden();
        root.removeAllViews();
        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER_VERTICAL);
        TextView before = arrow("‹", "budget-prev", v -> { month = BudgetStore.shift(month, -1); render(); });
        before.setContentDescription(tr("Previous month", "Poprzedni miesiąc"));
        nav.addView(before);
        TextView title = label(monthLabel(month) + " ▾", 18, TEXT, true);
        title.setGravity(Gravity.CENTER); PlusUi.id(title, "budget-month:" + month);
        title.setMinHeight(px(48));
        title.setContentDescription(monthLabel(month) + ", " + tr("choose a month", "wybierz miesiąc"));
        title.setOnClickListener(v -> settled(() -> new BudgetMonthPicker(this).show()));
        nav.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        TextView after = arrow("›", "budget-next", v -> { month = BudgetStore.shift(month, 1); render(); });
        after.setContentDescription(tr("Next month", "Następny miesiąc"));
        nav.addView(after);
        root.addView(nav);
        // Sync state right under the month (076): changes leave only with a sync, so it must be visible.
        syncStatus = label("", 12, MUTED, false);
        syncStatus.setGravity(Gravity.CENTER);
        syncStatus.setMinHeight(px(40));
        syncStatus.setOnClickListener(v -> syncInfo());
        LinearLayout.LayoutParams centred = new LinearLayout.LayoutParams(-2, -2);
        centred.gravity = Gravity.CENTER_HORIZONTAL;
        root.addView(syncStatus, centred);
        showSyncState();

        rows = table.rows;
        lines.clear();
        BudgetMath.Result math = table.math;
        drawn = state(rows, math);
        String previous = monthShort(BudgetStore.shift(month, -1)), current = monthShort(month);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(px(12), px(6), px(12), px(8));
        card.setBackground(shape(GROUP_BG, 0, 10));
        card.addView(headerLine((math.previousAvailable < 0 ? tr("Overbudgeted in ", "Przebudżetowano w ") : tr("Not budgeted in ", "Nie zabudżetowano w ")) + previous,
            math.previousAvailable, false, "budget-header-previous", math.previousAvailable, false));
        card.addView(headerLine(tr("Overspent in ", "Przekroczenia w ") + previous, math.carriedFromPrevious, false, "budget-header-overspent", math.carriedFromPrevious, false));
        card.addView(headerLine(tr("Income for ", "Przychody w ") + current, math.incomeForMonth(), true, "budget-header-income", math.incomeForMonth(), false));
        card.addView(headerLine(tr("Budgeted in ", "Zabudżetowano w ") + current, -math.budgeted, false, "budget-header-budgeted", math.budgeted, false));
        card.addView(divider());
        LinearLayout total = headerLine(math.available < 0 ? tr("Overbudgeted", "Przebudżetowano") : tr("To be budgeted", "Do zabudżetowania"),
            math.available, false, "budget-available", math.available, true);
        total.setPadding(0, px(4), 0, 0);
        card.addView(total);
        root.addView(card);

        LinearLayout actions = new LinearLayout(this);
        actions.setPadding(0, px(4), 0, 0);
        LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(-2, -2);
        gap.setMarginEnd(px(8));
        actions.addView(chip(tr("Quick budget", "Szybki budżet"), "budget-quick", v -> settled(this::quick)), gap);
        actions.addView(chip(tr("Zero month", "Wyzeruj"), "budget-zero", v -> settled(() -> confirm(BudgetStore.ZERO))), gap);
        actions.addView(chip(tr("Available → 0", "Dostępne → 0"), "budget-balance-zero", v -> settled(() -> confirm(BudgetStore.BALANCE_ZERO))), gap);
        actions.addView(chip(tr("Goals", "Cele"), "budget-goals", v -> settled(goals::show)), gap);
        actions.addView(chip(tr("Categories", "Kategorie"), "budget-categories", v -> settled(categories::menu)), gap);
        actions.addView(chip(hideAmounts ? tr("Show amounts", "Pokaż kwoty") : tr("Hide amounts", "Ukryj kwoty"), "budget-hide-amounts", v -> {
            getSharedPreferences(HIDE_PREFS, 0).edit().putBoolean(HIDE_KEY, !hideAmounts).apply();
            render();
        }), gap);
        android.widget.HorizontalScrollView actionScroll = new android.widget.HorizontalScrollView(this);
        actionScroll.setHorizontalScrollBarEnabled(false);
        actionScroll.addView(actions);
        chips = actionScroll;
        root.addView(actionScroll);
        if (undoHere()) root.addView(undoBar());

        String warning = table.blocked;
        if (warning != null && !BudgetNotes.monthKnown(this, store.dataFolder, month)) root.addView(label(warning, 13, SPEND, false));

        java.util.Map<String, long[]> groups = new java.util.LinkedHashMap<String, long[]>();
        for (BudgetStore.Row r : rows) {
            long[] sum = groups.get(r.group);
            if (sum == null) groups.put(r.group, sum = new long[3]);
            sum[0] += r.budgeted; sum[1] += r.activity; sum[2] += r.balance;
        }
        measureColumns(groups);
        final Set<String> folded = folded(), all = new HashSet<String>();
        java.util.Map<String, Integer> negative = new java.util.HashMap<String, Integer>();
        for (BudgetStore.Row r : rows) {
            all.add(r.groupGuid);
            if (r.balance < 0) negative.put(r.groupGuid, (negative.containsKey(r.groupGuid) ? negative.get(r.groupGuid) : 0) + 1);
        }
        final boolean allFolded = !all.isEmpty() && folded.containsAll(all);
        LinearLayout header = line((allFolded ? "▸ " : "▾ ") + tr("Category", "Kategoria"), tr("Budgeted", "Budżet"), tr("Activity", "Wydatki"), tr("Available", "Dostępne"), true);
        for (int i = 0; i < header.getChildCount(); i++) ((TextView) header.getChildAt(i)).setTextColor(MUTED);
        header.setMinimumHeight(px(40));
        // The mark of one group, for all of them.
        TextView foldAll = (TextView) header.getChildAt(0);
        foldAll.setMinHeight(px(40));
        foldAll.setGravity(Gravity.CENTER_VERTICAL);
        foldAll.setContentDescription(allFolded ? tr("Expand all groups", "Rozwiń wszystkie grupy") : tr("Collapse all groups", "Zwiń wszystkie grupy"));
        foldAll.setOnClickListener(v -> saveFolded(allFolded ? new HashSet<String>() : all));
        PlusUi.id(foldAll, "budget-fold-all");
        root.addView(header);
        long budgeted = 0, activity = 0, available = 0; String group = null;
        for (final BudgetStore.Row r : rows) {
            if (!r.group.equals(group)) {
                group = r.group;
                long[] sum = groups.get(group);
                final boolean closed = folded.contains(r.groupGuid);
                int minus = closed && negative.containsKey(r.groupGuid) ? negative.get(r.groupGuid) : 0;
                LinearLayout g = line((closed ? "▸ " : "▾ ") + group, shown(sum[0]), shown(sum[1]), shown(sum[2]), true);
                g.setBackgroundColor(GROUP_BG);
                g.setMinimumHeight(px(40));
                PlusUi.id(g, "budget-group:" + group);
                final String groupGuid = r.groupGuid, groupName = r.group;
                g.setOnClickListener(v -> fold(groupGuid, !closed));
                g.setOnLongClickListener(v -> { settled(() -> categories.group(groupGuid, groupName)); return true; });
                g.getChildAt(0).setContentDescription(group + ", " + (closed ? tr("collapsed", "zwinięta") : tr("expanded", "rozwinięta"))
                    + (minus == 0 ? "" : ", " + minus + tr(" overspent", " na minusie")));
                if (minus > 0) minusUnder((TextView) g.getChildAt(0), minus);
                ((TextView) g.getChildAt(3)).setTextColor(sum[2] < 0 ? SPEND : TEXT);
                LinearLayout.LayoutParams top = new LinearLayout.LayoutParams(-1, -2);
                top.topMargin = px(8);
                root.addView(g, top);
            }
            budgeted += r.budgeted; activity += r.activity; available += r.balance;
            if (folded.contains(r.groupGuid)) continue;
            LinearLayout line = line(r.name, shown(r.budgeted), shown(r.activity), shown(r.balance), false);
            TextView balance = (TextView) line.getChildAt(3);
            if (r.balance < 0) {
                pill(balance);
                if (r.confined) balance.setText(shown(r.balance) + " →");
                fitAmount(balance, columns[3]);
                balance.setOnClickListener(v -> settled(r, cellActions::overspending));
            } else balance.setOnClickListener(v -> settled(r, this::edit));
            PlusUi.id(balance, "budget-balance:" + r.categoryGuid + ":" + r.balance);
            PlusUi.id(line, "budget-row:" + r.categoryGuid);
            lines.put(r.categoryGuid, line);
            PlusUi.id(line.getChildAt(1), "budget-cell:" + r.categoryGuid);
            line.getChildAt(1).setContentDescription(spoken(r.name, tr("budgeted", "zabudżetowano"), r.budgeted));
            line.getChildAt(1).setOnClickListener(v -> settled(r, this::edit));
            PlusUi.id(line.getChildAt(0), "budget-category-options:" + r.categoryGuid);
            line.getChildAt(0).setOnClickListener(v -> settled(r, cellActions::show));
            PlusUi.id(line.getChildAt(2), "budget-activity:" + r.categoryGuid);
            line.getChildAt(2).setContentDescription(spoken(r.name, tr("activity", "wydatki"), r.activity));
            line.getChildAt(2).setOnClickListener(v -> settled(r, cellActions::activity));
            balance.setContentDescription(spoken(r.name, tr("available", "dostępne"), r.balance));
            root.addView(line);
            root.addView(divider());
        }
        long uncategorized = BudgetMath.get(math.balance, BudgetMath.UNCATEGORIZED);
        if (uncategorized != 0) {
            LinearLayout none = line(tr("Uncategorized transactions", "Transakcje bez kategorii"), "", "", shown(uncategorized), false);
            // Nothing to budget here: no field, a tap lists the transactions that wait for a category.
            none.getChildAt(1).setBackground(null);
            none.setOnClickListener(v -> settled(cellActions::uncategorized));
            PlusUi.id(none, "budget-uncategorized");
            root.addView(none);
        }
        root.addView(line(tr("Total", "Razem"), shown(budgeted), shown(activity), shown(available), true));

        // The note index is a rare, technical matter: one small line with an explanation, at the bottom.
        LinearLayout index = new LinearLayout(this);
        index.setGravity(Gravity.CENTER_VERTICAL);
        index.setMinimumHeight(px(48));
        PlusUi.id(index, "budget-index-info");
        index.setOnClickListener(v -> indexInfo());
        indexStatus = label("", 12, MUTED, false);
        PlusUi.id(indexStatus, "budget-index-status");
        index.addView(indexStatus, new LinearLayout.LayoutParams(0, -2, 1));
        index.addView(label("ⓘ", 16, MUTED, false));
        root.addView(index);
        showIndexState();
        if (PlusEdition.TEST_ONLY) root.addView(label(tr("Experimental, TEST and COPY budgets only. Changes go to the desktop like its own budget edits; amounts follow YNAB 4 desktop rules.",
            "Eksperymentalne, tylko budżety TEST i COPY. Zmiany trafiają do komputera jak jego własne; kwoty liczone regułami YNAB 4."), 11, MUTED, false));
    }

    /** Negative Available as a red pill, like the original budget screen. */
    void pill(TextView t) {
        t.setTextColor(SPEND);
        t.setBackground(new android.graphics.drawable.InsetDrawable(shape(DANGER_BG, 0, 12), px(4), px(8), 0, px(8)));
        t.setPadding(px(8), px(10), px(6), px(10));
    }

    /** The row of month actions: a swipe there moves the row, not the month. */
    private View chips;

    /** A sideways swipe over the table opens the neighbouring month; the arrows stay for everybody who does not swipe. */
    private final class MonthSwipe extends ScrollView {
        private float x, y;
        private int top;
        private boolean watching, swiping;

        MonthSwipe(android.content.Context context) { super(context); }

        @Override public boolean dispatchTouchEvent(android.view.MotionEvent event) {
            float dx = event.getX() - x, dy = event.getY() - y;
            switch (event.getActionMasked()) {
                case android.view.MotionEvent.ACTION_DOWN:
                    x = event.getX(); y = event.getY(); top = getScrollY();
                    swiping = false;
                    android.graphics.Rect row = new android.graphics.Rect();
                    watching = store != null && !(chips != null && chips.getGlobalVisibleRect(row) && row.contains((int) event.getRawX(), (int) event.getRawY()));
                    break;
                case android.view.MotionEvent.ACTION_POINTER_DOWN:
                    watching = false;
                    break;
                case android.view.MotionEvent.ACTION_MOVE:
                    // Clearly sideways and the list has not started to scroll.
                    if (watching && !swiping && Math.abs(dx) > px(32) && Math.abs(dx) > 2 * Math.abs(dy) && Math.abs(getScrollY() - top) < px(8)) {
                        swiping = true;
                        android.view.MotionEvent cancel = android.view.MotionEvent.obtain(event);
                        cancel.setAction(android.view.MotionEvent.ACTION_CANCEL);
                        super.dispatchTouchEvent(cancel);
                        cancel.recycle();
                    }
                    break;
                case android.view.MotionEvent.ACTION_UP:
                    if (swiping && Math.abs(dx) > px(72)) {
                        month = BudgetStore.shift(month, dx < 0 ? 1 : -1);
                        render();
                    }
                    break;
            }
            return swiping || super.dispatchTouchEvent(event);
        }
    }

    // ---- folded groups: a choice of this phone, by group GUID --------------------------------

    private String foldedKey() { return "folded-groups:" + budgetKey(); }

    Set<String> folded() {
        return new HashSet<String>(getSharedPreferences("cb-budget-choices", MODE_PRIVATE)
            .getStringSet(foldedKey(), java.util.Collections.<String>emptySet()));
    }

    void saveFolded(Set<String> groups) {
        getSharedPreferences("cb-budget-choices", MODE_PRIVATE).edit().putStringSet(foldedKey(), groups).apply();
        render();
    }

    void fold(String groupGuid, boolean close) {
        Set<String> groups = folded();
        if (close ? groups.add(groupGuid) : groups.remove(groupGuid)) saveFolded(groups);
    }

    /** "2 na minusie" under the name of a folded group: overspending stays visible. */
    private void minusUnder(TextView name, int count) {
        android.text.SpannableStringBuilder text = new android.text.SpannableStringBuilder(name.getText()).append("\n");
        int start = text.length();
        text.append(count + tr(" overspent", " na minusie"));
        text.setSpan(new android.text.style.RelativeSizeSpan(.85f), start, text.length(), 0);
        text.setSpan(new android.text.style.ForegroundColorSpan(SPEND), start, text.length(), 0);
        name.setSingleLine(false);
        name.setMaxLines(3);
        name.setText(text);
    }

    /** Width of the name and of the three amount columns in this month. */
    private int[] columns;

    private float textWidth(String text, int sp, boolean bold) {
        TextView t = label(text, sp, TEXT, bold);
        return t.getPaint().measureText(text);
    }

    /** Amounts take only the width of the longest one; the rest belongs to the names, which used to end after a dozen letters. */
    private void measureColumns(java.util.Map<String, long[]> groups) {
        String[] titles = {tr("Budgeted", "Budżet"), tr("Activity", "Wydatki"), tr("Available", "Dostępne")};
        // Paddings of the cells in line() and pill().
        int[] padding = {px(14), px(8), px(14)};
        float[] widest = new float[3];
        long[] total = new long[3];
        float name = 0;
        for (int i = 0; i < 3; i++) widest[i] = textWidth(titles[i], 13, true) + padding[i];
        for (java.util.Map.Entry<String, long[]> group : groups.entrySet()) {
            name = Math.max(name, textWidth("▾ " + group.getKey(), 14, true));
            for (int i = 0; i < 3; i++) {
                total[i] += group.getValue()[i];
                widest[i] = Math.max(widest[i], textWidth(shown(group.getValue()[i]), 13, true) + padding[i]);
            }
        }
        for (int i = 0; i < 3; i++) widest[i] = Math.max(widest[i], textWidth(shown(total[i]), 13, true) + padding[i]);
        for (BudgetStore.Row r : rows) {
            name = Math.max(name, textWidth(r.name, 14, false));
            widest[0] = Math.max(widest[0], textWidth(shown(r.budgeted), 13, false) + padding[0]);
            widest[1] = Math.max(widest[1], textWidth(shown(r.activity), 13, false) + padding[1]);
            widest[2] = Math.max(widest[2], r.balance < 0
                ? textWidth(shown(r.balance) + (r.confined ? " →" : ""), 13, false) + px(18)
                : textWidth(shown(r.balance), 13, false) + padding[2]);
        }
        columns = new int[4];
        int all = px(getResources().getConfiguration().screenWidthDp - 32), left = all;
        for (int i = 0; i < 3; i++) left -= columns[i + 1] = Math.max(px(48), (int) Math.ceil(widest[i]) + 1);
        // Room that no name needs goes back to the amounts (short names, tablet, landscape).
        int spare = left - (int) Math.ceil(name) - px(13);
        if (spare > 0) for (int i = 1; i < 4; i++) { columns[i] += spare / 3; left -= spare / 3; }
        columns[0] = left;
        // Very wide amounts: a name keeps three tenths, the amounts share the rest and only those too long get smaller.
        if (left < all * 3 / 10) {
            int name3 = all * 3 / 10, sum = columns[1] + columns[2] + columns[3];
            for (int i = 1; i < 4; i++) columns[i] = columns[i] * (all - name3) / sum;
            columns[0] = name3;
        }
    }

    /** A smaller text instead of a cut one: "-987 654,00" without its beginning reads as another amount. */
    void fitAmount(TextView t, int width) {
        t.setTextSize(13);
        int room = width - t.getPaddingLeft() - t.getPaddingRight();
        String text = t.getText().toString();
        if (t.getPaint().measureText(text) <= room) return;
        t.measure(0, 0);
        t.setMinHeight(t.getMeasuredHeight());
        t.setGravity(t.getGravity() & Gravity.RELATIVE_HORIZONTAL_GRAVITY_MASK | Gravity.CENTER_VERTICAL);
        for (float size = 12.5f; size >= 7 && t.getPaint().measureText(text) > room; size -= .5f) t.setTextSize(size);
    }

    /** The whole name in one line, else in two smaller ones: the row stays as high as its amount cell. */
    private void fitName(TextView n, String name, int width) {
        n.setPadding(n.getPaddingLeft(), px(2), px(4), px(2));
        n.setEllipsize(android.text.TextUtils.TruncateAt.END);
        int room = width - n.getPaddingLeft() - n.getPaddingRight();
        if (n.getPaint().measureText(name) <= room) { n.setSingleLine(true); return; }
        n.setMaxLines(2);
        n.setIncludeFontPadding(false);
        // Broken after a hyphen when that fits, else wherever Android cuts the word.
        for (String text : new String[]{BudgetUi.breaking(name), name}) {
            n.setText(text);
            for (int size = 13; size >= 12; size--) {
                n.setTextSize(size);
                if (new android.text.StaticLayout(text, n.getPaint(), Math.max(1, room), android.text.Layout.Alignment.ALIGN_NORMAL, 1, 0, false).getLineCount() <= 2) return;
            }
        }
    }

    LinearLayout line(String name, String budgeted, String activity, String balance, boolean bold) {
        LinearLayout l = new LinearLayout(this);
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.setMinimumHeight(px(44));
        TextView n = label(name, 14, TEXT, bold);
        n.setPadding(px(bold ? 4 : 8), 0, 0, 0);
        fitName(n, name, columns[0]);
        TextView b = label(budgeted, 14, TEXT, bold);
        b.setGravity(Gravity.END);
        if (!bold) b.setBackground(new android.graphics.drawable.InsetDrawable(shape(CELL_BG, 0, 6), 0, px(4), 0, px(4)));
        // After setBackground: an InsetDrawable replaces the view padding with its insets.
        b.setPadding(px(6), px(10), px(8), px(10));
        TextView a = label(activity, 14, MUTED, bold);
        a.setGravity(Gravity.END);
        TextView v = label(balance, 14, TEXT, bold);
        v.setGravity(Gravity.END);
        a.setPadding(px(8), px(4), 0, px(4));
        v.setPadding(px(10), px(4), px(4), px(4));
        l.addView(n, new LinearLayout.LayoutParams(0, -2, 1));
        TextView[] amounts = {b, a, v};
        for (int i = 0; i < 3; i++) {
            amounts[i].setSingleLine(true);
            fitAmount(amounts[i], columns[i + 1]);
            l.addView(amounts[i], new LinearLayout.LayoutParams(columns[i + 1], -2));
        }
        return l;
    }

    /** A typed amount in cents, with the separators of this budget: "1,200" is 1200 in dollars and 1.20 in zlotys. */
    long parse(String text) throws NumberFormatException {
        return TypedAmount.cents(text, amountLocale);
    }

    /** The category under this one in the table, without the folded groups; null at the end. */
    BudgetStore.Row below(BudgetStore.Row row) {
        Set<String> folded = folded();
        boolean found = false;
        for (BudgetStore.Row r : rows) {
            if (found && !folded.contains(r.groupGuid)) return r;
            if (r.categoryGuid.equals(row.categoryGuid)) found = true;
        }
        return null;
    }

    void edit(final BudgetStore.Row r) {
        edit(r, r.budgeted);
    }

    void edit(final BudgetStore.Row r, long amount) {
        String why = store.blocked(month, r);
        if (why != null) { refused(r.name, why); return; }
        cellActions.amountWindow(r, amount);
    }

    static String operation(int mode) {
        switch (mode) {
            case BudgetStore.ZERO: return tr("Zero month", "Wyzeruj");
            case BudgetStore.BALANCE_ZERO: return tr("Available → 0", "Dostępne → 0");
            case BudgetStore.BUDGETED_LAST_MONTH: return tr("Budgeted last month", "Budżet z poprzedniego miesiąca");
            case BudgetStore.SPENT_LAST_MONTH: return tr("Spent last month", "Wydatki z poprzedniego miesiąca");
            case BudgetStore.AVERAGE_BUDGETED: return tr("Average budgeted (3 months)", "Średni budżet (3 miesiące)");
            case BudgetStore.AVERAGE_SPENT: return tr("Average spent (up to 3 months)", "Średnie wydatki (do 3 miesięcy)");
            case BudgetStore.AVERAGE_SPENT_YEAR: return tr("Average spent (up to 12 months)", "Średnie wydatki (do 12 miesięcy)");
            case BudgetStore.SCHEDULED_OUTFLOWS: return tr("Scheduled outflows this month", "Zaplanowane wypływy w tym miesiącu");
            default: return tr("Balance to zero for empty cells", "Saldo do zera w pustych komórkach");
        }
    }

    void quick() { new BudgetBulkWindow(this, BudgetStore.BUDGETED_LAST_MONTH).choose(); }

    String exclusionKey(int mode) {
        String prefix = mode == BudgetStore.BALANCE_ZERO ? "balance-excluded:"
            : mode == BudgetStore.ZERO ? "zero-excluded:" : "quick-excluded:";
        return prefix + store.budgetFolder + "/" + store.dataFolder;
    }

    Set<String> excluded(int mode) {
        return new HashSet<String>(getSharedPreferences("cb-budget-choices", MODE_PRIVATE)
            .getStringSet(exclusionKey(mode), java.util.Collections.<String>emptySet()));
    }

    /** [done] runs after both buttons: the window of the operation comes back. */
    void chooseExceptions(final int mode, final Runnable done) {
        final Set<String> excluded = excluded(mode);
        // A String is the heading of a group, a Row one category.
        final List<Object> items = new ArrayList<Object>();
        String group = null;
        for (BudgetStore.Row row : rows) {
            if (!row.group.equals(group)) items.add(group = row.group);
            items.add(row);
        }
        AlertDialog.Builder builder = new PlusTheme.Alert(this);
        final android.content.Context themed = builder.getContext();
        android.widget.ListView list = new android.widget.ListView(themed);
        list.setDivider(null);
        String action = mode == BudgetStore.ZERO || mode == BudgetStore.BALANCE_ZERO ? operation(mode) : tr("Quick budget", "Szybki budżet");
        // The explanation stays closed until the "i" in the title is tapped.
        final LinearLayout about = new LinearLayout(themed);
        about.setOrientation(LinearLayout.VERTICAL);
        about.setPadding(px(14), px(8), px(14), px(8));
        about.setBackground(shape(BudgetUi.box(this), 0, 10));
        if (mode == BudgetStore.BALANCE_ZERO) {
            about.addView(about(tr("Checked", "Zaznaczone"), tr(" categories keep what is left in them. When money runs out, the app adds it.",
                " kategorie zachowają to, co w nich zostało. Gdy zabraknie, aplikacja dołoży.")));
            about.addView(about(tr("Should the debt go on?", "Dług ma przechodzić dalej?"), tr(" Tap the category in the table, then “When money runs out…”.",
                " Stuknij kategorię w tabeli, potem „Gdy zabraknie pieniędzy…”.")));
        } else about.addView(about(tr("Checked", "Zaznaczone"), tr(" categories stay as they are after “" + action + "”. This phone remembers the choice.",
            " kategorie zostaną bez zmian po „" + action + "”. Ten telefon zapamięta wybór.")));
        about.setVisibility(View.GONE);
        LinearLayout top = new LinearLayout(themed);
        top.setPadding(px(20), 0, px(20), 0);
        top.addView(about, new LinearLayout.LayoutParams(-1, -2));
        list.addHeaderView(top, null, false);
        final android.widget.BaseAdapter adapter = new android.widget.BaseAdapter() {
            public int getCount() { return items.size(); }
            public Object getItem(int i) { return items.get(i); }
            public long getItemId(int i) { return i; }
            @Override public int getViewTypeCount() { return 2; }
            @Override public int getItemViewType(int i) { return items.get(i) instanceof String ? 0 : 1; }
            @Override public boolean areAllItemsEnabled() { return false; }
            @Override public boolean isEnabled(int i) { return items.get(i) instanceof BudgetStore.Row; }
            public View getView(int i, View old, android.view.ViewGroup parent) {
                if (items.get(i) instanceof String) {
                    TextView heading = old != null ? (TextView) old : label("", 13, MUTED, true);
                    heading.setPadding(px(24), px(12), px(24), px(2));
                    heading.setText((String) items.get(i));
                    return heading;
                }
                BudgetStore.Row row = (BudgetStore.Row) items.get(i);
                android.widget.CheckedTextView line = (android.widget.CheckedTextView) (old != null ? old
                    : getLayoutInflater().cloneInContext(themed).inflate(android.R.layout.select_dialog_multichoice, parent, false));
                line.setTextSize(16);
                line.setPadding(px(24), px(6), px(20), px(6));
                line.setMinimumHeight(px(48));
                boolean checked = excluded.contains(row.categoryGuid);
                CharSequence text = row.name;
                if (checked && mode == BudgetStore.BALANCE_ZERO && row.confined) { // the exception to the rule above the list
                    android.text.SpannableString both = new android.text.SpannableString(PlusUi.twoLines(row.name, tr("its debt goes on", "dług przechodzi dalej")));
                    both.setSpan(new android.text.style.ForegroundColorSpan(BudgetUi.muted(BudgetActivity.this)), row.name.length(), both.length(), 0);
                    text = both;
                }
                line.setText(text);
                line.setChecked(checked);
                PlusUi.id(line, "budget-skip:" + row.categoryGuid);
                return line;
            }
        };
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> {
            Object item = parent.getItemAtPosition(position);
            if (!(item instanceof BudgetStore.Row)) return;
            String guid = ((BudgetStore.Row) item).categoryGuid;
            if (!excluded.remove(guid)) excluded.add(guid);
            adapter.notifyDataSetChanged();
        });
        final String title = tr("Skipped categories", "Pomijane kategorie");
        LinearLayout header = new LinearLayout(themed);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(px(24), px(10), px(11), px(2));
        TextView heading = BudgetUi.text(themed, title, 20, BudgetUi.text(this), false);
        heading.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        header.addView(heading, new LinearLayout.LayoutParams(0, -2, 1));
        final TextView info = BudgetUi.text(themed, "i", 15, BudgetUi.accent(this), false);
        info.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        info.setGravity(Gravity.CENTER);
        info.setContentDescription(tr("What does this list do?", "Co robi ta lista?"));
        PlusUi.id(info, "budget-skip-info");
        final Runnable mark = () -> {
            boolean open = about.getVisibility() == View.VISIBLE;
            int accent = BudgetUi.accent(this);
            // A span: PlusTheme lightens every dark text colour of a dark window, also one on a light circle.
            android.text.SpannableString letter = new android.text.SpannableString("i");
            if (open) letter.setSpan(new android.text.style.ForegroundColorSpan(BudgetUi.dark(this) ? 0xff101416 : 0xffffffff), 0, 1, 0);
            info.setText(letter);
            // The circle has 26 dp; the whole 48 dp can be tapped.
            info.setBackground(new android.graphics.drawable.InsetDrawable(shape(open ? accent : 0, accent, 13), px(11)));
            info.setPadding(0, 0, 0, 0);
            PlusUi.opened(info, open);
        };
        mark.run();
        info.setOnClickListener(v -> {
            boolean open = about.getVisibility() != View.VISIBLE;
            about.setVisibility(open ? View.VISIBLE : View.GONE);
            mark.run();
            if (open) list.setSelection(0); // the explanation is above the first category
        });
        header.addView(info, new LinearLayout.LayoutParams(px(48), px(48)));
        AlertDialog dialog = builder.setCustomTitle(header).setView(list)
            .setPositiveButton(tr("Remember", "Zapamiętaj"), (window, which) -> {
                // Local preference only: do not add phone-specific choices to the synchronized budget.
                getSharedPreferences("cb-budget-choices", MODE_PRIVATE).edit().putStringSet(exclusionKey(mode), excluded).apply();
                done.run();
            })
            .setNegativeButton(tr("Cancel", "Anuluj"), (which, button) -> done.run()).create();
        dialog.setTitle(title); // spoken by a screen reader when the window opens
        dialog.show();
    }

    /** One paragraph of an explanation, with its beginning in bold. */
    private TextView about(String bold, String rest) {
        android.text.SpannableString text = new android.text.SpannableString(bold + rest);
        text.setSpan(new android.text.style.StyleSpan(Typeface.BOLD), 0, bold.length(), 0);
        TextView t = BudgetUi.text(this, text, 14, BudgetUi.text(this), false);
        t.setPadding(0, px(3), 0, px(3));
        return t;
    }

    void confirm(int mode) { new BudgetBulkWindow(this, mode).show(); }

    void save(List<BudgetStore.Change> changes) {
        write(changes, tr("Saved: ", "Zapisano: "), "", null);
    }

    /** Shows the new amounts, saves them off the drawing thread and sends them; an error is shown and nothing changes. */
    private void write(List<BudgetStore.Change> changes, String done, String more, Runnable then) {
        // Two quick taps on Save, or a held Enter, reach a window that is about to close twice. The second save would be refused with
        // "nothing was saved" although the first one worked.
        boolean again = !changes.isEmpty();
        for (BudgetStore.Change change : changes) again &= change.repeated();
        if (again) return;
        for (BudgetStore.Change change : changes) change.row.sent = change;
        final String at = month;
        final android.content.Context app = getApplicationContext();
        saving++;
        preview(changes);
        // Another write (a sync that takes in data) may hold the budget for a while.
        final Runnable slow = () -> Toast.makeText(app, tr("Saving…", "Zapisuję…"), Toast.LENGTH_SHORT).show();
        poll.postDelayed(slow, 700);
        WORKER.execute(() -> {
            int count = 0;
            Exception problem = null;
            try { count = store.apply(at, changes); } catch (Exception e) { problem = e; }
            final int n = count;
            final Exception failed = problem;
            final boolean syncing = n > 0 && store.syncing;
            final long time = written();
            BudgetStore.Table table = null;
            // The original adapter may close while the user switches or resets the budget.
            try { table = store.table(at); } catch (RuntimeException closed) { }
            final BudgetStore.Table fresh = table;
            poll.post(() -> {
                poll.removeCallbacks(slow);
                saving--;
                if (failed != null) for (BudgetStore.Change change : changes) change.row.sent = null;
                String result = failed != null ? failed.getMessage() : done + n + more + (n == 0 ? "" : syncing
                    ? tr(". Sending now.", ". Wysyłam.") : tr(". Sent with the next sync.", ". Wyślę przy synchronizacji."));
                if (failed == null && then != null && !isFinishing()) then.run();
                if (failed == null || isDestroyed() || isFinishing())
                    Toast.makeText(app, result, failed == null ? Toast.LENGTH_SHORT : Toast.LENGTH_LONG).show();
                if (isDestroyed() || isFinishing()) return;
                if (saving == 0 && fresh != null) {
                    seen = time;
                    if (at.equals(month)) draw(fresh); else render();
                }
                if (failed != null) new PlusTheme.Alert(this).setMessage(result).setPositiveButton("OK", null).show();
                Runnable next = afterSaving;
                if (saving == 0) {
                    afterSaving = null;
                    // The month chosen meanwhile may still wait for a sync; the lines here are then those of the month before.
                    if (next != null && failed == null && !waitsForBudget()) next.run();
                }
            });
        });
    }

    /** The last operation on a whole month: amounts before and after it, by category. Kept until the screen is left. */
    private static final class Undo {
        String budget, month;
        int mode;
        final java.util.Map<String, long[]> cells = new java.util.HashMap<String, long[]>();
    }
    /** Static, so that turning the phone does not lose it. */
    private static Undo undo;

    String budgetKey() { return store.budgetFolder + "/" + store.dataFolder; }

    private boolean undoHere() { return undo != null && undo.month.equals(month) && undo.budget.equals(budgetKey()); }

    void saveMonth(int mode, List<BudgetStore.Change> changes) {
        Undo next = new Undo();
        next.budget = budgetKey(); next.month = month; next.mode = mode;
        for (BudgetStore.Change change : changes)
            if (change.amount != change.row.budgeted) next.cells.put(change.row.categoryGuid, new long[]{change.row.budgeted, change.amount});
        write(changes, tr("Saved: ", "Zapisano: "), "", () -> { if (!next.cells.isEmpty()) undo = next; });
    }

    private void undoMonth() {
        if (!undoHere()) return;
        List<BudgetStore.Change> back = new ArrayList<BudgetStore.Change>();
        // Fresh rows: an amount changed since then (here, on the desktop or another phone) is newer and stays.
        for (BudgetStore.Row row : store.table(month).rows) {
            long[] cell = undo.cells.get(row.categoryGuid);
            if (cell != null && row.budgeted == cell[1]) back.add(new BudgetStore.Change(row, cell[0]));
        }
        int newer = undo.cells.size() - back.size();
        write(back, tr("Restored: ", "Przywrócono: "), newer == 0 ? "" : tr(", changed later and kept: ", ", zmienione później i zostawione: ") + newer,
            () -> undo = null);
    }

    private View undoBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(px(12), px(2), px(8), px(2));
        bar.setBackground(shape(GROUP_BG, 0, 10));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView what = label(operation(undo.mode) + tr(" · changed: ", " · zmieniono: ") + undo.cells.size(), 14, TEXT, false);
        what.setPadding(0, px(4), 0, 0);
        TextView until = label(tr("Undo works until you leave this screen", "Cofniesz do wyjścia z tego ekranu"), 12, MUTED, false);
        until.setPadding(0, 0, 0, px(4));
        texts.addView(what);
        texts.addView(until);
        bar.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
        bar.addView(chip(tr("Undo", "Cofnij"), "budget-undo", v -> settled(this::undoMonth)));
        PlusUi.id(bar, "budget-undo-bar");
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(-1, -2);
        place.topMargin = px(4);
        place.bottomMargin = px(4);
        bar.setLayoutParams(place);
        return bar;
    }

    @Override protected void onDestroy() {
        if (isFinishing()) undo = null;
        super.onDestroy();
    }

    /** Tap on the sync line: explain, and offer to sync now while something waits. */
    void syncInfo() {
        int unsent;
        try { unsent = store.unsent(); } catch (IllegalStateException closed) { return; }
        AlertDialog.Builder b = new PlusTheme.Alert(this).setMessage(unsent == 0
            ? tr("All budget changes made on this phone have been sent. The desktop applies them when it syncs.",
                "Wszystkie zmiany budżetu z tego telefonu są wysłane. Komputer przyjmie je przy swojej synchronizacji.")
            : tr("Budget changes leave the phone with a sync, like transactions. Sending starts by itself after saving; without internet they wait and go with the next sync.",
                "Zmiany budżetu wychodzą z telefonu przy synchronizacji, tak jak transakcje. Wysyłanie zaczyna się samo po zapisie; bez internetu czekają i pójdą przy następnej synchronizacji."))
            .setPositiveButton("OK", null);
        if (unsent > 0) b.setNeutralButton(tr("Sync now", "Synchronizuj teraz"), (d, w) ->
            Toast.makeText(this, store.syncNow() ? tr("Syncing…", "Synchronizuję…")
                : tr("Sync could not start; pull down on the accounts screen.", "Nie udało się uruchomić; pociągnij w dół na ekranie kont."), Toast.LENGTH_SHORT).show());
        AlertDialog d = b.show();
        Button now = d.getButton(DialogInterface.BUTTON_NEUTRAL);
        if (now != null) PlusUi.id(now, "budget-sync-now");
    }

    /** Why an amount or a name cannot be changed yet, with the remedy one tap away. */
    void refused(String title, String why) {
        new PlusTheme.Alert(this).setTitle(title).setMessage(why).setPositiveButton("OK", null)
            .setNeutralButton(tr("Refresh now", "Odśwież teraz"), (d, w) -> refresh()).show();
    }

    /** What the note index is for, and the rarely needed manual refresh. */
    void indexInfo() {
        AlertDialog d = new PlusTheme.Alert(this).setTitle(tr("Budget notes", "Notatki budżetu"))
            .setMessage(tr("A budget cell can carry a note. When the phone sends a new amount, the desktop replaces the whole cell, so the phone must know the note or the desktop would erase it. The original app does not keep notes, so Plus reads them from the budget files: everything once, afterwards only new files, by itself with each sync.\n\nRefresh by hand only when the app says a note is unknown. Files already read are skipped.",
                "Komórka budżetu może mieć notatkę. Gdy telefon wysyła nową kwotę, komputer zastępuje całą komórkę, więc telefon musi znać notatkę, inaczej komputer by ją skasował. Oryginalna aplikacja notatek nie przechowuje, dlatego Plus czyta je z plików budżetu: raz wszystko, potem tylko nowe pliki, samoczynnie przy każdej synchronizacji.\n\nOdświeżaj ręcznie tylko wtedy, gdy aplikacja powie, że nie zna notatki. Pliki już przeczytane są pomijane."))
            .setPositiveButton("OK", null)
            .setNeutralButton(tr("Refresh now", "Odśwież teraz"), (x, w) -> refresh()).show();
        PlusUi.id(d.getButton(DialogInterface.BUTTON_NEUTRAL), "budget-refresh");
    }

    void refresh() {
        waitingForManualResult = true;
        BudgetIndexService.start(this, store.budgetFolder, store.dataFolder, false);
        poll.removeCallbacks(watch);
        poll.postDelayed(watch, 300);
    }
}
