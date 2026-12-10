// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketMicrophoneTest.java
// Pure-JVM unit tests for LocketMicrophone RECORD_AUDIO permission & Master Pause guards (Issue #32 follow-up)

package app.zaxor.extension.locket;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class LocketMicrophoneTest {

    @Test
    public void enablesAudioOnlyWhenAppliedUnpausedActiveAndPermissionGranted() {
        assertTrue(LocketMicrophone.resolveAudioEnabled(true, false, true, true));
    }

    @Test
    public void fallsBackToSilentWhenRecordAudioPermissionDenied() {
        // Prevents CameraX PendingRecording.withAudioEnabled() from throwing SecurityException
        assertFalse(LocketMicrophone.resolveAudioEnabled(true, false, true, false));
    }

    @Test
    public void restoresStockSilentBehaviorWhenPausedOrDisabledOrNotApplied() {
        // Stock Locket Home passes enableAudio = false
        assertFalse(LocketMicrophone.resolveAudioEnabled(true, true, true, true));
        assertFalse(LocketMicrophone.resolveAudioEnabled(true, false, false, true));
        assertFalse(LocketMicrophone.resolveAudioEnabled(false, false, true, true));
    }

    @Test
    public void nullContextSafelyReportsPermissionNotGranted() {
        assertFalse(LocketMicrophone.hasRecordAudioPermission(null));
    }
}
