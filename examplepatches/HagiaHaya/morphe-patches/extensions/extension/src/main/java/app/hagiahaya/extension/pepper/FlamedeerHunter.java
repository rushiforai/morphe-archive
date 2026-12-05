package app.hagiahaya.extension.pepper;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.SystemClock;

import androidx.annotation.Nullable;

import app.hagiahaya.extension.pepper.api.PepperApi;
import app.hagiahaya.extension.pepper.settings.Settings;
import app.hagiahaya.extension.shared.Logger;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * While a Flamedeer hunt runs, the server can only report a Flamedeer with a request of the app.
 * When the app made no request for the interval chosen in the settings, such as while it is idle
 * or in the background, this makes one, so a Flamedeer is found anyway.
 * <p>
 * Android freezes the app soon after it goes to the background, so an alarm wakes it up for that.
 * If Android ends the app, it waits until the app is opened again, as it can only make requests
 * as the user with the HTTP client of the app.
 */
final class FlamedeerHunter {

    /**
     * An alarm can go off up to this part of the interval early.
     */
    private static final int EARLY_ALARM_DIVISOR = 2;

    private static final String APP_PREFERENCES = "pepper_preferences";

    private static final String HUNT_TOKEN = "pepper_mascotcard_configuration_token";

    private static final String NO_HUNT_TOKEN = "NO_MASCOTCARD";

    /**
     * A small request of the signed-in user, which the server checks for a Flamedeer like any other.
     */
    private static final String REQUEST_PATH = "user";

    private static final long CHECK_PERIOD_SECONDS = 30;

    @Nullable
    private static Context applicationContext;

    @Nullable
    private static SharedPreferences appPreferences;

    @Nullable
    private static ScheduledExecutorService executor;

    private FlamedeerHunter() {
    }

    /**
     * Starts the background checks, unless the hunt is turned off or background searching is,
     * in which case this does nothing: no thread, no alarm. A later change of the settings needs
     * the app to restart to take effect here, the same as most other settings of the patches.
     */
    static synchronized void start(Context context) {
        if (executor != null) {
            return;
        }
        if (Settings.getFlamedeerMode() == Settings.FLAMEDEER_MODE_OFF
                || Settings.getFlamedeerSearchInterval() <= 0) {
            return;
        }

        applicationContext = context.getApplicationContext();
        appPreferences = context.getSharedPreferences(APP_PREFERENCES, Context.MODE_PRIVATE);
        executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
            final Thread thread = new Thread(runnable, "FlamedeerHunter");
            thread.setDaemon(true);
            return thread;
        });
        executor.scheduleWithFixedDelay(() -> check(false),
                CHECK_PERIOD_SECONDS, CHECK_PERIOD_SECONDS, TimeUnit.SECONDS);
    }

    /**
     * Called by {@link FlamedeerAlarmReceiver} when the alarm goes off.
     */
    static void onAlarm(Runnable onDone) {
        final ScheduledExecutorService currentExecutor = executor;
        if (currentExecutor == null) {
            onDone.run();
            return;
        }
        currentExecutor.execute(() -> {
            try {
                check(true);
            } finally {
                onDone.run();
            }
        });
    }

    private static void check(boolean fromAlarm) {
        final long intervalMillis = TimeUnit.MINUTES.toMillis(Settings.getFlamedeerSearchInterval());
        try {
            if (intervalMillis <= 0
                    || Settings.getFlamedeerMode() == Settings.FLAMEDEER_MODE_OFF
                    || !isHuntRunning()
                    || !PepperApi.isReady()) {
                return;
            }

            // An alarm can go off a little early.
            final long idleMillis = SystemClock.elapsedRealtime() - PepperApi.getLastCallTime();
            if (idleMillis >= (fromAlarm ? intervalMillis / EARLY_ALARM_DIVISOR : intervalMillis)) {
                Logger.printInfo(() -> "Looking for a Flamedeer");
                PepperApi.get(REQUEST_PATH);
            }
        } catch (Exception ex) {
            Logger.printWarning(() -> "Failed to look for a Flamedeer", ex);
        } finally {
            scheduleAlarm(intervalMillis);
        }
    }

    /**
     * Sets the alarm to go off after the interval, or cancels it if there is nothing to look for.
     * While the app runs, the checks keep moving the alarm, so it only goes off when the app is frozen.
     */
    private static void scheduleAlarm(long intervalMillis) {
        try {
            final Context context = applicationContext;
            if (context == null) {
                return;
            }
            final AlarmManager alarmManager = context.getSystemService(AlarmManager.class);
            final PendingIntent alarm = PendingIntent.getBroadcast(context, 0,
                    new Intent(context, FlamedeerAlarmReceiver.class),
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            if (intervalMillis <= 0
                    || Settings.getFlamedeerMode() == Settings.FLAMEDEER_MODE_OFF
                    || !isHuntRunning()
                    || !PepperApi.isReady()) {
                alarmManager.cancel(alarm);
                return;
            }
            alarmManager.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    SystemClock.elapsedRealtime() + intervalMillis, alarm);
        } catch (Exception ex) {
            Logger.printException(() -> "Failed to set the alarm to look for a Flamedeer", ex);
        }
    }

    /**
     * @return If a hunt runs, as the app only saves the token of the hunt then.
     */
    private static boolean isHuntRunning() {
        final SharedPreferences preferences = appPreferences;
        if (preferences == null) {
            return false;
        }
        final String token = preferences.getString(HUNT_TOKEN, null);
        return token != null && !token.isEmpty() && !token.equals(NO_HUNT_TOKEN);
    }
}
