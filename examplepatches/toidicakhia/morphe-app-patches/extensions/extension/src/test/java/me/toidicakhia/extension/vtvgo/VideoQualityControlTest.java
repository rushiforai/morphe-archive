package me.toidicakhia.extension.vtvgo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class VideoQualityControlTest {
    @BeforeEach
    void setUp() {
        VideoQualityControl.resetForTest();
    }

    @Test
    void unregisterRemovesPlayerWithoutUnsupportedOperationException() {
        Object p1 = new Object();
        Object p2 = new Object();
        VideoQualityControl.register(p1);
        VideoQualityControl.register(p2);
        VideoQualityControl.unregister(p1);
        assertEquals(1, VideoQualityControl.registeredPlayerCount());
    }

    @Test
    void markLiveIgnoresNullPlayer() {
        VideoQualityControl.rewriteStreamUrl(null, "https://cdn.example/hls/vtv/live/vtv1/free/master.m3u8");
        assertEquals(0, VideoQualityControl.livePlayerCount());
    }

    @Test
    void onlyActionUpCommitsFullHdNotActionCancel() {
        // MotionEvent.ACTION_UP = 1, MotionEvent.ACTION_CANCEL = 3
        assertTrue(VideoQualityControl.shouldCommitFullHd(1, true, false));
        assertFalse(VideoQualityControl.shouldCommitFullHd(3, true, false));
        assertFalse(VideoQualityControl.shouldCommitFullHd(1, true, true));
        assertFalse(VideoQualityControl.shouldCommitFullHd(1, false, false));
    }

    @Test
    void rewriteStreamUrlUpgradesFreeLiveMasterOnly() {
        Object player = new Object();
        String upgraded = VideoQualityControl.rewriteStreamUrl(
                player, "https://cdn.example/hls/vtv/live/vtv1/free/master.m3u8?token=abc");
        assertEquals("https://cdn.example/hls/vtv/live/vtv1/master.m3u8?token=abc", upgraded);
        assertEquals(1, VideoQualityControl.livePlayerCount());
    }
}
