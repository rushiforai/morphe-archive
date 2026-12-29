package app.morphe.extension.newx.misc;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.time.LocalDate;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.shared.StringRef;

/** Counts time with X in the foreground and shows a reminder when the chosen daily limit is used up. */
@SuppressWarnings("deprecation")
public final class DailyTimeLimit implements Application.ActivityLifecycleCallbacks {
    private static final String SETTING = "newx.advanced.daily_limit";
    private static final String OFF = "off";
    private static final long TICK_MS = 10_000;
    private static final long EXTENSION_MS = 5 * 60_000;
    private static boolean installed;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = this::onTick;
    private final SharedPreferences preferences;
    private Activity resumed;
    private AlertDialog dialog;
    private long countedUntil;

    private DailyTimeLimit(Context context) {
        preferences = context.getSharedPreferences("piko_newx_daily_limit", Context.MODE_PRIVATE);
    }

    /** Injection point: start of the application's onCreate. */
    public static void install(Context context) {
        if (installed || !(context instanceof Application application)) return;
        installed = true;
        try {
            application.registerActivityLifecycleCallbacks(new DailyTimeLimit(application));
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to install the daily time limit", exception);
        }
    }

    /** Null when the limit is off or unreadable. */
    static Long limitMillis(String choice) {
        if (choice == null || OFF.equals(choice)) return null;
        try {
            long minutes = Long.parseLong(choice);
            return minutes > 0 ? minutes * 60_000 : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    static boolean isReached(long usedMillis, long extraMillis, Long limitMillis) {
        return limitMillis != null && usedMillis >= limitMillis + extraMillis;
    }

    @Override
    public void onActivityResumed(Activity activity) {
        resumed = activity;
        countedUntil = SystemClock.elapsedRealtime();
        handler.removeCallbacks(tick);
        onTick();
    }

    @Override
    public void onActivityPaused(Activity activity) {
        if (resumed != activity) return;
        handler.removeCallbacks(tick);
        count();
        resumed = null;
        dismiss();
    }

    private void onTick() {
        if (resumed == null) return;
        try {
            count();
            Long limit = limitMillis(SettingsRegistry.getStringOrDefault(SETTING, OFF));
            if (isReached(preferences.getLong("used", 0), preferences.getLong("extra", 0), limit)) show();
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to check the daily time limit", exception);
        }
        handler.postDelayed(tick, TICK_MS);
    }

    private void count() {
        long now = SystemClock.elapsedRealtime();
        long elapsed = Math.max(0, now - countedUntil);
        countedUntil = now;
        String today = LocalDate.now().toString();
        SharedPreferences.Editor editor = preferences.edit();
        if (today.equals(preferences.getString("day", null))) {
            editor.putLong("used", preferences.getLong("used", 0) + elapsed);
        } else {
            editor.putString("day", today).putLong("used", 0).putLong("extra", 0);
        }
        editor.apply();
    }

    private void show() {
        if (dialog != null || resumed.isFinishing()) return;
        Activity activity = resumed;
        dialog = new AlertDialog.Builder(activity)
                .setTitle(StringRef.str("piko_newx_daily_limit_reached_title"))
                .setMessage(StringRef.str("piko_newx_daily_limit_reached_message"))
                .setCancelable(false)
                .setPositiveButton(StringRef.str("piko_newx_daily_limit_close"), (ignored, which) -> {
                    dialog = null;
                    activity.finishAndRemoveTask();
                })
                .setNegativeButton(StringRef.str("piko_newx_daily_limit_more"), (ignored, which) -> {
                    dialog = null;
                    extend();
                })
                .show();
    }

    /** Grants five minutes from now, also when the limit was passed long ago. */
    private void extend() {
        Long limit = limitMillis(SettingsRegistry.getStringOrDefault(SETTING, OFF));
        if (limit == null) return;
        long over = Math.max(0, preferences.getLong("used", 0) - limit);
        preferences.edit().putLong("extra", over + EXTENSION_MS).apply();
    }

    private void dismiss() {
        if (dialog != null) dialog.dismiss();
        dialog = null;
    }

    @Override public void onActivityCreated(Activity activity, Bundle state) { }
    @Override public void onActivityStarted(Activity activity) { }
    @Override public void onActivityStopped(Activity activity) { }
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
    @Override public void onActivityDestroyed(Activity activity) { }
}
