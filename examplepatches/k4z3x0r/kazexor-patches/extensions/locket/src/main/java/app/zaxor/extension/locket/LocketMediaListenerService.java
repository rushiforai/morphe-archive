/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketMediaListenerService.java
// Java / Android API 26+ / Standard non-root NotificationListenerService token for MediaSessionManager

package app.zaxor.extension.locket;

import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.os.Build;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

/**
 * Standard Android {@link NotificationListenerService} registered strictly as the verified
 * {@link ComponentName} token required by {@link android.media.session.MediaSessionManager#getActiveSessions}
 * so Locket's "Now Playing" caption can read currently playing song metadata from YouTube Music,
 * ReVanced YT Music, Spotify, Apple Music, SoundCloud, Zing MP3, NhacCuaTui, and any standard
 * Android media player without root.
 *
 * <p>Privacy invariant: {@link #onNotificationPosted} and {@link #onNotificationRemoved} are strict
 * no-ops, and manifest {@code android.service.notification.disabled_filter_types} blocks personal
 * notification delivery on Android 12+ (API 31+). This service never inspects, logs, or stores
 * user notifications.
 */
@SuppressWarnings("unused")
public final class LocketMediaListenerService extends NotificationListenerService {

    private static volatile boolean connected;

    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        connected = true;
    }

    @Override
    public void onListenerDisconnected() {
        connected = false;
        super.onListenerDisconnected();
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        // Strict privacy no-op: never inspect or retain notification contents.
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) {
        // Strict privacy no-op.
    }

    public static boolean isConnected() {
        return connected;
    }

    public static ComponentName componentName(Context context) {
        if (context == null) {
            return null;
        }
        Context target = context.getApplicationContext();
        if (target == null) {
            target = context;
        }
        return new ComponentName(target, LocketMediaListenerService.class);
    }

    /**
     * Checks whether the user has granted Notification Access to {@link LocketMediaListenerService}
     * in Android Settings ({@code Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS}).
     * Uses public API 27+ {@link NotificationManager#isNotificationListenerAccessGranted} first,
     * falling back to {@code Settings.Secure} on API 26.
     */
    public static boolean isPermissionGranted(Context context) {
        if (context == null) {
            return false;
        }
        ComponentName cn = componentName(context);
        if (cn == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            try {
                NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm != null) {
                    return nm.isNotificationListenerAccessGranted(cn);
                }
            } catch (Throwable ignored) {
                // Fall through to Settings.Secure fallback below.
            }
        }
        try {
            String enabled = Settings.Secure.getString(
                    context.getContentResolver(),
                    "enabled_notification_listeners"
            );
            return matchesEnabledListeners(enabled, cn.getPackageName());
        } catch (Throwable t) {
            return connected;
        }
    }

    /** Pure-JVM helper matching {@code enabled_notification_listeners} colon-separated tokens. */
    static boolean matchesEnabledListeners(String rawEnabled, String packageName) {
        if (rawEnabled == null || rawEnabled.isEmpty() || packageName == null || packageName.isEmpty()) {
            return false;
        }
        String fullClass = LocketMediaListenerService.class.getName();
        String expectedFull = packageName + "/" + fullClass;
        String suffix = "/" + fullClass;
        String shortSuffix = "." + LocketMediaListenerService.class.getSimpleName();
        String[] parts = rawEnabled.split(":");
        for (String rawPart : parts) {
            if (rawPart == null) {
                continue;
            }
            String token = rawPart.trim();
            if (token.isEmpty()) {
                continue;
            }
            if (expectedFull.equals(token)) {
                return true;
            }
            if (token.startsWith(packageName + "/")
                    && (token.endsWith(suffix) || token.endsWith(shortSuffix))) {
                return true;
            }
        }
        return false;
    }
}
