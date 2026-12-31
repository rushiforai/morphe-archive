/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.os.SystemClock;

import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;

/**
 * Telegram's own app passcode, asked for again before something HushTelegram keeps out of sight.
 * It never stores, sends or reads the passcode itself: Telegram checks what was typed against the
 * one it already holds, and this only reports whether there is one and what Telegram said.
 */
public final class AppPasscode {
    private AppPasscode() {}

    /** Wrong tries in a row before a short wait, so a PIN can't be guessed by tapping through it. */
    static final int MISSES = 5;

    /** How long the wait after [MISSES] wrong tries lasts. */
    static final long WAIT_MILLIS = 30_000L;

    /** Telegram's side, through the stubs below. A test answers it itself. */
    static Telegram telegram = new Stubs();

    private static int missed;
    private static long blockedUntil;

    /** Forgets the wrong tries on record. For tests. */
    static void forgetTries() {
        missed = 0;
        blockedUntil = 0;
    }

    /**
     * How long until another try is let through, or 0 when one is: the longer of this prompt's own
     * wait and the one Telegram's lock screen is in, which wrong tries here add to as well.
     */
    public static long waitMillis() {
        long now = SystemClock.elapsedRealtime();
        return Math.max(Math.max(0, blockedUntil - now), telegramWait(now));
    }

    /**
     * What's left of Telegram's own wait after wrong tries, counted down the way its lock screen does
     * it: by the time since it last looked, when the phone hasn't restarted since, and saved again so
     * the lock screen picks up from the same place.
     */
    private static long telegramWait(long now) {
        try {
            long left = telegram.retryMillis();
            if (left <= 0) return 0;
            long counted = telegram.retryCounted();
            if (now > counted) left = Math.max(0, left - (now - counted));
            telegram.retryLeft(left, now);
            return left;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_FOLDER_COUNTERS, "app passcode wait", failure);
            return 0;
        }
    }

    /** Whether the app has a passcode set. False when Telegram can't be asked. */
    public static boolean isSet() {
        try {
            return telegram.passcodeSet();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_FOLDER_COUNTERS, "app passcode", failure);
            return false;
        }
    }

    /** Whether the passcode is a PIN of digits, so the prompt can show the number keyboard. */
    public static boolean isPin() {
        try {
            return telegram.passcodePin();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_FOLDER_COUNTERS, "app passcode type", failure);
            return false;
        }
    }

    /**
     * Whether [typed] is the app's passcode. Anything Telegram can't check counts as wrong. A wrong
     * try goes on Telegram's own count too, and a right one starts it again, the way its lock screen
     * does, so tries here and there share one wait.
     */
    public static boolean matches(String typed) {
        try {
            if (waitMillis() > 0 || typed == null || typed.isEmpty()) return false;
            if (telegram.passcodeMatches(typed)) {
                missed = 0;
                telegram.matched();
                return true;
            }
            if (++missed >= MISSES) {
                missed = 0;
                blockedUntil = SystemClock.elapsedRealtime() + WAIT_MILLIS;
            }
            telegram.missed();
            return false;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_FOLDER_COUNTERS, "app passcode check", failure);
            return false;
        }
    }

    /** What this needs from Telegram. */
    interface Telegram {
        boolean passcodeSet();

        boolean passcodePin();

        boolean passcodeMatches(String typed);

        /** How long Telegram's own lock screen still waits after wrong tries, as of {@link #retryCounted}. */
        long retryMillis();

        /** The time since the phone started when {@link #retryMillis} was last counted down. */
        long retryCounted();

        /** Saves what's left of Telegram's wait, counted down at [at]. */
        void retryLeft(long millis, long at);

        /** One more wrong try on Telegram's own count, which starts its wait from the third. */
        void missed();

        /** Telegram's count of wrong tries starts again. */
        void matched();
    }

    private static final class Stubs implements Telegram {
        @Override public boolean passcodeSet() { return AppPasscode.passcodeSet(); }
        @Override public boolean passcodePin() { return AppPasscode.passcodePin(); }
        @Override public boolean passcodeMatches(String typed) { return AppPasscode.passcodeMatches(typed); }
        @Override public long retryMillis() { return AppPasscode.retryMillis(); }
        @Override public long retryCounted() { return AppPasscode.retryCounted(); }
        @Override public void retryLeft(long millis, long at) { AppPasscode.retryLeft(millis, at); }
        @Override public void missed() { AppPasscode.missedTry(); }
        @Override public void matched() { AppPasscode.matchedTry(); }
    }

    // Stubs. The patch gives each one Telegram's code; until then they do nothing.

    /** {@code SharedConfig.passcodeHash} is neither null nor empty. */
    public static boolean passcodeSet() { return false; }

    /** {@code SharedConfig.passcodeType == SharedConfig.PASSCODE_TYPE_PIN}. */
    public static boolean passcodePin() { return false; }

    /** {@code SharedConfig.checkPasscode(typed)}. */
    public static boolean passcodeMatches(String typed) { return false; }

    /** {@code SharedConfig.passcodeRetryInMs}. */
    public static long retryMillis() { return 0; }

    /** {@code SharedConfig.lastUptimeMillis}. */
    public static long retryCounted() { return 0; }

    /** {@code SharedConfig.passcodeRetryInMs = millis; SharedConfig.lastUptimeMillis = at; SharedConfig.saveConfig()}. */
    public static void retryLeft(long millis, long at) {}

    /** {@code SharedConfig.increaseBadPasscodeTries()}. */
    public static void missedTry() {}

    /** {@code SharedConfig.badPasscodeTries = 0; SharedConfig.saveConfig()}. */
    public static void matchedTry() {}
}
