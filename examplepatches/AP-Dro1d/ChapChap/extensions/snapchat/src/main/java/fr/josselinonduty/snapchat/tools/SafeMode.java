package fr.josselinonduty.snapchat.tools;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Bettercord-style crash-loop guard. Three process starts inside 45 seconds without surviving
 * 15 seconds each means Snapchat is crash-looping; pause all optional effects so the user can
 * open the hub and recover instead of being locked out.
 */
public final class SafeMode {
    private static final String TAG = "ChapChapSafeMode";
    private static final String FILE = "fr.josselinonduty.snapchat.bootguard";
    private static final long WINDOW_MS = 45_000L;
    private static final long HEALTHY_DELAY_MS = 15_000L;
    private static final int MAX_ATTEMPTS = 3;

    private SafeMode() {}

    public static void onProcessStart(Application app) {
        if (app == null) return;
        try {
            if (!Prefs.getBool(Prefs.CRASH_SAFE_MODE, true)) {
                app.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().clear().apply();
                return;
            }
            final SharedPreferences sp = app.getSharedPreferences(FILE, Context.MODE_PRIVATE);
            long now = System.currentTimeMillis();
            long previous = sp.getLong(Prefs.BC_BOOT_TS, 0L);
            int attempts = sp.getInt(Prefs.BC_BOOT_ATTEMPTS, 0);
            attempts = (previous > 0L && now - previous >= 0L && now - previous < WINDOW_MS) ? attempts + 1 : 1;
            sp.edit().putLong(Prefs.BC_BOOT_TS, now).putInt(Prefs.BC_BOOT_ATTEMPTS, attempts).apply();
            if (attempts >= MAX_ATTEMPTS && !Prefs.getBool(Prefs.BC_PAUSED, false)) {
                Prefs.setBool(Prefs.BC_PAUSED, true);
                Prefs.setLong(Prefs.BC_SAFE_MODE_AT, now);
                Log.w(TAG, "Crash-loop detected (" + attempts + " starts within 45s): paused optional effects");
            }
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    sp.edit().putInt(Prefs.BC_BOOT_ATTEMPTS, 0).apply();
                } catch (Throwable ignored) {
                }
            }, HEALTHY_DELAY_MS);
        } catch (Throwable ignored) {
        }
    }
}
