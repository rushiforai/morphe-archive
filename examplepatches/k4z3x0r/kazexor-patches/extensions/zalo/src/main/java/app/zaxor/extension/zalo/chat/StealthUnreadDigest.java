/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Clean-room Stealth Unread Digest (Zero Read Receipts).
 *
 * <p>Captures an in-memory read-only snapshot of unread conversations observed in Zalo's Messages
 * list and displays them in a single glanceable digest sheet. Tapping any unread item opens
 * {@link ChatPeekPreview#showPeek(Context, String, String)} directly from Zalo's local cache
 * without opening {@code ChatView} or sending any outbound {@code Seen} receipt.
 */
public final class StealthUnreadDigest {
    public static final int MAX_SNAPSHOT_ENTRIES = 60;

    private static volatile List<UnreadEntry> latestSnapshot = Collections.emptyList();

    private StealthUnreadDigest() { }

    public static final class UnreadEntry {
        public final String convId;
        public final String title;
        public final boolean group;
        public final boolean stranger;

        public UnreadEntry(String convId, String title, boolean group, boolean stranger) {
            this.convId = convId == null ? "" : convId.trim();
            this.title = (title == null || title.trim().isEmpty()) ? this.convId : title.trim();
            this.group = group;
            this.stranger = stranger;
        }
    }

    /** Replaces the in-memory unread snapshot with a bounded, deduplicated immutable list. */
    public static void updateSnapshot(List<UnreadEntry> raw) {
        latestSnapshot = sanitizeSnapshot(raw);
    }

    /** Returns the latest in-memory unread snapshot (never null). */
    public static List<UnreadEntry> snapshot() {
        return latestSnapshot;
    }

    /** Pure deduplicator & capper for unit tests and runtime snapshot updates. */
    public static List<UnreadEntry> sanitizeSnapshot(List<UnreadEntry> raw) {
        if (raw == null || raw.isEmpty()) return Collections.emptyList();
        Map<String, UnreadEntry> dedup = new LinkedHashMap<>();
        for (UnreadEntry e : raw) {
            if (e == null || e.convId.isEmpty()) continue;
            if (!dedup.containsKey(e.convId)) {
                dedup.put(e.convId, e);
                if (dedup.size() >= MAX_SNAPSHOT_ENTRIES) break;
            }
        }
        return Collections.unmodifiableList(new ArrayList<>(dedup.values()));
    }

    /** Pure plain-text digest summary formatter for 1-tap clipboard copy. */
    public static String formatDigestText(List<UnreadEntry> entries, boolean vi) {
        if (entries == null || entries.isEmpty()) {
            return vi ? "Không có hội thoại chưa đọc nào." : "No unread conversations.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(vi
            ? ("Tóm tắt chưa đọc (" + entries.size() + " hội thoại — 0 báo Đã xem):\n")
            : ("Stealth Unread Digest (" + entries.size() + " chats — No Seen):\n"));
        for (int i = 0; i < entries.size(); i++) {
            UnreadEntry e = entries.get(i);
            String badge = e.group ? (vi ? "[Nhóm] " : "[Group] ")
                : (e.stranger ? (vi ? "[Người lạ] " : "[Stranger] ") : "");
            sb.append(i + 1).append(". ").append(badge).append(e.title).append('\n');
        }
        return sb.toString().trim();
    }

    /** Opens the full-screen Zaxor Stealth Unread Digest viewer. */
    public static void show(Context context, boolean darkMode, boolean vi) {
        if (context == null) return;
        Dialog page = ZaloUi.page(context,
            vi ? "Tóm tắt tin chưa đọc ẩn danh" : "Stealth Unread Digest", darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");
        if (list == null) return;

        List<UnreadEntry> entries = new ArrayList<>();
        boolean lockChats = BiometricLock.locksChats(context);
        for (UnreadEntry e : latestSnapshot) {
            if (lockChats && BiometricLock.isChatLocked(context, e.convId)) continue;
            entries.add(e);
        }

        TextView intro = new TextView(context);
        intro.setText(vi
            ? "Chạm vào bất kỳ hội thoại chưa đọc nào để đọc trộm 12 tin gần nhất từ bộ nhớ đệm — tuyệt đối không gửi trạng thái 'Đã xem'."
            : "Tap any unread conversation to peek its latest 12 cached messages silently without dispatching any Seen receipt.");
        intro.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        intro.setTextColor(ZaloUi.secondaryText(darkMode));
        intro.setPadding(ZaloUi.px(context, 16), ZaloUi.px(context, 10), ZaloUi.px(context, 16), ZaloUi.px(context, 10));
        list.addView(intro);

        if (entries.isEmpty()) {
            TextView empty = new TextView(context);
            empty.setText(vi
                ? "Hiện chưa ghi nhận hội thoại chưa đọc nào. Hãy quay lại tab Tin nhắn để làm mới danh sách."
                : "No unread conversations captured yet. Return to the Messages tab to refresh.");
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            empty.setTextColor(ZaloUi.secondaryText(darkMode));
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(ZaloUi.px(context, 24), ZaloUi.px(context, 32), ZaloUi.px(context, 24), ZaloUi.px(context, 32));
            list.addView(empty);
        } else {
            ZaloUi.addGroup(list, context,
                (vi ? "Hội thoại chưa đọc (" : "Unread conversations (") + entries.size() + ")", darkMode);

            LinearLayout box = new LinearLayout(context);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setBackgroundColor(ZaloUi.surface(context, darkMode));
            box.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 8), ZaloUi.px(context, 14), ZaloUi.px(context, 12));

            for (UnreadEntry entry : entries) {
                LinearLayout row = new LinearLayout(context);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(ZaloUi.px(context, 12));
                bg.setColor(darkMode ? 0xFF1E2634 : 0xFFF1F5F9);
                row.setBackground(bg);
                row.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 11), ZaloUi.px(context, 12), ZaloUi.px(context, 11));

                LinearLayout col = new LinearLayout(context);
                col.setOrientation(LinearLayout.VERTICAL);
                TextView name = new TextView(context);
                name.setText(entry.title);
                name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
                name.setTypeface(Typeface.DEFAULT_BOLD);
                name.setTextColor(ZaloUi.primaryText(context, darkMode));
                name.setSingleLine(true);
                name.setEllipsize(TextUtils.TruncateAt.END);
                col.addView(name);

                TextView meta = new TextView(context);
                meta.setText(entry.group
                    ? (vi ? "Nhóm • Chạm để xem trộm" : "Group • Tap to peek silently")
                    : (entry.stranger
                        ? (vi ? "Người lạ • Chạm để xem trộm" : "Stranger • Tap to peek silently")
                        : (vi ? "Cá nhân • Chạm để xem trộm" : "Direct • Tap to peek silently")));
                meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                meta.setTextColor(ZaloUi.secondaryText(darkMode));
                col.addView(meta);

                row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView peekPill = new TextView(context);
                peekPill.setText(vi ? "Xem trộm" : "Peek");
                peekPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                peekPill.setTypeface(Typeface.DEFAULT_BOLD);
                peekPill.setTextColor(darkMode ? 0xFF60A5FA : 0xFF0068FF);
                peekPill.setPadding(ZaloUi.px(context, 10), ZaloUi.px(context, 6), ZaloUi.px(context, 10), ZaloUi.px(context, 6));
                GradientDrawable pillBg = new GradientDrawable();
                pillBg.setCornerRadius(ZaloUi.px(context, 14));
                pillBg.setColor(darkMode ? 0xFF17253B : 0xFFEAF2FF);
                peekPill.setBackground(pillBg);
                row.addView(peekPill);

                row.setOnClickListener(v -> ChatPeekPreview.showPeek(context, entry.convId, entry.title));

                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.bottomMargin = ZaloUi.px(context, 8);
                box.addView(row, rlp);
            }

            TextView copyBtn = new TextView(context);
            copyBtn.setText(vi ? "Sao chép danh sách chưa đọc" : "Copy unread digest");
            copyBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            copyBtn.setTypeface(Typeface.DEFAULT_BOLD);
            copyBtn.setTextColor(0xFFFFFFFF);
            copyBtn.setGravity(Gravity.CENTER);
            copyBtn.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 10), ZaloUi.px(context, 14), ZaloUi.px(context, 10));
            GradientDrawable copyBg = new GradientDrawable();
            copyBg.setCornerRadius(ZaloUi.px(context, 10));
            copyBg.setColor(0xFF0068FF);
            copyBtn.setBackground(copyBg);
            copyBtn.setOnClickListener(v -> {
                ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("ZaloUnreadDigest", formatDigestText(entries, vi)));
                    Toast.makeText(context, vi ? "Đã sao chép tóm tắt chưa đọc" : "Copied unread digest",
                        Toast.LENGTH_SHORT).show();
                }
            });
            box.addView(copyBtn);
            list.addView(box);
        }

        page.show();
        if (page.getWindow() != null) {
            page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
    }
}
