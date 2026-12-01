package dev.zioyre.ramblercustomendpoint.audio;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class GboardSpeechLevelMeterTest {

    private static byte[] squareWave(int samples, int amplitude, int dcOffset) {
        byte[] pcm = new byte[samples * 2];
        for (int i = 0; i < samples; i++) {
            int s = dcOffset + ((i & 1) == 0 ? amplitude : -amplitude);
            pcm[2 * i] = (byte) (s & 0xFF);
            pcm[2 * i + 1] = (byte) ((s >> 8) & 0xFF);
        }
        return pcm;
    }

    @Test
    public void silenceProducesZeroAndDcOffsetIsRemoved() {
        GboardSpeechLevelMeter meter = new GboardSpeechLevelMeter();
        byte[] silent = new byte[AudioStreamer.FRAME_BYTES];
        assertEquals(0, meter.updateFrame(silent, 0, silent.length));

        byte[] pureDc = squareWave(AudioStreamer.FRAME_SAMPLES, 0, 5000);
        assertEquals(0, meter.updateFrame(pureDc, 0, pureDc.length));
    }

    @Test
    public void conversationalSpeechReachesFullScaleLikeStockGboard() {
        GboardSpeechLevelMeter meter = new GboardSpeechLevelMeter();
        // Conversational speech (~ -27 dBFS, rms=1500) hits 100 on Gboard's Lshi; curve.
        byte[] speech = squareWave(AudioStreamer.FRAME_SAMPLES, 1500, 0);
        assertEquals(100, meter.updateFrame(speech, 0, speech.length));

        // Softer speech (rms=400 vs 75 floor -> ~7.2 dB -> ~77/100).
        GboardSpeechLevelMeter softMeter = new GboardSpeechLevelMeter();
        byte[] soft = squareWave(AudioStreamer.FRAME_SAMPLES, 400, 0);
        int softLevel = softMeter.updateFrame(soft, 0, soft.length);
        assertTrue("expected ~75..80, got " + softLevel, softLevel >= 74 && softLevel <= 80);
    }
}
