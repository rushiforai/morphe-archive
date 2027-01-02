package org.classicbudget.patch;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.view.Gravity;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** An operation on a whole month: every category it changes, old → new, and what it does to the month, before it is saved. */
final class BudgetBulkWindow {
    private final BudgetActivity a;
    private int mode;
    private boolean onlyNegative;
    private List<BudgetStore.Change> changes;
    private LinearLayout details;

    BudgetBulkWindow(BudgetActivity activity, int mode) {
        a = activity;
        this.mode = mode;
        onlyNegative = mode == BudgetStore.BALANCE_ZERO && a.getSharedPreferences("cb-budget-choices", 0).getBoolean(onlyNegativeKey(), false);
    }

    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
    private String onlyNegativeKey() { return "balance-only-negative:" + a.budgetKey(); }

    // ---- Quick budget: the methods, each with the sum it would add -------------------------------

    private static final int[] METHODS = {BudgetStore.BUDGETED_LAST_MONTH, BudgetStore.SPENT_LAST_MONTH, BudgetStore.AVERAGE_BUDGETED,
        BudgetStore.AVERAGE_SPENT, BudgetStore.AVERAGE_SPENT_YEAR, BudgetStore.SCHEDULED_OUTFLOWS, BudgetStore.EMPTY_BALANCE_ZERO};

    void choose() {
        LinearLayout body = BudgetUi.column(a, 24);
        TextView hint = BudgetUi.text(a, tr("Fills only cells with 0.00. Amounts already entered stay.",
            "Uzupełnia tylko komórki z kwotą 0,00. Wpisane kwoty zostają."), 13, BudgetUi.muted(a), false);
        body.addView(hint);
        TextView[] sums = new TextView[METHODS.length];
        View[] lines = new View[METHODS.length];
        for (int i = 0; i < METHODS.length; i++) {
            LinearLayout line = new LinearLayout(a);
            line.setGravity(Gravity.CENTER_VERTICAL);
            line.setMinimumHeight(a.px(48));
            TextView name = BudgetUi.text(a, BudgetActivity.operation(METHODS[i]), 15, BudgetUi.text(a), false);
            name.setPadding(0, a.px(4), a.px(12), a.px(4));
            line.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
            sums[i] = BudgetUi.text(a, "…", 14, BudgetUi.accent(a), true);
            sums[i].setGravity(Gravity.END);
            line.addView(sums[i]);
            PlusUi.id(line, "budget-quick-method:" + METHODS[i]);
            lines[i] = line;
            body.addView(line);
        }
        AlertDialog dialog = new PlusTheme.Alert(a).setTitle(tr("Fill empty budget cells", "Uzupełnij puste kwoty budżetu")).setView(scroll(body))
            .setNegativeButton(tr("Cancel", "Anuluj"), null).show();
        for (int i = 0; i < METHODS.length; i++) {
            final int method = METHODS[i];
            lines[i].setOnClickListener(v -> { dialog.dismiss(); a.confirm(method); });
        }
        // Averages and scheduled entries ask the database category by category: not on the drawing thread.
        final String month = a.month;
        final List<BudgetStore.Row> rows = a.rows;
        final Set<String> excluded = a.excluded(BudgetStore.BUDGETED_LAST_MONTH);
        new Thread(() -> {
            for (int i = 0; i < METHODS.length && dialog.isShowing(); i++) {
                long sum = 0;
                int count = 0;
                try {
                    for (BudgetStore.Change change : a.store.quick(month, rows, METHODS[i], excluded)) {
                        sum += change.amount - change.row.budgeted;
                        if (change.amount != change.row.budgeted) count++;
                    }
                } catch (RuntimeException closed) {
                    // The original adapter may close the database (budget switched): the window stays usable.
                    return;
                }
                final String text = count == 0 ? tr("nothing to fill", "nic do uzupełnienia") : a.shown(sum);
                final boolean empty = count == 0;
                final TextView target = sums[i];
                a.runOnUiThread(() -> {
                    target.setText(text);
                    if (empty) { target.setTextColor(BudgetUi.muted(a)); target.setTypeface(null); target.setTextSize(12); }
                });
            }
        }, "budget-quick-sums").start();
    }

    private ScrollView scroll(View body) {
        ScrollView scroll = new ScrollView(a);
        scroll.addView(body);
        return scroll;
    }

    // ---- the operation ---------------------------------------------------------------------------

    void show() {
        LinearLayout body = BudgetUi.column(a, 24);
        details = BudgetUi.column(a, 0);
        AlertDialog.Builder builder = new PlusTheme.Alert(a);
        CheckBox only = null;
        if (mode == BudgetStore.BALANCE_ZERO) {
            only = new CheckBox(builder.getContext());
            only.setText(PlusUi.twoLines(tr("Only cover overspending", "Tylko pokryj minusy"),
                tr("Positive balances stay in their categories", "Nadwyżki zostaną w kategoriach")));
            only.setTextSize(15);
            only.setTextColor(BudgetUi.text(a));
            only.setMinHeight(a.px(48));
            only.setChecked(onlyNegative);
            PlusUi.id(only, "budget-only-negative");
            body.addView(only);
        }
        body.addView(details);
        AlertDialog dialog = builder.setTitle(BudgetActivity.operation(mode)).setView(scroll(body))
            .setPositiveButton(tr("Apply", "Zastosuj"), (d, w) -> {
                // Remembered only when the operation is really done, not after Cancel.
                if (mode == BudgetStore.BALANCE_ZERO)
                    a.getSharedPreferences("cb-budget-choices", 0).edit().putBoolean(onlyNegativeKey(), onlyNegative).apply();
                a.saveMonth(mode, changes);
            })
            .setNegativeButton(tr("Cancel", "Anuluj"), null)
            // Short: with a longer text the three buttons do not fit in one row.
            .setNeutralButton(tr("Skip…", "Pomiń…"), (d, w) -> a.chooseExceptions(mode, this::show)).show();
        PlusUi.id(dialog.getButton(DialogInterface.BUTTON_NEUTRAL), "budget-skip-choose");
        fill(dialog);
        if (only != null) only.setOnCheckedChangeListener((button, checked) -> { onlyNegative = checked; fill(dialog); });
    }

    private void note(String text, int color) {
        TextView t = BudgetUi.text(a, text, 13, color, false);
        t.setPadding(0, a.px(6), 0, a.px(2));
        details.addView(t);
    }

    private void fill(AlertDialog dialog) {
        details.removeAllViews();
        Set<String> excluded = a.excluded(mode);
        List<BudgetStore.Change> all = a.store.quick(a.month, a.rows, mode, excluded);
        changes = onlyNegative ? BudgetStore.onlyNegative(all) : all;
        List<BudgetStore.Change> changed = new ArrayList<>();
        Map<Long, Long> amounts = new HashMap<>();
        long difference = 0, taken = 0;
        int surpluses = 0;
        for (BudgetStore.Change change : changes) {
            if (change.amount == change.row.budgeted) continue;
            changed.add(change);
            amounts.put(change.row.categoryId, change.amount);
            difference += change.amount - change.row.budgeted;
            if (mode == BudgetStore.BALANCE_ZERO && change.row.balance > 0) { surpluses++; taken += change.row.balance; }
        }
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setEnabled(!changed.isEmpty());
        note(a.monthLabel(a.month) + " · " + (changed.isEmpty() ? tr("nothing to change", "nie ma nic do zmiany")
            : tr("categories to change: ", "kategorie do zmiany: ") + changed.size()), BudgetUi.muted(a));
        if (surpluses > 0) note(tr("Takes back surpluses, categories: ", "Zabierze nadwyżki, kategorie: ") + surpluses + ", "
            + tr("total ", "razem ") + a.shown(taken), BudgetUi.text(a));
        if (mode == BudgetStore.ZERO) note(tr("Balances carried from earlier months stay in Available.",
            "Salda z poprzednich miesięcy zostają w kolumnie „Dostępne”."), BudgetUi.muted(a));
        else if (mode != BudgetStore.BALANCE_ZERO) note(tr("Fills only cells with 0.00. Amounts already entered stay.",
            "Uzupełnia tylko komórki z kwotą 0,00. Wpisane kwoty zostają."), BudgetUi.muted(a));
        if (!changed.isEmpty()) {
            // Include hidden categories in the totals, although bulk edits affect visible categories only.
            BudgetMath.Result now = BudgetMath.compute(a.store.db, a.month);
            BudgetMath.Result current = null, later = null;
            String today = ReportData.thisMonth();
            if (a.month.compareTo(today) < 0) {
                current = BudgetMath.compute(a.store.db, today);
                later = BudgetMath.whatIf(a.store.db, today, a.month, amounts);
            }
            // The month's sums are longer: with their width the names of the categories had room for half a word.
            int[] own = widths(changed, null, 0, null, null), widths = widths(changed, now, difference, current, later);
            details.addView(BudgetUi.heading(a, tr("Budgeted in categories", "Budżet w kategoriach")));
            for (BudgetStore.Change change : changed)
                details.addView(line(change.row.name, change.row.budgeted, change.amount, own, "budget-change:" + change.row.categoryGuid));
            details.addView(BudgetUi.heading(a, tr("Whole month", "Cały miesiąc")));
            details.addView(line(tr("Budgeted", "Zabudżetowano"), now.budgeted, now.budgeted + difference, widths, "budget-change-budgeted"));
            details.addView(line(tr("To be budgeted", "Do zabudżetowania"), now.available, now.available - difference, widths, "budget-change-available"));
            if (current != null) {
                details.addView(BudgetUi.heading(a, tr("Now: ", "Teraz: ") + a.monthLabel(today)));
                int minusBefore = negative(current), minusAfter = negative(later);
                boolean same = current.available == later.available && minusBefore == minusAfter;
                if (same) note(tr("The current month does not change.", "Bieżący miesiąc się nie zmieni."), BudgetUi.text(a));
                else {
                    details.addView(line(tr("To be budgeted", "Do zabudżetowania"), current.available, later.available, widths, "budget-change-current"));
                    if (minusBefore != minusAfter) details.addView(BudgetUi.change(a, tr("Overspent categories", "Kategorie na minusie"),
                        Integer.toString(minusBefore), Integer.toString(minusAfter), minusAfter > minusBefore, widths));
                }
            }
        }
        List<BudgetStore.Row> skipped = new ArrayList<>();
        for (BudgetStore.Row row : a.rows) {
            boolean covered = mode == BudgetStore.BALANCE_ZERO && BudgetStore.coveredWhenSkipped(row);
            if (excluded.contains(row.categoryGuid) && !covered) skipped.add(row);
        }
        if (!skipped.isEmpty()) {
            details.addView(BudgetUi.heading(a, tr("Skipped, stay as they are (", "Pomijane, zostają bez zmian (") + skipped.size() + ")"));
            for (BudgetStore.Row row : skipped) {
                LinearLayout line = BudgetUi.kept(a, row.name, a.shown(row.budgeted));
                PlusUi.id(line, "budget-kept:" + row.categoryGuid);
                details.addView(line);
            }
        }
    }

    private int negative(BudgetMath.Result result) {
        int count = 0;
        for (BudgetStore.Row row : a.rows) if (BudgetMath.get(result.balance, row.categoryId) < 0) count++;
        return count;
    }

    private LinearLayout line(String name, long before, long after, int[] widths, String id) {
        LinearLayout line = BudgetUi.change(a, name, a.shown(before), a.shown(after), after < 0, widths);
        PlusUi.id(line, id);
        return line;
    }

    private int[] widths(List<BudgetStore.Change> changed, BudgetMath.Result now, long difference, BudgetMath.Result current, BudgetMath.Result later) {
        long[][] all = new long[changed.size() + 3][];
        for (int i = 0; i < changed.size(); i++) all[i] = new long[]{changed.get(i).row.budgeted, changed.get(i).amount};
        all[changed.size()] = now == null ? new long[2] : new long[]{now.budgeted, now.budgeted + difference};
        all[changed.size() + 1] = now == null ? new long[2] : new long[]{now.available, now.available - difference};
        all[changed.size() + 2] = current == null ? new long[2] : new long[]{current.available, later.available};
        int[] widths = new int[2];
        // Longer amounts get a smaller text (fitAmount); the names keep some two fifths of the window.
        int limit = BudgetUi.inner(a) * 27 / 100;
        for (long[] pair : all) for (int i = 0; i < 2; i++) widths[i] = Math.min(limit, Math.max(widths[i], BudgetUi.width(a, a.shown(pair[i]))));
        return widths;
    }
}
