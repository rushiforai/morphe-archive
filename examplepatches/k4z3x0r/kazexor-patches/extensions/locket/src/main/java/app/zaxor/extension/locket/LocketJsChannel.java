/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketJsChannel.java
// Java / Android API 26+ / Session-wide Native->JS command dispatcher over RCTDeviceEventEmitter

package app.zaxor.extension.locket;

import android.content.Context;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

/**
 * Emits structured Native-to-JS events over React Native's {@code RCTDeviceEventEmitter}
 * ({@code "VolumeKeyEvent"}) using cached reflection so the extension compiles against pure
 * {@code android.jar} with zero React Native compile-time dependencies.
 *
 * <p>Consumed both by camera-scoped {@code useVolumeKeys} ({@code zoom} / {@code timer}) and by
 * session-wide {@code MainNavigator} ({@code navigate}, future Wave-5 Stage 2/3 commands).
 */
@SuppressWarnings("unused")
public final class LocketJsChannel {

    private static final String EVENT_NAME = "VolumeKeyEvent";

    private static volatile WeakReference<Object> moduleRef = new WeakReference<>(null);

    private static volatile boolean reflectionInitialized;
    private static Method mCreateMap;
    private static Method mPutString;
    private static Method mPutDouble;
    private static Method mGetReactAppCtx;
    private static Method mGetJsModule;
    private static Class<?> cDeviceEventEmitter;
    private static Method mEmit;

    private LocketJsChannel() {
    }

    /** Captures the live {@code VolumeButtonModule} instance so any subsystem can emit to JS. */
    public static void attachModule(Object volumeModule) {
        if (volumeModule != null) {
            moduleRef = new WeakReference<>(volumeModule);
        }
    }

    /** Returns the captured {@code VolumeButtonModule} if still alive, or {@code null}. */
    public static Object getAttachedModule() {
        return moduleRef.get();
    }

    /** Emits {@code { type, key, value }} using the last captured React Native module reference. */
    public static boolean emit(String type, String key, double value) {
        return emit(moduleRef.get(), type, key, value);
    }

    /** Emits {@code { type, key: json, value: 0 }} over the session-wide command channel. */
    public static boolean emitJson(String type, String json) {
        return emit(moduleRef.get(), type, json != null ? json : "", 0.0d);
    }

    /** Emits {@code { type, key, value }} using [volumeModule] (or the cached module if null). */
    public static boolean emit(Object volumeModule, String type, String key, double value) {
        Object mod = volumeModule != null ? volumeModule : moduleRef.get();
        if (mod == null || type == null) {
            return false;
        }
        try {
            ensureReflection(mod);
            if (mCreateMap == null || mPutString == null || mPutDouble == null
                    || mGetReactAppCtx == null || mGetJsModule == null
                    || cDeviceEventEmitter == null || mEmit == null) {
                return false;
            }
            Object reactCtx = mGetReactAppCtx.invoke(mod);
            if (reactCtx == null) {
                return false;
            }
            Object emitter = mGetJsModule.invoke(reactCtx, cDeviceEventEmitter);
            if (emitter == null) {
                return false;
            }
            Object map = mCreateMap.invoke(null);
            mPutString.invoke(map, "type", type);
            mPutString.invoke(map, "key", key != null ? key : "");
            mPutDouble.invoke(map, "value", Double.valueOf(value));
            mEmit.invoke(emitter, EVENT_NAME, map);
            return true;
        } catch (Exception ex) {
            LocketPatchesLogger.debug("JsChannel", "emit(" + type + ") skipped: " + ex.getMessage());
            return false;
        }
    }

    /** Resolves the ReactApplicationContext from the attached native module, or {@code null}. */
    public static Context resolveAppContext() {
        Object mod = moduleRef.get();
        if (mod == null) {
            return null;
        }
        try {
            ensureReflection(mod);
            if (mGetReactAppCtx != null) {
                Object ctx = mGetReactAppCtx.invoke(mod);
                if (ctx instanceof Context) {
                    return (Context) ctx;
                }
            }
        } catch (Exception ignored) {
            // Fall through.
        }
        return null;
    }

    private static void ensureReflection(Object volumeModule) {
        if (reflectionInitialized) {
            return;
        }
        synchronized (LocketJsChannel.class) {
            if (reflectionInitialized) {
                return;
            }
            try {
                ClassLoader cl = volumeModule.getClass().getClassLoader();
                if (cl == null) {
                    cl = LocketJsChannel.class.getClassLoader();
                }
                Class<?> cArguments = Class.forName("com.facebook.react.bridge.Arguments", false, cl);
                Class<?> cWritableMap = Class.forName("com.facebook.react.bridge.WritableMap", false, cl);
                Class<?> cReactCtx = Class.forName("com.facebook.react.bridge.ReactContext", false, cl);
                Class<?> cEmitter = Class.forName(
                        "com.facebook.react.modules.core.DeviceEventManagerModule$RCTDeviceEventEmitter",
                        false,
                        cl
                );
                mCreateMap = cArguments.getMethod("createMap");
                mPutString = cWritableMap.getMethod("putString", String.class, String.class);
                mPutDouble = cWritableMap.getMethod("putDouble", String.class, double.class);
                mGetReactAppCtx = findGetReactContextMethod(volumeModule.getClass());
                mGetJsModule = cReactCtx.getMethod("getJSModule", Class.class);
                cDeviceEventEmitter = cEmitter;
                mEmit = cEmitter.getMethod("emit", String.class, Object.class);
            } catch (Exception ex) {
                LocketPatchesLogger.warn("JsChannel", "RN DeviceEventEmitter reflection init failed: " + ex.getMessage());
            } finally {
                reflectionInitialized = true;
            }
        }
    }

    private static Method findGetReactContextMethod(Class<?> start) {
        Class<?> cur = start;
        while (cur != null && cur != Object.class) {
            try {
                Method m = cur.getDeclaredMethod("getReactApplicationContext");
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }
}
