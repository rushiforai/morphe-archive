package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Intercepts Spacebar long-press events ({@code keyCode == -10022}, {@code data == "space"}) inside
 * Gboard's {@code LanguagePickerExtension} and triggers {@code AgenticDictationExtension} (Rambler
 * start/stop) directly under the user's thumb with zero extra keyboard height.
 *
 * <p>Supports three trigger modes (configurable in settings):</p>
 * <ul>
 *   <li>{@link RamblerEnhancementsSettings#SPACEBAR_MODE_HYBRID} (default, like Hex on macOS):
 *       holding Spacebar starts Rambler; releasing quickly (&lt; {@value #HYBRID_HOLD_THRESHOLD_MS}ms
 *       after trigger) keeps Rambler listening hands-free, while continuing to hold while speaking
 *       and then releasing immediately stops &amp; transcribes.</li>
 *   <li>{@link RamblerEnhancementsSettings#SPACEBAR_MODE_HOLD} (Push-to-Talk): releasing your thumb
 *       after starting Rambler immediately stops listening &amp; transcribes.</li>
 *   <li>{@link RamblerEnhancementsSettings#SPACEBAR_MODE_TOGGLE} (Hands-free): long-press toggles
 *       Rambler on/off without reacting to finger release.</li>
 * </ul>
 *
 * <p>Leaves normal Spacebar taps, Spacebar cursor-glide, Globe key taps, floating globe
 * long-presses, and the bottom-right keyboard switcher button completely untouched, and hooks
 * {@code LanguagePickerExtension} + {@code SoftKeyboardView.dispatchTouchEvent} rather than
 * GboardWu's hooks so it stacks conflict-free alongside GboardWu.</p>
 */
public final class RamblerSpacebarTrigger {
    private static final String TAG = "RamblerEnhancements";
    private static final String MODULE_MANAGER_CLASS =
            "com.google.android.libraries.inputmethod.module.ModuleManager";
    private static final String SAMSUNG_SPACEBAR_RUNTIME_CLASS =
            "dev.jason.gboardpatches.extension.spacebargesture.GboardSpacebarGestureRuntime";
    public static final int KEYCODE_SHOW_SYSTEM_IME_PICKER = -10022;
    public static final int KEYCODE_SWITCH_KEYBOARD = -10004;
    /** Gboard's name for listening through Google's separate voice keyboard. */
    private static final String VOICE_KEYBOARD_RECOGNIZER = "VOICE_IME";
    /** What Gboard says when a text box, not the user, starts voice typing. */
    private static final String AUTO_START_VOICE = "auto start voice";
    private static volatile String voiceStartData;
    private static volatile boolean voiceKeyboardPending;
    public static final int KEYCODE_SWITCH_KEYBOARD_WITH_PAYLOAD = -10104;
    public static final String DATA_SPACE = "space";
    public static final String DATA_FREE_CURSOR = "free_cursor";
    private static final String ACTION_LONG_PRESS = "LONG_PRESS";
    public static final long HYBRID_HOLD_THRESHOLD_MS = 600L;
    private static final long HOLD_ASYNC_STOP_WINDOW_MS = 400L;
    private static final long HOLD_ASYNC_STOP_RECHECK_DELAY_MS = 200L;

    interface Clock {
        long elapsedRealtime();
    }

    private static final Clock SYSTEM_CLOCK = new Clock() {
        @Override
        public long elapsedRealtime() {
            return SystemClock.elapsedRealtime();
        }
    };

    private static volatile Clock clock = SYSTEM_CLOCK;
    private static volatile WeakReference<Object> agenticExtensionRef;
    private static volatile WeakReference<Context> appContextRef;

    private static volatile boolean pendingHoldRelease;
    private static volatile long pendingTriggerElapsedMs;
    private static volatile int pendingTriggerGeneration;

    // Directional gesture state (active only when Spacebar directional gestures are enabled).
    private static volatile boolean gestureAnchorCaptured;
    private static volatile boolean gestureConsumingMoves;
    private static volatile float gestureStartX;
    private static volatile float gestureStartY;
    private static volatile int gestureArmedState;
    private static volatile int gesturePointerId = MotionEvent.INVALID_POINTER_ID;
    private static volatile RamblerSpacebarGestureOverlay activeOverlay;
    private static final float GESTURE_SLOP_DP = 12f;
    private static final float GESTURE_CANCEL_MIN_DP = 56f;
    private static final float GESTURE_CANCEL_MAX_DP = 96f;
    private static final float GESTURE_LOCK_MIN_DP = 44f;
    private static final float GESTURE_LOCK_MAX_DP = 80f;

    private static volatile Class<?> cachedEventClass;
    private static volatile Method cachedEventGetKeyData;
    private static volatile Class<?> cachedEventActionClass;
    private static volatile Field cachedEventActionField;
    private static volatile Class<?> cachedKeyDataClass;
    private static volatile Field cachedKeyDataCodeField;
    private static volatile Field cachedKeyDataDataField;
    private static volatile Class<?> cachedLangPickerClass;
    private static volatile Method cachedExtGetContext;
    private static volatile Class<?> cachedAgenticClass;
    private static volatile Field cachedAgenticContextField;
    private static volatile Method cachedAgenticIsActive;
    private static volatile Method cachedAgenticTrigger;
    private static volatile Method cachedAgenticAbort;
    private static volatile Field cachedAgenticUiManagerField;
    private static volatile Class<?> cachedUiManagerClass;
    private static volatile Method cachedUiManagerGetState;
    private static volatile String samsungSpacebarClassName = SAMSUNG_SPACEBAR_RUNTIME_CLASS;
    private static volatile boolean samsungSpacebarResolved;
    private static volatile Class<?> cachedSamsungSpacebarClass;
    private static volatile Field cachedSamsungActiveSessionField;
    private static volatile Method cachedSamsungCancelLongPressMethod;
    private static volatile Method cachedSamsungResetMethod;

    private RamblerSpacebarTrigger() {
    }

    static void setClockForTesting(Clock testClock) {
        clock = testClock == null ? SYSTEM_CLOCK : testClock;
    }

    static Object activeAgenticOrNull() {
        WeakReference<Object> ref = agenticExtensionRef;
        return ref == null ? null : ref.get();
    }

    /** WAITING until the server hears speech, then LISTENING. Null when that can't be told. */
    static String activeStateNameOrNull() {
        Object agentic = activeAgenticOrNull();
        return agentic == null ? null : readAgenticUiStateName(agentic);
    }

    static boolean isActiveAgenticBusy() {
        return isAgenticBusy(activeAgenticOrNull());
    }

    private static boolean isAgenticBusy(Object agentic) {
        String state = agentic == null ? null : readAgenticUiStateName(agentic);
        return "WAITING".equals(state)
                || "LISTENING".equals(state)
                || "PROCESSING".equals(state)
                || "RETRYING".equals(state);
    }

    static boolean abortActiveAgentic() {
        Object agentic = activeAgenticOrNull();
        return agentic != null && invokeAbortOrStop(agentic);
    }

    static boolean triggerActiveAgentic(Context context) {
        try {
            Object agentic = activeAgenticOrNull();
            if (agentic == null && context != null) {
                agentic = resolveAgenticExtension(context);
            }
            if (agentic == null || !invokeIsActive(agentic)) {
                return false;
            }
            return invokeTrigger(agentic);
        } catch (Throwable err) {
            logWarningSafely("Failed to trigger active AgenticDictationExtension", err);
            return false;
        }
    }

    public static void resetForTesting() {
        clock = SYSTEM_CLOCK;
        agenticExtensionRef = null;
        appContextRef = null;
        pendingHoldRelease = false;
        pendingTriggerElapsedMs = 0L;
        pendingTriggerGeneration = 0;
        clearGestureState(true);
        cachedEventClass = null;
        cachedEventGetKeyData = null;
        cachedEventActionClass = null;
        cachedEventActionField = null;
        cachedKeyDataClass = null;
        cachedKeyDataCodeField = null;
        cachedKeyDataDataField = null;
        cachedLangPickerClass = null;
        cachedExtGetContext = null;
        cachedAgenticClass = null;
        cachedAgenticContextField = null;
        cachedAgenticIsActive = null;
        cachedAgenticTrigger = null;
        cachedAgenticAbort = null;
        cachedAgenticUiManagerField = null;
        cachedUiManagerClass = null;
        cachedUiManagerGetState = null;
        samsungSpacebarClassName = SAMSUNG_SPACEBAR_RUNTIME_CLASS;
        samsungSpacebarResolved = false;
        cachedSamsungSpacebarClass = null;
        cachedSamsungActiveSessionField = null;
        cachedSamsungCancelLongPressMethod = null;
        cachedSamsungResetMethod = null;
    }

    static void setSamsungSpacebarClassNameForTesting(String className) {
        samsungSpacebarClassName =
                (className == null || className.isEmpty())
                        ? SAMSUNG_SPACEBAR_RUNTIME_CLASS
                        : className;
        samsungSpacebarResolved = false;
        cachedSamsungSpacebarClass = null;
        cachedSamsungActiveSessionField = null;
        cachedSamsungCancelLongPressMethod = null;
        cachedSamsungResetMethod = null;
    }

    /**
     * Captures the live {@code AgenticDictationExtension} instance at the end of its constructor
     * without relying on constructor parameter registers that R8 may reuse before {@code return}.
     */
    public static void onAgenticExtensionCreated(Object extension) {
        if (extension == null) {
            return;
        }
        try {
            agenticExtensionRef = new WeakReference<Object>(extension);
            Context ctx = readAgenticContext(extension);
            seedAppContext(ctx);
        } catch (Throwable err) {
            logWarningSafely("Failed to capture AgenticDictationExtension for spacebar trigger", err);
        }
    }

    /**
     * When Long-press spacebar for Rambler is enabled, clears {@code NO_IME_PICKER}
     * ({@code 0x10000000000L}) in {@code LanguagePickerExtension.getInitialKeyboardState} so
     * single-language keyboards also dispatch Spacebar long-press events.
     */
    public static boolean shouldClearNoImePickerState(Object langPickerExt) {
        try {
            Context ctx = resolveContext(langPickerExt);
            return ctx != null
                    && RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(ctx);
        } catch (Throwable err) {
            logWarningSafely("Failed to check spacebar long-press initial state override", err);
            return false;
        }
    }

    /**
     * Installed where Gboard starts or stops Rambler, which is how the mic button does it too.
     * Returns {@code true} if the dictation runs on the phone and Rambler must not start.
     */
    public static boolean maybeStartLocalDictation(Object agentic) {
        if (agentic == null || !RamblerDynamicConfig.FEATURE_LOCAL_TINYASR) {
            return false;
        }
        try {
            // Anything else is a cloud dictation being stopped, retried or carried on.
            String uiState = readAgenticUiStateName(agentic);
            boolean leftover = isLeftoverState(uiState);
            if (!(isIdlingState(uiState) || leftover)
                    || RamblerPauseResumeRuntime.isSessionActive()) {
                RamblerLog.i("Dictation", "mic button (cloud): state=" + uiState
                        + " pause=" + RamblerPauseResumeRuntime.getState());
                return false;
            }
            Context ctx = readAgenticContext(agentic);
            if (ctx == null) {
                ctx = resolveContext(null);
            }
            if (ctx == null
                    || !(RamblerTinyAsrRuntime.isActive()
                            || RamblerTinyAsrRuntime.shouldHandleNewDictation(ctx))) {
                RamblerLog.i("Dictation", "mic button (cloud): engine="
                        + (ctx == null ? null : RamblerEnhancementsSettings.readVoiceEngine(ctx))
                        + " online=" + RamblerTinyAsrRuntime.isNetworkOnline(ctx)
                        + " offlineLanguage="
                        + (ctx != null && RamblerTinyAsrModels.hasAnyReadyModel(ctx)));
                return false;
            }
            if (leftover) {
                clearAgenticUi(agentic);
            }
            RamblerTinyAsrRuntime.toggle(ctx);
            RamblerLog.i("Dictation", "mic button (local): state="
                    + RamblerTinyAsrRuntime.getState());
            return true;
        } catch (Throwable err) {
            logWarningSafely("Failed to start a dictation on the phone", err);
            return false;
        }
    }

    /** Installed where Gboard is asked to listen. What for: a mic tap, or a text box that wants it. */
    public static void onVoiceStartRequested(Object data) {
        voiceStartData = data instanceof String text ? text : null;
    }

    /**
     * Installed where Gboard has picked how to listen, before it has started anything. Without a
     * way to reach Google it picks Google's separate voice keyboard, which would take over the
     * screen. Returns {@code true} if the phone does the dictation instead.
     */
    public static boolean maybeReplaceVoiceKeyboard(Context context, Object recognizerType) {
        if (context == null || !RamblerDynamicConfig.FEATURE_LOCAL_TINYASR) {
            return false;
        }
        try {
            boolean automatic = AUTO_START_VOICE.equals(voiceStartData);
            voiceStartData = null;
            if (RamblerTinyAsrRuntime.isActive()) {
                // A text box asking for voice typing must not end or carry on what is running.
                if (!automatic) {
                    dictateInstead(context, true);
                }
                return true;
            }
            boolean voiceKeyboard = recognizerType instanceof Enum<?> type
                    && VOICE_KEYBOARD_RECOGNIZER.equals(type.name());
            return voiceKeyboard && replaceVoiceKeyboard(
                    context, RamblerTinyAsrRuntime.canReplaceVoiceKeyboard(context));
        } catch (Throwable err) {
            logWarningSafely("Failed to check Google's voice keyboard", err);
            return false;
        }
    }

    /**
     * Installed where Gboard opens Google's voice keyboard without having tried to listen itself.
     * Returns {@code null} if the phone does the dictation instead.
     */
    public static Context voiceKeyboardContext(Context context) {
        if (context == null || !RamblerDynamicConfig.FEATURE_LOCAL_TINYASR) {
            return context;
        }
        try {
            if (RamblerTinyAsrRuntime.isActive()) {
                dictateInstead(context, true);
                return null;
            }
            // Gboard may come here with a connection too, so Automatic checks for one.
            return replaceVoiceKeyboard(
                    context, RamblerTinyAsrRuntime.shouldHandleNewDictation(context))
                    ? null : context;
        } catch (Throwable err) {
            logWarningSafely("Failed to check Google's voice keyboard", err);
            return context;
        }
    }

    private static boolean replaceVoiceKeyboard(Context context, boolean wanted) {
        Object agentic = activeAgenticOrNull();
        boolean replace = wanted && !RamblerPauseResumeRuntime.isSessionActive()
                && !isAgenticBusy(agentic);
        RamblerLog.i("Dictation", "Google voice keyboard: replaced=" + replace
                + " engine=" + RamblerEnhancementsSettings.readVoiceEngine(context)
                + " online=" + RamblerTinyAsrRuntime.isNetworkOnline(context)
                + " offlineLanguage=" + RamblerTinyAsrModels.hasAnyReadyModel(context)
                + " state=" + activeStateNameOrNull()
                + " pause=" + RamblerPauseResumeRuntime.getState());
        if (replace) {
            dictateInstead(context, false);
        }
        return replace;
    }

    /** Gboard may be in the middle of changing its own bar, so this waits its turn. */
    private static void dictateInstead(Context context, boolean wasActive) {
        if (voiceKeyboardPending) {
            return;
        }
        voiceKeyboardPending = true;
        new Handler(Looper.getMainLooper()).post(() -> {
            voiceKeyboardPending = false;
            try {
                Object agentic = activeAgenticOrNull();
                if (RamblerTinyAsrRuntime.isActive() != wasActive || isAgenticBusy(agentic)) {
                    return;
                }
                if (agentic != null && isLeftoverState(readAgenticUiStateName(agentic))) {
                    clearAgenticUi(agentic);
                }
                RamblerTinyAsrRuntime.toggle(context);
            } catch (Throwable err) {
                logWarningSafely("Failed to dictate in place of Google's voice keyboard", err);
            }
        });
    }

    /** What a finished cloud dictation can leave on screen. Nothing is running any more. */
    private static boolean isLeftoverState(String stateName) {
        return "ERROR".equals(stateName) || "POST_SESSION_NOTICE".equals(stateName);
    }

    /** Takes Rambler's own bar away. Never falls back to its start method, which would loop. */
    private static void clearAgenticUi(Object agentic) {
        String abortName = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_ABORT_METHOD;
        if (abortName != null && !abortName.isEmpty()
                && findMethod(agentic.getClass(), abortName) != null) {
            invokeAbortOrStop(agentic);
        }
    }

    /**
     * Handles Spacebar long-press events inside {@code LanguagePickerExtension.consumeEvent(Event)}:
     * <ul>
     *   <li>Stock IME-picker path: {@code keyCode == -10022 && "space".equals(data)}.</li>
     *   <li>Cursor Trackpad path (when Gboard's {@code free_cursor} +
     *       {@code enable_free_cursor_by_long_press_space} are active):
     *       {@code keyCode == -10004 && "free_cursor".equals(data) && action == LONG_PRESS}.</li>
     * </ul>
     *
     * <p>Swipe-on-Spacebar 2D Cursor Trackpad ({@code -10104}, {@code SWITCH_KEYBOARD_WITH_PAYLOAD})
     * passes straight through whenever a Spacebar hold-to-talk gesture is not in progress, and is
     * only suppressed during an active Spacebar hold so slight thumb drift while speaking never
     * hijacks dictation.</p>
     *
     * <p>Returns {@code true} only when Rambler accepted the toggle/start request (or suppressed a
     * mid-hold free-cursor hijack); returns {@code false} to fall back cleanly to stock behavior.</p>
     */
    public static boolean maybeHandleSpaceLongPress(Object langPickerExt, Object event) {
        if (langPickerExt == null || event == null) {
            return false;
        }
        try {
            Object keyData = readKeyData(event);
            if (keyData == null) {
                return false;
            }
            Integer keyCodeObj = readKeyCode(keyData);
            if (keyCodeObj == null) {
                return false;
            }
            int keyCode = keyCodeObj.intValue();
            Object data = readKeyDataPayload(keyData);

            // Guard: while the user is holding Spacebar after triggering Rambler in Smart Hybrid
            // or Hold-to-Talk mode, prevent slight thumb drift from switching to FreeCursorKeyboard.
            if (pendingHoldRelease
                    && keyCode == KEYCODE_SWITCH_KEYBOARD_WITH_PAYLOAD
                    && isFreeCursorPayload(data)) {
                Context holdCtx = resolveContext(langPickerExt);
                if (holdCtx != null
                        && RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(holdCtx)) {
                    return true;
                }
            }

            boolean isStockSpaceLongPress =
                    keyCode == KEYCODE_SHOW_SYSTEM_IME_PICKER && DATA_SPACE.equals(data);
            boolean isTrackpadSpaceLongPress =
                    keyCode == KEYCODE_SWITCH_KEYBOARD
                            && DATA_FREE_CURSOR.equals(data)
                            && isLongPressAction(event);
            if (!isStockSpaceLongPress && !isTrackpadSpaceLongPress) {
                return false;
            }

            Context ctx = resolveContext(langPickerExt);
            if (ctx == null
                    || !RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(ctx)) {
                return false;
            }
            seedAppContext(ctx);

            // A cloud dictation that is running or paused keeps the space bar until it is done.
            if (RamblerTinyAsrRuntime.isActive()
                    || (RamblerTinyAsrRuntime.shouldHandleNewDictation(ctx)
                            && !RamblerPauseResumeRuntime.isSessionActive()
                            && !isAgenticBusy(resolveAgenticExtension(ctx)))) {
                Object finished = activeAgenticOrNull();
                if (finished != null && isLeftoverState(readAgenticUiStateName(finished))) {
                    clearAgenticUi(finished);
                }
                RamblerTinyAsrRuntime.toggle(ctx);
                RamblerLog.i("Spacebar", "long press (local): state="
                        + RamblerTinyAsrRuntime.getState());
                resetSamsungSpacebarRuntime(langPickerExt);
                clearGestureState(true);
                pendingTriggerGeneration++;
                pendingTriggerElapsedMs = clock.elapsedRealtime();
                pendingHoldRelease = RamblerTinyAsrRuntime.isListeningOrStarting()
                        && !RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE.equals(
                                RamblerEnhancementsSettings.readSpacebarLongPressMode(ctx));
                // Also when it couldn't start: a message says why, and Gboard's keyboard
                // picker on top of it would only confuse.
                return true;
            }

            Object agentic = resolveAgenticExtension(ctx);
            if (agentic == null) {
                return false;
            }
            if (!invokeIsActive(agentic)) {
                return false;
            }

            RamblerPauseResumeRuntime.State pauseState = RamblerPauseResumeRuntime.getState();
            if (pauseState == RamblerPauseResumeRuntime.State.PAUSING_SEGMENT) {
                // Segment 1 is still finalizing; queue automatic resume instead of aborting it.
                RamblerPauseResumeRuntime.resumeLiveSession(ctx);
                return true;
            }
            boolean resumingPaused = pauseState == RamblerPauseResumeRuntime.State.PAUSED
                    && RamblerPauseResumeRuntime.prepareResumeForExternalTrigger();
            String stateBefore = readAgenticUiStateName(agentic);
            boolean handled = invokeTrigger(agentic);
            RamblerLog.i("Spacebar", "long press: handled=" + handled);
            if (!handled && resumingPaused) {
                RamblerPauseResumeRuntime.revertFailedExternalResume();
            }
            if (handled) {
                resetSamsungSpacebarRuntime(langPickerExt);
                boolean startedNewSession = !isActivelyListeningState(stateBefore);
                String mode = RamblerEnhancementsSettings.readSpacebarLongPressMode(ctx);
                if (startedNewSession
                        && !RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE.equals(mode)) {
                    clearGestureState(true);
                    pendingTriggerGeneration++;
                    pendingTriggerElapsedMs = clock.elapsedRealtime();
                    pendingHoldRelease = true;
                } else {
                    clearGestureState(true);
                    pendingHoldRelease = false;
                }
            }
            return handled;
        } catch (Throwable err) {
            logWarningSafely("Failed to handle spacebar long-press Rambler trigger", err);
            return false;
        }
    }

    /**
     * Non-intrusive touch observer installed at entry of
     * {@code SoftKeyboardView.dispatchTouchEvent(MotionEvent)}. Returns immediately via a single
     * volatile check during normal typing; when armed by a Spacebar long-press start, detects
     * thumb release ({@code ACTION_UP} / {@code ACTION_CANCEL}) for Hold-to-Talk and Smart Hybrid
     * modes and stops Rambler listening cleanly to trigger transcription.
     */
    public static void onKeyboardTouchEvent(MotionEvent event) {
        onKeyboardTouchEvent(null, event);
    }

    /**
     * Touch observer/interceptor installed at entry of
     * {@code SoftKeyboardView.dispatchTouchEvent(MotionEvent)}. Returns {@code true} only when an
     * enabled Spacebar directional gesture actively consumes a drag or release event (so sliding
     * left to cancel or up to lock never triggers cursor glide or stray key presses).
     */
    public static boolean onKeyboardTouchEvent(ViewGroup keyboardView, MotionEvent event) {
        if (keyboardView != null && event != null
                && event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            RamblerPostDictationUndoChip.rememberKeyboardView(keyboardView);
            RamblerPostDictationUndoChip.onKeyboardKeyTouchDown(keyboardView, event);
            suppressSamsungSpacebarLongPressOnDown(keyboardView);
        } else if (event != null && event.getActionMasked() == MotionEvent.ACTION_UP) {
            RamblerPostDictationByok.onKeyboardKeyTouchUp();
        }
        if (!pendingHoldRelease && RamblerMicIcon.dispatchTouchEvent(keyboardView, event)) {
            return true;
        }
        if (event == null || !pendingHoldRelease) {
            if (activeOverlay != null) {
                clearGestureState(true);
            }
            return false;
        }
        try {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                // A brand-new touch sequence started; any previous spacebar hold is over.
                pendingHoldRelease = false;
                clearGestureState(true);
                return false;
            }

            Context ctx = resolveContext(null);
            if (ctx == null
                    || !RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(ctx)) {
                pendingHoldRelease = false;
                clearGestureState(true);
                return false;
            }
            String mode = RamblerEnhancementsSettings.readSpacebarLongPressMode(ctx);
            if (RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE.equals(mode)) {
                pendingHoldRelease = false;
                clearGestureState(true);
                return false;
            }

            boolean gesturesEnabled = RamblerEnhancementsSettings.readSpacebarGesturesEnabled(ctx);
            if (action == MotionEvent.ACTION_MOVE) {
                if (!gesturesEnabled) {
                    return false;
                }
                return handleGestureMove(ctx, keyboardView, event);
            }

            if (action != MotionEvent.ACTION_UP && action != MotionEvent.ACTION_CANCEL) {
                return false;
            }

            final int armedAtRelease = gesturesEnabled ? gestureArmedState : RamblerSpacebarGestureOverlay.ARMED_NONE;
            final boolean consumedDrag = gestureConsumingMoves;
            final long triggerElapsed = pendingTriggerElapsedMs;
            final int generation = pendingTriggerGeneration;
            pendingHoldRelease = false;

            if (action == MotionEvent.ACTION_CANCEL) {
                // Android took the touch away, so the real release will never be seen. Finish the
                // hold as a release would, keeping the words, and ignore a half-made swipe.
                clearGestureState(false);
                long heldMs = Math.max(0L, clock.elapsedRealtime() - triggerElapsed);
                boolean quickHandsFreeStart =
                        RamblerEnhancementsSettings.SPACEBAR_MODE_HYBRID.equals(mode)
                                && heldMs < HYBRID_HOLD_THRESHOLD_MS;
                RamblerLog.i("Spacebar", "hold interrupted: stopping=" + !quickHandsFreeStart);
                if (!quickHandsFreeStart) {
                    if (RamblerTinyAsrRuntime.isActive()) {
                        RamblerTinyAsrRuntime.onHoldReleased();
                    } else {
                        Object agentic = resolveAgenticExtension(ctx);
                        if (agentic != null) {
                            // Posted, because a cancel can arrive while the keyboard view is rebuilt.
                            scheduleDeferredHoldStop(agentic, generation);
                        }
                    }
                }
                return false;
            }

            if (gesturesEnabled && armedAtRelease == RamblerSpacebarGestureOverlay.ARMED_CANCEL) {
                dismissOverlayConfirmed();
                RamblerLog.i("Spacebar", "gesture: cancel");
                if (RamblerTinyAsrRuntime.isActive()) {
                    RamblerTinyAsrRuntime.cancelAndDiscard();
                    return true;
                }
                RamblerPauseResumeRuntime.cancelAndDiscard();
                Object agentic = resolveAgenticExtension(ctx);
                if (agentic != null && invokeIsActive(agentic)) {
                    String abortMethod = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_ABORT_METHOD;
                    if (abortMethod == null || abortMethod.isEmpty()) {
                        RamblerDictationHaptics.playCue(ctx, RamblerDictationHaptics.Cue.CANCEL);
                    }
                    invokeAbortOrStop(agentic);
                }
                return true;
            }

            if (gesturesEnabled && armedAtRelease == RamblerSpacebarGestureOverlay.ARMED_LOCK) {
                dismissOverlayConfirmed();
                RamblerLog.i("Spacebar", "gesture: lock");
                // Keep listening hands-free until user taps stop/mic or long-presses Spacebar again.
                RamblerDictationHaptics.playCue(ctx, RamblerDictationHaptics.Cue.START);
                return true;
            }

            if (gesturesEnabled && armedAtRelease == RamblerSpacebarGestureOverlay.ARMED_PAUSE) {
                dismissOverlayConfirmed();
                RamblerLog.i("Spacebar", "gesture: pause");
                if (RamblerTinyAsrRuntime.isActive()) {
                    RamblerTinyAsrRuntime.pauseListening();
                    return true;
                }
                RamblerPauseButton.triggerPauseFromGesture(ctx);
                return true;
            }

            clearGestureState(false);

            long heldAfterTriggerMs = Math.max(0L, clock.elapsedRealtime() - triggerElapsed);
            if (RamblerEnhancementsSettings.SPACEBAR_MODE_HYBRID.equals(mode)
                    && heldAfterTriggerMs < HYBRID_HOLD_THRESHOLD_MS) {
                // Quick release in Smart Hybrid mode -> stay hands-free.
                return consumedDrag;
            }

            if (RamblerTinyAsrRuntime.isActive()) {
                RamblerTinyAsrRuntime.onHoldReleased();
                return consumedDrag;
            }

            Object agentic = resolveAgenticExtension(ctx);
            if (agentic == null || !invokeIsActive(agentic)) {
                return consumedDrag;
            }
            String stateNow = readAgenticUiStateName(agentic);
            if (stateNow == null || isActivelyListeningState(stateNow)) {
                invokeTrigger(agentic);
            } else if (RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD.equals(mode)
                    && isIdlingState(stateNow)
                    && heldAfterTriggerMs < HOLD_ASYNC_STOP_WINDOW_MS) {
                // In Hold-to-Talk mode, if the user released immediately while Gboard's async
                // onboarding check is still transitioning IDLING -> WAITING/LISTENING, re-check
                // once on the main looper and stop if listening started.
                scheduleDeferredHoldStop(agentic, generation);
            }
            return consumedDrag;
        } catch (Throwable err) {
            clearGestureState(true);
            logWarningSafely("Failed to handle spacebar release for Rambler", err);
            return false;
        }
    }

    private static boolean handleGestureMove(
            Context ctx, ViewGroup keyboardView, MotionEvent event) {
        int pointerIndex = 0;
        if (gesturePointerId != MotionEvent.INVALID_POINTER_ID) {
            int found = event.findPointerIndex(gesturePointerId);
            if (found >= 0) {
                pointerIndex = found;
            }
        }
        float x = event.getX(pointerIndex);
        float y = event.getY(pointerIndex);

        if (!gestureAnchorCaptured) {
            gestureAnchorCaptured = true;
            gesturePointerId = event.getPointerId(pointerIndex);
            gestureStartX = x;
            gestureStartY = y;
            gestureArmedState = RamblerSpacebarGestureOverlay.ARMED_NONE;
            gestureConsumingMoves = false;
            if (keyboardView != null) {
                clearOverlay(true);
                activeOverlay = RamblerSpacebarGestureOverlay.attach(keyboardView, x, y);
            }
            return false;
        }

        if (keyboardView != null && (activeOverlay == null || !activeOverlay.matchesHost(keyboardView))) {
            clearOverlay(true);
            activeOverlay = RamblerSpacebarGestureOverlay.attach(
                    keyboardView, gestureStartX, gestureStartY);
        }

        float density = (ctx.getResources() != null && ctx.getResources().getDisplayMetrics() != null)
                ? Math.max(1f, ctx.getResources().getDisplayMetrics().density)
                : 3f;
        boolean pauseEnabled = RamblerDynamicConfig.FEATURE_PAUSE_RESUME
                && RamblerEnhancementsSettings.readPauseResumeEnabled(ctx);
        float dx = x - gestureStartX;
        float dy = y - gestureStartY;
        float leftDist = Math.max(0f, -dx);
        float rightDist = pauseEnabled ? Math.max(0f, dx) : 0f;
        float upDist = Math.max(0f, -dy);

        float width = keyboardView != null ? keyboardView.getWidth() : 0f;
        float height = keyboardView != null ? keyboardView.getHeight() : 0f;
        float cancelThreshold = clampThreshold(
                width > 0f ? width * 0.22f : 68f * density,
                GESTURE_CANCEL_MIN_DP * density,
                GESTURE_CANCEL_MAX_DP * density);
        float lockThreshold = clampThreshold(
                height > 0f ? height * 0.26f : 54f * density,
                GESTURE_LOCK_MIN_DP * density,
                GESTURE_LOCK_MAX_DP * density);

        float cancelProgress = Math.min(1f, leftDist / cancelThreshold);
        float lockProgress = Math.min(1f, upDist / lockThreshold);
        float pauseProgress = pauseEnabled ? Math.min(1f, rightDist / cancelThreshold) : 0f;

        int newArmed = evaluateArmedGesture(
                leftDist, upDist, rightDist, cancelThreshold, lockThreshold, cancelThreshold);
        if (newArmed != gestureArmedState) {
            gestureArmedState = newArmed;
            if (newArmed != RamblerSpacebarGestureOverlay.ARMED_NONE) {
                RamblerDictationHaptics.playDetentCue(ctx);
            }
        }

        RamblerSpacebarGestureOverlay overlay = activeOverlay;
        if (overlay != null) {
            overlay.update(cancelProgress, lockProgress, pauseProgress, gestureArmedState, dx, dy);
        }

        float slop = GESTURE_SLOP_DP * density;
        if (!gestureConsumingMoves && (Math.abs(dx) >= slop || Math.abs(dy) >= slop)) {
            gestureConsumingMoves = true;
        }
        return gestureConsumingMoves;
    }

    static int evaluateArmedGesture(
            float leftDist, float upDist, float cancelThreshold, float lockThreshold) {
        return evaluateArmedGesture(leftDist, upDist, 0f, cancelThreshold, lockThreshold, cancelThreshold);
    }

    static int evaluateArmedGesture(
            float leftDist,
            float upDist,
            float rightDist,
            float cancelThreshold,
            float lockThreshold,
            float pauseThreshold) {
        float cancelRatio = leftDist >= cancelThreshold ? (leftDist / cancelThreshold) : 0f;
        float lockRatio = upDist >= lockThreshold ? (upDist / lockThreshold) : 0f;
        float pauseRatio = rightDist >= pauseThreshold ? (rightDist / pauseThreshold) : 0f;
        float best = Math.max(cancelRatio, Math.max(lockRatio, pauseRatio));
        if (best <= 0f) {
            return RamblerSpacebarGestureOverlay.ARMED_NONE;
        }
        if (cancelRatio >= lockRatio && cancelRatio >= pauseRatio) {
            return RamblerSpacebarGestureOverlay.ARMED_CANCEL;
        }
        if (pauseRatio >= lockRatio) {
            return RamblerSpacebarGestureOverlay.ARMED_PAUSE;
        }
        return RamblerSpacebarGestureOverlay.ARMED_LOCK;
    }

    private static float clampThreshold(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static void dismissOverlayConfirmed() {
        RamblerSpacebarGestureOverlay overlay = activeOverlay;
        activeOverlay = null;
        resetGestureScalars();
        if (overlay != null) {
            overlay.dismiss(true);
        }
    }

    private static void clearGestureState(boolean immediate) {
        clearOverlay(immediate);
        resetGestureScalars();
    }

    private static void clearOverlay(boolean immediate) {
        RamblerSpacebarGestureOverlay overlay = activeOverlay;
        activeOverlay = null;
        if (overlay != null) {
            if (immediate) {
                overlay.removeImmediately();
            } else {
                overlay.dismiss(false);
            }
        }
    }

    private static void resetGestureScalars() {
        gestureAnchorCaptured = false;
        gestureConsumingMoves = false;
        gestureStartX = 0f;
        gestureStartY = 0f;
        gestureArmedState = RamblerSpacebarGestureOverlay.ARMED_NONE;
        gesturePointerId = MotionEvent.INVALID_POINTER_ID;
    }

    private static void scheduleDeferredHoldStop(final Object agentic, final int generation) {
        try {
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper == null) {
                return;
            }
            new Handler(mainLooper).postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (pendingTriggerGeneration != generation) {
                            return;
                        }
                        if (!invokeIsActive(agentic)) {
                            return;
                        }
                        String state = readAgenticUiStateName(agentic);
                        if (state == null || isActivelyListeningState(state)) {
                            invokeTrigger(agentic);
                        }
                    } catch (Throwable err) {
                        logWarningSafely("Deferred spacebar hold stop failed", err);
                    }
                }
            }, HOLD_ASYNC_STOP_RECHECK_DELAY_MS);
        } catch (Throwable ignored) {
            // Safe no-op if main looper is unavailable.
        }
    }

    static boolean isActivelyListeningState(String stateName) {
        return "LISTENING".equals(stateName) || "WAITING".equals(stateName);
    }

    static boolean isIdlingState(String stateName) {
        return "IDLING".equals(stateName) || "IDLE".equals(stateName);
    }

    private static void seedAppContext(Context ctx) {
        if (ctx != null) {
            Context app = ctx.getApplicationContext();
            appContextRef = new WeakReference<Context>(app != null ? app : ctx);
        }
    }

    private static Object resolveAgenticExtension(Context context) {
        WeakReference<Object> ref = agenticExtensionRef;
        Object existing = ref == null ? null : ref.get();
        if (existing != null) {
            return existing;
        }
        try {
            ClassLoader loader = context.getClassLoader();
            if (loader == null) {
                loader = RamblerSpacebarTrigger.class.getClassLoader();
            }
            String agenticClassName = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS;
            if (agenticClassName == null || agenticClassName.isEmpty()) {
                return null;
            }
            Class<?> moduleManagerClass = Class.forName(MODULE_MANAGER_CLASS, false, loader);
            Class<?> agenticClass = Class.forName(agenticClassName, false, loader);
            Method getInstance = moduleManagerClass.getMethod("getInstance", Context.class);
            Method loadModule = moduleManagerClass.getMethod(
                    RamblerDynamicConfig.MODULE_LOAD_METHOD, Class.class);
            Object moduleManager = getInstance.invoke(null, context);
            if (moduleManager == null) {
                return null;
            }
            Object loaded = loadModule.invoke(moduleManager, agenticClass);
            if (loaded == null) {
                // ModuleManager indexes AgenticDictationExtension under its module interface
                // (e.g. Lncb; on 18.5.4 / Laasl; on 18.8.0) rather than the concrete class.
                for (Class<?> iface : agenticClass.getInterfaces()) {
                    try {
                        Object candidate = loadModule.invoke(moduleManager, iface);
                        if (agenticClass.isInstance(candidate)) {
                            loaded = candidate;
                            break;
                        }
                    } catch (Throwable ignoredIface) {
                        // Try next interface.
                    }
                }
            }
            if (loaded != null) {
                agenticExtensionRef = new WeakReference<Object>(loaded);
            }
            return loaded;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Context resolveContext(Object langPickerExt) {
        if (langPickerExt != null) {
            try {
                Method getter = resolveExtGetContextMethod(langPickerExt.getClass());
                if (getter != null) {
                    Object res = getter.invoke(langPickerExt);
                    if (res instanceof Context ctx) {
                        return ctx;
                    }
                }
            } catch (Throwable ignored) {
                // Fall back to cached application context.
            }
        }
        WeakReference<Context> ref = appContextRef;
        return ref == null ? null : ref.get();
    }

    private static Context readAgenticContext(Object extension) {
        try {
            Class<?> cls = extension.getClass();
            ensureAgenticCacheForClass(cls);
            Field field = cachedAgenticContextField;
            if (field == null) {
                field = findField(cls, RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD);
                cachedAgenticContextField = field;
            }
            if (field != null) {
                Object val = field.get(extension);
                if (val instanceof Context ctx) {
                    return ctx;
                }
            }
        } catch (Throwable ignored) {
            // Optional context seed; resolveContext() will still query langPickerExt.
        }
        return null;
    }

    private static String readAgenticUiStateName(Object agentic) {
        try {
            Class<?> cls = agentic.getClass();
            ensureAgenticCacheForClass(cls);
            Field uiMgrField = cachedAgenticUiManagerField;
            if (uiMgrField == null) {
                uiMgrField = findField(cls, RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD);
                cachedAgenticUiManagerField = uiMgrField;
            }
            if (uiMgrField == null) {
                return null;
            }
            Object uiMgr = uiMgrField.get(agentic);
            if (uiMgr == null) {
                return null;
            }
            Class<?> uiCls = uiMgr.getClass();
            Method getState = cachedUiManagerGetState;
            if (getState == null || cachedUiManagerClass != uiCls) {
                getState = findMethod(uiCls, RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD);
                if (getState == null) {
                    return null;
                }
                cachedUiManagerClass = uiCls;
                cachedUiManagerGetState = getState;
            }
            Object state = getState.invoke(uiMgr);
            if (state instanceof Enum<?> enumState) {
                return enumState.name();
            }
            return state == null ? null : state.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void ensureAgenticCacheForClass(Class<?> cls) {
        if (cachedAgenticClass != cls) {
            cachedAgenticClass = cls;
            cachedAgenticContextField = null;
            cachedAgenticIsActive = null;
            cachedAgenticTrigger = null;
            cachedAgenticAbort = null;
            cachedAgenticUiManagerField = null;
            cachedUiManagerClass = null;
            cachedUiManagerGetState = null;
        }
    }

    private static Object readKeyData(Object event) throws Throwable {
        Class<?> cls = event.getClass();
        Method getter = cachedEventGetKeyData;
        if (getter == null || cachedEventClass != cls) {
            getter = findMethod(cls, RamblerDynamicConfig.SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD);
            if (getter == null) {
                return null;
            }
            cachedEventClass = cls;
            cachedEventGetKeyData = getter;
        }
        return getter.invoke(event);
    }

    private static boolean isLongPressAction(Object event) {
        try {
            Class<?> cls = event.getClass();
            Field actionField = cachedEventActionField;
            if (cachedEventActionClass != cls) {
                actionField = findField(cls, RamblerDynamicConfig.SPACEBAR_LP_EVENT_ACTION_FIELD);
                cachedEventActionClass = cls;
                cachedEventActionField = actionField;
            }
            if (actionField == null) {
                return false;
            }
            Object raw = actionField.get(event);
            if (raw instanceof Enum<?> enumVal) {
                return ACTION_LONG_PRESS.equals(enumVal.name());
            }
            return raw != null && ACTION_LONG_PRESS.equals(raw.toString());
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isFreeCursorPayload(Object data) {
        if (DATA_FREE_CURSOR.equals(data)) {
            return true;
        }
        if (data == null) {
            return false;
        }
        try {
            String text = data.toString();
            return text != null && text.contains(DATA_FREE_CURSOR);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Integer readKeyCode(Object keyData) throws Throwable {
        Class<?> cls = keyData.getClass();
        Field codeField = cachedKeyDataCodeField;
        if (codeField == null || cachedKeyDataClass != cls) {
            codeField = findField(cls, RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_CODE_FIELD);
            Field dataField = findField(cls, RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD);
            if (codeField == null || dataField == null) {
                return null;
            }
            cachedKeyDataClass = cls;
            cachedKeyDataCodeField = codeField;
            cachedKeyDataDataField = dataField;
        }
        Object raw = codeField.get(keyData);
        return raw instanceof Integer i ? i : null;
    }

    private static Object readKeyDataPayload(Object keyData) throws Throwable {
        Field dataField = cachedKeyDataDataField;
        if (dataField == null || cachedKeyDataClass != keyData.getClass()) {
            readKeyCode(keyData);
            dataField = cachedKeyDataDataField;
        }
        return dataField == null ? null : dataField.get(keyData);
    }

    private static Method resolveExtGetContextMethod(Class<?> cls) {
        Method getter = cachedExtGetContext;
        if (getter != null && cachedLangPickerClass == cls) {
            return getter;
        }
        getter = findMethod(cls, RamblerDynamicConfig.SPACEBAR_LP_EXT_GET_CONTEXT_METHOD);
        if (getter != null) {
            cachedLangPickerClass = cls;
            cachedExtGetContext = getter;
        }
        return getter;
    }

    private static boolean invokeIsActive(Object agentic) throws Throwable {
        Class<?> cls = agentic.getClass();
        ensureAgenticCacheForClass(cls);
        Method isActive = cachedAgenticIsActive;
        if (isActive == null) {
            isActive = findMethod(cls, RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD);
            if (isActive == null) {
                return false;
            }
            cachedAgenticIsActive = isActive;
        }
        return Boolean.TRUE.equals(isActive.invoke(agentic));
    }

    private static boolean invokeTrigger(Object agentic) throws Throwable {
        Class<?> cls = agentic.getClass();
        ensureAgenticCacheForClass(cls);
        Method trigger = cachedAgenticTrigger;
        if (trigger == null) {
            trigger = findMethod(cls, RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD);
            if (trigger == null) {
                return false;
            }
            cachedAgenticTrigger = trigger;
        }
        return Boolean.TRUE.equals(trigger.invoke(agentic));
    }

    private static boolean invokeAbortOrStop(Object agentic) {
        try {
            Class<?> cls = agentic.getClass();
            ensureAgenticCacheForClass(cls);
            Method abort = cachedAgenticAbort;
            if (abort == null) {
                String abortName = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_ABORT_METHOD;
                if (abortName != null && !abortName.isEmpty()) {
                    abort = findMethod(cls, abortName);
                    cachedAgenticAbort = abort;
                }
            }
            if (abort != null) {
                abort.invoke(agentic);
                return true;
            }
            return invokeTrigger(agentic);
        } catch (Throwable err) {
            logWarningSafely("Failed to abort Rambler session from spacebar cancel gesture", err);
            return false;
        }
    }

    private static Field findField(Class<?> cls, String name) {
        if (cls == null || name == null || name.isEmpty()) {
            return null;
        }
        Class<?> cursor = cls;
        while (cursor != null && cursor != Object.class) {
            try {
                Field f = cursor.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                cursor = cursor.getSuperclass();
            }
        }
        return null;
    }

    private static Method findMethod(Class<?> cls, String name) {
        if (cls == null || name == null || name.isEmpty()) {
            return null;
        }
        Class<?> cursor = cls;
        while (cursor != null && cursor != Object.class) {
            try {
                Method m = cursor.getDeclaredMethod(name);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
                cursor = cursor.getSuperclass();
            }
        }
        return null;
    }

    /**
     * Prevents GboardSamsung's {@code GboardSpacebarGestureRuntime} 300ms cursor-control veil timer
     * (which is also pulled in by GboardSamsung's Cursor Magnifier and Shift Case Cycling patches
     * even when Samsung Spacebar Gestures is excluded) from hijacking Spacebar long-press while
     * Rambler's Hold-spacebar-to-dictate setting is enabled.
     *
     * <p>Cancels only {@code pendingLongPress} on {@code ACTION_DOWN} so Shift Case Cycling and
     * quick horizontal spacebar language swipes keep working. Once Rambler actually triggers,
     * {@link #resetSamsungSpacebarRuntime} clears {@code SPACE_TRACKING} so directional hold
     * gestures (slide up to lock, left to cancel, right to pause) are never intercepted.</p>
     */
    private static void suppressSamsungSpacebarLongPressOnDown(ViewGroup keyboardView) {
        if (samsungSpacebarResolved && cachedSamsungSpacebarClass == null) {
            return;
        }
        try {
            Context ctx = resolveContext(null);
            if (ctx == null && keyboardView != null) {
                ctx = keyboardView.getContext();
                seedAppContext(ctx);
            }
            if (ctx == null
                    || !RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(ctx)) {
                return;
            }
            Class<?> cls = resolveSamsungSpacebarClass(keyboardView);
            if (cls == null) {
                return;
            }
            Field activeRefField = cachedSamsungActiveSessionField;
            Method cancelMethod = cachedSamsungCancelLongPressMethod;
            if (activeRefField != null && cancelMethod != null) {
                Object ref = activeRefField.get(null);
                Object session = (ref instanceof WeakReference<?>)
                        ? ((WeakReference<?>) ref).get()
                        : null;
                if (session != null) {
                    cancelMethod.invoke(null, session);
                }
                return;
            }
            Method resetMethod = cachedSamsungResetMethod;
            if (resetMethod != null) {
                resetMethod.invoke(null);
            }
        } catch (Throwable err) {
            logWarningSafely("Failed to suppress Samsung spacebar long-press timer", err);
        }
    }

    private static void resetSamsungSpacebarRuntime(Object classLoaderHint) {
        if (samsungSpacebarResolved && cachedSamsungSpacebarClass == null) {
            return;
        }
        try {
            Class<?> cls = resolveSamsungSpacebarClass(classLoaderHint);
            if (cls == null) {
                return;
            }
            Method resetMethod = cachedSamsungResetMethod;
            if (resetMethod != null) {
                resetMethod.invoke(null);
            }
        } catch (Throwable err) {
            logWarningSafely("Failed to reset Samsung spacebar gesture runtime", err);
        }
    }

    private static Class<?> resolveSamsungSpacebarClass(Object classLoaderHint) {
        if (samsungSpacebarResolved) {
            return cachedSamsungSpacebarClass;
        }
        Class<?> found = null;
        String name = samsungSpacebarClassName;
        ClassLoader primary = classLoaderHint != null
                ? classLoaderHint.getClass().getClassLoader()
                : null;
        if (primary != null) {
            try {
                found = Class.forName(name, false, primary);
            } catch (Throwable ignored) {
                // Fall back to our own classloader below.
            }
        }
        if (found == null) {
            try {
                found = Class.forName(name, false, RamblerSpacebarTrigger.class.getClassLoader());
            } catch (Throwable ignored) {
                // Not running alongside GboardSamsung's spacebar gesture runtime.
            }
        }
        if (found != null) {
            cachedSamsungActiveSessionField = findField(found, "activeSessionRef");
            Method cancel = null;
            for (Method m : found.getDeclaredMethods()) {
                if ("cancelPendingLongPress".equals(m.getName())
                        && m.getParameterTypes().length == 1) {
                    m.setAccessible(true);
                    cancel = m;
                    break;
                }
            }
            cachedSamsungCancelLongPressMethod = cancel;
            cachedSamsungResetMethod = findMethod(found, "reset");
        }
        cachedSamsungSpacebarClass = found;
        samsungSpacebarResolved = true;
        return found;
    }

    private static void logWarningSafely(String message, Throwable err) {
        try {
            RamblerLog.w(TAG, message, err);
        } catch (Throwable ignored) {
            // Never propagate logging errors on Gboard's hot input-event path.
        }
    }
}
