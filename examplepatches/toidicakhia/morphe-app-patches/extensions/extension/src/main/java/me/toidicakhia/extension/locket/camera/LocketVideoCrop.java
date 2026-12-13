package me.toidicakhia.extension.locket.camera;

import android.graphics.Bitmap;
import android.graphics.Matrix;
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

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Bypasses Media3's crop encoder when the crop is already the identity, and
 * sizes the encoder output so recorded videos stay below Locket's practical
 * Firebase Storage upload ceiling (about 10 MB).
 *
 * <p>The native transformer (`ege.g`) always re-encodes through Media3 with
 * a square presentation. When the recorded video already has exactly the
 * requested displayed size, that effect is a no-op, so copying the file
 * (and writing the poster frame the stock path would extract) preserves the
 * same output without the decode/encode pass.
 *
 * <p>When a real transcode is needed, the source duration and audio bitrate
 * are probed before the stock transformer starts. A conservative 5.6 MB
 * total budget is split between audio and video: audio keeps its probed
 * rate while it leaves room for the minimum video tuning bitrate, then
 * shrinks toward the audio floor, and only then does the video bitrate
 * drop below that tuning floor (never below an absolute encoder floor).
 * The planned rates are applied to the encoder settings / audio format
 * the transformer builds. The 5.6 MB passthrough check keeps the output
 * under the 6 MiB Firebase Storage rule enforced for videos (verified
 * server-side: ~5.7 MB uploads pass, >= 6.75 MB uploads are rejected).
 */
@SuppressWarnings("unused")
public final class LocketVideoCrop {

    private static final String TAG = "LocketVideoCrop";
    private static final int BUFFER_SIZE = 64 * 1024;
    private static final long PASSTHROUGH_MAX_BYTES = 5_600_000L;
    private static final long ADAPTIVE_TOTAL_BUDGET_BYTES = 5_600_000L;
    private static final long CONTAINER_OVERHEAD_BYTES = 80_000L;
    private static final long AUDIO_OVERHEAD_NUMERATOR = 105L;
    private static final long AUDIO_OVERHEAD_DENOMINATOR = 100L;
    private static final long DEFAULT_AUDIO_BITRATE_BPS = 256_000L;
    private static final long MIN_AUDIO_BITRATE_BPS = 64_000L;
    private static final long MAX_AUDIO_BITRATE_BPS = 512_000L;
    private static final int MIN_VIDEO_BITRATE_BPS = 300_000;
    private static final int ABSOLUTE_MIN_VIDEO_BITRATE_BPS = 50_000;
    private static final int MAX_VIDEO_BITRATE_BPS = 8_000_000;
    private static final int RES_TIER_720_MAX_BPS = 1_600_000;
    private static final int RES_TIER_576_MAX_BPS = 850_000;
    private static final int RES_TIER_480_MAX_BPS = 520_000;
    private static final int RES_TIER_368_MAX_BPS = 360_000;
    private static final int RES_TIER_256_MAX_BPS = 250_000;
    private static final int RES_TIER_176_MAX_BPS = 120_000;
    private static final int MACROBLOCK_ALIGNMENT = 16;
    private static final int MIN_DIMENSION_PX = 176;
    private static final long MAX_SAFE_DURATION_MS = 86_400_000L;
    private static final long PENDING_PLAN_TTL_MS = 120_000L;

    private static volatile BitratePlan pendingPlan;

    private LocketVideoCrop() {
    }

    private static final class BitratePlan {
        final int bitrateBps;
        final int audioBitrateBps;
        final int maxEdge;
        final int originalWidth;
        final int originalHeight;
        final int scaledWidth;
        final int scaledHeight;
        final long stagedAtMs;
        boolean videoConsumed;
        boolean audioConsumed;

        BitratePlan(
                int bitrateBps,
                int audioBitrateBps,
                int maxEdge,
                int originalWidth,
                int originalHeight,
                int scaledWidth,
                int scaledHeight,
                long stagedAtMs
        ) {
            this.bitrateBps = bitrateBps;
            this.audioBitrateBps = audioBitrateBps;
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
        BitrateRates rates = computeAdaptiveBitrates(durationMs, audioBitrateBps);
        int bitrateBps = rates.videoBps;
        int maxEdge = resolveMaxEdgeForBitrate(bitrateBps);
        int scaledWidth = width;
        int scaledHeight = height;
        if (maxEdge > 0 && Math.max(width, height) > maxEdge) {
            scaledWidth = alignDown(scale(width, height, maxEdge), width);
            scaledHeight = alignDown(scale(height, width, maxEdge), height);
        }

        pendingPlan = new BitratePlan(
                bitrateBps,
                rates.audioBps,
                maxEdge,
                width,
                height,
                scaledWidth,
                scaledHeight,
                SystemClock.elapsedRealtime()
        );
        LocketLogger.i(TAG, "Video plan: " + width + "x" + height + " -> "
                + scaledWidth + "x" + scaledHeight + " at " + (bitrateBps / 1000)
                + " kbps video, " + (rates.audioBps / 1000)
                + " kbps audio for " + durationMs + " ms");
    }

    /**
     * Native (2.2.3) identity check at the transformer entry point: copies
     * {@code source} to {@code output} (and writes the poster frame) when
     * the video already has exactly the square target size and stays under
     * the upload limit. Returns false when the stock transformer path must
     * run, including every failure while reading metadata or copying.
     */
    public static boolean copyIfIdentity(File source, File output, File poster, int size) {
        if (!LocketSettings.isVideoCropPatchApplied() || LocketSettings.isPaused()) {
            return false;
        }
        try {
            if (source == null || output == null || size <= 0
                    || !source.isFile() || !source.canRead()
                    || source.length() > PASSTHROUGH_MAX_BYTES) {
                return false;
            }
            int width;
            int height;
            int rotation;
            long durationMs;
            MediaMetadataRetriever metadata = new MediaMetadataRetriever();
            try {
                metadata.setDataSource(source.getAbsolutePath());
                width = parseDimension(metadata.extractMetadata(
                        MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
                height = parseDimension(metadata.extractMetadata(
                        MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
                rotation = parseDimension(metadata.extractMetadata(
                        MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION));
                durationMs = parseDuration(metadata.extractMetadata(
                        MediaMetadataRetriever.METADATA_KEY_DURATION));
            } finally {
                releaseQuietly(metadata);
            }
            int displayWidth = rotation == 90 || rotation == 270 ? height : width;
            int displayHeight = rotation == 90 || rotation == 270 ? width : height;
            if (displayWidth != size || displayHeight != size) {
                return false;
            }
            copy(source, output);
            if (poster != null && !writePoster(source, poster, size, rotation, durationMs)) {
                return false;
            }
            pendingPlan = null;
            deleteQuietly(source);
            LocketLogger.i(TAG, "Copied a video that already matches the crop target");
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Picks the square side the encoder should target for a clip of the given
     * duration. Long clips get a small side so the low bitrate the size budget
     * allows still yields a valid encode; short clips keep the full 720 px.
     */
    public static int targetSizeForDurationMs(long durationMs) {
        int forced = LocketSettings.isVideoCropPatchApplied() && !LocketSettings.isPaused()
                ? LocketSettings.getVideoSizePx()
                : 0;
        if (forced > 0) {
            return forced;
        }
        try {
            BitrateRates rates = computeAdaptiveBitrates(
                    durationMs, DEFAULT_AUDIO_BITRATE_BPS);
            int maxEdge = resolveMaxEdgeForBitrate(rates.videoBps);
            return maxEdge > 0 ? maxEdge : 720;
        } catch (Throwable ignored) {
            return 720;
        }
    }

    /** Stages a bitrate plan for a file-based transformer call. */
    public static void stagePlanFile(File source, int size) {
        if (source == null || size <= 0
                || !LocketSettings.isVideoCropPatchApplied() || LocketSettings.isPaused()) {
            return;
        }
        try {
            stagePlanInternal(source.getAbsolutePath(), size, size);
        } catch (Throwable error) {
            pendingPlan = null;
            LocketLogger.w(TAG, "Could not stage the video crop plan", error);
        }
    }

    private static boolean writePoster(
            File source, File poster, int size, int rotation, long durationMs) {
        MediaMetadataRetriever metadata = new MediaMetadataRetriever();
        Bitmap frame = null;
        Bitmap oriented = null;
        Bitmap square = null;
        Bitmap scaled = null;
        try {
            metadata.setDataSource(source.getAbsolutePath());
            frame = metadata.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
            if (frame == null && durationMs > 0) {
                frame = metadata.getFrameAtTime(
                        durationMs * 500L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
            }
            if (frame == null) {
                return false;
            }
            oriented = frame;
            if ((rotation == 90 || rotation == 270)
                    && frame.getWidth() != size && frame.getHeight() == size) {
                Matrix matrix = new Matrix();
                matrix.postRotate(rotation);
                oriented = Bitmap.createBitmap(frame, 0, 0,
                        frame.getWidth(), frame.getHeight(), matrix, true);
            }
            square = oriented;
            int side = Math.min(square.getWidth(), square.getHeight());
            if (side > 0 && (square.getWidth() != side || square.getHeight() != side)) {
                int left = (square.getWidth() - side) / 2;
                int top = (square.getHeight() - side) / 2;
                Bitmap cropped = Bitmap.createBitmap(square, left, top, side, side);
                if (cropped != square && square != frame && square != oriented) {
                    square.recycle();
                }
                square = cropped;
            }
            scaled = square.getWidth() == size && square.getHeight() == size
                    ? square
                    : Bitmap.createScaledBitmap(square, size, size, true);
            try (OutputStream out = new FileOutputStream(poster)) {
                boolean ok = scaled.compress(Bitmap.CompressFormat.JPEG, 95, out);
                out.flush();
                return ok;
            }
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (scaled != null && scaled != frame && scaled != oriented && scaled != square) {
                scaled.recycle();
            }
            if (square != null && square != frame && square != oriented && square != scaled) {
                square.recycle();
            }
            if (oriented != null && oriented != frame) {
                oriented.recycle();
            }
            if (frame != null) {
                frame.recycle();
            }
            releaseQuietly(metadata);
        }
    }

    /**
     * Applies the staged adaptive bitrate to a Media3 video encoder settings
     * object (2.2.3 flattens it to a data class whose first int field is the
     * bitrate). Returns a modified copy, or the original object when no fresh
     * plan exists.
     */
    public static Object applyPendingBitrate(Object settings) {
        if (!LocketSettings.isVideoCropPatchApplied() || LocketSettings.isPaused()) {
            return settings;
        }
        int bitrate = consumePendingBitrateBps();
        if (settings == null || bitrate <= 0) {
            LocketLogger.w(TAG, "Video bitrate plan not applied (bitrate=" + bitrate + ")");
            return settings;
        }
        try {
            Class<?> type = settings.getClass();
            java.util.List<java.lang.reflect.Field> fields = new java.util.ArrayList<>();
            for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                // Static fields (the settings class carries a shared default
                // instance) are not constructor parameters; including them
                // made the constructor lookup below always fail.
                if (!field.isSynthetic()
                        && !java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    fields.add(field);
                }
            }
            fields.sort(java.util.Comparator.comparing(java.lang.reflect.Field::getName));
            Object[] values = new Object[fields.size()];
            for (int i = 0; i < fields.size(); i++) {
                values[i] = fields.get(i).get(settings);
            }
            if (!(values[0] instanceof Number)) {
                return settings;
            }
            values[0] = Integer.valueOf(bitrate);
            Class<?>[] paramTypes = new Class<?>[fields.size()];
            for (int i = 0; i < fields.size(); i++) {
                paramTypes[i] = fields.get(i).getType();
            }
            java.lang.reflect.Constructor<?> constructor;
            try {
                constructor = type.getConstructor(paramTypes);
            } catch (NoSuchMethodException ignored) {
                // The settings constructor can differ from the field types
                // (e.g. an int parameter backing a boolean field). Fall
                // back to the constructor with matching arity, coercing
                // each value to the parameter type.
                constructor = null;
                for (java.lang.reflect.Constructor<?> candidate : type.getConstructors()) {
                    if (candidate.getParameterCount() == fields.size()) {
                        constructor = candidate;
                        break;
                    }
                }
                if (constructor == null) {
                    return settings;
                }
                Class<?>[] ctorTypes = constructor.getParameterTypes();
                for (int i = 0; i < values.length; i++) {
                    values[i] = coerceValue(values[i], ctorTypes[i]);
                }
            }
            constructor.setAccessible(true);
            Object applied = constructor.newInstance(values);
            LocketLogger.i(TAG, "Applied video bitrate " + bitrate);
            return applied;
        } catch (Throwable ignored) {
            return settings;
        }
    }

    private static Object coerceValue(Object value, Class<?> targetType) {
        if (value == null || targetType.isInstance(value)) {
            return value;
        }
        if (targetType == boolean.class && value instanceof Number) {
            return Boolean.valueOf(((Number) value).intValue() != 0);
        }
        if (targetType == int.class && value instanceof Boolean) {
            return Integer.valueOf(((Boolean) value).booleanValue() ? 1 : 0);
        }
        if (value instanceof Number) {
            Number number = (Number) value;
            if (targetType == int.class) {
                return Integer.valueOf(number.intValue());
            }
            if (targetType == long.class) {
                return Long.valueOf(number.longValue());
            }
            if (targetType == float.class) {
                return Float.valueOf(number.floatValue());
            }
            if (targetType == double.class) {
                return Double.valueOf(number.doubleValue());
            }
        }
        return value;
    }

    /** Returns the staged video bitrate once, or 0 when no fresh plan exists. */
    public static int consumePendingBitrateBps() {
        BitratePlan plan = freshPlan();
        if (plan == null || plan.videoConsumed) {
            return 0;
        }
        plan.videoConsumed = true;
        clearIfBothConsumed(plan);
        return plan.bitrateBps;
    }

    /** Returns the staged audio bitrate once, or 0 when no fresh plan exists. */
    public static int consumePendingAudioBitrateBps() {
        BitratePlan plan = freshPlan();
        if (plan == null || plan.audioConsumed) {
            return 0;
        }
        plan.audioConsumed = true;
        clearIfBothConsumed(plan);
        return plan.audioBitrateBps;
    }

    private static void clearIfBothConsumed(BitratePlan plan) {
        if (plan.videoConsumed && plan.audioConsumed && pendingPlan == plan) {
            pendingPlan = null;
        }
    }

    /**
     * Applies the staged audio bitrate to the Media3 audio format the
     * encoder factory is about to build from (2.2.3: the format's builder
     * method `a()` returns a builder whose int field `h` is the bitrate,
     * and the format constructor takes that builder). Returns a rebuilt
     * format, or the original when no fresh plan exists or rebuilding
     * fails for any reason.
     */
    public static Object applyPendingAudioBitrate(Object format) {
        if (!LocketSettings.isVideoCropPatchApplied() || LocketSettings.isPaused()) {
            return format;
        }
        int bitrate = consumePendingAudioBitrateBps();
        if (format == null || bitrate <= 0) {
            LocketLogger.w(TAG, "Audio bitrate plan not applied (bitrate=" + bitrate + ")");
            return format;
        }
        try {
            Class<?> type = format.getClass();
            java.lang.reflect.Method builderMethod = type.getMethod("a");
            Object builder = builderMethod.invoke(format);
            java.lang.reflect.Field bitrateField = builder.getClass().getField("h");
            bitrateField.setAccessible(true);
            bitrateField.setInt(builder, bitrate);
            java.lang.reflect.Constructor<?> constructor =
                    type.getConstructor(builder.getClass());
            constructor.setAccessible(true);
            Object applied = constructor.newInstance(builder);
            LocketLogger.i(TAG, "Applied audio bitrate " + bitrate);
            return applied;
        } catch (Throwable ignored) {
            return format;
        }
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

    private static final class BitrateRates {
        final int videoBps;
        final int audioBps;

        BitrateRates(int videoBps, int audioBps) {
            this.videoBps = videoBps;
            this.audioBps = audioBps;
        }
    }

    private static long estimatedAudioBytes(long audioBps, long durationMs) {
        return ((audioBps * durationMs) / 8_000L)
                * AUDIO_OVERHEAD_NUMERATOR
                / AUDIO_OVERHEAD_DENOMINATOR;
    }

    /**
     * Splits the total budget between audio and video for a clip of the
     * given duration. Audio first keeps its probed rate; when that would
     * starve video below the tuning floor, audio shrinks toward
     * {@link #MIN_AUDIO_BITRATE_BPS} (and the plan's audio rate drops with
     * it, so the encoder factory must apply it); only when even that
     * leaves video below the tuning floor does the video rate fall toward
     * {@link #ABSOLUTE_MIN_VIDEO_BITRATE_BPS}. The old hard floor at the
     * tuning minimum overshot the byte budget on long clips (300 kbps
     * for 300 s is 11.25 MB before any audio).
     */
    private static BitrateRates computeAdaptiveBitrates(long durationMs, long audioBitrateBps) {
        long safeMs = Math.max(durationMs, 1_000L);
        long safeAudioBps = Math.max(0L, Math.min(audioBitrateBps, MAX_AUDIO_BITRATE_BPS));
        if (safeMs > MAX_SAFE_DURATION_MS) {
            int audio = safeAudioBps > 0L ? (int) MIN_AUDIO_BITRATE_BPS : 0;
            return new BitrateRates(ABSOLUTE_MIN_VIDEO_BITRATE_BPS, audio);
        }
        long budgetBytes = ADAPTIVE_TOTAL_BUDGET_BYTES - CONTAINER_OVERHEAD_BYTES;
        long minVideoBytes = (MIN_VIDEO_BITRATE_BPS * safeMs) / 8_000L;
        if (safeAudioBps > 0L
                && budgetBytes - estimatedAudioBytes(safeAudioBps, safeMs) < minVideoBytes) {
            long audioBudgetBytes = budgetBytes - minVideoBytes;
            if (audioBudgetBytes <= 0L) {
                safeAudioBps = MIN_AUDIO_BITRATE_BPS;
            } else {
                long reducedBps = (audioBudgetBytes * 8_000L * AUDIO_OVERHEAD_DENOMINATOR)
                        / (safeMs * AUDIO_OVERHEAD_NUMERATOR);
                safeAudioBps = Math.max(MIN_AUDIO_BITRATE_BPS,
                        Math.min(reducedBps, safeAudioBps));
            }
        }
        long videoBudgetBytes = budgetBytes - estimatedAudioBytes(safeAudioBps, safeMs);
        int videoBps;
        if (videoBudgetBytes <= 0L) {
            videoBps = ABSOLUTE_MIN_VIDEO_BITRATE_BPS;
        } else {
            long rawBps = (videoBudgetBytes * 8_000L) / safeMs;
            videoBps = (int) Math.max(ABSOLUTE_MIN_VIDEO_BITRATE_BPS,
                    Math.min(rawBps, (long) MAX_VIDEO_BITRATE_BPS));
        }
        return new BitrateRates(videoBps, (int) safeAudioBps);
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
        if (bitrateBps > RES_TIER_256_MAX_BPS) {
            return 368;
        }
        if (bitrateBps > RES_TIER_176_MAX_BPS) {
            return 256;
        }
        return 176;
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
