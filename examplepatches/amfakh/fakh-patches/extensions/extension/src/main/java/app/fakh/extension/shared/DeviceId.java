/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.shared;

import android.app.UiModeManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;

import java.security.SecureRandom;

/**
 * Generates and persists a random per-install 16-hex-char device ID and matching phone or Android
 * TV hardware profile in place of {@code Settings.Secure.ANDROID_ID} and {@code android.os.Build}.
 */
public final class DeviceId {
    private static final String PREFS = "fakh_device";
    private static final String KEY = "android_id";
    private static final String PROFILE_KEY = "profile_idx";
    private static final char[] HEX = "0123456789abcdef".toCharArray();

    // Common global/SEA phone & tablet profiles ({manufacturer, model, hardware, board, release, sdkInt}).
    private static final String[][] PHONE_PROFILES = {
        {"samsung", "SM-A546E", "s5e8835", "s5e8835", "16", "36"},
        {"samsung", "SM-A556E", "s5e8845", "s5e8845", "16", "36"},
        {"samsung", "SM-A346E", "mt6877v", "k6877v1_64", "16", "36"},
        {"samsung", "SM-A256E", "s5e8825", "s5e8825", "16", "36"},
        {"Xiaomi", "23129RAA4G", "qcom", "sapphire", "15", "35"},
        {"Xiaomi", "23021RAA2Y", "qcom", "tapas", "15", "35"},
        {"Xiaomi", "23122PCD1G", "qcom", "garnet", "16", "36"},
        {"OPPO", "CPH2603", "mt6877", "k6877v1_64", "16", "36"},
        {"vivo", "V2318", "qcom", "crow", "16", "36"},
        {"realme", "RMX3840", "qcom", "crow", "16", "36"},
        {"HONOR", "HEY3-W00", "qcom", "crow", "16", "36"},
    };

    // Common Android TV / Google TV / STB profiles ({manufacturer, model, hardware, board, release, sdkInt}).
    private static final String[][] TV_PROFILES = {
        {"Xiaomi", "MiBOX4", "amlogic", "oneday", "12", "31"},
        {"Xiaomi", "MiTV-AESP0", "amlogic", "aquaman", "11", "30"},
        {"Xiaomi", "MIBOX5", "amlogic", "s4_ap222", "11", "30"},
        {"Google", "Chromecast", "amlogic", "sabrina", "12", "31"},
        {"TCL", "Smart TV", "rtd6748", "G10", "12", "31"},
        {"TCL", "BeyondTV", "realtek", "RTD2851A", "11", "30"},
        {"Sony", "BRAVIA 4K VH2", "mt5895", "mt5895", "12", "31"},
        {"ASUS", "Fiberhome HG680-P", "amlogic", "p212", "6.0.1", "23"},
    };

    private static volatile String cached;
    private static volatile String[] cachedProfile;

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

    /** Returns the persisted spoofed manufacturer for this install. */
    public static String manufacturer() {
        return profile()[0];
    }

    /** Returns the persisted spoofed model for this install. */
    public static String model() {
        return profile()[1];
    }

    /** Returns the persisted spoofed hardware name for this install. */
    public static String hardware() {
        return profile()[2];
    }

    /** Returns the persisted spoofed board name for this install. */
    public static String board() {
        return profile()[3];
    }

    /** Returns the persisted spoofed Android release string (e.g. "14") for this install. */
    public static String release() {
        return profile()[4];
    }

    /** Returns the persisted spoofed Android SDK API level (e.g. 34) for this install. */
    public static int sdkInt() {
        return Integer.parseInt(profile()[5]);
    }

    private static String[] profile() {
        String[] p = cachedProfile;
        if (p != null) {
            return p;
        }
        synchronized (DeviceId.class) {
            p = cachedProfile;
            if (p != null) {
                return p;
            }
            Context context = AppRuntime.application();
            String[][] table = isTv(context) ? TV_PROFILES : PHONE_PROFILES;
            int idx = -1;
            if (context != null) {
                SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                idx = prefs.getInt(PROFILE_KEY, -1);
                if (idx < 0 || idx >= table.length) {
                    idx = new SecureRandom().nextInt(table.length);
                    prefs.edit().putInt(PROFILE_KEY, idx).apply();
                }
            } else {
                idx = new SecureRandom().nextInt(table.length);
            }
            p = table[idx];
            cachedProfile = p;
            return p;
        }
    }

    private static boolean isTv(Context context) {
        if (context == null) {
            return false;
        }
        PackageManager pm = context.getPackageManager();
        if (pm != null && pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK)) {
            return true;
        }
        UiModeManager uiMode = (UiModeManager) context.getSystemService(Context.UI_MODE_SERVICE);
        return uiMode != null && uiMode.getCurrentModeType() == Configuration.UI_MODE_TYPE_TELEVISION;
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
