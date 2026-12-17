package dev.jason.gboardpatches.extension.lanftp.runtime;

import org.junit.Assert;
import org.junit.Test;

public final class LanFtpConnectionAdmissionFilterTest {
    @Test
    public void rawControlConnectionsAreBoundedBeforeTheExecutor() {
        LanFtpConnectionAdmissionFilter filter = new LanFtpConnectionAdmissionFilter(2);
        LanFtpConnectionAdmissionFilter.Admission first = filter.tryAcquire();
        LanFtpConnectionAdmissionFilter.Admission second = filter.tryAcquire();

        Assert.assertNotNull(first);
        Assert.assertNotNull(second);
        Assert.assertNull(filter.tryAcquire());
        Assert.assertEquals(2, filter.activeCount());

        // Releasing is idempotent and frees exactly one slot.
        first.release();
        first.release();
        Assert.assertEquals(1, filter.activeCount());

        LanFtpConnectionAdmissionFilter.Admission third = filter.tryAcquire();
        Assert.assertNotNull(third);
        Assert.assertNull(filter.tryAcquire());
        Assert.assertEquals(2, filter.activeCount());

        second.release();
        third.release();
        Assert.assertEquals(0, filter.activeCount());
    }
}
