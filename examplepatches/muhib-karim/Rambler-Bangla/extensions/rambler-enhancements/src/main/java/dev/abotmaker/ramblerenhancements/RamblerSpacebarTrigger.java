package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicInteger;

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

    private static final Clock SYSTEM_CLOCK = new Clock() {
        @Override
        public long elapsedRealtime() {
            return SystemClock.elapsedRealtime();
        }
    };

    private static final Object REFLECTION_LOCK = new Object();
    private static final AtomicInteger PENDING_TRIGGER_GENERATION = new AtomicInteger(0);

    private static volatile Clock clock = SYSTEM_CLOCK;
    private static volatile WeakReference<Object> agenticExtensionRef;
    private static volatile WeakReference<Context> appContextRef;

    private static volatile boolean pendingHoldRelease;
    private static volatile long pendingTriggerElapsedMs;
    private static volatile int activeTouchPointerId = MotionEvent.INVALID_POINTER_ID;
    private static volatile int holdPointerId = MotionEvent.INVALID_POINTER_ID;

    private static volatile EventCache cachedEvent;
    private static volatile KeyDataCache cachedKeyData;
    private static volatile LangPickerCache cachedLangPicker;
    private static volatile AgenticCache cachedAgentic;
    private static volatile UiManagerCache cachedUiManager;

    private static final class EventCache {
        final Class<?> cls;
        final Method getKeyData;
        final Field actionField;

        EventCache(Class<?> cls, Method getKeyData, Field actionField) {
            this.cls = cls;
            this.getKeyData = getKeyData;
            this.actionField = actionField;
        }
    }

    private static final class KeyDataCache {
        final Class<?> cls;
        final Field codeField;
        final Field dataField;

        KeyDataCache(Class<?> cls, Field codeField, Field dataField) {
            this.cls = cls;
            this.codeField = codeField;
            this.dataField = dataField;
        }
    }

    private static final class LangPickerCache {
        final Class<?> cls;
        final Method getContext;

        LangPickerCache(Class<?> cls, Method getContext) {
            this.cls = cls;
            this.getContext = getContext;
        }
    }

    private static final class AgenticCache {
        final Class<?> cls;
        final Field contextField;
        final Method isActive;
        final Method trigger;
        final Field uiManagerField;

        AgenticCache(
                Class<?> cls,
                Field contextField,
                Method isActive,
                Method trigger,
                Field uiManagerField) {
            this.cls = cls;
            this.contextField = contextField;
            this.isActive = isActive;
            this.trigger = trigger;
            this.uiManagerField = uiManagerField;
        }
    }

    private static final class UiManagerCache {
        final Class<?> cls;
        final Method getState;

        UiManagerCache(Class<?> cls, Method getState) {
            this.cls = cls;
            this.getState = getState;
        }
    }

    private RamblerSpacebarTrigger() {
    }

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
            cachedEvent = null;
            cachedKeyData = null;
            cachedLangPicker = null;
            cachedAgentic = null;
            cachedUiManager = null;
        }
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
     * Toggles Rambler dictation directly using the captured or ModuleManager-loaded
     * {@code AgenticDictationExtension} instance (used by Voice Orb tap and auto-start).
     *
     * @return {@code true} if {@code AgenticDictationExtension} accepted the toggle request.
     */
    public static boolean toggleRamblerDictation(Context context) {
        try {
            if (context != null) {
                seedAppContext(context);
            }
            Context ctx = context != null ? context : resolveContext(null);
            Object agentic = resolveAgenticExtension(ctx);
            if (agentic == null || !invokeIsActive(agentic)) {
                return false;
            }
            return invokeTrigger(agentic);
        } catch (Throwable err) {
            logWarningSafely("Failed to toggle Rambler dictation", err);
            return false;
        }
    }

    /**
     * Returns {@code true} when Rambler's UI state is actively listening or waiting for speech.
     */
    public static boolean isRamblerDictationActive(Context context) {
        try {
            if (context != null) {
                seedAppContext(context);
            }
            Context ctx = context != null ? context : resolveContext(null);
            Object agentic = resolveAgenticExtension(ctx);
            if (agentic == null || !invokeIsActive(agentic)) {
                return false;
            }
            return isActivelyListeningState(readAgenticUiStateName(agentic));
        } catch (Throwable err) {
            logWarningSafely("Failed to inspect Rambler dictation active state", err);
            return false;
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

            // Tier 4: Optional Direct Bangladeshi Audio ASR override (OFF by default).
            // When explicitly enabled, never silently fall through to stock Google Cloud Rambler
            // on sensitive/incognito fields, missing mic permission, or an active transcription.
            if (RamblerEnhancementsSettings.readDirectAsrEnabled(ctx)) {
                android.inputmethodservice.InputMethodService liveIms =
                        RamblerVoiceOrbRuntime.getActiveInputMethodService();
                if (liveIms != null) {
                    RamblerDirectAsrController.Config directCfg =
                            RamblerEnhancementsSettings.buildDirectAsrControllerConfig(ctx);
                    RamblerDirectAsrController.toggleOrStart(ctx, liveIms, directCfg);
                }
                pendingHoldRelease = false;
                holdPointerId = MotionEvent.INVALID_POINTER_ID;
                return true;
            }

            Object agentic = resolveAgenticExtension(ctx);
            if (agentic == null) {
                return false;
            }
            if (!invokeIsActive(agentic)) {
                return false;
            }

            String stateBefore = readAgenticUiStateName(agentic);
            boolean handled = invokeTrigger(agentic);
            if (handled) {
                boolean startedNewSession = !isActivelyListeningState(stateBefore);
                String mode = RamblerEnhancementsSettings.readSpacebarLongPressMode(ctx);
                PENDING_TRIGGER_GENERATION.incrementAndGet();
                if (startedNewSession
                        && !RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE.equals(mode)) {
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

    /**
     * Non-intrusive touch observer installed at entry of
     * {@code SoftKeyboardView.dispatchTouchEvent(MotionEvent)}. Tracks the active pointer on
     * {@code ACTION_DOWN} and, when armed by a Spacebar long-press start, detects thumb release
     * ({@code ACTION_UP} / matching {@code ACTION_POINTER_UP}) for Hold-to-Talk and Smart Hybrid
     * modes without blindly aborting Hold-to-Talk on synthetic {@code ACTION_CANCEL} transitions.
     */
    /** Returns {@code true} while a Spacebar long-press Hold-to-Talk session is awaiting release. */
    public static boolean isHoldSessionActive() {
        return pendingHoldRelease;
    }

    public static void onKeyboardTouchEvent(MotionEvent event) {
        if (event == null) {
            return;
        }
        try {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                activeTouchPointerId = event.getPointerCount() > 0
                        ? event.getPointerId(0)
                        : MotionEvent.INVALID_POINTER_ID;
                if (pendingHoldRelease) {
                    // A brand-new touch sequence started; invalidate deferred stops and disarm.
                    PENDING_TRIGGER_GENERATION.incrementAndGet();
                    pendingHoldRelease = false;
                    holdPointerId = MotionEvent.INVALID_POINTER_ID;
                }
                return;
            }
            if (!pendingHoldRelease) {
                if (action == MotionEvent.ACTION_POINTER_DOWN) {
                    int actionIndex = event.getActionIndex();
                    if (actionIndex >= 0 && actionIndex < event.getPointerCount()) {
                        activeTouchPointerId = event.getPointerId(actionIndex);
                    }
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    activeTouchPointerId = MotionEvent.INVALID_POINTER_ID;
                }
                return;
            }
            if (action == MotionEvent.ACTION_POINTER_UP) {
                int trackedPointer = holdPointerId;
                int actionIndex = event.getActionIndex();
                int liftedPointer = (actionIndex >= 0 && actionIndex < event.getPointerCount())
                        ? event.getPointerId(actionIndex)
                        : MotionEvent.INVALID_POINTER_ID;
                if (trackedPointer != MotionEvent.INVALID_POINTER_ID
                        && liftedPointer != trackedPointer) {
                    // Secondary finger lifted while Spacebar thumb is still held.
                    return;
                }
            } else if (action != MotionEvent.ACTION_UP && action != MotionEvent.ACTION_CANCEL) {
                return;
            }

            final boolean isCancel = action == MotionEvent.ACTION_CANCEL;
            final long triggerElapsed = pendingTriggerElapsedMs;
            final int generation = PENDING_TRIGGER_GENERATION.get();
            pendingHoldRelease = false;
            holdPointerId = MotionEvent.INVALID_POINTER_ID;
            if (action == MotionEvent.ACTION_UP || isCancel) {
                activeTouchPointerId = MotionEvent.INVALID_POINTER_ID;
            }

            Context ctx = resolveContext(null);
            if (ctx == null
                    || !RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(ctx)) {
                return;
            }
            String mode = RamblerEnhancementsSettings.readSpacebarLongPressMode(ctx);
            if (RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE.equals(mode)) {
                return;
            }
            long heldAfterTriggerMs = Math.max(0L, clock.elapsedRealtime() - triggerElapsed);
            if (isCancel && heldAfterTriggerMs < HOLD_CANCEL_TRANSITION_GRACE_MS) {
                // Gboard often dispatches a synthetic ACTION_CANCEL to SoftKeyboardView while
                // transitioning into the Rambler overlay; do not kill Hold-to-Talk mid-startup.
                PENDING_TRIGGER_GENERATION.incrementAndGet();
                return;
            }
            if (RamblerEnhancementsSettings.SPACEBAR_MODE_HYBRID.equals(mode)
                    && heldAfterTriggerMs < HYBRID_HOLD_THRESHOLD_MS) {
                // Quick release in Smart Hybrid mode -> stay hands-free.
                return;
            }

            Object agentic = resolveAgenticExtension(ctx);
            if (agentic == null || !invokeIsActive(agentic)) {
                return;
            }
            String stateNow = readAgenticUiStateName(agentic);
            if (isActivelyListeningState(stateNow)) {
                invokeTrigger(agentic);
            } else if (!isCancel
                    && RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD.equals(mode)
                    && isIdlingState(stateNow)
                    && heldAfterTriggerMs < HOLD_ASYNC_STOP_WINDOW_MS) {
                // In Hold-to-Talk mode, if the user released immediately while Gboard's async
                // onboarding check is still transitioning IDLING -> WAITING/LISTENING, re-check
                // once on the main looper and stop if listening started.
                scheduleDeferredHoldStop(agentic, generation);
            }
        } catch (Throwable err) {
            logWarningSafely("Failed to handle spacebar release for Rambler", err);
        }
    }

    private static volatile Handler cachedMainHandler;

    private static Handler mainHandler(Looper mainLooper) {
        Handler h = cachedMainHandler;
        if (h == null || h.getLooper() != mainLooper) {
            h = new Handler(mainLooper);
            cachedMainHandler = h;
        }
        return h;
    }

    private static void scheduleDeferredHoldStop(final Object agentic, final int generation) {
        try {
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper == null) {
                return;
            }
            mainHandler(mainLooper).postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (PENDING_TRIGGER_GENERATION.get() != generation) {
                            return;
                        }
                        if (!invokeIsActive(agentic)) {
                            return;
                        }
                        String state = readAgenticUiStateName(agentic);
                        if (isActivelyListeningState(state)) {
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
        if (context == null) {
            return null;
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
            AgenticCache cache = resolveAgenticCache(extension.getClass());
            if (cache.contextField != null) {
                Object val = cache.contextField.get(extension);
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
            AgenticCache cache = resolveAgenticCache(agentic.getClass());
            if (cache.uiManagerField == null) {
                return null;
            }
            Object uiMgr = cache.uiManagerField.get(agentic);
            if (uiMgr == null) {
                return null;
            }
            UiManagerCache uiCache = resolveUiManagerCache(uiMgr.getClass());
            if (uiCache.getState == null) {
                return null;
            }
            Object state = uiCache.getState.invoke(uiMgr);
            if (state instanceof Enum<?> enumState) {
                return enumState.name();
            }
            return state == null ? null : state.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static AgenticCache resolveAgenticCache(Class<?> cls) {
        AgenticCache current = cachedAgentic;
        if (current != null && current.cls == cls) {
            return current;
        }
        synchronized (REFLECTION_LOCK) {
            current = cachedAgentic;
            if (current != null && current.cls == cls) {
                return current;
            }
            AgenticCache built = new AgenticCache(
                    cls,
                    findField(cls, RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD),
                    findMethod(cls, RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD),
                    findMethod(cls, RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD),
                    findField(cls, RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD));
            cachedAgentic = built;
            return built;
        }
    }

    private static UiManagerCache resolveUiManagerCache(Class<?> cls) {
        UiManagerCache current = cachedUiManager;
        if (current != null && current.cls == cls) {
            return current;
        }
        synchronized (REFLECTION_LOCK) {
            current = cachedUiManager;
            if (current != null && current.cls == cls) {
                return current;
            }
            UiManagerCache built = new UiManagerCache(
                    cls,
                    findMethod(cls, RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD));
            cachedUiManager = built;
            return built;
        }
    }

    private static EventCache resolveEventCache(Class<?> cls) {
        EventCache current = cachedEvent;
        if (current != null && current.cls == cls) {
            return current;
        }
        synchronized (REFLECTION_LOCK) {
            current = cachedEvent;
            if (current != null && current.cls == cls) {
                return current;
            }
            EventCache built = new EventCache(
                    cls,
                    findMethod(cls, RamblerDynamicConfig.SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD),
                    findField(cls, RamblerDynamicConfig.SPACEBAR_LP_EVENT_ACTION_FIELD));
            cachedEvent = built;
            return built;
        }
    }

    private static KeyDataCache resolveKeyDataCache(Class<?> cls) {
        KeyDataCache current = cachedKeyData;
        if (current != null && current.cls == cls) {
            return current;
        }
        synchronized (REFLECTION_LOCK) {
            current = cachedKeyData;
            if (current != null && current.cls == cls) {
                return current;
            }
            KeyDataCache built = new KeyDataCache(
                    cls,
                    findField(cls, RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_CODE_FIELD),
                    findField(cls, RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD));
            cachedKeyData = built;
            return built;
        }
    }

    private static Object readKeyData(Object event) throws Throwable {
        EventCache cache = resolveEventCache(event.getClass());
        return cache.getKeyData == null ? null : cache.getKeyData.invoke(event);
    }

    private static boolean isLongPressAction(Object event) {
        try {
            EventCache cache = resolveEventCache(event.getClass());
            if (cache.actionField == null) {
                return false;
            }
            Object raw = cache.actionField.get(event);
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
        KeyDataCache cache = resolveKeyDataCache(keyData.getClass());
        if (cache.codeField == null) {
            return null;
        }
        Object raw = cache.codeField.get(keyData);
        return raw instanceof Integer i ? i : null;
    }

    private static Object readKeyDataPayload(Object keyData) throws Throwable {
        KeyDataCache cache = resolveKeyDataCache(keyData.getClass());
        return cache.dataField == null ? null : cache.dataField.get(keyData);
    }

    private static Method resolveExtGetContextMethod(Class<?> cls) {
        LangPickerCache current = cachedLangPicker;
        if (current != null && current.cls == cls) {
            return current.getContext;
        }
        synchronized (REFLECTION_LOCK) {
            current = cachedLangPicker;
            if (current != null && current.cls == cls) {
                return current.getContext;
            }
            Method getter = findMethod(
                    cls, RamblerDynamicConfig.SPACEBAR_LP_EXT_GET_CONTEXT_METHOD);
            cachedLangPicker = new LangPickerCache(cls, getter);
            return getter;
        }
    }

    private static boolean invokeIsActive(Object agentic) throws Throwable {
        AgenticCache cache = resolveAgenticCache(agentic.getClass());
        return cache.isActive != null && Boolean.TRUE.equals(cache.isActive.invoke(agentic));
    }

    private static boolean invokeTrigger(Object agentic) throws Throwable {
        AgenticCache cache = resolveAgenticCache(agentic.getClass());
        return cache.trigger != null && Boolean.TRUE.equals(cache.trigger.invoke(agentic));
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

    private static void logWarningSafely(String message, Throwable err) {
        try {
            Log.w(TAG, message, err);
        } catch (Throwable ignored) {
            // Never propagate logging errors on Gboard's hot input-event path.
        }
    }
}
