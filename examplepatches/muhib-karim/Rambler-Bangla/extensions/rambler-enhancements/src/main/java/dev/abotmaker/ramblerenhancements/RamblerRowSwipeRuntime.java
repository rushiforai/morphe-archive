package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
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
 * keyboard rows, plus Spacebar language swipe and top-row flip delegation.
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
    private static final int MAX_TEXT_BEFORE_CURSOR_LIMIT = 2048;
    private static final int EXPECTED_CONTEXT_SUFFIX_LEN = 16;
    private static final int KEY_ROW_UNCACHED = -1;
    private static final int MAX_SURFACE_CLASS_CACHE = 64;
    private static final String TOP_ROW_SWIPE_RUNTIME_CLASS =
            "dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeRuntime";
    private static final int TOP_ROW_SWIPE_SWALLOW = 1;
    private static final int TOP_ROW_SWIPE_TRIGGER_FLIP = 2;

    private static final Map<View, RamblerRowSwipeGesture> GESTURES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final ThreadLocal<Boolean> CANCELLING = new ThreadLocal<>();
    private static final Object KEY_ROW_CACHE_LOCK = new Object();
    private static final SparseIntArray KEY_ROW_CACHE = new SparseIntArray(64);
    private static final ConcurrentHashMap<Class<?>, Boolean> DISALLOWED_SURFACE_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Boolean> EXCLUDED_CONTAINER_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Integer, String> TEST_KEY_NAMES = new ConcurrentHashMap<>();

    private static final Object UNDO_REFLECT_LOCK = new Object();
    private static final Object RESTORE_LOCK = new Object();
    private static final Object TOP_ROW_BRIDGE_LOCK = new Object();

    private static volatile WeakReference<Object> undoExtensionRef;
    private static volatile UndoReflectCache cachedUndoReflect;
    private static volatile float cachedTouchConfigDensity = -1f;
    private static volatile float cachedTouchSlop = 8f;
    private static volatile long cachedLongPressTimeout = RamblerRowSwipeGesture.DEFAULT_LONG_PRESS_TIMEOUT_MS;
    private static volatile boolean topRowBridgeResolved;
    private static volatile Method topRowTouchMethod;
    private static volatile Method topRowCommitMethod;

    private static volatile long lastSettingsReadMs = -SETTINGS_CACHE_TTL_MS;
    private static volatile boolean cachedEnabled;
    private static volatile String cachedMode = RamblerEnhancementsSettings.DEFAULT_ROW_SWIPE_UNDO_MODE;
    private static volatile String cachedRows = RamblerEnhancementsSettings.DEFAULT_ROW_SWIPE_UNDO_ROWS;
    private static volatile boolean cachedSpacebarSwipeLangEnabled;
    private static volatile String cachedSpacebarSwipeLangDirection =
            RamblerEnhancementsSettings.DEFAULT_SPACEBAR_SWIPE_LANGUAGE_DIRECTION;

    private static long inputSessionGeneration = 0L;
    private static WeakReference<InputConnection> activeInputConnectionRef = new WeakReference<>(null);
    private static String activeEditorSignature = "";
    private static final Deque<RestoreEntry> DELETED_WORD_STACK = new ArrayDeque<>();

    private static final class RestoreEntry {
        final String text, expectedBeforeSuffix;
        final boolean expectedBeforeExact;
        final long sessionGen;
        final WeakReference<InputConnection> icRef;

        RestoreEntry(String text, String expectedBeforeSuffix, boolean expectedBeforeExact,
                long sessionGen, InputConnection ic) {
            this.text = text;
            this.expectedBeforeSuffix = expectedBeforeSuffix;
            this.expectedBeforeExact = expectedBeforeExact;
            this.sessionGen = sessionGen;
            this.icRef = new WeakReference<>(ic);
        }
    }

    private static final class UndoReflectCache {
        final Class<?> extClass;
        final Field stackField, suspendedField, olderField, newerField, currentIdField;
        final Method stepMethod, getRangeMethod;

        UndoReflectCache(Class<?> extClass, Field stackField, Field suspendedField,
                Method stepMethod, Method getRangeMethod,
                Field olderField, Field newerField, Field currentIdField) {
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

    public static void onUndoExtensionCreated(Object undoExtension) {
        if (undoExtension != null) undoExtensionRef = new WeakReference<>(undoExtension);
    }

    public static void invalidateSettingsCache() {
        lastSettingsReadMs = -SETTINGS_CACHE_TTL_MS;
    }

    static void seedKeyNameForTesting(int viewId, String resourceEntryName) {
        if (resourceEntryName == null) TEST_KEY_NAMES.remove(viewId);
        else TEST_KEY_NAMES.put(viewId, resourceEntryName);
        synchronized (KEY_ROW_CACHE_LOCK) {
            KEY_ROW_CACHE.delete(viewId);
        }
    }

    public static void onInputSessionChanged() {
        synchronized (RESTORE_LOCK) {
            resetRestoreSessionLocked(null, "", true);
        }
    }

    private static void resetRestoreSessionLocked(InputConnection ic, String sig, boolean incrementGen) {
        inputSessionGeneration = incrementGen ? inputSessionGeneration + 1 : 0L;
        activeInputConnectionRef = new WeakReference<>(ic);
        activeEditorSignature = sig;
        DELETED_WORD_STACK.clear();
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
            resetRestoreSessionLocked(null, "", false);
        }
        cachedTouchConfigDensity = -1f;
        cachedTouchSlop = 8f;
        cachedLongPressTimeout = RamblerRowSwipeGesture.DEFAULT_LONG_PRESS_TIMEOUT_MS;
        lastSettingsReadMs = -SETTINGS_CACHE_TTL_MS;
        cachedEnabled = false;
        cachedMode = RamblerEnhancementsSettings.DEFAULT_ROW_SWIPE_UNDO_MODE;
        cachedRows = RamblerEnhancementsSettings.DEFAULT_ROW_SWIPE_UNDO_ROWS;
        cachedSpacebarSwipeLangEnabled = false;
        cachedSpacebarSwipeLangDirection = RamblerEnhancementsSettings.DEFAULT_SPACEBAR_SWIPE_LANGUAGE_DIRECTION;
    }

    public static boolean onKeyboardTouchEvent(View keyboardView, MotionEvent event) {
        if (keyboardView == null || event == null
                || Boolean.TRUE.equals(CANCELLING.get())
                || isDisallowedKeyboardSurface(keyboardView)) {
            return false;
        }
        int topRowOutcome = invokeTopRowTouch(keyboardView, event);
        if (topRowOutcome == TOP_ROW_SWIPE_SWALLOW) return true;
        if (topRowOutcome == TOP_ROW_SWIPE_TRIGGER_FLIP) {
            RamblerRowSwipeGesture existing = GESTURES.get(keyboardView);
            if (existing != null) existing.reset();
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
            if (gesture != null) gesture.reset();
            if (event.getPointerCount() != 1 || keyboardView.getVisibility() != View.VISIBLE) return false;
            refreshSettingsIfNeeded(keyboardView.getContext());
            boolean rowUndoActive = RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO && cachedEnabled;
            boolean spacebarLangActive = cachedSpacebarSwipeLangEnabled;
            if (!rowUndoActive && !spacebarLangActive) return false;
            View hitKey = findTargetSwipeKey(keyboardView, event.getX(), event.getY(),
                    rowUndoActive ? cachedRows : null, spacebarLangActive);
            if (hitKey == null) return false;
            if (gesture == null) {
                gesture = new RamblerRowSwipeGesture();
                GESTURES.put(keyboardView, gesture);
            }
            if (classifyKeyView(hitKey) == ROW_SPACEBAR) {
                gesture.beginSpacebar(event.getPointerId(0), event.getX(0), event.getY(0),
                        event.getDownTime(), hitKey.getHeight());
            } else {
                gesture.begin(event.getPointerId(0), event.getX(0), event.getY(0),
                        event.getDownTime(), hitKey.getWidth(), hitKey.getHeight());
            }
            return false;
        }
        if (gesture == null) return false;
        if (action == MotionEvent.ACTION_POINTER_DOWN) {
            if (gesture.isConsumed()) return true;
            gesture.disqualify();
            return false;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            boolean wasConsumed = gesture.isConsumed();
            gesture.reset();
            return wasConsumed;
        }
        if (action != MotionEvent.ACTION_MOVE) return gesture.isConsumed();
        if (gesture.isConsumed()) return true;
        if (!gesture.isTrackingOrHolding()) return false;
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
            if (res != null && res.getDisplayMetrics() != null) density = res.getDisplayMetrics().density;
        } catch (Throwable ignored) {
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
                ViewConfiguration vc = ctx != null ? ViewConfiguration.get(ctx) : null;
                if (vc != null) {
                    touchSlop = vc.getScaledTouchSlop();
                    resolvedVc = true;
                }
                longPressTimeout = ViewConfiguration.getLongPressTimeout();
            } catch (Throwable ignored) {
            }
            if (resolvedVc) {
                cachedTouchSlop = touchSlop;
                cachedLongPressTimeout = longPressTimeout;
                cachedTouchConfigDensity = density;
            }
        }

        int pointerId = event.getPointerId(pointerIndex);
        RamblerRowSwipeGesture.MoveOutcome outcome = RamblerRowSwipeGesture.MoveOutcome.PASS_THROUGH;
        for (int h = 0, hs = event.getHistorySize(); h < hs; h++) {
            outcome = gesture.onMove(pointerId, event.getHistoricalX(pointerIndex, h),
                    event.getHistoricalY(pointerIndex, h), event.getHistoricalEventTime(h),
                    density, touchSlop, longPressTimeout);
            if (outcome == RamblerRowSwipeGesture.MoveOutcome.TRIGGER_LEFT
                    || outcome == RamblerRowSwipeGesture.MoveOutcome.TRIGGER_RIGHT
                    || !gesture.isTrackingOrHolding()) {
                break;
            }
        }
        if (outcome != RamblerRowSwipeGesture.MoveOutcome.TRIGGER_LEFT
                && outcome != RamblerRowSwipeGesture.MoveOutcome.TRIGGER_RIGHT
                && gesture.isTrackingOrHolding()) {
            outcome = gesture.onMove(pointerId, event.getX(pointerIndex), event.getY(pointerIndex),
                    event.getEventTime(), density, touchSlop, longPressTimeout);
        }

        return switch (outcome) {
            case HOLD, SWALLOW_CONSUMED -> true;
            case TRIGGER_LEFT, TRIGGER_RIGHT -> {
                if (gesture.isSpacebarMode() && RamblerSpacebarTrigger.isHoldSessionActive()) {
                    gesture.reset();
                    yield false;
                }
                dispatchSyntheticCancel(keyboardView, event);
                boolean isRight = outcome == RamblerRowSwipeGesture.MoveOutcome.TRIGGER_RIGHT;
                boolean fired = gesture.isSpacebarMode()
                        ? executeSpacebarLanguageSwipe(keyboardView, isRight)
                        : executeSwipeAction(keyboardView, isRight);
                if (fired) performSubtleHaptic(keyboardView);
                yield true;
            }
            default -> false;
        };
    }

    private static boolean executeSpacebarLanguageSwipe(View keyboardView, boolean isRight) {
        Context ctx = keyboardView == null ? null : keyboardView.getContext();
        if (ctx == null) return false;
        boolean leftIsNext = RamblerEnhancementsSettings.SPACEBAR_SWIPE_DIR_LEFT_NEXT
                .equals(cachedSpacebarSwipeLangDirection);
        return RamblerVoiceOrbLanguageBridge.cycleLanguage(ctx, (isRight ^ leftIsNext) ? 1 : -1) != null;
    }

    private static boolean executeSwipeAction(View keyboardView, boolean isRight) {
        if (RamblerEnhancementsSettings.ROW_SWIPE_MODE_DELETE_WORD.equals(cachedMode)) {
            return isRight ? performRestoreOrRedo(keyboardView) : performDeletePreviousWord(keyboardView);
        }
        return isRight ? performRedo(keyboardView) : performUndo(keyboardView);
    }

    public static boolean performUndo(View hostView) {
        return performNativeGboardUndoRedo(false) || performEditorContextAction(hostView, android.R.id.undo);
    }

    public static boolean performRedo(View hostView) {
        return performNativeGboardUndoRedo(true) || performEditorContextAction(hostView, android.R.id.redo);
    }

    public static boolean performDeletePreviousWord(View hostView) {
        InputMethodService ims = resolveInputMethodService(hostView);
        InputConnection ic = ims == null ? null : ims.getCurrentInputConnection();
        if (ic == null) return false;
        EditorInfo info = ims.getCurrentInputEditorInfo();
        boolean isProtected = RamblerTextPipeline.isSensitiveOrIncognitoField(info);
        long sessionGen = syncRestoreStackForSession(ic, info, isProtected);

        try {
            ic.beginBatchEdit();
            try {
                CharSequence selected = ic.getSelectedText(0);
                if (selected != null && selected.length() > 0) {
                    String deleted = selected.toString();
                    CharSequence ctxBefore = isProtected ? null
                            : ic.getTextBeforeCursor(EXPECTED_CONTEXT_SUFFIX_LEN + 1, 0);
                    boolean ok = ic.commitText("", 1);
                    if (ok && !isProtected) pushDeletedWord(deleted, ctxBefore, sessionGen, ic);
                    return ok;
                }
                ic.finishComposingText();
                CharSequence before = null;
                int deleteLen = 0;
                for (int limit = TEXT_BEFORE_CURSOR_LIMIT; limit <= MAX_TEXT_BEFORE_CURSOR_LIMIT; ) {
                    before = ic.getTextBeforeCursor(limit, 0);
                    if (before == null || before.length() == 0) return false;
                    deleteLen = computePreviousWordDeleteLength(before);
                    if (!(deleteLen >= before.length() && before.length() >= limit)) break;
                    if (limit >= MAX_TEXT_BEFORE_CURSOR_LIMIT) return false;
                    limit = Math.min(limit * 4, MAX_TEXT_BEFORE_CURSOR_LIMIT);
                }
                if (deleteLen <= 0 || before == null) return false;
                int delStart = before.length() - deleteLen;
                if (delStart == 0 && Character.isLowSurrogate(before.charAt(0))) return false;
                String deleted = before.subSequence(delStart, before.length()).toString();
                CharSequence remainingBefore = before.subSequence(0, delStart);
                boolean ok = ic.deleteSurroundingText(deleteLen, 0);
                if (ok && !isProtected) pushDeletedWord(deleted, remainingBefore, sessionGen, ic);
                return ok;
            } finally {
                ic.endBatchEdit();
            }
        } catch (Throwable err) {
            logWarningSafely("Delete previous word failed", err);
            return false;
        }
    }

    public static boolean performRestoreOrRedo(View hostView) {
        InputMethodService ims = resolveInputMethodService(hostView);
        if (ims != null) {
            InputConnection ic = ims.getCurrentInputConnection();
            EditorInfo info = ims.getCurrentInputEditorInfo();
            boolean isProtected = RamblerTextPipeline.isSensitiveOrIncognitoField(info);
            long sessionGen = syncRestoreStackForSession(ic, info, isProtected);
            if (ic != null && !isProtected) {
                RestoreEntry entry = peekDeletedWord(sessionGen, ic);
                if (entry != null && !entry.text.isEmpty()) {
                    try {
                        CharSequence selected = ic.getSelectedText(0);
                        if ((selected != null && selected.length() > 0)
                                || !isCaretAtExpectedRestoreContext(ic, entry)) {
                            return false;
                        }
                        boolean ok = ic.commitText(entry.text, 1);
                        if (ok) removeRestoredEntryIfSameSession(entry, sessionGen, ic);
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

    public static int computePreviousWordDeleteLength(CharSequence beforeCursor) {
        if (beforeCursor == null || beforeCursor.length() == 0) return 0;
        int end = beforeCursor.length(), idx = end;
        char lastChar = beforeCursor.charAt(idx - 1);
        if (lastChar == '\n') return (idx >= 2 && beforeCursor.charAt(idx - 2) == '\r') ? 2 : 1;
        if (lastChar == '\r') return 1;

        while (idx > 0 && isHorizontalSpace(beforeCursor.charAt(idx - 1))) idx--;
        if (idx == 0) return end;
        if (beforeCursor.charAt(idx - 1) == '\n' || beforeCursor.charAt(idx - 1) == '\r') return end - idx;

        if (isWordCodePoint(Character.codePointBefore(beforeCursor, idx))) {
            while (idx > 0) {
                int cp = Character.codePointBefore(beforeCursor, idx);
                int cc = Character.charCount(cp);
                if (isWordCodePoint(cp)) {
                    idx -= cc;
                } else if ((cp == '\'' || cp == '\u2019') && idx - cc > 0
                        && isWordCodePoint(Character.codePointBefore(beforeCursor, idx - cc))) {
                    idx -= cc;
                } else {
                    break;
                }
            }
        } else {
            boolean prevWasEmojiJoiner = false;
            while (idx > 0) {
                int cp = Character.codePointBefore(beforeCursor, idx);
                int cc = Character.charCount(cp);
                if (cp == 0x200D || isEmojiModifierOrSelector(cp)) {
                    idx -= cc;
                    prevWasEmojiJoiner = true;
                    continue;
                }
                if (isHorizontalSpace(beforeCursor.charAt(idx - 1)) || cp == '\n' || cp == '\r') break;
                if (isWordCodePoint(cp)) {
                    if (prevWasEmojiJoiner && ((cp >= '0' && cp <= '9') || cp == '#' || cp == '*')) {
                        idx -= cc;
                        prevWasEmojiJoiner = false;
                        continue;
                    }
                    break;
                }
                idx -= cc;
                prevWasEmojiJoiner = false;
            }
        }
        return end - idx;
    }

    private static boolean isEmojiModifierOrSelector(int cp) {
        return cp == 0xFE0F || cp == 0xFE0E || cp == 0x20E3
                || (cp >= 0x1F3FB && cp <= 0x1F3FF) || (cp >= 0xE0020 && cp <= 0xE007F);
    }

    private static boolean isHorizontalSpace(char c) {
        return c == ' ' || c == '\t' || c == '\u00A0' || c == '\u200B';
    }

    private static boolean isWordCodePoint(int cp) {
        if (Character.isLetterOrDigit(cp) || cp == '_' || cp == 0x200D || cp == 0x200C) return true;
        int type = Character.getType(cp);
        return type == Character.NON_SPACING_MARK
                || type == Character.COMBINING_SPACING_MARK
                || type == Character.ENCLOSING_MARK;
    }

    private static boolean performNativeGboardUndoRedo(boolean isRedo) {
        WeakReference<Object> ref = undoExtensionRef;
        Object undoExt = ref == null ? null : ref.get();
        if (undoExt == null) return false;
        try {
            UndoReflectCache cache = resolveUndoReflect(undoExt.getClass());
            if (cache == null || (cache.suspendedField != null && cache.suspendedField.getBoolean(undoExt))) {
                return false;
            }
            Object stack = cache.stackField.get(undoExt);
            Object range = stack == null ? null : cache.getRangeMethod.invoke(stack);
            if (range == null) return false;
            int available = isRedo ? cache.newerField.getInt(range) : cache.olderField.getInt(range);
            if (available <= 0) return false;
            cache.stepMethod.invoke(undoExt, isRedo ? 1 : -1);
            return true;
        } catch (Throwable err) {
            logWarningSafely("Native Gboard UndoExtension step failed", err);
            return false;
        }
    }

    private static UndoReflectCache resolveUndoReflect(Class<?> extClass) {
        UndoReflectCache existing = cachedUndoReflect;
        if (existing != null && existing.extClass == extClass) return existing;
        synchronized (UNDO_REFLECT_LOCK) {
            existing = cachedUndoReflect;
            if (existing != null && existing.extClass == extClass) return existing;
            try {
                Field stackField = findField(extClass, RamblerDynamicConfig.UNDO_EXTENSION_STACK_FIELD);
                Method stepMethod = findMethod(extClass, RamblerDynamicConfig.UNDO_EXTENSION_STEP_METHOD, int.class);
                if (stackField == null || stepMethod == null) return null;
                Method getRangeMethod = findMethod(stackField.getType(), RamblerDynamicConfig.UNDO_STACK_GET_RANGE_METHOD);
                if (getRangeMethod == null) return null;
                Class<?> rangeClass = getRangeMethod.getReturnType();
                Field olderField = findField(rangeClass, RamblerDynamicConfig.UNDO_RANGE_OLDER_FIELD);
                Field newerField = findField(rangeClass, RamblerDynamicConfig.UNDO_RANGE_NEWER_FIELD);
                if (olderField == null || newerField == null) return null;
                UndoReflectCache created = new UndoReflectCache(extClass, stackField,
                        findField(extClass, RamblerDynamicConfig.UNDO_EXTENSION_SUSPENDED_FIELD),
                        stepMethod, getRangeMethod, olderField, newerField,
                        findField(rangeClass, RamblerDynamicConfig.UNDO_RANGE_CURRENT_ID_FIELD));
                cachedUndoReflect = created;
                return created;
            } catch (Throwable err) {
                logWarningSafely("Failed to resolve UndoExtension reflection handles", err);
                return null;
            }
        }
    }

    private static Field findField(Class<?> cls, String name) {
        if (cls == null || name == null || name.isEmpty()) return null;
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

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) {
        if (cls == null || name == null || name.isEmpty()) return null;
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    private static boolean performEditorContextAction(View hostView, int actionId) {
        InputMethodService ims = resolveInputMethodService(hostView);
        InputConnection ic = ims == null ? null : ims.getCurrentInputConnection();
        if (ic == null) return false;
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
        if (view == null) return;
        try {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        } catch (Throwable ignored) {
        }
    }

    public static int classifyKeyName(String entryName) {
        if (entryName == null || entryName.isEmpty()) return ROW_NONE;
        if ("key_pos_space".equals(entryName) || "key_pos_space_bar".equals(entryName) || "space".equals(entryName)) {
            return ROW_SPACEBAR;
        }
        if (entryName.length() != 3) return ROW_NONE;
        char row = entryName.charAt(0), d1 = entryName.charAt(1), d2 = entryName.charAt(2);
        if (d1 < '0' || d1 > '9' || d2 < '0' || d2 > '9') return ROW_NONE;
        int col = (d1 - '0') * 10 + (d2 - '0');
        if (row == 'C' && col >= 1 && col <= 13) return ROW_2;
        return (row == 'B' && col >= 0 && col <= 12) ? ROW_3 : ROW_NONE;
    }

    public static boolean isRowAllowed(int row, String activeRowsPref) {
        if (row != ROW_2 && row != ROW_3) return false;
        if (RamblerEnhancementsSettings.ROW_SWIPE_ROWS_SECOND_ONLY.equals(activeRowsPref)) return row == ROW_2;
        if (RamblerEnhancementsSettings.ROW_SWIPE_ROWS_THIRD_ONLY.equals(activeRowsPref)) return row == ROW_3;
        return true;
    }

    private static boolean checkCachedClassName(
            ConcurrentHashMap<Class<?>, Boolean> cache, View view, String tokenA, String tokenB) {
        Class<?> cls = view.getClass();
        Boolean cached = cache.get(cls);
        if (cached != null) return cached;
        String name = cls.getName();
        boolean matched = name.contains(tokenA) || name.contains(tokenB);
        if (cache.size() < MAX_SURFACE_CLASS_CACHE) cache.putIfAbsent(cls, matched);
        return matched;
    }

    private static boolean isDisallowedKeyboardSurface(View view) {
        return checkCachedClassName(DISALLOWED_SURFACE_CACHE, view, "WidgetSoftKeyboardView", "RamblerAlWidget");
    }

    private static boolean isExcludedKeyContainer(View view) {
        return checkCachedClassName(EXCLUDED_CONTAINER_CACHE, view, "AccessPointsBar", "ProactiveSuggestions");
    }

    private static View findTargetSwipeKey(
            View root, float x, float y, String activeRowsPref, boolean spacebarLangActive) {
        if (root == null || root.getVisibility() != View.VISIBLE) return null;
        int row = classifyKeyView(root);
        if (row == ROW_SPACEBAR) return spacebarLangActive ? root : null;
        if (row != ROW_NONE) return (activeRowsPref != null && isRowAllowed(row, activeRowsPref)) ? root : null;
        if (!(root instanceof ViewGroup group) || isExcludedKeyContainer(root)) return null;
        int scrollX = group.getScrollX(), scrollY = group.getScrollY();
        for (int i = group.getChildCount() - 1; i >= 0; i--) {
            View child = group.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            float cx = x + scrollX - child.getLeft() - child.getTranslationX();
            float cy = y + scrollY - child.getTop() - child.getTranslationY();
            if (cx < 0f || cx >= child.getWidth() || cy < 0f || cy >= child.getHeight()) continue;
            View hit = findTargetSwipeKey(child, cx, cy, activeRowsPref, spacebarLangActive);
            if (hit != null) return hit;
        }
        return null;
    }

    private static int classifyKeyView(View view) {
        int id = view.getId();
        if (id == View.NO_ID) return ROW_NONE;
        synchronized (KEY_ROW_CACHE_LOCK) {
            int cached = KEY_ROW_CACHE.get(id, KEY_ROW_UNCACHED);
            if (cached != KEY_ROW_UNCACHED) return cached;
        }
        String name = TEST_KEY_NAMES.isEmpty() ? null : TEST_KEY_NAMES.get(id);
        if (name == null) {
            try {
                Resources res = view.getResources();
                if (res != null) name = res.getResourceEntryName(id);
            } catch (Throwable ignored) {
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
        if (now - lastSettingsReadMs < SETTINGS_CACHE_TTL_MS) return;
        lastSettingsReadMs = now;
        cachedEnabled = RamblerEnhancementsSettings.readRowSwipeUndoEnabled(context);
        cachedMode = RamblerEnhancementsSettings.readRowSwipeUndoMode(context);
        cachedRows = RamblerEnhancementsSettings.readRowSwipeUndoRows(context);
        cachedSpacebarSwipeLangEnabled = RamblerEnhancementsSettings.readSpacebarSwipeLanguageEnabled(context);
        cachedSpacebarSwipeLangDirection = RamblerEnhancementsSettings.readSpacebarSwipeLanguageDirection(context);
        if (cachedTouchConfigDensity >= 0f) {
            try {
                cachedLongPressTimeout = ViewConfiguration.getLongPressTimeout();
            } catch (Throwable ignored) {
            }
        }
    }

    private static InputMethodService resolveInputMethodService(View view) {
        for (Context cur = view == null ? null : view.getContext(); cur != null; ) {
            if (cur instanceof InputMethodService ims) return ims;
            if (cur instanceof ContextWrapper wrapper && wrapper.getBaseContext() != cur) {
                cur = wrapper.getBaseContext();
            } else {
                break;
            }
        }
        return null;
    }

    private static long syncRestoreStackForSession(InputConnection ic, EditorInfo info, boolean isProtected) {
        String sig = info == null ? ""
                : (info.packageName == null ? "" : info.packageName) + "#" + info.fieldId + "#" + info.inputType;
        synchronized (RESTORE_LOCK) {
            if (isProtected || ic == null || activeInputConnectionRef.get() != ic || !sig.equals(activeEditorSignature)) {
                resetRestoreSessionLocked(isProtected ? null : ic, isProtected ? "" : sig, true);
            }
            return inputSessionGeneration;
        }
    }

    private static void pushDeletedWord(String word, CharSequence remainingBefore, long sessionGen, InputConnection ic) {
        if (word == null || word.isEmpty() || ic == null) return;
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
            if (sessionGen != inputSessionGeneration || activeInputConnectionRef.get() != ic) return;
            while (DELETED_WORD_STACK.size() >= MAX_RESTORE_STACK) DELETED_WORD_STACK.removeLast();
            DELETED_WORD_STACK.addFirst(new RestoreEntry(word, suffix, exact, sessionGen, ic));
        }
    }

    private static RestoreEntry peekDeletedWord(long sessionGen, InputConnection ic) {
        synchronized (RESTORE_LOCK) {
            if (DELETED_WORD_STACK.isEmpty() || sessionGen != inputSessionGeneration) return null;
            RestoreEntry top = DELETED_WORD_STACK.peekFirst();
            if (top == null || top.sessionGen != sessionGen || top.icRef.get() != ic) {
                DELETED_WORD_STACK.clear();
                return null;
            }
            return top;
        }
    }

    private static void removeRestoredEntryIfSameSession(RestoreEntry entry, long sessionGen, InputConnection ic) {
        synchronized (RESTORE_LOCK) {
            if (sessionGen == inputSessionGeneration && activeInputConnectionRef.get() == ic
                    && DELETED_WORD_STACK.peekFirst() == entry) {
                DELETED_WORD_STACK.removeFirst();
            }
        }
    }

    private static boolean isCaretAtExpectedRestoreContext(InputConnection ic, RestoreEntry entry) {
        CharSequence liveBefore = ic.getTextBeforeCursor(Math.max(1, entry.expectedBeforeSuffix.length() + 1), 0);
        String live = liveBefore == null ? "" : liveBefore.toString();
        return entry.expectedBeforeSuffix.isEmpty()
                ? (!entry.expectedBeforeExact || live.isEmpty())
                : live.endsWith(entry.expectedBeforeSuffix);
    }

    private static void logWarningSafely(String message, Throwable err) {
        try {
            Log.w(TAG, message, err);
        } catch (Throwable ignored) {
        }
    }

    private static void ensureTopRowBridgeResolved() {
        if (topRowBridgeResolved) return;
        synchronized (TOP_ROW_BRIDGE_LOCK) {
            if (topRowBridgeResolved) return;
            try {
                ClassLoader loader = RamblerRowSwipeRuntime.class.getClassLoader();
                Class<?> cls = loader != null
                        ? Class.forName(TOP_ROW_SWIPE_RUNTIME_CLASS, false, loader)
                        : Class.forName(TOP_ROW_SWIPE_RUNTIME_CLASS);
                topRowTouchMethod = cls.getMethod("handleKeyboardTouchEvent", View.class, MotionEvent.class);
                topRowCommitMethod = cls.getMethod("commitPendingTouchSwipe", View.class);
            } catch (Throwable ignored) {
                topRowTouchMethod = null;
                topRowCommitMethod = null;
            } finally {
                topRowBridgeResolved = true;
            }
        }
    }

    private static int invokeTopRowTouch(View keyboardView, MotionEvent event) {
        if (!topRowBridgeResolved) ensureTopRowBridgeResolved();
        Method touch = topRowTouchMethod;
        if (touch == null) return 0;
        try {
            return touch.invoke(null, keyboardView, event) instanceof Integer res ? res : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static void invokeTopRowCommitFlip(View keyboardView) {
        Method commit = topRowCommitMethod;
        if (commit == null) return;
        try {
            commit.invoke(null, keyboardView);
        } catch (Throwable ignored) {
        }
    }
}
