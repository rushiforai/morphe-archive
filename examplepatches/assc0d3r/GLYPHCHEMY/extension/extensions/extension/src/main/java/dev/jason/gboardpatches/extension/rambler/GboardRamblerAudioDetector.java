package dev.jason.gboardpatches.extension.rambler;

import android.media.AudioFormat;

import java.nio.ByteBuffer;
import java.util.Arrays;

/** Detects speech-like changes in PCM audio without retaining or logging samples. */
final class GboardRamblerAudioDetector {
    private static final float DIGITAL_SILENCE_DB = -75f;
    private static final float QUIET_END_MARGIN_DB = 10f;
    private static final float LOUD_END_MARGIN_DB = 4f;
    private static final float ONSET_MARGIN_DB = 6f;
    private static final int NOISE_WINDOW_FRAMES = 150;
    private static final int TALK_WINDOW_FRAMES = 15;
    private static final int ONSET_WINDOW_FRAMES = 25;

    private final float[] noiseWindow = new float[NOISE_WINDOW_FRAMES];
    private final float[] sortedNoiseWindow = new float[NOISE_WINDOW_FRAMES];
    private final boolean[] loudWindow = new boolean[ONSET_WINDOW_FRAMES];
    private final boolean[] onsetWindow = new boolean[ONSET_WINDOW_FRAMES];
    private final float[] recentDb = new float[3];
    private int noiseCount;
    private int noiseIndex;
    private int frameCount;
    private int loudCount;
    private int rate;
    private int channels;
    private int samplesPerFrame;
    private int samplesInFrame;
    private int channelIndex;
    private double frameEnergy;
    private float highPassInput;
    private float highPassOutput;
    private float highPassAlpha;

    synchronized boolean process(byte[] data, int offset, int count,
            int sampleRate, int channelCount, int encoding) {
        configure(sampleRate, channelCount);
        boolean speech = false;
        int end = Math.min(data.length, offset + count);
        if (encoding == AudioFormat.ENCODING_PCM_8BIT) {
            for (int index = offset; index < end; index++) {
                speech |= sample(((data[index] & 0xff) - 128) / 128f);
            }
        } else if (encoding == AudioFormat.ENCODING_PCM_FLOAT) {
            for (int index = offset; index + 3 < end; index += 4) {
                int bits = (data[index] & 0xff) | (data[index + 1] & 0xff) << 8
                        | (data[index + 2] & 0xff) << 16 | (data[index + 3] & 0xff) << 24;
                speech |= sample(Float.intBitsToFloat(bits));
            }
        } else {
            for (int index = offset; index + 1 < end; index += 2) {
                short value = (short) ((data[index] & 0xff) | data[index + 1] << 8);
                speech |= sample(value / 32768f);
            }
        }
        return speech;
    }

    synchronized boolean process(ByteBuffer data, int count,
            int sampleRate, int channelCount, int encoding) {
        ByteBuffer view = data.duplicate();
        view.clear();
        int end = Math.min(count, view.capacity());
        configure(sampleRate, channelCount);
        boolean speech = false;
        if (encoding == AudioFormat.ENCODING_PCM_8BIT) {
            for (int index = 0; index < end; index++) {
                speech |= sample(((view.get(index) & 0xff) - 128) / 128f);
            }
        } else if (encoding == AudioFormat.ENCODING_PCM_FLOAT) {
            for (int index = 0; index + 3 < end; index += 4) {
                int bits = (view.get(index) & 0xff) | (view.get(index + 1) & 0xff) << 8
                        | (view.get(index + 2) & 0xff) << 16 | (view.get(index + 3) & 0xff) << 24;
                speech |= sample(Float.intBitsToFloat(bits));
            }
        } else {
            for (int index = 0; index + 1 < end; index += 2) {
                short value = (short) ((view.get(index) & 0xff) | view.get(index + 1) << 8);
                speech |= sample(value / 32768f);
            }
        }
        return speech;
    }

    synchronized void reset() {
        noiseCount = 0;
        noiseIndex = 0;
        frameCount = 0;
        loudCount = 0;
        rate = 0;
        channels = 0;
        samplesPerFrame = 0;
        samplesInFrame = 0;
        channelIndex = 0;
        frameEnergy = 0;
        highPassInput = 0;
        highPassOutput = 0;
        Arrays.fill(loudWindow, false);
        Arrays.fill(onsetWindow, false);
        Arrays.fill(recentDb, DIGITAL_SILENCE_DB);
    }

    private void configure(int sampleRate, int channelCount) {
        int safeRate = sampleRate > 0 ? sampleRate : 16_000;
        int safeChannels = Math.max(1, channelCount);
        if (rate == safeRate && channels == safeChannels) {
            return;
        }
        reset();
        rate = safeRate;
        channels = safeChannels;
        samplesPerFrame = Math.max(1, rate / 50);
        double rc = 1.0 / (2 * Math.PI * 150.0);
        highPassAlpha = (float) (rc / (rc + 1.0 / rate));
    }

    private boolean sample(float input) {
        int channel = channelIndex;
        channelIndex = (channelIndex + 1) % channels;
        if (channel != 0) {
            return false;
        }
        float filtered = highPassAlpha * (highPassOutput + input - highPassInput);
        highPassInput = input;
        highPassOutput = filtered;
        frameEnergy += (double) filtered * filtered;
        if (++samplesInFrame < samplesPerFrame) {
            return false;
        }
        float db = (float) (10 * Math.log10(frameEnergy / samplesInFrame + 1e-12));
        samplesInFrame = 0;
        frameEnergy = 0;
        return frame(db);
    }

    private boolean frame(float db) {
        noiseWindow[noiseIndex] = db;
        noiseIndex = (noiseIndex + 1) % NOISE_WINDOW_FRAMES;
        if (noiseCount < NOISE_WINDOW_FRAMES) {
            noiseCount++;
        }
        System.arraycopy(noiseWindow, 0, sortedNoiseWindow, 0, noiseCount);
        Arrays.sort(sortedNoiseWindow, 0, noiseCount);
        float quietEnd = sortedNoiseWindow[noiseCount / 10];
        float loudEnd = sortedNoiseWindow[Math.min(noiseCount - 1, (int) (noiseCount * 0.9f))];

        float previousLow = Math.min(recentDb[0], Math.min(recentDb[1], recentDb[2]));
        recentDb[2] = recentDb[1];
        recentDb[1] = recentDb[0];
        recentDb[0] = db;

        int slot = frameCount % ONSET_WINDOW_FRAMES;
        boolean loud = db > DIGITAL_SILENCE_DB && noiseCount >= 25
                && (db >= quietEnd + QUIET_END_MARGIN_DB || db >= loudEnd + LOUD_END_MARGIN_DB);
        loudWindow[slot] = loud;
        onsetWindow[slot] = loud && db - previousLow >= ONSET_MARGIN_DB;
        frameCount++;

        int recentLoud = 0;
        for (int index = 0; index < Math.min(TALK_WINDOW_FRAMES, frameCount); index++) {
            if (loudWindow[(frameCount - 1 - index) % ONSET_WINDOW_FRAMES]) {
                recentLoud++;
            }
        }
        boolean recentOnset = false;
        for (int index = 0; index < Math.min(ONSET_WINDOW_FRAMES, frameCount); index++) {
            recentOnset |= onsetWindow[index];
        }
        return recentLoud >= 3 && recentOnset;
    }
}
