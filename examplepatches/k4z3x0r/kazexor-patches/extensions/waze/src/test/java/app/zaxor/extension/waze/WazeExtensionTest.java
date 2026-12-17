/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/waze/src/test/java/app/zaxor/extension/waze/WazeExtensionTest.java

package app.zaxor.extension.waze;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class WazeExtensionTest {

    @Before
    public void setUp() {
        WazeSettings.clearTestState();
    }

    @Test
    public void floatingPillDefaultsOffAndUnappliedFeaturesStayInactive() {
        assertFalse(WazeSettings.isFloatingPillEnabled());
        assertFalse(WazeSettings.isApplied(WazePatchFeature.TELEMETRY_SHIELD));
        assertFalse(WazeSettings.isActive(WazePatchFeature.TELEMETRY_SHIELD));
        WazeSettings.markApplied(WazePatchFeature.TELEMETRY_SHIELD.id);
        assertTrue(WazeSettings.isApplied(WazePatchFeature.TELEMETRY_SHIELD));
        assertTrue(WazeSettings.isActive(WazePatchFeature.TELEMETRY_SHIELD));
    }

    @Test
    public void linkSanitizerConvertsWazeLinksToUniversalGeoUriAndStripsTrackers() {
        String clean = WazeLinkSanitizer.sanitizeUrl("https://example.com/post?id=42&utm_source=app&fbclid=xyz");
        assertEquals("https://example.com/post?id=42", clean);
        assertTrue(WazeLinkSanitizer.isSuspiciousPhishingUrl("https://xn--pypal-4ve.com/login"));
        assertFalse(WazeLinkSanitizer.isSuspiciousPhishingUrl("https://example.com/safe"));

        String geo = WazeLinkSanitizer.toGeoUriOrNull("https://waze.com/ul?ll=10.7769,106.7009&navigate=yes&utm_source=share");
        assertEquals("geo:10.7769,106.7009?q=10.7769,106.7009", geo);

        String geoEncoded = WazeLinkSanitizer.toGeoUriOrNull("https://ul.waze.com/ul?ll=21.028511%2C105.854165&q=Hoan+Kiem");
        assertEquals("geo:21.028511,105.854165?q=21.028511,105.854165(Hoan Kiem)", geoEncoded);

        assertNull(WazeLinkSanitizer.toGeoUriOrNull("https://waze.com/live-map"));
    }

    @Test
    public void windshieldHudComputesMirrorScaleThermalThresholdAndBurnInShift() {
        assertEquals(-1.0f, WazeWindshieldHudOverlay.mirrorScaleX(true), 0.001f);
        assertEquals(1.0f, WazeWindshieldHudOverlay.mirrorScaleX(false), 0.001f);
        assertFalse(WazeWindshieldHudOverlay.isThermalOverheat(WazeWindshieldHudOverlay.tenthsToCelsius(429)));
        assertTrue(WazeWindshieldHudOverlay.isThermalOverheat(WazeWindshieldHudOverlay.tenthsToCelsius(430)));
        assertEquals("NE", WazeWindshieldHudOverlay.cardinalHeading(45f));

        int[] shift = WazeWindshieldHudOverlay.computePixelShiftOffsets(2L, 6);
        assertEquals(6, shift[0]);
        assertEquals(6, shift[1]);
    }

    @Test
    public void newWazeExpansionFeaturesAreGatedByIsAppliedAndReturnExpectedOverrides() {
        // Unapplied features must return null / false
        assertNull(WazeHooks.getConfigBoolOverride("CONFIG_VALUE_MAP_SHOW_FPS_ENABLED"));
        assertFalse(WazeHooks.shouldUnlockAllMoods());
        assertFalse(WazeHooks.shouldAllowAllCarHosts());
        assertFalse(WazeHooks.shouldSuppressResumeDrive());
        assertFalse(WazeHooks.isUniversalAudioPartnerAllowed("com.soundcloud.android"));
        assertEquals("day", WazeHooks.overrideMapSkin("day"));

        // Mark features applied (simulating Morphe patcher) — toggles still default OFF
        WazeSettings.markApplied(WazePatchFeature.NATIVE_MAP_FPS.id);
        WazeSettings.markApplied(WazePatchFeature.UNLOCK_ALL_MOODS.id);
        WazeSettings.markApplied(WazePatchFeature.AA_ALLOW_ALL_HOSTS.id);
        WazeSettings.markApplied(WazePatchFeature.UNIVERSAL_AUDIO_PARTNER.id);
        WazeSettings.markApplied(WazePatchFeature.ALERT_DISTANCE_BOOST.id);
        WazeSettings.markApplied(WazePatchFeature.SPEED_CAM_SOUND_ALWAYS.id);
        WazeSettings.markApplied(WazePatchFeature.AVG_SPEED_ZONE_BAR.id);

        assertFalse(WazeSettings.isActive(WazePatchFeature.NATIVE_MAP_FPS));
        assertNull(WazeHooks.getConfigBoolOverride("CONFIG_VALUE_MAP_SHOW_FPS_ENABLED"));

        // Enable features live
        WazeSettings.setFeatureEnabled(WazePatchFeature.NATIVE_MAP_FPS, true);
        WazeSettings.setFeatureEnabled(WazePatchFeature.UNLOCK_ALL_MOODS, true);
        WazeSettings.setFeatureEnabled(WazePatchFeature.AA_ALLOW_ALL_HOSTS, true);
        WazeSettings.setFeatureEnabled(WazePatchFeature.UNIVERSAL_AUDIO_PARTNER, true);
        WazeSettings.setFeatureEnabled(WazePatchFeature.ALERT_DISTANCE_BOOST, true);
        WazeSettings.setFeatureEnabled(WazePatchFeature.SPEED_CAM_SOUND_ALWAYS, true);
        WazeSettings.setFeatureEnabled(WazePatchFeature.AVG_SPEED_ZONE_BAR, true);

        assertEquals(Boolean.TRUE, WazeHooks.getConfigBoolOverride("CONFIG_VALUE_MAP_SHOW_FPS_ENABLED"));
        assertEquals(Boolean.TRUE, WazeHooks.getConfigBoolOverride("CONFIG_VALUE_ALERTS_PLAY_SPEED_CAMERA_SOUND_BELOW_SPEED_LIMIT"));
        assertEquals(Boolean.TRUE, WazeHooks.getConfigBoolOverride("CONFIG_VALUE_AVERAGE_SPEED_CAMERA_FEATURE_ENABLED"));
        assertEquals(Long.valueOf(1200L), WazeHooks.getConfigLongOverride("CONFIG_VALUE_ALERTS_ACCIDENT_ALERT_DISTANCE_METERS"));
        assertTrue(WazeHooks.shouldUnlockAllMoods());
        assertTrue(WazeHooks.shouldAllowAllCarHosts());
        assertTrue(WazeHooks.isUniversalAudioPartnerAllowed("com.soundcloud.android"));
        assertEquals("com.google.android.apps.youtube.music",
                WazeHooks.getConfigStringOverride("CONFIG_VALUE_AUDIO_EXTENSION_PARTNER_TESTING_PACKAGE_NAME"));
    }
}
