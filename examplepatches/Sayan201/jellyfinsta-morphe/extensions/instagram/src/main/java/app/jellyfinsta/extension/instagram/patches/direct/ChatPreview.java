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
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.TextUtils;
import android.text.format.DateUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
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
 * Preview in a chat's long-press menu: displays the newest cached messages in an Instagram-styled
 * sheet without sending Seen, supports tapping shared media or opening the full chat in temporary
 * Ghost Mode (no read receipts until returning to inbox), quick reply, mark-as-read, and filtering.
 */
@SuppressWarnings("unused")
public final class ChatPreview {
    // Prefer unused DM menu enum constants that Piko (MarkChatAsRead / HiddenChats) never intercepts.
    static final String[] ROW_CANDIDATES = {
            "AUDIO_CALL",
            "VIDEO_CALL",
            "THREAD_LEVEL_DEBUG"
    };
    static final int SHOWN = 30;
    static final long RELOAD_MS = 800L;
    private static final long TIMESTAMP_CLUSTER_GAP_MICROS = 15L * 60L * 1_000_000L;
    private static final String ARG_SCROLL_TO_MESSAGE_ID =
            "DirectFragment.DIRECT_FRAGMENT_ARGUMENT_SCROLL_TO_MESSAGE_ID";

    private static final ExecutorService LOADER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static volatile boolean ghostSessionActive;
    private static volatile String ghostThreadId;
    private static volatile boolean launchingGhostThread;
    private static volatile boolean awaitingGhostFragmentAttach;
    private static volatile boolean explicitMarkRead;
    private static volatile String pendingScrollMessageId;
    private static volatile WeakReference<Object> ghostFragmentRef = new WeakReference<>(null);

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

        default boolean canOpenThread() {
            return false;
        }

        default boolean openThread(Activity activity, Object analyticsModule, Object session, Object key) {
            return false;
        }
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

        @Override
        public boolean canOpenThread() {
            return PreviewMessages.canOpenThread();
        }

        @Override
        public boolean openThread(Activity activity, Object analyticsModule, Object session, Object key) {
            return PreviewMessages.openThread(activity, analyticsModule, session, key);
        }
    };

    static volatile Access access = PATCHED;

    enum MediaType {
        NONE,
        REEL,
        POST,
        STORY,
        MEDIA,
        VOICE,
        STICKER,
        VIEW_ONCE,
        ATTACHMENT
    }

    static final class Line {
        final String text;
        final long micros;
        final boolean mine;
        final Object message;
        final String messageId;
        final MediaType mediaType;

        Line(String text, long micros, boolean mine, Object message) {
            this(text, micros, mine, message, null, MediaType.NONE);
        }

        Line(String text, long micros, boolean mine, Object message, String messageId, MediaType mediaType) {
            this.text = text;
            this.micros = micros;
            this.mine = mine;
            this.message = message;
            this.messageId = messageId;
            this.mediaType = mediaType == null ? MediaType.NONE : mediaType;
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
        return open(chosen, session, key, null, ChatPreview::switchedOn);
    }

    public static boolean open(Object chosen, Object session, Object key, Object analyticsModule) {
        return open(chosen, session, key, analyticsModule, ChatPreview::switchedOn);
    }

    static boolean open(Object chosen, Object session, Object key, BooleanSupplier on) {
        return open(chosen, session, key, null, on);
    }

    static boolean open(
            Object chosen,
            Object session,
            Object key,
            Object analyticsModule,
            BooleanSupplier on
    ) {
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
            show(activity, session, key, analyticsModule, canMark);
        } catch (Throwable t) {
            Logger.printException(() -> "ChatPreview: show failed", t);
            Utils.showToastShort(labelText("jellyfinsta_preview_load_failed", "Couldn't load this chat"));
        }
        return true;
    }

    public static boolean shouldSuppressSeen(String threadId) {
        if (!switchedOn() || explicitMarkRead || !ghostSessionActive) {
            return false;
        }
        if (ghostThreadId == null || threadId == null || threadId.isEmpty()) {
            return true;
        }
        return ghostThreadId.equals(threadId);
    }

    public static void onNativeThreadLaunch() {
        if (!launchingGhostThread) {
            endGhostSession(true);
        }
    }

    public static void onThreadFragmentCreated(Object fragment) {
        if (awaitingGhostFragmentAttach && fragment != null) {
            awaitingGhostFragmentAttach = false;
            ghostFragmentRef = new WeakReference<>(fragment);
        }
    }

    public static void onThreadFragmentDestroyed(Object fragment) {
        if (fragment != null && ghostFragmentRef.get() == fragment) {
            endGhostSession(true);
        }
    }

    public static void applyPendingScrollTarget(Bundle bundle) {
        String messageId = pendingScrollMessageId;
        pendingScrollMessageId = null;
        if (bundle != null && !isEmpty(messageId)) {
            bundle.putString(ARG_SCROLL_TO_MESSAGE_ID, messageId);
        }
    }

    static void beginGhostSession(String threadId) {
        ghostThreadId = !isEmpty(threadId) ? threadId : null;
        ghostSessionActive = true;
    }

    static void endGhostSession() {
        endGhostSession(false);
    }

    static void endGhostSession(boolean notifyIfAttached) {
        boolean wasActiveAndEntered = ghostSessionActive && ghostFragmentRef.get() != null;
        ghostSessionActive = false;
        ghostThreadId = null;
        awaitingGhostFragmentAttach = false;
        pendingScrollMessageId = null;
        ghostFragmentRef = new WeakReference<>(null);
        if (notifyIfAttached && wasActiveAndEntered) {
            MAIN_HANDLER.post(() -> Utils.showToastShort(
                    labelText("jellyfinsta_preview_ghost_ended", "Exited Ghost preview • Read receipts resumed")
            ));
        }
    }

    static boolean isGhostSessionActive() {
        return ghostSessionActive;
    }

    static boolean openInGhostMode(
            Activity activity,
            Object session,
            Object key,
            Object analyticsModule,
            String messageId
    ) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || !canOpenGhostThread(analyticsModule)) {
            return false;
        }
        String threadId = null;
        try {
            threadId = access.threadId(key);
        } catch (Throwable ignored) {
        }
        beginGhostSession(threadId);
        pendingScrollMessageId = !isEmpty(messageId) ? messageId : null;
        awaitingGhostFragmentAttach = true;
        launchingGhostThread = true;
        try {
            boolean launched = access.openThread(activity, analyticsModule, session, key);
            if (!launched) {
                endGhostSession();
                return false;
            }
            Utils.showToastShort(labelText("jellyfinsta_preview_ghost_active", "Ghost preview • Read receipts paused"));
            return true;
        } catch (Throwable t) {
            endGhostSession();
            Logger.printException(() -> "ChatPreview: openInGhostMode failed", t);
            return false;
        } finally {
            launchingGhostThread = false;
        }
    }

    private static boolean canOpenGhostThread(Object analyticsModule) {
        return Pref.previewChatsGhostOpen() && analyticsModule != null && access.canOpenThread();
    }

    static Object row(Class<?> menu) {
        if (menu == null) return null;
        Object[] constants = menu.getEnumConstants();
        if (constants == null) return null;
        for (String candidate : ROW_CANDIDATES) {
            for (Object constant : constants) {
                if (constant instanceof Enum && candidate.equals(((Enum<?>) constant).name())) {
                    return constant;
                }
            }
        }
        return null;
    }

    static boolean isRow(Object row) {
        return row instanceof Enum && row == row(row.getClass());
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
            String rawText = reader.text(message);
            String kind = reader.kind(message);
            MediaType mediaType = classifyMedia(rawText, kind);
            String msgId = null;
            try {
                msgId = reader.id(message);
            } catch (Throwable ignored) {
            }
            lines.add(new Line(
                    describe(rawText, kind),
                    micros(reader.time(message)),
                    mine,
                    message,
                    msgId,
                    mediaType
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

    static MediaType classifyMedia(String text, String kind) {
        if (text != null && !text.trim().isEmpty()) {
            return MediaType.NONE;
        }
        String type = kind == null ? "" : kind.toUpperCase(Locale.ROOT);
        if (type.contains("RAVEN") || type.contains("VISUAL") || type.contains("EPHEMERAL")) {
            return MediaType.VIEW_ONCE;
        }
        if (type.contains("VOICE") || type.contains("AUDIO")) {
            return MediaType.VOICE;
        }
        if (type.contains("CLIP") || type.contains("REEL")) {
            return MediaType.REEL;
        }
        if (type.contains("STORY")) {
            return MediaType.STORY;
        }
        if (type.contains("ANIMATED") || type.contains("STICKER") || type.contains("GIF")) {
            return MediaType.STICKER;
        }
        if (type.contains("LIKE")) {
            return MediaType.NONE;
        }
        if (type.contains("SHARE") || type.contains("XMA") || type.contains("POST")) {
            return MediaType.POST;
        }
        if (type.contains("MEDIA") || type.contains("PHOTO") || type.contains("VIDEO")) {
            return MediaType.MEDIA;
        }
        return MediaType.ATTACHMENT;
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
        explicitMarkRead = true;
        try {
            String threadId = reader.threadId(key);
            String messageId = reader.id(newest);
            String senderId = reader.sender(newest);
            if (isEmpty(threadId) || isEmpty(messageId) || isEmpty(senderId)) {
                return false;
            }
            reader.sendSeen(session, threadId, messageId, senderId);
            reader.markUnread(session, key, false);
            endGhostSession();
            return true;
        } catch (Throwable t) {
            Logger.printException(() -> "ChatPreview: markRead failed", t);
            return false;
        } finally {
            explicitMarkRead = false;
        }
    }

    static AlertDialog show(Activity activity, Object session, Object key, boolean canMark) {
        return show(activity, session, key, null, canMark);
    }

    static AlertDialog show(
            Activity activity,
            Object session,
            Object key,
            Object analyticsModule,
            boolean canMark
    ) {
        boolean dark = UI.isDarkMode();
        int sheetBg = dark ? 0xFF121214 : 0xFFFFFFFF;
        int cardBg = dark ? 0xFF262629 : 0xFFEFEFEF;
        int inputBg = dark ? 0xFF1C1C1F : 0xFFF3F3F5;
        int strokeColor = dark ? 0xFF2B2B30 : 0xFFE5E5EA;
        int titleColor = resolveThemedColor("igds_color_primary_text", dark ? 0xFFF5F5F7 : 0xFF111111);
        int summaryColor = resolveThemedColor("igds_color_secondary_text", dark ? 0xFFA2A2AD : 0xFF6E6E73);
        int accentColor = resolveColor("igds_primary_button", 0xFF0095F6);
        int padOuter = UI.dp(activity, 16);
        int gap = UI.dp(activity, 10);
        boolean canGhostOpen = canOpenGhostThread(analyticsModule);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(padOuter, UI.dp(activity, 14), padOuter, UI.dp(activity, 12));

        // Instagram-style header row: title + Ghost Mode pill + Open chat button
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(UI.dp(activity, 2), 0, UI.dp(activity, 2), UI.dp(activity, 10));

        TextView titleView = new TextView(activity);
        titleView.setText(labelText("jellyfinsta_preview_label", "Preview"));
        titleView.setTextColor(titleColor);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        titleView.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        header.addView(titleView);

        if (canGhostOpen) {
            TextView ghostBadge = new TextView(activity);
            ghostBadge.setText(labelText("jellyfinsta_preview_ghost_badge", "Ghost Mode"));
            ghostBadge.setTextColor(dark ? 0xFFD8B4FE : 0xFF6D28D9);
            ghostBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            ghostBadge.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            ghostBadge.setPadding(UI.dp(activity, 8), UI.dp(activity, 3), UI.dp(activity, 8), UI.dp(activity, 3));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(dark ? 0x298B5CF6 : 0x1A7C3AED);
            badgeBg.setCornerRadius(UI.dp(activity, 12));
            ghostBadge.setBackground(badgeBg);
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            badgeLp.setMarginStart(UI.dp(activity, 8));
            header.addView(ghostBadge, badgeLp);
        }

        View headerSpacer = new View(activity);
        header.addView(headerSpacer, new LinearLayout.LayoutParams(0, 1, 1f));

        TextView openChatBtn = new TextView(activity);
        if (canGhostOpen) {
            openChatBtn.setText(labelText("jellyfinsta_preview_open_chat", "Open chat"));
            openChatBtn.setTextColor(titleColor);
            openChatBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            openChatBtn.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            openChatBtn.setPadding(UI.dp(activity, 12), UI.dp(activity, 6), UI.dp(activity, 12), UI.dp(activity, 6));
            GradientDrawable openBg = new GradientDrawable();
            openBg.setColor(cardBg);
            openBg.setCornerRadius(UI.dp(activity, 16));
            openBg.setStroke(UI.dp(activity, 1), strokeColor);
            openChatBtn.setBackground(openBg);
            header.addView(openChatBtn);
        }

        root.addView(header);

        View topDivider = new View(activity);
        topDivider.setBackgroundColor(strokeColor);
        root.addView(topDivider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UI.dp(activity, 1)));

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, UI.dp(activity, 10), 0, UI.dp(activity, 6));
        TextView status = new TextView(activity);
        status.setText(labelText("jellyfinsta_preview_loading", "Loading"));
        status.setTextColor(summaryColor);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        status.setTypeface(Typeface.DEFAULT);
        status.setGravity(Gravity.CENTER_HORIZONTAL);
        status.setPadding(0, UI.dp(activity, 16), 0, UI.dp(activity, 16));
        list.addView(status);

        int maxH = (int) (activity.getResources().getDisplayMetrics().heightPixels * 0.50f);
        Capped scroll = new Capped(activity, maxH);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(list);

        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
        );
        root.addView(scroll, scrollLp);

        boolean showReply = Pref.previewChatsReply();
        EditText field = new EditText(activity);
        TextView send = new TextView(activity);
        if (showReply) {
            field.setHint(labelText("jellyfinsta_preview_write_hint", "Write a message"));
            field.setHintTextColor(summaryColor);
            field.setTextColor(titleColor);
            field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            field.setTypeface(Typeface.DEFAULT);
            field.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                    | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            field.setMaxLines(4);
            field.setPadding(UI.dp(activity, 14), UI.dp(activity, 9), UI.dp(activity, 14), UI.dp(activity, 9));
            GradientDrawable fieldBg = new GradientDrawable();
            fieldBg.setColor(inputBg);
            fieldBg.setCornerRadius(UI.dp(activity, 22));
            fieldBg.setStroke(UI.dp(activity, 1), strokeColor);
            field.setBackground(fieldBg);

            send.setText(labelText("jellyfinsta_preview_send", "Send"));
            send.setTextColor(Color.WHITE);
            send.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            send.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            GradientDrawable sendBg = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{0xFF7B3FE4, 0xFF3E68FF}
            );
            sendBg.setCornerRadius(UI.dp(activity, 20));
            send.setBackground(sendBg);
            send.setPadding(UI.dp(activity, 16), UI.dp(activity, 9), UI.dp(activity, 16), UI.dp(activity, 9));

            LinearLayout composer = new LinearLayout(activity);
            composer.setOrientation(LinearLayout.HORIZONTAL);
            composer.setGravity(Gravity.CENTER_VERTICAL);
            composer.addView(field, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout.LayoutParams sendAt = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            sendAt.setMarginStart(UI.dp(activity, 8));
            composer.addView(send, sendAt);

            LinearLayout.LayoutParams composerAt = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            composerAt.topMargin = gap;
            root.addView(composer, composerAt);
        }

        // Clean bottom footer actions (Close / Mark as read)
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        footerLp.topMargin = UI.dp(activity, 10);

        TextView closeBtn = new TextView(activity);
        closeBtn.setText(labelText("jellyfinsta_preview_close", "Close"));
        closeBtn.setTextColor(summaryColor);
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        closeBtn.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        closeBtn.setPadding(UI.dp(activity, 14), UI.dp(activity, 8), UI.dp(activity, 14), UI.dp(activity, 8));
        footer.addView(closeBtn);

        TextView markReadBtn = new TextView(activity);
        if (canMark) {
            markReadBtn.setText(labelText("jellyfinsta_preview_mark_read_action", "Mark as read"));
            markReadBtn.setTextColor(accentColor);
            markReadBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            markReadBtn.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            markReadBtn.setPadding(UI.dp(activity, 14), UI.dp(activity, 8), UI.dp(activity, 14), UI.dp(activity, 8));
            GradientDrawable markBg = new GradientDrawable();
            markBg.setColor(dark ? 0x1F0095F6 : 0x140095F6);
            markBg.setCornerRadius(UI.dp(activity, 16));
            markReadBtn.setBackground(markBg);
            LinearLayout.LayoutParams markLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            markLp.setMarginStart(UI.dp(activity, 6));
            footer.addView(markReadBtn, markLp);
        }
        root.addView(footer, footerLp);

        int theme = dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : 0;
        AlertDialog.Builder builder = theme != 0
                ? new AlertDialog.Builder(activity, theme)
                : new AlertDialog.Builder(activity);
        builder.setView(root);
        AlertDialog box = builder.create();
        box.show();
        if (box.getWindow() != null) {
            box.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            GradientDrawable dialogBg = new GradientDrawable();
            dialogBg.setColor(sheetBg);
            dialogBg.setCornerRadius(UI.dp(activity, 24));
            dialogBg.setStroke(UI.dp(activity, 1), strokeColor);
            box.getWindow().setBackgroundDrawable(dialogBg);
        }

        List<List<Line>> shown = new ArrayList<>(Collections.singletonList(null));
        Runnable onOpenGhostDefault = () -> {
            if (openInGhostMode(activity, session, key, analyticsModule, null)) {
                box.dismiss();
            }
        };
        if (canGhostOpen) {
            openChatBtn.setOnClickListener(v -> onOpenGhostDefault.run());
        }
        closeBtn.setOnClickListener(v -> box.dismiss());

        LineClickHandler mediaClickHandler = line -> {
            if (!canGhostOpen) return;
            if (openInGhostMode(activity, session, key, analyticsModule, line.messageId)) {
                box.dismiss();
            }
        };

        Runnable load = () -> load(box, list, status, scroll, session, key, shown, canGhostOpen, mediaClickHandler);
        if (canMark) {
            markReadBtn.setOnClickListener(view -> {
                if (markRead(session, key, shown.get(0), access)) {
                    Utils.showToastShort(labelText("jellyfinsta_preview_marked_read", "Marked as read"));
                    box.dismiss();
                } else {
                    Utils.showToastShort(labelText("jellyfinsta_preview_mark_read_failed", "Couldn't mark as read"));
                }
            });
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

    interface LineClickHandler {
        void onClick(Line line);
    }

    private static void load(
            AlertDialog box,
            LinearLayout list,
            TextView status,
            Capped scroll,
            Object session,
            Object key,
            List<List<Line>> shown,
            boolean canGhostOpen,
            LineClickHandler mediaClickHandler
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
                fill(list, status, result, Pref.previewChatsTimestamps(), canGhostOpen, mediaClickHandler);
                scroll.showEnd();
            });
        });
    }

    static void fill(LinearLayout list, TextView status, List<Line> lines, boolean showTimestamps) {
        fill(list, status, lines, showTimestamps, false, null);
    }

    static void fill(
            LinearLayout list,
            TextView status,
            List<Line> lines,
            boolean showTimestamps,
            boolean canGhostOpen,
            LineClickHandler mediaClickHandler
    ) {
        Context context = list.getContext();
        boolean dark = UI.isDarkMode();
        int cardColor = dark ? 0xFF262629 : 0xFFEFEFEF;
        int mediaStroke = dark ? 0xFF34343B : 0xFFDCDCE2;
        int titleColor = resolveThemedColor("igds_color_primary_text", dark ? 0xFFF5F5F7 : 0xFF111111);
        int summaryColor = resolveThemedColor("igds_color_secondary_text", dark ? 0xFFA2A2AD : 0xFF6E6E73);

        list.removeAllViews();
        if (lines == null || lines.isEmpty()) {
            status.setText(lines == null
                    ? labelText("jellyfinsta_preview_load_failed", "Couldn't load this chat")
                    : labelText("jellyfinsta_preview_empty", "Nothing here yet"));
            list.addView(status);
            return;
        }

        int maxBubbleWidth = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.62f);
        float bigR = UI.dp(context, 20);
        float smallR = UI.dp(context, 5);
        int clusterGap = UI.dp(context, 3);
        int turnGap = UI.dp(context, 10);

        long lastDividerMicros = 0L;
        int size = lines.size();
        for (int i = 0; i < size; i++) {
            Line line = lines.get(i);
            boolean showDividerHere = showTimestamps
                    && line.micros > 0
                    && (lastDividerMicros == 0L || (line.micros - lastDividerMicros) >= TIMESTAMP_CLUSTER_GAP_MICROS);

            if (showDividerHere) {
                lastDividerMicros = line.micros;
                TextView time = new TextView(context);
                long millis = line.micros / 1000L;
                int flags = DateUtils.FORMAT_SHOW_TIME;
                if (!DateUtils.isToday(millis)) {
                    flags |= DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_ABBREV_MONTH;
                }
                time.setText(DateUtils.formatDateTime(context, millis, flags));
                time.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                time.setTypeface(Typeface.DEFAULT);
                time.setTextColor(summaryColor);
                time.setGravity(Gravity.CENTER_HORIZONTAL);
                LinearLayout.LayoutParams timeLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                timeLp.topMargin = i == 0 ? 0 : UI.dp(context, 6);
                timeLp.bottomMargin = UI.dp(context, 8);
                list.addView(time, timeLp);
            }

            boolean samePrev = i > 0
                    && !showDividerHere
                    && lines.get(i - 1).mine == line.mine
                    && lines.get(i - 1).mediaType == MediaType.NONE
                    && line.mediaType == MediaType.NONE;
            boolean nextBreaksTime = (i + 1 < size)
                    && showTimestamps
                    && lines.get(i + 1).micros > 0
                    && line.micros > 0
                    && (lines.get(i + 1).micros - lastDividerMicros) >= TIMESTAMP_CLUSTER_GAP_MICROS;
            boolean sameNext = (i + 1 < size)
                    && !nextBreaksTime
                    && lines.get(i + 1).mine == line.mine
                    && lines.get(i + 1).mediaType == MediaType.NONE
                    && line.mediaType == MediaType.NONE;

            float[] radii = bubbleRadii(line.mine, samePrev, sameNext, bigR, smallR);

            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setGravity(line.mine ? Gravity.END : Gravity.START);

            View bubbleView;
            if (line.mediaType != MediaType.NONE) {
                bubbleView = createMediaCard(
                        context,
                        line,
                        dark,
                        cardColor,
                        mediaStroke,
                        titleColor,
                        summaryColor,
                        maxBubbleWidth,
                        canGhostOpen,
                        mediaClickHandler
                );
            } else {
                TextView bubble = new TextView(context);
                bubble.setText(line.text);
                bubble.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                bubble.setTypeface(Typeface.DEFAULT);
                bubble.setLineSpacing(0f, 1.12f);
                bubble.setTextColor(line.mine ? Color.WHITE : titleColor);
                bubble.setTextIsSelectable(true);

                GradientDrawable surface;
                if (line.mine) {
                    surface = new GradientDrawable(
                            GradientDrawable.Orientation.TL_BR,
                            dark ? new int[]{0xFF7B3FE4, 0xFF3E68FF} : new int[]{0xFF6B3DF5, 0xFF0095F6}
                    );
                } else {
                    surface = new GradientDrawable();
                    surface.setColor(cardColor);
                }
                surface.setCornerRadii(radii);
                bubble.setBackground(surface);
                bubble.setPadding(UI.dp(context, 14), UI.dp(context, 9), UI.dp(context, 14), UI.dp(context, 9));
                bubble.setMaxWidth(maxBubbleWidth);
                bubbleView = bubble;
            }

            row.addView(bubbleView);

            LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            at.bottomMargin = sameNext ? clusterGap : turnGap;
            list.addView(row, at);
        }
    }

    private static View createMediaCard(
            Context context,
            Line line,
            boolean dark,
            int cardColor,
            int mediaStroke,
            int titleColor,
            int summaryColor,
            int maxBubbleWidth,
            boolean canGhostOpen,
            LineClickHandler clickHandler
    ) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(UI.dp(context, 12), UI.dp(context, 10), UI.dp(context, 14), UI.dp(context, 10));

        GradientDrawable cardBg;
        if (line.mine) {
            cardBg = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    dark ? new int[]{0xFF5D34B8, 0xFF2D4EC4} : new int[]{0xFF5A37D6, 0xFF007CE0}
            );
        } else {
            cardBg = new GradientDrawable();
            cardBg.setColor(cardColor);
            cardBg.setStroke(UI.dp(context, 1), mediaStroke);
        }
        cardBg.setCornerRadius(UI.dp(context, 18));
        card.setBackground(cardBg);

        TextView iconBadge = new TextView(context);
        iconBadge.setText(mediaBadgeGlyph(line.mediaType));
        iconBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        iconBadge.setTextColor(line.mine ? Color.WHITE : titleColor);
        iconBadge.setGravity(Gravity.CENTER);
        GradientDrawable iconBg = new GradientDrawable();
        iconBg.setShape(GradientDrawable.OVAL);
        iconBg.setColor(line.mine ? 0x33FFFFFF : (dark ? 0x22FFFFFF : 0x14000000));
        iconBadge.setBackground(iconBg);
        int badgeSize = UI.dp(context, 34);
        card.addView(iconBadge, new LinearLayout.LayoutParams(badgeSize, badgeSize));

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        colLp.setMarginStart(UI.dp(context, 10));

        TextView title = new TextView(context);
        title.setText(line.text);
        title.setTextColor(line.mine ? Color.WHITE : titleColor);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(title);

        if (canGhostOpen) {
            TextView sub = new TextView(context);
            sub.setText(labelText("jellyfinsta_preview_tap_to_view", "Tap to view without read receipt"));
            sub.setTextColor(line.mine ? 0xCCFFFFFF : summaryColor);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            sub.setTypeface(Typeface.DEFAULT);
            sub.setSingleLine(true);
            sub.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(sub);
        }
        card.addView(textCol, colLp);
        card.setMinimumWidth(Math.min(maxBubbleWidth, UI.dp(context, 210)));

        if (canGhostOpen && clickHandler != null) {
            card.setClickable(true);
            card.setFocusable(true);
            card.setOnClickListener(v -> clickHandler.onClick(line));
        }
        return card;
    }

    private static String mediaBadgeGlyph(MediaType type) {
        switch (type) {
            case REEL:
            case MEDIA:
                return "\u25B6";
            case POST:
                return "\u25A3";
            case STORY:
                return "\u25CE";
            case VOICE:
                return "\u266A";
            case VIEW_ONCE:
                return "\u25C9";
            case STICKER:
                return "\u2726";
            default:
                return "\u2022";
        }
    }

    private static float[] bubbleRadii(
            boolean mine,
            boolean samePrev,
            boolean sameNext,
            float big,
            float small
    ) {
        float tl = (!mine && samePrev) ? small : big;
        float tr = (mine && samePrev) ? small : big;
        float br = (mine && sameNext) ? small : big;
        float bl = (!mine && sameNext) ? small : big;
        return new float[]{tl, tl, tr, tr, br, br, bl, bl};
    }

    private static int resolveThemedColor(String name, int fallback) {
        try {
            int color = UI.getThemedColour(name);
            return color != 0 ? color : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static int resolveColor(String name, int fallback) {
        try {
            int color = ResourceUtils.getColor(name, fallback);
            return color != 0 ? color : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    static boolean switchedOn() {
        return SettingsStatus.previewChats && Pref.previewChats();
    }

    public static boolean hidePlusUpsell() {
        return switchedOn() && Pref.previewChatsHideUpsell();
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
