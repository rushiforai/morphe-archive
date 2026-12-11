package app.template.extension.zalo.share;

import android.content.Context;

import java.util.List;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.ChatInfoRows;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * The "Pin to share sheet" switch in a conversation's ChatInfo list (users and groups; not OA, My Documents
 * or disbanded groups). It shows whether the chat is in the share sheet's Pinned section (Zalo's pin or a
 * manual add, unless removed by hand); tapping records the opposite manual choice.
 */
public final class PinnedChatRow {
    private PinnedChatRow() { }

    private static final String TAG = "PinnedChatRow";
    /** ChatInfo row id; native ids stay below 100, chat heads use 0x4e7a, Mute @All 0x4e7b, Chat File Keeper 0x4e7c. */
    static final int ROW_ID = 0x4e7d;

    private static final int TYPE_OFFICIAL_ACCOUNT = 3;
    private static final int TYPE_MY_DOCUMENTS = 4;
    private static final int TYPE_DISBANDED_GROUP = 6;

    /** Called through the shared ChatInfo rows registry when the Share sheet pinned chats patch is applied. */
    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override
            public Patch patch() {
                return Patch.SHARE_SHEET_PINNED_CHATS;
            }

            @Override
            public int[] ids() {
                return new int[] { ROW_ID };
            }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                addRow(chat, rows);
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                toggle(chat);
                return true;
            }
        });
    }

    private static boolean shownFor(ChatInfoRows.Chat chat) {
        return chat.uid != null && !chat.uid.isEmpty() && chat.type != TYPE_OFFICIAL_ACCOUNT
            && chat.type != TYPE_MY_DOCUMENTS && chat.type != TYPE_DISBANDED_GROUP;
    }

    /** ChatInfo list builder thread. */
    private static void addRow(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
        Context context = ZaloEnv.appContext(Patch.SHARE_SHEET_PINNED_CHATS);
        if (context == null || !shownFor(chat)) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.SHARE_SHEET_PINNED_CHATS, context);
        String pkg = context.getPackageName();
        int icon = context.getResources().getIdentifier("zds_ic_pin_line_24", "drawable", pkg);
        int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
        rows.add(new ChatInfoRows.Row(ROW_ID, icon, tint, vi ? "Ghim vào màn hình chia sẻ" : "Pin to share sheet",
            "", ShareSheetPinned.isPinned(context, chat.uid)));
    }

    /** Main thread: flips the effective state (a quick SharedPreferences write); true rebuilds the list. */
    private static void toggle(ChatInfoRows.Chat chat) {
        try {
            Context context = ZaloEnv.appContext(Patch.SHARE_SHEET_PINNED_CHATS);
            if (context == null || !shownFor(chat)) return;
            boolean next = !ShareSheetPinned.isPinned(context, chat.uid);
            ShareSheetPinned.setPinned(context, chat.uid, next);
            NezumiLog.i(Patch.SHARE_SHEET_PINNED_CHATS, TAG, "conversation " + (next ? "pinned to" : "unpinned from")
                + " the share sheet");
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.w(Patch.SHARE_SHEET_PINNED_CHATS, TAG, "unable to change the share sheet pin", failure);
        }
    }
}
