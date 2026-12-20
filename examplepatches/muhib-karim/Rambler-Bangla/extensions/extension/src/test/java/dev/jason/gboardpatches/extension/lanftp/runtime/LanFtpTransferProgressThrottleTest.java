package dev.jason.gboardpatches.extension.lanftp.runtime;
import org.junit.*;
import static org.junit.Assert.*;
public final class LanFtpTransferProgressThrottleTest {
    @Test public void progressPublicationHasAHardHalfSecondMinimumInterval() {
        assertFalse(LanFtpTransferCoordinator.shouldPublishProgress(1_000_000_000L, 1_499_999_999L));
        assertTrue(LanFtpTransferCoordinator.shouldPublishProgress(1_000_000_000L, 1_500_000_000L));
    }
}
