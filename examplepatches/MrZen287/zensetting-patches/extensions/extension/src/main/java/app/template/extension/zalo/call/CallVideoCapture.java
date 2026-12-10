package app.template.extension.zalo.call;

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

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.buglog.ZenLog;

// [Antigravity 2026-12-06] Upgraded with H.265/HEVC fallback, configurable quality, and Scene abstraction for 1-1 & group video
/**
 * Video track of a 1-1 or group video-call recording.
 *
 * <p>Frame source: the patch hooks the start of {@code org.webrtc.TextureViewRenderer.renderFrame}
 * and calls {@link #onRender} with the renderer view and its name.
 *
 * <p>Encoding: a main-thread frame clock grabs the active {@link Scene} into reused bitmaps, and a
 * render thread composes them onto an H.264 (or H.265) encoder's input surface. A drain thread
 * writes the encoded samples to a video-only mp4 in the cache; audio is muxed in at stop.
 */
public final class CallVideoCapture {
    private static final String TAG = "CallVideoCapture";
    /** A view without a new frame for this long counts as camera off. */
    private static final long STALE_NS = 1_000_000_000L;
    private static final long PAUSE_TOAST_DELAY_MS = 800;

    /** What is drawn on each encoded video frame (1-1 call or group call tile grid). */
    interface Scene {
        /** Main thread (while render thread is idle): snapshot views for the next frame. False skips drawing. */
        boolean grab(int width, int height);
        /** Render thread: draw the snapshotted frame onto the black canvas. */
        void draw(Canvas canvas, int width, int height);
        /** Main thread, after shutdown: recycle any cached bitmaps. */
        default void release() { }
    }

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

    /** Recording sessions turn the hook on; while off it returns after one volatile read. */
    static void setListening(boolean value) {
        listening = value;
    }

    /**
     * Patch hook at the start of TextureViewRenderer.renderFrame (native render thread, every frame
     * of every call video window). {@code name} is the renderer's resourceName.
     */
    public static void onRender(TextureView view, String name) {
        if (GroupVideoScene.isListening()) GroupVideoScene.onFrame(view);
        if (!listening || view == null || name == null) return;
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
        } catch (Throwable failure) {
            ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "render hook failed", failure);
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

    /** Thấp / Chuẩn / Cao: width, height, fps. Bitrates per codec in {@link RecordingCodecs#videoBitRate}. */
    static final int[][] QUALITIES = {
        { 480, 854, 15 },
        { 720, 1280, 20 },
        { 720, 1280, 30 },
    };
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
    private final Scene scene;
    private final int width;
    private final int height;
    private final long periodMs;
    private final File file;
    private volatile boolean codecFallback;
    private final MediaCodec codec;
    private final Surface surface;
    private final MediaMuxer muxer;
    private final HandlerThread renderThread;
    private final Handler render;
    private final Thread drainThread;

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

    private final Runnable tick = this::tick;
    private final Runnable pauseToast = this::showPauseToast;

    private CallVideoCapture(Context context, PauseTimeline timeline, Scene scene, int[] quality, int bitRate,
            String mime, File file) throws IOException {
        this.context = context;
        this.timeline = timeline;
        this.scene = scene;
        this.periodMs = Math.max(1, 1000 / quality[2]);
        this.file = file;
        MediaCodec created = MediaCodec.createEncoderByType(mime);
        int[] size = configure(created, quality, bitRate, mime);
        if (size == null) {
            created.release();
            throw new IOException("no supported encoder size for " + quality[0] + "x" + quality[1]);
        }
        width = size[0];
        height = size[1];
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
        renderThread = new HandlerThread("ZenCallVideoRender");
        renderThread.start();
        render = new Handler(renderThread.getLooper());
        drainThread = new Thread(this::drain, "ZenCallVideoDrain");
        drainThread.start();
    }

    /** Configures the encoder for the quality, trying a 16-aligned size when the exact one is refused. */
    private static int[] configure(MediaCodec codec, int[] quality, int bitRate, String mime) {
        int[][] sizes = {
            { quality[0], quality[1] },
            { quality[0] / 16 * 16, quality[1] / 16 * 16 },
        };
        for (int[] size : sizes) {
            try {
                MediaCodecInfo.VideoCapabilities capabilities =
                    codec.getCodecInfo().getCapabilitiesForType(mime).getVideoCapabilities();
                if (capabilities != null && !capabilities.isSizeSupported(size[0], size[1])) continue;
                MediaFormat format = MediaFormat.createVideoFormat(mime, size[0], size[1]);
                format.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);
                format.setInteger(MediaFormat.KEY_BIT_RATE, bitRate);
                format.setInteger(MediaFormat.KEY_FRAME_RATE, quality[2]);
                format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2);
                codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
                return size;
            } catch (RuntimeException failure) {
                ZenLog.w(Patch.CALL_RECORDING, TAG, "encoder refused " + size[0] + "x" + size[1], failure);
                try {
                    codec.reset();
                } catch (RuntimeException ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    /** Starts a 1-1 capture session with the user's chosen quality and video codec. */
    static CallVideoCapture start(Context context, int quality, String codec, String peerName, PauseTimeline timeline) {
        return start(context, quality, codec, timeline, new OneToOneScene(peerName));
    }

    /** Starts a capture session for any {@link Scene} (1-1 or group call), falling back from H.265 to H.264 if needed. */
    static CallVideoCapture start(Context context, int quality, String codec, PauseTimeline timeline, Scene scene) {
        int level = quality >= 0 && quality < QUALITIES.length ? quality : DEFAULT_QUALITY;
        boolean hevc = RecordingCodecs.HEVC.equals(RecordingCodecs.videoCodec(codec));
        if (hevc && !CodecSupport.canEncodeHevc()) {
            ZenLog.i(Patch.CALL_RECORDING, TAG, "no H.265 encoder, recording H.264");
            hevc = false;
        }
        if (hevc) {
            CallVideoCapture capture = startInternal(context, level, MediaFormat.MIMETYPE_VIDEO_HEVC, RecordingCodecs.HEVC,
                timeline, scene);
            if (capture != null) return capture;
            ZenLog.w(Patch.CALL_RECORDING, TAG, "H.265 encoder setup failed, falling back to H.264");
            capture = startInternal(context, level, MediaFormat.MIMETYPE_VIDEO_AVC, RecordingCodecs.AVC, timeline, scene);
            if (capture != null) capture.codecFallback = true;
            return capture;
        }
        return startInternal(context, level, MediaFormat.MIMETYPE_VIDEO_AVC, RecordingCodecs.AVC, timeline, scene);
    }

    private static CallVideoCapture startInternal(Context context, int level, String mime, String codec,
            PauseTimeline timeline, Scene scene) {
        int[] chosen = QUALITIES[level];
        int bitRate = RecordingCodecs.videoBitRate(level, codec);
        File file = null;
        try {
            File dir = new File(context.getCacheDir(), "zen_call_rec");
            if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("cache dir");
            file = File.createTempFile("video_", ".mp4", dir);
            CallVideoCapture capture = new CallVideoCapture(context, timeline, scene, chosen, bitRate, mime, file);
            ZenLog.i(Patch.CALL_RECORDING, TAG, "video start " + RecordingCodecs.videoLabel(codec) + " "
                + capture.width + "x" + capture.height + " @" + chosen[2] + "fps " + bitRate / 1000 + "kbps");
            MAIN.post(() -> {
                capture.nextTickAt = SystemClock.uptimeMillis();
                capture.tick();
            });
            return capture;
        } catch (Throwable failure) {
            ZenLog.e(Patch.CALL_RECORDING, TAG, "video encoder setup failed (" + mime + ")", failure);
            if (file != null) //noinspection ResultOfMethodCallIgnored
                file.delete();
            return null;
        }
    }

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
            if (!scene.grab(width, height)) return;
            renderBusy = true;
            render.post(this::drawFrame);
        } catch (Throwable failure) {
            ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "frame tick failed", failure);
        }
    }

    private void updatePause(boolean foreground) {
        long now = System.nanoTime();
        if (foreground && timeline.isPaused()) {
            timeline.resume(now);
            MAIN.removeCallbacks(pauseToast);
            ZenLog.i(Patch.CALL_RECORDING, TAG, "resumed");
            if (pauseToastShown) {
                pauseToastShown = false;
                CallRecorder.toast("Tiếp tục ghi hình");
            }
            try {
                Bundle request = new Bundle();
                request.putInt(MediaCodec.PARAMETER_KEY_REQUEST_SYNC_FRAME, 0);
                codec.setParameters(request);
            } catch (RuntimeException failure) {
                ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "sync frame request failed", failure);
            }
        } else if (!foreground && !timeline.isPaused()) {
            timeline.pause(now);
            ZenLog.i(Patch.CALL_RECORDING, TAG, "paused");
            MAIN.removeCallbacks(pauseToast);
            MAIN.postDelayed(pauseToast, PAUSE_TOAST_DELAY_MS);
        }
    }

    private void showPauseToast() {
        if (running && timeline.isPaused()) {
            pauseToastShown = true;
            CallRecorder.toast("Đã tạm dừng ghi hình và âm thanh, quay lại màn hình cuộc gọi để ghi tiếp");
        }
    }

    // ---- composition (render thread) ----

    private void drawFrame() {
        try {
            if (!running || failed) return;
            Canvas canvas = surface.lockHardwareCanvas();
            try {
                canvas.drawColor(Color.BLACK);
                scene.draw(canvas, width, height);
            } finally {
                surface.unlockCanvasAndPost(canvas);
            }
            if (firstPostNs == 0) firstPostNs = System.nanoTime();
        } catch (Throwable failure) {
            ZenLog.e(Patch.CALL_RECORDING, TAG, "drawing a frame failed", failure);
            failed = true;
        } finally {
            renderBusy = false;
        }
    }

    // ---- 1-1 call scene ----

    private static final class OneToOneScene implements Scene {
        private final String peerName;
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

        OneToOneScene(String peerName) {
            this.peerName = peerName == null ? "" : peerName;
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setColor(0x66FFFFFF);
            namePaint.setColor(Color.WHITE);
            namePaint.setTextAlign(Paint.Align.CENTER);
            namePaint.setFakeBoldText(true);
        }

        @Override
        public boolean grab(int width, int height) {
            long now = System.nanoTime();
            drawRemote = copy(live(REMOTE_FULL, REMOTE_MINI, now), true, width, height);
            drawLocal = copy(live(LOCAL_FULL, LOCAL_MINI, now), false, width, height);
            return true;
        }

        private boolean copy(TextureView view, boolean remote, int width, int height) {
            if (view == null) return false;
            int viewWidth = view.getWidth();
            int viewHeight = view.getHeight();
            int bitmapWidth;
            int bitmapHeight;
            if (remote) {
                float scale = Math.max(width / (float) viewWidth, height / (float) viewHeight);
                bitmapWidth = Math.max(1, Math.round(viewWidth * scale));
                bitmapHeight = Math.max(1, Math.round(viewHeight * scale));
            } else {
                bitmapWidth = Math.max(1, Math.round(width * 0.28f));
                bitmapHeight = Math.max(1, Math.min(Math.round(bitmapWidth * viewHeight / (float) viewWidth),
                    Math.round(height * 0.4f)));
            }
            Bitmap bitmap = remote ? remoteBitmap : localBitmap;
            if (bitmap == null || bitmap.isRecycled() || bitmap.getWidth() != bitmapWidth || bitmap.getHeight() != bitmapHeight) {
                // [Antigravity 2026-12-06] Recycle previous capture bitmap before resizing
                Bitmap previous = bitmap;
                bitmap = Bitmap.createBitmap(bitmapWidth, bitmapHeight, Bitmap.Config.ARGB_8888);
                if (remote) {
                    remoteBitmap = bitmap;
                } else {
                    localBitmap = bitmap;
                    localShader = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                    pipPaint.setShader(localShader);
                }
                if (previous != null && !previous.isRecycled()) previous.recycle();
            }
            try {
                return view.getBitmap(bitmap) != null;
            } catch (RuntimeException failure) {
                ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "view copy failed", failure);
                return false;
            }
        }

        @Override
        public void draw(Canvas canvas, int width, int height) {
            borderPaint.setStrokeWidth(Math.max(1f, width / 360f));
            namePaint.setTextSize(width * 0.06f);
            if (drawRemote && remoteBitmap != null && !remoteBitmap.isRecycled()) {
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
                drawName(canvas, width, height);
            }
            if (drawLocal && localBitmap != null && !localBitmap.isRecycled() && localShader != null) {
                Bitmap bitmap = localBitmap;
                float margin = width * 0.04f;
                float radius = width * 0.03f;
                pip.set(width - margin - bitmap.getWidth(), margin, width - margin, margin + bitmap.getHeight());
                shaderMatrix.setTranslate(pip.left, pip.top);
                localShader.setLocalMatrix(shaderMatrix);
                canvas.drawRoundRect(pip, radius, radius, pipPaint);
                canvas.drawRoundRect(pip, radius, radius, borderPaint);
            }
        }

        private void drawName(Canvas canvas, int width, int height) {
            if (peerName.isEmpty()) return;
            CharSequence text = TextUtils.ellipsize(peerName, namePaint, width * 0.85f, TextUtils.TruncateAt.END);
            float baseline = height / 2f - (namePaint.descent() + namePaint.ascent()) / 2f;
            canvas.drawText(text, 0, text.length(), width / 2f, baseline, namePaint);
        }

        @Override
        public void release() {
            if (remoteBitmap != null && !remoteBitmap.isRecycled()) remoteBitmap.recycle();
            remoteBitmap = null;
            if (localBitmap != null && !localBitmap.isRecycled()) localBitmap.recycle();
            localBitmap = null;
        }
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
                        else if (SystemClock.uptimeMillis() - idleSinceEos > 2000) break;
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
            ZenLog.e(Patch.CALL_RECORDING, TAG, "video encoder failed", failure);
            failed = true;
        }
    }

    private long videoTimeUs(long encoderUs) {
        long postNs = encoderUs * 1000L;
        if (!ptsChecked) {
            ptsChecked = true;
            long first = firstPostNs;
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
                ZenLog.w(Patch.CALL_RECORDING, TAG, "end of stream failed", failure);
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
            ZenLog.w(Patch.CALL_RECORDING, TAG, "drain thread did not finish");
            failed = true;
        }
        renderThread.quitSafely();
        // [Antigravity 2026-12-06] Recycle capture bitmaps after render/drain shutdown
        try {
            renderThread.join(1000);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
        MAIN.post(scene::release);
        try {
            codec.stop();
        } catch (RuntimeException failure) {
            ZenLog.swallowed(Patch.CALL_RECORDING, TAG, "stopping the video encoder failed", failure);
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
            ZenLog.e(Patch.CALL_RECORDING, TAG, "closing the video file failed", failure);
        }
        try {
            muxer.release();
        } catch (RuntimeException failure) {
            ZenLog.swallowed(Patch.CALL_RECORDING, TAG, "releasing the video muxer failed", failure);
        }
        ZenLog.i(Patch.CALL_RECORDING, TAG, "video stop: " + frames + " frames" + (failed ? " (failed)" : ""));
        if (!closed || frames == 0 || failed) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
            return new Result(null, failed || closed);
        }
        return new Result(file, false);
    }
}
