/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.web;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.mix.extension.syncforreddit.settings.MorpheSettings;
import app.mix.extension.syncforreddit.settings.SyncPreferences;
import app.morphe.extension.shared.Utils;

/** The 12-hourly check of every stored account's website session, with Background refresh on. */
@SuppressWarnings("unused")
public final class WebSessionRefreshJob extends JobService {
    private static final int JOB_ID = 0x4d5753;
    private static final long PERIOD_MS = 12L * 60 * 60 * 1000;
    private static final String TAG = "MixWebSession";
    private static final String BACKGROUND_KEY = "morphe_web_background";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    static void schedule() {
        Context context = Utils.getContext();
        JobScheduler scheduler = (JobScheduler) context.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if (scheduler == null) return;
        for (JobInfo job : scheduler.getAllPendingJobs()) {
            if (job.getId() == JOB_ID) return;
        }
        JobInfo job = new JobInfo.Builder(JOB_ID,
                new ComponentName(context, WebSessionRefreshJob.class))
                .setPeriodic(PERIOD_MS).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).build();
        if (scheduler.schedule(job) != JobScheduler.RESULT_SUCCESS) {
            Log.w(TAG, "could not schedule web-session refresh");
        }
    }

    @Override
    public boolean onStartJob(JobParameters params) {
        executor.execute(() -> {
            try {
                String selected = WebCredentials.currentAccount();
                if (selected == null) return;
                boolean selectedNeedsLogin = false;
                List<String> expired = new ArrayList<>();
                WebViewTransport.SESSION_LOCK.lock();
                try {
                    WebSiteStorage.trimIfLarge();
                    // The selected account's live session may not be in the saved store yet.
                    List<String> accounts = WebSessions.storedAccounts();
                    boolean listed = false;
                    for (String account : accounts) listed |= account.equalsIgnoreCase(selected);
                    if (!listed) accounts.add(0, selected);
                    for (String account : accounts) {
                        if (!MorpheSettings.withDefaults(SyncPreferences.forAccount(account)).getBoolean(BACKGROUND_KEY, false)) {
                            Log.i(TAG, "web-session maintenance off for " + (account.equalsIgnoreCase(selected)
                                    ? "the selected account" : "a stored account"));
                            continue;
                        }
                        if (!selected.equalsIgnoreCase(WebCredentials.currentAccount())) return;
                        if (account.equalsIgnoreCase(selected)) {
                            selectedNeedsLogin = WebSessionHealth.checkSelected(selected);
                        } else if (WebSessionHealth.checkOther(account)) {
                            expired.add(account);
                        }
                    }
                    for (String account : expired) WebSessionHealth.expiredOther(account);
                } finally {
                    // Checking another account swapped its cookies in, so the selected account's go back.
                    if (selected.equalsIgnoreCase(WebCredentials.currentAccount())) WebSessions.activate(selected);
                    WebViewTransport.SESSION_LOCK.unlock();
                    WebSessionSettingsUi.refresh();
                }
                if (selectedNeedsLogin) WebSessionHealth.recover(selected, false);
            } catch (RuntimeException error) {
                Log.w(TAG, "web-session maintenance failed", error);
            } finally {
                jobFinished(params, false);
            }
        });
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return true;
    }

    @Override
    public void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
