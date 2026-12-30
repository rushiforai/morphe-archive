package app.template.extension.zalo.call;

import android.content.Context;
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

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Process-wide group call recorder.
 *
 * <p>Zalo's native recorder (PeerJNI.zrtc_peer_start_record_audio) only exists for 1-1 calls, and the
 * group handle must never be passed to it (it is a GroupCallPeer, not a zrtc Peer: memory corruption).
 * Instead the patch makes WebRTC use its Java audio path during group calls ({@link #forceJavaAudio})
 * and taps the two Java buffers: the playout buffer (remote voices, mixed) and the mic buffer (own
 * voice). A writer thread mixes them with {@link GroupAudioMixer} into a WAV in the cache, which then
 * goes through the same {@link RecordingSaver} pipeline as 1-1 recordings (folder, codec, progress popup).
 *
 * <p>Video (option "Ghi hình video call", shared with 1-1): when a camera shows on the group call screen at
 * the start, the tiles on screen are recorded with {@link GroupVideoScene} and the recording is saved as
 * mp4. A camera that turns on later saves the audio so far as m4a and continues as a new mp4 (right after
 * the start the video is simply added to the running recording instead). Like 1-1 video recordings, a
 * video recording pauses while the call screen is not shown full screen. The WAV is kept on the wall
 * clock (gaps of WebRTC's audio re-inits are filled with silence) so it stays in sync with the video.
 *
 * <p>The audio taps run on WebRTC's audio threads every 10 ms: while nothing records they return after
 * one volatile read; while recording they only copy the buffer into a lock-free queue. They never throw
 * or block.
 *
 * <p>Every path here checks the group flag first and never touches the 1-1 helpers of
 * {@link CallRecorder} (l13 peer handle, u8t call model): during a group call those still hold the last
 * 1-1 call.
 */
public final class GroupCallRecorder {
    private GroupCallRecorder() { }

    private static final String TAG = "GroupCallRecorder";
    private static final long MIN_DURATION_MS = 2000;

    // Obfuscated Zalo 26.12.01 names, kept in one place (checked by CallRecordingPatch at patch time).
    private static final String GROUP_FLAG_CLASS = "f9t";   // static boolean B: the current call is a group call
    private static final String GROUP_FLAG = "B";
    private static final String GROUP_CALLBACK_HOLDER = "p2w"; // static final q2w a
    private static final String GROUP_CALLBACK_FIELD = "a";
    private static final String GROUP_MODEL = "a";           // q2w.a() -> g5c (synchronized)
    private static final String GROUP_MODEL_STATE = "H";     // int, 5 = connected
    private static final String GROUP_MODEL_NAME = "j";      // String group name
    private static final String GROUP_MODEL_OUTGOING = "J";  // boolean
    private static final String GROUP_PEER_HOLDER = "h5c";   // static a() -> h5c, b() -> in call
    private static final String GROUP_INFO_HOLDER = "fat";   // static final hat a
    private static final String GROUP_INFO_NAME = "h";       // hat.h String group name
    private static final String GROUP_INFO_ID = "t";         // hat.t int group id, 0 for a call outside a group
    private static final String GROUP_INFO_CALL_ID = "y";    // hat.y int call id, the "callId" of the call's chat message
    private static final int STATE_CONNECTED = 5;

    /** Default when no initPlayout was seen yet; what Zalo used in every observed group call. */
    private static final int DEFAULT_RATE = 48000;
    /** Queued chunks (10 ms each) before new ones are dropped: the writer thread is stuck. */
    private static final int MAX_PENDING_CHUNKS = 500;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    // Format of the WebRTC Java audio buffers, from the init hooks (also while not recording).
    private static volatile int playoutRate = DEFAULT_RATE;
    private static volatile int playoutChannels = 1;
    private static volatile int recordRate = DEFAULT_RATE;
    private static volatile int recordChannels = 1;

    /** The running recording, or null. The only field the audio taps read. */
    private static volatile Session session;
    /** The current group call already had its one auto-start chance (or was recorded by hand). */
    private static boolean autoHandled;
    private static int autoAttempts;
    private static final long AUTO_START_DELAY_MS = 300;
    private static final long AUTO_RETRY_MS = 500;
    private static final int AUTO_MAX_ATTEMPTS = 10;
    private static final Runnable AUTO_START = GroupCallRecorder::maybeAutoStart;

    private static volatile Field groupFlagField;

    /** A camera turning on this soon after the start joins the running recording instead of splitting it. */
    private static final long VIDEO_JOIN_WINDOW_MS = 10_000;
    private static final long VIDEO_CHECK_INTERVAL_NS = 1_000_000_000L;
    private static volatile long lastVideoCheck;
    private static final Runnable VIDEO_CHECK = GroupCallRecorder::checkVideoSwitch;
    /** Render hook thread: a frame arrived while an audio-only recording waits for a camera. */
    private static final Runnable FRAME_LISTENER = () -> {
        Session current = session;
        if (current == null || !current.awaitingVideo) return;
        long now = System.nanoTime();
        if (now - lastVideoCheck < VIDEO_CHECK_INTERVAL_NS) return;
        lastVideoCheck = now;
        MAIN.post(VIDEO_CHECK);
    };

    // ---- Java audio switch (WebRtcAudioManager / WebRtcAudioUtils hooks) ----

    /**
     * Hook in WebRtcAudioManager.isLowLatencyOutputSupported() and
     * WebRtcAudioUtils.deviceIsBlacklistedForOpenSLESUsage(), with the group flag read by the hook.
     * True makes WebRTC build its audio module on the Java AudioTrack/AudioRecord path, which the
     * recorder can tap. Only for group calls; 1-1 calls keep OpenSL ES and the native recorder.
     * Skipped when call recording is fully off (no button and no group auto-record).
     */
    public static boolean forceJavaAudio(boolean groupCall) {
        if (!groupCall) return false;
        try {
            Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
            if (context == null) return true;
            return NezumiPrefs.bool(context, NezumiPrefs.CALL_RECORDING, true) || autoRecordsGroups(context);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "java audio check failed, forcing it", failure);
            return true;
        }
    }

    // ---- audio taps (WebRTC audio threads) ----

    /** WebRtcAudioTrack.initPlayout(sampleRate, channels). */
    public static void onPlayoutInit(int sampleRate, int channels) {
        if (sampleRate >= 8000) playoutRate = sampleRate;
        if (channels >= 1) playoutChannels = channels;
        if (session != null) {
            NezumiLog.i(Patch.CALL_RECORDING, TAG, "playout re-init " + sampleRate + "Hz " + channels + "ch");
        }
    }

    /** WebRtcAudioRecord.initRecording(sampleRate, channels, source). */
    public static void onRecordInit(int sampleRate, int channels) {
        if (sampleRate >= 8000) recordRate = sampleRate;
        if (channels >= 1) recordChannels = channels;
        if (session != null) {
            NezumiLog.i(Patch.CALL_RECORDING, TAG, "mic re-init " + sampleRate + "Hz " + channels + "ch");
        }
    }

    /** WebRtcAudioTrack.stopPlayout(): the audio module is torn down (also between re-inits). */
    public static void onPlayoutStop() {
        Session current = session;
        if (current != null) current.offerMarker(Chunk.PLAYOUT_STOP);
    }

    /** WebRtcAudioRecord.stopRecording(): drop queued mic audio so a re-init does not mix stale audio. */
    public static void onRecordStop() {
        Session current = session;
        if (current != null) current.offerMarker(Chunk.MIC_STOP);
    }

    /** AudioTrackThread.run, right after nativeGetPlayoutData filled {@code buffer} with {@code bytes}. */
    public static void onPlayout(ByteBuffer buffer, int bytes) {
        Session current = session;
        if (current == null) return;
        current.offer(Chunk.PLAYOUT, buffer, bytes, playoutRate, playoutChannels);
    }

    /** AudioRecordThread.run, right before nativeDataIsRecorded gets the {@code bytes} read into {@code buffer}. */
    public static void onRecorded(ByteBuffer buffer, int bytes) {
        Session current = session;
        if (current == null) return;
        current.offer(Chunk.MIC, buffer, bytes, recordRate, recordChannels);
    }

    // ---- group call lifecycle (q2w hooks) ----

    /** q2w.onCallConfirmed / onCallJoinMeetingSuccess: the group call is (about to be) connected. */
    public static void onGroupConnected() {
        try {
            trackCallScreen();
            listenForVideo(true);
            synchronized (GroupCallRecorder.class) {
                autoAttempts = 0;
            }
            MAIN.removeCallbacks(AUTO_START);
            MAIN.postDelayed(AUTO_START, AUTO_START_DELAY_MS);
        } catch (Throwable failure) {
            NezumiLog.e(Patch.CALL_RECORDING, TAG, "connected hook failed", failure);
        }
    }

    /** q2w.onCallEnd: stop and save. */
    public static void onGroupCallEnd() {
        try {
            stop();
            listenForVideo(false);
            resetAuto();
            RecordingProgressUi.onCallEnded();
        } catch (Throwable failure) {
            NezumiLog.e(Patch.CALL_RECORDING, TAG, "end hook failed", failure);
        }
    }

    /** Safety net from CallService.onDestroy (through {@link CallRecorder#onCallEnded()}). */
    static void onCallEnded() {
        stop();
        listenForVideo(false);
        resetAuto();
    }

    private static synchronized void resetAuto() {
        autoHandled = false;
        autoAttempts = 0;
        MAIN.removeCallbacks(AUTO_START);
    }

    /** Tracks which tile renderers get frames during the whole group call, so the start knows about cameras. */
    private static void listenForVideo(boolean on) {
        GroupVideoScene.setFrameListener(on ? FRAME_LISTENER : null);
        GroupVideoScene.setListening(on);
    }

    private static void trackCallScreen() {
        try {
            Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
            CallScreen.ensureRegistered(context);
            RecordingProgressUi.ensureStarted(context);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "call screen tracking unavailable", failure);
        }
    }

    private static boolean autoRecordsGroups(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.CALL_RECORDING_AUTO, false)
            && NezumiPrefs.bool(context, NezumiPrefs.CALL_RECORDING_AUTO_GROUP, false);
    }

    /** Auto-record: start once per group call, once it is connected, if "Group calls" is on. */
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
                else NezumiLog.w(Patch.CALL_RECORDING, TAG, "group call not connected, auto-record skipped");
                return;
            }
            synchronized (GroupCallRecorder.class) {
                if (autoHandled || session != null) return;
                autoHandled = true;
            }
            NezumiLog.i(Patch.CALL_RECORDING, TAG, "auto-record start");
            start(context);
        } catch (Throwable failure) {
            NezumiLog.e(Patch.CALL_RECORDING, TAG, "auto-record failed", failure);
        }
    }

    // ---- state for the in-call button ----

    public static boolean isRecording() {
        return session != null;
    }

    /** Recording time so far; for video recordings only the time actually recorded (pauses excluded). */
    public static long elapsedMs() {
        Session current = session;
        if (current == null) return 0;
        PauseTimeline pauses = current.timeline;
        if (pauses != null && current.capture != null) return pauses.recordedNs(System.nanoTime()) / 1_000_000L;
        return System.currentTimeMillis() - current.startedAt;
    }

    /** A video recording waiting for the call screen to be full screen again. */
    public static boolean isPaused() {
        Session current = session;
        return current != null && current.capture != null && current.timeline.isPaused();
    }

    /** Tap handler of the record button on GroupCallActivity. */
    static void toggle(Context context) {
        try {
            if (isRecording()) {
                stop();
            } else {
                start(context);
            }
        } catch (Throwable failure) {
            NezumiLog.e(Patch.CALL_RECORDING, TAG, "toggle failed", failure);
            CallRecorder.toast("Không thể ghi âm cuộc gọi");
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
            CallScreen.ensureRegistered(app);
            if (!GroupVideoScene.isListening()) listenForVideo(true); // connected hook missed
            boolean videoOption = NezumiPrefs.bool(app, NezumiPrefs.CALL_RECORDING_VIDEO, true);
            Session started = new Session(newWav(app), playoutRate, groupName(), groupOutgoing());
            started.begin();
            if (videoOption) {
                if (GroupVideoScene.anyCameraOn()) started.startVideo(app);
                else started.awaitingVideo = true;
            }
            session = started;
            // A manual stop later in this call must not be undone by auto-record.
            autoHandled = true;
            NezumiLog.i(Patch.CALL_RECORDING, TAG, "start " + started.file + " at " + started.mixer.outRate() + "Hz"
                + (started.capture != null ? " with video" : started.awaitingVideo ? ", waiting for a camera" : ""));
        } catch (Throwable failure) {
            NezumiLog.e(Patch.CALL_RECORDING, TAG, "start failed", failure);
            CallRecorder.toast("Không thể bắt đầu ghi âm");
        }
    }

    private static File newWav(Context app) {
        File dir = new File(app.getCacheDir(), "nezumi_call_rec");
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IllegalStateException("cache dir");
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        // Unique: a switch to video starts a new file while the previous one is still being saved.
        File file = new File(dir, "group_" + stamp + ".wav");
        for (int suffix = 2; file.exists(); suffix++) file = new File(dir, "group_" + stamp + "_" + suffix + ".wav");
        return file;
    }

    /**
     * An audio-only recording and a camera now shows (main thread): shortly after the start the video joins
     * the running recording; later the audio so far is saved as m4a and a new mp4 recording continues.
     */
    private static void checkVideoSwitch() {
        try {
            Session current = session;
            if (current == null || !current.awaitingVideo || !GroupVideoScene.anyCameraOn()) return;
            Context app = ZaloEnv.appContext(Patch.CALL_RECORDING);
            if (app == null) return;
            if (System.currentTimeMillis() - current.startedAt < VIDEO_JOIN_WINDOW_MS) {
                synchronized (GroupCallRecorder.class) {
                    if (session != current || !current.awaitingVideo) return;
                    current.awaitingVideo = false;
                    current.startVideo(app);
                }
                NezumiLog.i(Patch.CALL_RECORDING, TAG, "camera on right after the start, recording video too");
                return;
            }
            Session next;
            synchronized (GroupCallRecorder.class) {
                if (session != current || !current.awaitingVideo) return;
                current.awaitingVideo = false;
                next = new Session(newWav(app), current.mixer.outRate(), current.name, current.outgoing);
                next.begin();
                next.startVideo(app);
                session = next;
            }
            NezumiLog.i(Patch.CALL_RECORDING, TAG, "camera turned on, saving the audio so far and continuing as mp4");
            finish(current);
            CallRecorder.toast("Đã chuyển sang ghi hình cuộc gọi nhóm");
        } catch (Throwable failure) {
            NezumiLog.e(Patch.CALL_RECORDING, TAG, "switch to video failed", failure);
        }
    }

    private static void stop() {
        Session stopped;
        synchronized (GroupCallRecorder.class) {
            stopped = session;
            if (stopped == null) return;
            session = null;
        }
        MAIN.removeCallbacks(VIDEO_CHECK);
        finish(stopped);
    }

    /** Stops a session that no longer gets audio and saves it (video muxed in when it has one). */
    private static void finish(Session stopped) {
        long stopNs = System.nanoTime();
        CallVideoCapture capture = stopped.capture;
        PauseTimeline pauses = stopped.timeline;
        if (capture != null) capture.halt();
        long duration = System.currentTimeMillis() - stopped.startedAt;
        NezumiLog.i(Patch.CALL_RECORDING, TAG, "stop after " + duration + " ms");
        RecordingSaver.Job job = new RecordingSaver.Job();
        job.wav = stopped.file;
        job.peerName = stopped.name;
        job.group = true;
        job.chatUid = stopped.chatUid;
        job.callId = stopped.callId;
        job.outgoing = stopped.outgoing;
        job.when = System.currentTimeMillis();
        job.startedAt = job.when - duration;
        job.minDurationMs = MIN_DURATION_MS;
        job.videoFailed = stopped.videoFailed;
        if (capture != null) {
            if (pauses.isPaused()) pauses.resume(stopNs); // close the last pause at the stop
            job.cuts = pauses.cuts();
            job.recordedMs = pauses.recordedNs(stopNs) / 1_000_000L;
            if (job.cuts.length > 0 && job.cuts[job.cuts.length - 1] >= stopNs - pauses.startNs()) {
                job.cuts[job.cuts.length - 1] = Long.MAX_VALUE; // paused until the end: cut the WAV tail too
            }
        }
        Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
        RecordingProgressUi.ensureStarted(context);
        // Group recordings are not auto-sent (yet), so the popup does not announce a send step.
        RecordingProgress.Job progress = RecordingProgress.INSTANCE.begin(capture != null, stopped.name,
            job.recordedMs >= 0 ? job.recordedMs : duration, false);
        progress.start(capture != null ? RecordingProgress.Step.FINISH_VIDEO : RecordingProgress.Step.FINISH_AUDIO);
        job.progress = progress;
        if (capture == null) {
            stopped.finish(job);
            return;
        }
        new Thread(() -> {
            try {
                CallVideoCapture.Result result = capture.finish();
                if (capture.codecFallback() && result.file != null) {
                    progress.codecFallback(RecordingProgress.Step.FINISH_VIDEO);
                }
                job.video = result.file;
                job.videoFailed |= result.failed;
            } catch (Throwable failure) {
                NezumiLog.e(Patch.CALL_RECORDING, TAG, "finishing the group video failed", failure);
                job.videoFailed = true;
            }
            stopped.finish(job);
        }, "NezumiGroupVideoStop").start();
    }

    // ---- Zalo bridge (reflection) ----

    /** f9t.B: Zalo's "current call is a group call" flag. */
    static boolean isGroupFlag() {
        try {
            Field field = groupFlagField;
            if (field == null) {
                field = Class.forName(GROUP_FLAG_CLASS).getField(GROUP_FLAG);
                groupFlagField = field;
            }
            return field.getBoolean(null);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group flag unavailable", failure);
            return false;
        }
    }

    /** A group call is in progress: the group flag and the native group peer agree. */
    static boolean inGroupCall() {
        return isGroupFlag() && groupPeerInCall();
    }

    /** h5c.a().b(): GroupCallPeerJNI.group_call_peer_is_in_call on the current group handle (read only). */
    private static boolean groupPeerInCall() {
        try {
            Class<?> holder = Class.forName(GROUP_PEER_HOLDER);
            Object peer = holder.getMethod("a").invoke(null);
            return peer != null && Boolean.TRUE.equals(holder.getMethod("b").invoke(peer));
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group in-call check failed", failure);
            return false;
        }
    }

    /** q2w.a(): the group call model (g5c), or null. */
    private static Object groupModel() {
        try {
            Object callback = Class.forName(GROUP_CALLBACK_HOLDER).getField(GROUP_CALLBACK_FIELD).get(null);
            return callback == null ? null : callback.getClass().getMethod(GROUP_MODEL).invoke(callback);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group call model unavailable", failure);
            return null;
        }
    }

    /** g5c.H == 5 (connected), else the native group peer's in-call state. */
    private static boolean connected() {
        Object model = groupModel();
        if (model != null) {
            try {
                if (model.getClass().getField(GROUP_MODEL_STATE).getInt(model) == STATE_CONNECTED) return true;
            } catch (Throwable failure) {
                NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group call state unavailable", failure);
            }
        }
        return groupPeerInCall();
    }

    private static boolean groupOutgoing() {
        try {
            Object model = groupModel();
            return model != null && model.getClass().getField(GROUP_MODEL_OUTGOING).getBoolean(model);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group call direction unavailable", failure);
            return false;
        }
    }

    /** The group's name: g5c.j, else fat.a.h; empty when neither is known. */
    private static String groupName() {
        try {
            Object model = groupModel();
            if (model != null) {
                Object value = model.getClass().getField(GROUP_MODEL_NAME).get(model);
                if (value instanceof String && !((String) value).trim().isEmpty()) return (String) value;
            }
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group name unavailable, trying group info", failure);
        }
        try {
            Object info = Class.forName(GROUP_INFO_HOLDER).getField("a").get(null);
            Object value = info == null ? null : info.getClass().getField(GROUP_INFO_NAME).get(info);
            return value instanceof String ? (String) value : "";
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group info name unavailable, recording unnamed", failure);
            return "";
        }
    }

    /** {@code group_<id>}, or null for a call outside a group. */
    private static String groupChatUid() {
        int id = groupInfo(GROUP_INFO_ID);
        return id > 0 ? "group_" + id : null;
    }

    /** An int field of the current group call, 0 when it cannot be read. */
    private static int groupInfo(String field) {
        try {
            Object info = Class.forName(GROUP_INFO_HOLDER).getField("a").get(null);
            return info == null ? 0 : info.getClass().getField(field).getInt(info);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group call ids unavailable, recording not listed", failure);
            return 0;
        }
    }

    // ---- recording session ----

    /** One 10 ms buffer (or marker) handed from an audio thread to the writer thread. */
    private static final class Chunk {
        static final int PLAYOUT = 0;
        static final int MIC = 1;
        static final int PLAYOUT_STOP = 2;
        static final int MIC_STOP = 3;

        final int kind;
        final byte[] data;
        final int rate;
        final int channels;
        final long atNs = System.nanoTime();

        Chunk(int kind, byte[] data, int rate, int channels) {
            this.kind = kind;
            this.data = data;
            this.rate = rate;
            this.channels = channels;
        }
    }

    /**
     * One continuous recording. It outlives WebRTC's audio-module re-inits (2-3 per call): stop/init only
     * pause the buffers, the gap is filled with silence, and a changed rate is converted to the rate chosen
     * at start.
     */
    private static final class Session implements Runnable {
        final File file;
        final String name;
        final boolean outgoing;
        /** Read now, while the call is up. */
        final String chatUid = groupChatUid();
        final int callId = groupInfo(GROUP_INFO_CALL_ID);
        final long startedAt = System.currentTimeMillis();
        /** WAV time zero ({@link System#nanoTime()}); the video timeline uses the same origin. */
        final long startNs = System.nanoTime();
        final GroupAudioMixer mixer;
        /** Video track, or null (audio only). Set once, before or while the session records. */
        volatile CallVideoCapture capture;
        volatile PauseTimeline timeline;
        volatile boolean videoFailed;
        /** Audio-only so far; a camera turning on switches to video ({@link #checkVideoSwitch}). */
        volatile boolean awaitingVideo;
        private final ConcurrentLinkedQueue<Chunk> queue = new ConcurrentLinkedQueue<>();
        private final AtomicInteger pending = new AtomicInteger();
        private final AtomicInteger dropped = new AtomicInteger();
        private volatile Thread writer;
        private volatile RecordingSaver.Job finishJob;

        Session(File file, int rate, String name, boolean outgoing) {
            this.file = file;
            this.name = name;
            this.outgoing = outgoing;
            this.mixer = new GroupAudioMixer(rate >= 8000 && rate <= 192000 ? rate : DEFAULT_RATE);
        }

        /** Starts the video track: the tiles on screen, paused while the call screen is not full screen. */
        void startVideo(Context app) {
            PauseTimeline pauses = new PauseTimeline(startNs, !CallScreen.isForeground(app));
            // Same origin as the WAV: a video joining after the start begins at its offset in the audio.
            int quality = NezumiPrefs.integer(app, NezumiPrefs.CALL_RECORDING_VIDEO_QUALITY,
                CallVideoCapture.DEFAULT_QUALITY);
            CallVideoCapture started = CallVideoCapture.start(app, quality, CodecSupport.storedVideoCodec(app), name,
                pauses, new GroupVideoScene(NezumiPrefs.bool(app, NezumiPrefs.CALL_RECORDING_REMOTE_ONLY, false)));
            if (started == null) {
                videoFailed = true;
                NezumiLog.w(Patch.CALL_RECORDING, TAG, "group video encoder failed, recording audio only");
                return;
            }
            timeline = pauses;
            capture = started;
        }

        /** Creates the WAV (header patched at the end) and starts the writer. */
        void begin() throws IOException {
            try (OutputStream out = new FileOutputStream(file)) {
                out.write(GroupAudioMixer.wavHeader(mixer.outRate(), 0));
            }
            Thread thread = new Thread(this, "NezumiGroupCallRec");
            writer = thread;
            thread.start();
        }

        /** Audio thread: copy and queue; never throws or blocks. */
        void offer(int kind, ByteBuffer buffer, int bytes, int rate, int channels) {
            try {
                if (buffer == null || bytes <= 0 || finishJob != null) return;
                if (pending.get() >= MAX_PENDING_CHUNKS) {
                    dropped.incrementAndGet();
                    return;
                }
                int length = Math.min(bytes, buffer.capacity());
                byte[] copy = new byte[length];
                // A duplicate, so the position WebRTC passes to AudioTrack.write stays untouched.
                ByteBuffer view = buffer.duplicate();
                view.clear();
                view.get(copy, 0, length);
                queue.offer(new Chunk(kind, copy, rate, channels));
                pending.incrementAndGet();
                Thread thread = writer;
                if (thread != null) LockSupport.unpark(thread);
            } catch (Throwable failure) {
                NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "audio tap failed", failure);
            }
        }

        void offerMarker(int kind) {
            try {
                if (finishJob != null) return;
                queue.offer(new Chunk(kind, null, 0, 0));
                pending.incrementAndGet();
            } catch (Throwable failure) {
                NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "audio marker failed", failure);
            }
        }

        /** Stops taking audio; the writer drains the queue, closes the WAV and saves it with {@code job}. */
        void finish(RecordingSaver.Job job) {
            finishJob = job;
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
                        if (finishJob != null && queue.isEmpty()) break;
                        LockSupport.parkNanos(20_000_000L);
                        continue;
                    }
                    pending.decrementAndGet();
                    switch (chunk.kind) {
                        case Chunk.PLAYOUT: {
                            // Keep the WAV on the wall clock: fill the gap of an audio re-init (or a lag
                            // of a video recording) with silence, so audio and video stay in sync.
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
                NezumiLog.e(Patch.CALL_RECORDING, TAG, "writing the group recording failed", failure);
            }
            NezumiLog.i(Patch.CALL_RECORDING, TAG, "wrote " + data + " bytes (" + playoutChunks + " playout, "
                + micChunks + " mic chunks, " + mixer.micDropped() + " mic samples and " + dropped.get()
                + " chunks dropped, " + padded + " bytes of silence)");
            try (RandomAccessFile wav = new RandomAccessFile(file, "rw")) {
                wav.seek(0);
                wav.write(GroupAudioMixer.wavHeader(mixer.outRate(), data));
            } catch (Throwable failure) {
                NezumiLog.e(Patch.CALL_RECORDING, TAG, "finishing the WAV header failed", failure);
            }
            RecordingSaver.Job job = finishJob;
            try {
                if (data == 0) NezumiLog.w(Patch.CALL_RECORDING, TAG, "no group call audio arrived (Java audio not active?)");
                RecordingSaver.save(job);
            } catch (Throwable failure) {
                NezumiLog.e(Patch.CALL_RECORDING, TAG, "save failed", failure);
                job.progress.saveFailed(null);
                RecordingProgressUi.toastIfHidden("Lưu bản ghi thất bại");
            }
        }
    }
}
