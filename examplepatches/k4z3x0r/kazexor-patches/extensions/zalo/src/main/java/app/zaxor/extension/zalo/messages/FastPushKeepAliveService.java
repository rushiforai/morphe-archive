/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.messages;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.os.Build;
import android.os.IBinder;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicInteger;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Lightweight, silent opt-in foreground service ({@code specialUse}, {@code START_NOT_STICKY})
 * that keeps Zalo's process in foreground-service OOM priority while running so OEM sleep
 * managers do not freeze Zalo's push socket when the screen turns off, and immediately kicks
 * Zalo's chat socket whenever connectivity transitions (Wi-Fi <-> 4G/5G).
 */
public final class FastPushKeepAliveService extends Service {
    private static final String TAG = "FastPushKeepAliveService";
    static final String CHANNEL_ID = "zaxor_fast_push_keepalive";
    static final int NOTIFICATION_ID = 0x5A584F52; // "ZXOR"
    /** {@code ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE} (API 34+), literal for API 26 safety. */
    private static final int FGS_TYPE_SPECIAL_USE = 0x40000000;
    /** {@code PendingIntent.FLAG_IMMUTABLE}, literal for API 26 AnimalSniffer safety. */
    private static final int FLAG_IMMUTABLE_COMPAT = 0x04000000;

    static final int STATE_STOPPED = 0;
    static final int STATE_STARTING = 1;
    static final int STATE_RUNNING = 2;

    private static final AtomicInteger SERVICE_STATE = new AtomicInteger(STATE_STOPPED);
    private static volatile Method startForegroundWithTypeMethod;

    private ConnectivityManager.NetworkCallback networkCallback;

    static int currentState() {
        return SERVICE_STATE.get();
    }

    static boolean tryBeginStart() {
        return SERVICE_STATE.compareAndSet(STATE_STOPPED, STATE_STARTING);
    }

    static void markStopped() {
        SERVICE_STATE.set(STATE_STOPPED);
    }

    public static boolean isRunning() {
        return SERVICE_STATE.get() == STATE_RUNNING;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // Guard against unexpected null-intent background restarts.
        if (intent == null) {
            markStopped();
            stopSelf(startId);
            return START_NOT_STICKY;
        }
        // Always call startForeground() first when launched via startForegroundService() so Android
        // never throws ForegroundServiceDidNotStartInTimeException even if disabled mid-flight.
        boolean promoted = promoteToForeground();
        if (!promoted || !FastNotifications.isKeepAliveEnabled(this)) {
            if (promoted) {
                stopForegroundCompat();
            }
            markStopped();
            stopSelf(startId);
            return START_NOT_STICKY;
        }
        SERVICE_STATE.set(STATE_RUNNING);
        registerNetworkWatcher();
        FastNotifications.resetReconnectClampStreak();
        FastNotifications.triggerImmediateSocketReconnect("keepalive_start");
        // Return START_NOT_STICKY so Android never auto-recreates the service in background on
        // Android 14-17; ActivityLifecycleCallbacks.onActivityResumed re-syncs on foreground entry.
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        markStopped();
        unregisterNetworkWatcher();
        stopForegroundCompat();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private boolean promoteToForeground() {
        try {
            ensureSilentChannel();
            Notification notification = buildSilentNotification();
            if (Build.VERSION.SDK_INT >= 34) {
                Method m = resolveStartForegroundWithType();
                if (m != null) {
                    m.invoke(this, NOTIFICATION_ID, notification, FGS_TYPE_SPECIAL_USE);
                    return true;
                }
            }
            startForeground(NOTIFICATION_ID, notification);
            return true;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.FAST_NOTIFICATIONS, TAG, "promoteToForeground failed", failure);
            return false;
        }
    }

    private static Method resolveStartForegroundWithType() {
        Method m = startForegroundWithTypeMethod;
        if (m != null) return m;
        try {
            m = Service.class.getMethod("startForeground", int.class, Notification.class, int.class);
            startForegroundWithTypeMethod = m;
        } catch (NoSuchMethodException ignored) {
            return null;
        }
        return m;
    }

    private void stopForegroundCompat() {
        try {
            stopForeground(Service.STOP_FOREGROUND_REMOVE);
        } catch (Throwable ignored) { }
    }

    private void ensureSilentChannel() {
        if (Build.VERSION.SDK_INT < 26) return;
        Object service = getSystemService(Context.NOTIFICATION_SERVICE);
        if (!(service instanceof NotificationManager)) return;
        NotificationManager nm = (NotificationManager) service;
        if (nm.getNotificationChannel(CHANNEL_ID) != null) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.FAST_NOTIFICATIONS, this);
        String name = vi ? "Thông báo nhanh (Giữ kết nối)" : "Fast Notifications (Keep-Alive)";
        NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, NotificationManager.IMPORTANCE_MIN);
        channel.setDescription(vi
            ? "Giữ kết nối Zalo luôn sẵn sàng để nhận tin nhắn tức thì"
            : "Keeps Zalo push socket awake for instant message delivery");
        channel.setShowBadge(false);
        channel.enableLights(false);
        channel.enableVibration(false);
        channel.setSound(null, null);
        channel.setLockscreenVisibility(Notification.VISIBILITY_SECRET);
        nm.createNotificationChannel(channel);
    }

    @SuppressWarnings("deprecation")
    private Notification buildSilentNotification() {
        boolean vi = ZaloEnv.isVietnamese(Patch.FAST_NOTIFICATIONS, this);
        String appName = resolveAppLabel();
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(this, CHANNEL_ID)
            : new Notification.Builder(this);
        int icon = resolveMonochromeSmallIcon();
        builder.setSmallIcon(icon)
            .setContentTitle(vi ? appName + " • Thông báo nhanh đang bật" : appName + " • Fast notifications active")
            .setContentText(vi ? "Đang giữ kết nối nền để nhận tin nhắn tức thì" : "Keeping background push socket ready")
            .setOngoing(true)
            .setShowWhen(false)
            .setOnlyAlertOnce(true)
            .setCategory(Notification.CATEGORY_SERVICE)
            .setVisibility(Notification.VISIBILITY_SECRET);
        if (Build.VERSION.SDK_INT < 26) {
            builder.setPriority(Notification.PRIORITY_MIN);
        }
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                int piFlags = PendingIntent.FLAG_UPDATE_CURRENT | FLAG_IMMUTABLE_COMPAT;
                PendingIntent pi = PendingIntent.getActivity(this, NOTIFICATION_ID, launch, piFlags);
                builder.setContentIntent(pi);
            }
        } catch (Throwable ignored) { }
        return builder.build();
    }

    /** Resolves Zalo's monochrome status-bar drawable (never an adaptive launcher mipmap). */
    private int resolveMonochromeSmallIcon() {
        try {
            String pkg = getPackageName();
            int id = getResources().getIdentifier("ic_stat_notify_zalo", "drawable", pkg);
            if (id != 0) return id;
            id = getResources().getIdentifier("zds_ic_notif_solid_24", "drawable", pkg);
            if (id != 0) return id;
        } catch (Throwable ignored) { }
        return android.R.drawable.stat_notify_sync;
    }

    private String resolveAppLabel() {
        try {
            if (getApplicationInfo() != null && getPackageManager() != null) {
                CharSequence label = getApplicationInfo().loadLabel(getPackageManager());
                if (label != null && label.length() > 0) return label.toString();
            }
        } catch (Throwable ignored) { }
        return "Zalo";
    }

    private void registerNetworkWatcher() {
        if (networkCallback != null) return;
        try {
            Object service = getSystemService(Context.CONNECTIVITY_SERVICE);
            if (!(service instanceof ConnectivityManager)) return;
            ConnectivityManager cm = (ConnectivityManager) service;
            ConnectivityManager.NetworkCallback cb = new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(Network network) {
                    if (FastNotifications.isEnabled(FastPushKeepAliveService.this)) {
                        FastNotifications.resetReconnectClampStreak();
                        FastNotifications.triggerImmediateSocketReconnect("network_available");
                    }
                }
            };
            cm.registerDefaultNetworkCallback(cb);
            networkCallback = cb;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.FAST_NOTIFICATIONS, TAG, "registerNetworkWatcher failed", failure);
        }
    }

    private void unregisterNetworkWatcher() {
        ConnectivityManager.NetworkCallback cb = networkCallback;
        networkCallback = null;
        if (cb == null) return;
        try {
            Object service = getSystemService(Context.CONNECTIVITY_SERVICE);
            if (service instanceof ConnectivityManager) {
                ((ConnectivityManager) service).unregisterNetworkCallback(cb);
            }
        } catch (Throwable ignored) { }
    }
}
