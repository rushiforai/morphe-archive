/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.LockSupport;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;

/**
 * Shared pure-Java WebRTC audio tap & WAV writer for BOTH 1-1 ({@link CallRecorder}) and group
 * ({@link GroupCallRecorder}) calls.
 *
 * <p>Replaces Zalo's abandoned native {@code PeerJNI.zrtc_peer_start_record_audio}
 * ({@code webrtc::FileRecorderImpl::RecordMixAudioToFile}), which segfaulted in
 * {@code __memmove_aarch64_nt} on modern Android (including Android 17 Scudo/MTE, Xiaomi 15,
 * Lenovo Legion Tab, and Samsung Note 20) whenever sample rates shifted or audio re-initialized.
 *
 * <p>Audio taps run on WebRTC's audio threads every 10 ms: while nothing records they return after
 * a single volatile read; while recording they copy into a bounded lock-free queue and never throw
 * or block. All mixing, resampling (8 kHz–192 kHz), stereo-to-mono downmixing, and WAV header
 * patching happen cleanly in Java on a dedicated writer thread.
 */
final class JavaAudioCaptureSession implements Runnable {
    private static final String TAG = "JavaAudioCapture";
    /** Default when no initPlayout was seen yet; what Zalo uses in observed 1-1 and group calls. */
    static final int DEFAULT_RATE = 48000;
    /** Queued chunks (10 ms each) before new ones are dropped if the writer thread falls behind. */
    private static final int MAX_PENDING_CHUNKS = 500;

    // Format of the WebRTC Java audio buffers, updated by init hooks (also while not recording).
    private static volatile int playoutRate = DEFAULT_RATE;
    private static volatile int playoutChannels = 1;
    private static volatile int recordRate = DEFAULT_RATE;
    private static volatile int recordChannels = 1;

    /** The currently active recording session receiving WebRTC audio taps, or null. */
    private static volatile JavaAudioCaptureSession active;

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

    final File file;
    final long startNs = System.nanoTime();
    final GroupAudioMixer mixer;
    private final String logLabel;
    private volatile boolean hasVideo;
    private final ConcurrentLinkedQueue<Chunk> queue = new ConcurrentLinkedQueue<>();
    private final AtomicInteger pending = new AtomicInteger();
    private final AtomicInteger dropped = new AtomicInteger();
    private volatile Thread writer;
    private volatile RecordingSaver.Job finishJob;
    private volatile boolean finishRequested;
    private volatile boolean cancelled;

    JavaAudioCaptureSession(File file, int rate, String logLabel) {
        this.file = file;
        this.logLabel = logLabel;
        this.mixer = new GroupAudioMixer(rate >= 8000 && rate <= 192000 ? rate : DEFAULT_RATE);
    }

    static int currentPlayoutRate() {
        int r = playoutRate;
        return r >= 8000 && r <= 192000 ? r : DEFAULT_RATE;
    }

    /**
     * Activates this session as the receiver of live WebRTC playout & mic taps only if no other
     * session is currently active (prevents accidental 1-1 vs group call clobbering).
     */
    static boolean activateIfIdle(JavaAudioCaptureSession session) {
        if (session == null) return false;
        synchronized (JavaAudioCaptureSession.class) {
            if (active != null && active != session) return false;
            active = session;
            return true;
        }
    }

    /**
     * Atomically transfers live WebRTC audio capture from {@code expected} to {@code next}
     * (used when a voice recording splits into a video recording mid-call).
     */
    static boolean replaceActive(JavaAudioCaptureSession expected, JavaAudioCaptureSession next) {
        if (next == null) return false;
        synchronized (JavaAudioCaptureSession.class) {
            if (active != expected) return false;
            active = next;
            return true;
        }
    }

    /** Detaches {@code session} if it is currently active so it stops receiving new audio chunks. */
    static void detach(JavaAudioCaptureSession session) {
        if (session == null) return;
        synchronized (JavaAudioCaptureSession.class) {
            if (active == session) active = null;
        }
    }

    // ---- WebRTC audio thread callbacks ----

    static void onPlayoutInit(int sampleRate, int channels) {
        if (sampleRate >= 8000 && sampleRate <= 192000) playoutRate = sampleRate;
        if (channels >= 1 && channels <= 2) playoutChannels = channels;
        if (active != null) {
            ZaxorLog.i(Patch.CALL_RECORDING, TAG, "playout re-init " + sampleRate + "Hz " + channels + "ch");
        }
    }

    static void onRecordInit(int sampleRate, int channels) {
        if (sampleRate >= 8000 && sampleRate <= 192000) recordRate = sampleRate;
        if (channels >= 1 && channels <= 2) recordChannels = channels;
        if (active != null) {
            ZaxorLog.i(Patch.CALL_RECORDING, TAG, "mic re-init " + sampleRate + "Hz " + channels + "ch");
        }
    }

    static void onPlayoutStop() {
        JavaAudioCaptureSession current = active;
        if (current != null) current.offerMarker(Chunk.PLAYOUT_STOP);
    }

    static void onRecordStop() {
        JavaAudioCaptureSession current = active;
        if (current != null) current.offerMarker(Chunk.MIC_STOP);
    }

    static void onPlayout(ByteBuffer buffer, int bytes) {
        JavaAudioCaptureSession current = active;
        if (current == null) return;
        current.offer(Chunk.PLAYOUT, buffer, bytes, playoutRate, playoutChannels);
    }

    static void onRecorded(ByteBuffer buffer, int bytes) {
        JavaAudioCaptureSession current = active;
        if (current == null) return;
        current.offer(Chunk.MIC, buffer, bytes, recordRate, recordChannels);
    }

    // ---- Session lifecycle ----

    void setHasVideo(boolean videoActive) {
        this.hasVideo = videoActive;
    }

    int outRate() {
        return mixer.outRate();
    }

    /** Creates the WAV placeholder header and starts the background writer thread. */
    void begin() throws IOException {
        try (OutputStream out = new FileOutputStream(file)) {
            out.write(GroupAudioMixer.wavHeader(mixer.outRate(), 0));
        }
        Thread thread = new Thread(this, "ZaxorCallRec-" + logLabel);
        writer = thread;
        thread.start();
    }

    /** Aborts a session that failed during setup before any recording started. */
    void cancelAndDelete() {
        detach(this);
        cancelled = true;
        Thread thread = writer;
        if (thread != null) {
            LockSupport.unpark(thread);
        } else {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    /** Stops taking audio; the writer drains remaining chunks, patches the WAV header, and saves. */
    void finish(RecordingSaver.Job job) {
        detach(this);
        finishJob = job;
        finishRequested = true;
        Thread thread = writer;
        if (thread != null) LockSupport.unpark(thread);
    }

    /** Package-private test hook: drains audio and finalizes the WAV header without invoking RecordingSaver. */
    void finishWavOnlyForTest() {
        detach(this);
        finishRequested = true;
        Thread thread = writer;
        if (thread != null) LockSupport.unpark(thread);
    }

    /** Audio thread: copy and queue; never throws or blocks. */
    void offer(int kind, ByteBuffer buffer, int bytes, int rate, int channels) {
        try {
            if (buffer == null || bytes <= 0 || finishRequested || cancelled) return;
            if (pending.get() >= MAX_PENDING_CHUNKS) {
                dropped.incrementAndGet();
                return;
            }
            int length = Math.min(bytes, buffer.capacity());
            if (length <= 0) return;
            byte[] copy = new byte[length];
            // Duplicate so the position WebRTC passes to AudioTrack.write stays untouched.
            ByteBuffer view = buffer.duplicate();
            ((java.nio.Buffer) view).clear();
            view.get(copy, 0, length);
            queue.offer(new Chunk(kind, copy, rate, channels));
            pending.incrementAndGet();
            Thread thread = writer;
            if (thread != null) LockSupport.unpark(thread);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "audio tap failed", failure);
        }
    }

    void offerMarker(int kind) {
        try {
            if (finishRequested || cancelled) return;
            queue.offer(new Chunk(kind, null, 0, 0));
            pending.incrementAndGet();
            Thread thread = writer;
            if (thread != null) LockSupport.unpark(thread);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "audio marker failed", failure);
        }
    }

    /** Package-private test hook: waits for the writer thread to finish draining. */
    void awaitWriterForTest(long timeoutMs) throws InterruptedException {
        Thread thread = writer;
        if (thread != null) thread.join(timeoutMs);
    }

    @Override
    public void run() {
        long data = 0;
        long playoutChunks = 0;
        long micChunks = 0;
        long padded = 0;
        boolean afterStop = false;
        int rate = mixer.outRate();
        try (OutputStream out = new BufferedOutputStream(new FileOutputStream(file, true), 64 * 1024)) {
            while (true) {
                if (cancelled) break;
                Chunk chunk = queue.poll();
                if (chunk == null) {
                    if (finishRequested && queue.isEmpty()) break;
                    LockSupport.parkNanos(20_000_000L);
                    continue;
                }
                pending.decrementAndGet();
                switch (chunk.kind) {
                    case Chunk.PLAYOUT: {
                        // Keep the WAV on the wall clock: fill gaps from audio re-inits (e.g. Bluetooth SCO
                        // switching) or video recording stalls with silence so audio and video stay in sync.
                        long samples = chunk.data.length / 2L / Math.max(1, chunk.channels) * rate
                            / Math.max(1, chunk.rate);
                        long elapsedNs = Math.max(0L, chunk.atNs - startNs);
                        long expected = (elapsedNs / 1_000_000_000L) * rate
                            + (elapsedNs % 1_000_000_000L) * rate / 1_000_000_000L - samples;
                        long lag = Math.min(expected - data / 2, (long) rate * 300L);
                        if (lag > 0 && (afterStop ? lag > rate / 50 : hasVideo && lag > rate / 2)) {
                            long bytes = lag * 2;
                            padded += bytes;
                            data += bytes;
                            byte[] zeros = new byte[(int) Math.min(bytes, 64 * 1024)];
                            while (bytes > 0 && !cancelled) {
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
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "writing " + logLabel + " recording failed", failure);
        }

        if (cancelled) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
            return;
        }

        ZaxorLog.i(Patch.CALL_RECORDING, TAG, logLabel + " wrote " + data + " bytes (" + playoutChunks
            + " playout, " + micChunks + " mic chunks, " + mixer.micDropped() + " mic samples and "
            + dropped.get() + " chunks dropped, " + padded + " bytes of silence)");

        try (RandomAccessFile wav = new RandomAccessFile(file, "rw")) {
            wav.seek(0);
            wav.write(GroupAudioMixer.wavHeader(mixer.outRate(), data));
        } catch (Throwable failure) {
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "finishing WAV header failed", failure);
        }

        RecordingSaver.Job job = finishJob;
        if (job == null) return;
        try {
            if (data == 0) {
                ZaxorLog.w(Patch.CALL_RECORDING, TAG, "no " + logLabel + " call audio arrived (Java audio not active?)");
            }
            RecordingSaver.save(job);
        } catch (Throwable failure) {
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "save failed", failure);
            if (job.progress != null) job.progress.saveFailed(null);
            RecordingProgressUi.toastIfHidden(
                CallRecorder.text("Lưu bản ghi thất bại", "Saving the recording failed"));
        }
    }
}
