package app.template.extension.zalo.call;

import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.LockSupport;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.settings.ZenPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

// [Antigravity 2026-12-06] Ported from Nezumi v1.10.0 GroupCallRecorder (audio + video), integrated with Zen private library
/**
 * Process-wide group call recorder (audio + optional video when any camera is on).
 *
 * <p>Zalo's native recorder only exists for 1-1 calls. For group calls, WebRTC is switched to its
 * Java audio path ({@link #forceJavaAudio}) and both Java buffers (playout + mic) are tapped and
 * mixed via {@link GroupAudioMixer}. When a camera is active, {@link GroupVideoScene} captures the
 * participant grid into MP4. Saved recordings go into Zen's private {@link RecordingLibrary}.
 */
public final class GroupCallRecorder {
    private GroupCallRecorder() { }

    private static final String TAG = "GroupCallRecorder";
    private static final long MIN_DURATION_MS = 2000;

    // [Antigravity 2026-12-06] 26.12.01 names (verified by CallRecordingPatch at patch time).
    private static final String GROUP_FLAG_CLASS = "f9t";
    private static final String GROUP_FLAG = "B";
    private static final String GROUP_CALLBACK_HOLDER = "p2w";
    private static final String GROUP_CALLBACK_FIELD = "a";
    private static final String GROUP_MODEL = "a";
    private static final String GROUP_MODEL_STATE = "H";
    private static final String GROUP_MODEL_NAME = "j";
    private static final String GROUP_MODEL_OUTGOING = "J";
    private static final String GROUP_PEER_HOLDER = "h5c";
    private static final String GROUP_INFO_HOLDER = "fat";
    private static final String GROUP_INFO_NAME = "h";
    private static final int STATE_CONNECTED = 5;

    private static final int DEFAULT_RATE = 48000;
    private static final int MAX_PENDING_CHUNKS = 500;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile int playoutRate = DEFAULT_RATE;
    private static volatile int playoutChannels = 1;
    private static volatile int recordRate = DEFAULT_RATE;
    private static volatile int recordChannels = 1;

    private static volatile Session session;
    private static boolean autoHandled;
    private static int autoAttempts;
    private static final long AUTO_START_DELAY_MS = 300;
    private static final long AUTO_RETRY_MS = 500;
    private static final int AUTO_MAX_ATTEMPTS = 10;
    private static final Runnable AUTO_START = GroupCallRecorder::maybeAutoStart;

    private static volatile Field groupFlagField;

    // ---- Java audio switch ----

    public static boolean forceJavaAudio(boolean groupCall) {
        if (!groupCall) return false;
        try {
            Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
            if (context == null) return true;
            if (!ZenPrefs.bool(context, ZenPrefs.CALL_RECORDING, true)) return false;
            // [Antigravity 2026-12-06] Group calls follow the Video call recording mode
            return ZenPrefs.recordingMode(ZenPrefs.of(context), true) != ZenPrefs.RecordingMode.OFF;
        } catch (Throwable failure) {
            ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "java audio check failed, forcing it", failure);
            return true;
        }
    }

    // ---- audio taps (WebRTC audio threads) ----

    public static void onPlayoutInit(int sampleRate, int channels) {
        if (sampleRate >= 8000) playoutRate = sampleRate;
        if (channels >= 1) playoutChannels = channels;
        if (session != null) {
            ZenLog.i(Patch.CALL_RECORDING, TAG, "playout re-init " + sampleRate + "Hz " + channels + "ch");
        }
    }

    public static void onRecordInit(int sampleRate, int channels) {
        if (sampleRate >= 8000) recordRate = sampleRate;
        if (channels >= 1) recordChannels = channels;
        if (session != null) {
            ZenLog.i(Patch.CALL_RECORDING, TAG, "mic re-init " + sampleRate + "Hz " + channels + "ch");
        }
    }

    public static void onPlayoutStop() {
        Session current = session;
        if (current != null) current.offerMarker(Chunk.PLAYOUT_STOP);
    }

    public static void onRecordStop() {
        Session current = session;
        if (current != null) current.offerMarker(Chunk.MIC_STOP);
    }

    public static void onPlayout(ByteBuffer buffer, int bytes) {
        Session current = session;
        if (current == null) return;
        current.offer(Chunk.PLAYOUT, buffer, bytes, playoutRate, playoutChannels);
    }

    public static void onRecorded(ByteBuffer buffer, int bytes) {
        Session current = session;
        if (current == null) return;
        current.offer(Chunk.MIC, buffer, bytes, recordRate, recordChannels);
    }

    // ---- group call lifecycle ----

    public static void onGroupConnected() {
        try {
            trackCallScreen();
            GroupVideoScene.setListening(true);
            synchronized (GroupCallRecorder.class) {
                autoAttempts = 0;
            }
            MAIN.removeCallbacks(AUTO_START);
            MAIN.postDelayed(AUTO_START, AUTO_START_DELAY_MS);
        } catch (Throwable failure) {
            ZenLog.e(Patch.CALL_RECORDING, TAG, "connected hook failed", failure);
        }
    }

    public static void onGroupCallEnd() {
        try {
            stop();
            resetAuto();
            GroupVideoScene.setFrameListener(null);
            GroupVideoScene.setListening(false);
        } catch (Throwable failure) {
            ZenLog.e(Patch.CALL_RECORDING, TAG, "end hook failed", failure);
        }
    }

    static void onCallEnded() {
        stop();
        resetAuto();
        GroupVideoScene.setFrameListener(null);
        GroupVideoScene.setListening(false);
    }

    private static synchronized void resetAuto() {
        autoHandled = false;
        autoAttempts = 0;
        MAIN.removeCallbacks(AUTO_START);
    }

    private static void trackCallScreen() {
        try {
            Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
            CallScreen.ensureRegistered(context);
        } catch (Throwable failure) {
            ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "call screen tracking unavailable", failure);
        }
    }

    private static boolean autoRecordsGroups(Context context) {
        return ZenPrefs.bool(context, ZenPrefs.CALL_RECORDING, true)
            && ZenPrefs.recordingMode(ZenPrefs.of(context), true) == ZenPrefs.RecordingMode.AUTO;
    }

    static boolean isButtonVisible(Context context) {
        if (context == null || !ZenPrefs.bool(context, ZenPrefs.CALL_RECORDING, true)) return false;
        ZenPrefs.RecordingMode mode = ZenPrefs.recordingMode(ZenPrefs.of(context), true);
        return mode == ZenPrefs.RecordingMode.MANUAL || (mode == ZenPrefs.RecordingMode.AUTO && isRecording());
    }

    private static void maybeAutoStart() {
        try {
            synchronized (GroupCallRecorder.class) {
                if (autoHandled || session != null) return;
            }
            Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
            if (context == null || !autoRecordsGroups(context)) return;
            if (!isGroupFlag()) return;
            if (!connected()) {
                boolean retry;
                synchronized (GroupCallRecorder.class) {
                    retry = ++autoAttempts < AUTO_MAX_ATTEMPTS;
                }
                if (retry) MAIN.postDelayed(AUTO_START, AUTO_RETRY_MS);
                else ZenLog.w(Patch.CALL_RECORDING, TAG, "group call not connected, auto-record skipped");
                return;
            }
            synchronized (GroupCallRecorder.class) {
                if (autoHandled || session != null) return;
                autoHandled = true;
            }
            ZenLog.i(Patch.CALL_RECORDING, TAG, "auto-record start");
            start(context);
        } catch (Throwable failure) {
            ZenLog.e(Patch.CALL_RECORDING, TAG, "auto-record failed", failure);
        }
    }

    // ---- state for the in-call button ----

    public static boolean isRecording() {
        return session != null;
    }

    public static long elapsedMs() {
        Session current = session;
        return current == null ? 0 : System.currentTimeMillis() - current.startedAt;
    }

    static void toggle(Context context) {
        try {
            if (isRecording()) {
                stop();
            } else {
                start(context);
            }
        } catch (Throwable failure) {
            ZenLog.e(Patch.CALL_RECORDING, TAG, "toggle failed", failure);
            CallRecorder.toast("Không thể ghi âm cuộc gọi nhóm");
        }
    }

    private static synchronized void start(Context context) {
        if (session != null) return;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        if (!isGroupFlag()) {
            CallRecorder.toast("Không có cuộc gọi nhóm");
            return;
        }
        if (!connected()) {
            CallRecorder.toast("Cuộc gọi chưa kết nối");
            return;
        }
        try {
            File dir = new File(app.getCacheDir(), "zen_call_rec");
            if (!dir.isDirectory() && !dir.mkdirs()) throw new IllegalStateException("cache dir");
            String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            File file = new File(dir, "group_" + stamp + "_" + System.nanoTime() + ".wav");
            CallScreen.ensureRegistered(app);
            GroupVideoScene.setListening(true);
            Session started = new Session(app, file, playoutRate, groupName(), groupOutgoing());
            started.begin();
            session = started;
            autoHandled = true;
            // Start video capture now if a camera is already on, or lazily when a camera turns on mid-call.
            if (Build.VERSION.SDK_INT >= 26) {
                MAIN.post(() -> {
                    if (session != started) return;
                    if (GroupVideoScene.anyCameraOn()) {
                        started.startVideo(app);
                    } else {
                        GroupVideoScene.setFrameListener(() -> MAIN.post(() -> {
                            if (session == started && started.capture == null && GroupVideoScene.anyCameraOn()) {
                                GroupVideoScene.setFrameListener(null);
                                started.startVideo(app);
                            }
                        }));
                    }
                });
            }
            ZenLog.i(Patch.CALL_RECORDING, TAG, "start " + file + " at " + started.mixer.outRate() + "Hz");
        } catch (Throwable failure) {
            ZenLog.e(Patch.CALL_RECORDING, TAG, "start failed", failure);
            CallRecorder.toast("Không thể bắt đầu ghi âm nhóm");
        }
    }

    private static void stop() {
        Session stopped;
        synchronized (GroupCallRecorder.class) {
            stopped = session;
            if (stopped == null) return;
            session = null;
        }
        GroupVideoScene.setFrameListener(null);
        long duration = System.currentTimeMillis() - stopped.startedAt;
        ZenLog.i(Patch.CALL_RECORDING, TAG, "stop after " + duration + " ms");
        stopped.finish();
    }

    // ---- Zalo bridge (reflection) ----

    static boolean isGroupFlag() {
        try {
            Field field = groupFlagField;
            if (field == null) {
                field = Class.forName(GROUP_FLAG_CLASS).getField(GROUP_FLAG);
                groupFlagField = field;
            }
            return field.getBoolean(null);
        } catch (Throwable failure) {
            ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group flag unavailable", failure);
            return false;
        }
    }

    static boolean inGroupCall() {
        return isGroupFlag() && groupPeerInCall();
    }

    private static boolean groupPeerInCall() {
        try {
            Class<?> holder = Class.forName(GROUP_PEER_HOLDER);
            Object peer = holder.getMethod("a").invoke(null);
            return peer != null && Boolean.TRUE.equals(holder.getMethod("b").invoke(peer));
        } catch (Throwable failure) {
            ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group in-call check failed", failure);
            return false;
        }
    }

    private static Object groupModel() {
        try {
            Object callback = Class.forName(GROUP_CALLBACK_HOLDER).getField(GROUP_CALLBACK_FIELD).get(null);
            return callback == null ? null : callback.getClass().getMethod(GROUP_MODEL).invoke(callback);
        } catch (Throwable failure) {
            ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group call model unavailable", failure);
            return null;
        }
    }

    private static boolean connected() {
        Object model = groupModel();
        if (model != null) {
            try {
                if (model.getClass().getField(GROUP_MODEL_STATE).getInt(model) == STATE_CONNECTED) return true;
            } catch (Throwable failure) {
                ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group call state unavailable", failure);
            }
        }
        return groupPeerInCall();
    }

    private static boolean groupOutgoing() {
        try {
            Object model = groupModel();
            return model != null && model.getClass().getField(GROUP_MODEL_OUTGOING).getBoolean(model);
        } catch (Throwable failure) {
            ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group call direction unavailable", failure);
            return false;
        }
    }

    private static String groupName() {
        try {
            Object model = groupModel();
            if (model != null) {
                Object value = model.getClass().getField(GROUP_MODEL_NAME).get(model);
                if (value instanceof String && !((String) value).trim().isEmpty()) return (String) value;
            }
        } catch (Throwable failure) {
            ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group name unavailable, trying group info", failure);
        }
        try {
            Object info = Class.forName(GROUP_INFO_HOLDER).getField("a").get(null);
            Object value = info == null ? null : info.getClass().getField(GROUP_INFO_NAME).get(info);
            return value instanceof String ? (String) value : "";
        } catch (Throwable failure) {
            ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group info name unavailable, recording unnamed", failure);
            return "";
        }
    }

    // ---- recording session ----

    private static final class Chunk {
        static final int PLAYOUT = 0;
        static final int MIC = 1;
        static final int PLAYOUT_STOP = 2;
        static final int MIC_STOP = 3;

        final int kind;
        final byte[] data;
        final int rate;
        final int channels;
        final long atNs;

        Chunk(int kind, byte[] data, int rate, int channels, long atNs) {
            this.kind = kind;
            this.data = data;
            this.rate = rate;
            this.channels = channels;
            this.atNs = atNs;
        }
    }

    private static final class Session implements Runnable {
        final Context app;
        final File file;
        final String name;
        final boolean outgoing;
        final long startedAt = System.currentTimeMillis();
        final long startNs = System.nanoTime();
        final GroupAudioMixer mixer;
        private final ConcurrentLinkedQueue<Chunk> queue = new ConcurrentLinkedQueue<>();
        private final AtomicInteger pending = new AtomicInteger();
        private final AtomicInteger dropped = new AtomicInteger();
        private volatile Thread writer;
        private volatile boolean stopping;
        volatile CallVideoCapture capture;
        volatile PauseTimeline timeline;

        Session(Context app, File file, int rate, String name, boolean outgoing) {
            this.app = app;
            this.file = file;
            this.name = name == null ? "" : name.trim();
            this.outgoing = outgoing;
            this.mixer = new GroupAudioMixer(rate >= 8000 && rate <= 192000 ? rate : DEFAULT_RATE);
        }

        void startVideo(Context context) {
            if (stopping || capture != null) return;
            PauseTimeline pauses = new PauseTimeline(startNs, !CallScreen.isForeground(context));
            CallVideoCapture started = CallVideoCapture.start(context, CodecSupport.videoQuality(context),
                CodecSupport.storedVideoCodec(context), pauses, new GroupVideoScene());
            if (started == null) {
                ZenLog.w(Patch.CALL_RECORDING, TAG, "group video encoder failed, recording audio only");
                return;
            }
            timeline = pauses;
            capture = started;
        }

        void begin() throws IOException {
            try (OutputStream out = new FileOutputStream(file)) {
                out.write(GroupAudioMixer.wavHeader(mixer.outRate(), 0));
            }
            Thread thread = new Thread(this, "ZenGroupCallRec");
            writer = thread;
            thread.start();
        }

        void offer(int kind, ByteBuffer buffer, int bytes, int rate, int channels) {
            try {
                if (buffer == null || bytes <= 0 || stopping) return;
                if (pending.get() >= MAX_PENDING_CHUNKS) {
                    dropped.incrementAndGet();
                    return;
                }
                int length = Math.min(bytes, buffer.capacity());
                byte[] copy = new byte[length];
                ByteBuffer view = buffer.duplicate();
                view.clear();
                view.get(copy, 0, length);
                queue.offer(new Chunk(kind, copy, rate, channels, System.nanoTime()));
                pending.incrementAndGet();
                Thread thread = writer;
                if (thread != null) LockSupport.unpark(thread);
            } catch (Throwable failure) {
                ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "audio tap failed", failure);
            }
        }

        void offerMarker(int kind) {
            try {
                if (stopping) return;
                queue.offer(new Chunk(kind, null, 0, 0, System.nanoTime()));
                pending.incrementAndGet();
            } catch (Throwable failure) {
                ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "audio marker failed", failure);
            }
        }

        void finish() {
            stopping = true;
            CallVideoCapture video = capture;
            if (video != null) video.halt();
            Thread thread = writer;
            if (thread != null) LockSupport.unpark(thread);
        }

        @Override public void run() {
            long data = 0;
            long playoutChunks = 0;
            long micChunks = 0;
            long padded = 0;
            boolean afterStop = false;
            int rate = mixer.outRate();
            try (OutputStream out = new BufferedOutputStream(new FileOutputStream(file, true), 64 * 1024)) {
                while (true) {
                    Chunk chunk = queue.poll();
                    if (chunk == null) {
                        if (stopping && queue.isEmpty()) break;
                        LockSupport.parkNanos(20_000_000L);
                        continue;
                    }
                    pending.decrementAndGet();
                    switch (chunk.kind) {
                        case Chunk.PLAYOUT: {
                            long samples = chunk.data.length / 2L / Math.max(1, chunk.channels) * rate
                                / Math.max(1, chunk.rate);
                            long expected = (chunk.atNs - startNs) * rate / 1_000_000_000L - samples;
                            long lag = expected - data / 2;
                            if (lag > 0 && (afterStop ? lag > rate / 50 : capture != null && lag > rate / 2)) {
                                long bytes = lag * 2;
                                padded += bytes;
                                data += bytes;
                                byte[] zeros = new byte[(int) Math.min(bytes, 64 * 1024)];
                                while (bytes > 0) {
                                    int part = (int) Math.min(bytes, zeros.length);
                                    out.write(zeros, 0, part);
                                    bytes -= part;
                                }
                            }
                            afterStop = false;
                            int length = mixer.mixPlayout(chunk.data, chunk.data.length, chunk.rate, chunk.channels);
                            out.write(mixer.output(), 0, length);
                            data += length;
                            playoutChunks++;
                            break;
                        }
                        case Chunk.MIC:
                            mixer.pushMic(chunk.data, chunk.data.length, chunk.rate, chunk.channels);
                            micChunks++;
                            break;
                        case Chunk.MIC_STOP:
                            mixer.clearMic();
                            break;
                        case Chunk.PLAYOUT_STOP:
                            afterStop = true;
                            break;
                        default:
                            break;
                    }
                }
            } catch (Throwable failure) {
                ZenLog.e(Patch.CALL_RECORDING, TAG, "writing the group recording failed", failure);
            }
            ZenLog.i(Patch.CALL_RECORDING, TAG, "wrote " + data + " bytes (" + playoutChunks + " playout, "
                + micChunks + " mic chunks, " + mixer.micDropped() + " mic samples and " + dropped.get()
                + " chunks dropped, " + padded + " bytes of silence)");
            try (RandomAccessFile wav = new RandomAccessFile(file, "rw")) {
                wav.seek(0);
                wav.write(GroupAudioMixer.wavHeader(mixer.outRate(), data));
            } catch (Throwable failure) {
                ZenLog.e(Patch.CALL_RECORDING, TAG, "finishing the WAV header failed", failure);
            }
            if (data == 0) {
                ZenLog.w(Patch.CALL_RECORDING, TAG, "no group call audio arrived (Java audio not active?)");
            }
            String displayName = name.isEmpty() ? "Nhom" : ("Nhom_" + name);
            long when = System.currentTimeMillis();
            CallVideoCapture video = capture;
            PauseTimeline pauses = timeline;
            long[] cuts = null;
            if (pauses != null) {
                boolean wasPaused = pauses.isPaused();
                if (wasPaused) pauses.resume(System.nanoTime());
                cuts = pauses.cuts();
                if (wasPaused && cuts.length > 0) cuts[cuts.length - 1] = Long.MAX_VALUE;
            }
            try {
                if (video != null) {
                    File picture = null;
                    try {
                        picture = video.finish().file;
                        if (picture != null && app != null) {
                            String filename = (outgoing ? "@out@" : "@in@")
                                + RecordingSaver.fileBase(app, displayName, outgoing, when) + "_" + System.nanoTime() + ".mp4";
                            if (VideoRecordingSaver.save(app, file, picture, filename, cuts, MIN_DURATION_MS)) {
                                //noinspection ResultOfMethodCallIgnored
                                file.delete();
                                return;
                            }
                        }
                    } catch (Exception failure) {
                        ZenLog.w(Patch.CALL_RECORDING, TAG, "group MP4 save failed; keeping audio", failure);
                    } finally {
                        if (picture != null) //noinspection ResultOfMethodCallIgnored
                            picture.delete();
                    }
                }
                RecordingSaver.save(file, displayName, "", outgoing, when, MIN_DURATION_MS);
            } catch (Throwable failure) {
                ZenLog.e(Patch.CALL_RECORDING, TAG, "save failed", failure);
                CallRecorder.toast("Lưu bản ghi nhóm thất bại");
            }
        }
    }
}
