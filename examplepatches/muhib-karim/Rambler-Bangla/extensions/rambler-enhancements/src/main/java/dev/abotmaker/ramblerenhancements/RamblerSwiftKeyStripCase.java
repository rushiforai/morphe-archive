package dev.abotmaker.ramblerenhancements;

import android.inputmethodservice.InputMethodService;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * SwiftKey-style case handling for Gboard's native suggestion strip. Mirrors Gboard's Shift
 * state and supplies re-cased suggestions; the text only changes when the user taps a suggestion.
 */
public final class RamblerSwiftKeyStripCase {
    public static final int CASE_NONE = 0, CASE_TITLE = 1, CASE_UPPER = 2;

    private static final int MAX_WORD_LEN = 48;
    private static final int[] CASE_CYCLE = {CASE_NONE, CASE_TITLE, CASE_UPPER};
    private static final String SWIFTKEY_RUNTIME_CLASS =
            "dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeyRuntime";

    private static volatile int shiftCaseMode = CASE_NONE;
    private static volatile Method cachedRuntimeSyncMethod, cachedRuntimeSessionResetMethod;
    private static volatile boolean runtimeSyncLookupDone;
    private static volatile SyncObserver syncObserverForTesting;

    interface SyncObserver {
        void onModeSynced(int mode, boolean sessionReset);
    }

    private RamblerSwiftKeyStripCase() {}

    public static void setShiftCaseMode(Object service, int mode) {
        setShiftCaseMode(service, mode, false);
    }

    /** Updates Shift strip-case mode; {@code forceRestore} refreshes the strip when disabling mode. */
    public static void setShiftCaseMode(Object service, int mode, boolean forceRestore) {
        int previous = shiftCaseMode;
        int normalized = (mode == CASE_TITLE || mode == CASE_UPPER) ? mode : CASE_NONE;
        shiftCaseMode = normalized;
        notifyRuntime(normalized, false);
        boolean needsRestore = previous != CASE_NONE || RamblerSwiftKeyStripRecase.hasMutations();
        if (service instanceof InputMethodService ims) {
            if (normalized != CASE_NONE || forceRestore) {
                RamblerAtMentionStripRuntime.refreshForStripCaseChange(ims);
            } else if (needsRestore) {
                RamblerAtMentionStripRuntime.restoreStripCaseCandidatesDirect(ims);
            }
        } else if (normalized == CASE_NONE && needsRestore) {
            RamblerAtMentionStripRuntime.restoreStripCaseCandidatesDirect(null);
        }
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

    /** Re-cased suggestions for the word touching the cursor, or {@code null} if not recasable. */
    public static List<String> buildCaseCandidates(CharSequence before, CharSequence after, int limit) {
        int mode = shiftCaseMode;
        if (mode == CASE_NONE || limit <= 0) return null;
        Word word = touchingWord(before, after);
        if (word == null || !isRecasable(word.text)) return null;
        Set<String> ordered = new LinkedHashSet<>();
        ordered.add(applyCase(word.text, mode));
        for (int step : CASE_CYCLE) ordered.add(applyCase(word.text, step));
        List<String> result = new ArrayList<>(Math.min(ordered.size(), limit));
        for (String candidate : ordered) {
            if (result.size() >= limit) break;
            result.add(candidate);
        }
        return result.isEmpty() ? null : result;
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
            if ((c >= '\u0980' && c <= '\u09ff') || "._+/:#".indexOf(c) >= 0 || Character.isIdeographic(c)) {
                return false;
            }
            int type = Character.getType(c);
            if (type == Character.OTHER_SYMBOL || type == Character.SURROGATE
                    || type == Character.MATH_SYMBOL || type == Character.MODIFIER_SYMBOL
                    || type == Character.INITIAL_QUOTE_PUNCTUATION
                    || type == Character.FINAL_QUOTE_PUNCTUATION) {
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
        if (start > 0 && "@/#.+".indexOf(before.charAt(start - 1)) >= 0) return null;
        int rightEnd = 0;
        if (after != null) {
            while (rightEnd < after.length() && isWordChar(after.charAt(rightEnd))) rightEnd++;
            if (rightEnd < after.length()) {
                char next = after.charAt(rightEnd);
                if (next == '@' || (next == '.' && rightEnd + 1 < after.length()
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
