/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.view.WindowManager;
import android.widget.TextView;
import app.zaxor.extension.zalo.chat.ChatExporter.Record;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;

/** Ephemeral calendar over records already authorized for local reading. */
final class ChatCalendar {
    static final class Day {
        final List<Record> rows = new ArrayList<>();
        int sent, attachments;
        void add(Record row) {
            rows.add(row);
            if (row.outgoing) sent++;
            if (row.localPhotoPath != null) attachments++;
        }
    }

    static int dateKey(int year, int month, int day) { return year * 10000 + (month + 1) * 100 + day; }

    static Map<Integer, Day> index(List<Record> rows, Calendar clock) {
        Map<Integer, Day> days = new TreeMap<>(Collections.reverseOrder());
        for (Record row : rows) {
            if (row == null || row.timestamp <= 0) continue;
            clock.setTimeInMillis(row.timestamp);
            int key = dateKey(clock.get(Calendar.YEAR), clock.get(Calendar.MONTH), clock.get(Calendar.DAY_OF_MONTH));
            days.computeIfAbsent(key, ignored -> new Day()).add(row);
        }
        for (Day day : days.values()) day.rows.sort((a, b) -> Long.compare(a.timestamp, b.timestamp));
        return days;
    }

    static boolean needsReply(List<Record> rows) {
        Record last = null;
        for (Record row : rows) {
            if (row == null || row.timestamp <= 0) continue;
            if (last == null || row.timestamp > last.timestamp || (row.timestamp == last.timestamp && row.outgoing)) last = row;
        }
        return last != null && !last.outgoing && !last.sender.trim().isEmpty();
    }

    private final long pausedAt = app.zaxor.extension.zalo.shared.ZaloEnv.lastActivityPausedAtMs();
    private final CalendarJump jump;
    private final boolean unanswered;
    private final Activity activity;
    private final String account, chat;
    private final Map<Integer, Day> days;

    ChatCalendar(Activity activity, String account, String chat, List<Record> rows, CalendarJump jump) {
        this.jump = jump;
        this.activity = activity;
        this.account = account;
        this.chat = chat;
        days = index(rows, Calendar.getInstance());
        unanswered = needsReply(rows);
    }

    private boolean visible() {
        return pausedAt == app.zaxor.extension.zalo.shared.ZaloEnv.lastActivityPausedAtMs()
            && !app.zaxor.extension.zalo.passcode.BiometricLock.isLockOverlayShowing()
            && ArchiveTools.visible(activity, account, chat, "calendar");
    }
    private String t(String en, String vi) { return label(activity, en, vi); }

    private void display(AlertDialog.Builder builder) {
        if (!visible()) return;
        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        dialog.show();
    }

    void show() {
        if (!visible()) return;
        if (days.isEmpty()) { Wave901.note(activity, t("No dated messages", "Không có tin ghi ngày")); return; }
        List<Day> ordered = new ArrayList<>(days.values());
        DateFormat date = DateFormat.getDateInstance(DateFormat.MEDIUM);
        String[] titles = new String[ordered.size()];
        for (int i = 0; i < titles.length; i++) {
            Day day = ordered.get(i);
            titles[i] = date.format(new Date(day.rows.get(0).timestamp)) + "\n"
                + (day.rows.size() - day.sent) + t(" received · ", " tin đến · ") + day.sent + t(" sent · ", " tin đi · ")
                + day.attachments + t(" local media paths", " đường dẫn media");
        }
        AlertDialog.Builder summary = new AlertDialog.Builder(activity).setTitle(t("Recent messages by day", "Tin gần đây theo ngày"))
            .setItems(titles, (d, i) -> open(ordered.get(i)))
            .setNegativeButton(android.R.string.cancel, null)
            .setNeutralButton(t("Pick date", "Chọn ngày"), (d, i) -> {
                if (!visible()) return;
                Calendar latest = Calendar.getInstance();
                latest.setTimeInMillis(ordered.get(0).rows.get(0).timestamp);
                new DatePickerDialog(activity, (picker, y, m, day) -> open(days.get(dateKey(y, m, day))),
                    latest.get(Calendar.YEAR), latest.get(Calendar.MONTH), latest.get(Calendar.DAY_OF_MONTH)).show();
            });
        if (unanswered && Wave901.installed("local-message-reminders")
                && app.zaxor.extension.zalo.chat.MessageReminders.isEnabled(activity)) {
            summary.setPositiveButton(t("Remind me to reply", "Nhắc tôi trả lời"), (dialog, which) -> {
                if (visible() && app.zaxor.extension.zalo.chat.MessageReminders.isEnabled(activity))
                    app.zaxor.extension.zalo.chat.MessageReminders.showScheduleDialog(activity, chat,
                        t("Reply reminder", "Nhắc trả lời"), null);
            });
        }
        display(summary);
    }

    private void open(Day day) {
        if (!visible()) return;
        if (day == null) { Wave901.note(activity, t("No match in this sample", "Không có trong các tin đã đọc")); show(); return; }
        DateFormat time = DateFormat.getTimeInstance(DateFormat.SHORT);
        String[] labels = new String[day.rows.size()];
        for (int i = 0; i < labels.length; i++) {
            Record r = day.rows.get(i);
            String body = r.body.length() > 100 ? r.body.substring(0, r.body.offsetByCodePoints(0, Math.min(90, r.body.codePointCount(0, r.body.length())))) + "…" : r.body;
            labels[i] = time.format(new Date(r.timestamp)) + (r.outgoing ? t(" · Sent", " · Đã gửi") : t(" · Received", " · Đã nhận")) + "\n" + body;
        }
        display(new AlertDialog.Builder(activity).setTitle(t("Choose text", "Chọn nội dung"))
            .setItems(labels, (d, i) -> {
                if (!visible()) return;
                TextView text = new TextView(activity);
                text.setText(day.rows.get(i).body);
                text.setTextIsSelectable(true);
                text.setPadding(32, 16, 32, 16);
                android.widget.ScrollView scroll = new android.widget.ScrollView(activity);
                scroll.addView(text);
                Record selected = day.rows.get(i);
                AlertDialog.Builder detail = new AlertDialog.Builder(activity).setView(scroll)
                    .setPositiveButton(android.R.string.ok, null);
                if (jump != null && jump.available(activity, selected)) {
                    detail.setTitle(t("Opening the chat may mark messages as read", "Mở chat có thể đánh dấu tin đã đọc"));
                    detail.setNeutralButton(t("Open original message", "Mở tin gốc"), (dialog, which) -> {
                        if (visible() && !jump.open(activity, selected)) {
                            Wave901.note(activity, t("Message unavailable", "Không thể mở tin gốc"));
                        }
                    });
                }
                display(detail);
            }).setNeutralButton(t("Calendar", "Lịch"), (d, i) -> show()));
    }
}
