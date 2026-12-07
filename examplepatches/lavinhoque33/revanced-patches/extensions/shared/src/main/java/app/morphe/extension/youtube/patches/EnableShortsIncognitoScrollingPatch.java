/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5645
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 * Modified by lavinhoque33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.youtube.patches.spoof.SpoofOSNamePatch;
import app.morphe.extension.youtube.settings.Settings;

@SuppressWarnings("unused")
public class EnableShortsIncognitoScrollingPatch {

    private static final ShortsIncognitoPolicy POLICY = new ShortsIncognitoPolicy();

    /**
     * Injection point.
     * <p>
     * Called with the incognito flag of the user info of every Shorts feed request.
     *
     * @return The incognito flag the request is sent with.
     */
    public static boolean overrideIncognito(boolean isIncognito) {
        boolean scrollingEnabled = Settings.ENABLE_SHORTS_INCOGNITO_SCROLLING.get();
        boolean sendIncognito = POLICY.incognitoFlagForRequest(isIncognito, scrollingEnabled);

        if (isIncognito && !sendIncognito) {
            Logger.printDebug(() -> "Cleared the incognito flag of a Shorts feed request");
        }

        return sendIncognito;
    }

    /**
     * Injection point.
     * <p>
     * Called with the OS name of a Shorts feed request, only when its incognito flag is cleared.
     *
     * @return The OS name the request is sent with. The same string when it stays.
     */
    public static String restoreDeviceOSName(String osName) {
        String restoredOsName = ShortsIncognitoPolicy.osNameForClearedIncognito(
                osName,
                SpoofOSNamePatch.getOSName(true),
                SpoofOSNamePatch.getOSName(false)
        );

        if (restoredOsName != osName) {
            Logger.printDebug(() -> "Restored the device OS name of a Shorts feed request: " + restoredOsName);
        }

        return restoredOsName;
    }

    /**
     * Injection point.
     *
     * @return If the soft refresh is skipped.
     */
    public static boolean disableSoftRefresh() {
        if (POLICY.shouldSkipSoftRefresh()) {
            Logger.printDebug(() -> "Skipping Shorts soft refresh while incognito");
            return true;
        }

        return false;
    }
}
