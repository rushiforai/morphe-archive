package app.morphe.extension.newx.misc;

import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;

import androidx.annotation.Nullable;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.function.BooleanSupplier;

/**
 * Converts an X GIF-class MP4 into a looping animated GIF89a file using fast single-pass
 * {@link MediaMetadataRetriever#getFramesAtIndex} batch extraction (with safe scaled fallback),
 * drift-free centisecond timing, and {@link AnimatedGifEncoder}.
 */
final class Mp4ToGifConverter {
    private static final int MIN_DIMENSION_PX = 16;
    private static final int BATCH_SIZE = 16;

    /** Configurable GIF export quality tiers. */
    enum QualityPreset {
        COMPACT(DownloadSettings.GIF_QUALITY_COMPACT, 360, 12, 100, 15),
        BALANCED(DownloadSettings.GIF_QUALITY_BALANCED, 480, 15, 120, 10),
        HIGH(DownloadSettings.GIF_QUALITY_HIGH, 640, 20, 180, 8);

        final String key;
        final int maxDimensionPx;
        final int targetFps;
        final int maxFrames;
        final int quantSampleFactor;

        QualityPreset(
                String key,
                int maxDimensionPx,
                int targetFps,
                int maxFrames,
                int quantSampleFactor
        ) {
            this.key = key;
            this.maxDimensionPx = maxDimensionPx;
            this.targetFps = targetFps;
            this.maxFrames = maxFrames;
            this.quantSampleFactor = quantSampleFactor;
        }

        static QualityPreset fromSetting(@Nullable String value) {
            if (COMPACT.key.equals(value)) return COMPACT;
            if (HIGH.key.equals(value)) return HIGH;
            return BALANCED;
        }
    }

    /** Optional progress listener invoked after each encoded GIF frame. */
    interface ProgressCallback {
        void onProgress(int completedFrames, int totalFrames);
    }

    /**
     * Tracks fractional centisecond rounding error across frames so non-integer frame rates (e.g.
     * 15 FPS = 6.6667 cs) do not drift by ~5%, and dropped frames preserve playback speed.
     */
    static final class DelayAccumulator {
        private double carryCs = 0.0;

        int nextDelayCs(double deltaMs) {
            double clampedMs = Math.max(20.0, deltaMs);
            double exactCs = (clampedMs / 10.0) + carryCs;
            int delayCs = Math.max(2, (int) Math.round(exactCs));
            carryCs = exactCs - delayCs;
            return delayCs;
        }
    }

    private Mp4ToGifConverter() {
    }

    static void convert(
            File sourceMp4,
            File destinationGif,
            @Nullable StringBuilder report,
            BooleanSupplier cancelled
    ) throws IOException {
        convert(sourceMp4, destinationGif, configuredPresetSafe(), report, cancelled, null);
    }

    static void convert(
            File sourceMp4,
            File destinationGif,
            @Nullable StringBuilder report,
            BooleanSupplier cancelled,
            @Nullable ProgressCallback progress
    ) throws IOException {
        convert(sourceMp4, destinationGif, configuredPresetSafe(), report, cancelled, progress);
    }

    static void convert(
            File sourceMp4,
            File destinationGif,
            QualityPreset preset,
            @Nullable StringBuilder report,
            BooleanSupplier cancelled,
            @Nullable ProgressCallback progress
    ) throws IOException {
        checkCancelled(cancelled);
        QualityPreset activePreset = preset != null ? preset : QualityPreset.BALANCED;
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(sourceMp4.getAbsolutePath());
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

            int[] targetSize = scaledDimensions(rawWidth, rawHeight, activePreset.maxDimensionPx);
            int targetFrameCount = computeFrameCount(durationMs, activePreset);

            if (report != null) {
                report.append("gif-convert: preset=").append(activePreset.key)
                        .append(" source=").append(rawWidth).append('x').append(rawHeight)
                        .append(" durationMs=").append(durationMs)
                        .append(" sourceFrames=").append(totalSourceFrames)
                        .append(" target=").append(targetSize[0]).append('x').append(targetSize[1])
                        .append(" targetFrames=").append(targetFrameCount).append('\n');
            }

            AnimatedGifEncoder encoder = new AnimatedGifEncoder();
            encoder.setRepeat(0);
            encoder.setQuality(activePreset.quantSampleFactor);

            int encodedFrames;
            try (OutputStream output = new BufferedOutputStream(
                    new FileOutputStream(destinationGif), 64 * 1024)) {
                encoder.start(output);
                FrameEmitter emitter = new FrameEmitter(
                        encoder,
                        targetSize[0],
                        targetSize[1],
                        activePreset.maxDimensionPx,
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
                            activePreset.maxDimensionPx,
                            emitter,
                            cancelled
                    );
                }

                encodedFrames = emitter.flushFinal();
                if (encodedFrames == 0) {
                    throw new IOException("No decodable frames found in GIF MP4");
                }
                encoder.finish();
            }

            if (report != null) {
                report.append("gif-convert: encoded ").append(encodedFrames)
                        .append(" frames, bytes=").append(destinationGif.length()).append('\n');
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
            BooleanSupplier cancelled
    ) throws IOException {
        int[] selected = selectSourceFrameIndices(totalSourceFrames, targetFrameCount);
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
                // Some vendor codecs fail getFramesAtIndex on unusual streams; fall back if nothing emitted yet.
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
                // Advance past any selected indices that were beyond batch.size() in this window.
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
            BooleanSupplier cancelled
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

    /**
     * Holds one pending frame so each emitted frame's GIF delay is computed from the exact elapsed
     * timestamp to the next successfully decoded frame (preventing dropped-frame speedup and
     * eliminating centisecond rounding drift), while strictly enforcing canvas bounds.
     */
    private static final class FrameEmitter {
        private final AnimatedGifEncoder encoder;
        private final int maxDimensionPx;
        private final long durationMs;
        private final int targetFrameCount;
        @Nullable
        private final ProgressCallback progress;
        private final DelayAccumulator delayAccumulator = new DelayAccumulator();

        private int canvasWidth;
        private int canvasHeight;
        private int[] pendingPixels;
        private double pendingTimeMs;
        private boolean hasPending;
        private int encodedFrames;

        FrameEmitter(
                AnimatedGifEncoder encoder,
                int dstWidth,
                int dstHeight,
                int maxDimensionPx,
                long durationMs,
                int targetFrameCount,
                @Nullable ProgressCallback progress
        ) {
            this.encoder = encoder;
            this.canvasWidth = dstWidth;
            this.canvasHeight = dstHeight;
            this.maxDimensionPx = maxDimensionPx;
            this.durationMs = durationMs;
            this.targetFrameCount = Math.max(1, targetFrameCount);
            this.progress = progress;
        }

        void accept(Bitmap frame, double timeMs) throws IOException {
            if (canvasWidth <= 0 || canvasHeight <= 0) {
                int[] resolved = scaledDimensions(frame.getWidth(), frame.getHeight(), maxDimensionPx);
                canvasWidth = resolved[0] > 0 ? resolved[0] : Math.max(MIN_DIMENSION_PX, frame.getWidth());
                canvasHeight = resolved[1] > 0 ? resolved[1] : Math.max(MIN_DIMENSION_PX, frame.getHeight());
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
                int count = canvasWidth * canvasHeight;
                if (pendingPixels == null || pendingPixels.length < count) {
                    pendingPixels = new int[count];
                }
                normalized.getPixels(pendingPixels, 0, canvasWidth, 0, 0, canvasWidth, canvasHeight);
                pendingTimeMs = timeMs;
                hasPending = true;
            } finally {
                if (scaledLocally && normalized != null && !normalized.isRecycled()) {
                    normalized.recycle();
                }
            }
        }

        int flushFinal() throws IOException {
            if (hasPending) {
                double minStepMs = (double) durationMs / targetFrameCount;
                double remainingMs = Math.max(minStepMs, durationMs - pendingTimeMs);
                emitPending(remainingMs);
                hasPending = false;
            }
            return encodedFrames;
        }

        private void emitPending(double deltaMs) throws IOException {
            encoder.setDelayCs(delayAccumulator.nextDelayCs(deltaMs));
            encoder.addFramePixels(pendingPixels, canvasWidth, canvasHeight);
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

    private static QualityPreset configuredPresetSafe() {
        try {
            return QualityPreset.fromSetting(DownloadSettings.gifQuality());
        } catch (RuntimeException ignored) {
            return QualityPreset.BALANCED;
        }
    }

    /** Picks evenly spaced source frame indices in [0, totalSourceFrames) without duplicates. */
    static int[] selectSourceFrameIndices(int totalSourceFrames, int targetFrameCount) {
        if (totalSourceFrames <= 0 || targetFrameCount <= 0) return new int[0];
        int count = Math.min(totalSourceFrames, targetFrameCount);
        int[] indices = new int[count];
        if (count == totalSourceFrames) {
            for (int i = 0; i < count; i++) indices[i] = i;
            return indices;
        }
        for (int i = 0; i < count; i++) {
            int idx = (int) Math.floor((i * (double) totalSourceFrames) / count);
            if (i > 0 && idx <= indices[i - 1]) {
                idx = indices[i - 1] + 1;
            }
            if (idx >= totalSourceFrames) {
                idx = totalSourceFrames - 1;
            }
            indices[i] = idx;
        }
        return indices;
    }

    static int[] scaledDimensions(int width, int height, int maxDimension) {
        if (width <= 0 || height <= 0) return new int[]{0, 0};
        if (width <= maxDimension && height <= maxDimension) {
            return new int[]{Math.max(MIN_DIMENSION_PX, width), Math.max(MIN_DIMENSION_PX, height)};
        }
        double scale = (double) maxDimension / Math.max(width, height);
        int scaledW = Math.max(MIN_DIMENSION_PX, (int) Math.round(width * scale));
        int scaledH = Math.max(MIN_DIMENSION_PX, (int) Math.round(height * scale));
        return new int[]{scaledW, scaledH};
    }

    static int computeFrameCount(long durationMs) {
        return computeFrameCount(durationMs, QualityPreset.BALANCED);
    }

    static int computeFrameCount(long durationMs, QualityPreset preset) {
        if (durationMs <= 0L) return 1;
        QualityPreset active = preset != null ? preset : QualityPreset.BALANCED;
        int desired = (int) Math.round((durationMs / 1000.0) * active.targetFps);
        return Math.max(1, Math.min(active.maxFrames, desired));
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

    private static void checkCancelled(BooleanSupplier cancelled) {
        if (cancelled.getAsBoolean()) throw new CancellationException("GIF conversion cancelled");
    }
}
