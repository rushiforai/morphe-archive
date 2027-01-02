package org.classicbudget.patch;

import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;
import java.util.List;

/** Category management dialogs of the budget screen (writes through CategoryStore). */
final class BudgetCategoryActions {
    private final BudgetActivity activity;

    BudgetCategoryActions(BudgetActivity activity) { this.activity = activity; }

    static String tr(String en, String pl) { return PlusLang.tr(en, pl); }

    CategoryStore store() { return new CategoryStore(activity.store); }

    interface Edit { void run() throws Exception; }

    /** Runs one change, sends it like a budget edit and redraws the month. False: nothing was saved and the reason is shown. */
    boolean apply(Edit edit) {
        boolean saved = false;
        try {
            edit.run();
            saved = true;
            boolean syncing = activity.store.syncing;
            Toast.makeText(activity, syncing ? tr("Saved. Sending now.", "Zapisano. Wysyłam.")
                : tr("Saved. Sent with the next sync.", "Zapisano. Wyślę przy synchronizacji."), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            new PlusTheme.Alert(activity).setMessage(e.getMessage()).setPositiveButton("OK", null).show();
        }
        activity.render();
        return saved;
    }

    interface Text { void accept(String text) throws Exception; }

    void ask(String title, String current, String description, boolean multiLine, Text then) {
        EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            | (multiLine ? InputType.TYPE_TEXT_FLAG_MULTI_LINE : 0));
        if (multiLine) input.setMinLines(3);
        input.setSingleLine(!multiLine);
        if (current != null) { input.setText(current); input.setSelection(current.length()); }
        PlusUi.id(input, description);
        input.setTextColor(BudgetUi.text(activity));
        android.widget.LinearLayout body = BudgetUi.column(activity, 20);
        body.addView(input);
        android.app.AlertDialog dialog = new PlusTheme.Alert(activity).setTitle(title).setView(body)
            .setNegativeButton(tr("Cancel", "Anuluj"), null)
            .setPositiveButton(tr("Save", "Zapisz"), null).create();
        // In a longer note the keyboard's key starts a new line.
        if (!multiLine) PlusUi.typing(dialog, input);
        dialog.show();
        // Stays open with the typed text when it cannot be saved, e.g. when the name is already used.
        dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (dialog.isShowing() && apply(() -> then.accept(input.getText().toString()))) dialog.dismiss();
        });
    }

    boolean allowed(CategoryStore.Item item) {
        String why = store().blocked(item);
        if (why == null) return true;
        if (item != null) activity.refused(item.name, why);
        else new PlusTheme.Alert(activity).setMessage(why).setPositiveButton("OK", null).show();
        return false;
    }

    // ---- from the category menu --------------------------------------------------------------

    void rename(BudgetStore.Row row) {
        CategoryStore.Item item = store().category(row.categoryGuid);
        if (!allowed(item)) return;
        ask(tr("Rename category", "Zmień nazwę kategorii"), item.name, "category-name", false,
            text -> store().renameCategory(row.categoryGuid, text));
    }

    void note(BudgetStore.Row row) {
        CategoryStore.Item item = store().category(row.categoryGuid);
        if (!allowed(item)) return;
        ask(tr("Category note", "Notatka kategorii") + " · " + row.name, store().note(row.categoryGuid, false), "category-note", true,
            text -> store().noteCategory(row.categoryGuid, text));
    }

    void hide(BudgetStore.Row row) {
        CategoryStore.Item item = store().category(row.categoryGuid);
        if (!allowed(item)) return;
        new PlusTheme.Alert(activity).setTitle(tr("Hide category", "Ukryj kategorię") + " · " + row.name)
            .setMessage(tr("The category moves to Hidden categories, as on the desktop. Its transactions and budget stay; you can show it again from Categories → Hidden categories.",
                "Kategoria przejdzie do ukrytych, jak na komputerze. Jej transakcje i budżet zostają; przywrócisz ją w Kategorie → Ukryte kategorie."))
            .setNegativeButton(tr("Cancel", "Anuluj"), null)
            .setPositiveButton(tr("Hide", "Ukryj"), (d, w) -> apply(() -> store().hide(row.categoryGuid))).show();
    }

    // ---- group header ----------------------------------------------------------------------------

    void group(String groupGuid, String groupName) {
        if (!CategoryStore.editableGroup(groupGuid)) return;
        String[] labels = {tr("Add a category", "Dodaj kategorię"), tr("Rename group", "Zmień nazwę grupy"), tr("Group note", "Notatka grupy")};
        new PlusTheme.Alert(activity).setTitle(groupName)
            .setItems(labels, (d, which) -> {
                if (which == 0) ask(tr("New category in ", "Nowa kategoria w grupie ") + groupName, null, "category-new-name", false,
                    text -> add(groupGuid, text));
                CategoryStore.Item item = store().group(groupGuid);
                if (which == 1 && allowed(item)) ask(tr("Rename group", "Zmień nazwę grupy"), item.name, "group-name", false,
                    text -> store().renameGroup(groupGuid, text));
                if (which == 2 && allowed(item)) ask(tr("Group note", "Notatka grupy") + " · " + groupName, store().note(groupGuid, true),
                    "group-note", true, text -> store().noteGroup(groupGuid, text));
            })
            .setNegativeButton(tr("Close", "Zamknij"), null).show();
    }

    // ---- Categories chip -------------------------------------------------------------------------

    void menu() {
        String[] labels = {tr("Add a group", "Dodaj grupę"), tr("Add a category", "Dodaj kategorię"),
            tr("Rename or describe a group", "Zmień nazwę lub notatkę grupy"), tr("Hidden categories", "Ukryte kategorie")};
        new PlusTheme.Alert(activity).setTitle(tr("Categories", "Kategorie"))
            .setItems(labels, (d, which) -> {
                if (which == 0) ask(tr("New group", "Nowa grupa"), null, "group-new-name", false, text -> store().addGroup(text));
                if (which == 1) chooseGroup(tr("Add a category to…", "Dodaj kategorię do…"), g ->
                    ask(tr("New category in ", "Nowa kategoria w grupie ") + g.name, null, "category-new-name", false, text -> add(g.guid, text)));
                if (which == 2) chooseGroup(tr("Choose a group", "Wybierz grupę"), g -> group(g.guid, g.name));
                if (which == 3) hidden();
            })
            .setNegativeButton(tr("Close", "Zamknij"), null).show();
    }

    interface Group { void accept(CategoryStore.Item group); }

    /** A new category in a folded group would not be seen: the group unfolds. */
    private void add(String groupGuid, String name) throws Exception {
        store().addCategory(groupGuid, name);
        activity.fold(groupGuid, false);
    }

    void chooseGroup(String title, Group then) {
        List<CategoryStore.Item> groups = store().groups();
        String[] names = new String[groups.size()];
        for (int i = 0; i < names.length; i++) names[i] = groups.get(i).name;
        new PlusTheme.Alert(activity).setTitle(title)
            .setItems(names, (d, which) -> then.accept(groups.get(which)))
            .setNegativeButton(tr("Cancel", "Anuluj"), null).show();
    }

    void hidden() {
        List<CategoryStore.Item> hidden = store().hidden();
        if (hidden.isEmpty()) {
            new PlusTheme.Alert(activity).setMessage(tr("No hidden categories.", "Brak ukrytych kategorii.")).setPositiveButton("OK", null).show();
            return;
        }
        String[] names = new String[hidden.size()];
        for (int i = 0; i < names.length; i++) {
            String[] p = CategoryStore.hiddenParts(hidden.get(i).name);
            names[i] = p == null ? hidden.get(i).name : p[1] + "  (" + p[0] + ")";
        }
        new PlusTheme.Alert(activity).setTitle(tr("Hidden categories: tap to show", "Ukryte kategorie: dotknij, aby przywrócić"))
            .setItems(names, (d, which) -> {
                CategoryStore.Item item = hidden.get(which);
                if (allowed(item)) apply(() -> store().unhide(item.guid));
            })
            .setNegativeButton(tr("Close", "Zamknij"), null).show();
    }
}
