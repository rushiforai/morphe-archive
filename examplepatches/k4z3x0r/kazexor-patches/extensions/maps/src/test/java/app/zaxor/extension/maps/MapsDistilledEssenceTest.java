/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for the distilled 100% Clean-Room Google Maps essence engines:
 * - {@link MapsLocalPlacesVault} (Vietnamese diacritic search, Home/Work priority, KML/GPX/Takeout)
 * - {@link MapsSpeedCameraRadar} (OSM/CSV/GPX parser, ±45° heading-cone filter, speeding chime)
 * - {@link MapsOledPowerSaverActivity}, {@link MapsFloatingMediaStrip}, {@link MapsRegionAndProxy}
 */
public final class MapsDistilledEssenceTest {

    @Before
    public void setUp() {
        MapsSpeedCameraRadar.resetStateForTest();
    }

    @After
    public void tearDown() {
        MapsSpeedCameraRadar.resetStateForTest();
    }

    @Test
    public void localPlacesVault_supportsVietnameseDiacriticSearchHomeWorkPriorityAndFormats() {
        assertEquals("ho hoan kiem", MapsLocalPlacesVault.normalizeVietnamese("Hồ Hoàn Kiếm"));
        assertEquals("duong dien bien phu", MapsLocalPlacesVault.normalizeVietnamese("Đường Điện Biên Phủ"));

        List<MapsLocalPlacesVault.SavedPlace> list = Arrays.asList(
                new MapsLocalPlacesVault.SavedPlace(1L, "Favorite", "Phở Bát Đàn", "Ăn sáng ngon", 21.033, 105.845, 100L),
                new MapsLocalPlacesVault.SavedPlace(2L, "Work", "Cơ Quan Trung Tâm", "Tầng 12", 21.028, 105.854, 50L),
                new MapsLocalPlacesVault.SavedPlace(3L, "Home", "Nhà Riêng Cầu Giấy", "Ngõ 68", 21.036, 105.790, 10L)
        );

        // Home always sorts ahead of Work and Favorite
        List<MapsLocalPlacesVault.SavedPlace> all = MapsLocalPlacesVault.searchPlaces(list, "");
        assertEquals("Home", all.get(0).category);
        assertEquals("Work", all.get(1).category);
        assertEquals("Favorite", all.get(2).category);

        // Diacritic-insensitive search matches Vietnamese names & notes
        List<MapsLocalPlacesVault.SavedPlace> pho = MapsLocalPlacesVault.searchPlaces(list, "pho bat dan");
        assertEquals(1, pho.size());
        assertEquals("Phở Bát Đàn", pho.get(0).name);

        List<MapsLocalPlacesVault.SavedPlace> home = MapsLocalPlacesVault.searchPlaces(list, "cau giay");
        assertEquals(1, home.size());
        assertEquals("Home", home.get(0).category);

        // KML export -> import round-trip
        String kml = MapsLocalPlacesVault.exportToKml(list);
        assertTrue(kml.contains("<Placemark>"));
        List<MapsLocalPlacesVault.SavedPlace> fromKml = MapsLocalPlacesVault.importAnyFormat(kml);
        assertEquals(3, fromKml.size());
        assertEquals(21.033, fromKml.get(0).lat, 1e-4);

        // Google Takeout GeoJSON import
        String takeout = "{\"type\":\"FeatureCollection\",\"features\":[{\"type\":\"Feature\","
                + "\"geometry\":{\"type\":\"Point\",\"coordinates\":[105.854165,21.028511]},"
                + "\"properties\":{\"location\":{\"name\":\"Hồ Gươm\"},\"Comment\":\"Chiều mát\"}}]}";
        List<MapsLocalPlacesVault.SavedPlace> fromTakeout = MapsLocalPlacesVault.importAnyFormat(takeout);
        assertEquals(1, fromTakeout.size());
        assertEquals("Hồ Gươm", fromTakeout.get(0).name);
        assertEquals(21.028511, fromTakeout.get(0).lat, 1e-6);

        // Timeline GPX export
        String gpx = MapsLocalPlacesVault.exportTimelineToGpx(Collections.singletonList(
                new MapsLocalPlacesVault.VisitEntry(21.028511, 105.854165, 1700000000000L, "Stop")));
        assertTrue(gpx.contains("<trkpt lat=\"21.028511\" lon=\"105.854165\">"));

        // PII exclusion guard
        assertTrue(ZaxorMapsPrefs.isSensitiveKey(MapsLocalPlacesVault.KEY_PLACES_JSON));
        assertTrue(ZaxorMapsPrefs.isSensitiveKey(MapsLocalPlacesVault.KEY_TIMELINE_JSON));
    }

    @Test
    public void speedCameraRadar_parsesDatasetsFiltersForwardConeAndChimesWithCooldown() {
        String osmJson = "{\"elements\":["
                + "{\"lat\":21.0315,\"lon\":105.8541,\"tags\":{\"highway\":\"speed_camera\",\"maxspeed\":\"60\",\"name\":\"Cam North\"}},"
                + "{\"lat\":21.0255,\"lon\":105.8541,\"tags\":{\"surveillance:type\":\"ALPR\",\"name\":\"Flock South\"}}"
                + "]}";
        List<MapsSpeedCameraRadar.CameraNode> cams = MapsSpeedCameraRadar.parseCameraDataset(osmJson);
        assertEquals(2, cams.size());
        assertEquals(MapsSpeedCameraRadar.TYPE_SPEED, cams.get(0).type);
        assertEquals(60, cams.get(0).limitKmh);
        assertEquals(MapsSpeedCameraRadar.TYPE_ALPR, cams.get(1).type);

        // CSV parser
        List<MapsSpeedCameraRadar.CameraNode> csvCams = MapsSpeedCameraRadar.parseCameraDataset(
                "lat,lng,type,limit,dir,label\n21.0315,105.8541,RED_LIGHT,50,0,Nga Tu So\n");
        assertEquals(1, csvCams.size());
        assertEquals(MapsSpeedCameraRadar.TYPE_RED_LIGHT, csvCams.get(0).type);
        assertEquals(50, csvCams.get(0).limitKmh);

        // Driving NORTH (0 deg) from 21.0285 -> hits Cam North (~333m ahead), ignores Flock South (~333m behind!)
        MapsSpeedCameraRadar.AlertMatch northHit = MapsSpeedCameraRadar.evaluateCameras(
                cams, 21.0285, 105.8541, 15.0f, 0.0f, true, 500, 10_000L);
        assertNotNull(northHit);
        assertEquals("Cam North", northHit.camera.label);
        assertTrue(northHit.shouldChime);

        // Inside 12s cooldown -> still detects camera but suppresses duplicate chime
        MapsSpeedCameraRadar.AlertMatch cooldownHit = MapsSpeedCameraRadar.evaluateCameras(
                cams, 21.0290, 105.8541, 15.0f, 0.0f, true, 500, 15_000L);
        assertNotNull(cooldownHit);
        assertFalse(cooldownHit.shouldChime);

        // Driving EAST (90 deg) -> neither north nor south camera is inside ±45° forward cone
        MapsSpeedCameraRadar.AlertMatch eastMiss = MapsSpeedCameraRadar.evaluateCameras(
                cams, 21.0285, 105.8541, 15.0f, 90.0f, true, 500, 30_000L);
        assertNull(eastMiss);

        // Waze-style speeding chime hysteresis (+3 km/h) & 15s cooldown
        assertFalse(MapsSpeedCameraRadar.evaluateSpeedingChime(62, 60, 10_000L)); // below +3 km/h hysteresis
        assertTrue(MapsSpeedCameraRadar.evaluateSpeedingChime(64, 60, 20_000L));  // triggers chime
        assertFalse(MapsSpeedCameraRadar.evaluateSpeedingChime(68, 60, 25_000L)); // inside 15s cooldown
        assertTrue(MapsSpeedCameraRadar.evaluateSpeedingChime(68, 60, 36_000L));  // cooldown expired -> chime
    }

    @Test
    public void oledPowerSaverMediaStripAndRegionProxyValidatorsWorkCleanly() {
        assertEquals("72 km/h • E 90°", MapsOledPowerSaverActivity.formatSpeedLine(20f, false, 90f, true));
        assertEquals("0 mph • --", MapsOledPowerSaverActivity.formatSpeedLine(Float.NaN, true, 0f, false));

        MapsFloatingMediaStrip.NowPlaying track = new MapsFloatingMediaStrip.NowPlaying(
                "Lạc Trôi", "Sơn Tùng M-TP", true, 1000L);
        assertTrue(track.formatCompact().contains("Lạc Trôi"));
        assertTrue(track.formatCompact().contains("Sơn Tùng M-TP"));

        assertTrue(MapsRegionAndProxy.isValidProxyEndpoint("127.0.0.1", 8118));
        assertTrue(MapsRegionAndProxy.isValidProxyEndpoint("proxy.local", 1080));
        assertFalse(MapsRegionAndProxy.isValidProxyEndpoint("bad host!", 8080));
        assertFalse(MapsRegionAndProxy.isValidProxyEndpoint("127.0.0.1", 0));
        assertFalse(MapsRegionAndProxy.isValidProxyEndpoint("127.0.0.1", 99999));
        assertTrue(MapsRegionAndProxy.isLoopbackHost("localhost"));
        assertTrue(MapsRegionAndProxy.isLoopbackHost("127.0.0.1"));
        assertTrue(MapsRegionAndProxy.isLoopbackHost("::1"));
        assertFalse(MapsRegionAndProxy.isLoopbackHost("maps.google.com"));

        assertTrue(ZaxorMapsPrefs.isValidMapRegion("VN"));
        assertTrue(ZaxorMapsPrefs.isValidMapRegion(""));
        assertFalse(ZaxorMapsPrefs.isValidMapRegion("vn"));
        assertFalse(ZaxorMapsPrefs.isValidMapRegion("USA"));
        assertEquals("SOCKS", ZaxorMapsPrefs.normalizeProxyType("socks"));
        assertEquals("DIRECT", ZaxorMapsPrefs.normalizeProxyType("unknown"));
    }
}
