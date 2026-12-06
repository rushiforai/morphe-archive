package app.template.extension.zalo.call;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GroupAudioMixerTest {
    private static byte[] pcm(int... samples) {
        byte[] bytes = new byte[samples.length * 2];
        for (int index = 0; index < samples.length; index++) {
            bytes[index * 2] = (byte) samples[index];
            bytes[index * 2 + 1] = (byte) (samples[index] >> 8);
        }
        return bytes;
    }

    private static byte[] constant(int value, int samples) {
        int[] values = new int[samples];
        java.util.Arrays.fill(values, value);
        return pcm(values);
    }

    private static int sample(byte[] bytes, int index) {
        return (short) ((bytes[index * 2] & 0xFF) | (bytes[index * 2 + 1] << 8));
    }

    private static int[] mix(GroupAudioMixer mixer, byte[] playout) {
        int length = mixer.mixPlayout(playout, playout.length, mixer.outRate(), 1);
        int[] out = new int[length / 2];
        for (int index = 0; index < out.length; index++) out[index] = sample(mixer.output(), index);
        return out;
    }

    @Test
    public void playoutAloneIsCopiedAndMicIsAddedOnTop() {
        GroupAudioMixer mixer = new GroupAudioMixer(48000);
        assertEquals(1000, mix(mixer, constant(1000, 4))[0]);
        mixer.pushMic(pcm(1, 2, 3, 4), 8, 48000, 1);
        int[] out = mix(mixer, pcm(10, 20, 30, 40));
        assertEquals(11, out[0]);
        assertEquals(22, out[1]);
        assertEquals(33, out[2]);
        assertEquals(44, out[3]);
        assertEquals(0, mixer.micQueued());
    }

    @Test
    public void missingMicIsSilenceAndLeftoverMicWaitsForTheNextChunk() {
        GroupAudioMixer mixer = new GroupAudioMixer(48000);
        mixer.pushMic(pcm(5, 5), 4, 48000, 1);
        int[] out = mix(mixer, pcm(1, 1, 1, 1));
        assertEquals(6, out[0]);
        assertEquals(6, out[1]);
        assertEquals(1, out[2]);
        assertEquals(1, out[3]);
        mixer.pushMic(pcm(7, 7, 7, 7, 7, 7), 12, 48000, 1);
        assertEquals(8, mix(mixer, pcm(1, 1, 1, 1))[3]);
        assertEquals(2, mixer.micQueued());
        assertEquals(8, mix(mixer, pcm(1, 1))[1]);
    }

    @Test
    public void sumIsClippedToSixteenBits() {
        GroupAudioMixer mixer = new GroupAudioMixer(48000);
        mixer.pushMic(pcm(30000, -30000), 4, 48000, 1);
        int[] out = mix(mixer, pcm(10000, -10000));
        assertEquals(Short.MAX_VALUE, out[0]);
        assertEquals(Short.MIN_VALUE, out[1]);
    }

    @Test
    public void micQueueIsBounded() {
        GroupAudioMixer mixer = new GroupAudioMixer(48000);
        int max = 48000 * GroupAudioMixer.MAX_MIC_MS / 1000;
        for (int chunk = 0; chunk < 100; chunk++) mixer.pushMic(constant(chunk, 480), 960, 48000, 1);
        assertEquals(max, mixer.micQueued());
        assertTrue(mixer.micDropped() > 0);
        // Oldest dropped: the first mixed mic sample comes from the newest 200 ms.
        assertEquals(100 - max / 480, mix(mixer, constant(0, 480))[0]);
        // After a playout chunk the backlog is trimmed to the small mic delay bound.
        assertEquals(48000 * GroupAudioMixer.MAX_MIC_BACKLOG_MS / 1000, mixer.micQueued());
    }

    @Test
    public void clearMicDropsQueuedAudio() {
        GroupAudioMixer mixer = new GroupAudioMixer(48000);
        mixer.pushMic(constant(9, 10), 20, 48000, 1);
        mixer.clearMic();
        assertEquals(0, mixer.micQueued());
        assertEquals(1, mix(mixer, constant(1, 10))[0]);
    }

    @Test
    public void stereoIsDownmixedAndOtherRatesAreConverted() {
        GroupAudioMixer mixer = new GroupAudioMixer(48000);
        byte[] stereo = pcm(100, 300, -100, -300);
        int length = mixer.mixPlayout(stereo, stereo.length, 48000, 2);
        assertEquals(4, length);
        assertEquals(200, sample(mixer.output(), 0));
        assertEquals(-200, sample(mixer.output(), 1));
        // 10 ms at 16 kHz becomes 10 ms at 48 kHz.
        byte[] slow = constant(50, 160);
        assertEquals(480 * 2, mixer.mixPlayout(slow, slow.length, 16000, 1));
        assertEquals(50, sample(mixer.output(), 479));
        mixer.pushMic(constant(3, 160), 320, 16000, 1);
        assertEquals(480, mixer.micQueued());
    }

    @Test
    public void wavHeaderDescribesMono16BitPcm() {
        byte[] header = GroupAudioMixer.wavHeader(48000, 96000);
        assertEquals(44, header.length);
        assertEquals("RIFF", new String(header, 0, 4));
        assertEquals("WAVE", new String(header, 8, 4));
        assertEquals("data", new String(header, 36, 4));
        assertEquals(1, header[22]);                              // channels
        assertEquals(48000, (header[24] & 0xFF) | (header[25] & 0xFF) << 8 | (header[26] & 0xFF) << 16);
        assertEquals(96000, (header[40] & 0xFF) | (header[41] & 0xFF) << 8 | (header[42] & 0xFF) << 16);
        assertEquals(16, header[34]);                             // bits per sample
    }

    @Test
    public void groupRecordingsAreMarkedInTheFileName() {
        assertTrue(RecordingSaver.fileBase("Team A", true, false, 0).startsWith("Team_A_group_in_"));
        assertTrue(RecordingSaver.fileBase("Bob", false, true, 0).startsWith("Bob_out_"));
        assertTrue(RecordingSaver.fileBase("", true, true, 0).startsWith("call_group_out_"));
    }
}
