package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.text.InputType;
import android.util.Log;
import android.util.SparseIntArray;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime handler for horizontal left/right swipe Undo &amp; Redo (and optional Flexboard-style
 * Delete-Word / Restore) gestures on Gboard's 2nd ({@code C01..C13}) and 3rd ({@code B00..B12})
 * keyboard rows.
 *
 * <p>Execution architecture:
 * <ol>
 *   <li><b>Undo / Redo mode (default):</b> Invokes Gboard's own app-independent
 *       {@code UndoExtension} (captured dynamically via {@link #onUndoExtensionCreated(Object)})
 *       so Undo &amp; Redo work across WhatsApp, Telegram, Chrome, Compose, and WebViews, and
 *       automatically falls back to Android's {@code InputConnection.performContextMenuAction}
 *       ({@code android.R.id.undo} / {@code android.R.id.redo}) when Gboard's stack is empty.</li>
 *   <li><b>Delete word / Restore mode (Flexboard style):</b> Deletes the previous word cleanly
 *       with full Bengali Unicode combining-mark/matra/conjunct/ZWJ safety and remembers deleted
 *       words in a bounded per-editor stack (never caching password fields) so swipe-right
 *       restores them instantly (or falls back to Redo).</li>
 * </ol>
 */
public final class RamblerRowSwipeRuntime {
    private static final String TAG = "RamblerRowSwipe";

    public static final int ROW_NONE = 0;
    public static final int ROW_2 = 2;
    public static final int ROW_3 = 3;
    public static final int ROW_SPACEBAR = 4;

    private static final long SETTINGS_CACHE_TTL_MS = 500L;
    private static final int MAX_RESTORE_STACK = 20;
    private static final int TEXT_BEFORE_CURSOR_LIMIT = 128;

    private static final Map<View, RamblerRowSwipeGesture> GESTURES =
            Collections.synchronizedMap(new WeakHashMap<View, RamblerRowSwipeGesture>());
    private static final ThreadLocal<Boolean> CANCELLING =
            new ThreadLocal<Boolean>();
    private static final int KEY_ROW_UNCACHED = -1;
    private static final int MAX_SURFACE_CLASS_CACHE = 64;
    private static final Object KEY_ROW_CACHE_LOCK = new Object();
    private static final SparseIntArray KEY_ROW_CACHE = new SparseIntArray(64);
    private static final ConcurrentHashMap<Class<?>, Boolean> DISALLOWED_SURFACE_CACHE =
            new ConcurrentHashMap<Class<?>, Boolean>();
    private static final ConcurrentHashMap<Class<?>, Boolean> EXCLUDED_CONTAINER_CACHE =
            new ConcurrentHashMap<Class<?>, Boolean>();
    private static final ConcurrentHashMap<Integer, String> TEST_KEY_NAMES =
            new ConcurrentHashMap<Integer, String>();

    private static final Object UNDO_REFLECT_LOCK = new Object();
    private static final Object RESTORE_LOCK = new Object();

    private static volatile WeakReference<Object> undoExtensionRef;
    private static volatile UndoReflectCache cachedUndoReflect;

    private static volatile float cachedTouchConfigDensity = -1f;
    private static volatile float cachedTouchSlop = 8f;
    private static volatile long cachedLongPressTimeout =
            RamblerRowSwipeGesture.DEFAULT_LONG_PRESS_TIMEOUT_MS;

    private static final String TOP_ROW_SWIPE_RUNTIME_CLASS =
            "dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeRuntime";
    private static final int TOP_ROW_SWIPE_SWALLOW = 1;
    private static final int TOP_ROW_SWIPE_TRIGGER_FLIP = 2;
    private static final Object TOP_ROW_BRIDGE_LOCK = new Object();
    private static volatile boolean topRowBridgeResolved;
    private static volatile Method topRowTouchMethod;
    private static volatile Method topRowCommitMethod;

    private static volatile long lastSettingsReadMs = -SETTINGS_CACHE_TTL_MS;
    private static volatile boolean cachedEnabled;
    private static volatile String cachedMode =
            RamblerEnhancementsSettings.DEFAULT_ROW_SWIPE_UNDO_MODE;
    private static volatile String cachedRows =
            RamblerEnhancementsSettings.DEFAULT_ROW_SWIPE_UNDO_ROWS;
    private static volatile boolean cachedSpacebarSwipeLangEnabled;
    private static volatile String cachedSpacebarSwipeLangDirection =
            RamblerEnhancementsSettings.DEFAULT_SPACEBAR_SWIPE_LANGUAGE_DIRECTION;

    // Bounded per-editor stack for Flexboard Delete-word -> Restore-word mode (never stores passwords/incognito).
    private static long inputSessionGeneration = 0L;
    private static WeakReference<InputConnection> activeInputConnectionRef =
            new WeakReference<InputConnection>(null);
    private static String activeEditorSignature = "";
    private static final Deque<RestoreEntry> DELETED_WORD_STACK = new ArrayDeque<RestoreEntry>();

    private static final int MAX_TEXT_BEFORE_CURSOR_LIMIT = 2048;
    private static final int EXPECTED_CONTEXT_SUFFIX_LEN = 16;

    private static final class RestoreEntry {
        final String text;
        final String expectedBeforeSuffix;
        final boolean expectedBeforeExact;
        final long sessionGen;
        final WeakReference<InputConnection> icRef;

        RestoreEntry(
                String text,
                String expectedBeforeSuffix,
                boolean expectedBeforeExact,
                long sessionGen,
                InputConnection ic) {
            this.text = text;
            this.expectedBeforeSuffix = expectedBeforeSuffix;
            this.expectedBeforeExact = expectedBeforeExact;
            this.sessionGen = sessionGen;
            this.icRef = new WeakReference<InputConnection>(ic);
        }
    }

    private static final class UndoReflectCache {
        final Class<?> extClass;
        final Field stackField;
        final Field suspendedField;
        final Method stepMethod;
        final Method getRangeMethod;
        final Field olderField;
        final Field newerField;
        final Field currentIdField;

        UndoReflectCache(
                Class<?> extClass,
                Field stackField,
                Field suspendedField,
                Method stepMethod,
                Method getRangeMethod,
                Field olderField,
                Field newerField,
                Field currentIdField) {
            this.extClass = extClass;
            this.stackField = stackField;
            this.suspendedField = suspendedField;
            this.stepMethod = stepMethod;
            this.getRangeMethod = getRangeMethod;
            this.olderField = olderField;
            this.newerField = newerField;
            this.currentIdField = currentIdField;
        }
    }

    private RamblerRowSwipeRuntime() {
    }

    /** Called by our bytecode hook at the end of Gboard's {@code UndoExtension.<init>}. */
    public static void onUndoExtensionCreated(Object undoExtension) {
        if (undoExtension == null) {
            return;
        }
        undoExtensionRef = new WeakReference<Object>(undoExtension);
    }

    /** Clears the 500ms settings cache so Settings UI changes take effect on the very next touch. */
    public static void invalidateSettingsCache() {
        lastSettingsReadMs = -SETTINGS_CACHE_TTL_MS;
    }

    static void seedKeyNameForTesting(int viewId, String resourceEntryName) {
        if (resourceEntryName == null) {
            TEST_KEY_NAMES.remove(viewId);
        } else {
            TEST_KEY_NAMES.put(viewId, resourceEntryName);
        }
        synchronized (KEY_ROW_CACHE_LOCK) {
            KEY_ROW_CACHE.delete(viewId);
        }
    }

    /** Called from Gboard IME session lifecycle hooks to isolate restore history across sessions. */
    public static void onInputSessionChanged() {
        synchronized (RESTORE_LOCK) {
            inputSessionGeneration++;
            activeInputConnectionRef = new WeakReference<InputConnection>(null);
            activeEditorSignature = "";
            DELETED_WORD_STACK.clear();
        }
    }

    public static void resetForTesting() {
        GESTURES.clear();
        CANCELLING.remove();
        synchronized (KEY_ROW_CACHE_LOCK) {
            KEY_ROW_CACHE.clear();
        }
        DISALLOWED_SURFACE_CACHE.clear();
        EXCLUDED_CONTAINER_CACHE.clear();
        TEST_KEY_NAMES.clear();
        undoExtensionRef = null;
        synchronized (UNDO_REFLECT_LOCK) {
            cachedUndoReflect = null;
        }
        synchronized (RESTORE_LOCK) {
            inputSessionGeneration = 0L;
            activeInputConnectionRef = new WeakReference<InputConnection>(null);
            activeEditorSignature = "";
            DELETED_WORD_STACK.clear();
        }
        cachedTouchConfigDensity = -1f;
        cachedTouchSlop = 8f;
        cachedLongPressTimeout = RamblerRowSwipeGesture.DEFAULT_LONG_PRESS_TIMEOUT_MS;
        lastSettingsReadMs = -SETTINGS_CACHE_TTL_MS;
        cachedEnabled = false;
        cachedMode = RamblerEnhancementsSettings.DEFAULT_ROW_SWIPE_UNDO_MODE;
        cachedRows = RamblerEnhancementsSettings.DEFAULT_ROW_SWIPE_UNDO_ROWS;
        cachedSpacebarSwipeLangEnabled = false;
        cachedSpacebarSwipeLangDirection =
                RamblerEnhancementsSettings.DEFAULT_SPACEBAR_SWIPE_LANGUAGE_DIRECTION;
    }

    /**
     * Entry point invoked from our {@code SoftKeyboardView.dispatchTouchEvent(MotionEvent)} wrapper.
     *
     * @return {@code true} if this event was held or consumed by Row 2/3 Swipe Undo &amp; Redo
     *     (caller must return {@code true} without forwarding to stock Gboard); {@code false} to
     *     dispatch normally to stock Gboard.
     */
    public static boolean onKeyboardTouchEvent(View keyboardView, MotionEvent event) {
        if (keyboardView == null || event == null) {
            return false;
        }
        if (Boolean.TRUE.equals(CANCELLING.get())) {
            return false;
        }
        if (isDisallowedKeyboardSurface(keyboardView)) {
            return false;
        }
        int topRowOutcome = invokeTopRowTouch(keyboardView, event);
        if (topRowOutcome == TOP_ROW_SWIPE_SWALLOW) {
            return true;
        }
        if (topRowOutcome == TOP_ROW_SWIPE_TRIGGER_FLIP) {
            RamblerRowSwipeGesture existing = GESTURES.get(keyboardView);
            if (existing != null) {
                existing.reset();
            }
            dispatchSyntheticCancel(keyboardView, event);
            invokeTopRowCommitFlip(keyboardView);
            performSubtleHaptic(keyboardView);
            return true;
        }
        if (!RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO
                && !RamblerDynamicConfig.FEATURE_VOICE_ORB
                && !RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            return false;
        }

        int action = event.getActionMasked();
        RamblerRowSwipeGesture gesture = GESTURES.get(keyboardView);

        if (action == MotionEvent.ACTION_DOWN) {
            if (gesture != null) {
                gesture.reset();
            }
            if (event.getPointerCount() != 1 || keyboardView.getVisibility() != View.VISIBLE) {
                return false;
            }
            refreshSettingsIfNeeded(keyboardView.getContext());
            boolean rowUndoActive = RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO && cachedEnabled;
            boolean spacebarLangActive = cachedSpacebarSwipeLangEnabled;
            if (!rowUndoActive && !spacebarLangActive) {
                return false;
            }
            View hitKey = findTargetSwipeKey(
                    keyboardView,
                    event.getX(),
                    event.getY(),
                    rowUndoActive ? cachedRows : null,
                    spacebarLangActive);
            if (hitKey == null) {
                return false;
            }
            if (gesture == null) {
                gesture = new RamblerRowSwipeGesture();
                GESTURES.put(keyboardView, gesture);
            }
            if (classifyKeyView(hitKey) == ROW_SPACEBAR) {
                gesture.beginSpacebar(
                        event.getPointerId(0),
                        event.getX(0),
                        event.getY(0),
                        event.getDownTime(),
                        hitKey.getHeight());
            } else {
                gesture.begin(
                        event.getPointerId(0),
                        event.getX(0),
                        event.getY(0),
                        event.getDownTime(),
                        hitKey.getWidth(),
                        hitKey.getHeight());
            }
            return false;
        }

        if (gesture == null) {
            return false;
        }

        if (action == MotionEvent.ACTION_POINTER_DOWN) {
            if (gesture.isConsumed()) {
                return true;
            }
            gesture.disqualify();
            return false;
        }

        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            boolean wasConsumed = gesture.isConsumed();
            gesture.reset();
            return wasConsumed;
        }

        if (action != MotionEvent.ACTION_MOVE) {
            return gesture.isConsumed();
        }

        if (gesture.isConsumed()) {
            return true;
        }
        if (!gesture.isTrackingOrHolding()) {
            return false;
        }
        if (keyboardView.getVisibility() != View.VISIBLE || event.getPointerCount() != 1) {
            gesture.disqualify();
            return false;
        }

        int pointerIndex = event.findPointerIndex(event.getPointerId(0));
        if (pointerIndex < 0) {
            gesture.disqualify();
            return false;
        }

        float density = 1f;
        try {
            Resources res = keyboardView.getResources();
            if (res != null && res.getDisplayMetrics() != null) {
                density = res.getDisplayMetrics().density;
            }
        } catch (Throwable ignored) {
            density = 1f;
        }
        float touchSlop;
        long longPressTimeout;
        if (density == cachedTouchConfigDensity) {
            touchSlop = cachedTouchSlop;
            longPressTimeout = cachedLongPressTimeout;
        } else {
            touchSlop = 8f;
            longPressTimeout = RamblerRowSwipeGesture.DEFAULT_LONG_PRESS_TIMEOUT_MS;
            boolean resolvedVc = false;
            try {
                Context ctx = keyboardView.getContext();
                if (ctx != null) {
                    ViewConfiguration vc = ViewConfiguration.get(ctx);
                    if (vc != null) {
                        touchSlop = vc.getScaledTouchSlop();
                        resolvedVc = true;
                    }
                }
                longPressTimeout = ViewConfiguration.getLongPressTimeout();
            } catch (Throwable ignored) {
                // Keep safe defaults.
            }
            if (resolvedVc) {
                cachedTouchSlop = touchSlop;
                cachedLongPressTimeout = longPressTimeout;
                cachedTouchConfigDensity = density;
            }
        }

        int pointerId = event.getPointerId(pointerIndex);
        RamblerRowSwipeGesture.MoveOutcome outcome = RamblerRowSwipeGesture.MoveOutcome.PASS_THROUGH;
        int historySize = event.getHistorySize();
        for (int h = 0; h < historySize; h++) {
            outcome = gesture.onMove(
                    pointerId,
                    event.getHistoricalX(pointerIndex, h),
                    event.getHistoricalY(pointerIndex, h),
                    event.getHistoricalEventTime(h),
                    density,
                    touchSlop,
                    longPressTimeout);
            if (outcome == RamblerRowSwipeGesture.MoveOutcome.TRIGGER_LEFT
                    || outcome == RamblerRowSwipeGesture.MoveOutcome.TRIGGER_RIGHT
                    || !gesture.isTrackingOrHolding()) {
                break;
            }
        }
        if (outcome != RamblerRowSwipeGesture.MoveOutcome.TRIGGER_LEFT
                && outcome != RamblerRowSwipeGesture.MoveOutcome.TRIGGER_RIGHT
                && gesture.isTrackingOrHolding()) {
            outcome = gesture.onMove(
                    pointerId,
                    event.getX(pointerIndex),
                    event.getY(pointerIndex),
                    event.getEventTime(),
                    density,
                    touchSlop,
                    longPressTimeout);
        }

        switch (outcome) {
            case HOLD:
            case SWALLOW_CONSUMED:
                return true;
            case TRIGGER_LEFT:
                if (gesture.isSpacebarMode() && RamblerSpacebarTrigger.isHoldSessionActive()) {
                    gesture.reset();
                    return false;
                }
                dispatchSyntheticCancel(keyboardView, event);
                if (gesture.isSpacebarMode()) {
                    if (executeSpacebarLanguageSwipe(keyboardView, false)) {
                        performSubtleHaptic(keyboardView);
                    }
                } else if (executeSwipeAction(keyboardView, false)) {
                    performSubtleHaptic(keyboardView);
                }
                return true;
            case TRIGGER_RIGHT:
                if (gesture.isSpacebarMode() && RamblerSpacebarTrigger.isHoldSessionActive()) {
                    gesture.reset();
                    return false;
                }
                dispatchSyntheticCancel(keyboardView, event);
                if (gesture.isSpacebarMode()) {
                    if (executeSpacebarLanguageSwipe(keyboardView, true)) {
                        performSubtleHaptic(keyboardView);
                    }
                } else if (executeSwipeAction(keyboardView, true)) {
                    performSubtleHaptic(keyboardView);
                }
                return true;
            case PASS_THROUGH:
            default:
                return false;
        }
    }

    private static boolean executeSpacebarLanguageSwipe(View keyboardView, boolean isRight) {
        if (keyboardView == null) {
            return false;
        }
        Context ctx = keyboardView.getContext();
        if (ctx == null) {
            return false;
        }
        boolean leftIsNext = RamblerEnhancementsSettings.SPACEBAR_SWIPE_DIR_LEFT_NEXT
                .equals(cachedSpacebarSwipeLangDirection);
        int delta = (isRight ^ leftIsNext) ? 1 : -1;
        return RamblerVoiceOrbLanguageBridge.cycleLanguage(ctx, delta) != null;
    }

    private static boolean executeSwipeAction(View keyboardView, boolean isRight) {
        String mode = cachedMode;
        if (RamblerEnhancementsSettings.ROW_SWIPE_MODE_DELETE_WORD.equals(mode)) {
            return isRight
                    ? performRestoreOrRedo(keyboardView)
                    : performDeletePreviousWord(keyboardView);
        }
        return isRight
                ? performRedo(keyboardView)
                : performUndo(keyboardView);
    }

    /** Executes Undo via Gboard's native {@code UndoExtension}, falling back to {@code android.R.id.undo}. */
    public static boolean performUndo(View hostView) {
        if (performNativeGboardUndoRedo(false)) {
            return true;
        }
        return performEditorContextAction(hostView, android.R.id.undo);
    }

    /** Executes Redo via Gboard's native {@code UndoExtension}, falling back to {@code android.R.id.redo}. */
    public static boolean performRedo(View hostView) {
        if (performNativeGboardUndoRedo(true)) {
            return true;
        }
        return performEditorContextAction(hostView, android.R.id.redo);
    }

    /**
     * Flexboard-style swipe-left action: deletes the active selection or the previous word before
     * the cursor (safe for Bengali combining marks/conjuncts/ZWJ &amp; English contractions) and
     * records it on a bounded per-editor restore stack (never caching password fields).
     */
    public static boolean performDeletePreviousWord(View hostView) {
        InputMethodService ims = resolveInputMethodService(hostView);
        if (ims == null) {
            return false;
        }
        InputConnection ic = ims.getCurrentInputConnection();
        if (ic == null) {
            return false;
        }
        EditorInfo info = ims.getCurrentInputEditorInfo();
        boolean isProtected = isSensitiveOrIncognitoSession(info);
        long sessionGen = syncRestoreStackForSession(ic, info, isProtected);

        try {
            ic.beginBatchEdit();
            try {
                CharSequence selected = ic.getSelectedText(0);
                if (selected != null && selected.length() > 0) {
                    String deleted = selected.toString();
                    CharSequence ctxBefore = isProtected
                            ? null
                            : ic.getTextBeforeCursor(EXPECTED_CONTEXT_SUFFIX_LEN + 1, 0);
                    boolean ok = ic.commitText("", 1);
                    if (ok && !isProtected) {
                        pushDeletedWord(deleted, ctxBefore, sessionGen, ic);
                    }
                    return ok;
                }
                ic.finishComposingText();
                CharSequence before = null;
                int deleteLen = 0;
                int limit = TEXT_BEFORE_CURSOR_LIMIT;
                while (limit <= MAX_TEXT_BEFORE_CURSOR_LIMIT) {
                    before = ic.getTextBeforeCursor(limit, 0);
                    if (before == null || before.length() == 0) {
                        return false;
                    }
                    deleteLen = computePreviousWordDeleteLength(before);
                    boolean reachedEdge = deleteLen >= before.length() && before.length() >= limit;
                    if (!reachedEdge) {
                        break;
                    }
                    if (limit >= MAX_TEXT_BEFORE_CURSOR_LIMIT) {
                        // Cannot establish a safe boundary (may split a surrogate pair at lookback edge).
                        return false;
                    }
                    limit = Math.min(limit * 4, MAX_TEXT_BEFORE_CURSOR_LIMIT);
                }
                if (deleteLen <= 0 || before == null) {
                    return false;
                }
                int delStart = before.length() - deleteLen;
                if (delStart == 0 && Character.isLowSurrogate(before.charAt(0))) {
                    return false;
                }
                String deleted = before.subSequence(delStart, before.length()).toString();
                CharSequence remainingBefore = before.subSequence(0, delStart);
                boolean ok = ic.deleteSurroundingText(deleteLen, 0);
                if (ok && !isProtected) {
                    pushDeletedWord(deleted, remainingBefore, sessionGen, ic);
                }
                return ok;
            } finally {
                ic.endBatchEdit();
            }
        } catch (Throwable err) {
            logWarningSafely("Delete previous word failed", err);
            return false;
        }
    }

    /**
     * Flexboard-style swipe-right action: restores the most recently deleted word for the current
     * editor session (without replacing live composing text or active selection), or falls back to
     * {@link #performRedo(View)} when nothing is on the restore stack.
     */
    public static boolean performRestoreOrRedo(View hostView) {
        InputMethodService ims = resolveInputMethodService(hostView);
        if (ims != null) {
            InputConnection ic = ims.getCurrentInputConnection();
            EditorInfo info = ims.getCurrentInputEditorInfo();
            boolean isProtected = isSensitiveOrIncognitoSession(info);
            long sessionGen = syncRestoreStackForSession(ic, info, isProtected);
            if (ic != null && !isProtected) {
                RestoreEntry entry = peekDeletedWord(sessionGen, ic);
                if (entry != null && !entry.text.isEmpty()) {
                    try {
                        CharSequence selected = ic.getSelectedText(0);
                        if (selected != null && selected.length() > 0) {
                            // Never clobber an active selection when restoring a deleted word.
                            return false;
                        }
                        if (!isCaretAtExpectedRestoreContext(ic, entry)) {
                            // User typed/composed new text or moved caret away; decline unsafe restore.
                            return false;
                        }
                        boolean ok = ic.commitText(entry.text, 1);
                        if (ok) {
                            removeRestoredEntryIfSameSession(entry, sessionGen, ic);
                        }
                        return ok;
                    } catch (Throwable err) {
                        logWarningSafely("Restore deleted word failed", err);
                        return false;
                    }
                }
            }
        }
        return performRedo(hostView);
    }

    /**
     * Computes how many UTF-16 code units before the cursor belong to the previous word (including
     * trailing spaces, English contractions like {@code don't}, and Bengali combining marks,
     * matras, hasanta conjuncts, candrabindu, and ZWJ/ZWNJ).
     */
    public static int computePreviousWordDeleteLength(CharSequence beforeCursor) {
        if (beforeCursor == null || beforeCursor.length() == 0) {
            return 0;
        }
        int end = beforeCursor.length();
        int idx = end;

        // 1. Line break at end: delete only the newline (\r\n or \n) without eating prior paragraph.
        char lastChar = beforeCursor.charAt(idx - 1);
        if (lastChar == '\n') {
            return (idx >= 2 && beforeCursor.charAt(idx - 2) == '\r') ? 2 : 1;
        }
        if (lastChar == '\r') {
            return 1;
        }

        // 2. Skip trailing horizontal whitespace so deleting "word " deletes both word and space.
        while (idx > 0 && isHorizontalSpace(beforeCursor.charAt(idx - 1))) {
            idx--;
        }
        if (idx == 0) {
            // Only whitespace before cursor -> delete it.
            return end;
        }
        if (beforeCursor.charAt(idx - 1) == '\n' || beforeCursor.charAt(idx - 1) == '\r') {
            // Only spaces after a newline -> delete the trailing spaces only.
            return end - idx;
        }

        int lastCp = Character.codePointBefore(beforeCursor, idx);
        if (isWordCodePoint(lastCp)) {
            while (idx > 0) {
                int cp = Character.codePointBefore(beforeCursor, idx);
                int charCount = Character.charCount(cp);
                if (isWordCodePoint(cp)) {
                    idx -= charCount;
                } else if ((cp == '\'' || cp == '\u2019') && idx - charCount > 0) {
                    int prevCp = Character.codePointBefore(beforeCursor, idx - charCount);
                    if (isWordCodePoint(prevCp)) {
                        idx -= charCount;
                    } else {
                        break;
                    }
                } else {
                    break;
                }
            }
        } else {
            // Contiguous punctuation / emoji sequence (preserving ZWJ emoji clusters like family emojis).
            boolean prevWasEmojiJoiner = false;
            while (idx > 0) {
                int cp = Character.codePointBefore(beforeCursor, idx);
                int charCount = Character.charCount(cp);
                if (cp == 0x200D) {
                    idx -= charCount;
                    prevWasEmojiJoiner = true;
                    continue;
                }
                if (isEmojiModifierOrSelector(cp)) {
                    idx -= charCount;
                    prevWasEmojiJoiner = true;
                    continue;
                }
                if (isHorizontalSpace(beforeCursor.charAt(idx - 1))
                        || cp == '\n'
                        || cp == '\r') {
                    break;
                }
                if (isWordCodePoint(cp)) {
                    if (prevWasEmojiJoiner && ((cp >= '0' && cp <= '9') || cp == '#' || cp == '*')) {
                        idx -= charCount;
                        prevWasEmojiJoiner = false;
                        continue;
                    }
                    break;
                }
                idx -= charCount;
                prevWasEmojiJoiner = false;
            }
        }
        return end - idx;
    }

    private static boolean isEmojiModifierOrSelector(int cp) {
        return cp == 0xFE0F
                || cp == 0xFE0E
                || cp == 0x20E3
                || (cp >= 0x1F3FB && cp <= 0x1F3FF)
                || (cp >= 0xE0020 && cp <= 0xE007F);
    }

    private static boolean isHorizontalSpace(char c) {
        return c == ' ' || c == '\t' || c == '\u00A0' || c == '\u200B';
    }

    private static boolean isWordCodePoint(int cp) {
        if (Character.isLetterOrDigit(cp) || cp == '_' || cp == 0x200D || cp == 0x200C) {
            return true;
        }
        int type = Character.getType(cp);
        return type == Character.NON_SPACING_MARK
                || type == Character.COMBINING_SPACING_MARK
                || type == Character.ENCLOSING_MARK;
    }

    private static boolean performNativeGboardUndoRedo(boolean isRedo) {
        WeakReference<Object> ref = undoExtensionRef;
        Object undoExt = ref == null ? null : ref.get();
        if (undoExt == null) {
            return false;
        }
        try {
            UndoReflectCache cache = resolveUndoReflect(undoExt.getClass());
            if (cache == null) {
                return false;
            }
            if (cache.suspendedField != null && cache.suspendedField.getBoolean(undoExt)) {
                return false;
            }
            Object stack = cache.stackField.get(undoExt);
            if (stack == null) {
                return false;
            }
            Object range = cache.getRangeMethod.invoke(stack);
            if (range == null) {
                return false;
            }
            int older = cache.olderField.getInt(range);
            int newer = cache.newerField.getInt(range);
            if (!isRedo && older <= 0) {
                return false;
            }
            if (isRedo && newer <= 0) {
                return false;
            }
            cache.stepMethod.invoke(undoExt, isRedo ? 1 : -1);
            return true;
        } catch (Throwable err) {
            logWarningSafely("Native Gboard UndoExtension step failed", err);
            return false;
        }
    }

    private static UndoReflectCache resolveUndoReflect(Class<?> extClass) {
        UndoReflectCache existing = cachedUndoReflect;
        if (existing != null && existing.extClass == extClass) {
            return existing;
        }
        synchronized (UNDO_REFLECT_LOCK) {
            existing = cachedUndoReflect;
            if (existing != null && existing.extClass == extClass) {
                return existing;
            }
            try {
                Field stackField = findField(extClass, RamblerDynamicConfig.UNDO_EXTENSION_STACK_FIELD);
                if (stackField == null) {
                    return null;
                }
                Field suspendedField = findField(
                        extClass, RamblerDynamicConfig.UNDO_EXTENSION_SUSPENDED_FIELD);
                Method stepMethod = findIntMethod(
                        extClass, RamblerDynamicConfig.UNDO_EXTENSION_STEP_METHOD);
                if (stepMethod == null) {
                    return null;
                }
                Class<?> stackClass = stackField.getType();
                Method getRangeMethod = findNoArgMethod(
                        stackClass, RamblerDynamicConfig.UNDO_STACK_GET_RANGE_METHOD);
                if (getRangeMethod == null) {
                    return null;
                }
                Class<?> rangeClass = getRangeMethod.getReturnType();
                Field olderField = findField(rangeClass, RamblerDynamicConfig.UNDO_RANGE_OLDER_FIELD);
                Field newerField = findField(rangeClass, RamblerDynamicConfig.UNDO_RANGE_NEWER_FIELD);
                Field currentIdField = findField(
                        rangeClass, RamblerDynamicConfig.UNDO_RANGE_CURRENT_ID_FIELD);
                if (olderField == null || newerField == null) {
                    return null;
                }
                UndoReflectCache created = new UndoReflectCache(
                        extClass,
                        stackField,
                        suspendedField,
                        stepMethod,
                        getRangeMethod,
                        olderField,
                        newerField,
                        currentIdField);
                cachedUndoReflect = created;
                return created;
            } catch (Throwable err) {
                logWarningSafely("Failed to resolve UndoExtension reflection handles", err);
                return null;
            }
        }
    }

    private static Field findField(Class<?> cls, String name) {
        if (cls == null || name == null || name.isEmpty()) {
            return null;
        }
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }

    private static Method findIntMethod(Class<?> cls, String name) {
        if (cls == null || name == null || name.isEmpty()) {
            return null;
        }
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, int.class);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    private static Method findNoArgMethod(Class<?> cls, String name) {
        if (cls == null || name == null || name.isEmpty()) {
            return null;
        }
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    private static boolean performEditorContextAction(View hostView, int actionId) {
        InputMethodService ims = resolveInputMethodService(hostView);
        if (ims == null) {
            return false;
        }
        InputConnection ic = ims.getCurrentInputConnection();
        if (ic == null) {
            return false;
        }
        try {
            return ic.performContextMenuAction(actionId);
        } catch (Throwable err) {
            logWarningSafely("performContextMenuAction failed for 0x" + Integer.toHexString(actionId), err);
            return false;
        }
    }

    private static void dispatchSyntheticCancel(View keyboardView, MotionEvent sourceEvent) {
        MotionEvent cancel = MotionEvent.obtain(sourceEvent);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        CANCELLING.set(Boolean.TRUE);
        try {
            keyboardView.dispatchTouchEvent(cancel);
        } catch (Throwable err) {
            logWarningSafely("Synthetic ACTION_CANCEL dispatch failed", err);
        } finally {
            CANCELLING.remove();
            cancel.recycle();
        }
    }

    private static void performSubtleHaptic(View view) {
        if (view == null) {
            return;
        }
        try {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        } catch (Throwable ignored) {
            // Never fail on haptic feedback.
        }
    }

    /**
     * Classifies an Android key view resource entry name using Gboard's ISO/IEC 9995 grid IDs and
     * Spacebar key ID:
     * <ul>
     *   <li>{@code C01..C13} &rarr; {@link #ROW_2} (2nd letter row: A-L / Bangla middle row)</li>
     *   <li>{@code B00..B12} &rarr; {@link #ROW_3} (3rd letter row: Z-M / Bangla lower row)</li>
     *   <li>{@code key_pos_space} (or {@code key_pos_space_bar} / {@code space}) &rarr;
     *       {@link #ROW_SPACEBAR} (for opt-in Ridmik-style Spacebar language swipe)</li>
     *   <li>Everything else ({@code D*}, {@code E*}, {@code F*}, {@code A*}, {@code key_pos_shift},
     *       {@code key_pos_del}, numpads) &rarr; {@link #ROW_NONE}</li>
     * </ul>
     */
    public static int classifyKeyName(String entryName) {
        if (entryName == null || entryName.isEmpty()) {
            return ROW_NONE;
        }
        if ("key_pos_space".equals(entryName)
                || "key_pos_space_bar".equals(entryName)
                || "space".equals(entryName)) {
            return ROW_SPACEBAR;
        }
        if (entryName.length() != 3) {
            return ROW_NONE;
        }
        char row = entryName.charAt(0);
        char d1 = entryName.charAt(1);
        char d2 = entryName.charAt(2);
        if (d1 < '0' || d1 > '9' || d2 < '0' || d2 > '9') {
            return ROW_NONE;
        }
        int col = (d1 - '0') * 10 + (d2 - '0');
        if (row == 'C' && col >= 1 && col <= 13) {
            return ROW_2;
        }
        if (row == 'B' && col >= 0 && col <= 12) {
            return ROW_3;
        }
        return ROW_NONE;
    }

    public static boolean isRowAllowed(int row, String activeRowsPref) {
        if (row != ROW_2 && row != ROW_3) {
            return false;
        }
        if (RamblerEnhancementsSettings.ROW_SWIPE_ROWS_SECOND_ONLY.equals(activeRowsPref)) {
            return row == ROW_2;
        }
        if (RamblerEnhancementsSettings.ROW_SWIPE_ROWS_THIRD_ONLY.equals(activeRowsPref)) {
            return row == ROW_3;
        }
        return true;
    }

    private static boolean isDisallowedKeyboardSurface(View view) {
        Class<?> cls = view.getClass();
        Boolean cached = DISALLOWED_SURFACE_CACHE.get(cls);
        if (cached != null) {
            return cached.booleanValue();
        }
        String name = cls.getName();
        boolean disallowed = name.contains("WidgetSoftKeyboardView")
                || name.contains("RamblerAlWidget");
        if (DISALLOWED_SURFACE_CACHE.size() < MAX_SURFACE_CLASS_CACHE) {
            DISALLOWED_SURFACE_CACHE.putIfAbsent(cls, Boolean.valueOf(disallowed));
        }
        return disallowed;
    }

    private static boolean isExcludedKeyContainer(View view) {
        Class<?> cls = view.getClass();
        Boolean cached = EXCLUDED_CONTAINER_CACHE.get(cls);
        if (cached != null) {
            return cached.booleanValue();
        }
        String className = cls.getName();
        boolean excluded = className.contains("AccessPointsBar")
                || className.contains("ProactiveSuggestions");
        if (EXCLUDED_CONTAINER_CACHE.size() < MAX_SURFACE_CLASS_CACHE) {
            EXCLUDED_CONTAINER_CACHE.putIfAbsent(cls, Boolean.valueOf(excluded));
        }
        return excluded;
    }

    private static View findTargetSwipeKey(
            View root,
            float x,
            float y,
            String activeRowsPref,
            boolean spacebarLangActive) {
        if (root == null || root.getVisibility() != View.VISIBLE) {
            return null;
        }
        int row = classifyKeyView(root);
        if (row == ROW_SPACEBAR) {
            return spacebarLangActive ? root : null;
        }
        if (row != ROW_NONE) {
            return (activeRowsPref != null && isRowAllowed(row, activeRowsPref)) ? root : null;
        }
        if (!(root instanceof ViewGroup group)) {
            return null;
        }
        if (isExcludedKeyContainer(root)) {
            return null;
        }
        int scrollX = group.getScrollX();
        int scrollY = group.getScrollY();
        for (int i = group.getChildCount() - 1; i >= 0; i--) {
            View child = group.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) {
                continue;
            }
            float childX = x + scrollX - child.getLeft() - child.getTranslationX();
            float childY = y + scrollY - child.getTop() - child.getTranslationY();
            if (childX < 0f || childX >= child.getWidth()
                    || childY < 0f || childY >= child.getHeight()) {
                continue;
            }
            View hit = findTargetSwipeKey(child, childX, childY, activeRowsPref, spacebarLangActive);
            if (hit != null) {
                return hit;
            }
        }
        return null;
    }

    private static int classifyKeyView(View view) {
        int id = view.getId();
        if (id == View.NO_ID) {
            return ROW_NONE;
        }
        synchronized (KEY_ROW_CACHE_LOCK) {
            int cached = KEY_ROW_CACHE.get(id, KEY_ROW_UNCACHED);
            if (cached != KEY_ROW_UNCACHED) {
                return cached;
            }
        }
        String name = TEST_KEY_NAMES.isEmpty() ? null : TEST_KEY_NAMES.get(id);
        if (name == null) {
            try {
                Resources res = view.getResources();
                if (res != null) {
                    name = res.getResourceEntryName(id);
                }
            } catch (Throwable ignored) {
                name = null;
            }
        }
        int classified = classifyKeyName(name);
        synchronized (KEY_ROW_CACHE_LOCK) {
            KEY_ROW_CACHE.put(id, classified);
        }
        return classified;
    }

    private static void refreshSettingsIfNeeded(Context context) {
        long now = SystemClock.elapsedRealtime();
        if (now - lastSettingsReadMs < SETTINGS_CACHE_TTL_MS) {
            return;
        }
        lastSettingsReadMs = now;
        cachedEnabled = RamblerEnhancementsSettings.readRowSwipeUndoEnabled(context);
        cachedMode = RamblerEnhancementsSettings.readRowSwipeUndoMode(context);
        cachedRows = RamblerEnhancementsSettings.readRowSwipeUndoRows(context);
        cachedSpacebarSwipeLangEnabled =
                RamblerEnhancementsSettings.readSpacebarSwipeLanguageEnabled(context);
        cachedSpacebarSwipeLangDirection =
                RamblerEnhancementsSettings.readSpacebarSwipeLanguageDirection(context);
        if (cachedTouchConfigDensity >= 0f) {
            try {
                cachedLongPressTimeout = ViewConfiguration.getLongPressTimeout();
            } catch (Throwable ignored) {
                // Keep cached timeout.
            }
        }
    }

    private static InputMethodService resolveInputMethodService(View view) {
        if (view == null) {
            return null;
        }
        Context current = view.getContext();
        while (current != null) {
            if (current instanceof InputMethodService ims) {
                return ims;
            }
            if (current instanceof ContextWrapper wrapper) {
                Context base = wrapper.getBaseContext();
                if (base == current) {
                    break;
                }
                current = base;
            } else {
                break;
            }
        }
        return null;
    }

    private static boolean isSensitiveOrIncognitoSession(EditorInfo info) {
        return RamblerTextPipeline.isSensitiveOrIncognitoField(info);
    }

    private static long syncRestoreStackForSession(
            InputConnection ic, EditorInfo info, boolean isProtected) {
        String sig = info == null
                ? ""
                : (info.packageName == null ? "" : info.packageName)
                        + "#" + info.fieldId
                        + "#" + info.inputType;
        synchronized (RESTORE_LOCK) {
            InputConnection currentIc = activeInputConnectionRef.get();
            if (isProtected || ic == null || currentIc != ic || !sig.equals(activeEditorSignature)) {
                inputSessionGeneration++;
                activeInputConnectionRef = new WeakReference<InputConnection>(isProtected ? null : ic);
                activeEditorSignature = isProtected ? "" : sig;
                DELETED_WORD_STACK.clear();
            }
            return inputSessionGeneration;
        }
    }

    private static void pushDeletedWord(
            String word, CharSequence remainingBefore, long sessionGen, InputConnection ic) {
        if (word == null || word.isEmpty() || ic == null) {
            return;
        }
        String suffix = "";
        boolean exact = true;
        if (remainingBefore != null && remainingBefore.length() > 0) {
            int len = remainingBefore.length();
            if (len > EXPECTED_CONTEXT_SUFFIX_LEN) {
                suffix = remainingBefore.subSequence(len - EXPECTED_CONTEXT_SUFFIX_LEN, len).toString();
                exact = false;
            } else {
                suffix = remainingBefore.toString();
                exact = len < TEXT_BEFORE_CURSOR_LIMIT;
            }
        }
        synchronized (RESTORE_LOCK) {
            if (sessionGen != inputSessionGeneration || activeInputConnectionRef.get() != ic) {
                return;
            }
            while (DELETED_WORD_STACK.size() >= MAX_RESTORE_STACK) {
                DELETED_WORD_STACK.removeLast();
            }
            DELETED_WORD_STACK.addFirst(new RestoreEntry(word, suffix, exact, sessionGen, ic));
        }
    }

    private static RestoreEntry peekDeletedWord(long sessionGen, InputConnection ic) {
        synchronized (RESTORE_LOCK) {
            if (DELETED_WORD_STACK.isEmpty() || sessionGen != inputSessionGeneration) {
                return null;
            }
            RestoreEntry top = DELETED_WORD_STACK.peekFirst();
            if (top == null || top.sessionGen != sessionGen || top.icRef.get() != ic) {
                DELETED_WORD_STACK.clear();
                return null;
            }
            return top;
        }
    }

    private static void removeRestoredEntryIfSameSession(
            RestoreEntry entry, long sessionGen, InputConnection ic) {
        synchronized (RESTORE_LOCK) {
            if (sessionGen == inputSessionGeneration
                    && activeInputConnectionRef.get() == ic
                    && DELETED_WORD_STACK.peekFirst() == entry) {
                DELETED_WORD_STACK.removeFirst();
            }
        }
    }

    private static boolean isCaretAtExpectedRestoreContext(InputConnection ic, RestoreEntry entry) {
        int queryLen = Math.max(1, entry.expectedBeforeSuffix.length() + 1);
        CharSequence liveBefore = ic.getTextBeforeCursor(queryLen, 0);
        String live = liveBefore == null ? "" : liveBefore.toString();
        if (entry.expectedBeforeSuffix.isEmpty()) {
            return !entry.expectedBeforeExact || live.isEmpty();
        }
        return live.endsWith(entry.expectedBeforeSuffix);
    }

    private static void logWarningSafely(String message, Throwable err) {
        try {
            Log.w(TAG, message, err);
        } catch (Throwable ignored) {
            // Never propagate logging errors into Gboard.
        }
    }

    private static void ensureTopRowBridgeResolved(View keyboardView) {
        if (topRowBridgeResolved) {
            return;
        }
        synchronized (TOP_ROW_BRIDGE_LOCK) {
            if (topRowBridgeResolved) {
                return;
            }
            try {
                ClassLoader loader = RamblerRowSwipeRuntime.class.getClassLoader();
                Class<?> cls = loader != null
                        ? Class.forName(TOP_ROW_SWIPE_RUNTIME_CLASS, false, loader)
                        : Class.forName(TOP_ROW_SWIPE_RUNTIME_CLASS);
                Method touch = cls.getMethod("handleKeyboardTouchEvent", View.class, MotionEvent.class);
                Method commit = cls.getMethod("commitPendingTouchSwipe", View.class);
                topRowTouchMethod = touch;
                topRowCommitMethod = commit;
            } catch (Throwable ignored) {
                topRowTouchMethod = null;
                topRowCommitMethod = null;
            } finally {
                topRowBridgeResolved = true;
            }
        }
    }

    private static int invokeTopRowTouch(View keyboardView, MotionEvent event) {
        if (!topRowBridgeResolved) {
            ensureTopRowBridgeResolved(keyboardView);
        }
        Method touch = topRowTouchMethod;
        if (touch == null) {
            return 0;
        }
        try {
            Object res = touch.invoke(null, keyboardView, event);
            return res instanceof Integer ? ((Integer) res).intValue() : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static void invokeTopRowCommitFlip(View keyboardView) {
        Method commit = topRowCommitMethod;
        if (commit == null) {
            return;
        }
        try {
            commit.invoke(null, keyboardView);
        } catch (Throwable ignored) {
            // Never propagate reflection failures into Gboard touch dispatch.
        }
    }
}
