package dev.jason.gboardpatches.extension.swiftkey;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.*;
import java.lang.reflect.Method;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoRuntime;
import dev.jason.gboardpatches.extension.shiftdelete.ShiftDeleteSession;

public final class GboardSwiftKeyRuntime {
    public static final int CASE_NONE = 0, CASE_TITLE = 1, CASE_UPPER = 2, CASE_LOWER = 3;
    static final int KEYCODE_GBOARD_LOCK_SHIFT = -0x271c, KEYCODE_GBOARD_UNLOCK_SHIFT = -0x271d;
    private static final long SETTINGS_CACHE_TTL_MS = 1000L, ORPHAN_CHORD_PRESS_WINDOW_MS = 250L;
    private static final int LOOKAROUND_CHARS = 64;
    private static final String STRIP_CASE_CLASS = "dev.abotmaker.ramblerenhancements.RamblerSwiftKeyStripCase";
    private static final String[] AUTO_CAP_SUFFIXES = {"'m", "'ll", "'ve", "'d", "\u2019m", "\u2019ll", "\u2019ve", "\u2019d", ""};

    public static final class WordSpan {
        public final int leftLen, rightLen; public final String word;
        public WordSpan(int leftLen, int rightLen, String word) { this.leftLen = leftLen; this.rightLen = rightLen; this.word = word; }
    }

    private static final class CachedConfig {
        final long readAtMs;
        final boolean enabled, stripCaseEnabled, punctTrimEnabled, shortcutsEnabled, statsEnabled;
        final boolean quickPredictSpaceEnabled, backspaceUndoEnabled, autoCapIEnabled, shortcutSpaceExpandEnabled;
        CachedConfig(long t, boolean en, boolean sc, boolean pt, boolean sh, boolean st, boolean qp, boolean bu, boolean ac, boolean ss) {
            readAtMs = t; enabled = en; stripCaseEnabled = sc; punctTrimEnabled = pt; shortcutsEnabled = sh;
            statsEnabled = st; quickPredictSpaceEnabled = qp; backspaceUndoEnabled = bu; autoCapIEnabled = ac; shortcutSpaceExpandEnabled = ss;
        }
    }

    private static volatile CachedConfig cachedConfig;
    private static volatile Class<?> stripClass;
    private static volatile boolean stripClassMissing, lastPushedFeatureEnabled, hasPushedFeatureEnabled;
    private static int caseMode = CASE_NONE, shiftDownDepth;
    private static long lastShiftPressMs, lastShiftChordUpMs = -1L;
    private static boolean chordUsedDuringShift, sawShiftActionInHold, pushingCaseModeToStrip;
    private static String pendingAutocorrectWord;
    /**
     * True only when the trailing space in front of the cursor came from the user's Space key or a
     * Rambler strip commit. Gboard's own auto-space after a picked suggestion stays false: Gboard
     * removes that space itself on punctuation, and trimming it twice replaced the word's last glyph.
     */
    private static volatile boolean spacePendingTrim;
    /** Up to 3 characters immediately preceding the pending space; null means accept any word tail. */
    private static volatile String pendingSpaceAnchor;

    private GboardSwiftKeyRuntime() {}

    public static boolean shouldObserveSoftKeys(Object service) {
        if (!(service instanceof InputMethodService ims)) return false;
        try {
            CachedConfig cfg = configFor(ims, SystemClock.elapsedRealtime());
            pushFeatureEnabledToStrip(cfg.stripCaseEnabled);
            if (!cfg.enabled) { if (caseMode != CASE_NONE) setCaseModeForceRestore(ims, CASE_NONE); return false; }
            return true;
        } catch (Throwable ignored) { return false; }
    }

    public static boolean onSoftKeyEvent(Object service, String action, int code, Object payload) {
        if (!(service instanceof InputMethodService ims) || action == null) return false;
        try {
            if (isRidmikComposing()) return false;
            long nowMs = SystemClock.elapsedRealtime(); CachedConfig cfg = configFor(ims, nowMs);
            pushFeatureEnabledToStrip(cfg.stripCaseEnabled);
            if (!cfg.enabled) { if (caseMode != CASE_NONE) setCaseModeForceRestore(ims, CASE_NONE); return false; }
            boolean press = "PRESS".equals(action), doubleTap = "DOUBLE_TAP".equals(action), longPress = "LONG_PRESS".equals(action);
            if (code == ShiftDeleteSession.SHIFT_DOWN && "DOWN".equals(action)) {
                if (++shiftDownDepth == 1) { chordUsedDuringShift = false; sawShiftActionInHold = false; }
                return false;
            }
            if (code == ShiftDeleteSession.SHIFT_UP && "UP".equals(action)) {
                boolean cleanTap = shiftDownDepth == 1 && !chordUsedDuringShift && !sawShiftActionInHold;
                if (chordUsedDuringShift) lastShiftChordUpMs = nowMs;
                if ((shiftDownDepth = Math.max(0, shiftDownDepth - 1)) == 0) { chordUsedDuringShift = false; sawShiftActionInHold = false; }
                if (cleanTap && cfg.stripCaseEnabled) onShiftTap(ims, nowMs);
                return false;
            }
            if (!isShiftKeyCode(code) && shiftDownDepth > 0) chordUsedDuringShift = true;
            if (cfg.statsEnabled && press && !isShiftKeyCode(code)) recordTypingStats(ims, code, payload);
            boolean nonSensitive = !isSensitiveField(ims.getCurrentInputEditorInfo());
            char punct = press && !isShiftKeyCode(code) ? extractTrimPunctuation(code, payload) : 0;
            boolean spacePress = press && shiftDownDepth == 0 && (code == KeyEvent.KEYCODE_SPACE
                    || (payload instanceof CharSequence cs && cs.length() == 1 && cs.charAt(0) == ' '));
            boolean allowSmartTrim = spacePendingTrim;
            String trimAnchor = pendingSpaceAnchor;
            if (press && !isShiftKeyCode(code) && !spacePress) { spacePendingTrim = false; pendingSpaceAnchor = null; }
            if (cfg.backspaceUndoEnabled && press && code == KeyEvent.KEYCODE_DEL && shiftDownDepth == 0 && nonSensitive
                    && Boolean.TRUE.equals(callStrip("tryUndoLastSuggestionOnBackspace", new Class<?>[] {Object.class}, ims))) {
                pendingAutocorrectWord = null; lastShiftPressMs = 0L;
                if (caseMode != CASE_NONE) setCaseMode(ims, CASE_NONE, caseMode != CASE_UPPER);
                return true;
            }
            if (press && nonSensitive && (cfg.autoCapIEnabled || cfg.punctTrimEnabled)) {
                InputConnection ic = punct != 0 ? ims.getCurrentInputConnection() : null;
                if (ic != null && isNoSelection(ic)) {
                    if (cfg.autoCapIEnabled) tryAutoCapStandaloneI(ic);
                    if (cfg.punctTrimEnabled && punct != 0 && allowSmartTrim) {
                        CharSequence beforePunct = ic.getTextBeforeCursor(4, 0);
                        if (shouldTrimSpaceBeforePunctuation(beforePunct, punct) && matchesAnchor(beforePunct, trimAnchor)) {
                            // Finish any composing region (e.g. a just-applied suggestion) before trimming the
                            // separator, so web/JS editors never fold the trailing space into the word's last glyph.
                            ic.finishComposingText();
                            ic.deleteSurroundingText(1, 0);
                        }
                    }
                }
            }
            if (press && code == KeyEvent.KEYCODE_SPACE && shiftDownDepth == 0 && nonSensitive) {
                if (cfg.shortcutsEnabled && cfg.shortcutSpaceExpandEnabled
                        && Boolean.TRUE.equals(callStrip("tryExpandShortcutOnSpacebar", new Class<?>[] {Object.class}, ims))) return clearAfterCommit();
                if ((cfg.stripCaseEnabled && caseMode != CASE_NONE) || cfg.quickPredictSpaceEnabled) {
                    Integer res = callStripInt("tryCommitCenterOnSpacebar", new Class<?>[] {Object.class, boolean.class}, ims, cfg.quickPredictSpaceEnabled);
                    if (res != null && res != 0) return clearAfterCommit();
                }
                if (cfg.autoCapIEnabled) { InputConnection ic = ims.getCurrentInputConnection(); if (ic != null && isNoSelection(ic)) tryAutoCapStandaloneI(ic); }
            }
            if (spacePress && nonSensitive) {
                String anchor = null;
                if (cfg.punctTrimEnabled) {
                    InputConnection ic = ims.getCurrentInputConnection();
                    anchor = ic != null ? extractAnchorBeforeSpace(ic.getTextBeforeCursor(4, 0)) : null;
                }
                pendingSpaceAnchor = anchor;
                spacePendingTrim = true;
            } else if (spacePress) {
                pendingSpaceAnchor = null;
                spacePendingTrim = false;
            }
            if (!cfg.stripCaseEnabled) {
                if (caseMode != CASE_NONE) setCaseModeForceRestore(ims, CASE_NONE);
                if (press && !isShiftKeyCode(code)) callStrip("onNonShiftKeyPressed", new Class<?>[] {Object.class, int.class}, ims, code);
                return false;
            }
            if (isShiftPressCode(code) && (press || doubleTap || longPress)) {
                if (press && (code == KeyEvent.KEYCODE_SHIFT_LEFT || code == KeyEvent.KEYCODE_SHIFT_RIGHT)
                        && shiftDownDepth == 0 && lastShiftChordUpMs >= 0L && (nowMs - lastShiftChordUpMs) >= 0L
                        && (nowMs - lastShiftChordUpMs) < ORPHAN_CHORD_PRESS_WINDOW_MS) return false;
                lastShiftChordUpMs = -1L;
                boolean duplicate = shiftDownDepth > 0 && sawShiftActionInHold;
                boolean capsOverride = (doubleTap || longPress) && (code == KeyEvent.KEYCODE_CAPS_LOCK || code == KEYCODE_GBOARD_LOCK_SHIFT);
                if (shiftDownDepth > 0) sawShiftActionInHold = true;
                if (!chordUsedDuringShift && (!duplicate || capsOverride)) {
                    if (code == KEYCODE_GBOARD_LOCK_SHIFT) onLockShift(ims);
                    else if (code == KEYCODE_GBOARD_UNLOCK_SHIFT) onUnlockShift(ims);
                    else if (code == KeyEvent.KEYCODE_CAPS_LOCK) onCapsLockGesture(ims, doubleTap || longPress);
                    else onShiftTap(ims, nowMs);
                }
                return false;
            }
            if (!isShiftKeyCode(code) && press) {
                lastShiftPressMs = 0L; lastShiftChordUpMs = -1L;
                callStrip("onNonShiftKeyPressed", new Class<?>[] {Object.class, int.class}, ims, code);
                if (caseMode == CASE_TITLE || caseMode == CASE_LOWER
                        || (caseMode == CASE_UPPER && (isLowercaseTextPayload(payload) || code < 0))) setCaseMode(ims, CASE_NONE, false);
            }
            return false;
        } catch (Throwable ignored) { return false; }
    }

    private static boolean clearAfterCommit() {
        pendingAutocorrectWord = null; lastShiftPressMs = 0L; caseMode = CASE_NONE;
        spacePendingTrim = false; pendingSpaceAnchor = null;
        return true;
    }

    public static void onTouch(int actionMasked) {
        if (actionMasked == MotionEvent.ACTION_DOWN || actionMasked == MotionEvent.ACTION_CANCEL)
            clearShiftTrackers(false, actionMasked == MotionEvent.ACTION_CANCEL);
    }

    public static void invalidateCache() { cachedConfig = null; }

    /** Gboard committed one of its own suggestions; its tracked auto-space must be trimmed by Gboard. */
    public static void noteNativeSuggestionAccepted() { spacePendingTrim = false; pendingSpaceAnchor = null; }

    /** Rambler's strip committed text; allow smart trim when that commit ended with our own trailing space. */
    public static void noteSuggestionCommitted(boolean trailingSpace) { pendingSpaceAnchor = null; spacePendingTrim = trailingSpace; }

    /** Rambler's strip committed text with an optional pre-space tail anchor to guard against stale cursor moves. */
    public static void noteSuggestionCommitted(boolean trailingSpace, String anchor) {
        pendingSpaceAnchor = trailingSpace ? anchor : null;
        spacePendingTrim = trailingSpace;
    }

    static String extractAnchorBeforeSpace(CharSequence before) {
        if (before == null || before.length() == 0) return "";
        int end = before.length();
        if (before.charAt(end - 1) == ' ') end--;
        if (end <= 0) return "";
        return before.subSequence(Math.max(0, end - 3), end).toString();
    }

    private static boolean matchesAnchor(CharSequence before, String anchor) {
        if (anchor == null) return true;
        if (anchor.isEmpty() || before == null || before.length() < 2 || before.charAt(before.length() - 1) != ' ') return false;
        return extractAnchorBeforeSpace(before).equals(anchor);
    }

    public static boolean isSpacePendingTrimForTesting() { return spacePendingTrim; }

    public static void onSettingsChanged(Context context) {
        cachedConfig = null;
        pushFeatureEnabledToStrip(context != null && GboardSwiftKeySettings.readEnabled(context) && GboardSwiftKeySettings.readShiftCaseEnabled(context));
    }

    public static int currentCaseMode() { return caseMode; }
    static int shiftDownDepthForTesting() { return shiftDownDepth; }
    static boolean chordUsedDuringShiftForTesting() { return chordUsedDuringShift; }
    public static boolean isAutoSpaceEnabled(Context c) { return c == null || !GboardSwiftKeySettings.readEnabled(c) || GboardSwiftKeySettings.readAutoSpaceEnabled(c); }

    static boolean isLowercaseTextPayload(Object payload) {
        if (!(payload instanceof CharSequence cs) || cs.length() == 0) return false;
        boolean hasLower = false;
        for (int i = 0; i < cs.length(); i++) { char c = cs.charAt(i); if (Character.isUpperCase(c)) return false; if (Character.isLowerCase(c)) hasLower = true; }
        return hasLower;
    }

    public static void syncCaseModeFromStrip(int mode) {
        if (pushingCaseModeToStrip) return;
        int normalized = (mode == CASE_TITLE || mode == CASE_UPPER || mode == CASE_LOWER) ? mode : CASE_NONE;
        if ((caseMode = normalized) == CASE_NONE) clearShiftTrackers(true, true);
    }

    public static void onKeyboardSessionReset() {
        GboardSwiftKeyTypingStats.flushPending(); caseMode = CASE_NONE; clearShiftTrackers(true, true); pendingAutocorrectWord = null; spacePendingTrim = false; pendingSpaceAnchor = null;
    }

    public static void resetForTesting() {
        cachedConfig = null; caseMode = CASE_NONE; clearShiftTrackers(true, true);
        pushingCaseModeToStrip = lastPushedFeatureEnabled = hasPushedFeatureEnabled = false; pendingAutocorrectWord = null; spacePendingTrim = false; pendingSpaceAnchor = null;
    }

    private static void clearShiftTrackers(boolean clearPress, boolean clearChordUp) {
        if (clearPress) lastShiftPressMs = 0L; if (clearChordUp) lastShiftChordUpMs = -1L;
        shiftDownDepth = 0; chordUsedDuringShift = false; sawShiftActionInHold = false;
    }

    public static int nextCaseModeOnShiftTap(int current, long sinceLastShiftTapMs) {
        return current == CASE_NONE ? CASE_TITLE : current == CASE_TITLE ? CASE_UPPER : CASE_NONE;
    }

    private static void onShiftTap(InputMethodService ims, long nowMs) {
        long since = lastShiftPressMs > 0L ? nowMs - lastShiftPressMs : -1L; lastShiftPressMs = nowMs;
        Integer adv = callStripInt("advanceOnShiftTap", new Class<?>[] {Object.class}, ims);
        if (adv != null) caseMode = adv; else setCaseMode(ims, nextCaseModeOnShiftTap(caseMode, since), true);
    }

    private static void onCapsLockGesture(InputMethodService ims, boolean fromDoubleOrLong) {
        lastShiftPressMs = 0L;
        Integer toggled = callStripInt("onCapsLockGesture", new Class<?>[] {Object.class, boolean.class}, ims, fromDoubleOrLong);
        if (toggled == null && !fromDoubleOrLong) toggled = callStripInt("toggleCapsLock", new Class<?>[] {Object.class}, ims);
        if (toggled != null) caseMode = toggled; else setCaseMode(ims, (!fromDoubleOrLong && caseMode == CASE_UPPER) ? CASE_NONE : CASE_UPPER, true);
    }

    private static void onLockShift(InputMethodService ims) {
        lastShiftPressMs = 0L; Integer l = callStripInt("lockShift", new Class<?>[] {Object.class}, ims);
        if (l != null) caseMode = l; else setCaseMode(ims, CASE_UPPER, true);
    }

    private static void onUnlockShift(InputMethodService ims) {
        lastShiftPressMs = 0L; Integer u = callStripInt("unlockShift", new Class<?>[] {Object.class}, ims);
        if (u != null) caseMode = u; else setCaseMode(ims, CASE_NONE, true);
    }

    private static void setCaseModeForceRestore(InputMethodService ims, int mode) {
        caseMode = mode; callStrip("setShiftCaseMode", new Class<?>[] {Object.class, int.class, boolean.class, boolean.class}, ims, mode, true, false);
    }

    private static void setCaseMode(InputMethodService ims, int mode, boolean syncShiftKey) {
        if (caseMode == mode) return;
        caseMode = mode; callStrip("setShiftCaseMode", new Class<?>[] {Object.class, int.class, boolean.class, boolean.class}, ims, mode, false, syncShiftKey);
    }

    private static Integer callStripInt(String name, Class<?>[] types, Object... args) {
        Object res = callStrip(name, types, args); return res instanceof Integer ? (Integer) res : null;
    }

    private static Object callStrip(String name, Class<?>[] types, Object... args) {
        Method m = findStripMethod(name, types); if (m == null) return null;
        pushingCaseModeToStrip = true;
        try { return m.invoke(null, args); } catch (Throwable ignored) { return null; } finally { pushingCaseModeToStrip = false; }
    }

    private static void pushFeatureEnabledToStrip(boolean enabled) {
        if (hasPushedFeatureEnabled && lastPushedFeatureEnabled == enabled) return;
        Method m = findStripMethod("setFeatureEnabled", boolean.class); if (m == null) return;
        try { m.invoke(null, enabled); lastPushedFeatureEnabled = enabled; hasPushedFeatureEnabled = true; } catch (Throwable ignored) {}
    }

    private static Method findStripMethod(String name, Class<?>... types) {
        if (stripClassMissing) return null;
        Class<?> cls = stripClass;
        if (cls == null) {
            try { cls = stripClass = Class.forName(STRIP_CASE_CLASS); }
            catch (ClassNotFoundException missing) { stripClassMissing = true; return null; }
            catch (Throwable ignored) { return null; }
        }
        return GboardReflect.findMethod(cls, name, types);
    }

    private static void recordTypingStats(InputMethodService ims, int code, Object payload) {
        if (isSensitiveField(ims.getCurrentInputEditorInfo()) || code == KeyEvent.KEYCODE_DEL || code < 0) { pendingAutocorrectWord = null; return; }
        InputConnection ic = ims.getCurrentInputConnection(); String pending = pendingAutocorrectWord; pendingAutocorrectWord = null;
        if (pending != null && ic != null && isAutocorrection(pending, lastWordBeforeTrailingBreak(ic.getTextBeforeCursor(LOOKAROUND_CHARS, 0))))
            GboardSwiftKeyTypingStats.onAutocorrection(ims);
        char typed = typedChar(code, payload);
        if (typed != 0 && (Character.isLetterOrDigit(typed) || isCombiningOrJoiner(typed))) { GboardSwiftKeyTypingStats.onKeystroke(ims); return; }
        if ((code == KeyEvent.KEYCODE_ENTER || code == KeyEvent.KEYCODE_SPACE || typed == ' ' || typed == '\n' || isTrimPunctuation(typed)) && ic != null) {
            String word = trailingWord(ic.getTextBeforeCursor(LOOKAROUND_CHARS, 0));
            if (word != null) { GboardSwiftKeyTypingStats.onWordTyped(ims); pendingAutocorrectWord = word; }
        }
    }

    public static boolean isAutocorrection(String typed, String committed) {
        return typed != null && committed != null && !typed.isEmpty() && !committed.isEmpty() && !typed.equalsIgnoreCase(committed);
    }

    public static String trailingWord(CharSequence before) {
        if (before == null || before.length() == 0) return null;
        int end = before.length(); if (!isWordChar(before.charAt(end - 1))) return null;
        int start = end - 1; while (start > 0 && isWordChar(before.charAt(start - 1))) start--;
        return before.subSequence(start, end).toString();
    }

    public static String lastWordBeforeTrailingBreak(CharSequence before) {
        if (before == null) return null;
        int end = before.length(); while (end > 0 && !isWordChar(before.charAt(end - 1))) end--;
        return (end == 0 || end == before.length()) ? null : trailingWord(before.subSequence(0, end));
    }

    public static boolean isSensitiveField(EditorInfo info) {
        if (info == null || GboardManualIncognitoRuntime.applyIncognitoPredicate(false)) return true;
        int cls = info.inputType & InputType.TYPE_MASK_CLASS, var = info.inputType & InputType.TYPE_MASK_VARIATION;
        return cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE
                || (cls == InputType.TYPE_CLASS_TEXT && (var == InputType.TYPE_TEXT_VARIATION_PASSWORD
                        || var == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD || var == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD))
                || (info.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0;
    }

    private static char typedChar(int code, Object payload) {
        if (payload instanceof CharSequence cs && cs.length() == 1) return cs.charAt(0);
        if (code >= KeyEvent.KEYCODE_A && code <= KeyEvent.KEYCODE_Z) return (char) ('a' + code - KeyEvent.KEYCODE_A);
        if (code >= KeyEvent.KEYCODE_0 && code <= KeyEvent.KEYCODE_9) return (char) ('0' + code - KeyEvent.KEYCODE_0);
        return code == KeyEvent.KEYCODE_SPACE ? ' ' : 0;
    }

    public static WordSpan extractTouchingWord(CharSequence before, CharSequence after) {
        if (before == null || before.length() == 0) return null;
        int bLen = before.length(); if (!isWordChar(before.charAt(bLen - 1))) return null;
        int leftStart = bLen - 1; while (leftStart > 0 && isWordChar(before.charAt(leftStart - 1))) leftStart--;
        int rightEnd = 0; if (after != null) while (rightEnd < after.length() && isWordChar(after.charAt(rightEnd))) rightEnd++;
        String word = before.subSequence(leftStart, bLen).toString() + (rightEnd > 0 ? after.subSequence(0, rightEnd).toString() : "");
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i); if (Character.toLowerCase(c) != Character.toUpperCase(c)) return new WordSpan(bLen - leftStart, rightEnd, word);
        }
        return null;
    }

    public static boolean shouldTrimSpaceBeforePunctuation(CharSequence before, char punct) {
        if (!isTrimPunctuation(punct) || before == null || before.length() < 2 || before.charAt(before.length() - 1) != ' ') return false;
        char prev = before.charAt(before.length() - 2);
        if (Character.isWhitespace(prev) || ".,?!;:-([{\"'".indexOf(prev) >= 0) return false;
        return Character.isLetterOrDigit(prev) || ")]}\u201d\u2019%".indexOf(prev) >= 0 || (prev >= '\u0980' && prev <= '\u09ff');
    }

    public static String autoCapStandaloneISuffix(CharSequence before, CharSequence after) {
        if (before == null || before.length() == 0 || (after != null && after.length() > 0 && isWordChar(after.charAt(0)))) return null;
        int end = before.length(); String tail = before.subSequence(Math.max(0, end - 5), end).toString();
        for (String suffix : AUTO_CAP_SUFFIXES) {
            int tokLen = 1 + suffix.length(); if (tail.length() < tokLen) continue;
            String sub = tail.substring(tail.length() - tokLen);
            if (sub.charAt(0) != 'i' || (!suffix.isEmpty() && !sub.substring(1).equalsIgnoreCase(suffix))) continue;
            int idxBefore = end - tokLen - 1; if (idxBefore < 0) return sub.substring(1);
            char prev = before.charAt(idxBefore);
            if (Character.isWhitespace(prev) || "([{\u201c\u2018\u2014\u2013".indexOf(prev) >= 0
                    || (prev == '"' && (idxBefore == 0 || Character.isWhitespace(before.charAt(idxBefore - 1))))) return sub.substring(1);
            return null;
        }
        return null;
    }

    private static void tryAutoCapStandaloneI(InputConnection ic) {
        String suffix = autoCapStandaloneISuffix(ic.getTextBeforeCursor(8, 0), ic.getTextAfterCursor(2, 0)); if (suffix == null) return;
        ic.beginBatchEdit();
        try { ic.finishComposingText(); if (ic.deleteSurroundingText(1 + suffix.length(), 0)) ic.commitText("I" + suffix, 1); }
        finally { ic.endBatchEdit(); }
    }

    static char extractTrimPunctuation(int code, Object payload) {
        if (payload instanceof CharSequence cs && cs.length() == 1) { char ch = cs.charAt(0); return isTrimPunctuation(ch) ? ch : 0; }
        return code == KeyEvent.KEYCODE_COMMA ? ',' : code == KeyEvent.KEYCODE_PERIOD ? '.' : code == KeyEvent.KEYCODE_SEMICOLON ? ';' : 0;
    }

    private static boolean isTrimPunctuation(char c) { return ",.?!;:\u0964".indexOf(c) >= 0; }
    private static boolean isNoSelection(InputConnection ic) { CharSequence sel = ic.getSelectedText(0); return sel == null || sel.length() == 0; }
    private static boolean isShiftPressCode(int code) {
        return code == KeyEvent.KEYCODE_SHIFT_LEFT || code == KeyEvent.KEYCODE_SHIFT_RIGHT
                || code == KeyEvent.KEYCODE_CAPS_LOCK || code == KEYCODE_GBOARD_LOCK_SHIFT || code == KEYCODE_GBOARD_UNLOCK_SHIFT;
    }
    private static boolean isShiftKeyCode(int code) { return code == ShiftDeleteSession.SHIFT_DOWN || code == ShiftDeleteSession.SHIFT_UP || isShiftPressCode(code); }
    private static boolean isWordChar(char c) { return Character.isLetterOrDigit(c) || c == '\'' || c == '\u2019' || isCombiningOrJoiner(c); }
    private static boolean isCombiningOrJoiner(char c) {
        int t = Character.getType(c); return t == Character.NON_SPACING_MARK || t == Character.COMBINING_SPACING_MARK || c == '\u200c' || c == '\u200d';
    }

    private static volatile Method cachedRidmikIsComposing;
    private static volatile boolean ridmikProbeDone;

    private static boolean isRidmikComposing() {
        Method m = cachedRidmikIsComposing;
        if (m == null && !ridmikProbeDone) {
            ridmikProbeDone = true;
            try {
                Class<?> cls = Class.forName("dev.abotmaker.ramblerenhancements.RamblerRidmikImeRuntime");
                m = cls.getMethod("isActivelyComposing");
                cachedRidmikIsComposing = m;
            } catch (Throwable ignored) {}
        }
        if (m == null) return false;
        try { return Boolean.TRUE.equals(m.invoke(null)); } catch (Throwable ignored) { return false; }
    }

    private static CachedConfig configFor(Context context, long nowMs) {
        CachedConfig existing = cachedConfig;
        if (existing != null && (nowMs - existing.readAtMs) < SETTINGS_CACHE_TTL_MS) return existing;
        boolean en = GboardSwiftKeySettings.readEnabled(context);
        return cachedConfig = new CachedConfig(nowMs, en,
                en && GboardSwiftKeySettings.readShiftCaseEnabled(context),
                en && GboardSwiftKeySettings.readPunctTrimEnabled(context),
                en && GboardSwiftKeySettings.readShortcutsEnabled(context),
                en && GboardSwiftKeySettings.readTypingStatsEnabled(context),
                en && GboardSwiftKeySettings.readQuickPredictSpaceEnabled(context),
                en && GboardSwiftKeySettings.readBackspaceUndoSuggestionEnabled(context),
                en && GboardSwiftKeySettings.readAutoCapIEnabled(context),
                en && GboardSwiftKeySettings.readShortcutsEnabled(context) && GboardSwiftKeySettings.readShortcutSpaceExpandEnabled(context));
    }
}
