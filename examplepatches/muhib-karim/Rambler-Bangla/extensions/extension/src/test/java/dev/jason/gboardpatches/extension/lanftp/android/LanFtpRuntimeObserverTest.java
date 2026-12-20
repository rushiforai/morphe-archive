package dev.jason.gboardpatches.extension.lanftp.android;
import org.junit.*;
import static org.junit.Assert.*;
public final class LanFtpRuntimeObserverTest {
    @Test public void firstProgressEventIsImmediateAndLaterEventsAreThrottled() {
        assertEquals(0L, LanFtpRuntimeObserver.progressDelayMillis(Long.MIN_VALUE, 100L));
        assertEquals(750L, LanFtpRuntimeObserver.progressDelayMillis(100L, 350L));
        assertEquals(0L, LanFtpRuntimeObserver.progressDelayMillis(100L, 1_100L));
    }
    @Test public void elapsedClockRegressionCannotBypassTheThrottle() { assertEquals(1_000L, LanFtpRuntimeObserver.progressDelayMillis(500L, 400L)); }
}
