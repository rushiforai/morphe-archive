/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixRotationLock.java
// Java / Android API 26+ / Clean-room KazeXor activity orientation policy state machine

package app.zaxor.extension.netflix;

import android.app.Activity;
import android.content.pm.ActivityInfo;

import java.util.WeakHashMap;

/**
 * Clean-room orientation policy state machine coordinating both custom player orientation locks
 * ({@code PLAYER_ORIENTATION}) and Android rotation-lock compliance ({@code RESPECT_ROTATION_LOCK}).
 *
 * Tracks one atomic {@link OrientationRecord} per Activity so the player observes the logical
 * orientation it originally requested while the system receives the user-honoring mode.
 */
@SuppressWarnings("unused")
public final class NetflixRotationLock {

    public static final String ORIENT_DEFAULT = "default";
    public static final String ORIENT_AUTO_SENSOR = "auto_sensor";
    public static final String ORIENT_LANDSCAPE = "landscape";
    public static final String ORIENT_REVERSE_LANDSCAPE = "reverse_landscape";
    public static final String ORIENT_SENSOR_LANDSCAPE = "sensor_landscape";
    public static final String ORIENT_PORTRAIT = "portrait";

    static final class OrientationRecord {
        final int appRequested;
        final int systemApplied;
        final boolean customOverride;

        OrientationRecord(int appRequested, int systemApplied, boolean customOverride) {
            this.appRequested = appRequested;
            this.systemApplied = systemApplied;
            this.customOverride = customOverride;
        }
    }

    private static final Object STATE_LOCK = new Object();
    private static final WeakHashMap<Activity, OrientationRecord> ACTIVITY_STATES = new WeakHashMap<>();

    private NetflixRotationLock() {
    }

    public static int resolveCustomOrientationCode(String mode) {
        if (mode == null) {
            return ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
        }
        switch (mode) {
            case ORIENT_AUTO_SENSOR:
                return ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR;
            case ORIENT_LANDSCAPE:
                return ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
            case ORIENT_REVERSE_LANDSCAPE:
                return ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE;
            case ORIENT_SENSOR_LANDSCAPE:
                return ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE;
            case ORIENT_PORTRAIT:
                return ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
            default:
                return ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
        }
    }

    /**
     * Pure decision helper converting Netflix's requested orientation into the effective Android
     * ActivityInfo orientation code under active KazeXor policies.
     */
    public static int computeEffectiveOrientation(
            boolean isPlayer,
            boolean customOrientationActive,
            String customMode,
            boolean respectRotationLockActive,
            int appRequested
    ) {
        if (isPlayer && customOrientationActive) {
            int forced = resolveCustomOrientationCode(customMode);
            if (forced != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
                return forced;
            }
        }
        if (respectRotationLockActive) {
            return mapSensorToUserMode(appRequested);
        }
        return appRequested;
    }

    public static void applyPreferredOrientationIfNeeded(Activity activity) {
        if (activity == null) {
            return;
        }
        boolean customActive = NetflixSettings.isActive(NetflixPatchFeature.PLAYER_ORIENTATION);
        int customCode = customActive
                ? resolveCustomOrientationCode(NetflixSettings.getPlayerOrientationMode())
                : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;

        if (customCode != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
            int preservedRequest;
            synchronized (STATE_LOCK) {
                OrientationRecord existing = ACTIVITY_STATES.get(activity);
                preservedRequest = existing != null
                        ? existing.appRequested
                        : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
                ACTIVITY_STATES.put(activity, new OrientationRecord(preservedRequest, customCode, true));
            }
            applySafely(activity, customCode);
            return;
        }

        OrientationRecord previous;
        synchronized (STATE_LOCK) {
            previous = ACTIVITY_STATES.get(activity);
            if (previous != null && previous.customOverride) {
                ACTIVITY_STATES.remove(activity);
            } else {
                return;
            }
        }
        int restored = NetflixSettings.isActive(NetflixPatchFeature.RESPECT_ROTATION_LOCK)
                ? mapSensorToUserMode(previous.appRequested)
                : previous.appRequested;
        if (restored != previous.appRequested) {
            synchronized (STATE_LOCK) {
                ACTIVITY_STATES.put(activity, new OrientationRecord(previous.appRequested, restored, false));
            }
        }
        applySafely(activity, restored);
    }

    public static void setRequestedOrientation(Activity activity, int orientation) {
        if (activity == null) {
            return;
        }
        boolean isPlayer = NetflixLifecycleController.isPlayerActivity(activity);
        boolean customActive = isPlayer && NetflixSettings.isActive(NetflixPatchFeature.PLAYER_ORIENTATION);
        String customMode = customActive ? NetflixSettings.getPlayerOrientationMode() : ORIENT_DEFAULT;
        boolean respectActive = NetflixSettings.isActive(NetflixPatchFeature.RESPECT_ROTATION_LOCK);

        int effective = computeEffectiveOrientation(isPlayer, customActive, customMode, respectActive, orientation);
        boolean isCustom = isPlayer && customActive
                && resolveCustomOrientationCode(customMode) != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;

        if (applySafely(activity, effective)) {
            synchronized (STATE_LOCK) {
                if (effective == orientation && !isCustom) {
                    ACTIVITY_STATES.remove(activity);
                } else {
                    ACTIVITY_STATES.put(activity, new OrientationRecord(orientation, effective, isCustom));
                }
            }
        }
    }

    public static int getRequestedOrientation(Activity activity) {
        if (activity == null) {
            return ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
        }
        int actual = activity.getRequestedOrientation();
        OrientationRecord record;
        synchronized (STATE_LOCK) {
            record = ACTIVITY_STATES.get(activity);
        }
        if (record == null) {
            return actual;
        }
        if (record.customOverride
                && NetflixLifecycleController.isPlayerActivity(activity)
                && NetflixSettings.isActive(NetflixPatchFeature.PLAYER_ORIENTATION)) {
            return record.appRequested != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    ? record.appRequested
                    : actual;
        }
        if (NetflixSettings.isActive(NetflixPatchFeature.RESPECT_ROTATION_LOCK)
                && actual == record.systemApplied) {
            return record.appRequested;
        }
        return actual;
    }

    static int mapSensorToUserMode(int orientation) {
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

    /** Backwards-compatible package helper alias for unit tests. */
    static int userOrientation(int orientation) {
        return mapSensorToUserMode(orientation);
    }

    private static boolean applySafely(Activity activity, int orientation) {
        try {
            activity.setRequestedOrientation(orientation);
            return true;
        } catch (IllegalStateException ignored) {
            // Android 8.0 translucent activities reject fixed orientations; preserve app stability.
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static void resetForTest() {
        synchronized (STATE_LOCK) {
            ACTIVITY_STATES.clear();
        }
    }
}
