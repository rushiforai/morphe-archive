/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.newx.misc;

import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import android.os.Build;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;

/**
 * Pure-Java RIFF {@code WEBP} animated container muxer and MP4-to-Animated-WebP converter.
 *
 * <p>Builds RFC 9649 compliant animated WebP files ({@code RIFF} + {@code WEBP} + {@code VP8X} +
 * {@code ANIM} + {@code ANMF} chunks) from Android's built-in single-frame WebP encoder with zero
 * external native libraries.
 */
final class AnimatedWebpEncoder {
    static final int QUALITY_COMPACT = 0;
    static final int QUALITY_BALANCED = 1;
    static final int QUALITY_HIGH = 2;

    private static final int MIN_DIMENSION_PX = 16;
    private static final int MAX_CANVAS_DIMENSION = 1 << 24;
    private static final int MAX_DURATION_MS = 0xFFFFFF;
    private static final int MIN_MP4_FRAME_DURATION_MS = 20;
    private static final int BATCH_SIZE = 16;
    private static final int VP8X_FLAG_ANIMATION = 0x02;
    private static final int VP8X_FLAG_ALPHA = 0x10;
    private static final int ANMF_FLAGS_NO_BLEND_NO_DISPOSE = 0x02;

    /** Quality tier parameters for MP4 -> Animated WebP export. */
    static final class QualitySpec {
        final int tier;
        final String key;
        final int webpQuality;
        final int targetFps;
        final int maxDimensionPx;
        final int maxFrames;

        QualitySpec(int tier, String key, int webpQuality, int targetFps, int maxDimensionPx, int maxFrames) {
            this.tier = tier;
            this.key = key;
            this.webpQuality = webpQuality;
            this.targetFps = targetFps;
            this.maxDimensionPx = maxDimensionPx;
            this.maxFrames = maxFrames;
        }
    }

    static final QualitySpec SPEC_COMPACT =
            new QualitySpec(QUALITY_COMPACT, DownloadSettings.GIF_QUALITY_COMPACT, 60, 12, 480, 100);
    static final QualitySpec SPEC_BALANCED =
            new QualitySpec(QUALITY_BALANCED, DownloadSettings.GIF_QUALITY_BALANCED, 78, 15, 640, 120);
    static final QualitySpec SPEC_HIGH =
            new QualitySpec(QUALITY_HIGH, DownloadSettings.GIF_QUALITY_HIGH, 90, 20, 800, 180);

    @FunctionalInterface
    interface CancellationCheck {
        boolean isCancelled();
    }

    @FunctionalInterface
    interface ProgressCallback {
        void onProgress(int completedFrames, int totalFrames);
    }

    private static final class FrameEntry {
        final byte[] payload;
        final int durationMs;

        FrameEntry(byte[] payload, int durationMs) {
            this.payload = payload;
            this.durationMs = durationMs;
        }
    }

    private final int canvasWidth;
    private final int canvasHeight;
    private final List<FrameEntry> frames = new ArrayList<>();
    private int backgroundColorBgra = 0;
    private int loopCount = 0;
    private boolean hasAlpha = false;

    AnimatedWebpEncoder(int canvasWidth, int canvasHeight) {
        if (canvasWidth < 1 || canvasWidth > MAX_CANVAS_DIMENSION) {
            throw new IllegalArgumentException("Invalid WebP canvas width: " + canvasWidth);
        }
        if (canvasHeight < 1 || canvasHeight > MAX_CANVAS_DIMENSION) {
            throw new IllegalArgumentException("Invalid WebP canvas height: " + canvasHeight);
        }
        this.canvasWidth = canvasWidth;
        this.canvasHeight = canvasHeight;
    }

    void setBackgroundColor(int bgColorBgra) {
        this.backgroundColorBgra = bgColorBgra;
    }

    void setLoopCount(int loopCount) {
        if (loopCount < 0 || loopCount > 0xFFFF) {
            throw new IllegalArgumentException("Invalid WebP loop count: " + loopCount);
        }
        this.loopCount = loopCount;
    }

    /**
     * Appends an already-extracted frame payload ({@code VP8 }, {@code VP8L}, or
     * {@code ALPH}+{@code VP8 }) covering the full canvas.
     */
    void addFrame(byte[] framePayload, int durationMs) {
        if (framePayload == null || framePayload.length == 0) {
            throw new IllegalArgumentException("WebP frame payload must not be empty");
        }
        int clampedDuration = Math.max(0, Math.min(MAX_DURATION_MS, durationMs));
        if (payloadContainsAlpha(framePayload)) {
            hasAlpha = true;
        }
        frames.add(new FrameEntry(framePayload, clampedDuration));
    }

    /** Extracts the raw frame bitstream chunk(s) from a single-frame WebP file and appends it. */
    void addSingleFrameWebp(byte[] singleFrameWebp, int durationMs) throws IOException {
        addFrame(extractSingleFramePayload(singleFrameWebp), durationMs);
    }

    int frameCount() {
        return frames.size();
    }

    /** Writes the assembled animated RIFF {@code WEBP} container to {@code output}. */
    void writeTo(OutputStream output) throws IOException {
        if (frames.isEmpty()) {
            throw new IOException("Cannot write animated WebP with zero frames");
        }

        // RIFF payload = "WEBP" (4) + VP8X chunk (18) + ANIM chunk (14) + all ANMF chunks.
        long riffSize = 4L + 18L + 14L;
        for (FrameEntry frame : frames) {
            long anmfPayloadSize = 16L + frame.payload.length;
            long anmfPad = anmfPayloadSize & 1L;
            riffSize += 8L + anmfPayloadSize + anmfPad;
        }
        if (riffSize > 0xFFFFFFFFL) {
            throw new IOException("Animated WebP exceeds maximum RIFF container size: " + riffSize);
        }

        // RIFF header
        writeFourCC(output, 'R', 'I', 'F', 'F');
        writeUint32LE(output, (int) riffSize);
        writeFourCC(output, 'W', 'E', 'B', 'P');

        // VP8X extended header (10-byte payload)
        writeFourCC(output, 'V', 'P', '8', 'X');
        writeUint32LE(output, 10);
        int vp8xFlags = VP8X_FLAG_ANIMATION | (hasAlpha ? VP8X_FLAG_ALPHA : 0);
        output.write(vp8xFlags);
        output.write(0);
        output.write(0);
        output.write(0);
        writeUint24LE(output, canvasWidth - 1);
        writeUint24LE(output, canvasHeight - 1);

        // ANIM chunk (6-byte payload: 4-byte BGRA background + 2-byte loop count)
        writeFourCC(output, 'A', 'N', 'I', 'M');
        writeUint32LE(output, 6);
        writeUint32LE(output, backgroundColorBgra);
        writeUint16LE(output, loopCount);

        // ANMF chunks
        for (FrameEntry frame : frames) {
            int anmfPayloadSize = 16 + frame.payload.length;
            writeFourCC(output, 'A', 'N', 'M', 'F');
            writeUint32LE(output, anmfPayloadSize);
            // Frame X / 2 = 0, Frame Y / 2 = 0
            writeUint24LE(output, 0);
            writeUint24LE(output, 0);
            // Frame width - 1, height - 1
            writeUint24LE(output, canvasWidth - 1);
            writeUint24LE(output, canvasHeight - 1);
            // Duration in milliseconds (24-bit LE)
            writeUint24LE(output, frame.durationMs);
            // Flags: bit 1 = do not alpha-blend (0x02), bit 0 = do not dispose (0x00)
            output.write(ANMF_FLAGS_NO_BLEND_NO_DISPOSE);
            output.write(frame.payload);
            if ((anmfPayloadSize & 1) != 0) {
                output.write(0);
            }
        }
        output.flush();
    }

    byte[] toByteArray() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writeTo(out);
        return out.toByteArray();
    }

    /**
     * Strips the outer {@code RIFF....WEBP} container from a single-frame WebP byte array and
     * returns the raw frame bitstream sub-chunk(s): {@code VP8 }, {@code VP8L}, or
     * {@code ALPH}+{@code VP8 }. Each returned sub-chunk includes RIFF even-byte padding so it
     * can be embedded directly inside an {@code ANMF} chunk across all WebP demuxers.
     */
    static byte[] extractSingleFramePayload(byte[] singleFrameWebp) throws IOException {
        if (singleFrameWebp == null || singleFrameWebp.length < 20) {
            throw new IOException("Single-frame WebP is too short");
        }
        if (!matchesFourCC(singleFrameWebp, 0, 'R', 'I', 'F', 'F')
                || !matchesFourCC(singleFrameWebp, 8, 'W', 'E', 'B', 'P')) {
            throw new IOException("Input does not have a valid RIFF/WEBP header");
        }

        long declaredRiffSize = readUint32LE(singleFrameWebp, 4);
        if (declaredRiffSize < 4L) {
            throw new IOException("Invalid RIFF size in single-frame WebP: " + declaredRiffSize);
        }
        int limit = (int) Math.min((long) singleFrameWebp.length, 8L + declaredRiffSize);

        byte[] alphChunk = null;
        byte[] imageChunk = null;
        boolean imageIsLossyVp8 = false;

        int offset = 12;
        while (offset + 8 <= limit) {
            long chunkSizeLong = readUint32LE(singleFrameWebp, offset + 4);
            if (chunkSizeLong < 0L || offset + 8L + chunkSizeLong > limit) {
                throw new IOException("Truncated chunk in single-frame WebP at offset " + offset);
            }
            int chunkSize = (int) chunkSizeLong;
            if (matchesFourCC(singleFrameWebp, offset, 'A', 'L', 'P', 'H')) {
                alphChunk = copyPaddedChunk(singleFrameWebp, offset, chunkSize);
            } else if (matchesFourCC(singleFrameWebp, offset, 'V', 'P', '8', ' ')) {
                imageChunk = copyPaddedChunk(singleFrameWebp, offset, chunkSize);
                imageIsLossyVp8 = true;
                break;
            } else if (matchesFourCC(singleFrameWebp, offset, 'V', 'P', '8', 'L')) {
                imageChunk = copyPaddedChunk(singleFrameWebp, offset, chunkSize);
                imageIsLossyVp8 = false;
                break;
            }

            long paddedNext = offset + 8L + chunkSize + (chunkSize & 1);
            if (paddedNext > limit) {
                break;
            }
            offset = (int) paddedNext;
        }

        if (imageChunk == null) {
            throw new IOException("No VP8 or VP8L bitstream chunk found in single-frame WebP");
        }
        if (alphChunk != null && imageIsLossyVp8) {
            byte[] combined = new byte[alphChunk.length + imageChunk.length];
            System.arraycopy(alphChunk, 0, combined, 0, alphChunk.length);
            System.arraycopy(imageChunk, 0, combined, alphChunk.length, imageChunk.length);
            return combined;
        }
        return imageChunk;
    }

    static QualitySpec specForTier(int qualityTier) {
        if (qualityTier <= QUALITY_COMPACT) return SPEC_COMPACT;
        if (qualityTier >= QUALITY_HIGH) return SPEC_HIGH;
        return SPEC_BALANCED;
    }

    static int qualityTierFromSetting(@Nullable String value) {
        if (DownloadSettings.GIF_QUALITY_COMPACT.equals(value)) return QUALITY_COMPACT;
        if (DownloadSettings.GIF_QUALITY_HIGH.equals(value)) return QUALITY_HIGH;
        return QUALITY_BALANCED;
    }

    static int configuredQualityTierSafe() {
        try {
            return qualityTierFromSetting(DownloadSettings.gifQuality());
        } catch (RuntimeException ignored) {
            return QUALITY_BALANCED;
        }
    }

    static int computeFrameCount(long durationMs, QualitySpec spec) {
        if (durationMs <= 0L) return 1;
        QualitySpec active = spec != null ? spec : SPEC_BALANCED;
        int desired = (int) Math.round((durationMs / 1000.0) * active.targetFps);
        return Math.max(1, Math.min(active.maxFrames, desired));
    }

    /**
     * Converts an MP4 file into a looping animated WebP written to {@code output}.
     */
    static void encodeFromMp4(
            File mp4File,
            OutputStream output,
            int qualityTier,
            @Nullable CancellationCheck cancelled
    ) throws IOException {
        encodeFromMp4(mp4File, output, qualityTier, cancelled, null, null);
    }

    static void encodeFromMp4(
            File mp4File,
            OutputStream output,
            int qualityTier,
            @Nullable CancellationCheck cancelled,
            @Nullable StringBuilder report,
            @Nullable ProgressCallback progress
    ) throws IOException {
        checkCancelled(cancelled);
        QualitySpec spec = specForTier(qualityTier);
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(mp4File.getAbsolutePath());
            long durationMs = parseLong(
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION),
                    0L
            );
            int rawWidth = parseInt(
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH),
                    0
            );
            int rawHeight = parseInt(
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT),
                    0
            );
            int rotation = parseInt(
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION),
                    0
            );
            int totalSourceFrames = parseInt(
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_FRAME_COUNT),
                    0
            );
            if (rotation == 90 || rotation == 270) {
                int tmp = rawWidth;
                rawWidth = rawHeight;
                rawHeight = tmp;
            }
            if (durationMs <= 0L) durationMs = 1_000L;

            int[] targetSize = Mp4ToGifConverter.scaledDimensions(rawWidth, rawHeight, spec.maxDimensionPx);
            int targetFrameCount = computeFrameCount(durationMs, spec);

            if (report != null) {
                report.append("webp-convert: preset=").append(spec.key)
                        .append(" quality=").append(spec.webpQuality)
                        .append(" source=").append(rawWidth).append('x').append(rawHeight)
                        .append(" durationMs=").append(durationMs)
                        .append(" sourceFrames=").append(totalSourceFrames)
                        .append(" target=").append(targetSize[0]).append('x').append(targetSize[1])
                        .append(" targetFrames=").append(targetFrameCount).append('\n');
            }

            FrameEmitter emitter = new FrameEmitter(
                    targetSize[0],
                    targetSize[1],
                    spec,
                    durationMs,
                    targetFrameCount,
                    progress
            );

            boolean usedBatchPath = false;
            if (totalSourceFrames > 0) {
                usedBatchPath = extractViaFrameBatches(
                        retriever,
                        totalSourceFrames,
                        targetFrameCount,
                        durationMs,
                        emitter,
                        cancelled
                );
            }
            if (!usedBatchPath && emitter.encodedFrames() == 0 && !emitter.hasPending()) {
                extractViaScaledTimestamps(
                        retriever,
                        durationMs,
                        targetFrameCount,
                        targetSize[0],
                        targetSize[1],
                        spec.maxDimensionPx,
                        emitter,
                        cancelled
                );
            }

            AnimatedWebpEncoder encoder = emitter.finishAndBuild();
            checkCancelled(cancelled);
            encoder.writeTo(output);

            if (report != null) {
                report.append("webp-convert: encoded ").append(encoder.frameCount())
                        .append(" frames\n");
            }
        } finally {
            try {
                retriever.release();
            } catch (RuntimeException | IOException ignored) {
            }
        }
    }

    private static boolean extractViaFrameBatches(
            MediaMetadataRetriever retriever,
            int totalSourceFrames,
            int targetFrameCount,
            long durationMs,
            FrameEmitter emitter,
            @Nullable CancellationCheck cancelled
    ) throws IOException {
        int[] selected = Mp4ToGifConverter.selectSourceFrameIndices(totalSourceFrames, targetFrameCount);
        if (selected.length == 0) return false;

        MediaMetadataRetriever.BitmapParams params = new MediaMetadataRetriever.BitmapParams();
        params.setPreferredConfig(Bitmap.Config.ARGB_8888);

        int selPos = 0;
        boolean decodedAny = false;
        while (selPos < selected.length) {
            checkCancelled(cancelled);
            int batchStart = selected[selPos];
            int batchEnd = Math.min(totalSourceFrames, batchStart + BATCH_SIZE);
            int batchCount = batchEnd - batchStart;
            List<Bitmap> batch;
            try {
                batch = retriever.getFramesAtIndex(batchStart, batchCount, params);
            } catch (RuntimeException exception) {
                return decodedAny;
            }
            if (batch == null || batch.isEmpty()) {
                return decodedAny;
            }
            try {
                for (int offset = 0; offset < batch.size(); offset++) {
                    Bitmap raw = batch.get(offset);
                    int sourceIndex = batchStart + offset;
                    boolean wanted = selPos < selected.length && selected[selPos] == sourceIndex;
                    if (wanted) {
                        selPos++;
                    }
                    if (raw == null) continue;
                    try {
                        if (wanted) {
                            checkCancelled(cancelled);
                            double timeMs = (sourceIndex * (double) durationMs) / totalSourceFrames;
                            emitter.accept(raw, timeMs);
                            decodedAny = true;
                        }
                    } finally {
                        if (!raw.isRecycled()) {
                            raw.recycle();
                        }
                    }
                }
                while (selPos < selected.length && selected[selPos] < batchEnd) {
                    selPos++;
                }
            } finally {
                for (Bitmap bitmap : batch) {
                    if (bitmap != null && !bitmap.isRecycled()) {
                        bitmap.recycle();
                    }
                }
            }
        }
        return decodedAny;
    }

    private static void extractViaScaledTimestamps(
            MediaMetadataRetriever retriever,
            long durationMs,
            int targetFrameCount,
            int dstWidth,
            int dstHeight,
            int maxDimensionPx,
            FrameEmitter emitter,
            @Nullable CancellationCheck cancelled
    ) throws IOException {
        int reqW = dstWidth > 0 ? dstWidth : maxDimensionPx;
        int reqH = dstHeight > 0 ? dstHeight : maxDimensionPx;
        double stepMs = (double) durationMs / targetFrameCount;
        for (int i = 0; i < targetFrameCount; i++) {
            checkCancelled(cancelled);
            double timeMs = i * stepMs;
            long timeUs = Math.round(timeMs * 1_000.0);
            Bitmap scaled = retriever.getScaledFrameAtTime(
                    timeUs,
                    MediaMetadataRetriever.OPTION_CLOSEST,
                    reqW,
                    reqH
            );
            if (scaled == null) continue;
            try {
                emitter.accept(scaled, timeMs);
            } finally {
                if (!scaled.isRecycled()) {
                    scaled.recycle();
                }
            }
        }
    }

    @SuppressWarnings("deprecation")
    private static boolean compressBitmapToWebp(Bitmap bitmap, int quality, OutputStream out) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY, quality, out);
        }
        return bitmap.compress(Bitmap.CompressFormat.WEBP, quality, out);
    }

    /** Tracks sub-millisecond timing carry across frames so FPS stays drift-free. */
    static final class DelayMsAccumulator {
        private double carryMs = 0.0;

        int nextDelayMs(double deltaMs) {
            double clampedMs = Math.max(MIN_MP4_FRAME_DURATION_MS, deltaMs);
            double exactMs = clampedMs + carryMs;
            int delayMs = Math.max(MIN_MP4_FRAME_DURATION_MS, (int) Math.round(exactMs));
            carryMs = exactMs - delayMs;
            return delayMs;
        }
    }

    private static final class FrameEmitter {
        private final QualitySpec spec;
        private final long durationMs;
        private final int targetFrameCount;
        @Nullable
        private final ProgressCallback progress;
        private final DelayMsAccumulator delayAccumulator = new DelayMsAccumulator();
        private final ByteArrayOutputStream frameBuffer = new ByteArrayOutputStream(32 * 1024);

        private int canvasWidth;
        private int canvasHeight;
        private AnimatedWebpEncoder encoder;
        private byte[] pendingPayload;
        private double pendingTimeMs;
        private boolean hasPending;
        private int encodedFrames;

        FrameEmitter(
                int dstWidth,
                int dstHeight,
                QualitySpec spec,
                long durationMs,
                int targetFrameCount,
                @Nullable ProgressCallback progress
        ) {
            this.canvasWidth = dstWidth;
            this.canvasHeight = dstHeight;
            this.spec = spec;
            this.durationMs = durationMs;
            this.targetFrameCount = Math.max(1, targetFrameCount);
            this.progress = progress;
        }

        void accept(Bitmap frame, double timeMs) throws IOException {
            if (canvasWidth <= 0 || canvasHeight <= 0) {
                int[] resolved = Mp4ToGifConverter.scaledDimensions(
                        frame.getWidth(),
                        frame.getHeight(),
                        spec.maxDimensionPx
                );
                canvasWidth = resolved[0] > 0 ? resolved[0] : Math.max(MIN_DIMENSION_PX, frame.getWidth());
                canvasHeight = resolved[1] > 0 ? resolved[1] : Math.max(MIN_DIMENSION_PX, frame.getHeight());
            }
            if (encoder == null) {
                encoder = new AnimatedWebpEncoder(canvasWidth, canvasHeight);
                encoder.setBackgroundColor(0);
                encoder.setLoopCount(0);
            }

            if (hasPending) {
                double deltaMs = timeMs - pendingTimeMs;
                if (deltaMs <= 0.0) {
                    deltaMs = (double) durationMs / targetFrameCount;
                }
                emitPending(deltaMs);
            }

            Bitmap normalized = frame;
            boolean scaledLocally = false;
            if (frame.getWidth() != canvasWidth || frame.getHeight() != canvasHeight) {
                normalized = Bitmap.createScaledBitmap(frame, canvasWidth, canvasHeight, true);
                scaledLocally = normalized != frame;
            }
            try {
                frameBuffer.reset();
                if (!compressBitmapToWebp(normalized, spec.webpQuality, frameBuffer)) {
                    throw new IOException("Bitmap.compress failed while encoding WebP frame");
                }
                pendingPayload = extractSingleFramePayload(frameBuffer.toByteArray());
                pendingTimeMs = timeMs;
                hasPending = true;
            } finally {
                if (scaledLocally && normalized != null && !normalized.isRecycled()) {
                    normalized.recycle();
                }
            }
        }

        AnimatedWebpEncoder finishAndBuild() throws IOException {
            if (hasPending) {
                double minStepMs = (double) durationMs / targetFrameCount;
                double remainingMs = Math.max(minStepMs, durationMs - pendingTimeMs);
                emitPending(remainingMs);
                hasPending = false;
            }
            if (encoder == null || encodedFrames == 0) {
                throw new IOException("No decodable frames found in GIF MP4");
            }
            return encoder;
        }

        private void emitPending(double deltaMs) {
            encoder.addFrame(pendingPayload, delayAccumulator.nextDelayMs(deltaMs));
            pendingPayload = null;
            encodedFrames++;
            if (progress != null) {
                progress.onProgress(encodedFrames, targetFrameCount);
            }
        }

        int encodedFrames() {
            return encodedFrames;
        }

        boolean hasPending() {
            return hasPending;
        }
    }

    private static boolean payloadContainsAlpha(byte[] payload) {
        return payload.length >= 8 && matchesFourCC(payload, 0, 'A', 'L', 'P', 'H');
    }

    private static byte[] copyPaddedChunk(byte[] source, int offset, int chunkSize) {
        int pad = chunkSize & 1;
        byte[] chunk = new byte[8 + chunkSize + pad];
        System.arraycopy(source, offset, chunk, 0, 8 + chunkSize);
        return chunk;
    }

    private static boolean matchesFourCC(byte[] bytes, int offset, char a, char b, char c, char d) {
        return (bytes[offset] & 0xFF) == a
                && (bytes[offset + 1] & 0xFF) == b
                && (bytes[offset + 2] & 0xFF) == c
                && (bytes[offset + 3] & 0xFF) == d;
    }

    private static long readUint32LE(byte[] bytes, int offset) {
        return (bytes[offset] & 0xFFL)
                | ((bytes[offset + 1] & 0xFFL) << 8)
                | ((bytes[offset + 2] & 0xFFL) << 16)
                | ((bytes[offset + 3] & 0xFFL) << 24);
    }

    private static void writeFourCC(OutputStream out, char a, char b, char c, char d) throws IOException {
        out.write(a);
        out.write(b);
        out.write(c);
        out.write(d);
    }

    private static void writeUint16LE(OutputStream out, int value) throws IOException {
        out.write(value & 0xFF);
        out.write((value >>> 8) & 0xFF);
    }

    private static void writeUint24LE(OutputStream out, int value) throws IOException {
        out.write(value & 0xFF);
        out.write((value >>> 8) & 0xFF);
        out.write((value >>> 16) & 0xFF);
    }

    private static void writeUint32LE(OutputStream out, int value) throws IOException {
        out.write(value & 0xFF);
        out.write((value >>> 8) & 0xFF);
        out.write((value >>> 16) & 0xFF);
        out.write((value >>> 24) & 0xFF);
    }

    private static long parseLong(@Nullable String value, long fallback) {
        if (value == null) return fallback;
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static int parseInt(@Nullable String value, int fallback) {
        if (value == null) return fallback;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static void checkCancelled(@Nullable CancellationCheck cancelled) {
        if (cancelled != null && cancelled.isCancelled()) {
            throw new CancellationException("Animated WebP conversion cancelled");
        }
    }
}
