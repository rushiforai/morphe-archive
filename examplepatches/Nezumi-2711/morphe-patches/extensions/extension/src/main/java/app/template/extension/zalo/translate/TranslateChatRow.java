package app.template.extension.zalo.translate;

import android.app.Activity;
import android.content.Context;

import java.util.List;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.ChatInfoRows;
import app.template.extension.zalo.lock.ChatLock;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;
import app.template.extension.zalo.update.UpdateChecker;

/** The "Auto-translate with Google" switch in a conversation's ChatInfo list, shown while the main switch is on. */
public final class TranslateChatRow {
    private TranslateChatRow() { }

    private static final Patch PATCH = TranslateSettings.PATCH;
    private static final String TAG = "TranslateChatRow";
    /** ChatInfo row id; native ids stay below 100, 0x4e7a..0x4e80 are taken by the other Nezumi rows. */
    static final int ROW_ID = 0x4e81;

    private static final int TYPE_MY_DOCUMENTS = 4;

    /** Called through the shared ChatInfo rows registry when the patch is applied. */
    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override
            public Patch patch() {
                return PATCH;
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
                return toggle(chat);
            }
        });
    }

    /** ChatInfo list builder thread. */
    private static void addRow(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
        Context context = ZaloEnv.appContext(PATCH);
        if (context == null || !TranslateSettings.isOn(context) || chat.uid == null || chat.uid.isEmpty()
            || chat.type == TYPE_MY_DOCUMENTS) return;
        boolean vi = ZaloEnv.isVietnamese(PATCH, context);
        String pkg = context.getPackageName();
        int icon = context.getResources().getIdentifier("zds_ic_translator_line_24", "drawable", pkg);
        int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
        rows.add(new ChatInfoRows.Row(ROW_ID, icon, tint, vi ? "Tự động dịch bằng Google" : "Auto-translate with Google",
            (vi ? "Dịch sang: " : "Translates into ") + TranslateSettings.languageName(TranslateSettings.target(context, chat.uid), vi),
            TranslateSettings.isChatOn(context, chat.uid)));
    }

    /** Main thread. True when the switch changed right away. */
    private static boolean toggle(ChatInfoRows.Chat chat) {
        try {
            Context context = ZaloEnv.appContext(PATCH);
            if (context == null) return false;
            if (TranslateSettings.isChatOn(context, chat.uid)) {
                TranslateSettings.setChatOn(context, chat.uid, false);
                return true;
            }
            boolean encrypted = TranslateBridge.isEndToEndEncrypted(chat.uid);
            if (!encrypted && !ChatLock.isLocked(chat.uid) && TranslateSettings.hasConsented(context)) {
                turnOn(context, chat);
                return true;
            }
            Activity activity = UpdateChecker.resumedActivity();
            if (activity == null) {
                NezumiLog.w(PATCH, TAG, "no activity to ask on");
                return true;
            }
            boolean vi = ZaloEnv.isVietnamese(PATCH, activity);
            String sent = vi ? "Tin nhắn người khác gửi trong cuộc trò chuyện này sẽ được gửi tới Google để dịch."
                : "Messages others send in this chat will be sent to Google for translation.";
            String extra = encrypted ? (vi ? " Cuộc trò chuyện này được mã hóa đầu cuối; Google sẽ đọc được nội dung cần dịch."
                    : " This chat is end-to-end encrypted; Google will be able to read what it translates.")
                : ChatLock.isLocked(chat.uid) ? (vi ? " Đây là cuộc trò chuyện bạn đã khóa." : " This is a chat you locked.") : "";
            ZaloUi.confirm(activity, ZaloUi.isDarkMode(activity), vi ? "Tự động dịch bằng Google?" : "Auto-translate with Google?",
                sent + extra, vi ? "Hủy" : "Cancel", vi ? "Bật" : "Turn on", chat::refresh, () -> {
                    turnOn(context, chat);
                    chat.refresh();
                });
            return false;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.w(PATCH, TAG, "unable to change auto-translation", failure);
            return true;
        }
    }

    private static void turnOn(Context context, ChatInfoRows.Chat chat) {
        TranslateSettings.setChatOn(context, chat.uid, true);
        MessageTranslator.forgetOpenedChat();
    }
}
