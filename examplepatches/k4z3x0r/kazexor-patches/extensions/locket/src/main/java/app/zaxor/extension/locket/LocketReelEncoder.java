/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketReelEncoder.java
// Java / Android API 26+ / Hardware MediaCodec (H.264 Surface) + MediaMuxer Boomerang & Photo-to-Video Reel Encoder

package app.zaxor.extension.locket;

import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;
import android.media.MediaMuxer;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.Surface;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Pure Android API 26+ hardware-accelerated H.264 {@link MediaCodec} ({@code Surface} input) +
 * {@link MediaMuxer} video reel encoder (100% Non-Root, zero FFmpeg binary bloat).
 *
 * <p>Supports two creative workflows exporting crisp {@code 720x720} MP4 clips under Locket's
 * 10 MiB limit straight into {@code Movies/Locket}:
 * <ul>
 *   <li><b>Photo-to-Video Slideshow Reel:</b> 2–5 photos with Ken Burns Zoom, Smooth Crossfade,
 *       Polaroid Flip, or Film Flash transitions ({@code 3s / 5s / 8s}).</li>
 *   <li><b>Video Boomerang Loop:</b> extracts up to 24 bounded keyframes from a short clip and
 *       encodes a smooth Forward -&gt; Reverse -&gt; Forward Boomerang loop.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketReelEncoder {

    public static final String STYLE_KEN_BURNS = "ken_burns";
    public static final String STYLE_CROSSFADE = "crossfade";
    public static final String STYLE_POLAROID_FLIP = "polaroid_flip";
    public static final String STYLE_FILM_FLASH = "film_flash";

    public static final String[] MOTION_STYLES = {
            STYLE_KEN_BURNS,
            STYLE_CROSSFADE,
            STYLE_POLAROID_FLIP,
            STYLE_FILM_FLASH,
    };

    private static final int VIDEO_SIZE = 720;
    private static final int FPS = 24;
    private static final int BITRATE_BPS = 3_200_000;
    private static final long TIMEOUT_US = 15_000L;

    public interface ProgressCallback {
        void onProgress(int percent);
    }

    private LocketReelEncoder() {
    }

    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.BOOMERANG_SLIDESHOW)
                && LocketPatchesSettings.isActive(LocketPatchFeature.BOOMERANG_SLIDESHOW);
    }

    public static String normalizeMotionStyle(String raw) {
        if (raw == null) return STYLE_KEN_BURNS;
        String s = raw.trim().toLowerCase(Locale.US);
        for (String m : MOTION_STYLES) {
            if (m.equals(s)) return m;
        }
        return STYLE_KEN_BURNS;
    }

    /** Computes Boomerang frame index sequence: Forward (0..n-1) -> Reverse (n-2..1) -> Forward (0..n-1). */
    public static int[] buildBoomerangSequence(int uniqueFrames, int cycles) {
        if (uniqueFrames <= 0) return new int[0];
        if (uniqueFrames == 1) return new int[]{0};
        int safeCycles = Math.max(1, Math.min(3, cycles));
        List<Integer> seq = new ArrayList<>();
        for (int c = 0; c < safeCycles; c++) {
            for (int i = 0; i < uniqueFrames; i++) seq.add(i);
            for (int i = uniqueFrames - 2; i >= 1; i--) seq.add(i);
        }
        seq.add(0);
        int[] out = new int[seq.size()];
        for (int i = 0; i < seq.size(); i++) out[i] = seq.get(i);
        return out;
    }

    /** Encodes 2–5 bitmaps into a square 720x720 H.264 MP4 slideshow saved to {@code Movies/Locket}. */
    public static String encodeSlideshowReel(
            Context context,
            List<Bitmap> photos,
            String rawStyle,
            int totalDurationSec,
            ProgressCallback cb
    ) throws IOException {
        if (context == null || photos == null || photos.isEmpty()) {
            throw new IOException("No photos selected for reel");
        }
        String style = normalizeMotionStyle(rawStyle);
        int durSec = Math.max(2, Math.min(10, totalDurationSec));
        int totalFrames = durSec * FPS;
        int n = photos.size();
        List<Bitmap> squares = new ArrayList<>(n);
        for (Bitmap b : photos) {
            if (b != null && !b.isRecycled()) {
                squares.add(centerCropSquare(b, VIDEO_SIZE));
            }
        }
        if (squares.isEmpty()) {
            throw new IOException("No readable photos");
        }

        File tmpOut = new File(context.getCacheDir(), "zaxor_reel_" + System.currentTimeMillis() + ".mp4");
        try {
            encodeSurfaceFrames(tmpOut, totalFrames, (canvas, frameIdx) -> {
                float globalT = totalFrames > 1 ? ((float) frameIdx / (totalFrames - 1)) : 0f;
                float segFloat = globalT * squares.size();
                int idx = Math.min(squares.size() - 1, (int) segFloat);
                int nextIdx = Math.min(squares.size() - 1, idx + 1);
                float localT = segFloat - idx;
                renderSlideshowFrame(canvas, squares.get(idx), squares.get(nextIdx), idx != nextIdx, localT, style);
                if (cb != null && (frameIdx % 4 == 0 || frameIdx == totalFrames - 1)) {
                    cb.onProgress(Math.min(99, (frameIdx * 100) / Math.max(1, totalFrames)));
                }
            });
            String saved = exportMp4ToMovies(context, tmpOut, "Locket_Reel_");
            if (cb != null) cb.onProgress(100);
            return saved;
        } finally {
            for (Bitmap sq : squares) {
                if (!sq.isRecycled()) sq.recycle();
            }
            //noinspection ResultOfMethodCallIgnored
            tmpOut.delete();
        }
    }

    /** Extracts keyframes from a short video URI and encodes a smooth Forward->Reverse Boomerang MP4. */
    public static String encodeBoomerangFromVideo(
            Context context,
            Uri videoUri,
            ProgressCallback cb
    ) throws IOException {
        if (context == null || videoUri == null) {
            throw new IOException("Invalid video URI");
        }
        List<Bitmap> frames = new ArrayList<>();
        MediaMetadataRetriever mmr = new MediaMetadataRetriever();
        try {
            mmr.setDataSource(context, videoUri);
            String durStr = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            long durMs = durStr != null ? Long.parseLong(durStr) : 2000L;
            long windowMs = Math.min(Math.max(durMs, 600L), 2400L);
            int sampleCount = 18;
            for (int i = 0; i < sampleCount; i++) {
                long timeUs = (windowMs * 1000L * i) / Math.max(1, sampleCount - 1);
                Bitmap frame = mmr.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST);
                if (frame != null) {
                    Bitmap sq = centerCropSquare(frame, VIDEO_SIZE);
                    if (sq != frame) frame.recycle();
                    frames.add(sq);
                }
                if (cb != null) cb.onProgress((i * 45) / sampleCount);
            }
        } catch (Throwable t) {
            for (Bitmap b : frames) if (!b.isRecycled()) b.recycle();
            throw new IOException("Failed reading video frames: " + t.getMessage(), t);
        } finally {
            try {
                mmr.release();
            } catch (Throwable ignored) {
            }
        }
        if (frames.size() < 2) {
            for (Bitmap b : frames) if (!b.isRecycled()) b.recycle();
            throw new IOException("Video too short for Boomerang");
        }

        int[] sequence = buildBoomerangSequence(frames.size(), 2);
        File tmpOut = new File(context.getCacheDir(), "zaxor_boom_" + System.currentTimeMillis() + ".mp4");
        try {
            final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            encodeSurfaceFrames(tmpOut, sequence.length, (canvas, frameIdx) -> {
                Bitmap b = frames.get(sequence[frameIdx]);
                canvas.drawColor(Color.BLACK);
                canvas.drawBitmap(b, 0f, 0f, p);
                if (cb != null && (frameIdx % 3 == 0 || frameIdx == sequence.length - 1)) {
                    cb.onProgress(45 + Math.min(54, (frameIdx * 55) / Math.max(1, sequence.length)));
                }
            });
            String saved = exportMp4ToMovies(context, tmpOut, "Locket_Boomerang_");
            if (cb != null) cb.onProgress(100);
            return saved;
        } finally {
            for (Bitmap b : frames) if (!b.isRecycled()) b.recycle();
            //noinspection ResultOfMethodCallIgnored
            tmpOut.delete();
        }
    }

    private interface FrameDrawer {
        void draw(Canvas canvas, int frameIndex);
    }

    private static void encodeSurfaceFrames(File outputFile, int totalFrames, FrameDrawer drawer) throws IOException {
        MediaCodec encoder = null;
        MediaMuxer muxer = null;
        Surface inputSurface = null;
        // state = { trackIndex, muxerStarted (0|1), writtenFrames }
        int[] state = new int[]{-1, 0, 0};
        boolean muxerStoppedCleanly = false;
        try {
            MediaFormat format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, VIDEO_SIZE, VIDEO_SIZE);
            format.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);
            format.setInteger(MediaFormat.KEY_BIT_RATE, BITRATE_BPS);
            format.setInteger(MediaFormat.KEY_FRAME_RATE, FPS);
            format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1);

            encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC);
            encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            inputSurface = encoder.createInputSurface();
            encoder.start();

            muxer = new MediaMuxer(outputFile.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();

            for (int f = 0; f < totalFrames; f++) {
                Canvas canvas = inputSurface.lockCanvas(null);
                try {
                    drawer.draw(canvas, f);
                } finally {
                    inputSurface.unlockCanvasAndPost(canvas);
                }
                drainEncoder(encoder, muxer, info, state, false);
            }
            encoder.signalEndOfInputStream();
            drainEncoder(encoder, muxer, info, state, true);

            if (state[1] != 1 || state[2] <= 0) {
                throw new IOException("H.264 encoder produced no output frames");
            }
            muxer.stop();
            muxerStoppedCleanly = true;
        } finally {
            if (inputSurface != null) {
                try { inputSurface.release(); } catch (Throwable ignored) {}
            }
            if (encoder != null) {
                try { encoder.stop(); } catch (Throwable ignored) {}
                try { encoder.release(); } catch (Throwable ignored) {}
            }
            if (muxer != null) {
                if (state[1] == 1 && !muxerStoppedCleanly) {
                    try { muxer.stop(); } catch (Throwable ignored) {}
                }
                try { muxer.release(); } catch (Throwable ignored) {}
            }
        }
    }

    private static void drainEncoder(
            MediaCodec encoder,
            MediaMuxer muxer,
            MediaCodec.BufferInfo info,
            int[] state,
            boolean endOfStream
    ) {
        final long frameStepUs = 1_000_000L / FPS;
        int spinLimit = endOfStream ? 240 : 12;
        for (int spin = 0; spin < spinLimit; spin++) {
            int outIdx = encoder.dequeueOutputBuffer(info, TIMEOUT_US);
            if (outIdx == MediaCodec.INFO_TRY_AGAIN_LATER) {
                if (!endOfStream) break;
            } else if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                if (state[1] == 0) {
                    state[0] = muxer.addTrack(encoder.getOutputFormat());
                    muxer.start();
                    state[1] = 1;
                }
            } else if (outIdx >= 0) {
                ByteBuffer buf = encoder.getOutputBuffer(outIdx);
                if (buf != null && (info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0
                        && info.size > 0 && state[1] == 1 && state[0] >= 0) {
                    // Stamp deterministic strictly monotonic PTS matching FPS so Surface wall-clock
                    // burst pacing never collapses slideshow/boomerang duration.
                    info.presentationTimeUs = (long) state[2] * frameStepUs;
                    buf.position(info.offset);
                    buf.limit(info.offset + info.size);
                    muxer.writeSampleData(state[0], buf, info);
                    state[2]++;
                }
                encoder.releaseOutputBuffer(outIdx, false);
                if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                    break;
                }
            }
        }
    }

    private static void renderSlideshowFrame(
            Canvas canvas,
            Bitmap curr,
            Bitmap next,
            boolean hasNext,
            float localT,
            String style
    ) {
        canvas.drawColor(Color.BLACK);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        float w = VIDEO_SIZE;
        float h = VIDEO_SIZE;

        if (STYLE_POLAROID_FLIP.equals(style)) {
            canvas.drawColor(0xFF141418);
            float pad = w * 0.08f;
            float angle = hasNext && localT > 0.72f ? ((localT - 0.72f) / 0.28f) * 14f : 0f;
            canvas.save();
            canvas.rotate(angle, w * 0.5f, h * 0.5f);
            Paint card = new Paint(Paint.ANTI_ALIAS_FLAG);
            card.setColor(0xFFFAF8F2);
            canvas.drawRoundRect(new RectF(pad, pad * 0.8f, w - pad, h - pad * 0.7f), 16f, 16f, card);
            canvas.drawBitmap(curr, null, new RectF(pad + 18f, pad * 0.8f + 18f, w - pad - 18f, h - pad * 1.9f), p);
            canvas.restore();
            return;
        }

        // Ken Burns zoom factor
        float scale = STYLE_KEN_BURNS.equals(style) ? (1.0f + 0.14f * localT) : 1.0f;
        drawScaledCentered(canvas, curr, scale, 255, p);

        if (hasNext && localT > 0.76f) {
            float fade = (localT - 0.76f) / 0.24f;
            if (STYLE_FILM_FLASH.equals(style)) {
                int flashAlpha = Math.max(0, Math.min(255, (int) Math.round(Math.sin(fade * Math.PI) * 215.0)));
                if (fade > 0.5f) {
                    drawScaledCentered(canvas, next, 1.0f, 255, p);
                }
                canvas.drawColor(Color.argb(flashAlpha, 255, 244, 214));
            } else {
                drawScaledCentered(canvas, next, 1.0f, Math.round(fade * 255f), p);
            }
        }
    }

    private static void drawScaledCentered(Canvas canvas, Bitmap bmp, float scale, int alpha, Paint paint) {
        paint.setAlpha(Math.max(0, Math.min(255, alpha)));
        float halfW = (VIDEO_SIZE * scale) * 0.5f;
        float halfH = (VIDEO_SIZE * scale) * 0.5f;
        float cx = VIDEO_SIZE * 0.5f;
        float cy = VIDEO_SIZE * 0.5f;
        canvas.drawBitmap(bmp, null, new RectF(cx - halfW, cy - halfH, cx + halfW, cy + halfH), paint);
        paint.setAlpha(255);
    }

    private static Bitmap centerCropSquare(Bitmap src, int targetPx) {
        int sw = src.getWidth();
        int sh = src.getHeight();
        int side = Math.min(sw, sh);
        int left = (sw - side) / 2;
        int top = (sh - side) / 2;
        Bitmap out = Bitmap.createBitmap(targetPx, targetPx, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        c.drawBitmap(src, new Rect(left, top, left + side, top + side), new Rect(0, 0, targetPx, targetPx), p);
        return out;
    }

    static String exportMp4ToMovies(Context context, File sourceMp4, String prefix) throws IOException {
        String fileName = prefix + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".mp4";
        if (Build.VERSION.SDK_INT >= 29) {
            String[] dirs = {Environment.DIRECTORY_MOVIES + "/Locket", Environment.DIRECTORY_DCIM + "/Locket"};
            IOException lastErr = null;
            for (String rel : dirs) {
                Uri uri = null;
                try {
                    ContentValues cv = new ContentValues();
                    cv.put(MediaStore.Video.Media.DISPLAY_NAME, fileName);
                    cv.put(MediaStore.Video.Media.MIME_TYPE, "video/mp4");
                    cv.put(MediaStore.Video.Media.RELATIVE_PATH, rel);
                    cv.put(MediaStore.Video.Media.IS_PENDING, 1);
                    uri = context.getContentResolver().insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, cv);
                    if (uri == null) continue;
                    try (FileInputStream in = new FileInputStream(sourceMp4);
                         OutputStream out = context.getContentResolver().openOutputStream(uri)) {
                        if (out == null) throw new IOException("Null output stream");
                        byte[] buf = new byte[32768];
                        int n;
                        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                    }
                    ContentValues done = new ContentValues();
                    done.put(MediaStore.Video.Media.IS_PENDING, 0);
                    context.getContentResolver().update(uri, done, null, null);
                    return rel + "/" + fileName;
                } catch (Throwable t) {
                    if (uri != null) {
                        try { context.getContentResolver().delete(uri, null, null); } catch (Throwable ignored) {}
                    }
                    lastErr = t instanceof IOException ? (IOException) t : new IOException(t.getMessage(), t);
                }
            }
            throw lastErr != null ? lastErr : new IOException("MediaStore video insert failed");
        }
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "Locket");
        if (!dir.exists() && !dir.mkdirs()) {
            dir = new File(context.getFilesDir(), "zaxor_exports");
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        File dest = new File(dir, fileName);
        try (FileInputStream in = new FileInputStream(sourceMp4);
             java.io.FileOutputStream out = new java.io.FileOutputStream(dest)) {
            byte[] buf = new byte[32768];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        }
        return dest.getAbsolutePath();
    }
}
