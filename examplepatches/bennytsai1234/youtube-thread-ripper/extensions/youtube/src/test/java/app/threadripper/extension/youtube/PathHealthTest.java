package app.threadripper.extension.youtube;

import static org.junit.Assert.*;
import org.junit.Test;

public class PathHealthTest {
    private static final long SECOND = 1_000_000_000L;
    private boolean urgent;
    private final PathHealth path = new PathHealth(() -> urgent);

    @Test public void idleDoesNotProbe() {
        assertFalse(path.probe(300 * SECOND));
        assertFalse(path.failed(500 * SECOND));
    }

    @Test public void sustainedSilenceNeedsFailedProbe() {
        path.sent(SECOND);
        path.sent(3 * SECOND);
        assertFalse(path.probe(5 * SECOND - 1));
        assertFalse(path.failed(60 * SECOND));
        assertTrue(path.probe(5 * SECOND));
        assertFalse(path.probe(6 * SECOND));
        assertFalse(path.failed(9 * SECOND - 1));
        assertTrue(path.failed(9 * SECOND));
    }

    @Test public void responseCancelsProbeAndRestartsWindow() {
        path.sent(SECOND);
        assertTrue(path.probe(5 * SECOND));
        path.answered();
        path.sent(8 * SECOND);
        assertFalse(path.failed(10 * SECOND));
        assertFalse(path.probe(10 * SECOND));
        assertTrue(path.probe(12 * SECOND));
    }

    @Test public void drainingPlaybackGetsTwoChecksBeforeEarlyFallback() {
        urgent = true;
        assertFalse(path.probe(SECOND));
        path.sent(SECOND);
        assertFalse(path.probe(3 * SECOND - 1));
        assertTrue(path.probe(3 * SECOND));
        assertFalse(path.probe(4 * SECOND - 1));
        assertFalse(path.failed(4 * SECOND));
        assertTrue(path.probe(4 * SECOND));
        assertFalse(path.probe(5 * SECOND));
        assertFalse(path.failed(5 * SECOND - 1));
        assertTrue(path.failed(5 * SECOND));
    }

    @Test public void aSlowSourceOnAWorkingPathDoesNotSwitchRoutes() {
        urgent = true;
        path.sent(SECOND);
        assertTrue(path.probe(3 * SECOND));
        assertTrue(path.probe(4 * SECOND));
        path.answered();
        assertFalse(path.failed(10 * SECOND));
        assertFalse(path.probe(20 * SECOND));
        path.sent(21 * SECOND);
        assertFalse(path.probe(22 * SECOND));
    }

    @Test public void seekOrProgressDuringAProbeRestoresTheNormalDeadline() {
        urgent = true;
        path.sent(SECOND);
        assertTrue(path.probe(3 * SECOND));
        assertTrue(path.probe(4 * SECOND));
        urgent = false;
        assertFalse(path.failed(5 * SECOND));
        assertFalse("both checks came too early", path.failed(9 * SECOND));
        assertTrue(path.probe(9 * SECOND));
        assertFalse(path.failed(13 * SECOND - 1));
        assertTrue(path.failed(13 * SECOND));
    }

    @Test public void normalProbeCanSeeRecoveryAfterASeekToCachedVideo() {
        urgent = true;
        path.sent(SECOND);
        assertTrue(path.probe(3 * SECOND));
        assertTrue(path.probe(4 * SECOND));
        urgent = false;
        assertTrue(path.probe(5 * SECOND));
        assertFalse(path.probe(6 * SECOND));
        path.answered();
        assertFalse(path.failed(9 * SECOND));
    }

    @Test public void aLateRetryCanStandInForTheNormalProbe() {
        urgent = true;
        path.sent(SECOND);
        assertTrue(path.probe(3 * SECOND));
        assertTrue(path.probe(5 * SECOND));
        urgent = false;
        assertFalse(path.probe(6 * SECOND));
        assertFalse(path.failed(9 * SECOND - 1));
        assertTrue(path.failed(9 * SECOND));
    }

    @Test public void oneMissedCheckAloneCannotTripTheEarlyDeadline() {
        urgent = true;
        path.sent(SECOND);
        assertTrue(path.probe(3 * SECOND));
        assertFalse(path.failed(6 * SECOND));
        assertTrue(path.probe(6 * SECOND));
        assertFalse(path.failed(7 * SECOND - 1));
        assertTrue(path.failed(7 * SECOND));
    }

    @Test public void dangerCanBeginDuringANormalCheck() {
        path.sent(SECOND);
        assertTrue(path.probe(5 * SECOND));
        urgent = true;
        assertTrue(path.probe(6 * SECOND));
        assertTrue(path.failed(7 * SECOND));
        path.answered();
        assertFalse(path.failed(7 * SECOND));
    }
}
