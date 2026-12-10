/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.passcode;

/**
 * Typed access to Zalo's obfuscated passcode lock state. Every body here is a placeholder: the
 * Passcode relock grace patch replaces each one with smali that uses the members it resolved from
 * the passcode lock-state fingerprint (the passcode-enabled check, the grace preference, the lock
 * flags and the "last stopped" time), so no reflection on obfuscated names is needed at runtime.
 * A placeholder that survives means the patch did not run; its answers make the caller do nothing.
 *
 * <p>All methods may throw (anything Zalo throws); callers wrap them.
 */
public final class PasscodeBridge {
    private PasscodeBridge() { }

    /** True when the user has turned on Zalo's passcode lock. */
    public static boolean enabled() {
        return false;
    }

    /** The relock grace period the user picked in Zalo's passcode settings, millis. */
    public static int grace() {
        return 0;
    }

    /**
     * True when Zalo itself would not lock now: a one-shot "skip the next lock" is pending (Zalo
     * sets it before opening its own pickers) or a call is in progress.
     */
    public static boolean skipLock() {
        return true;
    }

    /**
     * Locks Zalo the way leaving the app does, but as if it was left long ago, so no grace period
     * can unlock it again: the passcode screen shows the next time a Zalo screen starts.
     */
    public static void lockNow() {
    }
}
