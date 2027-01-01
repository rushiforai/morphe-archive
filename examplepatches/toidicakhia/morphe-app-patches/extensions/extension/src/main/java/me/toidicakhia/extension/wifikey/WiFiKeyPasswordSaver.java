/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.wifikey;

import android.app.ActivityManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.util.Log;
import android.widget.Toast;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

/**
 * Offers Android's saved-network flow after WiFi Master resolves a password
 * for a successful connection. Android does not allow apps to add saved
 * networks silently; ACTION_WIFI_ADD_NETWORKS (API 30+) asks the user once
 * and then stores the credential as if it had been entered in Settings.
 */
public final class WiFiKeyPasswordSaver {

    static final int MODE_UNSUPPORTED = 0;
    static final int MODE_WPA2 = 1;
    static final int MODE_WPA3 = 2;

    private static final String TAG = "WiFiKeyPasswordSaver";
    private static final String PREFS_NAME = "wifikey_system_saved_credentials";
    private static final long PROMPT_INTERVAL_MS = 30L * 24L * 60L * 60L * 1000L;

    private WiFiKeyPasswordSaver() {
    }

    public static void offerSystemSave(
            Context context,
            String ssid,
            String pwd,
            int security,
            int resolvedSecurity
    ) {
        if (context == null || ssid == null || ssid.isEmpty() || pwd == null || pwd.isEmpty()) {
            return;
        }
        WiFiKeyExtraPreferences.init(context);
        if (!WiFiKeyExtraRuntime.savePasswordToSystem()) {
            return;
        }
        final int mode = resolveMode(security, resolvedSecurity);
        if (mode == MODE_UNSUPPORTED || !isValidPassphrase(pwd)) {
            return;
        }
        Context appContext = context.getApplicationContext();
        final Context app = appContext != null ? appContext : context;
        final String finalSsid = ssid;
        final String finalPwd = pwd;
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                promptOnMainThread(app, finalSsid, finalPwd, mode);
            }
        });
    }

    private static void promptOnMainThread(Context app, String ssid, String pwd, int mode) {
        try {
            if (!isAppInForeground(app)) {
                return;
            }
            SharedPreferences prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String key = credentialKey(ssid, pwd, mode);
            long now = System.currentTimeMillis();
            long lastPrompt = prefs.getLong(key, 0L);
            if (lastPrompt > 0L && now - lastPrompt < PROMPT_INTERVAL_MS) {
                return;
            }
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                prefs.edit().putLong(key, now).apply();
                Toast.makeText(
                        app,
                        "Android 11+ is required to save this network in system settings.",
                        Toast.LENGTH_LONG
                ).show();
                return;
            }
            if (WiFiKeyPasswordSaverApi30.openAddNetworkScreen(app, ssid, pwd, mode == MODE_WPA3)) {
                prefs.edit().putLong(key, now).apply();
            } else {
                Toast.makeText(
                        app,
                        "Unable to open the system saved-network prompt for this network.",
                        Toast.LENGTH_LONG
                ).show();
            }
        } catch (Throwable throwable) {
            Log.w(TAG, "Unable to offer system saved-network prompt", throwable);
        }
    }

    private static boolean isAppInForeground(Context context) {
        try {
            ActivityManager activityManager =
                    (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            if (activityManager == null) {
                return true;
            }
            List<ActivityManager.RunningAppProcessInfo> processes =
                    activityManager.getRunningAppProcesses();
            if (processes == null || processes.isEmpty()) {
                return true;
            }
            int currentPid = Process.myPid();
            for (ActivityManager.RunningAppProcessInfo process : processes) {
                if (process.pid == currentPid) {
                    return process.importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_VISIBLE;
                }
            }
        } catch (Throwable ignored) {
            return true;
        }
        return true;
    }

    static int resolveMode(int security, int resolvedSecurity) {
        if (resolvedSecurity != 0) {
            if (resolvedSecurity == 5) {
                return MODE_WPA3;
            }
            if (resolvedSecurity == 3) {
                return MODE_WPA2;
            }
            return MODE_UNSUPPORTED;
        }
        if (security == 2) {
            return MODE_WPA2;
        }
        return MODE_UNSUPPORTED;
    }

    static boolean isValidPassphrase(String pwd) {
        if (pwd == null) {
            return false;
        }
        int length = pwd.length();
        boolean hex64 = length == 64 && isHex(pwd);
        if (!hex64 && (length < 8 || length > 63)) {
            return false;
        }
        for (int i = 0; i < length; i++) {
            char c = pwd.charAt(i);
            if (c < 0x20 || c > 0x7e) {
                return false;
            }
        }
        return true;
    }

    private static boolean isHex(String value) {
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            boolean digit = c >= '0' && c <= '9';
            boolean upper = c >= 'A' && c <= 'F';
            boolean lower = c >= 'a' && c <= 'f';
            if (!digit && !upper && !lower) {
                return false;
            }
        }
        return true;
    }

    static String credentialKey(String ssid, String pwd, int mode) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String material = ssid + "\0" + pwd + "\0" + mode;
            byte[] hash = digest.digest(material.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(Character.forDigit((b >>> 4) & 0xf, 16));
                hex.append(Character.forDigit(b & 0xf, 16));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
