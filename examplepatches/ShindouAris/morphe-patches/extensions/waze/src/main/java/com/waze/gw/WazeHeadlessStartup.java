package com.waze.gw;

import android.app.Application;
import android.util.Log;

import java.lang.reflect.Proxy;

/**
 * Headless initializer and owned shutdown bridge for Waze 5.27.90.900.
 * Uses Waze's own coroutine entrypoint ({@code com.waze.ls.d}) so the native engine
 * and {@code WazeAppService} start without launching {@code MainActivity}.
 */
final class WazeHeadlessStartup {
    private static final String TAG = "WazeGW-Headless";

    static final class IncompatibleAbiException extends RuntimeException {
        IncompatibleAbiException(Throwable cause) {
            super(cause);
        }
    }

    private WazeHeadlessStartup() { }

    static boolean isEngineRunning() {
        try {
            Class<?> manager = Class.forName("com.waze.NativeManager");
            if (!Boolean.TRUE.equals(manager.getMethod("isAppStarted").invoke(null))) {
                return false;
            }
            Object instance = manager.getMethod("getInstance").invoke(null);
            return instance != null && Boolean.TRUE.equals(manager.getMethod("getInitializedStatus").invoke(instance));
        } catch (ReflectiveOperationException error) {
            throw new IncompatibleAbiException(error);
        }
    }

    static void initialize(Application app) throws ReflectiveOperationException {
        Class<?> continuation = Class.forName("g.d.e");
        Object emptyContext = Class.forName("g.d.k").getField("a").get(null);
        Object completion = Proxy.newProxyInstance(
                continuation.getClassLoader(),
                new Class<?>[]{continuation},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getContext":
                            return emptyContext;
                        case "resumeWith":
                            return null;
                        case "toString":
                            return "WazeModHeadlessStartup";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
        Class.forName("com.waze.ls").getMethod("d", continuation).invoke(app, completion);
    }

    static void shutdownOwned(final long ownership, final Runnable onReady) throws ReflectiveOperationException {
        Class<?> manager = Class.forName("com.waze.NativeManager");
        Object queued = manager.getMethod("runOnNativeManagerReady", Runnable.class)
                .invoke(null, (Runnable) () -> {
                    try {
                        onReady.run();
                    } catch (Throwable error) {
                        Log.w(TAG, "Owned shutdown callback failed (token=" + ownership + ")", error);
                    }
                });
        if (!Boolean.TRUE.equals(queued)) {
            Log.w(TAG, "runOnNativeManagerReady rejected shutdown (token=" + ownership + ")");
            onReady.run();
        }
    }

    static void invokeNativeShutdown() {
        try {
            Class<?> manager = Class.forName("com.waze.NativeManager");
            Object instance = manager.getMethod("getInstance").invoke(null);
            if (instance != null) {
                manager.getMethod("shutDown").invoke(instance);
            }
        } catch (Throwable error) {
            Log.w(TAG, "Native shutdown invocation failed", error);
            BackgroundSession.markStopFailed();
        }
    }
}
