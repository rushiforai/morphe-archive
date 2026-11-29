package io.github.sabopura.violatv.privacy;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature C1b. Twitch uses Branch to learn which link or ad brought someone to the app; Branch reports
 * the device and its events to its servers. Branch has its own tracking-off mode, kept in its
 * preferences as bnc_tracking_state: requests that would track are refused at home, and links still
 * resolve. While the switch is on, Branch reads that mode as on, and the app's calls that would turn
 * tracking back on are skipped.
 */
public final class LinkTracking {
    /** Branch's preference: whether its tracking is off. */
    static final String TRACKING_OFF = "bnc_tracking_state";
    private static final int FEATURE = Features.PRIVACY_LINK_TRACKING;

    private LinkTracking() {
    }

    /** Hook (ReplaceReturn of Branch's read of a yes/no preference): [stored], or true for the tracking-off mode. */
    public static boolean preference(String key, boolean stored) {
        try {
            return stored || (TRACKING_OFF.equals(key) && Settings.enabled(FEATURE) && !Guard.failed(FEATURE));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return stored;
        }
    }

    /** Hook (SkipIf at Branch's switch of its tracking state): whether to skip a call that turns tracking on. */
    public static boolean keepOff(boolean turnOff) {
        try {
            return !turnOff && Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }
}
