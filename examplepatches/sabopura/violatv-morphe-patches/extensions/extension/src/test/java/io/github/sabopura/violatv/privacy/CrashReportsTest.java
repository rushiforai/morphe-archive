package io.github.sabopura.violatv.privacy;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** Crashlytics' "may collect": no while on, its own answer otherwise. */
public class CrashReportsTest extends Switches.TestCase {
    @Test
    public void onCrashlyticsMayNotCollect() {
        assertFalse(CrashReports.collect(true));
        assertFalse(CrashReports.collect(false));
    }

    @Test
    public void offCrashlyticsDecides() {
        Switches.defaultsWithOff(Features.PRIVACY_CRASH_REPORTS);
        assertTrue(CrashReports.collect(true));
        assertFalse(CrashReports.collect(false));
    }

    @Test
    public void aFailureLetsCrashlyticsDecide() {
        Switches.truncateAt(Features.PRIVACY_CRASH_REPORTS);
        assertTrue(CrashReports.collect(true));
        assertTrue(Guard.failed(Features.PRIVACY_CRASH_REPORTS));
    }
}
