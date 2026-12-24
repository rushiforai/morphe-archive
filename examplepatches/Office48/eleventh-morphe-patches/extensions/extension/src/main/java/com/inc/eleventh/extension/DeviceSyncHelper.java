// File: extensions/extension/src/main/java/com/inc/eleventh/extension/DeviceSyncHelper.java

package com.inc.eleventh.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONObject;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Iterator;

/**
 * Sync data perangkat terdaftar dari server + inject ke HashMap request presensi.
 * Semua akses class app lewat reflection agar extension bisa di-compile mandiri.
 */
public final class DeviceSyncHelper {

    private static final String TAG = "DeviceSyncHelper";
    private static final String PREFS_NAME = "DEVICE_PREFS";
    private static final String KEY_DEVICE_JSON = "DEVICE_INFO_JSON";

    private DeviceSyncHelper() {}

    // ─── Public API dipanggil dari Smali patch ───────────────────────────

    /** Dipanggil dari MainActivity setelah initComponent(). */
    public static void sync(Context context) {
        if (context == null) return;
        try {
            Object credential = getCredential(context);
            if (credential == null) return;

            Object data = call(credential, "getData");
            if (data == null) return;

            String nip = (String) call(data, "getNip");
            if (nip == null || nip.isEmpty()) return;

            Object repo = createRepoService(context);
            if (repo == null) return;

            Object call = call(repo, "cekDevice", new Class<?>[]{String.class}, nip);
            if (call == null) return;

            // enqueue(Callback) dengan Proxy
            Class<?> callbackClass = Class.forName("retrofit2.Callback");
            Object callback = Proxy.newProxyInstance(
                    callbackClass.getClassLoader(),
                    new Class<?>[]{callbackClass},
                    (proxy, method, args) -> {
                        if ("onResponse".equals(method.getName()) && args != null && args.length >= 2) {
                            handleResponse(context, args[1]);
                        }
                        return null;
                    }
            );
            call(call, "enqueue", new Class<?>[]{callbackClass}, callback);
        } catch (Throwable t) {
            Log.w(TAG, "sync failed: " + t.getMessage());
        }
    }

    /**
     * Timpa field perangkat di HashMap request dengan data tersimpan.
     * Dipanggil di akhir createPresensiRequest sebelum return-object.
     */
    @SuppressWarnings("unchecked")
    public static void injectDeviceData(HashMap map) {
        if (map == null) return;
        try {
            Context ctx = getAppContext();
            if (ctx == null) return;

            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String json = prefs.getString(KEY_DEVICE_JSON, null);
            if (json == null || json.isEmpty()) return;

            JSONObject obj = new JSONObject(json);
            putIfPresent(map, obj, "brand");
            putIfPresent(map, obj, "device");
            putIfPresent(map, obj, "manufacturer");
            putIfPresent(map, obj, "model");
            putIfPresent(map, obj, "base_os");
            putIfPresent(map, obj, "codename");
            putIfPresent(map, obj, "sdk_int");
            putIfPresent(map, obj, "board");
            putIfPresent(map, obj, "fingerprint");
            putIfPresent(map, obj, "hardware");
            putIfPresent(map, obj, "host");
            putIfPresent(map, obj, "tags");
            putIfPresent(map, obj, "bootloader");
            putIfPresent(map, obj, "id_device");
            putIfPresent(map, obj, "secure_id");
        } catch (Throwable t) {
            Log.w(TAG, "injectDeviceData failed: " + t.getMessage());
        }
    }

    // ─── Response handling ───────────────────────────────────────────────

    private static void handleResponse(Context context, Object response) {
        try {
            if (response == null) return;
            Boolean ok = (Boolean) call(response, "isSuccessful");
            if (ok == null || !ok) return;

            Object body = call(response, "body");
            if (body == null) return;

            Object statusObj = call(body, "getStatus");
            if (statusObj == null) return;

            int status;
            if (statusObj instanceof Integer) {
                status = (Integer) statusObj;
            } else if (statusObj instanceof Number) {
                status = ((Number) statusObj).intValue();
            } else {
                // Integer boxed dari model
                status = (Integer) call(statusObj, "intValue");
            }
            if (status != 1) return;

            Object data = call(body, "getData");
            if (data == null) return;

            JSONObject json = new JSONObject();
            putField(json, data, "brand", "getBrand");
            putField(json, data, "device", "getDevice");
            putField(json, data, "manufacturer", "getManufacturer");
            putField(json, data, "model", "getModel");
            putField(json, data, "base_os", "getBaseOs");
            putField(json, data, "codename", "getCodename");
            putField(json, data, "sdk_int", "getSdkInt");
            putField(json, data, "board", "getBoard");
            putField(json, data, "fingerprint", "getFingerprint");
            putField(json, data, "hardware", "getHardware");
            putField(json, data, "host", "getHost");
            putField(json, data, "tags", "getTags");
            putField(json, data, "bootloader", "getBootloader");
            putField(json, data, "id_device", "getIdDevice");
            putField(json, data, "secure_id", "getSecureId");

            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_DEVICE_JSON, json.toString())
                    .commit();

            Log.i(TAG, "device data saved");
        } catch (Throwable t) {
            Log.w(TAG, "handleResponse failed: " + t.getMessage());
        }
    }

    // ─── Reflection helpers ──────────────────────────────────────────────

    private static Context getAppContext() {
        try {
            Class<?> app = Class.forName("id.rafly.simpatikmobile.Core.App");
            return (Context) app.getMethod("getContext").invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object getCredential(Context context) {
        try {
            Class<?> pmClass = Class.forName("id.rafly.simpatikmobile.Helper.PreferenceManager");
            Object pm = pmClass.getConstructor(Context.class).newInstance(context);
            return call(pm, "getCredential");
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object createRepoService(Context context) {
        try {
            Class<?> apiClass = Class.forName("id.rafly.simpatikmobile.Service.Api");
            Class<?> repoClass = Class.forName("id.rafly.simpatikmobile.Service.Repo");
            Method create = apiClass.getMethod("createService", Context.class, Class.class);
            return create.invoke(null, context, repoClass);
        } catch (Throwable t) {
            Log.w(TAG, "createRepoService: " + t.getMessage());
            return null;
        }
    }

    private static Object call(Object target, String name) throws Exception {
        return target.getClass().getMethod(name).invoke(target);
    }

    private static Object call(Object target, String name, Class<?>[] types, Object... args)
            throws Exception {
        return target.getClass().getMethod(name, types).invoke(target, args);
    }

    private static void putField(JSONObject json, Object data, String key, String getter) {
        try {
            Object val = call(data, getter);
            if (val != null) {
                json.put(key, String.valueOf(val));
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    private static void putIfPresent(HashMap map, JSONObject obj, String key) {
        try {
            if (obj.has(key) && !obj.isNull(key)) {
                map.put(key, obj.getString(key));
            }
        } catch (Throwable ignored) {
        }
    }
}