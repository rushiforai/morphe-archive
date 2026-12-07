/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ShortsIncognitoPolicyTest {
    private static final String AD_OVERRIDE_OS_NAME = "Android Automotive";

    @Test
    public void incognitoRequestIsSentWithoutTheFlagAndSkipsTheSoftRefresh() {
        ShortsIncognitoPolicy policy = new ShortsIncognitoPolicy();

        assertFalse(policy.incognitoFlagForRequest(true, true));
        assertTrue(policy.shouldSkipSoftRefresh());
    }

    @Test
    public void disabledSettingKeepsTheIncognitoFlagAndTheSoftRefresh() {
        ShortsIncognitoPolicy policy = new ShortsIncognitoPolicy();

        assertTrue(policy.incognitoFlagForRequest(true, false));
        assertFalse(policy.shouldSkipSoftRefresh());
    }

    @Test
    public void normalRequestIsNeverChanged() {
        ShortsIncognitoPolicy policy = new ShortsIncognitoPolicy();

        assertFalse(policy.incognitoFlagForRequest(false, true));
        assertFalse(policy.shouldSkipSoftRefresh());
        assertFalse(policy.incognitoFlagForRequest(false, false));
        assertFalse(policy.shouldSkipSoftRefresh());
    }

    @Test
    public void leavingIncognitoStopsSkippingTheSoftRefresh() {
        ShortsIncognitoPolicy policy = new ShortsIncognitoPolicy();

        policy.incognitoFlagForRequest(true, true);
        assertTrue(policy.shouldSkipSoftRefresh());

        // The next Shorts request is not incognito, so a stale incognito request must not block its refresh.
        assertFalse(policy.incognitoFlagForRequest(false, true));
        assertFalse(policy.shouldSkipSoftRefresh());
    }

    @Test
    public void settingChangeAppliesFromTheNextRequestOnly() {
        ShortsIncognitoPolicy policy = new ShortsIncognitoPolicy();

        policy.incognitoFlagForRequest(true, true);
        assertTrue(policy.shouldSkipSoftRefresh());

        // Turning the setting off must not leave the soft refresh skipped for requests that keep the flag.
        assertTrue(policy.incognitoFlagForRequest(true, false));
        assertFalse(policy.shouldSkipSoftRefresh());

        assertFalse(policy.incognitoFlagForRequest(true, true));
        assertTrue(policy.shouldSkipSoftRefresh());
    }

    @Test
    public void adOverrideOsNameIsReplacedByTheDeviceOsName() {
        // The request holds its own string, so the decision cannot rely on the same instance.
        String sentOsName = new String(AD_OVERRIDE_OS_NAME);

        assertEquals("Android", ShortsIncognitoPolicy.osNameForClearedIncognito(
                sentOsName, AD_OVERRIDE_OS_NAME, "Android"));
    }

    @Test
    public void genuineAutomotiveDeviceKeepsItsOsNameInstance() {
        String sentOsName = new String(AD_OVERRIDE_OS_NAME);

        assertSame(sentOsName, ShortsIncognitoPolicy.osNameForClearedIncognito(
                sentOsName, AD_OVERRIDE_OS_NAME, AD_OVERRIDE_OS_NAME));
    }

    @Test
    public void otherOsNamesStayTheSameInstance() {
        String deviceOsName = new String("Android");
        String otherOsName = new String("ChromeOS");

        assertSame(deviceOsName, ShortsIncognitoPolicy.osNameForClearedIncognito(
                deviceOsName, AD_OVERRIDE_OS_NAME, "Android"));
        assertSame(otherOsName, ShortsIncognitoPolicy.osNameForClearedIncognito(
                otherOsName, AD_OVERRIDE_OS_NAME, "Android"));
        assertNull(ShortsIncognitoPolicy.osNameForClearedIncognito(null, AD_OVERRIDE_OS_NAME, "Android"));
    }
}
