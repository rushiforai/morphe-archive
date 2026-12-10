package app.template.extension.zalo.call;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.ZenPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Process-wide 1-1 call recorder. State lives here (not in the Activity) so recording survives the
 * in-call screen being minimised or recreated. The audio itself is captured by Zalo's own native
 * recorder (PeerJNI.zrtc_peer_start_record_audio); this class only drives it and hands the
 * resulting WAV to {@link RecordingSaver}.
 *
 * TODO: the native recorder may stop on audio-to-video switch or reconnect; not handled in this
 * spike (the file is simply whatever was captured until then).
 */
public final class CallRecorder {
    private CallRecorder() { }

    private static final String TAG = "CallRecorder";
    private static final long MIN_DURATION_MS = 2000;

    // [Antigravity 2026-12-06] 26.12.01 names
    private static final String PEER_JNI = "com.vng.zing.vn.zrtc.PeerJNI";
    private static final String PEER_HOLDER = "l13";     // static a() -> holder, field a -> peer object
    private static final String PEER_FIELD = "a";
    private static final String PEER_PTR_FIELD = "e";   // long native pointer
    private static final String CALL_CALLBACK = "sgw";   // static d() -> callback, c() -> call model
    private static final String CALL_MODEL_CONNECTED = "n"; // boolean, state == connected
    private static final String CALL_MODEL_NAME = "b";    // String b(Context)
    private static final String CALL_MODEL_NAME_FALLBACK = "d"; // String d()

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static boolean recording;
    private static long startedAt;
    private static File wavFile;
    private static CallVideoCapture capture;
    private static PauseTimeline videoTimeline;
    private static String peerName;
    private static String peerId;
    private static boolean outgoing;
    private static boolean nextOutgoing;
    private static boolean autoStarted;
    private static Runnable autoCheck;

    // Hooks from vsv.onMakeCall / onIncomingCall (direction of the call that is starting).
    public static synchronized void onMakeCall() { resetAutoCheck(true); }

    public static synchronized void onIncomingCall() { resetAutoCheck(false); }

    private static void resetAutoCheck(boolean isOutgoing) {
        cancelAutoCheck();
        nextOutgoing = isOutgoing;
        autoStarted = false;
    }

    private static void cancelAutoCheck() {
        if (autoCheck != null) MAIN.removeCallbacks(autoCheck);
        autoCheck = null;
    }

    /** Hook at the start of vsv.onCallState(int). 6 = call ended. */
    public static void onCallState(int state) {
        if (state == 6) onCallEnded();
        else scheduleAutoCheck();
    }

    /** Safety net from CallService.onDestroy. */
    public static synchronized void onCallEnded() {
        cancelAutoCheck();
        autoStarted = true;
        stop();
        // [Antigravity 2026-12-06] Stop group call recording on CallService teardown
        GroupCallRecorder.onCallEnded();
    }

    private static synchronized void scheduleAutoCheck() {
        if (autoStarted || autoCheck != null || GroupCallRecorder.inGroupCall()) return;
        Context app = ZaloEnv.appContext(Patch.CALL_RECORDING);
        if (app == null || !ZenPrefs.bool(app, ZenPrefs.CALL_RECORDING, true)) return;
        autoCheck = new Runnable() {
            private int remaining = 6;

            @Override public void run() {
                synchronized (CallRecorder.class) {
                    if (autoCheck != this) return;
                    if (!autoStarted && recordsThisCallType(app, ZenPrefs.RecordingMode.AUTO)
                            && confirmConnected() && peerHandle() != null) {
                        start(app);
                    }
                    if (!autoStarted && --remaining > 0) MAIN.postDelayed(this, 250);
                    else autoCheck = null;
                }
            }
        };
        MAIN.post(autoCheck);
    }

    public static synchronized boolean isRecording() {
        return recording;
    }

    public static synchronized long elapsedMs() {
        return recording ? System.currentTimeMillis() - startedAt : 0;
    }

    private static boolean recordsThisCallType(Context context, ZenPrefs.RecordingMode mode) {
        if (!ZenPrefs.bool(context, ZenPrefs.CALL_RECORDING, true)) return false;
        android.content.SharedPreferences prefs = ZenPrefs.of(context);
        boolean voice = ZenPrefs.recordingMode(prefs, false) == mode;
        boolean video = ZenPrefs.recordingMode(prefs, true) == mode;
        if (voice == video) return voice;
        Boolean isVideo = videoCallType();
        return isVideo != null && (isVideo ? video : voice);
    }

    static Boolean videoCallType() {
        try {
            Object model = callModel();
            if (model == null) return null;
            Object type = model.getClass().getMethod("v").invoke(model);
            return type instanceof Boolean ? (Boolean) type : null;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "Cannot read call type", failure);
            return null;
        }
    }

    static boolean isManualMode(Context context) {
        return recordsThisCallType(context, ZenPrefs.RecordingMode.MANUAL);
    }

    static synchronized boolean startManually(Context context) {
        if (recording || !isManualMode(context)) return false;
        start(context);
        if (recording) cancelAutoCheck();
        return recording;
    }

    static synchronized boolean stopManually(Context context) {
        if (!recording || !isManualMode(context)) return false;
        stop();
        return true;
    }

    private static synchronized void start(Context context) {
        if (recording) return;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        Object peer = peerHandle();
        if (peer == null || !isConnected()) {
            toast("Cuộc gọi chưa kết nối");
            return;
        }
        try {
            File dir = new File(app.getCacheDir(), "zen_call_rec");
            if (!dir.isDirectory() && !dir.mkdirs()) throw new IllegalStateException("cache dir");
            String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            File file = new File(dir, "rec_" + stamp + "_" + System.nanoTime() + ".wav");
            peerName = callerName(app);
            peerId = callerId();
            outgoing = nextOutgoing;
            nativeRecord(peer, true, file.getAbsolutePath());
            wavFile = file;
            startedAt = System.currentTimeMillis();
            recording = true;
            autoStarted = true;
            startVideo(app);
            ZenLog.i(Patch.CALL_RECORDING, TAG, "start " + file);
        } catch (Throwable failure) {
            ZenLog.e(Patch.CALL_RECORDING, TAG, "start failed", failure);
            toast("Không thể bắt đầu ghi âm");
        }
    }

    private static void startVideo(Context context) {
        if (android.os.Build.VERSION.SDK_INT < 26 || !Boolean.TRUE.equals(videoCallType())) return;
        try {
            CallScreen.ensureRegistered(context);
            PauseTimeline timeline = new PauseTimeline(System.nanoTime(), !CallScreen.isForeground(context));
            CallVideoCapture.setListening(true);
            // [Antigravity 2026-12-06] Use configured video quality & H.264/H.265 codec
            capture = CallVideoCapture.start(context, CodecSupport.videoQuality(context),
                CodecSupport.storedVideoCodec(context), peerName, timeline);
            if (capture != null) videoTimeline = timeline;
        } catch (RuntimeException | LinkageError failure) {
            ZenLog.w(Patch.CALL_RECORDING, TAG, "Video unavailable; keeping audio", failure);
        } finally {
            if (capture == null) CallVideoCapture.setListening(false);
        }
    }

    private static void stop() {
        CallVideoCapture video;
        long[] cuts;
        File file;
        String name;
        String id;
        boolean out;
        long duration;
        synchronized (CallRecorder.class) {
            if (!recording) return;
            recording = false;
            file = wavFile;
            name = peerName;
            id = peerId;
            out = outgoing;
            duration = System.currentTimeMillis() - startedAt;
            wavFile = null;
            video = capture;
            capture = null;
            CallVideoCapture.setListening(false);
            boolean paused = videoTimeline != null && videoTimeline.isPaused();
            if (paused) videoTimeline.resume(System.nanoTime());
            cuts = videoTimeline == null ? null : videoTimeline.cuts();
            if (paused && cuts.length > 0) cuts[cuts.length - 1] = Long.MAX_VALUE;
            videoTimeline = null;
            if (video != null) video.halt();
        }
        try {
            Object peer = peerHandle();
            if (peer != null) nativeRecord(peer, false, "");
            else ZenLog.w(Patch.CALL_RECORDING, TAG, "peer already gone at stop; WAV header may be unfinished");
        } catch (Throwable failure) {
            ZenLog.e(Patch.CALL_RECORDING, TAG, "native stop failed", failure);
        }
        ZenLog.i(Patch.CALL_RECORDING, TAG, "stop after " + duration + " ms");
        final File wav = file;
        final String who = name;
        final boolean isOut = out;
        final long when = System.currentTimeMillis();
        Thread worker = new Thread(() -> {
            try {
                Thread.sleep(400); // let the native writer flush
                if (video != null) {
                    File picture = null;
                    try {
                        picture = video.finish().file;
                        Context app = ZaloEnv.appContext(Patch.CALL_RECORDING);
                        if (picture != null && app != null) {
                            String filename = RecordingLibrary.prefix(id) + (isOut ? "@out@" : "@in@")
                                + RecordingSaver.fileBase(app, who, isOut, when) + "_" + System.nanoTime() + ".mp4";
                            if (VideoRecordingSaver.save(app, wav, picture, filename, cuts, MIN_DURATION_MS)) {
                                RecordingLibrary.rememberCaller(app, id, who);
                                wav.delete();
                                return;
                            }
                        }
                    } catch (Exception failure) {
                        ZenLog.w(Patch.CALL_RECORDING, TAG, "MP4 save failed; keeping audio", failure);
                    } finally {
                        if (picture != null) picture.delete();
                    }
                }
                if (cuts != null && cuts.length > 0) {
                    try {
                        Context app = ZaloEnv.appContext(Patch.CALL_RECORDING);
                        if (app == null) throw new IllegalStateException("Recording context unavailable");
                        String filename = RecordingLibrary.prefix(id) + (isOut ? "@out@" : "@in@")
                            + RecordingSaver.fileBase(app, who, isOut, when) + "_" + System.nanoTime() + ".m4a";
                        if (VideoRecordingSaver.save(app, wav, null, filename, cuts, MIN_DURATION_MS)) {
                            RecordingLibrary.rememberCaller(app, id, who);
                        }
                    } finally {
                        wav.delete();
                    }
                    return;
                }
                RecordingSaver.save(wav, who, id, isOut, when, MIN_DURATION_MS);
            } catch (Throwable failure) {
                ZenLog.e(Patch.CALL_RECORDING, TAG, "save failed", failure);
                toast("Lưu bản ghi thất bại");
            }
        }, "ZenCallRecSave");
        worker.start();
    }

    // ---- Zalo bridge (reflection) ----

    private static Object peerHandle() {
        try {
            Object holder = Class.forName(PEER_HOLDER).getMethod("a").invoke(null);
            if (holder == null) return null;
            Field field = holder.getClass().getField(PEER_FIELD);
            return field.get(holder);
        } catch (Throwable failure) {
            ZenLog.e(Patch.CALL_RECORDING, TAG, "peer lookup failed", failure);
            return null;
        }
    }

    private static void nativeRecord(Object peer, boolean start, String path) throws Exception {
        long pointer = peer.getClass().getField(PEER_PTR_FIELD).getLong(peer);
        Method method = Class.forName(PEER_JNI).getMethod("zrtc_peer_start_record_audio",
            long.class, boolean.class, String.class);
        method.invoke(null, pointer, start, path);
    }

    private static Object callModel() throws ReflectiveOperationException {
        Object callback = Class.forName(CALL_CALLBACK).getMethod("d").invoke(null);
        return callback == null ? null : callback.getClass().getMethod("c").invoke(callback);
    }

    private static boolean isConnected() {
        try {
            Object model = callModel();
            return model != null && (Boolean) model.getClass().getMethod(CALL_MODEL_CONNECTED).invoke(model);
        } catch (Throwable failure) {
            ZenLog.w(Patch.CALL_RECORDING, TAG, "connected check failed, assuming connected", failure);
            return true;
        }
    }

    private static boolean confirmConnected() {
        try {
            Object model = callModel();
            return model != null && Boolean.TRUE.equals(model.getClass().getMethod(CALL_MODEL_CONNECTED).invoke(model));
        } catch (ReflectiveOperationException | RuntimeException failure) {
            return false;
        }
    }

    private static String callerId() {
        try {
            Object model = callModel();
            if (model == null) return "";
            Field field = model.getClass().getDeclaredField("n");
            field.setAccessible(true);
            long id = field.getLong(model);
            return id > 0 ? Long.toString(id) : "";
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZenLog.w(Patch.CALL_RECORDING, TAG, "Caller ID unavailable", failure);
            return "";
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
                ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "caller name lookup failed, using fallback", failure);
            }
            Object value = model.getClass().getMethod(CALL_MODEL_NAME_FALLBACK).invoke(model);
            return value instanceof String ? (String) value : "";
        } catch (Throwable failure) {
            ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "caller name unavailable, recording unnamed", failure);
            return "";
        }
    }

    /** Best-effort: open Music/ZaloRecordings in the system file browser, else show its path. */
    public static void openFolder(Context context) {
        try {
            android.net.Uri uri = android.provider.DocumentsContract.buildDocumentUri(
                "com.android.externalstorage.documents", "primary:" + RecordingSaver.RELATIVE_PATH);
            android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW);
            intent.setDataAndType(uri, android.provider.DocumentsContract.Document.MIME_TYPE_DIR);
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                | android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(intent);
        } catch (Throwable failure) {
            ZenLog.w(Patch.CALL_RECORDING, TAG, "open folder failed", failure);
            Toast.makeText(context, "Thư mục bản ghi: " + RecordingSaver.RELATIVE_PATH, Toast.LENGTH_LONG).show();
        }
    }

    static void toast(String message) {
        MAIN.post(() -> {
            Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
            if (context != null) Toast.makeText(context, message, Toast.LENGTH_LONG).show();
        });
    }
}
