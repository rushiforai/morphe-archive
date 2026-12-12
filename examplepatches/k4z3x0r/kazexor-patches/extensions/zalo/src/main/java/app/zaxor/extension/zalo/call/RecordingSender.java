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

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;

/**
 * Auto-send of a saved call recording: sends a private cache copy as a file message to the 1-1
 * conversation with the call peer through Zalo's own send-file use case (no chat UI), and, when
 * asked, deletes the saved recording once Zalo reports the message as sent.
 *
 * Send chain (Zalo 26.12.01, see analysis/zalo/notes/call-recording-auto-send-targets.md):
 * o2n (DI) -> ng6.u(mg6(uid, u2a, 2), null) builds the file message vv3 synchronously ->
 * a4n.c(y3n(vv3, uid), null) stores it and queues the upload. The final state arrives through the
 * patch hook on vv3.a7(int): 2..4 = sent, 0 = failed.
 */
public final class RecordingSender {
    private RecordingSender() { }

    private static final String TAG = "RecordingSender";
    private static final String SEND_DIR = "zaxor_call_send";
    /** Cache copies older than this are removed; covers sends that never got a final state. */
    private static final long STALE_COPY_MS = 7L * 24 * 60 * 60 * 1000;
    /** Zalo's "file source" tracking value used by the chat file attach. */
    private static final int FILE_SOURCE_CHAT_ATTACH = 2;
    /** Larger recordings (long video calls) are kept on the device only. */
    private static final long MAX_SEND_BYTES = 1024L * 1024 * 1024;

    private static final String DI_GET = "a";               // MainApplication.a(kclass) -> Object
    private static final String USE_CASE_FACTORY = "s";     // useCase.s : factory
    private static final String USE_CASE_QUEUE = "t";       // useCase.t : queue
    private static final String FACTORY_BUILD = "C";        // factory.C(Object, Continuation) -> message
    private static final String MESSAGE_ID = "b";           // message.b : MessageId
    private static final String CLIENT_ID = "a";            // MessageId.a : String
    private static final String QUEUE_SEND = "d";           // queue.d(Object, callback)

    // Baked at patch time from structural DEX resolution in CallRecordingPatch (26.12.01 defaults for JVM tests).
    private static String bakedKClassOf() { return "ugl"; }
    private static String bakedKClass() { return "kz4"; }
    private static String bakedSendFileUseCase() { return "mkn"; }
    private static String bakedFileInfo() { return "jca"; }
    private static String bakedFactoryParams() { return "bm6"; }
    private static String bakedMessageClass() { return "h04"; }
    private static String bakedQueueParams() { return "uln"; }
    private static String bakedCallbackClass() { return "p33"; }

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
        if (group || !ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING_AUTO_SEND, false)) {
            delete(source);
            progress.sendOff();
            return;
        }
        if (source.length() > MAX_SEND_BYTES) {
            ZaxorLog.w(Patch.CALL_RECORDING, TAG, "recording is " + source.length() + " bytes, too large to send");
            delete(source);
            progress.sendSkipped(RecordingProgress.SKIP_TOO_LARGE);
            RecordingProgressUi.toastIfHidden(text(context, "Bản ghi lớn hơn 1 GB, không tự động gửi (đã lưu trên máy)",
                "The recording is over 1 GB, not sent (kept on this device)"));
            return;
        }
        if (peerUid <= 0) {
            ZaxorLog.w(Patch.CALL_RECORDING, TAG, "peer uid unknown, not sending");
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
            boolean deleteAfter = ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING_DELETE_AFTER_SEND, false);
            // Registered before queueing so a fast final state is not missed.
            synchronized (RecordingSender.class) {
                PENDING.put(clientId, new Pending(copy, saved, deleteAfter, progress));
                anyPending = true;
            }
            enqueue(message, String.valueOf(peerUid));
            ZaxorLog.i(Patch.CALL_RECORDING, TAG, "queued " + name + " as " + clientId);
        } catch (Throwable failure) {
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "auto-send failed", failure);
            if (clientId != null) {
                synchronized (RecordingSender.class) {
                    PENDING.remove(clientId);
                    anyPending = !PENDING.isEmpty();
                }
            }
            delete(copy != null ? copy : source);
            progress.sendFailed();
            RecordingProgressUi.toastIfHidden(text(context, "Không gửi được bản ghi, đã giữ tệp trên máy",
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
                ZaxorLog.w(Patch.CALL_RECORDING, TAG, "send failed for " + clientId);
                pending.progress.sendFailed();
                RecordingProgressUi.toastIfHidden(text(context, "Gửi bản ghi thất bại, đã giữ tệp trên máy",
                    "Sending the recording failed, it is kept on this device"));
                return;
            }
            ZaxorLog.i(Patch.CALL_RECORDING, TAG, "sent " + clientId);
            delete(pending.copy);
            if (pending.deleteAfter && context != null && pending.saved != null) {
                final Pending done = pending;
                new Thread(() -> {
                    if (done.saved.delete(context)) {
                        CallRecordingIndex.removeMatching(context, done.saved.uri, done.saved.file, done.saved.name);
                        done.progress.sent(true);
                    } else {
                        done.progress.sent(false);
                        done.progress.markDeleteFailed();
                        RecordingProgressUi.toastIfHidden(text(context, "Đã gửi nhưng không xóa được bản ghi trên máy",
                            "Sent, but the recording could not be deleted"));
                    }
                }, "ZaxorCallRecDelete").start();
            } else {
                pending.progress.sent(false);
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "send state hook failed", failure);
        }
    }

    // ---- Zalo bridge (reflection) ----

    private static Class<?> requireClass(String name) throws ClassNotFoundException {
        Class<?> cls = ZaloReflectCache.findClass(name);
        if (cls == null) throw new ClassNotFoundException(name);
        return cls;
    }

    private static Object buildFileMessage(Context context, File file, String name, String extension, String uid)
            throws Exception {
        Object useCase = sendFileUseCase(context);
        Field factoryField = ZaloReflectCache.findPublicField(useCase.getClass(), USE_CASE_FACTORY);
        if (factoryField == null) throw new NoSuchFieldException(USE_CASE_FACTORY);
        Object factory = factoryField.get(useCase);
        Class<?> infoClass = requireClass(bakedFileInfo());
        Constructor<?> infoInit = ZaloReflectCache.findConstructor(infoClass, String.class, String.class, String.class,
            long.class, long.class, long.class, String.class);
        if (infoInit == null) throw new NoSuchMethodException("FileInfo ctor");
        Object info = infoInit.newInstance(file.getAbsolutePath(), name, extension, file.length(), 0L,
            file.lastModified(), "");
        Class<?> paramsCls = requireClass(bakedFactoryParams());
        Constructor<?> paramsCtor = ZaloReflectCache.findConstructor(paramsCls, String.class, infoClass, int.class);
        if (paramsCtor == null) throw new NoSuchMethodException("FactoryParams ctor");
        Object params = paramsCtor.newInstance(uid, info, FILE_SOURCE_CHAT_ATTACH);
        Method buildMethod = ZaloReflectCache.findPublicMethod(
            factory.getClass(), FACTORY_BUILD, Object.class, requireClass("kotlin.coroutines.Continuation"));
        if (buildMethod == null) throw new NoSuchMethodException(FACTORY_BUILD);
        Object message = buildMethod.invoke(factory, params, null);
        if (message == null || !message.getClass().getName().equals(bakedMessageClass())) {
            throw new IllegalStateException("unexpected message " + message);
        }
        return message;
    }

    private static void enqueue(Object message, String uid) throws Exception {
        Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
        Object useCase = sendFileUseCase(context);
        Field queueField = ZaloReflectCache.findPublicField(useCase.getClass(), USE_CASE_QUEUE);
        if (queueField == null) throw new NoSuchFieldException(USE_CASE_QUEUE);
        Object queue = queueField.get(useCase);
        Class<?> messageClass = requireClass(bakedMessageClass());
        Class<?> queueParamsCls = requireClass(bakedQueueParams());
        Constructor<?> qpCtor = ZaloReflectCache.findConstructor(queueParamsCls, messageClass, String.class);
        if (qpCtor == null) throw new NoSuchMethodException("QueueParams ctor");
        Object params = qpCtor.newInstance(message, uid);
        Method sendMethod = ZaloReflectCache.findPublicMethod(
            queue.getClass(), QUEUE_SEND, Object.class, requireClass(bakedCallbackClass()));
        if (sendMethod == null) throw new NoSuchMethodException(QUEUE_SEND);
        sendMethod.invoke(queue, params, null);
    }

    private static Object sendFileUseCase(Context context) throws Exception {
        if (context == null) throw new IllegalStateException("no context");
        Class<?> kclassType = requireClass(bakedKClass());
        Class<?> kclassOf = requireClass(bakedKClassOf());
        Method kclassMethod = ZaloReflectCache.findPublicMethod(kclassOf, "a", Class.class);
        if (kclassMethod == null) throw new NoSuchMethodException("kclassOf.a");
        Object kclass = kclassMethod.invoke(null, requireClass(bakedSendFileUseCase()));
        Method diGet = ZaloReflectCache.findPublicMethod(context.getClass(), DI_GET, kclassType);
        if (diGet == null) throw new NoSuchMethodException(DI_GET);
        Object useCase = diGet.invoke(context, kclass);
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
            ZaxorLog.w(Patch.CALL_RECORDING, TAG, "could not delete " + file);
        }
    }

    private static String text(Context context, String vietnamese, String english) {
        return context == null || ZaloEnv.isVietnamese(Patch.CALL_RECORDING, context) ? vietnamese : english;
    }
}
