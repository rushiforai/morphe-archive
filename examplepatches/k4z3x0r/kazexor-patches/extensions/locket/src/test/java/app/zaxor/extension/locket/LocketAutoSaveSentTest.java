// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketAutoSaveSentTest.java
// Java / JUnit 4 / Unit tests for LocketAutoSaveSent scope & target filtering

package app.zaxor.extension.locket;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class LocketAutoSaveSentTest {

    @Test
    public void normalizeScopeHandlesDefaultsAndCase() {
        assertEquals(LocketAutoSaveSent.SCOPE_ALL, LocketAutoSaveSent.normalizeScope(null));
        assertEquals(LocketAutoSaveSent.SCOPE_ALL, LocketAutoSaveSent.normalizeScope(""));
        assertEquals(LocketAutoSaveSent.SCOPE_ALL, LocketAutoSaveSent.normalizeScope("unknown"));
        assertEquals(LocketAutoSaveSent.SCOPE_PHOTOS, LocketAutoSaveSent.normalizeScope(" PHOTOS "));
        assertEquals(LocketAutoSaveSent.SCOPE_VIDEOS, LocketAutoSaveSent.normalizeScope("Videos"));
    }

    @Test
    public void scopeFilteringMatchesPhotosAndVideosCorrectly() {
        assertTrue(LocketAutoSaveSent.shouldSaveForScope("all", false));
        assertTrue(LocketAutoSaveSent.shouldSaveForScope("all", true));
        assertTrue(LocketAutoSaveSent.shouldSaveForScope("photos", false));
        assertFalse(LocketAutoSaveSent.shouldSaveForScope("photos", true));
        assertFalse(LocketAutoSaveSent.shouldSaveForScope("videos", false));
        assertTrue(LocketAutoSaveSent.shouldSaveForScope("videos", true));
    }

    @Test
    public void storageTargetFilterSkipsProfileAvatarsAndDebugLogs() {
        assertTrue(LocketAutoSaveSent.isMomentStorageTarget("users/abc123/moments/1700000.jpg"));
        assertTrue(LocketAutoSaveSent.isMomentStorageTarget("users/abc123/videos/clip.mp4"));
        assertTrue(LocketAutoSaveSent.isMomentStorageTarget(null));
        assertFalse(LocketAutoSaveSent.isMomentStorageTarget("users/abc123/profile_picture.jpg"));
        assertFalse(LocketAutoSaveSent.isMomentStorageTarget("groups/g1/avatar.webp"));
        assertFalse(LocketAutoSaveSent.isMomentStorageTarget("users/abc123/debug_log.txt"));
    }

    @Test
    public void videoDetectionRecognizesVideoPathsAndExtensions() {
        assertTrue(LocketAutoSaveSent.isVideoUpload("users/u1/video_123", "/cache/out.mp4"));
        assertTrue(LocketAutoSaveSent.isVideoUpload("users/u1/clip", "file:///tmp/movie.MOV"));
        assertFalse(LocketAutoSaveSent.isVideoUpload("users/u1/moment.jpg", "/cache/photo.webp"));
    }
}
