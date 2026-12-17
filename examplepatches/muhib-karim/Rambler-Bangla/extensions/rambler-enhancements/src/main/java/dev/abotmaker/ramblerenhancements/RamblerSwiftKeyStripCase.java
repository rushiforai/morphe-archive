package dev.abotmaker.ramblerenhancements;

import android.inputmethodservice.InputMethodService;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * SwiftKey-style case handling for Gboard's native suggestion strip. Mirrors Gboard's Shift
 * state and supplies re-cased suggestions; the text only changes when the user taps a suggestion.
 */
public final class RamblerSwiftKeyStripCase {
    public static final int CASE_NONE = 0, CASE_TITLE = 1, CASE_UPPER = 2, CASE_LOWER = 3;
    public static final long KEYBOARD_SHIFT_OFF = 0L;
    public static final long KEYBOARD_SHIFT_SINGLE = 0x1L;
    public static final long KEYBOARD_SHIFT_LOCK = 0x3L;
    public static final long KEYBOARD_AUTO_CAPS = 0x20000000000L;
    public static final long KEYBOARD_CAPS_LOCK = 0x60000000000L;
    public static final long KEYBOARD_SHIFT_CAPS_LOCK = KEYBOARD_CAPS_LOCK;

    private static final int MAX_WORD_LEN = 48;
    private static final String SWIFTKEY_RUNTIME_CLASS =
            "dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeyRuntime";

    private static volatile int shiftCaseMode = CASE_NONE;
    private static volatile boolean featureEnabled;
    private static volatile Method cachedRuntimeSyncMethod, cachedRuntimeSessionResetMethod;
    private static volatile boolean runtimeSyncLookupDone;
    private static volatile SyncObserver syncObserverForTesting;

    interface SyncObserver {
        void onModeSynced(int mode, boolean sessionReset);
    }

    private RamblerSwiftKeyStripCase() {}

    public static void setFeatureEnabled(boolean enabled) {
        featureEnabled = enabled;
    }

    public static boolean isFeatureEnabled() {
        return featureEnabled;
    }

    public static void setShiftCaseMode(Object service, int mode) {
        setShiftCaseMode(service, mode, false, true);
    }

    /** Updates Shift strip-case mode; {@code forceRestore} refreshes the strip when disabling mode. */
    public static void setShiftCaseMode(Object service, int mode, boolean forceRestore) {
        setShiftCaseMode(service, mode, forceRestore, true);
    }

    /** Updates Shift strip-case mode, optionally keeping Gboard's live Shift key state untouched. */
    public static void setShiftCaseMode(
            Object service, int mode, boolean forceRestore, boolean syncShiftKey) {
        int previous = shiftCaseMode;
        int normalized = normalizeMode(mode);
        shiftCaseMode = normalized;
        notifyRuntime(normalized, false);
        boolean needsRestore = previous != CASE_NONE || RamblerSwiftKeyStripRecase.hasMutations();
        if (service instanceof InputMethodService ims) {
            if (normalized != CASE_NONE || forceRestore) {
                RamblerAtMentionStripRuntime.refreshForStripCaseChange(ims, syncShiftKey);
            } else if (needsRestore) {
                RamblerAtMentionStripRuntime.restoreStripCaseCandidatesDirect(ims, syncShiftKey);
            }
        } else if (normalized == CASE_NONE && needsRestore) {
            RamblerAtMentionStripRuntime.restoreStripCaseCandidatesDirect(null, syncShiftKey);
        }
    }

    /** True when Gboard's live state represents locked uppercase (standard QWERTY or shift-lock). */
    public static boolean isCapsLockState(long state) {
        return (state & KEYBOARD_CAPS_LOCK) == KEYBOARD_CAPS_LOCK
                || (state & KEYBOARD_SHIFT_LOCK) == KEYBOARD_SHIFT_LOCK;
    }

    /** True when Gboard is in single-shot manual Shift or Auto-Cap (never Caps Lock). */
    public static boolean isSingleShiftState(long state) {
        return !isCapsLockState(state)
                && ((state & KEYBOARD_SHIFT_SINGLE) != 0L
                    || (state & KEYBOARD_AUTO_CAPS) == KEYBOARD_AUTO_CAPS);
    }

    /** Advances strip-case mode on one Shift tap using live keyboard state and active suggestions. */
    public static int advanceOnShiftTap(Object service) {
        long preTapShift = RamblerAtMentionStripRuntime.readLiveKeyboardShiftState(service);
        boolean hasUpper = RamblerAtMentionStripRuntime.activeStripOrWordHasUppercase(service);
        int next = nextModeOnShiftTap(shiftCaseMode, preTapShift, hasUpper, false);
        RamblerAtMentionStripRuntime.captureArmedShiftCaseContext(service, next);
        setShiftCaseMode(service, next, next == CASE_NONE, true);
        return next;
    }

    /** Handles Caps Lock key press, double-tap, or long-press using live Gboard state. */
    public static int onCapsLockGesture(Object service, boolean fromDoubleOrLong) {
        long preTapShift = RamblerAtMentionStripRuntime.readLiveKeyboardShiftState(service);
        boolean hasUpper = RamblerAtMentionStripRuntime.activeStripOrWordHasUppercase(service);
        boolean alreadyCapsLock = isCapsLockState(preTapShift)
                || (!fromDoubleOrLong && shiftCaseMode == CASE_UPPER);
        int next = alreadyCapsLock ? (hasUpper ? CASE_LOWER : CASE_NONE) : CASE_UPPER;
        RamblerAtMentionStripRuntime.captureArmedShiftCaseContext(service, next);
        setShiftCaseMode(service, next, next == CASE_NONE, true);
        return next;
    }

    /** Toggles Caps Lock directly using live keyboard state and active suggestions. */
    public static int toggleCapsLock(Object service) {
        return onCapsLockGesture(service, false);
    }

    /** Explicitly engages Caps Lock without toggling off if already active. */
    public static int lockShift(Object service) {
        RamblerAtMentionStripRuntime.captureArmedShiftCaseContext(service, CASE_UPPER);
        setShiftCaseMode(service, CASE_UPPER, false, true);
        return CASE_UPPER;
    }

    /** Explicitly unlocks Shift/Caps Lock back to lowercase without advancing to Title/Upper. */
    public static int unlockShift(Object service) {
        boolean hasUpper = RamblerAtMentionStripRuntime.activeStripOrWordHasUppercase(service);
        int next = hasUpper ? CASE_LOWER : CASE_NONE;
        RamblerAtMentionStripRuntime.captureArmedShiftCaseContext(service, next);
        setShiftCaseMode(service, next, next == CASE_NONE, true);
        return next;
    }

    /** Commits the active re-cased or quick-predict center suggestion on Spacebar press. */
    public static int tryCommitCenterOnSpacebar(Object service, boolean allowQuickPredict) {
        return RamblerAtMentionStripRuntime.tryCommitCenterOnSpacebar(service, allowQuickPredict);
    }

    /** Expands an exact-matching typed text shortcut on Spacebar press. */
    public static boolean tryExpandShortcutOnSpacebar(Object service) {
        return RamblerAtMentionStripRuntime.tryExpandShortcutOnSpacebar(service);
    }

    /** Restores the original text replaced by the most recent suggestion commit on Backspace. */
    public static boolean tryUndoLastSuggestionOnBackspace(Object service) {
        return RamblerAtMentionStripRuntime.tryUndoLastSuggestionOnBackspace(service);
    }

    /** Notifies the strip bridge of a non-Shift key press so stale context can be cleared. */
    public static void onNonShiftKeyPressed(Object service, int keyCode) {
        RamblerAtMentionStripRuntime.onNonShiftKeyPressed(service, keyCode);
    }

    /** Computes the next strip-case mode for a Shift tap using SwiftKey parity rules. */
    public static int nextModeOnShiftTap(
            int currentMode,
            long preTapKeyboardShiftState,
            boolean hasUppercaseOriginal,
            boolean touchingWord) {
        boolean capsLockOn = isCapsLockState(preTapKeyboardShiftState);
        boolean singleShiftOn = isSingleShiftState(preTapKeyboardShiftState);
        if (capsLockOn || currentMode == CASE_UPPER) {
            return hasUppercaseOriginal ? CASE_LOWER : CASE_NONE;
        }
        if (currentMode == CASE_NONE) {
            if (singleShiftOn) {
                return hasUppercaseOriginal ? CASE_LOWER : CASE_NONE;
            }
            return CASE_TITLE;
        }
        if (currentMode == CASE_LOWER) {
            return CASE_TITLE;
        }
        if (currentMode == CASE_TITLE) {
            return CASE_UPPER;
        }
        return CASE_NONE;
    }

    private static int normalizeMode(int mode) {
        return (mode == CASE_TITLE || mode == CASE_UPPER || mode == CASE_LOWER) ? mode : CASE_NONE;
    }

    /** Resets transient Shift strip-case state on keyboard hide or input-view switch. */
    public static void resetSessionState() {
        shiftCaseMode = CASE_NONE;
        notifyRuntime(CASE_NONE, true);
    }

    public static int currentShiftCaseMode() { return shiftCaseMode; }
    static void setSyncObserverForTesting(SyncObserver observer) { syncObserverForTesting = observer; }

    public static void resetForTesting() {
        shiftCaseMode = CASE_NONE;
        featureEnabled = false;
        syncObserverForTesting = null;
        cachedRuntimeSyncMethod = cachedRuntimeSessionResetMethod = null;
        runtimeSyncLookupDone = false;
    }

    private static void notifyRuntime(int mode, boolean sessionReset) {
        SyncObserver observer = syncObserverForTesting;
        if (observer != null) observer.onModeSynced(mode, sessionReset);
        try {
            if (!runtimeSyncLookupDone) {
                try {
                    Class<?> cls = Class.forName(SWIFTKEY_RUNTIME_CLASS);
                    cachedRuntimeSyncMethod = cls.getMethod("syncCaseModeFromStrip", int.class);
                    cachedRuntimeSessionResetMethod = cls.getMethod("onKeyboardSessionReset");
                } catch (Throwable ignored) {}
                runtimeSyncLookupDone = true;
            }
            Method m = sessionReset ? cachedRuntimeSessionResetMethod : cachedRuntimeSyncMethod;
            if (m != null) {
                if (sessionReset) m.invoke(null);
                else m.invoke(null, mode);
            }
        } catch (Throwable ignored) {}
    }

    /** Single centered fallback chip when Gboard has 0 live suggestions, or {@code null}. */
    public static List<String> buildCaseCandidates(CharSequence before, CharSequence after, int limit) {
        int mode = shiftCaseMode;
        if (mode == CASE_NONE || limit <= 0) return null;
        Word word = touchingWord(before, after);
        if (word == null || !isRecasable(word.text)) return null;
        return Collections.singletonList(applyCase(word.text, mode));
    }

    public static String applyCase(String word, int mode) {
        if (word == null || word.isEmpty() || !isRecasable(word)) return word;
        return mode == CASE_UPPER ? word.toUpperCase(Locale.ROOT)
                : mode == CASE_TITLE ? toTitleCase(word) : word.toLowerCase(Locale.ROOT);
    }

    /** Mentions, emails, digit IDs, Bangla script, emoji and long tokens are never re-cased. */
    public static boolean isRecasable(String word) {
        if (word == null || word.isEmpty() || word.length() > MAX_WORD_LEN
                || !hasCasedLetter(word) || word.indexOf('@') >= 0) {
            return false;
        }
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            if ((c >= '\u0980' && c <= '\u09ff') || "._+/:#-".indexOf(c) >= 0 || Character.isIdeographic(c)) {
                return false;
            }
            int type = Character.getType(c);
            if (type == Character.OTHER_SYMBOL || type == Character.SURROGATE
                    || type == Character.MATH_SYMBOL || type == Character.MODIFIER_SYMBOL
                    || (type == Character.INITIAL_QUOTE_PUNCTUATION && c != '\u2019')
                    || (type == Character.FINAL_QUOTE_PUNCTUATION && c != '\u2019')) {
                return false;
            }
        }
        char first = word.charAt(0);
        return first < '0' || first > '9';
    }

    /** Lengths of the word touching the cursor: {@code [leftLen, rightLen]}, or null. */
    public static int[] touchingWordLengths(CharSequence before, CharSequence after) {
        Word word = touchingWord(before, after);
        return word == null ? null : new int[] {word.leftLen, word.rightLen};
    }

    private static final class Word {
        final String text;
        final int leftLen, rightLen;
        Word(String t, int l, int r) { text = t; leftLen = l; rightLen = r; }
    }

    private static Word touchingWord(CharSequence before, CharSequence after) {
        if (before == null || before.length() == 0) return null;
        int end = before.length();
        if (!isWordChar(before.charAt(end - 1))) return null;
        int start = end - 1;
        while (start > 0 && isWordChar(before.charAt(start - 1))) start--;
        if (start > 0 && "@/#.+-".indexOf(before.charAt(start - 1)) >= 0) return null;
        int rightEnd = 0;
        if (after != null) {
            while (rightEnd < after.length() && isWordChar(after.charAt(rightEnd))) rightEnd++;
            if (rightEnd < after.length()) {
                char next = after.charAt(rightEnd);
                if (next == '@' || ((next == '.' || next == '-') && rightEnd + 1 < after.length()
                        && isWordChar(after.charAt(rightEnd + 1)))) {
                    return null;
                }
            }
        }
        String text = before.subSequence(start, end).toString()
                + (rightEnd > 0 ? after.subSequence(0, rightEnd).toString() : "");
        return new Word(text, end - start, rightEnd);
    }

    private static boolean isWordChar(char c) {
        if (Character.isLetterOrDigit(c) || c == '\'' || c == '\u2019' || c == '\u200D') return true;
        int type = Character.getType(c);
        return type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK;
    }

    private static boolean isCased(char c) { return Character.toLowerCase(c) != Character.toUpperCase(c); }

    public static boolean hasUppercaseLetter(String s) {
        if (s == null) return false;
        for (int i = 0; i < s.length(); i++) {
            if (Character.isUpperCase(s.charAt(i))) return true;
        }
        return false;
    }

    private static boolean hasCasedLetter(String s) {
        for (int i = 0; i < s.length(); i++) if (isCased(s.charAt(i))) return true;
        return false;
    }

    private static String toTitleCase(String s) {
        String lower = s.toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder(lower.length());
        boolean uppered = false;
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if (!uppered && isCased(c)) { sb.append(Character.toUpperCase(c)); uppered = true; }
            else sb.append(c);
        }
        return sb.toString();
    }
}
