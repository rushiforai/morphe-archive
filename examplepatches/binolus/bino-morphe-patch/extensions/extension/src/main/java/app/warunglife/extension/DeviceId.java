/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.warunglife.extension;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import java.security.SecureRandom;

/**
 * Generates and persists a random per-install 16-hex-char device ID in place of
 * {@code Settings.Secure.ANDROID_ID}. Adapted from amfakh's DeviceId (GPL-3.0-only) with the
 * phone/TV hardware profile spoofing removed, since Warung Life only reads the ID.
 */
public final class DeviceId {
    private static final String PREFS = "bino_device";
    private static final String KEY = "android_id";
    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private static volatile String cached;

    private DeviceId() {
    }

    /** Returns a per-install random 16-char hex ID without reading the real ANDROID_ID. */
    public static String get(Context context) {
        String id = cached;
        if (id != null) {
            return id;
        }
        synchronized (DeviceId.class) {
            id = cached;
            if (id != null) {
                return id;
            }
            if (context == null) {
                context = appContext();
            }
            if (context != null) {
                SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                id = prefs.getString(KEY, null);
                if (id == null || id.length() != 16) {
                    id = randomHex();
                    prefs.edit().putString(KEY, id).apply();
                }
            } else {
                id = randomHex();
            }
            cached = id;
            return id;
        }
    }

    private static Context appContext() {
        try {
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            Object app = activityThread.getMethod("currentApplication").invoke(null);
            if (app instanceof Application) return (Application) app;
        } catch (Throwable ignored) {}
        return null;
    }

    private static String randomHex() {
        byte[] bytes = new byte[8];
        new SecureRandom().nextBytes(bytes);
        char[] out = new char[16];
        for (int i = 0; i < 8; i++) {
            int b = bytes[i] & 0xFF;
            out[i * 2] = HEX[b >>> 4];
            out[i * 2 + 1] = HEX[b & 0x0F];
        }
        return new String(out);
    }
}
