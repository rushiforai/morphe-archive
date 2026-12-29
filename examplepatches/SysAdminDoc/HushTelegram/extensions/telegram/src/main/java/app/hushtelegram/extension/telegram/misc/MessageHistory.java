/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Message history in a message's menu (#182): Telegram's own search in the chat, opened with the
 * message's sender already picked, the way its Search messages does from a member's picture in a
 * group. The sender is a person, or the channel or group a message is sent as (an anonymous admin
 * posts as the group itself). Nothing new searches: it's the chat's own search bar and results.
 *
 * <p>The item stays out where that search can't run or would only find every message again: a
 * secret chat (Telegram gives it no search bar, and its messages are only on the phone), Saved
 * Messages and a channel's own posts (one sender for all of them), service messages, scheduled
 * messages and quick replies, messages not sent yet, and a sender the app doesn't know. A chat with
 * one person or a bot keeps it, since Telegram's search picks a sender there too.
 */
public final class MessageHistory {
    private MessageHistory() {}

    static boolean on() {
        return MessageMenu.on(Settings.MESSAGE_MENU_HISTORY) && PatchFamily.Capability.MESSAGE_HISTORY.installed();
    }

    /** The sender the item would search for, or 0 where the item stays out. */
    static long sender(Object chat, Object message) {
        long dialog = MessageMenu.dialog(message);
        if (dialog == 0 || MessageMenu.id(message) <= 0 || apart(message) || service(message) || MessageMenu.secret(dialog)) return 0;
        int account = MessageMenu.account(message);
        long self = MessageMenu.selfId(account);
        if (self == 0 || dialog == self) return 0;
        if (dialog < 0 && broadcast(account, dialog)) return 0;
        long sender = MessageMenu.sender(message);
        if (sender == 0 || !searchable(chat) || peer(account, sender) == null) return 0;
        return sender;
    }

    static boolean offered(Object chat, Object message) {
        if (chat == null || message == null || !on()) return false;
        try {
            return sender(chat, message) != 0;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "message history item", failure);
            return false;
        }
    }

    /** Runs the menu item: the chat's search, from the sender, once the menu has closed. */
    static void choose(Context context, Object chat, Object message) {
        long sender;
        try {
            // Read again here, since the chat can change while its menu is open.
            sender = chat == null || message == null ? 0 : sender(chat, message);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "message history item", failure);
            sender = 0;
        }
        if (sender == 0) {
            failed(context);
            return;
        }
        int account = MessageMenu.account(message);
        long from = sender;
        Utils.runOnMainThread(() -> {
            if (!on()) return;
            try {
                if (!open(chat, peer(account, from))) throw new IllegalStateException("the chat's search didn't open");
                HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "message history opened");
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "message history", failure);
                failed(context);
            }
        });
    }

    private static void failed(Context context) {
        MessageMenu.feedback(context, L10n.t(context, "Can't search this chat right now"));
    }

    /** The icon beside Message history: Telegram's search glass. Replaced when patching. */
    public static int icon() { return 0; }

    /** Whether the chat screen has its search bar and results panel, which its search from a sender needs. Replaced when patching. */
    public static boolean searchable(Object chat) { return false; }

    /** The person (a positive id) or the channel or group (a negative one) the app knows by that id, or null. Replaced when patching. */
    public static Object peer(int account, long id) { return null; }

    /** Telegram's Search messages from that person, channel or group in the chat screen. False when it couldn't open. Replaced when patching. */
    public static boolean open(Object chat, Object peer) { return false; }

    /** Whether the message is a service message, such as someone joining. Replaced when patching. */
    public static boolean service(Object message) { return true; }

    /** Whether the message is numbered apart from its chat: scheduled, or a quick reply. Replaced when patching. */
    public static boolean apart(Object message) { return true; }

    /** Whether the chat is a channel, where every post is the channel's own, rather than a group. Replaced when patching. */
    public static boolean broadcast(int account, long dialog) { return true; }
}
