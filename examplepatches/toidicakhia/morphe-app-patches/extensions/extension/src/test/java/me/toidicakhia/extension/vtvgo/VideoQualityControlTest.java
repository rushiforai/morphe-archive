package me.toidicakhia.extension.vtvgo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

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
    void restoreFullHdIfAbortedRevertsOnlyUncommittedFullHdGesture() throws Exception {
        ReflectField preferField = Reflect.declaredField(VideoQualityControl.class, "preferFullHd");
        ReflectField autoAtField = Reflect.declaredField(VideoQualityControl.class, "autoRowSelectedAt");

        preferField.setBoolean(null, true);
        autoAtField.setLong(null, 5000L);
        VideoQualityControl.restoreFullHdIfAborted(true, false, false, 1234L);
        assertFalse(preferField.getBoolean(null));
        assertEquals(1234L, autoAtField.getLong(null));

        preferField.setBoolean(null, true);
        autoAtField.setLong(null, 5000L);
        VideoQualityControl.restoreFullHdIfAborted(true, true, false, 1234L);
        assertTrue(preferField.getBoolean(null));
        assertEquals(5000L, autoAtField.getLong(null));

        preferField.setBoolean(null, false);
        autoAtField.setLong(null, 7000L);
        VideoQualityControl.restoreFullHdIfAborted(false, false, true, 1234L);
        assertFalse(preferField.getBoolean(null));
        assertEquals(7000L, autoAtField.getLong(null));
    }

    @Test
    void rewriteStreamUrlUpgradesFreeLiveMasterOnly() {
        Object player = new Object();
        String upgraded = VideoQualityControl.rewriteStreamUrl(
                player, "https://cdn.example/hls/vtv/live/vtv1/free/master.m3u8?token=abc");
        assertEquals("https://cdn.example/hls/vtv/live/vtv1/master.m3u8?token=abc", upgraded);
        assertEquals(1, VideoQualityControl.livePlayerCount());
    }

    @Test
    void indexOfLiveReturnsPositionAndSurvivesConcurrentModification() throws Exception {
        Object p1 = new Object();
        Object p2 = new Object();
        VideoQualityControl.rewriteStreamUrl(p1, "https://cdn.example/hls/vtv/live/vtv1/free/master.m3u8");
        VideoQualityControl.rewriteStreamUrl(p2, "https://cdn.example/hls/vtv/live/vtv2/free/master.m3u8");
        assertEquals(0, VideoQualityControl.indexOfLive(p1));
        assertEquals(1, VideoQualityControl.indexOfLive(p2));
        assertEquals(-1, VideoQualityControl.indexOfLive(new Object()));

        // Stress concurrent register/unregister/indexOfLive for TOCTOU safety
        Thread writer = new Thread(() -> {
            for (int i = 0; i < 500; i++) {
                Object temp = new Object();
                VideoQualityControl.rewriteStreamUrl(temp, "https://cdn.example/hls/vtv/live/vtv3/free/master.m3u8");
                VideoQualityControl.unregister(temp);
            }
        });
        writer.start();
        for (int i = 0; i < 500; i++) {
            assertDoesNotThrow(() -> VideoQualityControl.indexOfLive(p2));
        }
        writer.join();
    }

    @Test
    void recordRepreparePrunesExpiredEntriesOnInsert() {
        VideoQualityControl.recordReprepare("old@1280x720", 1_000L);
        VideoQualityControl.recordReprepare("recent@1280x720", 3_500L);
        assertEquals(2, VideoQualityControl.repreparedCount());

        // Inserting at t=4500 expires "old" (age 3500 >= 3000) while keeping "recent" (age 1000)
        VideoQualityControl.recordReprepare("new@1920x1080", 4_500L);
        assertEquals(2, VideoQualityControl.repreparedCount());
    }

    @Test
    void maxCloseButtonSizeScalesWithDensity() {
        assertEquals(64, VideoQualityControl.maxCloseButtonSizePx(1.0f));
        assertEquals(128, VideoQualityControl.maxCloseButtonSizePx(2.0f));
        assertEquals(192, VideoQualityControl.maxCloseButtonSizePx(3.0f));
        assertEquals(64, VideoQualityControl.maxCloseButtonSizePx(0.0f));
    }

    @Test
    void centeredDialogActionMatchesCompactDialogButtons() {
        // Full-width "Đóng" action of the event dialog on a 1080x2400 screen
        // at 420 dpi (density 2.625): 840 x 115 px, centred at x = 540.
        assertTrue(VideoQualityControl.isCenteredDialogAction(840, 115, 540, 1080, 2.625f));
        // Same geometry with the default 1x density fallback.
        assertTrue(VideoQualityControl.isCenteredDialogAction(840, 60, 540, 1080, 0f));
    }

    @Test
    void centeredDialogActionRejectsInlineAndOversizedControls() {
        // Inline text link: far too narrow.
        assertFalse(VideoQualityControl.isCenteredDialogAction(180, 100, 540, 1080, 2.625f));
        // Wide button stuck to the left edge: not centred.
        assertFalse(VideoQualityControl.isCenteredDialogAction(520, 115, 280, 1080, 2.625f));
        // Full-height card: not an action button.
        assertFalse(VideoQualityControl.isCenteredDialogAction(880, 800, 540, 1080, 2.625f));
        // Degenerate geometry.
        assertFalse(VideoQualityControl.isCenteredDialogAction(0, 0, 0, 1080, 2.625f));
        assertFalse(VideoQualityControl.isCenteredDialogAction(840, 115, 540, 0, 2.625f));
    }

    @Test
    void viewBridgeFieldsUseWeakReferences() throws Exception {
        assertEquals(java.lang.ref.WeakReference.class,
                Reflect.declaredField(VideoQualityControl.class, "semanticsBridge").getType());
        assertEquals(java.lang.ref.WeakReference.class,
                Reflect.declaredField(VideoQualityControl.class, "flutterJni").getType());
    }
}
