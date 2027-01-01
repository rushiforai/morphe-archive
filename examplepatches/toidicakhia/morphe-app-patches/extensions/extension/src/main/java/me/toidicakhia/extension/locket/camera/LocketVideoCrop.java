/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Handles video crop for Locket.

package me.toidicakhia.extension.locket.camera;

import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.SystemClock;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.concurrent.atomic.AtomicBoolean;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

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
    private static final long MAX_SAFE_DURATION_MS = 86_400_000L;
    private static final long PENDING_PLAN_TTL_MS = 120_000L;

    private static volatile BitratePlan pendingPlan;

    private LocketVideoCrop() {}

    private static final class BitratePlan {
        final int bitrateBps;
        final int audioBitrateBps;
        final long stagedAtMs;
        final AtomicBoolean videoConsumed = new AtomicBoolean();
        final AtomicBoolean audioConsumed = new AtomicBoolean();

        BitratePlan(int bitrateBps, int audioBitrateBps, long stagedAtMs) {
            this.bitrateBps = bitrateBps;
            this.audioBitrateBps = audioBitrateBps;
            this.stagedAtMs = stagedAtMs;
        }
    }

    private static void stagePlanInternal(String uriString, int size) {
        pendingPlan = null;
        File source = sourceFile(uriString);
        if (source == null || !source.isFile() || !source.canRead()) {
            return;
        }

        long durationMs = LocketVideoUpload.galleryTrimDurationMs();
        if (durationMs == 0L) {
            durationMs = probeDurationMs(source);
        }
        if (durationMs <= 0L) {
            return;
        }

        long audioBitrateBps = probeAudioBitrateBps(source);
        BitrateRates rates = computeAdaptiveBitrates(durationMs, audioBitrateBps);
        int bitrateBps = capBitrateForSize(rates.videoBps, size);

        pendingPlan = new BitratePlan(bitrateBps, rates.audioBps, elapsedRealtimeMs());
        LocketLogger.i(
                TAG,
                "Video plan: " + (bitrateBps / 1000) + " kbps video, " + (rates.audioBps / 1000) + " kbps audio for "
                        + durationMs + " ms");
    }

    // Media3 Presentation layouts: 0 = SCALE_TO_FIT (fit uncropped), 1 = SCALE_TO_FIT_WITH_CROPPING.
    public static int noCropLayout(int layout) {
        return !LocketSettings.isPaused() && LocketSettings.VIDEO_NO_CROP.get() ? 0 : layout;
    }

    public static boolean copyIfIdentity(File source, File output, File poster, int size) {
        if (LocketVideoUpload.galleryTrimDurationMs() > 0L
                || !LocketSettings.VIDEO_NO_CROP.isApplied() || LocketSettings.isPaused()) {
            return false;
        }
        try {
            if (source == null
                    || output == null
                    || size <= 0
                    || !source.isFile()
                    || !source.canRead()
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
                width = parseDimension(metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
                height = parseDimension(metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
                rotation = parseDimension(metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION));
                durationMs = parseDuration(metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
            } finally {
                releaseQuietly(metadata);
            }
            int displayWidth = rotation == 90 || rotation == 270 ? height : width;
            int displayHeight = rotation == 90 || rotation == 270 ? width : height;
            if (displayWidth != size || displayHeight != size) {
                return false;
            }
            try {
                copy(source, output);
            } catch (Throwable copyError) {
                deleteQuietly(output);
                return false;
            }
            if (poster != null && !writePoster(source, poster, size, rotation, durationMs)) {
                deleteQuietly(output);
                deleteQuietly(poster);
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

    public static int targetSizeForDurationMs(long durationMs) {
        int forced = LocketSettings.VIDEO_NO_CROP.isApplied() && !LocketSettings.isPaused()
                ? LocketSettings.VIDEO_SIZE.get()
                : 0;
        if (forced > 0) {
            return forced;
        }
        try {
            BitrateRates rates = computeAdaptiveBitrates(durationMs, DEFAULT_AUDIO_BITRATE_BPS);
            int maxEdge = resolveMaxEdgeForBitrate(rates.videoBps);
            return maxEdge > 0 ? maxEdge : 720;
        } catch (Throwable ignored) {
            return 720;
        }
    }

    public static void stagePlanFile(File source, int size) {
        if (source == null || size <= 0 || !LocketSettings.VIDEO_NO_CROP.isApplied() || LocketSettings.isPaused()) {
            return;
        }
        try {
            stagePlanInternal(source.getAbsolutePath(), size);
        } catch (Throwable error) {
            pendingPlan = null;
            LocketLogger.w(TAG, "Could not stage the video crop plan", error);
        }
    }

    static boolean writePoster(File source, File poster, int maxSize, int rotation, long durationMs) {
        MediaMetadataRetriever metadata = new MediaMetadataRetriever();
        Bitmap frame = null;
        Bitmap oriented = null;
        Bitmap square = null;
        Bitmap scaled = null;
        try {
            metadata.setDataSource(source.getAbsolutePath());
            if (rotation < 0) {
                rotation = parseDimension(metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION));
            }
            rotation = ((rotation % 360) + 360) % 360;
            if (durationMs <= 0L) {
                durationMs = parseDuration(metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
            }
            int metaWidth = parseDimension(metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
            int metaHeight = parseDimension(metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
            frame = metadata.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
            if (frame == null && durationMs > 0L) {
                frame = metadata.getFrameAtTime(durationMs * 500L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
            }
            if (frame == null) {
                return false;
            }
            oriented = frame;
            boolean shouldRotate = false;
            if (rotation == 90 || rotation == 270) {
                if (metaWidth > 0 && metaHeight > 0 && metaWidth != metaHeight) {
                    // Rotated display dimensions swap width and height; rotate only when
                    // the returned frame aspect disagrees with the rotated metadata dimensions.
                    shouldRotate = (frame.getWidth() > frame.getHeight()) != (metaHeight > metaWidth);
                } else if (metaWidth <= 0 || metaHeight <= 0) {
                    shouldRotate = frame.getWidth() > frame.getHeight();
                }
            } else if (rotation == 180) {
                // Aspect ratio cannot distinguish 0° from 180°; Android API 27+ applies
                // rotation inside getFrameAtTime while older devices may return raw frames.
                shouldRotate = Build.VERSION.SDK_INT < 27;
            }
            if (shouldRotate) {
                Matrix matrix = new Matrix();
                matrix.postRotate(rotation);
                oriented = Bitmap.createBitmap(frame, 0, 0, frame.getWidth(), frame.getHeight(), matrix, true);
            }
            square = oriented;
            int side = Math.min(square.getWidth(), square.getHeight());
            if (side > 0 && (square.getWidth() != side || square.getHeight() != side)) {
                int left = (square.getWidth() - side) / 2;
                int top = (square.getHeight() - side) / 2;
                square = Bitmap.createBitmap(square, left, top, side, side);
            }
            scaled = maxSize > 0 && (square.getWidth() > maxSize || square.getHeight() > maxSize)
                    ? Bitmap.createScaledBitmap(square, maxSize, maxSize, true)
                    : square;
            boolean ok;
            try (OutputStream out = new FileOutputStream(poster)) {
                ok = scaled.compress(Bitmap.CompressFormat.JPEG, 95, out);
                out.flush();
            }
            if (!ok) {
                poster.delete();
            }
            return ok;
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (scaled != null && scaled != frame && scaled != oriented && scaled != square) {
                scaled.recycle();
            }
            if (square != null && square != frame && square != oriented) {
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

    public static Object applyPendingBitrate(Object settings) {
        if (!LocketSettings.VIDEO_NO_CROP.isApplied() || LocketSettings.isPaused()) {
            return settings;
        }
        int bitrate = consumePendingBitrateBps();
        if (settings == null || bitrate <= 0) {
            LocketLogger.d(TAG, "Video bitrate plan not applied (bitrate=" + bitrate + ")");
            return settings;
        }
        try {
            Class<?> type = settings.getClass();
            java.util.List<ReflectField> fields = new java.util.ArrayList<>();
            for (ReflectField field : Reflect.declaredFields(type)) {

                if (!field.isSynthetic() && !field.isStatic()) {
                    fields.add(field);
                }
            }
            fields.sort(java.util.Comparator.comparing(ReflectField::getName));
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
            ReflectConstructor constructor = Reflect.findConstructor(type, paramTypes);
            if (constructor == null) {
                for (ReflectConstructor candidate : Reflect.publicConstructors(type)) {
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
            Object applied = constructor.newInstance(values);
            LocketLogger.i(TAG, "Applied video bitrate " + bitrate);
            return applied;
        } catch (Throwable ignored) {
            return settings;
            // 🐉 video-crop-c263a9
        }
    }

    static Object coerceValue(Object value, Class<?> targetType) {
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

    public static int consumePendingBitrateBps() {
        BitratePlan plan = freshPlan();
        if (plan == null || !plan.videoConsumed.compareAndSet(false, true)) {
            return 0;
        }
        clearIfBothConsumed(plan);
        return plan.bitrateBps;
    }

    public static int consumePendingAudioBitrateBps() {
        BitratePlan plan = freshPlan();
        if (plan == null || !plan.audioConsumed.compareAndSet(false, true)) {
            return 0;
        }
        clearIfBothConsumed(plan);
        return plan.audioBitrateBps;
    }

    private static void clearIfBothConsumed(BitratePlan plan) {
        if (plan.videoConsumed.get() && plan.audioConsumed.get() && pendingPlan == plan) {
            pendingPlan = null;
        }
    }

    public static Object applyPendingAudioBitrate(Object format) {
        if (!LocketSettings.VIDEO_NO_CROP.isApplied() || LocketSettings.isPaused()) {
            return format;
        }
        int bitrate = consumePendingAudioBitrateBps();
        if (format == null || bitrate <= 0) {
            LocketLogger.d(TAG, "Audio bitrate plan not applied (bitrate=" + bitrate + ")");
            return format;
        }
        try {
            Class<?> type = format.getClass();
            ReflectMethod builderMethod = Reflect.method(type, "a");
            Object builder = builderMethod.invoke(format);
            ReflectField bitrateField = Reflect.field(builder.getClass(), "h");
            bitrateField.setInt(builder, bitrate);
            ReflectConstructor constructor = Reflect.constructor(type, builder.getClass());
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
        if (elapsedRealtimeMs() - plan.stagedAtMs > PENDING_PLAN_TTL_MS) {
            pendingPlan = null;
            return null;
        }
        return plan;
    }

    private static long elapsedRealtimeMs() {
        try {
            return SystemClock.elapsedRealtime();
        } catch (RuntimeException ignored) {
            return System.nanoTime() / 1_000_000L;
        }
    }

    private static long probeDurationMs(File source) {
        MediaMetadataRetriever metadata = new MediaMetadataRetriever();
        try {
            metadata.setDataSource(source.getAbsolutePath());
            long durationMs = parseDuration(metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
            if (durationMs > 0L) {
                return durationMs;
            }
        } catch (Throwable ignored) {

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
                    detectedAudioBps = Math.max(detectedAudioBps, format.getInteger(MediaFormat.KEY_BIT_RATE));
                }
            }
        } catch (Throwable ignored) {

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

    static final class BitrateRates {
        final int videoBps;
        final int audioBps;

        BitrateRates(int videoBps, int audioBps) {
            this.videoBps = videoBps;
            this.audioBps = audioBps;
        }
    }

    private static long estimatedAudioBytes(long audioBps, long durationMs) {
        return ((audioBps * durationMs) / 8_000L) * AUDIO_OVERHEAD_NUMERATOR / AUDIO_OVERHEAD_DENOMINATOR;
    }

    static BitrateRates computeAdaptiveBitrates(long durationMs, long audioBitrateBps) {
        long safeMs = Math.max(durationMs, 1_000L);
        long safeAudioBps = Math.max(0L, Math.min(audioBitrateBps, MAX_AUDIO_BITRATE_BPS));
        if (safeMs > MAX_SAFE_DURATION_MS) {
            int audio = safeAudioBps > 0L ? (int) MIN_AUDIO_BITRATE_BPS : 0;
            return new BitrateRates(ABSOLUTE_MIN_VIDEO_BITRATE_BPS, audio);
        }
        long budgetBytes = ADAPTIVE_TOTAL_BUDGET_BYTES - CONTAINER_OVERHEAD_BYTES;
        long minVideoBytes = (MIN_VIDEO_BITRATE_BPS * safeMs) / 8_000L;
        if (safeAudioBps > 0L && budgetBytes - estimatedAudioBytes(safeAudioBps, safeMs) < minVideoBytes) {
            long audioBudgetBytes = budgetBytes - minVideoBytes;
            if (audioBudgetBytes <= 0L) {
                safeAudioBps = MIN_AUDIO_BITRATE_BPS;
            } else {
                long reducedBps =
                        (audioBudgetBytes * 8_000L * AUDIO_OVERHEAD_DENOMINATOR) / (safeMs * AUDIO_OVERHEAD_NUMERATOR);
                safeAudioBps = Math.max(MIN_AUDIO_BITRATE_BPS, Math.min(reducedBps, safeAudioBps));
            }
        }
        long videoBudgetBytes = budgetBytes - estimatedAudioBytes(safeAudioBps, safeMs);
        int videoBps;
        if (videoBudgetBytes <= 0L) {
            videoBps = ABSOLUTE_MIN_VIDEO_BITRATE_BPS;
        } else {
            long rawBps = (videoBudgetBytes * 8_000L) / safeMs;
            videoBps = (int) Math.max(ABSOLUTE_MIN_VIDEO_BITRATE_BPS, Math.min(rawBps, (long) MAX_VIDEO_BITRATE_BPS));
        }
        return new BitrateRates(videoBps, (int) safeAudioBps);
    }

    /**
     * Short clips can spend the whole 5.6 MB upload budget on video bitrate
     * (up to 8 Mbps) even when the chosen square target is small. Keep the
     * encoder bitrate reasonable for the output resolution (about 0.25 bits
     * per pixel per frame at 30 fps) so hardware encoders are not asked for an
     * inflated bitrate on a 576x576 or 480x480 output.
     */
    static int capBitrateForSize(int bitrateBps, int size) {
        if (bitrateBps <= 0 || size <= 0) {
            return bitrateBps;
        }
        long bitsPerPixelFrameQuarter = (long) size * size * 30L / 4L;
        int cap = (int) Math.min((long) MAX_VIDEO_BITRATE_BPS, bitsPerPixelFrameQuarter);
        return Math.min(bitrateBps, Math.max(ABSOLUTE_MIN_VIDEO_BITRATE_BPS, cap));
    }

    static int resolveMaxEdgeForBitrate(int bitrateBps) {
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

    private static File sourceFile(String uriString) {
        try {
            Uri uri = Uri.parse(uriString);
            String scheme = uri.getScheme();
            if (scheme == null || scheme.isEmpty() || "file".equalsIgnoreCase(scheme)) {
                String path = uri.getPath();
                return path == null || path.isEmpty() ? null : new File(path);
            }
        } catch (Throwable ignored) {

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

        }
    }

    private static void releaseQuietly(MediaExtractor extractor) {
        try {
            if (extractor != null) {
                extractor.release();
            }
        } catch (Throwable ignored) {

        }
    }

    private static void deleteQuietly(File file) {
        try {
            file.delete();
        } catch (Throwable ignored) {

        }
    }
}
