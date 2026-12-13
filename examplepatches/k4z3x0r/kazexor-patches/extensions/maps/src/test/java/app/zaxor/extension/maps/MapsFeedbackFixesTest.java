/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/maps/src/test/java/app/zaxor/extension/maps/MapsFeedbackFixesTest.java

package app.zaxor.extension.maps;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 32, manifest = Config.NONE)
public class MapsFeedbackFixesTest {

    @Before
    public void setUp() {
        MapsViewDeclutterAndZoomEngine.resetSpeedAutoZoomForTests();
    }

    @Test
    public void speedAutoZoomTriggersCityTiltAt50KmhAndHighwayZoomOutAt85KmhWithCooldown() {
        // Stationary / crawling (< 8 km/h) -> no jitter
        assertEquals(MapsViewDeclutterAndZoomEngine.SpeedAutoZoomAction.NONE,
                MapsViewDeclutterAndZoomEngine.evaluateSpeedAutoZoom(4f, 50, 1_000L));

        // City driving at 48 km/h -> Zoom in + 3D tilt for turns & roundabouts
        assertEquals(MapsViewDeclutterAndZoomEngine.SpeedAutoZoomAction.ZOOM_IN_AND_TILT_3D,
                MapsViewDeclutterAndZoomEngine.evaluateSpeedAutoZoom(48f, 50, 20_000L));

        // Cooldown prevents rapid re-trigger within 12s
        assertEquals(MapsViewDeclutterAndZoomEngine.SpeedAutoZoomAction.NONE,
                MapsViewDeclutterAndZoomEngine.evaluateSpeedAutoZoom(95f, 50, 25_000L));

        // After cooldown, entering highway >= 80 km/h -> Zoom out + flatten camera
        assertEquals(MapsViewDeclutterAndZoomEngine.SpeedAutoZoomAction.ZOOM_OUT_AND_FLATTEN,
                MapsViewDeclutterAndZoomEngine.evaluateSpeedAutoZoom(92f, 50, 40_000L));

        // Hysteresis deadband (65 km/h between 50 and 80) -> holds highway view without oscillation
        assertEquals(MapsViewDeclutterAndZoomEngine.SpeedAutoZoomAction.NONE,
                MapsViewDeclutterAndZoomEngine.evaluateSpeedAutoZoom(65f, 50, 60_000L));

        // Dropping back to <= 50 km/h -> city zoom-in + 3D tilt again
        assertEquals(MapsViewDeclutterAndZoomEngine.SpeedAutoZoomAction.ZOOM_IN_AND_TILT_3D,
                MapsViewDeclutterAndZoomEngine.evaluateSpeedAutoZoom(45f, 50, 80_000L));
    }

    @Test
    public void wazeStyleQuickHazardReportPersistsAndExportsGeoJson() {
        android.content.Context ctx = RuntimeEnvironment.getApplication();
        assertTrue(MapsCommunityAlertsAndOfflineEngine.reportLocalHazard(ctx, "POLICE", "Checkpoint", 50.0755, 14.4378));
        assertTrue(MapsCommunityAlertsAndOfflineEngine.reportLocalHazard(ctx, "SPEED_CAMERA", "Radar", 10.7725, 106.6980));
        assertFalse(MapsCommunityAlertsAndOfflineEngine.reportLocalHazard(ctx, "HAZARD", "Invalid", 999.0, 0.0));

        List<MapsCommunityAlertsAndOfflineEngine.CommunityAlert> list =
                MapsCommunityAlertsAndOfflineEngine.loadLocalHazardReports(ctx);
        assertEquals(2, list.size());
        assertEquals("SPEED_CAMERA", list.get(0).type);

        String geoJson = MapsCommunityAlertsAndOfflineEngine.exportLocalHazardReportsGeoJson(list);
        assertTrue(geoJson.contains("\"FeatureCollection\""));
        assertTrue(geoJson.contains("SPEED_CAMERA"));
        assertTrue(geoJson.contains("106.698"));
    }

    @Test
    public void routeTollSectionsParserExtractsCzechVietnameseAndEnglishTolls() {
        List<String> routeLabels = Arrays.asList(
                "Via D1 and E65",
                "This route has tolls (Mýtné / Vignette)",
                "Cao tốc CT.01 - Trạm thu phí Pháp Vân",
                "2 hr 15 min (198 km)"
        );
        List<String> out = MapsCommunityAlertsAndOfflineEngine.extractRouteTollSections(routeLabels);
        assertTrue(out.stream().anyMatch(s -> s.contains("D1")));
        assertTrue(out.stream().anyMatch(s -> s.contains("E65")));
        assertTrue(out.stream().anyMatch(s -> s.contains("CT.01")));
        assertTrue(out.stream().anyMatch(s -> s.contains("Mýtné")));
        assertTrue(out.stream().anyMatch(s -> s.contains("Trạm thu phí")));
    }
}
