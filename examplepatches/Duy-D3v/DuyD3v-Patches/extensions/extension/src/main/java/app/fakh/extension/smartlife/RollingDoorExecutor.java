/*
 * Copyright 2026 Duy-D3v
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.smartlife;

import android.content.Context;
import android.os.SystemClock;
import android.util.Log;

import org.json.JSONObject;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Iterator;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Executes saved rolling-door commands silently in the background via Smart Life's own
 * ThingHomeSdk / Business transport without launching any Activity.
 */
public final class RollingDoorExecutor {
    private static final String TAG = "FakhDoorExec";
    private static final long DEBOUNCE_MS = 400L;
    private static final long CALLBACK_TIMEOUT_MS = 6_000L;

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "fakh-door-exec");
        t.setDaemon(true);
        return t;
    });

    private static volatile long lastOpenCloseAt = 0L;

    public interface Callback {
        void onComplete(boolean success, String message);
    }

    private RollingDoorExecutor() {
    }

    public static void executeAsync(Context context, String slot, Callback callback) {
        if (context == null || !RollingDoorStore.isValidSlot(slot)) {
            if (callback != null) callback.onComplete(false, "Lệnh không hợp lệ");
            return;
        }
        // Pause (Stop) must ALWAYS fire immediately for physical door safety; debounce only Open/Close.
        if (!RollingDoorStore.SLOT_PAUSE.equals(slot)) {
            long now = SystemClock.elapsedRealtime();
            if (now - lastOpenCloseAt < DEBOUNCE_MS) {
                if (callback != null) callback.onComplete(false, "Bỏ qua bấm đúp");
                return;
            }
            lastOpenCloseAt = now;
        }

        final Context app = context.getApplicationContext();
        final RollingDoorStore.CommandSpec spec = RollingDoorStore.getCommand(app, slot);
        if (spec == null || !spec.isValid()) {
            if (callback != null) callback.onComplete(false, "Chưa ghi lệnh " + RollingDoorStore.slotLabelVi(slot));
            return;
        }

        WORKER.execute(() -> {
            Result res = executeWithRetry(spec);
            if (callback != null) {
                callback.onComplete(res.ok, res.message);
            }
        });
    }

    public static void testSpecAsync(RollingDoorStore.CommandSpec spec, Callback callback) {
        if (spec == null || !spec.isValid()) {
            if (callback != null) callback.onComplete(false, "Lệnh không hợp lệ");
            return;
        }
        WORKER.execute(() -> {
            Result res = executeWithRetry(spec);
            if (callback != null) callback.onComplete(res.ok, res.message);
        });
    }

    private static final class Result {
        final boolean ok;
        final String message;

        Result(boolean ok, String message) {
            this.ok = ok;
            this.message = message;
        }
    }

    private static Result executeWithRetry(RollingDoorStore.CommandSpec spec) {
        long[] backoffs = {0L, 500L, 900L};
        Result last = new Result(false, "Không gửi được");
        for (int i = 0; i < backoffs.length; i++) {
            if (backoffs[i] > 0) {
                SystemClock.sleep(backoffs[i]);
            }
            last = RollingDoorStore.MODE_DPS.equals(spec.mode)
                    ? runDps(spec)
                    : runBusinessApi(spec);
            if (last.ok) return last;
            // Retry only on cold-start / SDK-not-ready errors, not explicit server rejections.
            if (last.message != null && last.message.startsWith("API ")) break;
        }
        return last;
    }

    private static Result runDps(RollingDoorStore.CommandSpec spec) {
        try {
            Object device = acquireDeviceInstance(spec.devId, spec.deviceClass);
            if (device == null) {
                return new Result(false, "SDK chưa sẵn sàng");
            }
            Method publish = findPublishDpsMethod(device.getClass());
            if (publish == null) {
                return new Result(false, "Không thấy hàm publishDps");
            }

            CountDownLatch latch = new CountDownLatch(1);
            AtomicReference<Result> outcome = new AtomicReference<>(new Result(true, "Đã gửi"));

            Class<?>[] paramTypes = publish.getParameterTypes();
            Object[] args = new Object[paramTypes.length];
            args[0] = spec.dpsJson;

            for (int i = 1; i < paramTypes.length; i++) {
                Class<?> pt = paramTypes[i];
                if (pt.isInterface() && pt.getName().contains("ResultCallback")) {
                    args[i] = createResultCallbackProxy(pt, latch, outcome);
                } else if (pt.isEnum()) {
                    Object[] constants = pt.getEnumConstants();
                    args[i] = (constants != null && constants.length > 0) ? constants[0] : null;
                } else {
                    args[i] = null;
                }
            }

            publish.invoke(device, args);
            // Wait briefly for SDK callback so widget shows accurate success/error feedback.
            latch.await(CALLBACK_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            return outcome.get();
        } catch (Throwable t) {
            Log.e(TAG, "runDps failed", t);
            return new Result(false, "Lỗi: " + shortError(t));
        }
    }

    private static Object acquireDeviceInstance(String devId, String savedClass) {
        // 1. Standard ThingHomeSdk.newDeviceInstance(devId)
        for (String sdkName : new String[]{
                "com.thingclips.smart.home.sdk.ThingHomeSdk",
                "com.tuya.smart.home.sdk.TuyaHomeSdk"
        }) {
            try {
                Class<?> sdk = Class.forName(sdkName);
                Method m = sdk.getMethod("newDeviceInstance", String.class);
                Object dev = m.invoke(null, devId);
                if (dev != null) return dev;
            } catch (Throwable ignored) {
            }
        }
        // 2. Fallback: PluginManager.service(IThingDevicePlugin.class).newDevInstance(devId)
        try {
            Class<?> pm = Class.forName("com.thingclips.sdk.core.PluginManager");
            Class<?> pluginIface = Class.forName("com.thingclips.smart.interior.api.IThingDevicePlugin");
            Object plugin = pm.getMethod("service", Class.class).invoke(null, pluginIface);
            if (plugin != null) {
                Object dev = plugin.getClass().getMethod("newDevInstance", String.class).invoke(plugin, devId);
                if (dev != null) return dev;
            }
        } catch (Throwable ignored) {
        }
        // 3. Fallback: saved concrete class captured at record time
        if (savedClass != null && !savedClass.isEmpty()) {
            try {
                Class<?> cls = Class.forName(savedClass);
                Constructor<?> ctor = cls.getConstructor(String.class);
                return ctor.newInstance(devId);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Method findPublishDpsMethod(Class<?> cls) {
        Method twoArg = null;
        Method fallback = null;
        for (Method m : cls.getMethods()) {
            if (!"publishDps".equals(m.getName())) continue;
            Class<?>[] pts = m.getParameterTypes();
            if (pts.length >= 2 && pts[0] == String.class) {
                if (pts.length == 2 && pts[1].isInterface()) {
                    twoArg = m;
                    break;
                }
                fallback = m;
            }
        }
        return twoArg != null ? twoArg : fallback;
    }

    private static Result runBusinessApi(RollingDoorStore.CommandSpec spec) {
        try {
            Class<?> paramsClass = Class.forName("com.thingclips.smart.android.network.ThingApiParams");
            Object params = paramsClass.getConstructor(String.class, String.class)
                    .newInstance(spec.apiName, spec.apiVersion);

            try {
                paramsClass.getMethod("setSessionRequire", boolean.class).invoke(params, spec.sessionRequire);
            } catch (Throwable ignored) {
            }
            if (spec.gid != 0L) {
                try {
                    paramsClass.getMethod("setGid", long.class).invoke(params, spec.gid);
                } catch (Throwable ignored) {
                }
            }
            if (!spec.postDataJson.isEmpty() && !"{}".equals(spec.postDataJson)) {
                JSONObject json = new JSONObject(spec.postDataJson);
                Method putPost = paramsClass.getMethod("putPostData", String.class, Object.class);
                Iterator<String> keys = json.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    putPost.invoke(params, k, json.opt(k));
                }
            }

            Class<?> bizClass = Class.forName("com.thingclips.smart.android.network.Business");
            Object biz = bizClass.getConstructor().newInstance();

            CountDownLatch latch = new CountDownLatch(1);
            AtomicReference<Result> outcome = new AtomicReference<>(new Result(true, "Đã gửi"));

            Method asyncReq = null;
            for (Method m : bizClass.getMethods()) {
                if (!"asyncRequest".equals(m.getName())) continue;
                Class<?>[] pts = m.getParameterTypes();
                if (pts.length == 3 && pts[0].isAssignableFrom(paramsClass) && pts[1] == Class.class && pts[2].isInterface()) {
                    asyncReq = m;
                    break;
                }
            }
            if (asyncReq != null) {
                Object listener = createBusinessListenerProxy(asyncReq.getParameterTypes()[2], latch, outcome);
                asyncReq.invoke(biz, params, String.class, listener);
                latch.await(CALLBACK_TIMEOUT_MS, TimeUnit.MILLISECONDS);
                return outcome.get();
            }

            // Fallback: 1-arg asyncRequest(ThingApiParams)
            Method oneArg = bizClass.getMethod("asyncRequest", paramsClass);
            oneArg.invoke(biz, params);
            return new Result(true, "Đã gửi");
        } catch (Throwable t) {
            Log.e(TAG, "runBusinessApi failed", t);
            return new Result(false, "Lỗi: " + shortError(t));
        }
    }

    private static Object createResultCallbackProxy(
            Class<?> iface,
            CountDownLatch latch,
            AtomicReference<Result> outcome
    ) {
        return Proxy.newProxyInstance(iface.getClassLoader(), new Class<?>[]{iface}, (proxy, method, args) -> {
            String name = method.getName();
            if ("onSuccess".equals(name)) {
                outcome.set(new Result(true, "Đã gửi"));
                latch.countDown();
            } else if ("onError".equals(name)) {
                String code = (args != null && args.length > 0 && args[0] != null) ? String.valueOf(args[0]) : "";
                String msg = (args != null && args.length > 1 && args[1] != null) ? String.valueOf(args[1]) : "Lỗi";
                outcome.set(new Result(false, "API " + code + ": " + msg));
                latch.countDown();
            }
            return null;
        });
    }

    private static Object createBusinessListenerProxy(
            Class<?> iface,
            CountDownLatch latch,
            AtomicReference<Result> outcome
    ) {
        return Proxy.newProxyInstance(iface.getClassLoader(), new Class<?>[]{iface}, (proxy, method, args) -> {
            String name = method.getName();
            if ("onSuccess".equals(name)) {
                outcome.set(new Result(true, "Đã gửi"));
                latch.countDown();
            } else if ("onFailure".equals(name)) {
                String msg = (args != null && args.length > 2 && args[2] != null) ? String.valueOf(args[2]) : "Thất bại";
                outcome.set(new Result(false, "API " + msg));
                latch.countDown();
            }
            return null;
        });
    }

    private static String shortError(Throwable t) {
        Throwable cause = t.getCause() != null ? t.getCause() : t;
        String msg = cause.getMessage();
        if (msg == null || msg.trim().isEmpty()) return cause.getClass().getSimpleName();
        return msg.length() > 40 ? msg.substring(0, 40) : msg;
    }
}
