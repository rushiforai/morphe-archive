package app.template.extension.zalo.export;

import android.content.Context;

import java.util.List;

import app.template.extension.zalo.buglog.Hits;
import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.ChatInfoRows;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * The "Export chat" row in a conversation's ChatInfo list (users and groups; not OA, My Documents or
 * disbanded groups).
 */
public final class ExportChatRow {
    private ExportChatRow() { }

    private static final String TAG = "ExportChatRow";
    /** ChatInfo row id; native ids stay below 100, 0x4e7a..0x4e7e are taken by the other Nezumi rows. */
    static final int ROW_ID = 0x4e7f;

    private static final int TYPE_GROUP = 2;
    private static final int TYPE_OFFICIAL_ACCOUNT = 3;
    private static final int TYPE_MY_DOCUMENTS = 4;
    private static final int TYPE_DISBANDED_GROUP = 6;

    /** Called through the shared ChatInfo rows registry when the Export chat history patch is applied. */
    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override
            public Patch patch() {
                return Patch.EXPORT_CHAT_HISTORY;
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
                export(chat);
                return false;
            }
        });
    }

    private static boolean shownFor(ChatInfoRows.Chat chat) {
        return chat.uid != null && !chat.uid.isEmpty() && chat.type != TYPE_OFFICIAL_ACCOUNT
            && chat.type != TYPE_MY_DOCUMENTS && chat.type != TYPE_DISBANDED_GROUP;
    }

    /** ChatInfo list builder thread. */
    private static void addRow(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
        Context context = ZaloEnv.appContext(Patch.EXPORT_CHAT_HISTORY);
        if (context == null || !shownFor(chat) || !ChatExport.supported()) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.EXPORT_CHAT_HISTORY, context);
        String pkg = context.getPackageName();
        int icon = context.getResources().getIdentifier("zds_ic_download_line_24", "drawable", pkg);
        int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
        rows.add(new ChatInfoRows.Row(ROW_ID, icon, tint, vi ? "Xuất lịch sử chat" : "Export chat", "", null));
    }

    /** Main thread. */
    private static void export(ChatInfoRows.Chat chat) {
        try {
            if (!shownFor(chat)) return;
            Hits.exportChatHistory();
            String name = chat.name();
            if (name == null || name.trim().isEmpty()) name = chat.uid;
            ChatExport.start(chat.uid, name, chat.type == TYPE_GROUP || chat.uid.startsWith("group_"));
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.w(Patch.EXPORT_CHAT_HISTORY, TAG, "unable to start the export", failure);
        }
    }
}
