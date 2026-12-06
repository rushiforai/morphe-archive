package app.template.extension.zalo.call;

import android.content.Context;

import java.io.File;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Auto-send of a saved call recording: sends a private cache copy as a file message to the 1-1
 * conversation with the call peer through Zalo's own send-file use case (no chat UI), and, when
 * asked, deletes the saved recording once Zalo reports the message as sent.
 *
 * Send chain (Zalo 26.11.01, see analysis/zalo/notes/call-recording-auto-send-targets.md):
 * o2n (DI) -> ng6.u(mg6(uid, u2a, 2), null) builds the file message vv3 synchronously ->
 * a4n.c(y3n(vv3, uid), null) stores it and queues the upload. The final state arrives through the
 * patch hook on vv3.a7(int): 2..4 = sent, 0 = failed.
 */
public final class RecordingSender {
    private RecordingSender() { }

    private static final String TAG = "RecordingSender";
    private static final String SEND_DIR = "nezumi_call_send";
    /** Cache copies older than this are removed; covers sends that never got a final state. */
    private static final long STALE_COPY_MS = 7L * 24 * 60 * 60 * 1000;
    /** Zalo's "file source" tracking value used by the chat file attach. */
    private static final int FILE_SOURCE_CHAT_ATTACH = 2;
    /** Larger recordings (long video calls) are kept on the device only. */
    private static final long MAX_SEND_BYTES = 1024L * 1024 * 1024;

    // Obfuscated Zalo 26.11.01 names, kept in one place (checked by CallRecordingPatch at patch time).
    private static final String KCLASS_OF = "u0l";          // static nu4 a(Class)
    private static final String KCLASS = "nu4";
    private static final String DI_GET = "a";               // MainApplication.a(nu4) -> Object
    private static final String SEND_FILE_USE_CASE = "o2n";
    private static final String USE_CASE_FACTORY = "n";     // o2n.n : ng6
    private static final String USE_CASE_QUEUE = "o";       // o2n.o : a4n
    private static final String FILE_INFO = "u2a";          // (path, name, ext, size, copyTime, dateAdded, checksum)
    private static final String FACTORY_PARAMS = "mg6";     // (uid, u2a, int)
    private static final String FACTORY_BUILD = "u";        // ng6.u(Object, Continuation) -> vv3
    private static final String MESSAGE = "vv3";
    private static final String MESSAGE_ID = "b";           // vv3.b : MessageId
    private static final String CLIENT_ID = "a";            // MessageId.a : String
    private static final String QUEUE_PARAMS = "y3n";       // (vv3, uid) -> "chat_send"
    private static final String QUEUE_SEND = "c";           // a4n.c(Object, hz2)
    private static final String CALLBACK = "hz2";

    private static final class Pending {
        final File copy;
        final RecordingSaver.Saved saved;
        final boolean deleteAfter;
        final RecordingProgress.Job progress;
        boolean failureShown;

        Pending(File copy, RecordingSaver.Saved saved, boolean deleteAfter, RecordingProgress.Job progress) {
            this.copy = copy;
            this.saved = saved;
            this.deleteAfter = deleteAfter;
            this.progress = progress;
        }
    }

    /** Client message id -> pending send. Guarded by the class lock. */
    private static final Map<String, Pending> PENDING = new HashMap<>();
    private static volatile boolean anyPending;

    /**
     * Called on the saver's worker thread with the cache file just copied to {@code saved}. Takes
     * ownership of {@code source}: it is sent and kept until the send ends, or deleted right away.
     */
    static void sendIfEnabled(Context context, File source, String name, String extension, long peerUid,
            boolean group, RecordingSaver.Saved saved, RecordingProgress.Job progress) {
        // Group recordings are kept on the device only: the 1-1 send path must never pick a recipient for
        // them (the 1-1 call model still holds the last 1-1 call during a group call).
        if (group || !NezumiPrefs.bool(context, NezumiPrefs.CALL_RECORDING_AUTO_SEND, false)) {
            delete(source);
            progress.sendOff();
            return;
        }
        if (source.length() > MAX_SEND_BYTES) {
            NezumiLog.w(Patch.CALL_RECORDING, TAG, "recording is " + source.length() + " bytes, too large to send");
            delete(source);
            progress.sendSkipped(RecordingProgress.SKIP_TOO_LARGE);
            RecordingProgressUi.toastIfHidden(text(context, "Bản ghi lớn hơn 1 GB, không tự động gửi (đã lưu trên máy)",
                "The recording is over 1 GB, not sent (kept on this device)"));
            return;
        }
        if (peerUid <= 0) {
            NezumiLog.w(Patch.CALL_RECORDING, TAG, "peer uid unknown, not sending");
            delete(source);
            progress.sendSkipped(RecordingProgress.SKIP_NO_RECIPIENT);
            RecordingProgressUi.toastIfHidden(text(context, "Không xác định được người nhận, chưa gửi bản ghi",
                "Recipient unknown, recording not sent"));
            return;
        }
        progress.start(RecordingProgress.Step.SEND);
        File copy = null;
        String clientId = null;
        try {
            copy = moveToSendDir(context, source, name);
            Object message = buildFileMessage(context, copy, name, extension, String.valueOf(peerUid));
            Object messageId = message.getClass().getField(MESSAGE_ID).get(message);
            clientId = (String) messageId.getClass().getField(CLIENT_ID).get(messageId);
            if (clientId == null || clientId.isEmpty()) throw new IllegalStateException("no client message id");
            boolean deleteAfter = NezumiPrefs.bool(context, NezumiPrefs.CALL_RECORDING_DELETE_AFTER_SEND, false);
            // Registered before queueing so a fast final state is not missed.
            synchronized (RecordingSender.class) {
                PENDING.put(clientId, new Pending(copy, saved, deleteAfter, progress));
                anyPending = true;
            }
            enqueue(message, String.valueOf(peerUid));
            NezumiLog.i(Patch.CALL_RECORDING, TAG, "queued " + name + " as " + clientId);
        } catch (Throwable failure) {
            NezumiLog.e(Patch.CALL_RECORDING, TAG, "auto-send failed", failure);
            if (clientId != null) {
                synchronized (RecordingSender.class) {
                    PENDING.remove(clientId);
                    anyPending = !PENDING.isEmpty();
                }
            }
            delete(copy != null ? copy : source);
            progress.sendFailed();
            RecordingProgressUi.toastIfHidden(text(context, "Không gửi được bản ghi, đã giữ file trên máy",
                "Could not send the recording, it is kept on this device"));
        }
    }

    /**
     * Patch hook at the start of vv3.a7(int), Zalo's message send-state setter. Runs for every
     * message state change, so it returns at once while no recording is being sent.
     */
    public static void onMessageState(Object message, int state) {
        if (!anyPending || message == null) return;
        try {
            Object messageId = message.getClass().getField(MESSAGE_ID).get(message);
            if (messageId == null) return;
            String clientId = (String) messageId.getClass().getField(CLIENT_ID).get(messageId);
            Pending pending;
            boolean sent = state >= 2 && state <= 4;
            synchronized (RecordingSender.class) {
                pending = PENDING.get(clientId);
                if (pending == null) return;
                if (sent) {
                    PENDING.remove(clientId);
                    anyPending = !PENDING.isEmpty();
                } else if (state != 0 || pending.failureShown) {
                    return;
                } else {
                    // Kept: a later resend of the same message can still succeed.
                    pending.failureShown = true;
                }
            }
            Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
            if (!sent) {
                NezumiLog.w(Patch.CALL_RECORDING, TAG, "send failed for " + clientId);
                pending.progress.sendFailed();
                RecordingProgressUi.toastIfHidden(text(context, "Gửi bản ghi thất bại, đã giữ file trên máy",
                    "Sending the recording failed, it is kept on this device"));
                return;
            }
            NezumiLog.i(Patch.CALL_RECORDING, TAG, "sent " + clientId);
            delete(pending.copy);
            if (pending.deleteAfter && context != null && pending.saved != null) {
                final Pending done = pending;
                new Thread(() -> {
                    if (done.saved.delete(context)) {
                        done.progress.sent(true);
                    } else {
                        done.progress.sent(false);
                        done.progress.markDeleteFailed();
                        RecordingProgressUi.toastIfHidden(text(context, "Đã gửi nhưng không xóa được bản ghi trên máy",
                            "Sent, but the recording could not be deleted"));
                    }
                }, "NezumiCallRecDelete").start();
            } else {
                pending.progress.sent(false);
            }
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "send state hook failed", failure);
        }
    }

    // ---- Zalo bridge (reflection) ----

    private static Object buildFileMessage(Context context, File file, String name, String extension, String uid)
            throws Exception {
        Object useCase = sendFileUseCase(context);
        Object factory = useCase.getClass().getField(USE_CASE_FACTORY).get(useCase);
        Class<?> infoClass = Class.forName(FILE_INFO);
        Constructor<?> infoInit = infoClass.getConstructor(String.class, String.class, String.class,
            long.class, long.class, long.class, String.class);
        Object info = infoInit.newInstance(file.getAbsolutePath(), name, extension, file.length(), 0L,
            file.lastModified(), "");
        Object params = Class.forName(FACTORY_PARAMS).getConstructor(String.class, infoClass, int.class)
            .newInstance(uid, info, FILE_SOURCE_CHAT_ATTACH);
        Object message = factory.getClass()
            .getMethod(FACTORY_BUILD, Object.class, Class.forName("kotlin.coroutines.Continuation"))
            .invoke(factory, params, null);
        if (message == null || !message.getClass().getName().equals(MESSAGE)) {
            throw new IllegalStateException("unexpected message " + message);
        }
        return message;
    }

    private static void enqueue(Object message, String uid) throws Exception {
        Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
        Object useCase = sendFileUseCase(context);
        Object queue = useCase.getClass().getField(USE_CASE_QUEUE).get(useCase);
        Class<?> messageClass = Class.forName(MESSAGE);
        Object params = Class.forName(QUEUE_PARAMS).getConstructor(messageClass, String.class).newInstance(message, uid);
        queue.getClass().getMethod(QUEUE_SEND, Object.class, Class.forName(CALLBACK)).invoke(queue, params, null);
    }

    private static Object sendFileUseCase(Context context) throws Exception {
        if (context == null) throw new IllegalStateException("no context");
        Class<?> kclassType = Class.forName(KCLASS);
        Object kclass = Class.forName(KCLASS_OF).getMethod("a", Class.class)
            .invoke(null, Class.forName(SEND_FILE_USE_CASE));
        Object useCase = context.getClass().getMethod(DI_GET, kclassType).invoke(context, kclass);
        if (useCase == null) throw new IllegalStateException("send-file use case unavailable");
        return useCase;
    }

    // ---- files ----

    /** Moves the cache file to a private send folder under its display name; clears stale copies. */
    private static File moveToSendDir(Context context, File source, String name) {
        File dir = new File(context.getCacheDir(), SEND_DIR);
        if (!dir.isDirectory() && !dir.mkdirs()) return source;
        long now = System.currentTimeMillis();
        File[] old = dir.listFiles();
        if (old != null) {
            for (File file : old) {
                if (now - file.lastModified() > STALE_COPY_MS) delete(file);
            }
        }
        File target = new File(dir, name);
        if (target.exists()) target = new File(dir, now + "_" + name);
        return source.renameTo(target) ? target : source;
    }

    private static void delete(File file) {
        if (file != null && file.exists() && !file.delete()) {
            NezumiLog.w(Patch.CALL_RECORDING, TAG, "could not delete " + file);
        }
    }

    private static String text(Context context, String vietnamese, String english) {
        return context == null || ZaloEnv.isVietnamese(Patch.CALL_RECORDING, context) ? vietnamese : english;
    }
}
