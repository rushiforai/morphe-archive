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

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Offers Android's saved-network flow after WiFi Master resolves a password
 * for a successful connection. Android does not allow apps to add saved
 * networks silently; ACTION_WIFI_ADD_NETWORKS (API 30+) asks the user once
 * and then stores the credential as if it had been entered in Settings.
 *
 * <p>Starting that Settings panel requires a visible, resumed activity on
 * Android 14+: a background {@code Context.startActivity()} is dropped
 * silently by the background activity launch policy even when it does not
 * throw, and the app process can be in a foreground-service state without
 * any visible activity. The offer is therefore queued until an activity of
 * the app is resumed again, and only launches from that activity.
 */
public final class WiFiKeyPasswordSaver {

    static final int MODE_UNSUPPORTED = 0;
    static final int MODE_WPA2 = 1;
    static final int MODE_WPA3 = 2;

    private static final String TAG = "WiFiKeyPasswordSaver";
    // v2: older builds recorded the 30-day cooldown even when Android blocked
    // the background activity launch, so existing timestamps must not
    // suppress the repaired flow after an update.
    private static final String PREFS_NAME = "wifikey_system_saved_credentials_v2";
    private static final String PENDING_PREFS_NAME = "wifikey_pending_system_save";
    private static final String KEY_PENDING_SSID = "ssid";
    private static final String KEY_PENDING_PASSWORD = "password";
    private static final String KEY_PENDING_MODE = "mode";
    private static final String KEY_PENDING_QUEUED_AT = "queued_at";
    private static final long PROMPT_INTERVAL_MS = 30L * 24L * 60L * 60L * 1000L;

    private static final Object INSTALL_LOCK = new Object();
    private static final Runnable SHOW_PENDING_RUNNABLE = new Runnable() {
        @Override
        public void run() {
            showPendingOnMainThread();
        }
    };

    private static Context appContext;
    private static WeakReference<Activity> resumedActivity;
    private static Handler mainHandler;
    private static volatile boolean installed;

    private WiFiKeyPasswordSaver() {
    }

    /**
     * Binds the app context and registers activity lifecycle callbacks so a
     * queued offer is shown as soon as the app next comes to the foreground.
     * Injected into {@code WifiApp.onCreate()} through WiFiKeyExtraEntry.
     */
    public static void install(Context context) {
        if (context == null) {
            return;
        }
        Context application = context.getApplicationContext();
        Context resolved = application != null ? application : context;
        WiFiKeyExtraPreferences.init(resolved);
        synchronized (INSTALL_LOCK) {
            appContext = resolved;
            if (!installed && resolved instanceof Application) {
                try {
                    ((Application) resolved).registerActivityLifecycleCallbacks(new Lifecycle());
                    installed = true;
                } catch (Throwable throwable) {
                    Log.w(TAG, "Unable to register activity lifecycle callbacks", throwable);
                }
            }
        }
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
        Context application = context.getApplicationContext();
        final Context app = application != null ? application : context;
        install(app);
        long now = System.currentTimeMillis();
        SharedPreferences prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String key = credentialKey(ssid, pwd, mode);
        if (isPromptSuppressed(prefs, key, now)) {
            return;
        }
        savePending(
                app.getSharedPreferences(PENDING_PREFS_NAME, Context.MODE_PRIVATE),
                ssid,
                pwd,
                mode,
                now
        );
        schedulePendingPrompt();
    }

    private static void schedulePendingPrompt() {
        Handler handler = mainHandler();
        if (handler == null) {
            return;
        }
        handler.removeCallbacks(SHOW_PENDING_RUNNABLE);
        handler.post(SHOW_PENDING_RUNNABLE);
    }

    private static Handler mainHandler() {
        synchronized (INSTALL_LOCK) {
            if (mainHandler == null) {
                try {
                    mainHandler = new Handler(Looper.getMainLooper());
                } catch (Throwable throwable) {
                    Log.w(TAG, "Unable to access the main looper", throwable);
                    return null;
                }
            }
            return mainHandler;
        }
    }

    private static void showPendingOnMainThread() {
        try {
            Context app = appContext;
            if (app == null) {
                return;
            }
            SharedPreferences pendingPrefs =
                    app.getSharedPreferences(PENDING_PREFS_NAME, Context.MODE_PRIVATE);
            Pending pending = readPending(pendingPrefs);
            if (pending == null) {
                return;
            }
            if (!WiFiKeyExtraRuntime.savePasswordToSystem()) {
                clearPending(pendingPrefs);
                return;
            }
            Activity activity = resumedActivity != null ? resumedActivity.get() : null;
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                // No resumed activity: keep the pending credential and wait for
                // the next onActivityResumed callback so Android allows the
                // Settings panel to open.
                return;
            }
            SharedPreferences prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String key = credentialKey(pending.ssid, pending.password, pending.mode);
            long now = System.currentTimeMillis();
            if (isPromptSuppressed(prefs, key, now)) {
                clearPending(pendingPrefs);
                return;
            }
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                clearPending(pendingPrefs);
                recordPrompt(prefs, key, now);
                Toast.makeText(
                        activity,
                        "Android 11+ is required to save this network in system settings.",
                        Toast.LENGTH_LONG
                ).show();
                return;
            }
            boolean opened = WiFiKeyPasswordSaverApi30.openAddNetworkScreen(
                    activity,
                    pending.ssid,
                    pending.password,
                    pending.mode == MODE_WPA3
            );
            clearPending(pendingPrefs);
            if (opened) {
                recordPrompt(prefs, key, now);
            } else {
                Log.w(TAG, "Unable to open the system saved-network prompt");
                Toast.makeText(
                        activity,
                        "Unable to open the system saved-network prompt for this network.",
                        Toast.LENGTH_LONG
                ).show();
            }
        } catch (Throwable throwable) {
            Log.w(TAG, "Unable to offer system saved-network prompt", throwable);
        }
    }

    private static final class Lifecycle implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityResumed(Activity activity) {
            if (activity == null) {
                return;
            }
            resumedActivity = new WeakReference<>(activity);
            schedulePendingPrompt();
        }

        @Override
        public void onActivityPaused(Activity activity) {
            Activity current = resumedActivity != null ? resumedActivity.get() : null;
            if (current == null || current == activity) {
                resumedActivity = null;
            }
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            Activity current = resumedActivity != null ? resumedActivity.get() : null;
            if (current == activity) {
                resumedActivity = null;
            }
        }
    }

    @SuppressLint("ApplySharedPref")
    static void savePending(
            SharedPreferences preferences,
            String ssid,
            String password,
            int mode,
            long queuedAt
    ) {
        if (preferences == null) {
            return;
        }
        // commit() so the queued credential survives the app being killed
        // while it is in the background, before the next app launch.
        preferences.edit()
                .putString(KEY_PENDING_SSID, ssid)
                .putString(KEY_PENDING_PASSWORD, password)
                .putInt(KEY_PENDING_MODE, mode)
                .putLong(KEY_PENDING_QUEUED_AT, queuedAt)
                .commit();
    }

    static Pending readPending(SharedPreferences preferences) {
        if (preferences == null) {
            return null;
        }
        String ssid = preferences.getString(KEY_PENDING_SSID, null);
        String password = preferences.getString(KEY_PENDING_PASSWORD, null);
        int mode = preferences.getInt(KEY_PENDING_MODE, MODE_UNSUPPORTED);
        long queuedAt = preferences.getLong(KEY_PENDING_QUEUED_AT, 0L);
        if (ssid == null || ssid.isEmpty() || password == null || password.isEmpty()) {
            return null;
        }
        if ((mode != MODE_WPA2 && mode != MODE_WPA3) || !isValidPassphrase(password)) {
            return null;
        }
        if (queuedAt <= 0L) {
            return null;
        }
        return new Pending(ssid, password, mode, queuedAt);
    }

    static void clearPending(SharedPreferences preferences) {
        if (preferences == null) {
            return;
        }
        preferences.edit()
                .remove(KEY_PENDING_SSID)
                .remove(KEY_PENDING_PASSWORD)
                .remove(KEY_PENDING_MODE)
                .remove(KEY_PENDING_QUEUED_AT)
                .apply();
    }

    static boolean isPromptSuppressed(
            SharedPreferences preferences,
            String credentialKey,
            long now
    ) {
        if (preferences == null || credentialKey == null) {
            return false;
        }
        return isPromptSuppressed(preferences.getLong(credentialKey, 0L), now);
    }

    static boolean isPromptSuppressed(long lastPrompt, long now) {
        return lastPrompt > 0L && now >= lastPrompt && now - lastPrompt < PROMPT_INTERVAL_MS;
    }

    static void recordPrompt(SharedPreferences preferences, String credentialKey, long now) {
        if (preferences == null || credentialKey == null) {
            return;
        }
        preferences.edit().putLong(credentialKey, now).apply();
    }

    static final class Pending {
        final String ssid;
        final String password;
        final int mode;
        final long queuedAt;

        Pending(String ssid, String password, int mode, long queuedAt) {
            this.ssid = ssid;
            this.password = password;
            this.mode = mode;
            this.queuedAt = queuedAt;
        }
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
