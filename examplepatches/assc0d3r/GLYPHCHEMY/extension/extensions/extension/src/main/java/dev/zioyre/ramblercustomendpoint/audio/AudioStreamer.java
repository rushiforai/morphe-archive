package dev.zioyre.ramblercustomendpoint.audio;

/**
 * Pulls fixed 80 ms frames (1280 samples = 2560 bytes) from a {@link PcmSource} on a dedicated
 * thread and hands each frame plus its 0–100 RMS level to a {@link Sink}.
 */
public final class AudioStreamer {
    public static final int SAMPLE_RATE = 16000;
    public static final int FRAME_MS = 80;
    public static final int FRAME_SAMPLES = SAMPLE_RATE * FRAME_MS / 1000;
    public static final int FRAME_BYTES = FRAME_SAMPLES * 2;

    public interface Sink {
        void onFrame(byte[] frame, int level);

        /** Source ended or failed. {@code error} is null for a clean end-of-stream. */
        void onAudioEnded(Throwable error);
    }

    private final PcmSource source;
    private final Sink sink;
    private volatile boolean running;
    private Thread thread;

    public AudioStreamer(PcmSource source, Sink sink) {
        this.source = source;
        this.sink = sink;
    }

    /** Starts the microphone synchronously (so permission/busy errors surface immediately). */
    public synchronized void start() throws java.io.IOException {
        if (running) {
            return;
        }
        source.start();
        running = true;
        thread = new Thread(this::loop, "rce-audio");
        thread.setDaemon(true);
        thread.setPriority(Thread.MAX_PRIORITY);
        thread.start();
    }

    public boolean isRunning() {
        return running;
    }

    /** Stops capture; the audio thread drains at most one in-flight frame. Idempotent. */
    public void stop() {
        Thread t;
        synchronized (this) {
            if (!running) {
                return;
            }
            running = false;
            t = thread;
        }
        source.stop();
        if (t != null && t != Thread.currentThread()) {
            try {
                t.join(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void loop() {
        Throwable error = null;
        try {
            while (running) {
                byte[] frame = new byte[FRAME_BYTES];
                int n = source.read(frame);
                if (n < 0) {
                    break;
                }
                if (n == 0) {
                    continue;
                }
                if (n < FRAME_BYTES) {
                    byte[] shorter = new byte[n - (n & 1)];
                    System.arraycopy(frame, 0, shorter, 0, shorter.length);
                    frame = shorter;
                }
                if (!running) {
                    break;
                }
                sink.onFrame(frame, LevelMeter.level(frame, 0, frame.length));
            }
        } catch (Throwable t) {
            error = t;
        }
        boolean wasRunning = running;
        running = false;
        if (wasRunning || error != null) {
            sink.onAudioEnded(error);
        }
    }
}
