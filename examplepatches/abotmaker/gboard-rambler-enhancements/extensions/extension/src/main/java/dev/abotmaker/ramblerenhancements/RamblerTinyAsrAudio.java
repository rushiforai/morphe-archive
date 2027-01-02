package dev.abotmaker.ramblerenhancements;

import java.util.ArrayList;
import java.util.List;

/**
 * What the microphone heard in one part of an offline dictation: 16 kHz, one channel, in pieces of
 * {@value #CHUNK_SAMPLES} samples. Only ever in memory, never in a file.
 */
final class RamblerTinyAsrAudio {
    static final int CHUNK_SAMPLES = 1600; // 100 ms

    /** Null where a piece was let go. */
    private final List<short[]> chunks = new ArrayList<short[]>();
    private int freed;

    /** Takes over {@code chunk}. */
    synchronized void add(short[] chunk) {
        chunks.add(chunk);
        notifyAll();
    }

    /** Waits up to {@code waitMs} for a piece that isn't there yet. Null if it doesn't come. */
    synchronized float[] get(int index, long waitMs) throws InterruptedException {
        if (index >= chunks.size() && waitMs > 0L) {
            wait(waitMs);
        }
        short[] chunk = index < chunks.size() ? chunks.get(index) : null;
        if (chunk == null) {
            return null;
        }
        float[] pcm = new float[chunk.length];
        for (int i = 0; i < pcm.length; i++) {
            pcm[i] = chunk[i] / 32768.0f;
        }
        return pcm;
    }

    synchronized int size() {
        return chunks.size();
    }

    synchronized void freeBefore(int index) {
        for (; freed < Math.min(index, chunks.size()); freed++) {
            chunks.set(freed, null);
        }
    }

    /** Whether everything that was said is still there. */
    synchronized boolean isWhole() {
        return freed == 0 && !chunks.isEmpty();
    }

    synchronized void clear() {
        chunks.clear();
        freed = 0;
    }
}
