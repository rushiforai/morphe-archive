// extensions/netflix/src/test/java/app/zaxor/extension/netflix/NetflixWaveXTest.java
// Java / Pure JVM JUnit 4 / Comprehensive unit tests for Netflix Wave X engines

package app.zaxor.extension.netflix;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public final class NetflixWaveXTest {

    @Test
    public void rejectOversizedSubtitleWithoutPartialImport() throws Exception {
        int limit = NetflixExternalSubtitles.MAX_INPUT_BYTES;
        assertNull(NetflixSubtitlePickerActivity.readSubtitle(new java.io.ByteArrayInputStream(new byte[limit + 1])));
        assertEquals(limit, NetflixSubtitlePickerActivity.readSubtitle(
                new java.io.ByteArrayInputStream(new byte[limit])).length());
        assertNull(NetflixSubtitlePickerActivity.readSubtitle(null));
    }

    @Before
    public void setUp() {
        NetflixSettings.clearTestState();
        NetflixExternalSubtitles.resetForTest();
        NetflixCinemaHud.resetForTest();
        NetflixPlayerToolbox.resetForTest();
        NetflixRuntime.cancelSleepTimer();
        NetflixSettings.markApplied(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE.id);
        NetflixSettings.markApplied(NetflixPatchFeature.REMOVE_BITRATE_CAP.id);
        NetflixSettings.markApplied(NetflixPatchFeature.DEFAULT_VIDEO_ZOOM.id);
        NetflixSettings.markApplied(NetflixPatchFeature.CINEMA_NIGHT_FILTER.id);
        NetflixSettings.markApplied(NetflixPatchFeature.HIDE_DEVICE_IDS.id);
        NetflixSettings.markApplied(NetflixPatchFeature.PLAYER_AB_LOOP.id);
    }

    @After
    public void tearDown() {
        NetflixRuntime.cancelSleepTimer();
        NetflixExternalSubtitles.resetForTest();
        NetflixCinemaHud.resetForTest();
        NetflixPlayerToolbox.resetForTest();
        NetflixSettings.clearTestState();
    }

    // ---- 1. External .srt / .vtt & Dual Subtitles ----

    @Test
    public void externalSubtitles_parsesSrtWithBomTagsAndOutOfOrderCues() {
        String srt = "\uFEFF2\r\n"
                + "00:00:05,500 --> 00:00:08,200\r\n"
                + "<i>{\\an8}Xin chào &amp; chúc xem phim vui!</i>\r\n\r\n"
                + "1\r\n"
                + "00:00:01,000 --> 00:00:03,500\r\n"
                + "Line one\r\n<b>Line two</b>\r\n";

        int count = NetflixExternalSubtitles.loadFromContent("movie_vi.srt", srt);
        assertEquals(2, count);
        assertTrue(NetflixExternalSubtitles.hasLoadedSubtitles());
        assertEquals("movie_vi.srt", NetflixExternalSubtitles.getLoadedLabel());

        assertEquals("Line one\nLine two", NetflixExternalSubtitles.findTextAt(2_000L));
        assertEquals("", NetflixExternalSubtitles.findTextAt(4_000L));
        assertEquals("Xin chào & chúc xem phim vui!", NetflixExternalSubtitles.findTextAt(6_000L));
    }

    @Test
    public void externalSubtitles_parsesWebVttWithHeaderNotesAndCueSettings() {
        String vtt = "WEBVTT\n\n"
                + "NOTE Generated for test\n\n"
                + "intro-1\n"
                + "00:10.250 --> 00:13.750 align:center line:85%\n"
                + "<c.yellow>First VTT line</c>\n\n"
                + "01:02:03.500 --> 01:02:06.000\n"
                + "Hour mark caption\n";

        List<NetflixExternalSubtitles.Cue> cues = NetflixExternalSubtitles.parse(vtt);
        assertEquals(2, cues.size());
        assertEquals(10_250L, cues.get(0).startMs);
        assertEquals(13_750L, cues.get(0).endMs);
        assertEquals("First VTT line", cues.get(0).text);
        assertEquals(3_723_500L, cues.get(1).startMs);
    }

    @Test
    public void externalSubtitles_syncOffsetAndPrevNextCueJump() {
        String srt = "1\n00:00:02,000 --> 00:00:04,000\nFirst\n\n"
                + "2\n00:00:10,000 --> 00:00:12,000\nSecond\n\n"
                + "3\n00:00:20,000 --> 00:00:22,000\nThird\n";
        NetflixExternalSubtitles.loadFromContent("test.srt", srt);

        // Shift forward +1000ms: at player pos 9000ms, adjusted pos is 10000ms -> "Second"
        NetflixExternalSubtitles.setSyncOffsetMs(1000);
        assertEquals("+1.0s", NetflixExternalSubtitles.formatOffsetLabel(NetflixExternalSubtitles.getSyncOffsetMs()));
        assertEquals("Second", NetflixExternalSubtitles.findTextAt(9_000L));

        // Reset offset to 0 and verify prev/next cue jump timestamps
        NetflixExternalSubtitles.setSyncOffsetMs(0);
        assertEquals(2_000L, NetflixExternalSubtitles.findPreviousCueSeekMs(10_500L));
        assertEquals(10_000L, NetflixExternalSubtitles.findPreviousCueSeekMs(11_000L));
        assertEquals(20_000L, NetflixExternalSubtitles.findNextCueSeekMs(10_500L));
        assertEquals(-1L, NetflixExternalSubtitles.findNextCueSeekMs(25_000L));

        // Offset clamping to [-30s, +30s]
        assertEquals(30_000, NetflixExternalSubtitles.setSyncOffsetMs(99_999));
        assertEquals(-30_000, NetflixExternalSubtitles.setSyncOffsetMs(-99_999));
    }

    @Test
    public void subtitlePicker_decodesUtf8AndUtf16Boms() {
        byte[] utf8Bom = new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF, 'H', 'i'};
        assertEquals("Hi", NetflixSubtitlePickerActivity.decodeSubtitleBytes(utf8Bom));

        byte[] utf16Le = "\uFEFFHi".getBytes(StandardCharsets.UTF_16LE);
        assertEquals("Hi", NetflixSubtitlePickerActivity.decodeSubtitleBytes(utf16Le));
    }

    // ---- 2. Live Cinema Stats HUD & Voluntary Manual Bitrate Ceiling ----

    @Test
    public void manualBitrateCeiling_respectsUnlimitedCeilingAndOffState() {
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.REMOVE_BITRATE_CAP, false);
        assertEquals(600, NetflixRuntime.filterCellularBitrateCap(600));

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.REMOVE_BITRATE_CAP, true);
        NetflixSettings.setManualBitrateCeilingKbps(0);
        assertEquals(20000, NetflixRuntime.filterCellularBitrateCap(600));
        assertEquals(35000, NetflixRuntime.filterCellularBitrateCap(35000));

        NetflixSettings.setManualBitrateCeilingKbps(3000);
        assertEquals(3000, NetflixRuntime.filterCellularBitrateCap(600));
        assertEquals("3.0 Mbps", NetflixCinemaHud.formatBitrateCeilingLabel(3000, true));
        assertEquals("Unlimited", NetflixCinemaHud.formatBitrateCeilingLabel(0, true));
        assertEquals("Stock", NetflixCinemaHud.formatBitrateCeilingLabel(0, false));
    }

    @Test
    public void cinemaHud_formatsReadableTelemetryLines() {
        String hud = NetflixCinemaHud.formatHudLines(
                "12:34", 1.25f, "1920x1080", "115%", "60Hz", "Cool",
                "WV L1 [AV1/HEVC HDR10]", "Wi-Fi", "Unlimited",
                "Bluetooth", 6, "night", "SRT(420 +0.5s)", 148L);
        assertTrue(hud.contains("12:34 @ 1.25x"));
        assertTrue(hud.contains("1920x1080 (115%)"));
        assertTrue(hud.contains("WV L1 [AV1/HEVC HDR10]"));
        assertTrue(hud.contains("SRT(420 +0.5s)"));
        assertEquals("Moderate", NetflixCinemaHud.formatThermalLabel(2));
        assertEquals("Fill", NetflixCinemaHud.formatZoomLabel(0));
        assertEquals("Fit 100%", NetflixCinemaHud.formatZoomLabel(100));
        assertEquals("115%", NetflixCinemaHud.formatZoomLabel(115));
    }

    // ---- 3. Granular Video Zoom, Dark-Scene Lift & Multi-Episode Sleep Timer ----

    @Test
    public void granularVideoZoom_scalesAndClampsCleanly() {
        assertEquals(1.0f, NetflixRuntime.computeVideoZoomScale(0), 0.0001f);
        assertEquals(1.0f, NetflixRuntime.computeVideoZoomScale(100), 0.0001f);
        assertEquals(1.15f, NetflixRuntime.computeVideoZoomScale(115), 0.0001f);
        assertEquals(1.35f, NetflixRuntime.computeVideoZoomScale(135), 0.0001f);
        assertEquals(1.35f, NetflixRuntime.computeVideoZoomScale(250), 0.0001f);
    }

    @Test
    public void darkSceneLift_computesSafeBrightnessFloor() {
        assertTrue(NetflixPlayerToolbox.computeDarkLiftBrightness(0) < 0f);
        assertEquals(0.70f, NetflixPlayerToolbox.computeDarkLiftBrightness(15), 0.001f);
        assertEquals(0.85f, NetflixPlayerToolbox.computeDarkLiftBrightness(30), 0.001f);
        assertEquals(1.00f, NetflixPlayerToolbox.computeDarkLiftBrightness(45), 0.001f);
        assertEquals(1.00f, NetflixPlayerToolbox.computeDarkLiftBrightness(90), 0.001f);
    }

    @Test
    public void multiEpisodeSleepTimer_countsDownAndStopsOnFinalEpisode() {
        NetflixRuntime.startSleepAfterEpisodes(3);
        assertTrue(NetflixRuntime.isSleepAtEndOfEpisode());
        assertEquals(3, NetflixRuntime.getSleepRemainingEpisodes());
        assertEquals("Hub · 3 Ep", NetflixPlayerToolbox.getAbLoopBadgeText());

        // End of ep 1 -> 2 remaining, continue playback
        assertFalse(NetflixRuntime.consumeEndOfEpisodeSleepTimer());
        assertEquals(2, NetflixRuntime.getSleepRemainingEpisodes());
        assertEquals("Hub · 2 Ep", NetflixPlayerToolbox.getAbLoopBadgeText());

        // End of ep 2 -> 1 remaining, continue playback
        assertFalse(NetflixRuntime.consumeEndOfEpisodeSleepTimer());
        assertEquals(1, NetflixRuntime.getSleepRemainingEpisodes());
        assertEquals("Hub · EndEp", NetflixPlayerToolbox.getAbLoopBadgeText());

        // End of ep 3 -> triggers sleep stop & clears
        assertTrue(NetflixRuntime.consumeEndOfEpisodeSleepTimer());
        assertFalse(NetflixRuntime.isSleepAtEndOfEpisode());
        assertEquals(0, NetflixRuntime.getSleepRemainingEpisodes());
    }

    // ---- 4. Expanded Hidden Genres + Vietnamese Alias Search + Media Lookup ----

    @Test
    public void genreCatalog_vietnameseAliasesMatchEnglishCatalogEntries() {
        List<NetflixGenreCatalog.GenreEntry> pool = Arrays.asList(
                new NetflixGenreCatalog.GenreEntry("11283", "Korean Horror", "Asian & Korean Cinema"),
                new NetflixGenreCatalog.GenreEntry("6721", "Anime Series", "Anime"),
                new NetflixGenreCatalog.GenreEntry("10105", "Docuseries", "TV Shows & Series"),
                new NetflixGenreCatalog.GenreEntry("8985", "Martial Arts Movies", "Action & Adventure")
        );

        List<NetflixGenreCatalog.GenreEntry> kh = NetflixGenreCatalog.filter(
                pool, NetflixGenreCatalog.GROUP_ALL, "Hàn Quốc kinh dị", Collections.<String>emptySet(), false);
        assertEquals(1, kh.size());
        assertEquals("11283", kh.get(0).id);

        List<NetflixGenreCatalog.GenreEntry> anim = NetflixGenreCatalog.filter(
                pool, NetflixGenreCatalog.GROUP_ALL, "hoạt hình", Collections.<String>emptySet(), false);
        assertEquals(1, anim.size());
        assertEquals("6721", anim.get(0).id);

        List<NetflixGenreCatalog.GenreEntry> doc = NetflixGenreCatalog.filter(
                pool, NetflixGenreCatalog.GROUP_ALL, "tài liệu", Collections.<String>emptySet(), false);
        assertEquals(1, doc.size());
        assertEquals("10105", doc.get(0).id);

        List<NetflixGenreCatalog.GenreEntry> ma = NetflixGenreCatalog.filter(
                pool, NetflixGenreCatalog.GROUP_ALL, "võ thuật", Collections.<String>emptySet(), false);
        assertEquals(1, ma.size());
        assertEquals("8985", ma.get(0).id);
    }

    @Test
    public void mediaLookup_buildsSanitizedUrlsForAllProviders() {
        assertEquals("", NetflixMediaLookup.buildLookupUrl(NetflixMediaLookup.PROVIDER_IMDB, "   "));
        assertEquals("https://www.imdb.com/find/?q=Dark+2017",
                NetflixMediaLookup.buildLookupUrl(NetflixMediaLookup.PROVIDER_IMDB, "Dark 2017\u202E"));
        assertEquals("https://www.themoviedb.org/search?query=Squid+Game",
                NetflixMediaLookup.buildLookupUrl(NetflixMediaLookup.PROVIDER_TMDB, "Squid Game"));
        assertEquals("https://www.rottentomatoes.com/search?search=Severance",
                NetflixMediaLookup.buildLookupUrl(NetflixMediaLookup.PROVIDER_RT, "Severance"));
        assertEquals("https://subdl.com/search?query=Dune+Part+Two",
                NetflixMediaLookup.buildLookupUrl(NetflixMediaLookup.PROVIDER_SUBDL, "Dune Part Two"));
        assertEquals("https://www.opensubtitles.com/en/search-all/q-Dune",
                NetflixMediaLookup.buildLookupUrl(NetflixMediaLookup.PROVIDER_OPENSUB, "Dune"));
    }

    // ---- 5. BLE Privacy Shield & Settings Typed Backup Round-Trip ----

    @Test
    public void blePrivacyShield_blocksWhenEnabledAndNullSafeWhenOff() {
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.HIDE_DEVICE_IDS, true);
        NetflixSettings.setBlockBluetoothScan(true);
        assertTrue(NetflixRuntime.getBluetoothBondedDevices(null).isEmpty());
        assertFalse(NetflixRuntime.startBluetoothDiscovery(null));
        assertFalse(NetflixRuntime.startBluetoothLeScan(null, null));
        assertFalse(NetflixRuntime.startBluetoothLeScanUuids(null, null, null));
        assertEquals(0, NetflixRuntime.startBleScannerPending(null, null, null, null));

        NetflixSettings.setBlockBluetoothScan(false);
        assertTrue(NetflixRuntime.getBluetoothBondedDevices(null).isEmpty());
        assertFalse(NetflixRuntime.startBluetoothDiscovery(null));
    }

    @Test
    public void waveXSettings_surviveTypedJsonBackupRoundTrip() {
        NetflixSettings.setShowCinemaStatsHud(true);
        NetflixSettings.setManualBitrateCeilingKbps(6000);
        NetflixSettings.setVideoZoomPercent(115);
        NetflixSettings.setDarkSceneLiftPercent(30);
        NetflixSettings.setExternalSubPosition(NetflixExternalSubtitles.POS_BOTTOM);
        NetflixSettings.setExternalSubFontSp(22);
        NetflixSettings.setBlockBluetoothScan(true);

        String exported = NetflixSettings.exportJson();
        NetflixSettings.resetAllToDefaults();
        assertFalse(NetflixSettings.isShowCinemaStatsHud());
        assertEquals(0, NetflixSettings.getManualBitrateCeilingKbps());

        int restored = NetflixSettings.importJson(exported);
        assertTrue("Expected >= 7 restored keys, got " + restored, restored >= 7);
        assertTrue(NetflixSettings.isShowCinemaStatsHud());
        assertEquals(6000, NetflixSettings.getManualBitrateCeilingKbps());
        assertEquals(115, NetflixSettings.getVideoZoomPercent());
        assertEquals(30, NetflixSettings.getDarkSceneLiftPercent());
        assertEquals(NetflixExternalSubtitles.POS_BOTTOM, NetflixSettings.getExternalSubPosition());
        assertEquals(22, NetflixSettings.getExternalSubFontSp());
        assertTrue(NetflixSettings.isBlockBluetoothScan());
    }
}
