// extensions/extension/src/test/java/io/github/ryuuseiakira/locket/extension/LocketExtensionCoreTest.java
// Java / JUnit 5 (Pure JVM 11, zero Android runtime mocks) / Core extension scrubber, search, listener & sanitizer tests

package io.github.ryuuseiakira.locket.extension;

import android.content.SharedPreferences;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocketExtensionCoreTest {

    // -------------------------------------------------------------------------
    // LocketExifScrubber — JPEG APP2 / APP14 (P1 #14)
    // -------------------------------------------------------------------------

    @Test
    void exifScrubberStripsNonIccApp2AndPreservesIccProfileApp2(@TempDir Path tempDir) throws IOException {
        byte[] iccPayload = concat("ICC_PROFILE\0".getBytes(StandardCharsets.US_ASCII), new byte[]{1, 1, 0x42, 0x43});
        byte[] rogueApp2 = "MPF\0fake_thumbnail_metadata".getBytes(StandardCharsets.US_ASCII);
        byte[] entropy = new byte[]{0x00, 0x01, 0x12, 0x34, (byte) 0xFF, (byte) 0xD9};

        // 1. Non-ICC APP2 alone must be stripped (returns true)
        File nonIccOnly = tempDir.resolve("non_icc_app2.jpg").toFile();
        Files.write(nonIccOnly.toPath(), buildJpeg(
                new Segment[]{jpegSeg(0xE2, rogueApp2)},
                entropy
        ));
        assertTrue(LocketExifScrubber.scrubJpegFile(nonIccOnly, 1, null, null));
        byte[] scrubbedNonIcc = Files.readAllBytes(nonIccOnly.toPath());
        assertFalse(containsBytes(scrubbedNonIcc, rogueApp2), "Non-ICC APP2 payload must be removed");
        assertTrue(containsBytes(scrubbedNonIcc, entropy), "SOS entropy bytes must be preserved");

        // 2. Genuine ICC_PROFILE APP2 alone must be preserved (returns false — nothing stripped)
        File iccOnly = tempDir.resolve("icc_only.jpg").toFile();
        byte[] origIccBytes = buildJpeg(new Segment[]{jpegSeg(0xE2, iccPayload)}, entropy);
        Files.write(iccOnly.toPath(), origIccBytes);
        assertFalse(LocketExifScrubber.scrubJpegFile(iccOnly, 1, null, null));
        assertArrayEquals(origIccBytes, Files.readAllBytes(iccOnly.toPath()));

        // 3. Mixed ICC_PROFILE APP2 + non-ICC APP2: strip only the non-ICC APP2
        File mixedApp2 = tempDir.resolve("mixed_app2.jpg").toFile();
        Files.write(mixedApp2.toPath(), buildJpeg(
                new Segment[]{jpegSeg(0xE2, iccPayload), jpegSeg(0xE2, rogueApp2)},
                entropy
        ));
        assertTrue(LocketExifScrubber.scrubJpegFile(mixedApp2, 1, null, null));
        byte[] scrubbedMixed = Files.readAllBytes(mixedApp2.toPath());
        assertTrue(containsBytes(scrubbedMixed, iccPayload), "ICC_PROFILE APP2 must survive scrub");
        assertFalse(containsBytes(scrubbedMixed, rogueApp2), "Non-ICC APP2 must be stripped");
    }

    @Test
    void exifScrubberStripsNonAdobeApp14AndPreservesAdobeApp14(@TempDir Path tempDir) throws IOException {
        byte[] adobePayload = concat("Adobe".getBytes(StandardCharsets.US_ASCII), new byte[]{0, 100, 0, 0, 0, 0, 1});
        byte[] rogueApp14 = "CustomTrackerPayload".getBytes(StandardCharsets.US_ASCII);
        byte[] entropy = new byte[]{0x00, 0x02, 0x55, 0x66, (byte) 0xFF, (byte) 0xD9};

        // 1. Non-Adobe APP14 alone must be stripped (returns true)
        File nonAdobe = tempDir.resolve("non_adobe_app14.jpg").toFile();
        Files.write(nonAdobe.toPath(), buildJpeg(new Segment[]{jpegSeg(0xEE, rogueApp14)}, entropy));
        assertTrue(LocketExifScrubber.scrubJpegFile(nonAdobe, 1, null, null));
        assertFalse(containsBytes(Files.readAllBytes(nonAdobe.toPath()), rogueApp14));

        // 2. Genuine Adobe APP14 alone must be untouched (returns false)
        File adobeOnly = tempDir.resolve("adobe_only.jpg").toFile();
        byte[] origAdobe = buildJpeg(new Segment[]{jpegSeg(0xEE, adobePayload)}, entropy);
        Files.write(adobeOnly.toPath(), origAdobe);
        assertFalse(LocketExifScrubber.scrubJpegFile(adobeOnly, 1, null, null));
        assertArrayEquals(origAdobe, Files.readAllBytes(adobeOnly.toPath()));

        // 3. Genuine Adobe APP14 + rogue APP14: strip rogue, keep Adobe
        File mixedApp14 = tempDir.resolve("mixed_app14.jpg").toFile();
        Files.write(mixedApp14.toPath(), buildJpeg(
                new Segment[]{jpegSeg(0xEE, adobePayload), jpegSeg(0xEE, rogueApp14)},
                entropy
        ));
        assertTrue(LocketExifScrubber.scrubJpegFile(mixedApp14, 1, null, null));
        byte[] after = Files.readAllBytes(mixedApp14.toPath());
        assertTrue(containsBytes(after, adobePayload), "Adobe APP14 must be preserved");
        assertFalse(containsBytes(after, rogueApp14), "Non-Adobe APP14 must be stripped");
    }

    // -------------------------------------------------------------------------
    // LocketExifScrubber — MP4 64-bit boxSize overflow guard & GPS zeroing (P1 #14)
    // -------------------------------------------------------------------------

    @Test
    void exifScrubberGuardsAgainstMp464BitBoxSizeOverflow(@TempDir Path tempDir) throws IOException {
        // ftyp (16B) + malformed 64-bit extended box claiming Long.MAX_VALUE (would overflow pos + boxSize < 0)
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(mp4Box("ftyp", "isom\0\0\0\0".getBytes(StandardCharsets.US_ASCII)));
        ByteBuffer badBox = ByteBuffer.allocate(24).order(ByteOrder.BIG_ENDIAN);
        badBox.putInt(1);                  // size32 == 1 -> 64-bit extended size follows
        badBox.putInt(0x6D6F6F76);         // 'moov'
        badBox.putLong(Long.MAX_VALUE);    // overflows pos + boxSize if unchecked
        badBox.putLong(0L);
        out.write(badBox.array());

        File overflowMp4 = tempDir.resolve("overflow64.mp4").toFile();
        byte[] orig = out.toByteArray();
        Files.write(overflowMp4.toPath(), orig);

        assertFalse(LocketExifScrubber.scrubMp4LocationAtoms(overflowMp4));
        assertArrayEquals(orig, Files.readAllBytes(overflowMp4.toPath()));

        // Negative 64-bit boxSize must also terminate safely
        ByteBuffer negBox = ByteBuffer.allocate(24).order(ByteOrder.BIG_ENDIAN);
        negBox.putInt(1);
        negBox.putInt(0x6D6F6F76);
        negBox.putLong(-32L);
        negBox.putLong(0L);
        File negMp4 = tempDir.resolve("negative64.mp4").toFile();
        Files.write(negMp4.toPath(), concat(mp4Box("ftyp", "isom\0\0\0\0".getBytes(StandardCharsets.US_ASCII)), negBox.array()));
        assertFalse(LocketExifScrubber.scrubMp4LocationAtoms(negMp4));
    }

    @Test
    void exifScrubberZeroesMp4GpsLocationAtomInPlace(@TempDir Path tempDir) throws IOException {
        byte[] gps = "+37.7749-122.4194/".getBytes(StandardCharsets.US_ASCII);
        byte[] cxyz = mp4BoxRaw(0xA978797A, gps); // '©xyz'
        byte[] udta = mp4Box("udta", cxyz);
        byte[] moov = mp4Box("moov", udta);
        byte[] ftyp = mp4Box("ftyp", "isom\0\0\0\0".getBytes(StandardCharsets.US_ASCII));
        byte[] mp4 = concat(ftyp, moov);

        File file = tempDir.resolve("with_gps.mp4").toFile();
        Files.write(file.toPath(), mp4);

        assertTrue(LocketExifScrubber.scrubMp4LocationAtoms(file));
        byte[] scrubbed = Files.readAllBytes(file.toPath());
        assertEquals(mp4.length, scrubbed.length, "MP4 in-place scrub must preserve file size & chunk offsets");
        assertFalse(containsBytes(scrubbed, gps), "GPS coordinates must be zeroed");
        assertTrue(containsBytes(scrubbed, "free".getBytes(StandardCharsets.US_ASCII)), "©xyz must become 'free'");
    }

    // -------------------------------------------------------------------------
    // LocketPatchesDialog — pure search normalization & matching
    // -------------------------------------------------------------------------

    @Test
    void patchesDialogSearchNormalizesDiacriticsAndMatchesAllTokens() {
        assertEquals("", LocketPatchesDialog.normalizeForSearch(null));
        assertEquals("", LocketPatchesDialog.normalizeForSearch("   \t\n  "));
        assertEquals(
                "tu dong doc 2x - ghost-mode",
                LocketPatchesDialog.normalizeForSearch("  Tự   động  Đọc  2×  —  Ghost–Mode  ")
        );

        String[] emptyTokens = LocketPatchesDialog.tokenizeQuery("   ");
        assertEquals(0, emptyTokens.length);
        assertTrue(LocketPatchesDialog.matchesAllTokens("anything", "", emptyTokens));

        String[] tokens = LocketPatchesDialog.tokenizeQuery(
                LocketPatchesDialog.normalizeForSearch("Đọc ghost 2×")
        );
        assertArrayEquals(new String[]{"doc", "ghost", "2x"}, tokens);
        assertTrue(LocketPatchesDialog.matchesAllTokens("ghost mode doc", "speed 2x", tokens));
        assertFalse(LocketPatchesDialog.matchesAllTokens("ghost mode", "speed 2x", tokens));
    }

    // -------------------------------------------------------------------------
    // LocketBulkSaveManager — clearProgressListenerIfMatches (P1 #18)
    // -------------------------------------------------------------------------

    @Test
    void bulkSaveClearProgressListenerIfMatchesOnlyClearsMatchingInstance() throws Exception {
        LocketBulkSaveManager.ProgressListener listenerA = new NoOpProgressListener();
        LocketBulkSaveManager.ProgressListener listenerB = new NoOpProgressListener();

        Field activeField = LocketBulkSaveManager.class.getDeclaredField("activeProgressListener");
        activeField.setAccessible(true);

        try {
            LocketBulkSaveManager.setActiveProgressListener(listenerA);
            assertSame(listenerA, activeField.get(null));

            // Non-matching listener and null must NOT detach listenerA
            LocketBulkSaveManager.clearProgressListenerIfMatches(listenerB);
            assertSame(listenerA, activeField.get(null), "Non-matching listener must not clear active listener");
            LocketBulkSaveManager.clearProgressListenerIfMatches(null);
            assertSame(listenerA, activeField.get(null), "Null listener must not clear active listener");

            // Matching listener MUST detach listenerA
            LocketBulkSaveManager.clearProgressListenerIfMatches(listenerA);
            assertNull(activeField.get(null), "Matching listener must clear active listener");
        } finally {
            LocketBulkSaveManager.setActiveProgressListener(null);
        }
    }

    // -------------------------------------------------------------------------
    // Pure-Java bounds & sanitization helpers (UnsentStore, VipStore, LiveMusic, Backup, MusicSpoofer)
    // -------------------------------------------------------------------------

    @Test
    void unsentStorePureModeAndRetentionHelpersBoundInputs() {
        assertEquals(LocketUnsentStore.MODE_MEMORY, LocketUnsentStore.parseModeCode("memory"));
        assertEquals(LocketUnsentStore.MODE_LIVE_UNSENT, LocketUnsentStore.parseModeCode("live_unsent"));
        assertEquals(LocketUnsentStore.MODE_VAULT, LocketUnsentStore.parseModeCode("vault"));
        assertEquals(LocketUnsentStore.MODE_VAULT, LocketUnsentStore.parseModeCode("unknown"));
        assertEquals(LocketUnsentStore.MODE_VAULT, LocketUnsentStore.parseModeCode(null));

        assertEquals(0L, LocketUnsentStore.hoursToRetentionMs(0));
        assertEquals(0L, LocketUnsentStore.hoursToRetentionMs(-24));
        assertEquals(86_400_000L, LocketUnsentStore.hoursToRetentionMs(24));
    }

    @Test
    void vipStoreSanitizeVipUidEnforcesBoundsAndRejectsInjection() {
        assertEquals("uid_abc123", LocketVipStore.sanitizeVipUid("  uid_abc123  "));
        assertNull(LocketVipStore.sanitizeVipUid(null));
        assertNull(LocketVipStore.sanitizeVipUid("   "));
        assertNull(LocketVipStore.sanitizeVipUid("bad\nuid"));
        assertNull(LocketVipStore.sanitizeVipUid("bad\ruid"));
        assertNull(LocketVipStore.sanitizeVipUid("{\"uid\":1}"));
        assertNull(LocketVipStore.sanitizeVipUid("}"));

        String exact128 = repeat('a', 128);
        assertEquals(exact128, LocketVipStore.sanitizeVipUid(exact128));
        assertNull(LocketVipStore.sanitizeVipUid(repeat('a', 129)));
    }

    @Test
    void liveMusicReaderClampBroadcastFieldCapsAt200Chars() {
        assertEquals("", LocketLiveMusicReader.clampBroadcastField(null));
        assertEquals("Artist Name", LocketLiveMusicReader.clampBroadcastField("  Artist Name  "));

        String overlong = repeat('x', 260);
        String clamped = LocketLiveMusicReader.clampBroadcastField(overlong);
        assertEquals(200, clamped.length());
    }

    @Test
    void liveMusicReaderSelectBestItunesIndexGuardsDerivativesAndDashSplits() {
        String[] studioTrap = {"Die For You (Remix)", "Die For You (Acoustic)", "Die For You (Live)", "Die For You"};
        String[] studioTrapArtists = {"The Weeknd", "The Weeknd", "The Weeknd", "The Weeknd Cover Band"};
        assertEquals(-1, LocketLiveMusicReader.selectBestItunesIndex("Die For You", "The Weeknd", studioTrap, studioTrapArtists));
        assertEquals(0, LocketLiveMusicReader.selectBestItunesIndex("Die For You (Remix)", "The Weeknd", studioTrap, studioTrapArtists));

        assertEquals(-1, LocketLiveMusicReader.selectBestItunesIndex(
                "Ch\u1EA1y Ngay \u0110i (Sped Up Remix)",
                "S\u01A1n T\u00F9ng M-TP",
                new String[]{"Ch\u1EA1y Ngay \u0110i"},
                new String[]{"S\u01A1n T\u00F9ng M-TP"}
        ));
        assertEquals(1, LocketLiveMusicReader.selectBestItunesIndex(
                "S\u01A1n T\u00F9ng M-TP \u2013 Ch\u1EA1y Ngay \u0110i (Official MV)",
                "S\u01A1n T\u00F9ng M-TP Official",
                new String[]{"L\u1EA1c Tr\u00F4i", "Ch\u1EA1y Ngay \u0110i"},
                new String[]{"S\u01A1n T\u00F9ng M-TP", "S\u01A1n T\u00F9ng M-TP"}
        ));
        assertEquals(-1, LocketLiveMusicReader.selectBestItunesIndex(
                "Lover",
                "Taylor Swift",
                new String[]{"Love Story"},
                new String[]{"Taylor Swift"}
        ));
        assertEquals(0, LocketLiveMusicReader.selectBestItunesIndex(
                "Alive",
                "Sia",
                new String[]{"Alive"},
                new String[]{"Sia"}
        ));
    }

    @Test
    void musicArtUrlSanitizersEnforceHttpsAndRejectPrivateOrLocalHosts() {
        String valid = "https://is1-ssl.mzstatic.com/image/thumb/Music/cover.jpg";
        assertEquals(valid, LocketBackupManager.sanitizeSpoofMusicArtUrl(valid));
        assertEquals(valid, LocketMusicSpooferDialog.sanitizeArtUrl(valid));

        String[] rejected = {
                "",
                "   ",
                "http://is1-ssl.mzstatic.com/cover.jpg",
                "javascript:alert(1)",
                "https://user:pass@example.com/a.jpg",
                "https://localhost/a.jpg",
                "https://sub.localhost/a.jpg",
                "https://printer.local/a.jpg",
                "https://intranet/a.jpg",
                "https://127.0.0.1/a.jpg",
                "https://10.0.0.1/a.jpg",
                "https://192.168.1.5/a.jpg",
                "https://169.254.169.254/latest/meta-data/",
                "https://[::1]/a.jpg",
                "https://[fe80::1]/a.jpg",
        };
        for (String bad : rejected) {
            assertEquals("", LocketBackupManager.sanitizeSpoofMusicArtUrl(bad), "Backup sanitizer must reject " + bad);
            assertEquals("", LocketMusicSpooferDialog.sanitizeArtUrl(bad), "Dialog sanitizer must reject " + bad);
        }
        assertEquals("", LocketBackupManager.sanitizeSpoofMusicArtUrl("https://example.com:8443/a.jpg"));
    }

    @Test
    void bookmarksUrlGuardRejectsLocalPrivateAndUntrustedHosts() {
        assertTrue(LocketBookmarksStore.isSafeHttpsUrl(
                "https://firebasestorage.googleapis.com/v0/b/locket-app.appspot.com/o/test.jpg"));
        String[] badUrls = {
                "",
                "http://firebasestorage.googleapis.com/a.jpg",
                "https://127.0.0.1:8443/a.jpg",
                "https://169.254.169.254/latest/meta-data/",
                "https://user:pass@firebasestorage.googleapis.com/a.jpg",
                "https://evil.example/a.jpg",
                "https://firebasestorage.googleapis.com/a.jpg\r\nX-Inject: 1",
        };
        for (String bad : badUrls) {
            assertFalse(LocketBookmarksStore.isSafeHttpsUrl(bad), "Bookmarks guard must reject " + bad);
        }
    }

    @Test
    void backupArtUrlGuardRejectsShorthandOctalHexAndExpandedIpv6() {
        String[] badArtUrls = {
                "https://127.1/a.jpg",
                "https://0177.0.0.1/a.jpg",
                "https://012.0.0.1/a.jpg",
                "https://0x7f.0.0.1/a.jpg",
                "https://[0000:0000:0000:0000:0000:0000:0000:0001]/a.jpg",
                "https://[0:0:0:0:0:ffff:127.0.0.1]/a.jpg",
                "https://[2606:4700:4700::1111]/a.jpg",
        };
        for (String bad : badArtUrls) {
            assertEquals("", LocketBackupManager.sanitizeSpoofMusicArtUrl(bad), "Backup sanitizer must reject " + bad);
            assertEquals("", LocketMusicSpooferDialog.sanitizeArtUrl(bad), "Dialog sanitizer must reject " + bad);
        }
    }

    @Test
    void appLockPermissionGraceWindowAndDialogOnStopSafetyRulesHold() throws IOException {
        assertFalse(LocketAppLock.isPermissionPromptGraceActive(0L, 1_000L));
        assertTrue(LocketAppLock.isPermissionPromptGraceActive(1_000L, 1_000L));
        assertTrue(LocketAppLock.isPermissionPromptGraceActive(1_000L, 16_000L));
        assertFalse(LocketAppLock.isPermissionPromptGraceActive(1_000L, 16_001L));
        assertFalse(LocketAppLock.isPermissionPromptGraceActive(5_000L, 4_999L));

        assertTrue(LocketAppLock.shouldRequireAppUnlock(false, 0L, 5_000L, 60));
        assertFalse(LocketAppLock.shouldRequireAppUnlock(true, 0L, 5_000L, 60));
        assertFalse(LocketAppLock.shouldRequireAppUnlock(true, 1_000L, 10_000L, 60));
        assertTrue(LocketAppLock.shouldRequireAppUnlock(true, 1_000L, 61_000L, 60));
        assertTrue(LocketAppLock.shouldRequireAppUnlock(true, 1_000L, 2_000L, 0));

        assertTrue(LocketAppLock.shouldRequireChatUnlock(0L, 5_000L, 30));
        assertFalse(LocketAppLock.shouldRequireChatUnlock(1_000L, 10_000L, 30));
        assertTrue(LocketAppLock.shouldRequireChatUnlock(1_000L, 31_000L, 30));
        assertFalse(LocketAppLock.shouldRequireChatBackgroundRelock(0L, 5_000L, 30));
        assertTrue(LocketAppLock.shouldRequireChatBackgroundRelock(1_000L, 31_000L, 30));
    }

    @Test
    void liveCustomPresetsAccuratePatchCountAndTorch100PercentWork() {
        assertTrue(LocketPatchOption.CUSTOM_CAPTION_PRESETS.isLive(),
                "CUSTOM_CAPTION_PRESETS must be marked live=true");
        assertTrue(LocketCameraProController.shouldApplyTorchStrengthPct(100),
                "Torch strength 100% must still apply to restore max brightness");
        assertTrue(LocketCameraProController.shouldApplyTorchStrengthPct(10));
        assertFalse(LocketCameraProController.shouldApplyTorchStrengthPct(9));
        assertFalse(LocketCameraProController.shouldApplyTorchStrengthPct(101));

        // Verify distinct patchGroup count across all 94 features equals 61 Morphe patches (60 default + 1 opt-in)
        java.util.Set<String> allGroups = new java.util.HashSet<>();
        for (LocketPatchFeature f : LocketPatchFeature.values()) {
            allGroups.add(f.patchGroup);
        }
        assertEquals(61, allGroups.size(), "Each of the 61 Morphe patches must map to 1 distinct patchGroup");
        assertEquals("settings_menu", LocketPatchFeature.KEEP_SCREEN_AWAKE.patchGroup);
        assertEquals("settings_menu", LocketPatchFeature.RECENTS_PRIVACY_SHIELD.patchGroup);

        // Verify getAppliedPatchCount() counts distinct groups without +1 inflation
        LocketPatchesSettings.resetAppliedForTest();
        LocketPatchesSettings.markApplied(LocketPatchFeature.KEEP_SCREEN_AWAKE);
        LocketPatchesSettings.markApplied(LocketPatchFeature.RECENTS_PRIVACY_SHIELD);
        assertEquals(1, LocketPatchesSettings.getAppliedPatchCount());
        for (LocketPatchFeature f : LocketPatchFeature.values()) {
            if (f != LocketPatchFeature.DISABLE_PLAY_STORE_UPDATES) {
                LocketPatchesSettings.markApplied(f);
            }
        }
        assertEquals(60, LocketPatchesSettings.getAppliedPatchCount());
        LocketPatchesSettings.resetAppliedForTest();
    }

    @Test
    void dialogOnStopSafetyRulesHold() throws IOException {
        Path extDir = null;
        File probe = new File("").getAbsoluteFile();
        for (int i = 0; i < 6 && probe != null; i++) {
            File direct = new File(probe, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension");
            if (direct.isDirectory()) {
                extDir = direct.toPath();
                break;
            }
            File nested = new File(probe, "locket-patches/extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension");
            if (nested.isDirectory()) {
                extDir = nested.toPath();
                break;
            }
            probe = probe.getParentFile();
        }
        assertTrue(extDir != null && Files.isDirectory(extDir), "Could not locate extension source directory");
        for (String name : new String[]{"LocketDraftDialog.java", "LocketOverlaySpooferDialog.java", "LocketMusicSpooferDialog.java"}) {
            String src = new String(Files.readAllBytes(extDir.resolve(name)), StandardCharsets.UTF_8);
            int idx = src.indexOf("protected void onStop()");
            if (idx >= 0) {
                int end = src.indexOf("}", idx);
                String body = src.substring(idx, Math.max(idx, end));
                assertFalse(body.contains("unregisterDialog"), name + " must not unregisterDialog inside onStop()");
                assertFalse(body.contains("activeDialogRef"), name + " must not clear activeDialogRef inside onStop()");
                assertFalse(body.contains("clearActiveRef"), name + " must not call clearActiveRef inside onStop()");
            }
        }
    }

    // -------------------------------------------------------------------------
    // LocketGridDrawable — Cover screen swipe-down top bar gesture math
    // -------------------------------------------------------------------------

    @Test
    void coverWindowMetricsClassifiesAutoAlwaysAndOffAccurately() {
        // Z Flip 5 cover: 720x748 @ 320dpi -> 360x374 dp (ratio 1.04 < 1.35)
        assertTrue(LocketGridDrawable.isCoverWindowMetrics("auto", 360f, 374f));
        // Unfolded tall phone: 1080x2160 @ 420dpi -> 411x823 dp (ratio 2.0 >= 1.35 && height >= 560)
        assertFalse(LocketGridDrawable.isCoverWindowMetrics("auto", 411f, 823f));
        // Short window (< 560dp) activates in auto
        assertTrue(LocketGridDrawable.isCoverWindowMetrics("auto", 360f, 520f));
        // Always & Off overrides
        assertTrue(LocketGridDrawable.isCoverWindowMetrics("always", 411f, 823f));
        assertFalse(LocketGridDrawable.isCoverWindowMetrics("off", 360f, 374f));
        // Degenerate zero bounds
        assertFalse(LocketGridDrawable.isCoverWindowMetrics("auto", 0f, 374f));
    }

    @Test
    void coverHeaderSwipeMathRevealsOnDownwardOnlyAndDismissesCleanly() {
        // Downward > 44dp with vertical ratio > 1.4x -> REVEAL
        assertEquals(LocketGridDrawable.COVER_SWIPE_ACTION_REVEAL,
                LocketGridDrawable.evaluateCoverHeaderSwipe(10f, 50f, false));
        // Exact boundary 44dp is NOT > 44dp
        assertEquals(LocketGridDrawable.COVER_SWIPE_ACTION_NONE,
                LocketGridDrawable.evaluateCoverHeaderSwipe(0f, 44f, false));
        // Upward swipe when hidden NEVER reveals (preserves swipe-up to History)
        assertEquals(LocketGridDrawable.COVER_SWIPE_ACTION_NONE,
                LocketGridDrawable.evaluateCoverHeaderSwipe(0f, -80f, false));
        // Horizontal / diagonal swipe ignored (50dp down, 40dp sideways -> 50 <= 40 * 1.4 = 56)
        assertEquals(LocketGridDrawable.COVER_SWIPE_ACTION_NONE,
                LocketGridDrawable.evaluateCoverHeaderSwipe(40f, 50f, false));
        // Already revealed: downward drag does nothing
        assertEquals(LocketGridDrawable.COVER_SWIPE_ACTION_NONE,
                LocketGridDrawable.evaluateCoverHeaderSwipe(0f, 60f, true));
        // Already revealed: upward drag < -36dp -> HIDE
        assertEquals(LocketGridDrawable.COVER_SWIPE_ACTION_HIDE,
                LocketGridDrawable.evaluateCoverHeaderSwipe(8f, -40f, true));
        // Already revealed: small upward jitter (-20dp) ignored
        assertEquals(LocketGridDrawable.COVER_SWIPE_ACTION_NONE,
                LocketGridDrawable.evaluateCoverHeaderSwipe(0f, -20f, true));
        // Already revealed: horizontal pager swipes (left to Chat / right to Polls) -> HIDE
        assertEquals(LocketGridDrawable.COVER_SWIPE_ACTION_HIDE,
                LocketGridDrawable.evaluateCoverHeaderSwipe(-60f, 0f, true));
        assertEquals(LocketGridDrawable.COVER_SWIPE_ACTION_HIDE,
                LocketGridDrawable.evaluateCoverHeaderSwipe(60f, 0f, true));
        // Already revealed: small horizontal jitter (<= 36dp) ignored
        assertEquals(LocketGridDrawable.COVER_SWIPE_ACTION_NONE,
                LocketGridDrawable.evaluateCoverHeaderSwipe(25f, 0f, true));
        // Hidden: horizontal pager swipes NEVER reveal or intercept (preserves Chat/Polls swipe)
        assertEquals(LocketGridDrawable.COVER_SWIPE_ACTION_NONE,
                LocketGridDrawable.evaluateCoverHeaderSwipe(-60f, 0f, false));
        assertEquals(LocketGridDrawable.COVER_SWIPE_ACTION_NONE,
                LocketGridDrawable.evaluateCoverHeaderSwipe(60f, 0f, false));

        // Outside tap below top bar (density=2.0, statusBar=48px, barBottom=48+128=176px)
        assertTrue(LocketGridDrawable.shouldDismissCoverHeaderOnOutsideTap(
                true, 260f, 265f, 180f, 184f, 48f, 2f));
        // Tap inside top bar (y=100 <= 176) must NOT dismiss (lets Avatar/Friends/Polls taps fire!)
        assertFalse(LocketGridDrawable.shouldDismissCoverHeaderOnOutsideTap(
                true, 100f, 102f, 180f, 181f, 48f, 2f));
        // Drag > 12dp slop is NOT an outside tap
        assertFalse(LocketGridDrawable.shouldDismissCoverHeaderOnOutsideTap(
                true, 260f, 300f, 180f, 180f, 48f, 2f));
        // When hidden, outside tap never triggers
        assertFalse(LocketGridDrawable.shouldDismissCoverHeaderOnOutsideTap(
                false, 260f, 260f, 180f, 180f, 48f, 2f));

        // Touch tracking gate: hidden requires unobstructed PreviewView hit; revealed tracks anywhere
        // so tapping History button, right rail, or outside area always dismisses cleanly.
        assertFalse(LocketGridDrawable.shouldTrackCoverHeaderTouch(false, false));
        assertTrue(LocketGridDrawable.shouldTrackCoverHeaderTouch(false, true));
        assertTrue(LocketGridDrawable.shouldTrackCoverHeaderTouch(true, false));
        assertTrue(LocketGridDrawable.shouldTrackCoverHeaderTouch(true, true));

        // Edge-to-edge API 35 top inset resolution: picks system/cutout inset even when frameTop == 0
        assertEquals(48f, LocketGridDrawable.computeCoverStatusBarTopPx(0, 48, 0, 2f));
        assertEquals(72f, LocketGridDrawable.computeCoverStatusBarTopPx(0, 48, 72, 2f));
        // Bogus oversized frame top (>= 96dp) is ignored
        assertEquals(48f, LocketGridDrawable.computeCoverStatusBarTopPx(300, 48, 0, 2f));
        // With resolved 48px status inset @ 2.0x, bottom of 54dp top bar (156px) stays inside 176px bar zone
        assertFalse(LocketGridDrawable.shouldDismissCoverHeaderOnOutsideTap(
                true, 152f, 152f, 350f, 350f,
                LocketGridDrawable.computeCoverStatusBarTopPx(0, 48, 0, 2f), 2f));
    }

    // -------------------------------------------------------------------------
    // LocketBookmarksStore & LocketHistoryFilterDialog — pure JVM JSON & sanitizers
    // -------------------------------------------------------------------------

    @Test
    void bookmarksStorePureJsonAndSanitizerHelpers(@TempDir Path tempDir) {
        assertEquals("{}", LocketBookmarksStore.buildUidMapJson(null));
        assertEquals("{}", LocketBookmarksStore.buildUidMapJson(java.util.Collections.emptyList()));
        assertEquals(
                "{\"uid_1\":1,\"uid\\\"2\":1}",
                LocketBookmarksStore.buildUidMapJson(java.util.Arrays.asList("uid_1", "   ", "uid\"2"))
        );

        assertTrue(LocketBookmarksStore.isSafeHttpsUrl("https://firebasestorage.googleapis.com/v0/b/a.jpg"));
        assertFalse(LocketBookmarksStore.isSafeHttpsUrl(null));
        assertFalse(LocketBookmarksStore.isSafeHttpsUrl("http://example.com/a.jpg"));
        assertFalse(LocketBookmarksStore.isSafeHttpsUrl("file:///etc/passwd"));
        assertFalse(LocketBookmarksStore.isSafeHttpsUrl("javascript:alert(1)"));
        assertFalse(LocketBookmarksStore.isSafeHttpsUrl("https://example.com/a\nb.jpg"));

        assertEquals("abc_123-XYZ", LocketBookmarksStore.sanitizeFileStem("abc_123-XYZ"));
        assertEquals(".._.._etc_passwd".replace('.', '_'), LocketBookmarksStore.sanitizeFileStem("../../etc/passwd"));
        assertEquals("bookmark", LocketBookmarksStore.sanitizeFileStem(null));
        assertEquals(64, LocketBookmarksStore.sanitizeFileStem(repeat('z', 100)).length());

        // Path confinement: strictly inside mediaDir only
        File mediaDir = tempDir.resolve("media").toFile();
        File siblingDir = tempDir.resolve("media_evil").toFile();
        assertTrue(LocketBookmarksStore.isPathConfinedToDir(new File(mediaDir, "mom_1.jpg"), mediaDir));
        assertFalse(LocketBookmarksStore.isPathConfinedToDir(mediaDir, mediaDir));
        assertFalse(LocketBookmarksStore.isPathConfinedToDir(new File(mediaDir, "../index.json"), mediaDir));
        assertFalse(LocketBookmarksStore.isPathConfinedToDir(new File(siblingDir, "mom_1.jpg"), mediaDir));
        assertFalse(LocketBookmarksStore.isPathConfinedToDir(null, mediaDir));
        assertFalse(LocketBookmarksStore.isPathConfinedToDir(new File(mediaDir, "a.jpg"), null));

        LocketBookmarksStore.BookmarkEntry entry = new LocketBookmarksStore.BookmarkEntry(
                "mom_1",
                "user_1",
                "https://firebasestorage.googleapis.com/thumb.jpg",
                "http://insecure.example.com/vid.mp4",
                "hello \"world\"\nline2",
                1700000000L,
                "grp_1",
                1700000005000L,
                "/data/thumb.jpg",
                ""
        );
        assertFalse(entry.isVideo(), "Insecure http:// video URL must be stripped");
        String serialized = LocketBookmarksStore.serializeIndexJson(java.util.Collections.singletonList(entry));
        assertTrue(serialized.contains("\"canonicalUid\":\"mom_1\""));
        assertTrue(serialized.contains("\"caption\":\"hello \\\"world\\\"\\nline2\""));
        assertTrue(serialized.contains("\"videoUrl\":\"\""));
    }

    @Test
    void historyFilterDialogPureJsonAndDateRangeHelpers() {
        long nowSec = 1_750_000_000L;
        assertEquals(0L, LocketHistoryFilterDialog.resolveFromSeconds(LocketHistoryFilterDialog.RANGE_ANY, nowSec));
        assertEquals(nowSec - 86_400L, LocketHistoryFilterDialog.resolveFromSeconds(LocketHistoryFilterDialog.RANGE_TODAY, nowSec));
        assertEquals(nowSec - 7L * 86_400L, LocketHistoryFilterDialog.resolveFromSeconds(LocketHistoryFilterDialog.RANGE_7D, nowSec));
        assertEquals(nowSec - 30L * 86_400L, LocketHistoryFilterDialog.resolveFromSeconds(LocketHistoryFilterDialog.RANGE_30D, nowSec));

        String json = LocketHistoryFilterDialog.buildFilterJson(
                "  coffee \"latte\"  ",
                LocketHistoryFilterDialog.MEDIA_VIDEO,
                LocketHistoryFilterDialog.RANGE_7D,
                true,
                nowSec
        );
        assertTrue(json.contains("\"q\":\"coffee \\\"latte\\\"\""));
        assertTrue(json.contains("\"media\":\"video\""));
        assertTrue(json.contains("\"from\":" + (nowSec - 7L * 86_400L)));
        assertTrue(json.contains("\"fromSec\":" + (nowSec - 7L * 86_400L)));
        assertTrue(json.contains("\"bookmark\":true"));
        assertTrue(json.contains("\"bookmarked\":true"));

        String fallbackJson = LocketHistoryFilterDialog.buildFilterJson(null, "bogus", "bogus", false, nowSec);
        assertEquals("{\"q\":\"\",\"media\":\"all\",\"from\":0,\"fromSec\":0,\"bookmark\":false,\"bookmarked\":false}", fallbackJson);
    }

    // -------------------------------------------------------------------------
    // LocketRecipientStore — pure JVM JSON, presets lifecycle & payload export
    // -------------------------------------------------------------------------

    @Test
    void recipientStoreSelectionSerializationAndParsingHelpers() {
        // Empty selection returns empty payload
        LocketRecipientStore.Selection empty = new LocketRecipientStore.Selection(Collections.emptyList(), null);
        assertTrue(empty.isEmpty());
        assertTrue(empty.isEveryone());
        assertEquals("", empty.toPayloadJson());

        // Deduplicates friends, trims whitespace, preserves insertion order, escapes JSON chars
        LocketRecipientStore.Selection friendsSel = new LocketRecipientStore.Selection(
                Arrays.asList(" uid_a ", "uid\"b\\c", "uid_a", "   ", null),
                null
        );
        assertFalse(friendsSel.isEmpty());
        assertFalse(friendsSel.isEveryone());
        assertEquals(Arrays.asList("uid_a", "uid\"b\\c"), friendsSel.friends);
        assertNull(friendsSel.groupId);
        String friendsJson = friendsSel.toPayloadJson();
        assertEquals("{\"friends\":[\"uid_a\",\"uid\\\"b\\\\c\"],\"groupId\":null}", friendsJson);

        LocketRecipientStore.Selection reparsedFriends = LocketRecipientStore.parseSelectionJson(friendsJson);
        assertEquals(Arrays.asList("uid_a", "uid\"b\\c"), reparsedFriends.friends);
        assertNull(reparsedFriends.groupId);

        // ALL_FRIENDS_SENTINEL collapses list to single sentinel and marks isEveryone()
        LocketRecipientStore.Selection everyoneSel = new LocketRecipientStore.Selection(
                Arrays.asList("uid_1", LocketRecipientStore.ALL_FRIENDS_SENTINEL, "uid_2"),
                null
        );
        assertTrue(everyoneSel.isEveryone());
        assertEquals(Collections.singletonList(LocketRecipientStore.ALL_FRIENDS_SENTINEL), everyoneSel.friends);
        assertEquals("{\"friends\":[\"__ALL_FRIENDS__\"],\"groupId\":null}", everyoneSel.toPayloadJson());

        // Group selection clears friends array and escapes groupId
        LocketRecipientStore.Selection groupSel = LocketRecipientStore.parseSelectionJson(
                "{\"friends\":[\"uid_ignored\"],\"groupId\":\"grp_1\\\"x\"}"
        );
        assertFalse(groupSel.isEveryone());
        assertTrue(groupSel.friends.isEmpty());
        assertEquals("grp_1\"x", groupSel.groupId);
        assertEquals("{\"friends\":[],\"groupId\":\"grp_1\\\"x\"}", groupSel.toPayloadJson());

        // Invalid or empty JSON payloads return null safely
        assertNull(LocketRecipientStore.parseSelectionJson(null));
        assertNull(LocketRecipientStore.parseSelectionJson("   "));
        assertNull(LocketRecipientStore.parseSelectionJson("{not_json"));
        assertNull(LocketRecipientStore.parseSelectionJson("{\"friends\":[],\"groupId\":null}"));
    }

    @Test
    void recipientStorePresetLifecycleFallbackCapAndRoundtrip(@TempDir Path tempDir) throws IOException {
        File dir = tempDir.toFile();
        LocketRecipientStore.initDir(dir);
        try {
            assertTrue(LocketRecipientStore.listPresets(null).isEmpty());
            assertEquals("", LocketRecipientStore.getActivePresetName(null));
            assertEquals("", LocketRecipientStore.exportActivePayloadJsonForMode(LocketRecipientStore.MODE_REMEMBER_LAST));
            assertEquals("", LocketRecipientStore.exportActivePayloadJsonForMode(LocketRecipientStore.MODE_ACTIVE_PRESET));

            // Validation rejects blank name or empty recipients
            assertFalse(LocketRecipientStore.savePreset(null, "   ", Collections.singletonList("u1"), null));
            assertFalse(LocketRecipientStore.savePreset(null, "Empty", Collections.emptyList(), null));

            // Create first preset -> automatically becomes active
            assertTrue(LocketRecipientStore.savePreset(null, "Close \"Friends\"", Arrays.asList("u1", "u2", "u1"), null));
            assertEquals("Close \"Friends\"", LocketRecipientStore.getActivePresetName(null));
            assertEquals(1, LocketRecipientStore.listPresets(null).size());
            assertEquals(
                    "{\"friends\":[\"u1\",\"u2\"],\"groupId\":null}",
                    LocketRecipientStore.exportActivePayloadJsonForMode(LocketRecipientStore.MODE_ACTIVE_PRESET)
            );

            // Case-insensitive update replaces existing preset without duplicating and preserves active
            assertTrue(LocketRecipientStore.savePreset(null, "close \"friends\"", Collections.singletonList("u3"), null));
            assertEquals(1, LocketRecipientStore.listPresets(null).size());
            assertEquals("close \"friends\"", LocketRecipientStore.getActivePresetName(null));
            assertEquals(
                    "{\"friends\":[\"u3\"],\"groupId\":null}",
                    LocketRecipientStore.exportActivePayloadJsonForMode(LocketRecipientStore.MODE_ACTIVE_PRESET)
            );

            // Create second (group) preset and third (everyone) preset
            assertTrue(LocketRecipientStore.savePreset(null, "Squad", Collections.singletonList("ignored"), "grp_squad"));
            assertTrue(LocketRecipientStore.savePreset(
                    null, "Everyone", Collections.singletonList(LocketRecipientStore.ALL_FRIENDS_SENTINEL), null
            ));
            assertEquals(3, LocketRecipientStore.listPresets(null).size());

            // Rename active preset (delete old + save new + restore active)
            assertTrue(LocketRecipientStore.deletePreset(null, "close \"friends\""));
            // Deleting active preset falls back to first remaining preset ("Squad")
            assertEquals("Squad", LocketRecipientStore.getActivePresetName(null));
            assertEquals(
                    "{\"friends\":[],\"groupId\":\"grp_squad\"}",
                    LocketRecipientStore.exportActivePayloadJsonForMode(LocketRecipientStore.MODE_ACTIVE_PRESET)
            );
            assertTrue(LocketRecipientStore.savePreset(null, "Besties", Collections.singletonList("u3"), null));
            LocketRecipientStore.setActivePreset(null, "Besties");
            assertEquals("Besties", LocketRecipientStore.getActivePresetName(null));

            // Record last selection & verify MODE_REMEMBER_LAST vs MODE_ACTIVE_PRESET
            LocketRecipientStore.recordLastRecipients(null, "{\"friends\":[\"u9\",\"u10\"],\"groupId\":null}");
            assertEquals(
                    "{\"friends\":[\"u9\",\"u10\"],\"groupId\":null}",
                    LocketRecipientStore.exportActivePayloadJsonForMode(LocketRecipientStore.MODE_REMEMBER_LAST)
            );
            assertEquals(
                    "{\"friends\":[\"u3\"],\"groupId\":null}",
                    LocketRecipientStore.exportActivePayloadJsonForMode(LocketRecipientStore.MODE_ACTIVE_PRESET)
            );

            // Backup export -> synchronous import -> disk reload roundtrip
            String rawBackup = LocketRecipientStore.exportRawJson();
            assertTrue(rawBackup != null && rawBackup.contains("\"activePreset\":\"Besties\""));

            File dir2 = tempDir.resolve("reload_dir").toFile();
            LocketRecipientStore.initDir(dir2);
            LocketRecipientStore.importRawJson(null, rawBackup);
            // Re-init from disk to verify atomic write & reload
            LocketRecipientStore.initDir(dir2);
            assertEquals("Besties", LocketRecipientStore.getActivePresetName(null));
            assertEquals(3, LocketRecipientStore.listPresets(null).size());
            assertEquals(
                    "{\"friends\":[\"u9\",\"u10\"],\"groupId\":null}",
                    LocketRecipientStore.exportActivePayloadJsonForMode(LocketRecipientStore.MODE_REMEMBER_LAST)
            );
            assertEquals(
                    "{\"friends\":[\"u3\"],\"groupId\":null}",
                    LocketRecipientStore.exportActivePayloadJsonForMode(LocketRecipientStore.MODE_ACTIVE_PRESET)
            );

            // Deleting all presets clears activePresetName to ""
            for (LocketRecipientStore.Preset p : LocketRecipientStore.listPresets(null)) {
                assertTrue(LocketRecipientStore.deletePreset(null, p.name));
            }
            assertTrue(LocketRecipientStore.listPresets(null).isEmpty());
            assertEquals("", LocketRecipientStore.getActivePresetName(null));
            assertEquals("", LocketRecipientStore.exportActivePayloadJsonForMode(LocketRecipientStore.MODE_ACTIVE_PRESET));

            // MAX_PRESETS cap enforced
            for (int i = 0; i < LocketRecipientStore.MAX_PRESETS; i++) {
                assertTrue(LocketRecipientStore.savePreset(null, "P" + i, Collections.singletonList("u" + i), null));
            }
            assertFalse(LocketRecipientStore.savePreset(null, "Overflow", Collections.singletonList("u99"), null));

            // Corrupt JSON on disk resets cleanly without throwing
            File corruptDir = tempDir.resolve("corrupt_dir").toFile();
            assertTrue(corruptDir.mkdirs());
            Files.write(new File(corruptDir, LocketRecipientStore.FILE_NAME).toPath(),
                    "{broken json".getBytes(StandardCharsets.UTF_8));
            LocketRecipientStore.initDir(corruptDir);
            assertTrue(LocketRecipientStore.listPresets(null).isEmpty());
            assertNull(LocketRecipientStore.getLastSelection(null));
        } finally {
            LocketRecipientStore.awaitPendingIoForTest();
            LocketRecipientStore.initDir(null);
        }
    }

    // -------------------------------------------------------------------------
    // LocketShareReceiver — pure JVM payload schemas, limits & cache pruning
    // -------------------------------------------------------------------------

    @Test
    void shareReceiverBuildsExactImageAndVideoPayloadsAndEnforcesLimits(@TempDir Path tempDir) throws IOException {
        assertEquals(50L * 1024L * 1024L, LocketShareReceiver.MAX_SHARED_BYTES);
        assertEquals("", LocketShareReceiver.buildImagePayloadJson(null, 1080, 1920, "hi"));
        assertEquals("", LocketShareReceiver.buildVideoPayloadJson(null, 3.5d, 1024L, "hi"));

        File imgFile = tempDir.resolve("shared_photo.jpg").toFile();
        String imgJson = LocketShareReceiver.buildImagePayloadJson(
                imgFile, 1080, 1440, "Hello \"Locket\" \\\nline2\t!"
        );
        String expectedImgUri = LocketShareReceiver.escapeJsonString("file://" + imgFile.getAbsolutePath());
        assertEquals(
                "{\"type\":\"cameraRollImage\",\"uri\":\"" + expectedImgUri
                        + "\",\"width\":1080,\"height\":1440,\"crop\":null,"
                        + "\"caption\":\"Hello \\\"Locket\\\" \\\\\\nline2\\t!\"}",
                imgJson
        );
        assertFalse(imgJson.contains("draftId"), "Shared image payload must omit draftId");

        // Negative image dimensions clamp to 0 and oversized captions truncate cleanly
        String clampedImg = LocketShareReceiver.buildImagePayloadJson(imgFile, -50, -10, repeat('a', 6000));
        assertTrue(clampedImg.contains("\"width\":0,\"height\":0,\"crop\":null"));
        assertEquals(5000, LocketShareReceiver.sanitizeCaption(repeat('a', 6000)).length());

        File vidFile = tempDir.resolve("shared_clip.mp4").toFile();
        String vidJson = LocketShareReceiver.buildVideoPayloadJson(
                vidFile, 4.25d, 1_234_567L, "Clip \"caption\"\n!"
        );
        String expectedVidPath = LocketShareReceiver.escapeJsonString(vidFile.getAbsolutePath());
        String expectedVidUri = LocketShareReceiver.escapeJsonString("file://" + vidFile.getAbsolutePath());
        assertEquals(
                "{\"type\":\"capturedVideo\",\"croppedUri\":\"" + expectedVidPath
                        + "\",\"uri\":\"" + expectedVidUri
                        + "\",\"duration\":4.250,\"fileSize\":1234567,"
                        + "\"caption\":\"Clip \\\"caption\\\"\\n!\"}",
                vidJson
        );
        assertFalse(vidJson.contains("draftId"), "Shared video payload must omit draftId");

        // Whole-number duration formats cleanly; NaN/Infinity/negative sanitize to 0
        String wholeDur = LocketShareReceiver.buildVideoPayloadJson(vidFile, 6.0d, -99L, null);
        assertTrue(wholeDur.contains("\"duration\":6,\"fileSize\":0,\"caption\":\"\""));
        String nanDur = LocketShareReceiver.buildVideoPayloadJson(vidFile, Double.NaN, 512L, "");
        assertTrue(nanDur.contains("\"duration\":0,\"fileSize\":512"));
        String infDur = LocketShareReceiver.buildVideoPayloadJson(vidFile, Double.POSITIVE_INFINITY, 512L, "");
        assertTrue(infDur.contains("\"duration\":0,\"fileSize\":512"));

        // MIME helpers & extension resolution
        assertTrue(LocketShareReceiver.isImageMime("image/jpeg"));
        assertFalse(LocketShareReceiver.isImageMime("video/mp4"));
        assertTrue(LocketShareReceiver.isVideoMime("VIDEO/MP4"));
        assertEquals("image/*", LocketShareReceiver.resolveEffectiveMime("image/*", "application/octet-stream"));
        assertEquals("video/*", LocketShareReceiver.resolveEffectiveMime("video/*", "application/octet-stream"));
        assertEquals("image/png", LocketShareReceiver.resolveEffectiveMime("image/*", "image/png"));
        assertEquals("video/webm", LocketShareReceiver.resolveEffectiveMime("video/*", "video/webm"));
        assertEquals("image/webp", LocketShareReceiver.resolveEffectiveMime("*/*", "image/webp"));
        assertEquals("*/*", LocketShareReceiver.resolveEffectiveMime("*/*", "application/octet-stream"));
        assertEquals("image/jpeg", LocketShareReceiver.resolveEffectiveMime("image/jpeg", "application/octet-stream"));
        assertEquals(".png", LocketShareReceiver.resolveExtensionForMime("image/png", false));
        assertEquals(".webp", LocketShareReceiver.resolveExtensionForMime("image/webp", false));
        assertEquals(".heic", LocketShareReceiver.resolveExtensionForMime("image/heic", false));
        assertEquals(".jpg", LocketShareReceiver.resolveExtensionForMime("image/jpeg", false));
        assertEquals(".webm", LocketShareReceiver.resolveExtensionForMime("video/webm", true));
        assertEquals(".mov", LocketShareReceiver.resolveExtensionForMime("video/quicktime", true));
        assertEquals(".mp4", LocketShareReceiver.resolveExtensionForMime("video/mp4", true));

        // Cache pruning removes stale (>24h) and >5 excess files while keeping active target
        File cacheDir = tempDir.resolve("share_cache").toFile();
        assertTrue(cacheDir.mkdirs());
        long now = 1_800_000_000_000L;
        File stale = new File(cacheDir, "stale.jpg");
        Files.write(stale.toPath(), new byte[]{1});
        assertTrue(stale.setLastModified(now - 25L * 60L * 60L * 1000L));
        File keep = new File(cacheDir, "keep.jpg");
        Files.write(keep.toPath(), new byte[]{2});
        assertTrue(keep.setLastModified(now));
        for (int i = 0; i < 6; i++) {
            File f = new File(cacheDir, "recent_" + i + ".jpg");
            Files.write(f.toPath(), new byte[]{(byte) (i + 3)});
            assertTrue(f.setLastModified(now - (i + 1) * 10_000L));
        }
        LocketShareReceiver.pruneStaleCacheFiles(cacheDir, keep, now);
        assertFalse(stale.exists(), "Stale >24h file must be pruned");
        assertTrue(keep.exists(), "Current staged file must be kept");
        File[] remaining = cacheDir.listFiles();
        assertTrue(remaining != null && remaining.length == 5, "At most 5 cached share files should remain");
    }

    // -------------------------------------------------------------------------
    // LocketBookmarksStore — index roundtrip, spoofed-path rejection & cap eviction
    // -------------------------------------------------------------------------

    @Test
    void bookmarksStoreIndexRoundtripSpoofedPathRejectionAndCapEviction(@TempDir Path tempDir) throws IOException {
        // 1. parseMomentPayload(trustLocalPaths = false) MUST ignore spoofed local paths from JS
        String spoofedJsPayload = "{"
                + "\"canonical_uid\":\"mom_spoof\","
                + "\"user\":\"friend_42\","
                + "\"thumbnail_url\":\"https://firebasestorage.googleapis.com/t.jpg\","
                + "\"video_url\":\"https://firebasestorage.googleapis.com/v.mp4\","
                + "\"overlays\":[{\"data\":{\"text\":\"Overlay \\\"Hi\\\"\"}}],"
                + "\"date\":{\"_seconds\":1700001234},"
                + "\"group_id\":\"grp_9\","
                + "\"localImagePath\":\"/etc/passwd\","
                + "\"localVideoPath\":\"/data/user/0/com.locket.Locket/shared_prefs/secret.xml\""
                + "}";
        LocketBookmarksStore.BookmarkEntry untrusted =
                LocketBookmarksStore.parseMomentPayload(spoofedJsPayload, 1_700_002_000_000L, false);
        assertEquals("mom_spoof", untrusted.canonicalUid);
        assertEquals("friend_42", untrusted.userUid);
        assertEquals("https://firebasestorage.googleapis.com/t.jpg", untrusted.thumbnailUrl);
        assertEquals("https://firebasestorage.googleapis.com/v.mp4", untrusted.videoUrl);
        assertEquals("Overlay \"Hi\"", untrusted.caption);
        assertEquals(1700001234L, untrusted.dateSeconds);
        assertEquals("grp_9", untrusted.groupId);
        assertEquals(1_700_002_000_000L, untrusted.bookmarkedAtMs);
        assertEquals("", untrusted.localImagePath, "External JS payload must NOT inject localImagePath");
        assertEquals("", untrusted.localVideoPath, "External JS payload must NOT inject localVideoPath");
        assertTrue(untrusted.isVideo());

        // Default 2-arg overload also defaults to trustLocalPaths = false
        LocketBookmarksStore.BookmarkEntry defaultUntrusted =
                LocketBookmarksStore.parseMomentPayload(spoofedJsPayload, 1_700_002_000_000L);
        assertEquals("", defaultUntrusted.localImagePath);
        assertEquals("", defaultUntrusted.localVideoPath);

        // Trusted disk reload preserves local paths
        LocketBookmarksStore.BookmarkEntry trusted =
                LocketBookmarksStore.parseMomentPayload(spoofedJsPayload, 1_700_002_000_000L, true);
        assertEquals("/etc/passwd", trusted.localImagePath);
        assertEquals("/data/user/0/com.locket.Locket/shared_prefs/secret.xml", trusted.localVideoPath);

        // Malformed or missing-UID payloads return null safely
        assertNull(LocketBookmarksStore.parseMomentPayload("{broken", 1000L, false));
        assertNull(LocketBookmarksStore.parseMomentPayload("{\"caption\":\"no uid\"}", 1000L, false));

        // 2. Full index serialization -> parseIndexJson -> disk reload roundtrip
        LocketBookmarksStore.BookmarkEntry e1 = new LocketBookmarksStore.BookmarkEntry(
                "uid_a", "user_1", "https://firebasestorage.googleapis.com/a.jpg", "",
                "First \"cap\"\nline2 \\ end", 1700000100L, "", 1700000100000L,
                "/cache/uid_a.jpg", ""
        );
        LocketBookmarksStore.BookmarkEntry e2 = new LocketBookmarksStore.BookmarkEntry(
                "uid_b", "user_2", "https://firebasestorage.googleapis.com/b.jpg", "https://firebasestorage.googleapis.com/b.mp4",
                "Second cap", 1700000200L, "grp_2", 1700000200000L,
                "/cache/uid_b.jpg", "/cache/uid_b.mp4"
        );
        String indexJson = LocketBookmarksStore.serializeIndexJson(Arrays.asList(e1, e2));
        List<LocketBookmarksStore.BookmarkEntry> parsed = LocketBookmarksStore.parseIndexJson(indexJson);
        assertEquals(2, parsed.size());
        assertEquals(e1.canonicalUid, parsed.get(0).canonicalUid);
        assertEquals(e1.caption, parsed.get(0).caption);
        assertEquals(e1.localImagePath, parsed.get(0).localImagePath);
        assertEquals(e2.canonicalUid, parsed.get(1).canonicalUid);
        assertEquals(e2.videoUrl, parsed.get(1).videoUrl);
        assertEquals(e2.localVideoPath, parsed.get(1).localVideoPath);
        assertEquals(e2.groupId, parsed.get(1).groupId);

        // Disk reload via initDir + exportUidMapJson + newest-first listBookmarks
        File storeDir = tempDir.resolve(LocketBookmarksStore.DIR_NAME).toFile();
        assertTrue(storeDir.mkdirs());
        Files.write(new File(storeDir, LocketBookmarksStore.INDEX_FILE_NAME).toPath(),
                indexJson.getBytes(StandardCharsets.UTF_8));
        try {
            LocketBookmarksStore.initDir(tempDir.toFile());
            assertEquals(2, LocketBookmarksStore.getCount(null));
            assertTrue(LocketBookmarksStore.isBookmarked(null, "uid_a"));
            assertTrue(LocketBookmarksStore.isBookmarked(null, "uid_b"));
            assertFalse(LocketBookmarksStore.isBookmarked(null, "uid_missing"));
            assertEquals("{\"uid_a\":1,\"uid_b\":1}", LocketBookmarksStore.exportUidMapJson(null));
            List<LocketBookmarksStore.BookmarkEntry> sorted = LocketBookmarksStore.listBookmarks(null);
            assertEquals("uid_b", sorted.get(0).canonicalUid, "Newest bookmarkedAtMs must appear first");
            assertEquals("uid_a", sorted.get(1).canonicalUid);
        } finally {
            LocketBookmarksStore.initDir(null);
        }

        // 3. trimEntriesToCap FIFO eviction
        LinkedHashMap<String, LocketBookmarksStore.BookmarkEntry> capMap = new LinkedHashMap<>();
        for (int i = 1; i <= 5; i++) {
            LocketBookmarksStore.BookmarkEntry item = new LocketBookmarksStore.BookmarkEntry(
                    "uid_" + i, "u", "https://firebasestorage.googleapis.com/" + i + ".jpg", "", "",
                    1700000000L + i, "", 1700000000000L + i, "", ""
            );
            capMap.put(item.canonicalUid, item);
        }
        assertTrue(LocketBookmarksStore.trimEntriesToCap(capMap, 5).isEmpty());
        List<LocketBookmarksStore.BookmarkEntry> evicted = LocketBookmarksStore.trimEntriesToCap(capMap, 3);
        assertEquals(2, evicted.size());
        assertEquals("uid_1", evicted.get(0).canonicalUid);
        assertEquals("uid_2", evicted.get(1).canonicalUid);
        assertEquals(3, capMap.size());
        assertFalse(capMap.containsKey("uid_1"));
        assertFalse(capMap.containsKey("uid_2"));
        assertTrue(capMap.containsKey("uid_3"));
        assertTrue(capMap.containsKey("uid_5"));
    }

    @Test
    void bookmarksStoreCombinesCaptionsOverlaysSanitizesAndExportsSnapshots(@TempDir Path tempDir) throws IOException {
        // 1. Combines caption + multi-overlay texts (data.text, data.title, data.caption, alt_text), deduplicated
        String multiOverlayPayload = "{"
                + "\"canonical_uid\":\"mom_multi_1\","
                + "\"user\":\"friend_7\","
                + "\"thumbnail_url\":\"https://firebasestorage.googleapis.com/multi.jpg\","
                + "\"caption\":\"Morning coffee\","
                + "\"overlays\":["
                + "{\"type\":\"text\",\"data\":{\"text\":\"Morning coffee\",\"caption\":\"Latte art\"},\"localImagePath\":\"/etc/passwd\"},"
                + "{\"type\":\"weather\",\"alt_text\":\"22C Sunny\",\"data\":{\"title\":\"Tokyo\",\"text\":\"22C Sunny\",\"filePath\":\"/etc/shadow\"}},"
                + "{\"type\":\"music\",\"data\":{\"text\":\"latte art\",\"caption\":\"Now Playing\"}}"
                + "],"
                + "\"date\":{\"seconds\":1700005555},"
                + "\"group_id\":\"grp_coffee\""
                + "}";
        LocketBookmarksStore.BookmarkEntry parsed =
                LocketBookmarksStore.parseMomentPayload(multiOverlayPayload, 1_700_006_000_000L, false);
        assertEquals("Morning coffee · Latte art · 22C Sunny · Tokyo · Now Playing", parsed.caption);
        assertFalse(parsed.overlaysJson.isEmpty(), "overlaysJson must be persisted");
        assertFalse(parsed.overlaysJson.contains("/etc/passwd"), "Spoofable localImagePath must be stripped from overlaysJson");
        assertFalse(parsed.overlaysJson.contains("/etc/shadow"), "Spoofable filePath must be stripped from overlaysJson");

        // 2. Roundtrip overlaysJson through serializeIndexJson / parseIndexJson & backward compatibility when absent
        String indexJson = LocketBookmarksStore.serializeIndexJson(Collections.singletonList(parsed));
        assertTrue(indexJson.contains("\"overlaysJson\":"), "serializeIndexJson must persist overlaysJson");
        List<LocketBookmarksStore.BookmarkEntry> reloaded = LocketBookmarksStore.parseIndexJson(indexJson);
        assertEquals(1, reloaded.size());
        assertEquals(parsed.caption, reloaded.get(0).caption);
        assertEquals(parsed.overlaysJson, reloaded.get(0).overlaysJson);

        // Old index.json without overlaysJson falls back cleanly to ""
        String legacyIndexJson = "[{"
                + "\"canonicalUid\":\"mom_legacy\","
                + "\"userUid\":\"u_legacy\","
                + "\"thumbnailUrl\":\"https://firebasestorage.googleapis.com/leg.jpg\","
                + "\"videoUrl\":\"\","
                + "\"caption\":\"Legacy cap\","
                + "\"dateSeconds\":1700001000,"
                + "\"groupId\":\"\","
                + "\"bookmarkedAtMs\":1700001001000,"
                + "\"localImagePath\":\"\","
                + "\"localVideoPath\":\"\""
                + "}]";
        List<LocketBookmarksStore.BookmarkEntry> legacyReloaded = LocketBookmarksStore.parseIndexJson(legacyIndexJson);
        assertEquals(1, legacyReloaded.size());
        assertEquals("", legacyReloaded.get(0).overlaysJson);

        // sanitizeOverlaysJson rejects malformed strings and spoofed URIs (both file:/// and single-slash file:/)
        assertEquals("", LocketBookmarksStore.sanitizeOverlaysJson("not-json-array"));
        assertEquals("", LocketBookmarksStore.sanitizeOverlaysJson("[]"));
        String sanitizedStr = LocketBookmarksStore.sanitizeOverlaysJson(
                "[{\"type\":\"tag\",\"data\":{\"text\":\"Safe\",\"url\":\"file:///etc/passwd\",\"singleSlash\":\"file:/etc/passwd\",\"js\":\"javascript:alert(1)\"}}]"
        );
        assertTrue(sanitizedStr.contains("\"Safe\""));
        assertFalse(sanitizedStr.contains("file:///etc/passwd"));
        assertFalse(sanitizedStr.contains("file:/etc/passwd"));
        assertFalse(sanitizedStr.contains("javascript:alert(1)"));

        // 3. exportSnapshotsJson emits compact JSON array with file:// upgrade when cached image exists
        File localPhoto = tempDir.resolve("cached_photo.jpg").toFile();
        Files.write(localPhoto.toPath(), new byte[]{1, 2, 3, 4});
        LocketBookmarksStore.BookmarkEntry withLocal = parsed.withLocalPaths(localPhoto.getAbsolutePath(), "");
        assertEquals(parsed.overlaysJson, withLocal.overlaysJson, "withLocalPaths must preserve overlaysJson");

        File storeDir = tempDir.resolve(LocketBookmarksStore.DIR_NAME).toFile();
        assertTrue(storeDir.mkdirs());
        Files.write(
                new File(storeDir, LocketBookmarksStore.INDEX_FILE_NAME).toPath(),
                LocketBookmarksStore.serializeIndexJson(Arrays.asList(withLocal, legacyReloaded.get(0))).getBytes(StandardCharsets.UTF_8)
        );
        try {
            LocketBookmarksStore.initDir(tempDir.toFile());
            String snapshotsJson = LocketBookmarksStore.exportSnapshotsJson(null);
            List<Object> snapshots = LocketJsonParser.parseArray(snapshotsJson);
            assertEquals(2, snapshots.size());
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> first = (java.util.Map<String, Object>) snapshots.get(0);
            assertEquals("mom_multi_1", first.get("canonical_uid"));
            assertEquals("friend_7", first.get("user"));
            assertEquals("file://" + localPhoto.getAbsolutePath(), first.get("thumbnail_url"));
            assertEquals(parsed.caption, first.get("caption"));
            assertEquals("grp_coffee", first.get("group_id"));
            assertTrue(first.get("overlays") instanceof List);
            assertEquals(3, ((List<?>) first.get("overlays")).size());
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> firstDate = (java.util.Map<String, Object>) first.get("date");
            assertEquals(1700005555L, ((Number) firstDate.get("seconds")).longValue());

            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> second = (java.util.Map<String, Object>) snapshots.get(1);
            assertEquals("mom_legacy", second.get("canonical_uid"));
            assertEquals("https://firebasestorage.googleapis.com/leg.jpg", second.get("thumbnail_url"));
            assertTrue(second.get("overlays") instanceof List);
            assertEquals(0, ((List<?>) second.get("overlays")).size());
        } finally {
            LocketBookmarksStore.initDir(null);
        }
    }

    @Test
    void pillConfigVipMapRuntimeConstantsAndHistoryFilterModeHelpersWorkOnHeadlessJvm(@TempDir Path tempDir) {
        // 1. Pill config JSON under default active, toggled-off option, disabled feature, and paused state
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        LocketPatchesSettings.setPrefsForTest(prefs);
        try {
            Map<String, Object> defaultPill = LocketJsonParser.parseObject(LocketPatchesSettings.buildPillConfigJson());
            assertEquals(Boolean.TRUE, defaultPill.get("pill"));
            assertEquals(Boolean.TRUE, defaultPill.get("bm"));
            assertFalse(defaultPill.containsKey("b"));
            assertEquals(Boolean.TRUE, defaultPill.get("s"));
            assertEquals(Boolean.TRUE, defaultPill.get("v"));

            assertTrue(LocketPatchOption.isQuickActionPillOption(LocketPatchOption.SHOW_MOMENT_ACTION_PILL));
            assertTrue(LocketPatchOption.isQuickActionPillOption(LocketPatchOption.PILL_SHOW_BOOKMARK_ICON));
            assertTrue(LocketPatchOption.isQuickActionPillOption(LocketPatchOption.PILL_SHOW_SEARCH_ICON));
            assertTrue(LocketPatchOption.isQuickActionPillOption(LocketPatchOption.PILL_SHOW_VIP_ICON));
            assertFalse(LocketPatchOption.isQuickActionPillOption(LocketPatchOption.GRID_QUICK_TOGGLE));

            LocketPatchesSettings.setOptionBoolean(null, LocketPatchOption.PILL_SHOW_BOOKMARK_ICON, false);
            LocketPatchesSettings.setOptionBoolean(null, LocketPatchOption.PILL_SHOW_VIP_ICON, false);
            Map<String, Object> noBmVipPill = LocketJsonParser.parseObject(LocketPatchesSettings.buildPillConfigJson());
            assertEquals(Boolean.TRUE, noBmVipPill.get("pill"));
            assertEquals(Boolean.FALSE, noBmVipPill.get("bm"));
            assertEquals(Boolean.TRUE, noBmVipPill.get("s"));
            assertEquals(Boolean.FALSE, noBmVipPill.get("v"));
            LocketPatchesSettings.setOptionBoolean(null, LocketPatchOption.PILL_SHOW_BOOKMARK_ICON, true);

            LocketPatchesSettings.setOptionBoolean(null, LocketPatchOption.SHOW_MOMENT_ACTION_PILL, false);
            Map<String, Object> masterOffPill = LocketJsonParser.parseObject(LocketPatchesSettings.buildPillConfigJson());
            assertEquals(Boolean.FALSE, masterOffPill.get("pill"));

            LocketPatchesSettings.setOptionBoolean(null, LocketPatchOption.SHOW_MOMENT_ACTION_PILL, true);
            LocketPatchesSettings.setOptionBoolean(null, LocketPatchOption.PILL_SHOW_VIP_ICON, true);
            LocketPatchesSettings.setEnabled(null, LocketPatchFeature.BOOKMARKS_VAULT, false);
            Map<String, Object> featureDisabledPill = LocketJsonParser.parseObject(LocketPatchesSettings.buildPillConfigJson());
            assertEquals(Boolean.FALSE, featureDisabledPill.get("pill"));
            assertEquals(Boolean.FALSE, featureDisabledPill.get("bm"));
            assertEquals(Boolean.FALSE, featureDisabledPill.get("v"));

            LocketPatchesSettings.setEnabled(null, LocketPatchFeature.BOOKMARKS_VAULT, true);
            prefs.edit().putBoolean(LocketPatchesSettings.KEY_PAUSED, true).apply();
            Map<String, Object> pausedPill = LocketJsonParser.parseObject(LocketPatchesSettings.buildPillConfigJson());
            assertEquals(Boolean.FALSE, pausedPill.get("pill"));
            assertEquals(Boolean.FALSE, pausedPill.get("bm"));
            assertEquals(Boolean.FALSE, pausedPill.get("v"));
        } finally {
            LocketPatchesSettings.setPrefsForTest(null);
        }

        // 2. VIP map export + LocketPatchesRuntime.addConfigConstants publishing & deduplication
        LocketVipStore.resetForTesting();
        LocketBookmarksStore.initDir(tempDir.toFile());
        LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.BOOKMARKS_VAULT, false);
        LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.BULK_SAVE_MOMENTS, false);
        try {
            assertEquals("{}", LocketVipStore.exportVipMapJson());
            LocketVipStore.setVip(null, "uid", true);
            assertEquals("{\"uid\":1}", LocketVipStore.exportVipMapJson());

            LocketVipStore.setVip(null, "friend_1", true);
            LocketVipStore.setVip(null, "friend\"2", true);
            String vipMapJson = LocketVipStore.exportVipMapJson();
            Map<String, Object> vipMap = LocketJsonParser.parseObject(vipMapJson);
            assertEquals(3, vipMap.size());
            assertEquals(1L, ((Number) vipMap.get("uid")).longValue());
            assertEquals(1L, ((Number) vipMap.get("friend_1")).longValue());
            assertEquals(1L, ((Number) vipMap.get("friend\"2")).longValue());
            assertEquals("saved", LocketVipStore.VIP_MAP_KEY);

            // Reset to single {"uid":1} to verify exact runtime constants output
            LocketVipStore.resetForTesting();
            LocketVipStore.setVip(null, "uid", true);
            LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.BOOKMARKS_VAULT, true);
            LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.BULK_SAVE_MOMENTS, true);

            PutCountingMap rtValues = new PutCountingMap();
            LocketPatchesRuntime.addConfigConstants(rtValues);
            assertTrue(rtValues.containsKey("pill"));
            assertTrue(rtValues.containsKey("snapshots"));
            assertTrue(rtValues.containsKey("bookmarks"));
            assertEquals("{\"uid\":1}", rtValues.get("saved"));
            assertEquals(1, rtValues.putCount("saved"),
                    "Runtime must publish 'saved' exactly once even when both BOOKMARKS_VAULT and BULK_SAVE_MOMENTS are active");
            assertEquals(LocketPatchesSettings.buildPillConfigJson(), rtValues.get("pill"));
            assertEquals("[]", rtValues.get("snapshots"));
            assertEquals("{}", rtValues.get("bookmarks"));
        } finally {
            LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.BOOKMARKS_VAULT, false);
            LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.BULK_SAVE_MOMENTS, false);
            LocketVipStore.resetForTesting();
            LocketBookmarksStore.initDir(null);
        }

        // 3. HistoryFilterDialog mode helpers (bookmarks mode + search mode + clearSearchMode)
        try {
            LocketHistoryFilterDialog.clearBookmarksMode(null);
            LocketHistoryFilterDialog.clearSearchMode(null);
            assertFalse(LocketHistoryFilterDialog.isBookmarksModeActive());
            assertFalse(LocketHistoryFilterDialog.isSearchModeActive());

            LocketHistoryFilterDialog.toggleBookmarksFeedMode(null);
            assertTrue(LocketHistoryFilterDialog.isBookmarksModeActive());
            LocketHistoryFilterDialog.toggleBookmarksFeedMode(null);
            assertFalse(LocketHistoryFilterDialog.isBookmarksModeActive());

            LocketHistoryFilterDialog.setBookmarksFeedMode(null, true);
            assertTrue(LocketHistoryFilterDialog.isBookmarksModeActive());
            LocketHistoryFilterDialog.clearBookmarksMode(null);
            assertFalse(LocketHistoryFilterDialog.isBookmarksModeActive());

            LocketHistoryFilterDialog.applyFilter(
                    null, "coffee", LocketHistoryFilterDialog.MEDIA_VIDEO, LocketHistoryFilterDialog.RANGE_7D, true
            );
            assertTrue(LocketHistoryFilterDialog.isSearchModeActive());
            assertTrue(LocketHistoryFilterDialog.isBookmarksModeActive());
            LocketHistoryFilterDialog.clearSearchMode(null);
            assertFalse(LocketHistoryFilterDialog.isSearchModeActive());
            assertTrue(LocketHistoryFilterDialog.isBookmarksModeActive(),
                    "clearSearchMode must preserve bookmarks feed mode");
        } finally {
            LocketHistoryFilterDialog.clearBookmarksMode(null);
            LocketHistoryFilterDialog.clearSearchMode(null);
        }
    }

    // -------------------------------------------------------------------------
    // LocketBridgeDispatcher — headless pure-JVM route classification
    // -------------------------------------------------------------------------

    @Test
    void bridgeDispatcherConsumesBookmarksAndFilterCommandsSafely(@TempDir Path tempDir) {
        // 1. Unrelated / null inputs return false
        assertFalse(LocketBridgeDispatcher.dispatch("unrelated_event"));
        assertFalse(LocketBridgeDispatcher.dispatch(null));

        // 2. Unapplied feature routes consume locket: prefix cleanly without touching store or MainLooper
        LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.BOOKMARKS_VAULT, false);
        LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.HISTORY_SEARCH_FILTER, false);
        LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.BULK_SAVE_MOMENTS, false);
        LocketHistoryFilterDialog.clearBookmarksMode(null);
        LocketHistoryFilterDialog.clearSearchMode(null);
        try {
            LocketBookmarksStore.initDir(tempDir.toFile());
            String payload = "{\"canonical_uid\":\"mom_bridge_1\",\"caption\":\"Bridge cap\",\"date\":{\"_seconds\":1700000100}}";
            assertTrue(LocketBridgeDispatcher.dispatch("locket:open:bookmarks"));
            assertTrue(LocketBridgeDispatcher.dispatch("locket:open:history_filter"));
            assertTrue(LocketBridgeDispatcher.dispatch("locket:open:bookmarks_mode"));
            assertTrue(LocketBridgeDispatcher.dispatch("locket:open:clear_bookmarks"));
            assertTrue(LocketBridgeDispatcher.dispatch("locket:open:clear_search"));
            assertTrue(LocketBridgeDispatcher.dispatch("locket:open:vip_confirm:friend_42"));
            assertTrue(LocketBridgeDispatcher.dispatch("locket:bookmark:" + payload));
            assertFalse(LocketBookmarksStore.isBookmarked(null, "mom_bridge_1"),
                    "Unapplied BOOKMARKS_VAULT must not mutate bookmarks store");
            assertFalse(LocketHistoryFilterDialog.isBookmarksModeActive(),
                    "Unapplied BOOKMARKS_VAULT must not toggle bookmarks feed mode");

            // 3. Applied routes toggle bookmarks and dispatch open:* commands safely on pure JVM
            LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.BOOKMARKS_VAULT, true);
            LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.HISTORY_SEARCH_FILTER, true);

            assertTrue(LocketBridgeDispatcher.dispatch("locket:bookmark:" + payload));
            assertTrue(LocketBookmarksStore.isBookmarked(null, "mom_bridge_1"));
            assertTrue(LocketBridgeDispatcher.dispatch("locket:bookmark:" + payload));
            assertFalse(LocketBookmarksStore.isBookmarked(null, "mom_bridge_1"));

            assertTrue(LocketBridgeDispatcher.dispatch("locket:open:bookmarks"));
            assertTrue(LocketBridgeDispatcher.dispatch("locket:open:history_filter"));
            assertTrue(LocketBridgeDispatcher.dispatch("locket:open:bookmarks_mode"));
            assertTrue(LocketHistoryFilterDialog.isBookmarksModeActive());
            assertTrue(LocketBridgeDispatcher.dispatch("locket:open:clear_bookmarks"));
            assertFalse(LocketHistoryFilterDialog.isBookmarksModeActive());
            assertTrue(LocketBridgeDispatcher.dispatch("locket:open:clear_search"));
            assertTrue(LocketBridgeDispatcher.dispatch("locket:open:vip_confirm:friend_42"));
            assertTrue(LocketBridgeDispatcher.dispatch("locket:open:vip_confirm:"));
        } finally {
            LocketHistoryFilterDialog.clearBookmarksMode(null);
            LocketHistoryFilterDialog.clearSearchMode(null);
            LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.BOOKMARKS_VAULT, false);
            LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.HISTORY_SEARCH_FILTER, false);
            LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.BULK_SAVE_MOMENTS, false);
            LocketBookmarksStore.initDir(null);
        }
    }

    @Test
    void topViewfinderPillIconsAndGeometryRespectSettingsAndBounds() {
        assertEquals(9, LocketGridDrawable.BTN_PILL_BOOKMARKS);
        assertEquals(10, LocketGridDrawable.BTN_PILL_SEARCH);

        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        LocketPatchesSettings.setPrefsForTest(prefs);
        LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.BOOKMARKS_VAULT, true);
        LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.HISTORY_SEARCH_FILTER, true);
        try {
            assertArrayEquals(
                    new int[]{LocketGridDrawable.BTN_PILL_BOOKMARKS, LocketGridDrawable.BTN_PILL_SEARCH},
                    LocketGridDrawable.resolveTopPillIcons()
            );
            assertEquals(0, LocketGridDrawable.resolveTopPillIcons(true).length);
            assertArrayEquals(
                    new int[]{LocketGridDrawable.BTN_PILL_BOOKMARKS, LocketGridDrawable.BTN_PILL_SEARCH},
                    LocketGridDrawable.resolveTopPillIcons(false)
            );

            assertFalse(LocketGridDrawable.isCoverLayoutEnabled());
            LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.COVER_SCREEN_LAYOUT, true);
            assertTrue(LocketGridDrawable.isCoverLayoutEnabled());
            LocketPatchesSettings.setEnabled(null, LocketPatchFeature.COVER_SCREEN_LAYOUT, false);
            assertFalse(LocketGridDrawable.isCoverLayoutEnabled());
            LocketPatchesSettings.setEnabled(null, LocketPatchFeature.COVER_SCREEN_LAYOUT, true);
            prefs.edit().putBoolean(LocketPatchesSettings.KEY_PAUSED, true).apply();
            assertFalse(LocketGridDrawable.isCoverLayoutEnabled());
            prefs.edit().putBoolean(LocketPatchesSettings.KEY_PAUSED, false).apply();

            LocketPatchesSettings.setOptionBoolean(null, LocketPatchOption.PILL_SHOW_BOOKMARK_ICON, false);
            assertArrayEquals(
                    new int[]{LocketGridDrawable.BTN_PILL_SEARCH},
                    LocketGridDrawable.resolveTopPillIcons()
            );

            LocketPatchesSettings.setOptionBoolean(null, LocketPatchOption.PILL_SHOW_SEARCH_ICON, false);
            assertEquals(0, LocketGridDrawable.resolveTopPillIcons().length);

            LocketPatchesSettings.setOptionBoolean(null, LocketPatchOption.PILL_SHOW_BOOKMARK_ICON, true);
            LocketPatchesSettings.setOptionBoolean(null, LocketPatchOption.PILL_SHOW_SEARCH_ICON, true);
            LocketPatchesSettings.setOptionBoolean(null, LocketPatchOption.SHOW_MOMENT_ACTION_PILL, false);
            assertEquals(0, LocketGridDrawable.resolveTopPillIcons().length);

            LocketPatchesSettings.setOptionBoolean(null, LocketPatchOption.SHOW_MOMENT_ACTION_PILL, true);
            prefs.edit().putBoolean(LocketPatchesSettings.KEY_PAUSED, true).apply();
            assertEquals(0, LocketGridDrawable.resolveTopPillIcons().length);

            prefs.edit().putBoolean(LocketPatchesSettings.KEY_PAUSED, false).apply();
            LocketPatchesSettings.setEnabled(null, LocketPatchFeature.BOOKMARKS_VAULT, false);
            assertArrayEquals(
                    new int[]{LocketGridDrawable.BTN_PILL_SEARCH},
                    LocketGridDrawable.resolveTopPillIcons()
            );
        } finally {
            LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.COVER_SCREEN_LAYOUT, false);
            LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.BOOKMARKS_VAULT, false);
            LocketPatchesSettings.setAppliedForTest(LocketPatchFeature.HISTORY_SEARCH_FILTER, false);
            LocketPatchesSettings.setPrefsForTest(null);
        }

        assertEquals(0, LocketGridDrawable.computeTopPillRect(0f, 1920f, 3f, 2).length);
        assertEquals(0, LocketGridDrawable.computeTopPillRect(1080f, 0f, 3f, 2).length);
        assertEquals(0, LocketGridDrawable.computeTopPillRect(1080f, 1920f, 3f, 0).length);

        float[] pill = LocketGridDrawable.computeTopPillRect(1080f, 1920f, 3f, 2);
        assertEquals(4, pill.length);
        assertEquals(540f, (pill[0] + pill[2]) * 0.5f, 0.01f);
        assertEquals(72f, pill[1], 0.01f);
        assertEquals(246f, pill[2] - pill[0], 0.01f);
        assertEquals(102f, pill[3] - pill[1], 0.01f);

        float[] slot0 = LocketGridDrawable.computeTopPillIconRect(1080f, 1920f, 3f, 0, 2);
        float[] slot1 = LocketGridDrawable.computeTopPillIconRect(1080f, 1920f, 3f, 1, 2);
        assertEquals(4, slot0.length);
        assertEquals(4, slot1.length);
        assertEquals(78f, slot0[2] - slot0[0], 0.01f);
        assertEquals(78f, slot0[3] - slot0[1], 0.01f);
        assertEquals(30f, slot1[0] - slot0[2], 0.01f);
        assertTrue(slot0[0] > pill[0] && slot1[2] < pill[2]);
        assertEquals(0, LocketGridDrawable.computeTopPillIconRect(1080f, 1920f, 3f, -1, 2).length);
        assertEquals(0, LocketGridDrawable.computeTopPillIconRect(1080f, 1920f, 3f, 2, 2).length);
    }

    // -------------------------------------------------------------------------
    // Binary fixture helpers
    // -------------------------------------------------------------------------

    private static final class PutCountingMap extends LinkedHashMap<String, Object> {
        private final Map<String, Integer> counts = new HashMap<>();

        @Override
        public Object put(String key, Object value) {
            counts.put(key, counts.getOrDefault(key, 0) + 1);
            return super.put(key, value);
        }

        int putCount(String key) {
            return counts.getOrDefault(key, 0);
        }
    }

    private static final class InMemorySharedPreferences implements SharedPreferences {
        private final Map<String, Object> data = new HashMap<>();

        @Override
        public Map<String, ?> getAll() {
            return new HashMap<>(data);
        }

        @Override
        public String getString(String key, String defValue) {
            Object v = data.get(key);
            return v instanceof String ? (String) v : defValue;
        }

        @Override
        @SuppressWarnings("unchecked")
        public Set<String> getStringSet(String key, Set<String> defValues) {
            Object v = data.get(key);
            return v instanceof Set ? (Set<String>) v : defValues;
        }

        @Override
        public int getInt(String key, int defValue) {
            Object v = data.get(key);
            return v instanceof Integer ? (Integer) v : defValue;
        }

        @Override
        public long getLong(String key, long defValue) {
            Object v = data.get(key);
            return v instanceof Long ? (Long) v : defValue;
        }

        @Override
        public float getFloat(String key, float defValue) {
            Object v = data.get(key);
            return v instanceof Float ? (Float) v : defValue;
        }

        @Override
        public boolean getBoolean(String key, boolean defValue) {
            Object v = data.get(key);
            return v instanceof Boolean ? (Boolean) v : defValue;
        }

        @Override
        public boolean contains(String key) {
            return data.containsKey(key);
        }

        @Override
        public Editor edit() {
            return new Editor() {
                private final Map<String, Object> pending = new HashMap<>();
                private boolean clearFirst;

                @Override
                public Editor putString(String key, String value) {
                    pending.put(key, value);
                    return this;
                }

                @Override
                public Editor putStringSet(String key, Set<String> values) {
                    pending.put(key, values);
                    return this;
                }

                @Override
                public Editor putInt(String key, int value) {
                    pending.put(key, value);
                    return this;
                }

                @Override
                public Editor putLong(String key, long value) {
                    pending.put(key, value);
                    return this;
                }

                @Override
                public Editor putFloat(String key, float value) {
                    pending.put(key, value);
                    return this;
                }

                @Override
                public Editor putBoolean(String key, boolean value) {
                    pending.put(key, value);
                    return this;
                }

                @Override
                public Editor remove(String key) {
                    pending.put(key, this);
                    return this;
                }

                @Override
                public Editor clear() {
                    clearFirst = true;
                    return this;
                }

                @Override
                public boolean commit() {
                    if (clearFirst) {
                        data.clear();
                    }
                    for (Map.Entry<String, Object> e : pending.entrySet()) {
                        if (e.getValue() == this || e.getValue() == null) {
                            data.remove(e.getKey());
                        } else {
                            data.put(e.getKey(), e.getValue());
                        }
                    }
                    return true;
                }

                @Override
                public void apply() {
                    commit();
                }
            };
        }

        @Override
        public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        }

        @Override
        public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        }
    }

    private static final class NoOpProgressListener implements LocketBulkSaveManager.ProgressListener {
        @Override
        public void onProgress(int processed, int total, int downloaded, int skipped, int failed) {
        }

        @Override
        public void onFinished(int downloaded, int skipped, int failed, boolean cancelled) {
        }
    }

    private static final class Segment {
        final int marker;
        final byte[] payload;

        Segment(int marker, byte[] payload) {
            this.marker = marker;
            this.payload = payload;
        }
    }

    private static Segment jpegSeg(int marker, byte[] payload) {
        return new Segment(marker, payload);
    }

    private static byte[] buildJpeg(Segment[] segments, byte[] sosEntropyAndEoi) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(0xFF);
        out.write(0xD8); // SOI
        for (Segment s : segments) {
            int len = s.payload.length + 2;
            out.write(0xFF);
            out.write(s.marker);
            out.write((len >> 8) & 0xFF);
            out.write(len & 0xFF);
            out.write(s.payload);
        }
        out.write(0xFF);
        out.write(0xDA); // SOS
        out.write(sosEntropyAndEoi);
        return out.toByteArray();
    }

    private static byte[] mp4Box(String type4cc, byte[] payload) {
        byte[] t = type4cc.getBytes(StandardCharsets.US_ASCII);
        int code = ((t[0] & 0xFF) << 24) | ((t[1] & 0xFF) << 16) | ((t[2] & 0xFF) << 8) | (t[3] & 0xFF);
        return mp4BoxRaw(code, payload);
    }

    private static byte[] mp4BoxRaw(int typeCode, byte[] payload) {
        ByteBuffer bb = ByteBuffer.allocate(8 + payload.length).order(ByteOrder.BIG_ENDIAN);
        bb.putInt(8 + payload.length);
        bb.putInt(typeCode);
        bb.put(payload);
        return bb.array();
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] out = new byte[a.length + b.length];
        System.arraycopy(a, 0, out, 0, a.length);
        System.arraycopy(b, 0, out, a.length, b.length);
        return out;
    }

    private static boolean containsBytes(byte[] haystack, byte[] needle) {
        if (needle.length == 0 || needle.length > haystack.length) {
            return false;
        }
        outer:
        for (int i = 0; i <= haystack.length - needle.length; i++) {
            for (int j = 0; j < needle.length; j++) {
                if (haystack[i + j] != needle[j]) {
                    continue outer;
                }
            }
            return true;
        }
        return false;
    }

    @Test
    void searchFilterMemoizesFriendNamesAndChatExporterCachesMetadataAndBuildsParameterizedGroupWhereClause() {
        // 1. LocketBulkSaveManager.filterMomentsForSearch short-circuits caption/UID matches and works repeatedly
        List<LocketBulkSaveManager.MomentItem> moments = Arrays.asList(
                new LocketBulkSaveManager.MomentItem("m1", "uid_alice", "", "https://firebasestorage.googleapis.com/1.jpg", 1_700_000_000_000L, "Match Caption"),
                new LocketBulkSaveManager.MomentItem("m2", "uid_bob", "https://firebasestorage.googleapis.com/2.mp4", "", 1_700_000_500_000L, "Other text"),
                new LocketBulkSaveManager.MomentItem("m3", "uid_bob", "", "https://firebasestorage.googleapis.com/3.jpg", 1_700_001_000_000L, "Match Caption")
        );
        List<LocketBulkSaveManager.MomentItem> hits = LocketBulkSaveManager.filterMomentsForSearch(
                null, moments, "match caption", LocketBulkSaveManager.MediaFilter.ALL, 10
        );
        assertEquals(2, hits.size());
        assertEquals("m3", hits.get(0).uid);
        assertEquals("m1", hits.get(1).uid);

        // 2. ExportThread caches unsentCount & lastTimestampMs on construction
        List<LocketChatExporter.ExportMessage> msgs = Arrays.asList(
                new LocketChatExporter.ExportMessage("1", "u1", "Alice", "hi", 1000L, false),
                new LocketChatExporter.ExportMessage("2", "u2", "Bob", "bye", 5000L, true)
        );
        LocketChatExporter.ExportThread thread = new LocketChatExporter.ExportThread("group:g1", true, "Friends", msgs);
        assertEquals(1, thread.unsentCount());
        assertEquals(5000L, thread.lastTimestampMs());
        LocketChatExporter.ThreadSummary summary = thread.toSummary();
        assertEquals(1, summary.unsentCount);
        assertEquals(5000L, summary.lastTimestampMs);

        // 3. Parameterized SQLite WHERE builder separates group: / raw IDs vs DM-only selections
        List<String> args = new ArrayList<>();
        assertEquals("", LocketChatExporter.buildGroupIdWhereClause("group_id", Collections.emptySet(), args));
        assertTrue(args.isEmpty());

        args.clear();
        assertNull(LocketChatExporter.buildGroupIdWhereClause("group_id", Collections.singleton("dm:u123"), args));

        args.clear();
        String where = LocketChatExporter.buildGroupIdWhereClause(
                "group_id",
                new LinkedHashSet<>(Arrays.asList("group:g1", "dm:u123", "g'; DROP TABLE messages;--")),
                args
        );
        assertEquals(" WHERE \"group_id\" IN (?,?)", where);
        assertEquals(Arrays.asList("g1", "g'; DROP TABLE messages;--"), args);
    }

    private static String repeat(char c, int count) {
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
}
