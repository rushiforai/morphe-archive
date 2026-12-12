/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.location.GnssStatus;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Pure deterministic unit tests for all 5 original KazeXor Google Maps Apex engines:
 * Windshield HUD Mirror Projection, G-Force/Lean/Sprint/Impact Guard, Offline TSP 2-Opt
 * Route Optimizer, GNSS Satellite Skyplot + Anti-Spoof + Tunnel DR, and Offline Geo-Fence Wake Alarm.
 */
public final class MapsApexOriginalEnginesTest {

    // -------------------------------------------------------------------------
    // 1. Windshield HUD Mirror Projection
    // -------------------------------------------------------------------------

    @Test
    public void windshieldHudSpeedSmoothingAndLimitColorsWorkCleanly() {
        assertEquals(0f, MapsWindshieldHudProjector.smoothSpeedKmh(0f, 0.5f, false), 0.01f);
        float s1 = MapsWindshieldHudProjector.smoothSpeedKmh(0f, 60f, false);
        assertEquals(60f, s1, 0.01f);
        float s2 = MapsWindshieldHudProjector.smoothSpeedKmh(60f, 80f, true);
        assertEquals(67f, s2, 0.05f);

        int base = MapsWindshieldHudProjector.resolvePaletteColor(MapsWindshieldHudProjector.PALETTE_CYAN);
        assertEquals(base, MapsWindshieldHudProjector.computeSpeedReadoutColor(50f, 60, base));
        assertEquals(0xFFFFB300, MapsWindshieldHudProjector.computeSpeedReadoutColor(58f, 60, base));
        assertEquals(0xFFFF3B30, MapsWindshieldHudProjector.computeSpeedReadoutColor(66f, 60, base));
        assertEquals(MapsWindshieldHudProjector.PALETTE_CYAN, MapsWindshieldHudProjector.clampPalette(99));
    }

    // -------------------------------------------------------------------------
    // 2. G-Force Friction Circle, Lean Angle, Eco-Score, Sprint & Impact Guard
    // -------------------------------------------------------------------------

    @Test
    public void gForceLeanAngleEcoScoreAndSprintStopwatchAreExact() {
        assertEquals(1.0f, MapsCornerAndGForceTelemetryEngine.computeTotalG(0f, 9.80665f, 0f), 0.005f);
        assertEquals(0f, MapsCornerAndGForceTelemetryEngine.computeLeanAngleDeg(0f, 9.8f, 0f, 0f), 0.1f);
        assertEquals(45f, MapsCornerAndGForceTelemetryEngine.computeLeanAngleDeg(9.8f, 9.8f, 0f, 0f), 0.2f);
        assertEquals(35f, MapsCornerAndGForceTelemetryEngine.computeLeanAngleDeg(9.8f, 9.8f, 0f, 10f), 0.2f);

        float afterBrake = MapsCornerAndGForceTelemetryEngine.updateSmoothnessScore(100f, 0f, -0.60f, true);
        assertTrue(afterBrake < 96f);
        float recovered = MapsCornerAndGForceTelemetryEngine.updateSmoothnessScore(afterBrake, 0.05f, 0.05f, false);
        assertTrue(recovered > afterBrake);

        MapsCornerAndGForceTelemetryEngine.SprintState st = new MapsCornerAndGForceTelemetryEngine.SprintState();
        long t0 = 1_000_000_000L;
        MapsCornerAndGForceTelemetryEngine.stepSprintTimer(st, 0f, t0);
        assertEquals(MapsCornerAndGForceTelemetryEngine.SprintState.ARMED, st.phase);
        MapsCornerAndGForceTelemetryEngine.stepSprintTimer(st, 5f, t0 + 1_000_000_000L);
        assertEquals(MapsCornerAndGForceTelemetryEngine.SprintState.RUNNING, st.phase);
        MapsCornerAndGForceTelemetryEngine.stepSprintTimer(st, 62f, t0 + 4_500_000_000L);
        assertEquals(3.5f, st.zeroTo60Sec, 0.05f);
        MapsCornerAndGForceTelemetryEngine.stepSprintTimer(st, 102f, t0 + 8_200_000_000L);
        assertEquals(7.2f, st.zeroTo100Sec, 0.05f);
        assertEquals(MapsCornerAndGForceTelemetryEngine.SprintState.FINISHED, st.phase);

        // Impact guard ignores stationary phone drops (< 20 km/h) and catches high-speed collisions
        assertFalse(MapsCornerAndGForceTelemetryEngine.isImpactSpike(3.5f, 5f));
        assertTrue(MapsCornerAndGForceTelemetryEngine.isImpactSpike(3.1f, 45f));
    }

    // -------------------------------------------------------------------------
    // 3. Offline Multi-Stop Route Optimizer (TSP 2-Opt)
    // -------------------------------------------------------------------------

    @Test
    public void tspTwoOptSignificantlyShortensZigZagTourAndExportsGpxAndUrls() {
        // Scrambled zig-zag points along a line north-south
        List<MapsRouteStopOptimizerAndCorridorEngine.StopNode> zigZag = Arrays.asList(
                new MapsRouteStopOptimizerAndCorridorEngine.StopNode("Origin", 21.0000, 105.8000),
                new MapsRouteStopOptimizerAndCorridorEngine.StopNode("FarNorth", 21.0800, 105.8000),
                new MapsRouteStopOptimizerAndCorridorEngine.StopNode("Near1", 21.0150, 105.8000),
                new MapsRouteStopOptimizerAndCorridorEngine.StopNode("MidNorth", 21.0600, 105.8000),
                new MapsRouteStopOptimizerAndCorridorEngine.StopNode("Near2", 21.0300, 105.8000),
                new MapsRouteStopOptimizerAndCorridorEngine.StopNode("MidSouth", 21.0450, 105.8000)
        );
        MapsRouteStopOptimizerAndCorridorEngine.OptimizationResult openRes =
                MapsRouteStopOptimizerAndCorridorEngine.optimizeRoute(zigZag, false);
        assertEquals("Origin", openRes.ordered.get(0).name);
        assertTrue("Expected significant distance savings, saved=" + openRes.savedMeters,
                openRes.savedMeters > 10_000.0 && openRes.savedPercent > 40.0);
        assertEquals(zigZag.size(), openRes.ordered.size());

        MapsRouteStopOptimizerAndCorridorEngine.OptimizationResult loopRes =
                MapsRouteStopOptimizerAndCorridorEngine.optimizeRoute(zigZag, true);
        assertTrue(loopRes.optimizedMeters < loopRes.originalMeters);

        List<MapsRouteStopOptimizerAndCorridorEngine.StopNode> parsed =
                MapsRouteStopOptimizerAndCorridorEngine.parseStopsText(
                        "Depot, 21.0285, 105.8542\nhttps://maps.google.com/?q=21.0355,105.8321");
        assertEquals(2, parsed.size());
        assertEquals("Depot", parsed.get(0).name);

        List<String> urls = MapsRouteStopOptimizerAndCorridorEngine.buildGoogleMapsMultiStopUrls(
                openRes.ordered, false, "driving");
        assertEquals(1, urls.size());
        assertTrue(urls.get(0).contains("https://www.google.com/maps/dir/?api=1"));
        assertTrue(urls.get(0).contains("&waypoints="));

        String gpx = MapsRouteStopOptimizerAndCorridorEngine.exportOptimizedGpx(openRes.ordered);
        assertTrue(gpx.contains("<gpx version=\"1.1\""));
        assertTrue(gpx.contains("<rtept"));
    }

    // -------------------------------------------------------------------------
    // 4. GNSS Satellite Skyplot, Anti-Spoof Heuristics & Tunnel Dead-Reckoning
    // -------------------------------------------------------------------------

    @Test
    public void gnssSkyplotPolarProjectionAntiSpoofAndTunnelDrWorkCorrectly() {
        float[] zenith = MapsGnssSatelliteAndTunnelDeadReckoningEngine.projectPolar(0f, 90f, 100f, 100f, 80f);
        assertEquals(100f, zenith[0], 0.01f);
        assertEquals(100f, zenith[1], 0.01f);

        float[] northHorizon = MapsGnssSatelliteAndTunnelDeadReckoningEngine.projectPolar(0f, 0f, 100f, 100f, 80f);
        assertEquals(100f, northHorizon[0], 0.01f);
        assertEquals(20f, northHorizon[1], 0.01f);

        float[] eastHorizon = MapsGnssSatelliteAndTunnelDeadReckoningEngine.projectPolar(90f, 0f, 100f, 100f, 80f);
        assertEquals(180f, eastHorizon[0], 0.01f);
        assertEquals(100f, eastHorizon[1], 0.01f);

        assertTrue(MapsGnssSatelliteAndTunnelDeadReckoningEngine.isL5BandFrequencyHz(1176.45e6f));
        assertFalse(MapsGnssSatelliteAndTunnelDeadReckoningEngine.isL5BandFrequencyHz(1575.42e6f));

        // Teleport anomaly detected when Virtual Location is OFF, suppressed when Virtual Location is ON
        assertEquals(
                MapsGnssSatelliteAndTunnelDeadReckoningEngine.INTEGRITY_TELEPORT,
                MapsGnssSatelliteAndTunnelDeadReckoningEngine.evaluateIntegrity(null, 21.0, 105.8, 21.1, 105.8, 2000L, false));
        assertEquals(
                MapsGnssSatelliteAndTunnelDeadReckoningEngine.INTEGRITY_OK,
                MapsGnssSatelliteAndTunnelDeadReckoningEngine.evaluateIntegrity(null, 21.0, 105.8, 21.1, 105.8, 2000L, true));

        // Uniform artificial C/N0 spoofing signature detection
        List<MapsGnssSatelliteAndTunnelDeadReckoningEngine.SatPoint> spoofed = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            spoofed.add(new MapsGnssSatelliteAndTunnelDeadReckoningEngine.SatPoint(
                    GnssStatus.CONSTELLATION_GPS, i, i * 40f, 45f, 45.0f, true, false));
        }
        assertEquals(
                MapsGnssSatelliteAndTunnelDeadReckoningEngine.INTEGRITY_UNIFORM_CN0,
                MapsGnssSatelliteAndTunnelDeadReckoningEngine.evaluateIntegrity(
                        spoofed, Double.NaN, Double.NaN, Double.NaN, Double.NaN, 0L, false));

        // Tunnel Dead-Reckoning heading due North at 20 m/s for 20s (~384m)
        assertNull(MapsGnssSatelliteAndTunnelDeadReckoningEngine.projectDeadReckoning(21.0, 105.8, 0f, 20f, 2.0));
        MapsGnssSatelliteAndTunnelDeadReckoningEngine.DeadReckoningEstimate dr =
                MapsGnssSatelliteAndTunnelDeadReckoningEngine.projectDeadReckoning(21.0, 105.8, 0f, 20f, 20.0);
        assertNotNull(dr);
        assertTrue(dr.distanceMeters > 350.0 && dr.distanceMeters < 410.0);
        assertTrue(dr.lat > 21.003);
    }

    // -------------------------------------------------------------------------
    // 5. Offline Proximity Geo-Fence & Arrival Wake-Up Alarm
    // -------------------------------------------------------------------------

    @Test
    public void geoFenceArrivalAlarmFiresOnceAndRearmsWithHysteresis() {
        List<MapsGeoFenceAndDestinationWakeAlarmEngine.GeoAlarm> alarms = new ArrayList<>();
        alarms.add(new MapsGeoFenceAndDestinationWakeAlarmEngine.GeoAlarm(
                "a1", "My Dinh Bus Station", 21.0285, 105.7790, 500, false, true, false));

        // Far away -> no fire
        assertTrue(MapsGeoFenceAndDestinationWakeAlarmEngine.evaluateAlarms(alarms, 21.0100, 105.7790).isEmpty());

        // Enter within 500m -> fires once
        List<MapsGeoFenceAndDestinationWakeAlarmEngine.GeoAlarm> f1 =
                MapsGeoFenceAndDestinationWakeAlarmEngine.evaluateAlarms(alarms, 21.0290, 105.7790);
        assertEquals(1, f1.size());
        assertEquals("My Dinh Bus Station", f1.get(0).name);

        // Still inside -> does NOT double-fire
        assertTrue(MapsGeoFenceAndDestinationWakeAlarmEngine.evaluateAlarms(alarms, 21.0286, 105.7790).isEmpty());

        // Move > 1.35 * 500m away -> re-arms cleanly
        assertTrue(MapsGeoFenceAndDestinationWakeAlarmEngine.evaluateAlarms(alarms, 21.0400, 105.7790).isEmpty());
        assertFalse(alarms.get(0).triggered);

        short[] siren = MapsGeoFenceAndDestinationWakeAlarmEngine.generateWakeSirenPcm(22050, 600);
        assertEquals(13230, siren.length);
        boolean nonZero = false;
        for (short s : siren) {
            if (s != 0) { nonZero = true; break; }
        }
        assertTrue(nonZero);
    }

    // -------------------------------------------------------------------------
    // 6. Issue #85: AMOLED Material 3 Dark Surface Tokens & Better Offline Maps Area Expansion
    // -------------------------------------------------------------------------

    @Test
    public void amoledMaterial3TokensAndDarkGreySurfaceRemappingCoverMaps2649Surfaces() {
        assertEquals(MapsThemeAndShapeEngine.TIER_PURE_BLACK,
                MapsThemeAndShapeEngine.classifyMaterial3ColorToken("gm3_dark_default_color_background"));
        assertEquals(MapsThemeAndShapeEngine.TIER_PURE_BLACK,
                MapsThemeAndShapeEngine.classifyMaterial3ColorToken("geo_sys_color_aqua_surface_dim"));
        assertEquals(MapsThemeAndShapeEngine.TIER_PURE_BLACK,
                MapsThemeAndShapeEngine.classifyMaterial3ColorToken("background_material_dark"));
        assertEquals(MapsThemeAndShapeEngine.TIER_PURE_BLACK,
                MapsThemeAndShapeEngine.classifyMaterial3ColorToken("gmm_night_white"));
        assertEquals(MapsThemeAndShapeEngine.TIER_PURE_BLACK,
                MapsThemeAndShapeEngine.classifyMaterial3ColorToken("material_grey_white_1000"));
        assertEquals(MapsThemeAndShapeEngine.TIER_CONTAINER,
                MapsThemeAndShapeEngine.classifyMaterial3ColorToken("geo_sys_color_tonal_surface"));
        assertEquals(MapsThemeAndShapeEngine.TIER_CONTAINER,
                MapsThemeAndShapeEngine.classifyMaterial3ColorToken("settingslib_materialColorSurfaceContainer"));
        assertEquals(MapsThemeAndShapeEngine.TIER_CONTAINER_HIGH,
                MapsThemeAndShapeEngine.classifyMaterial3ColorToken("geo_sys_color_surface4"));
        assertEquals(MapsThemeAndShapeEngine.TIER_CONTAINER_HIGH,
                MapsThemeAndShapeEngine.classifyMaterial3ColorToken("og_elevation_dark_2"));
        assertEquals(MapsThemeAndShapeEngine.TIER_CONTAINER_HIGH,
                MapsThemeAndShapeEngine.classifyMaterial3ColorToken("google_grey800"));
        // Text/foreground tokens must NEVER be remapped to black.
        assertEquals(MapsThemeAndShapeEngine.TIER_NONE,
                MapsThemeAndShapeEngine.classifyMaterial3ColorToken("geo_sys_color_on_surface"));
        assertEquals(MapsThemeAndShapeEngine.TIER_NONE,
                MapsThemeAndShapeEngine.classifyMaterial3ColorToken("settingslib_materialColorOnSurface"));
        assertEquals(MapsThemeAndShapeEngine.TIER_NONE,
                MapsThemeAndShapeEngine.classifyMaterial3ColorToken("gm3_sys_color_dark_on_background"));

        // Dark charcoal surfaces (#131314..#444444) remap while colored pills & white text stay untouched.
        assertEquals(0xFF000000, MapsThemeAndShapeEngine.remapDarkGreySurfaceColor(0xFF1F1F1F));
        assertTrue(MapsThemeAndShapeEngine.remapDarkGreySurfaceColor(0xFF3C4043) != 0);
        assertEquals(0, MapsThemeAndShapeEngine.remapDarkGreySurfaceColor(0xFF1A73E8)); // Google Blue button
        assertEquals(0, MapsThemeAndShapeEngine.remapDarkGreySurfaceColor(0xFFE3E3E3)); // Light text

        // Jetpack Compose ColorScheme 64-bit sRGB surface remapping (pure black in dark, untouched in light/OFF).
        long composeDarkSurface = 0xFF13131400000000L;
        long composePureBlack = 0xFF00000000000000L;
        long composeLightSurface = 0xFFFFFFFF00000000L;
        long composeBlueAccent = 0xFF1A73E800000000L;
        assertEquals(composePureBlack, MapsThemeAndShapeEngine.resolveComposeDarkSurfaceColor(
                composeDarkSurface, MapsThemeAndShapeEngine.TIER_PURE_BLACK, true, 0xFF0A0D10, 0xFF12161B));
        assertEquals(composeDarkSurface, MapsThemeAndShapeEngine.resolveComposeDarkSurfaceColor(
                composeDarkSurface, MapsThemeAndShapeEngine.TIER_PURE_BLACK, false, 0xFF0A0D10, 0xFF12161B));
        assertEquals(composeLightSurface, MapsThemeAndShapeEngine.resolveComposeDarkSurfaceColor(
                composeLightSurface, MapsThemeAndShapeEngine.TIER_PURE_BLACK, true, 0xFF0A0D10, 0xFF12161B));
        assertEquals(composeBlueAccent, MapsThemeAndShapeEngine.resolveComposeDarkSurfaceColor(
                composeBlueAccent, MapsThemeAndShapeEngine.TIER_PURE_BLACK, true, 0xFF0A0D10, 0xFF12161B));
    }

    @Test
    public void betterOfflineMapsExpandsAreaLimitAndResizablePickerOnlyWhenEnabled() {
        long stockKm2 = 117_649L;
        assertEquals(stockKm2, MapsCommunityAlertsAndOfflineEngine.resolveMaxOfflineAreaKm2(stockKm2, false));
        assertEquals(
                MapsCommunityAlertsAndOfflineEngine.EXPANDED_OFFLINE_MAX_AREA_KM2,
                MapsCommunityAlertsAndOfflineEngine.resolveMaxOfflineAreaKm2(stockKm2, true));
        // Never downgrades if a future Maps build ships an even higher server limit.
        assertEquals(2_000_000L, MapsCommunityAlertsAndOfflineEngine.resolveMaxOfflineAreaKm2(2_000_000L, true));
        // Resizable 4-corner multi-map offline picker flag (#85).
        assertFalse(MapsCommunityAlertsAndOfflineEngine.resolveResizableOfflinePicker(false, false));
        assertTrue(MapsCommunityAlertsAndOfflineEngine.resolveResizableOfflinePicker(true, false));
        assertTrue(MapsCommunityAlertsAndOfflineEngine.resolveResizableOfflinePicker(false, true));
    }
}
