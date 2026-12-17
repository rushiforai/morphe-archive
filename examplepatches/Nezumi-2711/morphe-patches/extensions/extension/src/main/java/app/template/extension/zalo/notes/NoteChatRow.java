package app.template.extension.zalo.notes;

import android.content.Context;

import java.util.List;

import app.template.extension.zalo.buglog.Hits;
import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.ChatInfoRows;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * The "Private note" row in a conversation's ChatInfo list, for every chat type the list covers (users,
 * groups and communities, official accounts, My Documents, disbanded groups). The subtitle is a one-line
 * preview of the note, or a hint to add one; tapping opens {@link NoteEditor}.
 */
public final class NoteChatRow {
    private NoteChatRow() { }

    private static final String TAG = "NoteChatRow";
    /** ChatInfo row id; native ids stay below 100, 0x4e7a..0x4e7f are taken by the other Nezumi rows. */
    static final int ROW_ID = 0x4e80;

    /** Called through the shared ChatInfo rows registry when the Conversation notes patch is applied. */
    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override
            public Patch patch() {
                return Patch.CONVERSATION_NOTES;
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
                open(chat);
                return false;
            }
        });
    }

    /** ChatInfo list builder thread. */
    private static void addRow(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
        Context context = ZaloEnv.appContext(Patch.CONVERSATION_NOTES);
        String key = ConversationNotes.keyFor(chat.uid);
        if (context == null || key == null) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.CONVERSATION_NOTES, context);
        Note note = ConversationNotes.get(context, key);
        String preview = note == null ? "" : NotePreview.oneLine(note.text);
        String subtitle = preview.isEmpty() ? (vi ? "Thêm ghi chú" : "Add a note") : preview;
        String pkg = context.getPackageName();
        int icon = context.getResources().getIdentifier("zds_ic_note_line_24", "drawable", pkg);
        int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
        rows.add(new ChatInfoRows.Row(ROW_ID, icon, tint, vi ? "Ghi chú riêng" : "Private note", subtitle, null));
    }

    /** Main thread. */
    private static void open(ChatInfoRows.Chat chat) {
        try {
            Hits.conversationNotes();
            NoteEditor.show(NoteScreen.topActivity(), chat.uid, chat.name(), chat::refresh);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.w(Patch.CONVERSATION_NOTES, TAG, "unable to open the note", failure);
        }
    }
}
