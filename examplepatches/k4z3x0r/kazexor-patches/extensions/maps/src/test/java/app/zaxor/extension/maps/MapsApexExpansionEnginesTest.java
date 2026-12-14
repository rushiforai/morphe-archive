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
import static org.junit.Assert.assertTrue;

public class MapsApexExpansionEnginesTest {

    @Test
    public void navLayoutPolishAndPoiHelpersWork() {
        assertEquals(0, MapsNavLayoutPolishAndPoiEngine.clampElevateDp(-10));
        assertEquals(140, MapsNavLayoutPolishAndPoiEngine.clampElevateDp(500));
        assertTrue(MapsNavLayoutPolishAndPoiEngine.shouldHideAssistantButton("Voice search"));
        assertTrue(MapsNavLayoutPolishAndPoiEngine.shouldHideAssistantButton("Trợ lý Google"));
        assertFalse(MapsNavLayoutPolishAndPoiEngine.shouldHideAssistantButton("Directions"));

        assertEquals("★ 4.7 (1.5K)", MapsNavLayoutPolishAndPoiEngine.formatReviewCountBadge(4.7, 1500));
        assertEquals("★ 4.9 (1.2M)", MapsNavLayoutPolishAndPoiEngine.formatReviewCountBadge(4.9, 1_200_000));
        assertEquals("★ 4.2 (85)", MapsNavLayoutPolishAndPoiEngine.formatReviewCountBadge(4.2, 85));

        List<String> matched = MapsNavLayoutPolishAndPoiEngine.matchLabelSuggestions(
                "nha", Arrays.asList("Nhà riêng", "Công ty", "Quán Phở"), 3);
        assertEquals(1, matched.size());
        assertEquals("Nhà riêng", matched.get(0));
    }

    @Test
    public void vehicleAvatarHeadingSmoothingAndTunnelPulseWork() {
        // Shortest-arc wrap across 350 -> 10 degrees should move clockwise past 0
        float smoothed = MapsVehicleAvatarAndFreeformEngine.smoothHeadingDeg(350f, 10f, 0.5f);
        assertEquals(0f, smoothed, 0.01f);

        float alpha = MapsVehicleAvatarAndFreeformEngine.computeTunnelRhythmAlpha(400L);
        assertTrue("Expected alpha in [0.45..1.0], got " + alpha, alpha >= 0.44f && alpha <= 1.01f);

        assertEquals("⚡85%", MapsVehicleAvatarAndFreeformEngine.formatBatteryPill(85, true));
        assertEquals("🔋12%", MapsVehicleAvatarAndFreeformEngine.formatBatteryPill(12, false));
        assertEquals(MapsThemeAndShapeEngine.MODE_HYBRID_DARK_UI_LIGHT_MAP,
                MapsThemeAndShapeEngine.normalizeThemeMode("HYBRID"));
    }

    @Test
    public void universalMediaAccountTrimAndPriorityWork() {
        assertTrue(MapsUniversalMediaAndAccountEngine.isSupportedMediaPackage("app.morphe.android.apps.youtube.music"));
        assertTrue(MapsUniversalMediaAndAccountEngine.isSupportedMediaPackage("com.spotify.music"));
        assertFalse(MapsUniversalMediaAndAccountEngine.isSupportedMediaPackage("com.android.calculator2"));

        assertEquals("♪ Song — Artist",
                MapsUniversalMediaAndAccountEngine.formatNowPlayingCard("Song", "Artist", "Spotify"));

        assertTrue(MapsUniversalMediaAndAccountEngine.shouldHideAccountSheetItem("Your timeline"));
        assertTrue(MapsUniversalMediaAndAccountEngine.shouldHideAccountSheetItem("Chia sẻ vị trí"));
        assertFalse(MapsUniversalMediaAndAccountEngine.shouldHideAccountSheetItem("Settings"));

        assertEquals(500L, MapsUniversalMediaAndAccountEngine.resolveUpdateIntervalMs(
                MapsUniversalMediaAndAccountEngine.PRIORITY_HIGH_ACCURACY_GPS));
        assertEquals(2500L, MapsUniversalMediaAndAccountEngine.resolveUpdateIntervalMs(
                MapsUniversalMediaAndAccountEngine.PRIORITY_BALANCED));
    }

    @Test
    public void onlineCameraFeedsAndElevenLabsVoiceWork() {
        String q = MapsOnlineCameraFeedAndVoiceEngine.buildOverpassQuery(10.77, 106.69, 3000);
        assertTrue(q.contains("highway\"=\"speed_camera"));
        assertTrue(q.contains("around:3000"));

        String osmJson = "{\"elements\":["
                + "{\"lat\":10.772,\"lon\":106.698,\"tags\":{\"highway\":\"speed_camera\",\"maxspeed\":\"60\"}},"
                + "{\"lat\":10.775,\"lon\":106.701,\"tags\":{\"enforcement\":\"traffic_signals\"}}"
                + "]}";
        List<MapsOnlineCameraFeedAndVoiceEngine.OnlineCameraPoint> osm =
                MapsOnlineCameraFeedAndVoiceEngine.parseOverpassJson(osmJson);
        assertEquals(2, osm.size());
        assertEquals("speed_camera", osm.get(0).kind);
        assertEquals(60, osm.get(0).maxSpeedKmh);
        assertEquals("red_light", osm.get(1).kind);

        String blitzerJson = "{\"pois\":[{\"lat\":\"52.52\",\"lng\":\"13.40\",\"vmax\":\"50\",\"type\":\"101\"}]}";
        List<MapsOnlineCameraFeedAndVoiceEngine.OnlineCameraPoint> blitzer =
                MapsOnlineCameraFeedAndVoiceEngine.parseBlitzerJson(blitzerJson);
        assertEquals(1, blitzer.size());
        assertEquals("red_light", blitzer.get(0).kind);
        assertEquals(50, blitzer.get(0).maxSpeedKmh);

        String req = MapsOnlineCameraFeedAndVoiceEngine.buildElevenLabsRequestJson("Turn left", 0.5f, 0.8f);
        assertTrue(req.contains("eleven_multilingual_v2"));
        assertTrue(MapsOnlineCameraFeedAndVoiceEngine.cacheKeyForPrompt("v1", "Turn left").endsWith(".mp3"));
        assertTrue("ElevenLabs API key must be treated as sensitive and excluded from backup",
                ZaxorMapsPrefs.isSensitiveKey(ZaxorMapsPrefs.KEY_ELEVENLABS_API_KEY));
    }

    @Test
    public void c5TbtAndroidAutoAndBydAntiFlickerWork() {
        MapsExternalDisplayAndAutoProEngine.TurnManeuver m =
                MapsExternalDisplayAndAutoProEngine.parseTurnInstruction("200 m", "Rẽ trái vào Nguyễn Huệ");
        assertEquals("LEFT", m.direction);
        assertEquals("200 m", m.distance);

        MapsExternalDisplayAndAutoProEngine.resetAutoCatcherStats();
        MapsExternalDisplayAndAutoProEngine.recordAutoCatch();
        MapsExternalDisplayAndAutoProEngine.recordAutoSpin();
        assertTrue(MapsExternalDisplayAndAutoProEngine.formatAutoCatcherBadge().contains("Catch:1 • Spin:1"));

        // BYD GPS anti-flicker rejects impossible 50km jump in 1 second
        assertFalse(MapsBydAutomotiveEngine.shouldAcceptBydLocationFix(
                10.7700, 106.6900, 1000L,
                11.2000, 106.6900, 2000L,
                12f, 500));
        // Accepts normal 15m movement in 1 second (~54 km/h)
        assertTrue(MapsBydAutomotiveEngine.shouldAcceptBydLocationFix(
                10.77000, 106.69000, 1000L,
                10.77013, 106.69000, 2000L,
                8f, 500));
        assertEquals("⚡EV 78% • ~320 km", MapsBydAutomotiveEngine.formatNavCardEvBadge(78, 320, true));
    }
}
