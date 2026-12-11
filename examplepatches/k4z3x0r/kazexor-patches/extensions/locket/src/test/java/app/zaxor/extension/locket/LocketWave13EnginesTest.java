// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketWave13EnginesTest.java
// Java / JUnit 4 (Pure JVM) / Comprehensive tests for all 10 Wave 13 Engines + Upstream & Issue #12 Fixes

package app.zaxor.extension.locket;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class LocketWave13EnginesTest {

    @Test
    public void losslessPassthroughIsRestrictedToConfirmedH264Sources() {
        assertTrue(LocketVideoHelper.isSafePassthroughVideoMime("video/avc"));
        assertTrue(LocketVideoHelper.isSafePassthroughVideoMime(" VIDEO/AVC "));
        assertFalse(LocketVideoHelper.isSafePassthroughVideoMime("video/hevc"));
        assertFalse(LocketVideoHelper.isSafePassthroughVideoMime("video/x-vnd.on2.vp9"));
        assertFalse(LocketVideoHelper.isSafePassthroughVideoMime(null));
    }

    @Test
    public void media3UploadTranscodeRequestsAvcOutput() {
        TestTransformerBuilder builder = new TestTransformerBuilder();
        LocketVideoHelper.forceH264OutputMimeType(builder);
        assertEquals("video/avc", builder.videoMimeType);
    }

    @Test
    public void media3UploadTranscodeResolvesR8ObfuscatedVideoMimeSetter() {
        ObfuscatedTransformerBuilder builder = new ObfuscatedTransformerBuilder();
        LocketVideoHelper.forceH264OutputMimeType(builder);
        assertEquals("video/avc", builder.outputMime);
    }

    @Test
    public void media3UploadMimeConfigurationFailureIsNotSilentlyIgnored() {
        try {
            LocketVideoHelper.forceH264OutputMimeType(new Object());
            fail("Expected missing Media3 MIME setter to reject the transcode setup");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("AVC"));
        }
    }

    public static final class TestTransformerBuilder {
        String videoMimeType;

        public TestTransformerBuilder setVideoMimeType(String mimeType) {
            videoMimeType = mimeType;
            return this;
        }
    }

    public static final class ObfuscatedTransformerBuilder {
        String outputMime;

        public ObfuscatedTransformerBuilder f(String mimeType) {
            outputMime = mimeType;
            return this;
        }
    }

    @Test
    public void colorToneMatrixNeutralReturnsNullAndSlidersProduceValidMatrix() {
        assertNull(LocketColorToneEngine.buildToneMatrix(0, 0, 0, 0));
        float[] warm = LocketColorToneEngine.buildToneMatrix(30, 0, 20, 15);
        assertNotNull(warm);
        assertEquals(20, warm.length);
        // Warm shift boosts red channel relative to blue channel and matte fade lifts black floor (> 0).
        assertTrue(warm[0] > warm[12]);
        assertTrue(warm[4] > 0f);
        float[] contrast = LocketColorToneEngine.buildToneMatrix(0, 25, 0, 0);
        assertNotNull(contrast);
        assertTrue(contrast[0] > 1.2f);
        assertTrue(contrast[4] < 0f);
    }

    @Test
    public void lutCornerApproximatorBlendsSmoothlyWithAlpha() {
        float[] black = {0.05f, 0.04f, 0.08f};
        float[] red = {0.96f, 0.10f, 0.08f};
        float[] green = {0.08f, 0.94f, 0.10f};
        float[] blue = {0.06f, 0.12f, 0.95f};
        assertNull(LocketColorToneEngine.approximateLutAsColorMatrix(black, red, green, blue, 0f));
        float[] half = LocketColorToneEngine.approximateLutAsColorMatrix(black, red, green, blue, 0.5f);
        assertNotNull(half);
        assertEquals(20, half.length);
        assertTrue(half[4] > 0f && half[4] < 20f);
        // Verify affine LUT inverse round-trips cleanly back to identity (prevents double-LUT grading).
        float[] inv = LocketColorToneEngine.invertAffineColorMatrix(half);
        assertNotNull(inv);
        float[] prod = LocketColorToneEngine.concat4x5(inv, half);
        assertEquals(1f, prod[0], 0.002f);
        assertEquals(1f, prod[6], 0.002f);
        assertEquals(1f, prod[12], 0.002f);
        assertEquals(0f, prod[4], 0.05f);
    }

    @Test
    public void textStatusThemeColorsAndSizeScalesAreDeterministic() {
        for (String id : LocketTextStatusRenderer.THEME_IDS) {
            int[] pal = LocketTextStatusRenderer.resolveThemeColors(id);
            assertEquals("Theme " + id + " needs 5 palette colors", 5, pal.length);
        }
        assertEquals(LocketTextStatusRenderer.THEME_MIDNIGHT_GOLD, LocketTextStatusRenderer.normalizeTheme("unknown"));
        assertTrue(LocketTextStatusRenderer.resolveSizeScale("s") < LocketTextStatusRenderer.resolveSizeScale("m"));
        assertTrue(LocketTextStatusRenderer.resolveSizeScale("l") > LocketTextStatusRenderer.resolveSizeScale("m"));
        assertTrue(LocketTextStatusRenderer.resolveSizeScale("xl") > LocketTextStatusRenderer.resolveSizeScale("l"));
    }

    @Test
    public void opticalLensFxPixelAlgorithmsProduceDistinctValidOutputs() {
        int w = 32;
        int h = 32;
        int[] src = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int r = (x * 8) & 0xFF;
                int g = (y * 8) & 0xFF;
                int b = ((x + y) * 4) & 0xFF;
                src[y * w + x] = 0xFF000000 | (r << 16) | (g << 8) | b;
            }
        }
        int[] fisheye = LocketLensFxEngine.applyFisheyePixels(src, w, h, 0.85f);
        int[] bokeh = LocketLensFxEngine.applySelectiveBlurPixels(src, w, h, 0.85f, false);
        int[] tilt = LocketLensFxEngine.applySelectiveBlurPixels(src, w, h, 0.85f, true);
        int[] dispo = LocketLensFxEngine.applyDisposableLensPixels(src, w, h, 0.85f);
        int[] hdr = LocketLensFxEngine.applyBacklightHdrPixels(src, w, h, 0.85f);

        assertEquals(src.length, fisheye.length);
        assertEquals(src.length, bokeh.length);
        assertEquals(src.length, tilt.length);
        assertEquals(src.length, dispo.length);
        assertEquals(src.length, hdr.length);
        assertFalse(Arrays.equals(src, fisheye));
        assertFalse(Arrays.equals(src, bokeh));
        assertFalse(Arrays.equals(src, tilt));
        assertFalse(Arrays.equals(src, dispo));
        assertFalse(Arrays.equals(src, hdr));
        // Dark shadow pixel (0,0) gets lifted by Backlight HDR without losing alpha
        assertEquals(0xFF, (hdr[0] >>> 24) & 0xFF);
        assertTrue(((hdr[4 * w + 4] >>> 16) & 0xFF) >= ((src[4 * w + 4] >>> 16) & 0xFF));
    }

    @Test
    public void stickerItemTransformsClampSafelyAndHitTestMatchesCenter() {
        LocketStickerEngine.StickerItem item = new LocketStickerEngine.StickerItem(
                "rec_dot", "● REC", 0xFFE53935, 0xFFFFFFFF, null, 0.5f, 0.5f, 1.0f, 0f);
        assertTrue(LocketStickerEngine.hitTest(item, 0.52f, 0.48f));
        assertFalse(LocketStickerEngine.hitTest(item, 0.90f, 0.90f));
        item.applyTransformDelta(0.9f, -0.9f, 5.0f, 200f);
        assertEquals(0.96f, item.normX, 0.001f);
        assertEquals(0.04f, item.normY, 0.001f);
        assertEquals(2.8f, item.scale, 0.001f);
        assertTrue(item.rotationDeg >= -180f && item.rotationDeg <= 180f);
    }

    @Test
    public void boomerangSequenceLoopsForwardAndReverseSmoothly() {
        int[] seq = LocketReelEncoder.buildBoomerangSequence(4, 2);
        assertArrayEquals(new int[]{0, 1, 2, 3, 2, 1, 0, 1, 2, 3, 2, 1, 0}, seq);
        assertEquals(0, LocketReelEncoder.buildBoomerangSequence(0, 2).length);
        assertArrayEquals(new int[]{0}, LocketReelEncoder.buildBoomerangSequence(1, 2));
    }

    @Test
    public void videoVoiceFxPitchAndAudioAwareBitrateStayWithinBounds() {
        assertEquals(1.0f, LocketVideoAudioMixer.resolveVoiceFxPitch("off"), 0.001f);
        assertEquals(1.45f, LocketVideoAudioMixer.resolveVoiceFxPitch("chipmunk"), 0.001f);
        assertEquals(0.70f, LocketVideoAudioMixer.resolveVoiceFxPitch("deep_bass"), 0.001f);
        assertEquals(1.72f, LocketVideoAudioMixer.resolveVoiceFxPitch("helium"), 0.001f);
        assertEquals(1.24f, LocketVideoAudioMixer.resolveVoiceFxPitch("nightcore"), 0.001f);

        int bps15s = LocketVideoHelper.computeAudioAwareBitrateBps(15_000L, 128_000);
        int bps50s = LocketVideoHelper.computeAudioAwareBitrateBps(50_000L, 128_000);
        int bps120s = LocketVideoHelper.computeAudioAwareBitrateBps(120_000L, 128_000);
        int bps180s = LocketVideoHelper.computeAudioAwareBitrateBps(180_000L, 128_000);
        assertTrue(bps15s > bps120s);
        assertEquals(656_000, bps50s);
        assertTrue(bps120s < 200_000);
        assertEquals(80_000, bps180s);
        assertEquals(720, LocketVideoHelper.resolveAdaptiveLongEdgePx(2_000_000, 720));
        assertEquals(576, LocketVideoHelper.resolveAdaptiveLongEdgePx(1_200_000, 720));
        assertEquals(480, LocketVideoHelper.resolveAdaptiveLongEdgePx(800_000, 720));
        assertEquals(368, LocketVideoHelper.resolveAdaptiveLongEdgePx(500_000, 720));
    }

    @Test
    public void nowPlayingMapsYouTubeMusicReVancedSpotifyAndAppleMusicCorrectly() {
        assertEquals(LocketMusicSpoofer.PROVIDER_YOUTUBE_MUSIC,
                LocketNowPlayingSync.mapPackageToProvider("com.google.android.apps.youtube.music"));
        assertEquals(LocketMusicSpoofer.PROVIDER_YOUTUBE_MUSIC,
                LocketNowPlayingSync.mapPackageToProvider("app.rvx.android.apps.youtube.music"));
        assertEquals(LocketMusicSpoofer.PROVIDER_YOUTUBE_MUSIC,
                LocketNowPlayingSync.mapPackageToProvider("app.revanced.android.apps.youtube.music"));
        assertEquals(LocketMusicSpoofer.PROVIDER_SPOTIFY,
                LocketNowPlayingSync.mapPackageToProvider("com.spotify.music"));
        assertEquals(LocketMusicSpoofer.PROVIDER_SPOTIFY,
                LocketNowPlayingSync.mapPackageToProvider("com.spotify.music.x0r"));
        assertEquals(LocketMusicSpoofer.PROVIDER_APPLE_MUSIC,
                LocketNowPlayingSync.mapPackageToProvider("com.apple.android.music"));
        assertEquals("YouTube Music",
                LocketNowPlayingSync.formatPlayerDisplayName("app.rvx.android.apps.youtube.music"));
    }

    @Test
    public void scheduleStoreRoundTripsSortedJsonCleanly() {
        List<LocketScheduleStore.ScheduledItem> input = Arrays.asList(
                new LocketScheduleStore.ScheduledItem("s2", "Chúc ngủ ngon", "Crush", "/tmp/2.jpg", 2000L, true, false),
                new LocketScheduleStore.ScheduledItem("s1", "Sinh nhật vui vẻ!", "Bestie", "/tmp/1.jpg", 1000L, false, false)
        );
        String json = LocketScheduleStore.serializeJson(input);
        List<LocketScheduleStore.ScheduledItem> parsed = LocketScheduleStore.parseJson(json);
        assertEquals(2, parsed.size());
        assertEquals("s1", parsed.get(0).id);
        assertEquals("Sinh nhật vui vẻ!", parsed.get(0).caption);
        assertTrue(parsed.get(1).repeatDaily);
        // O(1) daily rollover must jump past ancient timestamps cleanly without spinning.
        long nowMs = 1_760_000_000_000L;
        long nextFromZero = LocketScheduleStore.advanceDailyTrigger(0L, nowMs);
        assertTrue(nextFromZero > nowMs + 30_000L);
        long nextFrom2000 = LocketScheduleStore.advanceDailyTrigger(946_684_800_000L, nowMs);
        assertTrue(nextFrom2000 > nowMs + 30_000L && nextFrom2000 <= nowMs + 86_430_000L);
    }

    @Test
    public void secretVaultSearchFiltersByCaptionAndMediaType() {
        List<LocketBulkSaveManager.MomentItem> items = Arrays.asList(
                new LocketBulkSaveManager.MomentItem("m1", "u_an", "", "https://a/1.jpg", 1000L, "Đà Lạt mưa lạnh quá"),
                new LocketBulkSaveManager.MomentItem("m2", "u_minh", "https://a/2.mp4", "https://a/2.jpg", 2000L, "Đi uống trà sữa"),
                new LocketBulkSaveManager.MomentItem("m3", "u_linh", "", "https://a/3.jpg", 3000L, "Cà phê sáng Đà Lạt")
        );
        List<LocketBulkSaveManager.MomentItem> dalat = LocketSecretVault.searchMoments(items, "đà lạt", LocketSecretVault.FILTER_ALL);
        assertEquals(2, dalat.size());
        assertEquals("m3", dalat.get(0).uid); // newest first
        List<LocketBulkSaveManager.MomentItem> videos = LocketSecretVault.searchMoments(items, "", LocketSecretVault.FILTER_VIDEOS);
        assertEquals(1, videos.size());
        assertEquals("m2", videos.get(0).uid);
        List<LocketBulkSaveManager.MomentItem> photos = LocketSecretVault.searchMoments(items, "", LocketSecretVault.FILTER_PHOTOS);
        assertEquals(2, photos.size());
    }

    @Test
    public void zaxorArchiveAes256GcmRoundTripAndTamperRejection() throws Exception {
        byte[] zip = LocketZaxorArchive.packZipEntries(
                "{\"schema\":1,\"features\":{\"background_blur\":true}}",
                "LUT_3D_SIZE 2\n0 0 0\n".getBytes(StandardCharsets.UTF_8),
                new byte[]{0, 1, 0, 0, 1, 2, 3, 4}
        );
        byte[] encrypted = LocketZaxorArchive.encryptBytes(zip, "KazeXor#2026!");
        assertTrue(encrypted.length > zip.length);
        assertEquals('Z', (char) encrypted[0]);
        assertEquals('X', (char) encrypted[1]);
        assertEquals('R', (char) encrypted[2]);
        assertEquals('1', (char) encrypted[3]);

        byte[] decrypted = LocketZaxorArchive.decryptBytes(encrypted, "KazeXor#2026!");
        assertArrayEquals(zip, decrypted);

        // Wrong passphrase must throw AEADBadTagException / GeneralSecurityException
        try {
            LocketZaxorArchive.decryptBytes(encrypted, "WrongPass123");
            fail("Expected decryption failure for wrong passphrase");
        } catch (GeneralSecurityException expected) {
            // PASS
        }

        // Tampered ciphertext byte must fail GCM authentication tag
        byte[] tampered = encrypted.clone();
        tampered[tampered.length - 1] ^= 0x01;
        try {
            LocketZaxorArchive.decryptBytes(tampered, "KazeXor#2026!");
            fail("Expected GCM tag authentication failure on tampered archive");
        } catch (GeneralSecurityException expected) {
            // PASS
        }

        // Tampered header salt/IV byte must ALSO fail GCM full-header AAD authentication
        byte[] headerTampered = encrypted.clone();
        headerTampered[8] ^= 0x01;
        try {
            LocketZaxorArchive.decryptBytes(headerTampered, "KazeXor#2026!");
            fail("Expected GCM AAD failure on tampered salt/IV header");
        } catch (GeneralSecurityException expected) {
            // PASS
        }

        // Short passphrase (<8 chars) must be rejected
        try {
            LocketZaxorArchive.decryptAndParseArchive(encrypted, "1234".toCharArray());
            fail("Expected short passphrase rejection");
        } catch (java.io.IOException expected) {
            // PASS
        }
    }

    @Test
    public void wave13FeaturesAndOptionsHaveFullVietnameseI18nCoverage() {
        LocketPatchFeature[] w13Features = {
                LocketPatchFeature.PRO_COLOR_TONE_STUDIO,
                LocketPatchFeature.TEXT_STATUS_STUDIO,
                LocketPatchFeature.OPTICAL_LENS_FX,
                LocketPatchFeature.STICKER_OVERLAY_EDITOR,
                LocketPatchFeature.BOOMERANG_SLIDESHOW,
                LocketPatchFeature.VIDEO_BGM_VOICE_FX,
                LocketPatchFeature.MUSIC_CAPTION_SPOOFER,
                LocketPatchFeature.SCHEDULED_LOCKET_QUEUE,
                LocketPatchFeature.MOMENT_SEARCH_VAULT,
                LocketPatchFeature.WIDGET_PRO_ENCRYPTED_BACKUP,
                LocketPatchFeature.KEEP_REACTION_ANIMATIONS,
                LocketPatchFeature.KEEP_HOLIDAY_CAPTIONS,
                LocketPatchFeature.WIDGET_BATTERY_THROTTLE,
                LocketPatchFeature.OFFLINE_CAPTION_MUSIC_HISTORY,
                LocketPatchFeature.HIGH_CONTRAST_CAMERA_HUD,
                LocketPatchFeature.GALLERY_PHOTO_UPLOAD,
        };
        assertEquals(131, LocketPatchFeature.values().length);
        assertEquals(163, LocketPatchOption.values().length);
        java.util.Locale prevLocale = java.util.Locale.getDefault();
        java.util.Locale.setDefault(new java.util.Locale("vi", "VN"));
        try {
            for (LocketPatchFeature f : w13Features) {
                String viTitle = LocketI18n.featureTitle(f);
                String viSub = LocketI18n.featureSubtitle(f);
                assertFalse("Missing VI title for " + f, viTitle.equals(f.title));
                assertFalse("Missing VI subtitle for " + f, viSub.equals(f.subtitle));
            }
            for (LocketPatchOption opt : LocketPatchOption.values()) {
                for (LocketPatchFeature f : w13Features) {
                    if (opt.feature == f) {
                        assertFalse("Missing VI option title for " + opt, LocketI18n.optionTitle(opt).equals(opt.title));
                        assertFalse("Missing VI option subtitle for " + opt, LocketI18n.optionSubtitle(opt).equals(opt.subtitle));
                        for (LocketPatchOption.Preset p : opt.presets) {
                            String viPreset = LocketI18n.presetLabel(opt, p);
                            assertNotNull("Null VI preset label for " + opt + ":" + p.value, viPreset);
                            assertFalse("Empty VI preset label for " + opt + ":" + p.value, viPreset.trim().isEmpty());
                        }
                    }
                }
            }
        } finally {
            java.util.Locale.setDefault(prevLocale);
        }
    }
}
