// extensions/facebook/src/test/java/app/zaxor/extension/facebook/FacebookExtensionLogicTest.java
// Java / JUnit 4 / Hardened unit tests for Facebook X0R Wave O registry (150 features), FeedFilter, LinkCleaner, Logger redaction, UID scope, PIN crypto & 12 Innovations

package app.zaxor.extension.facebook;

import android.content.pm.PackageInfo;
import android.view.WindowManager;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class FacebookExtensionLogicTest {

    @Before
    public void setUp() {
        FacebookSettings.resetForTests();
        FacebookHooks.setRunningPackage("com.facebook.katana");
    }

    @Test
    public void testCanonical170ZeroStubFeatureRegistry() {
        FacebookPatchFeature[] all = FacebookPatchFeature.values();
        assertEquals(170, all.length);
        Set<String> ids = new HashSet<>();
        for (FacebookPatchFeature f : all) {
            assertTrue("Duplicate feature id: " + f.id, ids.add(f.id));
            assertFalse(f.titleVi.isEmpty());
            assertFalse(f.titleEn.isEmpty());
            assertFalse(f.descVi.isEmpty());
            assertFalse(f.descEn.isEmpty());
            assertEquals(f, FacebookPatchFeature.fromId(f.id));
        }
    }

    @Test
    public void testSupersetHooksLogicAndSafety() {
        FacebookSettings.markApplied(FacebookPatchFeature.BLOCK_PROMO_NOTIFICATIONS.id);
        FacebookSettings.setBuildDefault("feat_" + FacebookPatchFeature.BLOCK_PROMO_NOTIFICATIONS.id, "true");
        assertTrue(FacebookSupersetHooks.blockPromoNotification("TOP_TRENDING_VIDEO:123"));
        assertTrue(FacebookSupersetHooks.blockPromoNotification("BIRTHDAY_REMINDER"));
        assertFalse(FacebookSupersetHooks.blockPromoNotification("COMMENT_REPLY"));
        assertFalse(FacebookSupersetHooks.blockPromoNotification("FRIEND_REQUEST"));

        FacebookSettings.markApplied(FacebookPatchFeature.LONGER_STORY_MUSIC.id);
        FacebookSettings.setBuildDefault("feat_" + FacebookPatchFeature.LONGER_STORY_MUSIC.id, "true");
        assertEquals(30_000, FacebookSupersetHooks.photoStoryMusicLengthMs(15_000));
        assertEquals(45_000, FacebookSupersetHooks.photoStoryMusicLengthMs(45_000));

        FacebookSettings.markApplied(FacebookPatchFeature.UPLOAD_STORIES_HD.id);
        FacebookSettings.setBuildDefault("feat_" + FacebookPatchFeature.UPLOAD_STORIES_HD.id, "true");
        assertEquals("high", FacebookSupersetHooks.storyUploadQuality("standard"));
        assertEquals("raw", FacebookSupersetHooks.storyUploadQuality("raw"));

        assertEquals("report_2026.pdf", FacebookSupersetHooks.sanitizeDownloadName("../report/2026.pdf"));
        assertEquals("facebook-file", FacebookSupersetHooks.sanitizeDownloadName("..."));
        StringBuilder cjk = new StringBuilder();
        for (int i = 0; i < 80; i++) cjk.append("\u6587\u4EF6");
        String safeCjk = FacebookSupersetHooks.sanitizeDownloadName(cjk + ".pdf");
        assertTrue(safeCjk.endsWith(".pdf"));
        assertTrue(safeCjk.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 180);

        FacebookSettings.markApplied(FacebookPatchFeature.SELLER_VIEW_PROFILE.id);
        assertTrue(FacebookSupersetHooks.answerSellerViewProfileByName("qe_marketplace_commerce_profile_page:contextual_view_header_enabled"));
        assertFalse(FacebookSupersetHooks.answerSellerViewProfileByName("unrelated_flag"));
        assertTrue(FacebookSupersetHooks.answerSellerViewProfileBySpec(49154.0, 15.0));
        assertFalse(FacebookSupersetHooks.answerSellerViewProfileBySpec(49154.5, 15.0));
        assertFalse(FacebookSupersetHooks.answerSellerViewProfileBySpec(123.0, 4.0));

        FacebookSettings.markApplied(FacebookPatchFeature.ORIGINAL_CHAT_MEDIA.id);
        FacebookSettings.setBuildDefault("feat_" + FacebookPatchFeature.ORIGINAL_CHAT_MEDIA.id, "true");
        assertEquals(-1, FacebookSupersetHooks.originalChatVideoSizeCmp(1, 10_000_000L));
        assertEquals(1, FacebookSupersetHooks.originalChatVideoSizeCmp(1, 30_000_000L));

        FacebookSettings.markApplied(FacebookPatchFeature.STOP_UPDATE_PROMPTS.id);
        assertTrue(FacebookSupersetHooks.blockVersionCeilingFilter("app_max_version"));
        assertFalse(FacebookSupersetHooks.blockVersionCeilingFilter("min_android_sdk"));
    }

    @Test
    public void testWaveOAdsSearchAndPluginFilters() {
        FacebookSettings.markApplied(FacebookPatchFeature.HIDE_SPONSORED_MARKETPLACE.id);
        String rawMp = "{\"data\":{\"edges\":[{\"node\":{\"__typename\":\"MarketplaceFeedAd\",\"is_sponsored\":true}},{\"node\":{\"__typename\":\"MarketplaceListing\",\"title\":\"Used Bike\"}}]}}";
        String cleanMp = FacebookWaveOFeedMediaHooks.filterMarketplaceResponseBody(rawMp);
        assertFalse(cleanMp.contains("MarketplaceFeedAd"));
        assertTrue(cleanMp.contains("Used Bike"));

        FacebookSettings.markApplied(FacebookPatchFeature.HIDE_SPONSORED_SEARCH.id);
        FacebookSettings.markApplied(FacebookPatchFeature.HIDE_META_AI_SEARCH.id);
        List<?> filteredSearch = FacebookWaveOFeedMediaHooks.filterSearchModules(
                Arrays.asList("SEARCH_ADS", "META_AI_SUMMARY", "ORGANIC_POSTS"));
        assertEquals(1, filteredSearch.size());
        assertEquals("ORGANIC_POSTS", filteredSearch.get(0));

        FacebookSettings.markApplied(FacebookPatchFeature.HIDE_META_AI_POST_QUESTIONS.id);
        assertTrue(FacebookWaveOFeedMediaHooks.shouldHidePlugin(
                "com.facebook.feed.plugins.attachments.deepdivepill.impl.genai.GenAiDeepDivePillPlugin"));
        assertFalse(FacebookWaveOFeedMediaHooks.shouldHidePlugin("com.facebook.feed.plugins.normal.OrganicPlugin"));
    }

    @Test
    public void testWaveOInnovationsSpoilerExifLensForensicsAndQuietHours() {
        // 1. Spoiler Shield regex, AND/NOT, and auto-expiry
        long now = 1_700_000_000_000L;
        String rules = "/final\\s+episode/i\n"
                + "TeamA AND goal NOT highlight\n"
                + "expired_term|" + (now - 1000L) + "\n"
                + "active_term|" + (now + 86_400_000L);
        assertTrue(FacebookWaveOInnovationsHooks.evaluateSpoilerRules("OMG the Final Episode twist!", rules, now));
        assertTrue(FacebookWaveOInnovationsHooks.evaluateSpoilerRules("TeamA scores a late goal!", rules, now));
        assertFalse(FacebookWaveOInnovationsHooks.evaluateSpoilerRules("TeamA goal highlight reel", rules, now));
        assertFalse(FacebookWaveOInnovationsHooks.evaluateSpoilerRules("This mentions expired_term safely", rules, now));
        assertTrue(FacebookWaveOInnovationsHooks.evaluateSpoilerRules("Watch out for active_term", rules, now));

        // 2. Binary JPEG APP1 (Exif) & COM stripper preserves SOI/SOS/payload while stripping GPS/EXIF segments
        byte[] fakeJpegWithExif = new byte[]{
                (byte) 0xFF, (byte) 0xD8,                         // SOI
                (byte) 0xFF, (byte) 0xE1, 0x00, 0x06, 'E', 'x', 'i', 'f', // APP1 Exif (6 bytes incl length)
                (byte) 0xFF, (byte) 0xFE, 0x00, 0x04, 'H', 'i',   // COM segment
                (byte) 0xFF, (byte) 0xDA, 0x01, 0x02, (byte) 0xFF, (byte) 0xD9 // SOS + payload + EOI
        };
        byte[] stripped = FacebookWaveOInnovationsHooks.stripExifFromJpegBytes(fakeJpegWithExif);
        assertEquals(8, stripped.length);
        assertEquals((byte) 0xFF, stripped[0]);
        assertEquals((byte) 0xD8, stripped[1]);
        assertEquals((byte) 0xFF, stripped[2]);
        assertEquals((byte) 0xDA, stripped[3]);

        // 3. Feed Focus Lenses
        assertFalse(FacebookWaveOInnovationsHooks.hideByFeedLens("Alice posted an update", "vip", "Alice, Bob"));
        assertTrue(FacebookWaveOInnovationsHooks.hideByFeedLens("Random page promo", "vip", "Alice, Bob"));
        assertFalse(FacebookWaveOInnovationsHooks.hideByFeedLens("Android Dev Group discussion", "groups", ""));
        assertTrue(FacebookWaveOInnovationsHooks.hideByFeedLens("Random personal video", "groups", ""));
        assertTrue(FacebookWaveOInnovationsHooks.hideByFeedLens("Funny Reel video clip", "text_only", ""));
        assertFalse(FacebookWaveOInnovationsHooks.hideByFeedLens("Pure text article link", "text_only", ""));

        // 4. Link Forensics stripped tracker detector
        List<String> trackers = FacebookWaveOInnovationsHooks.extractStrippedTrackers(
                "https://l.facebook.com/l.php?u=https%3A%2F%2Fexample.com&fbclid=abc&utm_source=fb&mibextid=xyz");
        assertTrue(trackers.contains("l.facebook.com redirect wrapper"));
        assertTrue(trackers.contains("fbclid"));
        assertTrue(trackers.contains("utm_source"));
        assertTrue(trackers.contains("mibextid"));

        // 5. Quiet Hours wrap-around range check (22:00 -> 07:00)
        assertTrue(FacebookWaveOInnovationsHooks.isHourInRange(23, 22, 7));
        assertTrue(FacebookWaveOInnovationsHooks.isHourInRange(3, 22, 7));
        assertFalse(FacebookWaveOInnovationsHooks.isHourInRange(14, 22, 7));
    }

    @Test
    public void testFeedFilterBlocksExactCategoriesAndAllowsOrganic() {
        FacebookSettings.markApplied(FacebookPatchFeature.HIDE_SPONSORED_POSTS.id);
        FacebookSettings.markApplied(FacebookPatchFeature.HIDE_SUGGESTED_POSTS.id);
        FacebookSettings.markApplied(FacebookPatchFeature.HIDE_FEED_REELS.id);

        assertTrue(FacebookHooks.hideFeedEdge("SPONSORED", null));
        assertTrue(FacebookHooks.hideFeedEdge("PROMOTION", null));
        assertTrue(FacebookHooks.hideFeedEdge("ENGAGEMENT_QP", null));
        assertTrue(FacebookHooks.hideFeedEdge("FB_SHORTS", null));
        assertFalse("Unrelated enum containing AD_ substring must not match", FacebookHooks.hideFeedEdge("THREAD_POST", null));
        assertFalse(FacebookHooks.hideFeedEdge("ORGANIC", "Normal friend photo post"));
    }

    @Test
    public void testSharedPermissionRenaming() {
        assertEquals(
                "app.zaxor.facebook.permission.prod.FB_APP_COMMUNICATION",
                FacebookHooks.renameSharedPermission("com.facebook.permission.prod.FB_APP_COMMUNICATION")
        );
        assertEquals(
                "app.zaxor.facebook.receiver.permission.ACCESS",
                FacebookHooks.renameSharedPermission("com.facebook.receiver.permission.ACCESS")
        );
        assertEquals(
                "android.permission.INTERNET",
                FacebookHooks.renameSharedPermission("android.permission.INTERNET")
        );

        // Clone package must namespace shared Meta permissions per-clone to prevent INSTALL_FAILED_DUPLICATE_PERMISSION beside patched com.facebook.katana
        FacebookHooks.setRunningPackage("com.facebook.katana.x0r");
        assertEquals(
                "app.zaxor.com.facebook.katana.x0r.permission.prod.FB_APP_COMMUNICATION",
                FacebookHooks.renameSharedPermission("com.facebook.permission.prod.FB_APP_COMMUNICATION")
        );
        assertEquals(
                "app.zaxor.com.facebook.katana.x0r.receiver.permission.ACCESS",
                FacebookHooks.renameSharedPermission("com.facebook.receiver.permission.ACCESS")
        );
        FacebookHooks.setRunningPackage("com.facebook.katana");
    }

    @Test
    public void testLinkSanitizerPreservesNullAndStripsTrackers() {
        assertNull(FacebookHooks.sanitizeSharedUrl(null));
        assertEquals("", FacebookHooks.sanitizeSharedUrl(""));

        String share = "https://www.facebook.com/share/p/12345/?mibextid=wwXIfr&sfnsn=mo&utm_source=fb&keep=1";
        assertEquals("https://www.facebook.com/share/p/12345/?keep=1", FacebookHooks.sanitizeUrlAlways(share));
    }

    @Test
    public void testLoggerRedactsAllMetaTokensJsonSecretsAndAuthHeadersSeparately() {
        String eaa = FacebookLogger.redact("tok=EAAGm0PX4ZCpsBA1234567890abcdef");
        assertFalse(eaa.contains("EAAGm0PX4"));
        assertTrue(eaa.contains("[REDACTED]"));

        String jsonSec = FacebookLogger.redact("{\"access_token\": \"top_secret_xyz\", \"fb_dtsg\": \"AQH123\"}");
        assertFalse(jsonSec.contains("top_secret_xyz"));
        assertFalse(jsonSec.contains("AQH123"));

        String basic = FacebookLogger.redact("Authorization: Basic dXNlcjpwYXNz");
        assertFalse(basic.contains("dXNlcjpwYXNz"));

        String urlCred = FacebookLogger.redact("https://alice:hunter2@example.com/path");
        assertFalse(urlCred.contains("hunter2"));

        String cookie = FacebookLogger.redact("Cookie: c_user=100012345; xs=99%3Asecret");
        assertFalse(cookie.contains("100012345"));
    }

    @Test
    public void testPinPbkdf2RoundTripAndStrictBounds() {
        String hash = FacebookAppLock.hashPin("482910");
        assertNotNull(hash);
        assertTrue(hash.startsWith("pbkdf2_v1$100000$"));
        assertTrue(FacebookAppLock.verifyStoredHash(hash, "482910"));
        assertFalse(FacebookAppLock.verifyStoredHash(hash, "000000"));
        assertFalse(FacebookAppLock.verifyStoredHash("pbkdf2_v1$100000$AA==$AA==", "482910"));
    }

    @Test
    public void testAllowScreenshotsYieldsToRecentsShield() {
        FacebookSettings.markApplied(FacebookPatchFeature.ALLOW_SCREENSHOTS.id);
        FacebookSettings.setBuildDefault("feat_" + FacebookPatchFeature.ALLOW_SCREENSHOTS.id, "true");
        int stripped = FacebookHooks.filterSecureFlags(WindowManager.LayoutParams.FLAG_SECURE | 0x4);
        assertEquals(0x4, stripped);

        FacebookSettings.markApplied(FacebookPatchFeature.BIOMETRIC_APP_LOCK.id);
        FacebookSettings.setBuildDefault("feat_" + FacebookPatchFeature.BIOMETRIC_APP_LOCK.id, "true");
        int preserved = FacebookHooks.filterSecureFlags(WindowManager.LayoutParams.FLAG_SECURE | 0x4);
        assertEquals(WindowManager.LayoutParams.FLAG_SECURE | 0x4, preserved);
    }

    @Test
    public void testCloneAuthorityRemapAndStrictOwnPackageScope() {
        FacebookSettings.setBuildDefault(FacebookSettings.BUILD_KEY_CLONE_PACKAGE, "com.facebook.katana.x0r");
        FacebookHooks.setRunningPackage("com.facebook.katana.x0r");
        assertEquals(
                "content://com.facebook.katana.x0r.ClientMessagePushDedupInfoProvider/mutestatus",
                FacebookHooks.remapOwnAuthority("content://com.facebook.katana.ClientMessagePushDedupInfoProvider/mutestatus")
        );

        PackageInfo foreign = new PackageInfo();
        foreign.packageName = "com.facebook.katana";
        assertFalse(FacebookHooks.isOwnPackage(foreign));

        PackageInfo own = new PackageInfo();
        own.packageName = "com.facebook.katana.x0r";
        assertTrue(FacebookHooks.isOwnPackage(own));

        assertTrue(FacebookHooks.isTranslatedArmOnX86(new String[]{"x86_64", "x86", "arm64-v8a"}));
        assertFalse(FacebookHooks.isTranslatedArmOnX86(new String[]{"arm64-v8a", "armeabi-v7a"}));
    }

    @Test
    public void testSpoilerRegexReDoSGuardRejectsHostilePatterns() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 2000; i++) sb.append('a');
        sb.append('!');
        String hostileText = sb.toString();
        long now = 1_700_000_000_000L;

        // Hostile ReDoS patterns must be rejected immediately (never triggering exponential/polynomial backtracking)
        String hostileRules = "/(a|a)+$/\n/((a+)(b))+$/\n/.*.*.*.*!$/";
        long t0 = System.nanoTime();
        assertFalse(FacebookWaveOInnovationsHooks.evaluateSpoilerRules(hostileText, hostileRules, now));
        long elapsedMs = (System.nanoTime() - t0) / 1_000_000L;
        assertTrue("Hostile spoiler regex must be rejected in <100ms, took " + elapsedMs + "ms", elapsedMs < 100L);

        // Safe bounded regex & plain-text rules continue matching cleanly
        assertTrue(FacebookWaveOInnovationsHooks.evaluateSpoilerRules("Huge movie ENDING leaked!", "/spoiler|ending/i", now));
        assertFalse(FacebookWaveOInnovationsHooks.evaluateSpoilerRules("Normal sunny morning post", "/spoiler|ending/i", now));
    }

    @Test
    public void testWavePFreshUpstreamHelpers() {
        FacebookSettings.markApplied(FacebookPatchFeature.FB_HIDE_LOW_LIKE_REELS.id);
        FacebookSettings.setBuildDefault("feat_" + FacebookPatchFeature.FB_HIDE_LOW_LIKE_REELS.id, "true");
        assertTrue(FacebookWaveOInnovationsHooks.shouldHideLowLikeReel(25, 100));
        assertFalse(FacebookWaveOInnovationsHooks.shouldHideLowLikeReel(150, 100));
        java.util.Collection<?> filteredReels = FacebookWaveOFeedMediaHooks.filterReelPage(
                java.util.Arrays.asList("ReelItem(like_count=12)", "ReelItem(like_count=540)"));
        assertEquals(1, filteredReels.size());

        FacebookSettings.markApplied(FacebookPatchFeature.FB_HIDE_STARS_SUPPORT_PILL.id);
        FacebookSettings.setBuildDefault("feat_" + FacebookPatchFeature.FB_HIDE_STARS_SUPPORT_PILL.id, "true");
        assertTrue(FacebookWaveOInnovationsHooks.isStarsSupportPillLabel("Show your support"));
        assertFalse(FacebookWaveOInnovationsHooks.isStarsSupportPillLabel("Original Audio"));

        FacebookSettings.markApplied(FacebookPatchFeature.FB_ROUTE_IG_LINKS_TO_CLONE.id);
        assertTrue(FacebookWaveOInnovationsHooks.shouldClearHardcodedInstagramTarget(
                "https://www.instagram.com/reel/abc123/", "com.instagram.android"));
        assertTrue(FacebookWaveOInnovationsHooks.shouldClearHardcodedInstagramTarget(
                "https://m.instagram.com/p/xyz/", "com.instagram.android"));
        assertFalse(FacebookWaveOInnovationsHooks.shouldClearHardcodedInstagramTarget(
                "https://example.com/page", "com.instagram.android"));
        // Strict URI host / userinfo spoofing regression checks
        assertFalse(FacebookWaveOInnovationsHooks.shouldClearHardcodedInstagramTarget(
                "https://instagram.com.evil.tld/phish", "com.instagram.android"));
        assertFalse(FacebookWaveOInnovationsHooks.shouldClearHardcodedInstagramTarget(
                "https://instagram.com@evil.tld/phish", "com.instagram.android"));
        assertFalse(FacebookWaveOInnovationsHooks.shouldClearHardcodedInstagramTarget(
                "https://@instagram.com/p/1", "com.instagram.android"));
        assertFalse(FacebookWaveOInnovationsHooks.shouldClearHardcodedInstagramTarget(
                "https://instagram.com:8443/p/1", "com.instagram.android"));
        assertFalse(FacebookWaveOInnovationsHooks.shouldClearHardcodedInstagramTarget(
                "javascript://instagram.com/%0aalert(1)", "com.instagram.android"));

        assertTrue(FacebookWaveOInnovationsHooks.isServerVisibleMetaFeature("hide_chat_read_receipts"));
        assertFalse(FacebookWaveOInnovationsHooks.isServerVisibleMetaFeature("amoled_dark_theme"));
        assertTrue(FacebookWaveOInnovationsHooks.buildMetaVisibilityAuditSummary().length() > 10);
    }

    @Test
    public void testTrustedSelfInternalLinksChecksFamilyCertsAndFailsClosed() {
        Set<String> family = new HashSet<>(Arrays.asList("META_CERT_A", "META_CERT_B"));
        Set<String> allPkgWithMeta = new HashSet<>(Arrays.asList("META_CERT_A"));
        Set<String> thirdPartyOnly = new HashSet<>(Arrays.asList("EVIL_CERT_X"));
        java.util.Map<String, Set<String>> perPkg = new java.util.HashMap<>();
        perPkg.put("META_CERT_B", new HashSet<>(Arrays.asList("com.facebook.katana")));
        List<String> ownPkgs = Arrays.asList("com.facebook.katana");
        List<String> otherPkgs = Arrays.asList("com.example.other");

        // Feature not applied yet -> fail-closed false
        assertFalse(FacebookTrustedSelf.isTrustedSelf(allPkgWithMeta, null, ownPkgs, family));

        FacebookSettings.markApplied(FacebookPatchFeature.FIX_INTERNAL_LINKS.id);
        assertTrue(FacebookTrustedSelf.isTrustedSelf(allPkgWithMeta, null, ownPkgs, family));
        assertTrue(FacebookTrustedSelf.isTrustedSelf(null, perPkg, ownPkgs, family));
        assertFalse(FacebookTrustedSelf.isTrustedSelf(thirdPartyOnly, null, ownPkgs, family));
        assertFalse(FacebookTrustedSelf.isTrustedSelf(null, perPkg, otherPkgs, family));
        assertFalse(FacebookTrustedSelf.isTrustedSelf(allPkgWithMeta, null, ownPkgs, null));
    }

    @Test
    public void testWaveQStoryAutoAdvanceAndPipAndPromptsHooks() {
        FacebookSettings.markApplied(FacebookPatchFeature.STOP_STORY_AUTO_ADVANCE.id);
        FacebookSettings.markApplied(FacebookPatchFeature.VIDEO_PICTURE_IN_PICTURE.id);
        FacebookSettings.markApplied(FacebookPatchFeature.HIDE_POST_PROMPTS.id);

        // forceStoryAutoPlayOff preserves native true and honors stop_story_auto_advance when enabled
        assertTrue(FacebookWaveOPlayerNavHooks.forceStoryAutoPlayOff(true));
        FacebookSettings.setBuildDefault("feat_" + FacebookPatchFeature.STOP_STORY_AUTO_ADVANCE.id, "true");
        assertTrue(FacebookWaveOPlayerNavHooks.forceStoryAutoPlayOff(false));
        FacebookSettings.setBuildDefault("feat_" + FacebookPatchFeature.STOP_STORY_AUTO_ADVANCE.id, "false");
        assertFalse(FacebookWaveOPlayerNavHooks.forceStoryAutoPlayOff(false));

        // enablePictureInPicture unlocks Reels/Video PiP surface checks when enabled
        assertTrue(FacebookWaveOPlayerNavHooks.enablePictureInPicture(true));
        FacebookSettings.setBuildDefault("feat_" + FacebookPatchFeature.VIDEO_PICTURE_IN_PICTURE.id, "true");
        assertTrue(FacebookWaveOPlayerNavHooks.enablePictureInPicture(false));

        // hidePostPrompt suppresses NTFeedStoryBumperComponent when enabled
        FacebookSettings.setBuildDefault("feat_" + FacebookPatchFeature.HIDE_POST_PROMPTS.id, "true");
        assertFalse(FacebookWaveOFeedMediaHooks.hidePostPrompt(true));
        FacebookSettings.setBuildDefault("feat_" + FacebookPatchFeature.HIDE_POST_PROMPTS.id, "false");
        assertTrue(FacebookWaveOFeedMediaHooks.hidePostPrompt(true));
    }
}
