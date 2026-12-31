package app.template.extension.zalo.chat;

import android.app.Activity;
import android.content.Context;

import java.util.List;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;
import app.template.extension.zalo.update.UpdateChecker;

/** "Default reaction" in a chat's options: picks the emoji a double tap sends in that chat. */
public final class ReactionChatRow {
    private ReactionChatRow() { }

    /** ChatInfo row id; native ids stay below 100, 0x4e7a..0x4e83 are taken by the other Nezumi rows. */
    private static final int ROW_ID = 0x4e84;

    /** Called through the shared ChatInfo rows registry when the patch is applied. */
    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override
            public Patch patch() {
                return Patch.CHAT_REACTION_PICKER;
            }

            @Override
            public int[] ids() {
                return new int[] { ROW_ID };
            }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                Context context = ZaloEnv.appContext(Patch.CHAT_REACTION_PICKER);
                if (context == null) return;
                boolean vi = ZaloEnv.isVietnamese(Patch.CHAT_REACTION_PICKER, context);
                String pkg = context.getPackageName();
                int icon = context.getResources().getIdentifier("zds_ic_face_smile_line_24", "drawable", pkg);
                int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
                rows.add(new ChatInfoRows.Row(ROW_ID, icon, tint, title(vi),
                    vi ? "Gửi khi nhấn đúp vào tin nhắn" : "Sent by a double tap on a message", null));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                Activity activity = UpdateChecker.resumedActivity();
                if (activity == null) return false;
                boolean vi = ZaloEnv.isVietnamese(Patch.CHAT_REACTION_PICKER, activity);
                ReactionGridDialog.show(activity, ZaloUi.isDarkMode(activity), vi, title(vi), chat.uid);
                return false;
            }
        });
    }

    private static String title(boolean vi) {
        return vi ? "Biểu tượng cảm xúc mặc định" : "Default reaction";
    }
}
