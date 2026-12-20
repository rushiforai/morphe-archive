package dev.jason.gboardpatches.extension.toprowswipe;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Function;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsProvider;
import dev.jason.gboardpatches.extension.zhuyinslide.GboardZhuyinSlideRuntime;

@SuppressWarnings("unused")
public final class GboardTopRowSwipeRuntime {
    private static final String TAG = "GboardTopRowSwipe";
    static final String QUICK_JS_PAYLOAD_PREFIX = "__hc_qjs__:";
    static final float HORIZONTAL_TRIGGER_DP = 10f, HORIZONTAL_TRIGGER_KEY_WIDTHS = 0.5f;
    static final float TOUCH_HORIZONTAL_TRIGGER_DP = 16f, TOUCH_HORIZONTAL_TRIGGER_KEY_WIDTHS = 0.55f;
    static final float TOUCH_VERTICAL_DISQUALIFY_SLOP_DP = 14f;
    static final float MAX_DOWNWARD_DRIFT_DP = 72f, MAX_UPWARD_DRIFT_DP = 24f;
    public static final int TOUCH_SWIPE_PASS_THROUGH = 0, TOUCH_SWIPE_SWALLOW = 1, TOUCH_SWIPE_TRIGGER_FLIP = 2;
    static final int TOUCH_MOVE_DISQUALIFIED = -1;
    static final long ROW_TRANSITION_DURATION_MS = 160L, SETTINGS_CACHE_WINDOW_MS = 1_000L, CONSUMED_SESSION_RECYCLE_WINDOW_MS = 250L;
    static final String ROW_TRANSITION_OVERLAY_TAG = "gboardpatches:top-row-swipe-transition";

    private static final String SOFT_KEY_VIEW_CLASS_NAME = "com.google.android.libraries.inputmethod.widgets.SoftKeyView";
    private static final String ACCESS_POINTS_BAR_ITEM_SOFT_KEY_VIEW = "com.google.android.libraries.inputmethod.accesspoint.widget.AccessPointsBarItemSoftKeyView";
    private static final String ACCESS_POINTS_BAR_VIEW = "com.google.android.libraries.inputmethod.accesspoint.widget.AccessPointsBar";
    private static final String PROACTIVE_SUGGESTIONS_HOLDER_VIEW = "com.google.android.apps.inputmethod.libs.proactivesuggestion.ProactiveSuggestionsHolderView";
    private static final String FIXED_CANDIDATES_ID = "softkey_holder_fixed_candidates", PROACTIVE_SUGGESTIONS_ID = "key_pos_proactive_suggestions";
    private static final String HEADER_ID_PREFIX = "key_pos_header_", KEYBOARD_HEADER_TAG = ".keyboard-header-area", CANDIDATES_HOLDER_SUFFIX = "CandidatesHolderView";

    private static final Map<View, TouchSwipeSession> TOUCH_SESSIONS = Collections.synchronizedMap(new WeakHashMap<>());
    static final Map<Object, SwipeSession> SESSIONS = Collections.synchronizedMap(new WeakHashMap<>());
    static final Map<Object, VisibleTopRowKey> VISIBLE_TOP_ROW_KEYS = Collections.synchronizedMap(new WeakHashMap<>());
    static final Map<Object, Object> ORIGINAL_KEY_METADATA_BY_PATCHED = new WeakIdentityMap<>();
    static final Map<Object, PatchedTopRowMetadataState> TOP_ROW_CUSTOM_PATCHED_METADATA_MARKERS = new WeakIdentityMap<>();
    private static final ThreadLocal<Map<View, VisibleTopRowKey>> PREVALIDATED_ENGLISH_REFRESH = new ThreadLocal<>();
    private static final Map<View, Runnable> ROW_TRANSITION_OVERLAY_CLEANUPS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<TopRowLayoutKind, TopRowPage> CURRENT_PAGE_BY_LAYOUT_KIND = Collections.synchronizedMap(new EnumMap<>(TopRowLayoutKind.class));
    private static final Object SETTINGS_LOCK = new Object();
    private static final AtomicInteger ENGLISH_FALLBACK_LOG_COUNT = new AtomicInteger(0), ENGLISH_SESSION_LOG_COUNT = new AtomicInteger(0);
    private static final AtomicInteger SESSION_RECYCLE_LOG_COUNT = new AtomicInteger(0), SESSION_CONSUME_LOG_COUNT = new AtomicInteger(0);
    private static final AtomicInteger SESSION_APPLY_LOG_COUNT = new AtomicInteger(0), SESSION_CACHE_HIT_LOG_COUNT = new AtomicInteger(0);
    private static volatile SettingsSnapshot cachedSettingsSnapshot;

    private GboardTopRowSwipeRuntime() {}
    enum TopRowPage { STOCK, CUSTOM }
    enum TopRowLayoutKind { NONE, ZHUYIN, ENGLISH_QWERTY }

    static final class TopRowSlot {
        final int rowIndex; final TopRowLayoutKind layoutKind;
        TopRowSlot(int rowIndex, TopRowLayoutKind layoutKind) { this.rowIndex = rowIndex; this.layoutKind = layoutKind; }
    }

    static final class SwipeSession {
        final Object anchorSoftKeyView; final float startX, startY; final TopRowLayoutKind layoutKind; final int rowIndex;
        boolean armed, consumed; TopRowPage pendingPage; int swipeDirectionSign; long consumedAtElapsedMs;
        SwipeSession(Object anchorSoftKeyView, float startX, float startY, TopRowLayoutKind layoutKind) {
            this(anchorSoftKeyView, startX, startY, layoutKind, -1);
        }
        SwipeSession(Object anchorSoftKeyView, float startX, float startY, TopRowLayoutKind layoutKind, int rowIndex) {
            this.anchorSoftKeyView = anchorSoftKeyView; this.startX = startX; this.startY = startY;
            this.layoutKind = layoutKind; this.rowIndex = rowIndex;
        }
    }

    static final class TouchSwipeSession {
        final WeakReference<View> anchorSoftKeyView;
        final int pointerId, rowIndex; final float startX, startY; final TopRowLayoutKind layoutKind;
        boolean consumed, disqualified, finishOnCommit; TopRowPage pendingPage; int swipeDirectionSign;
        TouchSwipeSession(View anchorSoftKeyView, int pointerId, float startX, float startY, TopRowLayoutKind layoutKind, int rowIndex) {
            this.anchorSoftKeyView = new WeakReference<>(anchorSoftKeyView);
            this.pointerId = pointerId; this.startX = startX; this.startY = startY; this.layoutKind = layoutKind; this.rowIndex = rowIndex;
        }
        View resolveAnchorSoftKeyView() { return anchorSoftKeyView.get(); }
    }

    static final class VisibleTopRowKey {
        final Object originalMetadata; final int rowIndex; final TopRowLayoutKind layoutKind;
        VisibleTopRowKey(Object originalMetadata, int rowIndex, TopRowLayoutKind layoutKind) {
            this.originalMetadata = originalMetadata; this.rowIndex = rowIndex; this.layoutKind = layoutKind;
        }
    }

    static final class PatchedTopRowMetadataState {
        final TopRowLayoutKind layoutKind; final int rowIndex, quickJsTimeoutMs;
        final boolean isJavaScript, quickJsAutoUseAllInput; final String quickJsScriptSource;
        PatchedTopRowMetadataState(TopRowLayoutKind layoutKind, int rowIndex, TopRowItem item) {
            this.layoutKind = layoutKind; this.rowIndex = rowIndex;
            this.isJavaScript = item != null && item.isJavaScript;
            this.quickJsScriptSource = isJavaScript ? item.scriptText : null;
            this.quickJsTimeoutMs = item != null ? item.timeoutMs : GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MS;
            this.quickJsAutoUseAllInput = isJavaScript && item != null && item.autoUseAllInput;
        }
    }

    static final class QuickJsSlotConfig {
        final TopRowLayoutKind layoutKind; final int rowIndex, timeoutMs; final String scriptSource; final boolean autoUseAllInput;
        QuickJsSlotConfig(TopRowLayoutKind layoutKind, int rowIndex, String scriptSource, int timeoutMs) {
            this(layoutKind, rowIndex, scriptSource, timeoutMs, false);
        }
        QuickJsSlotConfig(TopRowLayoutKind layoutKind, int rowIndex, String scriptSource, int timeoutMs, boolean autoUseAllInput) {
            this.layoutKind = layoutKind; this.rowIndex = rowIndex; this.scriptSource = scriptSource;
            this.timeoutMs = timeoutMs; this.autoUseAllInput = autoUseAllInput;
        }
    }

    static final class RowSnapshot {
        final ViewGroup host; final Rect bounds; final Bitmap bitmap;
        RowSnapshot(ViewGroup host, Rect bounds, Bitmap bitmap) { this.host = host; this.bounds = bounds; this.bitmap = bitmap; }
    }

    static final class TopRowItem {
        final String label, commitText, scriptText; final boolean isJavaScript, autoUseAllInput; final int timeoutMs;
        TopRowItem(String label, String commitText) { this(label, commitText, false, "", GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MS, false); }
        TopRowItem(String label, String commitText, boolean isJavaScript, String scriptText, int timeoutMs) {
            this(label, commitText, isJavaScript, scriptText, timeoutMs, false);
        }
        TopRowItem(String label, String commitText, boolean isJavaScript, String scriptText, int timeoutMs, boolean autoUseAllInput) {
            this.label = label; this.commitText = commitText; this.isJavaScript = isJavaScript;
            this.scriptText = scriptText; this.timeoutMs = timeoutMs; this.autoUseAllInput = isJavaScript && autoUseAllInput;
        }
    }

    static final class SettingsSnapshot {
        final long loadedAtElapsedMs; final boolean available, enabled, zhuyinEnabled, englishQwertyEnabled;
        final String globalJavaScript; final GboardTopRowSwipeSettings.JavaScriptRuntimeLimits javaScriptRuntimeLimits; final TopRowItem[] items;
        SettingsSnapshot(long loadedAtElapsedMs, boolean available, boolean enabled, boolean zhuyinEnabled, boolean englishQwertyEnabled,
                String globalJavaScript, GboardTopRowSwipeSettings.JavaScriptRuntimeLimits limits, TopRowItem[] items) {
            this.loadedAtElapsedMs = loadedAtElapsedMs; this.available = available; this.enabled = enabled;
            this.zhuyinEnabled = zhuyinEnabled; this.englishQwertyEnabled = englishQwertyEnabled;
            this.globalJavaScript = globalJavaScript != null ? globalJavaScript : "";
            this.javaScriptRuntimeLimits = limits != null ? limits : GboardTopRowSwipeSettings.defaultJavaScriptRuntimeLimits();
            this.items = items;
        }
    }

    private static final class ResolvedCandidate {
        final TopRowSlot slot; final GboardTopRowSwipeRuntimeSupport.KeyBehavior behavior;
        ResolvedCandidate(TopRowSlot slot, GboardTopRowSwipeRuntimeSupport.KeyBehavior behavior) { this.slot = slot; this.behavior = behavior; }
    }

    public static Object patchIncomingSoftKeyMetadata(Object receiver, Object keyMetadata) {
        if (!(receiver instanceof View view) || keyMetadata == null || TOP_ROW_CUSTOM_PATCHED_METADATA_MARKERS.containsKey(keyMetadata)) {
            return keyMetadata;
        }
        try {
            SettingsSnapshot snapshot = settingsSnapshot(view.getContext());
            ClassLoader cl = snapshot.enabled ? receiver.getClass().getClassLoader() : null;
            if (cl == null) return keyMetadata;
            GboardTopRowSwipeRuntimeSupport.ReflectionHandles handles = GboardTopRowSwipeRuntimeSupport.reflectionHandles(cl);
            Object orig = resolveOriginalKeyMetadata(keyMetadata);
            GboardTopRowSwipeRuntimeSupport.KeyBehavior behavior = GboardTopRowSwipeRuntimeSupport.inspectKeyBehavior(handles, orig);
            TopRowSlot slot = topRowSlotForCustomPage(snapshot, view, behavior);
            if (slot == null) return keyMetadata;
            TopRowItem item = customTopRowItem(snapshot, slot.rowIndex);
            Object builder = handles.keyMetadataBuilderConstructor.newInstance();
            handles.copyKeyMetadataMethod.invoke(builder, orig);
            GboardTopRowSwipeRuntimeSupport.LabelSet labels = GboardTopRowSwipeRuntimeSupport.appendOrReplaceTextLabelIds(
                    handles.extractKeyLabelIds(orig), handles.extractKeyLabelTexts(orig),
                    GboardTopRowSwipeRuntimeSupport.PRIMARY_LABEL_VIEW_ID, item.label);
            handles.setKeyLabelTextsMethod.invoke(builder, labels.ids, Arrays.asList(labels.texts));
            Object pressAction = handles.buildPlainTextAction(handles.pressActionType,
                    item.isJavaScript ? QUICK_JS_PAYLOAD_PREFIX : item.commitText, item.label);
            if (pressAction == null) return keyMetadata;
            handles.replaceActionOnKeyMetadataBuilder(builder, handles.pressActionType, pressAction);
            Object patched = handles.buildKeyMetadataMethod.invoke(builder);
            if (patched != null) {
                GboardZhuyinSlideRuntime.inheritPatchedMetadata(orig, patched);
                ORIGINAL_KEY_METADATA_BY_PATCHED.put(patched, orig);
                TOP_ROW_CUSTOM_PATCHED_METADATA_MARKERS.put(patched, new PatchedTopRowMetadataState(slot.layoutKind, slot.rowIndex, item));
                return patched;
            }
        } catch (Throwable ignored) {}
        return keyMetadata;
    }

    public static void afterSoftKeyBound(Object receiver) {
        if (!(receiver instanceof View view) || isPrevalidatedEnglishRefreshView(view)) return;
        try {
            SettingsSnapshot snapshot = settingsSnapshot(view.getContext());
            ClassLoader cl = snapshot.enabled ? receiver.getClass().getClassLoader() : null;
            if (cl == null) { VISIBLE_TOP_ROW_KEYS.remove(receiver); return; }
            GboardTopRowSwipeRuntimeSupport.ReflectionHandles handles = GboardTopRowSwipeRuntimeSupport.reflectionHandles(cl);
            Object original = resolveOriginalKeyMetadata(handles.softKeyMetadataField.get(receiver));
            TopRowSlot slot = original != null ? topRowSlotForViewAndBehavior(view,
                    GboardTopRowSwipeRuntimeSupport.inspectKeyBehavior(handles, original)) : null;
            if (slot == null || !isLayoutEnabled(snapshot, slot.layoutKind)) VISIBLE_TOP_ROW_KEYS.remove(receiver);
            else VISIBLE_TOP_ROW_KEYS.put(receiver, new VisibleTopRowKey(original, slot.rowIndex, slot.layoutKind));
        } catch (Throwable ignored) {
            VISIBLE_TOP_ROW_KEYS.remove(receiver);
        }
    }

    public static Object maybeArmAndResolveTopRowOwner(Object tracker, Object incomingSoftKeyView, Object hitSoftKeyView, float x, float y) {
        if (tracker == null) return incomingSoftKeyView;
        long now = SystemClock.elapsedRealtime();
        SwipeSession session = SESSIONS.get(tracker);
        if (shouldRecycleSessionForIncomingView(session, incomingSoftKeyView, hitSoftKeyView)) {
            logLimited(SESSION_RECYCLE_LOG_COUNT, "recycle-detached tracker=" + trackerId(tracker) + " layout=" + session.layoutKind);
            clearSwipeSession(tracker);
            session = null;
        }
        if (shouldRecycleConsumedSession(now, session)) {
            logLimited(SESSION_RECYCLE_LOG_COUNT, "recycle tracker=" + trackerId(tracker) + " layout=" + session.layoutKind
                    + " ageMs=" + (now - session.consumedAtElapsedMs) + " pendingPage=" + session.pendingPage);
            clearSwipeSession(tracker);
            session = null;
        }
        if (session == null) {
            Object owner = incomingSoftKeyView instanceof View ? incomingSoftKeyView : hitSoftKeyView;
            if (owner instanceof View candidateView) {
                try {
                    ResolvedCandidate resolved = resolveAndHydrateCandidate(candidateView, owner, true);
                    if (resolved != null) {
                        SESSIONS.put(tracker, new SwipeSession(owner, x, y, resolved.slot.layoutKind, resolved.slot.rowIndex));
                        maybeLogEnglishSessionCreate(candidateView, resolved.behavior, resolved.slot);
                    }
                } catch (Throwable ignored) {}
            }
            return incomingSoftKeyView;
        }
        if (session.armed || session.consumed) return session.armed ? session.anchorSoftKeyView : incomingSoftKeyView;
        if (!(session.anchorSoftKeyView instanceof View anchorView)) {
            clearSwipeSession(tracker);
            return incomingSoftKeyView;
        }
        float dx = x - session.startX, dy = y - session.startY;
        float horizPx = Math.max(dpToPx(anchorView, HORIZONTAL_TRIGGER_DP), anchorView.getWidth() * HORIZONTAL_TRIGGER_KEY_WIDTHS);
        if (Math.abs(dx) >= horizPx && Math.max(0f, dy) <= dpToPx(anchorView, MAX_DOWNWARD_DRIFT_DP)
                && Math.max(0f, -dy) <= dpToPx(anchorView, MAX_UPWARD_DRIFT_DP)) {
            session.armed = true;
            session.swipeDirectionSign = dx >= 0f ? 1 : -1;
            return session.anchorSoftKeyView;
        }
        return incomingSoftKeyView;
    }

    private static ResolvedCandidate resolveAndHydrateCandidate(View candidateView, Object candidateKey, boolean withLogs) throws Throwable {
        SettingsSnapshot snapshot = settingsSnapshot(candidateView.getContext());
        ClassLoader cl = snapshot.enabled ? candidateKey.getClass().getClassLoader() : null;
        if (cl == null) return null;
        GboardTopRowSwipeRuntimeSupport.ReflectionHandles handles = GboardTopRowSwipeRuntimeSupport.reflectionHandles(cl);
        Object currentMeta = handles.softKeyMetadataField.get(candidateKey);
        GboardTopRowSwipeRuntimeSupport.KeyBehavior behavior = GboardTopRowSwipeRuntimeSupport.inspectKeyBehavior(
                handles, resolveOriginalKeyMetadata(currentMeta));
        TopRowSlot slot = topRowSlotFromVisibleCache(candidateKey);
        if (slot == null) {
            slot = topRowSlotForViewAndBehavior(candidateView, behavior);
        } else if (withLogs) {
            logLimited(SESSION_CACHE_HIT_LOG_COUNT, "cache-hit viewId="
                    + GboardTopRowSwipeRuntimeSupport.safeViewName(candidateView) + " rowIndex=" + slot.rowIndex + " layout=" + slot.layoutKind);
        }
        if (slot == null) {
            slot = recoverMarkerSlot(topRowSlotFromVisibleState(candidateKey), viewSlotIndex(candidateView),
                    hasQuickJsMarkerPayload(handles, null, currentMeta), inferLayoutKind(candidateView, handles), snapshot);
        }
        if (slot == null || !isLayoutEnabled(snapshot, slot.layoutKind)) {
            if (withLogs) maybeLogEnglishCandidateMiss(candidateView, behavior, snapshot);
            return null;
        }
        int hydrated = slot.layoutKind == TopRowLayoutKind.ZHUYIN ? hydrateConfirmedZhuyinRow(handles, candidateView)
                : (slot.layoutKind == TopRowLayoutKind.ENGLISH_QWERTY ? hydrateConfirmedEnglishQwertyRow(handles, candidateView) : -1);
        return hydrated == slot.rowIndex ? new ResolvedCandidate(slot, behavior) : null;
    }

    public static void clearSwipeSession(Object tracker) {
        if (tracker == null) return;
        SwipeSession removed = SESSIONS.remove(tracker);
        if (removed != null) applyPendingPageIfNeeded(removed);
    }

    public static void finishSwipeSession(Object tracker) {
        SwipeSession session = SESSIONS.get(tracker);
        if (session != null && (session.consumed || session.pendingPage != null)) clearSwipeSession(tracker);
    }

    public static int handleKeyboardTouchEvent(View keyboardView, MotionEvent event) {
        if (keyboardView == null || event == null) return TOUCH_SWIPE_PASS_THROUGH;
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            TOUCH_SESSIONS.remove(keyboardView);
            if (event.getPointerCount() != 1 || keyboardView.getVisibility() != View.VISIBLE) return TOUCH_SWIPE_PASS_THROUGH;
            try {
                View hitKey = findHitSoftKeyView(keyboardView, event.getX(0), event.getY(0));
                if (hitKey == null || isDisallowedTopRowSurface(hitKey)) return TOUCH_SWIPE_PASS_THROUGH;
                ResolvedCandidate resolved = resolveAndHydrateCandidate(hitKey, hitKey, false);
                if (resolved != null) {
                    TOUCH_SESSIONS.put(keyboardView, new TouchSwipeSession(hitKey, event.getPointerId(0),
                            event.getX(0), event.getY(0), resolved.slot.layoutKind, resolved.slot.rowIndex));
                }
            } catch (Throwable ignored) {
                TOUCH_SESSIONS.remove(keyboardView);
            }
            return TOUCH_SWIPE_PASS_THROUGH;
        }
        TouchSwipeSession session = TOUCH_SESSIONS.get(keyboardView);
        if (session == null) return TOUCH_SWIPE_PASS_THROUGH;
        if (action == MotionEvent.ACTION_POINTER_DOWN) {
            if (session.consumed) return TOUCH_SWIPE_SWALLOW;
            session.disqualified = true;
            return TOUCH_SWIPE_PASS_THROUGH;
        }
        if (action == MotionEvent.ACTION_CANCEL) {
            boolean wasConsumed = session.consumed;
            TOUCH_SESSIONS.remove(keyboardView);
            return wasConsumed ? TOUCH_SWIPE_SWALLOW : TOUCH_SWIPE_PASS_THROUGH;
        }
        if (action == MotionEvent.ACTION_UP) {
            if (session.consumed) { TOUCH_SESSIONS.remove(keyboardView); return TOUCH_SWIPE_SWALLOW; }
            if (!session.disqualified && event.getPointerCount() == 1) {
                int pi = event.findPointerIndex(session.pointerId);
                if (pi >= 0 && evaluateTouchSwipeMoveForView(session.resolveAnchorSoftKeyView(),
                        event.getX(pi) - session.startX, event.getY(pi) - session.startY) == TOUCH_SWIPE_TRIGGER_FLIP) {
                    armTouchSwipeTrigger(session, event.getX(pi) - session.startX, true);
                    return TOUCH_SWIPE_TRIGGER_FLIP;
                }
            }
            TOUCH_SESSIONS.remove(keyboardView);
            return TOUCH_SWIPE_PASS_THROUGH;
        }
        if (action != MotionEvent.ACTION_MOVE) return session.consumed ? TOUCH_SWIPE_SWALLOW : TOUCH_SWIPE_PASS_THROUGH;
        if (session.consumed) return TOUCH_SWIPE_SWALLOW;
        int pi = (!session.disqualified && event.getPointerCount() == 1 && keyboardView.getVisibility() == View.VISIBLE)
                ? event.findPointerIndex(session.pointerId) : -1;
        if (pi < 0) { session.disqualified = true; return TOUCH_SWIPE_PASS_THROUGH; }
        for (int h = 0; h < event.getHistorySize(); h++) {
            int step = stepTouchMove(session, event.getHistoricalX(pi, h), event.getHistoricalY(pi, h));
            if (step != TOUCH_SWIPE_PASS_THROUGH) return step == TOUCH_SWIPE_TRIGGER_FLIP ? TOUCH_SWIPE_TRIGGER_FLIP : TOUCH_SWIPE_PASS_THROUGH;
        }
        return stepTouchMove(session, event.getX(pi), event.getY(pi)) == TOUCH_SWIPE_TRIGGER_FLIP
                ? TOUCH_SWIPE_TRIGGER_FLIP : TOUCH_SWIPE_PASS_THROUGH;
    }

    private static int stepTouchMove(TouchSwipeSession session, float x, float y) {
        float dx = x - session.startX, dy = y - session.startY;
        int eval = evaluateTouchSwipeMoveForView(session.resolveAnchorSoftKeyView(), dx, dy);
        if (eval == TOUCH_MOVE_DISQUALIFIED) session.disqualified = true;
        else if (eval == TOUCH_SWIPE_TRIGGER_FLIP) armTouchSwipeTrigger(session, dx, false);
        return eval;
    }

    public static void commitPendingTouchSwipe(View keyboardView) {
        TouchSwipeSession session = keyboardView != null ? TOUCH_SESSIONS.get(keyboardView) : null;
        if (session == null) return;
        TopRowPage pending = session.pendingPage;
        session.pendingPage = null;
        if (session.finishOnCommit) TOUCH_SESSIONS.remove(keyboardView);
        View anchorView = pending != null ? session.resolveAnchorSoftKeyView() : null;
        if (anchorView == null) return;
        SwipeSession synthetic = new SwipeSession(anchorView, session.startX, session.startY, session.layoutKind, session.rowIndex);
        synthetic.consumed = true;
        synthetic.pendingPage = pending;
        synthetic.swipeDirectionSign = session.swipeDirectionSign;
        logLimited(SESSION_CONSUME_LOG_COUNT, "touch-consume layout=" + session.layoutKind + " pendingPage=" + pending);
        applyPendingPageIfNeeded(synthetic);
    }

    static void clearTouchSessionsForTests() { TOUCH_SESSIONS.clear(); }

    private static void armTouchSwipeTrigger(TouchSwipeSession session, float dx, boolean finishOnCommit) {
        TopRowPage visiblePage = currentPage(session.layoutKind);
        try {
            View anchorView = session.resolveAnchorSoftKeyView();
            ClassLoader cl = anchorView != null ? anchorView.getClass().getClassLoader() : null;
            Object meta = cl != null ? GboardTopRowSwipeRuntimeSupport.reflectionHandles(cl).softKeyMetadataField.get(anchorView) : null;
            if (meta != null) {
                visiblePage = isTopRowCustomPatchedMetadata(meta) ? TopRowPage.CUSTOM : TopRowPage.STOCK;
                setCurrentPage(session.layoutKind, visiblePage);
            }
        } catch (Throwable ignored) {}
        session.consumed = true;
        session.finishOnCommit = finishOnCommit;
        session.pendingPage = toggledPage(visiblePage);
        session.swipeDirectionSign = dx >= 0f ? 1 : -1;
    }

    private static int evaluateTouchSwipeMoveForView(View anchorView, float dx, float dy) {
        if (anchorView == null) return TOUCH_MOVE_DISQUALIFIED;
        float triggerPx = Math.max(dpToPx(anchorView, TOUCH_HORIZONTAL_TRIGGER_DP), anchorView.getWidth() * TOUCH_HORIZONTAL_TRIGGER_KEY_WIDTHS);
        float maxDownPx = Math.min(dpToPx(anchorView, MAX_DOWNWARD_DRIFT_DP), Math.max(dpToPx(anchorView, 28f), anchorView.getHeight() * 0.58f));
        return evaluateTouchSwipeMove(dx, dy, triggerPx, maxDownPx, dpToPx(anchorView, MAX_UPWARD_DRIFT_DP), dpToPx(anchorView, TOUCH_VERTICAL_DISQUALIFY_SLOP_DP));
    }

    static int evaluateTouchSwipeMove(float dx, float dy, float horizontalTriggerPx, float maxDownPx, float maxUpPx, float verticalDisqualifySlopPx) {
        float absX = Math.abs(dx), absY = Math.abs(dy);
        if (dy > maxDownPx || -dy > maxUpPx || (absY > verticalDisqualifySlopPx && absY > absX * 0.85f)) return TOUCH_MOVE_DISQUALIFIED;
        return absX >= horizontalTriggerPx && absX >= absY * 1.5f ? TOUCH_SWIPE_TRIGGER_FLIP : TOUCH_SWIPE_PASS_THROUGH;
    }

    private static boolean isSoftKeyView(View view) {
        for (Class<?> c = view.getClass(); c != null && c != View.class; c = c.getSuperclass()) {
            if (SOFT_KEY_VIEW_CLASS_NAME.equals(c.getName())) return true;
        }
        return false;
    }

    private static View findHitSoftKeyView(View root, float x, float y) {
        if (root == null || root.getVisibility() != View.VISIBLE) return null;
        if (isSoftKeyView(root)) return root;
        if (!(root instanceof ViewGroup group)) return null;
        String cls = root.getClass().getName();
        if (ACCESS_POINTS_BAR_VIEW.equals(cls) || PROACTIVE_SUGGESTIONS_HOLDER_VIEW.equals(cls) || cls.endsWith(CANDIDATES_HOLDER_SUFFIX)) return null;
        int sx = group.getScrollX(), sy = group.getScrollY();
        for (int i = group.getChildCount() - 1; i >= 0; i--) {
            View c = group.getChildAt(i);
            if (c == null || c.getVisibility() != View.VISIBLE) continue;
            float cx = x + sx - c.getLeft() - c.getTranslationX(), cy = y + sy - c.getTop() - c.getTranslationY();
            if (cx >= 0f && cx < c.getWidth() && cy >= 0f && cy < c.getHeight()) {
                View hit = findHitSoftKeyView(c, cx, cy);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    public static boolean maybeConsumeTopRowSwipe(Object gestureDispatcher, Object tracker, Object action, Object keyMetadata) {
        if (isTopRowCustomPatchedMetadata(keyMetadata)) {
            Context context = null;
            try {
                ClassLoader cl = gestureDispatcher != null ? gestureDispatcher.getClass().getClassLoader() : null;
                if (cl != null) context = GboardTopRowSwipeRuntimeSupport.reflectionHandles(cl).extractGestureDispatcherContext(gestureDispatcher);
            } catch (Throwable ignored) {}
            if (shouldConsumeDisabledTopRowCustomDispatch(context, keyMetadata)) return true;
        }
        SwipeSession session = SESSIONS.get(tracker);
        if (session == null || !session.armed || session.consumed) return false;
        Context context = session.anchorSoftKeyView instanceof View view ? view.getContext() : null;
        if (!isLayoutEnabled(settingsSnapshot(context), session.layoutKind)) return false;
        TopRowPage visiblePage = keyMetadata != null
                ? (isTopRowCustomPatchedMetadata(keyMetadata) ? TopRowPage.CUSTOM : TopRowPage.STOCK)
                : currentPage(session.layoutKind);
        if (keyMetadata != null) setCurrentPage(session.layoutKind, visiblePage);
        session.consumed = true;
        session.consumedAtElapsedMs = SystemClock.elapsedRealtime();
        session.pendingPage = toggledPage(visiblePage);
        logLimited(SESSION_CONSUME_LOG_COUNT, "consume tracker=" + trackerId(tracker) + " layout=" + session.layoutKind + " pendingPage=" + session.pendingPage);
        return true;
    }

    public static boolean maybeConsumeQuickJsTopRowPress(Object gestureDispatcher, Object action, Object keyMetadata) {
        return maybeConsumeQuickJsTopRowPress(gestureDispatcher, null, action, null, keyMetadata);
    }

    public static boolean maybeConsumeQuickJsTopRowPress(Object gestureDispatcher, Object tracker, Object action, Object actionData, Object keyMetadata) {
        if (!(action instanceof Enum<?> actionEnum) || !"PRESS".equals(actionEnum.name())) return false;
        try {
            ClassLoader cl = gestureDispatcher != null ? gestureDispatcher.getClass().getClassLoader() : null;
            if (cl == null) return false;
            GboardTopRowSwipeRuntimeSupport.ReflectionHandles handles = GboardTopRowSwipeRuntimeSupport.reflectionHandles(cl);
            boolean markerPayload = hasQuickJsMarkerPayload(handles, actionData, keyMetadata);
            QuickJsSlotConfig config = quickJsSlotConfig(keyMetadata);
            if (config == null && markerPayload) config = quickJsSlotConfigFromSession(handles, tracker, gestureDispatcher);
            return GboardQuickJsFeature.consumeTopRowSwipeScript(handles, gestureDispatcher, config, markerPayload);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static SettingsSnapshot settingsSnapshot(Context context) {
        long now = SystemClock.elapsedRealtime();
        SettingsSnapshot cached = cachedSettingsSnapshot;
        if (cached != null && cached.available && now - cached.loadedAtElapsedMs <= SETTINGS_CACHE_WINDOW_MS) return cached;
        SettingsSnapshot loaded;
        synchronized (SETTINGS_LOCK) {
            SettingsSnapshot current = cachedSettingsSnapshot;
            if (current != null && current.available && now - current.loadedAtElapsedMs <= SETTINGS_CACHE_WINDOW_MS) return current;
            loaded = loadSettingsSnapshot(context, now);
            cachedSettingsSnapshot = loaded.available ? loaded : null;
        }
        applySettingsSnapshotRuntimeState(loaded);
        return loaded;
    }

    static void clearSettingsSnapshotCache() { synchronized (SETTINGS_LOCK) { cachedSettingsSnapshot = null; } }

    static SettingsSnapshot settingsSnapshotFromProviderValues(Boolean enabled, Boolean zhuyinEnabled, Boolean englishQwertyEnabled,
            List<String> displays, List<String> commits, long loadedAtElapsedMs) {
        ArrayList<String> scripts = new ArrayList<>(GboardTopRowSwipeSettings.SLOT_COUNT);
        int[] timeouts = new int[GboardTopRowSwipeSettings.SLOT_COUNT];
        for (int i = 0; i < GboardTopRowSwipeSettings.SLOT_COUNT; i++) {
            scripts.add("");
            timeouts[i] = GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MS;
        }
        return settingsSnapshotFromProviderValues(enabled, zhuyinEnabled, englishQwertyEnabled, displays, commits,
                new boolean[GboardTopRowSwipeSettings.SLOT_COUNT], scripts, timeouts, "",
                GboardTopRowSwipeSettings.DEFAULT_RESPONSE_BODY_LIMIT_BYTES, GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MAX_MS,
                GboardTopRowSwipeSettings.DEFAULT_MEMORY_LIMIT_BYTES, GboardTopRowSwipeSettings.DEFAULT_MAX_STACK_BYTES, loadedAtElapsedMs);
    }

    static SettingsSnapshot settingsSnapshotFromProviderValues(Boolean enabled, Boolean zhuyinEnabled, Boolean englishQwertyEnabled,
            List<String> displays, List<String> commits, boolean[] isJavaScripts, List<String> scripts, int[] timeouts,
            String globalJavaScript, int responseBodyLimitBytes, int timeoutMaxMs, int memoryLimitBytes, int maxStackBytes, long loadedAtElapsedMs) {
        return settingsSnapshotFromProviderValues(enabled, zhuyinEnabled, englishQwertyEnabled, displays, commits,
                isJavaScripts, scripts, timeouts, new boolean[GboardTopRowSwipeSettings.SLOT_COUNT], globalJavaScript,
                responseBodyLimitBytes, timeoutMaxMs, memoryLimitBytes, maxStackBytes, loadedAtElapsedMs);
    }

    static SettingsSnapshot settingsSnapshotFromProviderValues(Boolean enabled, Boolean zhuyinEnabled, Boolean englishQwertyEnabled,
            List<String> displays, List<String> commits, boolean[] isJavaScripts, List<String> scripts, int[] timeouts,
            boolean[] autoUseAllInputs, String globalJavaScript, int responseBodyLimitBytes, int timeoutMaxMs,
            int memoryLimitBytes, int maxStackBytes, long loadedAtElapsedMs) {
        int n = GboardTopRowSwipeSettings.SLOT_COUNT;
        if (enabled == null || zhuyinEnabled == null || englishQwertyEnabled == null || displays == null || displays.size() != n
                || commits == null || commits.size() != n || isJavaScripts == null || isJavaScripts.length != n
                || scripts == null || scripts.size() != n || timeouts == null || timeouts.length != n
                || !hasValidStrings(displays, true) || !hasValidStrings(commits, false) || !hasValidStrings(scripts, false)) {
            return unavailableSettingsSnapshot(loadedAtElapsedMs);
        }
        boolean[] safeAuto = autoUseAllInputs != null && autoUseAllInputs.length == n ? autoUseAllInputs : new boolean[n];
        GboardTopRowSwipeSettings.JavaScriptRuntimeLimits limits = GboardTopRowSwipeSettings.sanitizeJavaScriptRuntimeLimits(
                new GboardTopRowSwipeSettings.JavaScriptRuntimeLimits(responseBodyLimitBytes, timeoutMaxMs, memoryLimitBytes, maxStackBytes));
        ArrayList<Boolean> jsBox = new ArrayList<>(n), autoBox = new ArrayList<>(n);
        ArrayList<Integer> timeoutBox = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            jsBox.add(Boolean.valueOf(isJavaScripts[i]));
            autoBox.add(Boolean.valueOf(safeAuto[i]));
            timeoutBox.add(Integer.valueOf(timeouts[i]));
        }
        return new SettingsSnapshot(loadedAtElapsedMs, true, enabled.booleanValue(), zhuyinEnabled.booleanValue(),
                englishQwertyEnabled.booleanValue(), globalJavaScript != null ? globalJavaScript : "", limits,
                itemsFromSlots(GboardTopRowSwipeSettings.sanitizeSlots(displays, commits, jsBox, scripts, timeoutBox, autoBox, limits.timeoutMaxMs)));
    }

    static TopRowPage currentPage(TopRowLayoutKind layoutKind) {
        if (layoutKind == null || layoutKind == TopRowLayoutKind.NONE) return TopRowPage.STOCK;
        synchronized (CURRENT_PAGE_BY_LAYOUT_KIND) {
            TopRowPage page = CURRENT_PAGE_BY_LAYOUT_KIND.get(layoutKind);
            return page != null ? page : TopRowPage.STOCK;
        }
    }

    static void setCurrentPage(TopRowLayoutKind layoutKind, TopRowPage page) {
        if (layoutKind != null && layoutKind != TopRowLayoutKind.NONE && page != null) {
            synchronized (CURRENT_PAGE_BY_LAYOUT_KIND) { CURRENT_PAGE_BY_LAYOUT_KIND.put(layoutKind, page); }
        }
    }

    static TopRowPage toggledPage(TopRowPage page) { return page == TopRowPage.STOCK ? TopRowPage.CUSTOM : TopRowPage.STOCK; }

    static TopRowLayoutKind topRowLayoutKindForSlot(int rowIndex, GboardTopRowSwipeRuntimeSupport.LegacyKeyboardKind legacyKind, String primaryLabel) {
        if (rowIndex < 0 || rowIndex >= GboardTopRowSwipeRuntimeSupport.TOP_ROW_SLOT_VIEW_NAMES.length) return TopRowLayoutKind.NONE;
        if (legacyKind == GboardTopRowSwipeRuntimeSupport.LegacyKeyboardKind.ZHUYIN) {
            return GboardTopRowSwipeRuntimeSupport.matchesZhuyinTopRowLabel(rowIndex, primaryLabel) ? TopRowLayoutKind.ZHUYIN : TopRowLayoutKind.NONE;
        }
        return GboardTopRowSwipeRuntimeSupport.ENGLISH_QWERTY_TOP_ROW_LABELS[rowIndex]
                .equals(GboardTopRowSwipeRuntimeSupport.asciiLowercase(primaryLabel)) ? TopRowLayoutKind.ENGLISH_QWERTY : TopRowLayoutKind.NONE;
    }

    static TopRowSlot topRowSlotForViewAndBehavior(View view, GboardTopRowSwipeRuntimeSupport.KeyBehavior behavior) {
        if (view == null || behavior == null || isDisallowedTopRowSurface(view)) return null;
        if (behavior.legacyKeyboardKind == GboardTopRowSwipeRuntimeSupport.LegacyKeyboardKind.ZHUYIN) {
            int rowIndex = GboardTopRowSwipeRuntimeSupport.topRowSlotIndexForView(view);
            return topRowLayoutKindForSlot(rowIndex, behavior.legacyKeyboardKind, englishQwertyDetectionLabel(behavior)) == TopRowLayoutKind.ZHUYIN
                    ? new TopRowSlot(rowIndex, TopRowLayoutKind.ZHUYIN) : null;
        }
        if (behavior.legacyKeyboardKind != GboardTopRowSwipeRuntimeSupport.LegacyKeyboardKind.ENGLISH_QWERTY) return null;
        TopRowSlot prevalidated = prevalidatedEnglishSlot(view, behavior);
        if (prevalidated != null) return prevalidated;
        try {
            ClassLoader cl = view.getClass().getClassLoader();
            int rowIndex = cl != null ? confirmedRowIndex(confirmedEnglishQwertyRow(view, GboardTopRowSwipeRuntimeSupport.reflectionHandles(cl)), view) : -1;
            return rowIndex >= 0 ? new TopRowSlot(rowIndex, TopRowLayoutKind.ENGLISH_QWERTY) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static TopRowSlot topRowSlotForEnglishQwertyLabelFallback(boolean visualFirstRowConfirmed, GboardTopRowSwipeRuntimeSupport.KeyBehavior behavior) {
        if (behavior == null || behavior.legacyKeyboardKind == GboardTopRowSwipeRuntimeSupport.LegacyKeyboardKind.ZHUYIN) return null;
        int idx = GboardTopRowSwipeRuntimeSupport.englishQwertyTopRowIndexForLabel(englishQwertyDetectionLabel(behavior));
        if (idx < 0) return null;
        return (behavior.legacyKeyboardKind == GboardTopRowSwipeRuntimeSupport.LegacyKeyboardKind.ENGLISH_QWERTY || visualFirstRowConfirmed)
                ? new TopRowSlot(idx, TopRowLayoutKind.ENGLISH_QWERTY) : null;
    }

    private static String englishQwertyDetectionLabel(GboardTopRowSwipeRuntimeSupport.KeyBehavior b) {
        if (b == null) return null;
        if (b.primaryLabel != null && !b.primaryLabel.trim().isEmpty()) return b.primaryLabel;
        return b.pressText != null && !b.pressText.trim().isEmpty() ? b.pressText : null;
    }

    static TopRowSlot topRowSlotFromVisibleCache(Object softKeyView) {
        TopRowSlot slot = topRowSlotFromVisibleState(softKeyView);
        return slot != null && currentPage(slot.layoutKind) == TopRowPage.CUSTOM ? slot : null;
    }

    private static TopRowSlot topRowSlotFromVisibleState(Object softKeyView) {
        VisibleTopRowKey visible = VISIBLE_TOP_ROW_KEYS.get(softKeyView);
        return visible == null || visible.layoutKind == null || visible.layoutKind == TopRowLayoutKind.NONE
                ? null : new TopRowSlot(visible.rowIndex, visible.layoutKind);
    }

    private static TopRowSlot recoverMarkerSlot(TopRowSlot rememberedSlot, int viewSlotIndex, boolean markerPress,
            TopRowLayoutKind inferredLayoutKind, SettingsSnapshot snapshot) {
        if (rememberedSlot != null) return rememberedSlot;
        if (!markerPress || snapshot == null || viewSlotIndex < 0 || viewSlotIndex >= GboardTopRowSwipeRuntimeSupport.TOP_ROW_SLOT_VIEW_NAMES.length) return null;
        boolean zhuyinCustom = snapshot.zhuyinEnabled && currentPage(TopRowLayoutKind.ZHUYIN) == TopRowPage.CUSTOM;
        boolean englishCustom = snapshot.englishQwertyEnabled && currentPage(TopRowLayoutKind.ENGLISH_QWERTY) == TopRowPage.CUSTOM;
        if (inferredLayoutKind != null && inferredLayoutKind != TopRowLayoutKind.NONE) {
            return (inferredLayoutKind == TopRowLayoutKind.ZHUYIN ? zhuyinCustom : englishCustom) ? new TopRowSlot(viewSlotIndex, inferredLayoutKind) : null;
        }
        return zhuyinCustom != englishCustom ? new TopRowSlot(viewSlotIndex, zhuyinCustom ? TopRowLayoutKind.ZHUYIN : TopRowLayoutKind.ENGLISH_QWERTY) : null;
    }

    private static int viewSlotIndex(View view) {
        int named = GboardTopRowSwipeRuntimeSupport.topRowSlotIndexForView(view);
        return named >= 0 ? named : visualRowIndex(view);
    }

    private static TopRowLayoutKind inferLayoutKind(View candidateView, GboardTopRowSwipeRuntimeSupport.ReflectionHandles handles) {
        if (candidateView == null || handles == null || !(candidateView.getRootView() instanceof ViewGroup rootGroup)) return TopRowLayoutKind.NONE;
        List<View> sameClassViews = new ArrayList<>();
        collectUsableSameClassViews(rootGroup, candidateView.getClass(), sameClassViews);
        TopRowLayoutKind inferred = TopRowLayoutKind.NONE;
        for (View view : sameClassViews) {
            if (view == candidateView) continue;
            try {
                GboardTopRowSwipeRuntimeSupport.KeyBehavior b = GboardTopRowSwipeRuntimeSupport.inspectKeyBehavior(
                        handles, rowGuardOriginalMetadata(handles, view, handles.softKeyMetadataField.get(view)));
                TopRowLayoutKind detected = b.legacyKeyboardKind == GboardTopRowSwipeRuntimeSupport.LegacyKeyboardKind.ZHUYIN ? TopRowLayoutKind.ZHUYIN
                        : (b.legacyKeyboardKind == GboardTopRowSwipeRuntimeSupport.LegacyKeyboardKind.ENGLISH_QWERTY ? TopRowLayoutKind.ENGLISH_QWERTY : TopRowLayoutKind.NONE);
                if (detected == TopRowLayoutKind.NONE) continue;
                if (inferred != TopRowLayoutKind.NONE && inferred != detected) return TopRowLayoutKind.NONE;
                inferred = detected;
            } catch (Throwable ignored) {}
        }
        return inferred;
    }

    private static int hydrateConfirmedEnglishQwertyRow(GboardTopRowSwipeRuntimeSupport.ReflectionHandles handles, View candidateView) throws Throwable {
        return hydrateVisibleRow(handles, candidateView, confirmedEnglishQwertyRow(candidateView, handles), TopRowLayoutKind.ENGLISH_QWERTY, false);
    }

    private static int hydrateConfirmedZhuyinRow(GboardTopRowSwipeRuntimeSupport.ReflectionHandles handles, View candidateView) throws Throwable {
        if (handles == null || !isTopRowCacheEligibleView(candidateView, null) || !(candidateView.getRootView() instanceof ViewGroup rootGroup)) return -1;
        List<View> rowViews = new ArrayList<>();
        collectSameClassVisualRow(rootGroup, candidateView, candidateView.getClass(), rowViews);
        sortViewsLeftToRight(rowViews);
        return rowViews.size() == GboardTopRowSwipeRuntimeSupport.TOP_ROW_SLOT_VIEW_NAMES.length
                ? hydrateVisibleRow(handles, candidateView, rowViews, TopRowLayoutKind.ZHUYIN, true) : -1;
    }

    private static int hydrateVisibleRow(GboardTopRowSwipeRuntimeSupport.ReflectionHandles handles, View candidateView,
            List<View> rowViews, TopRowLayoutKind layoutKind, boolean verifyZhuyinLabel) throws Throwable {
        int candidateIndex = confirmedRowIndex(rowViews, candidateView);
        if (candidateIndex < 0) return -1;
        Map<View, VisibleTopRowKey> hydrated = new HashMap<>();
        for (int rowIndex = 0; rowIndex < rowViews.size(); rowIndex++) {
            View rowView = rowViews.get(rowIndex);
            Object original = rowGuardOriginalMetadata(handles, rowView);
            if (original == null) return -1;
            if (verifyZhuyinLabel) {
                GboardTopRowSwipeRuntimeSupport.KeyBehavior b = GboardTopRowSwipeRuntimeSupport.inspectKeyBehavior(handles, original);
                if (topRowLayoutKindForSlot(rowIndex, b.legacyKeyboardKind, englishQwertyDetectionLabel(b)) != TopRowLayoutKind.ZHUYIN) return -1;
            }
            hydrated.put(rowView, new VisibleTopRowKey(original, rowIndex, layoutKind));
        }
        VISIBLE_TOP_ROW_KEYS.putAll(hydrated);
        return candidateIndex;
    }

    private static List<View> confirmedEnglishQwertyRow(View candidateView, GboardTopRowSwipeRuntimeSupport.ReflectionHandles handles) {
        if (candidateView == null || handles == null || isDisallowedTopRowSurface(candidateView)
                || !(candidateView.getRootView() instanceof ViewGroup rootGroup)) return Collections.emptyList();
        List<View> rowViews = namedEnglishRow(rootGroup, candidateView);
        if (!hasEnglishQwertyMetadataSequence(rowViews, handles)) {
            if (!isTopRowCacheEligibleView(candidateView, null)) return Collections.emptyList();
            rowViews = new ArrayList<>();
            collectSameClassVisualRow(rootGroup, candidateView, candidateView.getClass(), rowViews);
            sortViewsLeftToRight(rowViews);
            if (!hasEnglishQwertyMetadataSequence(rowViews, handles)) return Collections.emptyList();
        }
        return confirmedRowIndex(rowViews, candidateView) >= 0 ? rowViews : Collections.emptyList();
    }

    private static List<View> namedEnglishRow(ViewGroup rootGroup, View candidateView) {
        View[] slots = new View[GboardTopRowSwipeRuntimeSupport.TOP_ROW_SLOT_VIEW_NAMES.length];
        if (!collectNamedEnglishRow(rootGroup, candidateView.getClass(), slots)) return Collections.emptyList();
        List<View> rowViews = new ArrayList<>(slots.length);
        for (View slot : slots) {
            if (slot == null) return Collections.emptyList();
            rowViews.add(slot);
        }
        return confirmedRowIndex(rowViews, candidateView) >= 0 ? rowViews : Collections.emptyList();
    }

    private static boolean collectNamedEnglishRow(View current, Class<?> candidateClass, View[] slots) {
        if (current == null) return true;
        if (current.getClass() == candidateClass && current.getVisibility() == View.VISIBLE && !isDisallowedTopRowSurface(current)) {
            int slotIndex = current.getId() != View.NO_ID ? GboardTopRowSwipeRuntimeSupport.topRowSlotIndexForView(current) : -1;
            if (slotIndex >= 0) {
                if (slots[slotIndex] != null && slots[slotIndex] != current) return false;
                slots[slotIndex] = current;
            }
        }
        if (!(current instanceof ViewGroup group)) return true;
        for (int i = 0; i < group.getChildCount(); i++) if (!collectNamedEnglishRow(group.getChildAt(i), candidateClass, slots)) return false;
        return true;
    }

    private static boolean hasEnglishQwertyMetadataSequence(List<View> rowViews, GboardTopRowSwipeRuntimeSupport.ReflectionHandles handles) {
        if (rowViews == null || rowViews.size() != GboardTopRowSwipeRuntimeSupport.TOP_ROW_SLOT_VIEW_NAMES.length) return false;
        try {
            List<String> labels = new ArrayList<>(rowViews.size());
            for (View rowView : rowViews) {
                labels.add(englishQwertyDetectionLabel(GboardTopRowSwipeRuntimeSupport.inspectKeyBehavior(
                        handles, rowGuardOriginalMetadata(handles, rowView))));
            }
            return GboardTopRowSwipeRuntimeSupport.isEnglishQwertyTopRowLabels(labels);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Object rowGuardOriginalMetadata(GboardTopRowSwipeRuntimeSupport.ReflectionHandles handles, View rowView) throws Throwable {
        return rowGuardOriginalMetadata(handles, rowView, handles.softKeyMetadataField.get(rowView));
    }

    private static Object rowGuardOriginalMetadata(GboardTopRowSwipeRuntimeSupport.ReflectionHandles handles, View rowView, Object currentMeta) throws Throwable {
        Object original = resolveOriginalKeyMetadata(currentMeta);
        if (currentMeta == null || original != currentMeta || !hasQuickJsMarkerPayload(handles, null, currentMeta)) return original;
        VisibleTopRowKey remembered = VISIBLE_TOP_ROW_KEYS.get(rowView);
        return remembered != null && remembered.originalMetadata != null ? remembered.originalMetadata : original;
    }

    private static TopRowSlot prevalidatedEnglishSlot(View view, GboardTopRowSwipeRuntimeSupport.KeyBehavior behavior) {
        if (view == null || behavior == null || behavior.legacyKeyboardKind != GboardTopRowSwipeRuntimeSupport.LegacyKeyboardKind.ENGLISH_QWERTY) return null;
        Map<View, VisibleTopRowKey> visible = PREVALIDATED_ENGLISH_REFRESH.get();
        VisibleTopRowKey s = visible != null ? visible.get(view) : null;
        return s != null && s.layoutKind == TopRowLayoutKind.ENGLISH_QWERTY && s.rowIndex >= 0
                && s.rowIndex < GboardTopRowSwipeRuntimeSupport.TOP_ROW_SLOT_VIEW_NAMES.length ? new TopRowSlot(s.rowIndex, TopRowLayoutKind.ENGLISH_QWERTY) : null;
    }

    private static boolean isPrevalidatedEnglishRefreshView(View view) {
        Map<View, VisibleTopRowKey> visible = PREVALIDATED_ENGLISH_REFRESH.get();
        VisibleTopRowKey s = visible != null ? visible.get(view) : null;
        return s != null && s.layoutKind == TopRowLayoutKind.ENGLISH_QWERTY;
    }

    private static int confirmedRowIndex(List<?> row, Object candidate) {
        if (row == null || candidate == null) return -1;
        for (int i = 0; i < row.size(); i++) if (row.get(i) == candidate) return i;
        return -1;
    }

    private static int visualRowIndex(View candidateView) {
        if (!isTopRowCacheEligibleView(candidateView, null) || !(candidateView.getRootView() instanceof ViewGroup rootGroup)) return -1;
        List<View> sameRow = new ArrayList<>();
        collectSameClassVisualRow(rootGroup, candidateView, candidateView.getClass(), sameRow);
        if (sameRow.size() != GboardTopRowSwipeRuntimeSupport.TOP_ROW_SLOT_VIEW_NAMES.length) return -1;
        sortViewsLeftToRight(sameRow);
        return confirmedRowIndex(sameRow, candidateView);
    }

    private static void collectSameClassVisualRow(View current, View candidateView, Class<?> candidateClass, List<View> result) {
        if (current == null || candidateView == null || candidateClass == null) return;
        if (current.getClass() == candidateClass && isTopRowCacheEligibleView(current, candidateView.getRootView())
                && isSameVisualRow(current, candidateView)) result.add(current);
        if (current instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) collectSameClassVisualRow(group.getChildAt(i), candidateView, candidateClass, result);
        }
    }

    private static void sortViewsLeftToRight(List<View> views) {
        int[] a = new int[2], b = new int[2];
        views.sort((left, right) -> { left.getLocationOnScreen(a); right.getLocationOnScreen(b); return Integer.compare(a[0], b[0]); });
    }

    static boolean shouldRecycleConsumedSession(long now, SwipeSession session) {
        return session != null && session.consumed && session.consumedAtElapsedMs > 0L
                && now - session.consumedAtElapsedMs >= CONSUMED_SESSION_RECYCLE_WINDOW_MS;
    }

    static boolean shouldRecycleSessionForIncomingView(SwipeSession session, Object incomingSoftKeyView, Object hitSoftKeyView) {
        if (session == null) return false;
        if (!(session.anchorSoftKeyView instanceof View anchorView) || !anchorView.isAttachedToWindow()) return true;
        Object owner = incomingSoftKeyView instanceof View ? incomingSoftKeyView : hitSoftKeyView;
        return owner instanceof View cv && cv.isAttachedToWindow() && anchorView.getRootView() != cv.getRootView();
    }

    private static void maybeLogEnglishCandidateMiss(View candidateView, GboardTopRowSwipeRuntimeSupport.KeyBehavior behavior, SettingsSnapshot snapshot) {
        if (candidateView == null || behavior == null) return;
        String detectionLabel = englishQwertyDetectionLabel(behavior);
        int viewSlotIndex = GboardTopRowSwipeRuntimeSupport.topRowSlotIndexForView(candidateView);
        boolean visualFirstRow = isConfirmedVisualFirstRow(candidateView);
        if (GboardTopRowSwipeRuntimeSupport.englishQwertyTopRowIndexForLabel(detectionLabel) < 0 && viewSlotIndex < 0 && !visualFirstRow) return;
        logLimited(ENGLISH_FALLBACK_LOG_COUNT, "miss viewId=" + GboardTopRowSwipeRuntimeSupport.safeViewName(candidateView)
                + " slotIndex=" + viewSlotIndex + " visualFirstRow=" + visualFirstRow + " primaryLabel=" + behavior.primaryLabel
                + " pressText=" + behavior.pressText + " detectionLabel=" + detectionLabel + " legacyKind=" + behavior.legacyKeyboardKind
                + " englishEnabled=" + (snapshot != null && snapshot.englishQwertyEnabled));
    }

    private static void maybeLogEnglishSessionCreate(View candidateView, GboardTopRowSwipeRuntimeSupport.KeyBehavior behavior, TopRowSlot slot) {
        if (candidateView != null && behavior != null && slot != null && slot.layoutKind == TopRowLayoutKind.ENGLISH_QWERTY) {
            logLimited(ENGLISH_SESSION_LOG_COUNT, "armed viewId=" + GboardTopRowSwipeRuntimeSupport.safeViewName(candidateView)
                    + " rowIndex=" + slot.rowIndex + " primaryLabel=" + behavior.primaryLabel + " pressText=" + behavior.pressText
                    + " detectionLabel=" + englishQwertyDetectionLabel(behavior) + " legacyKind=" + behavior.legacyKeyboardKind);
        }
    }

    private static void logLimited(AtomicInteger counter, String message) {
        int current = counter.incrementAndGet();
        if (current <= 40) Log.i(TAG, message + " [count=" + current + "]");
    }

    private static String trackerId(Object tracker) {
        return tracker == null ? "<null>" : Integer.toHexString(System.identityHashCode(tracker));
    }

    static boolean isConfirmedVisualFirstRow(View candidateView) {
        if (!isUsableVisibleTopRowView(candidateView, null) || isDisallowedTopRowSurface(candidateView)
                || !(candidateView.getRootView() instanceof ViewGroup rootGroup)) return false;
        List<View> sameClass = new ArrayList<>();
        collectUsableSameClassViews(rootGroup, candidateView.getClass(), sameClass);
        if (sameClass.size() < GboardTopRowSwipeRuntimeSupport.TOP_ROW_SLOT_VIEW_NAMES.length) return false;
        int[] loc = new int[2];
        candidateView.getLocationOnScreen(loc);
        int candidateTop = loc[1], minTop = Integer.MAX_VALUE;
        for (View v : sameClass) { v.getLocationOnScreen(loc); minTop = Math.min(minTop, loc[1]); }
        return minTop != Integer.MAX_VALUE && Math.abs(candidateTop - minTop) <= Math.max(2, candidateView.getHeight() / 4);
    }

    static boolean shouldAllowTopRowCustomPatchedDispatch(SettingsSnapshot snapshot, TopRowLayoutKind layoutKind) {
        return isLayoutEnabled(snapshot, layoutKind) && currentPage(layoutKind) == TopRowPage.CUSTOM;
    }

    static void markTopRowCustomPatchedMetadata(Object keyMetadata, TopRowLayoutKind layoutKind) {
        if (keyMetadata != null && layoutKind != null && layoutKind != TopRowLayoutKind.NONE) {
            TOP_ROW_CUSTOM_PATCHED_METADATA_MARKERS.put(keyMetadata, new PatchedTopRowMetadataState(layoutKind, -1, null));
        }
    }

    static String globalJavaScript(Context context) {
        SettingsSnapshot snapshot = settingsSnapshot(context);
        return snapshot != null ? snapshot.globalJavaScript : "";
    }

    static GboardTopRowSwipeSettings.JavaScriptRuntimeLimits javaScriptRuntimeLimits(Context context) {
        SettingsSnapshot snapshot = settingsSnapshot(context);
        return snapshot != null ? snapshot.javaScriptRuntimeLimits : GboardTopRowSwipeSettings.defaultJavaScriptRuntimeLimits();
    }

    static boolean shouldConsumeDisabledTopRowCustomDispatch(Context context, Object keyMetadata) {
        if (!isTopRowCustomPatchedMetadata(keyMetadata)) return false;
        if (context == null) { clearSettingsSnapshotCache(); resetRuntimeStateForUnavailable(); return true; }
        SettingsSnapshot snapshot = loadSettingsSnapshot(context, SystemClock.elapsedRealtime());
        synchronized (SETTINGS_LOCK) { cachedSettingsSnapshot = snapshot; }
        applySettingsSnapshotRuntimeState(snapshot);
        return shouldConsumeDisabledTopRowCustomDispatch(snapshot, keyMetadata);
    }

    static boolean shouldConsumeDisabledTopRowCustomDispatch(SettingsSnapshot snapshot, Object keyMetadata) {
        if (!isTopRowCustomPatchedMetadata(keyMetadata)) return false;
        PatchedTopRowMetadataState state = TOP_ROW_CUSTOM_PATCHED_METADATA_MARKERS.get(keyMetadata);
        TopRowLayoutKind layoutKind = state != null ? state.layoutKind : TopRowLayoutKind.NONE;
        if (shouldAllowTopRowCustomPatchedDispatch(snapshot, layoutKind)) return false;
        resetRuntimeStateForLayout(layoutKind);
        return true;
    }

    public static Object resolveOriginalKeyMetadataForPatchInterop(Object keyMetadata) {
        Object original = ORIGINAL_KEY_METADATA_BY_PATCHED.get(keyMetadata);
        return original != null ? original : keyMetadata;
    }

    public static void inheritPatchedMetadataForPatchInterop(Object source, Object target) {
        if (source == null || target == null || source == target) return;
        Object orig = ORIGINAL_KEY_METADATA_BY_PATCHED.get(source);
        if (orig != null) ORIGINAL_KEY_METADATA_BY_PATCHED.put(target, orig);
        PatchedTopRowMetadataState state = TOP_ROW_CUSTOM_PATCHED_METADATA_MARKERS.get(source);
        if (state != null) TOP_ROW_CUSTOM_PATCHED_METADATA_MARKERS.put(target, state);
    }

    private static Object resolveOriginalKeyMetadata(Object keyMetadata) { return resolveOriginalKeyMetadataForPatchInterop(keyMetadata); }
    private static boolean isTopRowCustomPatchedMetadata(Object keyMetadata) { return TOP_ROW_CUSTOM_PATCHED_METADATA_MARKERS.containsKey(keyMetadata); }

    static QuickJsSlotConfig quickJsSlotConfig(Object keyMetadata) {
        PatchedTopRowMetadataState s = TOP_ROW_CUSTOM_PATCHED_METADATA_MARKERS.get(keyMetadata);
        return s != null && s.isJavaScript ? new QuickJsSlotConfig(s.layoutKind, s.rowIndex, s.quickJsScriptSource, s.quickJsTimeoutMs, s.quickJsAutoUseAllInput) : null;
    }

    static QuickJsSlotConfig quickJsSlotConfigFromSession(SettingsSnapshot snapshot, Object tracker) {
        return quickJsSlotConfigFromSession(snapshot, SESSIONS.get(tracker));
    }

    private static QuickJsSlotConfig quickJsSlotConfigFromSession(GboardTopRowSwipeRuntimeSupport.ReflectionHandles handles, Object tracker, Object gestureDispatcher) throws Throwable {
        SwipeSession session = SESSIONS.get(tracker);
        if (session == null) return null;
        if (session.anchorSoftKeyView != null && handles != null) {
            try {
                QuickJsSlotConfig cfg = quickJsSlotConfig(handles.softKeyMetadataField.get(session.anchorSoftKeyView));
                if (cfg != null) return cfg;
            } catch (Throwable ignored) {}
        }
        Context context = session.anchorSoftKeyView instanceof View view ? view.getContext() : null;
        if (context == null && handles != null) context = handles.extractGestureDispatcherContext(gestureDispatcher);
        return quickJsSlotConfigFromSession(settingsSnapshot(context), session);
    }

    private static QuickJsSlotConfig quickJsSlotConfigFromSession(SettingsSnapshot snapshot, SwipeSession session) {
        if (snapshot == null || session == null || session.rowIndex < 0 || session.layoutKind == null || session.layoutKind == TopRowLayoutKind.NONE
                || currentPage(session.layoutKind) != TopRowPage.CUSTOM || !isLayoutEnabled(snapshot, session.layoutKind)) return null;
        TopRowItem item = customTopRowItem(snapshot, session.rowIndex);
        return item != null && item.isJavaScript ? new QuickJsSlotConfig(session.layoutKind, session.rowIndex, item.scriptText, item.timeoutMs, item.autoUseAllInput) : null;
    }

    private static boolean hasQuickJsMarkerPayload(GboardTopRowSwipeRuntimeSupport.ReflectionHandles handles, Object actionData, Object keyMetadata) throws Throwable {
        if (QUICK_JS_PAYLOAD_PREFIX.equals(handles.extractActionDataPayload(actionData))) return true;
        return QUICK_JS_PAYLOAD_PREFIX.equals(handles.extractSinglePayloadToken(handles.findExactAction(keyMetadata, handles.pressActionType)));
    }

    private static boolean isLayoutEnabled(SettingsSnapshot snapshot, TopRowLayoutKind layoutKind) {
        if (snapshot == null || !snapshot.enabled || layoutKind == null) return false;
        return layoutKind == TopRowLayoutKind.ZHUYIN ? snapshot.zhuyinEnabled
                : (layoutKind == TopRowLayoutKind.ENGLISH_QWERTY && snapshot.englishQwertyEnabled);
    }

    private static TopRowSlot topRowSlotForCustomPage(SettingsSnapshot snapshot, View view, GboardTopRowSwipeRuntimeSupport.KeyBehavior behavior) {
        if (snapshot == null || !snapshot.enabled) return null;
        TopRowSlot slot = topRowSlotForViewAndBehavior(view, behavior);
        return slot != null && isLayoutEnabled(snapshot, slot.layoutKind) && currentPage(slot.layoutKind) == TopRowPage.CUSTOM ? slot : null;
    }

    private static TopRowItem customTopRowItem(SettingsSnapshot snapshot, int rowIndex) {
        if (snapshot != null && rowIndex >= 0 && rowIndex < snapshot.items.length && snapshot.items[rowIndex] != null) return snapshot.items[rowIndex];
        TopRowItem[] defaults = defaultTopRowItems();
        return rowIndex >= 0 && rowIndex < defaults.length ? defaults[rowIndex] : defaults[0];
    }

    private static Boolean readOptionalBool(Bundle b, String key) {
        return b.containsKey(key) ? Boolean.valueOf(b.getBoolean(key, false)) : null;
    }

    private static SettingsSnapshot loadSettingsSnapshot(Context context, long now) {
        if (context == null) return unavailableSettingsSnapshot(now);
        try {
            if (GboardPatchesFeatureAvailability.hasFeature(context, GboardPatchesFeatureAvailability.FEATURE_TOP_ROW_SWIPE)) {
                GboardTopRowSwipeSettings.RuntimeSettings local = GboardTopRowSwipeSettings.readStrictRuntimeSettings(context);
                if (local != null && local.available) {
                    return new SettingsSnapshot(now, true, local.enabled && local.swipeGestureEnabled, local.zhuyinEnabled,
                            local.englishQwertyEnabled, local.globalJavaScript, local.javaScriptRuntimeLimits, itemsFromSlots(local.slots));
                }
            }
        } catch (Throwable ignored) {}
        try {
            Bundle result = context.getContentResolver().call(
                    Uri.parse("content://" + context.getPackageName() + GboardPatchesSettingsProvider.AUTHORITY_SUFFIX),
                    GboardTopRowSwipeSettings.METHOD_GET_TOP_ROW_SWIPE_SETTINGS, null, null);
            if (result == null) return unavailableSettingsSnapshot(now);
            Boolean enabled = readOptionalBool(result, GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_ENABLED);
            if (enabled != null && result.containsKey(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_GESTURE_ENABLED)) {
                enabled = Boolean.valueOf(enabled.booleanValue() && result.getBoolean(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_GESTURE_ENABLED, false));
            }
            return settingsSnapshotFromProviderValues(enabled,
                    readOptionalBool(result, GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_ZHUYIN_ENABLED),
                    readOptionalBool(result, GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_ENGLISH_QWERTY_ENABLED),
                    result.getStringArrayList(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_DISPLAY_TEXTS),
                    result.getStringArrayList(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_COMMIT_TEXTS),
                    result.getBooleanArray(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_IS_JAVA_SCRIPT),
                    result.getStringArrayList(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_SCRIPT_TEXTS),
                    result.getIntArray(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_TIMEOUTS_MS),
                    result.getBooleanArray(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_AUTO_USE_ALL_INPUT),
                    result.getString(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_GLOBAL_JAVA_SCRIPT),
                    result.getInt(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_JS_RESPONSE_BODY_LIMIT_BYTES, GboardTopRowSwipeSettings.DEFAULT_RESPONSE_BODY_LIMIT_BYTES),
                    result.getInt(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_JS_TIMEOUT_MAX_MS, GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MAX_MS),
                    result.getInt(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_JS_MEMORY_LIMIT_BYTES, GboardTopRowSwipeSettings.DEFAULT_MEMORY_LIMIT_BYTES),
                    result.getInt(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_JS_MAX_STACK_BYTES, GboardTopRowSwipeSettings.DEFAULT_MAX_STACK_BYTES), now);
        } catch (Throwable ignored) {
            return unavailableSettingsSnapshot(now);
        }
    }

    private static SettingsSnapshot unavailableSettingsSnapshot(long loadedAtElapsedMs) {
        return new SettingsSnapshot(loadedAtElapsedMs, false, false, false, false, "",
                GboardTopRowSwipeSettings.defaultJavaScriptRuntimeLimits(), defaultTopRowItems());
    }

    private static TopRowItem[] defaultTopRowItems() {
        TopRowItem[] items = new TopRowItem[GboardTopRowSwipeSettings.SLOT_COUNT];
        List<GboardTopRowSwipeSettings.SlotText> defaults = GboardTopRowSwipeSettings.defaultSlots();
        for (int i = 0; i < items.length; i++) items[i] = new TopRowItem(defaults.get(i).displayText, defaults.get(i).commitText);
        return items;
    }

    private static TopRowItem[] itemsFromSlots(List<GboardTopRowSwipeSettings.SlotText> slots) {
        TopRowItem[] items = defaultTopRowItems();
        if (slots == null) return items;
        for (int i = 0; i < Math.min(items.length, slots.size()); i++) {
            GboardTopRowSwipeSettings.SlotText s = slots.get(i);
            if (s != null) items[i] = new TopRowItem(s.displayText, s.commitText, s.isJavaScript, s.scriptText, s.timeoutMs, s.autoUseAllInput);
        }
        return items;
    }

    private static boolean hasValidStrings(List<String> values, boolean requireNonBlank) {
        for (String v : values) if (v == null || (requireNonBlank && v.trim().isEmpty())) return false;
        return true;
    }

    private static void applySettingsSnapshotRuntimeState(SettingsSnapshot loaded) {
        if (loaded == null) return;
        if (!loaded.available || !loaded.enabled) { resetRuntimeStateForUnavailable(); return; }
        if (!loaded.zhuyinEnabled) resetRuntimeStateForLayout(TopRowLayoutKind.ZHUYIN);
        if (!loaded.englishQwertyEnabled) resetRuntimeStateForLayout(TopRowLayoutKind.ENGLISH_QWERTY);
    }

    private static void resetRuntimeStateForUnavailable() {
        synchronized (CURRENT_PAGE_BY_LAYOUT_KIND) { CURRENT_PAGE_BY_LAYOUT_KIND.clear(); }
        VISIBLE_TOP_ROW_KEYS.clear();
    }

    private static boolean resetRuntimeStateForLayout(TopRowLayoutKind layoutKind) {
        if (layoutKind == null || layoutKind == TopRowLayoutKind.NONE) return false;
        boolean changed;
        synchronized (CURRENT_PAGE_BY_LAYOUT_KIND) { changed = CURRENT_PAGE_BY_LAYOUT_KIND.remove(layoutKind) != null; }
        synchronized (VISIBLE_TOP_ROW_KEYS) {
            Iterator<Map.Entry<Object, VisibleTopRowKey>> it = VISIBLE_TOP_ROW_KEYS.entrySet().iterator();
            while (it.hasNext()) {
                VisibleTopRowKey v = it.next().getValue();
                if (v == null || v.layoutKind == layoutKind) { it.remove(); changed = true; }
            }
        }
        return changed;
    }

    private static void applyPendingPageIfNeeded(SwipeSession session) {
        if (session == null || session.pendingPage == null) return;
        try {
            View anchorView = session.anchorSoftKeyView instanceof View view ? view : null;
            Context context = anchorView != null ? anchorView.getContext() : null;
            if (!isLayoutEnabled(settingsSnapshot(context), session.layoutKind)) { resetRuntimeStateForLayout(session.layoutKind); return; }
            ClassLoader cl = session.anchorSoftKeyView != null ? session.anchorSoftKeyView.getClass().getClassLoader() : null;
            if (cl == null) return;
            GboardTopRowSwipeRuntimeSupport.ReflectionHandles handles = GboardTopRowSwipeRuntimeSupport.reflectionHandles(cl);
            AtomicInteger visibleCount = new AtomicInteger(0);
            boolean applied = applyTopRowPageTransition(anchorView, session.layoutKind, currentPage(session.layoutKind),
                    session.pendingPage, session.swipeDirectionSign, GboardTopRowSwipeRuntime::captureTopRowSnapshot,
                    page -> setCurrentPage(session.layoutKind, page), visible -> {
                        visibleCount.set(visible.size());
                        try { refreshVisibleTopRowKeyMetadata(handles, visible); }
                        catch (Throwable t) { throw new IllegalStateException("Top Row metadata rebind failed", t); }
                    });
            if (applied) {
                logLimited(SESSION_APPLY_LOG_COUNT, "apply layout=" + session.layoutKind + " page=" + session.pendingPage + " visibleKeys=" + visibleCount.get());
            }
        } catch (Throwable ignored) {}
    }

    static boolean applyTopRowPageTransition(View anchorView, TopRowLayoutKind layoutKind, TopRowPage previousPage, TopRowPage pendingPage,
            int swipeDirectionSign, Function<Map<View, VisibleTopRowKey>, RowSnapshot> snapshotter,
            Consumer<TopRowPage> pageSetter, Consumer<Map<View, VisibleTopRowKey>> rebinder) {
        Map<View, VisibleTopRowKey> visible = Collections.emptyMap();
        RowSnapshot before = null, after = null;
        boolean started = false;
        try {
            cleanupOwnedTopRowTransition(anchorView);
            visible = copyVisibleTopRowKeys(layoutKind, anchorView);
            before = snapshotter.apply(visible);
            started = true;
            pageSetter.accept(pendingPage);
            rebinder.accept(visible);
            after = snapshotter.apply(visible);
            maybeAnimateTopRowTransition(visible, before, after, swipeDirectionSign);
            return true;
        } catch (Throwable ignored) {
            cleanupOwnedTopRowTransition(anchorView);
            if (before != null) recycleBitmap(before.bitmap);
            if (after != null) recycleBitmap(after.bitmap);
            setTopRowAlpha(visible, 1f);
            if (started) {
                try { pageSetter.accept(previousPage); } catch (Throwable ignored2) {}
                try { rebinder.accept(visible); } catch (Throwable ignored2) {}
            }
            cleanupOwnedTopRowTransition(anchorView);
            setTopRowAlpha(visible, 1f);
            return false;
        }
    }

    private static void cleanupOwnedTopRowTransition(View anchorView) {
        if (anchorView != null && anchorView.getRootView() instanceof ViewGroup host) removeExistingOverlay(host);
    }

    private static void refreshVisibleTopRowKeyMetadata(GboardTopRowSwipeRuntimeSupport.ReflectionHandles handles,
            Map<View, VisibleTopRowKey> visibleTopRowKeys) throws Throwable {
        clearSettingsSnapshotCache();
        boolean english = containsLayout(visibleTopRowKeys, TopRowLayoutKind.ENGLISH_QWERTY);
        if (english) PREVALIDATED_ENGLISH_REFRESH.set(visibleTopRowKeys);
        try {
            for (Map.Entry<View, VisibleTopRowKey> entry : visibleTopRowKeys.entrySet()) {
                View softKeyView = entry.getKey();
                VisibleTopRowKey visible = entry.getValue();
                if (softKeyView == null || visible == null || visible.originalMetadata == null) continue;
                Object rebuilt = patchIncomingSoftKeyMetadata(softKeyView, visible.originalMetadata);
                if (rebuilt != null) { handles.rebindSoftKeyView(softKeyView, rebuilt); softKeyView.invalidate(); softKeyView.requestLayout(); }
            }
        } finally {
            if (english) PREVALIDATED_ENGLISH_REFRESH.remove();
        }
    }

    private static boolean containsLayout(Map<View, VisibleTopRowKey> map, TopRowLayoutKind layoutKind) {
        if (map != null) for (VisibleTopRowKey state : map.values()) if (state != null && state.layoutKind == layoutKind) return true;
        return false;
    }

    static Map<View, VisibleTopRowKey> copyVisibleTopRowKeys(TopRowLayoutKind layoutKind) { return copyVisibleTopRowKeys(layoutKind, null); }

    private static Map<View, VisibleTopRowKey> copyVisibleTopRowKeys(TopRowLayoutKind layoutKind, View anchorView) {
        Map<View, VisibleTopRowKey> visibleMap = new HashMap<>();
        View anchorRoot = anchorView != null && anchorView.isAttachedToWindow() ? anchorView.getRootView() : null;
        synchronized (VISIBLE_TOP_ROW_KEYS) {
            Iterator<Map.Entry<Object, VisibleTopRowKey>> it = VISIBLE_TOP_ROW_KEYS.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<Object, VisibleTopRowKey> entry = it.next();
                VisibleTopRowKey visible = entry.getValue();
                if (visible == null || !(entry.getKey() instanceof View view) || !isTopRowCacheEligibleView(view, anchorRoot)
                        || !isSameVisualRow(view, anchorView)) {
                    it.remove();
                } else if (visible.layoutKind == layoutKind) {
                    visibleMap.put(view, visible);
                }
            }
        }
        return visibleMap;
    }

    private static boolean isTopRowCacheEligibleView(View view, View anchorRoot) {
        return isUsableVisibleTopRowView(view, anchorRoot) && view.getVisibility() == View.VISIBLE && view.getAlpha() > 0f && !isDisallowedTopRowSurface(view);
    }

    private static boolean isUsableVisibleTopRowView(View view, View anchorRoot) {
        return view != null && view.isAttachedToWindow() && view.getWidth() > 0 && view.getHeight() > 0
                && (anchorRoot == null || view.getRootView() == anchorRoot);
    }

    private static boolean isSameVisualRow(View view, View anchorView) {
        if (view == null || anchorView == null) return true;
        int[] vl = new int[2], al = new int[2];
        view.getLocationOnScreen(vl);
        anchorView.getLocationOnScreen(al);
        return Math.abs(vl[1] - al[1]) <= Math.max(2, Math.max(view.getHeight(), anchorView.getHeight()) / 4);
    }

    static boolean isDisallowedTopRowSurface(View view) {
        if (view == null) return true;
        for (View cur = view; cur != null; cur = cur.getParent() instanceof View p ? p : null) {
            String cls = cur.getClass().getName();
            if (ACCESS_POINTS_BAR_ITEM_SOFT_KEY_VIEW.equals(cls) || ACCESS_POINTS_BAR_VIEW.equals(cls)
                    || PROACTIVE_SUGGESTIONS_HOLDER_VIEW.equals(cls) || cls.endsWith(CANDIDATES_HOLDER_SUFFIX)) return true;
            String viewName = GboardTopRowSwipeRuntimeSupport.safeViewName(cur);
            if (viewName != null && (FIXED_CANDIDATES_ID.equals(viewName) || PROACTIVE_SUGGESTIONS_ID.equals(viewName)
                    || viewName.startsWith(HEADER_ID_PREFIX))) return true;
            if (cur.getTag() instanceof String s && s.contains(KEYBOARD_HEADER_TAG)) return true;
        }
        return false;
    }

    private static void collectUsableSameClassViews(View view, Class<?> viewClass, List<View> result) {
        if (view == null || viewClass == null || result == null) return;
        if (view.getClass() == viewClass && view.getVisibility() == View.VISIBLE && isUsableVisibleTopRowView(view, null)) result.add(view);
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) collectUsableSameClassViews(group.getChildAt(i), viewClass, result);
        }
    }

    private static float dpToPx(View view, float dp) {
        return view == null ? dp : TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, view.getResources().getDisplayMetrics());
    }

    private static RowSnapshot captureTopRowSnapshot(Map<View, VisibleTopRowKey> visibleTopRowKeys) {
        List<View> views = new ArrayList<>(visibleTopRowKeys.keySet());
        if (views.isEmpty()) return null;
        sortViewsLeftToRight(views);
        View rootView = views.get(0) != null ? views.get(0).getRootView() : null;
        ViewGroup host = rootView instanceof ViewGroup g ? g : null;
        if (host == null) return null;
        int[] hostLoc = new int[2], viewLoc = new int[2];
        host.getLocationOnScreen(hostLoc);
        Rect bounds = null;
        for (View v : views) {
            v.getLocationOnScreen(viewLoc);
            Rect r = new Rect(viewLoc[0] - hostLoc[0], viewLoc[1] - hostLoc[1],
                    viewLoc[0] - hostLoc[0] + v.getWidth(), viewLoc[1] - hostLoc[1] + v.getHeight());
            if (bounds == null) bounds = r; else bounds.union(r);
        }
        if (bounds == null || bounds.width() <= 0 || bounds.height() <= 0) return null;
        Bitmap bitmap = Bitmap.createBitmap(bounds.width(), bounds.height(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        for (View v : views) {
            v.getLocationOnScreen(viewLoc);
            canvas.save();
            canvas.translate(viewLoc[0] - hostLoc[0] - bounds.left, viewLoc[1] - hostLoc[1] - bounds.top);
            v.draw(canvas);
            canvas.restore();
        }
        return new RowSnapshot(host, bounds, bitmap);
    }

    private static void maybeAnimateTopRowTransition(Map<View, VisibleTopRowKey> visibleTopRowKeys,
            RowSnapshot before, RowSnapshot after, int swipeDirectionSign) {
        if (before == null || after == null || before.host == null || before.bounds == null || after.bounds == null
                || before.bitmap == null || after.bitmap == null) {
            if (before != null) recycleBitmap(before.bitmap);
            if (after != null) recycleBitmap(after.bitmap);
            return;
        }
        ViewGroup host = before.host;
        removeExistingOverlay(host);
        FrameLayout overlay = new FrameLayout(host.getContext());
        overlay.setTag(ROW_TRANSITION_OVERLAY_TAG);
        overlay.setLayoutParams(new ViewGroup.LayoutParams(before.bounds.width(), before.bounds.height()));
        overlay.setX(before.bounds.left);
        overlay.setY(before.bounds.top);
        overlay.setClipChildren(true);
        overlay.setClipToPadding(true);

        ImageView oldImage = transitionImage(host, before.bitmap), newImage = transitionImage(host, after.bitmap);
        float offset = before.bounds.width(), dir = swipeDirectionSign >= 0 ? 1f : -1f;
        newImage.setTranslationX(-offset * dir);
        overlay.addView(oldImage);
        overlay.addView(newImage);

        AtomicBoolean cleaned = new AtomicBoolean(false);
        List<WeakReference<View>> viewRefs = new ArrayList<>(visibleTopRowKeys.size());
        for (View view : visibleTopRowKeys.keySet()) if (view != null) viewRefs.add(new WeakReference<>(view));
        Runnable cleanup = () -> cleanupTopRowTransition(viewRefs, new WeakReference<>(host), new WeakReference<>(overlay),
                new WeakReference<>(oldImage), new WeakReference<>(newImage), before.bitmap, after.bitmap, cleaned);
        ROW_TRANSITION_OVERLAY_CLEANUPS.put(overlay, cleanup);
        try {
            host.addView(overlay);
            setTopRowAlpha(visibleTopRowKeys, 0f);
            oldImage.animate().translationX(offset * dir).setDuration(ROW_TRANSITION_DURATION_MS).start();
            newImage.animate().translationX(0f).setDuration(ROW_TRANSITION_DURATION_MS)
                    .setListener(new AnimatorListenerAdapter() {
                        @Override public void onAnimationCancel(Animator a) { cleanup.run(); }
                        @Override public void onAnimationEnd(Animator a) { cleanup.run(); }
                    }).start();
        } catch (Throwable ignored) {
            cleanup.run();
        }
    }

    private static ImageView transitionImage(ViewGroup host, Bitmap bitmap) {
        ImageView image = new ImageView(host.getContext());
        image.setImageBitmap(bitmap);
        image.setScaleType(ImageView.ScaleType.FIT_XY);
        image.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return image;
    }

    static void cleanupTopRowTransition(List<WeakReference<View>> topRowViewRefs, WeakReference<ViewGroup> hostRef,
            WeakReference<View> overlayRef, WeakReference<ImageView> oldImageRef, WeakReference<ImageView> newImageRef,
            Bitmap beforeBitmap, Bitmap afterBitmap, AtomicBoolean cleaned) {
        if (!cleaned.compareAndSet(false, true)) return;
        if (topRowViewRefs != null) {
            for (WeakReference<View> ref : topRowViewRefs) { View v = ref != null ? ref.get() : null; if (v != null) v.setAlpha(1f); }
        }
        detachTransitionImage(oldImageRef != null ? oldImageRef.get() : null);
        detachTransitionImage(newImageRef != null ? newImageRef.get() : null);
        ViewGroup host = hostRef != null ? hostRef.get() : null;
        removeOverlay(host, overlayRef != null ? overlayRef.get() : null);
        Runnable recycle = () -> { recycleBitmap(beforeBitmap); recycleBitmap(afterBitmap); };
        if (host == null || !host.post(recycle)) recycle.run();
    }

    private static void detachTransitionImage(ImageView image) {
        if (image == null) return;
        try { image.animate().setListener(null); image.animate().cancel(); } catch (Throwable ignored) {}
        try { image.setImageDrawable(null); } catch (Throwable ignored) {}
    }

    private static void setTopRowAlpha(Map<View, VisibleTopRowKey> visibleTopRowKeys, float alpha) {
        for (View view : visibleTopRowKeys.keySet()) if (view != null) view.setAlpha(alpha);
    }

    private static void removeExistingOverlay(ViewGroup host) {
        View existing = host != null ? host.findViewWithTag(ROW_TRANSITION_OVERLAY_TAG) : null;
        if (existing == null) return;
        Runnable cleanup = ROW_TRANSITION_OVERLAY_CLEANUPS.remove(existing);
        if (cleanup != null) cleanup.run(); else removeOverlay(host, existing);
    }

    private static void removeOverlay(ViewGroup host, View overlay) {
        ROW_TRANSITION_OVERLAY_CLEANUPS.remove(overlay);
        ViewGroup parent = overlay != null && overlay.getParent() instanceof ViewGroup g ? g : host;
        if (parent != null && overlay != null) parent.removeView(overlay);
    }

    private static void recycleBitmap(Bitmap bitmap) {
        try { if (bitmap != null && !bitmap.isRecycled()) bitmap.recycle(); } catch (Throwable ignored) {}
    }

    private static final class WeakIdentityMap<V> extends AbstractMap<Object, V> {
        private final ReferenceQueue<Object> referenceQueue = new ReferenceQueue<>();
        private final Map<IdentityWeakReference, V> values = new HashMap<>();

        @Override public synchronized V get(Object key) { removeCollectedKeys(); return key != null ? values.get(new IdentityWeakReference(key)) : null; }
        @Override public synchronized boolean containsKey(Object key) { removeCollectedKeys(); return key != null && values.containsKey(new IdentityWeakReference(key)); }
        @Override public synchronized V put(Object key, V value) { removeCollectedKeys(); return key != null ? values.put(new IdentityWeakReference(key, referenceQueue), value) : null; }
        @Override public synchronized V remove(Object key) { removeCollectedKeys(); return key != null ? values.remove(new IdentityWeakReference(key)) : null; }
        @Override public synchronized void clear() { values.clear(); while (referenceQueue.poll() != null) {} }
        @Override public synchronized int size() { removeCollectedKeys(); return values.size(); }

        @Override public synchronized Set<Entry<Object, V>> entrySet() {
            removeCollectedKeys();
            Set<Entry<Object, V>> entries = new HashSet<>();
            for (Map.Entry<IdentityWeakReference, V> e : values.entrySet()) {
                Object k = e.getKey().get();
                if (k != null) entries.add(new SimpleImmutableEntry<>(k, e.getValue()));
            }
            return Collections.unmodifiableSet(entries);
        }

        private void removeCollectedKeys() {
            Reference<?> ref;
            while ((ref = referenceQueue.poll()) != null) values.remove(ref);
        }
    }

    private static final class IdentityWeakReference extends WeakReference<Object> {
        private final int identityHashCode;
        IdentityWeakReference(Object referent) { super(referent); this.identityHashCode = System.identityHashCode(referent); }
        IdentityWeakReference(Object referent, ReferenceQueue<Object> queue) { super(referent, queue); this.identityHashCode = System.identityHashCode(referent); }
        @Override public int hashCode() { return identityHashCode; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof IdentityWeakReference ref)) return false;
            Object referent = get();
            return referent != null && referent == ref.get();
        }
    }
}
