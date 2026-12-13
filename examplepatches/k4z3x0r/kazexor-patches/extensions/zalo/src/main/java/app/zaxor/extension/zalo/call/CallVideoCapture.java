/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.Surface;
import android.view.TextureView;

import java.io.File;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Video track of a 1-1 video-call recording.
 *
 * <p>Frame source: the patch hooks the start of {@code org.webrtc.TextureViewRenderer.renderFrame}
 * and calls {@link #onRender} with the renderer view and its name. No frame data is touched there;
 * only which view currently shows the remote / local video and when it last got a frame.
 *
 * <p>Encoding: a main-thread frame clock copies the two views with {@link TextureView#getBitmap(Bitmap)}
 * into reused bitmaps (skipped while the previous frame is still being drawn). A render thread
 * composes them on the H.264 (or H.265) encoder's input surface with {@link Surface#lockHardwareCanvas()}:
 * portrait canvas, remote center-cropped full frame, local as a rounded picture-in-picture top right.
 * A drain thread writes the encoded samples to a video-only mp4 in the cache; the audio is muxed in
 * at stop by {@link RecordingSaver}. While {@link CallScreen} says the call screen is not full screen
 * the recording is paused: nothing is drawn and the paused time is removed from the timestamps.
 */
public final class CallVideoCapture {
    private static final String TAG = "CallVideoCapture";
    /** A view without a new frame for this long counts as camera off. */
    private static final long STALE_NS = 1_000_000_000L;
    private static final long PAUSE_TOAST_DELAY_MS = 800;

    // ---- renderer tracking (patch hook) ----

    private static final String[] NAMES = { "partnerView", "render_mini_view", "selfView", "capture_mini_view" };
    private static final int REMOTE_FULL = 0;
    private static final int REMOTE_MINI = 1;
    private static final int LOCAL_FULL = 2;
    private static final int LOCAL_MINI = 3;
    @SuppressWarnings("unchecked")
    private static final WeakReference<TextureView>[] VIEWS = new WeakReference[NAMES.length];
    private static final long[] LAST_FRAME_NS = new long[NAMES.length];
    private static volatile boolean listening;

    static {
        for (int index = 0; index < NAMES.length; index++) VIEWS[index] = new WeakReference<>(null);
    }

    /** Opt-in: records only the remote peer's full-screen video (omits self PiP overlay). */
    public static boolean isRemoteOnlyEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING_REMOTE_ONLY, false);
    }

    /** Pure-JVM helper determining whether to composite the local camera PiP onto the recording. */
    public static boolean shouldDrawLocalPip(boolean hasLocalFrame, boolean remoteOnly) {
        return hasLocalFrame && !remoteOnly;
    }

    /** Recording sessions turn the hook on; while off it returns after one volatile read. */
    static void setListening(boolean value) {
        listening = value;
    }

    /**
     * Another picture than the 1-1 layout (group calls: {@link GroupVideoScene}). {@link #grab} runs on the
     * main thread while the render thread is idle, {@link #draw} on the render thread on a black canvas.
     */
    interface Scene {
        /** Copies what the next frame shows; false skips the frame. */
        boolean grab(int width, int height);

        void draw(Canvas canvas, int width, int height);
    }

    /**
     * Patch hook at the start of TextureViewRenderer.renderFrame (native render thread, every frame
     * of every call video window). {@code name} is the renderer's resourceName.
     */
    public static void onRender(TextureView view, String name) {
        if (view == null) return;
        if (GroupVideoScene.isListening()) {
            try {
                GroupVideoScene.onFrame(view);
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group render hook failed", failure);
            }
        }
        if (!listening || name == null) return;
        try {
            int slot = -1;
            for (int index = 0; index < NAMES.length; index++) {
                if (NAMES[index].equals(name)) {
                    slot = index;
                    break;
                }
            }
            if (slot < 0) return;
            if (VIEWS[slot].get() != view) VIEWS[slot] = new WeakReference<>(view);
            LAST_FRAME_NS[slot] = System.nanoTime();
            if (slot == REMOTE_FULL || slot == REMOTE_MINI) CallRecorder.onRemoteVideoFrame();
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "render hook failed", failure);
        }
    }

    /** The most recently fed, laid-out view of a role (full-screen renderer preferred), or null. */
    private static TextureView live(int full, int mini, long now) {
        for (int slot : new int[] { full, mini }) {
            TextureView view = VIEWS[slot].get();
            if (view != null && now - LAST_FRAME_NS[slot] < STALE_NS && view.isAttachedToWindow()
                    && view.isAvailable() && view.getWidth() > 0 && view.getHeight() > 0) {
                return view;
            }
        }
        return null;
    }

    // ---- quality ----

    /** Shared video profiles (480p..4K 60fps); see {@link RecordingCodecs#VIDEO_QUALITIES}. */
    static final int[][] QUALITIES = RecordingCodecs.VIDEO_QUALITIES;
    static final int DEFAULT_QUALITY = RecordingCodecs.DEFAULT_VIDEO_LEVEL;

    // ---- session ----

    /** Outcome of {@link #finish()}. */
    static final class Result {
        final File file;    // video-only mp4, or null
        final boolean failed;

        Result(File file, boolean failed) {
            this.file = file;
            this.failed = failed;
        }
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private final Context context;
    private final PauseTimeline timeline;
    private final String peerName;
    private final int width;
    private final int height;
    private final long periodMs;
    private final File file;
    private volatile boolean codecFallback; // H.265 was chosen but could not be set up, H.264 is used
    private final MediaCodec codec;
    private final Surface surface;
    private final MediaMuxer muxer;
    private final HandlerThread renderThread;
    private final Handler render;
    private final Thread drainThread;
    private final Scene scene;       // null: the 1-1 layout

    private volatile boolean running = true;
    private volatile boolean failed;
    private volatile boolean renderBusy;
    private volatile boolean eosSignaled;
    private volatile long firstPostNs;
    private int frames;              // drain thread
    private boolean muxerStarted;    // drain thread
    private long lastPtsUs = -1;     // drain thread
    private long ptsOffsetNs;        // drain thread
    private boolean ptsChecked;      // drain thread
    private long nextTickAt;         // main thread
    private boolean pauseToastShown; // main thread

    // Main thread writes these only while !renderBusy; the render thread reads them while renderBusy.
    private Bitmap remoteBitmap;
    private Bitmap localBitmap;
    private BitmapShader localShader;
    private boolean drawRemote;
    private boolean drawLocal;

    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final Paint pipPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint namePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Rect source = new Rect();
    private final RectF target = new RectF();
    private final RectF pip = new RectF();
    private final Matrix shaderMatrix = new Matrix();

    private final Runnable tick = this::tick;
    private final Runnable pauseToast = this::showPauseToast;

    private CallVideoCapture(Context context, PauseTimeline timeline, String peerName, int level, int bitRate,
            String mime, File file, Scene scene) throws IOException {
        this.context = context;
        this.scene = scene;
        this.timeline = timeline;
        this.peerName = peerName == null ? "" : peerName;
        this.file = file;
        MediaCodec created = MediaCodec.createEncoderByType(mime);
        int[] negotiated = configure(created, level, bitRate, mime);
        if (negotiated == null) {
            created.release();
            int[] req = QUALITIES[Math.max(0, Math.min(QUALITIES.length - 1, level))];
            throw new IOException("no supported encoder size for " + req[0] + "x" + req[1] + "@" + req[2]);
        }
        width = negotiated[0];
        height = negotiated[1];
        this.periodMs = Math.max(1, 1000 / negotiated[2]);
        codec = created;
        Surface input = null;
        MediaMuxer output = null;
        try {
            input = codec.createInputSurface();
            codec.start();
            output = new MediaMuxer(file.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
        } catch (IOException | RuntimeException failure) {
            if (input != null) input.release();
            codec.release();
            throw failure;
        }
        surface = input;
        muxer = output;
        renderThread = new HandlerThread("ZaxorCallVideoRender");
        renderThread.start();
        render = new Handler(renderThread.getLooper());
        drainThread = new Thread(this::drain, "ZaxorCallVideoDrain");
        drainThread.start();

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(Math.max(1f, width / 360f));
        borderPaint.setColor(0x66FFFFFF);
        namePaint.setColor(Color.WHITE);
        namePaint.setTextAlign(Paint.Align.CENTER);
        namePaint.setTextSize(width * 0.06f);
        namePaint.setFakeBoldText(true);
    }

    /** Configures the encoder using the descending size/fps fallback chain until hardware accepts it. */
    private static int[] configure(MediaCodec codec, int level, int bitRate, String mime) {
        int[][] candidates = RecordingCodecs.fallbackChainForLevel(level);
        for (int[] cand : candidates) {
            try {
                MediaCodecInfo.VideoCapabilities capabilities =
                    codec.getCodecInfo().getCapabilitiesForType(mime).getVideoCapabilities();
                if (capabilities != null && !capabilities.areSizeAndRateSupported(cand[0], cand[1], cand[2])) {
                    continue;
                }
                MediaFormat format = MediaFormat.createVideoFormat(mime, cand[0], cand[1]);
                format.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);
                format.setInteger(MediaFormat.KEY_BIT_RATE, bitRate);
                format.setInteger(MediaFormat.KEY_FRAME_RATE, cand[2]);
                format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2);
                codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
                return cand;
            } catch (RuntimeException failure) {
                ZaxorLog.w(Patch.CALL_RECORDING, TAG,
                    "encoder refused " + cand[0] + "x" + cand[1] + "@" + cand[2], failure);
                try {
                    codec.reset();
                } catch (RuntimeException ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    /**
     * Starts a capture session, or returns null when the encoder cannot be set up. {@code codec} is
     * {@link RecordingCodecs#AVC} or {@link RecordingCodecs#HEVC}; an H.265 encoder that cannot be set up
     * falls back to H.264 ({@link #codecFallback()}).
     */
    static CallVideoCapture start(Context context, int quality, String codec, String peerName, PauseTimeline timeline) {
        return start(context, quality, codec, peerName, timeline, null);
    }

    /** Like {@link #start(Context, int, String, String, PauseTimeline)} with another picture ({@code scene}). */
    static CallVideoCapture start(Context context, int quality, String codec, String peerName, PauseTimeline timeline,
            Scene scene) {
        boolean hevc = RecordingCodecs.HEVC.equals(RecordingCodecs.videoCodec(codec));
        if (hevc && !CodecSupport.canEncodeHevc()) {
            ZaxorLog.i(Patch.CALL_RECORDING, TAG, "no H.265 encoder, recording H.264");
            hevc = false;
        }
        int level;
        if (quality == RecordingCodecs.LEVEL_AUTO_MAX) {
            level = CodecSupport.resolveAutoMaxVideoLevel(context, hevc ? RecordingCodecs.HEVC : RecordingCodecs.AVC);
        } else {
            level = quality >= 0 && quality < QUALITIES.length ? quality : DEFAULT_QUALITY;
        }
        if (hevc) {
            CallVideoCapture capture = start(context, level, MediaFormat.MIMETYPE_VIDEO_HEVC, RecordingCodecs.HEVC,
                peerName, timeline, scene);
            if (capture != null) return capture;
            ZaxorLog.w(Patch.CALL_RECORDING, TAG, "H.265 encoder setup failed, falling back to H.264");
            capture = start(context, level, MediaFormat.MIMETYPE_VIDEO_AVC, RecordingCodecs.AVC, peerName, timeline,
                scene);
            if (capture != null) capture.codecFallback = true;
            return capture;
        }
        return start(context, level, MediaFormat.MIMETYPE_VIDEO_AVC, RecordingCodecs.AVC, peerName, timeline, scene);
    }

    private static CallVideoCapture start(Context context, int level, String mime, String codec, String peerName,
            PauseTimeline timeline, Scene scene) {
        int bitRate = RecordingCodecs.videoBitRate(level, codec);
        File file = null;
        try {
            File dir = new File(context.getCacheDir(), "zaxor_call_rec");
            if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("cache dir");
            file = File.createTempFile("video_", ".mp4", dir);
            CallVideoCapture capture = new CallVideoCapture(context, timeline, peerName, level, bitRate, mime, file,
                scene);
            ZaxorLog.i(Patch.CALL_RECORDING, TAG, "video start " + RecordingCodecs.videoLabel(codec) + " " + capture.width
                + "x" + capture.height + " @" + (1000 / Math.max(1L, capture.periodMs)) + "fps " + bitRate / 1000 + "kbps");
            MAIN.post(() -> {
                capture.nextTickAt = SystemClock.uptimeMillis();
                capture.tick();
            });
            return capture;
        } catch (Throwable failure) {
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "video encoder setup failed (" + mime + ")", failure);
            if (file != null) //noinspection ResultOfMethodCallIgnored
                file.delete();
            return null;
        }
    }

    /** True when H.265 was chosen but its encoder could not be set up, so this session records H.264. */
    boolean codecFallback() {
        return codecFallback;
    }

    // ---- frame clock (main thread) ----

    private void tick() {
        if (!running) return;
        long nowUptime = SystemClock.uptimeMillis();
        nextTickAt += periodMs;
        if (nextTickAt <= nowUptime) nextTickAt = nowUptime + periodMs;
        MAIN.postAtTime(tick, nextTickAt);
        try {
            boolean foreground = CallScreen.isForeground(context);
            updatePause(foreground);
            if (!foreground || failed || renderBusy) return;
            if (scene != null) {
                if (!scene.grab(width, height)) return;
                renderBusy = true;
                render.post(this::drawFrame);
                return;
            }
            long now = System.nanoTime();
            boolean remoteOnly = isRemoteOnlyEnabled(context);
            drawRemote = grab(live(REMOTE_FULL, REMOTE_MINI, now), true);
            drawLocal = shouldDrawLocalPip(!remoteOnly && grab(live(LOCAL_FULL, LOCAL_MINI, now), false), remoteOnly);
            renderBusy = true;
            render.post(this::drawFrame);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "frame tick failed", failure);
        }
    }

    private void updatePause(boolean foreground) {
        long now = System.nanoTime();
        if (foreground && timeline.isPaused()) {
            timeline.resume(now);
            MAIN.removeCallbacks(pauseToast);
            ZaxorLog.i(Patch.CALL_RECORDING, TAG, "resumed");
            if (pauseToastShown) {
                pauseToastShown = false;
                CallRecorder.toastStatus(CallRecorder.text("Tiếp tục ghi hình", "Resumed video recording"));
            }
            try {
                Bundle request = new Bundle();
                request.putInt(MediaCodec.PARAMETER_KEY_REQUEST_SYNC_FRAME, 0);
                codec.setParameters(request);
            } catch (RuntimeException failure) {
                ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "sync frame request failed", failure);
            }
        } else if (!foreground && !timeline.isPaused()) {
            timeline.pause(now);
            ZaxorLog.i(Patch.CALL_RECORDING, TAG, "paused");
            MAIN.removeCallbacks(pauseToast);
            MAIN.postDelayed(pauseToast, PAUSE_TOAST_DELAY_MS);
        }
    }

    /** Shown once a pause has lasted a moment, so a quick flicker of the screen state stays silent. */
    private void showPauseToast() {
        if (running && timeline.isPaused()) {
            pauseToastShown = true;
            CallRecorder.toastStatus(CallRecorder.text(
                "Đã tạm dừng ghi hình và âm thanh, quay lại màn hình cuộc gọi để ghi tiếp",
                "Paused video & audio recording; return to the call screen to resume"));
        }
    }

    /** Copies a renderer view into the reused bitmap of its role; false when there is nothing to draw. */
    private boolean grab(TextureView view, boolean remote) {
        if (view == null) return false;
        int viewWidth = view.getWidth();
        int viewHeight = view.getHeight();
        int bitmapWidth;
        int bitmapHeight;
        if (remote) {
            // Cover the whole canvas, so the bitmap is never smaller than the output.
            float scale = Math.max(width / (float) viewWidth, height / (float) viewHeight);
            bitmapWidth = Math.max(1, Math.round(viewWidth * scale));
            bitmapHeight = Math.max(1, Math.round(viewHeight * scale));
        } else {
            bitmapWidth = Math.max(1, Math.round(width * 0.28f));
            bitmapHeight = Math.max(1, Math.min(Math.round(bitmapWidth * viewHeight / (float) viewWidth),
                Math.round(height * 0.4f)));
        }
        Bitmap bitmap = remote ? remoteBitmap : localBitmap;
        if (bitmap == null || bitmap.getWidth() != bitmapWidth || bitmap.getHeight() != bitmapHeight) {
            bitmap = Bitmap.createBitmap(bitmapWidth, bitmapHeight, Bitmap.Config.ARGB_8888);
            if (remote) {
                remoteBitmap = bitmap;
            } else {
                localBitmap = bitmap;
                localShader = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                pipPaint.setShader(localShader);
            }
        }
        try {
            return view.getBitmap(bitmap) != null;
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "view copy failed", failure);
            return false;
        }
    }

    // ---- composition (render thread) ----

    private void drawFrame() {
        try {
            if (!running || failed) return;
            Canvas canvas = surface.lockHardwareCanvas();
            try {
                canvas.drawColor(Color.BLACK);
                if (scene != null) {
                    scene.draw(canvas, width, height);
                } else if (drawRemote) {
                    Bitmap bitmap = remoteBitmap;
                    float scale = Math.max(width / (float) bitmap.getWidth(), height / (float) bitmap.getHeight());
                    int cropWidth = Math.min(bitmap.getWidth(), Math.round(width / scale));
                    int cropHeight = Math.min(bitmap.getHeight(), Math.round(height / scale));
                    int left = (bitmap.getWidth() - cropWidth) / 2;
                    int top = (bitmap.getHeight() - cropHeight) / 2;
                    source.set(left, top, left + cropWidth, top + cropHeight);
                    target.set(0, 0, width, height);
                    canvas.drawBitmap(bitmap, source, target, bitmapPaint);
                } else {
                    drawName(canvas);
                }
                if (scene == null && drawLocal) {
                    Bitmap bitmap = localBitmap;
                    float margin = width * 0.04f;
                    float radius = width * 0.03f;
                    pip.set(width - margin - bitmap.getWidth(), margin, width - margin, margin + bitmap.getHeight());
                    shaderMatrix.setTranslate(pip.left, pip.top);
                    localShader.setLocalMatrix(shaderMatrix);
                    canvas.drawRoundRect(pip, radius, radius, pipPaint);
                    canvas.drawRoundRect(pip, radius, radius, borderPaint);
                }
            } finally {
                surface.unlockCanvasAndPost(canvas);
            }
            if (firstPostNs == 0) firstPostNs = System.nanoTime();
        } catch (Throwable failure) {
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "drawing a frame failed", failure);
            failed = true;
        } finally {
            renderBusy = false;
        }
    }

    /** Remote camera off: black background with the peer's name in the middle. */
    private void drawName(Canvas canvas) {
        if (peerName.isEmpty()) return;
        CharSequence text = TextUtils.ellipsize(peerName, namePaint, width * 0.85f, TextUtils.TruncateAt.END);
        float baseline = height / 2f - (namePaint.descent() + namePaint.ascent()) / 2f;
        canvas.drawText(text, 0, text.length(), width / 2f, baseline, namePaint);
    }

    // ---- encoder output (drain thread) ----

    private void drain() {
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        int track = -1;
        long idleSinceEos = 0;
        try {
            while (true) {
                int index = codec.dequeueOutputBuffer(info, 10_000);
                if (index == MediaCodec.INFO_TRY_AGAIN_LATER) {
                    if (eosSignaled) {
                        if (idleSinceEos == 0) idleSinceEos = SystemClock.uptimeMillis();
                        else if (SystemClock.uptimeMillis() - idleSinceEos > 2000) break; // encoder never sent EOS
                    } else if (!running && failed) {
                        break;
                    }
                    continue;
                }
                idleSinceEos = 0;
                if (index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    if (muxerStarted) throw new IllegalStateException("format changed twice");
                    track = muxer.addTrack(codec.getOutputFormat());
                    muxer.start();
                    muxerStarted = true;
                    continue;
                }
                if (index < 0) continue;
                ByteBuffer encoded = codec.getOutputBuffer(index);
                if ((info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) info.size = 0;
                if (info.size > 0 && muxerStarted && encoded != null) {
                    info.presentationTimeUs = videoTimeUs(info.presentationTimeUs);
                    encoded.position(info.offset);
                    encoded.limit(info.offset + info.size);
                    muxer.writeSampleData(track, encoded, info);
                    frames++;
                }
                codec.releaseOutputBuffer(index, false);
                if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break;
            }
        } catch (Throwable failure) {
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "video encoder failed", failure);
            failed = true;
        }
    }

    /**
     * Encoder timestamps are the surface post times ({@link System#nanoTime()} clock). Moves them onto the
     * recording timeline with paused time removed, so the video has no gaps and lines up with the cut WAV.
     */
    private long videoTimeUs(long encoderUs) {
        long postNs = encoderUs * 1000L;
        if (!ptsChecked) {
            ptsChecked = true;
            long first = firstPostNs;
            // Some encoders use their own clock; anchor the first frame to its post time then.
            if (first != 0 && Math.abs(postNs - first) > 5_000_000_000L) ptsOffsetNs = first - postNs;
        }
        long relative = postNs + ptsOffsetNs - timeline.startNs();
        long out = Math.max(0, (relative - timeline.pausedBefore(relative)) / 1000L);
        if (out <= lastPtsUs) out = lastPtsUs + 1;
        lastPtsUs = out;
        return out;
    }

    // ---- stop ----

    /** Stops the frame clock at once (any thread). */
    void halt() {
        running = false;
        MAIN.removeCallbacks(tick);
        MAIN.removeCallbacks(pauseToast);
    }

    /** Ends the stream and closes the file; blocking, call on a worker thread after {@link #halt()}. */
    Result finish() {
        halt();
        CountDownLatch flushed = new CountDownLatch(1);
        render.post(() -> {
            try {
                if (!failed) codec.signalEndOfInputStream();
            } catch (RuntimeException failure) {
                ZaxorLog.w(Patch.CALL_RECORDING, TAG, "end of stream failed", failure);
                failed = true;
            } finally {
                eosSignaled = true;
                flushed.countDown();
            }
        });
        try {
            if (!flushed.await(3, TimeUnit.SECONDS)) {
                eosSignaled = true;
                failed = true;
            }
            drainThread.join(6000);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            failed = true;
        }
        if (drainThread.isAlive()) {
            ZaxorLog.w(Patch.CALL_RECORDING, TAG, "drain thread did not finish");
            failed = true;
        }
        renderThread.quitSafely();
        try {
            codec.stop();
        } catch (RuntimeException failure) {
            ZaxorLog.swallowed(Patch.CALL_RECORDING, TAG, "stopping the video encoder failed", failure);
        }
        codec.release();
        surface.release();
        boolean closed = false;
        try {
            if (muxerStarted) {
                muxer.stop();
                closed = true;
            }
        } catch (RuntimeException failure) {
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "closing the video file failed", failure);
        }
        try {
            muxer.release();
        } catch (RuntimeException failure) {
            ZaxorLog.swallowed(Patch.CALL_RECORDING, TAG, "releasing the video muxer failed", failure);
        }
        ZaxorLog.i(Patch.CALL_RECORDING, TAG, "video stop: " + frames + " frames" + (failed ? " (failed)" : ""));
        if (!closed || frames == 0 || failed) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
            // No frames without a failure means the call screen was never shown: nothing was recorded.
            return new Result(null, failed || closed);
        }
        return new Result(file, false);
    }
}
