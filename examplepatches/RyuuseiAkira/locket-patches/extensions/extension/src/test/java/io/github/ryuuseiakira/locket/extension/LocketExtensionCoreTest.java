// extensions/extension/src/test/java/io/github/ryuuseiakira/locket/extension/LocketExtensionCoreTest.java
// Java / JUnit 5 (Pure JVM 11, zero Android runtime mocks) / Core extension scrubber, search, listener & sanitizer tests

package io.github.ryuuseiakira.locket.extension;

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
    // Binary fixture helpers
    // -------------------------------------------------------------------------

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

    private static String repeat(char c, int count) {
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
}
