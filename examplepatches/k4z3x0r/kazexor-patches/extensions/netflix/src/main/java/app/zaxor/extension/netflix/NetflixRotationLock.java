/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixRotationLock.java
package app.zaxor.extension.netflix;

import android.app.Activity;
import android.content.pm.ActivityInfo;

import java.util.WeakHashMap;

/**
 * Swaps sensor orientations to user orientations so Netflix respects Android's rotation lock,
 * while returning the original requested value on getRequestedOrientation() so the player keeps landscape.
 * Ported from semicoloncolonel/mobile-morphe-patches (GPL-3.0) with live toggle gating.
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 */
@SuppressWarnings("unused")
public final class NetflixRotationLock {

    public static final String ORIENT_DEFAULT = "default";
    public static final String ORIENT_AUTO_SENSOR = "auto_sensor";
    public static final String ORIENT_LANDSCAPE = "landscape";
    public static final String ORIENT_REVERSE_LANDSCAPE = "reverse_landscape";
    public static final String ORIENT_SENSOR_LANDSCAPE = "sensor_landscape";
    public static final String ORIENT_PORTRAIT = "portrait";

    private static final WeakHashMap<Activity, Integer> REQUESTED = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Boolean> CUSTOM_ORIENTATION_APPLIED = new WeakHashMap<>();

    private NetflixRotationLock() {
    }

    public static int resolveCustomOrientationCode(String mode) {
        if (ORIENT_AUTO_SENSOR.equals(mode)) {
            return ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR;
        }
        if (ORIENT_LANDSCAPE.equals(mode)) {
            return ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
        }
        if (ORIENT_REVERSE_LANDSCAPE.equals(mode)) {
            return ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE;
        }
        if (ORIENT_SENSOR_LANDSCAPE.equals(mode)) {
            return ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE;
        }
        if (ORIENT_PORTRAIT.equals(mode)) {
            return ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
        }
        return ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
    }

    public static void applyPreferredOrientationIfNeeded(Activity activity) {
        if (activity == null) {
            return;
        }
        boolean active = NetflixSettings.isActive(NetflixPatchFeature.PLAYER_ORIENTATION);
        int custom = active ? resolveCustomOrientationCode(NetflixSettings.getPlayerOrientationMode()) : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
        if (custom != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
            synchronized (CUSTOM_ORIENTATION_APPLIED) {
                CUSTOM_ORIENTATION_APPLIED.put(activity, Boolean.TRUE);
            }
            try {
                activity.setRequestedOrientation(custom);
            } catch (Throwable ignored) {
            }
        } else {
            boolean wasOverridden;
            Integer savedOriginal;
            synchronized (CUSTOM_ORIENTATION_APPLIED) {
                wasOverridden = Boolean.TRUE.equals(CUSTOM_ORIENTATION_APPLIED.remove(activity));
            }
            if (wasOverridden) {
                synchronized (REQUESTED) {
                    savedOriginal = REQUESTED.remove(activity);
                }
                try {
                    activity.setRequestedOrientation(savedOriginal != null ? savedOriginal : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public static void setRequestedOrientation(Activity activity, int orientation) {
        if (activity == null) {
            return;
        }
        if (NetflixLifecycleController.isPlayerActivity(activity)
                && NetflixSettings.isActive(NetflixPatchFeature.PLAYER_ORIENTATION)) {
            int custom = resolveCustomOrientationCode(NetflixSettings.getPlayerOrientationMode());
            if (custom != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
                try {
                    activity.setRequestedOrientation(custom);
                    synchronized (REQUESTED) {
                        REQUESTED.put(activity, orientation);
                    }
                } catch (IllegalStateException ignored) {
                }
                return;
            }
        }
        if (!NetflixSettings.isActive(NetflixPatchFeature.RESPECT_ROTATION_LOCK)) {
            try {
                activity.setRequestedOrientation(orientation);
                synchronized (REQUESTED) {
                    REQUESTED.remove(activity);
                }
            } catch (IllegalStateException ignored) {
            }
            return;
        }
        int mapped = userOrientation(orientation);
        try {
            activity.setRequestedOrientation(mapped);
            synchronized (REQUESTED) {
                if (mapped == orientation) {
                    REQUESTED.remove(activity);
                } else {
                    REQUESTED.put(activity, orientation);
                }
            }
        } catch (IllegalStateException ignored) {
        }
    }

    public static int getRequestedOrientation(Activity activity) {
        if (activity == null) {
            return ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
        }
        int actual = activity.getRequestedOrientation();
        if (NetflixLifecycleController.isPlayerActivity(activity)
                && NetflixSettings.isActive(NetflixPatchFeature.PLAYER_ORIENTATION)) {
            int custom = resolveCustomOrientationCode(NetflixSettings.getPlayerOrientationMode());
            if (custom != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
                Integer original;
                synchronized (REQUESTED) {
                    original = REQUESTED.get(activity);
                }
                if (original != null) {
                    return original;
                }
            }
        }
        if (!NetflixSettings.isActive(NetflixPatchFeature.RESPECT_ROTATION_LOCK)) {
            return actual;
        }
        Integer original;
        synchronized (REQUESTED) {
            original = REQUESTED.get(activity);
        }
        if (original != null && actual == userOrientation(original)) {
            return original;
        }
        return actual;
    }

    static int userOrientation(int orientation) {
        switch (orientation) {
            case ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE:
                return ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE;
            case ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT:
                return ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT;
            case ActivityInfo.SCREEN_ORIENTATION_SENSOR:
                return ActivityInfo.SCREEN_ORIENTATION_USER;
            case ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR:
                return ActivityInfo.SCREEN_ORIENTATION_FULL_USER;
            default:
                return orientation;
        }
    }
}
