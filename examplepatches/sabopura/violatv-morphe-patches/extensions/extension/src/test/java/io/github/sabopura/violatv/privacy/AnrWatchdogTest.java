package io.github.sabopura.violatv.privacy;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** The watchdog ends at once only while its switch is on and neither usage reports nor crash reports are sent. */
public class AnrWatchdogTest {
    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(Features.DEFAULT_ON.clone());
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    private static void off(int feature) throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[feature] = false;
        switches(values);
    }

    @Test
    public void onWithoutEitherReportStops() {
        assertTrue(AnrWatchdog.stop());
    }

    @Test
    public void offRuns() throws ReflectiveOperationException {
        off(Features.PRIVACY_ANR_WATCHDOG);
        assertFalse(AnrWatchdog.stop());
    }

    @Test
    public void whileCrashReportsAreSentItRuns() throws ReflectiveOperationException {
        off(Features.PRIVACY_CRASH_REPORTS);
        assertFalse(AnrWatchdog.stop());
    }

    @Test
    public void whileUsageReportsAreSentItRuns() throws ReflectiveOperationException {
        off(Features.PRIVACY_USAGE_REPORTS);
        assertFalse(AnrWatchdog.stop());
    }

    @Test
    public void aFailureLetsItRun() throws ReflectiveOperationException {
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.PRIVACY_ANR_WATCHDOG));
        assertFalse(AnrWatchdog.stop());
        assertTrue(Guard.failed(Features.PRIVACY_ANR_WATCHDOG));
        switches(Features.DEFAULT_ON.clone());
        assertFalse(AnrWatchdog.stop());
    }
}
