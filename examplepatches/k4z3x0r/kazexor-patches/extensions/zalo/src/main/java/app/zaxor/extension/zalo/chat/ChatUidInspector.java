/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ChatUidInspector.java
// Java / Android API 26+ / Clean-room Inspect & Copy Conversation UID / Group ID row in ChatInfo

package app.zaxor.extension.zalo.chat;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.widget.Toast;

import java.util.List;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Adds a clean, read-only "Inspect / Copy UID" row in Zalo's Chat Info screen so power users can
 * copy the exact user UID, Official Account ID, or Group ID ({@code group_<id>}) with one tap.
 */
public final class ChatUidInspector {
    public static final int CHAT_INFO_ROW_ID = 0x4e8b;

    private ChatUidInspector() { }

    /** Pure helper formatting a conversation ID into human-readable type + value label (unit-tested). */
    public static String formatUidSubtitle(String rawUid, int chatType, boolean vietnamese) {
        if (rawUid == null || rawUid.trim().isEmpty()) return "";
        String uid = rawUid.trim();
        if (uid.startsWith("group_")) {
            String numeric = uid.substring("group_".length());
            return (vietnamese ? "ID Nhóm: " : "Group ID: ") + numeric + " (" + uid + ")";
        }
        if (chatType == 3) {
            return (vietnamese ? "ID OA: " : "OA ID: ") + uid;
        }
        if (chatType == 4 || "204278670".equals(uid)) {
            return (vietnamese ? "Cloud của tôi: " : "My Cloud: ") + uid;
        }
        return "UID: " + uid;
    }

    /** Pure helper returning the cleanest copyable ID string (strips {@code group_} prefix if present? keeps full raw UID for precision). */
    public static String copyableUid(String rawUid) {
        if (rawUid == null) return "";
        return rawUid.trim();
    }

    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override public Patch patch() { return Patch.CORE; }
            @Override public int[] ids() { return new int[] { CHAT_INFO_ROW_ID }; }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                if (chat == null || chat.uid == null || chat.uid.trim().isEmpty()) return;
                Context context = ZaloEnv.appContext(Patch.CORE);
                if (context == null) return;
                boolean vi = ZaloEnv.isVietnamese(Patch.CORE, context);
                String pkg = context.getPackageName();
                int icon = MessageMenuRegistry.resolveDrawableId(context,
                    "zds_ic_info_circle_line_24", "zds_ic_copy_line_24");
                int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
                rows.add(new ChatInfoRows.Row(
                    CHAT_INFO_ROW_ID,
                    icon,
                    tint,
                    vi ? "Sao chép UID hội thoại" : "Inspect & copy UID",
                    formatUidSubtitle(chat.uid, chat.type, vi),
                    null
                ));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                if (chat == null || chat.uid == null || chat.uid.trim().isEmpty()) return false;
                Context context = ZaloEnv.appContext(Patch.CORE);
                if (context == null) return false;
                String uid = copyableUid(chat.uid);
                ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("ZaloUID", uid));
                }
                boolean vi = ZaloEnv.isVietnamese(Patch.CORE, context);
                Toast.makeText(context,
                    (vi ? "Đã chép UID: " : "Copied UID: ") + uid,
                    Toast.LENGTH_SHORT).show();
                return false;
            }
        });
    }
}
