// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketWave6Test.java
// Java / JUnit 4 / Unit tests for Wave 6 privacy, display refresh, cache, photo studio, caption studio, bitrate, and backup fixes

package app.zaxor.extension.locket;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class LocketWave6Test {

    @Test
    public void notificationPrivacyResolvesModesAndBilingualPlaceholders() {
        assertEquals(LocketNotificationPrivacy.MODE_LOCKSCREEN, LocketNotificationPrivacy.normalizeMode(null));
        assertEquals(LocketNotificationPrivacy.MODE_LOCKSCREEN, LocketNotificationPrivacy.normalizeMode("lockscreen"));
        assertEquals(LocketNotificationPrivacy.MODE_ALWAYS, LocketNotificationPrivacy.normalizeMode("always"));

        assertEquals("Bạn có hoạt động mới", LocketNotificationPrivacy.resolvePlaceholderBody("generic", true));
        assertEquals("New Locket activity", LocketNotificationPrivacy.resolvePlaceholderBody("generic", false));
        assertEquals("Thông báo mới", LocketNotificationPrivacy.resolvePlaceholderBody("minimal", true));
        assertEquals("New notification", LocketNotificationPrivacy.resolvePlaceholderBody("minimal", false));
        assertEquals("• • •", LocketNotificationPrivacy.resolvePlaceholderBody("dots", true));
    }

    @Test
    public void displayRefreshSelectsHighestMatchingResolutionMode() {
        int[] ids = {1, 2, 3, 4};
        int[] widths = {1220, 1220, 1220, 1080};
        int[] heights = {2712, 2712, 2712, 2400};
        float[] rates = {60.0f, 90.0f, 120.0f, 144.0f};

        assertEquals(3, LocketDisplayRefresh.selectBestDisplayModeId(ids, widths, heights, rates, 1220, 2712, "max"));
        assertEquals(2, LocketDisplayRefresh.selectBestDisplayModeId(ids, widths, heights, rates, 1220, 2712, "hz90"));
        assertEquals(1, LocketDisplayRefresh.selectBestDisplayModeId(ids, widths, heights, rates, 1220, 2712, "hz60"));
    }

    @Test
    public void cacheManagerClassifiesAndFormatsSizesCleanly() {
        assertEquals("image", LocketCacheManager.classifyCacheName("image_manager_disk_cache"));
        assertEquals("image", LocketCacheManager.classifyCacheName("glide_cache"));
        assertEquals("video", LocketCacheManager.classifyCacheName("exoplayer-video-cache"));
        assertEquals("video", LocketCacheManager.classifyCacheName("media_clip.mp4"));
        assertEquals("temp", LocketCacheManager.classifyCacheName("media_123.jpg"));
        assertEquals("temp", LocketCacheManager.classifyCacheName("mrousavy_camera_tmp"));
        assertEquals("other", LocketCacheManager.classifyCacheName("okhttp_cache"));

        assertEquals("0 KB", LocketCacheManager.formatBytes(0L));
        assertEquals("512 KB", LocketCacheManager.formatBytes(512L * 1024L));
        assertEquals("12.5 MB", LocketCacheManager.formatBytes((long) (12.5 * 1024 * 1024)));
    }

    @Test
    public void photoProcessorBlendsFilterIntensityAndSupportsNewFrames() {
        float[] vivid = LocketPhotoProcessor.getFilterColorMatrix(LocketPhotoProcessor.FILTER_IOS_VIVID);
        assertNotNull(vivid);
        float[] half = LocketPhotoProcessor.blendColorMatrix(vivid, 50);
        assertEquals(1.09f, half[0], 0.001f);
        assertEquals(2.0f, half[4], 0.001f);
        float[] zero = LocketPhotoProcessor.blendColorMatrix(vivid, 0);
        assertNull("Intensity 0% must skip creating a ColorFilter", zero);
        float[] full = LocketPhotoProcessor.blendColorMatrix(vivid, 100);
        assertEquals(vivid[0], full[0], 0.0001f);

        float[] polaroidDateRect = LocketPhotoProcessor.computeNoCropForegroundRect(1080, 1920, 1440, LocketPhotoProcessor.FIT_POLAROID_DATE);
        assertTrue("Polaroid + Auto Date must reserve bottom chin for date label", polaroidDateRect[3] < 1440f * 0.90f);
        float[] cinemaRect = LocketPhotoProcessor.computeNoCropForegroundRect(1920, 1080, 1440, LocketPhotoProcessor.FIT_CINEMA_MATTE);
        assertTrue("Cinema Matte must pad left and right edges", cinemaRect[0] > 40f && cinemaRect[2] < 1400f);
    }

    @Test
    public void captionStudioParsesSerializesAndMergesCustomCards() {
        List<LocketCaptionPresets.CustomCard> cards = Arrays.asList(
                new LocketCaptionPresets.CustomCard("🔥", "Đi chill thui", "#FF512F", "#F09819"),
                new LocketCaptionPresets.CustomCard("☕", "Cà phê sáng", "#3E2723", "#795548")
        );
        String spec = LocketCaptionPresets.serializeCustomCards(cards);
        List<LocketCaptionPresets.CustomCard> parsed = LocketCaptionPresets.parseCustomCards(spec);
        assertEquals(2, parsed.size());
        assertEquals("Đi chill thui", parsed.get(0).text);
        assertEquals("#FF512F", parsed.get(0).fromHex);

        String jsonVi = LocketCaptionPresets.buildOverlayItemsJson(true, true, spec, true);
        assertTrue(jsonVi.contains("Đi chill thui"));
        assertTrue(jsonVi.contains("Cà phê sáng"));
        assertTrue(jsonVi.contains("⭐ Tự tạo"));

        String jsonEn = LocketCaptionPresets.buildOverlayItemsJson(true, true, spec, false);
        assertTrue(jsonEn.contains("⭐ Custom"));

        // Control chars are stripped and long captions are capped safely.
        String longText = "012345678901234567890123456789012345678901234567890123456789";
        LocketCaptionPresets.CustomCard sanitized = new LocketCaptionPresets.CustomCard("✨\u0007", longText + "\u0000\b", "#112233", "#445566");
        assertEquals(LocketCaptionPresets.MAX_TEXT_LENGTH, sanitized.text.length());
        assertFalse(sanitized.emoji.contains("\u0007"));
        assertFalse(sanitized.text.contains("\u0000"));
    }

    @Test
    public void videoHelperResolvesCustomBitrateOrAdaptiveAuto() {
        assertEquals(0, LocketVideoHelper.resolveCustomBitrateBps(0));
        assertEquals(500_000, LocketVideoHelper.resolveCustomBitrateBps(200));
        assertEquals(1_000_000, LocketVideoHelper.resolveCustomBitrateBps(1000));
        assertEquals(4_000_000, LocketVideoHelper.resolveCustomBitrateBps(4000));
        assertEquals(8_000_000, LocketVideoHelper.resolveCustomBitrateBps(12000));
    }

    @Test
    public void cleanWidgetViewArraysAndScreenFlashSanitizerInvariantsHold() {
        assertTrue(LocketCleanWidget.CAPTION_VIEW_NAMES.length >= 12);
        assertTrue(LocketCleanWidget.SENDER_AVATAR_VIEW_NAMES.length >= 1);
        assertTrue(LocketCleanWidget.BADGE_VIEW_NAMES.length >= 3);
        assertTrue(LocketCleanWidget.FRAME_VIEW_NAMES.length >= 4);
        assertTrue(Arrays.asList(LocketCleanWidget.FRAME_VIEW_NAMES).contains("locket_remote_frame"));
        assertTrue(Arrays.asList(LocketCleanWidget.FRAME_VIEW_NAMES).contains("locket_frame"));
        assertEquals(0.45f, LocketScreenFlash.sanitizeSavedBrightness(0.45f), 0.001f);
        assertTrue(LocketScreenFlash.sanitizeSavedBrightness(1.0f) < 0f);
    }

    @Test
    public void everyFeatureAndOptionHasNonEmptyTitlesAndSubtitles() {
        for (LocketPatchFeature feature : LocketPatchFeature.values()) {
            assertNotNull(feature.id);
            assertTrue("Missing English title for " + feature.id,
                    feature.title != null && !feature.title.trim().isEmpty());
            assertTrue("Missing English subtitle for " + feature.id,
                    feature.subtitle != null && !feature.subtitle.trim().isEmpty());
        }
        for (LocketPatchOption option : LocketPatchOption.values()) {
            assertNotNull(option.id);
            assertTrue("Missing English title for option " + option.id,
                    option.title != null && !option.title.trim().isEmpty());
            assertTrue("Missing English subtitle for option " + option.id,
                    option.subtitle != null && !option.subtitle.trim().isEmpty());
        }
    }

    @Test
    public void isolatedProcessGuardIsJvmSafe() {
        assertFalse(LocketPatchesSettings.isIsolatedProcess());
    }
}
