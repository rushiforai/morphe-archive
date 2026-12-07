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
    public void localizationPurityZeroLeaksAcrossAll94Features() {
        assertEquals(94, InstagramPatchFeature.values().length);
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
        assertEquals(Boolean.FALSE,
                InstagramNetworkAndFeedHelpers.filterPandoBoolean("is_paid_partnership".hashCode(), Boolean.TRUE));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_AI_LABELED_CONTENT, true);
        assertEquals(Boolean.FALSE,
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
    }
}
