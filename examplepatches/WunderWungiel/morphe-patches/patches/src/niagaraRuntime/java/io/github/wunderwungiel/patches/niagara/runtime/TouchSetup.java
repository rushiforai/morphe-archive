package io.github.wunderwungiel.patches.niagara.runtime;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.provider.Settings;
import android.util.Log;

/**
 * Keeps what {@link TouchOverlay} and {@link ClosingAnimation} need in place: WRITE_SECURE_SETTINGS and Niagara's
 * accessibility service. All methods run on the main thread.
 *
 * <p>The permission comes from adb or, if Shizuku is running, from there. With it, a service that Android turned
 * off or marked as crashed is turned on again. A service that was never on stays off.
 */
final class TouchSetup implements Runnable {
    private static final String TAG = "NiagaraTouchSetup";
    private static final String PERMISSION = "android.permission.WRITE_SECURE_SETTINGS";
    private static final String SERVICE = "bitpit.launcher.lock_screen.LockScreenService";
    private static final String SERVICES = "enabled_accessibility_services";
    private static final String PREFERENCES = "wunder_touch_setup";
    private static final String WAS_ON = "service_was_on";
    private static final String RESTORED = "service_restored_at";
    private static final String RESTARTING = "service_restarting";
    /** Each attempt starts a process, so give up when the permission keeps being refused. */
    private static final int MAX_FAILURES = 3;
    /** Leaves Android time to connect the service after a start. */
    private static final long DELAY_MS = 5000;
    /** Android has to notice that the service is off before it is turned on again. */
    private static final long RESTART_MS = 1000;
    /** Turned off again this soon after it was restored, it was the user, so it stays off. */
    private static final long USER_CHOICE_MS = 24 * 60 * 60 * 1000L;

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());
    private static TouchSetup pending;
    private static boolean restarted;
    private static boolean requesting;
    private static int failures;

    private final Context context;

    private TouchSetup(Context context) {
        this.context = context;
    }

    static void onServiceConnected(Context context) {
        preferences(context).edit().putBoolean(WAS_ON, true).apply();
    }

    static void onHomeFocusChanged(Activity home, boolean hasFocus) {
        if (pending != null) {
            HANDLER.removeCallbacks(pending);
            pending = null;
        }
        if (hasFocus && "samsung".equalsIgnoreCase(Build.MANUFACTURER)) {
            pending = new TouchSetup(home.getApplicationContext());
            HANDLER.postDelayed(pending, DELAY_MS);
        }
    }

    @Override
    public void run() {
        pending = null;
        try {
            if (context.checkPermission(PERMISSION, Process.myPid(), Process.myUid())
                    == PackageManager.PERMISSION_GRANTED) {
                checkService();
            } else if (!requesting && failures < MAX_FAILURES && ShizukuAccess.isGranted(context)) {
                requesting = true;
                ShizukuAccess.call(context, ShellService.GRANT_SETTINGS,
                        data -> data.writeString(context.getPackageName()),
                        (success, reached) -> {
                            requesting = false;
                            Log.i(TAG, "Permission from Shizuku: " + success);
                            if (success) {
                                // Counts as a failure if the permission is still missing, so this cannot loop.
                                failures++;
                                run();
                            } else if (reached) {
                                failures++;
                            }
                        });
            }
        } catch (Throwable error) {
            Log.w(TAG, "Cannot check the setup", error);
        }
    }

    private void checkService() {
        if (TouchOverlay.isConnected()) {
            return;
        }
        SharedPreferences preferences = preferences(context);
        if (EnabledServices.contains(enabled(), context.getPackageName(), SERVICE)) {
            // Android calls this a crashed service. It often happens after an update of the app.
            if (!restarted) {
                restarted = true;
                // If Niagara dies before the second step, the next check finds the service off and restores it.
                preferences.edit().putBoolean(WAS_ON, true).putBoolean(RESTARTING, true).commit();
                enable(EnabledServices.without(enabled(), context.getPackageName(), SERVICE));
                HANDLER.postDelayed(this::turnOn, RESTART_MS);
                Log.i(TAG, "Restarting the accessibility service");
            }
            return;
        }
        if (preferences.getBoolean(RESTARTING, false)) {
            turnOn();
            return;
        }
        if (!preferences.getBoolean(WAS_ON, false)) {
            return;
        }
        long now = System.currentTimeMillis();
        if (Math.abs(now - preferences.getLong(RESTORED, 0)) < USER_CHOICE_MS) {
            preferences.edit().remove(WAS_ON).remove(RESTORED).apply();
            Log.i(TAG, "Leaving the accessibility service off");
            return;
        }
        preferences.edit().putLong(RESTORED, now).commit();
        turnOn();
        Log.i(TAG, "Turned the accessibility service on again");
    }

    private void turnOn() {
        try {
            // Read again: another app's service may have changed in the meantime.
            enable(EnabledServices.with(enabled(), context.getPackageName(), SERVICE));
            Settings.Secure.putInt(context.getContentResolver(), Settings.Secure.ACCESSIBILITY_ENABLED, 1);
            preferences(context).edit().remove(RESTARTING).commit();
        } catch (Throwable error) {
            Log.w(TAG, "Cannot turn the accessibility service on", error);
        }
    }

    private String enabled() {
        return Settings.Secure.getString(context.getContentResolver(), SERVICES);
    }

    private void enable(String services) {
        ContentResolver resolver = context.getContentResolver();
        Settings.Secure.putString(resolver, SERVICES, services);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }
}
