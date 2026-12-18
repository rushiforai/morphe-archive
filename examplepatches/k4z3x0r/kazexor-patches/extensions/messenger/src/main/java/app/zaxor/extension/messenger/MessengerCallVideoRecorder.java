/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerCallVideoRecorder.java
// Java / Android API 26+ / Clean-Room Non-Root Messenger Call Video + Audio (.mp4) Recorder (Refs #209)

package app.zaxor.extension.messenger;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.DisplayMetrics;
import android.view.PixelCopy;
import android.view.Surface;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Clean-room 100% Non-Root video + audio call screen recorder for Messenger Aurora (#209).
 *
 * <p>Captures the live Messenger call {@link Window} via {@link PixelCopy} (API 26+) without
 * requiring {@code MediaProjection} consent dialogs or root, encodes frames into H.264
 * ({@code video/avc}) via {@link MediaCodec}, and muxes the captured dual-track WebRTC PCM audio
 * (encoded to AAC {@code audio/mp4a-latm}) into a standard {@code .mp4} saved to
 * {@code Movies/MessengerAurora/}.
 */
public final class MessengerCallVideoRecorder {

    private static final int MAX_DIM_PX = 1280;
    private static final int TARGET_FPS = 24;
    private static final long FRAME_INTERVAL_MS = 1000L / TARGET_FPS;
    private static final int VIDEO_BITRATE = 5_000_000;
    private static final int AUDIO_BITRATE = 192_000;

    private static final Object LOCK = new Object();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicBoolean ACTIVE = new AtomicBoolean(false);
    private static final AtomicBoolean FRAME_IN_FLIGHT = new AtomicBoolean(false);

    private static HandlerThread captureThread;
    private static Handler captureHandler;
    private static HandlerThread pixelCopyCallbackThread;
    private static Handler pixelCopyCallbackHandler;
    private static MediaCodec videoEncoder;
    private static Surface inputSurface;
    private static MediaMuxer videoMuxer;
    private static int videoTrackIndex = -1;
    private static boolean videoMuxerStarted;
    private static File tempVideoFile;
    private static Bitmap captureBitmap;
    private static WeakReference<Activity> targetActivityRef = new WeakReference<>(null);
    private static int encWidth;
    private static int encHeight;
    private static long startNs;
    private static long frameCount;
    private static int pixelCopyFailCount;
    private static boolean preferViewDrawFallback;
    private static boolean loggedCanvasError;
    private static volatile String lastErrorReason;
    private static Runnable frameTicker;

    private MessengerCallVideoRecorder() {}

    public static boolean isActive() {
        return ACTIVE.get();
    }

    public static String getLastErrorReason() {
        return lastErrorReason;
    }

    public static long getLastFrameCount() {
        synchronized (LOCK) {
            return frameCount;
        }
    }

    /** Computes an H.264-aligned (multiple of 16) scaled frame size capped at {@value #MAX_DIM_PX}px. */
    public static int[] computeAlignedDimensions(int rawWidth, int rawHeight) {
        int w = Math.max(16, rawWidth);
        int h = Math.max(16, rawHeight);
        int maxSide = Math.max(w, h);
        if (maxSide > MAX_DIM_PX) {
            float scale = (float) MAX_DIM_PX / (float) maxSide;
            w = Math.max(16, Math.round(w * scale));
            h = Math.max(16, Math.round(h * scale));
        }
        w = Math.max(16, (w / 16) * 16);
        h = Math.max(16, (h / 16) * 16);
        return new int[] { w, h };
    }

    /** Starts capturing the active Messenger call window into a temporary H.264 .mp4 file. */
    public static boolean start(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            lastErrorReason = "activity_unavailable";
            MessengerLogger.w("MessengerCallVideoRecorder.start skipped: activity unavailable");
            return false;
        }
        Window window = activity.getWindow();
        View decor = window != null ? window.getDecorView() : null;
        int rawW = decor != null ? decor.getWidth() : 0;
        int rawH = decor != null ? decor.getHeight() : 0;
        if (rawW < 32 || rawH < 32) {
            DisplayMetrics dm = activity.getResources() != null ? activity.getResources().getDisplayMetrics() : null;
            if (dm != null && dm.widthPixels >= 32 && dm.heightPixels >= 32) {
                rawW = dm.widthPixels;
                rawH = dm.heightPixels;
            } else {
                lastErrorReason = "decor_size_zero";
                MessengerLogger.w("MessengerCallVideoRecorder.start skipped: invalid viewport " + rawW + "x" + rawH);
                return false;
            }
        }
        if (!ACTIVE.compareAndSet(false, true)) return true;

        synchronized (LOCK) {
            try {
                lastErrorReason = null;
                pixelCopyFailCount = 0;
                preferViewDrawFallback = false;
                loggedCanvasError = false;
                targetActivityRef = new WeakReference<>(activity);

                int[] dims = computeAlignedDimensions(rawW, rawH);
                encWidth = dims[0];
                encHeight = dims[1];

                File cacheDir = activity.getApplicationContext().getCacheDir();
                tempVideoFile = new File(cacheDir, "zaxor_call_vid_" + System.currentTimeMillis() + ".mp4");

                MediaFormat format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, encWidth, encHeight);
                format.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);
                format.setInteger(MediaFormat.KEY_BIT_RATE, VIDEO_BITRATE);
                format.setInteger(MediaFormat.KEY_FRAME_RATE, TARGET_FPS);
                format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1);

                videoEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC);
                videoEncoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
                inputSurface = videoEncoder.createInputSurface();
                videoEncoder.start();

                videoMuxer = new MediaMuxer(tempVideoFile.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
                videoTrackIndex = -1;
                videoMuxerStarted = false;
                frameCount = 0L;
                startNs = System.nanoTime();
                captureBitmap = Bitmap.createBitmap(encWidth, encHeight, Bitmap.Config.ARGB_8888);

                captureThread = new HandlerThread("zaxor-msg-call-vid");
                captureThread.start();
                captureHandler = new Handler(captureThread.getLooper());
                pixelCopyCallbackThread = new HandlerThread("zaxor-msg-call-pxcb");
                pixelCopyCallbackThread.start();
                pixelCopyCallbackHandler = new Handler(pixelCopyCallbackThread.getLooper());
                FRAME_IN_FLIGHT.set(false);

                frameTicker = new Runnable() {
                    @Override
                    public void run() {
                        if (!ACTIVE.get()) return;
                        requestNextFrame();
                        Handler h = captureHandler;
                        if (h != null && ACTIVE.get()) {
                            h.postDelayed(this, FRAME_INTERVAL_MS);
                        }
                    }
                };
                captureHandler.post(frameTicker);
                MessengerLogger.i("MessengerCallVideoRecorder started (" + encWidth + "x" + encHeight + " @" + TARGET_FPS + "fps)");
                return true;
            } catch (Throwable t) {
                lastErrorReason = "start_exception:" + t.getClass().getSimpleName();
                MessengerLogger.e("MessengerCallVideoRecorder.start failed", t);
                ACTIVE.set(false);
                cleanupLocked(true);
                return false;
            }
        }
    }

    private static Activity resolveCaptureActivity() {
        Activity act = MessengerRuntime.getCurrentActivity();
        if (act != null && !act.isFinishing() && !act.isDestroyed()) {
            return act;
        }
        Activity fallback = targetActivityRef.get();
        if (fallback != null && !fallback.isFinishing() && !fallback.isDestroyed()) {
            return fallback;
        }
        return null;
    }

    private static void requestNextFrame() {
        if (!ACTIVE.get() || !FRAME_IN_FLIGHT.compareAndSet(false, true)) return;
        final Activity act = resolveCaptureActivity();
        if (act == null) {
            FRAME_IN_FLIGHT.set(false);
            return;
        }
        final Window win = act.getWindow();
        final Handler h = captureHandler;
        final Bitmap bmp = captureBitmap;
        if (win == null || h == null || bmp == null || bmp.isRecycled()) {
            FRAME_IN_FLIGHT.set(false);
            return;
        }
        if (preferViewDrawFallback) {
            captureViaViewDrawFallback(win, bmp);
            return;
        }
        // Issue #235: WebRTC remote video renders on its own SurfaceView hardware layer, which
        // Window-level PixelCopy leaves black. Composite all visible SurfaceViews + TextureViews
        // in z-order (remote full-screen first, PiP camera on top) when SurfaceViews are present.
        final View decor = win.getDecorView();
        if (decor != null && decor.getWidth() > 0 && decor.getHeight() > 0) {
            final List<SurfaceView> surfaceViews = new ArrayList<>();
            final List<TextureView> textureViews = new ArrayList<>();
            collectVideoViews(decor, surfaceViews, textureViews);
            if (!surfaceViews.isEmpty()) {
                Handler cbHandler = pixelCopyCallbackHandler != null ? pixelCopyCallbackHandler : h;
                captureCompositeSurfaceViews(win, decor, surfaceViews, textureViews, bmp, cbHandler);
                return;
            }
        }
        try {
            PixelCopy.request(win, bmp, copyResult -> {
                try {
                    if (copyResult == PixelCopy.SUCCESS && ACTIVE.get()) {
                        pixelCopyFailCount = 0;
                        encodeBitmapFrame(bmp);
                        FRAME_IN_FLIGHT.set(false);
                    } else if (ACTIVE.get()) {
                        pixelCopyFailCount++;
                        if (pixelCopyFailCount == 1) {
                            lastErrorReason = "pixelcopy_result_" + copyResult;
                            MessengerLogger.w("MessengerCallVideoRecorder: PixelCopy returned " + copyResult
                                    + "; falling back to View.draw()");
                        }
                        if (pixelCopyFailCount >= 3) {
                            preferViewDrawFallback = true;
                        }
                        captureViaViewDrawFallback(win, bmp);
                    } else {
                        FRAME_IN_FLIGHT.set(false);
                    }
                } catch (Throwable t) {
                    lastErrorReason = "pixelcopy_cb:" + t.getClass().getSimpleName();
                    FRAME_IN_FLIGHT.set(false);
                }
            }, h);
        } catch (Throwable t) {
            pixelCopyFailCount++;
            if (pixelCopyFailCount == 1) {
                lastErrorReason = "pixelcopy_throw:" + t.getClass().getSimpleName();
                MessengerLogger.w("MessengerCallVideoRecorder: PixelCopy threw " + t.getMessage()
                        + "; falling back to View.draw()");
            }
            if (pixelCopyFailCount >= 3) {
                preferViewDrawFallback = true;
            }
            captureViaViewDrawFallback(win, bmp);
        }
    }

    private static void collectVideoViews(View node, List<SurfaceView> svs, List<TextureView> tvs) {
        if (node == null || !node.isShown() || node.getWidth() < 16 || node.getHeight() < 16) return;
        if (node instanceof SurfaceView) {
            SurfaceView sv = (SurfaceView) node;
            try {
                Surface s = sv.getHolder() != null ? sv.getHolder().getSurface() : null;
                if (s != null && s.isValid()) {
                    svs.add(sv);
                }
            } catch (Throwable ignored) {}
            return;
        }
        if (node instanceof TextureView) {
            TextureView tv = (TextureView) node;
            if (tv.isAvailable()) {
                tvs.add(tv);
            }
            return;
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                collectVideoViews(vg.getChildAt(i), svs, tvs);
            }
        }
    }

    /**
     * Composites remote + local WebRTC SurfaceViews and TextureViews onto {@code outBmp} at their
     * exact window coordinates (largest/remote SurfaceView first, smaller PiP camera on top) so
     * the remote caller is never recorded as a black screen (#235).
     */
    private static void captureCompositeSurfaceViews(
            final Window win,
            final View decor,
            final List<SurfaceView> surfaceViews,
            final List<TextureView> textureViews,
            final Bitmap outBmp,
            final Handler cbHandler
    ) {
        boolean handedOffFallback = false;
        try {
            final int decorW = Math.max(1, decor.getWidth());
            final int decorH = Math.max(1, decor.getHeight());
            final float scaleX = (float) outBmp.getWidth() / (float) decorW;
            final float scaleY = (float) outBmp.getHeight() / (float) decorH;

            // Sort largest area first so full-screen remote video is drawn before smaller local PiP.
            Collections.sort(surfaceViews, (a, b) -> {
                long areaA = (long) a.getWidth() * a.getHeight();
                long areaB = (long) b.getWidth() * b.getHeight();
                return Long.compare(areaB, areaA);
            });

            Canvas canvas = new Canvas(outBmp);
            canvas.drawColor(Color.BLACK);
            Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
            int[] loc = new int[2];
            int copiedCount = 0;

            for (SurfaceView sv : surfaceViews) {
                if (!ACTIVE.get()) break;
                int vw = sv.getWidth();
                int vh = sv.getHeight();
                int dstW = Math.max(16, Math.round(vw * scaleX));
                int dstH = Math.max(16, Math.round(vh * scaleY));
                sv.getLocationInWindow(loc);
                int dstX = Math.round(loc[0] * scaleX);
                int dstY = Math.round(loc[1] * scaleY);
                Bitmap svBmp = null;
                try {
                    svBmp = Bitmap.createBitmap(dstW, dstH, Bitmap.Config.ARGB_8888);
                    final CountDownLatch latch = new CountDownLatch(1);
                    final AtomicBoolean ok = new AtomicBoolean(false);
                    // Deliver PixelCopy callback on dedicated cbHandler (never captureHandler) so latch.await never deadlocks!
                    PixelCopy.request(sv, svBmp, res -> {
                        if (res == PixelCopy.SUCCESS) ok.set(true);
                        latch.countDown();
                    }, cbHandler);
                    if (latch.await(90L, TimeUnit.MILLISECONDS) && ok.get()) {
                        canvas.drawBitmap(svBmp, dstX, dstY, paint);
                        copiedCount++;
                    }
                } catch (Throwable ignored) {
                } finally {
                    if (svBmp != null && !svBmp.isRecycled()) {
                        svBmp.recycle();
                    }
                }
            }

            // Overlay any TextureView (e.g., local camera PiP) at its exact window bounds.
            final int[] textureCopied = new int[1];
            if (!textureViews.isEmpty() && ACTIVE.get()) {
                final CountDownLatch tvLatch = new CountDownLatch(1);
                MAIN.post(() -> {
                    try {
                        int[] tLoc = new int[2];
                        for (TextureView tv : textureViews) {
                            if (!tv.isShown() || !tv.isAvailable()) continue;
                            int dstW = Math.max(16, Math.round(tv.getWidth() * scaleX));
                            int dstH = Math.max(16, Math.round(tv.getHeight() * scaleY));
                            Bitmap tBmp = tv.getBitmap(dstW, dstH);
                            if (tBmp != null) {
                                tv.getLocationInWindow(tLoc);
                                canvas.drawBitmap(tBmp, Math.round(tLoc[0] * scaleX), Math.round(tLoc[1] * scaleY), paint);
                                tBmp.recycle();
                                textureCopied[0]++;
                            }
                        }
                    } catch (Throwable ignored) {
                    } finally {
                        tvLatch.countDown();
                    }
                });
                tvLatch.await(80L, TimeUnit.MILLISECONDS);
            }

            if ((copiedCount > 0 || textureCopied[0] > 0) && ACTIVE.get()) {
                pixelCopyFailCount = 0;
                encodeBitmapFrame(outBmp);
            } else if (ACTIVE.get() && win != null) {
                // Fallback to window-level PixelCopy if SurfaceView layers were momentarily detached
                handedOffFallback = true;
                PixelCopy.request(win, outBmp, copyResult -> {
                    try {
                        if (copyResult == PixelCopy.SUCCESS && ACTIVE.get()) {
                            encodeBitmapFrame(outBmp);
                        }
                    } finally {
                        FRAME_IN_FLIGHT.set(false);
                    }
                }, cbHandler);
            }
        } catch (Throwable t) {
            lastErrorReason = "composite_sv:" + t.getClass().getSimpleName();
        } finally {
            if (!handedOffFallback) {
                FRAME_IN_FLIGHT.set(false);
            }
        }
    }

    private static void captureViaViewDrawFallback(final Window win, final Bitmap bmp) {
        final View decor = win.getDecorView();
        if (decor == null) {
            FRAME_IN_FLIGHT.set(false);
            return;
        }
        final CountDownLatch latch = new CountDownLatch(1);
        final AtomicBoolean drawn = new AtomicBoolean(false);
        MAIN.post(() -> {
            try {
                if (ACTIVE.get() && !bmp.isRecycled() && decor.getWidth() > 0 && decor.getHeight() > 0) {
                    Canvas c = new Canvas(bmp);
                    c.drawColor(Color.BLACK);
                    float sx = (float) bmp.getWidth() / (float) decor.getWidth();
                    float sy = (float) bmp.getHeight() / (float) decor.getHeight();
                    c.scale(sx, sy);
                    decor.draw(c);
                    drawn.set(true);
                }
            } catch (Throwable t) {
                lastErrorReason = "view_draw:" + t.getClass().getSimpleName();
            } finally {
                latch.countDown();
            }
        });
        try {
            if (latch.await(150L, TimeUnit.MILLISECONDS) && drawn.get() && ACTIVE.get()) {
                encodeBitmapFrame(bmp);
            }
        } catch (Throwable ignored) {
        } finally {
            FRAME_IN_FLIGHT.set(false);
        }
    }

    private static void encodeBitmapFrame(Bitmap bmp) {
        synchronized (LOCK) {
            if (!ACTIVE.get() || inputSurface == null || videoEncoder == null || bmp == null || bmp.isRecycled()) {
                return;
            }
            Canvas canvas = null;
            try {
                try {
                    canvas = inputSurface.lockHardwareCanvas();
                } catch (Throwable hwErr) {
                    canvas = inputSurface.lockCanvas(null);
                }
                if (canvas != null) {
                    canvas.drawColor(Color.BLACK);
                    Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
                    canvas.drawBitmap(bmp, null, new Rect(0, 0, encWidth, encHeight), p);
                    frameCount++;
                }
            } catch (Throwable t) {
                if (!loggedCanvasError) {
                    loggedCanvasError = true;
                    lastErrorReason = "surface_canvas:" + t.getClass().getSimpleName();
                    MessengerLogger.w("MessengerCallVideoRecorder: surface canvas failed: " + t.getMessage());
                }
            } finally {
                if (canvas != null) {
                    try {
                        inputSurface.unlockCanvasAndPost(canvas);
                    } catch (Throwable ignored) {}
                }
            }
            drainVideoEncoderLocked(false);
        }
    }

    private static void drainVideoEncoderLocked(boolean endOfStream) {
        if (videoEncoder == null || videoMuxer == null) return;
        if (endOfStream) {
            try {
                videoEncoder.signalEndOfInputStream();
            } catch (Throwable ignored) {}
        }
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        long timeoutUs = endOfStream ? 10_000L : 0L;
        int maxLoops = endOfStream ? 120 : 64;
        int tryAgainStreak = 0;
        for (int loops = 0; loops < maxLoops; loops++) {
            int idx = videoEncoder.dequeueOutputBuffer(info, timeoutUs);
            if (idx == MediaCodec.INFO_TRY_AGAIN_LATER) {
                if (!endOfStream) break;
                if (++tryAgainStreak > 40) break;
            } else if (idx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                tryAgainStreak = 0;
                if (!videoMuxerStarted) {
                    videoTrackIndex = videoMuxer.addTrack(videoEncoder.getOutputFormat());
                    videoMuxer.start();
                    videoMuxerStarted = true;
                }
            } else if (idx >= 0) {
                tryAgainStreak = 0;
                ByteBuffer out = videoEncoder.getOutputBuffer(idx);
                if (out != null && (info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && info.size > 0 && videoMuxerStarted) {
                    out.position(info.offset);
                    out.limit(info.offset + info.size);
                    videoMuxer.writeSampleData(videoTrackIndex, out, info);
                }
                videoEncoder.releaseOutputBuffer(idx, false);
                if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                    break;
                }
            }
        }
    }

    /**
     * Stops video capture and returns the temporary H.264 video-only {@code .mp4} file,
     * or {@code null} if no frames were recorded.
     */
    public static File stopAndDetachVideoFile() {
        if (!ACTIVE.compareAndSet(true, false)) return null;
        synchronized (LOCK) {
            try {
                if (captureHandler != null && frameTicker != null) {
                    captureHandler.removeCallbacks(frameTicker);
                }
                if (frameCount > 0) {
                    drainVideoEncoderLocked(true);
                }
            } catch (Throwable t) {
                MessengerLogger.w("MessengerCallVideoRecorder: stop drain warning: " + t.getMessage());
            }
            File candidate = (frameCount > 0 && videoMuxerStarted && tempVideoFile != null && tempVideoFile.isFile())
                    ? tempVideoFile : null;
            if (candidate == null) {
                MessengerLogger.w("MessengerCallVideoRecorder: stopped with no video output (frames="
                        + frameCount + ", muxerStarted=" + videoMuxerStarted
                        + ", lastError=" + lastErrorReason + ")");
            }
            tempVideoFile = null;
            cleanupLocked(candidate == null);
            if (candidate != null && (!candidate.isFile() || candidate.length() == 0L)) {
                //noinspection ResultOfMethodCallIgnored
                candidate.delete();
                return null;
            }
            return candidate;
        }
    }

    private static void cleanupLocked(boolean deleteTemp) {
        try {
            if (videoMuxer != null) {
                if (videoMuxerStarted) {
                    try { videoMuxer.stop(); } catch (Throwable ignored) {}
                }
                try { videoMuxer.release(); } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
        videoMuxer = null;
        videoMuxerStarted = false;
        videoTrackIndex = -1;

        try {
            if (videoEncoder != null) {
                try { videoEncoder.stop(); } catch (Throwable ignored) {}
                try { videoEncoder.release(); } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
        videoEncoder = null;

        try {
            if (inputSurface != null) inputSurface.release();
        } catch (Throwable ignored) {}
        inputSurface = null;

        try {
            if (captureBitmap != null && !captureBitmap.isRecycled()) captureBitmap.recycle();
        } catch (Throwable ignored) {}
        captureBitmap = null;

        if (captureThread != null) {
            try { captureThread.quitSafely(); } catch (Throwable ignored) {}
            captureThread = null;
        }
        captureHandler = null;
        if (pixelCopyCallbackThread != null) {
            try { pixelCopyCallbackThread.quitSafely(); } catch (Throwable ignored) {}
            pixelCopyCallbackThread = null;
        }
        pixelCopyCallbackHandler = null;
        frameTicker = null;
        FRAME_IN_FLIGHT.set(false);

        if (deleteTemp && tempVideoFile != null) {
            //noinspection ResultOfMethodCallIgnored
            tempVideoFile.delete();
            tempVideoFile = null;
        }
    }

    /**
     * Muxes the recorded H.264 video file with the captured dual-track WebRTC PCM audio (encoded to
     * AAC) and saves the resulting {@code .mp4} to {@code Movies/MessengerAurora/}.
     */
    private static final int[] STANDARD_WEBRTC_RATES = { 8000, 16000, 24000, 32000, 44100, 48000 };

    /**
     * Issue #235: Infers the true PCM16-mono sample rate from captured byte count and elapsed
     * recording duration so a 16kHz/24kHz mic track is never mis-encoded at 48kHz (which played
     * twice as fast for the first half followed by silence).
     */
    public static int inferSampleRateFromBytesAndDuration(long pcmBytes, long elapsedMs, int fallbackRate) {
        int safeFallback = fallbackRate >= 8000 && fallbackRate <= 48000 ? fallbackRate : 48000;
        if (pcmBytes <= 0L || elapsedMs < 1000L) return safeFallback;
        double observedHz = (pcmBytes / 2.0) / (elapsedMs / 1000.0);
        if (observedHz < 6000.0 || observedHz > 60000.0) return safeFallback;
        int best = safeFallback;
        double bestRelDiff = Double.MAX_VALUE;
        for (int candidate : STANDARD_WEBRTC_RATES) {
            double relDiff = Math.abs(observedHz - candidate) / (double) candidate;
            if (relDiff < bestRelDiff) {
                bestRelDiff = relDiff;
                best = candidate;
            }
        }
        return bestRelDiff <= 0.25 ? best : safeFallback;
    }

    /** Linearly resamples a 16-bit little-endian mono PCM file from {@code srcRate} to {@code dstRate}. */
    static boolean resamplePcm16MonoFile(File srcFile, int srcRate, File dstFile, int dstRate) {
        if (srcFile == null || !srcFile.isFile() || dstFile == null || srcRate <= 0 || dstRate <= 0) return false;
        long totalSrcSamples = srcFile.length() / 2L;
        if (totalSrcSamples <= 1L) return false;
        try (InputStream in = new BufferedInputStream(new FileInputStream(srcFile), 32768);
             OutputStream out = new java.io.BufferedOutputStream(new FileOutputStream(dstFile), 32768)) {
            int srcCount = (int) Math.min(totalSrcSamples, 32_000_000L);
            short[] src = new short[srcCount];
            byte[] raw = new byte[8192];
            int idx = 0;
            while (idx < srcCount) {
                int toRead = Math.min(raw.length, (srcCount - idx) * 2);
                int r = in.read(raw, 0, toRead);
                if (r <= 1) break;
                int pairs = r / 2;
                for (int i = 0; i < pairs && idx < srcCount; i++) {
                    src[idx++] = (short) ((raw[i * 2] & 0xFF) | ((raw[i * 2 + 1] & 0xFF) << 8));
                }
            }
            if (idx <= 1) return false;
            long dstCount = Math.max(1L, Math.round((double) idx * (double) dstRate / (double) srcRate));
            double ratio = (double) srcRate / (double) dstRate;
            byte[] outChunk = new byte[8192];
            int oPos = 0;
            for (long d = 0; d < dstCount; d++) {
                double sPos = d * ratio;
                int s0 = (int) sPos;
                if (s0 >= idx - 1) s0 = idx - 2;
                double frac = sPos - s0;
                if (frac < 0.0) frac = 0.0;
                else if (frac > 1.0) frac = 1.0;
                int interp = (int) Math.round(src[s0] * (1.0 - frac) + src[s0 + 1] * frac);
                if (interp > 32767) interp = 32767;
                else if (interp < -32768) interp = -32768;
                outChunk[oPos++] = (byte) (interp & 0xFF);
                outChunk[oPos++] = (byte) ((interp >> 8) & 0xFF);
                if (oPos >= outChunk.length) {
                    out.write(outChunk, 0, oPos);
                    oPos = 0;
                }
            }
            if (oPos > 0) out.write(outChunk, 0, oPos);
            out.flush();
            return true;
        } catch (Throwable t) {
            MessengerLogger.w("resamplePcm16MonoFile failed: " + t.getMessage());
            return false;
        }
    }

    public static boolean muxAndSaveMp4NonRoot(
            Context ctx,
            String displayName,
            File videoOnlyMp4,
            File farPcm,
            File nearPcm,
            int sampleRate,
            boolean stereo
    ) {
        return muxAndSaveMp4NonRoot(ctx, displayName, videoOnlyMp4, farPcm, nearPcm, sampleRate, sampleRate, stereo);
    }

    public static boolean muxAndSaveMp4NonRoot(
            Context ctx,
            String displayName,
            File videoOnlyMp4,
            File farPcm,
            File nearPcm,
            int farSampleRate,
            int nearSampleRate,
            boolean stereo
    ) {
        if (ctx == null || videoOnlyMp4 == null || !videoOnlyMp4.isFile() || videoOnlyMp4.length() == 0) {
            return false;
        }
        File aacFile = null;
        File muxedOut = null;
        File resampledFar = null;
        File resampledNear = null;
        try {
            boolean hasFar = farPcm != null && farPcm.isFile() && farPcm.length() > 0;
            boolean hasNear = nearPcm != null && nearPcm.isFile() && nearPcm.length() > 0;
            boolean hasAudio = hasFar || hasNear;
            int outRate = (hasFar && hasNear)
                    ? Math.max(farSampleRate, nearSampleRate)
                    : (hasNear ? nearSampleRate : farSampleRate);
            if (outRate < 8000 || outRate > 48000) outRate = 48000;

            File effectiveFar = farPcm;
            File effectiveNear = nearPcm;
            if (hasFar && farSampleRate > 0 && farSampleRate != outRate) {
                resampledFar = new File(ctx.getCacheDir(), "zaxor_call_far_rs_" + System.currentTimeMillis() + ".pcm");
                if (resamplePcm16MonoFile(farPcm, farSampleRate, resampledFar, outRate)) {
                    effectiveFar = resampledFar;
                }
            }
            if (hasNear && nearSampleRate > 0 && nearSampleRate != outRate) {
                resampledNear = new File(ctx.getCacheDir(), "zaxor_call_near_rs_" + System.currentTimeMillis() + ".pcm");
                if (resamplePcm16MonoFile(nearPcm, nearSampleRate, resampledNear, outRate)) {
                    effectiveNear = resampledNear;
                }
            }
            if (hasAudio) {
                aacFile = new File(ctx.getCacheDir(), "zaxor_call_aac_" + System.currentTimeMillis() + ".m4a");
                // Only use dual-channel stereo when BOTH far and near tracks captured audio;
                // if only one side is present, mix to mono so both earbuds hear it at 1.0x speed.
                boolean effectiveStereo = stereo && hasFar && hasNear;
                if (!encodePcmToM4a(effectiveFar, effectiveNear, outRate, effectiveStereo, aacFile)) {
                    //noinspection ResultOfMethodCallIgnored
                    aacFile.delete();
                    aacFile = null;
                }
            }
            muxedOut = new File(ctx.getCacheDir(), "zaxor_call_mux_" + System.currentTimeMillis() + ".mp4");
            File finalSource = (aacFile != null && aacFile.isFile() && aacFile.length() > 0
                    && muxVideoAndAudio(videoOnlyMp4, aacFile, muxedOut))
                    ? muxedOut
                    : videoOnlyMp4;
            return publishMp4ToMovies(ctx, displayName, finalSource);
        } catch (Throwable t) {
            MessengerLogger.e("muxAndSaveMp4NonRoot failed", t);
            return false;
        } finally {
            if (resampledFar != null) { //noinspection ResultOfMethodCallIgnored
                resampledFar.delete();
            }
            if (resampledNear != null) { //noinspection ResultOfMethodCallIgnored
                resampledNear.delete();
            }
            if (aacFile != null) { //noinspection ResultOfMethodCallIgnored
                aacFile.delete();
            }
            if (muxedOut != null) { //noinspection ResultOfMethodCallIgnored
                muxedOut.delete();
            }
        }
    }

    private static boolean encodePcmToM4a(File farFile, File nearFile, int sampleRate, boolean stereo, File outM4a) {
        int channels = stereo ? 2 : 1;
        MediaCodec aac = null;
        MediaMuxer muxer = null;
        InputStream farIn = null;
        InputStream nearIn = null;
        try {
            MediaFormat fmt = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, sampleRate, channels);
            fmt.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC);
            fmt.setInteger(MediaFormat.KEY_BIT_RATE, AUDIO_BITRATE);
            fmt.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384);

            aac = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC);
            aac.configure(fmt, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            aac.start();

            muxer = new MediaMuxer(outM4a.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            int trackIdx = -1;
            boolean started = false;

            farIn = (farFile != null && farFile.isFile()) ? new BufferedInputStream(new FileInputStream(farFile), 32768) : null;
            nearIn = (nearFile != null && nearFile.isFile()) ? new BufferedInputStream(new FileInputStream(nearFile), 32768) : null;
            long farLen = (farFile != null && farFile.isFile()) ? farFile.length() : 0L;
            long nearLen = (nearFile != null && nearFile.isFile()) ? nearFile.length() : 0L;
            long maxBytes = Math.max(farLen, nearLen) & ~1L;
            if (maxBytes <= 0L) return false;

            // Issue #235: Use 2048-byte (1024-sample) mono chunks so stereo output (4096 bytes) never
            // overflows hardware AAC MediaCodec input buffers (which caused choppy/intermittent audio).
            byte[] fBuf = new byte[2048];
            byte[] nBuf = new byte[2048];
            byte[] mixBuf = new byte[stereo ? 4096 : 2048];
            int frameBytes = channels * 2;
            long processed = 0L;
            long totalSamples = 0L;
            boolean inputDone = false;
            boolean outputDone = false;
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();

            while (!outputDone) {
                if (!inputDone) {
                    int inIdx = aac.dequeueInputBuffer(10_000L);
                    if (inIdx >= 0) {
                        ByteBuffer inBuf = aac.getInputBuffer(inIdx);
                        if (processed >= maxBytes || inBuf == null) {
                            aac.queueInputBuffer(inIdx, 0, 0, (totalSamples * 1_000_000L) / sampleRate,
                                    MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            inputDone = true;
                        } else {
                            int maxSamplesByCodec = Math.max(1, inBuf.capacity() / frameBytes);
                            int maxChunkBytes = Math.min(fBuf.length, maxSamplesByCodec * 2);
                            int chunk = (int) Math.min(maxChunkBytes, maxBytes - processed);
                            chunk &= ~1;
                            if (chunk <= 0) {
                                aac.queueInputBuffer(inIdx, 0, 0, (totalSamples * 1_000_000L) / sampleRate,
                                        MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                                inputDone = true;
                            } else {
                                int fRead = readFullyPadded(farIn, fBuf, chunk);
                                int nRead = readFullyPadded(nearIn, nBuf, chunk);
                                int samples = Math.max(fRead, nRead) / 2;
                                int outBytes = 0;
                                for (int i = 0; i < samples; i++) {
                                    short f = (short) ((fBuf[i * 2] & 0xFF) | ((fBuf[i * 2 + 1] & 0xFF) << 8));
                                    short n = (short) ((nBuf[i * 2] & 0xFF) | ((nBuf[i * 2 + 1] & 0xFF) << 8));
                                    if (stereo) {
                                        mixBuf[outBytes++] = (byte) (f & 0xFF);
                                        mixBuf[outBytes++] = (byte) ((f >> 8) & 0xFF);
                                        mixBuf[outBytes++] = (byte) (n & 0xFF);
                                        mixBuf[outBytes++] = (byte) ((n >> 8) & 0xFF);
                                    } else {
                                        int sum = f + n;
                                        if (sum > 32767) sum = 32767;
                                        else if (sum < -32768) sum = -32768;
                                        mixBuf[outBytes++] = (byte) (sum & 0xFF);
                                        mixBuf[outBytes++] = (byte) ((sum >> 8) & 0xFF);
                                    }
                                }
                                inBuf.clear();
                                int toPut = Math.min(outBytes, inBuf.remaining());
                                toPut -= (toPut % frameBytes);
                                inBuf.put(mixBuf, 0, toPut);
                                long ptsUs = (totalSamples * 1_000_000L) / sampleRate;
                                aac.queueInputBuffer(inIdx, 0, toPut, ptsUs, 0);
                                int actualSamples = toPut / frameBytes;
                                processed += (long) actualSamples * 2L;
                                totalSamples += actualSamples;
                            }
                        }
                    }
                }
                int outIdx = aac.dequeueOutputBuffer(info, 10_000L);
                if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    if (!started) {
                        trackIdx = muxer.addTrack(aac.getOutputFormat());
                        muxer.start();
                        started = true;
                    }
                } else if (outIdx >= 0) {
                    ByteBuffer outBuf = aac.getOutputBuffer(outIdx);
                    if (outBuf != null && (info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && info.size > 0 && started) {
                        outBuf.position(info.offset);
                        outBuf.limit(info.offset + info.size);
                        muxer.writeSampleData(trackIdx, outBuf, info);
                    }
                    aac.releaseOutputBuffer(outIdx, false);
                    if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        outputDone = true;
                    }
                }
            }
            return started;
        } catch (Throwable t) {
            MessengerLogger.w("encodePcmToM4a failed: " + t.getMessage());
            return false;
        } finally {
            try { if (farIn != null) farIn.close(); } catch (Throwable ignored) {}
            try { if (nearIn != null) nearIn.close(); } catch (Throwable ignored) {}
            try { if (muxer != null) { muxer.stop(); muxer.release(); } } catch (Throwable ignored) {}
            try { if (aac != null) { aac.stop(); aac.release(); } } catch (Throwable ignored) {}
        }
    }

    private static int readFullyPadded(InputStream in, byte[] buf, int len) throws Exception {
        int total = 0;
        if (in != null) {
            while (total < len) {
                int r = in.read(buf, total, len - total);
                if (r <= 0) break;
                total += r;
            }
        }
        for (int i = total; i < len; i++) buf[i] = 0;
        return len;
    }

    private static boolean muxVideoAndAudio(File videoMp4, File audioM4a, File outMp4) {
        MediaExtractor vEx = new MediaExtractor();
        MediaExtractor aEx = new MediaExtractor();
        MediaMuxer muxer = null;
        try {
            vEx.setDataSource(videoMp4.getAbsolutePath());
            aEx.setDataSource(audioM4a.getAbsolutePath());
            int vSrc = selectTrackByMimePrefix(vEx, "video/");
            int aSrc = selectTrackByMimePrefix(aEx, "audio/");
            if (vSrc < 0) return false;

            muxer = new MediaMuxer(outMp4.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            int vDst = muxer.addTrack(vEx.getTrackFormat(vSrc));
            int aDst = aSrc >= 0 ? muxer.addTrack(aEx.getTrackFormat(aSrc)) : -1;
            muxer.start();

            ByteBuffer buf = ByteBuffer.allocate(512 * 1024);
            copyTrack(vEx, muxer, vDst, buf);
            if (aDst >= 0) {
                copyTrack(aEx, muxer, aDst, buf);
            }
            return true;
        } catch (Throwable t) {
            MessengerLogger.w("muxVideoAndAudio failed: " + t.getMessage());
            return false;
        } finally {
            try { vEx.release(); } catch (Throwable ignored) {}
            try { aEx.release(); } catch (Throwable ignored) {}
            try { if (muxer != null) { muxer.stop(); muxer.release(); } } catch (Throwable ignored) {}
        }
    }

    private static int selectTrackByMimePrefix(MediaExtractor ex, String prefix) {
        int count = ex.getTrackCount();
        for (int i = 0; i < count; i++) {
            MediaFormat fmt = ex.getTrackFormat(i);
            String mime = fmt.getString(MediaFormat.KEY_MIME);
            if (mime != null && mime.startsWith(prefix)) {
                ex.selectTrack(i);
                return i;
            }
        }
        return -1;
    }

    static int sanitizeMuxerFlags(int extractorSampleFlags) {
        return (extractorSampleFlags & MediaExtractor.SAMPLE_FLAG_SYNC) != 0
                ? MediaCodec.BUFFER_FLAG_KEY_FRAME
                : 0;
    }

    private static void copyTrack(MediaExtractor ex, MediaMuxer muxer, int dstTrack, ByteBuffer buf) {
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        long lastPtsUs = 0L;
        while (true) {
            buf.clear();
            int size = ex.readSampleData(buf, 0);
            if (size < 0) break;
            long ptsUs = Math.max(0L, ex.getSampleTime());
            if (ptsUs < lastPtsUs) {
                ptsUs = lastPtsUs;
            }
            lastPtsUs = ptsUs;
            info.offset = 0;
            info.size = size;
            info.presentationTimeUs = ptsUs;
            info.flags = sanitizeMuxerFlags(ex.getSampleFlags());
            muxer.writeSampleData(dstTrack, buf, info);
            ex.advance();
        }
    }

    @SuppressLint("InlinedApi")
    private static boolean publishMp4ToMovies(Context ctx, String displayName, File srcMp4) {
        Uri insertedUri = null;
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver cr = ctx.getContentResolver();
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, displayName);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4");
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/MessengerAurora");
                cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
                insertedUri = cr.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, cv);
                if (insertedUri == null) {
                    // Fallback to Downloads/MessengerAurora if MediaStore.Video rejects on restrictive ROMs
                    ContentValues dlCv = new ContentValues();
                    dlCv.put(MediaStore.MediaColumns.DISPLAY_NAME, displayName);
                    dlCv.put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4");
                    dlCv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/MessengerAurora");
                    dlCv.put(MediaStore.MediaColumns.IS_PENDING, 1);
                    insertedUri = Api29MediaStore.insertDownload(cr, dlCv);
                }
                if (insertedUri == null) {
                    MessengerLogger.w("publishMp4ToMovies: MediaStore insert returned null");
                    return false;
                }
                try (OutputStream os = cr.openOutputStream(insertedUri);
                     InputStream is = new FileInputStream(srcMp4)) {
                    if (os == null) {
                        cr.delete(insertedUri, null, null);
                        return false;
                    }
                    byte[] buf = new byte[32768];
                    int n;
                    while ((n = is.read(buf)) > 0) os.write(buf, 0, n);
                    os.flush();
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                cr.update(insertedUri, done, null, null);
                return true;
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "MessengerAurora");
                if (!dir.exists()) { //noinspection ResultOfMethodCallIgnored
                    dir.mkdirs();
                }
                File dst = new File(dir, displayName);
                try (OutputStream os = new FileOutputStream(dst);
                     InputStream is = new FileInputStream(srcMp4)) {
                    byte[] buf = new byte[32768];
                    int n;
                    while ((n = is.read(buf)) > 0) os.write(buf, 0, n);
                    os.flush();
                }
                return true;
            }
        } catch (Throwable t) {
            if (insertedUri != null && Build.VERSION.SDK_INT >= 29) {
                try { ctx.getContentResolver().delete(insertedUri, null, null); } catch (Throwable ignored) {}
            }
            MessengerLogger.e("publishMp4ToMovies failed", t);
            return false;
        }
    }

    @TargetApi(29)
    private static final class Api29MediaStore {
        static Uri insertDownload(ContentResolver cr, ContentValues cv) {
            return cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
        }
    }
}
