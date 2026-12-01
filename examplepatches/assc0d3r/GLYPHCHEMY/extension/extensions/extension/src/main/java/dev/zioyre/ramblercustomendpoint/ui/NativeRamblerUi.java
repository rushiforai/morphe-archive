package dev.zioyre.ramblercustomendpoint.ui;

import dev.zioyre.ramblercustomendpoint.CustomEndpointConfig;
import dev.zioyre.ramblercustomendpoint.text.EditorBridge;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Drives Gboard's own Rambler UI controller ({@code AgenticDictationUiManager}, {@code fkj} in
 * 18.5.4, reached through {@code AgenticDictationExtension.c}) for custom-endpoint dictations, so
 * the user sees the stock Rambler header (light bar, Stop and Close buttons, animations) instead
 * of our pill.
 *
 * <p>Only two Gboard methods are called, both resolved at patch time into
 * {@link CustomEndpointConfig}:</p>
 * <ul>
 *   <li>{@code setState(fkw)} ({@code fkj.x}): {@code RamblerUiManager.updateUiState(state, null)}
 *       (posted to Gboard's main executor) plus the {@code AtomicReference} that
 *       {@code fkj.h()} returns. {@code WAITING} shows the header, {@code LISTENING} /
 *       {@code PROCESSING} switch the light-bar shader (Rambler Enhancements' Hex Listening and
 *       Processing animations hook that shader), {@code IDLING} hides it.</li>
 *   <li>{@code speechLevel(int)} ({@code fkj.w}): 0–100 level, forwarded to the light bar only
 *       while the state is {@code WAITING}/{@code LISTENING}. Rambler Enhancements' waveform hook
 *       sits on the method this reaches ({@code fkt.f(I, fkl, View)}).</li>
 * </ul>
 *
 * <p>Neither call touches Google's recognizer, network stack or GboardWu's auto-stop hooks. Every
 * call is reflection-only and fails soft: a {@code false} return tells the caller to fall back to
 * the status pill.</p>
 */
public final class NativeRamblerUi {
    public static final String IDLING = "IDLING";
    public static final String WAITING = "WAITING";
    public static final String LISTENING = "LISTENING";
    public static final String PROCESSING = "PROCESSING";
    private static final String[] REQUIRED = {IDLING, WAITING, LISTENING, PROCESSING};

    private static final Object OWNER_LOCK = new Object();
    /** Feedback object currently allowed to drive the native UI (newest session wins). */
    private static WeakReference<Object> owner = new WeakReference<>(null);
    /** Last manager/state we drove, to recognize our own stale state after a crash. */
    private static WeakReference<Object> lastManager = new WeakReference<>(null);
    private static String lastState;

    private final Object manager;
    private final Method getState;
    private final Method setState;
    private final Method speechLevel;
    private final Map<String, Object> states;

    private NativeRamblerUi(Object manager, Method getState, Method setState, Method speechLevel,
            Map<String, Object> states) {
        this.manager = manager;
        this.getState = getState;
        this.setState = setState;
        this.speechLevel = speechLevel;
        this.states = states;
    }

    /**
     * Binds to the extension's live UI manager, or returns {@code null} when the bindings are
     * missing (unrecognized Gboard build) or do not match what we expect at runtime.
     */
    public static NativeRamblerUi bind(Object agenticExtension) {
        try {
            String setterName = CustomEndpointConfig.UI_MANAGER_SET_STATE_METHOD;
            String getterName = CustomEndpointConfig.UI_MANAGER_GET_STATE_METHOD;
            if (agenticExtension == null || isEmpty(setterName) || isEmpty(getterName)
                    || isEmpty(CustomEndpointConfig.AGENTIC_UI_MANAGER_FIELD)) {
                return null;
            }
            Object manager = EditorBridge.readField(agenticExtension,
                    CustomEndpointConfig.AGENTIC_UI_MANAGER_FIELD);
            if (manager == null) {
                return null;
            }
            Method getter = findMethod(manager.getClass(), getterName);
            if (getter == null || !getter.getReturnType().isEnum()) {
                return null;
            }
            Class<?> enumType = getter.getReturnType();
            Method setter = findMethod(manager.getClass(), setterName, enumType);
            if (setter == null) {
                return null;
            }
            Method level = isEmpty(CustomEndpointConfig.UI_MANAGER_SPEECH_LEVEL_METHOD) ? null
                    : findMethod(manager.getClass(), CustomEndpointConfig.UI_MANAGER_SPEECH_LEVEL_METHOD,
                            int.class);
            Map<String, Object> states = new HashMap<>();
            for (Object constant : enumType.getEnumConstants()) {
                states.put(((Enum<?>) constant).name(), constant);
            }
            for (String required : REQUIRED) {
                if (!states.containsKey(required)) {
                    return null;
                }
            }
            return new NativeRamblerUi(manager, getter, setter, level, states);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Makes {@code who} the only object allowed to drive the native UI from now on. */
    public static void claim(Object who) {
        synchronized (OWNER_LOCK) {
            owner = new WeakReference<>(who);
        }
    }

    public static boolean isOwner(Object who) {
        synchronized (OWNER_LOCK) {
            return who != null && owner.get() == who;
        }
    }

    /**
     * True when {@code manager} is in a non-idle state that WE put it in and never cleared (for
     * example after a crash mid-session), as opposed to a running Google Rambler session.
     */
    public static boolean isOurLeftover(Object agenticExtension) {
        try {
            Object manager = EditorBridge.readField(agenticExtension,
                    CustomEndpointConfig.AGENTIC_UI_MANAGER_FIELD);
            if (manager == null) {
                return false;
            }
            NativeRamblerUi ui = bind(agenticExtension);
            String now = ui == null ? null : ui.state();
            synchronized (OWNER_LOCK) {
                return lastManager.get() == manager && now != null && now.equals(lastState)
                        && !IDLING.equals(now);
            }
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void resetForTesting() {
        synchronized (OWNER_LOCK) {
            owner = new WeakReference<>(null);
            lastManager = new WeakReference<>(null);
            lastState = null;
        }
    }

    public Object manager() {
        return manager;
    }

    /** Current native state name ({@code fkj.h().name()}), or {@code null} if unreadable. */
    public String state() {
        try {
            Object s = getState.invoke(manager);
            return s instanceof Enum ? ((Enum<?>) s).name() : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** {@code fkj.x(fkw.valueOf(name))}; returns {@code false} if the call failed. */
    public boolean setState(String name) {
        Object constant = states.get(name);
        if (constant == null) {
            return false;
        }
        try {
            setState.invoke(manager, constant);
        } catch (Throwable ignored) {
            return false;
        }
        synchronized (OWNER_LOCK) {
            lastManager = new WeakReference<>(manager);
            lastState = name;
        }
        return true;
    }

    public boolean hasSpeechLevel() {
        return speechLevel != null;
    }

    /** {@code fkj.w(level)} with {@code level} clamped to 0–100. */
    public boolean setLevel(int level) {
        if (speechLevel == null) {
            return false;
        }
        try {
            speechLevel.invoke(manager, Math.max(0, Math.min(100, level)));
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Method findMethod(Class<?> start, String name, Class<?>... params) {
        for (Class<?> c = start; c != null; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
                // keep walking (flj extends fkj in 18.5.4)
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    private static boolean isEmpty(String s) {
        return s == null || s.isEmpty();
    }
}
