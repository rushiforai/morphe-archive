package app.hushmessenger.extension;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.text.format.DateUtils;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The list of call recordings (#443): one person's, one call's, or every one this phone has, newest first. Each row
 * plays the recording in the phone's own player, shares it, or deletes it at once. Opened by the Calls list, a chat's
 * menu or details page, or See recordings under Record calls.
 */
final class CallRecordingsSheet {
    /** The longest list shown at once. Older ones are still kept, and still turn up in a person's list. */
    static final int SHOWN = 200;
    private final SettingsActivity page;
    private SettingsDialog open;

    CallRecordingsSheet(SettingsActivity page) {
        this.page = page;
    }

    /** What a list is for. Empty ids and names and no call list everything. */
    static final class Filter {
        final Set<String> ids;
        final List<String> names;
        final String title;
        final long from, until;

        Filter(Set<String> ids, List<String> names, String title, long from, long until) {
            this.ids = ids;
            this.names = names;
            this.title = title;
            this.from = from;
            this.until = until;
        }

        static Filter of(Intent intent) {
            String[] ids = intent.getStringArrayExtra(CallRecordingLists.IDS_EXTRA);
            return new Filter(new LinkedHashSet<>(ids == null ? Collections.emptyList() : Arrays.asList(ids)),
                CallRecordingLists.names(intent.getStringArrayExtra(CallRecordingLists.NAMES_EXTRA)),
                intent.getStringExtra(CallRecordingLists.TITLE_EXTRA),
                intent.getLongExtra(CallRecordingLists.FROM_EXTRA, 0), intent.getLongExtra(CallRecordingLists.UNTIL_EXTRA, 0));
        }

        boolean everyone() {
            return ids.isEmpty() && names.isEmpty() && from <= 0;
        }

        List<CallRecordingIndex.Entry> pick(List<CallRecordingIndex.Entry> all) {
            if (from > 0) return CallRecordingIndex.forCall(all, from, Math.max(0, until - from));
            if (everyone()) return all;
            return CallRecordingIndex.forPerson(all, ids, names);
        }
    }

    void show(Intent intent) {
        show(Filter.of(intent));
    }

    /** Every recording on the phone, from See recordings. */
    void showAll() {
        show(new Filter(Collections.emptySet(), Collections.emptyList(), null, 0, 0));
    }

    void show(Filter filter) {
        if (open != null) open.dialog.dismiss();
        SettingsUi ui = page.ui;
        SettingsText text = page.text;
        String hint = filter.everyone() || filter.title == null || filter.title.isEmpty()
            ? text.get("call_recording_list_all") : text.get("call_recording_list_for", filter.title);
        SettingsDialog sheet = new SettingsDialog(page, ui, text, text.get("call_recording_list_row"), hint);
        open = sheet;
        LinearLayout rows = ui.column();
        rows.setTag("call_recording_list_rows");
        ui.add(sheet.body, rows, 0);
        Runnable fill = () -> fill(rows, filter);
        fill.run();
        Button close = ui.primaryButton(text.get("message_log_close"));
        close.setTag("call_recording_list_close");
        close.setOnClickListener(view -> sheet.dialog.dismiss());
        sheet.action(close);
        sheet.dialog.setOnDismissListener(dismissed -> {
            if (open != null && open.dialog == dismissed) open = null;
            page.finishIfOnlyForASheet();
        });
        sheet.show();
        // Recordings saved before the list existed come in, and ones deleted elsewhere go, once the files are looked over.
        CallRecordingLists.tidyUp(page.getApplicationContext(), () -> {
            if (open == sheet) fill.run();
        });
    }

    private void fill(LinearLayout rows, Filter filter) {
        SettingsUi ui = page.ui;
        SettingsText text = page.text;
        rows.removeAllViews();
        List<CallRecordingIndex.Entry> shown = filter.pick(CallRecordingIndex.all(page));
        if (shown.isEmpty()) {
            TextView none = ui.text(text.get("call_recording_list_empty"), 14, ui.muted, false);
            none.setTag("call_recording_list_empty");
            ui.add(rows, none, 0);
            return;
        }
        for (CallRecordingIndex.Entry entry : shown.subList(0, Math.min(SHOWN, shown.size()))) {
            LinearLayout row = ui.column();
            row.setTag("call_recording_list_row_" + entry.uri);
            String when = DateUtils.formatDateTime(page, entry.time, DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_YEAR
                | DateUtils.FORMAT_ABBREV_MONTH | DateUtils.FORMAT_SHOW_TIME);
            ui.add(row, ui.text(when, 15, ui.text, true), 0);
            StringBuilder about = new StringBuilder();
            if (filter.everyone() && !entry.name.isEmpty()) about.append(entry.name);
            if (entry.millis > 0) about.append(about.length() > 0 ? "   " : "").append(CallRecording.clock(entry.millis));
            if (about.length() > 0) ui.add(row, ui.text(about.toString(), 13, ui.muted, false), 2);
            LinearLayout buttons = ui.row();
            buttons.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            Button play = ui.button(text.get("call_recording_list_play"));
            play.setTag("call_recording_list_play");
            play.setOnClickListener(view -> {
                CallRecordingLists.play(page, entry);
                if (!CallRecordingIndex.exists(page, entry)) fill(rows, filter);
            });
            buttons.addView(play);
            Button share = ui.button(text.get("call_recording_share"));
            share.setTag("call_recording_list_share");
            share.setOnClickListener(view -> share(entry));
            buttons.addView(share);
            Button delete = ui.destructiveButton(text.get("call_recording_list_delete"));
            delete.setTag("call_recording_list_delete");
            delete.setOnClickListener(view -> {
                if (CallRecordingIndex.delete(page, entry)) page.feedback(text.get("call_recording_list_deleted"), Toast.LENGTH_SHORT);
                else page.feedback(text.get("call_recording_list_cant_delete"), Toast.LENGTH_SHORT);
                fill(rows, filter);
            });
            buttons.addView(delete);
            ui.add(row, buttons, 4);
            ui.add(rows, row, 12);
        }
    }

    private void share(CallRecordingIndex.Entry entry) {
        try {
            page.startActivity(Intent.createChooser(CallRecordings.send(entry.address(), entry.mime()), entry.file));
        } catch (ActivityNotFoundException | SecurityException noApp) {
            page.feedback(page.text.get("call_recording_list_cant_open"), Toast.LENGTH_SHORT);
        }
    }
}
