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
    private volatile long streamRevision;

    private volatile String activeModelPath = "";
    private volatile File activeVadFile;
    private volatile boolean vadOpenAttempted;
    private volatile int activeThreads = 4;
    private volatile String activeLanguage = "auto";
    private volatile boolean activeCleanStyle = true;
    private volatile boolean sessionActive;
    private volatile boolean runningPartial;

    private ParcelFileDescriptor readPipe;
    private IBinder callback; // Owns the session and its death recipient.
    private IBinder streamCallback; // Receives new work after a reset. Guarded by queueLock.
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
        if (LocalAsrEngine.closeIfIdle(() -> !sessionActive && GLOBAL_ACTIVE.get() == 0)) {
            Log.i(Guard.TAG, "LocalAsrService unloaded idle model");
        }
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
                    if (!sessionActive || streamCallback == null) return false;
                    pendingRecap = true;
                    if (runningPartial) LocalAsrEngine.requestAbort();
                    queueLock.notifyAll();
                }
                reply.writeNoException();
                return true;
            }
            if (code == TX_RESET_STREAM) {
                data.enforceInterface(DESCRIPTOR);
                synchronized (queueLock) {
                    if (!sessionActive) return false;
                    streamRevision++;
                    streamCallback = data.readStrongBinder();
                    LocalAsrEngine.resetVad();
                    chunker.reset();
                    pendingFinals.clear();
                    pendingPartial = null;
                    pendingRecap = false;
                    LocalAsrEngine.requestAbort();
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
                streamCallback = cb;
                pendingFinals.clear();
                pendingPartial = null;
                pendingRecap = false;
            }

            if (cb != null) {
                IBinder.DeathRecipient dr = () -> {
                    synchronized (sessionLock) {
                        if (callback == cb) stopSessionLocked(true);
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

            startWorker(gen, cb);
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
                    long revision = streamRevision;
                    int n = in.read(buf);
                    if (n < 0) break;
                    if (n == 0) continue;
                    synchronized (queueLock) {
                        if (sessionGen.get() != myGen || revision != streamRevision) continue;
                        List<AudioChunker.Chunk> chunks = chunker.feedPcm16Le(buf, n);
                        for (AudioChunker.Chunk c : chunks) {
                            if (c.isFinal) {
                                while (pendingFinals.size() >= 3) pendingFinals.removeFirst();
                                pendingFinals.addLast(c.samples);
                                pendingPartial = null;
                            } else {
                                pendingPartial = c.samples;
                            }
                        }
                        if (!chunks.isEmpty()) queueLock.notifyAll();
                    }
                }
            } catch (Throwable ignored) {
            } finally {
                synchronized (queueLock) {
                    if (sessionActive && sessionGen.get() == myGen) {
                        AudioChunker.Chunk tail = chunker.flushPending();
                        if (tail != null) {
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

    private void startWorker(long myGen, IBinder recipient) {
        Thread t = new Thread(() -> {
            try {
                File modelFile = new File(activeModelPath);
                if (!modelFile.isFile()) {
                    failSession(myGen, STATE_NO_MODEL, "No model");
                    return;
                }
                if (!LocalAsrEngine.isLoaded()) {
                    sendState(recipient, STATE_LOADING, modelFile.getName());
                }
                if (!LocalAsrEngine.ensureOpen(modelFile, activeThreads)) {
                    failSession(myGen, STATE_ERROR, "Failed to open model");
                    return;
                }
                tryOpenVad();
                if (sessionGen.get() != myGen) return;
                sendState(recipient, STATE_RUNNING, modelFile.getName());

                while (sessionGen.get() == myGen) {
                    boolean doRecap = false;
                    IBinder output;
                    long revision;
                    float[] pcm = null;
                    boolean isFinal = false;

                    synchronized (queueLock) {
                        while (sessionGen.get() == myGen && !pendingRecap && pendingFinals.isEmpty() && pendingPartial == null) {
                            AsrClient.waitLocked(queueLock, 250L);
                        }
                        if (sessionGen.get() != myGen) break;
                        revision = streamRevision;
                        output = streamCallback;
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
                        try {
                            runRecap(output, revision);
                        } catch (Throwable failed) {
                            if (revision == streamRevision) sendRecap(output, "", 0L, "ENGINE_ERROR");
                        }
                    } else if (pcm != null) {
                        try {
                            runChunk(output, revision, pcm, isFinal);
                        } catch (Throwable failed) {
                            Log.w(Guard.TAG, "Could not transcribe an audio chunk");
                        }
                    }
                }
            } catch (Throwable error) {
                Log.e(Guard.TAG, "LocalAsrService worker error: " + error);
                failSession(myGen, STATE_ERROR, String.valueOf(error.getMessage()));
            }
        }, "ViolaTV asr-worker");
        t.setDaemon(true);
        t.start();
    }

    /** A model that failed to start cannot service recaps. Retire its pipe before reporting the failure. */
    private void failSession(long myGen, int state, String detail) {
        IBinder recipient;
        synchronized (sessionLock) {
            if (sessionGen.get() != myGen) return;
            synchronized (queueLock) {
                recipient = streamCallback;
            }
            stopSessionLocked(true);
        }
        sendState(recipient, state, detail);
    }

    private void runChunk(IBinder recipient, long revision, float[] pcm, boolean isFinal) {
        runningPartial = !isFinal;
        String raw;
        try {
            raw = LocalAsrEngine.transcribe(pcm, activeLanguage, activeCleanStyle);
        } finally {
            runningPartial = false;
        }
        String cleaned = AudioChunker.sanitizeText(raw);
        if (cleaned.isEmpty() || revision != streamRevision) return;
        sendCaption(recipient, cleaned, isFinal, captionSeq.incrementAndGet());
    }

    private void runRecap(IBinder cb, long revision) {
        float[] samples = chunker.snapshotRecap(30);
        if (cb == null || revision != streamRevision) return;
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
        if (revision == streamRevision) sendRecap(cb, cleaned, audioMs, raw == null ? "ENGINE_ERROR" : "");
    }

    private void stopSessionLocked(boolean scheduleUnload) {
        boolean wasActive = sessionActive;
        sessionActive = false;
        sessionGen.incrementAndGet();
        if (wasActive) {
            GLOBAL_ACTIVE.decrementAndGet();
            LocalAsrEngine.requestAbort();
        }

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
            streamRevision++;
            streamCallback = null;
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
        // nativeClose waits for the in-flight decode. Keep the service thread free to bind a new player.
        idleUnload.run();
        super.onDestroy();
    }

    private static void sendState(IBinder cb, int state, String detail) {
        send(cb, CB_ON_STATE, data -> {
            data.writeInt(state);
            data.writeString(detail);
        });
    }

    private static void sendCaption(IBinder cb, String text, boolean isFinal, long seq) {
        send(cb, CB_ON_CAPTION, data -> {
            data.writeString(text);
            data.writeInt(isFinal ? 1 : 0);
            data.writeLong(seq);
        });
    }

    private static void sendRecap(IBinder cb, String text, long durationMs, String error) {
        send(cb, CB_ON_RECAP, data -> {
            data.writeString(text);
            data.writeLong(durationMs);
            data.writeString(error);
        });
    }

    private static void send(IBinder cb, int code, java.util.function.Consumer<Parcel> write) {
        if (cb == null) return;
        Parcel data = parcelObtain.get();
        try {
            data.writeInterfaceToken(CB_DESCRIPTOR);
            write.accept(data);
            cb.transact(code, data, null, IBinder.FLAG_ONEWAY);
        } catch (Throwable ignored) {
        } finally {
            data.recycle();
        }
    }
}
