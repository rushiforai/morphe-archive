package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

/**
 * Intercepts Spacebar long-press events inside Gboard's {@code LanguagePickerExtension} and
 * triggers {@code AgenticDictationExtension} (Rambler start/stop) directly under the user's thumb,
 * supporting Smart Hybrid, Hold-to-Talk, and Toggle modes.
 */
public final class RamblerSpacebarTrigger {
    private static final String TAG = "RamblerEnhancements";
    private static final String MODULE_MANAGER_CLASS =
            "com.google.android.libraries.inputmethod.module.ModuleManager";
    public static final int KEYCODE_SHOW_SYSTEM_IME_PICKER = -10022;
    public static final int KEYCODE_SWITCH_KEYBOARD = -10004;
    public static final int KEYCODE_SWITCH_KEYBOARD_WITH_PAYLOAD = -10104;
    public static final String DATA_SPACE = "space";
    public static final String DATA_FREE_CURSOR = "free_cursor";
    private static final String ACTION_LONG_PRESS = "LONG_PRESS";
    public static final long HYBRID_HOLD_THRESHOLD_MS = 600L;
    private static final long HOLD_CANCEL_TRANSITION_GRACE_MS = HYBRID_HOLD_THRESHOLD_MS;
    private static final long HOLD_ASYNC_STOP_WINDOW_MS = 400L;
    private static final long HOLD_ASYNC_STOP_RECHECK_DELAY_MS = 200L;

    interface Clock {
        long elapsedRealtime();
    }

    private static final Clock SYSTEM_CLOCK = SystemClock::elapsedRealtime;
    private static final Object REFLECTION_LOCK = new Object();
    private static final AtomicInteger PENDING_TRIGGER_GENERATION = new AtomicInteger(0);

    private static volatile Clock clock = SYSTEM_CLOCK;
    private static volatile WeakReference<Object> agenticExtensionRef;
    private static volatile WeakReference<Context> appContextRef;
    private static volatile Handler cachedMainHandler;

    private static volatile boolean pendingHoldRelease;
    private static volatile long pendingTriggerElapsedMs;
    private static volatile int activeTouchPointerId = MotionEvent.INVALID_POINTER_ID;
    private static volatile int holdPointerId = MotionEvent.INVALID_POINTER_ID;

    private static final class CacheSlot<T> {
        private static final class Entry<T> {
            final Class<?> cls;
            final T val;
            Entry(Class<?> cls, T val) { this.cls = cls; this.val = val; }
        }

        private volatile Entry<T> entry;

        T get(Class<?> target, Function<Class<?>, T> builder) {
            Entry<T> cur = entry;
            if (cur != null && cur.cls == target) return cur.val;
            synchronized (REFLECTION_LOCK) {
                cur = entry;
                if (cur != null && cur.cls == target) return cur.val;
                T built = builder.apply(target);
                entry = new Entry<>(target, built);
                return built;
            }
        }

        void clear() { entry = null; }
    }

    private static final class EventCache {
        final Method getKeyData;
        final Field actionField;
        EventCache(Class<?> cls) {
            this.getKeyData = findMethod(cls, RamblerDynamicConfig.SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD);
            this.actionField = findField(cls, RamblerDynamicConfig.SPACEBAR_LP_EVENT_ACTION_FIELD);
        }
    }

    private static final class KeyDataCache {
        final Field codeField, dataField;
        KeyDataCache(Class<?> cls) {
            this.codeField = findField(cls, RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_CODE_FIELD);
            this.dataField = findField(cls, RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD);
        }
    }

    private static final class AgenticCache {
        final Field contextField, uiManagerField;
        final Method isActive, trigger;
        AgenticCache(Class<?> cls) {
            this.contextField = findField(cls, RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD);
            this.isActive = findMethod(cls, RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD);
            this.trigger = findMethod(cls, RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD);
            this.uiManagerField = findField(cls, RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD);
        }
    }

    private static final CacheSlot<EventCache> EVENT_CACHE = new CacheSlot<>();
    private static final CacheSlot<KeyDataCache> KEY_DATA_CACHE = new CacheSlot<>();
    private static final CacheSlot<Method> LANG_PICKER_GET_CONTEXT = new CacheSlot<>();
    private static final CacheSlot<AgenticCache> AGENTIC_CACHE = new CacheSlot<>();
    private static final CacheSlot<Method> UI_MANAGER_GET_STATE = new CacheSlot<>();

    private RamblerSpacebarTrigger() {}

    static void setClockForTesting(Clock testClock) {
        clock = testClock == null ? SYSTEM_CLOCK : testClock;
    }

    public static void resetForTesting() {
        clock = SYSTEM_CLOCK;
        agenticExtensionRef = null;
        appContextRef = null;
        pendingHoldRelease = false;
        pendingTriggerElapsedMs = 0L;
        activeTouchPointerId = MotionEvent.INVALID_POINTER_ID;
        holdPointerId = MotionEvent.INVALID_POINTER_ID;
        PENDING_TRIGGER_GENERATION.set(0);
        synchronized (REFLECTION_LOCK) {
            EVENT_CACHE.clear();
            KEY_DATA_CACHE.clear();
            LANG_PICKER_GET_CONTEXT.clear();
            AGENTIC_CACHE.clear();
            UI_MANAGER_GET_STATE.clear();
        }
    }

    /** Captures the live {@code AgenticDictationExtension} instance at constructor exit. */
    public static void onAgenticExtensionCreated(Object extension) {
        if (extension == null) return;
        try {
            agenticExtensionRef = new WeakReference<>(extension);
            seedAppContext(readAgenticContext(extension));
        } catch (Throwable err) {
            logWarningSafely("Failed to capture AgenticDictationExtension for spacebar trigger", err);
        }
    }

    /** Toggles Rambler dictation via the captured or ModuleManager-loaded extension. */
    public static boolean toggleRamblerDictation(Context context) {
        try {
            Object agentic = resolveActiveAgentic(context);
            return agentic != null && invokeTrigger(agentic);
        } catch (Throwable err) {
            logWarningSafely("Failed to toggle Rambler dictation", err);
            return false;
        }
    }

    /** Returns {@code true} when Rambler's UI state is actively listening or waiting for speech. */
    public static boolean isRamblerDictationActive(Context context) {
        try {
            Object agentic = resolveActiveAgentic(context);
            return agentic != null && isActivelyListeningState(readAgenticUiStateName(agentic));
        } catch (Throwable err) {
            logWarningSafely("Failed to inspect Rambler dictation active state", err);
            return false;
        }
    }

    /** Clears {@code NO_IME_PICKER} so single-language keyboards dispatch Spacebar long-press. */
    public static boolean shouldClearNoImePickerState(Object langPickerExt) {
        try {
            Context ctx = resolveContext(langPickerExt);
            return ctx != null && RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(ctx);
        } catch (Throwable err) {
            logWarningSafely("Failed to check spacebar long-press initial state override", err);
            return false;
        }
    }

    /** Handles Spacebar long-press events inside {@code LanguagePickerExtension.consumeEvent}. */
    public static boolean maybeHandleSpaceLongPress(Object langPickerExt, Object event) {
        if (langPickerExt == null || event == null) return false;
        try {
            Object keyData = readKeyData(event);
            Integer keyCodeObj = keyData == null ? null : readKeyCode(keyData);
            if (keyCodeObj == null) return false;
            int keyCode = keyCodeObj;
            Object data = readKeyDataPayload(keyData);

            // Prevent slight thumb drift during an active Spacebar hold from switching to FreeCursorKeyboard.
            if (pendingHoldRelease && keyCode == KEYCODE_SWITCH_KEYBOARD_WITH_PAYLOAD
                    && isFreeCursorPayload(data)) {
                Context holdCtx = resolveContext(langPickerExt);
                if (holdCtx != null && RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(holdCtx)) {
                    return true;
                }
            }

            boolean isStockSpace = keyCode == KEYCODE_SHOW_SYSTEM_IME_PICKER && DATA_SPACE.equals(data);
            boolean isTrackpadSpace = keyCode == KEYCODE_SWITCH_KEYBOARD
                    && DATA_FREE_CURSOR.equals(data) && isLongPressAction(event);
            if (!isStockSpace && !isTrackpadSpace) return false;

            Context ctx = resolveContext(langPickerExt);
            if (ctx == null || !RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(ctx)) {
                return false;
            }
            seedAppContext(ctx);

            if (RamblerEnhancementsSettings.isOfflineVoiceMode(ctx)) {
                boolean wasActive = RamblerOfflineVoiceController.isSessionActive();
                InputMethodService liveIms = RamblerVoiceOrbRuntime.getActiveInputMethodService();
                if (liveIms != null) {
                    RamblerOfflineVoiceController.toggleOrStart(ctx, liveIms);
                } else {
                    RamblerOfflineVoiceController.toggleOrStartFromMic(ctx);
                }
                String mode = RamblerEnhancementsSettings.readSpacebarLongPressMode(ctx);
                PENDING_TRIGGER_GENERATION.incrementAndGet();
                if (!wasActive && RamblerOfflineVoiceController.isSessionActive()
                        && !RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE.equals(mode)) {
                    pendingTriggerElapsedMs = clock.elapsedRealtime();
                    holdPointerId = activeTouchPointerId;
                    pendingHoldRelease = true;
                } else {
                    pendingHoldRelease = false;
                    holdPointerId = MotionEvent.INVALID_POINTER_ID;
                }
                return true;
            }
            // Optional Direct Bangladeshi Audio ASR override (OFF by default).
            if (RamblerEnhancementsSettings.readDirectAsrEnabled(ctx)) {
                InputMethodService liveIms = RamblerVoiceOrbRuntime.getActiveInputMethodService();
                if (liveIms != null) {
                    RamblerDirectAsrController.toggleOrStart(
                            ctx, liveIms, RamblerEnhancementsSettings.buildDirectAsrControllerConfig(ctx));
                }
                pendingHoldRelease = false;
                holdPointerId = MotionEvent.INVALID_POINTER_ID;
                return true;
            }

            Object agentic = resolveAgenticExtension(ctx);
            if (agentic == null || !invokeIsActive(agentic)) return false;

            String stateBefore = readAgenticUiStateName(agentic);
            boolean handled = invokeTrigger(agentic);
            if (handled) {
                boolean startedNew = !isActivelyListeningState(stateBefore);
                String mode = RamblerEnhancementsSettings.readSpacebarLongPressMode(ctx);
                PENDING_TRIGGER_GENERATION.incrementAndGet();
                if (startedNew && !RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE.equals(mode)) {
                    pendingTriggerElapsedMs = clock.elapsedRealtime();
                    holdPointerId = activeTouchPointerId;
                    pendingHoldRelease = true;
                } else {
                    pendingHoldRelease = false;
                    holdPointerId = MotionEvent.INVALID_POINTER_ID;
                }
            }
            return handled;
        } catch (Throwable err) {
            logWarningSafely("Failed to handle spacebar long-press Rambler trigger", err);
            return false;
        }
    }

    /** Returns {@code true} while a Spacebar long-press Hold-to-Talk session is awaiting release. */
    public static boolean isHoldSessionActive() { return pendingHoldRelease; }

    /** Touch observer at entry of {@code SoftKeyboardView.dispatchTouchEvent(MotionEvent)}. */
    public static void onKeyboardTouchEvent(MotionEvent event) {
        if (event == null) return;
        try {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                activeTouchPointerId = event.getPointerCount() > 0
                        ? event.getPointerId(0) : MotionEvent.INVALID_POINTER_ID;
                if (pendingHoldRelease) {
                    PENDING_TRIGGER_GENERATION.incrementAndGet();
                    pendingHoldRelease = false;
                    holdPointerId = MotionEvent.INVALID_POINTER_ID;
                }
                return;
            }
            if (!pendingHoldRelease) {
                if (action == MotionEvent.ACTION_POINTER_DOWN) {
                    int idx = event.getActionIndex();
                    if (idx >= 0 && idx < event.getPointerCount()) {
                        activeTouchPointerId = event.getPointerId(idx);
                    }
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    activeTouchPointerId = MotionEvent.INVALID_POINTER_ID;
                }
                return;
            }
            if (action == MotionEvent.ACTION_POINTER_UP) {
                int idx = event.getActionIndex();
                int lifted = (idx >= 0 && idx < event.getPointerCount())
                        ? event.getPointerId(idx) : MotionEvent.INVALID_POINTER_ID;
                if (holdPointerId != MotionEvent.INVALID_POINTER_ID && lifted != holdPointerId) return;
            } else if (action != MotionEvent.ACTION_UP && action != MotionEvent.ACTION_CANCEL) {
                return;
            }

            boolean isCancel = action == MotionEvent.ACTION_CANCEL;
            long triggerElapsed = pendingTriggerElapsedMs;
            int generation = PENDING_TRIGGER_GENERATION.get();
            pendingHoldRelease = false;
            holdPointerId = MotionEvent.INVALID_POINTER_ID;
            if (action == MotionEvent.ACTION_UP || isCancel) {
                activeTouchPointerId = MotionEvent.INVALID_POINTER_ID;
            }

            Context ctx = resolveContext(null);
            if (ctx == null || !RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(ctx)) {
                return;
            }
            String mode = RamblerEnhancementsSettings.readSpacebarLongPressMode(ctx);
            if (RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE.equals(mode)) return;

            long heldMs = Math.max(0L, clock.elapsedRealtime() - triggerElapsed);
            if (isCancel && heldMs < HOLD_CANCEL_TRANSITION_GRACE_MS) {
                // Ignore synthetic ACTION_CANCEL while transitioning into the Rambler overlay.
                PENDING_TRIGGER_GENERATION.incrementAndGet();
                return;
            }
            if (RamblerEnhancementsSettings.SPACEBAR_MODE_HYBRID.equals(mode)
                    && heldMs < HYBRID_HOLD_THRESHOLD_MS) {
                return;
            }

            if (RamblerEnhancementsSettings.isOfflineVoiceMode(ctx)) {
                if (RamblerOfflineVoiceController.isSessionActive()) {
                    RamblerOfflineVoiceController.finishActive();
                }
                return;
            }

            Object agentic = resolveAgenticExtension(ctx);
            if (agentic == null || !invokeIsActive(agentic)) return;
            String stateNow = readAgenticUiStateName(agentic);
            if (isActivelyListeningState(stateNow)) {
                invokeTrigger(agentic);
            } else if (!isCancel
                    && RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD.equals(mode)
                    && isIdlingState(stateNow)
                    && heldMs < HOLD_ASYNC_STOP_WINDOW_MS) {
                scheduleDeferredHoldStop(agentic, generation);
            }
        } catch (Throwable err) {
            logWarningSafely("Failed to handle spacebar release for Rambler", err);
        }
    }

    private static Object resolveActiveAgentic(Context context) throws Throwable {
        if (context != null) seedAppContext(context);
        Object agentic = resolveAgenticExtension(context != null ? context : resolveContext(null));
        return (agentic != null && invokeIsActive(agentic)) ? agentic : null;
    }

    private static Handler mainHandler(Looper mainLooper) {
        Handler h = cachedMainHandler;
        if (h == null || h.getLooper() != mainLooper) {
            h = new Handler(mainLooper);
            cachedMainHandler = h;
        }
        return h;
    }

    private static void scheduleDeferredHoldStop(Object agentic, int generation) {
        try {
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper == null) return;
            mainHandler(mainLooper).postDelayed(() -> {
                try {
                    if (PENDING_TRIGGER_GENERATION.get() != generation || !invokeIsActive(agentic)) return;
                    if (isActivelyListeningState(readAgenticUiStateName(agentic))) invokeTrigger(agentic);
                } catch (Throwable err) {
                    logWarningSafely("Deferred spacebar hold stop failed", err);
                }
            }, HOLD_ASYNC_STOP_RECHECK_DELAY_MS);
        } catch (Throwable ignored) {}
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
            appContextRef = new WeakReference<>(app != null ? app : ctx);
        }
    }

    private static Object resolveAgenticExtension(Context context) {
        WeakReference<Object> ref = agenticExtensionRef;
        Object existing = ref == null ? null : ref.get();
        if (existing != null) return existing;
        String agenticClassName = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS;
        if (context == null || agenticClassName == null || agenticClassName.isEmpty()) return null;
        try {
            ClassLoader loader = context.getClassLoader();
            if (loader == null) loader = RamblerSpacebarTrigger.class.getClassLoader();
            Class<?> mmClass = Class.forName(MODULE_MANAGER_CLASS, false, loader);
            Class<?> agenticClass = Class.forName(agenticClassName, false, loader);
            Object moduleManager = mmClass.getMethod("getInstance", Context.class).invoke(null, context);
            if (moduleManager == null) return null;
            Method loadModule = mmClass.getMethod(RamblerDynamicConfig.MODULE_LOAD_METHOD, Class.class);
            Object loaded = loadModule.invoke(moduleManager, agenticClass);
            if (loaded == null) {
                for (Class<?> iface : agenticClass.getInterfaces()) {
                    try {
                        Object candidate = loadModule.invoke(moduleManager, iface);
                        if (agenticClass.isInstance(candidate)) {
                            loaded = candidate;
                            break;
                        }
                    } catch (Throwable ignored) {}
                }
            }
            if (loaded != null) agenticExtensionRef = new WeakReference<>(loaded);
            return loaded;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Context resolveContext(Object langPickerExt) {
        if (langPickerExt != null) {
            try {
                Method getter = LANG_PICKER_GET_CONTEXT.get(
                        langPickerExt.getClass(),
                        c -> findMethod(c, RamblerDynamicConfig.SPACEBAR_LP_EXT_GET_CONTEXT_METHOD));
                if (getter != null && getter.invoke(langPickerExt) instanceof Context ctx) return ctx;
            } catch (Throwable ignored) {}
        }
        WeakReference<Context> ref = appContextRef;
        return ref == null ? null : ref.get();
    }

    private static Context readAgenticContext(Object extension) {
        try {
            Field f = AGENTIC_CACHE.get(extension.getClass(), AgenticCache::new).contextField;
            if (f != null && f.get(extension) instanceof Context ctx) return ctx;
        } catch (Throwable ignored) {}
        return null;
    }

    private static String readAgenticUiStateName(Object agentic) {
        try {
            Field uiField = AGENTIC_CACHE.get(agentic.getClass(), AgenticCache::new).uiManagerField;
            Object uiMgr = uiField == null ? null : uiField.get(agentic);
            if (uiMgr == null) return null;
            Method getState = UI_MANAGER_GET_STATE.get(
                    uiMgr.getClass(),
                    c -> findMethod(c, RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD));
            return getState == null ? null : enumOrString(getState.invoke(uiMgr));
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String enumOrString(Object raw) {
        if (raw instanceof Enum<?> e) return e.name();
        return raw == null ? null : raw.toString();
    }

    private static Object readKeyData(Object event) throws Throwable {
        Method m = EVENT_CACHE.get(event.getClass(), EventCache::new).getKeyData;
        return m == null ? null : m.invoke(event);
    }

    private static boolean isLongPressAction(Object event) {
        try {
            Field f = EVENT_CACHE.get(event.getClass(), EventCache::new).actionField;
            return f != null && ACTION_LONG_PRESS.equals(enumOrString(f.get(event)));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isFreeCursorPayload(Object data) {
        if (DATA_FREE_CURSOR.equals(data)) return true;
        if (data == null) return false;
        try {
            String text = data.toString();
            return text != null && text.contains(DATA_FREE_CURSOR);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Integer readKeyCode(Object keyData) throws Throwable {
        Field f = KEY_DATA_CACHE.get(keyData.getClass(), KeyDataCache::new).codeField;
        return (f != null && f.get(keyData) instanceof Integer i) ? i : null;
    }

    private static Object readKeyDataPayload(Object keyData) throws Throwable {
        Field f = KEY_DATA_CACHE.get(keyData.getClass(), KeyDataCache::new).dataField;
        return f == null ? null : f.get(keyData);
    }

    private static boolean invokeIsActive(Object agentic) throws Throwable {
        Method m = AGENTIC_CACHE.get(agentic.getClass(), AgenticCache::new).isActive;
        return m != null && Boolean.TRUE.equals(m.invoke(agentic));
    }

    private static boolean invokeTrigger(Object agentic) throws Throwable {
        Method m = AGENTIC_CACHE.get(agentic.getClass(), AgenticCache::new).trigger;
        return m != null && Boolean.TRUE.equals(m.invoke(agentic));
    }

    private static Field findField(Class<?> cls, String name) {
        if (cls == null || name == null || name.isEmpty()) return null;
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {}
        }
        return null;
    }

    private static Method findMethod(Class<?> cls, String name) {
        if (cls == null || name == null || name.isEmpty()) return null;
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {}
        }
        return null;
    }

    private static void logWarningSafely(String message, Throwable err) {
        try { Log.w(TAG, message, err); } catch (Throwable ignored) {}
    }
}
