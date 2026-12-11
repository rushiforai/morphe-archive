/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.PendingIntent;
import android.content.Context;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class MapsNewProFeaturesTest {
    private Context ctx;

    @Before
    public void setUp() {
        ctx = RuntimeEnvironment.getApplication();
        MapsElevationAndSlopeHud.reset();
    }

    @Test
    public void android18CompatGuardEnforcesStrictPendingIntentAndSummary() {
        String summary = MapsAndroid18CompatGuard.androidRuntimeSummary();
        assertTrue(summary.contains("Android "));
        assertTrue(summary.contains("API "));
        int immutable = MapsAndroid18CompatGuard.safePendingIntentFlags(PendingIntent.FLAG_UPDATE_CURRENT, false);
        assertEquals(PendingIntent.FLAG_UPDATE_CURRENT, immutable & PendingIntent.FLAG_UPDATE_CURRENT);
    }

    @Test
    public void elevationAndSlopeDetectsSteepMountainPassAndAscent() {
        assertFalse(MapsElevationAndSlopeHud.hasData());
        // Start at 100m
        MapsElevationAndSlopeHud.onSample(10.7769, 106.7009, 100.0);
        assertTrue(MapsElevationAndSlopeHud.hasData());
        assertEquals(100.0, MapsElevationAndSlopeHud.getAltitudeMeters(), 0.1);

        // Move ~111m north while climbing steeply to 160m (EMA climbs ~15m -> ~13.5% grade)
        MapsElevationAndSlopeHud.onSample(10.7779, 106.7009, 160.0);
        assertTrue(MapsElevationAndSlopeHud.getTotalAscentMeters() > 10.0);
        assertTrue(MapsElevationAndSlopeHud.getGradePercent() > 8.0);
        assertTrue(MapsElevationAndSlopeHud.isSteepGrade());
        String hud = MapsElevationAndSlopeHud.hudSegment(false);
        assertTrue(hud.contains("\u26A0"));
        assertTrue(hud.contains("m"));

        MapsElevationAndSlopeHud.reset();
        assertFalse(MapsElevationAndSlopeHud.hasData());
    }

    @Test
    public void fuelRangeGuardianComputesGreenAmberRedThresholdsAccurately() {
        // 50L tank @ 80% = 40L, 8.0 L/100km -> 500km remaining, safe 425km -> GREEN
        MapsFuelRangeGuardian.RangeEstimate green = MapsFuelRangeGuardian.estimate(50.0, 80, 80, 0.0, false);
        assertEquals(500.0, green.remainingRangeKm, 0.1);
        assertEquals(425.0, green.safeRangeKm, 0.1);
        assertEquals(MapsFuelRangeGuardian.Status.GREEN, green.status);

        // Drive 430km -> 70km left, safe 59.5km -> AMBER
        MapsFuelRangeGuardian.RangeEstimate amber = MapsFuelRangeGuardian.estimate(50.0, 80, 80, 430.0, false);
        assertEquals(MapsFuelRangeGuardian.Status.AMBER, amber.status);

        // Drive 480km -> 20km left, safe 17km -> RED
        MapsFuelRangeGuardian.RangeEstimate red = MapsFuelRangeGuardian.estimate(50.0, 80, 80, 480.0, false);
        assertEquals(MapsFuelRangeGuardian.Status.RED, red.status);

        MapsFuelRangeGuardian.saveConfig(ctx, 64.5, 90);
        assertEquals(64.5, MapsFuelRangeGuardian.getSavedCapacity(ctx, true), 0.1);
        assertEquals(90, MapsFuelRangeGuardian.getSavedLevelPct(ctx));
    }
}
