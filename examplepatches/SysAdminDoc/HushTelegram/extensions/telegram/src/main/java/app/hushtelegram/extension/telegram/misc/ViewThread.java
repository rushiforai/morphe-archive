/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * View Thread on every reply in a group without a linked channel (#161, #174).
 *
 * <p>Telegram's message menu offers its own View Thread (or View N replies) in a supergroup only
 * when the group has a linked channel or the message itself has replies, so in an ordinary group a
 * reply thread opens from its first message alone. The menu asks Telegram's linked-channel flag
 * first; with the switch on, this answers yes there, and Telegram's own checks after it still
 * decide: a supergroup, a message that belongs to a thread, outside scheduled messages and threads.
 *
 * <p>When View Thread is chosen on a child reply in an ordinary supergroup (no linked channel and
 * no replies of its own), Telegram's {@code messages.getDiscussionMessage} rejects the child
 * message's ID and shows "This post has been removed from the discussion group". Passing the thread
 * root's message ID from {@code reply_to} while forwarding the tapped reply's ID as
 * {@code scrollToMsgId} opens the thread cleanly and scrolls to the chosen reply.
 */
public final class ViewThread {
    private ViewThread() {}

    /**
     * Asked where the message menu reads whether the group has a linked channel, just before it
     * decides on View Thread.
     *
     * @param linked Telegram's own answer, non-zero for a group with a linked channel
     * @return non-zero to go on to Telegram's own thread checks
     */
    public static int linked(int linked) {
        if (linked != 0) return linked;
        try {
            if (!MessageMenu.on(Settings.MESSAGE_MENU_VIEW_THREAD) || !PatchFamily.Capability.VIEW_THREAD.installed()) return 0;
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "view thread checked");
            return 1;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "view thread", failure);
            return 0;
        }
    }

    /**
     * Message ID to pass to {@code openDiscussionMessageChat} when View Thread is chosen: the
     * thread root's ID for a reply in an ordinary supergroup, or stock {@code messageId} otherwise.
     */
    public static int threadId(Object chat, Object message, int messageId) {
        int root = threadRoot(chat, message, messageId);
        if (root <= 0) return messageId;
        HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "view thread redirected to root");
        return root;
    }

    /**
     * {@code scrollToMsgId} to pass to {@code openDiscussionMessageChat} when View Thread is
     * chosen: the tapped reply's {@code messageId} when redirecting to its root, or {@code 0}
     * (stock) otherwise.
     */
    public static int scrollToId(Object chat, Object message, int messageId) {
        return threadRoot(chat, message, messageId) > 0 ? messageId : 0;
    }

    /**
     * Resolves the thread root ID when opening View Thread on a child reply in an ordinary
     * supergroup, or returns {@code 0} to keep stock behavior.
     */
    static int threadRoot(Object chat, Object message, int messageId) {
        if (chat == null || message == null || messageId <= 0) return 0;
        try {
            if (!MessageMenu.on(Settings.MESSAGE_MENU_VIEW_THREAD) || !PatchFamily.Capability.VIEW_THREAD.installed()) {
                return 0;
            }
            if (HostNames.field(chat.getClass(), "has_link").getBoolean(chat)) return 0;
            Object replies = HostNames.field(message.getClass(), "replies").get(message);
            if (replies != null && HostNames.field(replies.getClass(), "replies").getInt(replies) > 0) {
                return 0;
            }
            Object replyTo = HostNames.field(message.getClass(), "reply_to").get(message);
            if (replyTo == null) return 0;
            int topId = HostNames.field(replyTo.getClass(), "reply_to_top_id").getInt(replyTo);
            int root;
            if (topId > 0) {
                root = topId;
            } else {
                // Direct reply to the thread root: only valid inside the same chat.
                if (HostNames.field(replyTo.getClass(), "reply_to_peer_id").get(replyTo) != null) return 0;
                root = HostNames.field(replyTo.getClass(), "reply_to_msg_id").getInt(replyTo);
            }
            return root > 0 && root != messageId ? root : 0;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "view thread root", failure);
            return 0;
        }
    }
}
