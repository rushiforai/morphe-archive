package dev.zioyre.ramblercustomendpoint.audio;

import android.annotation.SuppressLint;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;

import java.io.IOException;

/**
 * Microphone capture via {@link AudioRecord}: 16 kHz, mono, {@code ENCODING_PCM_16BIT}.
 *
 * <p>Robust against transient capture glitches:</p>
 * <ul>
 *   <li>A 0-byte read (Bluetooth / audio-route change, HAL underrun) means "no data yet", not end of
 *       stream. Reading continues; only {@link #DEFAULT_ZERO_READ_TIMEOUT_MS} of consecutive zero
 *       reads end the stream (cleanly, so what was captured is still transcribed).</li>
 *   <li>{@code ERROR_DEAD_OBJECT} (the audio server dropped the recorder) reopens the recorder once
 *       and continues; any other negative code is an error ({@code mic_error}), not a clean end.</li>
 *   <li>{@link #stop()} never releases the recorder while the audio thread is inside
 *       {@code read()}: it stops recording (which unblocks the read), waits for the read to return,
 *       and only then releases it.</li>
 * </ul>
 */
public final class AudioRecordSource implements PcmSource {
    public static final long DEFAULT_ZERO_READ_TIMEOUT_MS = 2000;
    static final long ZERO_READ_BACKOFF_MS = 10;
    private static final long RELEASE_WAIT_MS = 500;

    /** Minimal recorder surface (test seam over {@link AudioRecord}). */
    interface Recorder {
        int read(byte[] buffer, int offset, int length);

        void stop();

        void release();
    }

    interface RecorderFactory {
        Recorder open() throws IOException;
    }

    private final RecorderFactory factory;
    private final long zeroReadTimeoutMs;
    private final long zeroReadBackoffMs;

    private Recorder recorder;
    private boolean stopping;
    private int readers;
    private boolean reopened;

    public AudioRecordSource() {
        this(AudioRecordSource::openAudioRecord, DEFAULT_ZERO_READ_TIMEOUT_MS, ZERO_READ_BACKOFF_MS);
    }

    AudioRecordSource(RecorderFactory factory, long zeroReadTimeoutMs, long zeroReadBackoffMs) {
        this.factory = factory;
        this.zeroReadTimeoutMs = zeroReadTimeoutMs;
        this.zeroReadBackoffMs = zeroReadBackoffMs;
    }

    @Override
    public void start() throws IOException {
        Recorder r = factory.open();
        synchronized (this) {
            recorder = r;
            stopping = false;
            reopened = false;
        }
    }

    @Override
    public int read(byte[] buffer) throws IOException {
        Recorder r;
        synchronized (this) {
            if (stopping || recorder == null) {
                return -1;
            }
            r = recorder;
            readers++;
        }
        try {
            return readLoop(r, buffer);
        } finally {
            synchronized (this) {
                readers--;
                notifyAll();
            }
        }
    }

    private int readLoop(Recorder r, byte[] buffer) throws IOException {
        int off = 0;
        long zeroSince = -1;
        while (off < buffer.length) {
            if (isStopping()) {
                return off > 0 ? off : -1;
            }
            int n = r.read(buffer, off, buffer.length - off);
            if (n > 0) {
                off += n;
                zeroSince = -1;
                continue;
            }
            if (isStopping()) {
                return off > 0 ? off : -1; // stop() unblocked the read.
            }
            if (n == 0) {
                if (off > 0) {
                    return off;
                }
                long now = System.nanoTime() / 1_000_000L;
                if (zeroSince < 0) {
                    zeroSince = now;
                } else if (now - zeroSince >= zeroReadTimeoutMs) {
                    return -1; // Mic delivered nothing for a long time: end cleanly.
                }
                sleep(zeroReadBackoffMs);
                continue;
            }
            if (off > 0) {
                return off; // Deliver what we have; the error repeats on the next read.
            }
            if (n == AudioRecord.ERROR_DEAD_OBJECT) {
                Recorder fresh = reopenOnce(r);
                if (fresh == null) {
                    if (isStopping()) {
                        return -1;
                    }
                    throw new IOException("Microphone disconnected (AudioRecord dead object)");
                }
                r = fresh;
                continue;
            }
            throw new IOException("AudioRecord read failed (" + n + ")");
        }
        return off;
    }

    /** Replaces a dead recorder once per session; returns null if not possible. */
    private Recorder reopenOnce(Recorder dead) {
        synchronized (this) {
            if (reopened || stopping || recorder != dead) {
                return null;
            }
            reopened = true;
        }
        try {
            dead.stop();
        } catch (Throwable ignored) {
            // Already dead.
        }
        try {
            dead.release();
        } catch (Throwable ignored) {
            // Already dead.
        }
        Recorder fresh;
        try {
            fresh = factory.open();
        } catch (Throwable t) {
            synchronized (this) {
                if (recorder == dead) {
                    recorder = null;
                }
            }
            return null;
        }
        synchronized (this) {
            if (stopping) {
                releaseQuietly(fresh);
                return null;
            }
            recorder = fresh;
            return fresh;
        }
    }

    @Override
    public void stop() {
        Recorder r;
        synchronized (this) {
            if (stopping) {
                return;
            }
            stopping = true;
            r = recorder;
        }
        if (r == null) {
            return;
        }
        try {
            r.stop(); // Unblocks a pending read().
        } catch (Throwable ignored) {
            // Already stopped.
        }
        synchronized (this) {
            long deadline = System.currentTimeMillis() + RELEASE_WAIT_MS;
            while (readers > 0) {
                long left = deadline - System.currentTimeMillis();
                if (left <= 0) {
                    break;
                }
                try {
                    wait(left);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            if (readers > 0) {
                // The reader is stuck in native code: release when it returns instead.
                deferRelease(r);
                return;
            }
            if (recorder == r) {
                recorder = null;
            }
        }
        releaseQuietly(r);
    }

    private void deferRelease(final Recorder r) {
        Thread t = new Thread(() -> {
            synchronized (AudioRecordSource.this) {
                while (readers > 0) {
                    try {
                        AudioRecordSource.this.wait();
                    } catch (InterruptedException e) {
                        return;
                    }
                }
                if (recorder == r) {
                    recorder = null;
                }
            }
            releaseQuietly(r);
        }, "rce-audio-release");
        t.setDaemon(true);
        t.start();
    }

    private synchronized boolean isStopping() {
        return stopping;
    }

    private static void releaseQuietly(Recorder r) {
        try {
            r.release();
        } catch (Throwable ignored) {
            // Best effort.
        }
    }

    private static void sleep(long ms) {
        if (ms <= 0) {
            return;
        }
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @SuppressLint("MissingPermission") // Gboard already holds RECORD_AUDIO; checked by the caller.
    private static Recorder openAudioRecord() throws IOException {
        int min = AudioRecord.getMinBufferSize(
                AudioStreamer.SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
        if (min <= 0) {
            throw new IOException("AudioRecord does not support 16 kHz mono PCM16 (" + min + ")");
        }
        int size = Math.max(min, AudioStreamer.FRAME_BYTES * 8);
        final AudioRecord r = new AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                AudioStreamer.SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                size);
        if (r.getState() != AudioRecord.STATE_INITIALIZED) {
            r.release();
            throw new IOException("Microphone unavailable (AudioRecord not initialized)");
        }
        r.startRecording();
        if (r.getRecordingState() != AudioRecord.RECORDSTATE_RECORDING) {
            r.release();
            throw new IOException("Microphone is busy (another app is recording)");
        }
        return new Recorder() {
            @Override
            public int read(byte[] buffer, int offset, int length) {
                return r.read(buffer, offset, length);
            }

            @Override
            public void stop() {
                r.stop();
            }

            @Override
            public void release() {
                r.release();
            }
        };
    }
}
