package io.github.sabopura.violatv.playback;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayDeque;
import java.util.function.Function;

import io.github.sabopura.violatv.core.Guard;

/**
 * Unified speech recognition client for LiveCaptions. Dispatches to either ViolaTV's own isolated
 * :asr local service (Cohere Transcribe 2.0 Nano) or cloud ASR providers (Deepgram Nova-3 / OpenAI)
 * behind a single non-blocking PCM offer API.
 */
final class AsrClient {
    static final String SVC_LOCAL = "local";
    static final String SVC_DEEPGRAM = "deepgram";
    static final String SVC_OPENAI = "openai";

    static final int MAX_QUEUE = 32;

    interface Listener {
        void onConnected();
        void onDisconnected();
        void onStateChanged(int state, String detail);
        void onCaption(String text, boolean isFinal, long seq);
        void onRecapResult(String text, long durationMs, String error);
    }

    private final Listener listener;
    private final Object lock = new Object();
    private final ArrayDeque<byte[]> pcmQueue = new ArrayDeque<>(MAX_QUEUE);

    private Context boundContext;
    private boolean bound;
    private volatile String activeService = SVC_LOCAL;
    volatile IBinder remote;
    volatile ParcelFileDescriptor writePipe;
    private volatile boolean writerRunning;
    private volatile CloudAsr cloud;

    final Binder callbackBinder = new Binder() {
        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code == LocalAsrService.CB_ON_STATE) {
                data.enforceInterface(LocalAsrService.CB_DESCRIPTOR);
                int state = data.readInt();
                String detail = data.readString();
                listener.onStateChanged(state, detail == null ? "" : detail);
                return true;
            }
            if (code == LocalAsrService.CB_ON_CAPTION) {
                data.enforceInterface(LocalAsrService.CB_DESCRIPTOR);
                String text = data.readString();
                boolean isFinal = data.readInt() != 0;
                long seq = data.readLong();
                if (text != null) listener.onCaption(text, isFinal, seq);
                return true;
            }
            if (code == LocalAsrService.CB_ON_RECAP) {
                data.enforceInterface(LocalAsrService.CB_DESCRIPTOR);
                String text = data.readString();
                long durationMs = data.readLong();
                String error = data.readString();
                listener.onRecapResult(text == null ? "" : text, durationMs, error == null ? "" : error);
                return true;
            }
            return super.onTransact(code, data, reply, flags);
        }
    };

    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            remote = service;
            listener.onConnected();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            remote = null;
            stopPipe();
            listener.onDisconnected();
        }
    };

    AsrClient(Listener listener) {
        this.listener = listener;
    }

    boolean isConnected() {
        return SVC_LOCAL.equals(activeService) ? remote != null : cloud != null;
    }

    boolean isSessionOpen() {
        return SVC_LOCAL.equals(activeService) ? (remote != null && writePipe != null) : cloud != null;
    }

    boolean bindLocal(Context context) {
        synchronized (lock) {
            stopCloudLocked();
            activeService = SVC_LOCAL;
            if (bound) return true;
            if (context == null) return false;
            Context app = context.getApplicationContext();
            Intent intent = new Intent(app, LocalAsrService.class);
            boolean ok = app.bindService(intent, connection, Context.BIND_AUTO_CREATE | Context.BIND_IMPORTANT);
            if (ok) {
                boundContext = app;
                bound = true;
            }
            return ok;
        }
    }

    boolean startCloud(String service, String apiKey, String language) {
        synchronized (lock) {
            unbindLocalLocked();
            stopCloudLocked();
            activeService = service;
            if (apiKey == null || apiKey.trim().isEmpty()) {
                listener.onStateChanged(LocalAsrService.STATE_ERROR, "API_KEY_MISSING");
                return false;
            }
            CloudAsr c = new CloudAsr(service, apiKey, language, new CloudAsr.Callback() {
                @Override public void onState(int state, String detail) { listener.onStateChanged(state, detail); }
                @Override public void onCaption(String text, boolean isFinal, long seq) { listener.onCaption(text, isFinal, seq); }
                @Override public void onRecap(String text, long durationMs, String error) { listener.onRecapResult(text, durationMs, error); }
            });
            cloud = c;
            c.start();
            return true;
        }
    }

    boolean startLocalSession(File modelFile, int threads, String language, boolean cleanStyle, boolean emitPartials) {
        IBinder svc = remote;
        if (svc == null || modelFile == null || !modelFile.isFile()) return false;
        stopPipe();
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(LocalAsrService.DESCRIPTOR);
            data.writeString(modelFile.getAbsolutePath());
            data.writeInt(threads);
            data.writeString(language);
            data.writeInt(cleanStyle ? 1 : 0);
            data.writeInt(emitPartials ? 1 : 0);
            data.writeStrongBinder(callbackBinder);
            if (!svc.transact(LocalAsrService.TX_START_SESSION, data, reply, 0)) return false;
            reply.readException();
            ParcelFileDescriptor pfd = reply.readInt() != 0
                    ? pfdReader.apply(reply)
                    : null;
            if (pfd == null) return false;
            startPipe(pfd);
            return true;
        } catch (Throwable error) {
            Log.w(Guard.TAG, "LocalAsr startSession failed: " + error);
            return false;
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    void updateConfig(String language, boolean cleanStyle, boolean emitPartials) {
        CloudAsr c = cloud;
        if (c != null) {
            c.updateLanguage(language);
            return;
        }
        IBinder svc = remote;
        if (svc == null) return;
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(LocalAsrService.DESCRIPTOR);
            data.writeString(language);
            data.writeInt(cleanStyle ? 1 : 0);
            data.writeInt(emitPartials ? 1 : 0);
            svc.transact(LocalAsrService.TX_UPDATE_CONFIG, data, reply, 0);
            reply.readException();
        } catch (Throwable ignored) {
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    boolean requestRecap30s() {
        CloudAsr c = cloud;
        if (c != null) {
            c.requestRecap30s();
            return true;
        }
        return sendSimple(LocalAsrService.TX_REQUEST_RECAP);
    }

    void resetStream() {
        CloudAsr c = cloud;
        if (c != null) {
            c.resetStream();
            return;
        }
        synchronized (pcmQueue) {
            pcmQueue.clear();
        }
        sendSimple(LocalAsrService.TX_RESET_STREAM);
    }

    void stopSession() {
        synchronized (lock) {
            stopCloudLocked();
        }
        stopPipe();
        sendSimple(LocalAsrService.TX_STOP_SESSION);
    }

    void release() {
        synchronized (lock) {
            stopCloudLocked();
            unbindLocalLocked();
        }
    }

    void offerPcm(byte[] pcm) {
        if (pcm == null || pcm.length == 0) return;
        CloudAsr c = cloud;
        if (c != null) {
            c.offerPcm(pcm);
            return;
        }
        if (!writerRunning) return;
        synchronized (pcmQueue) {
            while (pcmQueue.size() >= MAX_QUEUE) pcmQueue.removeFirst();
            pcmQueue.addLast(pcm);
            pcmQueue.notifyAll();
        }
    }

    private void stopCloudLocked() {
        CloudAsr c = cloud;
        cloud = null;
        if (c != null) c.stop();
    }

    private void unbindLocalLocked() {
        stopPipe();
        sendSimple(LocalAsrService.TX_STOP_SESSION);
        if (!bound) return;
        bound = false;
        Context ctx = boundContext;
        boundContext = null;
        remote = null;
        if (ctx != null) {
            try {
                ctx.unbindService(connection);
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    private boolean sendSimple(int txCode) {
        IBinder svc = remote;
        if (svc == null) return false;
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(LocalAsrService.DESCRIPTOR);
            if (!svc.transact(txCode, data, reply, 0)) return false;
            reply.readException();
            return true;
        } catch (Throwable ignored) {
            return false;
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    private void startPipe(ParcelFileDescriptor pfd) {
        synchronized (lock) {
            writePipe = pfd;
            writerRunning = true;
            Thread t = new Thread(() -> drainPipe(pfd), "ViolaTV captions-pipe");
            t.setDaemon(true);
            t.start();
        }
    }

    private void stopPipe() {
        ParcelFileDescriptor pfd;
        synchronized (lock) {
            writerRunning = false;
            pfd = writePipe;
            writePipe = null;
        }
        synchronized (pcmQueue) {
            pcmQueue.clear();
            pcmQueue.notifyAll();
        }
        if (pfd != null) {
            try {
                pfd.close();
            } catch (IOException ignored) {
            }
        }
    }

    static Function<Parcel, ParcelFileDescriptor> pfdReader = r -> ParcelFileDescriptor.CREATOR.createFromParcel(r);
    static Function<ParcelFileDescriptor, OutputStream> pipeOutput = AsrClient::openPipeOutput;

    static OutputStream openPipeOutput(ParcelFileDescriptor pfd) {
        return new FileOutputStream(pfd.getFileDescriptor());
    }

    private void drainPipe(ParcelFileDescriptor pfd) {
        try (OutputStream out = pipeOutput.apply(pfd)) {
            while (writerRunning) {
                byte[] next;
                synchronized (pcmQueue) {
                    while (writerRunning && pcmQueue.isEmpty()) {
                        if (!waitLocked(pcmQueue, 250L)) break;
                    }
                    if (!writerRunning) break;
                    next = pcmQueue.pollFirst();
                }
                if (next != null) out.write(next);
            }
        } catch (IOException ignored) {
        }
    }

    static boolean waitLocked(Object monitor, long ms) {
        try {
            monitor.wait(ms);
            return true;
        } catch (InterruptedException e) {
            return false;
        }
    }
}
