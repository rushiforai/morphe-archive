package app.zaxor.extension.zalo.call;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;

/**
 * Pure-JVM regression tests for Zalo's unified pure-Java WebRTC audio tap (1-1 & group calls, Issue #6).
 */
public class JavaAudioCaptureSessionTest {

    private static ByteBuffer constantPcm(short value, int samples) {
        ByteBuffer buf = ByteBuffer.allocateDirect(samples * 2).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = 0; i < samples; i++) {
            buf.putShort(value);
        }
        buf.rewind();
        return buf;
    }

    @Test
    public void forceJavaAudioCoversBothOneToOneAndGroupCalls() {
        // Button ON forces safe Java WebRTC path for BOTH 1-1 and group calls.
        assertTrue(GroupCallRecorder.shouldForceJavaAudio(false, true, false, false, false, false));
        assertTrue(GroupCallRecorder.shouldForceJavaAudio(true, true, false, false, false, false));

        // Button OFF + auto-record OFF -> leave stock OpenSL ES untouched.
        assertFalse(GroupCallRecorder.shouldForceJavaAudio(false, false, false, true, true, true));
        assertFalse(GroupCallRecorder.shouldForceJavaAudio(true, false, false, true, true, true));

        // Button OFF + auto-record ON -> honor per-call-type auto-record flags.
        assertTrue(GroupCallRecorder.shouldForceJavaAudio(false, false, true, true, false, false));
        assertTrue(GroupCallRecorder.shouldForceJavaAudio(false, false, true, false, true, false));
        assertFalse(GroupCallRecorder.shouldForceJavaAudio(false, false, true, false, false, true));
        assertTrue(GroupCallRecorder.shouldForceJavaAudio(true, false, true, false, false, true));
        assertFalse(GroupCallRecorder.shouldForceJavaAudio(true, false, true, true, true, false));
    }

    @Test
    public void capturesOneToOneAudioAcrossBluetoothRateSwitchesAndFinalizesWav() throws Exception {
        File wav = Files.createTempFile("zalo_1to1_java_tap_", ".wav").toFile();
        try {
            JavaAudioCaptureSession.onPlayoutInit(48000, 1);
            JavaAudioCaptureSession.onRecordInit(48000, 1);
            assertEquals(48000, JavaAudioCaptureSession.currentPlayoutRate());

            JavaAudioCaptureSession session = new JavaAudioCaptureSession(wav, 48000, "1to1-test");
            session.begin();
            assertTrue("activateIfIdle must succeed when idle", JavaAudioCaptureSession.activateIfIdle(session));

            // Mutual exclusion: another session cannot hijack active capture while idle-check is enforced.
            File otherWav = Files.createTempFile("zalo_mutex_", ".wav").toFile();
            try {
                JavaAudioCaptureSession rival = new JavaAudioCaptureSession(otherWav, 48000, "group-rival");
                assertFalse("activateIfIdle must reject concurrent session", JavaAudioCaptureSession.activateIfIdle(rival));
                assertFalse("replaceActive with wrong expected session must fail",
                    JavaAudioCaptureSession.replaceActive(rival, rival));
            } finally {
                //noinspection ResultOfMethodCallIgnored
                otherWav.delete();
            }

            // 10 ms 48 kHz mono mic + playout (normal wideband call)
            JavaAudioCaptureSession.onRecorded(constantPcm((short) 100, 480), 960);
            JavaAudioCaptureSession.onPlayout(constantPcm((short) 200, 480), 960);

            // Simulate mid-call Bluetooth SCO switch (stop -> 16 kHz -> stop -> 48 kHz stereo)
            JavaAudioCaptureSession.onRecordStop();
            JavaAudioCaptureSession.onPlayoutStop();
            JavaAudioCaptureSession.onPlayoutInit(16000, 1);
            JavaAudioCaptureSession.onRecordInit(16000, 1);
            JavaAudioCaptureSession.onRecorded(constantPcm((short) 50, 160), 320);
            JavaAudioCaptureSession.onPlayout(constantPcm((short) 70, 160), 320);

            JavaAudioCaptureSession.onPlayoutInit(48000, 2);
            JavaAudioCaptureSession.onPlayout(constantPcm((short) 300, 960), 1920);

            // Drain writer thread and finalize WAV header without touching Android MediaStore.
            session.finishWavOnlyForTest();
            session.awaitWriterForTest(5_000L);

            byte[] wavBytes = Files.readAllBytes(wav.toPath());
            assertTrue("WAV must contain header + mixed PCM data", wavBytes.length > 44);
            assertEquals("RIFF", new String(wavBytes, 0, 4));
            assertEquals("WAVE", new String(wavBytes, 8, 4));
            assertEquals("data", new String(wavBytes, 36, 4));
            int sampleRate = (wavBytes[24] & 0xFF)
                | ((wavBytes[25] & 0xFF) << 8)
                | ((wavBytes[26] & 0xFF) << 16)
                | ((wavBytes[27] & 0xFF) << 24);
            int dataSize = (wavBytes[40] & 0xFF)
                | ((wavBytes[41] & 0xFF) << 8)
                | ((wavBytes[42] & 0xFF) << 16)
                | ((wavBytes[43] & 0xFF) << 24);
            assertEquals(48000, sampleRate);
            assertEquals(wavBytes.length - 44, dataSize);
            // Expected >= 3 chunks * 480 samples * 2 bytes = 2880 bytes (48k + 16k->48k + 48k stereo->mono)
            assertTrue("Expected >= 2880 PCM bytes, got " + dataSize, dataSize >= 2880);
            // First sample mixes mic(100) + playout(200) = 300
            short firstSample = (short) ((wavBytes[44] & 0xFF) | ((wavBytes[45] & 0xFF) << 8));
            assertEquals(300, firstSample);
        } finally {
            //noinspection ResultOfMethodCallIgnored
            wav.delete();
        }
    }
}
