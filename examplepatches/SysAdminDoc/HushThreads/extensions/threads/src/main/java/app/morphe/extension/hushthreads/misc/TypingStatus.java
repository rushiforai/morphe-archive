/*
 * Forked from https://github.com/SysAdminDoc/HushGram at 595ff5db (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.morphe.extension.hushthreads.misc;

import java.util.function.BooleanSupplier;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;

/**
 * What the Hide that you're typing patch asks before Threads tells a chat you're typing.
 *
 * <p>One method in Threads sends both the start and the stop, and the patch asks {@link #hold}
 * first in it with the typing flag. While the switch is on, a start goes no further. Neither does
 * a stop when no start went out since Threads opened, since there's nothing to take back. Once one
 * did, stops always go out, so turning the switch on halfway through a message doesn't leave you
 * shown as typing. Seeing the other person type is a separate path and stays as it is.
 *
 * <p>With the switch off, HushThreads paused, the settings not read yet or anything thrown, the
 * answer is false and Threads sends the indicator as it always has.
 */
public final class TypingStatus {
    /** The step a failure is reported under. */
    static final String SEND = "send the typing indicator";

    /** What's counted for each start kept back. */
    static final String HELD = "typing indicators kept back";

    /** Whether Threads has told a chat you're typing since it opened. */
    private static volatile boolean told;

    private TypingStatus() {
    }

    /**
     * First thing in the method that sends the indicator. {@code typing} is its flag, non-zero for
     * a start. True skips the method.
     */
    public static boolean hold(int typing) {
        return holdWhen(typing, TypingStatus::switchedOn);
    }

    static boolean holdWhen(int typing, BooleanSupplier on) {
        boolean start = typing != 0;
        try {
            HookStatus.invoked(FamilyNames.HIDE_TYPING);
            if (on.getAsBoolean() && (start || !told)) {
                if (start) HookStatus.counted(FamilyNames.HIDE_TYPING, HELD);
                return true;
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_TYPING, SEND, failure);
        }
        if (start) told = true;
        return false;
    }

    /** Reads no setting before they're ready. Paused, the switch reads as off. */
    private static boolean switchedOn() {
        return Utils.settingsReady() && Settings.HIDE_TYPING.get();
    }

    static void forgetForTests() {
        told = false;
    }
}
