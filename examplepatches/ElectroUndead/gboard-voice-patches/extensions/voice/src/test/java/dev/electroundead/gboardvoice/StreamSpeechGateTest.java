package dev.electroundead.gboardvoice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class StreamSpeechGateTest {

    @Test
    public void vivoQuietMicSilenceDoesNotTriggerStreaming() {
        StreamSpeechGate gate = new StreamSpeechGate(StreamSpeechGate.SENSITIVITY_AUTO);
        for (double rms : new double[]{10.0, 12.0, 13.0, 11.5, 29.0, 13.2, 10.8}) {
            assertFalse("Silence rms=" + rms + " must not trigger", gate.onChunkRms(rms));
        }
    }

    @Test
    public void vivoQuietMicSpeechTriggersImmediately() {
        StreamSpeechGate gate = new StreamSpeechGate(StreamSpeechGate.SENSITIVITY_AUTO);
        assertFalse(gate.onChunkRms(11.0));
        assertTrue("Vivo speech rms=53 must trigger streaming", gate.onChunkRms(53.0));
        assertTrue(gate.isSpeechSeen());
    }

    @Test
    public void immediateSpeechOnFirstChunkTriggersWithoutPriorSilence() {
        StreamSpeechGate gate = new StreamSpeechGate(StreamSpeechGate.SENSITIVITY_AUTO);
        assertTrue("Speech on very first chunk at rms=62 must trigger", gate.onChunkRms(62.0));
    }

    @Test
    public void highSensitivityTriggersEarlierAndLowRejectsNoise() {
        StreamSpeechGate high = new StreamSpeechGate(StreamSpeechGate.SENSITIVITY_HIGH);
        assertTrue(high.onChunkRms(30.0));

        StreamSpeechGate low = new StreamSpeechGate(StreamSpeechGate.SENSITIVITY_LOW);
        assertFalse(low.onChunkRms(40.0));
        assertFalse(low.onChunkRms(60.0));
        assertTrue(low.onChunkRms(130.0));
    }

    @Test
    public void softwareGainNeverAmplifiesSilenceAndBoostsQuietSpeechSafely() {
        float[] pureSilence = new float[]{0.0008f, -0.0012f, 0.0010f};
        assertEquals(1.0f, StreamSpeechGate.computeSafeGain(pureSilence, 0.0012f, 2.5f, 0.005f, 0.20f), 0.001f);

        float[] quietVivo = new float[]{0.008f, -0.015f, 0.012f};
        assertEquals(2.5f, StreamSpeechGate.computeSafeGain(quietVivo, 0.015f, 2.5f, 0.005f, 0.20f), 0.01f);
        assertEquals(5.0f, StreamSpeechGate.computeSafeGain(quietVivo, 0.015f, 5.0f, 0.003f, 0.30f), 0.01f);

        float[] loudMic = new float[]{0.35f, -0.45f, 0.30f};
        assertEquals(1.0f, StreamSpeechGate.computeSafeGain(loudMic, 0.45f, 5.0f, 0.003f, 0.30f), 0.01f);
    }

    @Test
    public void visualLevelRemainsResponsiveOnQuietMic() {
        int vivoLevel = StreamSpeechGate.computeVisualLevel(65.0, 77.0);
        assertTrue("Expected visible wave level >= 60 on Vivo speech, got " + vivoLevel, vivoLevel >= 60);
        int silenceLevel = StreamSpeechGate.computeVisualLevel(10.0, 77.0);
        assertTrue("Expected low level <= 20 on silence, got " + silenceLevel, silenceLevel <= 20);
    }
}
