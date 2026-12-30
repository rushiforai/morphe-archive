package app.template.extension.zalo.schedule;

import android.app.Activity;
import android.content.Context;

import java.util.List;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.ChatInfoRows;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.update.UpdateChecker;

/** "Scheduled messages (n)" in a chat's options, only while the chat has some. */
public final class ScheduleChatRow {
    private ScheduleChatRow() { }

    /** ChatInfo row id; native ids stay below 100, 0x4e7a..0x4e81 are taken by the other Nezumi rows. */
    private static final int ROW_ID = 0x4e82;

    /** Called through the shared ChatInfo rows registry when the patch is applied. */
    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override
            public Patch patch() {
                return Patch.SCHEDULE_MESSAGES;
            }

            @Override
            public int[] ids() {
                return new int[] { ROW_ID };
            }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                Context context = ZaloEnv.appContext(Patch.SCHEDULE_MESSAGES);
                int count = context == null ? 0 : ScheduleMessages.count(context, chat.uid);
                if (count == 0) return;
                boolean vi = ScheduleMessages.vi(context);
                String pkg = context.getPackageName();
                int icon = context.getResources().getIdentifier("zds_ic_clock_1_line_24", "drawable", pkg);
                int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
                rows.add(new ChatInfoRows.Row(ROW_ID, icon, tint, (vi ? "Tin đã hẹn (" : "Scheduled messages (") + count + ")", "", null));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                Activity activity = UpdateChecker.resumedActivity();
                if (activity != null) SchedulePage.show(activity, chat.uid, chat::refresh);
                return false;
            }
        });
    }
}
