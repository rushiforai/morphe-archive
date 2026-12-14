/*
 * Copyright (C) 2026 Jellyfinsta / HushGram contributors
 *
 * Derived from SysAdminDoc/HushGram ChatPreview (GPLv3).
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.patches.direct;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.format.DateUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BooleanSupplier;

import app.jellyfinsta.extension.instagram.constants.UI;
import app.jellyfinsta.extension.instagram.settings.SettingsStatus;
import app.jellyfinsta.extension.instagram.utils.IgStr;
import app.jellyfinsta.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;

/**
 * Preview in a chat's long-press menu: displays the newest cached messages without opening the
 * chat or sending Seen, with configurable quick reply, mark-as-read, timestamps, and notice filtering.
 */
@SuppressWarnings("unused")
public final class ChatPreview {
    static final String ROW = "THREAD_LEVEL_DEBUG";
    static final int SHOWN = 30;
    static final long RELOAD_MS = 800L;

    private static final ExecutorService LOADER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    interface Access {
        List<Object> messages(Object session, Object key);

        void send(Object session, Object key, String text);

        boolean isMessage(Object message);

        String text(Object message);

        String time(Object message);

        String kind(Object message);

        boolean mine(Object message);

        String id(Object message);

        String sender(Object message);

        String account(Object session);

        String threadId(Object key);

        boolean hasMarkReadHooks();

        void sendSeen(Object session, String threadId, String messageId, String senderId);

        void markUnread(Object session, Object key, boolean unread);
    }

    static final Access PATCHED = new Access() {
        @Override
        public List<Object> messages(Object session, Object key) {
            return PreviewMessages.messages(session, key, true);
        }

        @Override
        public void send(Object session, Object key, String text) {
            PreviewMessages.send(session, key, text, null);
        }

        @Override
        public boolean isMessage(Object message) {
            return PreviewMessages.isMessage(message);
        }

        @Override
        public String text(Object message) {
            return PreviewMessages.text(message);
        }

        @Override
        public String time(Object message) {
            return PreviewMessages.time(message);
        }

        @Override
        public String kind(Object message) {
            return PreviewMessages.kind(message);
        }

        @Override
        public boolean mine(Object message) {
            return PreviewMessages.sentByViewer(message);
        }

        @Override
        public String id(Object message) {
            return PreviewMessages.id(message);
        }

        @Override
        public String sender(Object message) {
            return PreviewMessages.sender(message);
        }

        @Override
        public String account(Object session) {
            return PreviewMessages.accountId(session);
        }

        @Override
        public String threadId(Object key) {
            return PreviewMessages.threadId(key);
        }

        @Override
        public boolean hasMarkReadHooks() {
            return PreviewMessages.hasMarkReadHooks();
        }

        @Override
        public void sendSeen(Object session, String threadId, String messageId, String senderId) {
            PreviewMessages.sendSeen(session, null, threadId, messageId, senderId);
        }

        @Override
        public void markUnread(Object session, Object key, boolean unread) {
            PreviewMessages.markUnread(session, key, unread);
        }
    };

    static volatile Access access = PATCHED;

    static final class Line {
        final String text;
        final long micros;
        final boolean mine;
        final Object message;

        Line(String text, long micros, boolean mine, Object message) {
            this.text = text;
            this.micros = micros;
            this.mine = mine;
            this.message = message;
        }
    }

    private ChatPreview() {}

    public static void offer(List<Object> rows, Object menu) {
        offer(rows, menu, ChatPreview::switchedOn);
    }

    static void offer(List<Object> rows, Object menu, BooleanSupplier on) {
        try {
            if (rows == null || !(menu instanceof Class) || !on.getAsBoolean()) return;
            Object row = row((Class<?>) menu);
            if (row != null && !rows.contains(row)) {
                rows.add(0, row);
            }
        } catch (Throwable t) {
            Logger.printException(() -> "ChatPreview: offer failed", t);
        }
    }

    public static void label(List<Object> rows, String[] labels) {
        label(rows, labels, ChatPreview::switchedOn);
    }

    static void label(List<Object> rows, String[] labels, BooleanSupplier on) {
        try {
            if (rows == null || labels == null || !on.getAsBoolean()) return;
            int count = Math.min(rows.size(), labels.length);
            for (int at = 0; at < count; at++) {
                if (isRow(rows.get(at))) {
                    labels[at] = labelText("jellyfinsta_preview_label", "Preview");
                }
            }
        } catch (Throwable t) {
            Logger.printException(() -> "ChatPreview: label failed", t);
        }
    }

    public static boolean open(Object chosen, Object session, Object key) {
        return open(chosen, session, key, ChatPreview::switchedOn);
    }

    static boolean open(Object chosen, Object session, Object key, BooleanSupplier on) {
        try {
            if (!isRow(chosen) || !on.getAsBoolean()) return false;
        } catch (Throwable t) {
            Logger.printException(() -> "ChatPreview: open check failed", t);
            return false;
        }
        try {
            Activity activity = Utils.getActivity();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                Utils.showToastShort(labelText("jellyfinsta_preview_load_failed", "Couldn't load this chat"));
                return true;
            }
            boolean canMark = Pref.previewChatsMarkRead() && access.hasMarkReadHooks();
            show(activity, session, key, canMark);
        } catch (Throwable t) {
            Logger.printException(() -> "ChatPreview: show failed", t);
            Utils.showToastShort(labelText("jellyfinsta_preview_load_failed", "Couldn't load this chat"));
        }
        return true;
    }

    static Object row(Class<?> menu) {
        Object[] constants = menu.getEnumConstants();
        if (constants == null) return null;
        for (Object constant : constants) {
            if (isRow(constant)) return constant;
        }
        return null;
    }

    static boolean isRow(Object row) {
        return row instanceof Enum && ROW.equals(((Enum<?>) row).name());
    }

    static List<Line> read(Object session, Object key, Access reader) {
        return read(session, key, reader, Pref.previewChatsHideActionLogs());
    }

    static List<Line> read(Object session, Object key, Access reader, boolean hideActionLogs) {
        List<Object> all = reader.messages(session, key);
        if (all == null) return null;
        List<Object> messages = new ArrayList<>();
        for (Object message : new ArrayList<>(all)) {
            if (message == null || !reader.isMessage(message)) continue;
            String kind = reader.kind(message);
            if (hideActionLogs && kind != null && kind.toUpperCase(Locale.ROOT).contains("ACTION_LOG")) {
                continue;
            }
            messages.add(message);
        }
        String you = you(session, messages, reader);
        List<Line> lines = new ArrayList<>();
        for (Object message : messages) {
            boolean mine = reader.mine(message) || (you != null && you.equals(sender(message, reader)));
            lines.add(new Line(
                    describe(reader.text(message), reader.kind(message)),
                    micros(reader.time(message)),
                    mine,
                    message
            ));
        }
        Collections.sort(lines, Comparator.comparingLong(line -> line.micros));
        if (lines.size() <= SHOWN) return lines;
        return new ArrayList<>(lines.subList(lines.size() - SHOWN, lines.size()));
    }

    static String you(Object session, List<Object> messages, Access reader) {
        try {
            String id = reader.account(session);
            if (id != null && !id.isEmpty()) return id;
        } catch (Throwable t) {
            Logger.printDebug(() -> "ChatPreview: account lookup failed: " + t.getMessage());
        }
        for (Object message : messages) {
            if (!reader.mine(message)) continue;
            String id = sender(message, reader);
            if (id != null && !id.isEmpty()) return id;
        }
        return null;
    }

    private static String sender(Object message, Access reader) {
        try {
            return reader.sender(message);
        } catch (Throwable t) {
            return null;
        }
    }

    static String describe(String text, String kind) {
        if (text != null && !text.trim().isEmpty()) return text;
        String type = kind == null ? "" : kind.toUpperCase(Locale.ROOT);
        if (type.contains("RAVEN") || type.contains("VISUAL") || type.contains("EPHEMERAL")) {
            return labelText("jellyfinsta_preview_view_once", "View once message");
        }
        if (type.contains("VOICE") || type.contains("AUDIO")) {
            return labelText("jellyfinsta_preview_voice", "Voice message");
        }
        if (type.contains("CLIP") || type.contains("REEL")) {
            return labelText("jellyfinsta_preview_reel", "Reel");
        }
        if (type.contains("STORY")) {
            return labelText("jellyfinsta_preview_story", "Story");
        }
        if (type.contains("ANIMATED") || type.contains("STICKER") || type.contains("GIF")) {
            return labelText("jellyfinsta_preview_gif_sticker", "GIF or sticker");
        }
        if (type.contains("LIKE")) {
            return new String(Character.toChars(0x2764));
        }
        if (type.contains("SHARE") || type.contains("XMA") || type.contains("POST")) {
            return labelText("jellyfinsta_preview_post", "Post");
        }
        if (type.contains("MEDIA") || type.contains("PHOTO") || type.contains("VIDEO")) {
            return labelText("jellyfinsta_preview_media", "Photo or video");
        }
        return labelText("jellyfinsta_preview_attachment", "Attachment");
    }

    static long micros(String time) {
        if (time == null) return 0L;
        try {
            long value = Long.parseLong(time.trim());
            return value < 100_000_000_000_000L ? value * 1000L : value;
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    static Object newest(List<Line> lines) {
        return lines == null || lines.isEmpty() ? null : lines.get(lines.size() - 1).message;
    }

    static boolean markRead(Object session, Object key, List<Line> lines, Access reader) {
        Object newest = newest(lines);
        if (newest == null || !reader.hasMarkReadHooks()) return false;
        try {
            String threadId = reader.threadId(key);
            String messageId = reader.id(newest);
            String senderId = reader.sender(newest);
            if (isEmpty(threadId) || isEmpty(messageId) || isEmpty(senderId)) {
                return false;
            }
            reader.sendSeen(session, threadId, messageId, senderId);
            reader.markUnread(session, key, false);
            return true;
        } catch (Throwable t) {
            Logger.printException(() -> "ChatPreview: markRead failed", t);
            return false;
        }
    }

    static AlertDialog show(Activity activity, Object session, Object key, boolean canMark) {
        boolean dark = UI.isDarkMode();
        int bgColor = UI.getThemedColour("igds_color_primary_background");
        int cardColor = UI.getThemedColour("igds_color_secondary_background");
        int titleColor = UI.getThemedColour("igds_color_primary_text");
        int summaryColor = UI.getThemedColour("igds_color_secondary_text");
        int accentColor = ResourceUtils.getColor("igds_primary_button", 0xff0095f6);
        int strokeColor = UI.getThemedColour("igds_color_separator");
        int gap = UI.dp(activity, 12);

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        TextView status = new TextView(activity);
        status.setText(labelText("jellyfinsta_preview_loading", "Loading"));
        status.setTextColor(summaryColor);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        list.addView(status);

        int maxH = (int) (activity.getResources().getDisplayMetrics().heightPixels * 0.5f);
        Capped scroll = new Capped(activity, maxH);
        scroll.addView(list);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(UI.dp(activity, 20), gap, UI.dp(activity, 20), 0);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
        ));

        boolean showReply = Pref.previewChatsReply();
        EditText field = new EditText(activity);
        Button send = new Button(activity);
        if (showReply) {
            field.setHint(labelText("jellyfinsta_preview_write_hint", "Write a message"));
            field.setHintTextColor(summaryColor);
            field.setTextColor(titleColor);
            field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            field.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                    | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            field.setMaxLines(4);
            field.setPadding(UI.dp(activity, 12), UI.dp(activity, 10), UI.dp(activity, 12), UI.dp(activity, 10));
            GradientDrawable fieldBg = new GradientDrawable();
            fieldBg.setColor(cardColor);
            fieldBg.setCornerRadius(UI.dp(activity, 18));
            fieldBg.setStroke(UI.dp(activity, 1), strokeColor);
            field.setBackground(fieldBg);

            send.setText(labelText("jellyfinsta_preview_send", "Send"));
            send.setTextColor(Color.WHITE);
            send.setAllCaps(false);
            GradientDrawable sendBg = new GradientDrawable();
            sendBg.setColor(accentColor);
            sendBg.setCornerRadius(UI.dp(activity, 18));
            send.setBackground(sendBg);
            send.setPadding(UI.dp(activity, 14), UI.dp(activity, 8), UI.dp(activity, 14), UI.dp(activity, 8));

            LinearLayout composer = new LinearLayout(activity);
            composer.setOrientation(LinearLayout.HORIZONTAL);
            composer.setGravity(Gravity.CENTER_VERTICAL);
            composer.addView(field, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout.LayoutParams sendAt = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            sendAt.setMarginStart(gap / 2);
            composer.addView(send, sendAt);

            LinearLayout.LayoutParams composerAt = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            composerAt.topMargin = gap;
            root.addView(composer, composerAt);
        }

        int theme = dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : 0;
        AlertDialog.Builder builder = theme != 0
                ? new AlertDialog.Builder(activity, theme)
                : new AlertDialog.Builder(activity);
        builder.setTitle(labelText("jellyfinsta_preview_label", "Preview"))
                .setView(root)
                .setNegativeButton(labelText("jellyfinsta_preview_close", "Close"), null);
        if (canMark) {
            builder.setPositiveButton(labelText("jellyfinsta_preview_mark_read_action", "Mark as read"), null);
        }
        AlertDialog box = builder.create();
        box.show();
        if (box.getWindow() != null) {
            box.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            GradientDrawable dialogBg = new GradientDrawable();
            dialogBg.setColor(bgColor);
            dialogBg.setCornerRadius(UI.dp(activity, 16));
            box.getWindow().setBackgroundDrawable(dialogBg);
        }

        List<List<Line>> shown = new ArrayList<>(Collections.singletonList(null));
        Runnable load = () -> load(box, list, status, scroll, session, key, shown);
        if (canMark) {
            Button pos = box.getButton(AlertDialog.BUTTON_POSITIVE);
            if (pos != null) {
                pos.setTextColor(accentColor);
                pos.setOnClickListener(view -> {
                    if (markRead(session, key, shown.get(0), access)) {
                        Utils.showToastShort(labelText("jellyfinsta_preview_marked_read", "Marked as read"));
                        box.dismiss();
                    } else {
                        Utils.showToastShort(labelText("jellyfinsta_preview_mark_read_failed", "Couldn't mark as read"));
                    }
                });
            }
        }
        Button neg = box.getButton(AlertDialog.BUTTON_NEGATIVE);
        if (neg != null) {
            neg.setTextColor(summaryColor);
        }

        if (showReply) {
            send.setOnClickListener(view -> {
                String text = field.getText() == null ? "" : field.getText().toString().trim();
                if (text.isEmpty()) return;
                try {
                    access.send(session, key, text);
                    field.setText("");
                    Utils.showToastShort(labelText("jellyfinsta_preview_sent", "Sent"));
                    MAIN_HANDLER.postDelayed(load, RELOAD_MS);
                } catch (Throwable t) {
                    Logger.printException(() -> "ChatPreview: send failed", t);
                    Utils.showToastShort(labelText("jellyfinsta_preview_send_failed", "Couldn't send"));
                }
            });
        }
        load.run();
        return box;
    }

    private static void load(
            AlertDialog box,
            LinearLayout list,
            TextView status,
            Capped scroll,
            Object session,
            Object key,
            List<List<Line>> shown
    ) {
        LOADER.execute(() -> {
            List<Line> lines;
            try {
                lines = read(session, key, access);
            } catch (Throwable t) {
                Logger.printException(() -> "ChatPreview: read failed", t);
                lines = null;
            }
            List<Line> result = lines;
            MAIN_HANDLER.post(() -> {
                if (!box.isShowing()) return;
                if (result != null) shown.set(0, result);
                fill(list, status, result, Pref.previewChatsTimestamps());
                scroll.showEnd();
            });
        });
    }

    static void fill(LinearLayout list, TextView status, List<Line> lines, boolean showTimestamps) {
        Context context = list.getContext();
        int cardColor = UI.getThemedColour("igds_color_secondary_background");
        int titleColor = UI.getThemedColour("igds_color_primary_text");
        int summaryColor = UI.getThemedColour("igds_color_secondary_text");
        int accentColor = ResourceUtils.getColor("igds_primary_button", 0xff0095f6);

        list.removeAllViews();
        if (lines == null || lines.isEmpty()) {
            status.setText(lines == null
                    ? labelText("jellyfinsta_preview_load_failed", "Couldn't load this chat")
                    : labelText("jellyfinsta_preview_empty", "Nothing here yet"));
            list.addView(status);
            return;
        }
        int gap = UI.dp(context, 6);
        int maxBubbleWidth = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.6f);
        for (Line line : lines) {
            LinearLayout entry = new LinearLayout(context);
            entry.setOrientation(LinearLayout.VERTICAL);
            entry.setGravity(line.mine ? Gravity.END : Gravity.START);

            TextView bubble = new TextView(context);
            bubble.setText(line.text);
            bubble.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            bubble.setTextColor(line.mine ? Color.WHITE : titleColor);
            bubble.setTextIsSelectable(true);
            GradientDrawable surface = new GradientDrawable();
            surface.setColor(line.mine ? accentColor : cardColor);
            surface.setCornerRadius(UI.dp(context, 12));
            bubble.setBackground(surface);
            bubble.setPadding(UI.dp(context, 12), UI.dp(context, 8), UI.dp(context, 12), UI.dp(context, 8));
            bubble.setMaxWidth(maxBubbleWidth);
            entry.addView(bubble);

            if (showTimestamps && line.micros > 0) {
                TextView time = new TextView(context);
                long millis = line.micros / 1000L;
                int flags = DateUtils.FORMAT_SHOW_TIME;
                if (!DateUtils.isToday(millis)) {
                    flags |= DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_ABBREV_MONTH;
                }
                time.setText(DateUtils.formatDateTime(context, millis, flags));
                time.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                time.setTextColor(summaryColor);
                time.setPadding(UI.dp(context, 4), UI.dp(context, 2), UI.dp(context, 4), 0);
                entry.addView(time);
            }

            LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            at.bottomMargin = gap;
            list.addView(entry, at);
        }
    }

    static boolean switchedOn() {
        return SettingsStatus.previewChats && Pref.previewChats();
    }

    private static boolean isEmpty(String s) {
        return s == null || s.isEmpty();
    }

    private static String labelText(String key, String fallback) {
        try {
            String value = IgStr.str(key);
            return (value != null && !value.isEmpty() && !value.equals(key)) ? value : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    static final class Capped extends ScrollView {
        private final int most;
        private boolean toEnd;

        Capped(Context context, int most) {
            super(context);
            this.most = most;
        }

        void showEnd() {
            toEnd = true;
            requestLayout();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            if (h < oldh) toEnd = true;
            super.onSizeChanged(w, h, oldw, oldh);
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            super.onLayout(changed, l, t, r, b);
            if (toEnd && getChildCount() > 0) {
                toEnd = false;
                scrollTo(0, getChildAt(0).getHeight());
            }
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int size = MeasureSpec.getSize(heightMeasureSpec);
            int mode = MeasureSpec.getMode(heightMeasureSpec);
            int cap = mode == MeasureSpec.UNSPECIFIED ? most : Math.min(most, size);
            super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(cap, MeasureSpec.AT_MOST));
        }
    }
}
