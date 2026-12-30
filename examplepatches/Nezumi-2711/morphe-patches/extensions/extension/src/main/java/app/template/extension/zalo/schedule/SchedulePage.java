package app.template.extension.zalo.schedule;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.lock.ChatLock;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloForm;
import app.template.extension.zalo.ui.ZaloUi;

/** The list of scheduled messages, of one chat or of all, with what can be done to each. */
public final class SchedulePage {
    private final Activity activity;
    private final String uid;
    private final boolean dark;
    private final boolean vi;
    private final LinearLayout list;

    /** {@code uid} null: every chat. {@code onClosed} runs on the main thread. */
    public static void show(Activity activity, String uid, Runnable onClosed) {
        new SchedulePage(activity, uid, onClosed);
    }

    private SchedulePage(Activity activity, String uid, Runnable onClosed) {
        this.activity = activity;
        this.uid = uid;
        dark = ZaloUi.isDarkMode(activity);
        vi = ScheduleMessages.vi(activity);
        Dialog page = ZaloUi.page(activity, vi ? "Tin đã hẹn" : "Scheduled messages", dark);
        if (uid != null) ZaloUi.setPageSubtitle(page, ScheduleLabels.chat(uid, vi));
        list = page.findViewById(android.R.id.content).findViewWithTag("nezumi-list");
        Runnable refresh = this::render;
        ScheduleStore.listener = refresh;
        page.setOnDismissListener(dialog -> {
            if (ScheduleStore.listener == refresh) ScheduleStore.listener = null;
            if (onClosed != null) onClosed.run();
        });
        render();
        // Back from Android's permission screen.
        list.getViewTreeObserver().addOnWindowFocusChangeListener(focused -> {
            if (focused) render();
        });
        page.show();
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private void render() {
        list.removeAllViews();
        if (!ScheduleMessages.isEnabled(activity)) {
            list.addView(ZaloUi.banner(activity, vi ? "Hẹn giờ gửi đang tắt, tin sẽ không tự gửi." : "Scheduling is off, nothing is sent by itself.",
                vi ? "Bật" : "Turn on", dark, () -> {
                    ScheduleMessages.setEnabled(activity, true);
                    render();
                }));
        } else if (!SchedulePermissions.complete(activity)) {
            list.addView(ZaloUi.banner(activity, vi ? "Zalo bị giới hạn pin, tin có thể gửi trễ hoặc không gửi được."
                : "Zalo is battery restricted, messages may be late or not sent.", vi ? "Cho phép" : "Allow", dark,
                () -> SchedulePermissions.request(activity)));
        }
        List<ScheduledMessage> undecided = new ArrayList<>();
        List<ScheduledMessage> waiting = new ArrayList<>();
        for (ScheduledMessage message : ScheduleStore.of(activity, ZaloEnv.currentAccount(Patch.SCHEDULE_MESSAGES))) {
            if (uid != null && !uid.equals(message.uid)) continue;
            (!message.sending && (message.failed || message.late) ? undecided : waiting).add(message);
        }
        if (undecided.isEmpty() && waiting.isEmpty()) {
            list.addView(ZaloUi.row(activity, vi ? "Chưa có tin nào được hẹn" : "No scheduled messages",
                ZaloUi.icon(activity, "clock", dark), false, dark, null));
            ZaloUi.trimGroupDividers(list);
            return;
        }
        addGroup(vi ? "Cần bạn quyết định" : "Needs your decision", undecided);
        List<ScheduledMessage> day = new ArrayList<>();
        String date = null;
        for (ScheduledMessage message : waiting) {
            String next = ScheduleLabels.date(message.at, vi);
            if (!next.equals(date)) {
                addGroup(date, day);
                day.clear();
                date = next;
            }
            day.add(message);
        }
        addGroup(date, day);
        TextView note = small(activity, vi ? "Máy cần bật và có mạng lúc gửi." : "The phone must be on and online at that time.",
            ZaloUi.secondaryText(dark), dark);
        note.setPadding(px(16), px(14), px(16), px(24));
        list.addView(note);
    }

    private void addGroup(String title, List<ScheduledMessage> messages) {
        if (messages.isEmpty()) return;
        TextView heading = small(activity, title, ZaloUi.secondaryText(dark), dark);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        heading.setTypeface(Typeface.create(heading.getTypeface(), Typeface.BOLD));
        heading.setPadding(px(16), px(16), px(16), px(8));
        list.addView(heading);
        for (ScheduledMessage message : messages) {
            if (message != messages.get(0)) {
                View line = new View(activity);
                line.setBackgroundColor(ZaloUi.divider(activity, dark));
                list.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));
            }
            list.addView(row(message));
        }
    }

    private View row(ScheduledMessage message) {
        boolean hidden = !ChatLock.isUnlocked(message.uid);
        boolean undecided = !message.sending && (message.failed || message.late);
        String chat = ScheduleLabels.chat(message.uid, vi);
        String where = hidden || uid != null ? "" : chat;
        if (undecided) {
            // The group is not of one day.
            String date = ScheduleLabels.date(message.at, vi);
            where = where.isEmpty() ? date : where + ", " + ScheduleLabels.dateInText(message.at, vi);
        }
        String problem = !undecided ? null : message.late ? (vi ? "Trễ hơn 1 tiếng nên chưa gửi" : "More than an hour late, not sent")
            : message.repeats() ? (vi ? "Lần trước chưa gửi được" : "Last time it was not sent") : vi ? "Chưa gửi được" : "Not sent";
        LinearLayout row = item(activity, dark, ScheduleLabels.clock(activity, message.at),
            hidden ? chat : ScheduleLabels.content(message, vi), message.sending ? (vi ? "Đang gửi" : "Sending") : where,
            ScheduleLabels.repeat(message.days, vi), problem);
        if (undecided) {
            LinearLayout buttons = new LinearLayout(activity);
            inline(buttons, message, sendLabel(message), ZaloUi.accentColor(dark), () -> sendNow(message));
            // Dropping a repeating message would end all its later sends too: that stays in the sheet.
            if (!message.repeats()) {
                inline(buttons, message, vi ? "Bỏ" : "Discard", ZaloUi.secondaryText(dark), () -> confirmCancel(message));
            }
            ((LinearLayout) row.getChildAt(1)).addView(buttons);
        }
        row.setOnClickListener(view -> ChatLock.requireAuth(activity, message.uid, () -> actions(message), null));
        return row;
    }

    /** One message of the list: the time on the left, then the lines about it; null or empty ones are left out. */
    static LinearLayout item(Context context, boolean dark, String clock, String content, String where, String repeat,
            String problem) {
        LinearLayout row = new LinearLayout(context);
        int side = ZaloUi.px(context, 16);
        int vertical = ZaloUi.px(context, 12);
        row.setPadding(side, vertical, side, vertical);
        row.setBackgroundColor(problem == null ? ZaloUi.surface(context, dark) : dark ? 0xFF33291A : 0xFFFFF3E3);
        TypedValue ripple = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)) {
            row.setForeground(context.getDrawable(ripple.resourceId));
        }
        TextView time = ZaloUi.text(context, clock, dark);
        time.setTypeface(Typeface.create(time.getTypeface(), Typeface.BOLD));
        time.setSingleLine(true);
        row.addView(time, new LinearLayout.LayoutParams(ZaloUi.px(context, DateFormat.is24HourFormat(context) ? 64 : 88),
            ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout lines = new LinearLayout(context);
        lines.setOrientation(LinearLayout.VERTICAL);
        TextView text = ZaloUi.text(context, content, dark);
        text.setMaxLines(2);
        text.setEllipsize(TextUtils.TruncateAt.END);
        lines.addView(text);
        if (where != null && !where.isEmpty()) lines.addView(small(context, where, ZaloUi.secondaryText(dark), dark));
        if (repeat != null) {
            TextView repeats = small(context, repeat, ZaloUi.secondaryText(dark), dark);
            Drawable icon = ZaloUi.icon(context, "retry", dark);
            if (icon != null) {
                icon.setTint(ZaloUi.secondaryText(dark));
                icon.setBounds(0, 0, ZaloUi.px(context, 14), ZaloUi.px(context, 14));
                repeats.setCompoundDrawables(icon, null, null, null);
                repeats.setCompoundDrawablePadding(ZaloUi.px(context, 5));
            }
            lines.addView(repeats);
        }
        if (problem != null) lines.addView(small(context, problem, dark ? 0xFFFF7A70 : 0xFFC9302C, dark));
        row.addView(lines, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        return row;
    }

    private static TextView small(Context context, String value, int color, boolean dark) {
        TextView text = ZaloUi.text(context, value, dark);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        text.setTextColor(color);
        text.setPadding(0, ZaloUi.px(context, 3), 0, 0);
        return text;
    }

    private void inline(LinearLayout buttons, ScheduledMessage message, String label, int color, Runnable run) {
        TextView button = ZaloUi.text(activity, label, dark);
        button.setTextColor(color);
        button.setMinHeight(px(44));
        button.setPadding(0, 0, px(28), 0);
        button.setOnClickListener(view -> ChatLock.requireAuth(activity, message.uid, () -> run(message, label, run), null));
        buttons.addView(button);
    }

    private String sendLabel(ScheduledMessage message) {
        return message.failed ? (vi ? "Thử lại" : "Retry") : vi ? "Gửi ngay" : "Send now";
    }

    private void sendNow(ScheduledMessage message) {
        activity.startForegroundService(ScheduleService.sendNow(activity, message.id));
    }

    private void confirmCancel(ScheduledMessage message) {
        ZaloUi.confirm(activity, dark, vi ? "Hủy tin đã hẹn?" : "Cancel this message?",
            vi ? "Tin sẽ không được gửi và không khôi phục được." : "It will not be sent and cannot be restored.",
            vi ? "Giữ lại" : "Keep", vi ? "Hủy hẹn" : "Cancel it", null, () -> {
                if (!gone(message)) ScheduleMessages.cancel(activity, message);
            });
    }

    private void actions(ScheduledMessage message) {
        if (message.sending) return;
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = ZaloForm.sheet(activity, dark);
        TextView heading = ZaloForm.heading(activity, dark, ScheduleLabels.content(message, vi));
        heading.setMaxLines(2);
        heading.setEllipsize(TextUtils.TruncateAt.END);
        box.addView(heading);
        String repeat = ScheduleLabels.repeat(message.days, vi);
        box.addView(small(activity, ScheduleLabels.time(activity, message.at, vi) + ", " + ScheduleLabels.chat(message.uid, vi)
            + (repeat == null ? "" : "\n" + repeat), ZaloUi.secondaryText(dark), dark));
        View line = new View(activity);
        line.setBackgroundColor(ZaloUi.divider(activity, dark));
        LinearLayout.LayoutParams lineParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        lineParams.setMargins(0, px(12), 0, px(4));
        box.addView(line, lineParams);
        action(dialog, box, message, "clock", vi ? "Đổi giờ" : "Change time", () -> {
            boolean past = message.at <= System.currentTimeMillis();
            ScheduleTimeDialog.show(activity, past ? 0 : message.at, message.days, (at, days) -> {
                synchronized (ScheduleStore.class) {
                    if (gone(message)) return;
                    message.setTime(at, days);
                    // A new time is a new send of the whole message.
                    message.failed = false;
                    ScheduleMessages.commit(activity, message);
                }
            });
        });
        if (message.text() != null) {
            action(dialog, box, message, "edit", vi ? "Sửa nội dung" : "Edit text", () -> ScheduleEditor.edit(activity, message));
        }
        action(dialog, box, message, "share", sendLabel(message), () -> sendNow(message));
        action(dialog, box, message, "delete", vi ? "Hủy hẹn" : "Cancel message", () -> confirmCancel(message));
        ZaloForm.showSheet(dialog, box, activity);
    }

    private void action(Dialog dialog, LinearLayout box, ScheduledMessage message, String icon, String label, Runnable run) {
        boolean delete = "delete".equals(icon);
        TextView row = ZaloUi.text(activity, label, dark);
        if (delete) row.setTextColor(ZaloForm.ERROR_COLOR);
        Drawable image = ZaloUi.icon(activity, icon, dark);
        if (image != null) {
            image.setTint(delete ? ZaloForm.ERROR_COLOR : ZaloUi.secondaryText(dark));
            image.setBounds(0, 0, px(24), px(24));
            row.setCompoundDrawables(image, null, null, null);
            row.setCompoundDrawablePadding(px(16));
        }
        row.setMinHeight(px(52));
        row.setOnClickListener(view -> {
            dialog.dismiss();
            run(message, label, run);
        });
        box.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void run(ScheduledMessage message, String label, Runnable run) {
        if (gone(message)) return;
        try {
            run.run();
        } catch (RuntimeException failure) {
            NezumiLog.e(Patch.SCHEDULE_MESSAGES, "SchedulePage", label + " failed", failure);
        }
    }

    private int px(float dp) {
        return ZaloUi.px(activity, dp);
    }

    /** The message was sent, or is being sent, since it was drawn. */
    private boolean gone(ScheduledMessage message) {
        Context context = activity;
        if (ScheduleStore.get(context, message.id) == message && !message.sending) return false;
        ScheduleMessages.toast(context, vi ? "Tin này đã được gửi" : "This message was already sent");
        return true;
    }
}
