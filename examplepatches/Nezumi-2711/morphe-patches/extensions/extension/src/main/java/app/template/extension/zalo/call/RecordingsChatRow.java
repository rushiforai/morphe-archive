package app.template.extension.zalo.call;

import android.app.Activity;
import android.content.Context;

import java.util.List;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.ChatInfoRows;
import app.template.extension.zalo.lock.ChatLock;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.update.UpdateChecker;

/** The "Call recordings" row in a conversation's ChatInfo list, only while the conversation has recordings. */
public final class RecordingsChatRow {
    private RecordingsChatRow() { }

    /** ChatInfo row id; native ids stay below 100, 0x4e7a..0x4e82 are taken by the other Nezumi rows. */
    private static final int ROW_ID = 0x4e83;

    /** Called through the shared ChatInfo rows registry when the patch is applied. */
    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override
            public Patch patch() {
                return Patch.CALL_RECORDING;
            }

            @Override
            public int[] ids() {
                return new int[] { ROW_ID };
            }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
                if (context == null) return;
                // shortcut: one provider query per recording of this chat, batch them if a chat gets several hundred.
                int count = RecordingIndex.available(context, ZaloEnv.currentAccount(Patch.CALL_RECORDING), chat.uid).size();
                if (count == 0) return;
                boolean vi = ZaloEnv.isVietnamese(Patch.CALL_RECORDING, context);
                String pkg = context.getPackageName();
                int icon = context.getResources().getIdentifier("zds_ic_mic_line_24", "drawable", pkg);
                int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
                rows.add(new ChatInfoRows.Row(ROW_ID, icon, tint,
                    (vi ? "Bản ghi cuộc gọi (" : "Call recordings (") + count + ")", "", null));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                Activity activity = UpdateChecker.resumedActivity();
                if (activity != null) {
                    ChatLock.requireAuth(activity, chat.uid, () -> RecordingsPage.show(activity, chat), null);
                }
                return false;
            }
        });
    }
}
