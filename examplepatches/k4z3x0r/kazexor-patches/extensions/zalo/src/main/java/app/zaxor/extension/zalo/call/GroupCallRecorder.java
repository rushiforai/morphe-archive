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
import android.os.Handler;
import android.os.Looper;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;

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
 * {@link CallRecorder} (dx2 peer handle, ums call model): during a group call those still hold the last
 * 1-1 call.
 */
public final class GroupCallRecorder {
    private GroupCallRecorder() { }

    private static final String TAG = "GroupCallRecorder";
    private static final long MIN_DURATION_MS = 2000;

    // Baked at patch time when resolved structurally (26.12.01 defaults for standalone JVM tests).
    private static String bakedGroupCallbackHolder() { return "p2w"; }
    private static String bakedGroupPeerHolder() { return "h5c"; }
    private static String bakedGroupInfoHolder() { return "fat"; }
    private static String bakedGroupInfoNameField() { return "h"; }
    private static String bakedGroupInfoIdField() { return "t"; }

    private static final String GROUP_FLAG_CLASS = "f9t";   // static boolean B: the current call is a group call
    private static final String GROUP_FLAG = "B";
    private static final String GROUP_CALLBACK_FIELD = "a";
    private static final String GROUP_MODEL = "a";           // callback.a() -> groupModel (synchronized)
    private static final String GROUP_MODEL_STATE = "H";     // int, 5 = connected
    private static final String GROUP_MODEL_NAME = "j";      // String group name
    private static final String GROUP_MODEL_OUTGOING = "J";  // boolean
    private static final int STATE_CONNECTED = 5;

    /** Default when no initPlayout was seen yet; what Zalo used in every observed call. */
    private static final int DEFAULT_RATE = JavaAudioCaptureSession.DEFAULT_RATE;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** The running group recording session, or null. */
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
     * True makes WebRTC build its audio module on the Java AudioTrack/AudioRecord path, which
     * {@link JavaAudioCaptureSession} taps for BOTH 1-1 calls and group calls — completely avoiding
     * Zalo's crashing native {@code webrtc::FileRecorderImpl::RecordMixAudioToFile}.
     * Skipped when call recording is fully off (button off and auto-record off for this call kind).
     */
    /** 0-arg hook entry reading Zalo's cached group-call flag internally (zero hardcoded field descriptor in Smali). */
    public static boolean forceJavaAudio() {
        return forceJavaAudio(isGroupFlag());
    }

    public static boolean forceJavaAudio(boolean groupCall) {
        try {
            Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
            if (context == null) return true;
            boolean buttonOn = ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING, true);
            boolean autoOn = ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING_AUTO, false);
            boolean autoVoice = ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING_AUTO_VOICE, true);
            boolean autoVideo = ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING_AUTO_VIDEO, true);
            boolean autoGroup = ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING_AUTO_GROUP, false);
            return shouldForceJavaAudio(groupCall, buttonOn, autoOn, autoVoice, autoVideo, autoGroup);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "java audio check failed, forcing it", failure);
            return true;
        }
    }

    /** Pure-JVM decision helper for forcing WebRTC's safe Java AudioTrack/AudioRecord path. */
    static boolean shouldForceJavaAudio(boolean groupCall, boolean buttonOn, boolean autoOn,
            boolean autoVoice, boolean autoVideo, boolean autoGroup) {
        if (buttonOn) return true;
        if (!autoOn) return false;
        return groupCall ? autoGroup : (autoVoice || autoVideo);
    }

    // ---- audio taps (WebRTC audio threads, delegated to shared JavaAudioCaptureSession) ----

    /** WebRtcAudioTrack.initPlayout(sampleRate, channels). */
    public static void onPlayoutInit(int sampleRate, int channels) {
        JavaAudioCaptureSession.onPlayoutInit(sampleRate, channels);
    }

    /** WebRtcAudioRecord.initRecording(sampleRate, channels, source). */
    public static void onRecordInit(int sampleRate, int channels) {
        JavaAudioCaptureSession.onRecordInit(sampleRate, channels);
    }

    /** WebRtcAudioTrack.stopPlayout(): the audio module is torn down (also between re-inits). */
    public static void onPlayoutStop() {
        JavaAudioCaptureSession.onPlayoutStop();
    }

    /** WebRtcAudioRecord.stopRecording(): drop queued mic audio so a re-init does not mix stale audio. */
    public static void onRecordStop() {
        JavaAudioCaptureSession.onRecordStop();
    }

    /** AudioTrackThread.run, right after nativeGetPlayoutData filled {@code buffer} with {@code bytes}. */
    public static void onPlayout(ByteBuffer buffer, int bytes) {
        JavaAudioCaptureSession.onPlayout(buffer, bytes);
    }

    /** AudioRecordThread.run, right before nativeDataIsRecorded gets the {@code bytes} read into {@code buffer}. */
    public static void onRecorded(ByteBuffer buffer, int bytes) {
        JavaAudioCaptureSession.onRecorded(buffer, bytes);
    }

    // ---- group call lifecycle (cfv hooks) ----

    /** cfv.onCallConfirmed / onCallJoinMeetingSuccess: the group call is (about to be) connected. */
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
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "connected hook failed", failure);
        }
    }

    /** cfv.onCallEnd: stop and save. */
    public static void onGroupCallEnd() {
        try {
            stop();
            listenForVideo(false);
            resetAuto();
            RecordingProgressUi.onCallEnded();
        } catch (Throwable failure) {
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "end hook failed", failure);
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
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "call screen tracking unavailable", failure);
        }
    }

    private static boolean autoRecordsGroups(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING_AUTO, false)
            && ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING_AUTO_GROUP, false);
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
                else ZaxorLog.w(Patch.CALL_RECORDING, TAG, "group call not connected, auto-record skipped");
                return;
            }
            synchronized (GroupCallRecorder.class) {
                if (autoHandled || session != null) return;
                autoHandled = true;
            }
            ZaxorLog.i(Patch.CALL_RECORDING, TAG, "auto-record start");
            start(context);
        } catch (Throwable failure) {
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "auto-record failed", failure);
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
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "toggle failed", failure);
            CallRecorder.toast(CallRecorder.text("Không thể ghi âm cuộc gọi", "Could not record the call"));
        }
    }

    private static synchronized void start(Context context) {
        if (session != null) return;
        if (CallRecorder.isRecording()) {
            ZaxorLog.w(Patch.CALL_RECORDING, TAG, "skipping group start while 1-1 recording is active");
            return;
        }
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        if (!isGroupFlag()) {
            CallRecorder.toast(CallRecorder.text("Không có cuộc gọi nhóm", "No active group call"));
            return;
        }
        if (!connected()) {
            CallRecorder.toast(CallRecorder.text("Cuộc gọi chưa kết nối", "Call is not connected yet"));
            return;
        }
        Session started = null;
        try {
            CallScreen.ensureRegistered(app);
            if (!GroupVideoScene.isListening()) listenForVideo(true); // connected hook missed
            boolean videoOption = ZaxorPrefs.bool(app, ZaxorPrefs.CALL_RECORDING_VIDEO, true);
            started = new Session(newWav(app), JavaAudioCaptureSession.currentPlayoutRate(),
                groupName(), groupConvId(), groupOutgoing());
            started.begin();
            if (!JavaAudioCaptureSession.activateIfIdle(started.audio)) {
                throw new IllegalStateException("another audio capture session is already active");
            }
            if (videoOption) {
                if (GroupVideoScene.anyCameraOn()) started.startVideo(app);
                else started.awaitingVideo = true;
            }
            session = started;
            // A manual stop later in this call must not be undone by auto-record.
            autoHandled = true;
            ZaxorLog.i(Patch.CALL_RECORDING, TAG, "start " + started.file + " at " + started.outRate() + "Hz"
                + (started.capture != null ? " with video" : started.awaitingVideo ? ", waiting for a camera" : ""));
        } catch (Throwable failure) {
            if (started != null) {
                if (started.capture != null) {
                    try { started.capture.halt(); } catch (Throwable ignored) { }
                }
                started.audio.cancelAndDelete();
            }
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "start failed", failure);
            CallRecorder.toast(CallRecorder.text("Không thể bắt đầu ghi âm", "Could not start recording"));
        }
    }

    private static File newWav(Context app) {
        File dir = new File(app.getCacheDir(), "zaxor_call_rec");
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
                ZaxorLog.i(Patch.CALL_RECORDING, TAG, "camera on right after the start, recording video too");
                return;
            }
            Session next = null;
            try {
                synchronized (GroupCallRecorder.class) {
                    if (session != current || !current.awaitingVideo) return;
                    current.awaitingVideo = false;
                    next = new Session(newWav(app), current.outRate(), current.name, current.groupConvId, current.outgoing);
                    next.begin();
                    next.startVideo(app);
                    if (!JavaAudioCaptureSession.replaceActive(current.audio, next.audio)) {
                        throw new IllegalStateException("active audio session changed during video switch");
                    }
                    session = next;
                }
            } catch (Throwable switchFailure) {
                if (next != null && session != next) {
                    if (next.capture != null) {
                        try { next.capture.halt(); } catch (Throwable ignored) { }
                    }
                    next.audio.cancelAndDelete();
                }
                throw switchFailure;
            }
            ZaxorLog.i(Patch.CALL_RECORDING, TAG, "camera turned on, saving the audio so far and continuing as mp4");
            finish(current);
            CallRecorder.toastStatus(CallRecorder.text("Đã chuyển sang ghi hình cuộc gọi nhóm", "Switched to group video recording"));
        } catch (Throwable failure) {
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "switch to video failed", failure);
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
        JavaAudioCaptureSession.detach(stopped.audio);
        long stopNs = System.nanoTime();
        CallVideoCapture capture = stopped.capture;
        PauseTimeline pauses = stopped.timeline;
        if (capture != null) capture.halt();
        long duration = System.currentTimeMillis() - stopped.startedAt;
        ZaxorLog.i(Patch.CALL_RECORDING, TAG, "stop after " + duration + " ms");
        RecordingSaver.Job job = new RecordingSaver.Job();
        job.wav = stopped.file;
        job.peerName = stopped.name;
        job.groupConvId = stopped.groupConvId;
        job.group = true;
        job.outgoing = stopped.outgoing;
        job.when = System.currentTimeMillis();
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
                ZaxorLog.e(Patch.CALL_RECORDING, TAG, "finishing the group video failed", failure);
                job.videoFailed = true;
            }
            stopped.finish(job);
        }, "ZaxorGroupVideoStop").start();
    }

    // ---- Zalo bridge (reflection) ----

    /** ens.B: Zalo's "current call is a group call" flag. */
    static boolean isGroupFlag() {
        try {
            Field field = groupFlagField;
            if (field == null) {
                Class<?> flagCls = ZaloReflectCache.findClass(GROUP_FLAG_CLASS);
                field = flagCls != null ? ZaloReflectCache.findPublicField(flagCls, GROUP_FLAG) : null;
                if (field == null) return false;
                groupFlagField = field;
            }
            return field.getBoolean(null);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group flag unavailable", failure);
            return false;
        }
    }

    /** A group call is in progress: the group flag and the native group peer agree. */
    static boolean inGroupCall() {
        return isGroupFlag() && groupPeerInCall();
    }

    /** dvb.a().b(): GroupCallPeerJNI.group_call_peer_is_in_call on the current group handle (read only). */
    private static boolean groupPeerInCall() {
        try {
            Class<?> holder = ZaloReflectCache.findClass(bakedGroupPeerHolder());
            Method getPeer = holder != null ? ZaloReflectCache.findPublicMethod(holder, "a") : null;
            Object peer = getPeer != null ? getPeer.invoke(null) : null;
            Method isInCall = peer != null ? ZaloReflectCache.findPublicMethod(holder, "b") : null;
            return isInCall != null && Boolean.TRUE.equals(isInCall.invoke(peer));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group in-call check failed", failure);
            return false;
        }
    }

    /** callback.a(): the group call model, or null. */
    private static Object groupModel() {
        try {
            Class<?> cbHolder = ZaloReflectCache.findClass(bakedGroupCallbackHolder());
            Field cbField = cbHolder != null ? ZaloReflectCache.findPublicField(cbHolder, GROUP_CALLBACK_FIELD) : null;
            Object callback = cbField != null ? cbField.get(null) : null;
            Method modelMethod = callback != null ? ZaloReflectCache.findPublicMethod(callback.getClass(), GROUP_MODEL) : null;
            return modelMethod == null ? null : modelMethod.invoke(callback);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group call model unavailable", failure);
            return null;
        }
    }

    /** cvb.H == 5 (connected), else the native group peer's in-call state. */
    private static boolean connected() {
        Object model = groupModel();
        if (model != null) {
            try {
                if (model.getClass().getField(GROUP_MODEL_STATE).getInt(model) == STATE_CONNECTED) return true;
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group call state unavailable", failure);
            }
        }
        return groupPeerInCall();
    }

    private static boolean groupOutgoing() {
        try {
            Object model = groupModel();
            return model != null && model.getClass().getField(GROUP_MODEL_OUTGOING).getBoolean(model);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group call direction unavailable", failure);
            return false;
        }
    }

    /** The group's name: cvb.j, else dos.a.h; empty when neither is known. */
    private static String groupName() {
        try {
            Object model = groupModel();
            if (model != null) {
                Object value = model.getClass().getField(GROUP_MODEL_NAME).get(model);
                if (value instanceof String && !((String) value).trim().isEmpty()) return (String) value;
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group name unavailable, trying group info", failure);
        }
        try {
            Class<?> infoHolder = ZaloReflectCache.findClass(bakedGroupInfoHolder());
            Field infoField = infoHolder != null ? ZaloReflectCache.findPublicField(infoHolder, "a") : null;
            Object info = infoField != null ? infoField.get(null) : null;
            Field nameField = info != null ? ZaloReflectCache.findPublicField(info.getClass(), bakedGroupInfoNameField()) : null;
            Object value = nameField == null ? null : nameField.get(info);
            return value instanceof String ? (String) value : "";
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group info name unavailable, recording unnamed", failure);
            return "";
        }
    }

    /** Authoritative conversation ID ({@code group_<id>}) for the active group call, or empty when unavailable. */
    private static String groupConvId() {
        try {
            Class<?> infoHolder = ZaloReflectCache.findClass(bakedGroupInfoHolder());
            Field infoField = infoHolder != null ? ZaloReflectCache.findPublicField(infoHolder, "a") : null;
            Object info = infoField != null ? infoField.get(null) : null;
            Field idField = info != null ? ZaloReflectCache.findPublicField(info.getClass(), bakedGroupInfoIdField()) : null;
            Object value = idField == null ? null : idField.get(info);
            return formatGroupConvId(value);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "group convId unavailable", failure);
            return "";
        }
    }

    /** Pure helper formatting a raw numeric or string group ID into Zalo's canonical {@code group_<id>} form. */
    static String formatGroupConvId(Object rawId) {
        if (rawId instanceof Number) {
            long num = ((Number) rawId).longValue();
            return num > 0L ? ("group_" + num) : "";
        }
        if (rawId instanceof String) {
            String s = ((String) rawId).trim();
            if (s.isEmpty() || "0".equals(s)) return "";
            return s.startsWith("group_") ? s : ("group_" + s);
        }
        return "";
    }

    // ---- recording session ----

    /**
     * One continuous group recording backed by {@link JavaAudioCaptureSession}. Outlives WebRTC's
     * audio-module re-inits (2-3 per call) with silence gap filling and dynamic sample-rate conversion.
     */
    private static final class Session {
        final File file;
        final String name;
        final String groupConvId;
        final boolean outgoing;
        final long startedAt = System.currentTimeMillis();
        final JavaAudioCaptureSession audio;
        /** Video track, or null (audio only). Set once, before or while the session records. */
        volatile CallVideoCapture capture;
        volatile PauseTimeline timeline;
        volatile boolean videoFailed;
        /** Audio-only so far; a camera turning on switches to video ({@link #checkVideoSwitch}). */
        volatile boolean awaitingVideo;

        Session(File file, int rate, String name, String groupConvId, boolean outgoing) {
            this.file = file;
            this.name = name;
            this.groupConvId = groupConvId == null ? "" : groupConvId;
            this.outgoing = outgoing;
            this.audio = new JavaAudioCaptureSession(file, rate, "group");
        }

        int outRate() {
            return audio.outRate();
        }

        /** Starts the video track: the tiles on screen, paused while the call screen is not full screen. */
        void startVideo(Context app) {
            PauseTimeline pauses = new PauseTimeline(audio.startNs, !CallScreen.isForeground(app));
            // Same origin as the WAV: a video joining after the start begins at its offset in the audio.
            int quality = ZaxorPrefs.integer(app, ZaxorPrefs.CALL_RECORDING_VIDEO_QUALITY,
                CallVideoCapture.DEFAULT_QUALITY);
            CallVideoCapture started = CallVideoCapture.start(app, quality, CodecSupport.storedVideoCodec(app), name,
                pauses, new GroupVideoScene());
            if (started == null) {
                videoFailed = true;
                ZaxorLog.w(Patch.CALL_RECORDING, TAG, "group video encoder failed, recording audio only");
                return;
            }
            timeline = pauses;
            capture = started;
            audio.setHasVideo(true);
        }

        /** Creates the WAV (header patched at the end) and starts the writer. */
        void begin() throws IOException {
            audio.begin();
        }

        /** Stops taking audio; the writer drains the queue, closes the WAV and saves it with {@code job}. */
        void finish(RecordingSaver.Job job) {
            audio.finish(job);
        }
    }
}
