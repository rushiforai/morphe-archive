/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

/**
 * Mixes the two WebRTC Java audio streams of a group call into one mono 16-bit PCM stream. Plain Java
 * (unit tested), used only on the group recorder's writer thread.
 *
 * <ul>
 *   <li>Playout = the remote voices, already mixed by WebRTC.</li>
 *   <li>Mic = own voice; with Java audio the echo canceller already removed the speaker sound.</li>
 * </ul>
 *
 * Playout is the clock: every playout chunk produces one output chunk of the same duration, with as much
 * queued mic audio added on top as is available (silence when none). The mic queue is bounded so the two
 * voices never drift apart: mic audio that playout does not consume in time is dropped oldest first.
 * Input at another rate or with two channels (defensive; Zalo uses 48 kHz mono) is converted to the
 * output rate chosen when the recording starts, so one recording never changes format.
 */
final class GroupAudioMixer {
    /** Most mic audio kept while playout is stalled (e.g. during an audio-module re-init). */
    static final int MAX_MIC_MS = 200;
    /** Mic audio left over after a playout chunk is trimmed to this, bounding the mic delay. */
    static final int MAX_MIC_BACKLOG_MS = 60;

    private final int outRate;
    private final short[] mic;   // ring buffer of mono samples at outRate
    private int micStart;
    private int micCount;
    private final int maxBacklog;
    private short[] scratch = new short[0];
    private byte[] out = new byte[0];
    private long micDropped;

    GroupAudioMixer(int outRate) {
        if (outRate < 8000 || outRate > 192000) throw new IllegalArgumentException("rate " + outRate);
        this.outRate = outRate;
        this.mic = new short[Math.max(1, outRate * MAX_MIC_MS / 1000)];
        this.maxBacklog = outRate * MAX_MIC_BACKLOG_MS / 1000;
    }

    int outRate() {
        return outRate;
    }

    /** Mic samples queued for mixing. */
    int micQueued() {
        return micCount;
    }

    /** Mic samples dropped so far because playout did not consume them in time. */
    long micDropped() {
        return micDropped;
    }

    /** Forget queued mic audio (the mic stopped; its next start must not mix stale audio). */
    void clearMic() {
        micStart = 0;
        micCount = 0;
    }

    /** Queues a mic chunk: {@code length} bytes of 16-bit little-endian PCM. */
    void pushMic(byte[] pcm, int length, int rate, int channels) {
        int count = toMono(pcm, length, rate, channels);
        int from = 0;
        if (count > mic.length) {
            micDropped += count - mic.length;
            from = count - mic.length;
            count = mic.length;
        }
        int overflow = micCount + count - mic.length;
        if (overflow > 0) dropMic(overflow);
        int end = (micStart + micCount) % mic.length;
        for (int index = 0; index < count; index++) {
            mic[end] = scratch[from + index];
            if (++end == mic.length) end = 0;
        }
        micCount += count;
    }

    /**
     * Mixes a playout chunk with queued mic audio. Returns the number of output bytes, readable from
     * {@link #output()} until the next call.
     */
    int mixPlayout(byte[] pcm, int length, int rate, int channels) {
        int count = toMono(pcm, length, rate, channels);
        if (out.length < count * 2) out = new byte[count * 2];
        for (int index = 0; index < count; index++) {
            int sample = scratch[index];
            if (micCount > 0) {
                sample += mic[micStart];
                if (++micStart == mic.length) micStart = 0;
                micCount--;
            }
            if (sample > Short.MAX_VALUE) sample = Short.MAX_VALUE;
            else if (sample < Short.MIN_VALUE) sample = Short.MIN_VALUE;
            out[index * 2] = (byte) sample;
            out[index * 2 + 1] = (byte) (sample >> 8);
        }
        if (micCount > maxBacklog) dropMic(micCount - maxBacklog);
        return count * 2;
    }

    byte[] output() {
        return out;
    }

    private void dropMic(int samples) {
        int drop = Math.min(samples, micCount);
        micStart = (micStart + drop) % mic.length;
        micCount -= drop;
        micDropped += drop;
    }

    /**
     * Decodes {@code length} bytes of 16-bit little-endian PCM into {@link #scratch} as mono samples at
     * {@link #outRate}; returns the sample count.
     */
    private int toMono(byte[] pcm, int length, int rate, int channels) {
        if (pcm == null || length <= 0) return 0;
        int channelCount = channels == 2 ? 2 : 1;
        int frames = Math.min(length, pcm.length) / (2 * channelCount);
        if (frames == 0) return 0;
        short[] mono = null;
        boolean resample = rate > 0 && rate != outRate;
        short[] target = resample ? (mono = new short[frames]) : ensureScratch(frames);
        for (int frame = 0; frame < frames; frame++) {
            int offset = frame * 2 * channelCount;
            int value = (short) ((pcm[offset] & 0xFF) | (pcm[offset + 1] << 8));
            if (channelCount == 2) {
                value = (value + (short) ((pcm[offset + 2] & 0xFF) | (pcm[offset + 3] << 8))) / 2;
            }
            target[frame] = (short) value;
        }
        if (!resample) return frames;
        int count = (int) ((long) frames * outRate / rate);
        if (count <= 0) return 0;
        short[] into = ensureScratch(count);
        double step = (double) rate / outRate;
        for (int index = 0; index < count; index++) {
            double position = index * step;
            int left = (int) position;
            int right = Math.min(left + 1, frames - 1);
            double fraction = position - left;
            into[index] = (short) Math.round(mono[left] + (mono[right] - mono[left]) * fraction);
        }
        return count;
    }

    private short[] ensureScratch(int count) {
        if (scratch.length < count) scratch = new short[count];
        return scratch;
    }

    /** The 44-byte header of a mono 16-bit PCM WAV with {@code dataBytes} of samples. */
    static byte[] wavHeader(int rate, long dataBytes) {
        long data = Math.min(dataBytes, 0xFFFFFFFFL - 36);
        byte[] header = new byte[44];
        ascii(header, 0, "RIFF");
        le32(header, 4, data + 36);
        ascii(header, 8, "WAVE");
        ascii(header, 12, "fmt ");
        le32(header, 16, 16);
        le16(header, 20, 1);         // PCM
        le16(header, 22, 1);         // mono
        le32(header, 24, rate);
        le32(header, 28, rate * 2L); // byte rate
        le16(header, 32, 2);         // block align
        le16(header, 34, 16);        // bits per sample
        ascii(header, 36, "data");
        le32(header, 40, data);
        return header;
    }

    private static void ascii(byte[] into, int offset, String text) {
        for (int index = 0; index < text.length(); index++) into[offset + index] = (byte) text.charAt(index);
    }

    private static void le16(byte[] into, int offset, int value) {
        into[offset] = (byte) value;
        into[offset + 1] = (byte) (value >> 8);
    }

    private static void le32(byte[] into, int offset, long value) {
        le16(into, offset, (int) value);
        le16(into, offset + 2, (int) (value >> 16));
    }
}
