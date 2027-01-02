package me.toidicakhia.extension.t2s;

import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;
import me.toidicakhia.extension.shared.reflect.ReflectionException;

/**
 * Runtime support for the T2S "Fix speech engine initialization loop" patch.
 *
 * <p>T2S's TTS core waits for {@code TextToSpeech.getVoices()} to return a
 * non-null set in a coroutine retry loop with no upper bound, while its
 * 5-second init watchdog only displays the "Speech engine is not responding"
 * dialog. If {@code TextToSpeech} never finishes its connection setup or its
 * voice list never becomes available, the engine state stays
 * {@code INITIALIZING} forever: the "Speech engine initializing..."
 * notification never clears and T2S cannot recover without a process restart.
 * This also happens when the engine finishes setup but the voice-loading loop
 * keeps retrying every 6 seconds forever.</p>
 *
 * <p>The watchdog is rerouted here. Stock timeout handling still runs so the
 * user gets the existing error dialog, and a grace timer is armed. If the same
 * engine instance is still {@code INITIALIZING} after the grace period, the
 * stuck engine is failed through T2S's own {@code zi5.a(false)} callback (which
 * moves the state to {@code FAILED}, cancels the watchdog and shows the
 * initialization-failed error) and then destroyed, which cancels the
 * voice-loading coroutine and shuts {@code TextToSpeech} down.</p>
 *
 * <p>All app classes stay behind reflection so this helper compiles without
 * the obfuscated T2S classes.</p>
 */
public final class T2sTtsInit {

    /** T2S engine state for an initialization in progress. */
    static final int STATE_INITIALIZING = 1;
    private static final String CALLBACK_FIELD = "t2sTtsCallback";
    /** Extra wait after T2S's 5-second watchdog before forcing the failure. */
    private static final long GRACE_DELAY_MS = 10_000L;

    private T2sTtsInit() {
    }

    /**
     * Called from the 5-second init watchdog callback instead of only notifying
     * listeners. Preserves the stock timeout event, and arms a grace timer
     * that aborts the stuck engine if it never finishes initializing.
     */
    public static void onEngineInitTimeout(final Object stateNotifier) {
        try {
            Object engineState = currentEngineState();
            if (engineState != null) {
                Object gh5 = field(engineState, "O");
                if (shouldWatch(engineState, gh5)) {
                    scheduleGraceTimeout(engineState, gh5);
                }
            }
        } catch (Throwable ignored) {
            // Keep the stock watchdog path working even if the app layout changed.
        }
        notifyStockTimeout(stateNotifier);
    }

    /**
     * True when {@code gh5} is the current engine of {@code engineState}, the
     * engine is still initializing, and the failure callback is available.
     */
    static boolean shouldWatch(Object engineState, Object gh5) {
        if (engineState == null || gh5 == null) {
            return false;
        }
        try {
            return readState(engineState) == STATE_INITIALIZING
                && field(engineState, "O") == gh5
                && field(gh5, CALLBACK_FIELD) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Forces the stuck engine into T2S's normal initialization-failed state and
     * destroys the engine instance. Returns true when the engine was failed.
     */
    static boolean failStuckInit(Object engineState, Object gh5) {
        if (!shouldWatch(engineState, gh5)) {
            return false;
        }
        Object callback;
        try {
            callback = field(gh5, CALLBACK_FIELD);
        } catch (Throwable ignored) {
            return false;
        }
        if (callback == null) {
            return false;
        }
        try {
            // zi5.a(false): yi5 state -> FAILED(3), gj5.n(ph5, false) cancels
            // the watchdog, notifies listeners and shows the failure dialog.
            invokeCallback(callback, false);
        } catch (Throwable ignored) {
            return false;
        }
        destroyEngineAsync(gh5);
        return true;
    }

    /**
     * Destroys the stuck engine off the main thread. {@code gh5.d()} calls
     * {@code TextToSpeech.shutdown()}, which waits on the TextToSpeech start
     * lock. When the engine connection setup itself never completes, that lock
     * is held by the stuck {@code SetupConnectionAsyncTask} (blocked in the
     * binder {@code setCallback} call to the unresponsive engine), so calling
     * it from the main thread freezes T2S instead of recovering. The engine
     * state is already FAILED before this runs.
     */
    private static void destroyEngineAsync(final Object gh5) {
        try {
            Thread thread = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        // gh5.d(): cancels the TtsCore coroutine scope (stops the
                        // voice retry loop) and shuts the TextToSpeech instance down.
                        invokeNoArg(gh5, "d");
                    } catch (Throwable ignored) {
                        // The state is already FAILED; a failed shutdown must not
                        // turn the timeout into the stock stuck-initializing path.
                    }
                }
            }, "T2S-tts-shutdown");
            thread.setDaemon(true);
            thread.start();
        } catch (Throwable ignored) {
            // Thread creation failed; the state is already FAILED.
        }
    }

    private static void scheduleGraceTimeout(final Object engineState, final Object gh5) {
        android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                failStuckInit(engineState, gh5);
            }
        }, GRACE_DELAY_MS);
    }

    private static Object currentEngineState() {
        try {
            Class<?> sg5 = Reflect.loadClass("l.sg5");
            Object ck5 = staticField(sg5, "a");
            if (ck5 == null) {
                return null;
            }
            return field(ck5, "D");
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void notifyStockTimeout(Object stateNotifier) {
        if (stateNotifier == null) {
            return;
        }
        try {
            invokeNoArg(stateNotifier, "o");
        } catch (Throwable ignored) {
            // Nothing else to do if the stock notification cannot be invoked.
        }
    }

    private static int readState(Object engineState) {
        try {
            ReflectMethod getState = Reflect.findMethod(engineState.getClass(), "getState");
            if (getState == null) {
                return -1;
            }
            Object value = getState.invoke(engineState);
            return value instanceof Number ? ((Number) value).intValue() : -1;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static void invokeCallback(Object callback, boolean success) {
        ReflectMethod method = Reflect.findDeclaredMethodMatching(
                callback.getClass(),
                "a",
                candidate -> {
                    Class<?>[] parameters = candidate.getParameterTypes();
                    return parameters.length == 1
                            && (parameters[0] == boolean.class || parameters[0] == Boolean.class);
                });
        if (method == null) {
            throw new ReflectionException("callback.a(boolean) not found");
        }
        method.invoke(callback, success);
    }

    private static void invokeNoArg(Object target, String name) {
        ReflectMethod method = Reflect.findMethodByCount(target.getClass(), name, 0);
        if (method == null) {
            throw new ReflectionException("Method '" + name + "' not found on " + target.getClass().getName());
        }
        method.invoke(target);
    }

    private static Object staticField(Class<?> type, String name) {
        ReflectField field = Reflect.findField(type, name);
        return field == null ? null : field.getStatic();
    }

    private static Object field(Object target, String name) {
        if (target == null) {
            return null;
        }
        ReflectField field = Reflect.findField(target.getClass(), name);
        return field == null ? null : field.get(target);
    }

}
