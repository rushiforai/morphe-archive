/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.shared.settings.StringSetting;

public final class AnimatedWebpEncoderTest {
    @Test
    public void muxesValidAnimatedRiffWebpContainerWithMultipleFrames() throws IOException {
        byte[] frame1Webp = syntheticWebp(chunk("VP8 ", new byte[]{1, 2, 3, 4, 5, 6}));
        byte[] frame2Webp = syntheticWebp(chunk("VP8L", new byte[]{10, 20, 30, 40, 50})); // odd payload (5)

        AnimatedWebpEncoder encoder = new AnimatedWebpEncoder(640, 480);
        encoder.addSingleFrameWebp(frame1Webp, 67);
        encoder.addSingleFrameWebp(frame2Webp, 70_000); // exercises multi-byte 24-bit LE duration

        byte[] out = encoder.toByteArray();

        // 1. RIFF header and exact file-size field (totalLen - 8)
        assertEquals("RIFF", fourCC(out, 0));
        assertEquals(out.length - 8L, readUint32LE(out, 4));
        assertEquals("WEBP", fourCC(out, 8));

        // 2. VP8X chunk at offset 12 (18 bytes total)
        assertEquals("VP8X", fourCC(out, 12));
        assertEquals(10L, readUint32LE(out, 16));
        assertEquals(0x02, out[20] & 0xFF); // Animation bit set, no alpha
        assertEquals(0, out[21] & 0xFF);
        assertEquals(0, out[22] & 0xFF);
        assertEquals(0, out[23] & 0xFF);
        assertEquals(639, readUint24LE(out, 24)); // canvasWidth - 1
        assertEquals(479, readUint24LE(out, 27)); // canvasHeight - 1

        // 3. ANIM chunk at offset 30 (14 bytes total)
        assertEquals("ANIM", fourCC(out, 30));
        assertEquals(6L, readUint32LE(out, 34));
        assertEquals(0L, readUint32LE(out, 38)); // bgColor = 0
        assertEquals(0, readUint16LE(out, 42));  // loopCount = 0 (infinite)

        // 4. First ANMF chunk at offset 44
        int offset = 44;
        assertEquals("ANMF", fourCC(out, offset));
        byte[] expectedPayload1 = AnimatedWebpEncoder.extractSingleFramePayload(frame1Webp);
        long anmf1Size = readUint32LE(out, offset + 4);
        assertEquals(16L + expectedPayload1.length, anmf1Size);
        assertEquals(0, readUint24LE(out, offset + 8));   // x = 0
        assertEquals(0, readUint24LE(out, offset + 11));  // y = 0
        assertEquals(639, readUint24LE(out, offset + 14)); // width - 1
        assertEquals(479, readUint24LE(out, offset + 17)); // height - 1
        assertEquals(67, readUint24LE(out, offset + 20));  // durationMs
        assertEquals(0x02, out[offset + 23] & 0xFF);       // blend=none, dispose=none
        assertArrayEquals(
                expectedPayload1,
                Arrays.copyOfRange(out, offset + 24, offset + 24 + expectedPayload1.length)
        );

        offset += 8 + (int) anmf1Size + ((int) anmf1Size & 1);

        // 5. Second ANMF chunk
        assertEquals("ANMF", fourCC(out, offset));
        byte[] expectedPayload2 = AnimatedWebpEncoder.extractSingleFramePayload(frame2Webp);
        long anmf2Size = readUint32LE(out, offset + 4);
        assertEquals(16L + expectedPayload2.length, anmf2Size);
        assertEquals(0, readUint24LE(out, offset + 8));
        assertEquals(0, readUint24LE(out, offset + 11));
        assertEquals(639, readUint24LE(out, offset + 14));
        assertEquals(479, readUint24LE(out, offset + 17));
        assertEquals(70_000, readUint24LE(out, offset + 20));
        assertEquals(0x02, out[offset + 23] & 0xFF);
        assertArrayEquals(
                expectedPayload2,
                Arrays.copyOfRange(out, offset + 24, offset + 24 + expectedPayload2.length)
        );

        offset += 8 + (int) anmf2Size + ((int) anmf2Size & 1);
        assertEquals("ANMF chunks must consume exact RIFF length", out.length, offset);
    }

    @Test
    public void padsOddLengthRawAnmfPayloadsToEvenRiffBoundary() throws IOException {
        byte[] oddRawPayload = new byte[]{'V', 'P', '8', ' ', 3, 0, 0, 0, 0x11, 0x22, 0x33}; // 11 bytes (odd)
        byte[] evenRawPayload = new byte[]{'V', 'P', '8', ' ', 2, 0, 0, 0, 0x44, 0x55};       // 10 bytes (even)

        AnimatedWebpEncoder encoder = new AnimatedWebpEncoder(320, 240);
        encoder.addFrame(oddRawPayload, 50);
        encoder.addFrame(evenRawPayload, 100);

        byte[] out = encoder.toByteArray();
        assertEquals(out.length - 8L, readUint32LE(out, 4));
        assertEquals("Total RIFF file length must be even", 0, out.length & 1);

        int anmf1Offset = 44;
        long anmf1Size = readUint32LE(out, anmf1Offset + 4);
        assertEquals(16L + 11L, anmf1Size);
        // Trailing RIFF pad byte after odd ANMF payload must be 0x00.
        assertEquals(0, out[anmf1Offset + 8 + (int) anmf1Size] & 0xFF);

        // Next ANMF chunk must start on the even byte immediately after the pad byte.
        int anmf2Offset = anmf1Offset + 8 + (int) anmf1Size + 1;
        assertEquals("ANMF", fourCC(out, anmf2Offset));
        assertEquals(16L + 10L, readUint32LE(out, anmf2Offset + 4));
        assertEquals(100, readUint24LE(out, anmf2Offset + 20));
        assertEquals(out.length, anmf2Offset + 8 + 26);
    }

    @Test
    public void extractsSingleFrameVp8AndVp8lAndAlphaPayloadsCleanly() throws IOException {
        // Simple VP8 with odd size (5 bytes)
        byte[] vp8Data = new byte[]{0x01, 0x02, 0x03, 0x04, 0x05};
        byte[] simpleVp8 = syntheticWebp(chunk("VP8 ", vp8Data));
        byte[] extractedVp8 = AnimatedWebpEncoder.extractSingleFramePayload(simpleVp8);
        assertEquals("VP8 ", fourCC(extractedVp8, 0));
        assertEquals(5L, readUint32LE(extractedVp8, 4));
        assertEquals(14, extractedVp8.length); // 8 + 5 + 1 pad
        assertEquals(0, extractedVp8[13] & 0xFF);
        assertArrayEquals(vp8Data, Arrays.copyOfRange(extractedVp8, 8, 13));

        // Simple VP8L with even size (4 bytes)
        byte[] vp8lData = new byte[]{0x2F, 0x10, 0x20, 0x30};
        byte[] simpleVp8l = syntheticWebp(chunk("VP8L", vp8lData));
        byte[] extractedVp8l = AnimatedWebpEncoder.extractSingleFramePayload(simpleVp8l);
        assertEquals("VP8L", fourCC(extractedVp8l, 0));
        assertEquals(4L, readUint32LE(extractedVp8l, 4));
        assertEquals(12, extractedVp8l.length);
        assertArrayEquals(vp8lData, Arrays.copyOfRange(extractedVp8l, 8, 12));

        // Extended VP8X + ICCP + ALPH (odd 3 bytes) + VP8 (odd 5 bytes) + trailing EXIF
        byte[] vp8xStub = new byte[10];
        vp8xStub[0] = 0x10;
        byte[] alphData = new byte[]{0x00, 0x7F, (byte) 0xFF};
        byte[] extendedWebp = syntheticWebp(
                chunk("VP8X", vp8xStub),
                chunk("ICCP", new byte[]{1, 2, 3, 4}),
                chunk("ALPH", alphData),
                chunk("VP8 ", vp8Data),
                chunk("EXIF", new byte[]{9, 8, 7, 6})
        );
        byte[] extractedAlphaVp8 = AnimatedWebpEncoder.extractSingleFramePayload(extendedWebp);
        assertEquals("ALPH", fourCC(extractedAlphaVp8, 0));
        assertEquals(3L, readUint32LE(extractedAlphaVp8, 4));
        assertEquals(0, extractedAlphaVp8[11] & 0xFF); // ALPH even pad
        assertEquals("VP8 ", fourCC(extractedAlphaVp8, 12));
        assertEquals(5L, readUint32LE(extractedAlphaVp8, 16));
        assertEquals(26, extractedAlphaVp8.length); // (8+3+1) + (8+5+1)

        // Adding an ALPH+VP8 frame automatically sets both Animation (0x02) and Alpha (0x10) in VP8X.
        AnimatedWebpEncoder alphaEncoder = new AnimatedWebpEncoder(64, 64);
        alphaEncoder.addSingleFrameWebp(extendedWebp, 80);
        byte[] animatedAlpha = alphaEncoder.toByteArray();
        assertEquals(0x12, animatedAlpha[20] & 0xFF);
        assertEquals(animatedAlpha.length - 8L, readUint32LE(animatedAlpha, 4));
    }

    @Test
    public void rejectsInvalidOrTruncatedSingleFrameWebpPayloads() {
        assertThrows(IOException.class, () -> AnimatedWebpEncoder.extractSingleFramePayload(null));
        assertThrows(IOException.class, () -> AnimatedWebpEncoder.extractSingleFramePayload(new byte[8]));
        assertThrows(IOException.class, () -> AnimatedWebpEncoder.extractSingleFramePayload(
                "NOTRIFF0000WEBP12345678".getBytes(StandardCharsets.US_ASCII)));
        // Missing VP8/VP8L chunk (only VP8X present)
        byte[] noImage = syntheticWebp(chunk("VP8X", new byte[10]));
        assertThrows(IOException.class, () -> AnimatedWebpEncoder.extractSingleFramePayload(noImage));
        // Truncated chunk size exceeding buffer
        byte[] truncated = new byte[]{
                'R', 'I', 'F', 'F', 20, 0, 0, 0, 'W', 'E', 'B', 'P',
                'V', 'P', '8', ' ', 100, 0, 0, 0, 1, 2
        };
        assertThrows(IOException.class, () -> AnimatedWebpEncoder.extractSingleFramePayload(truncated));
    }

    @Test
    public void qualityTiersAndDelayAccumulatorMatchSpec() {
        assertEquals(AnimatedWebpEncoder.QUALITY_COMPACT,
                AnimatedWebpEncoder.qualityTierFromSetting(DownloadSettings.GIF_QUALITY_COMPACT));
        assertEquals(AnimatedWebpEncoder.QUALITY_BALANCED,
                AnimatedWebpEncoder.qualityTierFromSetting(DownloadSettings.GIF_QUALITY_BALANCED));
        assertEquals(AnimatedWebpEncoder.QUALITY_HIGH,
                AnimatedWebpEncoder.qualityTierFromSetting(DownloadSettings.GIF_QUALITY_HIGH));
        assertEquals(AnimatedWebpEncoder.QUALITY_BALANCED,
                AnimatedWebpEncoder.qualityTierFromSetting(null));

        assertEquals(60, AnimatedWebpEncoder.SPEC_COMPACT.webpQuality);
        assertEquals(12, AnimatedWebpEncoder.SPEC_COMPACT.targetFps);
        assertEquals(480, AnimatedWebpEncoder.SPEC_COMPACT.maxDimensionPx);

        assertEquals(78, AnimatedWebpEncoder.SPEC_BALANCED.webpQuality);
        assertEquals(15, AnimatedWebpEncoder.SPEC_BALANCED.targetFps);
        assertEquals(640, AnimatedWebpEncoder.SPEC_BALANCED.maxDimensionPx);

        assertEquals(90, AnimatedWebpEncoder.SPEC_HIGH.webpQuality);
        assertEquals(20, AnimatedWebpEncoder.SPEC_HIGH.targetFps);
        assertEquals(800, AnimatedWebpEncoder.SPEC_HIGH.maxDimensionPx);

        // 15 FPS = 66.6667 ms per frame; 15 frames must sum to exact 1000 ms.
        AnimatedWebpEncoder.DelayMsAccumulator acc = new AnimatedWebpEncoder.DelayMsAccumulator();
        double frameMs = 1000.0 / 15.0;
        int totalMs = 0;
        for (int i = 0; i < 15; i++) {
            totalMs += acc.nextDelayMs(frameMs);
        }
        assertEquals(1000, totalMs);
    }

    @Test
    public void webpGifModeTargetsOnlyTweetVideoAndWiresSettingsCorrectly() throws ReflectiveOperationException {
        String gifUrl = "https://video.twimg.com/tweet_video/AbC123.mp4";
        assertTrue(DownloadRemuxer.isWebpConversionTarget(gifUrl, "clip.webp", "image/webp"));
        assertTrue(DownloadRemuxer.isWebpConversionTarget(gifUrl, "clip.WEBP", null));
        assertFalse(DownloadRemuxer.isWebpConversionTarget(gifUrl, "clip.mp4", "video/mp4"));
        assertFalse(DownloadRemuxer.isWebpConversionTarget(
                "https://pbs.twimg.com/media/pic?format=webp&name=orig",
                "pic.webp",
                "image/webp"
        ));

        assertFalse(DownloadOptionsFragment.shouldShowGifQuality(DownloadSettings.GIF_FORMAT_MP4));
        assertTrue(DownloadOptionsFragment.shouldShowGifQuality(DownloadSettings.GIF_FORMAT_GIF));
        assertTrue(DownloadOptionsFragment.shouldShowGifQuality(DownloadSettings.GIF_FORMAT_WEBP));
        assertEquals(
                "piko_newx_inline_download_gif_format_webp",
                DownloadOptionsFragment.gifFormatLabelKey(DownloadSettings.GIF_FORMAT_WEBP)
        );

        StringSetting gifFormat = new StringSetting(DownloadSettings.GIF_FORMAT, DownloadSettings.GIF_FORMAT_MP4);
        settings().put(DownloadSettings.GIF_FORMAT, gifFormat);
        try {
            gifFormat.save(DownloadSettings.GIF_FORMAT_WEBP);
            assertTrue(DownloadSettings.isAnimatedWebpMode());
            assertFalse(DownloadSettings.exportGifAsAnimatedGif());

            String tweetVideoGif = "MediaContentGif(variants=[MediaVariant("
                    + "url=" + gifUrl + ", bitRate=0, contentType=video/mp4)])";
            InlineDownloadButton.DownloadItem webpItem =
                    InlineDownloadButton.downloadItems(Collections.singletonList(tweetVideoGif)).get(0);
            assertEquals("webp", webpItem.extension);
            assertEquals("image/webp", webpItem.mimeType);
            assertFalse(InlineDownloadButton.isImageItem(webpItem));
            assertFalse(ResolutionChooserDialog.canExtractAudio(webpItem));

            // Non-tweet_video GIF stays MP4 even in webp mode.
            String nonTweetVideoGif = "MediaContentGif(variants=[MediaVariant("
                    + "url=https://video.twimg.com/ext_tw_video/1/vid/clip.mp4, bitRate=0, contentType=video/mp4)])";
            InlineDownloadButton.DownloadItem fallbackItem =
                    InlineDownloadButton.downloadItems(Collections.singletonList(nonTweetVideoGif)).get(0);
            assertEquals("mp4", fallbackItem.extension);
            assertEquals("video/mp4", fallbackItem.mimeType);
        } finally {
            settings().remove(DownloadSettings.GIF_FORMAT);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> settings() throws ReflectiveOperationException {
        Field field = SettingsRegistry.class.getDeclaredField("SETTINGS");
        field.setAccessible(true);
        return (Map<String, Object>) field.get(null);
    }

    private static byte[] chunk(String fourCC, byte[] payload) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(fourCC.charAt(0));
        out.write(fourCC.charAt(1));
        out.write(fourCC.charAt(2));
        out.write(fourCC.charAt(3));
        writeUint32LE(out, payload.length);
        out.write(payload, 0, payload.length);
        if ((payload.length & 1) != 0) {
            out.write(0);
        }
        return out.toByteArray();
    }

    private static byte[] syntheticWebp(byte[]... chunks) {
        int bodySize = 4; // "WEBP"
        for (byte[] c : chunks) {
            bodySize += c.length;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream(8 + bodySize);
        out.write('R');
        out.write('I');
        out.write('F');
        out.write('F');
        writeUint32LE(out, bodySize);
        out.write('W');
        out.write('E');
        out.write('B');
        out.write('P');
        for (byte[] c : chunks) {
            out.write(c, 0, c.length);
        }
        return out.toByteArray();
    }

    private static void writeUint32LE(ByteArrayOutputStream out, int value) {
        out.write(value & 0xFF);
        out.write((value >>> 8) & 0xFF);
        out.write((value >>> 16) & 0xFF);
        out.write((value >>> 24) & 0xFF);
    }

    private static String fourCC(byte[] bytes, int offset) {
        return new String(bytes, offset, 4, StandardCharsets.US_ASCII);
    }

    private static int readUint16LE(byte[] bytes, int offset) {
        return (bytes[offset] & 0xFF) | ((bytes[offset + 1] & 0xFF) << 8);
    }

    private static int readUint24LE(byte[] bytes, int offset) {
        return (bytes[offset] & 0xFF)
                | ((bytes[offset + 1] & 0xFF) << 8)
                | ((bytes[offset + 2] & 0xFF) << 16);
    }

    private static long readUint32LE(byte[] bytes, int offset) {
        return (bytes[offset] & 0xFFL)
                | ((bytes[offset + 1] & 0xFFL) << 8)
                | ((bytes[offset + 2] & 0xFFL) << 16)
                | ((bytes[offset + 3] & 0xFFL) << 24);
    }
}
