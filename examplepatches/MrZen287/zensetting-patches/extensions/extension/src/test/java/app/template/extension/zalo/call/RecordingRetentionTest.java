package app.template.extension.zalo.call;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

// [Antigravity 2026-12-06] Unit tests ensuring video (.mp4) recordings are included in auto-retention cleanup
public class RecordingRetentionTest {
    @Test
    public void matchesAudioAndVideoPrivateRecordingExtensions() {
        assertTrue(RecordingRetention.isPrivateRecordingFile("ZC-123-call.m4a"));
        assertTrue(RecordingRetention.isPrivateRecordingFile("ZC-123-call.ogg"));
        assertTrue(RecordingRetention.isPrivateRecordingFile("ZC-123-call.wav"));
        assertTrue(RecordingRetention.isPrivateRecordingFile("ZC-123-video.mp4"));
        assertFalse(RecordingRetention.isPrivateRecordingFile("zen-video-123.tmp"));
        assertFalse(RecordingRetention.isPrivateRecordingFile("notes.txt"));
        assertFalse(RecordingRetention.isPrivateRecordingFile(null));
    }
}
