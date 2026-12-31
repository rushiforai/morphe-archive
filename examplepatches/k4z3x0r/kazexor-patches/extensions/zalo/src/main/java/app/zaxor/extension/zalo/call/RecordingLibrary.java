/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.call;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.media.MediaPlayer;
import android.media.PlaybackParams;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.TimeZone;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.chat.ChatInfoRows;
import app.zaxor.extension.zalo.chat.ConversationMenuRegistry;
import app.zaxor.extension.zalo.chat.MessageMenuRegistry;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * In-app Call Recording Library browser, per-contact recording history viewer (accessible from
 * Zalo's conversation long-press menu and Chat Info), player, sharer, and confined deleter for
 * recordings saved in {@code Music/ZaloRecordings}, {@code Movies/ZaloRecordings}, app-private
 * legacy dirs (API 26-28), or a user-selected SAF folder.
 */
public final class RecordingLibrary {
    private static final String TAG = "RecordingLibrary";
    public static final int MENU_ITEM_ID = 0x5A584352; // "ZXCR"
    public static final int CHAT_INFO_ROW_ID = 0x4e8d;

    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern RECORDING_NAME_PATTERN = Pattern.compile(
        ".*_(in|out)_\\d{8}_\\d{6}(?:_\\d+)?\\.(m4a|ogg|mp4|wav)$", Pattern.CASE_INSENSITIVE);
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-recording-library");
        t.setDaemon(true);
        return t;
    });
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final int[] TIME_SLOTS = {
        CallRecordingIndex.SLOT_ALL,
        CallRecordingIndex.SLOT_MORNING,
        CallRecordingIndex.SLOT_NOON,
        CallRecordingIndex.SLOT_AFTERNOON,
        CallRecordingIndex.SLOT_EVENING,
        CallRecordingIndex.SLOT_NIGHT
    };

    private RecordingLibrary() { }

    public static final class Item {
        public final Uri uri;
        public final File file;
        public final String displayName;
        public final long dateAddedMs;
        public final long durationMs;
        public final long sizeBytes;
        public final boolean video;
        public final String convId;
        public final String peerName;
        public final int direction;
        public final boolean group;
        public final long callTimestampMs;
        public final String tag;
        public final String note;

        public Item(Uri uri, File file, String displayName, long dateAddedMs, long durationMs, long sizeBytes, boolean video) {
            this(uri, file, displayName, dateAddedMs, durationMs, sizeBytes, video, null, null, -1, false, 0L, "", "");
        }

        public Item(
                Uri uri,
                File file,
                String displayName,
                long dateAddedMs,
                long durationMs,
                long sizeBytes,
                boolean video,
                String convId,
                String peerName,
                int direction,
                boolean group,
                long callTimestampMs
        ) {
            this(uri, file, displayName, dateAddedMs, durationMs, sizeBytes, video,
                convId, peerName, direction, group, callTimestampMs, "", "");
        }

        public Item(
                Uri uri,
                File file,
                String displayName,
                long dateAddedMs,
                long durationMs,
                long sizeBytes,
                boolean video,
                String convId,
                String peerName,
                int direction,
                boolean group,
                long callTimestampMs,
                String tag,
                String note
        ) {
            this.uri = uri;
            this.file = file;
            this.displayName = displayName == null ? "" : displayName;
            this.dateAddedMs = dateAddedMs;
            this.durationMs = Math.max(0L, durationMs);
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.video = video;

            CallRecordingIndex.ParsedFilename parsed = CallRecordingIndex.parseFilename(this.displayName);
            this.convId = convId == null ? "" : convId.trim();
            if (peerName != null && !peerName.trim().isEmpty()) {
                this.peerName = peerName.trim();
            } else if (parsed != null && !parsed.peerDisplay.isEmpty() && !"call".equalsIgnoreCase(parsed.peerDisplay)) {
                this.peerName = parsed.peerDisplay;
            } else {
                this.peerName = "";
            }
            if (direction == CallRecordingIndex.DIRECTION_INCOMING
                    || direction == CallRecordingIndex.DIRECTION_OUTGOING
                    || direction == CallRecordingIndex.DIRECTION_UNKNOWN) {
                this.direction = direction;
            } else if (parsed != null) {
                this.direction = parsed.direction;
            } else {
                this.direction = CallRecordingIndex.DIRECTION_UNKNOWN;
            }
            this.group = group || (parsed != null && parsed.group);
            if (callTimestampMs > 0L) {
                this.callTimestampMs = callTimestampMs;
            } else if (parsed != null && parsed.timestampMs > 0L) {
                this.callTimestampMs = parsed.timestampMs;
            } else {
                this.callTimestampMs = dateAddedMs;
            }
            this.tag = CallRecordingIndex.normalizeTag(tag);
            String cleanNote = note == null ? "" : note.trim();
            this.note = cleanNote.length() > CallRecordingIndex.MAX_NOTE_LENGTH
                ? cleanNote.substring(0, CallRecordingIndex.MAX_NOTE_LENGTH) : cleanNote;
        }

        Item withMetadata(String newTag, String newNote) {
            return new Item(uri, file, displayName, dateAddedMs, durationMs, sizeBytes, video,
                convId, peerName, direction, group, callTimestampMs, newTag, newNote);
        }

        public long effectiveTimestampMs() {
            return callTimestampMs > 0L ? callTimestampMs : dateAddedMs;
        }

        public String uniqueKey() {
            if (uri != null) return uri.toString();
            if (file != null) return file.getAbsolutePath();
            return displayName + ":" + dateAddedMs + ":" + sizeBytes;
        }
    }

    /** True when call recording (in-call button or auto-record) is active in preferences. */
    public static boolean isCallRecordingEnabled(Context context) {
        if (context == null) return false;
        return ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING, false)
            || ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING_AUTO, false);
    }

    /** Called by {@code ConversationMenuRegistry} when {@code CallRecordingPatch} is applied. */
    public static void registerConversationMenu() {
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object row) {
                if (!isCallRecordingEnabled(context)) return;
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.CALL_RECORDING, context);
                    boolean dark = ZaloUi.isDarkMode(context, null);
                    String convTitle = ConversationMenuRegistry.extractConversationTitle(row, convId);
                    int cachedCount = CallRecordingIndex.countForConversationCached(context, convId, convTitle);
                    Drawable icon = ZaloUi.zdsIcon(context, "call", dark);
                    if (icon == null) icon = ZaloUi.zdsIcon(context, "mic", dark);
                    String baseLabel = vi ? "Cuộc gọi ghi âm" : "Call recordings";
                    String label = cachedCount > 0 ? (baseLabel + " (" + cachedCount + ")") : baseLabel;
                    items.add(ConversationMenuRegistry.createItem(menuView, MENU_ITEM_ID, icon, label));
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "append call recordings menu failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object row) {
                if (itemId != MENU_ITEM_ID) return false;
                String convTitle = ConversationMenuRegistry.extractConversationTitle(row, convId);
                showForConversation(context, convId, convTitle);
                return true;
            }
        });
    }

    /** Called by {@code ChatInfoRows} when {@code CallRecordingPatch} is applied. */
    public static void registerChatInfoRows() {
        registerMessageMenu();
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override public Patch patch() { return Patch.CALL_RECORDING; }
            @Override public int[] ids() { return new int[] { CHAT_INFO_ROW_ID }; }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
                if (!isCallRecordingEnabled(context)) return;
                boolean vi = ZaloEnv.isVietnamese(Patch.CALL_RECORDING, context);
                String name = chat.name();
                int count = CallRecordingIndex.countForConversationCached(context, chat.uid, name);
                String pkg = context.getPackageName();
                int icon = MessageMenuRegistry.resolveDrawableId(context, "zds_ic_call_line_24", "zds_ic_mic_line_24");
                int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
                String sub = count > 0
                    ? (vi ? (count + " bản ghi · Phân loại gọi đến / gọi đi & khung giờ")
                        : (count + " recordings · Filter incoming / outgoing & time slot"))
                    : (vi ? "Xem danh sách cuộc gọi đã ghi âm của liên hệ này"
                        : "Browse recorded calls for this conversation");
                rows.add(new ChatInfoRows.Row(CHAT_INFO_ROW_ID, icon, tint,
                    vi ? "Cuộc gọi ghi âm (Aurora)" : "Call recordings (Aurora)", sub, null));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                showForConversation(null, chat.uid, chat.name());
                return false;
            }
        });
    }

    private static volatile boolean messageMenuRegistered;

    /** Adds a "Play call recordings" entry to the message long-press menu when recordings exist for the chat. */
    public static void registerMessageMenu() {
        if (messageMenuRegistered) return;
        messageMenuRegistered = true;
        MessageMenuRegistry.register(new MessageMenuRegistry.Contributor() {
            private static final int PLAY_RECORDING_MENU_ID = 0x7a78_0201;

            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, Object message, Object chatSession) {
                Context ctx = context != null ? context : ZaloEnv.appContext(Patch.CALL_RECORDING);
                if (!isCallRecordingEnabled(ctx)) return;
                String convId = MessageMenuRegistry.extractSessionConvId(chatSession);
                if (convId == null || convId.isEmpty()) return;
                if (CallRecordingIndex.countForConversationCached(ctx, convId, null) <= 0) return;
                boolean vi = ZaloEnv.isVietnamese(Patch.CALL_RECORDING, ctx);
                int icon = MessageMenuRegistry.resolveDrawableId(ctx, "zds_ic_call_line_24", "zds_ic_mic_line_24");
                try {
                    Object item = MessageMenuRegistry.createItem(
                        menuView,
                        PLAY_RECORDING_MENU_ID,
                        vi ? "Nghe ghi âm cuộc gọi" : "Play call recordings",
                        icon
                    );
                    if (item != null) items.add(item);
                } catch (Throwable err) {
                    ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, "RecordingLibrary", "createItem failed", err);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, Object message, Object chatSession) {
                if (itemId != PLAY_RECORDING_MENU_ID) return false;
                String convId = MessageMenuRegistry.extractSessionConvId(chatSession);
                if (convId == null || convId.isEmpty()) return false;
                showForConversation(context, convId, null);
                return true;
            }
        });
    }

    /** Pure query matcher (Vietnamese diacritic-insensitive) for unit tests and search bar. */
    public static boolean matchesQuery(String displayName, String query) {
        if (query == null || query.trim().isEmpty()) return true;
        if (displayName == null || displayName.isEmpty()) return false;
        return normalize(displayName).contains(normalize(query));
    }

    public static String normalize(String raw) {
        if (raw == null) return "";
        return COMBINING_MARKS.matcher(Normalizer.normalize(raw, Normalizer.Form.NFD))
            .replaceAll("")
            .toLowerCase(Locale.ROOT)
            .replace('đ', 'd')
            .trim();
    }

    public static String formatDuration(long ms) {
        long totalSec = Math.max(0L, ms / 1000L);
        long min = totalSec / 60L;
        long sec = totalSec % 60L;
        return String.format(Locale.US, "%d:%02d", min, sec);
    }

    /**
     * Natural human-readable duration used in the chat-timeline bubbles (e.g.
     * {@code "0 phút 08 giây"} / {@code "1 phút 24 giây"} in Vietnamese or
     * {@code "0m 08s"} / {@code "1m 24s"} in English).
     */
    public static String formatNaturalDuration(long ms, boolean vietnamese) {
        long totalSec = Math.max(0L, ms / 1000L);
        long hours = totalSec / 3600L;
        long mins = (totalSec % 3600L) / 60L;
        long secs = totalSec % 60L;
        if (hours > 0L) {
            return vietnamese
                ? String.format(Locale.US, "%d giờ %02d phút %02d giây", hours, mins, secs)
                : String.format(Locale.US, "%dh %02dm %02ds", hours, mins, secs);
        }
        return vietnamese
            ? String.format(Locale.US, "%d phút %02d giây", mins, secs)
            : String.format(Locale.US, "%dm %02ds", mins, secs);
    }

    public static String formatSize(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    /** Opens the per-contact Call Recording History page for a conversation from messages list / Chat Info. */
    public static void showForConversation(Context context, String convId, String chatName) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean darkMode = ZaloUi.isDarkMode(activity,
            activity.getWindow() == null ? null : activity.getWindow().getDecorView());
        boolean vi = ZaloEnv.isVietnamese(Patch.CALL_RECORDING, activity);
        if (convId != null && !convId.isEmpty()
                && BiometricLock.locksChats(activity) && BiometricLock.isChatLocked(activity, convId)) {
            BiometricLock.guardSensitiveAction(activity,
                vi ? "Xác thực để xem cuộc gọi ghi âm của hội thoại đã khóa"
                    : "Authenticate to view call recordings for locked chat",
                () -> showInternal(activity, darkMode, vi, convId, chatName));
            return;
        }
        showInternal(activity, darkMode, vi, convId, chatName);
    }

    /** Opens the full-screen Call Recording Library dialog inside Zaxor Settings. */
    public static void show(Context context, boolean darkMode, boolean vietnamese) {
        showInternal(context, darkMode, vietnamese, null, null);
    }

    private static void showInternal(
            Context context,
            boolean darkMode,
            boolean vietnamese,
            String filterConvId,
            String filterTitle
    ) {
        if (context == null) return;
        Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        boolean perContact = (filterConvId != null && !filterConvId.trim().isEmpty())
            || (filterTitle != null && !filterTitle.trim().isEmpty());
        String displayPeer = (filterTitle != null && !filterTitle.trim().isEmpty())
            ? filterTitle.trim()
            : (filterConvId == null ? "" : filterConvId.trim());
        String pageTitle = perContact
            ? (vietnamese ? ("Cuộc gọi ghi âm · " + displayPeer) : ("Call recordings · " + displayPeer))
            : (vietnamese ? "Thư viện ghi âm" : "Recording library");

        final int canvasBg = darkMode ? 0xFF0B1018 : 0xFFE6EDF5;
        final int headerBg = darkMode ? 0xFF131A26 : 0xFFFAFCFF;
        final int panelBg = darkMode ? 0xFF111722 : 0xFFFFFFFF;
        final int dividerColor = darkMode ? 0xFF212B3C : 0xFFD9E2EE;
        final int accentBlue = darkMode ? 0xFF2563EB : 0xFF0068FF;

        final Dialog page;
        final View animatedRoot;
        final ScrollView timelineScroll;
        final LinearLayout filterPanel;
        final LinearLayout itemsBox;
        final TextView summaryView;
        final TextView filterToggleBtn;
        final LinearLayout activeFilterBar;
        final TextView activeFilterLabel;

        if (perContact) {
            page = new Dialog(context);
            page.requestWindowFeature(Window.FEATURE_NO_TITLE);

            LinearLayout sheet = new LinearLayout(context);
            sheet.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable sheetBg = new GradientDrawable();
            sheetBg.setCornerRadius(ZaloUi.px(context, 24));
            sheetBg.setColor(canvasBg);
            sheetBg.setStroke(ZaloUi.px(context, 1), darkMode ? 0xFF233044 : 0xFFD2DDEB);
            sheet.setBackground(sheetBg);
            sheet.setClipToOutline(true);
            animatedRoot = sheet;

            // Delicate top grab handle for authentic floating Zalo sheet feel
            LinearLayout handleRow = new LinearLayout(context);
            handleRow.setGravity(Gravity.CENTER);
            handleRow.setBackgroundColor(headerBg);
            handleRow.setPadding(0, ZaloUi.px(context, 8), 0, ZaloUi.px(context, 2));
            View handle = new View(context);
            GradientDrawable handleBg = new GradientDrawable();
            handleBg.setCornerRadius(ZaloUi.px(context, 2));
            handleBg.setColor(darkMode ? 0xFF334155 : 0xFFCBD5E1);
            handle.setBackground(handleBg);
            handleRow.addView(handle, new LinearLayout.LayoutParams(
                ZaloUi.px(context, 36), ZaloUi.px(context, 4)));
            sheet.addView(handleRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // Compact, uncluttered floating chat header
            LinearLayout header = new LinearLayout(context);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setBackgroundColor(headerBg);
            header.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 8),
                ZaloUi.px(context, 12), ZaloUi.px(context, 11));

            View headerAvatar = new View(context);
            headerAvatar.setBackground(CallBubbleDrawables.avatarSilhouette(darkMode));
            LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(
                ZaloUi.px(context, 36), ZaloUi.px(context, 36));
            avLp.setMarginEnd(ZaloUi.px(context, 10));
            header.addView(headerAvatar, avLp);

            LinearLayout titleCol = new LinearLayout(context);
            titleCol.setOrientation(LinearLayout.VERTICAL);
            TextView titleView = new TextView(context);
            titleView.setText(displayPeer);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            titleView.setTypeface(Typeface.DEFAULT_BOLD);
            titleView.setTextColor(darkMode ? 0xFFF1F5F9 : 0xFF0F172A);
            titleView.setSingleLine(true);
            titleView.setEllipsize(TextUtils.TruncateAt.END);
            titleCol.addView(titleView);

            summaryView = new TextView(context);
            summaryView.setText(vietnamese ? "Đang quét bản ghi cuộc gọi..." : "Scanning call recordings...");
            summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            summaryView.setTextColor(darkMode ? 0xFF94A3B8 : 0xFF64748B);
            summaryView.setSingleLine(true);
            summaryView.setEllipsize(TextUtils.TruncateAt.END);
            titleCol.addView(summaryView);
            header.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            filterToggleBtn = new TextView(context);
            filterToggleBtn.setTag("zaxor-rec-filter-toggle");
            filterToggleBtn.setText(vietnamese ? "Lọc" : "Filter");
            filterToggleBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            filterToggleBtn.setTypeface(Typeface.DEFAULT_BOLD);
            filterToggleBtn.setGravity(Gravity.CENTER);
            filterToggleBtn.setSingleLine(true);
            Drawable filterIcon = CallBubbleDrawables.actionGlyph(
                CallBubbleDrawables.GLYPH_FILTER, darkMode ? 0xFFCBD5E1 : 0xFF334155);
            int fiSize = ZaloUi.px(context, 13);
            filterIcon.setBounds(0, 0, fiSize, fiSize);
            filterToggleBtn.setCompoundDrawables(filterIcon, null, null, null);
            filterToggleBtn.setCompoundDrawablePadding(ZaloUi.px(context, 5));
            filterToggleBtn.setPadding(ZaloUi.px(context, 11), ZaloUi.px(context, 6),
                ZaloUi.px(context, 11), ZaloUi.px(context, 6));
            LinearLayout.LayoutParams ftLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ftLp.setMarginStart(ZaloUi.px(context, 6));
            ftLp.setMarginEnd(ZaloUi.px(context, 6));
            header.addView(filterToggleBtn, ftLp);

            ImageView closeBtn = new ImageView(context);
            closeBtn.setTag("zaxor-rec-close");
            closeBtn.setImageDrawable(CallBubbleDrawables.actionGlyph(
                CallBubbleDrawables.GLYPH_CLOSE, darkMode ? 0xFFCBD5E1 : 0xFF475569));
            closeBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            int closePad = ZaloUi.px(context, 7);
            closeBtn.setPadding(closePad, closePad, closePad, closePad);
            closeBtn.setContentDescription(vietnamese ? "Đóng" : "Close");
            GradientDrawable closeBg = new GradientDrawable();
            closeBg.setShape(GradientDrawable.OVAL);
            closeBg.setColor(darkMode ? 0xFF232C3C : 0xFFE8EEF6);
            closeBtn.setBackground(makeRipple(closeBg, darkMode ? 0x33FFFFFF : 0x22000000));
            closeBtn.setOnClickListener(v -> page.dismiss());
            header.addView(closeBtn, new LinearLayout.LayoutParams(
                ZaloUi.px(context, 32), ZaloUi.px(context, 32)));
            sheet.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            View hdrDiv = new View(context);
            hdrDiv.setBackgroundColor(dividerColor);
            sheet.addView(hdrDiv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, ZaloUi.px(context, 0.75f))));

            // Collapsible filter drawer (hidden by default so initial screen is pure & uncluttered)
            filterPanel = new LinearLayout(context);
            filterPanel.setTag("zaxor-rec-filter-panel");
            filterPanel.setOrientation(LinearLayout.VERTICAL);
            filterPanel.setBackgroundColor(panelBg);
            filterPanel.setPadding(0, ZaloUi.px(context, 8), 0, ZaloUi.px(context, 4));
            filterPanel.setVisibility(View.GONE);
            sheet.addView(filterPanel, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // Compact active-filter banner (shown only when a filter is active while drawer is closed)
            activeFilterBar = new LinearLayout(context);
            activeFilterBar.setOrientation(LinearLayout.HORIZONTAL);
            activeFilterBar.setGravity(Gravity.CENTER_VERTICAL);
            activeFilterBar.setBackgroundColor(darkMode ? 0xFF14243D : 0xFFEAF2FF);
            activeFilterBar.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 6),
                ZaloUi.px(context, 12), ZaloUi.px(context, 6));
            activeFilterBar.setVisibility(View.GONE);
            activeFilterLabel = new TextView(context);
            activeFilterLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            activeFilterLabel.setTextColor(darkMode ? 0xFF93C5FD : 0xFF0052CC);
            activeFilterLabel.setSingleLine(true);
            activeFilterLabel.setEllipsize(TextUtils.TruncateAt.END);
            activeFilterBar.addView(activeFilterLabel, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            sheet.addView(activeFilterBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // Scrollable Zalo chat-timeline canvas
            timelineScroll = new ScrollView(context);
            timelineScroll.setTag("zaxor-rec-timeline-scroll");
            timelineScroll.setBackgroundColor(canvasBg);
            timelineScroll.setFillViewport(false);
            timelineScroll.setClipToPadding(false);
            timelineScroll.setVerticalScrollBarEnabled(true);
            timelineScroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);

            itemsBox = new LinearLayout(context);
            itemsBox.setTag("zaxor-rec-items");
            itemsBox.setOrientation(LinearLayout.VERTICAL);
            itemsBox.setPadding(0, ZaloUi.px(context, 6), 0, ZaloUi.px(context, 18));
            timelineScroll.addView(itemsBox, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            sheet.addView(timelineScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            page.setContentView(sheet);
            Window win = page.getWindow();
            if (win != null) {
                win.setBackgroundDrawable(new ColorDrawable(0x00000000));
                win.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                win.setDimAmount(darkMode ? 0.62f : 0.40f);
                win.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                        && app.zaxor.extension.zalo.navigation.LiquidGlassNav.isEnabled(context)) {
                    try {
                        win.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                        WindowManager.LayoutParams lp = win.getAttributes();
                        if (lp != null) {
                            lp.setBlurBehindRadius(ZaloUi.px(context, 18));
                            win.setAttributes(lp);
                        }
                    } catch (RuntimeException | LinkageError ignored) { }
                }
            }
        } else {
            page = ZaloUi.page(context, pageTitle, darkMode);
            animatedRoot = null;
            LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");
            if (list == null) return;
            list.setPadding(0, ZaloUi.px(context, 6), 0, ZaloUi.px(context, 24));
            if (list.getParent() instanceof ScrollView) {
                timelineScroll = (ScrollView) list.getParent();
                timelineScroll.setBackgroundColor(canvasBg);
            } else {
                timelineScroll = null;
            }

            summaryView = new TextView(context);
            summaryView.setText(vietnamese ? "Đang quét bản ghi cuộc gọi..." : "Scanning call recordings...");
            summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            summaryView.setTypeface(Typeface.DEFAULT_BOLD);
            summaryView.setTextColor(darkMode ? 0xFFE2E8F0 : 0xFF1E293B);
            GradientDrawable summaryBg = new GradientDrawable();
            summaryBg.setCornerRadius(ZaloUi.px(context, 12));
            summaryBg.setColor(panelBg);
            summaryBg.setStroke(ZaloUi.px(context, 1), dividerColor);
            summaryView.setBackground(summaryBg);
            summaryView.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 9),
                ZaloUi.px(context, 14), ZaloUi.px(context, 9));
            LinearLayout.LayoutParams summaryLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            summaryLp.setMargins(ZaloUi.px(context, 12), ZaloUi.px(context, 4),
                ZaloUi.px(context, 12), ZaloUi.px(context, 6));
            list.addView(summaryView, summaryLp);

            filterToggleBtn = null;
            activeFilterBar = null;
            activeFilterLabel = null;

            filterPanel = new LinearLayout(context);
            filterPanel.setTag("zaxor-rec-filter-panel");
            filterPanel.setOrientation(LinearLayout.VERTICAL);
            list.addView(filterPanel, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            itemsBox = new LinearLayout(context);
            itemsBox.setTag("zaxor-rec-items");
            itemsBox.setOrientation(LinearLayout.VERTICAL);
            itemsBox.setPadding(0, ZaloUi.px(context, 4), 0, ZaloUi.px(context, 12));
            list.addView(itemsBox, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        // Direction filter strip: All / Incoming / Outgoing
        HorizontalScrollView dirScroll = new HorizontalScrollView(context);
        dirScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout dirRow = new LinearLayout(context);
        dirRow.setOrientation(LinearLayout.HORIZONTAL);
        dirRow.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 2),
            ZaloUi.px(context, 12), ZaloUi.px(context, 4));
        dirScroll.addView(dirRow);
        filterPanel.addView(dirScroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Time-slot filter strip: All times / Morning / Noon / Afternoon / Evening / Night
        HorizontalScrollView slotScroll = new HorizontalScrollView(context);
        slotScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout slotRow = new LinearLayout(context);
        slotRow.setOrientation(LinearLayout.HORIZONTAL);
        slotRow.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 2),
            ZaloUi.px(context, 12), ZaloUi.px(context, 4));
        slotScroll.addView(slotRow);
        filterPanel.addView(slotScroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Tag filter strip: All tags / Important / Work / Client / Family / Callback
        HorizontalScrollView tagScroll = new HorizontalScrollView(context);
        tagScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout tagRow = new LinearLayout(context);
        tagRow.setOrientation(LinearLayout.HORIZONTAL);
        tagRow.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 2),
            ZaloUi.px(context, 12), ZaloUi.px(context, 4));
        tagScroll.addView(tagRow);
        filterPanel.addView(tagScroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Search input
        EditText search = new EditText(context);
        search.setHint(perContact
            ? (vietnamese ? "Tìm theo ghi chú, nhãn, ngày giờ hoặc tệp..." : "Search by note, tag, date, or filename...")
            : (vietnamese ? "Tìm theo tên người gọi, ghi chú hoặc tệp..." : "Search by caller, note, or filename..."));
        search.setSingleLine(true);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        search.setTextColor(darkMode ? 0xFFF1F5F9 : 0xFF0F172A);
        search.setHintTextColor(darkMode ? 0xFF8C97A8 : 0xFF64748B);
        GradientDrawable searchBg = new GradientDrawable();
        searchBg.setCornerRadius(ZaloUi.px(context, 12));
        searchBg.setColor(darkMode ? 0xFF1E2532 : 0xFFF1F5F9);
        search.setBackground(searchBg);
        search.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 8),
            ZaloUi.px(context, 12), ZaloUi.px(context, 8));
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchLp.setMargins(ZaloUi.px(context, 12), ZaloUi.px(context, 4),
            ZaloUi.px(context, 12), ZaloUi.px(context, 8));
        filterPanel.addView(search, searchLp);

        if (perContact) {
            View fpDiv = new View(context);
            fpDiv.setBackgroundColor(dividerColor);
            filterPanel.addView(fpDiv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, ZaloUi.px(context, 0.75f))));
        }

        final PlaybackController player = new PlaybackController(appCtx, page, darkMode, vietnamese);
        page.setOnDismissListener(d -> player.stopAll());

        final List<Item> allItems = new ArrayList<>();

        // 1-tap Call Recording Notes & Log CSV Exporter button
        TextView exportCsvBtn = new TextView(context);
        exportCsvBtn.setTag("zaxor-rec-export-csv");
        exportCsvBtn.setText(vietnamese ? "Xuất nhật ký & ghi chú (.csv)" : "Export call log & notes (.csv)");
        exportCsvBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        exportCsvBtn.setTypeface(Typeface.DEFAULT_BOLD);
        exportCsvBtn.setGravity(Gravity.CENTER);
        exportCsvBtn.setTextColor(darkMode ? 0xFF93C5FD : 0xFF0052CC);
        GradientDrawable exportBg = new GradientDrawable();
        exportBg.setCornerRadius(ZaloUi.px(context, 10));
        exportBg.setColor(darkMode ? 0xFF17253B : 0xFFEAF2FF);
        exportBg.setStroke(Math.max(1, ZaloUi.px(context, 1)), darkMode ? 0xFF2B4366 : 0xFFBFDBFE);
        exportCsvBtn.setBackground(makeRipple(exportBg, darkMode ? 0x33FFFFFF : 0x22000000));
        exportCsvBtn.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 8),
            ZaloUi.px(context, 12), ZaloUi.px(context, 8));
        LinearLayout.LayoutParams exportLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        exportLp.setMargins(ZaloUi.px(context, 12), 0, ZaloUi.px(context, 12), ZaloUi.px(context, 8));
        exportCsvBtn.setOnClickListener(v -> exportNotesCsvAsync(appCtx, new ArrayList<>(allItems),
            perContact ? displayPeer : "All", vietnamese));
        filterPanel.addView(exportCsvBtn, exportLp);
        final int[] selectedDir = { CallRecordingIndex.DIRECTION_ALL };
        final int[] selectedSlot = { CallRecordingIndex.SLOT_ALL };
        final String[] selectedTag = { CallRecordingIndex.TAG_ALL };
        final boolean[] loaded = { false };
        final boolean[] filterDrawerOpen = { !perContact };
        final boolean[] initialScrollDone = { false };

        final SimpleDateFormat dayKeyFmt = new SimpleDateFormat("yyyyMMdd", Locale.US);
        final SimpleDateFormat dayHeaderFmt = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
        final SimpleDateFormat timeFullFmt = new SimpleDateFormat("HH:mm:ss", Locale.US);
        final SimpleDateFormat timeShortFmt = new SimpleDateFormat("HH:mm", Locale.US);

        final TextView[] dirChips = new TextView[3];
        final int[] dirValues = {
            CallRecordingIndex.DIRECTION_ALL,
            CallRecordingIndex.DIRECTION_INCOMING,
            CallRecordingIndex.DIRECTION_OUTGOING
        };
        final TextView[] slotChips = new TextView[TIME_SLOTS.length];
        final String[] tagValues = {
            CallRecordingIndex.TAG_ALL,
            CallRecordingIndex.TAG_IMPORTANT,
            CallRecordingIndex.TAG_WORK,
            CallRecordingIndex.TAG_CLIENT,
            CallRecordingIndex.TAG_FAMILY,
            CallRecordingIndex.TAG_CALLBACK
        };
        final TextView[] tagChips = new TextView[tagValues.length];

        final Runnable[] renderRef = new Runnable[1];

        final Runnable styleFilterToggle = () -> {
            if (filterToggleBtn == null) return;
            String q = search.getText() == null ? "" : search.getText().toString().trim();
            boolean hasActiveFilter = selectedDir[0] != CallRecordingIndex.DIRECTION_ALL
                || selectedSlot[0] != CallRecordingIndex.SLOT_ALL
                || !CallRecordingIndex.TAG_ALL.equals(selectedTag[0])
                || !q.isEmpty();
            boolean lit = filterDrawerOpen[0] || hasActiveFilter;
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(ZaloUi.px(context, 15));
            if (lit) {
                bg.setColor(accentBlue);
                filterToggleBtn.setTextColor(0xFFFFFFFF);
            } else {
                bg.setColor(darkMode ? 0xFF232C3C : 0xFFE8EEF6);
                filterToggleBtn.setTextColor(darkMode ? 0xFFE2E8F0 : 0xFF334155);
            }
            Drawable ic = CallBubbleDrawables.actionGlyph(
                CallBubbleDrawables.GLYPH_FILTER, lit ? 0xFFFFFFFF : (darkMode ? 0xFFCBD5E1 : 0xFF334155));
            int fiSize = ZaloUi.px(context, 13);
            ic.setBounds(0, 0, fiSize, fiSize);
            filterToggleBtn.setCompoundDrawables(ic, null, null, null);
            filterToggleBtn.setBackground(makeRipple(bg, lit ? 0x33FFFFFF : 0x22000000));

            if (activeFilterBar != null && activeFilterLabel != null) {
                if (hasActiveFilter && !filterDrawerOpen[0]) {
                    activeFilterBar.setVisibility(View.VISIBLE);
                    List<String> parts = new ArrayList<>();
                    if (selectedDir[0] == CallRecordingIndex.DIRECTION_INCOMING) {
                        parts.add(vietnamese ? "Cuộc gọi đến" : "Incoming");
                    } else if (selectedDir[0] == CallRecordingIndex.DIRECTION_OUTGOING) {
                        parts.add(vietnamese ? "Cuộc gọi đi" : "Outgoing");
                    }
                    if (selectedSlot[0] != CallRecordingIndex.SLOT_ALL) {
                        parts.add(CallRecordingIndex.timeSlotLabel(selectedSlot[0], vietnamese, false));
                    }
                    if (!CallRecordingIndex.TAG_ALL.equals(selectedTag[0])) {
                        parts.add(CallRecordingIndex.tagLabel(selectedTag[0], vietnamese));
                    }
                    if (!q.isEmpty()) {
                        parts.add("\"" + q + "\"");
                    }
                    activeFilterLabel.setText((vietnamese ? "Đang lọc: " : "Filtered: ")
                        + TextUtils.join(" · ", parts));
                } else {
                    activeFilterBar.setVisibility(View.GONE);
                }
            }
        };

        if (activeFilterBar != null) {
            TextView clearBtn = new TextView(context);
            clearBtn.setText(vietnamese ? "Bỏ lọc" : "Clear");
            clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            clearBtn.setTypeface(Typeface.DEFAULT_BOLD);
            clearBtn.setTextColor(accentBlue);
            clearBtn.setPadding(ZaloUi.px(context, 8), ZaloUi.px(context, 2),
                ZaloUi.px(context, 4), ZaloUi.px(context, 2));
            clearBtn.setOnClickListener(v -> {
                selectedDir[0] = CallRecordingIndex.DIRECTION_ALL;
                selectedSlot[0] = CallRecordingIndex.SLOT_ALL;
                selectedTag[0] = CallRecordingIndex.TAG_ALL;
                search.setText("");
                if (renderRef[0] != null) renderRef[0].run();
            });
            activeFilterBar.addView(clearBtn);
        }

        if (filterToggleBtn != null) {
            filterToggleBtn.setOnClickListener(v -> {
                filterDrawerOpen[0] = !filterDrawerOpen[0];
                filterPanel.setVisibility(filterDrawerOpen[0] ? View.VISIBLE : View.GONE);
                styleFilterToggle.run();
            });
        }

        for (int i = 0; i < dirValues.length; i++) {
            final int dirVal = dirValues[i];
            TextView chip = makeFilterChip(context, "", false, darkMode, dirVal);
            chip.setOnClickListener(v -> {
                if (selectedDir[0] != dirVal) {
                    selectedDir[0] = dirVal;
                    if (renderRef[0] != null) renderRef[0].run();
                }
            });
            dirChips[i] = chip;
            dirRow.addView(chip);
        }

        for (int i = 0; i < TIME_SLOTS.length; i++) {
            final int slotVal = TIME_SLOTS[i];
            TextView chip = makeFilterChip(context,
                CallRecordingIndex.timeSlotLabel(slotVal, vietnamese, true),
                slotVal == CallRecordingIndex.SLOT_ALL, darkMode, CallRecordingIndex.DIRECTION_ALL);
            chip.setOnClickListener(v -> {
                if (selectedSlot[0] != slotVal) {
                    selectedSlot[0] = slotVal;
                    if (renderRef[0] != null) renderRef[0].run();
                }
            });
            slotChips[i] = chip;
            slotRow.addView(chip);
        }

        for (int i = 0; i < tagValues.length; i++) {
            final String tagVal = tagValues[i];
            TextView chip = makeFilterChip(context,
                CallRecordingIndex.tagLabel(tagVal, vietnamese),
                CallRecordingIndex.TAG_ALL.equals(tagVal), darkMode, CallRecordingIndex.DIRECTION_ALL);
            chip.setOnClickListener(v -> {
                if (!tagVal.equals(selectedTag[0])) {
                    selectedTag[0] = tagVal;
                    if (renderRef[0] != null) renderRef[0].run();
                }
            });
            tagChips[i] = chip;
            tagRow.addView(chip);
        }

        renderRef[0] = new Runnable() {
            @Override
            public void run() {
                if (!page.isShowing()) return;
                player.clearBoundHolders();
                int totalIn = 0;
                int totalOut = 0;
                for (Item it : allItems) {
                    if (it.direction == CallRecordingIndex.DIRECTION_INCOMING) totalIn++;
                    else if (it.direction == CallRecordingIndex.DIRECTION_OUTGOING) totalOut++;
                }

                // Update direction chips with live counts
                dirChips[0].setText((vietnamese ? "Tất cả" : "All") + " (" + allItems.size() + ")");
                dirChips[1].setText((vietnamese ? "↙ Cuộc gọi đến" : "↙ Incoming") + " (" + totalIn + ")");
                dirChips[2].setText((vietnamese ? "↗ Cuộc gọi đi" : "↗ Outgoing") + " (" + totalOut + ")");
                for (int i = 0; i < dirValues.length; i++) {
                    styleFilterChip(context, dirChips[i], selectedDir[0] == dirValues[i], darkMode, dirValues[i]);
                }
                for (int i = 0; i < TIME_SLOTS.length; i++) {
                    styleFilterChip(context, slotChips[i], selectedSlot[0] == TIME_SLOTS[i], darkMode,
                        CallRecordingIndex.DIRECTION_ALL);
                }
                for (int i = 0; i < tagValues.length; i++) {
                    styleFilterChip(context, tagChips[i], tagValues[i].equals(selectedTag[0]), darkMode,
                        CallRecordingIndex.DIRECTION_ALL);
                }
                styleFilterToggle.run();

                itemsBox.removeAllViews();
                if (!loaded[0]) return;

                String q = search.getText() == null ? "" : search.getText().toString();
                List<Item> filtered = new ArrayList<>();
                for (Item item : allItems) {
                    if (CallRecordingIndex.matchesFilters(
                            item.direction, item.effectiveTimestampMs(), item.displayName, item.peerName,
                            item.tag, item.note, selectedDir[0], selectedSlot[0], selectedTag[0], q, null)) {
                        filtered.add(item);
                    }
                }

                if (allItems.isEmpty()) {
                    summaryView.setText(perContact
                        ? (vietnamese
                            ? "Chưa có cuộc gọi ghi âm"
                            : "No recorded calls yet")
                        : (vietnamese
                            ? "Chưa có bản ghi cuộc gọi nào trong bộ nhớ"
                            : "No saved call recordings found"));
                    itemsBox.addView(buildEmptyCard(context, page, perContact, displayPeer, darkMode, vietnamese));
                    return;
                }

                summaryView.setText(vietnamese
                    ? (allItems.size() + " cuộc · ↙ " + totalIn + " đến · ↗ " + totalOut + " đi"
                        + (filtered.size() != allItems.size() ? (" (lọc: " + filtered.size() + ")") : ""))
                    : (allItems.size() + " calls · ↙ " + totalIn + " in · ↗ " + totalOut + " out"
                        + (filtered.size() != allItems.size() ? (" (showing: " + filtered.size() + ")") : "")));

                if (filtered.isEmpty()) {
                    TextView noMatch = new TextView(context);
                    noMatch.setText(vietnamese
                        ? "Không có bản ghi nào khớp bộ lọc đang chọn."
                        : "No recordings match the selected filters.");
                    noMatch.setTextColor(darkMode ? 0xFF94A3B8 : 0xFF64748B);
                    noMatch.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                    noMatch.setGravity(Gravity.CENTER);
                    noMatch.setPadding(ZaloUi.px(context, 24), ZaloUi.px(context, 36),
                        ZaloUi.px(context, 24), ZaloUi.px(context, 36));
                    itemsBox.addView(noMatch, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                    return;
                }

                // Chat-timeline mode sorts oldest -> newest so newest sits at bottom & user scrolls UP like Zalo chat.
                if (perContact) {
                    Collections.sort(filtered, (a, b) -> Long.compare(a.effectiveTimestampMs(), b.effectiveTimestampMs()));
                } else {
                    Collections.sort(filtered, (a, b) -> Long.compare(b.effectiveTimestampMs(), a.effectiveTimestampMs()));
                }

                Calendar nowCal = Calendar.getInstance();
                String todayKey = dayKeyFmt.format(nowCal.getTime());
                nowCal.add(Calendar.DAY_OF_YEAR, -1);
                String yesterdayKey = dayKeyFmt.format(nowCal.getTime());
                String lastDayKey = null;

                for (Item item : filtered) {
                    long ts = item.effectiveTimestampMs();
                    Date date = new Date(ts);
                    String dayKey = dayKeyFmt.format(date);
                    if (!dayKey.equals(lastDayKey)) {
                        lastDayKey = dayKey;
                        String dayLabel;
                        if (dayKey.equals(todayKey)) {
                            dayLabel = vietnamese ? "Hôm nay" : "Today";
                        } else if (dayKey.equals(yesterdayKey)) {
                            dayLabel = vietnamese ? "Hôm qua" : "Yesterday";
                        } else {
                            dayLabel = dayHeaderFmt.format(date);
                        }
                        itemsBox.addView(buildDatePill(context, dayLabel, darkMode));
                    }
                    itemsBox.addView(buildChatBubbleRow(
                        context, appCtx, page, item, perContact, displayPeer,
                        dayHeaderFmt, timeFullFmt, timeShortFmt, darkMode, vietnamese, player,
                        updated -> {
                            int idx = allItems.indexOf(item);
                            if (idx >= 0) allItems.set(idx, updated);
                            this.run();
                        },
                        () -> {
                            allItems.remove(item);
                            this.run();
                        }));
                }

                // Subtle single-line footer hint below timeline (keeps every bubble 100% pure)
                TextView hintView = new TextView(context);
                hintView.setTag("zaxor-rec-timeline-hint");
                hintView.setText(vietnamese
                    ? "Chạm bong bóng để xem chi tiết, tốc độ & ghi chú · Kéo sóng âm để tua"
                    : "Tap a bubble for details, speed & notes · Drag waveform to seek");
                hintView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                hintView.setTextColor(darkMode ? 0xFF64748B : 0xFF7B889B);
                hintView.setGravity(Gravity.CENTER);
                hintView.setPadding(ZaloUi.px(context, 18), ZaloUi.px(context, 10),
                    ZaloUi.px(context, 18), ZaloUi.px(context, 4));
                itemsBox.addView(hintView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                player.reattachTickerIfActive();
                if (perContact && timelineScroll != null && !initialScrollDone[0]) {
                    initialScrollDone[0] = true;
                    timelineScroll.post(() -> timelineScroll.fullScroll(View.FOCUS_DOWN));
                }
            }
        };

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) { renderRef[0].run(); }
        });

        styleFilterToggle.run();
        page.show();
        Window win = page.getWindow();
        if (win != null) {
            if (perContact) {
                DisplayMetrics dm = context.getResources().getDisplayMetrics();
                int sheetW = Math.min(dm.widthPixels - ZaloUi.px(context, 20), ZaloUi.px(context, 460));
                int sheetH = Math.max(ZaloUi.px(context, 360), Math.round(dm.heightPixels * 0.84f));
                win.setLayout(sheetW, sheetH);
            } else {
                win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            }
        }
        if (animatedRoot != null) {
            animatedRoot.setAlpha(0f);
            animatedRoot.setTranslationY(ZaloUi.px(context, 22));
            animatedRoot.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(220L)
                .setInterpolator(new DecelerateInterpolator(1.6f))
                .start();
        }
        renderRef[0].run();
        IO.execute(() -> {
            List<Item> scanned = scanEnrichedRecordings(appCtx, filterConvId, filterTitle);
            MAIN.post(() -> {
                if (!page.isShowing()) return;
                allItems.clear();
                allItems.addAll(scanned);
                loaded[0] = true;
                renderRef[0].run();
            });
        });
    }

    private static View buildDatePill(Context context, String label, boolean darkMode) {
        LinearLayout wrap = new LinearLayout(context);
        wrap.setOrientation(LinearLayout.HORIZONTAL);
        wrap.setGravity(Gravity.CENTER_HORIZONTAL);
        wrap.setPadding(0, ZaloUi.px(context, 10), 0, ZaloUi.px(context, 8));

        TextView pill = new TextView(context);
        pill.setTag("zaxor-rec-date-pill");
        pill.setText(label);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setTextColor(0xFFFFFFFF);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(context, 15));
        bg.setColor(darkMode ? 0xFF2B3545 : 0xFFADB5C0);
        pill.setBackground(bg);
        pill.setPadding(ZaloUi.px(context, 16), ZaloUi.px(context, 5),
            ZaloUi.px(context, 16), ZaloUi.px(context, 5));
        wrap.addView(pill, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return wrap;
    }

    private static Drawable makeRipple(Drawable content, int rippleColor) {
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, content);
    }

    private static View buildEmptyCard(
            Context context,
            Dialog page,
            boolean perContact,
            String displayPeer,
            boolean darkMode,
            boolean vietnamese
    ) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(context, 18));
        bg.setColor(darkMode ? 0xFF1B2330 : 0xFFFFFFFF);
        bg.setStroke(ZaloUi.px(context, 1), darkMode ? 0xFF2A3548 : 0xFFE1E7F0);
        box.setBackground(bg);
        int pad = ZaloUi.px(context, 18);
        box.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(ZaloUi.px(context, 16), ZaloUi.px(context, 18), ZaloUi.px(context, 16), ZaloUi.px(context, 12));
        box.setLayoutParams(lp);

        TextView msg = new TextView(context);
        msg.setText(perContact
            ? (vietnamese
                ? ("Chưa có bản ghi cuộc gọi nào với " + displayPeer
                    + ".\n\nKhi bạn bấm ghi âm trong cuộc gọi (hoặc bật Tự động ghi âm ở Zalo Aurora), các cuộc gọi đến & gọi đi sẽ tự hiển thị theo dạng khung chat ngay tại đây.")
                : ("No recorded calls yet with " + displayPeer
                    + ".\n\nTap Record during a call (or enable Auto-record in Zalo Aurora Settings) to browse incoming & outgoing calls as a chat timeline here."))
            : (vietnamese
                ? "Chưa có bản ghi nào trong Music/ZaloRecordings hoặc Movies/ZaloRecordings."
                : "No recordings found in Music/ZaloRecordings or Movies/ZaloRecordings."));
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        msg.setLineSpacing(0f, 1.28f);
        msg.setTextColor(darkMode ? 0xFF94A3B8 : 0xFF475569);
        box.addView(msg);

        if (perContact) {
            TextView openAll = pillButton(context,
                vietnamese ? "Xem toàn bộ thư viện ghi âm" : "Open full recording library",
                0xFF0068FF, 0xFFFFFFFF);
            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            btnLp.topMargin = ZaloUi.px(context, 14);
            openAll.setLayoutParams(btnLp);
            openAll.setOnClickListener(v -> {
                page.dismiss();
                show(context, darkMode, vietnamese);
            });
            box.addView(openAll);
        }
        return box;
    }

    private static TextView makeFilterChip(Context context, String text, boolean active, boolean darkMode, int dirHint) {
        TextView chip = new TextView(context);
        chip.setText(text);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        chip.setSingleLine(true);
        chip.setPadding(ZaloUi.px(context, 11), ZaloUi.px(context, 5.5f),
            ZaloUi.px(context, 11), ZaloUi.px(context, 5.5f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(ZaloUi.px(context, 7));
        chip.setLayoutParams(lp);
        styleFilterChip(context, chip, active, darkMode, dirHint);
        return chip;
    }

    private static void styleFilterChip(Context context, TextView chip, boolean active, boolean darkMode, int dirHint) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(context, 16));
        int accent = dirHint == CallRecordingIndex.DIRECTION_INCOMING
            ? (darkMode ? 0xFF15803D : 0xFF16A34A)
            : (darkMode ? 0xFF2563EB : 0xFF0068FF);
        if (active) {
            bg.setColor(accent);
            chip.setTextColor(0xFFFFFFFF);
        } else {
            bg.setColor(darkMode ? 0xFF1E2532 : 0xFFF1F5F9);
            bg.setStroke(ZaloUi.px(context, 1), darkMode ? 0xFF303B4F : 0xFFDCE3EE);
            chip.setTextColor(darkMode ? 0xFFE2E8F0 : 0xFF1E293B);
        }
        chip.setBackground(bg);
    }

    private interface ItemConsumer {
        void accept(Item updated);
    }

    /** Per-bubble view binding allowing flicker-free live waveform, Play/Pause & contextual tray updates. */
    private static final class BubbleHolder {
        final String key;
        final Item item;
        final String idleSubtitle;
        final String clockLabel;
        final TextView subtitleView;
        final CallWaveformView waveform;
        final ImageView playButton;
        final TextView speedChip;
        final View contextualTray;
        final boolean darkMode;
        final boolean vietnamese;
        int cachedDurationMs;
        boolean manuallyExpanded;

        BubbleHolder(
                Item item,
                String idleSubtitle,
                String clockLabel,
                TextView subtitleView,
                CallWaveformView waveform,
                ImageView playButton,
                TextView speedChip,
                View contextualTray,
                boolean darkMode,
                boolean vietnamese
        ) {
            this.key = item.uniqueKey();
            this.item = item;
            this.idleSubtitle = idleSubtitle;
            this.clockLabel = clockLabel;
            this.subtitleView = subtitleView;
            this.waveform = waveform;
            this.playButton = playButton;
            this.speedChip = speedChip;
            this.contextualTray = contextualTray;
            this.darkMode = darkMode;
            this.vietnamese = vietnamese;
            this.cachedDurationMs = (int) Math.max(0L, item.durationMs);
        }

        void setTrayVisible(boolean visible) {
            if (contextualTray == null) return;
            int target = visible ? View.VISIBLE : View.GONE;
            if (contextualTray.getVisibility() == target) return;
            if (visible) {
                contextualTray.setVisibility(View.VISIBLE);
                contextualTray.setAlpha(0f);
                contextualTray.animate().alpha(1f).setDuration(150L).start();
            } else {
                contextualTray.animate().cancel();
                contextualTray.setAlpha(1f);
                contextualTray.setVisibility(View.GONE);
            }
        }

        void applyState(boolean active, boolean playing, int positionMs, int durationMs, int speedPct) {
            Drawable circle = CallBubbleDrawables.playPauseCircle(active && playing, darkMode, 0xFFFFFFFF);
            playButton.setImageDrawable(circle);
            playButton.setContentDescription(active && playing
                ? (vietnamese ? "Tạm dừng" : "Pause")
                : (vietnamese ? "Phát" : "Play"));

            if (active && !item.video) {
                int dur = durationMs > 0 ? durationMs : Math.max(cachedDurationMs, 1000);
                cachedDurationMs = dur;
                int clampedPos = Math.max(0, Math.min(positionMs, dur));
                float frac = dur > 0 ? ((float) clampedPos / (float) dur) : 0f;
                if (!waveform.isDragging()) {
                    waveform.setProgress(frac);
                }
                subtitleView.setText(formatDuration(clampedPos) + " / " + formatDuration(dur) + " · " + clockLabel);
                subtitleView.setTextColor(darkMode ? 0xFF60A5FA : 0xFF0052CC);
                if (speedChip != null) {
                    speedChip.setText(CallRecordingIndex.formatSpeedPct(speedPct));
                    styleSpeedChip(speedChip, true, darkMode);
                }
                setTrayVisible(true);
            } else {
                if (!waveform.isDragging()) {
                    waveform.setProgress(0f);
                }
                subtitleView.setText(idleSubtitle);
                subtitleView.setTextColor(darkMode ? 0xFF94A3B8 : 0xFF64748B);
                if (speedChip != null) {
                    speedChip.setText(CallRecordingIndex.formatSpeedPct(speedPct));
                    styleSpeedChip(speedChip, speedPct != 100, darkMode);
                }
                setTrayVisible(manuallyExpanded);
            }
        }

        void showPreviewScrub(float progress) {
            int dur = cachedDurationMs > 0 ? cachedDurationMs : (int) Math.max(1000L, item.durationMs);
            int pos = Math.round(progress * dur);
            subtitleView.setText(formatDuration(pos) + " / " + formatDuration(dur) + " · " + clockLabel);
            subtitleView.setTextColor(darkMode ? 0xFF60A5FA : 0xFF0052CC);
        }
    }

    /** Single-player controller shared across all chat bubbles with smooth 90ms waveform ticks. */
    private static final class PlaybackController {
        private final Context appCtx;
        private final Dialog page;
        private final boolean darkMode;
        private final boolean vietnamese;
        private final Map<String, BubbleHolder> holders = new LinkedHashMap<>();

        private MediaPlayer player;
        private String activeKey;
        private boolean prepared;
        private boolean paused;
        private int token;
        private int speedPct;
        private float pendingSeekFraction = -1f;
        private Runnable ticker;

        PlaybackController(Context appCtx, Dialog page, boolean darkMode, boolean vietnamese) {
            this.appCtx = appCtx;
            this.page = page;
            this.darkMode = darkMode;
            this.vietnamese = vietnamese;
            this.speedPct = CallRecordingIndex.sanitizePlaybackSpeedPct(
                ZaxorPrefs.integer(appCtx, ZaxorPrefs.CALL_RECORDING_PLAYBACK_SPEED_PCT, 100));
        }

        void registerHolder(BubbleHolder holder) {
            holders.put(holder.key, holder);
            if (holder.key.equals(activeKey) && player != null) {
                int pos = 0;
                int dur = (int) holder.item.durationMs;
                if (prepared) {
                    try {
                        dur = Math.max(dur, player.getDuration());
                        pos = Math.max(0, player.getCurrentPosition());
                    } catch (RuntimeException ignored) { }
                }
                holder.applyState(true, !paused, pos, dur, speedPct);
            } else {
                holder.applyState(false, false, 0, (int) holder.item.durationMs, speedPct);
            }
        }

        void clearBoundHolders() {
            stopTicker();
            holders.clear();
        }

        void reattachTickerIfActive() {
            if (activeKey != null && player != null && prepared && !paused && holders.containsKey(activeKey)) {
                startTicker();
            }
        }

        int currentSpeedPct() {
            return speedPct;
        }

        void toggleContextualTray(BubbleHolder tapped) {
            boolean willOpen = !tapped.manuallyExpanded;
            for (BubbleHolder h : holders.values()) {
                boolean isPlayingThis = h.key.equals(activeKey) && player != null;
                if (h == tapped) {
                    h.manuallyExpanded = willOpen;
                    h.setTrayVisible(willOpen || isPlayingThis);
                } else {
                    h.manuallyExpanded = false;
                    if (!isPlayingThis) {
                        h.setTrayVisible(false);
                    }
                }
            }
        }

        void cycleSpeed() {
            speedPct = CallRecordingIndex.nextPlaybackSpeedPct(speedPct);
            ZaxorPrefs.of(appCtx).edit().putInt(ZaxorPrefs.CALL_RECORDING_PLAYBACK_SPEED_PCT, speedPct).apply();
            if (player != null && prepared) {
                applyPlaybackSpeed(player, speedPct);
            }
            for (BubbleHolder h : holders.values()) {
                if (h.speedChip != null) {
                    h.speedChip.setText(CallRecordingIndex.formatSpeedPct(speedPct));
                    boolean active = h.key.equals(activeKey) && player != null;
                    styleSpeedChip(h.speedChip, active || speedPct != 100, darkMode);
                }
            }
        }

        void togglePlayPause(Context uiContext, BubbleHolder holder) {
            if (holder.item.video) {
                openMediaExternal(uiContext, holder.item, vietnamese);
                return;
            }
            if (holder.key.equals(activeKey) && player != null) {
                if (!prepared) {
                    stopAll();
                    return;
                }
                try {
                    if (paused) {
                        applyPlaybackSpeed(player, speedPct);
                        player.start();
                        paused = false;
                        holder.applyState(true, true, player.getCurrentPosition(), player.getDuration(), speedPct);
                        startTicker();
                    } else if (player.isPlaying()) {
                        player.pause();
                        paused = true;
                        stopTicker();
                        holder.applyState(true, false, player.getCurrentPosition(), player.getDuration(), speedPct);
                    } else {
                        applyPlaybackSpeed(player, speedPct);
                        player.start();
                        paused = false;
                        holder.applyState(true, true, player.getCurrentPosition(), player.getDuration(), speedPct);
                        startTicker();
                    }
                } catch (RuntimeException failure) {
                    ZaxorLog.w(Patch.CALL_RECORDING, TAG, "toggle playback failed", failure);
                    stopAll();
                }
                return;
            }
            startNew(holder, -1f);
        }

        void onScrubPreview(BubbleHolder holder, float progress) {
            if (holder.item.video) return;
            holder.showPreviewScrub(progress);
        }

        void onScrubCommit(Context uiContext, BubbleHolder holder, float progress) {
            if (holder.item.video) {
                openMediaExternal(uiContext, holder.item, vietnamese);
                return;
            }
            if (holder.key.equals(activeKey) && player != null && prepared) {
                try {
                    int dur = Math.max(1, player.getDuration());
                    int target = Math.round(progress * dur);
                    player.seekTo(target);
                    holder.applyState(true, !paused, target, dur, speedPct);
                } catch (RuntimeException ignored) { }
                return;
            }
            startNew(holder, progress);
        }

        void stopIfKey(String key) {
            if (key != null && key.equals(activeKey)) {
                stopAll();
            }
        }

        void stopAll() {
            token++;
            stopTicker();
            String prevKey = activeKey;
            activeKey = null;
            prepared = false;
            paused = false;
            pendingSeekFraction = -1f;
            MediaPlayer mp = player;
            player = null;
            safeRelease(mp);
            if (prevKey != null) {
                BubbleHolder prev = holders.get(prevKey);
                if (prev != null) {
                    prev.applyState(false, false, 0, (int) prev.item.durationMs, speedPct);
                }
            }
        }

        private void startNew(BubbleHolder holder, float seekFraction) {
            stopAll();
            token++;
            final int myToken = token;
            pendingSeekFraction = seekFraction;
            MediaPlayer mp = null;
            try {
                mp = new MediaPlayer();
                if (holder.item.uri != null) {
                    mp.setDataSource(appCtx, holder.item.uri);
                } else if (holder.item.file != null) {
                    mp.setDataSource(holder.item.file.getAbsolutePath());
                } else {
                    safeRelease(mp);
                    return;
                }
                final MediaPlayer created = mp;
                player = created;
                activeKey = holder.key;
                prepared = false;
                paused = false;
                holder.applyState(true, true, 0, (int) holder.item.durationMs, speedPct);

                created.setOnPreparedListener(p -> {
                    if (myToken != token || !page.isShowing()) {
                        safeRelease(p);
                        return;
                    }
                    try {
                        prepared = true;
                        int dur = Math.max(1, p.getDuration());
                        int startPos = 0;
                        if (pendingSeekFraction >= 0f) {
                            startPos = Math.round(pendingSeekFraction * dur);
                            p.seekTo(startPos);
                            pendingSeekFraction = -1f;
                        }
                        applyPlaybackSpeed(p, speedPct);
                        p.start();
                        BubbleHolder current = holders.get(activeKey);
                        if (current != null) {
                            current.applyState(true, true, startPos, dur, speedPct);
                        }
                        startTicker();
                    } catch (RuntimeException failure) {
                        ZaxorLog.w(Patch.CALL_RECORDING, TAG, "playback start failed", failure);
                        stopAll();
                    }
                });
                created.setOnCompletionListener(p -> {
                    if (myToken != token) return;
                    stopAll();
                });
                created.setOnErrorListener((p, what, extra) -> {
                    if (myToken != token) {
                        safeRelease(p);
                        return true;
                    }
                    stopAll();
                    Toast.makeText(appCtx, vietnamese ? "Không thể phát tệp này" : "Unable to play recording",
                        Toast.LENGTH_SHORT).show();
                    return true;
                });
                created.prepareAsync();
            } catch (Exception failure) {
                ZaxorLog.w(Patch.CALL_RECORDING, TAG, "playback failed", failure);
                if (mp != null && player != mp) safeRelease(mp);
                stopAll();
                Toast.makeText(appCtx, vietnamese ? "Không thể phát tệp này" : "Unable to play recording",
                    Toast.LENGTH_SHORT).show();
            }
        }

        private void startTicker() {
            stopTicker();
            final int expectedToken = token;
            final String expectedKey = activeKey;
            ticker = new Runnable() {
                @Override
                public void run() {
                    if (!page.isShowing() || expectedToken != token || paused
                            || expectedKey == null || !expectedKey.equals(activeKey)) {
                        return;
                    }
                    MediaPlayer mp = player;
                    BubbleHolder holder = holders.get(expectedKey);
                    if (mp == null || holder == null) return;
                    try {
                        int dur = Math.max(1, mp.getDuration());
                        int pos = Math.max(0, mp.getCurrentPosition());
                        if (!holder.waveform.isDragging()) {
                            holder.applyState(true, true, pos, dur, speedPct);
                        }
                        if (mp.isPlaying()) {
                            MAIN.postDelayed(this, 90L);
                        }
                    } catch (RuntimeException ignored) { }
                }
            };
            MAIN.postDelayed(ticker, 90L);
        }

        private void stopTicker() {
            if (ticker != null) {
                MAIN.removeCallbacks(ticker);
                ticker = null;
            }
        }
    }

    private static View buildChatBubbleRow(
            Context context,
            Context appCtx,
            Dialog page,
            Item item,
            boolean perContact,
            String displayPeer,
            SimpleDateFormat dayFmt,
            SimpleDateFormat timeFullFmt,
            SimpleDateFormat timeShortFmt,
            boolean darkMode,
            boolean vietnamese,
            PlaybackController player,
            ItemConsumer onMetadataUpdated,
            Runnable onDeleted
    ) {
        boolean incoming = item.direction == CallRecordingIndex.DIRECTION_INCOMING;
        boolean outgoing = item.direction == CallRecordingIndex.DIRECTION_OUTGOING;

        LinearLayout outerCol = new LinearLayout(context);
        outerCol.setTag(outgoing ? "zaxor-rec-bubble-out" : "zaxor-rec-bubble-in");
        outerCol.setOrientation(LinearLayout.VERTICAL);
        outerCol.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 5),
            ZaloUi.px(context, 12), ZaloUi.px(context, 7));

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity((outgoing ? Gravity.END : Gravity.START) | Gravity.BOTTOM);

        // Incoming bubble shows gradient Zalo silhouette avatar pinned at bottom-left
        if (!outgoing) {
            View avatar = new View(context);
            avatar.setTag("zaxor-rec-avatar");
            avatar.setBackground(CallBubbleDrawables.avatarSilhouette(darkMode));
            LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(
                ZaloUi.px(context, 34), ZaloUi.px(context, 34));
            avLp.setMarginEnd(ZaloUi.px(context, 8));
            avLp.bottomMargin = ZaloUi.px(context, 2);
            row.addView(avatar, avLp);
        }

        // Zalo/Telegram-style floating frosted Share orb sitting right beside the bubble
        ImageView sideShareBtn = makeFloatingShareOrb(context, darkMode, vietnamese);
        sideShareBtn.setTag("zaxor-rec-share");
        sideShareBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            animateTapBounce(v);
            shareItem(context, item, vietnamese);
        });
        LinearLayout.LayoutParams sideShareLp = new LinearLayout.LayoutParams(
            ZaloUi.px(context, 32), ZaloUi.px(context, 32));
        sideShareLp.gravity = Gravity.CENTER_VERTICAL;
        if (outgoing) {
            sideShareLp.setMarginStart(ZaloUi.px(context, 18));
            sideShareLp.setMarginEnd(ZaloUi.px(context, 8));
            row.addView(sideShareBtn, sideShareLp);
        }

        int bubbleSurface = outgoing
            ? (darkMode ? 0xFF122B4A : 0xFFE2F0FF)
            : (darkMode ? 0xFF192231 : 0xFFFFFFFF);
        int bubbleStroke = outgoing
            ? (darkMode ? 0xFF214672 : 0xFFC5DEFF)
            : (darkMode ? 0xFF273449 : 0xFFDFE7F2);

        LinearLayout bubble = new LinearLayout(context);
        bubble.setTag("zaxor-rec-bubble-card");
        bubble.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bubbleBg = new GradientDrawable();
        float rBig = ZaloUi.px(context, 20);
        float rTail = ZaloUi.px(context, 6);
        // Asymmetric chat-bubble tail: bottom-left tucked toward incoming avatar, bottom-right for outgoing
        bubbleBg.setCornerRadii(outgoing
            ? new float[] { rBig, rBig, rBig, rBig, rTail, rTail, rBig, rBig }
            : new float[] { rBig, rBig, rBig, rBig, rBig, rBig, rTail, rTail });
        bubbleBg.setColor(bubbleSurface);
        bubbleBg.setStroke(Math.max(1, ZaloUi.px(context, 0.85f)), bubbleStroke);
        bubble.setBackground(makeRipple(bubbleBg, darkMode ? 0x1AFFFFFF : 0x120068FF));
        bubble.setElevation(ZaloUi.px(context, 2.5f));
        bubble.setPadding(ZaloUi.px(context, 15), ZaloUi.px(context, 13),
            ZaloUi.px(context, 13), ZaloUi.px(context, 12));

        LinearLayout.LayoutParams bubbleLp = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);

        // Hidden filename anchor for accessibility & deterministic Robolectric verification
        TextView filenameAnchor = new TextView(context);
        filenameAnchor.setText(item.displayName);
        filenameAnchor.setVisibility(View.GONE);
        bubble.addView(filenameAnchor);

        // Main horizontal body: Left info + waveform | Right luminous 50dp Play/Pause orb
        LinearLayout mainRow = new LinearLayout(context);
        mainRow.setOrientation(LinearLayout.HORIZONTAL);
        mainRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout leftCol = new LinearLayout(context);
        leftCol.setOrientation(LinearLayout.VERTICAL);

        if (!perContact && !item.peerName.isEmpty()) {
            TextView peerView = new TextView(context);
            peerView.setText(item.peerName + (item.group ? (vietnamese ? " · Nhóm" : " · Group") : ""));
            peerView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            peerView.setTypeface(Typeface.DEFAULT_BOLD);
            peerView.setTextColor(darkMode ? 0xFF60A5FA : 0xFF0068FF);
            peerView.setSingleLine(true);
            peerView.setEllipsize(TextUtils.TruncateAt.END);
            peerView.setPadding(0, 0, 0, ZaloUi.px(context, 2));
            leftCol.addView(peerView);
        }

        // Line 1: Crisp vector phone-direction icon + bold call title
        LinearLayout titleLine = new LinearLayout(context);
        titleLine.setOrientation(LinearLayout.HORIZONTAL);
        titleLine.setGravity(Gravity.CENTER_VERTICAL);

        int iconColor = incoming
            ? (darkMode ? 0xFF4ADE80 : 0xFF16A34A)
            : outgoing
                ? (darkMode ? 0xFF60A5FA : 0xFF0068FF)
                : (darkMode ? 0xFF94A3B8 : 0xFF64748B);
        View phoneIcon = new View(context);
        phoneIcon.setBackground(CallBubbleDrawables.phoneDirectionIcon(incoming, outgoing, iconColor));
        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(
            ZaloUi.px(context, 19), ZaloUi.px(context, 19));
        icLp.setMarginEnd(ZaloUi.px(context, 7));
        titleLine.addView(phoneIcon, icLp);

        String callTitle;
        if (item.video) {
            callTitle = incoming
                ? (vietnamese ? "Video đến" : "Incoming video")
                : outgoing
                    ? (vietnamese ? "Video đi" : "Outgoing video")
                    : (vietnamese ? "Cuộc gọi video" : "Video call");
        } else {
            callTitle = incoming
                ? (vietnamese ? "Cuộc gọi đến" : "Incoming call")
                : outgoing
                    ? (vietnamese ? "Cuộc gọi đi" : "Outgoing call")
                    : (vietnamese ? "Cuộc gọi ghi âm" : "Recorded call");
        }
        TextView titleTv = new TextView(context);
        titleTv.setText(callTitle);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleTv.setTextColor(darkMode ? 0xFFF1F5F9 : 0xFF0F172A);
        titleTv.setSingleLine(true);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        titleLine.addView(titleTv);

        if (!item.tag.isEmpty()) {
            int[] tagColors = tagBadgeColors(item.tag, darkMode);
            TextView tagPill = makeBadge(context, CallRecordingIndex.tagLabel(item.tag, vietnamese),
                tagColors[0], tagColors[1]);
            LinearLayout.LayoutParams tagLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tagLp.setMarginStart(ZaloUi.px(context, 6));
            tagPill.setLayoutParams(tagLp);
            titleLine.addView(tagPill);
        }
        leftCol.addView(titleLine);

        // Line 2: Natural duration + clock time ("0 phút 08 giây · 13:18")
        long ts = item.effectiveTimestampMs();
        Date callDate = new Date(ts);
        String clockLabel = timeShortFmt.format(callDate);
        String idleSub;
        if (item.durationMs > 0L) {
            idleSub = formatNaturalDuration(item.durationMs, vietnamese) + " · " + clockLabel;
        } else if (item.sizeBytes > 0L) {
            idleSub = formatSize(item.sizeBytes) + " · " + clockLabel;
        } else {
            idleSub = clockLabel;
        }
        TextView subTv = new TextView(context);
        subTv.setTag("zaxor-rec-subtitle");
        subTv.setText(idleSub);
        subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.2f);
        subTv.setTextColor(darkMode ? 0xFF94A3B8 : 0xFF64748B);
        subTv.setSingleLine(true);
        subTv.setEllipsize(TextUtils.TruncateAt.END);
        subTv.setPadding(0, ZaloUi.px(context, 3), 0, 0);
        leftCol.addView(subTv);

        // Line 3: 28-bar interactive waveform scrubber with surface-ringed blue dot
        CallWaveformView waveform = new CallWaveformView(context);
        waveform.setTag("zaxor-rec-waveform");
        waveform.setWaveformSeed(item.uniqueKey() + ":" + item.durationMs + ":" + item.sizeBytes);
        int activeWave = darkMode ? 0xFF3B82F6 : 0xFF0068FF;
        int inactiveWave = darkMode
            ? (outgoing ? 0xFF355882 : 0xFF3A4658)
            : (outgoing ? 0xFFB2C8E4 : 0xFFC8D1DE);
        waveform.applyColors(activeWave, inactiveWave, bubbleSurface);
        LinearLayout.LayoutParams wfLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(context, 28));
        wfLp.topMargin = ZaloUi.px(context, 7);
        leftCol.addView(waveform, wfLp);

        mainRow.addView(leftCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Right luminous gradient Zalo-blue Play/Pause orb (50dp) with soft elevation
        ImageView playBtn = new ImageView(context);
        playBtn.setTag("zaxor-rec-play");
        playBtn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        playBtn.setClickable(true);
        playBtn.setElevation(ZaloUi.px(context, 3));
        GradientDrawable playMask = new GradientDrawable();
        playMask.setShape(GradientDrawable.OVAL);
        playMask.setColor(0xFFFFFFFF);
        playBtn.setBackground(new RippleDrawable(ColorStateList.valueOf(0x44FFFFFF), null, playMask));
        LinearLayout.LayoutParams playLp = new LinearLayout.LayoutParams(
            ZaloUi.px(context, 50), ZaloUi.px(context, 50));
        playLp.setMarginStart(ZaloUi.px(context, 13));
        mainRow.addView(playBtn, playLp);

        bubble.addView(mainRow, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Optional memo note pill (only rendered when note is non-empty)
        if (!item.note.isEmpty()) {
            TextView noteBox = new TextView(context);
            noteBox.setText(item.note);
            noteBox.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            noteBox.setTextColor(darkMode ? 0xFFCBD5E1 : 0xFF334155);
            GradientDrawable noteBg = new GradientDrawable();
            noteBg.setCornerRadius(ZaloUi.px(context, 10));
            noteBg.setColor(darkMode
                ? (outgoing ? 0xFF1B3659 : 0xFF232C3C)
                : (outgoing ? 0xFFD2E5FF : 0xFFF3F6FA));
            noteBox.setBackground(noteBg);
            noteBox.setPadding(ZaloUi.px(context, 10), ZaloUi.px(context, 5),
                ZaloUi.px(context, 10), ZaloUi.px(context, 5));
            LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            noteLp.topMargin = ZaloUi.px(context, 8);
            bubble.addView(noteBox, noteLp);
        }

        bubble.setContentDescription(callTitle + " " + idleSub);
        row.addView(bubble, bubbleLp);

        if (!outgoing) {
            sideShareLp.setMarginStart(ZaloUi.px(context, 8));
            sideShareLp.setMarginEnd(ZaloUi.px(context, 8));
            row.addView(sideShareBtn, sideShareLp);
        }

        outerCol.addView(row, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Smart contextual action tray tucked cleanly underneath the bubble (hidden at rest, opens on tap or playback)
        LinearLayout tray = new LinearLayout(context);
        tray.setTag("zaxor-rec-tray");
        tray.setOrientation(LinearLayout.HORIZONTAL);
        tray.setGravity((outgoing ? Gravity.END : Gravity.START) | Gravity.CENTER_VERTICAL);
        tray.setVisibility(View.GONE);
        LinearLayout.LayoutParams trayLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trayLp.topMargin = ZaloUi.px(context, 6);
        if (outgoing) {
            trayLp.setMarginEnd(ZaloUi.px(context, 4));
        } else {
            trayLp.setMarginStart(ZaloUi.px(context, 42));
        }

        int chipBg = darkMode ? 0xFF1A2434 : 0xF5FFFFFF;
        int chipStroke = darkMode ? 0xFF2A384F : 0xFFD8E1EE;
        int chipFg = darkMode ? 0xFFCBD5E1 : 0xFF334155;

        TextView viewBtn = makeTrayPill(context, vietnamese ? "Xem" : "View",
            CallBubbleDrawables.GLYPH_VIEW, chipBg, chipStroke, chipFg);
        viewBtn.setTag("zaxor-rec-view");
        viewBtn.setOnClickListener(v -> {
            if (item.video) {
                openMediaExternal(context, item, vietnamese);
            } else {
                showRecordingDetailsDialog(context, appCtx, item, displayPeer, dayFmt, timeFullFmt,
                    darkMode, vietnamese, onMetadataUpdated);
            }
        });
        tray.addView(viewBtn);

        TextView speedChip = null;
        if (!item.video) {
            speedChip = new TextView(context);
            speedChip.setTag("zaxor-rec-speed");
            speedChip.setText(CallRecordingIndex.formatSpeedPct(player.currentSpeedPct()));
            speedChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            speedChip.setTypeface(Typeface.DEFAULT_BOLD);
            speedChip.setPadding(ZaloUi.px(context, 10), ZaloUi.px(context, 5),
                ZaloUi.px(context, 10), ZaloUi.px(context, 5));
            LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            spLp.setMarginStart(ZaloUi.px(context, 6));
            speedChip.setLayoutParams(spLp);
            styleSpeedChip(speedChip, player.currentSpeedPct() != 100, darkMode);
            speedChip.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                player.cycleSpeed();
            });
            tray.addView(speedChip);
        }

        TextView noteBtn = makeTrayPill(context, vietnamese ? "Ghi chú" : "Note",
            CallBubbleDrawables.GLYPH_NOTE, chipBg, chipStroke, chipFg);
        noteBtn.setTag("zaxor-rec-note");
        ((LinearLayout.LayoutParams) noteBtn.getLayoutParams()).setMarginStart(ZaloUi.px(context, 6));
        noteBtn.setOnClickListener(v -> showNoteAndTagDialog(
            context, appCtx, item, darkMode, vietnamese, onMetadataUpdated));
        tray.addView(noteBtn);

        int delBg = darkMode ? 0xFF311B22 : 0xFFFFF1F2;
        int delStroke = darkMode ? 0xFF542834 : 0xFFFECDD3;
        int delFg = darkMode ? 0xFFFDA4AF : 0xFFBE123C;
        TextView delBtn = makeTrayPill(context, vietnamese ? "Xóa" : "Delete",
            CallBubbleDrawables.GLYPH_DELETE, delBg, delStroke, delFg);
        delBtn.setTag("zaxor-rec-delete");
        ((LinearLayout.LayoutParams) delBtn.getLayoutParams()).setMarginStart(ZaloUi.px(context, 6));
        delBtn.setOnClickListener(v -> confirmDeleteItem(
            context, appCtx, page, item, darkMode, vietnamese, player, onDeleted));
        tray.addView(delBtn);

        outerCol.addView(tray, trayLp);

        BubbleHolder holder = new BubbleHolder(
            item, idleSub, clockLabel, subTv, waveform, playBtn, speedChip, tray, darkMode, vietnamese);
        player.registerHolder(holder);

        bubble.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            player.toggleContextualTray(holder);
        });
        bubble.setOnLongClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            showBubbleMoreDialog(context, appCtx, page, item, displayPeer, dayFmt, timeFullFmt,
                darkMode, vietnamese, player, onMetadataUpdated, onDeleted);
            return true;
        });

        playBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            animateTapBounce(v);
            player.togglePlayPause(context, holder);
        });
        waveform.setOnScrubListener(new CallWaveformView.OnScrubListener() {
            @Override
            public void onScrubChanged(float progress, boolean fromUser) {
                if (fromUser) {
                    player.onScrubPreview(holder, progress);
                }
            }

            @Override
            public void onScrubFinished(float progress) {
                player.onScrubCommit(context, holder, progress);
            }
        });

        return outerCol;
    }

    private static ImageView makeFloatingShareOrb(Context context, boolean darkMode, boolean vietnamese) {
        ImageView btn = new ImageView(context);
        btn.setImageDrawable(CallBubbleDrawables.actionGlyph(
            CallBubbleDrawables.GLYPH_SHARE, darkMode ? 0xFFCBD5E1 : 0xFF475569));
        btn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int p = ZaloUi.px(context, 7);
        btn.setPadding(p, p, p, p);
        btn.setContentDescription(vietnamese ? "Chia sẻ" : "Share");
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(darkMode ? 0xCC1E293B : 0xECFFFFFF);
        bg.setStroke(Math.max(1, ZaloUi.px(context, 0.75f)), darkMode ? 0xFF334155 : 0xFFD5DFEC);
        btn.setBackground(makeRipple(bg, darkMode ? 0x33FFFFFF : 0x220068FF));
        btn.setElevation(ZaloUi.px(context, 1.5f));
        return btn;
    }

    private static TextView makeTrayPill(
            Context context,
            String label,
            int glyphKind,
            int bgColor,
            int strokeColor,
            int textColor
    ) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(textColor);
        btn.setGravity(Gravity.CENTER_VERTICAL);
        btn.setSingleLine(true);
        Drawable icon = CallBubbleDrawables.actionGlyph(glyphKind, textColor);
        int s = ZaloUi.px(context, 13);
        icon.setBounds(0, 0, s, s);
        btn.setCompoundDrawables(icon, null, null, null);
        btn.setCompoundDrawablePadding(ZaloUi.px(context, 4));
        btn.setPadding(ZaloUi.px(context, 10), ZaloUi.px(context, 5),
            ZaloUi.px(context, 10), ZaloUi.px(context, 5));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(context, 14));
        bg.setColor(bgColor);
        bg.setStroke(Math.max(1, ZaloUi.px(context, 0.75f)), strokeColor);
        btn.setBackground(makeRipple(bg, 0x220068FF));
        btn.setElevation(ZaloUi.px(context, 1));
        btn.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return btn;
    }

    private static void animateTapBounce(View view) {
        if (view == null) return;
        view.animate().cancel();
        view.animate()
            .scaleX(0.90f)
            .scaleY(0.90f)
            .setDuration(75L)
            .withEndAction(() -> view.animate()
                .scaleX(1.0f)
                .scaleY(1.0f)
                .setDuration(140L)
                .setInterpolator(new DecelerateInterpolator(1.6f))
                .start())
            .start();
    }

    private static void styleSpeedChip(TextView chip, boolean highlighted, boolean darkMode) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(chip.getContext(), 14));
        if (highlighted) {
            bg.setColor(darkMode ? 0xFF2563EB : 0xFF0068FF);
            chip.setTextColor(0xFFFFFFFF);
        } else {
            bg.setColor(darkMode ? 0xFF1A2434 : 0xF5FFFFFF);
            bg.setStroke(Math.max(1, ZaloUi.px(chip.getContext(), 0.75f)),
                darkMode ? 0xFF2A384F : 0xFFD8E1EE);
            chip.setTextColor(darkMode ? 0xFFCBD5E1 : 0xFF334155);
        }
        chip.setBackground(bg);
    }

    private static void showBubbleMoreDialog(
            Context context,
            Context appCtx,
            Dialog page,
            Item item,
            String displayPeer,
            SimpleDateFormat dayFmt,
            SimpleDateFormat timeFullFmt,
            boolean darkMode,
            boolean vietnamese,
            PlaybackController player,
            ItemConsumer onMetadataUpdated,
            Runnable onDeleted
    ) {
        int theme = darkMode
            ? android.R.style.Theme_DeviceDefault_Dialog_Alert
            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        String[] options = vietnamese
            ? new String[] {
                "Ghi chú & Nhãn cuộc gọi",
                "Chi tiết bản ghi",
                "Mở bằng ứng dụng ngoài",
                "Chia sẻ bản ghi",
                "Xóa bản ghi"
            }
            : new String[] {
                "Call Note & Tag",
                "Recording details",
                "Open in external player",
                "Share recording",
                "Delete recording"
            };
        new AlertDialog.Builder(context, theme)
            .setTitle(vietnamese ? "Tùy chọn bản ghi" : "Recording options")
            .setItems(options, (dlg, which) -> {
                switch (which) {
                    case 0:
                        showNoteAndTagDialog(context, appCtx, item, darkMode, vietnamese, onMetadataUpdated);
                        break;
                    case 1:
                        showRecordingDetailsDialog(context, appCtx, item, displayPeer,
                            dayFmt, timeFullFmt, darkMode, vietnamese, onMetadataUpdated);
                        break;
                    case 2:
                        openMediaExternal(context, item, vietnamese);
                        break;
                    case 3:
                        shareItem(context, item, vietnamese);
                        break;
                    case 4:
                        confirmDeleteItem(context, appCtx, page, item, darkMode, vietnamese, player, onDeleted);
                        break;
                    default:
                        break;
                }
            })
            .show();
    }

    private static void showRecordingDetailsDialog(
            Context context,
            Context appCtx,
            Item item,
            String fallbackPeer,
            SimpleDateFormat dayFmt,
            SimpleDateFormat timeFullFmt,
            boolean darkMode,
            boolean vietnamese,
            ItemConsumer onMetadataUpdated
    ) {
        int theme = darkMode
            ? android.R.style.Theme_DeviceDefault_Dialog_Alert
            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        long ts = item.effectiveTimestampMs();
        Date d = new Date(ts);
        int slot = CallRecordingIndex.timeSlotOf(ts);
        String peer = !item.peerName.isEmpty() ? item.peerName : fallbackPeer;
        String dir = item.direction == CallRecordingIndex.DIRECTION_INCOMING
            ? (vietnamese ? "Cuộc gọi đến" : "Incoming call")
            : item.direction == CallRecordingIndex.DIRECTION_OUTGOING
                ? (vietnamese ? "Cuộc gọi đi" : "Outgoing call")
                : (vietnamese ? "Không rõ chiều" : "Recorded call");
        StringBuilder sb = new StringBuilder();
        if (peer != null && !peer.isEmpty()) {
            sb.append(vietnamese ? "Liên hệ: " : "Contact: ").append(peer).append('\n');
        }
        sb.append(vietnamese ? "Loại: " : "Type: ").append(dir)
            .append(item.video ? " (Video)" : (vietnamese ? " (Thoại)" : " (Audio)")).append('\n');
        sb.append(vietnamese ? "Thời gian: " : "Time: ").append(dayFmt.format(d))
            .append(" · ").append(timeFullFmt.format(d))
            .append(" (").append(CallRecordingIndex.timeSlotLabel(slot, vietnamese, false)).append(")\n");
        if (item.durationMs > 0L) {
            sb.append(vietnamese ? "Thời lượng: " : "Duration: ")
                .append(formatNaturalDuration(item.durationMs, vietnamese)).append('\n');
        }
        if (item.sizeBytes > 0L) {
            sb.append(vietnamese ? "Dung lượng: " : "Size: ").append(formatSize(item.sizeBytes)).append('\n');
        }
        sb.append(vietnamese ? "Tên tệp: " : "File: ").append(item.displayName);
        if (!item.tag.isEmpty()) {
            sb.append('\n').append(vietnamese ? "Nhãn: " : "Tag: ")
                .append(CallRecordingIndex.tagLabel(item.tag, vietnamese));
        }
        if (!item.note.isEmpty()) {
            sb.append('\n').append(vietnamese ? "Ghi chú: " : "Note: ").append(item.note);
        }

        new AlertDialog.Builder(context, theme)
            .setTitle(vietnamese ? "Chi tiết bản ghi" : "Recording details")
            .setMessage(sb.toString())
            .setPositiveButton(vietnamese ? "Mở ngoài" : "Open", (dlg, which) ->
                openMediaExternal(context, item, vietnamese))
            .setNeutralButton(vietnamese ? "Chia sẻ" : "Share", (dlg, which) ->
                shareItem(context, item, vietnamese))
            .setNegativeButton(vietnamese ? "Ghi chú" : "Note", (dlg, which) ->
                showNoteAndTagDialog(context, appCtx, item, darkMode, vietnamese, onMetadataUpdated))
            .show();
    }

    private static void confirmDeleteItem(
            Context context,
            Context appCtx,
            Dialog page,
            Item item,
            boolean darkMode,
            boolean vietnamese,
            PlaybackController player,
            Runnable onDeleted
    ) {
        int dialogTheme = darkMode
            ? android.R.style.Theme_DeviceDefault_Dialog_Alert
            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        new AlertDialog.Builder(context, dialogTheme)
            .setTitle(vietnamese ? "Xóa bản ghi?" : "Delete recording?")
            .setMessage(item.displayName)
            .setPositiveButton(vietnamese ? "Xóa" : "Delete", (dlg, which) -> {
                player.stopIfKey(item.uniqueKey());
                IO.execute(() -> {
                    boolean ok = deleteItem(appCtx, item);
                    MAIN.post(() -> {
                        if (!page.isShowing()) return;
                        if (ok) {
                            onDeleted.run();
                        } else {
                            Toast.makeText(appCtx, vietnamese ? "Không xóa được tệp" : "Failed to delete file",
                                Toast.LENGTH_SHORT).show();
                        }
                    });
                });
            })
            .setNegativeButton(vietnamese ? "Hủy" : "Cancel", null)
            .show();
    }

    private static void applyPlaybackSpeed(MediaPlayer mp, int speedPct) {
        if (mp == null) return;
        try {
            float speed = CallRecordingIndex.sanitizePlaybackSpeedPct(speedPct) / 100.0f;
            PlaybackParams params = mp.getPlaybackParams();
            if (params == null) params = new PlaybackParams();
            params.setSpeed(speed);
            mp.setPlaybackParams(params);
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "playback speed unsupported on codec", failure);
        }
    }

    private static int[] tagBadgeColors(String tag, boolean darkMode) {
        if (CallRecordingIndex.TAG_IMPORTANT.equals(tag)) {
            return new int[] { darkMode ? 0xFF422814 : 0xFFFFF3E0, darkMode ? 0xFFFBBF24 : 0xFFB45309 };
        }
        if (CallRecordingIndex.TAG_WORK.equals(tag)) {
            return new int[] { darkMode ? 0xFF172E4A : 0xFFE6F2FF, darkMode ? 0xFF60A5FA : 0xFF1D4ED8 };
        }
        if (CallRecordingIndex.TAG_CLIENT.equals(tag)) {
            return new int[] { darkMode ? 0xFF123632 : 0xFFE6FAF7, darkMode ? 0xFF2DD4BF : 0xFF0F766E };
        }
        if (CallRecordingIndex.TAG_FAMILY.equals(tag)) {
            return new int[] { darkMode ? 0xFF3E1C2E : 0xFFFCE7F3, darkMode ? 0xFFF472B6 : 0xFFBE185D };
        }
        return new int[] { darkMode ? 0xFF3B2418 : 0xFFFFEFE6, darkMode ? 0xFFFB923C : 0xFFC2410C };
    }

    private static void showNoteAndTagDialog(
            Context context,
            Context appCtx,
            Item item,
            boolean darkMode,
            boolean vietnamese,
            ItemConsumer onUpdated
    ) {
        int theme = darkMode
            ? android.R.style.Theme_DeviceDefault_Dialog_Alert
            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = ZaloUi.px(context, 16);
        body.setPadding(pad, ZaloUi.px(context, 10), pad, ZaloUi.px(context, 6));

        TextView tagHdr = new TextView(context);
        tagHdr.setText(vietnamese ? "Chọn nhãn phân loại:" : "Select tag:");
        tagHdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tagHdr.setTypeface(Typeface.DEFAULT_BOLD);
        tagHdr.setTextColor(ZaloUi.secondaryText(darkMode));
        body.addView(tagHdr);

        String[] choices = {
            CallRecordingIndex.TAG_ALL,
            CallRecordingIndex.TAG_IMPORTANT,
            CallRecordingIndex.TAG_WORK,
            CallRecordingIndex.TAG_CLIENT,
            CallRecordingIndex.TAG_FAMILY,
            CallRecordingIndex.TAG_CALLBACK
        };
        final String[] pickedTag = { item.tag };
        TextView[] tagBtns = new TextView[choices.length];

        HorizontalScrollView scroll = new HorizontalScrollView(context);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, ZaloUi.px(context, 8), 0, ZaloUi.px(context, 12));
        Runnable styleTagBtns = () -> {
            for (int i = 0; i < choices.length; i++) {
                styleFilterChip(context, tagBtns[i], choices[i].equals(pickedTag[0]), darkMode,
                    CallRecordingIndex.DIRECTION_ALL);
            }
        };
        for (int i = 0; i < choices.length; i++) {
            final String c = choices[i];
            String label = c.isEmpty() ? (vietnamese ? "Không nhãn" : "None")
                : CallRecordingIndex.tagLabel(c, vietnamese);
            TextView chip = makeFilterChip(context, label, c.equals(pickedTag[0]), darkMode,
                CallRecordingIndex.DIRECTION_ALL);
            chip.setOnClickListener(v -> {
                pickedTag[0] = c;
                styleTagBtns.run();
            });
            tagBtns[i] = chip;
            row.addView(chip);
        }
        scroll.addView(row);
        body.addView(scroll);

        EditText noteInput = new EditText(context);
        noteInput.setHint(vietnamese ? "Nhập ghi chú cho cuộc gọi này (vd: chốt đơn, hẹn gọi lại...)"
            : "Add a memo note for this call recording...");
        noteInput.setText(item.note);
        noteInput.setMinLines(2);
        noteInput.setMaxLines(5);
        noteInput.setFilters(new InputFilter[] { new InputFilter.LengthFilter(CallRecordingIndex.MAX_NOTE_LENGTH) });
        noteInput.setTextColor(ZaloUi.primaryText(context, darkMode));
        noteInput.setHintTextColor(ZaloUi.secondaryText(darkMode));
        body.addView(noteInput);

        new AlertDialog.Builder(context, theme)
            .setTitle(vietnamese ? "Ghi chú & Nhãn cuộc gọi" : "Call Note & Tag")
            .setView(body)
            .setPositiveButton(vietnamese ? "Lưu" : "Save", (dlg, which) -> {
                String newNote = noteInput.getText() == null ? "" : noteInput.getText().toString().trim();
                String newTag = pickedTag[0];
                CallRecordingIndex.updateMetadata(
                    appCtx,
                    item.uri,
                    item.file,
                    item.displayName,
                    item.convId,
                    item.peerName,
                    item.direction == CallRecordingIndex.DIRECTION_OUTGOING,
                    item.group,
                    item.video,
                    item.effectiveTimestampMs(),
                    item.durationMs,
                    item.sizeBytes,
                    newTag,
                    newNote
                );
                if (onUpdated != null) {
                    onUpdated.accept(item.withMetadata(newTag, newNote));
                }
            })
            .setNegativeButton(vietnamese ? "Hủy" : "Cancel", null)
            .show();
    }

    private static TextView makeBadge(Context context, String label, int bgColor, int textColor) {
        TextView badge = new TextView(context);
        badge.setText(label);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setTextColor(textColor);
        badge.setSingleLine(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(context, 8));
        bg.setColor(bgColor);
        badge.setBackground(bg);
        badge.setPadding(ZaloUi.px(context, 7), ZaloUi.px(context, 3),
            ZaloUi.px(context, 7), ZaloUi.px(context, 3));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(ZaloUi.px(context, 6));
        badge.setLayoutParams(lp);
        return badge;
    }

    private static TextView pillButton(Context context, String label, int bgColor, int textColor) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(textColor);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(context, 14));
        bg.setColor(bgColor);
        btn.setBackground(bg);
        btn.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 6), ZaloUi.px(context, 12), ZaloUi.px(context, 6));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(ZaloUi.px(context, 8));
        btn.setLayoutParams(lp);
        return btn;
    }

    private static void openMediaExternal(Context context, Item item, boolean vietnamese) {
        if (item.uri == null) {
            Toast.makeText(context,
                item.video
                    ? (vietnamese ? "Không thể mở video này" : "Cannot open this video")
                    : (vietnamese ? "Không thể mở tệp âm thanh này" : "Cannot open this audio file"),
                Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(item.uri, item.video ? "video/mp4" : "audio/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (RuntimeException failure) {
            Toast.makeText(context,
                item.video
                    ? (vietnamese ? "Không tìm thấy trình phát video" : "No video player found")
                    : (vietnamese ? "Không tìm thấy trình phát âm thanh" : "No audio player found"),
                Toast.LENGTH_SHORT).show();
        }
    }

    private static void shareItem(Context context, Item item, boolean vietnamese) {
        if (item.uri == null) {
            Toast.makeText(context, vietnamese ? "Không thể chia sẻ tệp này" : "Cannot share this file",
                Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType(item.video ? "video/mp4" : "audio/*");
            intent.putExtra(Intent.EXTRA_STREAM, item.uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Intent chooser = Intent.createChooser(intent, item.displayName);
            if (!(context instanceof Activity)) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(chooser);
        } catch (RuntimeException failure) {
            ZaxorLog.w(Patch.CALL_RECORDING, TAG, "share failed", failure);
        }
    }

    /** Confined package-private delete: strictly restricted to MediaStore, chosen SAF tree, or app recording dirs. */
    static boolean deleteItem(Context context, Item item) {
        if (context == null || item == null) return false;
        boolean deleted = false;
        try {
            if (item.uri != null) {
                if (DocumentsContract.isDocumentUri(context, item.uri)) {
                    Uri tree = RecordingFolder.tree(context);
                    if (tree == null || !isSameSafTree(tree, item.uri)) return false;
                    deleted = DocumentsContract.deleteDocument(context.getContentResolver(), item.uri);
                } else if (isAllowedMediaStoreUri(item.uri)) {
                    deleted = context.getContentResolver().delete(item.uri, null, null) > 0;
                } else {
                    return false;
                }
            } else if (item.file != null) {
                if (!isConfinedRecordingFile(context, item.file)) return false;
                deleted = item.file.delete() || !item.file.exists();
            }
        } catch (RuntimeException | IOException failure) {
            ZaxorLog.w(Patch.CALL_RECORDING, TAG, "delete failed", failure);
        }
        if (deleted) {
            CallRecordingIndex.removeMatching(context, item.uri, item.file, item.displayName);
        }
        return deleted;
    }

    private static boolean isSameSafTree(Uri tree, Uri docUri) {
        String treeAuth = tree.getAuthority();
        String docAuth = docUri.getAuthority();
        if (treeAuth == null || !treeAuth.equals(docAuth)) return false;
        try {
            String expectedTreeId = DocumentsContract.getTreeDocumentId(tree);
            String actualTreeId = DocumentsContract.getTreeDocumentId(docUri);
            return expectedTreeId != null && expectedTreeId.equals(actualTreeId);
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    private static boolean isAllowedMediaStoreUri(Uri uri) {
        if (!MediaStore.AUTHORITY.equals(uri.getAuthority())) return false;
        String path = uri.getPath();
        if (path == null) return false;
        return path.startsWith("/external/audio/media/") || path.startsWith("/external/video/media/");
    }

    private static boolean isConfinedRecordingFile(Context context, File file) throws IOException {
        File musicDir = recordingDir(context, Environment.DIRECTORY_MUSIC);
        File movieDir = recordingDir(context, Environment.DIRECTORY_MOVIES);
        return isDirectNonSymlinkChild(file, musicDir) || isDirectNonSymlinkChild(file, movieDir);
    }

    private static boolean isDirectNonSymlinkChild(File candidate, File allowedDir) throws IOException {
        if (candidate == null || allowedDir == null || !allowedDir.isDirectory()) return false;
        File canonDir = allowedDir.getCanonicalFile();
        File canonFile = candidate.getCanonicalFile();
        File canonParent = canonFile.getParentFile();
        if (canonParent == null || !canonParent.equals(canonDir)) return false;
        // Reject symlinks: a file whose logical path in canonDir resolves to a different canonical path.
        File expectedLogical = new File(canonDir, candidate.getName());
        return expectedLogical.getCanonicalFile().equals(expectedLogical)
            && canonFile.getName().equals(candidate.getName());
    }

    private static File recordingDir(Context context, String type) {
        File base = context.getExternalFilesDir(type);
        return base == null ? null : new File(base, RecordingSaver.FOLDER);
    }

    private static void safeRelease(MediaPlayer mp) {
        if (mp != null) {
            try { mp.stop(); } catch (RuntimeException ignored) { }
            try { mp.release(); } catch (RuntimeException ignored) { }
        }
    }

    /**
     * Merges live storage scan ({@link #scanRecordings}) with the per-account {@link CallRecordingIndex}
     * ledger, optionally filtering down to a single conversation {@code (filterConvId, filterTitle)}.
     */
    static List<Item> scanEnrichedRecordings(Context context, String filterConvId, String filterTitle) {
        List<Item> diskItems = scanRecordings(context, false);
        List<CallRecordingIndex.Entry> indexEntries = CallRecordingIndex.loadAll(context);
        boolean filtering = (filterConvId != null && !filterConvId.trim().isEmpty())
            || (filterTitle != null && !filterTitle.trim().isEmpty());

        Map<String, CallRecordingIndex.Entry> byUri = new LinkedHashMap<>();
        Map<String, CallRecordingIndex.Entry> byPath = new LinkedHashMap<>();
        Map<String, CallRecordingIndex.Entry> byName = new LinkedHashMap<>();
        for (CallRecordingIndex.Entry e : indexEntries) {
            if (!e.uriString.isEmpty()) byUri.put(e.uriString, e);
            if (!e.filePath.isEmpty()) byPath.put(e.filePath, e);
            if (!e.fileName.isEmpty() && !byName.containsKey(e.fileName)) byName.put(e.fileName, e);
        }

        Map<String, Item> merged = new LinkedHashMap<>();
        for (Item disk : diskItems) {
            CallRecordingIndex.Entry match = null;
            if (disk.uri != null) match = byUri.get(disk.uri.toString());
            if (match == null && disk.file != null) match = byPath.get(disk.file.getAbsolutePath());
            if (match == null && !disk.displayName.isEmpty()) match = byName.get(disk.displayName);

            Item enriched = match == null ? disk : new Item(
                disk.uri,
                disk.file,
                disk.displayName,
                disk.dateAddedMs,
                disk.durationMs > 0L ? disk.durationMs : match.durationMs,
                disk.sizeBytes > 0L ? disk.sizeBytes : match.sizeBytes,
                disk.video || match.video,
                match.convId,
                match.peerName,
                match.direction(),
                match.group,
                match.timestampMs > 0L ? match.timestampMs : disk.callTimestampMs,
                match.tag,
                match.note
            );
            if (!filtering || CallRecordingIndex.matchesConversation(
                    filterConvId, filterTitle, enriched.convId, enriched.peerName, enriched.displayName)) {
                merged.put(enriched.uniqueKey(), enriched);
            }
        }

        // Include indexed entries not yet returned by MediaStore (e.g., fresh save before MediaStore refresh)
        // only when their backing URI or file is genuinely readable.
        for (CallRecordingIndex.Entry e : indexEntries) {
            if (filtering && !CallRecordingIndex.matchesConversation(
                    filterConvId, filterTitle, e.convId, e.peerName, e.fileName)) {
                continue;
            }
            Uri uri = e.uriString.isEmpty() ? null : Uri.parse(e.uriString);
            File file = e.filePath.isEmpty() ? null : new File(e.filePath);
            String key = uri != null ? uri.toString() : (file != null ? file.getAbsolutePath() : e.fileName);
            if (merged.containsKey(key)) continue;
            boolean alreadyByName = false;
            for (Item existing : merged.values()) {
                if (existing.displayName.equals(e.fileName)) {
                    alreadyByName = true;
                    break;
                }
            }
            if (alreadyByName) continue;
            if (!isReadableTarget(context, uri, file)) continue;
            merged.put(key, new Item(
                uri, file, e.fileName, e.timestampMs, e.durationMs, e.sizeBytes,
                e.video, e.convId, e.peerName, e.direction(), e.group, e.timestampMs,
                e.tag, e.note));
        }

        List<Item> result = new ArrayList<>(merged.values());
        Collections.sort(result, (a, b) -> Long.compare(b.effectiveTimestampMs(), a.effectiveTimestampMs()));
        return result;
    }

    private static boolean isReadableTarget(Context context, Uri uri, File file) {
        if (file != null) return file.isFile() && file.canRead();
        if (uri == null || context == null) return false;
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            return in != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Scans MediaStore (API 29+), app-private dirs (API 26-28), and any configured SAF folder. */
    public static List<Item> scanRecordings(Context context) {
        return scanRecordings(context, false);
    }

    static List<Item> scanRecordings(Context context, boolean ownedOnly) {
        List<Item> out = new ArrayList<>();
        if (context == null) return out;
        if (Build.VERSION.SDK_INT >= 29) {
            queryMediaStore(context, MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                RecordingSaver.RELATIVE_PATH, false, ownedOnly, out);
            queryMediaStore(context, MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                RecordingSaver.VIDEO_RELATIVE_PATH, true, ownedOnly, out);
        } else {
            scanDirectory(recordingDir(context, Environment.DIRECTORY_MUSIC), false, out);
            scanDirectory(recordingDir(context, Environment.DIRECTORY_MOVIES), true, out);
        }
        Uri safTree = RecordingFolder.tree(context);
        if (safTree != null) {
            scanSafTree(context, safTree, ownedOnly, out);
        }
        Collections.sort(out, (a, b) -> Long.compare(b.effectiveTimestampMs(), a.effectiveTimestampMs()));
        return out;
    }

    private static void queryMediaStore(Context context, Uri collection, String relativePath,
            boolean video, boolean ownedOnly, List<Item> out) {
        String[] proj = {
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.DATE_ADDED,
            MediaStore.MediaColumns.DURATION,
            MediaStore.MediaColumns.SIZE
        };
        String sel;
        String[] selArgs;
        if (ownedOnly) {
            // MediaStore.MediaColumns.OWNER_PACKAGE_NAME (API 29+)
            sel = "(" + MediaStore.MediaColumns.RELATIVE_PATH + " = ? OR "
                + MediaStore.MediaColumns.RELATIVE_PATH + " = ?) AND owner_package_name = ?";
            selArgs = new String[] { relativePath, relativePath + "/", context.getPackageName() };
        } else {
            sel = MediaStore.MediaColumns.RELATIVE_PATH + " = ? OR "
                + MediaStore.MediaColumns.RELATIVE_PATH + " = ?";
            selArgs = new String[] { relativePath, relativePath + "/" };
        }
        try (Cursor c = context.getContentResolver().query(
                collection, proj, sel, selArgs, MediaStore.MediaColumns.DATE_ADDED + " DESC")) {
            if (c == null) return;
            while (c.moveToNext()) {
                long id = c.getLong(0);
                String name = c.getString(1);
                long dateSec = c.getLong(2);
                long duration = c.getLong(3);
                long size = c.getLong(4);
                Uri uri = ContentUris.withAppendedId(collection, id);
                out.add(new Item(uri, null, name, dateSec * 1000L, duration, size, video));
            }
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "MediaStore scan failed", failure);
        }
    }

    private static void scanSafTree(Context context, Uri tree, boolean ownedOnly, List<Item> out) {
        try {
            String treeDocId = DocumentsContract.getTreeDocumentId(tree);
            Uri childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(tree, treeDocId);
            String[] proj = {
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED,
                DocumentsContract.Document.COLUMN_SIZE,
                DocumentsContract.Document.COLUMN_MIME_TYPE
            };
            try (Cursor c = context.getContentResolver().query(childrenUri, proj, null, null, null)) {
                if (c == null) return;
                while (c.moveToNext()) {
                    String docId = c.getString(0);
                    String name = c.getString(1);
                    long modifiedMs = c.getLong(2);
                    long size = c.getLong(3);
                    String mime = c.getString(4);
                    if (docId == null || name == null) continue;
                    if (DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) continue;
                    if (!isRecordingFilename(name, ownedOnly)) continue;
                    boolean video = (mime != null && mime.startsWith("video/"))
                        || name.toLowerCase(Locale.ROOT).endsWith(".mp4");
                    Uri docUri = DocumentsContract.buildDocumentUriUsingTree(tree, docId);
                    out.add(new Item(docUri, null, name, modifiedMs, 0L, size, video));
                }
            }
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "SAF folder scan failed", failure);
        }
    }

    static boolean isRecordingFilename(String name, boolean strictOwnedPattern) {
        if (name == null || name.isEmpty()) return false;
        if (strictOwnedPattern) {
            return RECORDING_NAME_PATTERN.matcher(name).matches();
        }
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".m4a") || lower.endsWith(".ogg")
            || lower.endsWith(".mp4") || lower.endsWith(".wav");
    }

    private static void scanDirectory(File dir, boolean video, List<Item> out) {
        if (dir == null || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (!f.isFile() || !isRecordingFilename(f.getName(), false)) continue;
            out.add(new Item(null, f, f.getName(), f.lastModified(), 0L, f.length(), video));
        }
    }

    /** Exports the current list of call recordings (date, time, peer, direction, duration, tag, note) as UTF-8 BOM CSV. */
    private static void exportNotesCsvAsync(Context appCtx, List<Item> snapshot, String scopeLabel, boolean vi) {
        if (appCtx == null) return;
        if (snapshot == null || snapshot.isEmpty()) {
            Toast.makeText(appCtx,
                vi ? "Chưa có bản ghi cuộc gọi nào để xuất" : "No call recordings to export",
                Toast.LENGTH_SHORT).show();
            return;
        }
        IO.execute(() -> {
            try {
                List<CallRecordingIndex.ExportRow> rows = new ArrayList<>(snapshot.size());
                for (Item it : snapshot) {
                    if (it == null) continue;
                    rows.add(new CallRecordingIndex.ExportRow(
                        it.effectiveTimestampMs(), it.peerName, it.direction,
                        it.durationMs, it.tag, it.note, it.displayName));
                }
                byte[] bytes = CallRecordingIndex.exportCallLogCsv(rows, vi, TimeZone.getDefault())
                    .getBytes(StandardCharsets.UTF_8);
                String slug = CallRecordingIndex.sanitizeNameLikeFileBase(scopeLabel);
                if (slug.isEmpty()) slug = "All";
                String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
                String fileName = "ZaloCallNotes_" + slug + "_" + stamp + ".csv";
                boolean saved = writeCsvToDownloads(appCtx, bytes, fileName);
                MAIN.post(() -> Toast.makeText(appCtx,
                    saved
                        ? (vi ? "Đã xuất " + rows.size() + " dòng → Downloads/ZaloExports/" + fileName
                            : "Exported " + rows.size() + " rows → Downloads/ZaloExports/" + fileName)
                        : (vi ? "Không thể lưu file CSV nhật ký cuộc gọi" : "Failed to save call notes CSV"),
                    Toast.LENGTH_LONG).show());
            } catch (Throwable failure) {
                ZaxorLog.e(Patch.CALL_RECORDING, TAG, "export call notes CSV failed", failure);
                MAIN.post(() -> Toast.makeText(appCtx,
                    vi ? "Xuất CSV thất bại: " + failure.getClass().getSimpleName()
                        : "CSV export failed: " + failure.getClass().getSimpleName(),
                    Toast.LENGTH_LONG).show());
            }
        });
    }

    private static boolean writeCsvToDownloads(Context context, byte[] data, String fileName) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver cr = context.getContentResolver();
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "text/csv");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/ZaloExports");
                values.put(MediaStore.MediaColumns.IS_PENDING, 1);
                Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) return false;
                boolean ok = false;
                try (OutputStream out = cr.openOutputStream(uri)) {
                    if (out != null) {
                        out.write(data);
                        ok = true;
                    }
                } finally {
                    if (ok) {
                        ContentValues done = new ContentValues();
                        done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                        cr.update(uri, done, null, null);
                    } else {
                        cr.delete(uri, null, null);
                    }
                }
                return ok;
            }
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "ZaloExports");
            if (!dir.isDirectory() && !dir.mkdirs()) return false;
            File out = new File(dir, fileName);
            try (FileOutputStream os = new FileOutputStream(out)) {
                os.write(data);
            }
            return out.isFile() && out.length() > 0L;
        } catch (Exception failure) {
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "write CSV failed", failure);
            return false;
        }
    }
}
