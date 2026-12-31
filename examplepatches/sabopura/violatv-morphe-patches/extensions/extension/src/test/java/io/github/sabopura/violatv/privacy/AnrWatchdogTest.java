package io.github.sabopura.violatv.privacy;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** The watchdog ends at once only while its switch is on and neither usage reports nor crash reports are sent. */
public class AnrWatchdogTest extends Switches.TestCase {
    @Test
    public void onWithoutEitherReportStops() {
        assertTrue(AnrWatchdog.stop());
    }

    @Test
    public void offRuns() {
        Switches.defaultsWithOff(Features.PRIVACY_ANR_WATCHDOG);
        assertFalse(AnrWatchdog.stop());
    }

    @Test
    public void whileCrashReportsAreSentItRuns() {
        Switches.defaultsWithOff(Features.PRIVACY_CRASH_REPORTS);
        assertFalse(AnrWatchdog.stop());
    }

    @Test
    public void whileUsageReportsAreSentItRuns() {
        Switches.defaultsWithOff(Features.PRIVACY_USAGE_REPORTS);
        assertFalse(AnrWatchdog.stop());
    }

    @Test
    public void aFailureLetsItRun() {
        Switches.truncateAt(Features.PRIVACY_ANR_WATCHDOG);
        assertFalse(AnrWatchdog.stop());
        assertTrue(Guard.failed(Features.PRIVACY_ANR_WATCHDOG));
        Switches.replace(Features.DEFAULT_ON.clone());
        assertFalse(AnrWatchdog.stop());
    }
}
