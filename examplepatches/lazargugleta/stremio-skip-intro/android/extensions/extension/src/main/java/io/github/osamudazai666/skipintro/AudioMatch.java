package io.github.osamudazai666.skipintro;

import java.util.Arrays;

/** The desktop fingerprint, three numbers per 100 ms. Raw PCM never leaves the decoder worker. */
final class AudioMatch {
    final int startMs, endMs, score;
    final boolean confirmed; // Two earlier episodes match the same range.

    private AudioMatch(int startMs, int endMs, int score, boolean confirmed) {
        this.startMs = startMs;
        this.endMs = endMs;
        this.score = score;
        this.confirmed = confirmed;
    }

    /** The range that both matches share, or null if they disagree by more than a second. */
    AudioMatch confirm(AudioMatch other) {
        if (Math.abs(startMs - other.startMs) > 1000 || Math.abs(endMs - other.endMs) > 1000) return null;
        return new AudioMatch(Math.max(startMs, other.startMs), Math.min(endMs, other.endMs), Math.max(score, other.score), true);
    }

    long target(Window window, boolean quiet) {
        long end = window.fromMs + endMs;
        // Look for the pause at the actual boundary first. Applying the safety margin
        // earlier can select a different pause in the last sentence.
        return quiet ? Math.min(end - 200, window.quietEnd(end)) : end - 200;
    }

    /** A short window of audio, indexed by presentation timestamp rather than by packet count. */
    static final class Window {
        final long fromMs;
        private final short[] samples;
        private final long[] power;
        private final int[] count;

        Window(long fromMs, int lengthMs, boolean fingerprint) {
            this.fromMs = fromMs;
            samples = fingerprint ? new short[lengthMs * 8] : null;
            power = new long[lengthMs / 20];
            count = new int[power.length];
        }

        // Audio frames are interleaved PCM16. Average the front pair down to 8 kHz for
        // matching. For silence, check all channels before mixing to avoid phase cancellation.
        void add(short[] pcm, int size, long timeUs, int rate, int channels) {
            int frames = size / channels;
            if (timeUs < fromMs * 1000 - frames * 1000000L / rate
                || timeUs >= fromMs * 1000 + count.length * 20000L) return;
            int at = (int) Math.round((timeUs - fromMs * 1000) / 125.0);
            int stop = Math.min(count.length * 160 - at, (int) ((long) frames * 8000 / rate));
            for (int i = Math.max(0, -at); i < stop; i++) {
                int start = i * rate / 8000, end = (i + 1) * rate / 8000;
                long energy = 0;
                int mix = 0;
                for (int j = start; j < end; j++) {
                    int p = j * channels;
                    int peak = Math.abs((int) pcm[p]);
                    for (int ch = 1; ch < channels; ch++) peak = Math.max(peak, Math.abs((int) pcm[p + ch]));
                    energy += (long) peak * peak;
                    mix += channels == 1 ? pcm[p] : (pcm[p] + pcm[p + 1]) / 2;
                }
                int pos = at + i;
                if (samples != null) samples[pos] = (short) (mix / (end - start));
                power[pos / 160] += energy / (end - start);
                count[pos / 160]++;
            }
        }

        private boolean complete(int frame) {
            // Allow for container timecodes rounded to a millisecond. Missing data is not a pause.
            return count[frame] >= 144 && count[frame] <= 176;
        }

        long quietEnd(long endMs) {
            int first = (int) Math.max(0, (endMs - fromMs - 2500) / 20);
            int stop = (int) Math.min(count.length, (endMs - fromMs + 600) / 20);
            long nearest = endMs;
            int run = 0;
            if (endMs - fromMs > count.length * 20L) return endMs;
            for (int i = first; i < stop; i++) {
                if (!complete(i)) return endMs;
                if (power[i] <= count[i] * 10737L) { // -50 dBFS
                    run++;
                } else {
                    long pause = fromMs + i * 20L;
                    if (run >= 17 && pause - run * 20L <= endMs && pause >= endMs - 1880) {
                        nearest = Math.min(endMs, pause - 120);
                    }
                    run = 0;
                }
            }
            return run >= 17 && fromMs + (stop - run) * 20L <= endMs ? endMs : nearest;
        }

        byte[] fingerprint() {
            byte[] result = new byte[samples.length / 800 * 3];
            int last = 0;
            for (int i = 0, j = 0; j < result.length; i += 800, j += 3) {
                boolean valid = true;
                for (int n = i / 160; n < i / 160 + 5; n++) valid &= complete(n);
                if (!valid) continue;
                last = j + 3;
                long energy = 0, fast = 0, slow = 0;
                for (int n = i + 4; n < i + 800; n++) {
                    long s = samples[n], a = s - samples[n - 1], b = s - samples[n - 4];
                    energy += s * s;
                    fast += a * a;
                    slow += b * b;
                }
                double level = energy / (800.0 * 32768 * 32768);
                if (level < 1e-6) continue;
                result[j] = (byte) Math.min(255, Math.round(64 * Math.sqrt((double) fast / energy)));
                result[j + 1] = (byte) Math.min(255, Math.round(64 * Math.sqrt((double) slow / energy)));
                result[j + 2] = (byte) Math.max(1, Math.round(64 + 10 * Math.log10(level)));
            }
            return Arrays.copyOf(result, last);
        }
    }

    private static int diff(byte[] a, int i, byte[] b, int j) {
        return Math.abs((a[i] & 255) - (b[j] & 255));
    }

    /** At least 16 seconds, 80% agreeing frames and enough variation to rule out static tones. */
    static AudioMatch compare(byte[] current, byte[] previous) throws InterruptedException {
        final int min = 160, n = current.length / 3, m = previous.length / 3;
        if (n < min || m < min || current.length % 3 != 0 || previous.length % 3 != 0) return null;
        AudioMatch best = null;
        for (int shift = min - m; shift <= n - min; shift++) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedException();
            int first = -1, last = -1, hits = 0, changes = 0, score = 0;
            int stop = Math.min(n, m + shift);
            for (int i = Math.max(0, shift); i < stop; i++) {
                int a = i * 3, b = (i - shift) * 3;
                int delta = diff(current, a, previous, b) + diff(current, a + 1, previous, b + 1);
                if (current[a + 2] != 0 && previous[b + 2] != 0 && delta <= 15
                    && diff(current, a + 2, previous, b + 2) <= 10) {
                    if (first < 0) first = i;
                    if (last == i - 1 && i > first &&
                        diff(current, a, current, a - 3) + diff(current, a + 1, current, a - 2) >= 18) changes++;
                    last = i;
                    hits++;
                    score += 20 - delta;
                    int length = i - first + 1;
                    if (length >= min && hits * 5 >= length * 4 && changes * 100 >= length * 7
                        && (best == null || score > best.score)) {
                        best = new AudioMatch(first * 100, (last + 1) * 100, score, false);
                    }
                } else if ((score -= 24) <= 0 || i - last > 6) {
                    first = -1;
                    hits = changes = score = 0;
                }
            }
        }
        return best;
    }
}
