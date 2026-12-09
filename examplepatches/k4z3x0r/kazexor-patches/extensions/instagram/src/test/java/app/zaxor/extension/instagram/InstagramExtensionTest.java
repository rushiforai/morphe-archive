package app.zaxor.extension.instagram;

import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class InstagramExtensionTest {

    @Before
    public void setUp() {
        InstagramSettings.resetForTests();
        InstagramLogger.resetForTest();
        InstagramSignature.setOwnSha256HashesForTest(Collections.<String>emptySet());
        for (InstagramPatchFeature f : InstagramPatchFeature.values()) {
            InstagramSettings.markApplied(f.id);
        }
    }

    @Test
    public void i18nFoldHandlesVietnameseDiacriticsAndDBar() {
        assertEquals("chan quang cao", InstagramI18n.fold("Chặn quảng cáo"));
        assertEquals("thuoc phim an danh", InstagramI18n.fold("Thước phim ẩn danh"));
        assertEquals("dat lai mac dinh", InstagramI18n.fold("Đặt lại mặc định"));
        assertTrue(InstagramI18n.containsFolded("Đổi tên miền liên kết chia sẻ", "doi ten mien"));
    }

    @Test
    public void localizationPurityZeroLeaksAcrossAll299Features() {
        assertEquals(301, InstagramPatchFeature.values().length);
        Set<String> ids = new HashSet<>();
        Set<String> prefKeys = new HashSet<>();
        for (InstagramPatchFeature f : InstagramPatchFeature.values()) {
            assertTrue("Duplicate id: " + f.id, ids.add(f.id));
            if (f.prefKey != null) {
                assertTrue("Duplicate prefKey: " + f.prefKey, prefKeys.add(f.prefKey));
            }
            assertNotNull(f.titleVi);
            assertNotNull(f.titleEn);
            assertNotNull(f.descVi);
            assertNotNull(f.descEn);
            assertFalse("Blank VI title: " + f.id, f.titleVi.trim().isEmpty());
            assertFalse("Blank EN title: " + f.id, f.titleEn.trim().isEmpty());
            assertNotEquals("VI/EN identical: " + f.id, f.titleVi, f.titleEn);
            assertEquals("VN diacritic leaked into EN title: " + f.titleEn,
                    f.titleEn.toLowerCase(Locale.US), InstagramI18n.fold(f.titleEn));
            assertEquals("VN diacritic leaked into EN desc: " + f.descEn,
                    f.descEn.toLowerCase(Locale.US), InstagramI18n.fold(f.descEn));
        }
    }

    @Test
    public void masterPauseCrashGuardAndLockProtectionWork() {
        assertTrue(InstagramSettings.isActive(InstagramPatchFeature.HIDE_FEED_ADS));
        assertTrue(InstagramSettings.setMasterPaused(true));
        assertFalse(InstagramSettings.isActive(InstagramPatchFeature.HIDE_FEED_ADS));
        assertTrue("Build-time restore_trust stays active while paused",
                InstagramSettings.isActive(InstagramPatchFeature.RESTORE_TRUST));
        assertTrue(InstagramSettings.setMasterPaused(false));
        assertTrue(InstagramSettings.isActive(InstagramPatchFeature.HIDE_FEED_ADS));

        // CrashGuard Safe Mode pauses all optional toggleable hooks
        InstagramLogger.setSafeModeForTest(true);
        assertTrue(InstagramSettings.isMasterPaused());
        assertFalse(InstagramSettings.isActive(InstagramPatchFeature.HIDE_FEED_ADS));
        InstagramLogger.clearSafeMode();
        assertTrue(InstagramSettings.isActive(InstagramPatchFeature.HIDE_FEED_ADS));
    }

    @Test
    public void pbkdf2PinAppLockVerificationLockoutAndMasterPauseGuardWork() {
        assertFalse(InstagramSettings.setPin("12")); // too short
        assertTrue(InstagramSettings.setPin("258099"));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.APP_BIOMETRIC_LOCK, true);
        assertTrue(InstagramSettings.isAppLockEnforced());
        assertTrue(InstagramSettings.isCurrentlyUnlocked());

        // Master Pause must be refused while App Lock is enforced
        assertFalse(InstagramSettings.setMasterPaused(true));

        InstagramSettings.lockNow();
        assertFalse(InstagramSettings.isCurrentlyUnlocked());

        // 5 consecutive wrong PINs trigger exponential backoff lockout
        for (int i = 0; i < 5; i++) {
            assertFalse(InstagramSettings.verifyPin("000000"));
        }
        assertTrue("5 failures must activate lockout timer", InstagramSettings.getPinLockoutRemainingSeconds() > 0L);
        assertFalse("Even correct PIN is rejected during active lockout", InstagramSettings.verifyPin("258099"));

        // Fresh PIN setup resets lockout & verifies cleanly
        assertTrue(InstagramSettings.setPin("135790"));
        InstagramSettings.lockNow();
        assertTrue(InstagramSettings.verifyPin("135790"));
        assertTrue(InstagramSettings.isCurrentlyUnlocked());
    }

    @Test
    public void bidirectionalFlagSecureConflictGuardWorks() {
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.APP_BIOMETRIC_LOCK, true);
        InstagramSettings.setAppLockSecureShieldEnabled(true);
        assertTrue(InstagramSettings.isAppLockSecureShieldEnabled());
        assertFalse(InstagramSettings.isFeatureEnabled(InstagramPatchFeature.ALLOW_SCREENSHOTS));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.ALLOW_SCREENSHOTS, true);
        assertTrue(InstagramSettings.isFeatureEnabled(InstagramPatchFeature.ALLOW_SCREENSHOTS));
        assertFalse(InstagramSettings.isAppLockSecureShieldEnabled());
    }

    @Test
    public void jsonBackupRoundTripRedactsSecretsAndEnforcesStrictAllowlist() {
        InstagramSettings.setLanguage("vi");
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.GHOST_STORIES, true);
        InstagramSettings.setCustomShareDomain("ddinstagram.com");
        InstagramSettings.setProxyConfig("SOCKS5", "10.0.0.1", 1080);
        InstagramSettings.setPin("432199");

        String exported = InstagramSettings.exportJson();
        assertTrue(exported.contains("zaxor-instagram-settings"));
        assertFalse("Proxy host leaked!", exported.contains("10.0.0.1"));
        assertFalse("PIN salt/hash leaked!", exported.contains("ig_sensitive_"));
        assertFalse("Master pause must not be exported!", exported.contains(InstagramSettings.KEY_MASTER_PAUSE));

        InstagramSettings.clearPin();
        InstagramSettings.resetAllToDefaults();
        assertFalse(InstagramSettings.isFeatureEnabled(InstagramPatchFeature.GHOST_STORIES));
        assertTrue(InstagramSettings.importJson(exported));
        assertTrue(InstagramSettings.isFeatureEnabled(InstagramPatchFeature.GHOST_STORIES));
        assertEquals("ddinstagram.com", InstagramSettings.getCustomShareDomain());
        assertEquals("vi", InstagramSettings.getLanguage());

        // Reject malformed, wrong schema, invalid domain, oversized (>64KB) payloads
        assertFalse(InstagramSettings.importJson(null));
        assertFalse(InstagramSettings.importJson("{bad"));
        assertFalse(InstagramSettings.importJson("{\"schema\":\"wrong\",\"version\":1,\"settings\":{}}"));
        assertFalse(InstagramSettings.importJson("{\"schema\":\"zaxor-instagram-settings\",\"version\":99,\"settings\":{}}"));
        assertFalse(InstagramSettings.importJson("{\"schema\":\"zaxor-instagram-settings\",\"version\":1,\"settings\":{\"ig_share_domain_value\":\"javascript:alert(1)\"}}"));
        StringBuilder huge = new StringBuilder();
        for (int i = 0; i < 70_000; i++) huge.append('a');
        assertFalse(InstagramSettings.importJson(huge.toString()));
    }

    @Test
    public void linkSanitizerCustomDomainAndHardenedExternalUrlSecurity() {
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.SANITIZE_SHARE_LINKS, true);
        String raw = "Check https://www.instagram.com/reel/AbCd123/?igsh=TRACK1&utm_source=ig_web&img_index=2&fbclid=XYZ";
        String cleaned = InstagramPrivacyAndDmHelpers.cleanLinkText(raw);
        assertEquals("Check https://www.instagram.com/reel/AbCd123/?img_index=2", cleaned);

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.CUSTOM_SHARING_DOMAIN, true);
        assertTrue(InstagramSettings.setCustomShareDomain("kkinstagram.com"));
        assertFalse(InstagramSettings.setCustomShareDomain("javascript:alert(1)"));
        String rewritten = InstagramPrivacyAndDmHelpers.cleanLinkText(raw);
        assertEquals("Check https://kkinstagram.com/reel/AbCd123/?img_index=2", rewritten);

        // External URL unwrapper blocks intent://, javascript:, control chars, and URL-confusion attacks!
        assertNull(InstagramPrivacyAndDmHelpers.unwrapAndValidateExternalUrl("intent://evil/#Intent;scheme=app;end"));
        assertNull(InstagramPrivacyAndDmHelpers.unwrapAndValidateExternalUrl("https://l.instagram.com/?u=javascript%3Aalert(1)"));
        assertNull(InstagramPrivacyAndDmHelpers.unwrapAndValidateExternalUrl("https://example.com/a\r\nb"));
        assertEquals("https://example.com/page",
                InstagramPrivacyAndDmHelpers.unwrapAndValidateExternalUrl(
                        "https://l.instagram.com/?u=https%3A%2F%2Fexample.com%2Fpage%3Ffbclid%3D12345&e=AT0"));
        // URL confusion PoC: non-Instagram host mentioning l.instagram.com in path & menu= param MUST NOT unwrap!
        String confusion = "https://trusted.example/docs/l.instagram.com?menu=https%3A%2F%2Fphish.example";
        assertEquals(confusion, InstagramPrivacyAndDmHelpers.unwrapAndValidateExternalUrl(confusion));
    }

    @Test
    public void networkFeedAndInPlaceFollowingHeaderWork() {
        assertEquals("zaxor_dropped_unit", InstagramNetworkAndFeedHelpers.replaceFeedItemType("ad4ad"));
        assertEquals("zaxor_dropped_unit", InstagramNetworkAndFeedHelpers.replaceFeedItemType("meta_ai_in_feed_unit"));
        assertEquals("zaxor_dropped_unit", InstagramNetworkAndFeedHelpers.replaceFeedItemType("stories_netego"));
        assertEquals("media_or_ad", InstagramNetworkAndFeedHelpers.replaceFeedItemType("media_or_ad"));

        Object dummyMedia = new Object();
        InstagramNetworkAndFeedHelpers.onMediaParseStart();
        InstagramNetworkAndFeedHelpers.onMediaField("injected");
        assertNull(InstagramNetworkAndFeedHelpers.onMediaParseEnd(dummyMedia));

        // Organic post with benign fields MUST NOT be dropped
        InstagramNetworkAndFeedHelpers.onMediaParseStart();
        InstagramNetworkAndFeedHelpers.onMediaField("caption");
        InstagramNetworkAndFeedHelpers.onMediaField("is_ai_generated");
        assertSame(dummyMedia, InstagramNetworkAndFeedHelpers.onMediaParseEnd(dummyMedia));

        assertTrue(InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/ads/inject/"));
        assertTrue(InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/logging_client_events"));
        assertFalse(InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/direct_v2/inbox/"));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.LIMIT_FEED_TO_FOLLOWING, true);
        Map<String, String> headers = new HashMap<>();
        headers.put("pagination_source", "feed_recs");
        InstagramNetworkAndFeedHelpers.setFollowingHeader(headers);
        assertEquals("following", headers.get("pagination_source"));
    }

    @Test
    public void ownCertStrictSha256CdnAllowlistFilenameSanitizerAndJpegScrubberWork() {
        String validSha256Hex = "3a10c50c18ba937506c2875e9047be74f8fd8b86fae2ff9feaa50a81fcb4c014";
        String otherSha256Hex = "5f3e50f435583c9ae626302a71f7340044087a7e2c60adacfc254205a993e305";
        InstagramSignature.setOwnSha256HashesForTest(Collections.singleton(validSha256Hex));
        assertTrue(InstagramSignature.isOwnCertificate(validSha256Hex));
        assertFalse(InstagramSignature.isOwnCertificate(otherSha256Hex));
        assertTrue(InstagramSignature.areBothOwnCertificate(validSha256Hex, validSha256Hex));
        assertFalse(InstagramSignature.areBothOwnCertificate(validSha256Hex, otherSha256Hex));

        // Meta CDN allowlist prevents SSRF
        assertTrue(InstagramMediaAndCreationHelpers.isAllowedMetaCdnUrl("https://scontent.cdninstagram.com/v/t51.2885-15/abc.jpg"));
        assertTrue(InstagramMediaAndCreationHelpers.isAllowedMetaCdnUrl("https://video.fbcdn.net/v/video.mp4"));
        assertFalse(InstagramMediaAndCreationHelpers.isAllowedMetaCdnUrl("http://scontent.cdninstagram.com/cleartext.jpg"));
        assertFalse(InstagramMediaAndCreationHelpers.isAllowedMetaCdnUrl("https://attacker.tld/huge.mp4"));

        // Filename sanitizer blocks path traversal
        String sanitized = InstagramMediaAndCreationHelpers.sanitizeFileToken("../../etc/passwd");
        assertFalse(sanitized.contains("/"));
        assertFalse(sanitized.contains(".."));
        assertFalse(InstagramMediaAndCreationHelpers.sanitizeFileToken(".hidden").startsWith("."));

        // MobileConfig overrides
        assertTrue(InstagramSettings.setMobileConfigOverridesJson("{\"12345\":true,\"0xabc\":42,\"77\":3.5,\"99\":\"hello\"}"));
        assertTrue(InstagramMediaAndCreationHelpers.overrideBoolean(12345L, false));
        assertEquals(42L, InstagramMediaAndCreationHelpers.overrideLong(0xabcL, 1L));
        assertEquals(3.5, InstagramMediaAndCreationHelpers.overrideDouble(77L, 1.0), 0.0001);
        assertEquals("hello", InstagramMediaAndCreationHelpers.overrideString(99L, "orig"));

        // JPEG EXIF/COM scrubber handles ITU-T T.81 repeated 0xFF fill bytes + trims post-EOI trailers
        byte[] jpegWithFillAndExif = new byte[]{
                (byte) 0xFF, (byte) 0xD8,
                (byte) 0xFF, (byte) 0xFF, (byte) 0xE1, 0x00, 0x06, 0x45, 0x78, 0x69, 0x66, // fill 0xFF + APP1
                (byte) 0xFF, (byte) 0xFE, 0x00, 0x04, 0x41, 0x42,                           // COM
                (byte) 0xFF, (byte) 0xDA, 0x00, 0x02, 0x11, 0x22, (byte) 0xFF, (byte) 0xD9, // valid SOS + EOI
                (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE1, 0x00, 0x04, 0x47, 0x50  // post-EOI Motion Photo GPS trailer
        };
        byte[] scrubbed = InstagramMediaAndCreationHelpers.scrubJpegExifGps(jpegWithFillAndExif);
        assertEquals(10, scrubbed.length);
        assertEquals((byte) 0xFF, scrubbed[0]);
        assertEquals((byte) 0xD8, scrubbed[1]);
        assertEquals((byte) 0xFF, scrubbed[2]);
        assertEquals((byte) 0xDA, scrubbed[3]);
        assertEquals((byte) 0xFF, scrubbed[8]);
        assertEquals((byte) 0xD9, scrubbed[9]);
    }

    @Test
    public void focusLockProtectsShieldsAndBlocksMasterPause() {
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.DISABLE_REELS_COMPLETELY, true);
        InstagramSettings.activateFocusLockHours(24);
        assertTrue(InstagramSettings.isFocusLockActive());
        assertFalse(InstagramSettings.setFeatureEnabled(InstagramPatchFeature.DISABLE_REELS_COMPLETELY, false));
        assertFalse("Master Pause must be refused during Focus Lock", InstagramSettings.setMasterPaused(true));
        assertFalse("Reset must be refused during Focus Lock", InstagramSettings.resetAllToDefaults());
        assertTrue(InstagramSettings.isFeatureEnabled(InstagramPatchFeature.DISABLE_REELS_COMPLETELY));
    }

    private enum FakePresence { ACTIVE, IDLE }
    private enum FakeHeaderLabel { MUSIC_ATTRIBUTION, BASEL_ATTRIBUTION, BASEL_TEMPLATE }
    private enum FakeInboxSection { HEADER, TRAY, THREADS }

    @Test
    public void wave2PandoHashesKeepInChatPresenceRotatingShareIdAndGuardsWork() {
        // 1) Fixed Pando hashes + inverted disable-flag semantics for HIDE_LIKE_COUNTS
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_LIKE_COUNTS, true);
        assertEquals(Boolean.TRUE,
                InstagramNetworkAndFeedHelpers.filterPandoBoolean("like_and_view_counts_disabled".hashCode(), Boolean.FALSE));
        assertEquals(Boolean.TRUE,
                InstagramNetworkAndFeedHelpers.filterPandoBoolean("hide_like_and_view_counts".hashCode(), null));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_PAID_PARTNERSHIPS, true);
        // Wave 3 fix: filterPandoBoolean MUST NOT flip is_paid_partnership or is_ai_generated to FALSE
        // because FeedItem & Reels page filters read those exact Pando flags to drop the whole post!
        assertEquals(Boolean.TRUE,
                InstagramNetworkAndFeedHelpers.filterPandoBoolean("is_paid_partnership".hashCode(), Boolean.TRUE));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_AI_LABELED_CONTENT, true);
        assertEquals(Boolean.TRUE,
                InstagramNetworkAndFeedHelpers.filterPandoBoolean("is_ai_generated".hashCode(), Boolean.TRUE));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_CLUTTER_UFI_BUTTONS, true);
        assertEquals(Boolean.FALSE,
                InstagramNetworkAndFeedHelpers.filterPandoBoolean("can_repost".hashCode(), Boolean.TRUE));

        // 2) IG 450+ rotating 4-letter base64 share ID stripping (preserves real 4-letter params like page)
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.SANITIZE_SHARE_LINKS, true);
        assertTrue(InstagramPrivacyAndDmHelpers.isRotatingShareId("xqrp", "YWJjZGVmZ2gxMjM0")); // "abcdefgh1234"
        assertFalse(InstagramPrivacyAndDmHelpers.isRotatingShareId("page", "YWJjZGVmZ2gxMjM0")); // allowlisted real param
        String cleanedRot = InstagramPrivacyAndDmHelpers.cleanLinkText(
                "https://www.instagram.com/p/XYZ123/?xqrp=YWJjZGVmZ2gxMjM0&img_index=3&igsh=ABC");
        assertEquals("https://www.instagram.com/p/XYZ123/?img_index=3", cleanedRot);
        assertTrue(InstagramSettings.getLinksCleanedCount() >= 1L);

        // 3) KeepInChat view_mode rewrite + disk cache restore
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.MAKE_EPHEMERAL_PERMANENT, true);
        Object fakeVisual = new Object();
        assertEquals("permanent", InstagramPrivacyAndDmHelpers.rewriteVisualMediaViewMode("once", fakeVisual));
        assertTrue(InstagramPrivacyAndDmHelpers.isVisualMediaKept(fakeVisual));
        assertEquals("once", InstagramPrivacyAndDmHelpers.restoreStoredViewMode("permanent", fakeVisual));

        // 4) One-sided PresenceStatus ACTIVE -> IDLE spoof
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.GHOST_ONLINE_STATUS, true);
        assertEquals(FakePresence.IDLE, InstagramPrivacyAndDmHelpers.spoofPresenceStatus(FakePresence.ACTIVE));

        // 5) Edits header label filter & Direct Inbox TRAY filter
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_MADE_WITH_EDITS, true);
        java.util.List<?> filteredLabels = InstagramNetworkAndFeedHelpers.filterEditsHeaderLabels(
                java.util.Arrays.asList(FakeHeaderLabel.MUSIC_ATTRIBUTION, FakeHeaderLabel.BASEL_ATTRIBUTION, FakeHeaderLabel.BASEL_TEMPLATE));
        assertEquals(1, filteredLabels.size());
        assertEquals(FakeHeaderLabel.MUSIC_ATTRIBUTION, filteredLabels.get(0));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_NOTES_TRAY, true);
        Object[] filteredSecs = InstagramPrivacyAndDmHelpers.filterInboxSections(
                new FakeInboxSection[]{FakeInboxSection.HEADER, FakeInboxSection.TRAY, FakeInboxSection.THREADS});
        assertEquals(2, filteredSecs.length);

        // 6) AMOLED dark color & Accent Color Studio alpha-preserving replacement
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.AMOLED_PURE_BLACK, true);
        assertEquals(0xFF000000, InstagramAppearanceAndSystemHelpers.filterAmoledColor(0xFF0C1014));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.ACCENT_COLOR_STUDIO, true);
        assertTrue(InstagramSettings.setAccentHex("#22D3EE"));
        assertEquals(0x8022D3EE, InstagramAppearanceAndSystemHelpers.tintAccentColor(0x800095F6));
        assertEquals(0xFF112233, InstagramAppearanceAndSystemHelpers.tintAccentColor(0xFF112233));

        // 7) Wave 2 playback/gesture/developer gates
        assertTrue(InstagramMediaAndCreationHelpers.isDeveloperOptionsUnlocked());
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.STOP_VIDEO_LOOPING, true);
        assertFalse(InstagramAppearanceAndSystemHelpers.filterVideoLooping(true));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.DISABLE_VIDEO_AUTOPLAY, true);
        assertFalse(InstagramAppearanceAndSystemHelpers.filterVideoAutoplay(true));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.STOP_STORY_AUTO_ADVANCE, true);
        assertTrue(InstagramAppearanceAndSystemHelpers.shouldHoldStoryAdvance());
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.DISABLE_DOUBLE_TAP_LIKE, true);
        assertTrue(InstagramAppearanceAndSystemHelpers.shouldBlockDoubleTapLike());
        assertNull(InstagramAppearanceAndSystemHelpers.filterDoubleTapAction(new Object()));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.DONT_SAVE_RECENT_SEARCHES, true);
        assertTrue(InstagramNetworkAndFeedHelpers.shouldSkipRecentSearchSave());
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.GHOST_LIVE, true);
        assertTrue(InstagramPrivacyAndDmHelpers.shouldHoldLiveHeartbeat("12345"));
    }

    private static final class MutableHashVisualMedia {
        String viewMode = "once";
        int extraField = 0;

        @Override
        public int hashCode() {
            return viewMode.hashCode() * 31 + extraField;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof MutableHashVisualMedia)) return false;
            MutableHashVisualMedia other = (MutableHashVisualMedia) o;
            return extraField == other.extraField && viewMode.equals(other.viewMode);
        }
    }

    @Test
    public void wave2AdversarialSecurityAndBytecodeRegressionGuards() {
        // 1) CUSTOM_SHARING_DOMAIN + OPEN_LINKS_EXTERNALLY must NEVER leak /accounts/login or /challenge/ to custom domain
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.OPEN_LINKS_EXTERNALLY, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.CUSTOM_SHARING_DOMAIN, true);
        InstagramSettings.setCustomShareDomain("kkinstagram.com");
        String authUrl = "https://www.instagram.com/accounts/login/?next=%2Fchallenge%2F&token=abc";
        assertEquals(authUrl, InstagramPrivacyAndDmHelpers.unwrapAndValidateExternalUrl(authUrl));
        assertEquals(authUrl, InstagramPrivacyAndDmHelpers.cleanLinkText(authUrl));

        // 2) 3-hop open redirector chain must be rejected cleanly
        String threeHop = "https://l.instagram.com/?u=https%3A%2F%2Fl.instagram.com%2F%3Fu%3Dhttps%253A%252F%252Fl.instagram.com%252F%253Fu%253Dhttps%25253A%25252F%25252Fevil.tld";
        assertNull(InstagramPrivacyAndDmHelpers.unwrapAndValidateExternalUrl(threeHop));

        // 3) Strict Meta CDN allowlist rejects l.instagram.com open redirector, non-443 ports, and userinfo
        assertFalse(InstagramMediaAndCreationHelpers.isAllowedMetaCdnUrl("https://l.instagram.com/?u=https%3A%2F%2Fevil.tld"));
        assertFalse(InstagramMediaAndCreationHelpers.isAllowedMetaCdnUrl("https://www.instagram.com/accounts/login/"));
        assertFalse(InstagramMediaAndCreationHelpers.isAllowedMetaCdnUrl("https://scontent.cdninstagram.com:8443/a.jpg"));
        assertFalse(InstagramMediaAndCreationHelpers.isAllowedMetaCdnUrl("https://evil@scontent.cdninstagram.com/a.jpg"));
        assertTrue(InstagramMediaAndCreationHelpers.isAllowedMetaCdnUrl("https://scontent-sjc3-1.cdninstagram.com/v/photo.jpg"));

        // 4) Scoped tracking param stripping preserves YouTube ?t=, WordPress ?s=, GitLab ?ref= while stripping x.com ?s=&t=
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.SANITIZE_SHARE_LINKS, true);
        assertEquals("https://youtu.be/dQw4w9WgXcQ?t=120",
                InstagramPrivacyAndDmHelpers.sanitizeSingleUrl("https://youtu.be/dQw4w9WgXcQ?t=120&si=TRACK99", true, false));
        assertEquals("https://blog.example.com/?s=android",
                InstagramPrivacyAndDmHelpers.sanitizeSingleUrl("https://blog.example.com/?s=android&utm_source=ig", true, false));
        assertEquals("https://gitlab.example.com/repo?ref=v2",
                InstagramPrivacyAndDmHelpers.sanitizeSingleUrl("https://gitlab.example.com/repo?ref=v2&fbclid=ZZZ", true, false));
        assertEquals("https://x.com/user/status/123",
                InstagramPrivacyAndDmHelpers.sanitizeSingleUrl("https://x.com/user/status/123?s=20&t=abc", true, false));

        // 5) KeepInChat weak-identity map survives Kotlin data-class hashCode() mutation mid-deserialization
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.MAKE_EPHEMERAL_PERMANENT, true);
        MutableHashVisualMedia vm = new MutableHashVisualMedia();
        assertEquals("permanent", InstagramPrivacyAndDmHelpers.rewriteVisualMediaViewMode("once", vm));
        vm.viewMode = "permanent";
        vm.extraField = 9999; // Mutates hashCode() after insertion!
        assertTrue(InstagramPrivacyAndDmHelpers.isVisualMediaKept(vm));
        assertEquals("once", InstagramPrivacyAndDmHelpers.restoreStoredViewMode("permanent", vm));

        // 6) ExifInterface sensitive tag filter strips GPS/camera tags while preserving Orientation
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.STRIP_UPLOAD_EXIF_GPS, true);
        assertNull(InstagramMediaAndCreationHelpers.filterExifValue("GPSLatitude", "10.762622"));
        assertNull(InstagramMediaAndCreationHelpers.filterExifValue("Make", "Xiaomi"));
        assertEquals("6", InstagramMediaAndCreationHelpers.filterExifValue("Orientation", "6"));

        // 7) Interaction Guards boolean signatures & un-armed follow-review sheet refusal
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.CONFIRM_BEFORE_FOLLOW, true);
        assertFalse(InstagramInteractionGuards.skipFollowReviewSheet(new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface d, int which) {
            }
        }));
        assertFalse(InstagramInteractionGuards.holdCall(null, null, null, null, true));
        assertFalse(InstagramInteractionGuards.holdReelLike(null, null, null, null, null, null, null, null, null, null, true, false));
    }

    @Test
    public void appLockGraceIsExcludedFromBackupAndEnforcedFailClosed() {
        InstagramSettings.markApplied(InstagramPatchFeature.APP_BIOMETRIC_LOCK.id);
        assertTrue(InstagramSettings.setPin("1234"));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.APP_BIOMETRIC_LOCK, true);
        InstagramSettings.setAppLockGraceSeconds(15);

        String poison = "{\"schema\":\"zaxor-instagram-settings\",\"version\":1,\"settings\":{"
                + "\"ig_app_lock_grace_sec\":3600,\"ig_app_biometric_lock\":false}}";
        InstagramSettings.importJson(poison);
        assertEquals("App Lock grace must NOT be overwritten by backup JSON", 15, InstagramSettings.getAppLockGraceSeconds());
        assertTrue(InstagramSettings.isAppLockEnforced());

        InstagramSettings.lockNow();
        assertFalse(InstagramSettings.isCurrentlyUnlocked());
        assertTrue(InstagramSettings.verifyPin("1234"));
        assertTrue(InstagramSettings.isCurrentlyUnlocked());

        // Wave F: exportJson must NOT serialize ig_app_lock_grace_sec
        String exported = InstagramSettings.exportJson();
        assertFalse("exportJson must not include ig_app_lock_grace_sec",
                exported.contains("ig_app_lock_grace_sec"));
    }

    @Test
    public void wave3ForensicRemediationRegressionTests() {
        // 1) Tap-to-play scroll-vs-tap discrimination: drag (>24px) & long press (>350ms) NEVER arm autoplay!
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.DISABLE_VIDEO_AUTOPLAY, true);
        InstagramAppearanceAndSystemHelpers.resetTouchStateForTests();
        long t0 = System.currentTimeMillis();
        // Scroll / fling
        InstagramAppearanceAndSystemHelpers.onTouchCoords(android.view.MotionEvent.ACTION_DOWN, 100f, 500f, t0);
        InstagramAppearanceAndSystemHelpers.onTouchCoords(android.view.MotionEvent.ACTION_MOVE, 100f, 380f, t0 + 40L);
        InstagramAppearanceAndSystemHelpers.onTouchCoords(android.view.MotionEvent.ACTION_UP, 100f, 200f, t0 + 90L);
        assertTrue("Scroll/fling must NOT arm tap-to-play",
                InstagramAppearanceAndSystemHelpers.shouldHoldAutoplayStart("auto"));
        // Long press (>350ms)
        InstagramAppearanceAndSystemHelpers.onTouchCoords(android.view.MotionEvent.ACTION_DOWN, 100f, 500f, t0 + 100L);
        InstagramAppearanceAndSystemHelpers.onTouchCoords(android.view.MotionEvent.ACTION_UP, 102f, 501f, t0 + 600L);
        assertTrue("Long press must NOT arm tap-to-play",
                InstagramAppearanceAndSystemHelpers.shouldHoldAutoplayStart("auto"));
        // Stationary short tap (<24px, <350ms)
        long tapNow = System.currentTimeMillis();
        InstagramAppearanceAndSystemHelpers.onTouchCoords(android.view.MotionEvent.ACTION_DOWN, 200f, 400f, tapNow);
        InstagramAppearanceAndSystemHelpers.onTouchCoords(android.view.MotionEvent.ACTION_UP, 204f, 403f, tapNow + 60L);
        assertFalse("Crisp stationary tap MUST allow playback start",
                InstagramAppearanceAndSystemHelpers.shouldHoldAutoplayStart("auto"));

        // 2) Keep-screen-on: Master Pause restores stock passthrough, explicit OFF clears wake, ON preserves playback wake
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.KEEP_SCREEN_ON_VIDEO, true);
        assertTrue(InstagramAppearanceAndSystemHelpers.resolveKeepScreenOn(true));
        assertFalse(InstagramAppearanceAndSystemHelpers.resolveKeepScreenOn(false));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.KEEP_SCREEN_ON_VIDEO, false);
        assertFalse(InstagramAppearanceAndSystemHelpers.resolveKeepScreenOn(true));
        InstagramSettings.setMasterPaused(true);
        assertTrue("Master Pause MUST pass through stock keepOn=true untouched",
                InstagramAppearanceAndSystemHelpers.resolveKeepScreenOn(true));
        InstagramSettings.setMasterPaused(false);

        // 3) MARK_READ_AFTER_REPLY single-use mutation->Tigon permit blocks unrelated threads from leaking seen receipts!
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.GHOST_DM_SEEN, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.MARK_READ_AFTER_REPLY, true);
        assertTrue(InstagramPrivacyAndDmHelpers.isDmSeenHidden());
        assertTrue(InstagramPrivacyAndDmHelpers.isDmSeenHiddenForNetwork());
        InstagramPrivacyAndDmHelpers.onDmReplySent();
        assertFalse("Mutation layer consumes single reply permit",
                InstagramPrivacyAndDmHelpers.isDmSeenHidden());
        assertTrue("Second unrelated mutation inside 1500ms MUST be blocked",
                InstagramPrivacyAndDmHelpers.isDmSeenHidden());
        assertFalse("Paired Tigon request for the replied thread passes once",
                InstagramPrivacyAndDmHelpers.isDmSeenHiddenForNetwork());
        assertTrue("Second Tigon request for another thread MUST be blocked",
                InstagramPrivacyAndDmHelpers.isDmSeenHiddenForNetwork());

        // 4) GHOST_DM_VISUAL_MEDIA and MAKE_EPHEMERAL_PERMANENT are strictly decoupled across BOTH mutation & Tigon layers
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.GHOST_DM_VISUAL_MEDIA, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.MAKE_EPHEMERAL_PERMANENT, false);
        assertTrue(InstagramPrivacyAndDmHelpers.isVisualSeenHidden());
        assertTrue(InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/direct_v2/visual_threads/123/item_seen/"));
        assertEquals("GHOST_DM_VISUAL_MEDIA alone must NOT rewrite view_mode to permanent",
                "once", InstagramPrivacyAndDmHelpers.rewriteVisualMediaViewMode("once", new Object()));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.GHOST_DM_VISUAL_MEDIA, false);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.MAKE_EPHEMERAL_PERMANENT, true);
        assertFalse("MAKE_EPHEMERAL_PERMANENT alone must NOT block visual seen receipts",
                InstagramPrivacyAndDmHelpers.isVisualSeenHidden());
        assertFalse("MAKE_EPHEMERAL_PERMANENT alone must NOT block item_seen at Tigon",
                InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/direct_v2/visual_threads/123/item_seen/"));
        assertEquals("permanent", InstagramPrivacyAndDmHelpers.rewriteVisualMediaViewMode("once", new Object()));

        // 4b) Story mention username sanitizer blocks path traversal & reserved Instagram routes
        assertTrue(InstagramMediaAndCreationHelpers.isSafeInstagramUsername("kaze.lab_01"));
        assertFalse(InstagramMediaAndCreationHelpers.isSafeInstagramUsername(".."));
        assertFalse(InstagramMediaAndCreationHelpers.isSafeInstagramUsername("a..b"));
        assertFalse(InstagramMediaAndCreationHelpers.isSafeInstagramUsername("accounts"));
        assertFalse(InstagramMediaAndCreationHelpers.isSafeInstagramUsername("challenge"));
        assertFalse(InstagramMediaAndCreationHelpers.isSafeInstagramUsername("user?next=evil"));

        // 4c) Opt-in Strong Biometrics setting defaults OFF & is excluded from JSON backup import
        assertFalse(InstagramSettings.isAppLockBiometricsAllowed());
        InstagramSettings.importJson("{\"schema\":\"zaxor-instagram-settings\",\"version\":1,\"settings\":{\"ig_app_lock_allow_biometrics\":true}}");
        assertFalse("Opt-in biometrics flag must NEVER be enabled by JSON import",
                InstagramSettings.isAppLockBiometricsAllowed());

        // 5) DM inbox & search suggestions filters
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_DM_SUGGESTED_ACCOUNTS, true);
        assertTrue(InstagramPrivacyAndDmHelpers.filterInboxSuggestedUnits(
                java.util.Arrays.asList("acct1", "acct2")).isEmpty());
        assertTrue(InstagramPrivacyAndDmHelpers.filterDmSearchSuggestions(
                java.util.Arrays.asList("s1", "s2")).isEmpty());
        java.util.List<String> keptSections = new java.util.ArrayList<>(
                java.util.Arrays.asList("SUGGESTED", "RECENT_QUERIES", "DIRECT_THREADS"));
        InstagramPrivacyAndDmHelpers.filterDmSearchSections(keptSections);
        assertEquals(2, keptSections.size());
        assertFalse(keptSections.contains("SUGGESTED"));
        assertTrue(keptSections.contains("RECENT_QUERIES"));
        assertTrue(keptSections.contains("DIRECT_THREADS"));

        // 6) Stop Swipe to Create logic (blocks finger swipe toward camera, allows + tap, swipe-back & NaN)
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.STOP_SWIPE_TO_CREATE, true);
        assertEquals(1, InstagramAppearanceAndSystemHelpers.isSwipeToCreateBlocked());
        assertEquals(1, InstagramAppearanceAndSystemHelpers.shouldHoldSwipeToCreate(-0.2f, 0f, "swipe"));
        assertEquals(1, InstagramAppearanceAndSystemHelpers.shouldHoldSwipeToCreate(-1f, 0.1f, "swipe"));
        assertEquals(0, InstagramAppearanceAndSystemHelpers.shouldHoldSwipeToCreate(-1f, 0f, "camera_button"));
        assertEquals(0, InstagramAppearanceAndSystemHelpers.shouldHoldSwipeToCreate(-0.5f, -0.8f, "swipe"));
        assertEquals(0, InstagramAppearanceAndSystemHelpers.shouldHoldSwipeToCreate(Float.NaN, 0f, "swipe"));
        assertEquals(0, InstagramAppearanceAndSystemHelpers.shouldHoldSwipeToCreate(0.3f, 0f, "swipe"));

        // 7) Show If a Profile Follows You localized labels
        InstagramSettings.setLanguage("en");
        assertEquals("Follows you", InstagramAppearanceAndSystemHelpers.computeFriendshipLabel(Boolean.TRUE, Boolean.FALSE));
        assertEquals("Mutual", InstagramAppearanceAndSystemHelpers.computeFriendshipLabel(Boolean.TRUE, Boolean.TRUE));
        assertEquals("Doesn't follow you", InstagramAppearanceAndSystemHelpers.computeFriendshipLabel(Boolean.FALSE, Boolean.TRUE));
        assertNull(InstagramAppearanceAndSystemHelpers.computeFriendshipLabel(null, Boolean.TRUE));

        // 8) Custom Home Header sanitizer (strips control chars & caps at 30 chars)
        assertEquals("KazeLAB X0R", InstagramAppearanceAndSystemHelpers.cleanHomeHeaderText("  KazeLAB\n\t X0R \u200B "));
        assertEquals(30, InstagramAppearanceAndSystemHelpers.cleanHomeHeaderText(
                "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789").length());

        // 9) Passive Follower Tracker persisted snapshot stays out of JSON backup
        InstagramMediaAndCreationHelpers.resetFollowersForTests();
        InstagramSettings.setFollowerBaselineJson("[\"alice\",\"bob\"]");
        InstagramSettings.setFollowerUnfollowersJson("[\"charlie\"]");
        assertEquals("[\"alice\",\"bob\"]", InstagramSettings.getFollowerBaselineJson());
        assertEquals("[\"charlie\"]", InstagramSettings.getFollowerUnfollowersJson());
        String exported = InstagramSettings.exportJson();
        assertFalse("Local follower snapshot must NOT leak into exported config JSON",
                exported.contains("ig_local_follower"));

        // 10) Reels page filter skips user-opened DM/profile modules & never empties a page
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_PAID_PARTNERSHIPS, true);
        java.util.List<Object> dmReels = new java.util.ArrayList<>();
        dmReels.add("r1");
        assertSame(dmReels, InstagramNetworkAndFeedHelpers.filterReelsPage(dmReels, "direct_thread"));
        assertSame(dmReels, InstagramNetworkAndFeedHelpers.filterReelsPage(dmReels, "clips_profile"));

        // 11) Wave G: Strict zero-DNS RFC ProxySelector loopback bypass & Light/Dark Liquid Glass adaptation
        assertTrue(InstagramRuntime.isLoopbackHost("127.0.0.1"));
        assertTrue(InstagramRuntime.isLoopbackHost("127.0.1.1"));
        assertTrue(InstagramRuntime.isLoopbackHost("127.255.255.254"));
        assertTrue(InstagramRuntime.isLoopbackHost("localhost"));
        assertTrue(InstagramRuntime.isLoopbackHost("localhost."));
        assertTrue(InstagramRuntime.isLoopbackHost("api.localhost"));
        assertTrue(InstagramRuntime.isLoopbackHost("api.localhost."));
        assertTrue(InstagramRuntime.isLoopbackHost("::1"));
        assertTrue(InstagramRuntime.isLoopbackHost("[::1]"));
        assertTrue(InstagramRuntime.isLoopbackHost("0:0:0:0:0:0:0:1"));
        assertTrue(InstagramRuntime.isLoopbackHost("::0001"));
        assertTrue(InstagramRuntime.isLoopbackHost("0::1"));
        assertTrue(InstagramRuntime.isLoopbackHost("::1%lo"));
        assertTrue(InstagramRuntime.isLoopbackHost("::ffff:127.0.0.1"));
        assertTrue(InstagramRuntime.isLoopbackHost("[::ffff:127.0.0.1]"));
        assertTrue(InstagramRuntime.isLoopbackHost("::ffff:7f00:0001"));
        assertTrue(InstagramRuntime.isLoopbackHost("::ffff:127.1.2.3%eth0"));
        assertFalse("Public 127.* domain must NEVER bypass proxy", InstagramRuntime.isLoopbackHost("127.evil.com"));
        assertFalse("nip.io 127.0.0.1 domain must NEVER bypass proxy", InstagramRuntime.isLoopbackHost("127.0.0.1.nip.io"));
        assertFalse("Invalid IPv4 octet must NEVER bypass proxy", InstagramRuntime.isLoopbackHost("127.999.0.1"));
        assertFalse(InstagramRuntime.isLoopbackHost(".localhost"));
        assertFalse(InstagramRuntime.isLoopbackHost("localhost.."));
        assertFalse(InstagramRuntime.isLoopbackHost("::ffff:8.8.8.8"));
        assertFalse(InstagramRuntime.isLoopbackHost("::2"));
        assertFalse(InstagramRuntime.isLoopbackHost("i.instagram.com"));
        int[] darkGlass = InstagramAppearanceAndSystemHelpers.resolveLiquidGlassColors(true);
        int[] lightGlass = InstagramAppearanceAndSystemHelpers.resolveLiquidGlassColors(false);
        assertEquals(0xD60C1220, darkGlass[0]);
        assertEquals(0xDCF5F7FC, lightGlass[0]);
        assertNotEquals(darkGlass[0], lightGlass[0]);
    }

    @Test
    public void waveJStoryZoomPlayStoryNameRoomProfileSuggestedAndSettingsHideWork() {
        // 1) Keep stories playing while zooming (HushGram parity): plain pinch keeps playing, long-press stays paused
        InstagramAppearanceAndSystemHelpers.resetStoryZoomForTests();
        InstagramAppearanceAndSystemHelpers.resetTouchStateForTests();
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.KEEP_STORIES_PLAYING_ON_ZOOM, false);
        assertFalse(InstagramAppearanceAndSystemHelpers.shouldKeepStoryPlayingOnZoom());

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.KEEP_STORIES_PLAYING_ON_ZOOM, true);
        // Real runtime bytecode call order while fingers are down:
        // ACTION_DOWN -> pause("tapped") -> shouldKeepStoryPlayingOnZoom() -> onStoryViewerResumed() -> filterStoryZoomDragging(1) -> onStoryPinchResumed()
        long now = System.currentTimeMillis();
        InstagramAppearanceAndSystemHelpers.onTouchCoords(android.view.MotionEvent.ACTION_DOWN, 100f, 100f, now);
        InstagramAppearanceAndSystemHelpers.onStoryViewerPaused("tapped");
        assertTrue(InstagramAppearanceAndSystemHelpers.shouldKeepStoryPlayingOnZoom());
        InstagramAppearanceAndSystemHelpers.onStoryViewerResumed();
        assertEquals(0, InstagramAppearanceAndSystemHelpers.filterStoryZoomDragging(1));
        InstagramAppearanceAndSystemHelpers.onStoryPinchResumed();

        // Subsequent drag check while finger is still down returns 1 (one-shot resume deadline consumed);
        // after fingers lift (ACTION_UP), stuck drag check yields 0 until next finger down
        assertEquals(1, InstagramAppearanceAndSystemHelpers.filterStoryZoomDragging(1));
        InstagramAppearanceAndSystemHelpers.onTouchCoords(android.view.MotionEvent.ACTION_UP, 100f, 100f, now + 40L);
        assertEquals(0, InstagramAppearanceAndSystemHelpers.filterStoryZoomDragging(1));

        // Long-press pause leaves story paused on pinch
        InstagramAppearanceAndSystemHelpers.onStoryViewerResumed();
        InstagramAppearanceAndSystemHelpers.onStoryViewerPaused("long_pressed");
        assertFalse(InstagramAppearanceAndSystemHelpers.shouldKeepStoryPlayingOnZoom());

        // Held-still tap (>= longPressTimeout) also leaves story paused on pinch
        InstagramAppearanceAndSystemHelpers.onStoryViewerResumed();
        InstagramAppearanceAndSystemHelpers.setStoryZoomTappedAtForTests(0L);
        assertFalse(InstagramAppearanceAndSystemHelpers.shouldKeepStoryPlayingOnZoom());

        // 2) StoryNameRoom narrow-screen compact threshold (< 200dp)
        assertTrue(InstagramMediaAndCreationHelpers.shouldCompactStoryHeaderPill(480, 3.0f));  // 160dp < 200dp
        assertFalse(InstagramMediaAndCreationHelpers.shouldCompactStoryHeaderPill(660, 3.0f)); // 220dp >= 200dp
        assertFalse(InstagramMediaAndCreationHelpers.shouldCompactStoryHeaderPill(0, 3.0f));

        // 3) Hide suggested accounts on profiles (decoupled from Explore)
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_EXPLORE_GRID, false);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_PROFILE_SUGGESTED_ACCOUNTS, false);
        assertTrue(InstagramNetworkAndFeedHelpers.shouldKeepProfileSuggestedAccounts());
        assertFalse(InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/discover/chaining/"));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_PROFILE_SUGGESTED_ACCOUNTS, true);
        assertFalse(InstagramNetworkAndFeedHelpers.shouldKeepProfileSuggestedAccounts());
        assertTrue(InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/discover/chaining/"));
        assertFalse("Must NOT block Explore grid when only profile chaining is hidden",
                InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/discover/topical_explore/"));

        // 4) Liquid Glass Settings-screen hide state (jellyfinsta 3.13.4 parity)
        InstagramAppearanceAndSystemHelpers.clearSettingsTrackingForTests();
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.LIQUID_GLASS_TAB_BAR, true);
        android.app.Activity fakeAct = new android.app.Activity();
        Object profileTab = new Object();
        Object homeTab = new Object();
        Object settingsFrag = new Object();
        assertFalse(InstagramAppearanceAndSystemHelpers.isSettingsScreenHidingTabBar(fakeAct));
        InstagramAppearanceAndSystemHelpers.onSettingsScreenOpened(settingsFrag, profileTab, fakeAct);
        assertTrue(InstagramAppearanceAndSystemHelpers.isSettingsScreenHidingTabBar(fakeAct));
        InstagramAppearanceAndSystemHelpers.onTabHostResumed(homeTab, fakeAct);
        assertFalse(InstagramAppearanceAndSystemHelpers.isSettingsScreenHidingTabBar(fakeAct));
        InstagramAppearanceAndSystemHelpers.onTabHostResumed(profileTab, fakeAct);
        assertTrue(InstagramAppearanceAndSystemHelpers.isSettingsScreenHidingTabBar(fakeAct));
        InstagramAppearanceAndSystemHelpers.onSettingsScreenDestroyed(settingsFrag);
        assertFalse(InstagramAppearanceAndSystemHelpers.isSettingsScreenHidingTabBar(fakeAct));
    }

    @Test
    public void wave4ParitySupersetHelpersWorkAndRespectMasterPauseAndSafeMode() {
        // 1) Start on x86 devices (fail-closed when appAbiFolder is null/x86; true only for arm-on-x86+arm)
        assertFalse(InstagramAppearanceAndSystemHelpers.isTranslatedArmOnX86("arm64", new String[]{"arm64-v8a", "armeabi-v7a"}));
        assertTrue(InstagramAppearanceAndSystemHelpers.isTranslatedArmOnX86("arm64", new String[]{"x86_64", "x86", "arm64-v8a"}));
        assertFalse(InstagramAppearanceAndSystemHelpers.isTranslatedArmOnX86("x86_64", new String[]{"x86_64", "x86", "arm64-v8a"}));
        assertFalse(InstagramAppearanceAndSystemHelpers.isTranslatedArmOnX86(null, new String[]{"x86_64", "arm64-v8a"}));
        assertFalse(InstagramAppearanceAndSystemHelpers.isTranslatedArmOnX86("arm64", new String[]{"x86_64", "x86"}));
        assertFalse(InstagramAppearanceAndSystemHelpers.isTranslatedArmOnX86(null, null));
        assertFalse(InstagramAppearanceAndSystemHelpers.isTranslatedArmOnX86("arm64", new String[0]));

        // 2) Glass over videos (TextureView) toggle
        assertFalse(InstagramAppearanceAndSystemHelpers.shouldForceVideoTextureView());
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.VIDEO_TEXTURE_GLASS, true);
        assertTrue(InstagramAppearanceAndSystemHelpers.shouldForceVideoTextureView());

        // 3) Ask for VP9 instead of AV1 preserves runtime value types and null
        assertEquals(Boolean.TRUE, InstagramMediaAndCreationHelpers.filterHardwareAv1Support(Boolean.TRUE));
        assertNull(InstagramMediaAndCreationHelpers.filterHardwareAv1Support(null));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.PREFER_VP9_OVER_AV1, true);
        assertEquals(Boolean.FALSE, InstagramMediaAndCreationHelpers.filterHardwareAv1Support(Boolean.TRUE));
        assertEquals("false", InstagramMediaAndCreationHelpers.filterHardwareAv1Support("true"));
        assertEquals("0", InstagramMediaAndCreationHelpers.filterHardwareAv1Support("1"));
        assertEquals(Integer.valueOf(0), InstagramMediaAndCreationHelpers.filterHardwareAv1Support(Integer.valueOf(1)));
        assertEquals(Long.valueOf(0L), InstagramMediaAndCreationHelpers.filterHardwareAv1Support(Long.valueOf(1L)));
        assertEquals("unknown", InstagramMediaAndCreationHelpers.filterHardwareAv1Support("unknown"));
        assertNull(InstagramMediaAndCreationHelpers.filterHardwareAv1Support(null));

        // 4) Keep photo locations from Instagram + ghost counter increments
        long ghostBefore = InstagramSettings.getGhostBlockedCount();
        assertNull(InstagramPrivacyAndDmHelpers.filterMediaStoreRequireOriginal(null));
        assertFalse(InstagramPrivacyAndDmHelpers.shouldHideGalleryItemLocation());
        assertFalse(InstagramPrivacyAndDmHelpers.shouldHideExifLocation());
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_GALLERY_LOCATIONS, true);
        assertTrue(InstagramPrivacyAndDmHelpers.shouldHideGalleryItemLocation());
        assertTrue(InstagramPrivacyAndDmHelpers.shouldHideExifLocation());
        assertEquals(ghostBefore + 2L, InstagramSettings.getGhostBlockedCount());

        // 5) Don't report Blend visits (preserves originalFlag=1 when disabled; only counts when flipped)
        assertFalse(InstagramPrivacyAndDmHelpers.shouldHideBlendVisitFlag(0));
        assertTrue(InstagramPrivacyAndDmHelpers.shouldHideBlendVisitFlag(1));
        assertFalse(InstagramPrivacyAndDmHelpers.shouldSkipBlendVisitTime());
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.GHOST_BLEND_VISITS, true);
        long ghostBlendBefore = InstagramSettings.getGhostBlockedCount();
        assertTrue(InstagramPrivacyAndDmHelpers.shouldHideBlendVisitFlag(1));
        assertEquals("Already-quiet flag must not double-count", ghostBlendBefore, InstagramSettings.getGhostBlockedCount());
        assertTrue(InstagramPrivacyAndDmHelpers.shouldHideBlendVisitFlag(0));
        assertTrue(InstagramPrivacyAndDmHelpers.shouldSkipBlendVisitTime());
        assertEquals(ghostBlendBefore + 2L, InstagramSettings.getGhostBlockedCount());

        // 6) Remove empty space under bottom bar (incl. 0 and negative heights)
        assertEquals(126, InstagramAppearanceAndSystemHelpers.filterGuessedNavBarHeight(126));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.REMOVE_BOTTOM_SPACE, true);
        assertEquals(0, InstagramAppearanceAndSystemHelpers.filterGuessedNavBarHeight(126));
        assertEquals(0, InstagramAppearanceAndSystemHelpers.filterGuessedNavBarHeight(0));
        assertEquals(-1, InstagramAppearanceAndSystemHelpers.filterGuessedNavBarHeight(-1));

        // 7) Skip collections tray on Save
        assertFalse(InstagramNetworkAndFeedHelpers.shouldSkipCollectionsTray());
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.SKIP_COLLECTIONS_TRAY, true);
        assertTrue(InstagramNetworkAndFeedHelpers.shouldSkipCollectionsTray());

        // 8) Keep your place in Home (incl. null & same-reference boundaries)
        Integer reload = Integer.valueOf(2);
        Integer none = Integer.valueOf(0);
        assertEquals(45_000L, InstagramNetworkAndFeedHelpers.filterHomeTimeAway(45_000L));
        assertSame(reload, InstagramNetworkAndFeedHelpers.filterHomeReloadDecision(reload, none));
        assertSame(none, InstagramNetworkAndFeedHelpers.filterHomeReloadDecision(none, none));
        assertFalse(InstagramNetworkAndFeedHelpers.shouldSkipHomeBackgroundReload());
        assertFalse(InstagramNetworkAndFeedHelpers.shouldSkipHomeAppReset());
        assertEquals("PLAN", InstagramNetworkAndFeedHelpers.filterHomeAppResetPlan("PLAN"));
        assertNull(InstagramNetworkAndFeedHelpers.filterHomeAppResetPlan(null));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.KEEP_HOME_SCROLL_PLACE, true);
        assertEquals(0L, InstagramNetworkAndFeedHelpers.filterHomeTimeAway(45_000L));
        assertSame(none, InstagramNetworkAndFeedHelpers.filterHomeReloadDecision(reload, none));
        assertSame(none, InstagramNetworkAndFeedHelpers.filterHomeReloadDecision(none, none));
        assertTrue(InstagramNetworkAndFeedHelpers.shouldSkipHomeBackgroundReload());
        assertTrue(InstagramNetworkAndFeedHelpers.shouldSkipHomeAppReset());
        assertNull(InstagramNetworkAndFeedHelpers.filterHomeAppResetPlan("PLAN"));

        // 9) Master Pause cleanly pauses ALL 14 toggleable Wave 4 entry points
        assertTrue(InstagramSettings.setMasterPaused(true));
        assertFalse(InstagramAppearanceAndSystemHelpers.shouldForceVideoTextureView());
        assertEquals(Boolean.TRUE, InstagramMediaAndCreationHelpers.filterHardwareAv1Support(Boolean.TRUE));
        assertFalse(InstagramPrivacyAndDmHelpers.shouldHideGalleryItemLocation());
        assertFalse(InstagramPrivacyAndDmHelpers.shouldHideExifLocation());
        assertFalse(InstagramPrivacyAndDmHelpers.shouldHideBlendVisitFlag(0));
        assertFalse(InstagramPrivacyAndDmHelpers.shouldSkipBlendVisitTime());
        assertEquals(126, InstagramAppearanceAndSystemHelpers.filterGuessedNavBarHeight(126));
        assertFalse(InstagramNetworkAndFeedHelpers.shouldSkipCollectionsTray());
        assertEquals(45_000L, InstagramNetworkAndFeedHelpers.filterHomeTimeAway(45_000L));
        assertSame(reload, InstagramNetworkAndFeedHelpers.filterHomeReloadDecision(reload, none));
        assertFalse(InstagramNetworkAndFeedHelpers.shouldSkipHomeBackgroundReload());
        assertFalse(InstagramNetworkAndFeedHelpers.shouldSkipHomeAppReset());
        assertEquals("PLAN", InstagramNetworkAndFeedHelpers.filterHomeAppResetPlan("PLAN"));
        assertTrue(InstagramSettings.setMasterPaused(false));

        // 10) CrashGuard Safe Mode cleanly pauses Wave 4 toggleable helpers
        InstagramLogger.setSafeModeForTest(true);
        assertFalse(InstagramAppearanceAndSystemHelpers.shouldForceVideoTextureView());
        assertFalse(InstagramPrivacyAndDmHelpers.shouldHideGalleryItemLocation());
        assertFalse(InstagramPrivacyAndDmHelpers.shouldSkipBlendVisitTime());
        assertEquals(45_000L, InstagramNetworkAndFeedHelpers.filterHomeTimeAway(45_000L));
        InstagramLogger.clearSafeMode();
        assertTrue(InstagramAppearanceAndSystemHelpers.shouldForceVideoTextureView());

        // 11) Presets ("ghost" & "clean") enable their Wave 4 features
        InstagramSettings.resetForTests();
        for (InstagramPatchFeature f : InstagramPatchFeature.values()) {
            InstagramSettings.markApplied(f.id);
        }
        InstagramSettings.applyPreset("ghost");
        assertTrue(InstagramSettings.isFeatureEnabled(InstagramPatchFeature.HIDE_GALLERY_LOCATIONS));
        assertTrue(InstagramSettings.isFeatureEnabled(InstagramPatchFeature.GHOST_BLEND_VISITS));
        InstagramSettings.applyPreset("clean");
        assertTrue(InstagramSettings.isFeatureEnabled(InstagramPatchFeature.SKIP_COLLECTIONS_TRAY));
        assertTrue(InstagramSettings.isFeatureEnabled(InstagramPatchFeature.KEEP_HOME_SCROLL_PLACE));
    }

    private enum FakeTagKind { PEOPLE, FB_USER, PRODUCT }

    @Test
    public void waveMSupersetHooksLogicAndSafety() {
        // Default OFF features preserve stock behavior cleanly
        assertFalse(InstagramSupersetHooks.hideInstants());
        assertFalse(InstagramSupersetHooks.enableInboxTabs(0));
        assertTrue(InstagramSupersetHooks.enableInboxTabs(1));
        assertFalse(InstagramSupersetHooks.splitNotesRow(0));
        assertTrue(InstagramSupersetHooks.splitNotesStoriesOff(1));
        assertFalse(InstagramSupersetHooks.loopStoryFlag(0));
        assertEquals(400f, InstagramSupersetHooks.easeStoryStiffness(400f), 0.01f);
        assertEquals(0.7f, InstagramSupersetHooks.easeStoryDamping(0.7f), 0.01f);
        assertNull(InstagramSupersetHooks.storyExactTimeLabel(1700000000L));
        assertTrue(InstagramSupersetHooks.storyRelativeHeaderFlag(1));
        assertFalse(InstagramSupersetHooks.enableReelPinchZoom(0));
        assertTrue(InstagramSupersetHooks.keepReelsTopBarInPlace(1));
        assertEquals("2x", InstagramSupersetHooks.filterReelFastPlayLabel("2x"));
        assertFalse(InstagramSupersetHooks.hideActivityBubbles(0));
        assertFalse(InstagramSupersetHooks.disableProfileNotes(0));
        assertFalse(InstagramSupersetHooks.keepCommentKeyboardDown());
        assertEquals(0, InstagramSupersetHooks.backLeavesHome());
        assertFalse(InstagramSupersetHooks.hideFeedAudioIcon(0));
        assertFalse(InstagramSupersetHooks.hideCommentEmojiRow(0));

        // Default ON features (kindness reminder, plus upsell, setup popups) activate immediately
        assertEquals(0, InstagramSupersetHooks.filterKindnessMayShow(1));
        assertEquals(Integer.MAX_VALUE, InstagramSupersetHooks.filterKindnessTimesShown(0));
        assertEquals(Integer.MAX_VALUE, InstagramSupersetHooks.filterKindnessTimesShown(5));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_KINDNESS_REMINDER, false);
        assertEquals(5, InstagramSupersetHooks.filterKindnessTimesShown(5));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_KINDNESS_REMINDER, true);
        assertFalse(InstagramSupersetHooks.filterPlusOffer(1));
        assertTrue(InstagramSupersetHooks.hidePlusOfferBuilder());
        assertTrue(InstagramSupersetHooks.skipSetupPopup("com.bloks.www.bloks.ig.ndx.ci.entry.screen"));
        assertTrue(InstagramSupersetHooks.skipSetupPopup("com.bloks.www.bloks.ig.ndx.ls.entry.screen"));
        assertFalse(InstagramSupersetHooks.skipSetupPopup("com.bloks.www.bloks.other"));
        assertFalse(InstagramSupersetHooks.skipSetupPopup(null));

        // Turn ON opt-in Wave M hooks and verify exact semantics
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_INSTANTS, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.INBOX_TABS, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.SPLIT_NOTES_ROW, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.LOOP_STORY, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.SMOOTH_STORY_OPEN, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.SHOW_STORY_EXACT_TIME, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.PINCH_ZOOM_REELS, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.KEEP_REELS_TOP_BAR, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_REEL_FAST_PLAY_LABEL, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_ACTIVITY_BUBBLES, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_PROFILE_NOTES, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.OPEN_COMMENTS_NO_KEYBOARD, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.KEEP_HOME_TOP_BAR, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.BACK_LEAVES_HOME, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_FEED_AUDIO_ICON, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_COMMENT_EMOJI_ROW, true);

        assertTrue(InstagramSupersetHooks.hideInstants());
        assertTrue(InstagramSupersetHooks.enableInboxTabs(0));
        assertTrue(InstagramSupersetHooks.splitNotesRow(0));
        assertFalse(InstagramSupersetHooks.splitNotesStoriesOff(1));
        assertTrue(InstagramSupersetHooks.loopStoryFlag(0));
        assertEquals(250f, InstagramSupersetHooks.easeStoryStiffness(450f), 0.01f);
        assertEquals(180f, InstagramSupersetHooks.easeStoryStiffness(180f), 0.01f);
        assertEquals(1.0f, InstagramSupersetHooks.easeStoryDamping(0.65f), 0.01f);
        assertEquals(1.2f, InstagramSupersetHooks.easeStoryDamping(1.2f), 0.01f);
        assertFalse(InstagramSupersetHooks.storyRelativeHeaderFlag(1));
        assertNull(InstagramSupersetHooks.storyExactTimeLabel(0L));
        assertNull(InstagramSupersetHooks.storyExactTimeLabel(Long.MAX_VALUE));
        assertTrue(InstagramSupersetHooks.enableReelPinchZoom(0));
        assertFalse(InstagramSupersetHooks.keepReelsTopBarInPlace(1));
        assertNull(InstagramSupersetHooks.filterReelFastPlayLabel("2x"));
        assertTrue(InstagramSupersetHooks.hideActivityBubbles(0));
        assertTrue(InstagramSupersetHooks.disableProfileNotes(0));
        assertTrue(InstagramSupersetHooks.keepCommentKeyboardDown());
        java.util.List<?> kept = InstagramSupersetHooks.filterHomeSlidingViews(java.util.Collections.singletonList("x"));
        assertNotNull(kept);
        assertTrue(kept.isEmpty());
        assertEquals(-Float.MAX_VALUE, InstagramSupersetHooks.filterHomeSlideBy(kept, 12f), 0.01f);
        assertEquals(12f, InstagramSupersetHooks.filterHomeSlideBy(java.util.Collections.emptyList(), 12f), 0.01f);
        assertEquals(1, InstagramSupersetHooks.backLeavesHome());
        assertTrue(InstagramSupersetHooks.hideFeedAudioIcon(0));
        assertNull(InstagramSupersetHooks.filterFeedTagIndicator("badge", FakeTagKind.PEOPLE));
        assertNull(InstagramSupersetHooks.filterFeedTagIndicator("badge", FakeTagKind.FB_USER));
        assertEquals("badge", InstagramSupersetHooks.filterFeedTagIndicator("badge", FakeTagKind.PRODUCT));
        assertTrue(InstagramSupersetHooks.hideCommentEmojiRow(0));

        // Master Pause cleanly pauses all Wave M hooks
        assertTrue(InstagramSettings.setMasterPaused(true));
        assertFalse(InstagramSupersetHooks.hideInstants());
        assertFalse(InstagramSupersetHooks.enableInboxTabs(0));
        assertEquals(1, InstagramSupersetHooks.filterKindnessMayShow(1));
        assertTrue(InstagramSupersetHooks.filterPlusOffer(1));
        assertFalse(InstagramSupersetHooks.skipSetupPopup("com.bloks.www.bloks.ig.ndx.ci.entry.screen"));
        assertEquals(0, InstagramSupersetHooks.backLeavesHome());
        assertTrue(InstagramSettings.setMasterPaused(false));
    }

    @Test
    public void issue15SafeAppLabelAndGlobalThirtyEightLanguagePersistence() {
        // Issue #15 defense-in-depth: labelRes == 0 or null Context must NEVER throw Resources$NotFoundException.
        assertEquals("Instagram", InstagramAppearanceAndSystemHelpers.safeGetAppLabel(null, 0));
        assertEquals("Instagram", InstagramAppearanceAndSystemHelpers.safeGetAppLabel(null, 0x7f130001));

        // Aurora X0R v3.0: InstagramSettings persists all 38 global BCP-47 locales & RTL tags cleanly.
        assertTrue(InstagramSettings.setLanguage("ar"));
        assertEquals("ar", InstagramSettings.getLanguage());
        assertTrue(InstagramSettings.setLanguage("zh-TW"));
        assertEquals("zh-TW", InstagramSettings.getLanguage());
        assertTrue(InstagramSettings.setLanguage("pt_BR"));
        assertEquals("pt-BR", InstagramSettings.getLanguage());
        assertTrue(InstagramSettings.setLanguage("ja"));
        assertEquals("ja", InstagramSettings.getLanguage());
        assertTrue(InstagramSettings.setLanguage("auto"));
        assertEquals("auto", InstagramSettings.getLanguage());
        assertFalse(InstagramSettings.setLanguage("not-a-locale"));
    }

    @Test
    public void waveOSupersetAndOriginalInnovationsWork() {
        // 1) DM & Profile Wave O helpers
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.SEND_KEYBOARD_GIFS, true);
        assertFalse(InstagramWaveODmProfileHelpers.isUnsupportedGif(true));
        assertEquals("direct_v2/threads/broadcast/photo_attachment/",
                InstagramWaveODmProfileHelpers.rewriteGifEndpoint("direct_v2/threads/broadcast/animated_image_attachment/"));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.MANUAL_READ_AND_INBOX_TOOLS, true);
        assertEquals(60_000L, InstagramWaveODmProfileHelpers.activeNowTimeoutMs(300_000L));
        InstagramWaveODmProfileHelpers.markThreadManuallyRead("thread_42");
        assertTrue(InstagramWaveODmProfileHelpers.isPerChatSeenForcedRead("thread_42"));

        // 2) Feed & Comments Wave O helpers
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.START_HOME_ON_FOLLOWING, true);
        assertTrue(InstagramWaveOFeedCommentsHelpers.startOnFollowingFlag(0));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HOLD_FEED_VIDEO_2X, true);
        assertTrue(InstagramWaveOFeedCommentsHelpers.holdFeedVideo2xFlag(0));
        assertEquals(2.0, InstagramWaveOFeedCommentsHelpers.holdFeedVideo2xSpeed(1.0), 0.01);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.EXPAND_CAPTIONS, true);
        assertEquals(50, InstagramWaveOFeedCommentsHelpers.captionMaxLines(null, 2));
        assertFalse(InstagramWaveOFeedCommentsHelpers.formatEpochSeconds(1700000000L).isEmpty());

        // 3) Reels & Stories Wave O helpers
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.REEL_SEEK_BAR_ALWAYS, true);
        assertTrue(InstagramWaveOPlaybackStoriesHelpers.reelSeekBarFlag(0));
        assertEquals(0L, InstagramWaveOPlaybackStoriesHelpers.reelSeekBarMinDuration(15000L));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.DOUBLE_TAP_SKIP_REELS, true);
        assertEquals(10.0, InstagramWaveOPlaybackStoriesHelpers.doubleTapSkipSeconds(5.0), 0.01);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.CUSTOMIZE_STORY_RINGS_AND_BAR, true);
        assertEquals(85f, InstagramWaveOPlaybackStoriesHelpers.scaleStoryRingSize(100f), 0.1f);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.UPLOAD_FULL_QUALITY_VIDEO, true);
        assertEquals(98, InstagramWaveOPlaybackStoriesHelpers.uploadPhotoQuality(80));
        assertEquals(20_000_000, InstagramWaveOPlaybackStoriesHelpers.uploadVideoBitrate(null, 5_000_000));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.PAUSE_REELS_WATCH_HISTORY, true);
        assertTrue(InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/clips/write_seen_state/"));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.OPEN_REEL_LINKS_DIRECTLY, true);
        assertTrue(InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/discover/external_link_sharing_user_info/"));

        // 4) System & Original Innovations helpers
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.FORCE_PHONE_LAYOUT, true);
        assertFalse(InstagramWaveOSystemInnovationsHelpers.filterHingeSensor(true));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_HOME_FEED, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDDEN_HOME_BACK_EXIT, true);
        assertEquals(1, InstagramWaveOSystemInnovationsHelpers.adjustHiddenHomeBackDepth(
                java.util.Arrays.asList("HOME", "DM"), 2));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.SANITIZE_SHARE_LINKS, true);
        java.util.List<String> entities = InstagramWaveOSystemInnovationsHelpers.extractCaptionEntities(
                "Check https://example.com/?utm_source=ig&id=7 with @kazelab and #zaxor");
        assertTrue(entities.contains("https://example.com/?id=7"));
        assertTrue(entities.contains("@kazelab"));
        assertTrue(entities.contains("#zaxor"));
        String health = InstagramWaveOSystemInnovationsHelpers.buildLocalHookHealthReport();
        assertTrue(health.contains("301"));

        // 5) Wave P fresh upstream sync policy & ergonomics guards (incl. vanish/disappearing fail-closed)
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.SAVE_DM_CHAT_MEDIA_GUARD, true);
        assertTrue(InstagramWaveOSystemInnovationsHelpers.canSaveDirectChatMedia(false, false, false, 0L));
        assertFalse(InstagramWaveOSystemInnovationsHelpers.canSaveDirectChatMedia(true, false, false, 0L));
        assertFalse(InstagramWaveOSystemInnovationsHelpers.canSaveDirectChatMedia(false, true, false, 0L));
        assertFalse(InstagramWaveOSystemInnovationsHelpers.canSaveDirectChatMedia(false, false, true, 0L));
        assertFalse(InstagramWaveOSystemInnovationsHelpers.canSaveDirectChatMedia(false, false, false, 10L));
        assertTrue(InstagramWaveOSystemInnovationsHelpers.canSaveDirectMediaObject("DirectPhoto(permanent=true)"));
        assertTrue(InstagramWaveOSystemInnovationsHelpers.canSaveDirectMediaObject("DirectPhoto(view_mode=permanent)"));
        assertTrue(InstagramWaveOSystemInnovationsHelpers.canSaveDirectMediaObject("DirectPhoto(is_ephemeral=false)"));
        assertFalse(InstagramWaveOSystemInnovationsHelpers.canSaveDirectMediaObject(new Object()));
        assertFalse(InstagramWaveOSystemInnovationsHelpers.canSaveDirectMediaObject("LX/9Ab@7c3f1d2"));
        assertFalse(InstagramWaveOSystemInnovationsHelpers.canSaveDirectMediaObject("DirectPhoto(id=12345)"));
        assertFalse(InstagramWaveOSystemInnovationsHelpers.canSaveDirectMediaObject("DirectPhoto(vanish_mode=true)"));
        assertFalse(InstagramWaveOSystemInnovationsHelpers.canSaveDirectMediaObject("DirectPhoto(view_once=true)"));
        assertFalse(InstagramWaveOSystemInnovationsHelpers.canSaveDirectMediaObject("DirectPhoto(ephemeral_duration=10)"));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.REELS_DONT_SUGGEST_ACCOUNT, true);
        InstagramWaveOSystemInnovationsHelpers.muteReelCreatorLocally("@spam_reel_bot");
        assertTrue(InstagramWaveOSystemInnovationsHelpers.isReelCreatorMuted("spam_reel_bot"));
        assertFalse(InstagramWaveOSystemInnovationsHelpers.isReelCreatorMuted("friend_creator"));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.REELS_NO_LONG_PRESS_MENU, true);
        assertTrue(InstagramWaveOSystemInnovationsHelpers.shouldSuppressReelLongPressMenu(500f, 1000f));
        assertFalse(InstagramWaveOSystemInnovationsHelpers.shouldSuppressReelLongPressMenu(50f, 1000f));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_RECENT_STORIES_IN_SEARCH, true);
        assertTrue(InstagramWaveOSystemInnovationsHelpers.shouldHideSearchRecentStoriesRow("recent_stories_tray"));
        assertFalse(InstagramWaveOSystemInnovationsHelpers.shouldHideSearchRecentStoriesRow("recent_text_queries"));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.SEARCH_DATE_FILTER_BUTTON, true);
        assertTrue(InstagramWaveOSystemInnovationsHelpers.matchesDateFilterRange(1700000500L, 1700000000L, 1700001000L));
        assertFalse(InstagramWaveOSystemInnovationsHelpers.matchesDateFilterRange(1600000000L, 1700000000L, 1700001000L));

        // 6) Wave Q upgrades: SEARCH_BAR inbox section removal, ProfileFollowCounts, PhoneWidthDp, Reels Share UFI, storage & health toggles
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_NOTES_TRAY, false);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_INBOX_SEARCH_AND_COMPOSE, true);
        Object[] searchFiltered = InstagramPrivacyAndDmHelpers.filterInboxSections(
                new FakeInboxSectionQ[]{FakeInboxSectionQ.HEADER, FakeInboxSectionQ.SEARCH_BAR, FakeInboxSectionQ.TRAY, FakeInboxSectionQ.THREADS});
        assertEquals(3, searchFiltered.length);

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_PROFILE_CLUTTER, true);
        assertTrue(InstagramWaveODmProfileHelpers.shouldHideProfileFollowCountView("profile_header_followers_stacked_familiar"));
        assertTrue(InstagramWaveODmProfileHelpers.shouldHideProfileFollowCountView("profile_header_familiar_following_value"));
        assertFalse(InstagramWaveODmProfileHelpers.shouldHideProfileFollowCountView("profile_header_posts"));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.FORCE_PHONE_LAYOUT, true);
        assertEquals(400, InstagramWaveOSystemInnovationsHelpers.filterPhoneWidthDp(860));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.FORCE_PHONE_LAYOUT, false);
        assertEquals(860, InstagramWaveOSystemInnovationsHelpers.filterPhoneWidthDp(860));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.GRANULAR_UFI_BUTTON_HIDER, true);
        assertTrue(InstagramWaveOFeedCommentsHelpers.shouldHideReelsShareButton());
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.GRANULAR_UFI_BUTTON_HIDER, false);
        assertFalse(InstagramWaveOFeedCommentsHelpers.shouldHideReelsShareButton());

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HOOK_HEALTH_TELEMETRY_LOCAL, false);
        assertTrue(InstagramWaveOSystemInnovationsHelpers.buildLocalHookHealthReport().toLowerCase(Locale.US).contains("disabled"));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HOOK_HEALTH_TELEMETRY_LOCAL, true);

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.STORAGE_BREAKDOWN_CLEANER, false);
        assertTrue(InstagramWaveOSystemInnovationsHelpers.inspectStorageBreakdown(null).toLowerCase(Locale.US).contains("disabled"));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.STORAGE_BREAKDOWN_CLEANER, true);
    }

    @Test
    public void waveTMegaExpansionSupersetAndInnovationsWork() {
        // 1. Firebase PendingIntent FLAG_IMMUTABLE clears FLAG_MUTABLE (CRITICAL-1) + Shortcut cap + Hide DM call buttons
        int flagsWithMutable = 0x02000000 | 0x08000000;
        int fixedFlags = InstagramWaveTSupersetHelpers.sanitizeFirebasePendingIntentFlags(flagsWithMutable);
        assertEquals(0, fixedFlags & 0x02000000);
        assertTrue((fixedFlags & 0x04000000) != 0);
        assertEquals(4, InstagramWaveTSupersetHelpers.getDynamicShortcutLimit(null));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_CHAT_CALL_BUTTONS, true);
        assertTrue(InstagramWaveTSupersetHelpers.shouldHideChatCallButtons());
        assertFalse(InstagramWaveTSupersetHelpers.shouldShowChatCallButton(true));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_CHAT_CALL_BUTTONS, false);
        assertFalse(InstagramWaveTSupersetHelpers.shouldHideChatCallButtons());
        assertTrue(InstagramWaveTSupersetHelpers.shouldShowChatCallButton(true));

        // 2. Deleted DM archive (local FIFO + ephemeral/vanish exclusion + toggle gate) + Hidden chats vault + 6-arg Chat Media Walk
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.SAVE_DELETED_DM_MESSAGES, true);
        InstagramWaveTSupersetHelpers.clearSavedDeletedMessages();
        InstagramWaveTSupersetHelpers.archiveIncomingDmMessage("t1", "item_vanish", "alice", "secret", true);
        assertFalse(InstagramWaveTSupersetHelpers.onDmUnsendEvent("t1", "item_vanish"));
        InstagramWaveTSupersetHelpers.archiveIncomingDmMessage("t1", "item_99", "alice", "hello world");
        InstagramWaveTSupersetHelpers.observeDmUnsendNetworkPath("/api/v1/direct_v2/threads/t1/items/item_99/delete/");
        assertEquals(1, InstagramWaveTSupersetHelpers.getSavedDeletedMessages().size());
        assertTrue(InstagramWaveTSupersetHelpers.getSavedDeletedMessagesSummary().contains("alice"));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.SAVE_DELETED_DM_MESSAGES, false);
        assertEquals(0, InstagramWaveTSupersetHelpers.getSavedDeletedMessages().size());
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.SAVE_DELETED_DM_MESSAGES, true);
        InstagramWaveTSupersetHelpers.clearSavedDeletedMessages();

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDDEN_CHATS_VAULT, true);
        assertTrue(InstagramWaveTSupersetHelpers.toggleHiddenChatThread("thread_secret"));
        assertTrue(InstagramWaveTSupersetHelpers.isThreadHiddenInVault("thread_secret"));
        assertTrue(InstagramWaveODmProfileHelpers.isChatHidden("thread_secret"));
        assertFalse(InstagramWaveTSupersetHelpers.toggleHiddenChatThread("thread_secret"));
        assertFalse(InstagramWaveTSupersetHelpers.isThreadHiddenInVault("thread_secret"));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.CHAT_MEDIA_WALK, true);
        InstagramWaveTSupersetHelpers.clearChatMediaPlaylists();
        assertFalse("Ephemeral view-once media must strictly be excluded",
                InstagramWaveTSupersetHelpers.recordChatMediaItem("t1", "https://cdn.example/vo.jpg", true, false, false, 0L));
        assertFalse("Replay-only media must strictly be excluded",
                InstagramWaveTSupersetHelpers.recordChatMediaItem("t1", "https://cdn.example/rp.jpg", false, true, false, 0L));
        assertFalse("Vanish-mode media must strictly be excluded",
                InstagramWaveTSupersetHelpers.recordChatMediaItem("t1", "https://cdn.example/vn.jpg", false, false, true, 0L));
        assertFalse("Expiring media must strictly be excluded",
                InstagramWaveTSupersetHelpers.recordChatMediaItem("t1", "https://cdn.example/ex.jpg", false, false, false, 15L));
        assertFalse("Non-HTTPS URL must strictly be rejected",
                InstagramWaveTSupersetHelpers.recordChatMediaItem("t1", "http://cdn.example/insecure.jpg", false, false, false, 0L));
        assertTrue(InstagramWaveTSupersetHelpers.recordChatMediaItem("t1", "https://cdn.example/perm.jpg", false, false, false, 0L));
        assertEquals(1, InstagramWaveTSupersetHelpers.getChatMediaPlaylist("t1").size());
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.CHAT_MEDIA_WALK, false);
        assertEquals(0, InstagramWaveTSupersetHelpers.getChatMediaPlaylist("t1").size());
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.CHAT_MEDIA_WALK, true);
        InstagramWaveTSupersetHelpers.clearChatMediaPlaylists();

        // 3. Preserve unknown friendship status + Domain-scoped Incoming URL & prose sanitizer (HIGH-2)
        assertEquals(2, InstagramWaveTSupersetHelpers.mergeFriendshipStatus("u_42", 2));
        assertEquals(2, InstagramWaveTSupersetHelpers.mergeFriendshipStatus("u_42", 0));
        assertEquals(
                "https://www.instagram.com/reel/ABC123/?keep=1#top",
                InstagramWaveTSupersetHelpers.sanitizeIncomingUrlString(
                        "https://www.instagram.com/reel/ABC123/?igsh=xyz&utm_source=ig&fbclid=99&keep=1#top"));
        assertEquals(
                "https://youtu.be/dQw4w9WgXcQ?t=42&feature=share",
                InstagramWaveTSupersetHelpers.sanitizeIncomingUrlString(
                        "https://youtu.be/dQw4w9WgXcQ?t=42&feature=share&si=track123"));
        assertEquals("content://media/external/images/media/42?utm_source=keep",
                InstagramWaveTSupersetHelpers.sanitizeIncomingUrlString("content://media/external/images/media/42?utm_source=keep"));
        assertEquals("https://example.com/#/spa?utm_source=in_fragment",
                InstagramWaveTSupersetHelpers.sanitizeIncomingUrlString("https://example.com/#/spa?utm_source=in_fragment"));
        assertEquals("Check out https://www.instagram.com/p/XYZ/ right now!",
                InstagramWaveTSupersetHelpers.sanitizeEmbeddedUrlsInText("Check out https://www.instagram.com/p/XYZ/?igsh=abc right now!"));

        // 4. Resume Reels, Find Reel origin, Custom Story timestamp (+overflow guard), Exact Last-Active, Overflow priority, 60fps
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.RESUME_REELS_AFTER_SCROLLING, true);
        InstagramWaveTSupersetHelpers.onReelScrollOut("r_101", 8500, 30000);
        assertEquals(8500, InstagramWaveTSupersetHelpers.getResumeReelPositionMs("r_101"));
        InstagramWaveTSupersetHelpers.onReelScrollOut("r_short", 2000, 4000);
        assertEquals(0, InstagramWaveTSupersetHelpers.getResumeReelPositionMs("r_short"));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.FIND_REEL_ORIGIN, true);
        InstagramWaveTSupersetHelpers.rememberOriginReel("creator_x", "reel_77");
        assertEquals("reel_77", InstagramWaveTSupersetHelpers.consumePendingOriginReel("creator_x"));
        assertNull(InstagramWaveTSupersetHelpers.consumePendingOriginReel("creator_x"));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.CUSTOM_STORY_TIMESTAMP_FORMAT, true);
        InstagramWaveTSupersetHelpers.setCustomStoryTimestampStyle("iso");
        String formattedTs = InstagramWaveTSupersetHelpers.formatCustomStoryTimestamp(1767225600L);
        assertNotNull(formattedTs);
        assertTrue(formattedTs.contains("-"));
        assertNull(InstagramWaveTSupersetHelpers.formatCustomStoryTimestamp(Long.MAX_VALUE));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.EXACT_LAST_ACTIVE_INDICATOR, true);
        assertEquals("10m", InstagramWaveTSupersetHelpers.formatExactActiveStatus(1000L, 1600L));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.CUSTOMIZE_THREE_DOT_MENU, true);
        assertFalse(InstagramWaveTSupersetHelpers.shouldKeepOverflowMenuOption("qr_code"));
        assertTrue(InstagramWaveTSupersetHelpers.shouldKeepOverflowMenuOption("save_post"));
        assertTrue(InstagramWaveTSupersetHelpers.getOverflowOptionPriority("save_post")
                < InstagramWaveTSupersetHelpers.getOverflowOptionPriority("report"));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.UPLOAD_VIDEO_60FPS_BITRATE, true);
        assertEquals(60, InstagramWaveTSupersetHelpers.preserveHighFpsClipMetadata(30, true));
        assertEquals(12_000_000, InstagramWaveTSupersetHelpers.preserveHighFpsClipMetadata(3_500_000, false));

        // 5. Dedicated 457 Surface Blockers (Tigon + Feed JSON + QP)
        assertTrue(InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/aistudio/agents/"));
        assertTrue(InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/genai/stickers/"));
        assertTrue(InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/schools/directory/"));
        assertTrue(InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/business/promote/upsell/"));
        assertTrue(InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/leadads/instant_form/"));
        assertTrue(InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/zr/token/refresh/"));
        assertEquals("zaxor_dropped_unit", InstagramNetworkAndFeedHelpers.replaceFeedItemType("barcelona_in_feed_unit"));
        assertEquals("zaxor_dropped_unit", InstagramNetworkAndFeedHelpers.replaceFeedItemType("lead_gen_ad"));
        assertTrue(InstagramNetworkAndFeedHelpers.shouldDropQuickPromotion("ig_zero_rating_free_mode_banner"));

        // 6. Original Flagship Innovations T1–T10 (Round 2 Hardened Security & Correctness Suite)
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.REELS_AUDIO_ONLY_FOCUS, true);
        assertEquals(180_000, InstagramWaveTInnovationsHelpers.selectAudioOnlyVideoCapBitrate(4_000_000));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.DAILY_REELS_TIME_BUDGET, true);
        InstagramWaveTInnovationsHelpers.resetDailyReelsBudgetForTest();
        InstagramWaveTInnovationsHelpers.setDailyReelsBudgetMinutes(5);
        InstagramWaveTInnovationsHelpers.onReelsForegroundTick(300_000L);
        assertTrue(InstagramWaveTInnovationsHelpers.isDailyReelsBudgetExceeded());
        assertTrue(InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/clips/discover/"));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.DAILY_REELS_TIME_BUDGET, false);

        InstagramWaveTInnovationsHelpers.captureMediaTechSpecs("m_457", 1080, 1920, "vp9", 15_000L, "scontent.cdninstagram.com");
        assertTrue(InstagramWaveTInnovationsHelpers.getLastMediaSpecsSummary().contains("1080x1920"));
        assertFalse(InstagramWaveTInnovationsHelpers.getRedactedMediaSpecsSummary().contains("m_457"));
        assertTrue(InstagramWaveTInnovationsHelpers.getRedactedMediaSpecsSummary().contains("1080x1920"));

        // Link Phishing Shield (HIGH-1 + P1-7): catch evasion forms, zero false positives on legitimate Latin/brand domains
        assertNotNull(InstagramWaveTInnovationsHelpers.inspectLinkSafety("https://xn--instagrm-9za.com/login"));
        assertNotNull(InstagramWaveTInnovationsHelpers.inspectLinkSafety("https://192.168.1.50/verify"));
        assertNotNull(InstagramWaveTInnovationsHelpers.inspectLinkSafety("http://[::1]/admin"));
        assertNotNull(InstagramWaveTInnovationsHelpers.inspectLinkSafety("http://2130706433/verify"));
        assertNotNull(InstagramWaveTInnovationsHelpers.inspectLinkSafety("http://0x7f000001/verify"));
        assertNotNull(InstagramWaveTInnovationsHelpers.inspectLinkSafety("http://0177.0.0.1/verify"));
        assertNotNull(InstagramWaveTInnovationsHelpers.inspectLinkSafety("https://sub.bit.ly./abc"));
        assertNotNull(InstagramWaveTInnovationsHelpers.inspectLinkSafety("https://evil.com\\instagram.com"));
        assertNotNull(InstagramWaveTInnovationsHelpers.inspectLinkSafety("https://evil.com?login-instagram=1"));
        assertNotNull(InstagramWaveTInnovationsHelpers.inspectLinkSafety("javascript:alert(1)"));
        assertNotNull(InstagramWaveTInnovationsHelpers.inspectLinkSafety("https://inst\u0430gram.com/verify"));
        assertNotNull(InstagramWaveTInnovationsHelpers.inspectLinkSafety("https://instagram-verify-free.example/login-instagram"));
        assertNull(InstagramWaveTInnovationsHelpers.inspectLinkSafety("https://www.instagram.com/p/C12345/"));
        assertNull(InstagramWaveTInnovationsHelpers.inspectLinkSafety("https://m\u00FCnchen.de/info"));
        assertNull(InstagramWaveTInnovationsHelpers.inspectLinkSafety("https://nh\u00E0h\u00E0ng.vn/menu"));
        assertNull(InstagramWaveTInnovationsHelpers.inspectLinkSafety("https://metacritic.com/game/zelda"));
        assertNull(InstagramWaveTInnovationsHelpers.inspectLinkSafety("https://metamask.io/download"));
        assertNull(InstagramWaveTInnovationsHelpers.inspectLinkSafety("https://\u0130STANBUL.example.org/tour"));

        // DM Secret Leak Guard (P1-8): AWS AKIA/ASIA, GitHub ghp_/gho_, sk-ant-, AIza, xoxb-, lowercase bearer, raw JWT, PGP, Luhn+IIN vs timestamp
        String awsSample = "AKIA" + "0123456789ABCDEF";
        String awsStsSample = "ASIA" + "0123456789ABCDEF";
        String ghSample = "ghp_" + "aBcDeFgHiJkLmNoPqRsTuVwXyZ123456";
        String antSample = "sk-ant-" + "api03-abcdef0123456789ABCDEF";
        String jwtSample = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjM0NTY3ODkwIn0.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";
        assertEquals("AWS access key ID", InstagramWaveTInnovationsHelpers.detectSensitiveOutboundSecret("my key " + awsSample));
        assertEquals("AWS access key ID", InstagramWaveTInnovationsHelpers.detectSensitiveOutboundSecret("temp " + awsStsSample));
        assertEquals("GitHub personal access token", InstagramWaveTInnovationsHelpers.detectSensitiveOutboundSecret(ghSample));
        assertEquals("API secret key", InstagramWaveTInnovationsHelpers.detectSensitiveOutboundSecret(antSample));
        assertEquals("Bearer authorization token", InstagramWaveTInnovationsHelpers.detectSensitiveOutboundSecret("bearer " + "aBcDeFgHiJkLmNoPqRsTuVwXyZ0123456789"));
        assertEquals("Bearer authorization token", InstagramWaveTInnovationsHelpers.detectSensitiveOutboundSecret("tok " + jwtSample));
        String pgpHeader = "-----BEGIN PGP " + "PRIVATE KEY BLOCK-----";
        assertEquals("Private cryptographic key", InstagramWaveTInnovationsHelpers.detectSensitiveOutboundSecret(pgpHeader));
        assertEquals("Payment card number", InstagramWaveTInnovationsHelpers.detectSensitiveOutboundSecret("card 4111 1111 1111 1111 12/28"));
        assertNull(InstagramWaveTInnovationsHelpers.detectSensitiveOutboundSecret("Meeting at 2026-05-01 14-30-00 123"));
        assertNull(InstagramWaveTInnovationsHelpers.detectSensitiveOutboundSecret("Normal hello message 12345"));

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.COMMENT_KEYWORD_MUTE_FILTER, true);
        InstagramWaveTInnovationsHelpers.setMutedKeywordsCsv("crypto giveaway, spoiler_x");
        assertTrue(InstagramWaveTInnovationsHelpers.shouldMuteTextByRules("Huge CRYPTO GIVEAWAY link in bio!"));
        assertFalse(InstagramWaveTInnovationsHelpers.shouldMuteTextByRules("Nice sunset photo today"));

        // Saved Collections Markdown Exporter (MEDIUM-2): full Markdown escaping, URL allowlist, opaque rejection
        InstagramWaveTInnovationsHelpers.clearSavedCollectionsVault();
        assertTrue(InstagramWaveTInnovationsHelpers.recordSavedCollectionItem(
                "Design\n[evil](javascript:x)", "m1", "kaze*_", "https://www.instagram.com/p/ABC/?igsh=track"));
        assertTrue(InstagramWaveTInnovationsHelpers.recordSavedCollectionItem(
                "SavedCollection@1a2b3c", "m2", "bob", "javascript:alert(1)"));
        String md = InstagramWaveTInnovationsHelpers.exportSavedCollectionsMarkdown();
        assertTrue(md.contains("\\[evil\\]") && !md.contains("igsh=") && !md.contains("javascript:alert"));
        assertTrue(md.contains("**[Saved]**"));

        // Quick X0R Profiles (CRITICAL-2 + P1-9): atomic rollback, zero App Lock mutation, no cross-profile flag bleed
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.APP_BIOMETRIC_LOCK, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.GRAYSCALE_BEDTIME_FILTER, false);
        assertTrue(InstagramWaveTInnovationsHelpers.applyNamedX0rProfile("minimalist"));
        assertEquals("minimalist", InstagramWaveTInnovationsHelpers.getActiveX0rProfile());
        assertTrue(InstagramSettings.isFeatureEnabled(InstagramPatchFeature.GRAYSCALE_BEDTIME_FILTER));
        assertTrue(InstagramWaveTInnovationsHelpers.applyNamedX0rProfile("creator_hd"));
        assertFalse("Switching from minimalist to creator_hd must clear grayscale_bedtime_filter",
                InstagramSettings.isFeatureEnabled(InstagramPatchFeature.GRAYSCALE_BEDTIME_FILTER));
        assertTrue("Quick Profiles must never alter APP_BIOMETRIC_LOCK",
                InstagramSettings.isFeatureEnabled(InstagramPatchFeature.APP_BIOMETRIC_LOCK));
        assertTrue(InstagramWaveTInnovationsHelpers.rollbackNamedX0rProfile());
        assertEquals("balanced_x0r", InstagramWaveTInnovationsHelpers.getActiveX0rProfile());
        assertTrue(InstagramSettings.isFeatureEnabled(InstagramPatchFeature.APP_BIOMETRIC_LOCK));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.APP_BIOMETRIC_LOCK, false);

        // Master Pause must cleanly suppress Wave T runtime filters
        InstagramSettings.setMasterPaused(true);
        assertFalse(InstagramWaveTSupersetHelpers.shouldHideLikeButtons());
        assertNull(InstagramWaveTInnovationsHelpers.inspectLinkSafety("https://xn--evil.com"));
        InstagramSettings.setMasterPaused(false);
    }

    private enum FakeInboxSectionQ { HEADER, SEARCH_BAR, TRAY, THREADS }
}
