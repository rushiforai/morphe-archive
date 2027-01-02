package org.classicbudget.patch;

import android.app.AlertDialog;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.NumberFormat;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Twelve months of a year at once, each with To be budgeted and the number of overspent categories. */
final class BudgetMonthPicker {
    private final BudgetActivity a;
    private int year;
    private LinearLayout grid;
    private TextView title;
    private AlertDialog dialog;

    BudgetMonthPicker(BudgetActivity activity) {
        a = activity;
        year = Integer.parseInt(a.month.substring(0, 4));
    }

    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }

    void show() {
        LinearLayout body = BudgetUi.column(a, 12);
        LinearLayout nav = new LinearLayout(a);
        nav.setGravity(Gravity.CENTER_VERTICAL);
        TextView before = arrow("‹", "budget-year-prev", -1), after = arrow("›", "budget-year-next", 1);
        before.setContentDescription(tr("Previous year", "Poprzedni rok"));
        after.setContentDescription(tr("Next year", "Następny rok"));
        title = BudgetUi.text(a, "", 18, BudgetUi.text(a), true);
        title.setGravity(Gravity.CENTER);
        nav.addView(before);
        nav.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        nav.addView(after);
        body.addView(nav);
        TextView legend = BudgetUi.text(a, tr("Amount: To be budgeted", "Kwota: Do zabudżetowania"), 12, BudgetUi.muted(a), false);
        legend.setGravity(Gravity.CENTER);
        body.addView(legend);
        grid = BudgetUi.column(a, 0);
        body.addView(grid);
        fill();
        android.widget.ScrollView scroll = new android.widget.ScrollView(a);
        scroll.addView(body);
        dialog = new PlusTheme.Alert(a).setView(scroll)
            .setNegativeButton(tr("Close", "Zamknij"), null)
            .setNeutralButton(tr("This month", "Bieżący miesiąc"), (d, w) -> open(ReportData.thisMonth())).show();
        PlusUi.id(dialog.getButton(AlertDialog.BUTTON_NEUTRAL), "budget-pick-today");
    }

    private TextView arrow(String text, String id, int delta) {
        TextView arrow = a.arrow(text, id, v -> { year += delta; fill(); });
        arrow.setTextColor(BudgetUi.accent(a));
        return arrow;
    }

    private void open(String month) {
        a.month = month;
        a.render();
    }

    private void fill() {
        title.setText(Integer.toString(year));
        PlusUi.id(title, "budget-year:" + year);
        grid.removeAllViews();
        Set<Long> visible = new HashSet<>();
        for (BudgetStore.Row row : a.rows) visible.add(row.categoryId);
        Map<String, BudgetMath.Month> months = BudgetMath.months(a.store.db, BudgetStore.monthKey(year, 1), BudgetStore.monthKey(year, 12), visible);
        NumberFormat whole = NumberFormat.getIntegerInstance(a.amountLocale);
        int width = (BudgetUi.inner(a) + a.px(24)) / 4 - a.px(6);
        LinearLayout line = null;
        for (int m = 1; m <= 12; m++) {
            if (m % 4 == 1) {
                line = new LinearLayout(a);
                grid.addView(line);
            }
            final String key = BudgetStore.monthKey(year, m);
            BudgetMath.Month state = BudgetNotes.monthKnown(a, a.store.dataFolder, key) ? months.get(key) : null;
            boolean open = key.equals(a.month);
            LinearLayout cell = new LinearLayout(a);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER);
            cell.setMinimumHeight(a.px(60));
            cell.setPadding(a.px(2), a.px(6), a.px(2), a.px(6));
            cell.setBackground(a.shape(BudgetUi.box(a), open ? BudgetUi.accent(a) : 0, 10));
            boolean today = key.equals(ReportData.thisMonth());
            TextView name = centred(a.monthShort(key), 15, today || open ? BudgetUi.accent(a) : BudgetUi.text(a), true);
            String amount = state == null ? "—" : a.hideAmounts ? "•••" : whole.format(Math.round(state.available / 100.0));
            TextView value = centred(amount, 12, state != null && state.available < 0 ? BudgetUi.red(a) : BudgetUi.muted(a), false);
            cell.addView(name);
            cell.addView(value);
            a.fitAmount(value, width - a.px(4));
            String minus = state == null || state.negative == 0 ? "" : state.negative + tr(" overspent", " na minusie");
            if (!minus.isEmpty()) {
                TextView count = centred(minus, 11, BudgetUi.red(a), false);
                cell.addView(count);
                a.fitAmount(count, width - a.px(4));
                if (count.getTextSize() > name.getTextSize() * 11 / 15) count.setTextSize(11);
            }
            cell.setContentDescription(a.monthLabel(key) + (state == null ? "" : ", " + tr("to be budgeted", "do zabudżetowania") + ": "
                + (a.hideAmounts ? tr("amount hidden", "kwota ukryta") : amount)) + (minus.isEmpty() ? "" : ", " + minus));
            PlusUi.id(cell, "budget-pick:" + key);
            cell.setOnClickListener(v -> { dialog.dismiss(); open(key); });
            LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(0, -1, 1);
            place.setMargins(a.px(3), a.px(3), a.px(3), a.px(3));
            line.addView(cell, place);
        }
    }

    private TextView centred(String text, int size, int color, boolean bold) {
        TextView t = BudgetUi.text(a, text, size, color, bold);
        t.setGravity(Gravity.CENTER);
        t.setSingleLine(true);
        return t;
    }
}
