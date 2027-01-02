package org.classicbudget.patch;

import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;
import java.util.Locale;

/** Compact optional report cards; no writes or budget-editor adapter. */
final class ReportExtensionViews {
    final ReportsActivity a;

    ReportExtensionViews(ReportsActivity activity) { a = activity; }

    void note(String text, String description) {
        TextView view = a.text(text, 13, ReportsActivity.MUTED);
        PlusUi.id(view, description);
        view.setPadding(a.px(8), a.px(6), a.px(8), a.px(10));
        a.root.addView(view);
    }

    void budget() {
        String month = a.prefs.getString("analysis.month", ReportData.thisMonth());
        LinearLayout controls = new LinearLayout(a);
        for (int shift : new int[]{-1, 0, 1}) {
            String title = shift < 0 ? "‹" : shift > 0 ? "›" : ReportsActivity.label(month);
            Button button = a.chip(title, "analysis-month:" + shift, view -> {
                a.prefs.edit().putString("analysis.month", shift == 0 ? ReportData.thisMonth() : ReportData.shift(month, shift)).apply();
                a.render();
            });
            if (shift != 0) button.setContentDescription(shift < 0 ? ReportsActivity.tr("Previous month", "Poprzedni miesiąc") : ReportsActivity.tr("Next month", "Następny miesiąc"));
            controls.addView(button, new LinearLayout.LayoutParams(0, -2, shift == 0 ? 3 : 1));
        }
        a.root.addView(controls);
        note(ReportsActivity.tr("All budget accounts. Available includes category carryover; tap the month to return to today.",
            "Wszystkie konta budżetowe. Dostępne obejmują saldo z poprzedniego miesiąca; dotknij miesiąca, aby wrócić do bieżącego."), "analysis-scope");
        BudgetMath.Result math = BudgetMath.compute(a.data.db, month);
        note(ReportsActivity.tr("To be budgeted: ", "Do zabudżetowania: ") + a.cash(math.available), "analysis-available");
        List<ReportExtensions.BudgetRow> rows = ReportExtensions.budget(a.data, month);
        long budgeted = 0, spent = 0, balance = 0;
        for (ReportExtensions.BudgetRow row : rows) {
            budgeted += row.budgeted;
            spent += row.spent;
            balance += row.balance;
        }
        card(ReportsActivity.tr("All categories", "Wszystkie kategorie"), overspent(budgetLine(budgeted, spent, balance), balance), "analysis-total", null);
        String group = null;
        for (ReportExtensions.BudgetRow row : rows) {
            if (row.budgeted == 0 && row.spent == 0 && row.balance == 0 && row.prior == 0) continue;
            if (!row.group.equals(group)) {
                note(row.group, "analysis-group");
                group = row.group;
            }
            card(row.name, overspent(budgetLine(row.budgeted, row.spent, row.balance)
                + "\n" + ReportsActivity.tr("From the previous month: ", "Z poprzedniego miesiąca: ") + a.cash(row.prior), row.balance), "analysis-category:" + row.id, null);
        }
    }

    /** An overspent category stands out: its "Remaining" line is red. */
    CharSequence overspent(String body, long balance) {
        if (balance >= 0) return body;
        int from = body.indexOf('\n') + 1, to = body.indexOf('\n', from);
        android.text.SpannableString text = new android.text.SpannableString(body);
        text.setSpan(new android.text.style.ForegroundColorSpan(a.readable(ReportsActivity.SPEND)), from, to < 0 ? body.length() : to, 0);
        return text;
    }

    String budgetLine(long budgeted, long spent, long balance) {
        return ReportsActivity.tr("Budgeted ", "Budżet ") + a.cash(budgeted)
            + ReportsActivity.tr(" · Spent\u00a0", " · Wydatki\u00a0") + a.cash(spent)
            + ReportsActivity.tr("\nAvailable ", "\nDostępne ") + a.cash(balance);
    }

    void comparison(ReportData.Filter filter) {
        ReportData.Filter previous = ReportExtensions.previous(filter);
        note(ReportsActivity.tr("Compared with ", "Porównanie z ") + ReportsActivity.label(previous.first)
            + " – " + ReportsActivity.label(previous.last), "comparison-period");
        if (filter.last.compareTo(ReportData.thisMonth()) >= 0) {
            note(ReportsActivity.tr("The current month is not over yet. Whole calendar months are compared, so it has fewer days so far.",
                "Bieżący miesiąc jeszcze trwa. Porównywane są całe miesiące kalendarzowe, więc ma na razie mniej dni."), "comparison-incomplete");
        }
        List<ReportExtensions.ComparisonRow> rows = ReportExtensions.comparison(a.data, filter);
        long current = 0, old = 0;
        for (ReportExtensions.ComparisonRow row : rows) {
            current += row.current;
            old += row.previous;
        }
        final boolean nothingBefore = !rows.isEmpty() && noPrevious(rows);
        if (nothingBefore) note(ReportsActivity.tr("No spending in the previous period, so there is nothing to compare with.",
            "W poprzednim okresie nie było wydatków, więc nie ma z czym porównać."), "comparison-no-previous");
        card(ReportsActivity.tr("Total spending", "Wydatki razem"), nothingBefore ? a.cash(current) : comparisonLine(current, old), "comparison-total", null);
        for (ReportExtensions.ComparisonRow row : rows) {
            card(row.name, nothingBefore ? a.cash(row.current) : comparisonLine(row.current, row.previous), "comparison-category:" + row.category, () -> {
                String[] periods = {ReportsActivity.tr("Selected period", "Wybrany okres"), ReportsActivity.tr("Previous period", "Poprzedni okres")};
                ReportChoiceDialog.show(a, row.name, periods, -1, index -> {
                    ReportTable.Row scope = ReportTable.row(row.key, row.name, "expense", 1);
                    scope.category = row.category;
                    new DesktopReports(a).details(index == 0 ? filter : previous, scope, null);
                });
            });
        }
        if (rows.isEmpty()) note(ReportsActivity.tr("No spending in either period.", "Brak wydatków w obu okresach."), "comparison-empty");
    }

    static boolean noPrevious(List<ReportExtensions.ComparisonRow> rows) {
        for (ReportExtensions.ComparisonRow row : rows) if (row.previous != 0) return false;
        return true;
    }

    String comparisonLine(long current, long previous) {
        String percent = a.hide ? "•••" : previous <= 0 ? "—" : String.format(Locale.getDefault(), "%+.1f%%", 100.0 * (current - previous) / previous);
        return ReportsActivity.tr("Selected ", "Wybrany ") + a.cash(current)
            + ReportsActivity.tr(" · Previous ", " · Poprzedni ") + a.cash(previous)
            + ReportsActivity.tr("\nChange ", "\nZmiana ") + a.cash(current - previous) + " (" + percent + ")";
    }

    void card(String title, CharSequence body, String description, Runnable click) {
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(a.px(12), a.px(10), a.px(12), a.px(10));
        box.setBackground(a.controlBackground(0xffeff5f7));
        PlusUi.id(box, description);
        TextView heading = a.text(title, 15, ReportsActivity.ACCENT);
        heading.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        box.addView(heading);
        TextView lines = a.text("", 14, ReportsActivity.TEXT);
        lines.setText(body);
        box.addView(lines);
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(-1, -2);
        layout.bottomMargin = a.px(6);
        a.root.addView(box, layout);
        if (click != null) {
            box.setFocusable(true);
            box.setOnClickListener(view -> click.run());
        }
    }
}
