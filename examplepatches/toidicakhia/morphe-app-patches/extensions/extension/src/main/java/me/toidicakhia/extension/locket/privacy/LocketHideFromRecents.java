package me.toidicakhia.extension.locket.privacy;

import android.app.Activity;
import android.os.Build;

import me.toidicakhia.extension.locket.LocketSettings;

/**
 * Blanks the recents/overview card for Locket when the switch is on, so
 * the app snapshot is hidden from the recents screen. The runtime API
 * (API 34+) is the closest supported equivalent of the manifest-only
 * excludeFromRecents attribute.
 */
public final class LocketHideFromRecents {
    private LocketHideFromRecents() {
    }

    public static void apply(Activity activity) {
        if (activity != null) {
            LocketSettings.init(activity);
        }
        if (activity != null && Build.VERSION.SDK_INT >= 34) {
            activity.setRecentsScreenshotEnabled(!LocketSettings.isHideFromRecentsEnabled());
        }
    }
}
