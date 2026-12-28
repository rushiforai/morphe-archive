package app.zaxor.extension.zalo.extras;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;

public class ZaxorExtrasTest {
    static final class FakeConversation {
        public final String c;
        FakeConversation(String c) { this.c = c; }
    }

    static final class FakeDivider {
        public final int c = 1;
    }

    enum FakeRowType { SAVED_MESSAGE, PROMOTE_BA }

    static final class FakeMenuRow {
        public final FakeRowType c;
        public final String p;
        FakeMenuRow(FakeRowType c, String p) { this.c = c; this.p = p; }
    }

    static final class FakeJsonHolder {
        private final JSONObject obj;
        FakeJsonHolder(JSONObject obj) { this.obj = obj; }
        public JSONObject e() { return obj; }
    }

    static final class FakeInner {
        public final FakeJsonHolder b;
        FakeInner(FakeJsonHolder b) { this.b = b; }
    }

    static final class FakePromoCard {
        public final FakeInner c;
        FakePromoCard(FakeInner c) { this.c = c; }
    }

    @Test public void adaptiveCeilingsOnlyReduceRequestedRate() {
        assertEquals(8_000_000, ZaxorExtras.limitOutgoingRate(8_000_000, 0, false, false));
        assertEquals(2_000_000, ZaxorExtras.limitOutgoingRate(8_000_000, 0, true, false));
        assertEquals(2_000_000, ZaxorExtras.limitOutgoingRate(8_000_000, 6, false, true));
        assertEquals(1_000_000, ZaxorExtras.limitOutgoingRate(8_000_000, 1, true, true));
        assertEquals(600_000, ZaxorExtras.limitOutgoingRate(600_000, 1, true, true));
    }

    public static final class FakeVideoConfig {
        public String a = "480p";
        public String b = "1300000";
        public String c = "1300000";
        public String d = "30";
        public String e = "baseline";
    }

    @Test
    public void missingContextPreservesVideoDefaults() {
        FakeVideoConfig cfg = new FakeVideoConfig();
        ZaxorExtras.applyHighVideoQuality(cfg);
        assertEquals("480p", cfg.a);
        assertEquals("1300000", cfg.b);
        assertEquals("1300000", cfg.c);
        assertEquals("30", cfg.d);
        assertEquals("baseline", cfg.e);
        assertEquals(1_300_000, ZaxorExtras.videoBitrateCap(1_300_000));
    }

    @Test
    public void highVideoQualityUpgradesAllFiveFields() {
        FakeVideoConfig cfg = new FakeVideoConfig();
        ZaxorExtras.configureVideoQuality(cfg, true, false, "a,b,c,d,e,f");
        assertEquals("1080p", cfg.a);
        assertEquals("8000000", cfg.b);
        assertEquals("8000000", cfg.c);
        assertEquals("60", cfg.d);
        assertEquals("high", cfg.e);
    }

    @Test
    public void unsupportedSkipReencodePresetDoesNotMutateEarlierFields() {
        FakeVideoConfig cfg = new FakeVideoConfig();
        ZaxorExtras.configureVideoQuality(cfg, true, true, "a,b,c,d,e,f");
        assertEquals("480p", cfg.a);
        assertEquals("1300000", cfg.b);
        assertEquals("1300000", cfg.c);
        assertEquals("30", cfg.d);
        assertEquals("baseline", cfg.e);
    }

    @Test
    public void zStyleConversationFilterMatchesOnlyZStyleTitle() {
        FakeConversation promo = new FakeConversation("zStyle \u2013 Phong c\u00e1ch Zalo");
        assertTrue(ZaxorExtras.shouldHideZStyleConversation(promo, true));
        assertTrue(ZaxorExtras.shouldHideZStyleConversation(new FakeConversation("zStyle - Phong c\u00e1ch Zalo"), true));
        assertFalse(ZaxorExtras.shouldHideZStyleConversation(new FakeConversation("My Cloud"), true));
        assertFalse(ZaxorExtras.shouldHideZStyleConversation(null, true));
        assertFalse(ZaxorExtras.shouldHideZStyleConversation(promo, false));
    }

    @Test
    public void profileVisitKeepsNativeGateBeforeAppContextIsReady() {
        assertTrue(ZaxorExtras.filterZStyleVisitEnabled(true));
        assertEquals(1, ZaxorExtras.filterTabMeFullZinstant(1));
        assertFalse(ZaxorExtras.filterZStyleVisitEnabled(false));
    }

    @Test
    public void personalPromotionsFilterRemovesBusinessAndZStyleAndCollapsesDividers() throws Exception {
        FakeMenuRow keep = new FakeMenuRow(FakeRowType.SAVED_MESSAGE, "tab_me_saved_message");
        FakeDivider div1 = new FakeDivider();
        FakeMenuRow zBusiness = new FakeMenuRow(FakeRowType.PROMOTE_BA, "tab_me_promote_ba");
        FakeDivider div2 = new FakeDivider();
        JSONObject zStyleJson = new JSONObject() {
            @Override public String toString() {
                return "{\"title\":\"zStyle - N\u1ed5i b\u1eadt tr\u00ean Zalo\"}";
            }
        };
        FakePromoCard zStyleCard = new FakePromoCard(new FakeInner(new FakeJsonHolder(zStyleJson)));
        FakeDivider div3 = new FakeDivider();
        JSONObject safeCardJson = new JSONObject() {
            @Override public String toString() {
                return "{\"title\":\"zCloud backup\"}";
            }
        };
        FakePromoCard safeCard = new FakePromoCard(new FakeInner(new FakeJsonHolder(safeCardJson)));

        ArrayList<Object> rows = new ArrayList<>(Arrays.asList(
            keep, div1, zBusiness, div2, zStyleCard, div3, safeCard
        ));
        ZaxorExtras.filterPersonalPromotions(rows, true, false, false, false);
        assertEquals(Arrays.asList(keep, div1, safeCard), rows);
    }

    @Test
    public void backupIntervalKeepsOriginalWithoutContext() {
        assertEquals(86_400_000L, ZaxorExtras.overrideBackupInterval(86_400_000L));
    }

    @Test
    public void strangerNotificationsDefaultsToOffWithoutContext() {
        assertFalse(ZaxorExtras.isStrangerNotificationsEnabled());
    }

    @Test
    public void personalRowTagCleanerMatchesEachIndependentToggle() {
        assertTrue(ZaxorExtras.shouldHidePersonalRowTag("tab_me_promote_ba", null, true, false, false, false));
        assertTrue(ZaxorExtras.shouldHidePersonalRowTag(null, "PROMOTE_BA", true, false, false, false));
        assertFalse(ZaxorExtras.shouldHidePersonalRowTag("tab_me_qr_wallet", "QR_WALLET", true, false, false, false));
        assertTrue(ZaxorExtras.shouldHidePersonalRowTag("tab_me_qr_wallet", null, false, true, false, false));
        assertTrue(ZaxorExtras.shouldHidePersonalRowTag(null, "QR_WALLET", false, true, false, false));
        assertTrue(ZaxorExtras.shouldHidePersonalRowTag("tab_me_z_cloud", null, false, false, true, false));
        assertTrue(ZaxorExtras.shouldHidePersonalRowTag(null, "ZALO_CLOUD", false, false, true, false));
        assertTrue(ZaxorExtras.shouldHidePersonalRowTag("tab_me_business_tools", null, false, false, false, true));
        assertTrue(ZaxorExtras.shouldHidePersonalRowTag("tab_me_ba_iap", null, false, false, false, true));
        assertFalse(ZaxorExtras.shouldHidePersonalRowTag("tab_me_saved_message", "SAVED_MESSAGE", true, true, true, true));
    }

    @Test
    public void zaloUpdatePromptsHiddenDefaultsToOnWithoutContext() {
        assertTrue(ZaxorExtras.isZaloUpdatePromptsHidden());
    }

    @Test
    public void batch4OptInTogglesDefaultToOffAndTransformCleanly() {
        assertFalse(ZaxorExtras.isRatingPromptsBlocked());
        assertFalse(ZaxorExtras.isGlobalSearchCleaned());
        assertFalse(ZaxorExtras.isZCloudPromptsHidden());
        assertFalse(ZaxorExtras.isChatEffectsDisabled());
        assertFalse(ZaxorExtras.isTimelineZVideoTabHidden());
        assertFalse(ZaxorExtras.isChatListCallButtonHidden());
        assertFalse(ZaxorExtras.isMultiSelectLimitExpanded());
        assertFalse(ZaxorExtras.isCallVolumeBoostUnlocked());

        assertEquals("{\"items\":[1]}", ZaxorExtras.filterSearchTrendingJson("{\"items\":[1]}", false));
        assertEquals("[]", ZaxorExtras.filterSearchTrendingJson("{\"items\":[1]}", true));
        assertEquals(null, ZaxorExtras.filterSearchTrendingJson(null, false));
        assertEquals("[]", ZaxorExtras.filterSearchTrendingJson(null, true));
        assertEquals("", ZaxorExtras.filterSearchTrendingJson("", false));

        assertEquals(50, ZaxorExtras.expandLimit(50, 200, false));
        assertEquals(200, ZaxorExtras.expandLimit(50, 200, true));
        assertEquals(200, ZaxorExtras.expandLimit(200, 200, true));
        assertEquals(350, ZaxorExtras.expandLimit(350, 200, true));
        assertEquals(100, ZaxorExtras.expandLimit(9, 100, true));
        assertEquals(100, ZaxorExtras.expandLimit(0, 100, true));
        assertEquals(100, ZaxorExtras.expandLimit(-1, 100, true));

        // Pure enabled/disabled transforms across all Batch 4 helpers.
        assertEquals(1, ZaxorExtras.filterRatingPromptFlag(1, false));
        assertEquals(0, ZaxorExtras.filterRatingPromptFlag(1, true));
        assertEquals(1, ZaxorExtras.filterSearchIntFlag(1, false));
        assertEquals(0, ZaxorExtras.filterSearchIntFlag(1, true));
        assertEquals(1, ZaxorExtras.filterGifAutoPlayFlag(1, false));
        assertEquals(0, ZaxorExtras.filterGifAutoPlayFlag(1, true));
        assertEquals(1, ZaxorExtras.filterTimelineZVideoInt(1, false));
        assertEquals(0, ZaxorExtras.filterTimelineZVideoInt(1, true));
        assertTrue(ZaxorExtras.filterTimelineZVideoBool(true, false));
        assertFalse(ZaxorExtras.filterTimelineZVideoBool(true, true));
        assertFalse(ZaxorExtras.filterTimelineZVideoBool(false, false));
        assertEquals(1, ZaxorExtras.filterChatListCallButton(1, false));
        assertEquals(0, ZaxorExtras.filterChatListCallButton(1, true));
        assertEquals(0, ZaxorExtras.boostCallVolumeFlag(0, false));
        assertEquals(1, ZaxorExtras.boostCallVolumeFlag(0, true));

        // Without Android context, pass-through filters preserve original values untouched.
        assertEquals(1, ZaxorExtras.filterRatingPromptFlag(1));
        assertEquals(1, ZaxorExtras.filterSearchIntFlag(1));
        assertEquals(1, ZaxorExtras.filterGifAutoPlayFlag(1));
        assertEquals(1, ZaxorExtras.filterTimelineZVideoInt(1));
        assertTrue(ZaxorExtras.filterTimelineZVideoBool(true));
        assertEquals(1, ZaxorExtras.filterChatListCallButton(1));
        assertEquals(50, ZaxorExtras.expandMultiSelectMessages(50));
        assertEquals(9, ZaxorExtras.expandMaxPhotoChatSend(9));
        assertEquals(0, ZaxorExtras.boostCallVolumeFlag(0));
    }

    @Test
    public void batch5OptInTogglesDefaultToOffAndTransformCleanly() {
        assertFalse(ZaxorExtras.isHighQualityVoiceEnabled());
        assertFalse(ZaxorExtras.isBuiltInDohDisabled());
        assertFalse(ZaxorExtras.isChatLabelsUnlocked());
        assertFalse(ZaxorExtras.isGroupNicknamesEnabled());
        assertFalse(ZaxorExtras.isProfileMusicRestored());

        // High-quality voice messages
        assertEquals(24_000, ZaxorExtras.overrideVoiceBitRate(24_000, false));
        assertEquals(128_000, ZaxorExtras.overrideVoiceBitRate(24_000, true));
        assertEquals(192_000, ZaxorExtras.overrideVoiceBitRate(192_000, true));
        assertEquals(16_000, ZaxorExtras.overrideVoiceSampleRate(16_000, false));
        assertEquals(44_100, ZaxorExtras.overrideVoiceSampleRate(16_000, true));
        assertEquals(48_000, ZaxorExtras.overrideVoiceSampleRate(48_000, true));

        // Unlock chat labels
        assertEquals(0, ZaxorExtras.unlockChatLabelFilterMode(0, false));
        assertEquals(2, ZaxorExtras.unlockChatLabelFilterMode(0, true));
        assertEquals(0, ZaxorExtras.unlockChatLabelFlag(0, false));
        assertEquals(1, ZaxorExtras.unlockChatLabelFlag(0, true));

        // Restore profile music
        assertFalse(ZaxorExtras.restoreProfileMusicEnable(false, false));
        assertTrue(ZaxorExtras.restoreProfileMusicEnable(false, true));
        assertTrue(ZaxorExtras.restoreProfileMusicEnable(true, false));
        assertTrue(ZaxorExtras.restoreProfileMusicForceRbt(true, false));
        assertFalse(ZaxorExtras.restoreProfileMusicForceRbt(true, true));
        assertFalse(ZaxorExtras.restoreProfileMusicForceRbt(false, true));

        // Custom app font scale (Zalo's 7 discrete scale stops: 89..160)
        assertEquals(0, ZaxorExtras.normalizeAppFontScalePercent(0));
        assertEquals(0, ZaxorExtras.normalizeAppFontScalePercent(80));
        assertEquals(0, ZaxorExtras.normalizeAppFontScalePercent(200));
        assertEquals(89, ZaxorExtras.normalizeAppFontScalePercent(89));
        assertEquals(121, ZaxorExtras.normalizeAppFontScalePercent(121));
        assertEquals(160, ZaxorExtras.normalizeAppFontScalePercent(160));
        assertEquals(0f, ZaxorExtras.customAppFontScaleForPercent(0), 0.0001f);
        assertEquals(0.89f, ZaxorExtras.customAppFontScaleForPercent(89), 0.0001f);
        assertEquals(1.21f, ZaxorExtras.customAppFontScaleForPercent(121), 0.0001f);
        assertEquals(1.60f, ZaxorExtras.customAppFontScaleForPercent(160), 0.0001f);
        assertEquals(0f, ZaxorExtras.customAppFontScaleForPercent(999), 0.0001f);

        // Pass-through helpers without Android context keep stock defaults
        assertEquals(64_000, ZaxorExtras.overrideVoiceBitRate(64_000));
        assertEquals(16_000, ZaxorExtras.overrideVoiceSampleRate(16_000));
        assertEquals(0, ZaxorExtras.unlockChatLabelFilterMode(0));
        assertEquals(0, ZaxorExtras.unlockChatLabelFlag(0));
        assertFalse(ZaxorExtras.restoreProfileMusicEnable(false));
        assertTrue(ZaxorExtras.restoreProfileMusicForceRbt(true));
        assertEquals(0f, ZaxorExtras.customAppFontScaleOrZero(), 0.0001f);
    }

    @Test
    public void batch6OptInTogglesDefaultToOffAndTransformCleanly() {
        assertFalse(ZaxorExtras.isBackgroundTrackersBlocked());
        assertFalse(ZaxorExtras.isAutoShareProfileDisabled());
        assertFalse(ZaxorExtras.isTimelinePrecacheReloadDisabled());
        assertFalse(ZaxorExtras.isVideoCallsEnhanced());
        assertFalse(ZaxorExtras.isMyCloudHideAndPinningUnlocked());
        assertFalse(ZaxorExtras.isE2eeEverywhereEnabled());
        assertFalse(ZaxorExtras.isShareHiddenStickerPacksEnabled());

        assertEquals(1, ZaxorExtras.filterBackgroundTrackerFlag(1, false));
        assertEquals(0, ZaxorExtras.filterBackgroundTrackerFlag(1, true));
        assertEquals(1, ZaxorExtras.filterAutoShareProfileFlag(1, false));
        assertEquals(0, ZaxorExtras.filterAutoShareProfileFlag(1, true));
        assertEquals(1, ZaxorExtras.filterTimelinePrecacheFlag(1, false));
        assertEquals(0, ZaxorExtras.filterTimelinePrecacheFlag(1, true));
        assertEquals(0, ZaxorExtras.enableVideoCallFeature(0, false));
        assertEquals(1, ZaxorExtras.enableVideoCallFeature(0, true));
        assertEquals(0, ZaxorExtras.enableVideoCallFilterV2(0, false));
        assertEquals(2, ZaxorExtras.enableVideoCallFilterV2(0, true));
        assertEquals(2, ZaxorExtras.enableVideoCallFilterV2(1, true));
        assertEquals(2, ZaxorExtras.enableVideoCallFilterV2(2, false));
        assertEquals(1, ZaxorExtras.disableCallRbtFinishBanner(1, false));
        assertEquals(0, ZaxorExtras.disableCallRbtFinishBanner(1, true));
        assertEquals(0, ZaxorExtras.unlockMyCloudHideAndPinFlag(0, false));
        assertEquals(1, ZaxorExtras.unlockMyCloudHideAndPinFlag(0, true));
        assertEquals(1, ZaxorExtras.unlockMyCloudMaxPinOther(1, false));
        assertEquals(10, ZaxorExtras.unlockMyCloudMaxPinOther(1, true));
        assertEquals(25, ZaxorExtras.unlockMyCloudMaxPinOther(25, true));
        assertFalse(ZaxorExtras.overrideE2eeGate(false, false));
        assertTrue(ZaxorExtras.overrideE2eeGate(false, true));
        assertTrue(ZaxorExtras.overrideE2eeGate(true, false));
        assertEquals(1, ZaxorExtras.filterHiddenStickerPackFlag(1, false));
        assertEquals(0, ZaxorExtras.filterHiddenStickerPackFlag(1, true));

        // Without Android context, pass-through helpers preserve original values untouched.
        assertEquals(1, ZaxorExtras.filterBackgroundTrackerFlag(1));
        assertEquals(1, ZaxorExtras.filterAutoShareProfileFlag(1));
        assertEquals(1, ZaxorExtras.filterTimelinePrecacheFlag(1));
        assertEquals(0, ZaxorExtras.enableVideoCallFeature(0));
        assertEquals(0, ZaxorExtras.enableVideoCallFilterV2(0));
        assertEquals(1, ZaxorExtras.disableCallRbtFinishBanner(1));
        assertEquals(0, ZaxorExtras.unlockMyCloudHideAndPinFlag(0));
        assertEquals(1, ZaxorExtras.unlockMyCloudMaxPinOther(1));
        assertFalse(ZaxorExtras.overrideE2eeGate(false));
        assertEquals(1, ZaxorExtras.filterHiddenStickerPackFlag(1));
    }

    @Test
    public void batch7OptInTogglesDefaultToOffAndFilterCleanly() {
        assertFalse(ZaxorExtras.isZaloTrackingEndpointsBlocked());
        assertFalse(ZaxorExtras.isHoldStoriesAtEndEnabled());
        assertFalse(ZaxorExtras.isDevToolsMenuRestored());
        assertFalse(ZaxorExtras.isDiscoveryRedDotsHidden());
        assertFalse(ZaxorExtras.isQuickRenameInChatHeaderEnabled());
        assertFalse(ZaxorExtras.isTopBarQrHidden());
        assertFalse(ZaxorExtras.isTopBarPlusHidden());

        // Pure tracking/QoS/ad ServiceMap enum matching
        assertTrue(ZaxorExtras.isBlockedServiceName("ADS_PLATFORM"));
        assertTrue(ZaxorExtras.isBlockedServiceName("CALL_HISTOGRAM"));
        assertTrue(ZaxorExtras.isBlockedServiceName("QOS_TALK_S"));
        assertTrue(ZaxorExtras.isBlockedServiceName("QOS_TALK_ZING_S"));
        assertTrue(ZaxorExtras.isBlockedServiceName("QOS_TRK_INSTALL_ZALO_APP_S"));
        assertTrue(ZaxorExtras.isBlockedServiceName("SHORT_VIDEO_LOG"));
        assertTrue(ZaxorExtras.isBlockedServiceName("ZALO_LOG"));
        assertFalse(ZaxorExtras.isBlockedServiceName("CHAT_API"));
        assertFalse(ZaxorExtras.isBlockedServiceName("GROUP_API"));
        assertFalse(ZaxorExtras.isBlockedServiceName(""));
        assertFalse(ZaxorExtras.isBlockedServiceName(null));

        // Pure API endpoint URL matcher & filter
        assertTrue(ZaxorExtras.isBlockedApiUrl("https://qos.zaloapp.com/api/qos/uploadv3"));
        assertTrue(ZaxorExtras.isBlockedApiUrl("https://ads.zaloapp.com/zpads/inboxnative/getads"));
        assertTrue(ZaxorExtras.isBlockedApiUrl("https://group.zaloapp.com/group/ads"));
        assertTrue(ZaxorExtras.isBlockedApiUrl("https://cloud.zaloapp.com/zalocloudqos"));
        assertTrue(ZaxorExtras.isBlockedApiUrl("https://trk.zaloapp.com/tracking"));
        assertFalse(ZaxorExtras.isBlockedApiUrl("https://chat.zaloapp.com/api/message/send"));
        assertEquals("", ZaxorExtras.filterZaloApiUrl("https://qos.zaloapp.com/api/qos/uploadv3", true));
        assertEquals("https://qos.zaloapp.com/api/qos/uploadv3",
            ZaxorExtras.filterZaloApiUrl("https://qos.zaloapp.com/api/qos/uploadv3", false));
        assertEquals("https://chat.zaloapp.com/api/message/send",
            ZaxorExtras.filterZaloApiUrl("https://chat.zaloapp.com/api/message/send", true));
        assertEquals("https://qos.zaloapp.com/api/qos/uploadv3",
            ZaxorExtras.filterZaloApiUrl("https://qos.zaloapp.com/api/qos/uploadv3"));
    }

    @Test
    public void batch8DriveRestoreDefaultsOnAndTtlNormalizesCleanly() {
        // Without Android context, appContext() is null -> safe false; with null/saved pref, Drive restore defaults ON (#27)
        assertFalse(ZaxorExtras.isRestoreGoogleDriveBackupEnabled());
        assertTrue(ZaxorExtras.resolveRestoreGoogleDriveBackupDefault(null));
        assertTrue(ZaxorExtras.resolveRestoreGoogleDriveBackupDefault(Boolean.TRUE));
        assertFalse(ZaxorExtras.resolveRestoreGoogleDriveBackupDefault(Boolean.FALSE));
        assertEquals(0, ZaxorExtras.customDisappearingTtlSeconds());
        assertEquals(0L, ZaxorExtras.customDisappearingTtlMs());

        assertEquals(0, ZaxorExtras.normalizeCustomTtlSeconds(-10));
        assertEquals(0, ZaxorExtras.normalizeCustomTtlSeconds(0));
        assertEquals(30, ZaxorExtras.normalizeCustomTtlSeconds(30));
        assertEquals(43_200, ZaxorExtras.normalizeCustomTtlSeconds(43_200));
        assertEquals(86400, ZaxorExtras.normalizeCustomTtlSeconds(86400));
        assertEquals(2_592_000, ZaxorExtras.normalizeCustomTtlSeconds(9_999_999));

        // Normal chats (originalMs <= 0) must NEVER be converted into disappearing chats
        assertEquals(0L, ZaxorExtras.overrideDisappearingTtlMs(0L, 300));
        assertEquals(-1L, ZaxorExtras.overrideDisappearingTtlMs(-1L, 300));
        // Disappearing chats preserve original TTL when custom TTL is off (0)
        assertEquals(86_400_000L, ZaxorExtras.overrideDisappearingTtlMs(86_400_000L, 0));
        // Disappearing chats use custom TTL when enabled (including 12h preset and 30d cap)
        assertEquals(300_000L, ZaxorExtras.overrideDisappearingTtlMs(86_400_000L, 300));
        assertEquals(43_200_000L, ZaxorExtras.overrideDisappearingTtlMs(86_400_000L, 43_200));
        assertEquals(2_592_000_000L, ZaxorExtras.overrideDisappearingTtlMs(86_400_000L, 9_999_999));
        // Without Android context, pass-through preserves original value
        assertEquals(0L, ZaxorExtras.overrideDisappearingTtlMs(0L));
        assertEquals(86_400_000L, ZaxorExtras.overrideDisappearingTtlMs(86_400_000L));
    }

    @Test public void seasonalZinstantBrandDoesNotRequireOldCampaignCopy() {
        assertTrue(ZaxorExtras.isStylePromotion("zStyle - Nổi bật trên Zalo"));
        assertTrue(ZaxorExtras.isStylePromotion("{\"zinstantdata\":{\"title\":\"Z Style • Christmas\"}}"));
        assertTrue(ZaxorExtras.isStylePromotion("https%3A%2F%2Fzstyle.zalo.me"));
        assertTrue(ZaxorExtras.isStylePromotion("\\u007aStyle - Winter"));
        assertFalse(ZaxorExtras.isStylePromotion("My Documents / zCloud / Privacy"));
        assertFalse(ZaxorExtras.isStylePromotion("buzzstyle mystyle zstyles"));
        assertFalse(ZaxorExtras.isStylePromotion("%zz invalid"));
    }
}
