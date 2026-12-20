package io.github.sabopura.violatv.playback;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.ParcelFileDescriptor;
import android.os.Parcelable;
import android.os.RemoteException;
import android.os.SystemClock;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.function.Supplier;

import io.github.sabopura.violatv.core.Guard;

/**
 * Isolated :asr process service inside ViolaTV that runs Cohere Transcribe 2.0 Nano and Silero VAD v6.2
 * locally via libviolatv_asr.so. Receives 16 kHz mono PCM16 over an OS pipe and pushes captions & 30s
 * recaps back to the main process over a plain-Java Binder callback.
 */
public final class LocalAsrService extends Service {
    static final String DESCRIPTOR = "io.github.sabopura.violatv.playback.ILocalAsrService";
    static final String CB_DESCRIPTOR = "io.github.sabopura.violatv.playback.ILocalAsrCallback";

    static final int TX_START_SESSION = IBinder.FIRST_CALL_TRANSACTION;
    static final int TX_UPDATE_CONFIG = IBinder.FIRST_CALL_TRANSACTION + 1;
    static final int TX_REQUEST_RECAP = IBinder.FIRST_CALL_TRANSACTION + 2;
    static final int TX_RESET_STREAM = IBinder.FIRST_CALL_TRANSACTION + 3;
    static final int TX_STOP_SESSION = IBinder.FIRST_CALL_TRANSACTION + 4;

    static final int CB_ON_STATE = IBinder.FIRST_CALL_TRANSACTION;
    static final int CB_ON_CAPTION = IBinder.FIRST_CALL_TRANSACTION + 1;
    static final int CB_ON_RECAP = IBinder.FIRST_CALL_TRANSACTION + 2;

    static final int STATE_NO_MODEL = 0;
    static final int STATE_LOADING = 1;
    static final int STATE_RUNNING = 2;
    static final int STATE_ERROR = 3;

    private static final long IDLE_UNLOAD_MS = 90_000L;
    private static final AtomicInteger GLOBAL_ACTIVE = new AtomicInteger(0);

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Object sessionLock = new Object();
    private final Object queueLock = new Object();

    private final AudioChunker chunker = new AudioChunker(30, this::detectSpeech);
    private final ArrayDeque<float[]> pendingFinals = new ArrayDeque<>(4);
    private float[] pendingPartial;
    private boolean pendingRecap;

    private volatile String activeModelPath = "";
    private volatile File activeVadFile;
    private volatile boolean vadOpenAttempted;
    private volatile int activeThreads = 4;
    private volatile String activeLanguage = "auto";
    private volatile boolean activeCleanStyle = true;
    private volatile boolean sessionActive;
    private volatile boolean runningPartial;

    private ParcelFileDescriptor readPipe;
    private IBinder callback;
    private IBinder.DeathRecipient deathRecipient;
    private final AtomicLong sessionGen = new AtomicLong(0L);
    private final AtomicLong captionSeq = new AtomicLong(0L);

    final Runnable idleUnload = () -> {
        if (!sessionActive && GLOBAL_ACTIVE.get() == 0) {
            Thread t = new Thread(this::unloadIfIdle, "ViolaTV asr-unload");
            t.setDaemon(true);
            t.start();
        }
    };

    void unloadIfIdle() {
        synchronized (sessionLock) {
            if (sessionActive || GLOBAL_ACTIVE.get() > 0) return;
            LocalAsrEngine.close();
        }
        Log.i(Guard.TAG, "LocalAsrService unloaded idle model");
    }

    private final Binder binder = new Binder() {
        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code == TX_START_SESSION) {
                data.enforceInterface(DESCRIPTOR);
                String modelPath = data.readString();
                int threads = data.readInt();
                String lang = data.readString();
                boolean clean = data.readInt() != 0;
                boolean emitPartials = data.readInt() != 0;
                IBinder cb = data.readStrongBinder();
                ParcelFileDescriptor writeEnd = startSession(modelPath, threads, lang, clean, emitPartials, cb);
                reply.writeNoException();
                if (writeEnd != null) {
                    reply.writeInt(1);
                    writeEnd.writeToParcel(reply, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                } else {
                    reply.writeInt(0);
                }
                return true;
            }
            if (code == TX_UPDATE_CONFIG) {
                data.enforceInterface(DESCRIPTOR);
                String lang = data.readString();
                boolean clean = data.readInt() != 0;
                boolean emitPartials = data.readInt() != 0;
                activeLanguage = (lang != null && !lang.isEmpty()) ? lang : "auto";
                activeCleanStyle = clean;
                chunker.setEmitPartials(emitPartials);
                reply.writeNoException();
                return true;
            }
            if (code == TX_REQUEST_RECAP) {
                data.enforceInterface(DESCRIPTOR);
                synchronized (queueLock) {
                    pendingRecap = true;
                    if (runningPartial) LocalAsrEngine.requestAbort();
                    queueLock.notifyAll();
                }
                reply.writeNoException();
                return true;
            }
            if (code == TX_RESET_STREAM) {
                data.enforceInterface(DESCRIPTOR);
                LocalAsrEngine.resetVad();
                chunker.reset();
                synchronized (queueLock) {
                    pendingFinals.clear();
                    pendingPartial = null;
                    if (runningPartial) LocalAsrEngine.requestAbort();
                }
                reply.writeNoException();
                return true;
            }
            if (code == TX_STOP_SESSION) {
                data.enforceInterface(DESCRIPTOR);
                synchronized (sessionLock) {
                    stopSessionLocked(true);
                }
                reply.writeNoException();
                return true;
            }
            return super.onTransact(code, data, reply, flags);
        }
    };

    float detectSpeech(float[] samples, int offset, int length) {
        if (!LocalAsrEngine.isVadLoaded()) {
            tryOpenVad();
        }
        return LocalAsrEngine.isVadLoaded() ? LocalAsrEngine.feedVad(samples, offset, length) : -2.0f;
    }

    private void tryOpenVad() {
        File vf = activeVadFile;
        if (vf == null || vadOpenAttempted) return;
        if (LocalAsrEngine.isVadLoaded(vf)) {
            vadOpenAttempted = true;
            return;
        }
        if (vf.isFile()) {
            vadOpenAttempted = true;
            LocalAsrEngine.openVad(vf);
        }
    }

    private ParcelFileDescriptor startSession(String modelPath, int threads, String lang,
                                              boolean clean, boolean emitPartials, IBinder cb) {
        File modelFile = modelPath == null ? null : new File(modelPath);
        if (modelFile == null || !modelFile.isFile()) {
            sendState(cb, STATE_NO_MODEL, "No model");
            return null;
        }
        synchronized (sessionLock) {
            stopSessionLocked(false);
            mainHandler.removeCallbacks(idleUnload);
            activeModelPath = modelPath;
            activeVadFile = new File(modelFile.getParent(), AsrModels.VAD.fileName);
            vadOpenAttempted = false;
            activeThreads = threads > 0 ? threads : 4;
            activeLanguage = (lang != null && !lang.isEmpty()) ? lang : "auto";
            activeCleanStyle = clean;
            callback = cb;
            LocalAsrEngine.resetVad();
            chunker.reset();
            chunker.setEmitPartials(emitPartials);
            synchronized (queueLock) {
                pendingFinals.clear();
                pendingPartial = null;
                pendingRecap = false;
            }

            if (cb != null) {
                IBinder.DeathRecipient dr = () -> {
                    synchronized (sessionLock) {
                        stopSessionLocked(true);
                    }
                };
                try {
                    cb.linkToDeath(dr, 0);
                    deathRecipient = dr;
                } catch (RemoteException dead) {
                    return null;
                }
            }

            ParcelFileDescriptor[] pipe;
            try {
                pipe = ParcelFileDescriptor.createPipe();
            } catch (IOException io) {
                return null;
            }
            readPipe = pipe[0];
            long gen = sessionGen.incrementAndGet();
            sessionActive = true;
            GLOBAL_ACTIVE.incrementAndGet();

            startWorker(gen);
            startReader(pipe[0], gen);
            return pipe[1];
        }
    }

    static Function<ParcelFileDescriptor, InputStream> pipeInput = LocalAsrService::openPipeInput;
    static Supplier<Parcel> parcelObtain = Parcel::obtain;

    static InputStream openPipeInput(ParcelFileDescriptor pfd) {
        return new FileInputStream(pfd.getFileDescriptor());
    }

    private void startReader(ParcelFileDescriptor pfd, long myGen) {
        Thread t = new Thread(() -> {
            byte[] buf = new byte[1600]; // 50 ms of 16 kHz mono PCM16
            try (InputStream in = pipeInput.apply(pfd)) {
                while (sessionActive && sessionGen.get() == myGen) {
                    int n = in.read(buf);
                    if (n < 0) break;
                    if (n == 0) continue;
                    List<AudioChunker.Chunk> chunks = chunker.feedPcm16Le(buf, n);
                    if (!chunks.isEmpty()) {
                        synchronized (queueLock) {
                            for (AudioChunker.Chunk c : chunks) {
                                if (c.isFinal) {
                                    while (pendingFinals.size() >= 3) pendingFinals.removeFirst();
                                    pendingFinals.addLast(c.samples);
                                    pendingPartial = null;
                                } else {
                                    pendingPartial = c.samples;
                                }
                            }
                            queueLock.notifyAll();
                        }
                    }
                }
            } catch (Throwable ignored) {
            } finally {
                if (sessionActive && sessionGen.get() == myGen) {
                    AudioChunker.Chunk tail = chunker.flushPending();
                    if (tail != null) {
                        synchronized (queueLock) {
                            pendingFinals.addLast(tail.samples);
                            queueLock.notifyAll();
                        }
                    }
                }
            }
        }, "ViolaTV asr-reader");
        t.setDaemon(true);
        t.start();
    }

    private void startWorker(long myGen) {
        Thread t = new Thread(() -> {
            try {
                File modelFile = new File(activeModelPath);
                if (!modelFile.isFile()) {
                    sendState(callback, STATE_NO_MODEL, "No model");
                    return;
                }
                if (!LocalAsrEngine.isLoaded()) {
                    sendState(callback, STATE_LOADING, modelFile.getName());
                }
                if (!LocalAsrEngine.ensureOpen(modelFile, activeThreads)) {
                    sendState(callback, STATE_ERROR, "Failed to open model");
                    return;
                }
                tryOpenVad();
                if (sessionGen.get() != myGen) return;
                sendState(callback, STATE_RUNNING, modelFile.getName());

                while (sessionGen.get() == myGen) {
                    boolean doRecap = false;
                    float[] pcm = null;
                    boolean isFinal = false;

                    synchronized (queueLock) {
                        while (sessionGen.get() == myGen && !pendingRecap && pendingFinals.isEmpty() && pendingPartial == null) {
                            AsrClient.waitLocked(queueLock, 250L);
                        }
                        if (sessionGen.get() != myGen) break;
                        if (pendingRecap) {
                            doRecap = true;
                            pendingRecap = false;
                        } else if (!pendingFinals.isEmpty()) {
                            pcm = pendingFinals.removeFirst();
                            isFinal = true;
                        } else if (pendingPartial != null) {
                            pcm = pendingPartial;
                            pendingPartial = null;
                            isFinal = false;
                        }
                    }

                    if (doRecap) {
                        runRecap();
                    } else if (pcm != null) {
                        runChunk(pcm, isFinal);
                    }
                }
            } catch (Throwable error) {
                Log.e(Guard.TAG, "LocalAsrService worker error: " + error);
                sendState(callback, STATE_ERROR, String.valueOf(error.getMessage()));
            }
        }, "ViolaTV asr-worker");
        t.setDaemon(true);
        t.start();
    }

    private void runChunk(float[] pcm, boolean isFinal) {
        runningPartial = !isFinal;
        String raw;
        try {
            raw = LocalAsrEngine.transcribe(pcm, activeLanguage, activeCleanStyle);
        } finally {
            runningPartial = false;
        }
        String cleaned = AudioChunker.sanitizeText(raw);
        if (cleaned.isEmpty()) return;
        sendCaption(callback, cleaned, isFinal, captionSeq.incrementAndGet());
    }

    private void runRecap() {
        float[] samples = chunker.snapshotRecap(30);
        IBinder cb = callback;
        if (cb == null) return;
        if (samples.length == 0) {
            sendRecap(cb, "", 0L, "NO_AUDIO");
            return;
        }
        if (!LocalAsrEngine.isLoaded()) {
            LocalAsrEngine.ensureOpen(new File(activeModelPath), activeThreads);
        }
        long start = SystemClock.elapsedRealtime();
        String raw = LocalAsrEngine.transcribe(samples, activeLanguage, activeCleanStyle);
        long elapsed = SystemClock.elapsedRealtime() - start;
        String cleaned = AudioChunker.sanitizeText(raw);
        long audioMs = (samples.length * 1000L) / AudioChunker.SAMPLE_RATE;
        Log.i(Guard.TAG, "LocalAsrService recap audioMs=" + audioMs + " elapsedMs=" + elapsed + " chars=" + cleaned.length());
        sendRecap(cb, cleaned, audioMs, raw == null ? "ENGINE_ERROR" : "");
    }

    private void stopSessionLocked(boolean scheduleUnload) {
        boolean wasActive = sessionActive;
        sessionActive = false;
        sessionGen.incrementAndGet();
        if (wasActive) {
            GLOBAL_ACTIVE.decrementAndGet();
        }
        LocalAsrEngine.requestAbort();

        IBinder cb = callback;
        IBinder.DeathRecipient dr = deathRecipient;
        callback = null;
        deathRecipient = null;
        if (cb != null && dr != null) {
            try {
                cb.unlinkToDeath(dr, 0);
            } catch (Throwable ignored) {
            }
        }

        ParcelFileDescriptor p = readPipe;
        readPipe = null;
        if (p != null) {
            try {
                p.close();
            } catch (IOException ignored) {
            }
        }

        synchronized (queueLock) {
            pendingFinals.clear();
            pendingPartial = null;
            pendingRecap = false;
            queueLock.notifyAll();
        }

        mainHandler.removeCallbacks(idleUnload);
        if (scheduleUnload) {
            mainHandler.postDelayed(idleUnload, IDLE_UNLOAD_MS);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        synchronized (sessionLock) {
            stopSessionLocked(true);
        }
        return false;
    }

    @Override
    public void onDestroy() {
        synchronized (sessionLock) {
            stopSessionLocked(false);
        }
        mainHandler.removeCallbacks(idleUnload);
        if (GLOBAL_ACTIVE.get() == 0) {
            LocalAsrEngine.close();
        }
        super.onDestroy();
    }

    private static void sendState(IBinder cb, int state, String detail) {
        if (cb == null) return;
        Parcel data = parcelObtain.get();
        try {
            data.writeInterfaceToken(CB_DESCRIPTOR);
            data.writeInt(state);
            data.writeString(detail);
            cb.transact(CB_ON_STATE, data, null, IBinder.FLAG_ONEWAY);
        } catch (Throwable ignored) {
        } finally {
            data.recycle();
        }
    }

    private static void sendCaption(IBinder cb, String text, boolean isFinal, long seq) {
        if (cb == null) return;
        Parcel data = parcelObtain.get();
        try {
            data.writeInterfaceToken(CB_DESCRIPTOR);
            data.writeString(text);
            data.writeInt(isFinal ? 1 : 0);
            data.writeLong(seq);
            cb.transact(CB_ON_CAPTION, data, null, IBinder.FLAG_ONEWAY);
        } catch (Throwable ignored) {
        } finally {
            data.recycle();
        }
    }

    private static void sendRecap(IBinder cb, String text, long durationMs, String error) {
        Parcel data = parcelObtain.get();
        try {
            data.writeInterfaceToken(CB_DESCRIPTOR);
            data.writeString(text);
            data.writeLong(durationMs);
            data.writeString(error);
            cb.transact(CB_ON_RECAP, data, null, IBinder.FLAG_ONEWAY);
        } catch (Throwable ignored) {
        } finally {
            data.recycle();
        }
    }
}
