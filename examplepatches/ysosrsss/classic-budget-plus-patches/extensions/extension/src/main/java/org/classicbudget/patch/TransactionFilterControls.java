package org.classicbudget.patch;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import org.json.JSONException;
import org.json.JSONObject;

/** Filter controls for the all-accounts search, scoped to the database actually being shown. */
final class TransactionFilterControls {
    private final ReportTransactions list;
    private final ReportsActivity activity;
    private final SharedPreferences prefs;
    private final String budget;
    TransactionFilter current = new TransactionFilter();
    private Button criteria;

    TransactionFilterControls(ReportTransactions list, String budget) {
        this.list = list;
        this.activity = list.a;
        this.budget = budget;
        this.prefs = activity.getSharedPreferences("cb-plus-transaction-filters", 0);
    }

    private String tr(String en, String pl) {
        return ReportsActivity.tr(en, pl);
    }

    View controls() {
        LinearLayout row = new LinearLayout(activity);
        // Labels of one and two lines side by side: aligned by their text, the higher button would be cut at the bottom.
        row.setBaselineAligned(false);
        row.setPadding(0, 0, 0, activity.px(4));
        criteria = activity.chip("", "transaction-filter-criteria", view -> editCriteria());
        row.addView(criteria, new LinearLayout.LayoutParams(0, -2, 1));
        Button saved = activity.chip(tr("Saved filters", "Zapisane filtry"), "transaction-saved-filters", view -> saved());
        row.addView(saved, activity.apart(row, 0, 1));
        Button select = activity.chip(tr("Select", "Zaznacz"), "transaction-select", view -> list.toggleSelection());
        row.addView(select, activity.apart(row, 0, 1));
        return row;
    }

    void refresh() {
        int active = (current.first.isEmpty() && current.last.isEmpty() ? 0 : 1)
            + (current.status == 0 ? 0 : 1) + (current.field == 0 ? 0 : 1) + (current.needsCategory ? 1 : 0)
            + (current.flag == 0 ? 0 : 1) + (current.approval == 0 ? 0 : 1) + (current.comparison == 0 ? 0 : 1);
        criteria.setText(tr("Filters", "Filtry") + (active == 0 ? "" : " · " + active));
        list.search.setHint(current.field == 0 ? tr("Search transactions", "Szukaj transakcji")
            : tr("Search in field · ", "Szukaj w polu · ") + TransactionFilter.fields()[current.field]);
    }

    private void editCriteria() {
        TransactionFilter draft = snapshot();
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(activity.px(20), activity.px(8), activity.px(20), activity.px(12));
        LinearLayout.LayoutParams apart = new LinearLayout.LayoutParams(-1, -2);
        apart.topMargin = activity.px(6);
        Choice field = choice(tr("Search in", "Szukaj w"), TransactionFilter.fields(), draft.field, "transaction-search-field");
        body.addView(field.button, new LinearLayout.LayoutParams(apart));
        Choice status = choice(tr("Clearance status", "Status rozliczenia"), TransactionFilter.statuses(), draft.status, "transaction-clearance");
        body.addView(status.button, new LinearLayout.LayoutParams(apart));
        Button first = dateButton(true, draft);
        Button last = dateButton(false, draft);
        body.addView(first, apart);
        body.addView(last, new LinearLayout.LayoutParams(apart));
        Button clear = activity.chip(tr("Clear dates", "Wyczyść daty"), "transaction-clear-dates", v -> {
            draft.first = "";
            draft.last = "";
            dateLabel(first, true, draft.first);
            dateLabel(last, false, draft.last);
        });
        body.addView(clear, new LinearLayout.LayoutParams(apart));
        CheckBox uncategorized = new CheckBox(activity);
        uncategorized.setText(tr("Needs a category", "Bez kategorii"));
        PlusUi.id(uncategorized, "transaction-needs-category");
        uncategorized.setChecked(draft.needsCategory);
        body.addView(uncategorized);
        Choice approval = choice(tr("Approval", "Zatwierdzenie"), TransactionFilter.approvals(), draft.approval, "transaction-approval");
        body.addView(approval.button, new LinearLayout.LayoutParams(apart));
        Choice flag = choice(tr("Flag", "Flaga"), TransactionFilter.flags(), draft.flag, "transaction-flag");
        body.addView(flag.button, new LinearLayout.LayoutParams(apart));
        Choice comparison = choice(tr("Amount", "Kwota"), TransactionFilter.comparisons(), draft.comparison, "transaction-amount-comparison");
        body.addView(comparison.button, new LinearLayout.LayoutParams(apart));
        EditText amount = new EditText(activity);
        amount.setSingleLine(true);
        PlusUi.amount(amount);
        PlusUi.id(amount, "transaction-amount-threshold");
        amount.setHint(tr("Amount without sign", "Kwota bez znaku"));
        if (draft.comparison != 0) amount.setText(ScheduledActivity.plain(draft.threshold));
        body.addView(amount);
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(body);
        AlertDialog dialog = new PlusTheme.Alert(activity).setTitle(tr("Transaction filters", "Filtry transakcji"))
            .setView(scroll).setNegativeButton(tr("Cancel", "Anuluj"), null)
            .setPositiveButton(tr("Apply", "Zastosuj"), null).create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            if (!draft.first.isEmpty() && !draft.last.isEmpty() && draft.first.compareTo(draft.last) > 0) {
                Toast.makeText(activity, tr("The start date must be on or before the end date.",
                    "Data początkowa musi przypadać przed datą końcową lub tego samego dnia."), Toast.LENGTH_LONG).show();
                return;
            }
            draft.field = field.at;
            draft.status = status.at;
            draft.needsCategory = uncategorized.isChecked();
            draft.approval = approval.at;
            draft.flag = flag.at;
            draft.comparison = comparison.at;
            if (draft.comparison != 0) {
                try {
                    BigDecimal value = TypedAmount.parse(amount.getText().toString(), PlusLang.textLocale());
                    if (value.signum() < 0) throw new NumberFormatException();
                    draft.threshold = value.movePointRight(2).longValueExact();
                } catch (ArithmeticException | NumberFormatException error) {
                    amount.setError(tr("Enter an amount with up to two decimal places", "Podaj kwotę z maksymalnie dwoma miejscami po przecinku"));
                    amount.requestFocus();
                    return;
                }
            }
            dialog.dismiss();
            list.applyFilter(draft);
        });
    }

    /** One of a few values: a button like the dates, which opens the usual window with a list. */
    private static final class Choice {
        int at;
        Button button;
    }

    /** "Any flag" says what it is about, "Red" needs the title. */
    private String shown(String title, String label) {
        return (label.startsWith(tr("Any ", "Dowoln")) ? label : title + " · " + label) + "  ▾";
    }

    private Choice choice(String title, String[] labels, int selected, String description) {
        Choice choice = new Choice();
        choice.at = Math.max(0, Math.min(selected, labels.length - 1));
        choice.button = activity.chip(shown(title, labels[choice.at]), description, v -> new PlusTheme.Alert(activity).setTitle(title)
            .setSingleChoiceItems(labels, choice.at, (dialog, index) -> {
                choice.at = index;
                choice.button.setText(shown(title, labels[index]));
                dialog.dismiss();
            })
            .setNegativeButton(tr("Cancel", "Anuluj"), null).show());
        return choice;
    }

    private Button dateButton(boolean start, TransactionFilter draft) {
        Button button = activity.chip("", start ? "transaction-date-from" : "transaction-date-to", null);
        dateLabel(button, start, start ? draft.first : draft.last);
        button.setOnClickListener(view -> {
            PlusUi.pickDate(activity, start ? draft.first : draft.last, null, selected -> {
                if (start) draft.first = selected;
                else draft.last = selected;
                dateLabel(button, start, selected);
            });
        });
        return button;
    }

    private void dateLabel(Button button, boolean start, String value) {
        String label = start ? tr("Date from", "Data od") : tr("Date through", "Data do");
        button.setText(label + " · " + (value.isEmpty() ? tr("Any", "Dowolna") : PlusUi.day(value)));
    }

    private TransactionFilter snapshot() {
        current.query = list.search.getText().toString();
        current.account = list.account;
        current.payee = list.payee;
        current.sign = list.sign;
        current.order = list.order;
        try {
            return TransactionFilter.decode(current.encode());
        } catch (JSONException error) {
            throw new IllegalStateException(error);
        }
    }

    private JSONObject stored() {
        try {
            return new JSONObject(prefs.getString(budget, "{}"));
        } catch (JSONException error) {
            return new JSONObject();
        }
    }

    private void saved() {
        JSONObject values = stored();
        List<String> names = new ArrayList<>();
        Iterator<String> keys = values.keys();
        while (keys.hasNext()) names.add(keys.next());
        Collections.sort(names, String.CASE_INSENSITIVE_ORDER);
        List<String> choices = new ArrayList<>();
        choices.add(tr("Needs a category", "Bez kategorii"));
        choices.add(tr("Unreconciled", "Nieuzgodnione"));
        choices.addAll(names);
        choices.add(tr("Save current filter…", "Zapisz bieżący filtr…"));
        if (!names.isEmpty()) choices.add(tr("Delete a saved filter…", "Usuń zapisany filtr…"));
        new PlusTheme.Alert(activity).setTitle(tr("Saved filters", "Zapisane filtry"))
            .setItems(choices.toArray(new String[0]), (dialog, which) -> {
                if (which < 2) {
                    TransactionFilter shortcut = new TransactionFilter();
                    if (which == 0) shortcut.needsCategory = true;
                    else shortcut.status = TransactionFilter.UNRECONCILED;
                    list.applyFilter(shortcut);
                } else if (which < names.size() + 2) {
                    JSONObject value = values.optJSONObject(names.get(which - 2));
                    if (value != null) list.applyFilter(TransactionFilter.decode(value));
                } else if (which == names.size() + 2) {
                    save();
                } else {
                    delete(names);
                }
            }).setNegativeButton(tr("Cancel", "Anuluj"), null).show();
    }

    private void save() {
        TransactionFilter filter = snapshot();
        EditText name = new EditText(activity);
        name.setHint(tr("Filter name", "Nazwa filtra"));
        PlusUi.id(name, "transaction-filter-name");
        AlertDialog dialog = PlusUi.typing(new PlusTheme.Alert(activity).setTitle(tr("Save filter", "Zapisz filtr"))
            .setNegativeButton(tr("Cancel", "Anuluj"), null).setPositiveButton(tr("Save", "Zapisz"), null), name);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String key = name.getText().toString().trim();
            if (key.isEmpty()) {
                name.setError(tr("Enter a name", "Podaj nazwę"));
                return;
            }
            JSONObject values = stored();
            if (values.has(key)) {
                new PlusTheme.Alert(activity).setTitle(tr("Replace saved filter?", "Zastąpić zapisany filtr?"))
                    .setMessage(key).setNegativeButton(tr("Cancel", "Anuluj"), null)
                    .setPositiveButton(tr("Replace", "Zastąp"), (confirm, ignored) -> store(values, key, filter, dialog)).show();
            } else {
                store(values, key, filter, dialog);
            }
        });
    }

    private void store(JSONObject values, String key, TransactionFilter filter, AlertDialog dialog) {
        try {
            values.put(key, filter.encode());
            prefs.edit().putString(budget, values.toString()).apply();
            dialog.dismiss();
        } catch (JSONException error) {
            Toast.makeText(activity, tr("Could not save filter", "Nie udało się zapisać filtra"), Toast.LENGTH_SHORT).show();
        }
    }

    private void delete(List<String> names) {
        new PlusTheme.Alert(activity).setTitle(tr("Delete a saved filter", "Usuń zapisany filtr"))
            .setItems(names.toArray(new String[0]), (picker, index) -> {
                String name = names.get(index);
                new PlusTheme.Alert(activity).setTitle(tr("Delete saved filter?", "Usunąć zapisany filtr?"))
                    .setMessage(name).setNegativeButton(tr("Cancel", "Anuluj"), null)
                    .setPositiveButton(tr("Delete", "Usuń"), (confirm, ignored) -> {
                        JSONObject values = stored();
                        values.remove(name);
                        prefs.edit().putString(budget, values.toString()).apply();
                    }).show();
            }).setNegativeButton(tr("Cancel", "Anuluj"), null).show();
    }
}
