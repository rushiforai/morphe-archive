/*
 * Copyright 2026 Duy-D3v
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.smartlife;

import android.app.Application;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.widget.Toast;

import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.fakh.extension.shared.AppRuntime;

/**
 * Runtime hook called from Smart Life's publishDps and Business.asyncRequest methods.
 * Does almost zero work unless armed from RollingDoorConfigActivity to learn a button.
 */
@SuppressWarnings("unused")
public final class RollingDoorRecorder {
    private static final String TAG = "FakhDoorRecorder";
    private static final long ARM_WINDOW_MS = 60_000L;
    private static final int MAX_RECENT = 8;

    private static volatile String armedSlot = null;
    private static volatile long armExpiresAt = 0L;

    private static final Deque<RollingDoorStore.CommandSpec> RECENT = new ArrayDeque<>(MAX_RECENT);

    private static final String[] IGNORED_API_FRAGMENTS = {
            "log", "stat", "track", "hades", "apm", "report", "notice", "banner", "ad.",
            "weather", "version", "check", "sync", "config", "upgrade", "location",
            ".get", ".list", ".query", ".info", ".detail", ".status", ".fetch", ".pull",
            "user.", "home.get", "token", "heartbeat", "ping", "recommend", "mall", "message"
    };

    private static final String[] CONTROL_API_FRAGMENTS = {
            "send", "publish", "control", "command", "trigger", "execute", "operate",
            "infrared", ".ir.", ".rf.", "remote", "key", "dp.", "dps", "scene", "rule", "action"
    };

    private RollingDoorRecorder() {
    }

    public static void arm(Context context, String slot) {
        if (!RollingDoorStore.isValidSlot(slot)) return;
        armedSlot = slot;
        armExpiresAt = SystemClock.elapsedRealtime() + ARM_WINDOW_MS;
        toast(context, "Đang ghi lệnh " + RollingDoorStore.slotLabelVi(slot).toUpperCase(Locale.ROOT)
                + " (60s) — hãy mở Cửa cuốn và bấm nút tương ứng");
    }

    public static void disarm() {
        armedSlot = null;
        armExpiresAt = 0L;
    }

    public static String currentArmedSlot() {
        String slot = armedSlot;
        if (slot == null) return null;
        if (SystemClock.elapsedRealtime() > armExpiresAt) {
            armedSlot = null;
            return null;
        }
        return slot;
    }

    public static List<RollingDoorStore.CommandSpec> recentCaptures() {
        synchronized (RECENT) {
            return new ArrayList<>(RECENT);
        }
    }

    private static void recordRecent(RollingDoorStore.CommandSpec spec) {
        if (spec == null || !spec.isValid()) return;
        synchronized (RECENT) {
            while (RECENT.size() >= MAX_RECENT) RECENT.removeLast();
            RECENT.addFirst(spec);
        }
    }

    /** Hooked at the start of ThingDevice/IThingDevice publishDps(String dps, ...). */
    public static void onPublishDps(Object deviceInstance, String dps) {
        String slot = currentArmedSlot();
        if (slot == null || deviceInstance == null || dps == null || dps.trim().isEmpty()) return;
        try {
            String devId = extractDevId(deviceInstance);
            if (devId == null || devId.isEmpty()) {
                Log.w(TAG, "publishDps captured without devId: " + dps);
                return;
            }
            RollingDoorStore.CommandSpec spec = RollingDoorStore.CommandSpec.dps(
                    devId, dps.trim(), deviceInstance.getClass().getName()
            );
            if (!spec.isValid()) return;
            recordRecent(spec);
            commitCapture(slot, spec);
        } catch (Throwable t) {
            Log.w(TAG, "onPublishDps failed", t);
        }
    }

    /** Hooked at the start of Business.asyncRequest(ThingApiParams, ...). */
    public static void onBusinessRequest(Object apiParams) {
        String slot = currentArmedSlot();
        if (slot == null || apiParams == null) return;
        try {
            String apiName = invokeString(apiParams, "getApiName");
            if (apiName == null || apiName.trim().isEmpty()) return;
            String lower = apiName.toLowerCase(Locale.ROOT);
            for (String ignored : IGNORED_API_FRAGMENTS) {
                if (lower.contains(ignored)) return;
            }
            String version = invokeString(apiParams, "getVersion");
            if (version == null || version.isEmpty()) version = "1.0";
            String postDataJson = extractPostDataJson(apiParams);
            long gid = invokeLong(apiParams, "getGid", 0L);
            boolean sessionRequire = invokeBoolean(apiParams, "isSessionRequire", true);

            RollingDoorStore.CommandSpec spec = RollingDoorStore.CommandSpec.api(
                    apiName.trim(), version.trim(), postDataJson, gid, sessionRequire
            );
            if (!spec.isValid()) return;
            recordRecent(spec);

            // Auto-bind only when API name clearly represents a device/IR/RF/scene control action.
            boolean looksLikeControl = false;
            for (String keyword : CONTROL_API_FRAGMENTS) {
                if (lower.contains(keyword)) {
                    looksLikeControl = true;
                    break;
                }
            }
            if (looksLikeControl) {
                commitCapture(slot, spec);
            }
        } catch (Throwable t) {
            Log.w(TAG, "onBusinessRequest failed", t);
        }
    }

    private static void commitCapture(String slot, RollingDoorStore.CommandSpec spec) {
        // Atomic check-and-disarm so a burst of calls doesn't overwrite the same slot twice.
        synchronized (RollingDoorRecorder.class) {
            if (!slot.equals(currentArmedSlot())) return;
            armedSlot = null;
            armExpiresAt = 0L;
        }
        Application app = AppRuntime.application();
        if (app == null) return;
        RollingDoorStore.saveCommand(app, slot, spec);
        RollingDoorStore.setLastStatus(app, "Đã ghi " + RollingDoorStore.slotLabelVi(slot));
        RollingDoorWidgetProvider.refreshAll(app);
        toast(app, "Đã lưu lệnh " + RollingDoorStore.slotLabelVi(slot).toUpperCase(Locale.ROOT)
                + " (" + spec.mode.toUpperCase(Locale.ROOT) + ") cho widget!");
    }

    private static String extractDevId(Object deviceInstance) {
        for (String methodName : new String[]{"getDevId", "getDeviceId", "devId"}) {
            String v = invokeString(deviceInstance, methodName);
            if (isPlausibleDevId(v)) return v.trim();
        }
        Class<?> c = deviceInstance.getClass();
        while (c != null && c != Object.class) {
            for (Field f : c.getDeclaredFields()) {
                if (f.getType() != String.class) continue;
                String name = f.getName().toLowerCase(Locale.ROOT);
                if (name.contains("devid") || name.contains("dev_id") || name.equals("id") || name.equals("mdevid")) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(deviceInstance);
                        if (v instanceof String && isPlausibleDevId((String) v)) {
                            return ((String) v).trim();
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            c = c.getSuperclass();
        }
        // Fallback: first non-empty alphanumeric string field on the concrete device class.
        for (Field f : deviceInstance.getClass().getDeclaredFields()) {
            if (f.getType() != String.class) continue;
            try {
                f.setAccessible(true);
                Object v = f.get(deviceInstance);
                if (v instanceof String && isPlausibleDevId((String) v)) {
                    return ((String) v).trim();
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static boolean isPlausibleDevId(String s) {
        if (s == null) return false;
        String t = s.trim();
        return t.length() >= 8 && t.length() <= 64 && !t.contains("{") && !t.contains(" ");
    }

    @SuppressWarnings("unchecked")
    private static String extractPostDataJson(Object apiParams) {
        try {
            Method m = apiParams.getClass().getMethod("getPostData");
            Object res = m.invoke(apiParams);
            if (res instanceof Map) {
                return new JSONObject((Map<?, ?>) res).toString();
            }
            if (res instanceof String && !((String) res).trim().isEmpty()) {
                return ((String) res).trim();
            }
        } catch (Throwable ignored) {
        }
        try {
            Method m = apiParams.getClass().getMethod("getPostDataString");
            Object res = m.invoke(apiParams);
            if (res instanceof String && !((String) res).trim().isEmpty()) {
                return ((String) res).trim();
            }
        } catch (Throwable ignored) {
        }
        return "{}";
    }

    private static String invokeString(Object target, String method) {
        try {
            Object v = target.getClass().getMethod(method).invoke(target);
            return v instanceof String ? (String) v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static long invokeLong(Object target, String method, long fallback) {
        try {
            Object v = target.getClass().getMethod(method).invoke(target);
            return v instanceof Number ? ((Number) v).longValue() : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static boolean invokeBoolean(Object target, String method, boolean fallback) {
        try {
            Object v = target.getClass().getMethod(method).invoke(target);
            return v instanceof Boolean ? (Boolean) v : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static void toast(Context context, String message) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        new Handler(Looper.getMainLooper()).post(() ->
                Toast.makeText(app, message, Toast.LENGTH_LONG).show());
    }
}
