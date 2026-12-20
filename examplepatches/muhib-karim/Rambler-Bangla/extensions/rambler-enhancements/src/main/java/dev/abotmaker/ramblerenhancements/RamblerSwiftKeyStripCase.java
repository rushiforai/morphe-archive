package dev.abotmaker.ramblerenhancements;

import android.inputmethodservice.InputMethodService;

import java.lang.reflect.Method;
import java.util.*;

/**
 * SwiftKey-style case handling for Gboard's native suggestion strip. Mirrors Gboard's Shift
 * state and supplies re-cased suggestions; the text only changes when the user taps a suggestion.
 */
public final class RamblerSwiftKeyStripCase {
    public static final int CASE_NONE = 0, CASE_TITLE = 1, CASE_UPPER = 2, CASE_LOWER = 3;
    public static final long KEYBOARD_SHIFT_OFF = 0L, KEYBOARD_SHIFT_SINGLE = 0x1L, KEYBOARD_SHIFT_LOCK = 0x3L,
            KEYBOARD_AUTO_CAPS = 0x20000000000L, KEYBOARD_CAPS_LOCK = 0x60000000000L,
            KEYBOARD_SHIFT_CAPS_LOCK = KEYBOARD_CAPS_LOCK;
    private static final int MAX_WORD_LEN = 48;
    private static final String SWIFTKEY_RUNTIME_CLASS = "dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeyRuntime";

    private static volatile int shiftCaseMode = CASE_NONE;
    private static volatile boolean featureEnabled;
    private static volatile Method cachedRuntimeSyncMethod, cachedRuntimeSessionResetMethod;
    private static volatile boolean runtimeSyncLookupDone;
    private static volatile SyncObserver syncObserverForTesting;

    interface SyncObserver { void onModeSynced(int mode, boolean sessionReset); }

    private RamblerSwiftKeyStripCase() {}

    public static void setFeatureEnabled(boolean enabled) { featureEnabled = enabled; }
    public static boolean isFeatureEnabled() { return featureEnabled; }
    public static void setShiftCaseMode(Object service, int mode) { setShiftCaseMode(service, mode, false, true); }
    public static void setShiftCaseMode(Object service, int mode, boolean forceRestore) { setShiftCaseMode(service, mode, forceRestore, true); }

    /** Updates Shift strip-case mode, optionally keeping Gboard's live Shift key state untouched. */
    public static void setShiftCaseMode(Object service, int mode, boolean forceRestore, boolean syncShiftKey) {
        int previous = shiftCaseMode;
        int normalized = (mode == CASE_TITLE || mode == CASE_UPPER || mode == CASE_LOWER) ? mode : CASE_NONE;
        shiftCaseMode = normalized;
        notifyRuntime(normalized, false);
        boolean needsRestore = previous != CASE_NONE || RamblerSwiftKeyStripRecase.hasMutations();
        if (service instanceof InputMethodService ims) {
            if (normalized != CASE_NONE || forceRestore) RamblerAtMentionStripRuntime.refreshForStripCaseChange(ims, syncShiftKey);
            else if (needsRestore) RamblerAtMentionStripRuntime.restoreStripCaseCandidatesDirect(ims, syncShiftKey);
        } else if (normalized == CASE_NONE && needsRestore) {
            RamblerAtMentionStripRuntime.restoreStripCaseCandidatesDirect(null, syncShiftKey);
        }
    }

    public static boolean isCapsLockState(long state) {
        return (state & KEYBOARD_CAPS_LOCK) == KEYBOARD_CAPS_LOCK || (state & KEYBOARD_SHIFT_LOCK) == KEYBOARD_SHIFT_LOCK;
    }

    public static boolean isSingleShiftState(long state) {
        return !isCapsLockState(state)
                && ((state & KEYBOARD_SHIFT_SINGLE) != 0L || (state & KEYBOARD_AUTO_CAPS) == KEYBOARD_AUTO_CAPS);
    }

    public static int advanceOnShiftTap(Object service) {
        long preTapShift = RamblerAtMentionStripRuntime.readLiveKeyboardShiftState(service);
        boolean hasUpper = RamblerAtMentionStripRuntime.activeStripOrWordHasUppercase(service);
        return applyArmedMode(service, nextModeOnShiftTap(shiftCaseMode, preTapShift, hasUpper, false));
    }

    public static int onCapsLockGesture(Object service, boolean fromDoubleOrLong) {
        long preTapShift = RamblerAtMentionStripRuntime.readLiveKeyboardShiftState(service);
        boolean hasUpper = RamblerAtMentionStripRuntime.activeStripOrWordHasUppercase(service);
        boolean alreadyCapsLock = isCapsLockState(preTapShift) || (!fromDoubleOrLong && shiftCaseMode == CASE_UPPER);
        return applyArmedMode(service, alreadyCapsLock ? (hasUpper ? CASE_LOWER : CASE_NONE) : CASE_UPPER);
    }

    public static int toggleCapsLock(Object service) { return onCapsLockGesture(service, false); }
    public static int lockShift(Object service) { return applyArmedMode(service, CASE_UPPER); }

    public static int unlockShift(Object service) {
        return applyArmedMode(service, RamblerAtMentionStripRuntime.activeStripOrWordHasUppercase(service) ? CASE_LOWER : CASE_NONE);
    }

    private static int applyArmedMode(Object service, int next) {
        RamblerAtMentionStripRuntime.captureArmedShiftCaseContext(service, next);
        setShiftCaseMode(service, next, next == CASE_NONE, true);
        return next;
    }

    public static int tryCommitCenterOnSpacebar(Object service, boolean allowQuickPredict) {
        return RamblerAtMentionStripRuntime.tryCommitCenterOnSpacebar(service, allowQuickPredict);
    }

    public static boolean tryExpandShortcutOnSpacebar(Object service) {
        return RamblerAtMentionStripRuntime.tryExpandShortcutOnSpacebar(service);
    }

    public static boolean tryUndoLastSuggestionOnBackspace(Object service) {
        return RamblerAtMentionStripRuntime.tryUndoLastSuggestionOnBackspace(service);
    }

    public static void onNonShiftKeyPressed(Object service, int keyCode) {
        RamblerAtMentionStripRuntime.onNonShiftKeyPressed(service, keyCode);
    }

    /** Computes the next strip-case mode for a Shift tap using SwiftKey parity rules. */
    public static int nextModeOnShiftTap(int currentMode, long preTapKeyboardShiftState,
            boolean hasUppercaseOriginal, boolean touchingWord) {
        if (isCapsLockState(preTapKeyboardShiftState) || currentMode == CASE_UPPER) {
            return hasUppercaseOriginal ? CASE_LOWER : CASE_NONE;
        }
        if (currentMode == CASE_NONE) {
            return isSingleShiftState(preTapKeyboardShiftState)
                    ? (hasUppercaseOriginal ? CASE_LOWER : CASE_NONE) : CASE_TITLE;
        }
        if (currentMode == CASE_LOWER) return CASE_TITLE;
        return currentMode == CASE_TITLE ? CASE_UPPER : CASE_NONE;
    }

    public static void resetSessionState() { shiftCaseMode = CASE_NONE; notifyRuntime(CASE_NONE, true); }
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
                Class<?> cls = RamblerReflect.classOrNull(SWIFTKEY_RUNTIME_CLASS, null);
                if (cls != null) {
                    cachedRuntimeSyncMethod = RamblerReflect.findMethod(cls, "syncCaseModeFromStrip", int.class);
                    cachedRuntimeSessionResetMethod = RamblerReflect.findMethod(cls, "onKeyboardSessionReset");
                }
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
                || !hasCasedLetter(word) || word.indexOf('@') >= 0) return false;
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            if ((c >= '\u0980' && c <= '\u09ff') || "._+/:#-".indexOf(c) >= 0 || Character.isIdeographic(c)) return false;
            int type = Character.getType(c);
            if (type == Character.OTHER_SYMBOL || type == Character.SURROGATE
                    || type == Character.MATH_SYMBOL || type == Character.MODIFIER_SYMBOL
                    || (type == Character.INITIAL_QUOTE_PUNCTUATION && c != '\u2019')
                    || (type == Character.FINAL_QUOTE_PUNCTUATION && c != '\u2019')) return false;
        }
        char first = word.charAt(0);
        return first < '0' || first > '9';
    }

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
                        && isWordChar(after.charAt(rightEnd + 1)))) return null;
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
        for (int i = 0; i < s.length(); i++) if (Character.isUpperCase(s.charAt(i))) return true;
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
            if (!uppered && isCased(c)) {
                sb.append(Character.toUpperCase(c));
                uppered = true;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
