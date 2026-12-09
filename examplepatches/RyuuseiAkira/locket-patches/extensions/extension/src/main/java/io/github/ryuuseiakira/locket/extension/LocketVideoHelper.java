// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketVideoHelper.java
// Java / Android API 26+ / Lossless video passthrough, audio-aware adaptive bitrate & No-Crop video layout

package io.github.ryuuseiakira.locket.extension;

import android.content.Context;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime helper invoked by DEX hooks in {@code VideoTransformer.cropVideo}, Media3's
 * {@code DefaultEncoderFactory.<init>}, and {@code VideoTransformer}'s completion listener.
 *
 * <ol>
 *   <li><b>Lossless square video passthrough</b> ({@link LocketPatchFeature#VIDEO_PASSTHROUGH}):
 *       when a video (silent or with audio) already matches the target square dimensions
 *       (accounting for 90/270-degree display rotation), does not require No-Crop letterboxing,
 *       and stays under Locket's safe upload ceiling ({@code <= 10.0 MB}), stream-copies the file
 *       directly to {@code outputFile} and resolves the React Native {@code Promise} without
 *       re-encoding.</li>
 *   <li><b>Audio-aware adaptive video bitrate</b> ({@link LocketPatchFeature#HIGH_QUALITY_MEDIA}
 *       or {@link LocketPatchFeature#VIDEO_UPLOAD}):
 *       probes audio track bitrate, video bitrate, and frame rate via API-16 {@link MediaExtractor}
 *       + {@link MediaMetadataRetriever}, reserves audio + MP4 container overhead out of a
 *       {@code 9.2 MB} total budget, and stages a clamped video bitrate ({@code 300 kbps..8 Mbps})
 *       only when Media3's uncapped rate or source file size would risk exceeding the {@code 10 MiB}
 *       upload ceiling — keeping short/small clips lean with zero bitrate bloat.</li>
 *   <li><b>No-Crop video fit</b> ({@link LocketPatchFeature#NO_CROP_GALLERY_FIT} +
 *       {@link LocketPatchOption#VIDEO_NO_CROP_FIT}):
 *       switches {@code Presentation} to {@code LAYOUT_SCALE_TO_FIT (0)} so uploaded portrait and
 *       landscape videos stay uncropped inside a 1:1 square.</li>
 *   <li><b>Completion size telemetry</b> ({@link #onTranscodeCompleted(File)}):
 *       logs the actual Media3 output size and warns if it exceeds the {@code 10.0 MB} ceiling.</li>
 * </ol>
 *
 * <p>The {@code 10.0 MB} passthrough ceiling and {@code 9.2 MB} adaptive budget reflect the
 * empirical {@code 10 MiB} Firebase Storage video upload size-limit testing contributed by
 * {@code toidicakhia/morphe-app-patches}.
 */
@SuppressWarnings("unused")
public final class LocketVideoHelper {

    private static final long PASSTHROUGH_MAX_BYTES = 10_000_000L;
    static final long HARD_UPLOAD_CEILING_BYTES = 10_380_000L;
    private static final long ADAPTIVE_TOTAL_BUDGET_BYTES = 9_200_000L;
    static final long RETRY_TOTAL_BUDGET_BYTES = 8_600_000L;
    private static final long CONTAINER_OVERHEAD_BYTES = 80_000L;
    private static final long AUDIO_OVERHEAD_NUMERATOR = 105L;
    private static final long AUDIO_OVERHEAD_DENOMINATOR = 100L;
    private static final long DEFAULT_AUDIO_BITRATE_BPS = 256_000L;
    private static final long MIN_AUDIO_BITRATE_BPS = 64_000L;
    private static final long MAX_AUDIO_BITRATE_BPS = 512_000L;
    private static final long MIN_BITRATE_BPS = 300_000L;
    static final long MIN_RETRY_BITRATE_BPS = 200_000L;
    private static final long MAX_BITRATE_BPS = 8_000_000L;
    private static final int RES_TIER_720_MAX_BPS = 1_600_000;
    private static final int RES_TIER_576_MAX_BPS = 850_000;
    private static final int RES_TIER_480_MAX_BPS = 520_000;
    private static final int RES_TIER_368_MAX_BPS = 360_000;
    private static final int[] RESOLUTION_TIER_CAPS = new int[]{720, 576, 480, 368, 256};
    static final int RETRY_MIN_DIM_PX = 256;
    private static final int MACROBLOCK_ALIGNMENT = 16;
    private static final float DEFAULT_FPS = 30.0f;
    private static final float MIN_FPS = 15.0f;
    private static final float MAX_FPS = 120.0f;
    private static final long MAX_SAFE_DURATION_MS = 86_400_000L;
    private static final int COPY_BUFFER_BYTES = 64 * 1024;
    private static final String FILE_URI_PREFIX = "file://";
    static final long PENDING_BITRATE_TTL_MS = 5_000L;
    static final long ACTIVE_SESSION_TTL_MS = 5L * 60_000L;
    static final int ACTIVE_SESSION_MAX_ENTRIES = 16;
    static final long RETRY_OVERRIDE_TTL_MS = 30_000L;
    static final int RETRY_OVERRIDE_MAX_ENTRIES = 8;

    static final class Dimensions {
        final int width;
        final int height;

        Dimensions(int width, int height) {
            this.width = width;
            this.height = height;
        }
    }

    static final class RetryPlan {
        final int retryW;
        final int retryH;
        final int retryBps;
        final double overshootRatio;

        RetryPlan(int retryW, int retryH, int retryBps, double overshootRatio) {
            this.retryW = retryW;
            this.retryH = retryH;
            this.retryBps = retryBps;
            this.overshootRatio = overshootRatio;
        }
    }

    private static final class PendingTranscodePlan {
        final int bitrateBps;
        final int targetW;
        final int targetH;
        final long stagedAtElapsedMs;

        PendingTranscodePlan(int bitrateBps, int targetW, int targetH, long stagedAtElapsedMs) {
            this.bitrateBps = bitrateBps;
            this.targetW = targetW;
            this.targetH = targetH;
            this.stagedAtElapsedMs = stagedAtElapsedMs;
        }
    }

    static final class TranscodeSession {
        final String uri;
        final int usedW;
        final int usedH;
        final int stagedBitrateBps;
        final long effectiveDurationMs;
        final long effectiveAudioBps;
        final int attempt;
        final long createdAtElapsedMs;
        final WeakReference<Object> promiseRef;

        TranscodeSession(
                String uri,
                int usedW,
                int usedH,
                int stagedBitrateBps,
                long effectiveDurationMs,
                long effectiveAudioBps,
                int attempt,
                long createdAtElapsedMs,
                Object promise
        ) {
            this.uri = uri;
            this.usedW = usedW;
            this.usedH = usedH;
            this.stagedBitrateBps = stagedBitrateBps;
            this.effectiveDurationMs = effectiveDurationMs;
            this.effectiveAudioBps = effectiveAudioBps;
            this.attempt = attempt;
            this.createdAtElapsedMs = createdAtElapsedMs;
            this.promiseRef = promise != null ? new WeakReference<>(promise) : null;
        }
    }

    static final class RetryOverride {
        final int retryW;
        final int retryH;
        final int retryBps;
        final long effectiveDurationMs;
        final long effectiveAudioBps;
        final int attempt;
        final long createdAtElapsedMs;

        RetryOverride(
                int retryW,
                int retryH,
                int retryBps,
                long effectiveDurationMs,
                long effectiveAudioBps,
                int attempt,
                long createdAtElapsedMs
        ) {
            this.retryW = retryW;
            this.retryH = retryH;
            this.retryBps = retryBps;
            this.effectiveDurationMs = effectiveDurationMs;
            this.effectiveAudioBps = effectiveAudioBps;
            this.attempt = attempt;
            this.createdAtElapsedMs = createdAtElapsedMs;
        }
    }

    interface RetryPoster {
        boolean post(Runnable runnable);
    }

    private static final ThreadLocal<PendingTranscodePlan> PENDING_PLAN = new ThreadLocal<>();
    private static final ConcurrentHashMap<String, TranscodeSession> ACTIVE_SESSIONS =
            new ConcurrentHashMap<>();
    private static final IdentityHashMap<Object, RetryOverride> PENDING_RETRY_OVERRIDES =
            new IdentityHashMap<>();
    static volatile RetryPoster testRetryPoster;

    private static volatile Method createMapMethod;
    private static volatile Method putStringMethod;
    private static volatile Method putDoubleMethod;
    private static volatile Method resolveMethod;
    private static volatile Method rejectMethod;
    private static volatile Method cachedCropVideoMethod;

    private static volatile String speedProviderIfaceName;
    private static volatile String speedGetMethodName;
    private static volatile String speedNextChangeMethodName;

    private static final class TrackProbe {
        final boolean hasAudio;
        final long audioBitrateBps;
        final long videoBitrateBps;
        final float videoFps;

        TrackProbe(boolean hasAudio, long audioBitrateBps, long videoBitrateBps, float videoFps) {
            this.hasAudio = hasAudio;
            this.audioBitrateBps = audioBitrateBps;
            this.videoBitrateBps = videoBitrateBps;
            this.videoFps = videoFps;
        }
    }

    private LocketVideoHelper() {
    }

    /** Returns {@code true} when unified No-Crop Video Fit is enabled for uploaded videos. */
    static boolean isVideoNoCropActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.NO_CROP_GALLERY_FIT)
                && LocketPatchesSettings.isActive(LocketPatchFeature.NO_CROP_GALLERY_FIT)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.VIDEO_NO_CROP_FIT);
    }

    /** Called once from {@code MainApplication.onCreate} with `<iface>|<getSpeed>|<nextChange>`. */
    public static void registerMedia3SpeedProviderSpec(String spec) {
        if (spec == null || spec.isEmpty()) {
            return;
        }
        String[] parts = spec.split("\\|");
        if (parts.length == 3 && !parts[0].isEmpty() && !parts[1].isEmpty() && !parts[2].isEmpty()) {
            speedProviderIfaceName = parts[0];
            speedGetMethodName = parts[1];
            speedNextChangeMethodName = parts[2];
        }
    }

    static float resolveConfiguredExportSpeed() {
        if (LocketPatchesSettings.isPaused()
                || !LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_SPEED_AND_MUTE)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.VIDEO_SPEED_AND_MUTE)) {
            return 1.0f;
        }
        String raw = LocketPatchesSettings.getOptionString(LocketPatchOption.VIDEO_EXPORT_SPEED);
        if (raw == null || raw.trim().isEmpty()) {
            return 1.0f;
        }
        try {
            float val = Float.parseFloat(raw.trim());
            if (val >= 0.25f && val <= 4.0f) {
                return val;
            }
        } catch (NumberFormatException ignored) {
        }
        return 1.0f;
    }

    static boolean isMuteExportActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_SPEED_AND_MUTE)
                && LocketPatchesSettings.isActive(LocketPatchFeature.VIDEO_SPEED_AND_MUTE)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.VIDEO_MUTE_EXPORT);
    }

    static boolean isSpeedOrMuteActive() {
        return isMuteExportActive() || Math.abs(resolveConfiguredExportSpeed() - 1.0f) > 0.01f;
    }

    /** Hooked before `iput-boolean removeAudio` in Media3 `EditedMediaItem.<init>`. */
    public static boolean resolveRemoveAudio(boolean stockRemoveAudio) {
        if (isMuteExportActive()) {
            LocketPatchesLogger.info("Video", "Stripping audio track on Media3 video export");
            return true;
        }
        return stockRemoveAudio;
    }

    /** Hooked before `iput-object speedProvider` in Media3 `EditedMediaItem.<init>`. */
    public static Object resolveSpeedProvider(Object stockSpeedProvider) {
        final float speed = resolveConfiguredExportSpeed();
        if (Math.abs(speed - 1.0f) <= 0.01f) {
            return stockSpeedProvider;
        }
        String ifaceName = speedProviderIfaceName;
        final String getMethod = speedGetMethodName;
        final String nextMethod = speedNextChangeMethodName;
        if (ifaceName == null || getMethod == null || nextMethod == null) {
            return stockSpeedProvider;
        }
        try {
            ClassLoader loader = stockSpeedProvider != null
                    ? stockSpeedProvider.getClass().getClassLoader()
                    : LocketVideoHelper.class.getClassLoader();
            Class<?> iface = Class.forName(ifaceName, false, loader);
            Object proxy = Proxy.newProxyInstance(
                    loader,
                    new Class<?>[]{iface},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object p, Method m, Object[] args) {
                            String name = m.getName();
                            if (getMethod.equals(name)) {
                                return Float.valueOf(speed);
                            }
                            if (nextMethod.equals(name)) {
                                // C.TIME_UNSET = Long.MIN_VALUE + 1 (-9223372036854775807L)
                                return Long.valueOf(-9223372036854775807L);
                            }
                            if ("toString".equals(name)) {
                                return "LocketSpeedProvider(" + speed + "x)";
                            }
                            if ("hashCode".equals(name)) {
                                return Integer.valueOf(Float.floatToIntBits(speed));
                            }
                            if ("equals".equals(name)) {
                                return Boolean.valueOf(p == (args != null && args.length > 0 ? args[0] : null));
                            }
                            return null;
                        }
                    }
            );
            LocketPatchesLogger.info("Video", "Applied Media3 export speed: " + speed + "x");
            return proxy;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("Video", "Failed to build SpeedProvider proxy: " + t.getMessage());
            return stockSpeedProvider;
        }
    }

    /**
     * Hooked right before Media3 {@code Presentation.createForWidthAndHeight(w, h, layout)} in
     * {@code VideoTransformer.cropVideo}. Switches layout from {@code 1}
     * ({@code LAYOUT_SCALE_TO_FIT_WITH_CROP}) to {@code 0} ({@code LAYOUT_SCALE_TO_FIT}) when
     * No-Crop Video Fit is enabled.
     */
    public static int resolveVideoLayout(int stockLayout) {
        if (isVideoNoCropActive()) {
            LocketPatchesLogger.info("Video", "Applied No-Crop video layout (LAYOUT_SCALE_TO_FIT)");
            return 0;
        }
        return stockLayout;
    }

    private static void cleanupActiveTranscodeEffects() {
        clearTargetVideoBitrate();
    }

    /**
     * Inspects the source video, performs a lossless stream-copy passthrough when eligible and
     * enabled, or stages an audio-aware adaptive target bitrate for the upcoming Media3
     * {@code Transformer} build on the current thread.
     *
     * @return {@code true} if the video was copied and {@code promise} was already resolved (caller
     *         must return early); {@code false} to proceed with Media3 transcoding.
     */
    public static boolean tryPassthroughOrPrepareTranscode(
            String uriString,
            File outputFile,
            int targetW,
            int targetH,
            Object promise
    ) {
        clearTargetVideoBitrate();
        long nowElapsedMs = safeElapsedRealtimeMs();

        RetryOverride retry = consumePendingRetryOverride(promise, nowElapsedMs);
        if (retry != null) {
            stagePendingTranscodePlan(retry.retryBps, retry.retryW, retry.retryH, nowElapsedMs);
            if (outputFile != null) {
                recordActiveSession(
                        outputFile,
                        new TranscodeSession(
                                uriString,
                                retry.retryW,
                                retry.retryH,
                                retry.retryBps,
                                retry.effectiveDurationMs,
                                retry.effectiveAudioBps,
                                retry.attempt,
                                nowElapsedMs,
                                promise
                        ),
                        nowElapsedMs
                );
            }
            safeLogInfo("Staged Pass-" + (retry.attempt + 1)
                    + " overshoot retry: " + retry.retryW + "x" + retry.retryH
                    + " @ " + (retry.retryBps / 1000) + " kbps");
            return false;
        }

        boolean speedOrMuteActive = isSpeedOrMuteActive();
        boolean passthroughActive = !isVideoNoCropActive()
                && !speedOrMuteActive
                && LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_PASSTHROUGH)
                && LocketPatchesSettings.isActive(LocketPatchFeature.VIDEO_PASSTHROUGH);
        boolean adaptiveActive = (LocketPatchesSettings.isApplied(LocketPatchFeature.HIGH_QUALITY_MEDIA)
                && LocketPatchesSettings.isActive(LocketPatchFeature.HIGH_QUALITY_MEDIA))
                || (LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_UPLOAD)
                && LocketPatchesSettings.isActive(LocketPatchFeature.VIDEO_UPLOAD))
                || speedOrMuteActive;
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
        TrackProbe trackProbe;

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
            trackProbe = probeMediaTracks(sourceFile, retriever);
            if (LocketPatchesLogger.isDetailed()) {
                LocketPatchesLogger.debug("Video", "Probed " + sourceFile.getName()
                        + ": raw=" + rawW + "x" + rawH + " rot=" + rotation
                        + " displayed=" + displayedW + "x" + displayedH
                        + " target=" + targetW + "x" + targetH
                        + " duration=" + durationMs + "ms size=" + (sourceBytes / 1024L) + "KB"
                        + " audio=" + (trackProbe.hasAudio ? (trackProbe.audioBitrateBps / 1000L) + "kbps" : "none")
                        + " videoBps=" + (trackProbe.videoBitrateBps > 0L ? (trackProbe.videoBitrateBps / 1000L) + "kbps" : "auto")
                        + " fps=" + Math.round(trackProbe.videoFps)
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
                    clearTargetVideoBitrate();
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
                reason = "file exceeds 10.0 MB ceiling (" + (sourceBytes / 1024L) + " KB)";
            } else {
                reason = "missing output/promise or invalid bounds";
            }
            LocketPatchesLogger.debug("Video", "Skipped lossless passthrough (" + reason + "); using Media3");
        }

        if (adaptiveActive) {
            float exportSpeed = resolveConfiguredExportSpeed();
            boolean muteExport = isMuteExportActive();
            long effectiveDurationMs = computeEffectiveDurationMs(durationMs, exportSpeed);
            long effectiveAudioBps = computeEffectiveAudioBitrateBps(trackProbe.audioBitrateBps, muteExport);
            int requestedW = targetW > 0 ? targetW : Math.max(displayedW, 1);
            int requestedH = targetH > 0 ? targetH : Math.max(displayedH, 1);
            int budgetBps = computeAdaptiveBitrateBps(effectiveDurationMs, effectiveAudioBps);
            Dimensions resolvedDims = resolveAdaptiveDimensions(requestedW, requestedH, budgetBps);
            int resolvedW = resolvedDims.width;
            int resolvedH = resolvedDims.height;
            String audioDesc = muteExport
                    ? "muted"
                    : (trackProbe.hasAudio ? (effectiveAudioBps / 1000L) + " kbps" : "none");
            int targetBps = selectStagedVideoBitrateBps(
                    effectiveDurationMs,
                    sourceBytes,
                    effectiveAudioBps,
                    trackProbe.videoBitrateBps,
                    resolvedW,
                    resolvedH,
                    trackProbe.videoFps
            );
            boolean resized = resolvedW != requestedW || resolvedH != requestedH;
            long stageNow = safeElapsedRealtimeMs();
            if (targetBps > 0 || resized) {
                stagePendingTranscodePlan(targetBps, resolvedW, resolvedH, stageNow);
                LocketPatchesLogger.info("Video", "Staged adaptive transcode " + resolvedW + "x" + resolvedH
                        + (targetBps > 0 ? " @ " + (targetBps / 1000) + " kbps" : " (uncapped)")
                        + " for " + effectiveDurationMs + " ms clip ("
                        + (sourceBytes / 1024L) + " KB source, speed=" + exportSpeed + "x, audio="
                        + audioDesc + ", fps=" + Math.round(trackProbe.videoFps) + ")");
            } else {
                PENDING_PLAN.remove();
                if (LocketPatchesLogger.isDetailed()) {
                    LocketPatchesLogger.debug("Video", "Keeping uncapped Media3 bitrate for "
                            + effectiveDurationMs + " ms clip (" + (sourceBytes / 1024L) + " KB source, speed="
                            + exportSpeed + "x, audio=" + audioDesc + ", fps=" + Math.round(trackProbe.videoFps) + ")");
                }
            }
            if (outputFile != null) {
                recordActiveSession(
                        outputFile,
                        new TranscodeSession(
                                uriString,
                                resolvedW,
                                resolvedH,
                                targetBps,
                                effectiveDurationMs,
                                effectiveAudioBps,
                                0,
                                stageNow,
                                promise
                        ),
                        stageNow
                );
            }
        } else {
            PENDING_PLAN.remove();
        }
        return false;
    }

    /**
     * Probes audio/video track bitrates and frame rate via API-16 {@link MediaExtractor} with
     * {@link MediaMetadataRetriever#METADATA_KEY_HAS_AUDIO} fallback. Always releases the extractor.
     */
    private static TrackProbe probeMediaTracks(File sourceFile, MediaMetadataRetriever retriever) {
        boolean hasAudio = false;
        long detectedAudioBps = 0L;
        long detectedVideoBps = 0L;
        float detectedFps = 0.0f;

        MediaExtractor extractor = null;
        try {
            extractor = new MediaExtractor();
            extractor.setDataSource(sourceFile.getAbsolutePath());
            int trackCount = extractor.getTrackCount();
            for (int i = 0; i < trackCount; i++) {
                MediaFormat format = extractor.getTrackFormat(i);
                if (format == null || !format.containsKey(MediaFormat.KEY_MIME)) {
                    continue;
                }
                String mime = format.getString(MediaFormat.KEY_MIME);
                if (mime == null) {
                    continue;
                }
                if (mime.startsWith("audio/")) {
                    hasAudio = true;
                    long bps = readPositiveIntKey(format, MediaFormat.KEY_BIT_RATE);
                    if (bps > detectedAudioBps) {
                        detectedAudioBps = bps;
                    }
                } else if (mime.startsWith("video/")) {
                    if (detectedVideoBps <= 0L) {
                        detectedVideoBps = readPositiveIntKey(format, MediaFormat.KEY_BIT_RATE);
                    }
                    if (detectedFps <= 0.0f) {
                        detectedFps = readFrameRate(format);
                    }
                }
            }
        } catch (IOException | RuntimeException ex) {
            if (LocketPatchesLogger.isDetailed()) {
                LocketPatchesLogger.debug("Video", "MediaExtractor probe fallback for "
                        + sourceFile.getName() + ": " + ex.getMessage());
            }
        } finally {
            releaseQuietly(extractor);
        }

        if (!hasAudio && retriever != null) {
            try {
                String hasAudioMeta = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO);
                if (hasAudioMeta != null && "yes".equalsIgnoreCase(hasAudioMeta.trim())) {
                    hasAudio = true;
                }
            } catch (RuntimeException ignored) {
                // Best-effort fallback only.
            }
        }

        long audioBitrateBps;
        if (!hasAudio) {
            audioBitrateBps = 0L;
        } else if (detectedAudioBps > 0L) {
            audioBitrateBps = Math.max(MIN_AUDIO_BITRATE_BPS, Math.min(detectedAudioBps, MAX_AUDIO_BITRATE_BPS));
        } else {
            audioBitrateBps = DEFAULT_AUDIO_BITRATE_BPS;
        }

        float finalFps = detectedFps > 0.0f ? clampFps(detectedFps) : DEFAULT_FPS;
        return new TrackProbe(hasAudio, audioBitrateBps, detectedVideoBps, finalFps);
    }

    /** Computes effective output duration after applying export speed multiplier. */
    static long computeEffectiveDurationMs(long rawDurationMs, float exportSpeed) {
        long baseMs = rawDurationMs > 0L ? rawDurationMs : 30_000L;
        double speed = (Float.isNaN(exportSpeed) || Float.isInfinite(exportSpeed) || exportSpeed <= 0.0f)
                ? 1.0d
                : (double) exportSpeed;
        long scaled = Math.round(baseMs / speed);
        if (scaled < 1_000L) {
            return 1_000L;
        }
        if (scaled > MAX_SAFE_DURATION_MS) {
            return MAX_SAFE_DURATION_MS;
        }
        return scaled;
    }

    /** Returns {@code 0} when Mute Export strips audio, otherwise the non-negative probed audio bitrate. */
    static long computeEffectiveAudioBitrateBps(long probedAudioBitrateBps, boolean muteExportActive) {
        return muteExportActive ? 0L : Math.max(0L, probedAudioBitrateBps);
    }

    /** Maps a staged video bitrate to a macroblock-16 max long-edge cap ({@code 0} = keep requested). */
    static int resolveMaxEdgeForBitrate(int budgetBps) {
        if (budgetBps <= 0 || budgetBps > RES_TIER_720_MAX_BPS) {
            return 0;
        }
        if (budgetBps > RES_TIER_576_MAX_BPS) {
            return 720;
        }
        if (budgetBps > RES_TIER_480_MAX_BPS) {
            return 576;
        }
        if (budgetBps > RES_TIER_368_MAX_BPS) {
            return 480;
        }
        return 368;
    }

    /** Returns the next strictly lower macroblock-16 tier cap, bottoming out at {@link #RETRY_MIN_DIM_PX}. */
    static int nextLowerResolutionCap(int currentLongEdge) {
        for (int cap : RESOLUTION_TIER_CAPS) {
            if (cap < currentLongEdge) {
                return cap;
            }
        }
        return RETRY_MIN_DIM_PX;
    }

    /**
     * Scales {@code (requestedW, requestedH)} down proportionally so the long edge does not exceed
     * {@code maxEdge}, rounding down to multiples of 16 ({@code >= 256}) and never upscaling.
     */
    static Dimensions scaleDimensionsToMaxEdge(int requestedW, int requestedH, int maxEdge) {
        if (requestedW <= 0 || requestedH <= 0 || maxEdge <= 0) {
            return new Dimensions(requestedW, requestedH);
        }
        int longEdge = Math.max(requestedW, requestedH);
        if (longEdge <= maxEdge) {
            return new Dimensions(requestedW, requestedH);
        }
        if (requestedW == requestedH) {
            int aligned = alignDownMacroblock16(maxEdge, requestedW);
            return new Dimensions(aligned, aligned);
        }
        double scale = (double) maxEdge / (double) longEdge;
        int scaledW = alignDownMacroblock16((int) Math.floor(requestedW * scale), requestedW);
        int scaledH = alignDownMacroblock16((int) Math.floor(requestedH * scale), requestedH);
        return new Dimensions(scaledW, scaledH);
    }

    private static int alignDownMacroblock16(int rawScaled, int originalDim) {
        if (originalDim <= RETRY_MIN_DIM_PX) {
            return originalDim;
        }
        int aligned = (rawScaled / MACROBLOCK_ALIGNMENT) * MACROBLOCK_ALIGNMENT;
        if (aligned < RETRY_MIN_DIM_PX) {
            aligned = RETRY_MIN_DIM_PX;
        }
        if (aligned > originalDim) {
            aligned = (originalDim / MACROBLOCK_ALIGNMENT) * MACROBLOCK_ALIGNMENT;
            if (aligned <= 0) {
                aligned = originalDim;
            }
        }
        return aligned;
    }

    /** Resolves adaptive macroblock-16 target dimensions for {@code budgetBps} (never upscaling). */
    static Dimensions resolveAdaptiveDimensions(int requestedW, int requestedH, int budgetBps) {
        int maxEdge = resolveMaxEdgeForBitrate(budgetBps);
        if (maxEdge <= 0) {
            return new Dimensions(requestedW, requestedH);
        }
        return scaleDimensionsToMaxEdge(requestedW, requestedH, maxEdge);
    }

    /** Computes target video bitrate for silent clips (legacy 1-arg entry point). */
    static int computeAdaptiveBitrateBps(long durationMs) {
        return computeAdaptiveBitrateBps(durationMs, 0L);
    }

    /**
     * Computes target video bitrate clamped to {@code 300 kbps..8 Mbps} for a {@code 9.2 MB}
     * total upload budget after subtracting container overhead and estimated preserved audio size.
     */
    static int computeAdaptiveBitrateBps(long durationMs, long audioBitrateBps) {
        long safeMs = Math.max(durationMs, 1000L);
        if (safeMs > MAX_SAFE_DURATION_MS) {
            return (int) MIN_BITRATE_BPS;
        }
        long safeAudioBps = Math.max(0L, Math.min(audioBitrateBps, MAX_AUDIO_BITRATE_BPS));
        long estAudioBytes = ((safeAudioBps * safeMs) / 8_000L) * AUDIO_OVERHEAD_NUMERATOR / AUDIO_OVERHEAD_DENOMINATOR;
        long videoBudgetBytes = ADAPTIVE_TOTAL_BUDGET_BYTES - CONTAINER_OVERHEAD_BYTES - estAudioBytes;
        if (videoBudgetBytes <= 0L) {
            return (int) MIN_BITRATE_BPS;
        }
        long rawBps = (videoBudgetBytes * 8_000L) / safeMs;
        if (rawBps < MIN_BITRATE_BPS) {
            return (int) MIN_BITRATE_BPS;
        }
        if (rawBps > MAX_BITRATE_BPS) {
            return (int) MAX_BITRATE_BPS;
        }
        return (int) rawBps;
    }

    /**
     * Mirrors Media3 {@code DefaultEncoderFactory.z} uncapped rate selection while guarding against
     * compact HEVC/H.265 sources inflating when re-encoded to H.264: compares
     * {@code max(extractorVideoBps, targetW * targetH * fps * 0.14)} against {@code budgetBps}.
     * Returns {@code 0} (leave Media3 uncapped) when the clip already fits cleanly under the
     * upload budget, preventing bitrate bloat on short/small clips while capping oversized,
     * compact-HEVC, or audio-heavy clips.
     */
    static int selectStagedVideoBitrateBps(
            long durationMs,
            long sourceBytes,
            long audioBitrateBps,
            long extractorVideoBps,
            int targetW,
            int targetH,
            float fps
    ) {
        int budgetBps = computeAdaptiveBitrateBps(durationMs, audioBitrateBps);
        long suggestedBps = (long) (Math.max(targetW, 1) * (double) Math.max(targetH, 1) * clampFps(fps) * 0.14d);
        long expectedUncappedVideoBps = Math.max(extractorVideoBps, suggestedBps);
        if (sourceBytes > PASSTHROUGH_MAX_BYTES || expectedUncappedVideoBps > budgetBps) {
            return budgetBps;
        }
        return 0;
    }

    /**
     * Pure measured-overshoot retry planner for Pass-1 files exceeding {@link #HARD_UPLOAD_CEILING_BYTES}.
     * Measures actual VBR overshoot against {@code prevStagedBitrateBps}, targets
     * {@link #RETRY_TOTAL_BUDGET_BYTES} ({@code 8.6 MB}), and guarantees at least one macroblock-16
     * resolution tier drop so hardware codecs with resolution bitrate floors can hit {@code retryBps}.
     */
    static RetryPlan computeOvershootRetryPlan(
            long actualBytes,
            int usedW,
            int usedH,
            int prevStagedBitrateBps,
            long effectiveDurationMs,
            long effectiveAudioBps
    ) {
        long safeMs = Math.max(1_000L, Math.min(effectiveDurationMs > 0L ? effectiveDurationMs : 30_000L, MAX_SAFE_DURATION_MS));
        long safeAudioBps = Math.max(0L, Math.min(effectiveAudioBps, MAX_AUDIO_BITRATE_BPS));
        long estAudioBytes = ((safeAudioBps * safeMs) / 8_000L) * AUDIO_OVERHEAD_NUMERATOR / AUDIO_OVERHEAD_DENOMINATOR;
        long actualVideoBytes = Math.max(1L, actualBytes - CONTAINER_OVERHEAD_BYTES - estAudioBytes);
        long actualVideoBps = (actualVideoBytes * 8_000L) / safeMs;
        long retryVideoBudget = Math.max(1L, RETRY_TOTAL_BUDGET_BYTES - CONTAINER_OVERHEAD_BYTES - estAudioBytes);
        long idealRetryBps = (retryVideoBudget * 8_000L) / safeMs;
        double overshootRatio = 1.0d;
        if (prevStagedBitrateBps > 0 && actualVideoBps > prevStagedBitrateBps) {
            double ratio = (double) actualVideoBps / (double) prevStagedBitrateBps;
            overshootRatio = Math.max(1.0d, Math.min(2.5d, ratio));
        }
        long rawRetryBps = Math.round(idealRetryBps / overshootRatio);
        int retryBps = (int) Math.max(MIN_RETRY_BITRATE_BPS, Math.min(MAX_BITRATE_BPS, rawRetryBps));

        int safeW = usedW > 0 ? usedW : 720;
        int safeH = usedH > 0 ? usedH : 720;
        int oneTierDown = nextLowerResolutionCap(Math.max(safeW, safeH));
        int bitrateCap = resolveMaxEdgeForBitrate(retryBps);
        int targetMaxEdge = bitrateCap > 0 ? Math.min(oneTierDown, bitrateCap) : oneTierDown;
        targetMaxEdge = Math.max(RETRY_MIN_DIM_PX, targetMaxEdge);
        Dimensions retryDims = scaleDimensionsToMaxEdge(safeW, safeH, targetMaxEdge);
        return new RetryPlan(retryDims.width, retryDims.height, retryBps, overshootRatio);
    }

    /** Stages a target video bitrate with a monotonic timestamp (expires after 5 s). */
    static void stageTargetVideoBitrateBps(int targetBps, long stagedAtElapsedMs) {
        stagePendingTranscodePlan(targetBps, 0, 0, stagedAtElapsedMs);
    }

    /** Stages bitrate and macroblock-aligned target dimensions together on the current thread. */
    static void stagePendingTranscodePlan(int targetBps, int targetW, int targetH, long stagedAtElapsedMs) {
        if (targetBps > 0 || targetW > 0 || targetH > 0) {
            PENDING_PLAN.set(new PendingTranscodePlan(targetBps, targetW, targetH, stagedAtElapsedMs));
        } else {
            PENDING_PLAN.remove();
        }
    }

    /**
     * Hooked right before {@code Presentation.createForWidthAndHeight(w, h, layout)} in
     * {@code VideoTransformer.cropVideo}. Returns the staged adaptive width or {@code targetW}
     * unchanged if no fresh plan is staged on the current thread.
     */
    public static int resolveTranscodeWidth(int targetW) {
        return resolveTranscodeWidth(targetW, safeElapsedRealtimeMs());
    }

    static int resolveTranscodeWidth(int targetW, long nowElapsedMs) {
        PendingTranscodePlan pending = PENDING_PLAN.get();
        if (pending == null || pending.targetW <= 0) {
            return targetW;
        }
        long ageMs = nowElapsedMs - pending.stagedAtElapsedMs;
        if (ageMs < 0L || ageMs > PENDING_BITRATE_TTL_MS) {
            PENDING_PLAN.remove();
            return targetW;
        }
        return pending.targetW;
    }

    /**
     * Hooked right before {@code Presentation.createForWidthAndHeight(w, h, layout)} in
     * {@code VideoTransformer.cropVideo}. Returns the staged adaptive height or {@code targetH}
     * unchanged if no fresh plan is staged on the current thread.
     */
    public static int resolveTranscodeHeight(int targetH) {
        return resolveTranscodeHeight(targetH, safeElapsedRealtimeMs());
    }

    static int resolveTranscodeHeight(int targetH, long nowElapsedMs) {
        PendingTranscodePlan pending = PENDING_PLAN.get();
        if (pending == null || pending.targetH <= 0) {
            return targetH;
        }
        long ageMs = nowElapsedMs - pending.stagedAtElapsedMs;
        if (ageMs < 0L || ageMs > PENDING_BITRATE_TTL_MS) {
            PENDING_PLAN.remove();
            return targetH;
        }
        return pending.targetH;
    }

    /** Atomically consumes and clears the pending adaptive bitrate on the current thread ({@code 0} if none or expired). */
    public static int consumeTargetVideoBitrateBps() {
        return consumeTargetVideoBitrateBps(safeElapsedRealtimeMs());
    }

    /** Deterministic TTL-aware consumer shared by live transcodes and JVM unit tests. */
    static int consumeTargetVideoBitrateBps(long nowElapsedMs) {
        PendingTranscodePlan pending = PENDING_PLAN.get();
        PENDING_PLAN.remove();
        if (pending == null || pending.bitrateBps <= 0) {
            return 0;
        }
        long ageMs = nowElapsedMs - pending.stagedAtElapsedMs;
        if (ageMs < 0L || ageMs > PENDING_BITRATE_TTL_MS) {
            if (LocketPatchesLogger.isDetailed()) {
                LocketPatchesLogger.debug("Video", "Expired stale staged bitrate (" + ageMs + " ms old)");
            }
            return 0;
        }
        if (LocketPatchesLogger.isDetailed()) {
            LocketPatchesLogger.debug("Video", "Applied staged Media3 encoder target bitrate: " + (pending.bitrateBps / 1000) + " kbps");
        }
        return pending.bitrateBps;
    }

    private static long safeElapsedRealtimeMs() {
        try {
            return SystemClock.elapsedRealtime();
        } catch (Throwable ignored) {
            return System.currentTimeMillis();
        }
    }

    /** Clears any staged adaptive transcode plan on exit from {@code VideoTransformer.cropVideo}. */
    public static void clearTargetVideoBitrate() {
        PENDING_PLAN.remove();
    }

    static void recordActiveSession(File outputFile, TranscodeSession session, long nowElapsedMs) {
        if (outputFile == null || session == null) {
            return;
        }
        pruneActiveSessions(nowElapsedMs);
        String key = outputFile.getAbsolutePath();
        if (!ACTIVE_SESSIONS.containsKey(key)) {
            while (ACTIVE_SESSIONS.size() >= ACTIVE_SESSION_MAX_ENTRIES) {
                String oldestKey = null;
                long oldestTs = Long.MAX_VALUE;
                for (Map.Entry<String, TranscodeSession> entry : ACTIVE_SESSIONS.entrySet()) {
                    long ts = entry.getValue().createdAtElapsedMs;
                    if (ts < oldestTs) {
                        oldestTs = ts;
                        oldestKey = entry.getKey();
                    }
                }
                if (oldestKey == null) {
                    break;
                }
                ACTIVE_SESSIONS.remove(oldestKey);
            }
        }
        ACTIVE_SESSIONS.put(key, session);
    }

    static TranscodeSession consumeActiveSession(File outputFile, long nowElapsedMs) {
        pruneActiveSessions(nowElapsedMs);
        if (outputFile == null) {
            return null;
        }
        TranscodeSession session = ACTIVE_SESSIONS.remove(outputFile.getAbsolutePath());
        if (session == null) {
            return null;
        }
        long ageMs = nowElapsedMs - session.createdAtElapsedMs;
        if (ageMs < 0L || ageMs > ACTIVE_SESSION_TTL_MS) {
            return null;
        }
        return session;
    }

    static void pruneActiveSessions(long nowElapsedMs) {
        Iterator<Map.Entry<String, TranscodeSession>> it = ACTIVE_SESSIONS.entrySet().iterator();
        while (it.hasNext()) {
            TranscodeSession s = it.next().getValue();
            long ageMs = nowElapsedMs - s.createdAtElapsedMs;
            if (ageMs < 0L || ageMs > ACTIVE_SESSION_TTL_MS) {
                it.remove();
            }
        }
    }

    static int activeSessionCount() {
        return ACTIVE_SESSIONS.size();
    }

    static void stagePendingRetryOverride(Object promise, RetryOverride override, long nowElapsedMs) {
        if (promise == null || override == null) {
            return;
        }
        synchronized (PENDING_RETRY_OVERRIDES) {
            prunePendingRetryOverridesLocked(nowElapsedMs);
            if (!PENDING_RETRY_OVERRIDES.containsKey(promise)) {
                while (PENDING_RETRY_OVERRIDES.size() >= RETRY_OVERRIDE_MAX_ENTRIES) {
                    Object oldestKey = null;
                    long oldestTs = Long.MAX_VALUE;
                    for (Map.Entry<Object, RetryOverride> entry : PENDING_RETRY_OVERRIDES.entrySet()) {
                        long ts = entry.getValue().createdAtElapsedMs;
                        if (ts < oldestTs) {
                            oldestTs = ts;
                            oldestKey = entry.getKey();
                        }
                    }
                    if (oldestKey == null) {
                        break;
                    }
                    PENDING_RETRY_OVERRIDES.remove(oldestKey);
                }
            }
            PENDING_RETRY_OVERRIDES.put(promise, override);
        }
    }

    static RetryOverride consumePendingRetryOverride(Object promise, long nowElapsedMs) {
        synchronized (PENDING_RETRY_OVERRIDES) {
            prunePendingRetryOverridesLocked(nowElapsedMs);
            if (promise == null) {
                return null;
            }
            RetryOverride override = PENDING_RETRY_OVERRIDES.remove(promise);
            if (override == null) {
                return null;
            }
            long ageMs = nowElapsedMs - override.createdAtElapsedMs;
            if (ageMs < 0L || ageMs > RETRY_OVERRIDE_TTL_MS) {
                return null;
            }
            return override;
        }
    }

    static void removePendingRetryOverride(Object promise) {
        if (promise == null) {
            return;
        }
        synchronized (PENDING_RETRY_OVERRIDES) {
            PENDING_RETRY_OVERRIDES.remove(promise);
        }
    }

    private static void prunePendingRetryOverridesLocked(long nowElapsedMs) {
        Iterator<Map.Entry<Object, RetryOverride>> it = PENDING_RETRY_OVERRIDES.entrySet().iterator();
        while (it.hasNext()) {
            RetryOverride o = it.next().getValue();
            long ageMs = nowElapsedMs - o.createdAtElapsedMs;
            if (ageMs < 0L || ageMs > RETRY_OVERRIDE_TTL_MS) {
                it.remove();
            }
        }
    }

    static int pendingRetryOverrideCount() {
        synchronized (PENDING_RETRY_OVERRIDES) {
            return PENDING_RETRY_OVERRIDES.size();
        }
    }

    static void clearAllTestState() {
        PENDING_PLAN.remove();
        ACTIVE_SESSIONS.clear();
        synchronized (PENDING_RETRY_OVERRIDES) {
            PENDING_RETRY_OVERRIDES.clear();
        }
        testRetryPoster = null;
        cachedCropVideoMethod = null;
    }

    /** Invoked by {@code Media3HookHelper} when Media3 transcoding fails or is cancelled (legacy 0-arg overload). */
    public static void onTranscodeFailed() {
        onTranscodeFailed(null);
    }

    /**
     * Invoked by {@code Media3HookHelper} when Media3 transcoding fails or is cancelled.
     * Clears ThreadLocal plan, removes {@code outputFile} from active sessions, and cleans any
     * associated retry override and expired entries.
     */
    public static void onTranscodeFailed(File outputFile) {
        cleanupActiveTranscodeEffects();
        long now = safeElapsedRealtimeMs();
        TranscodeSession removed = null;
        if (outputFile != null) {
            removed = ACTIVE_SESSIONS.remove(outputFile.getAbsolutePath());
        }
        pruneActiveSessions(now);
        synchronized (PENDING_RETRY_OVERRIDES) {
            if (removed != null && removed.promiseRef != null) {
                Object promise = removed.promiseRef.get();
                if (promise != null) {
                    PENDING_RETRY_OVERRIDES.remove(promise);
                }
            }
            prunePendingRetryOverridesLocked(now);
        }
    }

    /**
     * Legacy completion telemetry entry point retained for ABI compatibility.
     */
    public static void onTranscodeCompleted(File outputFile) {
        cleanupActiveTranscodeEffects();
        if (outputFile != null) {
            ACTIVE_SESSIONS.remove(outputFile.getAbsolutePath());
        }
        try {
            if (outputFile == null || !LocketPatchesLogger.isEnabled() || !outputFile.isFile()) {
                return;
            }
            long bytes = outputFile.length();
            long kb = bytes / 1024L;
            String name = outputFile.getName();
            LocketPatchesLogger.info("Video", "Media3 completed " + name + ": " + kb + " KB (" + bytes + " B)");
            if (bytes > PASSTHROUGH_MAX_BYTES) {
                LocketPatchesLogger.warn("Video", "Media3 output exceeds 10.0 MB safe ceiling: "
                        + name + " (" + kb + " KB / " + bytes + " B)");
            }
        } catch (Throwable ignored) {
            // Never interfere with VideoTransformer's Promise resolution on completion.
        }
    }

    /**
     * Hooked at entry of {@code VideoTransformer$a.onCompleted}. Inspects {@code outputFile} size
     * against {@link #HARD_UPLOAD_CEILING_BYTES}:
     * <ul>
     *   <li>If within ceiling, logs completion telemetry and returns {@code false} so the caller
     *       resolves {@code promise} normally.</li>
     *   <li>If Pass-1 ({@code attempt == 0}) overshoots, computes a measured retry plan, stages a
     *       {@link RetryOverride}, posts {@code videoTransformer.cropVideo(...)} asynchronously,
     *       deletes the oversized temp file, and returns {@code true} so the caller returns early.
     *       If posting/reflection fails, cleans up and returns {@code false} so {@code promise}
     *       never hangs.</li>
     *   <li>If Pass-2 ({@code attempt >= 1}) still exceeds the ceiling, logs a warning, shows a
     *       main-thread {@link Toast#LENGTH_LONG} hint, and returns {@code false}.</li>
     * </ul>
     */
    public static boolean onTranscodeCompletedOrRetry(File outputFile, Object videoTransformer, Object promise) {
        cleanupActiveTranscodeEffects();
        long now = safeElapsedRealtimeMs();
        TranscodeSession session = consumeActiveSession(outputFile, now);
        try {
            if (outputFile == null || !outputFile.isFile()) {
                removePendingRetryOverride(promise);
                return false;
            }
            long actualBytes = outputFile.length();
            long kb = actualBytes / 1024L;
            String name = outputFile.getName();
            if (LocketPatchesLogger.isEnabled()) {
                safeLogInfo("Media3 completed " + name + ": " + kb + " KB (" + actualBytes + " B)");
            }
            if (actualBytes <= HARD_UPLOAD_CEILING_BYTES) {
                if (actualBytes > PASSTHROUGH_MAX_BYTES && LocketPatchesLogger.isEnabled()) {
                    safeLogWarn("Media3 output is near 10 MiB ceiling: "
                            + name + " (" + kb + " KB / " + actualBytes + " B)");
                }
                removePendingRetryOverride(promise);
                return false;
            }

            if (LocketPatchesLogger.isEnabled()) {
                safeLogWarn("Media3 output exceeds 10 MiB safe ceiling: "
                        + name + " (" + kb + " KB / " + actualBytes + " B, attempt="
                        + (session != null ? session.attempt : -1) + ")");
            }

            if (session == null) {
                removePendingRetryOverride(promise);
                return false;
            }

            if (session.attempt >= 1) {
                removePendingRetryOverride(promise);
                showOversizeToast(actualBytes);
                return false;
            }

            if (videoTransformer == null || promise == null || session.uri == null || session.uri.length() == 0) {
                removePendingRetryOverride(promise);
                return false;
            }

            final Method cropMethod = resolveCropVideoMethod(videoTransformer, promise);
            if (cropMethod == null) {
                safeLogWarn("Overshoot retry aborted: cropVideo method not found");
                removePendingRetryOverride(promise);
                return false;
            }

            final RetryPlan plan = computeOvershootRetryPlan(
                    actualBytes,
                    session.usedW,
                    session.usedH,
                    session.stagedBitrateBps,
                    session.effectiveDurationMs,
                    session.effectiveAudioBps
            );
            RetryOverride override = new RetryOverride(
                    plan.retryW,
                    plan.retryH,
                    plan.retryBps,
                    session.effectiveDurationMs,
                    session.effectiveAudioBps,
                    session.attempt + 1,
                    now
            );
            stagePendingRetryOverride(promise, override, now);

            final String retryUri = session.uri;
            final Object targetTransformer = videoTransformer;
            final Object targetPromise = promise;
            Runnable retryTask = new Runnable() {
                @Override
                public void run() {
                    try {
                        cropMethod.invoke(
                                targetTransformer,
                                retryUri,
                                Double.valueOf((double) plan.retryW),
                                Double.valueOf((double) plan.retryH),
                                targetPromise
                        );
                    } catch (Throwable invokeErr) {
                        removePendingRetryOverride(targetPromise);
                        safeLogWarn("Overshoot retry invocation failed: " + invokeErr.getMessage());
                        rejectReactPromiseQuietly(targetPromise, invokeErr);
                    }
                }
            };

            if (!postRetryTask(retryTask)) {
                removePendingRetryOverride(promise);
                safeLogWarn("Overshoot retry post failed; resolving original Pass-1 file");
                return false;
            }

            deleteQuietly(outputFile);
            safeLogInfo("Triggered Pass-2 VBR overshoot rescue ("
                    + kb + " KB -> target " + plan.retryW + "x" + plan.retryH
                    + " @ " + (plan.retryBps / 1000) + " kbps, ratio="
                    + String.format(Locale.US, "%.2f", plan.overshootRatio) + ")");
            return true;
        } catch (Throwable ex) {
            removePendingRetryOverride(promise);
            safeLogWarn("Overshoot rescue check failed: " + ex.getMessage());
            return false;
        }
    }

    private static void safeLogInfo(String message) {
        try {
            LocketPatchesLogger.info("Video", message);
        } catch (Throwable ignored) {
            // Safe under JVM tests where android.util.Log is stubbed.
        }
    }

    private static void safeLogWarn(String message) {
        try {
            LocketPatchesLogger.warn("Video", message);
        } catch (Throwable ignored) {
            // Safe under JVM tests where android.util.Log is stubbed.
        }
    }

    private static boolean postRetryTask(Runnable task) {
        RetryPoster customPoster = testRetryPoster;
        if (customPoster != null) {
            try {
                return customPoster.post(task);
            } catch (Throwable ignored) {
                return false;
            }
        }
        try {
            Looper looper = Looper.myLooper();
            Looper main = Looper.getMainLooper();
            if (looper == null) {
                looper = main;
            }
            if (looper == null) {
                return false;
            }
            if (looper == main) {
                Handler h = getMainHandler();
                return h != null && h.post(task);
            }
            return new Handler(looper).post(task);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static volatile Handler cachedMainHandler;

    private static Handler getMainHandler() {
        Handler cached = cachedMainHandler;
        if (cached != null) {
            return cached;
        }
        try {
            Looper main = Looper.getMainLooper();
            if (main != null) {
                Handler h = new Handler(main);
                cachedMainHandler = h;
                return h;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Method resolveCropVideoMethod(Object videoTransformer, Object promise) {
        Class<?> cls = videoTransformer.getClass();
        Method cached = cachedCropVideoMethod;
        if (cached != null && cached.getDeclaringClass() == cls) {
            Class<?>[] params = cached.getParameterTypes();
            if (params.length == 4 && (promise == null || params[3].isAssignableFrom(promise.getClass()))) {
                return cached;
            }
        }
        for (Method m : cls.getMethods()) {
            if (!"cropVideo".equals(m.getName())) {
                continue;
            }
            Class<?>[] params = m.getParameterTypes();
            if (params.length == 4
                    && params[0] == String.class
                    && params[1] == double.class
                    && params[2] == double.class
                    && (promise == null || params[3].isAssignableFrom(promise.getClass()))) {
                try {
                    m.setAccessible(true);
                } catch (RuntimeException ignored) {
                }
                cachedCropVideoMethod = m;
                return m;
            }
        }
        return null;
    }

    static String formatOversizeToastMessage(long actualBytes) {
        double mb = Math.max(0L, actualBytes) / 1_000_000.0d;
        return String.format(Locale.US,
                "Video is %.1f MB (Locket max ~10 MB) — trim shorter or enable Mute export", mb);
    }

    private static void showOversizeToast(long actualBytes) {
        try {
            final Context appCtx = LocketPatchesSettings.getAppContext();
            if (appCtx == null) {
                return;
            }
            final String msg = formatOversizeToastMessage(actualBytes);
            Handler mainHandler = getMainHandler();
            if (mainHandler == null) {
                return;
            }
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        Toast.makeText(appCtx, msg, Toast.LENGTH_LONG).show();
                    } catch (Throwable ignored) {
                        // Never crash when showing oversize hint toast.
                    }
                }
            });
        } catch (Throwable ignored) {
            // Safe under JVM tests or when Android Looper/Context is unavailable.
        }
    }

    private static void rejectReactPromiseQuietly(Object promise, Throwable cause) {
        if (promise == null) {
            return;
        }
        try {
            Method reject = rejectMethod;
            if (reject == null) {
                ClassLoader loader = promise.getClass().getClassLoader();
                Class<?> promiseClass = Class.forName("com.facebook.react.bridge.Promise", false, loader);
                reject = promiseClass.getMethod("reject", String.class, Throwable.class);
                rejectMethod = reject;
            }
            reject.invoke(promise, "E_VIDEO_RETRY_FAILED", cause);
        } catch (Throwable ignored) {
            // Best-effort fallback if Promise signature differs.
        }
    }

    static File resolveReadableLocalFile(String uriString) {
        if (uriString == null || uriString.length() == 0) {
            return null;
        }
        if (uriString.startsWith(FILE_URI_PREFIX)) {
            String parsedPath = null;
            try {
                Uri parsed = Uri.parse(uriString);
                parsedPath = parsed != null ? parsed.getPath() : null;
            } catch (RuntimeException ignored) {
                parsedPath = null;
            }
            File parsedFile = toReadableFile(parsedPath);
            if (parsedFile != null) {
                return parsedFile;
            }
            String rawPath = uriString.substring(FILE_URI_PREFIX.length());
            File rawFile = toReadableFile(rawPath);
            if (rawFile != null) {
                return rawFile;
            }
            if (rawPath.indexOf('%') >= 0) {
                File decodedFile = toReadableFile(decodePercentEncoding(rawPath));
                if (decodedFile != null) {
                    return decodedFile;
                }
            }
            return null;
        }
        if (uriString.contains("://")) {
            // Non-file URI (e.g. content://); let stock Media3 handle it.
            return null;
        }
        return toReadableFile(uriString);
    }

    private static File toReadableFile(String path) {
        if (path == null || path.length() == 0) {
            return null;
        }
        File file = new File(path);
        return (file.isFile() && file.canRead()) ? file : null;
    }

    private static String decodePercentEncoding(String raw) {
        int len = raw.length();
        ByteArrayOutputStream out = new ByteArrayOutputStream(len);
        int runStart = 0;
        for (int i = 0; i < len; i++) {
            if (raw.charAt(i) == '%' && i + 2 < len) {
                int hi = hexDigit(raw.charAt(i + 1));
                int lo = hexDigit(raw.charAt(i + 2));
                if (hi >= 0 && lo >= 0) {
                    if (i > runStart) {
                        byte[] chunk = raw.substring(runStart, i).getBytes(StandardCharsets.UTF_8);
                        out.write(chunk, 0, chunk.length);
                    }
                    out.write((hi << 4) | lo);
                    i += 2;
                    runStart = i + 1;
                }
            }
        }
        if (runStart < len) {
            byte[] tail = raw.substring(runStart, len).getBytes(StandardCharsets.UTF_8);
            out.write(tail, 0, tail.length);
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    private static int hexDigit(char c) {
        if (c >= '0' && c <= '9') {
            return c - '0';
        }
        if (c >= 'a' && c <= 'f') {
            return c - 'a' + 10;
        }
        if (c >= 'A' && c <= 'F') {
            return c - 'A' + 10;
        }
        return -1;
    }

    private static long readPositiveIntKey(MediaFormat format, String key) {
        if (!format.containsKey(key)) {
            return 0L;
        }
        try {
            int value = format.getInteger(key);
            return value > 0 ? value : 0L;
        } catch (ClassCastException ignored) {
            try {
                long value = format.getLong(key);
                return value > 0L ? value : 0L;
            } catch (RuntimeException ignoredAgain) {
                return 0L;
            }
        } catch (RuntimeException ignored) {
            return 0L;
        }
    }

    private static float readFrameRate(MediaFormat format) {
        if (!format.containsKey(MediaFormat.KEY_FRAME_RATE)) {
            return 0.0f;
        }
        try {
            int fps = format.getInteger(MediaFormat.KEY_FRAME_RATE);
            return fps > 0 ? clampFps((float) fps) : 0.0f;
        } catch (ClassCastException ignored) {
            try {
                float fps = format.getFloat(MediaFormat.KEY_FRAME_RATE);
                return (!Float.isNaN(fps) && !Float.isInfinite(fps) && fps > 0.0f) ? clampFps(fps) : 0.0f;
            } catch (RuntimeException ignoredAgain) {
                return 0.0f;
            }
        } catch (RuntimeException ignored) {
            return 0.0f;
        }
    }

    private static float clampFps(float fps) {
        if (Float.isNaN(fps) || Float.isInfinite(fps) || fps <= 0.0f) {
            return DEFAULT_FPS;
        }
        if (fps < MIN_FPS) {
            return MIN_FPS;
        }
        if (fps > MAX_FPS) {
            return MAX_FPS;
        }
        return fps;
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

    private static void releaseQuietly(MediaExtractor extractor) {
        if (extractor == null) {
            return;
        }
        try {
            extractor.release();
        } catch (Throwable ignored) {
            // Best-effort cleanup on older OEM MediaExtractor implementations.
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
