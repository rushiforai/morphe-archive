/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.privacy;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;

/**
 * DM Ghost Mode hooks: suppresses outgoing typing indicators, Slide read receipts,
 * Slide active-in-thread presence beacons, and Direct mark-thread-seen requests.
 */
public final class DmGhostMode {
    private DmGhostMode() {
    }

    /** Returns true to suppress BcnPublishTypingIndicatorEventMutation. */
    public static boolean blockTypingIndicator() {
        try {
            HookStatus.invoked(FamilyNames.DM_HIDE_TYPING);
            if (!Utils.settingsReady() || !Settings.DM_HIDE_TYPING.get()) return false;
            HookStatus.counted(FamilyNames.DM_HIDE_TYPING, "typing indicators blocked");
            return true;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.DM_HIDE_TYPING, "typing mutation", t);
            return false;
        }
    }

    /** Returns true to suppress Slide/Direct mark-read mutations and active-in-thread presence. */
    public static boolean blockReadReceipt() {
        try {
            HookStatus.invoked(FamilyNames.DM_HIDE_READ_RECEIPTS);
            if (!Utils.settingsReady() || !Settings.DM_HIDE_READ_RECEIPTS.get()) return false;
            HookStatus.counted(FamilyNames.DM_HIDE_READ_RECEIPTS, "read receipts blocked");
            return true;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.DM_HIDE_READ_RECEIPTS, "read receipt", t);
            return false;
        }
    }
}
