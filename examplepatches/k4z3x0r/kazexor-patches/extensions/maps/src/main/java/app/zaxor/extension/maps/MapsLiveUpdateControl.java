/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Notification;
import android.app.NotificationManager;
import android.os.Bundle;

/**
 * Runtime ON/OFF controller for Android 15/16 Live Update promoted navigation notifications.
 * When NO_LIVE_UPDATE is enabled, clears android.requestPromotedOngoing so Maps posts
 * a standard ongoing notification instead of a promoted Live Update pill.
 */
public final class MapsLiveUpdateControl {
    private static final String EXTRA_REQUEST_PROMOTED_ONGOING = "android.requestPromotedOngoing";

    private MapsLiveUpdateControl() {}

    public static boolean filterPromotedOngoing(boolean requested) {
        ZaxorMapsPrefs.recordHit("notification.live_update");
        if (!ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.NO_LIVE_UPDATE) {
            return false;
        }
        return requested;
    }

    /** Strips promoted Live Update metadata from a Notification when NO_LIVE_UPDATE is active. */
    public static void sanitizeNotification(Notification notification) {
        if (notification == null || !ZaxorMapsPrefs.noLiveUpdatePatched()) return;
        Bundle extras = notification.extras;
        if (extras != null && extras.containsKey(EXTRA_REQUEST_PROMOTED_ONGOING)) {
            boolean requested = extras.getBoolean(EXTRA_REQUEST_PROMOTED_ONGOING, false);
            if (requested && !filterPromotedOngoing(true)) {
                extras.putBoolean(EXTRA_REQUEST_PROMOTED_ONGOING, false);
                extras.remove(EXTRA_REQUEST_PROMOTED_ONGOING);
            }
        }
    }

    /** Static DEX bridge for {@link NotificationManager#notify(int, Notification)}. */
    public static void interceptNotify(NotificationManager nm, int id, Notification notification) {
        if (nm == null) return;
        sanitizeNotification(notification);
        MapsExternalDisplayAndAutoProEngine.observeNavigationNotification(notification);
        nm.notify(id, notification);
    }

    /** Static DEX bridge for {@link NotificationManager#notify(String, int, Notification)}. */
    public static void interceptNotifyTag(NotificationManager nm, String tag, int id, Notification notification) {
        if (nm == null) return;
        sanitizeNotification(notification);
        MapsExternalDisplayAndAutoProEngine.observeNavigationNotification(notification);
        nm.notify(tag, id, notification);
    }
}
