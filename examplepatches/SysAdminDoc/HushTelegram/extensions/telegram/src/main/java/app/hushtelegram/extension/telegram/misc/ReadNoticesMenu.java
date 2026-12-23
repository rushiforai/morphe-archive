/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;

import java.lang.ref.WeakReference;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsLock;

/**
 * Tell me when read, in the menu at the top of a chat (#168). While {@link ReadNotices} covers only
 * picked chats, the item picks this one or takes it back, and its label says which a tap does. A
 * chat that can't get a notification has no item: Saved Messages, bots, channels, and groups while
 * their switch is off.
 */
public final class ReadNoticesMenu {
    private ReadNoticesMenu() {}

    /** The item's number, which Telegram's own menu may never use. It fits the byte Telegram 13.4 keeps it in. */
    static final int ITEM = -78;

    /** Each chat's item, so its label can follow the pick. The chat holds the item itself. Main thread only. */
    private static final Map<Object, WeakReference<Object>> ITEMS = new WeakHashMap<>();

    /** Asked whenever the chat updates its own Translate item, which exists when the chat has a menu at the top. */
    public static void headerMenu(Object chat) {
        try {
            if (chat == null || !ReadNotices.on() || !Settings.READ_NOTICES_PICKED.get() || !hasHeader(chat)) return;
            long self = ReadNotices.telegram.self(account(chat));
            long dialog = dialogId(chat);
            if (self == 0) return;
            if (ITEMS.containsKey(chat)) {
                label(chat, ReadNotices.picked(self).contains(dialog));
                return;
            }
            if (!offered(account(chat), dialog, self)) return;
            Context context = Utils.getContext();
            int icon = context == null ? 0 : context.getResources().getIdentifier("msg_notifications", "drawable", context.getPackageName());
            Object item = addHeaderItem(chat, ITEM, icon, text(ReadNotices.picked(self).contains(dialog)));
            ITEMS.put(chat, new WeakReference<>(item));
            HookStatus.counted(ReadNotices.FAMILY, "tell me when read item added to a chat menu");
        } catch (Throwable failure) {
            HookStatus.threw(ReadNotices.FAMILY, "read notice chat menu", failure);
        }
    }

    /** Whether a pick could do anything in the chat. The chat on screen is one Telegram has loaded. */
    private static boolean offered(int account, long dialog, long self) {
        if (dialog == 0 || dialog == self || (dialog < 0 && !Settings.READ_NOTICES_GROUPS.get())) return false;
        ReadNotices.Chat with = ReadNotices.telegram.chat(account, dialog, false);
        return with != null && !with.left;
    }

    /**
     * Asked first when an item of the chat's menu at the top is chosen.
     *
     * @return true when the choice was ours, so Telegram's own handling is skipped
     */
    public static boolean headerClick(Object delegate, int id) {
        if (id != ITEM) return false;
        try {
            if (SettingsLock.refuses()) return true;
            Object chat = chatOf(delegate);
            long self = chat == null ? 0 : ReadNotices.telegram.self(account(chat));
            long dialog = chat == null ? 0 : dialogId(chat);
            // Read and written in one queued task, so two quick taps don't drop each other's chats.
            boolean queued = self != 0 && dialog != 0 && Utils.runInOrderOnBackgroundThread(() -> {
                Set<Long> chats = new LinkedHashSet<>(ReadNotices.picked(self));
                boolean picked = chats.add(dialog);
                if (!picked) chats.remove(dialog);
                boolean landed = ReadNotices.pick(self, chats);
                Utils.runOnMainThread(() -> done(chat, picked, landed));
            });
            if (!queued) Utils.showToastLong(L10n.t("Couldn't save the chats. Try again in a moment."));
        } catch (Throwable failure) {
            HookStatus.threw(ReadNotices.FAMILY, "read notice chat menu choice", failure);
            Utils.showToastLong(L10n.t("Couldn't save the chats. Try again in a moment."));
        }
        return true;
    }

    private static void done(Object chat, boolean picked, boolean landed) {
        if (!landed) {
            Utils.showToastLong(L10n.t("Couldn't save the chats. Try again in a moment."));
            return;
        }
        try {
            label(chat, picked);
        } catch (Throwable failure) {
            HookStatus.threw(ReadNotices.FAMILY, "read notice chat menu label", failure);
        }
        Utils.showToastShort(picked ? L10n.t("You'll be told when this chat reads your messages.")
                : L10n.t("You won't be told when this chat reads your messages."));
    }

    private static void label(Object chat, boolean picked) {
        WeakReference<Object> held = ITEMS.get(chat);
        Object item = held == null ? null : held.get();
        if (item != null) setHeaderText(item, text(picked));
    }

    static String text(boolean picked) {
        return picked ? L10n.t("Stop telling me when read") : L10n.t("Tell me when read");
    }

    static void resetForTests() {
        ITEMS.clear();
    }

    // Stubs. The patch writes their bodies.

    /** Whether the chat built its menu at the top, read from the Translate item Telegram adds to it. */
    public static boolean hasHeader(Object chat) { return false; }

    public static Object addHeaderItem(Object chat, int id, int icon, String text) { return null; }

    public static void setHeaderText(Object item, String text) {}

    public static Object chatOf(Object delegate) { return null; }

    public static long dialogId(Object chat) { return 0; }

    /** The account the chat is open in. */
    public static int account(Object chat) { return 0; }
}
