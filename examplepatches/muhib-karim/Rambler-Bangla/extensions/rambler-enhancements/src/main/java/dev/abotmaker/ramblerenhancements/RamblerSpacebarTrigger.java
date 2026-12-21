package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerEnhancementsSettings.*;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.*;
import android.view.MotionEvent;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Intercepts Spacebar long-press events inside Gboard's {@code LanguagePickerExtension} and
 * triggers {@code AgenticDictationExtension} (Rambler start/stop) directly under the user's thumb,
 * supporting Smart Hybrid, Hold-to-Talk, and Toggle modes.
 */
public final class RamblerSpacebarTrigger {
    private static final String MODULE_MANAGER_CLASS = "com.google.android.libraries.inputmethod.module.ModuleManager";
    public static final int KEYCODE_SHOW_SYSTEM_IME_PICKER = -10022,
            KEYCODE_SWITCH_KEYBOARD = -10004, KEYCODE_SWITCH_KEYBOARD_WITH_PAYLOAD = -10104;
    public static final String DATA_SPACE = "space", DATA_FREE_CURSOR = "free_cursor";
    private static final String ACTION_LONG_PRESS = "LONG_PRESS";
    public static final long HYBRID_HOLD_THRESHOLD_MS = 600L;
    private static final long HOLD_CANCEL_TRANSITION_GRACE_MS = HYBRID_HOLD_THRESHOLD_MS,
            HOLD_ASYNC_STOP_WINDOW_MS = 400L, HOLD_ASYNC_STOP_RECHECK_DELAY_MS = 200L;

    interface Clock { long elapsedRealtime(); }

    private static final Clock SYSTEM_CLOCK = SystemClock::elapsedRealtime;
    private static final AtomicInteger PENDING_TRIGGER_GENERATION = new AtomicInteger(0);

    private static volatile Clock clock = SYSTEM_CLOCK;
    private static volatile WeakReference<Object> agenticExtensionRef;
    private static volatile WeakReference<Context> appContextRef;
    private static volatile boolean pendingHoldRelease;
    private static volatile long pendingTriggerElapsedMs;
    private static volatile int activeTouchPointerId = MotionEvent.INVALID_POINTER_ID;
    private static volatile int holdPointerId = MotionEvent.INVALID_POINTER_ID;

    private RamblerSpacebarTrigger() {}

    static void setClockForTesting(Clock testClock) { clock = testClock == null ? SYSTEM_CLOCK : testClock; }

    public static void resetForTesting() {
        clock = SYSTEM_CLOCK;
        agenticExtensionRef = null;
        appContextRef = null;
        pendingHoldRelease = false;
        pendingTriggerElapsedMs = 0L;
        activeTouchPointerId = holdPointerId = MotionEvent.INVALID_POINTER_ID;
        PENDING_TRIGGER_GENERATION.set(0);
        RamblerReflect.clearCache();
    }

    public static void onAgenticExtensionCreated(Object extension) {
        if (extension == null) return;
        try {
            agenticExtensionRef = new WeakReference<>(extension);
            seedAppContext(RamblerReflect.getField(extension, RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD) instanceof Context ctx ? ctx : null);
        } catch (Throwable err) {
            warn("Failed to capture AgenticDictationExtension for spacebar trigger", err);
        }
    }

    public static boolean toggleRamblerDictation(Context context) {
        try {
            Object agentic = resolveActiveAgentic(context);
            return agentic != null && invokeAgenticBool(agentic, RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD);
        } catch (Throwable err) {
            warn("Failed to toggle Rambler dictation", err);
            return false;
        }
    }

    public static boolean isRamblerDictationActive(Context context) {
        try {
            Object agentic = resolveActiveAgentic(context);
            return agentic != null && isActivelyListeningState(readAgenticUiStateName(agentic));
        } catch (Throwable err) {
            warn("Failed to inspect Rambler dictation active state", err);
            return false;
        }
    }

    static boolean isActiveRamblerSessionFast() {
        WeakReference<Object> ref = agenticExtensionRef;
        Object agentic = ref == null ? null : ref.get();
        if (agentic == null) return false;
        try {
            if (!invokeAgenticBool(agentic, RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD)) return false;
            String state = readAgenticUiStateName(agentic);
            return isActivelyListeningState(state) || "PROCESSING".equals(state);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean shouldClearNoImePickerState(Object langPickerExt) {
        try {
            Context ctx = resolveContext(langPickerExt);
            return ctx != null && readSpacebarLongPressRamblerEnabled(ctx);
        } catch (Throwable err) {
            warn("Failed to check spacebar long-press initial state override", err);
            return false;
        }
    }

    public static boolean maybeHandleSpaceLongPress(Object langPickerExt, Object event) {
        if (langPickerExt == null || event == null) return false;
        try {
            Object keyData = RamblerReflect.invoke(event, RamblerDynamicConfig.SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD);
            Object rawCode = keyData == null ? null : RamblerReflect.getField(keyData, RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_CODE_FIELD);
            if (!(rawCode instanceof Integer keyCode)) return false;
            Object data = RamblerReflect.getField(keyData, RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD);

            if (pendingHoldRelease && keyCode == KEYCODE_SWITCH_KEYBOARD_WITH_PAYLOAD && isFreeCursorPayload(data)) {
                Context holdCtx = resolveContext(langPickerExt);
                if (holdCtx != null && readSpacebarLongPressRamblerEnabled(holdCtx)) return true;
            }
            boolean isStockSpace = keyCode == KEYCODE_SHOW_SYSTEM_IME_PICKER && DATA_SPACE.equals(data);
            boolean isTrackpadSpace = keyCode == KEYCODE_SWITCH_KEYBOARD && DATA_FREE_CURSOR.equals(data)
                    && ACTION_LONG_PRESS.equals(enumOrString(RamblerReflect.getField(event, RamblerDynamicConfig.SPACEBAR_LP_EVENT_ACTION_FIELD)));
            if (!isStockSpace && !isTrackpadSpace) return false;

            Context ctx = resolveContext(langPickerExt);
            if (ctx == null || !readSpacebarLongPressRamblerEnabled(ctx)) return false;
            seedAppContext(ctx);

            if (isOfflineVoiceMode(ctx)) {
                boolean wasActive = RamblerOfflineVoiceController.isSessionActive();
                InputMethodService liveIms = RamblerVoiceOrbRuntime.getActiveInputMethodService();
                if (liveIms != null) RamblerOfflineVoiceController.toggleOrStart(ctx, liveIms);
                else RamblerOfflineVoiceController.toggleOrStartFromMic(ctx);
                updateHoldState(ctx, !wasActive && RamblerOfflineVoiceController.isSessionActive());
                return true;
            }
            if (readDirectAsrEnabled(ctx)) {
                InputMethodService liveIms = RamblerVoiceOrbRuntime.getActiveInputMethodService();
                if (liveIms != null) {
                    RamblerDirectAsrController.toggleOrStart(ctx, liveIms, buildDirectAsrControllerConfig(ctx));
                }
                clearHoldState();
                return true;
            }
            Object agentic = resolveAgenticExtension(ctx);
            if (agentic == null || !invokeAgenticBool(agentic, RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD)) return false;
            String stateBefore = readAgenticUiStateName(agentic);
            boolean handled = invokeAgenticBool(agentic, RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD);
            if (handled) updateHoldState(ctx, !isActivelyListeningState(stateBefore));
            return handled;
        } catch (Throwable err) {
            warn("Failed to handle spacebar long-press Rambler trigger", err);
            return false;
        }
    }

    private static void updateHoldState(Context ctx, boolean startedNew) {
        PENDING_TRIGGER_GENERATION.incrementAndGet();
        if (startedNew && !SPACEBAR_MODE_TOGGLE.equals(readSpacebarLongPressMode(ctx))) {
            pendingTriggerElapsedMs = clock.elapsedRealtime();
            holdPointerId = activeTouchPointerId;
            pendingHoldRelease = true;
        } else {
            clearHoldState();
        }
    }

    private static void clearHoldState() {
        pendingHoldRelease = false;
        holdPointerId = MotionEvent.INVALID_POINTER_ID;
    }

    public static boolean isHoldSessionActive() { return pendingHoldRelease; }

    public static void onKeyboardTouchEvent(MotionEvent event) {
        if (event == null) return;
        try {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                activeTouchPointerId = event.getPointerCount() > 0 ? event.getPointerId(0) : MotionEvent.INVALID_POINTER_ID;
                if (pendingHoldRelease) {
                    PENDING_TRIGGER_GENERATION.incrementAndGet();
                    clearHoldState();
                }
                return;
            }
            if (!pendingHoldRelease) {
                if (action == MotionEvent.ACTION_POINTER_DOWN) {
                    int idx = event.getActionIndex();
                    if (idx >= 0 && idx < event.getPointerCount()) activeTouchPointerId = event.getPointerId(idx);
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    activeTouchPointerId = MotionEvent.INVALID_POINTER_ID;
                }
                return;
            }
            if (action == MotionEvent.ACTION_POINTER_UP) {
                int idx = event.getActionIndex();
                int lifted = (idx >= 0 && idx < event.getPointerCount()) ? event.getPointerId(idx) : MotionEvent.INVALID_POINTER_ID;
                if (holdPointerId != MotionEvent.INVALID_POINTER_ID && lifted != holdPointerId) return;
            } else if (action != MotionEvent.ACTION_UP && action != MotionEvent.ACTION_CANCEL) return;

            boolean isCancel = action == MotionEvent.ACTION_CANCEL;
            long triggerElapsed = pendingTriggerElapsedMs;
            int generation = PENDING_TRIGGER_GENERATION.get();
            clearHoldState();
            if (action == MotionEvent.ACTION_UP || isCancel) activeTouchPointerId = MotionEvent.INVALID_POINTER_ID;

            Context ctx = resolveContext(null);
            if (ctx == null || !readSpacebarLongPressRamblerEnabled(ctx)) return;
            String mode = readSpacebarLongPressMode(ctx);
            if (SPACEBAR_MODE_TOGGLE.equals(mode)) return;

            long heldMs = Math.max(0L, clock.elapsedRealtime() - triggerElapsed);
            if (isOfflineVoiceMode(ctx)) {
                if (isCancel) {
                    if (RamblerVoiceOrbRuntime.isFloatingModeActive() && heldMs < HOLD_CANCEL_TRANSITION_GRACE_MS) {
                        PENDING_TRIGGER_GENERATION.incrementAndGet();
                        return;
                    }
                    if (RamblerOfflineVoiceController.isSessionActive()) RamblerOfflineVoiceController.cancelActive();
                    return;
                }
                if (SPACEBAR_MODE_HYBRID.equals(mode) && heldMs < HYBRID_HOLD_THRESHOLD_MS) return;
                if (RamblerOfflineVoiceController.isSessionActive()) RamblerOfflineVoiceController.finishActive();
                return;
            }
            if (isCancel && heldMs < HOLD_CANCEL_TRANSITION_GRACE_MS) {
                PENDING_TRIGGER_GENERATION.incrementAndGet();
                return;
            }
            if (SPACEBAR_MODE_HYBRID.equals(mode) && heldMs < HYBRID_HOLD_THRESHOLD_MS) return;

            Object agentic = resolveAgenticExtension(ctx);
            if (agentic == null || !invokeAgenticBool(agentic, RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD)) return;
            String stateNow = readAgenticUiStateName(agentic);
            if (isActivelyListeningState(stateNow)) {
                invokeAgenticBool(agentic, RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD);
            } else if (!isCancel && SPACEBAR_MODE_HOLD.equals(mode)
                    && isIdlingState(stateNow) && heldMs < HOLD_ASYNC_STOP_WINDOW_MS) {
                scheduleDeferredHoldStop(agentic, generation);
            }
        } catch (Throwable err) {
            warn("Failed to handle spacebar release for Rambler", err);
        }
    }

    private static Object resolveActiveAgentic(Context context) {
        if (context != null) seedAppContext(context);
        Object agentic = resolveAgenticExtension(context != null ? context : resolveContext(null));
        return (agentic != null && invokeAgenticBool(agentic, RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD)) ? agentic : null;
    }

    private static void scheduleDeferredHoldStop(Object agentic, int generation) {
        try {
            if (Looper.getMainLooper() == null) return;
            postMainDelayed(() -> {
                try {
                    if (PENDING_TRIGGER_GENERATION.get() != generation
                            || !invokeAgenticBool(agentic, RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD)) return;
                    if (isActivelyListeningState(readAgenticUiStateName(agentic))) {
                        invokeAgenticBool(agentic, RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD);
                    }
                } catch (Throwable err) { warn("Deferred spacebar hold stop failed", err); }
            }, HOLD_ASYNC_STOP_RECHECK_DELAY_MS);
        } catch (Throwable ignored) {}
    }

    static boolean isActivelyListeningState(String stateName) { return "LISTENING".equals(stateName) || "WAITING".equals(stateName); }
    static boolean isIdlingState(String stateName) { return "IDLING".equals(stateName) || "IDLE".equals(stateName); }

    private static void seedAppContext(Context ctx) {
        if (ctx != null) {
            Context app = ctx.getApplicationContext();
            appContextRef = new WeakReference<>(app != null ? app : ctx);
        }
    }

    private static Object resolveAgenticExtension(Context context) {
        WeakReference<Object> ref = agenticExtensionRef;
        Object existing = ref == null ? null : ref.get();
        if (existing != null) return existing;
        String agenticClassName = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS;
        if (context == null || isBlank(agenticClassName)) return null;
        ClassLoader loader = context.getClassLoader();
        if (loader == null) loader = RamblerSpacebarTrigger.class.getClassLoader();
        Class<?> mmClass = RamblerReflect.classOrNull(MODULE_MANAGER_CLASS, loader);
        Class<?> agenticClass = RamblerReflect.classOrNull(agenticClassName, loader);
        Object moduleManager = mmClass == null || agenticClass == null ? null
                : RamblerReflect.invokeStatic(mmClass, "getInstance", new Class<?>[]{Context.class}, context);
        Method loadModule = moduleManager == null ? null
                : RamblerReflect.findMethod(mmClass, RamblerDynamicConfig.MODULE_LOAD_METHOD, Class.class);
        if (loadModule == null) return null;
        try {
            Object loaded = loadModule.invoke(moduleManager, agenticClass);
            if (loaded == null) {
                for (Class<?> iface : agenticClass.getInterfaces()) {
                    try {
                        Object cand = loadModule.invoke(moduleManager, iface);
                        if (agenticClass.isInstance(cand)) { loaded = cand; break; }
                    } catch (Throwable ignored) {}
                }
            }
            if (loaded != null) agenticExtensionRef = new WeakReference<>(loaded);
            return loaded;
        } catch (Throwable ignored) { return null; }
    }

    private static Context resolveContext(Object langPickerExt) {
        if (langPickerExt != null
                && RamblerReflect.invoke(langPickerExt, RamblerDynamicConfig.SPACEBAR_LP_EXT_GET_CONTEXT_METHOD) instanceof Context ctx) {
            return ctx;
        }
        WeakReference<Context> ref = appContextRef;
        return ref == null ? null : ref.get();
    }

    private static String readAgenticUiStateName(Object agentic) {
        Object uiMgr = RamblerReflect.getField(agentic, RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD);
        return uiMgr == null ? null : enumOrString(RamblerReflect.invoke(uiMgr, RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD));
    }

    private static String enumOrString(Object raw) {
        return raw instanceof Enum<?> e ? e.name() : (raw == null ? null : raw.toString());
    }

    private static boolean isFreeCursorPayload(Object data) {
        if (DATA_FREE_CURSOR.equals(data)) return true;
        if (data == null) return false;
        try { String text = data.toString(); return text != null && text.contains(DATA_FREE_CURSOR); }
        catch (Throwable ignored) { return false; }
    }

    private static boolean invokeAgenticBool(Object agentic, String methodName) {
        return Boolean.TRUE.equals(RamblerReflect.invoke(agentic, methodName));
    }
}
