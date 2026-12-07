/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5645
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 * Modified by lavinhoque33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

/**
 * Decides the incognito flag of Shorts feed requests, and remembers if the last request had its flag cleared.
 * <p>
 * The state belongs to the instance, so the decision only depends on the requests that are given to it.
 */
final class ShortsIncognitoPolicy {

    /**
     * If the last Shorts feed request had its incognito flag cleared by this policy.
     * Cleared at the latest request, so leaving incognito or turning the setting off
     * is known by the next Shorts feed request and not by the setting alone.
     */
    private volatile boolean lastRequestCleared;

    /**
     * The server answers Shorts feed requests flagged as incognito with a "Recommendations are off" page.
     * Without the flag the server treats the request as a signed out request with the incognito visitor ID.
     *
     * @param isIncognito The incognito flag the app put in the request.
     * @param scrollingEnabled If scrolling Shorts in incognito is enabled.
     * @return The incognito flag the request is sent with.
     */
    boolean incognitoFlagForRequest(boolean isIncognito, boolean scrollingEnabled) {
        boolean clearFlag = isIncognito && scrollingEnabled;
        lastRequestCleared = clearFlag;

        return isIncognito && !clearFlag;
    }

    /**
     * Hide video ads sends the OS name of Android Automotive with Shorts requests. On YouTube 21.45 the Shorts of a
     * request with that OS name and a cleared incognito flag did not play, so the device OS name is sent instead.
     * Shorts ads may therefore not be hidden in those requests.
     *
     * @param sentOsName The OS name the request is about to be sent with.
     * @param adOverrideOsName The OS name that Hide video ads sends instead of the device OS name.
     * @param deviceOsName The OS name of the device.
     * @return {@code sentOsName} itself when it stays, so a caller can tell by identity that it did not change.
     */
    static String osNameForClearedIncognito(String sentOsName, String adOverrideOsName, String deviceOsName) {
        if (sentOsName == null || !sentOsName.equals(adOverrideOsName) || adOverrideOsName.equals(deviceOsName)) {
            return sentOsName;
        }

        return deviceOsName;
    }

    /**
     * A soft refresh replaces the Shorts after the current Short with new ones.
     * It is skipped after a request had its incognito flag cleared, because incognito has no watch history
     * to refresh the recommendations with, and the new Shorts often arrive after the next Short is already shown.
     */
    boolean shouldSkipSoftRefresh() {
        return lastRequestCleared;
    }
}
