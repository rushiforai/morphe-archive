/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.call;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.io.File;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Process-wide 1-1 call recorder (group calls: {@link GroupCallRecorder}). State lives here (not in the Activity) so recording survives the
 * in-call screen being minimised or recreated.
 *
 * <p>Audio is captured via the pure-Java WebRTC audio tap ({@link JavaAudioCaptureSession}) instead of
 * Zalo's unmaintained native {@code PeerJNI.zrtc_peer_start_record_audio}
 * ({@code webrtc::FileRecorderImpl::RecordMixAudioToFile}), eliminating native {@code SIGSEGV} crashes
 * in {@code __memmove_aarch64_nt} across Android 12–17 and Bluetooth sample-rate switches.
 *
 * <p>Video calls (option "Ghi hình video call", on by default) also get a video track from
 * {@link CallVideoCapture} and are saved as mp4. Such a recording only runs while the call screen is
 * full screen ({@link CallScreen}); paused time is left out of both video and audio. A voice call that
 * is switched to video mid-recording is saved as m4a up to the switch and continues as a new mp4.
 */
public final class CallRecorder {
    private CallRecorder() { }

    private static final String TAG = "CallRecorder";
    private static final long MIN_DURATION_MS = 2000;

    private static final String CALL_MODEL_CONNECTED = "n"; // boolean, state == connected
    private static final String CALL_MODEL_VIDEO = "v";   // boolean, call type == video
    private static final String CALL_MODEL_PEER_UID = "n"; // long field (not the n() method), -1 when unset
    private static final String CALL_MODEL_NAME = "b";    // String b(Context)
    private static final String CALL_MODEL_NAME_FALLBACK = "d"; // String d()

    private static String bakedPeerHolderClass() { return "l13"; }
    private static String bakedPeerHolderGetter() { return "a"; }
    private static String bakedPeerFieldName() { return "a"; }
    private static String bakedCallCallbackClass() { return "sgw"; }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static boolean recording;
    private static long startedAt;
    /** Active pure-Java WebRTC audio tap session for this 1-1 recording, or null. */
    private static JavaAudioCaptureSession audioSession;
    /** Video track of the current recording, or null (voice call, option off, or encoder failure). */
    private static CallVideoCapture video;
    /** Pauses of the current video recording, or null for audio-only recordings. */
    private static PauseTimeline timeline;
    /** The current video recording could not start its encoder (saved as m4a with a note). */
    private static boolean videoFailed;
    /** Audio-only recording that should become an mp4 once the call turns into a video call. */
    private static volatile boolean awaitingVideo;
    private static volatile long lastVideoCheckRequest;
    private static File wavFile;
    private static String peerName;
    private static long peerUid;
    private static boolean outgoing;
    private static boolean nextOutgoing;
    /** The current call already had its one auto-start chance (or was recorded by hand). */
    private static boolean autoHandled;
    private static volatile long callGeneration;

    /** Delay before the auto-start check, so vsv.onCallState has refreshed the call model. */
    private static final long AUTO_START_DELAY_MS = 300;
    private static final Runnable AUTO_START = CallRecorder::maybeAutoStart;
    /** Delay before the voice-to-video check, so the call model shows the new call type. */
    private static final long VIDEO_CHECK_DELAY_MS = 300;
    private static final Runnable VIDEO_CHECK = CallRecorder::checkVideoSwitch;

    // Hooks from vsv.onMakeCall / onIncomingCall (direction of the call that is starting).
    public static void onMakeCall() {
        trackCallScreen();
        nextOutgoing = true;
        newCallStarting();
    }

    public static void onIncomingCall() {
        app.zaxor.extension.zalo.settings.DeviceTools.incoming();
        trackCallScreen();
        nextOutgoing = false;
        newCallStarting();
        SmartCallShield.onIncomingCallDetected();
    }

    /** Hook at the start of vsv.onCallState(int). 6 = call ended. */
    public static void onCallState(int state) {
        app.zaxor.extension.zalo.settings.DeviceTools.callState(state);
        trackCallScreen();
        if (state == 6 || state == 5) {
            SmartCallShield.onCallTerminatedOrAnswered();
        }
        if (state == 5) CallMute.connected(MAIN);
        if (state == 6) {
            CallMute.reset(false);
            stop();
            resetAuto();
            RecordingProgressUi.onCallEnded();
            return;
        }
        // Zalo refreshes the call model in the rest of this method; check it once that has run.
        MAIN.removeCallbacks(AUTO_START);
        MAIN.postDelayed(AUTO_START, AUTO_START_DELAY_MS);
    }

    /**
     * Hook at the start of vsv.onCallVideoState(int) (camera / video events of the 1-1 call). Used to
     * notice a voice call turning into a video call while it is being recorded.
     */
    public static void onCallVideoState(int state) {
        if (!awaitingVideo) return;
        MAIN.removeCallbacks(VIDEO_CHECK);
        MAIN.postDelayed(VIDEO_CHECK, VIDEO_CHECK_DELAY_MS);
    }

    /** A remote video frame arrived (render hook thread); second signal for the voice-to-video switch. */
    static void onRemoteVideoFrame() {
        if (!awaitingVideo) return;
        long now = System.nanoTime();
        if (now - lastVideoCheckRequest < 1_000_000_000L) return;
        lastVideoCheckRequest = now;
        MAIN.removeCallbacks(VIDEO_CHECK);
        MAIN.postDelayed(VIDEO_CHECK, VIDEO_CHECK_DELAY_MS);
    }

    /** Voice -> video while recording audio only: save the m4a so far and continue as a new mp4. */
    private static void checkVideoSwitch() {
        try {
            if (!awaitingVideo) return;
            Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
            if (!ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING_VIDEO, false)) return;
            if (!Boolean.TRUE.equals(isVideoCall())) return;
            synchronized (CallRecorder.class) {
                if (!recording || video != null || !awaitingVideo) return;
                awaitingVideo = false;
            }
            ZaxorLog.i(Patch.CALL_RECORDING, TAG, "voice call switched to video, continuing as mp4");
            stop();
            start(context);
            if (isRecording()) toastStatus(text("Đã chuyển sang ghi hình cuộc gọi video", "Switched to video call recording"));
        } catch (Throwable failure) {
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "voice to video switch failed", failure);
        }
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

    /** Safety net from CallService.onDestroy; also ends a group recording. */
    public static void onCallEnded() {
        app.zaxor.extension.zalo.settings.DeviceTools.end();
        SmartCallShield.onCallTerminatedOrAnswered();
        stop();
        resetAuto();
        try {
            GroupCallRecorder.onCallEnded();
        } catch (Throwable failure) {
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "group recorder stop failed", failure);
        }
        RecordingProgressUi.onCallEnded();
    }

    private static synchronized void resetAuto() {
        callGeneration++;
        autoHandled = false;
        MAIN.removeCallbacks(AUTO_START);
    }

    /**
     * A new call is being set up. Zalo also delivers onIncomingCall while a call is active (it then
     * answers busy), so only re-arm auto-start when no call is in progress.
     */
    private static void newCallStarting() {
        if (isRecording() || connectedStrict()) return;
        CallMute.reset(true);
        resetAuto();
    }

    /** Auto-record: start once per call, as soon as it is connected (state 5), if the option is on. */
    private static void maybeAutoStart() {
        try {
            synchronized (CallRecorder.class) {
                if (autoHandled || recording) return;
            }
            Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
            if (!ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING_AUTO, false)) return;
            // During a group call the 1-1 peer handle and call model still hold the last 1-1 call: never
            // start the 1-1 recorder then (GroupCallRecorder handles group calls).
            if (GroupCallRecorder.inGroupCall()) return;
            if (!connectedStrict() || peerHandle() == null) return;
            if (!autoRecordsThisCallType(context)) return;
            synchronized (CallRecorder.class) {
                if (autoHandled || recording) return;
                autoHandled = true;
            }
            if (app.zaxor.extension.zalo.settings.Wave901.installed("call-automation")
                    && ZaxorPrefs.of(context).getBoolean(ZaxorPrefs.CALL_AUTOMATION_ENABLED, false)) {
                long generation = callGeneration;
                long uid = callPeerUid();
                android.app.Activity screen = CallScreen.currentActivity();
                if (uid <= 0 || screen == null || !CallScreen.isForeground(context)
                        || !ZaloCallAutomation.shouldAutoRecord(context, Long.toString(uid))) return;
                app.zaxor.extension.zalo.buglog.Hits.callAutomation();
                new android.app.AlertDialog.Builder(screen)
                    .setTitle(text("Ghi âm cuộc gọi này?", "Record this call?"))
                    .setMessage(text("Chỉ tiếp tục khi mọi người đã đồng ý ghi âm hoặc ghi hình.",
                            "Continue only after everyone has agreed to audio or video recording."))
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(text("Đã đồng ý", "Everyone agreed"), (dialog, which) -> {
                        try {
                            if (generation != callGeneration || screen != CallScreen.currentActivity()
                                    || !CallScreen.isForeground(context) || GroupCallRecorder.inGroupCall()
                                    || !connectedStrict() || isRecording() || uid != callPeerUid()
                                    || !ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING_AUTO, false)
                                    || !autoRecordsThisCallType(context)
                                    || !ZaloCallAutomation.shouldAutoRecord(context, Long.toString(uid))) return;
                            start(context);
                        } catch (RuntimeException | LinkageError failure) {
                            ZaxorLog.swallowedOnce(Patch.CALL_AUTOMATION, TAG, "record confirmation failed", failure);
                        }
                    }).show();
                return;
            }
            ZaxorLog.i(Patch.CALL_RECORDING, TAG, "auto-record start");
            start(context);
        } catch (Throwable failure) {
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "auto-record failed", failure);
        }
    }

    /**
     * Voice/video filter of auto-record. The call type is only read when exactly one of the two is on,
     * and an unreadable type then skips auto-record rather than guessing.
     */
    private static boolean autoRecordsThisCallType(Context context) {
        boolean voice = ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING_AUTO_VOICE, false);
        boolean video = ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING_AUTO_VIDEO, false);
        if (voice && video) return true;
        if (!voice && !video) return false;
        Boolean isVideo = isVideoCall();
        return isVideo != null && (isVideo ? video : voice);
    }

    /** ums.v(): the call is (or was switched to) a video call; null when the model cannot be read. */
    static Boolean isVideoCall() {
        try {
            Object model = callModel();
            if (model == null) return null;
            return (Boolean) model.getClass().getMethod(CALL_MODEL_VIDEO).invoke(model);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "call type check failed, not auto-recording", failure);
            return null;
        }
    }

    public static synchronized boolean isRecording() {
        return recording;
    }

    /** Recording time so far; for video recordings only the time actually recorded (pauses excluded). */
    public static synchronized long elapsedMs() {
        if (!recording) return 0;
        if (timeline != null) return timeline.recordedNs(System.nanoTime()) / 1_000_000L;
        return System.currentTimeMillis() - startedAt;
    }

    /** A video recording waiting for the call screen to be full screen again. */
    public static synchronized boolean isPaused() {
        return recording && timeline != null && video != null && timeline.isPaused();
    }

    /** Tap handler for the in-call button. */
    public static void toggle(Context context) {
        try {
            if (isRecording()) {
                stop();
            } else {
                start(context);
            }
        } catch (Throwable failure) {
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "toggle failed", failure);
            toast(text("Không thể ghi âm cuộc gọi", "Could not record the call"));
        }
    }

    private static synchronized void start(Context context) {
        if (recording) return;
        if (GroupCallRecorder.inGroupCall() || GroupCallRecorder.isRecording()) {
            ZaxorLog.w(Patch.CALL_RECORDING, TAG, "skipping 1-1 start while group call/recording is active");
            return;
        }
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        Object peer = peerHandle();
        if (peer == null || !isConnected()) {
            toast(text("Cuộc gọi chưa kết nối", "Call is not connected yet"));
            return;
        }
        JavaAudioCaptureSession startedAudio = null;
        CallVideoCapture startedVideo = null;
        try {
            File dir = new File(app.getCacheDir(), "zaxor_call_rec");
            if (!dir.isDirectory() && !dir.mkdirs()) throw new IllegalStateException("cache dir");
            String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            // Unique: a voice-to-video switch starts a new file while the previous one is still being saved.
            File file = new File(dir, "rec_" + stamp + ".wav");
            for (int suffix = 2; file.exists(); suffix++) file = new File(dir, "rec_" + stamp + "_" + suffix + ".wav");
            peerName = callerName(app);
            // Read now: Zalo resets it to -1 while tearing the call down.
            peerUid = callPeerUid();
            outgoing = nextOutgoing;
            boolean videoOption = ZaxorPrefs.bool(app, ZaxorPrefs.CALL_RECORDING_VIDEO, false);
            boolean videoCall = Boolean.TRUE.equals(isVideoCall());
            CallScreen.ensureRegistered(app);
            startedAudio = new JavaAudioCaptureSession(file, JavaAudioCaptureSession.currentPlayoutRate(), "1to1");
            startedAudio.begin();
            if (!JavaAudioCaptureSession.activateIfIdle(startedAudio)) {
                throw new IllegalStateException("another audio capture session is already active");
            }
            long startNs = startedAudio.startNs;
            audioSession = startedAudio;
            wavFile = file;
            startedAt = System.currentTimeMillis();
            video = null;
            timeline = null;
            videoFailed = false;
            if (videoOption && videoCall) {
                // Not full screen right now (e.g. locked screen): start paused, capture once it is.
                PauseTimeline pauses = new PauseTimeline(startNs, !CallScreen.isForeground(app));
                int quality = ZaxorPrefs.integer(app, ZaxorPrefs.CALL_RECORDING_VIDEO_QUALITY,
                    CallVideoCapture.DEFAULT_QUALITY);
                CallVideoCapture.setListening(true);
                startedVideo = CallVideoCapture.start(app, quality, CodecSupport.storedVideoCodec(app), peerName, pauses);
                video = startedVideo;
                if (startedVideo != null) {
                    timeline = pauses;
                    startedAudio.setHasVideo(true);
                } else {
                    videoFailed = true;
                }
            }
            awaitingVideo = videoOption && !videoCall;
            CallVideoCapture.setListening(video != null || awaitingVideo);
            recording = true;
            // A manual stop later in this call must not be undone by auto-record.
            autoHandled = true;
            ZaxorLog.i(Patch.CALL_RECORDING, TAG, "start " + file + " at " + startedAudio.outRate() + "Hz (Java WebRTC tap)");
        } catch (Throwable failure) {
            if (startedVideo != null) {
                try { startedVideo.halt(); } catch (Throwable ignored) { }
                if (video == startedVideo) video = null;
                timeline = null;
                CallVideoCapture.setListening(false);
            }
            if (startedAudio != null) {
                startedAudio.cancelAndDelete();
                if (audioSession == startedAudio) audioSession = null;
                wavFile = null;
            }
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "start failed", failure);
            toast(text("Không thể bắt đầu ghi âm", "Could not start recording"));
        }
    }

    private static void stop() {
        File file;
        String name;
        long uid;
        boolean out;
        long duration;
        JavaAudioCaptureSession stoppedAudio;
        CallVideoCapture capture;
        PauseTimeline pauses;
        boolean lostVideo;
        synchronized (CallRecorder.class) {
            if (!recording) return;
            recording = false;
            file = wavFile;
            name = peerName;
            uid = peerUid;
            out = outgoing;
            duration = System.currentTimeMillis() - startedAt;
            stoppedAudio = audioSession;
            audioSession = null;
            wavFile = null;
            capture = video;
            pauses = timeline;
            lostVideo = videoFailed;
            video = null;
            timeline = null;
            videoFailed = false;
            awaitingVideo = false;
            CallVideoCapture.setListening(false);
        }
        JavaAudioCaptureSession.detach(stoppedAudio);
        long stopNs = System.nanoTime();
        if (capture != null) capture.halt();
        ZaxorLog.i(Patch.CALL_RECORDING, TAG, "stop after " + duration + " ms");
        RecordingSaver.Job job = new RecordingSaver.Job();
        job.wav = file;
        job.peerName = name;
        job.peerUid = uid;
        job.outgoing = out;
        job.when = System.currentTimeMillis();
        job.minDurationMs = MIN_DURATION_MS;
        job.videoFailed = lostVideo;
        if (pauses != null) {
            pauses.resume(stopNs); // resume kiểm tra trạng thái trong cùng khóa.
            job.cuts = pauses.cuts();
            job.recordedMs = pauses.recordedNs(stopNs) / 1_000_000L;
            if (job.cuts.length > 0 && job.cuts[job.cuts.length - 1] >= stopNs - pauses.startNs()) {
                job.cuts[job.cuts.length - 1] = Long.MAX_VALUE; // paused until the end: cut the WAV tail too
            }
        }
        Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
        RecordingProgressUi.ensureStarted(context);
        RecordingProgress.Job progress = RecordingProgress.INSTANCE.begin(capture != null, name,
            job.recordedMs >= 0 ? job.recordedMs : duration,
            ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING_AUTO_SEND, false));
        progress.start(capture != null ? RecordingProgress.Step.FINISH_VIDEO : RecordingProgress.Step.FINISH_AUDIO);
        job.progress = progress;
        if (capture == null) {
            if (stoppedAudio != null) {
                stoppedAudio.finish(job);
            } else {
                new Thread(() -> {
                    try {
                        RecordingSaver.save(job);
                    } catch (Throwable failure) {
                        ZaxorLog.e(Patch.CALL_RECORDING, TAG, "save failed", failure);
                        progress.saveFailed(null);
                        RecordingProgressUi.toastIfHidden(text("Lưu bản ghi thất bại", "Saving the recording failed"));
                    }
                }, "ZaxorCallRecSave").start();
            }
            return;
        }
        Thread worker = new Thread(() -> {
            try {
                CallVideoCapture.Result result = capture.finish();
                if (capture.codecFallback() && result.file != null) {
                    progress.codecFallback(RecordingProgress.Step.FINISH_VIDEO);
                }
                job.video = result.file;
                job.videoFailed |= result.failed;
            } catch (Throwable failure) {
                ZaxorLog.e(Patch.CALL_RECORDING, TAG, "finishing video failed", failure);
                job.videoFailed = true;
            }
            if (stoppedAudio != null) {
                stoppedAudio.finish(job);
            } else {
                try {
                    RecordingSaver.save(job);
                } catch (Throwable failure) {
                    ZaxorLog.e(Patch.CALL_RECORDING, TAG, "save failed", failure);
                    progress.saveFailed(null);
                    RecordingProgressUi.toastIfHidden(text("Lưu bản ghi thất bại", "Saving the recording failed"));
                }
            }
        }, "ZaxorCallRecSave");
        worker.start();
    }

    // ---- Zalo bridge (reflection) ----

    static Object peerHandle() {
        try {
            Object holder = Class.forName(bakedPeerHolderClass()).getMethod(bakedPeerHolderGetter()).invoke(null);
            if (holder == null) return null;
            Field field = holder.getClass().getField(bakedPeerFieldName());
            return field.get(holder);
        } catch (Throwable failure) {
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "peer lookup failed", failure);
            return null;
        }
    }

    static Object callModel() throws ReflectiveOperationException {
        Object callback = Class.forName(bakedCallCallbackClass()).getMethod("d").invoke(null);
        return callback == null ? null : callback.getClass().getMethod("c").invoke(callback);
    }

    private static boolean isConnected() {
        try {
            Object model = callModel();
            return model != null && (Boolean) model.getClass().getMethod(CALL_MODEL_CONNECTED).invoke(model);
        } catch (Throwable failure) {
            ZaxorLog.w(Patch.CALL_RECORDING, TAG, "connected check failed, assuming connected", failure);
            return true;
        }
    }

    /** Like {@link #isConnected()} but false when the model cannot be read (auto-record must not guess). */
    static boolean connectedStrict() {
        try {
            Object model = callModel();
            return model != null && (Boolean) model.getClass().getMethod(CALL_MODEL_CONNECTED).invoke(model);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "connected check failed, not auto-recording", failure);
            return false;
        }
    }

    /** Package-private safe accessor for {@link SmartCallShield}. */
    static long currentPeerUidSafe() {
        return callPeerUid();
    }

    /** Package-private safe accessor for {@link SmartCallShield}. */
    static String currentCallerNameSafe(Context context) {
        return callerName(context);
    }

    /** ums.n: the peer's Zalo uid, or 0 when unknown. */
    private static long callPeerUid() {
        try {
            Object model = callModel();
            if (model == null) return 0;
            long uid = model.getClass().getField(CALL_MODEL_PEER_UID).getLong(model);
            return uid > 0 ? uid : 0;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "peer uid unavailable, auto-send off for this call", failure);
            return 0;
        }
    }

    private static String callerName(Context context) {
        try {
            Object model = callModel();
            if (model == null) return "";
            try {
                Object value = model.getClass().getMethod(CALL_MODEL_NAME, Context.class).invoke(model, context);
                if (value instanceof String && !((String) value).isEmpty()) return (String) value;
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "caller name lookup failed, using fallback", failure);
            }
            Object value = model.getClass().getMethod(CALL_MODEL_NAME_FALLBACK).invoke(model);
            return value instanceof String ? (String) value : "";
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "caller name unavailable, recording unnamed", failure);
            return "";
        }
    }

    /** Best-effort: open Music/ZaloRecordings in the system file browser, else show its path. */
    public static void openFolder(Context context) {
        openFolder(context, false);
    }

    /** Like {@link #openFolder(Context)}; {@code video}: Movies/ZaloRecordings, where mp4 recordings go. */
    static void openFolder(Context context, boolean video) {
        android.net.Uri tree = RecordingFolder.tree(context);
        String relative = video ? RecordingSaver.VIDEO_RELATIVE_PATH : RecordingSaver.RELATIVE_PATH;
        try {
            android.net.Uri uri = tree != null ? RecordingFolder.folderDocument(tree)
                : android.provider.DocumentsContract.buildDocumentUri(
                    "com.android.externalstorage.documents", "primary:" + relative);
            android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW);
            intent.setDataAndType(uri, android.provider.DocumentsContract.Document.MIME_TYPE_DIR);
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                | android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(intent);
        } catch (Throwable failure) {
            ZaxorLog.w(Patch.CALL_RECORDING, TAG, "open folder failed", failure);
            String folder = tree != null ? RecordingFolder.describe(context) : relative;
            boolean vietnamese = ZaloEnv.isVietnamese(Patch.CALL_RECORDING, context);
            Toast.makeText(context, (vietnamese ? "Thư mục bản ghi: " : "Recordings folder: ") + folder,
                Toast.LENGTH_LONG).show();
        }
    }

    static String text(String vietnamese, String english) {
        Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
        return context == null || ZaloEnv.isVietnamese(Patch.CALL_RECORDING, context) ? vietnamese : english;
    }

    static void toastStatus(String message) {
        Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
        if (!RecordingProgressUi.shouldShowStatusToast(context)) return;
        toast(message);
    }

    static void toast(String message) {
        MAIN.post(() -> {
            Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
            if (context != null) Toast.makeText(context, message, Toast.LENGTH_LONG).show();
        });
    }
}
