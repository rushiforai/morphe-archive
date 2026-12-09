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
 * View Thread on every reply in a group without a linked channel (#161).
 *
 * <p>Telegram's message menu offers its own View Thread (or View N replies) in a supergroup only
 * when the group has a linked channel or the message itself has replies, so in an ordinary group a
 * reply thread opens from its first message alone. The menu asks Telegram's linked-channel flag
 * first; with the switch on, this answers yes there, and Telegram's own checks after it still
 * decide: a supergroup, a message that belongs to a thread, outside scheduled messages and threads.
 * The row, its label and what it opens all stay Telegram's, so there's never a second row.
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
}
