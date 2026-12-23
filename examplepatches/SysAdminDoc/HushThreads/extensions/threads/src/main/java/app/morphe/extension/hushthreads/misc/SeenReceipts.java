/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.misc;

import java.util.function.BooleanSupplier;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;

/**
 * What the Hide that you've seen messages patch asks before Threads sends a chat's seen receipt.
 *
 * <p>One method in Threads sends it, and the patch asks {@link #hold} first in it. While the switch
 * is on the method answers nothing without sending, and Threads finishes the task that marked the
 * chat read, so the chat stays read on this phone. Seeing the other person's receipts is a separate
 * path and stays as it is.
 *
 * <p>With the switch off, HushThreads paused, the settings not read yet or anything thrown, the
 * answer is false and Threads sends the receipt as it always has.
 */
public final class SeenReceipts {
    /** The step a failure is reported under. */
    static final String SEND = "send the seen receipt";

    /** What's counted for each receipt kept back. */
    static final String HELD = "seen receipts kept back";

    private SeenReceipts() {
    }

    /** First thing in the method that sends the receipt. True skips it. */
    public static boolean hold() {
        return holdWhen(SeenReceipts::switchedOn);
    }

    static boolean holdWhen(BooleanSupplier on) {
        try {
            HookStatus.invoked(FamilyNames.HIDE_SEEN);
            if (!on.getAsBoolean()) return false;
            HookStatus.counted(FamilyNames.HIDE_SEEN, HELD);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_SEEN, SEND, failure);
            return false;
        }
    }

    /** Reads no setting before they're ready. Paused, the switch reads as off. */
    private static boolean switchedOn() {
        return Utils.settingsReady() && Settings.HIDE_SEEN.get();
    }
}
