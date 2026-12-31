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
import java.util.concurrent.atomic.AtomicInteger;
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
        void onStateChanged(int gen, int state, String detail);
        void onCaption(int gen, String text, boolean isFinal, long seq);
        void onRecapResult(int gen, String text, long durationMs, String error);
    }

    private final AtomicInteger generation;
    private final Listener listener;
    private final Object lock = new Object();
    private final ArrayDeque<byte[]> pcmQueue = new ArrayDeque<>(MAX_QUEUE);

    private Context boundContext;
    private volatile ServiceConnection connection;
    volatile IBinder remote;
    volatile ParcelFileDescriptor writePipe;
    private volatile CloudAsr cloud;
    private volatile Session callbackBinder;

    private final class Session extends Binder implements CloudAsr.Callback {
        // A one-way callback may be suspended even after the identity check. Carry its actual stream.
        private final int gen;

        Session(int gen) {
            this.gen = gen;
        }

        @Override public void onState(int state, String detail) {
            if (this == callbackBinder) listener.onStateChanged(gen, state, detail);
        }

        @Override public void onCaption(String text, boolean isFinal, long seq) {
            if (this == callbackBinder) listener.onCaption(gen, text, isFinal, seq);
        }

        @Override public void onRecap(String text, long durationMs, String error) {
            if (this == callbackBinder) listener.onRecapResult(gen, text, durationMs, error);
        }

        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code == LocalAsrService.CB_ON_STATE) {
                data.enforceInterface(LocalAsrService.CB_DESCRIPTOR);
                int state = data.readInt();
                String detail = data.readString();
                onState(state, detail == null ? "" : detail);
                return true;
            }
            if (code == LocalAsrService.CB_ON_CAPTION) {
                data.enforceInterface(LocalAsrService.CB_DESCRIPTOR);
                String text = data.readString();
                boolean isFinal = data.readInt() != 0;
                long seq = data.readLong();
                if (text != null) onCaption(text, isFinal, seq);
                return true;
            }
            if (code == LocalAsrService.CB_ON_RECAP) {
                data.enforceInterface(LocalAsrService.CB_DESCRIPTOR);
                String text = data.readString();
                long durationMs = data.readLong();
                String error = data.readString();
                onRecap(text == null ? "" : text, durationMs, error == null ? "" : error);
                return true;
            }
            return super.onTransact(code, data, reply, flags);
        }
    }

    private final class LocalConnection implements ServiceConnection {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            if (this != connection) return;
            remote = service;
            listener.onConnected();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            if (this != connection) return;
            callbackBinder = null;
            remote = null;
            stopPipe();
            listener.onDisconnected();
        }
    }

    AsrClient(AtomicInteger generation, Listener listener) {
        this.generation = generation;
        this.listener = listener;
    }

    boolean isConnected() {
        return remote != null || cloud != null;
    }

    boolean isSessionOpen() {
        return (remote != null && writePipe != null) || cloud != null;
    }

    boolean bindLocal(Context context) {
        synchronized (lock) {
            if (connection != null) return true;
            stopCloudLocked();
            if (context == null) return false;
            Context app = context.getApplicationContext();
            Intent intent = new Intent(app, LocalAsrService.class);
            connection = new LocalConnection();
            boolean ok = app.bindService(intent, connection, Context.BIND_AUTO_CREATE | Context.BIND_IMPORTANT);
            if (ok) boundContext = app;
            else connection = null;
            return ok;
        }
    }

    boolean startCloud(String service, String apiKey, String language) {
        synchronized (lock) {
            unbindLocalLocked();
            stopCloudLocked();
            if (apiKey == null || apiKey.trim().isEmpty()) {
                listener.onStateChanged(generation.get(), LocalAsrService.STATE_ERROR, "API_KEY_MISSING");
                return false;
            }
            callbackBinder = new Session(generation.get());
            CloudAsr c = new CloudAsr(service, apiKey, language, callbackBinder);
            cloud = c;
            c.start();
            return true;
        }
    }

    boolean startLocalSession(File modelFile, int threads, String language, boolean cleanStyle, boolean emitPartials) {
        synchronized (lock) {
            IBinder svc = remote;
            if (svc == null || modelFile == null || !modelFile.isFile()) return false;
            stopPipe();
            callbackBinder = new Session(generation.get());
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
    }

    void updateConfig(String language, boolean cleanStyle, boolean emitPartials) {
        synchronized (lock) {
            CloudAsr c = cloud;
            if (c != null) {
                Session next = new Session(generation.get());
                callbackBinder = next;
                c.resetStream(next, language);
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
    }

    boolean requestRecap30s() {
        CloudAsr c = cloud;
        if (c != null) return c.requestRecap30s();
        return sendSimple(LocalAsrService.TX_REQUEST_RECAP);
    }

    void resetStream(int expected) {
        synchronized (lock) {
            if (expected != generation.get() || !isSessionOpen()) return;
            // A seek or a history clear must also retire one-way messages already in transit.
            Session next = new Session(expected);
            callbackBinder = next;
            CloudAsr c = cloud;
            if (c != null) {
                c.resetStream(next, null);
                return;
            }
            synchronized (pcmQueue) {
                pcmQueue.clear();
            }
            if (!sendSimple(LocalAsrService.TX_RESET_STREAM)) stopPipe();
        }
    }

    void stopSession() {
        synchronized (lock) {
            stopCloudLocked();
            stopPipe();
            sendSimple(LocalAsrService.TX_STOP_SESSION);
        }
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
        synchronized (pcmQueue) {
            if (writePipe == null) return;
            while (pcmQueue.size() >= MAX_QUEUE) pcmQueue.removeFirst();
            pcmQueue.addLast(pcm);
            pcmQueue.notifyAll();
        }
    }

    private void stopCloudLocked() {
        callbackBinder = null;
        CloudAsr c = cloud;
        cloud = null;
        if (c != null) c.stop();
    }

    private void unbindLocalLocked() {
        callbackBinder = null;
        stopPipe();
        sendSimple(LocalAsrService.TX_STOP_SESSION);
        ServiceConnection old = connection;
        connection = null;
        Context ctx = boundContext;
        boundContext = null;
        remote = null;
        if (ctx != null) {
            try {
                ctx.unbindService(old);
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
            if (txCode == LocalAsrService.TX_RESET_STREAM) data.writeStrongBinder(callbackBinder);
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
            Thread t = new Thread(() -> drainPipe(pfd), "ViolaTV captions-pipe");
            t.setDaemon(true);
            t.start();
        }
    }

    private void stopPipe() {
        ParcelFileDescriptor pfd;
        synchronized (lock) {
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
            while (writePipe == pfd) {
                byte[] next;
                synchronized (pcmQueue) {
                    while (writePipe == pfd && pcmQueue.isEmpty()) {
                        if (!waitLocked(pcmQueue, 250L)) return;
                    }
                    if (writePipe != pfd) break;
                    next = pcmQueue.pollFirst();
                }
                if (next != null) out.write(next);
            }
        } catch (Throwable closed) {
            // A writer waking after a restart must never take down the replacement pipe.
            synchronized (lock) {
                if (writePipe == pfd) stopPipe();
            }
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
