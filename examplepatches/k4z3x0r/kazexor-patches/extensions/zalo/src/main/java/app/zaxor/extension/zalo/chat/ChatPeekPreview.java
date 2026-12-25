/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ChatPeekPreview.java
// Java / Android API 26+ / Read-Only Liquid Glass Peek & Pop Chat Preview (zero read receipts)

package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Read-Only Peek &amp; Pop preview card triggered from the conversation long-press menu.
 * Reads the latest local cached messages directly from Zalo's on-device message store via
 * {@link ChatExporter#loadRecentRecordsForPeek(Context, String, int, boolean)} without opening
 * {@code ChatView} or dispatching any outbound Read Receipt ACK packets.
 */
public final class ChatPeekPreview {
    private static final String TAG = "ChatPeekPreview";
    public static final int MENU_ITEM_ID = 0x5A58504B; // "ZXPK"
    public static final int DEFAULT_PREVIEW_LIMIT = 12;
    private static final int MAX_BUBBLE_CHARS = 480;

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-chat-peek");
        t.setDaemon(true);
        return t;
    });

    private ChatPeekPreview() { }

    public static boolean isEnabled(Context context) {
        return context != null && !ZaxorPrefs.isMasterPaused(context) && ZaxorPrefs.bool(context, ZaxorPrefs.CHAT_PEEK_PREVIEW, false);
    }

    /** Pure preview slicer & sanitizer (unit-tested). */
    public static List<ChatExporter.Record> trimForPreview(List<ChatExporter.Record> raw, int maxItems) {
        List<ChatExporter.Record> out = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        int cap = Math.max(1, Math.min(maxItems, 25));
        int start = Math.max(0, raw.size() - cap);
        for (int i = start; i < raw.size(); i++) {
            ChatExporter.Record r = raw.get(i);
            if (r == null) continue;
            String body = r.body == null ? "" : r.body.trim();
            if (body.length() > MAX_BUBBLE_CHARS) {
                body = body.substring(0, MAX_BUBBLE_CHARS - 1) + "\u2026";
            }
            out.add(new ChatExporter.Record(r.sender, r.outgoing, r.timestamp, body));
        }
        return out;
    }

    /** Pure copy-transcript formatter for the preview card's quick Copy button. */
    public static String formatLatestForCopy(List<ChatExporter.Record> records) {
        if (records == null || records.isEmpty()) return "";
        for (int i = records.size() - 1; i >= 0; i--) {
            ChatExporter.Record r = records.get(i);
            if (r != null && r.body != null && !r.body.trim().isEmpty()) {
                return r.body.trim();
            }
        }
        return "";
    }

    public static void registerConversationMenu() {
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object row) {
                if (!isEnabled(context)) return;
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.CHAT_PEEK_PREVIEW, context);
                    Drawable icon = ZaloUi.zdsIcon(context, "unhide", ZaloUi.isDarkMode(context, null));
                    items.add(ConversationMenuRegistry.createItem(menuView, MENU_ITEM_ID, icon,
                        vi ? "Xem nhanh không báo Đã xem" : "Quick Peek (No Seen)"));
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.CHAT_PEEK_PREVIEW, TAG, "append peek menu item failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object row) {
                if (itemId != MENU_ITEM_ID) return false;
                String title = ConversationMenuRegistry.extractConversationTitle(row, convId);
                showPeek(context, convId, title);
                return true;
            }
        });
    }

    public static void showPeek(Context context, String convId, String chatName) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (convId == null || convId.isEmpty() || !isEnabled(activity)) return;
        String account = ZaloEnv.currentAccount(Patch.CHAT_PEEK_PREVIEW);
        if (!sameAccount(account, account)) return;
        if (BiometricLock.locksChats(activity) && BiometricLock.isChatLocked(activity, convId)) {
            boolean vi = ZaloEnv.isVietnamese(Patch.CHAT_PEEK_PREVIEW, activity);
            BiometricLock.guardSensitiveAction(activity,
                vi ? "Xác thực để xem nhanh hội thoại đã khóa" : "Authenticate to peek locked chat",
                () -> loadAndShowPeekDialog(activity, convId, chatName, account, true));
            return;
        }
        loadAndShowPeekDialog(activity, convId, chatName, account, false);
    }

    static boolean sameAccount(String expected, String current) {
        return expected != null && !expected.trim().isEmpty() && !"0".equals(expected) && expected.equals(current);
    }

    private static boolean active(Activity a, String account, String chat, boolean authenticated, long paused) {
        return a == ZaloEnv.resumedActivity(a) && paused == ZaloEnv.lastActivityPausedAtMs() && isEnabled(a)
            && sameAccount(account, ZaloEnv.currentAccount(Patch.CHAT_PEEK_PREVIEW))
            && (authenticated || !BiometricLock.isChatLocked(a, chat));
    }

    private static void loadAndShowPeekDialog(Activity activity, String convId, String chatName,
            String account, boolean authenticated) {
        long paused = ZaloEnv.lastActivityPausedAtMs();
        if (!active(activity, account, convId, authenticated, paused)) return;
        Context appCtx = activity.getApplicationContext();
        boolean vi = ZaloEnv.isVietnamese(Patch.CHAT_PEEK_PREVIEW, activity);
        Handler main = new Handler(Looper.getMainLooper());
        IO_EXECUTOR.execute(() -> {
            if (!active(activity, account, convId, authenticated, paused)) return;
            List<ChatExporter.Record> loaded;
            try {
                loaded = trimForPreview(
                    ChatExporter.loadRecentRecordsForPeek(appCtx, convId, DEFAULT_PREVIEW_LIMIT, vi),
                    DEFAULT_PREVIEW_LIMIT);
            } catch (Throwable failure) {
                ZaxorLog.w(Patch.CHAT_PEEK_PREVIEW, TAG, "peek load failed", failure);
                loaded = new ArrayList<>();
            }
            final List<ChatExporter.Record> finalRecords = loaded;
            main.post(() -> {
                if (!active(activity, account, convId, authenticated, paused)) return;
                Hits.chatPeekPreview();
                renderGlassPeekDialog(activity, convId, chatName, finalRecords, vi, account, authenticated, paused);
            });
        });
    }

    private static void renderGlassPeekDialog(Activity activity, String convId, String chatName,
            List<ChatExporter.Record> records, boolean vi, String account, boolean authenticated, long paused) {
        boolean dark = ZaloUi.isDarkMode(activity,
            activity.getWindow() == null ? null : activity.getWindow().getDecorView());
        String displayTitle = (chatName != null && !chatName.trim().isEmpty()) ? chatName.trim() : convId;

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(ZaloUi.px(activity, 16), ZaloUi.px(activity, 16),
            ZaloUi.px(activity, 16), ZaloUi.px(activity, 14));

        GradientDrawable cardBg = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            dark ? new int[] { 0xF0151B28, 0xF50F141F } : new int[] { 0xF5F7FAFF, 0xFAFFFFFF });
        cardBg.setCornerRadius(ZaloUi.px(activity, 22));
        cardBg.setStroke(Math.max(1, ZaloUi.px(activity, 1)), dark ? 0x6696B8FF : 0x660068FF);
        card.setBackground(cardBg);
        card.setElevation(ZaloUi.px(activity, 14));

        // Header row
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout titles = new LinearLayout(activity);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = ZaloUi.text(activity, displayTitle, dark);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setSingleLine(true);
        titles.addView(titleView);

        TextView badge = ZaloUi.text(activity,
            vi ? "Chế độ Xem nhanh • Không gửi Đã xem" : "Read-Only Peek • Zero Read Receipts", dark);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        badge.setTextColor(dark ? 0xFF7CC4FF : 0xFF005CE6);
        titles.addView(badge);
        header.addView(titles, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView closeBtn = ZaloUi.text(activity, "\u2715", dark);
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        closeBtn.setPadding(ZaloUi.px(activity, 10), ZaloUi.px(activity, 4), ZaloUi.px(activity, 4), ZaloUi.px(activity, 4));
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        header.addView(closeBtn);
        card.addView(header);

        View divider = new View(activity);
        divider.setBackgroundColor(dark ? 0x26FFFFFF : 0x1A000000);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        divLp.topMargin = ZaloUi.px(activity, 10);
        divLp.bottomMargin = ZaloUi.px(activity, 10);
        card.addView(divider, divLp);

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout feed = new LinearLayout(activity);
        feed.setOrientation(LinearLayout.VERTICAL);

        SimpleDateFormat fmt = new SimpleDateFormat("HH:mm dd/MM", Locale.getDefault());
        if (records.isEmpty()) {
            TextView empty = ZaloUi.text(activity,
                vi ? "Chưa có tin nhắn nào trong bộ nhớ cục bộ của hội thoại này."
                    : "No locally cached messages available for this conversation yet.", dark);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            empty.setTextColor(ZaloUi.secondaryText(dark));
            empty.setPadding(0, ZaloUi.px(activity, 20), 0, ZaloUi.px(activity, 20));
            empty.setGravity(Gravity.CENTER);
            feed.addView(empty);
        } else {
            for (ChatExporter.Record rec : records) {
                LinearLayout bubbleWrap = new LinearLayout(activity);
                bubbleWrap.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams wrapLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                wrapLp.bottomMargin = ZaloUi.px(activity, 8);

                LinearLayout bubble = new LinearLayout(activity);
                bubble.setOrientation(LinearLayout.VERTICAL);
                bubble.setPadding(ZaloUi.px(activity, 12), ZaloUi.px(activity, 8),
                    ZaloUi.px(activity, 12), ZaloUi.px(activity, 8));
                GradientDrawable bBg = new GradientDrawable();
                bBg.setCornerRadius(ZaloUi.px(activity, 14));
                if (rec.outgoing) {
                    bBg.setColor(dark ? 0xFF17458F : 0xFFD9EBFF);
                } else {
                    bBg.setColor(dark ? 0xFF202736 : 0xFFF0F3F8);
                }
                bubble.setBackground(bBg);

                String who = rec.sender.isEmpty() ? (rec.outgoing ? (vi ? "Tôi" : "Me") : displayTitle) : rec.sender;
                String timeStr = rec.timestamp > 0L ? fmt.format(new Date(rec.timestamp)) : "";
                TextView meta = ZaloUi.text(activity, timeStr.isEmpty() ? who : (who + " \u00b7 " + timeStr), dark);
                meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
                meta.setTextColor(dark ? 0xB3DCE6F8 : 0x991E2A3B);
                bubble.addView(meta);

                TextView msgTxt = ZaloUi.text(activity, rec.body, dark);
                msgTxt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                msgTxt.setTextColor(dark ? 0xFFF3F6FC : 0xFF121824);
                msgTxt.setTextIsSelectable(true);
                bubble.addView(msgTxt);

                LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                bLp.gravity = rec.outgoing ? Gravity.END : Gravity.START;
                bubbleWrap.addView(bubble, bLp);
                feed.addView(bubbleWrap, wrapLp);
            }
        }
        scroll.addView(feed);
        int maxH = Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.50f);
        card.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, maxH));
        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));

        // Bottom quick actions
        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actLp.topMargin = ZaloUi.px(activity, 12);

        String latestText = formatLatestForCopy(records);
        TextView copyBtn = pillButton(activity, vi ? "Chép tin cuối" : "Copy latest", dark, false);
        copyBtn.setEnabled(!latestText.isEmpty());
        copyBtn.setAlpha(latestText.isEmpty() ? 0.45f : 1f);
        copyBtn.setOnClickListener(v -> {
            if (!active(activity, account, convId, authenticated, paused)) { dialog.dismiss(); return; }
            if (!latestText.isEmpty()) {
                ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm == null) return;
                ClipData clip = ClipData.newPlainText("ZaloPeek", latestText);
                android.os.PersistableBundle extras = new android.os.PersistableBundle();
                extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                clip.getDescription().setExtras(extras);
                try { cm.setPrimaryClip(clip); } catch (RuntimeException unavailable) { return; }
                Toast.makeText(activity, vi ? "Đã chép tin nhắn mới nhất" : "Copied latest message", Toast.LENGTH_SHORT).show();
            }
        });
        LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        b1.rightMargin = ZaloUi.px(activity, 8);
        actions.addView(copyBtn, b1);

        TextView markReadBtn = pillButton(activity, vi ? "Gửi đã xem…" : "Send seen…", dark, false);
        markReadBtn.setOnClickListener(v -> {
            dialog.dismiss();
            if (!active(activity, account, convId, authenticated, paused)) return;
            confirmReceipt(activity, vi, () -> active(activity, account, convId, authenticated, paused),
                () -> MarkAsRead.confirmedPeekReceipt(activity.getApplicationContext(), convId, account));
        });
        LinearLayout.LayoutParams b2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        b2.rightMargin = ZaloUi.px(activity, 8);
        actions.addView(markReadBtn, b2);

        TextView doneBtn = pillButton(activity, vi ? "Đóng" : "Close", dark, true);
        doneBtn.setOnClickListener(v -> dialog.dismiss());
        actions.addView(doneBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.8f));
        card.addView(actions, actLp);

        dialog.setContentView(card);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.92f);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
        android.app.Application.ActivityLifecycleCallbacks lifecycle = new android.app.Application.ActivityLifecycleCallbacks() {
            public void onActivityPaused(Activity a) { if (activity == a) dialog.dismiss(); }
            public void onActivityDestroyed(Activity a) { if (activity == a) dialog.dismiss(); }
            public void onActivityCreated(Activity a, android.os.Bundle b) {}
            public void onActivityStarted(Activity a) {}
            public void onActivityResumed(Activity a) {}
            public void onActivityStopped(Activity a) {}
            public void onActivitySaveInstanceState(Activity a, android.os.Bundle b) {}
        };
        activity.getApplication().registerActivityLifecycleCallbacks(lifecycle);
        dialog.setOnDismissListener(d -> activity.getApplication().unregisterActivityLifecycleCallbacks(lifecycle));
    }

    static void confirmReceipt(Activity activity, boolean vi, java.util.function.BooleanSupplier current, Runnable send) {
        if (!current.getAsBoolean()) return;
        java.util.concurrent.atomic.AtomicBoolean handled = new java.util.concurrent.atomic.AtomicBoolean();
        new android.app.AlertDialog.Builder(activity)
            .setTitle(vi ? "Gửi trạng thái đã xem?" : "Send read receipt?")
            .setMessage(vi ? "Người khác có thể biết bạn đã đọc, kể cả khi đang ẩn Đã xem."
                : "Others may see that you read this chat even when read receipts are hidden.")
            .setNegativeButton(android.R.string.cancel, (d, which) -> handled.set(true))
            .setOnCancelListener(d -> handled.set(true))
            .setPositiveButton(vi ? "Gửi" : "Send", (d, which) -> {
                if (handled.compareAndSet(false, true) && current.getAsBoolean()) send.run();
            }).show();
    }

    private static TextView pillButton(Activity activity, String label, boolean dark, boolean primary) {
        TextView btn = ZaloUi.text(activity, label, dark);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(true);
        btn.setPadding(ZaloUi.px(activity, 10), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 10), ZaloUi.px(activity, 10));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(activity, 12));
        if (primary) {
            bg.setColor(ZaloUi.accentColor(dark));
            btn.setTextColor(Color.WHITE);
        } else {
            bg.setColor(dark ? 0xFF232B3D : 0xFFEBF0F8);
            btn.setTextColor(dark ? 0xFFE8EFFC : 0xFF152033);
        }
        btn.setBackground(bg);
        return btn;
    }
}
