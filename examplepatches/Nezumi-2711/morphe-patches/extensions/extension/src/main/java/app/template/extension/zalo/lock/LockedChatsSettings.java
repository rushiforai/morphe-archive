package app.template.extension.zalo.lock;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Map;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.SearchIndex;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * The "Locked chats" section of Nezumi's Settings: the grace period (how long a chat stays unlocked after
 * the app was out of sight) and the list of locked chats. Removing a lock asks for authentication.
 */
public final class LockedChatsSettings {
    private LockedChatsSettings() { }

    private static final String TAG = "LockedChatsSettings";

    public static void addRows(LinearLayout list, Context context, boolean dark, boolean vi) {
        try {
            build(list, context, dark, vi);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.e(Patch.LOCK_CHATS, TAG, "settings section failed", failure);
        }
    }

    private static String graceLabel(int minutes, boolean vi) {
        if (minutes <= 0) return vi ? "Ngay khi rời ứng dụng" : "As soon as the app is left";
        return vi ? minutes + " phút" : minutes + (minutes == 1 ? " minute" : " minutes");
    }

    private static void build(LinearLayout list, Context context, boolean dark, boolean vi) {
        // The rows close the Chat page, so they need a heading of their own.
        ZaloUi.addGroup(list, context, vi ? "Khóa cuộc trò chuyện" : "Locked chats", dark);

        // Grace period.
        SearchIndex.Entry graceEntry = SearchIndex.of("locked_grace");
        String graceTitle = graceEntry.title(vi);
        View grace = SearchIndex.row(context, graceEntry, true, dark);
        TextView graceText = ZaloUi.rowTitle(grace);
        Runnable graceNote = () -> ZaloUi.setRowNote(graceText, graceTitle, graceLabel(ChatLock.graceMinutes(), vi),
            ZaloUi.secondaryText(dark));
        grace.setOnClickListener(view -> {
            int[] options = UnlockSession.GRACE_MINUTES;
            String[] labels = new String[options.length];
            int selected = 0;
            for (int index = 0; index < options.length; index++) {
                labels[index] = graceLabel(options[index], vi);
                if (options[index] == ChatLock.graceMinutes()) selected = index;
            }
            LockChoiceDialog.show(context, dark, graceTitle, vi
                ? "Sau khi mở khóa, cuộc trò chuyện vẫn mở trong khoảng này kể từ lúc rời ứng dụng hoặc tắt màn hình."
                : "After unlocking, a chat stays unlocked for this long after you leave the app or the screen turns off.",
                labels, selected, index -> {
                    ChatLock.setGraceMinutes(options[index]);
                    graceNote.run();
                });
        });
        list.addView(grace);
        graceNote.run();

        // Locked chats.
        Map<String, Integer> locked = ChatLock.all();
        View empty = ZaloUi.row(context, vi ? "Chưa có cuộc trò chuyện nào bị khóa" : "No locked chats",
            ZaloUi.icon(context, "lock", dark), false, dark, null);
        empty.setVisibility(locked.isEmpty() ? View.VISIBLE : View.GONE);
        for (Map.Entry<String, Integer> entry : locked.entrySet()) {
            list.addView(chatRow(list, empty, context, dark, vi, entry.getKey(), entry.getValue()));
        }
        list.addView(empty);
    }

    private static View chatRow(LinearLayout list, View empty, Context context, boolean dark, boolean vi, String id, int mode) {
        String name = ChatLock.displayName(id);
        String title = name != null ? name : (vi ? "Cuộc trò chuyện " : "Chat ") + id;
        View row = ZaloUi.row(context, title, ZaloUi.icon(context, "lock", dark), false, dark, null);
        ZaloUi.setRowNote(ZaloUi.rowTitle(row), title, LockChatRow.modeLabel(mode, vi), ZaloUi.secondaryText(dark));
        row.setOnClickListener(view -> {
            Activity activity = ChatLock.topActivity();
            Context host = activity != null ? activity : context;
            ZaloUi.confirm(host, dark, vi ? "Gỡ khóa cuộc trò chuyện?" : "Remove lock?",
                vi ? "Cần xác thực để gỡ khóa của " + title + "." : "You need to authenticate to remove the lock of " + title + ".",
                vi ? "Hủy" : "Cancel", vi ? "Gỡ khóa" : "Remove", () -> { },
                () -> LockAuth.authenticate(activity, ChatLock.title(host), () -> {
                    ChatLock.setMode(id, LockStore.OFF);
                    list.removeView(row);
                    if (ChatLock.all().isEmpty()) empty.setVisibility(View.VISIBLE);
                }, null));
        });
        return row;
    }
}
