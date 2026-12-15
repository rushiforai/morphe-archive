package dev.jason.gboardpatches.extension.swiftkey;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import java.lang.reflect.Method;

import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoRuntime;
import dev.jason.gboardpatches.extension.shiftdelete.ShiftDeleteSession;

/**
 * Runtime engine for SwiftKey Mode inside Gboard's live soft-key event pipeline.
 *
 * <ol>
 *   <li><b>SwiftKey-style Shift on the suggestion strip:</b> Gboard's own Shift key is never
 *       suppressed (so single-tap Shift and double-tap Caps Lock behave exactly as stock). This
 *       runtime only mirrors the Shift state Gboard is in &mdash; off, Shift, or Caps Lock &mdash;
 *       and hands it to the native suggestion-strip bridge, which re-cases the suggestions for
 *       the word touching the cursor ({@code hello} &rarr; {@code Hello} &rarr; {@code HELLO}).
 *       The text only changes when the user taps a suggestion, exactly like SwiftKey.</li>
 *   <li><b>Smart Space Trim Before Punctuation:</b> tapping {@code , . ? ! ; :} right after a
 *       trailing space ({@code hello |}) trims that space so the mark attaches cleanly.</li>
 *   <li><b>Typing Stats:</b> on-device counters of keys, words and autocorrections, never
 *       counted in password, PIN/number, or incognito fields.</li>
 * </ol>
 */
public final class GboardSwiftKeyRuntime {
    /** Strip case modes, mirrored from Gboard's Shift key state. */
    public static final int CASE_NONE = 0;
    public static final int CASE_TITLE = 1;
    public static final int CASE_UPPER = 2;

    /** Matches Android's default double-tap timeout used by Gboard's Caps Lock gesture. */
    private static final long SETTINGS_CACHE_TTL_MS = 1000L;
    private static final int LOOKAROUND_CHARS = 64;

    private static final String STRIP_CASE_CLASS =
            "dev.abotmaker.ramblerenhancements.RamblerSwiftKeyStripCase";

    public static final class WordSpan {
        public final int leftLen;
        public final int rightLen;
        public final String word;

        public WordSpan(int leftLen, int rightLen, String word) {
            this.leftLen = leftLen;
            this.rightLen = rightLen;
            this.word = word;
        }
    }

    private static final class CachedConfig {
        final long readAtMs;
        final boolean enabled;
        final boolean stripCaseEnabled;
        final boolean punctTrimEnabled;
        final boolean statsEnabled;

        CachedConfig(long readAtMs, boolean enabled, boolean stripCaseEnabled,
                boolean punctTrimEnabled, boolean statsEnabled) {
            this.readAtMs = readAtMs;
            this.enabled = enabled;
            this.stripCaseEnabled = stripCaseEnabled;
            this.punctTrimEnabled = punctTrimEnabled;
            this.statsEnabled = statsEnabled;
        }
    }

    private static volatile CachedConfig cachedConfig;
    private static volatile Method cachedStripCaseSetter;
    private static volatile boolean stripCaseSetterMissing;

    // Shift state mirror (UI thread only)
    private static int caseMode = CASE_NONE;
    private static long lastShiftPressMs;
    private static boolean shiftDown;
    private static boolean chordUsedDuringShift;
    private static boolean sawShiftPressDuringHold;
    private static boolean pushingCaseModeToStrip;

    // Typing stats: word typed before the last space/punctuation, checked on the next key.
    private static String pendingAutocorrectWord;

    private GboardSwiftKeyRuntime() {
    }

    /** Fast guard so soft-key hook skips reflection and lambda allocation when SwiftKey is OFF. */
    public static boolean shouldObserveSoftKeys(Object service) {
        if (!(service instanceof InputMethodService ims)) {
            return false;
        }
        try {
            CachedConfig cfg = configFor(ims, SystemClock.elapsedRealtime());
            if (!cfg.enabled) {
                if (caseMode != CASE_NONE) {
                    setCaseModeForceRestore(ims, CASE_NONE);
                }
                return false;
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Observes one soft-key event before Gboard handles it.
     *
     * @return always {@code false}: SwiftKey Mode never suppresses Gboard's native key handling,
     *         so Shift, Caps Lock and Shift+Backspace keep their stock behaviour.
     */
    public static boolean onSoftKeyEvent(
            Object service, String action, int code, Object payload) {
        if (!(service instanceof InputMethodService ims) || action == null) {
            return false;
        }
        try {
            long nowMs = SystemClock.elapsedRealtime();
            CachedConfig cfg = configFor(ims, nowMs);
            if (!cfg.enabled) {
                // Fully inert: nothing below may touch Gboard's keys or its strip. Clear our strip
                // residue exactly once on the transition, so switching SwiftKey Mode off restores
                // Gboard's own suggestions instead of leaving re-cased entries behind.
                if (caseMode != CASE_NONE) {
                    // Force the restore only when a casing was actually active: this hands the strip
                    // back to Gboard and leaves the @-mention / shortcut candidates alone.
                    setCaseModeForceRestore(ims, CASE_NONE);
                }
                return false;
            }
            boolean press = "PRESS".equals(action);

            // 1. Typing Stats (fail-closed in sensitive fields).
            if (cfg.statsEnabled && press && !isShiftKeyCode(code)) {
                recordTypingStats(ims, code, payload);
            }

            // 2. Smart space trim before punctuation (, . ? ! ; :)
            if (cfg.punctTrimEnabled && press && !isSensitiveField(ims.getCurrentInputEditorInfo())) {
                char punct = extractTrimPunctuation(code, payload);
                if (punct != 0) {
                    InputConnection ic = ims.getCurrentInputConnection();
                    if (ic != null && isNoSelection(ic)) {
                        CharSequence before = ic.getTextBeforeCursor(4, 0);
                        if (shouldTrimSpaceBeforePunctuation(before, punct)) {
                            ic.deleteSurroundingText(1, 0);
                        }
                    }
                }
            }

            // 3. SwiftKey-style Shift on the suggestion strip (mirror only, never suppress).
            if (!cfg.stripCaseEnabled) {
                if (caseMode != CASE_NONE) {
                    // Force the restore only when a casing was actually active: this hands the strip
                    // back to Gboard and leaves the @-mention / shortcut candidates alone.
                    setCaseModeForceRestore(ims, CASE_NONE);
                }
                return false;
            }
            if (code == ShiftDeleteSession.SHIFT_DOWN && "DOWN".equals(action)) {
                shiftDown = true;
                chordUsedDuringShift = false;
                sawShiftPressDuringHold = false;
                return false;
            }
            if (isShiftPressCode(code) && press) {
                sawShiftPressDuringHold = true;
                if (!chordUsedDuringShift) {
                    onShiftTap(ims, nowMs);
                }
                return false;
            }
            if (code == KeyEvent.KEYCODE_CAPS_LOCK && press) {
                setCaseMode(ims, CASE_UPPER);
                return false;
            }
            if (code == ShiftDeleteSession.SHIFT_UP && "UP".equals(action)) {
                boolean cleanTapWithoutPress = shiftDown && !chordUsedDuringShift
                        && !sawShiftPressDuringHold;
                shiftDown = false;
                chordUsedDuringShift = false;
                sawShiftPressDuringHold = false;
                if (cleanTapWithoutPress) {
                    onShiftTap(ims, nowMs);
                }
                return false;
            }
            if (!isShiftKeyCode(code)) {
                if (shiftDown) {
                    // Shift+Backspace, Shift+letter chords: not a Shift tap.
                    chordUsedDuringShift = true;
                }
                if (press) {
                    lastShiftPressMs = 0L;
                    // One-shot Shift releases after any other key; Caps Lock stays on unless
                    // Gboard emits lowercase text (meaning Gboard's own Shift/Caps Lock is off,
                    // e.g. after a slow second Shift tap).
                    if (caseMode == CASE_TITLE
                            || (caseMode == CASE_UPPER && isLowercaseTextPayload(payload))) {
                        setCaseMode(ims, CASE_NONE);
                    }
                }
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void onTouch(int actionMasked) {
        if (actionMasked == MotionEvent.ACTION_CANCEL) {
            shiftDown = false;
            chordUsedDuringShift = false;
            sawShiftPressDuringHold = false;
        }
    }

    public static void invalidateCache() {
        cachedConfig = null;
    }

    /** Current strip case mode (for tests and diagnostics). */
    public static int currentCaseMode() {
        return caseMode;
    }

    /**
     * Returns whether applied suggestions should append a trailing space. When master SwiftKey
     * Mode is disabled, always returns {@code true} (stock Gboard behaviour).
     */
    public static boolean isAutoSpaceEnabled(Context context) {
        if (context == null || !GboardSwiftKeySettings.readEnabled(context)) {
            return true;
        }
        return GboardSwiftKeySettings.readAutoSpaceEnabled(context);
    }

    static boolean isLowercaseTextPayload(Object payload) {
        if (!(payload instanceof CharSequence cs) || cs.length() == 0) {
            return false;
        }
        boolean hasLower = false;
        for (int i = 0; i < cs.length(); i++) {
            char c = cs.charAt(i);
            if (Character.isUpperCase(c)) {
                return false;
            }
            if (Character.isLowerCase(c)) {
                hasLower = true;
            }
        }
        return hasLower;
    }

    /**
     * Keeps the mirrored Shift state aligned when the strip runtime resets casing directly
     * (for example after tapping a re-cased suggestion).
     */
    public static void syncCaseModeFromStrip(int mode) {
        if (pushingCaseModeToStrip) {
            return;
        }
        int normalized = (mode == CASE_TITLE || mode == CASE_UPPER) ? mode : CASE_NONE;
        caseMode = normalized;
        if (normalized == CASE_NONE) {
            lastShiftPressMs = 0L;
            shiftDown = false;
            chordUsedDuringShift = false;
            sawShiftPressDuringHold = false;
        }
    }

    /** Resets transient Shift/word state on keyboard hide or input-view switch. */
    public static void onKeyboardSessionReset() {
        caseMode = CASE_NONE;
        lastShiftPressMs = 0L;
        shiftDown = false;
        chordUsedDuringShift = false;
        sawShiftPressDuringHold = false;
        pendingAutocorrectWord = null;
    }

    public static void resetForTesting() {
        cachedConfig = null;
        caseMode = CASE_NONE;
        lastShiftPressMs = 0L;
        shiftDown = false;
        chordUsedDuringShift = false;
        sawShiftPressDuringHold = false;
        pushingCaseModeToStrip = false;
        pendingAutocorrectWord = null;
    }

    /**
     * Cycles the strip's case once per Shift tap, the way SwiftKey does: lower → Title → UPPER →
     * lower. Every tap advances regardless of pace; the previous rule required the second tap
     * within the double-tap window, so a normal-paced second tap silently reset to lowercase
     * instead of reaching UPPER. Gboard's own double-tap Caps Lock is untouched: the events still
     * pass through, so a fast double tap both advances the cycle and engages Caps Lock, which
     * lands on UPPER either way.
     */
    public static int nextCaseModeOnShiftTap(int current, long sinceLastShiftTapMs) {
        if (current == CASE_NONE) {
            return CASE_TITLE;
        }
        if (current == CASE_TITLE) {
            return CASE_UPPER;
        }
        return CASE_NONE;
    }

    private static void onShiftTap(InputMethodService ims, long nowMs) {
        long since = lastShiftPressMs > 0L ? nowMs - lastShiftPressMs : -1L;
        lastShiftPressMs = nowMs;
        setCaseMode(ims, nextCaseModeOnShiftTap(caseMode, since));
    }

    /** Clears our strip state even when the target mode is lowercase (one-shot disable path). */
    private static void setCaseModeForceRestore(InputMethodService ims, int mode) {
        caseMode = mode;
        pushCaseModeToStrip(ims, mode, true);
    }

    private static void setCaseMode(InputMethodService ims, int mode) {
        if (caseMode == mode) {
            return;
        }
        caseMode = mode;
        pushCaseModeToStrip(ims, mode);
    }

    private static void pushCaseModeToStrip(Object service, int mode) {
        pushCaseModeToStrip(service, mode, false);
    }

    private static void pushCaseModeToStrip(Object service, int mode, boolean forceRestore) {
        if (stripCaseSetterMissing) {
            return;
        }
        try {
            Method m = cachedStripCaseSetter;
            if (m == null) {
                Class<?> cls = Class.forName(STRIP_CASE_CLASS);
                m = cls.getMethod("setShiftCaseMode", Object.class, int.class, boolean.class);
                cachedStripCaseSetter = m;
            }
            pushingCaseModeToStrip = true;
            try {
                m.invoke(null, service, Integer.valueOf(mode), Boolean.valueOf(forceRestore));
            } finally {
                pushingCaseModeToStrip = false;
            }
        } catch (ClassNotFoundException | NoSuchMethodException missing) {
            stripCaseSetterMissing = true;
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        }
    }

    // ---------------------------------------------------------------------------------------
    // Typing Stats
    // ---------------------------------------------------------------------------------------

    private static void recordTypingStats(InputMethodService ims, int code, Object payload) {
        if (isSensitiveField(ims.getCurrentInputEditorInfo())) {
            pendingAutocorrectWord = null;
            return;
        }
        InputConnection ic = ims.getCurrentInputConnection();
        // Resolve the previous word-end first: did Gboard replace what was typed?
        String pending = pendingAutocorrectWord;
        pendingAutocorrectWord = null;
        if (pending != null && ic != null) {
            String committed = lastWordBeforeTrailingBreak(ic.getTextBeforeCursor(LOOKAROUND_CHARS, 0));
            if (isAutocorrection(pending, committed)) {
                GboardSwiftKeyTypingStats.onAutocorrection(ims);
            }
        }
        char typed = typedChar(code, payload);
        if (typed != 0 && (Character.isLetterOrDigit(typed) || isCombiningOrJoiner(typed))) {
            GboardSwiftKeyTypingStats.onKeystroke(ims);
            return;
        }
        if (isWordBreakKey(code, typed) && ic != null) {
            CharSequence before = ic.getTextBeforeCursor(LOOKAROUND_CHARS, 0);
            String word = trailingWord(before);
            if (word != null) {
                GboardSwiftKeyTypingStats.onWordTyped(ims);
                pendingAutocorrectWord = word;
            }
        }
    }

    /** True when Gboard committed a different word than the one typed (case-insensitive). */
    public static boolean isAutocorrection(String typed, String committed) {
        if (typed == null || committed == null || typed.isEmpty() || committed.isEmpty()) {
            return false;
        }
        return !typed.equalsIgnoreCase(committed);
    }

    /** Word ending exactly at the cursor ({@code "say hello"} &rarr; {@code hello}). */
    public static String trailingWord(CharSequence before) {
        if (before == null || before.length() == 0) {
            return null;
        }
        int end = before.length();
        if (!isWordChar(before.charAt(end - 1))) {
            return null;
        }
        int start = end - 1;
        while (start > 0 && isWordChar(before.charAt(start - 1))) {
            start--;
        }
        return before.subSequence(start, end).toString();
    }

    /** Last word before trailing spaces/punctuation ({@code "say hello. "} &rarr; {@code hello}). */
    public static String lastWordBeforeTrailingBreak(CharSequence before) {
        if (before == null) {
            return null;
        }
        int end = before.length();
        while (end > 0 && !isWordChar(before.charAt(end - 1))) {
            end--;
        }
        if (end == 0 || end == before.length()) {
            // No break after the word: the user kept typing the same word.
            return null;
        }
        return trailingWord(before.subSequence(0, end));
    }

    public static boolean isSensitiveField(EditorInfo info) {
        if (info == null || GboardManualIncognitoRuntime.applyIncognitoPredicate(false)) {
            return true;
        }
        int type = info.inputType;
        int cls = type & InputType.TYPE_MASK_CLASS;
        int variation = type & InputType.TYPE_MASK_VARIATION;
        if (cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE) {
            return true;
        }
        if (cls == InputType.TYPE_CLASS_TEXT
                && (variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)) {
            return true;
        }
        return (info.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0;
    }

    private static char typedChar(int code, Object payload) {
        if (payload instanceof CharSequence cs && cs.length() == 1) {
            return cs.charAt(0);
        }
        if (code >= KeyEvent.KEYCODE_A && code <= KeyEvent.KEYCODE_Z) {
            return (char) ('a' + (code - KeyEvent.KEYCODE_A));
        }
        if (code >= KeyEvent.KEYCODE_0 && code <= KeyEvent.KEYCODE_9) {
            return (char) ('0' + (code - KeyEvent.KEYCODE_0));
        }
        if (code == KeyEvent.KEYCODE_SPACE) {
            return ' ';
        }
        return 0;
    }

    private static boolean isWordBreakKey(int code, char typed) {
        if (code == KeyEvent.KEYCODE_ENTER || code == KeyEvent.KEYCODE_SPACE) {
            return true;
        }
        return typed == ' ' || typed == '\n' || typed == ',' || typed == '.' || typed == '?'
                || typed == '!' || typed == ';' || typed == ':' || typed == '\u0964';
    }

    // ---------------------------------------------------------------------------------------
    // Smart space trim + shared helpers
    // ---------------------------------------------------------------------------------------

    /**
     * Extracts the cased word immediately touching the cursor ({@code hello|} or {@code he|llo}).
     * Returns {@code null} when preceded by whitespace ({@code hello |}), at start of line, or
     * when the word has no cased letters (e.g. pure digits or Bengali script).
     */
    public static WordSpan extractTouchingWord(CharSequence before, CharSequence after) {
        if (before == null || before.length() == 0) {
            return null;
        }
        int bLen = before.length();
        if (!isWordChar(before.charAt(bLen - 1))) {
            return null;
        }
        int leftStart = bLen - 1;
        while (leftStart > 0 && isWordChar(before.charAt(leftStart - 1))) {
            leftStart--;
        }
        int rightEnd = 0;
        if (after != null) {
            int aLen = after.length();
            while (rightEnd < aLen && isWordChar(after.charAt(rightEnd))) {
                rightEnd++;
            }
        }
        int leftLen = bLen - leftStart;
        String word = before.subSequence(leftStart, bLen).toString()
                + (rightEnd > 0 ? after.subSequence(0, rightEnd).toString() : "");
        if (!hasCasedLetter(word)) {
            return null;
        }
        return new WordSpan(leftLen, rightEnd, word);
    }

    /**
     * Returns true when {@code before} ends with a single trailing ASCII space directly after a
     * word/closing char (e.g. {@code "hello "}) and {@code punct} is a sentence/clause punctuation
     * mark that should attach cleanly without a leading gap.
     */
    public static boolean shouldTrimSpaceBeforePunctuation(CharSequence before, char punct) {
        if (!isTrimPunctuation(punct) || before == null || before.length() < 2) {
            return false;
        }
        int len = before.length();
        if (before.charAt(len - 1) != ' ') {
            return false;
        }
        char prev = before.charAt(len - 2);
        if (Character.isWhitespace(prev) || prev == '.' || prev == ',' || prev == '?'
                || prev == '!' || prev == ';' || prev == ':' || prev == '-' || prev == '('
                || prev == '[' || prev == '{' || prev == '"' || prev == '\'') {
            return false;
        }
        return Character.isLetterOrDigit(prev)
                || prev == ')' || prev == ']' || prev == '}' || prev == '\u201d'
                || (prev >= '\u0980' && prev <= '\u09ff');
    }

    static char extractTrimPunctuation(int code, Object payload) {
        if (payload instanceof CharSequence cs && cs.length() == 1) {
            char ch = cs.charAt(0);
            return isTrimPunctuation(ch) ? ch : 0;
        }
        if (code == KeyEvent.KEYCODE_COMMA) {
            return ',';
        }
        if (code == KeyEvent.KEYCODE_PERIOD) {
            return '.';
        }
        if (code == KeyEvent.KEYCODE_SEMICOLON) {
            return ';';
        }
        return 0;
    }

    private static boolean isTrimPunctuation(char c) {
        return c == ',' || c == '.' || c == '?' || c == '!' || c == ';' || c == ':' || c == '\u0964';
    }

    private static boolean isNoSelection(InputConnection ic) {
        CharSequence sel = ic.getSelectedText(0);
        return sel == null || sel.length() == 0;
    }

    private static boolean isShiftPressCode(int code) {
        return code == KeyEvent.KEYCODE_SHIFT_LEFT || code == KeyEvent.KEYCODE_SHIFT_RIGHT;
    }

    private static boolean isShiftKeyCode(int code) {
        return code == ShiftDeleteSession.SHIFT_DOWN
                || code == ShiftDeleteSession.SHIFT_UP
                || isShiftPressCode(code)
                || code == KeyEvent.KEYCODE_CAPS_LOCK;
    }

    private static boolean isWordChar(char c) {
        return Character.isLetterOrDigit(c)
                || c == '\''
                || c == '\u2019'
                || isCombiningOrJoiner(c);
    }

    private static boolean isCombiningOrJoiner(char c) {
        int type = Character.getType(c);
        return type == Character.NON_SPACING_MARK
                || type == Character.COMBINING_SPACING_MARK
                || c == '\u200c'
                || c == '\u200d';
    }

    private static boolean hasCasedLetter(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.toLowerCase(c) != Character.toUpperCase(c)) {
                return true;
            }
        }
        return false;
    }

    private static CachedConfig configFor(Context context, long nowMs) {
        CachedConfig existing = cachedConfig;
        if (existing != null && (nowMs - existing.readAtMs) < SETTINGS_CACHE_TTL_MS) {
            return existing;
        }
        boolean enabled = GboardSwiftKeySettings.readEnabled(context);
        boolean stripCase = enabled && GboardSwiftKeySettings.readShiftCaseEnabled(context);
        boolean punctTrim = enabled && GboardSwiftKeySettings.readPunctTrimEnabled(context);
        boolean stats = enabled && GboardSwiftKeySettings.readTypingStatsEnabled(context);
        CachedConfig fresh = new CachedConfig(nowMs, enabled, stripCase, punctTrim, stats);
        cachedConfig = fresh;
        return fresh;
    }
}
