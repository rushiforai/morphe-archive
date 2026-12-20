package dev.jason.gboardpatches.extension.lanftp.android;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.SystemClock;

import dev.jason.gboardpatches.extension.lanftp.runtime.LanFtpSessionInfo;

final class LanFtpNotificationController {
    private static final String CHANNEL_ID = "lan_ftp_server";
    private static final int NOTIFICATION_ID = 1012;
    private static final long PROGRESS_UPDATE_INTERVAL_MS = 500L;

    private final Service service;
    private final LanFtpServerController controller;
    private long lastProgressUpdateElapsedMs;
    private String lastProgressSessionId = "";
    private boolean failurePublished;

    LanFtpNotificationController(Service service) {
        this.service = service;
        this.controller = LanFtpServerController.from(service);
    }

    void startForeground() {
        ensureChannel();
        failurePublished = false;
        Notification n = build("Starting LAN FTP Server", null, false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            service.startForeground(NOTIFICATION_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE);
        } else {
            service.startForeground(NOTIFICATION_ID, n);
        }
    }

    synchronized void beginStart() {
        failurePublished = false;
        lastProgressSessionId = "";
        lastProgressUpdateElapsedMs = 0L;
    }

    void update(String status) { update(status, null); }

    synchronized void update(String status, LanFtpSessionInfo activeTransfer) {
        if (failurePublished) return;
        if (activeTransfer == null || !activeTransfer.isTransferActive()) {
            lastProgressSessionId = "";
            lastProgressUpdateElapsedMs = 0L;
        } else {
            long now = SystemClock.elapsedRealtime();
            if (activeTransfer.id().equals(lastProgressSessionId)
                    && now - lastProgressUpdateElapsedMs < PROGRESS_UPDATE_INTERVAL_MS) return;
            lastProgressSessionId = activeTransfer.id();
            lastProgressUpdateElapsedMs = now;
        }
        notifyNotification(build(status, activeTransfer, false));
    }

    synchronized void updateFailure(String status) {
        failurePublished = true;
        notifyNotification(build(status, null, true));
    }

    private void notifyNotification(Notification n) {
        try {
            NotificationManager mgr = service.getSystemService(NotificationManager.class);
            if (mgr != null) mgr.notify(NOTIFICATION_ID, n);
        } catch (Throwable ignored) {}
    }

    @SuppressWarnings("deprecation")
    void stop(boolean keepFailureNotification) {
        try {
            if (keepFailureNotification) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) service.stopForeground(Service.STOP_FOREGROUND_DETACH);
                else service.stopForeground(false);
            } else {
                service.stopForeground(Service.STOP_FOREGROUND_REMOVE);
            }
        } catch (Throwable ignored) {}
    }

    private void ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager mgr = service.getSystemService(NotificationManager.class);
        if (mgr == null) return;
        NotificationChannel ch = new NotificationChannel(CHANNEL_ID, "LAN FTP Server", NotificationManager.IMPORTANCE_LOW);
        ch.setDescription("Foreground status for the LAN FTP file server.");
        mgr.createNotificationChannel(ch);
    }

    private int resolveSmallIcon() {
        try {
            android.content.res.Resources res = service.getResources();
            String pkg = service.getPackageName();
            int icon = res.getIdentifier("ic_lan_ftp_tile", "drawable", pkg);
            if (icon != 0 && pkg.equals(res.getResourcePackageName(icon))
                    && "drawable".equals(res.getResourceTypeName(icon))
                    && "ic_lan_ftp_tile".equals(res.getResourceEntryName(icon))) return icon;
        } catch (RuntimeException ignored) {}
        return android.R.drawable.stat_sys_upload;
    }

    private Notification build(String status, LanFtpSessionInfo activeTransfer, boolean failure) {
        PendingIntent openSettings = controller.settingsPendingIntent(0);
        PendingIntent stop = controller.stopPendingIntent(1);
        Notification.Builder b = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(service, CHANNEL_ID) : new Notification.Builder(service);
        LanFtpNotificationContent c = LanFtpNotificationContent.from(status, activeTransfer);
        b.setSmallIcon(resolveSmallIcon()).setContentTitle("LAN FTP Server").setContentText(c.text())
                .setContentIntent(openSettings).setOngoing(!failure).setAutoCancel(failure).setOnlyAlertOnce(true);
        if (!failure) b.addAction(new Notification.Action.Builder(0, "Stop", stop).build());
        if (c.indeterminate()) b.setProgress(0, 0, true);
        else if (activeTransfer != null && activeTransfer.isTransferActive()) b.setProgress(100, c.progress(), false);
        else b.setProgress(0, 0, false);
        return b.build();
    }
}
