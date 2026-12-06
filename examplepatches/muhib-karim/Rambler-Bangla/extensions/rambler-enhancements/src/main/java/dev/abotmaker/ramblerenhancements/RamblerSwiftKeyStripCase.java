package dev.abotmaker.ramblerenhancements;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * SwiftKey-style case handling for Gboard's native suggestion strip.
 *
 * <p>Gboard's Shift key is never intercepted. The SwiftKey runtime mirrors Gboard's Shift state
 * and calls {@link #setShiftCaseMode(Object, int)}; this class supplies re-cased suggestions to
 * the strip runtime. The text is never modified here: exactly like SwiftKey, the word changes
 * only when the user taps a suggestion.</p>
 */
public final class RamblerSwiftKeyStripCase {
    public static final int CASE_NONE = 0;
    public static final int CASE_TITLE = 1;
    public static final int CASE_UPPER = 2;

    private static final int MAX_WORD_LEN = 48;
    private static final String SWIFTKEY_RUNTIME_CLASS =
            "dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeyRuntime";
    private static volatile int shiftCaseMode = CASE_NONE;
    private static volatile Method cachedRuntimeSyncMethod;
    private static volatile Method cachedRuntimeSessionResetMethod;
    private static volatile boolean runtimeSyncLookupDone;
    private static volatile SyncObserver syncObserverForTesting;

    interface SyncObserver {
        void onModeSynced(int mode, boolean sessionReset);
    }

    /** Cycle order used when offering every casing of the touched word at once. */
    private static final int[] CASE_CYCLE = {CASE_NONE, CASE_TITLE, CASE_UPPER};

    private RamblerSwiftKeyStripCase() {}

    public static void setShiftCaseMode(Object service, int mode) {
        setShiftCaseMode(service, mode, false);
    }

    /**
     * @param forceRestore refresh the strip even when the target mode is lowercase. Used once when
     *     SwiftKey Mode is switched off, so the casings we appended are cleared and Gboard's own
     *     strip comes back. Not used on the ordinary third Shift tap, where a forced recompute mid
     *     word left the strip blank.
     */
    public static void setShiftCaseMode(Object service, int mode, boolean forceRestore) {
        int previous = shiftCaseMode;
        int normalized = mode == CASE_TITLE || mode == CASE_UPPER ? mode : CASE_NONE;
        shiftCaseMode = normalized;
        notifyRuntimeCaseMode(normalized);
        if (service instanceof android.inputmethodservice.InputMethodService) {
            android.inputmethodservice.InputMethodService ims =
                    (android.inputmethodservice.InputMethodService) service;
            if (normalized != CASE_NONE || forceRestore) {
                // Only refresh while a casing is active (or explicit disable forceRestore).
                RamblerAtMentionStripRuntime.refreshForStripCaseChange(ims);
            } else if (previous != CASE_NONE || RamblerSwiftKeyStripRecase.hasMutations()) {
                // 3rd Shift tap (CASE_UPPER -> CASE_NONE) or Shift release: directly restore
                // any in-place re-cased candidates without forcing a blank mid-word recompute.
                RamblerAtMentionStripRuntime.restoreStripCaseCandidatesDirect(ims);
            }
        } else if (normalized == CASE_NONE
                && (previous != CASE_NONE || RamblerSwiftKeyStripRecase.hasMutations())) {
            RamblerAtMentionStripRuntime.restoreStripCaseCandidatesDirect(null);
        }
    }

    /** Resets transient Shift strip-case state on keyboard hide or input-view switch. */
    public static void resetSessionState() {
        shiftCaseMode = CASE_NONE;
        notifyRuntimeSessionReset();
    }

    public static int currentShiftCaseMode() {
        return shiftCaseMode;
    }

    static void setSyncObserverForTesting(SyncObserver observer) {
        syncObserverForTesting = observer;
    }

    public static void resetForTesting() {
        shiftCaseMode = CASE_NONE;
        syncObserverForTesting = null;
        cachedRuntimeSyncMethod = null;
        cachedRuntimeSessionResetMethod = null;
        runtimeSyncLookupDone = false;
    }

    private static void ensureRuntimeSyncMethodsResolved() {
        if (runtimeSyncLookupDone) {
            return;
        }
        Method syncMethod = null;
        Method resetMethod = null;
        try {
            Class<?> cls = Class.forName(SWIFTKEY_RUNTIME_CLASS);
            syncMethod = cls.getMethod("syncCaseModeFromStrip", int.class);
            resetMethod = cls.getMethod("onKeyboardSessionReset");
        } catch (Throwable ignored) {
            // Extension module optional in standalone unit tests.
        }
        cachedRuntimeSyncMethod = syncMethod;
        cachedRuntimeSessionResetMethod = resetMethod;
        runtimeSyncLookupDone = true;
    }

    private static void notifyRuntimeCaseMode(int mode) {
        SyncObserver observer = syncObserverForTesting;
        if (observer != null) {
            observer.onModeSynced(mode, false);
        }
        try {
            ensureRuntimeSyncMethodsResolved();
            Method m = cachedRuntimeSyncMethod;
            if (m != null) {
                m.invoke(null, Integer.valueOf(mode));
            }
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        }
    }

    private static void notifyRuntimeSessionReset() {
        SyncObserver observer = syncObserverForTesting;
        if (observer != null) {
            observer.onModeSynced(CASE_NONE, true);
        }
        try {
            ensureRuntimeSyncMethodsResolved();
            Method m = cachedRuntimeSessionResetMethod;
            if (m != null) {
                m.invoke(null);
            }
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        }
    }

    /**
     * Re-cased suggestions for the word touching the cursor, or {@code null} if nothing should be
     * re-cased (non-cased script, mentions, emails, digit IDs, passwords).
     */
    public static List<String> buildCaseCandidates(
            CharSequence before, CharSequence after, int limit) {
        int mode = shiftCaseMode;
        if (mode == CASE_NONE || limit <= 0) return null;
        Word word = touchingWord(before, after);
        if (word == null || !isRecasable(word.text)) return null;
        // Gboard's own predictions cannot be re-cased: the list it renders is not reachable from
        // anything the runtime can hold (the controller and every helper it owns expose no List).
        // So instead of offering one cycling word — which left the strip with a single entry once
        // Shift was pressed — offer every casing of the touched word at once, the active step
        // first, so the strip stays populated and a tap applies the casing the user picked.
        // Active step first, then every other casing including plain lowercase: the user needs a
        // way back down, and offering all three keeps the strip populated instead of collapsing
        // to whichever single variant Shift happens to point at.
        Set<String> ordered = new LinkedHashSet<String>();
        ordered.add(applyCase(word.text, mode));
        for (int step : CASE_CYCLE) {
            ordered.add(applyCase(word.text, step));
        }
        List<String> result = new ArrayList<String>(Math.min(ordered.size(), limit));
        for (String candidate : ordered) {
            if (result.size() >= limit) break;
            result.add(candidate);
        }
        return result.isEmpty() ? null : result;
    }

    public static String applyCase(String word, int mode) {
        if (word == null || word.isEmpty() || !isRecasable(word)) return word;
        if (mode == CASE_UPPER) return word.toUpperCase(Locale.ROOT);
        if (mode == CASE_TITLE) return toTitleCase(word);
        return word.toLowerCase(Locale.ROOT);
    }

    /** Mentions, emails, digit IDs, Bangla script, emoji and long tokens are never re-cased. */
    public static boolean isRecasable(String word) {
        if (word == null || word.isEmpty() || word.length() > MAX_WORD_LEN) return false;
        if (!hasCasedLetter(word)) return false;
        if (word.indexOf('@') >= 0) return false;
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            if (c >= '\u0980' && c <= '\u09ff') return false;
            if (c == '.' || c == '_' || c == '+' || c == '/' || c == ':' || c == '#') return false;
            int type = Character.getType(c);
            if (type == Character.OTHER_SYMBOL || type == Character.SURROGATE
                    || type == Character.MATH_SYMBOL || type == Character.MODIFIER_SYMBOL
                    || type == Character.INITIAL_QUOTE_PUNCTUATION
                    || type == Character.FINAL_QUOTE_PUNCTUATION) {
                // Emoji, emoji modifiers and other non-text symbols are never re-cased.
                return false;
            }
            if (Character.isIdeographic(c)) return false;
        }
        char first = word.charAt(0);
        return !(first >= '0' && first <= '9');
    }

    /** Lengths of the word touching the cursor: {@code [leftLen, rightLen]}, or null. */
    public static int[] touchingWordLengths(CharSequence before, CharSequence after) {
        Word word = touchingWord(before, after);
        return word == null ? null : new int[] {word.leftLen, word.rightLen};
    }

    private static final class Word {
        final String text;
        final int leftLen;
        final int rightLen;
        Word(String text, int leftLen, int rightLen) {
            this.text = text;
            this.leftLen = leftLen;
            this.rightLen = rightLen;
        }
    }

    private static Word touchingWord(CharSequence before, CharSequence after) {
        if (before == null || before.length() == 0) return null;
        int end = before.length();
        if (!isWordChar(before.charAt(end - 1))) return null;
        int start = end - 1;
        while (start > 0 && isWordChar(before.charAt(start - 1))) start--;
        // Never hijack @mentions, /commands, #hashtags, dotted emails/domains, or +tokens.
        if (start > 0) {
            char prev = before.charAt(start - 1);
            if (prev == '@' || prev == '/' || prev == '#' || prev == '.' || prev == '+') {
                return null;
            }
        }
        int rightEnd = 0;
        if (after != null) {
            while (rightEnd < after.length() && isWordChar(after.charAt(rightEnd))) rightEnd++;
            if (rightEnd < after.length()) {
                char next = after.charAt(rightEnd);
                if (next == '@'
                        || (next == '.' && rightEnd + 1 < after.length()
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
        if (Character.isLetterOrDigit(c) || c == '\'' || c == '\u2019' || c == '\u200D') {
            return true;
        }
        int type = Character.getType(c);
        return type == Character.NON_SPACING_MARK
                || type == Character.COMBINING_SPACING_MARK;
    }

    private static boolean hasCasedLetter(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.toLowerCase(c) != Character.toUpperCase(c)) return true;
        }
        return false;
    }

    private static String toTitleCase(String s) {
        String lower = s.toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder(lower.length());
        boolean uppered = false;
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if (!uppered && Character.toLowerCase(c) != Character.toUpperCase(c)) {
                sb.append(Character.toUpperCase(c));
                uppered = true;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
