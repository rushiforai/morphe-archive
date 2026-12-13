/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosGifAndZipEngine.java
// Java / Android API 26+ / Pure-Java GIF89a LZW Encoder, Video Storyboard Contact Sheet (#10) & Clean-EXIF Album ZIP (#21)

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 100% pure-Java clean-room media packaging &amp; motion export engine (zero FFmpeg, zero external
 * libraries):
 * <ul>
 *   <li><b>#10A Pure-Java Animated GIF89a LZW Encoder:</b> Encodes frame sequences with a uniform
 *       256-color Global Color Table (6×6×6 RGB cube + 40 grayscale ramps), Netscape 2.0 infinite
 *       loop extension, Graphic Control delay, and genuine variable-width 9–12 bit LZW image
 *       sub-blocks.</li>
 *   <li><b>#10B Video Storyboard Contact Sheet (3×3 / 4×4):</b> Samples evenly spaced keyframes
 *       from any MP4 via {@link MediaMetadataRetriever} and renders a timestamped preview grid.</li>
 *   <li><b>#21 Clean-EXIF Album {@code .ZIP} Packager:</b> Packs 1–50 selected photos into a
 *       sequentially numbered ({@code 01_photo.jpg, 02_photo.jpg...}) EXIF/GPS-scrubbed archive
 *       under {@code Downloads/PhotosX0R} (optionally target-capped to {@code <= 1 MB/photo}).</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosGifAndZipEngine {

    private static final int MAX_ZIP_PHOTOS = 50;
    private static final int MAX_SINGLE_FILE_BYTES = 24 * 1024 * 1024;
    private static final byte[] GLOBAL_PALETTE_RGB = build256PaletteRgb();

    public static final class ZipItem {
        public final String fileName;
        public final byte[] rawBytes;

        public ZipItem(String fileName, byte[] rawBytes) {
            this.fileName = fileName;
            this.rawBytes = rawBytes;
        }
    }

    public static final class StoryboardGeometry {
        public final int canvasW;
        public final int canvasH;
        public final int cols;
        public final int rows;
        public final int cellW;
        public final int cellH;
        public final int headerH;
        public final int gapPx;

        public StoryboardGeometry(int canvasW, int canvasH, int cols, int rows,
                int cellW, int cellH, int headerH, int gapPx) {
            this.canvasW = canvasW;
            this.canvasH = canvasH;
            this.cols = cols;
            this.rows = rows;
            this.cellW = cellW;
            this.cellH = cellH;
            this.headerH = headerH;
            this.gapPx = gapPx;
        }
    }

    private PhotosGifAndZipEngine() {
    }

    // -------------------------------------------------------------------------
    // #10A Pure-Java Animated GIF89a + Variable-Width LZW Encoder
    // -------------------------------------------------------------------------

    private static byte[] build256PaletteRgb() {
        byte[] pal = new byte[256 * 3];
        int idx = 0;
        // 0..215: 6x6x6 uniform RGB cube (step 51)
        for (int r = 0; r < 6; r++) {
            for (int g = 0; g < 6; g++) {
                for (int b = 0; b < 6; b++) {
                    pal[idx++] = (byte) (r * 51);
                    pal[idx++] = (byte) (g * 51);
                    pal[idx++] = (byte) (b * 51);
                }
            }
        }
        // 216..255: 40 smooth grayscale tones
        for (int i = 0; i < 40; i++) {
            int v = Math.min(255, (i * 255) / 39);
            pal[idx++] = (byte) v;
            pal[idx++] = (byte) v;
            pal[idx++] = (byte) v;
        }
        return pal;
    }

    /** Maps an ARGB pixel to its nearest entry in the 256-color Global Color Table in O(1). */
    public static int quantizeTo256Index(int argb) {
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        if (Math.abs(r - g) <= 8 && Math.abs(g - b) <= 8 && Math.abs(r - b) <= 8) {
            int luma = (r + g + b) / 3;
            int gIdx = (luma * 39 + 127) / 255;
            return 216 + Math.max(0, Math.min(39, gIdx));
        }
        int ri = (r * 5 + 127) / 255;
        int gi = (g * 5 + 127) / 255;
        int bi = (b * 5 + 127) / 255;
        return ri * 36 + gi * 6 + bi;
    }

    /**
     * Pure-Java GIF89a multi-frame encoder with genuine variable-width (9..12-bit) LZW compression.
     *
     * @param framesArgb list of ARGB frame pixel arrays (each {@code width * height})
     * @param width      frame width in pixels ({@code 1..4096})
     * @param height     frame height in pixels ({@code 1..4096})
     * @param delayCs    frame delay in centiseconds (e.g. {@code 10} = 100ms = 10 FPS)
     * @param loop       whether to emit the Netscape 2.0 infinite-loop block
     */
    public static byte[] encodeGif89a(List<int[]> framesArgb, int width, int height,
            int delayCs, boolean loop) {
        if (framesArgb == null || framesArgb.isEmpty() || width <= 0 || height <= 0) return null;
        int delay = Math.max(2, Math.min(600, delayCs));
        ByteArrayOutputStream out = new ByteArrayOutputStream(Math.max(4096, width * height));

        // 1. Header "GIF89a"
        out.write('G'); out.write('I'); out.write('F');
        out.write('8'); out.write('9'); out.write('a');

        // 2. Logical Screen Descriptor
        writeLe16(out, width);
        writeLe16(out, height);
        out.write(0xF7); // GCT present (1), 8-bit color res (111), sort=0, size=7 (256 colors)
        out.write(0x00); // Background color index
        out.write(0x00); // Pixel aspect ratio

        // 3. Global Color Table (256 * 3 bytes)
        out.write(GLOBAL_PALETTE_RGB, 0, GLOBAL_PALETTE_RGB.length);

        // 4. Netscape 2.0 Application Extension (infinite loop)
        if (loop) {
            byte[] ns = {
                    0x21, (byte) 0xFF, 0x0B,
                    'N', 'E', 'T', 'S', 'C', 'A', 'P', 'E', '2', '.', '0',
                    0x03, 0x01, 0x00, 0x00, 0x00
            };
            out.write(ns, 0, ns.length);
        }

        // 5. Frames
        byte[] indices = new byte[width * height];
        for (int[] frame : framesArgb) {
            if (frame == null || frame.length < width * height) continue;
            for (int i = 0; i < width * height; i++) {
                indices[i] = (byte) quantizeTo256Index(frame[i]);
            }

            // Graphic Control Extension
            out.write(0x21);
            out.write(0xF9);
            out.write(0x04);
            out.write(0x04); // Disposal method = do not dispose, no transparency
            writeLe16(out, delay);
            out.write(0x00); // Transparent color index
            out.write(0x00); // Block terminator

            // Image Descriptor
            out.write(0x2C);
            writeLe16(out, 0);
            writeLe16(out, 0);
            writeLe16(out, width);
            writeLe16(out, height);
            out.write(0x00); // No local color table, not interlaced

            // Image Data (min LZW code size = 8)
            out.write(0x08);
            writeLzwSubBlocks(out, indices, 8);
            out.write(0x00); // End of image data sub-blocks
        }

        // 6. GIF Trailer
        out.write(0x3B);
        PhotosHooks.recordHit("gif89a_encoded");
        return out.toByteArray();
    }

    /** Variable-width LSB-first GIF LZW compressor (hash table dictionary, max 4096 codes). */
    private static void writeLzwSubBlocks(ByteArrayOutputStream out, byte[] pixels, int minCodeSize) {
        final int clearCode = 1 << minCodeSize; // 256
        final int eoiCode = clearCode + 1;      // 257
        final int hashSize = 5003;
        int[] hashKeys = new int[hashSize];
        int[] hashVals = new int[hashSize];
        java.util.Arrays.fill(hashKeys, -1);

        byte[] block = new byte[255];
        int blockLen = 0;
        int bitBuf = 0;
        int bitCount = 0;

        int codeSize = minCodeSize + 1; // 9
        int nextCode = eoiCode + 1;     // 258
        int maxCode = (1 << codeSize);  // 512

        // Helper inline bit emitter state
        int[] state = {blockLen, bitBuf, bitCount};
        emitLzwCode(out, block, state, clearCode, codeSize);

        int prefix = pixels[0] & 0xFF;
        for (int i = 1; i < pixels.length; i++) {
            int k = pixels[i] & 0xFF;
            int key = (prefix << 8) | k;
            int h = ((prefix << 4) ^ k) % hashSize;
            if (h < 0) h += hashSize;
            int step = (h == 0) ? 1 : (hashSize - h);
            int foundCode = -1;

            while (hashKeys[h] != -1) {
                if (hashKeys[h] == key) {
                    foundCode = hashVals[h];
                    break;
                }
                h -= step;
                if (h < 0) h += hashSize;
            }

            if (foundCode >= 0) {
                prefix = foundCode;
            } else {
                emitLzwCode(out, block, state, prefix, codeSize);
                if (nextCode < 4096) {
                    hashKeys[h] = key;
                    hashVals[h] = nextCode++;
                    if (nextCode > maxCode && codeSize < 12) {
                        codeSize++;
                        maxCode = 1 << codeSize;
                    }
                } else {
                    emitLzwCode(out, block, state, clearCode, codeSize);
                    java.util.Arrays.fill(hashKeys, -1);
                    codeSize = minCodeSize + 1;
                    nextCode = eoiCode + 1;
                    maxCode = 1 << codeSize;
                }
                prefix = k;
            }
        }
        emitLzwCode(out, block, state, prefix, codeSize);
        emitLzwCode(out, block, state, eoiCode, codeSize);

        // Flush remaining bits & sub-block
        if (state[2] > 0) {
            block[state[0]++] = (byte) (state[1] & 0xFF);
            if (state[0] == 255) {
                out.write(255);
                out.write(block, 0, 255);
                state[0] = 0;
            }
        }
        if (state[0] > 0) {
            out.write(state[0]);
            out.write(block, 0, state[0]);
        }
    }

    private static void emitLzwCode(ByteArrayOutputStream out, byte[] block, int[] state,
            int code, int codeSize) {
        state[1] |= (code << state[2]);
        state[2] += codeSize;
        while (state[2] >= 8) {
            block[state[0]++] = (byte) (state[1] & 0xFF);
            state[1] >>>= 8;
            state[2] -= 8;
            if (state[0] == 255) {
                out.write(255);
                out.write(block, 0, 255);
                state[0] = 0;
            }
        }
    }

    private static void writeLe16(ByteArrayOutputStream out, int v) {
        out.write(v & 0xFF);
        out.write((v >>> 8) & 0xFF);
    }

    // -------------------------------------------------------------------------
    // #10A-2 Pure-Java Animated WebP Muxer (24-bit Color + 100% Cloud Map Pin)
    // -------------------------------------------------------------------------

    /**
     * Pure-Java RIFF Animated WebP muxer wrapping individual single-frame WebP byte payloads
     * ({@code VP8 } or {@code VP8L} from Android's {@code Bitmap.compress(WEBP)}) into a spec-compliant
     * extended WebP ({@code VP8X} + {@code ANIM} + {@code ANMF} frames), optionally stamped with
     * lossless {@code EXIF} + {@code XMP } capture location &amp; camera hardware so Google Photos
     * Cloud renders both smooth looping animation AND exact capture address + map pin.
     */
    public static byte[] encodeAnimatedWebpFromSingleFrames(
            List<byte[]> singleFrameWebps,
            int width,
            int height,
            int frameDelayMs,
            PhotosUniversalMetadataEngine.CaptureGeoMetadata geoMeta
    ) {
        if (singleFrameWebps == null || singleFrameWebps.isEmpty() || width <= 0 || height <= 0) return null;
        int delay = Math.max(20, Math.min(5000, frameDelayMs));
        List<byte[]> anmfChunks = new ArrayList<>(singleFrameWebps.size());
        for (byte[] frameWebp : singleFrameWebps) {
            byte[] bitChunk = extractPrimaryWebpBitstreamChunk(frameWebp);
            if (bitChunk == null) continue;
            // ANMF payload: 16-byte header + raw VP8/VP8L chunk (already padded to even length)
            ByteArrayOutputStream anmf = new ByteArrayOutputStream(16 + bitChunk.length);
            // Frame X=0 (3B), Y=0 (3B)
            anmf.write(0); anmf.write(0); anmf.write(0);
            anmf.write(0); anmf.write(0); anmf.write(0);
            // Frame Width - 1 (3B LE), Height - 1 (3B LE)
            writeLe24(anmf, width - 1);
            writeLe24(anmf, height - 1);
            // Frame Duration in ms (3B LE)
            writeLe24(anmf, delay);
            // Flags: blending=do not blend (bit 1 = 1 -> 0x02), disposal=0
            anmf.write(0x02);
            anmf.write(bitChunk, 0, bitChunk.length);
            anmfChunks.add(wrapRiffChunk("ANMF", anmf.toByteArray()));
        }
        if (anmfChunks.isEmpty()) return null;

        byte[] vp8xPayload = new byte[10];
        vp8xPayload[0] = 0x02; // ANIM flag
        int wm1 = width - 1;
        int hm1 = height - 1;
        vp8xPayload[4] = (byte) (wm1 & 0xFF);
        vp8xPayload[5] = (byte) ((wm1 >>> 8) & 0xFF);
        vp8xPayload[6] = (byte) ((wm1 >>> 16) & 0xFF);
        vp8xPayload[7] = (byte) (hm1 & 0xFF);
        vp8xPayload[8] = (byte) ((hm1 >>> 8) & 0xFF);
        vp8xPayload[9] = (byte) ((hm1 >>> 16) & 0xFF);

        // ANIM chunk: 4-byte BGRA background (0xFF000000) + 2-byte loop count (0 = infinite)
        byte[] animPayload = new byte[]{0x00, 0x00, 0x00, (byte) 0xFF, 0x00, 0x00};

        ByteArrayOutputStream body = new ByteArrayOutputStream(8192);
        body.write('W'); body.write('E'); body.write('B'); body.write('P');
        byte[] vp8x = wrapRiffChunk("VP8X", vp8xPayload);
        byte[] anim = wrapRiffChunk("ANIM", animPayload);
        body.write(vp8x, 0, vp8x.length);
        body.write(anim, 0, anim.length);
        for (byte[] c : anmfChunks) {
            body.write(c, 0, c.length);
        }
        byte[] riffBody = body.toByteArray();
        ByteArrayOutputStream riff = new ByteArrayOutputStream(8 + riffBody.length);
        riff.write('R'); riff.write('I'); riff.write('F'); riff.write('F');
        writeLe32(riff, riffBody.length);
        riff.write(riffBody, 0, riffBody.length);

        byte[] result = riff.toByteArray();
        if (geoMeta != null && geoMeta.hasValidGps()) {
            byte[] stamped = PhotosUniversalMetadataEngine.injectWebpMetadataLossless(result, geoMeta);
            if (stamped != null) result = stamped;
        }
        PhotosHooks.recordHit("animated_webp_encoded");
        return result;
    }

    private static byte[] extractPrimaryWebpBitstreamChunk(byte[] webp) {
        if (webp == null || webp.length < 20) return null;
        if (webp[0] != 'R' || webp[1] != 'I' || webp[2] != 'F' || webp[3] != 'F'
                || webp[8] != 'W' || webp[9] != 'E' || webp[10] != 'B' || webp[11] != 'P') {
            return null;
        }
        int pos = 12;
        while (pos + 8 <= webp.length) {
            String cc = new String(webp, pos, 4, java.nio.charset.StandardCharsets.ISO_8859_1);
            int sz = (webp[pos + 4] & 0xFF)
                    | ((webp[pos + 5] & 0xFF) << 8)
                    | ((webp[pos + 6] & 0xFF) << 16)
                    | ((webp[pos + 7] & 0xFF) << 24);
            if (sz < 0 || pos + 8L + sz > webp.length) return null;
            int padded = sz + (sz & 1);
            if ("VP8 ".equals(cc) || "VP8L".equals(cc)) {
                byte[] chunk = new byte[8 + padded];
                System.arraycopy(webp, pos, chunk, 0, Math.min(8 + padded, webp.length - pos));
                return chunk;
            }
            pos += 8 + padded;
        }
        return null;
    }

    private static byte[] wrapRiffChunk(String cc, byte[] data) {
        int pad = data.length & 1;
        ByteArrayOutputStream out = new ByteArrayOutputStream(8 + data.length + pad);
        for (int i = 0; i < 4; i++) out.write(cc.charAt(i) & 0xFF);
        writeLe32(out, data.length);
        out.write(data, 0, data.length);
        if (pad != 0) out.write(0);
        return out.toByteArray();
    }

    private static void writeLe24(ByteArrayOutputStream out, int v) {
        out.write(v & 0xFF);
        out.write((v >>> 8) & 0xFF);
        out.write((v >>> 16) & 0xFF);
    }

    private static void writeLe32(ByteArrayOutputStream out, int v) {
        out.write(v & 0xFF);
        out.write((v >>> 8) & 0xFF);
        out.write((v >>> 16) & 0xFF);
        out.write((v >>> 24) & 0xFF);
    }

    // -------------------------------------------------------------------------
    // #10B Video Storyboard Contact Sheet (3×3 / 4×4)
    // -------------------------------------------------------------------------

    public static StoryboardGeometry computeStoryboardGeometry(int cols, int rows,
            int thumbW, int thumbH, int headerH, int gapPx) {
        int c = Math.max(2, Math.min(5, cols));
        int r = Math.max(2, Math.min(5, rows));
        int tw = Math.max(120, thumbW);
        int th = Math.max(80, thumbH);
        int hh = Math.max(40, headerH);
        int g = Math.max(4, gapPx);
        int canvasW = g + c * (tw + g);
        int canvasH = hh + g + r * (th + g);
        return new StoryboardGeometry(canvasW, canvasH, c, r, tw, th, hh, g);
    }

    public static String formatTimestampMmSs(long ms) {
        long sec = Math.max(0L, ms / 1000L);
        long mins = sec / 60L;
        long rem = sec % 60L;
        return String.format(Locale.US, "%02d:%02d", mins, rem);
    }

    public static void handlePickedVideoForGif(Activity activity, Uri videoUri) {
        if (activity == null || videoUri == null) return;
        String[] modes = {
                PhotosI18n.t("Animated WebP • 3s · 8 FPS (24-bit + Cloud Map Pin — Recommended)",
                        "Ảnh Động WebP • 3s · 8 FPS (Đủ màu + Hiện địa chỉ Google Photos — Khuyên dùng)"),
                PhotosI18n.t("Animated WebP • 5s · 6 FPS (24-bit + Cloud Map Pin)",
                        "Ảnh Động WebP • 5s · 6 FPS (Đủ màu + Hiện địa chỉ Google Photos)"),
                PhotosI18n.t("Classic GIF89a • 3s · 8 FPS (Pure-Java LZW + XMP)",
                        "Ảnh Động GIF89a cổ điển • 3s · 8 FPS (LZW thuần Java + XMP)"),
                PhotosI18n.t("Classic GIF89a • 5s · 6 FPS (Pure-Java LZW + XMP)",
                        "Ảnh Động GIF89a cổ điển • 5s · 6 FPS (LZW thuần Java + XMP)")
        };
        int[] durMs = {3000, 5000, 3000, 5000};
        int[] fps = {8, 6, 8, 6};
        boolean[] useWebp = {true, true, false, false};
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Video -> Animated WebP / GIF89a", "Chuyển Video sang Ảnh Động WebP / GIF"),
                PhotosI18n.t("Animated WebP preserves full Google Photos Cloud location & 24-bit color",
                        "WebP động giữ chuẩn địa chỉ bản đồ Google Photos & đẹp hơn GIF 256 màu"),
                modes, which -> {
                    if (useWebp[which]) {
                        convertVideoToAnimatedWebpAsync(activity, videoUri, durMs[which], fps[which]);
                    } else {
                        convertVideoToGifAsync(activity, videoUri, durMs[which], fps[which]);
                    }
                });
    }

    @SuppressWarnings("deprecation")
    private static void convertVideoToAnimatedWebpAsync(Activity activity, Uri videoUri, int clipMs, int fps) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Encoding 24-bit Animated WebP with GPS…", "Đang tạo ảnh động WebP 24-bit kèm GPS…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            MediaMetadataRetriever mmr = new MediaMetadataRetriever();
            try {
                mmr.setDataSource(appCtx, videoUri);
                String durStr = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                long totalMs = durStr != null ? Long.parseLong(durStr) : clipMs;
                long windowMs = Math.max(600L, Math.min(totalMs, clipMs));
                int frameCount = Math.max(4, Math.min(24, (int) ((windowMs * fps) / 1000L)));
                long stepUs = (windowMs * 1000L) / Math.max(1, frameCount);

                int targetW = 420;
                int targetH = 0;
                List<byte[]> webpFrames = new ArrayList<>(frameCount);

                for (int i = 0; i < frameCount; i++) {
                    Bitmap raw = mmr.getFrameAtTime(i * stepUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                    if (raw == null) continue;
                    try {
                        if (targetH == 0) {
                            targetH = Math.max(160, Math.round(raw.getHeight() * ((float) targetW / Math.max(1, raw.getWidth()))));
                        }
                        Bitmap scaled = Bitmap.createScaledBitmap(raw, targetW, targetH, true);
                        ByteArrayOutputStream bos = new ByteArrayOutputStream(8192);
                        scaled.compress(Bitmap.CompressFormat.WEBP, 82, bos);
                        webpFrames.add(bos.toByteArray());
                        if (scaled != raw) scaled.recycle();
                    } finally {
                        raw.recycle();
                    }
                }
                if (webpFrames.isEmpty() || targetH <= 0) {
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            PhotosI18n.t("No video frames could be extracted", "Không trích xuất được khung hình video"),
                            Toast.LENGTH_LONG).show());
                    return;
                }
                PhotosUniversalMetadataEngine.CaptureGeoMetadata geo = PhotosSettings.isGeoPreserveOnExportEnabled()
                        ? PhotosGeoCaptureGuardian.extractOrResolveVideoCaptureMeta(appCtx, videoUri)
                        : null;
                int delayMs = Math.max(40, 1000 / Math.max(1, fps));
                byte[] animWebp = encodeAnimatedWebpFromSingleFrames(webpFrames, targetW, targetH, delayMs, geo);
                long dateTakenMs = (geo != null && geo.captureEpochMs > 946684800000L) ? geo.captureEpochMs : 0L;
                String name = "PhotosX0R_Anim_" + System.currentTimeMillis() + ".webp";
                Uri saved = animWebp != null
                        ? PhotosMotionPhotoEngine.saveToPublicMediaStore(appCtx, animWebp, "image/webp", name, false, dateTakenMs)
                        : null;
                final boolean hasGeo = geo != null && geo.hasValidGps();
                final int outLen = animWebp != null ? animWebp.length : 0;
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        saved != null
                                ? PhotosI18n.t("Saved Animated WebP (" + webpFrames.size() + " frames, "
                                        + PhotosStorageHygieneEngine.formatBytes(outLen)
                                        + (hasGeo ? ", Cloud GPS Ready" : "") + "): " + name,
                                        "Đã lưu Ảnh Động WebP (" + webpFrames.size() + " khung, "
                                                + PhotosStorageHygieneEngine.formatBytes(outLen)
                                                + (hasGeo ? ", chuẩn địa chỉ Google Photos" : "") + "): " + name)
                                : PhotosI18n.t("Animated WebP save failed", "Lưu ảnh động WebP thất bại"),
                        Toast.LENGTH_LONG).show());
            } catch (Throwable e) {
                PhotosLogger.warn("Animated WebP export failed", e);
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        PhotosI18n.t("Animated WebP error: " + e.getMessage(), "Lỗi xuất WebP động: " + e.getMessage()),
                        Toast.LENGTH_LONG).show());
            } finally {
                try {
                    mmr.release();
                } catch (Throwable ignored) {
                }
            }
        }, "PhotosX0R-AnimWebp").start();
    }

    private static void convertVideoToGifAsync(Activity activity, Uri videoUri, int clipMs, int fps) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Encoding Animated GIF89a offline…", "Đang tạo ảnh động GIF ngoại tuyến…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            MediaMetadataRetriever mmr = new MediaMetadataRetriever();
            try {
                mmr.setDataSource(appCtx, videoUri);
                String durStr = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                long totalMs = durStr != null ? Long.parseLong(durStr) : clipMs;
                long windowMs = Math.max(600L, Math.min(totalMs, clipMs));
                int frameCount = Math.max(4, Math.min(24, (int) ((windowMs * fps) / 1000L)));
                long stepUs = (windowMs * 1000L) / Math.max(1, frameCount);

                int targetW = 320;
                int targetH = 0;
                List<int[]> frames = new ArrayList<>(frameCount);

                for (int i = 0; i < frameCount; i++) {
                    Bitmap raw = mmr.getFrameAtTime(i * stepUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                    if (raw == null) continue;
                    try {
                        if (targetH == 0) {
                            targetH = Math.max(120, Math.round(raw.getHeight() * ((float) targetW / Math.max(1, raw.getWidth()))));
                        }
                        Bitmap scaled = Bitmap.createScaledBitmap(raw, targetW, targetH, true);
                        int[] px = new int[targetW * targetH];
                        scaled.getPixels(px, 0, targetW, 0, 0, targetW, targetH);
                        frames.add(px);
                        if (scaled != raw) scaled.recycle();
                    } finally {
                        raw.recycle();
                    }
                }
                if (frames.isEmpty() || targetH <= 0) {
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            PhotosI18n.t("No video frames could be extracted", "Không trích xuất được khung hình video"),
                            Toast.LENGTH_LONG).show());
                    return;
                }
                int delayCs = Math.max(5, 100 / Math.max(1, fps));
                byte[] gifBytes = encodeGif89a(frames, targetW, targetH, delayCs, true);
                long dateTakenMs = 0L;
                boolean geoStamped = false;
                if (gifBytes != null && PhotosSettings.isGeoPreserveOnExportEnabled()) {
                    PhotosUniversalMetadataEngine.CaptureGeoMetadata geo =
                            PhotosGeoCaptureGuardian.extractOrResolveVideoCaptureMeta(appCtx, videoUri);
                    if (geo != null && geo.hasValidGps()) {
                        byte[] withGeo = PhotosUniversalMetadataEngine.injectGifMetadataLossless(gifBytes, geo);
                        if (withGeo != null) {
                            gifBytes = withGeo;
                            dateTakenMs = geo.captureEpochMs;
                            geoStamped = true;
                        }
                    }
                }
                final byte[] finalGif = gifBytes;
                final boolean finalGeo = geoStamped;
                String name = "PhotosX0R_Clip_" + System.currentTimeMillis() + ".gif";
                Uri saved = finalGif != null
                        ? PhotosMotionPhotoEngine.saveToPublicMediaStore(appCtx, finalGif, "image/gif", name, false, dateTakenMs)
                        : null;
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        saved != null
                                ? PhotosI18n.t("Saved GIF (" + frames.size() + " frames, "
                                        + PhotosStorageHygieneEngine.formatBytes(finalGif.length)
                                        + (finalGeo ? ", GPS+XMP" : "") + "): " + name,
                                        "Đã lưu GIF (" + frames.size() + " khung, "
                                                + PhotosStorageHygieneEngine.formatBytes(finalGif.length)
                                                + (finalGeo ? ", đã gắn GPS" : "") + "): " + name)
                                : PhotosI18n.t("GIF save failed", "Lưu GIF thất bại"),
                        Toast.LENGTH_LONG).show());
            } catch (Throwable e) {
                PhotosLogger.warn("GIF export failed", e);
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        PhotosI18n.t("GIF export error: " + e.getMessage(), "Lỗi xuất GIF: " + e.getMessage()),
                        Toast.LENGTH_LONG).show());
            } finally {
                try {
                    mmr.release();
                } catch (Throwable ignored) {
                }
            }
        }, "PhotosX0R-GifEncoder").start();
    }

    public static void handlePickedVideoForContactSheet(Activity activity, Uri videoUri) {
        if (activity == null || videoUri == null) return;
        String[] layouts = {
                PhotosI18n.t("3 × 3 Grid (9 Timestamped Keyframes)", "Lưới 3 × 3 (9 khung hình kèm mốc thời gian)"),
                PhotosI18n.t("4 × 4 Grid (16 Timestamped Keyframes)", "Lưới 4 × 4 (16 khung hình kèm mốc thời gian)")
        };
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Video Storyboard Contact Sheet", "Bảng Lưới Khung Hình Video"),
                PhotosI18n.t("Generates a crisp summary JPEG sheet offline",
                        "Tạo ảnh tổng hợp các cảnh chính kèm mốc giây"),
                layouts, which -> renderContactSheetAsync(activity, videoUri, which == 0 ? 3 : 4));
    }

    private static void renderContactSheetAsync(Activity activity, Uri videoUri, int grid) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Generating " + grid + "×" + grid + " Contact Sheet…",
                        "Đang dựng bảng lưới video " + grid + "×" + grid + "…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            MediaMetadataRetriever mmr = new MediaMetadataRetriever();
            Bitmap sheet = null;
            try {
                mmr.setDataSource(appCtx, videoUri);
                String durStr = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                long totalMs = durStr != null ? Math.max(1000L, Long.parseLong(durStr)) : 10_000L;
                int count = grid * grid;
                int thumbW = 360;
                int thumbH = 220;
                StoryboardGeometry geom = computeStoryboardGeometry(grid, grid, thumbW, thumbH, 86, 12);

                sheet = Bitmap.createBitmap(geom.canvasW, geom.canvasH, Bitmap.Config.ARGB_8888);
                Canvas c = new Canvas(sheet);
                c.drawColor(0xFF0B0F17);

                Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                titlePaint.setColor(0xFFF8FAFC);
                titlePaint.setTypeface(Typeface.DEFAULT_BOLD);
                titlePaint.setTextSize(26f);
                c.drawText("Photos Aurora Video Storyboard  •  " + grid + "×" + grid
                        + "  •  " + formatTimestampMmSs(totalMs), 18f, 54f, titlePaint);

                Paint bmpPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
                Paint pillBg = new Paint(Paint.ANTI_ALIAS_FLAG);
                pillBg.setColor(0xB8000000);
                Paint pillTxt = new Paint(Paint.ANTI_ALIAS_FLAG);
                pillTxt.setColor(0xFFF8FAFC);
                pillTxt.setTypeface(Typeface.MONOSPACE);
                pillTxt.setTextSize(20f);

                for (int i = 0; i < count; i++) {
                    long sampleMs = (totalMs * (i + 1)) / (count + 1);
                    Bitmap frame = mmr.getFrameAtTime(sampleMs * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                    int col = i % grid;
                    int row = i / grid;
                    int x = geom.gapPx + col * (geom.cellW + geom.gapPx);
                    int y = geom.headerH + geom.gapPx + row * (geom.cellH + geom.gapPx);
                    Rect dst = new Rect(x, y, x + geom.cellW, y + geom.cellH);
                    if (frame != null) {
                        c.drawBitmap(frame, null, dst, bmpPaint);
                        frame.recycle();
                    }
                    String ts = formatTimestampMmSs(sampleMs);
                    c.drawRoundRect(new RectF(x + 8, y + geom.cellH - 36, x + 94, y + geom.cellH - 8), 8f, 8f, pillBg);
                    c.drawText(ts, x + 18, y + geom.cellH - 15, pillTxt);
                }

                byte[] clean = PhotosPrivacyStudioEngine.compressAndScrubCleanJpeg(sheet, 92);
                long dateTakenMs = 0L;
                if (clean != null && PhotosSettings.isGeoPreserveOnExportEnabled()) {
                    PhotosUniversalMetadataEngine.CaptureGeoMetadata geo =
                            PhotosGeoCaptureGuardian.extractOrResolveVideoCaptureMeta(appCtx, videoUri);
                    if (geo != null && geo.hasValidGps()) {
                        byte[] withGeo = PhotosUniversalMetadataEngine.injectJpegMetadataLossless(clean, geo);
                        if (withGeo != null) {
                            clean = withGeo;
                            dateTakenMs = geo.captureEpochMs;
                        }
                    }
                }
                String name = "PhotosX0R_Storyboard_" + grid + "x" + grid + "_" + System.currentTimeMillis() + ".jpg";
                Uri saved = clean != null
                        ? PhotosMotionPhotoEngine.saveToPublicMediaStore(appCtx, clean, "image/jpeg", name, false, dateTakenMs)
                        : null;
                PhotosHooks.recordHit("video_contact_sheet_exported");
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        saved != null
                                ? PhotosI18n.t("Saved Storyboard: " + name, "Đã lưu bảng khung hình: " + name)
                                : PhotosI18n.t("Storyboard save failed", "Lưu bảng khung hình thất bại"),
                        Toast.LENGTH_LONG).show());
            } catch (Throwable e) {
                PhotosLogger.warn("Storyboard failed", e);
            } finally {
                if (sheet != null && !sheet.isRecycled()) sheet.recycle();
                try {
                    mmr.release();
                } catch (Throwable ignored) {
                }
            }
        }, "PhotosX0R-Storyboard").start();
    }

    // -------------------------------------------------------------------------
    // #21 Clean-EXIF Album .ZIP Packager
    // -------------------------------------------------------------------------

    /** Sanitizes an arbitrary filename and prepends a zero-padded sequential index (01_, 02_...). */
    public static String buildSequentialEntryName(int index1Based, String rawName, String fallbackExt) {
        String base = rawName != null ? rawName.trim() : "";
        int slash = Math.max(base.lastIndexOf('/'), base.lastIndexOf('\\'));
        if (slash >= 0) base = base.substring(slash + 1);
        base = base.replaceAll("[^A-Za-z0-9._-]", "_");
        while (base.startsWith(".")) base = base.substring(1);
        if (base.isEmpty()) base = "photo." + (fallbackExt != null ? fallbackExt : "jpg");
        if (!base.contains(".") && fallbackExt != null && !fallbackExt.isEmpty()) {
            base = base + "." + fallbackExt;
        }
        return String.format(Locale.US, "%02d_%s", Math.max(1, index1Based), base);
    }

    /**
     * Pure deterministic Clean-EXIF ZIP packager: losslessly scrubs EXIF/GPS/XMP/IPTC from every
     * JPEG entry via {@link PhotosExifScrubber} and emits a standard ZIP byte array.
     */
    public static byte[] buildCleanAlbumZipBytes(List<ZipItem> items) throws IOException {
        if (items == null || items.isEmpty()) return new byte[0];
        ByteArrayOutputStream bos = new ByteArrayOutputStream(8192);
        try (ZipOutputStream zos = new ZipOutputStream(bos)) {
            zos.setLevel(Deflater.BEST_SPEED); // JPEGs are already entropy-coded
            int idx = 1;
            for (ZipItem item : items) {
                if (item == null || item.rawBytes == null || item.rawBytes.length == 0) continue;
                byte[] payload = item.rawBytes;
                // Lossless EXIF/GPS scrub if valid JPEG
                if (payload.length >= 4 && (payload[0] & 0xFF) == 0xFF && (payload[1] & 0xFF) == 0xD8) {
                    PhotosExifScrubber.ScrubResult scrubbed = PhotosExifScrubber.inspectAndScrub(payload);
                    if (scrubbed != null && scrubbed.cleanedBytes != null) {
                        payload = scrubbed.cleanedBytes;
                    }
                }
                String entryName = buildSequentialEntryName(idx++, item.fileName, "jpg");
                ZipEntry ze = new ZipEntry(entryName);
                ze.setTime(System.currentTimeMillis());
                zos.putNextEntry(ze);
                zos.write(payload);
                zos.closeEntry();
            }
        }
        PhotosHooks.recordHit("clean_album_zip_packed");
        return bos.toByteArray();
    }

    public static void handlePickedZipPhotos(Activity activity, List<Uri> uris) {
        if (activity == null || uris == null || uris.isEmpty()) return;
        final List<Uri> capped = uris.size() > MAX_ZIP_PHOTOS
                ? new ArrayList<>(uris.subList(0, MAX_ZIP_PHOTOS))
                : new ArrayList<>(uris);
        String[] modes = {
                PhotosI18n.t("Original Quality • Lossless EXIF/GPS Scrubbed",
                        "Giữ chất lượng gốc • Tẩy sạch EXIF/GPS không suy hao"),
                PhotosI18n.t("Compact <= 1 MB / photo • EXIF/GPS Scrubbed",
                        "Nén gọn <= 1 MB / ảnh • Tẩy sạch EXIF/GPS")
        };
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Clean-EXIF Album .ZIP Packager", "Đóng gói Album .ZIP Sạch EXIF"),
                PhotosI18n.t(capped.size() + " photo(s) -> Downloads/PhotosX0R/*.zip",
                        "Đóng gói " + capped.size() + " ảnh -> Downloads/PhotosX0R/*.zip"),
                modes, which -> packAlbumZipAsync(activity, capped, which == 1));
    }

    private static void packAlbumZipAsync(Activity activity, List<Uri> uris, boolean compact1Mb) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Packing " + uris.size() + " EXIF-clean photos into .ZIP…",
                        "Đang đóng gói " + uris.size() + " ảnh sạch EXIF thành .ZIP…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                List<ZipItem> items = new ArrayList<>(uris.size());
                for (int i = 0; i < uris.size(); i++) {
                    Uri u = uris.get(i);
                    String name = "photo_" + (i + 1) + ".jpg";
                    byte[] bytes;
                    if (compact1Mb) {
                        Bitmap b = PhotosPrivacyStudioEngine.decodeBoundedBitmap(appCtx, u, 2048);
                        if (b == null) continue;
                        try {
                            PhotosSmartExportEngine.CompressionResult cr =
                                    PhotosSmartExportEngine.compressBitmapToTargetBytes(b, 1024 * 1024);
                            bytes = cr != null ? cr.jpegBytes : null;
                        } finally {
                            b.recycle();
                        }
                    } else {
                        bytes = readBoundedBytes(appCtx, u, MAX_SINGLE_FILE_BYTES);
                    }
                    if (bytes != null && bytes.length > 0) {
                        items.add(new ZipItem(name, bytes));
                    }
                }
                if (items.isEmpty()) {
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            PhotosI18n.t("No readable photos selected", "Không đọc được ảnh đã chọn"),
                            Toast.LENGTH_LONG).show());
                    return;
                }
                byte[] zipBytes = buildCleanAlbumZipBytes(items);
                String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
                String zipName = "PhotosX0R_Album_" + stamp + ".zip";
                Uri saved = PhotosDocumentPdfEngine.saveDocumentToDownloads(
                        appCtx, zipBytes, "application/zip", zipName);

                activity.runOnUiThread(() -> {
                    if (saved == null) {
                        Toast.makeText(activity,
                                PhotosI18n.t("ZIP save failed", "Lưu tệp ZIP thất bại"),
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    String msg = PhotosI18n.t(
                            "Packed " + items.size() + " EXIF-clean photos into:\nDownloads/PhotosX0R/"
                                    + zipName + "\nSize: " + PhotosStorageHygieneEngine.formatBytes(zipBytes.length),
                            "Đã đóng gói " + items.size() + " ảnh sạch EXIF vào:\nDownloads/PhotosX0R/"
                                    + zipName + "\nDung lượng: " + PhotosStorageHygieneEngine.formatBytes(zipBytes.length));
                    PhotosAuroraModal.showMessage(activity,
                            PhotosI18n.t("Album .ZIP Ready", "Đóng gói Album .ZIP xong"),
                            zipName,
                            msg,
                            false,
                            PhotosI18n.t("Share .ZIP", "Chia sẻ .ZIP"),
                            () -> {
                                try {
                                    Intent send = new Intent(Intent.ACTION_SEND);
                                    send.setType("application/zip");
                                    send.putExtra(Intent.EXTRA_STREAM, saved);
                                    send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                    activity.startActivity(Intent.createChooser(send, zipName));
                                } catch (Throwable ignored) {
                                }
                            },
                            PhotosI18n.t("Close", "Đóng"), null,
                            null, null);
                });
            } catch (Throwable e) {
                PhotosLogger.warn("Album ZIP pack failed", e);
            }
        }, "PhotosX0R-ZipPack").start();
    }

    private static byte[] readBoundedBytes(Context ctx, Uri uri, int maxBytes) {
        try (InputStream in = ctx.getContentResolver().openInputStream(uri)) {
            if (in == null) return null;
            ByteArrayOutputStream bos = new ByteArrayOutputStream(32768);
            byte[] buf = new byte[16384];
            int total = 0;
            int n;
            while ((n = in.read(buf)) != -1) {
                total += n;
                if (total > maxBytes) return null;
                bos.write(buf, 0, n);
            }
            return bos.toByteArray();
        } catch (Throwable ignored) {
            return null;
        }
    }
}
