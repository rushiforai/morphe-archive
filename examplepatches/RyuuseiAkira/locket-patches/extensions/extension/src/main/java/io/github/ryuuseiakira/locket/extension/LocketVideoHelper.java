// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketVideoHelper.java
// Java / Android API 26+ / Lossless video passthrough, audio-aware adaptive bitrate & No-Crop video layout

package io.github.ryuuseiakira.locket.extension;

import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.SystemClock;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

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
    private static final long ADAPTIVE_TOTAL_BUDGET_BYTES = 9_200_000L;
    private static final long CONTAINER_OVERHEAD_BYTES = 80_000L;
    private static final long AUDIO_OVERHEAD_NUMERATOR = 105L;
    private static final long AUDIO_OVERHEAD_DENOMINATOR = 100L;
    private static final long DEFAULT_AUDIO_BITRATE_BPS = 256_000L;
    private static final long MIN_AUDIO_BITRATE_BPS = 64_000L;
    private static final long MAX_AUDIO_BITRATE_BPS = 512_000L;
    private static final long MIN_BITRATE_BPS = 300_000L;
    private static final long MAX_BITRATE_BPS = 8_000_000L;
    private static final float DEFAULT_FPS = 30.0f;
    private static final float MIN_FPS = 15.0f;
    private static final float MAX_FPS = 120.0f;
    private static final long MAX_SAFE_DURATION_MS = 86_400_000L;
    private static final int COPY_BUFFER_BYTES = 64 * 1024;
    private static final String FILE_URI_PREFIX = "file://";
    static final long PENDING_BITRATE_TTL_MS = 5_000L;

    private static final class StagedBitrate {
        final int bps;
        final long stagedAtElapsedMs;

        StagedBitrate(int bps, long stagedAtElapsedMs) {
            this.bps = bps;
            this.stagedAtElapsedMs = stagedAtElapsedMs;
        }
    }

    private static final ThreadLocal<StagedBitrate> PENDING_BITRATE_BPS = new ThreadLocal<>();

    private static volatile Method createMapMethod;
    private static volatile Method putStringMethod;
    private static volatile Method putDoubleMethod;
    private static volatile Method resolveMethod;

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

        boolean passthroughActive = !isVideoNoCropActive()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_PASSTHROUGH)
                && LocketPatchesSettings.isActive(LocketPatchFeature.VIDEO_PASSTHROUGH);
        boolean adaptiveActive = (LocketPatchesSettings.isApplied(LocketPatchFeature.HIGH_QUALITY_MEDIA)
                && LocketPatchesSettings.isActive(LocketPatchFeature.HIGH_QUALITY_MEDIA))
                || (LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_UPLOAD)
                && LocketPatchesSettings.isActive(LocketPatchFeature.VIDEO_UPLOAD));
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
            long effectiveDurationMs = durationMs > 0L ? durationMs : 30_000L;
            int effectiveW = targetW > 0 ? targetW : Math.max(displayedW, 1);
            int effectiveH = targetH > 0 ? targetH : Math.max(displayedH, 1);
            String audioDesc = trackProbe.hasAudio
                    ? (trackProbe.audioBitrateBps / 1000L) + " kbps"
                    : "none";
            int targetBps = selectStagedVideoBitrateBps(
                    effectiveDurationMs,
                    sourceBytes,
                    trackProbe.audioBitrateBps,
                    trackProbe.videoBitrateBps,
                    effectiveW,
                    effectiveH,
                    trackProbe.videoFps
            );
            if (targetBps > 0) {
                stageTargetVideoBitrateBps(targetBps, safeElapsedRealtimeMs());
                LocketPatchesLogger.info("Video", "Staged adaptive bitrate " + (targetBps / 1000) + " kbps for "
                        + effectiveDurationMs + " ms clip (" + (sourceBytes / 1024L) + " KB source, audio="
                        + audioDesc + ", fps=" + Math.round(trackProbe.videoFps) + ")");
            } else {
                PENDING_BITRATE_BPS.remove();
                if (LocketPatchesLogger.isDetailed()) {
                    LocketPatchesLogger.debug("Video", "Keeping uncapped Media3 bitrate for "
                            + effectiveDurationMs + " ms clip (" + (sourceBytes / 1024L) + " KB source, audio="
                            + audioDesc + ", fps=" + Math.round(trackProbe.videoFps) + ")");
                }
            }
        } else {
            PENDING_BITRATE_BPS.remove();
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
     * Mirrors Media3 {@code DefaultEncoderFactory.z} uncapped rate selection: uses source video
     * {@code KEY_BIT_RATE} when present, otherwise {@code targetW * targetH * fps * 0.14}.
     * Returns {@code 0} (leave Media3 uncapped) when the clip already fits cleanly under the
     * upload budget, preventing bitrate bloat on short/low-bitrate clips while capping oversized
     * or audio-heavy clips.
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
        long expectedUncappedVideoBps = extractorVideoBps > 0L ? extractorVideoBps : suggestedBps;
        if (sourceBytes > PASSTHROUGH_MAX_BYTES || expectedUncappedVideoBps > budgetBps) {
            return budgetBps;
        }
        return 0;
    }

    /** Stages a target video bitrate with a monotonic timestamp (expires after 5 s). */
    static void stageTargetVideoBitrateBps(int targetBps, long stagedAtElapsedMs) {
        if (targetBps > 0) {
            PENDING_BITRATE_BPS.set(new StagedBitrate(targetBps, stagedAtElapsedMs));
        } else {
            PENDING_BITRATE_BPS.remove();
        }
    }

    /** Atomically consumes and clears the pending adaptive bitrate on the current thread ({@code 0} if none or expired). */
    public static int consumeTargetVideoBitrateBps() {
        return consumeTargetVideoBitrateBps(safeElapsedRealtimeMs());
    }

    /** Deterministic TTL-aware consumer shared by live transcodes and JVM unit tests. */
    static int consumeTargetVideoBitrateBps(long nowElapsedMs) {
        StagedBitrate pending = PENDING_BITRATE_BPS.get();
        PENDING_BITRATE_BPS.remove();
        if (pending == null || pending.bps <= 0) {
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
            LocketPatchesLogger.debug("Video", "Applied staged Media3 encoder target bitrate: " + (pending.bps / 1000) + " kbps");
        }
        return pending.bps;
    }

    private static long safeElapsedRealtimeMs() {
        try {
            return SystemClock.elapsedRealtime();
        } catch (RuntimeException ignored) {
            return System.currentTimeMillis();
        }
    }

    /** Clears any staged adaptive bitrate on exit from {@code VideoTransformer.cropVideo}. */
    public static void clearTargetVideoBitrate() {
        PENDING_BITRATE_BPS.remove();
    }

    /** Invoked by {@code Media3HookHelper} when Media3 transcoding fails or is cancelled. */
    public static void onTranscodeFailed() {
        cleanupActiveTranscodeEffects();
    }

    /**
     * Invoked from {@code VideoTransformer}'s completion listener right after Media3 finishes
     * writing {@code outputFile}. Cleans up active transcode state unconditionally, logs the
     * exact transcoded size, and warns if it exceeds the {@code 10.0 MB} safe upload ceiling.
     */
    public static void onTranscodeCompleted(File outputFile) {
        cleanupActiveTranscodeEffects();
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
