// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketVideoHelper.java
// Java / Android API 26+ / Lossless square video passthrough & adaptive Media3 bitrate controller

package io.github.ryuuseiakira.locket.extension;

import android.media.MediaMetadataRetriever;
import android.net.Uri;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;

/**
 * Runtime helper invoked by DEX hooks in {@code VideoTransformer.cropVideo} and Media3's
 * {@code DefaultEncoderFactory.<init>}.
 *
 * <ol>
 *   <li><b>Lossless square video passthrough</b> ({@link LocketPatchFeature#VIDEO_PASSTHROUGH}):
 *       when a video already matches the target square dimensions (accounting for 90/270-degree
 *       display rotation) and stays under Locket's upload ceiling ({@code <= 5.8 MB}), stream-copies
 *       the file directly to {@code outputFile} and resolves the React Native {@code Promise}
 *       without re-encoding.</li>
 *   <li><b>Adaptive video bitrate</b> ({@link LocketPatchFeature#HIGH_QUALITY_MEDIA}):
 *       short clips ({@code <= 15s} and {@code <= 5.8 MB}) clear any pending bitrate override so
 *       Media3 preserves full uncapped 1080p quality; longer or oversized clips stage a target
 *       bitrate clamped to {@code 500 kbps..8 Mbps} targeting a {@code 5.5 MB} upload budget
 *       (silent video).</li>
 * </ol>
 */
@SuppressWarnings("unused")
public final class LocketVideoHelper {

    private static final long PASSTHROUGH_MAX_BYTES = 5_800_000L;
    private static final long ADAPTIVE_BUDGET_BYTES = 5_500_000L;
    private static final long SHORT_CLIP_MAX_MS = 15_000L;
    private static final long MIN_BITRATE_BPS = 500_000L;
    private static final long MAX_BITRATE_BPS = 8_000_000L;
    private static final int COPY_BUFFER_BYTES = 64 * 1024;

    private static final ThreadLocal<Integer> PENDING_BITRATE_BPS = new ThreadLocal<>();

    private static volatile Method createMapMethod;
    private static volatile Method putStringMethod;
    private static volatile Method putDoubleMethod;
    private static volatile Method resolveMethod;

    private LocketVideoHelper() {
    }

    /**
     * Inspects the source video, performs a lossless stream-copy passthrough when eligible and
     * enabled, or stages an adaptive target bitrate for the upcoming Media3 {@code Transformer}
     * build on the current thread.
     *
     * @return {@code true} if the video was copied and {@code promise} was already resolved (caller
     *         must return early); {@code false} to proceed with stock Media3 transcoding.
     */
    public static boolean tryPassthroughOrPrepareTranscode(
            String uriString,
            File outputFile,
            int targetW,
            int targetH,
            Object promise
    ) {
        clearTargetVideoBitrate();

        boolean passthroughActive = LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_PASSTHROUGH)
                && LocketPatchesSettings.isActive(LocketPatchFeature.VIDEO_PASSTHROUGH);
        boolean adaptiveActive = LocketPatchesSettings.isApplied(LocketPatchFeature.HIGH_QUALITY_MEDIA)
                && LocketPatchesSettings.isActive(LocketPatchFeature.HIGH_QUALITY_MEDIA);
        if (!passthroughActive && !adaptiveActive) {
            return false;
        }

        File sourceFile = resolveReadableLocalFile(uriString);
        if (sourceFile == null) {
            return false;
        }

        long sourceBytes = sourceFile.length();
        int displayedW = 0;
        int displayedH = 0;
        long durationMs = 0L;

        MediaMetadataRetriever retriever = null;
        try {
            retriever = new MediaMetadataRetriever();
            retriever.setDataSource(sourceFile.getAbsolutePath());
            int rawW = parseIntSafe(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
            int rawH = parseIntSafe(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
            int rotation = parseIntSafe(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION));
            durationMs = parseLongSafe(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
            if (rotation == 90 || rotation == 270) {
                displayedW = rawH;
                displayedH = rawW;
            } else {
                displayedW = rawW;
                displayedH = rawH;
            }
            if (LocketPatchesLogger.isDetailed()) {
                LocketPatchesLogger.debug("Video", "Probed " + sourceFile.getName()
                        + ": raw=" + rawW + "x" + rawH + " rot=" + rotation
                        + " displayed=" + displayedW + "x" + displayedH
                        + " target=" + targetW + "x" + targetH
                        + " duration=" + durationMs + "ms size=" + (sourceBytes / 1024L) + "KB"
                        + " passthrough=" + passthroughActive + " adaptive=" + adaptiveActive);
            }
        } catch (RuntimeException ex) {
            LocketPatchesLogger.warn("Video", "Metadata probe failed for " + sourceFile.getName() + ": " + ex.getMessage());
            return false;
        } finally {
            releaseQuietly(retriever);
        }

        if (passthroughActive
                && outputFile != null
                && promise != null
                && targetW > 0
                && targetH > 0
                && displayedW == targetW
                && displayedH == targetH
                && sourceBytes > 0L
                && sourceBytes <= PASSTHROUGH_MAX_BYTES) {
            try {
                streamCopy(sourceFile, outputFile);
                if (resolveReactPromise(promise, outputFile.getPath(), Math.max(0L, durationMs))) {
                    LocketPatchesLogger.info("Video", "Lossless passthrough " + displayedW + "x" + displayedH
                            + " (" + (sourceBytes / 1024L) + " KB, " + durationMs + " ms)");
                    return true;
                }
                deleteQuietly(outputFile);
            } catch (Throwable ex) {
                deleteQuietly(outputFile);
                LocketPatchesLogger.warn("Video", "Passthrough failed, falling back to Media3: " + ex.getMessage());
            }
        } else if (passthroughActive && LocketPatchesLogger.isDetailed()) {
            String reason;
            if (displayedW != targetW || displayedH != targetH) {
                reason = "dimension mismatch (" + displayedW + "x" + displayedH + " != " + targetW + "x" + targetH + ")";
            } else if (sourceBytes > PASSTHROUGH_MAX_BYTES) {
                reason = "file exceeds 5.8 MB ceiling (" + (sourceBytes / 1024L) + " KB)";
            } else {
                reason = "missing output/promise or invalid bounds";
            }
            LocketPatchesLogger.debug("Video", "Skipped lossless passthrough (" + reason + "); using Media3");
        }

        if (adaptiveActive && (durationMs > SHORT_CLIP_MAX_MS || sourceBytes > PASSTHROUGH_MAX_BYTES)) {
            long effectiveDurationMs = durationMs > 0L ? durationMs : 30_000L;
            int targetBps = computeAdaptiveBitrateBps(effectiveDurationMs);
            PENDING_BITRATE_BPS.set(targetBps);
            LocketPatchesLogger.info("Video", "Staged adaptive bitrate " + (targetBps / 1000) + " kbps for "
                    + effectiveDurationMs + " ms clip (" + (sourceBytes / 1024L) + " KB source)");
        } else {
            PENDING_BITRATE_BPS.remove();
        }
        return false;
    }

    /** Computes target video bitrate clamped to 500 kbps..8 Mbps for a 5.5 MB upload budget. */
    static int computeAdaptiveBitrateBps(long durationMs) {
        long safeMs = Math.max(durationMs, 1000L);
        long rawBps = (ADAPTIVE_BUDGET_BYTES * 8L * 1000L) / safeMs;
        if (rawBps < MIN_BITRATE_BPS) {
            return (int) MIN_BITRATE_BPS;
        }
        if (rawBps > MAX_BITRATE_BPS) {
            return (int) MAX_BITRATE_BPS;
        }
        return (int) rawBps;
    }

    /** Atomically consumes and clears the pending adaptive bitrate on the current thread (`0` if none). */
    public static int consumeTargetVideoBitrateBps() {
        Integer pending = PENDING_BITRATE_BPS.get();
        PENDING_BITRATE_BPS.remove();
        int bps = (pending != null && pending > 0) ? pending : 0;
        if (bps > 0 && LocketPatchesLogger.isDetailed()) {
            LocketPatchesLogger.debug("Video", "Applied staged Media3 encoder target bitrate: " + (bps / 1000) + " kbps");
        }
        return bps;
    }

    /** Clears any staged adaptive bitrate on exit from {@code VideoTransformer.cropVideo}. */
    public static void clearTargetVideoBitrate() {
        PENDING_BITRATE_BPS.remove();
    }

    private static File resolveReadableLocalFile(String uriString) {
        if (uriString == null || uriString.length() == 0) {
            return null;
        }
        String path = uriString;
        if (uriString.startsWith("file://")) {
            try {
                Uri parsed = Uri.parse(uriString);
                path = parsed != null ? parsed.getPath() : null;
            } catch (RuntimeException ignored) {
                path = null;
            }
        } else if (uriString.contains("://")) {
            // Non-file URI (e.g. content://); let stock Media3 handle it.
            return null;
        }
        if (path == null || path.length() == 0) {
            return null;
        }
        File file = new File(path);
        return (file.isFile() && file.canRead()) ? file : null;
    }

    private static void streamCopy(File source, File dest) throws IOException {
        byte[] buffer = new byte[COPY_BUFFER_BYTES];
        try (FileInputStream in = new FileInputStream(source);
             FileOutputStream out = new FileOutputStream(dest, false)) {
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
        }
    }

    private static boolean resolveReactPromise(Object promise, String outputPath, long durationMs)
            throws ReflectiveOperationException {
        ClassLoader loader = promise.getClass().getClassLoader();
        Method createMap = createMapMethod;
        if (createMap == null) {
            Class<?> argumentsClass = Class.forName("com.facebook.react.bridge.Arguments", false, loader);
            createMap = argumentsClass.getMethod("createMap");
            createMapMethod = createMap;
        }
        Object map = createMap.invoke(null);
        if (map == null) {
            return false;
        }
        Method putString = putStringMethod;
        Method putDouble = putDoubleMethod;
        if (putString == null || putDouble == null) {
            Class<?> mapClass = Class.forName("com.facebook.react.bridge.WritableMap", false, loader);
            putString = mapClass.getMethod("putString", String.class, String.class);
            putDouble = mapClass.getMethod("putDouble", String.class, double.class);
            putStringMethod = putString;
            putDoubleMethod = putDouble;
        }
        putString.invoke(map, "path", outputPath);
        putDouble.invoke(map, "durationMs", (double) durationMs);

        Method resolve = resolveMethod;
        if (resolve == null) {
            Class<?> promiseClass = Class.forName("com.facebook.react.bridge.Promise", false, loader);
            resolve = promiseClass.getMethod("resolve", Object.class);
            resolveMethod = resolve;
        }
        resolve.invoke(promise, map);
        return true;
    }

    private static int parseIntSafe(String raw) {
        if (raw == null || raw.length() == 0) {
            return 0;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static long parseLongSafe(String raw) {
        if (raw == null || raw.length() == 0) {
            return 0L;
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    private static void releaseQuietly(MediaMetadataRetriever retriever) {
        if (retriever == null) {
            return;
        }
        try {
            retriever.release();
        } catch (Throwable ignored) {
            // Best-effort cleanup on older OEM MediaMetadataRetriever implementations.
        }
    }

    private static void deleteQuietly(File file) {
        if (file == null) {
            return;
        }
        try {
            if (file.exists()) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
        } catch (RuntimeException ignored) {
            // Best-effort cleanup of partial copy.
        }
    }
}
