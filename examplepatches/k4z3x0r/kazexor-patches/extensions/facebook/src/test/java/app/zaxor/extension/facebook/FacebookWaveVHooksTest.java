// extensions/facebook/src/test/java/app/zaxor/extension/facebook/FacebookWaveVHooksTest.java
// Java / JUnit 4 / Comprehensive ON + OFF unit tests for all 12 Facebook Wave V features

package app.zaxor.extension.facebook;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class FacebookWaveVHooksTest {

    @Before
    public void setUp() {
        FacebookSettings.resetForTests();
        FacebookWaveVHooks.resetForTests();
        FacebookHooks.setRunningPackage("com.facebook.katana");
        FacebookSettings.setBuildDefault(FacebookSettings.KEY_LANGUAGE, "en");
    }

    private static void setFeature(FacebookPatchFeature feature, boolean on) {
        FacebookSettings.markApplied(feature.id);
        FacebookSettings.setBuildDefault("feat_" + feature.id, on ? "true" : "false");
    }

    // 1. FB_BOTTOM_ANCHORED_TAB_BAR
    @Test
    public void testBottomAnchoredTabBarOnAndOff() {
        // OFF: preserves stock flag & base bottom padding
        setFeature(FacebookPatchFeature.FB_BOTTOM_ANCHORED_TAB_BAR, false);
        assertFalse(FacebookWaveVHooks.forceBottomAnchoredTabsFlag(false));
        assertTrue(FacebookWaveVHooks.forceBottomAnchoredTabsFlag(true));
        assertEquals(12, FacebookWaveVHooks.computeBottomInsetPaddingPx(12, 48));

        // ON: forces bottom-anchored tab bar & adds safe bottom inset padding
        setFeature(FacebookPatchFeature.FB_BOTTOM_ANCHORED_TAB_BAR, true);
        assertTrue(FacebookWaveVHooks.forceBottomAnchoredTabsFlag(false));
        assertEquals(60, FacebookWaveVHooks.computeBottomInsetPaddingPx(12, 48));
        assertEquals(12, FacebookWaveVHooks.computeBottomInsetPaddingPx(12, -10));
    }

    // 2. FB_COMMENT_SHEET_COMPACT_OPTIONS
    @Test
    public void testCommentSheetCompactOptionsOnAndOff() {
        // OFF: preserves stock flag, sheet ratio, row padding & raw timestamp
        setFeature(FacebookPatchFeature.FB_COMMENT_SHEET_COMPACT_OPTIONS, false);
        assertFalse(FacebookWaveVHooks.enableCompactCommentOptions(false));
        assertEquals(0.60f, FacebookWaveVHooks.overrideCompactCommentSheetRatio(0.60f), 0.001f);
        assertEquals(20, FacebookWaveVHooks.computeCompactRowPaddingPx(20));
        assertEquals("5m", FacebookWaveVHooks.formatClearCommentTimestamp("5m"));

        // ON: enables compact density, expands cramped sheet ratio, clarifies timestamps
        setFeature(FacebookPatchFeature.FB_COMMENT_SHEET_COMPACT_OPTIONS, true);
        assertTrue(FacebookWaveVHooks.enableCompactCommentOptions(false));
        assertEquals(0.88f, FacebookWaveVHooks.overrideCompactCommentSheetRatio(0.60f), 0.001f);
        assertEquals(0.98f, FacebookWaveVHooks.overrideCompactCommentSheetRatio(0.98f), 0.001f);
        assertEquals(13, FacebookWaveVHooks.computeCompactRowPaddingPx(20));
        assertEquals("5 min", FacebookWaveVHooks.formatClearCommentTimestamp("5m"));
        assertEquals("3 hr", FacebookWaveVHooks.formatClearCommentTimestamp("3h"));
        assertEquals("2d ago", FacebookWaveVHooks.formatClearCommentTimestamp("2d"));
    }

    // 3. FB_HIDE_MARKETPLACE_WATCH_BANNERS
    @Test
    public void testHideMarketplaceWatchBannersOnAndOff() {
        String payload = "{\"data\":{\"edges\":["
                + "{\"node\":{\"__typename\":\"MarketplacePromoBanner\",\"title\":\"Shop Deals\"}},"
                + "{\"node\":{\"__typename\":\"WatchCarouselPromoHeader\",\"title\":\"Featured Watch Promo\"}},"
                + "{\"node\":{\"__typename\":\"MarketplaceListing\",\"title\":\"Vintage Camera\"}}"
                + "]}}";

        // OFF: keeps payload & feed/Watch units untouched
        setFeature(FacebookPatchFeature.FB_HIDE_MARKETPLACE_WATCH_BANNERS, false);
        assertFalse(FacebookWaveVHooks.shouldHideMarketplaceWatchBanner());
        assertTrue(FacebookWaveVHooks.keepMarketplaceWatchBanner(true));
        assertEquals(payload, FacebookWaveVHooks.filterMarketplaceAndWatchBannerJson(payload));
        assertFalse(FacebookWaveVHooks.isMarketplaceOrWatchPromoUnit("WatchPromoBanner(promo)"));

        // ON: strips Marketplace & Watch promo banners while preserving organic listings
        setFeature(FacebookPatchFeature.FB_HIDE_MARKETPLACE_WATCH_BANNERS, true);
        assertTrue(FacebookWaveVHooks.shouldHideMarketplaceWatchBanner());
        assertFalse(FacebookWaveVHooks.keepMarketplaceWatchBanner(true));
        String cleaned = FacebookWaveVHooks.filterMarketplaceAndWatchBannerJson(payload);
        assertFalse(cleaned.contains("MarketplacePromoBanner"));
        assertFalse(cleaned.contains("WatchCarouselPromoHeader"));
        assertTrue(cleaned.contains("Vintage Camera"));
        assertTrue(FacebookWaveVHooks.isMarketplaceOrWatchPromoUnit("VIDEO_HOME_PROMO_BANNER"));
        assertFalse(FacebookWaveVHooks.isMarketplaceOrWatchPromoUnit("OrganicFriendPost"));
        assertTrue(FacebookHooks.hideFeedEdge("ORGANIC", "MARKETPLACE_UPSELL_BANNER"));
    }

    // 4. FB_MEDIA_CDN_QUALITY_PREFERENCE
    @Test
    public void testMediaCdnQualityPreferenceOnAndOff() {
        // OFF: returns stock labels, bitrates & decode scale untouched
        setFeature(FacebookPatchFeature.FB_MEDIA_CDN_QUALITY_PREFERENCE, false);
        assertEquals("auto", FacebookWaveVHooks.applyMediaCdnQualityLabel("auto"));
        assertEquals(2400, FacebookWaveVHooks.applyMediaCdnBitratePolicy(2400));
        assertEquals(1, FacebookWaveVHooks.resolvePhotoDecodeSampleSize(1));
        assertEquals(1600, FacebookWaveVHooks.resolvePreferredPhotoMaxDimensionPx(1600));

        // ON: High / Balanced / Data-Saver policies apply cleanly
        setFeature(FacebookPatchFeature.FB_MEDIA_CDN_QUALITY_PREFERENCE, true);

        FacebookWaveVHooks.setMediaCdnQualityMode(FacebookWaveVHooks.CDN_QUALITY_HIGH);
        assertEquals("1080p", FacebookWaveVHooks.applyMediaCdnQualityLabel("auto"));
        assertEquals(8000, FacebookWaveVHooks.applyMediaCdnBitratePolicy(2400));
        assertEquals(1, FacebookWaveVHooks.resolvePhotoDecodeSampleSize(1));
        assertEquals(2048, FacebookWaveVHooks.resolvePreferredPhotoMaxDimensionPx(1600));

        FacebookWaveVHooks.setMediaCdnQualityMode(FacebookWaveVHooks.CDN_QUALITY_BALANCED);
        assertEquals("720p", FacebookWaveVHooks.applyMediaCdnQualityLabel("auto"));
        assertEquals(3500, FacebookWaveVHooks.applyMediaCdnBitratePolicy(9000));
        assertEquals(1440, FacebookWaveVHooks.resolvePreferredPhotoMaxDimensionPx(2048));

        FacebookWaveVHooks.setMediaCdnQualityMode(FacebookWaveVHooks.CDN_QUALITY_DATA_SAVER);
        assertEquals("360p", FacebookWaveVHooks.applyMediaCdnQualityLabel("auto"));
        assertEquals(900, FacebookWaveVHooks.applyMediaCdnBitratePolicy(4000));
        assertEquals(2, FacebookWaveVHooks.resolvePhotoDecodeSampleSize(1));
        assertEquals(960, FacebookWaveVHooks.resolvePreferredPhotoMaxDimensionPx(2048));
    }

    // 5. FB_STORY_HOLD_PAUSE_SENSITIVITY
    @Test
    public void testStoryHoldPauseSensitivityOnAndOff() {
        // OFF: stock hold delay & zero tap suppression
        setFeature(FacebookPatchFeature.FB_STORY_HOLD_PAUSE_SENSITIVITY, false);
        assertEquals(500, FacebookWaveVHooks.applyStoryHoldPauseDelayMs(500));
        assertFalse(FacebookWaveVHooks.isTapInsideProtectedCenterZone(500f, 1000, 50L));
        assertFalse(FacebookWaveVHooks.isTapInsideProtectedCenterZone(100f, 1000, 350L));

        // ON: custom hold delay & left/right margin tap zones enforced
        setFeature(FacebookPatchFeature.FB_STORY_HOLD_PAUSE_SENSITIVITY, true);
        FacebookSettings.setIntSetting(FacebookSettings.KEY_STORY_HOLD_DELAY_MS, 180, 80, 1000);
        FacebookSettings.setIntSetting(FacebookSettings.KEY_STORY_TAP_MARGIN_PCT, 20, 5, 45);
        assertEquals(180, FacebookWaveVHooks.applyStoryHoldPauseDelayMs(500));
        // Outer 20% quick taps pass through
        assertFalse(FacebookWaveVHooks.isTapInsideProtectedCenterZone(120f, 1000, 60L));
        assertFalse(FacebookWaveVHooks.isTapInsideProtectedCenterZone(880f, 1000, 60L));
        // Center protected zone suppresses accidental advance
        assertTrue(FacebookWaveVHooks.isTapInsideProtectedCenterZone(500f, 1000, 60L));
        // Hold-to-pause release (duration >= 180ms) suppresses skip even near edges
        assertTrue(FacebookWaveVHooks.isTapInsideProtectedCenterZone(100f, 1000, 220L));
    }

    // 6. FB_HIDE_PYMK_GROUPS_SEARCH
    @Test
    public void testHidePymkGroupsSearchOnAndOff() {
        List<String> modules = Arrays.asList(
                "ORGANIC_POSTS",
                "SEARCH_PYMK",
                "GROUPS_PEOPLE_YOU_MAY_KNOW",
                "FRIEND_SUGGESTIONS",
                "GROUPS_POSTS"
        );

        // OFF: preserves all modules & elements
        setFeature(FacebookPatchFeature.FB_HIDE_PYMK_GROUPS_SEARCH, false);
        assertSame(modules, FacebookWaveVHooks.filterPymkGroupsSearchModules(modules));
        assertTrue(FacebookWaveVHooks.shouldHidePymkGroupSearchElement(true));
        assertFalse(FacebookWaveVHooks.isPymkGroupsOrSearchUnit("GROUPS_PYMK"));

        // ON: strips PYMK in Groups & Search while preserving organic & group posts
        setFeature(FacebookPatchFeature.FB_HIDE_PYMK_GROUPS_SEARCH, true);
        List<?> filtered = FacebookWaveVHooks.filterPymkGroupsSearchModules(modules);
        assertEquals(2, filtered.size());
        assertEquals("ORGANIC_POSTS", filtered.get(0));
        assertEquals("GROUPS_POSTS", filtered.get(1));
        assertFalse(FacebookWaveVHooks.shouldHidePymkGroupSearchElement(true));
        assertTrue(FacebookWaveVHooks.isPymkGroupsOrSearchUnit("GROUPS_PEOPLE_YOU_MAY_INVITE"));
        assertTrue(FacebookHooks.hideFeedEdge("ORGANIC", "GROUPS_PYMK_MODULE"));
    }

    // 7. FB_QUICK_COPY_POST_CLEAN
    @Test
    public void testQuickCopyPostCleanOnAndOff() {
        String rawText = "Hello   world!   Great release notes... See more";
        String rawUrl = "https://www.facebook.com/share/p/98765/?fbclid=track123&mibextid=abc&utm_source=fb&keep=1";

        // OFF: returns null
        setFeature(FacebookPatchFeature.FB_QUICK_COPY_POST_CLEAN, false);
        assertNull(FacebookWaveVHooks.buildCleanPostCopyPayload(rawText, rawUrl));
        assertNull(FacebookWaveVHooks.extractCleanPostPayloadFromObject("Story " + rawUrl));

        // ON: collapses whitespace, trims "See more", strips tracking params from permalink
        setFeature(FacebookPatchFeature.FB_QUICK_COPY_POST_CLEAN, true);
        String payload = FacebookWaveVHooks.buildCleanPostCopyPayload(rawText, rawUrl);
        assertNotNull(payload);
        assertEquals("Hello world! Great release notes\n\nhttps://www.facebook.com/share/p/98765/?keep=1", payload);
        assertFalse(payload.contains("fbclid"));
        assertFalse(payload.contains("mibextid"));
        assertFalse(payload.contains("utm_source"));

        String extracted = FacebookWaveVHooks.extractCleanPostPayloadFromObject(
                "Awesome update https://www.facebook.com/posts/123456/?fbclid=bad&sfnsn=mo");
        assertNotNull(extracted);
        assertTrue(extracted.contains("Awesome update"));
        assertTrue(extracted.contains("https://www.facebook.com/posts/123456/"));
        assertFalse(extracted.contains("fbclid"));
    }

    // 8. FB_COMPACT_COMMENT_REPLIES
    @Test
    public void testCompactCommentRepliesOnAndOff() {
        // OFF: keeps stock indentation untouched
        setFeature(FacebookPatchFeature.FB_COMPACT_COMMENT_REPLIES, false);
        assertEquals(120, FacebookWaveVHooks.clampCommentReplyIndentPx(120));
        assertEquals(48.0f, FacebookWaveVHooks.clampCommentReplyIndentDp(48.0f), 0.001f);

        // ON: compacts excessive reply nesting margins
        setFeature(FacebookPatchFeature.FB_COMPACT_COMMENT_REPLIES, true);
        int compactPx = FacebookWaveVHooks.clampCommentReplyIndentPx(120);
        assertTrue("Expected compact indent < 120px, got " + compactPx, compactPx < 120 && compactPx <= 72);
        assertEquals(20.0f, FacebookWaveVHooks.clampCommentReplyIndentDp(48.0f), 0.001f);
        assertEquals(11.0f, FacebookWaveVHooks.clampCommentReplyIndentDp(20.0f), 0.001f);
    }

    // 9. FB_AUTO_MUTE_CELLULAR_VIDEOS
    @Test
    public void testAutoMuteCellularVideosOnAndOff() {
        final float[] appliedVol = new float[]{1.0f};
        Object fakePlayer = new Object() {
            @SuppressWarnings("unused")
            public void setVolume(float v) {
                appliedVol[0] = v;
            }
        };

        // OFF even on cellular: keeps audio unmuted
        FacebookWaveVHooks.setMeteredNetworkOverrideForTests(Boolean.TRUE);
        setFeature(FacebookPatchFeature.FB_AUTO_MUTE_CELLULAR_VIDEOS, false);
        assertFalse(FacebookWaveVHooks.shouldMuteAutoplayOnCellular(false));
        assertEquals(0.85f, FacebookWaveVHooks.filterCellularVideoVolume(0.85f), 0.001f);
        FacebookWaveVHooks.onGrootPlayerPlayCellularMute(fakePlayer, "AUTOPLAY");
        assertEquals(1.0f, appliedVol[0], 0.001f);

        // ON + Wi-Fi (unmetered): preserves audio
        FacebookWaveVHooks.setMeteredNetworkOverrideForTests(Boolean.FALSE);
        setFeature(FacebookPatchFeature.FB_AUTO_MUTE_CELLULAR_VIDEOS, true);
        assertFalse(FacebookWaveVHooks.shouldMuteAutoplayOnCellular(false));
        assertEquals(0.85f, FacebookWaveVHooks.filterCellularVideoVolume(0.85f), 0.001f);
        FacebookWaveVHooks.onGrootPlayerPlayCellularMute(fakePlayer, "AUTOPLAY");
        assertEquals(1.0f, appliedVol[0], 0.001f);

        // ON + Cellular (metered): mutes autoplay & sets player volume to 0.0f
        FacebookWaveVHooks.setMeteredNetworkOverrideForTests(Boolean.TRUE);
        assertTrue(FacebookWaveVHooks.shouldMuteAutoplayOnCellular(false));
        assertEquals(0.0f, FacebookWaveVHooks.filterCellularVideoVolume(0.85f), 0.001f);
        FacebookWaveVHooks.onGrootPlayerPlayCellularMute(fakePlayer, "AUTOPLAY");
        assertEquals(0.0f, appliedVol[0], 0.001f);
    }

    // 10. FB_HIDE_CREATE_STORY_REEL_CARDS
    @Test
    public void testHideCreateStoryReelCardsOnAndOff() {
        List<String> tray = Arrays.asList(
                "CreateStoryCard(self)",
                "FriendStoryBucket(Alice)",
                "ReelsCreationPrompt(reel)",
                "FriendStoryBucket(Bob)"
        );

        // OFF: keeps Create Story & Create Reel cards intact
        setFeature(FacebookPatchFeature.FB_HIDE_CREATE_STORY_REEL_CARDS, false);
        assertFalse(FacebookWaveVHooks.shouldHideCreateStoryReelCard());
        assertTrue(FacebookWaveVHooks.keepCreateStoryReelCard(true));
        assertSame(tray, FacebookWaveVHooks.filterCreateStoryReelTrayItems(tray));
        assertFalse(FacebookWaveVHooks.isCreateStoryOrReelPromptUnit("CreateReelFeedUnit"));

        // ON: strips Create Story & Create Reel cards while keeping friend stories
        setFeature(FacebookPatchFeature.FB_HIDE_CREATE_STORY_REEL_CARDS, true);
        assertTrue(FacebookWaveVHooks.shouldHideCreateStoryReelCard());
        assertFalse(FacebookWaveVHooks.keepCreateStoryReelCard(true));
        List<?> kept = FacebookWaveVHooks.filterCreateStoryReelTrayItems(tray);
        assertEquals(2, kept.size());
        assertEquals("FriendStoryBucket(Alice)", kept.get(0));
        assertEquals("FriendStoryBucket(Bob)", kept.get(1));
        assertTrue(FacebookWaveVHooks.isCreateStoryOrReelPromptUnit("CreateReelFeedUnit"));
        assertTrue(FacebookHooks.hideFeedEdge("ORGANIC", "StoryCreationCard"));
    }

    // 11. FB_LOW_RAM_IMAGE_DECODE_CAP
    @Test
    public void testLowRamImageDecodeCapOnAndOff() {
        FacebookWaveVHooks.setLowRamOverrideForTests(Boolean.TRUE);

        // OFF: returns options & requested sample size untouched
        setFeature(FacebookPatchFeature.FB_LOW_RAM_IMAGE_DECODE_CAP, false);
        assertEquals(1, FacebookWaveVHooks.computeSafeDecodeSampleSize(1, 4000, 3000, true));
        BitmapFactory.Options offOpts = new BitmapFactory.Options();
        offOpts.inSampleSize = 1;
        offOpts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        BitmapFactory.Options offRes = FacebookWaveVHooks.applyLowRamDecodeGuard(offOpts);
        assertEquals(1, offRes.inSampleSize);
        assertEquals(Bitmap.Config.ARGB_8888, offRes.inPreferredConfig);

        // ON + low-RAM: enforces safe sample size and RGB_565, while leaving inJustDecodeBounds probes untouched
        setFeature(FacebookPatchFeature.FB_LOW_RAM_IMAGE_DECODE_CAP, true);
        assertEquals(4, FacebookWaveVHooks.computeSafeDecodeSampleSize(1, 4000, 3000, true));
        assertEquals(2, FacebookWaveVHooks.computeSafeDecodeSampleSize(1, 1000, 800, true));

        BitmapFactory.Options boundsOnly = new BitmapFactory.Options();
        boundsOnly.inJustDecodeBounds = true;
        boundsOnly.inSampleSize = 1;
        BitmapFactory.Options boundsRes = FacebookWaveVHooks.applyLowRamDecodeGuard(boundsOnly);
        assertEquals(1, boundsRes.inSampleSize);

        BitmapFactory.Options lowRamOpts = new BitmapFactory.Options();
        lowRamOpts.inSampleSize = 1;
        lowRamOpts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        BitmapFactory.Options capped = FacebookWaveVHooks.applyLowRamDecodeGuard(lowRamOpts);
        assertTrue(capped.inSampleSize >= 2);
        assertEquals(Bitmap.Config.RGB_565, capped.inPreferredConfig);
    }

    // 12. FB_FEED_SCROLL_POSITION_BOOKMARK
    @Test
    public void testFeedScrollPositionBookmarkOnAndOff() {
        long savedAt = 1_750_000_000_000L;
        long resumedAt = savedAt + 12L * 60L * 1000L; // 12 minutes later

        // OFF: does not persist or return restore summary
        setFeature(FacebookPatchFeature.FB_FEED_SCROLL_POSITION_BOOKMARK, false);
        assertFalse(FacebookWaveVHooks.saveFeedBookmark("story_999111", "Hello world excerpt", savedAt));
        assertNull(FacebookWaveVHooks.buildBookmarkRestoreSummary(resumedAt));

        // ON: saves story ID + excerpt + timestamp and produces restore summary within 72h window
        setFeature(FacebookPatchFeature.FB_FEED_SCROLL_POSITION_BOOKMARK, true);
        assertTrue(FacebookWaveVHooks.saveFeedBookmark("story_999111", "Hello world excerpt", savedAt));
        assertEquals("story_999111", FacebookWaveVHooks.getSavedFeedBookmarkStoryId());
        assertEquals("Hello world excerpt", FacebookWaveVHooks.getSavedFeedBookmarkExcerpt());
        assertEquals(savedAt, FacebookWaveVHooks.getSavedFeedBookmarkTimestampMs());

        String summary = FacebookWaveVHooks.buildBookmarkRestoreSummary(resumedAt);
        assertNotNull(summary);
        assertTrue(summary.contains("Hello world excerpt"));
        assertTrue(summary.contains("12m ago"));

        // Expired (>72h) bookmark returns null
        assertNull(FacebookWaveVHooks.buildBookmarkRestoreSummary(savedAt + 80L * 60L * 60L * 1000L));

        // Feed funnel records organic units automatically when active
        FacebookWaveVHooks.clearFeedBookmark();
        assertEquals("", FacebookWaveVHooks.getSavedFeedBookmarkStoryId());
        assertFalse(FacebookHooks.hideFeedEdge("ORGANIC", "story_fbid=1234567890 Great tech article"));
        assertEquals("1234567890", FacebookWaveVHooks.getSavedFeedBookmarkStoryId());

        // Switching OFF hides restore summary immediately
        setFeature(FacebookPatchFeature.FB_FEED_SCROLL_POSITION_BOOKMARK, false);
        assertNull(FacebookWaveVHooks.buildBookmarkRestoreSummary(resumedAt));
    }

    @Test
    public void testFeedBookmarkRejectsInjectionTraversalWhitespaceAndOverlongIds() {
        long savedAt = 1_750_000_000_000L;
        long resumedAt = savedAt + 12L * 60L * 1000L;
        setFeature(FacebookPatchFeature.FB_FEED_SCROLL_POSITION_BOOKMARK, true);

        // Traversal, query/fragment injection, whitespace, empty, and overlong (>96) payloads MUST be rejected
        StringBuilder overlong = new StringBuilder();
        for (int i = 0; i < 97; i++) overlong.append('a');
        String[] maliciousIds = new String[]{
                null,
                "",
                "   ",
                ".",
                "..",
                "../",
                "../settings/security",
                "story..123",
                "123?foo=bar",
                "?foo=bar",
                "123#fragment",
                "123&redirect=evil",
                "story 123",
                " story_123",
                "story_123\n",
                "story/123",
                overlong.toString()
        };
        for (String bad : maliciousIds) {
            assertFalse("Expected rejection for storyId=" + bad,
                    FacebookWaveVHooks.isValidBookmarkStoryId(bad));
            assertFalse("saveFeedBookmark must reject storyId=" + bad,
                    FacebookWaveVHooks.saveFeedBookmark(bad, "Excerpt", savedAt));
            assertNull("buildBookmarkDeepLinkUrl must reject storyId=" + bad,
                    FacebookWaveVHooks.buildBookmarkDeepLinkUrl(bad));
        }

        // Valid IDs including allowed _ . : - characters pass validation and URL-encode safely
        assertTrue(FacebookWaveVHooks.isValidBookmarkStoryId("pfbid02_abc-1.2:3"));
        assertTrue(FacebookWaveVHooks.saveFeedBookmark("pfbid02_abc-1.2:3", "Safe post", savedAt));
        assertEquals("https://www.facebook.com/pfbid02_abc-1.2%3A3",
                FacebookWaveVHooks.buildBookmarkDeepLinkUrl("pfbid02_abc-1.2:3"));

        // Tampered preference value fails closed in buildBookmarkRestoreSummary
        FacebookSettings.setStringSetting(FacebookSettings.KEY_FEED_BOOKMARK_STORY_ID, "../evil?x=1", 96);
        assertNull(FacebookWaveVHooks.buildBookmarkRestoreSummary(resumedAt));
    }
}
