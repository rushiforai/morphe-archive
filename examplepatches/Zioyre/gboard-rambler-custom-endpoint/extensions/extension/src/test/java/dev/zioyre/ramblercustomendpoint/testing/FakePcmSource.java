package dev.zioyre.ramblercustomendpoint.testing;

import dev.zioyre.ramblercustomendpoint.audio.AudioStreamer;
import dev.zioyre.ramblercustomendpoint.audio.PcmSource;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Synthetic microphone: {@code speechFrames} of a loud 440 Hz tone followed by
 * {@code silenceFrames} of near-silence, then (optionally) blocks like a live mic.
 */
public final class FakePcmSource implements PcmSource {
    private final int speechFrames;
    private final int silenceFrames;
    private final boolean blockAtEnd;
    private final long frameDelayMs;
    private final AtomicInteger produced = new AtomicInteger();
    private volatile boolean stopped;
    public volatile boolean started;

    public FakePcmSource(int speechFrames, int silenceFrames, boolean blockAtEnd, long frameDelayMs) {
        this.speechFrames = speechFrames;
        this.silenceFrames = silenceFrames;
        this.blockAtEnd = blockAtEnd;
        this.frameDelayMs = frameDelayMs;
    }

    public int produced() {
        return produced.get();
    }

    @Override
    public void start() {
        started = true;
    }

    @Override
    public int read(byte[] buffer) {
        int idx = produced.get();
        while (idx >= speechFrames + silenceFrames) {
            if (!blockAtEnd || stopped) {
                return -1;
            }
            sleep(5);
        }
        if (stopped) {
            return -1;
        }
        if (frameDelayMs > 0) {
            sleep(frameDelayMs);
        }
        boolean speech = idx < speechFrames;
        fill(buffer, speech ? 12000 : 20, idx);
        produced.incrementAndGet();
        return buffer.length;
    }

    @Override
    public void stop() {
        stopped = true;
    }

    public static void fill(byte[] buffer, int amplitude, int frameIndex) {
        int samples = buffer.length / 2;
        for (int i = 0; i < samples; i++) {
            double t = (frameIndex * (double) AudioStreamer.FRAME_SAMPLES + i) / AudioStreamer.SAMPLE_RATE;
            int s = (int) Math.round(amplitude * Math.sin(2 * Math.PI * 440 * t));
            buffer[2 * i] = (byte) (s & 0xFF);
            buffer[2 * i + 1] = (byte) ((s >> 8) & 0xFF);
        }
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
