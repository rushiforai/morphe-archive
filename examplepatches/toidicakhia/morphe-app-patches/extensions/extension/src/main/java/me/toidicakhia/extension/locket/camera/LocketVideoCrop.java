package me.toidicakhia.extension.locket.camera;

import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.SystemClock;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;

import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Bypasses Media3's crop encoder when the crop is already the identity, and
 * sizes the encoder output so recorded and gallery videos stay below Locket's
 * practical Firebase Storage upload ceiling (about 10 MB).
 *
 * <p>{@code VideoTransformer.cropVideo(uri, width, height, promise)} applies a
 * square Presentation effect and lets Transformer decode and re-encode the
 * file. When the recorded video already has exactly the requested displayed
 * size, that effect is a no-op, so copying the file preserves the same output
 * without the decode/encode pass.
 *
 * <p>When a real crop/transcode is needed, the source duration and audio
 * bitrate are probed before the stock transformer starts. A conservative
 * 9.2 MB total budget is converted into a video bitrate, and the target
 * resolution is lowered when the budget cannot sustain the requested size.
 * {@link LocketVideoEncoder} reads that pending bitrate when Media3 builds the
 * encoder. The 10 MB passthrough check mirrors the Firebase Storage limit
 * verified on this APK.
 */
@SuppressWarnings("unused")
public final class LocketVideoCrop {

    private static final String TAG = "LocketVideoCrop";
    private static final int BUFFER_SIZE = 64 * 1024;
    private static final long PASSTHROUGH_MAX_BYTES = 10_000_000L;
    private static final long ADAPTIVE_TOTAL_BUDGET_BYTES = 9_200_000L;
    private static final long CONTAINER_OVERHEAD_BYTES = 80_000L;
    private static final long AUDIO_OVERHEAD_NUMERATOR = 105L;
    private static final long AUDIO_OVERHEAD_DENOMINATOR = 100L;
    private static final long DEFAULT_AUDIO_BITRATE_BPS = 256_000L;
    private static final long MIN_AUDIO_BITRATE_BPS = 64_000L;
    private static final long MAX_AUDIO_BITRATE_BPS = 512_000L;
    private static final int MIN_VIDEO_BITRATE_BPS = 300_000;
    private static final int MAX_VIDEO_BITRATE_BPS = 8_000_000;
    private static final int RES_TIER_720_MAX_BPS = 1_600_000;
    private static final int RES_TIER_576_MAX_BPS = 850_000;
    private static final int RES_TIER_480_MAX_BPS = 520_000;
    private static final int RES_TIER_368_MAX_BPS = 360_000;
    private static final int MACROBLOCK_ALIGNMENT = 16;
    private static final int MIN_DIMENSION_PX = 256;
    private static final long MAX_SAFE_DURATION_MS = 86_400_000L;
    private static final long PENDING_PLAN_TTL_MS = 5_000L;

    private static volatile BitratePlan pendingPlan;

    private LocketVideoCrop() {
    }

    private static final class BitratePlan {
        final int bitrateBps;
        final int maxEdge;
        final int originalWidth;
        final int originalHeight;
        final int scaledWidth;
        final int scaledHeight;
        final long stagedAtMs;

        BitratePlan(
                int bitrateBps,
                int maxEdge,
                int originalWidth,
                int originalHeight,
                int scaledWidth,
                int scaledHeight,
                long stagedAtMs
        ) {
            this.bitrateBps = bitrateBps;
            this.maxEdge = maxEdge;
            this.originalWidth = originalWidth;
            this.originalHeight = originalHeight;
            this.scaledWidth = scaledWidth;
            this.scaledHeight = scaledHeight;
            this.stagedAtMs = stagedAtMs;
        }
    }

    /**
     * Probes the source video and stages an adaptive bitrate/resolution plan
     * for the upcoming Media3 transcode. Runs before the stock crop method
     * converts its double dimensions to ints.
     */
    public static void stagePlan(String uriString, double requestedWidth, double requestedHeight) {
        try {
            stagePlanInternal(uriString, requestedWidth, requestedHeight);
        } catch (Throwable error) {
            pendingPlan = null;
            LocketLogger.w(TAG, "Could not stage the video crop plan", error);
        }
    }

    private static void stagePlanInternal(
            String uriString,
            double requestedWidth,
            double requestedHeight
    ) {
        pendingPlan = null;
        File source = sourceFile(uriString);
        if (source == null || !source.isFile() || !source.canRead()) {
            return;
        }

        int width = (int) Math.round(requestedWidth);
        int height = (int) Math.round(requestedHeight);
        if (width <= 0 || height <= 0) {
            return;
        }

        long durationMs = probeDurationMs(source);
        if (durationMs <= 0L) {
            return;
        }

        long audioBitrateBps = probeAudioBitrateBps(source);
        int bitrateBps = computeAdaptiveBitrateBps(durationMs, audioBitrateBps);
        int maxEdge = resolveMaxEdgeForBitrate(bitrateBps);
        int scaledWidth = width;
        int scaledHeight = height;
        if (maxEdge > 0 && Math.max(width, height) > maxEdge) {
            scaledWidth = alignDown(scale(width, height, maxEdge), width);
            scaledHeight = alignDown(scale(height, width, maxEdge), height);
        }

        pendingPlan = new BitratePlan(
                bitrateBps,
                maxEdge,
                width,
                height,
                scaledWidth,
                scaledHeight,
                SystemClock.elapsedRealtime()
        );
        LocketLogger.i(TAG, "Video plan: " + width + "x" + height + " -> "
                + scaledWidth + "x" + scaledHeight + " at " + (bitrateBps / 1000)
                + " kbps for " + durationMs + " ms");
    }

    /** Returns the staged video bitrate once, or 0 when no fresh plan exists. */
    public static int consumePendingBitrateBps() {
        BitratePlan plan = freshPlan();
        pendingPlan = null;
        return plan == null ? 0 : plan.bitrateBps;
    }

    /**
     * Returns the dimensions staged for this exact crop call. The plan is
     * created from the original doubles at method entry, so this and
     * {@link #scaleHeight(double, double)} can run in either order without
     * recomputing one edge from the already-scaled other edge.
     */
    public static double scaleWidth(double width, double height) {
        BitratePlan plan = freshPlan();
        return plan == null ? width : plan.scaledWidth;
    }

    /** Returns the staged height; see {@link #scaleWidth(double, double)}. */
    public static double scaleHeight(double width, double height) {
        BitratePlan plan = freshPlan();
        return plan == null ? height : plan.scaledHeight;
    }

    /**
     * Copies {@code uriString} to {@code output} and resolves {@code promise}
     * when the video already matches the target size and stays under the
     * upload limit. Returns false when the stock Transformer path must run,
     * including every failure while reading metadata or copying the file.
     */
    public static boolean copyIfIdentity(
            String uriString,
            File output,
            int targetWidth,
            int targetHeight,
            Object promise
    ) {
        if (uriString == null || output == null || promise == null ||
                targetWidth <= 0 || targetHeight <= 0) {
            return false;
        }

        File source = sourceFile(uriString);
        if (source == null || !source.isFile() || !source.canRead()) {
            return false;
        }
        if (source.length() > PASSTHROUGH_MAX_BYTES) {
            return false;
        }

        MediaMetadataRetriever metadata = new MediaMetadataRetriever();
        int width;
        int height;
        long durationMs;
        try {
            metadata.setDataSource(source.getAbsolutePath());
            width = parseDimension(metadata.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
            height = parseDimension(metadata.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
            int rotation = parseDimension(metadata.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION));
            if (rotation == 90 || rotation == 270) {
                int swapped = width;
                width = height;
                height = swapped;
            }
            durationMs = parseDuration(metadata.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_DURATION));
        } catch (Throwable ignored) {
            return false;
        } finally {
            releaseQuietly(metadata);
        }

        BitratePlan plan = freshPlan();
        boolean matchesScaledTarget = width == targetWidth && height == targetHeight;
        boolean matchesOriginalTarget = plan != null
                && width == plan.originalWidth
                && height == plan.originalHeight;
        if (!matchesScaledTarget && !matchesOriginalTarget) {
            return false;
        }

        try {
            copy(source, output);
        } catch (Throwable ignored) {
            deleteQuietly(output);
            return false;
        }

        try {
            Object result = createResult(output.getAbsolutePath(), durationMs);
            Method resolve = promise.getClass().getMethod("resolve", Object.class);
            resolve.invoke(promise, result);
        } catch (Throwable ignored) {
            deleteQuietly(output);
            return false;
        }
        pendingPlan = null;
        LocketLogger.i(TAG, "Copied a video that already matches the crop target");
        return true;
    }

    private static BitratePlan freshPlan() {
        BitratePlan plan = pendingPlan;
        if (plan == null) {
            return null;
        }
        if (SystemClock.elapsedRealtime() - plan.stagedAtMs > PENDING_PLAN_TTL_MS) {
            pendingPlan = null;
            return null;
        }
        return plan;
    }

    private static long probeDurationMs(File source) {
        MediaMetadataRetriever metadata = new MediaMetadataRetriever();
        try {
            metadata.setDataSource(source.getAbsolutePath());
            long durationMs = parseDuration(metadata.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_DURATION));
            if (durationMs > 0L) {
                return durationMs;
            }
        } catch (Throwable ignored) {
            // Fall through to MediaExtractor.
        } finally {
            releaseQuietly(metadata);
        }

        MediaExtractor extractor = null;
        try {
            extractor = new MediaExtractor();
            extractor.setDataSource(source.getAbsolutePath());
            long durationUs = 0L;
            for (int i = 0; i < extractor.getTrackCount(); i++) {
                MediaFormat format = extractor.getTrackFormat(i);
                if (format == null || !format.containsKey(MediaFormat.KEY_DURATION)) {
                    continue;
                }
                durationUs = Math.max(durationUs, format.getLong(MediaFormat.KEY_DURATION));
            }
            return durationUs / 1_000L;
        } catch (Throwable ignored) {
            return 0L;
        } finally {
            releaseQuietly(extractor);
        }
    }

    private static long probeAudioBitrateBps(File source) {
        boolean hasAudio = false;
        long detectedAudioBps = 0L;
        MediaExtractor extractor = null;
        try {
            extractor = new MediaExtractor();
            extractor.setDataSource(source.getAbsolutePath());
            int trackCount = extractor.getTrackCount();
            for (int i = 0; i < trackCount; i++) {
                MediaFormat format = extractor.getTrackFormat(i);
                if (format == null || !format.containsKey(MediaFormat.KEY_MIME)) {
                    continue;
                }
                String mime = format.getString(MediaFormat.KEY_MIME);
                if (mime == null || !mime.startsWith("audio/")) {
                    continue;
                }
                hasAudio = true;
                if (format.containsKey(MediaFormat.KEY_BIT_RATE)) {
                    detectedAudioBps = Math.max(
                            detectedAudioBps,
                            format.getInteger(MediaFormat.KEY_BIT_RATE)
                    );
                }
            }
        } catch (Throwable ignored) {
            // Fall back to a conservative audio allowance.
        } finally {
            releaseQuietly(extractor);
        }
        if (!hasAudio) {
            return 0L;
        }
        if (detectedAudioBps <= 0L) {
            return DEFAULT_AUDIO_BITRATE_BPS;
        }
        return Math.max(MIN_AUDIO_BITRATE_BPS, Math.min(detectedAudioBps, MAX_AUDIO_BITRATE_BPS));
    }

    private static int computeAdaptiveBitrateBps(long durationMs, long audioBitrateBps) {
        long safeMs = Math.max(durationMs, 1_000L);
        if (safeMs > MAX_SAFE_DURATION_MS) {
            return MIN_VIDEO_BITRATE_BPS;
        }
        long safeAudioBps = Math.max(0L, Math.min(audioBitrateBps, MAX_AUDIO_BITRATE_BPS));
        long estimatedAudioBytes = ((safeAudioBps * safeMs) / 8_000L)
                * AUDIO_OVERHEAD_NUMERATOR
                / AUDIO_OVERHEAD_DENOMINATOR;
        long videoBudgetBytes = ADAPTIVE_TOTAL_BUDGET_BYTES
                - CONTAINER_OVERHEAD_BYTES
                - estimatedAudioBytes;
        if (videoBudgetBytes <= 0L) {
            return MIN_VIDEO_BITRATE_BPS;
        }
        long rawBps = (videoBudgetBytes * 8_000L) / safeMs;
        if (rawBps < MIN_VIDEO_BITRATE_BPS) {
            return MIN_VIDEO_BITRATE_BPS;
        }
        if (rawBps > MAX_VIDEO_BITRATE_BPS) {
            return MAX_VIDEO_BITRATE_BPS;
        }
        return (int) rawBps;
    }

    private static int resolveMaxEdgeForBitrate(int bitrateBps) {
        if (bitrateBps <= 0 || bitrateBps > RES_TIER_720_MAX_BPS) {
            return 0;
        }
        if (bitrateBps > RES_TIER_576_MAX_BPS) {
            return 720;
        }
        if (bitrateBps > RES_TIER_480_MAX_BPS) {
            return 576;
        }
        if (bitrateBps > RES_TIER_368_MAX_BPS) {
            return 480;
        }
        return 368;
    }

    private static int scale(int dimension, int otherDimension, int maxEdge) {
        int longEdge = Math.max(dimension, otherDimension);
        if (longEdge <= maxEdge) {
            return dimension;
        }
        return (int) Math.floor((double) dimension * maxEdge / longEdge);
    }

    private static int alignDown(int value, int originalDimension) {
        if (originalDimension <= MIN_DIMENSION_PX) {
            return originalDimension;
        }
        int aligned = (value / MACROBLOCK_ALIGNMENT) * MACROBLOCK_ALIGNMENT;
        if (aligned < MIN_DIMENSION_PX) {
            aligned = MIN_DIMENSION_PX;
        }
        if (aligned > originalDimension) {
            aligned = (originalDimension / MACROBLOCK_ALIGNMENT) * MACROBLOCK_ALIGNMENT;
        }
        return aligned <= 0 ? originalDimension : aligned;
    }

    private static File sourceFile(String uriString) {
        try {
            Uri uri = Uri.parse(uriString);
            String scheme = uri.getScheme();
            if (scheme == null || scheme.isEmpty() || "file".equalsIgnoreCase(scheme)) {
                String path = uri.getPath();
                return path == null || path.isEmpty() ? null : new File(path);
            }
        } catch (Throwable ignored) {
            // Not a local file URI.
        }
        return null;
    }

    private static int parseDimension(String value) {
        try {
            return value == null ? 0 : Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static long parseDuration(String value) {
        try {
            return value == null ? 0L : Long.parseLong(value);
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    private static void copy(File source, File output) throws Exception {
        try (InputStream input = new FileInputStream(source);
             OutputStream destination = new FileOutputStream(output)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int length;
            while ((length = input.read(buffer)) != -1) {
                destination.write(buffer, 0, length);
            }
            destination.flush();
        }
    }

    /**
     * Builds a React Native WritableNativeMap through reflection so this
     * extension does not need a compile-time dependency on React Native.
     */
    private static Object createResult(String path, long durationMs) throws Exception {
        Class<?> arguments = Class.forName("com.facebook.react.bridge.Arguments");
        Object map = arguments.getMethod("createMap").invoke(null);
        map.getClass().getMethod("putString", String.class, String.class)
                .invoke(map, "path", path);
        map.getClass().getMethod("putDouble", String.class, double.class)
                .invoke(map, "durationMs", (double) durationMs);
        return map;
    }

    private static void releaseQuietly(MediaMetadataRetriever metadata) {
        try {
            metadata.release();
        } catch (Throwable ignored) {
            // Nothing to release.
        }
    }

    private static void releaseQuietly(MediaExtractor extractor) {
        try {
            if (extractor != null) {
                extractor.release();
            }
        } catch (Throwable ignored) {
            // Nothing to release.
        }
    }

    private static void deleteQuietly(File file) {
        try {
            file.delete();
        } catch (Throwable ignored) {
            // Best effort.
        }
    }
}
