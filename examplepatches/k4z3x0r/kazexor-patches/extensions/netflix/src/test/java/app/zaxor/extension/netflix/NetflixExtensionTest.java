// extensions/netflix/src/test/java/app/zaxor/extension/netflix/NetflixExtensionTest.java
package app.zaxor.extension.netflix;

import android.content.pm.ActivityInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import static org.junit.Assert.*;

public class NetflixExtensionTest {

    @Before
    public void setUp() {
        NetflixSettings.clearTestState();
    }

    @After
    public void tearDown() {
        NetflixSettings.clearTestState();
    }

    @Test
    public void floatingButtonsRequireOptIn() {
        assertFalse(NetflixSettings.isShowPlayerToolboxPill());
        assertFalse(NetflixSettings.showMyNetflixPill());
        NetflixSettings.putBoolean(NetflixSettings.MY_NETFLIX_PILL, true);
        assertFalse(NetflixSettings.showMyNetflixPill());
        NetflixSettings.markApplied(NetflixSettings.MY_NETFLIX_PILL);
        assertTrue(NetflixSettings.showMyNetflixPill());
        NetflixSettings.putBoolean(NetflixSettings.MY_NETFLIX_PILL, false);
        assertFalse(NetflixSettings.showMyNetflixPill());
    }

    @Test
    public void testMasterPauseOverridesRuntimeGates() {
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUTO_SKIP, true);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.SKIP_ADS, true);
        assertTrue(NetflixSettings.isActive(NetflixPatchFeature.AUTO_SKIP));
        assertTrue(NetflixSettings.isActive(NetflixPatchFeature.SKIP_ADS));

        NetflixSettings.setPaused(true);
        assertFalse(NetflixSettings.isActive(NetflixPatchFeature.AUTO_SKIP));
        assertFalse(NetflixSettings.isActive(NetflixPatchFeature.SKIP_ADS));

        NetflixSettings.setPaused(false);
        assertTrue(NetflixSettings.isActive(NetflixPatchFeature.AUTO_SKIP));
        assertTrue(NetflixSettings.isActive(NetflixPatchFeature.SKIP_ADS));
    }

    @Test
    public void testHoldSpeedAndSeekStepBounds() {
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_HOLD_SPEED, true);
        NetflixSettings.setHoldSpeedX10(25);
        assertEquals(2.5f, NetflixRuntime.getHoldPlaybackSpeed(1.5f), 0.001f);
        assertEquals(2.5f, NetflixRuntime.getMaxPlaybackSpeedCap(2.0f), 0.001f);

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_HOLD_SPEED, false);
        assertEquals(1.5f, NetflixRuntime.getHoldPlaybackSpeed(1.5f), 0.001f);
        assertEquals(2.0f, NetflixRuntime.getMaxPlaybackSpeedCap(2.0f), 0.001f);

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_SEEK_STEP, true);
        NetflixSettings.setSeekStepSeconds(20);
        assertEquals(20, NetflixRuntime.getSeekStepSeconds(10));

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_SEEK_STEP, false);
        assertEquals(10, NetflixRuntime.getSeekStepSeconds(10));
    }

    @Test
    public void testAdBreaksAndHomeGamesRowFiltering() {
        List<String> ads = Arrays.asList("ad1", "ad2");
        assertEquals(ads, NetflixRuntime.filterAdBreaks(ads));
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.SKIP_ADS, true);
        assertEquals(Collections.emptyList(), NetflixRuntime.filterAdBreaks(ads));

        List<Object> rows = Arrays.<Object>asList("Row(billboard)", "Row(gamesBillboard)", "Row(popularGames)", "Row(trendingNow)");
        assertEquals(4, NetflixRuntime.filterHomeRows(rows).size());
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.HIDE_GAMES_ROWS, true);
        List filtered = NetflixRuntime.filterHomeRows(rows);
        assertEquals(2, filtered.size());
        assertEquals("Row(billboard)", filtered.get(0));
        assertEquals("Row(trendingNow)", filtered.get(1));
    }

    @Test
    public void testAmoledColorRemappingAndJsonRoundTrip() {
        assertEquals(0xFF000000, NetflixRuntime.remapAmoledColor(0xFF141414));
        assertEquals(0xFF0E0E0E, NetflixRuntime.remapAmoledColor(0xFF222222));
        NetflixSettings.setAmoledElevated(false);
        assertEquals(0xFF000000, NetflixRuntime.remapAmoledColor(0xFF222222));

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUTO_SKIP, true);
        NetflixSettings.setHoldSpeedX10(30);
        NetflixSettings.setSeekStepSeconds(5);
        String json = NetflixSettings.exportJson();

        NetflixSettings.resetAllToDefaults();
        assertFalse(NetflixSettings.isActive(NetflixPatchFeature.AUTO_SKIP));

        int imported = NetflixSettings.importJson(json);
        assertTrue(imported >= 3);
        assertTrue(NetflixSettings.isActive(NetflixPatchFeature.AUTO_SKIP));
        assertEquals(30, NetflixSettings.getHoldSpeedX10());
        assertEquals(5, NetflixSettings.getSeekStepSeconds());
    }

    @Test
    public void testRotationLockMappingAndI18nFold() {
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE,
                NetflixRotationLock.userOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE));
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT,
                NetflixRotationLock.userOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT));
        assertEquals("tieng viet", NetflixI18n.fold("Tiếng Việt"));
    }

    @Test
    public void testWave2CodecsOfflineAndHomeDeclutter() {
        assertFalse(NetflixRuntime.shouldEnableAv1(false));
        assertFalse(NetflixRuntime.shouldEnableHdr10(false));
        assertFalse(NetflixRuntime.shouldEnableDolbyVision(false));
        assertFalse(NetflixRuntime.shouldEnableAv1Hdr10Plus(false));

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.UNLOCK_CODECS_HDR, true);
        assertTrue(NetflixRuntime.shouldEnableAv1(false));
        assertTrue(NetflixRuntime.shouldEnableHdr10(false));
        assertTrue(NetflixRuntime.shouldEnableDolbyVision(false));
        assertFalse(NetflixRuntime.shouldEnableAv1Hdr10Plus(false)); // default false
        NetflixSettings.setForceAv1Hdr10Plus(true);
        assertTrue(NetflixRuntime.shouldEnableAv1Hdr10Plus(false));

        assertFalse(NetflixRuntime.shouldEnableMultiChannelOffline(false));
        assertTrue(NetflixRuntime.shouldDisableOfflineFeature(true));
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.OFFLINE_DOWNLOAD_TWEAKS, true);
        assertTrue(NetflixRuntime.shouldEnableMultiChannelOffline(false));
        assertFalse(NetflixRuntime.shouldDisableOfflineFeature(true));

        List<Object> rows = Arrays.<Object>asList(
                "Row(continueWatching)",
                "Row(type=billboard)",
                "Row(comingSoon)",
                "Row(mostWatched)",
                "Row(verticalClipSingleModule)");
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.DECLUTTER_HOME_FEED, true);
        // Defaults: comingSoon=true, trendingClips=true, billboard=false, topTen=false
        List filtered = NetflixRuntime.filterHomeRows(rows);
        assertEquals(3, filtered.size());
        NetflixSettings.setHideBillboard(true);
        NetflixSettings.setHideTopTen(true);
        List filteredAll = NetflixRuntime.filterHomeRows(rows);
        assertEquals(1, filteredAll.size());
        assertEquals("Row(continueWatching)", filteredAll.get(0));
    }

    @Test
    public void testCatalogLanguageLocaleOverrideAndManifestMerge() throws Exception {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("x-netflix.context.locales", "vi");
        headers.put("x-netflix.request.client.languages", "vi");
        headers.put("languages", "vi");
        headers.put("x-netflix.client.current-profile-guid", "PROFILE_TU_123");

        // Disabled by default: only profile GUID is captured, headers untouched
        NetflixRuntime.overrideCatalogLocaleMap(headers);
        assertEquals("PROFILE_TU_123", NetflixRuntime.getActiveProfileGuid());
        assertEquals("vi", headers.get("x-netflix.context.locales"));
        assertEquals("vi", headers.get("x-netflix.request.client.languages"));
        assertEquals("vi", headers.get("languages"));

        // Enabled with default en-US
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.UNLOCK_CATALOG_LANGUAGES, true);
        NetflixRuntime.overrideCatalogLocaleMap(headers);
        assertEquals("en-US", headers.get("x-netflix.context.locales"));
        assertEquals("en-US", headers.get("x-netflix.request.client.languages"));
        assertEquals("en-US", headers.get("languages"));

        // Custom ja locale + manifest track merge
        NetflixSettings.setCatalogLocale("ja");
        JSONObject manifest = new JSONObject();
        manifest.put("languages", new JSONArray(Arrays.asList("vi")));
        NetflixRuntime.overrideManifestLanguages(manifest);
        JSONArray langs = manifest.getJSONArray("languages");
        assertEquals(2, langs.length());
        assertEquals("ja", langs.getString(0));
        assertEquals("vi", langs.getString(1));

        // Merge disabled: only target locale requested
        NetflixSettings.setCatalogMergeTracks(false);
        JSONObject manifestNoMerge = new JSONObject();
        manifestNoMerge.put("languages", new JSONArray(Arrays.asList("vi")));
        NetflixRuntime.overrideManifestLanguages(manifestNoMerge);
        JSONArray langsNoMerge = manifestNoMerge.getJSONArray("languages");
        assertEquals(1, langsNoMerge.length());
        assertEquals("ja", langsNoMerge.getString(0));
    }

    private enum FakeLoMoType {
        BILLBOARD("billboard"),
        TOP_TEN("mostWatched"),
        GAME_BILLBOARD("gamesBillboard"),
        COMING_SOON("comingSoon"),
        POPULAR_GAMES("popularGames"),
        STANDARD("");

        final String L;
        FakeLoMoType(String l) { this.L = l; }
    }

    private static final class FakeGraphQLLomoOnDepp {
        private final FakeLoMoType t;
        FakeGraphQLLomoOnDepp(FakeLoMoType t) { this.t = t; }
        public FakeLoMoType getType() { return t; }
        @Override public String toString() { return "GraphQLLomoOnDepp@" + Integer.toHexString(hashCode()); }
    }

    private static final class FakeRowWrapper {
        final FakeGraphQLLomoOnDepp d;
        FakeRowWrapper(FakeLoMoType t) { this.d = new FakeGraphQLLomoOnDepp(t); }
        @Override public String toString() { return "FetchRowResponse(row=" + d + ")"; }
    }

    @Test
    public void testLoMoReflectionUnwrapFiltersRealObfuscatedRows() {
        List<Object> rows = Arrays.<Object>asList(
                new FakeRowWrapper(FakeLoMoType.BILLBOARD),
                new FakeRowWrapper(FakeLoMoType.GAME_BILLBOARD),
                new FakeRowWrapper(FakeLoMoType.TOP_TEN),
                new FakeRowWrapper(FakeLoMoType.COMING_SOON),
                new FakeRowWrapper(FakeLoMoType.STANDARD)
        );
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.HIDE_GAMES_ROWS, true);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.DECLUTTER_HOME_FEED, true);
        NetflixSettings.setHideBillboard(true);
        NetflixSettings.setHideTopTen(true);
        NetflixSettings.setHideComingSoon(true);

        List filtered = NetflixRuntime.filterHomeRows(rows);
        assertEquals(1, filtered.size());
        assertEquals(FakeLoMoType.STANDARD, ((FakeRowWrapper) filtered.get(0)).d.getType());
        assertTrue(NetflixRuntime.shouldHideHomeRow(new FakeGraphQLLomoOnDepp(FakeLoMoType.BILLBOARD)));
        assertTrue(NetflixRuntime.shouldHideHomeRow(new FakeGraphQLLomoOnDepp(FakeLoMoType.POPULAR_GAMES)));
        assertTrue(NetflixRuntime.shouldHideHomeRow(new FakeGraphQLLomoOnDepp(FakeLoMoType.TOP_TEN)));
        assertFalse(NetflixRuntime.shouldHideHomeRow(new FakeGraphQLLomoOnDepp(FakeLoMoType.STANDARD)));
        assertFalse(NetflixRuntime.shouldShowBillboard(true));
        NetflixSettings.setHideBillboard(false);
        assertTrue(NetflixRuntime.shouldShowBillboard(true));
        assertFalse(NetflixRuntime.shouldHidePinotSection(null));
        assertFalse(NetflixRuntime.shouldHidePinotSection("PinotPageData(type=home)"));
        assertEquals(0xFF000000, NetflixRuntime.remapAmoledColor(0xFF1F1F1F));
    }

    public static final class FakeSubtitlePref {
        public final String json;
        public FakeSubtitlePref(String json) { this.json = json; }
    }

    private static final class FakeTextStyle {
        public Integer fontSize = 100;
    }

    private static final class FakePlaybackSession {
        private float speed = 1.0f;
        public float getSpeed() { return speed; }
        public void setSpeed(float s) { this.speed = s; }
    }

    private static final class FakeProfileItem {
        private final String repr;
        FakeProfileItem(String repr) { this.repr = repr; }
        @Override public String toString() { return repr; }
    }

    private static final class FakeProfileClickLambda {
        final FakeProfileItem model;
        final boolean editMode;
        FakeProfileClickLambda(FakeProfileItem m, boolean edit) { this.model = m; this.editMode = edit; }
        public Object invoke() { return null; }
    }

    private static final class FakeUmaAlert {
        private final boolean blocking;
        FakeUmaAlert(boolean blocking) { this.blocking = blocking; }
        @Override public String toString() { return "UmaAlert(blocking=" + blocking + ")"; }
    }

    @Test
    public void testWave3SubtitleSpeedAdvisoryUmaAndProfileLogic() {
        // 1. Custom subtitle styling override
        NetflixSettings.markApplied(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE.id);
        NetflixSettings.applyPatchDefault("nf_subtitle_pref_class=" + FakeSubtitlePref.class.getName());
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE, true);
        NetflixSettings.setSubtitleColor("yellow");
        NetflixSettings.setSubtitleSizePercent(150);
        NetflixSettings.setSubtitleBgOpacity("NONE");
        NetflixSettings.setSubtitleEdgeStyle("DROP_SHADOW");

        Object overridden = NetflixRuntime.overrideSubtitlePref(null);
        assertTrue(overridden instanceof FakeSubtitlePref);
        String json = ((FakeSubtitlePref) overridden).json;
        assertTrue(json.contains("\"charColor\":\"yellow\""));
        assertTrue(json.contains("\"backgroundOpacity\":\"NONE\""));
        assertTrue(json.contains("\"charEdgeAttrs\":\"DROP_SHADOW\""));
        FakeTextStyle ts = new FakeTextStyle();
        NetflixRuntime.overrideSubtitleTextStyle(ts);
        assertEquals(Integer.valueOf(150), ts.fontSize);

        // 2. Expanded & persistent playback speed
        NetflixSettings.markApplied(NetflixPatchFeature.PERSISTENT_PLAYBACK_SPEED.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.PERSISTENT_PLAYBACK_SPEED, true);
        NetflixSettings.setPersistentSpeedX100(200);
        NetflixSettings.setSpeedSliderMaxX10(30);
        assertEquals(3.0f, NetflixRuntime.getMaxPlaybackSpeedCap(2.0f), 0.01f);
        assertEquals(3.0f, NetflixRuntime.getSpeedSliderMax(1.5f), 0.01f);

        FakePlaybackSession session = new FakePlaybackSession();
        NetflixRuntime.applyPersistentSpeedIfNeeded(session, true, "setSpeed", "getSpeed");
        assertEquals(2.0f, session.getSpeed(), 0.01f);
        NetflixRuntime.onUserSelectedPlaybackSpeed(1.75f);
        assertEquals(175, NetflixSettings.getPersistentSpeedX100());

        // 3. Hide content advisory
        NetflixSettings.markApplied(NetflixPatchFeature.HIDE_CONTENT_ADVISORY.id);
        assertFalse(NetflixRuntime.shouldDisableContentAdvisory(false));
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.HIDE_CONTENT_ADVISORY, true);
        assertTrue(NetflixRuntime.shouldDisableContentAdvisory(false));

        // 4. Block UMA popups (soft vs blocking)
        NetflixSettings.markApplied(NetflixPatchFeature.BLOCK_UMA_POPUPS.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.BLOCK_UMA_POPUPS, true);
        assertFalse(NetflixRuntime.shouldAllowUmaAlert(true, new FakeUmaAlert(false)));
        assertTrue(NetflixRuntime.shouldAllowUmaAlert(true, new FakeUmaAlert(true)));
        NetflixSettings.setBlockHardUma(true);
        assertFalse(NetflixRuntime.shouldAllowUmaAlert(true, new FakeUmaAlert(true)));

        // 5. Auto-select profile remembers clicked profile and ignores edit mode
        NetflixSettings.markApplied(NetflixPatchFeature.AUTO_SELECT_PROFILE.id);
        NetflixRuntime.resetProfileAutoStateForTest();
        FakeProfileItem tu = new FakeProfileItem("ProfileGridItemUiModel(name=Tú, locked=false, isKids=false, restricted=false, nonSelectable=false, profileGuid=GUID_TU, isCurrentProfile=true)");
        NetflixRuntime.onProfileTileClicked(new FakeProfileClickLambda(tu, true));
        assertEquals("", NetflixSettings.getDefaultProfileGuid());
        NetflixRuntime.onProfileTileClicked(new FakeProfileClickLambda(tu, false));
        assertEquals("GUID_TU", NetflixSettings.getDefaultProfileGuid());
        assertEquals("Tú", NetflixSettings.getDefaultProfileName());
    }

    private static final class FakeAudioTrack {
        final String lang;
        final int trackType;
        final int rank;
        final int channels;
        FakeAudioTrack(String lang, int trackType, int rank, int channels) {
            this.lang = lang;
            this.trackType = trackType;
            this.rank = rank;
            this.channels = channels;
        }
        public boolean isCompatible(Object sub) {
            return true;
        }
    }

    private static final class FakeSubTrack {
        final String lang;
        final String type;
        FakeSubTrack(String lang, String type) {
            this.lang = lang;
            this.type = type;
        }
        public String getCode() { return lang; }
        public String getType() { return type; }
    }

    @Test
    public void testWave4SanitizerBoostButtonsBitrateLanguageAndPrivacyUpgrades() {
        // 1. Sanitize sharing links (strips tracking params & optional 2-letter locale prefix, keeps t/d/momentUuid)
        NetflixSettings.markApplied(NetflixPatchFeature.SANITIZE_SHARE_LINKS.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.SANITIZE_SHARE_LINKS, true);
        NetflixSettings.setStripShareLocale(true);
        String dirty = "https://www.netflix.com/vn/title/80057281?s=a&trkid=13747225&t=142&shareType=TITLE&shareUuid=abc&trg=more&unifiedEntityIdEncoded=xyz&vlang=vi";
        assertEquals("https://www.netflix.com/title/80057281?t=142", NetflixRuntime.sanitizeShareUrl(dirty));
        NetflixSettings.setStripShareLocale(false);
        assertEquals("https://www.netflix.com/vn/title/80057281?t=142", NetflixRuntime.sanitizeShareUrl(dirty));
        String plain = "https://www.netflix.com/us/title/70143836?s=a&trkid=1234&shareUuid=u1";
        NetflixSettings.setStripShareLocale(true);
        assertEquals("https://www.netflix.com/title/70143836", NetflixRuntime.sanitizeShareUrl(plain));

        // 2. Audio volume boost gain mB calculation & clamping
        NetflixSettings.markApplied(NetflixPatchFeature.AUDIO_VOLUME_BOOST.id);
        assertEquals(0, NetflixRuntime.getAudioBoostGainMb());
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUDIO_VOLUME_BOOST, true);
        NetflixSettings.setAudioBoostDb(9);
        assertEquals(900, NetflixRuntime.getAudioBoostGainMb());
        NetflixSettings.setAudioBoostDb(99);
        assertEquals(1500, NetflixRuntime.getAudioBoostGainMb());

        // 3. Hide player overlay buttons (bottom & top bar labels)
        NetflixSettings.markApplied(NetflixPatchFeature.HIDE_PLAYER_BUTTONS.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.HIDE_PLAYER_BUTTONS, true);
        assertTrue(NetflixRuntime.shouldHidePlayerButtonLabel("Moments", false));
        assertFalse(NetflixRuntime.shouldHidePlayerButtonLabel("Episodes", false));
        assertFalse(NetflixRuntime.shouldHidePlayerButtonLabel("CAST", true));
        NetflixSettings.setHideBtnCast(true);
        NetflixSettings.setHideBtnLock(true);
        NetflixSettings.setHideBtnReport(true);
        NetflixSettings.setHideBtnNext(true);
        assertTrue(NetflixRuntime.shouldHidePlayerButtonLabel("CAST", true));
        assertTrue(NetflixRuntime.shouldHidePlayerButtonLabel("Altcast", false));
        assertTrue(NetflixRuntime.shouldHidePlayerButtonLabel("LOCK", true));
        assertTrue(NetflixRuntime.shouldHidePlayerButtonLabel("REPORT_A_PROBLEM", true));
        assertTrue(NetflixRuntime.shouldHidePlayerButtonLabel("NextEpisode", false));

        // 4. Cellular bitrate cap removal
        NetflixSettings.markApplied(NetflixPatchFeature.REMOVE_BITRATE_CAP.id);
        assertEquals(600, NetflixRuntime.filterCellularBitrateCap(600));
        assertTrue(NetflixRuntime.shouldThrottleCellularBandwidth(true));
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.REMOVE_BITRATE_CAP, true);
        assertEquals(20000, NetflixRuntime.filterCellularBitrateCap(600));
        assertFalse(NetflixRuntime.shouldThrottleCellularBandwidth(true));

        // 5. Speed slider steps & Force SDR upgrades
        NetflixSettings.markApplied(NetflixPatchFeature.PERSISTENT_PLAYBACK_SPEED.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.PERSISTENT_PLAYBACK_SPEED, true);
        NetflixSettings.setSpeedSliderMaxX10(25);
        assertEquals(7, NetflixRuntime.getSpeedSliderSteps(3));
        NetflixSettings.setSpeedSliderMaxX10(30);
        assertEquals(9, NetflixRuntime.getSpeedSliderSteps(3));

        NetflixSettings.markApplied(NetflixPatchFeature.UNLOCK_CODECS_HDR.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.UNLOCK_CODECS_HDR, true);
        NetflixSettings.setForceHdr10(true);
        assertTrue(NetflixRuntime.shouldEnableHdr10(false));
        NetflixSettings.setForceSdr(true);
        assertFalse(NetflixRuntime.shouldEnableHdr10(true));
        assertFalse(NetflixRuntime.shouldEnableDolbyVision(true));
        assertFalse(NetflixRuntime.shouldEnableAv1Hdr10Plus(true));

        // 6. Upgraded HideDeviceIdentifiers (GAID, network fingerprint, carrier, Wi-Fi spoof)
        NetflixSettings.markApplied(NetflixPatchFeature.HIDE_DEVICE_IDS.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.HIDE_DEVICE_IDS, true);
        NetflixSettings.setZeroAdId(true);
        NetflixSettings.setMinimizeNetFp(true);
        NetflixSettings.setHideCarrier(true);
        NetflixSettings.setSpoofWifi(true);
        assertEquals("00000000-0000-0000-0000-000000000000", NetflixRuntime.filterAdvertisingId("1234-abcd"));
        assertTrue(NetflixRuntime.shouldLimitAdTracking(false));
        assertNull(NetflixRuntime.filterLocalIp("192.168.1.42"));
        assertEquals(-1, NetflixRuntime.filterWifiNetworkId(12));
        assertEquals("", NetflixRuntime.filterCarrierString("Viettel"));
        assertEquals(-1, NetflixRuntime.filterSimCarrierId(45204));
        assertFalse(NetflixRuntime.shouldReportMobileNetwork(true));
        assertTrue(NetflixRuntime.shouldReportWifiOrWired(false));

        // 7. Preferred audio & subtitle language selection
        NetflixSettings.markApplied(NetflixPatchFeature.PREFERRED_LANGUAGE.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.PREFERRED_LANGUAGE, true);
        NetflixRuntime.configureLanguageManager("", "lang", "trackType", "rank", "channels", "isCompatible", "getCode", "getType");
        FakeAudioTrack enTrack = new FakeAudioTrack("en-US", 0, 1, 6);
        FakeAudioTrack jaOrig = new FakeAudioTrack("ja", 0, 0, 2);
        FakeAudioTrack jaDesc = new FakeAudioTrack("ja", 2, 0, 2);
        List<FakeAudioTrack> audios = Arrays.asList(enTrack, jaDesc, jaOrig);
        NetflixSettings.setPrefAudioLang("original");
        assertEquals(jaOrig, NetflixRuntime.selectPreferredAudio(null, enTrack, audios));
        NetflixSettings.setPrefAudioLang("en");
        assertEquals(enTrack, NetflixRuntime.selectPreferredAudio(null, jaOrig, audios));

        FakeSubTrack subNone = new FakeSubTrack("none", "NONE");
        FakeSubTrack subEnCc = new FakeSubTrack("en", "CLOSED_CAPTION_SUBTITLE");
        FakeSubTrack subVi = new FakeSubTrack("vi", "PRIMARY_SUBTITLE");
        List<FakeSubTrack> subs = Arrays.asList(subNone, subEnCc, subVi);
        NetflixSettings.setPrefSubLang("vi");
        assertEquals(subVi, NetflixRuntime.selectPreferredSubtitle(subEnCc, subs, jaOrig));
        NetflixSettings.setPrefSubLang("off");
        assertEquals(subNone, NetflixRuntime.selectPreferredSubtitle(subVi, subs, jaOrig));

        // 8. Disable haptic feedback
        NetflixSettings.markApplied(NetflixPatchFeature.DISABLE_HAPTIC_FEEDBACK.id);
        assertFalse(NetflixRuntime.shouldDisableHaptics());
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.DISABLE_HAPTIC_FEEDBACK, true);
        assertTrue(NetflixRuntime.shouldDisableHaptics());
    }

    private static final class FakePlayerFragment {
        long lastSeekTarget = -1L;
        public void seekToTs(long ms) {
            this.lastSeekTarget = ms;
        }
    }

    @Test
    public void testWave5UltimateSuiteLogic() {
        // 1. Skip startup splash & Tudum sound
        NetflixSettings.markApplied(NetflixPatchFeature.SKIP_STARTUP_SPLASH.id);
        assertFalse(NetflixRuntime.shouldSkipStartupSplash());
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.SKIP_STARTUP_SPLASH, true);
        assertTrue(NetflixRuntime.shouldSkipStartupSplash());

        // 2. Custom player controls auto-hide timeout
        NetflixSettings.markApplied(NetflixPatchFeature.CUSTOM_CONTROLS_TIMEOUT.id);
        assertEquals(3000, NetflixRuntime.overridePlayerControlsTimeoutMs(3000));
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_CONTROLS_TIMEOUT, true);
        NetflixSettings.setControlsTimeoutMs(1500);
        assertEquals(1500, NetflixRuntime.overridePlayerControlsTimeoutMs(3000));
        NetflixSettings.setControlsTimeoutMs(0);
        assertEquals(Integer.MAX_VALUE, NetflixRuntime.overridePlayerControlsTimeoutMs(3000));

        // 3. Custom player orientation mapping
        assertEquals(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
                NetflixRotationLock.resolveCustomOrientationCode(NetflixRotationLock.ORIENT_PORTRAIT));
        assertEquals(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE,
                NetflixRotationLock.resolveCustomOrientationCode(NetflixRotationLock.ORIENT_REVERSE_LANDSCAPE));
        assertEquals(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR,
                NetflixRotationLock.resolveCustomOrientationCode(NetflixRotationLock.ORIENT_AUTO_SENSOR));

        // 4. Cinema Audio DSP presets (Night DRC / Dialogue / Cinema Bass)
        NetflixSettings.markApplied(NetflixPatchFeature.AUDIO_VOLUME_BOOST.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUDIO_VOLUME_BOOST, true);
        NetflixSettings.setAudioDspPreset(NetflixAudioDsp.PRESET_NIGHT_DRC);
        assertEquals(NetflixAudioDsp.PRESET_NIGHT_DRC, NetflixAudioDsp.getEffectiveDspPreset());
        NetflixSettings.setAudioDspPreset("invalid");
        assertEquals(NetflixAudioDsp.PRESET_OFF, NetflixAudioDsp.getEffectiveDspPreset());

        // 5. Subtitle v2 bottom margin & font family
        NetflixSettings.markApplied(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE, true);
        NetflixSettings.setSubtitleBottomMarginPct(14);
        assertEquals(0.14f, NetflixRuntime.overrideSubtitleBottomPadding(0.08f), 0.001f);
        NetflixSettings.setSubtitleFontFamily("serif");
        assertEquals(android.graphics.Typeface.SERIF, NetflixRuntime.overrideSubtitleTypeface(android.graphics.Typeface.DEFAULT));

        // 6. Cinema Night Filter overlay color computation
        NetflixSettings.markApplied(NetflixPatchFeature.CINEMA_NIGHT_FILTER.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CINEMA_NIGHT_FILTER, true);
        NetflixSettings.setNightDimPercent(40);
        NetflixSettings.setNightTintMode(NetflixPlayerToolbox.TINT_WARM);
        assertTrue(NetflixPlayerToolbox.computeNightOverlayColor() != 0);

        // 7. Precision A-B Loop & local watch-time tracking
        NetflixPlayerToolbox.resetForTest();
        NetflixSettings.markApplied(NetflixPatchFeature.PLAYER_AB_LOOP.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.PLAYER_AB_LOOP, true);
        FakePlayerFragment fakeFrag = new FakePlayerFragment();
        NetflixRuntime.configurePlayerSeekMethod("seekToTs");
        NetflixRuntime.registerActivePlayerFragment(fakeFrag);
        NetflixRuntime.onPlaybackPositionMs(10000L);
        NetflixPlayerToolbox.setLoopPointA();
        NetflixRuntime.onPlaybackPositionMs(15000L);
        NetflixPlayerToolbox.setLoopPointB();
        assertTrue(NetflixPlayerToolbox.isAbLoopActive());
        assertEquals(10000L, fakeFrag.lastSeekTarget);
        assertEquals("A-B 00:10↔00:15", NetflixPlayerToolbox.getAbLoopBadgeText());
        NetflixPlayerToolbox.clearAbLoop();
        assertFalse(NetflixPlayerToolbox.isAbLoopActive());

        // 8. Mute feed trailers, Disable Smart Downloads, Hide Rating Prompt, Promo Notifications & Privacy v3
        NetflixSettings.markApplied(NetflixPatchFeature.MUTE_FEED_TRAILERS.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.MUTE_FEED_TRAILERS, true);
        assertTrue(NetflixRuntime.shouldMuteFeedTrailers(false));

        NetflixSettings.markApplied(NetflixPatchFeature.DISABLE_SMART_DOWNLOADS.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.DISABLE_SMART_DOWNLOADS, true);
        assertFalse(NetflixRuntime.shouldDisableSmartDownloads(true));

        NetflixSettings.markApplied(NetflixPatchFeature.HIDE_RATING_PROMPT.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.HIDE_RATING_PROMPT, true);
        assertFalse(NetflixRuntime.shouldAllowRatingPrompt(true));

        NetflixSettings.markApplied(NetflixPatchFeature.BLOCK_PROMO_NOTIFICATIONS.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.BLOCK_PROMO_NOTIFICATIONS, true);
        assertFalse(NetflixRuntime.shouldSuppressNotificationPermissionNag(true));

        NetflixSettings.markApplied(NetflixPatchFeature.HIDE_DEVICE_IDS.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.HIDE_DEVICE_IDS, true);
        NetflixSettings.setHideCarrier(true);
        NetflixSettings.setCustomCarrierName("KazeNet");
        assertEquals("KazeNet", NetflixRuntime.filterCarrierString("Viettel"));
        assertTrue(NetflixRuntime.isVpnInterfaceName("tun0"));
        assertTrue(NetflixRuntime.isVpnInterfaceName("wg0"));
        assertFalse(NetflixRuntime.isVpnInterfaceName("wlan0"));

        // 9. Per-app SOCKS5 / HTTP Proxy URI parsing
        NetflixSettings.markApplied(NetflixPatchFeature.NETWORK_PROXY.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.NETWORK_PROXY, true);
        assertTrue(NetflixProxyRouter.parseAndSaveProxyUri("socks5://alice:secret@127.0.0.1:9050"));
        assertEquals("socks", NetflixSettings.getProxyType());
        assertEquals("127.0.0.1", NetflixSettings.getProxyHost());
        assertEquals(9050, NetflixSettings.getProxyPort());
        assertEquals("alice", NetflixSettings.getProxyUser());
        assertEquals("secret", NetflixSettings.getProxyPass());
        assertTrue(NetflixProxyRouter.isInstalled());
        String exported = NetflixSettings.exportJson();
        assertFalse("Proxy credentials must never leak into JSON backup", exported.contains("alice"));
        assertFalse("Proxy password must never leak into JSON backup", exported.contains("secret"));
        assertTrue(NetflixProxyRouter.parseAndSaveProxyUri("http://[::1]:8080"));
        assertEquals("http", NetflixSettings.getProxyType());
        assertEquals("::1", NetflixSettings.getProxyHost());
        assertEquals(8080, NetflixSettings.getProxyPort());
        NetflixProxyRouter.parseAndSaveProxyUri("");
        assertFalse(NetflixProxyRouter.isInstalled());

        // 10. Local watch statistics counters
        NetflixSettings.resetWatchStats();
        NetflixSettings.addWatchSeconds(180);
        NetflixSettings.incrementAutoSkips();
        NetflixSettings.incrementAdsSkipped();
        assertEquals(180, NetflixSettings.getWatchSecondsToday());
        assertEquals(180, NetflixSettings.getWatchSecondsTotal());
        assertEquals(1, NetflixSettings.getAutoSkipsCount());
        assertEquals(1, NetflixSettings.getAdsSkippedCount());

        // 11. Wave 6 Universal Fixes & New Features: Telemetry root shield, PiP ad-tier lift,
        //     Games tab, Secure Setting selective android_id filter, Favorites, Watch Guard & App Lock
        NetflixSettings.markApplied(NetflixPatchFeature.BLOCK_TELEMETRY.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.BLOCK_TELEMETRY, true);
        assertFalse(NetflixRuntime.shouldReportRooted(true));
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.BLOCK_TELEMETRY, false);
        assertTrue(NetflixRuntime.shouldReportRooted(true));

        NetflixSettings.markApplied(NetflixPatchFeature.ENABLE_PIP.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.ENABLE_PIP, true);
        assertFalse(NetflixRuntime.filterPipAdSupported(true));

        NetflixSettings.markApplied(NetflixPatchFeature.REMOVE_NAV_TABS.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.REMOVE_NAV_TABS, true);
        NetflixSettings.setHideTabGames(true);
        assertFalse(NetflixRuntime.isNavTabVisible("games", true));
        NetflixSettings.setHideTabGames(false);
        assertTrue(NetflixRuntime.isNavTabVisible("games", true));

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.HIDE_DEVICE_IDS, true);
        NetflixSettings.setSpoofAndroidId(true);
        assertEquals("0000000000000000", NetflixRuntime.filterSecureSetting(null, "android_id"));
        assertNull(NetflixRuntime.filterSecureSetting(null, "default_input_method"));

        assertTrue(NetflixSettings.toggleFavoriteGenre("7424"));
        assertTrue(NetflixSettings.getFavoriteGenres().contains("7424"));
        assertFalse(NetflixSettings.toggleFavoriteGenre("7424"));
        assertFalse(NetflixSettings.getFavoriteGenres().contains("7424"));

        NetflixSettings.setWatchGuardMinutes(45);
        assertEquals(45, NetflixSettings.getWatchGuardMinutes());
        NetflixSettings.setAppLockTimeoutSec(300);
        assertEquals(300, NetflixSettings.getAppLockTimeoutSec());
    }

    @Test
    public void testWaveE5SecurityBackupExcludesAppLockAndEnforcesSizeCap() {
        NetflixSettings.clearTestState();
        NetflixSettings.markApplied(NetflixPatchFeature.APP_LOCK.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.APP_LOCK, true);
        NetflixSettings.setAppLockTimeoutSec(30);
        NetflixSettings.setPaused(false);

        assertFalse(NetflixSettings.isExportableKey(NetflixPatchFeature.APP_LOCK.prefKey));
        assertFalse(NetflixSettings.isExportableKey(NetflixSettings.KEY_APP_LOCK_TIMEOUT_SEC));
        assertFalse(NetflixSettings.isExportableKey(NetflixSettings.KEY_PAUSED));
        assertTrue(NetflixSettings.isExportableKey(NetflixSettings.KEY_SKIP_INTROS));

        String exported = NetflixSettings.exportJson();
        assertFalse(exported.contains(NetflixPatchFeature.APP_LOCK.prefKey));
        assertFalse(exported.contains(NetflixSettings.KEY_APP_LOCK_TIMEOUT_SEC));
        assertFalse(exported.contains(NetflixSettings.KEY_PAUSED));

        String poison = "{\"settings\":{\"" + NetflixPatchFeature.APP_LOCK.prefKey + "\":false,\""
                + NetflixSettings.KEY_APP_LOCK_TIMEOUT_SEC + "\":3600,\""
                + NetflixSettings.KEY_PAUSED + "\":true,\"nf_skip_intros\":false}}";
        int applied = NetflixSettings.importJson(poison);
        assertEquals(1, applied);
        assertTrue("App Lock must NOT be disabled via backup JSON", NetflixSettings.isAppLockEnabledIgnorePause());
        assertEquals(30, NetflixSettings.getAppLockTimeoutSec());
        assertFalse(NetflixSettings.isPaused());

        StringBuilder huge = new StringBuilder(70_000);
        huge.append("{\"settings\":{\"nf_catalog_locale\":\"");
        for (int i = 0; i < 66_000; i++) huge.append('a');
        huge.append("\"}}");
        assertEquals(-1, NetflixSettings.importJson(huge.toString()));

        // Wave G: subtitle string keys must export & re-import with exact 's' type; mismatched JSON types rejected; reset preserves App Lock
        assertEquals('s', NetflixSettings.expectedExportType(NetflixSettings.KEY_SUB_COLOR));
        assertEquals('s', NetflixSettings.expectedExportType(NetflixSettings.KEY_SUB_BG_OPACITY));
        assertEquals('s', NetflixSettings.expectedExportType(NetflixSettings.KEY_SUB_EDGE));
        NetflixSettings.setSubtitleColor("yellow");
        NetflixSettings.setSubtitleBgOpacity("SEMI_TRANSPARENT");
        NetflixSettings.setSubtitleEdgeStyle("RAISED");
        String subExport = NetflixSettings.exportJson();
        NetflixSettings.resetAllToDefaults();
        assertTrue("resetAllToDefaults must preserve App Lock", NetflixSettings.isAppLockEnabledIgnorePause());
        assertEquals(30, NetflixSettings.getAppLockTimeoutSec());
        assertEquals("white", NetflixSettings.getSubtitleColor());
        assertTrue(NetflixSettings.importJson(subExport) >= 3);
        assertEquals("yellow", NetflixSettings.getSubtitleColor());
        assertEquals("SEMI_TRANSPARENT", NetflixSettings.getSubtitleBgOpacity());
        assertEquals("RAISED", NetflixSettings.getSubtitleEdgeStyle());

        String badTypes = "{\"settings\":{\"nf_skip_intros\":999,\"nf_hold_speed_x10\":\"fast\",\"nf_catalog_locale\":true,\"nf_sub_color\":123,\"nf_sub_bg_opacity\":456,\"nf_sub_edge\":789}}";
        assertEquals(0, NetflixSettings.importJson(badTypes));
    }

    @Test
    public void testWaveBFeaturesDoubleBackEarHealthDeviceProfilesNoisyAndVolumeSeek() {
        NetflixSettings.clearTestState();
        NetflixDoubleBackExit.resetForTest();
        NetflixEarHealthGuard.resetForTest();
        NetflixDeviceAudioProfile.resetForTest();
        NetflixNoisyGuard.resetForTest();
        NetflixVolumeKeySeek.resetForTest();

        // 1. Double-Back Exit time-window state machine (first press absorbed, second within 2s allowed, >2s absorbed again)
        assertTrue(NetflixDoubleBackExit.shouldAbsorbAt(10_000L));
        assertFalse(NetflixDoubleBackExit.shouldAbsorbAt(11_500L));
        assertTrue(NetflixDoubleBackExit.shouldAbsorbAt(15_000L));
        assertTrue(NetflixDoubleBackExit.shouldAbsorbAt(18_000L));

        // 2. Ear Health Guard exposure accumulation, 10m cooldown, 5m pause reset & 5m quiet/speaker reset
        assertFalse(NetflixEarHealthGuard.evaluateTick(1_000L, 600, false, 95, 15)); // speaker ignored
        assertEquals(0, NetflixEarHealthGuard.getHighVolumeSeconds());
        assertFalse(NetflixEarHealthGuard.evaluateTick(2_000L, 600, true, 70, 15));  // <80% ignored
        assertEquals(0, NetflixEarHealthGuard.getHighVolumeSeconds());
        assertFalse(NetflixEarHealthGuard.evaluateTick(3_000L, 600, true, 85, 15));  // 10m / 15m
        assertTrue(NetflixEarHealthGuard.evaluateTick(4_000L, 300, true, 90, 15));   // 15m -> alert #1!
        assertEquals(1, NetflixEarHealthGuard.getSessionAlerts());
        assertFalse(NetflixEarHealthGuard.evaluateTick(5_000L, 60, true, 90, 15));   // within 10m cooldown
        // Continuous playback heartbeats keep session alive across the 10m cooldown window
        assertFalse(NetflixEarHealthGuard.evaluateTick(245_000L, 60, true, 90, 15));
        assertFalse(NetflixEarHealthGuard.evaluateTick(485_000L, 60, true, 90, 15));
        assertTrue(NetflixEarHealthGuard.evaluateTick(4_000L + NetflixEarHealthGuard.ALERT_COOLDOWN_MS, 5, true, 90, 15));
        assertEquals(2, NetflixEarHealthGuard.getSessionAlerts());
        // 5-minute in-player tick gap (without Activity.onPause) resets accumulated exposure
        long inPlayerGap = 4_000L + NetflixEarHealthGuard.ALERT_COOLDOWN_MS + NetflixEarHealthGuard.PAUSE_RESET_MS;
        assertFalse(NetflixEarHealthGuard.evaluateTick(inPlayerGap, 15, true, 90, 15));
        assertEquals(15, NetflixEarHealthGuard.getHighVolumeSeconds());
        // Explicit 5-minute Activity pause also resets accumulated exposure
        long pauseStart = inPlayerGap + 1_000L;
        NetflixEarHealthGuard.onPlaybackPausedAt(pauseStart);
        assertFalse(NetflixEarHealthGuard.evaluateTick(pauseStart + NetflixEarHealthGuard.PAUSE_RESET_MS, 10, true, 90, 15));
        assertEquals(10, NetflixEarHealthGuard.getHighVolumeSeconds());
        // 5-minute quiet (<75%) resets accumulated exposure (continuous ticks every 2m)
        long quietStart = pauseStart + NetflixEarHealthGuard.PAUSE_RESET_MS + 1_000L;
        assertFalse(NetflixEarHealthGuard.evaluateTick(quietStart, 10, true, 65, 15));
        assertFalse(NetflixEarHealthGuard.evaluateTick(quietStart + 120_000L, 10, true, 65, 15));
        assertFalse(NetflixEarHealthGuard.evaluateTick(quietStart + 240_000L, 10, true, 65, 15));
        assertFalse(NetflixEarHealthGuard.evaluateTick(quietStart + NetflixEarHealthGuard.PAUSE_RESET_MS, 10, true, 65, 15));
        assertEquals(0, NetflixEarHealthGuard.getHighVolumeSeconds());

        // 3. Per-Device Audio Profiles route classification & NON-DESTRUCTIVE DSP wiring
        assertEquals(NetflixDeviceAudioProfile.ROUTE_BLUETOOTH,
                NetflixDeviceAudioProfile.classifyDeviceTypes(new int[]{android.media.AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, android.media.AudioDeviceInfo.TYPE_BLUETOOTH_A2DP}));
        assertEquals(NetflixDeviceAudioProfile.ROUTE_WIRED,
                NetflixDeviceAudioProfile.classifyDeviceTypes(new int[]{android.media.AudioDeviceInfo.TYPE_USB_DEVICE}));
        assertEquals(NetflixDeviceAudioProfile.ROUTE_SPEAKER,
                NetflixDeviceAudioProfile.classifyDeviceTypes(new int[]{android.media.AudioDeviceInfo.TYPE_BUILTIN_SPEAKER}));

        NetflixSettings.markApplied(NetflixPatchFeature.AUDIO_VOLUME_BOOST.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUDIO_VOLUME_BOOST, true);
        NetflixSettings.setAudioBoostDb(12);
        NetflixSettings.setAudioDspPreset(NetflixAudioDsp.PRESET_CINEMA_BASS);
        NetflixSettings.markApplied(NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES, true);
        NetflixSettings.setDeviceProfileBoostDb(NetflixDeviceAudioProfile.ROUTE_BLUETOOTH, 9);
        NetflixSettings.setDeviceProfileDspPreset(NetflixDeviceAudioProfile.ROUTE_BLUETOOTH, NetflixAudioDsp.PRESET_NIGHT_DRC);
        NetflixDeviceAudioProfile.applyRouteProfile(null, NetflixDeviceAudioProfile.ROUTE_BLUETOOTH, false);
        assertEquals(900, NetflixAudioDsp.getBoostGainMb());
        assertEquals(NetflixAudioDsp.PRESET_NIGHT_DRC, NetflixAudioDsp.getEffectiveDspPreset());
        // Turning OFF Per-Device Audio Profiles restores user's global Audio Boost/DSP intact!
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES, false);
        assertEquals(12, NetflixSettings.getAudioBoostDb());
        assertEquals(NetflixAudioDsp.PRESET_CINEMA_BASS, NetflixSettings.getAudioDspPreset());
        assertEquals(1200, NetflixAudioDsp.getBoostGainMb());
        assertEquals(NetflixAudioDsp.PRESET_CINEMA_BASS, NetflixAudioDsp.getEffectiveDspPreset());

        // 4. Auto-Pause on Noisy disconnect guard & debounce
        assertFalse(NetflixNoisyGuard.shouldPauseOnNoisy(false, true, true, true, 10_000L));
        assertFalse(NetflixNoisyGuard.shouldPauseOnNoisy(true, false, false, true, 10_000L));
        assertTrue(NetflixNoisyGuard.shouldPauseOnNoisy(true, true, false, true, 10_000L));
        assertFalse(NetflixNoisyGuard.shouldPauseOnNoisy(true, true, true, true, 10_500L)); // 1s debounce
        assertTrue(NetflixNoisyGuard.shouldPauseOnNoisy(true, true, true, true, 12_000L));

        // 5. Volume-Key Seek unknown-position guard, clamping & typed JSON backup security
        assertEquals(-1L, NetflixVolumeKeySeek.computeRelativeSeekTargetMs(-1L, 15));
        assertEquals(45_000L, NetflixVolumeKeySeek.computeRelativeSeekTargetMs(30_000L, 15));
        assertEquals(0L, NetflixVolumeKeySeek.computeRelativeSeekTargetMs(5_000L, -15));
        NetflixPlayerToolbox.resetForTest();
        assertFalse(NetflixPlayerToolbox.seekRelativeSeconds(null, 15)); // rejects unknown currentPosMs == -1L
        NetflixSettings.setEarHealthThresholdMin(999);
        assertEquals(120, NetflixSettings.getEarHealthThresholdMin());
        NetflixSettings.setVolumeKeyHoldMs(50);
        assertEquals(300, NetflixSettings.getVolumeKeyHoldMs());
        NetflixSettings.setControlsTimeoutMs(Integer.MAX_VALUE);
        assertEquals(60_000, NetflixSettings.getControlsTimeoutMs());
        NetflixSettings.setEarHealthThresholdMin(60);
        NetflixSettings.setEarHealthAutoStepDown(true);
        NetflixSettings.setVolumeKeyHoldMs(600);
        String backup = NetflixSettings.exportJson();
        NetflixSettings.resetAllToDefaults();
        assertTrue(NetflixSettings.importJson(backup) >= 3);
        assertEquals(60, NetflixSettings.getEarHealthThresholdMin());
        assertTrue(NetflixSettings.isEarHealthAutoStepDown());
        assertEquals(600, NetflixSettings.getVolumeKeyHoldMs());

        // Hostile type-confused & out-of-range JSON import must be rejected / clamped strictly
        String hostile = "{\"settings\":{"
                + "\"nf_double_back_exit\":\"true\","
                + "\"nf_ear_health_threshold_min\":\"evil\","
                + "\"nf_volume_key_hold_ms\":-999999,"
                + "\"nf_controls_timeout_ms\":2147483647,"
                + "\"nf_audio_prof_bt_dsp\":\"invalid_enum\","
                + "\"nf_audio_prof_bt_db\":999"
                + "}}";
        int accepted = NetflixSettings.importJson(hostile);
        assertEquals(3, accepted); // only the 3 typed integer keys accepted & clamped
        assertEquals(60, NetflixSettings.getEarHealthThresholdMin()); // string "evil" rejected, prior value preserved
        assertEquals(300, NetflixSettings.getVolumeKeyHoldMs());
        assertEquals(60_000, NetflixSettings.getControlsTimeoutMs());
        assertEquals(15, NetflixSettings.getDeviceProfileBoostDb(NetflixDeviceAudioProfile.ROUTE_BLUETOOTH));
        assertEquals(NetflixAudioDsp.PRESET_NIGHT_DRC, NetflixSettings.getDeviceProfileDspPreset(NetflixDeviceAudioProfile.ROUTE_BLUETOOTH));
    }

    @Test
    public void testAllNetflixFeaturesExposeDistinctWhenOnAndWhenOffDescriptions() {
        for (NetflixPatchFeature f : NetflixPatchFeature.values()) {
            NetflixSettings.setLanguage("vi");
            String onVi = f.getWhenOnDescription();
            String offVi = f.getWhenOffDescription();
            assertNotNull(onVi); assertFalse("Empty VI ON desc for " + f.id, onVi.trim().isEmpty());
            assertNotNull(offVi); assertFalse("Empty VI OFF desc for " + f.id, offVi.trim().isEmpty());
            assertNotEquals("VI ON and OFF must differ for " + f.id, onVi, offVi);

            NetflixSettings.setLanguage("en");
            String onEn = f.getWhenOnDescription();
            String offEn = f.getWhenOffDescription();
            assertNotNull(onEn); assertFalse("Empty EN ON desc for " + f.id, onEn.trim().isEmpty());
            assertNotNull(offEn); assertFalse("Empty EN OFF desc for " + f.id, offEn.trim().isEmpty());
            assertNotEquals("EN ON and OFF must differ for " + f.id, onEn, offEn);
        }
        NetflixSettings.setLanguage("auto");
    }
}
