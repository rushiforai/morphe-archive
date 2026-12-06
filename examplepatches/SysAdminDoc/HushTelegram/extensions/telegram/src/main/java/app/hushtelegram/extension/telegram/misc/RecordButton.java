/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * The record button in a chat's message box, the one that records a voice message or a round
 * video (#140).
 *
 * <p>Hide the record button stops its frame drawing anything and its touches doing anything, while
 * Telegram still counts the button as showing. That keeps Telegram's own swap to the Send button
 * when you type, and the attach button, emoji and the rest of the bar stay as they are.
 *
 * <p>Record voice messages only answers the chat bar's read of the in-app camera switch as off, the
 * way Telegram does when that switch is off in its own settings: the button stays a microphone and
 * a tap no longer turns it into a camera. Telegram reads it as a chat opens.
 *
 * <p>Record round video messages only answers the chat bar's record of whether the chat takes voice
 * messages as no, the way Telegram has it in a group that bans them: the button opens on round
 * video, a tap doesn't switch it back, and a hold that would record voice shows Telegram's own hint
 * instead.
 */
public final class RecordButton {
    private RecordButton() {}

    /**
     * Whether the record button draws nothing and lets touches pass, called first thing in its draw
     * and its touch handler.
     *
     * @param button the record button's frame
     */
    public static boolean hidden(Object button) {
        HookStatus.invoked(FamilyNames.ASK_BEFORE_STICKER);
        try {
            if (Utils.settingsReady() && Settings.HIDE_RECORD_BUTTON.get()) {
                HookStatus.counted(FamilyNames.ASK_BEFORE_STICKER, "record button hidden");
                return true;
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ASK_BEFORE_STICKER, "Hide the record button", failure);
        }
        return false;
    }

    /**
     * The in-app camera switch as the chat bar reads it to decide whether its record button can
     * switch to round video, non-zero for on.
     *
     * @param inApp Telegram's own switch, non-zero for on
     */
    public static int camera(int inApp) {
        HookStatus.invoked(FamilyNames.ASK_BEFORE_STICKER);
        try {
            if (inApp != 0 && Utils.settingsReady() && Settings.RECORD_VOICE_ONLY.get()) {
                HookStatus.counted(FamilyNames.ASK_BEFORE_STICKER, "round video recording left out");
                return 0;
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ASK_BEFORE_STICKER, "Record voice messages only", failure);
        }
        return inApp;
    }

    /**
     * Whether the chat takes voice messages, as the chat bar reads its own record of it to choose
     * the record button's mode and to start a recording, non-zero for yes.
     *
     * @param chat what Telegram found for the chat, non-zero for yes
     */
    public static int voice(int chat) {
        HookStatus.invoked(FamilyNames.ASK_BEFORE_STICKER);
        try {
            if (chat != 0 && Utils.settingsReady() && Settings.RECORD_ROUND_ONLY.get()) {
                HookStatus.counted(FamilyNames.ASK_BEFORE_STICKER, "voice message recording left out");
                return 0;
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ASK_BEFORE_STICKER, "Record round video messages only", failure);
        }
        return chat;
    }
}
