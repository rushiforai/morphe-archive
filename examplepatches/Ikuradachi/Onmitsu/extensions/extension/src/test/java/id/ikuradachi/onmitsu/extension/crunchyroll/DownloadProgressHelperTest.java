package id.ikuradachi.onmitsu.extension.crunchyroll;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class DownloadProgressHelperTest {

    private enum FakeState {
        NEW,
        PAUSED,
        IN_PROGRESS,
        COMPLETED
    }

    @Before
    public void setUp() {
        DownloadProgressHelper.resetForTest();
    }

    @Test
    public void clampPercentHandlesBoundsAndInvalidValues() {
        assertEquals(-1, DownloadProgressHelper.clampPercent(Float.NaN));
        assertEquals(-1, DownloadProgressHelper.clampPercent(Float.POSITIVE_INFINITY));
        assertEquals(-1, DownloadProgressHelper.clampPercent(Float.NEGATIVE_INFINITY));
        assertEquals(-1, DownloadProgressHelper.clampPercent(-1f));
        assertEquals(-1, DownloadProgressHelper.clampPercent(0f));
        assertEquals(-1, DownloadProgressHelper.clampPercent(0.4f));
        assertEquals(-1, DownloadProgressHelper.clampPercent(0.5f));
        assertEquals(1, DownloadProgressHelper.clampPercent(1f));
        assertEquals(42, DownloadProgressHelper.clampPercent(42.6f));
        assertEquals(99, DownloadProgressHelper.clampPercent(99.5f));
        assertEquals(100, DownloadProgressHelper.clampPercent(100f));
        assertEquals(100, DownloadProgressHelper.clampPercent(150f));
    }

    @Test
    public void isInProgressMatchesOnlyInProgressEnum() {
        assertTrue(DownloadProgressHelper.isInProgress(FakeState.IN_PROGRESS));
        assertFalse(DownloadProgressHelper.isInProgress(FakeState.NEW));
        assertFalse(DownloadProgressHelper.isInProgress(FakeState.PAUSED));
        assertFalse(DownloadProgressHelper.isInProgress(FakeState.COMPLETED));
        assertFalse(DownloadProgressHelper.isInProgress("IN_PROGRESS"));
        assertFalse(DownloadProgressHelper.isInProgress(null));
    }

    @Test
    public void onSeasonNotificationReturnsMatchingActivePercent() {
        DownloadProgressHelper.onProgressTick("ep-1", 42.6f, FakeState.IN_PROGRESS);
        assertEquals(42, DownloadProgressHelper.onSeasonNotification(null, 100, Arrays.asList("ep-1", "ep-2")));
        assertEquals(-1, DownloadProgressHelper.onSeasonNotification(null, 200, Collections.singletonList("ep-3")));
    }

    @Test
    public void pausedTickDoesNotOverwriteActivePercent() {
        DownloadProgressHelper.onProgressTick("ep-1", 55f, FakeState.IN_PROGRESS);
        DownloadProgressHelper.onProgressTick("ep-2", 90f, FakeState.PAUSED);
        assertEquals(55, DownloadProgressHelper.onSeasonNotification(null, 100, Arrays.asList("ep-1", "ep-2")));
    }

    @Test
    public void zeroPercentTickClearsStalePercent() {
        DownloadProgressHelper.onProgressTick("ep-1", 60f, FakeState.IN_PROGRESS);
        assertEquals(60, DownloadProgressHelper.onSeasonNotification(null, 100, Collections.singletonList("ep-1")));
        DownloadProgressHelper.onProgressTick("ep-2", 0f, FakeState.IN_PROGRESS);
        assertEquals(-1, DownloadProgressHelper.onSeasonNotification(null, 100, Arrays.asList("ep-1", "ep-2")));
    }

    @Test
    public void negativeOneNotificationIdIsTracked() {
        DownloadProgressHelper.onProgressTick("ep-neg1", 33f, FakeState.IN_PROGRESS);
        assertEquals(33, DownloadProgressHelper.onSeasonNotification(null, -1, Collections.singletonList("ep-neg1")));
        DownloadProgressHelper.onProgressTick("ep-neg1", 34f, FakeState.IN_PROGRESS);
        assertEquals(34, DownloadProgressHelper.onSeasonNotification(null, -1, Collections.singletonList("ep-neg1")));
    }
}
