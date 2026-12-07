package app.morphe.extension.ghome.events;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;

import java.util.concurrent.TimeUnit;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Saves events while the app is closed: on a camera push, every 30 minutes in case a push is
 * missed, and when Wi-Fi is back for videos waiting for it. The job makes the app fetch recent
 * events (EventFetch); EventSaver saves them as usual.
 */
@SuppressWarnings("unused")
public final class BackgroundSaver extends JobService {
    private static final int PERIODIC = 0x4D6F7200;
    private static final int NOW = PERIODIC + 1;
    private static final int WIFI = PERIODIC + 2;
    /** Its own id: scheduling the running job's id would stop it. */
    private static final int CHECK = PERIODIC + 3;
    private static final long MAX_RUN_MILLIS = TimeUnit.MINUTES.toMillis(8);
    private static final long INTERVAL_MILLIS = TimeUnit.MINUTES.toMillis(30);

    private static volatile boolean stopped;

    /** Schedules the periodic job, or cancels the jobs when no camera saves anything. */
    public static void schedule(Context context) {
        try {
            JobScheduler scheduler = context.getSystemService(JobScheduler.class);
            HomeNotificationListener.enableIfCloned(context);
            if (!EventFetch.anySaving(context)) {
                scheduler.cancel(PERIODIC);
                scheduler.cancel(WIFI);
                return;
            }
            JobInfo pending = scheduler.getPendingJob(PERIODIC);
            if (pending != null && pending.getIntervalMillis() == INTERVAL_MILLIS) return;
            scheduler.schedule(new JobInfo.Builder(PERIODIC, component(context))
                    .setPeriodic(INTERVAL_MILLIS)
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPersisted(true)
                    .build());
        } catch (Exception ex) {
            Logger.printException(() -> "BackgroundSaver schedule failure", ex);
        }
    }

    /** Injection point. A push arrived (camera events come as pushes): save now. */
    public static void onPush(Object message) {
        try {
            Context context = Utils.getContext();
            if (context == null) return;
            Logger.printDebug(() -> "BackgroundSaver push");
            checks = 0;
            schedule(context);
            JobScheduler scheduler = context.getSystemService(JobScheduler.class);
            // The event may not be listed yet on the first fetch: look again later.
            checkAgain(context);
            // One at a time: a burst of pushes is one save.
            if (scheduler.getPendingJob(NOW) != null) return;
            // A few seconds later: the event's clip needs a moment on Google's side.
            scheduler.schedule(new JobInfo.Builder(NOW, component(context))
                    .setMinimumLatency(TimeUnit.SECONDS.toMillis(20))
                    .setOverrideDeadline(TimeUnit.SECONDS.toMillis(60))
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .build());
        } catch (Exception ex) {
            Logger.printException(() -> "BackgroundSaver push failure", ex);
        }
    }

    private static final int MAX_CHECKS = 8;
    private static volatile int checks;

    /** Fetches again in 2 minutes (an event not listed yet, or still recording), a few times after each push. */
    static void checkAgain(Context context) {
        try {
            JobScheduler scheduler = context.getSystemService(JobScheduler.class);
            if (checks >= MAX_CHECKS || scheduler.getPendingJob(CHECK) != null) return;
            checks++;
            scheduler.schedule(new JobInfo.Builder(CHECK, component(context))
                    .setMinimumLatency(TimeUnit.MINUTES.toMillis(2))
                    // Runs by then even when Android holds back a rarely opened app's jobs.
                    .setOverrideDeadline(TimeUnit.MINUTES.toMillis(3))
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .build());
        } catch (Exception ex) {
            Logger.printException(() -> "BackgroundSaver check again failure", ex);
        }
    }

    /** Saves now (a camera's saving settings changed): fetches its events and downloads their clips. */
    public static void saveNow(Context context) {
        try {
            schedule(context);
            context.getSystemService(JobScheduler.class).schedule(new JobInfo.Builder(NOW, component(context))
                    .setOverrideDeadline(TimeUnit.SECONDS.toMillis(5))
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .build());
        } catch (Exception ex) {
            Logger.printException(() -> "BackgroundSaver save now failure", ex);
        }
    }

    /** Runs when the phone is on an unmetered network: videos waiting for Wi-Fi. */
    static void waitForWifi(Context context) {
        try {
            context.getSystemService(JobScheduler.class).schedule(new JobInfo.Builder(WIFI, component(context))
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_UNMETERED)
                    .setPersisted(true)
                    .build());
        } catch (Exception ex) {
            Logger.printException(() -> "BackgroundSaver Wi-Fi job failure", ex);
        }
    }

    private static ComponentName component(Context context) {
        return new ComponentName(context, BackgroundSaver.class);
    }

    @Override
    public boolean onStartJob(JobParameters params) {
        Context context = getApplicationContext();
        Utils.setContext(context);
        stopped = false;
        new Thread(() -> {
            try {
                Logger.printDebug(() -> "BackgroundSaver job " + params.getJobId());
                // Applies a changed interval, or cancels the jobs once nothing is saved.
                schedule(context);
                EventStore.cleanUp(context);
                // Waiting videos first (they may be close to Google's 3 hour limit), then new events.
                if (EventSaver.onWifi(context)) EventSaver.resumePaused();
                // Also after a restart, when the waiting videos were forgotten: they come back paused,
                // or download right away on Wi-Fi.
                EventFetch.fetch(context);
                long deadline = System.currentTimeMillis() + MAX_RUN_MILLIS;
                // Let the downloads finish (they run on EventSaver's thread).
                Thread.sleep(3000);
                while (!stopped && !EventSaver.idle() && System.currentTimeMillis() < deadline) Thread.sleep(2000);
            } catch (Exception ex) {
                Logger.printException(() -> "BackgroundSaver job failure", ex);
            }
            if (!stopped) jobFinished(params, false);
        }, "MorpheBackgroundSaver").start();
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        // Stopped by Android (constraints, time): try again later.
        stopped = true;
        return params.getJobId() != PERIODIC;
    }
}
