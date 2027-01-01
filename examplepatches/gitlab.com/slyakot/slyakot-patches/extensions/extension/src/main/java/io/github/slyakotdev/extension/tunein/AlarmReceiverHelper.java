package io.github.slyakotdev.extension.tunein;

import android.app.UiModeManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Parcelable;
import android.os.PowerManager;
import android.util.Log;

import java.util.concurrent.TimeUnit;

/**
 * Replaces the PairIP-virtualized AlarmReceiver.onReceive() on 43.0.1, which fires
 * TuneIn's sleep timer and alarm clock. The logic follows the readable 40.0 receiver
 * and its AlarmIntentHandler, mapped to the 43.0.1 class names.
 */
@SuppressWarnings("unused")
public final class AlarmReceiverHelper {
    private static final String TAG = "SlyakotTuneInAlarm";
    private static final String ALARM_CLOCK_ID = "ALARM_CLOCK_ID";
    private static final Class<?>[] CONTEXT = {Context.class};
    private static final Class<?>[] CONTEXT_INTENT = {Context.class, Intent.class};

    private AlarmReceiverHelper() {
    }

    public static void onReceive(Context context, Intent intent) {
        String action = intent == null ? null : intent.getAction();
        if (context == null || action == null) {
            return;
        }
        boolean sleepTimer = action.endsWith(".sleep_timer");
        boolean alarmStart = action.endsWith(".alarm_clock_start");
        boolean alarmEnd = action.endsWith(".alarm_clock_end");
        if (!sleepTimer && !alarmStart && !alarmEnd) {
            return;
        }

        ClassLoader cl = context.getClassLoader();
        Object timeManager;
        try {
            timeManager = TuneInBootstrap.callMethod(TuneInBootstrap.getStaticField(cl, "g5b", "f"),
                    "a", new Class<?>[]{Object.class}, context);
        } catch (Throwable t) {
            Log.e(TAG, "TimeManager is unavailable", t);
            return;
        }

        try {
            if (sleepTimer) {
                shutDownPlayback(context, cl);
            } else {
                Object alarmManager = TuneInBootstrap.getField(timeManager, "d");
                Long alarmId = (Long) TuneInBootstrap.callMethod(
                        alarmManager, "o", CONTEXT_INTENT, context, intent);
                if (alarmId != null && alarmStart) {
                    startAlarm(context, cl, timeManager, alarmManager, alarmId);
                } else if (alarmId != null) {
                    stopAlarmIfMatches(context, cl, alarmId);
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "Could not handle " + action, t);
        }

        // Mark the task as done, or schedule the next one for a repeating alarm.
        try {
            TuneInBootstrap.callMethod(TuneInBootstrap.getField(timeManager, "b"),
                    "d", CONTEXT_INTENT, context, intent);
        } catch (Throwable t) {
            Log.e(TAG, "Could not finish the task for " + action, t);
        }
    }

    private static void shutDownPlayback(Context context, ClassLoader cl) throws Exception {
        Intent shutdown = new Intent("tunein.audioservice.SHUTDOWN");
        shutdown.setPackage(context.getPackageName());
        Object broadcasts = TuneInBootstrap.callStatic(cl, "cg6", "a", CONTEXT, context);
        TuneInBootstrap.callMethod(broadcasts, "c", new Class<?>[]{Intent.class}, shutdown);
    }

    private static void startAlarm(Context context, ClassLoader cl, Object timeManager,
                                   Object alarmManager, long alarmId) throws Exception {
        UiModeManager uiMode = (UiModeManager) context.getSystemService(Context.UI_MODE_SERVICE);
        if (uiMode != null && uiMode.getCurrentModeType() == Configuration.UI_MODE_TYPE_CAR) {
            TuneInBootstrap.callMethod(alarmManager, "l",
                    new Class<?>[]{long.class, Context.class}, alarmId, context);
            return;
        }

        Object alarm = TuneInBootstrap.callStatic(cl, "t1a", "i",
                new Class<?>[]{long.class, Context.class}, alarmId, context);
        if (alarm == null) {
            return;
        }
        String guideId = (String) TuneInBootstrap.callMethod(alarm, "i", new Class<?>[0]);
        long duration = (Long) TuneInBootstrap.callMethod(alarm, "d", new Class<?>[0]);
        int volume = (Integer) TuneInBootstrap.callMethod(alarm, "k", new Class<?>[0]);

        acquireWakeLock(context, cl);

        // The monitor registers itself with the session, and releases the wake lock
        // once the station plays or the alarm times out.
        Context appContext = context.getApplicationContext();
        Object session = TuneInBootstrap.callStatic(cl, "ta0", "d", CONTEXT, context);
        TuneInBootstrap.newInstance(cl, "lj",
                new Class<?>[]{TuneInBootstrap.load(cl, "u00"), TuneInBootstrap.load(cl, "ta0"),
                        long.class, Context.class, long.class},
                TuneInBootstrap.getField(timeManager, "e"), session, duration, appContext, alarmId);

        Bundle extras = new Bundle();
        extras.putLong(ALARM_CLOCK_ID, alarmId);
        Object config = TuneInBootstrap.newInstance(
                cl, "com.tunein.player.model.TuneConfig", new Class<?>[0]);
        TuneInBootstrap.setField(config, "l", true); // volume fade-in
        TuneInBootstrap.setField(config, "k", volume);
        TuneInBootstrap.setField(config, "j", true); // no pre-roll
        TuneInBootstrap.setField(config, "m", 60); // failover seconds
        TuneInBootstrap.setField(config, "n", true); // do not dedupe
        TuneInBootstrap.setField(config, "o", extras);
        TuneInBootstrap.setField(config, "f", TuneInBootstrap.callMethod(
                TuneInBootstrap.getStaticField(cl, "zz", "g"), "I",
                new Class<?>[]{String.class, String.class}, "analytics.itemToken.alarm", null));

        Intent tune = (Intent) TuneInBootstrap.callStatic(cl, "nu5", "m",
                new Class<?>[]{Context.class, String.class, TuneInBootstrap.load(cl, "eh8")},
                context, "tunein.audioservice.INIT_TUNE",
                TuneInBootstrap.getStaticField(cl, "eh8", "g"));
        tune.putExtra("guideId", guideId);
        tune.putExtra("tuneConfig", (Parcelable) config);
        TuneInBootstrap.callStatic(cl, "s0a", "t", CONTEXT_INTENT, context, tune);

        Intent screen = new Intent();
        screen.setClassName(context.getPackageName(), "tunein.ui.activities.alarm.AlarmClockActivity");
        screen.putExtra(ALARM_CLOCK_ID, alarmId);
        screen.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(screen);
    }

    private static void stopAlarmIfMatches(Context context, ClassLoader cl, long alarmId) throws Exception {
        Object session = TuneInBootstrap.callStatic(cl, "ta0", "d", CONTEXT, context);
        Object audioSession = TuneInBootstrap.getField(session, "g");
        if (audioSession == null) {
            return;
        }
        Object status = TuneInBootstrap.getField(audioSession, "a");
        Bundle extras = status == null ? null : (Bundle) TuneInBootstrap.getField(status, "I");
        if (extras != null && extras.containsKey(ALARM_CLOCK_ID)
                && extras.getLong(ALARM_CLOCK_ID) == alarmId) {
            TuneInBootstrap.callMethod(session, "l", new Class<?>[0]);
        }
    }

    private static void acquireWakeLock(Context context, ClassLoader cl) throws Exception {
        // Shared with the app's own alarm monitor, which releases it.
        String receiver = "tunein.alarm.AlarmReceiver";
        PowerManager.WakeLock wakeLock =
                (PowerManager.WakeLock) TuneInBootstrap.getStaticField(cl, receiver, "a");
        if (wakeLock == null) {
            PowerManager power = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            if (power == null) {
                return;
            }
            wakeLock = power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "TuneIn:AlarmReceiver");
            TuneInBootstrap.setStaticField(cl, receiver, "a", wakeLock);
        }
        wakeLock.acquire(TimeUnit.MINUTES.toMillis(10));
    }
}
