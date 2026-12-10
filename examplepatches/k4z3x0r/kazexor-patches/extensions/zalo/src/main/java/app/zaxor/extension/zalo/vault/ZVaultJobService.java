/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.vault;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;

/**
 * Runs the upload queue when Zalo's process is not alive. Declared in the manifest by the ZVault
 * patch; JobScheduler starts Zalo's main process for it (attachBaseContext installs ZVault), so
 * media is backed up before Zalo's rolled deadline even if the app is never opened.
 *
 * <p>Two persisted periodic jobs exist only while the queue has unfinished items: the main one
 * every hour on an unmetered network (any network when Wi-Fi only is off), and, with Wi-Fi only on,
 * a 6-hour one on any network so items past the escalation age (3 days, 2 for large files) still
 * go out over mobile data. The worker applies the Wi-Fi/escalation rules per item either way.
 */
public final class ZVaultJobService extends JobService {
    static final String CLASS_NAME = "app.zaxor.extension.zalo.vault.ZVaultJobService";
    private static final String TAG = VaultServices.TAG;
    private static final int JOB_MAIN = 0x5a5611;
    private static final int JOB_ESCALATION = 0x5a5612;
    private static final long HOUR = 60L * 60 * 1000;
    /** Regular jobs get about 10 minutes; stop waiting a little before that. */
    private static final long BATCH_BUDGET_MS = 8 * 60 * 1000L;

    @Override
    public boolean onStartJob(JobParameters params) {
        Context context = getApplicationContext();
        try {
            VaultServices.install(context);
            if (!VaultServices.isMainProcess() || !VaultServices.active()) {
                sync(context);
                return false;
            }
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "job start failed", failure);
            return false;
        }
        ZaxorLog.i(Patch.CHAT_FILE_KEEPER, TAG, "job " + Integer.toHexString(params.getJobId()) + " started");
        Thread thread = new Thread(() -> {
            try {
                VaultWorker.runBatch(BATCH_BUDGET_MS);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.e(Patch.CHAT_FILE_KEEPER, TAG, "job batch failed", failure);
            } finally {
                jobFinished(params, false);
                ZaxorLog.i(Patch.CHAT_FILE_KEEPER, TAG, "job " + Integer.toHexString(params.getJobId()) + " finished");
            }
        }, "zvault-job");
        thread.setDaemon(true);
        thread.start();
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        // Queue state is persistent; the next period picks up whatever was interrupted.
        return false;
    }

    /**
     * Schedules or cancels the jobs to match the queue and settings. Cheap when nothing changes.
     * Worker thread only (reads SQLite).
     */
    static void sync(Context context) {
        try {
            JobScheduler scheduler = (JobScheduler) context.getSystemService(Context.JOB_SCHEDULER_SERVICE);
            if (scheduler == null) return;
            boolean wanted = VaultServices.active() && !VaultServices.store().unfinished(1).isEmpty();
            if (!wanted) {
                cancel(scheduler, JOB_MAIN);
                cancel(scheduler, JOB_ESCALATION);
                return;
            }
            boolean wifiOnly = VaultConfig.wifiOnly(context);
            ensure(context, scheduler, JOB_MAIN, HOUR,
                wifiOnly ? JobInfo.NETWORK_TYPE_UNMETERED : JobInfo.NETWORK_TYPE_ANY);
            if (wifiOnly) ensure(context, scheduler, JOB_ESCALATION, 6 * HOUR, JobInfo.NETWORK_TYPE_ANY);
            else cancel(scheduler, JOB_ESCALATION);
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "job scheduling failed", failure);
        }
    }

    private static void ensure(Context context, JobScheduler scheduler, int id, long period, int network) {
        JobInfo pending = scheduler.getPendingJob(id);
        if (pending != null && pending.getIntervalMillis() == period && pending.getNetworkType() == network) return;
        JobInfo.Builder builder = new JobInfo.Builder(id, new ComponentName(context.getPackageName(), CLASS_NAME))
            .setRequiredNetworkType(network)
            .setPeriodic(period)
            .setPersisted(true);
        int result = scheduler.schedule(builder.build());
        ZaxorLog.i(Patch.CHAT_FILE_KEEPER, TAG, "job " + Integer.toHexString(id) + " scheduled every "
            + (period / HOUR) + " h network=" + network + " result=" + result);
    }

    private static void cancel(JobScheduler scheduler, int id) {
        if (scheduler.getPendingJob(id) == null) return;
        scheduler.cancel(id);
        ZaxorLog.i(Patch.CHAT_FILE_KEEPER, TAG, "job " + Integer.toHexString(id) + " cancelled");
    }
}
