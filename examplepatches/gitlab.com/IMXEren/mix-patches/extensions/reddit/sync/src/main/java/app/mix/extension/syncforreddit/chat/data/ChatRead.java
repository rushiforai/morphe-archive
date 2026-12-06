/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.data;

import android.content.Context;
import android.content.SharedPreferences;

import app.mix.extension.syncforreddit.CurrentAccount;
import app.mix.extension.syncforreddit.chat.ui.ChatBadges;

/** Per-account read marks, so an unread badge survives restarts without asking the network. */
public final class ChatRead {
    private static final String STORE = "mix_chat_read";

    private ChatRead() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
    }

    public static long lastRead(Context context, String account, String roomId) {
        return prefs(context).getLong(key(account, roomId), 0);
    }

    /**
     * Unread weight for a room. The homeserver counter wins; otherwise anything newer than the local
     * read mark is unread, and a room seen for the first time is seeded as read so an install does not
     * turn the whole history into badges.
     */
    public static int unread(Context context, String account, ChatRepository.Room room) {
        // A request has no messages to read until it is accepted.
        if (room.isRequest()) return 0;
        if (room.unread > 0) return room.unread;
        String key = key(account, room.id);
        SharedPreferences prefs = prefs(context);
        if (!prefs.contains(key)) {
            if (room.timestamp > 0) prefs.edit().putLong(key, room.timestamp).apply();
            return 0;
        }
        // The user's own message is never unread.
        if (room.sender != null && room.sender.equalsIgnoreCase(account)) return 0;
        return room.timestamp > prefs.getLong(key, 0) ? 1 : 0;
    }

    /**
     * Whether an open request is still to be looked at: it counts and is highlighted until it is opened,
     * and again when a newer message arrives. Opening it doesn't answer it, so it stays open.
     */
    public static boolean newRequest(Context context, String account, ChatRepository.Room room) {
        if (!room.isOpenRequest()) return false;
        // Some requests arrive without a time, so a request never looked at counts whatever its time.
        String key = key(account, room.id);
        SharedPreferences prefs = prefs(context);
        return !prefs.contains(key) || room.timestamp > prefs.getLong(key, 0);
    }

    /** [roomId] was accepted without opening it, so its messages count as unread until it is opened. */
    public static void markUnseen(Context context, String account, String roomId) {
        prefs(context).edit().putLong(key(account, roomId), 0).apply();
    }

    public static void markRead(Context context, String account, String roomId, long timestamp) {
        if (timestamp <= 0) return;
        prefs(context).edit().putLong(key(account, roomId), timestamp).apply();
        // The saved chat keeps the server's count until the list reloads, and that count wins above.
        Context app = context.getApplicationContext();
        new Thread(() -> {
            ChatRepository.Room saved = ChatStore.room(account, roomId);
            if (saved != null && saved.unread > 0) ChatStore.put(account, saved.changed(null, 0, account));
            if (account != null && account.equalsIgnoreCase(CurrentAccount.name())) ChatBadges.load(app);
        }, "MixChatRead").start();
    }

    private static String key(String account, String roomId) {
        return (account == null ? "" : account.toLowerCase(java.util.Locale.ROOT)) + '|' + roomId;
    }
}
