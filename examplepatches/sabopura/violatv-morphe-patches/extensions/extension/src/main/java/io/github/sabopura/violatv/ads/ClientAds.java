package io.github.sabopura.violatv.ads;

import android.content.SharedPreferences;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature A3. Before the app plays a video ad of its own (before a stream starts, or when the stream asks
 * for one), it checks whether the viewer should get one. For Twitch's staff that check first reads the
 * staff's test settings, one of which is "decline all ads". While the switch is on, the check takes that
 * path with "decline all ads" set, so the app gets Twitch's own "no ad" answer, plays none and asks the
 * ad server for none. Ads that are part of the stream itself are feature A1's.
 */
public final class ClientAds {
    private static final int FEATURE = Features.ADS_CLIENT_VIDEO;
    /** The staff test setting that answers every ad check with "no ad". */
    static final String DECLINE = "decline_all_ads";

    private ClientAds() {
    }

    /**
     * Hook (ReplaceCalls of the viewer's "is staff" in the ad check [check]): yes while the switch is on, unless the ad
     * request the check holds is for a channel the viewer supports (A8), which gets Twitch's own answer.
     */
    public static boolean staff(Object check, Object user) {
        try {
            if (on() && !Support.requestWatched(requestOf(check))) return true;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return isStaff(user);
    }

    /** Hook (ReplaceCalls of the test settings' reads in the ad check [check]): only "decline all ads" is set while the switch is on. */
    public static boolean preference(Object check, SharedPreferences preferences, String key, boolean fallback) {
        try {
            if (on() && !Support.requestWatched(requestOf(check))) return DECLINE.equals(key);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return preferences.getBoolean(key, fallback);
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of the ad request the check holds; null while it isn't known. */
    static Object requestOf(Object check) {
        return null;
    }

    /** A bridge: the patch fills this with the viewer's "is staff". */
    static boolean isStaff(Object user) {
        return false;
    }
}
