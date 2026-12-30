package app.template.extension.zalo.schedule;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/** Entry points of the Schedule messages patch that belong to no screen. */
public final class ScheduleMessages {
    private ScheduleMessages() { }

    private static final String TAG = "ScheduleMessages";
    private static boolean installed;

    /** Called from {@code MainApplication.attachBaseContext}, in every process. */
    public static void install(Context context) {
        try {
            if (!(context instanceof Application) || installed
                || !context.getPackageName().equals(Application.getProcessName())) return;
            installed = true;
            // attachBaseContext is too early for Zalo's own classes.
            new Handler(Looper.getMainLooper()).post(() -> started((Application) context));
        } catch (Throwable failure) {
            NezumiLog.swallowed(Patch.SCHEDULE_MESSAGES, TAG, "install failed", failure);
        }
    }

    private static void started(Application application) {
        new Thread(() -> {
            ScheduleStore.deleteStaleFiles(application);
            // Whatever became due while the app was held back or stopped, then the next alarm.
            if (!ScheduleStore.isEmpty(application)) ScheduleRunner.run(application);
        }, "nezumi-schedule").start();
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                // Another account signed in: its messages are the ones to watch now.
                String account = ZaloEnv.currentAccount(Patch.SCHEDULE_MESSAGES);
                String armed = ScheduleRunner.armedAccount;
                if (account == null || account.isEmpty() || account.equals(armed)) return;
                ScheduleRunner.armedAccount = account;
                new Thread(() -> {
                    if (!ScheduleStore.isEmpty(application)) ScheduleRunner.run(application);
                }, "nezumi-schedule").start();
            }

            @Override public void onActivityCreated(Activity activity, Bundle state) { }
            @Override public void onActivityStarted(Activity activity) { }
            @Override public void onActivityPaused(Activity activity) { }
            @Override public void onActivityStopped(Activity activity) { }
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
            @Override public void onActivityDestroyed(Activity activity) { }
        });
    }

    static boolean isEnabled(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.SCHEDULE_MESSAGES, true);
    }

    /** The settings switch: off keeps the messages and stops the alarm. */
    public static void setEnabled(Context context, boolean enabled) {
        NezumiPrefs.of(context).edit().putBoolean(NezumiPrefs.SCHEDULE_MESSAGES, enabled).apply();
        ScheduleRunner.start(context.getApplicationContext());
    }

    /** Stores a new or changed message and sets the alarm. Any thread. */
    static void commit(Context context, ScheduledMessage message) {
        ScheduleStore.save(context, message);
        ScheduleNotifier.cancel(context, message);
        ScheduleAlarm.arm(context, message.account);
    }

    /** Does nothing once the message is being sent. */
    static void cancel(Context context, ScheduledMessage message) {
        synchronized (ScheduleStore.class) {
            if (message.sending) return;
            ScheduleStore.remove(context, message);
        }
        ScheduleNotifier.cancel(context, message);
        ScheduleAlarm.arm(context, message.account);
    }

    /** How many messages of the signed-in account wait, in one chat or ({@code uid} null) in all. */
    public static int count(Context context, String uid) {
        int count = 0;
        for (ScheduledMessage message : ScheduleStore.of(context, ZaloEnv.currentAccount(Patch.SCHEDULE_MESSAGES))) {
            if (uid == null || uid.equals(message.uid)) count++;
        }
        return count;
    }

    /** "4 tin, gần nhất 20:00 hôm nay". */
    public static String summary(Context context) {
        boolean vi = vi(context);
        int count = count(context, null);
        String all = vi ? count + " tin" : count + (count == 1 ? " message" : " messages");
        long now = System.currentTimeMillis();
        for (ScheduledMessage message : ScheduleStore.of(context, ZaloEnv.currentAccount(Patch.SCHEDULE_MESSAGES))) {
            if (message.at > now && (message.repeats() || !message.failed)) {
                return all + (vi ? ", gần nhất " : ", next ") + ScheduleLabels.time(context, message.at, vi);
            }
        }
        return all;
    }

    static boolean vi(Context context) {
        return ZaloEnv.isVietnamese(Patch.SCHEDULE_MESSAGES, context);
    }

    /** Any thread. */
    static void toast(Context context, String text) {
        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(context, text, Toast.LENGTH_LONG).show());
    }
}
