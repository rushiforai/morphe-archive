package dev.jason.gboardpatches.extension.lanftp.runtime;
import org.junit.*;
import static org.junit.Assert.*;
public final class LanFtpConnectionAdmissionFilterTest {
    @Test public void rawControlConnectionsAreBoundedBeforeTheExecutor() {
        LanFtpConnectionAdmissionFilter filter = new LanFtpConnectionAdmissionFilter(2);
        LanFtpConnectionAdmissionFilter.Admission first = filter.tryAcquire(); LanFtpConnectionAdmissionFilter.Admission second = filter.tryAcquire();
        assertNotNull(first); assertNotNull(second); assertNull(filter.tryAcquire()); assertEquals(2, filter.activeCount());
        // Releasing is idempotent and frees exactly one slot.
        first.release(); first.release(); assertEquals(1, filter.activeCount()); LanFtpConnectionAdmissionFilter.Admission third = filter.tryAcquire();
        assertNotNull(third); assertNull(filter.tryAcquire()); assertEquals(2, filter.activeCount()); second.release(); third.release();
        assertEquals(0, filter.activeCount());
    }
}
