package app.zaxor.extension.zalo.call;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;

/**
 * Pure-JVM regression tests for Zalo's unified pure-Java WebRTC audio tap (1-1 & group calls, Issue #6).
 */
public class JavaAudioCaptureSessionTest {

    @After
    public void resetStaticAudioState() {
        JavaAudioCaptureSession.onPlayoutInit(JavaAudioCaptureSession.DEFAULT_RATE, 1);
        JavaAudioCaptureSession.onRecordInit(JavaAudioCaptureSession.DEFAULT_RATE, 1);
    }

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
    public void idleCallAudioTapsAreSafeZeroOverheadNoOps() {
        JavaAudioCaptureSession.onPlayoutInit(48000, 1);
        JavaAudioCaptureSession.onRecordInit(48000, 1);
        JavaAudioCaptureSession.onPlayout(constantPcm((short) 1000, 480), 960);
        JavaAudioCaptureSession.onRecorded(constantPcm((short) 1000, 480), 960);
        JavaAudioCaptureSession.onPlayoutStop();
        JavaAudioCaptureSession.onRecordStop();
        assertEquals(48000, JavaAudioCaptureSession.currentPlayoutRate());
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

            // Defensive malformed inputs must never throw
            JavaAudioCaptureSession.onPlayout(null, 0);
            JavaAudioCaptureSession.onRecorded(constantPcm((short) 1, 10), -5);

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

    @Test
    public void cancelAndDeleteAndRepeatedCallTransitionsLeaveZeroLeaks() throws Exception {
        File dir = Files.createTempDirectory("zaxor_call_rec_cycles").toFile();
        try {
            // 1) Cancel immediately deletes partial WAV and releases active lock
            File cancelledFile = new File(dir, "cancelled.wav");
            JavaAudioCaptureSession cancelled = new JavaAudioCaptureSession(cancelledFile, 48000, "cancel");
            assertTrue(JavaAudioCaptureSession.activateIfIdle(cancelled));
            cancelled.begin();
            JavaAudioCaptureSession.onPlayout(constantPcm((short) 500, 480), 960);
            cancelled.cancelAndDelete();
            cancelled.awaitWriterForTest(5000L);
            assertFalse("Cancelled WAV temp file must be deleted", cancelledFile.exists());

            // 2) Voice -> Video atomic handoff via replaceActive + repeated sequential call lifecycles
            for (int cycle = 0; cycle < 4; cycle++) {
                File f1 = new File(dir, "voice_" + cycle + ".wav");
                File f2 = new File(dir, "video_" + cycle + ".wav");
                JavaAudioCaptureSession s1 = new JavaAudioCaptureSession(f1, 48000, "v1-" + cycle);
                JavaAudioCaptureSession s2 = new JavaAudioCaptureSession(f2, 48000, "v2-" + cycle);
                assertTrue(JavaAudioCaptureSession.activateIfIdle(s1));
                s1.begin();
                JavaAudioCaptureSession.onPlayout(constantPcm((short) 700, 480), 960);

                assertTrue(JavaAudioCaptureSession.replaceActive(s1, s2));
                s1.finishWavOnlyForTest();
                s2.begin();
                JavaAudioCaptureSession.onRecorded(constantPcm((short) 900, 480), 960);
                JavaAudioCaptureSession.onPlayout(constantPcm((short) 400, 480), 960);
                s2.finishWavOnlyForTest();

                s1.awaitWriterForTest(5000L);
                s2.awaitWriterForTest(5000L);
                assertTrue(f1.isFile() && f1.length() > 44);
                assertTrue(f2.isFile() && f2.length() > 44);
                //noinspection ResultOfMethodCallIgnored
                f1.delete();
                //noinspection ResultOfMethodCallIgnored
                f2.delete();
            }
        } finally {
            File[] leftover = dir.listFiles();
            if (leftover != null) {
                for (File f : leftover) {
                    //noinspection ResultOfMethodCallIgnored
                    f.delete();
                }
            }
            //noinspection ResultOfMethodCallIgnored
            dir.delete();
        }
    }
}
