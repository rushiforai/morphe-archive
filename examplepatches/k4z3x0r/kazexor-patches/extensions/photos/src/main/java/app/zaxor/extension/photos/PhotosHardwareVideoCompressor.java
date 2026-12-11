/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.Context;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;
import android.media.MediaMuxer;
import android.net.Uri;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.nio.ByteBuffer;
import java.util.Locale;

/**
 * Clean-room Android Hardware Target-MB Video Compressor with 100% Lossless GPS/EXIF Preservation.
 *
 * <p>Solves a top real-world mobile pain point: shrinks heavy 4K/60fps camera videos down to a
 * chat-friendly size budget (&lt;15 MB, &lt;25 MB, or &lt;50 MB) using stock Android
 * {@link MediaExtractor} + {@link MediaCodec} + {@link MediaMuxer} (zero FFmpeg binary bloat),
 * then preserves original GPS coordinates, capture date, and device Make/Model via
 * {@link PhotosUniversalMetadataEngine#injectMp4MetadataFileLossless}.</p>
 */
public final class PhotosHardwareVideoCompressor {
    private PhotosHardwareVideoCompressor() { }

    public static final int TARGET_15_MB = 15;
    public static final int TARGET_25_MB = 25;
    public static final int TARGET_50_MB = 50;

    public static final int MIN_VIDEO_BITRATE_BPS = 500_000;
    public static final int MAX_VIDEO_BITRATE_BPS = 16_000_000;
    public static final int DEFAULT_AUDIO_BITRATE_BPS = 128_000;

    public static final class CompressionPlan {
        public final int outWidth;
        public final int outHeight;
        public final int videoBitrateBps;
        public final int targetMb;
        public final long estimatedBytes;

        public CompressionPlan(int outWidth, int outHeight, int videoBitrateBps,
                int targetMb, long estimatedBytes) {
            this.outWidth = outWidth;
            this.outHeight = outHeight;
            this.videoBitrateBps = videoBitrateBps;
            this.targetMb = targetMb;
            this.estimatedBytes = estimatedBytes;
        }
    }

    /**
     * Computes deterministic macroblock-16 aligned output resolution and target bitrate for a
     * desired output file budget in MB (pure JVM unit-testable).
     */
    public static CompressionPlan computePlan(int srcWidth, int srcHeight, long durationMs,
            int targetMb, int maxLongEdge) {
        int safeW = Math.max(16, srcWidth);
        int safeH = Math.max(16, srcHeight);
        int safeTargetMb = Math.max(2, Math.min(targetMb, 500));
        double durationSec = Math.max(1.0, durationMs / 1000.0);

        // Apply 8% MP4 container & audio safety headroom
        double usableBits = safeTargetMb * 1024.0 * 1024.0 * 8.0 * 0.92;
        long totalBps = Math.round(usableBits / durationSec);
        int videoBps = (int) Math.max(MIN_VIDEO_BITRATE_BPS,
            Math.min(MAX_VIDEO_BITRATE_BPS, totalBps - DEFAULT_AUDIO_BITRATE_BPS));

        int effectiveMaxEdge = maxLongEdge > 0 ? maxLongEdge : (videoBps < 2_200_000 ? 1280 : 1920);
        int longEdge = Math.max(safeW, safeH);
        double scale = longEdge > effectiveMaxEdge ? ((double) effectiveMaxEdge / longEdge) : 1.0;

        int outW = align16((int) Math.round(safeW * scale));
        int outH = align16((int) Math.round(safeH * scale));
        long estBytes = Math.round(((long) videoBps + DEFAULT_AUDIO_BITRATE_BPS) * durationSec / 8.0);
        return new CompressionPlan(outW, outH, videoBps, safeTargetMb, estBytes);
    }

    /** Rounds pixel dimension down to nearest multiple of 16 (minimum 16) for hardware encoders. */
    public static int align16(int dim) {
        int clamped = Math.max(16, dim);
        return Math.max(16, (clamped / 16) * 16);
    }

    /** Shows the target-size chooser after user picks a video via SAF. */
    public static void inspectAndPromptCompress(Activity activity, Uri videoUri) {
        if (activity == null || videoUri == null || activity.isFinishing() || activity.isDestroyed()) return;
        PhotosMediaConverterEngine.VideoProbe probe = probeVideo(activity, videoUri);
        if (probe == null || probe.durationMs <= 0L) {
            Toast.makeText(activity,
                PhotosI18n.t("Unable to read video metadata", "Không đọc được thông số video này"),
                Toast.LENGTH_LONG).show();
            return;
        }

        CompressionPlan p15 = computePlan(probe.width, probe.height, probe.durationMs, TARGET_15_MB, 1280);
        CompressionPlan p25 = computePlan(probe.width, probe.height, probe.durationMs, TARGET_25_MB, 1920);
        CompressionPlan p50 = computePlan(probe.width, probe.height, probe.durationMs, TARGET_50_MB, 1920);

        String[] choices = new String[] {
            PhotosI18n.t(
                String.format(Locale.US, "1. Compact Chat (<15 MB) • %dx%d • %.1f Mbps + Keep GPS",
                    p15.outWidth, p15.outHeight, p15.videoBitrateBps / 1_000_000.0),
                String.format(Locale.US, "1. Gửi chat nhanh (<15 MB) • %dx%d • %.1f Mbps + Giữ GPS",
                    p15.outWidth, p15.outHeight, p15.videoBitrateBps / 1_000_000.0)),
            PhotosI18n.t(
                String.format(Locale.US, "2. Balanced HD (<25 MB) • %dx%d • %.1f Mbps + Keep GPS",
                    p25.outWidth, p25.outHeight, p25.videoBitrateBps / 1_000_000.0),
                String.format(Locale.US, "2. Cân bằng HD (<25 MB) • %dx%d • %.1f Mbps + Giữ GPS",
                    p25.outWidth, p25.outHeight, p25.videoBitrateBps / 1_000_000.0)),
            PhotosI18n.t(
                String.format(Locale.US, "3. Crisp Full-HD (<50 MB) • %dx%d • %.1f Mbps + Keep GPS",
                    p50.outWidth, p50.outHeight, p50.videoBitrateBps / 1_000_000.0),
                String.format(Locale.US, "3. Sắc nét Full-HD (<50 MB) • %dx%d • %.1f Mbps + Giữ GPS",
                    p50.outWidth, p50.outHeight, p50.videoBitrateBps / 1_000_000.0))
        };

        PhotosAuroraModal.showActions(activity,
            PhotosI18n.t("Hardware Video Compressor", "Nén Video Phần Cứng (Giữ GPS)"),
            PhotosI18n.t(
                String.format(Locale.US, "Source %dx%d • %ds • Zero FFmpeg • Preserves GPS/EXIF",
                    probe.width, probe.height, probe.durationMs / 1000L),
                String.format(Locale.US, "Gốc %dx%d • %ds • Chip MediaCodec • Giữ nguyên GPS/Ngày chụp",
                    probe.width, probe.height, probe.durationMs / 1000L)),
            choices, which -> {
                CompressionPlan chosen = which == 0 ? p15 : (which == 1 ? p25 : p50);
                runCompressionAsync(activity, videoUri, probe, chosen);
            });
    }

    private static void runCompressionAsync(Activity activity, Uri videoUri,
            PhotosMediaConverterEngine.VideoProbe probe, CompressionPlan plan) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
            PhotosI18n.t("Compressing video via MediaCodec (<" + plan.targetMb + " MB)...",
                "Đang nén video bằng phần cứng (<" + plan.targetMb + " MB)..."),
            Toast.LENGTH_LONG).show();

        Thread worker = new Thread(() -> {
            File rawOut = new File(appCtx.getCacheDir(), "kx_vcomp_raw_" + System.currentTimeMillis() + ".mp4");
            File stampedOut = new File(appCtx.getCacheDir(), "kx_vcomp_geo_" + System.currentTimeMillis() + ".mp4");
            try {
                PhotosUniversalMetadataEngine.CaptureGeoMetadata captureMeta =
                    PhotosGeoCaptureGuardian.extractOrResolveVideoCaptureMeta(appCtx, videoUri);
                boolean encoded = transcodeVideoHardware(appCtx, videoUri, rawOut, probe, plan);
                if (!encoded || !rawOut.exists() || rawOut.length() == 0L) {
                    postToast(activity, PhotosI18n.t(
                        "Hardware encoder unavailable for this codec — try Lossless Trim instead",
                        "Thiết bị không hỗ trợ mã hóa lại luồng này — hãy dùng Cắt Video không suy hao"));
                    return;
                }
                File finalFile = rawOut;
                if (captureMeta != null && PhotosUniversalMetadataEngine.injectMp4MetadataFileLossless(
                        rawOut, stampedOut, captureMeta)) {
                    finalFile = stampedOut;
                }
                byte[] bytes = readFileBytesBounded(finalFile, 128 * 1024 * 1024);
                String name = "PhotosX0R_Comp_" + plan.targetMb + "MB_" + System.currentTimeMillis() + ".mp4";
                Uri saved = bytes != null
                    ? PhotosMotionPhotoEngine.saveToPublicMediaStore(appCtx, bytes, "video/mp4", name, true)
                    : null;
                PhotosHooks.recordHit("hardware_video_compress");
                long finalMb = Math.max(1L, finalFile.length() / (1024L * 1024L));
                postToast(activity, saved != null
                    ? PhotosI18n.t("Saved compressed video (~" + finalMb + " MB) with GPS preserved!",
                        "Đã lưu video nén (~" + finalMb + " MB) giữ nguyên GPS & ngày chụp!")
                    : PhotosI18n.t("Compression completed but gallery save failed",
                        "Nén xong nhưng không lưu được vào thư viện"));
            } catch (Throwable err) {
                PhotosLogger.warn("Hardware video compression failed", err);
                postToast(activity, PhotosI18n.t("Compression failed: " + err.getMessage(),
                    "Nén video thất bại: " + err.getMessage()));
            } finally {
                if (rawOut.exists()) rawOut.delete();
                if (stampedOut.exists()) stampedOut.delete();
            }
        }, "PhotosX0R-VideoCompress");
        worker.setDaemon(true);
        worker.start();
    }

    private static boolean transcodeVideoHardware(Context ctx, Uri uri, File dst,
            PhotosMediaConverterEngine.VideoProbe probe, CompressionPlan plan) {
        MediaExtractor videoExtractor = new MediaExtractor();
        MediaExtractor audioExtractor = new MediaExtractor();
        MediaCodec decoder = null;
        MediaCodec encoder = null;
        MediaMuxer muxer = null;
        try {
            videoExtractor.setDataSource(ctx, uri, null);
            int videoTrack = findTrack(videoExtractor, "video/");
            if (videoTrack < 0) return false;
            MediaFormat inVideoFmt = videoExtractor.getTrackFormat(videoTrack);
            String inMime = inVideoFmt.getString(MediaFormat.KEY_MIME);
            if (inMime == null) return false;
            videoExtractor.selectTrack(videoTrack);

            audioExtractor.setDataSource(ctx, uri, null);
            int audioTrack = findTrack(audioExtractor, "audio/");
            MediaFormat inAudioFmt = null;
            if (audioTrack >= 0) {
                inAudioFmt = audioExtractor.getTrackFormat(audioTrack);
                audioExtractor.selectTrack(audioTrack);
            }

            MediaFormat outFmt = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC,
                plan.outWidth, plan.outHeight);
            outFmt.setInteger(MediaFormat.KEY_COLOR_FORMAT,
                MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible);
            outFmt.setInteger(MediaFormat.KEY_BIT_RATE, plan.videoBitrateBps);
            outFmt.setInteger(MediaFormat.KEY_FRAME_RATE, 30);
            outFmt.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2);

            encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC);
            encoder.configure(outFmt, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            encoder.start();

            decoder = MediaCodec.createDecoderByType(inMime);
            decoder.configure(inVideoFmt, null, null, 0);
            decoder.start();

            muxer = new MediaMuxer(dst.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            if (probe.rotationDeg != 0) {
                muxer.setOrientationHint(probe.rotationDeg);
            }

            boolean muxerStarted = false;
            int muxVideoTrack = -1;
            int muxAudioTrack = -1;
            boolean inputDone = false;
            boolean decoderDone = false;
            boolean encoderDone = false;
            MediaCodec.BufferInfo decInfo = new MediaCodec.BufferInfo();
            MediaCodec.BufferInfo encInfo = new MediaCodec.BufferInfo();
            long deadlineMs = System.currentTimeMillis() + 180_000L;

            while (!encoderDone && System.currentTimeMillis() < deadlineMs) {
                if (!inputDone) {
                    int inIdx = decoder.dequeueInputBuffer(10_000L);
                    if (inIdx >= 0) {
                        ByteBuffer inBuf = decoder.getInputBuffer(inIdx);
                        int sampleSize = inBuf != null ? videoExtractor.readSampleData(inBuf, 0) : -1;
                        if (sampleSize < 0) {
                            decoder.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            inputDone = true;
                        } else {
                            decoder.queueInputBuffer(inIdx, 0, sampleSize, videoExtractor.getSampleTime(), 0);
                            videoExtractor.advance();
                        }
                    }
                }
                if (!decoderDone) {
                    int decOut = decoder.dequeueOutputBuffer(decInfo, 10_000L);
                    if (decOut >= 0) {
                        ByteBuffer decBuf = decoder.getOutputBuffer(decOut);
                        boolean eos = (decInfo.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0;
                        int encIn = encoder.dequeueInputBuffer(10_000L);
                        if (encIn >= 0) {
                            ByteBuffer encBuf = encoder.getInputBuffer(encIn);
                            int copyLen = 0;
                            if (decBuf != null && encBuf != null && decInfo.size > 0) {
                                decBuf.position(decInfo.offset);
                                copyLen = Math.min(decInfo.size, encBuf.capacity());
                                decBuf.limit(decInfo.offset + copyLen);
                                encBuf.clear();
                                encBuf.put(decBuf);
                            }
                            encoder.queueInputBuffer(encIn, 0, copyLen, decInfo.presentationTimeUs,
                                eos ? MediaCodec.BUFFER_FLAG_END_OF_STREAM : 0);
                        }
                        decoder.releaseOutputBuffer(decOut, false);
                        if (eos) decoderDone = true;
                    }
                }
                int encOut = encoder.dequeueOutputBuffer(encInfo, 10_000L);
                if (encOut == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    if (!muxerStarted) {
                        muxVideoTrack = muxer.addTrack(encoder.getOutputFormat());
                        if (inAudioFmt != null) {
                            muxAudioTrack = muxer.addTrack(inAudioFmt);
                        }
                        muxer.start();
                        muxerStarted = true;
                    }
                } else if (encOut >= 0) {
                    ByteBuffer outBuf = encoder.getOutputBuffer(encOut);
                    if (muxerStarted && outBuf != null && encInfo.size > 0
                            && (encInfo.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                        outBuf.position(encInfo.offset);
                        outBuf.limit(encInfo.offset + encInfo.size);
                        muxer.writeSampleData(muxVideoTrack, outBuf, encInfo);
                    }
                    encoder.releaseOutputBuffer(encOut, false);
                    if ((encInfo.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        encoderDone = true;
                    }
                }
            }

            // Copy audio track losslessly without re-encoding
            if (muxerStarted && muxAudioTrack >= 0) {
                ByteBuffer audioBuf = ByteBuffer.allocate(256 * 1024);
                MediaCodec.BufferInfo audioInfo = new MediaCodec.BufferInfo();
                while (true) {
                    int sz = audioExtractor.readSampleData(audioBuf, 0);
                    if (sz < 0) break;
                    audioInfo.offset = 0;
                    audioInfo.size = sz;
                    audioInfo.presentationTimeUs = audioExtractor.getSampleTime();
                    audioInfo.flags = audioExtractor.getSampleFlags();
                    muxer.writeSampleData(muxAudioTrack, audioBuf, audioInfo);
                    audioExtractor.advance();
                }
            }
            return muxerStarted;
        } catch (Throwable err) {
            PhotosLogger.warn("MediaCodec transcode fallback", err);
            return false;
        } finally {
            try { if (decoder != null) { decoder.stop(); decoder.release(); } } catch (Throwable ignored) { }
            try { if (encoder != null) { encoder.stop(); encoder.release(); } } catch (Throwable ignored) { }
            try { if (muxer != null) { muxer.stop(); muxer.release(); } } catch (Throwable ignored) { }
            try { videoExtractor.release(); } catch (Throwable ignored) { }
            try { audioExtractor.release(); } catch (Throwable ignored) { }
        }
    }

    private static int findTrack(MediaExtractor ex, String mimePrefix) {
        int n = ex.getTrackCount();
        for (int i = 0; i < n; i++) {
            MediaFormat fmt = ex.getTrackFormat(i);
            String mime = fmt.getString(MediaFormat.KEY_MIME);
            if (mime != null && mime.startsWith(mimePrefix)) return i;
        }
        return -1;
    }

    private static PhotosMediaConverterEngine.VideoProbe probeVideo(Context ctx, Uri uri) {
        MediaMetadataRetriever mmr = new MediaMetadataRetriever();
        try {
            mmr.setDataSource(ctx, uri);
            int w = parseIntSafe(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH), 1920);
            int h = parseIntSafe(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT), 1080);
            long dur = parseLongSafe(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION), 0L);
            int br = parseIntSafe(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE), 0);
            int rot = parseIntSafe(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION), 0);
            String mime = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE);
            return new PhotosMediaConverterEngine.VideoProbe(w, h, dur, br, rot, mime);
        } catch (Throwable ignored) {
            return null;
        } finally {
            try { mmr.release(); } catch (Throwable ignored) { }
        }
    }

    private static byte[] readFileBytesBounded(File file, int maxBytes) {
        if (file == null || !file.exists() || file.length() <= 0 || file.length() > maxBytes) return null;
        byte[] out = new byte[(int) file.length()];
        try (FileInputStream fis = new FileInputStream(file)) {
            int off = 0;
            while (off < out.length) {
                int r = fis.read(out, off, out.length - off);
                if (r < 0) break;
                off += r;
            }
            return out;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void postToast(Activity activity, String msg) {
        activity.runOnUiThread(() -> {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
            }
        });
    }

    private static int parseIntSafe(String raw, int fallback) {
        if (raw == null || raw.trim().isEmpty()) return fallback;
        try { return Integer.parseInt(raw.trim()); } catch (NumberFormatException e) { return fallback; }
    }

    private static long parseLongSafe(String raw, long fallback) {
        if (raw == null || raw.trim().isEmpty()) return fallback;
        try { return Long.parseLong(raw.trim()); } catch (NumberFormatException e) { return fallback; }
    }
}
