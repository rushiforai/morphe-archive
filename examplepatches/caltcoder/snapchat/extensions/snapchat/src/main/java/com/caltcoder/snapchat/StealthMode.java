package com.caltcoder.snapchat;

import android.util.Log;

/**
 * Suppresses screenshot detection notifications and silent view telemetry.
 * Allows viewing Snaps and taking screenshots without alerting the sender.
 */
public final class StealthMode {
    private static final String TAG = "MorpheStealthMode";

    private StealthMode() {}

    /**
     * Intercepts screenshot detection notification dispatch.
     * Returning false prevents Snapchat from recording or notifying
     * the sender that a screenshot was taken.
     */
    public static boolean shouldNotifyScreenshot() {
        if (Features.isStealthModeEnabled()) {
            Log.d(TAG, "Blocked screenshot notification dispatch (Stealth Mode active)");
            return false;
        }
        return true;
    }

    /**
     * Intercepts screen recording detection dispatch.
     */
    public static boolean shouldNotifyScreenRecording() {
        if (Features.isStealthModeEnabled()) {
            Log.d(TAG, "Blocked screen recording notification dispatch (Stealth Mode active)");
            return false;
        }
        return true;
    }

    /**
     * Intercepts snap read receipts / view status reporting when ghost mode is active.
     */
    public static boolean shouldReportSnapViewed() {
        // If stealth mode is active, prevent automatic snap expiration/read report if desired
        return !Features.isStealthModeEnabled();
    }
}
