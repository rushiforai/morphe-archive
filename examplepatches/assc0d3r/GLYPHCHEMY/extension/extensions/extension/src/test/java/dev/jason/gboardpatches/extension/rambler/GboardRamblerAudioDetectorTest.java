package dev.jason.gboardpatches.extension.rambler;

import org.junit.Assert;
import org.junit.Test;

public final class GboardRamblerAudioDetectorTest {
    private static final int SAMPLE_RATE = 16_000;
    private static final int SAMPLES_PER_FRAME = SAMPLE_RATE / 50;

    @Test
    public void speechAboveQuietMicrophoneNoiseIsDetected() {
        GboardRamblerAudioDetector detector = new GboardRamblerAudioDetector();
        int samples = SAMPLE_RATE * 2;
        byte[] roomNoise = tone(samples, 500, 0.001f);
        Assert.assertFalse(detector.process(roomNoise, 0, roomNoise.length,
                SAMPLE_RATE, 1, android.media.AudioFormat.ENCODING_PCM_16BIT));

        byte[] speech = tone(SAMPLE_RATE, 500, 0.04f);
        boolean detected = false;
        for (int offset = 0; offset < speech.length; offset += SAMPLES_PER_FRAME * 2) {
            detected |= detector.process(speech, offset, SAMPLES_PER_FRAME * 2,
                    SAMPLE_RATE, 1, android.media.AudioFormat.ENCODING_PCM_16BIT);
        }
        Assert.assertTrue(detected);
    }

    @Test
    public void steadyBackgroundSoundDoesNotCountAsSpeech() {
        GboardRamblerAudioDetector detector = new GboardRamblerAudioDetector();
        byte[] background = tone(SAMPLE_RATE * 3, 500, 0.02f);
        boolean detected = false;
        for (int offset = 0; offset < background.length; offset += SAMPLES_PER_FRAME * 2) {
            detected |= detector.process(background, offset, SAMPLES_PER_FRAME * 2,
                    SAMPLE_RATE, 1, android.media.AudioFormat.ENCODING_PCM_16BIT);
        }
        Assert.assertFalse(detected);
    }

    private static byte[] tone(int sampleCount, int frequency, float amplitude) {
        byte[] bytes = new byte[sampleCount * 2];
        for (int sample = 0; sample < sampleCount; sample++) {
            short value = (short) (Math.sin(2 * Math.PI * frequency * sample / SAMPLE_RATE)
                    * amplitude * Short.MAX_VALUE);
            bytes[sample * 2] = (byte) value;
            bytes[sample * 2 + 1] = (byte) (value >>> 8);
        }
        return bytes;
    }
}
