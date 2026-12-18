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
 *   <li><b>SwiftKey-style Shift on the suggestion strip:</b> Mirrors Gboard's Shift / Caps Lock
 *       state cleanly (1-tap Shift cycles Title Case &rarr; ALL CAPS &rarr; lowercase) and re-cases
 *       live suggestions and next-word predictions. Selecting a chip or pressing Spacebar commits
 *       the re-cased center word and drops single Shift back to lowercase while keeping Caps Lock
 *       active until Shift is tapped again.</li>
 *   <li><b>Quick Prediction Insert &amp; Backspace Undo:</b> Optional Spacebar insertion of the
 *       highlighted center prediction and single-tap Backspace undo of the last accepted
 *       suggestion or shortcut expansion.</li>
 *   <li><b>Smart Spacing, Auto-cap &ldquo;I&rdquo; &amp; Spacebar Shortcuts:</b> Optional
 *       smart space trim before punctuation, auto-capitalization of standalone {@code i} /
 *       contractions, and Spacebar expansion of exact-matching text shortcuts.</li>
 *   <li><b>Typing Stats:</b> On-device counters including stock Gboard suggestions, never counted
 *       in password, PIN/number, or incognito fields.</li>
 * </ol>
 */
public final class GboardSwiftKeyRuntime {
    /** Strip case modes, mirrored from Gboard's Shift key state. */
    public static final int CASE_NONE = 0;
    public static final int CASE_TITLE = 1;
    public static final int CASE_UPPER = 2;
    public static final int CASE_LOWER = 3;
    static final int KEYCODE_GBOARD_LOCK_SHIFT = -0x271c;
    static final int KEYCODE_GBOARD_UNLOCK_SHIFT = -0x271d;

    /** Matches Android's default double-tap timeout used by Gboard's Caps Lock gesture. */
    private static final long SETTINGS_CACHE_TTL_MS = 1000L;
    private static final long ORPHAN_CHORD_PRESS_WINDOW_MS = 250L;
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
        final boolean shortcutsEnabled;
        final boolean statsEnabled;
        final boolean quickPredictSpaceEnabled;
        final boolean backspaceUndoEnabled;
        final boolean autoCapIEnabled;
        final boolean shortcutSpaceExpandEnabled;

        CachedConfig(
                long readAtMs,
                boolean enabled,
                boolean stripCaseEnabled,
                boolean punctTrimEnabled,
                boolean shortcutsEnabled,
                boolean statsEnabled,
                boolean quickPredictSpaceEnabled,
                boolean backspaceUndoEnabled,
                boolean autoCapIEnabled,
                boolean shortcutSpaceExpandEnabled) {
            this.readAtMs = readAtMs;
            this.enabled = enabled;
            this.stripCaseEnabled = stripCaseEnabled;
            this.punctTrimEnabled = punctTrimEnabled;
            this.shortcutsEnabled = shortcutsEnabled;
            this.statsEnabled = statsEnabled;
            this.quickPredictSpaceEnabled = quickPredictSpaceEnabled;
            this.backspaceUndoEnabled = backspaceUndoEnabled;
            this.autoCapIEnabled = autoCapIEnabled;
            this.shortcutSpaceExpandEnabled = shortcutSpaceExpandEnabled;
        }
    }

    private static volatile CachedConfig cachedConfig;
    private static volatile Method cachedStripCaseSetter;
    private static volatile Method cachedStripAdvanceShiftTap;
    private static volatile Method cachedStripCapsLockGesture;
    private static volatile Method cachedStripToggleCapsLock;
    private static volatile Method cachedStripLockShift;
    private static volatile Method cachedStripUnlockShift;
    private static volatile Method cachedStripSpacebarCommit;
    private static volatile Method cachedStripShortcutSpaceExpand;
    private static volatile Method cachedStripBackspaceUndo;
    private static volatile Method cachedStripNonShiftKey;
    private static volatile Method cachedStripFeatureSetter;
    private static volatile boolean stripCaseSetterMissing;
    private static volatile boolean stripAdvanceMissing;
    private static volatile boolean stripCapsLockGestureMissing;
    private static volatile boolean stripToggleCapsLockMissing;
    private static volatile boolean stripLockShiftMissing;
    private static volatile boolean stripUnlockShiftMissing;
    private static volatile boolean stripSpacebarCommitMissing;
    private static volatile boolean stripShortcutSpaceExpandMissing;
    private static volatile boolean stripBackspaceUndoMissing;
    private static volatile boolean stripNonShiftKeyMissing;
    private static volatile boolean stripFeatureSetterMissing;
    private static boolean lastPushedFeatureEnabled;
    private static boolean hasPushedFeatureEnabled;

    // Shift state mirror (UI thread only)
    private static int caseMode = CASE_NONE;
    private static long lastShiftPressMs;
    private static long lastShiftChordUpMs = -1L;
    private static int shiftDownDepth;
    private static boolean chordUsedDuringShift;
    private static boolean sawShiftActionInHold;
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
            pushFeatureEnabledToStrip(cfg.stripCaseEnabled);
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
     * @return {@code true} to suppress Gboard's native Spacebar or Backspace action when SwiftKey
     *         Mode already committed a re-cased suggestion, shortcut expansion, or Backspace undo;
     *         always {@code false} for Shift keys.
     */
    public static boolean onSoftKeyEvent(
            Object service, String action, int code, Object payload) {
        if (!(service instanceof InputMethodService ims) || action == null) {
            return false;
        }
        try {
            long nowMs = SystemClock.elapsedRealtime();
            CachedConfig cfg = configFor(ims, nowMs);
            pushFeatureEnabledToStrip(cfg.stripCaseEnabled);
            if (!cfg.enabled) {
                // Fully inert: nothing below may touch Gboard's keys or its strip. Clear our strip
                // residue exactly once on the transition, so switching SwiftKey Mode off restores
                // Gboard's own suggestions instead of leaving re-cased entries behind.
                if (caseMode != CASE_NONE) {
                    setCaseModeForceRestore(ims, CASE_NONE);
                }
                return false;
            }
            boolean press = "PRESS".equals(action);
            boolean doubleTap = "DOUBLE_TAP".equals(action);
            boolean longPress = "LONG_PRESS".equals(action);

            // Track Shift hold/release independently of strip casing so Shift chords never trigger
            // Backspace suggestion undo or Spacebar quick-predict, even when strip-case is OFF.
            if (code == ShiftDeleteSession.SHIFT_DOWN && "DOWN".equals(action)) {
                shiftDownDepth++;
                if (shiftDownDepth == 1) {
                    chordUsedDuringShift = false;
                    sawShiftActionInHold = false;
                }
                return false;
            }
            if (code == ShiftDeleteSession.SHIFT_UP && "UP".equals(action)) {
                boolean cleanTapWithoutAction = shiftDownDepth == 1
                        && !chordUsedDuringShift
                        && !sawShiftActionInHold;
                if (chordUsedDuringShift) {
                    lastShiftChordUpMs = nowMs;
                }
                shiftDownDepth = Math.max(0, shiftDownDepth - 1);
                if (shiftDownDepth == 0) {
                    chordUsedDuringShift = false;
                    sawShiftActionInHold = false;
                }
                if (cleanTapWithoutAction && cfg.stripCaseEnabled) {
                    onShiftTap(ims, nowMs);
                }
                return false;
            }
            if (!isShiftKeyCode(code) && shiftDownDepth > 0) {
                // Shift+Backspace, Shift+letter chords: not a Shift tap.
                chordUsedDuringShift = true;
            }

            // 1. Typing Stats (fail-closed in sensitive fields).
            if (cfg.statsEnabled && press && !isShiftKeyCode(code)) {
                recordTypingStats(ims, code, payload);
            }

            // 2. Backspace undoes the most recent accepted suggestion or shortcut expansion.
            if (cfg.backspaceUndoEnabled && press && code == KeyEvent.KEYCODE_DEL
                    && shiftDownDepth == 0 && !isSensitiveField(ims.getCurrentInputEditorInfo())) {
                if (tryUndoLastSuggestionViaBridge(ims)) {
                    pendingAutocorrectWord = null;
                    lastShiftPressMs = 0L;
                    if (caseMode != CASE_NONE) {
                        setCaseMode(ims, CASE_NONE, caseMode != CASE_UPPER);
                    }
                    return true;
                }
            }

            // 3. Auto-cap standalone "I" and smart space trim before punctuation (, . ? ! ; :).
            if (press && !isSensitiveField(ims.getCurrentInputEditorInfo())) {
                char punct = extractTrimPunctuation(code, payload);
                if (punct != 0) {
                    InputConnection ic = ims.getCurrentInputConnection();
                    if (ic != null && isNoSelection(ic)) {
                        if (cfg.autoCapIEnabled) {
                            tryAutoCapStandaloneI(ic);
                        }
                        if (cfg.punctTrimEnabled) {
                            CharSequence before = ic.getTextBeforeCursor(4, 0);
                            if (shouldTrimSpaceBeforePunctuation(before, punct)) {
                                ic.deleteSurroundingText(1, 0);
                            }
                        }
                    }
                }
            }

            // 4. Spacebar handlers (exact shortcut expansion, strip-case commit, quick predict, "I").
            if (press && code == KeyEvent.KEYCODE_SPACE && shiftDownDepth == 0
                    && !isSensitiveField(ims.getCurrentInputEditorInfo())) {
                if (cfg.shortcutsEnabled && cfg.shortcutSpaceExpandEnabled
                        && tryExpandShortcutOnSpacebarViaBridge(ims)) {
                    pendingAutocorrectWord = null;
                    lastShiftPressMs = 0L;
                    caseMode = CASE_NONE;
                    return true;
                }
                if ((cfg.stripCaseEnabled && caseMode != CASE_NONE) || cfg.quickPredictSpaceEnabled) {
                    int spaceResult = tryCommitCenterOnSpacebarViaBridge(
                            ims, cfg.quickPredictSpaceEnabled);
                    if (spaceResult != 0) {
                        pendingAutocorrectWord = null;
                        lastShiftPressMs = 0L;
                        caseMode = CASE_NONE;
                        return true;
                    }
                }
                if (cfg.autoCapIEnabled) {
                    InputConnection ic = ims.getCurrentInputConnection();
                    if (ic != null && isNoSelection(ic)) {
                        tryAutoCapStandaloneI(ic);
                    }
                }
            }

            // 5. SwiftKey-style Shift on the suggestion strip (mirror only, never suppress Shift).
            if (!cfg.stripCaseEnabled) {
                if (caseMode != CASE_NONE) {
                    setCaseModeForceRestore(ims, CASE_NONE);
                }
                if (press && !isShiftKeyCode(code)) {
                    notifyNonShiftKeyViaBridge(ims, code);
                }
                return false;
            }
            if (isShiftPressCode(code) && (press || doubleTap || longPress)) {
                if (press && (code == KeyEvent.KEYCODE_SHIFT_LEFT || code == KeyEvent.KEYCODE_SHIFT_RIGHT)
                        && shiftDownDepth == 0 && lastShiftChordUpMs >= 0L
                        && (nowMs - lastShiftChordUpMs) >= 0L
                        && (nowMs - lastShiftChordUpMs) < ORPHAN_CHORD_PRESS_WINDOW_MS) {
                    return false;
                }
                lastShiftChordUpMs = -1L;
                boolean duplicateInSameHold = shiftDownDepth > 0 && sawShiftActionInHold;
                boolean capsLockOverride = (doubleTap || longPress)
                        && (code == KeyEvent.KEYCODE_CAPS_LOCK || code == KEYCODE_GBOARD_LOCK_SHIFT);
                if (shiftDownDepth > 0) {
                    sawShiftActionInHold = true;
                }
                if (!chordUsedDuringShift && (!duplicateInSameHold || capsLockOverride)) {
                    if (code == KEYCODE_GBOARD_LOCK_SHIFT) {
                        onLockShift(ims);
                    } else if (code == KEYCODE_GBOARD_UNLOCK_SHIFT) {
                        onUnlockShift(ims);
                    } else if (code == KeyEvent.KEYCODE_CAPS_LOCK) {
                        onCapsLockGesture(ims, doubleTap || longPress);
                    } else {
                        onShiftTap(ims, nowMs);
                    }
                }
                return false;
            }
            if (!isShiftKeyCode(code) && press) {
                lastShiftPressMs = 0L;
                lastShiftChordUpMs = -1L;
                notifyNonShiftKeyViaBridge(ims, code);
                // One-shot Shift / explicit lowercase releases after any other key; Caps Lock
                // stays on unless Gboard emits lowercase text or user switches keyboard mode.
                if (caseMode == CASE_TITLE
                        || caseMode == CASE_LOWER
                        || (caseMode == CASE_UPPER && (isLowercaseTextPayload(payload) || code < 0))) {
                    setCaseMode(ims, CASE_NONE, false);
                }
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void onTouch(int actionMasked) {
        if (actionMasked == MotionEvent.ACTION_DOWN || actionMasked == MotionEvent.ACTION_CANCEL) {
            shiftDownDepth = 0;
            chordUsedDuringShift = false;
            sawShiftActionInHold = false;
            if (actionMasked == MotionEvent.ACTION_CANCEL) {
                lastShiftChordUpMs = -1L;
            }
        }
    }

    public static void invalidateCache() {
        cachedConfig = null;
    }

    /** Refreshes cached config and strip bridge state after a Settings change. */
    public static void onSettingsChanged(Context context) {
        cachedConfig = null;
        boolean stripEnabled = context != null
                && GboardSwiftKeySettings.readEnabled(context)
                && GboardSwiftKeySettings.readShiftCaseEnabled(context);
        pushFeatureEnabledToStrip(stripEnabled);
    }

    /** Current strip case mode (for tests and diagnostics). */
    public static int currentCaseMode() {
        return caseMode;
    }

    static int shiftDownDepthForTesting() {
        return shiftDownDepth;
    }

    static boolean chordUsedDuringShiftForTesting() {
        return chordUsedDuringShift;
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
        int normalized = (mode == CASE_TITLE || mode == CASE_UPPER || mode == CASE_LOWER)
                ? mode
                : CASE_NONE;
        caseMode = normalized;
        if (normalized == CASE_NONE) {
            lastShiftPressMs = 0L;
            shiftDownDepth = 0;
            chordUsedDuringShift = false;
            sawShiftActionInHold = false;
            lastShiftChordUpMs = -1L;
        }
    }

    /** Resets transient Shift/word state on keyboard hide or input-view switch. */
    public static void onKeyboardSessionReset() {
        GboardSwiftKeyTypingStats.flushPending();
        caseMode = CASE_NONE;
        lastShiftPressMs = 0L;
        lastShiftChordUpMs = -1L;
        shiftDownDepth = 0;
        chordUsedDuringShift = false;
        sawShiftActionInHold = false;
        pendingAutocorrectWord = null;
    }

    public static void resetForTesting() {
        cachedConfig = null;
        caseMode = CASE_NONE;
        lastShiftPressMs = 0L;
        lastShiftChordUpMs = -1L;
        shiftDownDepth = 0;
        chordUsedDuringShift = false;
        sawShiftActionInHold = false;
        pushingCaseModeToStrip = false;
        lastPushedFeatureEnabled = false;
        hasPushedFeatureEnabled = false;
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
        Integer advanced = advanceViaStripBridge(ims);
        if (advanced != null) {
            caseMode = advanced;
            return;
        }
        setCaseMode(ims, nextCaseModeOnShiftTap(caseMode, since));
    }

    private static void onCapsLockGesture(InputMethodService ims, boolean fromDoubleOrLong) {
        lastShiftPressMs = 0L;
        Integer toggled = invokeCapsLockGestureViaStripBridge(ims, fromDoubleOrLong);
        if (toggled == null && !fromDoubleOrLong) {
            toggled = toggleCapsLockViaStripBridge(ims);
        }
        if (toggled != null) {
            caseMode = toggled;
            return;
        }
        setCaseMode(ims, (!fromDoubleOrLong && caseMode == CASE_UPPER) ? CASE_NONE : CASE_UPPER);
    }

    private static void onLockShift(InputMethodService ims) {
        lastShiftPressMs = 0L;
        Integer locked = lockShiftViaStripBridge(ims);
        if (locked != null) {
            caseMode = locked;
            return;
        }
        setCaseMode(ims, CASE_UPPER);
    }

    private static void onUnlockShift(InputMethodService ims) {
        lastShiftPressMs = 0L;
        Integer unlocked = unlockShiftViaStripBridge(ims);
        if (unlocked != null) {
            caseMode = unlocked;
            return;
        }
        setCaseMode(ims, CASE_NONE);
    }

    /** Clears our strip state even when the target mode is lowercase (one-shot disable path). */
    private static void setCaseModeForceRestore(InputMethodService ims, int mode) {
        caseMode = mode;
        pushCaseModeToStrip(ims, mode, true, false);
    }

    private static void setCaseMode(InputMethodService ims, int mode) {
        setCaseMode(ims, mode, true);
    }

    private static void setCaseMode(InputMethodService ims, int mode, boolean syncShiftKey) {
        if (caseMode == mode) {
            return;
        }
        caseMode = mode;
        pushCaseModeToStrip(ims, mode, false, syncShiftKey);
    }

    private static Integer advanceViaStripBridge(Object service) {
        if (stripAdvanceMissing) {
            return null;
        }
        try {
            Method m = cachedStripAdvanceShiftTap;
            if (m == null) {
                m = Class.forName(STRIP_CASE_CLASS).getMethod("advanceOnShiftTap", Object.class);
                cachedStripAdvanceShiftTap = m;
            }
            return invokeStripIntBridge(m, service);
        } catch (ClassNotFoundException | NoSuchMethodException missing) {
            stripAdvanceMissing = true;
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Integer invokeCapsLockGestureViaStripBridge(Object service, boolean fromDoubleOrLong) {
        if (stripCapsLockGestureMissing) {
            return null;
        }
        try {
            Method m = cachedStripCapsLockGesture;
            if (m == null) {
                m = Class.forName(STRIP_CASE_CLASS).getMethod(
                        "onCapsLockGesture", Object.class, boolean.class);
                cachedStripCapsLockGesture = m;
            }
            return invokeStripIntBridge(m, service, Boolean.valueOf(fromDoubleOrLong));
        } catch (ClassNotFoundException | NoSuchMethodException missing) {
            stripCapsLockGestureMissing = true;
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Integer toggleCapsLockViaStripBridge(Object service) {
        if (stripToggleCapsLockMissing) {
            return null;
        }
        try {
            Method m = cachedStripToggleCapsLock;
            if (m == null) {
                m = Class.forName(STRIP_CASE_CLASS).getMethod("toggleCapsLock", Object.class);
                cachedStripToggleCapsLock = m;
            }
            return invokeStripIntBridge(m, service);
        } catch (ClassNotFoundException | NoSuchMethodException missing) {
            stripToggleCapsLockMissing = true;
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Integer lockShiftViaStripBridge(Object service) {
        if (stripLockShiftMissing) {
            return null;
        }
        try {
            Method m = cachedStripLockShift;
            if (m == null) {
                m = Class.forName(STRIP_CASE_CLASS).getMethod("lockShift", Object.class);
                cachedStripLockShift = m;
            }
            return invokeStripIntBridge(m, service);
        } catch (ClassNotFoundException | NoSuchMethodException missing) {
            stripLockShiftMissing = true;
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Integer unlockShiftViaStripBridge(Object service) {
        if (stripUnlockShiftMissing) {
            return null;
        }
        try {
            Method m = cachedStripUnlockShift;
            if (m == null) {
                m = Class.forName(STRIP_CASE_CLASS).getMethod("unlockShift", Object.class);
                cachedStripUnlockShift = m;
            }
            return invokeStripIntBridge(m, service);
        } catch (ClassNotFoundException | NoSuchMethodException missing) {
            stripUnlockShiftMissing = true;
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int tryCommitCenterOnSpacebarViaBridge(Object service, boolean allowQuickPredict) {
        if (stripSpacebarCommitMissing) {
            return 0;
        }
        try {
            Method m = cachedStripSpacebarCommit;
            if (m == null) {
                m = Class.forName(STRIP_CASE_CLASS).getMethod(
                        "tryCommitCenterOnSpacebar", Object.class, boolean.class);
                cachedStripSpacebarCommit = m;
            }
            Integer r = invokeStripIntBridge(m, service, Boolean.valueOf(allowQuickPredict));
            return r == null ? 0 : r;
        } catch (ClassNotFoundException | NoSuchMethodException missing) {
            stripSpacebarCommitMissing = true;
            return 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static boolean tryExpandShortcutOnSpacebarViaBridge(Object service) {
        if (stripShortcutSpaceExpandMissing) {
            return false;
        }
        try {
            Method m = cachedStripShortcutSpaceExpand;
            if (m == null) {
                m = Class.forName(STRIP_CASE_CLASS).getMethod(
                        "tryExpandShortcutOnSpacebar", Object.class);
                cachedStripShortcutSpaceExpand = m;
            }
            return Boolean.TRUE.equals(invokeStripObjectBridge(m, service));
        } catch (ClassNotFoundException | NoSuchMethodException missing) {
            stripShortcutSpaceExpandMissing = true;
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean tryUndoLastSuggestionViaBridge(Object service) {
        if (stripBackspaceUndoMissing) {
            return false;
        }
        try {
            Method m = cachedStripBackspaceUndo;
            if (m == null) {
                m = Class.forName(STRIP_CASE_CLASS).getMethod(
                        "tryUndoLastSuggestionOnBackspace", Object.class);
                cachedStripBackspaceUndo = m;
            }
            return Boolean.TRUE.equals(invokeStripObjectBridge(m, service));
        } catch (ClassNotFoundException | NoSuchMethodException missing) {
            stripBackspaceUndoMissing = true;
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void notifyNonShiftKeyViaBridge(Object service, int code) {
        if (stripNonShiftKeyMissing) {
            return;
        }
        try {
            Method m = cachedStripNonShiftKey;
            if (m == null) {
                m = Class.forName(STRIP_CASE_CLASS).getMethod(
                        "onNonShiftKeyPressed", Object.class, int.class);
                cachedStripNonShiftKey = m;
            }
            invokeStripObjectBridge(m, service, Integer.valueOf(code));
        } catch (ClassNotFoundException | NoSuchMethodException missing) {
            stripNonShiftKeyMissing = true;
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        }
    }

    private static Integer invokeStripIntBridge(Method m, Object... args) throws Exception {
        Object result = invokeStripObjectBridge(m, args);
        return (result instanceof Integer val) ? val : null;
    }

    private static Object invokeStripObjectBridge(Method m, Object... args) throws Exception {
        pushingCaseModeToStrip = true;
        try {
            return m.invoke(null, args);
        } finally {
            pushingCaseModeToStrip = false;
        }
    }

    private static void pushFeatureEnabledToStrip(boolean enabled) {
        if (stripFeatureSetterMissing || (hasPushedFeatureEnabled && lastPushedFeatureEnabled == enabled)) {
            return;
        }
        try {
            Method m = cachedStripFeatureSetter;
            if (m == null) {
                Class<?> cls = Class.forName(STRIP_CASE_CLASS);
                m = cls.getMethod("setFeatureEnabled", boolean.class);
                cachedStripFeatureSetter = m;
            }
            m.invoke(null, Boolean.valueOf(enabled));
            lastPushedFeatureEnabled = enabled;
            hasPushedFeatureEnabled = true;
        } catch (ClassNotFoundException | NoSuchMethodException missing) {
            stripFeatureSetterMissing = true;
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        }
    }

    private static void pushCaseModeToStrip(
            Object service, int mode, boolean forceRestore, boolean syncShiftKey) {
        if (stripCaseSetterMissing) {
            return;
        }
        try {
            Method m = cachedStripCaseSetter;
            if (m == null) {
                Class<?> cls = Class.forName(STRIP_CASE_CLASS);
                m = cls.getMethod(
                        "setShiftCaseMode", Object.class, int.class, boolean.class, boolean.class);
                cachedStripCaseSetter = m;
            }
            pushingCaseModeToStrip = true;
            try {
                m.invoke(null, service, Integer.valueOf(mode), Boolean.valueOf(forceRestore),
                        Boolean.valueOf(syncShiftKey));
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
        if (code == KeyEvent.KEYCODE_DEL || code < 0) {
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
                || prev == '\u2019' || prev == '%'
                || (prev >= '\u0980' && prev <= '\u09ff');
    }

    /**
     * Returns the contraction suffix after standalone lowercase {@code "i"} right before the cursor
     * (e.g. {@code ""}, {@code "'m"}, {@code "\u2019ve"}), or {@code null} if the text before
     * cursor is not a standalone lowercase {@code "i"} token.
     */
    public static String autoCapStandaloneISuffix(CharSequence before, CharSequence after) {
        if (before == null || before.length() == 0) {
            return null;
        }
        if (after != null && after.length() > 0) {
            char next = after.charAt(0);
            if (isWordChar(next)) {
                return null;
            }
        }
        int end = before.length();
        String tail = before.subSequence(Math.max(0, end - 5), end).toString();
        String[] candidates = {"'m", "'ll", "'ve", "'d", "\u2019m", "\u2019ll", "\u2019ve", "\u2019d", ""};
        for (String suffix : candidates) {
            int tokLen = 1 + suffix.length();
            if (tail.length() < tokLen) {
                continue;
            }
            String sub = tail.substring(tail.length() - tokLen);
            if (sub.charAt(0) != 'i') {
                continue;
            }
            if (!suffix.isEmpty() && !sub.substring(1).equalsIgnoreCase(suffix)) {
                continue;
            }
            int idxBefore = end - tokLen - 1;
            if (idxBefore < 0) {
                return sub.substring(1);
            }
            char prev = before.charAt(idxBefore);
            if (Character.isWhitespace(prev) || prev == '(' || prev == '[' || prev == '{'
                    || prev == '\u201c' || prev == '\u2018' || prev == '\u2014' || prev == '\u2013') {
                return sub.substring(1);
            }
            if (prev == '"' && (idxBefore == 0 || Character.isWhitespace(before.charAt(idxBefore - 1)))) {
                return sub.substring(1);
            }
            return null;
        }
        return null;
    }

    private static void tryAutoCapStandaloneI(InputConnection ic) {
        CharSequence before = ic.getTextBeforeCursor(8, 0);
        CharSequence after = ic.getTextAfterCursor(2, 0);
        String suffix = autoCapStandaloneISuffix(before, after);
        if (suffix == null) {
            return;
        }
        int totalLen = 1 + suffix.length();
        ic.beginBatchEdit();
        try {
            ic.finishComposingText();
            if (ic.deleteSurroundingText(totalLen, 0)) {
                ic.commitText("I" + suffix, 1);
            }
        } finally {
            ic.endBatchEdit();
        }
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
        return code == KeyEvent.KEYCODE_SHIFT_LEFT
                || code == KeyEvent.KEYCODE_SHIFT_RIGHT
                || code == KeyEvent.KEYCODE_CAPS_LOCK
                || code == KEYCODE_GBOARD_LOCK_SHIFT
                || code == KEYCODE_GBOARD_UNLOCK_SHIFT;
    }

    private static boolean isShiftKeyCode(int code) {
        return code == ShiftDeleteSession.SHIFT_DOWN
                || code == ShiftDeleteSession.SHIFT_UP
                || isShiftPressCode(code);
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
        boolean shortcuts = enabled && GboardSwiftKeySettings.readShortcutsEnabled(context);
        boolean stats = enabled && GboardSwiftKeySettings.readTypingStatsEnabled(context);
        boolean quickPredict = enabled && GboardSwiftKeySettings.readQuickPredictSpaceEnabled(context);
        boolean backspaceUndo = enabled && GboardSwiftKeySettings.readBackspaceUndoSuggestionEnabled(context);
        boolean autoCapI = enabled && GboardSwiftKeySettings.readAutoCapIEnabled(context);
        boolean shortcutSpace = enabled && shortcuts && GboardSwiftKeySettings.readShortcutSpaceExpandEnabled(context);
        CachedConfig fresh = new CachedConfig(
                nowMs, enabled, stripCase, punctTrim, shortcuts, stats,
                quickPredict, backspaceUndo, autoCapI, shortcutSpace);
        cachedConfig = fresh;
        return fresh;
    }
}
