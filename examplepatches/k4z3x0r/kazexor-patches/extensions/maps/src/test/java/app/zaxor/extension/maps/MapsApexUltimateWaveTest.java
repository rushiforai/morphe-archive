/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class MapsApexUltimateWaveTest {

    @Test
    public void simCountryAndUltraCleanCanvasHelpersWork() {
        assertEquals("us", MapsRegionAndChromeUltraEngine.normalizeSimCountry(" US "));
        assertEquals("", MapsRegionAndChromeUltraEngine.normalizeSimCountry("123"));
        assertEquals("310410", MapsRegionAndChromeUltraEngine.resolveOperatorForCountry("us"));
        assertTrue(MapsRegionAndChromeUltraEngine.isBottomNavBarLabel("khám phá"));
        assertTrue(MapsRegionAndChromeUltraEngine.isCategoryChipLabel("coffee"));
        assertTrue(MapsRegionAndChromeUltraEngine.isLiveViewArLabel("Live View"));
        assertTrue(MapsRegionAndChromeUltraEngine.isRecenterButtonLabel("Re-center"));
    }

    @Test
    public void floatingJoystickStepMathWorks() {
        double[] nextNorth = MapsJoystickAndEphemeralEngine.stepCoordinate(10.0, 106.0, 111.32, 0.0);
        assertEquals(10.001, nextNorth[0], 0.0001);
        assertEquals(106.0, nextNorth[1], 0.0001);
    }

    @Test
    public void sectionControlWeatherAndSunGlareWork() {
        // 5 km in 3 minutes = 100 km/h
        assertEquals(100.0, MapsSectionControlAndWeatherEngine.computeAverageSpeedKmh(5000.0, 180_000L), 0.1);
        // 10 km zone @ 80 km/h (450s allowed); covered 5 km in 180s -> 270s left for 5 km -> 66.67 km/h max
        assertEquals(66.67, MapsSectionControlAndWeatherEngine.computeSafeRemainingSpeedKmh(10_000.0, 5000.0, 180_000L, 80.0), 0.2);

        assertEquals("Early +5m", MapsSectionControlAndWeatherEngine.formatArrivalDelta(600_000L, 300_000L, false));
        assertEquals("Trễ -5p", MapsSectionControlAndWeatherEngine.formatArrivalDelta(300_000L, 600_000L, true));

        double[] sun = MapsSectionControlAndWeatherEngine.computeSolarPosition(10.77, 106.69, 172, 10.0);
        assertTrue(sun[0] >= 0.0 && sun[0] <= 360.0);
        assertTrue(MapsSectionControlAndWeatherEngine.isSunGlareWarning(270.0, 265.0, 15.0));
        assertFalse(MapsSectionControlAndWeatherEngine.isSunGlareWarning(90.0, 265.0, 15.0));

        assertEquals("🌧 27°C", MapsSectionControlAndWeatherEngine.parseOpenMeteoBadge(
                "{\"current_weather\":{\"temperature\":27.4,\"weathercode\":61}}"));
    }

    @Test
    public void stationaryDimmerAndObdPidDecodersWork() {
        MapsGloveLockAndHardwareEngine.resetStationaryForTest();
        assertFalse(MapsGloveLockAndHardwareEngine.evaluateStationaryDim(0f, 1000L));
        assertTrue(MapsGloveLockAndHardwareEngine.evaluateStationaryDim(0f, 47_000L));
        assertFalse(MapsGloveLockAndHardwareEngine.evaluateStationaryDim(12f, 48_000L));

        // 41 0C 1A F8 -> ((0x1A*256)+0xF8)/4 = 6904/4 = 1726 RPM
        assertEquals(1726, MapsObdAndVehicleLedgerEngine.decodeObdRpm("41 0C 1A F8"));
        // 41 05 7B -> 123 - 40 = 83°C
        assertEquals(83, MapsObdAndVehicleLedgerEngine.decodeObdCoolantC("41 05 7B"));
        // 41 2F 80 -> 128*100/255 = 50%
        assertEquals(50, MapsObdAndVehicleLedgerEngine.decodeObdFuelPct("41 2F 80"));
        assertTrue(MapsObdAndVehicleLedgerEngine.isMaintenanceDue(2050f, 2000f));
    }

    @Test
    public void surveyCoordinatesAreaRulerAndConvoyCodeWork() {
        String dms = MapsSurveyRulerAndFieldToolkitEngine.formatDms(10.7725, 106.6980);
        assertTrue(dms.contains("10°46'") && dms.contains("106°41'"));

        String utm = MapsSurveyRulerAndFieldToolkitEngine.formatUtmAndVn2000(10.7725, 106.6980);
        assertTrue(utm.contains("UTM 48N") && utm.contains("VN-2000"));

        // ~100m x 100m square near equator (~10,000 m²)
        List<double[]> square = Arrays.asList(
                new double[]{0.0, 0.0},
                new double[]{0.0, 0.0008983},
                new double[]{0.0008983, 0.0008983},
                new double[]{0.0008983, 0.0}
        );
        double area = MapsSurveyRulerAndFieldToolkitEngine.computePolygonAreaSqMeters(square);
        assertTrue("Expected ~10000 m², got " + area, area > 9500.0 && area < 10500.0);

        String code = MapsSurveyRulerAndFieldToolkitEngine.encodeConvoyCode(10.7725, 106.6980);
        assertTrue(code.startsWith("KX-"));
        double[] decoded = MapsSurveyRulerAndFieldToolkitEngine.decodeConvoyCode(code);
        assertNotNull(decoded);
        assertEquals(10.7725, decoded[0], 0.0002);
        assertEquals(106.6980, decoded[1], 0.0002);
    }
}
