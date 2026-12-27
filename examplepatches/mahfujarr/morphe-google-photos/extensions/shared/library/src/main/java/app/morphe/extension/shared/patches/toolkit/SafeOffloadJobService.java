package app.morphe.extension.shared.patches.toolkit;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import app.morphe.extension.shared.Logger;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Network-constrained JobScheduler background worker that verifies Safe Offload
 * re-uploads in a 2m-4m window instead of blocking threads with sleep polling.
 */
public final class SafeOffloadJobService extends JobService {
    public static final int JOB_ID = 0x4D50_534F; // 'MPSO'
    public static final long MIN_LATENCY_MS = 120_000L;      // 2 minutes
    public static final long OVERRIDE_DEADLINE_MS = 240_000L; // 4 minutes

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "SafeOffloadVerifyJob");
        t.setDaemon(true);
        return t;
    });

    private final AtomicBoolean cancelled = new AtomicBoolean(false);

    public static boolean scheduleVerification(Context context) {
        if (context == null) return false;
        Context app = context.getApplicationContext();
        try {
            JobScheduler scheduler = (JobScheduler) app.getSystemService(Context.JOB_SCHEDULER_SERVICE);
            if (scheduler == null) return false;
            ComponentName component = new ComponentName(app, SafeOffloadJobService.class);
            JobInfo info = new JobInfo.Builder(JOB_ID, component)
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setMinimumLatency(MIN_LATENCY_MS)
                    .setOverrideDeadline(OVERRIDE_DEADLINE_MS)
                    .build();
            return scheduler.schedule(info) == JobScheduler.RESULT_SUCCESS;
        } catch (Throwable t) {
            Logger.printException(() -> "Failed to schedule SafeOffloadJobService", t);
            return false;
        }
    }

    public static void cancelVerification(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        try {
            JobScheduler scheduler = (JobScheduler) app.getSystemService(Context.JOB_SCHEDULER_SERVICE);
            if (scheduler != null) {
                scheduler.cancel(JOB_ID);
            }
        } catch (Throwable ignored) {}
    }

    @Override
    public boolean onStartJob(JobParameters params) {
        cancelled.set(false);
        Context app = getApplicationContext();
        WORKER.execute(() -> {
            boolean stillPending = false;
            try {
                if (!cancelled.get()) {
                    stillPending = MediaExportEngine.getInstance(app).verifyPendingSafeOffloadOnce();
                }
            } catch (Throwable t) {
                Logger.printException(() -> "SafeOffloadJobService execution failed", t);
                stillPending = true;
            } finally {
                jobFinished(params, stillPending && !cancelled.get());
            }
        });
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        cancelled.set(true);
        return true; // Reschedule when constraints return.
    }
}
