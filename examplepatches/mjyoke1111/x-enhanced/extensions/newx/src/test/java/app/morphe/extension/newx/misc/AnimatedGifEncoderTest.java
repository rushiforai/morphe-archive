package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public final class AnimatedGifEncoderTest {
    @Test
    public void encodesValidLoopingTwoFrameGif89a() throws Exception {
        int width = 8;
        int height = 6;
        int[] frame1 = new int[width * height];
        int[] frame2 = new int[width * height];
        Arrays.fill(frame1, 0xFFFF0000); // red
        Arrays.fill(frame2, 0xFF0000FF); // blue

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        AnimatedGifEncoder encoder = new AnimatedGifEncoder();
        encoder.setRepeat(0);
        encoder.setDelay(70);
        encoder.setQuality(10);
        encoder.start(out);
        encoder.addFramePixels(frame1, width, height);
        encoder.addFramePixels(frame2, width, height);
        encoder.finish();

        byte[] gif = out.toByteArray();
        assertTrue("GIF output unexpectedly small", gif.length > 800);
        assertEquals("GIF89a", new String(gif, 0, 6, StandardCharsets.US_ASCII));
        // Logical screen width & height (little-endian uint16 at bytes 6..9)
        assertEquals(width, (gif[6] & 0xFF) | ((gif[7] & 0xFF) << 8));
        assertEquals(height, (gif[8] & 0xFF) | ((gif[9] & 0xFF) << 8));
        // Trailer byte 0x3B
        assertEquals(0x3B, gif[gif.length - 1] & 0xFF);
        // NETSCAPE2.0 looping application extension present
        String ascii = new String(gif, StandardCharsets.ISO_8859_1);
        assertTrue(ascii.contains("NETSCAPE2.0"));
    }

    @Test
    public void scalesDimensionsAndComputesFrameCountWithinBounds() {
        assertArrayEquals(new int[]{480, 270}, Mp4ToGifConverter.scaledDimensions(1920, 1080, 480));
        assertArrayEquals(new int[]{270, 480}, Mp4ToGifConverter.scaledDimensions(1080, 1920, 480));
        assertArrayEquals(new int[]{320, 240}, Mp4ToGifConverter.scaledDimensions(320, 240, 480));
        assertEquals(15, Mp4ToGifConverter.computeFrameCount(1_000L));
        assertEquals(120, Mp4ToGifConverter.computeFrameCount(30_000L));
        assertEquals(1, Mp4ToGifConverter.computeFrameCount(0L));
    }

    @Test
    public void identifiesGifConversionTargetsOnlyForTweetVideoUrls() {
        String gifUrl = "https://video.twimg.com/tweet_video/AbCdEf123.mp4";
        assertTrue(DownloadRemuxer.isGifConversionTarget(gifUrl, "clip.gif", "image/gif"));
        assertTrue(DownloadRemuxer.isGifConversionTarget(gifUrl, "clip.GIF", null));
        assertFalse(DownloadRemuxer.isGifConversionTarget(gifUrl, "clip.mp4", "video/mp4"));
        assertFalse(DownloadRemuxer.isGifConversionTarget(
                "https://video.twimg.com/ext_tw_video/1/vid/clip.mp4",
                "clip.gif",
                "image/gif"
        ));
    }

    @Test
    public void deltaEncodingReusesBuffersAndShrinksMostlyStaticFrames() throws Exception {
        int width = 32;
        int height = 24;
        int[] base = new int[width * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                base[y * width + x] = 0xFF000000 | ((x * 8) << 16) | ((y * 10) << 8) | 0x40;
            }
        }
        int[] minorChange = base.clone();
        minorChange[0] = 0xFF000000 | (255 << 16) | (255 << 8) | 0x40;

        ByteArrayOutputStream staticOut = new ByteArrayOutputStream();
        AnimatedGifEncoder staticEnc = new AnimatedGifEncoder();
        staticEnc.setRepeat(0);
        staticEnc.setDelayCs(7);
        staticEnc.setQuality(10);
        staticEnc.start(staticOut);
        staticEnc.addFramePixels(base, width, height);
        staticEnc.addFramePixels(minorChange, width, height);
        staticEnc.addFramePixels(minorChange, width, height);
        staticEnc.finish();

        ByteArrayOutputStream fullChangeOut = new ByteArrayOutputStream();
        AnimatedGifEncoder fullEnc = new AnimatedGifEncoder();
        fullEnc.setRepeat(0);
        fullEnc.setDelayCs(7);
        fullEnc.setQuality(10);
        fullEnc.start(fullChangeOut);
        int[] inverted = new int[width * height];
        for (int i = 0; i < inverted.length; i++) inverted[i] = 0xFF000000 | (~base[i] & 0x00FFFFFF);
        fullEnc.addFramePixels(base, width, height);
        fullEnc.addFramePixels(inverted, width, height);
        fullEnc.addFramePixels(base, width, height);
        fullEnc.finish();

        byte[] staticGif = staticOut.toByteArray();
        assertEquals("GIF89a", new String(staticGif, 0, 6, StandardCharsets.US_ASCII));
        assertEquals(0x3B, staticGif[staticGif.length - 1] & 0xFF);
        assertTrue("Expected delta-encoded GIF to be smaller than full-change GIF",
                staticGif.length < fullChangeOut.size());
    }

    @Test
    public void rejectsFrameDimensionsMismatchingLogicalScreen() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        AnimatedGifEncoder encoder = new AnimatedGifEncoder();
        encoder.start(out);
        encoder.addFramePixels(new int[8 * 6], 8, 6);
        assertThrows(IOException.class, () -> encoder.addFramePixels(new int[10 * 6], 10, 6));
    }

    @Test
    public void qualityPresetsConfigureResolutionFpsAndFrameCap() {
        assertEquals(Mp4ToGifConverter.QualityPreset.COMPACT,
                Mp4ToGifConverter.QualityPreset.fromSetting(DownloadSettings.GIF_QUALITY_COMPACT));
        assertEquals(Mp4ToGifConverter.QualityPreset.BALANCED,
                Mp4ToGifConverter.QualityPreset.fromSetting(DownloadSettings.GIF_QUALITY_BALANCED));
        assertEquals(Mp4ToGifConverter.QualityPreset.HIGH,
                Mp4ToGifConverter.QualityPreset.fromSetting(DownloadSettings.GIF_QUALITY_HIGH));
        assertEquals(Mp4ToGifConverter.QualityPreset.BALANCED,
                Mp4ToGifConverter.QualityPreset.fromSetting("unknown"));
        assertEquals(Mp4ToGifConverter.QualityPreset.BALANCED,
                Mp4ToGifConverter.QualityPreset.fromSetting(null));

        assertEquals(360, Mp4ToGifConverter.QualityPreset.COMPACT.maxDimensionPx);
        assertEquals(12, Mp4ToGifConverter.QualityPreset.COMPACT.targetFps);
        assertEquals(100, Mp4ToGifConverter.QualityPreset.COMPACT.maxFrames);

        assertEquals(480, Mp4ToGifConverter.QualityPreset.BALANCED.maxDimensionPx);
        assertEquals(15, Mp4ToGifConverter.QualityPreset.BALANCED.targetFps);
        assertEquals(120, Mp4ToGifConverter.QualityPreset.BALANCED.maxFrames);

        assertEquals(640, Mp4ToGifConverter.QualityPreset.HIGH.maxDimensionPx);
        assertEquals(20, Mp4ToGifConverter.QualityPreset.HIGH.targetFps);
        assertEquals(180, Mp4ToGifConverter.QualityPreset.HIGH.maxFrames);

        assertEquals(12, Mp4ToGifConverter.computeFrameCount(1_000L, Mp4ToGifConverter.QualityPreset.COMPACT));
        assertEquals(100, Mp4ToGifConverter.computeFrameCount(30_000L, Mp4ToGifConverter.QualityPreset.COMPACT));
        assertEquals(20, Mp4ToGifConverter.computeFrameCount(1_000L, Mp4ToGifConverter.QualityPreset.HIGH));
        assertEquals(180, Mp4ToGifConverter.computeFrameCount(30_000L, Mp4ToGifConverter.QualityPreset.HIGH));
    }

    @Test
    public void delayAccumulatorPreventsDriftAtNonIntegerCentisecondRates() {
        // 15 FPS = 66.6667 ms per frame = 6.6667 cs. Three frames must total exactly 20 cs (200 ms).
        Mp4ToGifConverter.DelayAccumulator acc = new Mp4ToGifConverter.DelayAccumulator();
        double frameMs = 1000.0 / 15.0;
        int totalCs = 0;
        for (int i = 0; i < 15; i++) {
            totalCs += acc.nextDelayCs(frameMs);
        }
        assertEquals(100, totalCs);

        // A dropped frame doubling the interval preserves overall elapsed duration.
        Mp4ToGifConverter.DelayAccumulator dropAcc = new Mp4ToGifConverter.DelayAccumulator();
        int d1 = dropAcc.nextDelayCs(frameMs * 2.0);
        int d2 = dropAcc.nextDelayCs(frameMs);
        assertEquals(20, d1 + d2);
    }

    @Test
    public void selectSourceFrameIndicesAreStrictlyIncreasingAndInRange() {
        int[] indices = Mp4ToGifConverter.selectSourceFrameIndices(300, 120);
        assertEquals(120, indices.length);
        assertEquals(0, indices[0]);
        for (int i = 1; i < indices.length; i++) {
            assertTrue(indices[i] > indices[i - 1]);
            assertTrue(indices[i] < 300);
        }
        assertArrayEquals(new int[]{0, 1, 2, 3}, Mp4ToGifConverter.selectSourceFrameIndices(4, 10));
        assertEquals(0, Mp4ToGifConverter.selectSourceFrameIndices(0, 10).length);
    }

    @Test
    public void gifSourceUrlMatchesOnlyTweetVideoMp4() {
        assertTrue(DownloadRemuxer.isGifSourceUrl("https://video.twimg.com/tweet_video/AbC123.mp4"));
        assertTrue(DownloadRemuxer.isGifSourceUrl("https://video.twimg.com/tweet_video/AbC123.mp4?tag=1"));
        assertFalse(DownloadRemuxer.isGifSourceUrl("https://video.twimg.com/ext_tw_video/1/vid/clip.mp4"));
        assertFalse(DownloadRemuxer.isGifSourceUrl("https://example.com/tweet_video/AbC123.mp4"));
        assertFalse(DownloadRemuxer.isGifSourceUrl(null));
    }
}
