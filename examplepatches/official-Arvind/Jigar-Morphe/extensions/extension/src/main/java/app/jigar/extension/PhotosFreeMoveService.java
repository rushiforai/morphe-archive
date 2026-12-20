/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import java.util.List;

/**
 * Keeps Move to free storage running on any phone, with a live persistent notification showing
 * current file download/upload size, total GB progress, remaining internal storage, and a direct
 * Stop action that works even under root mount via a dynamically registered BroadcastReceiver.
 */
public final class PhotosFreeMoveService extends Service {
    static final String CHANNEL = "jigar_free_move";
    static final int NOTIFICATION = 0x4C0F;
    static final int JOB = 0x4C0F;
    /** Extra for the Jigar screen: open the Move to free progress page. */
    public static final String OPEN_PAGE = "jigar.photos.page";
    static final String ACTION_STOP = "app.jigar.extension.FREE_MOVE_STOP";
    private static volatile boolean stopReceiverRegistered;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = this::tick;

    /** Registers a runtime BroadcastReceiver for the notification Stop button (works under root mount). */
    static void ensureStopReceiver(Context context) {
        if (stopReceiverRegistered) return;
        synchronized (PhotosFreeMoveService.class) {
            if (stopReceiverRegistered) return;
            try {
                Context app = context.getApplicationContext();
                BroadcastReceiver receiver = new BroadcastReceiver() {
                    @Override
                    public void onReceive(Context c, Intent intent) {
                        if (ACTION_STOP.equals(intent != null ? intent.getAction() : null)) {
                            PhotosFreeMove.stop();
                            clearNotification(c);
                        }
                    }
                };
                IntentFilter filter = new IntentFilter(ACTION_STOP);
                if (Build.VERSION.SDK_INT >= 33) {
                    app.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
                } else {
                    app.registerReceiver(receiver, filter);
                }
                stopReceiverRegistered = true;
            } catch (Throwable ignored) {
            }
        }
    }

    /** Starts the service; allowed while Photos is on screen (a Jigar page calls it). */
    public static void start(Context context) {
        Context app = context.getApplicationContext();
        ensureStopReceiver(app);
        try {
            if (!PhotosFreeMove.hasWork(app)) return;
            app.startForegroundService(new Intent(app, PhotosFreeMoveService.class));
        } catch (Throwable error) {
            JigarLog.note("photos free move service: " + error);
        }
        schedule(app);
    }

    /** The safety net: a persisted job every ~15 minutes while there is work. */
    static void schedule(Context context) {
        try {
            JobScheduler jobs = context.getSystemService(JobScheduler.class);
            if (jobs == null || jobs.getPendingJob(JOB) != null) return;
            jobs.schedule(new JobInfo.Builder(JOB, new ComponentName(context, Restart.class))
                    .setPeriodic(15 * 60_000L)
                    .setPersisted(true)
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .build());
        } catch (Throwable error) {
            JigarLog.note("photos free move job: " + error);
        }
    }

    static void cancel(Context context) {
        try {
            JobScheduler jobs = context.getSystemService(JobScheduler.class);
            if (jobs != null) jobs.cancel(JOB);
        } catch (Throwable ignored) {
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        ensureStopReceiver(this);
        Notification first = notification(this);
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(NOTIFICATION, first, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
            } else {
                startForeground(NOTIFICATION, first);
            }
        } catch (Throwable error) {
            JigarLog.note("photos free move service: could not go foreground: " + error);
            stopSelf();
            return START_NOT_STICKY;
        }
        PhotosFreeMove.start(this);
        handler.removeCallbacks(tick);
        handler.postDelayed(tick, 5_000L);
        return START_STICKY;
    }

    private void tick() {
        if (!PhotosFreeMove.hasWork(this)) {
            JigarLog.debug("photos free move service: nothing left, stopping");
            cancel(this);
            stopForeground(STOP_FOREGROUND_REMOVE);
            stopSelf();
            return;
        }
        PhotosFreeMove.start(this);
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) manager.notify(NOTIFICATION, notification(this));
        handler.postDelayed(tick, 5_000L);
    }

    @Override
    public void onTimeout(int startId, int fgsType) {
        JigarLog.note("photos free move service: Android's daily limit reached; continuing later");
        handler.removeCallbacks(tick);
        stopForeground(STOP_FOREGROUND_REMOVE);
        stopSelf();
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(tick);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    /** Posts/updates the persistent live progress notification directly (works even under root mount). */
    public static void updateNotification(Context context, boolean ongoing) {
        try {
            ensureStopReceiver(context);
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager == null) return;
            manager.notify(NOTIFICATION, buildNotification(context, ongoing));
        } catch (Throwable ignored) {
        }
    }

    public static void clearNotification(Context context) {
        try {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) manager.cancel(NOTIFICATION);
        } catch (Throwable ignored) {
        }
    }

    static Notification notification(Context context) {
        return buildNotification(context, true);
    }

    private static Notification buildNotification(Context context, boolean ongoing) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null && manager.getNotificationChannel(CHANNEL) == null) {
            NotificationChannel channel = new NotificationChannel(CHANNEL, "Move to free storage",
                    NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Shown while Jigar moves photos to free storage");
            manager.createNotificationChannel(channel);
        }
        List<PhotosFreeMove.Job> jobs = PhotosFreeMove.snapshot(context);
        int total = 0, done = 0, ready = 0, failed = 0, inFlight = 0;
        long freedBytes = 0L, totalBytes = 0L;
        PhotosFreeMove.Job current = null;
        for (PhotosFreeMove.Job j : jobs) {
            if (j.state == PhotosFreeMove.FAILED) {
                failed++;
                continue;
            }
            total++;
            long itemSize = Math.max(j.chargedBytes, j.bytes);
            totalBytes += itemSize;
            if (!PhotosFreeMove.open(j)) {
                done++;
                freedBytes += itemSize;
            } else if (j.state == PhotosFreeMove.DONE) {
                ready++;
            } else if (j.state > PhotosFreeMove.QUEUED || j.copiedBytes > 0) {
                inFlight++;
                if (current == null) current = j;
            } else if (current == null) {
                current = j;
            }
        }
        long avail = PhotosFreeMove.availableStorageBytes();
        String freeStr = avail >= 0 ? PhotosLibrary.size(avail) + " phone free" : "";
        String halted = PhotosFreeMove.halted(context);

        String title;
        String text;
        String subText = totalBytes > 0
                ? PhotosLibrary.size(freedBytes) + " / " + PhotosLibrary.size(totalBytes)
                : "";
        boolean showProgress = ongoing && total > 0 && done < total && halted.isEmpty();

        if (!halted.isEmpty()) {
            title = "Move to free storage stopped";
            text = halted;
        } else if (!ongoing && ready == 0) {
            title = done > 0 ? "Moved " + done + (done == 1 ? " item" : " items") + " to free storage"
                    : "Move to free storage finished";
            text = (freedBytes > 0 ? PhotosLibrary.size(freedBytes) + " freed" : "No items moved")
                    + (failed > 0 ? " · " + failed + " skipped" : "")
                    + (freeStr.isEmpty() ? "" : " · " + freeStr);
        } else if (ready > 0 && inFlight == 0) {
            title = ready + (ready == 1 ? " photo" : " photos") + " ready — tap to finish";
            text = "Open Photos to move old phone files to Trash"
                    + (freeStr.isEmpty() ? "" : " · " + freeStr);
        } else {
            int remaining = Math.max(0, total - done);
            title = "Moving to free storage (" + done + "/" + total + ")";
            String stepInfo;
            if (current != null) {
                long curSize = Math.max(current.chargedBytes, current.bytes);
                String name = current.name != null ? current.name : "item";
                if (current.state == PhotosFreeMove.QUEUED && current.copiedBytes > 0) {
                    String verb = current.fromCloud ? "Downloading" : "Copying";
                    stepInfo = verb + " " + name + " (" + PhotosLibrary.size(current.copiedBytes)
                            + (curSize > 0 ? " / " + PhotosLibrary.size(curSize) : "") + ")";
                } else {
                    stepInfo = PhotosFreeMove.step(current) + ": " + name
                            + (curSize > 0 ? " (" + PhotosLibrary.size(curSize) + ")" : "");
                }
            } else {
                stepInfo = remaining + " remaining";
            }
            text = stepInfo + (inFlight > 1 ? " (+" + (inFlight - 1) + " active)" : "")
                    + (freeStr.isEmpty() ? "" : " · " + freeStr);
        }

        // Under root mount MenuActivity is not in PackageManager; fall back to Photos' launcher intent.
        Intent open = new Intent(context, MenuActivity.class).putExtra(OPEN_PAGE, "free")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        if (context.getPackageManager().resolveActivity(open, 0) == null) {
            Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            if (launch != null) open = launch;
        }
        PendingIntent tap = PendingIntent.getActivity(context, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder builder = new Notification.Builder(context, CHANNEL)
                .setSmallIcon(ongoing ? android.R.drawable.stat_sys_upload : android.R.drawable.stat_sys_upload_done)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setOngoing(ongoing && halted.isEmpty())
                .setOnlyAlertOnce(true)
                .setAutoCancel(!ongoing)
                .setContentIntent(tap);
        if (!subText.isEmpty()) {
            builder.setSubText(subText);
        }
        if (showProgress) {
            builder.setProgress(Math.max(total, 1), done, inFlight == 0 && done == 0);
            Intent stopIntent = new Intent(ACTION_STOP).setPackage(context.getPackageName());
            PendingIntent stopPi = PendingIntent.getBroadcast(context, 1, stopIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            builder.addAction(new Notification.Action.Builder(null, "Stop", stopPi).build());
        }
        return builder.build();
    }

    /** Persisted periodic job: starts the work again after Android or the maker stopped it, or after a reboot. */
    public static final class Restart extends JobService {
        @Override
        public boolean onStartJob(JobParameters params) {
            if (!PhotosFreeMove.hasWork(this)) {
                cancel(this);
                return false;
            }
            PhotosFreeMove.start(this);
            try {
                startForegroundService(new Intent(this, PhotosFreeMoveService.class));
            } catch (Throwable error) {
                JigarLog.note("photos free move job: " + error);
            }
            new Thread(() -> {
                long until = System.currentTimeMillis() + 9 * 60_000L;
                while (PhotosFreeMove.running() && System.currentTimeMillis() < until) {
                    try {
                        Thread.sleep(5_000L);
                    } catch (InterruptedException e) {
                        break;
                    }
                }
                jobFinished(params, false);
            }, "jigar-photos-free-move-job").start();
            return true;
        }

        @Override
        public boolean onStopJob(JobParameters params) {
            return false;
        }
    }
}
