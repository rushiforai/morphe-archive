package org.classicbudget.patch;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.Locale;
import org.json.JSONObject;

/** Shows the actual versions from the active budget and permits supported, explicit repairs. */
public final class ConflictReviewActivity extends PlusScreen {
    private LinearLayout content;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setTitle(tr("Sync conflicts", "Konflikty synchronizacji"));
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int inset = dp(16);
        content.setPadding(inset, inset, inset, inset);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        setContentView(scroll);
        PlusUi.bar(this);
        load();
    }

    private void load() {
        content.removeAllViews();
        String id = SyncHealth.selected(this);
        if (id == null) {
            text(tr("Open a synced budget first.", "Najpierw otwórz synchronizowany budżet."), 16);
            return;
        }
        text(tr("Checking saved conflicts…", "Sprawdzam zapisane konflikty…"), 16);
        Context app = getApplicationContext();
        SyncHealth.READER.execute(() -> {
            try {
                // Waits for a running sync; the records are read again with every attempt.
                Lists lists = BudgetFile.read(app.getDatabasePath(id), BudgetFile.PATIENCE,
                    db -> new Lists(db, ConflictStore.active(app, id)));
                boolean folder = BackendSelector.FOLDER.equals(BackendSelector.chosen());
                java.util.List<FolderConflictReview.Entry> files = Collections.emptyList();
                String fileIssue = null;
                if (folder) {
                    try {
                        files = FolderConflictReview.scan(app, id);
                    } catch (Exception unreadable) {
                        fileIssue = tr("Could not list conflict files. Check access to the shared folder.",
                            "Nie udało się odczytać kopii konfliktowych. Sprawdź dostęp do udostępnionego folderu.");
                    }
                }
                java.util.List<FolderConflictReview.Entry> shown = files;
                String problem = fileIssue;
                runOnUiThread(() -> render(id, lists.cards, lists.changed, lists.sameSchedule, folder, shown, problem));
            } catch (Exception unreadable) {
                runOnUiThread(() -> unavailable(tr("Saved conflicts could not be read.",
                    "Nie udało się odczytać zachowanych konfliktów.")));
            }
        });
    }

    /** The saved conflicts of the budget: to choose, edited again later, and the same scheduled entry twice. */
    private static final class Lists {
        final ArrayList<Card> cards = new ArrayList<>(), changed = new ArrayList<>(), sameSchedule = new ArrayList<>();

        Lists(SQLiteDatabase db, JSONObject records) throws Exception {
            boolean writable = canWrite(db);
            // Conflicts that a later sync settled are hidden first, so grouping never sees them.
            // Conflicts edited again afterwards are listed apart, for comparison only.
            ArrayList<String> settled = new ArrayList<>();
            for (Iterator<String> keys = records.keys(); keys.hasNext();) {
                String key = keys.next();
                if (ConflictResolution.resolvedVersion(db, key) != null) continue;
                JSONObject record = records.getJSONObject(key);
                if (ConflictResolution.settledLater(db, record)) settled.add(key);
                else if (ConflictResolution.changedSince(db, record)) {
                    settled.add(key);
                    changed.add(new Card(key, record.getString("sha256"),
                        new JSONObject(record.getString("payload")), null, null, null, null));
                } else if (ConflictResolution.sameScheduledEntry(db, record)) {
                    // Both devices entered the same schedule: identical, nothing to choose; shown as settled.
                    settled.add(key);
                    sameSchedule.add(new Card(key, record.getString("sha256"),
                        new JSONObject(record.getString("payload")), null, null, null, null));
                }
            }
            for (String key : settled) records.remove(key);
            for (Iterator<String> keys = records.keys(); keys.hasNext();) {
                String key = keys.next();
                JSONObject record = records.getJSONObject(key);
                JSONObject payload = new JSONObject(record.getString("payload"));
                String chosen = ConflictResolution.resolvedVersion(db, key);
                ConflictResolution.Options options = chosen == null && writable
                    ? ConflictResolution.options(db, key, payload) : null;
                GroupedConflictResolution.Plan group = chosen == null && writable && options == null
                    ? GroupedConflictResolution.options(db, records, key) : null;
                if (group != null && !key.equals(group.key())) continue;
                cards.add(new Card(key, record.getString("sha256"), payload, options, group, chosen,
                    sendState(db, payload, chosen)));
            }
            Collections.sort(cards, (a, b) -> a.key.compareTo(b.key)); // API 23: no List.sort / Comparator.comparing
            Collections.sort(changed, (a, b) -> a.key.compareTo(b.key));
            Collections.sort(sameSchedule, (a, b) -> a.key.compareTo(b.key));
        }
    }

    private static boolean canWrite(SQLiteDatabase db) {
        try (Cursor cursor = db.rawQuery("SELECT value FROM keyValue WHERE name='budgetFolder'", null)) {
            return cursor.moveToFirst() && ConflictResolution.enabled(cursor.getString(0));
        }
    }

    private static String sendState(SQLiteDatabase db, JSONObject payload, String version) throws Exception {
        if (version == null) return null;
        String guid = payload.getJSONObject("local").getJSONObject("row").getString("guid");
        try (Cursor cursor = db.rawQuery("SELECT version,synced FROM txnTable WHERE guid=?", new String[]{guid})) {
            if (!cursor.moveToFirst() || !version.equals(cursor.getString(0))) return "changed";
            return cursor.getInt(1) == 0 ? "pending" : "sent";
        }
    }

    private void render(String id, java.util.List<Card> records, java.util.List<Card> changed,
                        java.util.List<Card> sameSchedule, boolean folder,
                        java.util.List<FolderConflictReview.Entry> files, String fileIssue) {
        if (isFinishing() || isDestroyed()) return;
        content.removeAllViews();
        text(tr("Transaction conflicts", "Konflikty transakcji"), 20);
        if (records.isEmpty() && changed.isEmpty() && sameSchedule.isEmpty()) text(tr("No saved transaction conflicts for this budget.",
            "W tym budżecie nie ma zapisanych konfliktów transakcji."), 16);
        else if (records.isEmpty()) text(tr("No conflicts need your choice.",
            "Żaden konflikt nie wymaga wyboru."), 16);
        SharedPreferences health = SyncHealth.prefs(this);
        if (health.getBoolean(id + ConflictStore.FULL, false)) {
            // Shown until everything saved here is settled; then there is room for new conflicts again.
            if (records.isEmpty()) health.edit().remove(id + ConflictStore.FULL).apply();
            text(tr("⚠ Not every conflict could be saved. The missing ones are not on this list: this phone kept its own version of those transactions.",
                "⚠ Nie wszystkie konflikty udało się zapisać. Brakujących nie ma na tej liście: na tym telefonie zostały jego własne wersje tych transakcji."), 15);
        }
        if (health.getBoolean(id + ConflictStore.DAMAGED, false)) {
            text(tr("⚠ The file with saved conflicts was damaged. Earlier conflicts are not on this list: this phone kept its own version of those transactions. New conflicts are saved again.",
                "⚠ Plik z zapisanymi konfliktami był uszkodzony. Wcześniejszych konfliktów nie ma na tej liście: na tym telefonie zostały jego własne wersje tych transakcji. Nowe konflikty znów się zapisują."), 15);
            button(tr("OK, understood", "Rozumiem"), "conflict-damaged-ok", () -> {
                health.edit().remove(id + ConflictStore.DAMAGED).apply();
                load();
            });
        }
        for (Card card : records) {
            if (card.chosen != null) {
                switch (card.sendState) {
                    case "sent": text(folder ? tr("Resolution written to the shared folder", "Rozstrzygnięcie zapisane w udostępnionym folderze")
                        : tr("Resolution sent", "Rozstrzygnięcie wysłane"), 17); break;
                    case "pending": text(tr("Resolved on this phone · waiting to sync", "Rozwiązano na telefonie · czeka na synchronizację"), 17); break;
                    default: text(tr("Reviewed · the transaction changed again", "Sprawdzono · transakcja zmieniła się ponownie"), 17);
                }
            }
            if (card.group != null) {
                text(groupTitle(card.group.kind), 18);
                text(tr("On this phone", "Na tym telefonie"), 17);
                text(groupDetails(card.group, false), 15);
                text(tr("From the other device", "Z drugiego urządzenia"), 17);
                text(groupDetails(card.group, true), 15);
                button(tr("Choose a version", "Wybierz wersję"), "conflict-choose-version:" + card.key,
                    () -> confirmGroup(id, card));
                continue;
            }
            JSONObject local = card.payload.optJSONObject("local").optJSONObject("row");
            JSONObject incoming = card.payload.optJSONObject("incoming");
            JSONObject names = card.payload.optJSONObject("display");
            text(tr("On this phone", "Na tym telefonie"), 17);
            text(details(local, names, "local", true), 15);
            text(tr("From the other device", "Z drugiego urządzenia"), 17);
            text(details(incoming, names, "incoming", false), 15);
            if (card.options != null && (card.options.amountDiffers() || card.options.categoryDiffers())) {
                button(tr("Choose values", "Wybierz wartości"), "conflict-choose-values",
                    () -> confirmFinancial(id, card, note(local), note(incoming)));
            } else if (card.options != null) {
                button(tr("Keep the memo from this phone", "Zachowaj notatkę z telefonu"), "conflict-keep-local",
                    () -> confirmNote(id, card, note(local), false));
                button(tr("Keep the memo from the other device", "Zachowaj notatkę z drugiego urządzenia"), "conflict-keep-remote",
                    () -> confirmNote(id, card, note(incoming), false));
                button(tr("Edit the result", "Edytuj wynik"), "conflict-edit",
                    () -> confirmNote(id, card, note(local), true));
            } else if (card.chosen == null) {
                text(tr("You can compare both versions here. Plus cannot save a choice for this kind of difference yet "
                    + "(for example a cleared transaction, or both versions not yet synchronized to this phone); "
                    + "edit the transaction itself if one version is wrong.",
                    "Tu można porównać obie wersje. Plus nie umie jeszcze zapisać wyboru dla takiej różnicy "
                    + "(np. transakcja rozliczona albo obie wersje jeszcze niezsynchronizowane na tym telefonie); "
                    + "jeśli któraś wersja jest zła, popraw samą transakcję."), 14);
            }
        }
        if (!sameSchedule.isEmpty()) {
            text(tr("Settled: the same scheduled transaction", "Rozstrzygnięte samo: to samo zlecenie stałe"), 20);
            text(tr("Both devices entered the same due schedule before they saw each other's change. YNAB 4 gives it "
                + "the same transaction, so there is one entry and both versions are identical. Nothing to do.",
                "Oba urządzenia wprowadziły to samo zlecenie stałe, zanim zobaczyły nawzajem swoje zmiany. YNAB 4 "
                + "tworzy z niego tę samą transakcję, więc wpis jest jeden, a obie wersje są identyczne. Nic nie trzeba robić."), 14);
            for (Card card : sameSchedule) {
                JSONObject names = card.payload.optJSONObject("display");
                folded(card, () -> text(details(card.payload.optJSONObject("local").optJSONObject("row"), names, "local", true), 15));
            }
        }
        if (!changed.isEmpty()) {
            text(tr("Changed since the conflict", "Zmienione od czasu konfliktu"), 20);
            text(tr("These transactions were edited again later, so the newer edit decided what they hold. "
                + "They need nothing from you; both old versions are shown only for comparison.",
                "Te transakcje edytowano później jeszcze raz, więc o ich treści zdecydowała nowsza zmiana. "
                + "Nic nie trzeba robić; obie dawne wersje są tylko do porównania."), 14);
            for (Card card : changed) {
                JSONObject names = card.payload.optJSONObject("display");
                folded(card, () -> {
                    text(tr("Then on this phone", "Wtedy na tym telefonie"), 17);
                    text(details(card.payload.optJSONObject("local").optJSONObject("row"), names, "local", true), 15);
                    text(tr("Then from the other device", "Wtedy z drugiego urządzenia"), 17);
                    text(details(card.payload.optJSONObject("incoming"), names, "incoming", false), 15);
                });
            }
        }
        if (folder) {
            text(tr("Conflicting files in the shared folder", "Konflikty plików w udostępnionym folderze"), 20);
            if (fileIssue != null) text(fileIssue, 15);
            else if (files.isEmpty()) text(tr("No conflict copies found.", "Nie znaleziono kopii konfliktowych."), 15);
            for (FolderConflictReview.Entry entry : files) {
                text((entry.folder.isEmpty() ? "" : entry.folder + "/") + entry.name, 15);
                if (entry.duplicate) {
                    button(tr("Archive identical copy", "Zarchiwizuj identyczną kopię"), "conflict-archive-file",
                        () -> confirmFile(id, entry));
                } else {
                    text(tr("Keep both files for review. A difference or a missing original needs a separate recovery.",
                        "Zachowaj oba pliki do sprawdzenia. Różnica treści lub brak oryginału wymaga osobnego odzyskiwania."), 14);
                }
            }
        }
    }

    /** A settled conflict as one line, "15 Dec 2026 · Shop · -12.00"; a tap shows or hides both versions. */
    private void folded(Card card, Runnable fill) {
        JSONObject row = card.payload.optJSONObject("local").optJSONObject("row");
        String who = card.payload.optJSONObject("display").optString("localPayee", "");
        // ConflictStore keeps a placeholder for a missing payee, in the language of that moment.
        if (who.isEmpty() || row.isNull("payeeId") || who.equals("(no data)") || who.equals("(brak danych)")) who = note(row);
        String amount;
        try {
            amount = formatMoney(new BigDecimal(row.getString("amount")).movePointLeft(2));
        } catch (Exception absent) {
            amount = tr("unknown", "brak danych");
        }
        String line = PlusUi.day(row.optString("date")) + (who.isEmpty() ? "" : " · " + who) + " · " + amount;
        LinearLayout page = content;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(12), 0, 0, dp(8));
        box.setVisibility(android.view.View.GONE);
        TextView head = new TextView(this);
        head.setText("▸ " + line);
        head.setTextSize(16);
        head.setGravity(android.view.Gravity.CENTER_VERTICAL);
        head.setMinHeight(dp(48));
        PlusUi.id(head, "conflict-settled:" + card.key);
        head.setContentDescription(line + ", " + tr("tap to compare", "dotknij, aby porównać"));
        PlusUi.opened(head, false);
        head.setOnClickListener(v -> {
            boolean open = box.getVisibility() != android.view.View.VISIBLE;
            if (open && box.getChildCount() == 0) {
                // text() and button() write to the current box.
                content = box;
                try {
                    fill.run();
                } finally {
                    content = page;
                }
            }
            box.setVisibility(open ? android.view.View.VISIBLE : android.view.View.GONE);
            head.setText((open ? "▾ " : "▸ ") + line);
            PlusUi.opened(head, open);
            PlusUi.reveal(head, box);
        });
        page.addView(head);
        page.addView(box);
    }

    private static String groupTitle(GroupedConflictResolution.Kind kind) {
        switch (kind) {
            case TRANSFER: return tr("Transfer conflict", "Konflikt transferu");
            case SPLIT: return tr("Split transaction conflict", "Konflikt podziału");
            case VERSION: return tr("Edited on two devices", "Edycja na dwóch urządzeniach");
            case TRANSFER_END: return tr("Transfer on one device, expense on the other",
                "Transfer na jednym urządzeniu, wydatek na drugim");
            default: return tr("Deletion and edit conflict", "Usunięcie i równoległa edycja");
        }
    }

    private static String groupDetails(GroupedConflictResolution.Plan group, boolean remote) {
        ArrayList<String> lines = new ArrayList<>();
        if (group.whole) {
            for (GroupedConflictResolution.Entry entry : group.entries) versionLines(lines, entry.root, remote);
            return android.text.TextUtils.join("\n", lines);
        }
        for (GroupedConflictResolution.Entry entry : group.entries) {
            lines.add(entry.root.accountName);
            for (GroupedConflictResolution.Row row : entry.rows) {
                if (row.added && !remote) continue;
                if (row.deleted(remote)) {
                    // A split part this version removed: name it, or the two sides look alike.
                    lines.add(row == entry.root ? tr("Deleted", "Usunięta")
                        : tr("Part removed · ", "Usunięta część · ")
                            + formatMoney(BigDecimal.valueOf(row.amount(false), 2))
                            + (row.localCategoryName.isEmpty() ? "" : " · " + row.localCategoryName));
                    continue;
                }
                String category = remote ? row.incomingCategoryName : row.localCategoryName;
                String amount = formatMoney(BigDecimal.valueOf(row.amount(remote), 2));
                String memo = row.memo(remote);
                lines.add(amount + (category.isEmpty() ? "" : " · " + category)
                    + (memo == null || memo.isEmpty() ? "" : " · " + memo));
            }
        }
        return android.text.TextUtils.join("\n", lines);
    }

    /** One version of a row taken whole: date and account, amount, payee and category, state, memo. */
    private static void versionLines(ArrayList<String> lines, GroupedConflictResolution.Row row, boolean remote) {
        if (row.deleted(remote)) {
            lines.add(row.accountName + " · " + tr("Deleted", "Usunięta"));
            return;
        }
        String payee = row.payeeName(remote);
        String category = remote ? row.incomingCategoryName : row.localCategoryName;
        String memo = row.memo(remote);
        lines.add(PlusUi.day(row.date(remote)) + " · " + row.accountName(remote));
        lines.add(formatMoney(BigDecimal.valueOf(row.amount(remote), 2))
            + (payee.isEmpty() ? "" : " · " + payee) + (category.isEmpty() ? "" : " · " + category));
        // Flag, check number and approval are part of the chosen version too: without them two versions that
        // differ only there would look identical.
        StringBuilder state = new StringBuilder(clearedLabel(row.cleared(remote)));
        if (row.accepted(true) != row.accepted(false))
            state.append(" · ").append(row.accepted(remote) ? tr("Approved", "Zatwierdzona")
                : tr("Not approved", "Niezatwierdzona"));
        String flag = row.flag(remote);
        if (flag != null) state.append(" · ").append(flagLabel(flag));
        String check = row.checkNo(remote);
        if (!check.isEmpty()) state.append(" · ").append(tr("Check ", "Czek ")).append(check);
        lines.add(state.toString());
        if (memo != null && !memo.isEmpty()) lines.add(memo);
    }

    private static String clearedLabel(String wire) {
        if ("Cleared".equals(wire)) return tr("Cleared", "Rozliczona");
        if ("Reconciled".equals(wire)) return tr("Reconciled", "Uzgodniona");
        return tr("Uncleared", "Nierozliczona");
    }

    private static String flagLabel(String wire) {
        switch (wire) {
            case "Red": return tr("Red flag", "Flaga czerwona");
            case "Orange": return tr("Orange flag", "Flaga pomarańczowa");
            case "Yellow": return tr("Yellow flag", "Flaga żółta");
            case "Green": return tr("Green flag", "Flaga zielona");
            case "Blue": return tr("Blue flag", "Flaga niebieska");
            case "Purple": return tr("Purple flag", "Flaga fioletowa");
            default: return tr("Flag ", "Flaga ") + wire;
        }
    }

    private void confirmGroup(String id, Card card) {
        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(20);
        fields.setPadding(padding, 0, padding, dp(8));
        String local = card.group.kind == GroupedConflictResolution.Kind.DELETION
            && card.group.entries.get(0).root.deleted(false) ? tr("Keep the deletion", "Zachowaj usunięcie")
            : tr("Use the version on this phone", "Użyj wersji z telefonu");
        String other = card.group.kind == GroupedConflictResolution.Kind.DELETION
            && card.group.entries.get(0).root.deleted(true) ? tr("Keep the deletion", "Zachowaj usunięcie")
            : tr("Use the other device's version", "Użyj wersji z drugiego urządzenia");
        FieldChoices choice = addChoices(fields, tr("Version", "Wersja"), local, other, "version");
        AlertDialog dialog = new PlusTheme.Alert(this).setTitle(groupTitle(card.group.kind)).setView(fields)
            .setNegativeButton(tr("Cancel", "Anuluj"), null)
            .setPositiveButton(tr("Save result", "Zapisz wynik"), (ignored, which) ->
                runRepair(() -> GroupedConflictResolution.resolve(getApplicationContext(), id, card.key,
                    card.group.revision(), remote(choice)),
                    tr("The result was saved on this phone.", "Wynik zapisano na tym telefonie."))).show();
        Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        save.setEnabled(false);
        choice.group.setOnCheckedChangeListener((group, checked) -> save.setEnabled(selected(choice)));
    }

    private void confirmNote(String id, Card card, String memo, boolean edit) {
        AlertDialog.Builder confirmation = new PlusTheme.Alert(this)
            .setTitle(tr("Resolve memo conflict", "Rozwiąż konflikt notatki"))
            .setMessage(tr("This saves one new version of the same transaction. Plus will recheck the saved versions first.",
                "Powstanie jedna nowa wersja tej samej transakcji. Plus najpierw ponownie sprawdzi zachowane wersje."))
            .setNegativeButton(tr("Cancel", "Anuluj"), null);
        EditText input = new EditText(this);
        if (edit) {
            input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(4000)});
            input.setText(memo);
            input.setHint(tr("Memo to keep", "Notatka do zachowania"));
            confirmation.setView(input);
        }
        confirmation.setPositiveButton(tr("Save result", "Zapisz wynik"), (dialog, which) -> {
            String chosen = edit ? input.getText().toString() : memo;
            runRepair(() -> ConflictResolution.resolve(getApplicationContext(), id, card.key, card.hash, chosen, false, false),
                tr("The result was saved on this phone.", "Wynik zapisano na tym telefonie."));
        }).show();
    }

    private void confirmFinancial(String id, Card card, String localMemo, String incomingMemo) {
        ConflictResolution.Options options = card.options;
        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(20);
        fields.setPadding(padding, 0, padding, dp(8));
        FieldChoices amounts = options.amountDiffers() ? addChoices(fields, tr("Amount", "Kwota"),
            formatMoney(BigDecimal.valueOf(options.localAmount, 2)),
            formatMoney(BigDecimal.valueOf(options.incomingAmount, 2)), "amount") : null;
        FieldChoices categories = options.categoryDiffers() ? addChoices(fields, tr("Category", "Kategoria"),
            options.localCategory.name, options.incomingCategory.name, "category") : null;
        FieldChoices notes = options.noteDiffers ? addChoices(fields, tr("Memo", "Notatka"),
            shownNote(localMemo), shownNote(incomingMemo), "note") : null;
        ScrollView scroll = new ScrollView(this);
        scroll.addView(fields);
        AlertDialog dialog = new PlusTheme.Alert(this)
            .setTitle(tr("Resolve transaction conflict", "Rozwiąż konflikt transakcji"))
            .setMessage(tr("Choose a value for each difference. Plus will save one new version of this transaction.",
                "Wybierz wartość dla każdej różnicy. Plus zapisze jedną nową wersję tej transakcji."))
            .setView(scroll)
            .setNegativeButton(tr("Cancel", "Anuluj"), null)
            .setPositiveButton(tr("Save result", "Zapisz wynik"), (ignored, which) -> {
                String memo = remote(notes) ? incomingMemo : localMemo;
                runRepair(() -> ConflictResolution.resolve(getApplicationContext(), id, card.key, card.hash, memo,
                    remote(amounts), remote(categories)),
                    tr("The result was saved on this phone.", "Wynik zapisano na tym telefonie."));
            }).show();
        Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        save.setEnabled(false);
        RadioGroup.OnCheckedChangeListener selection = (group, checked) ->
            save.setEnabled(selected(amounts) && selected(categories) && selected(notes));
        for (FieldChoices field : new FieldChoices[]{amounts, categories, notes}) {
            if (field != null) field.group.setOnCheckedChangeListener(selection);
        }
    }

    private FieldChoices addChoices(LinearLayout fields, String title, String local, String incoming, String field) {
        TextView heading = new TextView(this);
        heading.setText(title);
        heading.setTextSize(17);
        heading.setPadding(0, dp(9), 0, 0);
        fields.addView(heading);
        RadioGroup group = new RadioGroup(this);
        group.setOrientation(RadioGroup.VERTICAL);
        group.addView(choice(tr("This phone · ", "Ten telefon · ") + local, field + "-local"));
        RadioButton other = choice(tr("Other device · ", "Drugie urządzenie · ") + incoming, field + "-remote");
        group.addView(other);
        fields.addView(group);
        return new FieldChoices(group, other.getId());
    }

    private RadioButton choice(String value, String field) {
        RadioButton button = new RadioButton(this);
        button.setId(View.generateViewId());
        button.setText(value);
        PlusUi.id(button, "conflict-" + field);
        button.setMinHeight(dp(48));
        return button;
    }

    private static boolean selected(FieldChoices choices) {
        return choices == null || choices.group.getCheckedRadioButtonId() != -1;
    }

    private static boolean remote(FieldChoices choices) {
        return choices != null && choices.group.getCheckedRadioButtonId() == choices.remote;
    }

    private void confirmFile(String id, FolderConflictReview.Entry entry) {
        new PlusTheme.Alert(this).setTitle(tr("Archive identical copy?", "Zarchiwizować identyczną kopię?"))
            .setMessage(tr("Plus will verify both files again. The original stays in place. The copy gets a backup name in its folder.",
                "Plus ponownie porówna oba pliki. Oryginał zostanie na miejscu. Kopia dostanie nazwę zapasową w swoim folderze."))
            .setNegativeButton(tr("Cancel", "Anuluj"), null)
            .setPositiveButton(tr("Archive", "Archiwizuj"), (dialog, which) -> runRepair(() -> {
                FolderConflictReview.archiveDuplicate(getApplicationContext(), id, entry);
                SyncHealth.retry(getApplicationContext(), id);
            }, tr("The identical copy was archived.", "Zarchiwizowano identyczną kopię.")))
            .show();
    }

    private interface Repair { void run() throws Exception; }

    private void runRepair(Repair operation, String success) {
        SyncHealth.READER.execute(() -> {
            String message;
            try {
                operation.run();
                PlusDiagnostics.record(this, PlusDiagnostics.Event.CONFLICT_REPAIR_OK);
                message = success;
            } catch (Exception failure) {
                PlusDiagnostics.record(this, PlusDiagnostics.Event.CONFLICT_REPAIR_FAILED);
                message = tr("Plus could not confirm the repair. Review the latest state.",
                    "Plus nie mógł potwierdzić naprawy. Sprawdź aktualny stan.");
            }
            String feedback = message;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(this, feedback, Toast.LENGTH_LONG).show();
                load();
            });
        });
    }

    private void unavailable(String message) {
        if (isFinishing() || isDestroyed()) return;
        content.removeAllViews();
        text(message, 16);
    }

    private static String details(JSONObject row, JSONObject names, String side, boolean local) {
        String money = tr("unknown", "brak danych");
        try {
            BigDecimal amount = new BigDecimal(row.getString("amount"));
            if (local) amount = amount.movePointLeft(2);
            money = formatMoney(amount);
        } catch (Exception absent) { }
        String memo = note(row);
        return tr("Memo · ", "Notatka · ") + shownNote(memo) + "\n"
            + tr("Amount · ", "Kwota · ") + money + "\n"
            + displayField(names, side, "Account", tr("Account", "Konto"))
            + displayField(names, side, "Payee", tr("Payee", "Płatnik"))
            + displayField(names, side, "Category", tr("Category", "Kategoria"))
            + tr("Date · ", "Data · ") + PlusUi.day(row.optString("date"))
            + ((local ? row.optInt("deleted") != 0 : row.optBoolean("isTombstone")) ? tr("\nDeleted", "\nUsunięta") : "");
    }

    private static String note(JSONObject row) {
        return row.isNull("memo") ? "" : row.optString("memo", "");
    }

    private static String shownNote(String value) {
        return value.isEmpty() ? tr("empty", "pusta") : value;
    }

    private static String formatMoney(BigDecimal amount) {
        NumberFormat format = NumberFormat.getNumberInstance(PlusLang.textLocale());
        format.setMinimumFractionDigits(2);
        return format.format(amount);
    }

    private static String displayField(JSONObject names, String side, String field, String label) {
        String value = names.optString(side + field, "");
        return value.isEmpty() ? "" : label + " · " + value + "\n";
    }

    private int dp(int value) {
        return Math.round(getResources().getDisplayMetrics().density * value);
    }

    private void text(String value, int size) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setPadding(0, dp(7), 0, dp(7));
        content.addView(view);
    }

    private void button(String label, String description, Runnable action) {
        Button view = PlusUi.style(new Button(this), false);
        view.setAllCaps(false);
        view.setText(label);
        PlusUi.id(view, description);
        view.setOnClickListener(v -> action.run());
        content.addView(view);
    }

    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }

    private static final class FieldChoices {
        final RadioGroup group;
        final int remote;

        FieldChoices(RadioGroup group, int remote) {
            this.group = group;
            this.remote = remote;
        }
    }

    private static final class Card {
        final String key, hash, chosen, sendState;
        final JSONObject payload;
        final ConflictResolution.Options options;
        final GroupedConflictResolution.Plan group;

        Card(String key, String hash, JSONObject payload, ConflictResolution.Options options,
             GroupedConflictResolution.Plan group, String chosen, String sendState) {
            this.key = key;
            this.hash = hash;
            this.payload = payload;
            this.options = options;
            this.group = group;
            this.chosen = chosen;
            this.sendState = sendState;
        }
    }
}
