package app.template.extension.zalo.lock;

import android.app.Activity;
import android.content.Context;

import java.util.List;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.ChatInfoRows;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * The "Lock chat" row in a conversation's ChatInfo list (users and groups; not OA, My Documents or
 * disbanded groups). The subtitle shows the current mode; tapping opens a dialog with Off / Share sheet
 * only / Always. Enabling needs a secure screen lock on the device; changing or turning off an existing lock
 * asks for authentication first.
 */
public final class LockChatRow {
    private LockChatRow() { }

    private static final String TAG = "LockChatRow";
    /** ChatInfo row id; native ids stay below 100, chat heads 0x4e7a, Mute @All 0x4e7b, Chat File Keeper 0x4e7c, Pin to share sheet 0x4e7d. */
    static final int ROW_ID = 0x4e7e;

    private static final int TYPE_OFFICIAL_ACCOUNT = 3;
    private static final int TYPE_MY_DOCUMENTS = 4;
    private static final int TYPE_DISBANDED_GROUP = 6;

    /** Called through the shared ChatInfo rows registry when the Lock chats patch is applied. */
    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override
            public Patch patch() {
                return Patch.LOCK_CHATS;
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
                choose(chat);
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
        Context context = ZaloEnv.appContext(Patch.LOCK_CHATS);
        if (context == null || !shownFor(chat)) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.LOCK_CHATS, context);
        String pkg = context.getPackageName();
        int icon = context.getResources().getIdentifier("zds_ic_lock_line_24", "drawable", pkg);
        int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
        rows.add(new ChatInfoRows.Row(ROW_ID, icon, tint, vi ? "Khóa cuộc trò chuyện" : "Lock chat",
            modeLabel(ChatLock.mode(chat.uid), vi), null));
    }

    static String modeLabel(int mode, boolean vi) {
        switch (mode) {
            case LockStore.SHARE_ONLY:
                return vi ? "Chỉ khi chia sẻ" : "Share sheet only";
            case LockStore.ALWAYS:
                return vi ? "Luôn khóa" : "Always";
            default:
                return vi ? "Tắt" : "Off";
        }
    }

    /** Main thread: authenticate when the chat is already locked, then pick a mode. */
    private static void choose(ChatInfoRows.Chat chat) {
        try {
            Activity activity = ChatLock.topActivity();
            Context context = activity != null ? activity : ZaloEnv.appContext(Patch.LOCK_CHATS);
            if (context == null || !shownFor(chat)) return;
            if (ChatLock.isLocked(chat.uid)) {
                // Always asks, even when the chat is unlocked for this session.
                LockAuth.authenticate(activity, ChatLock.title(activity), () -> showDialog(chat), null);
            } else {
                showDialog(chat);
            }
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.w(Patch.LOCK_CHATS, TAG, "unable to change the chat lock", failure);
        }
    }

    private static void showDialog(ChatInfoRows.Chat chat) {
        Activity activity = ChatLock.topActivity();
        if (activity == null) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.LOCK_CHATS, activity);
        boolean dark = ZaloUi.isDarkMode(activity);
        int[] modes = { LockStore.OFF, LockStore.SHARE_ONLY, LockStore.ALWAYS };
        String[] labels = { modeLabel(LockStore.OFF, vi), modeLabel(LockStore.SHARE_ONLY, vi), modeLabel(LockStore.ALWAYS, vi) };
        String note = vi
            ? "Chỉ khi chia sẻ: chọn cuộc trò chuyện này làm nơi nhận khi chia sẻ cần xác thực. "
                + "Luôn khóa: mở cuộc trò chuyện cần xác thực bằng vân tay hoặc khóa màn hình."
            : "Share sheet only: choosing this chat as a share target needs authentication. "
                + "Always: opening the chat needs your fingerprint or screen lock.";
        int current = ChatLock.mode(chat.uid);
        int selected = 0;
        for (int index = 0; index < modes.length; index++) {
            if (modes[index] == current) selected = index;
        }
        LockChoiceDialog.show(activity, dark, vi ? "Khóa cuộc trò chuyện" : "Lock chat", note, labels, selected, index -> {
            int mode = modes[index];
            if (mode == current) return;
            if (mode != LockStore.OFF && !LockAuth.isDeviceSecure(activity)) {
                ChatLock.toast(activity, vi ? "Cần đặt khóa màn hình (mã PIN, hình mở khóa hoặc mật khẩu) để dùng tính năng này"
                    : "Set a screen lock (PIN, pattern or password) to use this feature");
                return;
            }
            ChatLock.setMode(chat.uid, mode);
            NezumiLog.i(Patch.LOCK_CHATS, TAG, "chat lock mode set to " + mode);
            chat.refresh();
        });
    }
}
