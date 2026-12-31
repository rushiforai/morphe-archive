package dev.jason.gboardpatches.extension.spacebargesture;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.inputmethod.EditorInfo;
import android.view.ViewGroup;
import android.view.inputmethod.InputConnection;
import android.widget.EditText;

import java.lang.ref.WeakReference;

import dev.jason.gboardpatches.extension.cursormagnifier.GboardCursorMagnifierPopup;
import dev.jason.gboardpatches.extension.shiftcase.GboardShiftCaseRuntime;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Standalone runtime touch coordinator for Samsung-like spacebar gestures, invoked directly from
 * {@code KeyboardViewHolder.dispatchTouchEvent} via the selected-only touch composer for
 * non-header keyboard holders.
 */
public final class GboardSpacebarGestureRuntime {
    private static final String HEADER_ID_NAME = "keyboard_header_view_holder";
    private static final float EDGE_ENTER_DP = 34f;
    private static final float EDGE_EXIT_DP = 46f;
    private static final long EDGE_INITIAL_DELAY_MS = 190L;
    private static final long EDGE_REPEAT_START_INTERVAL_MS = 75L;
    private static final long EDGE_REPEAT_MIN_INTERVAL_MS = 42L;
    private static final long EDGE_FAST_BURST_HOLD_MS = 700L;
    private static final Map<View, HolderSession> SESSIONS = new WeakHashMap<>();
    private static final GboardSpacebarSwipeDirectionResolver SWIPE_DIRECTION_RESOLVER =
            new GboardSpacebarSwipeDirectionResolver();
    private static final ThreadLocal<Boolean> CANCELLING = ThreadLocal.withInitial(() -> false);
    private static WeakReference<HolderSession> activeSessionRef;
    private static volatile int headerId;
    private static volatile Handler mainHandler;

    private GboardSpacebarGestureRuntime() {
    }

    public static boolean isCancelling() {
        return Boolean.TRUE.equals(CANCELLING.get());
    }

    public static boolean onHolderTouch(View holder, MotionEvent event) {
        if (holder == null || event == null || isCancelling() || isHeaderHolder(holder)) {
            return false;
        }
        try {
            if (GboardShiftCaseRuntime.onHolderTouch(holder, event)) {
                return true;
            }
            return onHolderTouchInternal(holder, event);
        } catch (Throwable ignored) {
            HolderSession session = SESSIONS.get(holder);
            if (session != null) {
                resetSession(session);
            }
            return false;
        }
    }

    private static boolean onHolderTouchInternal(View holder, MotionEvent event) {
        int action = event.getActionMasked();
        HolderSession session = SESSIONS.get(holder);

        if (action == MotionEvent.ACTION_DOWN) {
            // Cancel any leftover timer/state from a prior or recreated KeyboardViewHolder.
            resetStaleActiveSession(session);
            if (session != null) {
                resetSession(session);
            }
            float rawX = getRawX(event, 0);
            float rawY = getRawY(event, 0);
            if (!holder.isAttachedToWindow()
                    || !holder.isShown()
                    || !GboardSpacebarKeyHitTester.isSpaceKeyAt(holder, rawX, rawY)) {
                return false;
            }
            if (session == null) {
                session = new HolderSession();
                SESSIONS.put(holder, session);
            }
            session.lastDownTime = event.getDownTime();
            session.lastLocalX = event.getX();
            session.lastLocalY = event.getY();
            InputMethodService downService = resolveInputMethodService(holder);
            session.captureActiveEditor(
                    downService == null ? null : downService.getCurrentInputEditorInfo());
            session.state.beginSpaceTracking(
                    event.getPointerId(0),
                    rawX,
                    rawY,
                    event.getEventTime());
            activeSessionRef = new WeakReference<>(session);
            scheduleLongPress(holder, session);
            // Pass ACTION_DOWN through untouched so short taps insert a normal single space.
            return false;
        }

        if (session == null || session.state.getState() == GboardSpacebarGestureState.State.IDLE) {
            return false;
        }

        if (action == MotionEvent.ACTION_POINTER_DOWN) {
            cancelPendingLongPress(session);
            cancelEdgeAutoRepeat(session);
            session.clearActiveEditor();
            return session.state.onPointerDown();
        }

        if (action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_UP) {
            cancelPendingLongPress(session);
            cancelEdgeAutoRepeat(session);
            GboardSpacebarCursorOverlay.hide();
            GboardCursorMagnifierPopup.hide();
            session.clearActiveEditor();
            clearActiveSessionIfSame(session);
            return session.state.onUpOrCancel();
        }

        if (action != MotionEvent.ACTION_MOVE) {
            return session.state.isConsumingStream();
        }

        if (session.state.getState() == GboardSpacebarGestureState.State.CONSUMED_DRAIN) {
            return true;
        }

        if (!holder.isAttachedToWindow()
                || !holder.isShown()
                || event.getPointerCount() != 1
                || event.getDownTime() != session.lastDownTime) {
            return abortOrReset(session);
        }

        int pointerIndex = event.findPointerIndex(session.state.getActivePointerId());
        if (pointerIndex < 0) {
            return abortOrReset(session);
        }

        session.lastLocalX = event.getX(pointerIndex);
        session.lastLocalY = event.getY(pointerIndex);

        InputMethodService activeService = resolveInputMethodService(holder);
        // EditorInfo changes only invalidate cursor control (which writes to InputConnection).
        // Never abort SPACE_TRACKING language swipes on transient EditorInfo refreshes across apps.
        if (session.state.getState() == GboardSpacebarGestureState.State.CURSOR_MODE) {
            EditText internalEditor = findVisibleInternalImeEditor(holder);
            if (internalEditor == null) {
                EditorInfo currentEditor =
                        activeService == null ? null : activeService.getCurrentInputEditorInfo();
                InputConnection connection =
                        activeService == null ? null : activeService.getCurrentInputConnection();
                if (hasEditorChanged(session, currentEditor) || connection == null) {
                    return abortOrReset(session);
                }
            }
        }

        float density = holder.getResources().getDisplayMetrics().density;
        float touchSlop = ViewConfiguration.get(holder.getContext()).getScaledTouchSlop();
        boolean languageSwipeEnabled =
                GboardSpacebarGestureSettings.isSpacebarLanguageSwipeEnabled(holder.getContext());
        GboardSpacebarGestureState.MoveResult result = session.state.onMove(
                event.getPointerId(pointerIndex),
                getRawX(event, pointerIndex),
                getRawY(event, pointerIndex),
                density,
                touchSlop,
                event.getEventTime(),
                languageSwipeEnabled);

        if (session.state.getState() != GboardSpacebarGestureState.State.SPACE_TRACKING) {
            cancelPendingLongPress(session);
        }

        if (result.sendCancel) {
            dispatchSyntheticCancel(holder, event);
        }

        if (result.languageDirection != GboardSpacebarGestureState.LanguageDirection.NONE) {
            InputMethodService service =
                    activeService != null ? activeService : resolveInputMethodService(holder);
            String swipeMode = GboardSpacebarGestureSettings.getSpacebarLanguageSwipeMode(
                    holder.getContext());
            int step = SWIPE_DIRECTION_RESOLVER.resolveStep(
                    swipeMode,
                    result.languageDirection,
                    currentElapsedRealtimeMs(),
                    session.editorSignature());
            if (step != 0) {
                boolean useRecentOrder =
                        GboardSpacebarGestureSettings.SWIPE_MODE_GBOARD.equals(swipeMode);
                if (GboardSpacebarLanguageNavigator.switchByStep(service, step, useRecentOrder)) {
                    GboardPerAppLanguageRuntime.onManualSpacebarLanguageSwitched(service);
                }
            }
        }

        if (result.dpadSteps != 0) {
            EditText internalEditor = findVisibleInternalImeEditor(holder);
            if (internalEditor != null) {
                boolean moved = GboardSpacebarCursorSender.sendHorizontalStepsDidMove(
                        internalEditor, result.dpadSteps);
                GboardCursorMagnifierPopup.showOrUpdate(holder, activeService, internalEditor);
                if (moved) {
                    dev.jason.gboardpatches.extension.keypresshaptics.GboardSamsungHapticsEngine
                            .playCursorTick(activeService != null ? activeService : holder.getContext());
                }
            } else {
                InputMethodService service =
                        activeService != null ? activeService : resolveInputMethodService(holder);
                InputConnection connection =
                        service == null ? null : service.getCurrentInputConnection();
                if (connection == null) {
                    return abortOrReset(session);
                }
                boolean moved = GboardSpacebarCursorSender.sendHorizontalStepsDidMove(
                        connection, result.dpadSteps);
                GboardCursorMagnifierPopup.showOrUpdate(holder, service, null);
                scheduleDelayedMagnifierRefresh(holder, session, service);
                if (moved) {
                    dev.jason.gboardpatches.extension.keypresshaptics.GboardSamsungHapticsEngine
                            .playCursorTick(service != null ? service : holder.getContext());
                }
            }
        }

        if (session.state.getState() == GboardSpacebarGestureState.State.CURSOR_MODE) {
            updateEdgeAutoRepeat(holder, session, activeService, getRawX(event, pointerIndex), density);
        } else {
            cancelEdgeAutoRepeat(session);
        }

        if (result.verticalDpadSteps != 0) {
            EditText internalEditor = findVisibleInternalImeEditor(holder);
            if (internalEditor != null) {
                GboardSpacebarCursorSender.sendVerticalSteps(
                        internalEditor, result.verticalDpadSteps);
                GboardCursorMagnifierPopup.showOrUpdate(holder, activeService, internalEditor);
            } else {
                InputMethodService service =
                        activeService != null ? activeService : resolveInputMethodService(holder);
                InputConnection connection =
                        service == null ? null : service.getCurrentInputConnection();
                if (connection == null) {
                    return abortOrReset(session);
                }
                EditorInfo currentEditor = service.getCurrentInputEditorInfo();
                GboardSpacebarCursorSender.sendVerticalSteps(
                        connection, currentEditor, result.verticalDpadSteps);
                GboardCursorMagnifierPopup.showOrUpdate(holder, service, null);
                scheduleDelayedMagnifierRefresh(holder, session, service);
            }
        }

        return result.consumed;
    }

    public static void reset() {
        for (HolderSession session : SESSIONS.values()) {
            if (session != null) {
                resetSession(session);
            }
        }
        SESSIONS.clear();
        SWIPE_DIRECTION_RESOLVER.reset();
        activeSessionRef = null;
        headerId = 0;
    }

    private static boolean abortOrReset(HolderSession session) {
        cancelPendingLongPress(session);
        cancelEdgeAutoRepeat(session);
        GboardSpacebarCursorOverlay.hide();
        GboardCursorMagnifierPopup.hide();
        session.clearActiveEditor();
        boolean draining = session.state.abortConsumedStream();
        if (!draining) {
            clearActiveSessionIfSame(session);
        }
        return draining;
    }

    private static void resetStaleActiveSession(HolderSession currentSession) {
        WeakReference<HolderSession> ref = activeSessionRef;
        if (ref == null) {
            return;
        }
        HolderSession previous = ref.get();
        if (previous != null && previous != currentSession) {
            resetSession(previous);
        }
        activeSessionRef = null;
    }

    private static void clearActiveSessionIfSame(HolderSession session) {
        WeakReference<HolderSession> ref = activeSessionRef;
        if (ref != null && ref.get() == session) {
            activeSessionRef = null;
        }
    }

    private static float getRawX(MotionEvent event, int pointerIndex) {
        if (pointerIndex <= 0) {
            return event.getRawX();
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return event.getRawX(pointerIndex);
        }
        return event.getRawX() + (event.getX(pointerIndex) - event.getX(0));
    }

    private static float getRawY(MotionEvent event, int pointerIndex) {
        if (pointerIndex <= 0) {
            return event.getRawY();
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return event.getRawY(pointerIndex);
        }
        return event.getRawY() + (event.getY(pointerIndex) - event.getY(0));
    }

    private static boolean isHeaderHolder(View holder) {
        int expectedId = headerId;
        if (expectedId != 0) {
            return holder.getId() == expectedId;
        }
        if (holder.getId() == View.NO_ID) {
            return false;
        }
        try {
            if (HEADER_ID_NAME.equals(holder.getResources().getResourceEntryName(holder.getId()))) {
                headerId = holder.getId();
                return true;
            }
        } catch (Resources.NotFoundException ignored) {
        }
        return false;
    }

    private static InputMethodService resolveInputMethodService(View view) {
        if (view == null) {
            return null;
        }
        Context current = view.getContext();
        while (current instanceof ContextWrapper wrapper) {
            if (current instanceof InputMethodService ims) {
                return ims;
            }
            Context base = wrapper.getBaseContext();
            if (base == current || base == null) {
                break;
            }
            current = base;
        }
        return null;
    }

    private static void scheduleLongPress(View holder, HolderSession session) {
        cancelPendingLongPress(session);
        Handler handler = getMainHandler();
        if (handler == null) {
            return;
        }
        Runnable runnable = () -> onLongPressTimeout(holder, session);
        session.pendingLongPress = runnable;
        handler.postDelayed(runnable, GboardSpacebarGestureState.LONG_PRESS_TIMEOUT_MS);
    }

    private static void onLongPressTimeout(View holder, HolderSession session) {
        session.pendingLongPress = null;
        if (!holder.isAttachedToWindow()
                || !holder.isShown()
                || session.state.getState() != GboardSpacebarGestureState.State.SPACE_TRACKING) {
            return;
        }
        InputMethodService service = resolveInputMethodService(holder);
        EditorInfo currentEditor = service == null ? null : service.getCurrentInputEditorInfo();
        if (hasEditorChanged(session, currentEditor)) {
            resetSession(session);
            return;
        }
        if (GboardSpacebarGestureSettings.isSpacebarSelectedTextSearchEnabled(holder.getContext())) {
            EditText internalEditor = findVisibleInternalImeEditor(holder);
            String selectedQuery = extractSelectedSearchQuery(
                    internalEditor, service, currentEditor);
            if (selectedQuery != null) {
                GboardSpacebarGestureState.LongPressResult searchResult =
                        session.state.onLongPressTimeout();
                if (!searchResult.activated) {
                    return;
                }
                if (searchResult.sendCancel) {
                    dispatchSyntheticCancelFromTimeout(holder, session);
                }
                session.clearActiveEditor();
                session.state.abortConsumedStream();
                try {
                    holder.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                } catch (Throwable ignored) {
                }
                String preferredApp = GboardSpacebarGestureSettings.getSpacebarSearchApp(
                        holder.getContext());
                Context launchContext = service != null ? service : holder.getContext();
                GboardSpacebarWebSearch.launchSearch(launchContext, selectedQuery, preferredApp);
                return;
            }
        }
        GboardSpacebarGestureState.LongPressResult result = session.state.onLongPressTimeout();
        if (!result.activated) {
            return;
        }

        if (result.sendCancel) {
            dispatchSyntheticCancelFromTimeout(holder, session);
        }

        EditText internalEditor = findVisibleInternalImeEditor(holder);
        if (internalEditor != null) {
            session.captureActiveEditor(currentEditor);
            if (result.finishComposing) {
                GboardSpacebarCursorSender.finishComposingText(internalEditor);
            }
            GboardCursorMagnifierPopup.showOrUpdate(holder, service, internalEditor);
            return;
        }

        InputConnection connection = service == null ? null : service.getCurrentInputConnection();
        if (connection == null) {
            // ACTION_CANCEL was already delivered so no space will be inserted; drain tail events.
            session.clearActiveEditor();
            session.state.abortConsumedStream();
            return;
        }

        session.captureActiveEditor(currentEditor);
        if (result.finishComposing) {
            GboardSpacebarCursorSender.finishComposingText(connection);
        }
        GboardSpacebarCursorOverlay.show(holder, service);
        GboardCursorMagnifierPopup.showOrUpdate(holder, service, null);
    }

    private static String extractSelectedSearchQuery(
            EditText internalEditor, InputMethodService service, EditorInfo editorInfo) {
        if (GboardSpacebarWebSearch.isPasswordEditor(editorInfo)) {
            return null;
        }
        try {
            if (internalEditor != null) {
                int start = internalEditor.getSelectionStart();
                int end = internalEditor.getSelectionEnd();
                CharSequence text = internalEditor.getText();
                if (text != null && start >= 0 && end >= 0 && start != end) {
                    int from = Math.min(start, end);
                    int to = Math.min(Math.max(start, end), text.length());
                    if (from < to) {
                        return GboardSpacebarWebSearch.normalizeQuery(text.subSequence(from, to));
                    }
                }
                return null;
            }
            InputConnection connection = service == null ? null : service.getCurrentInputConnection();
            if (connection == null) {
                return null;
            }
            return GboardSpacebarWebSearch.normalizeQuery(connection.getSelectedText(0));
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void dispatchSyntheticCancel(View holder, MotionEvent sourceEvent) {
        MotionEvent cancel = MotionEvent.obtain(sourceEvent);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        dispatchSyntheticCancelInternal(holder, cancel);
    }

    private static void dispatchSyntheticCancelFromTimeout(View holder, HolderSession session) {
        long now = SystemClock.uptimeMillis();
        long downTime = session.lastDownTime > 0L ? session.lastDownTime : now;
        MotionEvent cancel = MotionEvent.obtain(
                downTime,
                now,
                MotionEvent.ACTION_CANCEL,
                session.lastLocalX,
                session.lastLocalY,
                0);
        dispatchSyntheticCancelInternal(holder, cancel);
    }

    private static void dispatchSyntheticCancelInternal(View holder, MotionEvent cancel) {
        CANCELLING.set(true);
        try {
            holder.dispatchTouchEvent(cancel);
        } finally {
            CANCELLING.remove();
            cancel.recycle();
        }
    }

    private static void scheduleDelayedMagnifierRefresh(
            View holder, HolderSession session, InputMethodService service) {
        Handler handler = getMainHandler();
        if (handler == null || holder == null || session == null) return;
        handler.postDelayed(() -> {
            if (session.state.getState() == GboardSpacebarGestureState.State.CURSOR_MODE
                    && holder.isAttachedToWindow()) {
                GboardCursorMagnifierPopup.showOrUpdate(holder, service, null);
            }
        }, 24L);
    }

    private static void cancelPendingLongPress(HolderSession session) {
        Runnable runnable = session.pendingLongPress;
        if (runnable != null) {
            Handler handler = getMainHandler();
            if (handler != null) {
                handler.removeCallbacks(runnable);
            }
            session.pendingLongPress = null;
        }
    }

    private static void updateEdgeAutoRepeat(
            View holder, HolderSession session, InputMethodService service, float rawX, float density) {
        int screenW = holder.getResources().getDisplayMetrics().widthPixels;
        if (screenW <= 0) {
            cancelEdgeAutoRepeat(session);
            return;
        }
        float safeDensity = density > 0f ? density : 1f;
        float enterPx = EDGE_ENTER_DP * safeDensity;
        float exitPx = EDGE_EXIT_DP * safeDensity;
        int currentDir = session.edgeRepeatDirection;
        int nextDir = 0;
        if (currentDir < 0) {
            if (rawX <= exitPx) {
                nextDir = -1;
            }
        } else if (currentDir > 0) {
            if (rawX >= screenW - exitPx) {
                nextDir = 1;
            }
        } else {
            if (rawX <= enterPx) {
                nextDir = -1;
            } else if (rawX >= screenW - enterPx) {
                nextDir = 1;
            }
        }
        if (nextDir == 0) {
            cancelEdgeAutoRepeat(session);
            return;
        }
        if (nextDir == currentDir && session.pendingEdgeRepeat != null) {
            return;
        }
        cancelEdgeAutoRepeat(session);
        Handler handler = getMainHandler();
        if (handler == null) {
            return;
        }
        session.edgeRepeatDirection = nextDir;
        session.edgeRepeatStartMs = SystemClock.uptimeMillis();
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                if (session.pendingEdgeRepeat != this
                        || session.edgeRepeatDirection == 0
                        || !holder.isAttachedToWindow()
                        || !holder.isShown()
                        || session.state.getState() != GboardSpacebarGestureState.State.CURSOR_MODE) {
                    cancelEdgeAutoRepeat(session);
                    return;
                }
                long heldMs = Math.max(0L, SystemClock.uptimeMillis() - session.edgeRepeatStartMs);
                int steps = heldMs >= EDGE_FAST_BURST_HOLD_MS
                        ? 2 * session.edgeRepeatDirection
                        : session.edgeRepeatDirection;
                EditText internalEditor = findVisibleInternalImeEditor(holder);
                if (internalEditor != null) {
                    boolean moved = GboardSpacebarCursorSender.sendHorizontalStepsDidMove(
                            internalEditor, steps);
                    GboardCursorMagnifierPopup.showOrUpdate(holder, service, internalEditor);
                    if (moved) {
                        dev.jason.gboardpatches.extension.keypresshaptics.GboardSamsungHapticsEngine
                                .playCursorTick(service != null ? service : holder.getContext());
                    }
                } else {
                    InputMethodService ims = service != null ? service : resolveInputMethodService(holder);
                    InputConnection connection = ims == null ? null : ims.getCurrentInputConnection();
                    if (connection == null) {
                        abortOrReset(session);
                        return;
                    }
                    boolean moved = GboardSpacebarCursorSender.sendHorizontalStepsDidMove(
                            connection, steps);
                    GboardCursorMagnifierPopup.showOrUpdate(holder, ims, null);
                    scheduleDelayedMagnifierRefresh(holder, session, ims);
                    if (moved) {
                        dev.jason.gboardpatches.extension.keypresshaptics.GboardSamsungHapticsEngine
                                .playCursorTick(ims != null ? ims : holder.getContext());
                    }
                }
                float ramp = Math.min(1f, heldMs / (float) EDGE_FAST_BURST_HOLD_MS);
                long nextDelay = Math.round(
                        EDGE_REPEAT_START_INTERVAL_MS
                                - ramp * (EDGE_REPEAT_START_INTERVAL_MS - EDGE_REPEAT_MIN_INTERVAL_MS));
                Handler h = getMainHandler();
                if (h != null && session.pendingEdgeRepeat == this) {
                    h.postDelayed(this, nextDelay);
                }
            }
        };
        session.pendingEdgeRepeat = runnable;
        handler.postDelayed(runnable, EDGE_INITIAL_DELAY_MS);
    }

    private static void cancelEdgeAutoRepeat(HolderSession session) {
        session.edgeRepeatDirection = 0;
        session.edgeRepeatStartMs = 0L;
        Runnable runnable = session.pendingEdgeRepeat;
        if (runnable != null) {
            Handler handler = getMainHandler();
            if (handler != null) {
                handler.removeCallbacks(runnable);
            }
            session.pendingEdgeRepeat = null;
        }
    }

    private static Handler getMainHandler() {
        Handler handler = mainHandler;
        if (handler == null) {
            Looper looper = Looper.getMainLooper();
            if (looper != null) {
                handler = new Handler(looper);
                mainHandler = handler;
            }
        }
        return handler;
    }

    private static void resetSession(HolderSession session) {
        cancelPendingLongPress(session);
        cancelEdgeAutoRepeat(session);
        GboardSpacebarCursorOverlay.hide();
        GboardCursorMagnifierPopup.hide();
        session.state.reset();
        session.clearActiveEditor();
        clearActiveSessionIfSame(session);
    }

    private static EditText findVisibleInternalImeEditor(View holder) {
        EditText overlayEditor =
                dev.jason.gboardpatches.extension.textshortcuts.GboardTextShortcutsQuickAddOverlay
                        .getFocusedField();
        if (overlayEditor != null && overlayEditor.isShown()) {
            return overlayEditor;
        }
        if (holder == null) {
            return null;
        }
        View root = holder.getRootView();
        if (root == null) {
            return null;
        }
        View focused = root.findFocus();
        if (focused instanceof EditText et && focused != holder && et.isShown()) {
            return et;
        }
        return findVisibleEditText(root, holder);
    }

    private static EditText findVisibleEditText(View root, View holder) {
        if (root == null || root == holder || !root.isShown()) {
            return null;
        }
        if (root instanceof EditText et && root.getWidth() > 0 && root.getHeight() > 0) {
            return et;
        }
        if (root instanceof ViewGroup group) {
            int count = group.getChildCount();
            for (int i = 0; i < count; i++) {
                EditText found = findVisibleEditText(group.getChildAt(i), holder);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static boolean hasEditorChanged(HolderSession session, EditorInfo current) {
        if (!session.hasCapturedEditor) {
            return false;
        }
        if (current == null) {
            return true;
        }
        if (current == session.capturedEditorRef) {
            return false;
        }
        if (current.fieldId != session.capturedFieldId
                || current.inputType != session.capturedInputType) {
            return true;
        }
        return !equalsNullable(current.packageName, session.capturedPackageName);
    }

    private static long currentElapsedRealtimeMs() {
        try {
            return SystemClock.elapsedRealtime();
        } catch (Throwable ignored) {
            return System.nanoTime() / 1_000_000L;
        }
    }

    private static boolean equalsNullable(String first, String second) {
        return first == null ? second == null : first.equals(second);
    }

    private static final class HolderSession {
        final GboardSpacebarGestureState state = new GboardSpacebarGestureState();
        Runnable pendingLongPress;
        Runnable pendingEdgeRepeat;
        int edgeRepeatDirection;
        long edgeRepeatStartMs;
        long lastDownTime;
        float lastLocalX;
        float lastLocalY;
        boolean hasCapturedEditor;
        EditorInfo capturedEditorRef;
        int capturedFieldId;
        int capturedInputType;
        String capturedPackageName;

        void captureActiveEditor(EditorInfo editorInfo) {
            if (editorInfo == null) {
                clearActiveEditor();
                return;
            }
            hasCapturedEditor = true;
            capturedEditorRef = editorInfo;
            capturedFieldId = editorInfo.fieldId;
            capturedInputType = editorInfo.inputType;
            capturedPackageName = editorInfo.packageName;
        }

        String editorSignature() {
            if (!hasCapturedEditor) {
                return null;
            }
            return capturedPackageName + ":" + capturedFieldId + ":" + capturedInputType;
        }

        void clearActiveEditor() {
            hasCapturedEditor = false;
            capturedEditorRef = null;
            capturedFieldId = 0;
            capturedInputType = 0;
            capturedPackageName = null;
        }
    }
}
