package app.hushmessenger.extension;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.text.format.DateUtils;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Calendar;
import java.util.List;

/**
 * Scheduled messages under their switch (#275): each waiting message's chat, time and text with Cancel, or Remove for
 * one that was missed, and Allow exact timing while Android holds alarms back. Also the sheet Schedule a message opens
 * from a chat's menu, where the message is written and its day and time picked.
 */
final class ScheduledMessagesRow {
    static final String STATE = "scheduled_messages_draft";
    /** How far ahead a new message starts, so the first time shown is one that can be scheduled as it is. */
    static final long FIRST_PICK_MS = 60L * 60_000L;

    private final SettingsActivity page;
    private LinearLayout list;
    private SettingsDialog open;
    private EditText field;
    private Button day, time;
    private String thread, name;
    private long at;

    ScheduledMessagesRow(SettingsActivity page) {
        this.page = page;
    }

    void addTo(LinearLayout content) {
        list = page.ui.column();
        list.setTag("scheduled_messages_list");
        page.ui.add(content, list, 0);
        fill(null);
    }

    /** Filled again from what's saved, on every return to settings. */
    void fill(String focusTag) {
        if (list == null) return;
        list.removeAllViews();
        SettingsUi ui = page.ui;
        SettingsText text = page.text;
        if (!ScheduledMessages.exactAlarms(page)) {
            TextView late = ui.notice(text.get("scheduled_messages_exact_help"), true);
            late.setTag("scheduled_messages_exact_help");
            ui.add(list, late, 8);
            Button allow = ui.button(text.get("scheduled_messages_exact"));
            allow.setTag("scheduled_messages_exact");
            allow.setOnClickListener(view -> allowExact());
            ui.add(list, allow, 8);
        }
        List<ScheduledMessages.Waiting> waiting = ScheduledMessages.list(page);
        if (waiting.isEmpty()) {
            TextView none = ui.text(text.get("scheduled_messages_none"), 13, ui.muted, false);
            none.setTag("scheduled_messages_none");
            ui.add(list, none, 8);
        }
        for (ScheduledMessages.Waiting message : waiting) addMessage(message);
        if (focusTag == null) return;
        View used = list.findViewWithTag(focusTag);
        if (used != null && used.isEnabled()) used.post(() -> used.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null));
    }

    private void addMessage(ScheduledMessages.Waiting message) {
        SettingsUi ui = page.ui;
        SettingsText text = page.text;
        String chat = message.name.isEmpty() ? text.get("hidden_chats_unnamed") : message.name;
        LinearLayout block = ui.column();
        block.setTag("scheduled_messages_item_" + message.id);
        ui.add(block, ui.text(chat, 15, ui.text, false), 0);
        TextView when = ui.text(text.get(message.missed ? "scheduled_messages_missed" : "scheduled_messages_at", when(message.at)), 13,
            message.missed ? ui.warning : ui.muted, false);
        when.setTag("scheduled_messages_when_" + message.id);
        ui.add(block, when, 2);
        TextView words = ui.text(message.text, 13, ui.text, false);
        words.setMaxLines(3);
        words.setEllipsize(android.text.TextUtils.TruncateAt.END);
        words.setTag("scheduled_messages_text_" + message.id);
        ui.add(block, words, 4);
        String label = text.get(message.missed ? "scheduled_messages_remove" : "scheduled_messages_cancel");
        Button cancel = ui.button(label);
        cancel.setTag("scheduled_messages_cancel_" + message.id);
        cancel.setContentDescription(label + ", " + chat);
        cancel.setOnClickListener(view -> {
            boolean done = ScheduledMessages.cancel(page, message.id);
            fill(null);
            page.feedback(text.get(!done ? "scheduled_messages_cancel_failed" : message.missed ? "scheduled_messages_removed"
                : "scheduled_messages_canceled"), Toast.LENGTH_SHORT);
        });
        LinearLayout buttons = ui.row();
        buttons.addView(cancel, new LinearLayout.LayoutParams(ui.largeText ? -1 : -2, -2));
        ui.add(block, buttons, 6);
        ui.add(list, block, 12);
    }

    /** Android's Alarms and reminders page for Messenger, where exact timing is allowed. */
    private void allowExact() {
        if (Build.VERSION.SDK_INT < 31) return;
        try {
            page.startActivity(new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                Uri.parse("package:" + page.getPackageName())));
        } catch (ActivityNotFoundException | SecurityException missing) {
            page.feedback(page.text.get("scheduled_messages_exact_missing"), Toast.LENGTH_SHORT);
        }
    }

    String when(long time) {
        return DateUtils.formatDateTime(page, time, DateUtils.FORMAT_SHOW_WEEKDAY | DateUtils.FORMAT_SHOW_DATE
            | DateUtils.FORMAT_SHOW_TIME | DateUtils.FORMAT_ABBREV_WEEKDAY | DateUtils.FORMAT_ABBREV_MONTH);
    }

    /** The first time offered: an hour from now, on the next five minutes. */
    static long firstPick(long now) {
        Calendar pick = Calendar.getInstance();
        pick.setTimeInMillis(now + FIRST_PICK_MS);
        pick.set(Calendar.SECOND, 0);
        pick.set(Calendar.MILLISECOND, 0);
        int minute = pick.get(Calendar.MINUTE);
        if (minute % 5 != 0) pick.add(Calendar.MINUTE, 5 - minute % 5);
        return pick.getTimeInMillis();
    }

    /** The sheet for [chatThread], from a chat menu's Schedule a message. */
    void show(String chatThread, String chatName, String draft, long pickedAt) {
        if (chatThread == null || chatThread.isEmpty()) {
            page.finishIfOnlyForASheet();
            return;
        }
        if (open != null) open.dialog.dismiss();
        thread = chatThread;
        name = chatName == null ? "" : chatName;
        at = pickedAt > 0 ? pickedAt : firstPick(ScheduledMessages.clock.getAsLong());
        SettingsUi ui = page.ui;
        SettingsText text = page.text;
        String chat = name.isEmpty() ? text.get("hidden_chats_unnamed") : name;
        SettingsDialog sheet = new SettingsDialog(page, ui, text, text.get("scheduled_messages_row"), text.get("scheduled_messages_to", chat));
        open = sheet;
        field = ui.field(text.get("scheduled_messages_hint"), ScheduledMessages.MAX_LENGTH, false);
        field.setTag("scheduled_messages_field");
        field.setMinLines(3);
        field.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        if (draft != null) field.setText(draft);
        ui.add(sheet.body, field, 0);
        day = ui.button("");
        day.setTag("scheduled_messages_day");
        day.setOnClickListener(view -> pickDay());
        ui.add(sheet.body, day, 12);
        time = ui.button("");
        time.setTag("scheduled_messages_time");
        time.setOnClickListener(view -> pickTime());
        ui.add(sheet.body, time, 8);
        showPick();
        Button cancel = ui.button(text.get("scheduled_messages_close"));
        cancel.setTag("scheduled_messages_close");
        cancel.setOnClickListener(view -> sheet.dialog.dismiss());
        sheet.action(cancel);
        Button schedule = ui.primaryButton(text.get("scheduled_messages_schedule"));
        schedule.setTag("scheduled_messages_schedule");
        schedule.setOnClickListener(view -> schedule());
        sheet.action(schedule);
        sheet.dialog.setOnDismissListener(dismissed -> {
            if (open != null && open.dialog == dismissed) forget();
            page.finishIfOnlyForASheet();
        });
        sheet.show();
        field.requestFocus();
    }

    private void forget() {
        open = null;
        field = null;
        day = null;
        time = null;
        thread = null;
        name = null;
        at = 0;
    }

    private void showPick() {
        if (day == null || time == null) return;
        SettingsText text = page.text;
        day.setText(text.get("scheduled_messages_day",
            DateUtils.formatDateTime(page, at, DateUtils.FORMAT_SHOW_WEEKDAY | DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_ABBREV_MONTH)));
        time.setText(text.get("scheduled_messages_time", DateUtils.formatDateTime(page, at, DateUtils.FORMAT_SHOW_TIME)));
    }

    /** The phone's own calendar, from today on. */
    private void pickDay() {
        Calendar now = Calendar.getInstance();
        now.setTimeInMillis(at);
        DatePickerDialog picker = new DatePickerDialog(page, (view, year, month, date) -> {
            Calendar pick = Calendar.getInstance();
            pick.setTimeInMillis(at);
            pick.set(year, month, date);
            at = pick.getTimeInMillis();
            showPick();
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        picker.getDatePicker().setMinDate(Math.min(at, ScheduledMessages.clock.getAsLong()));
        picker.show();
    }

    /** The phone's own clock, in the format the phone is set to. */
    private void pickTime() {
        Calendar now = Calendar.getInstance();
        now.setTimeInMillis(at);
        new TimePickerDialog(page, (view, hour, minute) -> {
            Calendar pick = Calendar.getInstance();
            pick.setTimeInMillis(at);
            pick.set(Calendar.HOUR_OF_DAY, hour);
            pick.set(Calendar.MINUTE, minute);
            pick.set(Calendar.SECOND, 0);
            pick.set(Calendar.MILLISECOND, 0);
            at = pick.getTimeInMillis();
            showPick();
        }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), DateFormat.is24HourFormat(page)).show();
    }

    private void schedule() {
        if (open == null || field == null) return;
        String words = field.getText().toString();
        String problem = ScheduledMessages.add(page, thread, name, words, at);
        if (problem != null) {
            page.feedback(page.text.get(problem), Toast.LENGTH_SHORT);
            return;
        }
        long saved = at;
        fill(null);
        page.feedback(page.text.get("scheduled_messages_saved", when(saved)), Toast.LENGTH_SHORT);
        open.dialog.dismiss();
    }

    void saveState(Bundle state) {
        if (open == null || !open.dialog.isShowing()) return;
        Bundle draft = new Bundle();
        draft.putString("thread", thread);
        draft.putString("name", name);
        draft.putString("text", field == null ? "" : field.getText().toString());
        draft.putLong("at", at);
        state.putBundle(STATE, draft);
    }

    /** The sheet back after a rotation, with what was written and picked. */
    void restoreState(Bundle state) {
        Bundle draft = state.getBundle(STATE);
        if (draft != null) show(draft.getString("thread"), draft.getString("name"), draft.getString("text"), draft.getLong("at"));
    }

    void destroy() {
        if (open != null) open.dialog.dismiss();
    }

    /** For tests: the sheet that's open, or null. */
    Dialog openSheet() {
        return open == null ? null : open.dialog;
    }
}
