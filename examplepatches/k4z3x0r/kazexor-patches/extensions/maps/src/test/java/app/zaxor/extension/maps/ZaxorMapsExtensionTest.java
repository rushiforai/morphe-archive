package app.zaxor.extension.maps;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class ZaxorMapsExtensionTest {
    @Before
    public void resetStaticFlags() {
        ZaxorMapsPrefs.MASTER_PAUSED = false;
        ZaxorMapsPrefs.PIP_ENABLED = true;
        ZaxorMapsPrefs.NO_LIVE_UPDATE = false;
        ZaxorMapsPrefs.KEEP_AWAKE = false;
        ZaxorMapsPrefs.DISABLE_HAPTICS = false;
        ZaxorMapsPrefs.LIVE_HUD = false;
        ZaxorMapsPrefs.HUD_IMPERIAL = false;
        ZaxorMapsPrefs.CLEAN_SHARE = true;
        ZaxorMapsPrefs.ELEVATE_NAV_BUTTONS = true;
        ZaxorMapsPrefs.ELEVATE_NAV_DP = 165;
        ZaxorMapsPrefs.SHOW_NAV_ICONS = true;
        ZaxorMapsPrefs.NAVATAR_ALL_MODES = true;
        ZaxorMapsPrefs.AA_ANY_MODE = true;
        ZaxorMapsPrefs.AA_ALWAYS_TWO_WHEELER = false;
        ZaxorMapsPrefs.AA_SKIP_PRIVATE_CAR = true;
        ZaxorMapsPrefs.BYD_BATTERY_CARD = true;
        ZaxorMapsPrefs.SHORT_LINK_EXPAND = true;
        ZaxorMapsPrefs.NAV_AUDIO_CHANNEL = MapsAudioRouting.CHANNEL_AUTO_BYD;
        ZaxorMapsPrefs.TTS_ENHANCEMENT = true;
        ZaxorMapsPrefs.BYD_MOTION_SENSORS = true;
        ZaxorMapsPrefs.EV_BATTERY_ICON = true;
        ZaxorMapsPrefs.BLOCK_UPDATES = true;
        ZaxorMapsPrefs.SPOOF_INSTALLER = true;
        ZaxorMapsPrefs.ALWAYS_SCALEBAR = true;
        ZaxorMapsPrefs.HIDE_LIVE_VIEW = false;
        ZaxorMapsPrefs.UNLOCK_SPEED_LIMITS = true;
        ZaxorMapsPrefs.UNLOCK_3D_NAV = true;
        ZaxorMapsPrefs.VIRTUAL_LOC_MODE = 0;
        ZaxorMapsPrefs.VIRTUAL_LOC_JITTER_M = 500;
        ZaxorMapsPrefs.VIRTUAL_LOC_COORDS = "21.028511, 105.854165";
        ZaxorMapsPrefs.APP_LOCK_ENABLED = false;
        ZaxorMapsPrefs.APP_LOCK_TIMEOUT_SEC = 60;
        ZaxorMapsPrefs.PRIVACY_SHIELD_MODE = 0;
        ZaxorMapsPrefs.BRIGHTNESS_BOOST_PCT = 0;
        ZaxorMapsPrefs.NIGHT_DIMMER_PCT = 0;
        ZaxorMapsPrefs.ORIENTATION_MODE = 0;
        ZaxorMapsPrefs.IMMERSIVE_MODE = false;
        ZaxorMapsPrefs.FONT_SCALE_PCT = 0;
        ZaxorMapsPrefs.DOUBLE_BACK_EXIT = false;
        ZaxorMapsPrefs.HIDE_WATERMARK = false;
        ZaxorMapsPrefs.DISABLE_VIDEO_AUTOPLAY = true;
        ZaxorMapsPrefs.DISABLE_SURVEYS = true;
        ZaxorMapsPrefs.ALLOW_OFFLINE_MOBILE = false;
        ZaxorMapsPrefs.UNLOCK_SPEED_CAM_ALERTS = true;
        ZaxorMapsPrefs.HIDE_ASK_MAPS = true;
        ZaxorMapsPrefs.DENSITY_SCALE_PCT = 0;
        ZaxorMapsPrefs.EXTERNAL_LINKS = true;
        ZaxorMapsPrefs.AUTO_NIGHT_DIMMER = false;
        ZaxorMapsPrefs.AUTO_NIGHT_START_HR = 19;
        ZaxorMapsPrefs.AUTO_NIGHT_END_HR = 6;
        ZaxorMapsPrefs.TRIP_EV_MODE = false;
        ZaxorMapsPrefs.TRIP_CONSUMPTION_X10 = 75;
        ZaxorMapsPrefs.TRIP_UNIT_PRICE = 22000;
        ZaxorMapsPrefs.TRIP_CURRENCY = "VND";
        ZaxorMapsPrefs.VIETMAP_PROVIDER = "";
        ZaxorMapsPrefs.SPEED_ALERT_KMH = 0;
        ZaxorMapsPrefs.SPEED_ALERT_SOUND = true;
        ZaxorMapsPrefs.DRIVING_BREAK_MIN = 0;
        ZaxorMapsPrefs.THERMAL_SHIELD_ENABLED = false;
        ZaxorMapsPrefs.THERMAL_THRESHOLD_C = MapsThermalShield.DEFAULT_THRESHOLD_C;
        ZaxorMapsPrefs.THERMAL_AUTO_DIM = true;
        MapsDoubleBackExit.resetForTest();
        MapsAppLock.resetForTest();
        MapsGpxRecorder.clearTrip();
        MapsTripComputer.stop();
        MapsTripComputer.reset();
        MapsSpeedLimitAlert.resetState();
        MapsDrivingGuard.resetSession();
        MapsThermalShield.resetState();
    }

    @After
    public void tearDown() {
        resetStaticFlags();
    }

    @Test
    public void cleanShareStripsMapsTrackingParamsAndPreservesPlaceQuery() {
        String dirty = "Check this place https://maps.app.goo.gl/AbCd123?g_st=ic&entry=gps&coh=1234&utm_source=share&q=Hanoi";
        String cleaned = MapsCleanShare.cleanText(dirty);
        assertEquals("Check this place https://maps.app.goo.gl/AbCd123?q=Hanoi", cleaned);

        String onlyTrackers = "https://www.google.com/maps/place/Test?g_st=ac&g_ep=xyz&fbclid=abc#anchor";
        assertEquals("https://www.google.com/maps/place/Test#anchor", MapsCleanShare.cleanUrl(onlyTrackers));

        String nonMaps = "https://example.com/page?utm_source=keep&g_st=keep";
        assertEquals(nonMaps, MapsCleanShare.cleanUrl(nonMaps));

        // Spoofed Maps domain embedded in query string of unrelated host MUST NOT be modified!
        String spoofed = "https://evil.example/redirect?u=maps.app.goo.gl&g_st=ic";
        assertEquals(spoofed, MapsCleanShare.cleanUrl(spoofed));

        // Regional Google Maps domain + trailing sentence punctuation preserved!
        String regional = "Meet here (https://www.google.co.jp/maps/place/Tokyo?g_st=ic&q=Tokyo).";
        assertEquals("Meet here (https://www.google.co.jp/maps/place/Tokyo?q=Tokyo).", MapsCleanShare.cleanText(regional));
    }

    @Test
    public void liveHudFormatsCompassBearingsAccurately() {
        assertEquals("N 0\u00B0", MapsLiveHud.formatBearing(0f));
        assertEquals("NE 45\u00B0", MapsLiveHud.formatBearing(45f));
        assertEquals("E 90\u00B0", MapsLiveHud.formatBearing(90f));
        assertEquals("S 180\u00B0", MapsLiveHud.formatBearing(180f));
        assertEquals("W 270\u00B0", MapsLiveHud.formatBearing(-90f));
        assertEquals("N 0\u00B0", MapsLiveHud.formatBearing(360f));
        assertEquals("N 0\u00B0", MapsLiveHud.formatBearing(359.8f));
    }

    @Test
    public void settingsExportAndImportEnforceStrictTypedAllowlist() throws Exception {
        Map<String, Object> ungoogledSource = new HashMap<>();
        ungoogledSource.put("black_theme", true);
        ungoogledSource.put("proxy", "192.168.1.5:8080");
        ungoogledSource.put("proxy_on", true);
        ungoogledSource.put("proxy_host", "192.168.1.5");
        ungoogledSource.put("proxy_port", 8080);
        ungoogledSource.put("location_sharing_notice_accepted", Collections.singleton("user@gmail.com"));
        ungoogledSource.put("prev_dark_mode", 1);
        ungoogledSource.put("elevenlabs_api_key", "sk_live_secret");

        JSONObject exported = ZaxorMapsPrefs.filterExportForTest(ungoogledSource, true);
        assertTrue(exported.getBoolean("black_theme"));
        assertFalse(exported.has("proxy"));
        assertFalse(exported.has("proxy_on"));
        assertFalse(exported.has("proxy_host"));
        assertFalse(exported.has("proxy_port"));
        assertFalse(exported.has("location_sharing_notice_accepted"));
        assertFalse(exported.has("prev_dark_mode"));
        assertFalse(exported.has("elevenlabs_api_key"));

        // Import rejects proxy hijack, wrong types, and clamps dp bounds
        String malicious = "{\"schema\":\"zaxor-maps-settings-v1\","
                + "\"zaxor\":{\"keep_awake\":true,\"elevate_nav_dp\":999,\"live_hud\":\"bad_type\",\"api_key\":\"x\"},"
                + "\"ungoogled\":{\"proxy_on\":true,\"proxy_host\":\"evil.example\",\"proxy_port\":3128,"
                + "\"speeding_chime\":true,\"black_theme\":true,\"location_sharing_notice_accepted\":\"a@b.com\"}}";
        Map<String, Object> parsed = ZaxorMapsPrefs.validateImportForTest(malicious);
        assertNotNull(parsed);
        assertEquals(Boolean.TRUE, parsed.get("zaxor.keep_awake"));
        assertEquals(400, parsed.get("zaxor.elevate_nav_dp"));
        assertFalse(parsed.containsKey("zaxor.live_hud"));
        assertFalse(parsed.containsKey("zaxor.api_key"));
        assertEquals(Boolean.TRUE, parsed.get("ungoogled.black_theme"));
        assertFalse(parsed.containsKey("ungoogled.proxy_on"));
        assertFalse(parsed.containsKey("ungoogled.proxy_host"));
        assertFalse(parsed.containsKey("ungoogled.speeding_chime"));
        assertFalse(parsed.containsKey("ungoogled.location_sharing_notice_accepted"));
    }

    @Test
    public void blitzerHardeningAndBydBoundsAndSsmlStrip() {
        String hostileJson = "{\"pois\":["
                + "{\"lat\":\"Infinity\",\"lng\":\"13.4\",\"vmax\":\"50\",\"type\":\"1\"},"
                + "{\"lat\":\"95.0\",\"lng\":\"13.4\",\"vmax\":\"50\",\"type\":\"1\"},"
                + "{\"lat\":\"52.52\",\"lng\":\"13.40\",\"vmax\":\"-10\",\"type\":\"1\",\"street\":\"" + new String(new char[200]).replace('\0', 'A') + "\"}"
                + "]}";
        List<BlitzerMobileCameras.Trap> traps = BlitzerMobileCameras.parsePoisJson(hostileJson);
        assertEquals(1, traps.size());
        assertEquals(0, traps.get(0).maxSpeedKmh);
        assertEquals(120, traps.get(0).street.length());
        assertEquals(52.5, BlitzerMobileCameras.snapToGridCenter(52.52), 1e-6);

        assertEquals("78% (320 km)", MapsBydVehicle.formatTelemetry(78.2f, 320.4f));
        assertEquals("", MapsBydVehicle.formatTelemetry(Float.NaN, -5f));
        assertEquals("", MapsBydVehicle.formatTelemetry(150f, 50000f));

        assertEquals("Turn left ahead", VoiceSynthesisRouter.stripSsml("<speak>Turn <emphasis>left</emphasis> ahead</speak>"));
        assertNull(VoiceSynthesisRouter.stripSsml("   <break time=\"1s\"/>  "));
    }

    @Test
    public void blitzerJsonParserHandlesValidAndMalformedInput() {
        String json = "{\"pois\":["
                + "{\"lat\":\"52.5200\",\"lng\":\"13.4050\",\"vmax\":\"50\",\"type\":\"1\",\"street\":\"Alexanderplatz\"},"
                + "{\"lat\":\"bad\",\"lng\":\"13.4\",\"vmax\":\"30\",\"type\":\"2\"},"
                + "{\"lat\":\"48.1351\",\"lng\":\"11.5820\",\"vmax\":\"80\",\"type\":\"ts\",\"street\":\"A9\"}"
                + "]}";
        List<BlitzerMobileCameras.Trap> traps = BlitzerMobileCameras.parsePoisJson(json);
        assertEquals(2, traps.size());
        assertEquals(52.52, traps.get(0).lat, 1e-4);
        assertEquals(50, traps.get(0).maxSpeedKmh);
        assertEquals("Alexanderplatz", traps.get(0).street);
        assertEquals(80, traps.get(1).maxSpeedKmh);
        assertEquals(0, traps.get(1).typeCode);
        assertTrue(BlitzerMobileCameras.parsePoisJson("not json").isEmpty());
        assertTrue(BlitzerMobileCameras.parsePoisJson("").isEmpty());
    }

    @Test
    public void pictureInPictureAndLiveUpdateRespectMasterPause() {
        ZaxorMapsPrefs.PIP_ENABLED = false;
        assertFalse(MapsPictureInPicture.autoEnter(true));
        ZaxorMapsPrefs.MASTER_PAUSED = true;
        assertTrue(MapsPictureInPicture.autoEnter(true));

        ZaxorMapsPrefs.MASTER_PAUSED = false;
        ZaxorMapsPrefs.NO_LIVE_UPDATE = true;
        assertFalse(MapsLiveUpdateControl.filterPromotedOngoing(true));
        ZaxorMapsPrefs.NO_LIVE_UPDATE = false;
        assertTrue(MapsLiveUpdateControl.filterPromotedOngoing(true));
        ZaxorMapsPrefs.NO_LIVE_UPDATE = true;
        ZaxorMapsPrefs.MASTER_PAUSED = true;
        assertTrue(MapsLiveUpdateControl.filterPromotedOngoing(true));
    }

    @Test
    public void rightNavButtonsApplyDpAndRespectToggle() {
        ZaxorMapsPrefs.ELEVATE_NAV_BUTTONS = true;
        ZaxorMapsPrefs.ELEVATE_NAV_DP = 180;
        assertTrue(MapsRightNavButtons.shouldElevate(false));
        assertEquals(180, MapsRightNavButtons.applyElevationDp(64));
        assertEquals(220, MapsRightNavButtons.applyElevationDp(220));

        ZaxorMapsPrefs.ELEVATE_NAV_BUTTONS = false;
        assertFalse(MapsRightNavButtons.shouldElevate(false));
        assertEquals(64, MapsRightNavButtons.applyElevationDp(64));

        ZaxorMapsPrefs.ELEVATE_NAV_BUTTONS = true;
        ZaxorMapsPrefs.MASTER_PAUSED = true;
        assertFalse(MapsRightNavButtons.shouldElevate(false));
        assertEquals(64, MapsRightNavButtons.applyElevationDp(64));
    }

    @Test
    public void carModesRespectIndividualTogglesAndMasterPause() {
        Object drive = "DRIVE";
        Object twoWheeler = "TWO_WHEELER";

        ZaxorMapsPrefs.AA_ANY_MODE = true;
        assertTrue(MapsCarModes.allowAnyTravelMode());
        assertFalse(MapsCarModes.filterMismatchGuard(true));
        assertSame(twoWheeler, MapsCarModes.resolveSessionSupportedMode(drive, twoWheeler));

        ZaxorMapsPrefs.AA_ALWAYS_TWO_WHEELER = true;
        assertSame(twoWheeler, MapsCarModes.overrideSupportedMode(drive, twoWheeler));

        ZaxorMapsPrefs.AA_ALWAYS_TWO_WHEELER = false;
        assertSame(drive, MapsCarModes.overrideSupportedMode(drive, twoWheeler));

        ZaxorMapsPrefs.AA_SKIP_PRIVATE_CAR = true;
        assertTrue(MapsCarModes.shouldSkipPrivateCarConnection());

        ZaxorMapsPrefs.MASTER_PAUSED = true;
        assertFalse(MapsCarModes.allowAnyTravelMode());
        assertTrue(MapsCarModes.filterMismatchGuard(true));
        assertFalse(MapsCarModes.filterMismatchGuard(false));
        assertSame(drive, MapsCarModes.resolveSessionSupportedMode(drive, twoWheeler));
        assertFalse(MapsCarModes.shouldSkipPrivateCarConnection());
    }

    @Test
    public void clampDpAndHookCountersWorkReliably() {
        assertEquals(0, ZaxorMapsPrefs.clampDp(-50));
        assertEquals(165, ZaxorMapsPrefs.clampDp(165));
        assertEquals(400, ZaxorMapsPrefs.clampDp(999));

        ZaxorMapsPrefs.recordHit("unit.test.counter");
        ZaxorMapsPrefs.recordHit("unit.test.counter");
        Map<String, Integer> hits = ZaxorMapsPrefs.snapshotHits();
        assertTrue(hits.get("unit.test.counter") >= 2);
    }

    @Test
    public void shortLinkExpanderStrictlyValidatesHostsAndTargets() {
        assertTrue(MapsShortLinkExpander.isShortLinkUrl("https://maps.app.goo.gl/AbCd12345"));
        assertFalse(MapsShortLinkExpander.isShortLinkUrl("http://maps.app.goo.gl/AbCd12345"));
        assertFalse(MapsShortLinkExpander.isShortLinkUrl("https://maps.app.goo.gl/"));
        assertFalse(MapsShortLinkExpander.isShortLinkUrl("https://evil.example/maps.app.goo.gl/abc"));
        assertFalse(MapsShortLinkExpander.isShortLinkUrl("https://user@maps.app.goo.gl/abc"));
        assertFalse(MapsShortLinkExpander.isShortLinkUrl("https://maps.app.goo.gl:8443/abc"));

        assertTrue(MapsShortLinkExpander.isMapsTargetUrl("https://www.google.com/maps/place/Hanoi"));
        assertTrue(MapsShortLinkExpander.isMapsTargetUrl("https://google.co.jp/maps?q=Tokyo"));
        assertTrue(MapsShortLinkExpander.isMapsTargetUrl("https://maps.google.com/?q=21.0285,105.8542"));
        assertFalse(MapsShortLinkExpander.isMapsTargetUrl("http://www.google.com/maps/place/Hanoi"));
        assertFalse(MapsShortLinkExpander.isMapsTargetUrl("https://www.google.com/search?q=phishing"));
        assertFalse(MapsShortLinkExpander.isMapsTargetUrl("https://evil.example/maps/place/Hanoi"));
        assertFalse(MapsShortLinkExpander.isMapsTargetUrl("https://user:pass@www.google.com/maps/place/Hanoi"));

        Map<String, MapsShortLinkExpander.InFlight> inflight = new HashMap<>();
        MapsShortLinkExpander.InFlight first = MapsShortLinkExpander.startExpanding(inflight, "https://maps.app.goo.gl/x", 1000L);
        assertNotNull(first);
        assertNull(MapsShortLinkExpander.startExpanding(inflight, "https://maps.app.goo.gl/x", 2000L));
        MapsShortLinkExpander.finishExpanding(inflight, "https://maps.app.goo.gl/x", first);
        assertNotNull(MapsShortLinkExpander.startExpanding(inflight, "https://maps.app.goo.gl/x", 3000L));
    }

    @Test
    public void audioRoutingTtsBydImuAndEvBatteryIconBehaveSafely() {
        // Audio routing
        assertEquals(MapsAudioRouting.STREAM_BYD_NAVI,
                MapsAudioRouting.resolveTargetStream(MapsAudioRouting.CHANNEL_AUTO_BYD, true, true));
        assertEquals(-1, MapsAudioRouting.resolveTargetStream(MapsAudioRouting.CHANNEL_AUTO_BYD, false, true));
        assertEquals(-1, MapsAudioRouting.resolveTargetStream(MapsAudioRouting.CHANNEL_AUTO_BYD, true, false));
        assertEquals(android.media.AudioManager.STREAM_ALARM,
                MapsAudioRouting.resolveTargetStream(MapsAudioRouting.CHANNEL_ALARM, false, false));
        assertEquals(-1, MapsAudioRouting.resolveTargetStream(MapsAudioRouting.CHANNEL_STOCK, true, true));
        assertEquals(0, MapsAudioRouting.clampChannel(-5));
        assertEquals(0, MapsAudioRouting.clampChannel(99));
        assertTrue(MapsAudioRouting.isBydString("BYD Auto"));
        assertFalse(MapsAudioRouting.isBydString("Xiaomi"));

        // TTS enhancement respects Master Pause
        ZaxorMapsPrefs.TTS_ENHANCEMENT = true;
        ZaxorMapsPrefs.MASTER_PAUSED = false;
        assertTrue(MapsTtsEnhancement.preferSynthesized());
        ZaxorMapsPrefs.MASTER_PAUSED = true;
        assertFalse(MapsTtsEnhancement.preferSynthesized());
        ZaxorMapsPrefs.MASTER_PAUSED = false;

        // BYD IMU quarter-turn compensation & classification
        float[] chip = {2.0f, 5.0f};
        float[] bydApp = {5.0f, -2.0f};
        assertEquals(MapsBydMotionSensors.TURN_BYD, MapsBydMotionSensors.classifyTurn(bydApp, chip));
        assertEquals(MapsBydMotionSensors.TURN_NONE, MapsBydMotionSensors.classifyTurn(chip, chip));
        MapsBydMotionSensors.undoBydQuarterTurn(bydApp);
        assertEquals(2.0f, bydApp[0], 1e-5f);
        assertEquals(5.0f, bydApp[1], 1e-5f);

        // EV battery icon parser & color thresholds
        assertEquals(72, MapsEvBatteryIcon.parsePercentLevel("72%"));
        assertEquals(-5, MapsEvBatteryIcon.parsePercentLevel("-5%"));
        assertEquals(Integer.MIN_VALUE, MapsEvBatteryIcon.parsePercentLevel("Arrive with 79%"));
        assertTrue(MapsEvBatteryIcon.isMapsUnknown("-2,147,483,648%"));
        assertFalse(MapsEvBatteryIcon.isMapsUnknown("66%"));
        assertEquals(0xFF1E8E3E, MapsEvBatteryIcon.colorForLevel(50));
        assertEquals(0xFFE37400, MapsEvBatteryIcon.colorForLevel(30));
        assertEquals(0xFFD93025, MapsEvBatteryIcon.colorForLevel(10));
    }

    @Test
    public void wave3InstallerSpoofScalebarDoubleBackAndAppLockLogic() {
        // Installer spoof only touches Maps' own package, never arbitrary third-party packages
        assertTrue(MapsInstallerSpoof.shouldSpoofForPackage("app.zaxor.android.apps.maps", "app.zaxor.android.apps.maps"));
        assertTrue(MapsInstallerSpoof.shouldSpoofForPackage("com.google.android.apps.maps", "app.zaxor.android.apps.maps"));
        assertFalse(MapsInstallerSpoof.shouldSpoofForPackage("com.whatsapp", "app.zaxor.android.apps.maps"));
        assertFalse(MapsInstallerSpoof.shouldSpoofForPackage("", "app.zaxor.android.apps.maps"));

        // Font scale clamping
        assertEquals(0, MapsMapUiTweaks.clampFontScalePct(0));
        assertEquals(0, MapsMapUiTweaks.clampFontScalePct(-10));
        assertEquals(75, MapsMapUiTweaks.clampFontScalePct(40));
        assertEquals(130, MapsMapUiTweaks.clampFontScalePct(130));
        assertEquals(160, MapsMapUiTweaks.clampFontScalePct(300));

        // Double-back exit monotonic window & Activity filter
        assertTrue(MapsDoubleBackExit.isMainMapsActivity("com.google.android.maps.MapsActivity"));
        assertFalse(MapsDoubleBackExit.isMainMapsActivity("org.ungoogled.ui.CustomizationActivity"));
        assertTrue(MapsDoubleBackExit.shouldConsumeFirstPress(0L, 10_000L, 2000L));
        assertFalse(MapsDoubleBackExit.shouldConsumeFirstPress(10_000L, 11_500L, 2000L));
        assertTrue(MapsDoubleBackExit.shouldConsumeFirstPress(10_000L, 12_500L, 2000L));
        assertTrue(MapsDoubleBackExit.shouldConsumeFirstPress(10_000L, 9_000L, 2000L)); // clock skew safety

        // Biometric / PIN App Lock timeout math
        assertTrue(MapsAppLock.shouldRequireUnlock(false, 0L, 1000L, 60));
        assertFalse(MapsAppLock.shouldRequireUnlock(true, 0L, 1000L, 60));
        assertTrue(MapsAppLock.shouldRequireUnlock(true, 1000L, 1500L, 0));
        assertFalse(MapsAppLock.shouldRequireUnlock(true, 1000L, 30_000L, 60));
        assertTrue(MapsAppLock.shouldRequireUnlock(true, 1000L, 61_000L, 60));
        assertEquals(0, MapsAppLock.clampTimeoutSec(-5));
        assertEquals(3600, MapsAppLock.clampTimeoutSec(99999));

        // Privacy shield, orientation & screen comfort clamps
        assertEquals(MapsPrivacyShield.MODE_OFF, MapsPrivacyShield.clampMode(-1));
        assertEquals(MapsPrivacyShield.MODE_OFF, MapsPrivacyShield.clampMode(9));
        assertEquals(MapsPrivacyShield.MODE_RECENTS_ONLY, MapsPrivacyShield.clampMode(1));
        assertEquals(MapsDisplayControl.ORIENT_AUTO, MapsDisplayControl.clampOrientationMode(99));
        assertEquals(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE,
                MapsDisplayControl.toActivityInfoOrientation(MapsDisplayControl.ORIENT_LANDSCAPE));
        assertEquals(0, MapsScreenComfort.clampBrightnessPct(0));
        assertEquals(10, MapsScreenComfort.clampBrightnessPct(3));
        assertEquals(100, MapsScreenComfort.clampBrightnessPct(150));
        assertEquals(75, MapsScreenComfort.clampNightDimmerPct(95));
        assertEquals(0, MapsScreenComfort.dimmerColorForPct(0));
        assertTrue((MapsScreenComfort.dimmerColorForPct(50) >>> 24) >= 127);
    }

    @Test
    public void wave3VirtualLocationCoordToolkitAndGpxRecorder() {
        // Coordinate parser & privacy jitter offset math
        double[] hanoi = MapsVirtualLocation.parseCoordinates("21.028511, 105.854165");
        assertNotNull(hanoi);
        assertEquals(21.028511, hanoi[0], 1e-6);
        assertEquals(105.854165, hanoi[1], 1e-6);
        assertNull(MapsVirtualLocation.parseCoordinates("95.0, 10.0"));
        assertNull(MapsVirtualLocation.parseCoordinates("NaN, 10.0"));
        assertNull(MapsVirtualLocation.parseCoordinates("not coords"));

        double[] shifted = MapsVirtualLocation.applyOffset(21.028511, 105.854165, 1000.0, 0.0);
        double dist = MapsGpxRecorder.haversineMeters(21.028511, 105.854165, shifted[0], shifted[1]);
        assertTrue("Expected ~1000m shift, got " + dist, dist > 950.0 && dist < 1050.0);

        // Open Location Code (Google Plus Code) & DMS formatting
        assertEquals("7PH72VH3+CM", MapsCoordToolkit.encodePlusCode(21.028511, 105.854165));
        assertEquals("849VCWC8+R9", MapsCoordToolkit.encodePlusCode(37.4220656, -122.0840897));
        String dms = MapsCoordToolkit.formatDms(21.028511, 105.854165);
        assertTrue(dms.contains("21\u00B001'") && dms.contains("N") && dms.contains("105\u00B051'") && dms.contains("E"));
        assertTrue(MapsCoordToolkit.buildGeoUri(21.028511, 105.854165).startsWith("geo:21.028511,105.854165"));

        // GPX 1.1 Recorder noise filter, Haversine distance & XML escaping
        MapsGpxRecorder.startForTest();
        assertTrue(MapsGpxRecorder.recordPoint(21.028500, 105.854100, 12.0, true, 5.0f, 1700000000000L));
        // Duplicate point <3m and <5s should be filtered out
        assertFalse(MapsGpxRecorder.recordPoint(21.028501, 105.854101, 12.0, true, 0.0f, 1700000001000L));
        // Next point ~111m north should be recorded
        assertTrue(MapsGpxRecorder.recordPoint(21.029500, 105.854100, 14.5, true, 12.0f, 1700000010000L));
        assertEquals(2, MapsGpxRecorder.pointCount());
        assertTrue(MapsGpxRecorder.totalDistanceMeters() > 100.0 && MapsGpxRecorder.totalDistanceMeters() < 120.0);
        assertEquals(12.0f, MapsGpxRecorder.maxSpeedMs(), 1e-4f);

        String gpx = MapsGpxRecorder.buildGpxXml("Trip <Hanoi> & Friends");
        assertTrue(gpx.contains("<gpx version=\"1.1\""));
        assertTrue(gpx.contains("<name>Trip &lt;Hanoi&gt; &amp; Friends</name>"));
        assertTrue(gpx.contains("lat=\"21.028500\" lon=\"105.854100\""));
        assertTrue(gpx.contains("<ele>12.0</ele>"));

        // Strict JSON allowlist clamps Wave 3 ints, validates region/source/tiles, and excludes security boundaries
        String backup = "{\"schema\":\"zaxor-maps-settings-v1\",\"zaxor\":{"
                + "\"font_scale_pct\":999,\"night_dimmer_pct\":99,\"brightness_boost_pct\":150,"
                + "\"master_pause\":true,\"app_lock_enabled\":true,\"app_lock_timeout_sec\":3600,"
                + "\"privacy_shield_mode\":0,\"virtual_loc_coords\":\"0,0\",\"always_scalebar\":true},"
                + "\"ungoogled\":{\"map_region\":\"INVALID\",\"location_source\":\"evil\","
                + "\"nav_tile_left\":-999,\"nav_tile_bottom\":999999,\"speeding_chime\":99}}";
        Map<String, Object> parsed = ZaxorMapsPrefs.validateImportForTest(backup);
        assertNotNull(parsed);
        assertEquals(160, parsed.get("zaxor.font_scale_pct"));
        assertEquals(75, parsed.get("zaxor.night_dimmer_pct"));
        assertEquals(100, parsed.get("zaxor.brightness_boost_pct"));
        assertEquals(Boolean.TRUE, parsed.get("zaxor.always_scalebar"));
        assertFalse(parsed.containsKey("zaxor.master_pause"));
        assertFalse(parsed.containsKey("zaxor.app_lock_enabled"));
        assertFalse(parsed.containsKey("zaxor.app_lock_timeout_sec"));
        assertFalse(parsed.containsKey("zaxor.privacy_shield_mode"));
        assertFalse(parsed.containsKey("zaxor.virtual_loc_coords"));
        assertFalse(parsed.containsKey("ungoogled.map_region"));
        assertFalse(parsed.containsKey("ungoogled.location_source"));
        assertFalse(parsed.containsKey("ungoogled.speeding_chime"));
        assertEquals(0, parsed.get("ungoogled.nav_tile_left"));
        assertEquals(4096, parsed.get("ungoogled.nav_tile_bottom"));

        // O(1) longitude normalization & Plus Code edge cases (no infinite loop on 1e18 / Infinity / nextDown(180))
        assertEquals(0.0, MapsVirtualLocation.normalizeLng(Double.POSITIVE_INFINITY), 1e-9);
        assertEquals(0.0, MapsVirtualLocation.normalizeLng(Double.NaN), 1e-9);
        double hugeNorm = MapsVirtualLocation.normalizeLng(1e18);
        assertTrue(hugeNorm >= -180.0 && hugeNorm <= 180.0);
        String edgePlus = MapsCoordToolkit.encodePlusCode(21.0, Math.nextDown(180.0));
        assertEquals(11, edgePlus.length());
        assertEquals('+', edgePlus.charAt(8));
        assertEquals("", MapsCoordToolkit.buildGeoUri(Double.NaN, 105.0));
        assertEquals("", MapsCoordToolkit.buildGeoUri(95.0, 105.0));
        assertEquals("", MapsCoordToolkit.formatDms(Double.POSITIVE_INFINITY, 10.0));

        // GPX XML 1.0 control-char stripping & NaN speed safety
        assertEquals("CleanName", MapsGpxRecorder.escapeXml("Clean\u0000\u0007\u001FName"));
        MapsGpxRecorder.startForTest();
        assertTrue(MapsGpxRecorder.recordPoint(21.0285, 105.8541, 10.0, true, Float.NaN, 1700000000000L));
        assertEquals(0f, MapsGpxRecorder.maxSpeedMs(), 1e-6f);
    }

    @Test
    public void wave4ExternalLinksParkingTripComputerAutoNightDimmerAndVietnamAlerts() {
        // 1. External map link offline URI translation & strict host/security validation
        assertEquals("geo:21.028511,105.854165?q=21.028511,105.854165(Hoan%20Kiem)",
                MapsExternalLinks.parseExternalUrlToGeoUri("https://maps.apple.com/?ll=21.028511,105.854165&q=Hoan%20Kiem"));
        assertEquals("geo:21.028511,105.854165?q=21.028511,105.854165",
                MapsExternalLinks.parseExternalUrlToGeoUri("https://www.openstreetmap.org/?mlat=21.028511&mlon=105.854165#map=16/21.0285/105.8542"));
        assertEquals("geo:35.676192,139.650311?q=35.676192,139.650311",
                MapsExternalLinks.parseExternalUrlToGeoUri("https://openstreetmap.org/#map=15/35.676192/139.650311"));
        assertEquals("geo:10.776889,106.700897?q=10.776889,106.700897",
                MapsExternalLinks.parseExternalUrlToGeoUri("https://waze.com/ul?ll=10.776889,106.700897&navigate=yes"));
        assertEquals("geo:51.507351,-0.127758?q=51.507351,-0.127758",
                MapsExternalLinks.parseExternalUrlToGeoUri("https://www.bing.com/maps?cp=51.507351~-0.127758&lvl=14"));
        assertEquals("geo:0,0?q=7PH72VH3%2BCM",
                MapsExternalLinks.parseExternalUrlToGeoUri("https://plus.codes/7PH72VH3+CM"));

        // Security rejections: untrusted host, userinfo/port spoof, bad scheme, out-of-range coords, control/BiDi chars
        assertNull(MapsExternalLinks.parseExternalUrlToGeoUri("https://evil.com/?ll=21.0,105.0"));
        assertNull(MapsExternalLinks.parseExternalUrlToGeoUri("https://maps.apple.com@evil.com/?ll=21.0,105.0"));
        assertNull(MapsExternalLinks.parseExternalUrlToGeoUri("https://maps.apple.com:80%40evil.com/?q=Phishing"));
        assertNull(MapsExternalLinks.parseExternalUrlToGeoUri("https://maps.apple.com:evil.com/?ll=21.0,105.0"));
        assertNull(MapsExternalLinks.parseExternalUrlToGeoUri("https://maps.apple.com:8443/?ll=21.0,105.0"));
        assertNull(MapsExternalLinks.parseExternalUrlToGeoUri("https://maps.apple.com\\@evil.com/?ll=21.0,105.0"));
        assertNull(MapsExternalLinks.parseExternalUrlToGeoUri("javascript:alert(1)"));
        assertNull(MapsExternalLinks.parseExternalUrlToGeoUri("https://maps.apple.com/?ll=95.0,105.0"));
        assertNull(MapsExternalLinks.parseExternalUrlToGeoUri("https://maps.apple.com/?ll=123.45,10.0"));
        assertNull(MapsExternalLinks.parseExternalUrlToGeoUri("https://maps.apple.com/?ll=-123.45,10.0"));
        assertNull(MapsExternalLinks.parseExternalUrlToGeoUri("https://openstreetmap.org/#map=17/10.0/1234.5"));
        assertNull(MapsExternalLinks.parseExternalUrlToGeoUri("https://www.bing.com/mapstore?cp=51.5,-0.1"));
        assertNull(MapsExternalLinks.parseExternalUrlToGeoUri("https://waze.com/ultra?ll=10.7,106.7"));
        assertNull(MapsExternalLinks.parseExternalUrlToGeoUri("https://maps.apple.com/?ll=21.0,105.0\r\nEvil"));
        assertNull(MapsExternalLinks.parseExternalUrlToGeoUri("\nhttps://maps.apple.com/?ll=21.0,105.0"));
        assertNull(MapsExternalLinks.parseExternalUrlToGeoUri("https://plus.codes/not-a-plus-code"));

        // Wave 4 audit regression tests: 15-decimal IEEE-754 coords, street addresses, Bing multi-leg rtp, legacy OSM, 8-char Plus Code, BiDi stripping
        assertEquals("geo:21.028511,105.854165?q=21.028511,105.854165",
                MapsExternalLinks.parseExternalUrlToGeoUri("https://maps.apple.com/?ll=21.02851123456789,105.85416512345678"));
        assertEquals("geo:0,0?q=12%2C%2034%20Nguyen%20Trai",
                MapsExternalLinks.parseExternalUrlToGeoUri("https://maps.apple.com/?q=12,%2034%20Nguyen%20Trai"));
        assertEquals("geo:10.776889,106.700897?q=10.776889,106.700897",
                MapsExternalLinks.parseExternalUrlToGeoUri("https://www.bing.com/maps?rtp=pos.21.0285_105.8541~pos.10.776889_106.700897"));
        assertEquals("geo:48.856600,2.352200?q=48.856600,2.352200",
                MapsExternalLinks.parseExternalUrlToGeoUri("https://www.openstreetmap.org/?lat=48.8566&lon=2.3522"));
        assertEquals("geo:0,0?q=849VCWC8%2B",
                MapsExternalLinks.parseExternalUrlToGeoUri("https://plus.codes/849VCWC8+"));
        assertEquals("geo:21.028511,105.854165?q=21.028511,105.854165(Safe)",
                MapsExternalLinks.parseExternalUrlToGeoUri("https://maps.apple.com/?ll=21.028511,105.854165&q=Sa(fe)"));

        // 2. Parking Spot Saver helpers (parens + BiDi stripping, overflow-safe countdown)
        assertTrue(MapsParkingSpot.isValidLatLng(21.0285, 105.8542));
        assertFalse(MapsParkingSpot.isValidLatLng(Double.NaN, 105.0));
        assertFalse(MapsParkingSpot.isValidLatLng(91.0, 105.0));
        assertEquals(0, MapsParkingSpot.clampTimerMinutes(-10));
        assertEquals(1440, MapsParkingSpot.clampTimerMinutes(9999));
        assertEquals("B2 Bay 14 North", MapsParkingSpot.sanitizeNote("  B2\u0000 Bay 14 (\u202ENorth)\n "));
        assertEquals("EXPIRED", MapsParkingSpot.formatCountdown(0L));
        assertEquals("EXPIRED", MapsParkingSpot.formatCountdown(-5000L));
        assertEquals("1m", MapsParkingSpot.formatCountdown(30_000L));
        assertEquals("45m", MapsParkingSpot.formatCountdown(45 * 60_000L));
        assertEquals("1h30m", MapsParkingSpot.formatCountdown(90 * 60_000L));
        assertEquals("2h", MapsParkingSpot.formatCountdown(120 * 60_000L));
        assertFalse(MapsParkingSpot.formatCountdown(Long.MAX_VALUE).startsWith("-"));

        // 3. Trip Computer distance, glitch rejection, NaN/Infinity safety, long-pause re-anchor & fuel/EV cost math
        MapsTripComputer.reset();
        MapsTripComputer.start();
        MapsTripComputer.recordSample(Double.NaN, 105.854100, 500L, Float.NaN);
        MapsTripComputer.recordSample(21.028500, 105.854100, 1000L, 10.0f);
        // <3m noise ignored
        MapsTripComputer.recordSample(21.028501, 105.854101, 2000L, 0.0f);
        // ~111m north in 10s (~40 km/h) accepted
        MapsTripComputer.recordSample(21.029500, 105.854100, 11_000L, 11.1f);
        // Impossible 500km teleport in 1s rejected (must NOT pollute maxSpeedKmh)
        MapsTripComputer.recordSample(25.000000, 105.854100, 12_000L, 80.0f);
        assertTrue(MapsTripComputer.maxSpeedKmh() < 50f);
        // Long pause >30s re-anchors cleanly without crediting phantom distance or inflating avgSpeed
        MapsTripComputer.recordSample(21.031500, 105.854100, 100_000L, 5.0f);
        assertTrue(MapsTripComputer.distanceKm() > 0.10 && MapsTripComputer.distanceKm() < 0.12);
        assertEquals(10_000L, MapsTripComputer.movingTimeMs());
        assertTrue(MapsTripComputer.avgSpeedKmh() > 35f && MapsTripComputer.avgSpeedKmh() < 45f);
        assertEquals(0.0, MapsTripComputer.estimateEnergyUnits(Double.NaN, 75), 1e-6);
        assertEquals(0.0, MapsTripComputer.estimateEnergyUnits(Double.POSITIVE_INFINITY, 75), 1e-6);
        assertEquals("$0.00", MapsTripComputer.formatCost(Double.NaN, "USD"));
        assertEquals("0\u20AB", MapsTripComputer.formatCost(-50.0, "VND"));
        assertEquals(7.5, MapsTripComputer.estimateEnergyUnits(100.0, 75), 1e-6);
        assertEquals(165_000.0, MapsTripComputer.estimateCost(100.0, 75, 22000), 1e-3);
        assertEquals("165.0k\u20AB", MapsTripComputer.formatCost(165_000.0, "VND"));
        assertEquals("$12.50", MapsTripComputer.formatCost(12.5, "USD"));
        assertEquals("\u20AC8.20", MapsTripComputer.formatCost(8.2, "EUR"));
        MapsTripComputer.stop();
        MapsTripComputer.reset();

        // 4. Scheduled Auto Night Dimmer midnight wrap-around, daytime disable, s < e & s == e
        assertTrue(MapsScreenComfort.isInNightSchedule(22, 19, 6));
        assertTrue(MapsScreenComfort.isInNightSchedule(3, 19, 6));
        assertFalse(MapsScreenComfort.isInNightSchedule(12, 19, 6));
        assertFalse(MapsScreenComfort.isInNightSchedule(6, 19, 6));
        assertTrue(MapsScreenComfort.isInNightSchedule(14, 13, 16));
        assertFalse(MapsScreenComfort.isInNightSchedule(17, 13, 16));
        assertTrue(MapsScreenComfort.isInNightSchedule(12, 20, 20));
        assertEquals(35, MapsScreenComfort.effectiveNightDimmerPct(0, true, 22, 19, 6));
        assertEquals(50, MapsScreenComfort.effectiveNightDimmerPct(50, true, 22, 19, 6));
        assertEquals(0, MapsScreenComfort.effectiveNightDimmerPct(50, true, 12, 19, 6));
        assertEquals(50, MapsScreenComfort.effectiveNightDimmerPct(50, false, 12, 19, 6));

        // 5. Display Density DPI clamping & pure-Java scaling math
        assertEquals(0, MapsMapUiTweaks.clampDensityScalePct(0));
        assertEquals(80, MapsMapUiTweaks.clampDensityScalePct(50));
        assertEquals(125, MapsMapUiTweaks.clampDensityScalePct(200));
        assertEquals(0, MapsMapUiTweaks.scaleDensityDpi(440, 100));
        assertEquals(352, MapsMapUiTweaks.scaleDensityDpi(440, 80));
        assertEquals(550, MapsMapUiTweaks.scaleDensityDpi(440, 125));
        assertEquals(120, MapsMapUiTweaks.scaleDensityDpi(100, 80));
        assertEquals(800, MapsMapUiTweaks.scaleDensityDpi(700, 125));

        // 6. Strict currency rejection + security-boundary denylist in ZaxorMapsPrefs
        assertTrue(ZaxorMapsPrefs.isSensitiveKey("app_lock_enabled"));
        assertTrue(ZaxorMapsPrefs.isSensitiveKey("master_pause"));
        assertTrue(ZaxorMapsPrefs.isSensitiveKey("privacy_shield_mode"));
        assertTrue(ZaxorMapsPrefs.isSensitiveKey("virtual_loc_coords"));
        Map<String, Object> badCur = ZaxorMapsPrefs.validateImportForTest("{\"schema\":\"zaxor-maps-settings-v1\",\"zaxor\":{\"trip_currency\":\"BTC\"}}");
        assertNotNull(badCur);
        assertFalse(badCur.containsKey("zaxor.trip_currency"));

        // 6. VietMap Live / WYN / Waze Mod / xADAS scoped provider allowlist
        assertTrue(MapsVietnamAlerts.isSupportedPackage("vn.vietmap.live"));
        assertEquals("vn.vietmap.live.sharealerts.BIND", MapsVietnamAlerts.bindActionFor("vn.vietmap.live"));
        assertEquals("com.wynauto.wyn.sharealerts.REQUEST_ACCESS", MapsVietnamAlerts.requestAccessActionFor("com.wynauto.wyn"));
        assertEquals("com.wazemod.api.action.BIND", MapsVietnamAlerts.bindActionFor("com.chisadin.wazemod"));
        assertEquals("com.kaibatech.drivedeck.xadas.action.BIND_LINK", MapsVietnamAlerts.bindActionFor("com.kaibatech.drivedeck.xadas"));
        assertFalse(MapsVietnamAlerts.isSupportedPackage("com.evil.spoof"));
        assertNull(MapsVietnamAlerts.bindActionFor("com.evil.spoof"));

        // 7. Wave 4 JSON backup allowlist: clamps new ints, rejects bad provider, strips parking_* PII
        String wave4Json = "{\"schema\":\"zaxor-maps-settings-v1\",\"zaxor\":{"
                + "\"density_scale_pct\":999,\"auto_night_start_hr\":99,\"auto_night_end_hr\":-5,"
                + "\"trip_consumption_x10\":999,\"trip_unit_price\":999999,\"trip_currency\":\"USD\","
                + "\"vietmap_provider\":\"com.evil.app\",\"hide_watermark\":true,"
                + "\"parking_lat\":\"21.0\",\"parking_note\":\"Secret Home\"}}";
        Map<String, Object> w4 = ZaxorMapsPrefs.validateImportForTest(wave4Json);
        assertNotNull(w4);
        assertEquals(125, w4.get("zaxor.density_scale_pct"));
        assertEquals(23, w4.get("zaxor.auto_night_start_hr"));
        assertEquals(0, w4.get("zaxor.auto_night_end_hr"));
        assertEquals(400, w4.get("zaxor.trip_consumption_x10"));
        assertEquals(200_000, w4.get("zaxor.trip_unit_price"));
        assertEquals("USD", w4.get("zaxor.trip_currency"));
        assertEquals(Boolean.TRUE, w4.get("zaxor.hide_watermark"));
        assertFalse(w4.containsKey("zaxor.vietmap_provider"));
        assertFalse(w4.containsKey("zaxor.parking_lat"));
        assertFalse(w4.containsKey("zaxor.parking_note"));
        assertTrue(ZaxorMapsPrefs.isSensitiveKey("parking_lat"));
    }

    @Test
    public void wave5SpeedAlertDrivingGuardThermalShieldSosAndQuickNotes() {
        // 1. Personal speed limit alert clamping, hysteresis & 15s cooldown
        MapsSpeedLimitAlert.resetState();
        assertEquals(0, MapsSpeedLimitAlert.clampLimitKmh(-5));
        assertEquals(30, MapsSpeedLimitAlert.clampLimitKmh(10));
        assertEquals(160, MapsSpeedLimitAlert.clampLimitKmh(300));
        assertFalse(MapsSpeedLimitAlert.evaluateSample(20f, 80, 10_000L)); // 72 km/h < 80
        assertTrue(MapsSpeedLimitAlert.evaluateSample(23f, 80, 20_000L));  // 82.8 km/h -> chime 1
        assertFalse(MapsSpeedLimitAlert.evaluateSample(23f, 80, 25_000L)); // inside 15s cooldown
        assertTrue(MapsSpeedLimitAlert.evaluateSample(23f, 80, 36_000L));  // after 15s -> chime 2
        assertFalse(MapsSpeedLimitAlert.evaluateSample(Float.NaN, 80, 40_000L));

        // 2. Driving fatigue & break guard accumulation, snooze & 10-min stationary auto-reset
        MapsDrivingGuard.resetSession();
        assertEquals(0, MapsDrivingGuard.clampBreakMinutes(0));
        assertEquals(30, MapsDrivingGuard.clampBreakMinutes(10));
        assertEquals(240, MapsDrivingGuard.clampBreakMinutes(999));
        long t = 1_000_000L;
        assertFalse(MapsDrivingGuard.recordMovement(15f, t, 45));
        for (int i = 1; i <= 44; i++) {
            t += 60_000L;
            assertFalse("Should not alert at " + i + "m", MapsDrivingGuard.recordMovement(15f, t, 45));
        }
        t += 60_000L;
        assertTrue("Must alert at 45m continuous driving", MapsDrivingGuard.recordMovement(15f, t, 45));
        assertEquals(45L, MapsDrivingGuard.continuousDrivingMinutes());
        MapsDrivingGuard.snooze(t);
        t += 60_000L;
        assertFalse("Snoozed for 15m", MapsDrivingGuard.recordMovement(15f, t, 45));
        // Stationary for 10+ minutes resets continuous driving session
        t += 60_000L;
        assertFalse(MapsDrivingGuard.recordMovement(0f, t, 45));
        t += 11L * 60_000L;
        assertFalse(MapsDrivingGuard.recordMovement(0f, t, 45));
        assertEquals(0L, MapsDrivingGuard.continuousDrivingMinutes());

        // 3. Battery thermal shield hysteresis & HUD badge
        assertEquals(38, MapsThermalShield.clampThresholdC(20));
        assertEquals(50, MapsThermalShield.clampThresholdC(75));
        assertFalse(MapsThermalShield.evaluateOverheat(410, 42, false));
        assertTrue(MapsThermalShield.evaluateOverheat(425, 42, false));
        assertTrue(MapsThermalShield.evaluateOverheat(410, 42, true));  // hysteresis keeps hot above 40.0C
        assertFalse(MapsThermalShield.evaluateOverheat(399, 42, true)); // cooled >= 2C below 42C
        String hotBadge = MapsThermalShield.formatHudBadge(435, 68, 42, true);
        assertTrue(hotBadge.startsWith("HOT 43.5"));
        assertTrue(hotBadge.contains("68%"));

        // 4. Emergency SOS Card offline payload & Virtual GPS warning
        String sosVi = MapsSosCard.formatSosPayload(21.028511, 105.854165, 14.0, 6.0f, 55, true, true);
        assertTrue(sosVi.contains("21.028511, 105.854165"));
        assertTrue(sosVi.contains("Plus Code:"));
        assertTrue(sosVi.contains("GPS Ảo đang bật"));
        assertTrue(sosVi.contains("55%"));
        String sosEn = MapsSosCard.formatSosPayload(21.028511, 105.854165, Double.NaN, -1f, -1, false, false);
        assertTrue(sosEn.contains("[EMERGENCY SOS LOCATION]"));
        assertFalse(sosEn.contains("Virtual GPS"));
        assertEquals("", MapsSosCard.formatSosPayload(999.0, 0.0, 0.0, 0f, 50, false, false));

        // 5. Offline Quick Waypoint Notes sanitization, JSON round-trip & PII backup denylist
        assertEquals("Gas Station A", MapsQuickNotes.sanitize("Gas (Station)\u202E\n A", 64));
        assertEquals("Fuel", MapsQuickNotes.normalizeTag("fuel"));
        assertEquals("Pin", MapsQuickNotes.normalizeTag("unknown"));
        java.util.List<MapsQuickNotes.Note> notes = java.util.Collections.singletonList(
                new MapsQuickNotes.Note(1L, "Fuel", "Petrolimex 01", "Open 24h", 21.0285, 105.8541));
        java.util.List<MapsQuickNotes.Note> parsed = MapsQuickNotes.parse(MapsQuickNotes.serialize(notes));
        assertEquals(1, parsed.size());
        assertEquals("Fuel", parsed.get(0).tag);
        assertEquals("Petrolimex 01", parsed.get(0).title);
        assertEquals(21.0285, parsed.get(0).lat, 1e-6);

        // 6. Wave 5 JSON backup allowlist clamps new settings & strictly excludes quick_notes_* PII
        assertTrue(ZaxorMapsPrefs.isSensitiveKey(MapsQuickNotes.KEY_QUICK_NOTES_JSON));
        String w5Json = "{\"schema\":\"zaxor-maps-settings-v1\",\"zaxor\":{"
                + "\"speed_alert_kmh\":999,\"speed_alert_sound\":false,"
                + "\"driving_break_min\":999,\"thermal_shield_enabled\":true,"
                + "\"thermal_threshold_c\":99,\"thermal_auto_dim\":true,"
                + "\"quick_notes_vault_json\":\"secret_home\"}}";
        Map<String, Object> w5 = ZaxorMapsPrefs.validateImportForTest(w5Json);
        assertNotNull(w5);
        assertEquals(160, w5.get("zaxor.speed_alert_kmh"));
        assertEquals(Boolean.FALSE, w5.get("zaxor.speed_alert_sound"));
        assertEquals(240, w5.get("zaxor.driving_break_min"));
        assertEquals(Boolean.TRUE, w5.get("zaxor.thermal_shield_enabled"));
        assertEquals(50, w5.get("zaxor.thermal_threshold_c"));
        assertEquals(Boolean.TRUE, w5.get("zaxor.thermal_auto_dim"));
        assertFalse(w5.containsKey("zaxor.quick_notes_vault_json"));

        // 7. Wave 5 Audit Regression Hardening
        // 7a. Unified brightness reconciler (Outdoor Boost + Thermal Shield cap = no clobber/flicker)
        assertEquals(-1f, MapsScreenComfort.computeEffectiveBrightness(0, false), 1e-4f);
        assertEquals(0.90f, MapsScreenComfort.computeEffectiveBrightness(90, false), 1e-4f);
        assertEquals(0.65f, MapsScreenComfort.computeEffectiveBrightness(90, true), 1e-4f);
        assertEquals(0.65f, MapsScreenComfort.computeEffectiveBrightness(0, true), 1e-4f);
        assertEquals(0.50f, MapsScreenComfort.computeEffectiveBrightness(50, true), 1e-4f);

        // 7b. MapsDrivingGuard >=10-minute pause/gap resets session even when next sample is moving
        MapsDrivingGuard.resetSession();
        long gt = 5_000_000L;
        MapsDrivingGuard.recordMovement(15f, gt, 45);
        for (int i = 1; i <= 40; i++) {
            gt += 60_000L;
            MapsDrivingGuard.recordMovement(15f, gt, 45);
        }
        assertEquals(40L, MapsDrivingGuard.continuousDrivingMinutes());
        gt += 15L * 60_000L; // 15-minute lunch/background gap before next moving fix
        assertFalse(MapsDrivingGuard.recordMovement(15f, gt, 45));
        assertEquals(0L, MapsDrivingGuard.continuousDrivingMinutes());

        // 7c. MapsSpeedLimitAlert glitch rejection (>85 m/s) & clock-skew safety
        MapsSpeedLimitAlert.resetState();
        assertFalse(MapsSpeedLimitAlert.evaluateSample(200f, 80, 10_000L)); // GPS glitch ignored
        assertFalse(MapsSpeedLimitAlert.evaluateSample(Float.MAX_VALUE, 80, 11_000L));
        assertTrue(MapsSpeedLimitAlert.evaluateSample(25f, 80, 50_000L));
        assertTrue(MapsSpeedLimitAlert.evaluateSample(25f, 80, 1_000L)); // clock skew resets cooldown

        // 7d. MapsThermalShield sub-zero winter temp, upper bound & hysteresis HOT badge consistency
        assertTrue(MapsThermalShield.isPlausibleTempTenths(0));
        assertTrue(MapsThermalShield.isPlausibleTempTenths(-50));
        assertFalse(MapsThermalShield.isPlausibleTempTenths(1500));
        assertFalse(MapsThermalShield.isPlausibleTempTenths(MapsThermalShield.TEMP_UNKNOWN));
        String winterBadge = MapsThermalShield.formatHudBadge(-50, 80, 42, false, false);
        assertEquals("-5.0\u00B0C 80%", winterBadge);
        String hystBadge = MapsThermalShield.formatHudBadge(410, 60, 42, false, true);
        assertTrue("HOT badge must stay during cool-down hysteresis", hystBadge.startsWith("HOT 41.0"));

        // 7e. MapsQuickNotes JSON size cap, FORMAT/Bidi/surrogate sanitization & post-sanitize empty rejection
        assertEquals("", MapsQuickNotes.sanitize("abc", -5));
        assertEquals("Clean", MapsQuickNotes.sanitize("  \u200B\uFEFF\u202EClean\u2028()", 64));
        // Surrogate pair split at maxLen=2 ("A" + high surrogate of U+1F600) must not emit dangling surrogate
        String emojiStr = "A\uD83D\uDE00B";
        String trunc = MapsQuickNotes.sanitize(emojiStr, 2);
        assertEquals("A", trunc);
        // Post-sanitize empty title rejected in parse()
        assertTrue(MapsQuickNotes.parse("[{\"id\":1,\"tag\":\"Pin\",\"title\":\"(\u202E)\",\"lat\":21.0,\"lng\":105.8}]").isEmpty());
        StringBuilder huge = new StringBuilder(MapsQuickNotes.MAX_VAULT_JSON_CHARS + 32);
        for (int i = 0; i < MapsQuickNotes.MAX_VAULT_JSON_CHARS + 16; i++) huge.append('a');
        assertTrue(MapsQuickNotes.parse(huge.toString()).isEmpty());

        // 7f. MapsAppLock fail-closed background timeout evaluation before onResume()
        ZaxorMapsPrefs.APP_LOCK_TIMEOUT_SEC = 60;
        MapsAppLock.setStateForTest(true, 10_000L, false);
        assertFalse(MapsAppLock.isLockedOrUnauthenticatedAt(true, 40_000L));  // 30s < 60s
        assertTrue(MapsAppLock.isLockedOrUnauthenticatedAt(true, 80_000L));   // 70s >= 60s -> fail closed!
        MapsAppLock.resetForTest();
    }
}
