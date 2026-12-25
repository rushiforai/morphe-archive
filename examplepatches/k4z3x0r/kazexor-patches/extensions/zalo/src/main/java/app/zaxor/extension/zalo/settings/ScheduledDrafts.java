/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.EditText;
import app.zaxor.extension.zalo.chat.MessageReminders;
import app.zaxor.extension.zalo.chat.ZaloScheduledMessages.Entry;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;
import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import static app.zaxor.extension.zalo.chat.ZaloScheduledMessages.*;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;
import static app.zaxor.extension.zalo.settings.Wave901.*;

/** Only stages a draft. The normal send button and recipient checks stay in control. */
public final class ScheduledDrafts {
    private final Object host;
    private final Activity activity;
    private final EditText input;
    private final String accountId, chatId, key, original;
    private final SharedPreferences store;
    private final String snapshot;
    private final List<Entry> queue;

    private ScheduledDrafts(Object presenter, EditText editor) {
        host = presenter;
        input = editor;
        activity = ZaloEnv.topActivity(editor.getContext());
        accountId = account();
        chatId = conv(host);
        key = ConversationTools.token(accountId, chatId);
        original = editor.getText().toString();
        store = editor.getContext().getSharedPreferences("zaxor_scheduled_drafts", Context.MODE_PRIVATE);
        snapshot = key == null ? "[]" : store.getString(key, "[]");
        queue = parseQueue(snapshot);
    }

    static boolean command(String text) {
        return text != null && (text.equals("/hen") || text.startsWith("/hen "));
    }

    private static boolean enabled(Context c) {
        return installed("scheduled-messages") && isEnabled(c);
    }

    private boolean valid() {
        return key != null && activity != null && !activity.isFinishing() && !activity.isDestroyed()
            && activity == ZaloEnv.topActivity(activity) && enabled(activity)
            && input.isShown() && input.isAttachedToWindow() && editor(host) == input
            && original.contentEquals(input.getText()) && chatId.equals(conv(host))
            && Studio.accessible(activity, accountId, chatId)
            && !BiometricLock.isChatCurrentlyLocked(activity, accountId, chatId)
            && snapshot.equals(store.getString(key, "[]")) && (snapshot.equals("[]") || !queue.isEmpty());
    }

    public static boolean intercept(Object host) {
        boolean claimed = false;
        try {
            if (!enabled(ctx())) return false;
            EditText input = editor(host);
            if (input == null || !command(input.getText().toString())) return false;
            claimed = true;
            ScheduledDrafts session = new ScheduledDrafts(host, input);
            if (!active(input) || !session.valid()) {
                note(input.getContext(), label(input.getContext(), "Reopen this unlocked chat", "Mở lại cuộc trò chuyện đã mở khóa"));
                return true;
            }
            String body = session.original.substring(4).trim();
            if (body.isEmpty()) session.list();
            else session.edit(null, body);
        } catch (RuntimeException | LinkageError ignored) { /* Keep a recognized command local. */ }
        return claimed;
    }

    public static void bind(Object chat, View root) {
        if (chat == null || root == null || !installed("scheduled-messages")) return;
        root.postDelayed(() -> {
            try {
                if (!root.isShown() || !enabled(root.getContext())) return;
                Object presenter = ZaloReflectCache.readField(chat, MessageReminders.bakedChatPresenterField());
                EditText input = editor(presenter);
                if (!active(input) || input.length() != 0) return;
                ScheduledDrafts session = new ScheduledDrafts(presenter, input);
                if (session.valid()) session.watch();
            } catch (RuntimeException | LinkageError ignored) { /* Manual /hen remains available. */ }
        }, 650);
    }

    private void watch() {
        long first = Long.MAX_VALUE;
        for (Entry e : queue) if (STATUS_PENDING.equals(e.status) && e.triggerEpochMs > 0) first = Math.min(first, e.triggerEpochMs);
        if (first == Long.MAX_VALUE) return;
        long delay = first - System.currentTimeMillis();
        if (delay <= 0) {
            note(activity, label(activity, "Draft due. Type /hen to review.", "Đã đến giờ. Gõ /hen để xem lại."));
            return;
        }
        input.postDelayed(() -> {
            if (active(input) && valid()) watch();
        }, Math.min(60000L, delay));
    }

    static void instructions(Activity a) {
        new AlertDialog.Builder(a).setTitle("/hen").setMessage(label(a,
            "Enable scheduling. Send /hen followed by text to choose a time. Use /hen alone in the same chat to edit, cancel or insert a due draft. Reminders appear in an open, empty chat. You send it yourself.",
            "Bật hẹn giờ. Gõ /hen kèm nội dung rồi bấm gửi để chọn giờ. Gõ riêng /hen trong cùng chat để sửa, hủy hoặc đưa tin đến hạn vào ô soạn. Lời nhắc hiện khi mở chat với ô soạn trống. Bạn tự bấm gửi."))
            .setPositiveButton(android.R.string.ok, null).show();
    }

    private String t(String en, String vi) { return label(activity, en, vi); }

    private void list() {
        if (queue.isEmpty()) { instructions(activity); return; }
        String[] labels = new String[queue.size()];
        for (int i = 0; i < labels.length; i++) {
            Entry e = queue.get(i);
            labels[i] = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(new Date(e.triggerEpochMs))
                + (e.triggerEpochMs <= System.currentTimeMillis() ? t(" · Due", " · Đến hạn") : "");
        }
        new AlertDialog.Builder(activity).setTitle(t("Scheduled drafts", "Bản nháp hẹn giờ"))
            .setItems(labels, (d, i) -> { if (valid()) review(queue.get(i)); }).show();
    }

    private void review(Entry e) {
        AlertDialog.Builder dialog = new AlertDialog.Builder(activity).setMessage(e.message)
            .setNegativeButton(t("Delete draft", "Xóa bản nháp"), (d, i) -> save(e, null, ""))
            .setNeutralButton(t("Edit", "Sửa"), (d, i) -> { if (valid()) edit(e, e.message); });
        if (e.triggerEpochMs <= System.currentTimeMillis()) dialog.setPositiveButton(t("Insert draft", "Đưa vào ô soạn"), (d, i) -> {
            long now = System.currentTimeMillis();
            if (now < e.triggerEpochMs || !valid()) return;
            long next = nextTrigger(e, now);
            save(e, next == 0 ? null : entry(e.message, next, e.repeatMode), e.message);
        });
        dialog.show();
    }

    private void edit(Entry prior, String body) {
        if (prior == null && queue.size() >= 50) { note(activity, t("Queue full", "Hàng đợi đã đầy")); return; }
        EditText field = new EditText(activity);
        field.setText(body);
        new AlertDialog.Builder(activity).setTitle(t("Draft in this chat", "Bản nháp trong chat này")).setView(field)
            .setItems(new String[]{t("Once", "Một lần"), t("Daily", "Hằng ngày"), t("Birthday / yearly", "Sinh nhật / hằng năm")}, (d, i) -> {
                String text = field.getText().toString().trim();
                if (!valid()) return;
                if (text.isEmpty() || text.length() > 3500 || command(text)) { note(activity, t("Use 1–3,500 characters without /hen", "Nhập 1–3.500 ký tự, bỏ /hen")); return; }
                pick(prior, text, new String[]{REPEAT_ONCE, REPEAT_DAILY, REPEAT_YEARLY}[i]);
            }).setNegativeButton(android.R.string.cancel, null).show();
    }

    private void pick(Entry prior, String body, String repeat) {
        Calendar time = Calendar.getInstance();
        time.setTimeInMillis(Math.max(System.currentTimeMillis() + 1800000L, prior == null ? 0 : prior.triggerEpochMs));
        DatePickerDialog date = new DatePickerDialog(activity, (v, year, month, day) -> {
            if (!valid()) return;
            new TimePickerDialog(activity, (clock, hour, minute) -> {
                if (!valid()) return;
                time.clear();
                time.setLenient(false);
                time.set(year, month, day, hour, minute);
                try {
                    long at = time.getTimeInMillis();
                    if (at > System.currentTimeMillis()) { save(prior, entry(body, at, repeat), ""); return; }
                } catch (IllegalArgumentException invalidTime) { /* DST gap */ }
                note(activity, t("Choose a future time", "Chọn thời gian trong tương lai"));
            }, time.get(Calendar.HOUR_OF_DAY), time.get(Calendar.MINUTE), true).show();
        }, time.get(Calendar.YEAR), time.get(Calendar.MONTH), time.get(Calendar.DAY_OF_MONTH));
        date.setTitle(t("Choose date", "Chọn ngày gửi"));
        date.show();
    }

    private Entry entry(String body, long at, String repeat) {
        return new Entry(UUID.randomUUID().toString(), "", "", body, at, repeat, STATUS_PENDING);
    }

    private void save(Entry prior, Entry replacement, String draft) {
        if (!valid()) return;
        if (prior != null && !queue.remove(prior)) return;
        if (replacement != null) queue.add(replacement);
        SharedPreferences.Editor change = store.edit();
        if (queue.isEmpty()) change.remove(key); else change.putString(key, serializeQueue(queue));
        change.apply();
        app.zaxor.extension.zalo.buglog.Hits.scheduledMessages();
        input.setText(draft);
        input.setSelection(input.length());
        note(activity, t("Queue updated", "Đã cập nhật hàng đợi"));
        if (draft.isEmpty()) new ScheduledDrafts(host, input).watch();
    }
}
